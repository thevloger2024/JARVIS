# Test Strategy

Unit: command parsing, language detection, permission policy, notification rules, agent routing, model manifest, power/reboot decisions, audit writer.
Integration: ASR→intent→action→TTS, model loading, notification listener/actions, service lifecycle, task checkpoint, DB, Git preflight, repair sandbox.
UI: every button/navigation path, offline/error/permission-denied/loading, Hindi/English/Hinglish text, TalkBack/font scaling.
Device: minimized/background/screen-off/locked/Doze/Battery Saver/OEM/process death/reboot/low RAM/storage/offline.
Security: secret redaction, no cloud fallback, least privilege, vault auth, lock-screen privacy, token safety.
Release: no known Critical/High issues; all required tests pass; actual-device evidence and rollback recorded.


## Google AI Studio / native Android delivery tests — PLANNED
- Confirm Build mode used the explicit Android app option and generated a native Kotlin/Jetpack Compose project, not React/WebView.
- Review the entire generated source tree and diff; check package identifier, Gradle wrapper, Kotlin/AGP/SDK compatibility, manifest permissions and dependency/license delta.
- Run a clean source build outside the AI Studio preview when source export/sync is available; record exact wrapper command, environment and output.
- Validate P1 UI states, navigation, Hindi/English/Hinglish script layout, accessibility, font scaling and real controls. No placeholder status may look live.
- Verify no Firebase AI Logic, Gemini API, Firestore, Firebase Auth, Cloud Run, analytics, telemetry or network permission was inserted into the initial local-first app.
- Run a network-blocked test before any assistant/model integration; local failure must not fall back to cloud.
- Review GitHub two-way sync only on a dedicated JARVIS branch; verify source base, diff and changed paths before accepting pushes. Use ZIP and local review if branch selection is uncertain.
- Test on AI Studio's browser emulator and record its version/config; separately install and test on the actual target Android/OEM device. Emulator success alone is not physical-device verification.
- AI Studio-generated code has the same review/test requirements as human-authored code. A successful generation message is not a test result.


## Exactly three phases and 150 required tests — 2026-12-25

The [Three-Phase Master Plan](../PHASES/THREE_PHASE_MASTER_PLAN.md) is the only top-level delivery sequence:
- Phase 1 — Python Mind + Local AI Engine: 50 distinct tests (P1-T01–P1-T50).
- Phase 2 — Native Android + SD-Card Portability + Voice/Device Identity: 50 distinct tests (P2-T01–P2-T50).
- Phase 3 — Full Integration + Cross-Device Verification + Release: 50 distinct tests (P3-T01–P3-T50).

All tests are currently NOT RUN. A test passes only with an exact command, environment, expected result and observed evidence. In addition, repeat critical deterministic flows (model load/unload, cancellation, card journal/restore, permission revocation, audio stop and APK hash) at least 50 times where technically repeatable. Repeated tests do not replace distinct coverage.

### Google AI Studio status supersession

Older Google AI Studio-specific checklist items above are historical reference only. Google AI Studio prompt/use is ON HOLD under SRC-053 for this owner. Do not provide prompts or access steps. Use the tool-neutral native Android build/test contract. No direct-to-main writes or other-repository access.
