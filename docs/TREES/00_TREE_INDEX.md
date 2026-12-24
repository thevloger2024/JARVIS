# JARVIS System Tree Index
Status: PLANNED baseline; all trees describe intended scope, not existing source code.
The large combined specification remains at JARVIS_COMPLETE_SYSTEM_TREES_AND_UI_PLAN.md. Dedicated views below make each subsystem independently reviewable.

| Tree | Dedicated document | Covers |
|---|---|---|
| UI pages | PAGE_TREE.md | 15 top-level page areas and sub-screens |
| Navigation | BOTTOM_NAVIGATION_TREE.md | Five primary destinations and More menu |
| Actions | BUTTON_ACTION_TREE.md | User actions, contracts, permissions, risk and outcomes |
| Components | INTERFACE_COMPONENT_TREE.md | UI primitives and reusable feature components |
| Agents | AGENT_TREE.md | Main JARVIS, supervisory roles and 22 specialists |
| Source/file layout | FILE_TREE.md | Proposed Android project, tests, tooling, models and docs |
| Runtime/services | SERVICE_RUNTIME_TREE.md | App lifecycle, orchestration, local AI, voice, background services |
| Permissions | PERMISSION_CAPABILITY_TREE.md | Android permission classes, capabilities and fallbacks |
| Data/models | MODEL_DATA_TREE.md | Local records, model registry, provenance and storage boundaries |
| Notifications | NOTIFICATION_TREE.md | Incoming phone notifications and outgoing JARVIS alerts |
| Power | POWER_TREE.md | Five modes, wake sources and resource governors |
| Recovery | RECOVERY_TREE.md | Diagnostics, checkpoints, safe recovery and self-repair gates |
| Tests | TEST_TREE.md | Unit, UI, integration, device, language, security and release gates |

## Change rule
Any addition/removal/rename to a screen, action, service, agent, permission, data entity, model, notification class, power mode, recovery state or test suite must update the relevant dedicated tree, this index if its scope changes, the combined specification, relevant registries, changelog, change audit and test history in the same change set.

## Tree validation
The repository documentation validator must check that every linked file exists, every named agent/feature appears in its registry, every visible button has an action ID, and all feature states are truthful. Until an executable validator exists, these checks are manual and are NOT claimed as automated.
