# Test Tree
Status: PARTIAL — native Android JVM/Robolectric test sources exist. Hosted CI execution and physical-device validation are separate gates; a documentation-only review is not an app test.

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


## Android Coding Studio / language toolchain tests — PLANNED (JREQ-067)

- Pack schema: reject missing version, source, license, hash, ABI, API, execution model or capability flags.
- Pack integrity: tampered manifest, checksum mismatch, unsigned/unknown toolchain and rollback tests.
- Feature binding: every editor/catalog/run/install control maps to a real service and stable action ID; unavailable capabilities stay disabled.
- Python: clean Gradle build, packaged interpreter, standard-library version/platform probe, repeated start/stop, timeout, cancel, output cap, temp cleanup and POCO APK-size/RAM/thermal/battery evidence.
- ABI/API: POCO actual ABI and API audit; emulator x86_64 separately; run minSdk/API matrix and fail closed on unsupported ABI.
- Sandbox: isolated-process proof; path traversal, symlink, environment, secret/Vault isolation, permission checks, network denial, native library loading, process kill, memory/CPU/time/disk quotas and output truncation.
- JavaScript: QuickJS ES version corpus, host-bridge denial, memory/time limits and ABI-specific build proof.
- TypeScript: transpiler plus JS runtime, exact TS version, diagnostics and execution corpus.
- SQL: disposable database only; production Room/SQLite path access denied; query time/row/output limits; rollback.
- Native C/C++: build-host NDK/CMake tests for JARVIS-owned JNI libraries; no arbitrary runtime .so loading.
- Other language families: tests scoped to the exact advertised capability (source-only, parse, format, build-host or runtime); never infer execution from syntax highlighting.
- Package safety: no app-side pip/npm/cargo or arbitrary executable downloads; SBOM/license/CVE and lockfile checks.
- Offline: block network and prove no hosted model/runtime/package fallback.
- POCO: exact SKU, RAM/storage, OS/HyperOS, API, ABI, cold/warm latency, peak RAM, disk, thermal and battery.
- Learning: no skill level increase unless exact test and review evidence exists; no cross-language/version transfer.

Every result records pack ID, language/version, tool versions, device/API/ABI, exact command, exit code, evidence URI, timestamp and NOT RUN/BLOCKED/FAIL/PASS state.


## Developer Environment and Git workflow tests — JREQ-081 (all NOT RUN)

Use the canonical 36-case inventory in [the Developer Environment + Git plan](../CODING/TERMUX_STYLE_DEVELOPER_ENVIRONMENT_AND_GIT_PLAN.md). Minimum test domains:
- Command parsing: unknown command, separator/pipeline/redirection/substitution rejection, malformed args, path traversal, symlink escape, bounded depth/output and cancellation.
- Workspace: app-private persistence, file/index/object integrity, SAF import/export, revoked/moved/deleted URI handling and no cross-app access.
- Git local: known fixtures for status/log/diff/branch/stage/commit; commit only selected paths; no secret staging; exact SHA and recovery.
- Git remote: unknown remote rejection, fetch non-destructive behavior, dirty-tree pull block, fast-forward-only, divergence/conflict preview, token expiry/revoke, TLS/SSH checks, approved branch push and PR SHA verification.
- Isolation: no access to Vault/credentials/other MARK repos; source-code worker receives no Git token; network deny except explicitly approved Git adapter; resource caps and process-death recovery.
- Device: POCO M6 5G plus API/OEM matrix, repository-size latency, RAM/storage/thermal/battery and offline behavior.

A documentation update is not evidence that any test passed. All new tests remain NOT RUN.


## Robolectric / Android API 36 hosted test runtime — 2026-12-27

- The app uses Robolectric 4.16.1 and Android API 36 in its JVM/Robolectric suite.
- Robolectric's API 36 test SDK requires a Java 21 runtime. The GitHub Actions Gradle process must therefore run on JDK 21; this does not require changing the app's Java 17 source/target compatibility.
- CI must execute `:app:testDebugUnitTest` and `:app:assembleDebug` successfully before the APK verification and artifact-upload steps can run.
- Current hosted evidence: run `52072200067` failed during Robolectric test-class initialization on JDK 17. The JDK 21 workflow correction is pending a fresh run. The APK artifact is NOT AVAILABLE until a successful run is verified.
