# JARVIS llama.cpp Android API-24 PoC

This folder is deliberately isolated from the Android application. It checks one narrow question: **can the exact pinned llama.cpp CPU library and a tiny JNI wrapper cross-compile for arm64-v8a with Android API 24?**

It does not add CMake/NDK integration to :app, alter app ABIs or minSdk, embed Python, download model weights, perform inference, or make the runtime a production dependency.

## Reproducible CI

The workflow at .github/workflows/jarvis-llama-cpp-api24-poc.yml installs the pins in PINNED_DEPENDENCIES.md, configures the NDK toolchain for ANDROID_PLATFORM=android-24 and ANDROID_ABI=arm64-v8a, builds jarvis_llama_cpp_poc, and checks that the output is an ELF64 AArch64 shared object.

## Local build outline

From the repository root, with Android command-line tools, NDK r30, CMake 3.22.1, Git and Ninja installed:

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

## What a pass means

A passing workflow proves source configuration, compilation and linking for an API-24 arm64 Android ELF library. It does **not** prove app packaging, runtime loading on a phone, model load, token generation, performance, low-memory stability, accelerator support, battery/thermal suitability, or API 24–37 device compatibility.

If API 24 compilation fails, preserve the failure logs and investigate the exact cause. Do not raise the app's minSdk automatically. Record any feature-level API floor separately and obtain an explicit compatibility decision before changing app policy.
