# JARVIS — Complete System Trees & Liquid Glass UI Plan

**Document ID:** JARVIS-DOC-UI-TREES-001  
**Document Type:** Master UI / Architecture / Repository Planning Specification  
**Created:** 2026-12-24T16:31:55+05:30  
**Timezone:** Asia/Kolkata  
**Project Priority:** Android First  
**Status:** PLANNED — this master specification is committed to the independent JARVIS repository; Android application implementation has not started  

---

## 0. Project Guardrails (Non-Negotiable)

1. JARVIS is a completely independent project. Its source code, assets, data, configuration, credentials, workflows and history must be created independently.
2. Do not modify, copy, import, merge, fork from, or reuse any code/data/assets/workflows/configuration/history from another repository or MARK project.
3. Android is the first implementation target. Windows work comes later, after the Android foundation is stable.
4. No external hosted AI inference API is a required or fallback dependency. Audio, transcripts, prompts, memory and private content must not be silently sent to cloud AI services.
5. JARVIS must be designed for useful operation while minimized, in the background and on the lock screen, within Android and OEM permissions and lifecycle limits. Never bypass the secure lock screen or OS permission controls.
6. Every UI control must have a real defined action and implementation. No decorative-only buttons, fake switches, fake model statuses or placeholder features may be marked complete.
7. Power efficiency is a first-class architecture requirement. Heavy components sleep/unload when idle; only explicitly required lightweight listeners/services remain active within OS rules.
8. Hindi, English and Hinglish (including mixed-language/code-switching) are mandatory languages for understanding, text and speech output.
9. Every change, including a tiny change, must update the relevant plan/specification, changelog, timestamped audit and test history in the JARVIS repository.
10. Do not claim “zero bugs”. Release acceptance requires no known unresolved critical/high-severity defects, passing required tests and documented limitations.
11. Self-repair may work only in an isolated, controlled branch/worktree. Main/release merges, sensitive changes and deployment require owner approval.
12. “Reboot” means safe JARVIS app/engine/service recovery, not wiping data, factory-resetting Android, reinstalling the app or blindly updating all files.

## 1. Visual Design Direction — Liquid Glass, Not Futuristic

### 1.1 The distinction

The requested **Liquid Glass** treatment is a surface/material treatment only. It does **not** mean a futuristic, sci-fi or cyberpunk interface. The app must look calm, familiar, practical and readable.

### 1.2 Required visual character

- Quiet, familiar mobile-app layout with clear hierarchy.
- Restrained translucent glass panels with subtle background blur and fine edge highlights.
- Soft neutral / warm-neutral palette; use color mainly for meaning and status.
- Clear, highly readable typography; support Hindi Devanagari, Latin English and mixed Hinglish.
- Comfortable spacing, consistent alignment and predictable navigation.
- Subtle transitions only; respect reduced-motion settings.
- Strong contrast and legibility in light and dark themes.
- Glass effects must not reduce text contrast, tap accuracy or accessibility.

### 1.3 Explicitly prohibited visual styles

- No futuristic or sci-fi styling.
- No cyberpunk/neon palette, glowing borders, glowing orbs or holographic controls.
- No spaceship dashboards, HUD overlays, radar screens or circuit-board backgrounds.
- No flashy gradients, excessive animations, particle effects or decorative 3D effects.
- No tiny labels, unclear icons, hidden gestures as the only way to reach key actions, or controls that resemble buttons but do nothing.
- No “modern/futuristic” redesign language or visual direction in any project. For JARVIS, Liquid Glass is allowed only as the restrained surface material described above.

### 1.4 Accessibility requirements

- Minimum practical touch targets; do not make important actions icon-only without accessible labels.
- Screen-reader labels and logical focus order.
- Dynamic text sizing and display scaling support.
- Devanagari font fallback and correct line wrapping.
- Color is never the only way to communicate state.
- Keyboard, TalkBack and accessibility service behavior must be tested where applicable.

## 2. Information Architecture — Page / Screen Tree

