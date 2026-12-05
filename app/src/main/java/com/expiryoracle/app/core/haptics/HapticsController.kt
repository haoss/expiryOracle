package com.expiryoracle.app.core.haptics

import android.content.Context
import android.os.Build
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View

interface HapticsAvailability {
    val hasVibrator: Boolean
}

/**
 * Lightweight tactile feedback helper using standard Android View haptic APIs.
 * Does not require android.permission.VIBRATE and produces no sound.
 */
class HapticsController(context: Context) : HapticsAvailability {

    override val hasVibrator: Boolean = resolveHasVibrator(context)

    fun performStepTick(view: View, enabled: Boolean) {
        if (!enabled || !hasVibrator) return
        val constant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            HapticFeedbackConstants.TEXT_HANDLE_MOVE
        } else {
            HapticFeedbackConstants.CLOCK_TICK
        }
        view.performHapticFeedback(constant)
    }

    fun performShutterPulse(view: View, enabled: Boolean) {
        if (!enabled || !hasVibrator) return
        view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
    }

    fun performCompletionPulse(view: View, enabled: Boolean) {
        if (!enabled || !hasVibrator) return
        val constant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.CONFIRM
        } else {
            HapticFeedbackConstants.LONG_PRESS
        }
        view.performHapticFeedback(constant)
    }

    private fun resolveHasVibrator(context: Context): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator?.hasVibrator() == true
            } else {
                @Suppress("DEPRECATION")
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                vibrator?.hasVibrator() == true
            }
        } catch (_: SecurityException) {
            false
        }
    }
}
