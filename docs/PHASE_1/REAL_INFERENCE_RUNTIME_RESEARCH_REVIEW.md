# Phase 1 — Real Offline Inference Runtime: Maintainer Review

**Review date:** 2026-12-25 (Asia/Kolkata; exact minute not captured)
**Repository:** thevloger2024/JARVIS
**Reviewed base:** main @ 21165182b4cdbabb326aa4efaf6743f851f8bbf4
**Review scope:** Gemini-supplied technical blueprint, live repository configuration, official runtime/Python/model documentation.
**Disposition:** DOCUMENTATION REVIEW COMPLETE; RUNTIME AND MODEL NOT APPROVED; IMPLEMENTATION / DEVICE TESTS NOT RUN.

> This review does not install dependencies, download model weights, change Android SDK policy, or claim a runtime build. It records a conditional path and the gates which must pass before native integration is approved.

## 1. Live repository baseline verified

| Item | Live main evidence | Finding |
|---|---|---|
| Android app | app/; Kotlin + Jetpack Compose; one Gradle module | Existing native Android host; preserve it. |
| Android Gradle Plugin | gradle/libs.versions.toml: 9.1.1 | Chaquopy 17.2 documents AGP 7.3–9.5 support; current AGP lies inside that published range. This is compatibility evidence, not a JARVIS build result. |
| Kotlin compiler/plugin | gradle/libs.versions.toml: 2.2.10 | LiteRT-LM AARs with Kotlin 2.4.0 metadata are not a safe drop-in for this compiler. |
| Gradle wrapper | gradle-9.3.1-bin | Verified from gradle/wrapper/gradle-wrapper.properties. |
| Android SDK levels | compileSdk 36; minSdk 24; targetSdk 36 | Preserve minSdk 24. Do not raise it to 28 based only on an upstream sample command. |
| Gradle modules | settings.gradle.kts includes only :app | No native inference module / CMake build is currently wired. |
| Chaquopy | No Chaquopy plugin or app source-set integration in current Gradle files | Candidate only; not installed or built. |
| NDK / CMake | No JARVIS NDK version or externalNativeBuild/CMake configuration pinned in the current app module | Native build toolchain remains a blocker for implementation verification. |
| Android manifest | RECORD_AUDIO and POST_NOTIFICATIONS; no INTERNET permission | Existing no-hosted-inference baseline remains intact. Do not add INTERNET for model inference. |
| Python Mind | brain/jarvis_brain/; brain/pyproject.toml requires Python >=3.11 and dependencies=[] | Pure-Python source package and runtime-neutral ModelAdapter contracts exist. |
| Model adapter | UnavailableModelAdapter and FakeContractModelAdapter | No concrete native inference adapter or real LLM is present. Fake adapter is test-only. |

## 2. Assessment of the Gemini blueprint

### Findings accepted as supported

1. llama.cpp is a reasonable conditional primary CPU PoC candidate: the official Android guide shows a CMake/NDK arm64-v8a build, with GGML_NATIVE, OpenMP, llamafile and OpenSSL disabled for its portable example. The guide's sample uses ANDROID_PLATFORM=android-28.
2. Chaquopy 17.2 is a plausible Python-host integration candidate: official docs list Python 3.10–3.15, Android Gradle Plugin 7.3–9.5 and minimum Android API 24. Its Android guide supports adding Python source from an external source directory through chaquopy.sourceSets.
3. The project’s Python package has no declared runtime dependencies. This reduces packaging risk, but a Chaquopy source-set/build proof is still required; no compatibility test has been run here.
4. Google’s published LiteRT MediaTek NeuroPilot SoC list names Dimensity 7300, 8300 and selected 9000-series chips. It does not list Dimensity 6100+. This means there is no documented LiteRT NeuroPilot support for MT6835 in that list; it does not prove that the silicon has no AI accelerator of any kind.
5. The report correctly keeps the runtime and model at candidate-only status and does not equate contract tests with actual inference.

### Corrections and cautions

