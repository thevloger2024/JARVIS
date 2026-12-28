# Changelog

## 2026-12-24 — Initial independent repository and documentation baseline

### Commit 1 — `393f481cd3dc197be36452becce5074ee3a9b2a1`
Added 14 core files: project rules, MARK 37 entry, Master Plan, full System Trees/UI Plan, 50 owner requirements, 22-agent registry, model/tool registries, research register, source catalog, research sessions, findings and backlog.

### Commit 2 — `d96fb63f975159a3b3cbff2445994d151e4903bd`
Added 15 operational files: feature registry, Android permission/device plans, multilingual voice, power, notifications, recovery, self-repair, security, Git, testing strategy and append-only decision/changelog/audit/test logs.

### Commit 3 — this documentation completion
Adds README documentation index, license/attribution policy, secret/model ignore rules, PR template, version history and known limitations; updates the audit and testing records.

### Not implemented
No Android application source, model weights, AI runtime, APK, permissions service, Agent code or phone integration has been implemented in these commits.


## 2026-12-24T17:07:12+05:30 — Documentation and tree coverage expansion
- Added 13 dedicated subsystem trees plus a tree index, requirements, architecture and UI information architecture.
- Added model/data, permission, dependency/SBOM, tool, API/network, asset/license and research registers.
- Added database, accessibility, Android lifecycle, roadmap, release checklist and research backlog.
- Added baseline, session/work, bug, repair, recovery, Git sync and release logs.
- Corrected README navigation and superseded outdated repository-status statements in the combined tree specification.
- Scope: documentation and repository metadata only. No app source, dependencies, models, APK or Android tests.


## 2026-12-24T17:08:41+05:30 — Post-push verification
- Verified 79 file blobs and 17 directory entries on main.
- Verified 13 dedicated subsystem trees plus the tree index; no missing required paths.
- README and docs/INDEX relative links: 0 unresolved.
- Confirmed the repository remains planning/documentation-only; no app build or device test claimed.


## 2026-12-24T19:18:12.824+05:30 — Complete system tree coverage and requirement crosswalk
- Added 11 dedicated trees: task orchestration; device/phone capabilities; security/privacy/trust; voice/language/audio; memory/knowledge; network/MCP/tools; database/storage lifecycle; observability/error/audit; build/CI/release; compatibility/accessibility; project governance/repository isolation.
- Added SYSTEM_COVERAGE_MATRIX.md mapping all 50 recorded JREQ requirements to canonical trees/evidence.
- Updated the tree index, proposed source/file tree and documentation index; corrected the stale repository-status header and development sequence in the combined specification.
- Main documentation commit: 51f2538f75e6024dfea4fbebe13fe5a27475c0b2.
- Verification: recursive tree 91 file blobs / 17 directory entries (not truncated); 24 subsystem trees; 50 requirement rows; all new paths present; relative Markdown links resolve to existing files or directories.
- Scope: documentation/governance only. No Android source/build/APK/models/dependencies added; app tests were not run.


## 2026-12-24T19:19:11.888+05:30 — Master checklist/status correction
- Updated the combined specification's stale repository/tree bootstrap status and checkboxes to reflect verified main-branch facts.
- Explicitly kept automated documentation validation, owner UI review, Android source/build and app tests incomplete.


## 2026-12-24T19:41:20+05:30 — Full repository content and consistency audit (audit branch)
- Reviewed all 91 tracked file blobs in the main snapshot `3eef105a10a06646dc0298198cbd0804e5464733`; recursive tree: 91 files, 17 directories, not truncated.
- Verified the 24-row dedicated tree index and all 50 requirement IDs in the system coverage matrix.
- Rechecked local relative links in 11 primary index/specification/log/roadmap documents: 0 unresolved local targets.
- Corrected the master specification's duplicate proposed file tree, obsolete 13-tree documentation inventory and stale bootstrap checklist states.
- Appended resolution evidence for DOC-001–DOC-004 and added a per-file repository audit manifest.
- Branch: `audit/repository-content-review-2026-12-24`; based on main commit `3eef105a10a06646dc0298198cbd0804e5464733`; merge is pending owner review.
- No Android source/build/APK/model/dependency was added; no application tests were run.

## 2026-12-24T23:02:21+05:30 — Project-wide documentation alignment and A-07 scope capture
- Added the canonical AI-agent reading route and document-authority/conflict rules; wired it into `AGENTS.md`, `README.md` and `docs/INDEX.md`.
- Reconciled the documentation catalog to include the previously omitted Decision Log and JARVIS Git Policy.
- Captured JREQ-051 for the owner-requested A-07 coding-language packs and validated-learning scope; added a dedicated plan and subsystem tree.
- Updated the owner requirement register, grouped requirements, coverage matrix, tree index, agent/feature registries, proposed docs file tree, master plan and roadmap to 25 trees / 51 requirements.
- This change is documentation-only. No language pack, compiler/runtime, model, Android source or feature was installed or implemented.
- Git-history corrections and verification evidence are appended to the operational logs; no old history entries are deleted.
## 2026-12-24T23:06:13+05:30 — A-07 Coding Agent and Language Pack design expansion
- Added the A-07 Coding Agent / Tutor / Experience design and three dedicated subsystem trees: coding agent, language packs and verified learning.
- Added four coding specifications: agent/learning plan, multi-family language catalog, language-pack template and experience-ledger template.
- Cataloged programming, systems, mobile, backend, scripting, data/scientific, functional, legacy, query, markup, configuration and build-DSL families. Every entry starts at L0 / CATALOG_ONLY.
- Added owner requirements JREQ-051–JREQ-064; current matrix scope is JREQ-001–JREQ-064 and 27 dedicated subsystem trees.
- Connected A-07 to the agent, task, runtime, test, tool, feature, UI, source-file, requirements and release documentation.
- Added six official research sources SRC-015–SRC-020. Recorded cumulative research: 24 queries, 15 opened URLs, 9 domains, 5 search-only URLs, 0 downloads and 0 installed/approved models or dependencies.
- Scope: documentation and governance only. No code model, compiler, interpreter, parser, LSP server, formatter, linter, debugger, sandbox or Android application was installed or implemented.
- Branch: `feature/coding-language-packs-learning-2026-12-24`; base main commit `82943e109043e0703b52d3f6b1da809fdea25bbe`; merge pending review.


## 2026-12-24T23:44:04+05:30 — Google AI Studio native Android app planning baseline
- Added a complete native Android / Google AI Studio implementation master plan, a P1-only copy-paste build prompt, a P0–P10 acceptance matrix and an Android implementation/delivery tree.
- Aligned README, AGENTS, AI-agent reading guide, docs index, master plan, requirements summary, owner requirement register, feature/tool/API registries and research evidence.
- Consolidated duplicate JREQ-051 A-07 wording, retained JREQ-052–064 and added JREQ-065 for Android application delivery. Canonical design now has 65 unique requirements and 28 dedicated trees.
- Connected AI Studio generation and export/sync to target-device audit, permissions, local AI, voice, power, background lifecycle, security, test and release plans.
- Google AI Studio is a development-time tool only. Firebase AI Logic, hosted Gemini inference, Firestore/Auth, Cloud Run, cloud memory, analytics and silent telemetry are excluded from the initial JARVIS app.
- Scope is documentation/research only: no Android source, manifest, Gradle build, APK/AAB, local model, Firebase project or app tests were created.
- Research session RS-20261224-005 adds SRC-021–SRC-031; cumulative recorded totals: 34 queries, 20 opened URLs, 11 search-only source URLs, 14 unique domains, 0 downloads, 0 code executions and 0 Android app builds/device benchmarks.


## 2026-12-24T23:47:27+05:30 — PR #4 opened for Google AI Studio Android plan
- PR: https://github.com/thevloger2024/JARVIS/pull/4
- State at capture: OPEN / NOT MERGED.
- Branch: `plan/google-ai-studio-android-app-2026-12-24`.
- Base `main`: `8980cab243ee072bc99c91bf50b6db1595557a58`.
- Branch head at PR creation: `0cc7d89b8aa02f1d8103415435f01b5249273832`.
- 40 changed files; 4 new Android-plan documents; 36 existing files updated; 2 commits; 1,085 additions / 218 deletions at capture.
- Main remains unchanged. Owner review is required before merge; no release or publication performed.


## 2026-12-25 — Android API 21–37 and POCO M6 5G compatibility plan

