from dataclasses import dataclass
from enum import Enum

from ..contracts import BrainError, Code


class Status(str, Enum):
    OK = "ok"
    FAILED = "failed"
    UNAVAILABLE = "unavailable"
    UNSUPPORTED = "unsupported"
    CANCELLED = "cancelled"


@dataclass(frozen=True)
class Response:
    request_id: str
    status: Status
    text: str
    code: str | None = None
    sources: tuple[str, ...] = ()
    uncertain: bool = False


def validate(response: Response, max_chars: int) -> Response:
    if (not isinstance(response.text, str) or len(response.text) > max_chars
            or (response.status is Status.OK and (response.code or not response.text))):
        raise BrainError(Code.INVALID_OUTPUT)
    return response

# JarvisMind components (additive re-exports).
from .formatter import OutputFormatter  # noqa: E402,F401
