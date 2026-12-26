# Research Session Log

Research tool: ChatGPT Web Search/Open interface; exact build/version not exposed (VERSION_UNAVAILABLE). Mode: fast search. Date 2026-12-24; per-query timestamps unavailable. Capture time: 2026-12-24T16:55:02+05:30.

## RS-20261224-001 — Model and Android scan
6 search queries:
1. Android foreground services, microphone/background restrictions, notification listener, Doze, Kotlin/Compose docs.
2. Shruti Hindi/English/Hinglish ASR 55M/29.5 MB report/source/license.
3. sherpa-onnx Android local ASR/TTS/wake-word/speaker ID/license.
4. Indic-Transcribe-Flex language/code-mix/license/Android.
5. Maya 2 Native Hindi/English TTS/model/license/GPU memory.
6. Android permissions, Notification Listener and Accessibility.
Pages opened: SRC-001 through SRC-008. No downloads or tests.

## RS-20261224-002 — Android APIs and dependency checks
8 search queries:
1. Microphone FGS/background rules.
2. Android 14 microphone while-in-use rules.
3. Compose navigation.
4. Android app architecture/testing.
5. NotificationListenerService and dismiss API.
6. sherpa-onnx license.
7. Shruti checksum source.
8. Maya 2 Native model card.
Android documentation snippets logged separately. No downloads or dependency approvals.

## RS-20261224-003 — Notification/Doze/special permissions
4 search queries:
1. NotificationListenerService cancelNotification.
2. FGS background-start restrictions.
3. Doze and App Standby.
4. Special permissions.
Opened SRC-010; SRC-009/SRC-011/SRC-014 snippets only.

## Earlier research group totals (RS-20261224-001–003)
18 search queries; 9 distinct URLs opened; 4 unique domains; 5 additional search-only URLs; 0 downloads; 0 code executions; 0 Android builds/benchmarks; 0 models/dependencies approved or installed. Older raw visit totals: UNKNOWN_NOT_RECOVERABLE.

## RS-20261224-004 — Coding Agent, Language Pack and learning-tool research
- Captured at: 2026-12-24T23:01:18+05:30 (Asia/Kolkata).
- Queries (6): official LSP specification/version and language-server reuse; Tree-sitter parser/grammar capabilities; GitHub Linguist language detection; Semgrep Community Edition supported languages/analysis depth; CodeQL supported language/compiler matrix; OpenRewrite language/data/build-format support and licensing.
- Pages opened: SRC-015 through SRC-020 (6 distinct URLs); no search-only URLs from this session were added to the catalog.
- Findings: language detection, parsing, LSP, compilation, transformations and static analysis are separate layers with different language coverage. No one evaluated tool is universal.
- Tool: ChatGPT Web Search/Open interface; exact product build/version unavailable (VERSION_UNAVAILABLE).
- Downloads/installations: 0; code executions: 0; model or dependency approvals: 0; Android builds/device benchmarks: 0.
- Outcome: modular Language Pack Manager and evidence-based L0–L5 support levels added to planning docs only; exact P0 toolchain and local coding model remain research backlog items.
- No third-party code was copied or installed; no other MARK repository was accessed or modified for implementation.

## Cumulative recorded totals as of 2026-12-24
Across the two recorded research groups (RS-20261224-001–003 and RS-20261224-004): 24 search queries; 15 distinct URLs opened; 9 unique domains; 5 additional search-result-only URLs; 0 downloads; 0 code executions; 0 Android builds/device benchmarks; 0 models/dependencies approved or installed. These are recorded-session totals, not a claim about earlier unlogged browsing.


