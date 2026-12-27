# MARK 37 — JARVIS Android App Improvement Architecture & Agent Instructions

**Document type:** Engineering blueprint and AI-agent work instructions  
**Repository:** `thevloger2024/JARVIS`  
**Repository snapshot reviewed:** `main` at `5e30edeb6fbe3e5a151efed8f269c3713a65fcda` (2026-12-26)  
**Target:** Native Android application (`app/`)  
**Architecture style:** Local-first, offline-first, modular, capability-gated, testable  
**Status:** Proposed engineering blueprint and agent instructions; documentation only, not an implementation claim  
**Top-level delivery rule:** Preserve the project's exactly three phases. This document adds no fourth phase.

---

## 1. Purpose

Improve the existing JARVIS Android application without replacing its Kotlin + Jetpack Compose foundation, breaking existing workflows, weakening security, or claiming that unavailable features work.

The Android application must be a dependable host and controller for JARVIS. It owns the user experience, Android lifecycle, permissions, local data access, device adapters, and user approvals. It must not become a second, competing AI brain. The Python JARVIS Brain remains the canonical orchestration implementation when its runtime integration is approved and verified.

### Product principles

1. Android-first; Windows remains a separate later companion implementation.
2. Local-first and offline-first. No hosted LLM inference, no Firebase AI Logic, no silent cloud fallback, and no hidden telemetry.
3. Real capability state only. A screen must never show `Ready` merely because a design, manifest, interface, mock, or test double exists.
4. Least privilege. Every platform capability requires a declared permission/capability check and a clear denied/unavailable state.
5. Power and memory are design constraints measured on real hardware, not marketing claims.
6. ASSET-007 remains the only default Main Assistant voice identity. No generic Android TTS, hosted TTS, or alternate voice substitution.
7. User data, voice references, speaker profiles, private keys, and model weights stay outside public Git.
8. All changes are traceable from owner requirement to source files, tests, audit entry, commit, and PR.

---

## 2. Current implementation baseline observed

The current `main` branch contains a native Android source tree built with Kotlin, Jetpack Compose, and Material 3. It includes a main activity/navigation shell, a large `JarvisViewModel`, screen components, local SQLite helper, DataStore preferences, device/permission-related adapters, notification bridge, local model manager, vault encryption, SD-card archive code, power advisory logic, voice contracts, and JVM/Robolectric tests.

The following are important boundaries in the current source:

| Area | Current observation | Improvement implication |
|---|---|---|
| UI | Compose screens and navigation exist | Improve screen/state boundaries; do not replace the native UI stack |
| State | `JarvisViewModel` coordinates many services and database operations | Split by feature/use-case boundaries; avoid turning the ViewModel into the application service locator |
| Brain | Android currently creates `KotlinOfflineBrainBridge` | Keep this clearly marked as a deterministic/limited adapter; avoid presenting it as the full Python Mind |
| Inference | `UnavailableLocalInferenceEngine` reports model unavailable | Keep honest unavailable state until an approved runtime and model are actually integrated |
| Models | `LocalModelManager` validates manifests, file names, hashes, resource estimates, and staging | Separate staging/verification from actual model loading and inference |
| Voice | `VoiceService` has ASSET-007 identity checks and injectable backend contracts | Wire a real local backend only after offline, rights, language, and device gates pass |
| ASSET-007 | `voice-profile.json` records the reference path and explicitly says synthesis backend is not installed | Do not assume the encrypted source is present in the latest `main` tree just because the profile names it |
| Vault | `VaultCrypto` attempts Android Keystore AES-GCM but currently contains a deterministic package-name-derived fallback key | Remove the insecure fallback; fail closed if Keystore cannot provide the key |
| Permissions | Manifest intentionally has no `INTERNET` permission; microphone and notifications are declared | Keep internet absent unless a separate owner-approved requirement and security review changes this |
| Release signing | `app/build.gradle.kts` currently assigns the debug signing configuration to release | Remove debug-key release signing; introduce an owner-controlled release signing process |
| Python Brain | `brain/jarvis_brain/` exists separately | The Android host needs a narrow, versioned bridge; the Python runtime must not be assumed installed |
| Testing | Kotlin/Robolectric and Python/Voice Kit tests exist | Keep contract, app, integration, hardware, and voice-quality evidence separate |

**Important:** this document is based on source and repository records reviewed for the planning task. It is not a fresh Gradle build, device run, security penetration test, or physical voice test. Before implementation, re-check the current `main` SHA, exact files, current PRs, and CI results.

