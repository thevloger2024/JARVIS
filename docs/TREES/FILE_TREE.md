# Proposed Android Source / Repository File Tree
Status: PROPOSED — no Android application source tree, package ID, build system or module boundary has been created/approved.
This is a logical target layout, not a request to create empty directories.

```text
JARVIS/
├── .github/
│   ├── ISSUE_TEMPLATE/
│   ├── PULL_REQUEST_TEMPLATE.md
│   └── workflows/                 # JARVIS-owned verified CI only
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── kotlin/<approved-package>/
│       │   │   ├── MainActivity.kt
│       │   │   ├── JarvisApplication.kt
│       │   │   ├── navigation/
│       │   │   ├── ui/{theme,components,screens,state,accessibility}/
│       │   │   ├── core/{lifecycle,orchestrator,policy,approval,permissions}/
│       │   │   ├── domain/{model,usecase,repository,contract,state}/
│       │   │   ├── data/{database,datastore,files,backup,migrations}/
│       │   │   ├── security/{identity,authorization,keystore,vault,redaction}/
│       │   │   ├── ai/{runtime,models,inference,scheduler,language}/
│       │   │   ├── voice/{audio,focus,vad,wakeword,asr,tts,normalization}/
│       │   │   ├── agents/{manager,contracts,supervisors,specialists}/
│       │   │   ├── tasks/{planner,scheduler,execution,checkpoint}/
│       │   │   ├── tools/{registry,policy,adapters,mcp,web,git}/
│       │   │   ├── memory/{ingestion,index,retrieval,retention}/
│       │   │   ├── notifications/{incoming,outgoing,rules,privacy}/
│       │   │   ├── device/{health,capabilities,camera,media,contacts,calls,messages}/
│       │   │   ├── location/{provider,geofence,routing}/
│       │   │   ├── power/{governor,modes,telemetry}/
│       │   │   ├── recovery/{diagnostics,checkpoint,restore}/
│       │   │   ├── selfrepair/{sandbox,patch,verification}/
│       │   │   ├── repository/{git,preflight,changes,approval}/
│       │   │   └── observability/{events,logs,metrics,errors,audit}/
│       │   └── res/{drawable, mipmap, values, values-hi, xml}/
│       ├── test/                  # local JVM unit tests
│       └── androidTest/           # instrumented / UI / device tests
├── build-logic/                   # only if justified by selected build system
├── gradle/                        # wrapper and pinned version catalog
├── tools/
│   ├── documentation-validation/
│   ├── model-manifest-validation/
│   ├── privacy-secret-checks/
│   ├── dependency-sbom-license/
│   └── release-checks/
├── models/
│   ├── MODEL_MANIFEST.md
│   └── checksums/                 # large weights outside Git unless approved
├── docs/
│   ├── TREES/                     # 30 dedicated subsystem trees + index + crosswalk + combined specification
│   ├── CODING/                    # A-07 coding plan, language catalog and experience templates
│   ├── ANDROID/                   # Device audit, permission/lifecycle plans and Google AI Studio app plan/prompt/acceptance matrix
│   ├── ANDROID/ DATA/ SECURITY/ VOICE/ POWER/ RECOVERY/
│   ├── NOTIFICATIONS/ SELF_REPAIR/ TESTING/ RELEASES/
│   ├── RESEARCH/ REGISTRIES/ LOGS/ REPOSITORY/
│   ├── MASTER_PLAN.md
│   ├── REQUIREMENTS.md
│   ├── ARCHITECTURE.md
│   └── INDEX.md
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
└── README.md
```

## File/module rules
- Package ID, Kotlin/Java, UI toolkit, Gradle/AGP/SDK versions and module split remain TBD until toolchain/device research and owner review.
- Proposed names do not authorize empty directories, dependency installs or framework decisions.
- UI, domain, data and platform adapters must not bypass policy, permissions or security boundaries.
- Model weights, private voice samples, Vault content, credentials and tokens do not belong in ordinary Git.
- Keep unit, instrumented, integration, documentation and release validation separate.
- Windows companion source is a later, separately planned platform tree after Android acceptance; no Windows implementation is implied here.
Related: [Architecture](../ARCHITECTURE.md), [Build/release tree](BUILD_RELEASE_DELIVERY_TREE.md), [Governance/isolation tree](PROJECT_GOVERNANCE_ISOLATION_TREE.md).


## Toolchain bundle source layout (metadata and fixtures only)

