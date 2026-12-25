# Android Version and POCO M6 5G Compatibility Matrix

**Project:** MARK 37 — JARVIS  
**Priority physical device:** POCO M6 5G (India)  
**Captured:** 2026-12-25  
**Requirement:** JREQ-066  
**State:** RESEARCHED / PLANNED — no app build or physical-device test is claimed.

## 1. Compatibility policy

JARVIS must cover a broad Android API range and multiple OEMs, but cannot honestly promise every Android release ever shipped. Older releases lack APIs, current security support and compatible versions of modern libraries. Support is therefore API- and feature-level based, with graceful degradation rather than fake universal compatibility.

**Proposed first-release baseline: Android 7.0/API 24 and newer.** Current AndroidX documentation sets a default minSdk of API 24 for new library releases, although individual artifacts can require higher values and previously released artifacts can support lower ones (SRC-035). Android 5.0–6.0/API 21–23 remain a separately tested legacy evaluation tier, not a release promise. Android 4.x/API 19–20 and earlier are outside the initial support baseline.

## 2. Android version/API matrix

| Android | API | Tier | Key compatibility focus |
|---|---:|---|---|
| 5.0 | 21 | Legacy evaluation | Older dependency/security lane; no baseline promise |
| 5.1 | 22 | Legacy evaluation | Older dependency/security lane; no baseline promise |
| 6.0 | 23 | Legacy evaluation | Runtime permissions; selected-library support must be proven |
| 7.0 | 24 | Proposed minimum | Core UI, typed tasks, local persistence, low-resource behavior |
| 7.1 | 25 | Supported | Baseline smoke/regression |
| 8.0 | 26 | Supported | Background execution limits and notification channels |
| 8.1 | 27 | Supported | Historical ML acceleration APIs optional only |
| 9 | 28 | Supported | Permissions, lifecycle and OEM background behavior |
| 10 | 29 | Supported | Scoped storage and file-picker behavior |
| 11 | 30 | Supported | Scoped storage enforcement, process/lifecycle and package visibility |
| 12 | 31 | Supported | Background foreground-service start restrictions |
| 12L | 32 | Supported | Large-screen/resizable UI behavior |
| 13 | 33 | Supported | Notification runtime permission and granular media permissions |
| 14 | 34 | Supported | Foreground-service types/while-in-use checks; GenAI device gate |
| 15 | 35 | Supported | NNAPI deprecated; edge-to-edge and changed behavior tests |
| 16 | 36 | Supported | Platform behavior-change, security and large-screen regression |
| 17 | 37 | Latest stable | Adaptive layouts and large-screen resizability |
| Future API 38+ | TBD | Forward-compatibility | Preview smoke first; stable support only after tests |

Android 17 was announced as stable on 2026-06-16 and is API 37 (SRC-034, SRC-043). Use API levels for SDK checks. Android APIs are generally backward compatible, but permission rules, new APIs and OEM behavior still need runtime guards and tests (SRC-032–SRC-033).

### SDK configuration proposal (not locked)

- `minSdk = 24` candidate. Lower to API 21 only if every chosen dependency, security control and regression test supports it.
- `compileSdk = 37` candidate while Android 17 is latest stable.
- `targetSdk = 37` candidate after behavior-change testing. Re-check Google Play target API policy before submission; the research surfaced API 36 as the submission minimum from 2026-08-31 (SRC-042).
- Do not cap future Android versions with `maxSdkVersion`.
- Pin Gradle, Android Gradle Plugin, Kotlin, SDK and dependencies only after exact version/license/build research.

## 3. POCO M6 5G (India) — first priority

| Property | Research result | Confidence / status |
|---|---|---|
| Device | POCO M6 5G, India | Owner-declared priority target |
| Model | 23128PC33I; codename air | Secondary firmware catalog; verify on phone |
| SoC | MediaTek Dimensity 6100+ | Device launch specification report |
| RAM variants | 4 / 6 / 8 GB | Launch report; owner's exact variant unknown |
| Original software | Android 13 / MIUI 14 | Launch report |
| India firmware found | HyperOS 2 / Android 15; build 2.0.209.0.VGQINXM | Secondary tracker; not live device evidence |
| Tracker security patch | October 2026 | Secondary tracker entry |
| Actual installed OS/API/build/RAM/storage | UNKNOWN — NOT AUDITED | Must read from physical phone |

Do not confuse POCO M6 5G with POCO M6 4G. Firmware research lists India model 23128PC33I / codename air and Android 15 build 2.0.209.0.VGQINXM; this does not prove the owner's phone has that build or that no newer OTA exists (SRC-039). The Dimensity 6100+ and 4/6/8 GB variants are reported in the launch review (SRC-040). Earlier vivo T1x details are historical only.

### POCO-first validation order

1. Verify exact RAM/storage variant, Android/API, HyperOS build, security patch, fingerprint and ABI from the phone.
2. Test install, first launch, Compose UI, Hindi/English/Hinglish rendering, keyboard, accessibility, display scaling and navigation.
3. Test permission grant/deny/revoke/re-grant and HyperOS auto-start/background/battery restrictions.
4. Verify typed assistant, local task logic and local storage without any model.
5. Evaluate CPU-compatible small quantized model candidates against actual RAM, latency, thermal and battery budgets.
6. Evaluate GPU delegates only after runtime capability detection and physical benchmark.
7. Test local ASR, VAD and TTS separately.
8. Test screen-off, lock, Doze, Battery Saver, process death, reboot, low storage and low-memory conditions.

