# llama.cpp Android API-24 PoC — pinned inputs

**Status:** Isolated CPU-only JNI inference source PoC. Not a selected production runtime, not packaged in the Android app, and not approved for release.

| Input | Exact pin | Purpose |
|---|---|---|
| llama.cpp source | ggml-org/llama.cpp commit 4d2408eae12dd2c937c6ee5d3325f2fcbcd9b009 | Immutable build-time source revision |
| Upstream release label | b13709 (pre-release, not stable) | Human-readable provenance for the pinned commit |
| Android NDK | 30.0.16248370 (r30 LTS) | Android cross-compilation toolchain |
| Android SDK CMake | 3.22.1 | Reproducible CMake executable |
| Build generator | Ninja (runner package) | Native build orchestration |
| Target ABI | arm64-v8a | Compile-only target |
| Target platform | android-24 | Compatibility proof floor |

## License and provenance

- The pinned upstream root LICENSE is MIT, copyright ggml authors (2023–2026). Preserve this notice and include the exact upstream license file in any redistribution bundle.
- This root-project license review is not a complete transitive/vendor license or SBOM audit.
- The pinned revision is a GitHub pre-release commit. It is used only for a reproducible PoC; it is not declared stable, production-ready, owner-approved or suitable for release.
- No runtime approval follows from source pinning or a successful compile.

## Network and artifact policy

- CI fetches the exact source commit at build/configure time. The Android application has no INTERNET permission and must make no runtime source/model download.
- No model weights, GGUF files, tokenizer assets, private data or voice assets are downloaded or committed.
- The output is a temporary ELF shared library used only for build evidence. It is not checked into Git or packaged into the production APK.
- Any upstream commit update requires a new source/license review and new build evidence.