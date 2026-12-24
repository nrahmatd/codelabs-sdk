package com.codelabs.platform.crash

interface CrashReporter {
    fun setCollectionEnabled(enabled: Boolean)
    fun recordException(throwable: Throwable, keys: Map<String, Any> = emptyMap())
    fun log(message: String)
    fun setCustomKey(key: String, value: Any)
    fun setCustomKeys(keys: Map<String, Any>) {
        for ((key, value) in keys) {
            setCustomKey(key, value)
        }
    }
    fun setUserId(userId: String?)
}

object NoOpCrashReporter : CrashReporter {
    override fun setCollectionEnabled(enabled: Boolean) = Unit

    override fun recordException(throwable: Throwable, keys: Map<String, Any>) = Unit

    override fun log(message: String) = Unit

    override fun setCustomKey(key: String, value: Any) = Unit

    override fun setCustomKeys(keys: Map<String, Any>) = Unit

    override fun setUserId(userId: String?) = Unit
}
