# Software Bill of Materials (SBOM) Baseline
Status: NOT GENERATED — no application source or build graph exists.

| Component | Exact version | Direct/transitive | License verified | Installed | Status |
|---|---|---|---|---|---|
| Android Gradle Plugin | Not selected | N/A | No | No | NOT STARTED |
| Gradle wrapper | Not selected | N/A | No | No | NOT STARTED |
| Kotlin | Not selected | N/A | No | No | NOT STARTED |
| AndroidX / Compose | Not selected | N/A | No | No | NOT STARTED |
| Local inference runtime | Not selected | N/A | No | No | NOT STARTED |
| ASR / VAD / TTS dependencies | IndicF5 Python prototype candidate; upstream package install, Python 3.10, torch/torchaudio/transformers/soundfile/numpy dependency closure | Exact versions captured by the local setup environment after successful install; not pinned yet | No | No | PROTOTYPE_SOURCE_ONLY; NOT INSTALLED/NOT SBOM-VERIFIED |
| Database / crypto dependencies | Not selected | N/A | No | No | NOT STARTED |
| Test / lint / static-analysis tools | Not selected | N/A | No | No | NOT STARTED |

This is an inventory of categories to evaluate, not a bill claiming those packages are present. Generate a reproducible SBOM only after the build graph exists. Include transitive/native dependencies, versions, source, license, hashes, advisories, network/telemetry, APK impact, approval and upgrade policy.

---

## Phase 1 Python Mind Dependency / SBOM Entry — 2026-12-25 (UTC)

| Component | Package / Source | Version | License | Third-Party Dependencies | Status |
|---|---|---|---|---|---|
| `jarvis-brain` | `brain/pyproject.toml` (JARVIS-authored) | `0.1.0-phase1` | Project-local | **None** (`dependencies = []`, Python `>=3.11` stdlib only; tested on Python `3.11.2`) | `IMPLEMENTED` / `TESTED` (contract scope) |

Zero pip installs, zero wheels, zero downloaded runtimes, and zero model weights were added.


## Isolated llama.cpp Android PoC — build-only inventory entry (2026-12-25)

| Component | Exact version | Direct/transitive | License verified | Installed in app | Status |
|---|---|---|---|---|---|
| llama.cpp source fetched by native/llama_cpp_poc/CMakeLists.txt | 4d2408eae12dd2c937c6ee5d3325f2fcbcd9b009 (b13709 pre-release) | Build-time Git source for isolated JNI model-load/generation prototype; transitive/vendor notices not fully scanned | Root LICENSE: MIT; full SBOM pending | No | POC_SOURCE_ONLY / NOT APPROVED |
| Android NDK | 30.0.16248370 (r30 LTS) | Build tool | Android SDK license | No | CI build input pinned |
| Android SDK CMake | 3.22.1 | Build tool | Android SDK license | No | CI build input pinned |
| Ninja | Runner package version reported during workflow | Build tool | Pending exact runner package provenance | No | Build tool; version output captured by CI |

This does not change the application dependency graph. It is not a generated complete SBOM. CI build and transitive license/source audit remain pending; no native binary is committed.


## llama.cpp PoC build evidence addendum — 2026-12-25

- GitHub Actions run: 51749129194; head a31277e90bb669d3fcbba74d6a55b4317dc6cddf; conclusion SUCCESS.
- The pinned source and JNI probe compiled/linked for Android API24 / arm64-v8a. ELF64/AArch64 verification passed.
- Temporary shared-library SHA-256: `9625b60ac237e9299bf2ceebdc3df19500aecd77861f37bfee4703a16e1f5386`.
- This evidence confirms a build-only PoC; it does not add llama.cpp to the shipped app dependency graph and does not make it production-approved.
- Complete transitive/vendor license scan and machine-generated SBOM remain NOT COMPLETE. No binary was committed; the short-lived CI artifact contains the ELF header and checksum evidence only.


## PR #17 expanded llama.cpp JNI build evidence — 2026-12-25

