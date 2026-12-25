import re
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


class Broker:
    def __init__(self, policy: Policy):
        self.policy = policy
        self._tools: dict[str, Tool] = {}

    def register(self, tool: Tool) -> None:
        if not re.fullmatch(r"[a-z]+(\.[a-z_]+)+", tool.tool_id) or tool.tool_id in self._tools:
            raise ValueError("invalid or duplicate tool id")
        self._tools[tool.tool_id] = tool

    def call(self, tool_id: str, args: dict, approved: bool = False, cancel: CancelToken | None = None):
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
        return run_bounded(lambda: tool.handler(**args), tool.timeout_s, cancel or CancelToken())
