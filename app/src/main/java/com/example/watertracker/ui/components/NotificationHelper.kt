package com.example.watertracker.ui.components

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.watertracker.R

object NotificationHelper {

    private const val GROUP_KEY = "water_tracker_group"
    private const val CHANNEL_ID = "water_tracker_v3"

    fun showWaterAddedNotification(
        context: Context,
        amount: Int
    ) {
        createNotificationChannel(context)

        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val notificationId = System.currentTimeMillis().toInt()

        val notification = NotificationCompat.Builder(
            context,
            CHANNEL_ID
        )
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("WaterTracker 💧")
            .setContentText("Dodano $amount ml wody!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setGroup(GROUP_KEY)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat
            .from(context)
            .notify(notificationId, notification)

        val summaryNotification = NotificationCompat.Builder(
            context,
            CHANNEL_ID
        )
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("WaterTracker 💧")
            .setContentText("Zarejestrowano spożycie wody")
            .setGroup(GROUP_KEY)
            .setGroupSummary(true)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat
            .from(context)
            .notify(9999, summaryNotification)
    }

    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                CHANNEL_ID,
                "Spożycie wody",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Powiadomienia o dodaniu wody"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 250, 100, 250)


                lockscreenVisibility = Notification.VISIBILITY_PUBLIC

            }

            val manager = context.getSystemService(
                Context.NOTIFICATION_SERVICE
            ) as NotificationManager

            manager.createNotificationChannel(channel)
        }
    }
}