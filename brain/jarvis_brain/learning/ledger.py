"""Verified experience ledger — rejects lessons lacking reproducible verification evidence."""

from __future__ import annotations

import time
import uuid
from dataclasses import dataclass, replace

from jarvis_brain.domain import ErrorCode, MindError, ReviewStatus, Severity


@dataclass(frozen=True)
class LessonRecord:
    lesson_id: str
    domain: str
    summary: str
    source_ref: str
    verification_evidence: str
    verified: bool
    owner_authorized: bool
    created_at: float
    trains_model_weights: bool = False
    tool_name: str | None = None
    tool_version: str | None = None
    expected_result: str | None = None
    actual_result: str | None = None
    review_status: ReviewStatus = ReviewStatus.ACCEPTED
    requirement_id: str | None = None
    implementation_ref: str | None = None
    supersedes_lesson_id: str | None = None


class ExperienceLedger:
    """Append-only local ledger for verified lessons. Never modifies model weights."""

    def __init__(self) -> None:
        self._lessons: list[LessonRecord] = []

    def record_lesson(
        self,
        *,
        domain: str,
        summary: str,
        source_ref: str,
        verification_evidence: str,
        verified: bool,
        owner_authorized: bool = True,
        tool_name: str | None = None,
        tool_version: str | None = None,
        expected_result: str | None = None,
        actual_result: str | None = None,
        review_status: ReviewStatus = ReviewStatus.ACCEPTED,
        requirement_id: str | None = None,
        implementation_ref: str | None = None,
        supersedes_lesson_id: str | None = None,
        now: float | None = None,
    ) -> LessonRecord:
        if not verified or not verification_evidence or not verification_evidence.strip():
            raise MindError(
                ErrorCode.EXPERIENCE_UNVERIFIED,
                "Experience ledger rejects lessons without verification evidence.",
                severity=Severity.WARNING,
            )
        if not owner_authorized:
            raise MindError(
                ErrorCode.MEMORY_ADMISSION_DENIED,
                "Experience ledger requires owner authorization.",
                severity=Severity.WARNING,
            )
        if not source_ref or not source_ref.strip():
            raise MindError(
                ErrorCode.EXPERIENCE_UNVERIFIED,
                "Experience ledger requires a source_ref.",
                severity=Severity.WARNING,
            )
        if review_status == ReviewStatus.REJECTED:
            raise MindError(
                ErrorCode.EXPERIENCE_UNVERIFIED,
                "Rejected lessons cannot be promoted as verified experience.",
                severity=Severity.WARNING,
            )
        rec = LessonRecord(
            lesson_id=f"les-{uuid.uuid4().hex[:12]}",
            domain=domain.strip(),
            summary=summary.strip(),
            source_ref=source_ref.strip(),
            verification_evidence=verification_evidence.strip(),
            verified=True,
            owner_authorized=True,
            created_at=time.time() if now is None else now,
            trains_model_weights=False,
            tool_name=tool_name.strip() if tool_name else None,
            tool_version=tool_version.strip() if tool_version else None,
            expected_result=expected_result.strip() if expected_result else None,
            actual_result=actual_result.strip() if actual_result else None,
            review_status=review_status,
            requirement_id=requirement_id.strip() if requirement_id else None,
            implementation_ref=implementation_ref.strip() if implementation_ref else None,
            supersedes_lesson_id=supersedes_lesson_id,
        )
        self._lessons.append(rec)
        return rec

    def supersede_lesson(
        self,
        old_lesson_id: str,
        *,
        summary: str,
        source_ref: str,
        verification_evidence: str,
        owner_authorized: bool = True,
        tool_name: str | None = None,
        tool_version: str | None = None,
        expected_result: str | None = None,
        actual_result: str | None = None,
        requirement_id: str | None = None,
        implementation_ref: str | None = None,
        now: float | None = None,
    ) -> LessonRecord:
        """Append a replacement verified lesson and mark the prior record SUPERSEDED."""
        target_idx = next(
            (i for i, item in enumerate(self._lessons) if item.lesson_id == old_lesson_id),
            None,
        )
        if target_idx is None:
            raise MindError(
                ErrorCode.VALIDATION_ERROR,
                f"Cannot supersede unknown lesson_id: {old_lesson_id}",
            )
        old = self._lessons[target_idx]
        new_rec = self.record_lesson(
            domain=old.domain,
            summary=summary,
            source_ref=source_ref,
            verification_evidence=verification_evidence,
            verified=True,
            owner_authorized=owner_authorized,
            tool_name=tool_name or old.tool_name,
            tool_version=tool_version or old.tool_version,
            expected_result=expected_result,
            actual_result=actual_result,
            review_status=ReviewStatus.ACCEPTED,
            requirement_id=requirement_id or old.requirement_id,
            implementation_ref=implementation_ref or old.implementation_ref,
            supersedes_lesson_id=old.lesson_id,
            now=now,
        )
        self._lessons[target_idx] = replace(old, review_status=ReviewStatus.SUPERSEDED)
        return new_rec

    def list_lessons(
        self,
        domain: str | None = None,
        *,
        include_superseded: bool = True,
    ) -> tuple[LessonRecord, ...]:
        items = self._lessons if domain is None else [l for l in self._lessons if l.domain == domain]
        if not include_superseded:
            items = [l for l in items if l.review_status != ReviewStatus.SUPERSEDED]
        return tuple(items)

    def clear(self) -> None:
        self._lessons.clear()
