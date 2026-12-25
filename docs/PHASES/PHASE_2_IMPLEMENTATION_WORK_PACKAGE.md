# Phase 2 Implementation Work Package — Native Android + SD Card + Voice/Device Identity

**ID:** J37-PHASE-2-WORK-PACKAGE | **Status:** IMPLEMENTED / JVM & ROBOLECTRIC TESTED (hardware/external-asset gate INCOMPLETE)  
**Phase:** 2 of exactly three | **Canonical tests:** P2-T01–P2-T50 in [the master plan](THREE_PHASE_MASTER_PLAN.md) & [Phase 2 Evidence Matrix](../PHASE_2/PHASE_2_EVIDENCE_AND_P2_MATRIX.md).

> Tool-neutral engineering instructions for an authorized developer. Not a Google AI Studio prompt or access workflow. The ON HOLD decision under SRC-053 remains unchanged.

## Before implementation
Read root rules/registry, AGENTS.md, onboarding guide, master plan, requirements/coverage, actual Phase 1 code/evidence, Android acceptance matrix, device audit, permission matrix, lifecycle/background plan, security and voice plans, SD research, tool/model/dependency registries and logs. Verify live Git/PR state. Do not assume Phase 1 passed without implementation evidence.

## Objective and boundaries
Build a native Kotlin + Jetpack Compose host, integrate the Phase 1 Python brain through a narrow typed bridge, provide the approved local inference adapter and implement user-selected SD portability, per-install identity and one-time owner voice enrollment.

- Implement Phase 2 only; no fourth phase and no bypass of the Phase 1 gate.
- No web wrapper, React, WebView or unapproved framework.
- Android owns UI lifecycle, permissions, audio, SAF, Keystore, notifications, installer handoff and OS capability checks.
- No hosted inference, Gemini, Firebase AI Logic, cloud memory or hidden fallback.
- SD is persistent storage, not RAM. Internal staging requires free-space and hash checks.
- Audit exact handset/SKU, SoC, RAM, Android/API, ABI, storage and firmware. Do not assume the 4 GB MediaTek device is the POCO M6 5G.
- Never use IMEI, serial or MAC. Use a random app-generated installation UUID and Keystore-scoped key material.
- Voice is optional/revocable and not sole authentication. Typed/manual fallback must work.
- APK installation requires visible user action and Android's system package installer.
- Never commit raw voice, biometrics, private keys, credentials, private memory or caches.
- ASR, TTS, VAD and speaker recognition are separate assets with independently reviewed provenance, license, hash, size and device tests.

## Android source boundaries
Use proposed host root `app/src/main/kotlin/<approved-package>/`; package ID and toolchain versions require approval/evidence:
- `ui/`, `navigation/`: Compose screens, state and accessibility.
- `core/`, `domain/`: lifecycle, use cases, policy and typed bridge.
- `data/`: database, snapshots, journal and migrations.
- `security/`: install identity, Keystore, authorization and redaction.
- `ai/runtime/`, `ai/models/`: local runtime adapter and manifests.
- `voice/`: audio focus, enrollment, ASR, TTS and speaker profile.
- `device/`, `permissions/`, `notifications/`, `power/`, `recovery/`: real OS adapters and capability states.
- `app/src/test/`, `app/src/androidTest/`: JVM, integration, UI and device tests.
The Python brain stays in `brain/jarvis_brain/`, not A-07's `toolchains/python/`.

