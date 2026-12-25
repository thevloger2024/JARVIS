# Reusable Voice Provider Contract v1

The AI/reasoning model generates text. This module accepts that text and sends it to an injected voice provider. The caller owns playback; the provider owns synthesis and cancellation.

## Mandatory provider status
- `voice_asset_id`: exact selected identity (ASSET-007 by default).
- `ready`: true only when the actual synthesis model, profile and runtime are usable.
- `offline_only`: true only when synthesis works without network access and has no hosted fallback.
- `rights_verified`: true only after speaker/model provenance, license and any speaker permission for the intended use have been reviewed.
- `message`: truthful status/blocker.

## Operations
- `status() -> VoiceStatus`
- `synthesize(VoiceRequest) -> VoiceAudio`
- `stop() -> None`
- `close() -> None`

VoiceRequest has `text`, `language` (auto, hi-IN, en-IN, hi-Latn-IN, hinglish), `rate` (0.6–1.6), `pitch` (0.7–1.4) and v1 `output_format=wav`. Audio is bytes plus actual MIME/sample-rate/channel metadata.

Reject a provider if its voice identity mismatches, it is not ready, it depends on network/hosted inference, or rights are not verified. Bound all text/audio sizes and validate output metadata. Never replace the selected identity with system TTS, cloud TTS or another voice.

## IndicF5 reference-audio adapter

The Python SDK exports `IndicF5Backend` for Hindi synthesis conditioned on a local speaker-reference WAV and the exact transcript of that reference. It loads a previously downloaded official AI4Bharat/IndicF5 model folder with `local_files_only=True`, and uses the reference audio on every generation. It does not download model weights or send audio/text to a hosted service.

The adapter is fail-closed by default. Both `speaker_permission_verified=True` and `model_license_accepted=True` are required, in addition to a valid local model, reference audio, exact reference transcript and installed local runtime dependencies. The current adapter supports Hindi output only; non-default rate/pitch and English-only requests are rejected. Reference audio and generated WAVs must remain local/private unless separate sharing permission is explicitly obtained.

The upstream model card lists Hindi support and MIT licensing, requires the reference transcript alongside the reference audio, and says speakers must explicitly permit cloning. Review current terms and the official model card before use: https://huggingface.co/ai4bharat/IndicF5. The upstream installation guide documents Python 3.10. The SDK package supports Python 3.10+.

## Piper CLI adapter

The Python SDK exports `PiperCliBackend`, an offline adapter for a separately installed Piper executable and a caller-supplied ONNX voice model with matching `.onnx.json` config. It supports one model language per backend instance (`hi-IN` or `en-IN`); use separate instances for separate models. `auto` selects Hindi for Devanagari text and Indian English otherwise. `hinglish` uses the configured model language and does not translate or guarantee code-switching quality. Non-default pitch is rejected because this adapter does not implement pitch control. It never downloads model files or contacts a hosted service. Model weights, licenses and runtime binaries remain outside Git. Piper Rohan is a generic alternative and must never be substituted for ASSET-007.

## Integration
1. AI produces response text.
2. Calling app checks provider status.
3. If ready and all gates pass, call synthesize.
4. Play returned audio in the caller's audio lifecycle.
5. If unavailable, keep the text response and show the reason; do not change voice.

ASSET-007 is a speaker reference, not itself a trained TTS model. Do not train/clone or redistribute a speaker likeness without verified permission. Do not publish private reference audio, unlock keys, or generated private voice profiles in a public repository.
