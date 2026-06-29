package com.example.instisilent

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import androidx.core.app.NotificationCompat

class SilentModeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val course = intent.getStringExtra("COURSE_NAME") ?: "Class"
        val venue = intent.getStringExtra("VENUE") ?: "Insti"
        val shouldSilent = intent.getBooleanExtra("SHOULD_SILENT", true)

        // The check was removed because your app already targets API 26+
        val channel = NotificationChannel(
            "SILENT_CH",
            "Class Alarms",
            NotificationManager.IMPORTANCE_HIGH
        )
        notificationManager.createNotificationChannel(channel)

        if (shouldSilent) {
            // Enter Silent Mode
            audioManager.ringerMode = AudioManager.RINGER_MODE_SILENT

            val builder = NotificationCompat.Builder(context, "SILENT_CH")
                .setSmallIcon(android.R.drawable.ic_lock_silent_mode)
                .setContentTitle("InstiSilent: $course")
                .setContentText("Phone silenced at $venue")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setOngoing(true) // Keeps it visible during class

            notificationManager.notify(1, builder.build())
        } else {
            // Exit Silent Mode (Return to Normal)
            audioManager.ringerMode = AudioManager.RINGER_MODE_NORMAL
            notificationManager.cancel(1) // Remove the notification
        }
    }
}