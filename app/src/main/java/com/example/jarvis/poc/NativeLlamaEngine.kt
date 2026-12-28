package com.example.jarvis.poc

/**
 * Exact JNI binding matching `native/llama_cpp_poc/src/llama_poc_jni.cpp`.
 *
 * Gracefully checks whether the optional `libjarvis_llama_cpp_poc.so` native
 * library is packaged; when absent, callers receive an honest unavailable
 * status with zero crashes and zero cloud fallback.
 */
object NativeLlamaEngine {

    const val LIBRARY_NAME = "jarvis_llama_cpp_poc"

    private val loadAttempt: Result<Unit> by lazy {
        runCatching {
            System.loadLibrary(LIBRARY_NAME)
        }
    }

    val isNativeLibraryAvailable: Boolean
        get() = loadAttempt.isSuccess

    val loadFailureReason: String?
        get() = loadAttempt.exceptionOrNull()?.let { it.message ?: it::class.java.simpleName }

    external fun nativeVersion(): String
    external fun nativeLoad(path: String, contextTokens: Int, threadCount: Int): Long
    external fun nativeGenerate(
        handle: Long,
        prompt: String,
        maxTokens: Int,
        temperature: Float,
        topK: Int,
        topP: Float,
        seed: Int
    ): String

    external fun nativeCancel(handle: Long)
    external fun nativeUnload(handle: Long)
}
