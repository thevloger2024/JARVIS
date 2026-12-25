# JARVIS Requirements Baseline
Status: PLANNED; this document is a normalized index, not evidence of implementation.
Owner baseline: JARVIS Master Blueprint v1.0 (2026-12-23) plus owner-approved conversation decisions captured on 2026-12-24. Unknown original message times remain UNKNOWN_NOT_RECOVERABLE.

## Requirement groups
| IDs | Requirement set | Owner acceptance evidence |
|---|---|---|
| JREQ-001–002 | Independent project; every other repository untouched | Scope and Git diff audit |
| JREQ-003 | Android first; Windows later | Android release baseline precedes Windows work |
| JREQ-004–005, 018 | Own assistant/orchestration; local inference; no hosted AI inference API or silent cloud fallback | Network-blocked end-to-end test; source and model provenance |
| JREQ-006–012, 041–043 | Lock/minimized/background behavior within Android/OEM limits; permission center; incoming/outgoing notifications and only supported actions | Actual device lifecycle, permission and notification tests |
| JREQ-013–017, 044 | Hindi, English and Roman/Devanagari Hinglish understanding, context, text and speech; code-switching | Native-speaker task suite, accuracy/latency and speech tests |
| JREQ-019–020, 042 | Power first; Deep Sleep, Watch, Active, Task, Recovery; event-driven wake | Idle/active battery, CPU, RAM, wake and Doze measurements |
| JREQ-021 | 22 agents; only A-01 has approved personal name Mobius; supervisors outside the 22 | Agent contracts, permission checks and tests |
| JREQ-022–025, 048 | Source, tool, model, dataset and version provenance; empty model baseline explicit | Reproducible source catalog, hashes, licenses and test records |
| JREQ-026–028, 040, 050 | Every change audited; exact local timestamps; append-only history and traceability | File-level before/after ledger and evidence chain |
| JREQ-029–034, 045–046 | Diagnostics, controlled repair, own-repo Git sync and safe JARVIS recovery; never wipe/reset device | Fault injection, sandbox, rollback and recovery tests |
| JREQ-035, 047 | Complete UI, file, service, permission, data, model, notification, power, recovery and test trees; review before UI coding | All dedicated tree documents reviewed and signed off |
| JREQ-036–037 | Restrained Liquid Glass only; no futuristic/sci-fi/cyberpunk/neon/HUD design | Screen-by-screen owner review and accessibility tests |
| JREQ-038–039 | Preserve workflows; no known unresolved Critical/High issues at release | Regression evidence and release gate |
| JREQ-049 | No secrets, private biometric/voice samples or sensitive owner data in public Git | Secret/privacy scan and repository review |
| JREQ-051–064 | A-07 coding agent, extensible language packs, project detection, toolchain validation, tutor/curriculum, evidence-backed experience, local learning, offline code model, sandbox, repo isolation, provenance and truthful support levels | Per-language pack, sandbox, code-quality, privacy and tutoring evidence |
| JREQ-065 | Native Android app planned and delivered through a staged, reviewed Android development workflow with Kotlin/Jetpack Compose, local-first architecture and evidence-based release | Reviewed source, branch/diff, clean Android build, tests, actual-device evidence and owner release approval |
| JREQ-066 | Broad Android API 21–37 compatibility and future-version handling, with POCO M6 5G as the first physical target and capability-gated local AI/OEM behavior | API emulator matrix, POCO audit and physical tests, multi-OEM regression, runtime capability checks and network-blocked local AI tests |

## Cross-reference
The detailed owner-requirement register (82 unique IDs, JREQ-001–JREQ-082) remains canonical at REGISTRIES/OWNER_REQUIREMENTS_REGISTER.md. This file groups rather than replaces it. Every implemented feature must link requirement → source/research → decision → UI/action → service/agent/model/dependency → code files → tests → change → commit/PR/release.

## Current truth
All requirements remain PLANNED unless the registries and test evidence explicitly show otherwise. A document, diagram, mockup or button label does not count as implementation.


| JREQ-067 | Native Android Coding Studio with extensible language packs, bundled/reproducible runtimes, tool-feature adapters, safe sandboxed execution and truthful per-language capability levels; Python prioritized on POCO M6 5G | Pack manifest/catalog, Gradle/APK build, isolated worker security suite, ABI/API tests, language-specific L3 evidence, SBOM/license/network audit and POCO resource tests |


