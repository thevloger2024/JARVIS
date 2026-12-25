# Phase 1 test evidence — 2026-12-25 12:27 IST

PASS means the Python contract passed; model-related cases used a fake engine. P1-T26: Android host required.

Environment: Python 3.12.3, Linux x86_64
Command: cd brain && python -m tests.run_report

| Test | Result |
|---|---|
| P1-T01 | PASS |
| P1-T02 | PASS |
| P1-T03 | PASS |
| P1-T04 | PASS |
| P1-T05 | PASS |
| P1-T06 | PASS |
| P1-T07 | PASS |
| P1-T08 | PASS |
| P1-T09 | PASS |
| P1-T10 | PASS |
| P1-T11 | PASS |
| P1-T12 | PASS |
| P1-T13 | PASS |
| P1-T14 | PASS |
| P1-T15 | PASS |
| P1-T16 | PASS |
| P1-T17 | PASS |
| P1-T18 | PASS |
| P1-T19 | PASS |
| P1-T20 | PASS |
| P1-T21 | PASS |
| P1-T22 | PASS |
| P1-T23 | PASS |
| P1-T24 | PASS |
| P1-T25 | PASS |
| P1-T26 | BLOCKED |
| P1-T27 | PASS |
| P1-T28 | PASS |
| P1-T29 | PASS |
| P1-T30 | PASS |
| P1-T31 | PASS |
| P1-T32 | PASS |
| P1-T33 | PASS |
| P1-T34 | PASS |
| P1-T35 | PASS |
| P1-T36 | PASS |
| P1-T37 | PASS |
| P1-T38 | PASS |
| P1-T39 | PASS |
| P1-T40 | PASS |
| P1-T41 | PASS |
| P1-T42 | PASS |
| P1-T43 | PASS |
| P1-T44 | PASS |
| P1-T45 | PASS |
| P1-T46 | PASS |
| P1-T47 | PASS |
| P1-T48 | PASS |
| P1-T49 | PASS |
| P1-T50 | PASS |


## 2026-12-25 — Hardening regression evidence addendum
- This addendum does not supersede the historical test table above.
- Added regression coverage for lazy exports, model single-flight loading, tool error/audit/timeout behavior, JSON v0 schema migration, corrupt-file preservation, expiry pruning, SENSITIVE rejection, failed-write rollback and correction-chain deletion.
- P1-T36 was changed to inspect AST import nodes rather than matching ordinary words in comments/identifiers.
- P1-T46 now claims only the memory admission boundary; Brain-to-memory integration is not implemented and is not tested here.
- P1-T50 now repeats brain/model/tool/memory deterministic contract flows 50 times.
- Execution in this GitHub connector session: NOT RUN. Do not infer PASS from the existence of tests.
