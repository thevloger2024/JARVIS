# Research Findings — 2026-12-24

## F-001 Shruti Hindi ASR — CANDIDATE_ONLY
Sources SRC-001/002. Report v1.0.0, 2026-10-19; 55M params; 29.5 MB quantized Cactus file (about 222 MB full precision); Hindi/English/Hinglish; Apache-2.0 reported. Offline and Android routes are described. Caveats include weaker English than large English ASR and normalization/noise/long-tail limitations. No download, integration or phone benchmark. Pin runtime/commit/notices/telemetry before any decision.

## F-002 sherpa-onnx — CANDIDATE_ONLY
Sources SRC-003/004/005. Local ASR/TTS/VAD/KWS/speaker features and Android demos. Exact release/commit, artifact-level license, ABI, model licenses, size/RAM/CPU/battery and target build remain unverified.

## F-003 Maya 2 Native — NOT_SUITABLE_FOR_PHONE_BASELINE
Sources SRC-006/007. TTS only, not ASR or chat LLM. 2.5B params, about 5GB BF16 weights, documented ~9.2GB single-seat GPU load peak; reference engine needs Linux/Python/CUDA/NVIDIA. Apache-2.0 weights/code plus upstream notices. Too large for target phone baseline on current evidence.

## F-004 Android app sandbox
SRC-008. Android apps run in per-app sandbox. Use public OS APIs/permissions/intents.

## F-005 NotificationListenerService
SRC-010. Receives posted/removed/ranking callbacks; correct manifest binding and listener lifecycle required; user enables access in settings. Dismiss API exists; open/reply depend on source actions/RemoteInput.

## F-006 FGS background restrictions — search-only
SRC-009 snippet: Android 12+ restricts background FGS starts; Android 14+ while-in-use permission checks. No unrestricted always-on microphone claim.

## F-007 Doze — search-only
SRC-011 snippet: Doze defers CPU/network, jobs/syncs/alarms. Prefer event-driven/deferrable work.

## F-008 Special permissions — search-only
SRC-014 snippet: user grants special access in Settings; app can guide/recheck, not force grant.

Indic-Transcribe-Flex, low-memory TTS, local conversational LLM, low-power wake word hardware and target phone capability remain unverified.


## F-009 Language Server Protocol — RESEARCHED, NOT INSTALLED
SRC-015. LSP 3.18 is a JSON-RPC protocol for reusable language-server features such as completion, go-to-definition and references. It is a navigation/diagnostic integration layer, not a compiler, runtime or code model. Exact server/version/license must be evaluated per language.

## F-010 Tree-sitter — RESEARCHED, NOT INSTALLED
SRC-016. Tree-sitter builds concrete syntax trees and supports incremental parsing and error-tolerant editing. Parser availability does not prove semantic analysis or compilation. Grammar repositories and bindings require separate version/license/quality checks.

## F-011 GitHub Linguist — RESEARCHED, NOT INSTALLED
SRC-019. Linguist detects repository/file languages and can distinguish binary, vendored and generated content. It is a discovery aid only; it does not understand program behavior, generate code or validate compilation. Grammar licenses may differ by grammar.

## F-012 Semgrep Community Edition — RESEARCHED, NOT INSTALLED
SRC-017. Semgrep CE documents a defined subset of languages and community/best-effort support; its documented CE analysis depth is more limited than the commercial offering. It cannot be the only security gate or be described as universal language support. Rule licenses must be checked separately from engine licensing.

## F-013 CodeQL — RESEARCHED, NOT INSTALLED
SRC-018. CodeQL documents a finite set of supported languages, compiler versions and framework coverage. Exact CLI/bundle/query-pack versions and the target build environment must be pinned; unsupported language/compiler combinations must be visible.

## F-014 OpenRewrite — RESEARCHED, NOT INSTALLED
SRC-020. The open-source supported-language page lists Java, Kotlin and Groovy plus selected structured data/build formats; recipe licensing can vary. It is a potential transformation adapter for a subset, not a universal language pack engine.

All findings above are architecture/research evidence only. No dependencies, rules, parsers or models were downloaded, approved or installed.

## On-device engine, portable storage and voice — 2026-12-25

### F-015 LiteRT-LM Android runtime — CANDIDATE_ONLY
Sources SRC-056/057. Official Google AI Edge docs expose an Android/JVM Kotlin API, EngineConfig model path, conversation APIs and selectable CPU/GPU/NPU backends. The supported-backend matrix is framework-level, not proof that a particular MediaTek GPU/NPU or model works. No dependency/model selected, downloaded or installed. Exact release, license, ABI, model format and physical performance still require review.

### F-016 llama.cpp Android — CANDIDATE_ONLY
Source SRC-058. Official Android guide documents an Android binding and GGUF metadata reading from ContentResolver Uri or app-private file, while inference model loading uses an app-private file path. A verified SD-to-private-cache staging workflow may be required. No model/runtime built or tested on the target phone.

### F-017 SAF and removable SD storage — PLATFORM_CONSTRAINT
Sources SRC-054/055. Android 11+ restricts selection of SD-card volume roots and protected directories in SAF. Removable app-specific files may disappear when the card is ejected; app-specific external data may be removed at uninstall. The design needs a user-selected portable archive, robust card state detection and export/restore. Do not make the card the only live database handle for a session.

