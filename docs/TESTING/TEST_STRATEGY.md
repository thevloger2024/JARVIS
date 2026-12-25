# Test Strategy

Unit: command parsing, language detection, permission policy, notification rules, agent routing, model manifest, power/reboot decisions, audit writer.
Integration: ASR→intent→action→TTS, model loading, notification listener/actions, service lifecycle, task checkpoint, DB, Git preflight, repair sandbox.
UI: every button/navigation path, offline/error/permission-denied/loading, Hindi/English/Hinglish text, TalkBack/font scaling.
Device: minimized/background/screen-off/locked/Doze/Battery Saver/OEM/process death/reboot/low RAM/storage/offline.
Security: secret redaction, no cloud fallback, least privilege, vault auth, lock-screen privacy, token safety.
Release: no known Critical/High issues; all required tests pass; actual-device evidence and rollback recorded.


## Tool-neutral native Android delivery tests — PLANNED

- Review the complete Android source tree, dependency/manifest/configuration changes and full diff before accepting any generated or authored code.
- Confirm native Kotlin/Jetpack Compose architecture, app ID, Android API, ABI and dependency/license pins.
- Run a clean reproducible build outside any browser preview; record wrapper command, tool versions and outputs.
- Validate UI states, navigation, Hindi/English/Hinglish layout, accessibility, font scaling and permission-denied fallbacks.
- Verify no hosted LLM inference, Gemini API, Firebase AI Logic, remote memory, analytics or hidden telemetry is present.
- Run network-blocked tests; local model failure must never trigger cloud fallback.
- Use only a JARVIS-owned feature branch. Review every changed path; never write directly to main or touch other MARK repositories.
- Test on emulator and actual target device separately. Emulator evidence is not physical-device proof.
- Google AI Studio prompt/use is ON HOLD under SRC-053. This section is tool-neutral and does not authorize prompts/access.

---

## Phase 1 Python Mind Test Execution Update — 2026-12-25 (UTC)

- **Command:** `python3 -m compileall -q brain/jarvis_brain brain/tests && python3 -m unittest discover -s brain/tests -q`
- **Result:** **`Ran 67 tests in 0.369s — OK`** (`P1-T01`–`P1-T50` plus 17 extended contract/security/persistence/metrics tests; **0 failed**).
- **A-07 isolation regression check:** `PYTHONPATH=toolchains/python/src/main/python python3 -m unittest toolchains/python/tests/test_python_probe.py -v` → **`Ran 1 test in 0.003s — OK`**.
- **Scope Caveat:** Real local LLM inference, native delegates (`CPU`/`GPU`/`NPU`), Android RSS/PSS, thermal, and battery tests on POCO M6 5G / 4 GB MediaTek hardware remain **`NOT RUN` / `BLOCKED`**. Container micro-benchmarks reflect desktop Python heap only.
