# 04 — End-to-End Development Roadmap

## Phase 0 — Scope and permissions
**Deliverables:** requirements, voice permission/provenance record, model/dataset licence checklist, target-device specification.

Exit gate: permission to use the ASSET-007 voice for the intended synthesis, training and distribution scope is documented.

## Phase 1 — Asset verification
**Tasks:**
- Locate the authorized original reference.
- Verify decrypt/import process through the owner-controlled workflow if encrypted.
- Hash the original; never overwrite it.
- Inspect duration, sample rate, channels, clipping, noise and silence.
- Prepare working copies at the model's required format.
- Create and verify the exact transcript, including punctuation and language switches.

Exit gate: file, transcript, provenance and permission are verified. If not, stop; do not guess or use another voice.

## Phase 2 — Offline baseline
**Tasks:**
- Pin candidate model revision and dependencies.
- Download model weights once to local storage.
- Run inference with networking disabled.
- Use a fixed Hindi test suite.
- Save output privately and record configuration, latency and errors.

Exit gate: repeatable local synthesis with intelligible Hindi. Voice similarity is assessed separately.

## Phase 3 — ASSET-007 reference-conditioning evaluation
**Tasks:**
- Supply the reference audio and exact reference transcript in the format required by the chosen model.
- Generate fixed short, medium and long test utterances.
- Blind-listen and score identity, naturalness, pronunciation and stability.
- Compare across multiple utterances, not a single showcase sample.

Exit gate: project-defined speaker-similarity and quality thresholds pass. If not, investigate reference quality/configuration or compare another candidate.

## Phase 4 — Hindi frontend
**Tasks:** normalization, G2P/pronunciation rules, lexicon, code-switch handling, sentence splitting and regression corpus.

Exit gate: the frozen Hindi pronunciation suite passes.

## Phase 5 — Speaker adaptation (only if justified)
**Tasks:**
- Collect additional authorized ASSET-007 recordings across phonetic coverage and speaking styles.
- Transcribe and align audio.
- Split by utterance/session into train/validation/test to prevent leakage.
- Fine-tune/adapt the candidate with conservative checkpoints.
- Track speaker similarity and intelligibility to avoid overfitting.

A 30–60 minute recording set may be a starting experiment, not a guaranteed sufficient dataset. Data needs depend on model, speaker variation, recording quality and target quality.

Exit gate: held-out speaker and speech tests improve without damaging Hindi intelligibility.

## Phase 6 — Prosody and expressive controls
**Tasks:** identify controls actually exposed by model; add rate/pause/emphasis controls; add emotion/style only if supported and backed by data. Test breaths and hesitation separately.

Exit gate: controls produce repeatable, audible changes without voice drift or intelligibility loss.

## Phase 7 — Robustness and quality
**Tasks:** long-form, chunk boundaries, silence, repetition, omission, clipping, malformed audio, cancellation, concurrency, low-memory and thermal tests.

Exit gate: agreed error budget and quality gates pass.

## Phase 8 — Android offline feasibility
**Tasks:**
- Profile target device CPU, RAM, storage, accelerator and Android version.
- Check export/runtime compatibility before choosing ONNX or another runtime.
- Quantize only after measuring quality impact.
- Implement streaming audio, buffer management, cancellation and lifecycle.
- Verify first-audio latency, real-time factor, memory and thermals.
- Repeat with airplane mode and network blocked.

Exit gate: stable synthesis on the actual target phone for the agreed test duration.

## Phase 9 — MARK 37 integration
**Tasks:** integrate behind existing voice interface; preserve app navigation and conversation flow; require ASSET-007 backend; fail visibly if unavailable; no automatic voice substitution.

Exit gate: regression tests and device acceptance pass.

## Phase 10 — Release
**Deliverables:** model provenance/licence manifest, asset handling policy, offline verification report, benchmark report, known limitations, rollback plan and versioned model package.

No APK or production-ready claim until build, installation and device playback are actually verified.
