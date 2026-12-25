package com.example

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.example.data.prefs.JarvisPreferences
import com.example.data.sd.ApkPackageMetadata
import com.example.data.sd.CardConnectionState
import com.example.data.sd.CardManifest
import com.example.data.sd.CardOperationOutcome
import com.example.data.sd.FilePortableStorageRoot
import com.example.data.sd.SdCardArchiveManager
import com.example.security.DeviceIdentityManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * Phase 2 Tests: P2-T11 .. P2-T24 and P2-T30 .. P2-T39
 * Portable JARVIS_CARD SD Archive, SAF checks, schema compatibility, missing-dir repair,
 * read-only / full / absent card states, atomic snapshots, journal rollback, tamper rejection,
 * cross-device passphrase restore + consent, APK metadata + OS installer handoff, and 50-cycle stress test.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SdCardArchiveAndApkTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }

    @Test
    fun `p2_t11_to_t14 SAF rejects unsupported file URI, repairs missing dirs safely, and preserves compatible manifest`() = runBlocking {
        val sdMgr = SdCardArchiveManager(context)
        assertTrue(sdMgr.validateSafUriAndPermission(Uri.parse("file:///sdcard/raw")).isFailure)

        val cardDir = tempFolder.newFolder("JARVIS_CARD")
        val root = FilePortableStorageRoot(cardDir)
        val idMgr = DeviceIdentityManager(context)
        val identity = idMgr.loadOrCreateIdentity("uuid-dev-1", "Pixel Test")
        val devRec = idMgr.toPortableRecord(identity, null, 1000L)

        // First initialization creates manifest and skeleton
        val first = sdMgr.initializeOrInspectCard(root, identity, devRec) as CardOperationOutcome.Success
        val archiveId = first.report.archiveId
        assertNotNull(archiveId)
        assertTrue(File(cardDir, "memory/snapshots").isDirectory)

        // Delete two skeleton directories and create user custom file to verify repair does NOT erase user files
        File(cardDir, "backups").delete()
        File(cardDir, "logs/redacted").delete()
        File(cardDir, "user_note.txt").writeText("keep me")

        val repaired = sdMgr.initializeOrInspectCard(root, identity, devRec) as CardOperationOutcome.Success
        assertEquals("Existing archiveId must remain unchanged", archiveId, repaired.report.archiveId)
        assertTrue(repaired.report.repairedDirectories.contains("backups"))
        assertTrue(File(cardDir, "backups").isDirectory)
        assertEquals("keep me", File(cardDir, "user_note.txt").readText())
    }

    @Test
    fun `p2_t15_to_t16 unknown future schema version is refused cleanly and corrupt manifest triggers recovery state`() = runBlocking {
        val sdMgr = SdCardArchiveManager(context)
        val idMgr = DeviceIdentityManager(context)
        val identity = idMgr.loadOrCreateIdentity("uuid-dev-2", "Handset B")
        val devRec = idMgr.toPortableRecord(identity, null, 1000L)

        val cardDir = tempFolder.newFolder("FUTURE_CARD")
        val futureManifest = CardManifest(
            schemaVersion = 99,
            archiveId = "CARD-FUTURE-99",
            createdByInstallUuid = "other-uuid",
            createdAtEpochMs = 1L,
            updatedAtEpochMs = 2L
        )
        File(cardDir, "manifest.json").writeText(json.encodeToString(futureManifest))
        val root = FilePortableStorageRoot(cardDir)

        val outcome = sdMgr.initializeOrInspectCard(root, identity, devRec) as CardOperationOutcome.Blocked
        assertEquals(CardConnectionState.UNSUPPORTED_SCHEMA, outcome.state)
        assertTrue("Future manifest must remain intact", File(cardDir, "manifest.json").readText().contains("CARD-FUTURE-99"))

        // Corrupt manifest check
        val corruptDir = tempFolder.newFolder("CORRUPT_CARD")
        File(corruptDir, "manifest.json").writeText("{bad json")
        val corruptOutcome = sdMgr.initializeOrInspectCard(FilePortableStorageRoot(corruptDir), identity, devRec) as CardOperationOutcome.Blocked
        assertEquals(CardConnectionState.CORRUPT_RECOVERY_NEEDED, corruptOutcome.state)
    }

    @Test
    fun `p2_t17_to_t20 read-only, card-absent, card-full, and offline unsynced counter reconciliation`() = runBlocking {
        val sdMgr = SdCardArchiveManager(context)
        val idMgr = DeviceIdentityManager(context)
        val identity = idMgr.loadOrCreateIdentity("uuid-dev-3", "Handset C")
        val devRec = idMgr.toPortableRecord(identity, null, 1000L)
        val cardDir = tempFolder.newFolder("RW_CARD")
        sdMgr.initializeOrInspectCard(FilePortableStorageRoot(cardDir), identity, devRec)

        // Read-only card allows read/detect but blocks writes
        val readOnlyRoot = FilePortableStorageRoot(cardDir, forcedReadOnly = true)
        val roInit = sdMgr.initializeOrInspectCard(readOnlyRoot, identity, devRec) as CardOperationOutcome.Blocked
        assertEquals(CardConnectionState.READ_ONLY, roInit.state)
        val roSnap = sdMgr.writeAtomicPortableSnapshot(readOnlyRoot, identity, "{}", "secret123", null, listOf(devRec)) as CardOperationOutcome.Blocked
        assertEquals(CardConnectionState.READ_ONLY, roSnap.state)

        // Absent card & offline mutation tracking
        val prefs = JarvisPreferences(context)
        prefs.incrementUnsyncedChanges()
        prefs.incrementUnsyncedChanges()
        assertEquals(2, prefs.flow.first().unsyncedChangesCount)

        val absentOutcome = sdMgr.initializeOrInspectCard(
            FilePortableStorageRoot(cardDir, forcedAbsent = true),
            identity,
            devRec,
            unsyncedLocalChanges = prefs.flow.first().unsyncedChangesCount
        ) as CardOperationOutcome.Blocked
        assertEquals(CardConnectionState.CARD_ABSENT, absentOutcome.state)
        assertEquals(2, absentOutcome.report.unsyncedLocalChanges)

        // Card full refuses snapshot safely without corrupting manifest
        val fullRoot = FilePortableStorageRoot(cardDir, forcedAvailableBytes = 64L)
        val fullOutcome = sdMgr.writeAtomicPortableSnapshot(fullRoot, identity, "{\"k\":\"v\"}", "secret123", null, listOf(devRec)) as CardOperationOutcome.Blocked
        assertEquals(CardConnectionState.CARD_FULL, fullOutcome.state)
    }

    @Test
    fun `p2_t21_to_t24_and_t30_to_t36 atomic snapshot commit, interrupted disconnect rollback, tamper reject, and cross-device consent restore`() = runBlocking {
        val sdMgr = SdCardArchiveManager(context)
        val idMgr = DeviceIdentityManager(context)
        val deviceA = idMgr.loadOrCreateIdentity("uuid-A", "Device A")
        val recA = idMgr.toPortableRecord(deviceA, null, 1000L)
        val cardDir = tempFolder.newFolder("PORTABLE_CARD")
        val rwRoot = FilePortableStorageRoot(cardDir)
        sdMgr.initializeOrInspectCard(rwRoot, deviceA, recA)

        // Commit first valid snapshot
        val firstSnap = sdMgr.writeAtomicPortableSnapshot(
            storage = rwRoot,
            identity = deviceA,
            plainUserPayloadJson = """{"memories":[{"id":"M1","content":"Original Good Snapshot"}]}""",
            ownerPassphrase = "owner-passphrase-123",
            speakerProfileEnvelope = "enc-voice-env",
            registeredDevices = listOf(recA)
        ) as CardOperationOutcome.Success
        val goodSnapId = firstSnap.report.activeSnapshotId!!

        // Simulate mid-write disconnect on second snapshot
        val failRoot = FilePortableStorageRoot(cardDir, failWriteOnTargetContaining = "memory/snapshots/")
        val interrupted = sdMgr.writeAtomicPortableSnapshot(
            storage = failRoot,
            identity = deviceA,
            plainUserPayloadJson = """{"memories":[{"id":"M2","content":"Broken Snapshot"}]}""",
            ownerPassphrase = "owner-passphrase-123",
            registeredDevices = listOf(recA)
        ) as CardOperationOutcome.Blocked
        assertEquals(goodSnapId, interrupted.report.activeSnapshotId)
        assertTrue(interrupted.report.incompleteJournalTxIds.isNotEmpty())

        // Reconcile interrupted journal cleanly
        val reconciled = sdMgr.reconcileJournal(rwRoot)
        assertEquals(1, reconciled.size)
        val healthAfter = sdMgr.initializeOrInspectCard(rwRoot, deviceA, recA) as CardOperationOutcome.Success
        assertEquals(goodSnapId, healthAfter.report.activeSnapshotId)
        assertTrue(healthAfter.report.incompleteJournalTxIds.isEmpty())

        // Cross-device restore WITHOUT explicit owner consent must fail
        val consentMissing = sdMgr.restoreFromLatestSnapshot(
            storage = rwRoot,
            currentInstallUuid = "uuid-B-new-device",
            ownerExplicitConsent = false,
            ownerPassphrase = "owner-passphrase-123"
        )
        assertTrue(consentMissing.isFailure)

        // Wrong passphrase fails non-destructively
        val wrongPass = sdMgr.restoreFromLatestSnapshot(
            storage = rwRoot,
            currentInstallUuid = "uuid-B-new-device",
            ownerExplicitConsent = true,
            ownerPassphrase = "wrong-password"
        )
        assertTrue(wrongPass.isFailure)

        // Valid cross-device restore succeeds and returns decrypted memory + speaker envelope
        val restored = sdMgr.restoreFromLatestSnapshot(
            storage = rwRoot,
            currentInstallUuid = "uuid-B-new-device",
            ownerExplicitConsent = true,
            ownerPassphrase = "owner-passphrase-123"
        ).getOrThrow()
        assertTrue(restored.first.contains("Original Good Snapshot"))
        assertEquals("enc-voice-env", restored.second)

        // Device registry on card contains public fingerprint ONLY, never Keystore private key material
        val regText = File(cardDir, "devices/registry.json").readText()
        assertTrue(regText.contains(deviceA.publicKeyFingerprint))
        assertFalse(regText.contains("PRIVATE KEY"))

        // Tampered snapshot file fails SHA-256 check
        val snapFile = File(cardDir, "memory/snapshots/$goodSnapId.json")
        snapFile.writeText(snapFile.readText() + "\n// tampered")
        val tampered = sdMgr.restoreFromLatestSnapshot(rwRoot, "uuid-A", true, "owner-passphrase-123")
        assertTrue("Tampered snapshot must fail SHA-256 integrity", tampered.isFailure)
    }

    @Test
    fun `p2_t37_to_t39 apk metadata refuses missing bytes, verifies real bytes, and hands off via system installer intent`() = runBlocking {
        val sdMgr = SdCardArchiveManager(context)
        val idMgr = DeviceIdentityManager(context)
        val identity = idMgr.loadOrCreateIdentity("uuid-apk", "Phone")
        val cardDir = tempFolder.newFolder("APK_CARD")
        val root = FilePortableStorageRoot(cardDir)
        sdMgr.initializeOrInspectCard(root, identity, idMgr.toPortableRecord(identity, null, 1000L))

        val fakeMeta = ApkPackageMetadata(
            versionName = "0.2.0",
            versionCode = 2,
            applicationId = context.packageName,
            apkFileName = "jarvis-debug.apk",
            apkSha256 = SdCardArchiveManager.sha256Hex("fake-apk-payload".toByteArray()),
            signingCertSha256 = "0".repeat(64),
            buildType = "debug",
            recordedAtEpochMs = 1000L
        )
        // Missing/empty APK bytes refused (no fake APK written)
        assertTrue(sdMgr.recordApkPackageMetadata(root, fakeMeta, null).isFailure)
        assertTrue(sdMgr.recordApkPackageMetadata(root, fakeMeta, ByteArray(0)).isFailure)

        // Valid APK bytes pass SHA-256 and write metadata
        val payload = "fake-apk-payload".toByteArray()
        assertTrue(sdMgr.recordApkPackageMetadata(root, fakeMeta, payload).isSuccess)
        assertTrue(File(cardDir, "packages/apk/jarvis-debug.apk").exists())

        val apkFile = File(context.cacheDir, "jarvis-test-handoff.apk").apply { writeBytes(payload) }
        val intent = sdMgr.createSystemPackageInstallerIntent(apkFile)
        assertEquals(Intent.ACTION_VIEW, intent.action)
        assertEquals("application/vnd.android.package-archive", intent.type)
        assertTrue((intent.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION) != 0)
    }

    @Test
    fun `p2_stress_50_cycles_sd_snapshot_and_integrity_roundtrip`() = runBlocking {
        val sdMgr = SdCardArchiveManager(context)
        val idMgr = DeviceIdentityManager(context)
        val identity = idMgr.loadOrCreateIdentity("uuid-stress-sd", "Stress Phone")
        val rec = idMgr.toPortableRecord(identity, null, 1000L)
        val cardDir = tempFolder.newFolder("STRESS_CARD")
        val root = FilePortableStorageRoot(cardDir)
        sdMgr.initializeOrInspectCard(root, identity, rec)

        repeat(50) { cycle ->
            val payload = """{"cycle":$cycle,"status":"ok"}"""
            val out = sdMgr.writeAtomicPortableSnapshot(
                storage = root,
                identity = identity,
                plainUserPayloadJson = payload,
                ownerPassphrase = "stress-pass-${cycle % 3 + 1000}",
                registeredDevices = listOf(rec)
            )
            assertTrue("Cycle $cycle should commit", out is CardOperationOutcome.Success)
            val restored = sdMgr.restoreFromLatestSnapshot(
                storage = root,
                currentInstallUuid = "uuid-stress-sd",
                ownerExplicitConsent = true,
                ownerPassphrase = "stress-pass-${cycle % 3 + 1000}"
            ).getOrThrow()
            assertTrue(restored.first.contains("\"cycle\":$cycle"))
        }
    }
}
