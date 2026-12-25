package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

/**
 * Local opt-in Notification Bridge.
 * Honors POST_NOTIFICATIONS (API 33+) and Quiet Hours; falls back safely to in-app alerts.
 */
class NotificationBridge(private val context: Context) {

    fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val existing = nm.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "JARVIS Local Status & Tasks",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Offline notifications for completed tasks, SD archive commits, and thermal safety."
                }
                nm.createNotificationChannel(channel)
            }
        }
    }

    fun canPostOsNotifications(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    fun postLocalAlertIfPermitted(
        notificationId: Int,
        title: String,
        body: String,
        quietHoursEnabled: Boolean
    ): Boolean {
        if (quietHoursEnabled || !canPostOsNotifications()) return false
        ensureChannel()
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_notify_sync_noanim)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        return runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
            true
        }.getOrDefault(false)
    }

    companion object {
        const val CHANNEL_ID = "jarvis_local_alerts_v1"
    }
}
