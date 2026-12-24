# Research Findings — 2026-12-24

## F-001 Shruti Hindi ASR — CANDIDATE_ONLY
Sources SRC-001/002. Report v1.0.0, 2026-10-19; 55M params; 29.5 MB quantized Cactus file (about 222 MB full precision); Hindi/English/Hinglish; Apache-2.0 reported. Offline and Android routes are described. Caveats include weaker English than large English ASR and normalization/noise/long-tail limitations. No download, integration or phone benchmark. Pin runtime/commit/notices/telemetry before any decision.

## F-002 sherpa-onnx — CANDIDATE_ONLY
Sources SRC-003/004/005. Local ASR/TTS/VAD/KWS/speaker features and Android demos. Exact release/commit, artifact-level license, ABI, model licenses, size/RAM/CPU/battery and target build remain unverified.

## F-003 Maya 2 Native — NOT_SUITABLE_FOR_PHONE_BASELINE
Sources SRC-006/007. TTS only, not ASR or chat LLM. 2.5B params, about 5GB BF16 weights, documented ~9.2GB single-seat GPU load peak; reference engine needs Linux/Python/CUDA/NVIDIA. Apache-2.0 weights/code plus upstream notices. Too large for target phone baseline on current evidence.

## F-004 Android app sandbox
SRC-008. Android apps run in per-app sandbox. Use public OS APIs/permissions/intents.

## F-005 NotificationListenerService
SRC-010. Receives posted/removed/ranking callbacks; correct manifest binding and listener lifecycle required; user enables access in settings. Dismiss API exists; open/reply depend on source actions/RemoteInput.

## F-006 FGS background restrictions — search-only
SRC-009 snippet: Android 12+ restricts background FGS starts; Android 14+ while-in-use permission checks. No unrestricted always-on microphone claim.

## F-007 Doze — search-only
SRC-011 snippet: Doze defers CPU/network, jobs/syncs/alarms. Prefer event-driven/deferrable work.

## F-008 Special permissions — search-only
SRC-014 snippet: user grants special access in Settings; app can guide/recheck, not force grant.

Indic-Transcribe-Flex, low-memory TTS, local conversational LLM, low-power wake word hardware and target phone capability remain unverified.
