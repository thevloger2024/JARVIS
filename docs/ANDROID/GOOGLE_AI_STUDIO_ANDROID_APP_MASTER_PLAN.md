# MARK 37 — JARVIS Android App Master Plan (Google AI Studio Build Workflow)

**Plan ID:** J37-ANDROID-AISTUDIO-001  
**Captured:** 2026-12-24T23:36:33+05:30 (Asia/Kolkata)  
**Repository baseline:** `main` at `8980cab243ee072bc99c91bf50b6db1595557a58`  
**Owner requirement:** JREQ-065  
**State:** PLANNED — no Android app source, build, APK, installed model or working runtime is created by this document.  
**Platform order:** Native Android first; Windows later.

## 1. Executive decision

Build JARVIS as a **native Kotlin + Jetpack Compose Android application** using Google AI Studio Build mode as a development-time code-generation, iteration and build-preview environment.

Google AI Studio is the authoring environment. It is **not** JARVIS's production AI engine. The installed JARVIS app must keep its existing hard requirements:

- Local/offline AI inference; no hosted AI inference API.
- No silent cloud fallback.
- Local-first conversations, memory, task state and private data.
- Hindi, English and Roman/Devanagari Hinglish.
- Power-first and Android/OEM-compliant background behavior.
- Explicit, least-privilege permissions.
- The independent JARVIS GitHub repository is the only project repository in scope.

Google's current Build documentation says AI Studio can create native Android projects using Kotlin and Jetpack Compose, preview them in a browser-based Android emulator, install to a physical Android device, and use GitHub two-way sync or ZIP export for external development. The official Android workflow also describes Android Studio continuation and testing workflows. Research sources are cataloged as SRC-021–SRC-031. This establishes that AI Studio is a suitable *development workflow*, not that JARVIS has been generated or tested.

## 2. Hard architecture boundary: AI Studio versus app runtime

| Concern | Decision |
|---|---|
| App language/UI | Kotlin + Jetpack Compose native Android |
| Build assistant | Google AI Studio Build mode / Android build option |
| Production inference | Local on-device model adapter only; no hosted inference |
| Firebase AI Logic | NOT APPROVED for JARVIS; it calls remote Gemini models and would violate the no-hosted-inference requirement |
| Gemini API key in APK | PROHIBITED |
| Cloud Firestore / Firebase Auth | NOT ENABLED for the initial local-first baseline; no login or cloud sync requirement is approved |
| Firebase App Check | Not a reason to enable remote inference; it does not turn cloud inference into offline inference |
| Cloud Run / web runtime / React WebView | Not part of the Android app architecture |
| AI Studio GitHub sync | Allowed only to a dedicated JARVIS working branch, never directly to main |
| ZIP export | Allowed as a reviewed local handoff to Android Studio; Git history remains authoritative |
| Play publishing | Not part of initial implementation; internal testing only after release gates and explicit owner approval |

AI Studio can offer Firebase integration for Android. Its documented Android integration may add Firebase AI Logic, App Check, Firestore, Authentication and configuration files. **Decline that integration for the baseline JARVIS build.** Do not add Firebase AI Logic, Google GenAI client calls, Gemini endpoints, Firestore, Firebase Auth, Cloud Run, analytics or crash telemetry unless the owner later approves a separate requirement and data/network policy. App Check protects a remote service call; it does not make that call local or offline.

The development agent may use Google AI Studio's cloud code-generation service to write code while the owner is building the project. That development-time service must not be silently embedded as a runtime dependency in the shipped app.

## 3. Product scope and non-negotiable requirements

The Android application is the first complete product surface for the JARVIS personal AI system. It must preserve the full owner-approved page, agent and capability trees.

### 3.1 Main product areas

1. First run, privacy explanation, language selection and device audit.
2. Home dashboard and assistant availability.
3. Assistant conversation: typed input, explicit push-to-talk, transcript, spoken output, interruption and result/source display.
4. Agent directory and task handoff.
5. Task queue, progress, pause, resume, approval, cancellation and history.
6. Incoming notification inbox and outgoing JARVIS alerts.
7. Phone/device capability centre: health, supported settings, files, camera, media, location and safe app handoffs.
8. Local memory and knowledge, with inspect/edit/export/delete controls.
9. Model and AI engine manager: model provenance, checksum, status, load/unload and resource requirements.
10. Voice and language settings/lab: Hindi, English and Hinglish, Roman and Devanagari, code-switching, speech rate and interruption.
11. Power/background manager: Deep Sleep, Watch, Active, Task and Recovery.
12. Diagnostics, safe JARVIS recovery and controlled self-repair.
13. JARVIS-only repository/change-history manager.
14. Private Vault with Android credential authentication and OS-protected key material.
15. Settings, help, licenses, accessibility, privacy and export/delete.
16. Code Studio and Learning for A-07, delivered only after its local model/toolchain/sandbox prerequisites are verified.

