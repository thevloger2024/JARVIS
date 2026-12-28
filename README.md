# MARK 37 — JARVIS

Repository: https://github.com/thevloger2024/JARVIS  
MARK: 37  
Priority: Native Android first; Windows later.  
Project state: NATIVE ANDROID BASELINE IMPLEMENTED (0 local LLM models installed; 0 code-execution runtimes installed).

## Native Android application

This repository now includes a native Kotlin + Jetpack Compose (Material 3) Android app (`app/`, `applicationId = com.aistudio.jarvis.m37kvr`, `minSdk = 24`, `compileSdk = 36`, `targetSdk = 36`) following the JARVIS planning baseline:
- **Offline-only manifest:** `android.permission.INTERNET` is intentionally omitted (no hosted AI inference, no Firebase, no telemetry, no silent cloud fallback).
- **Primary navigation:** Home, Assistant, Agents (22 specialists + 3 supervisory contracts), Activity (Tasks, Alerts, Audit trail), and More (Code Studio A-07, Phone & Device, Memory, Models, Voice, Power, Diagnostics, Repository Snapshot, Private Vault, Settings).
- **Local storage & security:** Local SQLite (`jarvis_local.db`), DataStore preferences, bundled 65-entry `language-packs.json`, and Android Keystore AES-256-GCM encryption for the Private Vault.
- **Restrained Liquid Glass UI:** Light & Dark mineral palettes with locally bundled `Plus Jakarta Sans`, `Noto Sans Devanagari`, and `JetBrains Mono` fonts.

## Original documentation baseline

JARVIS is an independent Android-first personal AI project. This repository retains the owner requirements, architecture, system/UI trees, Native Android implementation plan, coding-agent design, research, registries and operational governance. No installed local LLM, microphone background service, code-execution sandbox, self-repair or remote Git sync is claimed.

## Non-negotiable rules

- JARVIS remains independent. Never copy/import code, data, assets, models, credentials, workflows or history from another MARK project.
- Keep every other repository untouched.
- No hosted AI inference API and no silent cloud fallback.
- Google AI Studio is a development-time code-generation/build-preview tool, not the production JARVIS inference engine.
- No Firebase AI Logic, Gemini API calls, Firestore, Auth or cloud memory in the initial local-first Android baseline.
- Hindi, English and Hinglish input, understanding, context, text and speech.
- Background/lock-screen behavior only within Android/OEM limits and real user permissions.
- Power conservation is a top architecture priority.
- Restrained Liquid Glass surfaces only; no futuristic/sci-fi/cyberpunk/neon/HUD/hologram/glowing-orb/spaceship design.
- Every small change updates the relevant plan/registry, changelog, audit and test history.
- No fake buttons, fake statuses, invented research, unverified models or tests.

## Mandatory start route

1. [AI-agent instructions](AGENTS.md)
2. [Project rules](PROJECT_RULES.md)
3. [AI-agent start guide](docs/AI_AGENT_START_HERE.md)
4. [Documentation index](docs/INDEX.md)
5. [Master plan](docs/MASTER_PLAN.md)
6. [Requirements](docs/REQUIREMENTS.md)
7. [Architecture](docs/ARCHITECTURE.md)
8. [System tree index — 32 subsystem tree docs](docs/TREES/00_TREE_INDEX.md)
9. [Coverage matrix — JREQ-001 through JREQ-082](docs/TREES/SYSTEM_COVERAGE_MATRIX.md)

## Native Android implementation (Google AI Studio on hold)

