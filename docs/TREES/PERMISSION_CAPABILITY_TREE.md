# Permission / Capability Tree
Status: PLANNED; actual manifest and device compatibility not selected.

| Capability | Android access class | Why | Boundary / fallback |
|---|---|---|---|
| Microphone | Runtime permission | Push-to-talk and voice | Denial disables voice input; text remains |
| Camera | Runtime permission | Explicit camera/media feature | Denial disables camera action |
| Location | Runtime permission; background access separately reviewed | Location/travel | Request only when a feature needs it; manual location fallback |
| Contacts | Runtime permission | Resolve owner-authorized contacts | Denial requires manual selection |
| Phone/call | Restricted/version-dependent APIs and permissions | Supported call handoff/control | No promise of arbitrary carrier call control |
| Notifications | Android notification permission for outgoing alerts, version dependent | JARVIS alerts | App remains usable with in-app activity |
| Notification listener | Special user-granted Settings access | Read permitted incoming notifications and exposed actions | No read/action before enabled; allow user to revoke |
| Accessibility | Special user-enabled service | Explicitly authorized screen understanding/automation | Do not use as hidden permission bypass; manual alternative |
| Exact alarms | Special access/API policy dependent | Only genuinely exact reminder needs | Inexact scheduler fallback |
| Background location | Separate special/runtime access and policy review | Only a proven background-location feature | Foreground/session-only alternative |
| Display over other apps | Special access | Only if justified by reviewed UX | Normal app screen alternative |
| Battery optimization exemption | Special user choice and policy constraints | Only if justified by measured need | Respect Doze and show limitation |
| Storage/media | Scoped Storage / Storage Access Framework / version-dependent media access | User-selected files/media | Use system picker; no broad storage assumption |
| Biometric/device credential | Android system authentication | Vault unlock | Device credential fallback where supported |

For every permission, maintain: ID, Android API range, manifest declaration, user-facing purpose, triggering feature, request timing, denial/permanent-denial handling, Settings route, grant recheck, revoke handling, privacy/data behavior, fallback, tests and policy review. Never force-grant or bypass Android UI. Ask for minimum access only when the feature is actually implemented.
