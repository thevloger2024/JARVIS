import re
import threading
import time
from dataclasses import dataclass
from typing import Callable

from ..contracts import BrainError, Code
from ..planning import CancelToken, run_bounded
from ..policy import Policy, Risk


def safe_relative_path(value: str) -> str:
    parts = value.replace("\\", "/").split("/")
    if (not value or "\0" in value or value.startswith(("/", "\\", "~"))
            or ".." in parts or re.match(r"^[A-Za-z]:", value)):
        raise BrainError(Code.INVALID_ARGUMENTS, "unsafe path")
    return value


@dataclass(frozen=True)
class Tool:
    tool_id: str
    schema: dict[str, type]
    handler: Callable[..., object]
    risk: Risk = Risk.LOW
    permissions: frozenset[str] = frozenset()
    path_args: frozenset[str] = frozenset()
    timeout_s: float = 10.0


@dataclass(frozen=True)
class ToolAuditRecord:
    tool_id: str
    outcome: str
    code: str
    duration_ms: int


class Broker:
    """Allowlisted executor with redacted, in-memory outcome auditing."""

    def __init__(self, policy: Policy):
        self.policy = policy
        self._tools: dict[str, Tool] = {}
        self.audit: list[ToolAuditRecord] = []
        self._audit_lock = threading.Lock()
        self._registry_lock = threading.RLock()

    def _record(self, tool_id: str, outcome: str, code: str, started: float) -> None:
        record = ToolAuditRecord(
            tool_id=tool_id[:80],
            outcome=outcome,
            code=code,
            duration_ms=max(0, int((time.monotonic() - started) * 1000)),
        )
        with self._audit_lock:
            self.audit.append(record)

    def register(self, tool: Tool) -> None:
        if (not re.fullmatch(r"[a-z]+(\.[a-z_]+)+", tool.tool_id)
                or tool.timeout_s <= 0 or set(tool.path_args) - set(tool.schema)):
            raise ValueError("invalid tool declaration")
        with self._registry_lock:
            if tool.tool_id in self._tools:
                raise ValueError("duplicate tool id")
            self._tools[tool.tool_id] = tool

    def call(self, tool_id: str, args: dict, approved: bool = False, cancel: CancelToken | None = None):
        with self._registry_lock:
            tool = self._tools.get(tool_id) if isinstance(tool_id, str) else None
        if tool is None:
            raise BrainError(Code.UNKNOWN_TOOL, repr(tool_id)[:80], False)
        if (not isinstance(args, dict) or set(args) != set(tool.schema)
                or any(type(args[k]) is not t for k, t in tool.schema.items())):
            raise BrainError(Code.INVALID_ARGUMENTS, "schema mismatch")
        for name in tool.path_args:
            safe_relative_path(args[name])
        decision = self.policy.evaluate(tool_id, tool.permissions, tool.risk, approved)
        if not decision.allowed:
            raise BrainError(Code.POLICY_DENIED, decision.reason, False)

        started = time.monotonic()
        try:
            result = run_bounded(lambda: tool.handler(**args), tool.timeout_s, cancel or CancelToken())
        except BrainError as exc:
            self._record(tool_id, "failed", exc.code.value, started)
            raise
        except Exception as exc:
            self._record(tool_id, "failed", Code.TOOL_EXECUTION_FAILED.value, started)
            raise BrainError(Code.TOOL_EXECUTION_FAILED, type(exc).__name__) from None
        self._record(tool_id, "success", "OK", started)
        return result

# JarvisMind components (additive re-exports).
from .broker import ToolBroker, ToolSpec, build_default_broker  # noqa: E402,F401
