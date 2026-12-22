package com.codelabs.platform.billing.play

import android.app.Activity
import android.content.Context
import android.os.Looper
import android.os.SystemClock
import androidx.annotation.MainThread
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
import com.android.billingclient.api.acknowledgePurchase
import com.android.billingclient.api.queryProductDetails
import com.android.billingclient.api.queryPurchasesAsync
import com.codelabs.platform.billing.CheckoutRequest
import com.codelabs.platform.billing.ProductOffer
import com.codelabs.platform.billing.ProductRef
import com.codelabs.platform.billing.ProductType
import com.codelabs.platform.billing.PurchaseObservation
import com.codelabs.platform.billing.PurchaseState
import com.codelabs.platform.billing.PurchaseUpdate
import com.codelabs.platform.billing.StoreCode
import com.codelabs.platform.billing.StoreQuery
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

/** Google Play Billing transport. */
class GooglePlayGateway(context: Context, enablePrepaidSubscriptions: Boolean = false) {
    private val connectionMutex = Mutex()
    private val detailsMutex = Mutex()
    private val updates = MutableSharedFlow<PurchaseUpdate>(extraBufferCapacity = 16)
    val purchaseUpdates = updates.asSharedFlow()

    private data class CachedDetails(val details: ProductDetails, val offers: List<ProductOffer>, val fetchedAt: Long)
    private val cache = mutableMapOf<ProductRef, CachedDetails>()
    private var closed = false

    private val listener = PurchasesUpdatedListener { result, purchases ->
        updates.tryEmit(PurchaseUpdate(mapResponseCode(result.responseCode), purchases.orEmpty().map { it.toObservation() }))
    }

