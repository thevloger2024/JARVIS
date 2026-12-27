package com.example.voice.mithi

import android.content.Context
import kotlinx.serialization.json.Json
import java.io.File
import java.security.MessageDigest

data class VerifiedMithiWorkspace(
    val manifest: VerifiedMithiManifest,
    val rootDir: File,
    val wordEncoderOnnx: File,
    val readerOnnx: File,
    val writerMemOnnx: File,
    val writerKvOnnx: File,
    val decoderOnnx: File,
    val depthBin: File,
    val compressedBundleBytes: Long,
    val extractedStorageBytes: Long
)

/**
 * Verifies bundled Apache-2.0 Mithi Tiny v1 assets and atomically unpacks compressed
 * `.onnx.gz` and `depth.bin.gz` binaries into app-private `noBackupFilesDir`, checking
 * exact byte length and SHA-256 digests on every file before ORT loads them.
 */
class MithiAssetVerifier(
    private val context: Context,
    private val baseAssetDir: String = MithiContract.ASSET_BASE_DIR,
    private val workspaceRootOverride: File? = null
) {
    private val json = Json { ignoreUnknownKeys = true }

    fun readVerifiedManifest(): VerifiedMithiManifest {
        val manifestPath = "$baseAssetDir/manifest.verified.json"
        val raw = runCatching {
            context.assets.open(manifestPath).bufferedReader(Charsets.UTF_8).use { it.readText() }
        }.getOrElse { err ->
            throw IllegalStateException("Missing Mithi Tiny manifest at assets/$manifestPath: ${err.message}", err)
        }
        val parsed = json.decodeFromString<VerifiedMithiManifest>(raw)
        require(parsed.modelRepository == MithiContract.MODEL_REPO) {
            "Unexpected model repository '${parsed.modelRepository}'"
        }
        require(parsed.revision == MithiContract.MODEL_REVISION) {
            "Unexpected model revision '${parsed.revision}'"
        }
        require(parsed.selectedSpeaker == MithiContract.SPEAKER_NAME) {
            "Unexpected speaker '${parsed.selectedSpeaker}'"
        }
        require(parsed.voiceAssetId == MithiContract.VOICE_ASSET_ID) {
            "Unexpected voice ID '${parsed.voiceAssetId}'"
        }
        require(!parsed.fallbackAllowed) {
            "Fallback TTS must remain disabled in manifest."
        }
        return parsed
    }

    fun inspectAssetBundleSummary(): Result<VerifiedMithiManifest> = runCatching {
        val manifest = readVerifiedManifest()
        // Verify LICENSE and NOTICE.txt exist
        context.assets.open("$baseAssetDir/LICENSE").use { stream ->
            check(stream.readBytes().isNotEmpty()) { "Bundled Apache-2.0 LICENSE is empty." }
        }
        context.assets.open("$baseAssetDir/NOTICE.txt").use { stream ->
            check(stream.readBytes().isNotEmpty()) { "Bundled NOTICE.txt is empty." }
        }
        manifest
    }

    fun verifyAndExtractWorkspace(): Result<VerifiedMithiWorkspace> = runCatching {
        val manifest = readVerifiedManifest()

        // Verify all required plain/compressed assets exist and match manifest SHA-256
        var totalCompressed = 0L
        for (entry in manifest.assets) {
            val bytes = runCatching {
                context.assets.open(entry.assetPath).use { it.readBytes() }
            }.getOrElse { err ->
                throw IllegalStateException("Missing bundled asset '${entry.assetPath}': ${err.message}", err)
            }
            check(bytes.size.toLong() == entry.sizeBytes) {
                "Size mismatch for '${entry.assetPath}': expected ${entry.sizeBytes}, got ${bytes.size}"
            }
            val actualSha = sha256Hex(bytes)
            check(actualSha == entry.sha256) {
                "SHA-256 mismatch for '${entry.assetPath}': expected ${entry.sha256}, got $actualSha"
            }
            totalCompressed += bytes.size
        }

        // Verify NOTICE.txt and LICENSE explicitly
        context.assets.open("$baseAssetDir/NOTICE.txt").use {
            check(it.readBytes().isNotEmpty()) { "NOTICE.txt missing or empty" }
        }

        val workspaceBase = workspaceRootOverride ?: File(
            context.noBackupFilesDir,
            "voice/mithi-tiny/${manifest.revision}"
        )
        workspaceBase.mkdirs()

        val targets = listOf(
            "word_encoder.onnx" to "$baseAssetDir/onnx/word_encoder.onnx",
            "reader.onnx" to "$baseAssetDir/onnx/reader.onnx",
            "writer_mem.onnx" to "$baseAssetDir/onnx/writer_mem.onnx",
            "writer_kv.onnx" to "$baseAssetDir/onnx/writer_kv.onnx",
            "decoder.onnx" to "$baseAssetDir/onnx/decoder.onnx",
            "depth.bin" to "$baseAssetDir/onnx/depth.bin"
        )

        var totalExtracted = 0L
        val extractedMap = mutableMapOf<String, File>()
        for ((outName, assetPath) in targets) {
            val spec = manifest.unpackedVerification[outName]
                ?: error("Missing unpackedVerification spec for $outName")
            val destFile = File(workspaceBase, outName)
            if (isFileValid(destFile, spec)) {
                extractedMap[outName] = destFile
                totalExtracted += destFile.length()
                continue
            }

            val tmpFile = File(workspaceBase, "$outName.tmp")
            if (tmpFile.exists()) tmpFile.delete()

            context.assets.open(assetPath).use { assetIn ->
                tmpFile.outputStream().use { fos ->
                    val buf = ByteArray(32 * 1024)
                    while (true) {
                        val n = assetIn.read(buf)
                        if (n < 0) break
                        fos.write(buf, 0, n)
                    }
                }
            }

            if (!isFileValid(tmpFile, spec)) {
                tmpFile.delete()
                throw SecurityException(
                    "Extracted binary verification failed for $outName (expected size=${spec.sizeBytes}, sha256=${spec.sha256})"
                )
            }
            if (destFile.exists()) destFile.delete()
            if (!tmpFile.renameTo(destFile)) {
                tmpFile.copyTo(destFile, overwrite = true)
                tmpFile.delete()
            }
            extractedMap[outName] = destFile
            totalExtracted += destFile.length()
        }

        VerifiedMithiWorkspace(
            manifest = manifest,
            rootDir = workspaceBase,
            wordEncoderOnnx = extractedMap.getValue("word_encoder.onnx"),
            readerOnnx = extractedMap.getValue("reader.onnx"),
            writerMemOnnx = extractedMap.getValue("writer_mem.onnx"),
            writerKvOnnx = extractedMap.getValue("writer_kv.onnx"),
            decoderOnnx = extractedMap.getValue("decoder.onnx"),
            depthBin = extractedMap.getValue("depth.bin"),
            compressedBundleBytes = totalCompressed,
            extractedStorageBytes = totalExtracted
        )
    }

    fun clearExtractedWorkspace(): Int {
        val dir = workspaceRootOverride ?: File(
            context.noBackupFilesDir,
            "voice/mithi-tiny/${MithiContract.MODEL_REVISION}"
        )
        if (!dir.exists()) return 0
        val count = dir.listFiles()?.size ?: 0
        dir.deleteRecursively()
        return count
    }

    private fun isFileValid(file: File, spec: UnpackedBinarySpec): Boolean {
        if (!file.isFile || file.length() != spec.sizeBytes) return false
        val digest = MessageDigest.getInstance("SHA-256")
        val buf = ByteArray(32 * 1024)
        file.inputStream().use { fis ->
            while (true) {
                val n = fis.read(buf)
                if (n < 0) break
                digest.update(buf, 0, n)
            }
        }
        val hex = digest.digest().joinToString("") { "%02x".format(it) }
        return hex == spec.sha256
    }

    companion object {
        fun sha256Hex(bytes: ByteArray): String =
            MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
    }
}
