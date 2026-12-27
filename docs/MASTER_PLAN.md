# JARVIS Master Plan

MARK 37 — JARVIS Independent Personal AI System  
Repository: https://github.com/thevloger2024/JARVIS  
Captured: 2026-12-24T16:55:02+05:30 (Asia/Kolkata)  
Priority: Android first; Windows later. Status: PLANNING.

## Vision
Build a standalone Android-first personal AI with project-owned orchestration, agent contracts, memory, local AI integration, multilingual voice, phone tools, notification manager, power manager, diagnostics, safe reboot, controlled self-repair and complete repository traceability.

## Hard boundaries
- Never import or modify other MARK repositories.
- No external hosted AI inference API or silent cloud fallback.
- Respect Android/OEM restrictions and user-granted permissions.
- Power saving is a top-level requirement.
- Restrained Liquid Glass only; no futuristic/sci-fi/cyberpunk/neon/HUD/hologram visuals.
- No dummy buttons or false feature statuses.

## Android-first sequence
1. Requirements, governance and source baseline.
2. Research and target phone audit.
3. Finalize page/navigation/button/component/agent/service/permission/file/data/model/notification/power/recovery/test trees.
4. Review UI before coding.
5. Android shell, local data, permissions, lifecycle, diagnostics and power.
6. Offline multilingual voice and main assistant.
7. Mobius and specialist agents incrementally.
8. Notifications, tasks, memory, model manager and phone integrations.
9. Recovery, self-repair and own-repository sync.
10. Full regression and actual phone verification.
11. Windows companion only after Android is stable.

## AI/API
No hosted AI inference API. First build project-owned assistant/orchestration and local model adapters. Large foundation-model training on a phone is not assumed feasible; separate compute/data research is required. All model/runtime candidates need source, license, resource, privacy, offline and device testing.

## Voice
Hindi, English, Hinglish (Roman and Devanagari) for speaking, understanding, writing and context; sentence-level code-switching; language detection; interruption; transcript correction; pronunciation and number/date handling.

## Background and permissions
Maximum useful screen-locked/minimized/background behavior supported by Android/OEM and user grants. No lock bypass or self-granted permissions. Permission Center explains, requests via Android UI, rechecks and offers fallbacks.

## Notifications
Read permitted incoming notifications and use only exposed source-app actions. Send proactive task/failure/approval/security/reminder/device notifications with privacy, priority, batching and quiet hours.

## Power
Deep idle by default; wake only on approved events; lazy model load/unload; bounded CPU/RAM/network/audio/wake locks; Doze/OEM compatibility; measure battery. Always-on microphone has a power cost and requires hardware testing.

## Agents
22 specialist roles from owner blueprint. A-01 named Mobius; A-02–A-22 personal names not yet assigned. Supervisory roles are separate. A-07 is the Coding / Development specialist; its extensible language-pack and validated-learning design is specified in `docs/CODING/CODING_AGENT_LANGUAGE_PACKS_AND_LEARNING_PLAN.md` and `docs/TREES/CODING_AGENT_LANGUAGE_PACK_TREE.md` (PLANNED only).

## Recovery and self-repair
Reboot means JARVIS component/engine/service recovery, not device factory reset or data wipe. Snapshot/checkpoint, diagnostics, least-destructive restart, verify and resume safe work. Repair in isolated branch/worktree; test, document, rollback. Main and high-risk changes require approval.

## Research and change history
Record query, source, publisher, exact URL, publication/version date, access timestamp, tool/version, findings, uncertainty, license and rationale. Keep opened pages separate from search-only snippets. Every change gets before/after, exact files, reason, actor/tool, real timestamp, tests, commit/PR and rollback. Missing historical time remains unknown.

## Release gates
No known unresolved Critical/High defects; required tests pass; real target-device evidence; language/voice tests; no prohibited network fallback; permission/background limits documented; licenses/hashes checked; power measured; docs and rollback verified.


## Current repository status correction — 2026-12-24T17:07:12+05:30
The repository bootstrap and core documentation commits have been completed. A dedicated system-tree/documentation coverage expansion is now being applied. The current state remains PLANNING; there is still no Android application source, build, APK, approved/installed model or app test evidence. The phase sequence starts with target-device/toolchain audit and owner review of the dedicated UI/system trees, not repository creation.


## Documentation coverage checkpoint — 2026-12-24T19:18:12.824+05:30
- Verified 24 dedicated subsystem tree documents and a requirement crosswalk covering JREQ-001 through JREQ-050.
- The repository's documentation index and proposed file tree were aligned with the expanded tree set.
- This is documentation coverage only. Screen-by-screen owner review, device audit, architecture/toolchain decisions and all Android implementation remain open.


