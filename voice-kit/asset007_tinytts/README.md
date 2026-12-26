# JARVIS ASSET-007 Compact TTS — scratch implementation

**Model ID:** `JARVIS-ASSET007-SANO-STYLE-100MEL-ISTFT-v0.1`  
**Speaker lock:** `ASSET-007` only  
**State:** clean-room source architecture implemented; 6 unit tests pass; one synthetic-data CPU training smoke passes. No trained ASSET-007 weights or generated JARVIS voice sample exists.

This implementation follows the published 100-band mel + noise-fed ConvNeXt/iSTFT topology described for `heart` / `heart-nano` in [Ampixa/sanoTTS](https://github.com/Ampixa/sanoTTS). It does not copy upstream source, weights, voice assets, datasets, or runtime. It does not use the separate Piper-specific 192-dim latent/teacher-decoder recipe.

## Architecture

Hindi text → future JARVIS-owned G2P → phone IDs → randomly initialized phone encoder → duration predictor → length regulator → acoustic predictor (100-band mel + log-F0/voicing/noise) → noise-conditioned ConvNeXt decoder → magnitude/phase → differentiable iSTFT → 24 kHz mono audio.

Every JARVIS student component starts from random initialization. No pre-trained speaker weights are imported. The training manifest accepts only `speaker_id=ASSET-007`. An approved ASSET-007-conditioned teacher may later create private training examples only; it is not part of inference or the shipped model.

## Training-data gate

The 36.6-second ASSET-007 reference is a voice reference, not a TTS corpus. Real training requires many distinct utterances, exact transcripts, a versioned Hindi phoneme inventory, phone-level durations, checksummed 24 kHz mono PCM16 audio, and a held-out unseen-text set. Current provisional targets: 8,000 train rows, 512 decoder-focused rows, and 256 held-out rows. These are planning estimates, not available data or a quality guarantee.

The manifest loader rejects path traversal, hash mismatch, other speaker IDs, unsupported source kinds, incorrect audio format, and duration/audio misalignment. All audio, manifests containing private text, checkpoints and generated outputs remain outside Git.

## Development gates

1. Foundation: topology, manifest checks, multi-resolution STFT loss, training CLI and CPU tests.
2. Hindi G2P: JARVIS-owned phone inventory and frontend; GPL G2P source is not copied.
3. Private corpus: recover exact reference transcript; create ASSET-007-only examples; align and split train/validation/test.
4. Scratch training: duration, acoustic and decoder students; staged then joint refinement.
5. Quality gate: unseen-text WER/CER, phoneme-class diagnostics, signal metrics, and private listening/A-B identity review.
6. Compression/runtime: quantization, portable CPU runtime and Android integration only after quality and provenance gates pass.

## Local validation

```bash
python -m pip install -e ".[test]"
pytest
```

Validation and training entry points are declared in `pyproject.toml`. A training smoke requires at least 32 aligned ASSET-007 rows; this threshold is not sufficient for a release-quality model.

## Current evidence

- Unit tests: 6/6 PASS on Python 3.13.5, PyTorch 2.10.0+cpu, NumPy 2.3.5, pytest 9.0.2.
- One-step training smoke: PASS only on synthetic test-tone fixtures; this did not use ASSET-007 audio and is not ASSET-007 training evidence.
- Parameter count of the default untrained student: 288,298.
- Hindi G2P, real ASSET-007 corpus, exact alignment, real training, generated voice sample, similarity review, multilingual output and Android playback: NOT IMPLEMENTED / NOT RUN.
- No model downloads, cloud calls or fallback voices.

The upstream sanoTTS recipe contains a different Piper-latent route whose decoder is teacher-initialized. JARVIS does not transplant a Piper decoder or another speaker's weights. The choice of the 100-mel/noise-fed decoder family is an explicit adaptation for a new single-speaker student, and scratch initialization makes the training task harder.

## License boundary

This is a clean-room implementation from published architecture descriptions. No upstream code, training scripts, G2P, checkpoints, voices or corpora are imported. Exact licenses/SBOM for every future dependency, frontend, dataset, teacher and exported artifact must be reviewed before use or redistribution.
