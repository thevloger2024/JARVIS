package com.example.platform

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.AlarmClock
import android.provider.MediaStore
import android.provider.Settings
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/**
 * Typed, user-initiated local Android OS handoffs for JARVIS.
 *
 * Keeps the APK strictly offline (zero `INTERNET` or `ACCESS_NETWORK_STATE`
 * permission) and zero silent background camera/mic access by delegating web
 * search, camera, timers/alarms, and settings to the owner's chosen Android apps.
 */
sealed class DeviceActionRequest {
    data class OpenCamera(val videoMode: Boolean = false) : DeviceActionRequest()
    data class WebSearch(val query: String) : DeviceActionRequest()
    data class SetTimer(val seconds: Int, val label: String = "JARVIS Timer") : DeviceActionRequest()
    data class SetAlarm(val hour: Int, val minute: Int, val label: String = "JARVIS Alarm") : DeviceActionRequest()
    data class OpenSettings(val section: SettingsSection) : DeviceActionRequest()
}

enum class SettingsSection(val label: String, val action: String) {
    WIFI("Wi-Fi Settings", Settings.ACTION_WIFI_SETTINGS),
    BLUETOOTH("Bluetooth Settings", Settings.ACTION_BLUETOOTH_SETTINGS),
    BATTERY("Battery Settings", Settings.ACTION_BATTERY_SAVER_SETTINGS),
    DISPLAY("Display Settings", Settings.ACTION_DISPLAY_SETTINGS),
    GENERAL("System Settings", Settings.ACTION_SETTINGS)
}

data class DeviceActionResult(
    val launched: Boolean,
    val message: String,
    val intentAction: String
)

object DeviceActionDispatcher {

    fun buildIntent(request: DeviceActionRequest): Intent = when (request) {
        is DeviceActionRequest.OpenCamera -> Intent(
            if (request.videoMode) MediaStore.ACTION_VIDEO_CAPTURE else MediaStore.ACTION_IMAGE_CAPTURE
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        is DeviceActionRequest.WebSearch -> {
            val encoded = URLEncoder.encode(request.query.trim(), StandardCharsets.UTF_8.name())
            Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=$encoded")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        is DeviceActionRequest.SetTimer -> Intent(AlarmClock.ACTION_SET_TIMER).apply {
            putExtra(AlarmClock.EXTRA_LENGTH, request.seconds.coerceIn(1, 86_400))
            putExtra(AlarmClock.EXTRA_MESSAGE, request.label.take(64))
            putExtra(AlarmClock.EXTRA_SKIP_UI, false)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        is DeviceActionRequest.SetAlarm -> Intent(AlarmClock.ACTION_SET_ALARM).apply {
            putExtra(AlarmClock.EXTRA_HOUR, request.hour.coerceIn(0, 23))
            putExtra(AlarmClock.EXTRA_MINUTES, request.minute.coerceIn(0, 59))
            putExtra(AlarmClock.EXTRA_MESSAGE, request.label.take(64))
            putExtra(AlarmClock.EXTRA_SKIP_UI, false)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        is DeviceActionRequest.OpenSettings -> Intent(request.section.action).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun launch(context: Context, request: DeviceActionRequest): DeviceActionResult {
        val intent = buildIntent(request)
        val label = when (request) {
            is DeviceActionRequest.OpenCamera -> if (request.videoMode) "video camera" else "camera"
            is DeviceActionRequest.WebSearch -> "browser search for \"${request.query.take(60)}\""
            is DeviceActionRequest.SetTimer -> "timer (${request.seconds}s)"
            is DeviceActionRequest.SetAlarm -> "alarm (${"%02d:%02d".format(request.hour, request.minute)})"
            is DeviceActionRequest.OpenSettings -> request.section.label
        }
        return runCatching {
            val resolved = intent.resolveActivity(context.packageManager)
            if (resolved == null) {
                DeviceActionResult(
                    launched = false,
                    message = "No Android app available on this device to handle $label.",
                    intentAction = intent.action ?: ""
                )
            } else {
                context.startActivity(intent)
                DeviceActionResult(
                    launched = true,
                    message = "Opened $label via Android OS handoff (zero extra JARVIS permissions).",
                    intentAction = intent.action ?: ""
                )
            }
        }.getOrElse { err ->
            DeviceActionResult(
                launched = false,
                message = "Could not launch $label: ${err.message ?: err::class.java.simpleName}",
                intentAction = intent.action ?: ""
            )
        }
    }
}
