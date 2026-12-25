# Phase 3 Implementation Work Package — Full Integration + Cross-Device Verification + Release

**ID:** J37-PHASE-3-WORK-PACKAGE | **Status:** Instructions only / NOT IMPLEMENTED  
**Phase:** 3 of exactly three | **Canonical tests:** P3-T01–P3-T50 in [the master plan](THREE_PHASE_MASTER_PLAN.md).

> Tool-neutral engineering instructions for an authorized developer. Not a Google AI Studio prompt or access workflow. The ON HOLD decision under SRC-053 remains unchanged.

## Before implementation
Read root rules/registry, onboarding, master plan, requirements/coverage, all three phase work packages, actual Phase 1/2 code and evidence, subsystem trees, Android/device audits, model/tool/dependency/asset registries, testing strategy, release checklist and logs. Inspect release branch, PRs, failures and exact release candidate. A plan is not test evidence.

## Objective and boundaries
Integrate approved features across Python brain, local inference, Kotlin/Compose, memory, SD, voice, identity, permissions, notifications, power, diagnostics, recovery and coding-tool boundaries. Verify real target devices and a second device; complete 150 canonical tests and practical stress cycles; produce one reproducible signed release APK and matching SD package.

- Preserve JREQ-001–JREQ-078 and all accepted scope; no undocumented deletion or simplification.
- This is the only integration/release phase; no fourth phase.
- No hosted inference, Gemini, cloud memory, hidden network fallback or unauthorized telemetry.
- No universal Android compatibility claim; publish only tested API/OEM/ABI/device combinations.
- Physically audit POCO M6 5G SKU/RAM/OS/SoC and do not conflate it with another 4 GB MediaTek handset.
- SD is storage, not RAM; verify real capacity/filesystem/speed/free space.
- Keep generated UUID + Keystore trust; never use IMEI/serial/MAC.
- Voice stays optional/revocable and not sole auth. Unverified voice packs remain pending.
- No model weights, private audio/memory, keys, credentials or caches in Git.

## Integration sequence
1. Map each accepted JREQ to screen/action, service/agent, model/tool, source files, tests and evidence. Use PLANNED → IMPLEMENTED → TESTED → VERIFIED or BLOCKED with evidence.
2. Verify each UI action has a real implementation. No fake controls/readiness; do not hide gaps by deleting requirements.
3. Verify Python↔Kotlin contracts, local inference adapter, typed tool broker, cancellation, timeout, errors and recovery.
4. Verify every LLM/ASR/TTS/VAD/speaker asset by source/version/license/hash/format/size, device fit and offline behavior. Missing assets remain unavailable.
5. Run offline cases with network disabled, model missing/failed, permissions denied, microphone denied, card absent/removed/full, storage errors and runtime crash. Never silently route inference to a hosted service.
6. Verify second-device registration and explicit restore/trust. A second phone gets a new UUID and cannot use the first phone's private Keystore key.
7. Verify encrypted memory/model/voice archive and APK hashes across devices. Preserve original archive on unknown schema or hash failure.
8. Measure cold/warm launch, model load, first token, throughput, p50/p95 latency, peak RAM, actual backend, SD I/O, battery and thermal rise. Keep results device/model-specific.
9. Test Doze, Battery Saver, background limits, notification revocation, audio interruption and manual fallbacks.
10. Complete security/privacy review: SBOM, licenses, provenance, secret scan, export/delete, memory/voice deletion, sandbox, authorization, file tamper and network-route audit.
11. Reproduce from a clean checkout. Verify version, signing certificate, APK SHA-256 and identical repository/SD copies.
12. Prepare release notes, tested-device matrix, limits, model/voice manifests, checksums, SD setup/restore guide, rollback and final audit. Owner approval is required before publish/merge.

## Canonical tests and stress
Execute all 150 distinct canonical cases: P1-T01–P1-T50, P2-T01–P2-T50 and P3-T01–P3-T50. Do not replace, renumber, merge or omit IDs. Record command, environment/device, expected/actual result, status, output and evidence for each.

The master plan also requires at least 50 repeat cycles for critical deterministic workflows where practical. Repeats supplement, not replace, the 150 distinct cases. Repeat model load/unload, cancellation, SD journal/snapshot, restore/integrity, process death/restart, permission revocation and cross-device restore. Retain failures; mark hardware-blocked work BLOCKED, never PASS.

## Release acceptance gate
Do not claim release-ready until all 150 results and stress evidence are recorded; no unresolved Critical/High security/privacy/data-loss defect remains; local inference is verified offline on a measured target; SD portability/interruption recovery/second-phone restore pass; voice profile is consented/encrypted/deletable/optional; Android permissions and OS/OEM limits match real behavior; signed APK is reproducible, signature-verified and hash-identical to repo/SD copies; SBOM/licenses/provenance/privacy/secret scans complete; changelog/audit/testing/session/Git/release records complete; and owner approves release/merge. Any missing gate means NOT RELEASE-READY.

## Required release report
Publish all 150 statuses; tested device profiles; stress counts/failures; model/voice IDs, licenses and hashes; offline/network/permission/security/privacy/recovery evidence; performance/RAM/thermal/battery/SD measurements; build toolchain/SBOM; signing fingerprint/APK hashes; compatibility matrix/limits; rollback plan; owner approval; exact files/commit/PR/log references.

## References
[Master plan](THREE_PHASE_MASTER_PLAN.md) · [Testing strategy](../TESTING/TEST_STRATEGY.md) · [Release checklist](../RELEASES/RELEASE_CHECKLIST.md) · [Owner requirements](../REGISTRIES/OWNER_REQUIREMENTS_REGISTER.md) · [Coverage matrix](../TREES/SYSTEM_COVERAGE_MATRIX.md) · [Git policy](../REPOSITORY/GIT_POLICY.md)
