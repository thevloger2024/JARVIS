"""Typed, JSON-serializable DTOs for the Kotlin <-> Python Local AI Engine bridge.

Aligned 1-to-1 with app/src/main/java/com/example/engine/EngineBridgeContracts.kt.
Pure Python 3.11 stdlib; strictly offline; preserves Unicode (Hindi/Hinglish/English).
"""

from __future__ import annotations

import json
import re
from dataclasses import dataclass
from enum import Enum
from pathlib import Path
from typing import Any

BRIDGE_PROTOCOL_VERSION = "1.0.0"

_SHA256_RE = re.compile(r"^[0-9a-fA-F]{64}$")
_SAFE_FORMATS = frozenset({"gguf", "litertlm", "tflite"})


class EngineBackend(str, Enum):
    NONE = "none"
    CPU = "cpu"
    GPU = "gpu"
    NPU = "npu"


class EngineErrorCode(str, Enum):
    INVALID_ENVELOPE = "INVALID_ENVELOPE"
    MODEL_UNAVAILABLE = "MODEL_UNAVAILABLE"
    MODEL_MISSING = "MODEL_MISSING"
    MODEL_INTEGRITY_FAILURE = "MODEL_INTEGRITY_FAILURE"
    UNSUPPORTED_FORMAT = "UNSUPPORTED_FORMAT"
    BACKEND_UNAVAILABLE = "BACKEND_UNAVAILABLE"
    OFF_MAIN_THREAD_REQUIRED = "OFF_MAIN_THREAD_REQUIRED"
    LOW_MEMORY = "LOW_MEMORY"
    THERMAL_DEFERRED = "THERMAL_DEFERRED"
    CONTEXT_BUDGET_EXCEEDED = "CONTEXT_BUDGET_EXCEEDED"
    STREAM_OUT_OF_ORDER = "STREAM_OUT_OF_ORDER"
    UTF8_DECODE_ERROR = "UTF8_DECODE_ERROR"
    TIMEOUT = "TIMEOUT"
    CANCELLED = "CANCELLED"
    RUNTIME_CRASH = "RUNTIME_CRASH"
    OFFLINE_POLICY_VIOLATION = "OFFLINE_POLICY_VIOLATION"


@dataclass(frozen=True)
class EngineErrorEnvelope:
    code: EngineErrorCode
    message: str
    recoverable: bool = True
    protocol_version: str = BRIDGE_PROTOCOL_VERSION

    def to_dict(self) -> dict[str, Any]:
        return {
            "protocol_version": self.protocol_version,
            "code": self.code.value,
            "message": self.message,
            "recoverable": self.recoverable,
        }

    def to_json(self) -> str:
        return json.dumps(self.to_dict(), sort_keys=True, ensure_ascii=False)

    @classmethod
    def from_dict(cls, data: dict[str, Any]) -> "EngineErrorEnvelope":
        if not isinstance(data, dict):
            raise ValueError("EngineErrorEnvelope payload must be a dict")
        return cls(
            code=EngineErrorCode(str(data["code"])),
            message=str(data.get("message", "")),
            recoverable=bool(data.get("recoverable", True)),
            protocol_version=str(data.get("protocol_version", BRIDGE_PROTOCOL_VERSION)),
        )


@dataclass(frozen=True)
class EngineLoadEnvelope:
    model_id: str
    artifact_path: str
    model_format: str
    sha256: str
    context_tokens: int
    estimated_ram_mb: int
    preferred_backend: EngineBackend = EngineBackend.CPU
    threads: int = 4
    allow_cpu_fallback: bool = True
    protocol_version: str = BRIDGE_PROTOCOL_VERSION

    def validate(self) -> None:
        if self.protocol_version != BRIDGE_PROTOCOL_VERSION:
            raise ValueError(f"Unsupported protocol_version: {self.protocol_version}")
        if not self.model_id or not self.model_id.strip():
            raise ValueError("model_id must be non-empty")
        if not self.artifact_path or "\x00" in self.artifact_path:
            raise ValueError("artifact_path must be a non-empty valid path")
        if ".." in Path(self.artifact_path.replace("\\", "/")).parts:
            raise ValueError("artifact_path must not contain parent traversal")
        if self.model_format.lower() not in _SAFE_FORMATS:
            raise ValueError(f"Unsupported model_format: {self.model_format}")
        if not _SHA256_RE.match(self.sha256):
            raise ValueError("sha256 must be a 64-character hex string")
        if isinstance(self.context_tokens, bool) or self.context_tokens < 1:
            raise ValueError("context_tokens must be >= 1")
        if isinstance(self.estimated_ram_mb, bool) or self.estimated_ram_mb < 1:
            raise ValueError("estimated_ram_mb must be >= 1")
        if isinstance(self.threads, bool) or self.threads < 1 or self.threads > 16:
            raise ValueError("threads must be between 1 and 16")
        if self.preferred_backend == EngineBackend.NONE:
            raise ValueError("preferred_backend must be cpu, gpu, or npu")

    def to_dict(self) -> dict[str, Any]:
        return {
            "protocol_version": self.protocol_version,
            "model_id": self.model_id,
            "artifact_path": self.artifact_path,
            "model_format": self.model_format.lower(),
            "sha256": self.sha256.lower(),
            "context_tokens": self.context_tokens,
            "estimated_ram_mb": self.estimated_ram_mb,
            "preferred_backend": self.preferred_backend.value,
            "threads": self.threads,
            "allow_cpu_fallback": self.allow_cpu_fallback,
        }

    def to_json(self) -> str:
        return json.dumps(self.to_dict(), sort_keys=True, ensure_ascii=False)

    @classmethod
    def from_dict(cls, data: dict[str, Any]) -> "EngineLoadEnvelope":
        if not isinstance(data, dict):
            raise ValueError("EngineLoadEnvelope payload must be a dict")
        obj = cls(
            model_id=str(data["model_id"]),
            artifact_path=str(data["artifact_path"]),
            model_format=str(data["model_format"]).lower(),
            sha256=str(data["sha256"]).lower(),
            context_tokens=int(data["context_tokens"]),
            estimated_ram_mb=int(data["estimated_ram_mb"]),
            preferred_backend=EngineBackend(str(data.get("preferred_backend", "cpu")).lower()),
            threads=int(data.get("threads", 4)),
            allow_cpu_fallback=bool(data.get("allow_cpu_fallback", True)),
            protocol_version=str(data.get("protocol_version", BRIDGE_PROTOCOL_VERSION)),
        )
        obj.validate()
        return obj


