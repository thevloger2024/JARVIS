"""Phase 1 contract tests: P1-T17 through P1-T34 (model manifests, lifecycle, runtime contracts).

NOTE: Tests using FakeContractModelAdapter prove runtime contracts only; they do NOT
prove real LLM weights, native LiteRT-LM/llama.cpp execution, or POCO M6 5G performance.
"""

from __future__ import annotations

import hashlib
import sys
import tempfile
import unittest
from pathlib import Path

BRAIN_ROOT = str(Path(__file__).resolve().parents[2])
if BRAIN_ROOT not in sys.path:
    sys.path.insert(0, BRAIN_ROOT)

from jarvis_brain import (
    BackendKind,
    DeviceSnapshot,
    ErrorCode,
    JarvisMind,
    MindConfig,
    MindError,
    ModelRuntimeState,
    RawRequest,
    TaskStatus,
    ThermalState,
)
from jarvis_brain.models import (
    FakeContractModelAdapter,
    GenerationRequest,
    ModelManifest,
    ModelRuntimeManager,
    UnavailableModelAdapter,
    validate_manifest,
    verify_model_artifact,
)


def _make_manifest(
    *,
    fmt: str = "gguf",
    sha256: str | None = None,
    tokenizer_id: str = "contract-tok",
    chat_template_id: str = "contract-chat",
    expected_ram_mb: int = 512,
    supported_backends: tuple[BackendKind, ...] = (BackendKind.CPU,),
    artifact_path: str | None = None,
) -> ModelManifest:
    digest = sha256 or hashlib.sha256(b"dummy-model-contract-bytes").hexdigest()
    return ModelManifest(
        model_id="contract-test-model",
        version="0.1.0",
        format=fmt,
        license="Apache-2.0",
        sha256=digest,
        size_bytes=26,
        quantization="q4_0",
        tokenizer_id=tokenizer_id,
        chat_template_id=chat_template_id,
        context_length=1024,
        expected_ram_mb=expected_ram_mb,
        supported_backends=supported_backends,
        artifact_path=artifact_path,
    )