---

## 3. Target architecture

Use a layered architecture with strict dependency direction. UI depends on application contracts. Application use cases depend on domain contracts. Platform/data/AI implementations are injected through interfaces. Domain code must not import Android UI classes or concrete Android services.

```mermaid
flowchart TB
    OWNER[Owner / User]
    subgraph UI[Presentation — Jetpack Compose]
      NAV[Navigation & App Shell]
      SCREENS[Feature Screens]
      VM[Feature ViewModels / UI State]
      COMPONENTS[Accessible UI Components]
    end
    subgraph APP[Application Layer]
      COMMAND[Command Entry Use Case]
      TASKS[Task Coordinator]
      APPROVAL[Permission & Approval Gate]
      FEATURES[Feature Use Cases]
      STATUS[Capability / Health Aggregator]
    end
    subgraph DOMAIN[Domain Contracts]
      MODELS[Typed Domain Models]
      POLICY[Policy & Risk Rules]
      PORTS[Repository / Engine / Platform Interfaces]
      EVENTS[Task & Audit Events]
    end
    subgraph INTEL[Intelligence Layer]
      PY[Python JARVIS Brain Adapter]
      RULES[Deterministic Local Command Adapter]
      MODEL[Local Inference Engine Adapter]
      AGENTS[Agent & Tool Broker]
      MEMORY[Context / Memory / Knowledge]
    end
    subgraph PLATFORM[Android Platform Adapters]
      AUDIO[Audio / ASR / TTS]
      PERM[Android Permissions & Capabilities]
      DEVICE[Device / Battery / Thermal]
      NOTIFY[Notifications]
      STORAGE[SAF / SQLite / DataStore / SD]
      IDENTITY[Keystore / Installation Identity]
      BACKGROUND[WorkManager / Foreground Work]
    end
    subgraph OPS[Operations & Quality]
      LOGS[Redacted Diagnostics / Audit]
      RECOVERY[Recovery Coordinator]
      TESTS[Contract / Unit / UI / Integration / Device Tests]
    end
    OWNER --> NAV
    NAV --> SCREENS --> VM --> FEATURES
    COMPONENTS --> SCREENS
    VM --> COMMAND
    COMMAND --> APPROVAL
    APPROVAL --> TASKS
    FEATURES --> PORTS
    TASKS --> PORTS
    PORTS --> PY
    PORTS --> RULES
    PORTS --> MODEL
    PY --> AGENTS
    PY --> MEMORY
    FEATURES --> AUDIO
    FEATURES --> PERM
    FEATURES --> DEVICE
    FEATURES --> NOTIFY
    FEATURES --> STORAGE
    FEATURES --> IDENTITY
    TASKS --> BACKGROUND
    DOMAIN --> POLICY
    APP --> EVENTS
    FEATURES --> STATUS
    APP --> LOGS
    PLATFORM --> LOGS
    LOGS --> RECOVERY
    TESTS -. verifies .-> UI
    TESTS -. verifies .-> APP
    TESTS -. verifies .-> INTEL
    TESTS -. verifies .-> PLATFORM
```

### Dependency rules

- `ui/**` may depend on `application/**` contracts and UI/domain models only.
- `application/**` may depend on `domain/**` and injected ports, never concrete Compose screens.
- `domain/**` must be pure Kotlin where practical. No Android `Context`, Activity, View, Compose, or database implementation imports.
- `data/**`, `platform/**`, `ai/**`, and `voice/**` implement domain/application interfaces.
- `brain/` remains an independent Python package. Android accesses it only through a narrow adapter contract, not by duplicating its internals in Kotlin.
- No layer may bypass the policy/approval gate to invoke a sensitive Android action.

---

## 4. Recommended Android source organization

Keep the existing Gradle project and package identity unless a separately reviewed migration is approved. Introduce structure incrementally; do not bulk-move all files in one risky commit.

