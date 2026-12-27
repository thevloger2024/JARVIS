package com.example.voice

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Centralized voice profile definition parsed from
 * `app/src/main/assets/voice/main-assistant/voice-profile.json`.
 */
@Serializable
data class TemporaryActiveVoiceJson(
    val voiceAssetId: String = MainAssistantVoiceContract.ACTIVE_VOICE_ASSET_ID,
    val speaker: String = MainAssistantVoiceContract.ACTIVE_VOICE_SPEAKER,
    val displayName: String = MainAssistantVoiceContract.ACTIVE_VOICE_DISPLAY_NAME,
    val modelRepository: String = MainAssistantVoiceContract.ACTIVE_MODEL_REPOSITORY,
    val revision: String = MainAssistantVoiceContract.ACTIVE_MODEL_REVISION,
    val license: String = MainAssistantVoiceContract.ACTIVE_VOICE_LICENSE,
    val sampleRateHz: Int = 24_000,
    val channels: Int = 1,
    val overwritesAsset007: Boolean = false
)

@Serializable
data class CentralVoiceProfileJson(
    val schemaVersion: Int = 1,
    val project: String = "MARK 37 — JARVIS",
    val requirementIds: List<String> = listOf("JREQ-075", "JREQ-079"),
    val assetId: String = MainAssistantVoiceContract.REQUIRED_ASSET_ID,
    val role: String = "DEFAULT_MAIN_ASSISTANT_TTS_VOICE_REFERENCE",
    val displayName: String = MainAssistantVoiceContract.DISPLAY_NAME,
    val isDefaultMainAssistantVoice: Boolean = true,
    val fallbackAllowed: Boolean = false,
    val temporaryActiveVoice: TemporaryActiveVoiceJson = TemporaryActiveVoiceJson(),
    val runtime: CentralVoiceRuntimeJson = CentralVoiceRuntimeJson()
)

@Serializable
data class CentralVoiceRuntimeJson(
    val activeVoiceAssetId: String = MainAssistantVoiceContract.ACTIVE_VOICE_ASSET_ID,
    val requiredVoiceAssetId: String = MainAssistantVoiceContract.REQUIRED_ASSET_ID,
    val requiredLanguages: List<String> = listOf("hi-IN", "en-IN", "Hinglish"),
    val localOnly: Boolean = true,
    val hostedTtsAllowed: Boolean = false,
    val systemTtsFallbackAllowed: Boolean = false,
    val alternateVoiceFallbackAllowed: Boolean = false,
    val synthesisBackend: String = "MITHI_TINY_ORT_ANDROID_1_32_0",
    val synthesisStatus: String = "TEMPORARY_DEFAULT_ACTIVE_MITHI_TINY_SATVIK"
)

data class PreparedUtterance(
    val languageTag: String,
    val chunks: List<String>,
    val rate: Float,
    val pitch: Float
)

object CentralVoiceConfig {
    const val PROFILE_ASSET_PATH = "voice/main-assistant/voice-profile.json"
    const val DEFAULT_RATE = 1.0f
    const val DEFAULT_PITCH = 1.0f
    const val MAX_CHUNK_CHARS = 320

    private val json = Json { ignoreUnknownKeys = true }

    fun loadProfile(context: Context): CentralVoiceProfileJson {
        val raw = runCatching {
            context.assets.open(PROFILE_ASSET_PATH).bufferedReader(Charsets.UTF_8).use { it.readText() }
        }.getOrNull() ?: return CentralVoiceProfileJson()

        val parsed = runCatching { json.decodeFromString<CentralVoiceProfileJson>(raw) }
            .getOrElse { CentralVoiceProfileJson() }

        // Never allow OS/cloud/unapproved fallback or ASSET-007 overwrite even if an override json tries
        return parsed.copy(
            assetId = MainAssistantVoiceContract.REQUIRED_ASSET_ID,
            fallbackAllowed = false,
            temporaryActiveVoice = parsed.temporaryActiveVoice.copy(
                voiceAssetId = MainAssistantVoiceContract.ACTIVE_VOICE_ASSET_ID,
                speaker = MainAssistantVoiceContract.ACTIVE_VOICE_SPEAKER,
                overwritesAsset007 = false
            ),
            runtime = parsed.runtime.copy(
                activeVoiceAssetId = MainAssistantVoiceContract.ACTIVE_VOICE_ASSET_ID,
                requiredVoiceAssetId = MainAssistantVoiceContract.REQUIRED_ASSET_ID,
                localOnly = true,
                hostedTtsAllowed = false,
                systemTtsFallbackAllowed = false,
                alternateVoiceFallbackAllowed = false
            )
        )
    }

