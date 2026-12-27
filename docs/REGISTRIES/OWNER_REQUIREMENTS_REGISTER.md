# Owner Requirements Register
Capture time: 2026-12-24T16:55:02+05:30 (Asia/Kolkata). Some original chat timestamps cannot be recovered; this timestamp is not their original creation time. All statuses PLANNED.

| ID | Requirement | Verification |
|---|---|---|
| JREQ-001 | JARVIS independent; no imported project data | Scope and diff audit |
| JREQ-002 | Existing repos untouched | Only JARVIS repo modified |
| JREQ-003 | Android first, Windows later | Android baseline approved |
| JREQ-004 | No external hosted AI inference API | Offline/network inspection |
| JREQ-005 | Own AI orchestration/agent architecture | New implementation |
| JREQ-006 | Locked-screen capability | Real device, no lock bypass |
| JREQ-007 | Minimized/background operation | Lifecycle/FGS/OEM tests |
| JREQ-008 | Every feature truly works | Button-to-implementation trace |
| JREQ-009 | Permission Center | Explain/request/recheck/deny fallback |
| JREQ-010 | Read permitted notifications | User-enabled notification access |
| JREQ-011 | Notification actions | Only exposed open/dismiss/reply actions |
| JREQ-012 | Outgoing proactive notifications | Meaningful alerts, quiet hours, dedupe |
| JREQ-013 | Hindi speech recognition/understanding | Device test |
| JREQ-014 | English speech recognition/understanding | Indian-accent test |
| JREQ-015 | Hinglish/code-switch recognition | Roman/Devanagari mixed test |
| JREQ-016 | Hindi/English/Hinglish speech output | Natural TTS test |
| JREQ-017 | Language auto-detection/context switching | Mixed-dialogue test |
| JREQ-018 | Offline AI and voice | Network-blocked no-fallback test |
| JREQ-019 | Aggressive power saving | Idle/active power metrics |
| JREQ-020 | Five power modes | Deep Sleep/Watch/Active/Task/Recovery |
| JREQ-021 | 22 Agents; A-01 Mobius | Agent registry and tests |
| JREQ-022 | Complete research archive | Query/source/tool/findings |
| JREQ-023 | Research every tool/dependency | Version/license/privacy/compatibility |
| JREQ-024 | Initial model baseline | Explicit empty or verified models |
| JREQ-025 | All model versions and changes | Hash/license/size/date/tests |
| JREQ-026 | Audit every tiny change | Per-file before/after |
| JREQ-027 | Update plans continuously | Plan/registry/changelog/audit/test |
| JREQ-028 | Exact dates and times | Real Asia/Kolkata timestamp |
| JREQ-029 | Self-diagnostics | Component/engine/service health |
| JREQ-030 | Controlled self-repair | Isolated branch, tests, rollback |
| JREQ-031 | Push tested fixes to own repo | Branch/commit/PR |
| JREQ-032 | Safe own-repo fetch/pull | Preview/conflict/no destructive reset |
| JREQ-033 | Intelligent reboot | Snapshot/check/recover/verify |
| JREQ-034 | Reboot must not wipe or mass-update | No implicit reset/reinstall/update |
| JREQ-035 | Full system trees | Pages/nav/buttons/UI/agents/files/services/data/tests |
| JREQ-036 | Restrained Liquid Glass UI | Readable/accessibility verified |
| JREQ-037 | No futuristic UI | No neon/HUD/sci-fi/holograms |
| JREQ-038 | Preserve workflows | Before/after workflow regression |
| JREQ-039 | No known Critical/High bugs at release | Release quality gate |
| JREQ-040 | Complete history from scratch | Baseline/source/worklog/audit |
| JREQ-041 | Read/action on incoming notifications | Permission and source-app support |
| JREQ-042 | Smart sleep/wake | Event-driven and power measured |
| JREQ-043 | JARVIS sends useful notifications | Delivery/action tests |
| JREQ-044 | Natural multilingual speaking | Hindi/English/Hinglish TTS |
| JREQ-045 | Intelligent reboot and recovery | Checkpoint/restore/tests |
| JREQ-046 | Self-repair and own Git sync | Controlled branches and tests |
| JREQ-047 | Inspect all trees before UI design | Owner screen-by-screen review |
| JREQ-048 | Research sites/source/tools counted | Source catalog and session log |
| JREQ-049 | No secrets/private biometric data in public repo | Secret scan/privacy review |
| JREQ-050 | Complete traceability from beginning | Requirement→research→source→decision→file→test→commit |

| JREQ-051 | A-07 Coding / Development agent: explain, generate, refactor, debug, test and review code across extensible programming-language packs; use safe isolated authoring/build/lint/test workflows and retain only verified, auditable, version-scoped coding lessons. No unreviewed model-weight updates, self-modifying executable code or cross-repository learning/import. | Language-pack registry/contract, sandbox policy, reproducible build/test evidence, reviewed learning records and regression tests |

