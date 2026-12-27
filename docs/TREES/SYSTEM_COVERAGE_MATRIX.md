# JARVIS System Coverage / Requirement-to-Tree Crosswalk
Status: DOCUMENTATION BASELINE — all product features remain PLANNED unless implementation and test evidence are linked.
Scope: all 82 unique owner requirements currently recorded in OWNER_REQUIREMENTS_REGISTER.md (JREQ-001–JREQ-082), mapped to canonical tree/design documents.

## Requirement crosswalk

| Requirement | Coverage area | Canonical tree / evidence document | Current state |
|---|---|---|---|
| JREQ-001 | Independent JARVIS project | PROJECT_GOVERNANCE_ISOLATION_TREE.md; PROJECT_RULES.md | PLANNED / governance rule recorded |
| JREQ-002 | Other repositories untouched | PROJECT_GOVERNANCE_ISOLATION_TREE.md; Git scope audit | PLANNED / scope rule recorded |
| JREQ-003 | Android first, Windows later | ARCHITECTURE.md; BUILD_RELEASE_DELIVERY_TREE.md | PLANNED |
| JREQ-004 | No hosted AI inference API | NETWORK_MCP_TOOL_TREE.md; API_AND_NETWORK_REGISTER.md | PLANNED / hosted inference prohibited |
| JREQ-005 | Project-owned assistant/orchestration | SERVICE_RUNTIME_TREE.md; TASK_ORCHESTRATION_TREE.md; AGENT_TREE.md | PLANNED |
| JREQ-006 | Lock-screen capability within OS rules | DEVICE_CAPABILITY_TREE.md; PERMISSION_CAPABILITY_TREE.md | PLANNED |
| JREQ-007 | Minimized/background operation | SERVICE_RUNTIME_TREE.md; POWER_TREE.md; Android lifecycle plan | PLANNED |
| JREQ-008 | Every visible feature/action must work | BUTTON_ACTION_TREE.md; SYSTEM_COVERAGE_MATRIX.md; TEST_TREE.md | PLANNED |
| JREQ-009 | Permission Center | PERMISSION_CAPABILITY_TREE.md; PERMISSION_MATRIX.md | PLANNED |
| JREQ-010 | Read permitted incoming notifications | NOTIFICATION_TREE.md; PERMISSION_CAPABILITY_TREE.md | PLANNED |
| JREQ-011 | Only supported notification actions | NOTIFICATION_TREE.md; DEVICE_CAPABILITY_TREE.md | PLANNED |
| JREQ-012 | Proactive JARVIS notifications | NOTIFICATION_TREE.md; NOTIFICATION_PLAN.md | PLANNED |
| JREQ-013 | Hindi speech recognition/understanding | VOICE_LANGUAGE_AUDIO_TREE.md; VOICE_AND_LANGUAGE_PLAN.md | PLANNED |
| JREQ-014 | English speech recognition/understanding | VOICE_LANGUAGE_AUDIO_TREE.md; VOICE_AND_LANGUAGE_PLAN.md | PLANNED |
| JREQ-015 | Roman/Devanagari Hinglish and code-switching | VOICE_LANGUAGE_AUDIO_TREE.md; COMPATIBILITY_ACCESSIBILITY_TREE.md | PLANNED |
| JREQ-016 | Hindi/English/Hinglish speech output | VOICE_LANGUAGE_AUDIO_TREE.md; VOICE_AND_LANGUAGE_PLAN.md | PLANNED |
| JREQ-017 | Language detection and context switching | VOICE_LANGUAGE_AUDIO_TREE.md; MEMORY_KNOWLEDGE_TREE.md | PLANNED |
| JREQ-018 | Offline AI and voice | NETWORK_MCP_TOOL_TREE.md; SERVICE_RUNTIME_TREE.md; TEST_TREE.md | PLANNED |
| JREQ-019 | Power conservation first | POWER_TREE.md; POWER_MANAGEMENT_PLAN.md | PLANNED |
| JREQ-020 | Five power modes | POWER_TREE.md; SERVICE_RUNTIME_TREE.md | PLANNED |
| JREQ-021 | 22 specialists; A-01 Mobius | AGENT_TREE.md; AGENT_REGISTRY.md | PLANNED |
| JREQ-022 | Complete research archive | RESEARCH/ and REGISTRIES/ indexes; SOURCE_CATALOG.md | PLANNED |
| JREQ-023 | Research every tool/dependency | NETWORK_MCP_TOOL_TREE.md; TOOL_REGISTRY.md; DEPENDENCY_SBOM.md | PLANNED |
| JREQ-024 | Initial model baseline | MODEL_DATA_TREE.md; AI_MODEL_REGISTRY.md; INITIAL_AI_BASELINE.md | PLANNED |
| JREQ-025 | All model version/provenance changes | MODEL_DATA_TREE.md; DATA_LINEAGE_REGISTER.md | PLANNED |
| JREQ-026 | Audit every small change | OBSERVABILITY_ERROR_AUDIT_TREE.md; CHANGE_AUDIT.md | PLANNED |
| JREQ-027 | Keep plans/registries/logs current | PROJECT_GOVERNANCE_ISOLATION_TREE.md; 00_TREE_INDEX.md | PLANNED |
| JREQ-028 | Exact Asia/Kolkata timestamps | OBSERVABILITY_ERROR_AUDIT_TREE.md; SESSION_AND_WORK_LOG.md | PLANNED |
| JREQ-029 | Self-diagnostics | OBSERVABILITY_ERROR_AUDIT_TREE.md; SERVICE_RUNTIME_TREE.md | PLANNED |
| JREQ-030 | Controlled self-repair | RECOVERY_TREE.md; PROJECT_GOVERNANCE_ISOLATION_TREE.md | PLANNED |
| JREQ-031 | Push tested fixes to JARVIS repo | BUILD_RELEASE_DELIVERY_TREE.md; GIT_POLICY.md | PLANNED |
| JREQ-032 | Safe own-repo fetch/pull | BUILD_RELEASE_DELIVERY_TREE.md; GIT_POLICY.md | PLANNED |
| JREQ-033 | Intelligent JARVIS reboot/recovery | RECOVERY_TREE.md; SERVICE_RUNTIME_TREE.md | PLANNED |
| JREQ-034 | No wipe/reset/mass-update on reboot | RECOVERY_TREE.md; RECOVERY_AND_REBOOT_PLAN.md | PLANNED |
| JREQ-035 | Complete system trees | 00_TREE_INDEX.md; all dedicated trees | PLANNED / documentation mapped |
| JREQ-036 | Restrained Liquid Glass | INTERFACE_COMPONENT_TREE.md; COMPATIBILITY_ACCESSIBILITY_TREE.md | PLANNED |
| JREQ-037 | No futuristic UI | INTERFACE_COMPONENT_TREE.md; UI_INFORMATION_ARCHITECTURE.md | PLANNED |
| JREQ-038 | Preserve workflows | TEST_TREE.md; TEST_STRATEGY.md | PLANNED |
| JREQ-039 | No known Critical/High release defects | BUILD_RELEASE_DELIVERY_TREE.md; RELEASE_CHECKLIST.md | PLANNED |
| JREQ-040 | Complete project history from scratch | OBSERVABILITY_ERROR_AUDIT_TREE.md; LOGS/ | PLANNED |
| JREQ-041 | Supported incoming notification actions | NOTIFICATION_TREE.md; DEVICE_CAPABILITY_TREE.md | PLANNED |
| JREQ-042 | Smart sleep/wake | POWER_TREE.md; SERVICE_RUNTIME_TREE.md | PLANNED |
| JREQ-043 | Useful outbound notifications | NOTIFICATION_TREE.md; NOTIFICATION_PLAN.md | PLANNED |
| JREQ-044 | Natural multilingual speech | VOICE_LANGUAGE_AUDIO_TREE.md; TEST_TREE.md | PLANNED |
| JREQ-045 | Recovery/checkpoint/restore | RECOVERY_TREE.md; DATABASE_STORAGE_LIFECYCLE_TREE.md | PLANNED |
| JREQ-046 | Self-repair and own Git sync | RECOVERY_TREE.md; BUILD_RELEASE_DELIVERY_TREE.md | PLANNED |
| JREQ-047 | Inspect all trees before UI design | 00_TREE_INDEX.md; PAGE_TREE.md; UI_INFORMATION_ARCHITECTURE.md | PLANNED / review gate defined |
| JREQ-048 | Research and source counts | RESEARCH_SESSION_LOG.md; SOURCE_CATALOG.md | PLANNED |
| JREQ-049 | No secrets/private biometrics in public Git | SECURITY_PRIVACY_TREE.md; SECURITY_PLAN.md; LICENSES_AND_ATTRIBUTIONS.md | PLANNED |
| JREQ-050 | Full feature-to-evidence traceability | SYSTEM_COVERAGE_MATRIX.md; FEATURE_REGISTRY.md; TEST_TREE.md | PLANNED |
| JREQ-051 | A-07 Coding/Development agent, extensible language packs, safe authoring/build/test/debug, tutor and verified auditable learning | CODING_AGENT_TREE.md; CODING_LANGUAGE_PACK_TREE.md; CODING_EXPERIENCE_TREE.md; CODING_AGENT_AND_LEARNING_PLAN.md; AGENT_REGISTRY.md; FEATURE_REGISTRY.md | PLANNED |
| JREQ-052 | Extensible broad language catalog | CODING_LANGUAGE_PACK_TREE.md; LANGUAGE_PACK_CATALOG.md | PLANNED / catalog only |
| JREQ-053 | Full per-language pack contract | LANGUAGE_PACK_SPEC_TEMPLATE.md; CODING_LANGUAGE_PACK_TREE.md | PLANNED |
| JREQ-054 | Project language/version/dialect detection | CODING_LANGUAGE_PACK_TREE.md; CODING_AGENT_AND_LEARNING_PLAN.md | PLANNED |
| JREQ-055 | Approved parser/LSP/compiler/build/test tooling and sandbox validation | CODING_LANGUAGE_PACK_TREE.md; TEST_TREE.md | PLANNED |
| JREQ-056 | Code tutoring in Hindi/English/Hinglish | CODING_EXPERIENCE_TREE.md; CODING_AGENT_AND_LEARNING_PLAN.md | PLANNED |
| JREQ-057 | Structured coding curriculum and exercises | CODING_EXPERIENCE_TREE.md; CODING_AGENT_AND_LEARNING_PLAN.md | PLANNED |
| JREQ-058 | Evidence-backed per-language experience ledger | CODING_EXPERIENCE_TREE.md; CODING_EXPERIENCE_LEDGER_TEMPLATE.md | PLANNED |
| JREQ-059 | Local approved learning memory; no automatic training on private code | CODING_EXPERIENCE_TREE.md; MEMORY_KNOWLEDGE_TREE.md; DATA_LINEAGE_REGISTER.md | PLANNED |
| JREQ-060 | Offline local code-capable model; no hosted inference | CODING_AGENT_AND_LEARNING_PLAN.md; AI_MODEL_REGISTRY.md; API_AND_NETWORK_REGISTER.md | PLANNED / model not selected |
| JREQ-061 | Isolated least-privilege code execution | CODING_AGENT_TREE.md; SECURITY_PRIVACY_TREE.md; TEST_TREE.md | PLANNED |
| JREQ-062 | Preserve all other MARK repositories untouched | PROJECT_GOVERNANCE_ISOLATION_TREE.md; PROJECT_RULES.md; CODING_AGENT_TREE.md | PLANNED / hard boundary |
| JREQ-063 | Language pack source/version/license provenance | CODING_LANGUAGE_PACK_TREE.md; LANGUAGE_PACK_SPEC_TEMPLATE.md; SOURCE_CATALOG.md; ASSET_LICENSE_REGISTER.md | PLANNED |
| JREQ-064 | Truthful language support levels L0–L5 | CODING_LANGUAGE_PACK_TREE.md; LANGUAGE_PACK_CATALOG.md; CODING_EXPERIENCE_TREE.md | PLANNED |
| JREQ-065 | Google AI Studio-assisted native Android implementation, staged Kotlin/Compose build and reviewed GitHub delivery while preserving offline/no-hosted-inference product rules | ANDROID_IMPLEMENTATION_TREE.md; ANDROID_APP_IMPROVEMENT_ARCHITECTURE_AND_AGENT_INSTRUCTIONS.md; GOOGLE_AI_STUDIO_ANDROID_APP_MASTER_PLAN.md; GOOGLE_AI_STUDIO_MASTER_BUILD_PROMPT.md; ANDROID_IMPLEMENTATION_ACCEPTANCE_MATRIX.md; API_AND_NETWORK_REGISTER.md; RELEASE_CHECKLIST.md | PLANNED |

