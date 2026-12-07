package com.glowkit.themes.billing

import android.app.Activity
import android.content.Context
import android.util.Log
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Google Play subscription ("Premium").
 * GUESS: product ids below. Create subscriptions with these exact ids in Play Console
 * (Monetize > Subscriptions), or change the ids here to match yours.
 */
object Products {
    const val MONTHLY = "premium_monthly"
    const val YEARLY = "premium_yearly"
    val all = listOf(MONTHLY, YEARLY)
}

data class Plan(val productId: String, val title: String, val price: String, val details: ProductDetails)

class BillingManager(context: Context) : PurchasesUpdatedListener {
    private val _premium = MutableStateFlow(false)
    val premium: StateFlow<Boolean> = _premium

    private val _plans = MutableStateFlow<List<Plan>>(emptyList())
    /** Empty until the app is set up in Play Console and installed from Play. */
    val plans: StateFlow<List<Plan>> = _plans

    private val _status = MutableStateFlow("Connecting to Google Play…")
    val status: StateFlow<String> = _status

    private val client: BillingClient = BillingClient.newBuilder(context)
        .setListener(this)
        .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
        .enableAutoServiceReconnection()
        .build()

    fun start() {
        client.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    _status.value = ""
                    loadPlans()
                    refreshPurchases()
                } else {
                    _status.value = "Google Play billing isn't available (${result.debugMessage})."
                }
            }
            override fun onBillingServiceDisconnected() { /* auto reconnect is on */ }
        })
    }

    private fun loadPlans() {
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(Products.all.map {
                QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(it)
                    .setProductType(BillingClient.ProductType.SUBS)
                    .build()
            }).build()
        client.queryProductDetailsAsync(params) { result, details ->
            if (result.responseCode != BillingClient.BillingResponseCode.OK) {
                _status.value = "Couldn't load plans (${result.debugMessage})."
                return@queryProductDetailsAsync
            }
            val list = details.productDetailsList.mapNotNull { pd ->
                val phase = pd.subscriptionOfferDetails?.firstOrNull()
                    ?.pricingPhases?.pricingPhaseList?.lastOrNull() ?: return@mapNotNull null
                Plan(pd.productId, pd.name, phase.formattedPrice, pd)
            }.sortedBy { Products.all.indexOf(it.productId) }
            _plans.value = list
            if (list.isEmpty()) _status.value = "Plans aren't set up yet in Play Console."
        }
    }

    /** Also acts as "Restore purchases". */
    fun refreshPurchases() {
        client.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.SUBS).build()
        ) { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) handle(purchases)
        }
    }

    fun buy(activity: Activity, plan: Plan) {
        val offer = plan.details.subscriptionOfferDetails?.firstOrNull() ?: return
        val flow = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(
                BillingFlowParams.ProductDetailsParams.newBuilder()
                    .setProductDetails(plan.details)
                    .setOfferToken(offer.offerToken)
                    .build()
            )).build()
        client.launchBillingFlow(activity, flow)
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: MutableList<Purchase>?) {
        if (result.responseCode == BillingClient.BillingResponseCode.OK && purchases != null) handle(purchases)
        else Log.i(TAG, "Purchase result ${result.responseCode}: ${result.debugMessage}")
    }

    private fun handle(purchases: List<Purchase>) {
        val active = purchases.filter {
            it.purchaseState == Purchase.PurchaseState.PURCHASED && it.products.any { p -> p in Products.all }
        }
        _premium.value = active.isNotEmpty()
        // Purchases must be acknowledged within 3 days or Google refunds them.
        active.filterNot { it.isAcknowledged }.forEach { p ->
            client.acknowledgePurchase(
                AcknowledgePurchaseParams.newBuilder().setPurchaseToken(p.purchaseToken).build()
            ) { r -> Log.i(TAG, "Acknowledge: ${r.responseCode}") }
        }
    }

    companion object { private const val TAG = "Billing" }
}
