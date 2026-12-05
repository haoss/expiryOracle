package com.expiryoracle.app.core.privacy

import android.graphics.Bitmap
import com.expiryoracle.app.domain.scan.MappedCircleRegion

/**
 * Ephemeral in-memory scan payload held strictly in RAM between capture and analysis.
 * Never persisted to disk, gallery, or preferences, and never logged.
 */
class CapturedScanPayload(
    val bitmap: Bitmap,
    val region: MappedCircleRegion
)

/**
 * Enforces in-memory-only frame lifecycle: guarantees immediate Bitmap recycling
 * when a scan is completed, cancelled, reset, or fails.
 */
class PrivacyManager {
    private var activePayload: CapturedScanPayload? = null

    @Synchronized
    fun storeInMemoryPayload(payload: CapturedScanPayload) {
        clearActivePayload()
        activePayload = payload
    }

    @Synchronized
    fun consumePayload(): CapturedScanPayload? {
        val current = activePayload
        activePayload = null
        return current
    }

    @Synchronized
    fun peekHasPayload(): Boolean = activePayload != null

    @Synchronized
    fun clearActivePayload() {
        activePayload?.let { payload ->
            if (!payload.bitmap.isRecycled) {
                payload.bitmap.recycle()
            }
        }
        activePayload = null
    }
}
