"""Fail-closed facade over an injected voice provider."""
from __future__ import annotations
import math
from .contracts import (
    DEFAULT_VOICE_ASSET_ID, SUPPORTED_LANGUAGES, VoiceAudio, VoiceBackend,
    VoiceRequest, VoiceStatus, VoiceUnavailableError,
)

class VoiceKit:
    """Reusable AI-to-TTS adapter. Never silently selects a fallback voice."""
    def __init__(self, backend: VoiceBackend | None = None, *,
                 voice_asset_id: str = DEFAULT_VOICE_ASSET_ID,
                 max_text_chars: int = 12_000,
                 max_audio_bytes: int = 20 * 1024 * 1024) -> None:
        if not isinstance(voice_asset_id, str) or not voice_asset_id.strip():
            raise ValueError("voice_asset_id must be a non-empty string")
        if max_text_chars <= 0 or max_audio_bytes <= 0:
            raise ValueError("size limits must be positive")
        self._backend = backend
        self.voice_asset_id = voice_asset_id
        self.max_text_chars = max_text_chars
        self.max_audio_bytes = max_audio_bytes

    def status(self) -> VoiceStatus:
        if self._backend is None:
            return VoiceStatus(False, self.voice_asset_id, False, False,
                               "No local voice synthesis backend is installed.")
        s = self._backend.status()
        if s.voice_asset_id != self.voice_asset_id:
            return VoiceStatus(False, s.voice_asset_id, s.offline_only, s.rights_verified,
                               "Provider voice identity does not match the selected voice.")
        if not s.offline_only:
            return VoiceStatus(False, s.voice_asset_id, False, s.rights_verified,
                               "Provider is not verified for offline-only operation.")
        if not s.rights_verified:
            return VoiceStatus(False, s.voice_asset_id, True, False,
                               "Speaker identity and permission for this voice use are not verified.")
        return s

    def synthesize(self, request: VoiceRequest) -> VoiceAudio:
        self._validate(request)
        s = self.status()
        if not s.ready:
            raise VoiceUnavailableError(s.message or "Selected voice is unavailable.")
        assert self._backend is not None
        audio = self._backend.synthesize(request)
        if not isinstance(audio, VoiceAudio) or not isinstance(audio.data, bytes) or not audio.data:
            raise VoiceUnavailableError("Provider returned empty or invalid audio.")
        if len(audio.data) > self.max_audio_bytes:
            raise VoiceUnavailableError("Provider audio output exceeds the size limit.")
        if audio.mime_type != "audio/wav":
            raise VoiceUnavailableError("Provider returned an unsupported audio format.")
        if not 8_000 <= audio.sample_rate_hz <= 48_000 or audio.channels not in (1, 2):
            raise VoiceUnavailableError("Provider returned invalid audio metadata.")
        return audio

    def stop(self) -> None:
        if self._backend is not None:
            self._backend.stop()

    def close(self) -> None:
        if self._backend is not None:
            self._backend.close()

    def _validate(self, request: VoiceRequest) -> None:
        if not isinstance(request, VoiceRequest):
            raise TypeError("request must be a VoiceRequest")
        if not isinstance(request.text, str) or not request.text.strip():
            raise ValueError("text must not be empty")
        if len(request.text) > self.max_text_chars:
            raise ValueError("text exceeds the configured character limit")
        if request.language not in SUPPORTED_LANGUAGES:
            raise ValueError(f"unsupported language tag: {request.language}")
        if request.output_format != "wav":
            raise ValueError("version 1 supports WAV output only")
        if not math.isfinite(request.rate) or not 0.6 <= request.rate <= 1.6:
            raise ValueError("rate must be finite and between 0.6 and 1.6")
        if not math.isfinite(request.pitch) or not 0.7 <= request.pitch <= 1.4:
            raise ValueError("pitch must be finite and between 0.7 and 1.4")
