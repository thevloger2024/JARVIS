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
