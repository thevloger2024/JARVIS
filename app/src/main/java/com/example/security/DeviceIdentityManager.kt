package com.example.security

import android.content.Context
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyPermanentlyInvalidatedException
import android.security.keystore.KeyProperties
import com.example.data.model.DeviceAudit
import kotlinx.serialization.Serializable
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.MessageDigest
import java.security.PrivateKey
import java.security.Signature
import java.security.spec.ECGenParameterSpec

enum class IdentityKeyState(val label: String, val isHealthy: Boolean) {
    ANDROID_KEYSTORE_EC("Android Keystore EC P-256", true),
    KEYSTORE_INVALIDATED_NEEDS_RESTORE("Keystore Key Invalidated — Restore Needed", false),
    SOFTWARE_EPHEMERAL_FALLBACK("Keystore Unavailable (Software Fallback — Not Hardware-Protected)", false)
}

@Serializable
data class PortableDeviceRecord(
    val installationUuid: String,
    val friendlyLabel: String,
    val publicKeyFingerprint: String,
    val keyProtection: String,
    val manufacturer: String,
    val model: String,
    val androidVersion: String,
    val apiLevel: Int,
    val abis: List<String>,
    val firstSeenEpochMs: Long,
    val lastSeenEpochMs: Long,
    val trustedByOwner: Boolean = true
)

data class DeviceIdentitySnapshot(
    val installationUuid: String,
    val friendlyLabel: String,
    val publicKeyFingerprint: String,
    val keyState: IdentityKeyState,
    val keystoreHardwareBacked: Boolean
)

/**
 * Manages per-installation random UUID and device-bound Android Keystore asymmetric keypair.
 * Private keys NEVER leave the device or Keystore; only friendly label + SHA-256 public-key
 * fingerprint are eligible for the portable `JARVIS_CARD/devices/` registry.
 * Strictly zero IMEI, serial number, phone number, or Wi-Fi MAC access.
 */
class DeviceIdentityManager(private val context: Context) {

    fun loadOrCreateIdentity(
        installationUuid: String,
        friendlyLabel: String
    ): DeviceIdentitySnapshot {
        val label = friendlyLabel.ifBlank { "${Build.MANUFACTURER} ${Build.MODEL}".trim() }
        return try {
            val ks = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
            val existing = ks.getCertificate(IDENTITY_KEY_ALIAS)
            val cert = if (existing != null) {
                verifyKeyUsable(ks)
                ks.getCertificate(IDENTITY_KEY_ALIAS)
            } else {
                generateKeystoreKeyPair()
                ks.apply { load(null) }.getCertificate(IDENTITY_KEY_ALIAS)
            }
            val fingerprint = sha256Hex(cert.publicKey.encoded)
            DeviceIdentitySnapshot(
                installationUuid = installationUuid,
                friendlyLabel = label,
                publicKeyFingerprint = fingerprint,
                keyState = IdentityKeyState.ANDROID_KEYSTORE_EC,
                keystoreHardwareBacked = true
            )
        } catch (_: KeyPermanentlyInvalidatedException) {
            DeviceIdentitySnapshot(
                installationUuid = installationUuid,
                friendlyLabel = label,
                publicKeyFingerprint = "INVALIDATED_KEYSTORE_RESTORE_REQUIRED",
                keyState = IdentityKeyState.KEYSTORE_INVALIDATED_NEEDS_RESTORE,
                keystoreHardwareBacked = false
            )
        } catch (_: Throwable) {
            // Deterministic per-install fallback fingerprint (never uses IMEI/serial/MAC)
            val fallbackFp = sha256Hex("jarvis-local-id:$installationUuid:${context.packageName}".toByteArray())
            DeviceIdentitySnapshot(
                installationUuid = installationUuid,
                friendlyLabel = label,
                publicKeyFingerprint = fallbackFp,
                keyState = IdentityKeyState.SOFTWARE_EPHEMERAL_FALLBACK,
                keystoreHardwareBacked = false
            )
        }
    }

    fun rotateInvalidatedKey(installationUuid: String, friendlyLabel: String): DeviceIdentitySnapshot {
        runCatching {
            val ks = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
            if (ks.containsAlias(IDENTITY_KEY_ALIAS)) {
                ks.deleteEntry(IDENTITY_KEY_ALIAS)
            }
        }
        return loadOrCreateIdentity(installationUuid, friendlyLabel)
    }

