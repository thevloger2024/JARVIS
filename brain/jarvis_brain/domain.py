"""Core typed domain models, enums, error taxonomy, and configuration for JARVIS Python Mind."""

from __future__ import annotations

from dataclasses import dataclass, field
from enum import Enum
from typing import Any


class ErrorCode(str, Enum):
    """Canonical typed error codes for Phase 1 Python Mind."""

    VALIDATION_ERROR = "VALIDATION_ERROR"
    EMPTY_INPUT = "EMPTY_INPUT"
    MALFORMED_INPUT = "MALFORMED_INPUT"
    INPUT_TOO_LONG = "INPUT_TOO_LONG"
    MODEL_MISSING = "MODEL_MISSING"
    MODEL_UNAVAILABLE = "MODEL_UNAVAILABLE"
    MODEL_INTEGRITY_FAILURE = "MODEL_INTEGRITY_FAILURE"
    MODEL_UNSUPPORTED_FORMAT = "MODEL_UNSUPPORTED_FORMAT"
    MODEL_MANIFEST_INVALID = "MODEL_MANIFEST_INVALID"
    TOKENIZER_TEMPLATE_MISMATCH = "TOKENIZER_TEMPLATE_MISMATCH"
    LOW_MEMORY_BLOCKED = "LOW_MEMORY_BLOCKED"
    THERMAL_DEFERRED = "THERMAL_DEFERRED"
    CONTEXT_BUDGET_EXCEEDED = "CONTEXT_BUDGET_EXCEEDED"
    INFERENCE_TIMEOUT = "INFERENCE_TIMEOUT"
    RUNTIME_CRASH = "RUNTIME_CRASH"
    NETWORK_FORBIDDEN = "NETWORK_FORBIDDEN"
    CLOUD_FALLBACK_FORBIDDEN = "CLOUD_FALLBACK_FORBIDDEN"
    PLAN_CYCLE_DETECTED = "PLAN_CYCLE_DETECTED"
    PLAN_BOUND_EXCEEDED = "PLAN_BOUND_EXCEEDED"
    RETRY_CEILING_EXCEEDED = "RETRY_CEILING_EXCEEDED"
    TASK_CANCELLED = "TASK_CANCELLED"
    CHECKPOINT_INCOMPATIBLE = "CHECKPOINT_INCOMPATIBLE"
    TOOL_UNKNOWN = "TOOL_UNKNOWN"
    TOOL_DENIED = "TOOL_DENIED"
    TOOL_APPROVAL_REQUIRED = "TOOL_APPROVAL_REQUIRED"
    TOOL_SCHEMA_INVALID = "TOOL_SCHEMA_INVALID"
    TOOL_TIMEOUT = "TOOL_TIMEOUT"
    PRIVILEGE_ESCALATION_DENIED = "PRIVILEGE_ESCALATION_DENIED"
    PATH_TRAVERSAL_REJECTED = "PATH_TRAVERSAL_REJECTED"
    SHELL_COMMAND_FORBIDDEN = "SHELL_COMMAND_FORBIDDEN"
    MEMORY_ADMISSION_DENIED = "MEMORY_ADMISSION_DENIED"
    MEMORY_IMPORT_INVALID = "MEMORY_IMPORT_INVALID"
    EXPERIENCE_UNVERIFIED = "EXPERIENCE_UNVERIFIED"
    AGENT_UNAUTHORIZED = "AGENT_UNAUTHORIZED"
    AGENT_BUDGET_EXCEEDED = "AGENT_BUDGET_EXCEEDED"
    INTERNAL_ERROR = "INTERNAL_ERROR"


class Severity(str, Enum):
    INFO = "INFO"
    WARNING = "WARNING"
    ERROR = "ERROR"
    CRITICAL = "CRITICAL"


class RecoveryClass(str, Enum):
    NON_RETRYABLE = "NON_RETRYABLE"
    RETRYABLE = "RETRYABLE"
    RECOVERABLE_DEGRADED = "RECOVERABLE_DEGRADED"
    USER_ACTION_REQUIRED = "USER_ACTION_REQUIRED"
    APPROVAL_REQUIRED = "APPROVAL_REQUIRED"


class ScriptType(str, Enum):
    LATIN = "latin"
    DEVANAGARI = "devanagari"
    MIXED = "mixed"
    OTHER = "other"


class LanguageTag(str, Enum):
    ENGLISH = "en"
    HINDI = "hi"
    HINGLISH_ROMAN = "hi-Latn"
    HINGLISH_MIXED = "hi-en-mixed"
    UNKNOWN = "und"


class RiskLevel(str, Enum):
    LOW = "LOW"
    MEDIUM = "MEDIUM"
    HIGH = "HIGH"
    CRITICAL = "CRITICAL"


