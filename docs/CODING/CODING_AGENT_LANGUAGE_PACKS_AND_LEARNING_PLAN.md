# A-07 Coding Agent — Programming-Language Packs and Verified Learning Plan

**MARK:** 37 — JARVIS  
**Agent:** A-07 — Coding / Development (personal name remains unassigned)  
**Requirement:** JREQ-051  
**Status:** PLANNED / OWNER-REQUESTED SCOPE CAPTURED  
**Platform order:** Android first; Windows later  
**Network policy:** no hosted AI inference API and no silent cloud fallback.

## 1. Goal

Give JARVIS a dedicated coding specialist that can understand project requirements, author and explain code, debug failures, run approved language-specific checks, and improve its future coding process by retaining **validated, auditable lessons**.

The capability must grow through an extensible language-pack system rather than a hard-coded list. New languages can be added as separately researched and reviewed packs. Listing a language here does not mean its compiler, runtime, SDK, model or package manager is installed or working.

## 2. Core architecture

A-07 is a specialist supervised by the Main JARVIS AI and Agent Manager. It is not an independent security authority.

```text
A-07 Coding / Development
├── Request Analyzer
├── Project / Language Detector
├── Language Pack Registry
├── Compiler / Runtime Adapter
├── Framework / Package Adapter
├── Documentation / API Knowledge Index
├── Isolated Coding Workspace
├── Code Authoring / Refactoring
├── Formatter / Linter / Static Analyzer
├── Build / Test / Debug Runner
├── Security / License / Dependency Checks
├── Diff / Review / Delivery Manager
└── Verified Coding-Lesson Store
    ├── Error Signature Index
    ├── Root-Cause and Fix Records
    ├── Accepted Pattern Records
    ├── Test-Evidence Links
    └── Review / Confidence / Supersession State
```

A-14 owns the general memory policy, A-19 owns audit history, A-20 assists error intelligence, and A-15 enforces security/privacy policy. A-07 cannot grant itself tools or permissions.

## 3. Language-pack coverage strategy

The registry must be extensible. Initial coverage priorities below are **research candidates**, not approved or installed toolchains.

| Priority | Candidate languages / ecosystems | Typical project use | Current state |
|---|---|---|---|
| Android foundation | Kotlin, Java | Android app and JVM modules | PLANNED; exact versions/toolchains TBD |
| General-purpose | Python, JavaScript, TypeScript | Automation, utilities, web and backend | PLANNED; runtimes TBD |
| Web and data | HTML, CSS, SQL, JSON, YAML | UI, data and configuration | PLANNED; validators/tooling TBD |
| Systems | C, C++, Rust, Go | Native/system services and utilities | PLANNED; compiler/ABI research required |
| Application / cross-platform | C#, Dart, Swift | Desktop, Flutter and Apple-platform source review | PLANNED; host-platform restrictions apply |
| Shell / operations | PowerShell, Bash | Build, repo and diagnostic scripts | PLANNED; sandbox-specific approvals required |
| Future extensions | Other languages and domain-specific DSLs | Added only when a verified need exists | EXTENSIBLE / NOT YET CATALOGED |

“Support all languages” is handled as an open-ended pack architecture, not an unsupported promise that every language/compiler is available on every device. Each pack must declare the operations it can genuinely perform on the active host.

## 4. Required language-pack manifest

Each pack must have a machine-readable manifest and a human-readable registry entry containing:

1. `pack_id`, display name, semantic version and lifecycle status.
2. Language version/standard, compiler/interpreter/runtime, exact version and supported host platforms.
3. Frameworks, SDKs, package managers and dependency-resolution rules.
4. Commands or adapters for format, lint, type-check, static analysis, build, unit tests, integration tests, debug and documentation.
5. Official documentation URLs, maintainers, license, provenance, source revision, checksums and notices.
6. Direct/transitive dependencies, SBOM entries, security advisory status and supply-chain notes.
7. Network/telemetry behavior, credential needs, permissions, sandbox capabilities and filesystem boundaries.
8. Storage/install size, CPU/RAM, battery/energy and build-time measurements for relevant target devices.
9. Known limitations, unsupported features, acceptance tests, owner approval and rollback/uninstall procedure.

Never invent a version, checksum or license. Do not download or install a pack merely because the language appears in the candidate table.

## 5. Safe coding workflow

1. **Understand:** extract the user goal, acceptance criteria, platform, repo scope and prohibited changes.
2. **Preflight:** verify the current JARVIS branch, clean/known worktree and target paths. Refuse cross-repository scope.
3. **Detect:** inspect the approved project's manifests and identify language/framework/tool versions. Ask for a decision when evidence conflicts.
4. **Plan:** produce a small file-level plan linked to requirement and decision IDs.
5. **Authorize:** select only approved language packs and permitted tools. Network/package installation is deny-by-default until approved.
6. **Isolate:** use a task-specific worktree/sandbox with the minimum necessary read/write paths and resource limits.
7. **Implement:** write code and tests, preserve unrelated workflows, and document any new dependency or permission.
8. **Verify:** run format/lint/type-check/build/unit/integration/security/license/secret checks that are available and relevant. Record exact commands and outputs.
9. **Review:** inspect the full diff, changed-file list, requirement links and risk. Never treat generated code as trusted simply because an AI agent wrote it.
10. **Deliver:** update plans, registries and logs; push one coherent JARVIS branch/PR; record commit, PR and rollback.
11. **Learn:** propose reusable lessons only from reproducible, test-backed outcomes. Keep the raw evidence linked and mark owner review state.