```text
app/src/main/java/com/example/
  MainActivity.kt
  app/
    JarvisApplication.kt
    AppContainer.kt                 # small composition root / dependency wiring
  navigation/
    AppNavHost.kt
    AppDestination.kt
    NavigationState.kt
  core/
    result/                         # typed Result / error envelope
    state/                          # common async and capability states
    time/
    logging/                        # redacted event interface
  domain/
    model/                          # Task, Agent, Device, Voice, Model, Permission
    policy/                         # risk, approval, network, privacy decisions
    ports/                          # repository and service interfaces
    usecase/                        # command/task/voice/vault/model use cases
  feature/
    home/
    assistant/
    agents/
    activity/
    device/
    models/
    voice/
    memory/
    coding/
    vault/
    diagnostics/
    settings/
  data/
    localdb/
    preferences/
    repository/
    archive/
    migration/
  platform/
    permissions/
    audio/
    notifications/
    deviceaudit/
    storage/
    lifecycle/
    packageinstall/
  ai/
    contracts/
    brainbridge/
    inference/
    models/
    tools/
  voice/
    contract/
    asset007/
    enrollment/
    playback/
  security/
    keystore/
    identity/
    vault/
    redaction/
  power/
  recovery/
```

This is a target organization, not authorization to create empty packages or move every current class immediately. First make small, tested extractions from `JarvisViewModel` and current platform classes.

---

## 5. Core runtime flows

### 5.1 User command flow

```text
Compose input
  -> CommandEntryUseCase
  -> normalize input while preserving original text
  -> detect Hindi / English / Hinglish and code-switching
  -> deterministic intent or Python Mind request
  -> policy and capability evaluation
  -> plan / task record
  -> owner approval when required
  -> bounded agent or Android platform adapter
  -> validate result and provenance
  -> persist permitted task event
  -> render response and optional ASSET-007 speech
```

Rules:
- Unknown intent must not invent a tool or report success.
- Long operations must not run on the main thread.
- Every task has a stable task ID, creation time, owner request, status, cancellation token, and safe checkpoint when resumable.
- A new command must not silently cancel an unrelated running task. Task concurrency and resource limits are handled by the Task Coordinator.
- A high-risk action must wait for an explicit owner approval bound to the exact action/arguments.

### 5.2 Brain and inference boundary

Create one stable, versioned Android-facing contract, for example:

- `processCommand(request): Flow<BrainEvent>`
- `getHealth(): BrainHealth`
- `cancelTask(taskId)`
- `close()`

`BrainEvent` should be a typed sealed model: `Accepted`, `Progress`, `PartialText`, `ToolApprovalRequired`, `ToolStarted`, `ToolCompleted`, `Warning`, `Failed`, `Cancelled`, and `Completed`.

The contract must carry request/task IDs, language metadata, source/provenance metadata, and an explicit runtime/model status. Do not expose raw Python objects or untrusted model tool calls directly to Android platform APIs.

Implementation sequence:
1. Keep the current deterministic Kotlin adapter explicitly labelled as limited fallback/command adapter; it must not claim LLM reasoning.
2. Complete and test the Phase 1 Python Mind/runtime contracts independently.
3. Select a Python-on-Android bridge only after exact AGP/Kotlin/NDK/API/ABI/license/resource review and owner approval. A candidate such as Chaquopy is not an installed runtime merely because a build template exists.
4. Implement a fake adapter for deterministic Android UI tests and a real adapter behind the same interface.
5. Add integration tests for cancellation, streaming, process recreation, malformed events, timeouts, unavailable model, and zero-cloud behavior.

The actual local inference engine is separate from the Python Mind. `UnavailableLocalInferenceEngine` must remain fail-closed until an approved runtime and model have passed the required tests. The model manager verifies/stages files; it is not itself an inference engine.

### 5.3 Task coordinator

Task states:

`QUEUED -> VALIDATING -> WAITING_FOR_PERMISSION / WAITING_FOR_APPROVAL -> RUNNING -> STREAMING -> COMPLETED`

Terminal or exceptional states:

`FAILED`, `CANCELLED`, `BLOCKED`, `PAUSED`, `RECOVERY_REQUIRED`.

Requirements:
- Persist task metadata and status transitions.
- Do not persist sensitive prompts or notification contents in generic logs.
- Bound concurrent CPU/memory-heavy jobs.
- Support cancel, pause where safe, resume from validated checkpoint, and retry only for explicitly retryable errors.
- Resource governor may defer heavy tasks under low memory, thermal pressure, or battery saver.
- Use WorkManager for deferrable persistent work; use a foreground service only where Android policy and a user-visible ongoing task justify it. No permanent microphone polling or unjustified wake locks.

---

## 6. UI and user-experience improvements

Keep Material 3 and the project's restrained Liquid Glass treatment. Prioritize clarity, speed, accessibility, and truthful state over decorative effects.

### 6.1 Global app shell