```text
JARVIS ANDROID APP
│
├── 00. App Entry
│   ├── Splash / app startup state
│   ├── First-run welcome
│   ├── Language preference (Auto / Hindi / English / Hinglish)
│   ├── Device compatibility check
│   ├── Permission Center introduction
│   ├── Permission-by-permission consent flow
│   └── Setup completion / Home
│
├── 01. Home
│   ├── Greeting and current date/time
│   ├── Assistant availability (Ready / Sleeping / Limited / Error)
│   ├── Main talk controls (push-to-talk / supported wake-word status)
│   ├── Text command input
│   ├── Current task card
│   ├── Important alert summary
│   ├── Quick actions (configurable)
│   ├── Battery / power mode summary
│   └── Recent activity summary
│
├── 02. Assistant / Conversation
│   ├── Conversation list
│   ├── New conversation
│   ├── Current conversation
│   │   ├── User text / voice transcript
│   │   ├── JARVIS response (text + speech playback)
│   │   ├── Agent handoff explanation
│   │   ├── Sources / tool activity summary
│   │   ├── Attachments (only implemented and permitted types)
│   │   └── Message actions (copy / replay / retry / report issue)
│   ├── Language selector
│   ├── Microphone / stop / interrupt controls
│   └── Conversation privacy and delete/export controls
│
├── 03. Agents
│   ├── Agent directory (22 specialist roles)
│   ├── Agent status filters (Ready / Busy / Sleeping / Disabled / Error)
│   ├── Agent detail
│   │   ├── Name, ID and role
│   │   ├── Responsibilities and allowed tools
│   │   ├── Permission boundaries
│   │   ├── Model/runtime assignment
│   │   ├── Resource/power policy
│   │   ├── Recent tasks and outcomes
│   │   └── Tests / diagnostics
│   ├── Agent Manager overview
│   └── Agent activity history
│
├── 04. Tasks
│   ├── Task overview
│   ├── Queued tasks
│   ├── Running tasks
│   ├── Paused tasks
│   ├── Waiting for owner approval
│   ├── Completed tasks
│   ├── Failed / blocked tasks
│   ├── Task detail and execution trace
│   └── Safe task actions (pause / resume / cancel / retry / open result)
│
├── 05. Notifications
│   ├── Incoming phone notifications (when access is granted)
│   ├── Sent by JARVIS
│   ├── Priority filters (Critical / High / Normal / Low)
│   ├── Notification rules and categories
│   ├── Quiet hours / batching / duplicate suppression
│   ├── Action history
│   └── Privacy / lock-screen preview settings
│
├── 06. Phone & Device
│   ├── Device status overview
│   ├── Supported phone controls
│   ├── Contacts / calls / messaging entry points (permission- and API-limited)
│   ├── Screen understanding / accessibility automation
│   ├── Camera / microphone features
│   ├── Location / travel / route status
│   ├── Files and document access
│   └── Device compatibility and permission status
│
├── 07. Memory & Knowledge
│   ├── Memory overview
│   ├── Saved preferences
│   ├── Conversation memory controls
│   ├── Knowledge sources created by the user
│   ├── Indexing / search status
│   ├── Edit / forget / export controls
│   └── Privacy and retention settings
│
├── 08. Models & AI Engine
│   ├── AI engine health
│   ├── Model registry (all models, runtimes and versions)
│   ├── Active / idle / unavailable model status
│   ├── Model detail (origin, license, size, checksum, device needs)
│   ├── Model load / unload controls (safe and owner-authorized)
│   ├── Language and voice model tests
│   ├── Local inference configuration
│   └── Model update history (no silent updates)
│
├── 09. Voice & Languages
│   ├── Wake-word settings and status
│   ├── Voice enrollment / owner verification (consent required)
│   ├── Speech recognition settings
│   ├── Speech output / voice settings
│   ├── Hindi / English / Hinglish preference
│   ├── Mixed-language test lab
│   ├── Pronunciation dictionary
│   ├── Voice speed / volume / interruption settings
│   └── Offline voice status
│
├── 10. Power & Background
│   ├── Current power mode
│   ├── Deep Sleep / Watch / Active / Task / Recovery modes
│   ├── Battery and resource telemetry
│   ├── Wake triggers and scheduled work
│   ├── Background service status
│   ├── Battery restrictions guidance
│   ├── Per-feature power cost
│   └── Power test history
│
├── 11. Diagnostics & Recovery
│   ├── Overall health dashboard
│   ├── Component health
│   ├── Check yourself (diagnostics only)
│   ├── Reboot / quick reboot / full recovery
│   ├── Repair and reboot (controlled)
│   ├── Recovery progress
│   ├── Recovery reports
│   ├── Rollback history
│   └── Known limitations / blocked permissions
│
├── 12. Repository & Change History
│   ├── Own repository status
│   ├── Local changes / branches / commits
│   ├── Fetch / pull preview
│   ├── Push tested branch
│   ├── Pull Request status
│   ├── Conflict review
│   ├── Change audit (who / what / when / why)
│   ├── Model and dependency changes
│   └── Build / lint / test history
│
├── 13. Private Vault
│   ├── Locked vault landing page
│   ├── OS biometric / device credential verification
│   ├── Secure notes and files (explicitly authorized)
│   ├── Vault activity audit
│   └── Auto-lock / retention settings
│
└── 14. Settings
    ├── Profile and owner preferences
    ├── Language and regional settings
    ├── Theme (Liquid Glass; light / dark)
    ├── Notification preferences
    ├── Privacy and permissions
    ├── Power preferences
    ├── Voice preferences
    ├── Data export / deletion
    ├── About / version / licenses
    └── Help / known limitations
```

## 3. Bottom Navigation Tree

Keep the primary navigation small and predictable. Do not place all 15 sections in the bottom bar.

```text
BOTTOM NAVIGATION (5 ITEMS)
│
├── Home
│   └── Main status, quick actions, active task
├── Assistant
│   └── Conversation, voice and text command input
├── Agents
│   └── 22 specialists and their statuses
├── Activity
│   ├── Tasks
│   ├── Incoming notifications
│   ├── JARVIS alerts
│   └── History
└── More
    ├── Phone & Device
    ├── Memory & Knowledge
    ├── Models & AI Engine
    ├── Voice & Languages
    ├── Power & Background
    ├── Diagnostics & Recovery
    ├── Repository & Change History
    ├── Private Vault
    └── Settings
```

Global top-level affordances:
- Notification bell with unread count (only when permission/state allows).
- Small, text-labelled assistant status indicator.
- No floating decorative orb.
- Main microphone action belongs on Home and Assistant, with a visible text-input alternative.

## 4. Button / Action Tree

Every button must have a unique action contract: label, purpose, permission requirement, enabled state, loading state, success state, failure state, accessibility label and audit impact.

```text
GLOBAL ACTIONS
├── Open Notifications
├── Open Assistant
├── Select Language (Auto / Hindi / English / Hinglish)
├── Start Listening (press-to-talk or supported wake-word flow)
├── Stop Listening
├── Interrupt Speech
├── Send Text Command
├── Read Current Status
└── Open Settings

HOME
├── Talk to JARVIS
├── Type a Command
├── View Active Task
├── Open Recent Result
├── View Important Alert
├── Pause / Resume Task (when safe)
└── Open Power Status

ASSISTANT
├── New Conversation
├── Send
├── Start / Stop Recording
├── Play / Pause Spoken Answer
├── Interrupt Answer
├── Change Response Language
├── Copy Message
├── Retry Response
├── Attach File (only for supported file types)
└── Report Problem

AGENTS
├── Open Agent Details
├── Run Agent Self-Test
├── View Capabilities
├── View Recent Work
├── Pause Agent (if safe)
├── Resume Agent
└── Configure Approved Limits

TASKS
├── Open Task
├── Pause
├── Resume
├── Cancel (with impact confirmation when needed)
├── Retry
├── Approve / Reject (owner-only approval items)
├── Open Result
└── View Execution Log

NOTIFICATIONS
├── Read Aloud
├── Open Source App / Notification (supported PendingIntent only)
├── Dismiss Notification (only when OS exposes dismissal)
├── Invoke Available Reply / Action
├── Save as JARVIS Reminder
├── Mark JARVIS Alert Read
├── Snooze
└── Configure Category

MODELS & VOICE
├── View Model Details
├── Run Model Test
├── Load / Unload (safe state only)
├── Select Language Mode
├── Test Hindi / English / Hinglish
├── Preview Speech
└── Reset Voice Preference (not owner identity data)

POWER
├── Select Power Mode
├── View Resource Use
├── View Wake Triggers
├── Pause Non-essential Work
└── Run Power Test

DIAGNOSTICS / RECOVERY
├── Check Yourself
├── Quick Reboot
├── Full Recovery
├── Repair and Reboot
├── View Recovery Plan
├── View Recovery Report
└── Restore Last Safe Checkpoint (confirmation required)

REPOSITORY
├── View Git Status
├── Fetch Remote (read-only preview)
├── Review Pull Plan
├── Pull Approved Update
├── Create Repair Branch
├── Commit Tested Changes
├── Push Branch
├── Open Pull Request
├── View Diff
└── Resolve Conflict (never overwrite silently)

PRIVATE VAULT
├── Authenticate with Android-approved credential
├── Open Vault
├── Add Note / File
├── Search Vault
├── Lock Vault
└── View Audit

SETTINGS
├── Manage Permissions (opens Android system flow/settings)
├── Configure Quiet Hours
├── Configure Theme
├── Configure Voice
├── Configure Data Retention
└── Export / Delete User Data (explicit confirmation)
```

