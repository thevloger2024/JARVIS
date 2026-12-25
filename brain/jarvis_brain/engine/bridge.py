"""Thread-safe Local AI Engine Bridge and jarvis_brain.models.Engine adapter.

Enforces Gate G4 requirements:
- Strict offline-only operation (no network code, no silent cloud fallback)
- SHA-256 and path-safety verification before native load
- Off-UI-thread admission check, RAM/thermal gating, and CPU-only local fallback
- Streaming chunk sequence monotonicity and UTF-8 multi-byte boundary safety
- Cooperative cancellation propagation, bounded timeouts, and thread safety
- Typed error propagation across the host/Python boundary
"""

from __future__ import annotations

import hashlib
import queue
import threading
import time
import uuid
from pathlib import Path
from typing import Callable, Iterator, Protocol

from ..contracts import BrainError, Code
from ..planning import CancelToken
from .dto import (
    EngineBackend,
    EngineErrorCode,
    EngineErrorEnvelope,
    EngineGenerateEnvelope,
    EngineGenerateResult,
    EngineHealthSnapshot,
    EngineLoadEnvelope,
    EngineLoadResponse,
    EngineTelemetry,
    EngineTokenChunk,
)
from .utf8_stream import Utf8StreamDecoder


class EngineBridgeError(Exception):
    """Typed bridge exception carrying an EngineErrorEnvelope."""

    def __init__(
        self,
        code: EngineErrorCode,
        message: str,
        *,
        recoverable: bool = True,
    ) -> None:
        super().__init__(f"{code.value}: {message}")
        self.envelope = EngineErrorEnvelope(
            code=code,
            message=message,
            recoverable=recoverable,
        )

    @property
    def code(self) -> EngineErrorCode:
        return self.envelope.code

    @property
    def recoverable(self) -> bool:
        return self.envelope.recoverable


class NativeHostDriver(Protocol):
    """Host-side native engine protocol (implemented by JNI/Kotlin host or test double)."""

    runtime_name: str
    supported_formats: frozenset[str]
    supported_templates: dict[str, str]

    def load_model(self, envelope: EngineLoadEnvelope, backend: EngineBackend) -> EngineBackend:
        """Load verified local model artifact on the specified local backend."""
        ...

    def stream_tokens(
        self,
        envelope: EngineGenerateEnvelope,
        cancel_event: threading.Event,
    ) -> Iterator[bytes | str]:
        """Yield raw UTF-8 byte pieces or strings for the given generation envelope."""
        ...

    def unload_model(self) -> None:
        """Release all native model/KV-cache memory."""
        ...


class UnavailableHostDriver:
    """Honest default host driver when no native runtime binary or model is installed."""

    runtime_name: str = "unavailable"
    supported_formats: frozenset[str] = frozenset({"gguf", "litertlm", "tflite"})
    supported_templates: dict[str, str] = {}

    def load_model(self, envelope: EngineLoadEnvelope, backend: EngineBackend) -> EngineBackend:
        raise EngineBridgeError(
            EngineErrorCode.MODEL_UNAVAILABLE,
            f"No native local inference runtime installed for model '{envelope.model_id}'.",
            recoverable=False,
        )

    def stream_tokens(
        self,
        envelope: EngineGenerateEnvelope,
        cancel_event: threading.Event,
    ) -> Iterator[bytes | str]:
        raise EngineBridgeError(
            EngineErrorCode.MODEL_UNAVAILABLE,
            "No native local inference runtime installed.",
            recoverable=False,
        )

    def unload_model(self) -> None:
        return None


