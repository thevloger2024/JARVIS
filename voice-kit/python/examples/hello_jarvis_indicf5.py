"""Generate a private Hindi WAV using local IndicF5 and ASSET-007 reference audio.

Model weights must be downloaded before running this script. Speech synthesis
itself is forced offline and loads the model with local_files_only=True.
"""
from __future__ import annotations

import argparse
import os
from pathlib import Path

# Set offline flags before Transformers/Hub can initialize.
os.environ["HF_HUB_OFFLINE"] = "1"
os.environ["TRANSFORMERS_OFFLINE"] = "1"
os.environ["HF_HUB_DISABLE_TELEMETRY"] = "1"

from jarvis_voice import (  # noqa: E402
    DEFAULT_VOICE_ASSET_ID,
    IndicF5Backend,
    VoiceKit,
    VoiceRequest,
)
from jarvis_voice.demo import read_reference_transcript, write_wav_atomically  # noqa: E402


PROJECT_ROOT = Path(__file__).resolve().parents[1]


def build_parser() -> argparse.ArgumentParser:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument(
        "--model-dir",
        type=Path,
        default=PROJECT_ROOT / "models" / "IndicF5",
        help="Previously downloaded local ai4bharat/IndicF5 model directory",
    )
    parser.add_argument(
        "--reference-audio",
        type=Path,
        default=PROJECT_ROOT / "private_voice" / "ASSET-007-reference.wav",
        help="Private 24 kHz mono WAV prepared from the ASSET-007 recording",
    )
    transcript = parser.add_mutually_exclusive_group()
    transcript.add_argument(
        "--reference-transcript",
        help="Exact words spoken in the reference WAV (not the generated output text)",
    )
    transcript.add_argument(
        "--reference-transcript-file",
        type=Path,
        help="Private UTF-8 text file containing the exact reference transcript",
    )
    parser.add_argument(
        "--output",
        type=Path,
        default=PROJECT_ROOT / "output" / "JARVIS-ASSET-007-basic-test.wav",
        help="Local WAV output path; output is never uploaded",
    )
    parser.add_argument(
        "--text",
        default="नमस्ते! मैं जार्विस हूँ। मैं आपकी सहायता के लिए तैयार हूँ।",
        help="New Hindi text to synthesize",
    )
    parser.add_argument("--device", choices=("cpu", "cuda"), default="cpu")
    parser.add_argument(
        "--cpu-threads",
        type=int,
        default=4,
        help="CPU thread limit for this local test (1–16)",
    )
    parser.add_argument(
        "--confirm-speaker-permission",
        action="store_true",
        help="Acknowledge the recorded speaker explicitly permitted this intended voice use",
    )
    parser.add_argument(
        "--confirm-model-terms",
        action="store_true",
        help="Acknowledge you reviewed the official IndicF5 model terms and access conditions",
    )
    return parser


def main(argv: list[str] | None = None) -> int:
    parser = build_parser()
    args = parser.parse_args(argv)

    if not args.confirm_speaker_permission:
        parser.error("ASSET-007 voice use requires --confirm-speaker-permission")
    if not args.confirm_model_terms:
        parser.error("review the official model card, then pass --confirm-model-terms")
    if not 1 <= args.cpu_threads <= 16:
        parser.error("--cpu-threads must be between 1 and 16")
    if not isinstance(args.text, str) or not args.text.strip():
        parser.error("--text must not be empty")

    model_dir = args.model_dir.expanduser().resolve()
    reference_audio = args.reference_audio.expanduser().resolve()
    output_path = args.output.expanduser().resolve()

    if not model_dir.is_dir():
        parser.error(f"local model directory is missing: {model_dir}")
    if not reference_audio.is_file():
        parser.error(
            f"private reference WAV is missing: {reference_audio}. "
            "Prepare it with scripts/prepare_reference_audio.ps1."
        )
    if output_path == reference_audio:
        parser.error("output path must not overwrite the private reference audio")

    try:
        reference_transcript = read_reference_transcript(
            args.reference_transcript,
            args.reference_transcript_file,
        )
    except (OSError, ValueError) as exc:
        parser.error(str(exc))

    try:
        import torch

        torch.set_num_threads(args.cpu_threads)
    except ImportError:
        parser.error("PyTorch is not installed; run scripts/setup_indicf5_windows.ps1")
    except RuntimeError as exc:
        parser.error(f"could not set the CPU thread limit: {exc}")

    backend = IndicF5Backend(
        model_dir=str(model_dir),
        reference_audio_path=str(reference_audio),
        reference_text=reference_transcript,
        voice_asset_id=DEFAULT_VOICE_ASSET_ID,
        speaker_permission_verified=True,
        model_license_accepted=True,
        device=args.device,
    )
    voice = VoiceKit(
        backend,
        voice_asset_id=DEFAULT_VOICE_ASSET_ID,
        max_text_chars=5_000,
        max_audio_bytes=20 * 1024 * 1024,
    )

    try:
        status = voice.status()
        print(f"Voice identity: {status.voice_asset_id}")
        print(f"Offline-only: {status.offline_only}")
        if not status.ready:
            print(f"BLOCKED: {status.message}")
            return 2

        print("Loading local IndicF5 model and generating Hindi speech...")
        audio = voice.synthesize(VoiceRequest(args.text, language="hi-IN"))
        saved_path = write_wav_atomically(output_path, audio.data)
        print(f"SUCCESS: saved {saved_path}")
        print(
            f"Format: {audio.mime_type}; sample rate: {audio.sample_rate_hz} Hz; "
            f"channels: {audio.channels}"
        )
        print("No hosted TTS request was made. Open the WAV locally to listen and compare.")
        return 0
    except Exception as exc:
        print(f"FAILED: {type(exc).__name__}: {exc}")
        return 1
    finally:
        voice.close()


if __name__ == "__main__":
    raise SystemExit(main())
