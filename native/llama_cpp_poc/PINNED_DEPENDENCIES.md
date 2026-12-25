# llama.cpp Android API-24 PoC — pinned inputs

**Status:** Isolated proof-of-build only. Not a selected production runtime and not connected to the shipped app.

| Input | Exact pin | Purpose |
|---|---|---|
| llama.cpp source | ggml-org/llama.cpp commit 4d2408eae12dd2c937c6ee5d3325f2fcbcd9b009 | Immutable source revision fetched at configure time |
| Upstream release label | b13709 (pre-release, not stable) | Human-readable provenance for the pinned commit |
| Android NDK | 30.0.16248370 (r30 LTS) | Android cross-compilation toolchain |
| Android SDK CMake | 3.22.1 | Reproducible CMake executable |
| Build generator | Ninja (runner package) | Native build orchestration |
| Target ABI | arm64-v8a | Compile-only target |
| Target platform | android-24 | Test whether this CPU build compiles at JARVIS's current minSdk floor |

## License and provenance

- The pinned upstream LICENSE file is MIT, copyright ggml authors (2023–2026). Preserve its notice and include the exact upstream license file in any redistribution bundle.
- Upstream Android guidance uses the CPU-safe settings in this PoC: GGML_NATIVE=OFF, GGML_OPENMP=OFF, GGML_LLAMAFILE=OFF, and LLAMA_OPENSSL=OFF.
- The pinned revision is a GitHub pre-release commit. It is selected only to make the PoC reproducible; it is not declared stable, production-ready, owner-approved, or suitable for release.
- This root-project license review is not a complete transitive-license/SBOM audit. No runtime approval can follow from this build alone.

## Network and artifact policy

- CI fetches the exact source commit only at build/configure time. The Android application receives no INTERNET permission and must make no runtime source/model download.
- No model weights, GGUF files, tokenizer assets, private data, or voice assets are downloaded or committed by this PoC.
- The output is a temporary ELF shared library for architecture/build verification only. It is not packaged into the production APK and is not checked into Git.
- Any commit update requires a new source/license review and new build evidence.
