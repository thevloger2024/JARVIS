# JARVIS Toolchain Bundle Registry

This folder stores small, reviewable manifests, build recipes, source fixtures and tests for candidate toolchains. It does not store downloaded compiler/runtime binaries or SDK installations. The machine-readable catalog of 65 language/format packs is at catalog/language-packs.json; the human-readable capability map is docs/CODING/ANDROID_LANGUAGE_TOOLCHAIN_BUNDLE_MATRIX.md.

## Rules
- Every pack must have a versioned manifest, source URLs, licenses, checksum provenance, Android API/ABI support and tested capability level.
- Runtime dependencies are included in an APK/AAB only through a reviewed, reproducible build. Do not commit large SDKs, compilers, interpreters, model weights, local caches or generated binaries.
- No executable dependency may be downloaded by the shipped app from an arbitrary host.
- The app starts with no optional runtimes installed. A candidate pack becomes installed only after Gradle packaging, SBOM/license checks, emulator/physical-device tests, sandbox review and owner approval.
- No runtime package-manager network access; no arbitrary pip/npm/cargo installs inside the app.
- POCO M6 5G is the first physical target. Exact device ABI, RAM, free storage and OS build must be audited before enabling a pack.

## Current packs
- Python: python/README.md — Chaquopy 17.2.0 + Python 3.13 candidate; NOT installed or tested.
