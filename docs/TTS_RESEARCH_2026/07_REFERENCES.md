# 07 — References and Evidence Ledger

**Review date:** 2026-12-26.  
Links below are starting points for verification. Model cards and repositories can change; pin exact revisions and archive the applicable licence/terms at implementation time.

## Primary model and runtime references

1. **AI4Bharat IndicF5 model card** — https://huggingface.co/ai4bharat/IndicF5  
   Used for candidate capability claims: stated parameter scale, languages, training-data summary, reference audio/transcript conditioning and output format. Re-check current model card, licence, access requirements and dependencies.

2. **Bodhan AI Indic-Speak model card** — https://huggingface.co/bodhan-ai/indic-speak  
   Candidate comparison only. Verify current documentation for speaker conditioning before selection.

3. **Piper repository / documentation** — https://github.com/rhasspy/piper  
   Lightweight offline TTS reference. Verify current maintenance status, exact voice model and licence; a generic voice is not ASSET-007.

4. **ONNX Runtime Android documentation** — https://onnxruntime.ai/docs/get-started/with-java.html  
   Runtime integration reference. Exportability and performance of a specific TTS model must be tested; documentation does not prove this model runs on the target phone.

5. **AI4Bharat IndicVoices** — https://ai4bharat.iitm.ac.in/indicvoices  
   Potential source for general Indian-language speech research. Dataset access, licence, language balance and permitted use must be reviewed before training.

## Architecture and research background

6. **WaveNet: A Generative Model for Raw Audio (2016)** — https://arxiv.org/abs/1609.03499  
   Autoregressive raw-waveform generation background.

7. **FastSpeech 2 (2020)** — https://arxiv.org/abs/2006.04558  
   Non-autoregressive TTS and explicit duration/pitch/energy modeling background.

8. **VITS (2021)** — https://arxiv.org/abs/2106.06103  
   End-to-end variational TTS with adversarial learning background.

9. **F5-TTS (2024)** — https://arxiv.org/abs/2410.06885  
   Flow-matching TTS research reference; verify implementation and licence before use.

10. **XTTS-v2 model card** — https://huggingface.co/coqui/XTTS-v2  
    Multilingual reference-conditioning candidate; verify Hindi quality, licence and deployment constraints for the exact version.

## Evidence limitations

- A model card describes a published artifact; it is not an independent benchmark of ASSET-007.
- Reported dataset hours or parameter counts are model-card claims and may change with revisions.
- Public model licence, dataset licence and speaker/voice permission are separate legal questions.
- “Offline capable” means the complete inference dependency chain is locally available and tested with networking disabled.
- This pack contains no claim that any candidate was executed, fine-tuned, converted to ONNX, or run on an Android device during this documentation task.
