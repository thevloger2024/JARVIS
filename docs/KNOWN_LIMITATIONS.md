# Known Limitations

1. Android/OEM may restrict always-on microphone, background services and locked-screen actions.
2. An app cannot self-grant runtime or special permissions.
3. Doze can defer CPU/network/jobs/alarms.
4. An ordinary app cannot promise a full device reboot.
5. Absolute zero bugs cannot be guaranteed; use a strict release gate.
6. Historical vivo T1x specifications are not a current measured JARVIS device audit.
7. No AI model/runtime has been integrated.
8. Research counts cover only the reconstructed 2026-12-24 session; older raw visit logs are unavailable.
9. Some Android pages were search-result-only, not full opened pages.
10. Research candidates are not license-cleared or phone-benchmarked.
11. No build/lint/unit/instrumentation/device tests have run because app source does not exist.


12. The coding-language catalog is not executable language support: all listed packs are L0 / catalog-only until versioned tools and tests are verified.
13. No local code-capable AI model, language server, parser, compiler/interpreter, formatter, linter, debugger or code-execution sandbox has been approved or installed.
14. Code-writing and coding-experience features remain PLANNED; no language mastery or coding task success is claimed.
15. A-07 cannot promise support for every language/version/framework. Capability is scoped and evidence-backed per pack, dialect and toolchain.

## Status correction — 2026-12-27 (UTC)
- Supersedes the bootstrap wording in items 7 and 11 above: native Android app source (`app/`) and pure-Python contract tests (`brain/tests/`, `voice-kit/python/tests/`, `toolchains/python/tests/`) now exist. Temporary local Mithi Tiny v1 (`satvik`) TTS integration exists in source; no local LLM model weights, permanent `ASSET-007` synthesis backend, or code-execution sandbox are installed/verified.
- Physical POCO M6 5G installation, playback, RAM, thermal, and battery tests remain **NOT RUN**.
- Release signing is intentionally unassigned until an owner-controlled release keystore is configured.