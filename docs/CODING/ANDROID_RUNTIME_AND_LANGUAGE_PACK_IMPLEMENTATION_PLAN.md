# Android Coding Studio, Runtime and Language-Pack Implementation Plan

**State:** PLANNED / RESEARCHED CANDIDATES ONLY. No Android app source, runtime, compiler, LSP, sandbox, or language pack is installed or verified by this document.
**Requirements:** JREQ-051–JREQ-064 and JREQ-067.
**First device:** POCO M6 5G India; exact RAM/storage/ABI/OS audit is still required.
**Product rule:** local-first, offline by default, no hosted AI inference and no silent cloud fallback.

## 1. Outcome

JARVIS should become a native Android coding workspace in which the user can create and manage multi-language projects, ask the local coding agent to explain/generate/refactor code, inspect diffs, and run only those language tools which are actually packaged and verified on the device.

A language name in the catalog is not executable support. Every pack must declare exactly what it can do: read, explain, generate, parse, complete, format, lint, type-check, compile, interpret, test, debug, package or deploy. Unsupported actions must be disabled with a clear reason; never display fake Run success.

## 2. Architecture and execution path

~~~text
Compose Coding Studio
  ├─ Project / Workspace Manager
  ├─ Native Code Editor + Tabs + File Explorer
  ├─ Language & Project Detector
  ├─ Language Pack Manager
  │    ├─ Parser / Grammar adapters
  │    ├─ LSP / Completion adapters
  │    ├─ Formatter / Linter / Type-check adapters
  │    ├─ Compiler / Interpreter / Runtime adapters
  │    ├─ Test / Debug / Profiler adapters
  │    └─ Documentation / Curriculum packs
  ├─ Local Coding Agent (model is a separate approval)
  ├─ Diff / Approval / Undo
  ├─ Tool Policy Broker
  ├─ Sandboxed Execution Broker
  │    └─ Isolated worker process (candidate; must be proven)
  ├─ Output / Diagnostics / Test Reports
  └─ Local Experience Ledger (verified evidence only)
~~~

The language model never receives direct shell, file-system, network or credential authority. It proposes typed actions. A policy broker validates the action, workspace, pack, command, arguments, resource budget and user approval before a tool adapter can run.

## 3. Language pack contract

Each pack has a stable ID and versioned manifest containing:
- Canonical language, aliases, extensions, dialects, exact language versions and project markers.
- Execution model: INTERPRETER, COMPILER, TRANSPILER, QUERY_ENGINE, FORMAT_ONLY, STATIC_ANALYSIS, BUILD_HOST_ONLY or SOURCE_ONLY.
- Independent capabilities: detect, parse, highlight, explain, complete, format, lint, type-check, build, run, test, debug, profile and package.
- Tool name/version/commit, publisher, source URL, license, redistribution terms, checksum and SBOM entry for every component.
- Supported Android API levels, ABIs, CPU architecture, runtime libraries and known package gaps.
- Package/build recipe, exact source paths, allowed offline assets and dependency lockfile.
- Workspace access, network policy, Android permissions (normally none), timeout, output cap, memory/storage budget and cancellation behavior.
- Version-scoped syntax/build/test corpus and truthful L0–L5 evidence.

A pack may use several tools. A parser is not a compiler; an LSP server is not a runtime; a formatter is not a type checker; and an AI model is not a toolchain.

## 4. Python — first runtime integration candidate

Chaquopy is the first Android Python integration candidate because it is distributed as an Android Gradle plugin and packages Python components in the application. Current official docs describe plugin 17.2.0, Python 3.10–3.15, minSdk 24, and ABI-specific packaging. Python 3.12+ is 64-bit only. Each ABI adds several MB before third-party packages. Sources: SRC-045 and SRC-046.

Proposed spike (not yet approved or installed):
- Plugin candidate: com.chaquo.python 17.2.0.
- Python candidate: 3.13, subject to package availability and POCO testing.
- App minSdk candidate: 24, consistent with the wider JARVIS Android baseline.
- First ABI candidate: arm64-v8a; confirm the handset's actual supported ABI through a read-only device audit. Add x86_64 only for emulator validation.
- Keep third-party Python requirements empty initially; use the standard library smoke test first.
- Keep Python source under the documented pack source path and add dependencies only from a reviewed, pinned allowlist.
- Build-machine Python is a build prerequisite; the interpreter is packaged into the APK by the Gradle build. It is not a Python installation copied into Git.
- The plugin may be applied to only one app/library module. Confirm the generated JARVIS module and AGP compatibility before editing Gradle.

