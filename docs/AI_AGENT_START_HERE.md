# MARK 37 — JARVIS AI-Agent Start Here

**Purpose:** The canonical onboarding, reading-order, document-authority and conflict-resolution guide for any AI agent entering this repository.  
**Project:** MARK 37 — JARVIS Independent Personal AI System  
**Repository:** https://github.com/thevloger2024/JARVIS  
**Timezone for records:** Asia/Kolkata (+05:30)  
**Status:** Documentation/navigation policy; not application implementation.

> Read this guide after the root `AGENTS.md`, `PROJECT_RULES.md`, `MARK_PROJECT_REGISTRY.md` and `README.md`. Do not begin a code change using only chat memory, a branch name or one convenient plan file.

## 1. The mandatory entry route

Use this order. It is designed to orient a new agent without forcing it to read every historical log or every screen specification before understanding the project.

| Order | File | Why it is read |
|---:|---|---|
| 1 | `AGENTS.md` | Mandatory AI operating instructions and safety checks |
| 2 | `PROJECT_RULES.md` | Hard project boundaries, isolation, privacy, power and truthfulness |
| 3 | `MARK_PROJECT_REGISTRY.md` | Confirms project identity as MARK 37 — JARVIS |
| 4 | `README.md` | Human-readable project overview and links |
| 5 | This file — `docs/AI_AGENT_START_HERE.md` | Reading order, document ownership, authority and task routing |
| 6 | `docs/MASTER_PLAN.md` | Product vision, sequence and global constraints |
| 7 | `docs/REQUIREMENTS.md` | Compact requirement-group index |
| 8 | `docs/REGISTRIES/OWNER_REQUIREMENTS_REGISTER.md` | Canonical detailed owner requirement IDs and acceptance evidence |
| 9 | `docs/ARCHITECTURE.md` | High-level architecture and boundaries |
| 10 | `docs/TREES/00_TREE_INDEX.md` and `docs/TREES/SYSTEM_COVERAGE_MATRIX.md` | Complete subsystem map and requirement-to-document crosswalk |
| 11 | Relevant dedicated trees and specialized plans | Exact design for the task being performed |
| 12 | Relevant registries, research and source evidence | Current inventory and why a tool/model/approach is or is not accepted |
| 13 | Current Git state and operational logs | Recent changes, decisions, bugs, tests, branches and PRs |

For a substantial or cross-cutting change, read all relevant trees and plans, not just the first matching file. The combined system/UI specification is a deep reference; it is not a substitute for the dedicated tree index or the specialized plan.

## 2. Source-of-truth and document ownership

