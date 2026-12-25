# JARVIS Android Implementation Acceptance Matrix

**Parent plan:** [Google AI Studio Android App Master Plan](GOOGLE_AI_STUDIO_ANDROID_APP_MASTER_PLAN.md)  
**Prompt:** [Google AI Studio Master Build Prompt](GOOGLE_AI_STUDIO_MASTER_BUILD_PROMPT.md)  
**Status:** PLANNED — all rows are future acceptance criteria, not test results.

## 1. Phase-by-phase gates

| Phase | Deliverable | Required automated checks | Required manual/device evidence | Must remain absent until approved |
|---|---|---|---|---|
| P0 — Plan/toolchain | Owner-reviewed plan, target-device audit, package/build decisions | Docs link/ID/registry checks | Confirm device, API, OEM, UI and release constraints | App source, unapproved dependencies/models |
| P1 — Native shell | Kotlin/Compose project, entry, setup, Home, Settings, state/navigation | Clean build, lint, navigation/state UI tests | AI Studio emulator review; Hindi/English layout | Firebase, Gemini API, internet, sensitive permissions, fake AI status |
| P2 — Local data | Preferences, local repositories, initial schema/migrations, audit IDs | Repository, migration, restart and serialization tests | App restart/upgrade tests; export/delete walkthrough | Cloud sync, analytics, credentials in Git |
| P3 — Permission Center | Permission explanations, requests, state refresh and denied fallbacks | Grant/deny/revoke policy tests | Android system-settings and OEM behavior | Blanket first-run permission requests |
| P4 — Assistant core | Typed command flow, context, intent/policy, tasks and result states | Parser, policy, task-state, cancellation tests | Offline typed-command walkthrough | Hosted model calls or false Ready states |
| P5 — Local AI runtime | Manifest, adapter, scheduler, lazy load/unload and resource controls | Model manifest/checksum, routing and offline tests | Exact target-device RAM/latency/thermal/battery evidence | Unapproved weights/runtime or network fallback |
| P6 — Voice | Push-to-talk, local ASR/TTS, interruption, transcripts; Main Assistant default locked to ASSET-007 | Audio state, language, transcript, ASSET-007 backend identity, no-fallback and interruption tests | Hindi, English, Roman/Devanagari Hinglish, noise, offline synthesis and screen-off tests | Generic/system/cloud/alternate voice fallback; unrestricted always-on microphone claim |
| P7 — Agents/A-07 | Agent contracts, manager, Mobius tool boundary, A-07 language packs and sandbox | Routing, contract, permission, sandbox and regression tests | Only actual installed/approved tools show available | Arbitrary shell, cross-repo access, hosted coding model |
| P8 — Phone/notifications/memory | Notification listener, exposed actions, capability adapters, user-controlled memory | Action policy, privacy redaction, data retention tests | Permission grant/revoke, source-app action, device capability checks | Unsupported SMS/call/app automation or stealth tracking |
| P9 — Power/Vault/recovery | Power governor, secure vault, diagnostics, JARVIS-only recovery | Auth, checkpoint, fault-injection, rollback tests | Doze, Battery Saver, process death, low memory and thermal tests | Device factory reset, full-device reboot or data wipe |
| P10 — Release hardening | Version, reproducible build, SBOM, notices, signing and rollback | Full regression, secret/license/security scans | Actual target-device acceptance and owner sign-off | Public distribution before release approval |

## 2. Screen-area acceptance

