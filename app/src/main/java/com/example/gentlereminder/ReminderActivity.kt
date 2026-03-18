package com.example.gentlereminder

import android.app.KeyguardManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.gentlereminder.ui.Reminder
import com.example.gentlereminder.ui.ReminderMode
import com.example.gentlereminder.ui.theme.GENTLEReminderTheme

class ReminderActivity : ComponentActivity() {

    private lateinit var alarmManagerHelper: AlarmManagerHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Wake the screen and dismiss keyguard
        turnScreenOnAndKeyguardOff()

        alarmManagerHelper = AlarmManagerHelper(this)

        // Extract data that was passed from the Receiver
        val id = intent.getIntExtra("EXTRA_REMINDER_ID", 0)
        val name = intent.getStringExtra("EXTRA_REMINDER_NAME") ?: ""
        val desc = intent.getStringExtra("EXTRA_REMINDER_DESC") ?: ""
        val modeStr = intent.getStringExtra("EXTRA_REMINDER_MODE") ?: "NORMAL"
        val mode = try { ReminderMode.valueOf(modeStr) } catch(e: Exception) { ReminderMode.NORMAL }

        // Start the alarm based on mode
        alarmManagerHelper.startAlarm(mode)

        // Reconstruct Reconstruct object (simplified)
        val reminder = Reminder(id, name, desc, "", "", mode)

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        setContent {
            GENTLEReminderTheme {
                ReminderScreen(
                    reminder = reminder,
                    onDismiss = {
                        // Stop the alarm sound and vibration
                        alarmManagerHelper.stopAlarm()

                        // Mark as dismissed from alarm perspective, but it remains as a Task in the app
                        notificationManager.cancel(id)

                        // Navigate to the main app to show the task
                        val mainIntent = Intent(this, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            putExtra("reminderId", id)
                        }
                        startActivity(mainIntent)
                        finish()
                    }
                )
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::alarmManagerHelper.isInitialized) {
            alarmManagerHelper.stopAlarm()
        }
    }

    override fun onStop() {
        super.onStop()
        if (::alarmManagerHelper.isInitialized) {
            alarmManagerHelper.stopAlarm()
        }
    }

    private fun turnScreenOnAndKeyguardOff() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_ALLOW_LOCK_WHILE_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }

        // Ensure Keyguard is dismissed if insecure
        val keyguardManager = getSystemService(KEYGUARD_SERVICE) as KeyguardManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            keyguardManager.requestDismissKeyguard(this, null)
        }
    }
}