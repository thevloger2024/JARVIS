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


## Google AI Studio — development-time only
Google AI Studio Build mode is recorded as a developer-authoring route, not an application network route. It may be used to generate/review source and preview builds in the development environment. It is not bundled as the installed app's inference engine.

The initial Android app baseline must not contain Firebase AI Logic, Gemini API calls, Firestore, Firebase Auth, Cloud Run, cloud memory, product analytics or silent telemetry. The product's hosted-inference and silent-fallback routes remain PROHIBITED. Any future non-inference network feature still needs a separate owner-approved route, destination, purpose, minimum data, policy and offline test.


## Coding toolchain packaging and execution boundary

- Build-time dependencies may be resolved from reviewed Gradle/Maven repositories during a reproducible developer build; record exact versions, licenses, hashes and SBOM. This is not an app runtime endpoint.
- The shipped app must not perform arbitrary pip/npm/cargo or executable/native library downloads. Runtime code/package acquisition is DENY by default and requires a separate policy/security review.
- User-authored scripts are explicit, local, bounded interpreter jobs only after the execution sandbox is proven. They receive no ambient Android permissions, private Vault access, credentials or unrestricted network.
- NDK/CMake builds are developer/build-host operations. Do not download or compile arbitrary native libraries in the shipped app.
- Google AI Studio is an age-gated development service (18+); it is not an app route and is not a runtime dependency. The current implementation contract remains tool-neutral.


## Proposed route — JREQ-081 (NOT APPROVED / NOT IMPLEMENTED)

| Route | Purpose | Data allowed | Permission / auth | State |
|---|---|---|---|---|
| GitHub Git transport for `thevloger2024/JARVIS` only | Owner-triggered fetch/pull/push and PR metadata | Git objects/refs and explicitly approved PR metadata for JARVIS only; never chat, Vault, audio, memory or unrelated files | Future INTERNET manifest permission; TLS/SSH verification; least-privilege GitHub App token; owner approval | PLANNED; no route or permission added |

This is not a hosted AI inference endpoint. Do not activate the route until exact host/method/schema, token lifecycle, repository grant, quotas, redaction, offline behavior, SBOM and tests are approved. The app manifest currently continues to omit INTERNET.


## Optional HeyGen TTS route — JREQ-082 (NOT APPROVED / DISABLED)

| Route | Purpose | Data allowed if separately approved | Permission / auth | State |
|---|---|---|---|---|
| HTTPS POST `https://api.heygen.com/v3/models/audio/tts` | Generate speech from AI-prepared response text in the selected private voice | Explicitly selected response text, requested language tag and private voice ID; no memory/Vault/files/credentials or unrelated chat context | Server-side HeyGen API key in a secret manager; explicit cloud-TTS opt-in AND explicit external-text opt-in; TLS; user-visible notice and retention controls | IMPLEMENTED CLIENT ADAPTER / ROUTE NOT APPROVED; disabled by default; Android INTERNET permission absent |

The API key and private voice ID are never stored in Git or an APK. The optional provider code does not alter the offline Main Assistant and must not be attached to the existing offline-only VoiceKit provider. No live API call was made as part of this change. Activation requires a separate owner approval of the exact text/data transmission, service terms, retention, cost and Android network/security design.
