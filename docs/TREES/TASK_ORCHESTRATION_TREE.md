# Task Orchestration / Execution Tree
Status: PLANNED — no task engine or execution code exists.
Owner source: JARVIS Master Blueprint v1.0 and owner-approved requirements; see the requirements crosswalk.

```text
OWNER INPUT
├── Text command
├── Explicit voice session / normalized transcript
├── User-selected file or media
├── User-created reminder / schedule
└── Approved system event (never an unbounded background trigger)
    │
    ▼
INPUT GATE
├── Input validation, language/script normalization
├── Intent classification and ambiguity detection
├── User/session context lookup (minimum necessary)
├── Capability + permission snapshot
├── Risk classification and policy decision
└── Explain / ask / refuse / require approval when necessary
    │
    ▼
TASK PLANNER
├── Goal and acceptance criteria
├── Steps, dependencies and execution order
├── Agent/tool selection from allowlisted contracts
├── Resource, battery, network and time budget
├── Deadline, cancellation and retry policy
├── Idempotency key and checkpoint strategy
└── Expected output and verification plan
    │
    ▼
TASK SCHEDULER / STATE MACHINE
├── CREATED → VALIDATING → QUEUED
├── WAITING_PERMISSION / WAITING_OWNER_APPROVAL
├── READY → RUNNING → CHECKPOINTING
├── PAUSED / CANCELLING / RETRY_WAIT
├── SUCCEEDED / FAILED / BLOCKED / CANCELLED / EXPIRED
└── RECOVERY_REQUIRED → RECOVERING → RESUMED or BLOCKED
    │
    ▼
BOUNDED EXECUTION
├── Agent Manager dispatch
├── Typed tool/API call and permission recheck
├── Per-step timeout, quota and resource governor
├── Result/schema validation and untrusted-output handling
├── Progress events and privacy-safe trace
└── Safe interruption, cancellation and checkpoint
    │
    ▼
COMPLETION
├── Verify output against acceptance criteria
├── Store result according to data-retention policy
├── Deliver text / speech / notification if permitted
├── Resume only safe dependent tasks
└── Append task, audit, error and test evidence
```

## Required task contract
Each task record needs: stable task ID, owner/request origin, normalized goal, creation and update timestamps, language, priority, risk, state, steps/dependencies, agent/tool IDs, capability/permission checks, approval record, resource/network budget, deadline, idempotency key, checkpoint reference, cancellation semantics, redacted outcome, verification evidence, retention class and audit links.

## Safety rules
- The model or an agent proposes a plan; policy and permission gates decide whether it may execute.
- No task grants itself permissions, approval or new tools.
- High-risk, destructive, financial, security-sensitive or externally visible actions require the configured owner approval.
- Retries use bounded backoff and idempotency; no infinite loops.
- A timeout or process death must end in a truthful recoverable/failed state, never fabricated success.
- Cancelled or expired tasks must not silently restart.
- Task state transitions require unit, integration, process-death and recovery tests.

Related: [Agent tree](AGENT_TREE.md), [Button/action tree](BUTTON_ACTION_TREE.md), [Service/runtime tree](SERVICE_RUNTIME_TREE.md), [Recovery tree](RECOVERY_TREE.md), [Test tree](TEST_TREE.md), [Database schema](../DATA/DATABASE_SCHEMA.md).


## Coding / learning task branch (A-07)

```text
CODING REQUEST
├── Classify: explain / teach / generate / edit / debug / refactor / test
├── Confirm workspace and JARVIS-only repository boundary
├── Discover languages, versions, frameworks, build tools and tests
├── Resolve approved Language Pack and exact installed toolchain
├── Create bounded plan, file list, acceptance criteria and rollback
├── Execute minimal patch in isolated sandbox
├── Run available formatter / lint / type-check / compiler / tests
├── Review complete diff, security and dependency impact
├── Record evidence in Coding Experience Ledger
└── Report changed files, tests actually run, gaps and next lesson
```

A code task becomes BLOCKED when required toolchains are missing or unsupported. A generated draft may be returned as UNVERIFIED, but cannot be reported as compiled/tested. Skill growth requires reproducible evidence and is scoped to the exact language/version/toolchain. See [Coding Agent Plan](../CODING/CODING_AGENT_AND_LEARNING_PLAN.md).