The existing PAGE_TREE, navigation tree and BUTTON_ACTION_TREE remain the detailed authority for individual screens and actions. This plan defines their implementation sequence; it does not replace their action contracts.

### 3.2 Visual design

- Restrained Liquid Glass as a surface treatment only.
- Calm, familiar mobile-app structure; no sci-fi, cyberpunk, neon, HUD, holograms, glowing-orb dashboards or spaceship visuals.
- Readable Hindi Devanagari, English and mixed Hinglish typography.
- Light/dark theme, dynamic type, TalkBack, focus order and practical touch targets.
- Blur/transparency must never reduce contrast, text clarity or accessibility.
- No navigation destination or control may imply a capability that is not implemented. A planned capability must be explicitly labelled unavailable/planned or omitted until usable.

## 4. Target device and compatibility gate

The owner has identified **POCO M6 5G (India)** as the first physical validation device. The exact RAM/storage variant and installed Android/API, HyperOS build, security patch, fingerprint and ABI have not yet been read from the physical phone. The earlier vivo T1x V2143 / Android 13 / 4 GB RAM / 128 GB storage record is historical only.

Before selecting model/runtime, SDK, ABI, dependency or memory budgets, measure:

- Exact manufacturer/model/codename, Android release/API, build fingerprint and security patch.
- SoC, CPU architecture/ABI, core layout, GPU/NPU/DSP and available delegates.
- Total/free RAM, storage and low-memory behavior.
- Battery condition, temperature, idle drain and active-work drain.
- Funtouch OS background/autostart/task-kill settings.
- Microphone/audio route, screen density, font scaling and Devanagari rendering.
- Permission/special-access state and behavior through process death, Doze, Battery Saver and reboot.

Do not assume the historical device profile is current. Do not choose a large model or always-on audio design from RAM/storage totals alone. Emulator success is not physical-device verification.

## 5. Proposed technical architecture

Use one Android application module initially with strict internal package boundaries. Split into multiple Gradle modules only when measured build complexity or isolation benefits justify it. Exact package ID, Kotlin/AGP/Gradle versions and dependencies remain TBD. Proposed SDK baseline: minSdk API 24, compileSdk API 37 and targetSdk API 37, all pending dependency, behavior-change, build and Play policy checks. See the API/device matrix.

### 5.1 Layers

| Layer | Responsibility |
|---|---|
| Presentation | Compose screens, navigation, design tokens, accessibility, state rendering |
| App/application | ViewModels, command intake, orchestration, task lifecycle, approval workflow |
| Domain | Typed use cases, agent contracts, permissions policy, data rules, power/recovery state |
| Data | Local repositories, schema/migrations, task checkpoints, preferences, audit events |
| Platform | Android permissions, lifecycle, foreground work, notification listener, audio, files, camera, device adapters |
| Local intelligence | Model registry/adapters, local inference scheduler, ASR/VAD/TTS, language detection and retrieval |
| Operations | Diagnostics, privacy-safe logs, crash-safe state, backup/export, self-repair sandbox and own-repo Git actions |

### 5.2 Proposed source layout

Use the proposed FILE_TREE as the canonical repository tree. The implementation packages should map to:

- app/navigation and ui: screens, shared Compose components, theme, accessibility and state.
- core: lifecycle, orchestrator, approval, permission and policy.
- domain: entities, use cases, repository interfaces, typed contracts and state machines.
- data: local database, DataStore, file access, migrations, checkpoint and export.
- security: Android Keystore, authentication boundary, redaction, local vault and authorization.
- ai: model manifests, local runtime adapters, inference scheduler and language router.
- voice: audio focus/session, VAD, wake-word adapter, ASR, TTS and normalization.
- agents: Agent Manager, contracts, supervisors and 22 specialist adapters.
- tasks: planner, scheduler, execution, checkpoints and cancellation.
- tools: local adapters, tool registry, policy, web research and own-repo Git.
- memory: ingestion, indexing, retrieval, retention and user controls.
- notifications: incoming listener adapter, outgoing notifications, rules and privacy filters.
- device/location: capability discovery and narrow Android API adapters.
- power/recovery/observability: power governor, diagnostics, recovery, events, metrics and audit.
- test/androidTest: local unit tests and instrumented/UI/device tests.

