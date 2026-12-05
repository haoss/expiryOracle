package com.expiryoracle.app.domain.scan

import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Interactive target circle state in normalized preview coordinates.
 * Normalized center [0f..1f] preserves relative position across orientation/size changes.
 * Diameter is expressed strictly in Conventional Units (CU / УЕ / УО), not physical units.
 */
data class CircleGeometry(
    val centerXNorm: Float = 0.5f,
    val centerYNorm: Float = 0.5f,
    val diameterCu: Int = DEFAULT_DIAMETER_CU
) {
    fun withDiameterClamped(newDiameter: Int): CircleGeometry {
        return copy(diameterCu = newDiameter.coerceIn(MIN_DIAMETER_CU, MAX_DIAMETER_CU))
    }

    fun incrementDiameter(): CircleGeometry = withDiameterClamped(diameterCu + STEP_CU)

    fun decrementDiameter(): CircleGeometry = withDiameterClamped(diameterCu - STEP_CU)

    fun radiusPx(previewWidth: Float, previewHeight: Float): Float {
        val minDim = min(previewWidth, previewHeight)
        if (minDim <= 0f) return 0f
        val fraction = (diameterCu - MIN_DIAMETER_CU).toFloat() / (MAX_DIAMETER_CU - MIN_DIAMETER_CU)
        val radiusFraction = MIN_RADIUS_FRACTION + fraction * (MAX_RADIUS_FRACTION - MIN_RADIUS_FRACTION)
        return minDim * radiusFraction
    }

    fun centerPx(previewWidth: Float, previewHeight: Float): Pair<Float, Float> {
        val radius = radiusPx(previewWidth, previewHeight)
        return clampCenterPx(
            rawX = centerXNorm * previewWidth,
            rawY = centerYNorm * previewHeight,
            radiusPx = radius,
            previewWidth = previewWidth,
            previewHeight = previewHeight
        )
    }

    fun movedByPx(
        deltaX: Float,
        deltaY: Float,
        previewWidth: Float,
        previewHeight: Float
    ): CircleGeometry {
        if (previewWidth <= 0f || previewHeight <= 0f) return this
        val radius = radiusPx(previewWidth, previewHeight)
        val (currentX, currentY) = centerPx(previewWidth, previewHeight)
        val (clampedX, clampedY) = clampCenterPx(
            rawX = currentX + deltaX,
            rawY = currentY + deltaY,
            radiusPx = radius,
            previewWidth = previewWidth,
            previewHeight = previewHeight
        )
        return copy(
            centerXNorm = (clampedX / previewWidth).coerceIn(0f, 1f),
            centerYNorm = (clampedY / previewHeight).coerceIn(0f, 1f)
        )
    }

    fun resizedToRadiusPx(
        targetRadiusPx: Float,
        previewWidth: Float,
        previewHeight: Float
    ): CircleGeometry {
        val minDim = min(previewWidth, previewHeight)
        if (minDim <= 0f) return this
        val minR = minDim * MIN_RADIUS_FRACTION
        val maxR = minDim * MAX_RADIUS_FRACTION
        val clampedR = targetRadiusPx.coerceIn(minR, maxR)
        val fraction = (clampedR - minR) / (maxR - minR)
        val newDiameter = (MIN_DIAMETER_CU + fraction * (MAX_DIAMETER_CU - MIN_DIAMETER_CU))
            .roundToInt()
            .coerceIn(MIN_DIAMETER_CU, MAX_DIAMETER_CU)
        val updated = copy(diameterCu = newDiameter)
        val updatedRadius = updated.radiusPx(previewWidth, previewHeight)
        val (clampedX, clampedY) = clampCenterPx(
            rawX = updated.centerXNorm * previewWidth,
            rawY = updated.centerYNorm * previewHeight,
            radiusPx = updatedRadius,
            previewWidth = previewWidth,
            previewHeight = previewHeight
        )
        return updated.copy(
            centerXNorm = (clampedX / previewWidth).coerceIn(0f, 1f),
            centerYNorm = (clampedY / previewHeight).coerceIn(0f, 1f)
        )
    }

    companion object {
        const val MIN_DIAMETER_CU = 10
        const val MAX_DIAMETER_CU = 100
        const val DEFAULT_DIAMETER_CU = 40
        const val STEP_CU = 1

        private const val MIN_RADIUS_FRACTION = 0.06f
        private const val MAX_RADIUS_FRACTION = 0.42f

        fun clampCenterPx(
            rawX: Float,
            rawY: Float,
            radiusPx: Float,
            previewWidth: Float,
            previewHeight: Float
        ): Pair<Float, Float> {
            val minX = min(radiusPx, previewWidth / 2f)
            val maxX = (previewWidth - radiusPx).coerceAtLeast(minX)
            val minY = min(radiusPx, previewHeight / 2f)
            val maxY = (previewHeight - radiusPx).coerceAtLeast(minY)
            return rawX.coerceIn(minX, maxX) to rawY.coerceIn(minY, maxY)
        }
    }
}
