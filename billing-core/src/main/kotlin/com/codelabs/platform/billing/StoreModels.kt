package com.codelabs.platform.billing

enum class ProductType { IN_APP, SUBSCRIPTION }

data class ProductRef(val id: String, val type: ProductType)

enum class StoreCode {
    OK, USER_CANCELED, SERVICE_UNAVAILABLE, BILLING_UNAVAILABLE, ITEM_UNAVAILABLE,
    ITEM_ALREADY_OWNED, DEVELOPER_ERROR, NETWORK_ERROR, ERROR
}

data class StoreQuery<out T>(val code: StoreCode, val items: List<T> = emptyList()) {
    val isSuccess: Boolean get() = code == StoreCode.OK
}

enum class PurchaseState { UNSPECIFIED, PURCHASED, PENDING }

data class PurchaseObservation(
    val packageName: String,
    val products: List<String>,
    val state: PurchaseState,
    val token: String,
    val acknowledged: Boolean,
    val orderId: String? = null,
    val autoRenewing: Boolean = false,
    val purchaseTimeMs: Long = 0L,
    val obfuscatedAccountId: String? = null,
    val obfuscatedProfileId: String? = null
) {
    override fun toString() =
        "PurchaseObservation(packageName=$packageName, products=$products, state=$state, acknowledged=$acknowledged)"
}

data class PurchaseUpdate(val code: StoreCode, val purchases: List<PurchaseObservation>)

data class ProductOffer(
    val product: ProductRef,
    val title: String,
    val description: String,
    val formattedPrice: String,
    val currencyCode: String,
    val amountMicros: Long,
    val token: String?,
    val basePlanId: String? = null,
    val offerId: String? = null,
    val period: String? = null,
    val autoRenewing: Boolean = false
) {
    override fun toString() = "ProductOffer(product=$product, basePlanId=$basePlanId, offerId=$offerId)"
}

data class CheckoutRequest(
    val product: ProductRef,
    val offerToken: String?,
    val obfuscatedAccountId: String? = null,
    val obfuscatedProfileId: String? = null
) {
    override fun toString() = "CheckoutRequest(product=$product)"
}
