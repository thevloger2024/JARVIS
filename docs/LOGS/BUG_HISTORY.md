# Bug / Defect History
Append-only. No application build or runtime exists yet, so no app defect can be claimed reproduced or fixed.

| Defect ID | Date/time | Scope | Status | Evidence / next action |
|---|---|---|---|---|
| DOC-001 | 2026-12-24T17:03:27+05:30 | Repository documentation coverage: dedicated tree files were listed as required but missing | FIX PLANNED IN CURRENT DOCUMENTATION CHANGE | Verify every required path exists after commit |
| DOC-002 | 2026-12-24T17:03:27+05:30 | README contained link to absent docs/RESEARCH/RESEARCH_BACKLOG.md | FIX PLANNED IN CURRENT DOCUMENTATION CHANGE | Add backlog and verify links |
| DOC-003 | 2026-12-24T17:03:27+05:30 | Combined tree file described itself as not committed although it was in main | FIX PLANNED IN CURRENT DOCUMENTATION CHANGE | Append dated status correction |

A defect is closed only after a specific verification result is recorded. Do not call a documentation gap an app bug.


## Resolution evidence — 2026-12-24T19:41:20+05:30 (audit branch)

The original defect rows above are preserved as append-only history. The following results supersede their earlier planned status:

| Defect ID | Resolution | Verification evidence |
|---|---|---|
| DOC-001 | FIXED / VERIFIED IN AUDIT BRANCH | All 24 canonical subsystem-tree documents are present in the 91-file baseline; the tree index and crosswalk resolve. |
| DOC-002 | FIXED / VERIFIED IN AUDIT BRANCH | `docs/RESEARCH/RESEARCH_BACKLOG.md` exists and the README relative link resolves. |
| DOC-003 | FIXED / VERIFIED IN AUDIT BRANCH | The master specification states that it is committed to the independent JARVIS repository; the latest main snapshot contains the file. |
| DOC-004 | FIXED / VERIFIED IN AUDIT BRANCH; MERGE PENDING | Replaced the duplicate obsolete source-tree description and legacy 13-tree inventory with canonical references, and reconciled the bootstrap checklist with verified evidence. |

The audit branch is based on main commit `3eef105a10a06646dc0298198cbd0804e5464733`. These corrections become the main-branch state only after the pull request is reviewed and merged.

## DOC-005 — Documentation catalog omissions
- Found: `docs/INDEX.md` omitted links to `docs/LOGS/DECISION_LOG.md` and `docs/REPOSITORY/GIT_POLICY.md`.
- Impact: a new AI agent could miss approved decisions and the repository safety/branch policy when following the catalog.
- Correction: add both entries to the canonical documentation index and include their authority in the AI-agent start guide.
- Status: FIXED IN ALIGNMENT BRANCH; awaits PR review/merge.

## DOC-006 — No single mandatory AI-agent reading route
- Found: root `AGENTS.md` gave broad instructions but no ordered onboarding route, file-ownership map or explicit conflict-resolution hierarchy.
- Impact: different agents could choose different starting documents or treat summaries, candidate registries and historical notes as equally authoritative.
- Correction: add `docs/AI_AGENT_START_HERE.md`, wire it into `AGENTS.md`, README and docs index, and document current evidence limits.
- Status: FIXED IN ALIGNMENT BRANCH; awaits PR review/merge.

## DOC-007 — A-07 coding scope not mapped as a requirement/tree/plan
- Found: the A-07 role existed, but the owner-requested language-pack and experience-through-verified-work scope lacked a dedicated requirement, design tree and specialized plan.
- Impact: future agents could miss the coding-language request or overstate an implementation that does not exist.
- Correction: add JREQ-051, a dedicated A-07 tree and a PLANNED coding-language-pack/verified-learning plan, with explicit no-self-modification and no-cross-repo-learning boundaries.
- Status: FIXED IN ALIGNMENT BRANCH; awaits PR review/merge.


