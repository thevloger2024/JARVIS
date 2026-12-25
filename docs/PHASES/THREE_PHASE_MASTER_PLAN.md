# MARK 37 — JARVIS: Exactly Three-Phase Complete Delivery Plan

**Document ID:** J37-PLAN-3PHASE-001  
**Owner scope:** Python AI brain, local inference engine, Android app, SD-card portability, reusable APK, device identity, voice enrollment, persistent learning, full testing and release.  
**Status:** PLANNED / RESEARCH-BASED. No source app, installed model, voice model, APK or device test is claimed by this plan.  
**Repository:** thevloger2024/JARVIS only.  
**Record date:** 2026-12-25 (Asia/Kolkata); exact edit time not captured.

## 1. Binding delivery rule: exactly three phases

JARVIS will be delivered in exactly these three top-level phases. No fourth phase, hidden phase, optional phase or post-phase development bucket may be introduced without a new explicit owner decision. Existing P0–P10 milestones, where referenced by older planning documents, are implementation work-items and acceptance checkpoints only; they must be mapped into these three phases and must not be presented as additional phases.

| Phase | Name | Main outcome |
|---|---|---|
| 1 | Python Mind + Local AI Engine | A working, independently testable brain/orchestrator, local inference adapter, model and memory contracts, safe tool routing and learning ledger |
| 2 | Native Android + SD-Card Portability + Voice/Device Identity | A Kotlin/Compose Android app that hosts the Python brain and local engine, uses user-selected card storage, saves portable memory/model/voice/device data and carries an installable APK copy |
| 3 | Full Integration + Cross-Device Verification + Release | All approved features integrated, the exact app/package built and verified, at least 50 required test cases completed in each phase, and the signed APK plus portable package delivered to the JARVIS repository and SD card |

The phase labels do not imply that the app currently exists. All implementation and test states begin as PLANNED / NOT RUN.

## 2. Product boundaries and owner scope

1. Keep all currently recorded JARVIS requirements and feature scope. Do not remove, simplify, replace or silently defer an existing feature because a model, phone or memory card looks constrained.
2. The owner has described a phone with 4 GB RAM and a MediaTek processor. The current JARVIS repository separately identifies POCO M6 5G as the first physical validation target. Its exact SKU, installed OS/API, free RAM, storage, ABI and chipset must be read from the physical device; do not silently assume these are the same device facts.
3. SD-card capacity, card filesystem, measured read/write speed and free space are UNKNOWN. Do not choose final model sizes, delete capabilities or reduce the product scope until an actual card audit and user-approved size budget exist.
4. Android app installation and execution remain controlled by Android. The APK may be copied onto the SD card and kept in GitHub Releases/repository release artifacts, but it is still installed into Android's app environment through the system package installer. A normal Android app cannot promise to run as an installed app wholly from the SD card or auto-install itself merely because the card is inserted.
5. No hosted LLM/AI inference API, Firebase AI Logic, remote Gemini inference or silent cloud fallback. Internet-based non-inference functions are separately deny-by-default and require their own owner-approved data/network policy.
6. Keep all other MARK repositories untouched. No code, voice asset, model, data, credentials, workflows or project history may be copied from another MARK repository.
7. Google AI Studio use/prompt generation remains ON HOLD under the existing repository eligibility rule SRC-053. This plan deliberately provides a tool-neutral engineering specification, not AI Studio prompts, access instructions or age-limit workarounds.
8. No private voice sample, biometric embedding, owner conversation or secret may be committed to public Git. Repository logs contain development metadata and redacted test evidence only; private runtime data belongs in the owner's encrypted local data vault.

## 3. How an AI is built: the four systems JARVIS must keep separate

### 3.1 Foundation model — learned parameters

The model is a set of learned numerical weights plus its tokenizer, configuration and prompt/chat template. Training has already encoded statistical patterns into those weights. The weights alone are not a complete assistant: they need a compatible inference runtime and a surrounding application.

### 3.2 Inference engine — performs the model calculations

The runtime loads model files, validates format and checksums, tokenizes input, runs transformer layers, manages context/KV cache, streams output and releases resources. It may use CPU, GPU or a supported NPU backend. A backend shown as available in a framework's general compatibility table is not proof that a specific phone has working drivers or that a specific model will fit.

### 3.3 JARVIS Mind — Python orchestration and decision workflow

The Python mind is project-owned code, not a second copy of an LLM. It owns:
- Input normalization and Hindi/English/Hinglish language routing.
- Conversation/context assembly using only relevant, permitted memory.
- Intent classification and deterministic command handling.
- Task decomposition, planning, bounded retries and checkpoints.
- Model selection through the model registry and resource scheduler.
- Tool selection through typed contracts and a policy/approval broker.
- Permission/capability checks before a phone action.
- Output validation, source/confidence/uncertainty handling and response formation.
- Persistent memory admission, correction history and evidence-backed learning records.
- Error classification, diagnostics and safe recovery requests.

