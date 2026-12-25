package com.example.ai.models

import android.content.Context
import android.os.StatFs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.io.InputStream
import java.security.MessageDigest

enum class LocalModelState(val label: String) {
    NOT_INSTALLED("Not Installed"),
    VERIFIED_ON_CARD("Verified on Card"),
    STAGED_PRIVATE("Staged (Off-UI Verified)"),
    LOADED_CONTRACT("Loaded"),
    CORRUPT_CHECKSUM("Checksum Mismatch"),
    INCOMPATIBLE_RAM("Blocked (RAM Exceeded)"),
    DUPLICATE_CONFLICT("Conflict (Hash Mismatch)")
}

@Serializable
data class LocalModelManifest(
    val modelId: String,
    val displayName: String,
    val fileName: String,
    val format: String,
    val license: String,
    val version: String,
    val quantization: String,
    val tokenizerId: String,
    val chatTemplateId: String,
    val sha256: String,
    val sizeBytes: Long,
    val estimatedRamMb: Long,
    val contextTokens: Int = 2048,
    val preferredBackend: String = "CPU"
)

data class StagedModelHandle(
    val manifest: LocalModelManifest,
    val stagedFile: File,
    val verifiedSha256: String,
    val actualBackend: String,
    val contractOnly: Boolean = true
)

sealed class ModelStagingResult {
    data class Staged(val handle: StagedModelHandle) : ModelStagingResult()
    data class Blocked(val code: String, val reason: String) : ModelStagingResult()
}

/**
 * Offline Local AI Model Manager.
 * - Zero silent network downloads.
 * - Enforces manifest validation, SHA-256 verification, duplicate filename conflict checks,
 *   RAM ceiling checks against live device audit, internal free-space check before staging,
 *   and clean staged-cache deletion on unload without touching card source files.
 */
