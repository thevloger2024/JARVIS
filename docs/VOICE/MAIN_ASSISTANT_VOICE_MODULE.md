# Main Assistant Voice Module — ASSET-007

**Project:** MARK 37 — JARVIS  
**Owner requirement:** JREQ-079 (new), linked to JREQ-075  
**Required Main Assistant voice identity:** ASSET-007  
**Status:** Existing local IndicF5 reference-audio backend and a Windows desktop test runner are present on a review branch. Model weights, prepared private WAV/transcript, first inference, similarity review and Android voice integration remain pending.

## 1. Non-negotiable selection

The exact recording selected by the owner is the only permitted default Main Assistant voice reference.

- Required backend identity: `ASSET-007`.
- Required speech modes: Hindi, English and Hinglish.
- Android system/default TTS is not an automatic fallback.
- Hosted TTS/inference is prohibited.
- ASSET-008 and ASSET-009 remain separate pending voice slots, not substitutes.
- If ASSET-007 cannot be used, report BLOCKED/UNAVAILABLE. Never silently switch voices.

## 2. Source recording — verified metadata

| Property | Value |
|---|---|
| Original filename | WhatsApp Audio 2026-12-23 at 10.27.04 PM.ogg |
| Format | Ogg/Opus |
| Duration | 36.62 seconds |
| Sample rate | 48,000 Hz |
| Channels | 1 (mono) |
| Bytes | 87,147 |
| SHA-256 | `202d938029197b1f43597c63c20dd8c0d0def9a63a27dff3ff3adfe81b15df50` |

## 3. Android module contract

- `MainAssistantVoiceContract.kt`: immutable ASSET-007 identifier and source integrity metadata.
- `MainAssistantVoiceBackend.kt`: local backend interface. A backend must report `voiceAssetId == ASSET-007`.
- `OwnerVoiceAssetVault.kt`: decrypts an encrypted reference using a separately held owner key, verifies exact bytes/hash, encrypts the app copy under Android Keystore, and exposes a temporary verified reference only during a backend callback.
- `VoiceService.kt`: rejects non-ASSET-007 backends and disables system TTS fallback.

## 4. Private asset delivery and unlock

The repository is public. Therefore:
- Do not commit plaintext audio or the unlock key.
- The encrypted reference is delivered separately as `ASSET-007.ogg.enc.b64`; place it at `app/src/main/assets/voice/main-assistant/ASSET-007.ogg.enc.b64` in the JARVIS working tree before building.
- Keep the matching `JARVIS-ASSET-007-PRIVATE-UNLOCK-KEY.txt` in private owner-controlled storage. Never commit it or paste its contents into issues, PRs, source, build configuration, logs or shared prompts.
- The import UI must require explicit owner action and pass the key in memory to `OwnerVoiceAssetVault.unlockBundledReference`.
- The Android vault verifies AES-256-GCM authentication, source byte count and source SHA-256, then stores the reference encrypted with an installation-scoped Android Keystore AES-256-GCM key under `noBackupFilesDir`.
- The decrypted callback temp file must never be retained, copied, logged or exported; the vault deletes it after the callback.
- Owner may delete the imported reference and Keystore alias through the app's voice-data controls.

Encrypted asset metadata:
- Payload format: `J37V1` + 12-byte nonce + AES-256-GCM ciphertext and 16-byte tag.
- AAD: `MARK37-JARVIS|ASSET-007|MAIN_ASSISTANT_VOICE_REFERENCE|v1`.
- Encrypted payload SHA-256: `c3145b42bfebbae86e8572907ac22c4fd3febb5967dcd6c29012864bcba3dd19`.
- Base64 file SHA-256: `37b086a19ee396c4304ab07bf91b871210ce519103684ebca06c68be69adea5d`.

## 5. Local TTS synthesis acceptance

The recording is a **voice reference**, not a trained text-to-speech model. The first prototype uses the pretrained AI4Bharat IndicF5 model with local reference-audio conditioning. This is inference with a supplied reference, not training a new JARVIS model or fine-tuning a checkpoint. The current desktop backend supports Hindi only; English/Hinglish remain unavailable in this prototype.

