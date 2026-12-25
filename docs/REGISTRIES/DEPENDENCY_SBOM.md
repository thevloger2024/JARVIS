# Software Bill of Materials (SBOM) Baseline
Status: NOT GENERATED — no application source or build graph exists.

| Component | Exact version | Direct/transitive | License verified | Installed | Status |
|---|---|---|---|---|---|
| Android Gradle Plugin | Not selected | N/A | No | No | NOT STARTED |
| Gradle wrapper | Not selected | N/A | No | No | NOT STARTED |
| Kotlin | Not selected | N/A | No | No | NOT STARTED |
| AndroidX / Compose | Not selected | N/A | No | No | NOT STARTED |
| Local inference runtime | Not selected | N/A | No | No | NOT STARTED |
| ASR / VAD / TTS dependencies | Not selected | N/A | No | No | NOT STARTED |
| Database / crypto dependencies | Not selected | N/A | No | No | NOT STARTED |
| Test / lint / static-analysis tools | Not selected | N/A | No | No | NOT STARTED |

This is an inventory of categories to evaluate, not a bill claiming those packages are present. Generate a reproducible SBOM only after the build graph exists. Include transitive/native dependencies, versions, source, license, hashes, advisories, network/telemetry, APK impact, approval and upgrade policy.

---

## Phase 1 Python Mind Dependency / SBOM Entry — 2026-12-25 (UTC)

| Component | Package / Source | Version | License | Third-Party Dependencies | Status |
|---|---|---|---|---|---|
| `jarvis-brain` | `brain/pyproject.toml` (JARVIS-authored) | `0.1.0-phase1` | Project-local | **None** (`dependencies = []`, Python `>=3.11` stdlib only; tested on Python `3.11.2`) | `IMPLEMENTED` / `TESTED` (contract scope) |

Zero pip installs, zero wheels, zero downloaded runtimes, and zero model weights were added.