### Button behavior contract

- Disabled: explain exactly why (permission missing, unsupported API, device limitation or dependency unavailable).
- Loading: show progress and allow safe cancellation where possible.
- Success: show what actually happened; never infer success from a button tap.
- Failure: explain the error and offer a safe next step.
- Destructive action: require clear confirmation and explain what will be affected.
- High-risk action: require owner approval and write an audit entry.

## 5. Interface / Component Tree

```text
JARVIS UI ROOT
│
├── App Scaffold
│   ├── Status / Top Bar
│   ├── Screen Content Host
│   ├── Bottom Navigation (5 items)
│   ├── Global Notification Entry
│   └── Global Voice / Text Entry
│
├── Liquid Glass Surface System
│   ├── Glass Page Surface
│   ├── Glass Card (restrained blur)
│   ├── Glass Bottom Bar
│   ├── Glass Dialog
│   ├── Glass Bottom Sheet
│   ├── Glass Input Field
│   └── Glass Status Chip
│
├── Common Components
│   ├── Page Header
│   ├── Section Header
│   ├── Primary / Secondary / Text Button
│   ├── Icon + Accessible Label
│   ├── Status Badge (semantic only)
│   ├── Progress Indicator
│   ├── Empty State
│   ├── Error State
│   ├── Permission Required State
│   ├── Offline State
│   ├── Skeleton Loading State
│   ├── Confirmation Dialog
│   └── Search / Filter / Sort
│
├── Assistant Components
│   ├── Conversation Message
│   ├── Transcript Editor
│   ├── Audio Playback Control
│   ├── Recording State
│   ├── Language Selector
│   └── Tool / Agent Handoff Summary
│
├── Agent Components
│   ├── Agent List Row
│   ├── Agent Role Card
│   ├── Agent Detail Header
│   ├── Capabilities List
│   ├── Permission Boundary Panel
│   └── Agent Health / Test Summary
│
├── Task Components
│   ├── Task Row
│   ├── Task Progress
│   ├── Approval Card
│   ├── Execution Timeline
│   └── Task Result Preview
│
├── Notification Components
│   ├── Incoming Notification Row
│   ├── JARVIS Alert Row
│   ├── Priority / Category Filter
│   └── Inline Supported Actions
│
└── System Components
    ├── Model Status Row
    ├── Power Mode Card
    ├── Permission Row
    ├── Health Component Row
    ├── Recovery Timeline
    ├── Git Change Row
    └── Audit Event Row
```

## 6. Agent Tree

The current Master Blueprint has 22 specialist roles. Only A-01 has an owner-approved personal name: **Mobius**. Do not invent names for the remaining agents.

```text
JARVIS MAIN ASSISTANT
│
├── Agent Manager (supervisory role; not counted in 22)
│   ├── Intent / task classification
│   ├── Permission and policy check
│   ├── Agent selection and routing
│   ├── Task orchestration
│   ├── Result validation
│   └── User-facing summary
│
├── A-01 Mobius — Research & Web Intelligence
├── A-02 Mathematics & Calculation
├── A-03 Phone / Location Tracking
├── A-04 Hardware / Device Health
├── A-05 Routing / Travel & ETA
├── A-06 Notifications & Reminders
├── A-07 Coding / Development
├── A-08 Carrier Call Control
├── A-09 Messaging / WhatsApp
├── A-10 File & Document Workspace
├── A-11 Image / Video / Media
├── A-12 MCP Management
├── A-13 Task Planning / Formatting
├── A-14 Memory / Knowledge
├── A-15 Security / Privacy / Vault
├── A-16 Diagnostics / Self-Repair
├── A-17 Power / Resource Optimization
├── A-18 Logs / Observability
├── A-19 History / Audit
├── A-20 Error Intelligence
├── A-21 Voice & Audio Management
└── A-22 Screen Understanding / Automation

Other supervisory roles (not counted in 22):
├── MCP Supervisor
└── Main JARVIS AI (top-level assistant)
```

Each agent must have: unique ID, role, owner-approved display name (when supplied), clear input/output contract, permissions, allowed tools, model/runtime requirements, power policy, timeout, test cases, error handling and audit trail.

## 7. Runtime / Service Tree

```text
ANDROID APP RUNTIME
│
├── App Lifecycle Coordinator
├── Permission Center
├── JARVIS Core Orchestrator
│   ├── Intent / Command Router
│   ├── Conversation Context
│   ├── Task Scheduler
│   ├── Agent Manager
│   └── Result Validator
│
├── Local AI Runtime
│   ├── Model Loader / Unloader
│   ├── Model Registry Reader
│   ├── Inference Scheduler
│   ├── Resource Guard
│   └── Offline State Manager
│
├── Multilingual Voice Runtime
│   ├── Audio Input Controller
│   ├── Voice Activity Detection
│   ├── Wake Word (only supported low-power mode)
│   ├── Speech-to-Text
│   ├── Language / Code-Switch Detection
│   ├── Transcript Normalization
│   ├── Hindi / English / Hinglish Response Routing
│   └── Text-to-Speech
│
├── Memory & Knowledge Runtime
├── Incoming Notification Listener (user-granted special access)
├── Outgoing Notification Scheduler
├── Device / Phone Capability Adapters
├── Location / Travel Runtime
├── Background Work Coordinator
├── Power Management Engine
├── Diagnostics & Health Monitor
├── Reboot & Recovery Manager
├── Controlled Self-Repair Manager
├── Repository / Git Manager
├── Secure Storage / Vault Adapter
└── Local Audit / Event Store
```

## 8. Permissions and Capability Tree

