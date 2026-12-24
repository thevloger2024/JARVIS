# Database / Storage / Backup / Data-Lifecycle Tree
Status: PLANNED — logical schema only; database engine, encryption design and migrations are not selected.

```text
LOCAL DATA LAYER
├── Structured operational store
│   ├── Owner preferences and language/theme/power settings
│   ├── Conversation metadata and user-controlled message references
│   ├── Task, task-step, approval and checkpoint records
│   ├── Agent definitions, policies and run metadata
│   ├── Model manifests, versions, hashes and approvals
│   ├── Permission/capability snapshots
│   ├── Notification rules and minimal delivery metadata
│   ├── Memory metadata and source lineage
│   ├── Audit, error and recovery events
│   └── Vault metadata only; encrypted payload has separate boundary
├── File / artifact store
│   ├── Owner-selected files and generated results
│   ├── Model artifacts outside ordinary Git unless approved
│   ├── Checkpoints and recovery snapshots
│   ├── Export packages and checksums
│   └── Temporary buffers with automatic cleanup
├── Integrity and protection
│   ├── Data classification and per-table access policy
│   ├── Encryption/key-management design review
│   ├── Transaction and crash consistency
│   ├── Schema version and migration history
│   ├── Integrity hashes and corruption detection
│   └── Redacted logs; no secrets or private bodies in generic events
├── Lifecycle
│   ├── Create/read/update with purpose and access check
│   ├── Retention / expiration / archive
│   ├── User inspect / correct / export
│   ├── Delete source plus derived indexes/cache
│   ├── Backup and restore with integrity verification
│   └── Recovery checkpoint and rollback
└── Backup policy
    ├── Default local-only until a separate target is approved
    ├── Never silently upload private data
    ├── Exclude secrets, ephemeral audio and prohibited biometric material
    ├── Encrypt exports/backups and document key recovery
    └── Test restore, partial failure and duplicate prevention
```

## Constraints
The canonical logical entity list is [DATABASE_SCHEMA.md](../DATA/DATABASE_SCHEMA.md). No SQL schema, database library or sync provider is selected. A backup is not verified until restore is tested. Deletion must include caches, derived indexes, thumbnails and exported copies under JARVIS control, with truthful limits for copies outside the app. Related: [Model/data tree](MODEL_DATA_TREE.md), [Security tree](SECURITY_PRIVACY_TREE.md), [Recovery tree](RECOVERY_TREE.md).
