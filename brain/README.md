# JARVIS Brain (Phase 1)

Status: IMPLEMENTED with contract tests; **Phase 1 acceptance BLOCKED**.

    cd brain && python -m tests.run_report     # Python >= 3.11, no runtime dependencies
    pip install ./brain                        # build needs setuptools>=68 (MIT)

## Known limitations
- No model, weights or real inference engine. LiteRT-LM and llama.cpp remain candidates. Hosts inject an `Engine`.
- Model/backend/thermal tests use `tests/fixtures/fakes.py`; they prove contracts, not device behaviour.
- Timeouts stop waiting but cannot kill a Python thread. This is not a sandbox.
- `ModelManager` is not thread-safe. Context budget counts UTF-8 bytes, not tokens.
- Language detection and intent routing are small keyword heuristics, not understanding.
- Memory is unencrypted JSON and refuses SENSITIVE records. The learning ledger and tool audit are in-memory only.
- No separate task-history or verified-knowledge store yet.

## Requirement traceability
JREQ-level mapping is not done yet. Test IDs map to the master plan P1-T01–P1-T50.
