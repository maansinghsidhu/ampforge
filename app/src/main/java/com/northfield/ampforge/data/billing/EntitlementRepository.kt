package com.northfield.ampforge.data.billing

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
import com.northfield.ampforge.BuildConfig
import com.northfield.ampforge.data.local.AppPreferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTier {
    FREE,
    PRO,
}

sealed class BillingStatus {
    data object Idle : BillingStatus()
    data object Connecting : BillingStatus()
    data class Pending(val productId: String) : BillingStatus()
    data class Error(val message: String) : BillingStatus()
    data class Restored(val active: Boolean) : BillingStatus()
}

data class ProSkuOption(
    val productId: String,
    val title: String,
    val fallbackPrice: String,
    val formattedPrice: String,
    val billingCycleLabel: String,
    val isSubscription: Boolean,
    val isBestValue: Boolean,
    val productDetails: ProductDetails? = null,
    val offerToken: String? = null,
)

object AmpForgeProducts {
    const val PRO_MONTHLY = "ampforge_pro_monthly"
    const val PRO_YEARLY = "ampforge_pro_yearly"
    const val PRO_LIFETIME = "ampforge_pro_lifetime"

    val subscriptionIds = listOf(PRO_MONTHLY, PRO_YEARLY)
    val inAppIds = listOf(PRO_LIFETIME)
}

interface EntitlementRepository {
    val tier: StateFlow<AppTier>
    val proPreviewEnabled: StateFlow<Boolean>
    val billingStatus: StateFlow<BillingStatus>
    val catalog: StateFlow<List<ProSkuOption>>
    val isPlayBillingConnected: StateFlow<Boolean>

    fun start()
    fun refreshPurchasesOnResume()
    fun restorePurchases()
    fun launchPurchase(activity: Activity, productId: String)
    suspend fun setProPreviewEnabled(enabled: Boolean)
}

/**
 * Google Play Billing Library v8.0.0 entitlement manager with ON_RESUME purchase
 * reconciliation, pending-transaction safety, and offline QA Pro Preview switch.
 */
