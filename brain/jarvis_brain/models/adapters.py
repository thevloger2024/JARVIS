"""Default unavailable adapter, contract-only test adapter, and lifecycle manager."""

from __future__ import annotations

import threading
import time
from pathlib import Path
from typing import Iterator

from jarvis_brain.domain import (
    BackendKind,
    DeviceSnapshot,
    ErrorCode,
    MindConfig,
    MindError,
    ModelRuntimeState,
    RecoveryClass,
    ResourceMetrics,
    Severity,
    ThermalState,
)
from jarvis_brain.models.contracts import (
    GenerationChunk,
    GenerationRequest,
    GenerationResult,
    ModelAdapter,
    ModelManifest,
    validate_manifest,
    verify_model_artifact,
)


class UnavailableModelAdapter:
    """Honest default adapter used when no local native inference engine/model is installed."""

    def __init__(self) -> None:
        self._state = ModelRuntimeState.UNAVAILABLE
        self._actual_backend = BackendKind.NONE

    @property
    def state(self) -> ModelRuntimeState:
        return self._state

    @property
    def actual_backend(self) -> BackendKind:
        return self._actual_backend

    @property
    def contract_only(self) -> bool:
        return False

    @property
    def is_loaded(self) -> bool:
        return False

    def load(
        self,
        manifest: ModelManifest,
        *,
        requested_backend: BackendKind,
        device: DeviceSnapshot,
    ) -> BackendKind:
        self._state = ModelRuntimeState.MISSING
        raise MindError(
            ErrorCode.MODEL_MISSING,
            f"No local inference engine/model artifact available for '{manifest.model_id}'.",
            severity=Severity.WARNING,
            recovery=RecoveryClass.USER_ACTION_REQUIRED,
        )

    def generate(self, request: GenerationRequest) -> GenerationResult:
        raise MindError(
            ErrorCode.MODEL_UNAVAILABLE,
            "Local AI model is unavailable; deterministic commands remain active.",
            severity=Severity.WARNING,
            recovery=RecoveryClass.RECOVERABLE_DEGRADED,
        )

    def stream_generate(self, request: GenerationRequest) -> Iterator[GenerationChunk]:
        raise MindError(
            ErrorCode.MODEL_UNAVAILABLE,
            "Local AI model is unavailable; streaming cannot start.",
            severity=Severity.WARNING,
            recovery=RecoveryClass.RECOVERABLE_DEGRADED,
        )

    def unload(self) -> None:
        self._state = ModelRuntimeState.UNAVAILABLE
        self._actual_backend = BackendKind.NONE