| Concern | Canonical source | Supporting/summary sources |
|---|---|---|
| Project identity and isolation | `MARK_PROJECT_REGISTRY.md`, `PROJECT_RULES.md` | `README.md`, `docs/MASTER_PLAN.md` |
| AI agent instructions | `AGENTS.md` | This guide |
| Product vision and major sequence | `docs/MASTER_PLAN.md` | `docs/ROADMAP.md` |
| Owner requirement wording and IDs | `docs/REGISTRIES/OWNER_REQUIREMENTS_REGISTER.md` | `docs/REQUIREMENTS.md` (grouped summary only) |
| Approved project decisions | `docs/LOGS/DECISION_LOG.md` | Timestamped superseding notes in the relevant plan/audit |
| Architecture boundaries | `docs/ARCHITECTURE.md` | Relevant dedicated trees |
| UI/page/navigation/action design | `docs/TREES/PAGE_TREE.md`, `BOTTOM_NAVIGATION_TREE.md`, `BUTTON_ACTION_TREE.md`, `INTERFACE_COMPONENT_TREE.md` | `docs/UI_INFORMATION_ARCHITECTURE.md`, combined specification |
| All subsystem trees | `docs/TREES/00_TREE_INDEX.md` | `docs/TREES/JARVIS_COMPLETE_SYSTEM_TREES_AND_UI_PLAN.md` |
| Requirement-to-tree coverage | `docs/TREES/SYSTEM_COVERAGE_MATRIX.md` | Owner requirement register |
| Current agents and their names | `docs/REGISTRIES/AGENT_REGISTRY.md` | `docs/TREES/AGENT_TREE.md` |
| Current feature status | `docs/REGISTRIES/FEATURE_REGISTRY.md` plus evidence in `docs/LOGS/TESTING_HISTORY.md` | Feature plans and tree maps |
| AI models and actual install state | `docs/REGISTRIES/AI_MODEL_REGISTRY.md`, `INITIAL_AI_BASELINE.md` | Model/data tree |
| Tool/framework research | `docs/REGISTRIES/TOOL_RESEARCH_REGISTER.md` | `docs/RESEARCH/TOOL_RESEARCH_REGISTER.md` is a pointer to the canonical register |
| Tool/dependency inventory and licenses | `docs/REGISTRIES/TOOL_REGISTRY.md`, `TOOL_DEPENDENCY_REGISTRY.md`, `DEPENDENCY_SBOM.md`, `ASSET_LICENSE_REGISTER.md` | `LICENSES_AND_ATTRIBUTIONS.md` |
| Permission and network state | `docs/REGISTRIES/PERMISSION_REGISTRY.md`, `API_AND_NETWORK_REGISTER.md` | Android permission matrix and permission/network trees |
| Research sources and findings | `docs/RESEARCH/SOURCE_CATALOG.md`, `RESEARCH_REGISTER.md`, `RESEARCH_SESSION_LOG.md` | Findings, accepted/rejected options and backlog |
| Current version history | `docs/VERSION_HISTORY.md` | `docs/LOGS/VERSION_HISTORY.md` is only a pointer |
| Complete document catalog | `docs/INDEX.md` | README overview |
| Historical changes and evidence | Append-only files in `docs/LOGS/` | Git commits and PRs are external corroborating evidence |

A summary document must not silently redefine a canonical register. When a plan references a registry, use the registry for current entries and the plan for design intent.

## 3. Document authority and conflict resolution

Apply this order when two files appear to disagree:

1. **Hard safety, privacy and repository-isolation rules** in `PROJECT_RULES.md` and applicable security policy remain mandatory. Do not weaken them silently.
2. **The latest explicit owner instruction** controls product intent when it does not violate a hard boundary. Capture any durable new request in the owner requirement register and coverage matrix.
3. **Approved entries in `DECISION_LOG.md`** govern previously settled project decisions. A proposed idea or candidate note is not an approved decision.
4. **The owner requirement register** is authoritative for requirement IDs and acceptance evidence; `REQUIREMENTS.md` is a grouped summary.
5. **The specialized plan and dedicated tree for a domain** govern its design details. The master plan provides global intent, not every low-level decision.
6. **Registries** govern current agent, feature, model, tool, dependency, permission, network and asset inventory.
7. **Testing history** governs what has actually been tested. A plan, tree, code label, screenshot or branch name is not test evidence.
8. **Append-only logs** preserve history. The newest timestamped correction supersedes older status text; old entries are not deleted or silently rewritten.
9. If the conflict remains unresolved, stop that part of the task, record both file paths and the exact conflict, and request a decision. Do not invent a reconciliation.

## 4. Task-based reading routes

