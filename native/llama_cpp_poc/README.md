# JARVIS llama.cpp Android API-24 inference PoC

This folder contains an isolated CPU-only JNI inference prototype pinned to one immutable llama.cpp commit. It is not an app dependency and is not selected for production.

## Implemented source

- JNI model load from an absolute, readable GGUF file path.
- CPU-only llama.cpp model and context initialization.
- Prompt tokenization, prompt evaluation, sampling and token decoding.
- Opaque native session handles with serialized generation and safe unload ordering.
- Cooperative cancellation through a native atomic flag and llama.cpp CPU abort callback.
- Explicit UTF-16/UTF-8 conversion for Hindi, Hinglish and supplementary Unicode.
- A Kotlin reference wrapper under kotlin/; it is not part of the Android app source set.

## Not included

No Gradle/CMake integration into :app, no manifest or permission change, no Python embedding, no Chaquopy, no tokenizer/template guessing, no model weights, no model downloads, no SD-card SAF integration and no hosted inference. The host must verify the model manifest/hash and supply a prompt formatted with the manifest's chat template.

## Reproducible CI build

The workflow installs pinned NDK/CMake versions, configures ANDROID_PLATFORM=android-24 / ANDROID_ABI=arm64-v8a, builds jarvis_llama_cpp_poc, verifies ELF64/AArch64 and checks expected JNI exports.

~~~bash
cmake -S native/llama_cpp_poc -B build/llama-poc-api24-arm64 -G Ninja \
  -DCMAKE_TOOLCHAIN_FILE="$ANDROID_SDK_ROOT/ndk/30.0.16248370/build/cmake/android.toolchain.cmake" \
  -DANDROID_NDK="$ANDROID_SDK_ROOT/ndk/30.0.16248370" \
  -DANDROID_ABI=arm64-v8a \
  -DANDROID_PLATFORM=android-24 \
  -DCMAKE_BUILD_TYPE=Release

cmake --build build/llama-poc-api24-arm64 --target jarvis_llama_cpp_poc --parallel 2
~~~

The first configure fetches the exact llama.cpp Git commit. No fetched source is copied into this repository's tracked tree.

A passing CI run proves cross-compilation/linking for an API-24 arm64 Android ELF and presence of JNI exports. It does not prove app packaging, device loading, model loading, token generation, streaming, low-memory stability, performance, accelerator support, thermal/battery suitability or API 24–37 compatibility.

A model/device test requires a separately approved model artifact, verified SHA-256 and a read-only audit of the actual target phone. Do not raise app minSdk or add an app dependency on the basis of this PoC alone.