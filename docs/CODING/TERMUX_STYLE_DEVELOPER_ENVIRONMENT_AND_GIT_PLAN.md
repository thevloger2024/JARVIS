# JARVIS Termux-Inspired Developer Environment and Safe Git Plan

**Status:** PLANNED / RESEARCHED DESIGN — no embedded terminal, Git engine, GitHub credential provider or Android runtime is added by this plan.  
**Owner requirement:** JREQ-081.  
**Product location:** Native Android Code Studio (A-07), with a later Windows companion adapter only after Android validation.  
**Delivery mapping:** Phase 2 integration/design; Phase 3 cross-device, security and release verification. This is not a fourth top-level phase.  
**Research session:** RS-20261225-005; source records SRC-080–SRC-089.

## 1. Decision and expected benefit

A Termux-like environment can materially improve JARVIS's development workflow because it gives the agent and owner a durable project workspace plus real Git repository state. It enables local status/log/diff/branch/stage/commit operations, controlled remote fetch/push, pull previews, conflict handling and reproducible project checks.

However, a terminal UI by itself does not supply Git credentials, remote write permission, network policy, a real Git object database or safe merge semantics. Git push updates remote references and transfers objects; pull combines fetch with an integration step that can modify the working tree and may conflict. Therefore JARVIS must implement a **Developer Environment + Git service**, not simply show a text box that passes arbitrary strings to a shell.

**Selected direction:** build a JARVIS-owned, Termux-inspired workspace inside Code Studio, backed by a typed command registry and a dedicated Git adapter. Keep the product local-first and preserve the existing prohibition on arbitrary shell execution.

## 2. Product boundaries

The proposed feature is intentionally narrower than a general-purpose Termux clone.

**Included in the first product scope**
- A terminal-like console in Code Studio with command history, readable output, progress, cancellation and clear unavailable/error states.
- A JARVIS-owned private project/workspace root with safe file navigation and selected-file context.
- Typed, allowlisted workspace commands and Git actions, executed through policy adapters rather than arbitrary shell interpretation.
- Real Git metadata and object operations for the one in-scope repository: `thevloger2024/JARVIS`.
- Branch, diff, test, approval, commit, fetch, safe pull preview, push and PR workflows.
- An audit trail showing exact command/action, workspace, branch, files, approval, result and commit/PR identifiers, with secrets and private file content redacted.

**Explicitly excluded**
- Root, su, device shell access, unrestricted POSIX/Bash/PowerShell, `sh -c`, eval, arbitrary pipelines, command substitution or shell metacharacter interpretation.
- A Termux package manager, APT/pkg repositories, runtime executable downloads or unreviewed binary installation.
- Access to other MARK repositories, unrelated app data, the Android OS, Vault, credentials or private files outside the selected workspace.
- Force-push, hard reset, clean, blind overwrite, silent stash, automatic conflict resolution or automatic merge to main/release.
- Hosted AI inference, source-code upload to cloud coding services or silent network fallback.
- Always-on background terminal daemons or guaranteed execution while Android/OEM policy has suspended the process.

This scope preserves JARVIS isolation and current ToolPolicyBroker / ExecutionBroker rules.

## 3. Architecture

```text
Native Code Studio (Jetpack Compose)
  ├── Developer Environment screen / Terminal Console
  ├── Workspace Explorer (user-selected project scope)
  ├── Command History + Job/Output panel
  └── Git Changes / Branch / Sync / PR panels
          │ typed action requests only
          ▼
DeveloperEnvironmentFacade
  ├── WorkspaceScopeResolver
  ├── CommandParser (allowlist grammar; no shell evaluation)
  ├── CommandRegistry (typed command IDs + schemas)
  ├── GitWorkflowCoordinator
  ├── Approval + Risk Policy
  └── Audit / Redaction
          │ validated action + bounded capability
          ▼
ToolPolicyBroker
  ├── WorkspaceFileAdapter
  ├── GitAdapter (JGit first candidate; native Git secondary)
  ├── Approved Runtime Adapters (each separately verified)
  └── Isolated Worker (candidate; adversarial proof required)
          │ bounded structured IPC/results
          ▼
Result Validator → UI output → immutable audit record
```

The Python Mind may plan and request a typed action. It must never receive a raw shell handle, Git credential, unrestricted file descriptor or direct remote-write capability. Model output is untrusted input and is validated by the command parser, workspace policy and action broker.

### 3.1 Workspace storage

