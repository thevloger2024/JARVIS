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
├── A-07 Coding / Development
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

Only A-01 has the owner-approved personal name Mobius. A-02–A-22 stay unassigned until the owner provides names. Each role requires ID, responsibility, typed inputs/outputs, allowed tools, denied actions, permissions, model/runtime, resource budget, timeout, retries, cancellation, audit fields and tests. Agent output is untrusted and cannot grant itself permissions.
