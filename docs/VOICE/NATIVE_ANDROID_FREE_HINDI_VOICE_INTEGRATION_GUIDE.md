# Native Android Free Hindi Voice Integration Guide (Tool-Neutral)

**Date:** 2026-12-27  
**Status:** Active Guide (Prototype 4 integrates `Oomni/mithi-v1-edge` 47.6M · 10 voices alongside `Oomni/mithi-tiny` 13.2M · 2 voices; CI & physical device verification tracked in `docs/LOGS/TESTING_HISTORY.md`)  
**Scope:** Strictly `thevloger2024/JARVIS` (MARK 37). Offline-only native Android (Kotlin + Jetpack Compose + ONNX Runtime CPU).  
**Related Requirements:** `JREQ-004`, `JREQ-005`, `JREQ-018`, `JREQ-019`, `JREQ-042`, `JREQ-067`, `JREQ-069`, `JREQ-070`, `JREQ-077`, `JREQ-078`, `JREQ-079`, `JREQ-080`.

> **IMPORTANT POLICY NOTICE (`SRC-053` / `AGENTS.md` Rule 24):**  
> Google AI Studio prompts and usage are **ON HOLD** for this owner because the official service enforces an 18+ eligibility requirement (`SRC-053`).  
> Do **not** use Google AI Studio, bypass age eligibility, or use another person's account.  
> Follow this **tool-neutral native Android contract** in any eligible, authorized Kotlin/Gradle/Android environment (for example, Android Studio, local Gradle CLI, or GitHub Actions CI).

---

## 1. Hard Safety & Architectural Boundaries

Every voice integration PR in `thevloger2024/JARVIS` MUST satisfy all of the following:

1. **Offline-only baseline:** Never declare `android.permission.INTERNET`, `ACCESS_NETWORK_STATE`, hosted AI APIs, Firebase, or cloud TTS/ASR.
2. **No OS or unapproved fallback:** Never fall back to `android.speech.tts.TextToSpeech`, cloud endpoints, or `ASSET-008` / `ASSET-009`.
3. **Preserve `ASSET-007` strictly:** Third-party open-source voices MUST live in separate temporary/selectable IDs (e.g., `MITHI-TINY-SATVIK`, `MITHI-TINY-CHARVI`, `MITHI-EDGE-*`). They must NEVER overwrite or silently substitute `ASSET-007`.
4. **No GPL `espeak-ng` bundled:** Use the native Kotlin Hindi/Hinglish G2P frontend (`MithiHindiG2p.kt`) + Apache-2.0 Misaki English dictionaries (`MithiEnglishG2p.kt`).
5. **No model weights in Git:** Never commit `.onnx`, `.onnx.gz`, `.bin`, `.safetensors`, `.model`, or private audio into Git. Fetch at build time using immutable Hugging Face commit SHAs, exact byte lengths, and SHA-256 verification.
6. **Single-repo isolation:** Never inspect, copy, or import code, voices, or assets from any other MARK repository (`AGENTS.md` Rule 1).

---

## 2. Live-Verified Free Open-Source Hindi Voice Comparison (2026-12-27)

All values below were inspected directly from Hugging Face API / model repositories on 2026-12-27.

| Model | License | Params | Compressed ONNX Size | Voices (Hindi + English) | Current JARVIS State | Notes |
| --- | --- | ---: | ---: | --- | --- | --- |
| **`Oomni/mithi-tiny`** (`b56ed156`) | Apache-2.0 | 13.2 M | ~9.9 MB | **2:** `satvik` (M), **`charvi` (F)** | **ACTIVE DEFAULT (Prototype 3 & 4)** | Lowest RAM & fastest latency; pure Kotlin G2P, no GPL `espeak-ng`. |
| **`Oomni/mithi-v1-edge`** (`7daa0316`) | Apache-2.0 | **47.6 M** | **35.81 MiB** (`37,544,433` bytes `.gz` excl. `writer_step.onnx.gz`) | **10:** 5F (`ahana`, `vaidehi`, `malini`, `jahnavi`, `charvi`) + 5M (`satvik`, `anirban`, `nakul`, `vasant`, `siddhant`) | **IMPLEMENTED (Prototype 4 · Selectable)** | ~3.6× larger than `mithi-tiny`, higher Hindi naturalness, 24 kHz mono, **identical `vocab.json` (1,146 bytes)**. Uses pure-Kotlin `SentencePieceUnigram` (`spiece.model`) + `bert.onnx` (`D=768`) + `old2new.npy` + lazy `.gz` extraction into `noBackupFilesDir`. |
| `Oomni/mithi-v2-flash` (`1fc0dd68`) | Apache-2.0 | 99.1 M | Not yet exported (`safetensors` ~199 MB bf16) | 10 (5M + 5F) | RESEARCH ONLY | No `onnx/` directory yet; too heavy for 4 GB RAM target (`POCO M6 5G`). |
| `rhasspy/piper-voices` (`hi_IN`) | MIT weights | Small VITS | ~60 MB/voice | Pratham, Priyamvada, Rohan | NOT SELECTED | Relies on GPL `espeak-ng` phonemizer. Avoid unless GPL-free G2P wrapper is separately cleared. |
| **`ASSET-007`** (Owner Voice) | Private Vault | TBD | Encrypted owner sample | Owner custom voice | **PRESERVED / TTS TRAINING PENDING** | Separate AES-256-GCM vault slot; never substituted. |