## Coverage domains beyond the requirement IDs
The trees also explicitly cover device/capability adapters, contact/call/message boundaries, camera/media/files, tasks and state transitions, voice/audio, memory/knowledge, MCP/external tools, database/backup/delete lifecycle, security/trust boundaries, error intelligence, CI/release/signing, accessibility/localization, coding-language packs/learning and project isolation.

## Truth and gap controls
- A mapped document means the topic has a design location; it does NOT mean the feature is implemented.
- Every feature must trace: owner requirement → source/research → decision → page/action → agent/service/model/tool → data class → code file → test → change → commit/PR/release.
- Open research, API limits, hardware limits, unresolved design choices and owner approvals remain explicit backlog items.
- No code, dependency, model, asset, workflow or history is imported from another MARK repository.
- Cross-check the matrix whenever a requirement, tree, feature, tool, permission, model or test is added/removed.

| JREQ-066 | Broad Android API 21–37 compatibility, with POCO M6 5G as first physical target; feature-level local-AI/OEM capability and fallback | ANDROID_VERSION_AND_POCO_M6_5G_COMPATIBILITY_MATRIX.md; DEVICE_COMPATIBILITY.md; DEVICE_AUDIT_TEMPLATE.md; ANDROID_IMPLEMENTATION_ACCEPTANCE_MATRIX.md; ANDROID_IMPLEMENTATION_TREE.md | PLANNED / research captured; device tests NOT RUN |


