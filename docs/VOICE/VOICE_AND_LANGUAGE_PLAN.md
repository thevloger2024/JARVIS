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
