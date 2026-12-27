package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.core.bridge.BrainExecutionStatus
import com.example.data.model.ChatMessage
import com.example.data.model.DeviceAudit
import com.example.data.model.PowerMode
import com.example.engine.ChatTemplateFormatter
import com.example.engine.EngineBackend
import com.example.engine.EngineCoordinator
import com.example.engine.EngineErrorCode
import com.example.engine.EngineGenerateEnvelope
import com.example.engine.EngineHealthSnapshot
import com.example.engine.EngineLifecycleState
import com.example.engine.EngineLoadEnvelope
import com.example.engine.EngineLoadResponse
import com.example.engine.EngineTokenChunk
import com.example.engine.LocalInferenceEngine
import com.example.engine.MindChatMessage
import com.example.engine.MindEnginePipeline
import com.example.engine.ModelToolCallParser
import com.example.engine.Utf8StreamDecoder
import com.example.platform.VoiceService
import com.example.voice.Asset007VoiceManager
import com.example.voice.mithi.MithiContract
import com.example.voice.mithi.MithiProsodyPreset
import com.example.voice.mithi.MithiSpeakerProfile
import com.example.voice.mithi.MithiTinyVoiceBackend
import com.example.voice.sdk.VoiceSynthesisRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.sqrt

/**
 * Prototype 3 verification covering:
 * 1. Real ONNX Runtime dual-voice synthesis (Satvik male vs Charvi female) for Hindi/Hinglish
 * 2. Prosody preset switching & VoiceService MITHI-TINY-CHARVI authorization / ASSET-007 isolation
 * 3. Mind & Engine primitives (Utf8StreamDecoder, ChatTemplateFormatter, ModelToolCallParser)
 * 4. EngineCoordinator state machine, offline/RAM/thermal gates, streaming, cancel, idle unload
 * 5. MindEnginePipeline honest deterministic fallback and neural path with untrusted tool calls
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Prototype3VoiceAndEngineTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun sampleAudit(
        availRamMb: Long = 2048L,
        lowMemory: Boolean = false,
        thermalStatus: String = "NONE"
    ) = DeviceAudit(
        manufacturer = "Xiaomi",
        model = "POCO M6 5G",
        device = "air",
        hardware = "mt6835",
        androidVersion = "14",
        apiLevel = 34,
        securityPatch = "2026-01-01",
        buildFingerprint = "test",
        abis = listOf("arm64-v8a"),
        totalRamMb = 4096L,
        availRamMb = availRamMb,
        lowMemory = lowMemory,
        totalStorageGb = 128.0,
        availStorageGb = 40.0,
        batteryPercent = 80,
        isCharging = false,
        batteryTempC = 32.0f,
        batteryHealth = "GOOD",
        isPowerSaveMode = false,
        thermalStatus = thermalStatus,
        locale = "en-IN",
        densityDpi = 440,
        screenResolution = "1080x2460",
        cpuCores = 8,
        installationId = "test-install"
    )

    private class FakeLocalInferenceEngine(
        private val replyChunks: List<String> = listOf("Namaste ", "owner! ", "<tool_call>{\"tool_id\":\"device.status\",\"arguments\":{}}</tool_call>")
    ) : LocalInferenceEngine {
        override val runtimeName: String = "fake-local-llm"
        private var loaded = false
        private var modelId: String? = null
        var unloadCalls = 0

        override fun health(): EngineHealthSnapshot = EngineHealthSnapshot(
            loaded = loaded,
            modelId = modelId,
            actualBackend = if (loaded) EngineBackend.CPU else EngineBackend.NONE,
            runtimeName = runtimeName,
            offlineOnly = true
        )

        override suspend fun load(envelope: EngineLoadEnvelope): EngineLoadResponse {
            loaded = true
            modelId = envelope.modelId
            return EngineLoadResponse(
                loaded = true,
                modelId = envelope.modelId,
                actualBackend = EngineBackend.CPU,
                loadTimeMs = 12.0,
                runtimeName = runtimeName
            )
        }

        override fun streamGenerate(envelope: EngineGenerateEnvelope): Flow<EngineTokenChunk> = flow {
            replyChunks.forEachIndexed { idx, piece ->
                emit(
                    EngineTokenChunk(
                        invocationId = envelope.invocationId,
                        sequence = idx,
                        text = piece,
                        isFinal = idx == replyChunks.lastIndex
                    )
                )
            }
        }

        override suspend fun unload() {
            loaded = false
            modelId = null
            unloadCalls++
        }
    }

    private fun computeRms(wav: ByteArray): Double {
        assertTrue(wav.size > 44)
        val pcmBytes = wav.size - 44
        val shorts = ShortArray(pcmBytes / 2)
        ByteBuffer.wrap(wav, 44, pcmBytes).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(shorts)
        var sumSq = 0.0
        for (s in shorts) {
            val f = s.toDouble() / 32768.0
            sumSq += f * f
        }
        return sqrt(sumSq / shorts.size)
    }

    @Test
    fun `real ORT synthesizes distinct Hindi WAV audio for Satvik male and Charvi female`() = runBlocking {
        val backend = MithiTinyVoiceBackend(context)
        try {
            val text = "नमस्ते! मैं जार्विस हूँ।"
            val satvikAudio = backend.synthesize(
                VoiceSynthesisRequest(
                    text = text,
                    languageTag = "hi-IN",
                    speakerId = MithiSpeakerProfile.SATVIK.id,
                    writerTemp = MithiProsodyPreset.CRISP.writerTemp
                )
            )
            assertEquals("satvik", backend.telemetry.value.activeSpeaker)
            assertEquals(MithiContract.VOICE_ASSET_ID, backend.telemetry.value.activeVoiceId)
            assertTrue("Satvik Hindi audio should be non-silent", computeRms(satvikAudio.bytes) > 0.005)

            backend.setSpeaker(MithiSpeakerProfile.CHARVI)
            backend.setProsodyPreset(MithiProsodyPreset.EXPRESSIVE)
            val charviAudio = backend.synthesize(
                VoiceSynthesisRequest(
                    text = text,
                    languageTag = "hi-IN",
                    speakerId = MithiSpeakerProfile.CHARVI.id,
                    writerTemp = MithiProsodyPreset.CRISP.writerTemp
                )
            )
            assertEquals("charvi", backend.telemetry.value.activeSpeaker)
            assertEquals(MithiContract.CHARVI_VOICE_ASSET_ID, backend.telemetry.value.activeVoiceId)
            assertEquals(MithiProsodyPreset.EXPRESSIVE, backend.telemetry.value.activeProsodyPreset)
            assertTrue("Charvi Hindi audio should be non-silent", computeRms(charviAudio.bytes) > 0.005)
            assertNotEquals(
                "Satvik and Charvi style vectors must produce distinct WAV waveforms",
                satvikAudio.bytes.contentHashCode(),
                charviAudio.bytes.contentHashCode()
            )
        } finally {
            backend.close()
        }
    }

    @Test
    fun `VoiceService authorizes Charvi alongside Satvik while blocking ASSET-007 substitution`() = runBlocking {
        val service = VoiceService(context)
        try {
            service.setMithiSpeaker(MithiSpeakerProfile.CHARVI)
            assertEquals(MithiSpeakerProfile.CHARVI, service.getMithiSpeaker())
            assertTrue(service.intakeSlots.any { it.slotId == MithiContract.CHARVI_VOICE_ASSET_ID })

            val charviChunks = service.synthesizeResponseForTestOrPlayback(
                text = MithiContract.REQUIRED_PREVIEW_SENTENCE_HINDI,
                localeHint = "HI",
                speakerId = MithiSpeakerProfile.CHARVI.id
            ).getOrThrow()
            assertTrue(charviChunks.isNotEmpty())
            assertTrue(computeRms(charviChunks.first().bytes) > 0.005)

            val asset007Req = service.requestSpeechSynthesis("Hello", Asset007VoiceManager.ASSET_ID)
            assertTrue(asset007Req.isFailure)
            assertTrue(asset007Req.exceptionOrNull()?.message?.contains("BLOCKED") == true)

            val badVoice = service.requestSpeechSynthesis("Hello", "ASSET-008")
            assertTrue(badVoice.isFailure)
        } finally {
            service.shutdown()
        }
    }

    @Test
    fun `Utf8StreamDecoder preserves split Devanagari Hindi and emoji codepoints`() {
        val decoder = Utf8StreamDecoder()
        val original = "नमस्ते JARVIS 😊"
        val raw = original.toByteArray(Charsets.UTF_8)
        val out = StringBuilder()
        // Feed 1 byte at a time to force every multi-byte boundary to split
        for (b in raw) {
            out.append(decoder.feed(byteArrayOf(b)))
        }
        out.append(decoder.flush())
        assertEquals(original, out.toString())
    }

    @Test
    fun `ChatTemplateFormatter trims older turns and rejects oversized latest Hindi turn`() {
        val fmt = ChatTemplateFormatter("chatml")
        val prompt = fmt.format(
            listOf(
                MindChatMessage("system", "Offline JARVIS"),
                MindChatMessage("user", "Old message " + "word ".repeat(30)),
                MindChatMessage("assistant", "Old reply " + "word ".repeat(30)),
                MindChatMessage("user", "Hi")
            ),
            maxPromptTokens = 40
        )
        assertEquals("chatml", prompt.templateId)
        assertTrue(prompt.droppedMessages >= 1)
        assertTrue(prompt.prompt.contains("<|im_start|>user\nHi<|im_end|>"))
        assertTrue(prompt.prompt.endsWith("<|im_start|>assistant\n"))

        val oversized = runCatching {
            fmt.format(
                listOf(MindChatMessage("user", "नमस्ते ".repeat(80))),
                maxPromptTokens = 32
            )
        }
        assertTrue(oversized.isFailure)
    }

    @Test
    fun `ModelToolCallParser extracts valid calls and rejects malformed or oversized blocks`() {
        val raw = """
            Checking status now.
            <tool_call>{"tool_id":"device.status","arguments":{"detail":true}}</tool_call>
            <tool_call>{"tool_id":"BAD ID","arguments":{}}</tool_call>
            <tool_call>{not valid json}</tool_call>
            <tool_call>{"tool_id":"memory.search","arguments":{"q":"${"a".repeat(9000)}"}}</tool_call>
        """.trimIndent()
        val parsed = ModelToolCallParser.parse(raw)
        assertEquals("Checking status now.", parsed.cleanText)
        assertEquals(1, parsed.toolCalls.size)
        assertEquals("device.status", parsed.toolCalls.first().toolId)
        assertEquals(3, parsed.rejectedBlocks)
    }

    @Test
    fun `EngineCoordinator enforces offline policy, resource gates, lifecycle, and MindEnginePipeline fallback`() = runBlocking {
        var fakeNow = 1_000L
        val fakeEngine = FakeLocalInferenceEngine()
        val coordinator = EngineCoordinator(
            engine = fakeEngine,
            idleUnloadMs = 10_000L,
            clockMs = { fakeNow }
        )
        val validSha = "a".repeat(64)

        // Remote URL rejected
        val urlResp = coordinator.loadModel(
            EngineLoadEnvelope(
                modelId = "m1",
                artifactPath = "https://example.com/model.gguf",
                modelFormat = "gguf",
                sha256 = validSha,
                contextTokens = 1024,
                estimatedRamMb = 512
            ),
            audit = sampleAudit(),
            powerMode = PowerMode.ACTIVE
        )
        assertFalse(urlResp.loaded)
        assertEquals(EngineErrorCode.OFFLINE_POLICY_VIOLATION, urlResp.error?.code)

        // Recovery mode defers load
        val recResp = coordinator.loadModel(
            EngineLoadEnvelope(
                modelId = "m1",
                artifactPath = "models/test.gguf",
                modelFormat = "gguf",
                sha256 = validSha,
                contextTokens = 1024,
                estimatedRamMb = 512
            ),
            audit = sampleAudit(),
            powerMode = PowerMode.RECOVERY
        )
        assertFalse(recResp.loaded)
        assertEquals(EngineErrorCode.THERMAL_DEFERRED, recResp.error?.code)

        // Severe thermal / low RAM blocked
        val lowRamResp = coordinator.loadModel(
            EngineLoadEnvelope(
                modelId = "m1",
                artifactPath = "models/test.gguf",
                modelFormat = "gguf",
                sha256 = validSha,
                contextTokens = 1024,
                estimatedRamMb = 1024
            ),
            audit = sampleAudit(availRamMb = 300L, lowMemory = true),
            powerMode = PowerMode.ACTIVE
        )
        assertFalse(lowRamResp.loaded)
        assertEquals(EngineErrorCode.LOW_MEMORY, lowRamResp.error?.code)

        // Pipeline uses honest deterministic fallback after rejected load (ERROR state) and when UNLOADED
        val pipeline = MindEnginePipeline(coordinator = coordinator)
        val errOut = pipeline.processTurn(
            userText = "hello",
            history = emptyList(),
            localeHint = "EN",
            audit = sampleAudit(),
            powerMode = PowerMode.ACTIVE,
            agents = emptyList(),
            packs = emptyList(),
            memories = emptyList(),
            tasks = emptyList(),
            voiceSummary = "Mithi Tiny ready"
        )
        assertFalse(errOut.usedLocalLlm)
        assertEquals(BrainExecutionStatus.OK, errOut.brainResponse.status)
        assertTrue(errOut.brainResponse.sourceNote.contains("Engine Error"))

        coordinator.unload("Reset to unloaded")
        val unloadedOut = pipeline.processTurn(
            userText = "hello",
            history = emptyList(),
            localeHint = "EN",
            audit = sampleAudit(),
            powerMode = PowerMode.ACTIVE,
            agents = emptyList(),
            packs = emptyList(),
            memories = emptyList(),
            tasks = emptyList(),
            voiceSummary = "Mithi Tiny ready"
        )
        assertFalse(unloadedOut.usedLocalLlm)
        assertEquals(BrainExecutionStatus.OK, unloadedOut.brainResponse.status)
        assertTrue(unloadedOut.brainResponse.sourceNote.contains("Engine Unloaded"))

        // Valid load -> READY -> MindEnginePipeline executes local LLM + parses tool proposal
        val okResp = coordinator.loadModel(
            EngineLoadEnvelope(
                modelId = "test-llm",
                artifactPath = "models/test.gguf",
                modelFormat = "gguf",
                sha256 = validSha,
                contextTokens = 1024,
                estimatedRamMb = 512
            ),
            audit = sampleAudit(),
            powerMode = PowerMode.ACTIVE
        )
        assertTrue(okResp.loaded)
        assertEquals(EngineLifecycleState.READY, coordinator.snapshot.value.lifecycle)

        val llmOut = pipeline.processTurn(
            userText = "check status",
            history = listOf(ChatMessage("m1", "c1", true, "Hi", "Owner", "EN", "typed", 1L)),
            localeHint = "EN",
            audit = sampleAudit(),
            powerMode = PowerMode.ACTIVE,
            agents = emptyList(),
            packs = emptyList(),
            memories = emptyList(),
            tasks = emptyList(),
            voiceSummary = "Mithi Tiny ready"
        )
        assertTrue(llmOut.usedLocalLlm)
        assertEquals("Namaste owner!", llmOut.brainResponse.replyText)
        assertNotNull(llmOut.engineResult)
        assertEquals(1, llmOut.engineResult!!.parsed.toolCalls.size)
        assertEquals("device.status", llmOut.engineResult!!.parsed.toolCalls.first().toolId)
        assertNull(llmOut.engineResult!!.error)

        // Idle unload triggers only after timeout (1 explicit reset unload + 1 idle unload = 2)
        assertFalse(coordinator.unloadIfIdle())
        fakeNow += 15_000L
        assertTrue(coordinator.unloadIfIdle())
        assertEquals(EngineLifecycleState.UNLOADED, coordinator.snapshot.value.lifecycle)
        assertEquals(2, fakeEngine.unloadCalls)
    }
}