- [Complete Android app master plan](docs/ANDROID/GOOGLE_AI_STUDIO_ANDROID_APP_MASTER_PLAN.md)
- [Google AI Studio prompt status — ON HOLD (18+ eligibility)](docs/ANDROID/GOOGLE_AI_STUDIO_MASTER_BUILD_PROMPT.md)
- [Phase and screen acceptance matrix](docs/ANDROID/ANDROID_IMPLEMENTATION_ACCEPTANCE_MATRIX.md)
- [Android implementation / AI Studio delivery tree](docs/TREES/ANDROID_IMPLEMENTATION_TREE.md)
- [Target-device audit](docs/ANDROID/DEVICE_AUDIT_TEMPLATE.md)
- [Android permission matrix](docs/ANDROID/PERMISSION_MATRIX.md)
- [Android lifecycle/background plan](docs/ANDROID/ANDROID_LIFECYCLE_AND_BACKGROUND_PLAN.md)
- [Android app improvement architecture and AI-agent instructions](docs/ANDROID/ANDROID_APP_IMPROVEMENT_ARCHITECTURE_AND_AGENT_INSTRUCTIONS.md)
- [Native Android Free Hindi Voice Integration Guide (Tool-Neutral, SRC-053 compliant)](docs/VOICE/NATIVE_ANDROID_FREE_HINDI_VOICE_INTEGRATION_GUIDE.md)

## Coding Studio, runtimes and language bundles

- [A-07 Coding Agent and Learning Plan](docs/CODING/CODING_AGENT_AND_LEARNING_PLAN.md)
- [Android Runtime and Language Pack Plan](docs/CODING/ANDROID_RUNTIME_AND_LANGUAGE_PACK_IMPLEMENTATION_PLAN.md)
- [65-language Toolchain Bundle Matrix](docs/CODING/ANDROID_LANGUAGE_TOOLCHAIN_BUNDLE_MATRIX.md)
- [Tool and Feature Implementation Map](docs/CODING/TOOL_AND_FEATURE_IMPLEMENTATION_MAP.md)
- [Python Android Runtime Integration](docs/CODING/PYTHON_ANDROID_RUNTIME_INTEGRATION.md)
- [Native Code Studio contract](docs/CODING/NATIVE_ANDROID_CODE_STUDIO_IMPLEMENTATION_SPEC.md)
- [Toolchain source bundles](toolchains/README.md)
- [Language Pack Catalog](docs/CODING/LANGUAGE_PACK_CATALOG.md)
- [Language Pack Specification Template](docs/CODING/LANGUAGE_PACK_SPEC_TEMPLATE.md)
- [Coding Experience Ledger Template](docs/CODING/CODING_EXPERIENCE_LEDGER_TEMPLATE.md)
- Coding subsystem trees: [A-07 Agent](docs/TREES/CODING_AGENT_TREE.md), [Language Packs](docs/TREES/CODING_LANGUAGE_PACK_TREE.md), [Experience and Tutor](docs/TREES/CODING_EXPERIENCE_TREE.md)
- [Combined A-07 coding overview](docs/TREES/CODING_AGENT_LANGUAGE_PACK_TREE.md)

## Core product and governance

- [Complete system/UI specification](docs/TREES/JARVIS_COMPLETE_SYSTEM_TREES_AND_UI_PLAN.md)
- [Page tree](docs/TREES/PAGE_TREE.md) · [Button/action tree](docs/TREES/BUTTON_ACTION_TREE.md)
- [Owner requirements](docs/REGISTRIES/OWNER_REQUIREMENTS_REGISTER.md)
- [Feature registry](docs/REGISTRIES/FEATURE_REGISTRY.md) · [Agent registry](docs/REGISTRIES/AGENT_REGISTRY.md)
- [AI model registry](docs/REGISTRIES/AI_MODEL_REGISTRY.md) · [Initial AI baseline](docs/REGISTRIES/INITIAL_AI_BASELINE.md)
- [Research source catalog](docs/RESEARCH/SOURCE_CATALOG.md) · [Research session log](docs/RESEARCH/RESEARCH_SESSION_LOG.md)
- [Testing strategy](docs/TESTING/TEST_STRATEGY.md) · [Release checklist](docs/RELEASES/RELEASE_CHECKLIST.md)
- [Operational logs](docs/LOGS/)

## Main Assistant Voice — ASSET-007

