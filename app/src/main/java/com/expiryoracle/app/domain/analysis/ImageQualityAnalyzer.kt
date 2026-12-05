package com.expiryoracle.app.domain.analysis

import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Purely technical, non-biomedical metrics computed locally from frame luma samples.
 * Never infers anatomy, health, age, or gender.
 */
data class FrameMetrics(
    val frameWidth: Int,
    val frameHeight: Int,
    val circleDiameterCu: Int,
    val circleAreaRatio: Float,
    val meanBrightness: Float,
    val contrast: Float,
    val sharpness: Float,
    val qualityIndex: Int
)

sealed interface FrameValidationResult {
    data class Valid(val metrics: FrameMetrics) : FrameValidationResult
    data object UnstableSignal : FrameValidationResult
}

/**
 * Evaluates technical signal stability (brightness, contrast, Laplacian sharpness)
 * on a downscaled luma grid inside and around the target circle.
 */
object ImageQualityAnalyzer {

    const val MIN_BRIGHTNESS = 0.08f
    const val MIN_SHARPNESS = 0.0012f

    fun analyzeLumaGrid(
        luma: FloatArray,
        gridWidth: Int,
        gridHeight: Int,
        fullFrameWidth: Int,
        fullFrameHeight: Int,
        circleCenterXNorm: Float,
        circleCenterYNorm: Float,
        circleRadiusNorm: Float,
        circleDiameterCu: Int
    ): FrameValidationResult {
        if (gridWidth < 3 || gridHeight < 3 || luma.size < gridWidth * gridHeight) {
            return FrameValidationResult.UnstableSignal
        }

        val cx = circleCenterXNorm * gridWidth
        val cy = circleCenterYNorm * gridHeight
        val r = max(2f, circleRadiusNorm * min(gridWidth, gridHeight))
        val rSq = r * r

        var sum = 0.0
        var sumSq = 0.0
        var count = 0

        var lapSumSq = 0.0
        var lapCount = 0

        for (y in 0 until gridHeight) {
            for (x in 0 until gridWidth) {
                val dx = x - cx
                val dy = y - cy
                if (dx * dx + dy * dy <= rSq) {
                    val v = luma[y * gridWidth + x].toDouble()
                    sum += v
                    sumSq += v * v
                    count++

                    if (x in 1 until (gridWidth - 1) && y in 1 until (gridHeight - 1)) {
                        val idx = y * gridWidth + x
                        val lap = (4.0 * luma[idx] -
                            luma[idx - 1] -
                            luma[idx + 1] -
                            luma[idx - gridWidth] -
                            luma[idx + gridWidth])
                        lapSumSq += lap * lap
                        lapCount++
                    }
                }
            }
        }

        if (count == 0) {
            return FrameValidationResult.UnstableSignal
        }

        val mean = (sum / count).toFloat()
        val variance = max(0.0, (sumSq / count) - (mean * mean))
        val contrast = sqrt(variance).toFloat()
        val sharpness = if (lapCount > 0) (lapSumSq / lapCount).toFloat() else 0f

        if (mean < MIN_BRIGHTNESS || sharpness < MIN_SHARPNESS) {
            return FrameValidationResult.UnstableSignal
        }

        val areaRatio = (Math.PI * rSq / (gridWidth * gridHeight).toDouble())
            .toFloat()
            .coerceIn(0.01f, 1f)

        val brightnessScore = (1f - kotlin.math.abs(mean - 0.5f) * 1.4f).coerceIn(0f, 1f)
        val sharpnessScore = (sharpness / 0.02f).coerceIn(0f, 1f)
        val contrastScore = (contrast / 0.25f).coerceIn(0f, 1f)
        val qualityIndex = ((brightnessScore * 0.35f + sharpnessScore * 0.4f + contrastScore * 0.25f) * 100f)
            .toInt()
            .coerceIn(1, 100)

        return FrameValidationResult.Valid(
            FrameMetrics(
                frameWidth = fullFrameWidth,
                frameHeight = fullFrameHeight,
                circleDiameterCu = circleDiameterCu,
                circleAreaRatio = areaRatio,
                meanBrightness = mean,
                contrast = contrast,
                sharpness = sharpness,
                qualityIndex = qualityIndex
            )
        )
    }
}
