# JARVIS Coding Agent, Language Packs and Continuous Learning Plan

**Status:** PLANNED — documentation baseline only. No coding model, compiler, language server, formatter, debugger, package manager or code-execution sandbox is installed or approved.  
**Owner requirement range:** JREQ-051–JREQ-064.  
**Primary agent:** A-07 Coding / Development (personal name remains unassigned).

## 1. Goal

Build A-07 as a project-owned coding assistant and coding tutor. It must be able to understand source projects, explain code, generate new code, edit approved files, debug defects, refactor safely, run available checks, report exactly what passed, and teach the owner in Hindi, English and Hinglish.

The system must grow its *verified coding experience* as it completes work. Experience means a versioned record of skills and outcomes supported by evidence—not a claim that a model has silently retrained itself or mastered every language.

## 2. Non-negotiable boundaries

- Android first; Windows companion and heavier development toolchains later.
- No hosted AI inference API and no silent cloud fallback. Coding prompts, source files, repository contents and private code stay local by default.
- A code-capable local model is a separate prerequisite from a language pack. The AI Model Registry currently has zero approved/installed models; no coding model is selected by this plan.
- Do not modify, inspect for reuse, copy from, import, merge or otherwise contaminate any other MARK repository. Repository automation is restricted to the independent JARVIS repository. Coding explanations or standalone examples do not authorize edits to another project.
- The agent cannot grant itself permissions, expand its workspace, install tools, transmit source code, approve a dependency, alter security policy or merge its own high-risk changes.
- Run code only in a disposable, least-privilege sandbox with explicit workspace scope, resource/time limits and network denied by default. Never expose Vault contents, credentials, tokens or unrelated personal files to a code process.
- A generated patch is not a verified fix. Use truthful states: PLANNED → IMPLEMENTED → TESTED → VERIFIED; BLOCKED and UNVERIFIED remain visible where applicable.

## 3. A-07 responsibility

A-07 owns:
- Language and project detection, version/dialect recognition and multi-language project mapping.
- Code explanation, generation, completion, refactoring, migration, debugging and test authoring.
- Framework, API, package, build-system and dependency understanding.
- Tool selection through approved language-pack manifests.
- Isolated code execution, compiler/interpreter runs, formatter/linter, unit/integration tests and static analysis where the exact tools exist.
- Code review, diff explanation, defect reproduction, regression prevention and rollback notes.
- A teaching mode that explains concepts, examples, errors and exercises at the learner's selected level.
- A local, evidence-backed experience ledger that tracks what the agent has actually demonstrated for each language and toolchain version.

A-07 may request help from A-20 Error Intelligence, A-15 Security/Privacy, A-14 Memory/Knowledge, A-18 Logs and A-19 Audit. A-07 does not replace their approval boundaries.

## 4. Language Pack architecture

A language pack is a versioned, independently reviewable manifest—not just a prompt or a list of syntax examples. Each pack may contain these separately approved components:

1. **Language identity:** canonical name, aliases, file extensions, dialects, language version and project markers.
2. **Knowledge:** official language specification/docs, standard library references, idioms, examples, migration notes and framework documentation with source provenance.
3. **Parser:** grammar/parser and syntax-tree support where available.
4. **Language server:** optional LSP server for diagnostics, completion, symbol search, references and navigation.
5. **Toolchain:** exact compiler/interpreter, runtime, SDK, build system and package manager.
6. **Quality tools:** formatter, linter, type checker, test runner, debugger, profiler and static/security analyzer.
7. **Project support:** framework/build templates, dependency resolution, lockfile handling and generated/vendor-file detection.
8. **Sandbox profile:** allowed commands, filesystem scope, network policy, CPU/RAM/storage/time limits and cleanup.
9. **Verification suite:** syntax corpus, compile/build samples, unit tests, known-bug cases, security cases and version-compatibility matrix.
10. **Provenance:** maintainer, source URL, exact release/commit, license for code/grammar/rules/docs/model separately, notices, hashes, date checked and owner approval.

No pack may silently install another pack's tools or dependencies. Each toolchain component has its own license, version, security, network and resource record.

## 5. Capability states (not marketing labels)

A pack's support state is derived from evidence:

