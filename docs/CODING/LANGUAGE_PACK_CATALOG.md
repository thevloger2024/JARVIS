# JARVIS Language Pack Catalog

**Status:** CATALOG ONLY — no language pack, compiler, interpreter, SDK, parser or runtime is installed or approved.  
**Catalog scope:** extensible starting inventory, not a claim of universal or production support.  
**Owner requirements:** JREQ-052–JREQ-054 and JREQ-063–JREQ-064.

## Pack support levels

- **L0 CATALOGED:** known name/family only.
- **L1 READ / EXPLAIN:** source identification and explanation are verified for named versions.
- **L2 GENERATE:** code drafting is available; execution is not verified.
- **L3 TOOL-VERIFIED:** formatter/linter/compiler/tests have been executed in the approved sandbox.
- **L4 PROJECT-VERIFIED:** multi-file project and integration tests passed for a named environment.
- **L5 REPEATEDLY VERIFIED:** multiple real tasks, regression evidence and owner acceptance.

Every entry below starts at **L0 CATALOGED / NOT INSTALLED / NOT VERIFIED**. A language family or syntax similarity never grants another language's capability.

## A. First evaluation wave — Android/product and common development

| Pack ID | Language / format | Family | Priority | Initial focus |
|---|---|---|---|---|
| LANG-KOTLIN | Kotlin | Programming | P0 | Android/JVM, coroutines, Gradle Kotlin DSL |
| LANG-JAVA | Java | Programming | P0 | JVM, Android interop, Maven/Gradle |
| LANG-PYTHON | Python | Programming | P0 | Scripts, automation, tests, data tools |
| LANG-JS | JavaScript | Programming | P0 | Browser, Node.js, modules and runtime |
| LANG-TS | TypeScript | Programming | P0 | Types, compiler, TSX and project config |
| LANG-HTML | HTML | Markup | P0 | Document structure and accessibility |
| LANG-CSS | CSS | Styling | P0 | Layout, responsive UI, accessibility |
| LANG-SQL | SQL | Query | P0 | Core SQL plus database-specific dialects |
| LANG-BASH | Bash | Shell | P0 | Unix automation and safe scripts |
| LANG-PWSH | PowerShell | Shell | P0 | Windows automation and scripts |
| LANG-JSON | JSON | Data format | P0 | Strict parsing, schema and serialization |
| LANG-YAML | YAML | Data/config format | P0 | Config, CI schemas and indentation safety |
| LANG-TOML | TOML | Data/config format | P0 | Tool and package configuration |
| LANG-XML | XML | Markup/data format | P0 | Android manifests, schemas, Maven POM |
| LANG-MD | Markdown | Documentation | P0 | Docs, links, tables and code fences |
| LANG-SHELL | POSIX shell | Shell | P0 | Portable shell syntax and safety |

## B. Systems, native and application languages

| Pack ID | Language | Family | Priority | Initial focus |
|---|---|---|---|---|
| LANG-C | C | Systems programming | P1 | Standards, compiler flags, memory safety |
| LANG-CPP | C++ | Systems programming | P1 | Standards, templates, build systems |
| LANG-CSHARP | C# | Programming | P1 | .NET, async, project/test tooling |
| LANG-GO | Go | Programming | P1 | Modules, concurrency, tests |
| LANG-RUST | Rust | Systems programming | P1 | Cargo, ownership, tests and clippy |
| LANG-SWIFT | Swift | Application programming | P1 | Swift packages and Apple platforms |
| LANG-DART | Dart | Application programming | P1 | Dart SDK and Flutter projects |
| LANG-OBJC | Objective-C | Application programming | P2 | Apple runtime and interoperability |
| LANG-ZIG | Zig | Systems programming | P2 | Compiler and build tooling |
| LANG-ASM | Assembly | Low-level programming | P2 | Architecture-specific packs (x86-64, ARM64, etc.) |

## C. Backend, scripting and automation languages

| Pack ID | Language | Family | Priority | Initial focus |
|---|---|---|---|---|
| LANG-PHP | PHP | Backend programming | P1 | Composer, tests and web frameworks |
| LANG-RUBY | Ruby | Programming | P1 | Gems, Bundler, tests and Rails |
| LANG-LUA | Lua | Scripting | P1 | Embedded scripting and modules |
| LANG-PERL | Perl | Scripting | P2 | Legacy scripts and CPAN |
| LANG-GROOVY | Groovy | JVM scripting | P2 | Gradle/Groovy and JVM |
| LANG-CRYSTAL | Crystal | Programming | P2 | Shards and compiler |
| LANG-ELIXIR | Elixir | Functional/concurrent | P2 | Mix, OTP and tests |
| LANG-ERLANG | Erlang | Functional/concurrent | P2 | OTP, rebar and tests |

## D. Data, scientific and numerical languages

| Pack ID | Language | Family | Priority | Initial focus |
|---|---|---|---|---|
| LANG-R | R | Statistical programming | P2 | Packages, scripts and reproducible analysis |
| LANG-JULIA | Julia | Scientific programming | P2 | Packages, performance and tests |
| LANG-MATLAB | MATLAB | Numerical programming | P2 | MATLAB syntax and tool availability |
| LANG-OCTAVE | GNU Octave | Numerical programming | P2 | Open-source MATLAB-like workflows |
| LANG-FORTRAN | Fortran | Scientific/legacy | P2 | Standards, compiler and build system |
| LANG-COBOL | COBOL | Business/legacy | P2 | Dialect-aware legacy maintenance |

