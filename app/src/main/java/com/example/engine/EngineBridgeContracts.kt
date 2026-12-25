package com.example.engine

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Typed Kotlin <-> Python Local AI Engine Bridge DTOs (Gate G4).
 *
 * Author: Gemini
 * Aligned 1-to-1 with `brain/jarvis_brain/engine/dto.py`.
 * Strictly offline-only; carries no network endpoints or hosted AI fallback fields.
 */
object EngineBridgeProtocol {
    const val VERSION: String = "1.0.0"
}

@Serializable
enum class EngineBackend {
    @SerialName("none") NONE,
    @SerialName("cpu") CPU,
    @SerialName("gpu") GPU,
    @SerialName("npu") NPU
}

@Serializable
enum class EngineErrorCode {
    @SerialName("INVALID_ENVELOPE") INVALID_ENVELOPE,
    @SerialName("MODEL_UNAVAILABLE") MODEL_UNAVAILABLE,
    @SerialName("MODEL_MISSING") MODEL_MISSING,
    @SerialName("MODEL_INTEGRITY_FAILURE") MODEL_INTEGRITY_FAILURE,
    @SerialName("UNSUPPORTED_FORMAT") UNSUPPORTED_FORMAT,
    @SerialName("BACKEND_UNAVAILABLE") BACKEND_UNAVAILABLE,
    @SerialName("OFF_MAIN_THREAD_REQUIRED") OFF_MAIN_THREAD_REQUIRED,
    @SerialName("LOW_MEMORY") LOW_MEMORY,
    @SerialName("THERMAL_DEFERRED") THERMAL_DEFERRED,
    @SerialName("CONTEXT_BUDGET_EXCEEDED") CONTEXT_BUDGET_EXCEEDED,
    @SerialName("STREAM_OUT_OF_ORDER") STREAM_OUT_OF_ORDER,
    @SerialName("UTF8_DECODE_ERROR") UTF8_DECODE_ERROR,
    @SerialName("TIMEOUT") TIMEOUT,
    @SerialName("CANCELLED") CANCELLED,
    @SerialName("RUNTIME_CRASH") RUNTIME_CRASH,
    @SerialName("OFFLINE_POLICY_VIOLATION") OFFLINE_POLICY_VIOLATION
}

@Serializable
data class EngineErrorEnvelope(
    @SerialName("protocol_version") val protocolVersion: String = EngineBridgeProtocol.VERSION,
    val code: EngineErrorCode,
    val message: String,
    val recoverable: Boolean = true
)

@Serializable
data class EngineLoadEnvelope(
    @SerialName("protocol_version") val protocolVersion: String = EngineBridgeProtocol.VERSION,
    @SerialName("model_id") val modelId: String,
    @SerialName("artifact_path") val artifactPath: String,
    @SerialName("model_format") val modelFormat: String,
    val sha256: String,
    @SerialName("context_tokens") val contextTokens: Int,
    @SerialName("estimated_ram_mb") val estimatedRamMb: Int,
    @SerialName("preferred_backend") val preferredBackend: EngineBackend = EngineBackend.CPU,
    val threads: Int = 4,
    @SerialName("allow_cpu_fallback") val allowCpuFallback: Boolean = true
)

@Serializable
data class EngineLoadResponse(
    @SerialName("protocol_version") val protocolVersion: String = EngineBridgeProtocol.VERSION,
    val loaded: Boolean,
    @SerialName("model_id") val modelId: String,
    @SerialName("actual_backend") val actualBackend: EngineBackend,
    @SerialName("load_time_ms") val loadTimeMs: Double,
    @SerialName("runtime_name") val runtimeName: String,
    val error: EngineErrorEnvelope? = null
)

@Serializable
data class EngineGenerateEnvelope(
    @SerialName("protocol_version") val protocolVersion: String = EngineBridgeProtocol.VERSION,
    @SerialName("invocation_id") val invocationId: String,
    val prompt: String,
    @SerialName("max_tokens") val maxTokens: Int = 128,
    @SerialName("max_output_chars") val maxOutputChars: Int = 8192,
    @SerialName("timeout_s") val timeoutS: Double = 30.0,
    val temperature: Double = 0.2,
    @SerialName("stop_sequences") val stopSequences: List<String> = emptyList()
)

@Serializable
data class EngineTokenChunk(
    @SerialName("invocation_id") val invocationId: String,
    val sequence: Int,
    val text: String,
    @SerialName("is_final") val isFinal: Boolean = false
)

@Serializable
data class EngineHealthSnapshot(
    @SerialName("protocol_version") val protocolVersion: String = EngineBridgeProtocol.VERSION,
    val loaded: Boolean,
    @SerialName("model_id") val modelId: String?,
    @SerialName("actual_backend") val actualBackend: EngineBackend,
    @SerialName("runtime_name") val runtimeName: String,
    @SerialName("offline_only") val offlineOnly: Boolean = true
)
