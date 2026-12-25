# Security and Privacy Plan

Use Android sandbox and least privilege. Android Keystore and OS authentication for sensitive data; voice is not sole Vault factor. Redact lock-screen notifications and logs. No hidden upload of audio/transcripts/prompts/memory/files; no hosted AI inference fallback. Never commit secrets, tokens, private voice recordings or biometric material. Isolate self-repair and limit its capabilities. Review model weights/code/datasets separately. High-risk security changes require owner approval.


## Portable device identity and speaker-profile security — PLANNED (JREQ-073–JREQ-075)

- Generate a random JARVIS installation UUID; do not use IMEI, serial number, Wi-Fi MAC or phone number.
- Keep each installation's private key in Android Keystore. Store only public key fingerprint and owner-approved device label in the portable SD registry.
- New phone = new installation until the owner explicitly trusts/restores it. Device registry is not authentication.
- Encrypt voice speaker templates and portable private memory. Do not retain raw voice enrollment audio by default or commit it to Git.
- Never treat speaker identification as the sole proof for sensitive actions. Voice replay/impersonation is possible; use Android credentials/biometric and explicit action approval.
- A phone-bound Keystore key must not be exported. Portable archive unlock is a separately reviewed encryption boundary; never store the unlock secret on SD.
- Verify SD archive hashes, detect tampering, reject unknown schema, preserve prior snapshots and avoid destructive recovery.
- Do not log transcripts, raw audio, secrets, message bodies, private user memory or biometric material. Only redacted audit metadata belongs in logs.
- See [the three-phase master plan](../PHASES/THREE_PHASE_MASTER_PLAN.md) for the exact portable structure and test gates.