The logical tree is a plan, not an instruction to create empty folders. AI Studio may produce a different file arrangement; any accepted difference must be reflected in FILE_TREE, ARCHITECTURE and this plan before merge.

## 6. Data, account and network design

### 6.1 Local-first baseline

- No account, login, Google Sign-In or cloud profile in the initial Android baseline.
- Conversation history, app preferences, tasks, approved memory and audit metadata stay within the Android app's local data boundary.
- Use a local database abstraction; Room is a candidate requiring exact version/license/migration review. DataStore is a preferences candidate. Neither is approved until added to the tool/dependency registry.
- Android app sandbox is the default filesystem boundary. Use Android Keystore-backed encryption for separately classified sensitive records; finalize database/vault encryption only after threat-model and library-license review.
- Export is explicit, scoped and user-triggered. Import verifies file type, schema version and integrity before applying.
- Delete/forget flows state exactly which local records, indexes and derived metadata are removed.
- No private prompt, transcript, notification body, OTP, location history or Vault content goes to analytics/logging.

### 6.2 Network policy

Default deny. A network feature needs an owner-triggered use case, exact destination, data classification, privacy disclosure, timeout, retry/backoff, redaction, offline behavior and tests.

Allowed future non-inference route candidates:
- Mobius public web research when the user explicitly requests it; query contents should be minimized and private conversation/Vault context must not be sent.
- GitHub API operations for the JARVIS repository only, using protected credentials and preview-first diffs.
- Explicit user-selected update/package/model downloads only after version, source, license, checksum, security and storage review.

Prohibited:
- Hosted Gemini/other LLM inference in the installed app.
- Automatic remote fallback when local AI fails or is too slow.
- Firebase AI Logic or direct Gemini API calls in the baseline.
- Hidden telemetry, analytics, crash uploads or silent cloud memory sync.
- API keys, tokens or secrets embedded in APK/source/logs.

## 7. Local AI and model plan

The installed/verified model count remains zero in the existing registry. Do not invent a model or imply a model was installed because the UI displays a candidate.

Implement adapters first:
1. ModelManifestReader and provenance validation.
2. Runtime capability detection (ABI, CPU/GPU/NPU, RAM, storage, supported formats).
3. InferenceScheduler with memory/thermal/battery limits.
4. Lazy load, cancel, unload and process-death cleanup.
5. Offline-only routing and network-block tests.
6. Model health, checksum and license status UI.

Then evaluate candidates separately for each task: chat/reasoning, code generation, ASR, VAD/wake-word, TTS, embeddings and reranking. A model suitable for ASR is not an assistant LLM; a code model is not a compiler; a runtime is not a model. Require exact model artifact, tokenizer, weights, code, dataset and license records separately. Large-model training on the target handset is not assumed feasible.

## 8. Voice, languages and interaction

- Hindi, English and Hinglish are mandatory product goals.
- Support Roman and Devanagari Hinglish, sentence-level code-switching, names, dates, numbers and technical words.
- First reliable speech flow is visible push-to-talk → local ASR → intent/policy → task → local TTS.
- Include stop/interrupt, audio focus, transcript correction, silence/error states and typed fallback.
- Always-on wake-word is a later opt-in experiment, not a launch promise. It requires device-specific power measurement and legal foreground-service/permission paths.
- Do not start microphone capture covertly or after the OS denies access. No lock-screen bypass.

## 9. Android permissions, services and lifecycle

- Ask just in time, only after a user starts a feature; explain why and provide a usable denied fallback.
- Microphone: RECORD_AUDIO only for a visible/authorized session. Foreground microphone work must follow current service-type and while-in-use restrictions.
- Notifications: POST_NOTIFICATIONS for outgoing notifications where required; NotificationListenerService requires the user to enable notification access in Android Settings.
- Incoming notification actions are available only when the source notification exposes an open intent, dismissal handle or RemoteInput action.
- Camera/location/contacts/media access is feature-specific and revoked gracefully.
- Files: prefer system picker / Storage Access Framework and user-selected content.
- AccessibilityService, exact alarms, draw-over-apps and background location are special access, not ordinary runtime grants; do not request them during first-run setup unless a concrete, approved feature requires them.
- A normal app cannot promise unrestricted background survival, arbitrary microphone starts, bypassing process controls or rebooting the whole device.
- Android 12+ restricts starting foreground services from the background; Android 14+ adds service-type and while-in-use permission checks. This must be tested on API 33 and newer as well as the actual OEM device.
- Android Doze and App Standby defer background CPU/network activity. Use event-driven and bounded work, not polling or permanent wake locks.

