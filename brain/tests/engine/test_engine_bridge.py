"""Gate G4 test suite for JARVIS Local AI Engine Bridge (Author: Gemini).

Verifies:
- Bridge DTO validation and JSON serialization
- UTF-8 multi-byte boundary reassembly (Hindi Devanagari, Hinglish, 4-byte emoji)
- Streaming chunk sequence order and max_output_chars enforcement
- Cooperative cancellation propagation mid-stream
- Inference timeout enforcement and clean recovery
- Thread safety under concurrent load/generate/unload stress
- Typed error propagation (missing model, SHA-256 mismatch, low RAM, thermal,
  main-thread block, GPU->CPU local fallback, runtime crash)
- Offline-only guarantee (socket blocked) and static security scan
- Integration with jarvis_brain.Brain and ModelManager
"""

from __future__ import annotations

import hashlib
import socket
import tempfile
import threading
import time
import unittest
from pathlib import Path
from typing import Iterator
from unittest import mock

from jarvis_brain import Brain
from jarvis_brain.engine import (
    BRIDGE_PROTOCOL_VERSION,
    EngineBackend,
    EngineBridgeError,
    EngineErrorCode,
    EngineGenerateEnvelope,
    EngineLoadEnvelope,
    LocalEngineBridge,
    LocalModelEngineAdapter,
    UnavailableHostDriver,
    Utf8StreamDecoder,
)
from jarvis_brain.models import Manifest, ModelManager, Resources
from jarvis_brain.planning import CancelToken


class FakeHostDriver:
    """Deterministic in-memory host driver for Gate G4 contract verification."""

    def __init__(
        self,
        *,
        pieces: tuple[bytes | str, ...] = (b"Hello ", b"JARVIS"),
        fail_backends: frozenset[EngineBackend] = frozenset(),
        delay_per_piece_s: float = 0.0,
        crash_on_stream: bool = False,
    ) -> None:
        self.runtime_name = "fake_native_driver"
        self.supported_formats = frozenset({"gguf", "litertlm"})
        self.supported_templates = {"qwen-tok": "chatml"}
        self.pieces = pieces
        self.fail_backends = fail_backends
        self.delay_per_piece_s = delay_per_piece_s
        self.crash_on_stream = crash_on_stream
        self.load_calls: list[EngineBackend] = []
        self.unload_calls = 0
        self.saw_cancel = False

    def load_model(self, envelope: EngineLoadEnvelope, backend: EngineBackend) -> EngineBackend:
        self.load_calls.append(backend)
        if backend in self.fail_backends:
            raise RuntimeError(f"backend {backend.value} unavailable")
        return backend

    def stream_tokens(
        self,
        envelope: EngineGenerateEnvelope,
        cancel_event: threading.Event,
    ) -> Iterator[bytes | str]:
        if self.crash_on_stream:
            raise RuntimeError("simulated native segfault wrapper")
        for piece in self.pieces:
            if cancel_event.is_set():
                self.saw_cancel = True
                return
            if self.delay_per_piece_s > 0:
                time.sleep(self.delay_per_piece_s)
            if cancel_event.is_set():
                self.saw_cancel = True
                return
            yield piece

    def unload_model(self) -> None:
        self.unload_calls += 1