## RS-20261224-005 — Google AI Studio native Android workflow and platform constraints
- Captured at: 2026-12-24T23:40:09+05:30 (Asia/Kolkata).
- Search queries: 10.
- Successfully opened: SRC-021–SRC-025 (5 distinct URLs; Google AI Studio Build mode, Firebase AI Studio integration, Android app codelab, Google Developers Blog, Google Cloud Gemini API key guidance).
- Search-result-only: SRC-026–SRC-031 (6 URL records; Android background-start/foreground-service restrictions, Doze/App Standby, NotificationListenerService, POST_NOTIFICATIONS and foreground-service changes). These are snippets, not opened pages.
- Newly observed domains: aistudio.google.com, firebase.google.com, codelabs.developers.google.com, developers.googleblog.com, docs.cloud.google.com. developer.android.com was already present in earlier records.
- Findings: Build mode provides a native Kotlin/Jetpack Compose Android generation path, emulator preview, optional physical-device install, GitHub two-way sync and ZIP export. AI Studio can offer Firebase services and Firebase AI Logic; those optional services are deliberately excluded from JARVIS because hosted inference violates its hard local-first/no-cloud-inference rule.
- Android platform notes: API 31+ background foreground-service starts are restricted; API 34+ requires applicable service types and while-in-use checks for sensitive FGS categories. Doze/App Standby defer background work; notification access requires user-granted special access and POST_NOTIFICATIONS is a separate runtime permission where applicable. Detailed current verification remains open for the exact target SDK.
- Tool/version: ChatGPT Web Search/Open interface; exact product build/version VERSION_UNAVAILABLE. AI Studio product page/version was not pinned.
- Downloads: 0. Code executions: 0. Dependencies/models approved or installed: 0. AI Studio Android app generations: 0. Android builds/emulator runs/device benchmarks: 0.
- Outcome: added a staged Android master plan, P1-only AI Studio prompt, acceptance matrix and Android implementation tree to a JARVIS-only planning branch. This is not application implementation.


## RS-20261225-006 — Android API compatibility and POCO M6 5G

- Date: 2026-12-25 (Asia/Kolkata); exact query timestamps unavailable.
- Searches: 21; opened URLs: SRC-032–SRC-040 (9); search-only records: SRC-041–SRC-044 (4).
- Findings: Android17/API37 is stable; AndroidX default minSdk is API24; API21–23 are a legacy lane; POCO M6 5G is the first physical-device target and its exact RAM/storage/installed build remain unaudited.
- ML Kit GenAI's reviewed custom-generation/agent list does not include POCO M6 5G. Android14/API34 alone does not establish Gemini Nano eligibility.
- NNAPI deprecation, OEM background behavior, capability detection and physical resource measurements must be addressed.
- Downloads/installations/code runs: 0. Android builds/emulator tests/POCO ADB audits/device benchmarks: 0. Models/dependencies approved or installed: 0.
- Outcome: compatibility matrix, device audit, acceptance criteria and JREQ-066 added to a JARVIS-only branch. No other MARK repository accessed or modified.


## RS-20261225-007 — Android coding tools, language runtimes and sandbox

- Date: 2026-12-25 (Asia/Kolkata); exact per-query timestamps unavailable.
- Queries covered: Chaquopy Android Gradle integration and supported Python versions; package licensing; Python build-host requirement; supported Android ABIs and minSdk; NDK/CMake native compilation; QuickJS embedding and license; Android isolatedProcess service; Google Play interpreted/dynamic code policy; Room/SQLite; Google AI Studio age availability; Android app toolchain packaging.
- Opened sources: SRC-045–SRC-050 and SRC-053 (7 distinct pages).
- Search-only sources: SRC-051–SRC-052 (2 references).
- Findings: Chaquopy 17.2.0 is a Gradle plugin which packages Python runtime into the Android app; current docs list Python 3.10–3.15, minSdk 24, and ABI-specific builds. Python 3.12+ is 64-bit only. The build machine also needs a matching Python major/minor version for some tasks. Current Chaquopy releases are open-source. No plugin has been applied to JARVIS because no Android app module exists.
- QuickJS is a potential embedded JavaScript engine with MIT licensing, but Android native build, ABI, host-bridge security and device behavior remain untested.
- Android's isolatedProcess service is a candidate isolation boundary; an adversarial proof is required before running untrusted code there.
- Google Play policies prohibit unauthorized executable-code downloads and constrain interpreted code loaded at runtime. No app-side arbitrary pip/npm/cargo downloads are planned.
- Google AI Studio has an official 18+ availability gate; the repository will use tool-neutral Android implementation documents instead of new AI Studio prompts.
- Downloads: 0. Installations: 0. Android builds, emulator tests and POCO physical tests: 0. Code fixtures were added to the repository but not executed by an Android runtime.
- Outcome: added language-toolchain matrix, runtime plan, feature mapping, Python/Chaquopy integration metadata/template and JREQ-067 on a JARVIS-only branch. All packs remain L0 or research candidates until reproducible tests pass.


## RS-20261225-001 — Python mind, on-device engine, SD-card portability, device identity and voice research

