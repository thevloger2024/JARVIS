# Phase 1 Implementation Work Package — Python Mind + Local AI Engine

**ID:** J37-PHASE-1-WORK-PACKAGE | **Status:** Instructions only / NOT IMPLEMENTED  
**Phase:** 1 of exactly three | **Canonical tests:** P1-T01–P1-T50 in [the master plan](THREE_PHASE_MASTER_PLAN.md).

> Tool-neutral engineering instructions for an authorized developer. Not a Google AI Studio prompt or access workflow. The ON HOLD decision under SRC-053 remains unchanged.

## Before implementation
Read AGENTS.md, PROJECT_RULES.md, MARK_PROJECT_REGISTRY.md, README.md, docs/AI_AGENT_START_HERE.md, master plan, requirements register, architecture, tree index, coverage matrix, AI brain/storage tree, on-device research, model/tool/dependency registries and current append-only logs. Verify live Git/PR state and work only on a JARVIS feature branch.

## Objective
Build the project-owned Python JARVIS Mind and runtime-neutral contracts for local inference. Keep the architecture separate: Kotlin host → typed bridge → Python brain → context/memory + policy → local model adapter → typed tool broker → approved adapter. Python is not the foundation model, model weights, Android host or A-07 coding-agent subsystem.

## Non-negotiable boundaries
- Implement Phase 1 only; do not start Phase 2/3 or add a fourth phase.
- Preserve all owner requirements and feature scope; no silent reduction or deferral.
- No hosted LLM/Gemini inference, Firebase AI Logic, remote inference or silent cloud fallback. Missing/failed models must produce truthful unavailable/error states.
- LiteRT-LM and llama.cpp remain candidates only. Do not install/select without exact source, version, license, ABI, security, resource and approval evidence.
- CPU is the baseline. GPU/NPU support must be proved on the exact device.
- Do not assume the described 4 GB MediaTek phone is the POCO M6 5G until audited. Do not assume RAM headroom, SD capacity, model size or speed.
- Model output is untrusted data, never execution authority. No arbitrary shell, unrestricted filesystem, credentials, Vault, unrestricted network or Android permission control.
- Memory and verified experience improve retrieval; no automatic fine-tuning on private conversations, code, voice or repository data.
- Never commit secrets, private data, raw audio, biometric templates, model weights, keys or signing credentials.

## Required source layout
Core Python Mind belongs in `brain/jarvis_brain/`, not `toolchains/python/`:
- `brain/pyproject.toml`, `brain/README.md`: package metadata and reproducible setup.
- `input/`: typed request schema, validation and Unicode-safe normalization.
- `language/`: Hindi, English and Hinglish routing; preserve original text.
- `context/`: bounded, relevance- and permission-filtered context.
- `planning/`: deterministic intent, bounded task graph, retry ceiling, checkpoints and cancellation.
- `policy/`: risk levels, permissions, approvals and deny-by-default decisions.
- `models/`: runtime-neutral manifest/engine interfaces, integrity and lifecycle.
- `tools/`: allowlisted typed tool registry, argument validator and broker.
- `memory/`: source-linked admission, retrieval, retention and deletion.
- `learning/`: evidence-reviewed experience ledger, not weight training.
- `output/`: response validation, uncertainty and truthful states.
- `diagnostics/`: typed failures, health and recovery requests.
- `brain/tests/unit/`, `contract/`, `integration/`: separate test suites.

Prefer the Python standard library initially. Any extra dependency requires exact provenance/version/license/resource review and approval. Do not install packages because they merely appear in a plan.

