# Asset and License Register
Status: owner-selected encrypted ASSET-007 reference supplied separately; local IndicF5 backend/demo source exists on a review branch; model weights and first synthesis are not yet installed/verified.

| Asset ID | Asset | Origin | License/provenance | Current state |
|---|---|---|---|---|
| ASSET-001 | Owner-provided JARVIS master blueprint and planning instructions | Project owner | Owner-provided planning material; retain internal project attribution | INDEXED AS REQUIREMENTS SOURCE |
| ASSET-002 | Original JARVIS application source | To be authored | New project-owned work; not yet created | NOT STARTED |
| ASSET-003 | Third-party model weights/tokenizers/voices | Not selected | Separate per-artifact license and checksum required | NONE APPROVED |
| ASSET-004 | Icons/fonts/sounds/images | Not selected | Exact creator, license, attribution and redistribution rights required | NONE APPROVED |
| ASSET-005 | Generated test assets | Not created | Record prompt/tool/rights and ensure no private data | NOT STARTED |
| ASSET-006 | Datasets/training corpora | Not selected | Provenance, license, consent and permitted use required | NONE APPROVED |

Code license, model-weight license, tokenizer/vocabulary license, dataset license, font/icon/media license and voice license must not be assumed identical. Maintain notices, source URL, version, checksum, modifications, restrictions, attribution and approval for every artifact.


## Voice, model and portable package intake — JREQ-071 / JREQ-072 / JREQ-075

| Asset ID | Asset | Origin | Required evidence | Current state |
|---|---|---|---|---|
| ASSET-007 | Owner-selected Main Assistant voice reference (36.62-second Ogg/Opus, mono, 48 kHz) | Project owner upload in this conversation | Original SHA-256 `202d938029197b1f43597c63c20dd8c0d0def9a63a27dff3ff3adfe81b15df50`; AES-256-GCM encrypted reference supplied separately; private unlock key; speaker permission for cloning must be confirmed | ENCRYPTED_REFERENCE_SUPPLIED; BACKEND_AND_DEVICE_VERIFICATION_PENDING |
| ASSET-008 | Hugging Face assistant TTS voice A | To be identified by exact owner reference | Exact repository/model ID, revision, creator, model card, license/redistribution rights, checksum, size, language and Android fit | PENDING_SOURCE_ID |
| ASSET-009 | Hugging Face assistant TTS voice B | To be identified by exact owner reference | Exact repository/model ID, revision, creator, model card, license/redistribution rights, checksum, size, language and Android fit | PENDING_SOURCE_ID |
| ASSET-010 | Local speaker-identification model/template format | sherpa-onnx or other reviewed candidate | Runtime + model license, false accept/reject results, encryption, device restore and privacy review | CANDIDATE_ONLY |
| ASSET-011 | Portable SD-card APK copy | JARVIS release pipeline | Exact signed APK hash, signature fingerprint, version metadata and card-copy integrity match | NOT_CREATED |
| ASSET-012 | Portable AI model bundle | Approved model source only | Weights/tokenizer/config provenance, license, checksum, size, quantization, runtime, target-device resource report | NONE_APPROVED |

Do not use any placeholder row as permission to select a substitute asset. Preserve the owner voice and two requested TTS voice slots until exact identities are confirmed through authoritative source data.


ASSET-007 implementation note (2026-12-25): the raw file and unlock key are excluded from Git. An encrypted copy and separate private key are delivered to the owner. The Android vault source and manifest define the expected app asset path, SHA-256 check and Keystore storage. This is a reference asset, not a TTS model. No voice cloning has been performed.

## First local ASSET-007 TTS prototype — 2026-12-25

