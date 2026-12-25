#!/usr/bin/env python3
"""Generate the MARK 37 hello sample with an explicitly installed local voice.

Example:
  python examples/hello_jarvis.py \
    --model models/hi_IN-rohan-medium/hi_IN-rohan-medium.onnx \
    --output examples/hello_jarvis.wav

This uses the generic Hindi Piper voice configured by the operator. It is NOT
an ASSET-007 voice clone or a recording of the voice reference in the repo.
"""
from __future__ import annotations
import argparse
from pathlib import Path
from jarvis_voice import PiperCliBackend, VoiceKit, VoiceRequest, VoiceUnavailableError

SAMPLE_TEXT = "Hello sir, मैं हूँ Jarvis."


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--model", required=True, help="Path to local Piper Hindi ONNX model")
    parser.add_argument("--executable", default="piper", help="Piper CLI executable")
    parser.add_argument("--output", default="examples/hello_jarvis.wav", help="Output WAV path")
    parser.add_argument(
        "--confirm-model-rights", action="store_true",
        help="Confirm you reviewed the model card/license and have rights for this use",
    )
    args = parser.parse_args()
    if not args.confirm_model_rights:
        parser.error("review model provenance/license, then pass --confirm-model-rights")

    voice_id = "PIPER-HI-IN-ROHAN-MEDIUM"
    backend = PiperCliBackend(
        executable=args.executable,
        model_path=args.model,
        model_language="hi-IN",
        voice_asset_id=voice_id,
        rights_verified=True,
    )
    kit = VoiceKit(backend, voice_asset_id=voice_id)
    status = kit.status()
    if not status.ready:
        raise VoiceUnavailableError(status.message)
    audio = kit.synthesize(VoiceRequest(SAMPLE_TEXT, language="hi-IN"))
    output = Path(args.output).expanduser()
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_bytes(audio.data)
    print(f"Saved {output.resolve()} ({len(audio.data)} bytes, {audio.sample_rate_hz} Hz)")
    print(f"Sample text: {SAMPLE_TEXT}")
    print("Voice identity: generic Piper Hindi Rohan; not ASSET-007.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
