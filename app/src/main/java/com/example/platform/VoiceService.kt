package com.example.platform

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

data class TtsState(
    val ready: Boolean = false,
    val speaking: Boolean = false,
    val engineInfo: String = "Initializing…"
)

class VoiceService(context: Context) : TextToSpeech.OnInitListener {

    private val _state = MutableStateFlow(TtsState())
    val state: StateFlow<TtsState> = _state.asStateFlow()

    private var tts: TextToSpeech? = runCatching { TextToSpeech(context.applicationContext, this) }.getOrNull()

    override fun onInit(status: Int) {
        val engine = tts
        if (status == TextToSpeech.SUCCESS && engine != null) {
            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _state.value = _state.value.copy(speaking = true)
                }

                override fun onDone(utteranceId: String?) {
                    _state.value = _state.value.copy(speaking = false)
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    _state.value = _state.value.copy(speaking = false)
                }
            })
            val defaultEngine = engine.defaultEngine ?: "System TTS"
            val hiSupport = engine.isLanguageAvailable(Locale("hi", "IN")) >= TextToSpeech.LANG_AVAILABLE
            val enInSupport = engine.isLanguageAvailable(Locale("en", "IN")) >= TextToSpeech.LANG_AVAILABLE
            val tags = buildList {
                if (hiSupport) add("hi-IN")
                if (enInSupport) add("en-IN")
                if (isEmpty()) add("default locale")
            }.joinToString(", ")
            _state.value = TtsState(
                ready = true,
                speaking = false,
                engineInfo = "$defaultEngine ($tags)"
            )
        } else {
            _state.value = TtsState(
                ready = false,
                speaking = false,
                engineInfo = "OS TTS engine unavailable on this device"
            )
        }
    }

    fun speak(text: String, localeTag: String = "en-IN", rate: Float = 1.0f, pitch: Float = 1.0f) {
        val engine = tts ?: return
        if (!_state.value.ready) return
        val locale = when (localeTag) {
            "HI", "hi-IN" -> Locale("hi", "IN")
            "EN", "en-IN" -> Locale("en", "IN")
            else -> if (text.any { it in '\u0900'..'\u097F' }) Locale("hi", "IN") else Locale("en", "IN")
        }
        val avail = engine.isLanguageAvailable(locale)
        if (avail >= TextToSpeech.LANG_AVAILABLE) {
            engine.language = locale
        }
        engine.setSpeechRate(rate.coerceIn(0.6f, 1.6f))
        engine.setPitch(pitch.coerceIn(0.7f, 1.4f))
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, UUID.randomUUID().toString())
    }

    fun stop() {
        tts?.stop()
        _state.value = _state.value.copy(speaking = false)
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
