package com.northfield.treadpsi.data.billing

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
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.northfield.treadpsi.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTier {
    FREE,
    PRO,
}

data class ProSkuOffering(
    val productId: String,
    val isSubscription: Boolean,
    val fallbackPrice: String,
    val liveFormattedPrice: String? = null,
    val isBestValue: Boolean = false,
)

data class EntitlementState(
    val tier: AppTier = AppTier.FREE,
    val ownedProductIds: Set<String> = emptySet(),
    val pendingPurchaseProductIds: Set<String> = emptySet(),
    val debugPreviewEnabled: Boolean = false,
    val isBillingConnected: Boolean = false,
    val offerings: List<ProSkuOffering> = EntitlementRepository.defaultOfferings,
    val statusMessage: String? = null,
) {
    val isPro: Boolean get() = tier == AppTier.PRO
}

interface EntitlementController {
    val entitlementState: StateFlow<EntitlementState>
    fun connectAndRefresh()
    fun refreshPurchases()
    fun restorePurchases()
    fun launchPurchase(activity: Activity, productId: String)
    fun setDebugProPreview(enabled: Boolean)
    fun clearStatusMessage()
}

/**
 * Google Play Billing Library v8 (8.0.0) entitlement manager supporting
 * subscriptions, lifetime unlock, pending-purchase safety, ON_RESUME reconciliation,
 * and debug-gated Pro Preview for offline E2E verification.
 */
