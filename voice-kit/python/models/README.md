# Local IndicF5 model files

The desktop prototype expects official AI4Bharat IndicF5 files in this directory:

    models/IndicF5/config.json
    models/IndicF5/model.py
    models/IndicF5/model.safetensors

Download the pinned upstream revision using scripts/download_indicf5_model.ps1. The model revision inspected on 2026-12-25 is fb652a96e508091045890dae5bb99fe511facbcf. Its model.safetensors file is 1,402,789,408 bytes; full repository storage is 1,405,840,389 bytes.

Model files are intentionally excluded from Git. Review the official model card and any access conditions before downloading:
https://huggingface.co/ai4bharat/IndicF5

This is a pretrained model used for local reference-conditioned inference. Downloading it does not fine-tune or create a new JARVIS checkpoint.