    fun invalidateKeyForRecoveryTest(): Boolean = runCatching {
        val ks = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
        if (ks.containsAlias(IDENTITY_KEY_ALIAS)) {
            ks.deleteEntry(IDENTITY_KEY_ALIAS)
            true
        } else {
            false
        }
    }.getOrDefault(false)

    fun toPortableRecord(
        snapshot: DeviceIdentitySnapshot,
        audit: DeviceAudit?,
        firstSeenMs: Long,
        nowMs: Long = System.currentTimeMillis()
    ): PortableDeviceRecord = PortableDeviceRecord(
        installationUuid = snapshot.installationUuid,
        friendlyLabel = snapshot.friendlyLabel,
        publicKeyFingerprint = snapshot.publicKeyFingerprint,
        keyProtection = snapshot.keyState.label,
        manufacturer = audit?.manufacturer ?: Build.MANUFACTURER,
        model = audit?.model ?: Build.MODEL,
        androidVersion = audit?.androidVersion ?: Build.VERSION.RELEASE ?: "Unknown",
        apiLevel = audit?.apiLevel ?: Build.VERSION.SDK_INT,
        abis = audit?.abis ?: Build.SUPPORTED_ABIS.toList(),
        firstSeenEpochMs = firstSeenMs.takeIf { it > 0L } ?: nowMs,
        lastSeenEpochMs = nowMs,
        trustedByOwner = true
    )

    private fun verifyKeyUsable(ks: KeyStore) {
        val priv = ks.getKey(IDENTITY_KEY_ALIAS, null) as? PrivateKey
            ?: throw KeyPermanentlyInvalidatedException()
        val sig = Signature.getInstance("SHA256withECDSA")
        sig.initSign(priv)
        sig.update("jarvis-identity-health".toByteArray())
        sig.sign()
    }

    private fun generateKeystoreKeyPair() {
        val kpg = KeyPairGenerator.getInstance(KeyProperties.KEY_ALGORITHM_EC, KEYSTORE_PROVIDER)
        val spec = KeyGenParameterSpec.Builder(
            IDENTITY_KEY_ALIAS,
            KeyProperties.PURPOSE_SIGN or KeyProperties.PURPOSE_VERIFY
        )
            .setAlgorithmParameterSpec(ECGenParameterSpec("secp256r1"))
            .setDigests(KeyProperties.DIGEST_SHA256)
            .build()
        kpg.initialize(spec)
        kpg.generateKeyPair()
    }

    companion object {
        private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
        private const val IDENTITY_KEY_ALIAS = "jarvis_m37_device_identity_ec"

        fun sha256Hex(bytes: ByteArray): String =
            MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
    }
}

/**
 * Non-destructive rate limiter for Vault unlock & cross-device restore passphrase attempts.
 * Wrong unlock attempts incur an escalating cooldown and NEVER wipe user data.
 */
class UnlockRateLimiter(
    private val maxAttemptsBeforeCooldown: Int = 5,
    private val baseCooldownMs: Long = 30_000L
) {
    private var consecutiveFailures = 0
    private var lockedUntilMs = 0L

    fun checkAllowed(nowMs: Long = System.currentTimeMillis()): RateLimitStatus {
        return if (nowMs < lockedUntilMs) {
            val remainingSec = ((lockedUntilMs - nowMs + 999L) / 1000L).coerceAtLeast(1L)
            RateLimitStatus(allowed = false, failures = consecutiveFailures, cooldownRemainingSeconds = remainingSec)
        } else {
            RateLimitStatus(allowed = true, failures = consecutiveFailures, cooldownRemainingSeconds = 0L)
        }
    }

    fun recordFailure(nowMs: Long = System.currentTimeMillis()): RateLimitStatus {
        consecutiveFailures += 1
        if (consecutiveFailures >= maxAttemptsBeforeCooldown) {
            val multiplier = (consecutiveFailures - maxAttemptsBeforeCooldown + 1).coerceAtMost(6)
            lockedUntilMs = nowMs + baseCooldownMs * multiplier
        }
        return checkAllowed(nowMs)
    }

    fun recordSuccess() {
        consecutiveFailures = 0
        lockedUntilMs = 0L
    }
}

data class RateLimitStatus(
    val allowed: Boolean,
    val failures: Int,
    val cooldownRemainingSeconds: Long
)
