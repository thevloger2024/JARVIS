# Research Register

| ID | Research question | Sources | Status |
|---|---|---|---|
| R-001 | Local Hindi/English/Hinglish ASR | SRC-001/002 | PARTIAL; Shruti candidate |
| R-002 | Android local speech runtime | SRC-003/004/005 | PARTIAL; sherpa-onnx candidate |
| R-003 | Phone-friendly multilingual TTS | SRC-006/007 | PARTIAL; Maya2 not phone baseline |
| R-004 | Android mic/FGS restrictions | SRC-009 | Search-result only |
| R-005 | Notification read/dismiss API | SRC-010 | API page opened |
| R-006 | Doze/App Standby | SRC-011 | Search-result only |
| R-007 | App architecture/sandbox | SRC-008/012 | Fundamentals opened; architecture snippet only |
| R-008 | Special app permissions | SRC-014 | Search-result only |
| R-009 | Indic-Transcribe-Flex | None verified | UNVERIFIED |
| R-010 | Local conversational LLM for target phone | SRC-073 plus SRC-066–SRC-072 | PARTIAL; Qwen3-0.6B GGUF is an unapproved PoC candidate only; exact artifact revision/hash, owner approval and handset benchmarks pending |
| R-011 | Small offline Hindi/English TTS | Pending | NOT_STARTED |
| R-012 | Low-power wake word/DSP | Pending | NOT_STARTED |
| R-013 | Compose/navigation/testing versions | Pending | NOT_STARTED |
| R-014 | Secure Git client on Android | Pending | NOT_STARTED |
| R-015 | Sandboxed self-repair/rollback | Pending | NOT_STARTED |
| R-016 | Liquid Glass Compose/accessibility | Pending | NOT_STARTED |

| R-017 | Multi-language coding architecture, parsers, language servers, static analysis and language detection | SRC-015–SRC-020 | PARTIAL; modular pack design justified, no tool/model approved |

| R-018 | Native on-device LLM runtime for Android (LiteRT-LM vs llama.cpp) | SRC-056–SRC-058, SRC-066–SRC-072 | PARTIAL; llama.cpp CPU/arm64 is a conditional PoC candidate; Chaquopy 17.2 is a documented Python-host candidate; minSdk 24 and Kotlin 2.2.10 constraints cross-checked; native build and device tests NOT RUN |
| R-019 | SD card / SAF portable archive and crash-safe restore | SRC-054/055 | PARTIAL; platform restrictions researched; OEM/card tests pending |
| R-020 | JARVIS installation identity without hardware IDs | SRC-061/062 | PARTIAL; resettable app UUID + Keystore key design; physical implementation pending |
| R-021 | Offline speaker identification / one-time voice enrollment | SRC-060 | PARTIAL; runtime capability researched; exact model/license and owner asset IDs pending |
| R-022 | Owner-supplied voice and two Hugging Face TTS voices | Not identified in current tracked tree | BLOCKED / asset identity not recoverable from current repository files; do not invent substitutes |
| R-023 | Usage-based memory versus on-device training / LoRA | SRC-063/064 | PARTIAL; memory-first recommendation; no training pipeline selected |
| R-024 | 4 GB MediaTek model/runtime resource feasibility | SRC-057/059 | PARTIAL; exact handset/SoC and SD capacity not audited; target benchmark required |
| R-025 | Exactly three phases and ≥50 tests per phase | Owner request; THREE_PHASE_MASTER_PLAN.md | DOCUMENTED; all 150 tests NOT RUN |


| R-026 | External memory / retrieval versus model-parametric training | SRC-065 | RESEARCHED; supports memory-first architecture; no embedding/index runtime selected |


## Phase 1 G1/G2 checkpoint — 2026-12-25

- R-018 remains PARTIAL: llama.cpp is still a conditional candidate. The exact b13709 pre-release commit and Android NDK r30 / CMake 3.22.1 build inputs are now pinned for an isolated proof-of-build only.
- RQ-018 is IN_PROGRESS: the API-24 arm64 CMake/JNI build recipe and PR workflow have been added; no successful run is yet evidenced.
- This does not approve llama.cpp for production, add it to the Android app, or change minSdk 24. Transitive dependency/license scan and CI build are still pending.


## G1/G2 evidence update — 2026-12-25

- G2 is now **PASS for the isolated Android API-24 / arm64-v8a compile/link proof**. GitHub Actions run 51749129194 built the pinned llama.cpp source and JNI probe; ELF64/AArch64 verification succeeded. See docs/PHASE_1/LLAMA_CPP_API24_POC.md.
- G1 remains PARTIAL: exact source/toolchain pins and upstream root MIT license are recorded, but the full transitive/vendor notice and SBOM audit is not complete.
- The runtime remains candidate-only and is not integrated into the production Android app. Physical runtime loading/inference/device measurements remain NOT RUN.


| R-012 | Termux-inspired Android developer environment and safe Git operations | SRC-080–SRC-089 | PARTIAL / architecture review completed; no JGit/native Git dependency approved and no Android device tests run |

## R-027 — First ASSET-007 local reference-conditioned TTS prototype

- Sources: SRC-093/SRC-094.
- Status: PARTIAL. IndicF5 Python backend and Windows test runner source exist on a review branch; model weights, first local inference, similarity review and device verification remain pending.
- Scope: JREQ-079 / ASSET-007; Hindi-only desktop prototype. Not a new JARVIS checkpoint and not a model fine-tune.


| R-028 | Clean-room compact Hindi-first ASSET-007 single-speaker TTS architecture and scratch training pipeline | SRC-095/SRC-096 plus JARVIS implementation review | PARTIAL: architecture source, integrity loader, loss and training CLI added; actual corpus/G2P/training/voice quality/device validation blocked |
