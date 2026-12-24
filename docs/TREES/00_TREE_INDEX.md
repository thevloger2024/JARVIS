# JARVIS System Tree Index
Status: PLANNED design baseline; tree documents describe intended scope, not existing Android source code.
Canonical combined specification: [JARVIS_COMPLETE_SYSTEM_TREES_AND_UI_PLAN.md](JARVIS_COMPLETE_SYSTEM_TREES_AND_UI_PLAN.md).
Requirement crosswalk: [SYSTEM_COVERAGE_MATRIX.md](SYSTEM_COVERAGE_MATRIX.md).
AI-agent entry route: [AI_AGENT_START_HERE.md](../AI_AGENT_START_HERE.md).

## Dedicated tree map

| # | Tree | Dedicated document | Coverage |
|---:|---|---|---|
| 01 | UI pages/screens | [PAGE_TREE.md](PAGE_TREE.md) | First run and all 15 page areas/subscreens |
| 02 | Primary navigation | [BOTTOM_NAVIGATION_TREE.md](BOTTOM_NAVIGATION_TREE.md) | Five destinations, More menu and global entries |
| 03 | Buttons/actions | [BUTTON_ACTION_TREE.md](BUTTON_ACTION_TREE.md) | Action IDs, preconditions, risk, success/failure |
| 04 | Interface components | [INTERFACE_COMPONENT_TREE.md](INTERFACE_COMPONENT_TREE.md) | App shell, controls, states and accessible components |
| 05 | Agents/supervisors | [AGENT_TREE.md](AGENT_TREE.md) | Main JARVIS, Agent Manager, MCP Supervisor and 22 roles |
| 06 | Proposed source/file layout | [FILE_TREE.md](FILE_TREE.md) | Android source, tests, tools, models, docs and CI |
| 07 | Runtime/services | [SERVICE_RUNTIME_TREE.md](SERVICE_RUNTIME_TREE.md) | Lifecycle, orchestration, local AI, voice and background |
| 08 | Permissions/capabilities | [PERMISSION_CAPABILITY_TREE.md](PERMISSION_CAPABILITY_TREE.md) | Runtime, special access, user grants and fallbacks |
| 09 | Local data/models | [MODEL_DATA_TREE.md](MODEL_DATA_TREE.md) | Data classes, model manifest, provenance and privacy |
| 10 | Notifications | [NOTIFICATION_TREE.md](NOTIFICATION_TREE.md) | Incoming phone notifications and outgoing JARVIS alerts |
| 11 | Power/sleep | [POWER_TREE.md](POWER_TREE.md) | Deep Sleep, Watch, Active, Task and Recovery modes |
| 12 | Recovery/self-repair | [RECOVERY_TREE.md](RECOVERY_TREE.md) | Diagnostics, checkpoints, least-destructive repair and approval |
| 13 | Testing/quality | [TEST_TREE.md](TEST_TREE.md) | Unit, UI, integration, device, language, security and release |
| 14 | Task orchestration | [TASK_ORCHESTRATION_TREE.md](TASK_ORCHESTRATION_TREE.md) | Planner, approval, scheduler, states, execution and checkpoints |
| 15 | Device/phone capabilities | [DEVICE_CAPABILITY_TREE.md](DEVICE_CAPABILITY_TREE.md) | Health, location, calls, messages, camera, files and screen |
| 16 | Security/privacy/trust | [SECURITY_PRIVACY_TREE.md](SECURITY_PRIVACY_TREE.md) | Identity, authorization, data boundaries, threat and response |
| 17 | Voice/language/audio | [VOICE_LANGUAGE_AUDIO_TREE.md](VOICE_LANGUAGE_AUDIO_TREE.md) | VAD, ASR, code-switching, TTS, interruption and audio power |
| 18 | Memory/knowledge/context | [MEMORY_KNOWLEDGE_TREE.md](MEMORY_KNOWLEDGE_TREE.md) | Ingestion, provenance, retrieval, context and owner controls |
| 19 | Network/MCP/tools | [NETWORK_MCP_TOOL_TREE.md](NETWORK_MCP_TOOL_TREE.md) | Deny-by-default network, Mobius research and MCP policy |
| 20 | Database/storage lifecycle | [DATABASE_STORAGE_LIFECYCLE_TREE.md](DATABASE_STORAGE_LIFECYCLE_TREE.md) | Entities, files, integrity, backups, export and deletion |
| 21 | Observability/error/audit | [OBSERVABILITY_ERROR_AUDIT_TREE.md](OBSERVABILITY_ERROR_AUDIT_TREE.md) | Logs, metrics, error intelligence and append-only history |
| 22 | Build/CI/release/delivery | [BUILD_RELEASE_DELIVERY_TREE.md](BUILD_RELEASE_DELIVERY_TREE.md) | Build gates, SBOM, review, signing, release and rollback |
| 23 | Compatibility/accessibility | [COMPATIBILITY_ACCESSIBILITY_TREE.md](COMPATIBILITY_ACCESSIBILITY_TREE.md) | Android/OEM/ABI, power, TalkBack and Hindi/Hinglish layout |
| 24 | Governance/repository isolation | [PROJECT_GOVERNANCE_ISOLATION_TREE.md](PROJECT_GOVERNANCE_ISOLATION_TREE.md) | JARVIS-only scope, approvals, branch and audit rules |
| 25 | Coding agent / language packs / validated learning | [CODING_AGENT_LANGUAGE_PACK_TREE.md](CODING_AGENT_LANGUAGE_PACK_TREE.md) | A-07, extensible language/runtime packs, isolated coding, tests and auditable project-local lessons |

## Coverage and status
The matrix maps all current JREQ-001 through JREQ-051 requirements to a canonical tree or evidence document. It is a living crosswalk, not a claim that every possible future feature has already been discovered. Newly approved requirements must be added rather than silently assumed covered.

Current dedicated tree count: **25 subsystem trees**, plus this index, the combined master specification and the requirement crosswalk.
| 25 | Coding agent | [CODING_AGENT_TREE.md](CODING_AGENT_TREE.md) | A-07 coding, project discovery, sandbox and review |
| 26 | Language pack manager | [CODING_LANGUAGE_PACK_TREE.md](CODING_LANGUAGE_PACK_TREE.md) | Extensible language/version packs and toolchain lifecycle |
| 27 | Coding experience and tutor | [CODING_EXPERIENCE_TREE.md](CODING_EXPERIENCE_TREE.md) | Curriculum, verified skill growth and Hindi/English/Hinglish tutor |

## Coverage and status
The matrix maps all current JREQ-001 through JREQ-064 requirements to a canonical tree or evidence document. It is a living crosswalk, not a claim that every possible future feature has already been discovered. Newly approved requirements must be added rather than silently assumed covered.

Current dedicated tree count: **27 subsystem trees**, plus this index, the combined master specification and the requirement crosswalk.

## Change rule
Any added/removed/renamed screen, action, service, agent, coding language pack, permission, data entity, model, tool, network route, notification, power mode, recovery state, test, build gate or repository rule must update the relevant tree, this index if scope changes, SYSTEM_COVERAGE_MATRIX.md, combined specification where relevant, registries, changelog, audit and testing history in the same change set.

## Validation rules
A documentation validator should check: linked tree files exist; every JREQ is represented; every named agent/feature has a registry entry; every visible action has an action ID; file-tree paths match architecture decisions; feature states are truthful; and README/docs index links resolve. Until automated validation exists, mark these checks MANUAL. Do not call a documentation review an Android app test.
