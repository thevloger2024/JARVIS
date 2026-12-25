"""Source-linked knowledge validation, conflict tracking, and staleness checks."""

from __future__ import annotations

import time
from dataclasses import dataclass

from jarvis_brain.domain import ErrorCode, MindError, Severity


@dataclass(frozen=True)
class KnowledgeRecord:
    record_id: str
    topic: str
    statement: str
    source_ref: str
    verified: bool
    is_generated_guess: bool
    created_at: float
    expires_at: float | None = None


class KnowledgeStore:
    """Keeps verified source-linked knowledge separate from unverified guesses."""

    def __init__(self) -> None:
        self._records: dict[str, KnowledgeRecord] = {}

    def add_verified(
        self,
        *,
        record_id: str,
        topic: str,
        statement: str,
        source_ref: str,
        expires_at: float | None = None,
        now: float | None = None,
    ) -> KnowledgeRecord:
        if not source_ref or not source_ref.strip():
            raise MindError(
                ErrorCode.MEMORY_ADMISSION_DENIED,
                "Verified knowledge requires a source_ref.",
                severity=Severity.WARNING,
            )
        rec = KnowledgeRecord(
            record_id=record_id,
            topic=topic.strip().lower(),
            statement=statement.strip(),
            source_ref=source_ref.strip(),
            verified=True,
            is_generated_guess=False,
            created_at=time.time() if now is None else now,
            expires_at=expires_at,
        )
        self._records[record_id] = rec
        return rec

    def reject_guess(self, statement: str) -> None:
        """Explicitly refuse inserting an unverified generated guess as knowledge."""
        raise MindError(
            ErrorCode.MEMORY_ADMISSION_DENIED,
            f"Unverified generated guess cannot be stored as fact: {statement[:64]}",
            severity=Severity.WARNING,
        )

    def lookup(self, topic: str, *, now: float | None = None) -> tuple[KnowledgeRecord, ...]:
        ts = time.time() if now is None else now
        key = topic.strip().lower()
        return tuple(
            r
            for r in self._records.values()
            if r.topic == key and (r.expires_at is None or r.expires_at > ts)
        )

    def find_conflicts(self, topic: str, *, now: float | None = None) -> tuple[tuple[str, str], ...]:
        records = self.lookup(topic, now=now)
        conflicts: list[tuple[str, str]] = []
        for i in range(len(records)):
            for j in range(i + 1, len(records)):
                if records[i].statement.lower() != records[j].statement.lower():
                    conflicts.append((records[i].record_id, records[j].record_id))
        return tuple(conflicts)

    def remove(self, record_id: str) -> bool:
        return self._records.pop(record_id, None) is not None
