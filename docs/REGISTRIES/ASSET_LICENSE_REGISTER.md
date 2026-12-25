# Asset and License Register
Status: PLANNED; no third-party runtime assets or model artifacts installed.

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
| ASSET-007 | Owner-provided voice asset (identity/file not located in current tracked JARVIS tree) | Project owner | Exact file, purpose, consent, checksum, size, format and retention choice; raw voice never committed to Git | PENDING_OWNER_ASSET_IDENTIFICATION |
| ASSET-008 | Hugging Face assistant TTS voice A | To be identified by exact owner reference | Exact repository/model ID, revision, creator, model card, license/redistribution rights, checksum, size, language and Android fit | PENDING_SOURCE_ID |
| ASSET-009 | Hugging Face assistant TTS voice B | To be identified by exact owner reference | Exact repository/model ID, revision, creator, model card, license/redistribution rights, checksum, size, language and Android fit | PENDING_SOURCE_ID |
| ASSET-010 | Local speaker-identification model/template format | sherpa-onnx or other reviewed candidate | Runtime + model license, false accept/reject results, encryption, device restore and privacy review | CANDIDATE_ONLY |
| ASSET-011 | Portable SD-card APK copy | JARVIS release pipeline | Exact signed APK hash, signature fingerprint, version metadata and card-copy integrity match | NOT_CREATED |
| ASSET-012 | Portable AI model bundle | Approved model source only | Weights/tokenizer/config provenance, license, checksum, size, quantization, runtime, target-device resource report | NONE_APPROVED |

Do not use any placeholder row as permission to select a substitute asset. Preserve the owner voice and two requested TTS voice slots until exact identities are confirmed through authoritative source data.
