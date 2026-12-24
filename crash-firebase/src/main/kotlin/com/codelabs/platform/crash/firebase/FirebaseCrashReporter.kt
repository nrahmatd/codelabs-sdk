package com.codelabs.platform.crash.firebase

import com.codelabs.platform.crash.CrashReporter
import com.google.firebase.crashlytics.CustomKeysAndValues
import com.google.firebase.crashlytics.FirebaseCrashlytics

class FirebaseCrashReporter(
    private val firebaseCrashlytics: FirebaseCrashlytics,
) : CrashReporter {

    override fun setCollectionEnabled(enabled: Boolean) {
        firebaseCrashlytics.setCrashlyticsCollectionEnabled(enabled)
    }

    override fun recordException(throwable: Throwable, keys: Map<String, Any>) {
        val mapped = mapCrashKeys(keys)
        if (mapped.isEmpty()) {
            firebaseCrashlytics.recordException(throwable)
            return
        }
        firebaseCrashlytics.recordException(throwable, buildCustomKeys(mapped))
    }

    override fun log(message: String) {
        if (message.isBlank()) return
        firebaseCrashlytics.log(message)
    }

    override fun setCustomKey(key: String, value: Any) {
        if (key.isBlank()) return
        when (val mapped = toCrashKeyValue(value) ?: return) {
            is CrashKeyValue.BooleanValue -> firebaseCrashlytics.setCustomKey(key, mapped.value)
            is CrashKeyValue.IntValue -> firebaseCrashlytics.setCustomKey(key, mapped.value)
            is CrashKeyValue.LongValue -> firebaseCrashlytics.setCustomKey(key, mapped.value)
            is CrashKeyValue.FloatValue -> firebaseCrashlytics.setCustomKey(key, mapped.value)
            is CrashKeyValue.DoubleValue -> firebaseCrashlytics.setCustomKey(key, mapped.value)
            is CrashKeyValue.StringValue -> firebaseCrashlytics.setCustomKey(key, mapped.value)
        }
    }

    override fun setCustomKeys(keys: Map<String, Any>) {
        val mapped = mapCrashKeys(keys)
        if (mapped.isEmpty()) return
        firebaseCrashlytics.setCustomKeys(buildCustomKeys(mapped))
    }

    override fun setUserId(userId: String?) {
        firebaseCrashlytics.setUserId(userId.orEmpty())
    }
}

internal sealed interface CrashKeyValue {
    data class BooleanValue(val value: Boolean) : CrashKeyValue
    data class IntValue(val value: Int) : CrashKeyValue
    data class LongValue(val value: Long) : CrashKeyValue
    data class FloatValue(val value: Float) : CrashKeyValue
    data class DoubleValue(val value: Double) : CrashKeyValue
    data class StringValue(val value: String) : CrashKeyValue
}

internal fun toCrashKeyValue(value: Any): CrashKeyValue? = when (value) {
    is Boolean -> CrashKeyValue.BooleanValue(value)
    is Int -> CrashKeyValue.IntValue(value)
    is Long -> CrashKeyValue.LongValue(value)
    is Float -> value.takeIf { it.isFinite() }?.let(CrashKeyValue::FloatValue)
    is Double -> value.takeIf { it.isFinite() }?.let(CrashKeyValue::DoubleValue)
    is String -> CrashKeyValue.StringValue(value)
    else -> null
}

internal fun mapCrashKeys(keys: Map<String, Any>): Map<String, CrashKeyValue> {
    if (keys.isEmpty()) return emptyMap()
    val mapped = LinkedHashMap<String, CrashKeyValue>(keys.size)
    for ((key, value) in keys) {
        if (key.isBlank()) continue
        toCrashKeyValue(value)?.let { mapped[key] = it }
    }
    return mapped
}

internal fun buildCustomKeys(mapped: Map<String, CrashKeyValue>): CustomKeysAndValues {
    val builder = CustomKeysAndValues.Builder()
    for ((key, value) in mapped) {
        when (value) {
            is CrashKeyValue.BooleanValue -> builder.putBoolean(key, value.value)
            is CrashKeyValue.IntValue -> builder.putInt(key, value.value)
            is CrashKeyValue.LongValue -> builder.putLong(key, value.value)
            is CrashKeyValue.FloatValue -> builder.putFloat(key, value.value)
            is CrashKeyValue.DoubleValue -> builder.putDouble(key, value.value)
            is CrashKeyValue.StringValue -> builder.putString(key, value.value)
        }
    }
    return builder.build()
}
