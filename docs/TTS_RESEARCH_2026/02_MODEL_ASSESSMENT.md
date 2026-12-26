# 02 — Candidate Model Assessment

## Decision status

**IndicF5 is the first candidate for a proof-of-concept, not a final production selection.** Its public model card describes a 0.4B-parameter model, Indian-language coverage including Hindi, training data of approximately 1,417 hours, 24 kHz output, and inference conditioned on reference audio plus its transcript. Verify the current model card, dependencies, access terms and licence before downloading or distributing anything.

### Candidate: AI4Bharat IndicF5

Repository/model card: https://huggingface.co/ai4bharat/IndicF5

Why evaluate it:
- Hindi is within its stated language coverage.
- It accepts reference audio and reference transcript, which makes a first ASSET-007 conditioning test plausible.
- It is a pretrained base, avoiding the cost of training a general Hindi TTS model from random initialization.

Unknowns to test:
- How well the actual ASSET-007 reference works with this model.
- Whether the output resembles the target speaker consistently across short and long text.
- Whether the Hindi pronunciation and code-switching meet the project's bar.
- Whether dependencies, model weights and inference operators can be packaged for the target Android device.
- Whether the applicable model, dataset and voice permissions allow the intended use and redistribution.

The model card's stated licence does not automatically grant rights to a user's reference voice or every upstream dataset. Check all relevant terms independently.

### Candidate: Indic-Speak

Model card: https://huggingface.co/bodhan-ai/indic-speak

Do not select it as the ASSET-007 cloning path unless its current documentation demonstrates the required speaker-conditioning capability. Prior review notes indicate it is not a voice-cloning model; re-check the current model card before relying on that conclusion.

### Candidate: Piper

Piper can be useful as a lightweight offline TTS runtime for supported voices. However, a generic prebuilt Hindi Piper voice is not ASSET-007. It must never be used as an automatic fallback or presented as the requested target voice. Also verify the maintenance status, voice/model licences and Android integration path of the exact Piper distribution being considered.

### Candidate: XTTS / F5-TTS / other zero-shot systems

These may be useful comparison candidates, but language support, reference-audio requirements, licence, model size, dependency compatibility and offline/mobile performance differ by version. Do not infer that a model supports Hindi simply because it supports multilingual speech, or that a short sample guarantees high speaker similarity.

## Recommended selection protocol

1. Freeze a small, licensed Hindi evaluation set.
2. Verify the ASSET-007 reference file and exact transcript.
3. Run the candidate strictly offline on a development computer.
4. Generate identical test sentences with consistent settings.
5. Conduct blind listening for intelligibility, naturalness and speaker similarity.
6. Measure latency, memory, audio duration and failure rate.
7. Only then decide whether to retain IndicF5, compare another model, or attempt adaptation.

## Why not train a full model from scratch first?

A general Hindi TTS model needs broad and well-aligned speech/text coverage. Training from random initialization is substantially more expensive than conditioning or adapting a pretrained model. The recommended path is pretrained baseline → reference test → targeted adaptation → mobile optimization. Custom base-model training is a later research option, not the first milestone.