- [Main Assistant Voice Module](docs/VOICE/MAIN_ASSISTANT_VOICE_MODULE.md)
- [Reusable AI Voice Kit — Python/Kotlin SDK](voice-kit/README.md)
- The permanent owner-selected Main Assistant voice reference remains `ASSET-007`. The explicitly approved temporary debug/testing build uses Mithi Tiny v1 (Satvik) as a separate testing backend; it never replaces or impersonates `ASSET-007`.
- Generic Android system TTS, hosted TTS and alternate voice fallback are prohibited.
- The encrypted audio reference and private unlock key are supplied separately; the key must never enter Git.
- A dedicated `ASSET-007` synthesis backend is still not installed/verified. The separate Mithi Tiny temporary testing backend is integrated in the Android source; it must never be represented as `ASSET-007`.

## Current evidence limits

The current canonical owner register and coverage matrix contain 82 requirements (`JREQ-001`–`JREQ-082`). A native Android Kotlin/Compose app source and a temporary local Mithi Tiny testing TTS integration exist. The 35/35 JVM/Robolectric + ONNX CPU result is recorded in the testing log; a fresh GitHub Actions build/download artifact is pending. No local LLM is installed, the permanent `ASSET-007` synthesis backend is not verified, and physical POCO M6 5G playback/resource tests have not been run. Google AI Studio remains ON HOLD under SRC-053. Features remain PLANNED/BLOCKED until code and evidence establish a higher state.


## Exactly three development phases

The project has exactly three top-level phases and no fourth phase:
- [Three-Phase Master Plan](docs/PHASES/THREE_PHASE_MASTER_PLAN.md) — Python brain/engine, Android + SD portability/voice/device identity, integration/release and 150 planned tests.
- [On-Device AI / SD / Voice Research](docs/RESEARCH/ON_DEVICE_AI_ENGINE_SD_CARD_VOICE_RESEARCH.md)
- [AI Brain / Engine / SD Storage Tree](docs/TREES/AI_BRAIN_ENGINE_STORAGE_TREE.md)

SD-card capacity and the exact physical profile (handset/SKU, SoC, physical RAM, Android/API, ABI and available storage) remain unaudited. The owner-described 4 GB MediaTek-class phone and the repository's POCO M6 5G priority target must not be assumed to be identical until the device audit confirms the relationship. No feature/model scope is reduced based on assumptions. All 150 phase tests remain NOT RUN.


## Phase-by-phase implementation work packages

Each of the exactly three phases now has a dedicated tool-neutral engineering work package with scope, sequence, safety boundaries, acceptance gates and links to its canonical 50-test inventory:
- [Phase 1 — Python Mind + Local AI Engine](docs/PHASES/PHASE_1_IMPLEMENTATION_WORK_PACKAGE.md)
- [Phase 2 — Native Android + SD Card + Voice/Device Identity](docs/PHASES/PHASE_2_IMPLEMENTATION_WORK_PACKAGE.md)
- [Phase 3 — Full Integration + Cross-Device Verification + Release](docs/PHASES/PHASE_3_IMPLEMENTATION_WORK_PACKAGE.md)

These are not Google AI Studio prompts and do not change the ON HOLD decision under SRC-053. No code, model, APK or test implementation is implied.

---

## Phase 1 Python Mind Status Update — 2026-12-25 (UTC)

- **Scope:** Pure Python 3.11 stdlib brain contracts (`brain/jarvis_brain/`) and test suite (`brain/tests/`), leaving `app/` and `toolchains/python/` untouched.
- **Status:** `IMPLEMENTED` / `TESTED (contract scope only — 67/67 unittest PASS)`. **Phase 1 exit gate remains INCOMPLETE.**
- **Reading Coverage:** `126 / 126` baseline files `FULLY_READ` — see [`docs/PHASE_1/REPOSITORY_READING_LEDGER.md`](docs/PHASE_1/REPOSITORY_READING_LEDGER.md).
- **Evidence & Export:** [`docs/PHASE_1/PHASE_1_ARCHITECTURE_AND_AUDIT.md`](docs/PHASE_1/PHASE_1_ARCHITECTURE_AND_AUDIT.md) and [`docs/PHASE_1/GIT_EXPORT_AND_PR_CHECKLIST.md`](docs/PHASE_1/GIT_EXPORT_AND_PR_CHECKLIST.md) (`.git` absent in this workspace — Git branch/PR `BLOCKED`).
- **Still Open / BLOCKED:** Real local LLM weights, native runtime binding (`LiteRT-LM` / `llama.cpp`), physical 4 GB MediaTek / POCO M6 5G benchmarks, and GitHub PR review. Do not start Phase 2.


