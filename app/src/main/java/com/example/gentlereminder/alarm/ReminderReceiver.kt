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
import androidx.core.app.NotificationCompat
import com.example.gentlereminder.R
import com.example.gentlereminder.ReminderActivity

class ReminderReceiver : BroadcastReceiver() {

    @SuppressLint("MissingPermission")
    override fun onReceive(context: Context, intent: Intent) {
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
        val channelId = "alarm_channel"

        // Create Channel (Required for O+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Alarm Reminders",
                NotificationManager.IMPORTANCE_HIGH // Crucial for Full Screen Intent
            ).apply {
                description = "Channel for Gentle Reminder Alarms"
                setSound(
                    RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM),
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                enableVibration(true)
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
            .setAutoCancel(true)
            .setFullScreenIntent(fullScreenPendingIntent, true) // This triggers the activity to open immediately
            .build()

        // Check permission if needed for Android 13+
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        ) {
            notificationManager.notify(id, notificationBuilder)
        }
    }
}