def _compute_sha256(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as fh:
        for block in iter(lambda: fh.read(1 << 20), b""):
            digest.update(block)
    return digest.hexdigest()


class LocalEngineBridge:
    """Thread-safe lifecycle and streaming controller over a NativeHostDriver."""

    def __init__(
        self,
        driver: NativeHostDriver | None = None,
        *,
        model_root: Path | None = None,
        resource_probe: Callable[[], tuple[int, bool, bool]] | None = None,
    ) -> None:
        """Initialize the bridge.

        resource_probe (optional) returns (available_ram_mb, thermal_pressure, is_main_thread).
        """
        self._driver: NativeHostDriver = driver if driver is not None else UnavailableHostDriver()
        self._model_root: Path | None = Path(model_root).resolve() if model_root else None
        self._resource_probe = resource_probe
        self._lock = threading.RLock()
        # One native model context is not assumed to be re-entrant.
        # Serialize load, stream and unload operations across all callers.
        self._driver_lock = threading.Lock()
        self._loaded_model_id: str | None = None
        self._actual_backend: EngineBackend = EngineBackend.NONE
        self._last_load_ms: float = 0.0
        self._context_tokens: int = 0
        self._active_cancels: set[threading.Event] = set()

    def health(self) -> EngineHealthSnapshot:
        with self._lock:
            return EngineHealthSnapshot(
                loaded=self._loaded_model_id is not None and self._actual_backend != EngineBackend.NONE,
                model_id=self._loaded_model_id,
                actual_backend=self._actual_backend,
                runtime_name=self._driver.runtime_name,
                offline_only=True,
            )

    def _check_resources(self, required_ram_mb: int) -> None:
        if self._resource_probe is None:
            return
        available_ram_mb, thermal_pressure, is_main_thread = self._resource_probe()
        if is_main_thread:
            raise EngineBridgeError(
                EngineErrorCode.OFF_MAIN_THREAD_REQUIRED,
                "Model load and inference must execute off the Android main/UI thread.",
                recoverable=False,
            )
        if thermal_pressure:
            raise EngineBridgeError(
                EngineErrorCode.THERMAL_DEFERRED,
                "Device is under thermal pressure; local inference deferred.",
                recoverable=True,
            )
        if available_ram_mb < required_ram_mb:
            raise EngineBridgeError(
                EngineErrorCode.LOW_MEMORY,
                f"Available RAM ({available_ram_mb} MB) is below required ({required_ram_mb} MB).",
                recoverable=True,
            )

    def _verify_artifact(self, envelope: EngineLoadEnvelope) -> Path:
        target = Path(envelope.artifact_path)
        if self._model_root is not None:
            resolved_target = target.resolve()
            if self._model_root not in resolved_target.parents and resolved_target != self._model_root:
                raise EngineBridgeError(
                    EngineErrorCode.MODEL_INTEGRITY_FAILURE,
                    "Model artifact path escapes configured model root.",
                    recoverable=False,
                )
            target = resolved_target
        if not target.is_file():
            raise EngineBridgeError(
                EngineErrorCode.MODEL_MISSING,
                f"Model artifact not found: {envelope.model_id}",
                recoverable=False,
            )
        if envelope.model_format.lower() not in self._driver.supported_formats:
            raise EngineBridgeError(
                EngineErrorCode.UNSUPPORTED_FORMAT,
                f"Runtime '{self._driver.runtime_name}' does not support format '{envelope.model_format}'.",
                recoverable=False,
            )
        actual_sha = _compute_sha256(target)
        if actual_sha.lower() != envelope.sha256.lower():
            raise EngineBridgeError(
                EngineErrorCode.MODEL_INTEGRITY_FAILURE,
                f"SHA-256 verification failed for model '{envelope.model_id}'.",
                recoverable=False,
            )
        return target

    def load(self, envelope: EngineLoadEnvelope) -> EngineLoadResponse:
        try:
            envelope.validate()
        except ValueError as exc:
            raise EngineBridgeError(EngineErrorCode.INVALID_ENVELOPE, str(exc), recoverable=False) from exc

        with self._lock:
            self._check_resources(envelope.estimated_ram_mb)
            self._verify_artifact(envelope)

            if self._loaded_model_id is not None:
                self.unload()

            candidates = [envelope.preferred_backend]
            if envelope.allow_cpu_fallback and EngineBackend.CPU not in candidates:
                candidates.append(EngineBackend.CPU)

            started = time.monotonic()
            last_error: Exception | None = None
            for backend in candidates:
                try:
                    with self._driver_lock:
                        actual = self._driver.load_model(envelope, backend)
                    if actual == EngineBackend.NONE:
                        raise EngineBridgeError(
                            EngineErrorCode.BACKEND_UNAVAILABLE,
                            "Host driver returned NONE backend after load.",
                            recoverable=True,
                        )
                    elapsed_ms = (time.monotonic() - started) * 1000.0
                    self._loaded_model_id = envelope.model_id
                    self._actual_backend = actual
                    self._last_load_ms = elapsed_ms
                    self._context_tokens = envelope.context_tokens
                    return EngineLoadResponse(
                        loaded=True,
                        model_id=envelope.model_id,
                        actual_backend=actual,
                        load_time_ms=elapsed_ms,
                        runtime_name=self._driver.runtime_name,
                    )
                except EngineBridgeError as exc:
                    self._safe_driver_unload()
                    if exc.code == EngineErrorCode.MODEL_UNAVAILABLE:
                        raise
                    last_error = exc
                except Exception as exc:  # noqa: BLE001
                    self._safe_driver_unload()
                    last_error = exc

            raise EngineBridgeError(
                EngineErrorCode.BACKEND_UNAVAILABLE,
                f"Failed to load '{envelope.model_id}' on local backends: {last_error}",
                recoverable=True,
            )

    def _safe_driver_unload(self) -> None:
        # Wait for any active native stream to observe cancellation and exit
        # before releasing native model/context memory.
        try:
            with self._driver_lock:
                self._driver.unload_model()
        except Exception:  # noqa: BLE001
            pass

    def unload(self) -> None:
        with self._lock:
            for ev in list(self._active_cancels):
                ev.set()
            self._safe_driver_unload()
            self._loaded_model_id = None
            self._actual_backend = EngineBackend.NONE
            self._context_tokens = 0

    def stream(
        self,
        envelope: EngineGenerateEnvelope,
        *,
        cancel_token: CancelToken | None = None,
    ) -> Iterator[EngineTokenChunk]:
        try:
            envelope.validate()
        except ValueError as exc:
            raise EngineBridgeError(EngineErrorCode.INVALID_ENVELOPE, str(exc), recoverable=False) from exc

        with self._lock:
            if self._loaded_model_id is None or self._actual_backend == EngineBackend.NONE:
                raise EngineBridgeError(
                    EngineErrorCode.MODEL_UNAVAILABLE,
                    "Local model is not loaded.",
                    recoverable=True,
                )
            if self._resource_probe is not None:
                _, thermal_pressure, is_main_thread = self._resource_probe()
                if is_main_thread:
                    raise EngineBridgeError(
                        EngineErrorCode.OFF_MAIN_THREAD_REQUIRED,
                        "Inference must execute off the Android main/UI thread.",
                        recoverable=False,
                    )
                if thermal_pressure:
                    raise EngineBridgeError(
                        EngineErrorCode.THERMAL_DEFERRED,
                        "Inference deferred due to thermal pressure.",
                        recoverable=True,
                    )
            if self._context_tokens > 0 and len(envelope.prompt.encode("utf-8")) > self._context_tokens * 4:
                raise EngineBridgeError(
                    EngineErrorCode.CONTEXT_BUDGET_EXCEEDED,
                    "Prompt byte length exceeds conservative context budget.",
                    recoverable=False,
                )
            cancel_event = threading.Event()
            self._active_cancels.add(cancel_event)

        out_queue: queue.Queue[tuple[str, object]] = queue.Queue(maxsize=64)
        stop_event = threading.Event()

        def _enqueue(item: tuple[str, object]) -> None:
            while not stop_event.is_set() and not cancel_event.is_set():
                try:
                    out_queue.put(item, timeout=0.05)
                    return
                except queue.Full:
                    continue

        def _worker() -> None:
            try:
                with self._driver_lock:
                    for piece in self._driver.stream_tokens(envelope, cancel_event):
                        if stop_event.is_set() or cancel_event.is_set():
                            return
                        _enqueue(("piece", piece))
                _enqueue(("eof", None))
            except BaseException as exc:  # noqa: BLE001
                _enqueue(("err", exc))

        worker_thread = threading.Thread(target=_worker, daemon=True)
        worker_thread.start()

        decoder = Utf8StreamDecoder(errors="strict")
        deadline = time.monotonic() + envelope.timeout_s
        seq = 0
        total_chars = 0

        try:
            while True:
                if (cancel_token is not None and cancel_token.cancelled) or cancel_event.is_set():
                    cancel_event.set()
                    raise EngineBridgeError(
                        EngineErrorCode.CANCELLED,
                        f"Generation '{envelope.invocation_id}' cancelled.",
                        recoverable=True,
                    )
                if time.monotonic() > deadline:
                    cancel_event.set()
                    if cancel_token is not None:
                        cancel_token.cancel()
                    raise EngineBridgeError(
                        EngineErrorCode.TIMEOUT,
                        f"Generation '{envelope.invocation_id}' exceeded timeout ({envelope.timeout_s}s).",
                        recoverable=True,
                    )

                try:
                    kind, payload = out_queue.get(timeout=0.01)
                except queue.Empty:
                    continue

                if kind == "eof":
                    try:
                        tail = decoder.flush()
                    except UnicodeDecodeError as exc:
                        raise EngineBridgeError(
                            EngineErrorCode.UTF8_DECODE_ERROR,
                            f"Truncated UTF-8 sequence at stream end: {exc}",
                            recoverable=True,
                        ) from exc
                    if tail:
                        total_chars += len(tail)
                        if total_chars > envelope.max_output_chars:
                            tail = tail[: max(0, envelope.max_output_chars - (total_chars - len(tail)))]
                        if tail:
                            yield EngineTokenChunk(
                                invocation_id=envelope.invocation_id,
                                sequence=seq,
                                text=tail,
                                is_final=True,
                            )
                            return
                    yield EngineTokenChunk(
                        invocation_id=envelope.invocation_id,
                        sequence=seq,
                        text="",
                        is_final=True,
                    )
                    return

                if kind == "err":
                    if isinstance(payload, EngineBridgeError):
                        raise payload
                    self.unload()
                    raise EngineBridgeError(
                        EngineErrorCode.RUNTIME_CRASH,
                        f"Native runtime error: {type(payload).__name__}",
                        recoverable=True,
                    )

                try:
                    decoded = decoder.feed(payload)  # type: ignore[arg-type]
                except UnicodeDecodeError as exc:
                    cancel_event.set()
                    raise EngineBridgeError(
                        EngineErrorCode.UTF8_DECODE_ERROR,
                        f"Invalid UTF-8 byte sequence from native driver: {exc}",
                        recoverable=True,
                    ) from exc

                if not decoded:
                    continue

                remaining = envelope.max_output_chars - total_chars
                if remaining <= 0:
                    cancel_event.set()
                    yield EngineTokenChunk(
                        invocation_id=envelope.invocation_id,
                        sequence=seq,
                        text="",
                        is_final=True,
                    )
                    return

                if len(decoded) > remaining:
                    decoded = decoded[:remaining]
                    total_chars += len(decoded)
                    cancel_event.set()
                    yield EngineTokenChunk(
                        invocation_id=envelope.invocation_id,
                        sequence=seq,
                        text=decoded,
                        is_final=True,
                    )
                    return

                total_chars += len(decoded)
                yield EngineTokenChunk(
                    invocation_id=envelope.invocation_id,
                    sequence=seq,
                    text=decoded,
                    is_final=False,
                )
                seq += 1
        finally:
            stop_event.set()
            cancel_event.set()
            with self._lock:
                self._active_cancels.discard(cancel_event)

    def generate(
        self,
        envelope: EngineGenerateEnvelope,
        *,
        cancel_token: CancelToken | None = None,
    ) -> EngineGenerateResult:
        started = time.monotonic()
        first_token_ms = 0.0
        chunks: list[EngineTokenChunk] = []
        last_seq = -1

        for chunk in self.stream(envelope, cancel_token=cancel_token):
            if chunk.sequence <= last_seq:
                raise EngineBridgeError(
                    EngineErrorCode.STREAM_OUT_OF_ORDER,
                    f"Out-of-order chunk sequence: {chunk.sequence} <= {last_seq}",
                    recoverable=True,
                )
            last_seq = chunk.sequence
            if chunk.text and first_token_ms == 0.0:
                first_token_ms = (time.monotonic() - started) * 1000.0
            chunks.append(chunk)

        total_ms = (time.monotonic() - started) * 1000.0
        full_text = "".join(c.text for c in chunks)
        health = self.health()
        telemetry = EngineTelemetry(
            model_id=health.model_id,
            actual_backend=health.actual_backend,
            load_time_ms=self._last_load_ms,
            first_token_ms=first_token_ms,
            total_time_ms=total_ms,
            chunks_emitted=len(chunks),
            output_chars=len(full_text),
            cancelled=False,
            timed_out=False,
        )
        return EngineGenerateResult(
            invocation_id=envelope.invocation_id,
            text=full_text,
            actual_backend=health.actual_backend,
            chunks=tuple(chunks),
            telemetry=telemetry,
        )


_BRIDGE_TO_BRAIN_CODE: dict[EngineErrorCode, Code] = {
    EngineErrorCode.INVALID_ENVELOPE: Code.INVALID_INPUT,
    EngineErrorCode.MODEL_UNAVAILABLE: Code.MODEL_UNAVAILABLE,
    EngineErrorCode.MODEL_MISSING: Code.MODEL_MISSING,
    EngineErrorCode.MODEL_INTEGRITY_FAILURE: Code.MODEL_INTEGRITY_FAILURE,
    EngineErrorCode.UNSUPPORTED_FORMAT: Code.UNSUPPORTED_FORMAT,
    EngineErrorCode.BACKEND_UNAVAILABLE: Code.BACKEND_UNAVAILABLE,
    EngineErrorCode.LOW_MEMORY: Code.LOW_MEMORY,
    EngineErrorCode.THERMAL_DEFERRED: Code.THERMAL_DEFERRED,
    EngineErrorCode.CONTEXT_BUDGET_EXCEEDED: Code.CONTEXT_BUDGET,
    EngineErrorCode.TIMEOUT: Code.TIMEOUT,
    EngineErrorCode.CANCELLED: Code.CANCELLED,
    EngineErrorCode.RUNTIME_CRASH: Code.RUNTIME_CRASH,
    EngineErrorCode.UTF8_DECODE_ERROR: Code.INVALID_OUTPUT,
    EngineErrorCode.STREAM_OUT_OF_ORDER: Code.RUNTIME_CRASH,
}


class LocalModelEngineAdapter:
    """Adapter exposing LocalEngineBridge via the jarvis_brain.models.Engine protocol."""

    def __init__(
        self,
        bridge: LocalEngineBridge,
        *,
        model_id: str,
        model_format: str,
        sha256: str,
        context_tokens: int,
        estimated_ram_mb: int,
        formats: frozenset[str] = frozenset({"gguf", "litertlm", "tflite"}),
        templates: dict[str, str] | None = None,
        timeout_s: float = 30.0,
    ) -> None:
        self._bridge = bridge
        self._model_id = model_id
        self._model_format = model_format
        self._sha256 = sha256
        self._context_tokens = context_tokens
        self._estimated_ram_mb = estimated_ram_mb
        self._timeout_s = timeout_s
        self.formats = formats
        self.templates = dict(templates) if templates else {}

    def load(self, path: Path, backend: str) -> str:
        try:
            preferred = EngineBackend(backend.lower())
        except ValueError as exc:
            raise BrainError(Code.BACKEND_UNAVAILABLE, f"unknown backend: {backend}") from exc

        env = EngineLoadEnvelope(
            model_id=self._model_id,
            artifact_path=str(path),
            model_format=self._model_format,
            sha256=self._sha256,
            context_tokens=self._context_tokens,
            estimated_ram_mb=self._estimated_ram_mb,
            preferred_backend=preferred,
            allow_cpu_fallback=False,
        )
        try:
            resp = self._bridge.load(env)
            return resp.actual_backend.value
        except EngineBridgeError as exc:
            mapped = _BRIDGE_TO_BRAIN_CODE.get(exc.code, Code.RUNTIME_CRASH)
            raise BrainError(mapped, exc.envelope.message, exc.recoverable) from exc

    def generate(self, prompt: str, cancel: CancelToken) -> Iterator[str]:
        env = EngineGenerateEnvelope(
            invocation_id=f"inv-{uuid.uuid4().hex[:12]}",
            prompt=prompt,
            timeout_s=self._timeout_s,
        )
        try:
            for chunk in self._bridge.stream(env, cancel_token=cancel):
                if chunk.text:
                    yield chunk.text
        except EngineBridgeError as exc:
            mapped = _BRIDGE_TO_BRAIN_CODE.get(exc.code, Code.RUNTIME_CRASH)
            raise BrainError(mapped, exc.envelope.message, exc.recoverable) from exc

    def unload(self) -> None:
        self._bridge.unload()
