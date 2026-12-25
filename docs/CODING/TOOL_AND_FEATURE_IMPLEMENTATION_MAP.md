# Coding Studio Tool and Feature Implementation Map

**Status:** PLANNED. UI controls must be connected to real service contracts and truthful capability states.
**Requirement:** JREQ-067.

| Feature / visible action | Required service or tool adapter | Implementation rule | Acceptance evidence |
|---|---|---|---|
| Project Home / Open / Create | WorkspaceRepository, ProjectTemplateRegistry | User-picked root only; version project schema | create/open/reopen tests |
| File Explorer | ScopedFileRepository | No unrestricted filesystem scan | path-boundary tests |
| Multi-tab editor | EditorStateStore, TextBuffer | Autosave, undo/redo, encoding and crash recovery | edit/reopen/restore tests |
| Syntax highlight | Parser/grammar adapter | Language/version-specific; fallback plain text | fixture snapshots |
| Language detect | GitHub Linguist candidate + file heuristics | Detection is advisory; user can override | mixed-language fixtures |
| Completion / symbol search | LSP client adapter | Server binary/version/license and memory budget required | protocol/latency tests |
| Explain code | LocalModelAdapter + source context builder | No hosted inference or private-source upload | network-block test |
| Generate code | LocalModelAdapter + PatchBuilder | Draft patch first; never auto-overwrite | patch review and rollback tests |
| Edit / refactor | PatchService | File allowlist, diff, undo, conflict detection | before/after regression |
| Find / replace | SearchIndex, EditorBuffer | Project-scoped and cancellable | exact-match and large-file tests |
| Format | FormatterAdapter | Pack/version-specific formatter | formatting corpus |
| Lint / static analysis | LinterAdapter, Semgrep/CodeQL candidates | Scope and rule license verified; explain false positives | SARIF or normalized diagnostics |
| Type check | TypeCheckAdapter | Separate from lint/compiler | known-failure corpus |
| Build / compile | BuildAdapter | Host-only vs phone-execution explicit in pack | exact tool/version/exit-code record |
| Run / REPL | ExecutionBroker + isolated worker | Explicit user approval, no ambient Android permissions | sandbox security suite |
| Stop / Cancel | JobController | Terminate worker and remove temporary data | cancellation/cleanup tests |
| Test runner | TestAdapter | Isolated fixture/project data only | JUnit/pytest/etc. report with provenance |
| Debugger | DebugAdapter | Breakpoint/step support only if actual protocol/runtime exists | debug fixture and process-boundary tests |
| Profiler | ResourceMonitor | CPU/RAM/time/battery; do not overstate phone precision | repeatable measurement report |
| Package manager | LockfileResolver | Resolve at build time only; runtime package downloads disabled | SBOM/license/hash test |
| Runtime manager | PackLifecycleManager | Signed/pinned pack metadata, checksums, rollback | tamper/update rollback tests |
| Documentation | VersionedDocsIndex | Official source URL/version and offline cache license | offline lookup and attribution tests |
| Tutor mode | CurriculumEngine | Hindi/English/Hinglish; explain, exercise, hints, tests | lesson correctness/evaluation |
| Skill/experience | VerifiedLearningLedger | Only reproducible verified outcomes count | evidence linkage and delete/export tests |
| Git diff/status | OwnRepoGitAdapter | JARVIS repo only; no other MARK repositories | repo-scope audit |
| Commit / push / PR | GitApprovalWorkflow | Preview first; test; never auto-merge main | branch/diff/approval log |
| Dependency view | SBOM and LicenseService | Direct/transitive dependency inventory | SBOM and license scan |
| Offline status | NetworkPolicyMonitor | No silent remote execution or AI fallback | blocked-network tests |
| Diagnostics | ErrorIntelligenceAdapter | Redact prompts, tokens, source snippets and paths | redaction fixtures |

## Tool registry and responsibility

- **Editor:** native text buffer; exact Android editor widget selection remains pending license/API/accessibility evaluation.
- **Parsing:** Tree-sitter is a candidate; review each grammar independently.
- **Navigation:** LSP protocol/client candidate; each language server is a separate binary with own license and compatibility record.
- **Static checks:** Semgrep CE, CodeQL and OpenRewrite are research candidates only; language coverage is not universal.
- **Python:** Chaquopy 17.2.0 + Python 3.13 candidate. No external wheels in the first spike.
- **JavaScript:** QuickJS 2026-06-04 candidate; TypeScript compiler is a separate dependency.
- **SQL:** Android SQLite engine for a dedicated disposable lab DB; Room for JARVIS-owned data.
- **Native app libraries:** Android NDK/CMake host build; never run arbitrary user native output in the main app.

## Global execution policy

Every tool adapter is invoked with a typed action object, not an arbitrary shell string. It must declare pack ID/version, workspace capability, input files, output files, network requirement (default none), timeout, output cap, memory/storage limits, user approval, and audit ID. Unknown fields, unlisted commands, unsafe paths, network destinations and undeclared dependencies are rejected.

No feature may be displayed as working until the backend adapter exists. Disabled actions must explain whether the tool is not researched, not approved, not installed, not available on this device, or failed verification.


## Termux-inspired Developer Environment / Git adapters — JREQ-081

| Feature / action | Required adapter | Boundary | Acceptance evidence |
|---|---|---|---|
| Terminal Console | DeveloperEnvironmentFacade + TerminalCommandParser | Typed allowlist only; no shell evaluation | Parser, metacharacter, cancellation and quota tests |
| Workspace navigation | WorkspaceRepository + ScopedFileAdapter | App-private workspace; canonical path and symlink guard | Path traversal and workspace persistence tests |
| Git status/log/branch/diff | GitAdapter + GitWorkflowCoordinator | Canonical JARVIS remote only; local/read-only first | Git fixture parity and state tests |
| Git stage/commit | GitIndexAdapter + ApprovalWorkflow | Selected paths only; tests and secret scan first | Staged diff/commit SHA audit |
| Fetch/pull | GitTransport + PullPreviewService | Explicit network action; dirty/divergent/conflict preview; no overwrite | Fetch non-destructive and pull recovery tests |
| Push/PR | GitTransport + GitCredentialBroker + PR adapter | JARVIS feature branch; short-lived least-privilege token; owner approval; no force/auto-merge | Remote SHA and PR metadata verification |
| Worker and audit | IsolatedExecutionWorker candidate + TerminalAuditWriter | No Vault/secrets/other MARK repos; bounded resources/output | Adversarial process/network/secret tests |