## Implementation sequence
1. Define typed domain objects, package metadata and stable public interfaces.
2. Implement request validation and mixed Hindi/English/Hinglish preservation without losing original input.
3. Route only known deterministic local intents; unknown intents must not invent tools.
4. Add bounded planning, retries, timeout, cancellation, deterministic checkpoints and compatible resume.
5. Implement policy evaluator and typed tool broker. Reject unknown IDs/invalid arguments; high-risk actions require platform-level explicit approval.
6. Define model manifest, format/tokenizer/template compatibility, checksum, resource estimate, actual-backend reporting, load/unload, streaming, timeout and typed failure contracts.
7. Add memory provenance, purpose, confidence, date, retention and privacy class. Deletion removes derived index references.
8. Admit experience lessons only with reproducible evidence and linked tests/tool version. Unverified guesses are not lessons.
9. Add redacted diagnostics; distinguish missing model, hash failure, unsupported format, backend unavailable, timeout, cancellation and policy denial.
10. Build fake-model/fake-tool tests so contracts run without model downloads.
11. Benchmark runtime candidates only after contracts are stable. Record exact device/OS/ABI, runtime/model hash/license, backend, load time, first-token latency, throughput, memory, battery and thermal results.
12. If a model/device pair fails, mark it BLOCKED. Never use hosted inference to pass.

## Security and correctness
Model output must be parsed and validated, never executed. Reject path traversal, shell commands, unknown tools, malformed arguments and permission escalation. Network inference is denied. Context is bounded and permission-filtered. Logs exclude private context. Corrections retain provenance/review state. Memory deletion removes derived references. Experience records do not change weights. Retry/time/resource budgets are enforced.

## Acceptance gate
Complete unchanged P1-T01–P1-T50; do not renumber, merge or omit cases. Each test needs command, environment, expected/actual result and evidence. Phase 1 is not complete until package/unit/contract/integration tests pass, all 50 P1 cases have evidence, approved local inference runs offline on the measured target, resource/thermal evidence exists, tools are policy-checked, cancellation/recovery work and network-block testing proves no remote fallback. A failed model/device pair is BLOCKED.

All P1 tests remain NOT RUN until actually executed. This document changes no test status.

## Required change report
Record changed paths/JREQ IDs; dependency/source/license evidence; commands/environment; each P1 result/evidence; model/runtime benchmark or blocker; privacy/security review; unresolved risks; and changelog, change-audit, testing-history and session-log updates. Do not advance to Phase 2 automatically.

## References
[Master plan](THREE_PHASE_MASTER_PLAN.md) · [AI brain/storage tree](../TREES/AI_BRAIN_ENGINE_STORAGE_TREE.md) · [On-device research](../RESEARCH/ON_DEVICE_AI_ENGINE_SD_CARD_VOICE_RESEARCH.md) · [Model registry](../REGISTRIES/AI_MODEL_REGISTRY.md) · [Testing strategy](../TESTING/TEST_STRATEGY.md)

---

## Phase 1 Work Package Progress — 2026-12-25 (UTC)

- **Implemented & Tested (pure Python 3.11 stdlib contract scope):** `input/`, `language/` (incl. `entities.py` & `route_with_context`), `context/` (incl. `PrivacyClass`, `redact_bundle`, `ContextStore`), `planning/`, `policy/` (incl. `PolicyAuditRecord` & escalation denial), `models/` (contracts, `UnavailableModelAdapter`, `FakeContractModelAdapter` + `ResourceMetrics`), `agents/`, `tools/` (incl. timeout, cancellation, output schema, `ToolAuditRecord`), `memory/` (incl. `PrivacyClass`, SQLite migration guard, SHA-256 local JSON export/import, index rebuild/invalidation), `knowledge/`, `learning/` (incl. full `LessonRecord` metadata & supersession), `output/`, and `diagnostics/` (incl. `ResourceMetrics` & corrupt-model recovery request).
- **Automated Evidence:** `python3 -m compileall -q brain/jarvis_brain brain/tests && python3 -m unittest discover -s brain/tests -q` → **`Ran 67 tests in 0.369s — OK`** ([audit](../PHASE_1/PHASE_1_ARCHITECTURE_AND_AUDIT.md)).
- **Container Micro-Benchmark (NOT device):** `init_ms=1.536`, `handle_100_ms=152.530`, `avg_ms=1.525`, `cur_kb=220.6`, `peak_kb=229.6`.
- **Still BLOCKED / NOT RUN:** Real LLM weights, native runtime binding (`LiteRT-LM` / `llama.cpp`), physical 4 GB MediaTek / POCO M6 5G benchmarks, and Git branch/PR (`feature/phase-1-python-jarvis-brain` → `main`). Exit gate: **INCOMPLETE**.


