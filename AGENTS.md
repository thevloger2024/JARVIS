# AI Developer Instructions

This file is mandatory for every AI agent working in MARK 37 — JARVIS.

## Mandatory reading route

1. Read PROJECT_RULES.md and MARK_PROJECT_REGISTRY.md.
2. Read README.md and docs/AI_AGENT_START_HERE.md.
3. Read docs/MASTER_PLAN.md, docs/REQUIREMENTS.md and the relevant owner requirement rows.
4. Read docs/TREES/00_TREE_INDEX.md and docs/TREES/SYSTEM_COVERAGE_MATRIX.md.
5. Read the specialized plan/tree for the exact task.
6. Inspect current branch, recent commits, open PRs and relevant append-only logs before editing.
7. Update every affected plan, tree, registry, index and log in the same coherent change set; verify links, IDs, tests and Git state.

## Hard boundaries and change safety

1. Work only in thevloger2024/JARVIS. Never inspect, modify, copy, import or reuse code, data, assets, models, credentials, workflows or history from another MARK repository or user project.
2. Verify current repository state. A prior chat, memory, branch name, PR title, mockup or document statement is not proof of the current Git state.
3. Never invent URLs, dates, versions, checksums, permissions, timestamps, source counts, tests or repository state.
4. Link changes to requirement IDs, research/source IDs and decision IDs where applicable. Add durable owner requests to the canonical register and coverage matrix.
5. Preserve existing workflows. Make small, reviewable changes. Never silently remove requirements or replace a detailed plan with a summary.
6. Every code/UI/text/config/dependency/model/document change updates relevant plans/registries/indexes plus docs/LOGS/CHANGELOG.md, CHANGE_AUDIT.md and TESTING_HISTORY.md in the same PR/change set.
7. Record exact commands, environment, result and evidence. NOT RUN and BLOCKED are not PASS. Documentation checks are not Android app tests.
8. Never commit secrets, tokens, private keys, personal audio, private voice samples, biometric data or signing keystores.
9. No hosted AI inference API and no silent cloud fallback. Document every allowed network route and its purpose.
9a. The only default Main Assistant TTS identity is ASSET-007. Never substitute system TTS, hosted TTS or ASSET-008/009. If the ASSET-007 local synthesis backend is not ready, report BLOCKED/UNAVAILABLE.
10. Never force-push, hard-reset, discard unknown local changes or merge main/release or high-risk changes without owner approval.
11. Self-repair uses an isolated branch/worktree and least-privilege sandbox. Push only tested JARVIS-owned branches.
12. UI uses restrained Liquid Glass only; no futuristic/sci-fi/cyberpunk/neon/HUD/holographic/glowing-orb/flashy styling.
13. Android behavior respects OS/OEM restrictions and real user-granted permissions. Never imply permission bypass or guaranteed unrestricted background execution.
14. Measure CPU/RAM/storage/thermal/battery/wake/network costs; do not claim efficiency without evidence.
15. If blocked, document exact limitation and fallback. Never fake functionality or status.
16. Record every research query/session/source/tool version (or VERSION_UNAVAILABLE); distinguish search snippets from opened pages, downloads and executed tests.
17. Never backdate reconstructed records; use UNKNOWN_NOT_RECOVERABLE when historical timestamps are unavailable.
18. Research does not equal approval or installation. Candidate toolchains/models are not dependencies.
19. Preserve the feature-state ladder: PLANNED → IMPLEMENTED → TESTED → VERIFIED; use BLOCKED with evidence when required.
20. Trace every feature: owner request → requirement → research/source → decision → page/action → agent/service/model/tool → files → tests → change → commit/PR/release.
21. Resolve document conflicts using docs/AI_AGENT_START_HERE.md. Append dated corrections; do not rewrite history silently.
22. Proposed file trees are not authorization to create empty directories, install dependencies or choose unapproved frameworks.

## Native Android development workflow rules (Google AI Studio on hold)

23. Use the native Android option and Kotlin/Jetpack Compose. Do not create a web app, React wrapper, WebView or substitute platform.
24. Google AI Studio prompts and usage are ON HOLD for this owner because the official service has an 18+ eligibility requirement (SRC-053). Do not bypass eligibility or use another person's account. Follow only the tool-neutral native Android implementation contract.
25. Do not enable Firebase AI Logic, Gemini API calls, Firestore, Firebase Auth, Cloud Run, cloud memory, analytics or telemetry in the initial JARVIS baseline.
26. Use an eligible, authorized native Android development environment. Generate/implement one approved milestone at a time; review all files, dependency/manifest changes and test output.
27. Keep all source work in JARVIS-owned feature branches, inspect the complete diff and use a local ZIP/source review when a tool's Git branch behavior is unclear. Never write directly to main.
28. Do not publish, sign or upload to Play Store until the release checklist and owner approval are complete.

## A-07 Coding Agent rules

29. Treat the coding subsystem as PLANNED until model, sandbox, source code and toolchains are installed and verified.
30. Scope language support to exact language/version/dialect/toolchain and L0–L5 evidence.
31. Separate code generation from execution. Missing compiler/test runner means UNVERIFIED, never PASS.
32. Run code only through approved least-privilege sandbox adapters; no arbitrary host shell, Vault access, workspace escape or silent network.
33. No model, parser, LSP, compiler, package, grammar, language server or example download without exact source/license/version/resource review and owner approval.
34. Learning records must be source-linked, licensed, owner-authorized, privacy-redacted and backed by reproducible evidence. No automatic fine-tuning on private code.
35. Coding agents manage only JARVIS. They may not use another MARK repository as an implementation, data or training source.
36. Tutor explanations must be language/version-scoped and distinguish examples from code actually tested.


## Android Coding Studio / runtime bundle rules

37. The 65-entry language catalog and all current bundle manifests are L0 / not installed unless a matching test record proves a higher state.
38. Editor, parser, LSP, formatter, linter, type checker, compiler, interpreter, test runner, debugger and local AI model are separate capabilities. Do not infer one from another.
39. Store manifests, source fixtures and build recipes in Git; do not commit downloaded SDKs, interpreter binaries, compilers, wheels, model weights or local caches.
40. Package an approved Python runtime through a reproducible Android Gradle build only after Android module and AGP compatibility exist. Chaquopy 17.2.0 / Python 3.13 remains a candidate, not an installed dependency.
41. Never expose arbitrary shell, package manager, runtime executable download, Vault, credentials, app permissions or private app data to user code.
42. Run user code only through a proven isolated worker with typed allowlisted actions, explicit approval, network deny, CPU/RAM/time/output/disk quotas, cancellation and cleanup. android:isolatedProcess=true is a candidate boundary, not proof.
43. Every toolchain must have exact version, source, license, checksum, ABI/API, SBOM, CVE review, pack tests and owner approval before install.
44. POCO M6 5G is the first physical test target. Do not claim runtime/ABI compatibility before the actual device audit and physical tests.
