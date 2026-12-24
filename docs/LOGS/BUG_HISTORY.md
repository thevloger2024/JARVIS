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