"""Typed allowlisted tool broker with schema validation, policy gates, and safe built-ins."""

from __future__ import annotations

import concurrent.futures
import threading
import time
import uuid
from dataclasses import dataclass, field
from datetime import datetime, timezone
from typing import Any, Callable

from jarvis_brain.domain import (
    ApprovalDecision,
    ErrorCode,
    MindError,
    RecoveryClass,
    RiskLevel,
    Severity,
    ToolAuditRecord,
    ToolProposal,
    ToolResult,
)
from jarvis_brain.policy import PolicyEvaluator


@dataclass(frozen=True)
class ToolSpec:
    tool_id: str
    description: str
    risk: RiskLevel
    required_args: dict[str, type]
    optional_args: dict[str, type]
    handler: Callable[[dict[str, Any]], dict[str, Any]]
    requires_offline_safe: bool = True
    timeout_s: float = 5.0
    output_schema: dict[str, type] = field(default_factory=dict)


class ToolBroker:
    """Only executes explicitly registered typed tool IDs after policy, timeout, and schema checks."""

    def __init__(self, policy: PolicyEvaluator) -> None:
        self.policy = policy
        self._registry: dict[str, ToolSpec] = {}
        self._audit: list[ToolAuditRecord] = []
        self._lock = threading.Lock()

    def _record_audit(
        self,
        *,
        tool_id: str,
        origin: str,
        allowed: bool,
        ok: bool,
        duration_ms: float,
        error_code: str | None = None,
        cancelled: bool = False,
    ) -> None:
        rec = ToolAuditRecord(
            audit_id=f"tool-{uuid.uuid4().hex[:12]}",
            timestamp=time.time(),
            tool_id=tool_id,
            origin=origin,
            allowed=allowed,
            ok=ok,
            duration_ms=round(duration_ms, 3),
            error_code=error_code,
            cancelled=cancelled,
        )
        with self._lock:
            self._audit.append(rec)

    def audit_records(self) -> tuple[ToolAuditRecord, ...]:
        with self._lock:
            return tuple(self._audit)

    def clear_audit(self) -> None:
        with self._lock:
            self._audit.clear()

    def register(self, spec: ToolSpec) -> None:
        if not spec.tool_id or "." not in spec.tool_id:
            raise MindError(
                ErrorCode.VALIDATION_ERROR,
                f"Tool ID must be namespaced (e.g. 'system.status'), got '{spec.tool_id}'.",
            )
        if spec.timeout_s <= 0:
            raise MindError(
                ErrorCode.VALIDATION_ERROR,
                f"Tool '{spec.tool_id}' timeout_s must be positive.",
            )
        self._registry[spec.tool_id] = spec

    def list_tools(self) -> tuple[str, ...]:
        return tuple(sorted(self._registry.keys()))

    def has_tool(self, tool_id: str) -> bool:
        return tool_id in self._registry

    def invoke(
        self,
        proposal: ToolProposal,
        *,
        approval: ApprovalDecision | None = None,
        cancel_token: Any | None = None,
        timeout_s: float | None = None,
    ) -> ToolResult:
        started = time.monotonic()

        # Always check for privilege/vault/network/shell escalation first.
        try:
            self.policy.check_escalation(proposal.tool_id, origin=proposal.origin)
        except MindError as exc:
            self._record_audit(
                tool_id=proposal.tool_id,
                origin=proposal.origin,
                allowed=False,
                ok=False,
                duration_ms=(time.monotonic() - started) * 1000.0,
                error_code=exc.code.value,
            )
            raise

        if proposal.tool_id not in self._registry:
            self._record_audit(
                tool_id=proposal.tool_id,
                origin=proposal.origin,
                allowed=False,
                ok=False,
                duration_ms=(time.monotonic() - started) * 1000.0,
                error_code=ErrorCode.TOOL_UNKNOWN.value,
            )
            raise MindError(
                ErrorCode.TOOL_UNKNOWN,
                f"Unknown tool ID denied: {proposal.tool_id}",
                severity=Severity.WARNING,
            )

        spec = self._registry[proposal.tool_id]

        try:
            # Inspect untrusted arguments for shell injection or path traversal.
            self.policy.inspect_arguments(proposal.arguments)

            # Validate argument schema (required keys, no unexpected keys, exact types).
            self._validate_schema(spec, proposal.arguments)

            # Risk & approval gate.
            decision = self.policy.evaluate_tool(
                tool_id=spec.tool_id,
                risk=spec.risk,
                approval=approval,
            )
            if not decision.allowed:
                raise MindError(
                    decision.code or ErrorCode.TOOL_DENIED,
                    decision.reason,
                    severity=Severity.WARNING,
                )

            # Cooperative cancellation check before dispatch.
            if cancel_token is not None and getattr(cancel_token, "is_cancelled", False):
                raise MindError(
                    ErrorCode.TASK_CANCELLED,
                    f"Tool '{spec.tool_id}' cancelled before execution.",
                    severity=Severity.INFO,
                    recovery=RecoveryClass.NON_RETRYABLE,
                )

            effective_timeout = spec.timeout_s if timeout_s is None else max(0.001, min(timeout_s, spec.timeout_s))
            output = self._run_with_timeout(spec, dict(proposal.arguments), effective_timeout)

            # Cooperative cancellation check after dispatch.
            if cancel_token is not None and getattr(cancel_token, "is_cancelled", False):
                raise MindError(
                    ErrorCode.TASK_CANCELLED,
                    f"Tool '{spec.tool_id}' cancelled during execution.",
                    severity=Severity.INFO,
                    recovery=RecoveryClass.NON_RETRYABLE,
                )

            self._validate_output_schema(spec, output)
        except MindError as exc:
            self._record_audit(
                tool_id=spec.tool_id,
                origin=proposal.origin,
                allowed=exc.code not in (ErrorCode.TOOL_DENIED, ErrorCode.TOOL_APPROVAL_REQUIRED),
                ok=False,
                duration_ms=(time.monotonic() - started) * 1000.0,
                error_code=exc.code.value,
                cancelled=(exc.code == ErrorCode.TASK_CANCELLED),
            )
            raise

        self._record_audit(
            tool_id=spec.tool_id,
            origin=proposal.origin,
            allowed=True,
            ok=True,
            duration_ms=(time.monotonic() - started) * 1000.0,
        )
        return ToolResult(tool_id=spec.tool_id, ok=True, output=output, error=None)

    def _run_with_timeout(
        self, spec: ToolSpec, args: dict[str, Any], timeout_s: float
    ) -> dict[str, Any]:
        # Run in a single-worker executor with non-blocking shutdown on timeout
        # so hung handlers cannot block the caller indefinitely.
        executor = concurrent.futures.ThreadPoolExecutor(max_workers=1)
        future = executor.submit(spec.handler, args)
        try:
            result = future.result(timeout=timeout_s)
        except concurrent.futures.TimeoutError as exc:
            future.cancel()
            executor.shutdown(wait=False, cancel_futures=True)
            raise MindError(
                ErrorCode.TOOL_TIMEOUT,
                f"Tool '{spec.tool_id}' exceeded timeout ({timeout_s}s).",
                severity=Severity.WARNING,
                recovery=RecoveryClass.RETRYABLE,
            ) from exc
        else:
            executor.shutdown(wait=True)
            return result

    def _validate_schema(self, spec: ToolSpec, args: dict[str, Any]) -> None:
        if not isinstance(args, dict):
            raise MindError(ErrorCode.TOOL_SCHEMA_INVALID, "Tool arguments must be a dict.")

        allowed_keys = set(spec.required_args.keys()) | set(spec.optional_args.keys())
        unexpected = set(args.keys()) - allowed_keys
        if unexpected:
            raise MindError(
                ErrorCode.TOOL_SCHEMA_INVALID,
                f"Unexpected arguments for '{spec.tool_id}': {sorted(unexpected)}",
            )

        missing = set(spec.required_args.keys()) - set(args.keys())
        if missing:
            raise MindError(
                ErrorCode.TOOL_SCHEMA_INVALID,
                f"Missing required arguments for '{spec.tool_id}': {sorted(missing)}",
            )

        type_map = {**spec.required_args, **spec.optional_args}
        for key, value in args.items():
            expected_type = type_map[key]
            # Prevent bool masquerading as int.
            if expected_type is int and isinstance(value, bool):
                raise MindError(
                    ErrorCode.TOOL_SCHEMA_INVALID,
                    f"Argument '{key}' for '{spec.tool_id}' must be int, not bool.",
                )
            if not isinstance(value, expected_type):
                raise MindError(
                    ErrorCode.TOOL_SCHEMA_INVALID,
                    f"Argument '{key}' for '{spec.tool_id}' expected {expected_type.__name__}, got {type(value).__name__}.",
                )

    def _validate_output_schema(self, spec: ToolSpec, output: dict[str, Any]) -> None:
        if not isinstance(output, dict):
            raise MindError(
                ErrorCode.TOOL_SCHEMA_INVALID,
                f"Tool '{spec.tool_id}' returned non-dict output.",
            )
        if not spec.output_schema:
            return
        missing = set(spec.output_schema.keys()) - set(output.keys())
        if missing:
            raise MindError(
                ErrorCode.TOOL_SCHEMA_INVALID,
                f"Tool '{spec.tool_id}' output missing keys: {sorted(missing)}",
            )
        for key, expected_type in spec.output_schema.items():
            value = output[key]
            if expected_type is int and isinstance(value, bool):
                raise MindError(
                    ErrorCode.TOOL_SCHEMA_INVALID,
                    f"Tool '{spec.tool_id}' output '{key}' must be int, not bool.",
                )
            if not isinstance(value, expected_type):
                raise MindError(
                    ErrorCode.TOOL_SCHEMA_INVALID,
                    f"Tool '{spec.tool_id}' output '{key}' expected {expected_type.__name__}, got {type(value).__name__}.",
                )


