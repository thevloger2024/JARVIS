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
│   ├── TREES/                     # 25 subsystem trees + index + crosswalk + combined specification
│   ├── CODING/                    # A-07 language-pack and verified-learning plan
│   ├── TREES/                     # 27 trees + crosswalk + combined specification
│   ├── CODING/                    # A-07 plan, language catalog, pack and experience templates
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