Python may request model inference through a narrow Kotlin/native adapter. The brain must not get arbitrary shell access, unrestricted file access, Android permission control, credential/Vault access or direct unreviewed network access.

### 3.4 Android app — user interface and OS integration

Kotlin + Jetpack Compose owns screen/navigation, lifecycle, audio capture, OS permissions, NotificationListenerService, Storage Access Framework, Android Keystore, task scheduling, local notifications, package install hand-off, power/thermal signals and the connection to the Python mind. Android controls must always show the real capability state; no fake Ready or always-on claims.

## 4. Target architecture

Owner input → Kotlin app boundary → typed request → Python JARVIS Brain → local context/memory retrieval → capability and safety policy → model adapter (when reasoning is needed) → typed tool broker → approved Android/tool adapter → result validation → answer/task record → optional local TTS.

The inference runtime is a replaceable adapter. The Python brain must not depend on a specific vendor/model format. At least two runtime candidates are to be evaluated before selection:
- LiteRT-LM: current official Android Kotlin API and model-path workflow; supports CPU/GPU/NPU backend choices in the framework. This is a high-priority candidate, not an approved dependency or guarantee of MediaTek accelerator support.
- llama.cpp Android: current Android binding and GGUF workflow; can inspect a user-selected shared-storage URI and load from an app-private file path. This is a second candidate, not a selected runtime.

Select one primary runtime only after building a clean proof-of-concept and recording exact version, ABI, model format, license, size, memory, startup, latency, thermal and battery results on the physical target. Keep CPU as the verified baseline; accelerator use is opt-in only after physical evidence.

## 5. The 4 GB RAM and MediaTek engineering rule

- Do not treat “MediaTek” as a performance verdict. Read the actual SoC and inspect available CPU/GPU/NPU backends at runtime.
- Keep the app UI responsive by initializing/loading models off the main thread.
- Load the language model only when a task requires it; unload it when idle and memory pressure permits.
- Separate model weights from KV/context cache, tokenizer, inference buffers, Python process/runtime, ASR, TTS and Android system memory in measurement reports.
- Test one small quantized model candidate as a benchmark and compare alternatives; do not declare that a chosen size is final until actual tests pass.
- Use bounded context and explicit resource reservations only as engineering controls. Do not delete product capabilities to force a fit.
- If a particular model cannot fit, report its measured requirement and keep the full product architecture intact; mark that specific runtime/model combination BLOCKED on that device, not “JARVIS complete”.
- The SD card expands persistent storage, not RAM. Any model loaded for inference still consumes RAM and may need a staging copy in the app-private cache, depending on the runtime's file API.
- No virtual/extended RAM value is counted as physical RAM.

## 6. Training, memory and “learning from use”

JARVIS must use three distinct mechanisms and label them honestly:

**A. Persistent memory (first implementation):** approved preferences, user corrections, task outcomes and source-linked facts are stored with dates, provenance, confidence, language, retention and deletion state. Retrieval can improve future answers without changing model weights.

**B. Experience ledger (first implementation):** record validated patterns, known failures, test outcomes and toolchain/version-specific fixes. A lesson becomes reusable only after evidence and a test pass. Do not learn from a single unverified model guess.

**C. Model fine-tuning (not an automatic phone feature):** pretraining a foundation model from scratch is not a realistic 4 GB phone activity. LoRA/PEFT can reduce the number of updated parameters, but training still needs memory, data preparation, evaluation and compute. Treat it as a separately researched, versioned and reversible offline process; never fine-tune automatically on private conversations, voice samples or repository data.

The initial “self-learning” feature therefore means memory retrieval and reviewed experience growth, not unbounded self-modification or continuous weight updates. Any adapter training requires an explicit dataset, license/consent, held-out evaluation, security scan, version/hash, rollback and owner decision.

## 7. SD-card portable data home

### 7.1 Target folder contract

After the user chooses a folder with Android's system picker, JARVIS creates/validates this versioned layout:

