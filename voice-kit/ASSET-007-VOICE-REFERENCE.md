# ASSET-007 — Voice Reference Status

**Identity:** `ASSET-007`  
**Repository reference:** the encrypted 36.62-second voice recording documented by the existing JARVIS voice records.  
**What it is:** a reference recording only. It is not an ONNX/Piper model, checkpoint, speaker embedding, or trained text-to-speech engine.  
**Current synthesis state:** no ASSET-007-compatible synthesis backend is installed.  
**Permission state:** speaker cloning/training permission has not been independently confirmed.

## Why the Hello Sir sample is not ASSET-007

The runnable example at `python/examples/hello_jarvis.py` uses the separately installed generic Piper Hindi Rohan model. It speaks:

> Hello sir, मैं हूँ Jarvis.

It does **not** reproduce ASSET-007 and must not be labelled as that voice. No alternate voice is silently selected for ASSET-007; callers must use the exact voice ID and the fail-closed provider contract.

## What is needed to build the requested ASSET-007 voice backend

1. The original, unencrypted audio source in a usable format (WAV/FLAC preferred), supplied by an authorized owner.
2. Written confirmation that the speaker has consented to voice cloning/training and to the intended distribution/use.
3. Source provenance and any applicable license/usage restrictions.
4. A separately trained/approved TTS model or speaker-adaptation artifact, with its model card and checksums.

Until those conditions are satisfied, the project can ship the reusable SDK and generic sample harness, but must not claim that the sample uses the ASSET-007 speaker. Do not publish the private unlock key or encrypted source recording in a public repository.
