"""Deterministic chat-template prompt builder and KV-cache budget trimmer.

Supports chatml (Qwen2/Qwen3), llama3-chat, gemma-chat, and plain templates
using pure Python 3.11 stdlib. Preserves Hindi/Devanagari, Hinglish, and English
Unicode text while keeping prompts strictly within the configured token budget.
"""

from __future__ import annotations

from dataclasses import dataclass
from typing import Sequence

SUPPORTED_CHAT_TEMPLATES = frozenset({"chatml", "qwen2-chat", "llama3-chat", "gemma-chat", "plain"})
_VALID_ROLES = frozenset({"system", "user", "assistant"})


@dataclass(frozen=True)
class ChatMessage:
    role: str
    content: str

    def validate(self) -> None:
        if self.role not in _VALID_ROLES:
            raise ValueError(f"Unsupported chat role: {self.role!r}")
        if not isinstance(self.content, str):
            raise ValueError("ChatMessage content must be a string")
        if "\x00" in self.content:
            raise ValueError("ChatMessage content must not contain NUL bytes")


def estimate_token_count(text: str) -> int:
    """Conservative offline token estimator (accounts for denser Devanagari UTF-8)."""
    if not text:
        return 0
    utf8_len = len(text.encode("utf-8"))
    words = len(text.split())
    # Conservative upper bound so low-RAM Android devices do not overflow KV cache.
    return max(1, words, (utf8_len + 2) // 3)


@dataclass(frozen=True)
class FormattedPrompt:
    template_id: str
    prompt: str
    estimated_tokens: int
    dropped_messages: int
    stop_sequences: tuple[str, ...]


class ChatTemplateFormatter:
    """Formats conversation turns into a bounded, template-compliant local LLM prompt."""

    def __init__(self, template_id: str = "chatml") -> None:
        normalized = template_id.strip().lower()
        if normalized not in SUPPORTED_CHAT_TEMPLATES:
            raise ValueError(
                f"Unsupported chat template '{template_id}'. Supported: {sorted(SUPPORTED_CHAT_TEMPLATES)}"
            )
        self.template_id = normalized

    def stop_sequences(self) -> tuple[str, ...]:
        if self.template_id in ("chatml", "qwen2-chat"):
            return ("<|im_end|>", "<|endoftext|>")
        if self.template_id == "llama3-chat":
            return ("<|eot_id|>", "<|end_of_text|>")
        if self.template_id == "gemma-chat":
            return ("<end_of_turn>", "<eos>")
        return ("\nUser:",)

    def _render_message(self, msg: ChatMessage) -> str:
        if self.template_id in ("chatml", "qwen2-chat"):
            return f"<|im_start|>{msg.role}\n{msg.content}<|im_end|>\n"
        if self.template_id == "llama3-chat":
            return f"<|start_header_id|>{msg.role}<|end_header_id|>\n\n{msg.content}<|eot_id|>"
        if self.template_id == "gemma-chat":
            role = "model" if msg.role == "assistant" else "user"
            prefix = "[System]\n" if msg.role == "system" else ""
            return f"<start_of_turn>{role}\n{prefix}{msg.content}<end_of_turn>\n"
        label = msg.role.capitalize()
        return f"{label}: {msg.content}\n"

    def _generation_prefix(self) -> str:
        if self.template_id in ("chatml", "qwen2-chat"):
            return "<|im_start|>assistant\n"
        if self.template_id == "llama3-chat":
            return "<|start_header_id|>assistant<|end_header_id|>\n\n"
        if self.template_id == "gemma-chat":
            return "<start_of_turn>model\n"
        return "Assistant: "

    def format(
        self,
        messages: Sequence[ChatMessage],
        *,
        max_prompt_tokens: int = 1024,
    ) -> FormattedPrompt:
        if not messages:
            raise ValueError("messages must not be empty")
        if isinstance(max_prompt_tokens, bool) or max_prompt_tokens < 16:
            raise ValueError("max_prompt_tokens must be >= 16")

        for m in messages:
            m.validate()

        system_msgs = [m for m in messages if m.role == "system"]
        dialog_msgs = [m for m in messages if m.role != "system"]
        if not dialog_msgs:
            raise ValueError("messages must contain at least one user or assistant message")

        suffix = self._generation_prefix()
        used = estimate_token_count(suffix)

        # The latest dialog turn is mandatory, but it must never silently
        # exceed the declared prompt budget.
        latest_dialog = dialog_msgs[-1]
        latest_cost = estimate_token_count(self._render_message(latest_dialog))
        if used + latest_cost > max_prompt_tokens:
            raise ValueError("latest dialog message exceeds max_prompt_tokens")

        kept_system: list[ChatMessage] = []
        dropped = 0
        # Reserve space for the latest turn before admitting optional context.
        for sm in system_msgs:
            rendered = self._render_message(sm)
            cost = estimate_token_count(rendered)
            if used + cost + latest_cost <= max_prompt_tokens:
                kept_system.append(sm)
                used += cost
            else:
                dropped += 1

        kept_dialog_rev: list[ChatMessage] = [latest_dialog]
        used += latest_cost
        # Add older dialog turns from newest to oldest while the total remains bounded.
        for dm in reversed(dialog_msgs[:-1]):
            rendered = self._render_message(dm)
            cost = estimate_token_count(rendered)
            if used + cost <= max_prompt_tokens:
                kept_dialog_rev.append(dm)
                used += cost
            else:
                dropped += 1

        ordered = kept_system + list(reversed(kept_dialog_rev))
        prompt = "".join(self._render_message(m) for m in ordered) + suffix
        return FormattedPrompt(
            template_id=self.template_id,
            prompt=prompt,
            estimated_tokens=estimate_token_count(prompt),
            dropped_messages=dropped,
            stop_sequences=self.stop_sequences(),
        )