The repository contains a candidate manifest, build template, sample and smoke-test source under toolchains/python/. These are implementation inputs, not proof of a working runtime.

## 5. Other runtime and tool candidates

- **JavaScript:** QuickJS is a small embeddable JavaScript engine with an MIT license (SRC-048). It is a candidate only; Android NDK build, ABI compatibility, safe host-function bridge, package size and ECMAScript test262 subset must be validated.
- **TypeScript:** requires a pinned TypeScript transpiler plus a JavaScript runtime. Do not claim TypeScript execution until both pass a language-version test suite.
- **SQL:** Android's SQLite engine is available for app storage; a user-facing SQL lab must use a separate disposable database, not JARVIS production tables. Room is the recommended abstraction for app-owned structured data (SRC-052).
- **C/C++:** Android NDK/CMake compile app-owned native libraries at build time and package them with the app (SRC-047). This does not install a general user-facing C/C++ compiler on the phone. Do not let user projects emit or load arbitrary native libraries in the app process.
- **Kotlin/Java:** native app source and build-host Gradle toolchains are P0. An on-device Kotlin/Java compiler/runtime for arbitrary user projects is not approved; treat as source/edit/explain/build-host-only until a separate safe compiler/runtime study passes.
- **HTML/CSS:** static, local-only preview with scripts and external network disabled by default. JavaScript preview is a separate QuickJS/WebView security decision.
- **JSON/YAML/TOML/XML/Markdown/GraphQL/Protobuf/regex/build files:** parser/schema/linter/formatter support is separate from executable runtime support.
- **Bash, POSIX shell, PowerShell and terminal commands:** no unrestricted shell. Only typed, fixed, allowlisted operations may execute after explicit approval.
- **Rust, Go, C#, Dart, Swift, Ruby, Lua, PHP, R, Julia, Fortran, COBOL, Scala, Haskell, OCaml, Solidity, Vyper and other packs:** catalog/source generation and analysis only until each pack has an independently reviewed Android-compatible execution strategy.

## 6. Safe execution boundary

Android's android:isolatedProcess="true" service runs under a special isolated process with no permissions of its own (SRC-049). This is a useful design candidate, not a security guarantee for a code runner. Before implementation, prove that the chosen interpreter can run there without gaining access to JARVIS private data or system capabilities.

Required design:
1. One execution job receives a validated pack ID, immutable source snapshot, structured arguments and a short-lived job ID.
2. Worker receives only the exact input via bounded IPC/file descriptor; never the whole app data directory, Vault, credentials or unrelated files.
3. Deny network, arbitrary Android API bridges, unrestricted process creation, arbitrary shell, root, device admin and background persistence.
4. Work only in a disposable job directory; discard it after completion unless the user explicitly saves output.
5. Require an explicit Run action; show source/version and execution scope. Stop/cancel must terminate the worker.
6. Enforce measured wall-clock, output-size, temporary-storage and memory budgets; truncate output and report limits honestly.
7. Validate pack integrity and checksums before loading; no untrusted remote executable/native code downloads.
8. Test path traversal, symlinks, environment leakage, Binder abuse, native library loading, process death, cancellation, loops, memory pressure and network isolation.
9. Do not expose Android permissions or app APIs to user code. A language bridge must be a separately reviewed capability with narrow typed methods.
10. Keep execution records local and privacy-redacted.

If isolation cannot be proven for a runtime, that runtime stays disabled. An interpreter embedded in the main app process is not accepted as a safe arbitrary-code sandbox.

## 7. Package, update and license policy

- Toolchains are resolved at app build time from pinned repositories, reviewed versions and locked dependencies; the app never performs arbitrary pip install, npm install, cargo install or binary downloads at run time.
- No JAR/Dex/.so or executable runtime update is downloaded from an arbitrary host. Any distribution mechanism must pass current Google Play policy review (SRC-050).
- Third-party code, language grammars, static-analysis rules, tutorials, examples, datasets and models each need their own license/attribution record.
- No dependency is added because an AI agent merely mentions it. Require exact owner approval, SBOM and rollback.
- Python packages with native extensions must match the selected Chaquopy Python version and ABI. Start with zero external packages.
- Split optional packs into separately installed/feature modules only after Play policy, app size and offline behavior are reviewed. Do not quietly fetch executable packs.

## 8. POCO M6 5G-first resource profile

