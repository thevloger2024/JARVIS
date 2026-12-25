"""Offline Piper CLI adapter for a caller-supplied licensed local voice model.
No model downloads, network calls, or fallback voice selection are performed.
"""
from __future__ import annotations
import os
import shutil
import subprocess
import tempfile
import threading
import wave
from pathlib import Path
from ..contracts import VoiceAudio, VoiceRequest, VoiceStatus

class PiperCliBackend:
    """VoiceBackend adapter for a locally installed Piper executable and ONNX model."""
    def __init__(self, *, model_path: str, voice_asset_id: str,
                 model_language: str, rights_verified: bool = False,
                 executable: str = "piper", timeout_seconds: float = 90.0,
                 max_audio_bytes: int = 20 * 1024 * 1024) -> None:
        if not voice_asset_id.strip():
            raise ValueError("voice_asset_id must not be empty")
        if model_language not in {"hi-IN", "en-IN"}:
            raise ValueError("model_language must be hi-IN or en-IN")
        if timeout_seconds <= 0 or max_audio_bytes <= 44:
            raise ValueError("invalid timeout or audio size limit")
        self.model_path = Path(model_path).expanduser()
        self.voice_asset_id = voice_asset_id
        self.model_language = model_language
        self.rights_verified = bool(rights_verified)
        self.executable = executable
        self.timeout_seconds = timeout_seconds
        self.max_audio_bytes = max_audio_bytes
        self._lock = threading.Lock()
        self._process = None

    def _binary(self):
        candidate = str(Path(self.executable).expanduser())
        if os.path.sep in candidate:
            path = Path(candidate)
            return str(path) if path.is_file() and os.access(path, os.X_OK) else None
        return shutil.which(candidate)

    def status(self) -> VoiceStatus:
        binary = self._binary()
        config = Path(str(self.model_path) + ".json")
        ready = bool(binary and self.model_path.is_file() and config.is_file())
        if not ready:
            message = "Piper executable, ONNX model, or model JSON config is missing."
        elif not self.rights_verified:
            message = "Voice/model rights have not been verified by the application owner."
        else:
            message = "Local Piper model is available; device validation is still required."
        return VoiceStatus(ready and self.rights_verified, self.voice_asset_id,
                           True, self.rights_verified, message)

    def synthesize(self, request: VoiceRequest) -> VoiceAudio:
        status = self.status()
        if not status.ready:
            raise RuntimeError(status.message)
        language = request.language
        if language == "auto":
            language = "hi-IN" if any("\u0900" <= ch <= "\u097f" for ch in request.text) else "en-IN"
        if language == "hinglish":
            language = self.model_language
        if language != self.model_language:
            raise ValueError(f"Selected model is {self.model_language}; request is {request.language}.")
        if request.pitch != 1.0:
            raise ValueError("This Piper adapter does not support pitch control.")
        binary = self._binary()
        if binary is None:
            raise RuntimeError("Piper executable disappeared after status check.")
        with tempfile.TemporaryDirectory(prefix="jarvis-voice-") as directory:
            output = Path(directory) / "speech.wav"
            command = [binary, "--model", str(self.model_path), "--output_file",
                       str(output), "--length_scale", str(1.0 / request.rate)]
            process = subprocess.Popen(command, stdin=subprocess.PIPE,
                                       stdout=subprocess.DEVNULL, stderr=subprocess.PIPE)
            with self._lock:
                self._process = process
            try:
                _, stderr = process.communicate(request.text.encode("utf-8"),
                                                timeout=self.timeout_seconds)
            except subprocess.TimeoutExpired:
                process.kill()
                process.communicate()
                raise RuntimeError("Local Piper synthesis timed out.") from None
            finally:
                with self._lock:
                    if self._process is process:
                        self._process = None
            if process.returncode != 0:
                detail = (stderr or b"").decode("utf-8", errors="replace")[-1000:]
                raise RuntimeError(f"Piper synthesis failed: {detail}")
            if not output.is_file() or output.stat().st_size > self.max_audio_bytes:
                raise RuntimeError("Piper output is missing or exceeds the configured size limit.")
            data = output.read_bytes()
            try:
                with wave.open(str(output), "rb") as wav:
                    sample_rate, channels = wav.getframerate(), wav.getnchannels()
                    if wav.getsampwidth() not in (1, 2, 3, 4) or wav.getnframes() <= 0:
                        raise ValueError("invalid WAV frame data")
            except (wave.Error, EOFError) as exc:
                raise RuntimeError("Piper returned an invalid WAV file.") from exc
            if not 8_000 <= sample_rate <= 48_000 or channels not in (1, 2):
                raise RuntimeError("Piper returned unsupported WAV metadata.")
            return VoiceAudio(data, "audio/wav", sample_rate, channels)

    def stop(self) -> None:
        with self._lock:
            process = self._process
        if process is not None and process.poll() is None:
            process.terminate()

    def close(self) -> None:
        self.stop()