```text
PERMISSION CENTER
├── Runtime permissions
│   ├── Microphone (voice features)
│   ├── Camera (camera / face features)
│   ├── Location (location features)
│   ├── Contacts (contact identification)
│   ├── Phone / call-related permissions (only where legally/API supported)
│   └── Notifications (outbound alerts; Android-version dependent)
│
├── Special user-granted access
│   ├── Notification Listener (read / act on exposed notifications)
│   ├── Accessibility Service (user-enabled screen automation)
│   ├── Background Location (where needed and allowed)
│   ├── Exact Alarms (where needed and allowed)
│   ├── Display Over Other Apps (only if justified)
│   └── Battery optimization exemption guidance (never assumed)
│
└── For each permission
    ├── Why it is needed
    ├── Which feature depends on it
    ├── Android system request / settings route
    ├── Granted / denied / revoked / unavailable status
    ├── Re-check when returning to the app
    ├── Safe fallback
    └── Test and audit record
```

The app cannot create, force-grant or bypass Android permissions. Request only permissions required by a working feature. If denied or unsupported, show the exact limitation and fallback.

## 9. Notification Tree

```text
NOTIFICATION SYSTEM
├── Incoming phone notifications
│   ├── Read aloud (when user permits)
│   ├── Open source app / notification (supported action)
│   ├── Dismiss / clear (when exposed by Android)
│   ├── Reply / invoke action (when exposed by source app)
│   └── Privacy filters
│
└── Outgoing JARVIS notifications
    ├── Critical (security / severe failure)
    ├── High (approval needed / task failure)
    ├── Normal (task / backup / repair completion)
    └── Low (batched informational summary)

Rules: deduplicate, batch, respect quiet hours and Do Not Disturb, avoid sensitive lock-screen content,
use event-driven delivery, provide actionable controls where supported, log delivery outcome.
```

## 10. Power / Sleep Tree

```text
SMART POWER MANAGEMENT ENGINE
├── Deep Sleep — minimal permitted activity
├── Watch — lightweight permitted triggers only
├── Active — direct interaction
├── Task — bounded task execution
└── Recovery — bounded diagnostics / recovery

Power controls:
├── Load heavy models on demand
├── Unload idle models safely
├── Stop unnecessary polling
├── Batch non-urgent work
├── Bound CPU / RAM / network use
├── Reduce screen / animation work
├── Respect Battery Saver / Doze / OEM constraints
├── Record per-component resource use
└── Avoid restart loops and wake locks without a justified bounded need
```

Always-on hotword listening has a real power cost and is hardware/OEM dependent. Use low-power hardware support where available; otherwise provide an explicit, configurable listening mode and a push-to-talk fallback. Never promise zero-power continuous listening.

## 11. Reboot / Recovery Tree

```text
OWNER: "JARVIS, REBOOT"
│
├── Capture health snapshot
├── Save conversation / task checkpoints / settings
├── Identify unhealthy component
├── Choose least-destructive recovery
│   ├── Level 1: restart faulty component
│   ├── Level 2: reload affected model / engine
│   ├── Level 3: restart supported JARVIS app services
│   ├── Level 4: controlled repair workflow (separate policy)
│   └── Level 5: safe degraded mode + owner alert
├── Verify critical services
├── Restore safe tasks from checkpoints
├── Report changed components and remaining limitations
└── Write timestamped recovery audit
```

Never wipe data, factory-reset the phone, reinstall, reset databases, pull remote code or update all models merely because the user said “reboot”. A whole-device Android reboot is distinct from JARVIS recovery and is not assumed available to a normal app.

## 12. Self-Repair and Repository Sync Tree

```text
SELF-REPAIR
├── Detect / reproduce issue
├── Collect minimal privacy-safe diagnostics
├── Root-cause analysis
├── Repair proposal
├── Isolated branch / worktree
├── Minimal source edit
├── Update relevant plans and registries
├── Build / lint / unit / integration / regression / security tests
├── Prepare diff and repair report
├── Commit and push tested branch to JARVIS repo
├── Open Pull Request
└── Owner approval for main/release merge and high-risk changes

REPOSITORY SYNC
├── Check local worktree and uncommitted changes
├── Fetch remote (non-destructive)
├── Compare branch and commit history
├── Preview pull / conflict plan
├── Backup / checkpoint
├── Pull only when safe and authorized
├── Never force-push or discard unknown local work
└── Log commit IDs, branches, files and results
```

## 13. Proposed Android Source / File Tree

The single canonical proposed Android source/repository layout is maintained in [`FILE_TREE.md`](FILE_TREE.md). This master specification intentionally does not repeat a second, divergent copy of the source tree.

The dedicated file tree is a logical target layout only. No Android package ID, source directory, manifest, Gradle build, app module or Windows companion source has been created or approved. Follow the canonical file tree and its explicit TBD boundaries; do not create empty placeholder directories or infer a framework decision from a proposed name.

## 14. Data / Model / Registry Tree

```text
JARVIS LOCAL DATA (privacy-controlled)
├── Preferences
├── Conversation index and user-controlled history
├── Task queue and checkpoints
├── Agent registry and state
├── Model manifest and local model metadata
├── Memory items and user-approved knowledge
├── Notification rules and delivery history
├── Permission state snapshots (not permission secrets)
├── Diagnostics (redacted)
├── Recovery checkpoints
└── Audit events

MODEL REGISTRY ENTRY
├── Unique Model ID
├── Exact name and version
├── Task / purpose
├── Origin / provider / author
├── License and allowed use
├── Artifact location and SHA-256 checksum
├── Size and quantization
├── Supported languages / capabilities
├── RAM / CPU / storage requirements
├── Battery / latency measurements
├── Offline / network behavior
├── Added / updated / retired timestamps
├── Previous and new version
├── Test dataset / test results
└── Current status (candidate / approved / active / deprecated / removed)
```

Secrets, tokens, passwords and private keys must never be committed to Git. Store only safe metadata and references to protected local credentials.

## 15. Documentation and Change Governance

Every project change must update, in the same change set:

1. Relevant feature plan / requirement / architecture document.
2. `CHANGELOG.md`.
3. `CHANGE_AUDIT.md`.
4. `TESTING_HISTORY.md`.
5. Model / dependency / agent / permission registries when affected.
6. `VERSION_HISTORY.md` when the version changes.

Audit entry fields:
- Change ID
- Exact timestamp in `Asia/Kolkata` with `+05:30`
- Actor / agent / tool
- Reason and linked requirement
- Before and after behavior
- Exact changed files and components
- Workflow and user impact
- Permission/security/privacy impact
- Approval status
- Build / lint / test commands and truthful results
- Commit, branch and Pull Request IDs
- Rollback / recovery method

Never invent timestamps, test results, installed models, permissions or repository state. Documentation must distinguish PLANNED, IMPLEMENTED, TESTED and VERIFIED.

## 16. Testing Tree