- One navigation source of truth; avoid duplicated route strings.
- Predictable back behavior and restored navigation after process recreation.
- Responsive layouts for narrow phones and larger screens without changing the product into a web app.
- Consistent app-level snackbar/error presentation, but detailed failures remain accessible in Diagnostics.
- Loading, empty, permission-required, offline, blocked, degraded, and error states for every data-backed screen.

### 6.2 Screen responsibilities

| Screen | Primary responsibility | Required improvement |
|---|---|---|
| Home | Quick status and entry points | Show real brain/model/voice/permission/device states; no decorative fake readiness |
| Assistant | Conversation and active task | Streaming, stop/cancel, task continuation, source/warning indicator, accessible input |
| Agents | Specialist visibility | Show functional ID, responsibility, availability, current task, and why disabled |
| Activity | Task/alert/audit history | Filters, status timeline, retry/cancel where valid, privacy-safe details |
| Device | Platform capability | Actual permission, battery, thermal, memory, storage and OS capability status |
| Models | Local model inventory | Candidate vs installed vs verified; checksum/license/space/RAM/backend facts |
| Voice | Voice identity and synthesis | ASSET-007 identity, backend state, language support, permission/rights, test sample only when real backend is available |
| Memory | Owner-controlled memory | Provenance, edit, delete, retention and export controls |
| Coding Studio | Safe coding workspace | Keep editor, parser, runtime, compiler and debugger statuses separate; no fake Run button |
| Private Vault | Protected private data | Clear lock/unlock state and fail-closed Keystore errors |
| Diagnostics | Troubleshooting | Actionable error code, component, task ID, timestamp and safe remediation |
| Settings | Owner preferences | Explain permission, privacy, power, language and retention choices |

### 6.3 UI state model

Use explicit state rather than unrelated booleans wherever possible:

- `Loading`
- `Ready(data)` — only after a real service returns verified availability
- `Empty`
- `PermissionRequired(permission, rationale)`
- `Unavailable(reason)`
- `Blocked(reason, nextSafeAction)`
- `Degraded(reason, supportedCapabilities)`
- `Error(errorId, retryable)`

A candidate model is not `Ready`. A test fake is not a production backend. A saved voice reference is not a speech synthesizer.

### 6.4 Accessibility and visual quality

- Every icon-only button has a localized content description.
- Use scalable text and respect system font scaling.
- Provide minimum touch target sizes and visible focus states.
- Check contrast in both light and dark themes.
- Do not communicate status through color alone; include text/icon semantics.
- Support TalkBack reading order and keyboard navigation where applicable.
- Avoid large animations, blur-heavy surfaces, constant shimmer, and background effects that waste GPU/battery.

---

## 7. Voice architecture — ASSET-007 only

Voice responsibilities must be separated:

1. Audio capture and permission lifecycle.
2. Local ASR and VAD (separate model/runtime contracts).
3. Owner speaker verification/enrollment (not sole authentication).
4. TTS synthesis provider.
5. Audio focus, playback, interruptions, routing, and cleanup.

For Main Assistant TTS:
- `voiceAssetId` must equal `ASSET-007`.
- Provider status must report `offlineOnly=true`, `rightsVerified=true`, and actual model/backend identity before synthesis.
- Require the exact owner-selected encrypted reference to exist and pass checksum/decryption validation if the chosen backend needs it.
- Never use Android system TTS, hosted TTS, Piper generic voices, or ASSET-008/009 as silent fallback.
- If no valid local backend is available, return a typed `VOICE_BACKEND_UNAVAILABLE` / `BLOCKED` state.
- Treat Hindi, English, and Hinglish support as separate capabilities; test each language and mixed-language utterances.
- Keep reference transcript, plaintext audio, key, embeddings, training data, and generated owner voice samples outside Git.

The current ASSET-007 profile indicates that the synthesis backend is not installed. A real backend injection and real offline playback test are mandatory before showing `Ready`.

---

## 8. Data, storage, and synchronization

Use separate stores for separate data classes:

| Data | Store | Rules |
|---|---|---|
| UI preferences | DataStore | Non-sensitive preferences only |
| Tasks, alerts, audit metadata | Local database | Versioned migrations; redact content |
| Owner memory | Dedicated memory repository | Consent, provenance, retention, edit/delete/export |
| Vault notes | Encrypted file/database payload | Android Keystore key only; fail closed on Keystore errors |
| Model files | SAF-selected SD location + app-private staging | Manifest, hash, license, free-space and compatibility checks |
| ASSET-007 encrypted reference | Private app storage / documented encrypted import path | Never put unlock key or plaintext source in Git |
| Speaker profile | Encrypted private storage | Voice is not sole authentication; delete/re-enroll support |
| Logs | Redacted event store | No secrets, OTPs, raw audio, full private prompts, or vault payloads |

