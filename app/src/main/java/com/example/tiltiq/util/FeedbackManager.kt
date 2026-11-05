package com.example.tiltiq.util

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Plays short confirmation tones and haptic pulses for round events. There are no bundled
 * sound-effect assets in this build, so audio feedback uses the system ToneGenerator instead
 * of custom mp3s; this still honours the "Game Sounds" / "Haptic Feedback" switches on the
 * settings screen.
 */
@Singleton
class FeedbackManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val toneGenerator by lazy {
        runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 80) }.getOrNull()
    }

    private val vibrator: Vibrator by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
    }

    fun playCorrect(soundEnabled: Boolean, hapticEnabled: Boolean) {
        if (soundEnabled) toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP2, 120)
        if (hapticEnabled) vibratePulse(60L)
    }

    fun playSkip(soundEnabled: Boolean, hapticEnabled: Boolean) {
        if (soundEnabled) toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 80)
        if (hapticEnabled) vibratePulse(30L)
    }

    fun playRoundEnd(soundEnabled: Boolean, hapticEnabled: Boolean) {
        if (soundEnabled) toneGenerator?.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 400)
        if (hapticEnabled) vibratePulse(200L)
    }

    private fun vibratePulse(durationMs: Long) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(durationMs)
        }
    }
}
