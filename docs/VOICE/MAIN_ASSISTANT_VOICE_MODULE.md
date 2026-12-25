# Main Assistant Voice Module — ASSET-007

**Project:** MARK 37 — JARVIS  
**Owner requirement:** JREQ-079 (new), linked to JREQ-075  
**Required Main Assistant voice identity:** ASSET-007  
**Status:** Voice identity contract and Android backend gate are on this feature branch. The local synthesis model/backend and key-import UI are not yet installed.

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

The recording is a **voice reference**, not a trained text-to-speech model. Actual speech in this voice requires a compatible, reviewed local TTS/voice-conditioning backend. Do not claim voice cloning or speech synthesis is complete merely because the recording is stored.

Before any cloning/training:
- Confirm the speaker's identity and explicit permission for voice cloning/training.
- Verify the runtime/model source, version, model/code licenses, checksum, size, ABI/API, resource fit and redistribution rights.
- Do not train or distribute a speaker likeness without the speaker's permission.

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
- Local ASSET-007 TTS model/backend: NOT INSTALLED.
- Voice cloning/training: NOT PERFORMED.
- Android compile/lint/unit/device audio tests: NOT RUN.

## Reusable SDK integration

The shared Python/Kotlin Voice Kit and language-neutral provider contract are implemented under `voice-kit/` and documented in [Reusable AI Voice Module](UNIVERSAL_VOICE_MODULE.md). AI applications pass generated response text through this SDK and inject an approved local provider. This keeps model/reasoning code separate from speech synthesis. The SDK does not add a TTS model or bypass the ASSET-007 rights, offline and no-fallback requirements.


## External voice clone note — 2026-12-25 (JREQ-082)

The owner later authorized creation of a private HeyGen Instant Voice Clone named **JARVIS Original Female Voice**; the selected clone returned ACTIVE in the HeyGen workspace and an exact-voice sample was generated. This external clone is tracked separately as ASSET-013. It is not a local model, does not change ASSET-007, and is not wired into the Android Main Assistant. The optional HeyGen adapter is disabled by default; no external response text may be transmitted until the route and data sharing are explicitly approved. Never commit the private voice ID, API key, raw recording or generated private audio.


## External voice clone note — 2026-12-25 (JREQ-082)

The owner later authorized creation of a private HeyGen Instant Voice Clone named **JARVIS Original Female Voice**; the selected clone returned ACTIVE in the HeyGen workspace and an exact-voice sample was generated. This external clone is tracked separately as ASSET-013. It is not a local model, does not change ASSET-007, and is not wired into the Android Main Assistant. The optional HeyGen adapter is disabled by default; no external response text may be transmitted until the route and data sharing are explicitly approved. Never commit the private voice ID, API key, raw recording or generated private audio.
