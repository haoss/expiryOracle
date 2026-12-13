package com.expiryoracle.app.domain.entitlement

enum class PremiumStatus {
    NOT_OWNED,
    PENDING,
    OWNED
}

data class PremiumState(
    val status: PremiumStatus = PremiumStatus.NOT_OWNED,
    /** Localized price from the store; null while the store cannot sell. */
    val price: String? = null,
    val storeUnavailable: Boolean = false,
    val nothingToRestore: Boolean = false
)

/** Store-independent view of one purchase. */
data class PurchaseRecord(
    val productIds: List<String>,
    val isPurchased: Boolean,
    val isPending: Boolean
)

const val PREMIUM_PRODUCT_ID = "premium_unlock"

fun premiumStatusOf(purchases: List<PurchaseRecord>): PremiumStatus {
    val premium = purchases.filter { PREMIUM_PRODUCT_ID in it.productIds }
    return when {
        premium.any { it.isPurchased } -> PremiumStatus.OWNED
        premium.any { it.isPending } -> PremiumStatus.PENDING
        else -> PremiumStatus.NOT_OWNED
    }
}
