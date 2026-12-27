# JARVIS System Tree Index

**Status:** PLANNED design baseline; trees describe intended scope, not existing Android source.  
**Combined reference:** [Complete system/UI specification](JARVIS_COMPLETE_SYSTEM_TREES_AND_UI_PLAN.md).  
**Requirement crosswalk:** [System coverage matrix](SYSTEM_COVERAGE_MATRIX.md).  
**AI-agent route:** [AI_AGENT_START_HERE.md](../AI_AGENT_START_HERE.md).

## Canonical subsystem tree map

| # | Subsystem | Dedicated document | Coverage |
|---:|---|---|---|
| 01 | UI pages/screens | [PAGE_TREE.md](PAGE_TREE.md) | First run and all current page areas |
| 02 | Primary navigation | [BOTTOM_NAVIGATION_TREE.md](BOTTOM_NAVIGATION_TREE.md) | Five destinations, More menu and global entries |
| 03 | Buttons/actions | [BUTTON_ACTION_TREE.md](BUTTON_ACTION_TREE.md) | Stable action IDs, preconditions, risk and outcomes |
| 04 | Interface/components | [INTERFACE_COMPONENT_TREE.md](INTERFACE_COMPONENT_TREE.md) | App shell, accessible controls and states |
| 05 | Agents/supervisors | [AGENT_TREE.md](AGENT_TREE.md) | Main JARVIS, supervisors and 22 specialists |
| 06 | Proposed source/file layout | [FILE_TREE.md](FILE_TREE.md) | Android source, tests, tools, models, docs and CI |
| 07 | Runtime/services | [SERVICE_RUNTIME_TREE.md](SERVICE_RUNTIME_TREE.md) | Lifecycle, orchestration, local AI, voice and background |
| 08 | Permissions/capabilities | [PERMISSION_CAPABILITY_TREE.md](PERMISSION_CAPABILITY_TREE.md) | Runtime/special access, grants and denied fallbacks |
| 09 | Local data/models | [MODEL_DATA_TREE.md](MODEL_DATA_TREE.md) | Data contracts, model manifests, provenance and privacy |
| 10 | Notifications | [NOTIFICATION_TREE.md](NOTIFICATION_TREE.md) | Incoming phone notifications and outgoing JARVIS alerts |
| 11 | Power/sleep | [POWER_TREE.md](POWER_TREE.md) | Deep Sleep, Watch, Active, Task and Recovery modes |
| 12 | Recovery/self-repair | [RECOVERY_TREE.md](RECOVERY_TREE.md) | Diagnostics, checkpoints, least-destructive repair and approval |
| 13 | Testing/quality | [TEST_TREE.md](TEST_TREE.md) | Unit, UI, integration, device, language, security and release |
| 14 | Task orchestration | [TASK_ORCHESTRATION_TREE.md](TASK_ORCHESTRATION_TREE.md) | Planner, approval, scheduler, execution and checkpoints |
| 15 | Device/phone capabilities | [DEVICE_CAPABILITY_TREE.md](DEVICE_CAPABILITY_TREE.md) | Health, location, calls, messages, camera, files and screen |
| 16 | Security/privacy/trust | [SECURITY_PRIVACY_TREE.md](SECURITY_PRIVACY_TREE.md) | Identity, authorization, data boundaries and threats |
| 17 | Voice/language/audio | [VOICE_LANGUAGE_AUDIO_TREE.md](VOICE_LANGUAGE_AUDIO_TREE.md) | VAD, ASR, code-switching, TTS and audio power |
| 18 | Memory/knowledge/context | [MEMORY_KNOWLEDGE_TREE.md](MEMORY_KNOWLEDGE_TREE.md) | Ingestion, provenance, retrieval and owner controls |
| 19 | Network/MCP/tools | [NETWORK_MCP_TOOL_TREE.md](NETWORK_MCP_TOOL_TREE.md) | Deny-by-default network, Mobius research and MCP policy |
| 20 | Database/storage lifecycle | [DATABASE_STORAGE_LIFECYCLE_TREE.md](DATABASE_STORAGE_LIFECYCLE_TREE.md) | Entities, integrity, backup, export and deletion |
| 21 | Observability/error/audit | [OBSERVABILITY_ERROR_AUDIT_TREE.md](OBSERVABILITY_ERROR_AUDIT_TREE.md) | Logs, metrics, error intelligence and audit |
| 22 | Build/CI/release/delivery | [BUILD_RELEASE_DELIVERY_TREE.md](BUILD_RELEASE_DELIVERY_TREE.md) | Build gates, SBOM, review, signing, release and rollback |
| 23 | Compatibility/accessibility | [COMPATIBILITY_ACCESSIBILITY_TREE.md](COMPATIBILITY_ACCESSIBILITY_TREE.md) | Android API 21–37, POCO/OEM/ABI, AI capability, power and accessibility |
| 24 | Governance/repository isolation | [PROJECT_GOVERNANCE_ISOLATION_TREE.md](PROJECT_GOVERNANCE_ISOLATION_TREE.md) | JARVIS-only scope, approvals, branches and audit |
| 25 | A-07 Coding Agent | [CODING_AGENT_TREE.md](CODING_AGENT_TREE.md) | Project discovery, code authoring, sandbox and review |
| 26 | Language Pack Manager | [CODING_LANGUAGE_PACK_TREE.md](CODING_LANGUAGE_PACK_TREE.md) | Extensible language/version packs and toolchain lifecycle |
| 27 | Coding Experience / Tutor | [CODING_EXPERIENCE_TREE.md](CODING_EXPERIENCE_TREE.md) | Curriculum, verified growth and multilingual tutor |
| 28 | Android implementation / developer workflow | [ANDROID_IMPLEMENTATION_TREE.md](ANDROID_IMPLEMENTATION_TREE.md) | Native app layers, tool-neutral development, tests and release (AI Studio workflow on hold); [app improvement architecture and agent instructions](../ANDROID/ANDROID_APP_IMPROVEMENT_ARCHITECTURE_AND_AGENT_INSTRUCTIONS.md) |
| 29 | Coding execution / runtime | [CODING_EXECUTION_RUNTIME_TREE.md](CODING_EXECUTION_RUNTIME_TREE.md) | Native Coding Studio, language toolchain bundles, policy broker and isolated execution |

