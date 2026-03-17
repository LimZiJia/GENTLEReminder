package com.example.gentlereminder.alarm

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.gentlereminder.R
import com.example.gentlereminder.ReminderActivity

class ReminderReceiver : BroadcastReceiver() {

    @SuppressLint("MissingPermission")
    override fun onReceive(context: Context, intent: Intent) {
        Log.e("ReminderReceiver", "Alarm received!")

        val id = intent.getIntExtra("EXTRA_REMINDER_ID", 0)
        val name = intent.getStringExtra("EXTRA_REMINDER_NAME") ?: "Reminder"
        val desc = intent.getStringExtra("EXTRA_REMINDER_DESC") ?: ""
        val modeStr = intent.getStringExtra("EXTRA_REMINDER_MODE") ?: "NORMAL"

        // Prepare intent to launch the actual Alarm Screen (Activity)
        val fullScreenIntent = Intent(context, ReminderActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NO_USER_ACTION
            putExtra("EXTRA_REMINDER_ID", id)
            putExtra("EXTRA_REMINDER_NAME", name)
            putExtra("EXTRA_REMINDER_DESC", desc)
            putExtra("EXTRA_REMINDER_MODE", modeStr)
        }

        val fullScreenPendingIntent = PendingIntent.getActivity(
            context,
            id,
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        // Changed channel ID to apply new sound/vibration settings
        val channelId = "alarm_channel_v2"

        // Create Channel (Required for O+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Alarm Reminders",
                NotificationManager.IMPORTANCE_HIGH // Crucial for Full Screen Intent
            ).apply {
                description = "Channel for Gentle Reminder Alarms"
                val audioAttributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                setSound(
                    RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM),
                    audioAttributes
                )
                enableVibration(true)
                // Custom vibration pattern: Long vibration to be noticeable
                vibrationPattern = longArrayOf(0, 1000, 500, 1000)
            }
            notificationManager.createNotificationChannel(channel)
        }

        // Build Notification
        val notificationBuilder = NotificationCompat.Builder(context, channelId)
            // Use a default icon if you don't have a specific one handy yet
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(name)
            .setContentText(desc)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            // Use high priority vibration in the builder as well for older Android versions
            .setVibrate(longArrayOf(0, 1000, 500, 1000))
            .setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM))
            .setFullScreenIntent(fullScreenPendingIntent, true) // This triggers the activity to open immediately
            .build()

        // Try to start activity directly (works if app is in foreground)
        try {
            fullScreenIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_USER_ACTION or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            context.startActivity(fullScreenIntent)
        } catch (e: Exception) {
            Log.e("ReminderReceiver", "Could not start activity directly: ${e.message}")
        }

        // Check permission if needed for Android 13+
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        ) {
            notificationManager.notify(id, notificationBuilder)
            Log.e("ReminderReceiver", "Notification posted for ID: $id")
        } else {
            Log.e("ReminderReceiver", "Cannot post notification: POST_NOTIFICATIONS permission missing")
        }
    }
}
