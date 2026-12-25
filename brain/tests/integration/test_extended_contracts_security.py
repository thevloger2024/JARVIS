"""Extended contract, adversarial security, resource, and persistence tests (Phase 1)."""

from __future__ import annotations

import json
import sqlite3
import tempfile
import time
import unittest
from pathlib import Path

from jarvis_brain import (
    ApprovalDecision,
    BackendKind,
    ContextItem,
    DeviceSnapshot,
    ErrorCode,
    JarvisMind,
    LanguageTag,
    MemoryCategory,
    MindConfig,
    MindError,
    PrivacyClass,
    ResourceMetrics,
    RetentionPolicy,
    ReviewStatus,
    RiskLevel,
    ToolProposal,
)
from jarvis_brain.context import ContextBuilder, ContextStore, redact_bundle
from jarvis_brain.diagnostics import DiagnosticsService
from jarvis_brain.language import LanguageRouter, extract_dates, extract_numbers
from jarvis_brain.learning import ExperienceLedger
from jarvis_brain.memory.store import MemoryStore
from jarvis_brain.models import FakeContractModelAdapter, GenerationRequest, ModelManifest, ModelRuntimeManager
from jarvis_brain.planning import CancellationToken
from jarvis_brain.policy import PolicyEvaluator
from jarvis_brain.tools import ToolBroker, ToolSpec


def _sample_manifest() -> ModelManifest:
    return ModelManifest(
        model_id="contract-mini",
        version="0.1.0",
        format="gguf",
        license="Apache-2.0",
        sha256="a" * 64,
        size_bytes=16 * 1024 * 1024,
        quantization="q4_0",
        tokenizer_id="contract-tok",
        chat_template_id="contract-chat",
        context_length=1024,
        expected_ram_mb=256,
        supported_backends=(BackendKind.CPU,),
    )


class TestLanguageEntitiesAndContext(unittest.TestCase):
    def test_extract_numbers_devanagari_latin_and_words(self) -> None:
        text = "मुझे १२३ रुपये और 45.5 bonus दो, plus तीन reminders"
        nums = extract_numbers(text)
        raws = {n.raw_text for n in nums}
        vals = {n.normalized_digits for n in nums}
        self.assertIn("१२३", raws)
        self.assertIn("123", vals)
        self.assertIn("45.5", vals)
        self.assertIn("तीन", raws)
        self.assertIn("3", vals)

    def test_extract_dates_iso_dmy_and_relative_hinglish(self) -> None:
        text = "Meeting 2026-12-25 ya 26/12/2026, kal aur aaj check karo"
        dates = extract_dates(text)
        kinds = {d.kind for d in dates}
        normalized = {d.normalized for d in dates}
        self.assertEqual(kinds, {"iso", "dmy", "relative"})
        self.assertIn("2026-12-25", normalized)
        self.assertIn("2026-12-26", normalized)
        self.assertIn("today", normalized)
        self.assertIn("kal_ambiguous", normalized)
        kal = next(d for d in dates if d.raw_text == "kal")
        self.assertTrue(kal.ambiguous)

    def test_route_with_context_preserves_original_and_handles_ambiguous(self) -> None:
        router = LanguageRouter()
        res = router.route_with_context("१२३ / 456", previous_language=LanguageTag.HINGLISH_ROMAN)
        self.assertEqual(res.language, LanguageTag.HINGLISH_ROMAN)
        self.assertEqual(res.original_text, "१२३ / 456")

        explicit = router.route_with_context("Hello world", previous_language=LanguageTag.HINDI)
        self.assertEqual(explicit.language, LanguageTag.ENGLISH)


