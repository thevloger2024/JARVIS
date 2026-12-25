"""Controlled specialist agent framework with capability limits and supervisor audit."""

from __future__ import annotations

import time
from dataclasses import dataclass, field
from typing import Any, Callable

from jarvis_brain.diagnostics import DiagnosticsService
from jarvis_brain.domain import ErrorCode, MindError, Severity
from jarvis_brain.planning import CancellationToken


@dataclass(frozen=True)
class AgentBudget:
    max_steps: int = 4
    timeout_s: float = 5.0
    max_tokens: int = 512


@dataclass(frozen=True)
class AgentSpec:
    agent_id: str
    display_name: str
    role: str
    allowed_capabilities: frozenset[str]
    budget: AgentBudget = field(default_factory=AgentBudget)
    requires_supervisor: bool = True
    is_separate_coding_subsystem: bool = False


@dataclass(frozen=True)
class AgentExecutionRecord:
    agent_id: str
    capability: str
    supervisor_id: str
    status: str
    elapsed_ms: float
    summary: str


class AgentRegistry:
    """Tracks bounded specialist agents (A-01 Mobius etc.), isolating A-07 coding execution."""

    def __init__(self, diagnostics: DiagnosticsService | None = None) -> None:
        self._agents: dict[str, AgentSpec] = {}
        self._records: list[AgentExecutionRecord] = []
        self._diagnostics = diagnostics

    def register(self, spec: AgentSpec) -> None:
        if not spec.agent_id:
            raise MindError(ErrorCode.VALIDATION_ERROR, "agent_id must be non-empty.")
        self._agents[spec.agent_id] = spec

    def list_agents(self) -> tuple[AgentSpec, ...]:
        return tuple(self._agents[k] for k in sorted(self._agents.keys()))

    def get(self, agent_id: str) -> AgentSpec | None:
        return self._agents.get(agent_id)

    def records(self) -> tuple[AgentExecutionRecord, ...]:
        return tuple(self._records)

    def invoke(
        self,
        *,
        agent_id: str,
        capability: str,
        supervisor_id: str,
        steps_requested: int,
        task_fn: Callable[[], dict[str, Any]],
        cancel_token: CancellationToken | None = None,
    ) -> dict[str, Any]:
        spec = self._agents.get(agent_id)
        if spec is None:
            raise MindError(
                ErrorCode.AGENT_UNAUTHORIZED,
                f"Unknown agent ID: {agent_id}",
                severity=Severity.WARNING,
            )
        if spec.is_separate_coding_subsystem:
            raise MindError(
                ErrorCode.AGENT_UNAUTHORIZED,
                f"Agent '{agent_id}' (A-07) execution is isolated from the core Python Mind.",
                severity=Severity.ERROR,
            )
        if spec.requires_supervisor and not supervisor_id.strip():
            raise MindError(
                ErrorCode.AGENT_UNAUTHORIZED,
                f"Agent '{agent_id}' requires explicit supervisor authorization.",
                severity=Severity.WARNING,
            )
        if capability not in spec.allowed_capabilities:
            raise MindError(
                ErrorCode.AGENT_UNAUTHORIZED,
                f"Capability '{capability}' is not permitted for agent '{agent_id}'.",
                severity=Severity.WARNING,
            )
        if steps_requested > spec.budget.max_steps:
            raise MindError(
                ErrorCode.AGENT_BUDGET_EXCEEDED,
                f"Requested steps ({steps_requested}) exceed budget ({spec.budget.max_steps}) for '{agent_id}'.",
                severity=Severity.WARNING,
            )
        if cancel_token:
            cancel_token.raise_if_cancelled(agent_id)

        start = time.monotonic()
        result = task_fn()
        elapsed_ms = (time.monotonic() - start) * 1000.0

        if elapsed_ms > spec.budget.timeout_s * 1000.0:
            raise MindError(
                ErrorCode.AGENT_BUDGET_EXCEEDED,
                f"Agent '{agent_id}' exceeded timeout budget ({spec.budget.timeout_s}s).",
                severity=Severity.WARNING,
            )

        rec = AgentExecutionRecord(
            agent_id=agent_id,
            capability=capability,
            supervisor_id=supervisor_id,
            status="completed",
            elapsed_ms=round(elapsed_ms, 3),
            summary=f"{agent_id}:{capability}:completed",
        )
        self._records.append(rec)
        if self._diagnostics:
            self._diagnostics.record(
                component="agents",
                event_type="agent_invocation",
                summary=rec.summary,
                payload={"agent_id": agent_id, "capability": capability, "supervisor_id": supervisor_id},
            )
        return result


def build_default_agent_registry(diagnostics: DiagnosticsService | None = None) -> AgentRegistry:
    reg = AgentRegistry(diagnostics=diagnostics)
    reg.register(
        AgentSpec(
            agent_id="A-01",
            display_name="Mobius",
            role="Primary Orchestrator / Supervisor",
            allowed_capabilities=frozenset({"route", "plan", "summarize", "status"}),
            budget=AgentBudget(max_steps=8, timeout_s=5.0, max_tokens=1024),
            requires_supervisor=False,
        )
    )
    reg.register(
        AgentSpec(
            agent_id="A-02",
            display_name="Unassigned (Diagnostics)",
            role="System health and recovery specialist",
            allowed_capabilities=frozenset({"diagnostics", "health_check"}),
            budget=AgentBudget(max_steps=4, timeout_s=3.0, max_tokens=256),
            requires_supervisor=True,
        )
    )
    reg.register(
        AgentSpec(
            agent_id="A-07",
            display_name="Unassigned (Coding Agent)",
            role="Isolated Coding Studio specialist (separate sandbox boundary)",
            allowed_capabilities=frozenset(),
            budget=AgentBudget(max_steps=0, timeout_s=0.0, max_tokens=0),
            requires_supervisor=True,
            is_separate_coding_subsystem=True,
        )
    )
    return reg
