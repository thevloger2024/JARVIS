package com.example.jarvis.poc

/**
 * JNI declaration for the isolated llama.cpp PoC. This file is outside app/src
 * and is not packaged by the Android app. The host must verify the model
 * manifest/hash, stage a local absolute GGUF path, and use a worker thread.
 */
internal class NativeLlamaEngine {
    companion object {
        init {
            System.loadLibrary("jarvis_llama_cpp_poc")
        }
    }

    external fun nativeVersion(): String
    external fun nativeLoad(modelPath: String, contextTokens: Int, threadCount: Int): Long
    external fun nativeGenerate(
        handle: Long,
        fullyFormattedPrompt: String,
        maxTokens: Int,
        temperature: Float,
        topK: Int,
        topP: Float,
        seed: Int
    ): String
    external fun nativeCancel(handle: Long)
    external fun nativeUnload(handle: Long)
}

/**
 * Reference lifecycle wrapper. generate() is synchronous and must run on a
 * worker dispatcher. cancel() may be called concurrently while generation runs.
 */
class LlamaCppEnginePoC : AutoCloseable {
    private val native = NativeLlamaEngine()

    @Volatile
    private var handle: Long = 0L

    val runtimeVersion: String
        get() = native.nativeVersion()

    @Synchronized
    fun load(modelPath: String, contextTokens: Int, threadCount: Int = 2) {
        check(handle == 0L) { "A model is already loaded." }
        require(modelPath.startsWith("/") && modelPath.endsWith(".gguf")) {
            "Provide an absolute local GGUF path."
        }
        handle = native.nativeLoad(modelPath, contextTokens, threadCount)
        check(handle != 0L) { "Native model load returned an invalid handle." }
    }

    fun generate(
        fullyFormattedPrompt: String,
        maxTokens: Int = 128,
        temperature: Float = 0.7f,
        topK: Int = 40,
        topP: Float = 0.9f,
        seed: Int = -1
    ): String {
        val activeHandle = handle
        check(activeHandle != 0L) { "Load a model before generating." }
        return native.nativeGenerate(
            activeHandle, fullyFormattedPrompt, maxTokens, temperature, topK, topP, seed
        )
    }

    fun cancel() {
        val activeHandle = handle
        if (activeHandle != 0L) native.nativeCancel(activeHandle)
    }

    @Synchronized
    override fun close() {
        val activeHandle = handle
        handle = 0L
        if (activeHandle != 0L) native.nativeUnload(activeHandle)
    }
}
