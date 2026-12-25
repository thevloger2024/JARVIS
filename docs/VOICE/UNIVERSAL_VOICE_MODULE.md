# Reusable AI Voice Module — ASSET-007

**Requirement:** JREQ-080, linked to JREQ-075/JREQ-079  
**Status:** SDK/provider contract IMPLEMENTED; real ASSET-007 speech synthesis BLOCKED.

## Purpose

Let compatible AI applications use a shared text-to-speech integration layer. The AI/reasoning system generates text; the Voice Kit passes it to an injected provider; the calling application plays the returned audio.

## Delivered

- `voice-kit/PROVIDER_CONTRACT.md`: language-neutral provider/status/request/audio contract.
- `voice-kit/python/`: dependency-free Python SDK and contract tests.
- `app/src/main/java/com/example/voice/sdk/ReusableVoiceKit.kt`: Kotlin/Android SDK facade.
- `.github/workflows/jarvis-voice-kit.yml`: Python compile and contract-test workflow.

## Mandatory provider gates

Before speech can be synthesized, a provider must report the exact selected voice identity (ASSET-007 by default), a real installed runtime/model and `ready=true`, offline-only operation without hosted fallback, and `rights_verified=true` after independent speaker-identity and permission review. The SDK bounds request/audio size, validates language/rate/pitch/output metadata, and exposes status, stop and close. A missing or rejected provider returns an unavailable state; it never changes to another voice.

## Use from an AI application

- Python: inject a local provider into `VoiceKit`, then call `synthesize(VoiceRequest(text=ai_response))`.
- Kotlin/Android: implement `VoiceBackend`, inject it into `ReusableVoiceKit`, then call its suspending `synthesize` from a background coroutine.
- Other languages: implement the same operations and policy fields from `voice-kit/PROVIDER_CONTRACT.md`.

The caller owns audio playback and lifecycle; the provider owns synthesis/cancellation. The SDK is not a hosted voice API.

## ASSET-007 limitation

ASSET-007 is a 36.62-second encrypted reference recording, not a trained TTS model. Its encrypted reference and private unlock key are supplied separately and are not bundled in this SDK or public Git. No trained ASSET-007 model/backend is installed, and permission for voice cloning/training is not independently confirmed yet.

Therefore, this SDK implements the reusable integration boundary but **does not yet generate speech in ASSET-007**. Do not train, clone, export or redistribute a speaker likeness until explicit permission is verified and model provenance/license/device-resource review passes. The test fake is only a contract-test double, not a voice engine.

## Verification before READY

- Python contract workflow passes.
- Kotlin compile/JVM/integration tests pass.
- Provider identity, rights and offline gates pass.
- Real Hindi, Indian English and Roman Hinglish synthesis is reviewed.
- WAV validity, cancellation, interruption and long-text handling are tested.
- Model provenance/license/hash/size and Android API/ABI fit are reviewed.
- Target-device latency, RAM, storage, thermal and battery measurements pass.


## Separate optional cloud provider — JREQ-082

The optional HeyGen adapter lives at [HEYGEN_OPTIONAL_CLOUD_MODULE.md](../../voice-kit/HEYGEN_OPTIONAL_CLOUD_MODULE.md). It is intentionally outside this offline-only SDK contract: do not inject it into `VoiceKit`, set `offline_only=true` for it, or make it a fallback. The Main Assistant stays ASSET-007/local-only. Any external app that uses this optional adapter must independently approve data transmission and configure both opt-in gates plus a secure server-side credential.
