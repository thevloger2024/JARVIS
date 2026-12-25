import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

from jarvis_voice import PiperCliBackend, VoiceRequest, VoiceStatus


class PiperBackendTests(unittest.TestCase):
    def test_missing_model_is_not_ready(self):
        with tempfile.TemporaryDirectory() as directory:
            backend = PiperCliBackend(
                model_path=str(Path(directory) / "missing.onnx"),
                voice_asset_id="TEST-VOICE", model_language="hi-IN",
                rights_verified=True,
            )
            with patch.object(backend, "_binary", return_value="/usr/bin/piper"):
                status = backend.status()
            self.assertFalse(status.ready)
            self.assertTrue(status.offline_only)

    def test_unverified_rights_fail_closed(self):
        with tempfile.TemporaryDirectory() as directory:
            model = Path(directory) / "voice.onnx"
            model.write_bytes(b"model-placeholder")
            Path(str(model) + ".json").write_text("{}", encoding="utf-8")
            backend = PiperCliBackend(
                model_path=str(model), voice_asset_id="TEST-VOICE",
                model_language="hi-IN", rights_verified=False,
            )
            with patch.object(backend, "_binary", return_value="/usr/bin/piper"):
                status = backend.status()
            self.assertFalse(status.ready)
            self.assertFalse(status.rights_verified)

    def test_language_mismatch_is_rejected_before_process_launch(self):
        backend = PiperCliBackend(
            model_path="/not-used.onnx", voice_asset_id="TEST-VOICE",
            model_language="hi-IN", rights_verified=True,
        )
        with patch.object(backend, "status", return_value=VoiceStatus(
            True, "TEST-VOICE", True, True, "ready"
        )), patch.object(backend, "_binary", return_value="/usr/bin/piper"):
            with self.assertRaises(ValueError):
                backend.synthesize(VoiceRequest("Hello", language="en-IN"))

    def test_pitch_control_is_explicitly_rejected(self):
        backend = PiperCliBackend(
            model_path="/not-used.onnx", voice_asset_id="TEST-VOICE",
            model_language="hi-IN", rights_verified=True,
        )
        with patch.object(backend, "status", return_value=VoiceStatus(
            True, "TEST-VOICE", True, True, "ready"
        )):
            with self.assertRaises(ValueError):
                backend.synthesize(VoiceRequest("नमस्ते", language="hi-IN", pitch=1.1))


if __name__ == "__main__":
    unittest.main()
