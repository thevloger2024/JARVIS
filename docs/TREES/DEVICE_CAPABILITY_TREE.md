# Android Device / Phone Capability Tree
Status: PLANNED — no device adapter or phone-control implementation exists.
This tree separates the owner-requested capability from what Android, OEM firmware, hardware and source apps actually expose.

```text
DEVICE CAPABILITY MANAGER
├── Capability discovery
│   ├── Android API / SDK level and OEM build
│   ├── ABI, CPU, RAM, storage and thermal headroom
│   ├── Battery, charging and power-saver state
│   ├── Sensors and hardware feature availability
│   └── Permission, special-access and app-op state
├── Device health — A-04
│   ├── Battery / charge / temperature (available APIs only)
│   ├── CPU / memory / storage pressure
│   ├── Network connectivity / transport state
│   ├── Sensor and hardware availability
│   └── Health history and privacy-safe diagnostics
├── Location / tracking — A-03
│   ├── Current location during an authorized request
│   ├── Foreground / background access boundary
│   ├── Geofence capability and battery budget
│   ├── Location freshness / accuracy / provider state
│   └── Stop, revoke and retention controls
├── Routing / ETA — A-05
│   ├── Origin/destination capture and confirmation
│   ├── Route provider/tool adapter (approval required)
│   ├── Alternatives, traffic freshness and confidence
│   └── Offline/manual fallback and source attribution
├── Contacts / calls / messages — A-08 and A-09
│   ├── Contacts: minimal lookup with permission
│   ├── Calls: dialer handoff and supported call APIs
│   ├── Carrier call control: only documented Android/carrier capability
│   ├── Messages: supported app/system handoff
│   └── WhatsApp: only public, permitted intents/actions; no private API bypass
├── Camera / media / audio
│   ├── Camera preview/capture and video recording
│   ├── Flash/torch where hardware/API permits
│   ├── Microphone capture only in a visible/authorized session
│   ├── Image/video selection and local processing
│   └── Audio focus, playback and interruption
├── Screen / input — A-22
│   ├── User-visible screen context where permitted
│   ├── Accessibility service only after explicit enablement
│   ├── Action allowlist, confirmation and visible progress
│   └── Manual alternative when automation is unavailable
├── Files / documents — A-10
│   ├── System picker / Storage Access Framework
│   ├── Per-file or user-selected folder access
│   ├── Local parsing and export boundary
│   └── No assumed unrestricted storage access
└── OS settings / controls
    ├── Open supported settings screens
    ├── Brightness, volume, connectivity or flashlight only when supported
    ├── Respect Android restrictions on toggles and secure settings
    └── Never claim silent control when the OS requires user interaction
```

## Per-capability contract
Record capability ID, owning agent, Android API range, OEM variation, hardware prerequisite, permission/special access, data class, trigger, supported operations, denied operations, foreground/background behavior, lock-screen behavior, battery cost, fallback, test device/build and actual verification state.

## Non-negotiable boundaries
No lock-screen bypass, hidden surveillance, unauthorized location tracking, SIM/carrier privilege escalation, private app API scraping or permission bypass. Device-specific actions remain DISABLED/UNAVAILABLE until real-device testing proves support. Related: [Permission capability tree](PERMISSION_CAPABILITY_TREE.md), [Device compatibility](../ANDROID/DEVICE_COMPATIBILITY.md), [Permission matrix](../ANDROID/PERMISSION_MATRIX.md).