class EntitlementRepository(
    context: Context,
    private val allowDebugPreview: Boolean = BuildConfig.DEBUG,
    private val enablePlayBillingClient: Boolean = true,
) : EntitlementController {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val ownedSubsProducts = mutableSetOf<String>()
    private val ownedInAppProducts = mutableSetOf<String>()
    private val pendingProducts = mutableSetOf<String>()
    private val cachedDetails = mutableMapOf<String, ProductDetails>()

    private val _entitlementState = MutableStateFlow(EntitlementState())
    override val entitlementState: StateFlow<EntitlementState> = _entitlementState.asStateFlow()

    private val purchasesListener = PurchasesUpdatedListener { result, purchases ->
        handlePurchaseUpdates(result, purchases)
    }

    private var billingClient: BillingClient? = if (enablePlayBillingClient) {
        BillingClient.newBuilder(appContext)
            .setListener(purchasesListener)
            .enablePendingPurchases(
                PendingPurchasesParams.newBuilder()
                    .enableOneTimeProducts()
                    .enablePrepaidPlans()
                    .build(),
            )
            .build()
    } else {
        null
    }

    override fun connectAndRefresh() {
        val client = billingClient ?: return
        if (client.isReady) {
            queryCatalogDetails()
            refreshPurchases()
            return
        }
        runCatching {
            client.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(result: BillingResult) {
                        val ready = result.responseCode == BillingClient.BillingResponseCode.OK
                        _entitlementState.update { it.copy(isBillingConnected = ready) }
                        if (ready) {
                            queryCatalogDetails()
                            refreshPurchases()
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        _entitlementState.update { it.copy(isBillingConnected = false) }
                    }
                },
            )
        }
    }

    override fun refreshPurchases() {
        val client = billingClient ?: return
        if (!client.isReady) {
            connectAndRefresh()
            return
        }
        queryTypePurchases(BillingClient.ProductType.SUBS)
        queryTypePurchases(BillingClient.ProductType.INAPP)
    }

    override fun restorePurchases() {
        val client = billingClient
        if (client == null || !client.isReady) {
            _entitlementState.update {
                it.copy(statusMessage = "Google Play Billing unavailable offline; local preview state retained.")
            }
            connectAndRefresh()
            return
        }
        refreshPurchases()
        _entitlementState.update {
            it.copy(statusMessage = "Checked Google Play purchases for active Pro entitlements.")
        }
    }

    override fun launchPurchase(activity: Activity, productId: String) {
        val client = billingClient
        if (client == null || !client.isReady) {
            _entitlementState.update {
                it.copy(statusMessage = "Play Store billing service is unavailable on this device.")
            }
            return
        }
        val details = cachedDetails[productId]
        if (details == null) {
            queryCatalogDetails()
            _entitlementState.update {
                it.copy(statusMessage = "Loading Play Store pricing for $productId. Try again in a moment.")
            }
            return
        }
        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
        if (details.productType == BillingClient.ProductType.SUBS) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken.isNullOrBlank()) {
                _entitlementState.update {
                    it.copy(statusMessage = "No active subscription offer found for $productId.")
                }
                return
            }
            productParamsBuilder.setOfferToken(offerToken)
        }
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()
        client.launchBillingFlow(activity, flowParams)
    }

    override fun setDebugProPreview(enabled: Boolean) {
        if (!allowDebugPreview) return
        _entitlementState.update { state ->
            state.copy(
                debugPreviewEnabled = enabled,
                tier = resolveTier(
                    ownedIds = state.ownedProductIds,
                    debugPreview = enabled,
                ),
            )
        }
    }

    override fun clearStatusMessage() {
        _entitlementState.update { it.copy(statusMessage = null) }
    }

    fun applySimulatedPurchasesForTest(
        subsOwned: Set<String>,
        inAppOwned: Set<String>,
        pendingIds: Set<String> = emptySet(),
    ) {
        ownedSubsProducts.clear()
        ownedSubsProducts.addAll(subsOwned)
        ownedInAppProducts.clear()
        ownedInAppProducts.addAll(inAppOwned)
        pendingProducts.clear()
        pendingProducts.addAll(pendingIds)
        publishUpdatedEntitlements()
    }

    private fun queryTypePurchases(productType: String) {
        val client = billingClient ?: return
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(productType)
            .build()
        client.queryPurchasesAsync(params) { billingResult, purchases ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                reconcilePurchasesForType(productType, purchases)
            }
        }
    }

    private fun queryCatalogDetails() {
        val client = billingClient ?: return
        val subsProducts = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(PRODUCT_MONTHLY)
                .setProductType(BillingClient.ProductType.SUBS)
                .build(),
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(PRODUCT_YEARLY)
                .setProductType(BillingClient.ProductType.SUBS)
                .build(),
        )
        val inAppProducts = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(PRODUCT_LIFETIME)
                .setProductType(BillingClient.ProductType.INAPP)
                .build(),
        )

        client.queryProductDetailsAsync(
            QueryProductDetailsParams.newBuilder().setProductList(subsProducts).build(),
        ) { result, detailsResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                detailsResult.productDetailsList.forEach { cachedDetails[it.productId] = it }
                updateOfferingsFromCache()
            }
        }

        client.queryProductDetailsAsync(
            QueryProductDetailsParams.newBuilder().setProductList(inAppProducts).build(),
        ) { result, detailsResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                detailsResult.productDetailsList.forEach { cachedDetails[it.productId] = it }
                updateOfferingsFromCache()
            }
        }
    }

    private fun handlePurchaseUpdates(
        billingResult: BillingResult,
        purchases: List<Purchase>?,
    ) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                val list = purchases.orEmpty()
                list.forEach { purchase ->
                    when (purchase.purchaseState) {
                        Purchase.PurchaseState.PURCHASED -> {
                            acknowledgeIfNeeded(purchase)
                            purchase.products.forEach { id ->
                                pendingProducts.remove(id)
                                if (id == PRODUCT_LIFETIME) {
                                    ownedInAppProducts.add(id)
                                } else {
                                    ownedSubsProducts.add(id)
                                }
                            }
                        }
                        Purchase.PurchaseState.PENDING -> {
                            pendingProducts.addAll(purchase.products)
                            _entitlementState.update {
                                it.copy(statusMessage = "Purchase is pending payment confirmation.")
                            }
                        }
                        else -> Unit
                    }
                }
                publishUpdatedEntitlements()
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _entitlementState.update { it.copy(statusMessage = "Purchase cancelled.") }
            }
            else -> {
                _entitlementState.update {
                    it.copy(statusMessage = "Billing notice (${billingResult.responseCode}): ${billingResult.debugMessage}")
                }
            }
        }
    }

    private fun reconcilePurchasesForType(productType: String, purchases: List<Purchase>) {
        val targetSet = if (productType == BillingClient.ProductType.SUBS) {
            ownedSubsProducts
        } else {
            ownedInAppProducts
        }
        targetSet.clear()
        purchases.forEach { purchase ->
            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    acknowledgeIfNeeded(purchase)
                    targetSet.addAll(purchase.products)
                    pendingProducts.removeAll(purchase.products.toSet())
                }
                Purchase.PurchaseState.PENDING -> {
                    pendingProducts.addAll(purchase.products)
                }
                else -> Unit
            }
        }
        publishUpdatedEntitlements()
    }

    private fun acknowledgeIfNeeded(purchase: Purchase) {
        if (purchase.isAcknowledged) return
        val client = billingClient ?: return
        val params = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()
        client.acknowledgePurchase(params) { /* Acknowledged asynchronously */ }
    }

    private fun updateOfferingsFromCache() {
        scope.launch {
            _entitlementState.update { current ->
                val updated = defaultOfferings.map { offering ->
                    val details = cachedDetails[offering.productId]
                    val livePrice = if (offering.isSubscription) {
                        details?.subscriptionOfferDetails
                            ?.firstOrNull()
                            ?.pricingPhases
                            ?.pricingPhaseList
                            ?.firstOrNull()
                            ?.formattedPrice
                    } else {
                        details?.oneTimePurchaseOfferDetails?.formattedPrice
                    }
                    offering.copy(liveFormattedPrice = livePrice)
                }
                current.copy(offerings = updated)
            }
        }
    }

    private fun publishUpdatedEntitlements() {
        val allOwned = (ownedSubsProducts + ownedInAppProducts).toSet()
        _entitlementState.update { state ->
            state.copy(
                ownedProductIds = allOwned,
                pendingPurchaseProductIds = pendingProducts.toSet(),
                tier = resolveTier(allOwned, state.debugPreviewEnabled),
            )
        }
    }

    private fun resolveTier(ownedIds: Set<String>, debugPreview: Boolean): AppTier {
        return if (ownedIds.isNotEmpty() || (allowDebugPreview && debugPreview)) {
            AppTier.PRO
        } else {
            AppTier.FREE
        }
    }

    companion object {
        const val PRODUCT_MONTHLY = "treadpsi_pro_monthly"
        const val PRODUCT_YEARLY = "treadpsi_pro_yearly"
        const val PRODUCT_LIFETIME = "treadpsi_pro_lifetime"

        val defaultOfferings = listOf(
            ProSkuOffering(
                productId = PRODUCT_MONTHLY,
                isSubscription = true,
                fallbackPrice = "$3.99 / mo",
            ),
            ProSkuOffering(
                productId = PRODUCT_YEARLY,
                isSubscription = true,
                fallbackPrice = "$27.99 / yr",
                isBestValue = true,
            ),
            ProSkuOffering(
                productId = PRODUCT_LIFETIME,
                isSubscription = false,
                fallbackPrice = "$49.99 once",
            ),
        )
    }
}
