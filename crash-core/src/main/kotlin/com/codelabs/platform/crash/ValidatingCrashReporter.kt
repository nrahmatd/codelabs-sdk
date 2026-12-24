package com.codelabs.platform.crash

import java.util.concurrent.CancellationException

/**
 * Validates crash-reporting calls against Firebase Crashlytics limits before delegating.
 *
 * Invalid [log], [setCustomKey], [setCustomKeys], and [setUserId] calls are dropped and
 * reported through [onViolation] without throwing and without including custom key values,
 * log messages, exception messages, or user IDs in violation messages.
 *
 * For [recordException]:
 * - [CancellationException] (including `kotlinx.coroutines.CancellationException` on JVM) is
 *   dropped and reported through [onViolation] so normal coroutine/task cancellations never
 *   pollute non-fatal crash dashboards.
 * - For all other [Throwable]s, invalid custom keys are reported through [onViolation] and
 *   omitted while the [Throwable] itself is still delegated so non-fatal exceptions are never
 *   lost due to bad metadata.
 *
 * Limits reflect `firebase-crashlytics` 21.1.1:
 * - Up to 64 custom keys (`UserMetadata.MAX_ATTRIBUTES`).
 * - Up to 1,024 characters per custom key, string value, and user ID (`UserMetadata.MAX_ATTRIBUTE_SIZE`).
 * - Up to 16,384 characters per log entry (a quarter of the 64 KB rolling log buffer in `QueueFileLogStore`).
 * - Supported custom key value types: [Boolean], [Int], [Long], finite [Float], finite [Double], and [String].
 */
class ValidatingCrashReporter(
    private val delegate: CrashReporter,
    private val onViolation: (String) -> Unit,
) : CrashReporter {

    override fun setCollectionEnabled(enabled: Boolean) {
        delegate.setCollectionEnabled(enabled)
    }

    override fun recordException(throwable: Throwable, keys: Map<String, Any>) {
        if (throwable is CancellationException) {
            onViolation("CancellationException must not be recorded as a crash; rethrow it instead.")
            return
        }
        if (keys.isEmpty()) {
            delegate.recordException(throwable, emptyMap())
            return
        }

        val validated = LinkedHashMap<String, Any>(minOf(keys.size, MAX_CUSTOM_KEYS))
        var overflowReported = false
        for ((key, value) in keys) {
            if (validated.size >= MAX_CUSTOM_KEYS) {
                if (!overflowReported) {
                    onViolation("Exception custom key count exceeds maximum of $MAX_CUSTOM_KEYS; extra keys omitted.")
                    overflowReported = true
                }
                continue
            }

            val keyViolation = validateKey(key)
            if (keyViolation != null) {
                onViolation(keyViolation)
                continue
            }

            val valueViolation = validateValue(key, value)
            if (valueViolation != null) {
                onViolation(valueViolation)
                continue
            }

            validated[key] = value
        }

        delegate.recordException(throwable, validated)
    }

    override fun log(message: String) {
        if (message.isBlank()) {
            onViolation("Crash log message must not be blank.")
            return
        }
        if (message.length > MAX_LOG_MESSAGE_LENGTH) {
            onViolation("Crash log message exceeds maximum length of $MAX_LOG_MESSAGE_LENGTH characters.")
            return
        }
        delegate.log(message)
    }

    override fun setCustomKey(key: String, value: Any) {
        val keyViolation = validateKey(key)
        if (keyViolation != null) {
            onViolation(keyViolation)
            return
        }
        val valueViolation = validateValue(key, value)
        if (valueViolation != null) {
            onViolation(valueViolation)
            return
        }
        delegate.setCustomKey(key, value)
    }

    override fun setCustomKeys(keys: Map<String, Any>) {
        if (keys.isEmpty()) return
        if (keys.size > MAX_CUSTOM_KEYS) {
            onViolation("Custom key count exceeds maximum of $MAX_CUSTOM_KEYS.")
            return
        }

        val validated = LinkedHashMap<String, Any>(keys.size)
        for ((key, value) in keys) {
            val keyViolation = validateKey(key)
            if (keyViolation != null) {
                onViolation(keyViolation)
                return
            }
            val valueViolation = validateValue(key, value)
            if (valueViolation != null) {
                onViolation(valueViolation)
                return
            }
            validated[key] = value
        }

        delegate.setCustomKeys(validated)
    }

    override fun setUserId(userId: String?) {
        if (userId != null && userId.isNotEmpty()) {
            if (userId.isBlank()) {
                onViolation("Crash user ID must not be whitespace-only.")
                return
            }
            if (userId.length > MAX_USER_ID_LENGTH) {
                onViolation("Crash user ID exceeds maximum length of $MAX_USER_ID_LENGTH characters.")
                return
            }
        }
        delegate.setUserId(userId)
    }

    private fun validateKey(key: String): String? {
        if (key.isBlank()) {
            return "Custom key must not be blank."
        }
        if (key.length > MAX_KEY_LENGTH) {
            return "Custom key exceeds maximum length of $MAX_KEY_LENGTH characters."
        }
        return null
    }

    private fun validateValue(key: String, value: Any): String? = when (value) {
        is Boolean, is Int, is Long -> null
        is Float -> if (!value.isFinite()) {
            "Custom key '$key' must be a finite number."
        } else {
            null
        }

        is Double -> if (!value.isFinite()) {
            "Custom key '$key' must be a finite number."
        } else {
            null
        }

        is String -> if (value.length > MAX_VALUE_LENGTH) {
            "Custom key '$key' value exceeds maximum length of $MAX_VALUE_LENGTH characters."
        } else {
            null
        }

        else -> "Custom key '$key' has an unsupported value type."
    }

    internal companion object {
        const val MAX_CUSTOM_KEYS = 64
        const val MAX_KEY_LENGTH = 1024
        const val MAX_VALUE_LENGTH = 1024
        const val MAX_USER_ID_LENGTH = 1024
        const val MAX_LOG_MESSAGE_LENGTH = 16_384
    }
}
