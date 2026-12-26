# AI Model Registry

Initial installed/verified model count: **0**. This repository is planning-only.

| ID | Candidate | Role | Version | Size | License | Status |
|---|---|---|---|---|---|---|
| MODEL-CAND-001 | Shruti Hindi | ASR | v1.0.0 report 2026-10-19 | 29.5 MB quantized | Apache-2.0 weights/repo; confirm exact artifact notices | CANDIDATE_ONLY |
| MODEL-CAND-002 | sherpa-onnx | Runtime, not model | Exact release/commit not pinned | Artifact-dependent | Top-level license page reviewed; verify exact artifacts | CANDIDATE_ONLY |
| MODEL-CAND-003 | Maya 2 Native | TTS | Checkpoint 1.0, 2026-10-25 | ~5 GB BF16; ~9.2 GB GPU loading peak | Apache-2.0 weights/code plus upstream notices | NOT_SUITABLE_FOR_PHONE_BASELINE |
| MODEL-CAND-004 | Indic-Transcribe-Flex | Unknown | No verified source | Unknown | Unknown | UNVERIFIED; DO NOT USE |

Every future entry needs exact name/version/commit, URL, author, file/checksum, params/quantization/size, weights/code/data licenses separately, task/languages, runtime, Android API/ABI, CPU/GPU/NPU, RAM/storage, latency/battery, offline/network/telemetry/privacy, dates, owner approval, tests, old/new version and rollback.

| MODEL-CAND-005 | Local code-capable model | Code generation, explanation and repair | Not selected | Unknown | Unknown | RESEARCH_REQUIRED; NOT APPROVED |

MODEL-CAND-005 is a research placeholder, not a named model or recommendation. Must be evaluated for offline behavior, Android ABI/runtime, quantization, license, context, tool use, code quality, RAM/storage/latency/battery, privacy, security and target-device evidence before any approval.

## Additional runtime / voice candidates — 2026-12-25

| ID | Candidate | Role | Version | Size | License | Status |
|---|---|---|---|---|---|---|
| RUNTIME-CAND-001 | LiteRT-LM | Android local inference runtime; not a model | Current official Kotlin API reviewed 2026-12-25; pin exact package only after build review | Runtime/package size not measured | Exact shipped artifact/dependency notices to review | CANDIDATE_ONLY; SRC-056/057 |
| RUNTIME-CAND-002 | llama.cpp Android binding | Local inference runtime; not a model | Current Android guide reviewed 2026-12-25; pin exact commit/release before build | Depends on ABI/build options; not measured | Exact source/dependency notices to review | CANDIDATE_ONLY; SRC-058 |
| VOICE-RUNTIME-CAND-001 | sherpa-onnx | Local speech runtime; not a speaker/ASR/TTS model | Exact release/commit not pinned | Artifact/model-dependent | Exact Android binary and individual model licenses to review | CANDIDATE_ONLY; SRC-060 |
| MODEL-CAND-005 | ai4bharat/IndicF5 | Reference-conditioned local TTS; first desktop prototype, Hindi only | HF revision fb652a96e508091045890dae5bb99fe511facbcf (2026-12-25) | 1,402,789,408-byte model.safetensors; 1,405,840,389-byte repository storage | MIT model card; review model access terms and upstream code/dependency notices | SOURCE_CANDIDATE; local weights/inference NOT RUN; SRC-093/SRC-094 |

No new foundation LLM is selected. Installed/verified production model count remains **0**. MODEL-CAND-005 is a desktop TTS prototype candidate only; it is not installed or approved for Android. A runtime, ASR model, TTS model/voice, speaker-identification model, embedding model and LLM are separate artifacts. No owner-provided voice asset or the two described Hugging Face voice assets were identified in the current tracked JARVIS tree; preserve pending intake slots and do not invent asset IDs or URLs.


Voice asset distinction (2026-12-25): ASSET-007 is an encrypted owner-supplied audio reference, not a TTS model or installed runtime. The Main Assistant voice identity is fixed to ASSET-007; no model/backend is installed and no synthesis/clone is claimed. A separate, licensed local TTS synthesis backend must be reviewed and tested before speech output becomes Ready.
---

## Phase 1 Model Inventory Status — 2026-12-25 (UTC)

- **Approved / installed local LLM weights:** **0** (`BLOCKED`).
- **Contract adapters implemented in `brain/jarvis_brain/models/`:**
  - `UnavailableModelAdapter` — honest default returning `MODEL_UNAVAILABLE` / `MODEL_MISSING` (no cloud fallback).
  - `FakeContractModelAdapter` — **test-only contract adapter** (`contract_only = True`); verifies backend fallback, streaming, timeout, crash, lazy load, unload, and `ResourceMetrics` contracts. **NOT real LLM inference.**
- **Model manifest & SHA-256 verification:** Implemented and tested (`P1-T17`–`P1-T21`). Zero weights committed.


## Phase 1 local inference research candidate — 2026-12-25

| ID | Candidate | Role | Version / artifact | Size observed | License | Status |
|---|---|---|---|---|---|---|
| MODEL-CAND-006 | Qwen3-0.6B via ggml-org GGUF conversion | Small offline text-generation PoC only | Exact immutable revision/file SHA not pinned; GGUF card identifies Qwen/Qwen3-0.6B as source | Q4_0: 429 MB; Q8_0: 805 MB (model-card listing; not device RAM usage) | Apache-2.0 shown on the GGUF card; re-check exact artifact/notice chain at pin time | CANDIDATE_ONLY; NOT APPROVED / NOT DOWNLOADED / NOT INSTALLED; physical RAM and quality testing pending |

This entry is a research candidate, not a selection or authorization to download/install. Do not treat Q4_K_M from unrelated conversion repos as the exact ggml-org artifact; this card lists Q4_0 and Q8_0. Installed/verified LLM count remains **0**.


Runtime research addendum (2026-12-25): RUNTIME-CAND-002 now has an isolated build-only source pin at llama.cpp commit 4d2408eae12dd2c937c6ee5d3325f2fcbcd9b009 (b13709 pre-release). The pin is not a production selection or installed runtime. Model inventory remains zero approved/installed; no model weights were fetched by the PoC.


Runtime research addendum (2026-12-25): RUNTIME-CAND-002 now has an isolated build-only source pin at llama.cpp commit 4d2408eae12dd2c937c6ee5d3325f2fcbcd9b009 (b13709 pre-release). The pin is not a production selection or installed runtime. Model inventory remains zero approved/installed; no model weights were fetched by the PoC.


## MODEL-CAND-007 — JARVIS ASSET-007 compact scratch TTS student — 2026-12-26

| ID | Candidate | Role | Version | Size | License | Status |
|---|---|---|---|---|---|---|
| MODEL-CAND-007 | JARVIS ASSET-007 100-mel / noise-conditioned ConvNeXt-iSTFT student | Hindi-first TTS; own single-speaker student | `JARVIS-ASSET007-SANO-STYLE-100MEL-ISTFT-v0.1` | 288,298 parameters in source architecture; 0 trained weights | JARVIS-authored starter source; each future dependency/data/teacher/checkpoint needs separate review | SOURCE_IMPLEMENTED / UNTRAINED / NOT READY |

The model is randomly initialized and the private manifest accepts ASSET-007 only. No pretrained speaker weights, generic Piper decoder or hosted inference are used. The local smoke checkpoint was trained only on synthetic test-tone fixtures and is not an ASSET-007 model. Hindi G2P, private corpus, real training, voice identity, export and device checks remain blocked. This candidate does not change the installed/verified production model count.
