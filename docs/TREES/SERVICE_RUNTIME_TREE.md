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