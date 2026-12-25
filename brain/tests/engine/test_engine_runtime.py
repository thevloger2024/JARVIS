"""Unit and integration tests for ChatTemplateFormatter, tool_parser, and LocalAIEngine.

Author: Gemini
"""

from __future__ import annotations

import hashlib
import json
import tempfile
import unittest
from pathlib import Path

from jarvis_brain.engine import (
    ChatMessage,
    ChatTemplateFormatter,
    EngineBackend,
    EngineErrorCode,
    EngineLoadEnvelope,
    LocalAIEngine,
    parse_model_output,
)
from tests.engine.test_engine_bridge import FakeHostDriver


class EngineRuntimeTestCase(unittest.TestCase):
    def setUp(self) -> None:
        self._tmp = tempfile.TemporaryDirectory()
        self.root = Path(self._tmp.name)
        self.artifact = self.root / "jarvis-local.gguf"
        raw = b"LOCAL-ENGINE-TEST-ARTIFACT"
        self.artifact.write_bytes(raw)
        self.sha256 = hashlib.sha256(raw).hexdigest()

    def tearDown(self) -> None:
        self._tmp.cleanup()

    def _load_env(self) -> EngineLoadEnvelope:
        return EngineLoadEnvelope(
            model_id="jarvis-0.6b-test",
            artifact_path=str(self.artifact),
            model_format="gguf",
            sha256=self.sha256,
            context_tokens=512,
            estimated_ram_mb=256,
            preferred_backend=EngineBackend.CPU,
        )

    def test_chat_template_formats_hindi_hinglish_and_trims_old_turns(self) -> None:
        fmt = ChatTemplateFormatter("chatml")
        messages = [
            ChatMessage("system", "You are JARVIS, offline assistant."),
            ChatMessage("user", "Purana message ek " * 30),
            ChatMessage("assistant", "Purana reply ek " * 30),
            ChatMessage("user", "आज का समय बताओ, please!"),
        ]
        res = fmt.format(messages, max_prompt_tokens=64)
        self.assertIn("<|im_start|>system", res.prompt)
        self.assertIn("आज का समय बताओ, please!", res.prompt)
        self.assertTrue(res.prompt.endswith("<|im_start|>assistant\n"))
        self.assertGreaterEqual(res.dropped_messages, 1)
        self.assertIn("<|im_end|>", res.stop_sequences)

        with self.assertRaises(ValueError):
            fmt.format([ChatMessage("user", "यह संदेश बहुत बड़ा है " * 80)], max_prompt_tokens=16)

    def test_other_supported_templates_and_rejection(self) -> None:
        for tid in ("llama3-chat", "gemma-chat", "plain"):
            fmt = ChatTemplateFormatter(tid)
            res = fmt.format([ChatMessage("user", "Namaste")])
            self.assertIn("Namaste", res.prompt)
        with self.assertRaises(ValueError):
            ChatTemplateFormatter("unknown-template")

    def test_tool_parser_extracts_valid_and_rejects_malformed_blocks(self) -> None:
        raw = (
            "Checking status now. "
            '<tool_call>{"tool_id": "system.status", "arguments": {}}</tool_call> '
            '<tool_call>{"tool_id": "BAD TOOL ID", "arguments": {}}</tool_call> '
            "<tool_call>{not json}</tool_call>"
        )
        parsed = parse_model_output(raw)
        self.assertEqual(parsed.clean_text, "Checking status now.")
        self.assertEqual(len(parsed.tool_calls), 1)
        self.assertEqual(parsed.tool_calls[0].tool_id, "system.status")
        self.assertEqual(parsed.rejected_blocks, 2)

    def test_local_ai_engine_end_to_end_chat_json_and_idle_unload(self) -> None:
        now = [100.0]
        driver = FakeHostDriver(
            pieces=(
                "नमस्ते! ".encode("utf-8"),
                b'<tool_call>{"tool_id": "system.clock", "arguments": {}}</tool_call>',
            )
        )
        engine = LocalAIEngine(
            driver=driver,
            model_root=self.root,
            template_id="chatml",
            idle_unload_s=60.0,
            clock=lambda: now[0],
        )

        load_json_out = json.loads(engine.load_from_json(self._load_env().to_json()))
        self.assertTrue(load_json_out["loaded"])
        self.assertEqual(load_json_out["actual_backend"], "cpu")

        chat_res = engine.chat([ChatMessage("user", "समय क्या हुआ है?")])
        self.assertEqual(chat_res.parsed.clean_text, "नमस्ते!")
        self.assertEqual(len(chat_res.parsed.tool_calls), 1)
        self.assertEqual(chat_res.parsed.tool_calls[0].tool_id, "system.clock")

        # Not idle yet
        now[0] = 130.0
        self.assertFalse(engine.unload_if_idle())
        self.assertTrue(engine.health().loaded)

        # Past idle_unload_s -> releases memory
        now[0] = 170.0
        self.assertTrue(engine.unload_if_idle())
        self.assertFalse(engine.health().loaded)
        self.assertGreaterEqual(driver.unload_calls, 1)

    def test_load_from_json_rejects_bad_envelope_cleanly(self) -> None:
        engine = LocalAIEngine(driver=FakeHostDriver(), model_root=self.root)
        err_out = json.loads(engine.load_from_json("{invalid"))
        self.assertEqual(err_out["code"], EngineErrorCode.INVALID_ENVELOPE.value)


if __name__ == "__main__":
    unittest.main()