- Workflow: [51750341580](https://github.com/thevloger2024/JARVIS/actions/runs/51750341580); head `a5ee31c77146bdf45b04c4cd6ff522e7871f5629`; completed SUCCESS at 2026-12-25T07:53:07Z.
- Native target: Android API24 / arm64-v8a; NDK 30.0.16248370; CMake 3.22.1; CPU only.
- Expanded C++ JNI implementation compiled/linked; ELF header reports ELF64 / AArch64; four JNI symbols (load/generate/cancel/unload) are exported and verified.
- Temporary native library SHA-256: `039ea5516b775f0b5534a4d2463ea2458c8d01e32418ecef1543de18e86efb17`.
- Evidence artifact ID `17834667204`, ZIP digest `4a431a3a60e5906a30351602414883e5d1ae41d0be4a8d79ced76498fc99962c`.
- This source build does not add the library to the Android app dependency graph. No APK packaging, model weights, Android JNI load, inference, runtime telemetry or physical-device benchmark was performed. A complete transitive/vendor license SBOM remains pending; no production approval is granted.


## Scratch TTS training toolchain note — 2026-12-26

| Component | Exact version | Direct/transitive | License verified | Installed | Status |
|---|---|---|---|---|---|
| PyTorch | 2.10.0+cpu observed in task sandbox; project requires >=2.2 | Direct | No; exact package/build notices and transitive SBOM not audited | Available in isolated task environment; not installed into Android/JARVIS app | TRAINING-PROTOTYPE-ONLY |
| NumPy | 2.3.5 observed in task sandbox; project requires >=1.24 | Direct | No; exact package notice not audited in this change | Available in isolated task environment; not installed into Android/JARVIS app | TRAINING-PROTOTYPE-ONLY |
| pytest | 9.0.2 observed; optional project test dependency >=8 | Test-only | No; exact package notice not audited in this change | Available in isolated task environment; not installed into Android/JARVIS app | TEST-ONLY |

This is not a generated complete SBOM. No Android dependency, model weight, runtime binary or app package was added.

## Temporary Testing APK Runtime & Model SBOM Entry — 2026-12-26

| Component | Exact Version / Pin | Scope | License | Installed in APK | Status & Size Impact |
|---|---|---|---|---|---|
| `com.microsoft.onnxruntime:onnxruntime-android` | `1.32.0` | Direct Android runtime (CPU) | `MIT` | Yes (`lib/{arm64-v8a,armeabi-v7a,x86,x86_64}/{libonnxruntime.so,libonnxruntime4j_jni.so}`) | `IMPLEMENTED_TESTED_JVM` (`TelemetryInitializer` removed; zero `INTERNET`/`ACCESS_NETWORK_STATE`; 4-ABI universal packaging explains 183,246,579-byte APK size) |
| `com.microsoft.onnxruntime:onnxruntime` | `1.32.0` | JVM test-only (`testImplementation`) | `MIT` | No (test classpath only) | `TEST_PASS` (`MithiTinyVoiceTest` real ORT CPU inference) |
| `Oomni/mithi-tiny` (`satvik`) weights & configs | `b56ed156bbcbd059bc70985542c01c16ed1d06ef` | Bundled APK assets (`assets/voice/mithi-tiny/`) | `Apache-2.0` (`LICENSE` + `NOTICE.txt`) | Yes (~10.8 MB compressed / ~15.2 MB unpacked) | `VERIFIED_SHA256` (`prepareMithiTinyAssets` + `MithiAssetVerifier`) |
| `Oomni/mithi-tiny-demo` Misaki EN dicts & tokenizer | `3638bcfb4a32ba0c0953e0fae7bfbfcb48b8c587` | Bundled APK assets (`assets/voice/mithi-tiny/frontend/`) | `Apache-2.0` | Yes (`us_gold.json`, `us_silver.json`, `vocab.json`, `en_tok.json`, `en_tags.json`) | `VERIFIED_SHA256` (zero Python/GPL `espeak-ng` bundled) |
| Android Gradle / Kotlin / Compose / Coroutines / Robolectric | AGP `9.1.1`, Gradle `9.3.1`, Kotlin `2.2.10`, Compose BOM `2025.05.00`, Robolectric `4.16.1` | Build & UI toolchain (`gradle/libs.versions.toml`) | Apache-2.0 / EPL | Yes (app + unit tests) | `BUILT_AND_TESTED_JVM` (`35/35 PASS`; `JARVIS-MITHI-TINY-SATVIK-DEBUG.apk` packaged) |

