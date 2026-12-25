package com.example.voice

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.security.KeyStore
import java.security.MessageDigest
import java.util.Arrays
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

enum class Asset007Status(val label: String) {
    MISSING_BLOCKED("Missing / Blocked"),
    IMPORTED_VERIFIED("Verified ASSET-007 Ready"),
    INVALID_CHECKSUM("Integrity Check Failed"),
    WRONG_ASSET_REJECTED("Rejected (Non-ASSET-007)"),
    KEY_ERROR("Owner Key Decrypt Failed")
}

data class Asset007Metadata(
    val assetId: String = Asset007VoiceManager.ASSET_ID,
    val assetPath: String = Asset007VoiceManager.REQUIRED_ASSET_PATH,
    val formatDescription: String = Asset007VoiceManager.ORIGINAL_FORMAT,
    val expectedSourceSha256: String = Asset007VoiceManager.EXPECTED_ORIGINAL_SHA256,
    val expectedB64Sha256: String = Asset007VoiceManager.EXPECTED_ENCRYPTED_B64_SHA256,
    val expectedPayloadSha256: String = Asset007VoiceManager.EXPECTED_ENCRYPTED_PAYLOAD_SHA256
)

data class Asset007State(
    val status: Asset007Status = Asset007Status.MISSING_BLOCKED,
    val playing: Boolean = false,
    val importedAtEpochMs: Long? = null,
    val verifiedPayloadSha256: String? = null,
    val verifiedPlaintextSha256: String? = null,
    val verifiedByteSize: Long = 0L,
    val ttsSynthesisBlockedReason: String =
        "Live TTS synthesis BLOCKED until an authorized ASSET-007 neural voice model is installed. Generic OS & cloud TTS fallbacks are strictly disabled.",
    val lastMessage: String = "ASSET-007 encrypted asset not yet supplied. Import verified ASSET-007.ogg.enc.b64 with owner key.",
    val metadata: Asset007Metadata = Asset007Metadata()
)

/**
 * Strict Main Assistant Voice Engine locked exclusively to ASSET-007.
 * Zero generic Android TextToSpeech fallback, zero cloud TTS, and zero ASSET-008/ASSET-009 substitution.
 */
class Asset007VoiceManager(private val context: Context) {

    private val _state = MutableStateFlow(Asset007State())
    val state: StateFlow<Asset007State> = _state.asStateFlow()

    private val privateEncryptedFile: File
        get() = File(context.filesDir, PRIVATE_VAULT_ASSET_FILE)

    private val privateMetaFile: File
        get() = File(context.filesDir, PRIVATE_VAULT_META_FILE)

    private var activePlayer: MediaPlayer? = null
    private var activeTempAudio: File? = null

    init {
        refreshStatus()
    }

    fun refreshStatus() {
        val bundledPresent = hasBundledAsset()
        val privatePresent = privateEncryptedFile.exists() && privateEncryptedFile.length() > 16L
        if (privatePresent) {
            val metaParts = runCatching { privateMetaFile.readText() }.getOrDefault("").split("|")
            val payloadSha = metaParts.getOrNull(0)?.takeIf { it.length == 64 }
            val plainSha = metaParts.getOrNull(1)?.takeIf { it.length == 64 }
            val ts = metaParts.getOrNull(2)?.toLongOrNull()
            val bytes = metaParts.getOrNull(3)?.toLongOrNull() ?: privateEncryptedFile.length()
            _state.value = _state.value.copy(
                status = Asset007Status.IMPORTED_VERIFIED,
                importedAtEpochMs = ts,
                verifiedPayloadSha256 = payloadSha,
                verifiedPlaintextSha256 = plainSha,
                verifiedByteSize = bytes,
                lastMessage = "ASSET-007 stored encrypted inside Keystore-backed private storage."
            )
        } else if (bundledPresent) {
            _state.value = _state.value.copy(
                status = Asset007Status.MISSING_BLOCKED,
                lastMessage = "Bundled ASSET-007.ogg.enc.b64 detected; unlock with owner key to verify and import."
            )
        } else {
            _state.value = _state.value.copy(
                status = Asset007Status.MISSING_BLOCKED,
                importedAtEpochMs = null,
                verifiedPayloadSha256 = null,
                verifiedPlaintextSha256 = null,
                verifiedByteSize = 0L,
                lastMessage = "Required asset $REQUIRED_ASSET_PATH is missing (BLOCKED). Import with owner key when supplied."
            )
        }
    }

    fun hasBundledAsset(): Boolean = runCatching {
        context.assets.open(REQUIRED_ASSET_PATH).use { true }
    }.getOrDefault(false)