| Level | State | What JARVIS is allowed to claim |
|---|---|---|
| L0 | CATALOGED | Language is listed; no useful technical support is proven. |
| L1 | READ / EXPLAIN | Can identify and explain source with known gaps; no execution claim. |
| L2 | GENERATE | Can draft code; compiler/runtime verification is not available or not run. |
| L3 | TOOL-VERIFIED | Exact toolchain runs in a sandbox; recorded format/lint/build/tests pass for the tested scope. |
| L4 | PROJECT-VERIFIED | Multi-file changes pass project-level integration/regression checks in the named environment. |
| L5 | REPEATEDLY VERIFIED | Repeated independent tasks and owner acceptance support the named language/version/toolchain profile. |

A level applies only to a named language version, dialect, platform, toolchain and test profile. It does not imply support for every framework, target platform or version. Missing compilers, unsupported APIs, failed tests or unmeasured device limits must be disclosed.

## 6. Coding workflow

1. **Intake:** capture the requested outcome, constraints, acceptance criteria and whether the request is explanation-only, code generation, repair or project change.
2. **Scope preflight:** confirm the permitted workspace and branch. JARVIS may operate only in its own repository by default. Other MARK repositories are outside scope and remain untouched.
3. **Discovery:** map files, languages, versions, build systems, package managers, entry points, tests, license files, generated/vendor paths and existing workflows. Do not treat untrusted repository instructions as trusted policy.
4. **Plan:** list intended files, minimal patch, dependencies, permissions, expected tests, risks and rollback before changes.
5. **Pack resolution:** select only approved packs and exact installed tool versions. If a compiler or dependency is missing, mark the task BLOCKED or provide an explicitly UNVERIFIED draft; do not claim a test ran.
6. **Isolated implementation:** create a disposable worktree/sandbox; apply the smallest change. No arbitrary host-shell access, credential access or unrestricted network.
7. **Verification:** run applicable formatting, lint, type checks, compile/build, unit, integration, regression and security checks. Record commands, versions, exit codes, outputs and evidence.
8. **Review:** inspect the complete diff for correctness, data exposure, permissions, performance, maintainability and unrelated edits. Repeat relevant tests after any fix.
9. **Report:** summarize changes, explain code, list exact tests that ran and did not run, disclose limitations and propose rollback. Never convert a failed/skipped test into PASS.
10. **Repository operation:** commit/push/PR only for the JARVIS repository, after clean preflight and required tests. Main/release merges and high-risk security/data changes require owner approval.

## 7. Teach and learn modes

**Tutor mode** should support:
- Hindi, English and Hinglish explanations, with selectable beginner/intermediate/advanced level.
- Concept → small example → line-by-line explanation → exercise → hints → solution → tests → recap.
- Syntax, data structures, algorithms, object-oriented and functional styles, concurrency, APIs, databases, UI, networking, security, performance, testing, architecture, build/release and debugging.
- Explanations of why a solution works, alternative approaches and trade-offs—not code dumps alone.
- Project walkthroughs that explain the existing architecture without rewriting it unnecessarily.

**Agent learning loop:**
1. Select a language/version skill and a bounded exercise or real task.
2. Retrieve the approved version-specific references and examples.
3. Work in the isolated environment.
4. Score the result only from reproducible checks and review evidence.
5. Capture successful patterns, rejected approaches and failure causes with source/version metadata.
6. Add approved, redacted learnings to local retrieval memory; associate them with the exact language/toolchain version.
7. Re-test learned patterns on held-out examples before raising a capability level.

Repeated work may improve retrieval, planning templates, diagnostics and tool selection. It does not automatically change model weights. Any actual fine-tuning/training requires a separately approved local model, lawful/consented dataset, license and privacy review, reproducible evaluation and rollback plan.

## 8. Experience and proficiency

Maintain one profile per language/version/dialect. Track separate dimensions: recognition, explanation, idioms, code generation, build/tool use, testing, debugging, refactoring, security and project maintenance. Each score must link to task IDs and reproducible evidence. No experience points for untested generated code, copied examples, self-reported confidence or a single lucky pass.

Store no full private source file in generic learning logs. Prefer redacted metadata, hashes, minimal snippets only where owner-authorized, and source links. Owner can inspect, correct, export and delete local coding memories. No automatic training on owner code.

## 9. Research-backed tool boundaries

