# Security and Privacy Plan

Use Android sandbox and least privilege. Android Keystore and OS authentication for sensitive data; voice is not sole Vault factor. Redact lock-screen notifications and logs. No hidden upload of audio/transcripts/prompts/memory/files; no hosted AI inference fallback. Never commit secrets, tokens, private voice recordings or biometric material. Isolate self-repair and limit its capabilities. Review model weights/code/datasets separately. High-risk security changes require owner approval.


## Portable device identity and speaker-profile security — PLANNED (JREQ-073–JREQ-075)

- Generate a random JARVIS installation UUID; do not use IMEI, serial number, Wi-Fi MAC or phone number.
- Keep each installation's private key in Android Keystore. Store only public key fingerprint and owner-approved device label in the portable SD registry.
- New phone = new installation until the owner explicitly trusts/restores it. Device registry is not authentication.
- Encrypt voice speaker templates and portable private memory. Do not retain raw voice enrollment audio by default or commit it to Git.
- Never treat speaker identification as the sole proof for sensitive actions. Voice replay/impersonation is possible; use Android credentials/biometric and explicit action approval.
- A phone-bound Keystore key must not be exported. Portable archive unlock is a separately reviewed encryption boundary; never store the unlock secret on SD.
- Verify SD archive hashes, detect tampering, reject unknown schema, preserve prior snapshots and avoid destructive recovery.
- Do not log transcripts, raw audio, secrets, message bodies, private user memory or biometric material. Only redacted audit metadata belongs in logs.
- See [the three-phase master plan](../PHASES/THREE_PHASE_MASTER_PLAN.md) for the exact portable structure and test gates.

---

## Phase 1 Python Mind Security Audit Update — 2026-12-25 (UTC)

- **Controls implemented & tested (contract scope, 67/67 suite PASS):**
  - Offline-only / no cloud fallback enforced structurally (`MindConfig.__post_init__`, `PolicyEvaluator.ensure_offline_only`, `ensure_no_cloud_fallback`); verified with `socket.socket` monkeypatched to raise.
  - AST forbidden-import/call scan PASS (`urllib`, `http`, `socket`, `subprocess`, `shutil`, `ftplib`, `requests`, `httpx`, `eval`, `exec`, `os.system`, `os.popen`).
  - Secret-pattern grep across `brain/` and `docs/PHASE_1/`: **zero secrets found**.
  - Immutable `PolicyAuditRecord` and `ToolAuditRecord` ledgers; privilege/Vault/credential/network/shell escalation tool IDs denied (`PRIVILEGE_ESCALATION_DENIED`).
  - Shell injection, path traversal, NUL byte, drive-letter, and absolute path rejection.
  - `PrivacyClass.VAULT` excluded from `ContextBuilder` (even with `include_private=True`) and rejected by `MemoryStore.admit`.
  - Local JSON memory export/import protected by canonical SHA-256 checksum and `local_only=true` check (`MEMORY_IMPORT_INVALID`).
- **Open / Unresolved Security Risks:**
  - Pure Python `ThreadPoolExecutor.shutdown(wait=False)` cannot forcibly kill a misbehaving Python thread on timeout; OS process isolation is required in Phase 2.
  - Real encryption-at-rest (`MemoryStore` / Android Keystore) is deferred to Phase 2.
  - Repository branch protection, CI, and automated secret scanning remain unconfigured (`.git` absent in this workspace).


## Terminal and Git security boundary — JREQ-081 (PLANNED)

- Terminal text is parsed into typed action IDs; no arbitrary shell, shell chaining, pipelines, redirection, substitutions, `su`, root, package manager or executable download.
- Workspace paths are canonicalized and scoped; reject traversal, symlink escape, absolute outside paths, NUL, oversized files and unbounded recursion/output.
- A separate Git credential broker may provide a narrow short-lived token capability only to the approved Git transport adapter. The terminal, Python code runner and local model never receive credentials.
- Restrict remote identity to `thevloger2024/JARVIS`; reject any other URL/owner/repository. No other MARK repository is to be enumerated, queried or modified.
- No Git remote operation until a Git-only network route, TLS/SSH validation and the INTERNET manifest change receive their own review. The current offline app baseline is unchanged by this plan.
- An Android isolated process is only a candidate boundary. Require adversarial tests for IPC, file handles, credential non-disclosure, path escape, process lifetime, quotas and cancellation before trusting it.
- No token/private key in command history, logs, crash reports, source code or SBOM artifacts. Log only redacted operation metadata and result identifiers.
