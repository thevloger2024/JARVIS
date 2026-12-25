"""Deterministic intent routing, bounded DAG planner, retry ceiling, cancel, and checkpoints."""

from __future__ import annotations

import hashlib
import json
import threading
from dataclasses import dataclass, field
from typing import Any, Callable

from jarvis_brain.domain import (
    ErrorCode,
    LanguageResult,
    MindError,
    RecoveryClass,
    Severity,
    TaskStatus,
    ToolProposal,
)

CHECKPOINT_SCHEMA_VERSION = "1.0.0"
MEMORY_SAVE_PREFIXES = ("remember ", "yaad rakho ", "याद रखो ")
MEMORY_RECALL_PREFIXES = ("recall ", "yaad karo ", "याद करो ")
MEMORY_FORGET_PREFIXES = ("forget ", "bhool jao ", "भूल जाओ ")


@dataclass(frozen=True)
class IntentMatch:
    intent: str
    deterministic: bool
    confidence: float
    proposed_tool: ToolProposal | None = None
    requires_model: bool = False


class IntentRouter:
    """Routes known local commands deterministically; never invents unknown tools."""

    def route(self, lang: LanguageResult, *, force_model: bool = False) -> IntentMatch:
        text = lang.normalized_text.lower().strip()
        if force_model:
            return IntentMatch(
                intent="model_reasoning",
                deterministic=False,
                confidence=0.8,
                proposed_tool=None,
                requires_model=True,
            )

        # Explicit memory commands come first, so their content is never read as another command.
        if text.startswith(MEMORY_SAVE_PREFIXES):
            return IntentMatch(intent="memory_save", deterministic=True, confidence=0.95)
        if text.startswith(MEMORY_RECALL_PREFIXES):
            return IntentMatch(intent="memory_recall", deterministic=True, confidence=0.95)

        if text.startswith(MEMORY_FORGET_PREFIXES):
            return IntentMatch(intent="memory_forget", deterministic=True, confidence=0.95)

        # Deterministic local health/status intent (English / Hindi / Hinglish)
        if any(
            kw in text
            for kw in ("status", "health", "diagnostics", "स्थिति", "हालत", "sehat")
        ):
            return IntentMatch(
                intent="system_status",
                deterministic=True,
                confidence=0.95,
                proposed_tool=ToolProposal(
                    tool_id="system.status",
                    arguments={},
                    origin="router",
                    confidence=0.95,
                ),
                requires_model=False,
            )

        if any(
            kw in text
            for kw in ("help", "commands", "what can you do", "मदद", "madad", "kya kar sakte")
        ):
            return IntentMatch(
                intent="help",
                deterministic=True,
                confidence=0.95,
                proposed_tool=ToolProposal(
                    tool_id="system.help",
                    arguments={},
                    origin="router",
                    confidence=0.95,
                ),
                requires_model=False,
            )

        if any(
            kw in text
            for kw in ("capabilities", "model status", "offline check", "क्षमता", "kshamta")
        ):
            return IntentMatch(
                intent="capabilities",
                deterministic=True,
                confidence=0.92,
                proposed_tool=ToolProposal(
                    tool_id="system.capabilities",
                    arguments={},
                    origin="router",
                    confidence=0.92,
                ),
                requires_model=False,
            )

        if any(kw in text for kw in ("time", "date", "samay", "समय", "तारीख")):
            return IntentMatch(
                intent="clock_query",
                deterministic=True,
                confidence=0.9,
                proposed_tool=ToolProposal(
                    tool_id="system.clock",
                    arguments={},
                    origin="router",
                    confidence=0.9,
                ),
                requires_model=False,
            )

        # Unknown intent MUST NOT invent a tool name.
        return IntentMatch(
            intent="unknown",
            deterministic=True,
            confidence=0.0,
            proposed_tool=None,
            requires_model=False,
        )


@dataclass
class TaskNode:
    node_id: str
    action: str
    depends_on: tuple[str, ...] = ()
    status: TaskStatus = TaskStatus.PENDING
    attempts: int = 0
    max_retries: int = 2
    result: dict[str, Any] = field(default_factory=dict)
    error: str | None = None


