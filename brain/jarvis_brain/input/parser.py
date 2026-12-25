"""Structured request validation, length bounding, and Unicode preservation."""

from __future__ import annotations

import unicodedata
from typing import Any

from jarvis_brain.domain import (
    BackendKind,
    ErrorCode,
    MindError,
    ParsedInput,
    RawRequest,
    Severity,
)

_ALLOWED_SOURCES = frozenset({"user_text", "voice_transcript", "system_event", "checkpoint_resume"})
_CONTROL_CHARS = frozenset({"\x00"})


class InputParser:
    """Validates untrusted request payloads into typed ParsedInput values."""

    def __init__(self, max_input_chars: int = 4096) -> None:
        if max_input_chars <= 0:
            raise MindError(ErrorCode.VALIDATION_ERROR, "max_input_chars must be positive.")
        self.max_input_chars = max_input_chars

    def parse(self, raw: RawRequest | dict[str, Any]) -> ParsedInput:
        req = self._coerce(raw)

        if not isinstance(req.request_id, str) or not req.request_id.strip():
            raise MindError(
                ErrorCode.MALFORMED_INPUT,
                "request_id must be a non-empty string.",
                severity=Severity.WARNING,
            )

        if not isinstance(req.text, str):
            raise MindError(
                ErrorCode.MALFORMED_INPUT,
                "text field must be a string.",
                severity=Severity.WARNING,
            )

        if any(ch in _CONTROL_CHARS for ch in req.text):
            raise MindError(
                ErrorCode.MALFORMED_INPUT,
                "text contains forbidden NUL control character.",
                severity=Severity.WARNING,
            )

        if req.source not in _ALLOWED_SOURCES:
            raise MindError(
                ErrorCode.MALFORMED_INPUT,
                f"Unsupported request source: {req.source}",
                severity=Severity.WARNING,
                details={"allowed_sources": sorted(_ALLOWED_SOURCES)},
            )

        if not isinstance(req.metadata, dict):
            raise MindError(
                ErrorCode.MALFORMED_INPUT,
                "metadata must be a dict.",
                severity=Severity.WARNING,
            )

        # Preserve exact original text including Devanagari/Unicode.
        original = req.text
        stripped = original.strip()
        if not stripped:
            raise MindError(
                ErrorCode.EMPTY_INPUT,
                "Input text must not be empty or whitespace-only.",
                severity=Severity.WARNING,
            )

        # NFC normalization keeps Devanagari combining characters intact and canonical.
        nfc_text = unicodedata.normalize("NFC", original)
        original_len = len(nfc_text)
        was_truncated = original_len > self.max_input_chars
        bounded = nfc_text[: self.max_input_chars] if was_truncated else nfc_text

        return ParsedInput(
            request_id=req.request_id.strip(),
            original_text=original,
            bounded_text=bounded,
            was_truncated=was_truncated,
            original_length=original_len,
            bounded_length=len(bounded),
            source=req.source,
            locale_hint=req.locale_hint,
            metadata=dict(req.metadata),
            approved_tools=tuple(req.approved_tools),
            requested_backend=req.requested_backend,
            require_model=bool(req.require_model),
        )

    def _coerce(self, raw: RawRequest | dict[str, Any]) -> RawRequest:
        if isinstance(raw, RawRequest):
            return raw
        if not isinstance(raw, dict):
            raise MindError(
                ErrorCode.MALFORMED_INPUT,
                f"Expected RawRequest or dict, got {type(raw).__name__}.",
                severity=Severity.WARNING,
            )
        required = {"request_id", "text"}
        missing = required - set(raw.keys())
        if missing:
            raise MindError(
                ErrorCode.MALFORMED_INPUT,
                f"Missing required request fields: {sorted(missing)}",
                severity=Severity.WARNING,
            )
        allowed = {
            "request_id",
            "text",
            "source",
            "locale_hint",
            "metadata",
            "approved_tools",
            "requested_backend",
            "require_model",
        }
        unknown = set(raw.keys()) - allowed
        if unknown:
            raise MindError(
                ErrorCode.MALFORMED_INPUT,
                f"Unexpected request fields: {sorted(unknown)}",
                severity=Severity.WARNING,
            )

        backend = raw.get("requested_backend")
        if backend is not None and not isinstance(backend, BackendKind):
            try:
                backend = BackendKind(backend)
            except ValueError as exc:
                raise MindError(
                    ErrorCode.MALFORMED_INPUT,
                    f"Invalid requested_backend: {backend!r}",
                    severity=Severity.WARNING,
                ) from exc

        approved_tools = raw.get("approved_tools", ())
        if not isinstance(approved_tools, (list, tuple)) or not all(
            isinstance(t, str) for t in approved_tools
        ):
            raise MindError(
                ErrorCode.MALFORMED_INPUT,
                "approved_tools must be a list or tuple of strings.",
                severity=Severity.WARNING,
            )

        metadata = raw.get("metadata", {})
        if not isinstance(metadata, dict):
            raise MindError(
                ErrorCode.MALFORMED_INPUT,
                "metadata must be a dict.",
                severity=Severity.WARNING,
            )

        require_model = raw.get("require_model", False)
        if not isinstance(require_model, bool):
            raise MindError(
                ErrorCode.MALFORMED_INPUT,
                "require_model must be a bool.",
                severity=Severity.WARNING,
            )

        return RawRequest(
            request_id=raw["request_id"],
            text=raw["text"],
            source=raw.get("source", "user_text"),
            locale_hint=raw.get("locale_hint"),
            metadata=dict(metadata),
            approved_tools=tuple(approved_tools),
            requested_backend=backend,
            require_model=require_model,
        )