| JREQ-067 | Native Android Coding Studio: editor/workspace, all language pack contracts, Python/Chaquopy runtime candidate, JS/SQL/NDK strategies, local code tools, safe execution and reproducible per-pack evidence | CODING_EXECUTION_RUNTIME_TREE.md; ANDROID_RUNTIME_AND_LANGUAGE_PACK_IMPLEMENTATION_PLAN.md; ANDROID_LANGUAGE_TOOLCHAIN_BUNDLE_MATRIX.md; TOOL_AND_FEATURE_IMPLEMENTATION_MAP.md; PYTHON_ANDROID_RUNTIME_INTEGRATION.md; NATIVE_ANDROID_CODE_STUDIO_IMPLEMENTATION_SPEC.md; toolchains/python/pack.json; TOOL_REGISTRY.md; TOOL_DEPENDENCY_REGISTRY.md | PLANNED / Python and other engines are candidates only |


| JREQ-068 | Exactly three top-level phases | PHASES/THREE_PHASE_MASTER_PLAN.md; MASTER_PLAN.md | PLANNED |
| JREQ-069 | Python Mind separate from model/runtime/Android host | AI_BRAIN_ENGINE_STORAGE_TREE.md; ARCHITECTURE.md | PLANNED |
| JREQ-070 | Local inference only; no hosted inference/fallback | AI_BRAIN_ENGINE_STORAGE_TREE.md; NETWORK_MCP_TOOL_TREE.md; AI_MODEL_REGISTRY.md | PLANNED |
| JREQ-071 | SD-card portable data home and complete-scope storage lifecycle | AI_BRAIN_ENGINE_STORAGE_TREE.md; THREE_PHASE_MASTER_PLAN.md; DATABASE_SCHEMA.md | PLANNED |
| JREQ-072 | APK copy in repository and SD with Android installer workflow | THREE_PHASE_MASTER_PLAN.md; BUILD_RELEASE_DELIVERY_TREE.md; RELEASE_CHECKLIST.md | PLANNED |
| JREQ-073 | App-generated UUID and Keystore key; no hardware ID | AI_BRAIN_ENGINE_STORAGE_TREE.md; SECURITY_PRIVACY_TREE.md; DATABASE_SCHEMA.md | PLANNED |
| JREQ-074 | One-time encrypted speaker profile and no repeated normal-use voice tests | VOICE_LANGUAGE_AUDIO_TREE.md; VOICE_AND_LANGUAGE_PLAN.md; PERMISSION_MATRIX.md | PLANNED |
| JREQ-075 | Owner voice and two Hugging Face voice asset intake slots | VOICE_AND_LANGUAGE_PLAN.md; SOURCE_CATALOG.md; ASSET_LICENSE_REGISTER.md | PLANNED / asset provenance pending |
| JREQ-076 | Reviewed memory/experience learning; no private-data auto training | MEMORY_KNOWLEDGE_TREE.md; CODING_EXPERIENCE_TREE.md; AI_BRAIN_ENGINE_STORAGE_TREE.md | PLANNED |
| JREQ-077 | At least 50 tests per phase; repeated critical stress cycles | PHASES/THREE_PHASE_MASTER_PLAN.md; TEST_TREE.md; TEST_STRATEGY.md | PLANNED / all tests NOT RUN |
| JREQ-078 | 4 GB MediaTek physical audit and capability-based OEM/API support | ANDROID_VERSION_AND_POCO_M6_5G_COMPATIBILITY_MATRIX.md; DEVICE_AUDIT_TEMPLATE.md; AI_BRAIN_ENGINE_STORAGE_TREE.md | PLANNED |