| JREQ-068–069 | Exactly three delivery phases; Python mind/orchestrator separated from foundation model, native inference runtime and Android host | Three-phase master plan and clean layer contracts |
| JREQ-070–071 | Local-only inference; SD-card portable data home for full approved scope and safe memory/model/voice/device archive | Network-block tests; SAF/card integrity, ejection, capacity and restore evidence |
| JREQ-072–073 | Signed APK release copy on SD/repository; installation recognition using resettable app UUID and Keystore public fingerprint only | APK version/signature/hash tests; no hardware-ID use; new-phone trust/restore tests |
| JREQ-074–075 | One-time encrypted owner speaker enrollment; preserve three voice asset intake slots pending exact provenance | Enrollment/privacy/restore tests; exact voice asset license/hash/device evidence |
| JREQ-076 | Improve via reviewed persistent memory and tested experience records, not automatic private-data weight training | Memory/learning evidence, consent/deletion and offline adapter approval |
| JREQ-077 | At least 50 distinct test cases per phase plus repeat/stress runs for critical flows | Three separately evidenced test reports; NOT RUN never counts as PASS |
| JREQ-078 | 4 GB MediaTek target measurement and capability-based multi-Android compatibility | Physical audit, API/OEM/ABI tests and RAM/thermal/battery evidence |

The canonical owner register contains 81 unique requirements, JREQ-001 through JREQ-081. The canonical tree crosswalk is SYSTEM_COVERAGE_MATRIX.md. All newly added items remain PLANNED until implementation and test evidence exist.

---

## Phase 1 Requirement Status Note — 2026-12-25 (UTC)

All 78 owner requirements (`JREQ-001`–`JREQ-078`) remain preserved without reduction or deletion. This is the Phase 1 snapshot recorded before JREQ-079, JREQ-080 and JREQ-081 were appended; it is not the current total. Phase 1 (`brain/jarvis_brain/`, 67/67 stdlib contract tests PASS) addresses contract/library foundations only for: `JREQ-001`, `JREQ-004`, `JREQ-005`, `JREQ-013`–`JREQ-018`, `JREQ-021`, `JREQ-026`, `JREQ-027`, `JREQ-029`, `JREQ-038`, `JREQ-045`, `JREQ-049`, `JREQ-050`, `JREQ-068`–`JREQ-070`, `JREQ-076`, `JREQ-077`.

No requirement is marked `VERIFIED` yet because real local LLM weights, native runtime integration, and physical POCO M6 5G / 4 GB MediaTek device evidence remain `BLOCKED` / `NOT RUN`. See [`PHASE_1/PHASE_1_ARCHITECTURE_AND_AUDIT.md`](PHASE_1/PHASE_1_ARCHITECTURE_AND_AUDIT.md).

## JREQ-080 — Reusable AI Voice Kit

Provide a language-neutral provider API plus Python and Kotlin SDKs so compatible AI applications can send generated response text to the selected ASSET-007 local voice provider. Provider identity, readiness, offline-only operation and reviewed speaker permission are mandatory; no system, cloud or alternate voice fallback is allowed. Acceptance requires contract tests, real synthesis and target-device verification. See [Reusable AI Voice Module](VOICE/UNIVERSAL_VOICE_MODULE.md).


| JREQ-081 | Termux-inspired, JARVIS-owned Developer Environment in Code Studio with a persistent scoped workspace, typed command console and safe JARVIS-only Git workflows. | Allowlist/sandbox and path tests; Git engine/transport provenance; auth and Git-only network review; safe fetch/pull/conflict and approved feature-branch push tests; POCO/API/OEM evidence |

The canonical owner register now contains 82 unique requirements (JREQ-001 through JREQ-082). This additional requirement is a design request only; terminal and Git remote sync remain PLANNED.

| JREQ-082 | Optional HeyGen cloud-TTS adapter for the selected JARVIS voice, multilingual request routing, two explicit opt-in gates, no alternate voice fallback and separation from the offline Android Main Assistant | Mocked API contract tests; exact-clone language tests; network/data approval; secure server credential and Android integration review |

The optional adapter is code-ready for review but remains disabled by default. It does not grant approval to transmit app response text or change the Android app's offline-only baseline.
