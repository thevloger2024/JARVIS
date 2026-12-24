# Multilingual Voice and Language Plan

Hindi, English and Hinglish are mandatory for spoken/typed input, understanding, context, text output and speech output. Support Roman and Devanagari Hinglish and sentence-level code-switching.

Components: audio capture/focus, VAD/noise handling, ASR, language/script detection, names/numbers/dates normalization, context, interruption/barge-in, transcript correction, TTS, pronunciation dictionary, wake word and owner speaker verification as a separate security factor.

Local/offline core only. No silent cloud fallback. Shruti is an ASR candidate, sherpa-onnx a runtime candidate, Maya 2 Native not suitable for phone baseline on current GPU requirements. No candidate is approved or integrated.

Tests: Hindi, English, Roman Hinglish, Devanagari Hinglish, code-switch, Indian accents, names, dates, numbers, noise, silence, interruption, offline, lock/background, RAM, battery and latency.
