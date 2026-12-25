# Reusable Voice Provider Contract v1

The AI/reasoning model generates text. This module accepts that text and sends it to an injected voice provider. The caller owns playback; the provider owns synthesis and cancellation.

## Mandatory provider status
- `voice_asset_id`: exact selected identity (ASSET-007 by default).
- `ready`: true only when the actual synthesis model, profile and runtime are usable.
- `offline_only`: true only when synthesis works without network access and has no hosted fallback.
- `rights_verified`: true only after speaker identity and permission for the intended use have been independently reviewed.
- `message`: truthful status/blocker.

## Operations
- `status() -> VoiceStatus`
- `synthesize(VoiceRequest) -> VoiceAudio`
- `stop() -> None`
- `close() -> None`

VoiceRequest has `text`, `language` (auto, hi-IN, en-IN, hi-Latn-IN, hinglish), `rate` (0.6–1.6), `pitch` (0.7–1.4) and v1 `output_format=wav`. Audio is bytes plus actual MIME/sample-rate/channel metadata.

Reject a provider if its voice identity mismatches, it is not ready, it depends on network/hosted inference, or rights are not verified. Bound all text/audio sizes and validate output metadata. Never replace the selected identity with system TTS, cloud TTS or another voice.

## Integration
1. AI produces response text.
2. Calling app checks provider status.
3. If ready and all gates pass, call synthesize.
4. Play returned audio in the caller's audio lifecycle.
5. If unavailable, keep text and show the reason; do not change voice.

ASSET-007's encrypted source recording and private unlock key are not part of this SDK. A sample recording is not a trained TTS model. Do not train/clone or redistribute a speaker likeness without verified permission.