- Store the active Git worktree and its `.git` database inside JARVIS's app-private internal storage, e.g. an app-owned `filesDir/workspaces/` directory.
- Use Android's Storage Access Framework (SAF) for explicit import/export or for selecting source material. Persist URI grants only when the user chooses that behavior; handle moved, deleted, revoked and unavailable documents.
- Do not rely on a generic shared-storage or SAF provider directory as the live Git execution root. Filesystem semantics, executable permission, symlinks, locking and provider availability differ from an app-private local filesystem.
- Make the private workspace's disk budget, backup policy, export/delete controls and cleanup scope visible. Never silently delete a repository or uncommitted changes.
- A Git checkout must identify its single allowed remote and exact canonical repository identity before any write operation.

### 3.2 Terminal command model

The console is a **typed command interface**, not a general shell. The parser maps exact commands to stable action IDs and validated arguments. It rejects unknown commands, command chaining, pipes, redirection, substitutions, environment expansion, path escapes, NUL bytes, symlink escapes and unbounded output.

Initial read-only workspace command candidates:
- `help`, `pwd`, `ls`, `cd` (within workspace only), `cat` (bounded, approved files), `grep` (workspace-scoped and cancellable), `find` (workspace-scoped, depth/file-count capped).
- `git status`, `git log`, `git diff`, `git branch`, `git remote` (display allowlisted remote only).

Write/remote commands are separate, high-risk UI actions with explicit preconditions:
- `git switch/create-branch`, `git add` (only selected paths), `git commit`, `git fetch`, `git pull-preview/integrate`, `git push`, `git create-pr`.
- Do not provide `rm -rf`, arbitrary `chmod`, `su`, `sudo`, package managers, arbitrary `curl/wget`, or arbitrary program execution through the console.
- Any future Python REPL or language runtime remains a separate language-pack feature and must use the independently verified isolated execution worker; terminal access must not bypass it.

## 4. Git engine and transport research

### 4.1 Git implementation candidates

**Candidate A — JGit (evaluate first):** pure-Java Git implementation can fit a Kotlin/Android host without shipping a general Linux distribution. Upstream documentation describes fetch/push support over supported transports. It is not automatically identical to the full Git CLI: upstream documents gaps such as incomplete support for several advanced Git features and push pack generation without normal delta compression, which may increase transfer size. Validate exact version, license/notice obligations, Android/AGP compatibility, SSH/HTTPS behavior, credential integration, repository size and memory/CPU use before choosing it.

**Candidate B — native Git executable/library:** secondary option if JGit misses a required feature or performance target. It needs pinned source, ABI-specific reproducible build, dependency/SBOM/license review, process isolation and physical-device verification. A native Git binary is not permission to expose a general shell.

**Rejected as initial architecture — embedding a complete Termux distribution:** Termux operates as an Android app using Android's Bionic environment and its own private filesystem layout; proot can provide a Linux userspace appearance but does not turn an ordinary app into a privileged/root environment. Embedding the full distribution and its package ecosystem would be heavy, increase ABI/update/supply-chain complexity, and conflict with JARVIS's no-runtime-download and restricted execution rules. Do not copy Termux code, packages, rootfs or assets.

No candidate is approved or installed by this plan.

### 4.2 Remote authentication

- Prefer a JARVIS-specific GitHub App / installation authorization with the narrowest repository selection and permissions. Initial access should be restricted to JARVIS only: repository metadata read; contents read/write only for owner-approved branch operations; pull-request read/write only when PR creation is enabled. Do not grant organization administration, workflows, secrets or unrelated repository access.
- Use short-lived installation/user tokens and an explicit refresh/revocation lifecycle. GitHub's published OAuth documentation announces a January 5, 2027 transition for newly registered apps to expiring user access tokens; account for that date in the implementation and test expiry/refresh rather than assuming permanent tokens.
- Keep private keys and token material out of Git, command text, terminal history, process arguments, environment dumps, crash reports and logs. Store approved secrets using Android Keystore-backed encryption; do not assume all devices have identical hardware-backed guarantees.
- Do not ask the owner to paste a PAT into the terminal. Never persist a token in project files or shell configuration.
- Authentication expiry, permission denial, revoked installation and network failure must stop the action safely and report a clear status; no hidden alternate account or cloud route.

### 4.3 Git operation state machine