class TaskStatus(str, Enum):
    PENDING = "PENDING"
    RUNNING = "RUNNING"
    WAITING_APPROVAL = "WAITING_APPROVAL"
    DEFERRED = "DEFERRED"
    COMPLETED = "COMPLETED"
    FAILED = "FAILED"
    CANCELLED = "CANCELLED"
    RECOVERING = "RECOVERING"


class BackendKind(str, Enum):
    NONE = "none"
    CPU = "cpu"
    GPU = "gpu"
    NPU = "npu"


class ModelRuntimeState(str, Enum):
    UNAVAILABLE = "MODEL_UNAVAILABLE"
    MISSING = "MODEL_MISSING"
    UNLOADED = "UNLOADED"
    LOADING = "LOADING"
    READY = "READY"
    ERROR = "ERROR"
    DEFERRED_THERMAL = "DEFERRED_THERMAL"
    BLOCKED_LOW_MEMORY = "BLOCKED_LOW_MEMORY"
    UNSUPPORTED = "MODEL_UNSUPPORTED_FORMAT"


class MemoryCategory(str, Enum):
    FACT = "fact"
    PREFERENCE = "preference"
    CORRECTION = "correction"
    NOTE = "note"
    TASK_SUMMARY = "task_summary"


class RetentionPolicy(str, Enum):
    SESSION = "session"
    DAYS_30 = "30d"
    DAYS_365 = "365d"
    UNTIL_DELETED = "until_deleted"


class PowerMode(str, Enum):
    DEEP_SLEEP = "deep_sleep"
    LOW_POWER = "low_power"
    BALANCED = "balanced"
    ACTIVE = "active"
    EMERGENCY = "emergency"


class ThermalState(str, Enum):
    NOMINAL = "nominal"
    WARM = "warm"
    HIGH = "high"
    CRITICAL = "critical"


class PrivacyClass(str, Enum):
    """Canonical data classification ladder aligned with MODEL_DATA_TREE."""

    PUBLIC = "public"
    INTERNAL = "internal"
    PRIVATE = "private"
    SENSITIVE = "sensitive"
    VAULT = "vault"


class ReviewStatus(str, Enum):
    """Review lifecycle for verified experience ledger entries."""

    PROPOSED = "proposed"
    ACCEPTED = "accepted"
    REJECTED = "rejected"
    SUPERSEDED = "superseded"


class MindError(Exception):
    """Typed, structured exception carrying severity and recovery metadata."""

    def __init__(
        self,
        code: ErrorCode,
        message: str,
        *,
        severity: Severity = Severity.ERROR,
        recovery: RecoveryClass = RecoveryClass.NON_RETRYABLE,
        details: dict[str, Any] | None = None,
    ) -> None:
        super().__init__(message)
        self.code = code
        self.message = message
        self.severity = severity
        self.recovery = recovery
        self.details = dict(details) if details else {}

    def to_dict(self) -> dict[str, Any]:
        return {
            "code": self.code.value,
            "message": self.message,
            "severity": self.severity.value,
            "recovery": self.recovery.value,
            "details": self.details,
        }


@dataclass(frozen=True)
class MindConfig:
    """Immutable runtime configuration for JarvisMind."""

    schema_version: str = "1.0.0"
    max_input_chars: int = 4096
    max_context_tokens: int = 1024
    max_kv_cache_tokens: int = 1024
    max_plan_steps: int = 12
    max_retries: int = 2
    min_free_ram_mb: int = 512
    inference_timeout_s: float = 10.0
    offline_only: bool = True
    allow_cloud_fallback: bool = False
    allow_remote_endpoints: bool = False
    default_backend: BackendKind = BackendKind.CPU
    enable_gpu_fallback_to_cpu: bool = True
    power_mode: PowerMode = PowerMode.BALANCED

    def __post_init__(self) -> None:
        if not self.offline_only:
            raise MindError(
                ErrorCode.NETWORK_FORBIDDEN,
                "JARVIS Phase 1 baseline requires offline_only=True.",
                severity=Severity.CRITICAL,
            )
        if self.allow_cloud_fallback or self.allow_remote_endpoints:
            raise MindError(
                ErrorCode.CLOUD_FALLBACK_FORBIDDEN,
                "Hosted inference and silent cloud fallback are strictly forbidden.",
                severity=Severity.CRITICAL,
            )
        if self.max_input_chars <= 0:
            raise MindError(ErrorCode.VALIDATION_ERROR, "max_input_chars must be positive.")
        if self.max_context_tokens <= 0 or self.max_kv_cache_tokens <= 0:
            raise MindError(ErrorCode.VALIDATION_ERROR, "Context and KV cache budgets must be positive.")
        if self.max_plan_steps <= 0:
            raise MindError(ErrorCode.VALIDATION_ERROR, "max_plan_steps must be positive.")
        if self.max_retries < 0:
            raise MindError(ErrorCode.VALIDATION_ERROR, "max_retries cannot be negative.")


