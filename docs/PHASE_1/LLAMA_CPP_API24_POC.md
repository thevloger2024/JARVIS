# Phase 1 — llama.cpp Android API-24 Native PoC

**Date:** 2026-12-25 (Asia/Kolkata)  
**Base main:** 2d0b8b2b442070e31c3b59dfdbce2f6ff8b4e1e9  
**Branch:** poc/llama-cpp-android-api24-2026-12-25  
**Scope:** Runtime research review gates G1 and G2 only.  
**Status:** SOURCE AND TOOLCHAIN PINNED; ISOLATED BUILD RECIPE / CI ADDED; BUILD NOT YET VERIFIED.

## Objective

Test the native CPU compilation path at Android API 24 and ABI arm64-v8a while leaving the shipping Android app unchanged. This is the first narrow compatibility gate before Python embedding (G3) and the Kotlin↔Python bridge contract (G4).

## Exact input pins

- llama.cpp upstream repository: https://github.com/ggml-org/llama.cpp
- Upstream release label: b13709, a GitHub **pre-release**, not a stable production release.
- Immutable commit: 4d2408eae12dd2c937c6ee5d3325f2fcbcd9b009.
- Upstream root license at this commit: MIT; transitive/vendored notice review remains pending.
- Android NDK: 30.0.16248370 (r30 LTS).
- Android SDK CMake: 3.22.1.
- Native target: Android API 24, arm64-v8a, CPU only.

See [PINNED_DEPENDENCIES.md](../../native/llama_cpp_poc/PINNED_DEPENDENCIES.md) for provenance and [native PoC README](../../native/llama_cpp_poc/README.md) for the reproducible build recipe.

## Implemented in this branch

1. Added an isolated top-level CMake project under native/llama_cpp_poc/.
2. Pinned llama.cpp to the full immutable commit SHA with CMake FetchContent; no source checkout is committed into JARVIS.
3. Disabled GGML_NATIVE, OpenMP, llamafile and OpenSSL; disabled CLI, server, examples, tests and extra app targets.
4. Added a compile/link-only JNI symbol probe using llama_backend_init(), llama_version() and llama_backend_free(). It has no model path or inference code.
5. Added a PR workflow to install the exact NDK/CMake versions, cross-compile for android-24 / arm64-v8a, inspect ELF64/AArch64 output and retain only short-lived build evidence.
6. Kept all changes outside app/, brain/, the application Gradle configuration and AndroidManifest.xml.

## Gate status

| Gate | Required evidence | Current status |
|---|---|---|
| G1 — repository/toolchain pin | Full source SHA, release channel, root license, NDK/CMake pins and build flags | PARTIALLY COMPLETE — source/tool versions recorded; transitive SBOM/license scan still pending |
| G2 — API24 native arm64 build | CMake configure, compile/link, ELF64 AArch64 verification from CI | NOT RUN — workflow added; PR CI result pending |
| G3 — Python embedding | Chaquopy 17.2, Python 3.11, brain/jarvis_brain sourceSets and clean Gradle build | NOT STARTED |
| G4 — bridge contract | Typed DTOs, worker dispatch, stream ordering, UTF-8, cancellation, timeout and thread-safety tests | NOT STARTED |
| G5 — model approval | Owner-approved immutable model artifact and hash after device audit | BLOCKED |

## Interpretation and safety constraints

- A successful G2 run proves only that the pinned native library and JNI probe cross-compile/link for API24 arm64. It does not prove runtime loading on a handset, inference, model quality, APK packaging, memory, thermal, battery, or broad device compatibility.
- An API24 failure is a diagnostic result, not permission to raise app minSdk. Preserve minSdk 24 until a separate compatibility decision is made.
- No weights/model files were downloaded. Installed/approved local LLM count remains zero.
- No INTERNET permission or hosted inference path is added.
- No runtime is selected for production, no Gradle app dependency is added, and no JNI library is packaged in the app.
- The exact target phone still requires a read-only physical audit. This CI build is not a POCO M6 5G device test.
- Exactly three project phases and the existing 150 planned acceptance tests are unchanged. No acceptance case is marked PASS by this work.

## Verification record at branch preparation

- Repository file/config review: completed for the pinned upstream CMakeLists.txt, Android guide, LICENSE, public API header and target definitions.
- Static source inspection: confirms expected JNI function declarations and upstream llama target declaration.
- CMake/NDK configure/build: NOT RUN in this execution environment.
- GitHub Actions workflow run: pending PR creation.
- Android emulator/device install, model load, inference and benchmark: NOT RUN.
- Existing 67/67 Python contract test result is historical evidence only and was not rerun here.


## CI setup correction — 2026-12-25

- First PR run: GitHub Actions run 51748541845 for PR #14 failed during the Android SDK setup action because its default configuration attempted to install the removed SDK package named tools.
- The failure happened before NDK/CMake installation and before CMake configure or native compilation. It is not evidence that llama.cpp fails at Android API24.
- Corrective change: explicitly set the setup action's packages input to an empty string so only the command-line tools are bootstrapped; the workflow then installs the exact NDK/CMake packages itself.
- Follow-up PR workflow run after this correction: pending. G2 remains NOT VERIFIED until the configure/build/ELF steps complete.

## Native model-inference JNI source — 2026-12-25

- Replaced the original version-only symbol probe with an isolated native session API: GGUF load, CPU context setup, prompt tokenization/evaluation, sampling/token decode, cancellation and unload.
- Added `native/llama_cpp_poc/kotlin/com/example/jarvis/poc/LlamaCppEnginePoC.kt` as a reference wrapper. It is deliberately outside `app/src` and is not packaged by the Android app.
- Added explicit UTF-16/UTF-8 conversion and native session locking so Hindi/Hinglish text is handled as UTF-8 without JNI modified-UTF-8 conversion.
- Added build-time checks for the JNI load/generate/cancel/unload exports.
- This remains a source-level PoC only: API24 build has not passed, no model weights are approved/downloaded, no actual model load/generation was run, and the Kotlin wrapper is not wired to the app or Python Mind.
- The host must verify the model manifest and SHA-256 before loading, provide an absolute local GGUF path, and supply a prompt already formatted with the model chat template. Android SAF staging is not implemented here.

## Corrective CI note — 2026-12-25

- PR #14 run 51748711123 reached Android SDK bootstrap but failed on `yes | sdkmanager --licenses` with exit 141 after SDK Manager accepted the licenses and closed the pipe.
- The workflow now disables `pipefail` only for the license-acceptance pipeline, then restores it before installing NDK/CMake. Corrected configure/build has not yet run.
- The failed run did not evaluate native C++ compilation or Android API24 compatibility.

## CI SDK installation correction — 2026-12-25

- Follow-up run 51748711123 passed Android SDK command-line setup, then stopped in the NDK/CMake install step because `yes | sdkmanager --licenses` returned a broken pipe under shell `pipefail` after the setup action had already accepted licenses.
- The workflow now relies on setup-android's license acceptance and directly runs sdkmanager for the exact NDK/CMake packages; the redundant license pipe was removed.
- No CMake configure or native compilation occurred in that run. G2 remains NOT VERIFIED pending a clean follow-up run.