def build_default_broker(
    policy: PolicyEvaluator,
    *,
    status_provider: Callable[[], dict[str, Any]] | None = None,
    clock_provider: Callable[[], str] | None = None,
) -> ToolBroker:
    """Create a broker with safe, deterministic, offline-only built-in tools."""
    broker = ToolBroker(policy)

    broker.register(
        ToolSpec(
            tool_id="system.status",
            description="Return local offline health status snapshot.",
            risk=RiskLevel.LOW,
            required_args={},
            optional_args={},
            handler=lambda _args: status_provider() if status_provider else {"offline_only": True, "status": "ok"},
        )
    )
    broker.register(
        ToolSpec(
            tool_id="system.help",
            description="List safe local built-in commands.",
            risk=RiskLevel.LOW,
            required_args={},
            optional_args={},
            handler=lambda _args: {
                "commands": ["status", "help", "capabilities", "time", "remember", "recall", "forget"],
                "offline_only": True,
            },
        )
    )
    broker.register(
        ToolSpec(
            tool_id="system.capabilities",
            description="Report available Phase 1 deterministic capabilities without claiming unverified hardware features.",
            risk=RiskLevel.LOW,
            required_args={},
            optional_args={},
            handler=lambda _args: {
                "offline_only": True,
                "cloud_fallback": False,
                "languages": ["en", "hi", "hi-Latn", "hi-en-mixed"],
                "model_weights_bundled": False,
                "a07_coding_runtime_bundled": False,
            },
        )
    )
    broker.register(
        ToolSpec(
            tool_id="system.clock",
            description="Return current UTC ISO timestamp from the local system clock.",
            risk=RiskLevel.LOW,
            required_args={},
            optional_args={},
            handler=lambda _args: {
                "utc_iso": clock_provider() if clock_provider else datetime.now(timezone.utc).isoformat()
            },
        )
    )
    return broker
