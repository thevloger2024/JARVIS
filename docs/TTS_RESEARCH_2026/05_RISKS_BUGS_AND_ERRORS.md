# 05 — Risks, Bugs and Error Catalogue

## Status convention

This document distinguishes:
- **Known design risks:** plausible failure modes that must be tested.
- **Observed bugs:** reproducible defects actually seen in implementation.
- **Open verification items:** things not yet tested.

This research pack does not claim that the listed risks have already occurred in the app.

## Risk register

| ID | Category | Failure mode | Impact | Detection | Mitigation |
|---|---|---|---|---|---|
| R-01 | Voice identity | Output sounds unlike ASSET-007 | Critical | Blind speaker-similarity listening + supporting embedding metric | Test reference conditioning; adapt or reject candidate |
| R-02 | Data | Incorrect/missing reference transcript | High | Human transcript review | Verify transcript before inference |
| R-03 | Rights | No documented permission/provenance | Critical | Asset/legal checklist | Block cloning/training/distribution until cleared |
| R-04 | Privacy | Private audio/key committed to Git/APK | Critical | Secret and artifact scan | Keep private assets outside repository |
| R-05 | Hindi | Schwa, conjunct or code-switch mispronunciation | High | Frozen pronunciation suite | G2P, lexicon and regression tests |
| R-06 | Prosody | Flat, unnatural or erratic intonation | Medium/High | Human listening + F0/duration review | Model-supported prosody controls/adaptation |
| R-07 | Long text | Repetition, omission or early stop | High | ASR round-trip + human review | Sentence segmentation, context strategy, model evaluation |
| R-08 | Chunking | Audible seam or speaker drift | High | Concatenated long-form listening | Overlap/context and chunk-boundary tuning |
| R-09 | Runtime | Model fails to load offline | Critical | Airplane-mode cold-start test | Bundle/cache all dependencies and weights |
| R-10 | Android | OOM, thermal throttling or slow inference | High | Device profiler / long soak test | Quantization, memory limits, workload profiling |
| R-11 | Audio | Wrong sample rate/channels/PCM format | High | Audio metadata and waveform validation | Explicit conversion and format contracts |
| R-12 | Playback | Buffer underrun, UI freeze or stuck queue | High | Stress and lifecycle tests | Background worker, bounded queue, audio callback discipline |
| R-13 | Failure handling | Silent fallback changes voice | Critical | Backend-selection tests | Fail closed; no system/alternate voice fallback |
| R-14 | Licensing | Model/dataset terms incompatible with release | Critical | Licence review | Pin versions and maintain provenance manifest |

## Bug / error taxonomy for implementation

- **Text errors:** normalization error, unsupported symbol, wrong number expansion, wrong language routing.
- **Pronunciation errors:** grapheme-to-phoneme mismatch, schwa deletion, dictionary conflict, code-switch error.
- **Conditioning errors:** missing reference, wrong transcript, incompatible sample rate, invalid speaker prompt.
- **Generation errors:** empty output, repeated/omitted words, early termination, hallucinated continuation, instability.
- **Audio errors:** clipping, NaN/Inf samples, silence, unexpected duration, sample-rate/channel mismatch.
- **Streaming errors:** chunk gap, overlap duplication, prosody reset, buffer underrun, late cancellation.
- **Mobile errors:** model load failure, OOM, ANR/UI blocking, thermal throttling, lifecycle leak, unsupported operator.
- **Privacy/security errors:** accidental network request, unpinned model download, key leakage, private asset packaged in APK.

## Open issues at time of writing

1. ASSET-007 plaintext reference availability and exact transcript are not verified in this work session.
2. Voice permission/provenance for the intended use must be recorded.
3. IndicF5 reference conditioning has not been run against ASSET-007 in this work session.
4. No speaker adaptation or model training has been performed.
5. No Android export/runtime compatibility test has been performed.
6. No target-device latency, memory, thermal or offline soak test has been performed.
7. No end-to-end app integration or APK build is included in this research commit.

## Severity policy

Critical issues block release. High issues block the affected milestone until mitigated or explicitly accepted. A test not run must be marked **NOT TESTED**, never “PASS”.
