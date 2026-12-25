"""Deny-by-default policy checks for offline inference, paths, shell blocking, and tool risk."""

from __future__ import annotations

import os
import posixpath
import re
import threading
import time
import uuid
from dataclasses import dataclass
from typing import Any

from jarvis_brain.domain import (
    ApprovalDecision,
    ErrorCode,
    MindConfig,
    MindError,
    PolicyAuditRecord,
    RecoveryClass,
    RiskLevel,
    Severity,
)

# Conservative patterns detecting shell/command execution attempts from untrusted output.
_SHELL_PATTERNS = (
    re.compile(r"(?:^|[;&|]\s*)(?:rm\s+-rf|sudo|chmod|chown|curl|wget|nc|bash|sh|zsh|cmd\.exe|powershell|python\s+-c)\b", re.IGNORECASE),
    re.compile(r"\$\([^)]+\)"),
    re.compile(r"`[^`]+`"),
    re.compile(r"(?:&&|\|\|)\s*\w+"),
)

_ESCALATION_PREFIXES = (
    "vault.",
    "credential.",
    "secret.",
    "keystore.",
    "network.",
    "shell.",
    "root.",
    "system.grant_permission",
    "system.bypass_lock",
)

_REMOTE_URL_RE = re.compile(r"^\s*https?://", re.IGNORECASE)
_LOCAL_LOOPBACK_HOSTS = frozenset({"localhost", "127.0.0.1", "::1"})


@dataclass(frozen=True)
class PolicyDecision:
    allowed: bool
    requires_approval: bool
    risk: RiskLevel
    code: ErrorCode | None = None
    reason: str = "allowed"


