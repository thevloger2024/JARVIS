# ASSET-007 Compact TTS — Training and Acceptance Plan

Status: FOUNDATION IMPLEMENTED; real training BLOCKED on the private aligned corpus and Hindi phoneme frontend. No ASSET-007 checkpoint, generated WAV or similarity result exists.

## Design choice

Use the small 100-band mel + noise-fed ConvNeXt/iSTFT family described for sanoTTS `heart` / `heart-nano`. The upstream project also documents a Piper-specific 192-dimensional latent recipe with a teacher-initialized decoder. JARVIS does not import that decoder or its Piper speaker. Every JARVIS student weight starts from random initialization.

## Training contract

- Single speaker: ASSET-007.
- First language: Hindi (hi-IN); English/Hinglish are later independent acceptance gates.
- 24 kHz mono waveform, 100-band mel representation, 120-sample frame hop.
- Inputs: versioned phoneme IDs and frame-aligned durations; target: ASSET-007 waveform.
- Duration loss: smooth-L1 over log(1 + duration).
- Audio loss: multi-resolution STFT convergence and log magnitude; later add prosody, phoneme-class and listening checks.

## Corpus gates

1. Recover the exact transcript spoken in the private 36.6-second ASSET-007 reference.
2. Implement a JARVIS-owned Hindi G2P/phone inventory and duration aligner. The current model accepts phone IDs; free-text G2P is not implemented.
3. Obtain varied ASSET-007 owner recordings and/or a separately approved local teacher conditioned exclusively on ASSET-007. Teacher renders are private training examples only, never shipped or called at inference.
4. Reserve unseen evaluation text; never train on it.
5. Provisional planning targets: 8,000 varied train rows, 512 decoder-focused rows, 256 held-out rows. Targets are not evidence or a quality guarantee.
6. Hash-check every waveform and verify speaker ID, sample rate, channel count, phoneme sequence, alignment and provenance.

## Training sequence

A. Duration warm-up on aligned frame counts.  
B. Acoustic + decoder training from random initialization.  
C. Joint duration/acoustic/decoder refinement.  
D. Optional quantization-aware fine-tuning only after FP32 voice quality passes.  
E. Export, checksum, network-disabled CPU test and resource report.

The first trainer is a runnable foundation and has only passed a one-step synthetic-fixture smoke test. It is not the actual voice training recipe and does not create an ASSET-007 voice without the private corpus.

## Release gates

No model is READY until unseen-text intelligibility, prosody, audio quality, phoneme-class fidelity and private A/B speaker similarity pass. A voice-identity failure blocks release. No system/Piper/cloud/alternate-voice fallback is permitted. Record corpus hashes, frontend revision, seed/steps/config, checkpoint hash, WER/CER, listening approval, offline behavior and CPU/RAM/latency/thermal results. Keep recordings, manifests containing private content, embeddings, checkpoints and generated audio outside Git.
