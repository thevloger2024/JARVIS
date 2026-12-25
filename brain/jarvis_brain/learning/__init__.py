import time
from dataclasses import dataclass, field

from ..contracts import BrainError, Code


@dataclass(frozen=True)
class Lesson:
    lesson_id: str
    source_task: str
    problem: str
    root_cause: str
    proposed_solution: str
    actual_solution: str
    tool_version: str
    test_refs: tuple[str, ...]
    evidence: str
    confidence: float
    reviewed_by: str
    created_at: float = field(default_factory=time.time)


class Ledger:
    """Records evidence. Never trains weights or edits code."""

    def __init__(self):
        self.lessons: dict[str, Lesson] = {}

    def admit(self, lesson: Lesson) -> None:
        required = (lesson.evidence, lesson.tool_version, lesson.reviewed_by, lesson.actual_solution)
        if (not all(s.strip() for s in required) or not lesson.test_refs
                or not 0 <= lesson.confidence <= 1 or lesson.lesson_id in self.lessons):
            raise BrainError(Code.NO_EVIDENCE, lesson.lesson_id)
        self.lessons[lesson.lesson_id] = lesson

# JarvisMind components (additive re-exports).
from .ledger import ExperienceLedger  # noqa: E402,F401
