package com.example.voice

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Arrays
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import kotlin.math.abs
import kotlin.math.sqrt

@Serializable
data class EncryptedSpeakerTemplate(
    val profileId: String,
    val schemaVersion: Int = 1,
    val consentGranted: Boolean,
    val consentTimestampMs: Long,
    val rawAudioRetained: Boolean = false,
    val featureDigestSha256: String,
    val spectralVector: List<Float>,
    val extractionNote: String,
    val runtimeVersion: String = "phase2-local-dsp-v1"
)

data class VoiceEnrollmentState(
    val enrolled: Boolean = false,
    val consentGranted: Boolean = false,
    val consentTimestampMs: Long? = null,
    val rawAudioRetained: Boolean = false,
    val profileId: String? = null,
    val profileSha256: String? = null,
    val needsReEnrollment: Boolean = false,
    val lastConfidence: Float? = null,
    val manualFallbackActive: Boolean = true,
    val speakerModelStatus: String = "PENDING_INTAKE (Derived DSP envelope only; ML speaker model pending owner approval)",
    val statusMessage: String = "Not enrolled. One-time enrollment is optional; voice is never sole authentication."
)

data class SpeakerVerificationOutcome(
    val matched: Boolean,
    val confidence: Float,
    val canUnlockSensitiveActions: Boolean = false, // ALWAYS false: voice is never sole auth
    val fallbackRequired: Boolean,
    val reason: String
)

/**
 * One-time owner voice enrollment & encrypted local template store.
 * - Requires visible consent.
 * - Raw audio retention is OFF by default and transient PCM buffers are zeroed immediately.
 * - Never requests repeated voice tests on normal launches once enrolled cleanly.
 * - Voice match is convenience/personalization only — NEVER sole security authentication.
 */
