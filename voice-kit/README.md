# MARK 37 — Reusable AI Voice Kit

A provider-neutral SDK layer that lets AI apps turn generated text into speech through an injected local voice backend.

## Included
- Language-neutral provider contract: [PROVIDER_CONTRACT.md](PROVIDER_CONTRACT.md)
- Python SDK under `python/jarvis_voice/`
- Offline Piper CLI adapter (generic voice option; never an ASSET-007 fallback)
- Hindi Piper Rohan model installer and generic sample generator
- Local IndicF5 reference-audio adapter for the selected ASSET-007 voice
- Private ASSET-007 sample generator (the voice WAV itself is not committed)
- Python contract and backend tests
- Kotlin/Android facade: `app/src/main/java/com/example/voice/sdk/ReusableVoiceKit.kt`

## Use the uploaded ASSET-007 reference voice (Hindi)

The `IndicF5Backend` accepts a **local reference WAV plus the exact transcript spoken in that WAV** and generates Hindi speech conditioned on that recording. AI4Bharat documents Hindi support, MIT model licensing, and the need for reference audio plus its transcript. Its model terms explicitly require permission from the recorded speaker before cloning. See the [official IndicF5 model card](https://huggingface.co/ai4bharat/IndicF5).

The user's uploaded recording is intentionally **not committed to Git**. The repository ignores audio files. Keep the converted reference WAV in a private local folder such as `python/private_voice/ASSET-007-reference.wav`.

### Install the local IndicF5 model

The upstream project documents a Python 3.10 environment:

```bash
conda create -n indicf5 python=3.10 -y
conda activate indicf5
pip install git+https://github.com/ai4bharat/IndicF5.git
hf auth login
hf download ai4bharat/IndicF5 --local-dir models/IndicF5
```

Sign in to Hugging Face and accept any repository access conditions before downloading. Review the model card and MIT terms. The backend uses `trust_remote_code=True` and `local_files_only=True`: only run custom model code downloaded from the official AI4Bharat repository, and no model weights are downloaded during synthesis.

### Generate a private JARVIS WAV

The reference transcript must match the words actually spoken in the reference WAV. Run only after the recorded speaker has explicitly authorised this voice clone and intended use, and after reviewing the model terms:

```bash
cd voice-kit/python
python examples/hello_jarvis_indicf5.py \
  --model-dir models/IndicF5 \
  --reference-audio private_voice/ASSET-007-reference.wav \
  --reference-transcript "PASTE THE EXACT WORDS SPOKEN IN THE REFERENCE WAV" \
  --output examples/hello_jarvis_asset007.wav \
  --device cpu \
  --confirm-speaker-permission \
  --confirm-model-terms
```

Use `--device cuda` only when a supported NVIDIA GPU and compatible PyTorch/CUDA runtime are available. Both the reference WAV and generated WAV remain local and are not committed. The backend blocks missing permission, missing transcript/model files, unsupported English-only requests, or unavailable local dependencies. It never falls back to Piper, system TTS, cloud speech, or another speaker.

**Current verification boundary:** the uploaded recording has been converted locally to a 24 kHz mono WAV with no pitch or time changes. The exact spoken transcript and speaker permission have not yet been confirmed. No cloned JARVIS speech has been generated; first model inference, voice-similarity review, and Android/device playback remain untested.

## Install the generic Hindi Piper model (optional)

The starter model is Piper `hi_IN-rohan-medium`. The installer downloads the ONNX model, matching JSON config and MODEL_CARD to local storage and verifies their published sizes/MD5 values. Model weights are not stored in Git.

```bash
cd voice-kit/python
python scripts/install_hindi_rohan_model.py --output models/hi_IN-rohan-medium
```

Review the downloaded MODEL_CARD and the linked IndicTTS dataset license before product use or enabling the rights gate. The installer does not grant additional rights.

The older `python/examples/hello_jarvis.py` sample uses generic Piper Rohan. It is **not** the uploaded ASSET-007 reference voice. Keep it as an optional generic provider only; do not use it as an automatic fallback.

## Run tests

```bash
cd voice-kit/python
python -m unittest discover -s tests -v
```

## Kotlin

The Python adapters are not Android runtimes. Android still needs a separately packaged and verified native/local runtime integration before device playback can be claimed.


## Optional HeyGen multilingual voice provider (not part of offline default)

See [Optional HeyGen Multilingual Voice Module](HEYGEN_OPTIONAL_CLOUD_MODULE.md). This separate Python adapter uses the owner's selected private HeyGen Instant Voice Clone only when both cloud-TTS and external-text opt-in flags are enabled. It does not replace the local-only ASSET-007 provider contract or wire cloud TTS into Android. The caller supplies text already written in the target language; unsupported clone/engine language combinations fail rather than selecting another voice.


## Optional HeyGen multilingual voice provider (not part of offline default)

See [Optional HeyGen Multilingual Voice Module](HEYGEN_OPTIONAL_CLOUD_MODULE.md). This separate Python adapter uses the owner's selected private HeyGen Instant Voice Clone only when both cloud-TTS and external-text opt-in flags are enabled. It does not replace the local-only ASSET-007 provider contract or wire cloud TTS into Android. The caller supplies text already written in the target language; unsupported clone/engine language combinations fail rather than selecting another voice.
