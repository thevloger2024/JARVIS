package com.example.data.sd

import android.content.Context
import android.net.Uri
import android.os.StatFs
import android.system.Os
import androidx.documentfile.provider.DocumentFile
import java.io.File
import java.io.IOException

interface PortableStorageRoot {
    val displayName: String
    fun exists(): Boolean
    fun canRead(): Boolean
    fun canWrite(): Boolean
    fun availableBytes(): Long?
    fun ensureDirectory(relativePath: String): Boolean
    fun directoryExists(relativePath: String): Boolean
    fun fileExists(relativePath: String): Boolean
    fun readBytes(relativePath: String): Result<ByteArray>
    fun writeBytesAtomic(relativePath: String, bytes: ByteArray): Result<Unit>
    fun deleteFile(relativePath: String): Boolean
    fun listFiles(relativeDir: String): List<String>
}

class FilePortableStorageRoot(
    private val rootDir: File,
    override val displayName: String = rootDir.name,
    private val forcedReadOnly: Boolean = false,
    private val forcedAbsent: Boolean = false,
    private val forcedAvailableBytes: Long? = null,
    private val failWriteOnTargetContaining: String? = null
) : PortableStorageRoot {

    override fun exists(): Boolean = !forcedAbsent && rootDir.exists() && rootDir.isDirectory
    override fun canRead(): Boolean = !forcedAbsent && rootDir.canRead()
    override fun canWrite(): Boolean = !forcedAbsent && !forcedReadOnly && rootDir.canWrite()

    override fun availableBytes(): Long? {
        if (forcedAbsent) return 0L
        if (forcedAvailableBytes != null) return forcedAvailableBytes
        return runCatching {
            val st = StatFs(rootDir.path)
            if (st.blockCountLong <= 0L) null else st.availableBlocksLong * st.blockSizeLong
        }.getOrNull()
    }

    override fun ensureDirectory(relativePath: String): Boolean {
        if (!canWrite()) return false
        val target = resolveSafe(relativePath) ?: return false
        return target.exists() || target.mkdirs()
    }

    override fun directoryExists(relativePath: String): Boolean {
        val target = resolveSafe(relativePath) ?: return false
        return exists() && target.exists() && target.isDirectory
    }

    override fun fileExists(relativePath: String): Boolean {
        val target = resolveSafe(relativePath) ?: return false
        return exists() && target.exists() && target.isFile
    }

    override fun readBytes(relativePath: String): Result<ByteArray> = runCatching {
        check(!forcedAbsent) { "Card was removed or unmounted." }
        val target = resolveSafe(relativePath) ?: throw SecurityException("Unsafe relative path: $relativePath")
        check(target.exists() && target.isFile) { "Missing file: $relativePath" }
        target.readBytes()
    }

    override fun writeBytesAtomic(relativePath: String, bytes: ByteArray): Result<Unit> = runCatching {
        check(!forcedAbsent) { "Card is absent." }
        check(!forcedReadOnly) { "Card is mounted read-only." }
        if (failWriteOnTargetContaining != null && relativePath.contains(failWriteOnTargetContaining)) {
            throw IOException("Simulated card disconnect during write to $relativePath")
        }
        val free = availableBytes()
        if (free != null && free < bytes.size.toLong()) {
            throw IOException("Insufficient free space on card ($free < ${bytes.size})")
        }
        val dest = resolveSafe(relativePath) ?: throw SecurityException("Unsafe path: $relativePath")
        dest.parentFile?.mkdirs()
        val tmp = File(dest.parentFile, "${dest.name}.tmp")
        tmp.writeBytes(bytes)
        if (!tmp.renameTo(dest)) {
            tmp.copyTo(dest, overwrite = true)
            tmp.delete()
        }
    }

    override fun deleteFile(relativePath: String): Boolean {
        if (!canWrite()) return false
        val target = resolveSafe(relativePath) ?: return false
        return target.exists() && target.delete()
    }

    override fun listFiles(relativeDir: String): List<String> {
        val dir = resolveSafe(relativeDir) ?: return emptyList()
        return dir.listFiles()?.map { it.name } ?: emptyList()
    }

    private fun resolveSafe(rel: String): File? {
        if (rel.contains("..") || rel.startsWith("/")) return null
        val target = File(rootDir, rel)
        val canonicalRoot = rootDir.canonicalPath
        val canonicalTarget = target.canonicalPath
        return if (canonicalTarget == canonicalRoot || canonicalTarget.startsWith("$canonicalRoot${File.separator}")) {
            target
        } else {
            null
        }
    }
}