class FakeContractModelAdapter:
    """Deterministic test-only adapter proving runtime contracts (NOT real LLM inference)."""

    def __init__(
        self,
        *,
        available_backends: frozenset[BackendKind] = frozenset({BackendKind.CPU}),
        fail_gpu: bool = False,
        fail_npu: bool = False,
        simulate_crash: bool = False,
        simulated_latency_s: float = 0.0,
        chunks: tuple[str, ...] = ("LOCAL_", "CONTRACT_", "OK"),
    ) -> None:
        self.available_backends = available_backends
        self.fail_gpu = fail_gpu
        self.fail_npu = fail_npu
        self.simulate_crash = simulate_crash
        self.simulated_latency_s = simulated_latency_s
        self.chunks = chunks
        self._state = ModelRuntimeState.UNLOADED
        self._actual_backend = BackendKind.NONE
        self._loaded_manifest: ModelManifest | None = None
        self.load_count = 0
        self.unload_count = 0
        self.resources_released = True
        self._last_load_ms = 0.0
        self._last_latency_ms = 0.0
        self._last_first_token_ms = 0.0
        self._last_tps = 0.0
        self._last_cancelled = False

    @property
    def state(self) -> ModelRuntimeState:
        return self._state

    @property
    def actual_backend(self) -> BackendKind:
        return self._actual_backend

    @property
    def contract_only(self) -> bool:
        return True

    @property
    def is_loaded(self) -> bool:
        return self._state == ModelRuntimeState.READY and self._loaded_manifest is not None

    def load(
        self,
        manifest: ModelManifest,
        *,
        requested_backend: BackendKind,
        device: DeviceSnapshot,
    ) -> BackendKind:
        if requested_backend == BackendKind.GPU and (
            self.fail_gpu or BackendKind.GPU not in self.available_backends
        ):
            # Permitted local CPU fallback only.
            if BackendKind.CPU in self.available_backends:
                self._actual_backend = BackendKind.CPU
            else:
                self._state = ModelRuntimeState.ERROR
                raise MindError(ErrorCode.MODEL_UNAVAILABLE, "GPU failed and local CPU unavailable.")
        elif requested_backend == BackendKind.NPU and (
            self.fail_npu or BackendKind.NPU not in self.available_backends
        ):
            # Graceful local CPU fallback, no crash, no remote call.
            if BackendKind.CPU in self.available_backends:
                self._actual_backend = BackendKind.CPU
            else:
                self._state = ModelRuntimeState.ERROR
                raise MindError(ErrorCode.MODEL_UNAVAILABLE, "NPU unavailable and CPU unavailable.")
        elif requested_backend in self.available_backends:
            self._actual_backend = requested_backend
        elif BackendKind.CPU in self.available_backends:
            self._actual_backend = BackendKind.CPU
        else:
            self._state = ModelRuntimeState.ERROR
            raise MindError(ErrorCode.MODEL_UNAVAILABLE, "No permitted local backend available.")

        load_start = time.monotonic()
        self._loaded_manifest = manifest
        self._state = ModelRuntimeState.READY
        self.load_count += 1
        self.resources_released = False
        self._last_load_ms = round((time.monotonic() - load_start) * 1000.0, 3)
        self._last_cancelled = False
        return self._actual_backend

    def generate(self, request: GenerationRequest) -> GenerationResult:
        if not self.is_loaded:
            raise MindError(
                ErrorCode.MODEL_UNAVAILABLE,
                "Model adapter is not loaded.",
                recovery=RecoveryClass.RECOVERABLE_DEGRADED,
            )
        if self.simulate_crash:
            self._state = ModelRuntimeState.ERROR
            raise MindError(
                ErrorCode.RUNTIME_CRASH,
                "Simulated native inference runtime crash.",
                severity=Severity.ERROR,
                recovery=RecoveryClass.RECOVERABLE_DEGRADED,
            )
        start = time.monotonic()
        if self.simulated_latency_s > 0:
            if self.simulated_latency_s > request.timeout_s:
                raise MindError(
                    ErrorCode.INFERENCE_TIMEOUT,
                    f"Inference exceeded timeout ({request.timeout_s}s).",
                    severity=Severity.WARNING,
                    recovery=RecoveryClass.RETRYABLE,
                )
            time.sleep(self.simulated_latency_s)
        elapsed_ms = round((time.monotonic() - start) * 1000.0, 3)
        emitted = tuple(self.stream_generate(request))
        full_text = "".join(c.text for c in emitted)
        self._last_latency_ms = elapsed_ms
        self._last_first_token_ms = round(elapsed_ms / max(1, len(emitted)), 3)
        self._last_tps = round(len(emitted) / max(0.001, elapsed_ms / 1000.0), 2)
        warnings: list[str] = ["contract_only_adapter: not real LLM inference"]
        if self._actual_backend != request.requested_backend:
            warnings.append(
                f"requested_backend={request.requested_backend.value}, actual_backend={self._actual_backend.value}"
            )
        return GenerationResult(
            text=full_text,
            actual_backend=self._actual_backend,
            requested_backend=request.requested_backend,
            chunks=emitted,
            tokens_used=max(1, len(emitted)),
            contract_only=True,
            warnings=tuple(warnings),
        )

    def stream_generate(self, request: GenerationRequest) -> Iterator[GenerationChunk]:
        if not self.is_loaded:
            raise MindError(ErrorCode.MODEL_UNAVAILABLE, "Model adapter is not loaded.")
        total = len(self.chunks)
        for idx, text in enumerate(self.chunks):
            yield GenerationChunk(index=idx, text=text, done=(idx == total - 1))

    def build_resource_metrics(self) -> ResourceMetrics:
        return ResourceMetrics(
            model_id=self._loaded_manifest.model_id if self._loaded_manifest else None,
            model_load_ms=self._last_load_ms,
            inference_latency_ms=self._last_latency_ms,
            first_token_latency_ms=self._last_first_token_ms,
            tokens_per_second=self._last_tps,
            idle_state=not self.is_loaded,
            resources_cleaned=self.resources_released,
            cancelled=self._last_cancelled,
            measurement_env="contract_only",
        )

    def unload(self) -> None:
        self._loaded_manifest = None
        self._actual_backend = BackendKind.NONE
        self._state = ModelRuntimeState.UNLOADED
        self.unload_count += 1
        self.resources_released = True