- JARVIS_CARD/manifest.json — schema version, card/profile ID, application compatibility, generation time and integrity metadata.
- JARVIS_CARD/models/ — approved model files, tokenizer/config metadata, manifests and checksums.
- JARVIS_CARD/memory/snapshots/ — encrypted portable memory snapshots.
- JARVIS_CARD/memory/journal/ — encrypted, append-only change journal and sync markers.
- JARVIS_CARD/profiles/speaker/voice-profile.enc — encrypted speaker template/profile; no raw voice sample by default.
- JARVIS_CARD/devices/device-registry.json — JARVIS-generated installation IDs, friendly labels and public-key fingerprints only.
- JARVIS_CARD/packages/apk/ — versioned installable APK copy and matching release metadata.
- JARVIS_CARD/integrity/ — SHA-256 manifest, file sizes and verification report.
- JARVIS_CARD/logs/redacted/ — owner-visible, privacy-filtered runtime logs only.
- JARVIS_CARD/backups/ — verified prior snapshots and rollback metadata.

Never put passwords, API keys, signing keys, raw voice enrollment recordings, private-key material or Keystore secrets in the card or Git.

### 7.2 Storage behavior and removal safety

- Use Storage Access Framework / a user-selected directory and persist the URI permission only when the OS grants it. Android 11+ restricts selecting several storage roots and protected directories; the user may need to select a JARVIS subfolder.
- The SD card is the canonical portable home for model packages and durable exported memory. A transactional internal working cache/database may be used for active tasks; it is not an independent, silently diverging memory system.
- Commit durable card data through staged temporary files, integrity verification and atomic rename where the document provider supports it. Maintain a journal and recovery marker for interrupted writes.
- Detect card absent, read-only, full, slow, corrupted, replaced or unmounted. Pause card-dependent tasks and show the exact state. Never silently redirect durable memory to an unrelated device folder.
- The active session may retain temporary state internally if the card disappears, but the app must label it unsynced and not claim it is in the portable archive. Reconcile only through a verified journal on reinsertion.
- A runtime may need a private temporary model copy. Check internal free space first, verify source and staged hashes, load it, then delete it on unload according to the cache policy. The card remains the portable source of truth.
- Do not finalize any required SD capacity until model, tokenizer, voice packs, memory, APK, staging space and reserve are measured. Never remove a voice, agent, tool, model capability or feature merely to pass a guessed card-size limit.

### 7.3 APK and installation lifecycle

The same signed release APK is copied to both the repository's release artifact and JARVIS_CARD/packages/apk/. The Android package installer controls installation on every new phone. The app must verify APK version/signature metadata and show the user a system install handoff; it must not attempt silent installation. Android application data and OS permissions are per device and are not magically portable just because the APK is on the card.

## 8. Phone identity and multi-device registry

- Generate a random JARVIS installation UUID on first run and create an app-scoped public/private key pair through Android Keystore where supported.
- Store the UUID, user-chosen device label, public-key fingerprint, model/OS/API/ABI summary and first/last-seen timestamps in the card registry. Only non-sensitive diagnostics belong here.
- Never depend on IMEI, serial number, phone number, Wi-Fi MAC or a non-resettable hardware fingerprint as JARVIS identity.
- Keystore private keys are device-bound and are not copied to the SD card. A phone removed/reinstalled or a second phone is treated as a new installation until the owner explicitly restores/trusts it.
- On a new phone, read the portable registry, show known devices, create a fresh installation ID and ask the owner to label/trust the new installation. Do not pretend the hardware is the same device.
- Device identity is for continuity and recognizing a JARVIS installation, not proof that a speaker is the owner and not authorization to perform sensitive actions.
- Sensitive actions require the app's own policy gate and, where appropriate, Android device credential/biometric confirmation.

## 9. One-time voice enrollment and supplied voice assets

- Provide one explicit, visible owner voice-enrollment flow in Phase 2. The owner completes the agreed enrollment once; JARVIS stores only the minimum encrypted speaker template/profile needed by the chosen local speaker-identification implementation.
- Do not require repeated voice tests during normal use. Re-check only when the profile is missing/corrupt, confidence is below the defined safe threshold, microphone conditions change materially, the user asks to re-enroll, or the device's model/runtime changes. Always permit a manual text/owner-confirmed fallback.
- Voice match is personalization/convenience, never the only security authenticator. A recorded or synthesized voice may be replayed or imitated.
- A profile encrypted with a handset-only Keystore key cannot simply be decrypted on a different handset. Portable restore therefore needs an explicit owner-controlled export/unlock mechanism, reviewed cryptography and clear privacy notice; do not export a private Keystore key. A new handset may require a one-time local restore or enrollment, not repeated daily tests.
- Do not store the original raw recording by default. Offer inspect/delete/replace controls and explain exactly what is retained.
- The repository currently contains no identifiable owner voice file or Hugging Face voice asset in its tracked tree. Keep three intake slots (owner-provided voice asset, Hugging Face voice A and Hugging Face voice B) as PENDING; do not invent a voice name, model URL, checksum or license. For each asset, require exact model/repository ID, creator, direct source URL, version/commit, license, commercial-use/redistribution permission, file checksum, model size, sample rate, language/quality notes and offline Android compatibility. Only then evaluate it.

