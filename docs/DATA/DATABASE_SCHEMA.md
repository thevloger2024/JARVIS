# Local Database / Storage Schema Plan
Status: NOT STARTED; no database library selected or installed.

## Logical entities
| Entity | Key fields (logical only) | Sensitivity |
|---|---|---|
| OwnerPreference | key, value, updated_at | Private |
| Conversation | id, created_at, language, retention_state | Private |
| Message | id, conversation_id, role, content_ref, created_at | Highly private |
| Task | id, type, state, priority, checkpoint_ref, timestamps | Internal/private |
| TaskEvent | id, task_id, event_type, redacted_payload, timestamp | Internal |
| AgentDefinition | agent_id, role, enabled_state, policy_ref | Internal |
| AgentRun | run_id, agent_id, task_id, status, duration, resource_summary | Internal |
| ModelManifest | model_id, exact_version, source, license_ref, hash, size, state | Public/internal metadata |
| PermissionSnapshot | permission_id, state, checked_at | Private metadata |
| NotificationRule | rule_id, category, priority, quiet_hours, privacy_mode | Private |
| NotificationEvent | event_id, source_id_hash, action_id, outcome, timestamp | Sensitive metadata |
| MemoryItem | id, owner_text_ref, source_ref, consent, retention | Private |
| AuditEvent | event_id, actor, action, file_refs, before_after_digest, timestamp | Internal |
| RecoveryCheckpoint | id, subsystem, state_ref, integrity_hash, created_at | Internal/private |
| VaultItem | id, encrypted_blob, metadata_minimized, created_at | Highly sensitive |

## Constraints
- This is a logical schema only; no table names, SQL, ORM or migration format is approved.
- Keep private bodies/content separate from general event metadata.
- Never persist permission secrets, passwords, tokens or raw biometric templates.
- Encryption, key management, backup, deletion and restore design must pass security review before implementation.
- Migrations must be versioned, tested on copies, backed up and reversible where possible.
- Provide owner export/delete controls and honest retention behavior.