    /**
     * Validates an explicit voice ID against the strict single-voice contract.
     */
    fun assertAllowedVoiceId(requestedVoiceId: String): Result<Unit> {
        return if (requestedVoiceId == ASSET_ID) {
            Result.success(Unit)
        } else {
            _state.value = _state.value.copy(
                status = Asset007Status.WRONG_ASSET_REJECTED,
                lastMessage = "Rejected voice ID '$requestedVoiceId'. Only $ASSET_ID is authorized."
            )
            Result.failure(IllegalArgumentException("Rejected non-ASSET-007 voice asset: $requestedVoiceId"))
        }
    }

    /**
     * Imports encrypted ASSET-007 Base64 payload bytes using AES-256-GCM owner key.
     * Supports canonical checksum enforcement (for official ASSET-007.ogg.enc.b64) as well as
     * test-verified encrypted envelopes when [enforceCanonicalAssetHashes] is explicitly toggled
     * for unit verification.
     */
    suspend fun importEncryptedAsset(
        requestedVoiceId: String,
        b64Bytes: ByteArray,
        ownerKeyOrPassphrase: String,
        enforceCanonicalAssetHashes: Boolean = true
    ): Result<Asset007State> = withContext(Dispatchers.IO) {
        if (requestedVoiceId != ASSET_ID) {
            val err = IllegalArgumentException("Only $ASSET_ID is permitted; rejected $requestedVoiceId")
            _state.value = _state.value.copy(
                status = Asset007Status.WRONG_ASSET_REJECTED,
                lastMessage = err.message ?: "Rejected voice ID"
            )
            return@withContext Result.failure(err)
        }
        if (ownerKeyOrPassphrase.isBlank()) {
            val err = IllegalArgumentException("Owner decryption key or passphrase is required.")
            _state.value = _state.value.copy(
                status = Asset007Status.KEY_ERROR,
                lastMessage = err.message ?: "Missing owner key"
            )
            return@withContext Result.failure(err)
        }

        val b64Sha = sha256Hex(b64Bytes)
        if (enforceCanonicalAssetHashes && b64Sha != EXPECTED_ENCRYPTED_B64_SHA256) {
            val err = SecurityException(
                "Encrypted Base64 SHA-256 mismatch. Expected $EXPECTED_ENCRYPTED_B64_SHA256, got $b64Sha"
            )
            _state.value = _state.value.copy(
                status = Asset007Status.INVALID_CHECKSUM,
                lastMessage = err.message ?: "Checksum mismatch"
            )
            return@withContext Result.failure(err)
        }

        val payloadBytes = try {
            val clean = String(b64Bytes, Charsets.UTF_8).replace(Regex("\\s+"), "")
            Base64.decode(clean, Base64.DEFAULT)
        } catch (t: Throwable) {
            _state.value = _state.value.copy(
                status = Asset007Status.INVALID_CHECKSUM,
                lastMessage = "Malformed Base64 ASSET-007 payload: ${t.message}"
            )
            return@withContext Result.failure(t)
        }

        val payloadSha = sha256Hex(payloadBytes)
        if (enforceCanonicalAssetHashes && payloadSha != EXPECTED_ENCRYPTED_PAYLOAD_SHA256) {
            val err = SecurityException(
                "Decoded encrypted payload SHA-256 mismatch. Expected $EXPECTED_ENCRYPTED_PAYLOAD_SHA256, got $payloadSha"
            )
            _state.value = _state.value.copy(
                status = Asset007Status.INVALID_CHECKSUM,
                lastMessage = err.message ?: "Payload checksum mismatch"
            )
            return@withContext Result.failure(err)
        }

        val plainAudioBytes = try {
            decryptOwnerEnvelope(payloadBytes, ownerKeyOrPassphrase)
        } catch (t: Throwable) {
            _state.value = _state.value.copy(
                status = Asset007Status.KEY_ERROR,
                lastMessage = "Owner AES-256-GCM decryption failed: wrong key or tampered tag."
            )
            return@withContext Result.failure(t)
        }

        return@withContext try {
            val plainSha = sha256Hex(plainAudioBytes)
            if (enforceCanonicalAssetHashes && plainSha != EXPECTED_ORIGINAL_SHA256) {
                val err = SecurityException(
                    "Decrypted Ogg Opus SHA-256 mismatch. Expected $EXPECTED_ORIGINAL_SHA256, got $plainSha"
                )
                _state.value = _state.value.copy(
                    status = Asset007Status.INVALID_CHECKSUM,
                    lastMessage = err.message ?: "Plaintext checksum mismatch"
                )
                return@withContext Result.failure(err)
            }

            sealIntoPrivateKeystoreStorage(plainAudioBytes)
            val now = System.currentTimeMillis()
            privateMetaFile.writeText("$payloadSha|$plainSha|$now|${plainAudioBytes.size}")
            val updated = _state.value.copy(
                status = Asset007Status.IMPORTED_VERIFIED,
                importedAtEpochMs = now,
                verifiedPayloadSha256 = payloadSha,
                verifiedPlaintextSha256 = plainSha,
                verifiedByteSize = plainAudioBytes.size.toLong(),
                lastMessage = "Verified & Keystore-sealed ASSET-007 (${plainAudioBytes.size} bytes Ogg Opus)."
            )
            _state.value = updated
            Result.success(updated)
        } finally {
            Arrays.fill(plainAudioBytes, 0.toByte())
        }
    }