- Added the API-by-API compatibility matrix for Android 5.0/API21 through Android 17/API37; API24 is the proposed first-release baseline, with API21–23 retained as a legacy evaluation tier.
- Prioritized POCO M6 5G India as the first physical-device target. Exact RAM/storage SKU and installed OS/build remain unaudited.
- Added device profile, HyperOS lifecycle/performance checks, local-AI capability gates, no-hosted-fallback policy, multi-OEM coverage and emulator/physical testing plan.
- Recorded that the reviewed ML Kit GenAI custom-generation/agent list does not name POCO M6 5G; Gemini Nano must not be assumed available.
- Added JREQ-066, SRC-032–SRC-044 and RS-20261225-006; linked the canonical matrix from requirements, Android master plan, device docs, acceptance matrix and tree/index.
- Planning/research only: no APK, Android source, dependency, local model/runtime, ADB audit, emulator run, POCO installation or benchmark was made.


## 2026-12-25 — Android Coding Studio, tool adapters and 65 language bundles (JREQ-067)

- Added a native Android Coding Studio plan covering project workspaces, editor, language pack catalog, diagnostics, Run/Test Center, Tutor, package/license/SBOM center and verified learning.
- Added a per-feature/tool adapter map and 29th subsystem tree for Code Studio execution/runtime.
- Added a 65-entry machine-readable language/format catalog, alongside a human-readable Android toolchain matrix. All entries are L0 / not installed / not verified.
- Added Python/Chaquopy 17.2.0 + Python 3.13 candidate metadata, module Gradle template, empty third-party requirements lock, Python standard-library probe and host-side unittest fixture. These are not a Python runtime installation or APK.
- Added QuickJS JavaScript candidate, TypeScript transpiler requirement, disposable SQLite SQL lab, NDK/CMake build-host-only strategy and source-only/build-host mappings for remaining languages.
- Added a tool policy broker and isolated execution worker candidate with typed allowlist, explicit approval, network denial, resource budgets, cancellation and cleanup tests.
- Added JREQ-067 and updated requirements, tree, feature, action, architecture, onboarding, index, research, tools, dependency and network registries.
- Replaced the Google AI Studio starter prompt with an ON HOLD notice: official Google help lists AI Studio as 18+ (SRC-053). Tool-neutral native Android specs remain available.
- No Android app module, Python interpreter, runtime binary, compiler, model, sandbox, APK/AAB or dependency was installed/built. No host fixture, Gradle, emulator, or POCO tests were run.


## 2026-12-25 — Python Mind, Local Engine, SD portability, identity and voice plan

- Added the exactly three-phase master plan; no fourth phase is permitted. Existing P0–P10 references are sub-work items only.
- Added on-device AI / SD-card / device identity / voice research report and a dedicated brain-engine-storage tree.
- Registered JREQ-068–JREQ-078; owner register and system coverage matrix now target 78 requirements.
- Added research source records SRC-054–SRC-065 and runtime/speech candidate entries. LiteRT-LM, llama.cpp and sherpa-onnx remain candidates only; installed/verified AI model count remains zero.
- Specified the SD-card portable archive, SAF constraints, memory snapshot/journal, APK copy, app installation UUID, Keystore public fingerprint, one-time encrypted speaker profile, user-controlled portable restore, and usage-based memory versus model training.
- Added 150 distinct planned phase test cases plus ≥50 stress repetitions for critical deterministic flows. All are NOT RUN.
- Google AI Studio remains ON HOLD under SRC-053; no AI Studio prompts/access workflow were created. No app source, APK, runtime or voice asset was built/downloaded/installed.


## 2026-12-25 — Canonical source-code placement clarified

- Defined `brain/jarvis_brain/` as the source-of-truth location for the core Python Mind and `brain/tests/` for Phase 1 tests.
- Defined native Android host placement at `app/src/main/kotlin/<approved-package>/` and the local inference adapter boundary under app `ai/runtime/`.
- Clarified that existing `toolchains/python/` is for A-07 coding-language runtime/pack fixtures, not the core JARVIS mind.
- Reaffirmed that model weights and large licensed voice/model assets stay outside Git in the verified portable SD-card archive.
- Documentation/design only; no source module or runtime was created.

## 2026-12-25 — Python Mind location added to proposed file tree

- Added the explicit `brain/jarvis_brain/` package and `brain/tests/` paths to FILE_TREE.md.
- Reinforced the distinction from `toolchains/python/`, which remains the A-07 language-pack fixture location.
- No implementation source directories or runtime binaries were created.


## 2026-12-25 — Network-interruption recovery and current-state alignment

- Re-read the live JARVIS branch and PR #7 after the reported network interruption; resumed from the verified branch head rather than recreating earlier work.
- Corrected the README evidence snapshot from 29 trees / 67 requirements to the current 30 trees / 78 requirements (JREQ-001–JREQ-078).
- Clarified that the owner-described 4 GB MediaTek-class handset and POCO M6 5G priority test target are not assumed to be the same physical device until audited.
- Rechecked the structural inventory: 30 subsystem-tree rows, 78 owner requirements, 78 coverage rows and 150 planned tests (50 per phase); all 150 remain NOT RUN.
- PR #7 remains OPEN / ready for review and unmerged. No GitHub check runs or commit statuses were present at inspection; the Codex review bot reported that it could not complete because of usage limits. No review pass is claimed.
- Documentation-only correction; no Android source, runtime, model, APK, voice asset or other MARK repository was changed.


## 2026-12-25 — Superseding GitHub merge-status correction

- Later GitHub verification confirmed PR #7 was merged at `2026-12-25T04:46:33Z`; the API records `thevloger2024` as the merging account and merge commit `a090fbaa29e4d4ad1631780588bfdfdd9f341168`.
- The earlier recovery note saying PR #7 remained open reflected the preceding inspection and became stale during the concurrent merge. This entry supersedes that status.
- The README correction and associated append-only recovery/audit/testing entries were committed after the PR head that was merged, so they were not part of PR #7. They are being proposed separately against the new main head.


## 2026-12-25 — Follow-up documentation PR #8 opened

- Opened https://github.com/thevloger2024/JARVIS/pull/8 from `docs/network-recovery-readme-audit-2026-12-25` against main base `a090fbaa29e4d4ad1631780588bfdfdd9f341168`.
- PR head at opening: `3193a4c912efa458dc0444fd76b8e935e48d8782`; six documentation/log files changed; no application source or dependencies changed.
- Initial PR metadata: OPEN / NOT MERGED / mergeable-clean. GitHub returned zero check runs and zero status contexts; no automated CI pass is claimed.
- Owner review is required before merge.


## 2026-12-25 — Three phase implementation work packages added

- Added one tool-neutral engineering work package per existing phase: Python Mind/local engine; native Android/SD/voice/device identity; full integration/cross-device verification/release.
- Linked from master plan, documentation index, README and proposed file tree.
- Each package records scope, sequence, security boundaries, acceptance gates, required evidence and links to its canonical 50-test inventory.
- No requirement, phase count, test ID, model/runtime decision or feature scope changed. Google AI Studio remains ON HOLD under SRC-053; no prompt/access workflow for that service was added.
- Documentation only. No code, Android app, model, runtime, APK, voice asset or test result was created.

## 2026-12-25 12:27 IST — Phase 1 Python brain (branch feat/phase-1-python-mind-local-engine-2026-12-25)
- Added brain/ package and tests. Base main cb5ef03. No runtime dependencies; no model downloaded.
- `cd brain && python -m tests.run_report` (Python 3.12.3, Linux x86_64): 49 PASS (contract level), 1 BLOCKED (P1-T26). Lint/type check NOT RUN. Clean venv install succeeded.
- Phase 1 acceptance: BLOCKED (no approved local runtime/model, no target-device measurements).
- Not done: full 184-file audit, registry/tree/coverage-matrix updates, JREQ mapping, push/PR (see report).

## 2026-12-25 — Owner-selected Main Assistant Voice (ASSET-007)