@dataclass(frozen=True)
class EngineLoadResponse:
    loaded: bool
    model_id: str
    actual_backend: EngineBackend
    load_time_ms: float
    runtime_name: str
    error: EngineErrorEnvelope | None = None
    protocol_version: str = BRIDGE_PROTOCOL_VERSION

    def to_dict(self) -> dict[str, Any]:
        return {
            "protocol_version": self.protocol_version,
            "loaded": self.loaded,
            "model_id": self.model_id,
            "actual_backend": self.actual_backend.value,
            "load_time_ms": round(self.load_time_ms, 3),
            "runtime_name": self.runtime_name,
            "error": self.error.to_dict() if self.error else None,
        }


@dataclass(frozen=True)
class EngineGenerateEnvelope:
    invocation_id: str
    prompt: str
    max_tokens: int = 128
    max_output_chars: int = 8192
    timeout_s: float = 30.0
    temperature: float = 0.2
    stop_sequences: tuple[str, ...] = ()
    protocol_version: str = BRIDGE_PROTOCOL_VERSION

    def validate(self) -> None:
        if self.protocol_version != BRIDGE_PROTOCOL_VERSION:
            raise ValueError(f"Unsupported protocol_version: {self.protocol_version}")
        if not self.invocation_id or not self.invocation_id.strip():
            raise ValueError("invocation_id must be non-empty")
        if not isinstance(self.prompt, str) or not self.prompt.strip():
            raise ValueError("prompt must be a non-empty string")
        if "\x00" in self.prompt:
            raise ValueError("prompt must not contain NUL bytes")
        if isinstance(self.max_tokens, bool) or self.max_tokens < 1:
            raise ValueError("max_tokens must be >= 1")
        if isinstance(self.max_output_chars, bool) or self.max_output_chars < 1:
            raise ValueError("max_output_chars must be >= 1")
        if isinstance(self.timeout_s, bool) or self.timeout_s <= 0:
            raise ValueError("timeout_s must be > 0")
        if isinstance(self.temperature, bool) or not (0.0 <= self.temperature <= 2.0):
            raise ValueError("temperature must be in [0.0, 2.0]")

    def to_dict(self) -> dict[str, Any]:
        return {
            "protocol_version": self.protocol_version,
            "invocation_id": self.invocation_id,
            "prompt": self.prompt,
            "max_tokens": self.max_tokens,
            "max_output_chars": self.max_output_chars,
            "timeout_s": self.timeout_s,
            "temperature": self.temperature,
            "stop_sequences": list(self.stop_sequences),
        }

    def to_json(self) -> str:
        return json.dumps(self.to_dict(), sort_keys=True, ensure_ascii=False)


@dataclass(frozen=True)
class EngineTokenChunk:
    invocation_id: str
    sequence: int
    text: str
    is_final: bool = False

    def to_dict(self) -> dict[str, Any]:
        return {
            "invocation_id": self.invocation_id,
            "sequence": self.sequence,
            "text": self.text,
            "is_final": self.is_final,
        }


@dataclass(frozen=True)
class EngineTelemetry:
    model_id: str | None
    actual_backend: EngineBackend
    load_time_ms: float
    first_token_ms: float
    total_time_ms: float
    chunks_emitted: int
    output_chars: int
    cancelled: bool = False
    timed_out: bool = False

    def to_dict(self) -> dict[str, Any]:
        return {
            "model_id": self.model_id,
            "actual_backend": self.actual_backend.value,
            "load_time_ms": round(self.load_time_ms, 3),
            "first_token_ms": round(self.first_token_ms, 3),
            "total_time_ms": round(self.total_time_ms, 3),
            "chunks_emitted": self.chunks_emitted,
            "output_chars": self.output_chars,
            "cancelled": self.cancelled,
            "timed_out": self.timed_out,
        }


@dataclass(frozen=True)
class EngineGenerateResult:
    invocation_id: str
    text: str
    actual_backend: EngineBackend
    chunks: tuple[EngineTokenChunk, ...]
    telemetry: EngineTelemetry
    protocol_version: str = BRIDGE_PROTOCOL_VERSION


@dataclass(frozen=True)
class EngineHealthSnapshot:
    loaded: bool
    model_id: str | None
    actual_backend: EngineBackend
    runtime_name: str
    offline_only: bool = True
    protocol_version: str = BRIDGE_PROTOCOL_VERSION

    def to_dict(self) -> dict[str, Any]:
        return {
            "protocol_version": self.protocol_version,
            "loaded": self.loaded,
            "model_id": self.model_id,
            "actual_backend": self.actual_backend.value,
            "runtime_name": self.runtime_name,
            "offline_only": self.offline_only,
        }
