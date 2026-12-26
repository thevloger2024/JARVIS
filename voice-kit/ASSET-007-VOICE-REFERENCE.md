# ASSET-007 — Voice Reference Status

**Identity:** `ASSET-007`  
**Candidate reference received:** an unencrypted 36.6135-second WhatsApp OGG recording uploaded in this conversation on December 25, 2026.  
**Local preparation:** converted to a 24 kHz, mono, PCM WAV; pitch and timing were not changed. The prepared WAV is private to the working session and is not committed to Git.  
**Public repository status:** the encrypted Base64 ciphertext is committed at `app/src/main/assets/voice/main-assistant/ASSET-007.ogg.enc.b64`; no plaintext source audio, reference transcript, speaker embedding, cloned model, or unlock key is stored in Git.  
**Synthesis state:** the `IndicF5Backend` implementation has been added on a feature branch. Real inference has not yet been run.  
**Permission state:** explicit permission from the recorded speaker for cloning and intended use has not yet been confirmed.  
**Transcript state:** the exact transcript spoken in the reference WAV is still needed by IndicF5.

## Audio inspection

The uploaded OGG is mono at 48 kHz and approximately 36.61 seconds long. The prepared reference WAV is mono, 24 kHz, with peak level normalized to -1.5 dBFS. No pitch shifting or time stretching was applied. The model reference needs a transcript matching the words actually spoken in that WAV.

## Selected backend

The feature branch adds `IndicF5Backend`, which conditions Hindi synthesis on a local reference WAV plus its exact transcript. The upstream AI4Bharat model card lists Hindi support and MIT licensing, and explicitly requires speaker permission before voice cloning: https://huggingface.co/ai4bharat/IndicF5.

The backend:
- Loads only a previously downloaded local model directory (`local_files_only=True`).
- Requires explicit local flags for speaker permission and model-term acceptance.
- Rejects missing model files, missing reference audio/transcript, unsupported English-only output and non-default pitch/rate.
- Does not use a Piper, system, cloud or other speaker fallback.

## Why the old Hello Sir sample is not ASSET-007

The older `python/examples/hello_jarvis.py` sample uses generic Piper Hindi Rohan. It does **not** reproduce the reference speaker and must not be labelled as ASSET-007. It remains an optional generic sample only.

## Remaining validation

1. Confirm that the recorded speaker has explicitly consented to cloning and to the intended use/distribution.
2. Supply the exact transcript of the uploaded reference WAV. If it contains multiple sentences, identify a clean 3–10 second excerpt and provide the words spoken in that excerpt.
3. Download the model from the official AI4Bharat repository after accepting its access terms.
4. Run local IndicF5 inference and compare the generated sample to the supplied reference.
5. Integrate and validate a native Android/local runtime before claiming device playback.

Do not publish the private reference WAV or any unlock key to the public repository.
