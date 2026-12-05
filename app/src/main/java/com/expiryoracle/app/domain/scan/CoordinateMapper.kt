package com.expiryoracle.app.domain.scan

import kotlin.math.max

/**
 * Target circle mapped into upright captured frame coordinates.
 */
data class MappedCircleRegion(
    val uprightCenterX: Float,
    val uprightCenterY: Float,
    val uprightRadiusPx: Float,
    val uprightImageWidth: Int,
    val uprightImageHeight: Int,
    val diameterCu: Int
)

/**
 * Pure coordinate transformation from UI preview space (PreviewView FILL_CENTER)
 * to upright captured image space, accounting for sensor rotation and aspect-ratio crop.
 */
object CoordinateMapper {

    fun mapPreviewCircleToUprightImage(
        circle: CircleGeometry,
        previewWidth: Float,
        previewHeight: Float,
        rawImageWidth: Int,
        rawImageHeight: Int,
        rotationDegrees: Int
    ): MappedCircleRegion {
        require(previewWidth > 0f && previewHeight > 0f) { "Preview dimensions must be positive" }
        require(rawImageWidth > 0 && rawImageHeight > 0) { "Image dimensions must be positive" }

        val normalizedRotation = ((rotationDegrees % 360) + 360) % 360
        val swapDimensions = normalizedRotation == 90 || normalizedRotation == 270
        val uprightWidth = if (swapDimensions) rawImageHeight else rawImageWidth
        val uprightHeight = if (swapDimensions) rawImageWidth else rawImageHeight

        // PreviewView.ScaleType.FILL_CENTER scales uniformly to cover the preview, then centers.
        val scale = max(
            previewWidth / uprightWidth.toFloat(),
            previewHeight / uprightHeight.toFloat()
        )
        val scaledImageWidth = uprightWidth * scale
        val scaledImageHeight = uprightHeight * scale
        val offsetX = (previewWidth - scaledImageWidth) / 2f
        val offsetY = (previewHeight - scaledImageHeight) / 2f

        val (previewCenterX, previewCenterY) = circle.centerPx(previewWidth, previewHeight)
        val previewRadius = circle.radiusPx(previewWidth, previewHeight)

        val uprightX = ((previewCenterX - offsetX) / scale).coerceIn(0f, uprightWidth.toFloat())
        val uprightY = ((previewCenterY - offsetY) / scale).coerceIn(0f, uprightHeight.toFloat())
        val uprightRadius = (previewRadius / scale).coerceAtLeast(1f)

        return MappedCircleRegion(
            uprightCenterX = uprightX,
            uprightCenterY = uprightY,
            uprightRadiusPx = uprightRadius,
            uprightImageWidth = uprightWidth,
            uprightImageHeight = uprightHeight,
            diameterCu = circle.diameterCu
        )
    }
}