- Date: 2026-12-25 (Asia/Kolkata); exact per-query times not captured.
- Repository: thevloger2024/JARVIS only; active work branch plan/three-phase-engine-sd-card-voice-2026-12-25.
- Research queries covered: native Android local LLM runtimes; LiteRT-LM Kotlin API; llama.cpp Android and GGUF; Android SAF/removable SD restrictions; Android app-specific external storage lifecycle; MediaTek Dimensity 6100+ official reference specs; Android unique-ID guidance; Android Keystore; sherpa-onnx local ASR/TTS/VAD/speaker ID; PEFT/LoRA training constraints; RAG external memory.
- Sources added: SRC-054–SRC-065. Official Android/MediaTek pages that were only available as search excerpts are explicitly marked search-only; opened runtime/project/docs are distinguished from downloaded artifacts.
- New research and implementation specs: ON_DEVICE_AI_ENGINE_SD_CARD_VOICE_RESEARCH.md, PHASES/THREE_PHASE_MASTER_PLAN.md and TREES/AI_BRAIN_ENGINE_STORAGE_TREE.md.
- Runtime/model disposition: LiteRT-LM and llama.cpp are runtime candidates; sherpa-onnx is a speech-runtime candidate; no model, runtime, voice asset or APK was downloaded, approved or installed.
- Owner assets: current tracked JARVIS tree did not identify the previously supplied voice recording or the two requested Hugging Face voices. Their exact identifiers, URLs, licenses and checksums remain pending; no substitute assets invented.
- Target profile: 4 GB MediaTek class described by owner; exact handset/SoC/API/ABI and SD capacity remain unaudited. POCO M6 5G remains the repository's first physical target.
- Design decisions: exactly three phases; 50 distinct tests per phase plus critical stress repetitions; Python brain separate from native local inference; SD card as portable durable data home; random app UUID + Keystore identity; one-time encrypted speaker enrollment; approved memory/experience before any weight training.
- Application implementation/build/emulator/device/voice/SD/model tests: NOT RUN. This research session does not claim implementation or test passes.
- Google AI Studio remains ON HOLD under SRC-053; no AI Studio prompt or access flow generated.


## RS-20261225-002 — Maintainer review of Phase 1 real inference blueprint

- Date: 2026-12-25 (Asia/Kolkata; exact minute not captured).
- Repository: thevloger2024/JARVIS only; read-only baseline `main` @ `21165182b4cdbabb326aa4efaf6743f851f8bbf4`.
- Reviewed the owner-supplied Gemini blueprint and re-opened official upstream pages for llama.cpp Android build/license, Chaquopy 17.2 Android/version compatibility, LiteRT-LM Kotlin metadata/releases, Google AI Edge MediaTek NPU list, ggml-org Qwen3-0.6B GGUF card, and MediaTek Dimensity 6100+ product specifications.
- Live project facts checked: AGP 9.1.1; Kotlin 2.2.10; Gradle wrapper 9.3.1; compileSdk 36; minSdk 24; targetSdk 36; only `:app` module; no Chaquopy plugin, NDK/CMake integration or concrete model adapter; manifest has no INTERNET permission; Python Brain declares Python >=3.11 and zero runtime dependencies.
- Corrections: preserve minSdk 24 while testing whether llama.cpp can build at that API; do not assume a Kotlin 2.3+ AAR from a note that explicitly covers 0.17.0–0.18.1; treat LiteRT issue #5203 as an unadjudicated allegation; distinguish the ggml-org Q4_0 429 MB listing from Q4_K_M files in third-party conversion repos; do not convert generic RAM estimates into device limits.
- Findings: llama.cpp/arm64 CPU is a conditional PoC candidate; Chaquopy 17.2 is a compatible documented Python-host candidate; LiteRT-LM remains secondary under the current Kotlin compiler gate; Qwen3-0.6B GGUF is an unapproved candidate only.
- Added sources SRC-066–SRC-073 and findings F-024–F-027. Updated R-010/R-018; added backlog tasks RQ-018–RQ-020; no runtime/model selection was approved.
- No model/dependency/binary downloaded, no code/Gradle/manifest changed, no test/build/benchmark executed. All implementation gates remain NOT RUN or BLOCKED. Google AI Studio remains ON HOLD under SRC-053.


## RS-20261225-003 — llama.cpp Android API-24 native PoC preparation

- Date: 2026-12-25 (Asia/Kolkata).
- Repository: thevloger2024/JARVIS only; base main SHA 2d0b8b2b442070e31c3b59dfdbce2f6ff8b4e1e9.
- Reviewed the current llama.cpp release list and exact b13709 pre-release commit 4d2408eae12dd2c937c6ee5d3325f2fcbcd9b009; inspected its CMake options, Android guide, JNI public header and MIT root license.
- Pinned Android NDK r30 (30.0.16248370), Android SDK CMake 3.22.1, Ninja, arm64-v8a and android-24 as build-only inputs.
- Source/license/tool versions are recorded in native/llama_cpp_poc/PINNED_DEPENDENCIES.md and docs/PHASE_1/LLAMA_CPP_API24_POC.md.
- Exact source configure/build, transitive license/SBOM scan, API24 binary verification and phone/device tests are NOT RUN. No model or weights downloaded; no production dependency approved.