## AI-agent documentation route and coding scope checkpoint — 2026-12-24T23:02:21+05:30
- A canonical AI-agent reading route, document authority hierarchy and task-based navigation guide is maintained at `docs/AI_AGENT_START_HERE.md`.
- The baseline has 25 dedicated subsystem trees and 51 recorded owner requirements after adding JREQ-051 for A-07 coding-language packs and validated, auditable learning.
- This is a documentation/planning expansion only. No coding runtime, compiler, language pack, model training, self-modifying code or Android feature is implemented or approved.
## Coding Agent and Language Learning — 2026-12-24T23:01:18+05:30

A-07 Coding / Development is expanded into a first-class coding agent with an extensible Language Pack Manager, isolated code execution, verification workflow, Tutor mode and evidence-backed experience ledger. See:
- [Coding Agent and Learning Plan](CODING/CODING_AGENT_AND_LEARNING_PLAN.md)
- [Language Pack Catalog](CODING/LANGUAGE_PACK_CATALOG.md)
- [Language Pack Specification](CODING/LANGUAGE_PACK_SPEC_TEMPLATE.md)
- [Coding Experience Ledger](CODING/CODING_EXPERIENCE_LEDGER_TEMPLATE.md)
- [A-07 Coding Agent Tree](TREES/CODING_AGENT_TREE.md)
- [Language Pack Manager Tree](TREES/CODING_LANGUAGE_PACK_TREE.md)
- [Coding Experience and Tutor Tree](TREES/CODING_EXPERIENCE_TREE.md)

The system starts with 64 owner requirements and 27 subsystem trees. Every catalog entry is L0 / CATALOG_ONLY. No code model, parser, language server, compiler, interpreter, formatter, linter, test runner or sandbox is selected/installed. The code-capable local model remains a research prerequisite; hosted inference and silent cloud fallback remain prohibited.


## Google AI Studio Android implementation checkpoint — 2026-12-24T23:40:09+05:30
This section supersedes the older Android tree/requirement count statements above wherever they differ. Current unique documentation scope is 28 dedicated subsystem trees and JREQ-001–JREQ-065. The previous duplicate A-07 JREQ-051 wording has been consolidated; JREQ-065 captures the native Android / Google AI Studio-assisted delivery plan.

Google AI Studio Build mode is the proposed development-time code-generation and emulator/preview workflow. JARVIS itself must remain a native Kotlin/Jetpack Compose Android app with local-first data and on-device inference adapters. No hosted Gemini inference, Firebase AI Logic, Firestore, Firebase Auth, Cloud Run, cloud memory, analytics or silent telemetry is approved in the initial app.

Implementation is staged P0–P10. The P1-only copy-paste starter prompt, full master plan, acceptance matrix and Android implementation tree are linked in docs/INDEX.md. Only one phase is generated and verified at a time. AI Studio source sync must target a dedicated JARVIS branch; use ZIP/local Git review when safe branch targeting is unclear. No direct-to-main sync or release without owner approval.

This is planning and tool research only: no Android app source, manifest, Gradle build, APK/AAB, model/runtime installation, Firebase integration, emulator run or device test was created/executed in this task.


## Android Coding Studio, runtimes and language bundles — 2026-12-25

The A-07 Android Coding Studio now has a dedicated runtime/feature implementation plan and a toolchain matrix. It must separate the local reasoning model from the compiler/interpreter and from editor/LSP/formatter/test tools.

- Native UI: project workspace, editor, pack catalog, diagnostics, Run/Test Center, Tutor and SBOM/license center.
- Pack contract: stable ID, version/dialect, exact tools, source/license/checksum, API/ABI, package recipe, capabilities, quotas, sandbox, tests and support state.
- Python is the first runtime experiment via Chaquopy 17.2.0 / Python 3.13 candidate. Gradle packages the interpreter into the APK; Git contains only manifest/template/source/tests, not runtime binaries.
- JavaScript/TypeScript, SQL, native C/C++ and all other listed language families have distinct and honest runtime vs build-host vs source-only modes.
- All execution passes through a typed policy broker and a proven isolated worker. No arbitrary shell, permission/Vault/credential access, runtime package downloads, hosted compiler or hosted inference.
- POCO M6 5G is the first physical target. Exact ABI/RAM/storage/OS and all runtime resource use must be measured.

Reference the Android runtime plan, tool-feature map, Python integration, language matrix and execution tree from docs/INDEX.md. This is planning/source metadata only. No Android app module or runtime has yet been built or installed. Current design adds JREQ-067 and a 29th subsystem tree. Google AI Studio prompt/workflow is on hold because Google lists the service as 18+ (SRC-053); use the tool-neutral native implementation contract instead.


