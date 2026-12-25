# Research Backlog
Status: OPEN; priority Android-first.

| ID | Question / task | Why required | Exit evidence |
|---|---|---|---|
| RQ-001 | Re-audit actual target phone model, Android version, RAM, storage, ABI, CPU/GPU/NPU, sensors and OEM battery policy | Historical vivo T1x facts are unverified for current test device | Dated device report with commands/screenshots and owner confirmation |
| RQ-002 | Select minimum Android SDK / target SDK / build tools | No Android app skeleton exists | Version-pinned build environment and successful clean build |
| RQ-003 | Benchmark local Hindi/English/Hinglish ASR candidates | Quality/latency/battery may vary by device | Reproducible offline tests and license review |
| RQ-004 | Evaluate local TTS voices for Hindi/English/Hinglish | Natural speech, storage and CPU constraints | Device audio sample tests and notices |
| RQ-005 | Evaluate low-power wake-word feasibility | Continuous mic could drain battery | Hardware-specific power benchmark and opt-in plan |
| RQ-006 | Finalize local data store/encryption/backup/deletion | Owner content is private | Schema, threat model and migration/restore tests |
| RQ-007 | Validate Android background/FGS/Doze/OEM limits | Avoid unsupported promises | Official-source matrix plus real-device lifecycle evidence |
| RQ-008 | Review notification listener and supported actions | Special access and source-app variability | Permission/revocation and action behavior tests |
| RQ-009 | Research security, vault and credential storage | High-risk sensitive subsystem | Threat model, API and crypto review |
| RQ-010 | Define offline web research/Mobius network policy | Research needs online sources without cloud inference | Explicit host/data policy and offline behavior |
| RQ-011 | Choose CI, documentation validation, SBOM and secret scanning | Repeatable quality gates | Pinned tools, workflow and evidence |
| RQ-012 | Review Android app distribution and permission policy | Avoid incompatible distribution model | Policy decision with source references |

| RQ-013 | Research and benchmark a suitable offline code-capable model for Android-first JARVIS | Coding quality and resource footprint depend on model/runtime/device | Exact model card, license, quantization, offline tests, memory/latency/battery benchmark and owner approval |
| RQ-014 | Design a least-privilege Android code execution sandbox | Arbitrary code must not reach owner files, credentials or unrestricted network | Threat model, sandbox prototype, escape/quota/network-denial tests |
| RQ-015 | Evaluate exact P0 language toolchains (Kotlin, Java, Python, JS/TS, HTML/CSS, SQL, shell/config) | Catalog entries alone cannot compile/test code | Version-pinned compiler/formatter/linter/test matrix, source/license and resource evidence |
| RQ-016 | Evaluate LSP, Tree-sitter, language detection and static analysis for P0 packs | Tools have different language coverage and capabilities | Per-language adapters, licenses, versions and measured functionality |
| RQ-017 | Define local coding-experience memory, retention and evaluation corpus | Experience growth must be evidence-based and privacy-safe | Data schema, consent/retention policy, held-out tests, export/delete and no-auto-training verification

| RQ-018 | Prove llama.cpp Android native build at the existing API 24 floor and pin CMake/NDK/source revision | The official example uses android-28; blindly raising app minSdk may break the compatibility target | Reproducible API-24 build or explicit feature-level API decision, exact native artifact, ABI and license evidence |
| RQ-019 | Prove Chaquopy 17.2 packaging of brain/jarvis_brain with current AGP/Kotlin/Gradle and required ABIs | Published version range looks compatible, but JARVIS has no plugin/sourceSets integration or Android build result | Clean Gradle build, Python import/Brain tests on emulator, ABI and cancellation/bridge evidence |
| RQ-020 | Pin and evaluate an owner-approved GGUF test model | Model-card size is not a physical-device RAM or quality benchmark | Exact immutable repo revision/file, SHA-256, license/notice check, owner approval, offline smoke test and physical RAM/thermal measurements |


## RQ-018 status checkpoint — 2026-12-25

- State: IN_PROGRESS.
- Completed setup: immutable llama.cpp source commit, NDK r30, CMake 3.22.1 and CPU-only flags recorded; isolated API24 arm64 JNI CMake recipe and CI workflow added.
- Remaining exit evidence: CI configure/build/ELF64 AArch64 pass, complete transitive notices/SBOM, and subsequent physical-device/runtime tests. No pass claimed yet.


## RQ-018 status checkpoint — 2026-12-25

- State: IN_PROGRESS.
- Completed setup: immutable llama.cpp source commit, NDK r30, CMake 3.22.1 and CPU-only flags recorded; isolated API24 arm64 CMake/JNI build recipe and CI workflow added.
- Remaining exit evidence: CI configure/build/ELF64 AArch64 pass, complete transitive notices/SBOM, and subsequent physical-device/runtime tests. No pass claimed yet.


## RQ-018 checkpoint — successful isolated native build (2026-12-25)

- CI run 51749129194: **SUCCESS**. Pinned llama.cpp and JNI probe configured and compiled/linked for Android API24 / arm64-v8a.
- ELF64 / AArch64 readelf verification passed. Temporary output SHA-256: 9625b60ac237e9299bf2ceebdc3df19500aecd77861f37bfee4703a16e1f5386.
- RQ-018 remains OPEN / IN PROGRESS until transitive license/SBOM review and the later device/runtime verification are addressed. This build result alone does not approve production selection.



### RQ-019 — Developer Environment / Git engine selection (OPEN)

- Compare a pinned JGit version with a reproducible native Git build on Android API24+ / actual POCO M6 5G ABI.
- Record exact license/NOTICE/transitive SBOM, APK size, startup, status/diff time, object integrity, SSH/HTTPS, push pack size, memory/CPU/thermal/battery and repository-size limits.
- Validate GitHub App narrow repository permissions, short-lived token expiry/refresh/revocation and Git-only network policy.
- Threat-test typed command parsing, workspace boundaries, isolated worker and secret redaction before enabling any command execution or remote write.
- Owner approval and INTERNET manifest review required before implementation can enable remote sync. No dependency is approved by this backlog entry.
