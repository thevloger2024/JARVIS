package com.example.platform

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import com.example.voice.Asset007State
import com.example.voice.Asset007VoiceManager
import com.example.voice.CentralVoiceConfig
import com.example.voice.CentralVoiceProfileJson
import com.example.voice.MainAssistantVoiceBackend
import com.example.voice.MainAssistantVoiceContract
import com.example.voice.VoiceEnrollmentManager
import com.example.voice.VoiceEnrollmentState
import com.example.voice.mithi.MithiContract
import com.example.voice.mithi.MithiEngineTelemetry
import com.example.voice.mithi.MithiFrontend
import com.example.voice.mithi.MithiProsodyPreset
import com.example.voice.mithi.MithiSpeakerProfile
import com.example.voice.mithi.MithiTinyVoiceBackend
import com.example.voice.mithi.edge.MithiEdgeContract
import com.example.voice.mithi.edge.MithiEdgeSpeaker
import com.example.voice.mithi.edge.MithiEdgeTelemetry
import com.example.voice.mithi.edge.MithiEdgeVoiceBackend
import com.example.voice.mithi.edge.MithiVoiceEngine
import com.example.voice.sdk.ReusableVoiceKit
import com.example.voice.sdk.VoiceAudio
import com.example.voice.sdk.VoiceBackend
import com.example.voice.sdk.VoiceSynthesisRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.atomic.AtomicLong

data class TtsState(
    val ready: Boolean = false,
    val speaking: Boolean = false,
    val engineInfo: String = "Initializing…"
)

data class VoiceIntakeSlot(
    val slotId: String,
    val role: String,
    val state: String,
    val licenseAndSourceStatus: String,
    val notes: String
)

/**
 * Centralized Main Assistant Speech Coordinator.
 * - Temporary default testing voice: [MithiContract.VOICE_ASSET_ID] (`Oomni/mithi-tiny`, speaker `satvik`, Apache-2.0)
 *   running offline on CPU via ONNX Runtime 1.32.0.
 * - Preserves all `ASSET-007` owner reference vault & strict contract checks separately without substitution.
 * - Never falls back to Android OS TextToSpeech, cloud TTS, or ASSET-008/009 substitutes.
 */
