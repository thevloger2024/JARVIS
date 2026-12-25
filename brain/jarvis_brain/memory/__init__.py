"""Unencrypted JSON persistence: NOT suitable for sensitive data."""
import json
import os
import time
import uuid
from dataclasses import asdict, dataclass
from pathlib import Path

from ..context import Privacy, words
from ..contracts import BrainError, Code

SOURCES = ("user_stated", "user_correction", "verified_tool")


@dataclass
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
    def __init__(self, path: Path | None = None):
        self.path = Path(path) if path else None
        self.records: dict[str, Record] = {}
        self.index: dict[str, set[str]] = {}
        if self.path and self.path.exists():
            try:
                for row in json.loads(self.path.read_text("utf-8")):
                    self._put(Record(**row))
            except (ValueError, TypeError) as exc:
                raise BrainError(Code.MEMORY_REJECTED, f"corrupt store: {type(exc).__name__}", False) from None

    def _put(self, record: Record) -> None:
        self.records[record.record_id] = record
        for word in words(record.text):
            self.index.setdefault(word, set()).add(record.record_id)

    def _save(self) -> None:
        if self.path:
            temp = self.path.with_suffix(".tmp")
            temp.write_text(json.dumps([asdict(r) for r in self.records.values()], ensure_ascii=False), "utf-8")
            os.replace(temp, self.path)

    def admit(self, text: str, source: str, purpose: str, confidence: float = 1.0,
              privacy: Privacy = Privacy.PERSONAL, ttl_s: float | None = None,
              corrects: str | None = None) -> str:
        if (not text.strip() or source not in SOURCES or not purpose.strip()
                or not 0 <= confidence <= 1 or (ttl_s is not None and ttl_s <= 0)
                or privacy >= Privacy.SENSITIVE):
            raise BrainError(Code.MEMORY_REJECTED, "source, purpose, retention or privacy not permitted")
        now = time.time()
        record = Record(uuid.uuid4().hex, text, source, purpose, confidence, int(privacy), now,
                        None if ttl_s is None else now + ttl_s, corrects)
        self._put(record)
        self._save()
        return record.record_id

    def correct(self, record_id: str, text: str) -> str:
        old = self.records[record_id]
        return self.admit(text, "user_correction", old.purpose, privacy=Privacy(old.privacy), corrects=record_id)

    def search(self, query: str, now: float | None = None) -> list[Record]:
        now = time.time() if now is None else now
        ids = set().union(*(self.index.get(w, set()) for w in words(query))) if words(query) else set()
        superseded = {r.corrects for r in self.records.values()}
        return sorted((self.records[i] for i in ids - superseded
                       if self.records[i].expires_at is None or self.records[i].expires_at > now),
                      key=lambda r: r.created_at)

    def delete(self, record_id: str) -> None:
        """Also removes every record in the same correction chain."""
        chain = {record_id}
        while True:
            more = {r.record_id for r in self.records.values() if r.corrects in chain}
            more |= {self.records[i].corrects for i in chain
                     if i in self.records and self.records[i].corrects}
            if more <= chain:
                break
            chain |= more
        for i in chain:
            self.records.pop(i, None)
        for word, ids in list(self.index.items()):
            ids -= chain
            if not ids:
                del self.index[word]
        self._save()
