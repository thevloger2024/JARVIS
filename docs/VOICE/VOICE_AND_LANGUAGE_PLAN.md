# Multilingual Voice and Language Plan

Hindi, English and Hinglish are mandatory for spoken/typed input, understanding, context, text output and speech output. Support Roman and Devanagari Hinglish and sentence-level code-switching.

Components: audio capture/focus, VAD/noise handling, ASR, language/script detection, names/numbers/dates normalization, context, interruption/barge-in, transcript correction, TTS, pronunciation dictionary, wake word and owner speaker verification as a separate security factor.

Local/offline core only. No silent cloud fallback. Shruti is an ASR candidate, sherpa-onnx a runtime candidate, Maya 2 Native not suitable for phone baseline on current GPU requirements. No candidate is approved or integrated.

Tests: Hindi, English, Roman Hinglish, Devanagari Hinglish, code-switch, Indian accents, names, dates, numbers, noise, silence, interruption, offline, lock/background, RAM, battery and latency.


## Delivery sequencing — Android baseline
1. P1 has no microphone permission or speech capture.
2. First assistant interaction is typed and local-state-only until a local inference runtime/model is separately researched and approved.
3. P6 adds visible push-to-talk with a selected local ASR/TTS pair only after artifact/license/resource review and an offline/device test.
4. Wake-word is a later opt-in experiment. It needs a dedicated lifecycle/foreground-service review and measured idle/active battery cost; it is never assumed to run without restriction.
5. AI Studio is a development-time authoring tool, not the installed speech/AI runtime. No Gemini/Firebase inference.


## Owner voice enrollment and supplied voice assets — 2026-12-25 (JREQ-074–JREQ-075)

- Add one visible, consent-based owner speaker-enrollment flow in Phase 2. Save a compact encrypted speaker template/profile for local speaker identification; do not retain the raw enrollment audio by default.
- Normal use must reuse the saved profile without recurring voice calibration/tests. Offer manual typed/owner-confirmed fallback. Re-enroll only if the profile is missing/corrupt, the user explicitly requests it, confidence is low, or microphone/device conditions materially change.
- Speaker identification is for personalization/convenience and must never be the sole authenticator for sensitive actions. Use Android credentials/biometric confirmation and app policy where sensitive actions require it.
- A device-bound Keystore key cannot be copied to another phone. Portable voice restore needs a separately reviewed encrypted export/unlock flow; never export a Keystore private key or store a secret on the SD card.
- sherpa-onnx is a candidate local speech runtime with ASR/TTS/VAD/speaker identification capabilities; exact model artifacts, Hindi/English/Hinglish coverage, licenses, size and target-device performance remain unverified.
- The previously mentioned owner voice and two Hugging Face TTS voices are retained as three pending asset intake slots. The current JARVIS tracked tree did not identify those exact files/models; do not invent names/URLs or substitute voices. Each requires exact creator, source/model ID, revision, license/redistribution permission, checksum, size, language and Android compatibility before inclusion.
- This is planning only. No voice model or user voice profile is installed or saved in Git.


## Main Assistant voice lock — JREQ-079 / ASSET-007

- The exact owner-selected ASSET-007 recording is the only default Main Assistant voice reference.
- Do not use Android system/default TTS, hosted TTS or ASSET-008/009 as silent or automatic substitutes.
- If a local backend bound to ASSET-007 is not installed and verified, speech output must report BLOCKED/UNAVAILABLE; text interaction remains available.
- The source recording is encrypted and supplied separately because this repository is public. Its unlock key remains private and is never committed.
- The 36.62-second source recording is not itself a TTS model; no voice clone or synthesis backend is claimed.
- Speaker identity and permission for voice cloning/training must be confirmed before creating a speaker likeness.
- See [Main Assistant Voice Module](MAIN_ASSISTANT_VOICE_MODULE.md).

## First ASSET-007 local TTS prototype — 2026-12-25

The first laptop test is a Hindi-only Python desktop path using the existing IndicF5Backend, pinned to official ai4bharat/IndicF5 revision fb652a96e508091045890dae5bb99fe511facbcf. It requires the private ASSET-007 reference WAV and its exact transcript. Inference is CPU-first and offline after the one-time model artifact download. The prototype does not fine-tune or create a new JARVIS model checkpoint. English/Hinglish, Android playback and device resource tests remain pending.


## Scratch single-speaker TTS architecture — 2026-12-26

A new JARVIS-authored Hindi-first student architecture has been added under `voice-kit/asset007_tinytts/`, based on the published sanoTTS `heart` / `heart-nano` 100-mel + noise-fed temporal decoder family. It is initialized from random weights and locked to ASSET-007 in its dataset contract. The package currently accepts phoneme IDs; Hindi G2P, corpus alignment, real training, multilingual support and Android inference are not yet implemented or verified. The existing IndicF5 path is not the new student model; it remains a possible reference-conditioned teacher candidate only if separately approved and used exclusively with ASSET-007.

## Temporary Android testing TTS — Mithi Tiny v1 (Satvik, 2026-12-26)

- **Scope & Identity:** `Oomni/mithi-tiny` (`b56ed156bbcbd059bc70985542c01c16ed1d06ef`, `Apache-2.0`, `satvik` / `MITHI-TINY-SATVIK`, `24 kHz` mono) runs natively on Android CPU via `onnxruntime-android:1.32.0` (`app/src/main/java/com/example/voice/mithi/`) as the temporary testing default while `ASSET-007` remains preserved in its encrypted vault and scratch trainer.
- **Multilingual Pipeline:** `MithiTextNormalizer` and `MithiFrontend` route Devanagari/Hindi, English (using Apache-2.0 Misaki lexicons + `en_tok.json`/`en_tags.json` from `Oomni/mithi-tiny-demo@3638bcfb`), and Roman/mixed Hinglish segments through native Kotlin `MithiEnglishG2p` and `MithiHindiG2p` without Python or GPL `espeak-ng`, keeping chunks within the 400-phoneme model budget and preserving cancellation/unloading under restricted power modes.
- **Verification Scope:** Real ORT `1.32.0` CPU synthesis for English, Hindi, Hinglish, >400-phoneme chunking, and `VoiceService` `ASSET-007` isolation passed under `:app:testDebugUnitTest` (`35/35 PASS`). Physical POCO M6 5G audio playback, mic capture/ASR, and battery/thermal checks remain `NOT RUN`.

