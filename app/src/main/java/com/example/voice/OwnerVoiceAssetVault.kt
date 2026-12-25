package com.example.voice

import android.content.Context
import android.util.Base64
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.io.File
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Imports ASSET-007 from the encrypted Android asset into app-private storage.
 * The unlock key is supplied explicitly by the owner and is never persisted.
 */
object OwnerVoiceAssetVault {
    private const val KEY_ALIAS = "jarvis.main-assistant.voice.asset-007.v1"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val TAG_BITS = 128
    private const val NONCE_BYTES = 12
    private const val MAX_ENCODED_CHARS = 200_000
    private const val MAX_PAYLOAD_BYTES = 150_000

    private val encryptedMagic = "J37V1".toByteArray(StandardCharsets.US_ASCII)
    private val localMagic = "J37K1".toByteArray(StandardCharsets.US_ASCII)
    private val aad = "MARK37-JARVIS|ASSET-007|MAIN_ASSISTANT_VOICE_REFERENCE|v1"
        .toByteArray(StandardCharsets.US_ASCII)

    private fun storedFile(context: Context) =
        File(context.noBackupFilesDir, "voice/main-assistant/ASSET-007.reference.kgcm")

    fun isUnlocked(context: Context) = storedFile(context.applicationContext).isFile

    /**
     * Unlock key is a 32-byte AES key, Base64-encoded in a separate private file.
     * Call only from an explicit owner-controlled import flow; never log the key.
     */
    fun unlockBundledReference(context: Context, ownerKeyBase64: String): Result<Unit> =
        runCatching {
            require(ownerKeyBase64.isNotBlank()) { "Owner voice unlock key is required." }
            val ownerKey = Base64.decode(ownerKeyBase64.trim(), Base64.DEFAULT)
            try {
                require(ownerKey.size == 32) { "Owner voice unlock key must decode to 32 bytes." }
                val app = context.applicationContext
                val encoded = app.assets.open(MainAssistantVoiceContract.REFERENCE_ASSET_PATH)
                    .bufferedReader(StandardCharsets.US_ASCII).use { it.readText() }
                require(encoded.length in 1..MAX_ENCODED_CHARS) { "Encrypted voice asset size is invalid." }

                val payload = Base64.decode(encoded.trim(), Base64.DEFAULT)
                try {
                    require(payload.size in (encryptedMagic.size + NONCE_BYTES + 16)..MAX_PAYLOAD_BYTES) {
                        "Encrypted voice payload size is invalid."
                    }
                    require(payload.copyOfRange(0, encryptedMagic.size).contentEquals(encryptedMagic)) {
                        "Encrypted voice payload header is invalid."
                    }

                    val nonceStart = encryptedMagic.size
                    val nonce = payload.copyOfRange(nonceStart, nonceStart + NONCE_BYTES)
                    val encryptedBody = payload.copyOfRange(nonceStart + NONCE_BYTES, payload.size)
                    try {
                        val decrypt = Cipher.getInstance(TRANSFORMATION)
                        decrypt.init(
                            Cipher.DECRYPT_MODE,
                            SecretKeySpec(ownerKey, "AES"),
                            GCMParameterSpec(TAG_BITS, nonce)
                        )
                        decrypt.updateAAD(aad)
                        val plaintext = decrypt.doFinal(encryptedBody)
                        try {
                            require(plaintext.size.toLong() == MainAssistantVoiceContract.SOURCE_AUDIO_BYTES) {
                                "ASSET-007 byte count does not match its manifest."
                            }
                            require(sha256(plaintext) == MainAssistantVoiceContract.SOURCE_AUDIO_SHA256) {
                                "ASSET-007 failed SHA-256 verification."
                            }

                            val localCipher = Cipher.getInstance(TRANSFORMATION)
                            localCipher.init(Cipher.ENCRYPT_MODE, getOrCreateKeystoreKey())
                            val localNonce = localCipher.iv
                            val localCiphertext = localCipher.doFinal(plaintext)
                            try {
                                val storedPayload = localMagic + localNonce + localCiphertext
                                try {
                                    val destination = storedFile(app)
                                    val parent = destination.parentFile ?: error("Private voice path is invalid.")
                                    check(parent.mkdirs() || parent.isDirectory) {
                                        "Unable to create private voice storage."
                                    }
                                    writeAtomically(destination, storedPayload)
                                } finally {
                                    storedPayload.fill(0)
                                }
                            } finally {
                                localNonce.fill(0)
                                localCiphertext.fill(0)
                            }
                        } finally {
                            plaintext.fill(0)
                        }
                    } finally {
                        nonce.fill(0)
                        encryptedBody.fill(0)
                    }
                } finally {
                    payload.fill(0)
                }
            } finally {
                ownerKey.fill(0)
            }
        }

