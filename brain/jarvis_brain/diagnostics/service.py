"""Structured privacy-redacted diagnostics, health reporting, and recovery requests."""

from __future__ import annotations

import re
import threading
import time
from dataclasses import dataclass, field
from typing import Any

from jarvis_brain.domain import (
    BackendKind,
    ErrorCode,
    MindError,
    ModelRuntimeState,
    RecoveryClass,
    ResourceMetrics,
    Severity,
)

REDACTED = "[REDACTED]"

_SENSITIVE_KEY_TOKENS = (
    "secret",
    "token",
    "password",
    "passwd",
    "api_key",
    "apikey",
    "auth",
    "credential",
    "private",
    "vault",
    "otp",
    "pin",
    "ssn",
    "aadhaar",
    "voice_sample",
    "raw_audio",
    "context_body",
    "message_body",
)

_SECRET_PATTERNS = (
    re.compile(r"\b(?:sk|pk|ghp|hf)_[A-Za-z0-9_-]{8,}\b"),
    re.compile(r"\bAIza[0-9A-Za-z_-]{16,}\b"),
    re.compile(r"\bBearer\s+[A-Za-z0-9._-]{10,}\b", re.IGNORECASE),
    re.compile(r"\b\d{4,8}\b(?=\s*(?:is your otp|otp))", re.IGNORECASE),
)

_INLINE_SECRET_RE = re.compile(
    r"(?i)\b(otp|pin|password|passwd|token|api[_-]?key|secret)\s*[:=]\s*([^\s,;]+)"
)


def _is_sensitive_key(key: str) -> bool:
    lowered = key.lower()
    return any(tok in lowered for tok in _SENSITIVE_KEY_TOKENS)


def redact_text(text: str, private_values: tuple[str, ...] = ()) -> str:
    """Redact known private snippets, OTP/token patterns, and inline secrets."""
    result = text
    for pv in private_values:
        if pv and len(pv) >= 3:
            result = result.replace(pv, REDACTED)
    result = _INLINE_SECRET_RE.sub(lambda m: f"{m.group(1)}={REDACTED}", result)
    for pat in _SECRET_PATTERNS:
        result = pat.sub(REDACTED, result)
    return result


def redact_data(value: Any, private_values: tuple[str, ...] = ()) -> Any:
    """Recursively redact sensitive keys and pattern matches from structured logs."""
    if isinstance(value, dict):
        sanitized: dict[str, Any] = {}
        for k, v in value.items():
            key_str = str(k)
            if _is_sensitive_key(key_str):
                sanitized[key_str] = REDACTED
            else:
                sanitized[key_str] = redact_data(v, private_values)
        return sanitized
    if isinstance(value, (list, tuple)):
        return [redact_data(item, private_values) for item in value]
    if isinstance(value, str):
        return redact_text(value, private_values)
    return value


@dataclass(frozen=True)
class DiagnosticEvent:
    timestamp: float
    component: str
    event_type: str
    severity: Severity
    code: str | None
    summary: str
    payload: dict[str, Any] = field(default_factory=dict)


@dataclass(frozen=True)
class HealthReport:
    status: str
    offline_only: bool
    model_state: ModelRuntimeState
    actual_backend: BackendKind
    active_tasks: int
    error_count: int
    warnings: tuple[str, ...] = ()


@dataclass(frozen=True)
class RecoveryRequest:
    component: str
    error_code: ErrorCode
    recovery_class: RecoveryClass
    reason: str
    task_id: str | None = None
    preserve_state: bool = True


