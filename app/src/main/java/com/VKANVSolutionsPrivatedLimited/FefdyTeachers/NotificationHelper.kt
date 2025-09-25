package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.graphics.Color
import android.os.Build

object NotificationHelper {


    // Notification channel constants
    private const val CHANNEL_ID = "general_channel"
    private const val CHANNEL_NAME = "General Notifications"
    private const val CHANNEL_DESCRIPTION = "Receive general notifications for updates and alerts"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = CHANNEL_DESCRIPTION
                enableLights(true)
                lightColor = Color.RED
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC // Adjust lock screen visibility
                setSound(null, null) // Disable sound (optional)
                enableVibration(true) // Enable vibration (optional)
                vibrationPattern = longArrayOf(100, 200, 300) // Customize vibration pattern (optional)
                setShowBadge(true) // Show badge on the app icon (optional)
            }


            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }


}
