package com.example.voice.mithi.edge

import android.content.Context
import com.example.voice.mithi.MithiFrontend
import com.example.voice.mithi.MithiProsodyPreset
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
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Contract-compliant offline [VoiceBackend] backed exclusively by `Oomni/mithi-v1-edge`
 * (47.6M params, 10 voices: 5 Female + 5 Male, Apache-2.0) running locally via
 * ONNX Runtime 1.32.0 CPU. Zero OS `TextToSpeech` or cloud fallback.
 */
class MithiEdgeVoiceBackend(
    private val context: Context,
    private val sharedFrontend: MithiFrontend = MithiFrontend(context),
    private val verifier: MithiEdgeAssetVerifier = MithiEdgeAssetVerifier(context)
) : VoiceBackend {

    private val engine = MithiEdgeOrtEngine(context, sharedFrontend, verifier)
    private val cancelled = AtomicBoolean(false)

    @Volatile
    private var selectedSpeaker: MithiEdgeSpeaker = MithiEdgeSpeaker.AHANA

    @Volatile
    private var selectedProsodyPreset: MithiProsodyPreset = MithiProsodyPreset.BALANCED

    private val _telemetry = MutableStateFlow(buildInitialTelemetry())
    val telemetry: StateFlow<MithiEdgeTelemetry> = _telemetry.asStateFlow()

    fun getSelectedSpeaker(): MithiEdgeSpeaker = selectedSpeaker
    fun getSelectedProsodyPreset(): MithiProsodyPreset = selectedProsodyPreset

    fun setSpeaker(speaker: MithiEdgeSpeaker) {
        selectedSpeaker = speaker
        _telemetry.value = _telemetry.value.copy(
            activeSpeaker = speaker,
            statusDetail = if (engine.isLoaded()) {
                "Edge voice switched to ${speaker.displayName} (${speaker.genderLabel}) · 24 kHz mono ready."
            } else {
                "Edge voice selected: ${speaker.displayName} (${speaker.genderLabel}) · loads lazily on demand."
            }
        )
    }

    fun setProsodyPreset(preset: MithiProsodyPreset) {
        selectedProsodyPreset = preset
        _telemetry.value = _telemetry.value.copy(
            activeProsodyPreset = preset,
            statusDetail = "Edge prosody preset: ${preset.label} (temp=${preset.writerTemp})."
        )
    }

    private fun buildInitialTelemetry(): MithiEdgeTelemetry {
        val inspect = verifier.inspectAssetBundleSummary()
        return inspect.fold(
            onSuccess = { manifest ->
                MithiEdgeTelemetry(
                    assetVerified = true,
                    loaded = false,
                    speaking = false,
                    verifiedAssetCount = manifest.assets.size,
                    compressedBundleBytes = manifest.assets.sumOf { it.sizeBytes },
                    extractedStorageBytes = manifest.unpackedVerification.values.sumOf { it.sizeBytes },
                    activeSpeaker = selectedSpeaker,
                    activeProsodyPreset = selectedProsodyPreset,
                    statusDetail = "Verified 47.6M Apache-2.0 bundle (${manifest.assets.size} files · 10 voices); loads lazily on demand."
                )
            },
            onFailure = { err ->
                MithiEdgeTelemetry(
                    assetVerified = false,
                    loaded = false,
                    speaking = false,
                    activeSpeaker = selectedSpeaker,
                    activeProsodyPreset = selectedProsodyPreset,
                    statusDetail = "Mithi v1 Edge assets missing or failed verification.",
                    lastError = err.message
                )
            }
        )
    }

    override fun status(): VoiceProviderStatus {
        val current = _telemetry.value
        val ok = current.assetVerified && current.lastError == null
        val spk = selectedSpeaker
        return VoiceProviderStatus(
            ready = ok,
            voiceAssetId = MithiEdgeContract.DEFAULT_VOICE_ASSET_ID,
            offlineOnly = true,
            rightsVerified = current.assetVerified,
            message = if (ok) {
                "Mithi v1 Edge 47.6M (${spk.displayName} · ${spk.genderLabel} · Apache-2.0) local ONNX ready."
            } else {
                current.lastError ?: current.statusDetail
            }
        )
    }

    fun warmup(): Result<VerifiedMithiEdgeWorkspace> = runCatching {
        _telemetry.value = _telemetry.value.copy(
            statusDetail = "Verifying SHA-256 & loading 5 Edge ONNX sessions + IndicBERT SentencePiece…"
        )
        val ws = engine.ensureLoaded()
        val spk = selectedSpeaker
        _telemetry.value = _telemetry.value.copy(
            assetVerified = true,
            loaded = true,
            speaking = false,
            verifiedAssetCount = ws.manifest.assets.size,
            compressedBundleBytes = ws.compressedBundleBytes,
            extractedStorageBytes = ws.extractedStorageBytes,
            activeSpeaker = spk,
            activeProsodyPreset = selectedProsodyPreset,
            statusDetail = "Loaded 47.6M Edge runtime (${spk.displayName} · ${spk.genderLabel} · 24 kHz mono).",
            lastError = null
        )
        ws
    }.onFailure { err ->
        _telemetry.value = _telemetry.value.copy(
            loaded = false,
            speaking = false,
            statusDetail = "Mithi v1 Edge load failed.",
            lastError = err.message ?: err::class.java.simpleName
        )
    }

    override suspend fun synthesize(request: VoiceSynthesisRequest): VoiceAudio = withContext(Dispatchers.IO) {
        cancelled.set(false)
        try {
            if (!engine.isLoaded()) {
                warmup().getOrThrow()
            }
            val activeSpeaker = MithiEdgeSpeaker.fromId(request.speakerId ?: selectedSpeaker.id)
            val activeTemp = (request.writerTemp ?: selectedProsodyPreset.writerTemp).coerceIn(0.0f, 1.2f)
            _telemetry.value = _telemetry.value.copy(
                speaking = true,
                activeSpeaker = activeSpeaker,
                lastLanguageTag = request.languageTag,
                statusDetail = "Synthesizing (${request.languageTag}) via Edge ${activeSpeaker.displayName} (${activeSpeaker.genderLabel})…",
                lastError = null
            )

            val pieces = sharedFrontend.splitIntoPieces(request.text, request.languageTag)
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
                    speakerName = activeSpeaker.id,
                    rate = request.rate,
                    pitch = request.pitch,
                    writerTempOverride = activeTemp,
                    cancelled = cancelled
                )
                totalLatencyMs += result.latencyMs
                totalSamples += result.sampleCount
                if (result.wavBytes.size > 44) {
                    combinedPcm.write(result.wavBytes, 44, result.wavBytes.size - 44)
                }
            }

            val pcmBytes = combinedPcm.toByteArray()
            val fullWav = prependWavHeader(pcmBytes, MithiEdgeContract.SAMPLE_RATE_HZ, MithiEdgeContract.CHANNELS)

            _telemetry.value = _telemetry.value.copy(
                loaded = true,
                speaking = false,
                activeSpeaker = activeSpeaker,
                lastLatencyMs = totalLatencyMs,
                lastSampleCount = totalSamples,
                lastLanguageTag = request.languageTag,
                statusDetail = "Synthesized $totalSamples samples (${totalLatencyMs} ms) via Edge ${activeSpeaker.displayName} · 24 kHz mono.",
                lastError = null
            )

            VoiceAudio(
                bytes = fullWav,
                mimeType = "audio/wav",
                sampleRateHz = MithiEdgeContract.SAMPLE_RATE_HZ,
                channels = MithiEdgeContract.CHANNELS
            )
        } catch (t: Throwable) {
            val isCancel = t is java.util.concurrent.CancellationException
            _telemetry.value = _telemetry.value.copy(
                loaded = engine.isLoaded(),
                speaking = false,
                statusDetail = if (isCancel) "Edge synthesis stopped cleanly." else "Edge synthesis error: ${t.message}",
                lastError = if (isCancel) null else (t.message ?: t::class.java.simpleName)
            )
            throw t
        }
    }

    override fun stop() {
        cancelled.set(true)
        if (_telemetry.value.speaking) {
            _telemetry.value = _telemetry.value.copy(
                speaking = false,
                statusDetail = "Edge speech stopped by owner."
            )
        }
    }

    fun unloadModel() {
        stop()
        engine.unload()
        val inspected = buildInitialTelemetry()
        _telemetry.value = inspected.copy(
            loaded = false,
            speaking = false,
            statusDetail = "Edge ONNX sessions unloaded (verified .gz assets kept on disk)."
        )
    }

    override fun close() {
        unloadModel()
    }

    private fun prependWavHeader(pcmData: ByteArray, sampleRateHz: Int, channels: Int): ByteArray {
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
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
