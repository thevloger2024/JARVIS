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


## Usage-based learning and SD-card durability — JREQ-071 / JREQ-076

- Durable owner-approved memory snapshots and the append-only change journal belong in the portable SD-card archive, subject to explicit folder selection and encryption review.
- An internal active working cache is permitted for transactions and model retrieval, but it must show UNSYNCED when the card is absent. It must not silently become a separate persistent memory source.
- Memory is not model training. Save approved preference/correction/task outcomes with source, timestamp, confidence, retention, sensitivity and deletion links. Retrieve relevant items in future contexts.
- The experience ledger accepts only reproducible, tested lessons. No automatic weight changes and no automatic training on private owner conversations, voice data or code.
- Model training/LoRA is a separate, optional, owner-approved offline evaluation; not required for normal JARVIS learning.
- Export, restore, inspect, edit and delete must include derived indexes and cached references. The card layout and interrupted-write behavior are specified in [the three-phase master plan](../PHASES/THREE_PHASE_MASTER_PLAN.md).