    private val client: BillingClient = BillingClient.newBuilder(context.applicationContext)
        .setListener(listener)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder().enableOneTimeProducts().apply {
                if (enablePrepaidSubscriptions) enablePrepaidPlans()
            }.build()
        )
        .enableAutoServiceReconnection()
        .build()

    suspend fun connectIfNeeded(): StoreCode = withContext(Dispatchers.Main.immediate) {
        connectionMutex.withLock {
            if (closed) return@withLock StoreCode.SERVICE_UNAVAILABLE
            if (client.isReady) return@withLock StoreCode.OK
            withTimeoutOrNull(CONNECTION_TIMEOUT_MS) {
                suspendCancellableCoroutine { continuation ->
                    client.startConnection(object : BillingClientStateListener {
                        override fun onBillingSetupFinished(result: BillingResult) {
                            if (continuation.isActive) continuation.resume(mapResponseCode(result.responseCode))
                        }

                        override fun onBillingServiceDisconnected() {
                            if (continuation.isActive) continuation.resume(StoreCode.SERVICE_UNAVAILABLE)
                        }
                    })
                }
            } ?: StoreCode.SERVICE_UNAVAILABLE
        }
    }

    suspend fun queryOffers(products: List<ProductRef>): StoreQuery<ProductOffer> =
        withContext(Dispatchers.Main.immediate) {
            val requested = products.filter { it.id.isNotBlank() }.distinct()
            if (requested.isEmpty()) return@withContext StoreQuery(StoreCode.OK)
            detailsMutex.withLock {
                val connection = connectIfNeeded()
                if (connection != StoreCode.OK) return@withLock StoreQuery(connection)
                requested.forEach(cache::remove)
                val parameters = QueryProductDetailsParams.newBuilder().setProductList(
                    requested.map {
                        QueryProductDetailsParams.Product.newBuilder()
                            .setProductId(it.id)
                            .setProductType(it.type.toPlayType())
                            .build()
                    }
                ).build()
                val result = withTimeoutOrNull(REQUEST_TIMEOUT_MS) { client.queryProductDetails(parameters) }
                    ?: return@withLock StoreQuery(StoreCode.SERVICE_UNAVAILABLE)
                val code = mapResponseCode(result.billingResult.responseCode)
                if (code != StoreCode.OK) return@withLock StoreQuery(code)
                if (closed) return@withLock StoreQuery(StoreCode.SERVICE_UNAVAILABLE)

                val offers = result.productDetailsList.orEmpty().flatMap { details ->
                    val product = requested.firstOrNull {
                        it.id == details.productId && it.type.toPlayType() == details.productType
                    } ?: return@flatMap emptyList()
                    val eligible = details.toOffers(product)
                    cache[product] = CachedDetails(details, eligible, SystemClock.elapsedRealtime())
                    eligible
                }
                StoreQuery(code, offers)
            }
        }

    suspend fun queryOwned(type: ProductType): StoreQuery<PurchaseObservation> {
        val result = queryPurchases(type)
        return StoreQuery(result.code, result.items.map { it.toObservation() })
    }

    /**
     * For client-only non-consumables. Invalid evidence makes the query inconclusive rather than
     * making a previously owned product appear absent. Raw purchase evidence stays in the adapter.
     */
    suspend fun queryVerifiedInApp(
        product: ProductRef,
        verifier: GooglePlayPurchaseSignatureVerifier
    ): StoreQuery<PurchaseObservation> {
        require(product.type == ProductType.IN_APP)
        val result = queryPurchases(product.type)
        if (!result.isSuccess) return StoreQuery(result.code)
        return withContext(Dispatchers.Default) {
            val candidates = result.items.filter { purchase ->
                purchase.productsList.any { it.productId == product.id }
            }
            if (candidates.any { !verifier.verifies(it.originalJson, it.signature) }) {
                return@withContext StoreQuery(StoreCode.ERROR)
            }
            StoreQuery(StoreCode.OK, candidates.map { it.toObservation() })
        }
    }

    private suspend fun queryPurchases(type: ProductType): StoreQuery<Purchase> =
        withContext(Dispatchers.Main.immediate) {
            val connection = connectIfNeeded()
            if (connection != StoreCode.OK) return@withContext StoreQuery(connection)
            val params = QueryPurchasesParams.newBuilder().setProductType(type.toPlayType()).build()
            val result = withTimeoutOrNull(REQUEST_TIMEOUT_MS) { client.queryPurchasesAsync(params) }
                ?: return@withContext StoreQuery(StoreCode.SERVICE_UNAVAILABLE)
            val code = mapResponseCode(result.billingResult.responseCode)
            StoreQuery(code, if (code == StoreCode.OK) result.purchasesList else emptyList())
        }

    @MainThread
    fun launch(activity: Activity, request: CheckoutRequest): StoreCode {
        if (Looper.myLooper() != Looper.getMainLooper() || activity.isFinishing || activity.isDestroyed) {
            return StoreCode.DEVELOPER_ERROR
        }
        if (closed || !client.isReady) return StoreCode.SERVICE_UNAVAILABLE
        val cached = cache[request.product]?.takeIf {
            SystemClock.elapsedRealtime() - it.fetchedAt < OFFER_CACHE_MS
        } ?: return StoreCode.ITEM_UNAVAILABLE
        val offer = cached.offers.firstOrNull { it.token == request.offerToken }
            ?: return StoreCode.ITEM_UNAVAILABLE
        val detailsParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(cached.details)
            .apply { offer.token?.let(::setOfferToken) }
            .build()
        val flow = BillingFlowParams.newBuilder().setProductDetailsParamsList(listOf(detailsParams)).apply {
            request.obfuscatedAccountId?.let(::setObfuscatedAccountId)
            request.obfuscatedProfileId?.let(::setObfuscatedProfileId)
        }.build()
        return mapResponseCode(client.launchBillingFlow(activity, flow).responseCode)
    }

    /**
     * Only clients responsible for verified local non-consumables should call this method.
     * Server-owned purchase pipelines must acknowledge on the server.
     */
    suspend fun acknowledge(token: String): StoreCode = withContext(Dispatchers.Main.immediate) {
        if (token.isBlank()) return@withContext StoreCode.DEVELOPER_ERROR
        val connection = connectIfNeeded()
        if (connection != StoreCode.OK) return@withContext connection
        val params = AcknowledgePurchaseParams.newBuilder().setPurchaseToken(token).build()
        val result = withTimeoutOrNull(REQUEST_TIMEOUT_MS) { client.acknowledgePurchase(params) }
            ?: return@withContext StoreCode.SERVICE_UNAVAILABLE
        mapResponseCode(result.responseCode)
    }

    fun close() {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            closeOnMain()
        } else {
            android.os.Handler(Looper.getMainLooper()).post(::closeOnMain)
        }
    }

    private fun closeOnMain() {
        if (closed) return
        closed = true
        cache.clear()
        client.endConnection()
    }

    private fun ProductDetails.toOffers(product: ProductRef): List<ProductOffer> =
        when (product.type) {
            ProductType.IN_APP -> {
                val list = oneTimePurchaseOfferDetailsList.orEmpty()
                    .ifEmpty { listOfNotNull(oneTimePurchaseOfferDetails) }
                list.filter { it.formattedPrice.isNotBlank() }.map {
                    ProductOffer(product, title, description, it.formattedPrice, it.priceCurrencyCode,
                        it.priceAmountMicros, it.offerToken?.takeIf(String::isNotBlank), offerId = it.offerId)
                }
            }
            ProductType.SUBSCRIPTION -> subscriptionOfferDetails.orEmpty().mapNotNull { offer ->
                val phase = offer.pricingPhases.pricingPhaseList.lastOrNull() ?: return@mapNotNull null
                if (phase.formattedPrice.isBlank()) return@mapNotNull null
                ProductOffer(product, title, description, phase.formattedPrice, phase.priceCurrencyCode,
                    phase.priceAmountMicros, offer.offerToken, offer.basePlanId, offer.offerId,
                    phase.billingPeriod, phase.recurrenceMode != ProductDetails.RecurrenceMode.NON_RECURRING)
            }
        }

    private fun Purchase.toObservation() = PurchaseObservation(
        packageName = packageName,
        products = productsList.map { it.productId },
        state = when (purchaseState) {
            Purchase.PurchaseState.PURCHASED -> PurchaseState.PURCHASED
            Purchase.PurchaseState.PENDING -> PurchaseState.PENDING
            else -> PurchaseState.UNSPECIFIED
        },
        token = purchaseToken,
        acknowledged = isAcknowledged,
        orderId = orderId,
        autoRenewing = productsList.any { it.isAutoRenewing == true },
        purchaseTimeMs = purchaseTime,
        obfuscatedAccountId = accountIdentifiers?.obfuscatedAccountId,
        obfuscatedProfileId = accountIdentifiers?.obfuscatedProfileId
    )

    companion object {
        private const val CONNECTION_TIMEOUT_MS = 10_000L
        private const val REQUEST_TIMEOUT_MS = 15_000L
        private const val OFFER_CACHE_MS = 5 * 60_000L

        fun mapResponseCode(code: Int): StoreCode = when (code) {
            BillingClient.BillingResponseCode.OK -> StoreCode.OK
            BillingClient.BillingResponseCode.USER_CANCELED -> StoreCode.USER_CANCELED
            BillingClient.BillingResponseCode.SERVICE_UNAVAILABLE,
            BillingClient.BillingResponseCode.SERVICE_DISCONNECTED,
            -3 -> StoreCode.SERVICE_UNAVAILABLE
            BillingClient.BillingResponseCode.BILLING_UNAVAILABLE,
            BillingClient.BillingResponseCode.FEATURE_NOT_SUPPORTED -> StoreCode.BILLING_UNAVAILABLE
            BillingClient.BillingResponseCode.ITEM_UNAVAILABLE -> StoreCode.ITEM_UNAVAILABLE
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> StoreCode.ITEM_ALREADY_OWNED
            BillingClient.BillingResponseCode.DEVELOPER_ERROR -> StoreCode.DEVELOPER_ERROR
            BillingClient.BillingResponseCode.NETWORK_ERROR -> StoreCode.NETWORK_ERROR
            else -> StoreCode.ERROR
        }
    }
}

private fun ProductType.toPlayType(): String = when (this) {
    ProductType.IN_APP -> BillingClient.ProductType.INAPP
    ProductType.SUBSCRIPTION -> BillingClient.ProductType.SUBS
}
