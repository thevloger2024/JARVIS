# Build / CI / Release / Delivery Tree
Status: PLANNED — Android build toolchain and signing configuration are not selected; no APK or release exists.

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
