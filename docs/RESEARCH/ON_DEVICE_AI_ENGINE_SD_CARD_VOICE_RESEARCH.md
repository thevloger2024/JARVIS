# On-Device AI Brain, Engine, SD-Card, Device Identity and Voice Research

**Research ID:** J37-RSCH-BRAIN-SD-VOICE-001  
**Access date:** 2026-12-25 (Asia/Kolkata); exact per-query timestamps not captured.  
**Repository:** thevloger2024/JARVIS only.  
**Status:** Research findings and implementation constraints; all tools/models remain candidates unless separately approved.

## 1. Research questions

1. How do AI model weights, tokenizers, inference engines and application orchestration fit together?
2. Which current Android-native local inference options are realistic to prototype?
3. Can an SD card hold JARVIS's model, persistent memory, voice profile, device registry and APK?
4. What happens when the SD card is removed, the app is uninstalled or the same card is moved to another phone?
5. How should JARVIS recognize an installation without non-resettable hardware IDs?
6. How can voice be enrolled once, stored privately and reused without repeated calibration prompts?
7. What does “learns as it works” mean without pretending that a phone continuously trains model weights?
8. What can be claimed for a 4 GB MediaTek Android device before physical testing?

## 2. How a modern AI assistant works

### 2.1 The learned model

A foundation model consists of learned parameter tensors, a tokenizer, model configuration and a conversation template. User text is tokenized into IDs; the model applies repeated attention/feed-forward operations and samples or selects next-token probabilities until a stopping condition is reached. Quantization reduces numerical precision and weight size, with possible quality/performance trade-offs. The model needs RAM for active weights, KV/context cache, execution buffers and tokenizer/runtime overhead. Persistent storage does not substitute for working memory.

### 2.2 The engine

The inference runtime owns file parsing, model loading, tokenizer/template binding, tensor operations, CPU/GPU/NPU backend selection, context/cache management, token streaming, cancellation, thread scheduling and unload. Runtime and model are different artifacts and licenses. ASR/TTS, speaker ID, embedding and reranking are separate tasks and generally need separate models.

### 2.3 The JARVIS brain

The Python brain should be the project-owned decision coordinator around the language model. It accepts typed input, gathers relevant permitted memory, builds context, classifies intent, plans bounded tasks, asks the local LLM for reasoning when needed, validates proposed tool calls, checks permission/capability, requests approval for sensitive actions, invokes typed tools and validates results. This is what makes a model-backed assistant an application agent. The model itself must never be trusted as an executable command source.

### 2.4 The Android host

The native app owns lifecycle, UI, permissions, SAF access, audio capture, Android Keystore, notifications, background constraints, device capability detection, app installation and user-visible control. Use Kotlin/Compose for Android integration and a narrow bridge to the Python brain and native inference runtime. Keep long model initialization and inference off the UI thread.

## 3. Android inference candidate comparison

| Candidate | What official documentation establishes | JARVIS disposition |
|---|---|---|
| LiteRT-LM | Android/JVM Kotlin API; model path supplied to EngineConfig; CPU/GPU/NPU backend choices; tools and multimodal support are model-dependent | First runtime candidate to prototype; not approved/installed; specific MediaTek backend and model fit unverified |
| llama.cpp Android | Android binding; GGUF metadata can be inspected from a ContentResolver URI or app-private file; inference model is loaded through an app-private path | Second runtime candidate; useful comparison; exact build/ABI/model/thermal measurements required |
| ML Kit GenAI / Gemini Nano | Device/model/API eligibility is limited and must match the official supported-device/runtime list | Not presumed available on the target. No hosted model fallback. |
| Python / Chaquopy | Existing JARVIS coding-toolchain research describes a candidate packaged Python runtime; plugin and Python compatibility/ABI need clean build proof | Candidate to host the mind, not a language model or inference engine. Keep model execution in its optimized native runtime adapter. |

No version in the table is a final dependency decision. Pin exact current release only after clean build, license, ABI, native dependency, security and device testing.

### Recommended proof-of-concept order

1. Implement a small runtime-neutral interface and manifest validator.
2. Load an explicitly licensed test model with LiteRT-LM CPU backend using its documented Kotlin API.
3. Build the same functional prompt/test harness with llama.cpp using a GGUF candidate.
4. Capture model bytes, quantization, tokenizer/template, context, cold load time, warm first-token latency, decode rate, peak RSS/PSS, thermal rise and battery use.
5. Try GPU only after capability discovery, native-library/driver availability and physical test; try NPU only with the exact supported vendor backend.
6. Compare offline network traces and process stability.
7. Record the selected runtime/model as an approved decision only after measured evidence and owner review.

