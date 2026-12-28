# MARK 37 — JARVIS Offline Training Pack (Google Colab / Kaggle)

**Purpose:** Train JARVIS's **own local LLM (`Qwen3-0.6B` LoRA → GGUF `Q4_0`)** and your private **`ASSET-007` custom voice (`voice-kit/asset007_tinytts/`)** on **Google Colab (free T4 GPU)** or **Kaggle**, while keeping the Android app **100% offline-only** and keeping **zero private data, secrets, or model weights inside Git**.

## Folder Layout
- `training/llm/owner_profile.sample.json` — Template for your private preferences (copy to Google Drive / local disk as `owner_profile.private.json`; **never commit it to Git**).
- `training/llm/prepare_dataset.py` — Validates and builds ChatML JSONL training records (Hindi, English, Hinglish, `<tool_call>` JSON proposals, coding tutor, honest offline refusals) with secret-leak checks.
- `training/llm/export_manifest.py` — Computes exact byte size and SHA-256 of any exported `.gguf` model and produces a `LocalModelManifest` JSON ready to import into JARVIS via SD card / local storage.
- `training/llm/jarvis_persona_sft_colab.ipynb` — End-to-end Colab / Kaggle notebook for QLoRA/LoRA fine-tuning `Qwen/Qwen3-0.6B` (`Apache-2.0`) and exporting `GGUF Q4_0`.
- `training/voice/asset007_tinytts_colab.ipynb` — Colab / Kaggle runner for `voice-kit/asset007_tinytts/` (strictly keeps private recordings outside Git).
- `training/datasets/SCHEMA_AND_SOURCES.md` — JSONL schema and open-license dataset guidance.
- `training/tests/test_training_tools.py` — Local Python unit tests verifying dataset prep, secret blocking, and manifest SHA-256 export.

## हिंदी में आसान निर्देश (Quick Steps)
1. Google Colab या Kaggle में GPU (T4) ऑन करें।
2. `training/llm/owner_profile.sample.json` की कॉपी अपने निजी Google Drive में `owner_profile.private.json` नाम से रखें और अपनी पसंद भरें (इसे कभी GitHub पर पुश न करें)।
3. `training/llm/jarvis_persona_sft_colab.ipynb` चलाएँ — यह लोरा ट्रेनिंग करके `jarvis-qwen3-0.6b-q4_0.gguf` और उसका `jarvis-model-manifest.json` बनाएगा।
4. दोनों फ़ाइलें अपने फ़ोन / SD card पर कॉपी करें और JARVIS के **Models** सेक्शन से SHA-256 verification के साथ इम्पोर्ट करें।
5. कस्टम आवाज़ के लिए `training/voice/asset007_tinytts_colab.ipynb` तभी चलाएँ जब आपके पास अपने निजी `ASSET-007` ऑडियो सैम्पल और सटीक ट्रांसक्रिप्ट तैयार हों।

## Hard Safety Rules
- Never auto-scrape private personal data from the internet.
- Never commit `.gguf`, `.safetensors`, `.pt`, `.wav`, `owner_profile.private.json`, API keys, or tokens into Git.
- Every exported model must include license notes, exact byte length, and SHA-256 digest.
