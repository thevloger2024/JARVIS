# Asset and License Register
Status: planning baseline with owner-selected encrypted ASSET-007 reference supplied separately; no TTS synthesis model/backend installed.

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


## External voice-clone service record — JREQ-082

| Asset ID | Asset | Origin | Required evidence | Current state |
|---|---|---|---|---|
| ASSET-013 | JARVIS Original Female Voice — private HeyGen Instant Voice Clone derived from the owner-supplied voice recording | Owner-authorized clone in the connected HeyGen workspace; private provider voice ID is held outside this public repository | Owner permission was explicitly confirmed in the conversation; retain original ASSET-007 source privately; review current HeyGen plan/service terms, retention, permitted use, supported language engines and export/portability restrictions; never commit private clone ID, API key, raw recording or generated personal speech | ACTIVE in HeyGen workspace; external provider asset, not bundled in Git/Android; terms/retention review and JARVIS app integration pending |

ASSET-013 is an external service-side clone, not an offline model and not a substitute for the ASSET-007 local reference contract. No private audio or credential is committed.
