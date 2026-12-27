package com.example

import android.content.Context
import android.util.Base64
import androidx.test.core.app.ApplicationProvider
import com.example.platform.TtsState
import com.example.platform.VoiceService
import com.example.voice.Asset007Status
import com.example.voice.Asset007VoiceManager
import com.example.voice.CentralVoiceConfig
import com.example.voice.MainAssistantVoiceBackend
import com.example.voice.MainAssistantVoiceContract
import com.example.voice.sdk.VoiceAudio
import com.example.voice.sdk.VoiceBackend
import com.example.voice.sdk.VoiceProviderStatus
import com.example.voice.sdk.VoiceSynthesisRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CentralVoicePipelineTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    private class FakeVoiceKitBackend(
        private val voiceAssetId: String = MainAssistantVoiceContract.REQUIRED_ASSET_ID,
        private val ready: Boolean = true,
        private val offlineOnly: Boolean = true,
        private val rightsVerified: Boolean = true
    ) : VoiceBackend {
        val capturedRequests = mutableListOf<VoiceSynthesisRequest>()
        var stoppedCount = 0

        override fun status(): VoiceProviderStatus = VoiceProviderStatus(
            ready = ready,
            voiceAssetId = voiceAssetId,
            offlineOnly = offlineOnly,
            rightsVerified = rightsVerified,
            message = if (ready) "Mock ASSET-007 backend active" else "Not ready"
        )

        override suspend fun synthesize(request: VoiceSynthesisRequest): VoiceAudio {
            capturedRequests.add(request)
            // Minimal valid WAV header (44 bytes) + 4 PCM bytes
            val wav = ByteArray(48)
            wav[0] = 'R'.code.toByte(); wav[1] = 'I'.code.toByte(); wav[2] = 'F'.code.toByte(); wav[3] = 'F'.code.toByte()
            return VoiceAudio(bytes = wav, mimeType = "audio/wav", sampleRateHz = 24_000, channels = 1)
        }

        override fun stop() {
            stoppedCount++
        }

        override fun close() {}
    }

    private class FakeMainBackend(override val voiceAssetId: String) : MainAssistantVoiceBackend {
        override val state: StateFlow<TtsState> = MutableStateFlow(TtsState(ready = true, speaking = false, engineInfo = "Fake"))
        val spokenCalls = mutableListOf<Pair<String, String>>()
        var stopped = 0

        override fun speak(text: String, localeTag: String, rate: Float, pitch: Float) {
            spokenCalls.add(text to localeTag)
        }

        override fun stop() {
            stopped++
        }

        override fun shutdown() {}
    }

    @Test
    fun `central voice config loads ASSET-007 profile with temporary Mithi Satvik and fallback disabled`() {
        val profile = CentralVoiceConfig.loadProfile(context)
        assertEquals("ASSET-007", profile.assetId)
        assertEquals("MITHI-TINY-SATVIK", profile.temporaryActiveVoice.voiceAssetId)
        assertEquals("satvik", profile.temporaryActiveVoice.speaker)
        assertFalse(profile.temporaryActiveVoice.overwritesAsset007)
        assertFalse(profile.fallbackAllowed)
        assertFalse(profile.runtime.systemTtsFallbackAllowed)
        assertFalse(profile.runtime.hostedTtsAllowed)
        assertFalse(profile.runtime.alternateVoiceFallbackAllowed)
        assertTrue(profile.runtime.requiredLanguages.containsAll(listOf("hi-IN", "en-IN", "Hinglish")))
    }

    @Test
    fun `prepareUtterance handles English, Hindi, and Hinglish segmentation cleanly`() {
        val longSentenceA = "Battery health and local storage diagnostics have completed cleanly across all modules."
        val longSentenceB = "All local memory entries remain encrypted on device without any external network transport."
        val longSentenceC = "Temperature and free RAM remain within safe nominal operating limits for inference."
        val longSentenceD = "Verification logs have been appended to the audit trail for offline inspection."
        val en = CentralVoiceConfig.prepareUtterance("$longSentenceA $longSentenceB $longSentenceC $longSentenceD")
        assertEquals("en-IN", en.languageTag)
        assertTrue("Long English reply should split on sentence boundary", en.chunks.size >= 2)
        assertTrue(en.chunks.all { it.length <= CentralVoiceConfig.MAX_CHUNK_CHARS })

        val hi = CentralVoiceConfig.prepareUtterance("बैटरी ठीक है। सभी मॉड्यूल तैयार हैं।")
        assertEquals("hi-IN", hi.languageTag)
        assertEquals(1, hi.chunks.size)
        assertTrue(hi.chunks.first().contains("।"))

        val hg = CentralVoiceConfig.prepareUtterance("Battery kitni hai? Abhi sab theek chal raha hai.")
        assertEquals("hinglish", hg.languageTag)
        assertEquals(1, hg.chunks.size)
    }

    @Test
    fun `voice service accepts contract-verified ASSET-007 VoiceBackend and rejects non-ASSET-007 or online providers`() = runBlocking {
        val validBackend = FakeVoiceKitBackend()
        val validService = VoiceService(context, voiceKitBackend = validBackend)
        assertTrue(validService.state.value.ready)

        val audioChunks = validService.synthesizeResponseForTestOrPlayback(
            text = "Namaste boss! Sab systems ready hain.",
            localeHint = "HINGLISH"
        ).getOrThrow()
        assertEquals(1, audioChunks.size)
        assertEquals("hinglish", validBackend.capturedRequests.single().languageTag)
        validService.shutdown()

        val wrongVoice = VoiceService(context, voiceKitBackend = FakeVoiceKitBackend(voiceAssetId = "ASSET-008"))
        assertFalse(wrongVoice.state.value.ready)
        assertTrue(wrongVoice.synthesizeResponseForTestOrPlayback("Hello").isFailure)
        wrongVoice.shutdown()

        val onlineProvider = VoiceService(context, voiceKitBackend = FakeVoiceKitBackend(offlineOnly = false))
        assertFalse(onlineProvider.state.value.ready)
        assertTrue(onlineProvider.synthesizeResponseForTestOrPlayback("Hello").isFailure)
        onlineProvider.shutdown()

        val unverifiedRights = VoiceService(context, voiceKitBackend = FakeVoiceKitBackend(rightsVerified = false))
        assertFalse(unverifiedRights.state.value.ready)
        assertTrue(unverifiedRights.synthesizeResponseForTestOrPlayback("Hello").isFailure)
        unverifiedRights.shutdown()
    }

    @Test
    fun `legacy MainAssistantVoiceBackend contract routes ASSET-007 and stops prior playback`() {
        val validMain = FakeMainBackend("ASSET-007")
        val service = VoiceService(context, backend = validMain)
        val seq1 = service.requestSpeechSynthesis("First reply. Second sentence.").getOrThrow()
        val seq2 = service.requestSpeechSynthesis("Newer reply!", localeTag = "EN").getOrThrow()
        assertTrue(seq2 > seq1)
        assertEquals(2, validMain.stopped)
        assertEquals(2, validMain.spokenCalls.size)
        service.shutdown()

        val invalidMain = FakeMainBackend("ASSET-009")
        val rejectedService = VoiceService(context, backend = invalidMain)
        assertTrue(rejectedService.requestSpeechSynthesis("Should fail").isFailure)
        assertEquals(0, invalidMain.spokenCalls.size)
        rejectedService.shutdown()
    }

    @Test
    fun `Asset007VoiceManager decrypts canonical J37V1 AAD payload format cleanly`() = runBlocking {
        val mgr = Asset007VoiceManager(context)
        mgr.deleteImportedAsset()

        val key = ByteArray(32) { (it + 7).toByte() }
        val keyB64 = Base64.encodeToString(key, Base64.NO_WRAP)
        val nonce = ByteArray(12).also { SecureRandom().nextBytes(it) }
        val plain = "OggS-j37v1-canonical-aad-test".toByteArray()
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(128, nonce))
        cipher.updateAAD("MARK37-JARVIS|ASSET-007|MAIN_ASSISTANT_VOICE_REFERENCE|v1".toByteArray(Charsets.US_ASCII))
        val ct = cipher.doFinal(plain)
        val j37Payload = "J37V1".toByteArray(Charsets.US_ASCII) + nonce + ct
        val b64 = Base64.encodeToString(j37Payload, Base64.NO_WRAP).toByteArray(Charsets.UTF_8)

        val res = mgr.importEncryptedAsset(
            requestedVoiceId = "ASSET-007",
            b64Bytes = b64,
            ownerKeyOrPassphrase = keyB64,
            enforceCanonicalAssetHashes = false
        ).getOrThrow()

        assertEquals(Asset007Status.IMPORTED_VERIFIED, res.status)
        assertArrayEquals(plain, mgr.decryptForAuthorizedPlayback().getOrThrow())
        mgr.deleteImportedAsset()
    }
}
