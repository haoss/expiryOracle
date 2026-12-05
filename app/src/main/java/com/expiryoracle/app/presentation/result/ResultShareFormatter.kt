package com.expiryoracle.app.presentation.result

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Formats and exports a fictional result card as a temporary PNG screenshot
 * inside internal cacheDir for the Android Sharesheet.
 *
 * Privacy guarantee: never includes camera frames, crops, or frame metrics,
 * and never writes to the user's gallery.
 */
object ResultShareFormatter {

    private const val SHARED_CARDS_DIR = "shared_cards"
    private const val CARD_FILENAME = "expiry_oracle_result.png"

    suspend fun writeCardPngToCache(
        context: Context,
        cardBitmap: Bitmap
    ): Uri = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, SHARED_CARDS_DIR)
        if (!dir.exists()) {
            dir.mkdirs()
        } else {
            dir.listFiles()?.forEach { it.delete() }
        }

        val outFile = File(dir, CARD_FILENAME)
        try {
            FileOutputStream(outFile).use { stream ->
                cardBitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            }
        } finally {
            if (!cardBitmap.isRecycled) {
                cardBitmap.recycle()
            }
        }

        FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            outFile
        )
    }

    fun buildImageShareIntent(
        context: Context,
        imageUri: Uri,
        chooserTitle: String
    ): Intent {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, imageUri)
            clipData = ClipData.newUri(context.contentResolver, chooserTitle, imageUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(sendIntent, chooserTitle)
    }
}
