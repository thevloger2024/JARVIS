# MARK 37 — Reusable AI Voice Kit

A provider-neutral SDK layer that lets AI apps turn generated text into speech through an injected local voice backend.

## Included
- Language-neutral provider contract: [PROVIDER_CONTRACT.md](PROVIDER_CONTRACT.md)
- Python SDK under `python/jarvis_voice/`
- Offline Piper CLI adapter
- Explicit Hindi Piper Rohan model installer (model weights stay outside Git)
- Runnable “Hello sir” sample generator
- Python contract and Piper adapter tests
- Kotlin/Android facade: `app/src/main/java/com/example/voice/sdk/ReusableVoiceKit.kt`

## Install the Hindi voice model

The starter model is Piper `hi_IN-rohan-medium`. The installer downloads the ONNX model, matching JSON config and MODEL_CARD to local storage and verifies their published sizes/MD5 values. Model weights are not stored in Git.

```bash
cd voice-kit/python
python scripts/install_hindi_rohan_model.py --output models/hi_IN-rohan-medium
```

Review the downloaded MODEL_CARD and the linked IndicTTS dataset license before product use or enabling the rights gate. The installer does not grant additional rights. Do not set `rights_verified=True` until the applicable terms and intended use have been reviewed.

## Generate the “Hello sir” sample

Install Piper separately, install the Hindi model above, then run:

```bash
cd voice-kit/python
python examples/hello_jarvis.py \
  --model models/hi_IN-rohan-medium/hi_IN-rohan-medium.onnx \
  --output examples/hello_jarvis.wav \
  --confirm-model-rights
```

The example generates `examples/hello_jarvis.wav` with this line:

> Hello sir, मैं हूँ Jarvis.

The WAV is generated locally when the example runs; it is not pre-committed because the runtime/model must first be installed and its license reviewed. **This sample uses generic Piper Rohan. It is not the ASSET-007 reference voice.**

## Python integration

```python
from jarvis_voice import PiperCliBackend, VoiceKit, VoiceRequest

voice_id = "PIPER-HI-IN-ROHAN-MEDIUM"
backend = PiperCliBackend(
    executable="piper",
    model_path="models/hi_IN-rohan-medium/hi_IN-rohan-medium.onnx",
    model_language="hi-IN",
    voice_asset_id=voice_id,
    rights_verified=True,  # only after documented license/rights review
)
voice = VoiceKit(backend, voice_asset_id=voice_id)
audio = voice.synthesize(VoiceRequest(
    "Hello sir, मैं हूँ Jarvis.", language="hi-IN"
))
# Play audio.data as audio/wav in the host application's audio player.
```

Use a separate backend for a custom `en-IN` model; this repository does not provide one. `auto` selects Hindi for Devanagari text and Indian English otherwise. `hinglish` routes to the configured model language; it does not translate text. Pitch adjustment is unsupported. The adapter does not download models during synthesis or call a hosted service.

Run tests: `cd voice-kit/python && python -m unittest discover -s tests -v`.

## Kotlin

The Python Piper adapter is not an Android runtime. Android needs a separately packaged and verified native/local Piper runtime adapter.

## ASSET-007 limitation

ASSET-007 is a 36.62-second encrypted reference recording, not a trained TTS model. The actual ASSET-007 synthesis backend is not installed, and cloning/training permission has not been independently confirmed. The generic Piper backend does not reproduce ASSET-007 or claim the same speaker identity. The encrypted reference/key are not included in public Git. No system/cloud/alternate fallback is allowed. See [ASSET-007 voice reference status](ASSET-007-VOICE-REFERENCE.md).
