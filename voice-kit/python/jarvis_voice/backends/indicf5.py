"""Local IndicF5 reference-audio backend for the selected JARVIS voice.

The model and reference WAV are loaded only from local paths. This adapter does
not fetch weights, call hosted inference, or select a substitute voice.
"""
from __future__ import annotations

import importlib.util
import io
import threading
from pathlib import Path

from ..contracts import (
    DEFAULT_VOICE_ASSET_ID,
    VoiceAudio,
    VoiceRequest,
    VoiceStatus,
    VoiceUnavailableError,
)


class IndicF5Backend:
    """Hindi TTS conditioned on a permitted local speaker reference WAV.

    The IndicF5 model requires both the reference audio and its exact transcript.
    The model card requires explicit speaker permission. The two acknowledgement
    flags below intentionally default to False (fail closed).
    """

    sample_rate_hz = 24_000

    def __init__(
        self,
        *,
        model_dir: str,
        reference_audio_path: str,
        reference_text: str,
        voice_asset_id: str = DEFAULT_VOICE_ASSET_ID,
        speaker_permission_verified: bool = False,
        model_license_accepted: bool = False,
        device: str | None = None,
        max_audio_bytes: int = 20 * 1024 * 1024,
    ) -> None:
        if not isinstance(voice_asset_id, str) or not voice_asset_id.strip():
            raise ValueError("voice_asset_id must not be empty")
        if max_audio_bytes <= 44:
            raise ValueError("max_audio_bytes must be greater than a WAV header")
        if device is not None and device not in {"cpu", "cuda"}:
            raise ValueError("device must be None, 'cpu', or 'cuda'")

        self.model_dir = Path(model_dir).expanduser()
        self.reference_audio_path = Path(reference_audio_path).expanduser()
        self.reference_text = reference_text.strip() if isinstance(reference_text, str) else ""
        self.voice_asset_id = voice_asset_id
        self.speaker_permission_verified = bool(speaker_permission_verified)
        self.model_license_accepted = bool(model_license_accepted)
        self.device = device
        self.max_audio_bytes = max_audio_bytes
        self._model = None
        self._lock = threading.RLock()

    @staticmethod
    def _dependencies_available() -> tuple[bool, str]:
        required = ("torch", "transformers", "soundfile", "numpy")
        missing = [name for name in required if importlib.util.find_spec(name) is None]
        if missing:
            return False, "Missing local Python packages: " + ", ".join(missing)
        return True, "Local IndicF5 runtime dependencies are available."

    def _model_files_ready(self) -> bool:
        if not self.model_dir.is_dir():
            return False
        if not (self.model_dir / "config.json").is_file():
            return False
        has_weights = any(self.model_dir.glob("*.safetensors"))
        has_weights = has_weights or any(self.model_dir.glob("pytorch_model*.bin"))
        return has_weights

    def status(self) -> VoiceStatus:
        rights_ok = self.speaker_permission_verified and self.model_license_accepted

        if not self._model_files_ready():
            message = (
                "Local IndicF5 model files are missing. Download the official "
                "ai4bharat/IndicF5 repository into the configured model directory."
            )
        elif not self.reference_audio_path.is_file():
            message = "The private reference WAV file is missing."
        elif not self.reference_text:
            message = "The exact transcript of the reference WAV is required."
        else:
            dependencies_ok, dependency_message = self._dependencies_available()
            if not dependencies_ok:
                message = dependency_message
            elif not self.speaker_permission_verified:
                message = (
                    "Blocked: explicit permission from the recorded speaker to "
                    "clone and use this voice has not been confirmed."
                )
            elif not self.model_license_accepted:
                message = "Blocked: the IndicF5 model terms have not been accepted."
            else:
                try:
                    import soundfile as sf

                    info = sf.info(str(self.reference_audio_path))
                    if info.channels not in (1, 2) or not 8_000 <= info.samplerate <= 48_000:
                        raise ValueError("unsupported reference audio metadata")
                    message = (
                        "Local IndicF5 assets and rights gates are present. "
                        "First actual synthesis and device playback still need validation."
                    )
                except Exception as exc:
                    message = f"Reference audio could not be validated: {exc}"

        # IndicF5 is invoked only with local_files_only=True. There is no cloud
        # request and no fallback path in this backend.
        ready = bool(
            self._model_files_ready()
            and self.reference_audio_path.is_file()
            and self.reference_text
            and rights_ok
            and "First actual synthesis" in message
        )
        return VoiceStatus(
            ready,
            self.voice_asset_id,
            True,
            rights_ok,
            message,
        )

    def _load_model(self):
        if self._model is None:
            try:
                from transformers import AutoModel

                model = AutoModel.from_pretrained(
                    str(self.model_dir),
                    trust_remote_code=True,
                    local_files_only=True,
                )
                if self.device is not None:
                    model = model.to(self.device)
                if hasattr(model, "eval"):
                    model.eval()
                self._model = model
            except Exception as exc:
                raise VoiceUnavailableError(
                    f"Could not load local IndicF5 model: {type(exc).__name__}: {exc}"
                ) from exc
        return self._model

    def synthesize(self, request: VoiceRequest) -> VoiceAudio:
        status = self.status()
        if not status.ready:
            raise VoiceUnavailableError(status.message)

        if request.language == "en-IN":
            raise ValueError("This IndicF5 adapter is configured for Hindi output only.")
        if request.language == "hi-Latn-IN":
            raise ValueError(
                "Use Devanagari Hindi text for this IndicF5 Hindi backend; "
                "Roman-Hindi pronunciation is not guaranteed."
            )
        if request.language not in {"auto", "hi-IN", "hinglish"}:
            raise ValueError(f"Unsupported language for IndicF5: {request.language}")
        if request.pitch != 1.0 or request.rate != 1.0:
            raise ValueError(
                "IndicF5 reference backend does not expose safe pitch/rate controls."
            )

        try:
            import numpy as np
            import soundfile as sf

            with self._lock:
                model = self._load_model()
                waveform = model(
                    request.text,
                    ref_audio_path=str(self.reference_audio_path),
                    ref_text=self.reference_text,
                )

            if hasattr(waveform, "detach"):
                waveform = waveform.detach().cpu().numpy()
            if getattr(waveform, "dtype", None) == np.int16:
                waveform = waveform.astype(np.float32) / 32768.0
            else:
                waveform = np.asarray(waveform, dtype=np.float32)
            waveform = np.asarray(waveform, dtype=np.float32).squeeze()
            if waveform.ndim != 1 or waveform.size == 0:
                raise ValueError("IndicF5 returned empty or non-mono audio")
            if not np.isfinite(waveform).all():
                raise ValueError("IndicF5 returned non-finite audio samples")

            buffer = io.BytesIO()
            sf.write(
                buffer,
                waveform,
                samplerate=self.sample_rate_hz,
                format="WAV",
                subtype="PCM_16",
            )
            data = buffer.getvalue()
            if not data or len(data) > self.max_audio_bytes:
                raise ValueError("IndicF5 output is empty or exceeds the audio size limit")

            return VoiceAudio(data, "audio/wav", self.sample_rate_hz, 1)
        except VoiceUnavailableError:
            raise
        except Exception as exc:
            raise VoiceUnavailableError(
                f"Local IndicF5 synthesis failed: {type(exc).__name__}: {exc}"
            ) from exc

    def stop(self) -> None:
        # Current IndicF5 inference API is synchronous and exposes no cancel handle.
        return None

    def close(self) -> None:
        with self._lock:
            self._model = None
