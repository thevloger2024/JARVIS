# Tool / Framework Research Register
Status: RESEARCH_REQUIRED; this table is the planning register, not approval.

| ID | Candidate / category | Evidence to capture | Current disposition |
|---|---|---|---|
| TR-001 | Kotlin / Android SDK / Jetpack Compose | Official release, API range, license, security, build and device compatibility | NOT_PINNED |
| TR-002 | Local inference runtime | Android ABI, CPU/GPU/NPU, license, model format, memory, energy | CANDIDATES_ONLY |
| TR-003 | ASR / VAD / wake-word / TTS | Hindi/English/Hinglish quality, offline mode, audio routing, battery and artifact licenses | CANDIDATES_ONLY |
| TR-004 | Local storage / database / encryption | Migration, backup, encryption boundary, deletion and performance | NOT_STARTED |
| TR-005 | Background scheduling | Android API/FGS/Doze/OEM behavior and permission policy | NOT_STARTED |
| TR-006 | CI, lint, tests and SBOM | Reproducibility, licensing, secret scanning and evidence output | NOT_STARTED |

Every tool research must capture exact queries, URLs, publication/release/version, access time, publisher, license, source type, security/privacy, dependencies, network, cost/account, alternatives, device resource profile and approval. An unpinned candidate is not a dependency.

| TR-007 | Local code-capable model and Android inference runtime | Offline code quality, context, tool use, quantization, RAM/storage/energy and exact model license | NOT_STARTED |
| TR-008 | LSP server adapters | Exact per-language server, protocol compatibility, binary/runtime, license, resource and offline behavior | RESEARCH_ONLY; SRC-015 |
| TR-009 | Tree-sitter parser/grammar ecosystem | Parser/grammar availability, bindings, grammar license, language-version coverage and error behavior | RESEARCH_ONLY; SRC-016 |
| TR-010 | Static analysis: Semgrep CE and CodeQL | Language/compiler matrices, actual analysis depth, rules/query licenses and offline CI integration | RESEARCH_ONLY; SRC-017/018 |
| TR-011 | GitHub Linguist | Language detection accuracy, file classification, vendored/generated overrides, runtime dependencies and license | RESEARCH_ONLY; SRC-019 |
| TR-012 | OpenRewrite | Supported language/data formats, recipe license, exact version, migration correctness and tests | RESEARCH_ONLY; SRC-020 |
| TR-013 | Local code execution sandbox | Android isolation, path/network/credential boundaries, CPU/RAM/disk/time limits and cleanup | NOT_STARTED |
| TR-014 | Language-specific compiler/build/test toolchains | Exact P0 language versions, supported ABI, package managers, reproducibility and offline behavior | NOT_STARTED |
| TR-015 | Google AI Studio Build mode — native Android app generation | Android option, Kotlin/Compose output, emulator, physical-device install, GitHub sync, ZIP export, generated service/dependency changes, privacy and terms | RESEARCHED_FOR_PLAN_ONLY; SRC-021–SRC-025; not a production app dependency |
| TR-016 | Android foreground services / background policy / Doze / notifications | API 31+ background starts, API 34+ service types and while-in-use checks, Doze/App Standby and user-granted notification access | SOURCE_SNIPPETS_ONLY; SRC-026–SRC-031; recheck official pages at implementation |


| TR-017 | Android API 21–37 compatibility and POCO M6 5G local-AI device profile | min/target/compile API, AndroidX minSdk, OS behavior changes, ABI/CPU/GPU/NPU support, official ML Kit GenAI device list, RAM, thermal/battery, OEM background policy and emulator/physical evidence | RESEARCHED_FOR_PLAN_ONLY; SRC-032–SRC-044; physical audit and app implementation NOT RUN |


| TR-018 | Python on Android via Chaquopy Gradle plugin | Current plugin/Python version, AGP/Gradle/Kotlin compatibility, minSdk, ABI, packages/wheels, license, APK size, buildPython and isolated-process feasibility | RESEARCHED_CANDIDATE_ONLY; SRC-045–SRC-046; no JARVIS build |
| TR-019 | Python package availability for Android | Python-version-specific wheels, native ABI availability, license, dependencies, security advisories, hashes and offline packaging | NOT_STARTED; initial requirements file intentionally empty |
| TR-020 | QuickJS JavaScript runtime | Exact source/release/license, Android NDK/ABI, ES version, host bridge, memory/time limits and conformance tests | RESEARCHED_CANDIDATE_ONLY; SRC-048 |
| TR-021 | Android isolated-process execution broker | isolatedProcess semantics, IPC, app data visibility, native runtime loading, no-permission proof and adversarial tests | DESIGN_CANDIDATE_ONLY; SRC-049; not implemented |
| TR-022 | Google Play interpreted / dynamic code distribution policy | Runtime package loading, executable code downloads, user-generated scripts, app permissions and policy review | RESEARCHED_FOR_DESIGN; SRC-050–SRC-051 |
| TR-023 | SQLite / Room local data and SQL sandbox | Disposable SQL database, production-data separation, migrations, query limits, Android API behavior | SEARCH_SNIPPET_ONLY; SRC-052; official page re-open required |
| TR-024 | Android NDK / CMake toolchain | Host installation, ABI builds, JNI boundaries, native library packaging, license, app size and security | RESEARCHED_FOR_DESIGN; SRC-047; no NDK installed |
| TR-025 | Google AI Studio eligibility | Official access age, product terms, data handling and alternative tool-neutral build workflow | 18+ restriction verified; SRC-053; no new AI Studio prompt or access instructions |


| TR-026 | LiteRT-LM Android runtime | Kotlin API, model format and provenance, CPU/GPU/NPU backend, exact supported models, Android API/ABI, memory, latency, thermal, license and offline behavior | RESEARCHED_CANDIDATE_ONLY; SRC-056/057 |
| TR-027 | llama.cpp Android runtime | Exact version/commit, GGUF model, Android build/ABI, ContentResolver staging, CPU/GPU kernels, license, resource use and offline tests | RESEARCHED_CANDIDATE_ONLY; SRC-058 |
| TR-028 | Android SD-card / SAF portable data home | Android API restrictions, OEM picker, persistable URI, eject/full/read-only/corruption, atomic journal/snapshot and restore | RESEARCHED_FOR_DESIGN; SRC-054/055; device test pending |
| TR-029 | Installation identity / Android Keystore | Resettable UUID, key-pair lifecycle, Keystore invalidation, portable public fingerprint and cross-device restore threat model | RESEARCHED_FOR_DESIGN; SRC-061/062; implementation pending |
| TR-030 | Local speaker identification / voice profile | sherpa-onnx runtime, exact speaker model, false accept/reject, enrollment, replay risk, profile encryption, consent and cross-device restore | CANDIDATE_ONLY; SRC-060; asset/model not selected |
| TR-031 | Persistent memory, RAG and LoRA/PEFT learning | Distinguish memory/retrieval/experience ledger from model training; dataset rights, compute, validation and adapter rollback | RESEARCHED_FOR_DESIGN; SRC-063/064 |
| TR-032 | APK-on-SD and repeat installation workflow | Android package installer, app signature/version/hash, app-private installation, OS permission lifecycle and card release archive | RESEARCH_REQUIRED; Android installer test pending |
| TR-033 | 4 GB MediaTek local inference profile | Exact SoC/API/ABI/RAM/thermal and CPU/GPU/NPU drivers, model/context RAM, ASR/TTS concurrency and battery | NOT_STARTED; owner handset audit pending |
