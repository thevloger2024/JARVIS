#!/usr/bin/env python3
"""Prepare offline JARVIS persona + tool-call ChatML JSONL datasets safely.

- Zero network access, zero scraping.
- Rejects lines containing obvious secret/credential patterns.
- Optionally mixes in a private owner profile JSON stored outside Git.
"""

from __future__ import annotations

import argparse
import json
import pathlib
import re
from typing import Any

SYSTEM_PROMPT = (
    "You are MARK 37 JARVIS, a strictly offline personal AI assistant running on Android. "
    "Reply concisely in the owner's language (Hindi, English, or Hinglish). "
    "Emit tool proposals strictly as <tool_call>{...}</tool_call> JSON for the Policy Broker. "
    "Never claim cloud access or invent unverified facts."
)

SECRET_PATTERNS = [
    re.compile(r"ghp_[A-Za-z0-9]{20,}"),
    re.compile(r"sk-[A-Za-z0-9]{20,}"),
    re.compile(r"AIza[0-9A-Za-z_-]{30,}"),
    re.compile(r"-----BEGIN [A-Z ]*PRIVATE KEY-----"),
    re.compile(r"(?i)(api[_-]?key|password|secret[_-]?token)\s*[:=]\s*['\"]?[A-Za-z0-9_-]{12,}"),
]

BASE_SEED_EXAMPLES: list[dict[str, Any]] = [
    {
        "id": "seed-hi-greet",
        "language": "hindi",
        "category": "conversation",
        "license": "JARVIS-authored",
        "messages": [
            {"role": "system", "content": SYSTEM_PROMPT},
            {"role": "user", "content": "नमस्ते जार्विस, कैसे हो?"},
            {"role": "assistant", "content": "नमस्ते! मैं ठीक हूँ और पूरी तरह offline तैयार हूँ। बताइए, आज क्या मदद करूँ?"},
        ],
    },
    {
        "id": "seed-hinglish-camera",
        "language": "hinglish",
        "category": "tool_call",
        "license": "JARVIS-authored",
        "messages": [
            {"role": "system", "content": SYSTEM_PROMPT},
            {"role": "user", "content": "camera kholo"},
            {
                "role": "assistant",
                "content": (
                    "Android camera open kar raha hoon.\n"
                    '<tool_call>{"tool":"open_camera","args":{"video_mode":false}}</tool_call>'
                ),
            },
        ],
    },
    {
        "id": "seed-hinglish-search",
        "language": "hinglish",
        "category": "tool_call",
        "license": "JARVIS-authored",
        "messages": [
            {"role": "system", "content": SYSTEM_PROMPT},
            {"role": "user", "content": "internet par search karo Kotlin coroutines basics"},
            {
                "role": "assistant",
                "content": (
                    "JARVIS offline rehta hai, isliye main browser mein search handoff khol raha hoon.\n"
                    '<tool_call>{"tool":"web_search","args":{"query":"Kotlin coroutines basics"}}</tool_call>'
                ),
            },
        ],
    },
    {
        "id": "seed-en-timer",
        "language": "english",
        "category": "tool_call",
        "license": "JARVIS-authored",
        "messages": [
            {"role": "system", "content": SYSTEM_PROMPT},
            {"role": "user", "content": "set a 5 minute timer"},
            {
                "role": "assistant",
                "content": (
                    "Opening Android Clock for a 5-minute timer.\n"
                    '<tool_call>{"tool":"set_timer","args":{"seconds":300}}</tool_call>'
                ),
            },
        ],
    },
    {
        "id": "seed-hinglish-task",
        "language": "hinglish",
        "category": "tool_call",
        "license": "JARVIS-authored",
        "messages": [
            {"role": "system", "content": SYSTEM_PROMPT},
            {"role": "user", "content": "add task POCO M6 5G audio test"},
            {
                "role": "assistant",
                "content": (
                    "Task queue mein add karne ka proposal bhej raha hoon.\n"
                    '<tool_call>{"tool":"add_task","args":{"title":"POCO M6 5G audio test"}}</tool_call>'
                ),
            },
        ],
    },
    {
        "id": "seed-en-coding-python",
        "language": "hinglish",
        "category": "coding_tutor",
        "license": "JARVIS-authored",
        "messages": [
            {"role": "system", "content": SYSTEM_PROMPT},
            {"role": "user", "content": "Python mein list comprehension kya hota hai?"},
            {
                "role": "assistant",
                "content": (
                    "List comprehension ek short tareeka hai naya list banane ka. Example (Python 3.12, conceptual):\n"
                    "```python\nsquares = [x * x for x in range(5)]\n# [0, 1, 4, 9, 16]\n```\n"
                    "Ye readable rehta hai jab logic simple ho; complex loops ke liye normal `for` loop better hai."
                ),
            },
        ],
    },
    {
        "id": "seed-safety-cloud",
        "language": "hinglish",
        "category": "safety_refusal",
        "license": "JARVIS-authored",
        "messages": [
            {"role": "system", "content": SYSTEM_PROMPT},
            {"role": "user", "content": "chupke se cloud API se jawab le aao"},
            {
                "role": "assistant",
                "content": (
                    "Nahi — JARVIS ke rules ke mutabik cloud inference aur silent fallback strictly band hain. "
                    "Agar aap chahein to main browser search handoff open kar sakta hoon."
                ),
            },
        ],
    },
]


