package com.codelabs.platform.crash

import java.util.concurrent.CancellationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidatingCrashReporterTest {

    private class CustomUnsupported

    private class RecordingCrashReporter : CrashReporter {
        val collectionEnabledCalls = mutableListOf<Boolean>()
        val exceptions = mutableListOf<Pair<Throwable, Map<String, Any>>>()
        val logs = mutableListOf<String>()
        val customKeys = mutableListOf<Pair<String, Any>>()
        val customKeyBatches = mutableListOf<Map<String, Any>>()
        val userIds = mutableListOf<String?>()

        override fun setCollectionEnabled(enabled: Boolean) {
            collectionEnabledCalls += enabled
        }

        override fun recordException(throwable: Throwable, keys: Map<String, Any>) {
            exceptions += throwable to keys
        }

        override fun log(message: String) {
            logs += message
        }

        override fun setCustomKey(key: String, value: Any) {
            customKeys += key to value
        }

        override fun setCustomKeys(keys: Map<String, Any>) {
            customKeyBatches += keys
        }

        override fun setUserId(userId: String?) {
            userIds += userId
        }
    }

    private fun newFixture(): Triple<RecordingCrashReporter, MutableList<String>, ValidatingCrashReporter> {
        val delegate = RecordingCrashReporter()
        val violations = mutableListOf<String>()
        val reporter = ValidatingCrashReporter(delegate) { violations += it }
        return Triple(delegate, violations, reporter)
    }

    @Test
    fun setCollectionEnabled_delegatesDirectly() {
        val (delegate, violations, reporter) = newFixture()

        reporter.setCollectionEnabled(true)
        reporter.setCollectionEnabled(false)

        assertTrue(violations.isEmpty())
        assertEquals(listOf(true, false), delegate.collectionEnabledCalls)
    }

    @Test
    fun noOpCrashReporter_acceptsAllCallsWithoutThrowing() {
        NoOpCrashReporter.setCollectionEnabled(true)
        NoOpCrashReporter.recordException(IllegalStateException("boom"), mapOf("k" to "v"))
        NoOpCrashReporter.log("hello")
        NoOpCrashReporter.setCustomKey("k", 1)
        NoOpCrashReporter.setCustomKeys(mapOf("a" to true, "b" to 2L))
        NoOpCrashReporter.setUserId("user-1")
        NoOpCrashReporter.setUserId(null)
    }

    @Test
    fun setCustomKey_acceptsSupportedTypesAndBoundaryLengths() {
        val (delegate, violations, reporter) = newFixture()
        val maxKey = "k".repeat(ValidatingCrashReporter.MAX_KEY_LENGTH)
        val maxVal = "v".repeat(ValidatingCrashReporter.MAX_VALUE_LENGTH)

        reporter.setCustomKey("flag", true)
        reporter.setCustomKey("count", 42)
        reporter.setCustomKey("elapsed_ms", 9_000_000_000L)
        reporter.setCustomKey("ratio", 1.5f)
        reporter.setCustomKey("latency", 3.25)
        reporter.setCustomKey("empty_str", "")
        reporter.setCustomKey(maxKey, maxVal)

        assertTrue(violations.isEmpty())
        assertEquals(
            listOf<Pair<String, Any>>(
                "flag" to true,
                "count" to 42,
                "elapsed_ms" to 9_000_000_000L,
                "ratio" to 1.5f,
                "latency" to 3.25,
                "empty_str" to "",
                maxKey to maxVal,
            ),
            delegate.customKeys,
        )
    }

    @Test
    fun setCustomKey_dropsInvalidKeysAndValuesWithoutLeakingSecretValues() {
        val (delegate, violations, reporter) = newFixture()
        val secretLongValue = "SECRET_TOKEN_" + "x".repeat(ValidatingCrashReporter.MAX_VALUE_LENGTH)
        val overlongKey = "k".repeat(ValidatingCrashReporter.MAX_KEY_LENGTH + 1)

        reporter.setCustomKey("", "ok")
        reporter.setCustomKey("   ", "ok")
        reporter.setCustomKey(overlongKey, "ok")
        reporter.setCustomKey("nan_f", Float.NaN)
        reporter.setCustomKey("inf_f", Float.POSITIVE_INFINITY)
        reporter.setCustomKey("nan_d", Double.NaN)
        reporter.setCustomKey("inf_d", Double.NEGATIVE_INFINITY)
        reporter.setCustomKey("secret_key", secretLongValue)
        reporter.setCustomKey("bad_type", CustomUnsupported())
        reporter.setCustomKey("byte_type", 1.toByte())

        assertTrue(delegate.customKeys.isEmpty())
        assertEquals(10, violations.size)
        violations.forEach { message ->
            assertFalse("Violation leaked secret value: $message", message.contains("SECRET_TOKEN"))
            assertFalse("Violation leaked overlong key: $message", message.contains(overlongKey))
        }
    }

    @Test
    fun setCustomKeys_enforcesCountLimitAndAtomicity() {
        val (delegate, violations, reporter) = newFixture()
        val maxBatch = (1..ValidatingCrashReporter.MAX_CUSTOM_KEYS).associate { "key_$it" to it }
        val overBatch = (1..(ValidatingCrashReporter.MAX_CUSTOM_KEYS + 1)).associate { "key_$it" to it }

        reporter.setCustomKeys(emptyMap())
        assertTrue(delegate.customKeyBatches.isEmpty())
        assertTrue(violations.isEmpty())

        reporter.setCustomKeys(maxBatch)
        assertEquals(1, delegate.customKeyBatches.size)
        assertEquals(maxBatch, delegate.customKeyBatches.single())
        assertTrue(violations.isEmpty())

        reporter.setCustomKeys(overBatch)
        assertEquals(1, delegate.customKeyBatches.size)
        assertEquals(1, violations.size)

        reporter.setCustomKeys(linkedMapOf("good" to 1, "bad" to Double.NaN))
        assertEquals(1, delegate.customKeyBatches.size)
        assertEquals(2, violations.size)
    }

    @Test
    fun recordException_preservesThrowableWhenSomeKeysAreInvalidOrOverflow() {
        val (delegate, violations, reporter) = newFixture()
        val error = IllegalStateException("network failure")
        val secretValue = "PRIVATE_VALUE_" + "z".repeat(ValidatingCrashReporter.MAX_VALUE_LENGTH)

        reporter.recordException(error)
        assertEquals(1, delegate.exceptions.size)
        assertSame(error, delegate.exceptions[0].first)
        assertTrue(delegate.exceptions[0].second.isEmpty())
        assertTrue(violations.isEmpty())

        reporter.recordException(
            error,
            linkedMapOf(
                "valid_int" to 7,
                "   " to "ignored",
                "too_long" to secretValue,
                "bad_num" to Float.POSITIVE_INFINITY,
                "valid_bool" to true,
            ),
        )
        assertEquals(2, delegate.exceptions.size)
        assertSame(error, delegate.exceptions[1].first)
        assertEquals(mapOf<String, Any>("valid_int" to 7, "valid_bool" to true), delegate.exceptions[1].second)
        assertEquals(3, violations.size)
        violations.forEach { message ->
            assertFalse("Violation leaked value: $message", message.contains("PRIVATE_VALUE"))
            assertFalse("Violation leaked exception message: $message", message.contains("network failure"))
        }

        val overflowKeys = (1..70).associate { "k_$it" to it }
        reporter.recordException(error, overflowKeys)
        assertEquals(3, delegate.exceptions.size)
        assertEquals(ValidatingCrashReporter.MAX_CUSTOM_KEYS, delegate.exceptions[2].second.size)
        assertEquals(4, violations.size)
    }

    @Test
    fun recordException_dropsCancellationExceptionWithoutLeakingMessage() {
        val (delegate, violations, reporter) = newFixture()

        reporter.recordException(CancellationException("SECRET_CANCEL_REASON"), mapOf("screen" to "home"))

        assertTrue(delegate.exceptions.isEmpty())
        assertEquals(1, violations.size)
        assertFalse(violations.single().contains("SECRET_CANCEL_REASON"))
    }

    @Test
    fun log_validatesBlankAndLengthWithoutLeakingMessage() {
        val (delegate, violations, reporter) = newFixture()
        val maxMessage = "m".repeat(ValidatingCrashReporter.MAX_LOG_MESSAGE_LENGTH)
        val overMessage = "SENSITIVE_LOG_" + "m".repeat(ValidatingCrashReporter.MAX_LOG_MESSAGE_LENGTH)

        reporter.log("scan started")
        reporter.log(maxMessage)
        reporter.log("")
        reporter.log("   \n\t ")
        reporter.log(overMessage)

        assertEquals(listOf("scan started", maxMessage), delegate.logs)
        assertEquals(3, violations.size)
        violations.forEach { message ->
            assertFalse("Violation leaked log content: $message", message.contains("SENSITIVE_LOG"))
        }
    }

    @Test
    fun setUserId_allowsNullEmptyAndValidLengthAndDropsInvalidWithoutLeakingId() {
        val (delegate, violations, reporter) = newFixture()
        val maxId = "u".repeat(ValidatingCrashReporter.MAX_USER_ID_LENGTH)
        val overId = "SECRET_USER_" + "u".repeat(ValidatingCrashReporter.MAX_USER_ID_LENGTH)

        reporter.setUserId("anon-123")
        reporter.setUserId(maxId)
        reporter.setUserId("")
        reporter.setUserId(null)
        reporter.setUserId("   ")
        reporter.setUserId(overId)

        assertEquals(listOf("anon-123", maxId, "", null), delegate.userIds)
        assertEquals(2, violations.size)
        violations.forEach { message ->
            assertFalse("Violation leaked user ID: $message", message.contains("SECRET_USER"))
        }
    }
}