## 10. Power modes and task scheduling

Keep the existing five-state model:
- Deep Sleep: no active local model; wait for permitted events.
- Watch: only approved lightweight event handling.
- Active: visible interaction and short response work.
- Task: bounded task execution with progress, cancellation, checkpoint and resource budget.
- Recovery: diagnostics and least-destructive JARVIS component recovery.

Do not claim “zero battery impact”. Record device/build/battery level/temperature, idle baseline, screen/radio state, duration, CPU/RAM, wake locks and measured drain. Stop or checkpoint nonessential jobs under low-battery/thermal pressure. Unload models when no active task requires them.

## 11. AI Studio development workflow

1. Open Google AI Studio Build mode and start a new app.
2. Select the explicit “Build an Android app” option/chip. Do not accept the default web-app path.
3. Use the plan in this repository and copy the starter prompt from GOOGLE_AI_STUDIO_MASTER_BUILD_PROMPT.md.
4. Generate only the current milestone. Begin with the native app shell; do not ask the agent to build every JARVIS feature in one uncontrolled generation.
5. Inspect the generated Code view and full file list. Confirm Kotlin/Compose and native Android structure; reject React/WebView and unexpected cloud services.
6. Run the in-browser Android emulator. Check build output, navigation and only the actions actually implemented.
7. Use emulator screenshots/visual feedback to refine spacing, contrast, Devanagari layout and real interaction states.
8. Connect GitHub two-way sync only to a dedicated feature branch for this plan. Verify the branch name and compare diff before accepting any push. Never link a workflow that writes directly to main.
9. If branch-scoped sync is unavailable or ambiguous, export ZIP and apply it locally on a dedicated Git branch; never overwrite the repository from an unreviewed ZIP.
10. Export or sync the source, inspect the complete diff, run a clean Android Studio/Gradle build and appropriate lint/unit/UI tests, then push the reviewed changes.
11. Install on the actual target device only after emulator checks; use the documented device audit and test matrix.
12. After each milestone, update feature state and logs. Stop and report blockers; do not proceed to the next milestone on failed tests.
13. Play Store/internal testing is a later release activity and requires an explicit owner release decision, reviewed package identity, signing and completed release checklist.

## 12. Implementation milestones and exit gates

| Phase | Scope | Exit gate |
|---|---|---|
| P0 — Plan and toolchain | Owner review, device audit, current AI Studio workflow, package/build/version research | Plan approved; target device and tool versions documented; no app code implied |
| P1 — Native shell | Compose app entry, theme, navigation foundation, first-run language choice, Home and Settings basics | AI Studio build succeeds; no web wrapper; core screens work; no fake actions |
| P2 — Local data | Local preferences, schema/repository interfaces, migration/export plan, audit events | Persistence/restart tests; migration tests; data stays local |
| P3 — Permission Center | Just-in-time grant/revoke/recheck flows, capability states and denied fallbacks | Grant/deny/revoke tests on emulator and physical device |
| P4 — Assistant core | Typed commands, language normalization, task model, policy/approval gate, result/error states | Deterministic use-case tests; no hosted inference route |
| P5 — Local model runtime | Model manifests, resource governor, local runtime adapter, load/unload | Exact model/runtime approval, offline proof, memory/latency/power evidence |
| P6 — Voice | Push-to-talk, local ASR/TTS, interruption and Hindi/English/Hinglish | Language/noise/offline/device tests; wake-word remains separate |
| P7 — Agents and coding | Agent contracts, Agent Manager, Mobius research boundary, A-07 plan integration | Typed contract tests; permissions and sandbox checks; no unapproved tools |
| P8 — Phone, notifications and memory | Notification listener, safe exposed actions, selected device adapters, local memory | OS permission, source-action and privacy tests |
| P9 — Power, Vault and recovery | Five power modes, secure local vault, diagnostics, JARVIS-only recovery | Fault-injection, privacy and real-device resource tests |
| P10 — Hardening/release | Regression, accessibility, security, offline, SBOM, licensing, signing and rollback | All release gates pass; owner acceptance and release approval |

A phase is not complete because Google AI Studio says “done”. It is complete only when the exact branch commit, test command/output, device evidence and changed-file audit are recorded in JARVIS.

