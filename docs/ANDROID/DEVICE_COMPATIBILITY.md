# Android Device Compatibility — Current Priority and Broad Coverage

**Current owner-priority device:** POCO M6 5G (India).  
**Status:** RESEARCHED / PLANNED; actual device audit and app tests remain NOT RUN.

## Canonical matrix

See [Android Version and POCO M6 5G Compatibility Matrix](ANDROID_VERSION_AND_POCO_M6_5G_COMPATIBILITY_MATRIX.md) for API 21–37, OS-specific behavior, AI runtime support, OEM coverage and test gates.

## Current device record

- Owner-declared target: **POCO M6 5G**, India.
- Exact model number, RAM/storage SKU, installed Android/API, HyperOS build, patch level, fingerprint and ABI: NOT YET AUDITED.
- Secondary research identifies India model 23128PC33I / codename air, Dimensity 6100+ and 4/6/8 GB RAM variants.
- Firmware tracking found Android 15 / HyperOS 2 build 2.0.209.0.VGQINXM (October 2026 security patch); this is not proof of the owner's installed build.
- Earlier vivo T1x details are historical only.

## Android version policy

- Proposed first-release minimum: Android 7.0 / API 24.
- Android 5.0–6.0 / API 21–23 remain a legacy evaluation tier; no release promise until dependency/security/device tests pass.
- Android 4.x / API 19–20 and below are outside the initial baseline.
- Latest stable reviewed: Android 17 / API 37.
- Do not equate Android version with AI/hardware support.

## POCO-first validation

1. Audit exact OS/API/build/RAM/storage/ABI.
2. Test install, UI, accessibility, Hindi/Hinglish rendering, keyboard and local persistence.
3. Test permissions and HyperOS auto-start/background/battery restrictions.
4. Prove typed assistant and local tasks work with no AI model.
5. Benchmark CPU-first local inference; only evaluate GPU delegates after capability probe.
6. Test local ASR/TTS separately.
7. Expand to Pixel/AOSP, Samsung, Xiaomi/POCO, vivo, OPPO/realme, Motorola, tablets and foldables.

The reviewed ML Kit GenAI custom-generation/agent table does not list POCO M6 5G. Do not assume Gemini Nano works on this phone. Unsupported devices retain core local features or a separately tested local runtime; hosted inference fallback remains prohibited.

Use the [device audit template](DEVICE_AUDIT_TEMPLATE.md), [permission matrix](PERMISSION_MATRIX.md), [Android lifecycle plan](ANDROID_LIFECYCLE_AND_BACKGROUND_PLAN.md) and [acceptance matrix](ANDROID_IMPLEMENTATION_ACCEPTANCE_MATRIX.md).
