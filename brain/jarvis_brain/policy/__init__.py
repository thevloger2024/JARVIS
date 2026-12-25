from dataclasses import dataclass
from enum import IntEnum


class Risk(IntEnum):
    LOW = 0
    MEDIUM = 1
    HIGH = 2


@dataclass(frozen=True)
class Decision:
    allowed: bool
    reason: str


class Policy:
    """Deny by default. Grants and approvals come from the host, never from model output."""

    def __init__(self, grants: frozenset[str] = frozenset()):
        self._grants = frozenset(grants)
        self.audit: list[tuple[str, bool, str]] = []

    def evaluate(self, tool_id: str, permissions: frozenset[str], risk: Risk, approved: bool) -> Decision:
        missing = permissions - self._grants
        if missing:
            decision = Decision(False, f"missing permission: {', '.join(sorted(missing))}")
        elif risk >= Risk.HIGH and approved is not True:
            decision = Decision(False, "explicit approval required")
        else:
            decision = Decision(True, "allowed")
        self.audit.append((tool_id, decision.allowed, decision.reason))
        return decision

# JarvisMind components (additive re-exports).
from .evaluator import PolicyEvaluator  # noqa: E402,F401