| Item | Source / revision | License / rights | Current state |
|---|---|---|---|
| IndicF5 pretrained TTS model | ai4bharat/IndicF5, revision fb652a96e508091045890dae5bb99fe511facbcf; official model card: https://huggingface.co/ai4bharat/IndicF5 | Model card identifies MIT; review model access conditions and current code/dependency notices before use or redistribution | PROTOTYPE_CANDIDATE; weights not downloaded to owner laptop; no inference result |
| ASSET-007 private reference | Owner-supplied encrypted audio, separate from Git | Speaker permission attested by the owner on 2026-12-25; retain source, unlock material, exact transcript and generated audio privately | PRIVATE_REFERENCE_SUPPLIED; prepared local WAV/transcript still required for demo |

The official model repository metadata inspected 2026-12-25 reported 1,405,840,389 bytes total storage; model.safetensors was 1,402,789,408 bytes. The model artifact and private voice files are excluded from Git. This is a reference-conditioned inference prototype, not a newly trained JARVIS checkpoint.


## ASSET-013 — Private ASSET-007 TTS training corpus — 2026-12-26

| Asset ID | Asset | Origin | Required evidence | Current state |
|---|---|---|---|---|
| ASSET-013 | Private ASSET-007-only aligned speech corpus (audio, exact text, phoneme IDs, frame durations, source manifest and held-out splits) | Owner recordings and/or separately approved ASSET-007-conditioned local teacher output | Explicit speaker permission for intended use; source provenance; ASSET-007 speaker check; audio/transcript/phone/alignment hashes; train/validation/test separation; retention/deletion controls | NOT CREATED; PRIVATE DATA REQUIRED |

Do not commit the corpus, private recordings, sensitive transcripts, speaker embeddings or model checkpoints. The currently available 36.6-second voice reference is not this corpus and is not by itself sufficient for general TTS training.

## Temporary Testing Voice & Packaged Debug APK — 2026-12-26

| Asset ID | Asset | Origin / Immutable Pin | License / Integrity | Current state |
|---|---|---|---|---|
| ASSET-TEMP-MITHI-SATVIK | `Oomni/mithi-tiny` (`satvik`, `MITHI-TINY-SATVIK`) ONNX weights, `depth.bin`, `voices.json`, `config.json`, `chars.json`, `mithi.json`, `depth.json` | HuggingFace `Oomni/mithi-tiny` @ `b56ed156bbcbd059bc70985542c01c16ed1d06ef` | `Apache-2.0` (`LICENSE` + `NOTICE.txt` bundled in APK); all upstream & unpacked SHA-256 digests verified by `prepareMithiTinyAssets` and `MithiAssetVerifier` | `ACTIVE_TEMPORARY_TESTING_VOICE` inside debug APK; does not overwrite `ASSET-007` (`ASSET-008`/`ASSET-009` remain `PENDING_SOURCE_ID`) |
| ASSET-TEMP-MITHI-FRONTEND | `us_gold.json`, `us_silver.json`, `vocab.json`, `en_tok.json`, `en_tags.json` | HuggingFace Space `Oomni/mithi-tiny-demo` @ `3638bcfb4a32ba0c0953e0fae7bfbfcb48b8c587` (`mithi_en.zip` SHA-256 `a3d205b8...`, `mithi_py.zip` SHA-256 `31372ac7...`) | `Apache-2.0` (Misaki EN dicts & tokenizer rules); paired with native Kotlin `MithiHindiG2p.kt` (zero GPL `espeak-ng`) | `BUNDLED_IN_DEBUG_APK` |
| ASSET-011-DEBUG-MITHI | `releases/android/JARVIS-MITHI-TINY-SATVIK-DEBUG.apk` | JARVIS Gradle `:app:assembleDebug` (`applicationId = com.aistudio.jarvis.m37kvr`, `debugConfig` signing) | `183,246,579` bytes; SHA-256 `a1953733ecf3e3f8bc4194721db188666f5db8ff046d43016ad4650738e8cc53` (sidecar `.sha256` + `apk_metadata.json`); Play release key remains uncreated | `PACKAGED_DEBUG_APK_TESTED_JVM_35_OF_35`; hardware install/playback `NOT_RUN` |

