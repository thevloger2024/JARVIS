# JARVIS Mithi Tiny v1 (Satvik) Debug APK Verification Report

**Artifact:** `releases/android/JARVIS-MITHI-TINY-SATVIK-DEBUG.apk`  
**Checksum Sidecar:** `releases/android/JARVIS-MITHI-TINY-SATVIK-DEBUG.apk.sha256`  
**CI Artifact Name:** `jarvis-mithi-tiny-satvik-debug-apk` (`.github/workflows/jarvis-android-debug-apk.yml`)  
**Verification Date (Container):** `2026-12-27` (UTC)  

---

## 1. Binary & Cryptographic Identity

| Property | Verified Value |
|---|---|
| Package Name (`applicationId`) | `com.aistudio.jarvis.m37kvr` |
| Namespace | `com.example` |
| `versionCode` | `1` |
| `versionName` | `0.1.0-alpha` |
| `minSdkVersion` | `24` |
| `targetSdkVersion` | `36` |
| `compileSdkVersion` | `36` |
| Exact File Size | `183,617,800` bytes |
| APK SHA-256 | `e1f70709ba0c5366da0c3c142e2b80a4fb14cf3da20785ad16540c4f349e5064` |
| Archive Integrity (`unzip -tq`) | `PASS` (`No errors detected in compressed data`) |
| Matches `app/build/outputs/apk/debug/app-debug.apk` | `PASS` (identical byte count & SHA-256) |

---

## 2. Signing Verification (`apksigner verify --verbose --print-certs`)

- **Result:** `Verifies`
- **APK Signature Scheme v1 (JAR):** `false` (`minSdk=24` uses v2+)
- **APK Signature Scheme v2:** `true`
- **APK Signature Scheme v3:** `false`
- **Signer #1 DN:** `CN=Android Debug, O=Android, C=US`
- **Signer #1 Certificate SHA-256:** `5107f1e09ca7429d84968c556b31a2cb5cadaf8cc45b268cda8dbc876b2ffff5`
- **Key Algorithm:** `RSA, 2048 bits`
- **Security Note:** This is a **debug-signed** testing APK (`debugConfig` using workspace `debug.keystore` locally; CI generates an ephemeral per-run debug keystore), NOT a Play Store release-signed build. No release signing keystores or Play credentials are committed.

---

## 3. Merged Manifest & Permission Audit (`aapt2 dump permissions`)

Merged `uses-permission` declarations in `JARVIS-MITHI-TINY-SATVIK-DEBUG.apk`:
1. `android.permission.RECORD_AUDIO`
2. `android.permission.POST_NOTIFICATIONS`
3. `com.aistudio.jarvis.m37kvr.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`

Checks:
- `android.permission.INTERNET` absent: **PASS**
- `android.permission.ACCESS_NETWORK_STATE` absent: **PASS**
- `ai.onnxruntime.TelemetryInitializer` stripped (`tools:node="remove"`): **PASS**
- Active HeyGen cloud TTS module/tests/guides removed (`grep` across repo outside `docs/`): **PASS (0 matches)**

---

## 4. Bundled Assets & Native Libraries (`unzip -l`)

### Voice & Mithi Tiny v1 (`satvik`, `MITHI-TINY-SATVIK`) Assets
All 21 expected files verified inside `assets/voice/`:
- `assets/voice/main-assistant/README.md`
- `assets/voice/main-assistant/voice-profile.json`
- `assets/voice/mithi-tiny/LICENSE` (Apache-2.0)
- `assets/voice/mithi-tiny/NOTICE.txt`
- `assets/voice/mithi-tiny/manifest.verified.json`
- `assets/voice/mithi-tiny/chars.json`
- `assets/voice/mithi-tiny/config.json`
- `assets/voice/mithi-tiny/frontend/en_tags.json`
- `assets/voice/mithi-tiny/frontend/en_tok.json`
- `assets/voice/mithi-tiny/frontend/us_gold.json`
- `assets/voice/mithi-tiny/frontend/us_silver.json`
- `assets/voice/mithi-tiny/frontend/vocab.json`
- `assets/voice/mithi-tiny/onnx/decoder.onnx`
- `assets/voice/mithi-tiny/onnx/depth.bin`
- `assets/voice/mithi-tiny/onnx/depth.json`
- `assets/voice/mithi-tiny/onnx/files.json`
- `assets/voice/mithi-tiny/onnx/mithi.json`
- `assets/voice/mithi-tiny/onnx/reader.onnx`
- `assets/voice/mithi-tiny/onnx/voices.json`
- `assets/voice/mithi-tiny/onnx/writer_kv.onnx`
- `assets/voice/mithi-tiny/onnx/writer_mem.onnx`

### Native ONNX Runtime `1.32.0` Shared Libraries (4 ABIs)
All 8 `.so` libraries verified inside `lib/`:
- `lib/arm64-v8a/libonnxruntime.so` & `libonnxruntime4j_jni.so`
- `lib/armeabi-v7a/libonnxruntime.so` & `libonnxruntime4j_jni.so`
- `lib/x86/libonnxruntime.so` & `libonnxruntime4j_jni.so`
- `lib/x86_64/libonnxruntime.so` & `libonnxruntime4j_jni.so`

---

## 5. Automated Test Results (Local Build Container)

| Suite | Command | Outcome | Notes |
|---|---|---|---|
| Android Debug Unit & Robolectric Suite | `./gradlew :app:testDebugUnitTest :app:assembleDebug --console=plain` | **35/35 PASS** (0 fail, 0 error, 0 skip) | Covers `CentralVoicePipelineTest` (5), `ComposePhase2UiTest` (4), `IdentityAndSecurityTest` (8), `MithiTinyVoiceTest` (5 — real ORT `1.32.0` CPU WAV synthesis for EN/HI/Hinglish, >400-phoneme chunking, stop/unload, `ASSET-007` fail-closed isolation), `ModelStagingAndBridgeTest` (3), `SdCardArchiveAndApkTest` (6), `VoiceAsset007AndEnrollmentTest` (4). |
| Voice Kit Python Suite | `voice-kit/python/tests` | **28/28 PASS** (prior run after HeyGen rollback) | Confirms clean post-HeyGen rollback state. |
| Python Mind Brain Suite | `brain/tests` | **153 tests run, OK (skipped=1)** | `P1-T26` real local LLM inference remains `SKIPPED / BLOCKED`. |

---

## 6. Pending External Verification (`NOT RUN` in Container)

- **GitHub Actions CI Run (`.github/workflows/jarvis-android-debug-apk.yml`):** Remote execution on GitHub Actions (`52068739234` / `52068770297`) is tracked externally on GitHub (no `.git`/GitHub auth in container). Note that CI generates an ephemeral per-run debug key, so its uploaded APK SHA-256 will differ from the workspace-signed `releases/android/JARVIS-MITHI-TINY-SATVIK-DEBUG.apk`.
- **Physical POCO M6 5G Testing:** Real `AudioTrack` speaker playback, offline airplane-mode EN/HI/Hinglish listening quality, stop/interrupt latency, `ASSET-007` fail-closed check on-device, and HyperOS RAM/thermal/battery measurements remain `NOT RUN`.