| Task | Read before making a change |
|---|---|
| Any repository task | Root files; this guide; Master Plan; requirements; owner register; Decision Log; relevant Change Audit, Session Log and Testing History |
| UI / page / layout | Page Tree; Bottom Navigation Tree; Button/Action Tree; Interface/Component Tree; UI Information Architecture; Compatibility/Accessibility Tree; combined specification |
| Android platform / background | Architecture; Android Lifecycle Plan; Device Compatibility; Device Audit Template; Permission Matrix; Permission/Capability Tree; Service/Runtime Tree; Power Tree |
| AI / local models | Model/Data Tree; AI Model Registry; Initial AI Baseline; Network/MCP/Tool Tree; API and Network Register; Tool Research Register; Dependency SBOM; license register |
| Voice / language | Voice/Language/Audio Tree; Voice and Language Plan; Compatibility/Accessibility Tree; model/tool/source records; language test strategy |
| A-07 coding agent / language packs | Agent Registry; the three coding trees; A-07 plan; Language Pack Catalog; Tool Research Register; Dependency SBOM; Security and Test Trees |
| Google AI Studio Android app | [Android master plan](ANDROID/GOOGLE_AI_STUDIO_ANDROID_APP_MASTER_PLAN.md); [starter prompt](ANDROID/GOOGLE_AI_STUDIO_MASTER_BUILD_PROMPT.md); [acceptance matrix](ANDROID/ANDROID_IMPLEMENTATION_ACCEPTANCE_MATRIX.md); [Android implementation tree](TREES/ANDROID_IMPLEMENTATION_TREE.md); Android SDK/permission/lifecycle plans; current AI Studio source records |
| Notifications | Notification Tree; Notification Plan; Permission Matrix; Permission Registry; Device Capability Tree |
| Memory / tasks / data | Memory/Knowledge Tree; Task Orchestration Tree; Database/Storage Lifecycle Tree; Data Lineage Register; Security/Privacy Tree |
| Power / recovery / repair | Power Tree and Power Plan; Recovery Tree and Recovery/Reboot Plan; Self-Repair Plan; Security Tree; Test Tree; Git Policy |
| Research / dependencies | Research Backlog; Research Register; Source Catalog; Research Session Log; accepted/rejected findings; Tool Research and Dependency Registries |
| Release / Git changes | Repository Git Policy; Build/Release/Delivery Tree; Release Checklist; Changelog; Change Audit; Testing History; current branch/PR/commit status |

## 5. Required evidence chain for every feature

Every feature must be traceable through:

`Owner request → JREQ ID → research/source IDs → approved decision → page/action ID → agent/service/model/tool → data boundary → exact code/config files → test IDs and results → change audit → commit/PR/release`

If a link in this chain is missing, mark the feature PLANNED, IMPLEMENTED or BLOCKED as appropriate; never mark it VERIFIED.

### Feature-state definitions

- **PLANNED:** documented idea/design; no working implementation claim.
- **IMPLEMENTED:** code exists; required testing is not complete.
- **TESTED:** required automated tests passed with recorded commands and evidence.
- **VERIFIED:** required tests plus actual target-device/acceptance evidence passed.
- **BLOCKED:** a named OS/OEM/hardware/permission/tooling constraint prevents the intended behavior; the limitation and fallback are documented.
- **CANDIDATE / RESEARCH_REQUIRED:** a tool, model, language runtime or dependency is under investigation; it is not approved or installed.

## 6. Mandatory change procedure

Before editing:

1. Verify repository is `thevloger2024/JARVIS`; inspect current branch, base SHA, working state, open PRs and recent commit history.
2. Read the affected requirements, decisions, plan/tree, registries and current test/bug history.
3. Identify every exact file that needs changing. Preserve unrelated work and existing workflows.
4. Check whether the request changes a requirement, decision, permission, network route, model, dependency, data schema or user-visible action. Update the canonical records if so.

After editing:

1. Update the specialized plan/tree and cross-reference matrix.
2. Update `docs/INDEX.md` for every new, moved or renamed document; keep README's entry links and proposed FILE_TREE in sync.
3. Update the affected registries and requirement summary.
4. Append timestamped entries to `CHANGELOG.md`, `CHANGE_AUDIT.md`, `SESSION_AND_WORK_LOG.md` and `TESTING_HISTORY.md`; update bug/repair/recovery/Git logs when applicable.
5. Verify every local Markdown link, document-catalog entry, requirement ID, tree row, agent/feature registry reference and current status.
6. Run relevant tests; report documentation checks separately from app tests. Do not claim a build when no build files exist.
7. Commit on a dedicated JARVIS branch, open one coherent PR, record the exact SHA/PR, and do not merge main/release without owner approval.

