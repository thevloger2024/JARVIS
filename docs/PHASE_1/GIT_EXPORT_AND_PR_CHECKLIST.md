# Phase 1 Git Export & Pull Request Checklist

**Repository:** `https://github.com/thevloger2024/JARVIS`  
**Owner:** `thevloger2024`  
**Target branch:** `main`  
**Requested work branch:** `feature/phase-1-python-jarvis-brain`  
**Workspace Git Status:** **BLOCKED** — No `.git` directory or GitHub credentials exist in this container (`git status` returns `fatal: not a git repository`). No local `.git` repository was fabricated.

## 1. Export & Branch Creation Steps (Run Locally on Authorized Machine)

```bash
git clone https://github.com/thevloger2024/JARVIS.git
cd JARVIS
git checkout main && git pull --ff-only origin main
git checkout -b feature/phase-1-python-jarvis-brain
# Copy exported brain/ and updated docs/ into this clean worktree.
# Do NOT overwrite app/ or toolchains/python/ unless intentionally reviewing the Turn 1 Android baseline separately.
git status
git diff --stat
```

## 2. Files Added / Modified in This Phase 1 Python Mind Pass

- **Added / Extended (`brain/`):**
  - `brain/jarvis_brain/__init__.py`
  - `brain/jarvis_brain/domain.py`
  - `brain/jarvis_brain/language/__init__.py`, `router.py`, **`entities.py`** (new)
  - `brain/jarvis_brain/context/__init__.py`, `builder.py`
  - `brain/jarvis_brain/policy/evaluator.py`
  - `brain/jarvis_brain/tools/broker.py`
  - `brain/jarvis_brain/memory/store.py`
  - `brain/jarvis_brain/learning/ledger.py`
  - `brain/jarvis_brain/diagnostics/service.py`
  - `brain/jarvis_brain/models/adapters.py`
  - `brain/tests/integration/test_extended_contracts_security.py` (new)
- **Phase 1 Documentation (`docs/PHASE_1/`):**
  - `docs/PHASE_1/REPOSITORY_READING_LEDGER.md` (126/126 `FULLY_READ`)
  - `docs/PHASE_1/PHASE_1_ARCHITECTURE_AND_AUDIT.md` (67/67 PASS evidence)
  - `docs/PHASE_1/GIT_EXPORT_AND_PR_CHECKLIST.md` (this file)
- **Synchronized Plans, Registries, Coverage & Logs:**
  - `README.md`, `docs/INDEX.md`, `docs/MASTER_PLAN.md`, `docs/PHASES/PHASE_1_IMPLEMENTATION_WORK_PACKAGE.md`, `docs/ARCHITECTURE.md`, `docs/REQUIREMENTS.md`, `docs/TREES/SYSTEM_COVERAGE_MATRIX.md`
  - `docs/REGISTRIES/FEATURE_REGISTRY.md`, `TOOL_REGISTRY.md`, `AI_MODEL_REGISTRY.md`, `DEPENDENCY_SBOM.md`
  - `docs/SECURITY/SECURITY_PLAN.md`, `docs/TESTING/TEST_STRATEGY.md`
  - `docs/LOGS/CHANGELOG.md`, `CHANGE_AUDIT.md`, `TESTING_HISTORY.md`, `SESSION_AND_WORK_LOG.md`, `GIT_SYNC_HISTORY.md`
- **Explicitly Untouched:** `app/**`, `toolchains/python/**`, Gradle scripts, `metadata.json`, `debug.keystore*`.

## 3. Pre-Push Verification Commands

```bash
python3 -m compileall -q brain/jarvis_brain brain/tests
python3 -m unittest discover -s brain/tests -v
PYTHONPATH=toolchains/python/src/main/python python3 -m unittest toolchains/python/tests/test_python_probe.py -v
```

Expected: `brain/tests` **67/67 OK**; `test_python_probe.py` **1/1 OK**.

## 4. Pull Request Template Draft (Matching `.github/PULL_REQUEST_TEMPLATE.md`)

- **Summary:** Extend Phase 1 pure Python 3.11 stdlib JARVIS Mind (`brain/jarvis_brain/`) with language number/date entities & context-aware routing, `PrivacyClass` filtering & `ContextStore` deletion/redaction, immutable `PolicyAuditRecord` & `ToolAuditRecord` ledgers, privilege-escalation denial, tool timeouts/cancellation/output schema validation, local SHA-256 memory JSON export/import + SQLite migration guard, full `LessonRecord` metadata + supersession, `ResourceMetrics`, and corrupt-model recovery reporting. Sync all registries, plans, reading ledger (`126/126 FULLY_READ`), and append-only logs.
- **Linked requirements:** `JREQ-001`, `JREQ-004`, `JREQ-005`, `JREQ-013`–`JREQ-018`, `JREQ-021`, `JREQ-026`, `JREQ-027`, `JREQ-029`, `JREQ-038`, `JREQ-045`, `JREQ-049`, `JREQ-050`, `JREQ-068`–`JREQ-070`, `JREQ-076`, `JREQ-077`.
- **Tests run:** `python3 -m compileall -q brain/jarvis_brain brain/tests && python3 -m unittest discover -s brain/tests -q` → `Ran 67 tests in 0.369s — OK`. A-07 probe fixture: `1/1 OK`.
- **Not run / blocked:** Real local LLM weights & LiteRT-LM/llama.cpp integration (`BLOCKED`), POCO M6 5G / 4 GB MediaTek hardware benchmarks (`NOT RUN`), real Android Keystore encryption (`Phase 2`), GitHub CI workflows (`NOT CONFIGURED`).
- **Security / privacy impact:** Zero new dependencies (`dependencies = []`), zero network/cloud fallback, zero secrets, AST forbidden-import scan PASS.
- **Rollback:** Revert branch/PR merge commit or remove `brain/` and `docs/PHASE_1/`; existing `app/` and `toolchains/python/` are untouched.
- **Owner approval required:** Yes, before merging into `main`. Phase 1 exit gate remains **INCOMPLETE** (do not start Phase 2).
