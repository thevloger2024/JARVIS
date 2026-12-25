package com.example.engine

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Off-main-thread JSON dispatcher for the Kotlin <-> Python Local AI Engine bridge.
 *
 * Author: Gemini
 * Decodes incoming JSON envelopes, delegates to [LocalInferenceEngine] on a background
 * worker dispatcher, and returns typed JSON responses or [EngineErrorEnvelope] payloads.
 */
class JsonEngineBridgeDispatcher(
    private val engine: LocalInferenceEngine = UnavailableLocalInferenceEngine(),
    private val workerDispatcher: CoroutineDispatcher = Dispatchers.Default,
    private val json: Json = Json {
        encodeDefaults = true
        ignoreUnknownKeys = false
    }
) {
    fun healthJson(): String = json.encodeToString(engine.health())

    suspend fun loadJson(rawEnvelopeJson: String): String = withContext(workerDispatcher) {
        val envelope = try {
            json.decodeFromString(EngineLoadEnvelope.serializer(), rawEnvelopeJson)
        } catch (exc: Exception) {
            return@withContext json.encodeToString(
                EngineErrorEnvelope(
                    code = EngineErrorCode.INVALID_ENVELOPE,
                    message = "Malformed EngineLoadEnvelope JSON: ${exc.message ?: exc::class.simpleName}",
                    recoverable = false
                )
            )
        }

        try {
            val response = engine.load(envelope)
            json.encodeToString(response)
        } catch (exc: LocalEngineException) {
            json.encodeToString(exc.envelope)
        } catch (exc: Exception) {
            json.encodeToString(
                EngineErrorEnvelope(
                    code = EngineErrorCode.RUNTIME_CRASH,
                    message = "Engine load failed: ${exc::class.simpleName}",
                    recoverable = true
                )
            )
        }
    }

    suspend fun streamGenerateJson(
        rawEnvelopeJson: String,
        onChunkJson: (String) -> Unit
    ): String? = withContext(workerDispatcher) {
        val envelope = try {
            json.decodeFromString(EngineGenerateEnvelope.serializer(), rawEnvelopeJson)
        } catch (exc: Exception) {
            return@withContext json.encodeToString(
                EngineErrorEnvelope(
                    code = EngineErrorCode.INVALID_ENVELOPE,
                    message = "Malformed EngineGenerateEnvelope JSON: ${exc.message ?: exc::class.simpleName}",
                    recoverable = false
                )
            )
        }

        var errorJson: String? = null
        engine.streamGenerate(envelope)
            .catch { cause ->
                val err = if (cause is LocalEngineException) {
                    cause.envelope
                } else {
                    EngineErrorEnvelope(
                        code = EngineErrorCode.RUNTIME_CRASH,
                        message = "Engine stream failed: ${cause::class.simpleName}",
                        recoverable = true
                    )
                }
                errorJson = json.encodeToString(err)
            }
            .collect { chunk ->
                onChunkJson(json.encodeToString(chunk))
            }
        errorJson
    }

    suspend fun unload() = withContext(workerDispatcher) {
        engine.unload()
    }
}