### Storage rules

- Use Storage Access Framework for user-selected external storage; persist URI access only when Android grants it.
- Treat SD as persistent storage, not RAM.
- Detect absent, ejected, read-only, full, corrupt, or permission-revoked card states.
- Use atomic writes, checksums, versioned manifests, and last-known-good snapshots.
- Never delete a valid source archive as a side effect of staging or recovery.
- Stage only after explicit owner selection and sufficient free-space/resource checks.

---

## 9. Security, privacy, and permissions

### Mandatory corrections

**Vault key handling:** Remove the deterministic package-name-derived AES key fallback from `VaultCrypto`. If Android Keystore access or key creation fails, return a typed error and keep the Vault locked. Do not derive a replacement key from public app constants. Add tests for Keystore unavailable, key invalidated, corrupt ciphertext, wrong authentication tag, and successful recovery without plaintext leakage.

**Release signing:** Remove the debug keystore from the release build configuration. Release signing must use an owner-controlled local/CI secret mechanism outside Git, with a documented certificate fingerprint and recovery plan. Do not commit a signing key or password.

**Network policy:** Keep `INTERNET` absent from the Android manifest for the initial local-only app. Any future network capability requires a separate owner decision, narrow destinations, data-flow review, manifest diff, security review, and offline tests. Hosted AI inference remains prohibited.

**Permission gate:** Every action checks permission and runtime capability immediately before execution. Handle denial, revocation, unsupported hardware, OEM restriction, and user cancellation distinctly. Do not request broad permissions “just in case.”

**Untrusted content:** User input, model output, imported manifests, archive filenames, external text and tool arguments are untrusted. Validate schemas, lengths, identifiers, path boundaries, MIME types, checksums and resource limits.

### Threat model checklist

- App-private files and Vault cannot be accessed by user code or tool adapters.
- No shell, package manager, root, unrestricted filesystem or credential access.
- No cleartext secrets in logs, crash reports, clipboard, exported JSON or test fixtures.
- No silent permission escalation or hidden background microphone access.
- Tool broker allowlists exact tool IDs and typed arguments.
- Sensitive actions require an approval token bound to action ID, target and arguments.
- Imported archives defend against path traversal, symlink escape, decompression bombs and oversized files.
- Keystore invalidation and device restore are explicit states; do not silently replace keys and pretend data is recoverable.

---

## 10. Power, memory, and Android lifecycle

- Default to a low-power idle state.
- Load model/runtime components lazily and unload them when safe.
- Avoid polling loops, persistent wake locks, and permanent background microphone capture.
- Use Android lifecycle-aware collection for UI state.
- Use a bounded executor/dispatcher for CPU-heavy work; never block the main thread.
- Cancel child jobs when a screen-scoped operation is no longer valid; persist user tasks in the Task Coordinator when they must outlive the screen.
- Observe battery saver, thermal status, available memory, storage pressure, and audio focus.
- Defer optional/heavy work under low battery, severe thermal state, or low memory.
- Never claim performance improvements without measurements on the audited target phone.

Measurements required on each target device:

- Cold and warm launch time.
- App idle CPU/RAM and active task peak RAM.
- Model load/unload time and peak memory.
- First-token latency and tokens/second for a real model.
- ASR/TTS latency and memory.
- Battery drain over a defined workload.
- Thermal rise and throttling behavior.
- SD read/write throughput and interrupted-write recovery.

---

## 11. Error handling and diagnostics

Use typed errors across module boundaries. At minimum:

- `PERMISSION_REQUIRED`
- `CAPABILITY_UNSUPPORTED`
- `MODEL_NOT_INSTALLED`
- `MODEL_CHECKSUM_MISMATCH`
- `INFERENCE_RUNTIME_UNAVAILABLE`
- `BRAIN_BRIDGE_UNAVAILABLE`
- `VOICE_ASSET_MISSING`
- `VOICE_BACKEND_UNAVAILABLE`
- `KEYSTORE_UNAVAILABLE`
- `VAULT_AUTHENTICATION_FAILED`
- `STORAGE_NOT_AVAILABLE`
- `STORAGE_READ_ONLY`
- `STORAGE_FULL`
- `TASK_CANCELLED`
- `RESOURCE_LIMIT_REACHED`
- `POLICY_DENIED`
- `UNKNOWN_INTERNAL_ERROR`

