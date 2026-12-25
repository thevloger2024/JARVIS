import re
import time
from dataclasses import dataclass
from enum import IntEnum


class Privacy(IntEnum):
    PUBLIC = 0
    PERSONAL = 1
    SENSITIVE = 2


@dataclass(frozen=True)
class Item:
    item_id: str
    text: str
    source: str
    privacy: Privacy = Privacy.PERSONAL
    expires_at: float | None = None


def words(text: str) -> set[str]:
    return set(re.findall(r"[\w\u0900-\u097f]+", text.lower()))


class ContextManager:
    def __init__(self, max_chars: int = 4000):
        self.max_chars = max_chars
        self._items: dict[str, Item] = {}

    def add(self, item: Item) -> None:
        self._items[item.item_id] = item

    def delete(self, item_id: str) -> None:
        self._items.pop(item_id, None)

    def select(self, query: str, clearance: Privacy = Privacy.PUBLIC, now: float | None = None) -> list[Item]:
        now = time.time() if now is None else now
        q = words(query)
        ranked = sorted(
            ((len(q & words(i.text)), i) for i in self._items.values()
             if i.privacy <= clearance and (i.expires_at is None or i.expires_at > now)),
            key=lambda pair: (-pair[0], pair[1].item_id))
        chosen, used = [], 0
        for score, item in ranked:
            if score and used + len(item.text) <= self.max_chars:
                chosen.append(item)
                used += len(item.text)
        return chosen

# JarvisMind components (additive re-exports).
from .builder import ContextBuilder, ContextStore, redact_bundle  # noqa: E402,F401