## E. Functional, academic and multi-paradigm languages

| Pack ID | Language | Family | Priority | Initial focus |
|---|---|---|---|---|
| LANG-SCALA | Scala | JVM / functional | P2 | Scala versions, sbt and JVM |
| LANG-HASKELL | Haskell | Functional | P2 | GHC, Cabal/Stack and type system |
| LANG-OCAML | OCaml | Functional | P2 | Dune, opam and modules |
| LANG-FSHARP | F# | Functional / .NET | P2 | .NET tooling and projects |
| LANG-CLOJURE | Clojure | Lisp/JVM | P2 | deps.edn, Leiningen and REPL |
| LANG-LISP | Common Lisp | Lisp | P2 | Implementations and systems |
| LANG-SCHEME | Scheme | Lisp | P2 | Dialect-specific standards/runtimes |
| LANG-PROLOG | Prolog | Logic programming | P2 | Dialects, predicates and tests |
| LANG-ADA | Ada | Systems/critical | P2 | Compiler/runtime and profile |
| LANG-D | D | Systems programming | P2 | Compiler and package tooling |

## F. Smart contracts and domain-specific languages

| Pack ID | Language | Family | Priority | Initial focus |
|---|---|---|---|---|
| LANG-SOLIDITY | Solidity | Smart-contract programming | P2 | Compiler versions, tests and local analysis |
| LANG-VYPER | Vyper | Smart-contract programming | P2 | Compiler, tests and security checks |
| LANG-APEX | Apex | Platform programming | P2 | Dialect, platform API and tooling |
| LANG-GQL | GraphQL | Query/schema | P1 | Schema, operations and validation |
| LANG-PROTO | Protocol Buffers | Schema/IDL | P1 | .proto schemas and code generation |
| LANG-REGEX | Regular expressions | Pattern DSL | P1 | Engine-specific syntax and test corpus |

## G. Build, infrastructure and structured formats

| Pack ID | Language / format | Family | Priority | Initial focus |
|---|---|---|---|---|
| LANG-DOCKER | Dockerfile / Compose | Infrastructure DSL | P1 | Build context, compose schema and security |
| LANG-MAKE | Makefile | Build DSL | P1 | Targets, dependencies and shell behavior |
| LANG-CMAKE | CMake | Build DSL | P1 | Project configuration and generators |
| LANG-GRADLE-KTS | Gradle Kotlin DSL | Build DSL | P0 | Version-aware Gradle build files |
| LANG-GRADLE-GROOVY | Gradle Groovy DSL | Build DSL | P1 | Version-aware Gradle build files |
| LANG-MAVEN | Maven POM | Build/config XML | P0 | Dependency and plugin management |
| LANG-HCL | HCL / Terraform | Infrastructure DSL | P2 | Providers, state safety and plan review |
| LANG-NIX | Nix | Build/config DSL | P2 | Expressions, derivations and flakes |
| LANG-ACTIONS | GitHub Actions YAML | CI configuration | P0 | Workflow schema and permission minimization |

## H. Extension policy

The catalog is intentionally extensible. When an unlisted language appears:
1. Identify whether it is a programming language, markup, query, schema, configuration, build DSL or domain-specific language.
2. Add a stable pack ID and language/version/dialect record.
3. Research authoritative docs and the actual parser/compiler/toolchain.
4. Review licenses for code, grammars, rules, datasets and examples separately.
5. Define sandbox commands and permissions.
6. Create tests before advancing above L0.

Do not claim “all languages supported.” New languages, dialects and versions must be explicitly added and verified.

## I. Initial priorities

P0 identifies the first languages/formats to evaluate for the Android-first product. It does not mean they are currently supported. Prioritize Kotlin/Java for Android, Python for automation, JavaScript/TypeScript for web, HTML/CSS for UI, SQL for data, shell/PowerShell for approved automation, and common structured formats. P1/P2 are added by demand, toolchain feasibility and owner-approved priorities.

See [LANGUAGE_PACK_SPEC_TEMPLATE.md](LANGUAGE_PACK_SPEC_TEMPLATE.md), [Coding Agent Plan](CODING_AGENT_AND_LEARNING_PLAN.md) and research sources SRC-015–SRC-020.

## J. Android runtime and executable capability mapping — JREQ-067

The full Android execution strategy is in [Android Language and Toolchain Bundle Matrix](ANDROID_LANGUAGE_TOOLCHAIN_BUNDLE_MATRIX.md). The catalog remains L0 until per-version tests pass.

- Python: Chaquopy 17.2.0 / Python 3.13 candidate; Gradle packages the interpreter into the APK. See [Python Android Runtime Integration](PYTHON_ANDROID_RUNTIME_INTEGRATION.md).
- JavaScript: QuickJS candidate; Android NDK/ABI and sandbox bridge are not tested.
- TypeScript: requires both a pinned transpiler and a supported JS runtime.
- SQL: use a separate disposable SQLite database; never expose JARVIS's own Room/SQLite tables to user code.
- C/C++: NDK/CMake build app-owned JNI libraries at build time; this is not an on-device arbitrary native compiler.
- Kotlin/Java: Android app/build-host tools first; arbitrary on-device compilers are not selected.
- Shell languages: source-only and static review by default; no unrestricted shell.
- All remaining languages: code reading/generation, parser and tool support are separate capability claims. Runtime support remains unavailable until proven.

Toolchain source, license, version, ABI, API, build recipe, package set, resource limit, sandbox proof and tests are mandatory per pack.
