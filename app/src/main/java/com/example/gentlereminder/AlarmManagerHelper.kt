package com.example.gentlereminder

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.gentlereminder.ui.ReminderMode

class AlarmManagerHelper(private val context: Context) {

    private var mediaPlayer: MediaPlayer? = null
    private val handler = Handler(Looper.getMainLooper())
    private var audioRunnable: Runnable? = null
    private val vibrator: Vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        vibratorManager.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }

    fun startAlarm(mode: ReminderMode) {
        stopAlarm() // Ensure no previous alarm is running

        when (mode) {
            ReminderMode.AGGRESSIVE -> playAggressive()
            ReminderMode.NORMAL -> playNormal()
            ReminderMode.GENTLE -> playGentle()
        }
    }

    fun stopAlarm() {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        mediaPlayer = null
        if (audioRunnable != null) {
            handler.removeCallbacks(audioRunnable!!)
            audioRunnable = null
        }
        vibrator.cancel()
    }

    private fun playAggressive() {
        // Sound: Custom blaring siren
        try {
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                val afd = context.resources.openRawResourceFd(R.raw.aggressive_alarm)
                if (afd != null) {
                    setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                    afd.close()
                    isLooping = true
                    prepare()
                    start()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Vibration: Aggressive, syncs with 0.5s flashes
        val pattern = longArrayOf(50, 250, 270)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, 1))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(pattern, 1)
        }
    }

    private fun playNormal() {
        // Sound: Default system alarm sound
        try {
            val uri = android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_ALARM)
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(context, uri)
                isLooping = true
                prepare()
                start()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            // Fallback to gentle if system alarm fails
            playGentle()
        }


        // Vibration: Standard pattern
        val pattern = longArrayOf(0, 1000, 1000)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, 0))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(pattern, 0)
        }
    }

    private fun playGentle() {
        // Sound: Friendly beep, manually looped to sync with vibration
        try {
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                val afd = context.resources.openRawResourceFd(R.raw.gentle_alarm)
                if (afd != null) {
                    setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                    afd.close()
                    isLooping = false // We handle looping manually
                    prepare()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Vibration: Short blip, long pause
        // Pattern: Delay 125ms, Vibrate 200ms, Pause 5811ms
        val pattern = longArrayOf(125, 200, 5811)
        val repeatIndex = 0 // Repeat from beginning to include the initial delay in loop

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, repeatIndex))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(pattern, repeatIndex)
        }

        // Calculate total cycle duration for audio loop
        // If repeatIndex is 0, cycle is sum of all elements
        // If repeatIndex is 1, cycle is sum of elements from index 1 onwards
        // (Note: Syncing exact repeatIndex logic with Handler is complex, assuming simple full loop here)
        val cycleDuration = pattern.sum()

        audioRunnable = object : Runnable {
            override fun run() {
                try {
                    if (mediaPlayer != null) {
                        // Reset to start and play
                        mediaPlayer?.seekTo(0)
                        mediaPlayer?.start()
                        // Schedule next play
                        handler.postDelayed(this, cycleDuration)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
        // Start the audio loop immediately (or after pattern[0] delay if strict sync needed, but typically start immediate)
        handler.post(audioRunnable!!)
    }
}
