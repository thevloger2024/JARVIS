package com.example.engine

import com.example.data.model.DeviceAudit
import com.example.data.model.PowerMode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean

enum class EngineLifecycleState(val label: String) {
    UNLOADED("Unloaded"),
    VERIFYING("Verifying"),
    LOADING("Loading"),
    READY("Ready"),
    GENERATING("Generating"),
    CANCELLING("Cancelling"),
    UNLOADING("Unloading"),
    ERROR("Error")
}

data class EngineRuntimeSnapshot(
    val lifecycle: EngineLifecycleState = EngineLifecycleState.UNLOADED,
    val runtimeName: String = "unavailable",
    val loadedModelId: String? = null,
    val actualBackend: EngineBackend = EngineBackend.NONE,
    val activeTemplateId: String = "chatml",
    val offlineOnly: Boolean = true,
    val lastErrorCode: EngineErrorCode? = null,
    val lastErrorMessage: String? = null,
    val lastLatencyMs: Long? = null,
    val lastDroppedHistory: Int = 0,
    val statusDetail: String = "Engine contract active; no GGUF/LiteRT-LM neural model loaded."
)

data class EngineGenerationResult(
    val invocationId: String,
    val rawText: String,
    val parsed: ParsedModelOutput,
    val actualBackend: EngineBackend,
    val latencyMs: Long,
    val droppedHistoryMessages: Int,
    val error: EngineErrorEnvelope? = null
)

/**
 * Thread-safe lifecycle coordinator wrapping [LocalInferenceEngine] + [JsonEngineBridgeDispatcher].
 * Enforces:
 * - Offline-only policy gate (rejects remote URLs, path traversal, and NUL bytes)
 * - Resource governor gate (low RAM, PowerMode, and severe thermal throttling)
 * - Explicit lifecycle state machine exposed to UI/diagnostics via [snapshot]
 * - Cooperative cancellation and power-first idle unload
 */
