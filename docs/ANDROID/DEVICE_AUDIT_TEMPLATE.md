# Android Target Device Audit Template
Status: NOT COMPLETED for the current JARVIS target device. Older device details in conversation are historical clues only, not current verified measurements.

Capture:
- Manufacturer/model/product codename and owner confirmation.
- Android version, API level, security patch, OEM skin/build fingerprint.
- RAM available/total, storage free/total, CPU architecture/ABI, cores, governor if available.
- GPU/NPU/accelerator and supported delegates.
- Microphone/audio route, camera/sensor inventory and low-power voice capabilities.
- Battery capacity/health/temperature and idle/active drain baseline.
- Battery Saver, Doze, app standby and OEM auto-start/background restrictions.
- Notification listener, accessibility, exact alarm, background location and other supported settings.
- Screen density, font scaling and Devanagari rendering.
- Reproducible commands/screenshots, local time, tool versions and owner consent.

Never claim compatibility from a guessed device profile. Keep personal identifiers out of public logs.


## Google AI Studio / source workflow evidence (when P1 begins)
- AI Studio Build mode selected: exact option/version/date (if exposed).
- Native Android option visible and selected; Kotlin/Compose output verified.
- Browser emulator/device model and Android/API version.
- USB/device install eligibility, if used, with owner consent.
- GitHub connected repository and exact target branch; otherwise record ZIP export and local import commit.
- Full generated file list, Gradle wrapper/JDK/Kotlin/AGP/SDK versions, manifest permission diff and dependency/license changes.
- AI Studio preview/build result separately from independent Android Studio/Gradle result.