- Captured JREQ-079: the exact owner-selected ASSET-007 reference is the only default Main Assistant TTS identity; no system/cloud/alternate fallback.
- Added Kotlin voice identity/backend contracts, Android Keystore asset-vault code, an ASSET-007 profile manifest and detailed implementation instructions.
- Replaced generic Android system TTS initialization with an ASSET-007-only backend gate. Missing backend is accurately reported as unavailable.
- Updated voice plan/tree, owner requirements, coverage, feature/model/asset registries, Phase 2 work package, Android acceptance, root AI-agent rules, README and documentation index.
- Original source audio: 36.62-second Ogg/Opus, mono, 48 kHz, 87,147 bytes; SHA-256 `202d938029197b1f43597c63c20dd8c0d0def9a63a27dff3ff3adfe81b15df50`.
- Encrypted reference and separate private unlock-key files are supplied outside Git; the encrypted file must be placed at the documented app asset path before building. No plaintext audio or key is committed.
- The recording is a voice reference, not a TTS model. No cloning/training or local synthesis backend was performed or claimed; speaker rights for cloning remain unverified.
## 2026-12-25 — Phase 1 Python Mind package and contract test suite implemented

- Implemented pure Python 3.11 stdlib package under `brain/jarvis_brain/` (`dependencies = []`, offline-only, no hosted LLM, no silent cloud fallback) plus `brain/pyproject.toml` and `brain/README.md`.
- Implemented canonical `P1-T01`–`P1-T50` `unittest` suite under `brain/tests/{unit,contract,integration}/` (plus `ContextBuilder`, `A-07` isolation, and AST static security scan): **53/53 PASS** in `0.170s` (contract scope only).
- Added `docs/PHASE_1/REPOSITORY_READING_LEDGER.md` (126 baseline files with SHA-256 digests; 39 `FULLY_READ`, 87 `METADATA_ONLY`) and `docs/PHASE_1/PHASE_1_ARCHITECTURE_AND_AUDIT.md`.
- Left `app/` and `toolchains/python/` untouched. Real local model weights, LiteRT-LM/llama.cpp benchmarks, POCO M6 5G hardware evidence, and GitHub PR review remain **BLOCKED / NOT RUN** (Phase 1 exit gate still incomplete).

## [Phase 1 Extension] 2026-12-25 (UTC) — Complete Reading Ledger, Extended Contracts & Registry Sync

- **Added:**
  - `brain/jarvis_brain/language/entities.py` (`NumberEntity`, `DateEntity`, `extract_numbers`, `extract_dates` for Devanagari/Latin digits & EN/HI/Hinglish words/dates).
  - `brain/tests/integration/test_extended_contracts_security.py` (14 additional contract/adversarial security/persistence/metrics tests).
  - `docs/PHASE_1/GIT_EXPORT_AND_PR_CHECKLIST.md` (export steps & PR draft for `feature/phase-1-python-jarvis-brain` → `main`).
- **Changed (`brain/`):**
  - `domain.py` & `__init__.py`: Added `PrivacyClass`, `ReviewStatus`, `PolicyAuditRecord`, `ToolAuditRecord`, `ResourceMetrics`, `TOOL_TIMEOUT`, `PRIVILEGE_ESCALATION_DENIED`, `MEMORY_IMPORT_INVALID`.
  - `language/router.py` & `__init__.py`: Added `route_with_context(...)`; excluded Devanagari digits/dandas (`0x0964`–`0x096F`) from script-letter detection so digit-only strings stay language-neutral.
  - `context/builder.py` & `__init__.py`: Added `PrivacyClass` filtering (`VAULT` always excluded), `redact_bundle`, and `ContextStore` (source-linked delete & expiry purge).
  - `policy/evaluator.py`: Added immutable `PolicyAuditRecord` ledger and `check_escalation`.
  - `tools/broker.py`: Added bounded `ThreadPoolExecutor` timeout, cooperative cancellation, output schema validation, escalation checks, and immutable `ToolAuditRecord` ledger.
  - `memory/store.py`: Added `privacy_class` column with legacy SQLite migration guard, `invalidate_index`, `rebuild_index`, and SHA-256 local-only JSON export/import (`MEMORY_IMPORT_INVALID`).
  - `learning/ledger.py`: Extended `LessonRecord` with tool/expected/actual/review/requirement/implementation fields and added `supersede_lesson`.
  - `diagnostics/service.py` & `models/adapters.py`: Added `ResourceMetrics` tracking and `report_corrupt_model` non-destructive recovery queueing.
- **Documentation Sync:** Updated `REPOSITORY_READING_LEDGER.md` (`126/126 FULLY_READ`), `PHASE_1_ARCHITECTURE_AND_AUDIT.md`, `README.md`, `docs/INDEX.md`, `MASTER_PLAN.md`, `PHASE_1_IMPLEMENTATION_WORK_PACKAGE.md`, `ARCHITECTURE.md`, `REQUIREMENTS.md`, `SYSTEM_COVERAGE_MATRIX.md`, `FEATURE_REGISTRY.md`, `TOOL_REGISTRY.md`, `AI_MODEL_REGISTRY.md`, `DEPENDENCY_SBOM.md`, `SECURITY_PLAN.md`, `TEST_STRATEGY.md`, and append-only logs.
- **Untouched:** `app/**`, `toolchains/python/**`, Gradle scripts, `metadata.json`, `debug.keystore*`.
- **Verification:** `brain/tests` **`67/67 PASS`** (`0.369s`); `test_python_probe.py` **`1/1 PASS`** (`0.003s`). Phase 1 exit gate remains **INCOMPLETE**; Git branch/PR **BLOCKED** (`.git` absent).


## 2026-12-25 — Phase 1 offline inference blueprint maintainer review

- Cross-checked Gemini's research report against live JARVIS Gradle/Python source and official upstream runtime/model documentation.
- Recorded exact live Gradle baseline (AGP 9.1.1, Kotlin 2.2.10, Gradle 9.3.1, minSdk 24) and corrected the API-28 llama.cpp sample versus JARVIS API-24 compatibility gate.
- Added the conditional llama.cpp/Chaquopy/LiteRT runtime review, Qwen3-0.6B GGUF candidate-only record, SRC-066–SRC-073, findings F-024–F-027, RQ-018–RQ-020 and canonical JREQ/P1 test mapping.
- No code, dependency, manifest, model, runtime, app minSdk or INTERNET permission changed. No model downloaded/installed and no test/build/benchmark executed.


## 2026-12-25 — Phase 1 G1/G2 native PoC setup

- Added isolated native/llama_cpp_poc CMake project and JNI compile/link probe pinned to llama.cpp b13709 pre-release commit 4d2408eae12dd2c937c6ee5d3325f2fcbcd9b009.
- Pinned Android NDK r30 (30.0.16248370), SDK CMake 3.22.1, target API24 and ABI arm64-v8a; added PR CI build and ELF verification workflow.
- Added Phase 1 PoC note and updated index, research source/register/backlog, tool/dependency/SBOM/model registers and append-only logs.
- No app Gradle/manifest/Kotlin changes, no minSdk or ABI change, no Python bridge, no model weights and no runtime dependency selection.
- Verification status: build workflow added; configure/build/test has not yet run. Phase 1 remains INCOMPLETE.


## 2026-12-25 — Native PoC CI setup correction

- First PR CI run failed before native configuration because the Android setup action's default tools SDK package is no longer available.
- Updated setup action configuration to skip additional default packages; the next step installs only the pinned NDK/CMake versions.
- Native API24 compatibility remains untested until the follow-up configure/build completes.

## 2026-12-25 — Native local inference engine source prototype

- Replaced the version-only JNI probe with a CPU-only llama.cpp session interface for absolute GGUF model loading, context creation, prompt tokenization/evaluation, token sampling/decoding, cancellation and unload.
- Added a Kotlin reference wrapper and an explicit host/JNI contract document. The wrapper remains outside `app/src`; no production integration is claimed.
- Fixed the GitHub Actions license-acceptance pipeline so `yes` receiving SIGPIPE does not fail the job under `pipefail`; added JNI export checks after ELF verification.
- No model weights, tokenizer assets, Python runtime, Gradle dependency, app integration, INTERNET permission, hosted fallback or device benchmark was added.
- Verification remains pending: corrected API24/arm64 CMake build, native model load/generation, Python bridge and device tests have not run.

## 2026-12-25 — Native PoC CI SDK license-step correction

- Removed the duplicate `yes | sdkmanager --licenses` pipeline after the SDK setup action had already accepted licenses; it was terminating under `pipefail` before NDK/CMake installation.
- The workflow now proceeds directly to the pinned NDK/CMake package install. Native build result remains pending.


## 2026-12-25 — llama.cpp API24 arm64 JNI PoC build verified