1. Android API floor: llama.cpp’s published Android example targets API 28, while JARVIS currently declares minSdk 24 and its compatibility requirements must be preserved. Before changing minSdk, first attempt and test a supported API-24 native build at a pinned llama.cpp revision. If the runtime truly requires API 28, document feature-level unavailability on API 24–27 and obtain an explicit compatibility decision; do not silently raise the whole app’s minSdk.
2. LiteRT Kotlin compatibility: the current LiteRT-LM Kotlin guide explicitly says releases 0.17.0, 0.17.1, 0.18.0 and 0.18.1 carry Kotlin metadata 2.4.0 and need a Kotlin 2.3+ consuming compiler; it says 0.16.1 builds with Kotlin 2.2+. The exact metadata compatibility of the current v0.21.0 artifact must be checked from that exact artifact before any pin. Do not upgrade the project Kotlin plugin just to try LiteRT-LM.
3. Chaquopy bridge semantics: Chaquopy provides Python/Java interop and runtime embedding; the report’s specific claims about automatic GIL release, callback scheduling and token-level cancellation are not established by the cited compatibility pages. Implement explicit DTOs, worker dispatch, callback ordering, cancellation propagation and timeout tests; do not depend on assumed GIL behavior.
4. ABI strategy: Chaquopy requires explicit ABI filters. Python 3.11 supports 32-bit and 64-bit ABIs, whereas Python 3.12+ is 64-bit only. The llama.cpp Android example is arm64-v8a. Do not set the entire app to arm64-only until the target-device and compatibility strategy is approved.
5. Model quantization: the ggml-org Qwen3-0.6B-GGUF model card currently lists Q4_0 at 429 MB and Q8_0 at 805 MB. Q4_K_M in other conversion repositories is not the same as the artifact shown by this card. No Q4_K_M artifact, SHA-256 or exact immutable revision is approved by this review.
6. LiteRT legal issue: an issue titled as a takedown demand is a claimant’s allegation, not an adjudicated finding that the project license is invalid. It justifies normal license/notice review; it must not be reported as a proven legal failure.
7. RAM estimates: desktop/general-host memory estimates and generic 1.0–1.2 GB thresholds are not verified Android measurements. Do not hard-code them as device facts. Derive admission limits from the audited handset and recorded RSS/LMK/thermal tests.
8. The report’s public POCO specifications are reference information only. They do not verify the owner’s physical handset SKU, RAM, ABI, OS build or whether it matches the owner-described 4 GB MediaTek phone.

## 3. Conditional architecture to prototype

Kotlin Android host owns lifecycle, permissions, model file access and native inference memory. A JNI/C++ adapter wraps a pinned llama.cpp library. Python remains the source-of-truth orchestration Mind in brain/jarvis_brain/ and calls a typed host adapter through an explicit Chaquopy Java/Kotlin boundary. Model output returns to Python for strict validation and the existing tool policy broker; model text is never execution authority.

Do not load model weights into the Python heap. Keep model files outside Git, verify their pinned size and SHA-256 before native open, and stage an SD-card model into app-private storage if direct mmap/SAF access cannot be proven. Network inference and silent cloud fallback remain prohibited.

## 4. Canonical JREQ and Phase 1 test mapping

| Workstream | Requirements | Existing Phase 1 acceptance IDs |
|---|---|---|
| Offline local inference / no remote fallback | JREQ-004, JREQ-005, JREQ-018, JREQ-070 | P1-T02, P1-T23–P1-T25, P1-T35–P1-T37 |
| Model manifest, artifact integrity and format/template | JREQ-024, JREQ-025, JREQ-050, JREQ-070 | P1-T17–P1-T21 |
| Native backend, CPU path and safe accelerator fallback | JREQ-018, JREQ-069, JREQ-070, JREQ-078 | P1-T22–P1-T26 |
| Lazy loading, unload, memory, thermal and context budgets | JREQ-019, JREQ-042, JREQ-069, JREQ-077, JREQ-078 | P1-T27–P1-T31 |
| Streaming, timeout and recoverable runtime failure | JREQ-005, JREQ-029, JREQ-045, JREQ-069 | P1-T32–P1-T34 |
| Tool-output validation, tool permissions and private-log handling | JREQ-026, JREQ-038, JREQ-049, JREQ-050 | P1-T38–P1-T44 |
| Phase boundary and repeated deterministic regression | JREQ-068, JREQ-077 | P1-T50 |

All 78 owner requirements and all 150 phase acceptance cases remain intact. The mappings above link this review to existing IDs; they do not add, renumber or mark any test passed.

## 5. Ordered proof-of-concept gates

| Gate | Required work | Status after this review |
|---|---|---|
| G1 — repository/toolchain pin | Record full llama.cpp commit SHA, CMake/NDK versions, exact third-party tree, license and native build flags. | NOT RUN |
| G2 — preserve Android compatibility | Build/test native arm64 library at API 24 or document a separately approved API 28 feature floor without changing app minSdk. | NOT RUN |
| G3 — Python embedding spike | Add Chaquopy only on a feature branch; include brain/jarvis_brain through sourceSets; build current AGP/Kotlin project with Python 3.11 and required ABIs. | NOT RUN |
| G4 — bridge contract | Implement Kotlin-to-Python DTOs and a native adapter; test streaming order, UTF-8 boundaries, cancellation, timeout, thread safety and typed error propagation. | NOT RUN |
| G5 — approved model artifact | After owner approval, pin exact model repo revision, file, license, byte size and SHA-256; keep weights outside Git. | BLOCKED — no model approval or physical memory audit |
| G6 — native load and CPU inference | Verify artifact before load; run deterministic offline prompt tests; record load time, TTFT, tokens/sec, RSS and backend. | BLOCKED — G1–G5 |
| G7 — full regression and offline proof | Run existing Python tests plus Android unit/instrumentation tests with network disabled and no INTERNET permission. | NOT RUN |
| G8 — physical target | Audit exact POCO M6 5G SKU/SoC/RAM/API/ABI and run memory/thermal/battery/background tests. | BLOCKED — no physical-device execution in this environment |

