# Android Language and Toolchain Bundle Matrix

**Status:** Research / planning matrix only. Every entry starts L0 unless a future test record explicitly advances it.  
**Priority device:** POCO M6 5G, subject to exact ABI/RAM/OS audit.  
**Rule:** editor support, AI generation, parsing, formatting, compilation and execution are separate capabilities.

| Pack ID | Language / format | Planned Android capability | Runtime / tool strategy | Current state |
|---|---|---|---|---|
| LANG-KOTLIN | Kotlin | Edit, explain, generate; native JARVIS build | Android/Gradle build-host; on-device arbitrary compiler not approved | L0 |
| LANG-JAVA | Java | Edit, explain, generate; build-host project checks | Gradle/JDK host; on-device JVM/compiler not approved | L0 |
| LANG-PYTHON | Python | First interpreted-language spike | Chaquopy 17.2.0 + Python 3.13 candidate; APK-packaged runtime | L0 / researched candidate |
| LANG-JS | JavaScript | Edit, parse, run isolated scripts | QuickJS 2026-06-04 MIT candidate; NDK build/security spike | L0 / candidate |
| LANG-TS | TypeScript | Edit, type-aware source; transpile to JS | Pinned TypeScript compiler + approved JS engine; not integrated | L0 |
| LANG-HTML | HTML | Edit, validate, static preview | HTML parser/schema + local preview; scripts disabled by default | L0 |
| LANG-CSS | CSS | Edit, validate, static preview | CSS parser/formatter + local preview | L0 |
| LANG-SQL | SQL | Query authoring and safe lab | Android SQLite candidate; disposable isolated DB only | L0 |
| LANG-BASH | Bash | Edit/explain/static review | No unrestricted shell execution | L0 |
| LANG-PWSH | PowerShell | Edit/explain/static review | Windows host only in later companion; no phone shell | L0 |
| LANG-SHELL | POSIX shell | Edit/explain/static review | No unrestricted shell execution | L0 |
| LANG-JSON | JSON | Parse, validate, format | Bounded parser/schema validation | L0 |
| LANG-YAML | YAML | Parse, validate, format | Pinned parser; alias/depth limits | L0 |
| LANG-TOML | TOML | Parse, validate, format | Versioned parser | L0 |
| LANG-XML | XML | Parse, validate, format | Hardened parser; external entities disabled | L0 |
| LANG-MD | Markdown | Edit, preview, links | Safe renderer; raw HTML policy reviewed | L0 |
| LANG-GQL | GraphQL | Schema/query validate | Offline parser/schema validator | L0 |
| LANG-PROTO | Protocol Buffers | Schema parse and codegen planning | Protoc host-side first; runtime TBD | L0 |
| LANG-REGEX | Regular expressions | Validate against named engine | Engine-specific parser + bounded test corpus | L0 |
| LANG-GRADLE-KTS | Gradle Kotlin DSL | Edit/explain/build files | Gradle host build only | L0 |
| LANG-GRADLE-GROOVY | Gradle Groovy DSL | Edit/explain/build files | Gradle host build only | L0 |
| LANG-MAVEN | Maven POM | Edit/validate dependency graph | Maven host build only | L0 |
| LANG-DOCKER | Dockerfile / Compose | Edit/static security review | No Docker daemon on the phone | L0 |
| LANG-MAKE | Makefile | Edit/explain | Build-host only; no arbitrary command execution | L0 |
| LANG-CMAKE | CMake | Edit/build app-native libraries | NDK/CMake host build only | L0 |
| LANG-ACTIONS | GitHub Actions YAML | Edit/validate workflows | Static schema + permission review; never run on phone | L0 |
| LANG-HCL | HCL / Terraform | Edit/format/plan review | No cloud credential or apply access | L0 |
| LANG-NIX | Nix | Edit/explain | Host-only toolchain; runtime TBD | L0 |
| LANG-C | C | Edit/explain and native source | Android NDK/CMake compile JARVIS-owned JNI at build time only | L0 |
| LANG-CPP | C++ | Edit/explain and native source | Android NDK/CMake compile app-owned JNI at build time only | L0 |
| LANG-CSHARP | C# | Edit/explain | .NET host build candidate; phone runtime not approved | L0 |
| LANG-GO | Go | Edit/explain | Go toolchain host-side candidate; no phone compiler | L0 |
| LANG-RUST | Rust | Edit/explain | Cargo/Rust host-side candidate; no phone compiler | L0 |
| LANG-DART | Dart | Edit/explain | Dart/Flutter host-side candidate | L0 |
| LANG-SWIFT | Swift | Edit/explain | Apple platform host toolchain; no Android runtime | L0 |
| LANG-OBJC | Objective-C | Edit/explain | Apple toolchain only | L0 |
| LANG-ZIG | Zig | Edit/explain | Host-side candidate | L0 |
| LANG-ASM | Assembly | Architecture-specific edit/explain | Cross-assembler host-side; architecture tagged | L0 |
| LANG-PHP | PHP | Edit/explain | Interpreter candidate; not selected | L0 |
| LANG-RUBY | Ruby | Edit/explain | Interpreter candidate; not selected | L0 |
| LANG-LUA | Lua | Edit/explain | Small embedded interpreter candidate; license/ABI/sandbox study | L0 |
| LANG-PERL | Perl | Edit/explain | Interpreter candidate; not selected | L0 |
| LANG-GROOVY | Groovy | Edit/explain | JVM/Gradle host-side | L0 |
| LANG-CRYSTAL | Crystal | Edit/explain | Host-side compiler candidate | L0 |
| LANG-ELIXIR | Elixir | Edit/explain | BEAM host-side candidate | L0 |
| LANG-ERLANG | Erlang | Edit/explain | BEAM host-side candidate | L0 |
| LANG-R | R | Edit/explain | Large scientific runtime; not selected | L0 |
| LANG-JULIA | Julia | Edit/explain | Large scientific runtime; not selected | L0 |
| LANG-MATLAB | MATLAB | Edit/explain | Vendor license/runtime; no Android runtime | L0 |
| LANG-OCTAVE | GNU Octave | Edit/explain | Host-side candidate; size/performance unknown | L0 |
| LANG-FORTRAN | Fortran | Edit/explain | Host compiler candidate | L0 |
| LANG-COBOL | COBOL | Edit/explain | Dialect-specific host compiler candidate | L0 |
| LANG-SCALA | Scala | Edit/explain | JVM/host compiler candidate | L0 |
| LANG-HASKELL | Haskell | Edit/explain | GHC/host candidate | L0 |
| LANG-OCAML | OCaml | Edit/explain | Host runtime/compiler candidate | L0 |
| LANG-FSHARP | F# | Edit/explain | .NET host toolchain candidate | L0 |
| LANG-CLOJURE | Clojure | Edit/explain | JVM host candidate | L0 |
| LANG-LISP | Common Lisp | Edit/explain | Dialect-specific interpreter candidate | L0 |
| LANG-SCHEME | Scheme | Edit/explain | Dialect-specific interpreter candidate | L0 |
| LANG-PROLOG | Prolog | Edit/explain | Dialect-specific engine candidate | L0 |
| LANG-ADA | Ada | Edit/explain | Host compiler candidate | L0 |
| LANG-D | D | Edit/explain | Host compiler candidate | L0 |
| LANG-SOLIDITY | Solidity | Edit/explain/static review | Local compiler/toolchain not selected; no chain access | L0 |
| LANG-VYPER | Vyper | Edit/explain/static review | Python-based toolchain candidate; no chain access | L0 |
| LANG-APEX | Apex | Edit/explain | Platform/tool access restricted; source-only | L0 |

