# Tool / SDK / Dependency Registry
No application dependency is approved or installed.

| ID | Candidate | Purpose | Version pinned? | Evidence | Status |
|---|---|---|---|---|---|
| TOOL-001 | Kotlin/Android SDK/Gradle/Jetpack Compose | Android foundation | No | Android docs research started | RESEARCH_REQUIRED |
| TOOL-002 | sherpa-onnx | Local speech runtime | No exact release | SRC-003/004/005 | CANDIDATE_ONLY |
| TOOL-003 | Cactus needle | Shruti runtime candidate | No exact release | Referenced in SRC-001/002 | CANDIDATE_ONLY |
| TOOL-004 | Maya2 inference engine | TTS evaluation | Not fully pinned | SRC-006/007 | NOT_SUITABLE_FOR_PHONE_BASELINE |

For every dependency: exact version/commit, maintainer, license, transitive dependencies, API/ABI, native libs, APK size, security advisories, telemetry/network, permissions, privacy, resources/battery, alternatives, owner approval and upgrade policy.

| TOOL-005 | Code-capable local model/runtime | Offline code reasoning and generation | No | No verified phone-compatible model selected | RESEARCH_REQUIRED |
| TOOL-006 | LSP server adapters | Diagnostics, completion, symbol navigation | No | SRC-015; per-language server selection pending | RESEARCH_ONLY |
| TOOL-007 | Tree-sitter and per-language grammars | Parsing and syntax trees | No | SRC-016; each grammar/license must be checked | RESEARCH_ONLY |
| TOOL-008 | GitHub Linguist | File/repository language detection | No | SRC-019; runtime/dependency review pending | RESEARCH_ONLY |
| TOOL-009 | Semgrep CE | Static pattern/best-effort analysis | No | SRC-017; supported language and analysis depth vary | RESEARCH_ONLY |
| TOOL-010 | CodeQL CLI | Static semantic analysis for supported languages | No | SRC-018; supported language/compiler matrix is finite | RESEARCH_ONLY |
| TOOL-011 | OpenRewrite | Java/Kotlin/Groovy transformations and selected data/build formats | No | SRC-020; license and recipe compatibility review required | RESEARCH_ONLY |

No candidate above is approved, pinned, downloaded or installed.

| TOOL-012 | Chaquopy Gradle plugin and Python runtime | 17.2.0 / Python 3.13 candidate | No | SRC-045–SRC-046; MIT SDK license, Python PSF-2.0 license; minSdk24; arm64-v8a/x86_64 candidates | RESEARCHED_CANDIDATE_NOT_INSTALLED |
| TOOL-013 | QuickJS JavaScript engine | 2026-06-04 candidate | No | SRC-048; MIT; Android build, ABI, memory and host bridge not validated | RESEARCH_ONLY |
| TOOL-014 | Android NDK / CMake / JNI | Version not selected | No | SRC-047; use only for app-owned native libraries built by Gradle | RESEARCH_ONLY |
| TOOL-015 | Isolated code-execution worker | Service candidate with isolatedProcess=true | No | SRC-049; service is a no-permission isolated process; runtime compatibility and sandbox adversarial tests not run | DESIGN_ONLY |
| TOOL-016 | SQLite / Room for local coding data | Version not selected | No | SRC-052 search result only; user SQL lab must be a separate disposable DB | RESEARCH_REQUIRED |


| TOOL-017 | llama.cpp native CPU library | Isolated JNI compile/link proof only; no app integration | Commit 4d2408eae12dd2c937c6ee5d3325f2fcbcd9b009; NDK 30.0.16248370; CMake 3.22.1 | SRC-074–SRC-079; root MIT license checked; transitive SBOM/build not complete | POC_BUILT_API24_ARM64_COMPILE_LINK_VERIFIED; NOT APPROVED FOR PRODUCTION |


