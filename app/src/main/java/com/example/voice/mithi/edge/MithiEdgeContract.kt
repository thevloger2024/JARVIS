package com.example.voice.mithi.edge

import com.example.voice.mithi.MithiProsodyPreset
import com.example.voice.mithi.UnpackedBinarySpec
import com.example.voice.mithi.VerifiedAssetEntry
import kotlinx.serialization.Serializable

/**
 * Selectable offline neural TTS engine inside MARK 37 JARVIS.
 * At most ONE engine's ONNX sessions are loaded into RAM at a time.
 * Neither engine substitutes or modifies the owner's private `ASSET-007` slot.
 */
enum class MithiVoiceEngine(
    val id: String,
    val displayName: String,
    val shortLabel: String,
    val summary: String
) {
    TINY(
        id = "tiny",
        displayName = "Mithi Tiny v1 (13.2M · Fast)",
        shortLabel = "Tiny (13M)",
        summary = "Ultra-light 2-voice engine (Satvik M · Charvi F), lowest RAM & fastest latency."
    ),
    EDGE(
        id = "edge",
        displayName = "Mithi v1 Edge (47.6M · 10 Voices)",
        shortLabel = "Edge (47.6M)",
        summary = "Higher-naturalness IndicBERT-backed engine with 10 voices (5 Female + 5 Male) for Hindi & English."
    );

    companion object {
        fun fromId(id: String?): MithiVoiceEngine =
            entries.firstOrNull { it.id.equals(id?.trim(), ignoreCase = true) } ?: TINY
    }
}

/**
 * All 10 Apache-2.0 speakers bundled in `Oomni/mithi-v1-edge` (`7daa0316`).
 * Every voice speaks Hindi, English, and Hinglish at 24 kHz mono.
 */
enum class MithiEdgeSpeaker(
    val id: String,
    val displayName: String,
    val genderLabel: String,
    val voiceAssetId: String,
    val summary: String
) {
    AHANA("ahana", "Ahana", "Female", "MITHI-EDGE-AHANA", "Warm expressive female voice (47.6M Edge · Hindi/EN/Hinglish)"),
    VAIDEHI("vaidehi", "Vaidehi", "Female", "MITHI-EDGE-VAIDEHI", "Clear articulate female voice (47.6M Edge · Hindi/EN/Hinglish)"),
    MALINI("malini", "Malini", "Female", "MITHI-EDGE-MALINI", "Calm balanced female voice (47.6M Edge · Hindi/EN/Hinglish)"),
    JAHNAVI("jahnavi", "Jahnavi", "Female", "MITHI-EDGE-JAHNAVI", "Bright conversational female voice (47.6M Edge · Hindi/EN/Hinglish)"),
    CHARVI("charvi", "Charvi", "Female", "MITHI-EDGE-CHARVI", "Natural female voice (47.6M Edge · Hindi/EN/Hinglish)"),
    SATVIK("satvik", "Satvik", "Male", "MITHI-EDGE-SATVIK", "Balanced male voice (47.6M Edge · Hindi/EN/Hinglish)"),
    ANIRBAN("anirban", "Anirban", "Male", "MITHI-EDGE-ANIRBAN", "Smooth natural male voice (47.6M Edge · Hindi/EN/Hinglish)"),
    NAKUL("nakul", "Nakul", "Male", "MITHI-EDGE-NAKUL", "Crisp clear male voice (47.6M Edge · Hindi/EN/Hinglish)"),
    VASANT("vasant", "Vasant", "Male", "MITHI-EDGE-VASANT", "Deep steady male voice (47.6M Edge · Hindi/EN/Hinglish)"),
    SIDDHANT("siddhant", "Siddhant", "Male", "MITHI-EDGE-SIDDHANT", "Confident assistant male voice (47.6M Edge · Hindi/EN/Hinglish)");

    companion object {
        fun fromId(id: String?): MithiEdgeSpeaker =
            entries.firstOrNull { it.id.equals(id?.trim(), ignoreCase = true) } ?: AHANA

        fun fromVoiceAssetId(voiceAssetId: String?): MithiEdgeSpeaker? =
            entries.firstOrNull { it.voiceAssetId.equals(voiceAssetId?.trim(), ignoreCase = true) }
    }
}

object MithiEdgeContract {
    const val MODEL_REPO = "Oomni/mithi-v1-edge"
    const val MODEL_REVISION = "7daa03162a35644293950c8db367d9690e9552ee"
    const val DEMO_REPO = "Oomni/mithi-v1-edge-demo"
    const val DEMO_REVISION = "dcdf741ae787846167245e7b6e78cc39735f689f"
    const val LICENSE_ID = "Apache-2.0"

    const val DEFAULT_SPEAKER_NAME = "ahana"
    const val DEFAULT_VOICE_ASSET_ID = "MITHI-EDGE-AHANA"
    const val SAMPLE_RATE_HZ = 24_000
    const val CHANNELS = 1
    const val WORD_DIM = 768
    const val ASSET_BASE_DIR = "voice/mithi-v1-edge"
    const val SHARED_FRONTEND_DIR = "voice/mithi-tiny/frontend"
    const val RUNTIME_ENGINE_LABEL = "ONNX Runtime 1.32.0 (CPU · IndicBERT 47.6M)"

    val SUPPORTED_SPEAKERS: List<MithiEdgeSpeaker> = MithiEdgeSpeaker.entries
    val AUTHORIZED_VOICE_IDS: Set<String> = SUPPORTED_SPEAKERS.map { it.voiceAssetId }.toSet()
}

@Serializable
data class VerifiedMithiEdgeManifest(
    val modelRepository: String,
    val revision: String,
    val demoRepository: String,
    val demoRevision: String,
    val license: String,
    val defaultSpeaker: String,
    val defaultVoiceAssetId: String,
    val sampleRateHz: Int,
    val channels: Int,
    val runtime: String,
    val fallbackAllowed: Boolean = false,
    val unpackedVerification: Map<String, UnpackedBinarySpec> = emptyMap(),
    val assets: List<VerifiedAssetEntry> = emptyList()
)

data class MithiEdgeTelemetry(
    val assetVerified: Boolean = false,
    val loaded: Boolean = false,
    val speaking: Boolean = false,
    val verifiedAssetCount: Int = 0,
    val compressedBundleBytes: Long = 0L,
    val extractedStorageBytes: Long = 0L,
    val activeSpeaker: MithiEdgeSpeaker = MithiEdgeSpeaker.AHANA,
    val activeProsodyPreset: MithiProsodyPreset = MithiProsodyPreset.BALANCED,
    val lastLatencyMs: Long? = null,
    val lastSampleCount: Int? = null,
    val lastLanguageTag: String? = null,
    val statusDetail: String = "Mithi v1 Edge (47.6M · 10 voices) ready to load on demand.",
    val lastError: String? = null
)
