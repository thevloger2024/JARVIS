"""Untrusted model output parser for structured local tool proposals.

Model text is strictly untrusted data and NEVER execution authority.
This parser extracts optional <tool_call>{...}</tool_call> JSON proposals,
enforces size/format limits, rejects malformed payloads, and returns typed
proposals for downstream Policy + ToolBroker evaluation.
"""

from __future__ import annotations

import json
import re
from dataclasses import dataclass
from typing import Any

_TOOL_CALL_RE = re.compile(r"<tool_call>\s*(\{.*?\})\s*</tool_call>", re.DOTALL)
_TOOL_ID_RE = re.compile(r"^[a-z][a-z0-9_]*(\.[a-z][a-z0-9_]*)+$")
_MAX_TOOL_JSON_BYTES = 8192
_MAX_TOOL_CALLS = 4


@dataclass(frozen=True)
class ParsedToolCall:
    tool_id: str
    arguments: dict[str, Any]


@dataclass(frozen=True)
class ParsedModelOutput:
    clean_text: str
    tool_calls: tuple[ParsedToolCall, ...]
    rejected_blocks: int = 0


def parse_model_output(raw_text: str) -> ParsedModelOutput:
    """Extract well-formed typed tool proposals while preserving clean assistant text."""
    if not isinstance(raw_text, str):
        raise ValueError("raw_text must be a string")

    proposals: list[ParsedToolCall] = []
    rejected = 0

    for match in _TOOL_CALL_RE.finditer(raw_text):
        blob = match.group(1)
        if len(proposals) >= _MAX_TOOL_CALLS:
            rejected += 1
            continue
        if len(blob.encode("utf-8")) > _MAX_TOOL_JSON_BYTES:
            rejected += 1
            continue
        try:
            data = json.loads(blob)
        except ValueError:
            rejected += 1
            continue
        if not isinstance(data, dict):
            rejected += 1
            continue
        tool_id = data.get("tool_id")
        arguments = data.get("arguments", {})
        if (
            not isinstance(tool_id, str)
            or not _TOOL_ID_RE.match(tool_id)
            or not isinstance(arguments, dict)
        ):
            rejected += 1
            continue
        proposals.append(ParsedToolCall(tool_id=tool_id, arguments=dict(arguments)))

    clean = _TOOL_CALL_RE.sub("", raw_text).strip()
    return ParsedModelOutput(
        clean_text=clean,
        tool_calls=tuple(proposals),
        rejected_blocks=rejected,
    )
