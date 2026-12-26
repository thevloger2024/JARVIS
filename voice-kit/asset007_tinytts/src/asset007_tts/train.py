"""Minimal CPU-first scratch-training CLI; real data and alignment are required."""
from __future__ import annotations
import argparse
import json
import random
from pathlib import Path

import torch
from torch import Tensor
from .data import Asset007ManifestDataset
from .losses import duration_loss, multi_resolution_stft_loss
from .model import Asset007TinyTTS, ModelConfig


def train(manifest: Path, output_dir: Path, steps: int = 1000,
          learning_rate: float = 2e-4, seed: int = 7, device_name: str = "cpu",
          vocab_size: int = 256) -> Path:
    if steps < 1:
        raise ValueError("steps must be positive")
    if device_name != "cpu" and not (device_name == "cuda" and torch.cuda.is_available()):
        raise RuntimeError(f"requested training device is unavailable: {device_name}")
    random.seed(seed)
    torch.manual_seed(seed)
    device = torch.device(device_name)
    dataset = Asset007ManifestDataset(manifest, split="train", verify_hashes=True)
    if len(dataset) < 32:
        raise ValueError("at least 32 ASSET-007 rows are required for a smoke run")
    model = Asset007TinyTTS(ModelConfig(vocab_size=vocab_size)).to(device)
    optimizer = torch.optim.AdamW(model.parameters(), lr=learning_rate, weight_decay=1e-4)
    model.train()
    for step in range(1, steps + 1):
        item = dataset[random.randrange(len(dataset))]
        phones = item["phone_ids"].unsqueeze(0).to(device)
        durations: Tensor = item["durations"].unsqueeze(0).to(device)
        target = item["waveform"].unsqueeze(0).to(device)
        optimizer.zero_grad(set_to_none=True)
        result = model(phones, durations=durations)
        length = min(result["waveform"].shape[-1], target.shape[-1])
        d_loss = duration_loss(result["predicted_log_duration"], durations)
        s_loss = multi_resolution_stft_loss(
            result["waveform"][..., :length], target[..., :length]
        )
        loss = d_loss + s_loss
        if not torch.isfinite(loss):
            raise FloatingPointError(f"non-finite loss at step {step}")
        loss.backward()
        torch.nn.utils.clip_grad_norm_(model.parameters(), 1.0)
        optimizer.step()
        if step == 1 or step % 100 == 0 or step == steps:
            print(f"step={step}/{steps} loss={loss.item():.5f} duration={d_loss.item():.5f} stft={s_loss.item():.5f}")
    output_dir.mkdir(parents=True, exist_ok=True)
    checkpoint = output_dir / "asset007_tinytts_scratch.pt"
    torch.save({
        "architecture_id": model.architecture_id,
        "voice_asset_id": model.voice_asset_id,
        "config": model.config.to_dict(),
        "state_dict": model.state_dict(),
        "training": {"steps": steps, "seed": seed, "device": device_name,
                     "initialization": "random_scratch", "manifest_rows": len(dataset),
                     "validation_status": "NOT_EVALUATED"},
    }, checkpoint)
    return checkpoint


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--manifest", type=Path, required=True)
    parser.add_argument("--output-dir", type=Path, required=True)
    parser.add_argument("--steps", type=int, default=1000)
    parser.add_argument("--learning-rate", type=float, default=2e-4)
    parser.add_argument("--seed", type=int, default=7)
    parser.add_argument("--device", choices=("cpu", "cuda"), default="cpu")
    parser.add_argument("--vocab-size", type=int, default=256)
    args = parser.parse_args()
    result = train(args.manifest, args.output_dir, args.steps, args.learning_rate,
                   args.seed, args.device, args.vocab_size)
    print(json.dumps({"checkpoint": str(result), "status": "TRAINING_RUN_COMPLETED_NOT_QUALITY_VERIFIED"}, indent=2))


if __name__ == "__main__":
    main()