@dataclass
class TaskGraph:
    task_id: str
    nodes: dict[str, TaskNode]
    execution_order: tuple[str, ...]
    status: TaskStatus = TaskStatus.PENDING


@dataclass(frozen=True)
class TaskCheckpoint:
    schema_version: str
    brain_version: str
    task_id: str
    status: str
    execution_order: tuple[str, ...]
    node_states: tuple[dict[str, Any], ...]
    digest: str

    def to_json(self) -> str:
        """Serialize deterministically with sorted keys and compact separators."""
        payload = {
            "schema_version": self.schema_version,
            "brain_version": self.brain_version,
            "task_id": self.task_id,
            "status": self.status,
            "execution_order": list(self.execution_order),
            "node_states": list(self.node_states),
            "digest": self.digest,
        }
        return json.dumps(payload, sort_keys=True, separators=(",", ":"), ensure_ascii=False)

    @classmethod
    def from_json(cls, raw_json: str) -> "TaskCheckpoint":
        try:
            data = json.loads(raw_json)
        except json.JSONDecodeError as exc:
            raise MindError(
                ErrorCode.CHECKPOINT_INCOMPATIBLE,
                f"Checkpoint JSON is malformed: {exc}",
            ) from exc
        if not isinstance(data, dict):
            raise MindError(ErrorCode.CHECKPOINT_INCOMPATIBLE, "Checkpoint payload must be an object.")
        required = {
            "schema_version",
            "brain_version",
            "task_id",
            "status",
            "execution_order",
            "node_states",
            "digest",
        }
        if not required.issubset(data.keys()):
            raise MindError(
                ErrorCode.CHECKPOINT_INCOMPATIBLE,
                f"Checkpoint missing required fields: {sorted(required - set(data.keys()))}",
            )
        return cls(
            schema_version=str(data["schema_version"]),
            brain_version=str(data["brain_version"]),
            task_id=str(data["task_id"]),
            status=str(data["status"]),
            execution_order=tuple(str(x) for x in data["execution_order"]),
            node_states=tuple(dict(ns) for ns in data["node_states"]),
            digest=str(data["digest"]),
        )


class CancellationToken:
    """Thread-safe cooperative cancellation token for long-running tasks."""

    def __init__(self) -> None:
        self._event = threading.Event()
        self.reason: str | None = None

    def cancel(self, reason: str = "cancelled_by_caller") -> None:
        self.reason = reason
        self._event.set()

    @property
    def is_cancelled(self) -> bool:
        return self._event.is_set()

    def raise_if_cancelled(self, task_id: str = "") -> None:
        if self._event.is_set():
            raise MindError(
                ErrorCode.TASK_CANCELLED,
                f"Task '{task_id}' cancelled: {self.reason or 'cancelled'}",
                severity=Severity.WARNING,
                recovery=RecoveryClass.NON_RETRYABLE,
            )