## Phase 1 Runtime Blueprint Review — 2026-12-25

- Maintainer review: [REAL_INFERENCE_RUNTIME_RESEARCH_REVIEW.md](../PHASE_1/REAL_INFERENCE_RUNTIME_RESEARCH_REVIEW.md).
- Live Gradle baseline: AGP 9.1.1, Kotlin 2.2.10, Gradle 9.3.1, minSdk 24. Chaquopy 17.2 is a compatible documented candidate for the AGP/API range but is not integrated or built.
- llama.cpp remains the conditional CPU/arm64 PoC candidate. Its current upstream Android example uses API 28; preserve app minSdk 24 until an API-24 build is actually tested or a separately approved feature-level compatibility decision is recorded.
- LiteRT-LM remains secondary; Kotlin metadata and exact AAR compatibility must be checked against the current Kotlin 2.2.10 project.
- Qwen3-0.6B GGUF remains MODEL-CAND-006 / candidate-only. No exact artifact revision/hash is approved, and no model has been downloaded or installed.
- No code, Gradle configuration, manifest permission, dependency, model or runtime changed in this review. No tests/builds/benchmarks ran; Phase 1 exit gate remains INCOMPLETE.


## Native runtime proof-of-build checkpoint — 2026-12-25

- G1/G2 work is isolated in branch poc/llama-cpp-android-api24-2026-12-25 and documented in [LLAMA_CPP_API24_POC.md](../PHASE_1/LLAMA_CPP_API24_POC.md).
- Exact llama.cpp source, NDK r30, CMake 3.22.1, API24 and arm64-v8a are pinned. A CMake FetchContent project, compile/link-only JNI probe and PR workflow have been added under native/llama_cpp_poc/.
- This is not application integration: app Gradle files, manifest, minSdk, ABIs, Kotlin sources and the Python brain are untouched.
- G2 remains NOT RUN until the PR workflow provides actual configure/build/ELF evidence. G1 transitive SBOM/license review is still incomplete. G3/G4 Python embedding and bridge work must wait for G1/G2 results.
- No model weights, tokenizer, model asset, inference call, network permission, hosted fallback or production runtime selection was added.


## Superseding G2 native build evidence — 2026-12-25

- G2 (llama.cpp CPU + JNI compile/link at Android API24 / arm64-v8a) is now **PASS** based on GitHub Actions run 51749129194. The pinned source configured, 80/80 Ninja actions completed, both native shared libraries linked and ELF64/AArch64 assertions passed.
- Exact CI/build details, ELF digest and limitations: [LLAMA_CPP_API24_POC.md](../PHASE_1/LLAMA_CPP_API24_POC.md).
- G1 remains PARTIAL while transitive/vendor license and SBOM review is outstanding. G3 Chaquopy embedding and G4 typed bridge remain not started. G5 approved model and G8 physical target remain blocked.
- This success does not mean Android app packaging, real phone loading, model inference or Phase 1 exit acceptance is complete. Do not mark P1-T01–P1-T50 as passed based on this CI workflow.
## Native inference source checkpoint — 2026-12-25

- The isolated `native/llama_cpp_poc/` target now contains JNI source for GGUF model loading, CPU context creation, prompt tokenization/evaluation, sampling/token decoding, cooperative cancellation and unload.
- A Kotlin reference wrapper and a native bridge contract are included under `native/llama_cpp_poc/kotlin/` and `docs/PHASE_1/NATIVE_INFERENCE_BRIDGE.md`.
- This does not start Phase 2: no app Gradle/CMake integration, Android source-set addition, manifest permission, minSdk change, Python embedding, Chaquopy dependency or APK packaging is performed.
- Model integrity must be verified by the existing Python manifest contract before native load. No model weights are approved or present.
- The previous CI run failed at the license-acceptance shell pipeline, before CMake configure/compile. The pipeline is corrected in this branch; the corrected workflow must still run.
- Phase 1 remains INCOMPLETE. Native compile, model execution, streaming bridge, G3/G4 Python embedding/DTO bridge, runtime/model approval, physical-device resource tests and P1 acceptance evidence remain outstanding.


