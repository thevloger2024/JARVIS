# Accepted Research Findings (Planning-Level)
Captured: 2026-12-24. These findings guide constraints only; they do not approve a model or implementation.

| Finding ID | Finding | Evidence/source | Consequence | Confidence/state |
|---|---|---|---|---|
| FIND-001 | Android app components operate within OS lifecycle and permission boundaries | SRC-008 | Background and lock-screen guarantees must be conditional | High-level official docs opened; implementation tests pending |
| FIND-002 | NotificationListenerService requires user-enabled special access and exposes callbacks/actions only within platform/source limits | SRC-010 | Notification functionality must be opt-in and action-aware | Official API reference opened; device test pending |
| FIND-003 | Local ASR/TTS/VAD capability exists in sherpa-onnx project and Android examples | SRC-003/004/005 | Runtime is a candidate for evaluation only | Research evidence; exact release/device fit not verified |
| FIND-004 | Shruti report describes Hindi/English/Hinglish ASR candidate with quantized artifact claims | SRC-001/002 | Benchmark on real target and check exact artifact license/runtime | Candidate only; not approved |
| FIND-005 | Maya 2 Native published checkpoint/resource information exceeds the initial phone resource baseline | SRC-006/007 | Do not select as target-phone baseline without new device evidence | Not suitable for present baseline; may be reconsidered for another compute target |

Search-only snippet evidence is not equivalent to opening a primary source. See SOURCE_CATALOG.md and RESEARCH_SESSION_LOG.md for counts and limitations.
