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
