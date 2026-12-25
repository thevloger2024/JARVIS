"""Runtime-neutral model manifest schema, integrity verification, and adapter protocol."""

from __future__ import annotations

import hashlib
from dataclasses import dataclass, field
from pathlib import Path
from typing import Iterator, Protocol

from jarvis_brain.domain import (
    BackendKind,
    DeviceSnapshot,
    ErrorCode,
    MindError,
    ModelRuntimeState,
    Severity,
)

SUPPORTED_MODEL_FORMATS = frozenset({"gguf", "litertlm", "tflite"})
_REQUIRED_MANIFEST_FIELDS = (
    "model_id",
    "version",
    "format",
    "license",
    "sha256",
    "size_bytes",
    "quantization",
    "tokenizer_id",
    "chat_template_id",
    "context_length",
    "expected_ram_mb",
    "supported_backends",
)
_TOKENIZER_TEMPLATE_COMPAT = {
    "llama3-tok": frozenset({"llama3-chat"}),
    "gemma-tok": frozenset({"gemma-chat"}),
    "qwen2-tok": frozenset({"qwen2-chat", "chatml"}),
    "contract-tok": frozenset({"contract-chat"}),
}
_SHA256_HEX = frozenset("0123456789abcdefABCDEF")


@dataclass(frozen=True)
class ModelManifest:
    model_id: str
    version: str
    format: str
    license: str
    sha256: str
    size_bytes: int
    quantization: str
    tokenizer_id: str
    chat_template_id: str
    context_length: int
    expected_ram_mb: int
    supported_backends: tuple[BackendKind, ...]
    artifact_path: str | None = None
    source_url: str | None = None
    metadata: dict[str, str] = field(default_factory=dict)


@dataclass(frozen=True)
class ResourceEstimate:
    weights_mb: int
    kv_cache_mb: int
    runtime_overhead_mb: int
    estimated_total_ram_mb: int


@dataclass(frozen=True)
class GenerationRequest:
    prompt: str
    max_tokens: int = 128
    context_tokens: int = 0
    requested_backend: BackendKind = BackendKind.CPU
    timeout_s: float = 10.0
    stream: bool = False


@dataclass(frozen=True)
class GenerationChunk:
    index: int
    text: str
    done: bool = False


@dataclass(frozen=True)
class GenerationResult:
    text: str
    actual_backend: BackendKind
    requested_backend: BackendKind
    chunks: tuple[GenerationChunk, ...]
    tokens_used: int
    contract_only: bool
    warnings: tuple[str, ...] = ()


def validate_manifest(data: ModelManifest | dict[str, object]) -> ModelManifest:
    """Validate required fields, supported format, SHA-256 syntax, and tokenizer/template match."""
    if isinstance(data, dict):
        missing = [f for f in _REQUIRED_MANIFEST_FIELDS if f not in data or data[f] in (None, "")]
        if missing:
            raise MindError(
                ErrorCode.MODEL_MANIFEST_INVALID,
                f"Model manifest missing required fields: {missing}",
                severity=Severity.ERROR,
            )
        raw_backends = data["supported_backends"]
        if not isinstance(raw_backends, (list, tuple)) or not raw_backends:
            raise MindError(
                ErrorCode.MODEL_MANIFEST_INVALID,
                "supported_backends must be a non-empty list or tuple.",
            )
        parsed_backends: list[BackendKind] = []
        for b in raw_backends:
            if isinstance(b, BackendKind):
                parsed_backends.append(b)
            else:
                try:
                    parsed_backends.append(BackendKind(str(b).lower()))
                except ValueError as exc:
                    raise MindError(
                        ErrorCode.MODEL_MANIFEST_INVALID,
                        f"Unknown backend in manifest: {b!r}",
                    ) from exc

        manifest = ModelManifest(
            model_id=str(data["model_id"]),
            version=str(data["version"]),
            format=str(data["format"]).lower(),
            license=str(data["license"]),
            sha256=str(data["sha256"]).lower(),
            size_bytes=int(data["size_bytes"]),
            quantization=str(data["quantization"]),
            tokenizer_id=str(data["tokenizer_id"]),
            chat_template_id=str(data["chat_template_id"]),
            context_length=int(data["context_length"]),
            expected_ram_mb=int(data["expected_ram_mb"]),
            supported_backends=tuple(parsed_backends),
            artifact_path=str(data["artifact_path"]) if data.get("artifact_path") else None,
            source_url=str(data["source_url"]) if data.get("source_url") else None,
        )
    else:
        manifest = data

    for field_name in ("model_id", "version", "format", "license", "sha256", "quantization", "tokenizer_id", "chat_template_id"):
        if not getattr(manifest, field_name):
            raise MindError(
                ErrorCode.MODEL_MANIFEST_INVALID,
                f"Model manifest field '{field_name}' must not be empty.",
            )

    if manifest.size_bytes <= 0 or manifest.context_length <= 0 or manifest.expected_ram_mb <= 0:
        raise MindError(
            ErrorCode.MODEL_MANIFEST_INVALID,
            "size_bytes, context_length, and expected_ram_mb must be positive integers.",
        )

    if len(manifest.sha256) != 64 or not all(ch in _SHA256_HEX for ch in manifest.sha256):
        raise MindError(
            ErrorCode.MODEL_MANIFEST_INVALID,
            "sha256 must be a 64-character hex digest.",
        )

    if manifest.format.lower() not in SUPPORTED_MODEL_FORMATS:
        raise MindError(
            ErrorCode.MODEL_UNSUPPORTED_FORMAT,
            f"Unsupported model format '{manifest.format}'. Supported: {sorted(SUPPORTED_MODEL_FORMATS)}.",
            severity=Severity.ERROR,
        )

    # Reject mismatched tokenizer and chat template combinations.
    allowed_templates = _TOKENIZER_TEMPLATE_COMPAT.get(manifest.tokenizer_id)
    if allowed_templates is None or manifest.chat_template_id not in allowed_templates:
        raise MindError(
            ErrorCode.TOKENIZER_TEMPLATE_MISMATCH,
            f"Tokenizer '{manifest.tokenizer_id}' is incompatible with chat template '{manifest.chat_template_id}'.",
            severity=Severity.ERROR,
        )

    if not manifest.supported_backends or BackendKind.NONE in manifest.supported_backends:
        raise MindError(
            ErrorCode.MODEL_MANIFEST_INVALID,
            "supported_backends must list at least one real backend (cpu/gpu/npu).",
        )

    return manifest


