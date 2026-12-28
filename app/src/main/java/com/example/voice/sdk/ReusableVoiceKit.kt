package com.example.voice.sdk

/** Reusable facade for AI apps that send generated text to a local voice provider. */
const val DEFAULT_VOICE_ASSET_ID = "ASSET-007"

data class VoiceSynthesisRequest(
    val text: String,
    val languageTag: String = "auto",
    val rate: Float = 1.0f,
    val pitch: Float = 1.0f,
    val outputMimeType: String = "audio/wav",
    val speakerId: String? = null,
    val writerTemp: Float? = null
)
data class VoiceAudio(
    val bytes: ByteArray,
    val mimeType: String = "audio/wav",
    val sampleRateHz: Int,
    val channels: Int
)
data class VoiceProviderStatus(
    val ready: Boolean,
    val voiceAssetId: String,
    val offlineOnly: Boolean,
    val rightsVerified: Boolean,
    val message: String = ""
)
interface VoiceBackend {
    fun status(): VoiceProviderStatus
    suspend fun synthesize(request: VoiceSynthesisRequest): VoiceAudio
    fun stop()
    fun close()
}
class VoiceUnavailableException(message: String) : IllegalStateException(message)

/**
 * Fail-closed SDK facade. No fallback voice or network provider is selected.
 * The host app owns audio playback and calls synthesize off the UI thread.
 */
class ReusableVoiceKit(
    private val backend: VoiceBackend?,
    val voiceAssetId: String = DEFAULT_VOICE_ASSET_ID,
    private val maxTextChars: Int = 12_000,
    private val maxAudioBytes: Int = 20 * 1024 * 1024
) {
    fun status(): VoiceProviderStatus {
        val p = backend ?: return VoiceProviderStatus(false, voiceAssetId, false, false,
            "No local voice synthesis backend is installed.")
        val s = p.status()
        if (s.voiceAssetId != voiceAssetId)
            return s.copy(ready = false, message = "Provider voice identity mismatch.")
        if (!s.offlineOnly)
            return s.copy(ready = false, message = "Provider is not offline-only.")
        if (!s.rightsVerified)
            return s.copy(ready = false, message = "Speaker identity/permission is not verified.")
        return s
    }

    suspend fun synthesize(request: VoiceSynthesisRequest): VoiceAudio {
        require(request.text.isNotBlank()) { "text must not be empty" }
        require(request.text.length <= maxTextChars) { "text is too long" }
        require(request.languageTag in SUPPORTED_LANGUAGES) { "unsupported language tag" }
        require(request.outputMimeType == "audio/wav") { "WAV only in v1" }
        require(request.rate.isFinite() && request.rate in 0.6f..1.6f) { "invalid rate" }
        require(request.pitch.isFinite() && request.pitch in 0.7f..1.4f) { "invalid pitch" }
        val s = status()
        if (!s.ready) throw VoiceUnavailableException(s.message.ifBlank { "Voice unavailable." })
        val audio = backend?.synthesize(request) ?: throw VoiceUnavailableException("No provider.")
        if (audio.bytes.isEmpty() || audio.bytes.size > maxAudioBytes ||
            audio.mimeType != "audio/wav" || audio.sampleRateHz !in 8_000..48_000 ||
            audio.channels !in 1..2) throw VoiceUnavailableException("Invalid provider audio.")
        return audio
    }
    fun stop() { backend?.stop() }
    fun close() { backend?.close() }

    companion object {
        val SUPPORTED_LANGUAGES = setOf("auto", "hi-IN", "en-IN", "hi-Latn-IN", "hinglish")
    }
}
