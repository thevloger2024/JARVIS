"""Private local-demo helpers for the ASSET-007 IndicF5 prototype."""
from __future__ import annotations

import os
import tempfile
from pathlib import Path
from typing import Callable

MAX_REFERENCE_TRANSCRIPT_CHARS = 4_000
DEFAULT_MAX_AUDIO_BYTES = 20 * 1024 * 1024


def enable_local_only_mode() -> None:
    """Force Hugging Face Transformers/Hub into offline mode for inference."""
    os.environ["HF_HUB_OFFLINE"] = "1"
    os.environ["TRANSFORMERS_OFFLINE"] = "1"
    os.environ["HF_HUB_DISABLE_TELEMETRY"] = "1"


def read_reference_transcript(
    inline_text: str | None = None,
    transcript_file: str | Path | None = None,
    *,
    input_fn: Callable[[str], str] = input,
) -> str:
    """Read the exact words in the reference clip without storing them in Git."""
    if inline_text is not None and transcript_file is not None:
        raise ValueError("provide either inline_text or transcript_file, not both")

    if transcript_file is not None:
        path = Path(transcript_file).expanduser()
        if not path.is_file():
            raise FileNotFoundError(f"reference transcript file not found: {path}")
        value = path.read_text(encoding="utf-8-sig")
    elif inline_text is not None:
        value = inline_text
    else:
        value = input_fn(
            "Paste the exact words spoken in the reference WAV (not the new text): "
        )

    value = value.strip()
    if not value:
        raise ValueError("the exact reference transcript is required")
    if len(value) > MAX_REFERENCE_TRANSCRIPT_CHARS:
        raise ValueError(
            f"reference transcript exceeds {MAX_REFERENCE_TRANSCRIPT_CHARS} characters"
        )
    return value


def write_wav_atomically(
    output_path: str | Path,
    audio_data: bytes,
    *,
    max_audio_bytes: int = DEFAULT_MAX_AUDIO_BYTES,
) -> Path:
    """Validate a RIFF/WAVE payload and save it atomically to a local output file."""
    if not isinstance(audio_data, bytes) or len(audio_data) < 44:
        raise ValueError("audio output is empty or too small to be a WAV file")
    if len(audio_data) > max_audio_bytes:
        raise ValueError("audio output exceeds the configured size limit")
    if audio_data[:4] != b"RIFF" or audio_data[8:12] != b"WAVE":
        raise ValueError("audio output is not a RIFF/WAVE file")

    destination = Path(output_path).expanduser()
    if destination.suffix.lower() != ".wav":
        raise ValueError("output filename must end with .wav")
    if destination.exists() and destination.is_symlink():
        raise ValueError("refusing to write through a symbolic-link output path")

    destination.parent.mkdir(parents=True, exist_ok=True)
    temporary_path: Path | None = None
    try:
        with tempfile.NamedTemporaryFile(
            mode="wb",
            prefix=f".{destination.name}.",
            suffix=".tmp",
            dir=str(destination.parent),
            delete=False,
        ) as handle:
            temporary_path = Path(handle.name)
            handle.write(audio_data)
            handle.flush()
            os.fsync(handle.fileno())
        os.replace(temporary_path, destination)
    except Exception:
        if temporary_path is not None:
            temporary_path.unlink(missing_ok=True)
        raise
    return destination
