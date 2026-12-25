# Optional HeyGen Multilingual Voice Module

This optional provider is for the owner-selected JARVIS Original Female Voice clone. It is deliberately separate from the offline-only Python/Kotlin Voice Kit contract and is not wired into the JARVIS Android Main Assistant.

## What it does

- Passes AI-generated text, the selected voice ID, and a caller-selected language code to HeyGen's model speech endpoint.
- Returns the generated HTTPS audio URL, duration, reported language and request ID.
- Requires two independent opt-ins before network access: cloud TTS enabled and response-text transmission approved.
- Never translates text, changes the selected voice or falls back to another speaker/provider.
- Does not automatically download or retain the generated audio.

## Secure backend configuration

Use a trusted backend secret manager or environment. Do not put API keys in Android APKs, browser code, public Git, logs, or an AI prompt.

~~~text
HEYGEN_API_KEY=<your HeyGen API key>
JARVIS_HEYGEN_VOICE_ID=<your private JARVIS voice ID>
JARVIS_ALLOW_HEYGEN_CLOUD_TTS=1
JARVIS_ALLOW_EXTERNAL_TEXT=1
~~~

Both JARVIS_ALLOW flags must be exactly 1. Leaving either absent/0 disables requests. The actual private voice ID is intentionally not stored in public Git.

## Python integration example

~~~python
from jarvis_voice.providers.heygen_cloud import HeyGenCloudVoice

voice = HeyGenCloudVoice.from_environment()
status = voice.status()
if not status.ready:
    raise RuntimeError(status.message)

# The AI must produce text in the intended language before calling TTS.
speech = voice.synthesize("नमस्ते! मैं JARVIS हूँ।", language="hi")
# Pass speech.audio_url to the caller's secure audio player.
~~~

The adapter is separate from VoiceKit; the offline VoiceKit deliberately rejects network providers. AI response text is sent to HeyGen only after both consent flags are enabled. Do not send private chat, personal information, credentials or sensitive content unless its transmission is explicitly approved. No automatic retries are made after API errors, to avoid duplicate generation/charges.

## Languages

HeyGen's current voice documentation lists a broad set of languages and notes that this list applies to stock voices and Instant Voice Clones on paid plans, but not every voice engine supports every listed language. Compatibility must be tested for this exact private clone and engine. Pass a language tag such as hi, en, ta, bn or fr; the adapter rejects an API-reported language mismatch. This module does not perform translation: the AI must generate the response in the desired language first. No universal every-language claim is made.

## Android / JARVIS boundaries

- The Android Main Assistant remains local/offline-only and keeps its current default voice policy.
- This package does not add Android INTERNET, a hosted LLM route, Firebase, cloud memory, or a default cloud TTS path.
- It is an optional backend module for compatible external AI applications until a separate JARVIS network-route approval and Android security review are completed.
- Google AI Studio usage/prompts remain ON HOLD under the repository's eligibility restriction. This document is a tool-neutral integration specification, not an AI Studio access prompt.
- Review current HeyGen API limits, plan credits, retention and terms before enabling.

## Verification scope

The added unit tests use a fake HTTP response and do not send requests to HeyGen. They verify default-disabled behavior, the two consent gates, selected voice/language propagation, HTTPS response validation, language mismatch rejection and no automatic retry. Live API synthesis, clone-by-clone multilingual quality, Android playback and device integration remain NOT RUN.