## Implementation sequence
1. Verify Phase 1 interfaces and prove a small Python↔Kotlin bridge before wiring UI/services. Keep long-running work off the UI thread.
2. Select package ID, SDK, Gradle/AGP, Kotlin, Compose, NDK and ABI only after compatibility/approval checks; record versions and licenses.
3. Implement truthful UI states for model, permissions, storage sync, voice, diagnostics and OS background limits. No fake Ready states or dead actions.
4. Implement SAF folder selection and persist URI access only when Android grants it.
5. Add versioned card manifest and integrity-checked folders for models, encrypted memory snapshots/journal, device registry, encrypted speaker profile, APK copy, checksums, redacted logs and backups.
6. Use atomic snapshots and transactional journal writes. Detect full/read-only/removed/corrupt cards, revoked permission, process death and interrupted writes. Preserve last-known-good data; show unsynced state if card is absent.
7. Stage a model only after explicit selection, provenance/license/hash validation, free-space and runtime checks. Never silently download replacements.
8. Generate a random install UUID and preserve it across restarts. Use Keystore-scoped keys; portable registry stores friendly label/public fingerprint only. Never export private keys.
9. A new phone receives a new installation identity. Cross-device restore needs explicit owner unlock/trust; reading a card does not auto-trust a device.
10. Add visible one-time voice enrollment with consent; raw audio retention off by default; encrypt derived profile; support deletion/manual fallback; do not repeat calibration during normal use.
11. Keep owner voice and two requested Hugging Face voice slots pending until exact IDs, URLs/model cards, license, hash, size and device fit are verified. Do not invent assets.
12. Integrate ASR/TTS independently and test offline Hindi/English/Hinglish on physical target. Catalog entries alone do not prove capability.
13. Create only a labelled Phase 2 test/debug APK after clean build and evidence; it is not final release.

## SD and installation contract
Follow the master plan's versioned `manifest.json`, `models/`, encrypted `memory/snapshots/` and `memory/journal/`, `profiles/speaker/`, `devices/` (installation IDs/public fingerprints only), `packages/apk/` (version/signature/hash), `integrity/`, `logs/redacted/` and `backups/` layout. Card capacity, filesystem, speed and free space are UNKNOWN until physical audit. Do not cut scope or lock model sizes by estimates. Copying an APK to SD does not install it or make an ordinary app run fully from the card.

## Main Assistant voice requirement — JREQ-079 / ASSET-007

- ASSET-007 is the only default Main Assistant TTS voice reference. Preserve its exact source identity and SHA-256.
- Import the separately delivered encrypted asset from the documented app asset path; never add plaintext audio or the private unlock key to Git.
- Implement the explicit owner-key import UI and Android Keystore vault integration.
- Implement a local/offline TTS backend that consumes the ASSET-007 reference/profile and reports `voiceAssetId=ASSET-007`.
- Disable system-TTS, hosted-TTS and alternate voice fallbacks. Missing model/backend must remain BLOCKED/UNAVAILABLE.
- Confirm speaker identity and rights before any voice cloning/training. ASSET-008/009 remain separate pending slots.
- Test real Hindi, English and Hinglish output, language switching, interruption, audio focus, process death, memory, battery and thermal behavior on the audited target device.

## Acceptance gate
Complete unchanged P2-T01–P2-T50. Test OS/SAF/SD/audio/Keystore behavior on real hardware where required, with exact environment, expected/actual result and evidence. Phase 2 requires a clean native build/install; stable bridge/UI lifecycle; safe card removal/full/corruption, checksums, snapshots and restore; UUID/Keystore and no-hardware-ID source scan; voice consent/encryption/deletion/manual fallback; verified asset licenses/hashes; typed mode when microphone permission is denied. All P2 tests remain NOT RUN until executed.

## Required change report
Record changed paths/JREQ IDs; Android/build versions; dependency/license/SBOM evidence; device profile; SD filesystem/capacity/speed; bridge/runtime measurements; APK signature/hash; voice consent/data handling; every P2 result; limitations; and append-only logs. Do not advance to Phase 3 automatically.

## References
[Master plan](THREE_PHASE_MASTER_PLAN.md) · [Phase 2 evidence](../PHASE_2/PHASE_2_EVIDENCE_AND_P2_MATRIX.md) · [Android acceptance](../ANDROID/ANDROID_IMPLEMENTATION_ACCEPTANCE_MATRIX.md) · [Device audit](../ANDROID/DEVICE_AUDIT_TEMPLATE.md) · [Permissions](../ANDROID/PERMISSION_MATRIX.md) · [Lifecycle](../ANDROID/ANDROID_LIFECYCLE_AND_BACKGROUND_PLAN.md) · [Voice plan](../VOICE/VOICE_AND_LANGUAGE_PLAN.md) · [Security plan](../SECURITY/SECURITY_PLAN.md) · [Release checklist](../RELEASES/RELEASE_CHECKLIST.md)
