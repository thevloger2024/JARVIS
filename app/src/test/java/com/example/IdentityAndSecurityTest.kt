package com.example

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.test.core.app.ApplicationProvider
import com.example.data.catalog.LanguagePackRepository
import com.example.data.db.JarvisDatabaseHelper
import com.example.data.model.AuditEvent
import com.example.data.model.DeviceAudit
import com.example.data.model.DiagnosticCheck
import com.example.data.model.PowerMode
import com.example.data.model.VaultNote
import com.example.data.prefs.JarvisPreferences
import com.example.notifications.NotificationBridge
import com.example.platform.DeviceAuditProvider
import com.example.platform.VaultCrypto
import com.example.power.PowerGovernor
import com.example.recovery.DiagnosticsRecoveryManager
import com.example.security.DeviceIdentityManager
import com.example.security.UnlockRateLimiter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * Phase 2 Tests: P2-T01 .. P2-T10
 * Security baseline, manifest least-privilege, per-install UUID + Keystore identity,
 * Vault encryption & export boundary, Power Governor, Notification Bridge, and Pack Catalog.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class IdentityAndSecurityTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `p2_t01 manifest omits INTERNET, broad storage, phone state, and silent install permissions`() {
        val pm = context.packageManager
        val pkgInfo = pm.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS or PackageManager.GET_PROVIDERS)
        val requested = pkgInfo.requestedPermissions?.toSet() ?: emptySet()

        assertFalse("INTERNET must be absent", Manifest.permission.INTERNET in requested)
        assertFalse("READ_EXTERNAL_STORAGE must be absent", Manifest.permission.READ_EXTERNAL_STORAGE in requested)
        assertFalse("WRITE_EXTERNAL_STORAGE must be absent", Manifest.permission.WRITE_EXTERNAL_STORAGE in requested)
        assertFalse("READ_PHONE_STATE must be absent", Manifest.permission.READ_PHONE_STATE in requested)
        assertFalse("REQUEST_INSTALL_PACKAGES must be absent", Manifest.permission.REQUEST_INSTALL_PACKAGES in requested)
        assertTrue("RECORD_AUDIO expected optional", Manifest.permission.RECORD_AUDIO in requested)
        assertTrue("POST_NOTIFICATIONS expected", Manifest.permission.POST_NOTIFICATIONS in requested)

        val providers = pkgInfo.providers?.map { it.authority } ?: emptyList()
        assertTrue("Scoped FileProvider missing", providers.contains("${context.packageName}.fileprovider"))
    }

    @Test
    fun `p2_t02 static source scan finds zero IMEI, MAC, cloud AI, or OS TextToSpeech code usages`() {
        val srcDir = locateMainJavaDir()
        assertTrue("Main source dir must exist: ${srcDir.absolutePath}", srcDir.exists())
        val forbiddenPatterns = listOf(
            "android.speech.tts.TextToSpeech",
            "getImei(",
            "getDeviceId(",
            "ANDROID_ID",
            "getMacAddress(",
            "Firebase.ai",
            "signInAnonymously(",
            "com.google.ai.client.generativeai",
            "HttpURLConnection",
            "OkHttpClient",
            "Retrofit",
            "android.webkit.WebView"
        )
        val violations = mutableListOf<String>()
        srcDir.walkTopDown()
            .filter { it.isFile && (it.extension == "kt" || it.extension == "java") }
            .forEach { file ->
                val text = file.readText()
                forbiddenPatterns.forEach { pat ->
                    if (text.contains(pat)) {
                        violations += "${file.name}: contains '$pat'"
                    }
                }
            }
        assertTrue("Forbidden code patterns detected: $violations", violations.isEmpty())
    }

    @Test
    fun `p2_t03 installation UUID is random, non-empty, persists, and identity avoids hardware IDs`() = runBlocking {
        val prefs = JarvisPreferences(context)
        val id1 = prefs.ensureInstallationId()
        val id2 = prefs.ensureInstallationId()
        assertTrue(id1.isNotBlank())
        assertEquals(id1, id2)

        val snap = prefs.flow.first()
        assertEquals(id1, snap.installationId)
        assertTrue(snap.firstSeenEpochMs > 0L)

        val identityMgr = DeviceIdentityManager(context)
        val identity = identityMgr.loadOrCreateIdentity(id1, "Test Handset")
        assertEquals(id1, identity.installationUuid)
        assertEquals("Test Handset", identity.friendlyLabel)
        assertTrue(identity.publicKeyFingerprint.length == 64)
        assertEquals(identity.keystoreHardwareBacked, identity.keyState.isHealthy)

        prefs.setDeviceLabel("POCO M6 Dev")
        assertEquals("POCO M6 Dev", prefs.flow.first().deviceLabel)
    }

    @Test
    fun `p2_t04 identity key rotation preserves install UUID and rate limiter is non-destructive`() {
        val identityMgr = DeviceIdentityManager(context)
        val rotated = identityMgr.rotateInvalidatedKey("uuid-alpha", "Owner Device")
        assertEquals("uuid-alpha", rotated.installationUuid)
        assertTrue(rotated.publicKeyFingerprint.length == 64)

        val limiter = UnlockRateLimiter(maxAttemptsBeforeCooldown = 3, baseCooldownMs = 30_000L)
        assertTrue(limiter.checkAllowed(1000L).allowed)
        limiter.recordFailure(1000L)
        limiter.recordFailure(2000L)
        val locked = limiter.recordFailure(3000L)
        assertFalse("Cooldown must block on 3rd failure", locked.allowed)
        assertEquals(30L, locked.cooldownRemainingSeconds)

        // After cooldown elapses, unlock succeeds cleanly
        assertTrue(limiter.checkAllowed(35_000L).allowed)
        limiter.recordSuccess()
        assertEquals(0, limiter.checkAllowed(35_000L).failures)
    }

    @Test
    fun `p2_t05 vault crypto keeps secrets out of plain export and diagnostics redacts tokens`() = runBlocking {
        val testKey = javax.crypto.KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()
        val vault = VaultCrypto(context, keyProvider = { testKey })
        vault.wipeVault()
        val secretNote = VaultNote("V1", "Recovery Code", "otp=987654 sk_live_SECRETTOKEN99", 100L)
        assertTrue(vault.saveNotes(listOf(secretNote)).isSuccess)
        val reloaded = vault.loadNotes().getOrThrow()
        assertEquals(1, reloaded.size)
        assertEquals("Recovery Code", reloaded.first().title)

        // Encrypted file on disk must never contain plaintext secret
        val encFile = File(context.filesDir, "vault_encrypted.enc")
        assertTrue(encFile.exists())
        assertFalse(encFile.readText().contains("SECRETTOKEN99"))

        val db = JarvisDatabaseHelper(context)
        val exportJson = db.exportNonVaultJson()
        assertFalse("Non-vault export must exclude Vault secrets", exportJson.contains("SECRETTOKEN99"))

        val redacted = DiagnosticsRecoveryManager.buildRedactedExport(
            audit = DeviceAuditProvider(context).collectAudit("uuid-test"),
            checks = listOf(DiagnosticCheck("D1", "Test", "WARN", "otp=123456 Bearer secret_jwt", "hint")),
            auditEvents = listOf(AuditEvent("A1", "ACT-1", "password=mySecretPassword", "Low", "OK", 1L))
        )
        assertFalse(redacted.contains("123456"))
        assertFalse(redacted.contains("secret_jwt"))
        assertFalse(redacted.contains("mySecretPassword"))
        assertTrue(redacted.contains("[REDACTED]"))
    }

    @Test
    fun `p2_t05b vault crypto fails closed when Android Keystore is unavailable`() = runBlocking {
        if (!VaultCrypto.isKeystoreAvailable()) {
            val defaultVault = VaultCrypto(context)
            defaultVault.wipeVault()
            val saveResult = defaultVault.saveNotes(
                listOf(VaultNote("V-FAIL", "Blocked Note", "must-not-write", 100L))
            )
            assertTrue("Vault must fail closed without AndroidKeyStore", saveResult.isFailure)
            assertFalse(
                "No encrypted file should be written using a fallback key",
                File(context.filesDir, "vault_encrypted.enc").exists()
            )
        }
    }

    @Test
    fun `p2_t06 notification bridge honors quiet hours and channel setup`() {
        val bridge = NotificationBridge(context)
        bridge.ensureChannel()
        val postedQuiet = bridge.postLocalAlertIfPermitted(1, "Title", "Body", quietHoursEnabled = true)
        assertFalse("Quiet hours must suppress notifications", postedQuiet)
    }

    @Test
    fun `p2_t07_to_t08 power governor enforces thermal, critical battery, power-saver, and low-memory safety`() {
        val baseAudit = DeviceAuditProvider(context).collectAudit("uuid-1").copy(
            batteryPercent = 80,
            isCharging = false,
            batteryTempC = 32f,
            thermalStatus = "None (Nominal)",
            isPowerSaveMode = false,
            lowMemory = false
        )

        val healthyTask = PowerGovernor.evaluate(PowerMode.TASK, baseAudit)
        assertEquals(PowerMode.TASK, healthyTask.effectiveMode)
        assertTrue(healthyTask.heavyOperationsPermitted)

        val hot = PowerGovernor.evaluate(PowerMode.TASK, baseAudit.copy(thermalStatus = "Severe", batteryTempC = 45f))
        assertEquals(PowerMode.RECOVERY, hot.effectiveMode)
        assertFalse(hot.heavyOperationsPermitted)
        assertTrue(hot.autoSafetyOverrideActive)

        val lowBat = PowerGovernor.evaluate(PowerMode.ACTIVE, baseAudit.copy(batteryPercent = 12, isCharging = false))
        assertEquals(PowerMode.DEEP_SLEEP, lowBat.effectiveMode)
        assertFalse(lowBat.heavyOperationsPermitted)

        val saver = PowerGovernor.evaluate(PowerMode.TASK, baseAudit.copy(isPowerSaveMode = true))
        assertEquals(PowerMode.WATCH, saver.effectiveMode)
        assertFalse(saver.heavyOperationsPermitted)

        val lowMem = PowerGovernor.evaluate(PowerMode.ACTIVE, baseAudit.copy(lowMemory = true))
        assertFalse(lowMem.heavyOperationsPermitted)
    }

    @Test
    fun `p2_t09_to_t10 language pack catalog loads L0 offline entries and database restores non-vault snapshot`() = runBlocking {
        val repo = LanguagePackRepository(context)
        val catalog = repo.loadCatalog()
        assertTrue("Expected at least 65 language packs", catalog.packs.size >= 65)
        assertEquals("DENY", catalog.defaultNetworkPolicy)
        assertTrue(catalog.packs.all { it.supportLevel == "L0" && !it.runtimeInstalled })

        val db = JarvisDatabaseHelper(context)
        val health = db.checkHealth()
        assertTrue(health.first)

        val restoreJson = """
            {
              "tasks": [{"id": "TASK-RESTORE-1", "title": "Restored Task", "agentId": "A-13", "status": "QUEUED", "riskLevel": "Low"}],
              "memories": [{"id": "MEM-RESTORE-1", "title": "Restored Note", "content": "Offline memory intact", "language": "English"}]
            }
        """.trimIndent()
        val count = db.restoreNonVaultJson(restoreJson).getOrThrow()
        assertEquals(2, count)
        assertTrue(db.getTasks().any { it.id == "TASK-RESTORE-1" })
        assertTrue(db.getMemories().any { it.id == "MEM-RESTORE-1" })
        assertNotEquals(0, db.getAuditEvents().size)
    }

    private fun locateMainJavaDir(): File {
        val candidates = listOf(
            File("src/main/java/com/example"),
            File("app/src/main/java/com/example")
        )
        return candidates.firstOrNull { it.exists() } ?: candidates.first()
    }
}
