import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

from jarvis_voice import IndicF5Backend, VoiceRequest


class IndicF5BackendTests(unittest.TestCase):
    def make_backend(self, directory, *, permission=False, license_ok=False, transcript="नमस्ते।"):
        root = Path(directory)
        model_dir = root / "model"
        model_dir.mkdir(exist_ok=True)
        (model_dir / "config.json").write_text("{}", encoding="utf-8")
        (model_dir / "model.safetensors").write_bytes(b"fake-model")
        reference = root / "reference.wav"
        reference.write_bytes(b"placeholder-wav")
        return IndicF5Backend(
            model_dir=str(model_dir),
            reference_audio_path=str(reference),
            reference_text=transcript,
            voice_asset_id="ASSET-007",
            speaker_permission_verified=permission,
            model_license_accepted=license_ok,
        )

    def test_unconfirmed_speaker_permission_fails_closed(self):
        with tempfile.TemporaryDirectory() as directory:
            backend = self.make_backend(directory, permission=False, license_ok=True)
            with patch.object(backend, "_dependencies_available", return_value=(True, "ok")):
                status = backend.status()
            self.assertFalse(status.ready)
            self.assertFalse(status.rights_verified)
            self.assertIn("permission", status.message.lower())

    def test_unaccepted_model_terms_fail_closed(self):
        with tempfile.TemporaryDirectory() as directory:
            backend = self.make_backend(directory, permission=True, license_ok=False)
            with patch.object(backend, "_dependencies_available", return_value=(True, "ok")):
                status = backend.status()
            self.assertFalse(status.ready)
            self.assertFalse(status.rights_verified)
            self.assertIn("terms", status.message.lower())

    def test_missing_reference_transcript_is_not_ready(self):
        with tempfile.TemporaryDirectory() as directory:
            backend = self.make_backend(
                directory, permission=True, license_ok=True, transcript=""
            )
            status = backend.status()
            self.assertFalse(status.ready)
            self.assertIn("transcript", status.message.lower())

    def test_missing_local_model_is_not_ready(self):
        with tempfile.TemporaryDirectory() as directory:
            backend = IndicF5Backend(
                model_dir=str(Path(directory) / "missing-model"),
                reference_audio_path=str(Path(directory) / "missing.wav"),
                reference_text="नमस्ते।",
                voice_asset_id="ASSET-007",
                speaker_permission_verified=True,
                model_license_accepted=True,
            )
            status = backend.status()
            self.assertFalse(status.ready)
            self.assertTrue(status.offline_only)

    def test_english_request_is_rejected_without_voice_substitution(self):
        with tempfile.TemporaryDirectory() as directory:
            backend = self.make_backend(directory, permission=True, license_ok=True)
            with patch.object(backend, "status") as status:
                status.return_value.ready = True
                with self.assertRaises(ValueError):
                    backend.synthesize(VoiceRequest("Hello", language="en-IN"))


if __name__ == "__main__":
    unittest.main()
