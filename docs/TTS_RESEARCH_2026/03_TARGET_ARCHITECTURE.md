# 03 — Proposed Target Architecture

## High-level design

```text
MARK 37 response text
        |
        v
Hindi text normalizer
        |
        v
Hindi pronunciation / G2P + dictionary
        |
        v
TTS model adapter
        |                 ASSET-007 reference
        |                         |
        +-------------------------+
        |
        v
Local model inference
        |
        v
Audio validation / diagnostics
        |
        v
Streaming PCM playback
        |
        v
Android audio output
```

## Components

### 1. Text frontend
- Unicode normalization.
- Number/date/time expansion.
- Punctuation and sentence splitting.
- Hindi pronunciation rules and optional lexicon.
- Mixed Hindi-English handling with explicit tests.

### 2. Voice asset manager
- Stable identity key: `ASSET-007`.
- Original reference immutable and access-controlled.
- Processed working copies stored separately.
- Store hashes and processing metadata.
- Keep owner key and private reference out of source control and APK.
- Enforce explicit permission/provenance before cloning, training or distribution.

### 3. Model adapter
Define a provider-neutral internal interface, but do not assume every backend accepts the same speaker representation. Each adapter owns:
- model loading from local disk only;
- input format conversion;
- reference-audio and transcript conditioning where supported;
- synthesis parameters;
- cancellation and streaming behavior;
- structured errors and diagnostics.

The adapter must fail closed if the ASSET-007 backend is unavailable. No silent system-TTS or alternate-speaker fallback.

### 4. Prosody controls
Expose only capabilities supported by the selected model. Suggested normalized controls:
- rate;
- pause/segmentation;
- emphasis;
- style/emotion where model-supported.

Keep dialogue-level decisions (whether to say a filler) separate from acoustic controls. Do not synthesize arbitrary breaths by concatenating unrelated recordings.

### 5. Runtime and audio
- Load weights from app-private storage or a verified packaged asset.
- Disable network access for inference path.
- Validate sample rate, channel count, sample format and buffer size.
- Use background inference threads; never block UI thread.
- Support cancellation, queue ownership and lifecycle cleanup.
- Stream chunks with context/overlap strategy where supported; test seams for pitch/timbre discontinuities.
- Handle low-memory and thermal conditions gracefully without changing speaker identity.

### 6. Quality monitor
Return structured diagnostics, for example:
- model load failure;
- missing/corrupt weights;
- unsupported text or phoneme;
- invalid reference audio/transcript;
- empty output / near-silence;
- clipping / NaN / malformed PCM;
- unexpected sample rate;
- synthesis timeout;
- repeated/omitted words (detected with a separate ASR check);
- chunk discontinuity;
- memory or thermal pressure.

Diagnostics must not silently “repair” a failed generation by switching voice.

## Repository layout proposal

```text
voice-kit/
  python/
    jarvis_voice/
      text/
      adapters/
      prosody/
      diagnostics/
      runtime/
  android/
    src/main/java/.../voice/
      VoiceAssetManager.kt
      TtsModelAdapter.kt
      LocalTtsRuntime.kt
      AudioStreamPlayer.kt
      VoiceDiagnostics.kt
  models/
    README.md                 # instructions only; no private weights
  tests/
    text/
    pronunciation/
    voice_identity/
    audio_quality/
    offline_runtime/
docs/
  TTS_RESEARCH_2026/
```

This is a target layout, not a statement that every directory or class already exists.

## Security and privacy

- Never commit ASSET-007 plaintext/private reference, decryption key, access token or private transcript if it reveals protected content.
- Keep model downloads pinned to an explicit revision and verify hashes.
- Record licence and provenance for model, dataset and voice separately.
- Use offline tests and network-denial checks to prove no runtime API calls.