## 10. Tool, model and permission decision gates

- LiteRT-LM and llama.cpp are runtime candidates; neither is selected or installed.
- sherpa-onnx is a local speech-stack candidate for ASR/TTS/VAD/speaker identification; the exact model artifacts are separate from the runtime and must be reviewed individually.
- Shruti remains an ASR candidate from previous repository research; it is not approved or benchmarked on the target device.
- The previously reviewed 2.5B/5GB TTS candidate is not suitable for the current phone baseline on published resource claims. Keep the full voice feature goal; research other compatible packs instead of removing voice output.
- The Python/Chaquopy 17.2.0 + Python 3.13 option is still a candidate from the existing coding-toolchain work, not an installed brain runtime. Verify ABI, package size, AGP/Gradle compatibility, Python bridge and process isolation before selection.
- Microphone permission is asked only for visible enrollment/push-to-talk. File access uses the user-selected folder. Do not ask for broad storage, notification, camera, location or accessibility access unless the corresponding approved feature is actually used.
- Model weights, Python runtime, speaker models, ASR/TTS models, tool binaries and APKs each have separate source/license/hash/version records.

## 11. Phase 1 — Python Mind + Local AI Engine

### Deliverables

1. Python brain package with typed interfaces: input parser, language router, context builder, policy evaluator, planner, memory adapter, model adapter, tool broker, output validator, task state manager, learning ledger and diagnostics.
2. Runtime-neutral model contract: manifest validator, tokenizer/template metadata, engine interface, resource estimator, model load/unload lifecycle, cancellation, timeout, streaming and health states.
3. Evaluate LiteRT-LM and llama.cpp on a controlled benchmark harness; select only after target-device proof. Store model weights outside Git.
4. Separate deterministic system actions from model proposals. Model output never directly runs an Android action.
5. Local memory schema and retrieval API; no automatic weight training.
6. Offline/no-cloud policy tests, privacy redaction and reproducible test fixtures.
7. A-07 code execution stays separate from the assistant brain and uses its own sandbox rules.

### Exit gate

Phase 1 cannot be marked complete until Python unit/contract/integration tests pass, the local engine loads an approved local model offline on the target 4 GB class device, resource evidence is recorded, tool calls are policy-checked, cancellation/recovery work, and the brain can run with no external inference connection. If the target handset cannot run the selected model safely, the phase is BLOCKED for that model/device pair; do not claim completion by substituting hosted inference.

### Required Phase 1 tests — 50 distinct cases

All tests begin NOT RUN. Each test needs exact command, environment, expected result and actual evidence.

1. P1-T01 — Python package imports from a clean checkout.
2. P1-T02 — Brain startup reports model-unavailable honestly when no model exists.
3. P1-T03 — Structured request schema rejects malformed input.
4. P1-T04 — Hindi Unicode text is preserved.
5. P1-T05 — Devanagari/Hinglish mixed script is preserved.
6. P1-T06 — Roman Hindi plus English code-switch is normalized without losing the original.
7. P1-T07 — Empty input returns a typed validation error.
8. P1-T08 — Very long input is bounded and reported, not silently truncated.
9. P1-T09 — Intent router selects deterministic local commands.
10. P1-T10 — Unknown intent does not invent a tool.
11. P1-T11 — Planner creates a bounded task graph.
12. P1-T12 — Cyclic task graph is rejected.
13. P1-T13 — Planner retry count respects configured ceiling.
14. P1-T14 — Cancellation stops an in-progress task.
15. P1-T15 — Task checkpoint serializes deterministically.
16. P1-T16 — Task checkpoint resumes only compatible state.
17. P1-T17 — Model manifest validates required fields.
18. P1-T18 — Missing model artifact produces MODEL_MISSING.
19. P1-T19 — Incorrect model SHA-256 produces MODEL_INTEGRITY_FAILURE.
20. P1-T20 — Unsupported model format produces explicit unsupported state.
21. P1-T21 — Tokenizer and chat-template mismatch is rejected.
22. P1-T22 — Runtime adapter reports actual backend rather than requested backend.
23. P1-T23 — CPU-only inference works when accelerator is unavailable.
24. P1-T24 — Failed GPU initialization falls back only to permitted local CPU mode.
25. P1-T25 — Failed NPU initialization does not crash or call a remote service.
26. P1-T26 — Model initialization runs off the UI/main thread in Android integration contract tests.
27. P1-T27 — Lazy model load occurs only when a model-backed task is requested.
28. P1-T28 — Model unload releases adapter-owned resources.
29. P1-T29 — Low-memory condition blocks a new load safely.
30. P1-T30 — Thermal-pressure signal pauses or defers eligible work.
31. P1-T31 — Context/KV cache budget is enforced.
32. P1-T32 — Output streaming preserves chunk order.
33. P1-T33 — Inference timeout returns a typed recoverable error.
34. P1-T34 — Runtime crash is surfaced and task state is recoverable.
35. P1-T35 — Brain works with network disabled.
36. P1-T36 — No request is sent to hosted inference endpoints.
37. P1-T37 — No hidden cloud fallback occurs after model failure.
38. P1-T38 — Tool broker accepts only registered typed tool IDs.
39. P1-T39 — Unknown tool ID is denied.
40. P1-T40 — High-risk tool request requires explicit approval.
41. P1-T41 — Tool arguments are validated against the selected tool schema.
42. P1-T42 — Model-produced path traversal string is rejected.
43. P1-T43 — Model-produced shell command is never executed.
44. P1-T44 — Private context is not copied into generic logs.
45. P1-T45 — Memory admission requires source/purpose and permitted retention.
46. P1-T46 — Unverified model guesses are not written as facts.
47. P1-T47 — User correction is stored as a reviewed memory event.
48. P1-T48 — Memory deletion removes the selected item and derived index reference.
49. P1-T49 — Experience ledger rejects a lesson without verification evidence.
50. P1-T50 — Full deterministic brain contract suite passes repeatedly without state leakage.

