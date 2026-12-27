# Release Checklist
Status: PARTIAL — native Android application source and a temporary debug-APK CI delivery workflow exist. A fresh successful CI artifact is required before owner download. Final/production release remains NOT RELEASE-READY.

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

Do not publish a production release, tag or deployment before the final gates are met. The owner-approved temporary debug/testing APK may be built and shared only through the reviewed CI workflow; it is not a production release.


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


## Temporary debug/testing APK delivery — CI gate
- [ ] `jarvis-android-debug-apk.yml` completes successfully on the exact reviewed branch commit.
- [ ] `:app:testDebugUnitTest` passes; the build step assembles the same tested debug variant.
- [ ] Merged APK manifest has no `INTERNET` or `ACCESS_NETWORK_STATE` permission.
- [ ] Mithi ONNX/frontend assets and the expected ONNX Runtime ABI libraries are present in the APK.
- [ ] The CI artifact includes the APK, generated SHA-256 sidecar, actual build metadata and permission report.
- [ ] Owner downloads the artifact and verifies the SHA-256 before installing; physical POCO M6 5G speaker/resource checks begin only after download.
- [ ] The artifact is explicitly debug-signed using a CI-runner-only ephemeral key (never committed or uploaded) and is not a Play Store/production release; reinstall may be required for each new run because the certificate changes.

## SD-card APK and portable archive release checks — PLANNED (2026-12-25)

- [ ] Final signed release APK is produced from a clean, reproducible JARVIS-only source checkout after all three phase gates.
- [ ] APK version name, version code, package ID, signing certificate fingerprint and SHA-256 are recorded.
- [ ] Same verified APK bytes are copied to repository release artifacts and JARVIS_CARD/packages/apk/.
- [ ] SD card manifest records app compatibility, artifact version, byte size and hash; card copy hash matches release APK.
- [ ] The install flow launches Android's system package installer; no silent install or claim of running the installed app entirely from the SD card.
- [ ] Exact target device API/ABI, RAM, storage, SoC, permissions and OEM build are recorded.
- [ ] SD total/free capacity, filesystem, read/write speed, health, ejection/read-only/full/corrupt handling and restore are tested.
- [ ] Model/voice packages are included only when their redistribution licenses allow it; otherwise user-selected source import instructions are recorded.
- [ ] Memory snapshots and speaker profile remain encrypted; no raw voice enrollment recording or Keystore private key is shipped.
- [ ] Second-phone restore creates a new installation UUID, keeps private keys device-local and requires explicit owner trust/unlock.
- [ ] Test/debug APKs are clearly labelled and kept separate from final release artifacts.
- [ ] 150 distinct phase tests and required stress cycles have evidence; no NOT RUN test is treated as PASS.
