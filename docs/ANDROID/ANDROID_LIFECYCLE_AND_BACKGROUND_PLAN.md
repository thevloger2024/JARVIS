# Android Lifecycle and Background Plan
Status: RESEARCH_REQUIRED; no Android manifest, service or background worker is implemented.

## Principles
- Foreground interaction and push-to-talk are the initial reliable baseline.
- Background behavior is feature-specific and must respect Android version, OEM battery manager, Doze, app standby, foreground-service type/purpose and user settings.
- Screen lock does not grant extra privileges. Never bypass secure lock screen or expose private data on it.
- Use event-driven work and bounded scheduled tasks. Avoid periodic polling and permanent wake locks.
- Request permissions only after a user-visible feature exists and its purpose is explained.
- NotificationListenerService, AccessibilityService, exact alarms and background location are special/limited access paths, not self-granted permissions.
- A normal app cannot guarantee unrestricted microphone listening, arbitrary process survival or whole-device reboot.

## Per-workload contract
Each background workload needs: reason, user trigger, Android API level, service/work API, foreground notification requirement, permissions/special access, start and stop conditions, timeout, retry/backoff, cancellation, process-death recovery, resource budget, privacy behavior and OEM-specific test.

## Required device test matrix
App open, minimized, background, screen off, locked, Battery Saver, Doze, app standby, force-stop, process death, device reboot, low-memory pressure, revoked permissions and OEM-specific task killing. Record exact device/OS/build and observed limitations. No guarantee may be generalized from emulator-only evidence.


## Google AI Studio Android implementation implications — 2026-12-24
- Initial reliable capture interaction remains visible push-to-talk. Continuous listening is not a P1 feature.
- Android 12 / API 31+ restricts starting foreground services from the background; Android 14 / API 34+ adds foreground-service type and while-in-use permission checks. Record the exact target API and recheck official requirements before adding any service.
- A microphone foreground service must not be used as a workaround for background microphone restrictions. Start only from a permitted, user-visible action and stop promptly when the session ends.
- Notification access is separately enabled by the user in Android Settings; POST_NOTIFICATIONS is a separate runtime permission where required. A listener does not imply permission to invoke actions that the source notification did not expose.
- WorkManager or another background scheduler is a candidate only after exact version/API/behavior research. Doze and App Standby can defer background CPU/network work; no periodic poll or permanent wake lock.
- AI Studio emulator success cannot be generalized to physical devices or OEM process management. Every service path needs actual-device evidence.
