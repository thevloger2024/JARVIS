# Feature Registry

All capabilities are PLANNED until code and tests prove otherwise.

| Group | Required scope | Evidence to mark VERIFIED |
|---|---|---|
| Main assistant | Local orchestration, intent, context, response | Offline end-to-end tests |
| Agents | 22 specialists; Mobius first | Contract and task tests |
| AI/model engine | Local adapters, lazy loading/unloading | Checksums, offline and resource tests |
| Voice | Hindi/English/Hinglish ASR/TTS, wake word, VAD | Actual phone language tests |
| Background/lock | Supported minimized/locked operations | OEM/lifecycle tests |
| Notifications | Read/action and proactive alerts | Permission/action/delivery tests |
| Permissions | Permission Center | Grant/deny/revoke/recheck tests |
| Power | Five modes and event wake | Battery/RAM/CPU/Doze tests |
| Memory | Local, user-controlled, export/delete | Persistence/privacy tests |
| Tasks | Queue, pause, resume, checkpoint, retry/cancel | Process-death restore tests |
| Diagnostics | Component/model/service health | Fault-injection tests |
| Reboot | Safe JARVIS recovery | Recovery matrix |
| Self-repair | Isolated patch and rollback | Sandbox and regression tests |
| Git manager | Own repo fetch/pull/push/PR | Git integrity/security tests |
| UI | Full trees, Liquid Glass, no futuristic style | Owner screen review/accessibility/button tests |
| Coding / Development (A-07) | Extensible language packs, isolated code workspace, compiler/runtime adapters, lint/build/test/debug loops and validated project-local learning memory | Pack contract tests, sandbox/security checks, reproducible language-specific builds/tests and owner-reviewed learning records |

| Coding Agent | A-07 generation, explanation, refactoring, debugging, project understanding and review | Reproducible code tasks, diff review, compile/lint/tests and security checks |
| Language Packs | Extensible language/version/dialect catalog with parsers, LSP, toolchains and test adapters | Exact pack provenance, tool versions, sandbox and language-specific verification |
| Coding Tutor | Hindi/English/Hinglish lessons, examples, exercises, hints and project walkthroughs | Lesson correctness, exercise tests and owner feedback |
| Coding Experience | Local per-language/version evidence ledger and approved retrieval learning | Repeated verified tasks, source provenance, privacy and no unapproved model training |


| Android app / tool-neutral native workflow | Native Kotlin/Jetpack Compose app, local-first data/AI, permission-aware services and reviewed JARVIS feature-branch delivery; Google AI Studio prompt/use remains ON HOLD under SRC-053 | Clean build, source/diff review, no-cloud network test, exactly three-phase acceptance matrix and actual-device evidence |


## Android Coding Studio / execution adapters — JREQ-067

| Feature | Planned capability | Verification required |
|---|---|---|
| Native Code Studio | Project home, scoped file browser, multi-tab editor, diff/undo and Run Center | Compose UI/navigation/accessibility tests |
| Language Pack Manager | Versioned manifests, source/license, API/ABI, toolchain and capability states | Manifest schema, signature/hash and SBOM tests |
| Parser / LSP | Syntax, diagnostics, completion, symbols and navigation where a server exists | Per-language grammar/LSP fixture tests |
| Quality adapters | Formatter, linter, type checker and static analysis | Version-specific output corpus and false-positive review |
| Runtime bundles | Python/Chaquopy candidate, QuickJS JS candidate, disposable SQL lab; other languages mapped as build-host/source-only | Per-runtime package, ABI, sandbox and POCO test |
| Execution Broker | Typed allowlisted actions, isolated worker, timeout, cancel, output cap and network denial | Adversarial isolation, quota, cancellation and no-network tests |
| Tutor / learning | Hindi/English/Hinglish lessons and evidence-backed language/version profile | Lesson corpus, verified-task provenance and owner review |
| Package / license center | Tool versions, SBOM, licenses, checksums, CVE and rollback | SBOM, license and update integrity checks |

A catalog entry or pack manifest does not mean a runtime is installed. Python and other tool adapters stay NOT_INSTALLED until built, tested and approved.


## AI brain / SD portability / identity / voice feature groups — JREQ-068–JREQ-078

