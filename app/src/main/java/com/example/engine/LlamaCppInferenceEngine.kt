package com.example.engine

import com.example.jarvis.poc.NativeLlamaEngine
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.atomic.AtomicLong

/**
 * Abstracted backend ops so [LlamaCppInferenceEngine] is fully unit-testable
 * on JVM/Robolectric without requiring a compiled Android `.so` binary.
 */
interface LlamaNativeOps {
    val isAvailable: Boolean
    val unavailableReason: String?
    fun version(): String
    fun load(path: String, contextTokens: Int, threadCount: Int): Long
    fun generate(
        handle: Long,
        prompt: String,
        maxTokens: Int,
        temperature: Float,
        topK: Int,
        topP: Float,
        seed: Int
    ): String

    fun cancel(handle: Long)
    fun unload(handle: Long)
}

object SystemLlamaNativeOps : LlamaNativeOps {
    override val isAvailable: Boolean
        get() = NativeLlamaEngine.isNativeLibraryAvailable
    override val unavailableReason: String?
        get() = NativeLlamaEngine.loadFailureReason
    override fun version(): String = NativeLlamaEngine.nativeVersion()
    override fun load(path: String, contextTokens: Int, threadCount: Int): Long =
        NativeLlamaEngine.nativeLoad(path, contextTokens, threadCount)

    override fun generate(
        handle: Long,
        prompt: String,
        maxTokens: Int,
        temperature: Float,
        topK: Int,
        topP: Float,
        seed: Int
    ): String = NativeLlamaEngine.nativeGenerate(handle, prompt, maxTokens, temperature, topK, topP, seed)

    override fun cancel(handle: Long) = NativeLlamaEngine.nativeCancel(handle)
    override fun unload(handle: Long) = NativeLlamaEngine.nativeUnload(handle)
}

/**
 * Offline CPU [LocalInferenceEngine] backed by JARVIS's pinned `llama.cpp` JNI
 * bridge (`libjarvis_llama_cpp_poc.so`).
 *
 * - Strictly offline, zero hosted fallback.
 * - Accepts `.gguf` absolute local paths only (caller must verify SHA-256 first).
 * - Reports honest `MODEL_UNAVAILABLE` if the native `.so` is not packaged yet.
 */
