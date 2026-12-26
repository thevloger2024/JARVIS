# 01 — Research Summary

## 1. Goal

Create a natural-sounding Hindi TTS capability for MARK 37 / JARVIS that:

- synthesizes Hindi speech locally;
- preserves the ASSET-007 target voice identity as closely as technically achievable;
- handles Hindi text normalization and pronunciation;
- supports controllable pace, pauses, emphasis and expressive prosody where the selected model permits;
- can eventually run on the target Android device without a network connection.

“Natural” and “same voice” are measurable goals, not guarantees. They require listening tests and objective diagnostics.

## 2. TTS pipeline

A practical neural TTS system has these logical stages:

1. **Text normalization:** expand numbers, dates, times, abbreviations and punctuation.
2. **Language/pronunciation processing:** Hindi grapheme-to-phoneme rules, dictionary exceptions, schwa deletion and Hindi-English code-switch handling.
3. **Text representation / encoder:** convert normalized text or phonemes to model representations.
4. **Speaker conditioning:** supply the supported speaker embedding or reference audio/transcript format.
5. **Acoustic generation:** predict speech features or codec/audio representations.
6. **Vocoder / waveform decoder:** produce audio waveform where required by the architecture.
7. **Post-processing and validation:** trim only safe leading/trailing silence, detect clipping/silence, verify duration and audio format.
8. **Playback / streaming:** feed correctly formatted PCM to the Android audio output path.

The exact internal stages depend on the chosen model. Do not force a Mel-spectrogram/vocoder diagram onto architectures that generate audio tokens or waveform representations differently.

## 3. Natural speech controls

Potential controls include:

- speaking rate / duration;
- pitch contour;
- energy / loudness;
- pauses and phrase boundaries;
- emphasis;
- emotion or style;
- breath and hesitation events.

These are not automatically available just because a system has a “prosody controller” module. A controller can only manipulate parameters exposed or learned by the model. Reliable emotion, breathing and hesitation generally need suitable training examples, labels, model support, or carefully validated post-processing. Adding fillers such as “अच्छा” must be a text/dialogue decision, not arbitrary audio insertion.

## 4. Hindi-specific requirements

Hindi processing needs more than character splitting. The implementation should address:

- Unicode normalization and punctuation;
- numbers, currency, dates, times and units;
- schwa deletion and pronunciation exceptions;
- conjuncts, nukta forms and nasalization;
- borrowed English terms and Hindi-English mixed sentences;
- sentence segmentation without damaging meaning;
- pronunciation dictionary overrides and regression tests.

A grapheme-to-phoneme module should be treated as a tested component, not assumed complete from a generic tokenizer.

## 5. Voice identity

Voice identity conditioning and linguistic/prosodic competence are separate concerns. A reference clip can help a compatible model condition speaker identity, but it does not by itself teach all Hindi phonemes, speaking styles, emotions or long-form rhythm.

The currently discussed ASSET-007 reference is approximately 36.6 seconds according to prior project notes. Treat that duration as a project note, not a newly verified audio measurement in this commit. It is suitable only as a candidate reference for an initial experiment if the actual file, transcript, provenance and permission are verified. It is not evidence of a trained ASSET-007 TTS model.

## 6. Local/offline feasibility

Local inference is feasible in principle. It requires:

- model weights and all required runtime assets stored locally;
- no hidden network fetch during startup or synthesis;
- compatible inference runtime and operators;
- adequate RAM, storage, compute and thermal headroom;
- audio streaming/buffering and lifecycle handling;
- a test proving synthesis succeeds with networking disabled.

Training and inference are distinct. Fine-tuning may require a desktop GPU or rented compute during development; that does not prevent a packaged model from running offline later. If the project requires absolutely no cloud at any stage, training must also be performed on owned local hardware.

## 7. Evaluation

Use several independent measures:

- human listening for naturalness and speaker similarity;
- ASR round-trip comparison for intelligibility (ASR errors must not be treated as ground truth);
- pronunciation-specific Hindi test set;
- speaker-embedding similarity only as a supporting metric;
- pitch, duration, pause and energy diagnostics;
- real-time factor, first-audio latency, memory and thermal behavior;
- long-utterance and chunk-boundary continuity.

No single metric proves voice identity or naturalness. MOS-style ratings need a controlled protocol and enough listeners.
