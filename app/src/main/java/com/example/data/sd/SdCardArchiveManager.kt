package com.example.data.sd

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Base64
import androidx.core.content.FileProvider
import androidx.documentfile.provider.DocumentFile
import com.example.security.DeviceIdentitySnapshot
import com.example.security.PortableDeviceRecord
import com.example.security.UnlockRateLimiter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.io.IOException
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Arrays
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Manages the portable `JARVIS_CARD/` data home through Storage Access Framework (SAF) or
 * injectable [PortableStorageRoot]:
 * - Validates unsupported/revoked/read-only/full/removed card conditions safely.
 * - Creates & validates versioned manifest without overwriting compatible existing manifests,
 *   and refuses unknown future schema versions.
 * - Repairs missing skeleton folders without erasing user files.
 * - Executes atomic snapshot writes backed by a persistent transaction journal & SHA-256 checks.
 * - Enforces owner passphrase encryption on cross-device restores with non-destructive rate limiting.
 * - Handles APK metadata & OS system package-installer handoff (no silent installs, no fake APKs).
 */
class SdCardArchiveManager(
    private val context: Context,
    val rateLimiter: UnlockRateLimiter = UnlockRateLimiter()
) {
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }

    fun validateSafUriAndPermission(uri: Uri): Result<DocumentFile> {
        if (uri.scheme != "content") {
            return Result.failure(IllegalArgumentException("UNSUPPORTED_URI: Must choose a folder via Android SAF."))
        }
        val persisted = context.contentResolver.persistedUriPermissions.any {
            it.uri == uri && it.isReadPermission
        }
        val doc = runCatching { DocumentFile.fromTreeUri(context, uri) }.getOrNull()
        if (doc == null || !doc.exists() || !doc.isDirectory) {
            return Result.failure(IllegalStateException("CARD_UNAVAILABLE_OR_REVOKED: Persisted permission=${persisted}"))
        }
        val seg = uri.lastPathSegment.orEmpty()
        // Reject unsupported raw root volumes without an explicit JARVIS subfolder or root alias
        if (seg.endsWith(":") && doc.name.isNullOrBlank()) {
            return Result.failure(IllegalArgumentException("UNSUPPORTED_ROOT: Select an accessible folder rather than raw root."))
        }
        return Result.success(doc)
    }

    fun hasPersistedUriPermission(uri: Uri): Boolean =
        context.contentResolver.persistedUriPermissions.any {
            it.uri == uri && it.isReadPermission && it.isWritePermission
        }

    fun openSafStorageRoot(uri: Uri, persistPermission: Boolean = true): Result<SafPortableStorageRoot> {
        if (persistPermission) {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            runCatching { context.contentResolver.takePersistableUriPermission(uri, flags) }
        }
        val tree = validateSafUriAndPermission(uri).getOrElse { return Result.failure(it) }
        val cardRoot = if (tree.name == "JARVIS_CARD") {
            tree
        } else {
            tree.findFile("JARVIS_CARD") ?: tree.createDirectory("JARVIS_CARD")
                ?: return Result.failure(IOException("Cannot create or access JARVIS_CARD inside selected folder."))
        }
        return Result.success(SafPortableStorageRoot(context, cardRoot, uri))
    }

    suspend fun initializeOrInspectCard(
        storage: PortableStorageRoot,
        identity: DeviceIdentitySnapshot,
        portableDeviceRecord: PortableDeviceRecord,
        unsyncedLocalChanges: Int = 0
    ): CardOperationOutcome = withContext(Dispatchers.IO) {
        if (!storage.exists() || !storage.canRead()) {
            val report = CardHealthReport(
                connectionState = CardConnectionState.CARD_ABSENT,
                unsyncedLocalChanges = unsyncedLocalChanges,
                statusDetail = "Portable card folder is absent or unreadable. Local unsynced changes are preserved internally."
            )
            return@withContext CardOperationOutcome.Blocked(report.connectionState, report.statusDetail, report)
        }

        val readOnly = !storage.canWrite()
        val repaired = mutableListOf<String>()
        if (!readOnly) {
            REQUIRED_DIRS.forEach { dir ->
                if (!storage.directoryExists(dir)) {
                    if (storage.ensureDirectory(dir)) repaired += dir
                }
            }
        }

        val existingManifestBytes = storage.readBytes(MANIFEST_FILE).getOrNull()
        val manifest = if (existingManifestBytes != null) {
            val parsed = runCatching {
                json.decodeFromString<CardManifest>(String(existingManifestBytes, Charsets.UTF_8))
            }.getOrElse { err ->
                val report = CardHealthReport(
                    connectionState = CardConnectionState.CORRUPT_RECOVERY_NEEDED,
                    repairedDirectories = repaired,
                    unsyncedLocalChanges = unsyncedLocalChanges,
                    availableBytes = storage.availableBytes(),
                    statusDetail = "Corrupt manifest.json: ${err.message}"
                )
                return@withContext CardOperationOutcome.Blocked(report.connectionState, report.statusDetail, report)
            }
            if (parsed.schemaVersion > CardManifest.SUPPORTED_SCHEMA_VERSION) {
                val report = CardHealthReport(
                    connectionState = CardConnectionState.UNSUPPORTED_SCHEMA,
                    archiveId = parsed.archiveId,
                    schemaVersion = parsed.schemaVersion,
                    repairedDirectories = repaired,
                    unsyncedLocalChanges = unsyncedLocalChanges,
                    availableBytes = storage.availableBytes(),
                    statusDetail = "Unknown future manifest schemaVersion=${parsed.schemaVersion}; refusing overwrite."
                )
                return@withContext CardOperationOutcome.Blocked(report.connectionState, report.statusDetail, report)
            }
            parsed
        } else {
            if (readOnly) {
                val report = CardHealthReport(
                    connectionState = CardConnectionState.READ_ONLY,
                    repairedDirectories = repaired,
                    unsyncedLocalChanges = unsyncedLocalChanges,
                    availableBytes = storage.availableBytes(),
                    statusDetail = "Card is read-only and has no existing manifest.json."
                )
                return@withContext CardOperationOutcome.Blocked(report.connectionState, report.statusDetail, report)
            }
            val now = System.currentTimeMillis()
            val created = CardManifest(
                schemaVersion = CardManifest.SUPPORTED_SCHEMA_VERSION,
                archiveId = "CARD-${UUID.randomUUID().toString().take(12).uppercase()}",
                createdByInstallUuid = identity.installationUuid,
                createdAtEpochMs = now,
                updatedAtEpochMs = now
            )
            storage.writeBytesAtomic(MANIFEST_FILE, json.encodeToString(created).toByteArray())
                .onFailure { err ->
                    val report = CardHealthReport(
                        connectionState = CardConnectionState.CARD_FULL,
                        unsyncedLocalChanges = unsyncedLocalChanges,
                        availableBytes = storage.availableBytes(),
                        statusDetail = "Failed writing initial manifest.json: ${err.message}"
                    )
                    return@withContext CardOperationOutcome.Blocked(report.connectionState, report.statusDetail, report)
                }
            created
        }

        // Update device registry (public fingerprint + friendly label ONLY; NEVER private Keystore key)
        val devices = loadDevicesRegistry(storage).toMutableList()
        if (!readOnly) {
            devices.removeAll { it.installationUuid == portableDeviceRecord.installationUuid }
            devices.add(portableDeviceRecord)
            storage.writeBytesAtomic(DEVICE_REGISTRY_FILE, json.encodeToString(devices).toByteArray())
        }

        val incompleteTx = findIncompleteJournalTransactions(storage)
        val apkMeta = readApkMetadata(storage)
        val state = when {
            readOnly -> CardConnectionState.READ_ONLY
            incompleteTx.isNotEmpty() -> CardConnectionState.CORRUPT_RECOVERY_NEEDED
            else -> CardConnectionState.CONNECTED_HEALTHY
        }

        val detail = when (state) {
            CardConnectionState.READ_ONLY -> "Card mounted read-only. Reads allowed; writes paused safely."
            CardConnectionState.CORRUPT_RECOVERY_NEEDED ->
                "Detected ${incompleteTx.size} incomplete journal transaction(s); last-known-good snapshot preserved."
            else -> "Archive ${manifest.archiveId} healthy (${devices.size} device record(s))."
        }

        val report = CardHealthReport(
            connectionState = state,
            archiveId = manifest.archiveId,
            schemaVersion = manifest.schemaVersion,
            repairedDirectories = repaired,
            registeredDevices = devices,
            activeSnapshotId = manifest.activeSnapshotId,
            incompleteJournalTxIds = incompleteTx,
            apkMetadata = apkMeta,
            unsyncedLocalChanges = unsyncedLocalChanges,
            availableBytes = storage.availableBytes(),
            statusDetail = detail
        )
        if (state == CardConnectionState.CONNECTED_HEALTHY) {
            CardOperationOutcome.Success(detail, report)
        } else {
            CardOperationOutcome.Blocked(state, detail, report)
        }
    }

    /**
     * Atomically writes an encrypted portable snapshot + transactional journal + integrity manifest.
     * If a mid-write disconnect or full card occurs, the previous committed manifest & snapshot
     * remain untouched and the PREPARE journal entry marks the interrupted transaction.
     */
    suspend fun writeAtomicPortableSnapshot(
        storage: PortableStorageRoot,
        identity: DeviceIdentitySnapshot,
        plainUserPayloadJson: String,
        ownerPassphrase: String,
        speakerProfileEnvelope: String? = null,
        registeredDevices: List<PortableDeviceRecord>,
        redactedSummary: String = "Non-sensitive portable snapshot"
    ): CardOperationOutcome = withContext(Dispatchers.IO) {
        if (!storage.exists() || !storage.canRead()) {
            val report = CardHealthReport(
                connectionState = CardConnectionState.CARD_ABSENT,
                statusDetail = "Cannot write snapshot: card is absent."
            )
            return@withContext CardOperationOutcome.Blocked(report.connectionState, report.statusDetail, report)
        }
        if (!storage.canWrite()) {
            val report = CardHealthReport(
                connectionState = CardConnectionState.READ_ONLY,
                statusDetail = "Cannot write snapshot: card is read-only."
            )
            return@withContext CardOperationOutcome.Blocked(report.connectionState, report.statusDetail, report)
        }
        if (ownerPassphrase.length < 6) {
            val report = CardHealthReport(
                connectionState = CardConnectionState.CONNECTED_HEALTHY,
                statusDetail = "Owner restore passphrase (min 6 chars) required for encrypted portable snapshot."
            )
            return@withContext CardOperationOutcome.Blocked(report.connectionState, report.statusDetail, report)
        }

        val currentManifest = storage.readBytes(MANIFEST_FILE).getOrNull()?.let {
            runCatching { json.decodeFromString<CardManifest>(String(it, Charsets.UTF_8)) }.getOrNull()
        } ?: return@withContext CardOperationOutcome.Blocked(
            CardConnectionState.CORRUPT_RECOVERY_NEEDED,
            "manifest.json missing or unreadable; initialize card first.",
            CardHealthReport(CardConnectionState.CORRUPT_RECOVERY_NEEDED)
        )

        val snapshotId = "SNAP-${System.currentTimeMillis()}-${UUID.randomUUID().toString().take(6).uppercase()}"
        val snapshotPath = "memory/snapshots/$snapshotId.json"
        val encryptedUserB64 = encryptWithPassphrase(plainUserPayloadJson.toByteArray(Charsets.UTF_8), ownerPassphrase)
        val payloadObj = PortableMemoryPayload(
            sourceInstallUuid = identity.installationUuid,
            sourcePublicFingerprint = identity.publicKeyFingerprint,
            snapshotId = snapshotId,
            createdAtEpochMs = System.currentTimeMillis(),
            deviceRegistry = registeredDevices,
            encryptedUserPayloadB64 = encryptedUserB64,
            encryptedSpeakerProfileEnvelope = speakerProfileEnvelope,
            redactedSummary = redactedSummary
        )
        val snapshotBytes = json.encodeToString(payloadObj).toByteArray(Charsets.UTF_8)
        val snapshotSha = sha256Hex(snapshotBytes)

        val free = storage.availableBytes()
        val estNeeded = snapshotBytes.size.toLong() + 8192L
        if (free != null && free < estNeeded) {
            val report = CardHealthReport(
                connectionState = CardConnectionState.CARD_FULL,
                archiveId = currentManifest.archiveId,
                schemaVersion = currentManifest.schemaVersion,
                activeSnapshotId = currentManifest.activeSnapshotId,
                availableBytes = free,
                statusDetail = "Card full: need $estNeeded bytes, only $free bytes available. Previous snapshot preserved."
            )
            return@withContext CardOperationOutcome.Blocked(CardConnectionState.CARD_FULL, report.statusDetail, report)
        }

        val txId = "TX-${UUID.randomUUID().toString().take(8).uppercase()}"
        val journal = loadJournal(storage).toMutableList()
        journal.add(
            JournalRecord(
                txId = txId,
                phase = "PREPARE",
                targetPath = snapshotPath,
                sha256 = snapshotSha,
                timestampMs = System.currentTimeMillis(),
                detail = "Staging encrypted snapshot $snapshotId"
            )
        )
        storage.writeBytesAtomic(JOURNAL_FILE, json.encodeToString(journal).toByteArray())
            .onFailure { err ->
                val report = CardHealthReport(
                    connectionState = CardConnectionState.CARD_ABSENT,
                    archiveId = currentManifest.archiveId,
                    activeSnapshotId = currentManifest.activeSnapshotId,
                    statusDetail = "Journal PREPARE failed (${err.message}); previous snapshot untouched."
                )
                return@withContext CardOperationOutcome.Blocked(report.connectionState, report.statusDetail, report)
            }

        // Write snapshot atomically
        storage.writeBytesAtomic(snapshotPath, snapshotBytes)
            .onFailure { err ->
                val state = if (!storage.exists()) CardConnectionState.CARD_ABSENT else CardConnectionState.CORRUPT_RECOVERY_NEEDED
                val report = CardHealthReport(
                    connectionState = state,
                    archiveId = currentManifest.archiveId,
                    activeSnapshotId = currentManifest.activeSnapshotId,
                    incompleteJournalTxIds = listOf(txId),
                    statusDetail = "Snapshot write interrupted (${err.message}); previous snapshot ${currentManifest.activeSnapshotId} preserved intact."
                )
                return@withContext CardOperationOutcome.Blocked(state, report.statusDetail, report)
            }

        // Verify read-back SHA-256
        val readBack = storage.readBytes(snapshotPath).getOrNull()
        val verifiedSha = readBack?.let { sha256Hex(it) }
        if (verifiedSha != snapshotSha) {
            val report = CardHealthReport(
                connectionState = CardConnectionState.CORRUPT_RECOVERY_NEEDED,
                archiveId = currentManifest.archiveId,
                activeSnapshotId = currentManifest.activeSnapshotId,
                incompleteJournalTxIds = listOf(txId),
                statusDetail = "Post-write snapshot checksum verification failed; rollback active."
            )
            return@withContext CardOperationOutcome.Blocked(report.connectionState, report.statusDetail, report)
        }

        // Update integrity map, manifest, and journal COMMITTED
        val integrity = loadIntegrityManifest(storage)
        val updatedEntries = integrity.entries.toMutableMap().apply { put(snapshotPath, snapshotSha) }
        storage.writeBytesAtomic(
            INTEGRITY_FILE,
            json.encodeToString(IntegrityManifest(updatedAtEpochMs = System.currentTimeMillis(), entries = updatedEntries)).toByteArray()
        )

        val updatedManifest = currentManifest.copy(
            updatedAtEpochMs = System.currentTimeMillis(),
            activeSnapshotId = snapshotId,
            activeSnapshotSha256 = snapshotSha,
            snapshotCount = currentManifest.snapshotCount + 1
        )
        storage.writeBytesAtomic(MANIFEST_FILE, json.encodeToString(updatedManifest).toByteArray())

        journal.add(
            JournalRecord(
                txId = txId,
                phase = "COMMITTED",
                targetPath = snapshotPath,
                sha256 = snapshotSha,
                timestampMs = System.currentTimeMillis(),
                detail = "Verified snapshot $snapshotId"
            )
        )
        storage.writeBytesAtomic(JOURNAL_FILE, json.encodeToString(journal).toByteArray())

        val report = CardHealthReport(
            connectionState = CardConnectionState.CONNECTED_HEALTHY,
            archiveId = updatedManifest.archiveId,
            schemaVersion = updatedManifest.schemaVersion,
            registeredDevices = registeredDevices,
            activeSnapshotId = snapshotId,
            incompleteJournalTxIds = emptyList(),
            apkMetadata = readApkMetadata(storage),
            unsyncedLocalChanges = 0,
            availableBytes = storage.availableBytes(),
            statusDetail = "Snapshot $snapshotId committed & SHA-256 verified."
        )
        CardOperationOutcome.Success(report.statusDetail, report)
    }

    /**
     * Reconciles interrupted PREPARE journal entries cleanly (marks ROLLED_BACK and keeps last good snapshot).
     */
    suspend fun reconcileJournal(storage: PortableStorageRoot): List<String> = withContext(Dispatchers.IO) {
        val journal = loadJournal(storage).toMutableList()
        val incomplete = findIncompleteJournalTransactions(storage)
        if (incomplete.isEmpty() || !storage.canWrite()) return@withContext emptyList()
        val now = System.currentTimeMillis()
        incomplete.forEach { txId ->
            journal.add(
                JournalRecord(
                    txId = txId,
                    phase = "ROLLED_BACK",
                    targetPath = "",
                    sha256 = "",
                    timestampMs = now,
                    detail = "Recovered interrupted write without modifying committed snapshot."
                )
            )
        }
        storage.writeBytesAtomic(JOURNAL_FILE, json.encodeToString(journal).toByteArray())
        incomplete
    }

    /**
     * Restores portable memory & optional speaker envelope from a card snapshot.
     * Cross-device restores explicitly require [ownerExplicitConsent] + valid [ownerPassphrase],
     * guarded by non-destructive [UnlockRateLimiter].
     */
    suspend fun restoreFromLatestSnapshot(
        storage: PortableStorageRoot,
        currentInstallUuid: String,
        ownerExplicitConsent: Boolean,
        ownerPassphrase: String
    ): Result<Pair<String, String?>> = withContext(Dispatchers.IO) {
        val rate = rateLimiter.checkAllowed()
        if (!rate.allowed) {
            return@withContext Result.failure(
                SecurityException("RATE_LIMITED: Too many failed unlock attempts. Retry in ${rate.cooldownRemainingSeconds}s (no data wiped).")
            )
        }

        val manifestBytes = storage.readBytes(MANIFEST_FILE).getOrElse { return@withContext Result.failure(it) }
        val manifest = runCatching {
            json.decodeFromString<CardManifest>(String(manifestBytes, Charsets.UTF_8))
        }.getOrElse { return@withContext Result.failure(it) }

        val snapId = manifest.activeSnapshotId
            ?: return@withContext Result.failure(IllegalStateException("No committed snapshot on card yet."))
        val snapPath = "memory/snapshots/$snapId.json"
        val snapBytes = storage.readBytes(snapPath).getOrElse { return@withContext Result.failure(it) }

        val expectedSha = manifest.activeSnapshotSha256
        if (expectedSha != null && sha256Hex(snapBytes) != expectedSha) {
            return@withContext Result.failure(SecurityException("Snapshot integrity SHA-256 verification failed."))
        }

        val payload = runCatching {
            json.decodeFromString<PortableMemoryPayload>(String(snapBytes, Charsets.UTF_8))
        }.getOrElse { return@withContext Result.failure(it) }

        if (payload.sourceInstallUuid != currentInstallUuid && !ownerExplicitConsent) {
            return@withContext Result.failure(
                IllegalStateException("CROSS_DEVICE_CONSENT_REQUIRED: Snapshot belongs to installation ${payload.sourceInstallUuid}. Owner consent & unlock required.")
            )
        }

        val decrypted = runCatching {
            decryptWithPassphrase(payload.encryptedUserPayloadB64, ownerPassphrase)
        }.getOrElse {
            val next = rateLimiter.recordFailure()
            val note = if (!next.allowed) " Cooldown active for ${next.cooldownRemainingSeconds}s." else ""
            return@withContext Result.failure(
                SecurityException("OWNER_UNLOCK_FAILED: Invalid passphrase or tampered encrypted archive.$note")
            )
        }
        rateLimiter.recordSuccess()
        val text = String(decrypted, Charsets.UTF_8)
        Arrays.fill(decrypted, 0.toByte())
        Result.success(text to payload.encryptedSpeakerProfileEnvelope)
    }

    /**
     * Records APK metadata onto `packages/apk/` ONLY if real APK bytes exist (never writes fake APK).
     */
    suspend fun recordApkPackageMetadata(
        storage: PortableStorageRoot,
        metadata: ApkPackageMetadata,
        actualApkBytes: ByteArray?
    ): Result<ApkPackageMetadata> = withContext(Dispatchers.IO) {
        if (actualApkBytes == null || actualApkBytes.isEmpty()) {
            return@withContext Result.failure(
                IllegalStateException("NO_APK_ARTIFACT: Refusing to write fake APK or metadata after absent/failed build.")
            )
        }
        val computedSha = sha256Hex(actualApkBytes)
        if (computedSha != metadata.apkSha256) {
            return@withContext Result.failure(SecurityException("APK SHA-256 mismatch against declared metadata."))
        }
        storage.writeBytesAtomic("packages/apk/${metadata.apkFileName}", actualApkBytes).getOrThrow()
        storage.writeBytesAtomic(APK_METADATA_FILE, json.encodeToString(metadata).toByteArray()).getOrThrow()
        Result.success(metadata)
    }

    /**
     * Builds a standard Android system package-installer handoff Intent (never silently installs).
     */
    fun createSystemPackageInstallerIntent(apkFile: File): Intent {
        val uri = runCatching {
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apkFile)
        }.getOrElse { Uri.fromFile(apkFile) }
        return Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    private fun loadDevicesRegistry(storage: PortableStorageRoot): List<PortableDeviceRecord> =
        storage.readBytes(DEVICE_REGISTRY_FILE).getOrNull()?.let { bytes ->
            runCatching { json.decodeFromString<List<PortableDeviceRecord>>(String(bytes, Charsets.UTF_8)) }.getOrNull()
        } ?: emptyList()

    private fun loadJournal(storage: PortableStorageRoot): List<JournalRecord> =
        storage.readBytes(JOURNAL_FILE).getOrNull()?.let { bytes ->
            runCatching { json.decodeFromString<List<JournalRecord>>(String(bytes, Charsets.UTF_8)) }.getOrNull()
        } ?: emptyList()

    private fun loadIntegrityManifest(storage: PortableStorageRoot): IntegrityManifest =
        storage.readBytes(INTEGRITY_FILE).getOrNull()?.let { bytes ->
            runCatching { json.decodeFromString<IntegrityManifest>(String(bytes, Charsets.UTF_8)) }.getOrNull()
        } ?: IntegrityManifest(updatedAtEpochMs = 0L)

    private fun readApkMetadata(storage: PortableStorageRoot): ApkPackageMetadata? =
        storage.readBytes(APK_METADATA_FILE).getOrNull()?.let { bytes ->
            runCatching { json.decodeFromString<ApkPackageMetadata>(String(bytes, Charsets.UTF_8)) }.getOrNull()
        }

    private fun findIncompleteJournalTransactions(storage: PortableStorageRoot): List<String> {
        val journal = loadJournal(storage)
        val byTx = journal.groupBy { it.txId }
        return byTx.filterValues { recs ->
            recs.any { it.phase == "PREPARE" } && recs.none { it.phase == "COMMITTED" || it.phase == "ROLLED_BACK" }
        }.keys.toList()
    }

    private fun encryptWithPassphrase(plain: ByteArray, passphrase: String): String {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val key = deriveKey(passphrase, salt)
        return try {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, key)
            "${Base64.encodeToString(salt, Base64.NO_WRAP)}:" +
                "${Base64.encodeToString(cipher.iv, Base64.NO_WRAP)}:" +
                Base64.encodeToString(cipher.doFinal(plain), Base64.NO_WRAP)
        } finally {
            Arrays.fill(key.encoded, 0.toByte())
        }
    }

    private fun decryptWithPassphrase(envelope: String, passphrase: String): ByteArray {
        val parts = envelope.split(":")
        require(parts.size == 3) { "Corrupt portable cipher envelope" }
        val salt = Base64.decode(parts[0], Base64.NO_WRAP)
        val iv = Base64.decode(parts[1], Base64.NO_WRAP)
        val ct = Base64.decode(parts[2], Base64.NO_WRAP)
        val key = deriveKey(passphrase, salt)
        return try {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
            cipher.doFinal(ct)
        } finally {
            Arrays.fill(key.encoded, 0.toByte())
        }
    }

    private fun deriveKey(passphrase: String, salt: ByteArray): SecretKeySpec {
        val md = MessageDigest.getInstance("SHA-256")
        md.update(salt)
        md.update(passphrase.toByteArray(Charsets.UTF_8))
        return SecretKeySpec(md.digest(), "AES")
    }

    companion object {
        const val MANIFEST_FILE = "manifest.json"
        const val DEVICE_REGISTRY_FILE = "devices/registry.json"
        const val JOURNAL_FILE = "memory/journal/journal.json"
        const val INTEGRITY_FILE = "integrity/checksums.json"
        const val APK_METADATA_FILE = "packages/apk/apk_metadata.json"

        val REQUIRED_DIRS = listOf(
            "models",
            "memory",
            "memory/snapshots",
            "memory/journal",
            "profiles",
            "profiles/speaker",
            "devices",
            "packages",
            "packages/apk",
            "integrity",
            "logs",
            "logs/redacted",
            "backups"
        )

        fun sha256Hex(bytes: ByteArray): String =
            MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
    }
}
