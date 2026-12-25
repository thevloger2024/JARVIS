# Python Toolchain Candidate — NOT INSTALLED

Pack ID: LANG-PYTHON

- Candidate: Chaquopy Gradle plugin 17.2.0 + Python 3.13.
- See pack.json for machine-readable version, API/ABI, license, packaging and security facts.
- chaquopy-app-module.gradle.kts is a module template only; do not apply until the app module and AGP/Gradle compatibility have been inspected.
- requirements-android.lock intentionally contains no third-party dependencies.
- src/main/python contains a standard-library runtime probe.
- tests contains a standard-library host-side fixture. It does not verify Android packaging.

Do not commit Python runtime binaries, Gradle caches, wheels or virtual environments. The Android Gradle build is responsible for packaging the chosen runtime into the APK. Enable the Run action only after POCO API/ABI/resource tests and isolated-worker security tests pass.
