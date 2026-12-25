# Tool Registry
Status: planning and repository bootstrap only; no Android build/test toolchain installed or run.

| Tool ID | Tool / provider | Purpose in current baseline | Version evidence | Status |
|---|---|---|---|---|
| T-001 | ChatGPT Web Search/Open interface | Public source research | Product build/version not exposed | USED_FOR_RESEARCH; VERSION_UNAVAILABLE |
| T-002 | GitHub repository connector | Read/write the independent JARVIS repo | Connector/API tool version not exposed | USED_FOR_REPOSITORY_OPERATIONS |
| T-003 | Android SDK / Gradle / Kotlin | Future Android build | Not selected or run | NOT_INSTALLED/NOT_VERIFIED |
| T-004 | Unit/UI/device testing tools | Future tests | Not selected or run | NOT_STARTED |
| T-005 | Secret/SBOM/documentation validators | Future CI checks | Not selected or run | NOT_STARTED |

For every future tool record exact product/version, official source, purpose, commands, permissions, network/telemetry, account/API/cost, input/output data, license/terms, security posture, Android/API/ABI compatibility, alternatives, approval, last use and result. Research tools must be recorded as well as build tools.

| T-006 | Language Server Protocol (LSP) ecosystem | Future multi-language code navigation/diagnostics adapter | Specification 3.18 observed; individual server versions not pinned | RESEARCH_ONLY |
| T-007 | Tree-sitter | Future incremental parser/syntax-tree adapter | Official docs reviewed; grammar versions/licenses vary | RESEARCH_ONLY |
| T-008 | GitHub Linguist | Future project/file language detection candidate | Repository documentation reviewed; exact release not pinned | RESEARCH_ONLY |
| T-009 | Semgrep Community Edition | Future local static-analysis candidate | Supported-language documentation reviewed; CE limitations apply | RESEARCH_ONLY |
| T-010 | CodeQL CLI | Future static-analysis candidate | Supported-language/compiler matrix reviewed; exact bundle not pinned | RESEARCH_ONLY |
| T-011 | OpenRewrite | Future source transformation/migration candidate | Open-source language support includes Java/Kotlin/Groovy and selected formats; not universal | RESEARCH_ONLY |

These are public research references, not selected or installed dependencies.
| T-012 | Google AI Studio Build mode | Future development-time native Android code generation, emulator preview, GitHub branch sync or ZIP export | Official docs and codelab reviewed 2026-12-24; no JARVIS app generated in this task | RESEARCHED_FOR_PLAN_ONLY |


| T-013 | Chaquopy 17.2.0 / Python 3.13 | Candidate Android Python runtime packaged by Gradle; source/tool versions, ABI, minSdk and package licenses must be pinned | Research only; SRC-045–SRC-046; NOT INSTALLED |
| T-014 | QuickJS 2026-06-04 | Candidate embeddable JavaScript engine; NDK/ABI/bridge/sandbox proof required | Research only; SRC-048; NOT INSTALLED |
| T-015 | Android NDK / CMake / JNI | Build-host tooling for app-owned native C/C++ libraries, not a general user-code compiler | Design reference; SRC-047; NOT INSTALLED |
| T-016 | Android isolatedProcess service | Candidate no-permission worker boundary for code execution | API behavior opened; sandbox proof NOT RUN; SRC-049 |
| T-017 | SQLite / Room | Candidate disposable SQL lab and app-owned local data abstraction | Room record search-only; SRC-052; not selected for user SQL runtime |
| T-018 | Google AI Studio | Development service with 18+ availability requirement | AGE-GATED; no prompt/use instructions in this project change; SRC-053 |

---

## Phase 1 Registered Built-in Tools (`ToolBroker`) — 2026-12-25 (UTC)

All Phase 1 tools run strictly offline via typed allowlist in `brain/jarvis_brain/tools/broker.py` with escalation checks, input/output schema validation, cooperative cancellation, bounded timeouts, and immutable `ToolAuditRecord` entries.

| Tool ID | Risk | Network | Status |
|---|---|---|---|
| `system.status` | `LOW` | `NONE` | `TESTED` (contract scope only) |
| `system.help` | `LOW` | `NONE` | `TESTED` (contract scope only) |
| `system.capabilities` | `LOW` | `NONE` | `TESTED` (contract scope only) |
| `system.clock` | `LOW` | `NONE` | `TESTED` (contract scope only) |

Note: No shell, Vault, credential, network, or A-07 compiler/runtime execution tools are registered in Phase 1.


| T-019 | llama.cpp b13709 pre-release commit 4d2408eae12dd2c937c6ee5d3325f2fcbcd9b009 | Isolated CPU-only JNI compile/link proof for Android API24 arm64-v8a | Root MIT license inspected; NDK r30 and CMake 3.22.1 pinned; transitive license scan and build result pending | POC_BUILT_API24_ARM64_COMPILE_LINK_VERIFIED; NOT A PRODUCTION DEPENDENCY |


T-019 evidence addendum (2026-12-25): CI run 51749129194 succeeded for API24 / arm64-v8a. The JNI probe linked against the pinned llama.cpp library and ELF64/AArch64 checks passed. Device runtime loading, model inference and production approval remain outstanding.
| T-019 | llama.cpp b13709 pre-release commit 4d2408eae12dd2c937c6ee5d3325f2fcbcd9b009 | Isolated CPU-only JNI GGUF load/generation prototype for API24 arm64-v8a | Root MIT license inspected; NDK r30 and CMake 3.22.1 pinned; transitive license scan and native build pending | POC_SOURCE_ADDED; BUILD_NOT_VERIFIED; NOT A PRODUCTION DEPENDENCY |


T-019 expanded native-source verification addendum (2026-12-25): PR #17 head `a5ee31c77146bdf45b04c4cd6ff522e7871f5629` passed GitHub Actions run `51750341580` for Android API24 / arm64-v8a. The GGUF JNI source compiled/linked; ELF64/AArch64 verified; dynamic exports nativeLoad/nativeGenerate/nativeCancel/nativeUnload verified. Shared library SHA-256 `039ea5516b775f0b5534a4d2463ea2458c8d01e32418ecef1543de18e86efb17`. **Model execution, app integration, phone runtime and production selection remain NOT VERIFIED/NOT APPROVED.**
