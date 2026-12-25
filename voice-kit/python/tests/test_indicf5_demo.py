import os
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

from jarvis_voice.demo import enable_local_only_mode, read_reference_transcript, write_wav_atomically


def fake_wav() -> bytes:
    return b"RIFF" + (36).to_bytes(4, "little") + b"WAVE" + b"fmt " + b"\x00" * 32


class IndicF5DemoHelperTests(unittest.TestCase):
    def test_inline_reference_transcript_is_trimmed(self):
        self.assertEqual(
            read_reference_transcript("  नमस्ते दुनिया।  "),
            "नमस्ते दुनिया।",
        )

    def test_reference_transcript_file_reads_utf8(self):
        with tempfile.TemporaryDirectory() as directory:
            transcript = Path(directory) / "reference.txt"
            transcript.write_text("मैं जार्विस हूँ।\n", encoding="utf-8")
            self.assertEqual(
                read_reference_transcript(transcript_file=transcript),
                "मैं जार्विस हूँ।",
            )

    def test_missing_transcript_uses_interactive_prompt(self):
        self.assertEqual(
            read_reference_transcript(input_fn=lambda _prompt: "मेरे शब्द।"),
            "मेरे शब्द।",
        )

    def test_empty_transcript_is_rejected(self):
        with self.assertRaises(ValueError):
            read_reference_transcript("   ")

    def test_transcript_source_conflict_is_rejected(self):
        with self.assertRaises(ValueError):
            read_reference_transcript("text", "unused.txt")

    def test_wav_is_written_atomically(self):
        with tempfile.TemporaryDirectory() as directory:
            output = write_wav_atomically(
                Path(directory) / "nested" / "test.wav",
                fake_wav(),
            )
            self.assertTrue(output.is_file())
            self.assertEqual(output.read_bytes(), fake_wav())

    def test_non_wav_payload_is_rejected(self):
        with tempfile.TemporaryDirectory() as directory:
            with self.assertRaises(ValueError):
                write_wav_atomically(
                    Path(directory) / "bad.wav",
                    b"not-a-wav-file" * 6,
                )

    def test_wav_size_limit_is_enforced(self):
        with tempfile.TemporaryDirectory() as directory:
            with self.assertRaises(ValueError):
                write_wav_atomically(
                    Path(directory) / "large.wav",
                    fake_wav(),
                    max_audio_bytes=45,
                )

    def test_local_only_mode_sets_offline_flags(self):
        with patch.dict(os.environ, {}, clear=False):
            enable_local_only_mode()
            self.assertEqual(os.environ["HF_HUB_OFFLINE"], "1")
            self.assertEqual(os.environ["TRANSFORMERS_OFFLINE"], "1")
            self.assertEqual(os.environ["HF_HUB_DISABLE_TELEMETRY"], "1")

    def test_output_must_use_wav_extension(self):
        with tempfile.TemporaryDirectory() as directory:
            with self.assertRaises(ValueError):
                write_wav_atomically(Path(directory) / "output.mp3", fake_wav())


if __name__ == "__main__":
    unittest.main()