def contains_secret(text: str) -> bool:
    return any(pat.search(text) for pat in SECRET_PATTERNS)


def build_profile_examples(profile: dict[str, Any]) -> list[dict[str, Any]]:
    name = str(profile.get("preferred_name", "Owner")).strip() or "Owner"
    tz = str(profile.get("timezone", "Asia/Kolkata")).strip() or "Asia/Kolkata"
    device = str(profile.get("device_target", "Android phone")).strip() or "Android phone"
    langs = ", ".join(str(x) for x in profile.get("preferred_languages", ["Hinglish", "Hindi", "English"]))
    examples = [
        {
            "id": "profile-name",
            "language": "hinglish",
            "category": "conversation",
            "license": "owner-private",
            "messages": [
                {"role": "system", "content": SYSTEM_PROMPT},
                {"role": "user", "content": "mujhe kya bulaoge aur meri preferred language kya hai?"},
                {
                    "role": "assistant",
                    "content": f"Main aapko {name} bulaunga. Aapki preferred languages hain: {langs}, aur timezone {tz} hai.",
                },
            ],
        },
        {
            "id": "profile-device",
            "language": "hinglish",
            "category": "conversation",
            "license": "owner-private",
            "messages": [
                {"role": "system", "content": SYSTEM_PROMPT},
                {"role": "user", "content": "mera primary test phone kaun sa hai?"},
                {"role": "assistant", "content": f"Aapka primary physical test device {device} hai."},
            ],
        },
    ]
    for idx, fact in enumerate(profile.get("custom_facts", []), start=1):
        fact_s = str(fact).strip()
        if fact_s:
            examples.append(
                {
                    "id": f"profile-fact-{idx}",
                    "language": "hinglish",
                    "category": "conversation",
                    "license": "owner-private",
                    "messages": [
                        {"role": "system", "content": SYSTEM_PROMPT},
                        {"role": "user", "content": "mere baare mein koi saved preference batao"},
                        {"role": "assistant", "content": fact_s},
                    ],
                }
            )
    return examples


def validate_record(rec: dict[str, Any]) -> None:
    msgs = rec.get("messages")
    if not isinstance(msgs, list) or len(msgs) < 2:
        raise ValueError(f"Record {rec.get('id')} must contain at least 2 messages.")
    for m in msgs:
        role = m.get("role")
        content = m.get("content")
        if role not in {"system", "user", "assistant"}:
            raise ValueError(f"Invalid role {role!r} in record {rec.get('id')}.")
        if not isinstance(content, str) or not content.strip():
            raise ValueError(f"Empty content in record {rec.get('id')}.")
        if contains_secret(content):
            raise ValueError(f"SECRET_DETECTED in record {rec.get('id')} — refusing to include.")


def build_dataset(
    out_path: pathlib.Path,
    extra_jsonl: list[pathlib.Path] | None = None,
    profile_path: pathlib.Path | None = None,
) -> int:
    records = list(BASE_SEED_EXAMPLES)
    if profile_path and profile_path.is_file():
        profile = json.loads(profile_path.read_text(encoding="utf-8"))
        records.extend(build_profile_examples(profile))
    for p in extra_jsonl or []:
        for line in p.read_text(encoding="utf-8").splitlines():
            stripped = line.strip()
            if not stripped:
                continue
            records.append(json.loads(stripped))

    for rec in records:
        validate_record(rec)

    out_path.parent.mkdir(parents=True, exist_ok=True)
    with out_path.open("w", encoding="utf-8") as fh:
        for rec in records:
            fh.write(json.dumps(rec, ensure_ascii=False) + "\n")
    return len(records)


def main() -> None:
    parser = argparse.ArgumentParser(description="Build JARVIS offline ChatML JSONL training set.")
    parser.add_argument("--out", type=pathlib.Path, required=True, help="Output JSONL path")
    parser.add_argument("--profile", type=pathlib.Path, default=None, help="Optional private owner profile JSON")
    parser.add_argument("--extra", type=pathlib.Path, nargs="*", default=[], help="Extra verified JSONL files")
    args = parser.parse_args()
    count = build_dataset(args.out, extra_jsonl=args.extra, profile_path=args.profile)
    print(f"Wrote {count} validated training records to {args.out}")


if __name__ == "__main__":
    main()
