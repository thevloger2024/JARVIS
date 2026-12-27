# Android Application Implementation / Google AI Studio Delivery Tree

**Status:** Target architecture is PLANNED; a native Kotlin + Jetpack Compose source baseline exists. Feature readiness remains evidence-gated.  
**Parent plan:** [Google AI Studio Android App Master Plan](../ANDROID/GOOGLE_AI_STUDIO_ANDROID_APP_MASTER_PLAN.md).
**Companion blueprint:** [Android App Improvement Architecture & Agent Instructions](../ANDROID/ANDROID_APP_IMPROVEMENT_ARCHITECTURE_AND_AGENT_INSTRUCTIONS.md).  
**Owner requirement:** JREQ-065.

~~~text
MARK 37 — JARVIS ANDROID APP
├── 01. Product / UI
│   ├── First Run / language selection
│   ├── Home / Assistant / Agents / Tasks
│   ├── Notifications / Phone & Device
│   ├── Memory / Models / Voice / Power
│   ├── Diagnostics / Recovery / Repository
│   ├── Private Vault / Settings / Help
│   └── Code Studio / Tutor / Coding Experience (A-07)
├── 02. Native Android application
│   ├── Kotlin application entry and Compose theme
│   ├── Compose navigation and accessible components
│   ├── ViewModels and lifecycle-aware state
│   ├── Domain use cases and typed contracts
│   ├── Local data repositories and migrations
│   ├── Android permission/capability adapters
│   ├── Local AI/model/voice adapters
│   ├── Agent/task/notification/power services
│   ├── Security/Keystore/Vault boundaries
│   ├── Diagnostics/recovery/audit
│   └── Unit / androidTest / UI / integration test suites
├── 03. Local intelligence
│   ├── Model manifest and provenance
│   ├── Runtime capability and resource detection
│   ├── Local inference scheduler and adapters
│   ├── Hindi/English/Hinglish normalization
│   ├── ASR / VAD / TTS / optional wake-word adapter
│   └── Offline/no-cloud routing enforcement
├── 04. Google AI Studio development loop
│   ├── New App → Build an Android app option
│   ├── Copy master plan and phase prompt
│   ├── Generate only the active milestone
│   ├── Inspect Kotlin/Compose files and dependency changes
│   ├── Run browser Android emulator and screenshot review
│   ├── Optional physical-device install for testing
│   ├── GitHub two-way sync to JARVIS working branch
│   ├── ZIP export → Android Studio fallback
│   └── Build/lint/test/diff/PR and evidence review
├── 05. Repository and governance
│   ├── JARVIS-only branch / clean preflight
│   ├── Requirement → tree → source → implementation → test trace
│   ├── Documentation / registry / changelog / audit updates
│   ├── Secret / dependency / model / license review
│   └── Owner review before main merge or release
└── 06. Release delivery
    ├── Debug build and controlled test install
    ├── Internal testing only after release gates
    ├── Package identity and signing approval
    ├── SBOM / notices / model manifest
    ├── Reproducible build and rollback
    └── Owner-approved release
~~~

## Implementation boundary

- Google AI Studio is a development-time code-generation and build-preview service, not the shipped inference engine.
- No Firebase AI Logic, Gemini API, remote model, Firestore, Firebase Auth or automatic cloud fallback in the initial JARVIS product.
- No package ID, SDK/AGP/Gradle version or runtime is locked until toolchain/device research and owner review.
- A source tree, prompt, screenshot or emulator build is not evidence of a feature being verified on a physical device.
- Keep the detailed screen/action contracts in PAGE_TREE.md and BUTTON_ACTION_TREE.md; keep Android platform/permission constraints in ANDROID/ and PERMISSION_CAPABILITY_TREE.md.


## Android version/device compatibility subsystem (JREQ-066)

- API 21–37 matrix, future API preview/stable checks and version-specific behavior guards.
- POCO M6 5G India as first physical-device audit/validation target.
- Runtime capability checks for OS/API, ABI, RAM, storage, CPU/GPU/NPU, AICore/model support, permissions and OEM background behavior.
- Multi-OEM testing: AOSP/Pixel, Samsung, Xiaomi/POCO, vivo, OPPO/realme, Motorola, tablets and foldables.
- Link: [Android Version and POCO M6 5G Compatibility Matrix](../ANDROID/ANDROID_VERSION_AND_POCO_M6_5G_COMPATIBILITY_MATRIX.md).


## Android Coding Studio and language bundles (JREQ-067)

- Native Code Studio UI: project home, scoped file picker, editor, tabs, pack catalog, pack details, diagnostics, Run/Test Center, Tutor and SBOM/license screens.
- Language Pack Manager: versioned manifests and per-capability states; parser/LSP/formatter/linter/type-checker/build/test/debug/runtime adapters are distinct.
- Python: Chaquopy Gradle plugin + Python 3.13 candidate packaged at APK build time; source manifest, Gradle template, empty requirements lock, probe and test fixture in toolchains/python/.
- JavaScript: QuickJS runtime candidate, NDK/ABI/bridge security testing required; TypeScript adds a separate transpiler.
- SQL: disposable SQLite lab only, separate from JARVIS production data.
- C/C++: NDK/CMake build-host compilation of JARVIS-owned JNI libraries; not general phone compiler.
- Other languages: phone runtime vs build-host vs source-only status from the language/toolchain matrix.
- ToolPolicyBroker and isolated worker candidate: typed allowlist, explicit Run, network deny, quotas, cancellation, cleanup and audit.
- All bundles require exact source, version, license, checksum, API/ABI, resource profile, SBOM and regression evidence.
- See the dedicated [Coding Execution and Runtime Tree](CODING_EXECUTION_RUNTIME_TREE.md) and [Android runtime plan](../CODING/ANDROID_RUNTIME_AND_LANGUAGE_PACK_IMPLEMENTATION_PLAN.md).


## Android app improvement architecture companion — 2026-12-27

The companion blueprint documents incremental Compose/UI-state and ViewModel boundaries, the Android application/domain/platform/AI layers, capability reporting, privacy/security, lifecycle/power behavior, testing gates and mandatory contributor instructions. It is a proposed engineering guide, not proof that these improvements are implemented. The current native app baseline is tracked in the repository; source, tests and hardware readiness must be re-checked for each implementation task.
