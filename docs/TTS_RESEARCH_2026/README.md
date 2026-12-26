# MARK 37 / JARVIS — Offline Hindi TTS Research Pack

**Research snapshot:** 2026-12-26  
**Scope:** Hindi-first, local/offline text-to-speech; ASSET-007 is the required target voice identity.  
**Status:** Research and proposed roadmap only. No trained model, generated ASSET-007 sample, Android runtime validation, or production integration is claimed by this pack.

## Contents

1. [Research summary](01_RESEARCH_SUMMARY.md)
2. [Model assessment](02_MODEL_ASSESSMENT.md)
3. [Proposed architecture](03_TARGET_ARCHITECTURE.md)
4. [Development roadmap](04_DEVELOPMENT_ROADMAP.md)
5. [Risks, bugs and error catalogue](05_RISKS_BUGS_AND_ERRORS.md)
6. [Validation and acceptance plan](06_TEST_AND_ACCEPTANCE_PLAN.md)
7. [References and evidence ledger](07_REFERENCES.md)

## Executive decision

Build a **local-first Hindi TTS product**, beginning with a controlled prototype using an existing pretrained model that supports reference-audio conditioning. IndicF5 is the first candidate to evaluate, not an approved final choice. Test it with the authorized ASSET-007 reference audio and its exact transcript. Only proceed to speaker adaptation or custom training if the prototype fails measurable voice-identity or speech-quality gates.

## Non-negotiable constraints

- Runtime inference must work without network access; no cloud TTS/API dependency.
- ASSET-007 remains the selected target voice. Do not silently substitute a system voice, Piper voice, or another speaker.
- Keep original voice asset immutable. Work only on verified copies.
- Do not commit private audio, decryption keys, credentials, or owner-only material to Git.
- Hindi is the initial language scope. Other languages require a separate evaluation and explicit scope decision.
- Preserve existing app navigation and conversation flow.
- A plan, adapter interface, or model card is not proof that the model has been trained, packaged, or run on Android.

## Current evidence status

| Item | Status |
|---|---|
| Candidate model identified | IndicF5 |
| Candidate supports reference audio + transcript | Documented by model card; must be tested locally |
| ASSET-007 usable plaintext audio available in this work session | Not verified |
| Exact ASSET-007 transcript | Not verified |
| ASSET-007 voice permission/provenance for cloning and distribution | Must be documented before use |
| Fine-tuned ASSET-007 model | Not built |
| Android offline inference | Not tested |
| APK / app integration | Not part of this research-only change |

## Important distinction

“Train from scratch”, “fine-tune/adapt a speaker”, and “condition inference with a reference clip” are different tasks. The first is much more expensive and is not the recommended first step. A short reference recording may be sufficient for a reference-conditioned experiment in a compatible model, but it is not a complete single-speaker training corpus.
