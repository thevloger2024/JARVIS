import torch
from asset007_tts.model import Asset007TinyTTS, ModelConfig


def test_forward_generates_finite_24khz_waveform():
    cfg = ModelConfig(vocab_size=64, hidden_size=32, encoder_depth=1,
                      acoustic_depth=1, decoder_depth=1)
    model = Asset007TinyTTS(cfg)
    phones = torch.tensor([[1, 2, 3, 4, 0]])
    durations = torch.tensor([[4, 3, 5, 2, 0]])
    out = model(phones, durations=durations)
    assert out["waveform"].shape == (1, 14 * cfg.hop_length)
    assert out["mel"].shape == (1, 14, cfg.mel_bins)
    assert torch.isfinite(out["waveform"]).all()


def test_scratch_model_has_gradients_and_fixed_identity():
    torch.manual_seed(11)
    cfg = ModelConfig(vocab_size=32, hidden_size=32, encoder_depth=1,
                      acoustic_depth=1, decoder_depth=1)
    model = Asset007TinyTTS(cfg)
    out = model(torch.tensor([[1, 2, 3, 4]]), durations=torch.tensor([[4, 4, 4, 4]]))
    (out["waveform"].abs().mean() + out["predicted_log_duration"].mean()).backward()
    assert any(p.grad is not None and p.grad.abs().sum() > 0 for p in model.parameters())
    assert model.voice_asset_id == "ASSET-007"
    assert 0 < model.parameter_count() < 1_500_000


def test_predicted_durations_respect_padding_and_cap():
    cfg = ModelConfig(vocab_size=32, hidden_size=32, encoder_depth=1,
                      acoustic_depth=1, decoder_depth=1, max_frames_per_phone=8)
    out = Asset007TinyTTS(cfg)(torch.tensor([[1, 2, 3, 0]]))
    assert out["durations"][0, 3].item() == 0
    assert torch.all(out["durations"][0, :3] >= 1)
    assert torch.all(out["durations"][0, :3] <= 8)