class LlamaCppInferenceEngine(
    private val ops: LlamaNativeOps = SystemLlamaNativeOps
) : LocalInferenceEngine {

    override val runtimeName: String = "llama.cpp-cpu-jni"

    private val handleRef = AtomicLong(0L)

    @Volatile
    private var loadedModelId: String? = null

    override fun health(): EngineHealthSnapshot = EngineHealthSnapshot(
        loaded = handleRef.get() > 0L,
        modelId = loadedModelId,
        actualBackend = if (handleRef.get() > 0L) EngineBackend.CPU else EngineBackend.NONE,
        runtimeName = if (ops.isAvailable) {
            runCatching { "$runtimeName (${ops.version()})" }.getOrDefault(runtimeName)
        } else {
            "$runtimeName (native .so not bundled)"
        },
        offlineOnly = true
    )

    override suspend fun load(envelope: EngineLoadEnvelope): EngineLoadResponse = withContext(Dispatchers.IO) {
        if (!ops.isAvailable) {
            return@withContext EngineLoadResponse(
                loaded = false,
                modelId = envelope.modelId,
                actualBackend = EngineBackend.NONE,
                loadTimeMs = 0.0,
                runtimeName = runtimeName,
                error = EngineErrorEnvelope(
                    code = EngineErrorCode.MODEL_UNAVAILABLE,
                    message = "Native llama.cpp library (${NativeLlamaEngine.LIBRARY_NAME}) is not bundled yet: ${ops.unavailableReason ?: "missing .so"}",
                    recoverable = false
                )
            )
        }
        val modelFile = File(envelope.artifactPath)
        if (!modelFile.isAbsolute || !envelope.artifactPath.lowercase().endsWith(".gguf")) {
            return@withContext EngineLoadResponse(
                loaded = false,
                modelId = envelope.modelId,
                actualBackend = EngineBackend.NONE,
                loadTimeMs = 0.0,
                runtimeName = runtimeName,
                error = EngineErrorEnvelope(
                    code = EngineErrorCode.UNSUPPORTED_FORMAT,
                    message = "llama.cpp JNI driver requires an absolute local .gguf file path.",
                    recoverable = false
                )
            )
        }
        if (!modelFile.isFile || modelFile.length() <= 0L) {
            return@withContext EngineLoadResponse(
                loaded = false,
                modelId = envelope.modelId,
                actualBackend = EngineBackend.NONE,
                loadTimeMs = 0.0,
                runtimeName = runtimeName,
                error = EngineErrorEnvelope(
                    code = EngineErrorCode.MODEL_MISSING,
                    message = "GGUF model file is missing or unreadable: ${modelFile.name}",
                    recoverable = true
                )
            )
        }

        unload()
        val startNs = System.nanoTime()
        runCatching {
            val ctxTokens = envelope.contextTokens.coerceIn(128, 32_768)
            val threads = envelope.threads.coerceIn(1, 16)
            val handle = ops.load(modelFile.absolutePath, ctxTokens, threads)
            check(handle > 0L) { "Native load returned invalid handle $handle" }
            handleRef.set(handle)
            loadedModelId = envelope.modelId
            val elapsedMs = (System.nanoTime() - startNs) / 1_000_000.0
            EngineLoadResponse(
                loaded = true,
                modelId = envelope.modelId,
                actualBackend = EngineBackend.CPU,
                loadTimeMs = elapsedMs,
                runtimeName = runtimeName
            )
        }.getOrElse { err ->
            EngineLoadResponse(
                loaded = false,
                modelId = envelope.modelId,
                actualBackend = EngineBackend.NONE,
                loadTimeMs = (System.nanoTime() - startNs) / 1_000_000.0,
                runtimeName = runtimeName,
                error = EngineErrorEnvelope(
                    code = EngineErrorCode.RUNTIME_CRASH,
                    message = err.message ?: err::class.java.simpleName,
                    recoverable = true
                )
            )
        }
    }

    override fun streamGenerate(envelope: EngineGenerateEnvelope): Flow<EngineTokenChunk> = flow {
        val handle = handleRef.get()
        if (handle <= 0L) {
            throw LocalEngineException(
                EngineErrorEnvelope(
                    code = EngineErrorCode.MODEL_UNAVAILABLE,
                    message = "No GGUF model loaded in llama.cpp runtime.",
                    recoverable = true
                )
            )
        }
        try {
            val maxToks = envelope.maxTokens.coerceIn(1, 1024)
            val temp = envelope.temperature.toFloat().coerceIn(0.0f, 2.0f)
            val fullText = ops.generate(
                handle = handle,
                prompt = envelope.prompt,
                maxTokens = maxToks,
                temperature = temp,
                topK = 40,
                topP = 0.9f,
                seed = 42
            ).take(envelope.maxOutputChars.coerceAtLeast(1))

            emit(
                EngineTokenChunk(
                    invocationId = envelope.invocationId,
                    sequence = 0,
                    text = fullText,
                    isFinal = true
                )
            )
        } catch (ce: CancellationException) {
            runCatching { ops.cancel(handle) }
            throw ce
        } catch (t: Throwable) {
            throw LocalEngineException(
                EngineErrorEnvelope(
                    code = EngineErrorCode.RUNTIME_CRASH,
                    message = t.message ?: t::class.java.simpleName,
                    recoverable = true
                )
            )
        }
    }.flowOn(Dispatchers.IO)

    fun cancelActive() {
        val handle = handleRef.get()
        if (handle > 0L) {
            runCatching { ops.cancel(handle) }
        }
    }

    override suspend fun unload() = withContext(Dispatchers.IO) {
        val handle = handleRef.getAndSet(0L)
        loadedModelId = null
        if (handle > 0L) {
            runCatching { ops.unload(handle) }
        }
    }
}
