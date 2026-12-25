package com.example.voice

import com.example.platform.TtsState
import kotlinx.coroutines.flow.StateFlow

/**
 * Interface for the only approved default Main Assistant voice backend.
 * A backend that identifies as any voice other than ASSET-007 is rejected.
 */
interface MainAssistantVoiceBackend {
    val voiceAssetId: String
    val state: StateFlow<TtsState>

    fun speak(text: String, localeTag: String, rate: Float, pitch: Float)
    fun stop()
    fun shutdown()
}
