"""Local provenance-tracked memory store (in-memory or SQLite) with strict admission rules."""

from __future__ import annotations

import hashlib
import json
import re
import sqlite3
import time
import uuid
from dataclasses import dataclass
from pathlib import Path
from typing import Any

from jarvis_brain.domain import (
    ErrorCode,
    MemoryCategory,
    MindError,
    PrivacyClass,
    RetentionPolicy,
    Severity,
)

_TOKEN_RE = re.compile(r"[\w\u0900-\u097F]+", re.UNICODE)


@dataclass(frozen=True)
class MemoryEntry:
    memory_id: str
    content: str
    category: MemoryCategory
    source: str
    purpose: str
    retention: RetentionPolicy
    confidence: float
    verified: bool
    is_model_guess: bool
    reviewed_by_user: bool
    created_at: float
    supersedes_id: str | None = None
    privacy_class: PrivacyClass = PrivacyClass.INTERNAL


@dataclass(frozen=True)
class MemoryEvent:
    event_id: str
    event_type: str
    memory_id: str
    timestamp: float
    details: dict[str, Any]


class MemoryStore:
    """Stores approved local memory with inverted keyword index and deletion cleanup.

    Supports either pure in-memory storage (default) or a local SQLite file path.
    """

    def __init__(self, db_path: str | Path | None = None) -> None:
        self._conn = sqlite3.connect(str(db_path) if db_path else ":memory:", check_same_thread=False)
        self._conn.row_factory = sqlite3.Row
        self._init_schema()

    def _init_schema(self) -> None:
        self._conn.executescript(
            """
            CREATE TABLE IF NOT EXISTS memory_entries (
                memory_id TEXT PRIMARY KEY,
                content TEXT NOT NULL,
                category TEXT NOT NULL,
                source TEXT NOT NULL,
                purpose TEXT NOT NULL,
                retention TEXT NOT NULL,
                confidence REAL NOT NULL,
                verified INTEGER NOT NULL,
                is_model_guess INTEGER NOT NULL,
                reviewed_by_user INTEGER NOT NULL,
                created_at REAL NOT NULL,
                supersedes_id TEXT,
                privacy_class TEXT NOT NULL DEFAULT 'internal'
            );
            CREATE TABLE IF NOT EXISTS memory_index (
                token TEXT NOT NULL,
                memory_id TEXT NOT NULL,
                PRIMARY KEY (token, memory_id)
            );
            CREATE INDEX IF NOT EXISTS idx_memory_index_memory_id ON memory_index (memory_id);
            CREATE TABLE IF NOT EXISTS memory_events (
                event_id TEXT PRIMARY KEY,
                event_type TEXT NOT NULL,
                memory_id TEXT NOT NULL,
                timestamp REAL NOT NULL,
                details_json TEXT NOT NULL
            );
            """
        )
        # Migration guard for pre-existing local SQLite files missing privacy_class.
        cols = {str(r["name"]) for r in self._conn.execute("PRAGMA table_info(memory_entries)").fetchall()}
        if "privacy_class" not in cols:
            self._conn.execute(
                "ALTER TABLE memory_entries ADD COLUMN privacy_class TEXT NOT NULL DEFAULT 'internal'"
            )
        self._conn.commit()

    def _tokenize(self, text: str) -> set[str]:
        return {tok.lower() for tok in _TOKEN_RE.findall(text) if len(tok) >= 2}

    def admit(
        self,
        *,
        content: str,
        category: MemoryCategory,
        source: str,
        purpose: str,
        retention: RetentionPolicy,
        confidence: float = 1.0,
        verified: bool = False,
        is_model_guess: bool = False,
        reviewed_by_user: bool = False,
        supersedes_id: str | None = None,
        privacy_class: PrivacyClass = PrivacyClass.INTERNAL,
        memory_id: str | None = None,
        now: float | None = None,
    ) -> MemoryEntry:
        """Admit a memory record only if provenance, purpose, retention, and truth rules pass."""
        if not content or not content.strip():
            raise MindError(ErrorCode.MEMORY_ADMISSION_DENIED, "Memory content must not be empty.")
        if not source or not source.strip():
            raise MindError(
                ErrorCode.MEMORY_ADMISSION_DENIED,
                "Memory admission requires a non-empty source.",
                severity=Severity.WARNING,
            )
        if not purpose or not purpose.strip():
            raise MindError(
                ErrorCode.MEMORY_ADMISSION_DENIED,
                "Memory admission requires a non-empty purpose.",
                severity=Severity.WARNING,
            )
        if not isinstance(retention, RetentionPolicy):
            raise MindError(
                ErrorCode.MEMORY_ADMISSION_DENIED,
                "Memory admission requires a permitted RetentionPolicy.",
                severity=Severity.WARNING,
            )
        if not isinstance(privacy_class, PrivacyClass):
            raise MindError(
                ErrorCode.MEMORY_ADMISSION_DENIED,
                "Memory admission requires a valid PrivacyClass.",
                severity=Severity.WARNING,
            )
        if privacy_class == PrivacyClass.VAULT:
            raise MindError(
                ErrorCode.MEMORY_ADMISSION_DENIED,
                "Vault-classified content cannot be admitted into general MemoryStore.",
                severity=Severity.WARNING,
            )
        if is_model_guess and category == MemoryCategory.FACT and not verified:
            raise MindError(
                ErrorCode.MEMORY_ADMISSION_DENIED,
                "Unverified model guesses cannot be admitted as factual memory.",
                severity=Severity.WARNING,
            )
        if category == MemoryCategory.FACT and not (verified or reviewed_by_user):
            raise MindError(
                ErrorCode.MEMORY_ADMISSION_DENIED,
                "Factual memory requires verification or explicit user review.",
                severity=Severity.WARNING,
            )

        mid = memory_id or f"mem-{uuid.uuid4().hex[:12]}"
        ts = time.time() if now is None else now
        entry = MemoryEntry(
            memory_id=mid,
            content=content.strip(),
            category=category,
            source=source.strip(),
            purpose=purpose.strip(),
            retention=retention,
            confidence=max(0.0, min(1.0, float(confidence))),
            verified=bool(verified),
            is_model_guess=bool(is_model_guess),
            reviewed_by_user=bool(reviewed_by_user),
            created_at=ts,
            supersedes_id=supersedes_id,
            privacy_class=privacy_class,
        )

        with self._conn:
            self._conn.execute(
                """
                INSERT INTO memory_entries (
                    memory_id, content, category, source, purpose, retention,
                    confidence, verified, is_model_guess, reviewed_by_user, created_at,
                    supersedes_id, privacy_class
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                (
                    entry.memory_id,
                    entry.content,
                    entry.category.value,
                    entry.source,
                    entry.purpose,
                    entry.retention.value,
                    entry.confidence,
                    1 if entry.verified else 0,
                    1 if entry.is_model_guess else 0,
                    1 if entry.reviewed_by_user else 0,
                    entry.created_at,
                    entry.supersedes_id,
                    entry.privacy_class.value,
                ),
            )
            tokens = self._tokenize(entry.content)
            self._conn.executemany(
                "INSERT OR IGNORE INTO memory_index (token, memory_id) VALUES (?, ?)",
                [(tok, entry.memory_id) for tok in tokens],
            )
            self._record_event(
                "admitted",
                entry.memory_id,
                ts,
                {
                    "category": entry.category.value,
                    "source": entry.source,
                    "privacy_class": entry.privacy_class.value,
                },
            )
        return entry

    def record_correction(
        self,
        *,
        target_memory_id: str,
        corrected_content: str,
        source: str = "user_correction",
        purpose: str = "accuracy_correction",
        retention: RetentionPolicy = RetentionPolicy.UNTIL_DELETED,
        now: float | None = None,
    ) -> tuple[MemoryEntry, MemoryEvent]:
        """Store an explicit user correction as a reviewed memory event."""
        ts = time.time() if now is None else now
        entry = self.admit(
            content=corrected_content,
            category=MemoryCategory.CORRECTION,
            source=source,
            purpose=purpose,
            retention=retention,
            confidence=1.0,
            verified=True,
            is_model_guess=False,
            reviewed_by_user=True,
            supersedes_id=target_memory_id,
            now=ts,
        )
        with self._conn:
            event = self._record_event(
                "user_correction_reviewed",
                entry.memory_id,
                ts,
                {"supersedes_id": target_memory_id, "reviewed_by_user": True},
            )
        return entry, event

    def search(self, query: str, *, limit: int = 10) -> tuple[MemoryEntry, ...]:
        tokens = self._tokenize(query)
        if not tokens:
            return ()
        placeholders = ",".join("?" for _ in tokens)
        rows = self._conn.execute(
            f"""
            SELECT m.*, COUNT(i.token) AS score
            FROM memory_entries m
            JOIN memory_index i ON m.memory_id = i.memory_id
            WHERE i.token IN ({placeholders})
            GROUP BY m.memory_id
            ORDER BY score DESC, m.created_at DESC, m.memory_id ASC
            LIMIT ?
            """,
            (*sorted(tokens), max(1, limit)),
        ).fetchall()
        return tuple(self._row_to_entry(r) for r in rows)

    def get(self, memory_id: str) -> MemoryEntry | None:
        row = self._conn.execute(
            "SELECT * FROM memory_entries WHERE memory_id = ?", (memory_id,)
        ).fetchone()
        return self._row_to_entry(row) if row else None

    def index_references_for(self, memory_id: str) -> tuple[str, ...]:
        rows = self._conn.execute(
            "SELECT token FROM memory_index WHERE memory_id = ? ORDER BY token ASC",
            (memory_id,),
        ).fetchall()
        return tuple(str(r["token"]) for r in rows)

    def delete(self, memory_id: str, *, now: float | None = None) -> bool:
        """Delete a memory entry and all of its derived inverted-index references."""
        ts = time.time() if now is None else now
        with self._conn:
            cur = self._conn.execute(
                "DELETE FROM memory_entries WHERE memory_id = ?", (memory_id,)
            )
            self._conn.execute(
                "DELETE FROM memory_index WHERE memory_id = ?", (memory_id,)
            )
            if cur.rowcount > 0:
                self._record_event("deleted", memory_id, ts, {"index_purged": True})
                return True
        return False

    def invalidate_index(self, memory_id: str) -> int:
        """Remove all derived inverted-index references for a specific memory item."""
        with self._conn:
            cur = self._conn.execute(
                "DELETE FROM memory_index WHERE memory_id = ?", (memory_id,)
            )
            return int(cur.rowcount)

    def rebuild_index(self) -> int:
        """Rebuild the derived inverted keyword index from authoritative memory_entries."""
        rows = self._conn.execute("SELECT memory_id, content FROM memory_entries").fetchall()
        with self._conn:
            self._conn.execute("DELETE FROM memory_index")
            pairs: list[tuple[str, str]] = []
            for r in rows:
                mid = str(r["memory_id"])
                for tok in self._tokenize(str(r["content"])):
                    pairs.append((tok, mid))
            self._conn.executemany(
                "INSERT OR IGNORE INTO memory_index (token, memory_id) VALUES (?, ?)",
                pairs,
            )
        return len(rows)

    def export_local_json(self) -> str:
        """Export local memory entries with canonical SHA-256 digest (offline only)."""
        rows = self._conn.execute(
            "SELECT * FROM memory_entries ORDER BY created_at ASC, memory_id ASC"
        ).fetchall()
        entries = [
            {
                "memory_id": str(r["memory_id"]),
                "content": str(r["content"]),
                "category": str(r["category"]),
                "source": str(r["source"]),
                "purpose": str(r["purpose"]),
                "retention": str(r["retention"]),
                "confidence": float(r["confidence"]),
                "verified": bool(r["verified"]),
                "is_model_guess": bool(r["is_model_guess"]),
                "reviewed_by_user": bool(r["reviewed_by_user"]),
                "created_at": float(r["created_at"]),
                "supersedes_id": r["supersedes_id"],
                "privacy_class": str(r["privacy_class"]),
            }
            for r in rows
        ]
        entries_json = json.dumps(entries, sort_keys=True, ensure_ascii=False)
        digest = hashlib.sha256(entries_json.encode("utf-8")).hexdigest()
        envelope = {
            "schema_version": "1.0.0",
            "local_only": True,
            "sha256": digest,
            "entries": entries,
        }
        return json.dumps(envelope, sort_keys=True, ensure_ascii=False, indent=2)

    def import_local_json(self, raw_json: str) -> int:
        """Validate integrity & admission rules before importing a local JSON export."""
        try:
            payload = json.loads(raw_json)
        except (TypeError, ValueError) as exc:
            raise MindError(
                ErrorCode.MEMORY_IMPORT_INVALID,
                "Memory import payload is not valid JSON.",
                severity=Severity.ERROR,
            ) from exc

        if not isinstance(payload, dict) or payload.get("schema_version") != "1.0.0":
            raise MindError(
                ErrorCode.MEMORY_IMPORT_INVALID,
                "Unsupported or missing memory export schema_version.",
                severity=Severity.ERROR,
            )
        if payload.get("local_only") is not True:
            raise MindError(
                ErrorCode.MEMORY_IMPORT_INVALID,
                "Only local_only=true memory export envelopes may be imported.",
                severity=Severity.ERROR,
            )
        entries = payload.get("entries")
        expected_sha = payload.get("sha256")
        if not isinstance(entries, list) or not isinstance(expected_sha, str):
            raise MindError(
                ErrorCode.MEMORY_IMPORT_INVALID,
                "Memory export missing entries list or sha256 digest.",
                severity=Severity.ERROR,
            )

        actual_sha = hashlib.sha256(
            json.dumps(entries, sort_keys=True, ensure_ascii=False).encode("utf-8")
        ).hexdigest()
        if actual_sha != expected_sha:
            raise MindError(
                ErrorCode.MEMORY_IMPORT_INVALID,
                "Memory export checksum mismatch (possible corruption or tampering).",
                severity=Severity.CRITICAL,
            )

        imported = 0
        for item in entries:
            if not isinstance(item, dict):
                raise MindError(ErrorCode.MEMORY_IMPORT_INVALID, "Memory import entry must be an object.")
            try:
                category = MemoryCategory(str(item["category"]))
                retention = RetentionPolicy(str(item["retention"]))
                privacy_class = PrivacyClass(str(item.get("privacy_class", "internal")))
                mid = str(item["memory_id"])
            except (KeyError, ValueError) as exc:
                raise MindError(
                    ErrorCode.MEMORY_IMPORT_INVALID,
                    f"Invalid memory import entry metadata: {exc}",
                ) from exc

            if self.get(mid) is not None:
                continue
            self.admit(
                memory_id=mid,
                content=str(item.get("content", "")),
                category=category,
                source=str(item.get("source", "")),
                purpose=str(item.get("purpose", "")),
                retention=retention,
                confidence=float(item.get("confidence", 1.0)),
                verified=bool(item.get("verified", False)),
                is_model_guess=bool(item.get("is_model_guess", False)),
                reviewed_by_user=bool(item.get("reviewed_by_user", False)),
                supersedes_id=item.get("supersedes_id"),
                privacy_class=privacy_class,
                now=float(item.get("created_at", time.time())),
            )
            imported += 1
        self.rebuild_index()
        return imported

    def events(self, memory_id: str | None = None) -> tuple[MemoryEvent, ...]:
        if memory_id:
            rows = self._conn.execute(
                "SELECT * FROM memory_events WHERE memory_id = ? ORDER BY timestamp ASC",
                (memory_id,),
            ).fetchall()
        else:
            rows = self._conn.execute(
                "SELECT * FROM memory_events ORDER BY timestamp ASC"
            ).fetchall()
        return tuple(
            MemoryEvent(
                event_id=str(r["event_id"]),
                event_type=str(r["event_type"]),
                memory_id=str(r["memory_id"]),
                timestamp=float(r["timestamp"]),
                details=json.loads(r["details_json"]),
            )
            for r in rows
        )

    def _record_event(
        self, event_type: str, memory_id: str, ts: float, details: dict[str, Any]
    ) -> MemoryEvent:
        eid = f"mev-{uuid.uuid4().hex[:12]}"
        self._conn.execute(
            "INSERT INTO memory_events (event_id, event_type, memory_id, timestamp, details_json) VALUES (?, ?, ?, ?, ?)",
            (eid, event_type, memory_id, ts, json.dumps(details, sort_keys=True)),
        )
        return MemoryEvent(event_id=eid, event_type=event_type, memory_id=memory_id, timestamp=ts, details=details)

    def _row_to_entry(self, row: sqlite3.Row) -> MemoryEntry:
        return MemoryEntry(
            memory_id=str(row["memory_id"]),
            content=str(row["content"]),
            category=MemoryCategory(str(row["category"])),
            source=str(row["source"]),
            purpose=str(row["purpose"]),
            retention=RetentionPolicy(str(row["retention"])),
            confidence=float(row["confidence"]),
            verified=bool(row["verified"]),
            is_model_guess=bool(row["is_model_guess"]),
            reviewed_by_user=bool(row["reviewed_by_user"]),
            created_at=float(row["created_at"]),
            supersedes_id=row["supersedes_id"],
            privacy_class=PrivacyClass(str(row["privacy_class"])),
        )

    def close(self) -> None:
        self._conn.close()