class TestContextPrivacyAndDeletion(unittest.TestCase):
    def test_vault_items_excluded_even_when_include_private_true(self) -> None:
        builder = ContextBuilder(max_context_tokens=512)
        items = (
            ContextItem("c1", "src:user", "public note", 10, privacy_class=PrivacyClass.PUBLIC),
            ContextItem("c2", "src:user", "private note", 10, is_private=True, privacy_class=PrivacyClass.PRIVATE),
            ContextItem("c3", "src:vault", "secret vault pin", 10, is_private=True, privacy_class=PrivacyClass.VAULT),
        )
        bundle = builder.build(items, include_private=True)
        ids = {i.item_id for i in bundle.items}
        self.assertEqual(ids, {"c1", "c2"})
        self.assertIn("c3", bundle.dropped_item_ids)
        self.assertTrue(bundle.contains_private_data)

        redacted = redact_bundle(bundle)
        by_id = {i.item_id: i.content for i in redacted.items}
        self.assertEqual(by_id["c1"], "public note")
        self.assertEqual(by_id["c2"], "[REDACTED]")

    def test_context_store_delete_by_source_and_purge_expired(self) -> None:
        store = ContextStore()
        store.put(ContextItem("i1", "doc:a", "alpha", 5, expires_at_epoch=100.0))
        store.put(ContextItem("i2", "doc:a", "beta", 5, expires_at_epoch=9999.0))
        store.put(ContextItem("i3", "doc:b", "gamma", 5, expires_at_epoch=9999.0))

        self.assertEqual(store.purge_expired(now=200.0), 1)
        self.assertEqual(store.delete_by_source("doc:a"), 1)
        self.assertEqual([i.item_id for i in store.list_items()], ["i3"])
        self.assertTrue(store.delete_item("i3"))
        self.assertFalse(store.delete_item("i3"))


class TestPolicyAndBrokerHardening(unittest.TestCase):
    def test_policy_audit_records_and_escalation_denial(self) -> None:
        policy = PolicyEvaluator(MindConfig())
        broker = ToolBroker(policy)

        for bad_tool in ("vault.read_secret", "credential.dump", "shell.exec", "system.grant_permission"):
            with self.assertRaises(MindError) as ctx:
                broker.invoke(ToolProposal(tool_id=bad_tool, arguments={}, origin="model"))
            self.assertEqual(ctx.exception.code, ErrorCode.PRIVILEGE_ESCALATION_DENIED)

        pol_audits = policy.audit_records()
        self.assertGreaterEqual(len(pol_audits), 4)
        self.assertTrue(all(not rec.allowed for rec in pol_audits))
        self.assertTrue(all(rec.code == ErrorCode.PRIVILEGE_ESCALATION_DENIED for rec in pol_audits))

        tool_audits = broker.audit_records()
        self.assertEqual(len(tool_audits), 4)
        self.assertTrue(all(not rec.ok for rec in tool_audits))

    def test_tool_timeout_and_cancellation_and_output_schema(self) -> None:
        policy = PolicyEvaluator(MindConfig())
        broker = ToolBroker(policy)
        broker.register(
            ToolSpec(
                tool_id="local.slow",
                description="Slow deterministic test tool",
                risk=RiskLevel.LOW,
                required_args={"delay_s": float},
                optional_args={},
                handler=lambda args: (time.sleep(args["delay_s"]), {"done": True})[1],
                timeout_s=0.1,
                output_schema={"done": bool},
            )
        )
        broker.register(
            ToolSpec(
                tool_id="local.bad_output",
                description="Returns wrong output schema",
                risk=RiskLevel.LOW,
                required_args={},
                optional_args={},
                handler=lambda _args: {"count": True},  # bool masquerading as int
                output_schema={"count": int},
            )
        )

        # Timeout guard
        with self.assertRaises(MindError) as ctx:
            broker.invoke(ToolProposal(tool_id="local.slow", arguments={"delay_s": 0.4}))
        self.assertEqual(ctx.exception.code, ErrorCode.TOOL_TIMEOUT)

        # Cooperative cancellation before execution
        token = CancellationToken()
        token.cancel()
        with self.assertRaises(MindError) as ctx:
            broker.invoke(ToolProposal(tool_id="local.slow", arguments={"delay_s": 0.0}), cancel_token=token)
        self.assertEqual(ctx.exception.code, ErrorCode.TASK_CANCELLED)

        # Output schema violation
        with self.assertRaises(MindError) as ctx:
            broker.invoke(ToolProposal(tool_id="local.bad_output", arguments={}))
        self.assertEqual(ctx.exception.code, ErrorCode.TOOL_SCHEMA_INVALID)

        # Audit trail reflects cancelled + timed out + schema error
        codes = [r.error_code for r in broker.audit_records()]
        self.assertIn(ErrorCode.TOOL_TIMEOUT.value, codes)
        self.assertIn(ErrorCode.TASK_CANCELLED.value, codes)
        self.assertIn(ErrorCode.TOOL_SCHEMA_INVALID.value, codes)
        self.assertTrue(any(r.cancelled for r in broker.audit_records()))

    def test_adversarial_shell_and_path_inputs_rejected(self) -> None:
        policy = PolicyEvaluator(MindConfig())
        for bad_path in ("../etc/passwd", "a/../../secret", "C:\\Windows\\System32", "foo\x00bar", "/etc/shadow"):
            with self.assertRaises(MindError) as ctx:
                policy.validate_safe_path(bad_path)
            self.assertEqual(ctx.exception.code, ErrorCode.PATH_TRAVERSAL_REJECTED)

        for bad_cmd in ("rm -rf /", "hello && whoami", "$(id)", "`cat /etc/passwd`", "python -c 'print(1)'"):
            with self.assertRaises(MindError) as ctx:
                policy.reject_shell_command(bad_cmd)
            self.assertEqual(ctx.exception.code, ErrorCode.SHELL_COMMAND_FORBIDDEN)

        with self.assertRaises(MindError) as ctx:
            policy.ensure_offline_only("https://api.example.com/v1/chat")
        self.assertEqual(ctx.exception.code, ErrorCode.CLOUD_FALLBACK_FORBIDDEN)

        # Unapproved high-risk tool requires approval matching exact scope
        decision = policy.evaluate_tool(
            tool_id="files.delete",
            risk=RiskLevel.HIGH,
            approval=ApprovalDecision(True, "owner", "wrong scope", "other.tool"),
        )
        self.assertFalse(decision.allowed)
        self.assertTrue(decision.requires_approval)


