# Developer Environment and Git Sync Tree

**Status:** PLANNED design only; no terminal runtime, Git engine or remote sync implementation is claimed.  
**Requirement:** JREQ-081.  
**Canonical plan:** [Termux-Inspired Developer Environment and Safe Git Plan](../CODING/TERMUX_STYLE_DEVELOPER_ENVIRONMENT_AND_GIT_PLAN.md).

```text
CODE STUDIO / DEVELOPER ENVIRONMENT
├── Developer Environment screen
│   ├── Workspace selector (JARVIS repository only)
│   ├── Terminal Console (allowlisted typed commands, not arbitrary shell)
│   ├── Command history / job progress / cancel / bounded output
│   ├── Workspace file explorer
│   └── Capability state / toolchain availability
├── Workspace subsystem
│   ├── App-private worktree + .git object database
│   ├── Canonical path resolver / symlink guard
│   ├── SAF import/export bridge (not live execution root)
│   └── Quota / checkpoint / recovery
├── Command policy subsystem
│   ├── Exact command grammar and schema
│   ├── Command/action allowlist
│   ├── ToolPolicyBroker approval and risk gates
│   ├── Resource / output / timeout limits
│   └── Structured audit + redaction
├── Git service
│   ├── Repository identity / remote allowlist
│   ├── Status / log / branch / diff
│   ├── Stage selected paths / commit
│   ├── Fetch + ahead/behind preview
│   ├── Safe pull / fast-forward-only / conflict stop
│   ├── Push reviewed feature branches (never force)
│   └── Draft PR creation (no auto-merge)
├── Authentication and transport
│   ├── GitHub App selected-repository grant
│   ├── Short-lived token lifecycle / revoke / refresh
│   ├── Keystore-backed protected secret material
│   ├── TLS / SSH verification
│   └── Git-only network allowlist (host/method/data scope)
├── Worker / runtime boundary
│   ├── JGit candidate adapter
│   ├── Pinned native Git candidate adapter
│   ├── Isolated worker candidate + adversarial proof
│   ├── No raw shell / no package manager / no root
│   └── No Vault / credentials / unrelated app permissions
└── Quality and operations
    ├── Cancellation / process-death recovery
    ├── CPU / RAM / disk / thermal / battery budgets
    ├── Secret and supply-chain scans
    ├── POCO M6 5G + API/OEM verification
    └── Append-only Git / change / test evidence
```

## Service contracts

| ID | Service | Responsibility | Trust rule |
|---|---|---|---|
| DEV-ENV-001 | WorkspaceRepository | Owns user-selected JARVIS project root and app-private checkout | No arbitrary filesystem root |
| DEV-ENV-002 | TerminalCommandParser | Converts exact syntax to typed command IDs | Reject shell evaluation, chaining and metacharacters |
| DEV-ENV-003 | CommandRegistry | Maps commands to approved adapters and schemas | Unknown command is denied |
| DEV-ENV-004 | DeveloperEnvironmentFacade | UI session, history, job state and cancellation | No direct shell or remote authority |
| DEV-ENV-005 | GitWorkflowCoordinator | Preflight, fetch, pull preview, commit, push and PR state machine | Owner approval on remote writes |
| DEV-ENV-006 | GitAdapter | Local object/index/ref operations and approved transport | One canonical JARVIS remote |
| DEV-ENV-007 | GitCredentialBroker | Supplies narrowly-scoped short-lived credential capability | Never returned to terminal or source process |
| DEV-ENV-008 | TerminalExecutionWorker | Executes only bounded allowlisted adapters | Isolated process is unverified until adversarial tests pass |
| DEV-ENV-009 | TerminalAuditWriter | Records redacted action metadata and exact outcomes | Never logs secrets or full private output |
| DEV-ENV-010 | WorkspaceTransferBridge | SAF-mediated import/export | URI permission may be revoked or file may move/delete |

## UI actions

- `ACT-CODE-017`: open/close Developer Environment; show real availability and workspace.
- `ACT-CODE-018`: submit a typed allowlisted workspace command.
- `ACT-CODE-019`: cancel a running command and verify cleanup.
- Reuse `ACT-GIT-001` for read-only status/fetch preview/diff; `ACT-GIT-002` for branch/commit/push/PR; `ACT-GIT-003` for pull preview/integration and conflict resolution. Do not create duplicate Git action IDs.

## Git state guarantees

- A fetch must never alter worktree/index.
- A pull must preview first and never overwrite dirty/untracked work silently.
- Fast-forward-only is the default safe path; divergence/conflicts stop for owner choice.
- Push requires exact branch, staged diff, tests, credential/secret scan and owner approval.
- No force-push, reset, clean, direct main/release push or auto-merge.
- All remote operations are JARVIS-only; no other MARK repository is in scope.

## Test families

Command parser/security; path/symlink isolation; bounded output; job cancellation; private workspace/SAF recovery; Git fixture integrity; fetch/pull conflict safety; auth expiry/revocation; push/PR approvals; no-network test; process-death recovery; POCO resource and OEM compatibility. The detailed 36-case inventory is in the canonical plan; all tests are NOT RUN.
