package com.karelisio.mijote.platform

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log

/**
 * The end-of-timer alarm: the system's default alarm sound on the alarm stream (heard in silent
 * mode, at the alarm volume), looping, and a strong repeating vibration.
 */
class AlarmRinger(private val context: Context) {
    private var player: MediaPlayer? = null
    private var vibrating = false

    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= 31) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            context.getSystemService(Vibrator::class.java)
        }
    }

    fun start(vibrate: Boolean) {
        if (player == null) player = play()
        if (vibrate && !vibrating) vibrating = vibrate()
    }

    fun stop() {
        player?.let {
            try {
                it.stop()
            } catch (_: IllegalStateException) {
                // Not started.
            }
            it.release()
        }
        player = null
        if (vibrating) vibrator?.cancel()
        vibrating = false
    }

    private fun play(): MediaPlayer? {
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        // Default alarm sound; the ringtone, then the notification sound when there is none.
        val sounds = listOf(RingtoneManager.TYPE_ALARM, RingtoneManager.TYPE_RINGTONE, RingtoneManager.TYPE_NOTIFICATION)
        for (type in sounds) {
            val uri = RingtoneManager.getActualDefaultRingtoneUri(context, type) ?: continue
            val mp = MediaPlayer()
            try {
                mp.setAudioAttributes(attributes)
                mp.setDataSource(context, uri)
                mp.isLooping = true
                mp.prepare()
                mp.start()
                return mp
            } catch (e: Exception) {
                Log.w(TAG, "alarm sound $uri not played", e)
                mp.release()
            }
        }
        return null
    }

    @Suppress("DEPRECATION")
    private fun vibrate(): Boolean {
        val v = vibrator?.takeIf { it.hasVibrator() } ?: return false
        val pattern = longArrayOf(0, 900, 500, 900, 500, 900, 1400)
        when {
            Build.VERSION.SDK_INT >= 33 ->
                v.vibrate(VibrationEffect.createWaveform(pattern, 0), VibrationAttributes.createForUsage(VibrationAttributes.USAGE_ALARM))
            Build.VERSION.SDK_INT >= 26 -> v.vibrate(
                VibrationEffect.createWaveform(pattern, 0),
                AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build(),
            )
            else -> v.vibrate(pattern, 0)
        }
        return true
    }

    private companion object {
        const val TAG = "Mijote"
    }
}