## Capability gates

- **L0:** named in catalog.
- **L1:** source parsing/reading/explanation tested for exact language/version.
- **L2:** code generation tested; no execution claim.
- **L3:** exact formatter/linter/compiler/interpreter/tests pass inside approved sandbox.
- **L4:** multi-file project checks and integration tests pass.
- **L5:** repeated independent tasks and owner acceptance.

A row may expose multiple capability flags, each with its own evidence. Do not advance the full language pack because only syntax highlighting works.

## Initial on-device execution order

1. Python standard-library smoke test with Chaquopy, but only after isolated-worker and ABI feasibility are proven.
2. SQLite user lab against a disposable database, never the JARVIS production DB.
3. QuickJS JavaScript runtime spike and a separate TypeScript transpilation spike.
4. Static parsers/formatters for structured data and markup.
5. Additional interpreted languages only after size, license, API, ABI, sandbox and performance review.
6. Systems/compiled languages remain build-host-only until a fully reviewed, safe on-device toolchain exists.

## Explicit non-goals

No unrestricted terminal, package-manager network downloads, arbitrary native .so or DEX/JAR loading, root, device-control API access from scripts, cloud compilation, hosted AI inference, or execution in the main JARVIS process.


## Machine-readable bundle catalog

The corresponding structured pack index is toolchains/catalog/language-packs.json. It contains all 65 pack IDs and planned execution strategies from this matrix. Every record is deliberately initialized to L0, not installed, not verified and owner approval pending. A generated app may read the catalog to display availability; it must not treat a row as permission to run or install a dependency.
