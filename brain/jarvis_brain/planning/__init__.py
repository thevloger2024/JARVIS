import hashlib
import json
import threading
from dataclasses import dataclass, field
from typing import Callable

from ..configuration import Limits
from ..contracts import BrainError, Code

INTENTS = {
    "time.now": ("what time", "samay", "time kya", "समय"),
    "brain.status": ("status", "health", "स्थिति"),
    "help": ("help", "madad", "मदद"),
}


def route(text: str) -> str | None:
    lowered = f" {text.lower().rstrip('?.!।')} "
    hits = [name for name, keys in INTENTS.items() if any(f" {k} " in lowered for k in keys)]
    return hits[0] if len(hits) == 1 else None


class CancelToken:
    def __init__(self):
        self._event = threading.Event()

    def cancel(self):
        self._event.set()

    @property
    def cancelled(self):
        return self._event.is_set()


def run_bounded(fn: Callable[[], object], timeout_s: float, cancel: CancelToken):
    """Stop waiting on timeout/cancel. Python cannot kill the thread; work must be cooperative."""
    box, done = {}, threading.Event()

    def work():
        try:
            box["value"] = fn()
        except BaseException as exc:
            box["error"] = exc
        finally:
            done.set()

    if cancel.cancelled:
        raise BrainError(Code.CANCELLED)
    threading.Thread(target=work, daemon=True).start()
    waited = 0.0
    while not done.wait(0.01):
        waited += 0.01
        if cancel.cancelled:
            raise BrainError(Code.CANCELLED)
        if waited >= timeout_s:
            raise BrainError(Code.TIMEOUT)
    if cancel.cancelled:
        raise BrainError(Code.CANCELLED)
    if "error" in box:
        raise box["error"]
    return box.get("value")


@dataclass(frozen=True)
class Task:
    task_id: str
    action: str
    depends_on: tuple[str, ...] = ()
    idempotent: bool = True


class TaskGraph:
    def __init__(self, tasks: list[Task], limits: Limits = Limits()):
        self.tasks = {t.task_id: t for t in tasks}
        if len(self.tasks) != len(tasks) or len(tasks) > limits.max_tasks:
            raise BrainError(Code.INVALID_GRAPH, "duplicate id or too many tasks")
        if any(d not in self.tasks for t in tasks for d in t.depends_on):
            raise BrainError(Code.INVALID_GRAPH, "unknown dependency")
        self.order: list[str] = []
        pending = dict(self.tasks)
        while pending:
            ready = sorted(i for i, t in pending.items() if set(t.depends_on) <= set(self.order))
            if not ready:
                raise BrainError(Code.INVALID_GRAPH, "cycle")
            for i in ready:
                self.order.append(i)
                del pending[i]
        shape = sorted((t.task_id, t.action, sorted(t.depends_on)) for t in tasks)
        self.fingerprint = hashlib.sha256(json.dumps(shape).encode()).hexdigest()


@dataclass
class Checkpoint:
    fingerprint: str
    completed: list[str] = field(default_factory=list)
    version: int = 1

    def dumps(self) -> str:
        return json.dumps({"completed": sorted(self.completed), "fingerprint": self.fingerprint,
                           "version": self.version}, sort_keys=True, separators=(",", ":"))

    @classmethod
    def resume(cls, raw: str, graph: TaskGraph) -> "Checkpoint":
        try:
            data = json.loads(raw)
            cp = cls(data["fingerprint"], list(data["completed"]), data["version"])
            ok = (cp.version == 1 and cp.fingerprint == graph.fingerprint
                  and set(cp.completed) <= set(graph.tasks)
                  and all(set(graph.tasks[i].depends_on) <= set(cp.completed) for i in cp.completed))
        except (ValueError, KeyError, TypeError) as exc:
            raise BrainError(Code.INCOMPATIBLE_CHECKPOINT, type(exc).__name__) from None
        if not ok:
            raise BrainError(Code.INCOMPATIBLE_CHECKPOINT, "graph or version differs")
        return cp


class Executor:
    def __init__(self, limits: Limits = Limits()):
        self.limits = limits
        self.attempts: dict[str, int] = {}

    def run(self, graph: TaskGraph, handlers: dict[str, Callable[[], object]],
            cancel: CancelToken | None = None, checkpoint: Checkpoint | None = None) -> Checkpoint:
        cancel = cancel or CancelToken()
        cp = checkpoint or Checkpoint(graph.fingerprint)
        for task_id in graph.order:
            task = graph.tasks[task_id]
            if task_id in cp.completed:
                continue
            if task.action not in handlers:
                raise BrainError(Code.TASK_FAILED, f"unsupported action {task.action}", False)
            tries = 1 + (self.limits.max_retries if task.idempotent else 0)
            for attempt in range(1, tries + 1):
                self.attempts[task_id] = attempt
                try:
                    run_bounded(handlers[task.action], self.limits.task_timeout_s, cancel)
                    break
                except BrainError as exc:
                    if exc.code is Code.CANCELLED or not exc.recoverable or attempt == tries:
                        raise
                    if exc.code is Code.TIMEOUT:
                        raise  # the old thread may still run; do not start a duplicate
                except Exception as exc:
                    if attempt == tries:
                        raise BrainError(Code.TASK_FAILED, type(exc).__name__) from None
            cp.completed.append(task_id)
        return cp

# JarvisMind components (additive re-exports).
from .planner import CancellationToken, IntentRouter, TaskCheckpoint, TaskNode, TaskPlanner  # noqa: E402,F401
