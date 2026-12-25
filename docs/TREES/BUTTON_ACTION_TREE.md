# Button / Action Tree
Status: PLANNED; no UI actions implemented. IDs below are stable design identifiers, not code identifiers yet.

| Action ID | Area | Action | Precondition / boundary | Risk / audit |
|---|---|---|---|---|
| ACT-GLOBAL-001 | Global | Open notifications | Notification screen available | Low |
| ACT-GLOBAL-002 | Global | Open assistant | App state valid | Low |
| ACT-GLOBAL-003 | Global | Select language | Auto/Hindi/English/Hinglish | Low; preference |
| ACT-GLOBAL-004 | Global | Start/stop listening | Microphone permission; visible session state | Medium; audio session |
| ACT-GLOBAL-005 | Global | Interrupt speech | Speech active | Low |
| ACT-GLOBAL-006 | Global | Send text command | Non-empty validated input | Medium; task audit |
| ACT-HOME-001 | Home | Talk / type command | Input mode available | Medium |
| ACT-HOME-002 | Home | Open active task/result/alert | Item exists and access allowed | Low |
| ACT-AGENT-001 | Agents | Open detail / run self-test | Agent contract and health known | Medium |
| ACT-AGENT-002 | Agents | Pause/resume/configure | Safe task boundary; owner-approved limits | Medium; audit |
| ACT-TASK-001 | Tasks | Pause/resume/cancel/retry | Task state allows operation; cancel impact shown | Medium/High |
| ACT-TASK-002 | Tasks | Approve/reject | Owner authenticated; request unexpired | High; immutable audit |
| ACT-NOTIF-001 | Notifications | Read/open/dismiss/reply | User grants listener; source exposes exact action | Medium; privacy audit |
| ACT-NOTIF-002 | Notifications | Snooze/save reminder/configure | JARVIS alert or supported notification state | Low/Medium |
| ACT-MODEL-001 | Models | View details/run test | Manifest and model available | Low |
| ACT-MODEL-002 | Models | Load/unload model | Storage/RAM budget and no active use conflict | Medium; telemetry |
| ACT-VOICE-001 | Voice | Select language / preview speech | Local model/runtime available | Low |
| ACT-POWER-001 | Power | Select mode/view resources | Policy permits transition | Medium; power log |
| ACT-POWER-002 | Power | Pause nonessential work/run test | Safe checkpoint; owner config | Medium |
| ACT-RECOVERY-001 | Recovery | Run diagnostics | Bounded privacy-safe diagnostics | Medium |
| ACT-RECOVERY-002 | Recovery | Quick/full recovery | Snapshot/checkpoint and explicit scope | High; owner approval if destructive/high risk |
| ACT-RECOVERY-003 | Recovery | Restore checkpoint | Checkpoint verified; impact confirmed | High |
| ACT-GIT-001 | Repository | View status/fetch preview/diff | Own JARVIS repo only; read-only first | Low |
| ACT-GIT-002 | Repository | Branch/commit/push/PR | Clean preflight, tests, credentials protected | High; audit |
| ACT-GIT-003 | Repository | Pull/conflict resolution | Explicit review; no force push/unknown overwrite | High; owner approval |
| ACT-VAULT-001 | Vault | Authenticate/open/lock | Android biometric/device credential | High; audit without secret content |
| ACT-VAULT-002 | Vault | Add/search/delete/export | Authenticated; explicit deletion/export confirmation | High |
| ACT-SETTINGS-001 | Settings | Manage permission | Explain first; Android system grants only | Medium |
| ACT-SETTINGS-002 | Settings | Change theme/quiet hours/voice | Valid preference | Low |
| ACT-SETTINGS-003 | Settings | Export/delete data | Clear scope and explicit confirmation | High |

## Mandatory action contract
For every rendered control, record: stable ID, exact label, purpose, screen, implementation owner, permission/capability, enabled/disabled reason, loading and cancellation, success evidence, failure/fallback, risk, audit event, accessibility label, tests and feature registry link. A decorative control or UI-only handler is not complete.

