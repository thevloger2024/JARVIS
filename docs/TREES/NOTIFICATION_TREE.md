# Notification Tree
Status: PLANNED; no notification feature implemented.

~~~text
NOTIFICATION SYSTEM
├── Incoming phone notifications
│   ├── Only after user enables Notification Listener access
│   ├── Capture minimum metadata needed for the requested function
│   ├── Apply app/category/privacy filters
│   ├── Read aloud only under configured conditions
│   ├── Open only exposed PendingIntent/action
│   ├── Dismiss only where Android exposes dismissal
│   └── Reply only when source app exposes a supported reply action
└── Outgoing JARVIS notifications
    ├── Critical: security event / severe component failure
    ├── High: approval needed / task failure
    ├── Normal: task, backup, repair or recovery completion
    └── Low: batched status summary
~~~

Rules: user opt-in, purpose-specific categories, deduplication, batching, quiet hours, DND respect, configurable lock-screen previews, privacy-safe text, rate limits and delivery outcome. Never place notification contents, OTPs or private messages in generic logs. If a source app does not expose an action, show the limitation instead of simulating it.
