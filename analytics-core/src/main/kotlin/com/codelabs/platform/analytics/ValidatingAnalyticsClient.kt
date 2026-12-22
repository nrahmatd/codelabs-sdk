package com.codelabs.platform.analytics

import java.util.Locale

/**
 * Validates and normalizes analytics calls against GA4 and Firebase Android SDK limits
 * before delegating. Invalid calls are dropped and reported through [onViolation] without
 * throwing and without including parameter values, user property values, or screen names
 * in violation messages.
 *
 * Identifier validation enforces ASCII `^[A-Za-z][A-Za-z0-9_]*$` to match the Firebase
 * Android SDK contract (stricter than the broader Unicode rules documented for GA4 web).
 *
 * `RESERVED_EVENT_NAMES` reflects the mobile (Android and iOS) reserved event list from
 * GA4 plus names blocked by `firebase-analytics` 24.0.0; web-only enhanced-measurement
 * events and names like `ad_impression` or `view_search_results` are allowed.
 * `RESERVED_PARAM_NAMES` intentionally omits `currency` because GA4 only reserves it as
 * a custom dimension or metric name, and Firebase defines `FirebaseAnalytics.Param.CURRENCY`.
 */
class ValidatingAnalyticsClient(
    private val delegate: AnalyticsClient,
    private val onViolation: (String) -> Unit,
) : AnalyticsClient {

    override fun logEvent(name: String, params: Map<String, Any>) {
        val eventViolation = validateEventName(name)
        if (eventViolation != null) {
            onViolation(eventViolation)
            return
        }

        if (params.size > MAX_PARAMS_PER_EVENT) {
            onViolation("Event parameter count exceeds maximum of $MAX_PARAMS_PER_EVENT.")
            return
        }

        val normalizedParams = LinkedHashMap<String, Any>(params.size)
        for ((key, value) in params) {
            val keyViolation = validateParamName(key)
            if (keyViolation != null) {
                onViolation(keyViolation)
                return
            }

            val normalizedValue = normalizeParamValue(key, value)
            if (normalizedValue == null) {
                return
            }
            normalizedParams[key] = normalizedValue
        }

        delegate.logEvent(name, normalizedParams)
    }

    override fun logScreen(name: String) {
        if (name.isBlank()) {
            onViolation("Screen name must not be blank.")
            return
        }
        if (name.length > MAX_PARAM_VALUE_LENGTH) {
            onViolation("Screen name exceeds maximum length of $MAX_PARAM_VALUE_LENGTH characters.")
            return
        }
        delegate.logScreen(name)
    }

    override fun setUserProperty(name: String, value: String?) {
        val nameViolation = validateUserPropertyName(name)
        if (nameViolation != null) {
            onViolation(nameViolation)
            return
        }
        if (value != null && value.length > MAX_USER_PROPERTY_VALUE_LENGTH) {
            onViolation(
                "User property '$name' value exceeds maximum length of $MAX_USER_PROPERTY_VALUE_LENGTH characters.",
            )
            return
        }
        delegate.setUserProperty(name, value)
    }

    private fun validateEventName(name: String): String? {
        if (name.isEmpty()) {
            return "Event name must not be empty."
        }
        if (name.length > MAX_EVENT_NAME_LENGTH) {
            return "Event name exceeds maximum length of $MAX_EVENT_NAME_LENGTH characters."
        }
        val normalized = name.lowercase(Locale.ROOT)
        val reservedPrefix = EVENT_RESERVED_PREFIXES.firstOrNull { normalized.startsWith(it) }
        if (reservedPrefix != null) {
            return "Event name must not start with reserved prefix '$reservedPrefix'."
        }
        if (!IDENTIFIER_REGEX.matches(name)) {
            return "Event name must match ASCII pattern ^[A-Za-z][A-Za-z0-9_]*$."
        }
        if (normalized == "screen_view") {
            return "Event 'screen_view' must not be sent via logEvent; use logScreen instead."
        }
        if (normalized == "in_app_purchase") {
            return "Event 'in_app_purchase' must not be logged manually to avoid double-counting revenue."
        }
        if (normalized in RESERVED_EVENT_NAMES) {
            return "Reserved event name '$normalized' is not allowed."
        }
        return null
    }

    private fun validateParamName(name: String): String? {
        if (name.isEmpty()) {
            return "Parameter name must not be empty."
        }
        if (name.length > MAX_PARAM_NAME_LENGTH) {
            return "Parameter name exceeds maximum length of $MAX_PARAM_NAME_LENGTH characters."
        }
        val normalized = name.lowercase(Locale.ROOT)
        val reservedPrefix = PARAM_RESERVED_PREFIXES.firstOrNull { normalized.startsWith(it) }
        if (reservedPrefix != null) {
            return "Parameter name must not start with reserved prefix '$reservedPrefix'."
        }
        if (!IDENTIFIER_REGEX.matches(name)) {
            return "Parameter name must match ASCII pattern ^[A-Za-z][A-Za-z0-9_]*$."
        }
        if (normalized in RESERVED_PARAM_NAMES) {
            return "Reserved parameter name '$normalized' is not allowed."
        }
        return null
    }

    private fun validateUserPropertyName(name: String): String? {
        if (name.isEmpty()) {
            return "User property name must not be empty."
        }
        if (name.length > MAX_USER_PROPERTY_NAME_LENGTH) {
            return "User property name exceeds maximum length of $MAX_USER_PROPERTY_NAME_LENGTH characters."
        }
        val normalized = name.lowercase(Locale.ROOT)
        val reservedPrefix = USER_PROPERTY_RESERVED_PREFIXES.firstOrNull { normalized.startsWith(it) }
        if (reservedPrefix != null) {
            return "User property name must not start with reserved prefix '$reservedPrefix'."
        }
        if (!IDENTIFIER_REGEX.matches(name)) {
            return "User property name must match ASCII pattern ^[A-Za-z][A-Za-z0-9_]*$."
        }
        if (normalized in RESERVED_USER_PROPERTY_NAMES) {
            return "Reserved user property name '$normalized' is not allowed."
        }
        return null
    }

    private fun normalizeParamValue(key: String, value: Any): Any? = when (value) {
        is Int -> value.toLong()
        is Long -> value
        is Float -> {
            val asDouble = value.toDouble()
            if (!asDouble.isFinite()) {
                onViolation("Parameter '$key' must be a finite number.")
                null
            } else {
                asDouble
            }
        }

        is Double -> {
            if (!value.isFinite()) {
                onViolation("Parameter '$key' must be a finite number.")
                null
            } else {
                value
            }
        }

        is Boolean -> value.toString()
        is String -> {
            val maxLength = maxParamValueLengthFor(key)
            if (value.length > maxLength) {
                onViolation("Parameter '$key' value exceeds maximum length of $maxLength characters.")
                null
            } else {
                value
            }
        }

        else -> {
            onViolation("Parameter '$key' has an unsupported value type.")
            null
        }
    }

    private fun maxParamValueLengthFor(key: String): Int =
        PARAM_VALUE_LENGTH_EXCEPTIONS[key.lowercase(Locale.ROOT)] ?: MAX_PARAM_VALUE_LENGTH

    private companion object {
        const val MAX_EVENT_NAME_LENGTH = 40
        const val MAX_PARAM_NAME_LENGTH = 40
        const val MAX_PARAMS_PER_EVENT = 25
        const val MAX_PARAM_VALUE_LENGTH = 100
        const val MAX_USER_PROPERTY_NAME_LENGTH = 24
        const val MAX_USER_PROPERTY_VALUE_LENGTH = 36

        val IDENTIFIER_REGEX = Regex("\\A[A-Za-z][A-Za-z0-9_]*\\z")

        val PARAM_VALUE_LENGTH_EXCEPTIONS = mapOf(
            "page_title" to 300,
            "page_referrer" to 420,
            "page_location" to 1000,
        )

        val EVENT_RESERVED_PREFIXES = listOf("_", "firebase_", "ga_", "google_", "gtag", "query_id")
        val PARAM_RESERVED_PREFIXES = listOf("_", "firebase_", "ga_", "google_", "gtag")
        val USER_PROPERTY_RESERVED_PREFIXES = listOf("_", "firebase_", "ga_", "google_", "gtag")

        val RESERVED_EVENT_NAMES = setOf(
            "ad_activeview",
            "ad_click",
            "ad_exposure",
            "ad_query",
            "ad_reward",
            "adunit_exposure",
            "app_background",
            "app_clear_data",
            "app_exception",
            "app_install",
            "app_remove",
            "app_store_refund",
            "app_store_subscription_cancel",
            "app_store_subscription_convert",
            "app_store_subscription_renew",
            "app_update",
            "app_upgrade",
            "dynamic_link_app_open",
            "dynamic_link_app_update",
            "dynamic_link_first_open",
            "error",
            "first_open",
            "first_visit",
            "notification_dismiss",
            "notification_foreground",
            "notification_open",
            "notification_receive",
            "notification_send",
            "os_update",
            "session_start",
            "session_start_with_rollout",
            "user_engagement",
        )

        val RESERVED_PARAM_NAMES = setOf(
            "cid",
            "customer_id",
            "customerid",
            "dclid",
            "gclid",
            "session_id",
            "sessionid",
            "sfmc_id",
            "sid",
            "srsltid",
            "uid",
            "user_id",
            "userid",
        )

        val RESERVED_USER_PROPERTY_NAMES = setOf(
            "cid",
            "customer_id",
            "customerid",
            "first_open_after_install",
            "first_open_time",
            "first_visit_time",
            "google_allow_ad_personalization_signals",
            "last_advertising_id_reset",
            "last_deep_link_referrer",
            "last_gclid",
            "lifetime_user_engagement",
            "non_personalized_ads",
            "session_id",
            "session_number",
            "sessionid",
            "sfmc_id",
            "sid",
            "uid",
            "user_id",
            "userid",
        )
    }
}
