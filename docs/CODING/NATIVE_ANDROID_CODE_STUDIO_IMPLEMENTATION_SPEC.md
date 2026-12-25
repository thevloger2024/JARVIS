# Native Android Code Studio — Tool-Neutral Implementation Contract

This is the canonical implementation contract for an eligible Android developer or coding agent. It is **not a Google AI Studio prompt** and does not authorize use of any age-restricted development service.

## Required product areas

1. **Home / Projects:** recent projects, create/import, starter templates, language and tool availability.
2. **Editor:** native Android text editor, tabs, file explorer, line numbers, selection, undo/redo, find/replace, accessibility and Hindi/English UI.
3. **Language Packs:** catalog, pack details, exact version, compatibility, capability level, install/approval status, license, storage and update history.
4. **Assistant:** explain, generate, refactor, debug and test suggestions using only an approved local model; each suggestion creates a reviewable patch.
5. **Diagnostics:** parser errors, formatter, linter, type checker, build errors and source locations with severity.
6. **Run Center:** only approved language packs; explicit Run/Stop, progress, bounded output, cancellation and test report. No arbitrary shell.
7. **Tutor:** Hindi/English/Hinglish, beginner-to-advanced lessons, examples, exercises, hints and verified skill progress.
8. **Version & License Center:** dependency manifest, SBOM, licenses, checksums, security updates, storage and rollback.
9. **Privacy / Permissions:** default no network, no Vault access, no contacts/media/microphone access for code runner, transparent approval and revocation.
10. **Git:** JARVIS repository only, branch preview, diff, tests, commit/PR; no auto-merge to main.

## Mandatory generation/build constraints

- Native Kotlin + Jetpack Compose application; not a React website, browser app or WebView wrapper.
- Do not add Firebase AI Logic, hosted Gemini inference, remote coding APIs, cloud memory or telemetry.
- Do not include API keys or secrets.
- No runtime downloading of DEX/JAR/native libraries or arbitrary language executables.
- Add a tool only after pack manifest, source/license, exact version, ABI/API, resource limits, SBOM and test corpus exist.
- Python integration must follow the toolchains/python manifest/template; it is not approved merely because those files exist.
- The execution broker must mediate all tool actions; the local model cannot call shell or file APIs directly.
- Keep the app usable for read/explain/edit when a runtime is unavailable; disable only execution-specific features.
- Add tests for each visible control; no placeholder buttons or fake execution output.
- Update requirements, trees, registries, index, changelog, audit and test history with every change.

## Acceptance gate

Do not mark the feature as IMPLEMENTED until real Android source exists and clean build/lint/unit/UI tests pass. Do not mark it TESTED until a named emulator/device run is recorded. Do not mark it VERIFIED until POCO M6 5G and additional OEM/API lanes meet the evidence criteria. The current repository state remains planning plus candidate packaging metadata.


## 11. Developer Environment / Terminal Console — JREQ-081 (PLANNED)

Add a native Code Studio area for a JARVIS-owned workspace, typed allowlisted command console, bounded job output/progress/cancel and Git change/branch/sync panels. The command parser must reject shell operators and unknown commands; do not invoke an unrestricted shell. Use the app-private workspace as the live Git worktree. Git operations go through the Git workflow coordinator, protected credential broker, explicit preflight and owner approval. Preserve the current rule: Git status/fetch preview/diff are read-first; commit/push/PR require exact diff and tests; pull previews changes and blocks dirty/conflicting state; no force-push or auto-merge. The full contract is in [the Developer Environment + Git plan](TERMUX_STYLE_DEVELOPER_ENVIRONMENT_AND_GIT_PLAN.md). This remains PLANNED until code and test evidence exist.
