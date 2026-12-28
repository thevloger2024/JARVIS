"""Unit tests for JARVIS offline Colab/Kaggle training pack scripts."""

from __future__ import annotations

import hashlib
import json
import pathlib
import sys
import tempfile
import unittest

TRAINING_LLM = pathlib.Path(__file__).resolve().parents[1] / "llm"
sys.path.insert(0, str(TRAINING_LLM))

import export_manifest  # noqa: E402
import prepare_dataset  # noqa: E402


class TrainingToolsTest(unittest.TestCase):
    def test_build_dataset_with_sample_profile(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            out = pathlib.Path(tmp) / "train.jsonl"
            sample_profile = TRAINING_LLM / "owner_profile.sample.json"
            count = prepare_dataset.build_dataset(out, profile_path=sample_profile)
            self.assertGreaterEqual(count, len(prepare_dataset.BASE_SEED_EXAMPLES) + 2)
            rows = [json.loads(line) for line in out.read_text(encoding="utf-8").splitlines()]
            self.assertTrue(any("<tool_call>" in m["content"] for r in rows for m in r["messages"]))
            self.assertTrue(any("Boss" in m["content"] for r in rows for m in r["messages"]))

    def test_secret_leak_is_rejected(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            bad = pathlib.Path(tmp) / "bad.jsonl"
            out = pathlib.Path(tmp) / "out.jsonl"
            bad.write_text(
                json.dumps(
                    {
                        "id": "leak-1",
                        "messages": [
                            {"role": "user", "content": "my token is ghp_123456789012345678901234"},
                            {"role": "assistant", "content": "ok"},
                        ],
                    }
                )
                + "\n",
                encoding="utf-8",
            )
            with self.assertRaisesRegex(ValueError, "SECRET_DETECTED"):
                prepare_dataset.build_dataset(out, extra_jsonl=[bad])

    def test_export_manifest_computes_exact_sha256(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            gguf = pathlib.Path(tmp) / "tiny-test.gguf"
            payload = b"GGUF-FAKE-TEST-BYTES-12345"
            gguf.write_bytes(payload)
            out = pathlib.Path(tmp) / "manifest.json"
            manifest = export_manifest.generate_manifest(gguf, out)
            self.assertEqual(manifest["sha256"], hashlib.sha256(payload).hexdigest())
            self.assertEqual(manifest["sizeBytes"], len(payload))
            self.assertEqual(manifest["format"], "gguf")
            self.assertTrue(out.is_file())


if __name__ == "__main__":
    unittest.main()
