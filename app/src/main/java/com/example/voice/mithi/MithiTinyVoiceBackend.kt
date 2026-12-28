package com.example.voice.mithi

import android.content.Context
import com.example.voice.sdk.VoiceAudio
import com.example.voice.sdk.VoiceBackend
import com.example.voice.sdk.VoiceProviderStatus
import com.example.voice.sdk.VoiceSynthesisRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Contract-compliant offline [VoiceBackend] backed exclusively by `Oomni/mithi-tiny`
 * (`satvik` speaker, `MITHI-TINY-SATVIK` ID, Apache-2.0) running locally via
 * ONNX Runtime 1.32.0 CPU. Zero OS `TextToSpeech` or cloud fallback.
 */
class MithiTinyVoiceBackend(
    private val context: Context,
    private val verifier: MithiAssetVerifier = MithiAssetVerifier(context)
) : VoiceBackend {

    private val frontend = MithiFrontend(context)
    private val engine = MithiOrtEngine(context, frontend, verifier)
    private val cancelled = AtomicBoolean(false)

    @Volatile
    private var selectedSpeaker: MithiSpeakerProfile = MithiSpeakerProfile.SATVIK

    @Volatile
    private var selectedProsodyPreset: MithiProsodyPreset = MithiProsodyPreset.BALANCED

    private val _telemetry = MutableStateFlow(buildInitialTelemetry())
    val telemetry: StateFlow<MithiEngineTelemetry> = _telemetry.asStateFlow()

    fun getSelectedSpeaker(): MithiSpeakerProfile = selectedSpeaker
    fun getSelectedProsodyPreset(): MithiProsodyPreset = selectedProsodyPreset

    fun setSpeaker(speaker: MithiSpeakerProfile) {
        selectedSpeaker = speaker
        _telemetry.value = _telemetry.value.copy(
            activeSpeaker = speaker.id,
            activeVoiceId = speaker.voiceAssetId,
            statusDetail = if (engine.isLoaded()) {
                "Switched to ${speaker.displayName} (${speaker.genderLabel}) · 24 kHz mono ready."
            } else {
                "Selected ${speaker.displayName} (${speaker.genderLabel}) · ORT loads on demand."
            }
        )
    }

    fun setProsodyPreset(preset: MithiProsodyPreset) {
        selectedProsodyPreset = preset
        _telemetry.value = _telemetry.value.copy(
            activeProsodyPreset = preset,
            statusDetail = "Prosody preset: ${preset.label} (temp=${preset.writerTemp})."
        )
    }

    private fun buildInitialTelemetry(): MithiEngineTelemetry {
        val inspect = verifier.inspectAssetBundleSummary()
        return inspect.fold(
            onSuccess = { manifest ->
                MithiEngineTelemetry(
                    loadState = MithiModelLoadState.UNLOADED,
                    assetVerified = true,
                    verifiedAssetCount = manifest.assets.size,
                    compressedBundleBytes = manifest.assets.sumOf { it.sizeBytes },
                    extractedStorageBytes = manifest.unpackedVerification.values.sumOf { it.sizeBytes },
                    activeSpeaker = selectedSpeaker.id,
                    activeVoiceId = selectedSpeaker.voiceAssetId,
                    activeProsodyPreset = selectedProsodyPreset,
                    licenseId = manifest.license,
                    runtimeEngine = MithiContract.RUNTIME_ENGINE_LABEL,
                    statusDetail = "Verified Apache-2.0 bundle (${manifest.assets.size} files · Satvik & Charvi); ORT loads lazily on first speech."
                )
            },
            onFailure = { err ->
                MithiEngineTelemetry(
                    loadState = MithiModelLoadState.ERROR,
                    assetVerified = false,
                    activeSpeaker = selectedSpeaker.id,
                    activeVoiceId = selectedSpeaker.voiceAssetId,
                    activeProsodyPreset = selectedProsodyPreset,
                    statusDetail = "Mithi Tiny assets missing or failed verification.",
                    lastError = err.message
                )
            }
        )
    }

    override fun status(): VoiceProviderStatus {
        val current = _telemetry.value
        val ok = current.assetVerified && current.loadState != MithiModelLoadState.ERROR
        val spk = selectedSpeaker
        return VoiceProviderStatus(
            ready = ok,
            voiceAssetId = MithiContract.VOICE_ASSET_ID,
            offlineOnly = true,
            rightsVerified = current.assetVerified,
            message = if (ok) {
                "Mithi Tiny v1 (${spk.displayName} · ${spk.genderLabel} · Apache-2.0) local ONNX ready."
            } else {
                current.lastError ?: current.statusDetail
            }
        )
    }

    fun warmup(): Result<VerifiedMithiWorkspace> = runCatching {
        _telemetry.value = _telemetry.value.copy(
            loadState = MithiModelLoadState.LOADING,
            statusDetail = "Verifying SHA-256 & loading 5 ONNX Runtime 1.32.0 sessions…"
        )
        val ws = engine.ensureLoaded()
        val spk = selectedSpeaker
        _telemetry.value = _telemetry.value.copy(
            loadState = MithiModelLoadState.READY,
            assetVerified = true,
            verifiedAssetCount = ws.manifest.assets.size,
            compressedBundleBytes = ws.compressedBundleBytes,
            extractedStorageBytes = ws.extractedStorageBytes,
            activeSpeaker = spk.id,
            activeVoiceId = spk.voiceAssetId,
            activeProsodyPreset = selectedProsodyPreset,
            statusDetail = "Loaded 5 ONNX sessions + depth.bin (${spk.displayName} · ${spk.genderLabel} · 24 kHz mono).",
            lastError = null
        )
        ws
    }.onFailure { err ->
        _telemetry.value = _telemetry.value.copy(
            loadState = MithiModelLoadState.ERROR,
            assetVerified = false,
            statusDetail = "Mithi Tiny model load failed.",
            lastError = err.message ?: err::class.java.simpleName
        )
    }

    override suspend fun synthesize(request: VoiceSynthesisRequest): VoiceAudio = withContext(Dispatchers.IO) {
        cancelled.set(false)
        try {
            if (!engine.isLoaded()) {
                warmup().getOrThrow()
            }
            val activeSpeaker = MithiSpeakerProfile.fromId(request.speakerId ?: selectedSpeaker.id)
            val activeTemp = (request.writerTemp ?: selectedProsodyPreset.writerTemp).coerceIn(0.0f, 1.2f)
            _telemetry.value = _telemetry.value.copy(
                loadState = MithiModelLoadState.SPEAKING,
                activeSpeaker = activeSpeaker.id,
                activeVoiceId = activeSpeaker.voiceAssetId,
                lastLanguageTag = request.languageTag,
                statusDetail = "Synthesizing (${request.languageTag}) via ${activeSpeaker.displayName} (${activeSpeaker.genderLabel}) ONNX…",
                lastError = null
            )

            val pieces = frontend.splitIntoPieces(request.text, request.languageTag)
            if (pieces.isEmpty()) {
                error("No speakable phonemes generated for input.")
            }

            val combinedPcm = ByteArrayOutputStream()
            var totalSamples = 0
            var totalLatencyMs = 0L

            for (piece in pieces) {
                if (cancelled.get()) {
                    throw java.util.concurrent.CancellationException("Cancelled by stop request.")
                }
                val result = engine.synthesizePiece(
                    piece = piece,
                    rate = request.rate,
                    pitch = request.pitch,
                    cancelled = cancelled,
                    speakerName = activeSpeaker.id,
                    writerTempOverride = activeTemp
                )
                totalLatencyMs += result.latencyMs
                totalSamples += result.sampleCount
                if (result.wavBytes.size > 44) {
                    combinedPcm.write(result.wavBytes, 44, result.wavBytes.size - 44)
                }
            }

            val pcmBytes = combinedPcm.toByteArray()
            val fullWav = prependWavHeader(pcmBytes, MithiContract.SAMPLE_RATE_HZ, MithiContract.CHANNELS)

            _telemetry.value = _telemetry.value.copy(
                loadState = MithiModelLoadState.READY,
                activeSpeaker = activeSpeaker.id,
                activeVoiceId = activeSpeaker.voiceAssetId,
                lastLatencyMs = totalLatencyMs,
                lastSampleCount = totalSamples,
                lastLanguageTag = request.languageTag,
                statusDetail = "Synthesized $totalSamples samples (${totalLatencyMs} ms) via ${activeSpeaker.displayName} · 24 kHz mono.",
                lastError = null
            )

            VoiceAudio(
                bytes = fullWav,
                mimeType = "audio/wav",
                sampleRateHz = MithiContract.SAMPLE_RATE_HZ,
                channels = MithiContract.CHANNELS
            )
        } catch (t: Throwable) {
            val isCancel = t is java.util.concurrent.CancellationException
            _telemetry.value = _telemetry.value.copy(
                loadState = if (engine.isLoaded()) MithiModelLoadState.READY else MithiModelLoadState.ERROR,
                statusDetail = if (isCancel) "Speech synthesis stopped cleanly." else "Synthesis error: ${t.message}",
                lastError = if (isCancel) null else (t.message ?: t::class.java.simpleName)
            )
            throw t
        }
    }

    override fun stop() {
        cancelled.set(true)
        if (engine.isLoaded() && _telemetry.value.loadState == MithiModelLoadState.SPEAKING) {
            _telemetry.value = _telemetry.value.copy(
                loadState = MithiModelLoadState.READY,
                statusDetail = "Stopped by owner."
            )
        }
    }

    fun unloadModel() {
        stop()
        engine.unload()
        val inspected = buildInitialTelemetry()
        _telemetry.value = inspected.copy(
            loadState = MithiModelLoadState.UNLOADED,
            statusDetail = "ONNX Runtime sessions unloaded (verified assets kept on disk)."
        )
    }

    override fun close() {
        unloadModel()
    }

    private fun prependWavHeader(pcmData: ByteArray, sampleRateHz: Int, channels: Int): ByteArray {
        val header = java.nio.ByteBuffer.allocate(44).order(java.nio.ByteOrder.LITTLE_ENDIAN).apply {
            put('R'.code.toByte()); put('I'.code.toByte()); put('F'.code.toByte()); put('F'.code.toByte())
            putInt(36 + pcmData.size)
            put('W'.code.toByte()); put('A'.code.toByte()); put('V'.code.toByte()); put('E'.code.toByte())
            put('f'.code.toByte()); put('m'.code.toByte()); put('t'.code.toByte()); put(' '.code.toByte())
            putInt(16)
            putShort(1)
            putShort(channels.toShort())
            putInt(sampleRateHz)
            putInt(sampleRateHz * channels * 2)
            putShort((channels * 2).toShort())
            putShort(16)
            put('d'.code.toByte()); put('a'.code.toByte()); put('t'.code.toByte()); put('a'.code.toByte())
            putInt(pcmData.size)
        }.array()
        return header + pcmData
    }
}
