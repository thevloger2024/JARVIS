# Proposed Android Source / File Tree
Status: PROPOSED — no application source tree currently exists. Package ID, language/plugin versions and module boundaries are NOT SELECTED.

~~~text
JARVIS/
├── .github/
│   ├── ISSUE_TEMPLATE/
│   ├── PULL_REQUEST_TEMPLATE.md
│   └── workflows/                 # only verified project-owned CI
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── kotlin/<approved-package>/
│       │   │   ├── MainActivity.kt
│       │   │   ├── JarvisApplication.kt
│       │   │   ├── navigation/
│       │   │   ├── ui/{theme,components,screens,state}/
│       │   │   ├── core/{lifecycle,orchestrator,permissions,power,diagnostics}/
│       │   │   ├── domain/{model,usecase,repository,policy}/
│       │   │   ├── data/{database,datastore,local,audit,backup}/
│       │   │   ├── ai/{runtime,models,inference,memory,language}/
│       │   │   ├── voice/{audio,wakeword,asr,tts,language}/
│       │   │   ├── agents/{manager,contracts,specialists}/
│       │   │   ├── notifications/
│       │   │   ├── tasks/
│       │   │   ├── device/
│       │   │   ├── location/
│       │   │   ├── vault/
│       │   │   ├── recovery/
│       │   │   ├── selfrepair/
│       │   │   ├── repository/
│       │   │   └── observability/
│       │   └── res/
│       ├── test/                  # local JVM unit tests
│       └── androidTest/           # instrumented tests
├── build-logic/                   # only if justified by actual build
├── gradle/                        # wrapper and version catalog
├── tools/
│   ├── model-manifest-validation/
│   ├── documentation-validation/
│   ├── privacy-secret-checks/
│   └── release-checks/
├── models/
│   ├── MODEL_MANIFEST.md
│   └── checksums/                 # weights outside Git unless approved
├── docs/                          # governed project documentation
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── gradle/libs.versions.toml      # only after versions are selected
└── README.md
~~~

Names are architectural placeholders, not approved package/module choices. Do not create empty directories or scaffold modules merely to make this diagram look complete. First complete device/build-toolchain research and obtain owner review. Large model files must have license, owner approval, checksum, storage plan and artifact-hosting decision.