| 31 | Developer Environment and Git sync | [DEVELOPER_ENVIRONMENT_GIT_TREE.md](DEVELOPER_ENVIRONMENT_GIT_TREE.md) | Termux-inspired typed console, scoped workspace, allowlisted Git and safe remote sync |

## Combined A-07 overview

[CODING_AGENT_LANGUAGE_PACK_TREE.md](CODING_AGENT_LANGUAGE_PACK_TREE.md) remains a combined/umbrella A-07 overview. Its three focused subsystem maps are rows 25–27 above; it is not counted as a separate tree.

## Coverage and status

The coverage matrix maps all **81 unique requirements (JREQ-001–JREQ-081)** to a canonical tree or evidence document. This is a living crosswalk, not a claim that every future feature is already discovered or implemented.

Current dedicated subsystem tree count: **30**.

## Change rule

Any added/removed/renamed screen, action, service, agent, permission, data entity, model, coding language pack, Android module, network route, notification, power mode, recovery state, test, build gate or repository rule must update the relevant tree, this index, SYSTEM_COVERAGE_MATRIX.md, combined specification where relevant, registries, changelog, audit and testing history in the same change set.

## Validation rules

A documentation validator should check: every linked tree exists; requirement IDs are unique and each is represented; every named agent/feature has a registry entry; visible actions have stable IDs; file-tree paths match architecture; feature states are truthful; and README/docs index links resolve. Until automated validation exists, mark these checks MANUAL. Documentation checks are not Android app tests.


| 30 | Python Mind / local AI engine / portable storage / device identity / voice | [AI_BRAIN_ENGINE_STORAGE_TREE.md](AI_BRAIN_ENGINE_STORAGE_TREE.md) | Python brain, model runtime, memory, SD card, installation UUID, encrypted speaker profile and test/release tree |

## Three-phase delivery contract

The only top-level delivery phases are listed in [PHASES/THREE_PHASE_MASTER_PLAN.md](../PHASES/THREE_PHASE_MASTER_PLAN.md): Phase 1 — Python Mind + Local AI Engine; Phase 2 — Native Android + SD-Card Portability + Voice/Device Identity; Phase 3 — Full Integration + Cross-Device Verification + Release. Older milestone labels are sub-work items only, not additional phases.

The coverage matrix now maps **81 unique owner requirements (JREQ-001–JREQ-081)**. Dedicated subsystem tree count is **31**. This remains a planning map, not implementation proof.

## Count correction — 2026-12-27 (UTC)
- Current canonical owner register and `SYSTEM_COVERAGE_MATRIX.md` contain **82 unique requirements (`JREQ-001`–`JREQ-082`)** with zero duplicate table rows.
- `docs/TREES/` currently holds **32** dedicated subsystem tree Markdown files (excluding index, coverage matrix, and combined overview); all 32 are linked above.
