package com.example.voice.mithi

import kotlinx.serialization.Serializable

/**
 * Immutable provenance, licensing, and runtime contract for the temporary
 * Mithi Tiny v1 (Satvik) Main Assistant voice. Preserves all ASSET-007
 * artifacts separately without substitution or mislabeling.
 */
object MithiContract {
    const val MODEL_REPO = "Oomni/mithi-tiny"
    const val MODEL_REVISION = "b56ed156bbcbd059bc70985542c01c16ed1d06ef"
    const val DEMO_REPO = "Oomni/mithi-tiny-demo"
    const val DEMO_REVISION = "3638bcfb4a32ba0c0953e0fae7bfbfcb48b8c587"
    const val LICENSE_ID = "Apache-2.0"

    const val SPEAKER_NAME = "satvik"
    const val VOICE_ASSET_ID = "MITHI-TINY-SATVIK"
    const val DISPLAY_NAME = "Mithi Tiny v1 (Satvik · Temporary Testing Voice)"

    const val SAMPLE_RATE_HZ = 24_000
    const val CHANNELS = 1
    const val ASSET_BASE_DIR = "voice/mithi-tiny"
    const val RUNTIME_ENGINE_LABEL = "ONNX Runtime 1.32.0 (CPU · Offline)"

    const val REQUIRED_PREVIEW_SENTENCE =
        "Hello! Main JARVIS hoon. Namaste! Main aapki sahayata ke liye taiyaar hoon."
}

enum class MithiModelLoadState(val label: String) {
    UNLOADED("Not Loaded (Ready on Demand)"),
    LOADING("Verifying & Loading ONNX…"),
    READY("Mithi Tiny Ready (Satvik)"),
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
