package com.expiryoracle.app.domain.analysis

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ImageQualityAnalyzerTest {

    @Test
    fun darkFrameIsRejectedAsUnstableSignal() {
        val grid = FloatArray(32 * 32) { 0.02f }
        val result = ImageQualityAnalyzer.analyzeLumaGrid(
            luma = grid,
            gridWidth = 32,
            gridHeight = 32,
            fullFrameWidth = 1080,
            fullFrameHeight = 1920,
            circleCenterXNorm = 0.5f,
            circleCenterYNorm = 0.5f,
            circleRadiusNorm = 0.25f,
            circleDiameterCu = 40
        )
        assertEquals(FrameValidationResult.UnstableSignal, result)
    }

    @Test
    fun uniformBlurryFrameIsRejectedAsUnstableSignal() {
        val grid = FloatArray(32 * 32) { 0.5f }
        val result = ImageQualityAnalyzer.analyzeLumaGrid(
            luma = grid,
            gridWidth = 32,
            gridHeight = 32,
            fullFrameWidth = 1080,
            fullFrameHeight = 1920,
            circleCenterXNorm = 0.5f,
            circleCenterYNorm = 0.5f,
            circleRadiusNorm = 0.25f,
            circleDiameterCu = 40
        )
        assertEquals(FrameValidationResult.UnstableSignal, result)
    }

    @Test
    fun wellLitTexturedFrameIsAcceptedWithBoundedMetrics() {
        val w = 32
        val h = 32
        val grid = FloatArray(w * h) { idx ->
            val x = idx % w
            val y = idx / w
            if ((x + y) % 2 == 0) 0.7f else 0.35f
        }
        val result = ImageQualityAnalyzer.analyzeLumaGrid(
            luma = grid,
            gridWidth = w,
            gridHeight = h,
            fullFrameWidth = 1280,
            fullFrameHeight = 960,
            circleCenterXNorm = 0.5f,
            circleCenterYNorm = 0.5f,
            circleRadiusNorm = 0.25f,
            circleDiameterCu = 52
        )
        assertTrue(result is FrameValidationResult.Valid)
        val metrics = (result as FrameValidationResult.Valid).metrics
        assertEquals(52, metrics.circleDiameterCu)
        assertTrue(metrics.meanBrightness in 0.4f..0.65f)
        assertTrue(metrics.qualityIndex in 1..100)
    }
}