| Feature | Planned capability | Verification required |
|---|---|---|
| Python Mind | Intent, context, planner, tool policy, memory retrieval and experience ledger | Python contract/integration/offline tests |
| Local AI Engine | Runtime adapter, model manifests, tokenizer, resource governor and lazy load/unload | Model hash/license, offline inference and 4 GB device metrics |
| SD Portable Home | Model archive, memory snapshots/journal, voice/device profile, APK and integrity manifest | SAF, full/eject/read-only/corrupt/recovery and cross-device tests |
| Device Recognition | Random installation UUID, Keystore device key and portable public fingerprint registry | UUID lifecycle and no-hardware-ID source audit |
| Owner Voice Memory | One-time speaker enrollment, encrypted profile and manual fallback | Enrollment/privacy/no-repeat/restore and speaker error-rate tests |
| Assistant Voice Assets | Owner voice + two Hugging Face TTS voices, exact provenance and licenses | Asset intake, checksum, license and offline Android TTS tests |
| Usage Learning | Approved memory + tested experience records, no automatic private-data fine-tuning | Provenance/consent/delete/rollback and learning validation |
| APK Portability | Signed APK in release artifact and SD card package | Version/signature/hash match and Android system installer workflow |
| Three-Phase Testing | 50 distinct test cases in each phase plus critical stress repetitions | Three separate evidence-backed phase test reports |

All rows are PLANNED. No engine, model, speaker profile, voice asset, app module or APK is implemented by this registry update.


## Main Assistant Voice — JREQ-079

| Feature | Current implementation | Verification required |
|---|---|---|
| ASSET-007 voice lock | Encrypted source reference supplied separately; Kotlin identity/backend gate and Keystore vault exist; Hindi-only local IndicF5 Python backend and Windows test runner source are implemented on the review branch; system TTS fallback disabled | First real Hindi inference and similarity listening test; English/Hinglish backend; encrypted Android asset import; Android/POCO device tests |

The source recording is not a TTS model. IndicF5 backend source is present, but weights, reference WAV/transcript and first actual synthesis remain pending. No substitute voice may be used silently.
---

## Phase 1 Python Mind Contract Features — 2026-12-25 (UTC)

| Feature ID | Component | Status | Evidence |
|---|---|---|---|
| `P1-FEAT-BRAIN-CORE` | `brain/jarvis_brain/` (`JarvisMind`, `InputParser`, `TaskPlanner`, `OutputFormatter`, `AgentRegistry`) | `TESTED` (contract scope only) | `P1-T01`–`P1-T03`, `P1-T07`–`P1-T16`, `P1-T50` (67/67 suite PASS) |
| `P1-FEAT-LANG-ENTITIES` | `brain/jarvis_brain/language/` (`LanguageRouter`, `route_with_context`, `entities.py`) | `TESTED` (text/contract scope only) | `P1-T04`–`P1-T06`, `test_extract_numbers_*`, `test_extract_dates_*`, `test_route_with_context_*` |
| `P1-FEAT-CONTEXT-PRIVACY` | `brain/jarvis_brain/context/` (`ContextBuilder`, `ContextStore`, `redact_bundle`, `PrivacyClass`) | `TESTED` (contract scope only) | `test_context_builder_*`, `test_vault_items_excluded_*`, `test_context_store_*` |
| `P1-FEAT-POLICY-BROKER` | `brain/jarvis_brain/policy/` & `tools/` (`PolicyAuditRecord`, `ToolAuditRecord`, escalation denial, timeout, cancellation, output schema) | `TESTED` (contract scope only) | `P1-T35`–`P1-T43`, `test_policy_audit_*`, `test_tool_timeout_*`, `test_adversarial_*` |
| `P1-FEAT-MODEL-CONTRACT` | `brain/jarvis_brain/models/` (`ModelManifest`, `UnavailableModelAdapter`, `FakeContractModelAdapter`, `ResourceMetrics`) | `TESTED` (contract-only; real model `BLOCKED`) | `P1-T17`–`P1-T34`, `test_resource_metrics_*` |
| `P1-FEAT-MEMORY-LEDGER` | `brain/jarvis_brain/memory/` & `learning/` (`MemoryStore` SHA-256 local JSON export/import, SQLite migration guard, `ExperienceLedger` supersession) | `TESTED` (contract scope only; encryption at rest Phase 2) | `P1-T45`–`P1-T49`, `test_local_export_import_*`, `test_legacy_sqlite_migration_*`, `test_lesson_metadata_*` |
| `P1-FEAT-DIAGNOSTICS` | `brain/jarvis_brain/diagnostics/` (`DiagnosticsService`, redaction, `ResourceMetrics`, corrupt-model recovery request) | `TESTED` (contract scope only) | `P1-T44`, `test_resource_metrics_and_corrupt_model_diagnostics` |

## Reusable AI Voice Kit — JREQ-080

