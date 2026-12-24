# Release Checklist
Status: NOT RELEASE-READY; there is no Android application or release artifact.

## Before a release candidate
- [ ] Requirements and all tree files reviewed; owner screen-by-screen UI approval recorded.
- [ ] Build tools, dependency versions, model and asset licenses pinned and audited.
- [ ] Reproducible clean build; lint, unit, UI, integration and security scans pass.
- [ ] Real target-device tests for lifecycle, permissions, background, Doze, screen-off/lock limits and reboot recovery.
- [ ] Hindi, English and Hinglish input/output and code-switch tests pass.
- [ ] Offline/no-hosted-AI-inference test and network inspection pass.
- [ ] CPU/RAM/storage/thermal/latency/battery benchmarks meet owner-approved budgets.
- [ ] No unresolved Critical/High defects.
- [ ] Data export/delete, backup/restore, vault and secret handling reviewed.
- [ ] SBOM, source catalog, model hashes, asset notices and provenance complete.
- [ ] CHANGELOG, audit, testing, bug, repair, recovery and version histories updated.
- [ ] Rollback path and recovery report tested.
- [ ] Owner explicitly approves release and distribution channel.

Do not create a release, APK, tag or production deployment before the gates are met.


## Google AI Studio source and Android app checks
- [ ] The project was created with the explicit native Android app option and is Kotlin/Jetpack Compose, not a web app/WebView.
- [ ] The generated source tree and every generated dependency/manifest/configuration change were reviewed.
- [ ] AI Studio two-way sync/export used a JARVIS-only feature branch. ZIP fallback was reviewed locally if safe branch selection was unavailable.
- [ ] No direct-to-main sync, unknown-file overwrite, destructive reset or other-MARK repository operation occurred.
- [ ] No Firebase AI Logic, Gemini API call, Firestore, Auth, Cloud Run, telemetry or silent cloud fallback was added to the baseline.
- [ ] Package/application ID, SDK, Kotlin, AGP, Gradle wrapper, dependencies and licenses are pinned and approved.
- [ ] Clean Android build and lint/unit/UI/integration evidence is recorded from the exported/synced source.
- [ ] AI Studio emulator evidence is separated from actual target-device evidence.
- [ ] Signing keys and Play publishing credentials remain outside Git; no public release without owner approval.
