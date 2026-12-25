# Local Data / Model Tree
Status: PLANNED; schema, encryption implementation and model approvals are not complete.

~~~text
JARVIS LOCAL DATA BOUNDARIES
├── Owner preferences and theme/language settings
├── Conversation metadata and user-controlled history
├── Task queue, execution state and checkpoints
├── Agent definitions, permissions and task outcomes
├── Model manifests, checksums and local install metadata
├── User-approved memory and knowledge-source index
├── Notification rules and minimal delivery metadata
├── Permission/capability snapshots (no secrets)
├── Redacted diagnostics and metrics
├── Recovery snapshots/checkpoints
├── Append-only audit/change events
└── Private Vault (separate access and encryption boundary)

MODEL REGISTRY RECORD
├── Stable model ID, exact name, version, task and owner
├── Publisher, source URL, model card/paper and commit/tag
├── Weights, code, tokenizer, dataset and voice licenses separately
├── Artifact file, format, byte size and SHA-256
├── Parameters, quantization, context and supported languages
├── Runtime, Android API, ABI and accelerator requirements
├── Peak/steady RAM, storage, CPU/GPU/NPU, latency and battery
├── Network calls, telemetry, privacy and offline behavior
├── Added/updated/retired timestamp and approval
├── Test set, accuracy, failure cases and device evidence
└── Previous version, migration and rollback

DATA CLASSIFICATION
├── Public project metadata
├── Internal operational metadata
├── Private owner content (conversation, files, location)
├── Highly sensitive vault/credential references
└── Secret material (never stored in Git or ordinary logs)
~~~

Do not log OTPs, message bodies, audio, vault content or credentials. Provide owner controls to inspect, correct, export and delete user-controlled memory. Retention and backup defaults must be decided before storage implementation. No model is approved by this tree alone.


## Local engine and portable SD archive addition — PLANNED

- Brain source and code are separate from model weights and inference runtime.
- Model manifest contains model/tokenizer/template/runtime IDs, format, quantization, license, checksum, context and measured memory/latency/thermal profile.
- SD-card archive contains model packages, encrypted memory snapshots/journal, device registry, encrypted speaker profile, asset manifests, APK copy and checksum manifest.
- Internal model staging is temporary and hash-verified; the SD card remains the portable source of truth.
- App installation UUID is random and per-installation; registry contains no IMEI, serial, MAC or private Keystore keys.
- Voice enrollment template is encrypted; raw recording is not retained by default.
- Usage learning uses approved memory and verified lessons; model-weight changes are not automatic.
- Full layout, card failure states and restore contract are in [the three-phase master plan](../PHASES/THREE_PHASE_MASTER_PLAN.md).
