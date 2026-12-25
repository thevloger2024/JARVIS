import unittest
from jarvis_voice import (DEFAULT_VOICE_ASSET_ID, VoiceAudio, VoiceKit,
                          VoiceRequest, VoiceStatus, VoiceUnavailableError)

class FakeBackend:
    """Contract test double only; not an ASSET-007 synthesizer."""
    def __init__(self, *, voice=DEFAULT_VOICE_ASSET_ID, ready=True,
                 offline=True, rights=True, audio=b"RIFF-test"):
        self.s = VoiceStatus(ready, voice, offline, rights, "fake")
        self.audio = audio
        self.stopped = self.closed = False
    def status(self): return self.s
    def synthesize(self, request): return VoiceAudio(self.audio)
    def stop(self): self.stopped = True
    def close(self): self.closed = True

class VoiceKitTests(unittest.TestCase):
    def test_no_backend_is_unavailable(self):
        kit = VoiceKit()
        self.assertFalse(kit.status().ready)
        with self.assertRaises(VoiceUnavailableError):
            kit.synthesize(VoiceRequest("Hello"))
    def test_approved_test_provider_returns_audio(self):
        audio = VoiceKit(FakeBackend()).synthesize(VoiceRequest("नमस्ते", "hi-IN"))
        self.assertEqual(audio.data, b"RIFF-test")
    def test_wrong_voice_is_rejected(self):
        kit = VoiceKit(FakeBackend(voice="OTHER"))
        self.assertFalse(kit.status().ready)
        with self.assertRaises(VoiceUnavailableError): kit.synthesize(VoiceRequest("Hi"))
    def test_network_provider_is_rejected(self):
        kit = VoiceKit(FakeBackend(offline=False))
        with self.assertRaises(VoiceUnavailableError): kit.synthesize(VoiceRequest("Hi"))
    def test_unverified_rights_are_rejected(self):
        kit = VoiceKit(FakeBackend(rights=False))
        with self.assertRaises(VoiceUnavailableError): kit.synthesize(VoiceRequest("Hi"))
    def test_backend_not_ready_is_rejected(self):
        with self.assertRaises(VoiceUnavailableError):
            VoiceKit(FakeBackend(ready=False)).synthesize(VoiceRequest("Hi"))
    def test_invalid_requests_are_rejected(self):
        for req in (VoiceRequest(" "), VoiceRequest("Hi", language="fr-FR"),
                    VoiceRequest("Hi", rate=3), VoiceRequest("Hi", pitch=0.1)):
            with self.subTest(req=req), self.assertRaises(ValueError):
                VoiceKit(FakeBackend()).synthesize(req)
    def test_size_and_audio_metadata_are_checked(self):
        with self.assertRaises(VoiceUnavailableError):
            VoiceKit(FakeBackend(audio=b"1234"), max_audio_bytes=3).synthesize(VoiceRequest("Hi"))
    def test_stop_and_close_forward(self):
        backend = FakeBackend()
        kit = VoiceKit(backend); kit.stop(); kit.close()
        self.assertTrue(backend.stopped); self.assertTrue(backend.closed)

if __name__ == "__main__": unittest.main()
