# Native llama.cpp inference bridge — Phase 1 prototype

**Status:** JNI inference source compile/link and four JNI export checks are VERIFIED for Android API24 / arm64-v8a; Android runtime loading, model execution and device validation remain NOT VERIFIED.
**Location:** native/llama_cpp_poc/ only. Nothing here is packaged into :app.

## Native API

The JNI class is com.example.jarvis.poc.NativeLlamaEngine. Its Kotlin reference wrapper lives under native/llama_cpp_poc/kotlin/ and is not part of Android's source set.

| Method | Contract |
|---|---|
| nativeVersion() | Returns the pinned llama.cpp version string. |
| nativeLoad(path, contextTokens, threads) | Loads one absolute local .gguf file, creates a CPU-only context, and returns an opaque positive handle. |
| nativeGenerate(handle, prompt, maxTokens, temperature, topK, topP, seed) | Clears prior memory state, tokenizes the supplied fully formatted prompt, evaluates it, samples up to the requested token count and returns UTF-8 text. |
| nativeCancel(handle) | Sets a thread-safe cancellation flag observed by the native CPU decode abort callback and generation loop. |
| nativeUnload(handle) | Removes the handle, requests cancellation, waits for active generation to leave the session lock, then frees context/model resources. |

## Required host sequence

1. Parse a versioned JARVIS model manifest.
2. Verify model format, tokenizer/template compatibility, size, license and SHA-256 with the Python model contract before calling native load.
3. Stage the user-selected model to an absolute local file path. A Storage Access Framework URI is not itself a native filesystem path; staging and cleanup belong to the Android host.
4. Call load and generate on a worker thread. Do not run inference on Android's main thread.
5. Supply a prompt already formatted with the exact manifest chat template. The native PoC does not guess a model-specific template.
6. Call cancel from a separate thread when requested, and always call close when the session is no longer required.

## Bounds and limitations

- CPU-only: n_gpu_layers=0; no GPU/NPU claim.
- GGUF only; absolute and readable model path.
- Context size: 128–32768 tokens; generation: 1–1024 tokens; prompt: at most 256 KiB UTF-8; sampler parameters are range-checked.
- One session serializes generation and protects unload from racing active inference. Prior context/KV state is cleared before each prompt.
- The JNI API returns one complete string. Token streaming through Kotlin/Python DTOs is not implemented.
- Cancellation is cooperative at decode boundaries and cannot interrupt a blocking model-file load.
- The host must verify model SHA-256 and access policy before calling native load; JNI validates path shape/readability and GGUF suffix only.
- Android SAF, Python/Chaquopy embedding, app packaging, persistent chat history, model download and cloud fallback are not implemented.

## Verification boundary

The PR workflow must compile/link the pinned source for API 24 / arm64-v8a and verify the JNI exports. That proves build compatibility only. No model weights are included, and no output quality, load time, memory, TTFT, throughput, thermal, battery or phone compatibility result is claimed.

## Expanded JNI compile verification — PR #17

- The JNI load/generate/cancel/unload source added in PR #17 compiled and linked in GitHub Actions run 51750341580 (SUCCESS, 2026-12-25T07:53:07Z).
- `llvm-readelf` verified an ELF64 AArch64 shared object; `llvm-nm -D --defined-only` verified the four JNI exports.
- Shared-library SHA-256: `039ea5516b775f0b5534a4d2463ea2458c8d01e32418ecef1543de18e86efb17`; artifact ID `17834667204`.
- This remains outside the app source sets. No APK integration or Android device load has been performed. No approved GGUF model exists, so actual model loading and generation are NOT RUN.
- Python manifest/hash validation is a required host precondition but is not yet wired into this JNI wrapper. Android SAF staging, typed Kotlin↔Python DTO bridge, token streaming and physical-device cancellation/thread tests remain NOT IMPLEMENTED / NOT TESTED.


## CI compile/export evidence — PR #17 (2026-12-25)

- Run 51750341580 completed SUCCESS at 2026-12-25T07:53:07Z. Android API24 / arm64-v8a native C++ build and JNI link passed; ELF64/AArch64 verified.
- `llvm-nm -D --defined-only` asserted all four JNI exports: nativeLoad, nativeGenerate, nativeCancel and nativeUnload.
- Temporary shared library SHA-256: `039ea5516b775f0b5534a4d2463ea2458c8d01e32418ecef1543de18e86efb17`; evidence artifact ID `17834667204`.
- No Android APK/package was built and the Kotlin wrapper remains outside `app/src`. No target-device JNI load test, GGUF model load, actual generation, token stream, cancellation race test or Python/Chaquopy bridge test was executed. The model integrity check is a required caller-side precondition, not implemented in this native wrapper.
