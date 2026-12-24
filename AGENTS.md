# AI Developer Instructions

This file is the mandatory entry point for every AI agent working in MARK 37 — JARVIS.

## Mandatory reading route
1. Read `PROJECT_RULES.md` and `MARK_PROJECT_REGISTRY.md`.
2. Read `README.md` for the project overview.
3. Read `docs/AI_AGENT_START_HERE.md` for the canonical reading order, source-of-truth hierarchy, task routes and current verified state.
4. Read `docs/MASTER_PLAN.md`, `docs/REQUIREMENTS.md` and the relevant rows in `docs/REGISTRIES/OWNER_REQUIREMENTS_REGISTER.md`.
5. Read `docs/TREES/00_TREE_INDEX.md` and `docs/TREES/SYSTEM_COVERAGE_MATRIX.md`; then read the relevant dedicated trees and specialized plans.
6. Before editing, inspect the current branch, recent commits, open PRs, `docs/LOGS/DECISION_LOG.md`, `CHANGELOG.md`, `CHANGE_AUDIT.md`, `SESSION_AND_WORK_LOG.md` and `TESTING_HISTORY.md`.
7. After editing, update every affected plan, tree, registry and index plus append-only logs in the same change set. Verify links, requirement coverage and Git state before reporting.

## Non-negotiable execution rules
1. Work only in `thevloger2024/JARVIS`. Never inspect, modify, copy, import or reuse source code, data, assets, models, credentials, workflows or history from another MARK repository or user project.
2. Never assume a prior chat, memory, branch name, PR title, mockup or documentation sentence proves current repository state. Verify the current ref and file contents.
3. Never invent URLs, publication dates, versions, checksums, permissions, timestamps, tests, source counts or repository state.
4. Link each change to requirement IDs, research/source IDs and decision IDs where applicable. New owner requirements must be added to the owner register and coverage matrix.
5. Make the smallest safe change; preserve verified workflows. Never silently drop requirements or replace a detailed plan with a summary.
6. Every code/UI/text/config/dependency/model/documentation change updates relevant plans/registries/indexes and `docs/LOGS/CHANGELOG.md`, `CHANGE_AUDIT.md` and `TESTING_HISTORY.md` in the same PR/change set.
7. Record exact test command, environment, result and evidence. Skipped tests are NOT PASSES. Documentation checks are not Android app tests.
8. Never commit secrets, tokens, private keys, personal audio, private voice samples or biometric data.
9. No hosted AI inference API and no silent cloud fallback. Document every allowed network route and its purpose.
10. Never force-push, hard-reset, discard unknown local changes or merge a high-risk/main change without owner approval.
11. Self-repair must use an isolated branch/worktree and least-privilege sandbox; push only tested JARVIS-owned branches.
12. UI: restrained Liquid Glass only; no futuristic/sci-fi/cyberpunk/neon/HUD/holographic/glowing-orb/flashy styling.
13. Android behavior must respect OS/OEM restrictions and real user-granted permissions.
14. Measure CPU/RAM/battery/wake/network costs before claiming efficiency.
15. If blocked, document the exact limitation and fallback; never fake functionality or status.
16. Record every research query/session/source/tool version (or `VERSION_UNAVAILABLE`); distinguish search-only snippets from opened sources and downloaded artifacts.
17. Never backdate reconstructed records; use `UNKNOWN_NOT_RECOVERABLE` for unavailable historical times.
18. Research does not equal approval or installation. Candidate toolchains/models are not dependencies.
19. Preserve the feature state ladder: PLANNED → IMPLEMENTED → TESTED → VERIFIED; use BLOCKED with evidence where needed.
20. Trace every feature: owner request → requirement → research/source → decision → page/action → agent/service/model/tool → files → tests → change → commit/PR/release.
21. When documents conflict, follow the conflict-resolution order in `docs/AI_AGENT_START_HERE.md`; do not guess. Record a dated correction rather than rewriting append-only history.
22. The proposed Android source/file tree is not an instruction to create empty directories or select unapproved frameworks. Read the coding plan and tool research before selecting any runtime.
13. Android behavior respects OS/OEM restrictions and permissions.
14. Measure CPU/RAM/battery/wake/network costs.
15. If blocked, document exact limitation and fallback; never fake functionality.
16. Record every research query/session/source/tool version (or VERSION_UNAVAILABLE).
17. Count opened URLs, search-only URLs and domains separately.
18. Never backdate reconstructed records; use UNKNOWN_NOT_RECOVERABLE for missing historical times.
19. Research does not equal approval or installation.
20. Trace every feature: requirement → research → source → decision → files → tests → commit/PR.


## A-07 Coding Agent and Language Pack rules

21. Treat the coding subsystem as PLANNED until source code, local model, sandbox and toolchains are actually implemented and verified.
22. Use the canonical catalog and pack manifest; every claim is scoped to language/version/dialect/toolchain and L0–L5 evidence level.
23. Separate code generation from execution. Missing compiler/test runner means UNVERIFIED, never PASS.
24. Run commands only through approved, least-privilege sandbox adapters; no arbitrary host shell, credential/Vault access, workspace escape or silent network.
25. Do not install/download code models, parsers, language servers, compilers, packages or examples without exact license/version/resource review and owner approval.
26. Coding memory may contain only source-linked, licensed, owner-authorized and privacy-redacted learning records; no automatic fine-tuning on private code.
27. JARVIS may manage only its own repository. Do not inspect, modify, copy from or use another MARK repository as an implementation source.
28. Tutor explanations must be accurate, language/version scoped and distinguish examples from tested code.
