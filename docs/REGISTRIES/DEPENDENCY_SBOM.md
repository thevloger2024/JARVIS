# Software Bill of Materials (SBOM) Baseline
Status: NOT GENERATED — no application source or build graph exists.

| Component | Exact version | Direct/transitive | License verified | Installed | Status |
|---|---|---|---|---|---|
| Android Gradle Plugin | Not selected | N/A | No | No | NOT STARTED |
| Gradle wrapper | Not selected | N/A | No | No | NOT STARTED |
| Kotlin | Not selected | N/A | No | No | NOT STARTED |
| AndroidX / Compose | Not selected | N/A | No | No | NOT STARTED |
| Local inference runtime | Not selected | N/A | No | No | NOT STARTED |
| ASR / VAD / TTS dependencies | Not selected | N/A | No | No | NOT STARTED |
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