~~~text
toolchains/
├── README.md
├── catalog/
│   └── language-packs.json
└── python/
    ├── README.md
    ├── pack.json
    ├── chaquopy-app-module.gradle.kts
    ├── requirements-android.lock
    ├── src/main/python/jarvis_python_probe.py
    └── tests/test_python_probe.py

docs/CODING/
├── ANDROID_RUNTIME_AND_LANGUAGE_PACK_IMPLEMENTATION_PLAN.md
├── ANDROID_LANGUAGE_TOOLCHAIN_BUNDLE_MATRIX.md
├── TOOL_AND_FEATURE_IMPLEMENTATION_MAP.md
├── PYTHON_ANDROID_RUNTIME_INTEGRATION.md
└── NATIVE_ANDROID_CODE_STUDIO_IMPLEMENTATION_SPEC.md

docs/TREES/
└── CODING_EXECUTION_RUNTIME_TREE.md
~~~

These paths store source metadata, recipes and fixtures only. No interpreter/compiler binaries, SDK installations, model weights, wheels or generated APKs are committed by the plan.


## Dedicated Python Mind source root — canonical placement (JREQ-069)

The project-owned JARVIS AI brain source must live at this repository path:

- `brain/pyproject.toml`
- `brain/README.md`
- `brain/jarvis_brain/__init__.py`
- `brain/jarvis_brain/input/` — typed request parsing and normalization
- `brain/jarvis_brain/language/` — Hindi / English / Hinglish routing
- `brain/jarvis_brain/context/` — bounded conversation/context assembly
- `brain/jarvis_brain/planning/` — intent, task graphs, checkpoints and cancellation
- `brain/jarvis_brain/policy/` — permissions, approvals and risk boundaries
- `brain/jarvis_brain/models/` — runtime-neutral model interfaces and manifest checks
- `brain/jarvis_brain/tools/` — typed tool contracts and broker client
- `brain/jarvis_brain/memory/` — source-linked memory and retrieval interfaces
- `brain/jarvis_brain/learning/` — verified experience ledger; no automatic weight training
- `brain/jarvis_brain/output/` — response validation and formatting
- `brain/jarvis_brain/diagnostics/` — health, error classes and recovery requests
- `brain/tests/unit/`, `brain/tests/contract/`, `brain/tests/integration/`

The Android host remains in `app/src/main/kotlin/<approved-package>/`. Its local inference adapter is in the app's `ai/runtime/` package and may use the approved native runtime after Phase 1 benchmarking. Python runtime packaging/bridge configuration is part of the app build and is not a separate standalone app.

**Important distinction:** `toolchains/python/` is the existing A-07 coding-language-pack / Python runtime candidate fixture. It is NOT the location of JARVIS's core Python brain. Model weights and large voice/model assets are not committed to Git; they are stored as licensed, verified portable assets on the owner-selected SD archive. Python brain source and tests remain in Git.

Phase 1 tests live under `brain/tests/`. Android tests live under `app/src/test/` and `app/src/androidTest/`. The 150 test IDs and acceptance cases remain in `docs/PHASES/THREE_PHASE_MASTER_PLAN.md`.

These are proposed locations, not a claim that the directories or source modules have already been created.


## Three-phase implementation work-package documents

Phase-specific engineering instructions live under `docs/PHASES/`:
- `PHASE_1_IMPLEMENTATION_WORK_PACKAGE.md` — Python Mind and local-engine boundaries.
- `PHASE_2_IMPLEMENTATION_WORK_PACKAGE.md` — native Android, SD portability, voice and device identity.
- `PHASE_3_IMPLEMENTATION_WORK_PACKAGE.md` — integration, cross-device verification and release.
- `THREE_PHASE_MASTER_PLAN.md` — canonical phase scope and 150 test IDs.

These are docs only; they do not authorize automatic code generation, dependency installation, model selection or phase advancement.

## First desktop ASSET-007 TTS prototype files (review branch)

    voice-kit/python/
    ├── .gitignore
    ├── jarvis_voice/demo.py
    ├── examples/hello_jarvis_indicf5.py
    ├── models/README.md
    ├── private_voice/README.md
    ├── output/README.md
    ├── scripts/
    │   ├── setup_indicf5_windows.ps1
    │   ├── download_indicf5_model.ps1
    │   ├── prepare_reference_audio.ps1
    │   └── run_asset007_tts.ps1
    └── tests/test_indicf5_demo.py

Model weights, decrypted reference audio, transcript, unlock keys and generated WAVs are ignored by Git and remain local/private.