## 6. How coding experience grows

“Experience” means a growing **project-local, version-aware knowledge base**. It does not automatically retrain the underlying AI model.

A lesson record should contain:

| Field | Meaning |
|---|---|
| Lesson ID | Stable identifier |
| Language pack / version | Exact language, compiler/runtime and framework versions |
| Task category | Build, UI, networking, parsing, database, testing, etc. |
| Failure signature | Error code, symptom or reproducible test name; redact secrets |
| Root cause | What evidence established the cause |
| Accepted fix / pattern | Small, reusable explanation or code pattern |
| Verification | Exact test/build/lint evidence that passed |
| Scope | Which versions/projects the lesson applies to |
| Confidence | Candidate, repeated, reviewed or superseded |
| Provenance | Source, commit, PR and test record |
| Review state | Proposed, accepted, rejected or superseded |
| Timestamp | Exact ISO 8601 Asia/Kolkata timestamp |

### Learning rules

- A failed attempt is not automatically a lesson. Preserve it as an error record until a root cause and working correction are verified.
- A successful code change is not automatically reusable. It needs passing tests, version context and review.
- A lesson that stops applying must be superseded, not silently reused.
- Learning records must not contain passwords, tokens, private files, personal audio or biometric information.
- Lessons remain within the JARVIS repository/workspace. No other MARK project's code, history or data may be used as training material.
- A-07 cannot modify its own executable source, permissions or model weights as a side effect of learning. Any future training or self-update feature requires a separate owner-approved design, provenance, evaluation, security review and release gate.

## 7. Quality and security gates

Before a language pack is approved:
- Verify the official project/source, exact version and maintenance state.
- Review code and model/data licenses separately, including transitive dependencies.
- Check security advisories, installer provenance, checksum and update policy.
- Confirm host OS, Android API, CPU architecture/ABI and resource compatibility.
- Test offline behavior; confirm no hosted AI inference or silent network fallback.
- Restrict package scripts, filesystem, process, network and credential access.
- Verify deterministic or reproducible build/test steps where practical.
- Record a supported fallback when a toolchain is unavailable.

Before A-07 is marked VERIFIED:
- Demonstrate a complete request → plan → change → build/test → review → audit workflow.
- Prove it cannot write outside its approved workspace or access another MARK repository.
- Prove denied permissions and missing toolchains fail safely.
- Verify lesson records are tied to passing evidence and can be superseded.
- Run regression tests showing old approved workflows are preserved.

## 8. Milestones

| Milestone | Deliverable | Exit evidence |
|---|---|---|
| A07-0 | Language-pack research and schema | Reviewed sources, exact candidate versions, licenses and owner approvals |
| A07-1 | Pack registry and validation model | Manifest-schema and registry tests |
| A07-2 | Isolated coding workspace | Filesystem/network/permission sandbox tests |
| A07-3 | First approved language packs | Reproducible format/lint/build/test evidence |
| A07-4 | A-07 coding workflow | End-to-end task and regression evidence |
| A07-5 | Verified coding-lesson store | Provenance, review, retention and supersession tests |
| A07-6 | Expanded language coverage | Each added pack passes its own host-specific test matrix |

The first pack candidates should be selected only after the Android target-device audit and toolchain research. No compiler, SDK, package manager, runtime or model is selected by this planning document.

## 9. Cross-references and current truth

- Owner requirement: [JREQ-051](../REGISTRIES/OWNER_REQUIREMENTS_REGISTER.md).
- Agent inventory: [Agent Registry](../REGISTRIES/AGENT_REGISTRY.md).
- Agent topology: [Agent Tree](../TREES/AGENT_TREE.md).
- Detailed A-07 topology: [Coding-Agent Language-Pack Tree](../TREES/CODING_AGENT_LANGUAGE_PACK_TREE.md).
- Requirement crosswalk: [System Coverage Matrix](../TREES/SYSTEM_COVERAGE_MATRIX.md).
- Tool research: [Tool Research Register](../REGISTRIES/TOOL_RESEARCH_REGISTER.md).
- Dependency/license evidence: [Dependency SBOM](../REGISTRIES/DEPENDENCY_SBOM.md), [Tool Registry](../REGISTRIES/TOOL_REGISTRY.md), [Asset/License Register](../REGISTRIES/ASSET_LICENSE_REGISTER.md).
- Security and verification: [Security/Privacy Tree](../TREES/SECURITY_PRIVACY_TREE.md), [Test Tree](../TREES/TEST_TREE.md).

**Current truth:** A-07's role exists in the planned agent registry. No language packs, compilers, runtimes, coding tools, learning database, training process or coding-agent implementation are currently installed or verified.
