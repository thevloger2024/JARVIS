"""Generate a JARVIS greeting with the selected local ASSET-007 reference voice."""
from __future__ import annotations

import argparse
from pathlib import Path

from jarvis_voice import (
    DEFAULT_VOICE_ASSET_ID,
    IndicF5Backend,
    VoiceKit,
    VoiceRequest,
)


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--model-dir", required=True, help="Local ai4bharat/IndicF5 model directory")
    parser.add_argument("--reference-audio", required=True, help="Private 24 kHz mono reference WAV")
    parser.add_argument("--reference-transcript", required=True,
                        help="Exact words spoken in the reference WAV (not the output text)")
    parser.add_argument("--output", default="examples/hello_jarvis_asset007.wav")
    parser.add_argument("--text", default="हेलो सर, मैं हूँ जार्विस।")
    parser.add_argument("--device", choices=("cpu", "cuda"), default="cpu")
    parser.add_argument("--confirm-speaker-permission", action="store_true",
                        help="Confirm the recorded speaker explicitly authorised this voice clone and use")
    parser.add_argument("--confirm-model-terms", action="store_true",
                        help="Confirm you reviewed/accepted the official IndicF5 model terms")
    args = parser.parse_args()

    backend = IndicF5Backend(
        model_dir=args.model_dir,
        reference_audio_path=args.reference_audio,
        reference_text=args.reference_transcript,
        voice_asset_id=DEFAULT_VOICE_ASSET_ID,
        speaker_permission_verified=args.confirm_speaker_permission,
        model_license_accepted=args.confirm_model_terms,
        device=args.device,
    )
    voice = VoiceKit(backend, voice_asset_id=DEFAULT_VOICE_ASSET_ID)
    status = voice.status()
    if not status.ready:
        raise SystemExit("JARVIS voice is blocked: " + status.message)

    audio = voice.synthesize(VoiceRequest(args.text, language="hi-IN"))
    output = Path(args.output).expanduser()
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_bytes(audio.data)
    print(f"Saved {output} using voice identity {DEFAULT_VOICE_ASSET_ID}.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
