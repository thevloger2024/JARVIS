# Observability / Error Intelligence / Audit Tree
Status: PLANNED — no telemetry, diagnostics pipeline or append-only runtime store exists.

```text
OBSERVABILITY PLANE
├── Event source
│   ├── App lifecycle and process state
│   ├── Task / agent / tool state transitions
│   ├── Model load, inference and resource pressure
│   ├── Voice/audio session and permission state
│   ├── Notification delivery/action outcome
│   ├── Power mode, wake trigger and battery observation
│   ├── Recovery/self-repair and repository operations
│   └── Security, approval and policy decisions
├── Privacy-safe event processor
│   ├── Stable event ID, category, severity and timestamp
│   ├── Actor/component/task/agent correlation IDs
│   ├── Redaction and data-class validation
│   ├── Sampling/rate limit and retention
│   └── No message bodies, OTPs, tokens, raw audio or Vault content
├── Health and metrics
│   ├── Availability / degraded / error state
│   ├── CPU, RAM, storage, thermal and battery
│   ├── Model load latency and inference latency
│   ├── ASR/TTS latency and language quality evidence
│   ├── Wake locks, wake events and background execution
│   └── Test/build/release health
├── Error Intelligence — A-20
│   ├── Normalize and deduplicate error signature
│   ├── Severity, likely scope and reproducibility
│   ├── Link source log, affected versions and known issue
│   ├── Suggest diagnostic next step (not autonomous risky repair)
│   └── Verify fix and record regression test
└── Append-only governance records
    ├── Change audit / decision / session history
    ├── Bug / repair / recovery history
    ├── Test / Git sync / release history
    └── Exportable evidence and integrity checks
```

## Event contract
Timestamp with Asia/Kolkata offset, event ID, actor, component, correlation ID, severity, state transition, redacted data, source evidence, retention class and links to requirement/test/change. Keep user-facing history separate from internal diagnostic events. Related: [Testing tree](TEST_TREE.md), [Database lifecycle tree](DATABASE_STORAGE_LIFECYCLE_TREE.md), repository logs in [docs/LOGS](../LOGS/CHANGE_AUDIT.md).
