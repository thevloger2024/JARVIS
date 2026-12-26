"""Private, provenance-checked ASSET-007 training manifest loader."""
from __future__ import annotations
import argparse
import hashlib
import json
import wave
from dataclasses import dataclass
from pathlib import Path
from typing import Any

import numpy as np
import torch
from torch.utils.data import Dataset

ALLOWED_SOURCE_KINDS = {"owner_recording", "asset007_conditioned_teacher"}
REQUIRED_FIELDS = {
    "utterance_id", "text", "phone_ids", "durations_frames", "audio_path",
    "sample_rate", "channels", "sample_width_bytes", "audio_sha256", "speaker_id",
    "source_kind", "alignment_method", "frontend_revision", "split",
}


def sha256_file(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as stream:
        for chunk in iter(lambda: stream.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()


@dataclass(frozen=True)
class ManifestRow:
    utterance_id: str
    text: str
    phone_ids: tuple[int, ...]
    durations_frames: tuple[int, ...]
    audio_path: Path
    audio_sha256: str
    source_kind: str
    split: str


class Asset007ManifestDataset(Dataset[dict[str, Any]]):
    def __init__(self, manifest_path: str | Path, split: str | None = None,
                 verify_hashes: bool = True, hop_length: int = 120) -> None:
        self.manifest_path = Path(manifest_path).resolve()
        self.root = self.manifest_path.parent
        self.verify_hashes = verify_hashes
        self.hop_length = hop_length
        self.rows: list[ManifestRow] = []
        if not self.manifest_path.is_file():
            raise FileNotFoundError(self.manifest_path)
        for line_number, line in enumerate(
            self.manifest_path.read_text(encoding="utf-8").splitlines(), start=1
        ):
            if not line.strip():
                continue
            try:
                raw = json.loads(line)
            except json.JSONDecodeError as exc:
                raise ValueError(f"line {line_number}: invalid JSON: {exc}") from exc
            self.rows.append(self._parse_row(raw, line_number))
        if split is not None:
            self.rows = [row for row in self.rows if row.split == split]
        if not self.rows:
            raise ValueError(f"manifest contains no rows for split={split!r}")

    def _parse_row(self, raw: dict[str, Any], line_number: int) -> ManifestRow:
        missing = REQUIRED_FIELDS - raw.keys()
        if missing:
            raise ValueError(f"line {line_number}: missing fields: {sorted(missing)}")
        if raw["speaker_id"] != "ASSET-007":
            raise ValueError(f"line {line_number}: only ASSET-007 speaker rows are allowed")
        if raw["source_kind"] not in ALLOWED_SOURCE_KINDS:
            raise ValueError(f"line {line_number}: unsupported source_kind")
        if raw["split"] not in {"train", "validation", "test"}:
            raise ValueError(f"line {line_number}: split must be train/validation/test")
        if (int(raw["sample_rate"]), int(raw["channels"]), int(raw["sample_width_bytes"])) != (24000, 1, 2):
            raise ValueError(f"line {line_number}: audio must be 24 kHz mono PCM16")
        phones = tuple(int(x) for x in raw["phone_ids"])
        durations = tuple(int(x) for x in raw["durations_frames"])
        if not phones or len(phones) != len(durations):
            raise ValueError(f"line {line_number}: phone IDs and durations must align")
        if any(x <= 0 for x in phones) or any(x <= 0 for x in durations):
            raise ValueError(f"line {line_number}: phone IDs/durations must be positive")
        relative = Path(str(raw["audio_path"]))
        if relative.is_absolute():
            raise ValueError(f"line {line_number}: audio_path must be relative")
        audio_path = (self.root / relative).resolve()
        try:
            audio_path.relative_to(self.root)
        except ValueError as exc:
            raise ValueError(f"line {line_number}: audio path escapes dataset root") from exc
        if not audio_path.is_file():
            raise FileNotFoundError(f"line {line_number}: missing audio")
        digest = str(raw["audio_sha256"]).lower()
        if len(digest) != 64 or (self.verify_hashes and sha256_file(audio_path) != digest):
            raise ValueError(f"line {line_number}: SHA-256 mismatch or invalid digest")
        with wave.open(str(audio_path), "rb") as wav:
            if (wav.getnchannels(), wav.getframerate(), wav.getsampwidth()) != (1, 24000, 2):
                raise ValueError(f"line {line_number}: WAV must be mono 24 kHz PCM16")
            samples = wav.getnframes()
        expected = sum(durations) * self.hop_length
        if abs(samples - expected) > 2 * self.hop_length:
            raise ValueError(f"line {line_number}: duration/audio alignment mismatch")
        if not str(raw["text"]).strip():
            raise ValueError(f"line {line_number}: text cannot be empty")
        return ManifestRow(str(raw["utterance_id"]), str(raw["text"]), phones,
                           durations, audio_path, digest, str(raw["source_kind"]),
                           str(raw["split"]))

    def __len__(self) -> int:
        return len(self.rows)

    def __getitem__(self, index: int) -> dict[str, Any]:
        row = self.rows[index]
        with wave.open(str(row.audio_path), "rb") as wav:
            raw = wav.readframes(wav.getnframes())
        audio = np.frombuffer(raw, dtype="<i2").astype(np.float32) / 32768.0
        target = sum(row.durations_frames) * self.hop_length
        if len(audio) < target:
            audio = np.pad(audio, (0, target - len(audio)))
        else:
            audio = audio[:target]
        return {
            "utterance_id": row.utterance_id, "text": str(row.text),
            "phone_ids": torch.tensor(row.phone_ids, dtype=torch.long),
            "durations": torch.tensor(row.durations_frames, dtype=torch.long),
            "waveform": torch.from_numpy(audio.copy()),
            "speaker_id": "ASSET-007", "source_kind": row.source_kind,
            "split": row.split,
        }


def validate_manifest(manifest: str | Path, verify_hashes: bool = True) -> dict[str, int]:
    counts = {"train": 0, "validation": 0, "test": 0}
    dataset = Asset007ManifestDataset(manifest, verify_hashes=verify_hashes)
    for row in dataset.rows:
        counts[row.split] += 1
    counts["total"] = len(dataset)
    return counts


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("manifest", type=Path)
    parser.add_argument("--skip-hash-check", action="store_true")
    args = parser.parse_args()
    print(json.dumps(validate_manifest(args.manifest, not args.skip_hash_check),
                     indent=2, sort_keys=True))


if __name__ == "__main__":
    main()