| Screen / area | First implementation behavior | Acceptance evidence |
|---|---|---|
| First Run | Explain local-first design, choose language, inspect device compatibility | First-run persistence, accessible layout and no permission overreach |
| Home | Accurate engine, task, alert and power states | Every status tied to a real state source |
| Assistant | Typed interaction first; voice appears only when enabled and verified | Typed round-trip; then offline ASR/TTS when model is approved |
| Agents | Show actual 22-role registry with truthful availability | Agent contract and status tests |
| Tasks | Queue, progress, pause/resume/cancel, approval and history | State-machine, process-death and checkpoint tests |
| Notifications | Show incoming only when listener access is enabled; send configured alerts | Permission/revoke/source-action tests |
| Phone & Device | Capability discovery and supported OS handoffs | Per-capability real-device tests |
| Memory & Knowledge | Local source-linked items with edit/export/delete | Persistence, provenance and deletion tests |
| Models & AI Engine | Display registry and actual install/load state | Manifest, checksum and load/unload evidence |
| Voice & Languages | Language selection, push-to-talk and model status | Multilingual task suite and audio/device evidence |
| Power & Background | Show five modes and actual telemetry | Power-mode transition and energy measurement |
| Diagnostics & Recovery | Read-only diagnostics first; JARVIS-only recovery | Fault injection, least-destructive recovery and rollback |
| Repository & Change History | Read-only status/diff first; own-repo branch/PR later | Git scope, credential and diff tests |
| Private Vault | OS credential gate and encrypted local items | Keystore/auth/auto-lock/export/delete tests |
| Settings / Help | Language, theme, permission, privacy and license info | Preference, accessibility and data-control tests |
| Code Studio & Learning | A-07 status, pack catalog, patch/review, tutor and evidence ledger | Per-language sandbox/compiler/test and lesson provenance gates |

No page may show a feature as enabled merely because a future screen was generated.

## 3. Android OS and OEM verification matrix

Run every applicable case against the recorded Android API, security patch and OEM build:

- Fresh install, upgrade install and clean reinstall.
- Permission granted, denied, permanently denied, revoked in Settings and granted later.
- App open, minimized, background, screen off and secure lock screen.
- Process killed, low-memory pressure, app standby and Doze.
- Battery Saver, low battery and thermal pressure.
- Device reboot and JARVIS-only service/engine restart.
- Airplane mode, no internet and intermittent connectivity.
- Notification listener enabled/disabled; source notification with/without exposed actions.
- Android 13 notification permission behavior and Android 14+ foreground-service type/while-in-use restrictions.
- Microphone session started from visible UI and correctly stopped/closed.
- Hindi/English/Hinglish font rendering, accessibility, dynamic text and TalkBack.

## 4. Security, privacy and network acceptance

| Check | Pass condition |
|---|---|
| Hosted inference | No app runtime route to hosted LLM/Gemini inference; test with network blocked |
| Cloud fallback | Local inference failure never triggers remote inference |
| Firebase | No Firebase AI Logic, Auth, Firestore or generated Firebase config in baseline |
| Secrets | No API keys, OAuth tokens, signing material or private config in source/APK/logs |
| Permissions | Just-in-time, least-privilege, explicit explanation, system-owned grant and denial fallback |
| Notifications | No sensitive message body/OTP in generic logs; only actions exposed by Android/source app |
| Memory/Vault | Local data boundary, user-controlled export/delete, redaction and secure key handling |
| Repository | Only the JARVIS repository and approved task paths are read/written |
| Dependencies/models | Exact version/source/license/checksum and owner approval recorded before installation |
| Self-repair | Isolated branch/worktree, bounded sandbox, tests and rollback; no destructive main writes |

## 5. Build and code-review acceptance

A milestone PR must include:
- Exact branch/base SHA and complete changed-file list.
- Kotlin, Gradle wrapper, Android Gradle Plugin, SDK and dependency versions.
- Manifest permission diff and justification.
- Dependency/SBOM and license delta.
- Clean build output and exact command.
- Lint, unit, UI and integration test output.
- Screenshots or short manual evidence for UI changes.
- Device/model/OS/API/build evidence for hardware/background claims.
- Changelog, change audit, session log and testing history updates.
- Rollback instructions.

A Build-mode “success” banner is not sufficient without source review and reproducible checks.

## 6. Release acceptance

Release readiness requires all relevant P10 checks to pass, no unresolved Critical/High defects, actual-device evidence, accurate limitations, complete privacy/license/SBOM documentation, reviewed signing and rollback, and explicit owner approval. Google AI Studio's Play publishing capability is not permission to release.


## Android OS/device compatibility acceptance (JREQ-066)

