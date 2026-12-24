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
