# Android Target Device Audit Template

Status: **NOT COMPLETED** for POCO M6 5G. The owner selected this as the first priority device, but exact hardware/software details remain unknown.

## Device identity
- Manufacturer/model: POCO M6 5G (India).
- Exact model number and product codename: TO VERIFY.
- RAM/storage SKU: TO VERIFY; do not infer.
- Android release/API, HyperOS/MIUI version, security patch and fingerprint: TO VERIFY.
- SoC, CPU architecture/ABI, GPU/NPU/DSP and accelerator support: verify, do not assume.
- Bootloader/OS integrity state: record only if relevant; do not unlock/root for this audit.

## Resources
- Physical RAM total/free and low-memory behavior.
- Internal storage total/free and app-private storage budget.
- CPU core layout and sustained performance.
- GPU/NPU/delegate support from a runtime capability probe.
- Battery health/temperature, idle baseline and active drain.
- Thermal throttling and sustained inference behavior.

## Display, language and media
- Resolution, density, refresh rate and font scaling.
- Hindi Devanagari, Roman Hinglish, English and mixed text rendering.
- Keyboard/input method, TalkBack, contrast and focus order.
- Microphone, speaker, Bluetooth/wired audio and audio-focus behavior.
- Camera, media and file picker only for explicitly enabled features.

## OS/OEM lifecycle
- Permission state, notification listener and special access.
- HyperOS auto-start, background restrictions, per-app battery policy and task killing.
- App foreground/minimized/background/screen-off/locked behavior.
- Process kill, low-memory pressure, Doze, Battery Saver, reboot and restore.
- Permission grant, deny, permanent denial, Settings revocation and re-grant.

## Read-only commands (only with a connected device and owner approval)
- `adb shell getprop ro.product.model`
- `adb shell getprop ro.product.device`
- `adb shell getprop ro.build.version.release`
- `adb shell getprop ro.build.version.sdk`
- `adb shell getprop ro.build.fingerprint`
- `adb shell getprop ro.product.cpu.abi`
- `adb shell cat /proc/meminfo`
- `adb shell df -h /data`

Redact serials, Android IDs, account names, network identifiers and private notification/audio data before sharing or committing. Do not change settings, flash firmware or unlock the bootloader during a read-only audit.


## Owner target profile / removable storage audit — additional required fields

Record actual values on the physical device; do not infer from the product-family name.

- Exact device brand, marketed model, codename, SKU/region and build fingerprint (redact personal identifiers).
- Exact SoC model and revision; CPU core/ABI; GPU model/driver; NPU name/runtime availability if any.
- Physical RAM (not virtual/extended RAM), available RAM at idle and during model inference, memory pressure behavior.
- Android version, API level, security patch, OEM skin/build and app target compatibility.
- Internal total/free storage and temporary model staging availability.
- SD card total/free capacity, filesystem, volume type, sustained read/write, corruption/health, removal/reinsert behavior and SAF picker behavior.
- Microphone/audio device details only as necessary for voice quality; no private voice samples or personal biometric content in audit logs.
- Model test metrics: selected model file size/quantization, cold load, first-token/decode latency, peak RSS/PSS, thermal rise, battery change and CPU/GPU/NPU path.
- Test time in Asia/Kolkata and evidence artifact references; exact device serial/IMEI must not be recorded.
