package com.codelabs.platform.analytics.firebase

import com.codelabs.platform.analytics.AnalyticsClient
import com.codelabs.platform.analytics.ValidatingAnalyticsClient
import com.google.firebase.analytics.FirebaseAnalytics
import java.lang.reflect.Modifier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FirebaseAnalyticsClientTest {

    private class CustomValue

    @Test
    fun toBundleParam_normalizesSupportedPrimitivesAndStrings() {
        assertEquals(BundleParam.LongParam(42L), toBundleParam(42))
        assertEquals(BundleParam.LongParam(9_000_000_000L), toBundleParam(9_000_000_000L))
        assertEquals(BundleParam.DoubleParam(1.5), toBundleParam(1.5f))
        assertEquals(BundleParam.DoubleParam(3.25), toBundleParam(3.25))
        assertEquals(BundleParam.StringParam("true"), toBundleParam(true))
        assertEquals(BundleParam.StringParam("false"), toBundleParam(false))
        assertEquals(BundleParam.StringParam("success"), toBundleParam("success"))
        assertEquals(BundleParam.StringParam(""), toBundleParam(""))
    }

    @Test
    fun toBundleParam_skipsNonFiniteFloatingPointValues() {
        assertNull(toBundleParam(Float.NaN))
        assertNull(toBundleParam(Float.POSITIVE_INFINITY))
        assertNull(toBundleParam(Float.NEGATIVE_INFINITY))
        assertNull(toBundleParam(Double.NaN))
        assertNull(toBundleParam(Double.POSITIVE_INFINITY))
        assertNull(toBundleParam(Double.NEGATIVE_INFINITY))
    }

    @Test
    fun toBundleParam_skipsUnsupportedTypes() {
        assertNull(toBundleParam(1.toByte()))
        assertNull(toBundleParam(2.toShort()))
        assertNull(toBundleParam(listOf("a", "b")))
        assertNull(toBundleParam(CustomValue()))
    }

    @Test
    fun mapParams_returnsEmptyMapWhenInputEmptyOrAllUnsupported() {
        assertTrue(mapParams(emptyMap()).isEmpty())
        assertTrue(
            mapParams(
                mapOf(
                    "nan" to Double.NaN,
                    "inf" to Float.POSITIVE_INFINITY,
                    "byte" to 1.toByte(),
                    "short" to 2.toShort(),
                    "list" to listOf("x"),
                    "custom" to CustomValue(),
                ),
            ).isEmpty(),
        )
    }

    @Test
    fun mapParams_filtersInvalidEntriesAndPreservesValidNormalizedValues() {
        val result = mapParams(
            linkedMapOf(
                "count" to 7,
                "duration_ms" to 1234L,
                "ratio" to 0.5f,
                "latency" to 12.75,
                "enabled" to true,
                "disabled" to false,
                "label" to "ok",
                "bad_nan" to Float.NaN,
                "bad_inf" to Double.NEGATIVE_INFINITY,
                "bad_obj" to CustomValue(),
            ),
        )

        assertEquals(
            linkedMapOf<String, BundleParam>(
                "count" to BundleParam.LongParam(7L),
                "duration_ms" to BundleParam.LongParam(1234L),
                "ratio" to BundleParam.DoubleParam(0.5),
                "latency" to BundleParam.DoubleParam(12.75),
                "enabled" to BundleParam.StringParam("true"),
                "disabled" to BundleParam.StringParam("false"),
                "label" to BundleParam.StringParam("ok"),
            ),
            result,
        )
        assertEquals(
            listOf("count", "duration_ms", "ratio", "latency", "enabled", "disabled", "label"),
            result.keys.toList(),
        )
    }

    @Test
    fun validatingAnalyticsClient_acceptsFirebaseEventAndParamConstants() {
        val recordedEvents = mutableListOf<Pair<String, Map<String, Any>>>()
        val violations = mutableListOf<String>()
        val delegate = object : AnalyticsClient {
            override fun logEvent(name: String, params: Map<String, Any>) {
                recordedEvents += name to params
            }

            override fun logScreen(name: String) = Unit

            override fun setUserProperty(name: String, value: String?) = Unit
        }
        val client = ValidatingAnalyticsClient(delegate) { violations += it }

        val eventConstants = publicStringConstants(FirebaseAnalytics.Event::class.java)
            .filterNot {
                it == FirebaseAnalytics.Event.SCREEN_VIEW ||
                    it == FirebaseAnalytics.Event.IN_APP_PURCHASE
            }
        val paramConstants = publicStringConstants(FirebaseAnalytics.Param::class.java)

        assertFalse("FirebaseAnalytics.Event constants must not be empty", eventConstants.isEmpty())
        assertFalse("FirebaseAnalytics.Param constants must not be empty", paramConstants.isEmpty())

        eventConstants.forEach { eventName ->
            client.logEvent(eventName)
        }
        paramConstants.forEach { paramName ->
            client.logEvent("valid_event", mapOf(paramName to "ok"))
        }

        assertTrue("Unexpected validator violations: $violations", violations.isEmpty())
        assertEquals(eventConstants.size + paramConstants.size, recordedEvents.size)
    }

    private fun publicStringConstants(type: Class<*>): List<String> =
        type.declaredFields
            .filter { field ->
                val modifiers = field.modifiers
                Modifier.isPublic(modifiers) &&
                    Modifier.isStatic(modifiers) &&
                    Modifier.isFinal(modifiers) &&
                    field.type == String::class.java
            }
            .map { field -> field.get(null) as String }
}
