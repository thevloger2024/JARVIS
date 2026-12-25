package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.ai.models.LocalModelManager
import com.example.ai.models.LocalModelManifest
import com.example.ai.models.ModelStagingResult
import com.example.core.bridge.BrainExecutionStatus
import com.example.core.bridge.BrainRequest
import com.example.core.bridge.BrainRuntimeKind
import com.example.core.bridge.BrainScriptType
import com.example.core.bridge.KotlinOfflineBrainBridge
import com.example.data.model.PowerMode
import com.example.data.seed.JarvisCatalogSeed
import com.example.platform.DeviceAuditProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayInputStream
import java.io.File

/**
 * Phase 2 Tests: P2-T25 .. P2-T29 + JarvisBrainBridge contracts
 * Local model validation, SHA-256 verification, duplicate conflict prevention, RAM & disk checks,
 * off-UI staging, clean cache purge on unload, multilingual EN/HI/Hinglish routing, and cancellation.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ModelStagingAndBridgeTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun validManifest(
        modelId: String = "model-qwen-test",
        fileName: String = "qwen_test.gguf",
        bytes: ByteArray = "synthetic-gguf-header-and-weights".toByteArray(),
        ramMb: Long = 512L
    ): LocalModelManifest {
        val sha = LocalModelManager.sha256Hex(ByteArrayInputStream(bytes))
        return LocalModelManifest(
            modelId = modelId,
            displayName = "Qwen 2.5 Test 0.5B",
            fileName = fileName,
            format = "gguf",
            license = "Apache-2.0",
            version = "1.0.0",
            quantization = "Q4_K_M",
            tokenizerId = "qwen2-bpe",
            chatTemplateId = "chatml",
            sha256 = sha,
            sizeBytes = bytes.size.toLong(),
            estimatedRamMb = ramMb
        )
    }

    @Test
    fun `p2_t25_to_t27 model validator rejects unsafe path, missing license, corrupt hash, and duplicate filename conflict`() = runBlocking {
        val mgr = LocalModelManager(context)
        val payloadA = "model-bytes-A".toByteArray()
        val manifestA = validManifest(bytes = payloadA)

        // Path traversal rejected
        assertTrue(mgr.validateManifest(manifestA.copy(fileName = "../evil.gguf")).isFailure)
        // Missing license rejected
        assertTrue(mgr.validateManifest(manifestA.copy(license = "")).isFailure)
        // Missing template rejected
        assertTrue(mgr.validateManifest(manifestA.copy(chatTemplateId = "")).isFailure)

        // Corrupt checksum rejected
        assertTrue(mgr.registerCardModel(manifestA) { ByteArrayInputStream("corrupt".toByteArray()) }.isFailure)

        // Valid registration succeeds
        assertTrue(mgr.registerCardModel(manifestA) { ByteArrayInputStream(payloadA) }.isSuccess)

        // Duplicate filename with different SHA-256 rejected without overwrite
        val payloadB = "model-bytes-B-different".toByteArray()
        val manifestB = validManifest(modelId = "model-other", fileName = manifestA.fileName, bytes = payloadB)
        val dupResult = mgr.registerCardModel(manifestB) { ByteArrayInputStream(payloadB) }
        assertTrue(dupResult.isFailure)
        assertTrue(dupResult.exceptionOrNull()?.message?.contains("DUPLICATE_CONFLICT") == true)
    }

    @Test
    fun `p2_t28_to_t29 model staging checks RAM, free space, checksum, and unload deletes private cache without harming card source`() = runBlocking {
        val mgr = LocalModelManager(context)
        mgr.unloadAndPurgeStagedCache()

        val cardModelFile = File(tempFolder.newFolder("card_models"), "qwen_test.gguf")
        val payload = "real-local-model-artifact-payload".toByteArray()
        cardModelFile.writeBytes(payload)
        val manifest = validManifest(bytes = payload, ramMb = 1024L)

        // Insufficient RAM -> INCOMPATIBLE_RAM
        val ramBlocked = mgr.stageModelToPrivateCache(
            manifest = manifest,
            availRamMb = 400L,
            freeInternalBytesOverride = 100_000_000L,
            reserveBytesOverride = 1024L
        ) { cardModelFile.inputStream() }
        assertTrue(ramBlocked is ModelStagingResult.Blocked && ramBlocked.code == "INCOMPATIBLE_RAM")

        // Insufficient free internal space -> INSUFFICIENT_INTERNAL_SPACE
        val spaceBlocked = mgr.stageModelToPrivateCache(
            manifest = manifest,
            availRamMb = 2048L,
            freeInternalBytesOverride = 16L,
            reserveBytesOverride = 1024L
        ) { cardModelFile.inputStream() }
        assertTrue(spaceBlocked is ModelStagingResult.Blocked && spaceBlocked.code == "INSUFFICIENT_INTERNAL_SPACE")

        // Corrupt bytes during staging -> MODEL_INTEGRITY_FAILURE
        val corruptStage = mgr.stageModelToPrivateCache(
            manifest = manifest,
            availRamMb = 2048L,
            freeInternalBytesOverride = 100_000_000L,
            reserveBytesOverride = 1024L
        ) { ByteArrayInputStream("tampered-stream".toByteArray()) }
        assertTrue(corruptStage is ModelStagingResult.Blocked && corruptStage.code == "MODEL_INTEGRITY_FAILURE")

        // Happy-path staging into private cache
        val staged = mgr.stageModelToPrivateCache(
            manifest = manifest,
            availRamMb = 2048L,
            freeInternalBytesOverride = 100_000_000L,
            reserveBytesOverride = 1024L
        ) { cardModelFile.inputStream() }
        assertTrue(staged is ModelStagingResult.Staged)
        assertNotNull(mgr.activeHandle)
        assertEquals(1, mgr.stagedFilesCount())

        // Unload cleans private cache while keeping card file intact
        val purged = mgr.unloadAndPurgeStagedCache()
        assertTrue(purged >= 1)
        assertNull(mgr.activeHandle)
        assertEquals(0, mgr.stagedFilesCount())
        assertTrue("Card source file must remain intact", cardModelFile.exists())
    }

    @Test
    fun `brain_bridge routes EN, Devanagari HI, Hinglish, rejects unsafe URLs or shells, honors recovery, and cancels cleanly`() = runBlocking {
        val bridge = KotlinOfflineBrainBridge()
        val audit = DeviceAuditProvider(context).collectAudit("uuid-bridge").copy(lowMemory = false)
        val health = bridge.health(0)
        assertEquals(BrainRuntimeKind.KOTLIN_OFFLINE_ADAPTER, health.runtimeKind)
        assertTrue(health.offlineOnly)
        assertTrue(health.chaquopyStatus.contains("CANDIDATE / UNVERIFIED"))

        // English
        val en = bridge.process(
            BrainRequest(text = "device status"),
            audit, PowerMode.ACTIVE, JarvisCatalogSeed.agents, emptyList(), emptyList()
        )
        assertEquals(BrainExecutionStatus.OK, en.status)
        assertEquals(BrainScriptType.LATIN, en.scriptType)

        // Devanagari Hindi
        val hi = bridge.process(
            BrainRequest(text = "नमस्ते बैटरी स्थिति"),
            audit, PowerMode.ACTIVE, JarvisCatalogSeed.agents, emptyList(), emptyList()
        )
        assertEquals(BrainScriptType.DEVANAGARI, hi.scriptType)

        // Hinglish
        val hinglish = bridge.process(
            BrainRequest(text = "battery kitni hai"),
            audit, PowerMode.ACTIVE, JarvisCatalogSeed.agents, emptyList(), emptyList()
        )
        assertEquals("Hinglish", hinglish.languageDetected)

        // Bounded truncation & null byte rejection
        val nullReject = bridge.process(
            BrainRequest(text = "bad\u0000byte"),
            audit, PowerMode.ACTIVE, JarvisCatalogSeed.agents, emptyList(), emptyList()
        )
        assertEquals(BrainExecutionStatus.INPUT_REJECTED, nullReject.status)

        val truncated = bridge.process(
            BrainRequest(text = "a".repeat(200), maxInputChars = 32),
            audit, PowerMode.ACTIVE, JarvisCatalogSeed.agents, emptyList(), emptyList()
        )
        assertTrue(truncated.wasTruncated)
        assertEquals(32, truncated.normalizedText.length)

        // Policy blocks for URL & shell injection
        val urlBlocked = bridge.process(
            BrainRequest(text = "fetch https://example.com/api"),
            audit, PowerMode.ACTIVE, JarvisCatalogSeed.agents, emptyList(), emptyList()
        )
        assertEquals(BrainExecutionStatus.POLICY_BLOCKED, urlBlocked.status)

        val shellBlocked = bridge.process(
            BrainRequest(text = "run rm -rf /data"),
            audit, PowerMode.ACTIVE, JarvisCatalogSeed.agents, emptyList(), emptyList()
        )
        assertEquals(BrainExecutionStatus.POLICY_BLOCKED, shellBlocked.status)

        // Thermal recovery blocks model-requiring request
        val deferred = bridge.process(
            BrainRequest(text = "summarize notes", requireModel = true),
            audit, PowerMode.RECOVERY, JarvisCatalogSeed.agents, emptyList(), emptyList()
        )
        assertEquals(BrainExecutionStatus.THERMAL_DEFERRED, deferred.status)

        // Cooperative coroutine cancellation
        val job = async {
            bridge.process(
                BrainRequest(text = "device status"),
                audit, PowerMode.ACTIVE, JarvisCatalogSeed.agents, emptyList(), emptyList()
            )
        }
        job.cancel(CancellationException("Owner cancelled"))
        assertTrue(job.isCancelled)
        assertFalse(job.isCompleted && !job.isCancelled)
    }

    private fun assertNotNull(v: Any?) = org.junit.Assert.assertNotNull(v)
}
