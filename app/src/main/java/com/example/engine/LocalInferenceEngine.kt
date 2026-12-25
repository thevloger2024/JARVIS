package com.example.engine

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Typed exception raised across the Kotlin host <-> native engine boundary.
 */
class LocalEngineException(
    val envelope: EngineErrorEnvelope
) : RuntimeException("${envelope.code}: ${envelope.message}")

/**
 * Runtime-neutral Android host contract for local on-device inference (Gate G4).
 *
 * Author: Gemini
 * Implementations MUST run off the Android main thread, enforce offline-only
 * execution with zero hosted cloud fallback, and release native memory on [unload].
 */
interface LocalInferenceEngine {
    val runtimeName: String

    fun health(): EngineHealthSnapshot

    suspend fun load(envelope: EngineLoadEnvelope): EngineLoadResponse

    fun streamGenerate(envelope: EngineGenerateEnvelope): Flow<EngineTokenChunk>

    suspend fun unload()
}

/**
 * Honest default implementation used until an approved native runtime (G2/G3)
 * and owner-approved local model artifact (G5) are installed and verified.
 */
class UnavailableLocalInferenceEngine : LocalInferenceEngine {
    override val runtimeName: String = "unavailable"

    override fun health(): EngineHealthSnapshot = EngineHealthSnapshot(
        loaded = false,
        modelId = null,
        actualBackend = EngineBackend.NONE,
        runtimeName = runtimeName,
        offlineOnly = true
    )

    override suspend fun load(envelope: EngineLoadEnvelope): EngineLoadResponse {
        return EngineLoadResponse(
            loaded = false,
            modelId = envelope.modelId,
            actualBackend = EngineBackend.NONE,
            loadTimeMs = 0.0,
            runtimeName = runtimeName,
            error = EngineErrorEnvelope(
                code = EngineErrorCode.MODEL_UNAVAILABLE,
                message = "No approved local inference engine or model artifact is installed.",
                recoverable = false
            )
        )
    }

    override fun streamGenerate(envelope: EngineGenerateEnvelope): Flow<EngineTokenChunk> = flow {
        throw LocalEngineException(
            EngineErrorEnvelope(
                code = EngineErrorCode.MODEL_UNAVAILABLE,
                message = "Local inference engine is unavailable; no cloud fallback permitted.",
                recoverable = false
            )
        )
    }

    override suspend fun unload() {
        // No native resources allocated.
    }
}