- API install/launch/navigation smoke tests on API 24–37.
- Full regression on API 24, 27, 29, 30, 31, 33, 34, 35, 36 and 37.
- API 21–23 remain a legacy lane; no release support claim unless every dependency and test supports them.
- POCO M6 5G is the first physical-device target. Verify exact RAM/storage SKU, installed Android/API, HyperOS build, security patch and ABI.
- Validate HyperOS permission, background-kill, auto-start, screen-off, Doze, Battery Saver, process death and reboot.
- Prove core typed/local behavior works offline without any foundation model.
- ML Kit GenAI custom-generation/agent support list does not list POCO M6 5G; mark Gemini Nano NOT_AVAILABLE_ON_DEVICE unless future official support and runtime checks prove otherwise.
- Measure latency, peak RAM, storage, thermal rise and battery impact on the real POCO.
- Add Pixel/AOSP, Samsung, Xiaomi/POCO, vivo, OPPO/realme, Motorola, tablet and foldable test lanes.
- Skipped tests are NOT RUN; emulator success is not physical-device evidence.


## Android Coding Studio / language toolchain acceptance (JREQ-067)

- Code Studio screens show real workspace, editor, pack, diagnostics, Run, test, Tutor and SBOM/license state; every control has action ID and tests.
- Every language entry maps to one explicit execution mode: interpreter/compiler/transpiler/query/format/static analysis/build-host/source-only.
- Pack manager validates source, version, license, checksum, dependency closure, Android API/ABI and owner approval before inclusion.
- Python Chaquopy integration is a spike only: build from clean checkout, confirm Python 3.13 and plugin versions, APK contents, standard-library probe and package-size change.
- Verify runtime worker isolation with adversarial tests before enabling Run; no user code executes in JARVIS main process.
- Python receives no arbitrary pip/package-index access. Add a package only after Android wheel/ABI/license/hash/CVE/SBOM review.
- QuickJS and SQL labs are separate test gates; TS needs transpiler + JS runtime; C/C++ native app libraries are build-host-only.
- Shell/terminal actions remain disabled unless a specific typed allowlisted adapter is approved; no unrestricted shell.
- POCO M6 5G is the first physical test device. Exact RAM/ABI/OS build must be read before enabling bundles.
- A failed/unavailable runtime must leave edit/explain features usable and show a clear Run-unavailable state.
- No hosted coding inference, remote compiler, runtime executable download, silent fallback or private-source upload.
- Mark packs NOT INSTALLED until actual APK inclusion and tests are evidenced; all current pack statuses remain L0/candidate.


## Canonical three-phase acceptance gates (2026-12-25)

This section supersedes the older P0–P10 sequence as the project's top-level structure. There are exactly three phases; former milestones are sub-tasks only.

| Phase | Must deliver | Minimum required acceptance |
|---|---|---|
| Phase 1 — Python Mind + Local AI Engine | Python brain/orchestrator, local inference adapter, model/resource contract, memory/retrieval, typed tool/policy broker and verified-learning ledger | 50 distinct Phase 1 test cases pass; local offline inference measured on target 4 GB device; no hosted inference/fallback; model and tool status evidence recorded |
| Phase 2 — Native Android + SD-Card Portability + Voice/Device Identity | Kotlin/Compose app, Python/native bridge, SAF card manager, portable archive, encrypted one-time voice profile, UUID/Keystore identity, APK installation handoff | 50 distinct Phase 2 test cases pass; card removal/full/corruption/restore and second-phone restore work; no repeated normal-use voice tests; app installs through Android package installer |
| Phase 3 — Full Integration + Cross-Device Verification + Release | Full accepted feature integration, performance/security/privacy, API/OEM matrix, signed APK, checksums, repository release and portable SD package | 50 distinct Phase 3 test cases pass; critical flows receive 50 stress repetitions where repeatable; release gates, device evidence, licenses, SBOM and rollback pass |

The 150 listed tests in [the Three-Phase Master Plan](../PHASES/THREE_PHASE_MASTER_PLAN.md) are acceptance criteria, not previously executed results. Each run must be recorded as PASS, FAIL, BLOCKED or NOT RUN with exact evidence. No claim of “zero errors” or “all phones supported” is permitted without the corresponding tests. AI Studio prompt/use remains on hold under SRC-053; this matrix is tool-neutral.


### ASSET-007 Main Assistant voice gate — JREQ-079

No voice-output Ready state is allowed until a local backend identifies as ASSET-007, consumes the verified owner reference/profile, works with network disabled and passes actual-device language/audio tests. Android system TTS and other voice assets are not automatic substitutes.
