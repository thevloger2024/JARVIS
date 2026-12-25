package com.example.platform

import android.content.Context
import com.example.voice.MainAssistantVoiceBackend
import com.example.voice.MainAssistantVoiceContract
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class TtsState(
    val ready: Boolean = false,
    val speaking: Boolean = false,
    val engineInfo: String = "Initializing…"
)

/**
 * Only ASSET-007 may speak as the default Main Assistant.
 * Android system TTS and hosted/alternate voices are never automatic fallbacks.
 */
class VoiceService(
    @Suppress("UNUSED_PARAMETER") context: Context,
    private val backend: MainAssistantVoiceBackend? = null
) {
    private val accepted = backend?.voiceAssetId == MainAssistantVoiceContract.REQUIRED_ASSET_ID
    private val unavailable = MutableStateFlow(
        TtsState(
            ready = false,
            speaking = false,
            engineInfo = when {
                backend == null ->
                    "Main Assistant voice ASSET-007 is selected, but its local synthesis backend is not installed. No substitute voice will be used."
                !accepted ->
                    "Rejected TTS backend: only ASSET-007 may be the default Main Assistant voice."
                else ->
                    "ASSET-007 local TTS backend is not ready."
            }
        )
    )

    val state: StateFlow<TtsState> =
        if (accepted) backend!!.state else unavailable.asStateFlow()

    fun speak(
        text: String,
        localeTag: String = "en-IN",
        rate: Float = 1.0f,
        pitch: Float = 1.0f
    ) {
        val selected = backend ?: return
        if (!accepted || !selected.state.value.ready || text.isBlank()) return
        selected.speak(
            text = text,
            localeTag = localeTag,
            rate = rate.coerceIn(0.6f, 1.6f),
            pitch = pitch.coerceIn(0.7f, 1.4f)
        )
    }

    fun stop() {
        if (accepted) backend?.stop()
    }

    fun shutdown() {
        if (accepted) backend?.shutdown()
    }
}
