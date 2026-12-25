# Network / MCP / External Tool Tree
Status: PLANNED — no application network route, MCP server or remote tool is approved.

```text
NETWORK & TOOL POLICY GATE — DENY BY DEFAULT
├── Request source
│   ├── Owner-requested public research — A-01 Mobius
│   ├── Owner-requested own-repository operation — A-07 / Git manager
│   ├── Owner-requested route or public information lookup
│   └── Explicitly enabled, documented system capability
├── Preflight
│   ├── Identify exact tool, endpoint, host and method
│   ├── Classify request and outbound data
│   ├── Confirm user trigger, capability and permission
│   ├── Check allowlist, purpose, TLS/auth and rate limits
│   ├── Strip secrets/private context from public queries
│   └── Block when approval or evidence is missing
├── MCP supervisory plane — A-12 / MCP Supervisor
│   ├── MCP server catalog and owner approval
│   ├── Tool schema/version and provenance
│   ├── Per-server capability and data boundary
│   ├── Session lifecycle, timeout and revocation
│   ├── Input/output validation and audit
│   └── Server isolation and resource limits
├── Tool execution
│   ├── Typed request / argument validation
│   ├── Bounded timeout, retries and output size
│   ├── Untrusted result sanitization
│   ├── Source URL, retrieval time and evidence class
│   └── Result verification before agent/action use
└── Network classes
    ├── Hosted AI inference — PROHIBITED
    ├── Silent cloud fallback — PROHIBITED
    ├── Local on-device inference — PLANNED
    ├── Public web research — future, owner-triggered and governed
    ├── GitHub API for this JARVIS repo — owner-authorized only
    └── Analytics / telemetry upload — NOT APPROVED
```

## Endpoint record
Exact host/path/method, tool and version, publisher, TLS/auth, request/response schema, outbound fields, sensitivity, retention, owner trigger, permissions, quotas, offline behavior, logs/redaction, license/terms, approval and test IDs.

No generic "internet access" permission is implied. A-01 may research public sources when the future feature and network route are approved; it must not transmit private conversation, audio, memory, Vault content or secrets. No hosted LLM may silently process or answer on-device requests. Related: [API/network register](../REGISTRIES/API_AND_NETWORK_REGISTER.md), [Agent tree](AGENT_TREE.md), [Security tree](SECURITY_PRIVACY_TREE.md).


## Proposed Git-only network path — JREQ-081 (PLANNED / NOT APPROVED)

- Only owner-triggered GitHub transport for `thevloger2024/JARVIS` is in the initial remote-sync scope.
- The Android baseline currently omits INTERNET; no manifest change is made here. Any future INTERNET addition is a separate review and must not be described as runtime-permission consent.
- Exact host, transport, TLS/SSH verification, methods, request data, token scope, expiry, rate limits, retry policy and audit redaction must be recorded before enabling.
- Only Git objects/refs and approved JARVIS PR metadata may be transferred. No conversation, memory, Vault, audio, secrets or unrelated files.
- Hosted AI inference and silent fallback remain prohibited. Local Git actions continue offline; remote actions show OFFLINE/BLOCKED when network/auth is unavailable.
