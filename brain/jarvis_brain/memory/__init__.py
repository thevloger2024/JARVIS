"""Local JSON memory with versioned schema; never stores SENSITIVE records."""
import json
import os
import time
import uuid
from dataclasses import asdict, dataclass
from pathlib import Path
from threading import RLock

from ..context import Privacy, words
from ..contracts import BrainError, Code

SOURCES = ("user_stated", "user_correction", "verified_tool")
SCHEMA_VERSION = 1


@dataclass(frozen=True)
class Record:
    record_id: str
    text: str
    source: str
    purpose: str
    confidence: float
    privacy: int
    created_at: float
    expires_at: float | None
    corrects: str | None = None


class MemoryStore:
    """Versioned JSON persistence. This is not encrypted storage."""

    def __init__(self, path: Path | None = None):
        self.path = Path(path) if path else None
        self.records: dict[str, Record] = {}
        self.index: dict[str, set[str]] = {}
        self._lock = RLock()
        migrated = False

        if self.path and self.path.exists():
            try:
                raw = json.loads(self.path.read_text("utf-8"))
                if isinstance(raw, list):
                    rows, migrated = raw, True  # legacy version 0
                elif isinstance(raw, dict):
                    if raw.get("schema_version") != SCHEMA_VERSION:
                        raise ValueError("unsupported memory schema version")
                    rows = raw.get("records")
                    if not isinstance(rows, list) or set(raw) != {"schema_version", "records"}:
                        raise ValueError("invalid memory schema envelope")
                else:
                    raise ValueError("invalid memory root")
                for row in rows:
                    if not isinstance(row, dict):
                        raise ValueError("invalid memory row")
                    record = Record(**row)
                    if record.privacy >= int(Privacy.SENSITIVE):
                        raise ValueError("sensitive record found in persistent memory")
                    if record.record_id in self.records:
                        raise ValueError("duplicate memory record id")
                    self._put(record)
                original_count = len(rows)
                self._prune_expired_locked(time.time(), persist=False)
                if migrated or len(self.records) != original_count:
                    self._save()
            except BrainError:
                raise
            except (OSError, UnicodeError, ValueError, TypeError, KeyError) as exc:
                raise BrainError(Code.MEMORY_REJECTED, f"corrupt store: {type(exc).__name__}", False) from None

    def _put(self, record: Record) -> None:
        self.records[record.record_id] = record
        for word in words(record.text):
            self.index.setdefault(word, set()).add(record.record_id)

    def _rebuild_index(self) -> None:
        self.index = {}
        for record in self.records.values():
            for word in words(record.text):
                self.index.setdefault(word, set()).add(record.record_id)

    def _save(self) -> None:
        if not self.path:
            return
        temporary = self.path.with_name(self.path.name + ".tmp")
        try:
            with temporary.open("w", encoding="utf-8") as handle:
                json.dump(
                    {"schema_version": SCHEMA_VERSION,
                     "records": [asdict(record) for record in self.records.values()]},
                    handle, ensure_ascii=False, separators=(",", ":"),
                )
                handle.flush()
                os.fsync(handle.fileno())
            os.replace(temporary, self.path)
        except OSError as exc:
            try:
                temporary.unlink(missing_ok=True)
            except OSError:
                pass
            raise BrainError(Code.MEMORY_REJECTED, f"storage failure: {type(exc).__name__}", False) from None

    def _snapshot(self):
        return dict(self.records), {word: set(ids) for word, ids in self.index.items()}

    def _restore(self, snapshot) -> None:
        self.records, self.index = snapshot

    def _remove_ids(self, ids: set[str]) -> None:
        for record_id in ids:
            self.records.pop(record_id, None)
        self._rebuild_index()

    def _prune_expired_locked(self, now: float, persist: bool = True) -> int:
        expired = {record_id for record_id, record in self.records.items()
                   if record.expires_at is not None and record.expires_at <= now}
        if not expired:
            return 0
        snapshot = self._snapshot()
        self._remove_ids(expired)
        if persist:
            try:
                self._save()
            except BrainError:
                self._restore(snapshot)
                raise
        return len(expired)

    def prune_expired(self, now: float | None = None) -> int:
        with self._lock:
            return self._prune_expired_locked(time.time() if now is None else now)

    def admit(self, text: str, source: str, purpose: str, confidence: float = 1.0,
              privacy: Privacy = Privacy.PERSONAL, ttl_s: float | None = None,
              corrects: str | None = None) -> str:
        if (not isinstance(text, str) or not text.strip() or source not in SOURCES
                or not isinstance(purpose, str) or not purpose.strip()
                or not isinstance(privacy, Privacy) or privacy >= Privacy.SENSITIVE
                or not isinstance(confidence, (int, float)) or not 0 <= confidence <= 1
                or (ttl_s is not None and (not isinstance(ttl_s, (int, float)) or ttl_s <= 0))):
            raise BrainError(Code.MEMORY_REJECTED, "source, purpose, retention or privacy not permitted")
        with self._lock:
            if corrects is not None and (source != "user_correction" or corrects not in self.records):
                raise BrainError(Code.MEMORY_REJECTED, "correction target is unavailable")
            now = time.time()
            record = Record(uuid.uuid4().hex, text, source, purpose, float(confidence), int(privacy),
                            now, None if ttl_s is None else now + float(ttl_s), corrects)
            snapshot = self._snapshot()
            self._put(record)
            try:
                self._save()
            except BrainError:
                self._restore(snapshot)
                raise
            return record.record_id

    def correct(self, record_id: str, text: str) -> str:
        with self._lock:
            self._prune_expired_locked(time.time())
            old = self.records.get(record_id)
            if old is None:
                raise BrainError(Code.MEMORY_REJECTED, "correction target is unavailable")
            ttl_s = None if old.expires_at is None else old.expires_at - time.time()
            if ttl_s is not None and ttl_s <= 0:
                raise BrainError(Code.MEMORY_REJECTED, "correction target has expired")
            return self.admit(text, "user_correction", old.purpose,
                              privacy=Privacy(old.privacy), ttl_s=ttl_s, corrects=record_id)

    def search(self, query: str, now: float | None = None) -> list[Record]:
        with self._lock:
            current = time.time() if now is None else now
            self._prune_expired_locked(current)
            query_words = words(query)
            ids = set().union(*(self.index.get(word, set()) for word in query_words)) if query_words else set()
            superseded = {record.corrects for record in self.records.values() if record.corrects}
            return sorted(
                (self.records[record_id] for record_id in ids - superseded),
                key=lambda record: record.created_at,
            )

    def delete(self, record_id: str) -> None:
        """Delete the requested record and all ancestors/descendants in its correction chain."""
        with self._lock:
            chain = {record_id}
            while True:
                more = {record.record_id for record in self.records.values() if record.corrects in chain}
                more |= {self.records[item].corrects for item in chain
                         if item in self.records and self.records[item].corrects}
                more.discard(None)
                if more <= chain:
                    break
                chain |= more
            snapshot = self._snapshot()
            self._remove_ids(chain)
            try:
                self._save()
            except BrainError:
                self._restore(snapshot)
                raise