class PlayEntitlementRepository(
    context: Context,
    private val prefs: AppPreferencesDataStore,
) : EntitlementRepository {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val purchasedPro = MutableStateFlow(false)
    private val previewFlow = MutableStateFlow(false)
    private val _billingStatus = MutableStateFlow<BillingStatus>(BillingStatus.Idle)
    private val _isPlayBillingConnected = MutableStateFlow(false)
    private val _catalog = MutableStateFlow(defaultCatalog())

    override val billingStatus: StateFlow<BillingStatus> = _billingStatus.asStateFlow()
    override val proPreviewEnabled: StateFlow<Boolean> = previewFlow.asStateFlow()
    override val isPlayBillingConnected: StateFlow<Boolean> = _isPlayBillingConnected.asStateFlow()
    override val catalog: StateFlow<List<ProSkuOption>> = _catalog.asStateFlow()

    override val tier: StateFlow<AppTier> = combine(purchasedPro, previewFlow) { bought, preview ->
        if (bought || (BuildConfig.DEBUG && preview)) AppTier.PRO else AppTier.FREE
    }.stateIn(scope, SharingStarted.Eagerly, AppTier.FREE)

    private val purchasesUpdatedListener = PurchasesUpdatedListener { result, purchases ->
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> handlePurchases(purchases.orEmpty())
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _billingStatus.value = BillingStatus.Idle
            }
            else -> {
                _billingStatus.value = BillingStatus.Error(
                    result.debugMessage.ifBlank { "Play Billing error (${result.responseCode})" },
                )
            }
        }
    }

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(purchasesUpdatedListener)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build(),
        )
        .enableAutoServiceReconnection()
        .build()

    init {
        scope.launch {
            prefs.preferencesFlow.collect { userPrefs ->
                previewFlow.value = userPrefs.proPreviewEnabled
            }
        }
    }

    override fun start() {
        if (billingClient.isReady) {
            queryCatalogAndPurchases()
            return
        }
        _billingStatus.value = BillingStatus.Connecting
        runCatching {
            billingClient.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(billingResult: BillingResult) {
                        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                            _isPlayBillingConnected.value = true
                            _billingStatus.value = BillingStatus.Idle
                            queryCatalogAndPurchases()
                        } else {
                            _isPlayBillingConnected.value = false
                            _billingStatus.value = BillingStatus.Idle
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        _isPlayBillingConnected.value = false
                    }
                },
            )
        }.onFailure {
            _isPlayBillingConnected.value = false
            _billingStatus.value = BillingStatus.Idle
        }
    }

    override fun refreshPurchasesOnResume() {
        if (billingClient.isReady) {
            queryActivePurchases(announceRestore = false)
        } else {
            start()
        }
    }

    override fun restorePurchases() {
        if (!billingClient.isReady) {
            start()
            _billingStatus.value = BillingStatus.Error("Google Play Store unavailable offline. Use Pro Preview for QA.")
            return
        }
        queryActivePurchases(announceRestore = true)
    }

    override fun launchPurchase(activity: Activity, productId: String) {
        val option = _catalog.value.firstOrNull { it.productId == productId }
        val details = option?.productDetails
        if (!billingClient.isReady || details == null) {
            _billingStatus.value = BillingStatus.Error(
                "Google Play Billing is unavailable in this environment.",
            )
            return
        }
        if (option.isSubscription && option.offerToken.isNullOrBlank()) {
            _billingStatus.value = BillingStatus.Error(
                "Subscription offer is currently unavailable in Google Play.",
            )
            return
        }
        val pdParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
            .apply {
                option.offerToken?.let { setOfferToken(it) }
            }
            .build()
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(pdParams))
            .build()
        billingClient.launchBillingFlow(activity, flowParams)
    }

    override suspend fun setProPreviewEnabled(enabled: Boolean) {
        if (!BuildConfig.DEBUG) return
        previewFlow.value = enabled
        prefs.setProPreviewEnabled(enabled)
    }

    companion object {
        @Volatile
        private var instance: PlayEntitlementRepository? = null

        fun getInstance(
            context: Context,
            prefs: AppPreferencesDataStore,
        ): PlayEntitlementRepository =
            instance ?: synchronized(this) {
                instance ?: PlayEntitlementRepository(context.applicationContext, prefs).also { instance = it }
            }
    }

    private fun queryCatalogAndPurchases() {
        queryProducts(AmpForgeProducts.subscriptionIds, BillingClient.ProductType.SUBS)
        queryProducts(AmpForgeProducts.inAppIds, BillingClient.ProductType.INAPP)
        queryActivePurchases(announceRestore = false)
    }

    private fun queryProducts(ids: List<String>, productType: String) {
        val products = ids.map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(productType)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(products)
            .build()

        billingClient.queryProductDetailsAsync(params) { result, productDetailsResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                val list = productDetailsResult.productDetailsList
                mergeProductDetails(list)
            }
        }
    }

    private fun mergeProductDetails(detailsList: List<ProductDetails>) {
        if (detailsList.isEmpty()) return
        val byId = detailsList.associateBy { it.productId }
        _catalog.update { current ->
            current.map { existing ->
                val details = byId[existing.productId] ?: return@map existing
                if (existing.isSubscription) {
                    val offer = details.subscriptionOfferDetails?.firstOrNull()
                    val formatted = offer?.pricingPhases?.pricingPhaseList?.lastOrNull()?.formattedPrice
                        ?: existing.fallbackPrice
                    existing.copy(
                        formattedPrice = formatted,
                        productDetails = details,
                        offerToken = offer?.offerToken,
                    )
                } else {
                    val formatted = details.oneTimePurchaseOfferDetails?.formattedPrice ?: existing.fallbackPrice
                    existing.copy(
                        formattedPrice = formatted,
                        productDetails = details,
                    )
                }
            }
        }
    }

    private fun queryActivePurchases(announceRestore: Boolean) {
        val subsParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        val inAppParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        billingClient.queryPurchasesAsync(subsParams) { subsRes, subsPurchases ->
            billingClient.queryPurchasesAsync(inAppParams) { inAppRes, inAppPurchases ->
                val all = mutableListOf<Purchase>()
                if (subsRes.responseCode == BillingClient.BillingResponseCode.OK) all.addAll(subsPurchases)
                if (inAppRes.responseCode == BillingClient.BillingResponseCode.OK) all.addAll(inAppPurchases)
                handlePurchases(all)
                if (announceRestore) {
                    _billingStatus.value = BillingStatus.Restored(purchasedPro.value)
                }
            }
        }
    }

    private fun handlePurchases(purchases: List<Purchase>) {
        var activePro = false
        var pendingProductId: String? = null

        for (purchase in purchases) {
            val matchesPro = purchase.products.any {
                it == AmpForgeProducts.PRO_MONTHLY ||
                    it == AmpForgeProducts.PRO_YEARLY ||
                    it == AmpForgeProducts.PRO_LIFETIME
            }
            if (!matchesPro) continue

            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    activePro = true
                    if (!purchase.isAcknowledged) {
                        val ack = AcknowledgePurchaseParams.newBuilder()
                            .setPurchaseToken(purchase.purchaseToken)
                            .build()
                        billingClient.acknowledgePurchase(ack) { }
                    }
                }
                Purchase.PurchaseState.PENDING -> {
                    pendingProductId = purchase.products.firstOrNull()
                }
                else -> Unit
            }
        }

        purchasedPro.value = activePro
        if (!activePro && pendingProductId != null) {
            _billingStatus.value = BillingStatus.Pending(pendingProductId)
        } else if (activePro) {
            _billingStatus.value = BillingStatus.Idle
        }
    }

    private fun defaultCatalog(): List<ProSkuOption> = listOf(
        ProSkuOption(
            productId = AmpForgeProducts.PRO_YEARLY,
            title = "AmpForge Pro Annual",
            fallbackPrice = "$34.99",
            formattedPrice = "$34.99",
            billingCycleLabel = "/year",
            isSubscription = true,
            isBestValue = true,
        ),
        ProSkuOption(
            productId = AmpForgeProducts.PRO_MONTHLY,
            title = "AmpForge Pro Monthly",
            fallbackPrice = "$4.99",
            formattedPrice = "$4.99",
            billingCycleLabel = "/month",
            isSubscription = true,
            isBestValue = false,
        ),
        ProSkuOption(
            productId = AmpForgeProducts.PRO_LIFETIME,
            title = "AmpForge Pro Lifetime",
            fallbackPrice = "$69.99",
            formattedPrice = "$69.99",
            billingCycleLabel = "one-time",
            isSubscription = false,
            isBestValue = false,
        ),
    )
}
