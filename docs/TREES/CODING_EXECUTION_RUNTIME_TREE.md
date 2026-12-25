# Coding Execution and Runtime Tree — A-07 / Android

**Status:** PLANNED. Runtime and tool execution require separate security and device verification.
**Owner requirement:** JREQ-067.

~~~text
A-07 Coding Studio
├── Native Compose UI
│   ├── Project Home / file explorer / multi-tab editor
│   ├── Language & Pack Catalog
│   ├── Code Assistant / Tutor / Diagnostics
│   ├── Run Center / Test Center / Output
│   └── License / SBOM / Runtime Settings
├── Workspace & Project Services
│   ├── Scoped file provider / content URI intake
│   ├── Project and language detector
│   ├── Version / build system / package manifest reader
│   ├── Patch builder / diff / undo / checkpoint
│   └── JARVIS-only Git workflow
├── Language Pack Manager
│   ├── Pack manifest / provenance / signature / checksum
│   ├── Parser / grammar / syntax adapter
│   ├── LSP / completion / symbol index
│   ├── Formatter / linter / type checker
│   ├── Compiler / interpreter / query engine
│   ├── Test / debug / profiler
│   └── Documentation / tutorial / exercise data
├── Tool Policy Broker
│   ├── Typed action allowlist
│   ├── User approval / permission / workspace scope
│   ├── Network deny-by-default
│   ├── Resource and time budgets
│   └── Audit and redaction
├── Sandboxed Execution Broker
│   ├── Disposable job workspace
│   ├── Isolated-process worker (candidate; prove first)
│   ├── Structured IPC / bounded output
│   ├── Stop / timeout / cancellation
│   └── Cleanup / fault recovery
├── Runtime Bundles
│   ├── Python / Chaquopy candidate
│   ├── JavaScript / QuickJS candidate
│   ├── SQLite / disposable SQL lab candidate
│   └── Other languages: source-only until separately approved
└── Verified Experience Ledger
    ├── Per language/version/dialect/tool
    ├── Test evidence / errors / reviewed solutions
    ├── Source/license provenance
    └── Owner inspect / correct / export / delete
~~~

## Isolation rules

- Never execute untrusted user code in the main JARVIS process.
- Android isolated service is a candidate boundary only; verify data/ABI/native library behavior with adversarial tests.
- No inherited app permissions, Android APIs, network, arbitrary shell, root, system settings or cross-app access.
- All commands use typed allowlisted adapters. Unknown command/argument/path/network request is rejected.
- Jobs have bounded input/output, execution time, temporary storage and memory profile; they are cancellable and auditable.
- An unavailable/unverified runtime means Run is disabled; editing and explanation may still work.

## Runtime truth

Python, QuickJS and SQLite integrations are only candidates. This tree does not mark them installed. Use the Android runtime plan, language bundle matrix and Python integration plan.


## Termux-inspired Developer Environment / Git — JREQ-081 (PLANNED)

- Terminal Console is a typed allowlisted action interface, not an unrestricted shell; unknown commands and shell operators are rejected.
- WorkspaceRepository owns an app-private Git worktree and object database. SAF is limited to explicit import/export and persisted URI grants.
- GitAdapter (JGit candidate first; pinned native Git secondary) exposes status/log/branch/diff/stage/commit/fetch/pull-preview/push/PR through GitWorkflowCoordinator.
- GitCredentialBroker supplies the minimum short-lived authorization only to remote transport; coding/runtime processes never receive tokens.
- Fetch does not modify the worktree. Pull previews divergence and dirty files, defaults to fast-forward-only on a clean tree, and stops for owner choice on conflicts.
- Remote scope is only the canonical JARVIS repository; no force-push, reset, clean, arbitrary shell, package manager, Vault or other MARK repository.
- See [Developer Environment / Git tree](DEVELOPER_ENVIRONMENT_GIT_TREE.md) and [implementation plan](../CODING/TERMUX_STYLE_DEVELOPER_ENVIRONMENT_AND_GIT_PLAN.md).