| JREQ-052 | Extensible catalog covering programming, scripting, markup, query, config and build DSLs | Catalog, pack IDs and extension workflow |
| JREQ-053 | Every language pack has a complete versioned manifest and tool/license provenance | Pack template completeness and source/license review |
| JREQ-054 | Detect project language, version, dialect, framework and build system | Mixed-language project fixture tests |
| JREQ-055 | Use approved parsers/LSP/toolchains/formatters/linters/tests/debuggers in a sandbox | Exact toolchain commands and reproducible results |
| JREQ-056 | Tutor mode explains and teaches code in Hindi, English and Hinglish | Lesson correctness and owner feedback |
| JREQ-057 | Structured beginner-to-advanced curriculum and exercises | Curriculum completion and exercise test suite |
| JREQ-058 | Coding experience grows only through verified task evidence | Per-language/version ledger and repeatable checks |
| JREQ-059 | Store only approved/licensed/redacted learning; no automatic training on private code | Memory provenance, consent, export/delete and privacy tests |
| JREQ-060 | Use a local code-capable model; no hosted inference or silent cloud fallback | Model provenance and network-blocked tests |
| JREQ-061 | Run code in least-privilege isolated sandbox with resource/time/path/network caps | Sandbox escape, quota and network-denial tests |
| JREQ-062 | Keep all other MARK repositories untouched | Repository scope and Git diff audit |
| JREQ-063 | Maintain exact language/tool/grammar/rule/model source, version, license and checksum records | Reproducible pack provenance and license checks |
| JREQ-064 | Report language/tool support with evidence-backed L0–L5 levels; no universal mastery claim | Version-scoped capability level and verification history |

| JREQ-065 | Build MARK 37 as a native Android app using Google AI Studio Build mode for Kotlin/Jetpack Compose generation, with phased GitHub branch delivery, local-first/no-hosted-inference runtime, OS-compliant permissions and evidence-based release gates. | Reviewed AI Studio source changes, clean Android build, lint/unit/UI/integration tests, network-block test, physical-device evidence, full diff/registry/log audit and owner release approval |


| JREQ-066 | Keep JARVIS compatible across a broad range of Android releases and OEMs, with POCO M6 5G (India) as the first physical-device priority; detect OS/API, ABI, RAM, storage, accelerator/model support, permissions and OEM background capabilities at runtime; provide feature-level fallbacks; never claim untested compatibility or silently fall back to hosted AI. | API version matrix, POCO audit, API emulator tests, POCO physical-device results, multi-OEM regression and network-blocked local-AI tests |


| JREQ-067 | Build a native Android Coding Studio with a complete, extensible and evidence-backed tool/language-pack system: editor, project workspace, parser/LSP, formatter/linter/type checker, compiler/interpreter, tests/debugging, local tutor/agent, package and license management, versioned toolchain manifests, safe execution broker and per-language capability states. Prioritize a packaged Python runtime on POCO M6 5G, while mapping all catalog languages to realistic phone/build-host/source-only modes. No arbitrary shell, app-permission leakage, runtime executable downloads, hosted code inference or unreviewed package installation. | Reviewed feature-to-tool map, language/toolchain matrix, pack manifest per language, Python build+APK packaging, exact ABI/API compatibility, isolated-process adversarial tests, SBOM/license/secret scans, offline network-block test, POCO metrics, L0–L5 evidence and owner acceptance |


