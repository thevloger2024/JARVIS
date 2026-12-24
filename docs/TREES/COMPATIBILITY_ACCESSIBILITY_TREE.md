# Device Compatibility / Accessibility / Localization Tree
Status: PLANNED — target-device capability audit and screen-by-screen owner approval remain open.

```text
COMPATIBILITY MATRIX
├── Platform
│   ├── Android API / OS versions
│   ├── OEM skin, background policy and firmware build
│   ├── ABI / CPU instruction / accelerator support
│   ├── Available RAM, storage, thermal and battery
│   └── Screen size, density, refresh and fold/window behavior
├── Runtime capability
│   ├── Android permission and special-access availability
│   ├── Foreground service / background-start rules
│   ├── Notification action and exact-alarm support
│   ├── Camera/audio/sensor and media feature availability
│   └── Model runtime and accelerator compatibility
├── User interface accessibility
│   ├── TalkBack semantics and logical focus order
│   ├── Scalable typography and display size
│   ├── Adequate touch targets and keyboard navigation
│   ├── Contrast, status text and non-color state cues
│   ├── Reduced motion and light/dark theme
│   └── Loading, empty, offline, denied, blocked and error states
├── Language / script
│   ├── Hindi Devanagari line breaking and font fallback
│   ├── English Latin typography
│   ├── Roman Hindi / Hinglish mixed script
│   ├── Dynamic type, punctuation and number/date formatting
│   └── Screen-reader pronunciation and voice selection
└── Evidence
    ├── Device/OS/firmware inventory and audit date
    ├── Feature-to-device capability result
    ├── Battery/RAM/latency and thermal measurements
    ├── Accessibility/manual test records
    └── Known unsupported combinations and fallbacks
```

## UI direction
Restrained Liquid Glass is a surface/material choice, not a futuristic style. Calm, familiar layouts; readable neutral surfaces; subtle blur; no neon, HUD, hologram, sci-fi, glowing orb or decorative 3D. Owner must review every screen and major interaction before app-wide UI implementation.

Never infer that an older device supports a capability from its model name alone. Historical device details are not current test evidence. Related: [Device compatibility](../ANDROID/DEVICE_COMPATIBILITY.md), [Accessibility plan](../ACCESSIBILITY_PLAN.md), [Page tree](PAGE_TREE.md), [UI information architecture](../UI_INFORMATION_ARCHITECTURE.md).
