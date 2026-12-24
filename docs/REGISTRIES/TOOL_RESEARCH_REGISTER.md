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
