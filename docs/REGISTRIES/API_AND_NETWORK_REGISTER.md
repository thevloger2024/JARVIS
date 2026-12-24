# API and Network Register
Status: DENY-BY-DEFAULT; no application endpoint or remote inference route is approved.

| Route / class | Purpose | Data | Current approval |
|---|---|---|---|
| Hosted AI inference APIs | Inference/generation | Private prompt/audio/context | PROHIBITED |
| Silent cloud fallback | Fallback inference | Any owner content | PROHIBITED |
| Local model runtime | On-device inference | Local task input | PLANNED; not installed |
| Public web research by Mobius | User-requested information retrieval | Search query and public web requests | FUTURE FEATURE; destination, privacy and controls need design approval |
| GitHub API for own JARVIS repo | Own-repository sync and audit | Git metadata and approved source changes | PLANNED; token must remain protected |
| Android OS/system interfaces | Permissions, notifications, media and device capabilities | Minimum system data for active feature | OS/user permission and API policy required |
| Telemetry/analytics endpoints | Product analytics | Potential usage data | NONE APPROVED |

Every future network route needs exact host, method, TLS/auth strategy, data classification, retention, user trigger, permission, logging/redaction, offline behavior, allowlist owner and test. No inference data may be silently transmitted. Network tests must confirm blocked/offline behavior and ensure no hidden fallback.
