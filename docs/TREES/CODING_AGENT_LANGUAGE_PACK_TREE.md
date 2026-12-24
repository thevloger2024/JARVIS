# A-07 Coding Agent / Language-Pack / Verified-Learning Tree

**Status:** PLANNED. This tree defines responsibilities and boundaries; it does not claim that a coding runtime, compiler, language pack or self-learning implementation exists.  
**Requirements:** JREQ-021, JREQ-023, JREQ-026–028, JREQ-038, JREQ-050, JREQ-051.  
**Canonical implementation planning:** [Coding-Agent Language-Pack and Verified-Learning Plan](../CODING/CODING_AGENT_LANGUAGE_PACKS_AND_LEARNING_PLAN.md).

```text
MAIN JARVIS AI
└── Agent Manager
    └── A-07 CODING / DEVELOPMENT
        ├── 01 Request and requirement intake
        │   ├── Understand requested outcome and acceptance criteria
        │   ├── Identify platform, repository and permitted workspace
        │   └── Produce a bounded implementation plan
        ├── 02 Language and project detection
        │   ├── Identify language / framework from approved project metadata
        │   ├── Detect pinned compiler, runtime and package-manager versions
        │   └── Flag ambiguous or unsupported toolchain choices for review
        ├── 03 Language Pack Registry
        │   ├── Pack manifest and immutable version identity
        │   ├── Language grammar / syntax / standard-library references
        │   ├── Compiler or interpreter adapter
        │   ├── Framework and package-manager adapter
        │   ├── Formatter, linter and static-analysis adapter
        │   ├── Build, unit, integration and test-runner adapter
        │   ├── Documentation / examples / API reference index
        │   ├── License, source, checksum and provenance
        │   └── Resource, platform and sandbox capability declaration
        ├── 04 Isolated Coding Workspace
        │   ├── JARVIS-repository allowlist and branch preflight
        │   ├── Read/write scope restricted to the approved task workspace
        │   ├── No cross-MARK repository access or copying
        │   ├── Network and package downloads deny-by-default
        │   └── Disposable build/test scratch areas and cleanup record
        ├── 05 Code Authoring and Explanation
        │   ├── Plan before edits; explain non-obvious changes
        │   ├── Follow local style, architecture and security rules
        │   ├── Add/update tests with implementation
        │   └── Preserve existing behavior unless change is approved
        ├── 06 Verification Loop
        │   ├── Format / lint / static analysis
        │   ├── Compile / build with pinned approved toolchain
        │   ├── Unit / integration / regression tests
        │   ├── Dependency, license, secret and security checks
        │   ├── Capture exact commands, environment and outputs
        │   └── Bounded fix/retest loop; stop on repeated unsafe failure
        ├── 07 Review and Delivery
        │   ├── Diff and changed-file audit
        │   ├── Requirement / decision / test traceability
        │   ├── Human approval for sensitive or high-risk changes
        │   ├── One coherent branch / PR where practical
        │   └── Rollback and recovery instructions
        └── 08 Verified Coding-Lesson Store
            ├── Capture bug signature, root cause and accepted fix
            ├── Store exact language/tool versions and test evidence
            ├── Record confidence, scope and review status
            ├── Reject unverified or contradictory lessons
            └── Reuse only within permitted JARVIS project scope

SUPPORTING SPECIALISTS (separate roles)
├── A-14 Memory / Knowledge — user-controlled memory/storage policy
├── A-19 History / Audit — immutable provenance and change history
├── A-20 Error Intelligence — error classification and recovery insight
├── A-15 Security / Privacy / Vault — permissions and threat boundaries
└── A-17 Power / Resource Optimization — compute/resource budgets
```

## Pack contract — required fields

Every language pack must define:

- Stable pack ID, name, version and status.
- Language and standard version; compiler/interpreter/runtime and exact version.
- Supported operating systems, Android ABI/device limits and platform constraints.
- Frameworks, package managers and dependency-resolution behavior.
- Build, format, lint, type-check, test, debug and documentation commands.
- Official documentation/source links, maintainer, license and redistribution terms.
- Direct/transitive dependency list, SBOM references, security advisories and checksums.
- Network access, telemetry, credentials, filesystem scope and sandbox permissions.
- APK/install size, storage, CPU/RAM, energy and expected build latency.
- Known limitations, test fixtures, acceptance evidence and rollback/uninstall behavior.

## Pack states

`PLANNED → RESEARCHED → REVIEWED → APPROVED → INSTALLED → VERIFIED`

A pack may also be `BLOCKED`, `REJECTED` or `DEPRECATED`. A downloaded archive or a language name in a table does not mean the pack is installed or verified.

## Learning boundary

The lesson store accumulates **verified, reviewable records**, not automatic model training. It must not:
- Rewrite its own executable code or change model weights without a separately approved training/release process.
- learn from or copy another MARK project or unrelated private repository.
- store secrets, tokens, private user files, personal audio or biometric data.
- mark a lesson as reusable before tests and provenance are recorded.
- bypass code review, permissions, package-download approval or repository branch policy.

All nodes remain PLANNED until the plan is implemented and its acceptance tests are recorded.
