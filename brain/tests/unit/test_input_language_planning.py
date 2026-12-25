"""Phase 1 unit tests: P1-T01 through P1-T16 (import, input, language, routing, planning)."""

from __future__ import annotations

import importlib
import sys
import unittest
from pathlib import Path

BRAIN_ROOT = str(Path(__file__).resolve().parents[2])
if BRAIN_ROOT not in sys.path:
    sys.path.insert(0, BRAIN_ROOT)

from jarvis_brain import (
    BackendKind,
    ErrorCode,
    JarvisMind,
    LanguageTag,
    MindConfig,
    MindError,
    ModelRuntimeState,
    RawRequest,
    RecoveryClass,
    ScriptType,
    TaskStatus,
)
from jarvis_brain.context import ContextBuilder
from jarvis_brain.domain import ContextItem
from jarvis_brain.input import InputParser
from jarvis_brain.language import LanguageRouter
from jarvis_brain.planning import (
    CancellationToken,
    IntentRouter,
    TaskCheckpoint,
    TaskNode,
    TaskPlanner,
)


class InputLanguagePlanningUnitTests(unittest.TestCase):
    def test_p1_t01_package_imports_cleanly(self) -> None:
        mod = importlib.import_module("jarvis_brain")
        self.assertEqual(mod.__version__, "0.1.0-phase1")
        self.assertTrue(hasattr(mod, "JarvisMind"))

    def test_p1_t02_startup_reports_model_unavailable_honestly(self) -> None:
        mind = JarvisMind()
        try:
            health = mind.health()
            self.assertEqual(health.status, "degraded")
            self.assertEqual(health.model_state, ModelRuntimeState.UNAVAILABLE)
            self.assertEqual(health.actual_backend, BackendKind.NONE)
            self.assertTrue(health.offline_only)
            self.assertTrue(any("unavailable" in w.lower() for w in health.warnings))
        finally:
            mind.close()

    def test_p1_t03_malformed_request_schema_rejected(self) -> None:
        parser = InputParser()
        for bad in (
            "not-a-dict",
            {"request_id": "r1"},  # missing text
            {"text": "hello"},  # missing request_id
            {"request_id": "r1", "text": 123},  # wrong type
            {"request_id": "r1", "text": "hi", "unexpected_field": True},
            {"request_id": "r1", "text": "hi", "source": "remote_webhook"},
            {"request_id": "r1", "text": "hi\x00evil"},
            {"request_id": "r1", "text": "hi", "requested_backend": "quantum"},
        ):
            with self.subTest(bad=bad):
                with self.assertRaises(MindError) as ctx:
                    parser.parse(bad)  # type: ignore[arg-type]
                self.assertEqual(ctx.exception.code, ErrorCode.MALFORMED_INPUT)

    def test_p1_t04_hindi_unicode_preserved(self) -> None:
        text = "मेरा आज का सिस्टम स्टेटस क्या है?"
        parser = InputParser()
        parsed = parser.parse(RawRequest(request_id="r-hi", text=text))
        self.assertEqual(parsed.original_text, text)
        self.assertEqual(parsed.bounded_text, text)

        lang = LanguageRouter().analyze(parsed.bounded_text)
        self.assertEqual(lang.language, LanguageTag.HINDI)
        self.assertEqual(lang.script, ScriptType.DEVANAGARI)
        self.assertEqual(lang.original_text, text)
        self.assertFalse(lang.code_switched)

    def test_p1_t05_devanagari_hinglish_mixed_script_preserved(self) -> None:
        text = "मेरा status check करो plz"
        lang = LanguageRouter().analyze(text)
        self.assertEqual(lang.language, LanguageTag.HINGLISH_MIXED)
        self.assertEqual(lang.script, ScriptType.MIXED)
        self.assertTrue(lang.code_switched)
        self.assertEqual(lang.original_text, text)
        self.assertIn("मेरा", lang.normalized_text)
        self.assertIn("करो", lang.normalized_text)
        self.assertIn("please", lang.normalized_text)

    def test_p1_t06_roman_hinglish_normalized_without_losing_original(self) -> None:
        text = "Mera system status btado plz nhi h"
        lang = LanguageRouter().analyze(text)
        self.assertEqual(lang.language, LanguageTag.HINGLISH_ROMAN)
        self.assertEqual(lang.script, ScriptType.LATIN)
        self.assertTrue(lang.code_switched)
        self.assertEqual(lang.original_text, text)
        self.assertIn("batao", lang.normalized_text)
        self.assertIn("please", lang.normalized_text)
        self.assertIn("nahi", lang.normalized_text)
        self.assertIn("hai", lang.normalized_text)

    def test_p1_t07_empty_input_returns_typed_validation_error(self) -> None:
        parser = InputParser()
        for empty in ("", "   ", "\n\t  "):
            with self.subTest(empty=repr(empty)):
                with self.assertRaises(MindError) as ctx:
                    parser.parse(RawRequest(request_id="r-empty", text=empty))
                self.assertEqual(ctx.exception.code, ErrorCode.EMPTY_INPUT)

    def test_p1_t08_very_long_input_bounded_and_reported(self) -> None:
        mind = JarvisMind(config=MindConfig(max_input_chars=64))
        try:
            long_text = "status " + ("a" * 200)
            resp = mind.handle(RawRequest(request_id="r-long", text=long_text))
            self.assertTrue(resp.was_truncated)
            self.assertTrue(any("exceeded max_input_chars" in w for w in resp.warnings))
            self.assertEqual(len(resp.original_text), 64)
        finally:
            mind.close()

    def test_p1_t09_intent_router_selects_deterministic_local_commands(self) -> None:
        router = LanguageRouter()
        intent_router = IntentRouter()
        cases = [
            ("show system status", "system_status", "system.status"),
            ("मुझे मदद चाहिए", "help", "system.help"),
            ("what time is it", "clock_query", "system.clock"),
            ("show capabilities", "capabilities", "system.capabilities"),
        ]
        for text, expected_intent, expected_tool in cases:
            with self.subTest(text=text):
                match = intent_router.route(router.analyze(text))
                self.assertTrue(match.deterministic)
                self.assertFalse(match.requires_model)
                self.assertEqual(match.intent, expected_intent)
                self.assertIsNotNone(match.proposed_tool)
                assert match.proposed_tool is not None
                self.assertEqual(match.proposed_tool.tool_id, expected_tool)

    def test_p1_t10_unknown_intent_does_not_invent_tool(self) -> None:
        router = LanguageRouter()
        match = IntentRouter().route(router.analyze("flurbulate the hyperdrive widgets"))
        self.assertEqual(match.intent, "unknown")
        self.assertIsNone(match.proposed_tool)
        self.assertFalse(match.requires_model)

    def test_p1_t11_planner_creates_bounded_task_graph(self) -> None:
        planner = TaskPlanner(max_steps=3, max_retries=1)
        graph = planner.build_graph(
            "t-bounded",
            [
                TaskNode(node_id="a", action="parse"),
                TaskNode(node_id="b", action="route", depends_on=("a",)),
                TaskNode(node_id="c", action="respond", depends_on=("b",)),
            ],
        )
        self.assertEqual(graph.execution_order, ("a", "b", "c"))

        with self.assertRaises(MindError) as ctx:
            planner.build_graph(
                "t-too-big",
                [TaskNode(node_id=f"n{i}", action="step") for i in range(4)],
            )
        self.assertEqual(ctx.exception.code, ErrorCode.PLAN_BOUND_EXCEEDED)

    def test_p1_t12_cyclic_task_graph_rejected(self) -> None:
        planner = TaskPlanner()
        with self.assertRaises(MindError) as ctx:
            planner.build_graph(
                "t-cycle",
                [
                    TaskNode(node_id="a", action="one", depends_on=("b",)),
                    TaskNode(node_id="b", action="two", depends_on=("a",)),
                ],
            )
        self.assertEqual(ctx.exception.code, ErrorCode.PLAN_CYCLE_DETECTED)

    def test_p1_t13_planner_retry_respects_ceiling(self) -> None:
        planner = TaskPlanner(max_retries=2)
        graph = planner.build_graph("t-retry", [TaskNode(node_id="n1", action="flaky", max_retries=5)])
        attempts = 0

        def always_retryable(_node: TaskNode) -> dict[str, object]:
            nonlocal attempts
            attempts += 1
            raise MindError(
                ErrorCode.INFERENCE_TIMEOUT,
                "transient timeout",
                recovery=RecoveryClass.RETRYABLE,
            )

        with self.assertRaises(MindError) as ctx:
            planner.execute(graph, always_retryable)
        self.assertEqual(ctx.exception.code, ErrorCode.RETRY_CEILING_EXCEEDED)
        # 1 initial attempt + 2 capped retries = 3 total attempts
        self.assertEqual(attempts, 3)
        self.assertEqual(graph.status, TaskStatus.FAILED)

    def test_p1_t14_cancellation_stops_in_progress_task(self) -> None:
        planner = TaskPlanner()
        graph = planner.build_graph(
            "t-cancel",
            [
                TaskNode(node_id="a", action="step1"),
                TaskNode(node_id="b", action="step2", depends_on=("a",)),
            ],
        )
        token = CancellationToken()
        executed: list[str] = []

        def run(node: TaskNode) -> dict[str, object]:
            executed.append(node.node_id)
            if node.node_id == "a":
                token.cancel("owner_stop")
            return {"ok": True}

        with self.assertRaises(MindError) as ctx:
            planner.execute(graph, run, cancel_token=token)
        self.assertEqual(ctx.exception.code, ErrorCode.TASK_CANCELLED)
        self.assertEqual(executed, ["a"])
        self.assertEqual(graph.status, TaskStatus.CANCELLED)

    def test_p1_t15_checkpoint_serializes_deterministically(self) -> None:
        planner = TaskPlanner()
        g1 = planner.build_graph(
            "t-cp",
            [
                TaskNode(node_id="b", action="second", depends_on=("a",)),
                TaskNode(node_id="a", action="first", status=TaskStatus.COMPLETED, result={"v": 1}),
            ],
        )
        g2 = planner.build_graph(
            "t-cp",
            [
                TaskNode(node_id="a", action="first", status=TaskStatus.COMPLETED, result={"v": 1}),
                TaskNode(node_id="b", action="second", depends_on=("a",)),
            ],
        )
        s1 = planner.create_checkpoint(g1).to_json()
        s2 = planner.create_checkpoint(g2).to_json()
        self.assertEqual(s1, s2)

    def test_p1_t16_checkpoint_resumes_only_compatible_state(self) -> None:
        planner = TaskPlanner(brain_version="0.1.0-phase1")
        graph = planner.build_graph(
            "t-res",
            [
                TaskNode(node_id="a", action="done", status=TaskStatus.COMPLETED),
                TaskNode(node_id="b", action="next", depends_on=("a",)),
            ],
        )
        cp = planner.create_checkpoint(graph)
        restored = TaskCheckpoint.from_json(cp.to_json())
        resumed = planner.resume_from_checkpoint(restored)
        self.assertEqual(resumed.nodes["a"].status, TaskStatus.COMPLETED)
        self.assertEqual(resumed.nodes["b"].status, TaskStatus.PENDING)

        # Tampered digest rejected
        tampered = TaskCheckpoint(
            schema_version=cp.schema_version,
            brain_version=cp.brain_version,
            task_id=cp.task_id,
            status=cp.status,
            execution_order=cp.execution_order,
            node_states=cp.node_states,
            digest="0" * 64,
        )
        with self.assertRaises(MindError) as ctx:
            planner.resume_from_checkpoint(tampered)
        self.assertEqual(ctx.exception.code, ErrorCode.CHECKPOINT_INCOMPATIBLE)

        # Incompatible brain version rejected
        other_planner = TaskPlanner(brain_version="9.9.9-incompatible")
        with self.assertRaises(MindError) as ctx2:
            other_planner.resume_from_checkpoint(restored)
        self.assertEqual(ctx2.exception.code, ErrorCode.CHECKPOINT_INCOMPATIBLE)

    def test_context_builder_filters_private_expired_and_conflicts(self) -> None:
        builder = ContextBuilder(max_context_tokens=50)
        bundle = builder.build(
            [
                ContextItem("i1", "user", "mode is quiet", 5, topic="mode"),
                ContextItem("i2", "user", "mode is active", 5, topic="mode"),
                ContextItem("i3", "vault", "secret pin", 5, is_private=True),
                ContextItem("i4", "cache", "old data", 5, expires_at_epoch=100.0),
            ],
            include_private=False,
            now=200.0,
        )
        ids = {i.item_id for i in bundle.items}
        self.assertEqual(ids, {"i1", "i2"})
        self.assertIn("i3", bundle.dropped_item_ids)
        self.assertIn("i4", bundle.dropped_item_ids)
        self.assertEqual(bundle.conflicts, (("i1", "i2"),))
        self.assertFalse(bundle.contains_private_data)


if __name__ == "__main__":
    unittest.main()