- Corrected GitHub Actions workflow completed successfully: run 51749129194, job 159977696303.
- Pinned llama.cpp source configured at Android API24 / arm64-v8a, 80/80 Ninja actions completed, native llama.cpp and JNI shared libraries linked, and ELF64/AArch64 verification passed.
- Recorded temporary native library SHA-256 and CI evidence artifact in Phase 1 PoC/test/SBOM/audit records.
- This is a compile/link proof only. No phone install, model load, inference, quality/performance benchmark or production approval. G1 transitive SBOM/license review remains open; Phase 1 incomplete.
## 2026-12-25 — Reusable AI Voice Kit (JREQ-080)

- Added a language-neutral provider contract plus dependency-free Python and Kotlin SDK facades for AI-generated text-to-speech requests using ASSET-007 by default.
- Added bounded request/audio validation, exact identity guard, offline-only and speaker-rights gates, status/stop/close lifecycle, and fail-closed unavailable behavior. Added Python contract tests and a GitHub Actions test workflow.
- Linked the module from README, docs index, voice module, voice subsystem tree, feature registry, requirements and coverage matrix.
- No trained TTS model/backend, plaintext recording, encrypted private asset or unlock key was added. No voice training/cloning was performed; actual synthesis and rights remain BLOCKED.

## 2026-12-25 — Phase 1 hardening regression corrections
- Added lazy public Brain API exports to reduce package initialization coupling.
- Serialized model load/unload state transitions; model adapters still require manifest and SHA-256 verification.
- Converted tool-handler exceptions to typed errors and added redacted in-memory outcome audit records; duplicate tool IDs remain rejected.
- Added versioned JSON-memory schema with v0 list migration, expiry pruning, atomic replacement and rollback on failed writes; SENSITIVE records remain rejected. This is JSON storage, not SQLite and not encryption.
- Reworked P1 report aggregation so duplicate IDs preserve the worst outcome. P1-T36 now inspects AST imports; P1-T46 reports only the implemented memory-admission boundary; P1-T50 repeats complete deterministic contract flows.
- Added supplementary Phase 1 regression tests. Execution status is NOT RUN in the GitHub connector environment; no PASS is claimed.


## 2026-12-25 — llama.cpp API24 arm64 JNI PoC build verified

- Corrected GitHub Actions workflow completed successfully: run 51749129194, job 159977696303.
- Pinned source configured at Android API24 / arm64-v8a, 80/80 Ninja actions completed, native llama.cpp and JNI shared libraries linked, and ELF64/AArch64 verification passed.
- Recorded temporary native library SHA-256 and CI evidence artifact in Phase 1 PoC/test/SBOM/audit records.
- This is a compile/link proof only. No phone install, model load, inference, quality/performance benchmark or production approval. G1 transitive SBOM/license review remains open; Phase 1 incomplete.
- Added an append-only actor activity ledger to preserve evidence-based attribution and exact PR/CI chronology, including independent PR #16 and its unrun Python-test status.
## 2026-12-25 — Reusable AI Voice Kit (JREQ-080)

- Added a language-neutral provider contract plus dependency-free Python and Kotlin SDK facades for AI-generated text-to-speech requests using ASSET-007 by default.
- Added bounded request/audio validation, exact identity guard, offline-only and speaker-rights gates, status/stop/close lifecycle, and fail-closed unavailable behavior. Added Python contract tests and a GitHub Actions test workflow.
- Linked the module from README, docs index, voice module, voice subsystem tree, feature registry, requirements and coverage matrix.
- No trained TTS model/backend, plaintext recording, encrypted private asset or unlock key was added. No voice training/cloning was performed; actual synthesis and rights remain BLOCKED.

## 2026-12-25 — JarvisMind import fix and local remember/recall
- Re-exported the JarvisMind components so the package and its test modules import; the existing Brain API is unchanged.
- Added `remember` / `yaad rakho` and `recall` / `yaad karo` commands (also in Devanagari) using the existing SQLite MemoryStore. Memory is in-process only unless `memory_db_path` is given.
- Added `forget` / `bhool jao` (deletes only a single unambiguous match). `status`, `help`, `time` and `capabilities` now reply with their results.


## 2026-12-25 — Expanded llama.cpp JNI build/export verification

- PR #17 added native GGUF load/generate/cancel/unload JNI source and a reference Kotlin wrapper outside app source sets.
- GitHub Actions run 51750341580 passed Android API24 / arm64-v8a native compile/link, ELF64/AArch64 checks and all four JNI exported-symbol assertions.
- This remains compile/export evidence only; actual Android library load, model load/inference, Python bridge, streaming and handset benchmark have not been run.
- Reconciled actor ledger and Phase 1 testing/audit records for PRs #17–#22. Voice Kit run 51750440959 passed its Python fake-provider contract tests 9/9; no actual TTS backend is bundled.


## 2026-12-25 — Actor ledger extended through PR #22

- Extended the append-only who/what/when ledger through PRs #17–#22 and recorded exact GitHub merge identities/timestamps and the related native/voice CI runs.
- Recorded PR #17 expanded JNI compile/export verification as API24/arm64 native-build PASS only; phone load and real model inference remain untested.
- Recorded PR #18 Voice Kit compileall + 9/9 fake-provider Python contract tests; actual ASSET-007 synthesis and Android playback remain unverified.
- PR #19 Python test evidence is treated cautiously: local 132/135 test pass counts exist in test history without an exact commit/operator mapping; no run is assigned to PR #19.
- Opened documentation-only PR #23 to sync the actor ledger, native bridge status, SBOM and append-only records. Phase 1 remains incomplete.



## 2026-12-25T14:35:18+05:30 — Termux-inspired Developer Environment / JREQ-081 planning

- Added a Termux-inspired, JARVIS-owned Developer Environment + safe Git plan and dedicated system tree; updated requirement, architecture, Code Studio, Git policy, security, network, coverage and research references.
- Design covers an app-private workspace, typed allowlisted command console, JGit-first/native-Git-secondary evaluation, protected GitHub App auth, Git-only network review and safe fetch/pull/push/PR workflow.
- No terminal implementation, Git engine, GitHub token, package manager, Termux package, model or runtime was installed. Android manifest/INTERNET permission unchanged. All 36 new acceptance tests remain NOT RUN.
## 2026-12-25 — Hindi Piper starter model installer
- Added an explicit, user-invoked installer for the official Piper `hi_IN-rohan-medium` Hindi voice (approximately 63 MB), matching JSON config and MODEL_CARD.
- Installer verifies published file sizes and MD5 integrity values before atomically placing files in local model storage; no model weights are stored in Git and no automatic download occurs during synthesis.
- Documented the model repository's MIT label and the separate IndicTTS dataset license reference in its model card. Intended-use review is still required before enabling the rights gate.
- Source: `rhasspy/piper-voices`, Hindi Rohan medium model card and files. Generic voice only; not ASSET-007.

## 2026-12-25 — Local Piper TTS backend adapter
- Added `PiperCliBackend` to the reusable Python Voice Kit for owner-installed local Piper executable + ONNX voice model/config.
- Supports one model per instance for Hindi (`hi-IN`) or Indian English (`en-IN`), WAV output, local subprocess execution, timeout/stop, file/audio metadata checks and no network/model-download fallback.
- Added package export, four fail-closed adapter tests, and setup/limitations documentation.
- No ONNX weights, Piper binary, private recording or license assertion was committed. `rights_verified` must remain false until the owner reviews model provenance/license and speaker permissions.
- This generic Piper voice does not reproduce ASSET-007. No Android Piper runtime, actual audio synthesis or device test is claimed.


## 2026-12-25 — PR #23–#25 synchronization and G3 environment preflight

- Confirmed PR #23 merged at 2026-12-25T08:12:21Z (13:42:21 IST), merge commit `a11f6bd4b902d993fde172bce9d62116332dd6b8`.
- Confirmed PR #24 merged at 2026-12-25T09:04:06Z (14:34:06 IST), merge commit `b3fde046bc9af851045985a4db61350a7a215d93`. It adds a generic Piper Hindi Rohan backend/sample path; it is explicitly not ASSET-007.
- Confirmed PR #25 merged at 2026-12-25T09:06:42Z (14:36:42 IST), merge commit/current main `ff922de0f6fee19dbea53483e300b556b211d915`. JREQ-081 is now part of the canonical 81-requirement scope.
- Corrected current summary counts: 31 subsystem trees and 81 requirements. Older 78-requirement references are historical and are labelled as such.
- Recorded an owner-supplied G3 report that its external coding-agent session was blocked before repository inspection, changed 0 files and ran 0 tests. No G3 implementation is claimed.
- Added official Chaquopy/AGP compatibility and ABI-selection preflight to the Python integration plan. This is research only; no plugin, interpreter, source bridge, ABI filter or app configuration was installed/changed.


