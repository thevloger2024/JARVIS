# JARVIS Architecture Baseline
Status: PLANNED — architecture boundary, not implementation proof.
Priority: Android first; Windows is a later companion target.

## High-level layers
1. Presentation: familiar Android navigation, screens, accessible components and explicit UI state.
2. Application: command handling, task lifecycle, orchestration, agent routing, approval gate and result validation.
3. Domain: permission policy, task contracts, memory policy, notification policy, power states, recovery states and audit rules.
4. Platform adapters: Android lifecycle, notification listener, foreground work where legally/OS supported, audio, location, files, camera, contacts and supported phone capabilities.
5. Local intelligence: model registry, model adapters, inference scheduler, local memory/retrieval, ASR, VAD, wake-word and TTS adapters.
6. Data: encrypted/appropriate local storage, preferences, task checkpoints, user-controlled memory, event/audit store and model metadata.
7. Operations: diagnostics, telemetry with privacy redaction, backups/checkpoints, self-repair sandbox and own-repository Git manager.

## Main command path
Owner input → input normalization/language detection → intent and policy check → permission/capability check → task plan → approved agent/tool selection → bounded execution → result validation → text/speech response → audit event.

No agent may bypass policy or permissions. High-risk actions require owner approval. Tools expose narrow typed contracts and timeouts; model output is untrusted input and must be validated before action.

## Voice path
Audio session (explicitly enabled) → VAD → local ASR → transcript normalization → language/code-switch detection → assistant/agent routing → local TTS → audio focus/interruption handling. Push-to-talk is the baseline fallback. Continuous listening is not promised; hardware, OS and battery testing decide availability.

## Trust and data boundaries
- Private voice, conversation, vault and location data stay local by default.
- No hosted AI inference endpoint and no silent cloud fallback.
- Network access is deny-by-default for assistant inference; any future non-inference network tool must have a documented purpose, permission, destination, data classification and owner-approved policy.
- Secrets live in OS-protected storage or a secure local vault, never in source control or logs.
- Notification content is sensitive; generic logs contain IDs/status, not message bodies or OTPs.
- Model weights, runtime code, datasets and licenses have separate provenance records.

## Lifecycle and power
Deep Sleep is the default idle state. Work wakes on a permitted event or bounded user-requested task. Components are loaded lazily and unloaded when safe. Android Doze, background-start limits, OEM task management, audio constraints and user permission choices are authoritative. No permanent polling or unjustified wake locks.

## Failure and recovery
Failures move to explicit states: unavailable, permission-required, resource-limited, offline, degraded, failed or recovering. Recovery snapshots safe state, restarts the smallest affected JARVIS component, verifies health and reports. It never performs factory reset, database wipe, blind pull or mass update.

## Android / Windows boundary
Android owns the first product experience, local data contract and permission-aware device adapters. Windows is a separately planned companion implementation after Android stabilization; shared interfaces may be specified later, but no Windows code is in this baseline.

## Architecture decision gates
Before coding: confirm device/OS audit; choose package and build toolchain; approve database and encryption approach; pin dependency versions/licenses; validate UI tree; define no-cloud network tests; get owner review of first screens. No unapproved candidate is an installed dependency.


## Coding Agent architecture extension (A-07) — PLANNED

A-07 sits above modular Language Pack and tool adapters. It uses project discovery, language/version detection, code planning, local code-model inference (model not selected), parser/LSP navigation, approved compiler/interpreter/test tools, an isolated code sandbox, diff review and an evidence-backed tutor/experience service. Code generation and code execution are separate trust boundaries. The toolchain is deny-by-default for network access and has no access to Vault/credentials. See the three coding trees and docs/CODING. No coding implementation, model or toolchain is installed.

## Native Android development architecture — PLANNED (Google AI Studio workflow on hold)
- The app is a native Kotlin + Jetpack Compose Android product. Google AI Studio Build mode is a development-time authoring, generation and preview tool; it is not a runtime service inside the installed APK.
- Source flow: owner-approved phase → eligible and authorized native Android development environment → full source/manifest/Gradle/dependency review → emulator preview → reviewed GitHub sync to a dedicated JARVIS branch or ZIP export/local Git import → clean Android Studio/Gradle build and tests → PR review.
- The app uses local-first repositories, project-owned orchestration and on-device model adapters. Hosted Gemini inference, Firebase AI Logic, cloud Auth/Firestore, Cloud Run, analytics and silent telemetry are not part of the initial architecture.
- Code-generation and execution remain separate trust boundaries. No development tool may sync directly to main or silently install unreviewed dependencies. Google AI Studio prompts/use are on hold because its official age requirement is 18+ (SRC-053).
- The detailed stage gates are in [Google AI Studio Android App Master Plan](ANDROID/GOOGLE_AI_STUDIO_ANDROID_APP_MASTER_PLAN.md) and the [acceptance matrix](ANDROID/ANDROID_IMPLEMENTATION_ACCEPTANCE_MATRIX.md).
- The incremental app-layer, Compose state, capability, security, lifecycle and contributor guidance is in [Android App Improvement Architecture & Agent Instructions](ANDROID/ANDROID_APP_IMPROVEMENT_ARCHITECTURE_AND_AGENT_INSTRUCTIONS.md). It is a proposal and does not create a fourth delivery phase.


## Android Coding Studio and runtime bundle architecture — JREQ-067

The Coding Studio is a dedicated native app feature, not a single shell command panel. It includes a scoped workspace, editor, per-language pack registry, diagnostics, local coding agent/tutor, Run/Test Center, package/license/SBOM center and verified experience ledger.