```text
TEST STRATEGY
├── Unit tests
│   ├── Command parsing
│   ├── Language detection
│   ├── Permission policy
│   ├── Agent routing
│   ├── Power mode decisions
│   └── Recovery decisions
├── UI tests
│   ├── Navigation
│   ├── Every visible button/action
│   ├── Empty / error / offline / permission-denied states
│   └── Light / dark / font scaling / TalkBack
├── Integration tests
│   ├── Voice ASR → intent → action → TTS
│   ├── Notification listener and supported actions
│   ├── Background service lifecycle
│   ├── Model loading / unloading
│   ├── Memory persistence
│   └── Task checkpoint / recovery
├── Device tests
│   ├── App open / minimized / background
│   ├── Screen off / locked (permitted features only)
│   ├── Reboot / process death recovery
│   ├── Battery Saver / Doze / OEM restrictions
│   ├── Low storage / low memory
│   └── Offline operation
├── Language tests
│   ├── Hindi only
│   ├── English only
│   ├── Hinglish (Roman script)
│   ├── Devanagari + English mixed
│   ├── Code-switching within one sentence
│   ├── Numbers / dates / names / technical words
│   └── Noise / accent / latency / battery
├── Security / privacy tests
│   ├── Lock-screen privacy
│   ├── Vault authentication boundaries
│   ├── No secret leakage in logs
│   ├── No silent network fallback
│   └── Repository token protection
└── Regression / release gate
    ├── Existing verified workflows still work
    ├── No known unresolved critical/high issue
    ├── All required tests pass
    ├── Documentation is current
    └── Rollback package / instructions verified
```

## 17. Release Acceptance Rules

A feature may be marked:

- **PLANNED** — specification exists, implementation not started.
- **IMPLEMENTED** — code exists, not yet fully tested.
- **TESTED** — required automated tests pass.
- **VERIFIED** — tested on the actual target Android device and documented.
- **BLOCKED** — OS/OEM/hardware/permission limitation prevents the promised behavior; exact limitation and fallback are documented.

No fake feature-complete labels. No UI-only placeholder presented as working functionality.

## 18. Current Decisions and Open Work

### Confirmed decisions

- Independent JARVIS project; no data/code from other repositories.
- Android first; Windows later.
- Liquid Glass UI surface material, but no futuristic/modern sci-fi visual direction.
- Hindi, English and Hinglish are mandatory.
- No external AI inference API dependency or silent cloud fallback.
- Background / minimized / lock-screen operation to the maximum supported by Android and OEM rules.
- Incoming and outgoing notification management.
- Power-first design and smart sleep.
- 22 specialist agent roles; A-01 is named Mobius; remaining personal names await owner input.
- Self-diagnostics, controlled self-repair, safe repository sync and intelligent JARVIS reboot/recovery.
- Full model, version, plan, change and timestamped audit documentation.

### Not yet implemented / verified

- Android project skeleton and package identifier.
- Actual page designs and Compose implementation.
- Final screen-by-screen visual review.
- Target-device capability audit and Android version confirmation.
- Approved AI/ASR/TTS model selection and license review.
- Measured voice accuracy, latency, RAM and battery benchmarks.
- Permission and background behavior verification on the actual device.
- All buttons/actions and feature acceptance tests.

### Required next development sequence

1. Create the independent JARVIS repository and commit this planning specification.
2. Create the complete governance/documentation baseline before feature code.
3. Audit target Android device, OS version, hardware and permissions.
4. Convert the page tree into screen wireframes and review the full UI hierarchy.
5. Implement the design system and navigation shell.
6. Implement Permission Center, local data foundation, power/lifecycle foundation.
7. Build multilingual voice foundation and the Main Assistant flow.
8. Add agents incrementally, beginning with Mobius.
9. Add notifications, tasks, memory, models, device features, recovery and controlled self-repair.
10. Test and verify each feature on the target phone before marking it complete.

---

**End of planning specification.**  
**Repository status at document creation:** No JARVIS repository write or commit was performed by creating this document. This file is a planning artifact only.


---

# 19. Complete Research, Source Provenance and Tool Traceability (Mandatory)

The project repository is the permanent record. Chat history, memory, screenshots or a developer's recollection are not the authoritative project archive. Every useful finding must be transferred into JARVIS documentation before it is used to make an implementation decision.

## 19.1 Research source record — nothing without provenance
For every investigated claim, record a Source ID with exact title, author/publisher, canonical URL, source type, publication/release date, exact version/tag/commit, access timestamp in Asia/Kolkata, the research tool used, exact search query/navigation path, relevant evidence/notes, claims supported, license/terms, reliability level, last-rechecked timestamp and local artifact checksum where appropriate.

Research sessions must record the question, requirement IDs, researcher/agent, exact tools and versions, queries/domains, method, sources, findings, uncertainty/conflicts, alternatives, result and resulting decision. Preserve both accepted and rejected findings. Do not silently replace an earlier research result; append a superseding record.

## 19.2 Tool / framework / SDK research
Before using any tool, library, SDK, framework, API, model runtime, testing tool, build plugin, source, design resource or service, create an evaluation record covering: exact name/version, official source, maintainers, license/terms, Android/API/ABI compatibility, privacy/telemetry, network calls, account/API-key/cost requirements, permissions, direct/transitive dependencies, security advisories, APK/build impact, CPU/RAM/storage/battery/latency, alternatives, reason for selection/rejection, owner approval and future upgrade policy.

Record tools used for research as well as tools used to build/test the app. An unapproved candidate is not a dependency.

## 19.3 Model and data lineage
Every model, tokenizer, vocabulary, acoustic model, wake-word model, TTS voice, embedding model, dataset and generated artifact must have origin, exact version, source, license, checksum, size, format, transform/quantization history, hardware requirements, privacy/network behavior, approval and test results. Any training/fine-tuning must record dataset provenance, consent/license, preprocessing, scripts, parameters, seeds, hardware, run time, checkpoints and evaluation. Do not place private voice samples or secrets in public Git.

## 19.4 Feature-to-evidence chain
Every feature must link:
`Owner request → Requirement ID → Research IDs / Source IDs → Decision ID → UI page/button/action IDs → Agent/service/model/dependency IDs → implementation files → test IDs → Change ID → commit/PR/release`.
If any link is missing, the feature is not VERIFIED.

## 19.5 File-level change ledger
For every change, list every created/edited/deleted/renamed file and its purpose. Record a diff/patch reference, before/after behavior, affected screens/buttons/workflows, risk, approvals, test commands/results, commit ancestry and rollback. Tiny copy, color, spacing, import, configuration, documentation, generated file and dependency changes also count. A grouped commit must still itemize every logical change.

