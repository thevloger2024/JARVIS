# Page / Screen Tree
Status: PLANNED; no Android screens implemented or owner-approved yet.

~~~text
JARVIS ANDROID APP
├── 00 First Run / Setup
│   ├── Welcome and project privacy statement
│   ├── Language: Auto / Hindi / English / Hinglish
│   ├── Device compatibility and capability audit
│   ├── Permission Center introduction
│   ├── One-by-one optional permission education/request
│   └── Setup result and Home
├── 01 Home
│   ├── Assistant state: Ready / Sleeping / Limited / Error
│   ├── Talk / push-to-talk and text command
│   ├── Active task, alerts, recent results
│   ├── Power and device summary
│   └── Configurable quick actions
├── 02 Assistant
│   ├── Conversation list / new conversation
│   ├── Text and voice transcript
│   ├── Spoken response, interrupt and replay
│   ├── Agent handoff and source/tool activity
│   ├── Attachments for supported types only
│   └── Privacy, export and delete
├── 03 Agents
│   ├── 22-role directory and status filters
│   ├── Agent detail, contract, allowed tools and permissions
│   ├── Model assignment and resource policy
│   ├── Self-test, recent tasks and results
│   └── Agent Manager overview/activity
├── 04 Tasks
│   ├── Queue / running / paused / approval-needed
│   ├── Completed / failed / blocked
│   └── Task detail, execution trace and safe actions
├── 05 Notifications
│   ├── Incoming phone notification inbox (if granted)
│   ├── JARVIS alerts and history
│   ├── Priority/category filters and rules
│   └── Quiet hours, privacy and supported actions
├── 06 Phone & Device
│   ├── Device health and capability status
│   ├── Supported phone/call/message handoffs
│   ├── Screen understanding / accessibility entry
│   ├── Camera/microphone, location/travel and files
│   └── Permission and compatibility detail
├── 07 Memory & Knowledge
│   ├── Local memory items and sources
│   ├── Search, edit, forget, export and retention
│   └── Indexing state and privacy controls
├── 08 Models & AI Engine
│   ├── Engine health and local model registry
│   ├── Model detail, license, checksum and resource needs
│   ├── Safe load/unload and local inference settings
│   └── Model/language tests and update history
├── 09 Voice & Languages
│   ├── Wake-word capability and status
│   ├── ASR / VAD / TTS settings
│   ├── Hindi / English / Hinglish test lab
│   ├── Pronunciation, speed, interruption and offline status
│   └── Consent and owner-verification controls
├── 10 Power & Background
│   ├── Deep Sleep / Watch / Active / Task / Recovery
│   ├── Battery/resource telemetry and per-feature cost
│   ├── Wake triggers, background service and restrictions
│   └── Power test history
├── 11 Diagnostics & Recovery
│   ├── Health dashboard and component status
│   ├── Diagnostics-only check
│   ├── Quick reboot / full JARVIS recovery / repair workflow
│   ├── Progress, reports, rollback and limitations
│   └── Permission and degraded-mode blockers
├── 12 Repository & Change History
│   ├── Own repository status, branches and commits
│   ├── Fetch preview, diff, conflict and PR
│   ├── Tested branch push and approval queue
│   └── Change, model, dependency and test history
├── 13 Private Vault
│   ├── Locked entry and Android credential verification
│   ├── Authorized local notes/files
│   └── Audit, auto-lock and retention
└── 14 Settings / Help
    ├── Owner preferences, language, region, theme
    ├── Notification, privacy, permissions, power and voice
    ├── Data export/delete with explicit confirmation
    └── Version, licenses, support and limitations
~~~

Every screen also needs loading, empty, error, offline, permission-required, limited and success states where applicable. See UI_INFORMATION_ARCHITECTURE.md.


## 15. Code Studio & Learning (A-07) — PLANNED
- Coding dashboard: task intake, workspace boundary, selected language/version and truthful agent state.
- Project overview: detected languages, frameworks, build systems, dependency manifests and available tests.
- Language Pack Catalog: search/filter by language family, dialect, version and verified capability level L0–L5.
- Code workspace: explanation, draft generation, patch preview, changed-file list and safe apply/rollback path.
- Verification: formatter, linter, type-check, compiler/build, test and security results with exact command/exit status.
- Tutor: beginner/intermediate/advanced lessons, Hindi/English/Hinglish explanation, examples, exercises, hints and solutions.
- Experience: per-language/version skill profile, verified task evidence, known limitations and owner-controlled export/delete.

No screen can show a pack as installed or VERIFIED unless its actual manifest, toolchain and tests support that state.

## 16. Code Studio runtime and bundle screens — PLANNED (JREQ-067)

- **Project Home:** create/open/import a scoped workspace, choose a starter template, inspect files and detected language/version.
- **Native Editor:** tabs, file explorer, line numbers, selection, undo/redo, find/replace, save state and accessible keyboard flow.
- **Pack Catalog:** search/filter language, dialect, version, parser/LSP/runtime/formatter/compiler/test support, L0–L5 state, size, license, compatibility, source and install state.
- **Pack Detail:** manifest, dependencies, ABIs, minimum API, permissions, offline policy, package size, checksums, SBOM, approval and rollback.
- **Diagnostics:** parser/compiler/linter/type-check/test output with source locations and exact tool versions.
- **Run Center:** explicit Run/Stop/Cancel, execution scope, permission/network state, resource budget, bounded output and exit status.
- **Tutor & Lessons:** Hindi/English/Hinglish, skill level, example, exercise, hint, solution and verified progress.
- **Toolchain/License Center:** build versions, updates, CVEs, licenses, dependency inventory and integrity.

Execution-related controls remain unavailable until the selected pack is installed and its sandbox profile is VERIFIED. The editor and source-explanation areas must still work in no-runtime mode.


## Developer Environment / Terminal Console — JREQ-081 (PLANNED)

Add a native Code Studio area reachable from the Code Studio screen:
- **Workspace header:** canonical repository identity, selected project root, branch and workspace storage status.
- **Terminal Console:** command input restricted to typed allowlisted commands; command history, progress, output cap and Cancel action.
- **Git Changes:** staged/unstaged/untracked file list, selected diff, branch selector and ahead/behind status.
- **Git Sync:** fetch preview, pull impact/conflict preview, feature-branch push and PR state. Remote write actions require explicit confirmation.
- **Security state:** permission, auth expiry, offline/blocked state, sandbox and toolchain verification; never show a fake connected/success state.

This is a sub-area of Code Studio, not a new top-level app phase or unrestricted shell screen.
