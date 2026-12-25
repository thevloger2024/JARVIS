"""Runtime-neutral contracts. No real engine ships here; hosts inject one."""
import hashlib
import queue
import re
import threading
import time
from dataclasses import dataclass, fields
from pathlib import Path
from typing import Iterator, Protocol

from ..contracts import BrainError, Code
from ..planning import CancelToken

BACKENDS = ("cpu", "gpu", "npu")


@dataclass(frozen=True)
class Manifest:
    model_id: str
    version: str
    file_name: str
    model_format: str
    sha256: str
    tokenizer: str
    chat_template: str
    context_tokens: int
    estimated_ram_mb: int

    @classmethod
    def parse(cls, data: dict) -> "Manifest":
        names = {f.name: f.type for f in fields(cls)}
        if (not isinstance(data, dict) or set(data) != set(names)
                or any(type(data[n]) is not t for n, t in names.items())
                or not all(v for v in data.values())
                or data["context_tokens"] < 1 or data["estimated_ram_mb"] < 1
                or not re.fullmatch(r"[0-9a-f]{64}", data["sha256"])
                or Path(data["file_name"]).name != data["file_name"]
                or data["file_name"] in (".", "..")):
            raise BrainError(Code.INVALID_MANIFEST, "missing or invalid field", False)
        return cls(**data)


class Engine(Protocol):
    formats: frozenset[str]
    templates: dict[str, str]

    def load(self, path: Path, backend: str) -> str: ...
    def generate(self, prompt: str, cancel: CancelToken) -> Iterator[str]: ...
    def unload(self) -> None: ...


@dataclass(frozen=True)
class Resources:
    available_ram_mb: int
    thermal_pressure: bool = False


class ModelManager:
    def __init__(self, manifest: Manifest, root: Path, engine: Engine, resources, backend: str = "cpu"):
        if backend not in BACKENDS:
            raise ValueError("unknown backend")
        self.manifest, self.root, self.engine = manifest, Path(root), engine
        self.resources, self.requested = resources, backend
        self.backend: str | None = None
        # Serialize state transitions so parallel requests cannot load twice.
        self._state_lock = threading.RLock()

    def verify(self) -> Path:
        m = self.manifest
        root = self.root.resolve()
        path = root / m.file_name
        if not path.is_file():
            raise BrainError(Code.MODEL_MISSING, m.model_id, False)
        if path.resolve().parent != root:
            raise BrainError(Code.MODEL_INTEGRITY_FAILURE, "path escapes model root", False)
        if m.model_format not in self.engine.formats:
            raise BrainError(Code.UNSUPPORTED_FORMAT, m.model_format, False)
        if self.engine.templates.get(m.tokenizer) != m.chat_template:
            raise BrainError(Code.TEMPLATE_MISMATCH, m.tokenizer, False)
        digest = hashlib.sha256()
        with path.open("rb") as handle:
            for block in iter(lambda: handle.read(1 << 20), b""):
                digest.update(block)
        if digest.hexdigest() != m.sha256:
            raise BrainError(Code.MODEL_INTEGRITY_FAILURE, m.model_id, False)
        return path

    def load(self) -> str:
        with self._state_lock:
            if self.backend:
                return self.backend
            now = self.resources()
            if now.thermal_pressure:
                raise BrainError(Code.THERMAL_DEFERRED)
            if now.available_ram_mb < self.manifest.estimated_ram_mb:
                raise BrainError(Code.LOW_MEMORY)
            # Every adapter load requires an existing file with matching SHA-256.
            path = self.verify()
            for backend in dict.fromkeys((self.requested, "cpu")):
                try:
                    actual = self.engine.load(path, backend)
                    if actual not in BACKENDS:
                        raise ValueError("adapter returned an unknown backend")
                    self.backend = actual
                    return actual
                except Exception:
                    try:
                        self.engine.unload()
                    except Exception:
                        pass
            raise BrainError(Code.BACKEND_UNAVAILABLE, self.requested)

    def unload(self) -> None:
        with self._state_lock:
            if self.backend:
                self.engine.unload()
                self.backend = None

    def stream(self, prompt: str, cancel: CancelToken | None = None, timeout_s: float = 30.0) -> Iterator[str]:
        cancel = cancel or CancelToken()
        if len(prompt.encode()) > self.manifest.context_tokens:
            raise BrainError(Code.CONTEXT_BUDGET)
        if self.resources().thermal_pressure:
            raise BrainError(Code.THERMAL_DEFERRED)
        self.load()
        chunks: queue.Queue = queue.Queue(maxsize=64)
        stop = threading.Event()

        def put(item):
            while not stop.is_set():
                try:
                    return chunks.put(item, timeout=0.05)
                except queue.Full:
                    pass

        def work():
            try:
                for chunk in self.engine.generate(prompt, cancel):
                    put(("chunk", chunk))
                    if stop.is_set():
                        return
                put(("end", None))
            except BaseException as exc:
                put(("error", exc))

        threading.Thread(target=work, daemon=True).start()
        deadline = time.monotonic() + timeout_s
        try:
            while True:
                if cancel.cancelled:
                    raise BrainError(Code.CANCELLED)
                if time.monotonic() > deadline:
                    cancel.cancel()
                    raise BrainError(Code.TIMEOUT)
                try:
                    kind, value = chunks.get(timeout=0.01)
                except queue.Empty:
                    continue
                if kind == "end":
                    return
                if kind == "error":
                    self.unload()
                    raise BrainError(Code.RUNTIME_CRASH, type(value).__name__)
                yield value
        finally:
            stop.set()

# JarvisMind components (additive re-exports).
from .adapters import FakeContractModelAdapter, ModelRuntimeManager, UnavailableModelAdapter  # noqa: E402,F401
from .contracts import GenerationRequest, ModelAdapter, ModelManifest, validate_manifest, verify_model_artifact  # noqa: E402,F401
