import hashlib
import json
import wave
from pathlib import Path
import numpy as np
import pytest
from asset007_tts.data import Asset007ManifestDataset, validate_manifest


def _fixture(root: Path, speaker: str = "ASSET-007") -> Path:
    audio = root / "audio" / "sample.wav"
    audio.parent.mkdir(parents=True)
    samples = np.zeros(40 * 120, dtype="<i2")
    with wave.open(str(audio), "wb") as wav:
        wav.setnchannels(1); wav.setsampwidth(2); wav.setframerate(24000)
        wav.writeframes(samples.tobytes())
    row = {
        "utterance_id": "sample", "text": "नमस्ते।",
        "phone_ids": list(range(1, 11)), "durations_frames": [4] * 10,
        "audio_path": "audio/sample.wav", "sample_rate": 24000, "channels": 1,
        "sample_width_bytes": 2, "audio_sha256": hashlib.sha256(audio.read_bytes()).hexdigest(),
        "speaker_id": speaker, "source_kind": "owner_recording",
        "alignment_method": "fixture", "frontend_revision": "fixture-v1", "split": "train"
    }
    manifest = root / "manifest.jsonl"
    manifest.write_text(json.dumps(row, ensure_ascii=False) + "\n", encoding="utf-8")
    return manifest


def test_loader_accepts_verified_asset007_and_returns_audio(tmp_path):
    manifest = _fixture(tmp_path)
    data = Asset007ManifestDataset(manifest, split="train")
    assert data[0]["speaker_id"] == "ASSET-007"
    assert data[0]["waveform"].shape[0] == 4800
    assert validate_manifest(manifest)["total"] == 1


def test_loader_rejects_any_other_speaker(tmp_path):
    with pytest.raises(ValueError, match="only ASSET-007"):
        Asset007ManifestDataset(_fixture(tmp_path, "OTHER"))


def test_loader_rejects_hash_mismatch(tmp_path):
    manifest = _fixture(tmp_path)
    row = json.loads(manifest.read_text(encoding="utf-8"))
    row["audio_sha256"] = "0" * 64
    manifest.write_text(json.dumps(row, ensure_ascii=False) + "\n", encoding="utf-8")
    with pytest.raises(ValueError, match="SHA-256 mismatch"):
        Asset007ManifestDataset(manifest)
