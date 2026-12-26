# 06 — Test and Acceptance Plan

## Test corpus

Create a versioned, permission-cleared Hindi corpus covering:
- greetings and short commands;
- questions and exclamations;
- long sentences and paragraphs;
- numbers, dates, times, currency and units;
- names and uncommon words;
- conjuncts, nasalization and schwa-sensitive words;
- Hindi-English mixed phrases;
- punctuation, quoted text and abbreviations.

Keep the reference text fixed across candidate comparisons. Separate development and held-out test sets.

## Quality dimensions

| Dimension | Method | Acceptance rule |
|---|---|---|
| Intelligibility | Native Hindi listener + ASR as secondary check | No critical meaning-changing errors |
| Pronunciation | Word-level checklist | All critical test words correct; remaining errors logged |
| Speaker identity | Blind pairwise listening; embedding metric as support | Threshold agreed before test; no identity drift |
| Naturalness | Blind listener ratings | Pre-agreed minimum average and no severe outliers |
| Prosody | Listening + pitch/duration/energy inspection | Pause, emphasis and rate controls behave consistently |
| Long-form stability | Long utterance / multi-chunk test | No missing, duplicated or cut-off phrases |
| Offline | Airplane mode + blocked network + cold start | Synthesis succeeds without network |
| Performance | First-audio latency, real-time factor, peak RAM | Meets target-device budget set before release |
| Reliability | Repeated generation and long soak | No crash, deadlock or silent fallback |
| Privacy | APK/repo scan | No private voice asset, key or credential leakage |

Do not invent numeric thresholds after seeing results. Define them before the formal acceptance run.

## Required test cases

1. Model loads after a clean install with network disabled.
2. Model loads after process restart with network disabled.
3. Short Hindi phrase generates non-empty audio.
4. Long Hindi passage completes without truncation.
5. Repeated identical request is stable within expected stochastic variation.
6. Reference transcript mismatch is detected or clearly documented.
7. Missing/corrupt reference fails with an actionable error.
8. Unsupported text is handled safely.
9. Cancellation stops generation and playback.
10. App background/foreground transitions do not leak audio resources.
11. Low-memory and thermal stress do not cause voice substitution.
12. Missing model weights produce a visible error, not system TTS fallback.
13. Audio metadata matches the player contract.
14. A multi-chunk sentence sounds continuous at chunk boundaries.
15. No runtime HTTP/DNS request is made by the synthesis path.

## Benchmark report template

Record:
- device model / Android version;
- model revision and weight hash;
- runtime and quantization;
- reference asset hash (never the private audio itself);
- test corpus version;
- first-audio latency;
- total synthesis time and real-time factor;
- peak memory and thermal behavior;
- audio sample rate / channels / encoding;
- human intelligibility, naturalness and speaker-similarity results;
- failures and reproduction steps.

## Release gates

- **G0 — Rights and assets:** permission, provenance, file and transcript verified.
- **G1 — Local baseline:** repeatable offline inference on development host.
- **G2 — Voice identity:** ASSET-007 similarity meets predeclared bar.
- **G3 — Hindi quality:** pronunciation and intelligibility suite passes.
- **G4 — Mobile:** target Android device passes offline/performance/reliability tests.
- **G5 — Integration:** app regression tests pass; no fallback voice.
- **G6 — Release:** licence, security, packaging and rollback review complete.

A gate remains BLOCKED until evidence is attached.