## DOC-008 — Duplicate JREQ-051 and stale project coverage counts
- Found: the A-07 Coding Agent had two separate JREQ-051 rows; the system matrix repeated the same ID and scope line; the tree index carried an older 25-tree block plus a duplicated row 25; README/docs index contained repeated coding sections and obsolete counts.
- Impact: AI agents could misread requirements as duplicates or miss the current project tree.
- Correction: merge A-07 wording into one JREQ-051, retain JREQ-052–064, add JREQ-065 for Android app delivery, normalize the dedicated tree index to 28 rows and the unique owner/matrix requirements to 65 IDs, and rewrite the key catalog/summary files.
- Status: FIX INCLUDED IN ALIGNMENT BRANCH; awaiting structural/link verification.

## DOC-009 — No complete Google AI Studio Android delivery plan
- Found: Android first was a global goal, but no complete native Android + Google AI Studio generation/export/branch workflow, milestone acceptance matrix or phase-limited starter prompt existed.
- Impact: a development agent could generate the wrong project type, enable remote Firebase/Gemini integration, sync to main, or skip emulator/device and independent build tests.
- Correction: add four dedicated Android plan/tree files and link them to permissions, background lifecycle, local AI/network, voice, power, architecture, testing, source control and release.
- Status: FIX INCLUDED IN ALIGNMENT BRANCH; awaiting structural/link verification.

## Prototype 2 Bug Fixes — 2026-12-27 (UTC)

| Defect ID | Scope | Root Cause | Fix & Status |
|---|---|---|---|
| APP-001 | `VoiceService.kt` | `playWavAudioBlocking` used `MODE_STATIC` + `Thread.sleep(20L)`, silently returned on `AudioTrack.Builder()` failure, swallowed exceptions, and did not check `STATE_INITIALIZED` before `stop()`. | Switched to `MODE_STREAM` chunked writes, added `STATE_INITIALIZED` checks, and surfaced playback errors into `TtsState.engineInfo` + `VoiceScreen`. **FIXED IN BRANCH; CI verification pending.** |
| APP-002 | `DeviceAuditProvider.kt` | `DIAG-KEYSTORE` still reported `"INFO"` / `"fallback"` after `VaultCrypto` became fail-closed; `mithiVoiceReady` defaulted to `true`; dead duplicate `display != null` branch. | Updated `DIAG-KEYSTORE` to `BLOCKED` without Keystore, defaulted `mithiVoiceReady = false`, removed duplicate branch. **FIXED IN BRANCH; unit test added.** |
| APP-003 | `LocalIntentRouter.kt` | Case-sensitive `removePrefix` broke `"ADD TASK ..."`; blank `"remember   "` could save an empty memory note. | Replaced with safe index slicing, added empty-input guards, and added `tasks`, `time`/`date`, `voice status`, and `version` commands. **FIXED IN BRANCH; unit test added.** |
| APP-004 | `MithiTinyVoiceBackend.kt` / `MithiAssetVerifier.kt` | Redundant ternary in `catch` block and full `readBytes()` allocation for LICENSE/NOTICE existence check. | Simplified `loadState` branch and switched to `stream.read() >= 0`. **FIXED IN BRANCH.** |
| APP-005 | `VoiceScreen` / `JarvisPreferences` | Existing `speechRate` / `speechPitch` prefs and `setSpeechParams()` had no UI controls; no auto-speak option. | Added Rate/Pitch sliders, Reset Defaults, Custom Speech Tester, and persisted `autoSpeakReplies` toggle in both `VoiceScreen` and `AssistantScreen`. **FIXED IN BRANCH.** |
| APP-006 | `MoreScreen.kt` / `RepoHistoryScreen` / `VaultScreen` | Stale `"ASSET-007 Blocked"`-only badge, hardcoded Phase 1 `"Verified"` badge, and no unlocked-device warning in Vault. | Updated badges honestly and added `isDeviceSecure` notice in `VaultScreen`. **FIXED IN BRANCH.** |
| APP-007 | `JarvisDatabaseHelper.kt` | Dead no-op `action_id_fix()` helper and `scratchpads` omitted from non-vault JSON export/restore. | Removed helper and added `scratchpads` export/restore (Vault stays excluded). **FIXED IN BRANCH; unit test added.** |
