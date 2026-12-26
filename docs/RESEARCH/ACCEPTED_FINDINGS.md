# Accepted Research Findings (Planning-Level)
Captured: 2026-12-24. These findings guide constraints only; they do not approve a model or implementation.

| Finding ID | Finding | Evidence/source | Consequence | Confidence/state |
|---|---|---|---|---|
| FIND-001 | Android app components operate within OS lifecycle and permission boundaries | SRC-008 | Background and lock-screen guarantees must be conditional | High-level official docs opened; implementation tests pending |
| FIND-002 | NotificationListenerService requires user-enabled special access and exposes callbacks/actions only within platform/source limits | SRC-010 | Notification functionality must be opt-in and action-aware | Official API reference opened; device test pending |
| FIND-003 | Local ASR/TTS/VAD capability exists in sherpa-onnx project and Android examples | SRC-003/004/005 | Runtime is a candidate for evaluation only | Research evidence; exact release/device fit not verified |
| FIND-004 | Shruti report describes Hindi/English/Hinglish ASR candidate with quantized artifact claims | SRC-001/002 | Benchmark on real target and check exact artifact license/runtime | Candidate only; not approved |
| FIND-005 | Maya 2 Native published checkpoint/resource information exceeds the initial phone resource baseline | SRC-006/007 | Do not select as target-phone baseline without new device evidence | Not suitable for present baseline; may be reconsidered for another compute target |

Search-only snippet evidence is not equivalent to opening a primary source. See SOURCE_CATALOG.md and RESEARCH_SESSION_LOG.md for counts and limitations.


| FIND-006 | Python brain/orchestration, model weights, inference runtime and Android host are separate layers | SRC-056–SRC-058 | Architecture contract: Python mind + native local engine + Kotlin Android host | Planning-level; no implementation |
| FIND-007 | LiteRT-LM provides a native Android/JVM Kotlin API and selectable CPU/GPU/NPU backend interfaces | SRC-056/057 | First local-engine prototype candidate; benchmark against llama.cpp | Official docs opened; target device not tested |
| FIND-008 | llama.cpp Android supports GGUF model metadata inspection from a shared-storage URI and model loading from app-private storage | SRC-058 | Candidate for alternative runtime and SD model staging design | Project docs opened; no build/device test |
| FIND-009 | Android SD-card root access and app-specific removable storage have lifecycle limitations | SRC-054/055 | Use SAF-selected JARVIS folder, journaled snapshots, integrity checks and explicit ejection/restore states | Platform docs search excerpts; OEM tests pending |
| FIND-010 | Use a resettable app-generated identifier instead of persistent hardware identifiers | SRC-061 | Random JARVIS installation UUID + public key fingerprint; no IMEI/serial | Official snippet; implementation pending |
| FIND-011 | sherpa-onnx documents local ASR/TTS/VAD/speaker identification and Android support | SRC-060 | Speech runtime candidate; separate exact model and license review | Project docs opened; no model artifact/device benchmark |
| FIND-012 | LoRA/PEFT reduces trainable parameter count but still requires training data, compute, memory and evaluation | SRC-063/064 | Memory/verified experience first; no automatic private-data model training on phone | Documentation opened; no training pipeline |
| FIND-013 | A 4 GB RAM / MediaTek profile must be measured per exact SoC and backend | SRC-057/059 | CPU-first, runtime capability checks and physical tests; SD does not increase RAM | Reference specs and general runtime docs only; owner device not audited |


| FIND-014 | External retrieval memory can complement fixed model parameters and can be revised separately from model weights | SRC-065 | JARVIS first learns from reviewed, source-linked memory and tested experience records; weight training remains separate | Research reference; implementation pending |


| FIND-015 | A compact single-speaker TTS can be structured as phone encoder + duration predictor + acoustic representation + lightweight noise-conditioned decoder, with separate private corpus/alignment and held-out quality gates | SRC-095/SRC-096; JARVIS `voice-kit/asset007_tinytts` | Use as a clean-room architectural starting point only. The upstream Piper decoder recipe is speaker-specific and is not transplanted. JARVIS student weights start random and remain UNTRAINED until ASSET-007 corpus/G2P/alignment exist. | Architecture source inspected; starter source tests passed locally; quality claim NOT VERIFIED |
