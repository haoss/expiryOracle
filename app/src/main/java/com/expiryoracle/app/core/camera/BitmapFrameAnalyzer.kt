package com.expiryoracle.app.core.camera

import android.graphics.Bitmap
import android.graphics.Color
import com.expiryoracle.app.core.privacy.PrivacyManager
import com.expiryoracle.app.domain.analysis.FrameAnalyzer
import com.expiryoracle.app.domain.analysis.FrameValidationResult
import com.expiryoracle.app.domain.analysis.ImageQualityAnalyzer
import kotlin.math.min

/**
 * Extracts a downscaled luma grid from the in-memory [Bitmap] and guarantees
 * immediate Bitmap recycling once technical metrics are computed.
 */
class BitmapFrameAnalyzer(
    private val privacyManager: PrivacyManager
) : FrameAnalyzer {
    override fun analyzeAndReleaseActivePayload(): FrameValidationResult {
        val payload = privacyManager.consumePayload() ?: return FrameValidationResult.UnstableSignal
        val bitmap = payload.bitmap
        try {
            if (bitmap.isRecycled || bitmap.width <= 0 || bitmap.height <= 0) {
                return FrameValidationResult.UnstableSignal
            }

            val gridW = min(SAMPLE_GRID_SIZE, bitmap.width)
            val gridH = min(SAMPLE_GRID_SIZE, bitmap.height)
            val scaled = if (bitmap.width != gridW || bitmap.height != gridH) {
                Bitmap.createScaledBitmap(bitmap, gridW, gridH, true)
            } else {
                bitmap
            }

            try {
                val pixels = IntArray(gridW * gridH)
                scaled.getPixels(pixels, 0, gridW, 0, 0, gridW, gridH)
                val luma = FloatArray(pixels.size) { i ->
                    val px = pixels[i]
                    val r = Color.red(px) / 255f
                    val g = Color.green(px) / 255f
                    val b = Color.blue(px) / 255f
                    0.299f * r + 0.587f * g + 0.114f * b
                }

                val region = payload.region
                val centerXNorm = (region.uprightCenterX / region.uprightImageWidth.toFloat()).coerceIn(0f, 1f)
                val centerYNorm = (region.uprightCenterY / region.uprightImageHeight.toFloat()).coerceIn(0f, 1f)
                val minImageDim = min(region.uprightImageWidth, region.uprightImageHeight).toFloat()
                val radiusNorm = if (minImageDim > 0f) {
                    (region.uprightRadiusPx / minImageDim).coerceIn(0.05f, 0.5f)
                } else {
                    0.2f
                }

                return ImageQualityAnalyzer.analyzeLumaGrid(
                    luma = luma,
                    gridWidth = gridW,
                    gridHeight = gridH,
                    fullFrameWidth = region.uprightImageWidth,
                    fullFrameHeight = region.uprightImageHeight,
                    circleCenterXNorm = centerXNorm,
                    circleCenterYNorm = centerYNorm,
                    circleRadiusNorm = radiusNorm,
                    circleDiameterCu = region.diameterCu
                )
            } finally {
                if (scaled !== bitmap && !scaled.isRecycled) {
                    scaled.recycle()
                }
            }
        } finally {
            if (!bitmap.isRecycled) {
                bitmap.recycle()
            }
        }
    }

    companion object {
        private const val SAMPLE_GRID_SIZE = 96
    }
}
