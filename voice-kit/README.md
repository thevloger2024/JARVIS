# MARK 37 — Reusable AI Voice Kit

A provider-neutral SDK layer that lets AI apps turn generated text into speech through an injected local voice backend.

## Included
- Language-neutral provider contract: [PROVIDER_CONTRACT.md](PROVIDER_CONTRACT.md)
- Python SDK under `python/jarvis_voice/` (Python 3.11+, no runtime dependencies for the SDK)
- Offline Piper CLI adapter for owner-installed Hindi or Indian-English ONNX voice models
- Python contract and Piper adapter tests under `python/tests/`
- Kotlin/Android facade: `app/src/main/java/com/example/voice/sdk/ReusableVoiceKit.kt`
- Exact voice identity, offline, readiness and speaker/model-rights gates.

## Local Piper backend (Python)

Install Piper and obtain a compatible ONNX voice model plus its matching `.onnx.json` configuration from a source whose license permits your intended use. Review model provenance, license and speaker permissions yourself. Do not commit model weights or private voice recordings to Git.

```python
from jarvis_voice import PiperCliBackend, VoiceKit, VoiceRequest

backend = PiperCliBackend(
    executable="piper",
    model_path="/absolute/path/to/hi_IN-model.onnx",
    model_language="hi-IN",
    voice_asset_id="PIPER-HI-IN-01",
    rights_verified=True,  # only after documented license/rights review
)
voice = VoiceKit(backend, voice_asset_id="PIPER-HI-IN-01")
status = voice.status()
if not status.ready:
    raise RuntimeError(status.message)

audio = voice.synthesize(VoiceRequest(
    "नमस्ते! मैं आपका सहायक जार्विस हूँ।",
    language="hi-IN",
))
# Play audio.data as audio/wav in the host application's audio player.
```

Use a separate `PiperCliBackend` instance and voice ID for an English model. The adapter rejects language/model mismatches; `auto` detects Devanagari versus Latin script, and `hinglish` routes to the configured model language (it does not translate text). Pitch adjustment is explicitly unsupported. Piper runs locally; the adapter does not download weights or call a hosted service.

Run tests: `cd voice-kit/python && python -m unittest discover -s tests -v`.

## Kotlin
Implement `VoiceBackend`, inject it into `ReusableVoiceKit`, and call its suspending `synthesize` method from a background coroutine. The Python Piper adapter is not an Android runtime; Android needs a separately packaged and verified native/local Piper runtime adapter.

## ASSET-007 limitation
ASSET-007 is a 36.62-second encrypted reference recording, not a trained TTS model. The actual ASSET-007 synthesis backend is not installed, and cloning/training permission has not been independently confirmed. The new Piper adapter is a separate generic voice backend; it does not reproduce ASSET-007 or claim the same speaker identity. The encrypted reference/key are not included in public Git. No system/cloud/alternate fallback is allowed.
