# Diagnostics / Recovery / Self-Repair Tree
Status: PLANNED; no recovery code exists.

~~~text
RECOVERY CONTROLLER
├── Trigger validation and owner/task context
├── Capture privacy-redacted health snapshot
├── Save safe task/conversation checkpoints
├── Diagnose and isolate unhealthy component
├── Choose least-destructive action
│   ├── R1: restart faulty in-process component
│   ├── R2: reload affected model/runtime
│   ├── R3: restart JARVIS-owned service where Android permits
│   ├── R4: enter safe degraded mode and notify owner
│   └── R5: separate self-repair proposal; never implicit
├── Run post-recovery health checks
├── Restore only verified safe checkpoints
├── Resume only safe/retryable tasks
└── Write append-only recovery report and audit
~~~

## Self-repair boundary
Collect minimum diagnostics → reproduce → root-cause proposal → isolated branch/worktree → minimal change → update plans/registries/logs → build/lint/unit/integration/regression/security tests → diff and rollback plan → push tested branch → open PR. Owner approval is required for main/release merges, credentials, encryption, vault, permissions, data migrations, destructive operations and other high-risk changes.

## Never do as a reboot shortcut
No factory reset, phone reboot promise, wipe, reinstall, database reset, blind pull, force push, automatic mass model update or deletion of unknown user work. A normal Android app cannot guarantee a whole-device reboot.
