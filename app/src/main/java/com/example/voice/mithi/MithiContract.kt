package com.example.voice.mithi

import kotlinx.serialization.Serializable

/**
 * Immutable provenance, licensing, and runtime contract for the temporary
 * Mithi Tiny v1 (Satvik) Main Assistant voice. Preserves all ASSET-007
 * artifacts separately without substitution or mislabeling.
 */
enum class MithiSpeakerProfile(
    val id: String,
    val displayName: String,
    val genderLabel: String,
    val voiceAssetId: String,
    val summary: String
) {
    SATVIK(
        id = "satvik",
        displayName = "Satvik",
        genderLabel = "Male",
        voiceAssetId = "MITHI-TINY-SATVIK",
        summary = "Warm balanced male voice (EN · हिंदी · Hinglish)"
    ),
    CHARVI(
        id = "charvi",
        displayName = "Charvi",
        genderLabel = "Female",
        voiceAssetId = "MITHI-TINY-CHARVI",
        summary = "Clear natural female voice bundled inside Oomni/mithi-tiny (0 extra MB)"
    );

    companion object {
        fun fromId(id: String?): MithiSpeakerProfile =
            entries.firstOrNull { it.id.equals(id?.trim(), ignoreCase = true) } ?: SATVIK

        fun fromVoiceAssetId(voiceAssetId: String?): MithiSpeakerProfile? =
            entries.firstOrNull { it.voiceAssetId.equals(voiceAssetId?.trim(), ignoreCase = true) }
    }
}

enum class MithiProsodyPreset(
    val id: String,
    val label: String,
    val writerTemp: Float,
    val description: String
) {
    CRISP(
        id = "CRISP",
        label = "Crisp",
        writerTemp = 0.35f,
        description = "Steadier, more consistent phrasing (lower variation)."
    ),
    BALANCED(
        id = "BALANCED",
        label = "Balanced",
        writerTemp = 0.70f,
        description = "Default Oomni/mithi-tiny intonation balance."
    ),
    EXPRESSIVE(
        id = "EXPRESSIVE",
        label = "Expressive",
        writerTemp = 0.92f,
        description = "More pitch and rhythm variation for conversational replies."
    );

    companion object {
        fun fromId(id: String?): MithiProsodyPreset =
            entries.firstOrNull { it.id.equals(id?.trim(), ignoreCase = true) } ?: BALANCED
    }
}

object MithiContract {
    const val MODEL_REPO = "Oomni/mithi-tiny"
    const val MODEL_REVISION = "b56ed156bbcbd059bc70985542c01c16ed1d06ef"
    const val DEMO_REPO = "Oomni/mithi-tiny-demo"
    const val DEMO_REVISION = "3638bcfb4a32ba0c0953e0fae7bfbfcb48b8c587"
    const val LICENSE_ID = "Apache-2.0"

    const val SPEAKER_NAME = "satvik"
    const val VOICE_ASSET_ID = "MITHI-TINY-SATVIK"
    const val CHARVI_SPEAKER_NAME = "charvi"
    const val CHARVI_VOICE_ASSET_ID = "MITHI-TINY-CHARVI"
    const val DISPLAY_NAME = "Mithi Tiny v1 (Satvik / Charvi · Temporary Testing Voices)"

    val SUPPORTED_SPEAKERS: List<MithiSpeakerProfile> = MithiSpeakerProfile.entries
    val AUTHORIZED_VOICE_IDS: Set<String> = SUPPORTED_SPEAKERS.map { it.voiceAssetId }.toSet()

    const val SAMPLE_RATE_HZ = 24_000
    const val CHANNELS = 1
    const val ASSET_BASE_DIR = "voice/mithi-tiny"
    const val RUNTIME_ENGINE_LABEL = "ONNX Runtime 1.32.0 (CPU · Offline)"

    const val REQUIRED_PREVIEW_SENTENCE =
        "Hello! Main JARVIS hoon. Namaste! Main aapki sahayata ke liye taiyaar hoon."

    const val REQUIRED_PREVIEW_SENTENCE_HINDI =
        "नमस्ते! मैं जार्विस हूँ। आपके सभी सिस्टम ऑफ़लाइन और सुरक्षित चल रहे हैं।"
}

enum class MithiModelLoadState(val label: String) {
    UNLOADED("Not Loaded (Ready on Demand)"),
    LOADING("Verifying & Loading ONNX…"),
    READY("Mithi Tiny Ready"),
    SPEAKING("Synthesizing / Speaking…"),
    ERROR("Verification / Runtime Error")
}

data class MithiEngineTelemetry(
    val loadState: MithiModelLoadState = MithiModelLoadState.UNLOADED,
    val assetVerified: Boolean = false,
    val verifiedAssetCount: Int = 0,
    val compressedBundleBytes: Long = 0L,
    val extractedStorageBytes: Long = 0L,
    val activeSpeaker: String = MithiContract.SPEAKER_NAME,
    val activeVoiceId: String = MithiContract.VOICE_ASSET_ID,
    val activeProsodyPreset: MithiProsodyPreset = MithiProsodyPreset.BALANCED,
    val availableSpeakers: List<MithiSpeakerProfile> = MithiContract.SUPPORTED_SPEAKERS,
    val licenseId: String = MithiContract.LICENSE_ID,
    val runtimeEngine: String = MithiContract.RUNTIME_ENGINE_LABEL,
    val supportedLanguages: List<String> = listOf("en-IN", "hi-IN", "hinglish"),
    val lastLatencyMs: Long? = null,
    val lastSampleCount: Int? = null,
    val lastLanguageTag: String? = null,
    val statusDetail: String = "Assets packaged; ONNX Runtime loads lazily on demand.",
    val lastError: String? = null
)

@Serializable
data class VerifiedAssetEntry(
    val assetPath: String,
    val sizeBytes: Long,
    val sha256: String,
    val uncompressedSha256: String? = null
)

@Serializable
data class UnpackedBinarySpec(
    val sizeBytes: Long,
    val sha256: String
)

@Serializable
data class VerifiedMithiManifest(
    val modelRepository: String,
    val revision: String,
    val demoRepository: String,
    val demoRevision: String,
    val license: String,
    val selectedSpeaker: String,
    val voiceAssetId: String,
    val sampleRateHz: Int,
    val channels: Int,
    val runtime: String,
    val fallbackAllowed: Boolean = false,
    val unpackedVerification: Map<String, UnpackedBinarySpec> = emptyMap(),
    val assets: List<VerifiedAssetEntry> = emptyList()
)