class TaskPlanner:
    """Creates bounded acyclic task graphs with retry ceiling, cancel, and checkpoints."""

    def __init__(
        self,
        *,
        max_steps: int = 12,
        max_retries: int = 2,
        brain_version: str = "0.1.0-phase1",
    ) -> None:
        self.max_steps = max(1, max_steps)
        self.max_retries = max(0, max_retries)
        self.brain_version = brain_version

    def build_graph(self, task_id: str, nodes: list[TaskNode]) -> TaskGraph:
        if not task_id or not task_id.strip():
            raise MindError(ErrorCode.VALIDATION_ERROR, "task_id must be non-empty.")
        if len(nodes) > self.max_steps:
            raise MindError(
                ErrorCode.PLAN_BOUND_EXCEEDED,
                f"Task graph has {len(nodes)} nodes; exceeds max_steps={self.max_steps}.",
                severity=Severity.WARNING,
            )

        node_map: dict[str, TaskNode] = {}
        for node in nodes:
            if node.node_id in node_map:
                raise MindError(
                    ErrorCode.VALIDATION_ERROR,
                    f"Duplicate task node_id: {node.node_id}",
                )
            capped_retries = min(node.max_retries, self.max_retries)
            node_map[node.node_id] = TaskNode(
                node_id=node.node_id,
                action=node.action,
                depends_on=tuple(node.depends_on),
                status=node.status,
                attempts=node.attempts,
                max_retries=capped_retries,
                result=dict(node.result),
                error=node.error,
            )

        for node in node_map.values():
            for dep in node.depends_on:
                if dep not in node_map:
                    raise MindError(
                        ErrorCode.VALIDATION_ERROR,
                        f"Node '{node.node_id}' depends on unknown node '{dep}'.",
                    )

        order = self._topological_sort(node_map)
        return TaskGraph(task_id=task_id, nodes=node_map, execution_order=order)

    def _topological_sort(self, nodes: dict[str, TaskNode]) -> tuple[str, ...]:
        # Kahn's algorithm with deterministic lexicographical tie-breaking.
        in_degree: dict[str, int] = {nid: 0 for nid in nodes}
        dependents: dict[str, list[str]] = {nid: [] for nid in nodes}
        for nid, node in nodes.items():
            for dep in node.depends_on:
                dependents[dep].append(nid)
                in_degree[nid] += 1

        ready = sorted(nid for nid, deg in in_degree.items() if deg == 0)
        order: list[str] = []
        while ready:
            current = ready.pop(0)
            order.append(current)
            for nxt in sorted(dependents[current]):
                in_degree[nxt] -= 1
                if in_degree[nxt] == 0:
                    ready.append(nxt)
            ready.sort()

        if len(order) != len(nodes):
            raise MindError(
                ErrorCode.PLAN_CYCLE_DETECTED,
                "Cyclic dependency detected in task graph.",
                severity=Severity.ERROR,
            )
        return tuple(order)

    def execute(
        self,
        graph: TaskGraph,
        runner: Callable[[TaskNode], dict[str, Any]],
        *,
        cancel_token: CancellationToken | None = None,
    ) -> TaskGraph:
        """Execute task graph in topological order honoring retries and cancellation."""
        graph.status = TaskStatus.RUNNING
        for nid in graph.execution_order:
            node = graph.nodes[nid]
            if node.status == TaskStatus.COMPLETED:
                continue
            if cancel_token and cancel_token.is_cancelled:
                node.status = TaskStatus.CANCELLED
                graph.status = TaskStatus.CANCELLED
                cancel_token.raise_if_cancelled(graph.task_id)

            while True:
                if cancel_token and cancel_token.is_cancelled:
                    node.status = TaskStatus.CANCELLED
                    graph.status = TaskStatus.CANCELLED
                    cancel_token.raise_if_cancelled(graph.task_id)
                node.status = TaskStatus.RUNNING
                node.attempts += 1
                try:
                    node.result = runner(node)
                    node.status = TaskStatus.COMPLETED
                    node.error = None
                    break
                except MindError as exc:
                    node.error = exc.code.value
                    if exc.code == ErrorCode.TASK_CANCELLED:
                        node.status = TaskStatus.CANCELLED
                        graph.status = TaskStatus.CANCELLED
                        raise
                    if (
                        exc.recovery == RecoveryClass.RETRYABLE
                        and node.attempts <= node.max_retries
                    ):
                        continue
                    if node.attempts > node.max_retries and exc.recovery == RecoveryClass.RETRYABLE:
                        node.status = TaskStatus.FAILED
                        graph.status = TaskStatus.FAILED
                        raise MindError(
                            ErrorCode.RETRY_CEILING_EXCEEDED,
                            f"Node '{nid}' exceeded retry ceiling ({node.max_retries}).",
                            severity=Severity.ERROR,
                            details={"attempts": node.attempts, "last_error": exc.code.value},
                        ) from exc
                    node.status = TaskStatus.FAILED
                    graph.status = TaskStatus.FAILED
                    raise
                except Exception as exc:  # noqa: BLE001
                    node.error = str(exc)
                    if node.attempts <= node.max_retries:
                        continue
                    node.status = TaskStatus.FAILED
                    graph.status = TaskStatus.FAILED
                    raise MindError(
                        ErrorCode.RETRY_CEILING_EXCEEDED,
                        f"Node '{nid}' failed after {node.attempts} attempt(s).",
                        severity=Severity.ERROR,
                        details={"attempts": node.attempts, "last_error": str(exc)},
                    ) from exc

        graph.status = TaskStatus.COMPLETED
        return graph

    def create_checkpoint(self, graph: TaskGraph) -> TaskCheckpoint:
        node_states = tuple(
            {
                "node_id": nid,
                "action": graph.nodes[nid].action,
                "depends_on": list(graph.nodes[nid].depends_on),
                "status": graph.nodes[nid].status.value,
                "attempts": graph.nodes[nid].attempts,
                "max_retries": graph.nodes[nid].max_retries,
                "result": graph.nodes[nid].result,
                "error": graph.nodes[nid].error,
            }
            for nid in sorted(graph.nodes.keys())
        )
        canonical_body = json.dumps(
            {
                "schema_version": CHECKPOINT_SCHEMA_VERSION,
                "brain_version": self.brain_version,
                "task_id": graph.task_id,
                "status": graph.status.value,
                "execution_order": list(graph.execution_order),
                "node_states": list(node_states),
            },
            sort_keys=True,
            separators=(",", ":"),
            ensure_ascii=False,
        )
        digest = hashlib.sha256(canonical_body.encode("utf-8")).hexdigest()
        return TaskCheckpoint(
            schema_version=CHECKPOINT_SCHEMA_VERSION,
            brain_version=self.brain_version,
            task_id=graph.task_id,
            status=graph.status.value,
            execution_order=graph.execution_order,
            node_states=node_states,
            digest=digest,
        )

    def resume_from_checkpoint(self, checkpoint: TaskCheckpoint) -> TaskGraph:
        if checkpoint.schema_version != CHECKPOINT_SCHEMA_VERSION:
            raise MindError(
                ErrorCode.CHECKPOINT_INCOMPATIBLE,
                f"Unsupported checkpoint schema_version: {checkpoint.schema_version}",
            )
        if checkpoint.brain_version != self.brain_version:
            raise MindError(
                ErrorCode.CHECKPOINT_INCOMPATIBLE,
                f"Incompatible brain_version: {checkpoint.brain_version} != {self.brain_version}",
            )

        canonical_body = json.dumps(
            {
                "schema_version": checkpoint.schema_version,
                "brain_version": checkpoint.brain_version,
                "task_id": checkpoint.task_id,
                "status": checkpoint.status,
                "execution_order": list(checkpoint.execution_order),
                "node_states": list(checkpoint.node_states),
            },
            sort_keys=True,
            separators=(",", ":"),
            ensure_ascii=False,
        )
        expected_digest = hashlib.sha256(canonical_body.encode("utf-8")).hexdigest()
        if checkpoint.digest != expected_digest:
            raise MindError(
                ErrorCode.CHECKPOINT_INCOMPATIBLE,
                "Checkpoint digest verification failed (state may be corrupted).",
                severity=Severity.ERROR,
            )

        nodes: list[TaskNode] = []
        for raw in checkpoint.node_states:
            nodes.append(
                TaskNode(
                    node_id=str(raw["node_id"]),
                    action=str(raw["action"]),
                    depends_on=tuple(str(d) for d in raw.get("depends_on", ())),
                    status=TaskStatus(str(raw["status"])),
                    attempts=int(raw.get("attempts", 0)),
                    max_retries=min(int(raw.get("max_retries", self.max_retries)), self.max_retries),
                    result=dict(raw.get("result", {})),
                    error=raw.get("error"),
                )
            )
        graph = self.build_graph(checkpoint.task_id, nodes)
        graph.status = TaskStatus(checkpoint.status)
        if graph.execution_order != checkpoint.execution_order:
            raise MindError(
                ErrorCode.CHECKPOINT_INCOMPATIBLE,
                "Checkpoint execution_order does not match rebuilt DAG.",
            )
        return graph