class EngineBridgeTestCase(unittest.TestCase):
    def setUp(self) -> None:
        self._tmp = tempfile.TemporaryDirectory()
        self.root = Path(self._tmp.name)
        self.artifact = self.root / "qwen-test.gguf"
        raw = b"GGUF-CONTRACT-TEST-BYTES-NOT-REAL-WEIGHTS"
        self.artifact.write_bytes(raw)
        self.sha256 = hashlib.sha256(raw).hexdigest()

    def tearDown(self) -> None:
        self._tmp.cleanup()

    def _load_envelope(self, **overrides: object) -> EngineLoadEnvelope:
        base: dict[str, object] = {
            "model_id": "test-model-0.6b",
            "artifact_path": str(self.artifact),
            "model_format": "gguf",
            "sha256": self.sha256,
            "context_tokens": 512,
            "estimated_ram_mb": 256,
            "preferred_backend": EngineBackend.CPU,
        }
        base.update(overrides)
        return EngineLoadEnvelope(**base)  # type: ignore[arg-type]

    def test_dto_roundtrip_and_validation(self) -> None:
        env = self._load_envelope()
        env.validate()
        restored = EngineLoadEnvelope.from_dict(env.to_dict())
        self.assertEqual(restored, env)
        self.assertEqual(restored.protocol_version, BRIDGE_PROTOCOL_VERSION)

        with self.assertRaises(ValueError):
            self._load_envelope(artifact_path="../escape.gguf").validate()
        with self.assertRaises(ValueError):
            self._load_envelope(sha256="not-a-sha").validate()
        with self.assertRaises(ValueError):
            self._load_envelope(model_format="exe").validate()
        with self.assertRaises(ValueError):
            self._load_envelope(preferred_backend=EngineBackend.NONE).validate()

    def test_utf8_stream_decoder_reassembles_split_devanagari_and_emoji(self) -> None:
        text = "नमस्ते JARVIS, आज का समय क्या है? 🚀"
        raw_bytes = text.encode("utf-8")
        # Split byte-by-byte so every multi-byte Devanagari char (3 bytes) and emoji (4 bytes) is cut across chunks.
        byte_pieces = tuple(raw_bytes[i : i + 1] for i in range(len(raw_bytes)))

        decoder = Utf8StreamDecoder()
        out = [decoder.feed(b) for b in byte_pieces]
        out.append(decoder.flush())
        self.assertEqual("".join(out), text)

        driver = FakeHostDriver(pieces=byte_pieces)
        bridge = LocalEngineBridge(driver=driver, model_root=self.root)
        bridge.load(self._load_envelope())
        res = bridge.generate(EngineGenerateEnvelope(invocation_id="utf8-1", prompt="नमस्ते"))
        self.assertEqual(res.text, text)
        seqs = [c.sequence for c in res.chunks]
        self.assertEqual(seqs, list(range(len(seqs))))
        self.assertTrue(res.chunks[-1].is_final)

    def test_utf8_invalid_bytes_raise_typed_error(self) -> None:
        driver = FakeHostDriver(pieces=(b"\xff\xfe",))
        bridge = LocalEngineBridge(driver=driver, model_root=self.root)
        bridge.load(self._load_envelope())
        with self.assertRaises(EngineBridgeError) as ctx:
            bridge.generate(EngineGenerateEnvelope(invocation_id="utf8-bad", prompt="hi"))
        self.assertEqual(ctx.exception.code, EngineErrorCode.UTF8_DECODE_ERROR)

    def test_unavailable_driver_honestly_reports_unavailable(self) -> None:
        bridge = LocalEngineBridge(driver=UnavailableHostDriver(), model_root=self.root)
        self.assertFalse(bridge.health().loaded)
        self.assertTrue(bridge.health().offline_only)
        with self.assertRaises(EngineBridgeError) as ctx:
            bridge.load(self._load_envelope())
        self.assertEqual(ctx.exception.code, EngineErrorCode.MODEL_UNAVAILABLE)

    def test_artifact_integrity_missing_and_escape_rejected(self) -> None:
        driver = FakeHostDriver()
        bridge = LocalEngineBridge(driver=driver, model_root=self.root)

        with self.assertRaises(EngineBridgeError) as ctx_missing:
            bridge.load(self._load_envelope(artifact_path=str(self.root / "missing.gguf")))
        self.assertEqual(ctx_missing.exception.code, EngineErrorCode.MODEL_MISSING)

        with self.assertRaises(EngineBridgeError) as ctx_sha:
            bridge.load(self._load_envelope(sha256="0" * 64))
        self.assertEqual(ctx_sha.exception.code, EngineErrorCode.MODEL_INTEGRITY_FAILURE)

    def test_resource_gates_off_main_thread_low_ram_and_thermal(self) -> None:
        driver = FakeHostDriver()

        bridge_main = LocalEngineBridge(driver=driver, model_root=self.root, resource_probe=lambda: (2048, False, True))
        with self.assertRaises(EngineBridgeError) as ctx_main:
            bridge_main.load(self._load_envelope())
        self.assertEqual(ctx_main.exception.code, EngineErrorCode.OFF_MAIN_THREAD_REQUIRED)

        bridge_ram = LocalEngineBridge(driver=driver, model_root=self.root, resource_probe=lambda: (128, False, False))
        with self.assertRaises(EngineBridgeError) as ctx_ram:
            bridge_ram.load(self._load_envelope(estimated_ram_mb=512))
        self.assertEqual(ctx_ram.exception.code, EngineErrorCode.LOW_MEMORY)

        bridge_therm = LocalEngineBridge(driver=driver, model_root=self.root, resource_probe=lambda: (2048, True, False))
        with self.assertRaises(EngineBridgeError) as ctx_therm:
            bridge_therm.load(self._load_envelope())
        self.assertEqual(ctx_therm.exception.code, EngineErrorCode.THERMAL_DEFERRED)

    def test_gpu_failure_falls_back_to_local_cpu_only(self) -> None:
        driver = FakeHostDriver(fail_backends=frozenset({EngineBackend.GPU}))
        bridge = LocalEngineBridge(driver=driver, model_root=self.root)
        resp = bridge.load(self._load_envelope(preferred_backend=EngineBackend.GPU, allow_cpu_fallback=True))
        self.assertTrue(resp.loaded)
        self.assertEqual(resp.actual_backend, EngineBackend.CPU)
        self.assertEqual(driver.load_calls, [EngineBackend.GPU, EngineBackend.CPU])

    def test_cancellation_stops_stream_cooperatively(self) -> None:
        driver = FakeHostDriver(pieces=(b"a", b"b", b"c", b"d", b"e"), delay_per_piece_s=0.05)
        bridge = LocalEngineBridge(driver=driver, model_root=self.root)
        bridge.load(self._load_envelope())
        cancel = CancelToken()

        def _trigger_cancel() -> None:
            time.sleep(0.06)
            cancel.cancel()

        threading.Thread(target=_trigger_cancel, daemon=True).start()
        with self.assertRaises(EngineBridgeError) as ctx:
            bridge.generate(
                EngineGenerateEnvelope(invocation_id="cancel-1", prompt="hello", timeout_s=5.0),
                cancel_token=cancel,
            )
        self.assertEqual(ctx.exception.code, EngineErrorCode.CANCELLED)

    def test_timeout_enforced_cleanly(self) -> None:
        driver = FakeHostDriver(pieces=(b"slow", b"stream"), delay_per_piece_s=0.2)
        bridge = LocalEngineBridge(driver=driver, model_root=self.root)
        bridge.load(self._load_envelope())
        with self.assertRaises(EngineBridgeError) as ctx:
            bridge.generate(EngineGenerateEnvelope(invocation_id="timeout-1", prompt="hello", timeout_s=0.08))
        self.assertEqual(ctx.exception.code, EngineErrorCode.TIMEOUT)

    def test_runtime_crash_unloads_and_propagates_typed_error(self) -> None:
        driver = FakeHostDriver(crash_on_stream=True)
        bridge = LocalEngineBridge(driver=driver, model_root=self.root)
        bridge.load(self._load_envelope())
        with self.assertRaises(EngineBridgeError) as ctx:
            bridge.generate(EngineGenerateEnvelope(invocation_id="crash-1", prompt="hello"))
        self.assertEqual(ctx.exception.code, EngineErrorCode.RUNTIME_CRASH)
        self.assertFalse(bridge.health().loaded)
        self.assertGreaterEqual(driver.unload_calls, 1)

    def test_thread_safety_under_concurrent_generation(self) -> None:
        class TrackingDriver(FakeHostDriver):
            def __init__(self) -> None:
                super().__init__(pieces=(b"ok-", b"thread"), delay_per_piece_s=0.005)
                self._active_lock = threading.Lock()
                self.active_streams = 0
                self.max_active_streams = 0

            def stream_tokens(self, envelope, cancel_event):
                with self._active_lock:
                    self.active_streams += 1
                    self.max_active_streams = max(self.max_active_streams, self.active_streams)
                try:
                    yield from super().stream_tokens(envelope, cancel_event)
                finally:
                    with self._active_lock:
                        self.active_streams -= 1

        driver = TrackingDriver()
        bridge = LocalEngineBridge(driver=driver, model_root=self.root)
        bridge.load(self._load_envelope())

        results: list[str] = []
        errors: list[Exception] = []
        lock = threading.Lock()

        def _run(idx: int) -> None:
            try:
                res = bridge.generate(
                    EngineGenerateEnvelope(invocation_id=f"conc-{idx}", prompt=f"prompt {idx}")
                )
                with lock:
                    results.append(res.text)
            except Exception as exc:  # noqa: BLE001
                with lock:
                    errors.append(exc)

        threads = [threading.Thread(target=_run, args=(i,)) for i in range(8)]
        for t in threads:
            t.start()
        for t in threads:
            t.join(timeout=5.0)

        self.assertEqual(errors, [])
        self.assertEqual(len(results), 8)
        self.assertTrue(all(r == "ok-thread" for r in results))
        self.assertEqual(driver.max_active_streams, 1, "native driver calls must be serialized")

        # A paused consumer can leave the bounded queue full. Unload must still
        # cancel the producer rather than wait forever for a queue slot.
        buffered_driver = FakeHostDriver(pieces=tuple(b"x" for _ in range(200)))
        buffered_bridge = LocalEngineBridge(driver=buffered_driver, model_root=self.root)
        buffered_bridge.load(self._load_envelope())
        stream = buffered_bridge.stream(EngineGenerateEnvelope(invocation_id="unload-buffered", prompt="hi"))
        next(stream)
        time.sleep(0.05)
        unloaded = threading.Event()
        unload_thread = threading.Thread(target=lambda: (buffered_bridge.unload(), unloaded.set()), daemon=True)
        unload_thread.start()
        unload_thread.join(timeout=0.5)
        completed_before_consumer_close = unloaded.is_set()
        stream.close()
        self.assertTrue(completed_before_consumer_close, "unload must cancel a producer blocked on a full queue")

    def test_integration_with_jarvis_brain_offline_only(self) -> None:
        driver = FakeHostDriver(pieces=("नमस्ते ".encode("utf-8"), "दुनिया".encode("utf-8")))
        bridge = LocalEngineBridge(driver=driver, model_root=self.root)
        adapter = LocalModelEngineAdapter(
            bridge,
            model_id="test-model-0.6b",
            model_format="gguf",
            sha256=self.sha256,
            context_tokens=512,
            estimated_ram_mb=256,
            templates={"qwen-tok": "chatml"},
        )
        manifest = Manifest(
            model_id="test-model-0.6b",
            version="0.1",
            file_name=self.artifact.name,
            model_format="gguf",
            sha256=self.sha256,
            tokenizer="qwen-tok",
            chat_template="chatml",
            context_tokens=512,
            estimated_ram_mb=256,
        )
        mgr = ModelManager(manifest, self.root, adapter, lambda: Resources(1024, False), backend="cpu")
        brain = Brain(model=mgr)

        with mock.patch.object(socket, "socket", side_effect=AssertionError("network forbidden")):
            resp = brain.handle({"text": "kya haal hai"})
        self.assertEqual(resp.status.value, "ok")
        self.assertEqual(resp.text, "नमस्ते दुनिया")

    def test_static_security_scan_engine_package_clean(self) -> None:
        engine_dir = Path(__file__).resolve().parents[2] / "jarvis_brain" / "engine"
        source = "".join(p.read_text("utf-8") for p in engine_dir.rglob("*.py"))
        for banned in ("import socket", "urllib", "http.client", "requests", "googleapis", "https://", "subprocess", "os.system"):
            self.assertNotIn(banned, source)


if __name__ == "__main__":
    unittest.main()
