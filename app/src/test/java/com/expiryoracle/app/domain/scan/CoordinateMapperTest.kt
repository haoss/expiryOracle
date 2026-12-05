package com.expiryoracle.app.domain.scan

import org.junit.Assert.assertEquals
import org.junit.Test

class CoordinateMapperTest {

    @Test
    fun centeredCircleMapsToCenterForPortrait90RotationAnd20by9Preview() {
        // Sensor raw 4:3 landscape (4000x3000) rotated 90 deg -> upright 3000x4000 (3:4).
        // Preview is 1080x2400 (tall 20:9), so FILL_CENTER crops horizontally.
        val circle = CircleGeometry(centerXNorm = 0.5f, centerYNorm = 0.5f, diameterCu = 40)
        val mapped = CoordinateMapper.mapPreviewCircleToUprightImage(
            circle = circle,
            previewWidth = 1080f,
            previewHeight = 2400f,
            rawImageWidth = 4000,
            rawImageHeight = 3000,
            rotationDegrees = 90
        )

        assertEquals(3000, mapped.uprightImageWidth)
        assertEquals(4000, mapped.uprightImageHeight)
        assertEquals(1500f, mapped.uprightCenterX, 1f)
        assertEquals(2000f, mapped.uprightCenterY, 1f)
        assertEquals(40, mapped.diameterCu)
    }

    @Test
    fun landscape0Rotation16by9MapsProportionally() {
        val circle = CircleGeometry(centerXNorm = 0.25f, centerYNorm = 0.5f, diameterCu = 55)
        val mapped = CoordinateMapper.mapPreviewCircleToUprightImage(
            circle = circle,
            previewWidth = 1920f,
            previewHeight = 1080f,
            rawImageWidth = 3840,
            rawImageHeight = 2160,
            rotationDegrees = 0
        )

        assertEquals(3840, mapped.uprightImageWidth)
        assertEquals(2160, mapped.uprightImageHeight)
        assertEquals(960f, mapped.uprightCenterX, 1f)
        assertEquals(1080f, mapped.uprightCenterY, 1f)
        assertEquals(55, mapped.diameterCu)
    }

    @Test
    fun offCenterCircleWith270RotationAndVerticalCropMapsCorrectly() {
        // Raw 4:3 (4000x3000) rotated 270 -> upright 3000x4000.
        // Preview is wide 16:9 (1600x900): scale = 1600 / 3000 = 0.5333..., vertical crop.
        val circle = CircleGeometry(centerXNorm = 0.25f, centerYNorm = 0.25f, diameterCu = 30)
        val mapped = CoordinateMapper.mapPreviewCircleToUprightImage(
            circle = circle,
            previewWidth = 1600f,
            previewHeight = 900f,
            rawImageWidth = 4000,
            rawImageHeight = 3000,
            rotationDegrees = 270
        )

        assertEquals(3000, mapped.uprightImageWidth)
        assertEquals(4000, mapped.uprightImageHeight)
        assertEquals(750f, mapped.uprightCenterX, 1f)
        // offsetY = (900 - 4000 * (1600/3000)) / 2 = -616.67; previewY = 225 -> uprightY = (225 + 616.67) / 0.53333 = 1578.125
        assertEquals(1578.1f, mapped.uprightCenterY, 1f)
        assertEquals(30, mapped.diameterCu)
    }
}
