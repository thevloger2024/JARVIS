#!/usr/bin/env python3
"""Compute SHA-256 and emit a LocalModelManifest JSON ready for JARVIS Android import."""

from __future__ import annotations

import argparse
import hashlib
import json
import pathlib


def sha256_file(path: pathlib.Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as fh:
        for chunk in iter(lambda: fh.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()


def generate_manifest(
    model_path: pathlib.Path,
    out_path: pathlib.Path,
    model_id: str = "JARVIS-CUSTOM-COLAB",
    display_name: str = "JARVIS Persona Qwen3-0.6B (Q4_0)",
    quantization: str = "Q4_0",
    license_id: str = "Apache-2.0 (base) + owner-trained LoRA",
    version: str = "0.1.0",
    tokenizer_id: str = "qwen3",
    chat_template_id: str = "qwen2-chat",
    context_tokens: int = 2048,
    estimated_ram_mb: int = 950,
) -> dict:
    if not model_path.is_file():
        raise FileNotFoundError(f"Model file not found: {model_path}")
    size_bytes = model_path.stat().st_size
    if size_bytes <= 0:
        raise ValueError(f"Model file is empty: {model_path}")
    if model_path.suffix.lower() != ".gguf":
        raise ValueError("Expected a .gguf model artifact.")

    manifest = {
        "modelId": model_id,
        "displayName": display_name,
        "fileName": model_path.name,
        "format": "gguf",
        "license": license_id,
        "version": version,
        "quantization": quantization,
        "tokenizerId": tokenizer_id,
        "chatTemplateId": chat_template_id,
        "sha256": sha256_file(model_path),
        "sizeBytes": size_bytes,
        "estimatedRamMb": estimated_ram_mb,
        "contextTokens": context_tokens,
        "preferredBackend": "CPU",
    }
    out_path.parent.mkdir(parents=True, exist_ok=True)
    out_path.write_text(json.dumps(manifest, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    return manifest


def main() -> None:
    parser = argparse.ArgumentParser(description="Generate JARVIS LocalModelManifest JSON for a GGUF artifact.")
    parser.add_argument("--model", type=pathlib.Path, required=True, help="Path to exported .gguf file")
    parser.add_argument("--out", type=pathlib.Path, required=True, help="Output manifest JSON path")
    parser.add_argument("--model-id", default="JARVIS-CUSTOM-COLAB")
    parser.add_argument("--display-name", default="JARVIS Persona Qwen3-0.6B (Q4_0)")
    parser.add_argument("--quant", default="Q4_0")
    parser.add_argument("--ram-mb", type=int, default=950)
    args = parser.parse_args()
    m = generate_manifest(
        model_path=args.model,
        out_path=args.out,
        model_id=args.model_id,
        display_name=args.display_name,
        quantization=args.quant,
        estimated_ram_mb=args.ram_mb,
    )
    print(f"Wrote manifest for {m['fileName']} ({m['sizeBytes']} bytes, sha256={m['sha256']})")


if __name__ == "__main__":
    main()