class EngineCoordinator(
    private val engine: LocalInferenceEngine = UnavailableLocalInferenceEngine(),
    initialTemplateId: String = "chatml",
    private val idleUnloadMs: Long = 300_000L,
    private val clockMs: () -> Long = { System.currentTimeMillis() }
) {
    val dispatcher: JsonEngineBridgeDispatcher = JsonEngineBridgeDispatcher(engine = engine)

    private val mutex = Mutex()
    private val cancelRequested = AtomicBoolean(false)

    @Volatile
    private var lastUsedMs: Long? = null

    @Volatile
    private var formatter: ChatTemplateFormatter = ChatTemplateFormatter(initialTemplateId)

    private val _snapshot = MutableStateFlow(
        EngineRuntimeSnapshot(
            runtimeName = engine.runtimeName,
            activeTemplateId = formatter.templateId
        )
    )
    val snapshot: StateFlow<EngineRuntimeSnapshot> = _snapshot.asStateFlow()

    fun isModelReady(): Boolean {
        val h = engine.health()
        return h.loaded && _snapshot.value.lifecycle == EngineLifecycleState.READY
    }

    fun setTemplateId(templateId: String) {
        val updated = ChatTemplateFormatter(templateId)
        formatter = updated
        _snapshot.value = _snapshot.value.copy(
            activeTemplateId = updated.templateId,
            statusDetail = "Chat template set to ${updated.templateId} (${updated.stopSequences().joinToString()})."
        )
    }

    fun currentTemplateId(): String = formatter.templateId

    suspend fun loadModel(
        envelope: EngineLoadEnvelope,
        audit: DeviceAudit?,
        powerMode: PowerMode
    ): EngineLoadResponse = withContext(Dispatchers.Default) {
        mutex.withLock {
            _snapshot.value = _snapshot.value.copy(
                lifecycle = EngineLifecycleState.VERIFYING,
                lastErrorCode = null,
                lastErrorMessage = null,
                statusDetail = "Validating offline policy & resource budget for ${envelope.modelId}…"
            )

            val policyErr = validateLoadEnvelopeOffline(envelope)
            if (policyErr != null) {
                return@withLock failLoad(envelope.modelId, policyErr)
            }

            val resourceErr = evaluateResourceGate(audit, powerMode, envelope.estimatedRamMb)
            if (resourceErr != null) {
                return@withLock failLoad(envelope.modelId, resourceErr)
            }

            _snapshot.value = _snapshot.value.copy(
                lifecycle = EngineLifecycleState.LOADING,
                statusDetail = "Loading ${envelope.modelId} via ${engine.runtimeName}…"
            )

            val response = try {
                engine.load(envelope)
            } catch (exc: LocalEngineException) {
                return@withLock failLoad(envelope.modelId, exc.envelope)
            } catch (exc: Exception) {
                return@withLock failLoad(
                    envelope.modelId,
                    EngineErrorEnvelope(
                        code = EngineErrorCode.RUNTIME_CRASH,
                        message = "Engine load failed: ${exc::class.java.simpleName}",
                        recoverable = true
                    )
                )
            }

            if (!response.loaded) {
                val err = response.error ?: EngineErrorEnvelope(
                    code = EngineErrorCode.MODEL_UNAVAILABLE,
                    message = "Local inference engine refused load without error detail.",
                    recoverable = false
                )
                _snapshot.value = _snapshot.value.copy(
                    lifecycle = if (err.code == EngineErrorCode.MODEL_UNAVAILABLE) {
                        EngineLifecycleState.UNLOADED
                    } else {
                        EngineLifecycleState.ERROR
                    },
                    loadedModelId = null,
                    actualBackend = EngineBackend.NONE,
                    lastErrorCode = err.code,
                    lastErrorMessage = err.message,
                    statusDetail = "${err.code.name}: ${err.message}"
                )
                return@withLock response
            }

            lastUsedMs = clockMs()
            _snapshot.value = _snapshot.value.copy(
                lifecycle = EngineLifecycleState.READY,
                runtimeName = response.runtimeName,
                loadedModelId = response.modelId,
                actualBackend = response.actualBackend,
                lastErrorCode = null,
                lastErrorMessage = null,
                statusDetail = "Model ${response.modelId} ready on ${response.actualBackend.name} (${response.runtimeName})."
            )
            response
        }
    }

    suspend fun generateChat(
        invocationId: String,
        messages: List<MindChatMessage>,
        audit: DeviceAudit?,
        powerMode: PowerMode,
        maxPromptTokens: Int = 1024,
        maxTokens: Int = 128,
        maxOutputChars: Int = 4096,
        temperature: Double = 0.2,
        onPartialText: ((String) -> Unit)? = null
    ): EngineGenerationResult = withContext(Dispatchers.Default) {
        val resourceErr = evaluateResourceGate(audit, powerMode, requiredRamMb = 0)
        if (resourceErr != null) {
            return@withContext EngineGenerationResult(
                invocationId = invocationId,
                rawText = "",
                parsed = ParsedModelOutput("", emptyList()),
                actualBackend = EngineBackend.NONE,
                latencyMs = 0L,
                droppedHistoryMessages = 0,
                error = resourceErr
            )
        }

        val health = engine.health()
        if (!health.loaded) {
            return@withContext EngineGenerationResult(
                invocationId = invocationId,
                rawText = "",
                parsed = ParsedModelOutput("", emptyList()),
                actualBackend = EngineBackend.NONE,
                latencyMs = 0L,
                droppedHistoryMessages = 0,
                error = EngineErrorEnvelope(
                    code = EngineErrorCode.MODEL_UNAVAILABLE,
                    message = "No local LLM loaded in ${engine.runtimeName}; deterministic router fallback required.",
                    recoverable = false
                )
            )
        }

        val formatted = try {
            formatter.format(messages, maxPromptTokens = maxPromptTokens)
        } catch (exc: Exception) {
            return@withContext EngineGenerationResult(
                invocationId = invocationId,
                rawText = "",
                parsed = ParsedModelOutput("", emptyList()),
                actualBackend = health.actualBackend,
                latencyMs = 0L,
                droppedHistoryMessages = 0,
                error = EngineErrorEnvelope(
                    code = EngineErrorCode.CONTEXT_BUDGET_EXCEEDED,
                    message = exc.message ?: "Prompt exceeded token budget",
                    recoverable = true
                )
            )
        }

        mutex.withLock {
            cancelRequested.set(false)
            val startMs = clockMs()
            _snapshot.value = _snapshot.value.copy(
                lifecycle = EngineLifecycleState.GENERATING,
                lastDroppedHistory = formatted.droppedMessages,
                statusDetail = "Generating response on ${health.actualBackend.name}…"
            )

            val env = EngineGenerateEnvelope(
                invocationId = invocationId,
                prompt = formatted.prompt,
                maxTokens = maxTokens,
                maxOutputChars = maxOutputChars,
                temperature = temperature,
                stopSequences = formatted.stopSequences
            )

            val buffer = StringBuilder()
            var streamErr: EngineErrorEnvelope? = null
            try {
                engine.streamGenerate(env)
                    .catch { cause ->
                        streamErr = when (cause) {
                            is LocalEngineException -> cause.envelope
                            is CancellationException -> EngineErrorEnvelope(
                                code = EngineErrorCode.CANCELLED,
                                message = "Generation cancelled.",
                                recoverable = true
                            )
                            else -> EngineErrorEnvelope(
                                code = EngineErrorCode.RUNTIME_CRASH,
                                message = "Generation failed: ${cause::class.java.simpleName}",
                                recoverable = true
                            )
                        }
                    }
                    .collect { chunk ->
                        if (cancelRequested.get()) {
                            streamErr = EngineErrorEnvelope(
                                code = EngineErrorCode.CANCELLED,
                                message = "Generation cancelled by owner.",
                                recoverable = true
                            )
                            throw CancellationException("Cancelled by owner")
                        }
                        if (buffer.length + chunk.text.length <= maxOutputChars) {
                            buffer.append(chunk.text)
                            onPartialText?.invoke(buffer.toString())
                        }
                    }
            } catch (_: CancellationException) {
                if (streamErr == null) {
                    streamErr = EngineErrorEnvelope(
                        code = EngineErrorCode.CANCELLED,
                        message = "Generation cancelled.",
                        recoverable = true
                    )
                }
            }

            val elapsed = (clockMs() - startMs).coerceAtLeast(0L)
            lastUsedMs = clockMs()
            val rawText = buffer.toString()
            val parsed = ModelToolCallParser.parse(rawText)
            val finalState = if (engine.health().loaded) EngineLifecycleState.READY else EngineLifecycleState.UNLOADED

            _snapshot.value = _snapshot.value.copy(
                lifecycle = if (streamErr != null && streamErr?.code != EngineErrorCode.CANCELLED) {
                    EngineLifecycleState.ERROR
                } else {
                    finalState
                },
                lastErrorCode = streamErr?.code,
                lastErrorMessage = streamErr?.message,
                lastLatencyMs = elapsed,
                statusDetail = streamErr?.let { "${it.code.name}: ${it.message}" }
                    ?: "Completed generation in ${elapsed} ms (${parsed.toolCalls.size} tool proposal(s))."
            )

            EngineGenerationResult(
                invocationId = invocationId,
                rawText = rawText,
                parsed = parsed,
                actualBackend = health.actualBackend,
                latencyMs = elapsed,
                droppedHistoryMessages = formatted.droppedMessages,
                error = streamErr
            )
        }
    }

    fun requestCancel() {
        cancelRequested.set(true)
        if (_snapshot.value.lifecycle == EngineLifecycleState.GENERATING) {
            _snapshot.value = _snapshot.value.copy(
                lifecycle = EngineLifecycleState.CANCELLING,
                statusDetail = "Cancelling active generation…"
            )
        }
    }

    suspend fun unload(reason: String = "Unloaded on demand.") = withContext(Dispatchers.Default) {
        requestCancel()
        mutex.withLock {
            _snapshot.value = _snapshot.value.copy(
                lifecycle = EngineLifecycleState.UNLOADING,
                statusDetail = "Releasing engine resources…"
            )
            runCatching { engine.unload() }
            lastUsedMs = null
            _snapshot.value = _snapshot.value.copy(
                lifecycle = EngineLifecycleState.UNLOADED,
                loadedModelId = null,
                actualBackend = EngineBackend.NONE,
                lastErrorCode = null,
                lastErrorMessage = null,
                statusDetail = reason
            )
        }
    }

    suspend fun unloadIfIdle(): Boolean {
        val last = lastUsedMs ?: return false
        if (!engine.health().loaded) return false
        if (clockMs() - last < idleUnloadMs) return false
        unload(reason = "Auto-unloaded after idle timeout (power-first policy).")
        return true
    }

    private fun failLoad(modelId: String, err: EngineErrorEnvelope): EngineLoadResponse {
        _snapshot.value = _snapshot.value.copy(
            lifecycle = EngineLifecycleState.ERROR,
            loadedModelId = null,
            actualBackend = EngineBackend.NONE,
            lastErrorCode = err.code,
            lastErrorMessage = err.message,
            statusDetail = "${err.code.name}: ${err.message}"
        )
        return EngineLoadResponse(
            loaded = false,
            modelId = modelId,
            actualBackend = EngineBackend.NONE,
            loadTimeMs = 0.0,
            runtimeName = engine.runtimeName,
            error = err
        )
    }

    private fun validateLoadEnvelopeOffline(envelope: EngineLoadEnvelope): EngineErrorEnvelope? {
        val path = envelope.artifactPath
        val lower = path.lowercase(Locale.ROOT)
        if (path.isBlank() || path.contains('\u0000') || envelope.modelId.contains('\u0000')) {
            return EngineErrorEnvelope(
                code = EngineErrorCode.INVALID_ENVELOPE,
                message = "Invalid empty or NUL-containing model envelope field.",
                recoverable = false
            )
        }
        if (lower.startsWith("http://") || lower.startsWith("https://") || lower.contains("://")) {
            return EngineErrorEnvelope(
                code = EngineErrorCode.OFFLINE_POLICY_VIOLATION,
                message = "Remote model URLs are forbidden in offline-only baseline.",
                recoverable = false
            )
        }
        if (path.contains("../") || path.contains("..\\")) {
            return EngineErrorEnvelope(
                code = EngineErrorCode.OFFLINE_POLICY_VIOLATION,
                message = "Path traversal rejected in model artifact path.",
                recoverable = false
            )
        }
        if (envelope.sha256.length != 64 || !envelope.sha256.all { it.isDigit() || it.lowercaseChar() in 'a'..'f' }) {
            return EngineErrorEnvelope(
                code = EngineErrorCode.MODEL_INTEGRITY_FAILURE,
                message = "Model load requires a valid 64-char hex SHA-256 checksum.",
                recoverable = false
            )
        }
        return null
    }

    private fun evaluateResourceGate(
        audit: DeviceAudit?,
        powerMode: PowerMode,
        requiredRamMb: Int
    ): EngineErrorEnvelope? {
        if (powerMode == PowerMode.RECOVERY || powerMode == PowerMode.DEEP_SLEEP || powerMode == PowerMode.WATCH) {
            return EngineErrorEnvelope(
                code = EngineErrorCode.THERMAL_DEFERRED,
                message = "Heavy inference deferred in ${powerMode.title} power mode.",
                recoverable = true
            )
        }
        if (audit != null) {
            val therm = audit.thermalStatus.uppercase(Locale.ROOT)
            if (therm.contains("SEVERE") || therm.contains("CRITICAL") || therm.contains("EMERGENCY") || therm.contains("SHUTDOWN")) {
                return EngineErrorEnvelope(
                    code = EngineErrorCode.THERMAL_DEFERRED,
                    message = "Device thermal status is ${audit.thermalStatus}; inference deferred.",
                    recoverable = true
                )
            }
            if (audit.lowMemory) {
                return EngineErrorEnvelope(
                    code = EngineErrorCode.LOW_MEMORY,
                    message = "System reported low memory (${audit.availRamMb} MB free); inference blocked.",
                    recoverable = true
                )
            }
            if (requiredRamMb > 0 && audit.availRamMb < requiredRamMb + 256L) {
                return EngineErrorEnvelope(
                    code = EngineErrorCode.LOW_MEMORY,
                    message = "Insufficient RAM headroom (${audit.availRamMb} MB free, need ${requiredRamMb + 256} MB).",
                    recoverable = true
                )
            }
        }
        return null
    }
}
