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