## 12. Phase 2 — Native Android + SD-Card Portability + Voice/Device Identity

### Deliverables

1. Native Kotlin/Jetpack Compose Android app; Python brain integrated through a narrow, reviewed bridge and hosted outside the UI thread.
2. Permission Center, device audit, local database, memory UI, Model Manager, Voice/Language settings, task UI, Diagnostics and user-visible SD-card status.
3. SAF folder selection, persisted URI permission, card manifest, folder migration, version check, checksum validation, crash-safe journal, atomic snapshots, card-removal handling and restore wizard.
4. Device UUID registry and Android Keystore-backed device key; no IMEI/serial dependency.
5. One-time owner voice enrollment and encrypted speaker profile; local speaker-identification candidate; separate local ASR and TTS model packs.
6. Import/restore workflow for approved model, memory and voice profile. Re-check actual device API, ABI, available RAM, internal staging space and card write/read ability.
7. Build only a clearly labelled Phase 2 test/debug APK for installation and workflow verification; do not publish it as the final release or put it in the final release folder. Phase 3 creates the final signed release APK and copies that exact verified artifact to the repository release and SD-card package.

### Exit gate

The app must build from a clean checkout, install through the system package installer, preserve UI responsiveness, keep durable portable memory on the selected card, detect card removal/full/corruption, verify all restored files, identify each installation without hardware IDs, retain the one-time voice profile securely, and work with speech disabled or denied. Device/voice claims are only TESTED after physical-device evidence.

### Required Phase 2 tests — 50 distinct cases

All tests begin NOT RUN. Run on emulator and actual hardware where the case depends on OS/SD/audio/Keystore.

