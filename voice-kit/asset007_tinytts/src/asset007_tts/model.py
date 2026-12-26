"""Clean-room compact phoneme-to-speech model for JARVIS ASSET-007.

Phoneme encoder -> duration predictor -> length regulator -> 100-band
acoustic predictor -> noise-conditioned ConvNeXt/iSTFT decoder.
All student weights are randomly initialized; no upstream weights/code load.
"""
from __future__ import annotations

from dataclasses import asdict, dataclass
from typing import Any

import torch
from torch import Tensor, nn
from torch.nn import functional as F


@dataclass(frozen=True)
class ModelConfig:
    vocab_size: int = 256
    hidden_size: int = 64
    encoder_depth: int = 3
    acoustic_depth: int = 4
    decoder_depth: int = 4
    mel_bins: int = 100
    sample_rate: int = 24_000
    n_fft: int = 512
    hop_length: int = 120
    max_frames_per_phone: int = 80
    max_total_frames: int = 12_000
    padding_id: int = 0

    def validate(self) -> None:
        if self.vocab_size < 2 or self.hidden_size < 16:
            raise ValueError("invalid vocabulary or hidden size")
        if min(self.encoder_depth, self.acoustic_depth, self.decoder_depth) < 1:
            raise ValueError("all model depths must be positive")
        if self.mel_bins < 16 or self.sample_rate != 24_000:
            raise ValueError("v0.1 requires 24 kHz audio and at least 16 mel bands")
        if self.n_fft < 256 or self.hop_length < 1 or self.hop_length >= self.n_fft:
            raise ValueError("invalid STFT configuration")
        if self.padding_id != 0:
            raise ValueError("padding_id is fixed to 0 in v0.1")

    def to_dict(self) -> dict[str, Any]:
        return asdict(self)


class ConvNeXt1dBlock(nn.Module):
    def __init__(self, channels: int, expansion: int = 2) -> None:
        super().__init__()
        self.depthwise = nn.Conv1d(channels, channels, 7, padding=3, groups=channels)
        self.norm = nn.LayerNorm(channels)
        self.expand = nn.Linear(channels, channels * expansion)
        self.project = nn.Linear(channels * expansion, channels)
        self.scale = nn.Parameter(torch.full((channels,), 1e-2))

    def forward(self, x: Tensor) -> Tensor:
        residual = x
        x = self.depthwise(x.transpose(1, 2)).transpose(1, 2)
        x = self.norm(x)
        return residual + self.project(F.gelu(self.expand(x))) * self.scale


class PhoneEncoder(nn.Module):
    def __init__(self, config: ModelConfig) -> None:
        super().__init__()
        self.embedding = nn.Embedding(config.vocab_size, config.hidden_size,
                                      padding_idx=config.padding_id)
        self.blocks = nn.ModuleList(
            ConvNeXt1dBlock(config.hidden_size) for _ in range(config.encoder_depth)
        )
        self.norm = nn.LayerNorm(config.hidden_size)

    def forward(self, phone_ids: Tensor) -> Tensor:
        x = self.embedding(phone_ids)
        for block in self.blocks:
            x = block(x)
        return self.norm(x)


class DurationPredictor(nn.Module):
    def __init__(self, hidden_size: int) -> None:
        super().__init__()
        self.blocks = nn.ModuleList(
            [ConvNeXt1dBlock(hidden_size), ConvNeXt1dBlock(hidden_size)]
        )
        self.output = nn.Linear(hidden_size, 1)

    def forward(self, encoded: Tensor, phone_mask: Tensor) -> Tensor:
        x = encoded
        for block in self.blocks:
            x = block(x)
        return F.softplus(self.output(x).squeeze(-1)).masked_fill(~phone_mask, 0.0)


def durations_from_log_prediction(log_duration: Tensor, phone_mask: Tensor,
                                  max_frames_per_phone: int) -> Tensor:
    frames = torch.expm1(log_duration).round().long().clamp(
        min=1, max=max_frames_per_phone
    )
    return frames.masked_fill(~phone_mask, 0)


class LengthRegulator(nn.Module):
    def __init__(self, max_total_frames: int) -> None:
        super().__init__()
        self.max_total_frames = max_total_frames

    def forward(self, states: Tensor, durations: Tensor) -> tuple[Tensor, Tensor]:
        if states.ndim != 3 or durations.ndim != 2 or states.shape[:2] != durations.shape:
            raise ValueError("states [B,T,H] and durations [B,T] must align")
        if torch.any(durations < 0):
            raise ValueError("durations cannot be negative")
        rows, lengths = [], []
        for index in range(states.shape[0]):
            row = torch.repeat_interleave(states[index], durations[index], dim=0)
            count = int(row.shape[0])
            if count < 1 or count > self.max_total_frames:
                raise ValueError("expanded frame count is outside the allowed range")
            rows.append(row)
            lengths.append(count)
        maximum = max(lengths)
        padded = [F.pad(row, (0, 0, 0, maximum - row.shape[0])) for row in rows]
        return torch.stack(padded), torch.tensor(lengths, device=states.device)


