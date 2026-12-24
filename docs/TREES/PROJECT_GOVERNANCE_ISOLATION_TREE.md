# Project Governance / Repository Isolation Tree
Status: ACTIVE GOVERNANCE RULES; enforcement automation is PLANNED.
This document records the non-negotiable project boundary and change-control lifecycle.

```text
MARK 37 — JARVIS (ONLY IN-SCOPE REPOSITORY)
├── Canonical GitHub repository: thevloger2024/JARVIS
├── Android-first product planning and implementation
├── JARVIS-specific source, data, configuration, assets and history
├── JARVIS-specific model/dependency and license approvals
└── JARVIS-only branches, commits, pull requests, releases and logs

HARD ISOLATION BOUNDARY
├── Do not copy/import/fork/merge code from any other MARK repo
├── Do not copy their data, prompts, assets, models, workflows or history
├── Do not modify any other repo or deployment
├── Use owner-provided JARVIS blueprint and public technical references
├── Evaluate third-party dependencies independently with license review
└── Never place JARVIS credentials, secrets or private user data in Git

CHANGE LIFECYCLE
├── Record owner request and requirement ID
├── Inspect JARVIS plans, relevant files and current Git state
├── Design minimal isolated change and list file impact
├── Implement on a dedicated branch (normal development)
├── Run format / build / lint / unit / integration / security tests as relevant
├── Update trees, plans, registries, changelog, audit and test history
├── Review diff, workflows, privacy and rollback
├── Push branch and open PR
└── Owner approval for main/release and sensitive changes

RESEARCH / THIRD-PARTY CONTROL
├── Exact source URL, title, publisher, version and access date
├── Code / weights / dataset / tokenizer / voice license separated
├── Security, privacy, telemetry, cost and offline behavior
├── Dependency/SBOM and checksum where applicable
└── Owner approval before download, installation or use
```

## Change record minimum
Change ID; actual Asia/Kolkata timestamp; actor/tool; requirement; reason; before/after; exact files; affected screens/workflows; permission/privacy/security impact; approval; command and test results; branch/commit/PR; rollback method. Logs are append-only. Never invent missing historical data or tests.

## Explicit approvals
Main/release merges, credentials, encryption, Vault, permission architecture, data migrations, destructive operations, external data transmission, model/dependency downloads and owner-data retention changes are approval-gated. A self-repair agent may prepare an isolated proposal, not authorize its own merge.

Related: [README](../../README.md), [Git policy](../REPOSITORY/GIT_POLICY.md), [Self-repair plan](../SELF_REPAIR/SELF_REPAIR_PLAN.md), [Build/release tree](BUILD_RELEASE_DELIVERY_TREE.md).