Every error record should contain UTC timestamp, local display time, task ID, component ID, device installation ID, error ID, severity, retryability, and redacted context. Never include secrets, raw audio, OTPs, private memory contents, or complete vault payloads.

Recovery must restart the smallest affected JARVIS component. It must not factory-reset the phone, wipe user data, blindly replace model files, or force-update Git state.

---

## 12. Testing and acceptance strategy

Tests must be layered and labelled correctly:

1. Pure JVM unit tests for domain policies, use cases, parsers and state reducers.
2. Robolectric tests for Android adapter behavior that can be represented reliably in JVM.
3. Compose UI tests for navigation, semantics, empty/loading/error states and real button wiring.
4. Integration tests for database/repository/bridge/service coordination.
5. Instrumented emulator tests for Android permission and lifecycle behavior.
6. Physical-device tests for audio, battery, thermal, OEM background behavior, SD card, Keystore, and model execution.
7. Private human voice-quality review for ASSET-007; fake provider tests are not voice-quality evidence.

### Minimum regression gates for each app change

- Compile the affected Kotlin source and run relevant unit tests.
- Run the full existing Android unit/Robolectric suite when feasible.
- Run Python Brain and Voice Kit tests when a shared contract or corresponding package changes.
- Run Compose UI tests for screen/navigation/button changes.
- Inspect merged manifest and dependency diff.
- Verify no `INTERNET`, hosted AI, alternate voice fallback, debug release signing, secrets, or unrelated repository paths were introduced.
- Record NOT RUN / BLOCKED honestly when hardware or a required model is unavailable.

### Feature acceptance rule

Use the repository's state ladder:

`PLANNED -> IMPLEMENTED -> TESTED -> VERIFIED`

Use `BLOCKED` with exact evidence when a required capability cannot be tested or used. `VERIFIED` requires automated evidence plus target-device/user acceptance where the requirement demands it.

Do not renumber, merge, delete, or silently defer canonical Phase 1/2/3 tests. Preserve the requirement that each of the three phases has at least 50 distinct acceptance tests.

---

## 13. Prioritized Android improvement backlog

This is a priority order for engineering work, not a new project phase.

### P0 — Correctness and trust blockers

1. Remove deterministic Vault key fallback; fail closed on Keystore failure.
2. Remove debug signing from release configuration.
3. Reconcile `voice-profile.json` with the actual encrypted ASSET-007 file delivery state; do not claim the file is present unless the current Git tree proves it.
4. Keep Main Assistant voice in `BLOCKED` until a real ASSET-007 backend is injected and offline audio tests pass.
5. Keep LLM/inference unavailable until an approved runtime and real model are installed and verified.
6. Reconcile stale registries and documentation (including the requirement count) with the live `main` source and append-only logs.

### P1 — App maintainability and UX foundation

1. Extract a small application composition root from `MainActivity`/`JarvisViewModel`.
2. Split the large `JarvisViewModel` into feature-scoped ViewModels/use cases incrementally.
3. Standardize UI state and typed error presentation.
4. Add stable navigation destinations and navigation/process restoration tests.
5. Audit every visible button for a real action, permission check, loading state, failure state and cancellation behavior.
6. Add TalkBack labels, scalable text, contrast and touch-target regression tests.

### P2 — Core Android host integration

1. Stabilize the Brain bridge contract and versioning.
2. Integrate Python Brain only after Phase 1 exit requirements and the runtime packaging gate are proven.
3. Keep model manager, inference engine, model registry and runtime health as separate components.
4. Add task orchestration with streaming, cancellation, bounded concurrency and safe checkpoints.
5. Add permission/capability aggregator for all device actions.

### P3 — Platform capability completion

1. Finish user-selected SD archive/restore, interrupted-write recovery, and device identity handling.
2. Complete notification actions only for OS/source-app actions actually exposed.
3. Complete ASSET-007 local Hindi test, then separate English/Hinglish support gates.
4. Complete owner voice enrollment and manual fallback without using voice as sole authentication.
5. Add real phone/OS/OEM lifecycle and power measurements.

### P4 — Release readiness

1. Clean reproducible build from a fresh checkout.
2. Full security, privacy, SBOM, license, and secret scans.
3. All required acceptance tests and practical stress repeats.
4. Audited device compatibility matrix; no universal Android compatibility claims.
5. Owner-approved signing/release process, APK SHA-256, certificate fingerprint, rollback, and release audit.

