# Permission Registry
Status: PLANNED; no AndroidManifest.xml, runtime permission code or device grant has been created.

| Permission ID | Capability | Access type | Current state | Required evidence |
|---|---|---|---|---|
| PERM-001 | Microphone | Runtime | NOT_REQUESTED | Purpose, Android-version behavior, grant/deny/revoke tests |
| PERM-002 | Camera | Runtime | NOT_REQUESTED | Implemented camera feature and lifecycle/privacy tests |
| PERM-003 | Location | Runtime; background separately reviewed | NOT_REQUESTED | Foreground/background purpose and fallback tests |
| PERM-004 | Contacts | Runtime | NOT_REQUESTED | Minimal contact resolution behavior |
| PERM-005 | Phone/call | API/restriction dependent | NOT_REQUESTED | Supported use case and policy review |
| PERM-006 | Outgoing notifications | Runtime/version dependent | NOT_REQUESTED | Notification permission and denial fallback |
| PERM-007 | Notification listener | Special user Settings access | NOT_ENABLED | User education, secure handling and revoke test |
| PERM-008 | Accessibility service | Special user Settings access | NOT_ENABLED | Explicit automation purpose and Play/policy review |
| PERM-009 | Exact alarm | Special access/version dependent | NOT_REQUESTED | Prove exact timing is essential |
| PERM-010 | Background location | Special access/version dependent | NOT_REQUESTED | Separate necessity and policy review |
| PERM-011 | Display over other apps | Special access | NOT_REQUESTED | UX justification and abuse review |
| PERM-012 | Battery optimization exemption | Special access / policy constrained | NOT_REQUESTED | Measured necessity; never assume grant |
| PERM-013 | Biometric/device credential | Android system prompt | NOT_CONFIGURED | Vault implementation and security review |
| PERM-014 | User-selected media/files | System picker / scoped access | NOT_REQUESTED | Selected-file handling and deletion tests |

The authoritative functional matrix is ANDROID/PERMISSION_MATRIX.md and TREES/PERMISSION_CAPABILITY_TREE.md. Never request access before the associated feature exists; do not infer permission state from a plan.


## Portable storage and voice enrollment additions — PLANNED (2026-12-25)

| Permission ID | Capability | Access type | Current state | Required evidence |
|---|---|---|---|---|
| PERM-015 | User-selected portable JARVIS folder | Storage Access Framework directory URI / persistable URI grant where supported | NOT_SELECTED | SAF picker, API/OEM restrictions, URI revoke/reboot, read-only/full/ejected/corrupt card tests |
| PERM-016 | Owner voice enrollment | RECORD_AUDIO runtime permission for a visible, user-started session | NOT_REQUESTED | Consent UI, visible mic state, grant/deny/revoke, raw-audio deletion and encrypted template tests |
| PERM-017 | Portable profile restore | App-mediated user unlock; no broad OS permission | NOT_CONFIGURED | Cryptography review, wrong-unlock handling, no Keystore private-key export and cross-device restore tests |

Do not add MANAGE_EXTERNAL_STORAGE merely to avoid SAF. Do not ask for microphone permission on first launch; ask only when the owner deliberately starts voice enrollment or push-to-talk. A user-selected folder is not unrestricted access to the SD-card root.