class SafPortableStorageRoot(
    private val context: Context,
    private val rootDoc: DocumentFile,
    private val rootUri: Uri
) : PortableStorageRoot {

    override val displayName: String
        get() = rootDoc.name ?: rootUri.lastPathSegment ?: "JARVIS_CARD"

    override fun exists(): Boolean = rootDoc.exists() && rootDoc.isDirectory
    override fun canRead(): Boolean = rootDoc.canRead()
    override fun canWrite(): Boolean = rootDoc.canWrite()

    override fun availableBytes(): Long? = runCatching {
        context.contentResolver.openFileDescriptor(rootUri, "r")?.use { pfd ->
            val statVfs = Os.fstatvfs(pfd.fileDescriptor)
            statVfs.f_bavail * statVfs.f_frsize
        }
    }.getOrNull()

    override fun ensureDirectory(relativePath: String): Boolean {
        if (!canWrite()) return false
        return navigateOrCreateDir(relativePath) != null
    }

    override fun directoryExists(relativePath: String): Boolean = findDoc(relativePath)?.isDirectory == true
    override fun fileExists(relativePath: String): Boolean = findDoc(relativePath)?.isFile == true

    override fun readBytes(relativePath: String): Result<ByteArray> = runCatching {
        val doc = findDoc(relativePath) ?: throw IOException("File not found on card: $relativePath")
        context.contentResolver.openInputStream(doc.uri)?.use { it.readBytes() }
            ?: throw IOException("Cannot open input stream for $relativePath")
    }

    override fun writeBytesAtomic(relativePath: String, bytes: ByteArray): Result<Unit> = runCatching {
        check(canWrite()) { "Selected folder is read-only or not writable." }
        val segments = relativePath.split("/").filter { it.isNotBlank() }
        require(segments.isNotEmpty() && !segments.contains("..")) { "Invalid path $relativePath" }
        val parent = if (segments.size > 1) {
            navigateOrCreateDir(segments.dropLast(1).joinToString("/"))
                ?: throw IOException("Could not create parent directory")
        } else {
            rootDoc
        }
        val fileName = segments.last()
        val mime = if (fileName.endsWith(".json")) "application/json" else "application/octet-stream"
        val tmpName = "$fileName.tmp"
        parent.findFile(tmpName)?.delete()
        val tmpDoc = parent.createFile(mime, tmpName) ?: throw IOException("Could not stage $tmpName")
        context.contentResolver.openOutputStream(tmpDoc.uri)?.use { out ->
            out.write(bytes)
            out.flush()
        } ?: throw IOException("Failed writing stream for $tmpName")

        parent.findFile(fileName)?.delete()
        val finalDoc = parent.createFile(mime, fileName) ?: throw IOException("Could not commit $fileName")
        context.contentResolver.openOutputStream(finalDoc.uri)?.use { out ->
            out.write(bytes)
            out.flush()
        } ?: throw IOException("Failed committing stream for $fileName")
        tmpDoc.delete()
        Unit
    }

    override fun deleteFile(relativePath: String): Boolean = findDoc(relativePath)?.delete() == true

    override fun listFiles(relativeDir: String): List<String> =
        findDoc(relativeDir)?.listFiles()?.mapNotNull { it.name } ?: emptyList()

    private fun navigateOrCreateDir(rel: String): DocumentFile? {
        var cur = rootDoc
        for (part in rel.split("/").filter { it.isNotBlank() }) {
            if (part == "..") return null
            cur = cur.findFile(part)?.takeIf { it.isDirectory } ?: cur.createDirectory(part) ?: return null
        }
        return cur
    }

    private fun findDoc(rel: String): DocumentFile? {
        var cur: DocumentFile? = rootDoc
        for (part in rel.split("/").filter { it.isNotBlank() }) {
            if (part == "..") return null
            cur = cur?.findFile(part)
        }
        return cur
    }
}