1. P2-T01 — Clean Android project builds from a clean checkout.
2. P2-T02 — App installs using the Android system package installer.
3. P2-T03 — First launch creates exactly one installation UUID.
4. P2-T04 — App restart preserves the same installation UUID.
5. P2-T05 — A second install/device receives a different UUID.
6. P2-T06 — Device registry stores friendly label and public fingerprint only.
7. P2-T07 — Repository/source scan confirms no IMEI/serial usage.
8. P2-T08 — Keystore key creation succeeds on a supported test device.
9. P2-T09 — Keystore private key material is never exported to SD.
10. P2-T10 — Keystore invalidation is handled with a visible restore path.
11. P2-T11 — User-selected SD subfolder is accepted through SAF.
12. P2-T12 — Unsupported SD root selection is explained without crash.
13. P2-T13 — Persistable URI permission survives app restart when provider supports it.
14. P2-T14 — Revoked URI permission is detected and re-requested through system UI.
15. P2-T15 — Card manifest is created with schema version.
16. P2-T16 — Existing compatible card manifest is read without overwrite.
17. P2-T17 — Unknown future manifest version is rejected safely.
18. P2-T18 — Missing folder structure is repaired without deleting user files.
19. P2-T19 — Card read-only state is detected.
20. P2-T20 — Card full state is detected before a durable write.
21. P2-T21 — Card removal during model read is detected safely.
22. P2-T22 — Card removal during snapshot write leaves the previous snapshot intact.
23. P2-T23 — Interrupted journal write is recovered or marked incomplete.
24. P2-T24 — Snapshot hash validates after write.
25. P2-T25 — Modified/corrupt model file fails checksum validation.
26. P2-T26 — Duplicate model filenames with different hashes are not silently overwritten.
27. P2-T27 — Model is staged to private cache only after free-space check.
28. P2-T28 — Staged model hash matches the selected card model.
29. P2-T29 — Model cache cleans up after unload without deleting card source.
30. P2-T30 — Internal working cache and card journal reconcile without data loss.
31. P2-T31 — Unsynced temporary state is labelled when card is absent.
32. P2-T32 — Reinserted same card is identified by manifest/profile ID, not hardware ID.
33. P2-T33 — Different card is treated as a separate portable archive.
34. P2-T34 — Cross-device restore requires explicit owner unlock/consent.
35. P2-T35 — Portable encrypted archive is unreadable without valid owner unlock.
36. P2-T36 — Wrong unlock attempt is rate-limited and does not wipe data.
37. P2-T37 — APK copy on card has version/signature/hash metadata.
38. P2-T38 — APK install handoff opens the OS installer and never silently installs.
39. P2-T39 — No fake APK is written after a failed build.
40. P2-T40 — Microphone permission is requested only for visible enrollment/push-to-talk.
41. P2-T41 — Permission denial leaves typed assistant path usable.
42. P2-T42 — Owner voice enrollment records visible consent and completion state.
43. P2-T43 — Speaker template is encrypted at rest.
44. P2-T44 — Raw enrollment recording is not retained by default.
45. P2-T45 — Normal use does not repeatedly request voice calibration.
46. P2-T46 — Low speaker confidence uses a manual fallback and never unlocks sensitive actions.
47. P2-T47 — Voice profile deletion removes the template and derived reference.
48. P2-T48 — ASR/TTS assets each pass version/license/hash admission.
49. P2-T49 — Hindi, English and Hinglish push-to-talk round-trip works offline on the tested device.
50. P2-T50 — Screen rotation, process death, audio interruption and app restart do not corrupt card data or voice state.

## 13. Phase 3 — Full Integration + Cross-Device Verification + Release

### Deliverables

1. Integrate all approved JARVIS page, navigation, button, agent, task, local model, voice, memory, phone, notification, power, security, diagnostics, recovery and coding-tool requirements without dropping existing scope.
2. Complete API/OEM compatibility tests and physical target tests; treat POCO M6 5G as the first physical target and add other device lanes as available. No “all Android phones” guarantee without a defined tested matrix.
3. Full offline tests: airplane/no-network, failed model, card absent, permission denied and runtime error must not trigger hosted inference or hidden cloud sync.
4. Performance: app cold/warm start, model load, first token, decode throughput, p50/p95 response latency, peak RAM, storage, SD read/write, battery and thermal rise.
5. Security/privacy: SBOM, license/source/sha records, APK signature, secret scan, exported-data checks, voice-template checks, sandbox checks, file tampering, authorization and data deletion.
6. Repeat full end-to-end workflows after clean install, update, restore to another phone, card removal/reinsert, app process death and reboot.
7. Produce the signed release APK, release notes, checksum manifest, tested-device compatibility sheet, model/voice asset manifests, backup/restore guide and SD-card folder package.
8. Commit only source, metadata, manifests, docs and approved release artifacts into JARVIS. Never commit user voice recordings, private data, signing keys, runtime caches or unlicensed model files.

### Exit gate

No known unresolved Critical/High defects; all three phase test suites have documented results; all required release tests pass; at least one real 4 GB MediaTek target is physically measured; SD portability and second-phone restore are verified; APK reproducibility/signature/hash are checked; offline inference is network-block tested; all feature states match evidence; complete repository logs and rollback package exist. If a device, model, card or voice asset is unavailable, mark the corresponding support combination BLOCKED/NOT_AVAILABLE and state why rather than claiming universal success.

### Required Phase 3 tests — 50 distinct cases

All tests begin NOT RUN.

