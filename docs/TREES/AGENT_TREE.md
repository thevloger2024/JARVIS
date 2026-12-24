# Agent Tree
Status: PLANNED. Role list comes from the owner-provided JARVIS blueprint.

~~~text
MAIN JARVIS AI — top-level assistant
├── Agent Manager — supervisor, not counted among specialists
│   ├── Intent and task classification
│   ├── Permission/policy validation
│   ├── Agent selection and bounded orchestration
│   ├── Result validation and user summary
│   └── Timeout, cancellation and recovery coordination
├── A-01 Mobius — Research & Web Intelligence
├── A-02 Mathematics & Calculation
├── A-03 Phone / Location Tracking
├── A-04 Hardware / Device Health
├── A-05 Routing / Travel & ETA
├── A-06 Notifications & Reminders
├── A-07 Coding / Development — language-pack manager, isolated code workspace, build/test/debug and verified learning
├── A-07 Coding / Development — code generation, debugging, tutor and Language Pack Manager
├── A-08 Carrier Call Control
├── A-09 Messaging / WhatsApp
├── A-10 File & Document Workspace
├── A-11 Image / Video / Media
├── A-12 MCP Management
├── A-13 Task Planning / Formatting
├── A-14 Memory / Knowledge
├── A-15 Security / Privacy / Vault
├── A-16 Diagnostics / Self-Repair
├── A-17 Power / Resource Optimization
├── A-18 Logs / Observability
├── A-19 History / Audit
├── A-20 Error Intelligence
├── A-21 Voice & Audio Management
└── A-22 Screen Understanding / Automation

MCP Supervisor — separate supervisory role
~~~

A-07's detailed design is in [CODING_AGENT_LANGUAGE_PACK_TREE.md](CODING_AGENT_LANGUAGE_PACK_TREE.md) and [the coding-language plan](../CODING/CODING_AGENT_LANGUAGE_PACKS_AND_LEARNING_PLAN.md). Its language packs and learning store are PLANNED only; no compiler/runtime or model-training workflow is approved or installed. Only A-01 has the owner-approved personal name Mobius. A-02–A-22 stay unassigned until the owner provides names. Each role requires ID, responsibility, typed inputs/outputs, allowed tools, denied actions, permissions, model/runtime, resource budget, timeout, retries, cancellation, audit fields and tests. Agent output is untrusted and cannot grant itself permissions.
Only A-01 has the owner-approved personal name Mobius. A-02–A-22 stay unassigned until the owner provides names. Each role requires ID, responsibility, typed inputs/outputs, allowed tools, denied actions, permissions, model/runtime, resource budget, timeout, retries, cancellation, audit fields and tests. Agent output is untrusted and cannot grant itself permissions.


## A-07 expanded coding scope

A-07 has three connected subsystems:
- Coding Agent: project discovery, planning, source generation/editing, debugging, refactoring and code review.
- Language Pack Manager: language/version/dialect detection, docs, parser/LSP, build/compiler, formatter/linter, tests, debugger and security-analysis adapters.
- Coding Tutor and Experience Ledger: Hindi/English/Hinglish lessons, exercises and evidence-backed per-language skill progression.

Canonical specifications: [Coding Agent Tree](CODING_AGENT_TREE.md), [Language Pack Tree](CODING_LANGUAGE_PACK_TREE.md), [Coding Experience Tree](CODING_EXPERIENCE_TREE.md), [Coding Plan](../CODING/CODING_AGENT_AND_LEARNING_PLAN.md).

No coding model, language server, parser, compiler or test tool is installed. A-07 remains PLANNED.