| JREQ-079 | ASSET-007 is the only default Main Assistant TTS voice; no generic/system/cloud/alternate fallback | VOICE/MAIN_ASSISTANT_VOICE_MODULE.md; VOICE_AND_LANGUAGE_PLAN.md; VOICE_LANGUAGE_AUDIO_TREE.md; ASSET_LICENSE_REGISTER.md; app/src/main/java/com/example/voice/ | IMPLEMENTED CONTRACT / ENCRYPTED ASSET AND TTS BACKEND VERIFICATION PENDING |
| JREQ-080 | Reusable language-neutral AI Voice Kit with Python/Kotlin SDKs and pluggable local ASSET-007 provider contract | VOICE/UNIVERSAL_VOICE_MODULE.md; ../voice-kit/README.md; ../voice-kit/PROVIDER_CONTRACT.md; app/src/main/java/com/example/voice/sdk/ReusableVoiceKit.kt; voice-kit/python/ | IMPLEMENTED SDK/CONTRACT / REAL TTS BACKEND, RIGHTS AND DEVICE VERIFICATION PENDING |
---

## Phase 1 Coverage Update — 2026-12-25 (UTC)

At the time of this dated Phase 1 checkpoint, all 30 dedicated subsystem trees and the 78 then-recorded owner requirements (`JREQ-001`–`JREQ-078`) had been read in full (`126/126` baseline files `FULLY_READ`; see [`docs/PHASE_1/REPOSITORY_READING_LEDGER.md`](../PHASE_1/REPOSITORY_READING_LEDGER.md)).

