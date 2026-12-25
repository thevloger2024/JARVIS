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

## Piper CLI adapter
The Python SDK exports `PiperCliBackend`, an offline adapter for a separately installed Piper executable and a caller-supplied ONNX voice model with matching `.onnx.json` config. It supports one model language per backend instance (`hi-IN` or `en-IN`); use separate instances for separate models. `auto` selects Hindi for Devanagari text and Indian English otherwise. `hinglish` uses the configured model language and does not translate or guarantee code-switching quality. Non-default pitch is rejected because this adapter does not implement pitch control. It never downloads model files or contacts a hosted service. Model weights, licenses and runtime binaries remain outside Git. The adapter is a Python backend, not an Android runtime integration.

## Integration
1. AI produces response text.
2. Calling app checks provider status.
3. If ready and all gates pass, call synthesize.
4. Play returned audio in the caller's audio lifecycle.
5. If unavailable, keep the text response and show the reason; do not change voice.

ASSET-007's encrypted source recording and private unlock key are not part of this SDK. A sample recording is not a trained TTS model. The Piper backend is a separate generic voice option and does not reproduce ASSET-007. Do not train/clone or redistribute a speaker likeness without verified permission.