## 13. Required test strategy

- Build: clean build from the exported/synced source with a documented Gradle wrapper and pinned tool versions.
- Static: lint, formatting, dependency/license checks, secret scan and manifest permission review.
- Unit: reducers/state machines, command routing, language normalization, permission policy, agent contracts, repository/data layer and power policy.
- UI: every visible button/action, navigation, denied permission, offline/error/loading/empty states, keyboard, TalkBack, font scaling and Hindi/Hinglish.
- Integration: typed command pipeline; local model load/unload; ASR→intent→task→TTS; notifications; local DB/migrations; task checkpoints; recovery.
- Emulator: supported Android API configurations, orientation, font scaling, screen sizes and permission states.
- Physical device: exact target model/build; open/minimized/background/screen-off/locked/Doze/Battery Saver/process death/reboot; low RAM/storage; audio routing; thermal/power.
- Network: block all inference endpoints and verify assistant never silently falls back to cloud; verify any approved non-inference route only sends minimum required public data.
- Security/privacy: no embedded API keys/tokens, no private content in logs, no unauthorized filesystem/process/network access, revocation behavior and lock-screen privacy.
- Release: no unresolved Critical/High defects, SBOM and licenses complete, rollback tested and owner approval recorded.

Every result must distinguish NOT RUN, BLOCKED, FAIL and PASS. An emulator build does not prove actual-device functionality.

## 14. Release and distribution

- Keep debug artifacts out of public repository unless expressly approved; do not commit secrets, signing keystores or private local configuration.
- Package/application ID remains TBD until owner approval; temporary build IDs must never be mistaken for the final Play identity.
- Debug builds are for controlled testing. Release signing material must be stored outside Git and handled through a reviewed process.
- No Play Store upload, production listing, paid service activation or public release is part of this plan.
- An AI Studio internal testing path can be evaluated only after all release checklist gates and owner approval.
- Maintain a reproducible source snapshot, commit SHA, dependency SBOM, license notices, model manifest, changelog and rollback plan.

## 15. Open decisions (do not silently decide)

- Final package/application ID and display-name treatment.
- Confirmed current target phone and exact Android/Funtouch build.
- Minimum supported Android API and target SDK, after current official policy review.
- Kotlin/AGP/Gradle/Compose versions generated by AI Studio and pinned after review.
- Local database/encryption library and backup/export details.
- First approved local assistant, ASR, VAD, TTS and embedding models.
- Background service strategy and any wake-word eligibility.
- Which phone capabilities enter the first release.
- Whether any remote sync is ever desired; it is not part of the baseline.
- Windows companion scope after Android stability.

## 16. Evidence references

- SRC-021: Google AI Studio Build mode documentation.
- SRC-022: Firebase integration for AI Studio Android apps.
- SRC-023: Google Codelab — build and publish an Android app with AI Studio.
- SRC-024: Google Developers Blog — full-stack Android apps in AI Studio (17 November 2026).
- SRC-025: Google Cloud Gemini API key security guidance.
- SRC-026–SRC-031: Android API and product source snippets for FGS background restrictions, Doze, NotificationListenerService, POST_NOTIFICATIONS, FGS service types and native Android app support.

See SOURCE_CATALOG.md and RESEARCH_SESSION_LOG.md for exact URLs, source type and access evidence.

## 17. Current truth

This is a complete planning baseline for building the JARVIS Android app through Google AI Studio. It does not mean AI Studio has generated the app. No AndroidManifest, Gradle project, APK/AAB, runtime, local model, language pack, Firebase project, permission grant or physical-device test has been created/approved by adding this plan.


## 4A. Android API and POCO M6 5G compatibility update — 2026-12-25

The canonical compatibility contract is [Android Version and POCO M6 5G Compatibility Matrix](ANDROID/ANDROID_VERSION_AND_POCO_M6_5G_COMPATIBILITY_MATRIX.md) (JREQ-066).