---

## 14. Mandatory AI coding-agent instructions

The following block is intended to be copied into the task prompt of every AI coding agent or contributor working on the JARVIS Android application.

> **PROJECT:** MARK 37 — JARVIS (`thevloger2024/JARVIS`) only.
>
> **READ FIRST:** `AGENTS.md`, `PROJECT_RULES.md`, `MARK_PROJECT_REGISTRY.md`, `README.md`, `docs/AI_AGENT_START_HERE.md`, `docs/MASTER_PLAN.md`, `docs/REQUIREMENTS.md`, `docs/REGISTRIES/OWNER_REQUIREMENTS_REGISTER.md`, `docs/ARCHITECTURE.md`, `docs/TREES/00_TREE_INDEX.md`, `docs/TREES/SYSTEM_COVERAGE_MATRIX.md`, the exact Android screen/platform plans, and relevant current logs/tests.
>
> **SCOPE:** Improve the existing native Kotlin + Jetpack Compose Android application. Do not create a web app, React wrapper, WebView, or replacement application. Preserve the Android-first/local-first product architecture and exactly three top-level delivery phases.
>
> **REPOSITORY ISOLATION:** Work only in `thevloger2024/JARVIS`. Never inspect, modify, copy, import, train on, or reuse another MARK repository's source, data, assets, models, credentials, workflows, or history. In particular, keep CHITRA/MARK 38 separate from JARVIS/MARK 37.
>
> **GIT SAFETY:** Do not run `git pull` in this workflow. Read the exact remote `main` SHA and required files through the approved GitHub connection, then create a new JARVIS-only feature branch from a verified base. Never write directly to `main`, force-push, hard-reset, discard unknown changes, or overwrite a contributor's work. Push only a tested feature branch and open/update a PR. If the remote branch head has changed, stop and rebase/reconcile through a reviewed safe process; do not guess or force the update.
>
> **OFFLINE POLICY:** Do not add hosted LLM inference, Gemini API calls, Firebase AI Logic, cloud memory, hidden telemetry, cloud TTS, or silent network fallback. Keep Android `INTERNET` permission absent unless the owner separately approves a narrowly scoped network requirement and its security review.
>
> **VOICE POLICY:** ASSET-007 is the only default Main Assistant voice identity. Never substitute generic Android TTS, Piper generic voice, hosted TTS, ASSET-008, or ASSET-009. If the real local ASSET-007 backend is unavailable, return `BLOCKED/UNAVAILABLE`. Do not claim voice quality from mock-provider tests or synthetic training fixtures.
>
> **SECURITY:** Remove insecure fallback key paths; Vault must fail closed if Android Keystore is unavailable or invalidated. Never commit passwords, tokens, signing keys, private voice files, plaintext audio, transcripts, embeddings, private memory, model weights, or caches. Do not give user code or tools access to Vault, credentials, arbitrary shell, root, or unrestricted filesystem/network.
>
> **IMPLEMENTATION:** Make one small, reviewable, requirement-linked change at a time. Preserve public contracts unless a migration is explicitly planned and tested. Keep UI, domain, application, platform, data, Python Brain, inference runtime, and voice provider responsibilities separate. Use typed interfaces, structured state, bounded work, cancellation, lifecycle-aware collection, and permission checks before actions.
>
> **NO FAKE FEATURES:** A button must invoke a real implemented use case or clearly show `PLANNED`, `BLOCKED`, `UNAVAILABLE`, or `PERMISSION_REQUIRED`. A model catalog is not an installed model; a model manager is not an inference engine; a saved reference is not a TTS backend; a mock is not a device test.
>
> **TESTING:** Run the smallest relevant tests first, then the broader Android/JVM/Robolectric/Compose tests as appropriate. Run Python Brain/Voice Kit tests when their contracts change. Do not mark tests PASS unless commands actually ran and output was inspected. Physical phone, SD, audio, OEM, battery, thermal and voice-quality tests must remain `NOT RUN` or `BLOCKED` until performed on the real target device.
>
> **DOCUMENTATION:** For every code/config/UI/dependency change, update the exact affected plan/tree/registry/index and append timestamped records to `docs/LOGS/CHANGELOG.md`, `CHANGE_AUDIT.md`, `TESTING_HISTORY.md`, and `SESSION_AND_WORK_LOG.md`. Update bug/repair/recovery/Git/release records when relevant. Preserve append-only history; corrections must supersede, not erase, old records.
>
> **TRACEABILITY:** Record owner requirement IDs (`JREQ-*`), affected screen/action IDs, files, dependency/source/license information, tests, exact command and environment, test results, branch, base SHA, commit SHA, PR URL, and remaining blockers.
>
> **STOP CONDITIONS:** Stop before changing permissions, network policy, encryption/key handling, signing, database schema, model/runtime/dependency selection, owner voice assets, release configuration, or cross-repository scope if the exact approved requirement/decision is unclear. Record the exact blocker rather than inventing approval.
>
> **FINAL REPORT:** State exactly what changed, what passed, what was not run, what remains blocked, and the feature state (`PLANNED`, `IMPLEMENTED`, `TESTED`, `VERIFIED`, or `BLOCKED`). Never claim the entire JARVIS app is complete from a partial screen or contract test.