---

## 3. What Prototype 3 & Prototype 4 Shipped

### Prototype 3 (`v0.3.0-prototype3`, `versionCode = 3`)
- **Dual offline speakers inside `Oomni/mithi-tiny`:** `satvik` (Male · `MITHI-TINY-SATVIK`) and `charvi` (Female · `MITHI-TINY-CHARVI`).
- **Prosody Style Presets** (`MithiProsodyPreset`): `Crisp` (`writerTemp = 0.35`), `Balanced` (`0.70`), `Expressive` (`0.92`) alongside Rate (`0.70x–1.40x`) and Pitch (`0.80x–1.25x`).
- **Hindi Devanagari Preview** button in `Voice & Languages` + persisted speaker/prosody selection in `JarvisPreferences` (DataStore).

### Prototype 4 (`v0.4.0-prototype4`, `versionCode = 4`)
- **Selectable `Oomni/mithi-v1-edge` (`7daa0316`) offline engine** alongside `Oomni/mithi-tiny` (`Tiny (13M)` ↔ `Edge (47.6M)`), with **single-engine-in-RAM unloading** whenever switching engines.
- **All 10 Hindi/English/Hinglish voices** (`MITHI-EDGE-*`): Female (`Ahana` default, `Vaidehi`, `Malini`, `Jahnavi`, `Charvi`) + Male (`Satvik`, `Anirban`, `Nakul`, `Vasant`, `Siddhant`).
- **Pure-Kotlin `SentencePieceUnigram.kt`** (Apache-2.0 port of `mithi_tts/spm_unigram.py`, zero native C++ dep), **`MithiEdgeAssetVerifier.kt`** (compressed + unpacked SHA-256 checks into `noBackupFilesDir`), **`MithiEdgeOrtEngine.kt`** (`bert.onnx` `D=768` + `reader` + `writer_mem` + `writer_kv` + `decoder` reusing `MithiFrontend` & `MithiProsodyDecoder`), and **`MithiEdgeVoiceBackend.kt`**.
- **Strict `ASSET-007` isolation** maintained across `VoiceService.requestSpeechSynthesis(...)` and covered by `MithiV1EdgeVoiceTest`, `MithiTinyVoiceTest`, and `Prototype3VoiceAndEngineTest`.
- **Default engine remains `Tiny (13M)` (`Satvik`)** until physical `POCO M6 5G` RAM/thermal/audio benchmarking clears promoting `Edge (47.6M)` as default.

---

## 4. Pinned Artifact Table for Upgrading to `Oomni/mithi-v1-edge` (47.6M · 10 Hindi Voices)

**Immutable Model Revision:** `7daa03162a35644293950c8db367d9690e9552ee`  
**Model Base URL:** `https://huggingface.co/Oomni/mithi-v1-edge/resolve/7daa03162a35644293950c8db367d9690e9552ee/`  
**Demo Revision (Apache-2.0 frontend references):** `dcdf741ae787846167245e7b6e78cc39735f689f`  
**Demo Base URL:** `https://huggingface.co/spaces/Oomni/mithi-v1-edge-demo/resolve/dcdf741ae787846167245e7b6e78cc39735f689f/`