class ModelRuntimeManager:
    """Enforces lazy loading, off-main-thread init, RAM/thermal/KV budgets, and integrity."""

    def __init__(
        self,
        adapter: ModelAdapter,
        config: MindConfig,
        manifest: ModelManifest | None = None,
    ) -> None:
        self.adapter = adapter
        self.config = config
        self.manifest = manifest
        self._lock = threading.Lock()
        self.state_override: ModelRuntimeState | None = None

    @property
    def state(self) -> ModelRuntimeState:
        if self.state_override is not None:
            return self.state_override
        return self.adapter.state

    @property
    def actual_backend(self) -> BackendKind:
        return self.adapter.actual_backend

    def ensure_loaded(
        self,
        *,
        device: DeviceSnapshot,
        requested_backend: BackendKind | None = None,
        artifact_path: Path | None = None,
        require_off_main_thread: bool = True,
    ) -> BackendKind:
        if require_off_main_thread and device.is_main_thread:
            raise MindError(
                ErrorCode.VALIDATION_ERROR,
                "Model initialization must run off the UI/main thread.",
                severity=Severity.ERROR,
            )

        if device.thermal_state in (ThermalState.HIGH, ThermalState.CRITICAL):
            self.state_override = ModelRuntimeState.DEFERRED_THERMAL
            raise MindError(
                ErrorCode.THERMAL_DEFERRED,
                f"Model work deferred due to thermal state: {device.thermal_state.value}.",
                severity=Severity.WARNING,
                recovery=RecoveryClass.RETRYABLE,
            )

        if self.manifest is None:
            self.state_override = ModelRuntimeState.MISSING
            raise MindError(
                ErrorCode.MODEL_MISSING,
                "No model manifest configured.",
                severity=Severity.WARNING,
                recovery=RecoveryClass.USER_ACTION_REQUIRED,
            )

        validated = validate_manifest(self.manifest)
        if artifact_path is not None or validated.artifact_path is not None:
            verify_model_artifact(validated, artifact_path)

        needed_ram = max(self.config.min_free_ram_mb, validated.expected_ram_mb)
        if device.available_ram_mb < needed_ram:
            self.state_override = ModelRuntimeState.BLOCKED_LOW_MEMORY
            raise MindError(
                ErrorCode.LOW_MEMORY_BLOCKED,
                f"Insufficient RAM: available {device.available_ram_mb} MB < required {needed_ram} MB.",
                severity=Severity.WARNING,
                recovery=RecoveryClass.RECOVERABLE_DEGRADED,
            )

        backend = requested_backend or self.config.default_backend
        with self._lock:
            self.state_override = None
            return self.adapter.load(validated, requested_backend=backend, device=device)

    def run_inference(
        self,
        request: GenerationRequest,
        *,
        device: DeviceSnapshot,
        artifact_path: Path | None = None,
        require_off_main_thread: bool = True,
    ) -> GenerationResult:
        if device.thermal_state in (ThermalState.HIGH, ThermalState.CRITICAL):
            self.state_override = ModelRuntimeState.DEFERRED_THERMAL
            raise MindError(
                ErrorCode.THERMAL_DEFERRED,
                f"Inference deferred due to thermal state: {device.thermal_state.value}.",
                severity=Severity.WARNING,
                recovery=RecoveryClass.RETRYABLE,
            )

        total_tokens = request.context_tokens + request.max_tokens
        if total_tokens > self.config.max_kv_cache_tokens:
            raise MindError(
                ErrorCode.CONTEXT_BUDGET_EXCEEDED,
                f"Requested tokens ({total_tokens}) exceed KV cache budget ({self.config.max_kv_cache_tokens}).",
                severity=Severity.WARNING,
            )

        if not self.adapter.is_loaded:
            self.ensure_loaded(
                device=device,
                requested_backend=request.requested_backend,
                artifact_path=artifact_path,
                require_off_main_thread=require_off_main_thread,
            )
        return self.adapter.generate(request)

    def unload(self) -> None:
        with self._lock:
            self.state_override = None
            self.adapter.unload()