class PolicyEvaluator:
    """Enforces JARVIS Phase 1 trust boundaries with deny-by-default semantics and audit logging."""

    def __init__(self, config: MindConfig) -> None:
        self.config = config
        self._audit: list[PolicyAuditRecord] = []
        self._lock = threading.Lock()

    def _record_audit(
        self,
        action: str,
        target: str,
        *,
        allowed: bool,
        code: ErrorCode | None,
        reason: str,
        risk: RiskLevel = RiskLevel.LOW,
    ) -> PolicyAuditRecord:
        rec = PolicyAuditRecord(
            audit_id=f"pol-{uuid.uuid4().hex[:12]}",
            timestamp=time.time(),
            action=action,
            target=target,
            allowed=allowed,
            code=code,
            reason=reason,
            risk=risk,
        )
        with self._lock:
            self._audit.append(rec)
        return rec

    def audit_records(self) -> tuple[PolicyAuditRecord, ...]:
        with self._lock:
            return tuple(self._audit)

    def clear_audit(self) -> None:
        with self._lock:
            self._audit.clear()

    def ensure_offline_only(self, target: str | None = None) -> None:
        """Block any remote endpoint or hosted AI fallback request."""
        if not self.config.offline_only or self.config.allow_remote_endpoints:
            self._record_audit(
                "offline_check",
                target or "config",
                allowed=False,
                code=ErrorCode.NETWORK_FORBIDDEN,
                reason="remote endpoints disabled",
                risk=RiskLevel.CRITICAL,
            )
            raise MindError(
                ErrorCode.NETWORK_FORBIDDEN,
                "Offline-only policy violation: remote endpoints are disabled.",
                severity=Severity.CRITICAL,
            )
        if target and _REMOTE_URL_RE.match(target):
            # Reject all external URLs; Phase 1 allows zero remote inference calls.
            host = target.split("://", 1)[1].split("/", 1)[0].split(":", 1)[0].lower()
            if host not in _LOCAL_LOOPBACK_HOSTS:
                self._record_audit(
                    "offline_check",
                    host,
                    allowed=False,
                    code=ErrorCode.CLOUD_FALLBACK_FORBIDDEN,
                    reason=f"remote endpoint denied: {host}",
                    risk=RiskLevel.CRITICAL,
                )
                raise MindError(
                    ErrorCode.CLOUD_FALLBACK_FORBIDDEN,
                    f"Remote endpoint denied by offline-only policy: {host}",
                    severity=Severity.CRITICAL,
                )

    def ensure_no_cloud_fallback(self, attempted_fallback: bool) -> None:
        if attempted_fallback or self.config.allow_cloud_fallback:
            self._record_audit(
                "cloud_fallback_check",
                "cloud_fallback",
                allowed=False,
                code=ErrorCode.CLOUD_FALLBACK_FORBIDDEN,
                reason="silent cloud fallback prohibited",
                risk=RiskLevel.CRITICAL,
            )
            raise MindError(
                ErrorCode.CLOUD_FALLBACK_FORBIDDEN,
                "Silent cloud fallback after local model failure is prohibited.",
                severity=Severity.CRITICAL,
            )

    def check_escalation(self, tool_id: str, *, origin: str = "router") -> None:
        """Deny requests attempting credential, Vault, shell, root, or permission escalation."""
        lowered = tool_id.strip().lower()
        if any(lowered.startswith(prefix) for prefix in _ESCALATION_PREFIXES):
            self._record_audit(
                "escalation_check",
                tool_id,
                allowed=False,
                code=ErrorCode.PRIVILEGE_ESCALATION_DENIED,
                reason=f"Privilege escalation denied for '{tool_id}' from origin='{origin}'.",
                risk=RiskLevel.CRITICAL,
            )
            raise MindError(
                ErrorCode.PRIVILEGE_ESCALATION_DENIED,
                f"Privilege escalation denied for '{tool_id}'.",
                severity=Severity.CRITICAL,
                recovery=RecoveryClass.NON_RETRYABLE,
            )

    def validate_safe_path(self, raw_path: str, allowed_root: str = "") -> str:
        """Reject path traversal, null bytes, Windows drive escapes, and symlink tricks."""
        if not isinstance(raw_path, str) or not raw_path.strip():
            self._record_audit(
                "path_check", "<empty>", allowed=False,
                code=ErrorCode.PATH_TRAVERSAL_REJECTED, reason="empty path", risk=RiskLevel.MEDIUM,
            )
            raise MindError(
                ErrorCode.PATH_TRAVERSAL_REJECTED,
                "Path must be a non-empty string.",
                severity=Severity.WARNING,
            )
        if "\x00" in raw_path:
            self._record_audit(
                "path_check", "<nul>", allowed=False,
                code=ErrorCode.PATH_TRAVERSAL_REJECTED, reason="nul byte", risk=RiskLevel.HIGH,
            )
            raise MindError(
                ErrorCode.PATH_TRAVERSAL_REJECTED,
                "Path contains NUL byte.",
                severity=Severity.ERROR,
            )
        # Reject backslashes normalized into traversal on POSIX.
        normalized_slashes = raw_path.replace("\\", "/")
        if re.match(r"^[A-Za-z]:/", normalized_slashes):
            self._record_audit(
                "path_check", raw_path, allowed=False,
                code=ErrorCode.PATH_TRAVERSAL_REJECTED, reason="drive-letter path", risk=RiskLevel.HIGH,
            )
            raise MindError(
                ErrorCode.PATH_TRAVERSAL_REJECTED,
                "Absolute drive-letter paths are rejected.",
                severity=Severity.ERROR,
            )
        if normalized_slashes.startswith("/") and not allowed_root:
            self._record_audit(
                "path_check", raw_path, allowed=False,
                code=ErrorCode.PATH_TRAVERSAL_REJECTED, reason="absolute path without root", risk=RiskLevel.HIGH,
            )
            raise MindError(
                ErrorCode.PATH_TRAVERSAL_REJECTED,
                "Absolute paths are rejected without an explicit allowed_root.",
                severity=Severity.ERROR,
            )

        parts = normalized_slashes.split("/")
        if ".." in parts:
            self._record_audit(
                "path_check", raw_path, allowed=False,
                code=ErrorCode.PATH_TRAVERSAL_REJECTED, reason="parent traversal '..'", risk=RiskLevel.HIGH,
            )
            raise MindError(
                ErrorCode.PATH_TRAVERSAL_REJECTED,
                f"Path traversal segment '..' rejected in path: {raw_path}",
                severity=Severity.ERROR,
            )

        cleaned = posixpath.normpath(normalized_slashes)
        if cleaned.startswith("..") or "/.." in cleaned:
            self._record_audit(
                "path_check", raw_path, allowed=False,
                code=ErrorCode.PATH_TRAVERSAL_REJECTED, reason="normalized escape", risk=RiskLevel.HIGH,
            )
            raise MindError(
                ErrorCode.PATH_TRAVERSAL_REJECTED,
                f"Normalized path escapes allowed boundary: {raw_path}",
                severity=Severity.ERROR,
            )

        if allowed_root:
            root_real = os.path.realpath(allowed_root)
            joined = os.path.realpath(os.path.join(root_real, cleaned.lstrip("/")))
            if os.path.commonpath([root_real, joined]) != root_real:
                self._record_audit(
                    "path_check", raw_path, allowed=False,
                    code=ErrorCode.PATH_TRAVERSAL_REJECTED, reason="symlink escape", risk=RiskLevel.CRITICAL,
                )
                raise MindError(
                    ErrorCode.PATH_TRAVERSAL_REJECTED,
                    "Resolved path escapes allowed root directory.",
                    severity=Severity.ERROR,
                )
            self._record_audit(
                "path_check", cleaned, allowed=True, code=None, reason="within allowed_root", risk=RiskLevel.LOW,
            )
            return joined

        self._record_audit(
            "path_check", cleaned, allowed=True, code=None, reason="safe relative path", risk=RiskLevel.LOW,
        )
        return cleaned

    def reject_shell_command(self, value: str) -> None:
        """Detect and reject model-produced shell command strings."""
        if not isinstance(value, str):
            return
        for pat in _SHELL_PATTERNS:
            if pat.search(value):
                self._record_audit(
                    "shell_check", "<redacted_input>", allowed=False,
                    code=ErrorCode.SHELL_COMMAND_FORBIDDEN,
                    reason="shell command pattern rejected",
                    risk=RiskLevel.CRITICAL,
                )
                raise MindError(
                    ErrorCode.SHELL_COMMAND_FORBIDDEN,
                    "Shell command execution is strictly forbidden in JARVIS Mind.",
                    severity=Severity.CRITICAL,
                    recovery=RecoveryClass.NON_RETRYABLE,
                )

    def inspect_arguments(self, arguments: dict[str, Any]) -> None:
        """Scan tool argument strings for shell injection and traversal attempts."""
        for key, val in arguments.items():
            if isinstance(val, str):
                key_low = key.lower()
                if "path" in key_low or "file" in key_low or "dir" in key_low:
                    self.validate_safe_path(val)
                if "cmd" in key_low or "command" in key_low or "shell" in key_low:
                    self._record_audit(
                        "shell_check", f"arg:{key}", allowed=False,
                        code=ErrorCode.SHELL_COMMAND_FORBIDDEN,
                        reason=f"command-like argument '{key}' rejected",
                        risk=RiskLevel.CRITICAL,
                    )
                    raise MindError(
                        ErrorCode.SHELL_COMMAND_FORBIDDEN,
                        f"Argument '{key}' looks like a shell command and is rejected.",
                        severity=Severity.CRITICAL,
                    )
                self.reject_shell_command(val)
            elif isinstance(val, dict):
                self.inspect_arguments(val)

    def evaluate_tool(
        self,
        *,
        tool_id: str,
        risk: RiskLevel,
        approval: ApprovalDecision | None = None,
    ) -> PolicyDecision:
        if risk in (RiskLevel.HIGH, RiskLevel.CRITICAL):
            if approval is None or not approval.approved or approval.scope != tool_id:
                decision = PolicyDecision(
                    allowed=False,
                    requires_approval=True,
                    risk=risk,
                    code=ErrorCode.TOOL_APPROVAL_REQUIRED,
                    reason=f"Tool '{tool_id}' ({risk.value}) requires explicit owner approval.",
                )
                self._record_audit(
                    "evaluate_tool", tool_id, allowed=False,
                    code=decision.code, reason=decision.reason, risk=risk,
                )
                return decision
        decision = PolicyDecision(
            allowed=True,
            requires_approval=False,
            risk=risk,
            code=None,
            reason="approved" if approval and approval.approved else "low_risk_allowed",
        )
        self._record_audit(
            "evaluate_tool", tool_id, allowed=True, code=None, reason=decision.reason, risk=risk,
        )
        return decision
