# JARVIS Repository and Git Policy

Only https://github.com/thevloger2024/JARVIS is in scope.
- Inspect branch/status/diff before changes.
- Fetch may inspect remote state; pull must preview local modifications/divergence.
- Never force-push, hard reset, delete unknown branches or overwrite.
- Use dedicated branch; tests and docs before commit/push.
- Push only tested JARVIS-owned branches.
- Main/release merge requires owner approval.
- Keep credentials protected; never in source/logs.
- Record exact changed paths, branch, commit SHA, PR and tests.


## Terminal/Git workflow extension — JREQ-081 (PLANNED)

- The planned Developer Environment is a typed allowlisted command console, not an unrestricted shell. It may operate only on the canonical `thevloger2024/JARVIS` checkout.
- Keep the live worktree and `.git` data in JARVIS app-private storage. SAF is for explicit import/export, not assumed to be a fully POSIX-capable live checkout.
- Fetch is a read-only remote update and must not change the worktree. Pull must preview incoming/outgoing commits and local modifications first; default to fast-forward-only on a clean tree. Dirty/divergent/conflict states stop until the owner selects a safe action.
- Stage only reviewed paths. Commit requires exact staged diff, relevant tests and secret scan. Push only a tested, approved JARVIS feature branch; never force-push. PR creation is allowed only after remote SHA verification; auto-merge is prohibited.
- GitHub App / short-lived least-privilege auth is preferred. Credentials never appear in terminal input/history, process arguments, environment dumps, project files or logs.
- Any future INTERNET manifest change and Git-only endpoint policy require a separate reviewed change. Do not infer remote sync from the existence of a terminal screen.