| Path | Size (Bytes) | Verified SHA-256 | Purpose |
| --- | ---: | --- | --- |
| `onnx/bert.onnx.gz` | `10513200` | `163c4b569cfa1c28bcd04a6a1f97a03906292c2f1d7781936b4b9334f7d9f35c` | Indic-BERT encoder (`pieces: int64[1, np]` → `hidden: float32[1, np, 768]`) |
| `onnx/decoder.onnx.gz` | `17829547` | `d6639c04b9a9c960d5b8af1158987bf3899d08ab99614b65ec7db81496e8d7b8` | 24 kHz mono iSTFTNet decoder (`ids`, `aln`, `f0`, `en`, `style[1,128]`) |
| `onnx/depth.bin.gz` | `1032156` | `64553d52166a79379f9f09f34f6536277bef0bbe9cf72607f7c699ce92a19a66` | 13 quantized prosody head weights |
| `onnx/depth.json` | `8616` | `c60daf21acbe9c3ba2f6fa6288d1aa763eaf82354e6dcec79a4a0f21afbee4ca` | Prosody head tensor offsets (`d=256`) |
| `onnx/mithi.json` | `832` | `912c4e690a6c85e68ac2ccc934e282e7162a373ee765707f6618cd39dd76f276` | Model config (10 voices, 11 languages, 24 kHz) |
| `onnx/old2new.npy.gz` | `247546` | `6f4f5b925eecd742de74571f608ff9a3390c89cae0af30aa378190b04d317855` | SentencePiece ID remap table for `bert.onnx` |
| `onnx/reader.onnx.gz` | `2474726` | `27d8b298d8cf781d1b408bcd92a124819d41b07be5d1b1aed7a730b8a022035a` | Reader encoder (`D=768` word vectors → hidden `H`) |
| `onnx/spiece.model.gz` | `2238533` | `9c56eb78e7e3e7a1a6e9158b201538adc01b8805ed8441b1abfe2943daa95081` | SentencePiece Unigram model (protobuf + nmt_nfkc char map) |
| `onnx/voices.json` | `26751` | `9511b76a336483848a0ea1964c8d02610f685805b3b0edf27eac398690812c08` | 10 × 256-float speaker vectors (first 128 floats → `style`) |
| `onnx/writer_kv.onnx.gz` | `2824544` | `224023d18da48907ab1198b827798de31d442da1a8e1d05db78c012a0fe6cb8f` | KV-cached autoregressive prosody writer |
| `onnx/writer_mem.onnx.gz` | `384181` | `f293561b49c6fac73cdf08e83397fc4d6b00a8a05b1d84104a7dac00f8c5416d` | Writer cross-attention KV cache initializer |
| `onnx/writer_step.onnx.gz` | `3209770` | `d4120dee33b75217bf8517079dc288d73e70c86a2bb306adc3fec8ec2a69b2fb` | Optional non-KV writer step (omit if using `writer_mem` + `writer_kv`) |
| `LICENSE` | `11357` | `c71d239df91726fc519c6eb72d318ec65820627232b2f796219e87dcf35d0ab4` | Apache License 2.0 |
| `config.json` | `3787` | `7454ea366ab9e58a5d671a64f063df28657206199c493fc8c90c5d662ab90dcf` | Full architecture metadata (`decoder`/`writer` int8, `indic_encoder` int4) |
| `demo/mithi_en.zip` | `1425823` | `a3d205b89d8ab5abaace1767b0c3fcd62ac2c031fe215f138e635c90c80f0cc9` | Misaki English G2P dictionaries (Apache-2.0) |
| `demo/mithi_py.zip` | `135234` | `31372ac7e714a9acc65cc2401cef6da96f0e8f8e78371bb41637c65e4479ef1b` | Reference `spm_unigram.py`, `vocab.json` (identical to `mithi-tiny`), `en_tok.json`, `en_tags.json` |

Total compressed `onnx/` size (excluding optional `writer_step.onnx.gz`): **37.58 MB** (`35.84 MiB`).

---

## 5. Step-by-Step Native Android Implementation Contract (Tool-Neutral)

When an eligible native Android developer/tool upgrades JARVIS to support `Oomni/mithi-v1-edge` as an optional higher-quality backend (without removing `mithi-tiny` or touching `ASSET-007`):