---

## 15. Definition of done for an Android improvement

A change is complete only when all applicable items below are satisfied:

- [ ] The change is linked to the correct `JREQ-*` requirement and an accepted decision.
- [ ] Existing app behavior and required workflows are preserved.
- [ ] UI action is connected to a real use case and has loading/error/blocked/cancel states.
- [ ] Permission/capability and resource checks happen before execution.
- [ ] No unauthorized network route, cloud fallback, voice fallback, or secret is introduced.
- [ ] Relevant unit, Robolectric, Compose UI, integration, and/or device tests ran and results are recorded.
- [ ] Manifest, Gradle, dependency, license, SBOM, and signing diffs were reviewed when relevant.
- [ ] Accessibility and light/dark theme behavior are checked for UI changes.
- [ ] Relevant plans, trees, registries, index, and append-only logs are updated.
- [ ] Feature status reflects actual evidence; hardware-blocked tests remain blocked/not run.
- [ ] A reviewed feature branch, commit, PR, and exact base/head SHAs are recorded.

---

## 16. First recommended implementation slice

Do not begin with a complete UI redesign or broad file reorganization. Start with a small trust-and-state improvement slice:

1. Fix the Vault Keystore fallback and add fail-closed regression tests.
2. Fix release signing configuration so debug credentials cannot sign a release build.
3. Add a single app capability/health state contract that distinguishes Python Brain, LLM runtime, installed model, ASSET-007 reference, TTS backend, microphone permission, notification permission, SD availability, and device-audit status.
4. Update Home, Models, Voice, Device, and Diagnostics screens to consume that real capability state. Remove any misleading readiness labels.
5. Add Compose tests for unavailable/blocked/permission-required states and verify every visible action.
6. Update requirements/feature registry and append-only logs in the same PR.

This first slice improves security and user trust without pretending the LLM or ASSET-007 TTS runtime is already available. After it passes review, continue with the next smallest requirement-linked change.

---

## 17. Repository references

- Repository: https://github.com/thevloger2024/JARVIS
- AI-agent instructions: `AGENTS.md`
- Hard project rules: `PROJECT_RULES.md`
- Main onboarding route: `docs/AI_AGENT_START_HERE.md`
- Master plan: `docs/MASTER_PLAN.md`
- Architecture baseline: `docs/ARCHITECTURE.md`
- Android acceptance matrix: `docs/ANDROID/ANDROID_IMPLEMENTATION_ACCEPTANCE_MATRIX.md`
- Android lifecycle/background plan: `docs/ANDROID/ANDROID_LIFECYCLE_AND_BACKGROUND_PLAN.md`
- Permission matrix: `docs/ANDROID/PERMISSION_MATRIX.md`
- Three-phase master plan: `docs/PHASES/THREE_PHASE_MASTER_PLAN.md`
- Phase 1 work package: `docs/PHASES/PHASE_1_IMPLEMENTATION_WORK_PACKAGE.md`
- Phase 2 work package: `docs/PHASES/PHASE_2_IMPLEMENTATION_WORK_PACKAGE.md`
- Phase 3 work package: `docs/PHASES/PHASE_3_IMPLEMENTATION_WORK_PACKAGE.md`
- Owner requirements: `docs/REGISTRIES/OWNER_REQUIREMENTS_REGISTER.md`
- Feature registry: `docs/REGISTRIES/FEATURE_REGISTRY.md`
- Testing history: `docs/LOGS/TESTING_HISTORY.md`
- Current Android source root: `app/src/main/java/com/example/`