## 2026-12-25T09:41:42Z — Optional HeyGen multilingual voice adapter (JREQ-082)

- Added an optional Python provider at `voice-kit/python/jarvis_voice/providers/heygen_cloud.py`, plus typed status/result/errors and fake-transport tests.
- Added `voice-kit/HEYGEN_OPTIONAL_CLOUD_MODULE.md` with secure backend configuration, language-routing notes and integration boundaries.
- Registered JREQ-082, ASSET-013 and the proposed HeyGen network route; updated Voice Kit docs, voice plan/tree, README, docs index, requirements, coverage and research source/session records.
- The adapter is disabled by default and requires both `JARVIS_ALLOW_HEYGEN_CLOUD_TTS=1` and `JARVIS_ALLOW_EXTERNAL_TEXT=1`. API key/private voice ID remain outside Git and APKs. No automatic fallback/retry.
- JARVIS Android Main Assistant remains local/offline-only; Android INTERNET permission, hosted inference, Firebase, AI Studio prompt/access and default voice were not changed. AI Studio remains ON HOLD under SRC-053.
- Language support is not claimed universally: the AI must supply already translated text, and the exact clone/engine needs a language-by-language test.
- Local validation: CPython 3.13.5 compileall PASS and 8/8 mocked-transport tests PASS. No live API call, Android build, device playback, or real multilingual clone-quality test was run. Route and external-text transmission remain NOT APPROVED / DISABLED.

- CI evidence addendum: merged PR #28 workflow 51764561692 completed SUCCESS; Python Voice Kit compileall PASS and 26/26 fake/provider-contract tests PASS. No live service, multilingual clone sweep, Android build or device playback is implied.
## 2026-12-25 — Unified VoiceService (`ASSET-007`), centralized voice config, and tracked debug APK release copy

- Restored missing Phase 2 members (`VoiceIntakeSlot`, `asset007State`, `enrollmentState`, `enrollmentManager`, `requestSpeechSynthesis`, `playAsset007Sample`, `importAsset007`, `deleteAsset007`) in `app/src/main/java/com/example/platform/VoiceService.kt` alongside `MainAssistantVoiceBackend` and `ReusableVoiceKit` (`VoiceBackend`), fixing all `:app:compileDebugKotlin` build errors.
- Added `app/src/main/java/com/example/voice/CentralVoiceConfig.kt` loading `app/src/main/assets/voice/main-assistant/voice-profile.json` (`ASSET-007`, `hi-IN`/`en-IN`/`Hinglish`, `fallbackAllowed = false`), utterance punctuation chunking, and monotonic sequence cancellation with `AudioFocusRequest` + `AudioTrack` WAV playback.
- Updated `Asset007VoiceManager.kt` to support canonical `J37V1` + AAD envelopes alongside plain AES-GCM test envelopes, updated `JarvisViewModel.speakText` and `AssistantScreen` reply speech controls, and added `CentralVoicePipelineTest.kt`.
- Verified `:app:testDebugUnitTest` (30/30 PASS), `compile_applet` (PASS), and `:app:assembleDebug` (PASS), and added the debug-signed APK copy to `releases/android/JARVIS-0.1.0-alpha-debug.apk` (`19,720,596` bytes, SHA-256 `5f3f144841c377756453e7f378fa24357e7a66affee6e9048cab0d833167d4d1`) with `.sha256` and `apk_metadata.json`.
- Real `ASSET-007` neural voice cloning weights, `ASSET-007.ogg.enc.b64`, and physical POCO M6 5G hardware installation/playback remain UNVERIFIED / NOT RUN.

## 2026-12-25 — Phase 1 Gate G4 Complete Local AI Engine & Bridge Contract (by Gemini)

- Added complete isolated Python Local AI Engine stack under `brain/jarvis_brain/engine/` (`dto.py`, `utf8_stream.py`, `templates.py`, `tool_parser.py`, `bridge.py`, `runtime.py`, `__init__.py`) using Python 3.11 stdlib only.
- Added Kotlin host-side bridge DTOs, `LocalInferenceEngine` / `UnavailableLocalInferenceEngine`, and off-main-thread `JsonEngineBridgeDispatcher` under `app/src/main/java/com/example/engine/`.
- Added an 18-case Gate G4 test suite in `brain/tests/engine/`; 17 isolated unit/contract cases were re-run and passed, while the live `Brain`/`ModelManager` integration case and full `tests.run_report` were NOT RUN.
- Preserved all existing GitHub Actions workflows, `native/llama_cpp_poc/`, Gradle files, `AndroidManifest.xml`, `minSdk 24`, and existing Python/Kotlin application files. No model or hosted inference route was added.
- Added serialized native-driver access and strict prompt-budget rejection after review. No concrete native driver, Kotlin↔Python/Chaquopy binding, model weights, Android build, or device inference is included; Phase 1 exit gate remains INCOMPLETE.

## 2026-12-25 — G4 queue-cancellation hardening

- Follow-up review made the bounded stream producer check both its stop and cancellation events while waiting for queue capacity. This prevents unload from waiting on a native-driver lock held by a producer blocked on a full output queue.
- Added a buffered-stream unload regression assertion to the existing concurrent-generation test. Re-run: Python compileall PASS; 17/17 executed isolated engine unit/contract tests PASS; the live Brain/ModelManager integration case and canonical P1 suite remain NOT RUN.


## 2026-12-25T22:06:57+05:30 — Owner correction: remove unauthorized HeyGen API integration

- The owner reiterated that this JARVIS repository must not use a hosted voice/API route. The optional HeyGen cloud client from PR #28 and the related JREQ-082 documentation from PR #29 were contrary to the project's local-only rules and are being withdrawn.
- Cleanup branch revert/disable-heygen-api-module-2026-12-25 removes the four optional provider files, removes the proposed HeyGen route and active integration references, and restores the 81-requirement baseline (JREQ-001–JREQ-081).
- Historical records of the mistaken addition and its CI run are retained for auditability, followed by this corrective entry. No HeyGen API request was made by the repository code.
- Android manifest remains without android.permission.INTERNET; no hosted LLM, external TTS, cloud fallback, or voice substitution is allowed. The private HeyGen sample remains external to JARVIS and is not injected into the app.
- This cleanup changes no other Android/engine work on current main. Merge and post-cleanup CI evidence will be recorded after the PR is opened and reviewed.

## 2026-12-25 — First ASSET-007 local Hindi TTS desktop prototype

- Added an isolated Windows Python 3.10 setup path for the official AI4Bharat IndicF5 package, pinned model download helper, local OGG-to-24 kHz mono WAV preparation and interactive desktop demo.
- Added offline-mode flags and an atomic, validated WAV output helper. The demo uses the existing ASSET-007 backend, requires the exact reference transcript and explicit permission/model-terms acknowledgements, and has no hosted inference route or fallback.
- Added helper tests and updated voice/model/asset/SBOM/tree/research records. Model weights, private audio, transcript, key and generated WAV remain outside Git.
- Scope: Hindi-only reference-conditioned inference using a pretrained model; this does not train a new JARVIS checkpoint. Real model download, synthesis, voice comparison and Android/device tests remain NOT RUN.

## 2026-12-25 — IndicF5 setup dependency pinning

- Pinned the official AI4Bharat IndicF5 Python source to commit 13f7c4d627cc10111aea8fe9c0039462cacacdc7.
- Aligned setup dependencies with the inspected upstream constraints: transformers<4.50 and numpy<=1.26.4; bounded huggingface_hub to >=0.34,<1.0 so the hf CLI remains available without crossing the Transformers v1.0 Hub compatibility boundary.
- Added pip check and an explicit hf.exe existence gate. Model weights remain excluded from Git.


## 2026-12-26 — ASSET-007 encrypted Android reference bundled

