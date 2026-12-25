# JARVIS — Actor Activity Ledger

**Scope:** Independent repository `thevloger2024/JARVIS` only.  
**Purpose:** Preserve who supplied, researched, changed, reviewed, built, merged and verified each Phase 1 runtime step.  
**Record policy:** Append-only. UTC is the canonical evidence timestamp; India Standard Time (IST) is displayed as UTC+05:30. Where the exact time or actor cannot be established, the record says so instead of guessing.

## Actor register

| Actor ID | Actor | Responsibility / attribution rule |
|---|---|---|
| ACT-OWNER | Project owner / user; GitHub identity `thevloger2024` | Supplies product requirements and owner decisions; provides third-party reports; GitHub merge metadata is attributed to this account when `merged_by.login` says `thevloger2024`. This ledger does not infer whether a merge was manual or automated. |
| ACT-GEMINI | Gemini research-report author | Authored the owner-supplied technical research report. The report itself states it had no repository access and performed no builds, tests or physical-device benchmarks. It did not create the JARVIS repository commits or PRs recorded below. |
| ACT-GPT | ChatGPT GPT-6 maintainer in this conversation, using the connected GitHub integration | Reviewed the supplied report against live repository/upstream sources; authored the documented review, isolated native PoC/CI corrections, code/doc commits, PR descriptions and audit records. Does not claim to have run commands on the owner's laptop or physical phone. |
| ACT-CI | GitHub Actions hosted runner / workflow | Executed the pinned Android SDK, NDK, CMake, Ninja, JNI compile/link and ELF verification workflow; generated the evidence artifact. |
| ACT-UPSTREAM | Upstream project/tool maintainers and Android SDK publishers | Supplied the pinned llama.cpp source/API/license and Android NDK/CMake packages. They did not author JARVIS-specific code or logs. |
| ACT-PR16 | PR #16 GitHub author identity `thevloger2024` | PR author/commit metadata identifies this GitHub account. The PR description names code/doc changes, but does not identify the actual coding model or tool; do not guess it. |

## Chronology

