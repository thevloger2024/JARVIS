# Interface / Component Tree
Status: PLANNED; owner screen review precedes implementation.

~~~text
JARVIS UI ROOT
├── App shell
│   ├── Status/top bar and notification entry
│   ├── Navigation host and five-item bottom bar
│   ├── Screen content and global voice/text entry
│   └── Back/deep-link/process-state coordinator
├── Restrained Liquid Glass material
│   ├── Page surface, card, navigation surface
│   ├── Dialog, bottom sheet and input surface
│   └── Semantic status surface (subtle, readable)
├── Accessible primitives
│   ├── Page/section header, labelled buttons and fields
│   ├── Progress, loading, empty, offline and error states
│   ├── Permission-needed and blocked state
│   ├── Confirmation, search, filter and sort
│   └── Screen-reader semantics and focus order
├── Assistant components
│   ├── Conversation list/message and transcript editor
│   ├── Recording/playback/interrupt controls
│   ├── Language selector and source/tool handoff
│   └── Privacy/delete/export controls
├── Agent/task components
│   ├── Agent row/card/detail/permission boundary
│   ├── Agent health and test summary
│   ├── Task row/progress/approval/timeline/result
│   └── Execution trace
├── Notification components
│   ├── Incoming notification item and supported actions
│   ├── JARVIS alert item, priority/category filter
│   └── Quiet hours and privacy controls
└── System components
    ├── Model, permission, power and device status rows
    ├── Health, diagnostics and recovery timeline
    ├── Git change, audit event and test report rows
    └── Feature limitation and capability explanation
~~~

Every component needs ownership, state contract, accessibility labels, test coverage and design tokens. Glass effects are never allowed to reduce contrast or obscure content. No futuristic or decorative-only component.
