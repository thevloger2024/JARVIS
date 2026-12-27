# Voice / Language / Audio Pipeline Tree
Status: PARTIAL — JREQ-079 ASSET-007 Hindi-only local IndicF5 backend/desktop demo source exists on a review branch; model weights and real inference are not installed/verified. ASR, VAD, wake-word and Android audio engine remain uninstalled.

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


## ASSET-007 scratch TTS student — 2026-12-26

- Source foundation: `voice-kit/asset007_tinytts/` — phoneme encoder, duration predictor, length regulator, 100-band mel/prosody acoustic predictor and noise-conditioned ConvNeXt/iSTFT decoder.
- Speaker/data gate: ASSET-007 only; source rows require local PCM16 WAV, SHA-256, phone IDs and aligned durations.
- State: SOURCE IMPLEMENTED; 6 local unit tests passed and one synthetic-only single-step CPU smoke passed. No ASSET-007 checkpoint, audio render, voice similarity, offline end-to-end or Android/POCO test exists.
- Missing: JARVIS Hindi G2P/phone vocabulary, real aligned private corpus and exact ASSET-007 reference transcript.

## Temporary Android testing voice — Mithi Tiny v1 (Satvik, 2026-12-26)

- **Native Kotlin + ORT 1.32.0 pipeline (`app/src/main/java/com/example/voice/mithi/`):** `MithiAssetVerifier` (runtime SHA-256 verification against `manifest.verified.json`), `MithiTextNormalizer`, `MithiEnglishG2p` (Misaki EN dicts + `en_tok.json`/`en_tags.json`), `MithiHindiG2p` (native Kotlin Devanagari + Hinglish rules; no `espeak-ng`), `MithiFrontend`, `MithiDepthHeads`, `MithiOrtEngine` (`word_encoder`, `reader`, `writer_mem`, `writer_kv`, `decoder` + `depth.bin` streaming decode), and `MithiTinyVoiceBackend`.
- **Voice identity & lifecycle:** Default active voice in `VoiceService` is `MITHI-TINY-SATVIK` (`VOICE-ACTIVE-001`, `Oomni/mithi-tiny@b56ed156...`, `Apache-2.0`, `24,000 Hz` mono). `ASSET-007` remains isolated and `BLOCKED` on direct `ASSET-007` requests without an `ASSET-007` backend; Android OS `TextToSpeech`, cloud TTS, and `ASSET-008`/`ASSET-009` are rejected. Idle/power-restricted session unload is wired through `JarvisViewModel` and `VoiceModelsScreens`.
- **Tests:** `:app:testDebugUnitTest` passed `35/35` (including ORT `1.32.0` CPU synthesis for EN/HI/Hinglish and chunking); physical handset speaker playback, ASR/VAD, and on-device thermal/battery profiling remain `NOT RUN`.

