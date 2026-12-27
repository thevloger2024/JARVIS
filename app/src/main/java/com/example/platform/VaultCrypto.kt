package com.example.platform

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.example.data.model.VaultNote
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.security.KeyStore
import java.util.Arrays
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Encrypts Private Vault notes locally using Android Keystore AES-256-GCM.
 * No plaintext vault notes are persisted to SQLite, DataStore, or logs.
 *
 * Production callers MUST use the default `VaultCrypto(context)` constructor
 * (`keyProvider = null`), which fails closed if Android Keystore is unavailable.
 * [keyProvider] exists strictly for isolated JVM unit tests that lack AndroidKeyStore.
 */
class VaultCrypto(
    private val context: Context,
    private val keyProvider: (() -> SecretKey)? = null
) {

    private val vaultFile: File
        get() = File(context.filesDir, VAULT_FILE_NAME)

    private val json = Json { ignoreUnknownKeys = true }

    private fun getOrCreateSecretKey(): SecretKey {
        if (keyProvider != null) {
            return keyProvider.invoke()
        }

        val loaded = runCatching {
            val ks = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
            (ks.getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry)?.secretKey
        }.getOrNull()
        if (loaded != null) return loaded

        return runCatching {
            val keyGen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER)
            val spec = KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
            keyGen.init(spec)
            keyGen.generateKey()
        }.getOrElse { cause ->
            throw IllegalStateException(
                "Android Keystore is unavailable; Private Vault fails closed and refuses to use a fallback key.",
                cause
            )
        }
    }

    suspend fun loadNotes(): Result<List<VaultNote>> = withContext(Dispatchers.IO) {
        runCatching {
            if (!vaultFile.exists()) return@runCatching emptyList()
            val payload = vaultFile.readText()
            if (payload.isBlank()) return@runCatching emptyList()
            val parts = payload.split(":")
            require(parts.size == 2) { "Corrupt vault envelope" }
            val iv = Base64.decode(parts[0], Base64.NO_WRAP)
            val cipherText = Base64.decode(parts[1], Base64.NO_WRAP)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateSecretKey(), GCMParameterSpec(128, iv))
            val plainBytes = cipher.doFinal(cipherText)
            try {
                json.decodeFromString<List<VaultNote>>(String(plainBytes, Charsets.UTF_8))
            } finally {
                Arrays.fill(plainBytes, 0.toByte())
            }
        }
    }

    suspend fun saveNotes(notes: List<VaultNote>): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val plainBytes = json.encodeToString(notes).toByteArray(Charsets.UTF_8)
            try {
                val cipher = Cipher.getInstance(TRANSFORMATION)
                cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())
                val ivB64 = Base64.encodeToString(cipher.iv, Base64.NO_WRAP)
                val ctB64 = Base64.encodeToString(cipher.doFinal(plainBytes), Base64.NO_WRAP)
                val encoded = "$ivB64:$ctB64"
                val parent = vaultFile.parentFile ?: error("Vault directory unavailable")
                parent.mkdirs()
                val tmpFile = File(parent, "${VAULT_FILE_NAME}.tmp")
                try {
                    tmpFile.writeText(encoded)
                    if (!tmpFile.renameTo(vaultFile)) {
                        vaultFile.writeText(encoded)
                    }
                } finally {
                    if (tmpFile.exists()) tmpFile.delete()
                }
            } finally {
                Arrays.fill(plainBytes, 0.toByte())
            }
        }
    }

    suspend fun wipeVault() = withContext(Dispatchers.IO) {
        if (vaultFile.exists()) vaultFile.delete()
    }

    companion object {
        private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
        private const val KEY_ALIAS = "jarvis_m37_vault_aes_key"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val VAULT_FILE_NAME = "vault_encrypted.enc"

        fun isKeystoreAvailable(): Boolean = runCatching {
            KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
            true
        }.getOrDefault(false)
    }
}
