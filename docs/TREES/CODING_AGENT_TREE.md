# Coding Agent / A-07 Development Tree

Status: PLANNED — A-07 has no implementation, local code model or execution sandbox yet.

```text
MAIN JARVIS AI
└── Agent Manager
    └── A-07 CODING / DEVELOPMENT
        ├── Request and acceptance-criteria intake
        ├── Workspace / repository boundary gate
        ├── Project discovery and source index
        │   ├── File/language detection
        │   ├── Language version / dialect / framework detection
        │   ├── Build system and package manager map
        │   ├── Dependency / lockfile / license inspection
        │   └── Tests, generated files and vendor paths
        ├── Language Pack Manager
        │   ├── Catalog / manifest reader
        │   ├── Knowledge and documentation retrieval
        │   ├── Parser / syntax tree adapter
        │   ├── LSP and symbol navigation adapter
        │   ├── Compiler / interpreter / SDK adapter
        │   ├── Formatter / linter / type checker adapter
        │   ├── Test / debugger / profiler adapter
        │   └── Static/security analysis adapter
        ├── Coding planner and patch generator
        ├── Isolated workspace / execution sandbox
        │   ├── Allowlisted commands only
        │   ├── Explicit path boundary
        │   ├── Network deny-by-default
        │   ├── No credentials / Vault access
        │   ├── CPU / RAM / storage / time quotas
        │   └── Cleanup and audit
        ├── Verification and code review
        │   ├── Format / lint / type checks
        │   ├── Compile / build / package
        │   ├── Unit / integration / regression tests
        │   ├── Security and dependency checks
        │   └── Diff / rollback / result verification
        ├── Tutor / learning mode
        │   ├── Hindi / English / Hinglish explanations
        │   ├── Guided lessons and exercises
        │   ├── Hints / examples / line-by-line walkthrough
        │   └── Learner progress under owner control
        └── Experience and skill ledger
            ├── Per-language/version profile
            ├── Verified task outcomes
            ├── Known errors / corrected patterns
            ├── Source and license provenance
            └── Owner review / export / delete
```

## Permission boundary

- A-07 can explain or generate standalone examples without modifying a repository.
- Repository reads/writes/execution require an explicitly authorized workspace and path boundary.
- The only repository JARVIS may manage is its own independent repository.
- Other MARK repositories are out of scope and must remain untouched.
- No external AI inference, silent network fallback or source-code upload.
- Package installation, model download, credential use, data migrations and high-risk changes require separate approval.

Related: [Coding plan](../CODING/CODING_AGENT_AND_LEARNING_PLAN.md), [Language pack tree](CODING_LANGUAGE_PACK_TREE.md), [Experience tree](CODING_EXPERIENCE_TREE.md), [Agent registry](../REGISTRIES/AGENT_REGISTRY.md).