1. P3-T01 — Fresh install → setup → typed assistant → local response workflow passes.
2. P3-T02 — Fresh install → SD folder selection → card manifest workflow passes.
3. P3-T03 — Local model download/import is not attempted without explicit selection and provenance review.
4. P3-T04 — Offline model import from SD verifies checksum before registration.
5. P3-T05 — Model unavailable state does not claim AI Ready.
6. P3-T06 — Airplane-mode typed/local functionality follows the documented offline capability contract.
7. P3-T07 — Network monitor confirms no hosted LLM/Gemini inference route.
8. P3-T08 — Failed local inference never triggers remote fallback.
9. P3-T09 — No hidden analytics/telemetry or cloud-memory upload is present.
10. P3-T10 — Hindi assistant task end-to-end passes with a measured response trace.
11. P3-T11 — English assistant task end-to-end passes with a measured response trace.
12. P3-T12 — Roman Hinglish task end-to-end passes.
13. P3-T13 — Devanagari Hinglish task end-to-end passes.
14. P3-T14 — Sentence-level Hindi/English code-switch passes.
15. P3-T15 — Text response remains available when TTS is unavailable.
16. P3-T16 — Speech response is interruptible and releases audio focus.
17. P3-T17 — Voice enrollment is not repeated on normal app launches.
18. P3-T18 — Enrolled speaker profile is restored only through the approved portable unlock.
19. P3-T19 — Second phone is registered as a new installation ID.
20. P3-T20 — Second phone cannot use the first phone's private Keystore key.
21. P3-T21 — Owner can inspect and remove a trusted device entry.
22. P3-T22 — Device registry conflict is resolved without silently overwriting either device.
23. P3-T23 — SD archive backup and restore yields matching integrity hashes.
24. P3-T24 — Power-loss simulation during card journal commit preserves last known good snapshot.
25. P3-T25 — Low SD free space prevents partial APK/model/memory writes.
26. P3-T26 — Low internal storage blocks model staging with a specific reason.
27. P3-T27 — Model load/unload stress does not leak unbounded memory.
28. P3-T28 — App remains responsive during model initialization.
29. P3-T29 — 4 GB low-memory stress records peak RAM and no uncontrolled crash.
30. P3-T30 — CPU-only path works on a device with unsupported GPU/NPU delegates.
31. P3-T31 — GPU path is enabled only if runtime capability and device tests pass.
32. P3-T32 — NPU path is enabled only if exact vendor backend and physical test pass.
33. P3-T33 — Thermal throttling/overheat warning produces safe deferral or stop.
34. P3-T34 — Battery Saver/Doze behavior meets declared fallback.
35. P3-T35 — Screen-off/background task follows Android and OEM limits.
36. P3-T36 — Notification access revoked during use stops notification reads safely.
37. P3-T37 — Only source-notification actions actually exposed by Android are available.
38. P3-T38 — Denied permission leaves the documented manual fallback.
39. P3-T39 — User can export approved memory without exporting secrets/raw voice recordings.
40. P3-T40 — User can delete a memory item and derived index record.
41. P3-T41 — Backup restore rejects unknown schema and preserves original archive.
42. P3-T42 — Upgrade install migrates app data without wiping card data.
43. P3-T43 — Downgrade/rollback is refused or handled only by a defined safe migration.
44. P3-T44 — Release APK signature matches its release metadata.
45. P3-T45 — Release APK SHA-256 matches repository and SD package copies.
46. P3-T46 — Clean checkout reproduces the documented release build.
47. P3-T47 — Secret scan finds no API key, signing key, voice sample or private user data.
48. P3-T48 — License/SBOM/asset registry covers all shipped dependencies and model/voice packs.
49. P3-T49 — Full cross-phase regression run executes at least 50 automated test cycles for critical deterministic flows, with failures retained rather than hidden.
50. P3-T50 — Final release audit confirms all accepted features are implemented, tested or individually marked blocked; no undocumented scope deletion remains.

## 14. “50 times” testing interpretation and evidence rule

Each phase has at least 50 distinct acceptance test cases above. In addition, the high-risk deterministic flows (startup, model load/unload, task cancellation, SD snapshot/restore, permission revocation, voice-session stop and APK integrity) must receive at least 50 automated repetitions/stress cycles where technically repeatable. A repeated run is not a substitute for 50 distinct test cases. All outcomes must be recorded; flaky failures cannot be discarded or relabelled PASS.

A test can be PASS, FAIL, BLOCKED or NOT RUN. No test suite may claim “zero errors” merely because it was not executed. Report the exact known defects and confidence; no engineer can guarantee that no error will ever occur.

## 15. Repository and delivery requirements

- The new three-phase plan, research, system tree, owner requirements, acceptance matrix, architecture, voice/memory/storage plans and relevant indexes must remain synchronized.
- Every repository change must update the related plan/tree/registry plus CHANGELOG.md, CHANGE_AUDIT.md, TESTING_HISTORY.md and SESSION_AND_WORK_LOG.md.
- Source code, app, tests, toolchain and release files must be kept in this independent JARVIS repository only.
- Store APK in a versioned release path such as releases/android/JARVIS-<version>-universal.apk only after a real build, signing, checksum and release gate. Keep APK copy on the SD card under packages/apk/.
- Runtime model and voice files are external release/download assets only if their license permits redistribution; otherwise the user must import them from their licensed original source.
- Keep raw user voice recordings and private memory off Git. Log only redacted status, hash, model/version, test ID, time and outcome.
- Capture actual Asia/Kolkata timestamps where available. When exact historical times are unavailable, write TIME_NOT_CAPTURED / UNKNOWN_NOT_RECOVERABLE instead of guessing.