## 4. 4 GB RAM and MediaTek findings

The exact SoC is not identified solely by the phrase “MediaTek processor.” MediaTek's official Dimensity 6100+ specification page lists a 64-bit octa-core CPU (2 Cortex-A76 up to 2.2 GHz and 6 Cortex-A55 up to 2.0 GHz), LPDDR4x, UFS 2.2 and Mali-G57 MC2 GPU. This is evidence that MediaTek devices have real CPU/GPU capabilities; it does not prove that a given model has an available AI NPU or that a runtime can use the Mali GPU.

Engineering consequences:
- Read exact SoC, ABI, API level and OEM firmware from the physical phone before model selection.
- Use CPU as the baseline; never assume a Mali GPU is compatible with a specific accelerator delegate.
- A general LiteRT-LM CPU/GPU/NPU platform matrix is not a per-chip compatibility matrix.
- Runtime backend discovery must be followed by a real-device benchmark.
- A 1B-class 4-bit model may be included as one benchmark candidate, not as a final model-size promise. Measure full working-set RAM; do not estimate from weight file size alone.
- The phone must still have room for Android, app UI, Python runtime, local storage, tokenizer, model context, audio stack and temporary staging. Test low-memory pressure and app process death.
- Do not count virtual/extended RAM as physical memory.
- SD card capacity cannot solve RAM constraints. Preserve the complete JARVIS feature architecture even when a particular heavy model/device combination is marked BLOCKED.

## 5. SD-card access and portability

### 5.1 Android storage rules

Prefer the Storage Access Framework and a user-selected directory URI. The Android 11+ system picker restricts selecting certain volume roots and protected directories including reliable SD-card roots. A selected child folder under the SD volume may work where the OEM exposes it. Persist the returned URI grant where possible and re-check access after reboot, card replacement, update and permission revocation.

App-specific files on removable external storage are not guaranteed to exist while the card is ejected. App-specific directories may be removed when the app is uninstalled. They must not be the only copy of data the owner expects to survive. Use a portable user-selected archive and explicit export/restore behavior.

### 5.2 Portable layout

The canonical proposed layout is defined in THREE_PHASE_MASTER_PLAN.md, section 7. Keep:
- models + manifests/checksums,
- encrypted memory snapshots + change journal,
- encrypted voice profile,
- device registry with JARVIS-generated IDs/public fingerprints,
- APK package and release metadata,
- redacted logs and integrity manifests.

The card is the portable source of truth for durable exportable memory/model/profile data. A small internal transactional working cache can protect active sessions, but it must be explicitly labelled as unsynced while the card is absent. Never silently fork or lose memory.

### 5.3 Safe model loading

Some Android runtimes accept a local filesystem path rather than an arbitrary SAF URI. The app may need to copy the selected, hash-verified model into a private app cache before loading. This requires enough internal free space, a second integrity check, cancellation handling and deletion after unload. The SD card still holds the master copy; the staging copy is temporary. Record both card and internal storage requirements.

## 6. Device recognition without hardware surveillance

Android identifier guidance recommends preferring resettable identifiers and avoiding hardware IDs such as IMEI and serial in ordinary app use. JARVIS should create a random installation UUID and a per-installation Keystore key pair. Store only the UUID, friendly label and public-key fingerprint in the portable card registry. Keep the private key in Android Keystore.

A new phone is a new JARVIS installation. When the card is inserted, the app reads prior registry entries and lets the owner add a new device. It must not falsely claim the phone is the same physical hardware. The card registry is for continuity, not authentication. Reinstalling the app may create a new UUID unless the owner restores a profile; this is normal and privacy-preserving.

## 7. Voice recognition, TTS voices and privacy

### 7.1 Separate voice functions

- ASR: converts speech to text.
- TTS: converts assistant text into spoken output and selects the assistant's spoken voice.
- Speaker identification: estimates which enrolled speaker is speaking.
- Speaker verification: compares speech to an enrolled profile under a threshold.
- Wake-word: low-power detection of a particular phrase; not the same as identifying a person.
- Voice enrollment: an explicit process that creates a speaker template. It is not the same as ASR quality calibration.