    /**
     * Exposes a verified temporary plaintext OGG only while a local TTS backend
     * consumes it. The temporary file and byte buffers are cleared afterwards.
     */
    fun <T> withDecryptedReference(context: Context, consume: (File) -> T): Result<T> =
        runCatching {
            val app = context.applicationContext
            val payload = storedFile(app).readBytes()
            try {
                require(payload.size >= localMagic.size + NONCE_BYTES + 16) {
                    "Stored ASSET-007 reference is truncated."
                }
                require(payload.copyOfRange(0, localMagic.size).contentEquals(localMagic)) {
                    "Stored ASSET-007 header is invalid."
                }

                val nonceStart = localMagic.size
                val nonce = payload.copyOfRange(nonceStart, nonceStart + NONCE_BYTES)
                val encryptedBody = payload.copyOfRange(nonceStart + NONCE_BYTES, payload.size)
                try {
                    val key = getKeystoreKey() ?: error("JARVIS voice encryption key is unavailable.")
                    val decrypt = Cipher.getInstance(TRANSFORMATION)
                    decrypt.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG_BITS, nonce))
                    val plaintext = decrypt.doFinal(encryptedBody)
                    try {
                        require(plaintext.size.toLong() == MainAssistantVoiceContract.SOURCE_AUDIO_BYTES)
                        require(sha256(plaintext) == MainAssistantVoiceContract.SOURCE_AUDIO_SHA256)

                        val temp = File.createTempFile("jarvis-main-voice-", ".ogg", app.cacheDir)
                        try {
                            temp.writeBytes(plaintext)
                            consume(temp)
                        } finally {
                            temp.delete()
                        }
                    } finally {
                        plaintext.fill(0)
                    }
                } finally {
                    nonce.fill(0)
                    encryptedBody.fill(0)
                }
            } finally {
                payload.fill(0)
            }
        }

    fun delete(context: Context): Result<Unit> = runCatching {
        storedFile(context.applicationContext).delete()
        val store = KeyStore.getInstance("AndroidKeyStore")
        store.load(null)
        if (store.containsAlias(KEY_ALIAS)) store.deleteEntry(KEY_ALIAS)
    }

    private fun getOrCreateKeystoreKey(): SecretKey =
        getKeystoreKey() ?: run {
            val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
            val spec = KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .setRandomizedEncryptionRequired(true)
                .build()
            generator.init(spec)
            generator.generateKey()
        }

    private fun getKeystoreKey(): SecretKey? {
        val store = KeyStore.getInstance("AndroidKeyStore")
        store.load(null)
        return store.getKey(KEY_ALIAS, null) as? SecretKey
    }

    private fun writeAtomically(destination: File, bytes: ByteArray) {
        val temp = File(destination.parentFile, "${destination.name}.tmp")
        try {
            temp.outputStream().use { out ->
                out.write(bytes)
                out.flush()
            }
            check(temp.renameTo(destination)) { "Unable to atomically store the encrypted voice reference." }
        } finally {
            temp.delete()
        }
    }

    private fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes)
            .joinToString("") { "%02x".format(it.toInt() and 0xff) }
}