## 6. Current blockers and decisions

- Runtime: llama.cpp CPU/arm64 is a conditional PoC candidate, not approved or installed.
- Python Android host: Chaquopy 17.2 is a compatible documented candidate for the current AGP/minSdk range, but no integration/build proof exists.
- LiteRT-LM: secondary candidate only; current Kotlin 2.2.10 makes newer AAR metadata a compatibility gate; no compiler/dependency upgrade is approved.
- Model: MODEL-CAND-006 is recorded as an unapproved Qwen3-0.6B GGUF research candidate. Installed/verified local LLM count remains zero.
- Device: physical POCO SKU, available RAM, CPU ISA, ABI, Android build and SD card remain unaudited.
- Tests: repository records 67/67 Python contract tests passing in a prior Linux/Python run. No test, Gradle build, Android emulator run or physical-device benchmark was executed during this review.
- No source code, Gradle dependency, manifest permission, app minSdk, voice asset, model file or runtime was changed.

## 7. Official sources reviewed

- llama.cpp Android build guide: https://github.com/ggml-org/llama.cpp/blob/master/docs/android.md
- llama.cpp license: https://github.com/ggml-org/llama.cpp/blob/master/LICENSE
- Chaquopy 17.2 Android/Gradle integration: https://chaquo.com/chaquopy/doc/current/android.html
- Chaquopy version summary: https://chaquo.com/chaquopy/doc/current/versions.html
- LiteRT-LM Kotlin API and Kotlin metadata note: https://github.com/google-ai-edge/LiteRT-LM/blob/main/docs/api/kotlin/getting_started.md
- LiteRT-LM releases: https://github.com/google-ai-edge/LiteRT-LM/releases
- Google AI Edge MediaTek NeuroPilot supported SoCs: https://developers.google.com/edge/litert/next/mediatek
- ggml-org Qwen3-0.6B GGUF model card: https://huggingface.co/ggml-org/Qwen3-0.6B-GGUF
- MediaTek Dimensity 6100+ specifications: https://www.mediatek.com/products/smartphones/mediatek-dimensity-6100plus

## 8. Final disposition

**Research reviewed; no runtime/model selection is finalized.** The next implementation work should start with G1–G4 on a JARVIS-only feature branch and must preserve minSdk 24 and the no-INTERNET baseline. Do not download weights or promote any candidate to approved/installed until the required license, provenance, owner approval and physical-device memory gates are complete.

Google AI Studio remains ON HOLD under SRC-053; this review creates no AI Studio access workflow or prompt.

## Gate G4 implementation status update — 2026-12-25T15:16:35+05:30

- Branch: `feat/ai-engine-bridge-g4-gemini-2026-12-25`; parent `main` SHA: `27263eeea6fd777119b7e0c147722c6da86858af`.
- **PARTIAL — contract scaffold only.** Added Python `brain/jarvis_brain/engine/` DTO/bridge/stream/template/parser/runtime façade and Kotlin `app/src/main/java/com/example/engine/` serializable DTOs, `LocalInferenceEngine` interface/unavailable default, and worker-dispatched JSON contract.
- The Python `NativeHostDriver` remains a protocol and the default driver intentionally reports unavailable. The Kotlin dispatcher is not connected to Python through Chaquopy and no concrete JNI/native adapter is wired. This does not complete the native inference or cross-language bridge acceptance gate.
- Verification: Python compileall PASS (Python 3.13.5); 17/17 isolated engine unit/contract tests PASS; one live Brain/ModelManager integration test NOT RUN. Full `tests.run_report`, Kotlin/Gradle build, JNI runtime load, actual model inference and physical POCO tests NOT RUN.
- Existing `minSdk 24`, manifest/network policy, native PoC and Actions workflows are unchanged. No model weights or hosted inference path added.
- G4 remains PARTIAL; G5–G8 remain blocked by the existing approval, toolchain, model and physical-device gates. JREQ-070 remains PLANNED / NOT VERIFIED.