## Owner-approved delivery structure — exactly three phases (2026-12-25)

This section supersedes any older top-level milestone count or P0–P10 presentation. The entire JARVIS product is now organized into exactly three top-level delivery phases:

1. **Phase 1 — Python Mind + Local AI Engine:** Python reasoning/orchestration, local inference interface, model registry and resource governor, local memory/retrieval contracts, typed tool/policy broker, learning ledger and offline tests.
2. **Phase 2 — Native Android + SD-Card Portability + Voice/Device Identity:** native Kotlin/Jetpack Compose app, Python/native bridge, user-selected SAF card home, memory/model/voice/device registry portability, one-time voice enrollment, APK copy/install workflow.
3. **Phase 3 — Full Integration + Cross-Device Verification + Release:** all accepted features integrated, 4 GB MediaTek target measurement, multi-device testing, release quality/security/license/privacy checks and signed APK + portable SD package.

Older P0–P10, P1–P10, or similar labels are internal work-items/acceptance checkpoints only. They are not additional phases and may not be expanded into a fourth phase. The complete scope, 50 distinct test cases per phase and release rules are in [THREE_PHASE_MASTER_PLAN.md](PHASES/THREE_PHASE_MASTER_PLAN.md).

Google AI Studio remains ON HOLD under existing SRC-053 eligibility rules. No AI Studio access workflow or generation prompt is authorized in this owner-specific plan; use the tool-neutral native Android implementation contract. No feature or model scope is being reduced because SD-card capacity is unknown.

**Current status:** Planning update only. No app source, model, voice profile, APK or phase test has been implemented/executed by this documentation change.

---

## Phase 1 Execution Status — 2026-12-25 (UTC)

- **Python Mind (`brain/jarvis_brain/`):** **IMPLEMENTED & TESTED (contract scope only)** — pure Python 3.11 stdlib (`dependencies = []`), zero network/cloud fallback, all `.py` files `< 500` lines.
- **Test Evidence:** `P1-T01`–`P1-T50` plus 17 extended contract/adversarial/security tests → **`67/67 PASS`** (`0.369s`). A-07 probe fixture untouched (`1/1 PASS`).
- **Reading Coverage:** `126/126` baseline files `FULLY_READ` ([ledger](PHASE_1/REPOSITORY_READING_LEDGER.md)).
- **Exit Gate:** **INCOMPLETE** — approved local LLM weights, native engine (`LiteRT-LM` vs `llama.cpp`), POCO M6 5G / 4 GB MediaTek measurements, and Git branch/PR review remain `BLOCKED` / `NOT RUN`. Phase 2 has NOT started.


## Termux-inspired Developer Environment and Git sync — 2026-12-25T14:35:56+05:30

The owner requested a Termux-like environment to improve coding and JARVIS repository Git workflows. Captured as **JREQ-081** with a dedicated native Code Studio plan and developer/Git system tree:
- [Developer Environment + Safe Git Plan](CODING/TERMUX_STYLE_DEVELOPER_ENVIRONMENT_AND_GIT_PLAN.md)
- [Developer Environment / Git Tree](TREES/DEVELOPER_ENVIRONMENT_GIT_TREE.md)

The selected direction is a JARVIS-owned typed-command workspace, not an unrestricted Termux clone. The Git worktree is planned for app-private storage; SAF is for import/export; JGit is the first candidate to evaluate and native Git is secondary. Remote sync remains PLANNED pending GitHub App permissions, short-lived auth, a reviewed Git-only network route and INTERNET manifest approval. No Android source, runtime, token, dependency or network permission was added. The feature is mapped into the existing three phases and does not introduce a fourth phase.

## Android app improvement architecture — 2026-12-27

- Added the [Android App Improvement Architecture & Agent Instructions](ANDROID/ANDROID_APP_IMPROVEMENT_ARCHITECTURE_AND_AGENT_INSTRUCTIONS.md) as a companion engineering guide for the existing native Kotlin + Jetpack Compose app.
- Scope: incremental UI/ViewModel modularisation, typed application/domain contracts, Android platform adapters, truthful capability states, local-first security, lifecycle/power, accessibility, and evidence-backed test/release gates.
- This is documentation and task guidance only. It does not implement Android code, install dependencies or models, change permissions/network policy, or alter the exactly three top-level phases.
- Repository baseline reviewed for this blueprint: `main` at `5e30edeb6fbe3e5a151efed8f269c3713a65fcda`.