## 19.6 Exact dates and time
Use actual ISO 8601 timestamps with `+05:30` for Asia/Kolkata. Record the clock/time source where available. Never backdate, round an exact time, fabricate a time for a historic chat, or claim a source was read at a time when it was not. If historic time is unavailable, write `UNKNOWN_NOT_RECOVERABLE` and record when the information was transcribed into the repository.

## 19.7 Initial history from scratch
At repository bootstrap, create an initial baseline commit containing all approved requirements, plans, trees, research/source registers, decision log, tool/model/dependency registries, test strategy and empty-but-ready audit files. The starting model inventory can be empty. Record all owner-approved decisions known from the planning conversations as initial decisions, noting their original conversation date/time only when actually known; otherwise mark original timestamp unavailable and record the actual capture timestamp.

## 19.8 No false completion
`PLANNED`, `RESEARCHING`, `APPROVED`, `IMPLEMENTED`, `TESTED`, `VERIFIED`, `BLOCKED`, `REJECTED`, `DEPRECATED` and `REMOVED` are distinct states. Never mark an item implemented because a plan or UI mock exists. Never mark a test PASS without actual evidence.

## 19.9 Source and evidence integrity
Use primary sources where possible (official Android developer docs, official Kotlin/Jetpack docs, original model cards/papers, exact release notes, license texts). Store citations and lawful research notes, not copied copyrighted manuals or entire papers. For mutable web pages, keep exact page title/URL and access date. For downloadable artifacts, keep checksum and retrieval record. Keep original evidence immutable; corrections are appended.

## 19.10 No external project contamination
Research may inspect public technical documentation and official third-party product/model specifications, but must not import code/data/assets/configuration/history from any other user-owned repository or MARK project. Researching a library is not permission to copy its repository code. Any third-party dependency or model artifact requires provenance, license review and owner approval.

---

# 20. Required Repository Documentation Tree — Complete Audit Layer

The complete file-level documentation inventory and navigation map has one canonical home: [`docs/INDEX.md`](../INDEX.md). The dedicated subsystem design map is [`00_TREE_INDEX.md`](00_TREE_INDEX.md), which links the 27 subsystem trees, the combined specification and the 50-row requirement crosswalk.

Current documentation directory structure:

```text
docs/
├── top-level plans and indexes
│   ├── INDEX.md
│   ├── MASTER_PLAN.md
│   ├── REQUIREMENTS.md
│   ├── ARCHITECTURE.md
│   ├── UI_INFORMATION_ARCHITECTURE.md
│   ├── ACCESSIBILITY_PLAN.md
│   ├── ROADMAP.md
│   ├── KNOWN_LIMITATIONS.md
│   └── VERSION_HISTORY.md
├── ANDROID/
├── DATA/
├── LOGS/
├── NOTIFICATIONS/
├── POWER/
├── RECOVERY/
├── REGISTRIES/
├── RELEASES/
├── REPOSITORY/
├── RESEARCH/
├── SECURITY/
├── SELF_REPAIR/
├── TESTING/
├── TREES/       # canonical index, 24 dedicated trees, coverage matrix and combined specification
└── VOICE/
```

The root-level README links to the documentation index and major entry points. Do not maintain another hand-written list of every document here; add, rename or remove document links in [`docs/INDEX.md`](../INDEX.md) and update the relevant tree/index in the same change.

The complete 91-file baseline snapshot for this audit is recorded in [`REPOSITORY_AUDIT.md`](../LOGS/REPOSITORY_AUDIT.md), including every tracked path, blob SHA and byte size. This manifest describes the parent snapshot before the audit branch changes; it is not a list of files introduced by this audit branch.

# 21. Repository Bootstrap Acceptance Checklist

- [x] Independent JARVIS repository created with the owner-selected name and visibility; the `main` branch and bootstrap history were verified.
- [x] No other MARK repository was modified or used as a code/data source; JARVIS remains independent.
- [x] All owner-approved requirements captured to date; JREQ-001 through JREQ-064 are recorded and cross-referenced. New approved requirements must be appended.
- [x] Owner-provided Master Blueprint identity and planning instructions are indexed in the asset register; the current system/UI specification is maintained in this repository. The original owner bundle is not copied into public Git.
- [x] Source catalog, research register and research session log initialized; opened-page and search-snippet evidence are distinguished.
- [x] Tool/framework/SDK evaluation registers initialized; candidates remain unapproved until exact version, license, security, device-fit and owner approval are recorded.
- [x] Feature, agent, model, dependency/SBOM, permission, API/network, asset/license and data-lineage registries initialized.
- [x] Dedicated system/UI trees and the 50-requirement crosswalk committed: 27 subsystem trees plus the tree index and crosswalk. Screen-by-screen owner review remains open.
- [x] Initial baseline, decision, session/work, changelog, audit, testing, bug, repair, recovery, Git sync, release and version logs initialized.
- [x] Initial model inventory recorded explicitly: zero approved and zero installed models.
- [ ] Protected `main` branch, required PR reviews/status checks, CI workflows and repository secret scanning configured and verified. The audited GitHub branch response reports `protected: false`; no push workflow runs or commit status checks were returned.
- [~] Manual repository tree, required-path, key relative-link, requirement-row and content consistency checks performed. An executable documentation validator and repository-wide automated secret scan are NOT IMPLEMENTED.
- [x] Initial bootstrap commit SHA and timestamp recorded in the repository logs.

### Still open before application implementation

- Owner screen-by-screen review of the complete UI/page/action/component trees.
- Current target-device audit and Android toolchain/SDK selection.
- Automated documentation validation, CI, secret scanning and protected-branch policy.
- Security/threat-model review and approval of model/dependency choices.
- Android source, build, permission lifecycle, application features and real-device verification.

**Important:** This specification and starter pack are planning assets only. They do not prove a JARVIS repository exists or that application code/features have been implemented.

## 22. Repository Status Correction — 2026-12-24T17:07:12+05:30

This correction supersedes only the bootstrap-status statements above that were true when the specification was originally authored. The independent repository now exists at https://github.com/thevloger2024/JARVIS, and this specification is committed on its main branch. The repository documentation baseline and dedicated tree documents are being completed as a documentation-only step.

The Android application source tree, AndroidManifest, Gradle build, APK, runtime services, UI implementation, approved/installed model weights and app tests remain NOT STARTED. The proposed source tree above is still a plan, not an existing directory layout. Do not interpret a committed tree document as implemented software.