class VoiceService(
    private val context: Context,
    private val backend: MainAssistantVoiceBackend? = null,
    private val voiceKitBackend: VoiceBackend? = null,
    useDefaultMithiBackend: Boolean = true
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val playbackMutex = Mutex()
    private val generationSeq = AtomicLong(0L)

    val centralProfile: CentralVoiceProfileJson = CentralVoiceConfig.loadProfile(context)
    val assetManager = Asset007VoiceManager(context)
    val enrollmentManager = VoiceEnrollmentManager(context)

    val asset007State: StateFlow<Asset007State> = assetManager.state
    val enrollmentState: StateFlow<VoiceEnrollmentState> = enrollmentManager.state

    private val legacyBackendAccepted =
        backend?.voiceAssetId == MainAssistantVoiceContract.REQUIRED_ASSET_ID

    private val ownsMithiBackend =
        backend == null && voiceKitBackend == null && useDefaultMithiBackend

    private val sharedFrontend: MithiFrontend? = if (ownsMithiBackend) MithiFrontend(context) else null

    private val resolvedVoiceKitBackend: VoiceBackend? = when {
        voiceKitBackend != null -> voiceKitBackend
        ownsMithiBackend -> MithiTinyVoiceBackend(context)
        else -> null
    }

    private val mithiBackendInstance: MithiTinyVoiceBackend? =
        resolvedVoiceKitBackend as? MithiTinyVoiceBackend

    private val mithiEdgeBackend: MithiEdgeVoiceBackend? = if (ownsMithiBackend && sharedFrontend != null) {
        MithiEdgeVoiceBackend(context = context, sharedFrontend = sharedFrontend)
    } else {
        null
    }

    private val edgeVoiceKit: ReusableVoiceKit? = mithiEdgeBackend?.let {
        ReusableVoiceKit(
            backend = it,
            voiceAssetId = MithiEdgeContract.DEFAULT_VOICE_ASSET_ID
        )
    }

    @Volatile
    private var selectedVoiceEngine: MithiVoiceEngine = MithiVoiceEngine.TINY

    val mithiTelemetry: StateFlow<MithiEngineTelemetry>? =
        mithiBackendInstance?.telemetry

    val mithiEdgeTelemetry: StateFlow<MithiEdgeTelemetry>? =
        mithiEdgeBackend?.telemetry

    val activeVoiceAssetId: String = when {
        backend != null -> backend.voiceAssetId
        resolvedVoiceKitBackend is MithiTinyVoiceBackend -> MithiContract.VOICE_ASSET_ID
        resolvedVoiceKitBackend != null -> centralProfile.assetId
        else -> centralProfile.assetId
    }

    private val voiceKit: ReusableVoiceKit? = resolvedVoiceKitBackend?.let {
        ReusableVoiceKit(
            backend = it,
            voiceAssetId = activeVoiceAssetId
        )
    }

    private val _localState = MutableStateFlow(computeInitialTtsState())
    val state: StateFlow<TtsState> =
        if (legacyBackendAccepted) backend!!.state else _localState.asStateFlow()

    @Volatile
    private var activeSpeechJob: Job? = null

    @Volatile
    private var activeAudioTrack: AudioTrack? = null

    private var activeFocusRequest: AudioFocusRequest? = null

    private val audioManager: AudioManager?
        get() = context.getSystemService(AudioManager::class.java)

    fun setVoiceEngine(engine: MithiVoiceEngine) {
        if (selectedVoiceEngine == engine) return
        stop()
        // Power & RAM protection: never keep both Tiny and Edge ONNX sessions resident simultaneously.
        if (engine == MithiVoiceEngine.EDGE) {
            mithiBackendInstance?.unloadModel()
        } else {
            mithiEdgeBackend?.unloadModel()
        }
        selectedVoiceEngine = engine
        if (!legacyBackendAccepted) {
            _localState.value = computeInitialTtsState()
        }
    }

    fun getVoiceEngine(): MithiVoiceEngine = selectedVoiceEngine

    fun setMithiSpeaker(speaker: MithiSpeakerProfile) {
        mithiBackendInstance?.setSpeaker(speaker)
        if (!legacyBackendAccepted && selectedVoiceEngine == MithiVoiceEngine.TINY) {
            _localState.value = computeInitialTtsState()
        }
    }

    fun setMithiEdgeSpeaker(speaker: MithiEdgeSpeaker) {
        mithiEdgeBackend?.setSpeaker(speaker)
        if (!legacyBackendAccepted && selectedVoiceEngine == MithiVoiceEngine.EDGE) {
            _localState.value = computeInitialTtsState()
        }
    }

    fun setMithiProsodyPreset(preset: MithiProsodyPreset) {
        mithiBackendInstance?.setProsodyPreset(preset)
        mithiEdgeBackend?.setProsodyPreset(preset)
    }

    fun getMithiSpeaker(): MithiSpeakerProfile =
        mithiBackendInstance?.getSelectedSpeaker() ?: MithiSpeakerProfile.SATVIK

    fun getMithiEdgeSpeaker(): MithiEdgeSpeaker =
        mithiEdgeBackend?.getSelectedSpeaker() ?: MithiEdgeSpeaker.AHANA

    fun getMithiProsodyPreset(): MithiProsodyPreset =
        mithiBackendInstance?.getSelectedProsodyPreset() ?: MithiProsodyPreset.BALANCED

    fun activeDisplayVoiceId(): String = when (selectedVoiceEngine) {
        MithiVoiceEngine.EDGE -> getMithiEdgeSpeaker().voiceAssetId
        MithiVoiceEngine.TINY -> getMithiSpeaker().voiceAssetId
    }

    val intakeSlots: List<VoiceIntakeSlot> = listOf(
        VoiceIntakeSlot(
            slotId = MithiEdgeContract.DEFAULT_VOICE_ASSET_ID,
            role = "Upgraded Multi-Voice Engine (Mithi v1 Edge · 47.6M · 10 Voices: 5F + 5M)",
            state = if (edgeVoiceKit?.status()?.ready == true) {
                "EDGE_10_VOICE_READY"
            } else {
                "VERIFY_ERROR_OR_INACTIVE"
            },
            licenseAndSourceStatus = "${MithiEdgeContract.LICENSE_ID} · ${MithiEdgeContract.MODEL_REPO}@${MithiEdgeContract.MODEL_REVISION.take(8)} · 35.8 MB .gz",
            notes = "IndicBERT + pure-Kotlin SentencePieceUnigram + 10 voices (Ahana, Vaidehi, Malini, Jahnavi, Charvi, Satvik, Anirban, Nakul, Vasant, Siddhant). Never overwrites ASSET-007."
        ),
        VoiceIntakeSlot(
            slotId = MithiContract.VOICE_ASSET_ID,
            role = "Lightweight Testing Voice (Satvik · Male · Oomni/mithi-tiny)",
            state = if (resolvedVoiceKitBackend is MithiTinyVoiceBackend && voiceKit?.status()?.ready == true) {
                "TEMPORARY_DEFAULT_ACTIVE"
            } else {
                "VERIFY_ERROR_OR_INACTIVE"
            },
            licenseAndSourceStatus = "${MithiContract.LICENSE_ID} · ${MithiContract.MODEL_REPO}@${MithiContract.MODEL_REVISION.take(8)} · 24 kHz mono",
            notes = "Offline ONNX Runtime 1.32.0 CPU synthesis (EN/HI/Hinglish). Temporary testing voice only; does NOT overwrite ASSET-007."
        ),
        VoiceIntakeSlot(
            slotId = MithiContract.CHARVI_VOICE_ASSET_ID,
            role = "Bundled Alternate Testing Voice (Charvi · Female · Oomni/mithi-tiny)",
            state = if (resolvedVoiceKitBackend is MithiTinyVoiceBackend && voiceKit?.status()?.ready == true) {
                "TEMPORARY_ALTERNATE_READY"
            } else {
                "VERIFY_ERROR_OR_INACTIVE"
            },
            licenseAndSourceStatus = "${MithiContract.LICENSE_ID} · ${MithiContract.MODEL_REPO}@${MithiContract.MODEL_REVISION.take(8)} · 0 extra MB",
            notes = "Already inside voices.json alongside Satvik. Zero extra APK size; switchable live in Voice & Languages."
        ),
        VoiceIntakeSlot(
            slotId = "ASSET-007",
            role = "Owner Reference & Future Primary Voice (${centralProfile.displayName})",
            state = if (legacyBackendAccepted || (activeVoiceAssetId == "ASSET-007" && voiceKit?.status()?.ready == true)) {
                "LOCAL_BACKEND_ACTIVE"
            } else {
                "REFERENCE_VAULT_PRESERVED / TTS_TRAINING_PENDING"
            },
            licenseAndSourceStatus = "Private AES-256-GCM owner vault · scratch TTS training planned separately",
            notes = "Preserved intact alongside Mithi Tiny & Mithi v1 Edge voices. OS & cloud TTS fallbacks permanently disabled."
        ),
        VoiceIntakeSlot(
            slotId = "ASSET-008",
            role = "Optional Multi-Speaker Candidate Slot",
            state = "PENDING_INTAKE / DISABLED_AS_FALLBACK",
            licenseAndSourceStatus = "License, source provenance & hardware fit pending owner review",
            notes = "Separate slot only. Strictly blocked from substituting ASSET-007 or Mithi voices."
        ),
        VoiceIntakeSlot(
            slotId = "ASSET-009",
            role = "Optional Multi-Speaker Candidate Slot",
            state = "PENDING_INTAKE / DISABLED_AS_FALLBACK",
            licenseAndSourceStatus = "License, source provenance & hardware fit pending owner review",
            notes = "Separate slot only. Strictly blocked from substituting ASSET-007 or Mithi voices."
        )
    )

    private fun computeInitialTtsState(): TtsState {
        if (selectedVoiceEngine == MithiVoiceEngine.EDGE && edgeVoiceKit != null) {
            val st = edgeVoiceKit.status()
            val spk = getMithiEdgeSpeaker()
            return TtsState(
                ready = st.ready,
                speaking = false,
                engineInfo = st.message.ifBlank {
                    if (st.ready) "Mithi v1 Edge 47.6M (${spk.displayName} · ${spk.genderLabel}) ready."
                    else "Mithi v1 Edge verification/load error."
                }
            )
        }
        if (voiceKit != null) {
            val st = voiceKit.status()
            val fallbackLabel = if (activeVoiceAssetId == MithiContract.VOICE_ASSET_ID) {
                if (st.ready) "Mithi Tiny v1 (${getMithiSpeaker().displayName} · Apache-2.0) ONNX Runtime 1.32.0 ready."
                else "Mithi Tiny v1 verification/load error."
            } else {
                if (st.ready) "ASSET-007 local synthesis backend ready."
                else "ASSET-007 backend is not ready."
            }
            return TtsState(
                ready = st.ready,
                speaking = false,
                engineInfo = st.message.ifBlank { fallbackLabel }
            )
        }
        if (backend != null && !legacyBackendAccepted) {
            return TtsState(
                ready = false,
                speaking = false,
                engineInfo = "Rejected TTS backend '${backend.voiceAssetId}': only ${centralProfile.assetId}, Mithi Tiny, or Mithi v1 Edge may be used."
            )
        }
        return TtsState(
            ready = false,
            speaking = false,
            engineInfo = "Main Assistant voice ${centralProfile.assetId} is selected, but its local synthesis backend is not installed. No substitute voice will be used."
        )
    }

    /**
     * Phase 2 & Phase 1 unified entry point for speaking AI replies with explicit
     * voice ID enforcement and detailed fail-closed Result.
     */
    fun requestSpeechSynthesis(
        text: String,
        requestedVoiceId: String = activeVoiceAssetId,
        localeTag: String = "auto",
        rate: Float = CentralVoiceConfig.DEFAULT_RATE,
        pitch: Float = CentralVoiceConfig.DEFAULT_PITCH
    ): Result<Long> {
        val isAuthorizedVoice = requestedVoiceId == MainAssistantVoiceContract.REQUIRED_ASSET_ID ||
            requestedVoiceId in MithiContract.AUTHORIZED_VOICE_IDS ||
            requestedVoiceId in MithiEdgeContract.AUTHORIZED_VOICE_IDS
        if (!isAuthorizedVoice) {
            assetManager.assertAllowedVoiceId(requestedVoiceId).onFailure { err ->
                return Result.failure(err)
            }
        }
        if (text.isBlank()) {
            return Result.failure(IllegalArgumentException("Cannot synthesize empty response text."))
        }

        val prepared = CentralVoiceConfig.prepareUtterance(text, localeTag, rate, pitch)
        if (prepared.chunks.isEmpty()) {
            return Result.failure(IllegalArgumentException("Prepared utterance contains no speakable text."))
        }

        // Strict isolation: never silently substitute Mithi Tiny Satvik/Charvi when caller explicitly requests ASSET-007
        if (requestedVoiceId == MainAssistantVoiceContract.REQUIRED_ASSET_ID) {
            if (backend != null) {
                if (!legacyBackendAccepted) {
                    return Result.failure(
                        IllegalStateException("Rejected non-ASSET-007 backend '${backend.voiceAssetId}'.")
                    )
                }
                if (!backend.state.value.ready) {
                    return Result.failure(
                        IllegalStateException("BLOCKED: ${backend.state.value.engineInfo}")
                    )
                }
                val seq = generationSeq.incrementAndGet()
                backend.stop()
                for (chunk in prepared.chunks) {
                    if (generationSeq.get() != seq) break
                    backend.speak(
                        text = chunk,
                        localeTag = prepared.languageTag,
                        rate = prepared.rate,
                        pitch = prepared.pitch
                    )
                }
                return Result.success(seq)
            }

            val kit = voiceKit
            if (kit != null && activeVoiceAssetId == MainAssistantVoiceContract.REQUIRED_ASSET_ID) {
                val status = kit.status()
                if (!status.ready) {
                    val msg = "BLOCKED: ${status.message.ifBlank { "ASSET-007 backend unavailable." }}"
                    _localState.value = TtsState(ready = false, speaking = false, engineInfo = msg)
                    return Result.failure(IllegalStateException(msg))
                }
                val seq = generationSeq.incrementAndGet()
                launchVoiceKitUtterance(seq, kit, prepared, speakerId = null, writerTemp = null)
                return Result.success(seq)
            }

            val blockedMsg =
                "BLOCKED: ${asset007State.value.ttsSynthesisBlockedReason} " +
                    "Temporary Mithi Tiny voices will never substitute ASSET-007."
            return Result.failure(IllegalStateException(blockedMsg))
        }

        // Upgraded 10-voice engine: MITHI-EDGE-* (Oomni/mithi-v1-edge, 47.6M IndicBERT)
        if (requestedVoiceId in MithiEdgeContract.AUTHORIZED_VOICE_IDS) {
            val eKit = edgeVoiceKit
            if (eKit == null) {
                val blockedMsg = "BLOCKED: Mithi v1 Edge backend is not enabled in this VoiceService instance."
                _localState.value = TtsState(ready = false, speaking = false, engineInfo = blockedMsg)
                return Result.failure(IllegalStateException(blockedMsg))
            }
            val status = eKit.status()
            if (!status.ready) {
                val msg = "BLOCKED: ${status.message.ifBlank { "Mithi v1 Edge backend unavailable." }}"
                _localState.value = TtsState(ready = false, speaking = false, engineInfo = msg)
                return Result.failure(IllegalStateException(msg))
            }
            if (selectedVoiceEngine != MithiVoiceEngine.EDGE) {
                mithiBackendInstance?.unloadModel()
                selectedVoiceEngine = MithiVoiceEngine.EDGE
            }
            val requestedEdgeProfile = MithiEdgeSpeaker.fromVoiceAssetId(requestedVoiceId) ?: getMithiEdgeSpeaker()
            val seq = generationSeq.incrementAndGet()
            launchVoiceKitUtterance(
                seq = seq,
                kit = eKit,
                prepared = prepared,
                speakerId = requestedEdgeProfile.id,
                writerTemp = getMithiProsodyPreset().writerTemp
            )
            return Result.success(seq)
        }

        // Temporary Main Assistant voice: MITHI-TINY-SATVIK or MITHI-TINY-CHARVI
        val kit = voiceKit
        if (kit != null && activeVoiceAssetId in MithiContract.AUTHORIZED_VOICE_IDS) {
            val status = kit.status()
            if (!status.ready) {
                val msg = "BLOCKED: ${status.message.ifBlank { "Mithi Tiny v1 backend unavailable." }}"
                _localState.value = TtsState(ready = false, speaking = false, engineInfo = msg)
                return Result.failure(IllegalStateException(msg))
            }
            if (selectedVoiceEngine != MithiVoiceEngine.TINY) {
                mithiEdgeBackend?.unloadModel()
                selectedVoiceEngine = MithiVoiceEngine.TINY
            }
            val requestedProfile = MithiSpeakerProfile.fromVoiceAssetId(requestedVoiceId) ?: getMithiSpeaker()
            val seq = generationSeq.incrementAndGet()
            launchVoiceKitUtterance(
                seq = seq,
                kit = kit,
                prepared = prepared,
                speakerId = requestedProfile.id,
                writerTemp = getMithiProsodyPreset().writerTemp
            )
            return Result.success(seq)
        }

        val blockedMsg = "BLOCKED: Mithi Tiny v1 (${requestedVoiceId}) is not active in this VoiceService instance."
        _localState.value = TtsState(ready = false, speaking = false, engineInfo = blockedMsg)
        return Result.failure(IllegalStateException(blockedMsg))
    }

    /**
     * Convenience wrapper matching PR #12 `VoiceService.speak(...)` signature while preserving
     * centralized sequence cancellation and punctuation formatting.
     */
    fun speak(
        text: String,
        localeTag: String = "en-IN",
        rate: Float = CentralVoiceConfig.DEFAULT_RATE,
        pitch: Float = CentralVoiceConfig.DEFAULT_PITCH
    ) {
        requestSpeechSynthesis(
            text = text,
            requestedVoiceId = activeDisplayVoiceId(),
            localeTag = localeTag,
            rate = rate,
            pitch = pitch
        )
    }

    fun unloadActiveVoiceModel() {
        stop()
        mithiBackendInstance?.unloadModel()
        mithiEdgeBackend?.unloadModel()
        _localState.value = computeInitialTtsState()
    }

    /**
     * Synthesizes a single utterance through [ReusableVoiceKit] synchronously/suspending for
     * callers and tests verifying generated WAV bytes directly alongside sequence cancellation.
     */
    suspend fun synthesizeResponseForTestOrPlayback(
        text: String,
        localeHint: String = "auto",
        rate: Float = CentralVoiceConfig.DEFAULT_RATE,
        pitch: Float = CentralVoiceConfig.DEFAULT_PITCH,
        speakerId: String? = null,
        writerTemp: Float? = null
    ): Result<List<VoiceAudio>> {
        val kit = if (selectedVoiceEngine == MithiVoiceEngine.EDGE && edgeVoiceKit != null) {
            edgeVoiceKit
        } else {
            voiceKit
        } ?: return Result.failure(
            IllegalStateException("BLOCKED: No local VoiceBackend is installed.")
        )
        val status = kit.status()
        if (!status.ready) {
            return Result.failure(IllegalStateException("BLOCKED: ${status.message}"))
        }
        val prepared = CentralVoiceConfig.prepareUtterance(text, localeHint, rate, pitch)
        if (prepared.chunks.isEmpty()) {
            return Result.failure(IllegalArgumentException("Empty response cannot be synthesized."))
        }
        val defaultSpeaker = if (kit === edgeVoiceKit) getMithiEdgeSpeaker().id else getMithiSpeaker().id
        val seq = generationSeq.incrementAndGet()
        val outputs = mutableListOf<VoiceAudio>()
        return runCatching {
            for (chunk in prepared.chunks) {
                if (generationSeq.get() != seq) {
                    error("Speech generation cancelled by newer response sequence.")
                }
                val audio = kit.synthesize(
                    VoiceSynthesisRequest(
                        text = chunk,
                        languageTag = prepared.languageTag,
                        rate = prepared.rate,
                        pitch = prepared.pitch,
                        speakerId = speakerId ?: defaultSpeaker,
                        writerTemp = writerTemp ?: getMithiProsodyPreset().writerTemp
                    )
                )
                if (generationSeq.get() != seq) {
                    error("Stale speech generation discarded after synthesis.")
                }
                outputs.add(audio)
            }
            outputs.toList()
        }
    }

    private fun launchVoiceKitUtterance(
        seq: Long,
        kit: ReusableVoiceKit,
        prepared: com.example.voice.PreparedUtterance,
        speakerId: String? = null,
        writerTemp: Float? = null
    ) {
        activeSpeechJob?.cancel()
        stopActiveAudioTrackOnly()
        activeSpeechJob = scope.launch {
            playbackMutex.withLock {
                if (generationSeq.get() != seq) return@withLock
                val labelVoice = when {
                    speakerId != null && kit === edgeVoiceKit -> MithiEdgeSpeaker.fromId(speakerId).voiceAssetId
                    speakerId != null -> MithiSpeakerProfile.fromId(speakerId).voiceAssetId
                    else -> activeDisplayVoiceId()
                }
                _localState.value = TtsState(
                    ready = true,
                    speaking = true,
                    engineInfo = "Speaking via $labelVoice (${prepared.languageTag})"
                )
                val focusGranted = requestAssistantAudioFocus()
                var synthesisFailed = false
                try {
                    for (chunk in prepared.chunks) {
                        if (generationSeq.get() != seq) break
                        val audio = kit.synthesize(
                            VoiceSynthesisRequest(
                                text = chunk,
                                languageTag = prepared.languageTag,
                                rate = prepared.rate,
                                pitch = prepared.pitch,
                                speakerId = speakerId,
                                writerTemp = writerTemp
                            )
                        )
                        if (generationSeq.get() != seq) break
                        playWavAudioBlocking(seq, audio)
                        if (_localState.value.engineInfo.startsWith("Audio") ||
                            _localState.value.engineInfo.contains("empty audio buffer")
                        ) {
                            synthesisFailed = true
                            break
                        }
                    }
                } catch (t: Throwable) {
                    synthesisFailed = true
                    _localState.value = TtsState(
                        ready = kit.status().ready,
                        speaking = false,
                        engineInfo = "$activeVoiceAssetId synthesis interrupted/failed: ${t.message}"
                    )
                } finally {
                    if (focusGranted) abandonAssistantAudioFocus()
                    if (generationSeq.get() == seq && !synthesisFailed) {
                        val st = kit.status()
                        _localState.value = TtsState(
                            ready = st.ready,
                            speaking = false,
                            engineInfo = if (st.ready) {
                                st.message.ifBlank { "$activeVoiceAssetId local synthesis backend ready." }
                            } else {
                                st.message
                            }
                        )
                    }
                }
            }
        }
    }

    private fun playWavAudioBlocking(seq: Long, audio: VoiceAudio) {
        if (generationSeq.get() != seq) return
        val pcm = extractPcm16FromWavOrRaw(audio.bytes)
        if (pcm.isEmpty()) {
            _localState.value = _localState.value.copy(
                speaking = false,
                engineInfo = "$activeVoiceAssetId returned empty audio buffer."
            )
            return
        }

        val channelMask = if (audio.channels <= 1) {
            AudioFormat.CHANNEL_OUT_MONO
        } else {
            AudioFormat.CHANNEL_OUT_STEREO
        }
        val minBuf = runCatching {
            AudioTrack.getMinBufferSize(
                audio.sampleRateHz,
                channelMask,
                AudioFormat.ENCODING_PCM_16BIT
            )
        }.getOrDefault(4096)
        if (minBuf <= 0) {
            _localState.value = _localState.value.copy(
                speaking = false,
                engineInfo = "AudioTrack unsupported for ${audio.sampleRateHz} Hz (code=$minBuf)."
            )
            return
        }
        val streamBufSize = (minBuf * 2).coerceAtLeast(8192)

        val track = runCatching {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANT)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setSampleRate(audio.sampleRateHz)
                        .setChannelMask(channelMask)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .build()
                )
                .setBufferSizeInBytes(streamBufSize)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        }.getOrElse { err ->
            _localState.value = _localState.value.copy(
                speaking = false,
                engineInfo = "AudioTrack init failed: ${err.message ?: err::class.java.simpleName}"
            )
            return
        }

        if (track.state != AudioTrack.STATE_INITIALIZED) {
            runCatching { track.release() }
            _localState.value = _localState.value.copy(
                speaking = false,
                engineInfo = "AudioTrack could not initialize on this device (check audio output/permissions)."
            )
            return
        }

        activeAudioTrack = track
        try {
            track.play()
            var offset = 0
            val chunkSize = streamBufSize.coerceAtMost(16_384)
            while (generationSeq.get() == seq && offset < pcm.size) {
                val remaining = pcm.size - offset
                val toWrite = remaining.coerceAtMost(chunkSize)
                val written = track.write(pcm, offset, toWrite)
                if (written < 0) {
                    _localState.value = _localState.value.copy(
                        speaking = false,
                        engineInfo = "AudioTrack write error (code=$written)."
                    )
                    break
                }
                if (written == 0) {
                    Thread.sleep(10L)
                } else {
                    offset += written
                }
            }
        } catch (t: Throwable) {
            if (t !is InterruptedException && generationSeq.get() == seq) {
                _localState.value = _localState.value.copy(
                    speaking = false,
                    engineInfo = "Audio playback failed: ${t.message ?: t::class.java.simpleName}"
                )
            }
        } finally {
            runCatching {
                if (track.state == AudioTrack.STATE_INITIALIZED && track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    track.stop()
                }
                track.release()
            }
            if (activeAudioTrack === track) activeAudioTrack = null
        }
    }

    private fun extractPcm16FromWavOrRaw(bytes: ByteArray): ByteArray {
        if (bytes.size >= 44 &&
            bytes[0] == 'R'.code.toByte() &&
            bytes[1] == 'I'.code.toByte() &&
            bytes[2] == 'F'.code.toByte() &&
            bytes[3] == 'F'.code.toByte()
        ) {
            var pos = 12
            while (pos + 8 <= bytes.size) {
                val chunkId = String(bytes, pos, 4, Charsets.US_ASCII)
                val chunkSize = ByteBuffer.wrap(bytes, pos + 4, 4)
                    .order(ByteOrder.LITTLE_ENDIAN)
                    .int
                val dataStart = pos + 8
                if (chunkId == "data" && chunkSize >= 0 && dataStart + chunkSize <= bytes.size) {
                    return bytes.copyOfRange(dataStart, dataStart + chunkSize)
                }
                if (chunkSize < 0) break
                pos = dataStart + chunkSize + (chunkSize % 2)
            }
            return bytes.copyOfRange(44, bytes.size)
        }
        return bytes
    }

    private fun requestAssistantAudioFocus(): Boolean {
        val am = audioManager ?: return false
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANT)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                    .build()
                activeFocusRequest = req
                am.requestAudioFocus(req) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
            } else {
                @Suppress("DEPRECATION")
                am.requestAudioFocus(
                    null,
                    AudioManager.STREAM_MUSIC,
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK
                ) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
            }
        }.getOrDefault(false)
    }

    private fun abandonAssistantAudioFocus() {
        val am = audioManager ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                activeFocusRequest?.let { am.abandonAudioFocusRequest(it) }
                activeFocusRequest = null
            } else {
                @Suppress("DEPRECATION")
                am.abandonAudioFocus(null)
            }
        }
    }

    suspend fun importAsset007(
        requestedVoiceId: String,
        b64Bytes: ByteArray,
        ownerKeyOrPassphrase: String,
        enforceCanonicalAssetHashes: Boolean = true
    ): Result<Asset007State> = assetManager.importEncryptedAsset(
        requestedVoiceId = requestedVoiceId,
        b64Bytes = b64Bytes,
        ownerKeyOrPassphrase = ownerKeyOrPassphrase,
        enforceCanonicalAssetHashes = enforceCanonicalAssetHashes
    )

    suspend fun playAsset007Sample(): Result<Unit> = assetManager.playVerifiedPreview()

    suspend fun deleteAsset007() {
        stop()
        assetManager.deleteImportedAsset()
    }

    private fun stopActiveAudioTrackOnly() {
        runCatching {
            activeAudioTrack?.let { tr ->
                if (tr.state == AudioTrack.STATE_INITIALIZED && tr.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    tr.stop()
                }
                tr.release()
            }
        }
        activeAudioTrack = null
    }

    fun stop() {
        generationSeq.incrementAndGet()
        activeSpeechJob?.cancel()
        activeSpeechJob = null
        stopActiveAudioTrackOnly()
        abandonAssistantAudioFocus()
        assetManager.stopPlayback()
        if (legacyBackendAccepted) backend?.stop()
        voiceKit?.stop()
        edgeVoiceKit?.stop()
        if (_localState.value.speaking) {
            _localState.value = _localState.value.copy(speaking = false)
        }
    }

    fun shutdown() {
        stop()
        if (legacyBackendAccepted) backend?.shutdown()
        voiceKit?.close()
        edgeVoiceKit?.close()
        scope.cancel()
    }
}