## RS-20261225-004 — G2 native API24 compile/link evidence verified

- Date: 2026-12-25 (Asia/Kolkata).
- Repository: thevloger2024/JARVIS only; PR #15 merge main SHA 48ad1c9131af1ecee7798fdd288d258399dddcc9.
- Reviewed actual GitHub Actions workflow run 51749129194 and job logs, not just the run summary. The run completed SUCCESS at 2026-12-25T07:43:39Z (13:13:39 IST).
- Confirmed NDK r30 / CMake 3.22.1 installation, CMake configure for Android API24 / arm64-v8a, 80/80 Ninja actions, llama.cpp + JNI shared-library link and llvm-readelf Class ELF64 / Machine AArch64 checks.
- Recorded shared library SHA-256 9625b60ac237e9299bf2ceebdc3df19500aecd77861f37bfee4703a16e1f5386 and temporary artifact ID 17834188810.
- G2 compile/link proof is PASS. G1 remains PARTIAL because transitive license/SBOM review is incomplete. No Android app/phone/model inference benchmark was executed; no production runtime or model was approved.



## RS-20261225-005 — Termux-inspired Developer Environment and Git workflow research

- **Access time:** 2026-12-25T14:35:18+05:30 (Asia/Kolkata).
- **Repository:** `thevloger2024/JARVIS` only. Inspected `main` at `a11f6bd4b902d993fde172bce9d62116332dd6b8`; current Android app is native Kotlin/Compose, has an existing Code Studio plan and Git policy, and the manifest intentionally omits INTERNET. No other MARK repository was accessed.
- **Research questions:** whether a Termux-like Android environment improves local Git/developer workflows; Termux's Bionic/proot and filesystem model; Android SAF and isolated service constraints; JGit vs native Git tradeoffs; GitHub authentication/token expiry; safe Git pull/push semantics.
- **Queries:** `Termux execution environment Android Bionic proot filesystem layout`; `Android Storage Access Framework persistable URI permissions`; `Android Service isolatedProcess permissions`; `JGit fetch push limitations Android pure Java`; `GitHub Apps OAuth expiring tokens January 5 2027`; `GitHub Git authentication HTTPS SSH`; `git pull fetch merge git push remote refs`.
- **Tool/version evidence:** web research via ChatGPT web search/open (exact underlying search engine version: VERSION_UNAVAILABLE); connected GitHub repository reads; GitHub repo API metadata. No external code executed, no dependencies downloaded and no device test run.
- **Opened/inspected source IDs:** SRC-080–SRC-089; URLs and evidence class are recorded in SOURCE_CATALOG.md.
- **Findings:** a durable private workspace and real Git adapter improve local status/diff/branch and controlled remote workflows; terminal text alone does not confer auth or write access. Termux's userland is not an unrestricted/root Linux VM. JGit is a plausible first pure-Java candidate with fidelity/performance gaps; native Git is a fallback candidate. SAF is suited to user-mediated import/export, not guaranteed live Git execution. Android isolatedProcess is a candidate boundary, not proof of sandbox safety. Pull is a fetch plus integration and can modify files/conflict; preview and approval are mandatory.
- **Disposition:** recommend a JARVIS-owned typed-command developer environment in Code Studio; do not embed full Termux distribution/package manager/root. Git remote scope remains only JARVIS. Add JREQ-081 and a 36-case NOT RUN test plan.
- **Open gates:** pinned JGit/native Git version and license/SBOM; API/ABI/AGP compatibility; repository-size benchmarks; GitHub App grant and token lifecycle; INTERNET manifest review; isolated-worker adversarial tests; POCO/API/OEM tests.


## RS-20261225-006 — Optional HeyGen multilingual voice adapter

