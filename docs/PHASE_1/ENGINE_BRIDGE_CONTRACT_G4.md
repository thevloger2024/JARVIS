# Phase 1 — Local AI Engine & Kotlin↔Python Bridge Contract (Gate G4)

**Date:** 2026-12-25 (Asia/Kolkata)  
**Author / Contributor:** Gemini  
**Branch:** `feat/ai-engine-bridge-g4-gemini-2026-12-25`  
**Base `main` SHA:** `27263eeea6fd777119b7e0c147722c6da86858af`  
**Scope:** Python bridge DTOs, UTF-8 stream decoding, prompt formatting/budgeting, untrusted tool-call parsing, native-driver lifecycle façade, Kotlin host-side DTO/interface/JSON dispatcher contracts, and contract tests. This is a scaffold; it does not connect Kotlin to Python via Chaquopy or provide a concrete native inference driver.
**Status:** PARTIALLY IMPLEMENTED — contract/scaffold code is present. Python `compileall` passed; 17/18 engine test cases were executed in an isolated harness and passed. The live `Brain`/`ModelManager` integration case and full `tests.run_report` were NOT RUN. Kotlin/Gradle build, native model loading, real inference and device tests remain NOT RUN; Phase 1 exit gate remains INCOMPLETE.

## Non-overlap & workflow safety guarantee

- Zero changes to `.github/workflows/jarvis-llama-cpp-api24-poc.yml`, `native/llama_cpp_poc/**`, or `docs/PHASE_1/LLAMA_CPP_API24_POC.md` (Gate G1/G2 workflow remains untouched).
- Zero changes to `app/build.gradle.kts`, `settings.gradle.kts`, `gradle/libs.versions.toml`, `app/src/main/AndroidManifest.xml`, `minSdk` (preserved at 24), or any existing Kotlin UI/platform file.
- Zero external Python dependencies added (`brain/jarvis_brain/engine/` uses Python 3.11 stdlib only).
- No model weights downloaded or committed; no `INTERNET` permission or hosted inference fallback added.

## Files added

1. `brain/jarvis_brain/engine/__init__.py` — Public exports for the full Local AI Engine stack.
2. `brain/jarvis_brain/engine/dto.py` — Versioned (`1.0.0`), JSON-serializable, validated bridge DTOs.
3. `brain/jarvis_brain/engine/utf8_stream.py` — Incremental UTF-8 byte-stream decoder (`Utf8StreamDecoder`) preserving split multi-byte Devanagari/Hindi/Hinglish/emoji sequences.
4. `brain/jarvis_brain/engine/templates.py` — Deterministic `ChatTemplateFormatter` (`chatml`, `qwen2-chat`, `llama3-chat`, `gemma-chat`, `plain`) with conservative KV-cache token budget trimming.
5. `brain/jarvis_brain/engine/tool_parser.py` — Untrusted model output parser (`parse_model_output`) extracting structured `<tool_call>` JSON proposals with strict schema/size limits and zero execution authority.
6. `brain/jarvis_brain/engine/bridge.py` — Thread-safe `LocalEngineBridge`, `NativeHostDriver` protocol, honest `UnavailableHostDriver` default, and `LocalModelEngineAdapter`.
7. `brain/jarvis_brain/engine/runtime.py` — High-level `LocalAIEngine` facade combining bridge, templates, tool parsing, JSON boundary entrypoints, and power-first idle unload.
8. `brain/tests/engine/__init__.py`, `test_engine_bridge.py`, `test_engine_runtime.py` — 18 automated unit, contract, UTF-8, cancellation, timeout, concurrency, offline, template, tool-parser, idle-unload, and static security tests.
9. `app/src/main/java/com/example/engine/EngineBridgeContracts.kt` — Matching Kotlin `@Serializable` DTOs aligned 1-to-1 with `dto.py`.
10. `app/src/main/java/com/example/engine/LocalInferenceEngine.kt` — Runtime-neutral Kotlin `LocalInferenceEngine` interface and honest `UnavailableLocalInferenceEngine` default.
11. `app/src/main/java/com/example/engine/JsonEngineBridgeDispatcher.kt` — Off-main-thread (`Dispatchers.Default`) Kotlin JSON bridge dispatcher with typed error handling.

## Traceability

- **Requirement IDs:** `JREQ-004`, `JREQ-005`, `JREQ-018`, `JREQ-019`, `JREQ-024`, `JREQ-025`, `JREQ-029`, `JREQ-042`, `JREQ-069`, `JREQ-070`, `JREQ-077`, `JREQ-078`.
- **Gate alignment:** `docs/PHASE_1/REAL_INFERENCE_RUNTIME_RESEARCH_REVIEW.md` (Section 3 & Section 5, Gate G4).

## Verification evidence

- **Python syntax:** `python3 -m compileall -q brain/jarvis_brain/engine brain/tests/engine` → PASS (Linux x86_64, Python 3.13.5).
- **Isolated engine tests:** 17/17 executed unit/contract tests PASS. The single `test_integration_with_jarvis_brain_offline_only` case was excluded because the live `Brain`/`ModelManager` package was not materialized; lightweight stubs were used only to import the remaining isolated test modules. This does not verify production integration.
- **Added regression assertions:** native-driver stream serialization under concurrent callers; oversized latest chat turn is rejected instead of exceeding the prompt budget.
- **NOT RUN:** repository `python -m tests.run_report` / canonical P1 suite, Android Gradle build, Kotlin compilation, Chaquopy embedding, JNI runtime loading, real model inference, or physical POCO M6 5G benchmarks.

## Rollback

Revert branch `feat/ai-engine-bridge-g4-gemini-2026-12-25` or remove the new `brain/jarvis_brain/engine/`, `brain/tests/engine/`, and `app/src/main/java/com/example/engine/` directories. Existing workflows and app behavior are unaffected.

## Follow-up hardening — 2026-12-25T15:20:15+05:30

- The bounded stream producer now exits its queue-backpressure loop when the cancellation event is set. This allows unload to acquire the serialized native-driver lock after a paused consumer is cancelled.
- The concurrent-generation regression test also exercises unload while the consumer is paused and the bounded output queue has filled.
- Re-run: compileall PASS; 17/17 executed isolated unit/contract tests PASS. The live Brain/ModelManager integration test, canonical P1 runner, Kotlin/Gradle build and device tests remain NOT RUN.
