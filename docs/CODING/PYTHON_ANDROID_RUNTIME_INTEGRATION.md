# Python Android Runtime Integration

**Candidate:** Chaquopy Gradle plugin 17.2.0 + Python 3.13.
**State:** RESEARCHED CANDIDATE / NOT INSTALLED / NOT BUILT / NOT TESTED.
**Sources:** SRC-045 and SRC-046. Requirement JREQ-067.

## What “install Python” means for this Android app

A repository cannot become a usable Android Python installation merely by storing a Python executable in Git. The reproducible project source should store the pack manifest, Gradle integration template, Python source and pinned requirements. The Android Gradle build then packages the selected Python interpreter/runtime and approved packages into the APK/AAB.

Chaquopy is a Gradle plugin. Its current documentation describes Python versions 3.10–3.15, minSdk 24, and ABI-specific native packaging. The build machine also needs Python for some build tasks. Native extensions and each ABI change app size, so measure output size before approving the pack.

## Files in the repository

- toolchains/python/pack.json: machine-readable candidate metadata.
- toolchains/python/chaquopy-app-module.gradle.kts: module-level integration template, not applied to a nonexistent app module.
- toolchains/python/requirements-android.lock: intentionally empty third-party package lock for the standard-library-only first spike.
- toolchains/python/src/main/python/jarvis_python_probe.py: a minimal runtime probe.
- toolchains/python/tests/test_python_probe.py: an offline unit smoke test.

## Candidate integration template

After the native Android app module exists and an eligible project maintainer has reviewed the plugin, the app module can adapt the checked-in template. Keep the plugin in exactly one app/library module, set minSdk 24 or higher, select supported ABIs, use the Python version named by the manifest and point Chaquopy at the source directory. Do not paste the snippet into root Gradle settings or duplicate the plugin across modules.

The template is not a complete build and has not been applied. Resolve all current AGP/Kotlin/Gradle compatibility and license notices before enabling it.

## Package policy

- No pip command runs inside the shipped app.
- No user can point the app at an arbitrary package index.
- Add a package only after exact version, wheel/native ABI availability, license, transitive dependencies, CVE status, checksum, APK size and offline tests are recorded.
- First spike uses only the Python standard library.
- Avoid NumPy, Pandas, SciPy, Pillow and similar native packages until their exact ABI/wheel and RAM/thermal costs are measured.

## Required Python acceptance tests

1. Build from a clean checkout using the pinned Gradle wrapper and recorded build-host Python.
2. Install debug build on POCO M6 5G after a read-only device audit.
3. Start and stop runtime repeatedly without blocking the UI thread.
4. Run the smoke script and assert Python version, platform and a deterministic arithmetic/string result.
5. Run unit fixture with a controlled temporary workspace.
6. Verify cancellation, timeout, output truncation and cleanup.
7. Prove the interpreter executes in the isolated worker design and cannot read JARVIS private data, Vault, credentials or unrelated files.
8. Prove no network access and no external package installation at runtime.
9. Measure cold/warm startup, peak managed/native memory, app size, disk use, thermal rise and battery delta.
10. Test ABI and API compatibility separately; a build on emulator is not proof of POCO compatibility.

Until all required tests pass, the pack stays L0 / candidate and its Run action must remain disabled.


## G3 compatibility preflight — 2026-12-25 (research only; no integration)

Repository configuration fetched from current `main` (commit `ff922de0f6fee19dbea53483e300b556b211d915`):
- Android Gradle Plugin: `9.1.1`
- Gradle wrapper: `9.3.1`
- Kotlin Gradle Plugin: `2.2.10`
- JDK toolchain target: `17`; Android compile options target Java 17
- `compileSdk = 36`, `targetSdk = 36`, `minSdk = 24`
- Canonical Python package: `brain/jarvis_brain/`; `brain/pyproject.toml` requires Python `>=3.11` and has no runtime dependencies.
- `app/src/main/AndroidManifest.xml` has no `android.permission.INTERNET`.

Official compatibility preflight (reviewed 2026-12-25):
- Chaquopy 17.2 supports AGP 7.3.x through 9.5.x and requires minSdk 24 or higher. This puts the repository's AGP 9.1.1 / minSdk 24 within the documented range.
- The AGP 9.1 compatibility table specifies Gradle 9.3.1, JDK 17 and Kotlin Gradle Plugin 2.2.10; the current project versions match that table.
- Chaquopy documents Python 3.10–3.15. Python 3.12 and later are 64-bit only; Python 3.11 and older support 32-bit and 64-bit ABIs.
- Chaquopy requires explicit `abiFilters`; each packaged ABI adds runtime size. The repository currently has no app ABI filter.

Sources:
- Chaquopy 17.2 Gradle plugin and ABI/Python-version requirements: https://www.chaquo.com/chaquopy/doc/current/android.html
- Chaquopy version compatibility table: https://chaquo.com/chaquopy/doc/current/versions.html
- Android Gradle Plugin compatibility table: https://developer.android.com/build/releases/about-agp
- AGP 9.1.1 release/compatibility notes: https://developer.android.com/build/releases/agp-9-1-0-release-notes

**Conclusion:** the official published version ranges do not show an AGP/minSdk/Gradle/JDK/Kotlin version blocker for Chaquopy 17.2.0. This is documentation compatibility evidence only; it is not a Gradle plugin resolution, Gradle sync, Kotlin compilation, APK build, or runtime test.

**Open owner-scope gate — ABI/Python selection:** Python 3.13 (the existing documented candidate) is 64-bit only, which requires narrowing the app's Python-capable ABI set to supported 64-bit ABIs such as `arm64-v8a` and `x86_64`. Python 3.11 is also supported by Chaquopy 17.2 and supports 32-bit ABIs as well. Do not add `abiFilters`, silently remove ABI support, or silently replace the documented Python 3.13 candidate until the full current ABI requirements and the intended compatibility trade-off are reviewed. A read-only POCO M6 5G ABI audit is still required.

**State remains:** RESEARCHED CANDIDATE / NOT INSTALLED / NOT BUILT / NOT TESTED. No source was moved from `brain/jarvis_brain/`; no Python integration has started.