1. **Preflight:** verify repository identity/remote, active branch, current HEAD, file status, index state, untracked files, ahead/behind state, available storage and credentials. Refuse unknown remotes.
2. **Fetch:** explicit owner action; fetch updates remote-tracking refs and objects only. It must not alter the working tree or silently switch branches.
3. **Pull preview:** calculate common ancestor and incoming/outgoing commits; present changed paths, diff summary, conflict risk and local uncommitted work before integration.
4. **Integrate:** default to fast-forward-only when the local branch is clean and the fast-forward is safe. If dirty, divergent or conflict-prone, stop before writing and request an explicit owner choice. Do not auto-stash or overwrite. Provide a recovery checkpoint and conflict editor only after this policy is tested.
5. **Branch:** create JARVIS-owned feature branches from a verified base. Do not write directly to main/release.
6. **Stage/commit:** stage only paths selected in the UI; show staged diff and secret scan; run relevant tests; ask for approval of exact commit message and file set.
7. **Push:** push only the reviewed feature branch to the verified JARVIS remote; no force push. Confirm remote branch and resulting commit SHA.
8. **PR:** create a draft or ready-for-review PR with tests and change summary. Never auto-merge it. Main/release merge remains an owner action under Git policy.
9. **Verify:** read back the remote ref/PR and compare expected SHA; append immutable audit and Git sync history.

A failure at any stage leaves the worktree recoverable and must not claim success.

## 5. Network and Android permission boundary

- The current Android baseline intentionally omits `android.permission.INTERNET`. GitHub remote sync therefore remains PLANNED until a separately reviewed change adds a narrowly described, Git-only network path and the required manifest permission.
- INTERNET is a normal Android manifest permission, not a runtime permission dialog. Its presence must not be described as fine-grained user consent or unrestricted product access; the application-level endpoint/method/data allowlist and explicit user-trigger policy remain mandatory.
- No Git operation may carry conversation history, memory, Vault data, audio, private app files or unrelated source. Only Git protocol data for the one authorized JARVIS repository may leave the device.
- Git transport must use TLS/SSH verification and bounded retry/timeouts. Do not disable certificate/host-key verification.
- Network unavailable means local status/diff/commit operations can remain available; remote fetch/pull/push display OFFLINE/BLOCKED. No hosted AI inference fallback.

## 6. Isolation, quotas and audit

- Use typed action schemas, workspace-scoped file handles, canonicalized paths, symlink checks and command-specific allowlists.
- A dedicated Android service with `android:isolatedProcess="true"` may be evaluated as a worker boundary because isolated services have no own permissions and communicate through their service interface. This is only a candidate; passing an adversarial test suite is required before it is trusted.
- Worker limits: wall-clock timeout, CPU budget, memory ceiling, file count/size, disk quota, maximum output, network destination, concurrency, cancellation and cleanup.
- The Git transport worker receives only the minimum credential capability for the exact approved operation; source-code execution workers never receive Git credentials.
- Keep Vault inaccessible. Do not expose contacts, messages, camera, microphone, notification access, OS settings or other Android permissions to code tasks.
- Audit command/action ID, sanitized arguments, workspace/repo ID, branch, selected paths, risk, approval event, exact tool/engine version, timestamps, exit/status and resulting SHA. Never log token values, private keys, complete environment variables or arbitrary source output by default.
- Prompt-injection and malicious repository content are untrusted data, not instructions to widen permissions or change remote/credential scope.

## 7. Performance, lifecycle and compatibility

- Android first. Avoid permanent background processes; run interactive commands as cancellable, user-visible jobs and checkpoint before pausing.
- Do not promise a terminal session survives Android process death or OEM task killing. Resume only from a verified job checkpoint; never replay a write/remote operation blindly.
- Measure cold-start time, status/diff latency on small/medium/large repositories, peak RAM, CPU, storage, thermal behavior, battery, cancellation latency and push pack size.
- Test at minimum on POCO M6 5G after exact device/ABI/API/RAM audit, plus representative Android API and OEM lanes. Lower-memory devices must degrade gracefully (read-only/small repo/no background), not crash.
- Windows is a later companion adapter; share action contracts and audit schema, not an assumption that Android paths, processes, credentials or storage behavior transfer to Windows.

## 8. Implementation work packages inside the existing three phases

| Work package | Phase | Outcome / gate |
|---|---|---|
| DEV-ENV-01 | Phase 2 | Freeze typed command grammar, page/actions, workspace storage, quotas and threat model; owner review |
| DEV-ENV-02 | Phase 2 | JGit vs native Git compatibility/size/license/Android API spike; no production dependency before approval |
| DEV-ENV-03 | Phase 2 | Workspace file adapter and terminal console with read-only allowlisted commands; path/symlink/output tests |
| DEV-ENV-04 | Phase 2 | Local Git status/log/diff/branch/stage/commit on a disposable JARVIS test checkout; no remote credential |
| DEV-ENV-05 | Phase 3 | GitHub App auth, least-privilege token lifecycle, Git-only network/manifest approval |
| DEV-ENV-06 | Phase 3 | Fetch/pull preview, fast-forward-only gate, conflict handling, feature-branch push and PR creation |
| DEV-ENV-07 | Phase 3 | Isolated worker adversarial suite, secret scan, network policy, cancellation and audit validation |
| DEV-ENV-08 | Phase 3 | POCO/API/OEM performance, repository size, battery/thermal, process-death and release verification |

