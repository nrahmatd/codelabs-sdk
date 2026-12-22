package com.codelabs.platform.analytics

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidatingAnalyticsClientTest {

    private class RecordingAnalyticsClient : AnalyticsClient {
        data class RecordedEvent(val name: String, val params: Map<String, Any>)
        data class RecordedUserProperty(val name: String, val value: String?)

        val events = mutableListOf<RecordedEvent>()
        val screens = mutableListOf<String>()
        val userProperties = mutableListOf<RecordedUserProperty>()

        override fun logEvent(name: String, params: Map<String, Any>) {
            events += RecordedEvent(name, params)
        }

        override fun logScreen(name: String) {
            screens += name
        }

        override fun setUserProperty(name: String, value: String?) {
            userProperties += RecordedUserProperty(name, value)
        }
    }

    private fun newFixture(): Triple<RecordingAnalyticsClient, MutableList<String>, ValidatingAnalyticsClient> {
        val delegate = RecordingAnalyticsClient()
        val violations = mutableListOf<String>()
        val client = ValidatingAnalyticsClient(delegate) { violations += it }
        return Triple(delegate, violations, client)
    }

    @Test
    fun logEvent_acceptsEventNameLength40_rejectsLength41() {
        val (delegate, violations, client) = newFixture()
        val validName = "a".repeat(40)
        val tooLongName = "a".repeat(41)

        client.logEvent(validName)
        client.logEvent(tooLongName)

        assertEquals(listOf(validName), delegate.events.map { it.name })
        assertEquals(1, violations.size)
    }

    @Test
    fun logEvent_rejectsInvalidEventNames() {
        val (delegate, violations, client) = newFixture()
        val invalidNames = listOf(
            "",
            "1event",
            "_event",
            "has space",
            "has-hyphen",
            "event\n",
            "café",
            "évent",
        )

        invalidNames.forEach { client.logEvent(it) }

        assertTrue(delegate.events.isEmpty())
        assertEquals(invalidNames.size, violations.size)
    }

    @Test
    fun logEvent_rejectsReservedEventPrefixesAndNames() {
        val (delegate, violations, client) = newFixture()
        val reservedPrefixes = listOf(
            "_custom",
            "firebase_custom",
            "ga_custom",
            "google_custom",
            "gtag_custom",
            "gtag",
            "query_id_custom",
            "FIREBASE_upper",
        )
        val reservedEvents = listOf(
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
            "screen_view",
            "in_app_purchase",
            "SCREEN_VIEW",
        )

        (reservedPrefixes + reservedEvents).forEach { client.logEvent(it) }

        assertTrue(delegate.events.isEmpty())
        assertEquals(reservedPrefixes.size + reservedEvents.size, violations.size)
        assertTrue(violations.any { it.contains("screen_view") && it.contains("logScreen") })
        assertTrue(violations.any { it.contains("in_app_purchase") })
    }

    @Test
    fun logEvent_acceptsAllowedOfficialFirebaseEventsAndCurrencyParam() {
        val (delegate, violations, client) = newFixture()

        client.logEvent("ad_impression")
        client.logEvent("view_search_results", mapOf("currency" to "USD"))

        assertTrue(violations.isEmpty())
        assertEquals(
            listOf(
                RecordingAnalyticsClient.RecordedEvent("ad_impression", emptyMap()),
                RecordingAnalyticsClient.RecordedEvent(
                    "view_search_results",
                    mapOf("currency" to "USD"),
                ),
            ),
            delegate.events,
        )
    }

    @Test
    fun logEvent_accepts25Params_rejects26Params() {
        val (delegate, violations, client) = newFixture()
        val params25 = (1..25).associate { "p$it" to it }
        val params26 = (1..26).associate { "p$it" to it }

        client.logEvent("valid_event", params25)
        client.logEvent("valid_event", params26)

        assertEquals(1, delegate.events.size)
        assertEquals(25, delegate.events.single().params.size)
        assertEquals(1, violations.size)
    }

    @Test
    fun logEvent_acceptsParamNameLength40_rejectsInvalidAndReservedParamNames() {
        val (delegate, violations, client) = newFixture()
        val validParam = "k".repeat(40)
        client.logEvent("valid_event", mapOf(validParam to "ok"))
        assertEquals(1, delegate.events.size)

        val invalidParamNames = listOf(
            "k".repeat(41),
            "",
            "1param",
            "has space",
            "has-hyphen",
            "param\n",
            "naïve",
            "_private",
            "firebase_x",
            "ga_x",
            "google_x",
            "gtag_x",
            "user_id",
            "gclid",
            "session_id",
            "cid",
            "USER_ID",
        )

        invalidParamNames.forEach { paramName ->
            client.logEvent("valid_event", mapOf("good" to "1", paramName to "2"))
        }

        assertEquals(1, delegate.events.size)
        assertEquals(invalidParamNames.size, violations.size)
    }

    @Test
    fun logEvent_normalizesSupportedParamValues() {
        val (delegate, violations, client) = newFixture()

        client.logEvent(
            "normalized_event",
            mapOf(
                "int_val" to 7,
                "long_val" to 42L,
                "float_val" to 1.5f,
                "double_val" to 2.75,
                "bool_true" to true,
                "bool_false" to false,
                "string_val" to "hello",
            ),
        )

        assertTrue(violations.isEmpty())
        val params = delegate.events.single().params
        assertEquals(7L, params["int_val"])
        assertEquals(42L, params["long_val"])
        assertEquals(1.5, params["float_val"])
        assertEquals(2.75, params["double_val"])
        assertEquals("true", params["bool_true"])
        assertEquals("false", params["bool_false"])
        assertEquals("hello", params["string_val"])
    }

    @Test
    fun logEvent_dropsEntireEventForNonFiniteNumbersAndUnsupportedTypes() {
        val (delegate, violations, client) = newFixture()
        class CustomValue

        val badValues: List<Any> = listOf(
            Float.NaN,
            Float.POSITIVE_INFINITY,
            Float.NEGATIVE_INFINITY,
            Double.NaN,
            Double.POSITIVE_INFINITY,
            Double.NEGATIVE_INFINITY,
            listOf("a"),
            1.toByte(),
            2.toShort(),
            CustomValue(),
        )

        badValues.forEach { bad ->
            client.logEvent("valid_event", mapOf("ok" to "value", "bad" to bad))
        }

        assertTrue(delegate.events.isEmpty())
        assertEquals(badValues.size, violations.size)
    }

    @Test
    fun logEvent_enforcesParamValueLengthBoundariesAndExceptions() {
        val (delegate, violations, client) = newFixture()

        client.logEvent(
            "length_ok",
            mapOf(
                "standard" to "s".repeat(100),
                "page_title" to "t".repeat(300),
                "page_referrer" to "r".repeat(420),
                "page_location" to "l".repeat(1000),
            ),
        )
        assertEquals(1, delegate.events.size)
        assertTrue(violations.isEmpty())

        client.logEvent("standard_too_long", mapOf("standard" to "s".repeat(101)))
        client.logEvent("title_too_long", mapOf("page_title" to "t".repeat(301)))
        client.logEvent("referrer_too_long", mapOf("page_referrer" to "r".repeat(421)))
        client.logEvent("location_too_long", mapOf("page_location" to "l".repeat(1001)))

        assertEquals(1, delegate.events.size)
        assertEquals(4, violations.size)
    }

    @Test
    fun logScreen_validatesBlankAndLength100Boundary() {
        val (delegate, violations, client) = newFixture()
        val exact100 = "s".repeat(100)

        client.logScreen("overview")
        client.logScreen(exact100)
        client.logScreen("")
        client.logScreen("   ")
        client.logScreen("s".repeat(101))

        assertEquals(listOf("overview", exact100), delegate.screens)
        assertEquals(3, violations.size)
    }

    @Test
    fun setUserProperty_validatesNameAndValueBoundariesAndAllowsNull() {
        val (delegate, violations, client) = newFixture()
        val name24 = "u".repeat(24)
        val value36 = "v".repeat(36)

        client.setUserProperty(name24, value36)
        client.setUserProperty("is_pro", null)
        assertEquals(2, delegate.userProperties.size)
        assertEquals(value36, delegate.userProperties[0].value)
        assertNull(delegate.userProperties[1].value)

        val invalidNames = listOf(
            "u".repeat(25),
            "",
            "1prop",
            "bad-name",
            "bad space",
            "bad\n",
            "propé",
            "_prop",
            "firebase_prop",
            "ga_prop",
            "google_prop",
            "gtag_prop",
            "first_open_time",
            "last_deep_link_referrer",
            "user_id",
            "session_number",
            "non_personalized_ads",
            "FIRST_OPEN_TIME",
        )
        invalidNames.forEach { client.setUserProperty(it, "ok") }
        client.setUserProperty("valid_prop", "v".repeat(37))

        assertEquals(2, delegate.userProperties.size)
        assertEquals(invalidNames.size + 1, violations.size)
    }

    @Test
    fun violations_neverLeakSecretValuesOrScreenNames() {
        val (_, violations, client) = newFixture()
        val secretParamValue = "SECRET_PARAM_" + "x".repeat(100)
        val secretPropValue = "SECRET_PROP_" + "y".repeat(40)
        val secretScreenName = "SECRET_SCREEN_" + "z".repeat(100)
        class SecretObject {
            override fun toString(): String = "SECRET_OBJECT_VALUE"
        }

        client.logEvent("valid_event", mapOf("label" to secretParamValue))
        client.logEvent("valid_event", mapOf("obj" to SecretObject()))
        client.logEvent("valid_event", mapOf("num" to Double.NaN))
        client.setUserProperty("valid_prop", secretPropValue)
        client.logScreen(secretScreenName)

        assertEquals(5, violations.size)
        violations.forEach { msg ->
            assertFalse(msg.contains("SECRET_PARAM_"))
            assertFalse(msg.contains("SECRET_PROP_"))
            assertFalse(msg.contains("SECRET_SCREEN_"))
            assertFalse(msg.contains("SECRET_OBJECT_VALUE"))
            assertFalse(msg.contains("NaN"))
        }
    }

    @Test
    fun proFunnelHelpers_emitExpectedEventsAndUserProperties() {
        val (delegate, violations, client) = newFixture()

        client.logPaywallView(entryPoint = "top_bar")
        client.logPaywallView(entryPoint = "feature_gate", feature = "csv_export")
        client.logPurchaseClick(entryPoint = "settings_card")
        client.logPurchaseClick(entryPoint = "feature_gate", feature = "fast_ping_monitor")
        client.setProStatus(true)
        client.setProStatus(false)

        assertTrue(violations.isEmpty())
        assertEquals(
            listOf(
                RecordingAnalyticsClient.RecordedEvent(
                    "paywall_view",
                    mapOf("entry_point" to "top_bar", "feature" to "none"),
                ),
                RecordingAnalyticsClient.RecordedEvent(
                    "paywall_view",
                    mapOf("entry_point" to "feature_gate", "feature" to "csv_export"),
                ),
                RecordingAnalyticsClient.RecordedEvent(
                    "purchase_click",
                    mapOf("entry_point" to "settings_card", "feature" to "none"),
                ),
                RecordingAnalyticsClient.RecordedEvent(
                    "purchase_click",
                    mapOf("entry_point" to "feature_gate", "feature" to "fast_ping_monitor"),
                ),
            ),
            delegate.events,
        )
        assertEquals(
            listOf(
                RecordingAnalyticsClient.RecordedUserProperty("is_pro", "true"),
                RecordingAnalyticsClient.RecordedUserProperty("is_pro", "false"),
            ),
            delegate.userProperties,
        )
    }

    @Test
    fun noOpAnalytics_isCallableWithoutThrowing() {
        NoOpAnalytics.logEvent("any_event", mapOf("k" to "v"))
        NoOpAnalytics.logScreen("overview")
        NoOpAnalytics.setUserProperty("is_pro", "false")
        NoOpAnalytics.setUserProperty("is_pro", null)
    }
}
