package com.expiryoracle.app.domain.scan

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CircleGeometryTest {

    @Test
    fun diameterIsClampedWithin10To100Cu() {
        val minCircle = CircleGeometry(diameterCu = CircleGeometry.MIN_DIAMETER_CU).decrementDiameter()
        assertEquals(CircleGeometry.MIN_DIAMETER_CU, minCircle.diameterCu)

        val maxCircle = CircleGeometry(diameterCu = CircleGeometry.MAX_DIAMETER_CU).incrementDiameter()
        assertEquals(CircleGeometry.MAX_DIAMETER_CU, maxCircle.diameterCu)
    }

    @Test
    fun incrementAndDecrementStepBy1Cu() {
        val base = CircleGeometry(diameterCu = 40)
        assertEquals(41, base.incrementDiameter().diameterCu)
        assertEquals(39, base.decrementDiameter().diameterCu)
    }

    @Test
    fun movedByPxKeepsCircleInsidePreviewBounds() {
        val circle = CircleGeometry(centerXNorm = 0.5f, centerYNorm = 0.5f, diameterCu = 40)
        val previewW = 1000f
        val previewH = 2000f
        val radius = circle.radiusPx(previewW, previewH)

        val movedFarTopLeft = circle.movedByPx(-5000f, -5000f, previewW, previewH)
        val (leftX, topY) = movedFarTopLeft.centerPx(previewW, previewH)
        assertEquals(radius, leftX, 0.5f)
        assertEquals(radius, topY, 0.5f)

        val movedFarBottomRight = circle.movedByPx(5000f, 5000f, previewW, previewH)
        val (rightX, bottomY) = movedFarBottomRight.centerPx(previewW, previewH)
        assertEquals(previewW - radius, rightX, 0.5f)
        assertEquals(previewH - radius, bottomY, 0.5f)
    }

    @Test
    fun resizingBeyondBoundsClampsDiameterAndCenter() {
        val circle = CircleGeometry(centerXNorm = 0.99f, centerYNorm = 0.99f, diameterCu = 20)
        val previewW = 1080f
        val previewH = 1920f
        val resized = circle.resizedToRadiusPx(targetRadiusPx = 9999f, previewWidth = previewW, previewHeight = previewH)

        assertEquals(CircleGeometry.MAX_DIAMETER_CU, resized.diameterCu)
        val (cx, cy) = resized.centerPx(previewW, previewH)
        val r = resized.radiusPx(previewW, previewH)
        assertTrue(cx + r <= previewW + 0.5f)
        assertTrue(cy + r <= previewH + 0.5f)
    }
}
