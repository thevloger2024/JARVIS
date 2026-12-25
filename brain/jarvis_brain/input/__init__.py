import time
import unicodedata
import uuid
from dataclasses import dataclass

from ..configuration import Limits
from ..contracts import BrainError, Code


@dataclass(frozen=True)
class Request:
    original: str
    normalized: str
    request_id: str
    created_at: float


def parse_request(payload: object, limits: Limits = Limits()) -> Request:
    if not isinstance(payload, dict) or set(payload) != {"text"} or not isinstance(payload["text"], str):
        raise BrainError(Code.INVALID_INPUT, "expected {'text': str}")
    text = payload["text"]
    if len(text) > limits.max_input_chars:
        raise BrainError(Code.INPUT_TOO_LONG, f"{len(text)} > {limits.max_input_chars}")
    if any(unicodedata.category(c) in ("Cs", "Cc") and c not in "\n\t\r" for c in text):
        raise BrainError(Code.INVALID_INPUT, "control or surrogate character")
    normalized = " ".join(unicodedata.normalize("NFC", text).split())
    if not normalized:
        raise BrainError(Code.INVALID_INPUT, "empty input")
    return Request(text, normalized, uuid.uuid4().hex, time.time())

# JarvisMind components (additive re-exports).
from .parser import InputParser  # noqa: E402,F401
