# Research Findings — 2026-12-24

## F-001 Shruti Hindi ASR — CANDIDATE_ONLY
Sources SRC-001/002. Report v1.0.0, 2026-10-19; 55M params; 29.5 MB quantized Cactus file (about 222 MB full precision); Hindi/English/Hinglish; Apache-2.0 reported. Offline and Android routes are described. Caveats include weaker English than large English ASR and normalization/noise/long-tail limitations. No download, integration or phone benchmark. Pin runtime/commit/notices/telemetry before any decision.

## F-002 sherpa-onnx — CANDIDATE_ONLY
Sources SRC-003/004/005. Local ASR/TTS/VAD/KWS/speaker features and Android demos. Exact release/commit, artifact-level license, ABI, model licenses, size/RAM/CPU/battery and target build remain unverified.

## F-003 Maya 2 Native — NOT_SUITABLE_FOR_PHONE_BASELINE
Sources SRC-006/007. TTS only, not ASR or chat LLM. 2.5B params, about 5GB BF16 weights, documented ~9.2GB single-seat GPU load peak; reference engine needs Linux/Python/CUDA/NVIDIA. Apache-2.0 weights/code plus upstream notices. Too large for target phone baseline on current evidence.

## F-004 Android app sandbox
SRC-008. Android apps run in per-app sandbox. Use public OS APIs/permissions/intents.

## F-005 NotificationListenerService
SRC-010. Receives posted/removed/ranking callbacks; correct manifest binding and listener lifecycle required; user enables access in settings. Dismiss API exists; open/reply depend on source actions/RemoteInput.

## F-006 FGS background restrictions — search-only
SRC-009 snippet: Android 12+ restricts background FGS starts; Android 14+ while-in-use permission checks. No unrestricted always-on microphone claim.

## F-007 Doze — search-only
SRC-011 snippet: Doze defers CPU/network, jobs/syncs/alarms. Prefer event-driven/deferrable work.

## F-008 Special permissions — search-only
SRC-014 snippet: user grants special access in Settings; app can guide/recheck, not force grant.

Indic-Transcribe-Flex, low-memory TTS, local conversational LLM, low-power wake word hardware and target phone capability remain unverified.


## F-009 Language Server Protocol — RESEARCHED, NOT INSTALLED
SRC-015. LSP 3.18 is a JSON-RPC protocol for reusable language-server features such as completion, go-to-definition and references. It is a navigation/diagnostic integration layer, not a compiler, runtime or code model. Exact server/version/license must be evaluated per language.

## F-010 Tree-sitter — RESEARCHED, NOT INSTALLED
SRC-016. Tree-sitter builds concrete syntax trees and supports incremental parsing and error-tolerant editing. Parser availability does not prove semantic analysis or compilation. Grammar repositories and bindings require separate version/license/quality checks.

## F-011 GitHub Linguist — RESEARCHED, NOT INSTALLED
SRC-019. Linguist detects repository/file languages and can distinguish binary, vendored and generated content. It is a discovery aid only; it does not understand program behavior, generate code or validate compilation. Grammar licenses may differ by grammar.

## F-012 Semgrep Community Edition — RESEARCHED, NOT INSTALLED
SRC-017. Semgrep CE documents a defined subset of languages and community/best-effort support; its documented CE analysis depth is more limited than the commercial offering. It cannot be the only security gate or be described as universal language support. Rule licenses must be checked separately from engine licensing.

## F-013 CodeQL — RESEARCHED, NOT INSTALLED
SRC-018. CodeQL documents a finite set of supported languages, compiler versions and framework coverage. Exact CLI/bundle/query-pack versions and the target build environment must be pinned; unsupported language/compiler combinations must be visible.

## F-014 OpenRewrite — RESEARCHED, NOT INSTALLED
SRC-020. The open-source supported-language page lists Java, Kotlin and Groovy plus selected structured data/build formats; recipe licensing can vary. It is a potential transformation adapter for a subset, not a universal language pack engine.

All findings above are architecture/research evidence only. No dependencies, rules, parsers or models were downloaded, approved or installed.