## 23. Tree coverage and repository checklist correction — 2026-12-24T19:19:11.888+05:30

This section supersedes the older 13-tree inventory and unchecked repository/tree-bootstrap boxes in Sections 20–21 where they conflict with the current repository state.

- The JARVIS repository exists at https://github.com/thevloger2024/JARVIS; the current main branch is verified.
- The documentation baseline now contains 27 dedicated subsystem tree documents, a canonical tree index and a crosswalk for all 50 recorded owner requirements (JREQ-001–JREQ-064).
- The dedicated trees cover UI/navigation/actions/components, agents, proposed source layout, runtime/services, permissions, models/data, notifications, power, recovery, tests, tasks, phone/device capabilities, security/privacy, voice/audio/languages, memory/knowledge, network/MCP/tools, database/storage lifecycle, observability/error/audit, build/release, compatibility/accessibility and project isolation/governance.
- Manual repository-tree, required-path, requirement-row and relative-link checks were performed after the tree commit. An automated documentation validator has NOT been implemented.
- This remains a documentation-only milestone. Android source, manifest, build files, APK, runtime, model downloads/installs and app tests are still NOT STARTED.
- The owner must still review the screen hierarchy and UI screen by screen before UI implementation; device/toolchain research and implementation approvals remain open.


## 24. Repository Content Audit — 2026-12-24T19:41:20+05:30

The full content review was performed against the `main` snapshot at `3eef105a10a06646dc0298198cbd0804e5464733` before the audit branch was created.

- All 91 tracked file blobs were fetched and inspected; the recursive Git tree contained 17 directory entries and was not truncated.
- The canonical tree index contains 24 dedicated subsystem rows; the coverage matrix contains JREQ-001–JREQ-064 with no missing requirement IDs.
- Relative links were checked in README, docs index, tree index, combined specification, proposed file tree, key operational logs and roadmap; no unresolved local targets were found in those checked documents.
- The review identified and corrected a duplicated/obsolete source-tree description, a legacy 13-tree inventory and bootstrap checklist items that remained unchecked despite recorded evidence.
- DOC-001 through DOC-003 have appended resolution evidence in BUG_HISTORY.md; DOC-004 records the additional specification consistency issue.
- Corrections are on `audit/repository-content-review-2026-12-24`; they are not merged into `main`.
- GitHub reports the `main` branch as unprotected; no push workflow runs or commit status checks were returned. These controls remain open.
- Android source, manifest, Gradle files, APK, model installations and app tests remain NOT STARTED / NOT RUN. This documentation audit is not an application test.

---

# 25. AI-Agent Navigation, Coding Agent and Documentation Alignment — 2026-12-24T23:02:21+05:30

This section is the latest documentation-alignment checkpoint and supersedes earlier tree/requirement counts and branch-status statements in Sections 20–24 wherever they differ.

## 25.1 Canonical reading route
Every new AI agent must start with root `AGENTS.md`, `PROJECT_RULES.md`, `MARK_PROJECT_REGISTRY.md`, `README.md` and [`docs/AI_AGENT_START_HERE.md`](../AI_AGENT_START_HERE.md). That guide defines the mandatory reading order, file ownership, authority hierarchy, task routes, conflict handling and current evidence limits. `docs/INDEX.md` is the complete documentation catalog; `docs/TREES/00_TREE_INDEX.md` is the canonical subsystem-tree catalog.

## 25.2 Coding / Development agent A-07
The owner-requested A-07 scope now has a dedicated plan and tree. It covers an extensible programming-language pack contract, an isolated project-owned coding workspace, version-aware compiler/runtime adapters, formatting/lint/build/test/debug loops, provenance/license tracking and a project-local learning record that stores only validated and reviewable coding lessons.

Learning means retaining reproducible lessons, successful patterns, test outcomes and reviewed fixes. It does not mean self-modifying executable code, automatically changing model weights, unrestricted tool execution, silent dependency downloads or copying knowledge/code from other MARK repositories. A-14 Memory / Knowledge and A-19 History / Audit remain separate collaborating roles.

The initial language list is a planning/candidate inventory, not a promise that every language or toolchain already works. Exact versions, licenses, runtime choices, downloads and installation require separate research, security review, device/resource testing and owner approval.

## 25.3 Current aligned coverage
- Dedicated subsystem trees: 25 (including A-07 coding-language packs).
- Recorded owner requirements: JREQ-001 through JREQ-051.
- Documentation catalog: `docs/INDEX.md`.
- Mandatory AI-agent route and precedence rules: `docs/AI_AGENT_START_HERE.md`.
- Full current Git branch/PR evidence: [`docs/LOGS/GIT_SYNC_HISTORY.md`](../LOGS/GIT_SYNC_HISTORY.md); append-only status corrections supersede earlier pending-state notes.
- Android application implementation remains NOT STARTED. No Android source, manifest, Gradle build, APK, installed model, compiler pack, coding runtime, model-weight training or app-test evidence is claimed.

## 25.4 Alignment rule
Any future requirement or feature change must update its owner requirement, grouped requirements, coverage matrix, relevant tree, specialized plan, agent/feature/tool/model registries and documentation index where applicable. Add the timestamped changelog, audit, session and testing records in the same PR. New agents must not infer implementation from a diagram or branch name.
## 25. Coding Agent, Language Packs and Verified Learning — 2026-12-24

A-07 Coding / Development is expanded as a dedicated local-first coding and tutoring subsystem. It consists of:
- Coding Agent and project discovery: [CODING_AGENT_TREE.md](CODING_AGENT_TREE.md).
- Extensible Language Pack Manager: [CODING_LANGUAGE_PACK_TREE.md](CODING_LANGUAGE_PACK_TREE.md).
- Tutor and verified coding-experience system: [CODING_EXPERIENCE_TREE.md](CODING_EXPERIENCE_TREE.md).

The canonical specifications are [Coding Agent and Learning Plan](../CODING/CODING_AGENT_AND_LEARNING_PLAN.md), [Language Pack Catalog](../CODING/LANGUAGE_PACK_CATALOG.md), [Language Pack Specification Template](../CODING/LANGUAGE_PACK_SPEC_TEMPLATE.md) and [Coding Experience Ledger Template](../CODING/CODING_EXPERIENCE_LEDGER_TEMPLATE.md).

The starter catalog covers major programming, scripting, systems, mobile, backend, data, functional, legacy, query, markup, configuration and build-DSL families. It is extensible, not an assertion that every language or version is mastered. Every pack begins at L0 / CATALOG_ONLY and advances only through language/version-specific evidence.

