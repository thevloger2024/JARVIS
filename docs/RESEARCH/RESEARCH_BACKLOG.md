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