- Audit exact model/SKU, RAM, storage, Android/API, HyperOS build, patch level, supported ABI and available storage before choosing a package set.
- Design for the lowest confirmed physical-RAM SKU; storage-backed virtual RAM is not physical RAM.
- Keep pack downloads absent from the first offline baseline. Load a runtime lazily and unload it after a task.
- Benchmark cold start, warm start, peak native/managed RAM, APK/AAB size, temporary storage, CPU, thermal rise, battery delta and repeated-run stability.
- Provide a no-runtime mode on unsupported devices: edit/explain/generate remains available; Run is clearly unavailable.
- Maintain API/OEM test lanes from the canonical Android compatibility matrix (JREQ-066); a passing POCO test does not prove all Android devices work.

## 9. Delivery milestones

| Milestone | Scope | Exit evidence |
|---|---|---|
| C0 | Tool-neutral architecture, pack schema and catalog | Reviewable docs, source/decision/requirement links |
| C1 | Compose Code Studio UI and workspace | Android build, navigation/UI tests; execution disabled |
| C2 | Language detection, parser/highlight adapters | Versioned test fixtures and correct fallback |
| C3 | Python Chaquopy isolated-runtime spike | Exact build, Python stdlib smoke test, sandbox/security suite, POCO metrics |
| C4 | SQL lab and JavaScript runtime spike | Disposable DB tests; QuickJS tests; sandbox checks |
| C5 | Format/lint/type-check/test adapter framework | Per-pack reproducible results |
| C6 | Additional languages in demand order | Each pack's L3 evidence; no inherited support claims |
| C7 | Local coding model integration | Exact model license, offline test, resource measurements and tool-policy tests |
| C8 | Multi-project coding and JARVIS-only Git workflow | Diff review, regression, own-repo isolation and rollback tests |

## 10. Google AI Studio eligibility and tool-neutral implementation

Google's official help states that Google AI Studio is available to users aged 18 or older (SRC-053). The existing AI Studio copy/paste prompt is therefore placed on hold for anyone who does not meet the service's age requirements. Do not bypass age restrictions or use another person's account.

The coding architecture, language packs, acceptance matrix and native Android implementation contract are tool-neutral. They can be implemented in a standard Android development environment by an eligible developer. This plan intentionally does not provide a new AI Studio prompt or instructions for accessing that age-restricted service.

## 11. Current truth

- Language catalog remains broad, but entries are not automatically executable.
- Python/Chaquopy is RESEARCHED CANDIDATE / NOT INSTALLED / NOT TESTED.
- QuickJS and SQLite user-lab are CANDIDATES / NOT INTEGRATED.
- No compiler, interpreter, LSP server, formatter, linter, debugger, package manager, sandbox or local code model is claimed implemented.
- No Android app source, Gradle module, APK/AAB, POCO audit, runtime benchmark or app test was created by this planning change.

## 12. Sources

See SRC-045–SRC-053 in docs/RESEARCH/SOURCE_CATALOG.md, TR-018–TR-025 in docs/REGISTRIES/TOOL_RESEARCH_REGISTER.md, and the exact per-pack rows in ANDROID_LANGUAGE_TOOLCHAIN_BUNDLE_MATRIX.md.


## 13. Machine-readable pack index

The structured 65-entry catalog used by the future Language Pack Manager is stored at toolchains/catalog/language-packs.json. It mirrors the human-readable toolchain matrix and sets runtimeInstalled=false, verified=false and ownerApproval=PENDING for every entry. The application may use this JSON to display pack metadata, but must never treat catalog presence as installation permission or execution capability.


## Termux-inspired Developer Environment / Git integration — JREQ-081 (PLANNED)

The terminal-like console is a typed command facade for scoped workspace and Git operations, not an arbitrary shell or a new language runtime. Keep the Git worktree and object database in app-private storage; use SAF only for user-mediated import/export. Route exact commands through a parser, CommandRegistry, ToolPolicyBroker and bounded worker. JGit is the first evaluation candidate; native Git is secondary. Remote auth must use a narrowly scoped GitHub App credential flow; no PAT in command history or environment. Git transport is the only proposed network exception and requires explicit INTERNET/endpoint policy review. Full workflows and tests are in [TERMUX_STYLE_DEVELOPER_ENVIRONMENT_AND_GIT_PLAN.md](TERMUX_STYLE_DEVELOPER_ENVIRONMENT_AND_GIT_PLAN.md).
