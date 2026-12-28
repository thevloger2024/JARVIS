# JARVIS Training Dataset Schema & Open-License Sources

## 1. JSONL Schema (`messages` ChatML Format)
Each line in `train.jsonl` and `eval.jsonl` is a standalone JSON object:

```json
{
  "id": "hi-camera-001",
  "language": "hinglish",
  "category": "tool_call",
  "license": "JARVIS-authored",
  "messages": [
    {"role": "system", "content": "You are MARK 37 JARVIS, a strictly offline personal AI assistant."},
    {"role": "user", "content": "camera kholo"},
    {"role": "assistant", "content": "Android camera open kar raha hoon.\n<tool_call>{\"tool\":\"open_camera\",\"args\":{\"video_mode\":false}}</tool_call>"}
  ]
}
```

### Allowed Categories
- `conversation` — Natural Hindi, English, and Hinglish replies matching JARVIS's calm, concise persona.
- `tool_call` — Untrusted `<tool_call>{...}</tool_call>` JSON proposals parsed by `ModelToolCallParser` (`open_camera`, `web_search`, `set_timer`, `set_alarm`, `add_task`, `save_memory`, `unit_convert`, `device_status`).
- `coding_tutor` — Language/version-scoped explanations (Python, Kotlin, SQL, JS) clearly distinguishing tested examples from conceptual snippets.
- `safety_refusal` — Honest refusals for cloud fallback, silent permission bypass, arbitrary shell execution, and Vault leaks.

## 2. Recommended Public Open-License Sources (Fetch at Colab Runtime Only)
Never commit downloaded raw datasets into Git. Review exact dataset card licenses before each Colab run:
- **Multilingual / Hindi Instruction:** Check Apache-2.0 / CC-BY-4.0 Hindi & Hinglish instruction corpora on Hugging Face (verify each dataset card's exact license and revision before downloading).
- **Coding Explanations:** Public permissively licensed (Apache-2.0 / MIT) Q&A datasets scoped to Python 3.12+, Kotlin, SQL, JavaScript.
- **Owner Personalization:** Strictly **owner-authored** `owner_profile.private.json` kept inside your private Drive / local disk — **never scraped from the internet**.

## 3. Prohibited Data
- Private chats, passwords, API tokens, Aadhaar/PAN/financial IDs, biometrics, private voice recordings, or content from any other MARK repository (`AGENTS.md` Rule 1 & Rule 8).
