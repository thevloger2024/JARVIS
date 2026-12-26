# Voice / Language / Audio Pipeline Tree
Status: PARTIAL — JREQ-079 ASSET-007 encrypted reference ciphertext, Android identity/import/playback contracts and Hindi-only local IndicF5 desktop prototype source exist in `main`. IndicF5 weights, first real inference, verified Android TTS synthesis, ASR, VAD and wake-word remain uninstalled or unverified.

```text
VOICE SESSION CONTROLLER
├── Session entry
│   ├── Push-to-talk baseline
│   ├── Explicit microphone permission and session indicator
│   ├── Audio focus / route / device selection
│   └── Stop, cancel and privacy clear
├── Input processing
│   ├── Audio capture and bounded buffer
│   ├── Voice activity detection (VAD)
│   ├── Optional low-power wake-word adapter (hardware study first)
│   ├── Local ASR adapter
│   └── Confidence, partial/final transcript and error state
├── Multilingual understanding
│   ├── Auto / Hindi / English / Hinglish mode
│   ├── Devanagari, Roman Hindi and mixed-script detection
│   ├── Sentence-level code-switch detection
│   ├── Transliteration / normalization without losing original text
│   ├── Names, numbers, dates, times and technical terms
│   ├── Context-aware correction and user transcript editing
│   └── Language confidence and explicit clarification path
├── Assistant response
│   ├── Response language selection / code-switch policy
│   ├── Text response as the canonical result
│   ├── Reusable Voice Kit (Python/Kotlin SDK + language-neutral provider contract)
│   ├── Local TTS adapter and voice registry
│   ├── Speech chunking, pronunciation dictionary and prosody
│   ├── Playback focus, pause, stop and barge-in interruption
│   └── Text fallback when speech is unavailable
└── Audio governance
    ├── Local-only inference; no hosted AI/ASR/TTS fallback
    ├── No raw audio in generic logs or public Git
    ├── Explicit retention/delete policy for recordings/transcripts
    ├── Model license, size, checksum and provenance
    ├── CPU/RAM/latency/thermal/battery telemetry
    └── Hindi / English / Roman + Devanagari Hinglish test corpus
```

## Acceptance dimensions
Recognition accuracy by language/script; code-switch accuracy; proper names/numbers/dates; noise/accent robustness; first-token and end-to-end latency; TTS intelligibility; interruption latency; audio focus correctness; RAM/storage/thermal/battery impact; offline/network-blocked behavior; process-death and permission-revoke behavior.

Always-on microphone is NOT a baseline promise. It requires a proven low-power hardware/OS path and measured battery evidence; otherwise push-to-talk remains the supported mode. Related: [Voice plan](../VOICE/VOICE_AND_LANGUAGE_PLAN.md), [Power tree](POWER_TREE.md), [Test tree](TEST_TREE.md).


## Required Main Assistant voice — JREQ-079

The default Main Assistant output voice is fixed to owner-selected **ASSET-007**. A local TTS backend must identify as ASSET-007 and use its verified local reference/profile. Android system TTS, cloud TTS and ASSET-008/009 must never be automatic substitutes. Missing backend/model means BLOCKED/UNAVAILABLE, not Ready. Plaintext source audio and unlock key are not committed to this public repository. See [Main Assistant Voice Module](../VOICE/MAIN_ASSISTANT_VOICE_MODULE.md).


## Reusable provider boundary — JREQ-080

AI response text is passed to `voice-kit/` through the shared provider contract. Python and Kotlin SDKs enforce exact identity, readiness, offline-only operation and reviewed speaker rights. The AI caller owns playback; the provider owns synthesis/cancellation. No model is bundled and no system/cloud/alternate fallback is permitted. See [Reusable AI Voice Module](../VOICE/UNIVERSAL_VOICE_MODULE.md).

## First local TTS prototype status — 2026-12-25

- Python desktop: voice-kit/python/jarvis_voice/backends/indicf5.py and examples/hello_jarvis_indicf5.py.
- Windows local setup/download/reference-preparation/run helpers are under voice-kit/python/scripts/.
- Model: pinned official ai4bharat/IndicF5 revision; Hindi output only in the first prototype.
- Model weights, private reference audio, transcript and generated WAV stay outside Git. No cloud TTS or hosted inference fallback exists.
- Actual model download, generated audio, similarity review and offline playback remain NOT RUN.


## ASSET-007 encrypted asset bundle — 2026-12-26

`app/src/main/assets/voice/main-assistant/ASSET-007.ogg.enc.b64` now contains the verified encrypted reference payload. The Base64 and decoded-payload checksums match `voice-profile.json`. Plaintext audio, the reference transcript and the unlock key remain outside Git. Bundling the reference is not TTS model installation or speech-output verification.