class DiagnosticsService:
    """Thread-safe ring-buffered diagnostics collector with strict redaction."""

    def __init__(self, max_events: int = 500) -> None:
        self._max_events = max(1, max_events)
        self._events: list[DiagnosticEvent] = []
        self._recovery_requests: list[RecoveryRequest] = []
        self._metrics: list[ResourceMetrics] = []
        self._error_count = 0
        self._lock = threading.Lock()

    def record(
        self,
        component: str,
        event_type: str,
        summary: str,
        *,
        severity: Severity = Severity.INFO,
        code: ErrorCode | str | None = None,
        payload: dict[str, Any] | None = None,
        private_values: tuple[str, ...] = (),
        now: float | None = None,
    ) -> DiagnosticEvent:
        clean_summary = redact_text(summary, private_values)
        clean_payload = redact_data(payload or {}, private_values)
        code_str = code.value if isinstance(code, ErrorCode) else code
        event = DiagnosticEvent(
            timestamp=time.time() if now is None else now,
            component=component,
            event_type=event_type,
            severity=severity,
            code=code_str,
            summary=clean_summary,
            payload=clean_payload,
        )
        with self._lock:
            if severity in (Severity.ERROR, Severity.CRITICAL):
                self._error_count += 1
            self._events.append(event)
            if len(self._events) > self._max_events:
                self._events = self._events[-self._max_events :]
        return event

    def record_error(
        self,
        component: str,
        error: MindError,
        *,
        private_values: tuple[str, ...] = (),
        task_id: str | None = None,
    ) -> DiagnosticEvent:
        event = self.record(
            component=component,
            event_type="error",
            summary=error.message,
            severity=error.severity,
            code=error.code,
            payload=error.details,
            private_values=private_values,
        )
        if error.recovery in (
            RecoveryClass.RETRYABLE,
            RecoveryClass.RECOVERABLE_DEGRADED,
        ):
            self.request_recovery(
                RecoveryRequest(
                    component=component,
                    error_code=error.code,
                    recovery_class=error.recovery,
                    reason=redact_text(error.message, private_values),
                    task_id=task_id,
                    preserve_state=True,
                )
            )
        return event

    def request_recovery(self, req: RecoveryRequest) -> None:
        with self._lock:
            self._recovery_requests.append(req)

    def events(self) -> tuple[DiagnosticEvent, ...]:
        with self._lock:
            return tuple(self._events)

    def recovery_requests(self) -> tuple[RecoveryRequest, ...]:
        with self._lock:
            return tuple(self._recovery_requests)

    def health(
        self,
        *,
        offline_only: bool,
        model_state: ModelRuntimeState,
        actual_backend: BackendKind,
        active_tasks: int = 0,
    ) -> HealthReport:
        warnings: list[str] = []
        if model_state in (ModelRuntimeState.UNAVAILABLE, ModelRuntimeState.MISSING):
            warnings.append("Local model unavailable; running deterministic local capabilities only.")
        elif model_state == ModelRuntimeState.DEFERRED_THERMAL:
            warnings.append("Model execution deferred due to thermal pressure.")
        elif model_state == ModelRuntimeState.BLOCKED_LOW_MEMORY:
            warnings.append("Model load blocked due to low available RAM.")

        status = "degraded" if warnings else "healthy"
        with self._lock:
            err_count = self._error_count
        return HealthReport(
            status=status,
            offline_only=offline_only,
            model_state=model_state,
            actual_backend=actual_backend,
            active_tasks=active_tasks,
            error_count=err_count,
            warnings=tuple(warnings),
        )

    def record_resource_metrics(self, metrics: ResourceMetrics) -> None:
        with self._lock:
            self._metrics.append(metrics)
            if len(self._metrics) > self._max_events:
                self._metrics = self._metrics[-self._max_events :]

    def latest_resource_metrics(self) -> ResourceMetrics | None:
        with self._lock:
            return self._metrics[-1] if self._metrics else None

    def resource_metrics_history(self) -> tuple[ResourceMetrics, ...]:
        with self._lock:
            return tuple(self._metrics)

    def report_corrupt_model(
        self,
        model_id: str,
        *,
        expected_sha256: str,
        actual_sha256: str,
    ) -> tuple[DiagnosticEvent, RecoveryRequest]:
        """Log checksum corruption and queue non-destructive safe recovery."""
        event = self.record(
            component="model_runtime",
            event_type="model_integrity_failure",
            summary=f"SHA-256 mismatch for model '{model_id}'; safe recovery queued.",
            severity=Severity.CRITICAL,
            code=ErrorCode.MODEL_INTEGRITY_FAILURE,
            payload={
                "model_id": model_id,
                "expected_sha256": expected_sha256,
                "actual_sha256": actual_sha256,
            },
        )
        req = RecoveryRequest(
            component="model_runtime",
            error_code=ErrorCode.MODEL_INTEGRITY_FAILURE,
            recovery_class=RecoveryClass.USER_ACTION_REQUIRED,
            reason=f"Model '{model_id}' failed checksum verification; unload and re-verify.",
            preserve_state=True,
        )
        self.request_recovery(req)
        return event, req

    def clear(self) -> None:
        with self._lock:
            self._events.clear()
            self._recovery_requests.clear()
            self._metrics.clear()
            self._error_count = 0
