package com.codelabs.platform.analytics.firebase

import android.os.Bundle
import com.codelabs.platform.analytics.AnalyticsClient
import com.google.firebase.analytics.FirebaseAnalytics

class FirebaseAnalyticsClient(
    private val firebaseAnalytics: FirebaseAnalytics,
) : AnalyticsClient {

    override fun logEvent(name: String, params: Map<String, Any>) {
        val mapped = mapParams(params)
        if (mapped.isEmpty()) {
            firebaseAnalytics.logEvent(name, null)
            return
        }
        val bundle = Bundle(mapped.size)
        for ((key, param) in mapped) {
            when (param) {
                is BundleParam.LongParam -> bundle.putLong(key, param.value)
                is BundleParam.DoubleParam -> bundle.putDouble(key, param.value)
                is BundleParam.StringParam -> bundle.putString(key, param.value)
            }
        }
        firebaseAnalytics.logEvent(name, bundle.takeUnless { it.isEmpty })
    }

    override fun logScreen(name: String) {
        val bundle = Bundle(2).apply {
            putString(FirebaseAnalytics.Param.SCREEN_NAME, name)
            putString(FirebaseAnalytics.Param.SCREEN_CLASS, name)
        }
        firebaseAnalytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, bundle)
    }

    override fun setUserProperty(name: String, value: String?) {
        firebaseAnalytics.setUserProperty(name, value)
    }
}

internal sealed interface BundleParam {
    data class LongParam(val value: Long) : BundleParam
    data class DoubleParam(val value: Double) : BundleParam
    data class StringParam(val value: String) : BundleParam
}

internal fun toBundleParam(value: Any): BundleParam? = when (value) {
    is Int -> BundleParam.LongParam(value.toLong())
    is Long -> BundleParam.LongParam(value)
    is Float -> value.toDouble().takeIf { it.isFinite() }?.let(BundleParam::DoubleParam)
    is Double -> value.takeIf { it.isFinite() }?.let(BundleParam::DoubleParam)
    is Boolean -> BundleParam.StringParam(value.toString())
    is String -> BundleParam.StringParam(value)
    else -> null
}

internal fun mapParams(params: Map<String, Any>): Map<String, BundleParam> {
    if (params.isEmpty()) return emptyMap()
    val mapped = LinkedHashMap<String, BundleParam>(params.size)
    for ((key, value) in params) {
        toBundleParam(value)?.let { mapped[key] = it }
    }
    return mapped
}
