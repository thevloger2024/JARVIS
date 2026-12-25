# Service / Runtime Tree
Status: PLANNED; no Android services or runtime code implemented.

~~~text
ANDROID APP PROCESS
├── Application / lifecycle coordinator
├── Permission Center and capability snapshot
├── Main JARVIS orchestrator
│   ├── Input normalization and intent router
│   ├── Policy / approval gate
│   ├── Conversation context
│   ├── Task scheduler and checkpoint store
│   ├── Agent Manager and specialist adapters
│   └── Result verifier and response composer
├── Local AI engine
│   ├── Model manifest / registry
│   ├── Lazy model loader and safe unloader
│   ├── Inference scheduler and resource guard
│   └── Offline state and network policy
├── Coding runtime — A-07 (PLANNED)
│   ├── Local code-capable model adapter (model not selected)
│   ├── Project/language/version detector
│   ├── Language Pack Manager (manifest, docs and tool adapters)
│   ├── Parser / LSP / symbol index adapters
│   ├── Compiler / interpreter / build / package adapters
│   ├── Formatter / linter / type-check / test / debugger adapters
│   ├── Isolated code execution sandbox and resource governor
│   ├── Diff / code review / rollback verifier
│   ├── Tutor / exercise engine
│   └── Coding Experience Ledger and local approved learning memory
├── Voice runtime
│   ├── Audio session / focus controller
│   ├── VAD and supported low-power wake-word adapter
│   ├── ASR and transcript normalization
│   ├── Language/code-switch detector
│   └── TTS, interruption and playback controller
├── Local memory / knowledge service
├── NotificationListenerService adapter (user-enabled only)
├── Outgoing notification scheduler
├── Android capability adapters (camera, files, location, contacts, calls)
├── Bounded background work coordinator
├── Power mode governor
├── Diagnostics / health monitor
├── Recovery coordinator
├── Self-repair sandbox manager
├── Own-repository Git manager
├── Secure vault / Android Keystore adapter
└── Local event and audit writer
~~~

## Lifecycle rules
Use OS-supported APIs and explicit user access. A normal app cannot promise unrestricted always-on microphone, lock-screen control, arbitrary background starts or full device reboot. Use push-to-talk and foreground/user-visible work where appropriate. Avoid persistent polling. Every worker/service requires purpose, start/stop conditions, permission, notification behavior, timeout, retry/backoff, cancellation, battery budget and process-death recovery.

## Contracts
Each service must define API/events, owning layer, data classification, allowed network destinations (default none), resource budget, failure states, diagnostics, lifecycle tests and removal/rollback procedure.


## Coding runtime constraints

The coding runtime is local-first. Model inference and code execution are separate capabilities: an installed compiler does not provide the AI reasoning model, and a code model does not prove that a compiler/test runner exists. Each adapter needs exact version, license, source, network, resource budget, sandbox policy and tests. All toolchains are PLANNED / NOT INSTALLED until separately approved.

## Android Coding Studio and toolchain runtime services — JREQ-067

- WorkspaceRepository: user-selected project roots and scoped file descriptors only.
- LanguageDetector: file/project markers plus advisory heuristic; user override always available.
- LanguagePackRegistry: schema validation, signature/hash, version, license, ABI/API and truthful capability flags.
- Parser/Lsp/Formatter/Linter/TypeChecker/Build/Test/Debug adapters: independent typed interfaces; no inference from a language-family label.
- ToolPolicyBroker: action allowlist, workspace authorization, risk classification, explicit Run/Install approvals, network default deny and quotas.
- ExecutionBroker: immutable task snapshot, isolated worker candidate, structured IPC, bounded output, timeout, cancellation and cleanup.
- Runtime adapters: Python/Chaquopy candidate; QuickJS candidate; disposable SQLite SQL lab; all remaining entries build-host-only or source-only until independently proven.
- Package/License/SBOM service: exact version/source/license/hash/CVE/dependency graph and rollback records.
- VerifiedLearningLedger: language/version-specific test evidence only; no automatic fine-tuning on private code.

Do not execute user source in the main app process. android:isolatedProcess=true is only a candidate boundary until it passes adversarial tests with the actual interpreter and ABI.


## Python Mind, local inference and portable storage services — PLANNED (2026-12-25)

- Python Brain Service: typed input, language routing, context, intent, planner, memory retrieval, permission policy, task checkpoints, tool broker, output validation and verified-learning ledger.
- Model Runtime Adapter: candidate LiteRT-LM / llama.cpp, tokenizer/template validation, model load/unload, resource scheduling, streaming, cancellation and CPU-first capability selection.
- Python/Native Bridge: narrow typed request/response contract; no arbitrary shell, app permission, credential, Vault or unrestricted file access.
- SD Archive Service: SAF-selected folder, URI grant lifecycle, versioned manifest, encrypted journal/snapshot, checksum, card-health/eject/full/read-only/corrupt handling and restore.
- Device Identity Service: random per-installation UUID and Keystore-scoped key; portable registry exposes only the approved public fingerprint and label.
- Voice Profile Service: explicit one-time enrollment, encrypted speaker template, local identification, manual fallback and deletion/re-enrollment controls.
- Learning Service: owner-approved memory and reproducible experience records; model-weight training is separate and never automatic.
- All items remain PLANNED; exact runtime/model/voice versions and physical-device tests are outstanding.


## Developer Environment and Git services — JREQ-081 (PLANNED)

- DeveloperEnvironmentFacade: terminal session, command history, progress, cancellation and truthful capability states.
- WorkspaceRepository: app-private project root, .git storage, canonical path checks, disk quotas and checkpoints.
- TerminalCommandParser / CommandRegistry: exact typed command grammar; no arbitrary shell evaluation or chaining.
- GitWorkflowCoordinator: read-only status/diff, branch/stage/commit, fetch, pull preview/integration, push and PR state machine.
- GitAdapter: JGit candidate first; native Git secondary; each needs exact provenance, license, API/ABI, size and compatibility evidence.
- GitCredentialBroker: narrow short-lived auth, isolated from code execution and terminal history.
- TerminalExecutionWorker: isolated-process candidate; bounded timeout, CPU/RAM/output/storage/network and cancellation tests required.
- TerminalAuditWriter: sanitized action metadata, approval, branch, path, SHA and outcome; no token/source dump.

All listed services are PLANNED. No shell or Git implementation is added by this tree update.