class ModelRuntimeContractTests(unittest.TestCase):
    def test_p1_t17_model_manifest_validates_required_fields(self) -> None:
        valid = _make_manifest()
        self.assertEqual(validate_manifest(valid).model_id, "contract-test-model")
        with self.assertRaises(MindError) as ctx:
            validate_manifest({"model_id": "incomplete"})
        self.assertEqual(ctx.exception.code, ErrorCode.MODEL_MANIFEST_INVALID)

    def test_p1_t18_missing_model_artifact_produces_model_missing(self) -> None:
        manifest = _make_manifest(artifact_path="/nonexistent/jarvis-missing.gguf")
        with self.assertRaises(MindError) as ctx:
            verify_model_artifact(manifest)
        self.assertEqual(ctx.exception.code, ErrorCode.MODEL_MISSING)

        mgr = ModelRuntimeManager(UnavailableModelAdapter(), MindConfig(), manifest=None)
        with self.assertRaises(MindError) as ctx2:
            mgr.ensure_loaded(device=DeviceSnapshot())
        self.assertEqual(ctx2.exception.code, ErrorCode.MODEL_MISSING)

    def test_p1_t19_incorrect_sha256_produces_integrity_failure(self) -> None:
        with tempfile.TemporaryDirectory() as td:
            f = Path(td) / "model.gguf"
            f.write_bytes(b"corrupted-bytes")
            manifest = _make_manifest(
                sha256=hashlib.sha256(b"expected-bytes").hexdigest(),
                artifact_path=str(f),
            )
            with self.assertRaises(MindError) as ctx:
                verify_model_artifact(manifest)
            self.assertEqual(ctx.exception.code, ErrorCode.MODEL_INTEGRITY_FAILURE)

    def test_p1_t20_unsupported_model_format_rejected(self) -> None:
        manifest = _make_manifest(fmt="pickle-unsafe")
        with self.assertRaises(MindError) as ctx:
            validate_manifest(manifest)
        self.assertEqual(ctx.exception.code, ErrorCode.MODEL_UNSUPPORTED_FORMAT)

    def test_p1_t21_tokenizer_and_chat_template_mismatch_rejected(self) -> None:
        manifest = _make_manifest(tokenizer_id="llama3-tok", chat_template_id="gemma-chat")
        with self.assertRaises(MindError) as ctx:
            validate_manifest(manifest)
        self.assertEqual(ctx.exception.code, ErrorCode.TOKENIZER_TEMPLATE_MISMATCH)

    def test_p1_t22_reports_actual_backend_not_requested(self) -> None:
        adapter = FakeContractModelAdapter(available_backends=frozenset({BackendKind.CPU}))
        mgr = ModelRuntimeManager(adapter, MindConfig(), manifest=_make_manifest())
        res = mgr.run_inference(
            GenerationRequest(prompt="test", requested_backend=BackendKind.GPU),
            device=DeviceSnapshot(),
        )
        self.assertEqual(res.requested_backend, BackendKind.GPU)
        self.assertEqual(res.actual_backend, BackendKind.CPU)
        self.assertTrue(res.contract_only)

    def test_p1_t23_cpu_only_inference_works_when_accelerator_unavailable(self) -> None:
        adapter = FakeContractModelAdapter(available_backends=frozenset({BackendKind.CPU}))
        mgr = ModelRuntimeManager(adapter, MindConfig(), manifest=_make_manifest())
        res = mgr.run_inference(
            GenerationRequest(prompt="hello", requested_backend=BackendKind.CPU),
            device=DeviceSnapshot(),
        )
        self.assertEqual(res.actual_backend, BackendKind.CPU)
        self.assertEqual(res.text, "LOCAL_CONTRACT_OK")

    def test_p1_t24_failed_gpu_falls_back_only_to_local_cpu(self) -> None:
        adapter = FakeContractModelAdapter(
            available_backends=frozenset({BackendKind.CPU, BackendKind.GPU}),
            fail_gpu=True,
        )
        mgr = ModelRuntimeManager(adapter, MindConfig(), manifest=_make_manifest())
        res = mgr.run_inference(
            GenerationRequest(prompt="hi", requested_backend=BackendKind.GPU),
            device=DeviceSnapshot(),
        )
        self.assertEqual(res.actual_backend, BackendKind.CPU)
        self.assertTrue(res.contract_only)

    def test_p1_t25_failed_npu_does_not_crash_or_call_remote(self) -> None:
        adapter = FakeContractModelAdapter(
            available_backends=frozenset({BackendKind.CPU, BackendKind.NPU}),
            fail_npu=True,
        )
        mgr = ModelRuntimeManager(adapter, MindConfig(), manifest=_make_manifest())
        res = mgr.run_inference(
            GenerationRequest(prompt="hi", requested_backend=BackendKind.NPU),
            device=DeviceSnapshot(network_enabled=False),
        )
        self.assertEqual(res.actual_backend, BackendKind.CPU)

    def test_p1_t26_model_init_rejects_ui_main_thread(self) -> None:
        adapter = FakeContractModelAdapter()
        mgr = ModelRuntimeManager(adapter, MindConfig(), manifest=_make_manifest())
        with self.assertRaises(MindError) as ctx:
            mgr.ensure_loaded(device=DeviceSnapshot(is_main_thread=True))
        self.assertEqual(ctx.exception.code, ErrorCode.VALIDATION_ERROR)

    def test_p1_t27_lazy_model_load_only_when_model_task_requested(self) -> None:
        adapter = FakeContractModelAdapter()
        mind = JarvisMind(model_adapter=adapter, model_manifest=_make_manifest())
        try:
            resp = mind.handle(RawRequest(request_id="r-det", text="system status"))
            self.assertEqual(resp.status, "ok")
            self.assertFalse(resp.model_used)
            self.assertEqual(adapter.load_count, 0)

            resp2 = mind.handle(
                RawRequest(request_id="r-mod", text="explain gravity", require_model=True)
            )
            self.assertTrue(resp2.model_used)
            self.assertEqual(adapter.load_count, 1)
            self.assertTrue(resp2.contract_only)
        finally:
            mind.close()

    def test_p1_t28_model_unload_releases_resources(self) -> None:
        adapter = FakeContractModelAdapter()
        mgr = ModelRuntimeManager(adapter, MindConfig(), manifest=_make_manifest())
        mgr.ensure_loaded(device=DeviceSnapshot())
        self.assertFalse(adapter.resources_released)
        mgr.unload()
        self.assertTrue(adapter.resources_released)
        self.assertEqual(adapter.state, ModelRuntimeState.UNLOADED)
        self.assertEqual(adapter.unload_count, 1)

    def test_p1_t29_low_memory_blocks_model_load(self) -> None:
        adapter = FakeContractModelAdapter()
        mgr = ModelRuntimeManager(
            adapter,
            MindConfig(min_free_ram_mb=768),
            manifest=_make_manifest(expected_ram_mb=1024),
        )
        with self.assertRaises(MindError) as ctx:
            mgr.ensure_loaded(device=DeviceSnapshot(available_ram_mb=300))
        self.assertEqual(ctx.exception.code, ErrorCode.LOW_MEMORY_BLOCKED)
        self.assertEqual(mgr.state, ModelRuntimeState.BLOCKED_LOW_MEMORY)

    def test_p1_t30_thermal_pressure_defers_work(self) -> None:
        adapter = FakeContractModelAdapter()
        mgr = ModelRuntimeManager(adapter, MindConfig(), manifest=_make_manifest())
        with self.assertRaises(MindError) as ctx:
            mgr.run_inference(
                GenerationRequest(prompt="work"),
                device=DeviceSnapshot(thermal_state=ThermalState.HIGH),
            )
        self.assertEqual(ctx.exception.code, ErrorCode.THERMAL_DEFERRED)
        self.assertEqual(mgr.state, ModelRuntimeState.DEFERRED_THERMAL)

    def test_p1_t31_context_kv_cache_budget_enforced(self) -> None:
        adapter = FakeContractModelAdapter()
        mgr = ModelRuntimeManager(
            adapter,
            MindConfig(max_kv_cache_tokens=256),
            manifest=_make_manifest(),
        )
        with self.assertRaises(MindError) as ctx:
            mgr.run_inference(
                GenerationRequest(prompt="big", context_tokens=200, max_tokens=100),
                device=DeviceSnapshot(),
            )
        self.assertEqual(ctx.exception.code, ErrorCode.CONTEXT_BUDGET_EXCEEDED)

    def test_p1_t32_streaming_preserves_chunk_order(self) -> None:
        adapter = FakeContractModelAdapter(chunks=("first-", "second-", "third"))
        mgr = ModelRuntimeManager(adapter, MindConfig(), manifest=_make_manifest())
        mgr.ensure_loaded(device=DeviceSnapshot())
        chunks = list(adapter.stream_generate(GenerationRequest(prompt="stream", stream=True)))
        self.assertEqual([c.index for c in chunks], [0, 1, 2])
        self.assertEqual("".join(c.text for c in chunks), "first-second-third")
        self.assertFalse(chunks[0].done)
        self.assertTrue(chunks[-1].done)

    def test_p1_t33_inference_timeout_returns_typed_recoverable_error(self) -> None:
        adapter = FakeContractModelAdapter(simulated_latency_s=0.5)
        mgr = ModelRuntimeManager(adapter, MindConfig(), manifest=_make_manifest())
        with self.assertRaises(MindError) as ctx:
            mgr.run_inference(
                GenerationRequest(prompt="slow", timeout_s=0.01),
                device=DeviceSnapshot(),
            )
        self.assertEqual(ctx.exception.code, ErrorCode.INFERENCE_TIMEOUT)
        self.assertEqual(ctx.exception.recovery.value, "RETRYABLE")

    def test_p1_t34_runtime_crash_surfaced_and_recoverable(self) -> None:
        adapter = FakeContractModelAdapter(simulate_crash=True)
        mind = JarvisMind(model_adapter=adapter, model_manifest=_make_manifest())
        try:
            resp = mind.handle(
                RawRequest(request_id="r-crash", text="run model", require_model=True)
            )
            self.assertEqual(resp.status, "error")
            self.assertIsNotNone(resp.error)
            assert resp.error is not None
            self.assertEqual(resp.error["code"], ErrorCode.RUNTIME_CRASH.value)
            self.assertEqual(mind.last_task_status, TaskStatus.FAILED)
            self.assertGreaterEqual(len(mind.diagnostics.recovery_requests()), 1)
            # Mind remains usable for deterministic commands after crash
            follow_up = mind.handle(RawRequest(request_id="r-ok", text="status"))
            self.assertEqual(follow_up.status, "ok")
        finally:
            mind.close()


if __name__ == "__main__":
    unittest.main()