- **Contract/library implementation status (`TESTED — contract scope only, 67/67 PASS`):** `brain/jarvis_brain/` covers Phase 1 contracts mapped to `AI_BRAIN_ENGINE_STORAGE_TREE.md` (`JREQ-068`–`JREQ-070`, `JREQ-076`, `JREQ-077`), `TASK_ORCHESTRATION_TREE.md`, `SECURITY_PRIVACY_TREE.md`, `MEMORY_KNOWLEDGE_TREE.md`, `OBSERVABILITY_ERROR_AUDIT_TREE.md`, and text-layer `VOICE_LANGUAGE_AUDIO_TREE.md`.
- **Not yet VERIFIED:** Real model weights, native Android bridge, SD-card SAF archive, Keystore UUID, speaker profile, A-07 runtimes, and physical POCO M6 5G testing remain `PLANNED` / `BLOCKED` / `NOT RUN`.

## Native inference prototype evidence note — 2026-12-25

- JREQ-070 remains PLANNED / NOT VERIFIED. A JARVIS-owned, isolated llama.cpp CPU/JNI source prototype now exists for GGUF load, prompt evaluation, token sampling, cancellation and unload.
- The prototype is outside `app/` and is not a selected/approved production runtime. API24 cross-compilation has not passed; no model weights, Python embedding, chat-template bridge or physical-device inference result exists.

