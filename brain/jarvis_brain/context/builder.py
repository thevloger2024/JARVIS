"""Bounded relevance/permission-filtered context builder with conflict & expiry checks."""

from __future__ import annotations

import time
from collections import defaultdict
from typing import Iterable

from jarvis_brain.domain import ContextBundle, ContextItem, PrivacyClass


def estimate_tokens(text: str) -> int:
    """Conservative deterministic token estimator (no external tokenizer dependency)."""
    if not text:
        return 0
    # Devanagari and dense scripts tend to cost more tokens per character than ASCII.
    non_ascii = sum(1 for ch in text if ord(ch) > 127)
    words = len(text.split())
    char_est = (len(text) + 2) // 3
    script_penalty = (non_ascii + 1) // 2
    return max(1, words, char_est + (script_penalty // 4))


class ContextBuilder:
    """Assembles bounded context respecting permissions, privacy class, expiry, budget, and conflicts."""

    def __init__(self, max_context_tokens: int = 1024) -> None:
        self.max_context_tokens = max(1, max_context_tokens)

    def build(
        self,
        items: Iterable[ContextItem],
        *,
        allowed_scopes: frozenset[str] = frozenset({"local", "public", "memory"}),
        include_private: bool = False,
        allowed_privacy_classes: frozenset[PrivacyClass] | None = None,
        now: float | None = None,
        budget_tokens: int | None = None,
    ) -> ContextBundle:
        current_ts = time.time() if now is None else now
        budget = self.max_context_tokens if budget_tokens is None else min(
            self.max_context_tokens, max(1, budget_tokens)
        )
        permitted_classes = allowed_privacy_classes or (
            frozenset({PrivacyClass.PUBLIC, PrivacyClass.INTERNAL, PrivacyClass.PRIVATE})
            if include_private
            else frozenset({PrivacyClass.PUBLIC, PrivacyClass.INTERNAL})
        )

        candidates: list[ContextItem] = []
        dropped: list[str] = []

        for item in items:
            if item.expires_at_epoch is not None and item.expires_at_epoch <= current_ts:
                dropped.append(item.item_id)
                continue
            if item.permission_scope not in allowed_scopes:
                dropped.append(item.item_id)
                continue
            if item.privacy_class == PrivacyClass.VAULT:
                # Vault items never enter general assistant context automatically.
                dropped.append(item.item_id)
                continue
            if item.privacy_class not in permitted_classes:
                dropped.append(item.item_id)
                continue
            if item.is_private and not include_private:
                dropped.append(item.item_id)
                continue
            candidates.append(item)

        # Deterministic sort: highest relevance first, then item_id ascending.
        candidates.sort(key=lambda c: (-c.relevance, c.item_id))

        selected: list[ContextItem] = []
        used_tokens = 0
        for item in candidates:
            cost = item.token_estimate if item.token_estimate > 0 else estimate_tokens(item.content)
            if used_tokens + cost <= budget:
                selected.append(item)
                used_tokens += cost
            else:
                dropped.append(item.item_id)

        # Conflict detection: same topic with distinct non-empty content values.
        by_topic: dict[str, list[ContextItem]] = defaultdict(list)
        for item in selected:
            if item.topic:
                by_topic[item.topic].append(item)

        conflicts: list[tuple[str, str]] = []
        for topic in sorted(by_topic.keys()):
            group = by_topic[topic]
            if len(group) > 1:
                for i in range(len(group)):
                    for j in range(i + 1, len(group)):
                        if group[i].content.strip().lower() != group[j].content.strip().lower():
                            conflicts.append((group[i].item_id, group[j].item_id))

        contains_private = any(
            i.is_private or i.privacy_class in (PrivacyClass.PRIVATE, PrivacyClass.SENSITIVE, PrivacyClass.VAULT)
            for i in selected
        )
        return ContextBundle(
            items=tuple(selected),
            total_tokens=used_tokens,
            budget_tokens=budget,
            dropped_item_ids=tuple(dropped),
            conflicts=tuple(conflicts),
            contains_private_data=contains_private,
        )


def redact_bundle(bundle: ContextBundle) -> ContextBundle:
    """Return a copy of ContextBundle with private/sensitive content replaced by [REDACTED]."""
    sanitized_items: list[ContextItem] = []
    for item in bundle.items:
        if item.is_private or item.privacy_class in (
            PrivacyClass.PRIVATE,
            PrivacyClass.SENSITIVE,
            PrivacyClass.VAULT,
        ):
            sanitized_items.append(
                ContextItem(
                    item_id=item.item_id,
                    source=item.source,
                    content="[REDACTED]",
                    token_estimate=item.token_estimate,
                    permission_scope=item.permission_scope,
                    relevance=item.relevance,
                    is_private=item.is_private,
                    expires_at_epoch=item.expires_at_epoch,
                    topic=item.topic,
                    privacy_class=item.privacy_class,
                )
            )
        else:
            sanitized_items.append(item)
    return ContextBundle(
        items=tuple(sanitized_items),
        total_tokens=bundle.total_tokens,
        budget_tokens=bundle.budget_tokens,
        dropped_item_ids=bundle.dropped_item_ids,
        conflicts=bundle.conflicts,
        contains_private_data=bundle.contains_private_data,
    )


class ContextStore:
    """In-memory source-linked context store supporting expiry purge and cascading deletion."""

    def __init__(self) -> None:
        self._items: dict[str, ContextItem] = {}

    def put(self, item: ContextItem) -> None:
        self._items[item.item_id] = item

    def list_items(self) -> tuple[ContextItem, ...]:
        return tuple(self._items[k] for k in sorted(self._items.keys()))

    def delete_item(self, item_id: str) -> bool:
        return self._items.pop(item_id, None) is not None

    def delete_by_source(self, source: str) -> int:
        to_remove = [k for k, v in self._items.items() if v.source == source]
        for key in to_remove:
            del self._items[key]
        return len(to_remove)

    def purge_expired(self, *, now: float | None = None) -> int:
        current_ts = time.time() if now is None else now
        expired = [
            k
            for k, v in self._items.items()
            if v.expires_at_epoch is not None and v.expires_at_epoch <= current_ts
        ]
        for key in expired:
            del self._items[key]
        return len(expired)

    def clear(self) -> None:
        self._items.clear()
