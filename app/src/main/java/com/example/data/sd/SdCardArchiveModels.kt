package com.example.data.sd

import com.example.security.PortableDeviceRecord
import kotlinx.serialization.Serializable

enum class CardConnectionState(val label: String) {
    NOT_CONFIGURED("Not Selected"),
    CONNECTED_HEALTHY("Connected & Verified"),
    PERMISSION_REVOKED("Permission Revoked — Re-select"),
    CARD_ABSENT("Card Absent / Unmounted"),
    READ_ONLY("Read-Only Card"),
    CARD_FULL("Insufficient Card Space"),
    UNSUPPORTED_SCHEMA("Unsupported Manifest Version"),
    CORRUPT_RECOVERY_NEEDED("Journal Interrupted / Checksum Alert")
}

@Serializable
data class CardManifest(
    val schemaVersion: Int = SUPPORTED_SCHEMA_VERSION,
    val archiveId: String,
    val createdByInstallUuid: String,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
    val project: String = "MARK 37 JARVIS",
    val networkPolicy: String = "DENY",
    val checksumAlgorithm: String = "SHA-256",
    val activeSnapshotId: String? = null,
    val activeSnapshotSha256: String? = null,
    val snapshotCount: Int = 0
) {
    companion object {
        const val SUPPORTED_SCHEMA_VERSION = 1
    }
}

@Serializable
data class JournalRecord(
    val txId: String,
    val phase: String, // PREPARE, COMMITTED, ROLLED_BACK, FAILED
    val targetPath: String,
    val sha256: String,
    val timestampMs: Long,
    val detail: String
)

@Serializable
data class IntegrityManifest(
    val schemaVersion: Int = 1,
    val updatedAtEpochMs: Long,
    val entries: Map<String, String> = emptyMap()
)

@Serializable
data class ApkPackageMetadata(
    val versionName: String,
    val versionCode: Int,
    val applicationId: String,
    val apkFileName: String,
    val apkSha256: String,
    val signingCertSha256: String,
    val buildType: String,
    val recordedAtEpochMs: Long
)

@Serializable
data class PortableMemoryPayload(
    val schemaVersion: Int = 1,
    val sourceInstallUuid: String,
    val sourcePublicFingerprint: String,
    val snapshotId: String,
    val createdAtEpochMs: Long,
    val deviceRegistry: List<PortableDeviceRecord>,
    val encryptedUserPayloadB64: String,
    val encryptedSpeakerProfileEnvelope: String? = null,
    val redactedSummary: String
)

data class CardHealthReport(
    val connectionState: CardConnectionState = CardConnectionState.NOT_CONFIGURED,
    val archiveId: String? = null,
    val schemaVersion: Int? = null,
    val repairedDirectories: List<String> = emptyList(),
    val registeredDevices: List<PortableDeviceRecord> = emptyList(),
    val activeSnapshotId: String? = null,
    val incompleteJournalTxIds: List<String> = emptyList(),
    val apkMetadata: ApkPackageMetadata? = null,
    val unsyncedLocalChanges: Int = 0,
    val availableBytes: Long? = null,
    val statusDetail: String = "Select a subfolder through Android's folder picker (SAF) to store JARVIS_CARD."
)

sealed class CardOperationOutcome {
    data class Success(val message: String, val report: CardHealthReport) : CardOperationOutcome()
    data class Blocked(
        val state: CardConnectionState,
        val reason: String,
        val report: CardHealthReport
    ) : CardOperationOutcome()
}
