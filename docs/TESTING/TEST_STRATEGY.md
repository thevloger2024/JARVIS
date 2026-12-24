# Test Strategy

Unit: command parsing, language detection, permission policy, notification rules, agent routing, model manifest, power/reboot decisions, audit writer.
Integration: ASR→intent→action→TTS, model loading, notification listener/actions, service lifecycle, task checkpoint, DB, Git preflight, repair sandbox.
UI: every button/navigation path, offline/error/permission-denied/loading, Hindi/English/Hinglish text, TalkBack/font scaling.
Device: minimized/background/screen-off/locked/Doze/Battery Saver/OEM/process death/reboot/low RAM/storage/offline.
Security: secret redaction, no cloud fallback, least privilege, vault auth, lock-screen privacy, token safety.
Release: no known Critical/High issues; all required tests pass; actual-device evidence and rollback recorded.