Tutor mode must teach in Hindi, English and Hinglish. Verified project work may improve local retrieval patterns and the skill ledger; no automatic foundation-model training on private owner code is permitted. Code execution requires an isolated, path-limited, network-denied-by-default sandbox and exact approved tools.

Current requirements crosswalk: JREQ-001–JREQ-064. Current dedicated system trees: 27. This is a planning-only addition: no code model, parser, LSP server, compiler, runtime, formatter, linter, test runner, debugger or sandbox has been installed or approved.


---

# 26. Google AI Studio Native Android Application Plan — 2026-12-24T23:40:09+05:30

This is the latest Android implementation-planning checkpoint. It supersedes older statements that only said “Android toolchain not selected” where the new AI Studio development workflow is concerned; it does not claim an app exists.

## 26.1 Canonical documents
- [Google AI Studio Android App Master Plan](../ANDROID/GOOGLE_AI_STUDIO_ANDROID_APP_MASTER_PLAN.md) — full scope, architecture, boundaries, phases and release gates.
- [Google AI Studio Master Build Prompt](../ANDROID/GOOGLE_AI_STUDIO_MASTER_BUILD_PROMPT.md) — copy-paste starter prompt, strictly P1 shell only.
- [Android Implementation Acceptance Matrix](../ANDROID/ANDROID_IMPLEMENTATION_ACCEPTANCE_MATRIX.md) — P0–P10, screen, OS/OEM, security and release gates.
- [Android Implementation Tree](ANDROID_IMPLEMENTATION_TREE.md) — native app, development loop, repository and release flow.
- Canonical documentation links are maintained in [docs/INDEX.md](../INDEX.md).

## 26.2 Architecture decision
Use native Kotlin + Jetpack Compose. Use Google AI Studio Build mode only for development-time generation, emulator preview, optional test-device install and reviewed source sync/export. The installed app uses local-first data and approved on-device model adapters.

Do not enable Firebase AI Logic, hosted Gemini inference, Firebase Authentication, Firestore, Cloud Run, cloud memory, analytics or silent telemetry in the initial JARVIS baseline. These optional integrations are not equivalent to offline AI and conflict with the existing no-hosted-inference rule.

## 26.3 Delivery sequence
P0 plan/toolchain/device audit → P1 native shell → P2 local data → P3 Permission Center → P4 typed assistant/policy/task core → P5 approved local inference → P6 local voice → P7 agents/A-07 → P8 notifications/device/local memory → P9 power/Vault/recovery → P10 security/accessibility/regression/release.

AI Studio output must be inspected and delivered to a dedicated JARVIS branch. If a safe branch target cannot be selected, export ZIP and review/import it locally. No direct-to-main sync, destructive overwrite or auto-merge is permitted. Main/release requires owner approval.

## 26.4 Requirement and tree alignment
- Android app planning requirement: JREQ-065.
- Unique owner requirements: JREQ-001–JREQ-065 (65).
- Dedicated subsystem trees: 28 (rows 01–28 in the tree index).
- A-07 occupies the three focused coding trees rows 25–27; this new Android implementation tree is row 28.
- All new documents remain PLANNED until source, build, test and device evidence support a state transition.

## 26.5 Current truth
No Android source, AndroidManifest, Gradle wrapper/build, package ID, APK/AAB, app model, Firebase project integration, installed dependency, permission integration, emulator test or actual-device test was generated or executed in this planning task. The historical vivo T1x Android 13 reference remains unverified for current JARVIS. Owner device audit, package/toolchain approval and screen review remain open.


---

# 27. Android Coding Studio, tools and language runtime bundles — 2026-12-25

This checkpoint supersedes earlier counts and tool status above. Current target: 29 dedicated subsystem trees and 67 requirements (JREQ-001–JREQ-067). The canonical execution/runtime tree is CODING_EXECUTION_RUNTIME_TREE.md.

## 27.1 Product scope
- Native Code Studio project home, workspace picker, editor/tabs, pack catalog, pack details, diagnostics, Run/Test Center, Tutor and toolchain/license/SBOM center.
- A-07 local coding agent handles explanation, source drafting, patch generation, debugging and test suggestions. A separate execution broker runs approved tools only.
- All visible actions use stable ACT-CODE IDs and typed service contracts. Unsupported actions remain disabled with a reason; no placeholder success states.

## 27.2 Language and tool bundle architecture
The human-readable matrix is ANDROID_LANGUAGE_TOOLCHAIN_BUNDLE_MATRIX.md; the structured 65-pack catalog is toolchains/catalog/language-packs.json. Every entry starts L0 / CATALOG_ONLY / NOT_INSTALLED / NOT_VERIFIED. Capabilities are independent: edit, explain, generate, parse, complete, format, lint, type-check, build, run, test, debug and package.

## 27.3 First Android runtime candidates
- Python: Chaquopy 17.2.0 and Python 3.13 candidate. Gradle packages the interpreter into the APK; Git stores the pack manifest, integration template, source probe and test fixture, not runtime binaries. See PYTHON_ANDROID_RUNTIME_INTEGRATION.md.
- JavaScript: QuickJS candidate; NDK/ABI and host bridge security still need proof. TypeScript additionally needs a separate transpiler.
- SQL: dedicated disposable SQLite lab; never connect user SQL to JARVIS's production DB.
- C/C++: NDK/CMake developer build of JARVIS-owned JNI/native libraries; not an on-device arbitrary compiler.
- Remaining catalog: build-host-only, source-only or parser/static tooling until a separately approved runtime exists.

## 27.4 Security and distribution
No execution in the main app process. Typed allowlisted actions, explicit Run, bounded workspace snapshots, isolated worker proof, network denial, CPU/RAM/storage/time/output limits, cancellation and cleanup are mandatory. No arbitrary pip/npm/cargo installs or executable code downloads at app runtime. Every dependency needs source/version/license/hash/SBOM/CVE and rollback evidence.

## 27.5 Google AI Studio eligibility status
Google's official help page marks AI Studio as 18+. Its prompt and direct usage flow are on hold for this teen owner; do not bypass this eligibility or use another person's account. The app architecture and implementation specs are tool-neutral and do not require AI Studio. See SRC-053.

## 27.6 Truth state
No Android app module, Python APK runtime, compiler, QuickJS runtime, SQL lab, local code model, isolated worker or device test was implemented in this documentation update. All packs remain L0/research candidate until reproducible app/device evidence is recorded.