class AcousticPredictor(nn.Module):
    def __init__(self, hidden: int, mel_bins: int, depth: int) -> None:
        super().__init__()
        self.blocks = nn.ModuleList(ConvNeXt1dBlock(hidden) for _ in range(depth))
        self.norm = nn.LayerNorm(hidden)
        self.mel_head = nn.Linear(hidden, mel_bins)
        self.prosody_head = nn.Linear(hidden, 3)  # log-F0, voiced, noise

    def forward(self, frames: Tensor) -> tuple[Tensor, Tensor]:
        x = frames
        for block in self.blocks:
            x = block(x)
        x = self.norm(x)
        return self.mel_head(x), self.prosody_head(x)


class NoiseConditionedISTFTDecoder(nn.Module):
    def __init__(self, config: ModelConfig) -> None:
        super().__init__()
        self.config = config
        self.input_projection = nn.Linear(config.mel_bins + 4, config.hidden_size)
        self.blocks = nn.ModuleList(
            ConvNeXt1dBlock(config.hidden_size) for _ in range(config.decoder_depth)
        )
        self.norm = nn.LayerNorm(config.hidden_size)
        bins = config.n_fft // 2 + 1
        self.magnitude_head = nn.Linear(config.hidden_size, bins)
        self.phase_delta_head = nn.Linear(config.hidden_size, bins)

    def forward(self, mel: Tensor, prosody: Tensor) -> Tensor:
        if mel.ndim != 3 or prosody.shape[:2] != mel.shape[:2]:
            raise ValueError("mel and prosody tensors must share [B,frames]")
        log_f0 = prosody[..., 0:1].clamp(-8.0, 8.0)
        voiced = torch.sigmoid(prosody[..., 1:2])
        noise_gate = torch.sigmoid(prosody[..., 2:3])
        excitation = torch.randn_like(noise_gate) * noise_gate
        x = torch.cat((mel, log_f0, voiced, noise_gate, excitation), dim=-1)
        x = self.input_projection(x)
        for block in self.blocks:
            x = block(x)
        x = self.norm(x)
        magnitude = F.softplus(self.magnitude_head(x)) + 1e-5
        delta = torch.tanh(self.phase_delta_head(x)) * 0.05
        freq = torch.arange(self.config.n_fft // 2 + 1, device=x.device, dtype=x.dtype)
        advance = (2.0 * torch.pi * freq * self.config.hop_length) / self.config.n_fft
        phase = torch.cumsum(delta + advance.view(1, 1, -1), dim=1)
        spectrum = torch.polar(magnitude.transpose(1, 2), phase.transpose(1, 2))
        window = torch.hann_window(self.config.n_fft, device=x.device, dtype=x.dtype)
        return torch.istft(
            spectrum, n_fft=self.config.n_fft, hop_length=self.config.hop_length,
            win_length=self.config.n_fft, window=window, center=True,
            length=int(mel.shape[1]) * self.config.hop_length,
        )


class Asset007TinyTTS(nn.Module):
    voice_asset_id = "ASSET-007"
    architecture_id = "JARVIS-ASSET007-SANO-STYLE-100MEL-ISTFT-v0.1"

    def __init__(self, config: ModelConfig | None = None) -> None:
        super().__init__()
        self.config = config or ModelConfig()
        self.config.validate()
        self.phone_encoder = PhoneEncoder(self.config)
        self.duration_predictor = DurationPredictor(self.config.hidden_size)
        self.length_regulator = LengthRegulator(self.config.max_total_frames)
        self.acoustic_predictor = AcousticPredictor(
            self.config.hidden_size, self.config.mel_bins, self.config.acoustic_depth
        )
        self.decoder = NoiseConditionedISTFTDecoder(self.config)

    def forward(self, phone_ids: Tensor, durations: Tensor | None = None) -> dict[str, Tensor]:
        if phone_ids.ndim != 2 or phone_ids.dtype not in (torch.int32, torch.int64):
            raise ValueError("phone_ids must be an integer tensor shaped [B,T]")
        mask = phone_ids.ne(self.config.padding_id)
        if not torch.all(mask.any(dim=1)):
            raise ValueError("empty phoneme sequence is not valid speech input")
        encoded = self.phone_encoder(phone_ids)
        predicted = self.duration_predictor(encoded, mask)
        if durations is None:
            frame_durations = durations_from_log_prediction(
                predicted, mask, self.config.max_frames_per_phone
            )
        else:
            if durations.shape != phone_ids.shape:
                raise ValueError("durations must match phone_ids shape")
            frame_durations = durations.to(device=phone_ids.device, dtype=torch.long)
            frame_durations = frame_durations.masked_fill(~mask, 0)
        expanded, frame_lengths = self.length_regulator(encoded, frame_durations)
        mel, prosody = self.acoustic_predictor(expanded)
        audio = self.decoder(mel, prosody)
        return {"waveform": audio, "mel": mel, "prosody": prosody,
                "predicted_log_duration": predicted, "durations": frame_durations,
                "frame_lengths": frame_lengths}

    def parameter_count(self) -> int:
        return sum(parameter.numel() for parameter in self.parameters())