| Date/time (UTC) | Date/time (IST) | Actor | Action / output | Evidence / attribution |
|---|---|---|---|---|
| 2026-12-25; exact conversation time not retained | 2026-12-25; exact time not retained | ACT-OWNER | Reconfirmed that repository changes, pushes and the complete who/what/when history should be maintained by the assistant; asked for the next implementation prompt. | Conversation request. No fabricated minute is assigned. |
| 2026-12-25; report creation time not independently verified | 2026-12-25; upload time not independently verified | ACT-OWNER / ACT-GEMINI | Owner supplied the report titled **MARK 37 — JARVIS: Phase 1 Real Offline AI Inference Engine — Technical Research & Integration Blueprint**. The surfaced filename was `Pasted text(20261225-071812).txt`; the numeric filename stamp is preserved as supplied and is not treated as a verified generation timestamp or timezone. | Conversation attachment. |
| 2026-12-25; exact review start time not captured | 2026-12-25; exact review start time not captured | ACT-GPT | Read the supplied report; reviewed live JARVIS configuration and official upstream runtime, Android and model sources; documented candidate/runtime/API/Kotlin/model corrections without installing any runtime/model. | PR #13 and its review document; merge commit `2d0b8b2b442070e31c3b59dfdbce2f6ff8b4e1e9`. |
| 2026-12-25T07:26:46Z | 2026-12-25 12:56:46 IST | ACT-OWNER (GitHub merge metadata) | PR #13, **docs: review Phase 1 offline inference runtime blueprint**, recorded merged. | [PR #13](https://github.com/thevloger2024/JARVIS/pull/13); `merged_by.login=thevloger2024`; merge commit `2d0b8b2b442070e31c3b59dfdbce2f6ff8b4e1e9`. |
| 2026-12-25T07:36:07Z | 2026-12-25 13:06:07 IST | ACT-CI | First PR #14 workflow run failed in Android SDK setup because the action attempted to install the removed SDK package `tools`. Native configure/compile did not start. | Run `51748541845`; failure is setup-only, not an API24 compile result. |
| 2026-12-25T07:36:01Z | 2026-12-25 13:06:01 IST | ACT-GPT | Opened PR #14 with isolated CMake/JNI API24 arm64 PoC, pinned llama.cpp source, NDK/CMake inputs, CI workflow and research/audit records. | [PR #14](https://github.com/thevloger2024/JARVIS/pull/14); initial branch `poc/llama-cpp-android-api24-2026-12-25`. |
| 2026-12-25T07:37:23Z | 2026-12-25 13:07:23 IST | ACT-CI | Second workflow attempt passed SDK command-line setup but failed before NDK installation because redundant `yes | sdkmanager --licenses` returned Broken pipe under `pipefail`. Native configure/compile did not start. | Run `51748711123`; failure is setup-only. |
| 2026-12-25T07:37:52Z | 2026-12-25 13:07:52 IST | ACT-OWNER (GitHub merge metadata) | PR #14 recorded merged. | `merged_by.login=thevloger2024`; merge commit `cfacca44d0712aff29f58e2f09d2bbd6bbe49608`. |
| 2026-12-25; exact correction commit times are available in Git history | 2026-12-25; exact correction times are available in Git history | ACT-GPT | Corrected the SDK setup by skipping the obsolete default `tools` package and removing the duplicate license pipe. Created a fresh follow-up branch from the latest main and copied only the corrected workflow plus exact failure/test/audit history. | Follow-up branch `fix/llama-cpp-api24-ci-bootstrap-2026-12-25`; PR #15. |
| 2026-12-25T07:40:36Z | 2026-12-25 13:10:36 IST | ACT-GPT | Opened PR #15, **fix: repair Android SDK bootstrap for API-24 native PoC**. | [PR #15](https://github.com/thevloger2024/JARVIS/pull/15); base commit `cfacca44d0712aff29f58e2f09d2bbd6bbe49608`. |
| 2026-12-25T07:40:49Z | 2026-12-25 13:10:49 IST | ACT-OWNER (GitHub merge metadata) | PR #15 recorded merged. | `merged_by.login=thevloger2024`; merge commit `48ad1c9131af1ecee7798fdd288d258399dddcc9`. |
| 2026-12-25T07:40:39Z | 2026-12-25 13:10:39 IST | ACT-CI | Corrected build workflow run #3 started on the PR #15 head. | Run `51749129194`; head `a31277e90bb669d3fcbba74d6a55b4317dc6cddf`. |
| 2026-12-25T07:43:39Z | 2026-12-25 13:13:39 IST | ACT-CI | Final native PoC workflow completed SUCCESS: SDK/NDK/CMake setup, API24 arm64 configure, 80/80 Ninja build actions, llama.cpp/JNI shared-library link and ELF64/AArch64 verification all passed; evidence artifact uploaded. | [Run #51749129194](https://github.com/thevloger2024/JARVIS/actions/runs/51749129194); job `159977696303`; artifact `17834188810`; shared library SHA-256 `9625b60ac237e9299bf2ceebdc3df19500aecd77861f37bfee4703a16e1f5386`. |
| 2026-12-25T07:45:54Z | 2026-12-25 13:15:54 IST | ACT-PR16 | Created PR #16, **MARK 37 Phase 1 — Python Mind Hardening & Regression Corrections**. GitHub PR author and commit metadata identify `thevloger2024`; the actual coding tool/model is not stated in the PR description. | [PR #16](https://github.com/thevloger2024/JARVIS/pull/16); branch `fix/phase-1-hardening-regressions-2026-12-25`; base `48ad1c9131af1ecee7798fdd288d258399dddcc9`; head `84c5b288a209d5997e22513dc5a7c6680bb21b94`. |
| 2026-12-25T07:46:21Z | 2026-12-25 13:16:21 IST | ACT-OWNER (GitHub merge metadata) | PR #16 recorded merged. It touched Python Brain exports/lifecycle/tool/memory code, test reporting/regressions and shared logs/test evidence. | `merged_by.login=thevloger2024`; merge commit `39ccaec0340e3786c4502cd01d589f61412d3ee3`. PR body explicitly states Python tests, compileall, lint/type checks and CI were NOT RUN. |
| 2026-12-25; documentation sync commit time recorded in Git history | 2026-12-25; exact time not separately converted here | ACT-GPT | Updated this ledger, Phase 1 PoC status, research/backlog, registries, SBOM and append-only testing/audit/session/changelog/Git-sync records with the final CI evidence. | This documentation branch and its PR are the current continuation of the record. |

## Exact PR and commit register

| PR | Purpose | Merged time (UTC) | GitHub merge identity | Merge commit | Merged head |
|---|---|---|---|---|---|
| #13 | Offline inference blueprint maintainer review (documentation only) | 2026-12-25T07:26:46Z | `thevloger2024` | `2d0b8b2b442070e31c3b59dfdbce2f6ff8b4e1e9` | `24491228bf4d47896eb4c1f4edfde1d5770c4d8c` |
| #14 | Isolated llama.cpp API24 / arm64 JNI PoC | 2026-12-25T07:37:52Z | `thevloger2024` | `cfacca44d0712aff29f58e2f09d2bbd6bbe49608` | `6012338238c5c6ff8f5ef5e0b3272157b36c722d` |
| #15 | Android SDK CI bootstrap corrections | 2026-12-25T07:40:49Z | `thevloger2024` | `48ad1c9131af1ecee7798fdd288d258399dddcc9` | `a31277e90bb669d3fcbba74d6a55b4317dc6cddf` |

## Test and implementation boundary

- **Verified:** isolated pinned llama.cpp CPU library + JNI probe compile/link for Android API24 / arm64-v8a in GitHub Actions; ELF64/AArch64 verified.
- **Not verified:** production Android app integration, APK packaging, Android runtime loading, actual model loading/tokenization, AI response generation, Hindi/Hinglish quality, offline handset test, Python embedding, cancellation/streaming bridge, memory, latency, thermal, battery or physical POCO M6 5G tests.
- **Still open:** transitive/vendor license and complete SBOM review; Chaquopy G3; bridge G4; approved model/device gates; remaining canonical Phase 1 acceptance tests.
- The project remains exactly three phases, 78 owner requirements and 150 canonical planned tests. No canonical tests were renumbered or marked passed by this native compile proof.
- Google AI Studio remains ON HOLD under the project's recorded age-eligibility decision. This ledger does not authorize an AI Studio workflow.
- PR #16 Python tests/compileall/lint/CI were explicitly NOT RUN in its PR description; no pass is inferred from its newly added tests. The coding model/tool for PR #16 is not documented and is intentionally left unknown.
- No other MARK repository was accessed or changed by these actions.

## Maintenance rule

Append a new row whenever the owner, a research/coding agent, the assistant, an upstream publisher, CI, or a GitHub account performs a materially relevant action. Preserve source links, SHA/PR/run IDs, UTC timestamps and IST conversion. Never overwrite historical failures; append the fix and the superseding result. Never infer a human actor solely from a machine-generated commit field.
