package com.videomerger.tablet.app

import com.videomerger.tablet.R
import com.videomerger.tablet.localized

import android.content.Context
import android.os.Looper
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Handler
import android.os.VibrationEffect
import android.os.VibratorManager
import android.util.Log

internal object CompletionFeedback {
    private val handler = Handler(Looper.getMainLooper())
    private val soundToken = Any()
    private val vibrationToken = Any()

    @Synchronized
    private fun play(token: Any, count: Int, interval: Long, pulse: () -> Unit) {
        handler.removeCallbacksAndMessages(token)
        val delays = pulseDelays(count, interval)
        pulse()
        for (delay in delays.drop(1)) {
            handler.postDelayed({
                runCatching { pulse() }.onFailure { Log.w("CompletionFeedback", "Pulse failed", it) }
            }, token, delay)
        }
    }

    fun sound(context: Context, count: Int): String? = runCatching {
        val stream = AudioManager.STREAM_MUSIC
        val audio = context.getSystemService(AudioManager::class.java)
        if (audio.isStreamMute(stream) || audio.getStreamVolume(stream) == 0) {
            return localized(R.string.media_muted)
        }
        val tone = ToneGenerator(stream, 90)
        try {
            play(soundToken, count, 400L) {
                check(tone.startTone(ToneGenerator.TONE_PROP_BEEP))
            }
        } finally {
            handler.postDelayed({ tone.release() }, count.coerceIn(feedbackCounts) * 400L + 200L)
        }
        null
    }.getOrElse {
        Log.w("CompletionFeedback", "Sound playback failed", it)
        localized(R.string.sound_error)
    }

    fun vibrate(context: Context, count: Int): String? = runCatching {
        val vibrator = context.getSystemService(VibratorManager::class.java).defaultVibrator
        if (!vibrator.hasVibrator()) return localized(R.string.no_vibrator)
        val effect = VibrationEffect.createOneShot(300L, VibrationEffect.DEFAULT_AMPLITUDE)
        play(vibrationToken, count, 550L) { vibrator.vibrate(effect) }
        null
    }.getOrElse {
        Log.w("CompletionFeedback", "Vibration failed", it)
        localized(R.string.vibration_error)
    }
}
