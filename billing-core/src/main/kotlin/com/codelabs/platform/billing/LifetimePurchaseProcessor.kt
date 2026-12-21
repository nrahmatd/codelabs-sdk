package com.codelabs.platform.billing

import java.security.MessageDigest
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class LifetimeGrant(
    val active: Boolean,
    val pendingAcknowledgments: Set<String> = emptySet(),
    val completedAcknowledgments: Set<String> = emptySet()
)

interface LifetimeGrantStore {
    /** Returns the last durably persisted snapshot. */
    suspend fun read(): LifetimeGrant

    /** Returns true only if the entire snapshot has been durably persisted. */
    suspend fun write(grant: LifetimeGrant): Boolean
}

data class LifetimeResolution(val active: Boolean, val pending: Boolean)

/**
 * Reconciles a non-consumable purchase flow against Play observations. The host must supply
 * authenticated store observations, never receipts or flags parsed from an import or backup.
 */
class LifetimePurchaseProcessor(
    private val applicationId: String,
    private val product: ProductRef,
    private val store: LifetimeGrantStore,
    private val acknowledge: suspend (String) -> StoreCode
) {
    private val mutex = Mutex()
    private val acknowledgedInProcess = mutableSetOf<String>()

    init { require(product.type == ProductType.IN_APP) }

    suspend fun apply(
        response: StoreQuery<PurchaseObservation>,
        authoritativeOwnedQuery: Boolean
    ): LifetimeResolution = mutex.withLock {
        val previous = store.read()
        if (!response.isSuccess) return@withLock LifetimeResolution(previous.active, false)
        val matches = response.items.filter {
            it.packageName == applicationId && product.id in it.products && it.token.isNotBlank()
        }
        val completed = matches.filter { it.state == PurchaseState.PURCHASED }
            .groupBy { it.token }
            .map { (_, records) -> records.firstOrNull { it.acknowledged } ?: records.first() }
        val awaitingPayment = matches.any { it.state == PurchaseState.PENDING }
        if (completed.isEmpty()) {
            if (authoritativeOwnedQuery && previous != LifetimeGrant(false)) {
                if (store.write(LifetimeGrant(false))) return@withLock LifetimeResolution(false, awaitingPayment)
            }
            return@withLock LifetimeResolution(previous.active, awaitingPayment && !previous.active)
        }

        val observedAcknowledged = completed.filter(PurchaseObservation::acknowledged)
            .mapTo(mutableSetOf()) { fingerprint(it.token) }
        val priorCompleted = previous.completedAcknowledgments + observedAcknowledged + acknowledgedInProcess
        val work = completed.associateBy { fingerprint(it.token) }.filterKeys { it !in priorCompleted }
        val ownedIds = completed.mapTo(mutableSetOf()) { fingerprint(it.token) }
        val retryIds = if (authoritativeOwnedQuery) work.keys
            else (previous.pendingAcknowledgments + work.keys) - priorCompleted
        var grant = LifetimeGrant(
            active = true,
            pendingAcknowledgments = retryIds,
            completedAcknowledgments = if (authoritativeOwnedQuery) priorCompleted.intersect(ownedIds) else priorCompleted
        )
        // Confirm persistence before each acknowledgment batch, even if a replay reads identical values.
        if ((grant != previous || work.isNotEmpty()) && !store.write(grant)) {
            return@withLock LifetimeResolution(previous.active, false)
        }

        for ((id, observation) in work) {
            if (acknowledge(observation.token) != StoreCode.OK) continue
            acknowledgedInProcess += id
            val updated = grant.copy(
                pendingAcknowledgments = grant.pendingAcknowledgments - id,
                completedAcknowledgments = grant.completedAcknowledgments + id
            )
            if (store.write(updated)) grant = updated
        }
        LifetimeResolution(active = true, pending = false)
    }

    private fun fingerprint(token: String): String = MessageDigest.getInstance("SHA-256")
        .digest(token.toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it) }
}
