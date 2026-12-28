package com.example

import com.example.ai.models.RecommendedModelCatalog
import com.example.engine.EngineBackend
import com.example.engine.EngineErrorCode
import com.example.engine.EngineGenerateEnvelope
import com.example.engine.EngineLoadEnvelope
import com.example.engine.LlamaCppInferenceEngine
import com.example.engine.LlamaNativeOps
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class LlamaEngineContractTest {

    private class FakeLlamaOps(
        override val isAvailable: Boolean = true,
        override val unavailableReason: String? = null
    ) : LlamaNativeOps {
        var loadedCalls = 0
        var unloadedCalls = 0
        var cancelCalls = 0

        override fun version(): String = "fake-b13709"
        override fun load(path: String, contextTokens: Int, threadCount: Int): Long {
            loadedCalls++
            return 42L
        }

        override fun generate(
            handle: Long,
            prompt: String,
            maxTokens: Int,
            temperature: Float,
            topK: Int,
            topP: Float,
            seed: Int
        ): String = "नमस्ते! यह local llama.cpp response है।"

        override fun cancel(handle: Long) {
            cancelCalls++
        }

        override fun unload(handle: Long) {
            unloadedCalls++
        }
    }

    @Test
    fun `missing native library reports honest MODEL_UNAVAILABLE without crashing`() = runBlocking {
        val engine = LlamaCppInferenceEngine(FakeLlamaOps(isAvailable = false, unavailableReason = "so absent"))
        assertFalse(engine.health().loaded)
        assertTrue(engine.health().offlineOnly)

        val resp = engine.load(
            EngineLoadEnvelope(
                modelId = "MODEL-CAND-006",
                artifactPath = "/tmp/nonexistent.gguf",
                modelFormat = "gguf",
                sha256 = "0".repeat(64),
                contextTokens = 2048,
                estimatedRamMb = 950
            )
        )
        assertFalse(resp.loaded)
        assertEquals(EngineErrorCode.MODEL_UNAVAILABLE, resp.error?.code)
        assertEquals(EngineBackend.NONE, resp.actualBackend)
    }

    @Test
    fun `engine validates gguf path and runs load generate cancel unload cleanly`() = runBlocking {
        val tmp = File.createTempFile("jarvis-test-", ".gguf")
        tmp.writeBytes(byteArrayOf(1, 2, 3, 4))
        try {
            val ops = FakeLlamaOps()
            val engine = LlamaCppInferenceEngine(ops)

            val badFormat = engine.load(
                EngineLoadEnvelope(
                    modelId = "m1",
                    artifactPath = "/tmp/model.bin",
                    modelFormat = "bin",
                    sha256 = "0".repeat(64),
                    contextTokens = 1024,
                    estimatedRamMb = 500
                )
            )
            assertFalse(badFormat.loaded)
            assertEquals(EngineErrorCode.UNSUPPORTED_FORMAT, badFormat.error?.code)

            val loaded = engine.load(
                EngineLoadEnvelope(
                    modelId = "MODEL-CAND-006",
                    artifactPath = tmp.absolutePath,
                    modelFormat = "gguf",
                    sha256 = "a".repeat(64),
                    contextTokens = 2048,
                    estimatedRamMb = 950
                )
            )
            assertTrue(loaded.loaded)
            assertEquals(EngineBackend.CPU, loaded.actualBackend)
            assertTrue(engine.health().loaded)

            val chunks = engine.streamGenerate(
                EngineGenerateEnvelope(invocationId = "inv-1", prompt = "Hi", maxTokens = 32)
            ).toList()
            assertEquals(1, chunks.size)
            assertTrue(chunks.first().text.contains("नमस्ते"))
            assertTrue(chunks.first().isFinal)

            engine.cancelActive()
            assertEquals(1, ops.cancelCalls)

            engine.unload()
            assertFalse(engine.health().loaded)
            assertEquals(1, ops.unloadedCalls)
        } finally {
            tmp.delete()
        }
    }

    @Test
    fun `recommended catalog filters models honestly for 4GB RAM headroom`() {
        val lowRam = RecommendedModelCatalog.compatibleWithRam(1000L)
        assertTrue(lowRam.any { it.modelId == "MODEL-CAND-006" })
        assertFalse(lowRam.any { it.modelId == "MODEL-CAND-006-Q8" })
    }
}