| Feature | Current implementation | Verification required |
|---|---|---|
| Provider contract | `voice-kit/PROVIDER_CONTRACT.md` defines status, request, audio, lifecycle and fail-closed rules | Cross-language conformance tests |
| Python SDK | `voice-kit/python/jarvis_voice/` provides a dependency-free facade, bounded requests and typed unavailable state | Python CI and real-provider/audio tests |
| Kotlin SDK | `app/src/main/java/com/example/voice/sdk/ReusableVoiceKit.kt` provides equivalent policy gates for Android/Kotlin hosts | Kotlin compile/unit/integration tests |
| ASSET-007 synthesis | Python reference-conditioned IndicF5 backend source and Windows demo runner added; pretrained model weights are downloaded separately and never stored in Git | Model install/download, first Hindi WAV, similarity listening review, offline/network-blocked run, Android/target-device tests |

The SDK/contract is implemented as an integration layer only. It does not include the encrypted reference file, private unlock key or trained TTS model. Actual ASSET-007 speech is not yet claimed.


## Termux-Inspired Developer Environment — JREQ-081

| Feature | Current state | Verification required |
|---|---|---|
| Developer Environment / terminal console | PLANNED; no terminal adapter or arbitrary shell exists | Typed command grammar, workspace scope, command/output quotas, cancellation and adversarial isolation tests |
| App-private Git workspace | PLANNED | Worktree/index/object integrity, SAF import/export and recovery tests |
| Git engine | JGit first candidate; native Git secondary; neither approved nor installed | Version/license/SBOM/API/ABI/AGP review, feature compatibility and repository-size benchmarks |
| GitHub remote workflow | PLANNED; existing Android app manifest omits INTERNET | GitHub App least-privilege permissions, short-lived token lifecycle, explicit Git-only network/manifest approval, fetch/pull/push/PR tests |
| Safe Git pull | PLANNED | Dirty-tree refusal, fast-forward-only path, divergence/conflict preview and recoverability tests |

No working terminal, remote Git sync, GitHub authentication or Android network permission is added by this design document.


## JREQ-082 — ASSET-007 scratch TTS model

| Feature | Current state | Verification required |
|---|---|---|
| Compact TTS architecture | Source foundation implemented: phoneme encoder, duration predictor, length regulator, 100-band acoustic/prosody predictor and noise-conditioned ConvNeXt/iSTFT decoder; random initialization; ASSET-007-only data gate | Private aligned corpus, Hindi G2P, real training and unseen-text quality |
| TTS quality/identity | NOT VERIFIED; synthetic-fixture smoke only | Private A/B comparison against ASSET-007; phoneme-level fidelity, WER/CER and prosody audit |
| Runtime/export | NOT IMPLEMENTED | INT8/CPU export, offline test, resource measurements and Android/POCO playback |

## Temporary Main Assistant Testing Voice — Mithi Tiny v1 (Satvik, 2026-12-26)

| Feature | Current state | Verification & limits |
|---|---|---|
| Native ORT 1.32.0 Mithi Tiny TTS (`MITHI-TINY-SATVIK`) | `IMPLEMENTED / TESTED_JVM` (`VoiceService.kt`, `MithiTinyVoiceBackend.kt`, `MithiOrtEngine.kt`, `VoiceModelsScreens.kt`, `HomeScreen.kt`, `AssistantScreen.kt`, `MainActivity.kt`) | Verified `35/35` `:app:testDebugUnitTest` including real ORT CPU WAV synthesis on English, Hindi, Hinglish, >400-phoneme chunking, unload/stop lifecycle, and zero `INTERNET` permission in `app-debug.apk`. Physical POCO M6 5G audio playback & RAM/thermal metrics `NOT RUN`. |
| `ASSET-007` isolation during temporary release | `IMPLEMENTED / VERIFIED_JVM` | `MITHI-TINY-SATVIK` never masks `ASSET-007`; explicit `ASSET-007` calls fail closed (`BLOCKED`) without an `ASSET-007` backend (`VoiceService` unit test PASS). |
| Downloadable Mithi debug APK CI workflow | `IMPLEMENTED / CI PENDING` (`.github/workflows/jarvis-android-debug-apk.yml`) | Builds/tests the debug variant, rejects INTERNET/ACCESS_NETWORK_STATE, checks Mithi assets/ABIs, generates exact SHA-256 + metadata and uploads a 30-day Actions artifact. Latest push run `52068739234`: Android setup and ephemeral debug-keystore generation PASS; Gradle build/tests in progress. Latest PR run `52068770297` also in progress. No downloadable artifact verified yet. |