Treat the lowest RAM SKU as the conservative profile until the owner's exact SKU is known. Virtual/extended RAM is storage-backed and must not be counted as physical RAM.

## 4. On-device AI capability rules

Google's current ML Kit GenAI custom-generation/agent device list includes selected POCO models such as F7 Ultra, F8 Pro/F8 Ultra and X7 Pro/X8 Pro, but **does not list POCO M6 5G** in the reviewed support table (SRC-036). The agent workflow requires Android 14/API 34 or higher, an eligible supported device/AICore configuration, minSdk 26 and Kotlin 2.1.20+ (SRC-037). An Android version by itself is not enough.

Therefore:
- Do not make Gemini Nano or ML Kit agents the POCO M6 5G primary AI engine.
- Runtime-check model/device support, API, AICore, model version, ABI, RAM and accelerator before exposing a feature.
- Core JARVIS typed commands, local tasks, local search/memory and app navigation must work without a GenAI model.
- Evaluate a small quantized CPU-first local model separately; exact model, license, size, context, checksum, RAM, latency, thermal and battery remain research gates.
- Optional GPU/NPU acceleration is enabled only when an approved runtime reports support and real-device tests pass. Do not infer acceleration from chipset branding.
- Unsupported model/device state must remain explicit. Never send a prompt to hosted Gemini/LLM as a fallback.

NNAPI was deprecated in Android 15; do not make it a required or primary JARVIS inference dependency (SRC-041). No model, local runtime, ASR, TTS, GPU delegate or NPU runtime is approved here.

## 5. Other Android devices and OEMs

Maintain vendor-neutral Android APIs and expand physical coverage beyond POCO:
- AOSP/Pixel baseline.
- Xiaomi/POCO HyperOS and older MIUI.
- Samsung One UI.
- vivo Funtouch OS.
- OPPO/realme ColorOS / realme UI.
- Motorola near-stock Android.
- Tablets, foldables and large screens.
- Entry-level/low-RAM, mid-range and high-performance devices.

A result on emulator or Pixel does not prove compatibility on another OEM. Determine each capability using API availability + hardware + vendor implementation + permission + free resource budget.

## 6. Test matrix and release evidence

**Automated emulator coverage**
- Install/launch/navigation smoke on every available API image from 24 through 37.
- Full regression on API 24, 27, 29, 30, 31, 33, 34, 35, 36 and 37.
- Smoke-test remaining API levels; promote to full regression based on failures and usage.
- Add future stable API levels after preview testing.

**POCO M6 5G physical validation**
- Confirm exact SKU, OS/API, build, security patch, ABI, RAM and storage.
- Fresh install, upgrade install, restart, process death and reboot.
- Grant/deny/revoke/re-grant permissions.
- HyperOS app-battery/auto-start and background-kill tests.
- Screen-off, lock, Doze, Battery Saver, airplane/offline mode.
- Hindi/English/Roman Hinglish/Devanagari, TalkBack, 1x–2x font scale and keyboard.
- Model unavailable/corrupt, low storage, cancellation, memory pressure and offline behavior.
- Measure cold/warm start, p50/p95 latency, peak RAM, storage, thermal rise and battery delta.

Use feature-level statuses: `NOT_TESTED`, `PASS`, `FAIL`, `BLOCKED`, `NOT_AVAILABLE_ON_DEVICE`, `LEGACY_NOT_SUPPORTED`. A minimum API declaration is not proof every optional AI or hardware feature works.

## 7. Source references

- SRC-032–SRC-033: Android Developers compatibility and platform-version support.
- SRC-034: Android 17 stable announcement (2026-06-16).
- SRC-035: AndroidX default minimum SDK guidance.
- SRC-036–SRC-037: ML Kit GenAI support list and agent prerequisites.
- SRC-038: Google Play Developer Program policy.
- SRC-039–SRC-040: POCO M6 5G India firmware/device information (secondary sources).
- SRC-041–SRC-044: NNAPI migration, Play target API, API mapping and Compose setup search-only records.

## 8. Truth status

Planning/research only. No JARVIS Android source, manifest, APK, local model/runtime, ML Kit integration, emulator run, POCO installation, ADB audit or thermal/battery benchmark was created or performed.


## 9. Coding runtime compatibility (JREQ-067)

- Python/Chaquopy 17.2.0 candidate requires minSdk 24 in the reviewed documentation. Python 3.12+ is 64-bit only; POCO's actual ABI must be read from the handset before packaging.
- First candidate ABI is arm64-v8a; x86_64 is a separate emulator candidate. Neither is confirmed as the connected phone's installed ABI by this document.
- API 21–23 devices may retain editor/source/explanation features if the app core/dependencies allow, but the proposed Python runtime must remain disabled below API24.
- Per-runtime availability is a runtime capability result, not an Android-version-only assumption. Check API, ABI, native-library support, RAM, free storage, CPU/accelerator, license, sandbox proof and OEM lifecycle.
- App size, interpreter cold/warm start, peak RAM, thermal rise and battery delta must be measured on each device tier.
- POCO M6 5G remains first physical target; additional Pixel/AOSP, Samsung, Xiaomi/POCO, vivo, OPPO/realme, Motorola, tablets and foldables are retained in the compatibility strategy.
- Current truth: no Python APK, QuickJS integration, SQL lab, local compiler or physical-device runtime test has been produced.
