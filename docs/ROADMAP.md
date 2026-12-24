# JARVIS Roadmap

**Status:** PLANNED; no Android application has been generated or built.  
**Canonical implementation plan:** [Google AI Studio Android App Master Plan](ANDROID/GOOGLE_AI_STUDIO_ANDROID_APP_MASTER_PLAN.md).  
**Copy-paste starter:** [Google AI Studio Master Build Prompt](ANDROID/GOOGLE_AI_STUDIO_MASTER_BUILD_PROMPT.md).  
**Acceptance gates:** [Android Implementation Acceptance Matrix](ANDROID/ANDROID_IMPLEMENTATION_ACCEPTANCE_MATRIX.md).

## Phase sequence

1. **P0 — Plan, device and toolchain gate:** owner review; current phone/API/OEM audit; inspect Google AI Studio Build mode options; select/pin package, SDK, Kotlin, AGP, Gradle and approved dependencies only after evidence.
2. **P1 — Native shell:** Kotlin/Jetpack Compose entry point, restrained Liquid Glass design system, onboarding, language preference, Home, Settings, navigation and honest unavailable states. No microphone, model or cloud inference.
3. **P2 — Local data:** repository interfaces, local persistence, preferences, migrations, task IDs and privacy/audit boundaries. No remote sync.
4. **P3 — Permission Center:** explain/request/recheck/revoke/denied fallback for actual implemented features. Just-in-time permission requests only.
5. **P4 — Assistant foundation:** typed input, language/script normalization, deterministic intent and policy flow, tasks, approval gates and result/error states.
6. **P5 — Local AI:** candidate review, runtime/model adapter, manifests, checksums, lazy load/unload, resource governor and blocked-network proof. No hosted inference.
7. **P6 — Voice:** visible push-to-talk, local ASR/TTS, interruption and Hindi/English/Hinglish acceptance. Wake word remains a later opt-in research item.
8. **P7 — Agents and A-07:** Agent Manager, Mobius (A-01), specialist contracts, A-07 language packs and verified coding lessons; all toolchains must be separately approved and sandboxed.
9. **P8 — Phone/device/notification/memory:** only supported device adapters, user-enabled Notification Listener, exposed source actions and user-controlled local memory.
10. **P9 — Power, Vault and recovery:** five power modes, Android Keystore/secure storage boundary, diagnostics and JARVIS-only safe recovery/self-repair.
11. **P10 — Hardening and release:** accessibility, regression, security, network-block, SBOM/licenses, privacy, battery and actual-device checks; release only after explicit owner approval.
12. **Windows companion:** separate future plan after Android stability and owner acceptance.

## Google AI Studio workflow gates

- Every phase starts with a limited prompt and defined exit tests; do not ask the generator to implement all phases at once.
- Use the explicit native Android option, inspect every generated file and dependency, and review the complete diff.
- GitHub sync targets a dedicated JARVIS feature branch only; ZIP export/local Git review is the fallback.
- AI Studio emulator preview is not proof of physical-device behavior. Exported source must pass reproducible build and test gates.
- Do not enable Firebase AI Logic, hosted Gemini inference, Firestore/Auth, Cloud Run, analytics or silent telemetry in the baseline.

## Project documentation coverage

- Dedicated subsystem trees: 28 (rows 01–28 in `TREES/00_TREE_INDEX.md`).
- Owner requirements: 65 unique IDs (JREQ-001–JREQ-065).
- The 25–27 tree rows are the three focused A-07 coding maps; row 28 is Android implementation / AI Studio delivery.
- A document, prompt, generated screenshot or AI Studio “success” message does not complete a phase. Evidence belongs in TESTING_HISTORY.md and the feature registry.

All work remains PLANNED until code, tests and target-device evidence support a state change.
