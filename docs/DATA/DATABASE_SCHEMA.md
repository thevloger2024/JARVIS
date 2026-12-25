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


## Portable profile and SD-card records — PLANNED (2026-12-25)

The following are logical entities only; no SQL/ORM/database has been selected. They extend the card and device/voice requirements without storing raw biometric data.

| Entity | Logical fields | Sensitivity |
|---|---|---|
| PortableArchiveManifest | schema_version, archive_id, created_at, app_compatibility, integrity_manifest_ref | Internal metadata |
| PortableSyncJournal | journal_id, archive_id, transaction_id, operation, source_hash, target_hash, state, timestamp | Private metadata |
| DeviceInstallation | installation_uuid, owner_label, public_key_fingerprint, device_model, os_api, abi, first_seen, last_seen, trust_state | Private metadata |
| SpeakerProfile | profile_id, encrypted_template_ref, model_id, model_version, enrollment_time, consent_ref, status, delete_state | Highly sensitive |
| VoiceAssetManifest | voice_asset_id, source_url, repository_id, revision, creator, license_ref, sha256, size_bytes, languages, runtime_compatibility | Public metadata |
| ModelArtifactManifest | model_id, revision, tokenizer_ref, format, quantization, license_ref, sha256, size_bytes, memory_profile, runtime_id | Public/internal metadata |
| APKReleaseArtifact | version_name, version_code, signing_fingerprint, sha256, release_ref, card_copy_ref, build_provenance | Public release metadata |

Constraints:
- Never store IMEI, serial, Wi-Fi MAC or phone number as an installation ID.
- Never store a Keystore private key, unlock secret, raw voice recording or speaker embedding in plaintext on the card or in Git.
- Use a random per-installation identifier and store only the public key fingerprint in the portable registry.
- A device-bound encrypted speaker profile cannot be assumed portable to another handset. Portable restore requires a separately reviewed user-unlocked encryption design.
- The SD card is the durable portable archive. Any internal active cache must be marked UNSYNCED while the card is unavailable and reconciled with journal/checksum validation.
- APK copy on the card is an installer artifact; Android app data/permissions are created on each device through the OS install/permission flow.
