# Phase 1 — llama.cpp Android API-24 Native PoC

**Date:** 2026-12-25 (Asia/Kolkata)  
**Base main:** 2d0b8b2b442070e31c3b59dfdbce2f6ff8b4e1e9  
**Branch:** poc/llama-cpp-android-api24-2026-12-25  
**Scope:** Runtime research review gates G1 and G2 only.  
**Status:** G2 API-24 / arm64-v8a JNI BUILD VERIFIED IN CI; G1 TRANSITIVE SBOM AND DEVICE RUNTIME STILL PENDING.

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
| G2 — API24 native arm64 build | CMake configure, compile/link, ELF64 AArch64 verification from CI | **PASS** — run 51749129194; all steps successful; ELF64/AArch64 verified |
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


## Final G2 CI evidence — 2026-12-25 (supersedes earlier pending snapshots)

- PR #15 is recorded by GitHub as merged by account `thevloger2024` at 2026-12-25T07:40:49Z (13:10:49 IST); merge commit 48ad1c9131af1ecee7798fdd288d258399dddcc9.
- PR: #15, merged into main by GitHub identity thevloger2024 at 2026-12-25T07:40:49Z (13:10:49 IST); merge commit 48ad1c9131af1ecee7798fdd288d258399dddcc9.
- Workflow: [run 51749129194](https://github.com/thevloger2024/JARVIS/actions/runs/51749129194), head commit a31277e90bb669d3fcbba74d6a55b4317dc6cddf; completed SUCCESS at 2026-12-25T07:43:39Z (13:13:39 IST).
- Job: 159977696303 — SUCCESS. Android SDK setup, NDK/CMake install, toolchain report, API-24 arm64 configure, JNI compile/link, ELF verification and evidence artifact upload all completed successfully.
- Build output: JNI probe and upstream llama.cpp linked successfully; Ninja completed 80/80 build actions.
- ELF evidence: Class ELF64; Type DYN (shared object); Machine AArch64. `llvm-readelf` checks for ELF64 and AArch64 both succeeded.
- Temporary library SHA-256: `9625b60ac237e9299bf2ceebdc3df19500aecd77861f37bfee4703a16e1f5386`.
- Evidence artifact: `jarvis-llama-cpp-api24-arm64-poc`, artifact ID 17834188810, ZIP digest `7cb583187d9a83348a06f8f01ee5298cfe06198141aa6596ad5f7d5d44f5b4b0`, retained until 2027-01-01T07:43:35Z.
- **G2 PASS is limited to compile/link and ELF architecture verification.** No Android app packaging, device load, model load, prompt inference, offline phone test, RAM/latency/thermal/battery benchmark or POCO test occurred.
- G1 remains partially complete because the transitive/vendor license/SBOM review is not complete. llama.cpp remains a PoC candidate, not production-approved. No model has been approved or downloaded.


## Expanded native inference JNI verification — PR #17 (2026-12-25)

- PR #17 is recorded merged by GitHub identity `kgsvideo2025-star` at 2026-12-25T07:50:10Z; merge commit `a7d413fd0c151d26e888257d47a38173dd5d8593`; merged head `a5ee31c77146bdf45b04c4cd6ff522e7871f5629`.
- The original version-only JNI probe was replaced by a source-level native session API for GGUF load, CPU context creation, prompt tokenization/evaluation, token sampling/decoding, cooperative cancellation and unload. Kotlin reference wrapper is under `native/llama_cpp_poc/kotlin/`, not `app/src` and not packaged in the Android app.
- Expanded workflow run [51750341580](https://github.com/thevloger2024/JARVIS/actions/runs/51750341580) completed SUCCESS at 2026-12-25T07:53:07Z (13:23:07 IST), job `159981564728`.
- PASS: Android SDK/NDK r30/CMake 3.22.1 setup; API24 / arm64-v8a configure; C++ JNI compile/link; ELF64/AArch64 verification; exported JNI symbol checks for `nativeLoad`, `nativeGenerate`, `nativeCancel`, and `nativeUnload`; artifact upload.
- ELF: Class `ELF64`; Type `DYN`; Machine `AArch64`.
- Native shared-library SHA-256: `039ea5516b775f0b5534a4d2463ea2458c8d01e32418ecef1543de18e86efb17`.
- Artifact ID: `17834667204`; name `jarvis-llama-cpp-api24-arm64-poc`; ZIP digest `4a431a3a60e5906a30351602414883e5d1ae41d0be4a8d79ced76498fc99962c`; expiry 2027-01-01T07:53:02Z.
- This PASS proves only native source compilation/linkage and presence of JNI exports. It does **not** prove APK inclusion, JNI class/library load on Android, GGUF model load, prompt inference, streaming, model quality, Hindi/Hinglish output, memory/latency/thermal/battery, or POCO M6 5G behavior.
- The C++ host boundary expects the caller to verify manifest, tokenizer/template, file size/license and SHA-256 before calling `nativeLoad`. JNI checks an absolute readable GGUF path but does not implement model-manifest validation, Android SAF staging or Chaquopy/Python integration.
- No model weights downloaded/committed; no production runtime approved. G1 transitive/vendor SBOM remains PARTIAL; G3/G4 and real inference/device validation remain open.