## Prohibited behavior
Never infer success from a tap, bypass OS permission UI, invoke an action absent from Android/source app, silently perform destructive work, expose vault secrets in logs, or report a planned action as implemented.


## Coding / Tutor actions — PLANNED (A-07)

| Action ID | Area | Action | Preconditions / boundary | Risk / audit |
|---|---|---|---|---|
| ACT-CODE-001 | Code Studio | Open coding workspace | Screen and local state available | Low |
| ACT-CODE-002 | Code Studio | Analyze selected JARVIS workspace | Explicit path scope; JARVIS repository boundary | Medium |
| ACT-CODE-003 | Language Packs | View/select language pack | Pack manifest and support level visible | Low |
| ACT-CODE-004 | Coding Agent | Explain selected source | Owner-authorized file scope; redact secrets | Low |
| ACT-CODE-005 | Coding Agent | Generate code draft | Language/version selected; label unverified output | Medium |
| ACT-CODE-006 | Coding Agent | Prepare file patch | Isolated branch/worktree and approved paths | Medium |
| ACT-CODE-007 | Verification | Run approved code checks | Approved sandbox/toolchain; quotas and network policy active | Medium |
| ACT-CODE-008 | Review | Accept/reject patch | Full diff and actual test results visible; high-risk changes require approval | High |
| ACT-CODE-009 | Tutor | Start lesson/exercise | Selected language and learner level | Low |
| ACT-CODE-010 | Experience | View/export/delete coding profile | Owner control; explicit deletion/export scope | Medium |
| ACT-CODE-011 | Language Packs | Request new language/toolchain evaluation | Research and license review before installation | Low |

These IDs are design references only. No actions are implemented.

## Coding Studio toolchain actions — PLANNED (JREQ-067)

| Action ID | Area | Action | Preconditions / boundary | Risk / audit |
|---|---|---|---|---|
| ACT-CODE-012 | Project Home | Create/open/import scoped workspace | SAF picker or user-selected folder; path scope fixed | Medium |
| ACT-CODE-013 | Editor | Save / undo / redo / find | Workspace write boundary; crash-safe state | Low |
| ACT-CODE-014 | Pack Catalog | Inspect pack manifest and capabilities | Show exact version, source, license and L0–L5 evidence | Low |
| ACT-CODE-015 | Pack Manager | Request pack enablement | Research, owner approval, SBOM, size and compatibility check | High |
| ACT-CODE-016 | Diagnostics | Format / lint / type-check | Exact installed adapter, pinned version and workspace limits | Medium |
| ACT-CODE-017 | Run Center | Run approved language task | Verified isolated worker, typed action, explicit Run, network deny, quotas | High |
| ACT-CODE-018 | Run Center | Stop / cancel task | Job ID and worker ownership verified; clean temp workspace | Medium |
| ACT-CODE-019 | Test Center | Run language tests | Test adapter present; isolated fixture/test data only | High |
| ACT-CODE-020 | Toolchain Center | View SBOM / license / CVE details | Signed or checksum-verified local manifest | Low |
| ACT-CODE-021 | Tutor | Run exercise / submit answer | Versioned lesson and safe fixture; no private-code auto-training | Low |
| ACT-CODE-022 | Experience | Approve verified skill evidence | Reproducible result, source provenance and owner review | Medium |

No Run, Install or Update action is enabled merely because a row exists in the language catalog.


## Developer Environment actions — JREQ-081 (PLANNED)

| Action ID | Area | Action | Precondition / boundary | Risk / audit |
|---|---|---|---|---|
| ACT-CODE-023 | Developer Environment | Open/close terminal console | Workspace selected; capability state known | Low; session audit |
| ACT-CODE-024 | Developer Environment | Submit typed allowlisted command | Command schema, workspace scope and quotas valid | Medium; command/action audit |
| ACT-CODE-025 | Developer Environment | Cancel terminal job | Active cancellable job; verify cleanup | Medium; cancellation audit |

Reuse existing ACT-GIT-001 (status/fetch preview/diff), ACT-GIT-002 (branch/commit/push/PR) and ACT-GIT-003 (pull/conflict) rather than duplicating Git action IDs. All remain PLANNED.
