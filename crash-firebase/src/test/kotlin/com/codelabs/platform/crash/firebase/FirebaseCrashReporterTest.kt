package com.codelabs.platform.crash.firebase

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FirebaseCrashReporterTest {

    private class CustomValue

    @Test
    fun toCrashKeyValue_mapsSupportedPrimitivesAndStrings() {
        assertEquals(CrashKeyValue.BooleanValue(true), toCrashKeyValue(true))
        assertEquals(CrashKeyValue.BooleanValue(false), toCrashKeyValue(false))
        assertEquals(CrashKeyValue.IntValue(42), toCrashKeyValue(42))
        assertEquals(CrashKeyValue.LongValue(9_000_000_000L), toCrashKeyValue(9_000_000_000L))
        assertEquals(CrashKeyValue.FloatValue(1.5f), toCrashKeyValue(1.5f))
        assertEquals(CrashKeyValue.DoubleValue(3.25), toCrashKeyValue(3.25))
        assertEquals(CrashKeyValue.StringValue("ok"), toCrashKeyValue("ok"))
        assertEquals(CrashKeyValue.StringValue(""), toCrashKeyValue(""))
    }

    @Test
    fun toCrashKeyValue_skipsNonFiniteFloatingPointValues() {
        assertNull(toCrashKeyValue(Float.NaN))
        assertNull(toCrashKeyValue(Float.POSITIVE_INFINITY))
        assertNull(toCrashKeyValue(Float.NEGATIVE_INFINITY))
        assertNull(toCrashKeyValue(Double.NaN))
        assertNull(toCrashKeyValue(Double.POSITIVE_INFINITY))
        assertNull(toCrashKeyValue(Double.NEGATIVE_INFINITY))
    }

    @Test
    fun toCrashKeyValue_skipsUnsupportedTypes() {
        assertNull(toCrashKeyValue(1.toByte()))
        assertNull(toCrashKeyValue(2.toShort()))
        assertNull(toCrashKeyValue(listOf("a", "b")))
        assertNull(toCrashKeyValue(CustomValue()))
    }

    @Test
    fun mapCrashKeys_returnsEmptyMapWhenEmptyOrAllInvalid() {
        assertTrue(mapCrashKeys(emptyMap()).isEmpty())
        assertTrue(
            mapCrashKeys(
                mapOf(
                    "" to "blank_key",
                    "   " to 1,
                    "nan" to Double.NaN,
                    "inf" to Float.POSITIVE_INFINITY,
                    "byte" to 1.toByte(),
                    "custom" to CustomValue(),
                ),
            ).isEmpty(),
        )
    }

    @Test
    fun mapCrashKeys_filtersInvalidEntriesAndPreservesOrder() {
        val mapped = mapCrashKeys(
            linkedMapOf(
                "enabled" to true,
                "count" to 7,
                "duration_ms" to 1234L,
                "ratio" to 0.5f,
                "latency" to 12.75,
                "label" to "ok",
                "   " to "skip_blank_key",
                "bad_nan" to Float.NaN,
                "bad_inf" to Double.NEGATIVE_INFINITY,
                "bad_obj" to CustomValue(),
            ),
        )

        assertEquals(
            linkedMapOf<String, CrashKeyValue>(
                "enabled" to CrashKeyValue.BooleanValue(true),
                "count" to CrashKeyValue.IntValue(7),
                "duration_ms" to CrashKeyValue.LongValue(1234L),
                "ratio" to CrashKeyValue.FloatValue(0.5f),
                "latency" to CrashKeyValue.DoubleValue(12.75),
                "label" to CrashKeyValue.StringValue("ok"),
            ),
            mapped,
        )
        assertEquals(
            listOf("enabled", "count", "duration_ms", "ratio", "latency", "label"),
            mapped.keys.toList(),
        )
    }

    @Test
    fun buildCustomKeys_buildsFirebaseCustomKeysAndValuesForAllSupportedTypes() {
        val mapped = mapCrashKeys(
            linkedMapOf(
                "flag" to true,
                "count" to 7,
                "elapsed" to 1234L,
                "ratio" to 0.5f,
                "latency" to 12.75,
                "label" to "ok",
            ),
        )

        val built = buildCustomKeys(mapped)
        assertNotNull(built)
    }
}