- Added `app/src/main/assets/voice/main-assistant/ASSET-007.ogg.enc.b64` from the owner-supplied encrypted Library artifact.
- Verified Base64 file size 116,240 bytes; strict Base64 decode succeeded; decoded payload size 87,180 bytes; magic header `J37V1`.
- Verified Base64 SHA-256 `37b086a19ee396c4304ab07bf91b871210ce519103684ebca06c68be69adea5d` and decoded payload SHA-256 `c3145b42bfebbae86e8572907ac22c4fd3febb5967dcd6c29012864bcba3dd19` against the existing voice profile.
- Only encrypted ciphertext is tracked. No plaintext audio, private unlock key, transcript, model weights or generated speech was added.
- The model, local inference, voice similarity, Android synthesis and physical-device playback remain BLOCKED / NOT RUN; this asset commit does not claim that JARVIS can speak yet.
- Changes are isolated to the JARVIS repository on `feat/asset007-encrypted-reference-bundle-2026-12-26`; main was not directly modified.


## 2026-12-26 — Correction: revert incorrectly scoped MARK 38 voice change

- Correction to PR #34: the encrypted ASSET-007 asset bundling was applied to MARK 37 — JARVIS after MARK 38 was mistakenly interpreted as a JARVIS voice task.
- The owner clarified that MARK 38 (Chitra TTS) and MARK 37 — JARVIS are separate projects. No Chitra model or MARK 38 source was added to JARVIS.
- This corrective change restores the seven non-log documentation/config files touched by PR #34 to their exact pre-PR versions and removes only the encrypted ASSET-007 asset introduced by PR #34.
- This correction preserves this append-only log history and records the rollback. All other pre-existing JARVIS voice code, contracts, source, Android services and historical work are preserved.
- No MARK 38 repository is modified by this corrective PR.


## 2026-12-26T15:57:27+05:30 — ASSET-007 scratch TTS foundation

- Added `voice-kit/asset007_tinytts/`: clean-room phoneme/duration/acoustic/100-mel/noise-conditioned ConvNeXt-iSTFT student, random initialization, ASSET-007-only private manifest validator, duration/STFT losses, CPU training CLI, config, tests and training plan.
- Added JREQ-082, MODEL-CAND-007, ASSET-013, TOOL-019, R-028, SRC-095/SRC-096, FIND-015 and DEC-019; updated voice module/plan/tree, feature/model/asset/dependency registries, indexes and logs.
- Local verification: 6/6 unit tests PASS; one-step CPU training smoke PASS on synthetic test-tone fixtures only. It did not use ASSET-007 audio.
- Not done: Hindi G2P, exact reference transcript intake, real private corpus/alignment, ASSET-007 model training, generated voice, similarity review, multilingual output, quantization, Android or POCO playback.
- No private voice files, keys, recordings, datasets, checkpoints or model weights committed.

## 2026-12-27 — Android app improvement architecture and agent instructions

- Added `docs/ANDROID/ANDROID_APP_IMPROVEMENT_ARCHITECTURE_AND_AGENT_INSTRUCTIONS.md` (644 lines): target Android layering, Compose/UI state boundaries, platform capability contracts, security/privacy, lifecycle/power, testing gates, prioritised backlog and mandatory contributor instructions.
- Linked the blueprint from README, documentation index, Android implementation tree, tree index, architecture and master plan; mapped it to JREQ-065 in the system coverage matrix.
- Updated the Android implementation tree's stale “no Android source/build” status to reflect the native Kotlin/Jetpack Compose baseline while keeping all feature readiness evidence-gated.
- Reviewed against main base `5e30edeb6fbe3e5a151efed8f269c3713a65fcda`; documentation-only change on `docs/android-app-improvement-architecture-2026-12-27`.
- Verification: recursive tree and changed-path checks PASS; Android Gradle build, Android/JVM tests, emulator, physical-device, security and voice-quality tests NOT RUN. No app implementation or runtime readiness is claimed.

## 2026-12-26 — Temporary Main Assistant Testing Voice: Mithi Tiny v1 (`satvik`, `MITHI-TINY-SATVIK`)

- **Model & Frontend Assets (`app/build.gradle.kts`, `PrepareMithiAssetsTask`):** Pinned `Oomni/mithi-tiny` @ `b56ed156bbcbd059bc70985542c01c16ed1d06ef` (`Apache-2.0`, `24,000 Hz` mono, `satvik` / `MITHI-TINY-SATVIK`) and `Oomni/mithi-tiny-demo` @ `3638bcfb4a32ba0c0953e0fae7bfbfcb48b8c587` (`us_gold.json`, `us_silver.json`, `vocab.json`, `en_tok.json`, `en_tags.json`), verified by upstream size & SHA-256 and unpacked into `voice/mithi-tiny/` alongside `LICENSE`, `NOTICE.txt`, and `manifest.verified.json`.
- **Native Kotlin + ORT `1.32.0` Inference Engine (`app/src/main/java/com/example/voice/mithi/`):** Added `MithiContract.kt`, `MithiAssetVerifier.kt`, `MithiDepthHeads.kt`, `MithiTextNormalizer.kt`, `MithiEnglishG2p.kt`, `MithiHindiG2p.kt` (independently authored Devanagari/Hinglish G2P with zero GPL `espeak-ng`), `MithiFrontend.kt`, `MithiOrtEngine.kt`, and `MithiTinyVoiceBackend.kt`.
- **Offline & Telemetry Hardening (`app/src/main/AndroidManifest.xml`, `gradle/libs.versions.toml`):** Added `onnxruntime-android:1.32.0` (app) + `onnxruntime:1.32.0` (JVM tests) and stripped `ai.onnxruntime.TelemetryInitializer`, `INTERNET`, and `ACCESS_NETWORK_STATE` (`tools:node="remove"`).
- **App, ViewModel, Diagnostics & UI Integration:** Updated `VoiceService.kt` (defaults to `MITHI-TINY-SATVIK`, keeps explicit `ASSET-007` synthesis `BLOCKED` without an `ASSET-007` backend, rejects `ASSET-008`/`ASSET-009`/OS/cloud TTS), `JarvisModels.kt`, `JarvisCatalogSeed.kt` (`VOICE-ACTIVE-001`), `DeviceAuditProvider.kt` (`DIAG-VOICE-MITHI` + preserved `DIAG-VOICE-007`), `JarvisViewModel.kt` (telemetry collection, preview/unload controls, restricted-power unload), `VoiceModelsScreens.kt`, `HomeScreen.kt`, `AssistantScreen.kt`, `MainActivity.kt`, `CentralVoiceConfig.kt`, `MainAssistantVoiceContract.kt`, and `voice-profile.json`.
- **Debug APK Artifact (`releases/android/`):** Built `JARVIS-MITHI-TINY-SATVIK-DEBUG.apk` (`183,246,579` bytes, SHA-256 `a1953733ecf3e3f8bc4194721db188666f5db8ff046d43016ad4650738e8cc53`), preserved `JARVIS-0.1.0-alpha-debug.apk`, added `.sha256` sidecar, and updated `apk_metadata.json`.
- **Documentation & Registries:** Updated `LICENSES_AND_ATTRIBUTIONS.md`, `README.md`, `docs/VOICE/*`, `docs/TREES/{VOICE_LANGUAGE_AUDIO_TREE,SYSTEM_COVERAGE_MATRIX}.md`, `docs/REGISTRIES/*`, `docs/RESEARCH/SOURCE_CATALOG.md`, and append-only logs.
- **Verification & Open Gates:** `:app:testDebugUnitTest :app:assembleDebug` -> **35/35 PASS** (including real ORT 1.32.0 CPU synthesis for EN/HI/Hinglish and `ASSET-007` isolation); `aapt2 dump permissions` confirmed zero `INTERNET`/`ACCESS_NETWORK_STATE`. Physical POCO M6 5G audio playback, RAM/thermal/battery profiling, human voice evaluation, Play release signing, and Git branch/PR push (`.git` absent in container) remain **NOT RUN / BLOCKED**.

## 2026-12-27 — Mithi debug APK delivery and owner-rejected cloud provider correction

- Added `.github/workflows/jarvis-android-debug-apk.yml` for repeatable Android debug build, unit tests, merged-manifest offline permission checks, Mithi asset/ABI checks, SHA-256 generation and a 30-day downloadable Actions artifact.
- Corrected README/release documentation so the absent APK binary is not advertised as a Git-tracked download. The committed APK metadata now reports the binary/hash as pending; CI generates the actual metadata from the artifact it creates.
- Removed the four HeyGen cloud adapter source/documentation/test files that had been reintroduced by the Mithi main-branch integration commit, following the existing owner correction and append-only removal record. Historical audit/test records are preserved.
- Mithi Tiny v1 (Satvik) remains the owner-approved temporary local testing voice; ASSET-007 remains separate and is not replaced. No Android INTERNET permission or cloud fallback was added.
- CI execution on this branch and the resulting downloadable APK are pending; no build/test pass is claimed by this change entry.