## Superseding native G2 evidence after PR #17 — 2026-12-25

- PR #17 added the JNI GGUF load/generate/cancel/unload source and Kotlin reference wrapper under `native/llama_cpp_poc/`.
- Its CI run 51750341580 passed API24 / arm64-v8a compile/link and ELF64/AArch64 verification; `llvm-nm` confirmed all four JNI exports. Exact checksum and artifact are recorded in [LLAMA_CPP_API24_POC.md](../PHASE_1/LLAMA_CPP_API24_POC.md).
- This supersedes earlier notes saying native compile/link was pending. It does not mean the model has loaded or generated a response: no model weights are approved/available, no app/Gradle integration exists, and no handset test has been run.
- G1 transitive SBOM/license review remains PARTIAL; G3 Python/Chaquopy embedding, G4 typed bridge/streaming tests, owner-approved model selection and physical-device validation remain outstanding.


## Superseding PR #17 JNI build checkpoint — 2026-12-25

- PR #17 expanded the isolated JNI PoC to include GGUF load, CPU context, prompt tokenization/evaluation, sampler/token decode, cooperative cancellation and unload. The Kotlin wrapper is under `native/llama_cpp_poc/kotlin/`, not an Android app source set.
- Run 51750341580 passed API24 / arm64-v8a native compile/link, ELF64/AArch64 verification and JNI symbol checks for `nativeLoad`, `nativeGenerate`, `nativeCancel` and `nativeUnload`.
- This supersedes older pending native compile notes. It does **not** verify app packaging, JNI runtime load, model load, actual prompt response, Python bridge, streaming, Hindi/Hinglish quality or phone resource use.
- No model artifact approved or downloaded. The host-side model manifest/license/SHA validation and SAF-to-absolute-path staging remain unwired. G1 supply-chain review, G3 Chaquopy embedding, G4 typed bridge and device/Phase 1 acceptance remain outstanding.


## G3 execution attempt — blocked before repository inspection (2026-12-25)

An owner-supplied coding-agent report states that its execution chat had no checkout, Python 3.11+, JDK/Gradle/Android SDK, emulator or physical device. According to that report:
- No repository source, Gradle file, manifest, Python source, JNI source or governance file was inspected by that execution agent.
- No source, tests or governance files were changed (0 files).
- Python compileall/unittest, Gradle assemble/unit/lint, Chaquopy packaging/runtime smoke and physical-device checks were NOT RUN. Zero PASS results were claimed.
- The report's environment blocked its own Step 1; it did not demonstrate a Chaquopy compatibility failure or a JARVIS source defect.

Maintainer follow-up on current GitHub `main` (`ff922de0f6fee19dbea53483e300b556b211d915`) confirmed that remote repository source is readable through the connected GitHub integration. This does not provide a local Android build runner or physical handset. The official Chaquopy/AGP version-range preflight is recorded in [Python Android Runtime Integration](../CODING/PYTHON_ANDROID_RUNTIME_INTEGRATION.md); actual build/runtime verification remains open.

**Next required environment gate:** use a repository-connected coding environment with the exact current checkout and a real JDK 17 / Gradle wrapper 9.3.1 / Android SDK 36 build runner / Python build-host matching the selected Chaquopy Python version. Run current Python tests before any edit. Resolve the Python 3.11 (32-bit + 64-bit) versus Python 3.13 (64-bit only) ABI scope before setting `abiFilters`. Keep `minSdk 24`, no INTERNET permission, and canonical source under `brain/jarvis_brain/`. Do not claim device verification without an actual device run.