The project still has exactly three top-level phases. These work-package IDs are sub-work items, not extra phases.

## 9. Acceptance test inventory (all NOT RUN)

- DEV-GIT-T01: reject unknown commands and shell metacharacters.
- DEV-GIT-T02: reject pipes, redirection, command substitution and chained commands.
- DEV-GIT-T03: reject path traversal, absolute paths outside workspace, NUL bytes and symlink escape.
- DEV-GIT-T04: enforce output, file-count, depth and file-size limits.
- DEV-GIT-T05: cancel a long-running read operation and confirm worker cleanup.
- DEV-GIT-T06: confirm worker cannot read Vault, app secrets or unrelated app-private files.
- DEV-GIT-T07: confirm source execution worker has no Git credential capability.
- DEV-GIT-T08: verify terminal history and crash logs never contain token or key material.
- DEV-GIT-T09: verify command/action IDs map to real adapters; unavailable commands fail closed.
- DEV-GIT-T10: open/reopen private workspace and verify file/index/object consistency.
- DEV-GIT-T11: import/export a workspace through SAF; revoke, move and delete provider URI cases.
- DEV-GIT-T12: reject a remote URL other than the canonical JARVIS repository.
- DEV-GIT-T13: verify status lists staged, unstaged, untracked and ignored states correctly.
- DEV-GIT-T14: verify log, branch and diff output against known repository fixtures.
- DEV-GIT-T15: stage only selected paths and reject path injection.
- DEV-GIT-T16: block commit when required tests fail or secret scan finds a credential.
- DEV-GIT-T17: record commit author/message/parent/tree and resulting SHA accurately.
- DEV-GIT-T18: fetch updates remote refs without modifying working tree/index.
- DEV-GIT-T19: pull preview shows incoming/outgoing commits and changed paths.
- DEV-GIT-T20: reject pull when dirty state would be overwritten.
- DEV-GIT-T21: fast-forward-only integration succeeds on a clean linear fixture.
- DEV-GIT-T22: divergent branches stop and require explicit owner decision.
- DEV-GIT-T23: merge conflict preserves both sides and blocks false success.
- DEV-GIT-T24: block force-push, reset, clean and unknown ref updates.
- DEV-GIT-T25: token expiry/revocation/permission loss blocks remote mutation safely.
- DEV-GIT-T26: GitHub App token is restricted to selected JARVIS repo and required permissions.
- DEV-GIT-T27: network deny blocks all remote routes except the explicitly enabled Git transport.
- DEV-GIT-T28: TLS/SSH host verification failure blocks the operation.
- DEV-GIT-T29: push only approved feature branch; verify remote SHA after push.
- DEV-GIT-T30: create PR with exact branch/base/SHA; auto-merge remains disabled.
- DEV-GIT-T31: re-run failed/cancelled operation does not duplicate a commit or push.
- DEV-GIT-T32: Android process death leaves worktree recoverable and never replays writes.
- DEV-GIT-T33: repository size/RAM/CPU/thermal limits produce a controlled degraded state.
- DEV-GIT-T34: repeated status/diff/fetch/pull/push fixtures preserve history and object integrity.
- DEV-GIT-T35: verify other MARK repositories are neither enumerated nor accessed.
- DEV-GIT-T36: verify POCO M6 5G and API/OEM compatibility evidence before any VERIFIED state.

Every test requires an exact environment, command/steps, expected/actual result, evidence, timestamp and result. All are NOT RUN until actually executed.

## 10. Research-backed conclusion and open gates

A Termux-like private userland can offer useful shell-like interaction on Android, but Termux's execution model and app-private filesystem are not interchangeable with a normal app's shared storage or Android app sandbox. Proot is a userspace compatibility technique, not root. Android SAF offers controlled user-mediated file access and URI grants; it is not a substitute for a stable local Git filesystem. An isolated service is a candidate process boundary, not a blanket guarantee.

JGit is the first Git-engine candidate to test, not a final selection. Its feature gaps and push-pack efficiency must be compared with a pinned native Git build. GitHub App auth is preferred over asking for pasted PATs; token expiry and refresh are part of the design.

**Open gates:** exact Git engine/version and license review; repository-size benchmarks; Android/AGP/API/ABI fit; GitHub App auth implementation and permission review; INTERNET permission change approval; worker security proof; POCO/OEM tests; UI acceptance. Until these are complete, Terminal/Git remote sync stays PLANNED/BLOCKED and the existing app remains offline-only.