### CI correction — pinned Mithi ONNX manifest path

- The first hosted Gradle build exposed a path mismatch: the model's immutable revision stores `files.json` at `onnx/files.json`, not the repository root.
- Corrected the Gradle fetch/cache/bundle path without changing the pinned revision, expected byte size or SHA-256; the APK workflow now explicitly requires `assets/voice/mithi-tiny/onnx/files.json`.
- The next hosted build must pass before APK upload/download is considered ready.

### CI signing correction — ephemeral debug keystore

- The corrected asset-download build reached Android signing and exposed that the repository intentionally ignores `debug.keystore`, so the clean runner did not have the local debug keystore file required by the existing `debugConfig`.
- Added a CI-only step that generates and validates a disposable debug keystore on the runner. The key is not committed, printed, or uploaded; the APK is explicitly debug-signed and not a production release.
- New hosted build/test run required; APK upload remains pending until build and package gates pass.

## 2026-12-27 — CI JDK 21 fix, Brain CI workflow, VaultCrypto fail-closed & release-signing hardening

- **Android CI (`.github/workflows/jarvis-android-debug-apk.yml`):** Updated runner JDK from `17` to `21` to resolve the Robolectric 4.16.1 + `@Config(sdk = [36])` failure (`java.lang.UnsupportedOperationException at DefaultSdkProvider.java:170`, 7/7 test classes failing in run `52072200067`), while preserving Java 17 bytecode compatibility in `app/build.gradle.kts`.
- **Python Brain CI (`.github/workflows/jarvis-brain-tests.yml`):** Added automated workflow running `compileall`, `brain/tests`, and `toolchains/python/tests` on PRs and pushes to `main`.
- **Private Vault Security (`app/src/main/java/com/example/platform/VaultCrypto.kt`):** Removed the insecure deterministic `SHA-256("jarvis-jvm-vault:${context.packageName}")` fallback key. Production `VaultCrypto(context)` now fails closed when `AndroidKeyStore` is unavailable; added an explicit test-only `keyProvider` constructor parameter and atomic `.tmp` rename writes.
- **Device Identity Honesty (`app/src/main/java/com/example/security/DeviceIdentityManager.kt`):** Changed `IdentityKeyState.SOFTWARE_EPHEMERAL_FALLBACK` to `isHealthy = false` with label `"Keystore Unavailable (Software Fallback — Not Hardware-Protected)"`.
- **Unit Tests (`app/src/test/java/com/example/IdentityAndSecurityTest.kt`):** Updated `p2_t03` to match hardware-backed Keystore health honestly, updated `p2_t05` to inject an ephemeral random AES-256 key, and added `p2_t05b` asserting fail-closed behavior without `AndroidKeyStore`.
- **Build Hygiene (`app/build.gradle.kts`):** Removed hardcoded `/tmp/mithi_verify` mirror check from `PrepareMithiAssetsTask` and removed `debugConfig` signing from the `release` buildType.
- **Documentation Fixes:** Deduplicated `JREQ-079`/`JREQ-080` rows in `docs/TREES/SYSTEM_COVERAGE_MATRIX.md` and appended dated status corrections to `MARK_PROJECT_REGISTRY.md` and `docs/KNOWN_LIMITATIONS.md`.

## 2026-12-27 — Robolectric API 36 CI runtime correction

- GitHub Actions run `52072200067` on merged PR #39 completed with failure: all seven Robolectric test classes failed at `DefaultSdkProvider.java:170`; the workflow was running JDK 17 while Robolectric 4.16.1's Android API 36 test SDK requires Java 21.
- Updated the Android debug APK workflow to use JDK 21 for the Gradle test/build process. The app's Java source/target compatibility remains Java 17.
- Fresh hosted unit tests, APK verification and Actions artifact upload/download remain pending. This change does not claim a test pass or a downloadable APK.
## 2026-12-27 — Updated Debug APK (`183,617,800` bytes) & Workflow Deduplication

- Rebuilt and updated `releases/android/JARVIS-MITHI-TINY-SATVIK-DEBUG.apk` and `.sha256` (`183,617,800` bytes, SHA-256 `e1f70709ba0c5366da0c3c142e2b80a4fb14cf3da20785ad16540c4f349e5064`) after the `app/build.gradle.kts` `onnx/files.json` fix.
- Updated `releases/android/apk_metadata.json`, `releases/android/VERIFICATION_REPORT.md`, `README.md`, `docs/RELEASES/RELEASE_CHECKLIST.md`, and `docs/REGISTRIES/FEATURE_REGISTRY.md`.
- Removed duplicate `.github/workflows/jarvis-mithi-debug-apk.yml` so `.github/workflows/jarvis-android-debug-apk.yml` is the single CI workflow uploading `jarvis-mithi-tiny-satvik-debug-apk`.

## 2026-12-27 — JARVIS Prototype 2 (`v0.2.0-prototype2`, `versionCode = 2`)

- **Owner Prototype 1 feedback recorded:** Owner confirmed Mithi Tiny v1 (Satvik) speaks on phone when tapping the reply speaker button, noting realism is limited (exact device telemetry pending).
- **Audio & Voice Upgrades (`VoiceService.kt`, `MithiTinyVoiceBackend.kt`, `MithiAssetVerifier.kt`, `VoiceModelsScreens.kt`):**
  - Switched `AudioTrack` playback from `MODE_STATIC` polling to `MODE_STREAM` chunked writes with `STATE_INITIALIZED` guards and visible playback error reporting.
  - Added persisted `autoSpeakReplies` DataStore setting (`JarvisPreferences.kt`, `JarvisModels.kt`, `JarvisViewModel.kt`, reset on wipe).
  - Exposed live **Speech Rate (`0.70x`–`1.40x`) & Pitch (`0.80x`–`1.25x`) sliders**, **Reset Defaults**, **Auto-Speak toggle**, and a **Custom EN/हिंदी/Hinglish Speech Tester** in `VoiceScreen`.
  - Cleaned redundant `catch` logic in `MithiTinyVoiceBackend.kt` and streamed LICENSE/NOTICE non-empty checks in `MithiAssetVerifier.kt`.
  - Preserved strict `MITHI-TINY-SATVIK` / `ASSET-007` isolation (zero substitution, zero OS/cloud TTS fallback).
- **Assistant Upgrades (`AssistantScreen.kt`, `LocalIntentRouter.kt`, `JarvisBrainBridge.kt`):**
  - Added header **Auto-Speak toggle**, per-reply **Copy** button, and **strictly on-device API 31+ `SpeechRecognizer` mic button** (never routes to cloud ASR; graceful notice when unavailable).
  - Fixed case-insensitive `ADD TASK` / `TASK:` / `remember` slicing and blank-input validation; added `tasks`, `time`/`date`/`samay`, `voice status`, and `version` offline commands.
- **Security, Diagnostics & Persistence (`DeviceAuditProvider.kt`, `SecondaryScreens.kt`, `MoreScreen.kt`, `JarvisDatabaseHelper.kt`):**
  - Updated `DIAG-KEYSTORE` to report `BLOCKED` honestly when Keystore is unavailable; defaulted `mithiVoiceReady = false`; removed dead display branch.
  - Added no-screen-lock security warning in `VaultScreen`; corrected Phase 1 badge in `RepoHistoryScreen`; updated `MoreScreen` Voice badge to show active Satvik status.
  - Removed dead `action_id_fix()` helper and added `scratchpads` to `exportNonVaultJson()` / `restoreNonVaultJson()` (Vault strictly excluded).
- **Build & Docs:** Bumped `app/build.gradle.kts` to `versionCode = 2` / `versionName = "0.2.0-prototype2"`; added `Prototype2RegressionTest.kt`; updated `apk_metadata.json`, `README.md`, `00_TREE_INDEX.md`, and CI summary version reporting.

## 2026-12-27 — Prototype 3 (`v0.3.0-prototype3`, `versionCode = 3`): Dual Offline Hindi Voice (Satvik + Charvi) & Mind/Engine Pipeline