    suspend fun importBundledAsset(ownerKeyOrPassphrase: String): Result<Asset007State> =
        withContext(Dispatchers.IO) {
            val bytes = runCatching {
                context.assets.open(REQUIRED_ASSET_PATH).use { it.readBytes() }
            }.getOrElse { err ->
                _state.value = _state.value.copy(
                    status = Asset007Status.MISSING_BLOCKED,
                    lastMessage = "Bundled asset missing at assets/$REQUIRED_ASSET_PATH"
                )
                return@withContext Result.failure(err)
            }
            importEncryptedAsset(
                requestedVoiceId = ASSET_ID,
                b64Bytes = bytes,
                ownerKeyOrPassphrase = ownerKeyOrPassphrase,
                enforceCanonicalAssetHashes = true
            )
        }

    suspend fun decryptForAuthorizedPlayback(): Result<ByteArray> = withContext(Dispatchers.IO) {
        runCatching {
            check(privateEncryptedFile.exists()) { "ASSET-007 is not imported." }
            val parts = privateEncryptedFile.readText().split(":")
            require(parts.size == 2) { "Corrupt private ASSET-007 container" }
            val iv = Base64.decode(parts[0], Base64.NO_WRAP)
            val ct = Base64.decode(parts[1], Base64.NO_WRAP)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreatePrivateKey(), GCMParameterSpec(128, iv))
            cipher.doFinal(ct)
        }
    }

    suspend fun playVerifiedPreview(): Result<Unit> = withContext(Dispatchers.IO) {
        stopPlayback()
        val decrypted = decryptForAuthorizedPlayback().getOrElse { err ->
            _state.value = _state.value.copy(lastMessage = "Preview blocked: ${err.message}")
            return@withContext Result.failure(err)
        }
        val tempFile = File.createTempFile("jarvis_asset007_preview", ".ogg", context.cacheDir)
        return@withContext try {
            tempFile.writeBytes(decrypted)
            activeTempAudio = tempFile
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANT)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(tempFile.absolutePath)
                setOnCompletionListener { stopPlayback() }
                prepare()
                start()
            }
            activePlayer = player
            _state.value = _state.value.copy(
                playing = true,
                lastMessage = "Playing verified ASSET-007 owner voice sample."
            )
            Result.success(Unit)
        } catch (t: Throwable) {
            stopPlayback()
            _state.value = _state.value.copy(
                playing = false,
                lastMessage = "Playback failed on this runtime (${t.message})."
            )
            Result.failure(t)
        } finally {
            Arrays.fill(decrypted, 0.toByte())
        }
    }

    fun stopPlayback() {
        runCatching {
            activePlayer?.stop()
            activePlayer?.release()
        }
        activePlayer = null
        activeTempAudio?.let { f ->
            if (f.exists()) f.delete()
        }
        activeTempAudio = null
        if (_state.value.playing) {
            _state.value = _state.value.copy(playing = false)
        }
    }

    suspend fun deleteImportedAsset() = withContext(Dispatchers.IO) {
        stopPlayback()
        if (privateEncryptedFile.exists()) privateEncryptedFile.delete()
        if (privateMetaFile.exists()) privateMetaFile.delete()
        _state.value = _state.value.copy(
            status = Asset007Status.MISSING_BLOCKED,
            playing = false,
            importedAtEpochMs = null,
            verifiedPayloadSha256 = null,
            verifiedPlaintextSha256 = null,
            verifiedByteSize = 0L,
            lastMessage = "ASSET-007 deleted from private storage."
        )
    }

    private fun decryptOwnerEnvelope(payload: ByteArray, ownerKeyOrPassphrase: String): ByteArray {
        val j37Magic = "J37V1".toByteArray(Charsets.US_ASCII)
        val hasJ37Header = payload.size > j37Magic.size + 12 + 16 &&
            payload.copyOfRange(0, j37Magic.size).contentEquals(j37Magic)

        val keyBytes = decodeOwnerKey(ownerKeyOrPassphrase)
        return try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            if (hasJ37Header) {
                val nonceStart = j37Magic.size
                val iv = payload.copyOfRange(nonceStart, nonceStart + 12)
                val ctAndTag = payload.copyOfRange(nonceStart + 12, payload.size)
                cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(keyBytes, "AES"), GCMParameterSpec(128, iv))
                cipher.updateAAD(
                    "MARK37-JARVIS|ASSET-007|MAIN_ASSISTANT_VOICE_REFERENCE|v1"
                        .toByteArray(Charsets.US_ASCII)
                )
                cipher.doFinal(ctAndTag)
            } else {
                require(payload.size > 12 + 16) { "Encrypted payload too short for AES-GCM envelope" }
                val iv = payload.copyOfRange(0, 12)
                val ctAndTag = payload.copyOfRange(12, payload.size)
                cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(keyBytes, "AES"), GCMParameterSpec(128, iv))
                cipher.doFinal(ctAndTag)
            }
        } finally {
            Arrays.fill(keyBytes, 0.toByte())
        }
    }

    private fun decodeOwnerKey(input: String): ByteArray {
        val trimmed = input.trim()
        if (Regex("^[0-9a-fA-F]{64}$").matches(trimmed)) {
            return ByteArray(32) { i ->
                trimmed.substring(i * 2, i * 2 + 2).toInt(16).toByte()
            }
        }
        runCatching {
            val b64 = Base64.decode(trimmed, Base64.DEFAULT)
            if (b64.size == 32) return b64
        }
        return MessageDigest.getInstance("SHA-256").digest(trimmed.toByteArray(Charsets.UTF_8))
    }

    private fun sealIntoPrivateKeystoreStorage(plainBytes: ByteArray) {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreatePrivateKey())
        val ivB64 = Base64.encodeToString(cipher.iv, Base64.NO_WRAP)
        val ctB64 = Base64.encodeToString(cipher.doFinal(plainBytes), Base64.NO_WRAP)
        privateEncryptedFile.writeText("$ivB64:$ctB64")
    }

    private fun getOrCreatePrivateKey(): SecretKey {
        val loaded = runCatching {
            val ks = KeyStore.getInstance(KEYSTORE_PROVIDER)
            ks.load(null)
            (ks.getEntry(PRIVATE_KEY_ALIAS, null) as? KeyStore.SecretKeyEntry)?.secretKey
        }.getOrNull()
        if (loaded != null) return loaded

        return runCatching {
            val gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER)
            val spec = KeyGenParameterSpec.Builder(
                PRIVATE_KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
            gen.init(spec)
            gen.generateKey()
        }.getOrElse {
            // Software fallback ONLY when AndroidKeyStore is absent (e.g., plain JVM unit environment)
            val fallbackSeed = MessageDigest.getInstance("SHA-256")
                .digest("jarvis-jvm-test-asset007:${context.packageName}".toByteArray())
            SecretKeySpec(fallbackSeed, "AES")
        }
    }

    companion object {
        const val ASSET_ID = "ASSET-007"
        const val REQUIRED_ASSET_PATH = "voice/main-assistant/ASSET-007.ogg.enc.b64"
        const val ORIGINAL_FORMAT = "Ogg Opus · 36.62 s · 48,000 Hz · mono"
        const val EXPECTED_ORIGINAL_SHA256 =
            "202d938029197b1f43597c63c20dd8c0d0def9a63a27dff3ff3adfe81b15df50"
        const val EXPECTED_ENCRYPTED_B64_SHA256 =
            "37b086a19ee396c4304ab07bf91b871210ce519103684ebca06c68be69adea5d"
        const val EXPECTED_ENCRYPTED_PAYLOAD_SHA256 =
            "c3145b42bfebbae86e8572907ac22c4fd3febb5967dcd6c29012864bcba3dd19"

        private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
        private const val PRIVATE_KEY_ALIAS = "jarvis_m37_asset007_private_aes"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val PRIVATE_VAULT_ASSET_FILE = "asset007_private.enc"
        private const val PRIVATE_VAULT_META_FILE = "asset007_meta.txt"

        fun sha256Hex(bytes: ByteArray): String =
            MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
    }
}
