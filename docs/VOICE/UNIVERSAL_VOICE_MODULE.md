# Reusable AI Voice Module — ASSET-007

**Requirement:** JREQ-080, linked to JREQ-075/JREQ-079  
**Status:** SDK/provider contract and IndicF5 backend source IMPLEMENTED; real ASSET-007 synthesis remains BLOCKED pending local weights/reference/transcript and first inference.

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

ASSET-007 is a 36.62-second encrypted reference recording, not a trained TTS model. Its encrypted reference and private unlock key are supplied separately and are not bundled in this SDK or public Git. A Hindi-only IndicF5 reference-conditioned backend and Windows demo runner are implemented as source; model weights and a prepared private reference WAV/transcript are not bundled. The owner attested speaker permission on 2026-12-25; this is not independent identity verification.

The backend source is ready for the first local Hindi inference test, but **no ASSET-007 audio has yet been generated or verified**. The first prototype uses an upstream pretrained model and local reference conditioning; it does not create a new JARVIS checkpoint. The test fake is only a contract-test double, not a voice engine.

## Verification before READY

- Python contract workflow passes.
- Kotlin compile/JVM/integration tests pass.
- Provider identity, rights and offline gates pass.
- Real Hindi, Indian English and Roman Hinglish synthesis is reviewed.
- WAV validity, cancellation, interruption and long-text handling are tested.
- Model provenance/license/hash/size and Android API/ABI fit are reviewed.
- Target-device latency, RAM, storage, thermal and battery measurements pass.

## First local test boundary

The first desktop path uses the pinned official AI4Bharat IndicF5 model revision fb652a96e508091045890dae5bb99fe511facbcf. It is a Python 3.10 local prototype, Hindi-only, CPU-first, with model download separated from offline inference. English/Hinglish, model fine-tuning, Android integration and physical device playback remain pending. See the Voice Kit Windows testing guide at ../../voice-kit/README.md.

## Temporary Android testing provider — Mithi Tiny v1 (Satvik, 2026-12-26)

For the Android debug testing APK (`releases/android/JARVIS-MITHI-TINY-SATVIK-DEBUG.apk`), `MithiTinyVoiceBackend` implements the Kotlin `VoiceBackend` contract (`voiceAssetId = "MITHI-TINY-SATVIK"`, `speaker = "satvik"`, `Oomni/mithi-tiny@b56ed156...`, `Apache-2.0`, `24,000 Hz` mono, ONNX Runtime Android `1.32.0` CPU, zero network permissions). `ReusableVoiceKit` and `VoiceService` enforce strict identity pinning: requests targeting `ASSET-007` fail closed (`BLOCKED`) unless an authentic `ASSET-007` backend is attached, and `MITHI-TINY-SATVIK` never masks `ASSET-007`.

