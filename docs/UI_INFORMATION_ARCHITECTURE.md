# UI Information Architecture
Status: PLANNED; owner review required before visual implementation.
Visual direction: restrained Liquid Glass surface material only, not futuristic.

## Primary navigation
Five stable destinations: Home, Assistant, Agents, Activity and More. The More area contains Phone & Device, Memory & Knowledge, Models & AI Engine, Voice & Languages, Power & Background, Diagnostics & Recovery, Repository & Change History, Private Vault and Settings.

## Screen inventory
The canonical page hierarchy is in TREES/PAGE_TREE.md. It covers first run, Home, Assistant, 22-agent directory, task lifecycle, notifications, device capabilities, memory, models, multilingual voice, power, diagnostics/recovery, repository history, private vault and settings.

## Interaction contract
Every visible action must have a unique action ID, purpose, permission/capability precondition, risk class, loading/cancel behavior, success evidence, failure state, accessible name, audit effect and test ID. A button is not complete until its action is implemented and verified. Unsupported actions remain disabled with an explanation and fallback.

## Visual and accessibility requirements
Use calm familiar mobile patterns, readable Hindi/English typography, neutral surfaces, restrained translucency and subtle blur. Maintain contrast, dynamic type, screen-reader semantics, predictable navigation and sufficient touch targets. No neon, HUD, sci-fi, holographic, spaceship, glowing orb or decorative 3D patterns. Do not hide critical actions behind gestures.

## Review gates
1. Review the entire page and navigation tree.
2. Review every screen state: loading, empty, offline, permission denied, unavailable, error and success.
3. Review buttons and destructive/high-risk confirmation.
4. Review light/dark, font scaling, Devanagari rendering, TalkBack and keyboard paths.
5. Obtain owner screen-by-screen approval before app-wide UI implementation.


## Code Studio & Learning
Add Code Studio & Learning under More. It contains the A-07 coding dashboard, project/language discovery, Language Pack Catalog, patch preview, sandbox verification, Tutor and evidence-based experience profile. Every action must use the action IDs in BUTTON_ACTION_TREE.md, show its capability/permission boundary and report exact test results. All packs start as catalog-only; screen-by-screen owner approval remains required before implementation.