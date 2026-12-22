package com.codelabs.platform.analytics

interface AnalyticsClient {
    fun logEvent(name: String, params: Map<String, Any> = emptyMap())
    fun logScreen(name: String)
    fun setUserProperty(name: String, value: String?)
}

object NoOpAnalytics : AnalyticsClient {
    override fun logEvent(name: String, params: Map<String, Any>) = Unit

    override fun logScreen(name: String) = Unit

    override fun setUserProperty(name: String, value: String?) = Unit
}