class TestMemoryExportImportAndMigration(unittest.TestCase):
    def test_vault_privacy_class_rejected_in_memory_store(self) -> None:
        store = MemoryStore()
        try:
            with self.assertRaises(MindError) as ctx:
                store.admit(
                    content="top secret credential",
                    category=MemoryCategory.NOTE,
                    source="user",
                    purpose="test",
                    retention=RetentionPolicy.SESSION,
                    privacy_class=PrivacyClass.VAULT,
                )
            self.assertEqual(ctx.exception.code, ErrorCode.MEMORY_ADMISSION_DENIED)
        finally:
            store.close()

    def test_local_export_import_roundtrip_and_tamper_rejection(self) -> None:
        src = MemoryStore()
        dst = MemoryStore()
        try:
            e1 = src.admit(
                content="Owner prefers Hindi responses",
                category=MemoryCategory.PREFERENCE,
                source="owner_settings",
                purpose="language_ux",
                retention=RetentionPolicy.UNTIL_DELETED,
                privacy_class=PrivacyClass.PRIVATE,
                reviewed_by_user=True,
                memory_id="mem-pref-1",
                now=1000.0,
            )
            exported = src.export_local_json()
            count = dst.import_local_json(exported)
            self.assertEqual(count, 1)
            loaded = dst.get("mem-pref-1")
            self.assertIsNotNone(loaded)
            assert loaded is not None
            self.assertEqual(loaded.privacy_class, PrivacyClass.PRIVATE)
            self.assertEqual(loaded.content, e1.content)
            self.assertEqual(len(dst.search("hindi")), 1)

            # Index invalidation & rebuild
            self.assertGreater(dst.invalidate_index("mem-pref-1"), 0)
            self.assertEqual(dst.search("hindi"), ())
            self.assertEqual(dst.rebuild_index(), 1)
            self.assertEqual(len(dst.search("hindi")), 1)

            # Tampered JSON checksum rejected
            tampered_obj = json.loads(exported)
            tampered_obj["entries"][0]["content"] = "Injected fact"
            with self.assertRaises(MindError) as ctx:
                dst.import_local_json(json.dumps(tampered_obj))
            self.assertEqual(ctx.exception.code, ErrorCode.MEMORY_IMPORT_INVALID)

            # Non-local export rejected
            cloud_obj = json.loads(exported)
            cloud_obj["local_only"] = False
            with self.assertRaises(MindError) as ctx:
                dst.import_local_json(json.dumps(cloud_obj))
            self.assertEqual(ctx.exception.code, ErrorCode.MEMORY_IMPORT_INVALID)
        finally:
            src.close()
            dst.close()

    def test_legacy_sqlite_migration_adds_privacy_class(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            db_path = Path(tmp) / "legacy.db"
            conn = sqlite3.connect(str(db_path))
            conn.execute(
                """
                CREATE TABLE memory_entries (
                    memory_id TEXT PRIMARY KEY,
                    content TEXT NOT NULL,
                    category TEXT NOT NULL,
                    source TEXT NOT NULL,
                    purpose TEXT NOT NULL,
                    retention TEXT NOT NULL,
                    confidence REAL NOT NULL,
                    verified INTEGER NOT NULL,
                    is_model_guess INTEGER NOT NULL,
                    reviewed_by_user INTEGER NOT NULL,
                    created_at REAL NOT NULL,
                    supersedes_id TEXT
                )
                """
            )
            conn.execute(
                "INSERT INTO memory_entries VALUES ('m1','hello world','note','owner','test','session',1.0,1,0,1,1.0,NULL)"
            )
            conn.commit()
            conn.close()

            store = MemoryStore(db_path=db_path)
            try:
                entry = store.get("m1")
                self.assertIsNotNone(entry)
                assert entry is not None
                self.assertEqual(entry.privacy_class, PrivacyClass.INTERNAL)
            finally:
                store.close()


class TestExperienceLedgerAndDiagnosticsMetrics(unittest.TestCase):
    def test_lesson_metadata_and_supersession(self) -> None:
        ledger = ExperienceLedger()
        first = ledger.record_lesson(
            domain="python-3.11",
            summary="Validate SHA-256 before loading model.",
            source_ref="brain/jarvis_brain/models/contracts.py",
            verification_evidence="unittest: P1-T19 PASS",
            verified=True,
            tool_name="python-unittest",
            tool_version="3.11",
            expected_result="MODEL_INTEGRITY_FAILURE on mismatch",
            actual_result="MODEL_INTEGRITY_FAILURE raised",
            requirement_id="JREQ-044",
            implementation_ref="verify_model_artifact",
        )
        self.assertEqual(first.review_status, ReviewStatus.ACCEPTED)
        self.assertFalse(first.trains_model_weights)

        second = ledger.supersede_lesson(
            first.lesson_id,
            summary="Validate SHA-256 and queue non-destructive diagnostic recovery.",
            source_ref="brain/jarvis_brain/diagnostics/service.py",
            verification_evidence="unittest: test_corrupt_model_reporting PASS",
        )
        self.assertEqual(second.supersedes_lesson_id, first.lesson_id)
        active = ledger.list_lessons(include_superseded=False)
        self.assertEqual([l.lesson_id for l in active], [second.lesson_id])
        all_items = ledger.list_lessons(include_superseded=True)
        self.assertEqual(all_items[0].review_status, ReviewStatus.SUPERSEDED)

        with self.assertRaises(MindError):
            ledger.record_lesson(
                domain="python-3.11",
                summary="Rejected lesson",
                source_ref="src",
                verification_evidence="none",
                verified=True,
                review_status=ReviewStatus.REJECTED,
            )

    def test_resource_metrics_and_corrupt_model_diagnostics(self) -> None:
        adapter = FakeContractModelAdapter()
        mgr = ModelRuntimeManager(adapter, MindConfig(), manifest=_sample_manifest())
        mgr.run_inference(
            GenerationRequest(prompt="status", max_tokens=16, context_tokens=8),
            device=DeviceSnapshot(available_ram_mb=1024),
        )
        metrics = adapter.build_resource_metrics()
        self.assertIsInstance(metrics, ResourceMetrics)
        self.assertEqual(metrics.measurement_env, "contract_only")
        self.assertFalse(metrics.idle_state)
        self.assertFalse(metrics.resources_cleaned)

        diag = DiagnosticsService()
        diag.record_resource_metrics(metrics)
        self.assertEqual(diag.latest_resource_metrics(), metrics)

        event, rec = diag.report_corrupt_model(
            "contract-mini",
            expected_sha256="a" * 64,
            actual_sha256="b" * 64,
        )
        self.assertEqual(event.code, ErrorCode.MODEL_INTEGRITY_FAILURE.value)
        self.assertTrue(rec.preserve_state)

        mgr.unload()
        after_metrics = adapter.build_resource_metrics()
        self.assertTrue(after_metrics.idle_state)
        self.assertTrue(after_metrics.resources_cleaned)

    def test_mind_end_to_end_oversized_and_offline_guarantees(self) -> None:
        mind = JarvisMind(config=MindConfig(max_input_chars=64))
        try:
            res = mind.handle({"request_id": "adv-1", "text": "status " + ("x" * 200)})
            self.assertTrue(res.was_truncated)
            self.assertFalse(res.model_used)
            self.assertEqual(res.error, None)
            self.assertGreater(len(mind.tools.audit_records()), 0)
            self.assertGreater(len(mind.policy.audit_records()), 0)
        finally:
            mind.close()


if __name__ == "__main__":
    unittest.main()
