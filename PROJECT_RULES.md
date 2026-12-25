# JARVIS Project Rules

## Identity and isolation
JARVIS is fully independent. Do not copy/import/fork/merge/reuse code, data, assets, models, files, configuration, credentials, workflows or history from any other repository or MARK project. Existing repositories stay untouched. The owner-provided JARVIS blueprint and owner instructions are planning sources; implementation must be newly authored or based on separately licensed and approved dependencies.

## Product requirements
- Android first; Windows later.
- No external hosted AI inference API; no silent cloud fallback.
- Hindi, English and Hinglish for input, understanding, context, text and speech, including mixed-language sentences.
- ASSET-007 is the only allowed default Main Assistant voice reference. Do not fall back to generic system TTS, hosted TTS or alternate voices.
- Background/lock-screen behavior within Android/OEM limits and actual user-granted permissions.
- Read permitted incoming notifications and invoke only source-app/OS actions actually exposed.
- Send useful proactive JARVIS alerts without spamming.
- Power-first: sleep when idle, event wake, lazy model load/unload and measured resource use.
- Self-diagnostics, controlled self-repair, safe reboot/recovery and own-repo Git sync.
- Liquid Glass is a restrained surface material; no futuristic style.

## History
Every research/tool/source/model/decision/change/test/release is recorded. Every tiny file-level change updates the relevant plan/registry, changelog, audit and test history in the same commit/PR. History is append-only; corrections require a dated superseding entry.

## Truthfulness
Distinguish search snippets, opened pages, downloaded artifacts and executed tests. Do not invent source dates, versions, checksums, timestamps, tests, permissions or completion.


## Coding agent and language-pack boundary
- A-07 is the only specialist coding agent; the personal name remains unassigned.
- Code tools, language packs, models and sandboxes are separate components. Each requires exact version, provenance, license, resource and owner-approval records.
- Language support uses evidence-backed levels L0–L5 per language/version/dialect; a catalog entry is not working support.
- Code execution must be sandboxed, network-denied by default, path-limited, resource-bounded and unable to access credentials or the Vault.
- Only verified outcomes update the local coding experience ledger. No automatic model-weight training on private owner code.
- Tutor mode must support Hindi, English and Hinglish.
- The JARVIS coding agent may not inspect, modify, copy from or manage any other MARK repository.