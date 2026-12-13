package com.expiryoracle.app.domain.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CalibrationGaugeTest {

    private fun taps(count: Int): CalibrationGauge =
        (1..count).fold(CalibrationGauge()) { gauge, _ -> gauge.tap() }

    @Test
    fun tenTapsWarmTheSensor() {
        assertFalse(taps(9).isComplete)
        val warm = taps(10)
        assertTrue(warm.isComplete)
        assertEquals(100, warm.percent)
        assertEquals(3, warm.stage)
    }

    @Test
    fun heatNeverExceedsTheTop() {
        assertEquals(1f, taps(15).heat, 0f)
    }

    @Test
    fun idleSensorCoolsButNotBelowZero() {
        val gauge = taps(4).cool(2f)
        assertEquals(0.3f, gauge.heat, 0.001f)
        assertEquals(0f, gauge.cool(60f).heat, 0f)
    }

    @Test
    fun finishedSensorStaysWarm() {
        assertTrue(taps(10).cool(30f).isComplete)
    }

    @Test
    fun stagesFollowTheHeat() {
        assertEquals(0, taps(2).stage)
        assertEquals(1, taps(3).stage)
        assertEquals(2, taps(6).stage)
    }

    @Test
    fun steadyTappingFinishesWithinTenSeconds() {
        // Two taps per second with cooling between them.
        var gauge = CalibrationGauge()
        var seconds = 0f
        while (!gauge.isComplete && seconds < 30f) {
            gauge = gauge.tap().cool(0.5f)
            seconds += 0.5f
        }
        assertTrue("took $seconds s", seconds in 5f..10f)
    }
}
