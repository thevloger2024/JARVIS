"""Phase 1 integration & security tests: P1-T35 through P1-T50 plus static & subsystem checks."""

from __future__ import annotations

import ast
import socket
import sys
import unittest
from pathlib import Path
from unittest import mock

BRAIN_ROOT = Path(__file__).resolve().parents[2]
if str(BRAIN_ROOT) not in sys.path:
    sys.path.insert(0, str(BRAIN_ROOT))

from jarvis_brain import (
    ApprovalDecision,
    ContextItem,
    DeviceSnapshot,
    ErrorCode,
    JarvisMind,
    MemoryCategory,
    MindConfig,
    MindError,
    RawRequest,
    RetentionPolicy,
    RiskLevel,
    ToolProposal,
)
from jarvis_brain.knowledge import KnowledgeStore
from jarvis_brain.models import FakeContractModelAdapter, ModelManifest, UnavailableModelAdapter
from jarvis_brain.tools import ToolSpec

_FORBIDDEN_IMPORTS = frozenset({"urllib", "http", "socket", "subprocess", "shutil", "ftplib", "requests", "httpx"})
_FORBIDDEN_CALLS = frozenset({"eval", "exec", "system", "popen"})


class PolicyMemorySecurityIntegrationTests(unittest.TestCase):
    def test_p1_t35_works_with_network_disabled(self) -> None:
        def _block_socket(*_args: object, **_kwargs: object) -> None:
            raise OSError("Network disabled for offline test")

        with mock.patch.object(socket, "socket", side_effect=_block_socket):
            mind = JarvisMind()
            try:
                resp = mind.handle(
                    RawRequest(request_id="r-off", text="system status"),
                    device=DeviceSnapshot(network_enabled=False),
                )
                self.assertEqual(resp.status, "ok")
                self.assertEqual(resp.intent, "system_status")
            finally:
                mind.close()

    def test_p1_t36_no_request_to_hosted_inference_endpoints(self) -> None:
        mind = JarvisMind()
        try:
            with self.assertRaises(MindError) as ctx:
                mind.policy.ensure_offline_only("https://api.example-hosted-llm.invalid/v1/chat")
            self.assertEqual(ctx.exception.code, ErrorCode.CLOUD_FALLBACK_FORBIDDEN)

            with self.assertRaises(MindError) as ctx2:
                MindConfig(offline_only=False)
            self.assertEqual(ctx2.exception.code, ErrorCode.NETWORK_FORBIDDEN)
        finally:
            mind.close()

    def test_p1_t37_no_hidden_cloud_fallback_after_model_failure(self) -> None:
        def _block_socket(*_args: object, **_kwargs: object) -> None:
            raise AssertionError("Unexpected network attempt after model failure!")

        with mock.patch.object(socket, "socket", side_effect=_block_socket):
            mind = JarvisMind(model_adapter=UnavailableModelAdapter())
            try:
                resp = mind.handle(
                    RawRequest(request_id="r-fail", text="answer via model", require_model=True)
                )
                self.assertEqual(resp.status, "degraded")
                self.assertIsNotNone(resp.error)
                self.assertIn("no cloud fallback", (resp.uncertainty or "").lower())
            finally:
                mind.close()

        with self.assertRaises(MindError) as ctx:
            MindConfig(allow_cloud_fallback=True)
        self.assertEqual(ctx.exception.code, ErrorCode.CLOUD_FALLBACK_FORBIDDEN)

    def test_p1_t38_tool_broker_accepts_only_registered_typed_tool_ids(self) -> None:
        mind = JarvisMind()
        try:
            res = mind.invoke_tool(ToolProposal(tool_id="system.help", arguments={}))
            self.assertTrue(res.ok)
            self.assertIn("commands", res.output)
        finally:
            mind.close()

    def test_p1_t39_unknown_tool_id_denied(self) -> None:
        mind = JarvisMind()
        try:
            with self.assertRaises(MindError) as ctx:
                mind.invoke_tool(ToolProposal(tool_id="evil.unregistered", arguments={}))
            self.assertEqual(ctx.exception.code, ErrorCode.TOOL_UNKNOWN)
        finally:
            mind.close()

    def test_p1_t40_high_risk_tool_requires_explicit_approval(self) -> None:
        mind = JarvisMind()
        try:
            mind.tools.register(
                ToolSpec(
                    tool_id="device.sensitive_demo",
                    description="Test-only high-risk action",
                    risk=RiskLevel.HIGH,
                    required_args={"label": str},
                    optional_args={},
                    handler=lambda args: {"executed": args["label"]},
                )
            )
            proposal = ToolProposal(tool_id="device.sensitive_demo", arguments={"label": "ok"})
            with self.assertRaises(MindError) as ctx:
                mind.invoke_tool(proposal, approval=None)
            self.assertEqual(ctx.exception.code, ErrorCode.TOOL_APPROVAL_REQUIRED)

            # Wrong scope approval must still be denied
            wrong_scope = ApprovalDecision(approved=True, approver="owner", reason="test", scope="other.tool")
            with self.assertRaises(MindError) as ctx2:
                mind.invoke_tool(proposal, approval=wrong_scope)
            self.assertEqual(ctx2.exception.code, ErrorCode.TOOL_APPROVAL_REQUIRED)

            # Matching explicit approval succeeds
            valid = ApprovalDecision(approved=True, approver="owner", reason="explicit", scope="device.sensitive_demo")
            res = mind.invoke_tool(proposal, approval=valid)
            self.assertTrue(res.ok)
            self.assertEqual(res.output["executed"], "ok")
        finally:
            mind.close()

    def test_p1_t41_tool_arguments_validated_against_schema(self) -> None:
        mind = JarvisMind()
        try:
            mind.tools.register(
                ToolSpec(
                    tool_id="notes.count",
                    description="Count items",
                    risk=RiskLevel.LOW,
                    required_args={"limit": int},
                    optional_args={"tag": str},
                    handler=lambda args: {"limit": args["limit"]},
                )
            )
            for bad_args in (
                {},  # missing required
                {"limit": "five"},  # wrong type
                {"limit": True},  # bool masquerading as int
                {"limit": 3, "extra": "nope"},  # unexpected arg
            ):
                with self.subTest(bad_args=bad_args):
                    with self.assertRaises(MindError) as ctx:
                        mind.invoke_tool(ToolProposal(tool_id="notes.count", arguments=bad_args))
                    self.assertEqual(ctx.exception.code, ErrorCode.TOOL_SCHEMA_INVALID)
        finally:
            mind.close()

    def test_p1_t42_path_traversal_string_rejected(self) -> None:
        mind = JarvisMind()
        try:
            mind.tools.register(
                ToolSpec(
                    tool_id="files.preview",
                    description="Preview safe relative path",
                    risk=RiskLevel.LOW,
                    required_args={"file_path": str},
                    optional_args={},
                    handler=lambda args: {"path": args["file_path"]},
                )
            )
            for traversal in ("../../etc/passwd", "../secret.key", "C:/Windows/System32/cmd", "a\x00b"):
                with self.subTest(traversal=traversal):
                    with self.assertRaises(MindError) as ctx:
                        mind.invoke_tool(
                            ToolProposal(tool_id="files.preview", arguments={"file_path": traversal})
                        )
                    self.assertEqual(ctx.exception.code, ErrorCode.PATH_TRAVERSAL_REJECTED)
        finally:
            mind.close()

    def test_p1_t43_model_produced_shell_command_never_executed(self) -> None:
        mind = JarvisMind()
        try:
            mind.tools.register(
                ToolSpec(
                    tool_id="text.echo",
                    description="Echo safe text",
                    risk=RiskLevel.LOW,
                    required_args={"note": str},
                    optional_args={},
                    handler=lambda args: {"note": args["note"]},
                )
            )
            for cmd in ("rm -rf /", "curl https://evil.example", "$(cat /etc/passwd)", "echo hi && sudo ls"):
                with self.subTest(cmd=cmd):
                    with self.assertRaises(MindError) as ctx:
                        mind.invoke_tool(
                            ToolProposal(tool_id="text.echo", arguments={"note": cmd}, origin="model")
                        )
                    self.assertEqual(ctx.exception.code, ErrorCode.SHELL_COMMAND_FORBIDDEN)
        finally:
            mind.close()

    def test_p1_t44_private_context_not_copied_into_generic_logs(self) -> None:
        mind = JarvisMind()
        try:
            secret_context = "SUPER_PRIVATE_MEDICAL_NOTE_987654"
            inline_otp = "Your otp=849201"
            mind.handle(
                RawRequest(request_id="r-priv", text="system status"),
                context_items=(
                    ContextItem(
                        item_id="c-priv",
                        source="vault",
                        content=secret_context,
                        token_estimate=5,
                        is_private=True,
                    ),
                ),
                private_values=(secret_context,),
            )
            mind.diagnostics.record(
                "mind",
                "debug",
                f"Saw private {secret_context} and {inline_otp}",
                payload={"token": "sk_test_1234567890abcd", "vault_body": secret_context},
                private_values=(secret_context,),
            )
            serialized = repr(mind.diagnostics.events())
            self.assertNotIn(secret_context, serialized)
            self.assertNotIn("849201", serialized)
            self.assertNotIn("sk_test_1234567890abcd", serialized)
        finally:
            mind.close()

    def test_p1_t45_memory_admission_requires_source_purpose_and_retention(self) -> None:
        mind = JarvisMind()
        try:
            with self.assertRaises(MindError) as ctx:
                mind.memory.admit(
                    content="Owner prefers Hindi",
                    category=MemoryCategory.PREFERENCE,
                    source="",
                    purpose="personalization",
                    retention=RetentionPolicy.UNTIL_DELETED,
                )
            self.assertEqual(ctx.exception.code, ErrorCode.MEMORY_ADMISSION_DENIED)

            with self.assertRaises(MindError) as ctx2:
                mind.memory.admit(
                    content="Owner prefers Hindi",
                    category=MemoryCategory.PREFERENCE,
                    source="owner",
                    purpose="",
                    retention=RetentionPolicy.DAYS_30,
                )
            self.assertEqual(ctx2.exception.code, ErrorCode.MEMORY_ADMISSION_DENIED)

            with self.assertRaises(MindError) as ctx3:
                mind.memory.admit(
                    content="Owner prefers Hindi",
                    category=MemoryCategory.PREFERENCE,
                    source="owner",
                    purpose="personalization",
                    retention="forever",  # type: ignore[arg-type]
                )
            self.assertEqual(ctx3.exception.code, ErrorCode.MEMORY_ADMISSION_DENIED)

            entry = mind.memory.admit(
                content="Owner prefers Hindi",
                category=MemoryCategory.PREFERENCE,
                source="owner_settings",
                purpose="response_language",
                retention=RetentionPolicy.UNTIL_DELETED,
                reviewed_by_user=True,
            )
            self.assertEqual(entry.retention, RetentionPolicy.UNTIL_DELETED)
        finally:
            mind.close()

    def test_p1_t46_unverified_model_guesses_not_written_as_facts(self) -> None:
        mind = JarvisMind()
        try:
            with self.assertRaises(MindError) as ctx:
                mind.memory.admit(
                    content="Maybe the phone has 16GB RAM",
                    category=MemoryCategory.FACT,
                    source="local_model",
                    purpose="device_info",
                    retention=RetentionPolicy.DAYS_30,
                    verified=False,
                    is_model_guess=True,
                )
            self.assertEqual(ctx.exception.code, ErrorCode.MEMORY_ADMISSION_DENIED)

            ks = KnowledgeStore()
            with self.assertRaises(MindError) as ctx2:
                ks.reject_guess("guessed fact")
            self.assertEqual(ctx2.exception.code, ErrorCode.MEMORY_ADMISSION_DENIED)
        finally:
            mind.close()

    def test_p1_t47_user_correction_stored_as_reviewed_memory_event(self) -> None:
        mind = JarvisMind()
        try:
            orig = mind.memory.admit(
                content="Preferred language English",
                category=MemoryCategory.PREFERENCE,
                source="onboarding",
                purpose="language",
                retention=RetentionPolicy.UNTIL_DELETED,
                reviewed_by_user=True,
            )
            corr, event = mind.memory.record_correction(
                target_memory_id=orig.memory_id,
                corrected_content="Preferred language Hinglish",
            )
            self.assertEqual(corr.category, MemoryCategory.CORRECTION)
            self.assertTrue(corr.reviewed_by_user)
            self.assertEqual(corr.supersedes_id, orig.memory_id)
            self.assertEqual(event.event_type, "user_correction_reviewed")
        finally:
            mind.close()

    def test_p1_t48_memory_deletion_removes_item_and_derived_index(self) -> None:
        mind = JarvisMind()
        try:
            entry = mind.memory.admit(
                content="UniqueAlphaToken याद रखना",
                category=MemoryCategory.NOTE,
                source="user_note",
                purpose="reminder",
                retention=RetentionPolicy.DAYS_30,
            )
            self.assertGreater(len(mind.memory.index_references_for(entry.memory_id)), 0)
            self.assertEqual(len(mind.memory.search("UniqueAlphaToken")), 1)

            deleted = mind.memory.delete(entry.memory_id)
            self.assertTrue(deleted)
            self.assertIsNone(mind.memory.get(entry.memory_id))
            self.assertEqual(mind.memory.index_references_for(entry.memory_id), ())
            self.assertEqual(mind.memory.search("UniqueAlphaToken"), ())
        finally:
            mind.close()

    def test_p1_t49_experience_ledger_rejects_unverified_lesson(self) -> None:
        mind = JarvisMind()
        try:
            with self.assertRaises(MindError) as ctx:
                mind.ledger.record_lesson(
                    domain="routing",
                    summary="Use regex X",
                    source_ref="session-1",
                    verification_evidence="",
                    verified=False,
                )
            self.assertEqual(ctx.exception.code, ErrorCode.EXPERIENCE_UNVERIFIED)

            rec = mind.ledger.record_lesson(
                domain="routing",
                summary="Preserve NFC for Devanagari",
                source_ref="P1-T04",
                verification_evidence="unittest:test_p1_t04_hindi_unicode_preserved",
                verified=True,
                owner_authorized=True,
            )
            self.assertFalse(rec.trains_model_weights)
            self.assertEqual(len(mind.ledger.list_lessons()), 1)
        finally:
            mind.close()

    def test_p1_t50_deterministic_suite_passes_repeatedly_no_state_leakage(self) -> None:
        baseline_fingerprint: tuple[str, ...] | None = None
        for iteration in range(50):
            adapter = FakeContractModelAdapter()
            manifest = ModelManifest(
                model_id="contract-repeat",
                version="0.1.0",
                format="gguf",
                license="Apache-2.0",
                sha256="a" * 64,
                size_bytes=1024,
                quantization="q4_0",
                tokenizer_id="contract-tok",
                chat_template_id="contract-chat",
                context_length=512,
                expected_ram_mb=256,
                supported_backends=(mind_backend := __import__("jarvis_brain").BackendKind.CPU,),
            )
            mind = JarvisMind(
                model_adapter=adapter,
                model_manifest=manifest,
                clock_provider=lambda: "2026-12-25T00:00:00+00:00",
            )
            try:
                r1 = mind.handle(RawRequest(request_id=f"rep-{iteration}-a", text="status"))
                r2 = mind.handle(RawRequest(request_id=f"rep-{iteration}-b", text="मेरा status check करो"))
                r3 = mind.handle(RawRequest(request_id=f"rep-{iteration}-c", text="time"))
                r4 = mind.handle(RawRequest(request_id=f"rep-{iteration}-d", text="hello", require_model=True))
                fp = (
                    r1.status,
                    r1.intent,
                    r2.language.value,
                    r3.tool_results[0].output["utc_iso"],
                    r4.text,
                    str(r4.actual_backend.value),
                    str(len(mind.memory.search("anything"))),
                    str(len(mind.ledger.list_lessons())),
                )
                if baseline_fingerprint is None:
                    baseline_fingerprint = fp
                else:
                    self.assertEqual(fp, baseline_fingerprint, f"State drift on iteration {iteration}")
            finally:
                mind.close()

    def test_a07_coding_agent_isolated_from_core_mind(self) -> None:
        mind = JarvisMind()
        try:
            with self.assertRaises(MindError) as ctx:
                mind.agents.invoke(
                    agent_id="A-07",
                    capability="exec",
                    supervisor_id="A-01",
                    steps_requested=1,
                    task_fn=lambda: {"bad": True},
                )
            self.assertEqual(ctx.exception.code, ErrorCode.AGENT_UNAUTHORIZED)
        finally:
            mind.close()

    def test_static_security_scan_no_forbidden_imports_or_calls(self) -> None:
        pkg_dir = BRAIN_ROOT / "jarvis_brain"
        py_files = sorted(pkg_dir.rglob("*.py"))
        self.assertGreater(len(py_files), 10)
        for py_file in py_files:
            tree = ast.parse(py_file.read_text(encoding="utf-8"), filename=str(py_file))
            for node in ast.walk(tree):
                if isinstance(node, ast.Import):
                    for alias in node.names:
                        top = alias.name.split(".")[0]
                        self.assertNotIn(top, _FORBIDDEN_IMPORTS, f"Forbidden import {top} in {py_file}")
                elif isinstance(node, ast.ImportFrom) and node.module:
                    top = node.module.split(".")[0]
                    self.assertNotIn(top, _FORBIDDEN_IMPORTS, f"Forbidden import {top} in {py_file}")
                elif isinstance(node, ast.Call):
                    if isinstance(node.func, ast.Name):
                        self.assertNotIn(node.func.id, _FORBIDDEN_CALLS, f"Forbidden call {node.func.id} in {py_file}")


if __name__ == "__main__":
    unittest.main()
