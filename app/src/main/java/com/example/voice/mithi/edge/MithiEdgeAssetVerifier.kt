package com.example.voice.mithi.edge

import android.content.Context
import com.example.voice.mithi.MithiAssetVerifier
import com.example.voice.mithi.UnpackedBinarySpec
import kotlinx.serialization.json.Json
import java.io.File
import java.security.MessageDigest
import java.util.zip.GZIPInputStream

data class VerifiedMithiEdgeWorkspace(
    val manifest: VerifiedMithiEdgeManifest,
    val rootDir: File,
    val bertOnnx: File,
    val readerOnnx: File,
    val writerMemOnnx: File,
    val writerKvOnnx: File,
    val decoderOnnx: File,
    val depthBin: File,
    val spieceModel: File,
    val old2newNpy: File,
    val compressedBundleBytes: Long,
    val extractedStorageBytes: Long
)

/**
 * Verifies bundled compressed Apache-2.0 `Oomni/mithi-v1-edge` (`7daa0316`) assets
 * and lazily decompresses `.gz` binaries into app-private `noBackupFilesDir`, checking
 * exact byte length and SHA-256 digests on every file before ORT loads them.
 */
class MithiEdgeAssetVerifier(
    private val context: Context,
    private val baseAssetDir: String = MithiEdgeContract.ASSET_BASE_DIR,
    private val workspaceRootOverride: File? = null
) {
    private val json = Json { ignoreUnknownKeys = true }

    fun readVerifiedManifest(): VerifiedMithiEdgeManifest {
        val manifestPath = "$baseAssetDir/manifest.verified.json"
        val raw = runCatching {
            context.assets.open(manifestPath).bufferedReader(Charsets.UTF_8).use { it.readText() }
        }.getOrElse { err ->
            throw IllegalStateException("Missing Mithi v1 Edge manifest at assets/$manifestPath: ${err.message}", err)
        }
        val parsed = json.decodeFromString<VerifiedMithiEdgeManifest>(raw)
        require(parsed.modelRepository == MithiEdgeContract.MODEL_REPO) {
            "Unexpected Edge model repository '${parsed.modelRepository}'"
        }
        require(parsed.revision == MithiEdgeContract.MODEL_REVISION) {
            "Unexpected Edge model revision '${parsed.revision}'"
        }
        require(!parsed.fallbackAllowed) {
            "Fallback TTS must remain disabled in Edge manifest."
        }
        return parsed
    }

    fun inspectAssetBundleSummary(): Result<VerifiedMithiEdgeManifest> = runCatching {
        val manifest = readVerifiedManifest()
        context.assets.open("$baseAssetDir/LICENSE").use { stream ->
            check(stream.read() >= 0) { "Bundled Edge Apache-2.0 LICENSE is empty." }
        }
        context.assets.open("$baseAssetDir/NOTICE.txt").use { stream ->
            check(stream.read() >= 0) { "Bundled Edge NOTICE.txt is empty." }
        }
        manifest
    }

    fun verifyAndExtractWorkspace(): Result<VerifiedMithiEdgeWorkspace> = runCatching {
        val manifest = readVerifiedManifest()

        var totalCompressed = 0L
        for (entry in manifest.assets) {
            context.assets.open(entry.assetPath).use { stream ->
                val digest = MessageDigest.getInstance("SHA-256")
                val buf = ByteArray(32 * 1024)
                var count = 0L
                while (true) {
                    val n = stream.read(buf)
                    if (n < 0) break
                    digest.update(buf, 0, n)
                    count += n
                }
                check(count == entry.sizeBytes) {
                    "Size mismatch for '${entry.assetPath}': expected ${entry.sizeBytes}, got $count"
                }
                val actualSha = digest.digest().joinToString("") { "%02x".format(it) }
                check(actualSha == entry.sha256) {
                    "SHA-256 mismatch for '${entry.assetPath}': expected ${entry.sha256}, got $actualSha"
                }
                totalCompressed += count
            }
        }

        val workspaceBase = workspaceRootOverride ?: File(
            context.noBackupFilesDir,
            "voice/mithi-v1-edge/${manifest.revision}"
        )
        workspaceBase.mkdirs()

        val targets = listOf(
            "bert.onnx" to "$baseAssetDir/onnx/bert.onnx.gzbin",
            "reader.onnx" to "$baseAssetDir/onnx/reader.onnx.gzbin",
            "writer_mem.onnx" to "$baseAssetDir/onnx/writer_mem.onnx.gzbin",
            "writer_kv.onnx" to "$baseAssetDir/onnx/writer_kv.onnx.gzbin",
            "decoder.onnx" to "$baseAssetDir/onnx/decoder.onnx.gzbin",
            "depth.bin" to "$baseAssetDir/onnx/depth.bin.gzbin",
            "spiece.model" to "$baseAssetDir/onnx/spiece.model.gzbin",
            "old2new.npy" to "$baseAssetDir/onnx/old2new.npy.gzbin"
        )

        var totalExtracted = 0L
        val extracted = mutableMapOf<String, File>()
        for ((outName, gzAssetPath) in targets) {
            val spec = manifest.unpackedVerification[outName]
                ?: error("Missing unpackedVerification spec for $outName")
            val destFile = File(workspaceBase, outName)
            if (isFileValid(destFile, spec)) {
                extracted[outName] = destFile
                totalExtracted += destFile.length()
                continue
            }

            val tmpFile = File(workspaceBase, "$outName.tmp")
            if (tmpFile.exists()) tmpFile.delete()

            context.assets.open(gzAssetPath).use { rawIn ->
                GZIPInputStream(rawIn).use { gzIn ->
                    tmpFile.outputStream().use { fos ->
                        val buf = ByteArray(32 * 1024)
                        while (true) {
                            val n = gzIn.read(buf)
                            if (n < 0) break
                            fos.write(buf, 0, n)
                        }
                    }
                }
            }

            if (!isFileValid(tmpFile, spec)) {
                tmpFile.delete()
                throw SecurityException(
                    "Extracted Edge binary verification failed for $outName (expected size=${spec.sizeBytes}, sha256=${spec.sha256})"
                )
            }
            if (destFile.exists()) destFile.delete()
            if (!tmpFile.renameTo(destFile)) {
                tmpFile.copyTo(destFile, overwrite = true)
                tmpFile.delete()
            }
            extracted[outName] = destFile
            totalExtracted += destFile.length()
        }

        VerifiedMithiEdgeWorkspace(
            manifest = manifest,
            rootDir = workspaceBase,
            bertOnnx = extracted.getValue("bert.onnx"),
            readerOnnx = extracted.getValue("reader.onnx"),
            writerMemOnnx = extracted.getValue("writer_mem.onnx"),
            writerKvOnnx = extracted.getValue("writer_kv.onnx"),
            decoderOnnx = extracted.getValue("decoder.onnx"),
            depthBin = extracted.getValue("depth.bin"),
            spieceModel = extracted.getValue("spiece.model"),
            old2newNpy = extracted.getValue("old2new.npy"),
            compressedBundleBytes = totalCompressed,
            extractedStorageBytes = totalExtracted
        )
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
        fun sha256Hex(bytes: ByteArray): String = MithiAssetVerifier.sha256Hex(bytes)
    }
}
