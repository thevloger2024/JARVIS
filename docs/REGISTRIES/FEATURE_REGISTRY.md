# Feature Registry

All capabilities are PLANNED until code and tests prove otherwise.

| Group | Required scope | Evidence to mark VERIFIED |
|---|---|---|
| Main assistant | Local orchestration, intent, context, response | Offline end-to-end tests |
| Agents | 22 specialists; Mobius first | Contract and task tests |
| AI/model engine | Local adapters, lazy loading/unloading | Checksums, offline and resource tests |
| Voice | Hindi/English/Hinglish ASR/TTS, wake word, VAD | Actual phone language tests |
| Background/lock | Supported minimized/locked operations | OEM/lifecycle tests |
| Notifications | Read/action and proactive alerts | Permission/action/delivery tests |
| Permissions | Permission Center | Grant/deny/revoke/recheck tests |
| Power | Five modes and event wake | Battery/RAM/CPU/Doze tests |
| Memory | Local, user-controlled, export/delete | Persistence/privacy tests |
| Tasks | Queue, pause, resume, checkpoint, retry/cancel | Process-death restore tests |
| Diagnostics | Component/model/service health | Fault-injection tests |
| Reboot | Safe JARVIS recovery | Recovery matrix |
| Self-repair | Isolated patch and rollback | Sandbox and regression tests |
| Git manager | Own repo fetch/pull/push/PR | Git integrity/security tests |
| UI | Full trees, Liquid Glass, no futuristic style | Owner screen review/accessibility/button tests |
| Coding / Development (A-07) | Extensible language packs, isolated code workspace, compiler/runtime adapters, lint/build/test/debug loops and validated project-local learning memory | Pack contract tests, sandbox/security checks, reproducible language-specific builds/tests and owner-reviewed learning records |

| Coding Agent | A-07 generation, explanation, refactoring, debugging, project understanding and review | Reproducible code tasks, diff review, compile/lint/tests and security checks |
| Language Packs | Extensible language/version/dialect catalog with parsers, LSP, toolchains and test adapters | Exact pack provenance, tool versions, sandbox and language-specific verification |
| Coding Tutor | Hindi/English/Hinglish lessons, examples, exercises, hints and project walkthroughs | Lesson correctness, exercise tests and owner feedback |
| Coding Experience | Local per-language/version evidence ledger and approved retrieval learning | Repeated verified tasks, source provenance, privacy and no unapproved model training |


| Android app / AI Studio workflow | Native Kotlin/Jetpack Compose app, phased AI Studio generation, local-first data/AI, permission-aware services and reviewed GitHub branch delivery | Clean build, source/diff review, no-cloud network test, P1–P10 acceptance matrix and actual-device evidence |


## Android Coding Studio / execution adapters — JREQ-067

| Feature | Planned capability | Verification required |
|---|---|---|
| Native Code Studio | Project home, scoped file browser, multi-tab editor, diff/undo and Run Center | Compose UI/navigation/accessibility tests |
| Language Pack Manager | Versioned manifests, source/license, API/ABI, toolchain and capability states | Manifest schema, signature/hash and SBOM tests |
| Parser / LSP | Syntax, diagnostics, completion, symbols and navigation where a server exists | Per-language grammar/LSP fixture tests |
| Quality adapters | Formatter, linter, type checker and static analysis | Version-specific output corpus and false-positive review |
| Runtime bundles | Python/Chaquopy candidate, QuickJS JS candidate, disposable SQL lab; other languages mapped as build-host/source-only | Per-runtime package, ABI, sandbox and POCO test |
| Execution Broker | Typed allowlisted actions, isolated worker, timeout, cancel, output cap and network denial | Adversarial isolation, quota, cancellation and no-network tests |
| Tutor / learning | Hindi/English/Hinglish lessons and evidence-backed language/version profile | Lesson corpus, verified-task provenance and owner review |
| Package / license center | Tool versions, SBOM, licenses, checksums, CVE and rollback | SBOM, license and update integrity checks |

A catalog entry or pack manifest does not mean a runtime is installed. Python and other tool adapters stay NOT_INSTALLED until built, tested and approved.
