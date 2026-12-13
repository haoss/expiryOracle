package com.expiryoracle.app.domain.entitlement

import org.junit.Assert.assertEquals
import org.junit.Test

class PremiumStatusTest {

    private fun premium(purchased: Boolean = false, pending: Boolean = false) =
        PurchaseRecord(listOf(PREMIUM_PRODUCT_ID), purchased, pending)

    @Test
    fun noPurchasesMeansNotOwned() {
        assertEquals(PremiumStatus.NOT_OWNED, premiumStatusOf(emptyList()))
    }

    @Test
    fun completedPurchaseIsOwned() {
        assertEquals(PremiumStatus.OWNED, premiumStatusOf(listOf(premium(purchased = true))))
    }

    @Test
    fun pendingPurchaseStaysLocked() {
        assertEquals(PremiumStatus.PENDING, premiumStatusOf(listOf(premium(pending = true))))
    }

    @Test
    fun otherProductsDoNotUnlockPremium() {
        val other = PurchaseRecord(listOf("something_else"), isPurchased = true, isPending = false)
        assertEquals(PremiumStatus.NOT_OWNED, premiumStatusOf(listOf(other)))
    }
}
