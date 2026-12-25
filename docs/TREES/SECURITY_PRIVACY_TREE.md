# Security / Privacy / Trust-Boundary Tree
Status: PLANNED — implementation, threat model review and security tests are not complete.

```text
SECURITY CONTROL PLANE
├── Owner identity and session
│   ├── Android device credential / biometric system prompt
│   ├── Session lock, timeout and re-authentication policy
│   └── Never treat voice recognition alone as vault authentication
├── Authorization / least privilege
│   ├── Capability and permission evaluator
│   ├── Action risk classifier
│   ├── Owner approval queue for high-risk actions
│   ├── Agent/tool-scoped capabilities and expiry
│   └── Revoke, suspend and deny paths
├── Trust boundaries
│   ├── OS / Android app sandbox
│   ├── Main orchestrator and policy engine
│   ├── Individual agent execution context
│   ├── Third-party model/runtime and untrusted model output
│   ├── MCP/tool adapters and remote public sources
│   ├── Private local data and separately protected Vault
│   └── Own-repository Git credentials and repair workspace
├── Data protection
│   ├── Data classification and minimization
│   ├── Android Keystore-backed key design (subject to review)
│   ├── Encryption-at-rest and backup policy
│   ├── Redaction and no-secret logging
│   ├── Retention / export / delete controls
│   └── Lock-screen and notification privacy
├── AI / agent safety
│   ├── Prompt-injection and untrusted-document handling
│   ├── Tool allowlists and typed schemas
│   ├── Output validation; no self-granted authority
│   ├── Resource/time/network budgets
│   └── Human approval for sensitive side effects
├── Supply-chain security
│   ├── Model, code, tokenizer, dataset and voice licenses separately
│   ├── Dependency pinning, transitive inventory and SBOM
│   ├── Hash/signature verification and update provenance
│   ├── Secret scanning and repository permission review
│   └── Vulnerability/deprecation and rollback records
├── Self-repair security
│   ├── Isolated branch/worktree and restricted sandbox
│   ├── No credential/vault/permission boundary changes without approval
│   ├── Minimal patch + tests + diff + rollback
│   └── Owner approval before main/release merge
└── Incident response
    ├── Detect / classify / contain
    ├── Revoke token, tool or agent capability
    ├── Preserve redacted evidence
    ├── Recover from verified checkpoint
    └── Owner notification and append-only incident audit
```

## Data classes
Public repository metadata; internal operational metadata; private owner content (conversation, files, location); highly sensitive Vault content; secret material (credentials, tokens, keys). Secret material is never placed in Git or ordinary logs.

## Threat cases that require tests
Malicious prompt/document; compromised model output; unauthorized agent/tool call; notification or lock-screen disclosure; token leakage; unsafe dependency/model update; malicious repository change; self-repair escalation; backup/export data exposure; permission revocation during an active task.

Related: [Security plan](../SECURITY/SECURITY_PLAN.md), [Model/data tree](MODEL_DATA_TREE.md), [Network/MCP/tool tree](NETWORK_MCP_TOOL_TREE.md), [Governance tree](PROJECT_GOVERNANCE_ISOLATION_TREE.md).


## Developer Environment threat cases — JREQ-081 (PLANNED)

- Shell-command injection through separators, pipes, redirection, substitutions or malformed argument quoting.
- Workspace escape through traversal, absolute paths, symlinks, provider URI substitution or race conditions.
- Git remote substitution, credential theft, token leakage through command history/process args/environment/logs/crash dumps, and token replay after expiry/revocation.
- Unsafe pull/merge overwriting dirty/untracked files, conflict loss, wrong branch push, secret commit and remote-ref mismatch.
- Isolated worker IPC abuse, process escape, unbounded CPU/RAM/disk/output, incomplete cancellation and operation replay after process death.
- Malicious repository content attempting prompt injection or permission escalation; treat all repository data and model output as untrusted.

Required controls: typed command allowlist; app-private workspace; GitHub App least privilege; Keystore-protected secret material; short-lived tokens; network allowlist; owner approval; no-force/no-reset policy; immutable redacted audit; adversarial tests. No candidate control is VERIFIED until those tests pass.
