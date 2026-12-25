# MARK 37 — Reusable AI Voice Kit

A provider-neutral SDK layer that lets AI apps turn generated text into speech through an injected local voice backend.

## Included
- Language-neutral provider contract: [PROVIDER_CONTRACT.md](PROVIDER_CONTRACT.md)
- Python SDK under `python/jarvis_voice/` (Python 3.11+, no runtime dependencies for the SDK)
- Offline Piper CLI adapter with a Hindi starter model; custom en-IN models may be supplied separately if licensed and compatible
- Verified Hindi Piper Rohan medium model installer (model files stay outside Git)
- Python contract and Piper adapter tests under `python/tests/`
- Kotlin/Android facade: `app/src/main/java/com/example/voice/sdk/ReusableVoiceKit.kt`
- Exact voice identity, offline, readiness and speaker/model-rights gates.

## Install the Hindi voice model
The starter model is the official Piper `hi_IN-rohan-medium` voice. Its ONNX file is about 63 MB; the installer downloads the ONNX model, matching JSON config and MODEL_CARD to local storage and checks their published size/MD5 values before installing. Model weights are deliberately not stored in Git.

```bash
cd voice-kit/python
python scripts/install_hindi_rohan_model.py --output models/hi_IN-rohan-medium
```

Review the downloaded MODEL_CARD and the linked IndicTTS dataset license before using the voice in a product or enabling the rights gate. The model repository identifies itself as MIT, but its model card points to a separate IndicTTS dataset license; this installer does not grant additional rights. Do not set `rights_verified=True` until the applicable terms and intended use have been reviewed.

## Use the local Hindi voice
```python
from jarvis_voice import PiperCliBackend, VoiceKit, VoiceRequest

backend = PiperCliBackend(
    executable="piper",
    model_path="models/hi_IN-rohan-medium/hi_IN-rohan-medium.onnx",
    model_language="hi-IN",
    voice_asset_id="PIPER-HI-IN-ROHAN-MEDIUM",
    rights_verified=True,  # only after documented license/rights review
)
voice = VoiceKit(backend, voice_asset_id="PIPER-HI-IN-ROHAN-MEDIUM")
status = voice.status()
if not status.ready:
    raise RuntimeError(status.message)
audio = voice.synthesize(VoiceRequest(
    "नमस्ते! मैं आपका सहायक जार्विस हूँ।", language="hi-IN"
))
# Play audio.data as audio/wav in the host application's audio player.
```

Piper must be installed separately on the host. A custom `en-IN` model may be supplied to a separate backend only if you obtain a compatible model and verify its license; this repository does not provide an Indian-English model. `auto` selects Hindi for Devanagari text and Indian English otherwise; `hinglish` routes to the configured model language and does not translate text. Pitch adjustment is unsupported. The adapter does not download models during synthesis or call a hosted service.

## Generate the Hello Sir sample\n\nAfter installing Piper and the Hindi model above, run:\n\n```bash\ncd voice-kit/python\npython examples/hello_jarvis.py \\\n  --model models/hi_IN-rohan-medium/hi_IN-rohan-medium.onnx \\\n  --output examples/hello_jarvis.wav \\\n  --confirm-model-rights\n```\n\nThis writes `examples/hello_jarvis.wav` locally with the spoken line **“Hello sir, मैं हूँ Jarvis.”** The WAV is generated on the machine that runs the example; it is not pre-committed because the model/runtime must first be installed and its license reviewed. This sample uses generic Piper Rohan, not the ASSET-007 reference voice.\n\nRun tests: `cd voice-kit/python && python -m unittest discover -s tests -v`.

## Kotlin
Implement `VoiceBackend`, inject it into `ReusableVoiceKit`, and call its suspending `synthesize` method from a background coroutine. The Python Piper adapter is not an Android runtime; Android needs a separately packaged and verified native/local Piper runtime adapter.

## ASSET-007 limitation
ASSET-007 is a 36.62-second encrypted reference recording, not a trained TTS model. The actual ASSET-007 synthesis backend is not installed, and cloning/training permission has not been independently confirmed. The new Piper backend is a separate generic Hindi voice; it does not reproduce ASSET-007 or claim the same speaker identity. The encrypted reference/key are not included in public Git. No system/cloud/alternate fallback is allowed.
