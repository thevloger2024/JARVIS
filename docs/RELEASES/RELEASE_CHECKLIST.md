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
