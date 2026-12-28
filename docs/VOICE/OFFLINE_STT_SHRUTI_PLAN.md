# Offline Hindi / English / Hinglish STT Upgrade Plan

**Date:** 2026-12-28  
**Requirements:** `JREQ-013`, `JREQ-014`, `JREQ-015`, `JREQ-018`, `JREQ-078`  
**Status:** Current host uses Android `RecognizerIntent.ACTION_RECOGNIZE_SPEECH` (`EXTRA_PREFER_OFFLINE = true`) — **no dedicated bundled STT model yet**.

## 1. Current State (`AssistantScreen.kt`)
- Requests `android.permission.RECORD_AUDIO` only on user mic tap.
- Passes `RecognizerIntent.EXTRA_PREFER_OFFLINE = true` and `hi-IN` / `en-IN` locale hint.
- **Limitation:** Some OEM phones (including budget 4 GB MediaTek devices) lack preinstalled offline Hindi speech packs inside the system `RecognitionService`, so offline recognition can fail silently or prompt to download a Google speech pack.

## 2. Recommended Next-Step Offline STT Spike
| Candidate | Role | Reported Size | License | Notes |
| --- | --- | ---: | --- | --- |
| **`MODEL-CAND-001` (`Shruti Hindi`)** | Quantized Hindi ASR | ~29.5 MB | Apache-2.0 | Confirm exact immutable HF revision, SHA-256, and EN/Hinglish WER before bundling. |
| **`VOICE-RUNTIME-CAND-001` (`sherpa-onnx`)** | Local ONNX/CPU ASR runtime | ABI-dependent | Apache-2.0 | Pin exact Android AAR / `.so` release, check conflict with `onnxruntime-android:1.32.0`, measure APK delta & RAM peak on `POCO M6 5G`. |

## 3. Hard Gates Before Merging Bundled STT
1. Zero `INTERNET` permission, zero cloud ASR fallback.
2. Zero duplicate conflicting native `libonnxruntime.so` symbols between `sherpa-onnx` and `MithiOrtEngine` (`onnxruntime-android:1.32.0`).
3. Keep TTS + STT peak RAM safely under 4 GB `POCO M6 5G` headroom (lazy unload on `DEEP_SLEEP` / `RECOVERY` / `lowMemory`).
4. Measure offline Airplane Mode transcription accuracy on 20 Hindi, 20 English, and 20 Hinglish test utterances.
5. Bundle full `LICENSE` + `NOTICE.txt` and exact SHA-256 manifest in APK assets (using `.gzbin` + `noCompress` if gzipped!).
