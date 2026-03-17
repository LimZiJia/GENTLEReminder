package com.example.gentlereminder.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.example.gentlereminder.ui.Reminder
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

interface AlarmScheduler {
    fun schedule(reminder: Reminder)
    fun cancel(reminder: Reminder)
}

class AndroidAlarmScheduler(
    private val context: Context
) : AlarmScheduler {

    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    override fun schedule(reminder: Reminder) {
        // Parse the strings from your Reminder object
        val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm", Locale.getDefault())
        val dateTimeString = "${reminder.day} ${reminder.time}"

        try {
            val dateTime = LocalDateTime.parse(dateTimeString, formatter)
            val now = LocalDateTime.now()

            // Don't schedule past events, unless maybe they are very recent?
            // For now sticking to future only.
            if(dateTime.isBefore(now)) {
                Log.w("AlarmScheduler", "Skipping past reminder: ${reminder.name} at $dateTimeString")
                return
            }

            val broadcastIntent = Intent(context, ReminderReceiver::class.java).apply {
                putExtra("EXTRA_REMINDER_ID", reminder.id)
                putExtra("EXTRA_REMINDER_NAME", reminder.name)
                putExtra("EXTRA_REMINDER_DESC", reminder.description)
                putExtra("EXTRA_REMINDER_MODE", reminder.mode.name)
            }

            // Determine flags: We need MUTABLE so that FLAG_UPDATE_CURRENT can actually update
            // the extras (title, desc) if they changed during an edit.
            val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
            } else {
                PendingIntent.FLAG_UPDATE_CURRENT
            }

            val pendingIntent = PendingIntent.getBroadcast(
                context,
                reminder.id,
                broadcastIntent,
                flags
            )

            // Use setExactAndAllowWhileIdle for alarm-clock precision even in Doze mode
            val triggerTime = dateTime.atZone(ZoneId.systemDefault()).toEpochSecond() * 1000

            Log.d("AlarmScheduler", "Scheduling alarm for: ${reminder.name} at $dateTime ($triggerTime ms)")
            Log.e("AlarmScheduler", "SCHEDULING ALARM: ${reminder.name} at $dateTime")

            // Use setAlarmClock for maximum reliability on Chinese ROMs (Oppo/OnePlus)
            // ensuring it fires exactly at the top of the minute.
            val alarmClockInfo = AlarmManager.AlarmClockInfo(triggerTime, pendingIntent)
            alarmManager.setAlarmClock(alarmClockInfo, pendingIntent)
            Log.e("AlarmScheduler", "ALARM_SCHEDULING_SUCCESS (AlarmClock)")
        } catch (e: SecurityException) {
            e.printStackTrace()
            Log.e("AlarmScheduler", "SecurityException (Permission denied): ${e.message}")
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e("AlarmScheduler", "Error scheduling alarm: ${e.message}")
        }
    }

    override fun cancel(reminder: Reminder) {
        Log.d("AlarmScheduler", "Canceling alarm for: ${reminder.name}")
        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminder.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
}