Before any cloning/training:
- The owner attested on 2026-12-25 that the recorded speaker explicitly permitted this intended voice use. Keep this recorded as an owner attestation; do not claim independent identity verification.
- Review the official IndicF5 model card and its MIT license/access conditions before downloading or using the model.
- Pin and verify the exact upstream model revision, weight size/hash, Python/runtime dependency closure and redistribution terms before any later model export.
- Do not train or distribute a speaker likeness beyond the attested intended use without the speaker's permission.

A backend must:
- Identify itself as ASSET-007.
- Consume the unlocked local reference/profile.
- Work with network disabled and have no hosted fallback.
- Support Hindi (hi-IN), Indian English (en-IN) and Hinglish/code-switching.
- Pass pronunciation, interruption, lifecycle, memory, thermal and battery tests on the audited target device.
- Stay BLOCKED/UNAVAILABLE until these requirements are actually tested.

## 6. Coding-agent instructions

Read this file before changing voice code. Preserve asset ID, exact source hash, private-key separation, Android Keystore storage and fallback-disabled behavior. Never replace ASSET-007 with a system voice or the two pending Hugging Face voice slots.

Google AI Studio remains ON HOLD for this owner under the existing 18+ eligibility restriction (SRC-053). Do not attempt access or bypass that restriction. This file is a tool-neutral implementation specification, not an access prompt.

## 7. Verified / pending status

- Uploaded source audio inspected: YES.
- AES-256-GCM encrypt/decrypt round-trip and source hash: PASS.
- Private unlock key kept outside repository: YES.
- Android voice-ID contract and backend gate: added on this branch.
- Encrypted media file committed to Git: NO — separate encrypted delivery file supplied; owner must place it at the documented asset path.
- Owner key-import UI: NOT IMPLEMENTED.
- IndicF5 Python backend and desktop demo source: IMPLEMENTED on review branch; model weights and local dependencies: NOT INSTALLED/NOT VERIFIED.
- Fine-tuning/new JARVIS checkpoint: NOT PERFORMED; first reference-conditioned inference: NOT RUN.
- Android compile/lint/unit/device audio tests: NOT RUN.

## Reusable SDK integration

The shared Python/Kotlin Voice Kit and language-neutral provider contract are implemented under `voice-kit/` and documented in [Reusable AI Voice Module](UNIVERSAL_VOICE_MODULE.md). AI applications pass generated response text through this SDK and inject an approved local provider. This keeps model/reasoning code separate from speech synthesis. The SDK does not add a TTS model or bypass the ASSET-007 rights, offline and no-fallback requirements.

## 8. First desktop prototype — ASSET-007 Hindi

- Backend: voice-kit/python/jarvis_voice/backends/indicf5.py.
- Runner: voice-kit/python/examples/hello_jarvis_indicf5.py; Windows setup/download/reference-preparation/run helpers are under voice-kit/python/scripts/.
- Official model: ai4bharat/IndicF5, pinned for this prototype to revision fb652a96e508091045890dae5bb99fe511facbcf. The inspected model repository reports MIT licensing and 1,405,840,389 bytes total storage; model.safetensors is 1,402,789,408 bytes.
- Upstream model instructions require new text, reference audio and the exact transcript spoken in that reference. The desktop demo requires the transcript and explicit permission/model-terms acknowledgements.
- Inference is CPU-first, Hindi-only and offline after the one-time model artifact download. HF_HUB_OFFLINE, TRANSFORMERS_OFFLINE and local_files_only prevent hosted inference fallback.
- Not yet verified: Windows package installation, actual model download on the owner laptop, first generated WAV, reference similarity, speed/RAM measurements, English/Hinglish, Android integration or POCO device playback.


## 9. Scratch ASSET-007 student architecture — 2026-12-26

The owner explicitly requested a new JARVIS-owned TTS student trained from random initialization, using the compact architecture family documented by Ampixa/sanoTTS, with ASSET-007 as the sole speaker identity. The clean-room starter is at [voice-kit/asset007_tinytts](../../voice-kit/asset007_tinytts/README.md).