## 16. Unresolved inputs and hard blockers — not permission to shrink

| Item | Current state | Required resolution |
|---|---|---|
| SD card capacity / filesystem / speed | UNKNOWN | Phase 2 card audit measures total/free capacity, filesystem, read/write and health; final package budget follows |
| Exact phone model / SKU | Not audited in this work | Device audit: brand/model/codename, SoC, RAM, OS/API, build, ABI, GPU/NPU |
| Actual MediaTek SoC and accelerator support | User says MediaTek; exact device profile unverified | Read SoC and perform runtime/device benchmark |
| User-supplied voice audio | Not found in current repository tree | Identify original file in the relevant owner-approved input/source; never invent it |
| Hugging Face voice A and voice B | Names/IDs/links not present in current JARVIS repository | Add exact model IDs, model card URL, license, checksum, size and Android fit when authoritatively identified |
| Local chat/code model | No approved model; registry shows zero installed/verified | Compare candidates with actual 4 GB target, license, context, RAM, latency and battery |
| Local speech models | Candidate runtimes/findings only | Select ASR, TTS, VAD and speaker model independently and verify their exact licenses/sizes |
| Python-to-native runtime bridge | Design not proven | Build small Phase 1/2 compatibility proof, record overhead and crash isolation |
| Portable encryption key flow | Not selected | Security review and owner-controlled restore design; never export Keystore private key |

This document does not choose an SD size, cut model scope, select an unverified model, generate an AI Studio prompt, claim code exists or claim any of the 150 test cases has been executed.


## 17. Canonical source-code placement

The Python brain source of truth is **`brain/jarvis_brain/`** in this JARVIS repository. Its module boundaries are input, language, context, planning, policy, model adapter interfaces, typed tools, memory, verified learning, output and diagnostics. Phase 1 tests live under `brain/tests/`.

The native Android host is **`app/src/main/kotlin/<approved-package>/`**. Kotlin owns OS lifecycle, UI, SAF, audio, Keystore, notifications and platform adapters. The Android app's `ai/runtime/` package hosts the selected local inference adapter and its bridge to the Python mind.

Do not put the core JARVIS brain in `toolchains/python/`: that folder is reserved for A-07 coding-language runtime/pack fixtures. The Python interpreter/runtime may be packaged into the APK through the approved build integration, but the brain's editable source remains in `brain/jarvis_brain/` and the app build consumes a versioned, tested package. Model weights and voice model binaries remain external licensed assets stored on the portable SD archive, not in Git.

This placement is a design specification, not a claim that these directories or source modules have already been created.


## 18. Phase implementation work packages

Companion documents provide implementation scope, sequencing, safety boundaries, acceptance gates and evidence/reporting requirements for each of the three phases. They do not add phases or replace canonical tests:
- [Phase 1 — Python Mind + Local AI Engine](PHASE_1_IMPLEMENTATION_WORK_PACKAGE.md)
- [Phase 2 — Native Android + SD Card + Voice/Device Identity](PHASE_2_IMPLEMENTATION_WORK_PACKAGE.md)
- [Phase 3 — Full Integration + Cross-Device Verification + Release](PHASE_3_IMPLEMENTATION_WORK_PACKAGE.md)

These are tool-neutral engineering instructions, not Google AI Studio prompts. The existing ON HOLD decision under SRC-053 remains unchanged. Implementation/test states require evidence.

---

## Live Implementation Status Addendum — 2026-12-25 (UTC)

- **Phase 1 (`brain/jarvis_brain/`):** Contract/unit/integration suite implemented and passing in Linux container (`P1-T01`–`P1-T50`; `docs/PHASE_1/PHASE_1_ARCHITECTURE_AND_AUDIT.md`); real LLM weights and physical 4 GB MediaTek benchmarks remain `BLOCKED`.
- **Phase 2 (`app/`):** Native Kotlin/Compose host, `KotlinOfflineBrainBridge`, SAF `JARVIS_CARD` manager, UUID/Keystore identity, `LocalModelManager`, strict `ASSET-007` voice admission, and one-time consent-gated enrollment implemented and passing in JVM/Robolectric (`@Config(sdk = [36])`; 25/25 unit/UI tests including 50-cycle SD & voice stress loops; `docs/PHASE_2/PHASE_2_EVIDENCE_AND_P2_MATRIX.md`). Physical POCO M6 5G, real microSD unmount/SAF picker, missing `ASSET-007.ogg.enc.b64`, Chaquopy 17.2.0, and live ASR/TTS weights remain `BLOCKED / NOT RUN`.
- **Phase 3:** NOT STARTED. Phase count remains strictly 3.
