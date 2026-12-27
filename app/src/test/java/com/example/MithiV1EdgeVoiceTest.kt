package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.platform.VoiceService
import com.example.voice.Asset007VoiceManager
import com.example.voice.mithi.MithiContract
import com.example.voice.mithi.MithiProsodyPreset
import com.example.voice.mithi.edge.MithiEdgeAssetVerifier
import com.example.voice.mithi.edge.MithiEdgeContract
import com.example.voice.mithi.edge.MithiEdgeSpeaker
import com.example.voice.mithi.edge.MithiEdgeVoiceBackend
import com.example.voice.mithi.edge.MithiVoiceEngine
import com.example.voice.mithi.edge.SentencePieceUnigram
import com.example.voice.sdk.VoiceSynthesisRequest
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.sqrt

/**
 * End-to-end JVM + ONNX Runtime 1.32.0 verification for `Oomni/mithi-v1-edge`
 * (47.6M params, IndicBERT + pure-Kotlin SentencePieceUnigram, 10 Hindi/EN voices, Apache-2.0).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MithiV1EdgeVoiceTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun parseWavRms(wav: ByteArray): Pair<Int, Double> {
        assertTrue("WAV output too short (${wav.size})", wav.size > 44)
        assertEquals("RIFF", String(wav, 0, 4, Charsets.US_ASCII))
        assertEquals("WAVE", String(wav, 8, 4, Charsets.US_ASCII))
        val channels = ByteBuffer.wrap(wav, 22, 2).order(ByteOrder.LITTLE_ENDIAN).short.toInt()
        val sr = ByteBuffer.wrap(wav, 24, 4).order(ByteOrder.LITTLE_ENDIAN).int
        assertEquals(MithiEdgeContract.CHANNELS, channels)
        assertEquals(MithiEdgeContract.SAMPLE_RATE_HZ, sr)

        val pcmBytes = wav.size - 44
        val shorts = ShortArray(pcmBytes / 2)
        ByteBuffer.wrap(wav, 44, pcmBytes).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(shorts)
        var sumSq = 0.0
        for (s in shorts) {
            val f = s.toDouble() / 32768.0
            sumSq += f * f
        }
        return sr to sqrt(sumSq / shorts.size)
    }

    @Test
    fun `edge manifest license SHA-256 verification extracts all 8 binaries and SentencePiece encodes Hindi`() {
        val verifier = MithiEdgeAssetVerifier(context)
        val manifest = verifier.inspectAssetBundleSummary().getOrThrow()
        assertEquals(MithiEdgeContract.MODEL_REPO, manifest.modelRepository)
        assertEquals(MithiEdgeContract.MODEL_REVISION, manifest.revision)
        assertEquals(MithiEdgeContract.LICENSE_ID, manifest.license)
        assertFalse(manifest.fallbackAllowed)
        assertEquals(13, manifest.assets.size)

        val ws = verifier.verifyAndExtractWorkspace().getOrThrow()
        assertTrue(ws.bertOnnx.exists() && ws.bertOnnx.length() > 10_000_000L)
        assertTrue(ws.decoderOnnx.exists() && ws.decoderOnnx.length() > 15_000_000L)
        assertTrue(ws.spieceModel.exists() && ws.spieceModel.length() > 5_000_000L)
        assertTrue(ws.old2newNpy.exists() && ws.old2newNpy.length() == 1_600_128L)

        val spm = SentencePieceUnigram(ws.spieceModel.readBytes())
        val old2new = SentencePieceUnigram.loadNpyLongArray(ws.old2newNpy.readBytes())
        assertEquals(200_000, old2new.size)

        val hiIds = spm.encode(SentencePieceUnigram.indicBertPreprocess("नमस्ते"))
        val enIds = spm.encode(SentencePieceUnigram.indicBertPreprocess("JARVIS"))
        assertTrue("Expected non-empty Hindi SPM tokens", hiIds.isNotEmpty())
        assertTrue("Expected non-empty English SPM tokens", enIds.isNotEmpty())
        assertTrue(hiIds.all { it in old2new.indices })
        assertTrue(enIds.all { it in old2new.indices })
    }

    @Test
    fun `real ORT Edge synthesizes distinct non-silent 24kHz Hindi WAV for Ahana female and Anirban male`() = runBlocking {
        val backend = MithiEdgeVoiceBackend(context)
        try {
            assertTrue(backend.status().ready)
            val ahanaWav = backend.synthesize(
                VoiceSynthesisRequest(
                    text = "नमस्ते! मैं जार्विस हूँ।",
                    languageTag = "hi-IN",
                    speakerId = MithiEdgeSpeaker.AHANA.id,
                    writerTemp = MithiProsodyPreset.BALANCED.writerTemp
                )
            )
            val (sr1, rms1) = parseWavRms(ahanaWav.bytes)
            assertEquals(24_000, sr1)
            assertTrue("Ahana Edge Hindi RMS too low: $rms1", rms1 > 0.005)
            assertEquals(MithiEdgeSpeaker.AHANA, backend.telemetry.value.activeSpeaker)
            assertTrue(backend.telemetry.value.loaded)

            backend.setSpeaker(MithiEdgeSpeaker.ANIRBAN)
            val anirbanWav = backend.synthesize(
                VoiceSynthesisRequest(
                    text = "Hello! Main JARVIS hoon.",
                    languageTag = "hinglish",
                    speakerId = MithiEdgeSpeaker.ANIRBAN.id,
                    writerTemp = MithiProsodyPreset.CRISP.writerTemp
                )
            )
            val (sr2, rms2) = parseWavRms(anirbanWav.bytes)
            assertEquals(24_000, sr2)
            assertTrue("Anirban Edge Hinglish RMS too low: $rms2", rms2 > 0.005)
            assertNotEquals(ahanaWav.bytes.contentHashCode(), anirbanWav.bytes.contentHashCode())

            backend.unloadModel()
            assertFalse(backend.telemetry.value.loaded)
        } finally {
            backend.close()
        }
    }

    @Test
    fun `VoiceService switches cleanly between Tiny and Edge while isolating ASSET-007`() = runBlocking {
        val service = VoiceService(context)
        try {
            assertEquals(MithiVoiceEngine.TINY, service.getVoiceEngine())
            assertEquals(MithiContract.VOICE_ASSET_ID, service.activeVoiceAssetId)
            assertNotNull(service.mithiEdgeTelemetry)
            assertTrue(service.mithiEdgeTelemetry!!.value.assetVerified)
            assertTrue(service.intakeSlots.any { it.slotId == MithiEdgeContract.DEFAULT_VOICE_ASSET_ID })

            service.setVoiceEngine(MithiVoiceEngine.EDGE)
            service.setMithiEdgeSpeaker(MithiEdgeSpeaker.VAIDEHI)
            assertEquals(MithiVoiceEngine.EDGE, service.getVoiceEngine())
            assertEquals(MithiEdgeSpeaker.VAIDEHI.voiceAssetId, service.activeDisplayVoiceId())

            val chunks = service.synthesizeResponseForTestOrPlayback(
                text = MithiContract.REQUIRED_PREVIEW_SENTENCE_HINDI,
                localeHint = "HI"
            ).getOrThrow()
            assertTrue(chunks.isNotEmpty())
            assertTrue(parseWavRms(chunks.first().bytes).second > 0.005)

            // ASSET-007 still strictly blocked from substitution
            val a007 = service.requestSpeechSynthesis("Hello", Asset007VoiceManager.ASSET_ID)
            assertTrue(a007.isFailure)
            assertTrue(a007.exceptionOrNull()?.message?.contains("BLOCKED") == true)

            // Forbidden voice IDs still rejected
            assertTrue(service.requestSpeechSynthesis("Hello", "ASSET-008").isFailure)
            assertTrue(service.requestSpeechSynthesis("Hello", "android-tts").isFailure)
        } finally {
            service.shutdown()
        }
    }
}