    /**
     * Resolves an explicit locale, user preference code, or automatic script detection
     * into one of the `ReusableVoiceKit.SUPPORTED_LANGUAGES` tags (`hi-IN`, `en-IN`, `hinglish`, `auto`).
     */
    fun resolveLanguageTag(text: String, localeOrHint: String = "auto"): String {
        val hint = localeOrHint.trim()
        when (hint.lowercase()) {
            "hi", "hi-in", "hindi" -> return "hi-IN"
            "en", "en-in", "english" -> return "en-IN"
            "hinglish", "hi-latn-in" -> return "hinglish"
        }

        val hasDevanagari = text.any { ch -> ch in '\u0900'..'\u097F' }
        val hasLatin = text.any { ch -> ch in 'a'..'z' || ch in 'A'..'Z' }
        return when {
            hasDevanagari && hasLatin -> "hinglish"
            hasDevanagari -> "hi-IN"
            looksLikeRomanHinglish(text) -> "hinglish"
            else -> "en-IN"
        }
    }

    /**
     * Formats an AI answer for spoken synthesis without mutating the displayed text:
     * normalizes spacing/pauses and segments along sentence and Devanagari danda (।) boundaries.
     */
    fun prepareUtterance(
        rawText: String,
        localeOrHint: String = "auto",
        rate: Float = DEFAULT_RATE,
        pitch: Float = DEFAULT_PITCH
    ): PreparedUtterance {
        val cleaned = rawText
            .replace("\r\n", "\n")
            .replace(Regex("[•·]+"), ", ")
            .replace(Regex("\\s*\n+\\s*"), ". ")
            .replace(Regex("\\s+"), " ")
            .trim()

        val lang = resolveLanguageTag(cleaned, localeOrHint)
        val chunks = if (cleaned.isEmpty()) emptyList() else splitIntoSpeechChunks(cleaned)
        return PreparedUtterance(
            languageTag = lang,
            chunks = chunks,
            rate = rate.coerceIn(0.6f, 1.6f),
            pitch = pitch.coerceIn(0.7f, 1.4f)
        )
    }

    private fun splitIntoSpeechChunks(text: String): List<String> {
        val sentences = text
            .split(Regex("(?<=[.!?।;:])\\s+"))
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        if (sentences.isEmpty()) return listOf(text)

        val result = mutableListOf<String>()
        var current = StringBuilder()
        for (sentence in sentences) {
            if (sentence.length > MAX_CHUNK_CHARS) {
                if (current.isNotEmpty()) {
                    result.add(current.toString().trim())
                    current = StringBuilder()
                }
                var idx = 0
                while (idx < sentence.length) {
                    val end = (idx + MAX_CHUNK_CHARS).coerceAtMost(sentence.length)
                    result.add(sentence.substring(idx, end).trim())
                    idx = end
                }
            } else if (current.length + sentence.length + 1 > MAX_CHUNK_CHARS && current.isNotEmpty()) {
                result.add(current.toString().trim())
                current = StringBuilder(sentence)
            } else {
                if (current.isNotEmpty()) current.append(' ')
                current.append(sentence)
            }
        }
        if (current.isNotEmpty()) {
            result.add(current.toString().trim())
        }
        return result
    }

    private fun looksLikeRomanHinglish(text: String): Boolean {
        val lower = text.lowercase()
        val hinglishMarkers = listOf(
            "hai", "hain", "kya", "kaise", "karo", "karna", "mera", "meri",
            "kitni", "kitna", "bhai", "nahi", "haan", "theek", "abhi", "batao",
            "sunao", "chalu", "band", "aaj", "kal", "yaar", "samjhao"
        )
        val tokens = lower.split(Regex("[^a-z]+")).filter { it.isNotEmpty() }.toSet()
        return tokens.any { it in hinglishMarkers }
    }
}