## Termux-inspired Developer Environment and Git

- [Developer Environment + Safe Git Plan](docs/CODING/TERMUX_STYLE_DEVELOPER_ENVIRONMENT_AND_GIT_PLAN.md)
- [Developer Environment / Git system tree](docs/TREES/DEVELOPER_ENVIRONMENT_GIT_TREE.md)
- New owner requirement: JREQ-081. This is a PLANNED design only. JARVIS does not yet contain an unrestricted terminal, embedded Termux distribution, installed Git runtime, GitHub credential flow or remote Git sync. Any later implementation must use typed allowlisted actions, an app-private worktree, the JARVIS-only remote, short-lived least-privilege credentials, explicit pull/push approvals and the existing sandbox/security rules. The Android INTERNET permission remains absent until a separate reviewed change.

## First local ASSET-007 TTS test

The first desktop prototype is a Hindi-only local IndicF5 reference-conditioned inference path in voice-kit/python/. It includes Windows setup, pinned model download, private WAV preparation and a test runner. Model weights, reference audio, transcript, key and generated WAV stay outside Git. This uses a pretrained model and does not train a new JARVIS checkpoint. Actual voice similarity and Android playback remain unverified until the local test is run and reviewed. See the Voice Kit Windows test instructions in voice-kit/README.md.

## Temporary Main Assistant Voice — Mithi Tiny v1 (Satvik) & Debug APK

- **Owner-approved temporary voice:** `satvik` (`VOICE-ACTIVE-001` / `MITHI-TINY-SATVIK`) from `Oomni/mithi-tiny` @ immutable revision `b56ed156bbcbd059bc70985542c01c16ed1d06ef` (`Apache-2.0`, `24,000 Hz` mono) running 100% locally via `com.microsoft.onnxruntime:onnxruntime-android:1.32.0` CPU + native Kotlin EN/HI/Hinglish G2P (`app/src/main/java/com/example/voice/mithi/`).
- **Offline & zero-telemetry guarantee:** Merged APK manifest contains **zero** `INTERNET` or `ACCESS_NETWORK_STATE` permissions (`TelemetryInitializer` removed via `tools:node="remove"`), zero Python/Chaquopy/WebView/GPL `espeak-ng`, and zero Android OS `TextToSpeech` or cloud fallback.
- **Preserved `ASSET-007` isolation:** All `ASSET-007` vault, contract, profile, and scratch trainer (`voice-kit/asset007_tinytts/`) artifacts remain intact. Explicit `ASSET-007` synthesis stays `BLOCKED` unless an `ASSET-007` backend is supplied — never silently substituted by Satvik or `ASSET-008`/`ASSET-009`.
- **Downloadable & local debug APK:** the updated workspace binary [`releases/android/JARVIS-MITHI-TINY-SATVIK-DEBUG.apk`](releases/android/JARVIS-MITHI-TINY-SATVIK-DEBUG.apk) (`183,617,800` bytes, SHA-256 `e1f70709ba0c5366da0c3c142e2b80a4fb14cf3da20785ad16540c4f349e5064`, verified in [`releases/android/VERIFICATION_REPORT.md`](releases/android/VERIFICATION_REPORT.md)) and the [Android debug APK CI workflow](.github/workflows/jarvis-android-debug-apk.yml) (`jarvis-mithi-tiny-satvik-debug-apk`, 30-day retention). CI builds with its own ephemeral per-run debug key and generates matching metadata for that CI run.
- **Remaining device boundary:** Physical POCO M6 5G installation, real `AudioTrack` speaker playback, and on-device RAM/thermal/battery measurements remain **NOT RUN** (no emulator/ADB/handset in build container).