## 7. Current verified repository baseline

Snapshot checked: 2026-12-24, Asia/Kolkata. Main head before this Android planning branch: 8980cab243ee072bc99c91bf50b6db1595557a58. Recursive tree: 102 file blobs / 18 directory entries; not truncated.

- The latest coding-agent expansion provides 27 subsystem trees and JREQ-001–JREQ-064, but its index contains an old 25-tree block, a repeated tree row and a duplicate JREQ-051 wording. This alignment patch consolidates the duplicate coding-agent requirement and establishes JREQ-065 for the Android app delivery plan.
- After this documentation plan, the expected catalog is 28 unique subsystem trees and 65 unique requirement IDs.
- The Android app does not exist yet: no AndroidManifest, Gradle build, Kotlin/Compose app source, APK/AAB, installed local AI model or working permission/service integration.
- The Google AI Studio product/docs were researched for this plan. AI Studio has not generated JARVIS app source in this change.
- The historical reference device is vivo T1x V2143 / Android 13 / 4 GB RAM / 128 GB storage; it is not a current verified device audit.
- GitHub main is the only source baseline. All app planning changes are on a dedicated JARVIS branch; main remains unchanged until review/merge.

## 8. Non-negotiable product boundaries

- JARVIS is independent. Never inspect another MARK project for code/data reuse; never modify any other repository.
- Android first; Windows later, only after Android stability and owner acceptance.
- No hosted AI inference API and no silent cloud fallback.
- Hindi, English and Hinglish are mandatory product-language goals.
- Background and lock-screen features must obey Android/OEM limits and actual permissions.
- Power conservation is a top-level design goal; measure it instead of making claims.
- Use restrained Liquid Glass surfaces only, not sci-fi/futuristic visual styling.
- Recovery means safe JARVIS component recovery, never device factory reset, data wipe or blind mass update.
- No secrets, private voice samples or biometric content in public Git.

## 9. Coding-agent learning boundary

A-07 may build an auditable project-local memory of validated coding lessons: reproducible fixes, compiler/test errors, root causes, accepted patterns and the tests that verified them. This is **not** automatic training of model weights or permission for the agent to rewrite its own executable source. A lesson is reusable only when its source, language/tool version, test evidence, confidence and review state are recorded. No learning/code is imported from another MARK repository.

For the complete A-07 plan, see [the Coding Agent and Learning Plan](CODING/CODING_AGENT_AND_LEARNING_PLAN.md). For the native Android implementation route, use the Google AI Studio plans linked in docs/INDEX.md.

## 10. Keep this guide current

When the project adds or renames a requirement, tree, agent, feature, plan, registry or workflow, update the relevant row in this guide's source-of-truth tables and task routes along with `docs/INDEX.md`, `docs/TREES/00_TREE_INDEX.md` and the relevant registries. This guide should remain the first route a newly connected AI agent follows.


## 11. Android Coding Studio and current eligibility correction — 2026-12-25

This section supersedes the older current-state snapshot in section 7 where counts, device priority and development-tool eligibility differ.

