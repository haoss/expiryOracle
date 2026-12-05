package com.expiryoracle.app.presentation.result

import android.content.Intent
import android.graphics.Bitmap
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ResultShareFormatterTest {

    @Test
    fun writeCardPngToCacheStoresInInternalCacheAndBuildsImageShareIntent() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val bitmap = Bitmap.createBitmap(120, 120, Bitmap.Config.ARGB_8888)

        val uri = ResultShareFormatter.writeCardPngToCache(context, bitmap)
        assertTrue(bitmap.isRecycled)
        assertTrue(File(context.cacheDir, "shared_cards/expiry_oracle_result.png").exists())

        val chooser = ResultShareFormatter.buildImageShareIntent(
            context = context,
            imageUri = uri,
            chooserTitle = "Share"
        )
        assertEquals(Intent.ACTION_CHOOSER, chooser.action)
        val innerIntent = chooser.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)
        assertEquals(Intent.ACTION_SEND, innerIntent?.action)
        assertEquals("image/png", innerIntent?.type)
    }
}
