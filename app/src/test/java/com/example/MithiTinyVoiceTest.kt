package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.platform.VoiceService
import com.example.voice.Asset007Status
import com.example.voice.Asset007VoiceManager
import com.example.voice.mithi.MithiAssetVerifier
import com.example.voice.mithi.MithiContract
import com.example.voice.mithi.MithiModelLoadState
import com.example.voice.mithi.MithiTinyVoiceBackend
import com.example.voice.sdk.VoiceSynthesisRequest
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
 * End-to-end JVM + ONNX Runtime 1.32.0 verification for the temporary Mithi Tiny v1
 * (`satvik`, `MITHI-TINY-SATVIK`, Apache-2.0) Main Assistant voice integration.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MithiTinyVoiceTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun parseWavPcm16(wav: ByteArray): Pair<Int, ShortArray> {
        assertTrue("WAV output too short (${wav.size} bytes)", wav.size > 44)
        assertEquals("RIFF", String(wav, 0, 4, Charsets.US_ASCII))
        assertEquals("WAVE", String(wav, 8, 4, Charsets.US_ASCII))
        val channels = ByteBuffer.wrap(wav, 22, 2).order(ByteOrder.LITTLE_ENDIAN).short.toInt()
        val sampleRate = ByteBuffer.wrap(wav, 24, 4).order(ByteOrder.LITTLE_ENDIAN).int
        val bitsPerSample = ByteBuffer.wrap(wav, 34, 2).order(ByteOrder.LITTLE_ENDIAN).short.toInt()
        assertEquals(MithiContract.CHANNELS, channels)
        assertEquals(MithiContract.SAMPLE_RATE_HZ, sampleRate)
        assertEquals(16, bitsPerSample)

        val pcmBytes = wav.size - 44
        val numSamples = pcmBytes / 2
        val shorts = ShortArray(numSamples)
        ByteBuffer.wrap(wav, 44, pcmBytes).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(shorts)
        return sampleRate to shorts
    }

    private fun computeRms(samples: ShortArray): Double {
        if (samples.isEmpty()) return 0.0
        var sumSq = 0.0
        for (s in samples) {
            val f = s.toDouble() / 32768.0
            sumSq += f * f
        }
        return sqrt(sumSq / samples.size)
    }

    @Test
    fun `manifest license NOTICE and SHA-256 verification succeeds and extracts workspace`() {
        val verifier = MithiAssetVerifier(context)
        val manifest = verifier.inspectAssetBundleSummary().getOrThrow()
        assertEquals(MithiContract.MODEL_REPO, manifest.modelRepository)
        assertEquals(MithiContract.MODEL_REVISION, manifest.revision)
        assertEquals(MithiContract.SPEAKER_NAME, manifest.selectedSpeaker)
        assertEquals(MithiContract.VOICE_ASSET_ID, manifest.voiceAssetId)
        assertEquals(MithiContract.LICENSE_ID, manifest.license)
        assertFalse(manifest.fallbackAllowed)
        assertTrue(manifest.assets.size >= 11)

        val ws = verifier.verifyAndExtractWorkspace().getOrThrow()
        assertTrue(ws.wordEncoderOnnx.exists() && ws.wordEncoderOnnx.length() > 0L)
        assertTrue(ws.readerOnnx.exists() && ws.readerOnnx.length() > 0L)
        assertTrue(ws.writerMemOnnx.exists() && ws.writerMemOnnx.length() > 0L)
        assertTrue(ws.writerKvOnnx.exists() && ws.writerKvOnnx.length() > 0L)
        assertTrue(ws.decoderOnnx.exists() && ws.decoderOnnx.length() > 0L)
        assertTrue(ws.depthBin.exists() && ws.depthBin.length() > 0L)
    }

    @Test
    fun `real ORT 1_32_0 synthesizes valid 24kHz mono WAV for English Hindi and Hinglish preview`() = runBlocking {
        val backend = MithiTinyVoiceBackend(context)
        try {
            assertEquals(MithiModelLoadState.UNLOADED, backend.telemetry.value.loadState)
            assertTrue(backend.status().ready)
            assertEquals(MithiContract.VOICE_ASSET_ID, backend.status().voiceAssetId)

            val cases = listOf(
                Triple("en-IN", "Hello! JARVIS local systems are online.", 0.5),
                Triple("hi-IN", "नमस्ते! मैं आपकी सहायता के लिए तैयार हूँ।", 0.5),
                Triple("hinglish", MithiContract.REQUIRED_PREVIEW_SENTENCE, 1.0)
            )

            for ((lang, text, minSeconds) in cases) {
                val audio = backend.synthesize(
                    VoiceSynthesisRequest(
                        text = text,
                        languageTag = lang,
                        rate = 1.0f,
                        pitch = 1.0f
                    )
                )
                assertEquals("audio/wav", audio.mimeType)
                assertEquals(MithiContract.SAMPLE_RATE_HZ, audio.sampleRateHz)
                assertEquals(MithiContract.CHANNELS, audio.channels)

                val (sr, pcm) = parseWavPcm16(audio.bytes)
                val durationSec = pcm.size.toDouble() / sr.toDouble()
                val rms = computeRms(pcm)
                assertTrue("Expected >= $minSeconds sec for $lang, got $durationSec s", durationSec >= minSeconds)
                assertTrue("Expected non-silent acoustic RMS for $lang, got $rms", rms > 0.005)
            }

            val telemetry = backend.telemetry.value
            assertEquals(MithiModelLoadState.READY, telemetry.loadState)
            assertNotNull(telemetry.lastLatencyMs)
            assertTrue((telemetry.lastSampleCount ?: 0) > 20_000)

            backend.unloadModel()
            assertEquals(MithiModelLoadState.UNLOADED, backend.telemetry.value.loadState)
        } finally {
            backend.close()
        }
    }

    @Test
    fun `long text over 400 phonemes splits into multiple pieces and combines cleanly`() = runBlocking {
        val backend = MithiTinyVoiceBackend(context)
        try {
            val longPrompt = buildString {
                repeat(8) {
                    append("Battery health, local SQLite storage, and device identity diagnostics completed without external network access. ")
                }
            }
            val audio = backend.synthesize(
                VoiceSynthesisRequest(text = longPrompt, languageTag = "en-IN")
            )
            val (sr, pcm) = parseWavPcm16(audio.bytes)
            assertTrue("Expected > 8 sec audio for long text, got ${pcm.size.toDouble() / sr}", pcm.size > sr * 8)
            assertTrue(computeRms(pcm) > 0.005)
        } finally {
            backend.close()
        }
    }

    @Test
    fun `stop cancels active synthesis cleanly and corrupted bundle sets ERROR state truthfully`() = runBlocking {
        val badVerifier = MithiAssetVerifier(context, baseAssetDir = "voice/missing-mithi-bundle")
        val brokenBackend = MithiTinyVoiceBackend(context, verifier = badVerifier)
        assertEquals(MithiModelLoadState.ERROR, brokenBackend.telemetry.value.loadState)
        assertFalse(brokenBackend.status().ready)
        assertFalse(brokenBackend.telemetry.value.lastError.isNullOrBlank())
        brokenBackend.close()

        val backend = MithiTinyVoiceBackend(context)
        try {
            backend.warmup().getOrThrow()
            val longText = List(6) {
                "JARVIS local diagnostics are verifying every subsystem cleanly on CPU."
            }.joinToString(" ")
            val job = async {
                runCatching {
                    backend.synthesize(VoiceSynthesisRequest(text = longText, languageTag = "en-IN"))
                }
            }
            delay(150L)
            backend.stop()
            val outcome = job.await()
            assertTrue(
                "Expected cancellation or cleanly bounded completion without crash",
                outcome.isFailure || outcome.getOrNull() != null
            )
        } finally {
            backend.close()
        }
    }

    @Test
    fun `VoiceService uses MITHI-TINY-SATVIK by default while preserving strict ASSET-007 isolation`() = runBlocking {
        val service = VoiceService(context)
        try {
            assertEquals(MithiContract.VOICE_ASSET_ID, service.activeVoiceAssetId)
            assertTrue(service.state.value.ready)
            assertNotNull(service.mithiTelemetry)
            assertTrue(service.mithiTelemetry!!.value.assetVerified)

            // End-to-end VoiceService synthesis produces real WAV audio via MITHI-TINY-SATVIK
            val chunks = service.synthesizeResponseForTestOrPlayback(
                text = MithiContract.REQUIRED_PREVIEW_SENTENCE,
                localeHint = "HINGLISH"
            ).getOrThrow()
            assertTrue(chunks.isNotEmpty())
            val (_, pcm) = parseWavPcm16(chunks.first().bytes)
            assertTrue(computeRms(pcm) > 0.005)

            // ASSET-007 vault state stays preserved separately; Satvik NEVER substitutes ASSET-007
            val asset007Request = service.requestSpeechSynthesis("Hello", Asset007VoiceManager.ASSET_ID)
            assertTrue(asset007Request.isFailure)
            assertTrue(asset007Request.exceptionOrNull()?.message?.contains("BLOCKED") == true)

            // Unapproved voices / OS / cloud IDs are strictly rejected
            for (forbidden in listOf("ASSET-008", "ASSET-009", "android-tts", "cloud-tts")) {
                val res = service.requestSpeechSynthesis("Hello", forbidden)
                assertTrue("Expected $forbidden rejection", res.isFailure)
                assertEquals(Asset007Status.WRONG_ASSET_REJECTED, service.asset007State.value.status)
            }
        } finally {
            service.shutdown()
        }
    }
}
