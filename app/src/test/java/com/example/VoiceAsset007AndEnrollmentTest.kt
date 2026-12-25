package com.example

import android.content.Context
import android.util.Base64
import androidx.test.core.app.ApplicationProvider
import com.example.platform.VoiceService
import com.example.voice.Asset007Status
import com.example.voice.Asset007VoiceManager
import com.example.voice.VoiceEnrollmentManager
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Phase 2 Tests: P2-T40 .. P2-T50
 * Strict ASSET-007 Main Assistant Voice exclusivity, AES-256-GCM owner import & checksum enforcement,
 * zero OS/cloud TTS fallback, one-time encrypted owner voice enrollment, non-sole-auth, portable restore,
 * delete, and 50-cycle deterministic stress loop.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class VoiceAsset007AndEnrollmentTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun createEncryptedBase64Envelope(plainBytes: ByteArray, ownerKey: String): ByteArray {
        val keyBytes = MessageDigest.getInstance("SHA-256").digest(ownerKey.toByteArray(Charsets.UTF_8))
        val iv = ByteArray(12).also { SecureRandom().nextBytes(it) }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(keyBytes, "AES"), GCMParameterSpec(128, iv))
        val ct = cipher.doFinal(plainBytes)
        val combined = iv + ct
        return Base64.encodeToString(combined, Base64.NO_WRAP).toByteArray(Charsets.UTF_8)
    }

    private fun syntheticPcm(freqHz: Double, count: Int = 3200): ShortArray =
        ShortArray(count) { i ->
            val envelope = if ((i / 200) % 2 == 0) 1.0 else 0.35
            (kotlin.math.sin(2.0 * Math.PI * freqHz * i / 16000.0) * 14000.0 * envelope).toInt().toShort()
        }

    @Test
    fun `p2_t40_to_t42 clean boot blocks missing ASSET-007, exposes canonical metadata, and disables OS or cloud TTS fallback`() = runBlocking {
        val voiceService = VoiceService(context)
        voiceService.deleteAsset007()

        val assetState = voiceService.asset007State.value
        assertEquals(Asset007Status.MISSING_BLOCKED, assetState.status)
        assertEquals("ASSET-007", assetState.metadata.assetId)
        assertEquals("voice/main-assistant/ASSET-007.ogg.enc.b64", assetState.metadata.assetPath)
        assertEquals(
            "202d938029197b1f43597c63c20dd8c0d0def9a63a27dff3ff3adfe81b15df50",
            assetState.metadata.expectedSourceSha256
        )
        assertEquals(
            "37b086a19ee396c4304ab07bf91b871210ce519103684ebca06c68be69adea5d",
            assetState.metadata.expectedB64Sha256
        )
        assertEquals(
            "c3145b42bfebbae86e8572907ac22c4fd3febb5967dcd6c29012864bcba3dd19",
            assetState.metadata.expectedPayloadSha256
        )

        // Requesting synthesis must truthfully fail BLOCKED without falling back to Android TTS
        val synth = voiceService.requestSpeechSynthesis("Hello JARVIS", Asset007VoiceManager.ASSET_ID)
        assertTrue(synth.isFailure)
        assertTrue(synth.exceptionOrNull()?.message?.contains("BLOCKED") == true)

        // Substitute voice IDs ASSET-008 / ASSET-009 rejected strictly
        val sub8 = voiceService.requestSpeechSynthesis("Hi", "ASSET-008")
        assertTrue(sub8.isFailure)
        assertEquals(Asset007Status.WRONG_ASSET_REJECTED, voiceService.asset007State.value.status)

        val sub9 = voiceService.importAsset007("ASSET-009", "abc".toByteArray(), "key", false)
        assertTrue(sub9.isFailure)
        assertEquals(Asset007Status.WRONG_ASSET_REJECTED, voiceService.asset007State.value.status)
    }

    @Test
    fun `p2_t43_to_t45 ASSET-007 AES-256-GCM import verifies checksums, rejects wrong key or bad canonical hash, seals privately, and deletes cleanly`() = runBlocking {
        val mgr = Asset007VoiceManager(context)
        mgr.deleteImportedAsset()

        val fakeOgg = "OggS-synthetic-opus-stream-payload-for-test".toByteArray()
        val encB64 = createEncryptedBase64Envelope(fakeOgg, "owner-secret-key-007")

        // Strict canonical hash mode must reject mismatched official checksums
        val strictReject = mgr.importEncryptedAsset(
            requestedVoiceId = Asset007VoiceManager.ASSET_ID,
            b64Bytes = encB64,
            ownerKeyOrPassphrase = "owner-secret-key-007",
            enforceCanonicalAssetHashes = true
        )
        assertTrue(strictReject.isFailure)
        assertEquals(Asset007Status.INVALID_CHECKSUM, mgr.state.value.status)

        // Wrong owner key rejected even when canonical hashes relaxed
        val wrongKey = mgr.importEncryptedAsset(
            requestedVoiceId = Asset007VoiceManager.ASSET_ID,
            b64Bytes = encB64,
            ownerKeyOrPassphrase = "wrong-owner-key",
            enforceCanonicalAssetHashes = false
        )
        assertTrue(wrongKey.isFailure)
        assertEquals(Asset007Status.KEY_ERROR, mgr.state.value.status)

        // Valid owner import seals encrypted asset in private storage and decrypts back identically
        val valid = mgr.importEncryptedAsset(
            requestedVoiceId = Asset007VoiceManager.ASSET_ID,
            b64Bytes = encB64,
            ownerKeyOrPassphrase = "owner-secret-key-007",
            enforceCanonicalAssetHashes = false
        ).getOrThrow()
        assertEquals(Asset007Status.IMPORTED_VERIFIED, valid.status)
        assertEquals(Asset007VoiceManager.sha256Hex(fakeOgg), valid.verifiedPlaintextSha256)

        val encFile = File(context.filesDir, "asset007_private.enc")
        assertTrue(encFile.exists())
        assertFalse("Private file must be encrypted", encFile.readText().contains("OggS-synthetic"))

        val decrypted = mgr.decryptForAuthorizedPlayback().getOrThrow()
        assertArrayEquals(fakeOgg, decrypted)

        // Delete removes private files and returns to MISSING_BLOCKED
        mgr.deleteImportedAsset()
        assertFalse(encFile.exists())
        assertEquals(Asset007Status.MISSING_BLOCKED, mgr.state.value.status)
    }

    @Test
    fun `p2_t46_to_t50 one-time voice enrollment requires consent, discards raw audio, forbids sole auth, handles fallback, exports portably, and deletes`() = runBlocking {
        val enroll = VoiceEnrollmentManager(context)
        enroll.deleteProfile()

        val ownerPcm = syntheticPcm(freqHz = 220.0)

        // Consent required
        val noConsent = enroll.enrollFromPcmSamples(consentGranted = false, pcmSamples = ownerPcm)
        assertTrue(noConsent.isFailure)

        // Enroll once with consent -> rawAudioRetained is false & persists across reload without repeat prompts
        val ok = enroll.enrollFromPcmSamples(consentGranted = true, pcmSamples = ownerPcm).getOrThrow()
        assertTrue(ok.enrolled)
        assertTrue(ok.consentGranted)
        assertFalse(ok.rawAudioRetained)
        assertNotNull(ok.profileId)

        // Confirm no raw PCM audio files exist anywhere in filesDir
        val rawFiles = context.filesDir.listFiles { _, name -> name.endsWith(".wav") || name.endsWith(".pcm") || name.endsWith(".ogg") }
        assertTrue("Raw audio must never be retained", rawFiles == null || rawFiles.isEmpty())

        // Reload manager instance (simulating app restart) -> remains enrolled, no repeat test needed
        val reloaded = VoiceEnrollmentManager(context)
        assertTrue(reloaded.state.value.enrolled)
        assertFalse(reloaded.state.value.needsReEnrollment)

        // Verify exact sample matches with HIGH confidence, yet canUnlockSensitiveActions is STRICTLY FALSE
        val match = reloaded.verifySpeakerSample(ownerPcm)
        assertTrue(match.matched)
        assertFalse("Voice MUST NEVER unlock sensitive actions alone", match.canUnlockSensitiveActions)
        assertFalse(match.fallbackRequired)

        // Dissimilar acoustic profile falls back cleanly instead of authenticating
        val nonMatchPcm = ShortArray(3200) { i -> if (i < 400) 20000 else 0 }
        val low = reloaded.verifySpeakerSample(nonMatchPcm, threshold = 0.90f)
        assertFalse(low.matched)
        assertFalse(low.canUnlockSensitiveActions)
        assertTrue(low.fallbackRequired)

        // Portable passphrase export & restore onto fresh profile state
        val envelope = reloaded.exportPortableEncryptedTemplate("voice-portable-pass").getOrThrow()
        assertFalse("Exported portable envelope must not leak private Keystore keys", envelope.contains("AndroidKeyStore"))

        reloaded.deleteProfile()
        assertFalse(reloaded.state.value.enrolled)
        assertNull(reloaded.state.value.profileId)

        // Wrong passphrase refused
        assertTrue(reloaded.importPortableEncryptedTemplate(envelope, "wrong-pass").isFailure)

        // Correct passphrase restores cleanly
        val restored = reloaded.importPortableEncryptedTemplate(envelope, "voice-portable-pass").getOrThrow()
        assertTrue(restored.enrolled)
        assertEquals(ok.profileId, restored.profileId)

        reloaded.deleteProfile()
        assertFalse(reloaded.state.value.enrolled)
    }

    @Test
    fun `p2_stress_50_cycles_voice_asset_and_enrollment_roundtrip`() = runBlocking {
        val mgr = Asset007VoiceManager(context)
        val enroll = VoiceEnrollmentManager(context)
        repeat(50) { i ->
            val ogg = "ogg-sample-cycle-$i".toByteArray()
            val b64 = createEncryptedBase64Envelope(ogg, "key-$i")
            val res = mgr.importEncryptedAsset(Asset007VoiceManager.ASSET_ID, b64, "key-$i", enforceCanonicalAssetHashes = false)
            assertTrue("Cycle $i ASSET-007 import", res.isSuccess)
            assertArrayEquals(ogg, mgr.decryptForAuthorizedPlayback().getOrThrow())
            mgr.deleteImportedAsset()

            val pcm = syntheticPcm(freqHz = 180.0 + i)
            val en = enroll.enrollFromPcmSamples(consentGranted = true, pcmSamples = pcm)
            assertTrue("Cycle $i enrollment", en.isSuccess)
            val verify = enroll.verifySpeakerSample(pcm)
            assertTrue(verify.matched)
            assertFalse(verify.canUnlockSensitiveActions)
            enroll.deleteProfile()
        }
    }
}
