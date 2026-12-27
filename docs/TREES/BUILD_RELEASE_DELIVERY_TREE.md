# Build / CI / Release / Delivery Tree
Status: PARTIAL — native Android Gradle source and debug signing configuration exist. A dedicated CI workflow is configured to build/test the temporary Mithi debug APK, verify the merged offline manifest and bundled assets, and upload a 30-day downloadable artifact only after every gate passes. The latest hosted run failed at Robolectric test initialization; a Java runtime correction is now being prepared. No downloadable APK artifact or production release is established.

```text
SOURCE & BUILD INPUT
├── Reviewed source branch / commit
├── Gradle wrapper and pinned plugin/SDK versions (TBD)
├── Dependency lock / version catalog (only after approval)
├── Model and asset manifests (weights not bundled without approval)
└── Build environment and reproducible inputs
    │
    ▼
PRE-COMMIT / CI GATES
├── Formatting and static analysis
├── Compile / assemble
├── Unit tests
├── Android UI / instrumented tests
├── Integration / offline-network tests
├── Permission, privacy and secret scans
├── Dependency vulnerability / license / SBOM checks
├── Model manifest, provenance and checksum verification
├── Documentation links, tree IDs and status validator
└── Artifact hash and build provenance
    │
    ▼
REVIEW / APPROVAL
├── Exact diff, file list and workflow impact
├── Requirements and design references
├── Test evidence and remaining limitations
├── Security / data / permission impact
├── Owner approval for high-risk changes
└── PR review; no direct unreviewed main mutation in normal development
    │
    ▼
RELEASE
├── Version and release notes
├── Signing key held outside Git / protected system
├── Artifact checksum and provenance
├── Internal install / smoke / upgrade test
├── Owner acceptance and release approval
├── Rollback artifact and recovery steps
└── Release history and known limitations
    │
    ▼
POST-RELEASE
├── Crash / resource / battery regression review
├── Compatibility feedback and issue triage
├── Security/dependency update assessment
└── Controlled hotfix branch and verified rollback
```

## Repository policy
All operations target only [the independent JARVIS repository](https://github.com/thevloger2024/JARVIS). Never copy another MARK project's code, files, workflow or secrets. No force push, destructive reset or unknown-file overwrite. Changes are tested before a PR; owner approval gates main/release and sensitive areas.

## Platform sequence
Android is the first product and release target. Windows is a separate future platform plan after Android acceptance; it must not delay or contaminate Android scope. Related: [File tree](FILE_TREE.md), [Governance/isolation tree](PROJECT_GOVERNANCE_ISOLATION_TREE.md), [Release checklist](../RELEASES/RELEASE_CHECKLIST.md), [Test tree](TEST_TREE.md).


## Google AI Studio authoring / source-control path (PLANNED)

```text
Owner-approved milestone scope
  ↓
Google AI Studio Build mode — explicit Android app option
  ↓
Kotlin / Jetpack Compose generation
  ↓
Full source, manifest, Gradle and dependency inspection
  ↓
AI Studio Android emulator preview / phase tests
  ↓
GitHub two-way sync to dedicated JARVIS feature branch
       OR reviewed ZIP export → local Git worktree
  ↓
Independent clean build + lint + unit/UI/integration tests
  ↓
Full diff / permissions / secrets / network / licenses / SBOM review
  ↓
Single coherent PR → owner review → merge approval
  ↓
Actual target-phone verification → owner release approval
```

Rules:
- AI Studio is a development-time authoring/preview service, not a shipped AI inference dependency.
- Never sync directly to main. If branch targeting is ambiguous, export ZIP and apply it only after a clean local Git/diff review.
- Reject remote inference, Firebase AI Logic, Firebase Auth/Firestore, telemetry and unexpected network routes in the initial local-first app.
- No phase is complete because a generation message or emulator preview says success; exported source must build and tests must pass.
- Record the AI Studio session, generated source state, changed files, tool versions where available, exact branch/commit, tests, remaining limitations and rollback.


## Temporary debug APK CI delivery — 2026-12-27

- Workflow: `.github/workflows/jarvis-android-debug-apk.yml`.
- Runs on relevant branch pushes, pull requests and manual workflow dispatch; JDK 21 for the Gradle/Robolectric test runtime, Gradle wrapper 9.3.1, Android platform/build-tools 36. The app's Java source/target compatibility remains Java 17.
- Executes `:app:testDebugUnitTest` and `:app:assembleDebug`; a failed test/build prevents artifact upload.
- Verifies merged APK permissions (no `INTERNET` or `ACCESS_NETWORK_STATE`), Mithi model/frontend assets, ONNX Runtime native ABI libraries, APK package/version, size and SHA-256.
- Uploads `JARVIS-MITHI-TINY-SATVIK-DEBUG.apk`, checksum, generated metadata and verification reports as `jarvis-mithi-tiny-satvik-debug-apk` for 30 days.
- Debug signing only. CI generates a temporary per-run debug keystore on the runner; the key is not committed or uploaded. A later CI APK may need the previous debug test install removed because the signing certificate changes. This is a temporary owner-approved testing build, not a production release or Play Store publication. Physical POCO M6 5G verification remains an owner test after download.

## SD-card and portable APK delivery — PLANNED (2026-12-25)

- Reproducible native Android build from clean JARVIS checkout.
- Versioned signed APK plus signing certificate fingerprint and SHA-256 metadata.
- Repository release artifact and SD-card package copy must be byte-identical by hash.
- SD manifest records app version, minimum Android/API and ABI compatibility, byte size, signer fingerprint, release ref and integrity status.
- Install on every phone through Android's system package installer; app data, Keystore keys and permissions are per-device.
- Keep Phase 2 test/debug builds separate from the final Phase 3 release APK.
- Do not publish a placeholder APK or copy a stale/unsigned build.
- Include portable memory backup/restore guide, model/voice provenance, card capacity requirements, test report and rollback notes.
