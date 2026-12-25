# JARVIS Roadmap — Exactly Three Phases

**Status:** PLANNED; no Android application has been generated or built.  
**Canonical plan:** [Three-Phase Master Plan](PHASES/THREE_PHASE_MASTER_PLAN.md).  
**Research:** [On-Device AI / SD / Voice Research](RESEARCH/ON_DEVICE_AI_ENGINE_SD_CARD_VOICE_RESEARCH.md).  
**Acceptance tests:** [Android Implementation Acceptance Matrix](ANDROID/ANDROID_IMPLEMENTATION_ACCEPTANCE_MATRIX.md).

## Binding rule

JARVIS has exactly three top-level delivery phases. No fourth phase, hidden phase or alternative milestone sequence is allowed without an explicit new owner decision. Older P0–P10 labels in historical documents are sub-work items only; they must map to the three phases below.

## Phase 1 — Python Mind + Local AI Engine

- Build the Python mind/orchestrator: language routing, context, intent, planner, task graph, permissions/policy contracts, typed tool broker, output validation, memory retrieval, diagnostics and verified experience ledger.
- Build a runtime-neutral local inference interface and evaluate LiteRT-LM and llama.cpp candidates on a clean proof-of-concept.
- Maintain model/tokenizer/template/runtime/license/checksum/resource records. No model selection from guessed file size alone.
- Use CPU as the first measured path; GPU/NPU only after exact runtime capability and real-device proof.
- Add offline/no-hosted-inference checks, safe cancellation/recovery, load/unload and low-memory/thermal behavior.
- Keep model-weight training separate from approved memory and tested experience records.

**Exit gate:** 50 distinct Phase 1 test cases pass; selected local engine/model runs offline on the measured target device; Python contracts and tool policy are tested; resource, privacy and no-cloud evidence is recorded.

## Phase 2 — Native Android + SD-Card Portability + Voice/Device Identity

- Build native Kotlin/Jetpack Compose app, lifecycle, navigation, Permission Center, model/memory/voice managers, task screens and Python/native bridge.
- Use Android Storage Access Framework and a user-selected JARVIS folder on the SD card.
- Store portable model archives, encrypted memory snapshots/journal, device registry, encrypted speaker profile, asset manifests, redacted logs and test/debug APK metadata on the card.
- Use app-generated installation UUID and a Keystore-scoped keypair; do not use IMEI, serial or other non-resettable hardware IDs.
- Provide one-time owner voice enrollment, local ASR/TTS/speaker-ID candidates, encrypted profile restore and manual fallback; do not repeat normal-use calibration.
- Keep the user's supplied voice and two Hugging Face voice asset slots pending until their exact source, license and files are identified.
- Build an internal test/debug APK for physical installation and workflow checks. Do not present it as a final release APK.

**Exit gate:** 50 distinct Phase 2 tests pass; card full/ejected/corrupt/read-only/restore, second-phone identity, one-time voice enrollment, permissions and APK install handoff are verified on actual hardware.

## Phase 3 — Full Integration + Cross-Device Verification + Release

- Integrate the complete previously approved JARVIS feature tree and existing workflows. No feature is removed to satisfy a guessed SD-card size.
- Test the exact 4 GB MediaTek target, POCO M6 5G priority device, API/OEM/ABI matrix and other available physical device lanes.
- Run full offline, network-blocked, lifecycle, permissions, model/voice, memory, SD restore, security/privacy, accessibility and regression suites.
- Record cold/warm startup, model load/first-token/decode latency, peak RAM, CPU/GPU/NPU use, battery/thermal rise, internal staging storage and SD read/write speed.
- Produce a reproducible signed release APK, checksum, SBOM, dependency/model/voice provenance, release notes, compatibility record, rollback guide and portable SD package.
- Copy the same verified APK artifact to the JARVIS repository release artifact and the SD card.

**Exit gate:** 50 distinct Phase 3 tests pass; at least 50 repetitions of critical deterministic flows complete where repeatable; no unresolved Critical/High defects; all release/privacy/license/network/rollback checks pass; explicit owner release approval is recorded.

## What is not a separate phase

- Old P0–P10 milestones are subtasks, not separate phases.
- Windows companion support remains a later independent owner-approved roadmap decision, not a fourth phase in this Android delivery.
- AI Studio prompt/use is ON HOLD under SRC-053; this project uses a tool-neutral native Android implementation contract.
- Optional LoRA/model training is not a fourth phase. It is not part of normal phone-side memory learning and requires a separate owner-approved offline evaluation.

## Status and evidence

All three phases are PLANNED. The 150 test cases are defined but NOT RUN. No Android source, APK, installed model, runtime, voice enrollment or SD-card integration is claimed as built.