| JREQ-068 | Deliver the complete JARVIS product in exactly three top-level phases only: (1) Python Mind + Local AI Engine, (2) Native Android + SD-Card Portability + Voice/Device Identity, (3) Full Integration + Cross-Device Verification + Release. Existing milestone labels are sub-work items, not extra phases. | Three-phase master plan, phase mapping and release audit show exactly three phases and no hidden fourth phase |
| JREQ-069 | Implement the project-owned AI Mind/orchestrator in Python, distinct from foundation-model weights, local inference runtime and Kotlin Android host. | Python package, typed contracts, model adapter, tool policy and test evidence |
| JREQ-070 | Keep production inference local/on-device with runtime/model adapters; evaluate candidates and do not use hosted inference or silent fallback. | Network-blocked inference tests, model/runtime provenance and physical device benchmark |
| JREQ-071 | Use SD card as portable durable data home for approved models, memory snapshots/journal, device/voice profiles, logs and APK copy; preserve scope regardless of unknown capacity. | SAF/card audit, checksum/journal/restore/ejection tests, measured size budget and no silent scope deletion |
| JREQ-072 | Keep a real signed APK copy in JARVIS release artifacts and on SD; install each phone through Android's system package installer and verify version/signature/hash. | Reproducible APK build, release metadata, checksum match and per-device installation test |
| JREQ-073 | Recognize JARVIS installations using a random app-generated UUID and Keystore-scoped public-key fingerprint; never depend on IMEI, serial or other non-resettable hardware IDs. | UUID lifecycle, Keystore, cross-device registry and source-scan evidence |
| JREQ-074 | Allow a one-time owner voice enrollment, save an encrypted speaker profile and reuse it without repetitive normal-use voice tests; voice is not sole authentication. | Consent/enrollment, encrypted template, no-raw-audio default, normal-use test and manual fallback |
| JREQ-075 | Preserve the owner-supplied voice asset and two requested Hugging Face TTS voice slots; do not invent or replace assets until exact model IDs, URLs, licenses, hashes and device fit are verified. | Asset intake register, provenance/license checks, artifact hashes and offline Android audio tests |
| JREQ-076 | Let JARVIS improve through user-approved persistent memory and verified experience records; no automatic private-data model-weight training or uncontrolled self-modification. | Memory provenance/consent, correction/deletion tests, verified-learning ledger and separate LoRA approval gate |
| JREQ-077 | Require at least 50 distinct acceptance tests in each of exactly three phases and at least 50 repeat/stress cycles for critical deterministic flows where practical. | Phase 1/2/3 test reports with commands, environment, outcome and evidence; no unrun test marked PASS |
| JREQ-078 | Validate on the owner's 4 GB MediaTek-class phone with exact SoC/API/ABI/RAM/storage audit and broad capability-based Android/OEM compatibility; do not finalize model/card size from guesses. | Physical device audit, CPU/GPU/NPU capability tests, RAM/storage/thermal/battery measurements and compatibility matrix |


| JREQ-079 | Use the exact owner-selected ASSET-007 recording as the only default Main Assistant TTS voice reference across Hindi, English and Hinglish. Never silently substitute Android system TTS, hosted TTS or ASSET-008/009. If the ASSET-007 local synthesis backend is unavailable, report BLOCKED/UNAVAILABLE. | Backend identity guard; fallback-disabled tests; verified asset hash; local/offline Hindi/English/Hinglish synthesis and target-device tests; speaker permission/rights confirmation before cloning |
| JREQ-080 | Provide a reusable, language-neutral AI Voice Kit so compatible AI applications can pass generated text to a pluggable ASSET-007 local TTS provider through Python/Kotlin SDKs or the equivalent provider contract. Preserve exact identity, offline-only policy, explicit speaker-rights verification, bounded requests, lifecycle and fail-closed unavailable behavior. | Python/Kotlin contract tests; provider identity/offline/rights gates; valid WAV output; host integration tests; real ASSET-007 synthesis and target-device verification before READY |


| JREQ-081 | Provide a Termux-inspired, JARVIS-owned developer environment within native Code Studio: persistent scoped workspace, terminal-like typed/allowlisted commands, and safe Git status/branch/diff/stage/commit/fetch/pull/push/PR workflows for the JARVIS repository only. Require Git-only network policy, protected short-lived authentication, preflight/diff/test/owner approval, conflict-safe pull and isolated bounded workers. No unrestricted shell, root, package-manager/runtime downloads, Vault/credential access or cross-MARK repository access. | Terminal grammar and path/symlink adversarial tests; app-private worktree integrity; exact Git engine/version/license/API/ABI/SBOM; GitHub App permission/token lifecycle review; fetch/pull conflict fixtures; approved feature-branch push and PR SHA verification; secret/network scans; POCO M6 5G/API/OEM resource tests; owner acceptance |




| JREQ-082 | Build a JARVIS-owned Hindi-first compact TTS model from random initialization using the published sanoTTS-style phoneme → duration → acoustic → lightweight noise-conditioned neural decoder architecture, trained only for the owner-selected ASSET-007 voice. Preserve the fixed voice identity; do not import another speaker's weights/decoder or use system, Piper, alternate-asset or hosted fallback. Keep all private voice data and checkpoints outside Git. Expand to English/Hinglish only after separate data and quality gates. | Model source and ASSET-007-only manifest; Hindi G2P/aligner; private corpus provenance and checksums; scratch training evidence; unseen-text WER/CER; phoneme/prosody diagnostics; private A/B speaker-similarity sign-off; offline CPU/Android/POCO tests; license/SBOM and resource report |

## Verification Note — Temporary Testing Release (2026-12-26)
- Owner-approved temporary default testing voice `MITHI-TINY-SATVIK` (`Oomni/mithi-tiny@b56ed156`, `Apache-2.0`, ORT Android `1.32.0` CPU) implemented for `JREQ-016` / `JREQ-044` / `JREQ-072` / `JREQ-080` in `releases/android/JARVIS-MITHI-TINY-SATVIK-DEBUG.apk` (`35/35` JVM/Robolectric unit tests PASS). `JREQ-079` (`ASSET-007`) and `JREQ-082` remain separately preserved and isolated; POCO M6 5G hardware checks remain `NOT RUN`.

