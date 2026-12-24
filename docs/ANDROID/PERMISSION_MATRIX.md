# Android Permission Matrix — Planned

| Capability | Permission/API | User/system process | Denied fallback |
|---|---|---|---|
| Voice capture | RECORD_AUDIO; microphone FGS when required | Runtime grant plus lifecycle limits | Push-to-talk/disabled feature |
| Wake word | Approved audio/VoiceInteractionService path | User opt-in/device support | Push-to-talk |
| Incoming notifications | NotificationListenerService | User enables notification access in Settings | No read/action |
| JARVIS notifications | POST_NOTIFICATIONS if required | Runtime grant | In-app status where possible |
| Location | Coarse/fine/background location as needed | Runtime; background separately | No tracking |
| Camera | CAMERA | Runtime grant | No camera/face feature |
| Contacts | READ_CONTACTS if needed | Runtime grant | Manual input |
| Calls/SMS | API/role/permission eligibility | Explicit role/permission/policy checks | Supported handoff |
| Screen automation | AccessibilityService | User explicitly enables in Settings | Manual action |
| Exact alarms | Exact-alarm special access if applicable | User grants in Settings | Inexact reminder |
| Draw over apps | SYSTEM_ALERT_WINDOW | Special access in Settings | Normal app UI |
| Files | SAF/MediaStore/granular media access | User selects file or grants access | File picker |
| Full device reboot | No general ordinary-app permission | Not promised | JARVIS-only recovery |

JARVIS cannot create or force-grant Android permissions. It may explain, request via system UI, deep-link, recheck and offer fallback. Use least privilege and just-in-time requests.


## API-version / lifecycle notes for implementation review
- Android 12 / API 31+: background foreground-service starts are restricted with documented exemptions; design foreground/user-visible work first.
- Android 13 / API 33+: POST_NOTIFICATIONS is a runtime permission for ordinary notifications. It is distinct from notification-listener special access.
- Android 14 / API 34+: foreground-service types and their applicable permissions/while-in-use checks must be declared and satisfied. A microphone FGS is not a bypass for background microphone restrictions.
- NotificationListenerService: user must grant notification access in Settings. The source notification must expose the specific action before JARVIS can invoke open/dismiss/reply.
- Recheck exact current targetSdk, target device and official Android policy before implementation; no current API level or permission is selected by this planning document.
