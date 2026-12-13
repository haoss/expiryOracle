package com.expiryoracle.app.data.entitlement

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.expiryoracle.app.domain.entitlement.EntitlementRepository
import com.expiryoracle.app.domain.entitlement.PREMIUM_PRODUCT_ID
import com.expiryoracle.app.domain.entitlement.PremiumState
import com.expiryoracle.app.domain.entitlement.PremiumStatus
import com.expiryoracle.app.domain.entitlement.PurchaseRecord
import com.expiryoracle.app.domain.entitlement.premiumStatusOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Premium access backed by Google Play Billing. Ownership is always read from
 * Play (including its on-device cache), never from an app-side flag.
 */
class PlayEntitlementRepository(context: Context) : EntitlementRepository {

    private val state = MutableStateFlow(PremiumState())
    override val premium: StateFlow<PremiumState> = state.asStateFlow()

    private var productDetails: ProductDetails? = null
    private var isConnecting = false

    private val client: BillingClient = BillingClient.newBuilder(context.applicationContext)
        .setListener { result, purchases ->
            when (result.responseCode) {
                BillingClient.BillingResponseCode.OK -> {
                    val list = purchases.orEmpty()
                    acknowledge(list)
                    val status = premiumStatusOf(list.map { it.toRecord() })
                    if (status != PremiumStatus.NOT_OWNED) {
                        state.update { it.copy(status = status, nothingToRestore = false) }
                    }
                }
                BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> queryPurchases()
            }
        }
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder().enableOneTimeProducts().build()
        )
        .enableAutoServiceReconnection()
        .build()

    /** Re-reads ownership and price; safe to call repeatedly. */
    fun refresh() = whenConnected {
        queryPurchases()
        queryProduct()
    }

    fun restore() {
        state.update { it.copy(nothingToRestore = false) }
        whenConnected {
            queryPurchases(reportIfNothing = true)
            queryProduct()
        }
    }

    fun launchPurchase(activity: Activity) {
        val details = productDetails ?: return
        val product = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
        details.oneTimePurchaseOfferDetails?.offerToken
            ?.takeIf { it.isNotBlank() }
            ?.let(product::setOfferToken)
        client.launchBillingFlow(
            activity,
            BillingFlowParams.newBuilder()
                .setProductDetailsParamsList(listOf(product.build()))
                .build()
        )
    }

    private fun whenConnected(block: () -> Unit) {
        if (client.isReady) {
            block()
            return
        }
        if (isConnecting) return
        isConnecting = true
        client.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                isConnecting = false
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    block()
                } else {
                    markUnavailable()
                }
            }

            override fun onBillingServiceDisconnected() {
                isConnecting = false
            }
        })
    }

    private fun queryPurchases(reportIfNothing: Boolean = false) {
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()
        client.queryPurchasesAsync(params) { result, purchases ->
            // On failure keep the last known status instead of revoking access.
            if (result.responseCode != BillingClient.BillingResponseCode.OK) return@queryPurchasesAsync
            acknowledge(purchases)
            val status = premiumStatusOf(purchases.map { it.toRecord() })
            state.update {
                it.copy(
                    status = status,
                    nothingToRestore = reportIfNothing && status == PremiumStatus.NOT_OWNED
                )
            }
        }
    }

    private fun queryProduct() {
        val product = QueryProductDetailsParams.Product.newBuilder()
            .setProductId(PREMIUM_PRODUCT_ID)
            .setProductType(BillingClient.ProductType.INAPP)
            .build()
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(listOf(product))
            .build()
        client.queryProductDetailsAsync(params) { result, response ->
            val details = response.productDetailsList.firstOrNull()
            if (result.responseCode != BillingClient.BillingResponseCode.OK || details == null) {
                markUnavailable()
                return@queryProductDetailsAsync
            }
            productDetails = details
            state.update {
                it.copy(
                    price = details.oneTimePurchaseOfferDetails?.formattedPrice,
                    storeUnavailable = false
                )
            }
        }
    }

    private fun markUnavailable() {
        productDetails = null
        state.update { it.copy(price = null, storeUnavailable = true) }
    }

    /** Play refunds purchases left unacknowledged, so retry on every read. */
    private fun acknowledge(purchases: List<Purchase>) {
        purchases
            .filter { it.purchaseState == Purchase.PurchaseState.PURCHASED && !it.isAcknowledged }
            .forEach { purchase ->
                val params = AcknowledgePurchaseParams.newBuilder()
                    .setPurchaseToken(purchase.purchaseToken)
                    .build()
                client.acknowledgePurchase(params) { }
            }
    }

    private fun Purchase.toRecord() = PurchaseRecord(
        productIds = products,
        isPurchased = purchaseState == Purchase.PurchaseState.PURCHASED,
        isPending = purchaseState == Purchase.PurchaseState.PENDING
    )
}