- **Priority device:** POCO M6 5G India. Actual model/SKU, RAM/storage, installed Android/API, HyperOS build, patch level and ABI still require a read-only audit from the handset.
- **Proposed API baseline:** minSdk API 24 (Android 7.0), based on current AndroidX default minSdk guidance. API 21–23 (Android 5–6) remain a legacy evaluation lane, not a promised first-release support tier.
- **Latest stable API researched:** Android 17 / API 37. compileSdk and targetSdk API 37 remain candidates, not locked values. Recheck Play target API policy before any submission.
- **Coverage:** Android API 21–37 is mapped, with automated API-image smoke coverage, selected transition-API full regression and later OEM/device expansion: Pixel/AOSP, Xiaomi/POCO, Samsung, vivo, OPPO/realme, Motorola, tablets and foldables.
- **On-device AI:** current ML Kit GenAI custom-generation/agent support table does not list POCO M6 5G. Do not assume Gemini Nano eligibility from Android version alone. The app must run core typed/local workflows without a GenAI model; a CPU-first local model is only a candidate until license, memory, latency, thermal and battery tests pass. No hosted inference fallback.
- **Truth state:** no handset was connected; no ADB audit, APK install, emulator run, model benchmark or physical-device test was performed for this planning change.


## 18. Superseding development-tool eligibility and handoff correction — 2026-12-25

**Important service eligibility:** Google's official help lists Google AI Studio as an 18+ service (SRC-053). This repository therefore places the AI Studio starter prompt and direct AI Studio workflow on HOLD for this teen owner. Do not use another person's account, bypass age gates or follow the old prompt document. The earlier step-by-step AI Studio instructions above are retained as historical planning context only and are superseded by this notice.

The Android product plan remains valid and tool-neutral: native Kotlin + Jetpack Compose, local-first runtime, reviewed code, reproducible build, tests and POCO-first validation. An eligible developer can follow the tool-neutral contract in NATIVE_ANDROID_CODE_STUDIO_IMPLEMENTATION_SPEC.md and ANDROID_RUNTIME_AND_LANGUAGE_PACK_IMPLEMENTATION_PLAN.md using an age-appropriate, authorized Android development environment. No AI Studio prompt or access procedure is supplied in this repository update.

Current Android-specific export/sync limitations must be verified from current official documentation before any future use; do not assume Android source export supports the same connectors as web applications. Safe project handoff should preserve a local reviewable Git branch and complete diff.

## 19. Coding Studio and language bundle implementation checkpoint — 2026-12-25

The detailed coding and runtime contracts are now maintained separately:
- ANDROID_RUNTIME_AND_LANGUAGE_PACK_IMPLEMENTATION_PLAN.md
- ANDROID_LANGUAGE_TOOLCHAIN_BUNDLE_MATRIX.md
- TOOL_AND_FEATURE_IMPLEMENTATION_MAP.md
- PYTHON_ANDROID_RUNTIME_INTEGRATION.md
- NATIVE_ANDROID_CODE_STUDIO_IMPLEMENTATION_SPEC.md
- ../TREES/CODING_EXECUTION_RUNTIME_TREE.md

Python/Chaquopy 17.2.0 + Python 3.13 is the first Android runtime candidate. Gradle must package the interpreter into the APK; Python binaries are not stored in Git. The repository contains a candidate manifest, app-module Gradle template, empty third-party requirements lock, standard-library probe and test fixture. They are NOT an installed or built runtime. QuickJS, SQL lab and other language runtimes are also candidates only.

JREQ-067 captures the complete native Coding Studio, feature/tool adapters, pack contracts and safe execution requirement. The dedicated subsystem tree count is 29; unique owner requirements are JREQ-001–JREQ-067. All implementations remain PLANNED until source, build, tests and real-device evidence prove otherwise.


## Owner correction — exactly three delivery phases; AI Studio held (2026-12-25)

This correction supersedes the earlier P0–P10 milestone table as the top-level delivery sequence. JARVIS has exactly three project phases and no fourth:
1. Phase 1 — Python Mind + Local AI Engine.
2. Phase 2 — Native Android + SD-Card Portability + Voice/Device Identity.
3. Phase 3 — Full Integration + Cross-Device Verification + Release.

The older P0–P10 labels are work-item references only and must be mapped into those three phases; they must not be represented as additional phases. The canonical full requirements, SD-card layout, Python/native bridge, memory/learning rules, speaker profile and 50-test-per-phase lists are in [THREE_PHASE_MASTER_PLAN.md](../PHASES/THREE_PHASE_MASTER_PLAN.md).

**Google AI Studio workflow remains ON HOLD** under the repository's SRC-053 18+ eligibility rule. Do not generate/use a Google AI Studio prompt for this owner. This is a tool-neutral native Android plan; Kotlin/Jetpack Compose remains the app target and no hosted inference is allowed.

SD-card capacity and actual phone hardware have not been measured. This correction does not shrink features or choose a final model size. No Android source, APK, model, voice asset or device test is created by this planning amendment.
