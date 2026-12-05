package com.expiryoracle.app.core.camera

import android.graphics.Bitmap
import android.graphics.Color
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.expiryoracle.app.core.privacy.CapturedScanPayload
import com.expiryoracle.app.core.privacy.PrivacyManager
import com.expiryoracle.app.domain.analysis.FrameValidationResult
import com.expiryoracle.app.domain.scan.MappedCircleRegion
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BitmapFrameAnalyzerTest {

    @Test
    fun analyzerProcessesTexturedBitmapAndRecyclesItImmediately() {
        val width = 200
        val height = 200
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        for (y in 0 until height) {
            for (x in 0 until width) {
                val color = if ((x / 8 + y / 8) % 2 == 0) Color.rgb(190, 190, 190) else Color.rgb(70, 70, 70)
                bitmap.setPixel(x, y, color)
            }
        }

        val privacyManager = PrivacyManager()
        privacyManager.storeInMemoryPayload(
            CapturedScanPayload(
                bitmap = bitmap,
                region = MappedCircleRegion(
                    uprightCenterX = 100f,
                    uprightCenterY = 100f,
                    uprightRadiusPx = 50f,
                    uprightImageWidth = width,
                    uprightImageHeight = height,
                    diameterCu = 45
                )
            )
        )

        val analyzer = BitmapFrameAnalyzer(privacyManager)
        val result = analyzer.analyzeAndReleaseActivePayload()

        assertTrue(result is FrameValidationResult.Valid)
        assertTrue(bitmap.isRecycled)
        assertFalse(privacyManager.peekHasPayload())
    }
}
