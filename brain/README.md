# JARVIS Brain (Phase 1)

Status: IMPLEMENTED with contract tests; **Phase 1 acceptance BLOCKED**.

    cd brain && python -m tests.run_report     # Python >= 3.11, no runtime dependencies
    pip install ./brain                        # build needs setuptools>=68 (MIT)

## Known limitations
- No model, weights or real inference engine. LiteRT-LM and llama.cpp remain candidates. Hosts inject an `Engine`.
- Model/backend/thermal tests use `tests/fixtures/fakes.py`; they prove contracts, not device behaviour.
- `run_bounded` uses a daemon worker and stops waiting on timeout/cancellation; Python still cannot forcibly terminate non-cooperative work. This is not a sandbox.
- `ModelManager` serializes load/unload state transitions and verifies the manifest SHA-256 before loading. Context budget counts UTF-8 bytes, not tokens.
- Language detection and intent routing are small keyword heuristics, not understanding.
- Memory is versioned JSON, not encrypted storage; it refuses SENSITIVE records, prunes expired records, migrates the legacy v0 list format and preserves corrupt files for diagnosis. Tool outcome audit and learning ledger are in-memory only.
- Tool handler crashes are converted to typed errors and redacted in-memory audit records. Duplicate tool IDs are rejected.\n- The test report aggregates duplicate P1 IDs using the worst outcome so a later PASS cannot hide a failure.\n- No separate task-history or verified-knowledge store yet.

## Requirement traceability
JREQ-level mapping is not done yet. Test IDs map to the master plan P1-T01–P1-T50.
