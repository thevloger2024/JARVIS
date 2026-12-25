# Language Pack Specification Template

Copy this template only when a new pack is actually researched. A blank template does not make a language supported.

## Identity
- Pack ID:
- Canonical language:
- Aliases:
- Family/type:
- File extensions / filenames:
- Dialects and exact versions:
- Priority:
- Current level (L0–L5):
- State: CATALOGED / RESEARCHING / APPROVED / INSTALLED / TESTED / VERIFIED / BLOCKED / DEPRECATED.

## Knowledge and sources
- Official language specification/docs:
- Standard library documentation:
- Version-specific migration/release notes:
- Framework references:
- Example/curriculum sources:
- Source IDs, publishers/authors, access date and exact URL:
- License/terms and redistribution rights:
- Known gaps, ambiguity and reliability:

## Toolchain
| Component | Exact name/version/commit | Source | License | Installed? | Verified? |
|---|---|---|---|---|---|
| Parser/grammar | | | | | |
| Language server (LSP) | | | | | |
| Compiler/interpreter/runtime | | | | | |
| SDK/build tool | | | | | |
| Package manager | | | | | |
| Formatter | | | | | |
| Linter/type checker | | | | | |
| Test runner | | | | | |
| Debugger/profiler | | | | | |
| Static/security analyzer | | | | | |

## Compatibility and safety
- Android API / ABI / architecture:
- Windows support (future, separately tested):
- CPU/RAM/storage/thermal/battery profile:
- Offline behavior and network destinations:
- Telemetry/data collection:
- Sandbox commands and allowed paths:
- Explicitly denied commands and capabilities:
- Resource/time limits and cleanup:
- Known security advisories and update policy:
- Dependency/transitive dependency and SBOM links:

## Verification corpus
- Syntax/parse sample IDs:
- Compile/build sample IDs:
- Unit/integration sample IDs:
- Negative/error/debug sample IDs:
- Security and dependency tests:
- Version/dialect compatibility matrix:
- Exact command, environment, exit code and evidence:
- Regressions/known limitations:
- Reviewer and owner approval:

## Change and rollback
- Added/updated/deprecated timestamp (Asia/Kolkata):
- Previous pack/toolchain version:
- New pack/toolchain version:
- Files changed:
- Related requirement/research/decision/test IDs:
- Commit/PR:
- Rollback:
- Final truthful capability level and evidence:


## Runtime packaging and action contract (required before approval)

- Execution model: INTERPRETER / COMPILER / TRANSPILER / QUERY_ENGINE / FORMAT_ONLY / STATIC_ANALYSIS / BUILD_HOST_ONLY / SOURCE_ONLY.
- Independent capability flags: detect / parse / highlight / explain / generate / complete / format / lint / type-check / build / run / test / debug / profile / package.
- Android app module and plugin application point:
- Build-time plugin and exact version:
- Interpreter/compiler/runtime and exact language version:
- Source paths and packaged asset paths:
- Package lockfile / wheels / native dependencies:
- Build-host prerequisites:
- minSdk / target SDK / supported ABIs:
- Per-ABI output size and checksum evidence:
- Distribution method and Google Play policy review:
- Execution worker / isolated-process proof:
- Typed actions and allowlisted arguments:
- Network / permission / filesystem / Vault / credential boundary:
- CPU / RAM / time / output / temp-storage budget:
- POCO M6 5G build and benchmark evidence:
- API/OEM compatibility evidence:
- SBOM / license / CVE / rollback evidence:

## Mandatory non-approval states

Use NOT_RESEARCHED, RESEARCHED_CANDIDATE, APPROVAL_PENDING, BUILD_TEMPLATE_ONLY, NOT_INSTALLED, NOT_TESTED, VERIFIED or REJECTED explicitly. A Gradle snippet, manifest or Python source fixture does not mean the runtime is installed.