TOOL-017 evidence addendum (2026-12-25): GitHub Actions run 51749129194 passed Android API-24 / arm64-v8a CMake configure, native library/JNI compile-link and ELF64/AArch64 verification. This is isolated build evidence only; llama.cpp remains unapproved for app integration. Transitive license/SBOM and physical device evidence remain open.
| TOOL-017 | llama.cpp native CPU library | Isolated JNI GGUF load/generation source PoC; no app integration | Commit 4d2408eae12dd2c937c6ee5d3325f2fcbcd9b009; NDK 30.0.16248370; CMake 3.22.1 | SRC-074–SRC-079; root MIT license checked; transitive SBOM/build not complete | POC_SOURCE_ADDED; BUILD_NOT_VERIFIED; NOT APPROVED FOR PRODUCTION |


TOOL-017 PR #17 verification addendum (2026-12-25): CI run `51750341580` passed the expanded JNI compile/link and four native symbol checks for Android API24 / arm64-v8a. Artifact ID `17834667204`; native shared-library SHA-256 `039ea5516b775f0b5534a4d2463ea2458c8d01e32418ecef1543de18e86efb17`. This is still a native **build-only** prototype; no APK integration, runtime model load, prompt generation, device benchmark or production approval. Transitive/vendor SBOM review remains incomplete.

## TOOL-018 — IndicF5 local reference-conditioned TTS

| Tool | Source / setup | Version pin | License / review | Status |
|---|---|---|---|---|
| TOOL-018 | Official AI4Bharat IndicF5 Python package; upstream install route; Python 3.10 in model guide | IndicF5 Python source commit 13f7c4d627cc10111aea8fe9c0039462cacacdc7; model revision fb652a96e508091045890dae5bb99fe511facbcf; transformers<4.50, numpy<=1.26.4, huggingface_hub>=0.34,<1.0 | SRC-093/SRC-094; MIT model card; dependency closure, notices, SBOM and Windows install still to verify | PROTOTYPE_SOURCE_ONLY; NOT INSTALLED |


## TOOL-019 — PyTorch / NumPy scratch-training stack — 2026-12-26

| ID | Candidate | Purpose | Version pinned? | Evidence | Status |
|---|---|---|---|---|---|
| TOOL-019 | PyTorch + NumPy (+ pytest for tests) | Offline research/training and CPU model tests for `voice-kit/asset007_tinytts`; not an Android runtime | Project constraints: torch>=2.2, numpy>=1.24, pytest>=8. Task sandbox observed torch 2.10.0+cpu, NumPy 2.3.5, pytest 9.0.2 | Local six-test suite and one synthetic-only training smoke; exact transitive license/SBOM/security review remains open | SANDBOX-ONLY; NOT APPROVED AS APP DEPENDENCY |

## TOOL-020 — Microsoft ONNX Runtime (`1.32.0`) — 2026-12-26

| ID | Dependency | Purpose | Version Pinned | Privacy / Manifest / Size Impact | Status |
|---|---|---|---|---|---|
| TOOL-020 | `com.microsoft.onnxruntime:onnxruntime-android:1.32.0` (app) & `com.microsoft.onnxruntime:onnxruntime:1.32.0` (JVM test) | Offline CPU execution of Mithi Tiny v1 ONNX graphs (`word_encoder`, `reader`, `writer_mem`, `writer_kv`, `decoder`) | Yes (`gradle/libs.versions.toml`: `onnxruntime = "1.32.0"`) | `MIT` license; `ai.onnxruntime.TelemetryInitializer` stripped via `tools:node="remove"`; `INTERNET` / `ACCESS_NETWORK_STATE` absent from merged APK (`aapt2 dump permissions` verified); 4 ABI `.so` pairs add ~150 MB uncompressed native libs to universal debug APK (`183,246,579` bytes total). Zero telemetry/network access. | `APPROVED_FOR_TESTING_RELEASE` (`35/35` JVM/Robolectric tests PASS; POCO M6 5G RAM/latency profiling `NOT RUN`) |

