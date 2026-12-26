# Main Assistant Voice Asset — ASSET-007

The only default Main Assistant voice reference is **ASSET-007**, selected by the project owner.

The source is a 36.62-second mono Ogg/Opus recording at 48 kHz. The plaintext source is never committed to this public repository.

The encrypted reference is now committed in this directory as `ASSET-007.ogg.enc.b64` (ciphertext only). Its Base64 SHA-256, decoded payload SHA-256, size and format are recorded in `voice-profile.json`. The plaintext source audio, reference transcript and private unlock key are not committed to Git.

The matching unlock key is supplied in a separate private file. Never put it in Git, a pull request, issue, log, build config, source code or shared prompt.

The encrypted reference is a source sample, not a trained TTS model. A local ASSET-007 synthesis backend is not installed. Until one is implemented and tested, the app must truthfully report that the Main Assistant voice is unavailable; it must not use generic system TTS, cloud TTS or another voice as a fallback.

No voice cloning/training may occur until the speaker's identity and permission for that use are confirmed.