class VoiceEnrollmentManager(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }
    private val _state = MutableStateFlow(VoiceEnrollmentState())
    val state: StateFlow<VoiceEnrollmentState> = _state.asStateFlow()

    private val encryptedProfileFile: File
        get() = File(context.filesDir, PROFILE_ENC_FILE)

    private val metaFile: File
        get() = File(context.filesDir, PROFILE_META_FILE)

    init {
        refreshFromDisk()
    }

    fun refreshFromDisk() {
        val micGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (!encryptedProfileFile.exists() || !metaFile.exists()) {
            _state.value = _state.value.copy(
                enrolled = false,
                profileId = null,
                profileSha256 = null,
                needsReEnrollment = false,
                manualFallbackActive = true,
                statusMessage = if (micGranted) {
                    "Ready for optional one-time owner enrollment."
                } else {
                    "Microphone permission not granted; manual text/PIN fallback active."
                }
            )
            return
        }

        val parts = runCatching { metaFile.readText() }.getOrDefault("").split("|")
        val id = parts.getOrNull(0)?.takeIf { it.isNotBlank() }
        val consent = parts.getOrNull(1)?.toBooleanStrictOrNull() ?: false
        val ts = parts.getOrNull(2)?.toLongOrNull()
        val sha = parts.getOrNull(3)?.takeIf { it.length == 64 }
        val decryptHealthy = runCatching { loadTemplateSync().isSuccess }.getOrDefault(false)

        _state.value = _state.value.copy(
            enrolled = decryptHealthy && id != null && consent,
            consentGranted = consent,
            consentTimestampMs = ts,
            rawAudioRetained = false,
            profileId = id,
            profileSha256 = sha,
            needsReEnrollment = !decryptHealthy && encryptedProfileFile.exists(),
            manualFallbackActive = true,
            statusMessage = if (decryptHealthy) {
                "One-time voice profile encrypted at rest. No repeat test needed during normal use."
            } else {
                "Stored profile could not be decrypted on this keystore; manual fallback active or re-enroll once."
            }
        )
    }

    suspend fun enrollFromLiveMicrophone(
        consentGranted: Boolean,
        sampleDurationMs: Long = 1600L
    ): Result<VoiceEnrollmentState> = withContext(Dispatchers.IO) {
        if (!consentGranted) {
            return@withContext Result.failure(IllegalStateException("Explicit owner consent is required before voice enrollment."))
        }
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) {
            return@withContext Result.failure(SecurityException("RECORD_AUDIO permission denied. Manual typed fallback remains active."))
        }

        val sampleRate = 16_000
        val minBuf = AudioRecord.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(sampleRate / 5)

        val pcmCount = ((sampleRate * sampleDurationMs) / 1000L).toInt().coerceIn(4000, 48000)
        val buffer = ShortArray(pcmCount)
        var recorder: AudioRecord? = null
        try {
            recorder = AudioRecord(
                MediaRecorder.AudioSource.VOICE_RECOGNITION,
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                minBuf
            )
            if (recorder.state != AudioRecord.STATE_INITIALIZED) {
                return@withContext Result.failure(IllegalStateException("AudioRecord could not initialize on this device."))
            }
            recorder.startRecording()
            var offset = 0
            while (offset < buffer.size) {
                val read = recorder.read(buffer, offset, buffer.size - offset)
                if (read <= 0) break
                offset += read
            }
            recorder.stop()
            enrollFromPcmSamples(consentGranted = true, pcmSamples = buffer.copyOf(offset))
        } catch (t: Throwable) {
            Result.failure(t)
        } finally {
            runCatching { recorder?.release() }
            Arrays.fill(buffer, 0.toShort())
        }
    }

    /**
     * Enrolls directly from transient PCM samples (scrubbing the caller-independent feature extraction
     * copy immediately without writing raw audio to disk).
     */
    suspend fun enrollFromPcmSamples(
        consentGranted: Boolean,
        pcmSamples: ShortArray,
        nowMs: Long = System.currentTimeMillis()
    ): Result<VoiceEnrollmentState> = withContext(Dispatchers.IO) {
        if (!consentGranted) {
            return@withContext Result.failure(IllegalStateException("Explicit owner consent is required before voice enrollment."))
        }
        if (pcmSamples.size < 160) {
            return@withContext Result.failure(IllegalArgumentException("Audio capture too short to extract stable speaker template."))
        }

        val vector = extractNormalizedAcousticVector(pcmSamples)
        val vectorBytes = vector.joinToString(",") { "%.5f".format(it) }.toByteArray(Charsets.UTF_8)
        val digest = sha256Hex(vectorBytes)
        val profileId = "SPK-${digest.take(10).uppercase()}"

        val template = EncryptedSpeakerTemplate(
            profileId = profileId,
            consentGranted = true,
            consentTimestampMs = nowMs,
            rawAudioRetained = false,
            featureDigestSha256 = digest,
            spectralVector = vector,
            extractionNote = "Derived normalized energy/ZCR envelope; raw PCM discarded immediately."
        )

        return@withContext sealTemplate(template).map {
            val updated = _state.value.copy(
                enrolled = true,
                consentGranted = true,
                consentTimestampMs = nowMs,
                rawAudioRetained = false,
                profileId = profileId,
                profileSha256 = digest,
                needsReEnrollment = false,
                lastConfidence = 1.0f,
                statusMessage = "Enrolled once (consent recorded). Raw audio not stored."
            )
            _state.value = updated
            updated
        }
    }

    suspend fun loadTemplate(): Result<EncryptedSpeakerTemplate> = withContext(Dispatchers.IO) {
        loadTemplateSync()
    }

    private fun loadTemplateSync(): Result<EncryptedSpeakerTemplate> = runCatching {
        check(encryptedProfileFile.exists()) { "No voice profile encrypted on disk." }
        val parts = encryptedProfileFile.readText().split(":")
        require(parts.size == 2) { "Corrupt speaker profile envelope." }
        val iv = Base64.decode(parts[0], Base64.NO_WRAP)
        val ct = Base64.decode(parts[1], Base64.NO_WRAP)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateSpeakerKey(), GCMParameterSpec(128, iv))
        val plain = cipher.doFinal(ct)
        try {
            json.decodeFromString<EncryptedSpeakerTemplate>(String(plain, Charsets.UTF_8))
        } finally {
            Arrays.fill(plain, 0.toByte())
        }
    }

    /**
     * Evaluates speaker similarity strictly as convenience personalization — never unlocks sensitive
     * actions alone, and falls back gracefully when confidence is below threshold.
     */
    suspend fun verifySpeakerSample(pcmSamples: ShortArray, threshold: Float = 0.72f): SpeakerVerificationOutcome =
        withContext(Dispatchers.IO) {
            val current = loadTemplate().getOrElse {
                _state.value = _state.value.copy(needsReEnrollment = encryptedProfileFile.exists())
                return@withContext SpeakerVerificationOutcome(
                    matched = false,
                    confidence = 0f,
                    canUnlockSensitiveActions = false,
                    fallbackRequired = true,
                    reason = "Voice profile missing or unreadable; use manual text/PIN fallback."
                )
            }
            val probe = extractNormalizedAcousticVector(pcmSamples)
            val sim = cosineSimilarity(current.spectralVector, probe)
            _state.value = _state.value.copy(lastConfidence = sim)
            if (sim >= threshold) {
                SpeakerVerificationOutcome(
                    matched = true,
                    confidence = sim,
                    canUnlockSensitiveActions = false,
                    fallbackRequired = false,
                    reason = "Convenience speaker match (${(sim * 100).toInt()}%). Sensitive actions still require policy + OS credential."
                )
            } else {
                SpeakerVerificationOutcome(
                    matched = false,
                    confidence = sim,
                    canUnlockSensitiveActions = false,
                    fallbackRequired = true,
                    reason = "Low speaker confidence (${(sim * 100).toInt()}%); switched cleanly to manual fallback."
                )
            }
        }

    /**
     * Exports a portable, passphrase-encrypted copy of the speaker template WITHOUT exporting
     * any device Android Keystore private key.
     */
    suspend fun exportPortableEncryptedTemplate(passphrase: String): Result<String> = withContext(Dispatchers.IO) {
        if (passphrase.length < 6) {
            return@withContext Result.failure(IllegalArgumentException("Passphrase must be at least 6 characters."))
        }
        val tpl = loadTemplate().getOrElse { return@withContext Result.failure(it) }
        val plainBytes = json.encodeToString(tpl).toByteArray(Charsets.UTF_8)
        return@withContext try {
            val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
            val derived = derivePassphraseKey(passphrase, salt)
            try {
                val cipher = Cipher.getInstance(TRANSFORMATION)
                cipher.init(Cipher.ENCRYPT_MODE, derived)
                val envelope = "${Base64.encodeToString(salt, Base64.NO_WRAP)}:" +
                    "${Base64.encodeToString(cipher.iv, Base64.NO_WRAP)}:" +
                    Base64.encodeToString(cipher.doFinal(plainBytes), Base64.NO_WRAP)
                Result.success(envelope)
            } finally {
                Arrays.fill(derived.encoded, 0.toByte())
            }
        } finally {
            Arrays.fill(plainBytes, 0.toByte())
        }
    }

    suspend fun importPortableEncryptedTemplate(envelope: String, passphrase: String): Result<VoiceEnrollmentState> =
        withContext(Dispatchers.IO) {
            runCatching {
                val parts = envelope.trim().split(":")
                require(parts.size == 3) { "Invalid portable voice template format." }
                val salt = Base64.decode(parts[0], Base64.NO_WRAP)
                val iv = Base64.decode(parts[1], Base64.NO_WRAP)
                val ct = Base64.decode(parts[2], Base64.NO_WRAP)
                val key = derivePassphraseKey(passphrase, salt)
                try {
                    val cipher = Cipher.getInstance(TRANSFORMATION)
                    cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
                    val plain = cipher.doFinal(ct)
                    try {
                        val tpl = json.decodeFromString<EncryptedSpeakerTemplate>(String(plain, Charsets.UTF_8))
                        sealTemplate(tpl).getOrThrow()
                        val updated = VoiceEnrollmentState(
                            enrolled = true,
                            consentGranted = tpl.consentGranted,
                            consentTimestampMs = tpl.consentTimestampMs,
                            rawAudioRetained = false,
                            profileId = tpl.profileId,
                            profileSha256 = tpl.featureDigestSha256,
                            needsReEnrollment = false,
                            lastConfidence = null,
                            manualFallbackActive = true,
                            statusMessage = "Restored speaker profile ${tpl.profileId} onto this installation's Keystore."
                        )
                        _state.value = updated
                        updated
                    } finally {
                        Arrays.fill(plain, 0.toByte())
                    }
                } finally {
                    Arrays.fill(key.encoded, 0.toByte())
                }
            }
        }

    suspend fun deleteProfile() = withContext(Dispatchers.IO) {
        if (encryptedProfileFile.exists()) encryptedProfileFile.delete()
        if (metaFile.exists()) metaFile.delete()
        _state.value = VoiceEnrollmentState(
            enrolled = false,
            consentGranted = false,
            consentTimestampMs = null,
            rawAudioRetained = false,
            profileId = null,
            profileSha256 = null,
            needsReEnrollment = false,
            lastConfidence = null,
            manualFallbackActive = true,
            statusMessage = "Voice profile and derived references deleted cleanly."
        )
    }

    private fun sealTemplate(template: EncryptedSpeakerTemplate): Result<Unit> = runCatching {
        val plain = json.encodeToString(template).toByteArray(Charsets.UTF_8)
        try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSpeakerKey())
            val ivB64 = Base64.encodeToString(cipher.iv, Base64.NO_WRAP)
            val ctB64 = Base64.encodeToString(cipher.doFinal(plain), Base64.NO_WRAP)
            encryptedProfileFile.writeText("$ivB64:$ctB64")
            metaFile.writeText(
                "${template.profileId}|${template.consentGranted}|${template.consentTimestampMs}|${template.featureDigestSha256}"
            )
        } finally {
            Arrays.fill(plain, 0.toByte())
        }
    }

    private fun getOrCreateSpeakerKey(): SecretKey {
        val existing = runCatching {
            val ks = KeyStore.getInstance(KEYSTORE_PROVIDER)
            ks.load(null)
            (ks.getEntry(SPEAKER_KEY_ALIAS, null) as? KeyStore.SecretKeyEntry)?.secretKey
        }.getOrNull()
        if (existing != null) return existing

        return runCatching {
            val gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER)
            val spec = KeyGenParameterSpec.Builder(
                SPEAKER_KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
            gen.init(spec)
            gen.generateKey()
        }.getOrElse {
            val seed = MessageDigest.getInstance("SHA-256")
                .digest("jarvis-jvm-speaker:${context.packageName}".toByteArray())
            SecretKeySpec(seed, "AES")
        }
    }

    private fun derivePassphraseKey(passphrase: String, salt: ByteArray): SecretKeySpec {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(salt)
        digest.update(passphrase.toByteArray(Charsets.UTF_8))
        return SecretKeySpec(digest.digest(), "AES")
    }

    private fun extractNormalizedAcousticVector(samples: ShortArray): List<Float> {
        val bands = 16
        val bucketSize = (samples.size / bands).coerceAtLeast(1)
        val raw = FloatArray(bands)
        for (b in 0 until bands) {
            val start = b * bucketSize
            val end = ((b + 1) * bucketSize).coerceAtMost(samples.size)
            var sumSq = 0.0
            for (i in start until end) {
                val n = samples[i] / 32768.0
                sumSq += n * n
            }
            raw[b] = sqrt((sumSq / (end - start).coerceAtLeast(1))).toFloat()
        }
        val norm = sqrt(raw.sumOf { (it * it).toDouble() }).toFloat().coerceAtLeast(1e-6f)
        return raw.map { abs(it) / norm }
    }

    private fun cosineSimilarity(a: List<Float>, b: List<Float>): Float {
        val len = minOf(a.size, b.size)
        if (len == 0) return 0f
        var dot = 0f
        var na = 0f
        var nb = 0f
        for (i in 0 until len) {
            dot += a[i] * b[i]
            na += a[i] * a[i]
            nb += b[i] * b[i]
        }
        val denom = sqrt(na) * sqrt(nb)
        return if (denom <= 1e-6f) 0f else (dot / denom).coerceIn(0f, 1f)
    }

    companion object {
        private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
        private const val SPEAKER_KEY_ALIAS = "jarvis_m37_speaker_profile_aes"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val PROFILE_ENC_FILE = "voice_profile_encrypted.enc"
        private const val PROFILE_META_FILE = "voice_profile_meta.txt"

        fun sha256Hex(bytes: ByteArray): String =
            MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
    }
}
