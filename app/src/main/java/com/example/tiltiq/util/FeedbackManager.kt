package com.example.tiltiq.util

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.tiltiq.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Plays the round's sound effects (bundled in res/raw, sourced from the project's /sounds
 * folder) and haptic pulses. All playback honours the "Game Sounds" / "Haptic Feedback"
 * switches on the settings screen.
 */
@Singleton
class FeedbackManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val correctId = soundPool.load(context, R.raw.sfx_correct, 1)
    private val wrongId = soundPool.load(context, R.raw.sfx_wrong, 1)
    private val skipId = soundPool.load(context, R.raw.sfx_skip, 1)
    private val nearHitId = soundPool.load(context, R.raw.sfx_near_hit, 1)
    private val streakId = soundPool.load(context, R.raw.sfx_streak, 1)
    private val tickId = soundPool.load(context, R.raw.sfx_tick, 1)
    private val buzzerId = soundPool.load(context, R.raw.sfx_buzzer, 1)
    private val fanfareId = soundPool.load(context, R.raw.sfx_fanfare, 1)

    private var tickStreamId: Int? = null

    private val vibrator: Vibrator by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
    }

    fun playCorrect(soundEnabled: Boolean, hapticEnabled: Boolean) {
        if (soundEnabled) soundPool.play(correctId, 1f, 1f, 1, 0, 1f)
        if (hapticEnabled) vibratePulse(60L)
    }

    fun playWrong(soundEnabled: Boolean, hapticEnabled: Boolean) {
        if (soundEnabled) soundPool.play(wrongId, 1f, 1f, 1, 0, 1f)
        if (hapticEnabled) vibratePulse(longOrDoublePulse = true)
    }

    fun playSkip(soundEnabled: Boolean, hapticEnabled: Boolean) {
        if (soundEnabled) soundPool.play(skipId, 1f, 1f, 1, 0, 1f)
        if (hapticEnabled) vibratePulse(30L)
    }

    fun playNearHit(soundEnabled: Boolean, hapticEnabled: Boolean) {
        if (soundEnabled) soundPool.play(nearHitId, 1f, 1f, 1, 0, 1f)
        if (hapticEnabled) vibratePulse(40L)
    }

    fun playStreakMilestone(soundEnabled: Boolean) {
        if (soundEnabled) soundPool.play(streakId, 1f, 1f, 1, 0, 1f)
    }

    /** Starts the tension tick track once; call [stopTick] when the round ends or is left early. */
    fun playTickTension(soundEnabled: Boolean) {
        if (!soundEnabled) return
        tickStreamId = soundPool.play(tickId, 0.8f, 0.8f, 0, 0, 1f)
    }

    fun stopTick() {
        tickStreamId?.let { soundPool.stop(it) }
        tickStreamId = null
    }

    fun playRoundEnd(soundEnabled: Boolean, hapticEnabled: Boolean) {
        stopTick()
        if (soundEnabled) soundPool.play(buzzerId, 1f, 1f, 1, 0, 1f)
        if (hapticEnabled) vibratePulse(200L)
    }

    fun playWinnerFanfare(soundEnabled: Boolean) {
        if (soundEnabled) soundPool.play(fanfareId, 1f, 1f, 1, 0, 1f)
    }

    fun release() {
        stopTick()
        soundPool.release()
    }

    private fun vibratePulse(durationMs: Long = 0L, longOrDoublePulse: Boolean = false) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val effect = if (longOrDoublePulse) {
                VibrationEffect.createWaveform(longArrayOf(0, 60, 60, 60), -1)
            } else {
                VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
            }
            vibrator.vibrate(effect)
        } else {
            @Suppress("DEPRECATION")
            if (longOrDoublePulse) vibrator.vibrate(longArrayOf(0, 60, 60, 60), -1) else vibrator.vibrate(durationMs)
        }
    }
}