| JREQ-079 | ASSET-007 default voice lock | VOICE/MAIN_ASSISTANT_VOICE_MODULE.md; SECURITY_PRIVACY_TREE.md | Provider identity gate exists on branch; synthesis/device verification pending |
| JREQ-080 | Reusable offline AI Voice Kit provider contract | VOICE/UNIVERSAL_VOICE_MODULE.md; voice-kit/PROVIDER_CONTRACT.md | SDK/contract implemented; real synthesis remains BLOCKED |
| JREQ-081 | Termux-inspired scoped Developer Environment and safe JARVIS-only Git workflows | DEVELOPER_ENVIRONMENT_GIT_TREE.md; CODING/TERMUX_STYLE_DEVELOPER_ENVIRONMENT_AND_GIT_PLAN.md; GIT_POLICY.md; SECURITY_PRIVACY_TREE.md | PLANNED / research completed; no terminal/Git remote implementation |

The canonical coverage scope is 81 unique requirements (JREQ-001–JREQ-081). Requirement-to-feature mapping is not implementation evidence.


## Current coverage-count correction — 2026-12-25

The canonical owner register and this crosswalk now contain **81 unique requirements (JREQ-001–JREQ-081)**. JREQ-079 and JREQ-080 cover the ASSET-007 voice identity and reusable Voice Kit; JREQ-081 covers the planned Termux-inspired Developer Environment and JARVIS-only Git workflows. The older 78-requirement / 30-tree sentence above is a dated historical checkpoint, not the current count. The current tree index lists 31 dedicated subsystem trees. Mapping is not implementation evidence.


## 2026-12-25T15:16:35+05:30 — Gate G4 bridge contract status

- G4 adds Python engine DTO/bridge/template/UTF-8/parser scaffolding and Kotlin host-side DTO/interface/JSON-dispatch contracts, mapped to JREQ-004, JREQ-005, JREQ-018, JREQ-019, JREQ-024, JREQ-025, JREQ-029, JREQ-042, JREQ-069, JREQ-070, JREQ-077 and JREQ-078.
- This is contract/scaffold evidence only. JREQ-070 remains PLANNED / NOT VERIFIED because no concrete native driver, Chaquopy bridge, approved model weights, offline inference result or physical-device evidence exists.


| JREQ-082 | JARVIS-owned ASSET-007 scratch TTS student, Hindi-first compact phone/duration/acoustic/noise-conditioned decoder architecture | VOICE_LANGUAGE_AUDIO_TREE.md; VOICE/MAIN_ASSISTANT_VOICE_MODULE.md; ../voice-kit/asset007_tinytts/ | SOURCE IMPLEMENTED / UNTRAINED; corpus, G2P, voice quality and device verification pending |

## Requirement count correction — 2026-12-26T15:57:27+05:30

The current canonical owner register and coverage crosswalk contain **82 unique requirements (JREQ-001–JREQ-082)**. JREQ-082 records the owner's request for a compact, scratch-initialized ASSET-007 TTS model. The new source foundation is not a trained model and does not change the READY/production model count.

## Temporary Testing Voice Coverage Note — 2026-12-26

- **JREQ-016 / JREQ-044 / JREQ-072 / JREQ-079 / JREQ-080:** `VOICE-ACTIVE-001` (`MITHI-TINY-SATVIK`, `Oomni/mithi-tiny@b56ed156`, `Apache-2.0`, ORT Android `1.32.0` CPU, native Kotlin EN/HI/Hinglish G2P) is integrated as the owner-approved **temporary testing default voice** in `releases/android/JARVIS-MITHI-TINY-SATVIK-DEBUG.apk` (`183,246,579` bytes, SHA-256 `a1953733ecf3e3f8bc4194721db188666f5db8ff046d43016ad4650738e8cc53`; `35/35` `:app:testDebugUnitTest` PASS).
- **Truth boundary:** `ASSET-007` synthesis and cloning remain separately preserved and **BLOCKED** pending private audio/unlock key or trained weights; Satvik never substitutes for explicit `ASSET-007` synthesis calls. Physical POCO M6 5G audio playback, mic ASR, RAM/thermal/battery measurements, and Play release signing remain **NOT RUN**.

