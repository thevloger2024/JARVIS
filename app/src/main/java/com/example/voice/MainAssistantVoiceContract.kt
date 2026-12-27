package com.example.voice

/**
 * Owner-selected voice identity for every default JARVIS Main Assistant response.
 * The recording is a source reference, not a trained or installed TTS model.
 */
object MainAssistantVoiceContract {
    const val REQUIRED_ASSET_ID = "ASSET-007"
    const val DISPLAY_NAME = "Owner-selected Main Assistant Voice"
    const val REFERENCE_ASSET_PATH = "voice/main-assistant/ASSET-007.ogg.enc.b64"
    const val SOURCE_AUDIO_SHA256 = "202d938029197b1f43597c63c20dd8c0d0def9a63a27dff3ff3adfe81b15df50"
    const val SOURCE_AUDIO_BYTES = 87_147L
    const val SOURCE_DURATION_MILLIS = 36_620L
    const val SOURCE_CODEC = "Ogg/Opus"
    const val SOURCE_SAMPLE_RATE_HZ = 48_000
    const val SOURCE_CHANNELS = 1

    const val ACTIVE_VOICE_ASSET_ID = "MITHI-TINY-SATVIK"
    const val ACTIVE_VOICE_SPEAKER = "satvik"
    const val ACTIVE_VOICE_DISPLAY_NAME = "Mithi Tiny v1 (Satvik · Temporary Testing Voice)"
    const val ACTIVE_MODEL_REPOSITORY = "Oomni/mithi-tiny"
    const val ACTIVE_MODEL_REVISION = "b56ed156bbcbd059bc70985542c01c16ed1d06ef"
    const val ACTIVE_VOICE_LICENSE = "Apache-2.0"

    const val SYSTEM_TTS_FALLBACK_ALLOWED = false
    const val CLOUD_TTS_FALLBACK_ALLOWED = false
    const val ALTERNATE_VOICE_FALLBACK_ALLOWED = false
}
