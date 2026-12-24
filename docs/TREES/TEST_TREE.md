# Test Tree
Status: PLANNED; no application test suite exists. A documentation-only review is not an app test.

~~~text
QUALITY / TEST SYSTEM
├── Documentation integrity
│   ├── Required files and links exist
│   ├── IDs/registries/tree links are consistent
│   └── PLANNED vs IMPLEMENTED vs TESTED vs VERIFIED truthful
├── Unit tests
│   ├── Intent, command parsing and language/code-switch detection
│   ├── Permission and capability policy
│   ├── Agent contracts, routing and timeouts
│   ├── Task state, cancellation and checkpoints
│   ├── Notification rules and privacy filters
│   ├── Power mode decisions and wake policy
│   ├── Model manifest, checksum and license metadata
│   └── Recovery decisions and audit writer
├── UI / accessibility tests
│   ├── Navigation and every visible action
│   ├── Loading, empty, error, offline, blocked and success states
│   ├── Hindi/English/Devanagari text layout
│   ├── TalkBack, focus order, touch targets and font scaling
│   └── Light/dark and reduced motion
├── Integration tests
│   ├── ASR → intent → policy → agent/tool → result → TTS
│   ├── Notification listener and exposed actions
│   ├── Model load/unload and memory pressure
│   ├── Background work lifecycle and cancellation
│   ├── Local storage, encryption and migrations
│   └── Git preflight, self-repair sandbox and rollback
├── Real-device tests
│   ├── Target Android version and OEM background behavior
│   ├── Open/minimized/background/screen-off/locked boundaries
│   ├── Process death, app/service restart and checkpoint restore
│   ├── Doze, Battery Saver, low RAM/storage and thermal conditions
│   └── Offline mode and measured battery drain
├── Language/audio tests
│   ├── Hindi and English; Roman and Devanagari Hinglish
│   ├── Sentence-level code-switching, names, dates and numbers
│   ├── Accent/noise, latency, interruption and pronunciation
│   └── Speech output intelligibility and audio focus
├── Security/privacy tests
│   ├── No secret/OTP/message content in logs
│   ├── No cloud AI inference or silent fallback
│   ├── Vault authentication and lock-screen privacy
│   ├── Minimum permission and revoke behavior
│   └── Token and repository security
└── Release gates
    ├── No unresolved Critical/High defects
    ├── Required CI and real-device tests pass
    ├── Battery/resource limits and licenses verified
    ├── Docs, audit, SBOM and rollback are current
    └── Owner acceptance and release approval
~~~

Each test needs stable ID, requirement, environment/device/build, exact command or manual steps, expected/actual result, evidence, timestamp, status and defect link. No PASS without evidence.


## Coding Agent / Language Pack test branch (PLANNED)

- Language detection: mixed-language repositories, misleading extensions, generated/vendor files, lockfiles and explicit user overrides.
- Version/dialect: project manifests vs file syntax, conflicting versions, unavailable toolchain and unsupported feature detection.
- Pack integrity: source URL, exact release, checksum, code/grammar/rule/model licenses, dependencies, update and rollback.
- Parser/LSP: syntax errors, incomplete files, symbol/reference navigation and malformed protocol responses.
- Toolchain: compile success/failure, formatter/linter/type-check, package manager, offline execution and reproducible command logs.
- Sandbox: path escape, symlink traversal, command allowlist, network denial, timeout, memory/CPU/disk caps, process cleanup and secret isolation.
- Code changes: minimal diff, no unrelated files, generated file handling, regression and rollback.
- Learning: correct per-language/version profile, no proficiency increase without evidence, failed tests retained, no private-code training or cross-repository transfer.
- Tutor: Hindi/English/Hinglish explanation correctness, lesson progression, exercise feedback, accessible examples and source attribution.
- Android constraints: memory pressure, storage, thermal/battery impact, background stop and process-death recovery.

Every test record must include exact language/version, pack ID, toolchain, environment, command, exit code, evidence, timestamp and result. No PASS is claimed until the future implementation runs the test.

## Google AI Studio / Android build acceptance (PLANNED — JREQ-065)
- Confirm that Build mode generated a native Kotlin/Jetpack Compose Android app, not React, WebView or a website.
- Verify the active generation stage and stop at its defined phase boundary.
- Inspect all generated files, Gradle scripts, manifest permissions, SDK/tool versions, dependencies, service integrations and Firebase configuration.
- Reject Firebase AI Logic, Gemini inference endpoints, Firebase Auth/Firestore/Cloud Run, analytics or network telemetry for the baseline JARVIS app.
- Build exported/synced source independently; record exact Gradle wrapper command, JDK, SDK, Kotlin/AGP versions and output.
- Validate emulator UI separately from actual-device behavior. Do not infer target-device compatibility from browser emulator.
- Review GitHub branch and full diff before accepting AI Studio two-way sync. Verify the source branch is a JARVIS-only feature branch and never sync directly to main.
- Test ZIP export fallback with clean local Git status before applying files; preserve unknown local changes.
- Verify that AI Studio generation itself did not add an API key, OAuth client, google-services.json, hidden remote inference call or telemetry service.
- Mark NOT RUN when build/emulator/device tools are not used; a prompt or plan is never a test result.
