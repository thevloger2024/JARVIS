"""Training losses for the scratch ASSET-007 student."""
from __future__ import annotations
import torch
from torch import Tensor
from torch.nn import functional as F


def duration_loss(predicted_log_duration: Tensor, target_durations: Tensor) -> Tensor:
    if predicted_log_duration.shape != target_durations.shape:
        raise ValueError("duration prediction and target shapes must match")
    mask = target_durations.gt(0)
    if not torch.any(mask):
        raise ValueError("duration loss requires at least one aligned phone")
    target = torch.log1p(target_durations.to(predicted_log_duration.dtype))
    return F.smooth_l1_loss(predicted_log_duration[mask], target[mask])


def multi_resolution_stft_loss(predicted: Tensor, target: Tensor) -> Tensor:
    if predicted.ndim != 2 or target.ndim != 2 or predicted.shape[0] != target.shape[0]:
        raise ValueError("predicted and target audio must be [B,samples]")
    length = min(predicted.shape[-1], target.shape[-1])
    if length < 1024:
        raise ValueError("audio examples must contain at least 1024 samples")
    predicted, target = predicted[..., :length], target[..., :length]
    losses = []
    for n_fft in (256, 512, 1024):
        hop = n_fft // 4
        window = torch.hann_window(n_fft, device=predicted.device, dtype=predicted.dtype)
        p = torch.stft(predicted, n_fft, hop, n_fft, window, center=True,
                       return_complex=True).abs().clamp_min(1e-7)
        t = torch.stft(target, n_fft, hop, n_fft, window, center=True,
                       return_complex=True).abs().clamp_min(1e-7)
        convergence = torch.linalg.vector_norm(t - p) / torch.linalg.vector_norm(t).clamp_min(1e-7)
        losses.append(convergence + F.l1_loss(torch.log(p), torch.log(t)))
    return torch.stack(losses).mean()
