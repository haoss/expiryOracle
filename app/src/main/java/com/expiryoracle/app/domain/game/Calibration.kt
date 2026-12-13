package com.expiryoracle.app.domain.game

import kotlin.math.max
import kotlin.math.min

/**
 * The calibration ritual: taps warm the "quantum sensor", idle time cools it.
 * Purely decorative: it never touches the scan seed or the result.
 */
data class CalibrationGauge(val heat: Float = 0f) {

    val isComplete: Boolean get() = heat >= 1f - EPSILON

    /** Whole percent for display, 0..100. */
    val percent: Int get() = Math.round(heat * 100).coerceIn(0, 100)

    /** 0 cold, 1 waking up, 2 almost warm, 3 ready. */
    val stage: Int
        get() = when {
            isComplete -> 3
            heat >= 0.6f - EPSILON -> 2
            heat >= 0.3f - EPSILON -> 1
            else -> 0
        }

    fun tap(): CalibrationGauge = if (isComplete) this else copy(heat = (heat + TAP_HEAT).let { if (it >= 1f - EPSILON) 1f else min(1f, it) })

    /** Cooling while nobody taps; a finished sensor stays warm. */
    fun cool(seconds: Float): CalibrationGauge =
        if (isComplete || seconds <= 0f) this else copy(heat = max(0f, heat - COOLING_PER_SECOND * seconds))

    companion object {
        const val TAP_HEAT = 0.1f
        const val COOLING_PER_SECOND = 0.05f
        private const val EPSILON = 0.0001f
    }
}