Tool flow: UI action → typed request → workspace and pack validation → owner approval where required → ToolPolicyBroker → isolated ExecutionBroker worker → bounded output/diagnostics → result validation → local audit. The local coding model proposes source/patches but does not own direct shell, file, network, Vault or credential access.

The runtime registry must distinguish source-only, parse/format/static-analysis, build-host, interpreter, compiler, transpiler and query-engine capability. The first Android interpreter candidate is Python via Chaquopy 17.2.0 / Python 3.13, packaged into the APK at build time. JavaScript/QuickJS and disposable SQL are separate spikes. C/C++ NDK builds are for JARVIS-owned native libraries at developer build time, not arbitrary phone compilation.

All catalog packs remain L0 until exact tool/version/license/API/ABI, package, sandbox, security and language test evidence exists. The machine-readable catalog is toolchains/catalog/language-packs.json. POCO M6 5G is the first physical-device validation target.


## Python Mind + local inference engine + portable Android host (JREQ-068–JREQ-078) — PLANNED

- Python owns the project brain/orchestration: language routing, context assembly, intent/task planning, policy checks, typed tool broker, memory retrieval, output validation, learning ledger and diagnostics.
- The LLM's learned weights and tokenizer are separate model artifacts; a native local inference runtime performs tensor/token calculations and manages context/KV cache, load/unload, cancellation and backend selection.
- Kotlin/Jetpack Compose owns Android UI, lifecycle, SAF, audio, permissions, Keystore, notifications, scheduling and device adapters. The Python brain uses a narrow bridge to Android/native inference interfaces; it does not receive arbitrary shell, credential, Vault or unrestricted filesystem access.
- LiteRT-LM Android Kotlin API and llama.cpp Android are runtime candidates only. A controlled CPU-first comparison and physical target benchmark decide the primary runtime. GPU/NPU use is not inferred from chipset brand or a framework matrix.
- The SD card is the portable home for the model archive and durable exportable memory/voice/device/profile snapshots. An internal transactional working cache may exist only for active sessions and must display unsynced status if the card is absent. SAF root restrictions, card ejection, private model staging and uninstall behavior are explicit design cases.
- Each app installation receives a random JARVIS UUID and Keystore-scoped key. The portable registry stores public metadata/fingerprint, never private keys or IMEI/serial. A second phone is a new installation until explicitly restored/trusted.
- Owner voice enrollment is explicit and one-time by default; store an encrypted speaker template, not raw audio. Voice identification is not authentication for sensitive actions. Keep manual fallback and user-controlled re-enrollment.
- Usage-based improvement means approved memory and verified experience records first. It is not automatic model-weight training. LoRA/PEFT remains a separately researched, reversible offline option.
- The exact three phase structure and at least 50 tests per phase are canonical in [the Three-Phase Master Plan](PHASES/THREE_PHASE_MASTER_PLAN.md). Current state remains PLANNED; no app/engine/model/APK test has passed.


## Canonical Python Mind source location

The core Python brain's source-of-truth package is `brain/jarvis_brain/` with tests under `brain/tests/`. The native Android host lives under `app/src/main/kotlin/<approved-package>/`; its local inference adapters belong in the app's `ai/runtime/` package. The existing `toolchains/python/` folder is for A-07 coding-language pack/runtime fixtures only and must not be confused with the core JARVIS brain. See [the canonical file tree](TREES/FILE_TREE.md) and [three-phase plan](PHASES/THREE_PHASE_MASTER_PLAN.md). No such app/brain source modules have been created yet.

---

## Phase 1 Implemented Architecture Layer — 2026-12-25 (UTC)

The Phase 1 pure Python 3.11 stdlib brain (`brain/jarvis_brain/`) implements the documented Phase 1 pipeline independently of the frozen Turn 1 Android app (`app/`) and isolated from the A-07 coding fixture (`toolchains/python/`):

`RawRequest` → `InputParser` → `LanguageRouter` (+ `entities.py`, `route_with_context`) → `ContextBuilder` / `ContextStore` (`PrivacyClass`, `redact_bundle`) → `IntentRouter` / `TaskPlanner` → `PolicyEvaluator` (`PolicyAuditRecord`, escalation denial) → `ModelRuntimeManager` (`UnavailableModelAdapter` default / `FakeContractModelAdapter` test-only) → `ToolBroker` (timeout, cancellation, output schema, `ToolAuditRecord`) → `MemoryStore` / `KnowledgeStore` / `ExperienceLedger` → `OutputFormatter` + `DiagnosticsService` (`ResourceMetrics`, corrupt-model recovery).

**Truth Status:** `IMPLEMENTED` / `TESTED (contract scope only — 67/67 PASS)`. Native Android bridge (Phase 2), real inference weights, and hardware verification remain `PLANNED` / `BLOCKED`.


## Termux-inspired Developer Environment and safe Git service — JREQ-081 (PLANNED)

Code Studio may host a JARVIS-owned terminal-like typed command console and persistent app-private project workspace. The console is not a general shell: exact command IDs route to WorkspaceFileAdapter or GitAdapter through ToolPolicyBroker and a bounded worker. No `sh -c`, arbitrary executable, root, package manager, runtime download, Vault or credential access is exposed to model/user code. Git remote operations are a separate GitWorkflowCoordinator + GitCredentialBroker path and are restricted to the canonical JARVIS repository. The first Git engine candidate is JGit; native Git is secondary; neither is approved/installed. See [the dedicated plan](CODING/TERMUX_STYLE_DEVELOPER_ENVIRONMENT_AND_GIT_PLAN.md) and [tree](TREES/DEVELOPER_ENVIRONMENT_GIT_TREE.md).
