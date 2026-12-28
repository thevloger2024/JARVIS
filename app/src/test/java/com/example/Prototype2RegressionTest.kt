package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.core.bridge.BrainRequest
import com.example.core.bridge.KotlinOfflineBrainBridge
import com.example.data.db.JarvisDatabaseHelper
import com.example.data.model.CodeScratchpad
import com.example.data.model.PowerMode
import com.example.data.model.TaskRecord
import com.example.data.model.TaskStatus
import com.example.data.seed.JarvisCatalogSeed
import com.example.platform.DeviceAuditProvider
import com.example.platform.LocalIntentRouter
import com.example.platform.RouterOutcome
import com.example.platform.VaultCrypto
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Prototype 2 (v0.2.0-prototype2) regression tests for router fixes, new local commands,
 * truthful fail-closed diagnostics, Brain Bridge forwarding, and scratchpad export/restore.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Prototype2RegressionTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `router handles uppercase prefixes and rejects blank task or memory`() {
        val addTask = LocalIntentRouter.route(
            rawInput = "ADD TASK Audit POCO storage",
            audit = null,
            agents = JarvisCatalogSeed.agents,
            packs = emptyList(),
            memories = emptyList()
        )
        assertTrue(addTask is RouterOutcome.CreateTask)
        assertEquals("Audit POCO storage", (addTask as RouterOutcome.CreateTask).title)

        val colonTask = LocalIntentRouter.route(
            rawInput = "TASK: Verify battery temp",
            audit = null,
            agents = JarvisCatalogSeed.agents,
            packs = emptyList(),
            memories = emptyList()
        )
        assertTrue(colonTask is RouterOutcome.CreateTask)
        assertEquals("Verify battery temp", (colonTask as RouterOutcome.CreateTask).title)

        val emptyMemory = LocalIntentRouter.route(
            rawInput = "remember   ",
            audit = null,
            agents = JarvisCatalogSeed.agents,
            packs = emptyList(),
            memories = emptyList()
        )
        assertTrue(emptyMemory is RouterOutcome.Reply)
        assertTrue((emptyMemory as RouterOutcome.Reply).text.contains("cannot be empty"))
    }

    @Test
    fun `router supports prototype 2 tasks time voice status and version commands`() = runBlocking {
        val task = TaskRecord("T-1", "Test Satvik voice", "", "A-03", TaskStatus.QUEUED, "Low", 1L, 1L)
        val bridge = KotlinOfflineBrainBridge()

        val tasksResp = bridge.process(
            request = BrainRequest(text = "tasks"),
            audit = null,
            powerMode = PowerMode.ACTIVE,
            agents = JarvisCatalogSeed.agents,
            packs = emptyList(),
            memories = emptyList(),
            tasks = listOf(task)
        )
        assertTrue(tasksResp.replyText.contains("Test Satvik voice"))

        val voiceResp = bridge.process(
            request = BrainRequest(text = "voice status"),
            audit = null,
            powerMode = PowerMode.ACTIVE,
            agents = JarvisCatalogSeed.agents,
            packs = emptyList(),
            memories = emptyList(),
            voiceSummary = "MITHI-TINY-SATVIK ready; ASSET-007 isolated."
        )
        assertTrue(voiceResp.replyText.contains("MITHI-TINY-SATVIK ready"))

        val versionResp = bridge.process(
            request = BrainRequest(text = "version"),
            audit = null,
            powerMode = PowerMode.ACTIVE,
            agents = JarvisCatalogSeed.agents,
            packs = emptyList(),
            memories = emptyList()
        )
        assertTrue(versionResp.replyText.contains(com.example.BuildConfig.VERSION_NAME))

        val timeResp = bridge.process(
            request = BrainRequest(text = "samay"),
            audit = null,
            powerMode = PowerMode.ACTIVE,
            agents = JarvisCatalogSeed.agents,
            packs = emptyList(),
            memories = emptyList()
        )
        assertEquals("A-04 · Local Clock", timeResp.agentBadge)
    }

    @Test
    fun `diagnostics default mithiVoiceReady to false and report BLOCKED without Keystore`() {
        val provider = DeviceAuditProvider(context)
        val audit = provider.collectAudit("uuid-p2")
        val checks = provider.runDiagnostics(
            dbHealth = true to "ok",
            packCount = 65,
            audit = audit,
            sdFolderConnected = false
        )
        val mithi = checks.first { it.id == "DIAG-VOICE-MITHI" }
        assertEquals("BLOCKED", mithi.status)

        val ks = checks.first { it.id == "DIAG-KEYSTORE" }
        if (!VaultCrypto.isKeystoreAvailable()) {
            assertEquals("BLOCKED", ks.status)
            assertTrue(ks.detail.contains("fails closed"))
        }
    }

    @Test
    fun `database exports and restores scratchpads without leaking vault`() = runBlocking {
        val db = JarvisDatabaseHelper(context)
        db.saveScratchpad(CodeScratchpad("pad-p2", "demo.py", "PACK-PY", "print('jarvis p2')", 42L))
        val exported = db.exportNonVaultJson()
        assertTrue(exported.contains("pad-p2"))
        assertTrue(exported.contains("print('jarvis p2')"))
        assertFalse(exported.contains("vault_encrypted.enc"))

        db.clearAllUserData()
        assertFalse(db.getScratchpads().any { it.id == "pad-p2" })

        val restored = db.restoreNonVaultJson(exported).getOrThrow()
        assertTrue(restored >= 1)
        assertTrue(db.getScratchpads().any { it.id == "pad-p2" && it.fileName == "demo.py" })
    }
}
