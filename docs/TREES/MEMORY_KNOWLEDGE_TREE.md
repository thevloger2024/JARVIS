# Memory / Knowledge / Context Tree
Status: PLANNED — no memory database, embedding model or retrieval implementation is approved.

```text
MEMORY & KNOWLEDGE SERVICE
├── Source admission
│   ├── Owner-entered preference or fact
│   ├── Conversation memory only under explicit product policy
│   ├── Owner-selected document / file / knowledge source
│   └── Research finding with exact source provenance
├── Ingestion and provenance
│   ├── Source ID, owner, timestamp and consent/purpose
│   ├── File type and parser safety checks
│   ├── Extracted text / metadata / page or section references
│   ├── Chunking and language/script preservation
│   ├── Duplicate detection and content integrity
│   └── Local index build with model/version record if used
├── Memory classes
│   ├── Preferences (editable)
│   ├── Episodic/task history (retention controlled)
│   ├── User-approved semantic facts
│   ├── Project/workspace knowledge
│   └── Temporary task context (expires)
├── Retrieval
│   ├── Query intent and language normalization
│   ├── Permission and data-class filter
│   ├── Local keyword / structured retrieval
│   ├── Optional local semantic retrieval (not approved yet)
│   ├── Ranking, freshness and provenance confidence
│   └── Return source references with answer context
├── Context assembly
│   ├── Current user request first
│   ├── Minimum relevant memory only
│   ├── Separate facts / inference / uncertainty
│   ├── Conflict and stale-data handling
│   └── Context-size and privacy budget
└── Owner controls
    ├── Inspect / search / edit / correct
    ├── Forget one item / clear selected category
    ├── Export and portable backup
    ├── Retention / expiry / pause memory
    ├── Delete source and derived indexes
    └── Audit without exposing private content
```

## Required record fields
Memory ID, type, content reference, source/provenance, created/updated/expiry time, consent/purpose, confidence, language, sensitivity, access policy, derived-index/model version, retention rule, export/delete state and audit reference.

No automatic training on owner data. A memory item is not a verified fact merely because a model generated it. Private content stays local by default; no hosted embedding or inference fallback. Related: [Model/data tree](MODEL_DATA_TREE.md), [Database schema](../DATA/DATABASE_SCHEMA.md), [Data lineage register](../REGISTRIES/DATA_LINEAGE_REGISTER.md).