- Current main baseline at this work start: d9fd3862219c3c030c02337705ba095457a55b22. JREQ-001–JREQ-066 and 28 subsystem trees were present before JREQ-067 was added on the feature branch.
- The active feature branch adds JREQ-067 and the 29th subsystem tree for Android code execution/runtime. Re-check current Git refs rather than reusing this SHA after merge.
- POCO M6 5G is the first physical-device target; exact RAM, storage, ABI, Android/API, HyperOS and patch level must be audited from the device.
- Read these before implementing A-07 Android coding features: ANDROID_RUNTIME_AND_LANGUAGE_PACK_IMPLEMENTATION_PLAN.md, ANDROID_LANGUAGE_TOOLCHAIN_BUNDLE_MATRIX.md, TOOL_AND_FEATURE_IMPLEMENTATION_MAP.md, PYTHON_ANDROID_RUNTIME_INTEGRATION.md, NATIVE_ANDROID_CODE_STUDIO_IMPLEMENTATION_SPEC.md and TREES/CODING_EXECUTION_RUNTIME_TREE.md.
- Machine-readable catalog: toolchains/catalog/language-packs.json. All 65 entries start at L0 / not installed / not verified; each language/version/runtime needs separate proof.
- Python/Chaquopy 17.2.0 + Python 3.13 is a candidate. Git contains its manifest/template/fixtures, not the Python runtime binary. APK packaging and POCO validation are still pending.
- Google AI Studio is an 18+ service (SRC-053). Its prompt and direct use are ON HOLD for this teen owner. Do not provide access steps, bypass age eligibility or use another person's account. Use the tool-neutral native Android implementation contract instead.
- No Android app module, APK/AAB, runtime, compiler, model or execution sandbox is currently claimed built/installed by the documentation branch.


## 12. Three-phase AI brain / SD portability / voice task route — 2026-12-25

This is the current superseding owner scope; it preserves the older history above while updating the current state.

Before any implementation in this area, read:
1. [Exactly three-phase master plan](PHASES/THREE_PHASE_MASTER_PLAN.md) — sole top-level delivery structure, 150 planned test cases, card layout, APK rules, voice/device identity and test gates.
2. [On-device AI engine, SD and voice research](RESEARCH/ON_DEVICE_AI_ENGINE_SD_CARD_VOICE_RESEARCH.md) — current research sources and candidate limitations.
3. [AI Brain / engine / SD storage tree](TREES/AI_BRAIN_ENGINE_STORAGE_TREE.md) — canonical subsystem map.
4. [AI Model Registry](REGISTRIES/AI_MODEL_REGISTRY.md), [Tool Research Register](REGISTRIES/TOOL_RESEARCH_REGISTER.md), [Source Catalog](RESEARCH/SOURCE_CATALOG.md), [Voice plan](VOICE/VOICE_AND_LANGUAGE_PLAN.md), [Memory tree](TREES/MEMORY_KNOWLEDGE_TREE.md), [Database schema](DATA/DATABASE_SCHEMA.md), [Permission Registry](REGISTRIES/PERMISSION_REGISTRY.md), and [Android Permission Matrix](ANDROID/PERMISSION_MATRIX.md).

Current correction: 30 dedicated trees and 78 owner requirements (JREQ-001–JREQ-078). There are exactly three phases: Phase 1 Python Mind + Local AI Engine; Phase 2 Native Android + SD-Card Portability + Voice/Device Identity; Phase 3 Full Integration + Cross-Device Verification + Release. Older P0–P10 labels are work-items only. No fourth phase.

No owner voice asset or the two Hugging Face TTS voice models were identified in the current tracked JARVIS tree. Do not guess them or substitute other voices. SD-card capacity and exact phone/SoC/ABI remain unaudited. No features/models are removed due to these unknowns.

Google AI Studio remains ON HOLD under SRC-053 eligibility rules. Do not create or use an AI Studio prompt/access workflow. Use the tool-neutral native implementation contract. Current work is documentation/research only; no app source, APK or phase tests are claimed complete.


## 13. Optional HeyGen voice-provider update — 2026-12-25

The current canonical register now also includes **JREQ-082** and **ASSET-013** for a separate optional HeyGen cloud-TTS adapter. Review `voice-kit/HEYGEN_OPTIONAL_CLOUD_MODULE.md`, `docs/REGISTRIES/API_AND_NETWORK_REGISTER.md` and `docs/REGISTRIES/ASSET_LICENSE_REGISTER.md` before touching it. This module remains disabled by default, is not the offline Main Assistant, and is not wired to Android. It needs explicit approval of response-text transmission and separate Android network/security review. The current register scope is 82 requirements (JREQ-001–JREQ-082); the older counts above are historical checkpoints. Google AI Studio remains ON HOLD under SRC-053.
