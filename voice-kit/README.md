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

**Current verification boundary:** the owner attested on 2026-12-25 that permission from the recorded speaker is held for this intended voice use. This is an owner attestation, not independent identity verification. The exact reference transcript, local model download, first inference, voice-similarity listening review, and Android/device playback remain pending. No fine-tuning or new JARVIS checkpoint has been created.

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

## Windows: first local ASSET-007 TTS test

This is the first **Hindi-only desktop prototype**. It uses the existing pretrained AI4Bharat IndicF5 model conditioned on the private ASSET-007 reference WAV. It is not a model trained from scratch, does not fine-tune weights, and does not currently provide English/Hinglish synthesis.

Open a PowerShell terminal in voice-kit/python:

1. Install Python 3.10 x64 alongside your existing Python. The upstream IndicF5 installation guide uses Python 3.10; your Python 3.12 installation is not changed.
2. Run the isolated setup:

       .\scripts\setup_indicf5_windows.ps1

3. Open the official model card at https://huggingface.co/ai4bharat/IndicF5 and accept any access conditions. If model access requires login, run:

       .\.venv-indicf5\Scripts\hf.exe auth login

   Never paste a token into Git or chat.
4. Download the pinned model revision:

       .\scripts\download_indicf5_model.ps1

   The model weight is approximately 1.4 GB and remains outside Git.
5. Put the privately held original recording in a local-only path. If it is OGG/Opus, prepare the reference WAV:

       .\scripts\prepare_reference_audio.ps1 -Source "D:\private\original.ogg"

   This requires a trusted local FFmpeg installation and writes private_voice\ASSET-007-reference.wav as 24 kHz mono PCM.
6. Run the local demo:

       .\scripts\run_asset007_tts.ps1

   The runner asks for the **exact transcript spoken in the reference WAV**, not the new sentence to be synthesized. It writes output\JARVIS-ASSET-007-basic-test.wav.

The model download is a one-time artifact download, not a hosted TTS request. The demo sets Hugging Face/Transformers offline flags and loads the local model with local_files_only=True. After the download, disconnecting the network is a useful inference verification step. No recording, transcript, private key, generated sample, model weights or credentials are stored in Git.

The initial prototype supports Hindi only. English/Hinglish, Android playback, CPU/RAM/latency measurements and voice similarity are not yet verified. Listen to the output and compare it privately with the permitted reference before claiming that it reproduces the selected voice.


## Scratch ASSET-007 student model

A separate clean-room Hindi-first student architecture is under [asset007_tinytts](asset007_tinytts/README.md). It follows the published sanoTTS 100-mel/noise-fed ConvNeXt/iSTFT design family, uses random initialization and enforces ASSET-007-only training rows. It is an untrained research foundation; do not confuse it with the existing IndicF5 reference-conditioned prototype. The 36.6-second reference alone is not a training corpus. No alternate voice fallback is permitted.
