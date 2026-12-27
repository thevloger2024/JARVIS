# Data Lineage Register
Status: PLANNED; no app database, data pipeline or model training exists.

| Data ID | Data class | Origin | Intended local use | Network/log boundary | Status |
|---|---|---|---|---|---|
| DATA-001 | Owner preferences | Explicit UI input | Language/theme/power settings | No remote sync by default | PLANNED |
| DATA-002 | Conversation/transcript | Owner interaction | Context under owner control | No hosted inference; redact logs | PLANNED |
| DATA-003 | Voice/audio | Explicit mic session | Local ASR/TTS pipeline | Do not upload; never log raw samples | PLANNED |
| DATA-004 | User files | System picker | Requested document/media task | Local selected file only | PLANNED |
| DATA-005 | Location | Android location provider | Explicit location/travel task | Minimize precision and retention | PLANNED |
| DATA-006 | Notification content | User-enabled listener | User-requested read/action | Sensitive; no generic body logging | PLANNED |
| DATA-007 | Model artifacts | Approved publisher/source | Local model inference | No artifact without license/hash/approval | NOT_APPROVED |
| DATA-008 | Training/fine-tuning data | Not defined | None | No collection/training without consent/license review | NOT_STARTED |
| DATA-009 | Audit/diagnostic data | Local JARVIS events | Traceability and recovery | Redact secret/private content | PLANNED |
| DATA-010 | Vault content | Owner-authored/selected | Secure local vault | Separate access; never ordinary logs | PLANNED |

Every record must add source, purpose, legal/consent basis, transformation, owner controls, retention/deletion, backups, encryption, access boundary, downstream consumers and tests. No user audio/biometric data or secrets are committed to public Git.

| DATA-011 | Temporary TTS weights & frontend lexicons (`Oomni/mithi-tiny@b56ed156` + `Oomni/mithi-tiny-demo@3638bcfb`) & synthesized PCM output | Pinned HuggingFace build-time download verified by SHA-256 (`prepareMithiTinyAssets`) | Local in-process CPU synthesis (`MithiOrtEngine`) → ephemeral `AudioTrack` playback; zero telemetry (`TelemetryInitializer` stripped), zero network permissions, zero raw audio disk persistence | Offline-only; no raw speech telemetry or cloud transmission | `IMPLEMENTED_IN_DEBUG_APK` |

