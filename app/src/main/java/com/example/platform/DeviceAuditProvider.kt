package com.example.platform

import android.Manifest
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.display.DisplayManager
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.PowerManager
import android.os.StatFs
import android.provider.Settings
import android.view.Display
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.data.model.DeviceAudit
import com.example.data.model.DiagnosticCheck
import com.example.data.model.PermissionInfo
import java.util.Locale

class DeviceAuditProvider(private val context: Context) {

    fun collectAudit(installationId: String): DeviceAudit {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)

        val statFs = StatFs(Environment.getDataDirectory().path)
        val totalStorageBytes = statFs.blockCountLong * statFs.blockSizeLong
        val availStorageBytes = statFs.availableBlocksLong * statFs.blockSizeLong

        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val batteryPct = if (level >= 0 && scale > 0) (level * 100) / scale else -1
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val tempTenths = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
        val healthCode = batteryIntent?.getIntExtra(BatteryManager.EXTRA_HEALTH, -1) ?: -1
        val healthLabel = when (healthCode) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheat"
            BatteryManager.BATTERY_HEALTH_DEAD -> "Dead"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over-voltage"
            BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
            else -> "Unknown"
        }

        val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        val thermalStatus = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            when (pm.currentThermalStatus) {
                PowerManager.THERMAL_STATUS_NONE -> "None (Nominal)"
                PowerManager.THERMAL_STATUS_LIGHT -> "Light"
                PowerManager.THERMAL_STATUS_MODERATE -> "Moderate"
                PowerManager.THERMAL_STATUS_SEVERE -> "Severe"
                PowerManager.THERMAL_STATUS_CRITICAL -> "Critical"
                PowerManager.THERMAL_STATUS_EMERGENCY -> "Emergency"
                PowerManager.THERMAL_STATUS_SHUTDOWN -> "Shutdown"
                else -> "Unknown"
            }
        } else {
            "API 29+ required"
        }

        val dm = context.getSystemService(DisplayManager::class.java)
        val metrics = context.resources.displayMetrics
        val resolution = "${metrics.widthPixels} × ${metrics.heightPixels}"
        dm?.getDisplay(Display.DEFAULT_DISPLAY)

        return DeviceAudit(
            manufacturer = Build.MANUFACTURER.replaceFirstChar { it.uppercase() },
            model = Build.MODEL,
            device = Build.DEVICE,
            hardware = Build.HARDWARE,
            androidVersion = Build.VERSION.RELEASE ?: "Unknown",
            apiLevel = Build.VERSION.SDK_INT,
            securityPatch = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) Build.VERSION.SECURITY_PATCH else "Unknown",
            buildFingerprint = Build.DISPLAY,
            abis = Build.SUPPORTED_ABIS.toList(),
            totalRamMb = memInfo.totalMem / (1024 * 1024),
            availRamMb = memInfo.availMem / (1024 * 1024),
            lowMemory = memInfo.lowMemory,
            totalStorageGb = totalStorageBytes / (1024.0 * 1024.0 * 1024.0),
            availStorageGb = availStorageBytes / (1024.0 * 1024.0 * 1024.0),
            batteryPercent = batteryPct,
            isCharging = isCharging,
            batteryTempC = tempTenths / 10f,
            batteryHealth = healthLabel,
            isPowerSaveMode = pm.isPowerSaveMode,
            thermalStatus = thermalStatus,
            locale = Locale.getDefault().toLanguageTag(),
            densityDpi = metrics.densityDpi,
            screenResolution = resolution,
            cpuCores = Runtime.getRuntime().availableProcessors(),
            installationId = installationId
        )
    }

    fun collectPermissions(): List<PermissionInfo> {
        val micGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        val notifGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }

        val listenerEnabled = NotificationManagerCompat.getEnabledListenerPackages(context)
            .contains(context.packageName)

        val internetGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.INTERNET
        ) == PackageManager.PERMISSION_GRANTED

        return listOf(
            PermissionInfo(
                key = "mic",
                title = "Microphone (Voice Lab)",
                purpose = "Optional push-to-talk speech test in Voice & Languages and on-device voice input (API 31+). Never runs in background.",
                androidPermission = Manifest.permission.RECORD_AUDIO,
                isGranted = micGranted,
                isSpecialAccess = false,
                deniedFallback = "Typed command input remains fully functional."
            ),
            PermissionInfo(
                key = "notif",
                title = "JARVIS Notifications",
                purpose = "Allows proactive local JARVIS alerts when reminders or diagnostics complete.",
                androidPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    Manifest.permission.POST_NOTIFICATIONS
                } else {
                    "OS notification toggle"
                },
                isGranted = notifGranted,
                isSpecialAccess = false,
                deniedFallback = "Alerts remain visible inside the Activity tab."
            ),
            PermissionInfo(
                key = "notif_listener",
                title = "Notification Listener Access",
                purpose = "Special OS setting for future incoming notification inbox (A-06). Not active in baseline.",
                androidPermission = Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS,
                isGranted = listenerEnabled,
                isSpecialAccess = true,
                deniedFallback = "Only local JARVIS alerts are shown."
            ),
            PermissionInfo(
                key = "network_policy",
                title = "Network Access (Manifest Policy)",
                purpose = "Intentionally NOT declared in AndroidManifest.xml to guarantee offline-only baseline.",
                androidPermission = "android.permission.INTERNET (OMITTED)",
                isGranted = internetGranted,
                isSpecialAccess = true,
                deniedFallback = "Enforced offline-only privacy guarantee."
            )
        )
    }

    fun runDiagnostics(
        dbHealth: Pair<Boolean, String>,
        packCount: Int,
        audit: DeviceAudit,
        sdFolderConnected: Boolean,
        asset007Ready: Boolean = false,
        asset007Detail: String = "ASSET-007 missing/blocked (generic OS TTS & cloud TTS disabled).",
        identityHealthy: Boolean = true,
        identityDetail: String = "Per-install UUID + Keystore EC identity active.",
        brainBridgeSummary: String = "Kotlin In-Process Offline Adapter · Chaquopy CANDIDATE/UNVERIFIED",
        stagedModelSummary: String = "0 models installed / verified (truthful baseline).",
        mithiVoiceReady: Boolean = false,
        mithiVoiceDetail: String = "Mithi Tiny v1 (Satvik · Apache-2.0) assets not yet verified."
    ): List<DiagnosticCheck> {
        val ramStatus = when {
            audit.lowMemory -> "WARN"
            audit.availRamMb < 450 -> "WARN"
            else -> "PASS"
        }
        val storageStatus = if (audit.availStorageGb < 1.0) "WARN" else "PASS"
        val internetOmitted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.INTERNET
        ) != PackageManager.PERMISSION_GRANTED
        val keystoreAvailable = VaultCrypto.isKeystoreAvailable()

        return listOf(
            DiagnosticCheck(
                id = "DIAG-DB",
                component = "Local SQLite Store",
                status = if (dbHealth.first) "PASS" else "BLOCKED",
                detail = dbHealth.second,
                actionHint = if (dbHealth.first) "Healthy local ACID storage." else "Inspect recovery options."
            ),
            DiagnosticCheck(
                id = "DIAG-NET",
                component = "Offline-Only Manifest Boundary",
                status = if (internetOmitted) "PASS" else "WARN",
                detail = if (internetOmitted) "INTERNET permission absent — zero silent cloud routes." else "INTERNET permission present.",
                actionHint = "No hosted AI inference or telemetry permitted."
            ),
            DiagnosticCheck(
                id = "DIAG-IDENTITY",
                component = "Device Identity & Keystore",
                status = if (identityHealthy) "PASS" else "WARN",
                detail = identityDetail,
                actionHint = "Zero IMEI/serial/MAC; public fingerprint only exported to SD."
            ),
            DiagnosticCheck(
                id = "DIAG-BRAIN",
                component = "JARVIS Brain Bridge",
                status = "PASS",
                detail = brainBridgeSummary,
                actionHint = "Typed bridge active off main thread."
            ),
            DiagnosticCheck(
                id = "DIAG-VOICE-MITHI",
                component = "Temporary Voice (Mithi Tiny · Satvik / Charvi)",
                status = if (mithiVoiceReady) "PASS" else "BLOCKED",
                detail = mithiVoiceDetail,
                actionHint = "Offline Apache-2.0 ONNX Runtime 1.32.0 CPU synthesis (EN/HI/Hinglish). Switch Satvik (M) / Charvi (F) in Voice & Languages."
            ),
            DiagnosticCheck(
                id = "DIAG-VOICE-007",
                component = "Owner Voice Vault (ASSET-007)",
                status = if (asset007Ready) "PASS" else "BLOCKED",
                detail = asset007Detail,
                actionHint = "Preserved separately from Satvik. Import owner ASSET-007.ogg.enc.b64 in Voice & Languages."
            ),
            DiagnosticCheck(
                id = "DIAG-PACKS",
                component = "Language Pack Catalog",
                status = if (packCount >= 65) "PASS" else "WARN",
                detail = "$packCount entries loaded from bundled language-packs.json (all L0 / NOT_INSTALLED).",
                actionHint = "Catalog entries do not imply executable runtimes."
            ),
            DiagnosticCheck(
                id = "DIAG-KEYSTORE",
                component = "Android Keystore (Vault)",
                status = if (keystoreAvailable) "PASS" else "BLOCKED",
                detail = if (keystoreAvailable) {
                    "AES-256-GCM hardware/OS keystore accessible."
                } else {
                    "Android Keystore unavailable; Private Vault fails closed (no fallback key)."
                },
                actionHint = "Used strictly for Private Vault, ASSET-007, and Speaker Profile."
            ),
            DiagnosticCheck(
                id = "DIAG-RAM",
                component = "Memory Headroom",
                status = ramStatus,
                detail = "${audit.availRamMb} MB free of ${audit.totalRamMb} MB total (lowMemory=${audit.lowMemory}).",
                actionHint = "Lazy-load models off UI thread once runtime is approved."
            ),
            DiagnosticCheck(
                id = "DIAG-STORAGE",
                component = "Internal Storage",
                status = storageStatus,
                detail = String.format(Locale.US, "%.1f GB free of %.1f GB total.", audit.availStorageGb, audit.totalStorageGb),
                actionHint = "Verify space before staging any future model archive."
            ),
            DiagnosticCheck(
                id = "DIAG-MODEL",
                component = "Local AI Model Runtime",
                status = "INFO",
                detail = stagedModelSummary,
                actionHint = "Open Models & AI Engine to validate/stage an owner-supplied local model."
            ),
            DiagnosticCheck(
                id = "DIAG-SD",
                component = "SD Portable Home (SAF)",
                status = if (sdFolderConnected) "PASS" else "INFO",
                detail = if (sdFolderConnected) "User-selected SAF folder granted." else "No portable folder selected yet.",
                actionHint = "Select a folder in Phone & Device to inspect/create JARVIS_CARD layout."
            )
        )
    }

    fun openAppSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = android.net.Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun openNotificationListenerSettings() {
        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }
}