def compute_file_sha256(path: Path) -> str:
    h = hashlib.sha256()
    with path.open("rb") as fh:
        while True:
            chunk = fh.read(65536)
            if not chunk:
                break
            h.update(chunk)
    return h.hexdigest()


def verify_model_artifact(manifest: ModelManifest, artifact_path: Path | None = None) -> Path:
    """Validate artifact existence and SHA-256 checksum."""
    validated = validate_manifest(manifest)
    target = artifact_path or (Path(validated.artifact_path) if validated.artifact_path else None)
    if target is None or not target.is_file():
        raise MindError(
            ErrorCode.MODEL_MISSING,
            f"Model artifact missing for '{validated.model_id}'.",
            severity=Severity.WARNING,
            details={"model_id": validated.model_id, "path": str(target) if target else None},
        )
    actual_sha = compute_file_sha256(target)
    if actual_sha.lower() != validated.sha256.lower():
        raise MindError(
            ErrorCode.MODEL_INTEGRITY_FAILURE,
            f"SHA-256 mismatch for model '{validated.model_id}'.",
            severity=Severity.CRITICAL,
            details={"expected": validated.sha256.lower(), "actual": actual_sha.lower()},
        )
    return target


def estimate_model_resources(manifest: ModelManifest, context_tokens: int | None = None) -> ResourceEstimate:
    weights_mb = max(1, manifest.size_bytes // (1024 * 1024))
    ctx = manifest.context_length if context_tokens is None else min(context_tokens, manifest.context_length)
    kv_mb = max(16, ctx // 16)
    overhead_mb = 192
    total = max(manifest.expected_ram_mb, weights_mb + kv_mb + overhead_mb)
    return ResourceEstimate(
        weights_mb=weights_mb,
        kv_cache_mb=kv_mb,
        runtime_overhead_mb=overhead_mb,
        estimated_total_ram_mb=total,
    )


class ModelAdapter(Protocol):
    """Runtime-neutral protocol implemented by local native inference adapters."""

    @property
    def state(self) -> ModelRuntimeState: ...

    @property
    def actual_backend(self) -> BackendKind: ...

    @property
    def contract_only(self) -> bool: ...

    @property
    def is_loaded(self) -> bool: ...

    def load(
        self,
        manifest: ModelManifest,
        *,
        requested_backend: BackendKind,
        device: DeviceSnapshot,
    ) -> BackendKind: ...

    def generate(self, request: GenerationRequest) -> GenerationResult: ...

    def stream_generate(self, request: GenerationRequest) -> Iterator[GenerationChunk]: ...

    def unload(self) -> None: ...