1. **Create a new feature branch** from current `main` (never commit directly to `main`, never force-push, and avoid routine `git pull` per Issue #37).
2. **Keep Gradle verification pinned:** Add a `PrepareMithiEdgeAssetsTask` (or optional Gradle property `-PincludeMithiEdge=true`) in `app/build.gradle.kts` downloading the exact table in Section 4 into `build/generated/mithi-edge-assets/voice/mithi-v1-edge/`, verifying **every** byte count and SHA-256 digest before extracting to assets. Bundle `LICENSE` and `NOTICE.txt`.
3. **Implement pure-Kotlin `SentencePieceUnigram.kt`** inside `app/src/main/java/com/example/voice/mithi/edge/`:
   - Direct port of Apache-2.0 `mithi_tts/spm_unigram.py` (varint protobuf reader, darts-clone UTF-8 precompiled char map normalizer, 32-bit float Viterbi segmentation). Zero native C++ dependency required.
   - Load `old2new.npy` (NumPy `.npy` header + little-endian int32/int64 remap array) to map SentencePiece piece IDs to compact `bert.onnx` vocabulary IDs.
4. **Implement `MithiEdgeOrtEngine.kt`** reusing `MithiDepthHeads.kt`, `MithiHindiG2p.kt`, `MithiEnglishG2p.kt`, and `MithiTextNormalizer.kt`:
   - `vocab.json` is **byte-for-byte identical** to `mithi-tiny` (1,146 bytes verified).
   - Step 1 replaces `word_encoder.onnx` with `bert.onnx`: feed `pieces: int64[1, np]`, mean-pool `hidden: float32[1, np, 768]` across each word's subword owner indices (`D = 768`).
   - Steps 2–5 (`reader.onnx` → `writer_mem.onnx` → `writer_kv.onnx` + 13 `depth.bin` heads → `decoder.onnx` with `style[1, 128]`) match `MithiOrtEngine.kt`!
   - Expose all 10 voices (`satvik`, `charvi`, `ahana`, `vaidehi`, `malini`, `jahnavi`, `anirban`, `nakul`, `vasant`, `siddhant`) as selectable IDs `MITHI-EDGE-*` while keeping `ASSET-007` completely isolated.
5. **Memory & thermal guard on 4 GB RAM (`POCO M6 5G`):**
   - Measure APK size, extracted disk footprint, cold-load RAM (peak RSS), first-chunk latency (ms), and thermal delta physically on POCO M6 5G before promoting `mithi-v1-edge` over `mithi-tiny` as default.
   - Never run `bert.onnx` + `decoder.onnx` simultaneously in `RECOVERY` / `DEEP_SLEEP` / `lowMemory` states.
6. **Verify gates before PR merge:**
   - Merged `AndroidManifest.xml` MUST NOT contain `INTERNET` or `ACCESS_NETWORK_STATE`.
   - Real ORT CPU synthesis unit tests pass for EN / HI / Hinglish across male + female voices (non-silent RMS, 24 kHz mono PCM16 WAV, distinct speaker bytes).
   - Static forbidden-pattern scan (`p2_t02`) passes.
   - Python suites (`brain/tests`, `toolchains/python/tests`, `voice-kit/python/tests`) pass.
   - Append exact commands, commit SHAs, APK SHA-256, and CI run IDs to `docs/LOGS/CHANGELOG.md`, `CHANGE_AUDIT.md`, `TESTING_HISTORY.md`, and `SESSION_AND_WORK_LOG.md`.

---

## 6. Mind & Engine Integration Pointer

Prototype 3 also wired the Kotlin Phase 1 Mind & Engine stack in `app/src/main/java/com/example/engine/`:
- `EngineMindPrimitives.kt`: `Utf8StreamDecoder`, `ChatTemplateFormatter` (`chatml`, `qwen2-chat`, `llama3-chat`, `gemma-chat`, `plain`), `ModelToolCallParser` (`<tool_call>` untrusted JSON proposals).
- `EngineCoordinator.kt`: Thread-safe `EngineLifecycleState` state machine, offline path checks, RAM/thermal/`PowerMode` governor gates, cooperative cancellation, and `unloadIfIdle()`.
- `MindEnginePipeline.kt`: Routes through `EngineCoordinator` when a verified local LLM driver is loaded (Gate G2/G5), and falls back honestly to `KotlinOfflineBrainBridge` + `LocalIntentRouter` when `MODEL_UNAVAILABLE`.

When an approved native `llama.cpp` JNI or LiteRT-LM driver passes Gate G2/G5, implement `LocalInferenceEngine` and pass it into `EngineCoordinator(engine = yourDriver)` inside `JarvisViewModel.kt`. Zero UI or Mind contract rewrites are needed.