@dataclass(frozen=True)
class DeviceSnapshot:
    """Caller-supplied resource snapshot used by model/policy admission gates."""

    available_ram_mb: int = 1024
    thermal_state: ThermalState = ThermalState.NOMINAL
    network_enabled: bool = False
    is_main_thread: bool = False
    power_mode: PowerMode = PowerMode.BALANCED
    free_storage_mb: int = 2048


@dataclass(frozen=True)
class RawRequest:
    """Inbound untrusted structured request envelope."""

    request_id: str
    text: str
    source: str = "user_text"
    locale_hint: str | None = None
    metadata: dict[str, Any] = field(default_factory=dict)
    approved_tools: tuple[str, ...] = ()
    requested_backend: BackendKind | None = None
    require_model: bool = False


@dataclass(frozen=True)
class ParsedInput:
    """Validated, bounded, Unicode-preserving parsed request."""

    request_id: str
    original_text: str
    bounded_text: str
    was_truncated: bool
    original_length: int
    bounded_length: int
    source: str
    locale_hint: str | None
    metadata: dict[str, Any]
    approved_tools: tuple[str, ...]
    requested_backend: BackendKind | None
    require_model: bool


@dataclass(frozen=True)
class LanguageResult:
    """Result of Hindi / English / Hinglish script detection and normalization."""

    language: LanguageTag
    script: ScriptType
    original_text: str
    normalized_text: str
    code_switched: bool
    devanagari_ratio: float
    latin_ratio: float
    detected_tokens: tuple[str, ...] = ()


@dataclass(frozen=True)
class ContextItem:
    """Single bounded context unit supplied to planning or inference."""

    item_id: str
    source: str
    content: str
    token_estimate: int
    permission_scope: str = "local"
    relevance: float = 1.0
    is_private: bool = False
    expires_at_epoch: float | None = None
    topic: str | None = None
    privacy_class: PrivacyClass = PrivacyClass.INTERNAL


@dataclass(frozen=True)
class ContextBundle:
    """Assembled, permission-filtered, budget-bounded context."""

    items: tuple[ContextItem, ...]
    total_tokens: int
    budget_tokens: int
    dropped_item_ids: tuple[str, ...]
    conflicts: tuple[tuple[str, str], ...]
    contains_private_data: bool


@dataclass(frozen=True)
class ApprovalDecision:
    """Explicit owner approval record for high-risk actions."""

    approved: bool
    approver: str
    reason: str
    scope: str


@dataclass(frozen=True)
class ToolProposal:
    """Untrusted tool invocation proposal (from router or local model)."""

    tool_id: str
    arguments: dict[str, Any]
    origin: str = "router"
    confidence: float = 1.0


@dataclass(frozen=True)
class ToolResult:
    """Validated tool execution result."""

    tool_id: str
    ok: bool
    output: dict[str, Any]
    error: dict[str, Any] | None = None


@dataclass(frozen=True)
class ResponsePayload:
    """Structured final output returned by JarvisMind."""

    request_id: str
    status: str
    text: str
    language: LanguageTag
    original_text: str
    normalized_text: str
    was_truncated: bool
    intent: str
    model_used: bool
    model_state: ModelRuntimeState
    actual_backend: BackendKind
    contract_only: bool
    tool_results: tuple[ToolResult, ...] = ()
    sources: tuple[str, ...] = ()
    uncertainty: str | None = None
    warnings: tuple[str, ...] = ()
    error: dict[str, Any] | None = None
    task_id: str | None = None


@dataclass(frozen=True)
class PolicyAuditRecord:
    """Immutable audit record emitted for every policy decision."""

    audit_id: str
    timestamp: float
    action: str
    target: str
    allowed: bool
    code: ErrorCode | None
    reason: str
    risk: RiskLevel = RiskLevel.LOW


@dataclass(frozen=True)
class ToolAuditRecord:
    """Immutable audit record emitted for every ToolBroker invocation attempt."""

    audit_id: str
    timestamp: float
    tool_id: str
    origin: str
    allowed: bool
    ok: bool
    duration_ms: float
    error_code: str | None = None
    cancelled: bool = False


@dataclass(frozen=True)
class ResourceMetrics:
    """Measured or contract-reported resource telemetry (desktop/container vs device flagged)."""

    model_id: str | None = None
    cpu_percent: float = 0.0
    ram_mb: float = 0.0
    storage_mb: float = 0.0
    model_load_ms: float = 0.0
    inference_latency_ms: float = 0.0
    first_token_latency_ms: float = 0.0
    tokens_per_second: float = 0.0
    idle_state: bool = True
    resources_cleaned: bool = True
    cancelled: bool = False
    measurement_env: str = "contract_only"
