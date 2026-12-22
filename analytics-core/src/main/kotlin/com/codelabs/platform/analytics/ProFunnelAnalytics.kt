package com.codelabs.platform.analytics

fun AnalyticsClient.logPaywallView(entryPoint: String, feature: String = "none") {
    logEvent(
        name = "paywall_view",
        params = mapOf(
            "entry_point" to entryPoint,
            "feature" to feature,
        ),
    )
}

fun AnalyticsClient.logPurchaseClick(entryPoint: String, feature: String = "none") {
    logEvent(
        name = "purchase_click",
        params = mapOf(
            "entry_point" to entryPoint,
            "feature" to feature,
        ),
    )
}

fun AnalyticsClient.setProStatus(isPro: Boolean) {
    setUserProperty(name = "is_pro", value = isPro.toString())
}