- Architecture ID: `JARVIS-ASSET007-SANO-STYLE-100MEL-ISTFT-v0.1`.
- Default prototype size: 288,298 trainable parameters (architecture count, not a trained model size).
- Topology: phoneme encoder → duration predictor → length regulator → 100-band mel/prosody acoustic predictor → noise-conditioned ConvNeXt/iSTFT decoder.
- Initialization: all JARVIS student weights random; no other speaker's checkpoints/decoder are imported.
- Data loader: only accepts `speaker_id=ASSET-007`, owner recordings or an ASSET-007-conditioned teacher, checksums, 24 kHz mono PCM16 and phone-duration/audio alignment.
- Model scope: Hindi-only research foundation. Hindi G2P, private training corpus, real training, model export, generated ASSET-007 WAV, voice-similarity listening and Android integration are NOT READY / NOT RUN.

The upstream project also documents a Piper-specific 192-dimension latent route whose decoder is teacher-initialized. JARVIS does not reuse a Piper voice decoder; that would inject another speaker's learned acoustic identity. The chosen 100-band mel/noise-fed decoder family is adapted as a clean-room scratch student. This is not a claim that the source project's Piper decoder recipe is trained from scratch.

The 36.6-second owner reference is not sufficient by itself to train a general-purpose Hindi TTS. Exact reference transcript, varied single-speaker utterances, a versioned JARVIS Hindi G2P/phone set and reliable duration alignments are still required. Speaker permission remains recorded as the owner's attestation dated 2026-12-25, not independent identity verification. No private recording, key, transcript corpus, checkpoint or generated audio is committed.

## 10. Temporary testing default voice — Mithi Tiny v1 (Satvik, 2026-12-26)

By explicit owner instruction for this testing release, **Satvik** (`MITHI-TINY-SATVIK`, catalog slot `VOICE-ACTIVE-001`) from `Oomni/mithi-tiny` @ immutable revision `b56ed156bbcbd059bc70985542c01c16ed1d06ef` (`Apache-2.0`, `24,000 Hz` mono) is wired as the active temporary default voice in `VoiceService.kt` (`MithiTinyVoiceBackend`).

- **Preservation & separation:** `ASSET-007` remains the permanent owner-selected Main Assistant voice reference (`MainAssistantVoiceContract.REQUIRED_ASSET_ID = "ASSET-007"`). All `OwnerVoiceAssetVault`, `Asset007VoiceManager`, encrypted profile metadata, IndicF5 prototype, and scratch `voice-kit/asset007_tinytts/` files remain intact. When callers explicitly request `ASSET-007`, `VoiceService` stays strictly `BLOCKED` unless a true `ASSET-007` backend is bound — Satvik is never mislabeled as or substituted for `ASSET-007`.
- **Android execution stack:** `app/src/main/java/com/example/voice/mithi/` implements lazy model loading, streaming `AudioTrack` / WAV synthesis via `com.microsoft.onnxruntime:onnxruntime-android:1.32.0` CPU, Misaki English G2P (`us_gold.json`, `us_silver.json`, `en_tok.json`, `en_tags.json`, `vocab.json` from `Oomni/mithi-tiny-demo` @ `3638bcfb4a32ba0c0953e0fae7bfbfcb48b8c587`), and an independently authored native Kotlin Hindi/Devanagari + Hinglish G2P (`MithiHindiG2p.kt`, zero GPL `espeak-ng`).
- **Offline & telemetry hardening:** Merged APK omits `INTERNET` and `ACCESS_NETWORK_STATE` and strips `ai.onnxruntime.TelemetryInitializer`. Android OS `TextToSpeech`, cloud TTS, and `ASSET-008`/`ASSET-009` remain rejected.
- **Verification:** `MithiTinyVoiceTest` + Robolectric/JVM `:app:testDebugUnitTest` passed (`35/35 PASS`) with real ORT `1.32.0` CPU inference for English, Hindi, and Hinglish; physical POCO M6 5G audio playback, thermal, and RAM telemetry remain **NOT RUN**.