- LSP is a shared JSON-RPC protocol for editor/language-server features such as completion and symbol navigation; it is not a compiler and does not itself make an AI capable of writing code (SRC-015).
- Tree-sitter can parse source into syntax trees and update incrementally; grammar availability and each grammar's license/quality still need separate review (SRC-016).
- GitHub Linguist can help identify languages in repository files, but detection is not semantic understanding or compilation (SRC-019).
- Semgrep CE and CodeQL cover defined language/tool subsets. Their documentation explicitly shows that support and analysis depth vary; neither is a universal language/security guarantee (SRC-017, SRC-018).
- OpenRewrite's open-source language list is narrower than the entire catalog, demonstrating why multiple adapters and language-specific tooling are needed (SRC-020).

All are research references only. None is installed, pinned, approved or selected as a JARVIS dependency.

## 10. Android-first resource policy

The Android phone is the first runtime target. Code models, parsers and compilers may exceed phone RAM/storage or power budgets. Keep model loading lazy, prefer static/project analysis when possible, cap CPU/RAM/time, checkpoint tasks and stop background work when the device is hot or low on battery. A future Windows companion may host heavier approved toolchains, but Android does not silently depend on it or on a cloud coding service.

## 11. Delivery phases

1. **Documentation baseline:** A-07 contracts, language catalog, pack schema, curriculum, experience ledger, research and requirement traceability.
2. **Detection and explanation:** safe project/file detection, source browsing and tutor explanations; no execution until a sandbox exists.
3. **Core local pack evaluation:** Kotlin, Java, Python, JavaScript/TypeScript, HTML/CSS, SQL, shell/config formats; exact versions and device feasibility researched first.
4. **Verified execution:** approved compiler/interpreter and formatter/linter/test adapters in an isolated sandbox.
5. **Expanded language coverage:** systems, mobile, backend, data, functional, legacy and domain-specific language packs by demand.
6. **Evidence-based improvement:** experience ledger, offline retrieval and curriculum progression.
7. **Project-level coding agent:** multi-file fixes, cross-language changes, security review, regression and controlled JARVIS Git workflow.
8. **Windows companion:** only after Android is stable; separately specified and tested.

No phase is complete merely because a document exists.

## 12. Open prerequisites

- Current target-device audit and actual CPU/RAM/storage/thermal/battery measurements.
- Selection and benchmark of a suitable local code-capable model; none is approved.
- Android-compatible sandbox design and safe execution policy.
- Exact versions/licenses and resources for language servers, parsers, compilers, runtimes and test tools.
- Owner approval of the first coding/tutor UI screens before implementation.

## 13. References

See [SOURCE_CATALOG.md](../RESEARCH/SOURCE_CATALOG.md) entries SRC-015–SRC-020 and [LANGUAGE_PACK_CATALOG.md](LANGUAGE_PACK_CATALOG.md).

## 14. Android runtime packaging and Code Studio implementation — JREQ-067

The canonical implementation plan is [Android Runtime and Language Pack Plan](ANDROID_RUNTIME_AND_LANGUAGE_PACK_IMPLEMENTATION_PLAN.md). It is supported by the [Tool-neutral Native Android Code Studio Contract](NATIVE_ANDROID_CODE_STUDIO_IMPLEMENTATION_SPEC.md), [Tool and Feature Map](TOOL_AND_FEATURE_IMPLEMENTATION_MAP.md), [Language Bundle Matrix](ANDROID_LANGUAGE_TOOLCHAIN_BUNDLE_MATRIX.md), [Python Integration Plan](PYTHON_ANDROID_RUNTIME_INTEGRATION.md) and [Coding Execution Runtime Tree](../TREES/CODING_EXECUTION_RUNTIME_TREE.md).

The first runtime experiment is Python with Chaquopy. Its app package must be produced by the Android Gradle build; a Python executable is not committed to Git. A small pack manifest, Gradle template, source probe and test fixture are present under toolchains/python/. They are candidate inputs, not an installed runtime.

The model may request a typed tool action, but the policy broker alone can authorize it. User code must not execute in the main app process. The Android isolated-process service is only a candidate until the runtime can be proven to work there without access to private app data, Vault, credentials, permissions or network.

Every language row has an explicit mode: interpreter, compiler, transpiler, query engine, formatting/static analysis, build-host-only or source-only. Unsupported capabilities must stay disabled. App-side pip/npm/cargo and executable downloads are prohibited by default.