sherpa-onnx documents local Android-capable speech functions including ASR, TTS, VAD, speaker identification and speaker verification. This is a promising runtime candidate, but each exact pretrained model and language must be reviewed separately. No selected voice model or supplied asset is yet verified.

### 7.2 One-time owner enrollment

Use one explicit enrollment ceremony with consent and a visible microphone indicator. Store a compact speaker embedding/profile encrypted at rest; discard raw audio by default. Normal sessions use this profile without repeated calibration. Provide manual fallback when the signal is uncertain. Re-enrollment is only needed for a missing/corrupt profile, user request or materially changed microphone conditions/device profile.

A voice match must never be the only proof for high-risk actions. Voice can be replayed or imitated. Keep Android credential/biometric confirmation for protected actions.

### 7.3 Moving the voice profile across phones

Android Keystore protects device-local key material and does not provide a reason to copy its private key to an SD card. A phone-bound ciphertext may not decrypt on a different phone. Design a separate portable encrypted export that is unlocked by an owner-controlled secret on the new phone, after cryptographic review. Do not store the secret on the card. If the owner does not choose portable unlock, offer a one-time new-device enrollment rather than repeated daily tests.

### 7.4 Existing owner/Hugging Face voice assets

Current tracked JARVIS repository tree and code search did not identify the previously mentioned owner voice asset or the two Hugging Face TTS voices. Their names/URLs/models/licenses cannot safely be inferred. Keep the three requested asset slots pending. Never invent replacement voices. Each selected voice needs an exact Hugging Face repo/model ID, creator, model card, license, redistribution permission, commit/revision, checksum, file size, sample rate, supported language, quality evaluation and Android resource result before packaging.

## 8. “AI trains itself” — correct distinction

Persistent memory and retrieval can make the assistant more useful over time without altering weights. Save approved facts/preferences/corrections with source, confidence, date, retention, owner controls and deletion links. A validated coding experience ledger can retain reproducible lessons after tests. It must not automatically ingest private code or conversations as training data.

LoRA/PEFT fine-tuning freezes most or all base weights and trains smaller adapter matrices. This reduces trainable parameter count but does not eliminate training memory or compute needs. Do not promise phone-side training on the 4 GB device. If pursued later, it is an offline, versioned, separately authorized process with curated data, licenses/consent, held-out evaluation, adapter hash and rollback. This is not a fourth project phase; it is only an optional method inside the existing three-phase scope after an owner decision.

## 9. Practical dependency map: what JARVIS needs

| Need | Purpose | Current state |
|---|---|---|
| Python brain package | planning, memory, routing, policy, task lifecycle | Design only |
| Local LLM model + tokenizer + template | natural-language reasoning and generation | No approved model; installed count 0 |
| Native inference runtime | run model tensors on Android | LiteRT-LM and llama.cpp candidates |
| Python/Android bridge | call brain from native Android safely | Chaquopy is existing candidate; not built/selected |
| Kotlin/Compose app | UI, Android lifecycle, storage, permissions, audio | No app source yet |
| Local database | memory/task state/index metadata | Schema design only; no library selected |
| Embedding/retrieval component | search user-approved memory | Not selected; keyword/structured retrieval can be initial baseline |
| ASR/TTS/VAD/speaker model packs | voice input/output/identification | sherpa-onnx runtime and Shruti ASR candidates only |
| SD-card manager | SAF folder, integrity, journal, restore | Design only |
| Identity manager | random install ID + Keystore key | Design only |
| Permission/policy broker | limits phone actions and tool calls | Design only |
| Diagnostics/logging | exact status and safe recovery | Existing plan only |
| Model/asset/dependency registries | license/source/hash/version tracking | Registries exist; new candidates not yet approved |
| Build/test pipeline | reproducible APK and test proof | No Android app build exists |
| Signed APK and card package | offline installation and portability | Not built |

## 10. Research limitations

- The exact 4 GB handset model/SoC/Android/ABI was not audited during this research run.
- The SD card capacity, free space, filesystem, integrity and sustained throughput are unknown.
- No candidate model, runtime, voice model, Python runtime or tool binary was downloaded, installed or benchmarked.
- A few official Android pages returned search-result excerpts but were not opened successfully; their evidence state is marked search-only in the source catalog.
- A published framework backend list is not a compatibility promise for the target phone.
- The project currently has documentation/config fixtures only, no Android application source and no APK.
