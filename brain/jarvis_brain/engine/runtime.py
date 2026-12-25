"""High-level LocalAIEngine facade combining bridge, chat templates, tool parsing, and idle unload.

Author: Gemini
Strictly offline-only; delegates all model I/O to LocalEngineBridge + NativeHostDriver
and never falls back to hosted cloud APIs.
"""

from __future__ import annotations

import json
import threading
import time
import uuid
from dataclasses import dataclass
from pathlib import Path
from typing import Callable, Sequence

from ..planning import CancelToken
from .bridge import EngineBridgeError, LocalEngineBridge, NativeHostDriver
from .dto import (
    EngineBackend,
    EngineErrorCode,
    EngineGenerateEnvelope,
    EngineHealthSnapshot,
    EngineLoadEnvelope,
    EngineLoadResponse,
    EngineTelemetry,
)
from .templates import ChatMessage, ChatTemplateFormatter
from .tool_parser import ParsedModelOutput, parse_model_output


@dataclass(frozen=True)
class EngineChatResult:
    invocation_id: str
    raw_text: str
    parsed: ParsedModelOutput
    actual_backend: EngineBackend
    telemetry: EngineTelemetry
    dropped_history_messages: int


class LocalAIEngine:
    """Complete offline Phase 1 Local AI Engine orchestrator (power-first idle unload)."""

    def __init__(
        self,
        driver: NativeHostDriver | None = None,
        *,
        model_root: Path | None = None,
        resource_probe: Callable[[], tuple[int, bool, bool]] | None = None,
        template_id: str = "chatml",
        idle_unload_s: float = 300.0,
        clock: Callable[[], float] | None = None,
    ) -> None:
        self.bridge = LocalEngineBridge(
            driver=driver,
            model_root=model_root,
            resource_probe=resource_probe,
        )
        self.formatter = ChatTemplateFormatter(template_id=template_id)
        self.idle_unload_s = max(1.0, float(idle_unload_s))
        self._clock = clock or time.monotonic
        self._state_lock = threading.Lock()
        self._last_used_ts: float | None = None

    def load(self, envelope: EngineLoadEnvelope) -> EngineLoadResponse:
        resp = self.bridge.load(envelope)
        with self._state_lock:
            self._last_used_ts = self._clock()
        return resp

    def load_from_json(self, raw_json: str) -> str:
        """JSON boundary entrypoint for Kotlin/Chaquopy callers."""
        try:
            payload = json.loads(raw_json)
            envelope = EngineLoadEnvelope.from_dict(payload)
            resp = self.load(envelope)
            return json.dumps(resp.to_dict(), sort_keys=True, ensure_ascii=False)
        except EngineBridgeError as exc:
            return exc.envelope.to_json()
        except (ValueError, KeyError, TypeError) as exc:
            err = EngineBridgeError(EngineErrorCode.INVALID_ENVELOPE, str(exc), recoverable=False)
            return err.envelope.to_json()

    def chat(
        self,
        messages: Sequence[ChatMessage],
        *,
        max_prompt_tokens: int = 1024,
        max_tokens: int = 128,
        max_output_chars: int = 8192,
        timeout_s: float = 30.0,
        temperature: float = 0.2,
        cancel_token: CancelToken | None = None,
    ) -> EngineChatResult:
        formatted = self.formatter.format(messages, max_prompt_tokens=max_prompt_tokens)
        invocation_id = f"chat-{uuid.uuid4().hex[:12]}"
        gen_env = EngineGenerateEnvelope(
            invocation_id=invocation_id,
            prompt=formatted.prompt,
            max_tokens=max_tokens,
            max_output_chars=max_output_chars,
            timeout_s=timeout_s,
            temperature=temperature,
            stop_sequences=formatted.stop_sequences,
        )
        res = self.bridge.generate(gen_env, cancel_token=cancel_token)
        with self._state_lock:
            self._last_used_ts = self._clock()
        parsed = parse_model_output(res.text)
        return EngineChatResult(
            invocation_id=invocation_id,
            raw_text=res.text,
            parsed=parsed,
            actual_backend=res.actual_backend,
            telemetry=res.telemetry,
            dropped_history_messages=formatted.dropped_messages,
        )

    def unload_if_idle(self) -> bool:
        """Release model memory when idle longer than idle_unload_s (power-first rule)."""
        with self._state_lock:
            if self._last_used_ts is None or not self.bridge.health().loaded:
                return False
            elapsed = self._clock() - self._last_used_ts
            if elapsed < self.idle_unload_s:
                return False
            self.bridge.unload()
            self._last_used_ts = None
            return True

    def unload(self) -> None:
        with self._state_lock:
            self.bridge.unload()
            self._last_used_ts = None

    def health(self) -> EngineHealthSnapshot:
        return self.bridge.health()

    def health_json(self) -> str:
        return json.dumps(self.health().to_dict(), sort_keys=True, ensure_ascii=False)