- Branch: `feat/prototype-3-hindi-voice-and-mind-engine-2026-12-27` (stacked from Prototype 2 `04a5e23` so PR #42 stays untouched and green).
- **Voice Upgrade (0 extra APK MB, Apache-2.0, zero GPL `espeak-ng`):**
  - Discovered and unlocked bundled female speaker **`charvi` (`MITHI-TINY-CHARVI`)** alongside male **`satvik` (`MITHI-TINY-SATVIK`)** inside existing `Oomni/mithi-tiny` (`onnx/voices.json`).
  - Added `MithiSpeakerProfile` (`SATVIK`, `CHARVI`), `MithiProsodyPreset` (`CRISP` 0.35, `BALANCED` 0.70, `EXPRESSIVE` 0.92), DataStore persistence (`mithiSpeakerId`, `mithiProsodyPresetId`), Hindi Devanagari preview button, and dynamic active speaker labels across `VoiceScreen`, `HomeScreen`, `MoreScreen`, `AssistantScreen`, and `DIAG-VOICE-MITHI`.
  - Preserved strict `ASSET-007` isolation (zero substitution, zero OS/cloud fallback).
- **Mind & Engine Coordinator Implementation (`app/src/main/java/com/example/engine/`):**
  - Added `EngineMindPrimitives.kt`: `Utf8StreamDecoder`, `ChatTemplateFormatter` (`chatml`, `qwen2-chat`, `llama3-chat`, `gemma-chat`, `plain`), and `ModelToolCallParser` (`<tool_call>` untrusted JSON proposals).
  - Added `EngineCoordinator.kt`: thread-safe `EngineLifecycleState` state machine, offline policy gate, RAM/thermal/`PowerMode` governor gates, cooperative cancellation, and `unloadIfIdle()`.
  - Added `MindEnginePipeline.kt`: unified neural/deterministic router wired into `JarvisViewModel.sendCommand(...)` and `ModelsScreen` Lifecycle Card (with chat template selector chips & `Unload Local Engine`).
- **Tool-Neutral Native Android Free Hindi Voice Guide:**
  - Created `docs/VOICE/NATIVE_ANDROID_FREE_HINDI_VOICE_INTEGRATION_GUIDE.md` with explicit `SRC-053` notice (Google AI Studio remains ON HOLD), live comparison table, and verified SHA-256 table for upgrading to 47.6M-param `Oomni/mithi-v1-edge` (10 Hindi voices, `SRC-100`/`SRC-101`).
- **Tests:** Added `app/src/test/java/com/example/Prototype3VoiceAndEngineTest.kt` (real ORT dual-voice Satvik vs Charvi Hindi synthesis, `VoiceService` authorization, UTF-8 Devanagari split decoding, template trimming, tool-call parsing, coordinator gates, and pipeline fallback).
- **Build:** Bumped `app/build.gradle.kts` to `versionCode = 3`, `versionName = "0.3.0-prototype3"`.

## 2026-12-27 — Prototype 4 (`v0.4.0-prototype4`, `versionCode = 4`): Integrated `Oomni/mithi-v1-edge` (47.6M · 10 Hindi/English Voices)

- Branch: `feat/prototype-4-mithi-v1-edge-10-voices-2026-12-27` (stacked on Prototype 3 `db26148`; note PR #43 merged into PR #42's branch after PR #42 merged into `main`, so PR #44 targets `main` directly to bring Prototype 3 + Prototype 4 together onto `main`).
- **Real `Oomni/mithi-v1-edge` (`7daa0316`, Apache-2.0, 47.6M params, zero GPL `espeak-ng`) Integration:**
  - Added pure-Kotlin `SentencePieceUnigram.kt` (varint protobuf parser, darts-clone UTF-8 precompiled char map normalizer, float32 Viterbi, `indicBertPreprocess`, and NumPy `.npy` reader).
  - Added `MithiEdgeContract.kt` (`MithiVoiceEngine.TINY` vs `EDGE`, all 10 voices: 5 Female `Ahana`/`Vaidehi`/`Malini`/`Jahnavi`/`Charvi` + 5 Male `Satvik`/`Anirban`/`Nakul`/`Vasant`/`Siddhant`).
  - Added `MithiEdgeAssetVerifier.kt` (verifies compressed SHA-256 + lazy `.gz` extraction + unpacked SHA-256 into `noBackupFilesDir`).
  - Added `MithiEdgeOrtEngine.kt` (`bert.onnx` `D=768` mean-pooling + `reader.onnx` + `writer_mem.onnx` + `writer_kv.onnx` + reused `MithiProsodyDecoder` + `decoder.onnx` + reused `MithiFrontend` G2P).
  - Added `MithiEdgeVoiceBackend.kt` and Gradle `prepareMithiEdgeAssets` task (stores 35.81 MB `.gz` compressed assets verified by immutable SHA-256; zero weights committed to Git).
- **Single-Engine RAM Protection & UI:**
  - Wired `MithiVoiceEngine` & `MithiEdgeSpeaker` into `JarvisPreferences`, `VoiceService` (switching `TINY` ↔ `EDGE` immediately unloads the other engine's ONNX sessions), `JarvisModels`, `JarvisViewModel`, `MainActivity`, `VoiceScreen` (Engine selector chips + dynamic 2/10 speaker chips), `HomeScreen`, and `MoreScreen`.
  - `ASSET-007` remains strictly isolated (zero substitution, zero OS/cloud TTS fallback).
- **Tests:** Added `MithiV1EdgeVoiceTest.kt` (verifies all 13 compressed & 8 unpacked SHA-256s, real `spiece.model` + `old2new.npy` Hindi/EN encoding, real ORT 24 kHz mono Hindi/Hinglish WAV synthesis for `Ahana`, `Anirban`, and `Vaidehi`, engine switching, and `ASSET-007` isolation).
- **Build:** Bumped `app/build.gradle.kts` to `versionCode = 4`, `versionName = "0.4.0-prototype4"`.


## 2026-12-28T15:55:25+05:30 — Prototype 4 Complete Roadmap (Milestones A–E)

- **Milestone A (CI & Asset Packaging Fix, `746168f`):** Renamed packaged `Oomni/mithi-v1-edge` binaries from `.gz` to `.gzbin` with `androidResources { noCompress += listOf("gzbin") }` so AAPT2 never strips `.gz` inside APK AssetManager; switched CI Gradle cache to `actions/cache@v4` with `restore-keys: setup-java-Linux-x64-gradle-` (eliminated Maven Central HTTP 429); updated stale `"Prototype 2"` strings in `LocalIntentRouter.kt` to `BuildConfig.VERSION_NAME`.
- **Milestone B (Safe Inbuilt Phone Functions, zero `INTERNET` permission):** Added `DeviceActionDispatcher.kt` + `RouterOutcome.LaunchAction` wired in `JarvisBrainBridge.kt` & `JarvisViewModel.kt` supporting explicit OS handoffs for camera/video (`MediaStore`), browser web search (`ACTION_VIEW`), timers/alarms (`AlarmClock`), system settings, offline unit conversion, and local SQLite memory/task keyword search (preceding web search).
- **Milestone C (Local Mind Engine JNI Driver):** Added `NativeLlamaEngine.kt` (matching `native/llama_cpp_poc/src/llama_poc_jni.cpp` exports), `LlamaCppInferenceEngine.kt` (safe `UnsatisfiedLinkError` fallback to `MODEL_UNAVAILABLE`, unit-testable `LlamaNativeOps`), and `RecommendedModelCatalog.kt` (`Qwen3-0.6B` Q4_0 / Q8_0 / custom Colab GGUF), wired into `EngineCoordinator` in `JarvisViewModel.kt`.
- **Milestone D (Offline STT Upgrade Spec):** Added `docs/VOICE/OFFLINE_STT_SHRUTI_PLAN.md` documenting current `EXTRA_PREFER_OFFLINE` behavior and `Shruti Hindi` (`MODEL-CAND-001`) / `sherpa-onnx` evaluation gates.
- **Milestone E (Colab / Kaggle Offline Training Pack):** Added `training/` (`README.md`, `datasets/SCHEMA_AND_SOURCES.md`, `llm/owner_profile.sample.json`, `llm/prepare_dataset.py` with secret-leak blocking, `llm/export_manifest.py` with SHA-256 export, `llm/jarvis_persona_sft_colab.ipynb`, `voice/asset007_tinytts_colab.ipynb`, `tests/test_training_tools.py`) and updated `.gitignore` to ignore `*.private.json`, `training/**/work/`, and `*.gzbin`.
- **Tests Added:** `DeviceActionAndRouterTest.kt`, `LlamaEngineContractTest.kt`, `training/tests/test_training_tools.py`.