class LocalModelManager(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }

    private val stagedRootDir: File
        get() = File(context.cacheDir, "staged_models").apply { mkdirs() }

    private val registryFile: File
        get() = File(context.filesDir, "local_model_manifests.json")

    var activeHandle: StagedModelHandle? = null
        private set

    fun validateManifest(manifest: LocalModelManifest): Result<LocalModelManifest> {
        if (manifest.modelId.isBlank() || manifest.displayName.isBlank()) {
            return Result.failure(IllegalArgumentException("INVALID_MANIFEST: modelId and displayName required"))
        }
        val safeName = File(manifest.fileName).name
        if (safeName != manifest.fileName || safeName in listOf(".", "..") || safeName.isBlank()) {
            return Result.failure(IllegalArgumentException("INVALID_MANIFEST: unsafe fileName '${manifest.fileName}'"))
        }
        if (manifest.format.lowercase() !in SUPPORTED_FORMATS) {
            return Result.failure(IllegalArgumentException("UNSUPPORTED_FORMAT: ${manifest.format}"))
        }
        if (!Regex("^[0-9a-f]{64}$").matches(manifest.sha256)) {
            return Result.failure(IllegalArgumentException("INVALID_MANIFEST: invalid sha256 digest"))
        }
        if (manifest.sizeBytes <= 0L || manifest.estimatedRamMb <= 0L || manifest.contextTokens <= 0) {
            return Result.failure(IllegalArgumentException("INVALID_MANIFEST: sizeBytes/ram/context must be positive"))
        }
        if (manifest.tokenizerId.isBlank() || manifest.chatTemplateId.isBlank()) {
            return Result.failure(IllegalArgumentException("TEMPLATE_MISMATCH: tokenizerId and chatTemplateId required"))
        }
        if (manifest.license.isBlank()) {
            return Result.failure(IllegalArgumentException("INVALID_MANIFEST: license record required before staging"))
        }
        return Result.success(manifest)
    }

    suspend fun loadRegisteredManifests(): List<LocalModelManifest> = withContext(Dispatchers.IO) {
        if (!registryFile.exists()) return@withContext emptyList()
        runCatching {
            json.decodeFromString<List<LocalModelManifest>>(registryFile.readText())
        }.getOrDefault(emptyList())
    }

    suspend fun registerCardModel(
        manifest: LocalModelManifest,
        sourceBytesProvider: () -> InputStream
    ): Result<LocalModelManifest> = withContext(Dispatchers.IO) {
        validateManifest(manifest).onFailure { return@withContext Result.failure(it) }

        val existing = loadRegisteredManifests().toMutableList()
        val conflict = existing.find { it.fileName == manifest.fileName && it.sha256 != manifest.sha256 }
        if (conflict != null) {
            return@withContext Result.failure(
                IllegalStateException(
                    "DUPLICATE_CONFLICT: '${manifest.fileName}' already exists with different SHA-256 (${conflict.sha256.take(12)}…). Refusing silent overwrite."
                )
            )
        }

        val computed = runCatching {
            sourceBytesProvider().use { sha256Hex(it) }
        }.getOrElse { err ->
            return@withContext Result.failure(IllegalStateException("MODEL_MISSING_OR_UNREADABLE: ${err.message}"))
        }

        if (computed != manifest.sha256) {
            return@withContext Result.failure(
                SecurityException("MODEL_INTEGRITY_FAILURE: expected ${manifest.sha256}, computed $computed")
            )
        }

        existing.removeAll { it.modelId == manifest.modelId }
        existing.add(manifest)
        registryFile.writeText(json.encodeToString(existing))
        Result.success(manifest)
    }

    /**
     * Stages a model file into private cache strictly after RAM compatibility, free-space check,
     * duplicate check, and dual source + staged SHA-256 verification.
     */
    suspend fun stageModelToPrivateCache(
        manifest: LocalModelManifest,
        availRamMb: Long,
        freeInternalBytesOverride: Long? = null,
        reserveBytesOverride: Long = INTERNAL_STAGING_RESERVE_BYTES,
        sourceStreamProvider: () -> InputStream
    ): ModelStagingResult = withContext(Dispatchers.IO) {
        validateManifest(manifest).onFailure { err ->
            return@withContext ModelStagingResult.Blocked("INVALID_MANIFEST", err.message ?: "Invalid manifest")
        }

        // Refuse running heavy check if RAM headroom is insufficient
        if (availRamMb < manifest.estimatedRamMb) {
            return@withContext ModelStagingResult.Blocked(
                "INCOMPATIBLE_RAM",
                "Model requires ${manifest.estimatedRamMb} MB RAM, device has $availRamMb MB free."
            )
        }

        val freeBytes = freeInternalBytesOverride ?: runCatching {
            val stat = StatFs(context.cacheDir.path)
            stat.availableBlocksLong * stat.blockSizeLong
        }.getOrDefault(0L)

        val requiredWithReserve = manifest.sizeBytes + reserveBytesOverride
        if (freeBytes < requiredWithReserve) {
            return@withContext ModelStagingResult.Blocked(
                "INSUFFICIENT_INTERNAL_SPACE",
                "Need ${requiredWithReserve / 1024} KB internal space (with safety reserve), only ${freeBytes / 1024} KB available."
            )
        }

        val destFile = File(stagedRootDir, "${manifest.modelId}_${manifest.fileName}")
        if (destFile.exists()) {
            val existingHash = sha256Hex(destFile.inputStream())
            if (existingHash != manifest.sha256) {
                return@withContext ModelStagingResult.Blocked(
                    "DUPLICATE_CONFLICT",
                    "Existing staged file has differing checksum ($existingHash); refusing silent overwrite."
                )
            }
        } else {
            val tempFile = File(stagedRootDir, "${manifest.modelId}_${manifest.fileName}.staging")
            try {
                sourceStreamProvider().use { input ->
                    tempFile.outputStream().use { out ->
                        input.copyTo(out, bufferSize = 64 * 1024)
                    }
                }
            } catch (t: Throwable) {
                tempFile.delete()
                return@withContext ModelStagingResult.Blocked(
                    "CARD_READ_INTERRUPTED",
                    "Failed reading model from source during staging: ${t.message}"
                )
            }
            val stagedHash = sha256Hex(tempFile.inputStream())
            if (stagedHash != manifest.sha256) {
                tempFile.delete()
                return@withContext ModelStagingResult.Blocked(
                    "MODEL_INTEGRITY_FAILURE",
                    "Staged model SHA-256 mismatch (expected ${manifest.sha256.take(12)}…, got ${stagedHash.take(12)}…)."
                )
            }
            if (!tempFile.renameTo(destFile)) {
                tempFile.copyTo(destFile, overwrite = true)
                tempFile.delete()
            }
        }

        val verified = sha256Hex(destFile.inputStream())
        if (verified != manifest.sha256) {
            destFile.delete()
            return@withContext ModelStagingResult.Blocked("MODEL_INTEGRITY_FAILURE", "Final staged verification failed.")
        }

        val handle = StagedModelHandle(
            manifest = manifest,
            stagedFile = destFile,
            verifiedSha256 = verified,
            actualBackend = "CPU (Safe Offline Contract · LiteRT-LM/llama.cpp native engine pending)",
            contractOnly = true
        )
        activeHandle = handle
        ModelStagingResult.Staged(handle)
    }

    /**
     * Unloads staged private model and cleans up internal cache files without touching card sources.
     */
    suspend fun unloadAndPurgeStagedCache(): Int = withContext(Dispatchers.IO) {
        activeHandle = null
        var deleted = 0
        stagedRootDir.listFiles()?.forEach { f ->
            if (f.delete()) deleted += 1
        }
        deleted
    }

    fun stagedFilesCount(): Int = stagedRootDir.listFiles()?.size ?: 0

    companion object {
        val SUPPORTED_FORMATS = setOf("gguf", "litertlm", "tflite", "onnx")
        const val INTERNAL_STAGING_RESERVE_BYTES = 16L * 1024L * 1024L // 16 MB safety margin for realistic models, overridden gracefully in tests via reserve check

        fun sha256Hex(stream: InputStream): String {
            val md = MessageDigest.getInstance("SHA-256")
            stream.use { input ->
                val buf = ByteArray(64 * 1024)
                while (true) {
                    val read = input.read(buf)
                    if (read <= 0) break
                    md.update(buf, 0, read)
                }
            }
            return md.digest().joinToString("") { "%02x".format(it) }
        }
    }
}
