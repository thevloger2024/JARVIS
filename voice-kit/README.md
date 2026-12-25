# MARK 37 — Reusable AI Voice Kit

A provider-neutral SDK layer that lets AI apps turn their generated text responses into speech through a pluggable voice backend.

## Included
- Language-neutral provider contract: [PROVIDER_CONTRACT.md](PROVIDER_CONTRACT.md)
- Python SDK under `python/jarvis_voice/` (Python 3.11+, no runtime dependencies)
- Python contract tests under `python/tests/`
- Kotlin/Android facade: `app/src/main/java/com/example/voice/sdk/ReusableVoiceKit.kt`
- ASSET-007 by default, with exact identity, offline, readiness and speaker-rights gates.

## Python quick start
```python
from jarvis_voice import VoiceKit, VoiceRequest, VoiceUnavailableError

voice = VoiceKit(backend=my_approved_local_backend)
try:
    audio = voice.synthesize(VoiceRequest(ai_response_text, language="hi-IN"))
    audio_player.play(audio.data, mime_type=audio.mime_type)
except VoiceUnavailableError:
    # Keep the AI text response. Never switch to another voice.
    pass
```
Install/test: `cd voice-kit/python && python -m unittest discover -s tests -v`.

## Kotlin
Implement `VoiceBackend`, inject it into `ReusableVoiceKit`, and call its suspending `synthesize` method from a background coroutine. See the Kotlin facade.

## Current limitation
The repository's ASSET-007 is a 36.62-second encrypted reference recording, not a trained TTS model. The actual ASSET-007 synthesis backend is not installed, and cloning/training permission has not been independently confirmed. Therefore the SDK integration layer is implemented, but real ASSET-007 speech remains BLOCKED. The encrypted reference/key are not included in public Git. No system/cloud/alternate fallback is allowed.
