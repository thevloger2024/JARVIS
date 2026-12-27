# Licenses and Attributions

No third-party code, model, runtime, dataset, voice, font or asset has been approved or integrated in this baseline.

Before adding any component, record exact version/source, maintainer, license, model-weight/code/training-data terms separately, redistribution/commercial constraints, notices, transitive dependencies, Android API/ABI, telemetry/network, permissions, privacy, APK size, RAM/CPU/storage/battery/latency, security advisories, owner approval, checksum and tests.

Never commit secrets, credentials, private voice recordings or biometric material. Keep this document updated with each approved dependency/model.

## Integrated Temporary Testing Voice & Runtime Attributions — 2026-12-26

| Component | Source / Revision | Maintainer / Author | License | Scope, Permissions & Size Notes |
|---|---|---|---|---|
| Mithi Tiny v1 (`satvik`, `MITHI-TINY-SATVIK`) | `https://huggingface.co/Oomni/mithi-tiny` @ immutable revision `b56ed156bbcbd059bc70985542c01c16ed1d06ef` | Oomni | `Apache-2.0` (bundled `LICENSE` + `NOTICE.txt` inside `assets/voice/mithi-tiny/`) | Temporary owner-approved Main Assistant testing voice (`24,000 Hz` mono). Includes pinned configs, `depth.bin`, and 5 ONNX graphs (`word_encoder`, `reader`, `writer_mem`, `writer_kv`, `decoder`); ~10.8 MB compressed / ~15.2 MB unpacked assets. Does not replace or erase `ASSET-007`. |
| Mithi Tiny Demo Frontend Lexicons (`us_gold.json`, `us_silver.json`, `vocab.json`, `en_tok.json`, `en_tags.json`) | `https://huggingface.co/spaces/Oomni/mithi-tiny-demo` @ immutable revision `3638bcfb4a32ba0c0953e0fae7bfbfcb48b8c587` | Oomni (Misaki EN dicts & tokenizer rules) | `Apache-2.0` | Offline English G2P/normalization assets extracted and SHA-256-verified by Gradle `prepareMithiTinyAssets`. Hindi/Hinglish G2P is independently authored native Kotlin (`MithiHindiG2p.kt`) — zero GPL `espeak-ng` binary is bundled. |
| ONNX Runtime Android & JVM Test Dependency | `com.microsoft.onnxruntime:onnxruntime-android:1.32.0` (app) & `com.microsoft.onnxruntime:onnxruntime:1.32.0` (unit tests) | Microsoft Corporation | `MIT` | CPU-only local inference (`OrtEnvironment`). `ai.onnxruntime.TelemetryInitializer` is stripped in `app/src/main/AndroidManifest.xml` (`tools:node="remove"`), and `INTERNET` / `ACCESS_NETWORK_STATE` permissions are stripped from the merged manifest. Ships 4 ABI native library pairs (`arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`), driving universal debug APK size to `183,246,579` bytes (~174.8 MiB). |
| Owner-selected voice reference (`ASSET-007`) | Private owner audio (`WhatsApp Audio ...ogg`, SHA-256 `202d938029197b1f43597c63c20dd8c0d0def9a63a27dff3ff3adfe81b15df50`) | Project Owner | Private / owner-attested 2026-12-25 | Preserved separately in vault/contracts/scratch trainer (`voice-kit/asset007_tinytts/`); plaintext recording and unlock key remain outside Git and APK. |