### F-018 MediaTek Dimensity 6100+ hardware — DEVICE_PROFILE_REFERENCE
Source SRC-059. MediaTek's official specification lists two Cortex-A76 and six Cortex-A55 CPU cores, a Mali-G57 MC2 GPU, LPDDR4x and UFS 2.2. This is only reference information for this SoC; the owner's exact device/SoC is not yet audited and it does not guarantee an available AI NPU or a working accelerator delegate.

### F-019 sherpa-onnx local speech and speaker pipeline — CANDIDATE_ONLY
Source SRC-060. Its project documentation lists local ASR, TTS, VAD, speaker identification and speaker verification and includes Android/ARM platforms. Runtime and each exact pretrained model are separate items; Hindi/Hinglish quality, artifact licenses, model size and target-device benchmark remain unverified.

### F-020 Android app installation identity — DESIGN_CONSTRAINT
Source SRC-061. Android's official identifier guidance prefers the least restrictive/resettable identifier and advises avoiding hardware IDs such as IMEI/serial for normal app use. JARVIS will use a random installation UUID plus a device-scoped Keystore key; it will not treat hardware ID as identity.

### F-021 Android Keystore for device keys — DESIGN_CANDIDATE
Source SRC-062 (search-result evidence; page open unavailable during this session). Keep private key material within Android Keystore. Cross-device portable profile needs a separately reviewed user-unlocked export; never copy a handset-bound private key to SD.

### F-022 LoRA/PEFT — TRAINING_CONSTRAINT
Sources SRC-063/064. LoRA trains smaller update matrices while freezing the base model weights and may reduce the trainable parameter count; PEFT is not automatically memory-free. Training still requires datasets, compute, memory, evaluation, artifact versioning and rollback. Not a continuous 4 GB phone training plan.

All findings are planning/research only. No model, Python runtime, speaker profile, voice asset, APK or app source has been downloaded, installed, built or tested as part of this finding set.


### F-023 Retrieval-augmented generation and external memory — ARCHITECTURE_REFERENCE
Source SRC-065. The NeurIPS 2020 RAG paper describes combining parametric model memory with an explicit non-parametric retrieval store. JARVIS can improve recall and user-specific usefulness by retrieving approved external memory without changing base model weights. This supports a memory-first baseline, but does not by itself provide verified lifelong learning or correctness guarantees. No embedding model/vector database is selected.


### F-024 llama.cpp Android API floor and license — CANDIDATE_ONLY
Sources SRC-066/067. The official Android build example uses arm64-v8a and ANDROID_PLATFORM=android-28, with GGML_NATIVE, OpenMP, llamafile and OpenSSL disabled. The upstream project license file is MIT. This does not prove that API 24 builds are impossible; JARVIS currently has minSdk 24, so an API-24 native build must be attempted and verified before changing the app floor. No pinned revision or binary was created.

### F-025 Chaquopy 17.2 versus live JARVIS Gradle configuration — COMPATIBILITY_CANDIDATE
Sources SRC-068/069. Live JARVIS main declares AGP 9.1.1, Kotlin 2.2.10, Gradle wrapper 9.3.1, minSdk 24 and compile/target SDK 36. Chaquopy 17.2 documents AGP 7.3–9.5 and minimum API 24; it can add Python from a separate source directory and Python 3.11 supports 32-bit and 64-bit ABIs. Published compatibility is encouraging, but plugin integration, Gradle build, app startup and bridge behavior are NOT TESTED.

### F-026 LiteRT-LM Kotlin metadata gate — CANDIDATE_ONLY
Sources SRC-070/071. The current Kotlin guide explicitly says LiteRT-LM Android AAR versions 0.17.0–0.18.1 carry Kotlin metadata 2.4.0 and require Kotlin 2.3+; it says 0.16.1 builds with Kotlin 2.2+. JARVIS currently uses Kotlin 2.2.10. The precise metadata compatibility of v0.21.0 must be inspected from that exact artifact rather than inferred from an older-version note. No Kotlin upgrade or dependency was made.

### F-027 Qwen3-0.6B GGUF — UNAPPROVED MODEL CANDIDATE
Source SRC-073. The ggml-org conversion card identifies Qwen/Qwen3-0.6B as its source and lists Q4_0 429 MB and Q8_0 805 MB; it displays Apache-2.0. The card's quantization/size listing is not a RAM, latency, Hindi/Hinglish quality or battery benchmark. Exact file revision/SHA and artifact notice chain must be pinned before any owner-approved download. No model downloaded or installed.



### F-028 Termux-inspired Developer Environment and safe Git workflow — PARTIAL

Sources: SRC-080–SRC-089. A scoped, persistent local workspace and actual Git object/index/ref adapter can improve JARVIS's local coding and Git workflow. A terminal pane alone is not sufficient: push requires authenticated write permission; pull performs fetch plus an integration step and may modify the worktree or conflict. Use a JARVIS-owned typed command facade and app-private Git worktree; SAF is for explicit import/export. Termux's Android/Bionic environment and proot userland should not be mistaken for root or a general Android shell. JGit is the first engine candidate but has feature/performance tradeoffs; native Git is a secondary option. GitHub App least-privilege short-lived credentials are preferred; never paste tokens into terminal input. Do not embed a full Termux distribution or unrestricted package manager in the initial architecture. No implementation, package installation or device test is evidenced.
