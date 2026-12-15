package com.example.audio

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class TapticStyle(val label: String, val durationMs: Long, val amplitude: Int) {
    LIGHT_TICK("Tick", 8L, 70),
    SOFT_SNAP("Snap", 14L, 125),
    ISLAND_POP("Island Pop", 28L, 210),
    TRACK_SLIDE("Track Slide", 18L, 165),
    HEAVY_THUD("Heavy", 34L, 245)
}

data class HapticPulseEvent(
    val id: Long,
    val style: TapticStyle
)

/**
 * Simulates iPhone 17 Pro Max Taptic Engine tactile responses using Android VibrationEffect
 * waveforms, View haptic constants, and an observable visual micro-pulse stream for UI feedback.
 */
class TapticFeedbackManager(context: Context) {

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    var isEnabled: Boolean = true

    private val _lastPulse = MutableStateFlow<HapticPulseEvent?>(null)
    val lastPulse: StateFlow<HapticPulseEvent?> = _lastPulse.asStateFlow()

    fun trigger(style: TapticStyle, view: View? = null) {
        if (!isEnabled) return

        _lastPulse.value = HapticPulseEvent(System.nanoTime(), style)

        view?.let {
            val constant = when (style) {
                TapticStyle.LIGHT_TICK -> HapticFeedbackConstants.CLOCK_TICK
                TapticStyle.SOFT_SNAP -> HapticFeedbackConstants.KEYBOARD_TAP
                TapticStyle.ISLAND_POP -> HapticFeedbackConstants.LONG_PRESS
                TapticStyle.TRACK_SLIDE -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    HapticFeedbackConstants.GESTURE_START
                } else {
                    HapticFeedbackConstants.VIRTUAL_KEY
                }
                TapticStyle.HEAVY_THUD -> HapticFeedbackConstants.CONTEXT_CLICK
            }
            it.performHapticFeedback(constant)
        }

        val vib = vibrator ?: return
        if (!vib.hasVibrator()) return

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val effect = when (style) {
                    TapticStyle.LIGHT_TICK -> VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK)
                    TapticStyle.SOFT_SNAP -> VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK)
                    TapticStyle.ISLAND_POP -> VibrationEffect.createWaveform(
                        longArrayOf(0, 14, 18, 22),
                        intArrayOf(0, 150, 0, 235),
                        -1
                    )
                    TapticStyle.TRACK_SLIDE -> VibrationEffect.createWaveform(
                        longArrayOf(0, 12, 12, 14),
                        intArrayOf(0, 120, 0, 180),
                        -1
                    )
                    TapticStyle.HEAVY_THUD -> VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK)
                }
                vib.vibrate(effect)
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(VibrationEffect.createOneShot(style.durationMs, style.amplitude))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(style.durationMs)
            }
        } catch (_: SecurityException) {
            // Safely ignore if OEM restricts vibration in silent/battery-saver mode
        }
    }
}