- **Date:** 2026-12-25 (Asia/Kolkata); exact action timestamp not captured in this log.
- **Repository:** `thevloger2024/JARVIS` only; branch `feat/optional-heygen-multilingual-voice-module-2026-12-25`, based on main `53dc98a25e67b3c3715f598f25c765e83989a1fa`.
- **Queries / sources:** reviewed the official HeyGen Generate Speech API reference (SRC-090), language support Help Center page updated 2026-12-15 (SRC-091), and List Audio Voice Languages endpoint (SRC-092). URLs and evidence notes are in SOURCE_CATALOG.md.
- **Findings:** the TTS API accepts a selected voice ID, text and language; the response provides generated audio metadata. The published language list applies to stock voices and Instant Voice Clones on paid plans, but HeyGen notes that not every voice engine supports every listed language. A public voice-language list does not prove exact private clone compatibility.
- **Disposition:** add a separate optional Python cloud adapter with exact selected voice binding, requested language, two explicit opt-in gates, server-side secrets and no automatic retry/fallback. Keep the Main Assistant and existing VoiceKit offline-only. The caller must prepare translated text; this adapter performs TTS, not translation.
- **Tests / access:** fake-transport unit tests only; no live HeyGen API request, no generated audio during this research step, no clone language sweep, no Android/Gradle/device tests. Route activation, text-sharing approval, plan/retention terms and Android network integration remain NOT APPROVED / NOT RUN.
- **Google AI Studio:** remains ON HOLD under SRC-053; no access prompt or workaround prepared.


## RS-20261225-006 — Owner adjudication / integration rejected (2026-12-25T22:06:57+05:30)

- The owner explicitly reiterated that no hosted API is to be used in the JARVIS repository. The earlier exploration of HeyGen endpoints was research only and the attempted optional API adapter was an incorrect implementation choice.
- The adapter, tests and setup guide have been removed from the cleanup branch. JREQ-082, ASSET-013 and the proposed API route have been withdrawn. The canonical requirement count is restored to 81 (JREQ-001–JREQ-081).
- SRC-090 and SRC-092 remain as provenance for the rejected research only; they are not active integration references or permission to call the provider. No live HeyGen API call was made by the repository code.
- The owner's external HeyGen clone remains outside JARVIS. The Android Main Assistant remains governed by the project's offline/local-only voice rules; no INTERNET permission or alternate voice is introduced.

## RS-20261225-007 — First ASSET-007 local IndicF5 prototype

- Timestamp: 2026-12-25T23:52:51+05:30 (Asia/Kolkata).
- Repository: thevloger2024/JARVIS only; starting main a96f5ce8b0aa215553afdbc7b4741019a44613a4; implementation branch feat/asset007-basic-local-tts-windows-2026-12-25.
- Owner direction: first basic local/offline TTS test must condition on the selected ASSET-007 reference; no HeyGen, hosted TTS API, cloud inference or voice substitution. The owner attested that permission from the recorded speaker is held for this intended use.
- Research: opened official model card SRC-093 and official source README SRC-094. Confirmed reference audio and its exact transcript are required; upstream installation guide documents Python 3.10; current model card identifies MIT licensing and Hindi support. The card notes Indic-Speak is available/recommended, but the existing JARVIS IndicF5 backend is retained for this first scoped prototype.
- Artifact metadata: connected Hugging Face repo metadata reports model revision fb652a96e508091045890dae5bb99fe511facbcf, repository storage 1,405,840,389 bytes, model.safetensors 1,402,789,408 bytes. No model weights were downloaded by this maintainer session.
- Implementation scope: add isolated Windows Python 3.10 setup, pinned model download helper, local reference audio conversion, interactive exact-transcript runner, offline environment flags, atomic WAV output helper, tests and governance updates. Model weights, raw/encrypted reference audio, transcript, private unlock key and generated WAV remain outside Git.
- Language boundary: first prototype supports Hindi only. English/Hinglish, model fine-tuning, Android runtime integration and physical-device playback remain NOT VERIFIED.
- Testing: helper source tests and CI results are recorded separately; real IndicF5 inference and voice similarity were NOT RUN by this maintainer session.


## TTS architecture research — 2026-12-26T15:57:27+05:30

- Question: select a compact TTS architecture for a new scratch-initialized, single-speaker ASSET-007 student.
- Sources inspected: Ampixa/sanoTTS repository README (SRC-095) and docs/distillation-recipe.md (SRC-096); both read through the connected GitHub repository source.
- Findings: one documented path distills a Piper 192-dim latent interface and teacher-initializes the decoder; a separate heart/heart-nano family uses a 100-band mel interface and noise-fed ConvNeXt/iSTFT decoder. JARVIS selects the latter topology to avoid importing a speaker-specific decoder. All JARVIS weights start random.
- Reuse boundary: architecture concepts only. No source code, weights, model, G2P implementation, audio, or dataset copied/downloaded.
- Result: R-028 PARTIAL; source foundation added. Training data, Hindi G2P, alignment and all quality/device gates remain blocked.
