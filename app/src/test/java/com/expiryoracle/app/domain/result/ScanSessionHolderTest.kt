package com.expiryoracle.app.domain.result

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScanSessionHolderTest {

    @Test
    fun setAndClearResultUpdateActiveResultAndClearUnstableNotice() {
        val holder = ScanSessionHolder()
        holder.flagUnstableSignal()

        val result = ScanResult(oracleConfidenceIndex = 71, lifePotentialIndex = 82, jokeVariantIndex = 4)
        holder.setResult(result)

        assertEquals(result, holder.activeResult.value)
        assertFalse(holder.consumeUnstableSignalNotice())

        holder.clearResult()
        assertNull(holder.activeResult.value)
    }

    @Test
    fun selectedPackIsStampedOnResultWithoutTouchingIndices() {
        val holder = ScanSessionHolder()
        val result = ScanResult(oracleConfidenceIndex = 71, lifePotentialIndex = 82, jokeVariantIndex = 4)

        holder.selectObjectPack(ObjectPack.CAT)
        holder.setResult(result)

        assertEquals(result.copy(objectPack = ObjectPack.CAT), holder.activeResult.value)
        holder.clearResult()
        assertEquals(ObjectPack.CAT, holder.objectPack.value)
    }

    @Test
    fun unstableSignalNoticeIsConsumedOnce() {
        val holder = ScanSessionHolder()
        holder.flagUnstableSignal()

        assertNull(holder.activeResult.value)
        assertTrue(holder.consumeUnstableSignalNotice())
        assertFalse(holder.consumeUnstableSignalNotice())
    }
}
