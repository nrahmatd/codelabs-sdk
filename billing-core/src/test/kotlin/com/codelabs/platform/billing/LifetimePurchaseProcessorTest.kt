package com.codelabs.platform.billing

import kotlinx.coroutines.async
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LifetimePurchaseProcessorTest {
    private val product = ProductRef("lifetime", ProductType.IN_APP)

    @Test fun offlinePreservesLegacyOwnedStateUntilSuccessfulOwnedQuery() = runTest {
        val store = MemoryStore(LifetimeGrant(true))
        val processor = processor(store) { error("Unexpected acknowledgment") }
        assertTrue(processor.apply(StoreQuery(StoreCode.SERVICE_UNAVAILABLE), true).active)
        assertTrue(processor.apply(success(), false).active)
        assertFalse(processor.apply(success(), true).active)
        assertEquals(LifetimeGrant(false), store.grant)
    }

    @Test fun pendingAndForeignPurchasesDoNotUnlockFreshInstall() = runTest {
        val store = MemoryStore()
        val processor = processor(store) { error("Unexpected acknowledgment") }
        val observed = processor.apply(success(
            purchase(state = PurchaseState.PENDING),
            purchase(packageName = "other.app"),
            purchase().copy(products = listOf("unrelated")),
            purchase().copy(token = "")
        ), true)
        assertEquals(LifetimeResolution(active = false, pending = true), observed)
        assertFalse(store.grant.active)
    }

    @Test fun callbackAndRestoreGrantOnceAndAcknowledgeAfterDurableWrite() = runTest {
        val store = MemoryStore()
        var acknowledgments = 0
        val processor = processor(store) {
            assertTrue(store.grant.active)
            assertEquals(1, store.grant.pendingAcknowledgments.size)
            acknowledgments++
            StoreCode.OK
        }
        val first = async { processor.apply(success(purchase(), purchase()), false) }
        val second = async { processor.apply(success(purchase()), true) }
        assertTrue(first.await().active)
        assertTrue(second.await().active)
        assertEquals(1, acknowledgments)
        assertTrue(store.grant.pendingAcknowledgments.isEmpty())
        assertTrue("token" !in store.grant.toString())
    }

    @Test fun failedAcknowledgmentIsRetriedFromOwnedEvidenceAfterRestart() = runTest {
        val store = MemoryStore()
        val first = processor(store) { StoreCode.NETWORK_ERROR }
        assertTrue(first.apply(success(purchase()), false).active)
        assertEquals(1, store.grant.pendingAcknowledgments.size)
        var retries = 0
        val reopened = processor(store) { retries++; StoreCode.OK }
        assertTrue(reopened.apply(success(purchase()), true).active)
        assertEquals(1, retries)
        assertTrue(store.grant.pendingAcknowledgments.isEmpty())
    }

    @Test fun alreadyAcknowledgedPurchaseRestoresWithoutAnotherAcknowledgment() = runTest {
        val store = MemoryStore()
        val processor = processor(store) { error("Already acknowledged") }
        assertTrue(processor.apply(success(purchase().copy(acknowledged = true)), true).active)
    }

    @Test fun cannotAcknowledgeOrUnlockWhenGrantCannotBePersisted() = runTest {
        val store = MemoryStore()
        store.writeEnabled = false
        val processor = processor(store) { error("Grant must be durable") }
        assertFalse(processor.apply(success(purchase()), true).active)
    }

    @Test fun replayRequiresSuccessfulWriteEvenWhenFailedWritesAreVisibleInMemory() = runTest {
        val store = MemoryStore().apply {
            writeEnabled = false
            failedWritesVisible = true
        }
        var acknowledgments = 0
        val processor = processor(store) {
            assertTrue(store.durableGrant.active)
            assertEquals(1, store.durableGrant.pendingAcknowledgments.size)
            acknowledgments++
            StoreCode.OK
        }

        assertFalse(processor.apply(success(purchase()), false).active)
        assertTrue(store.grant.active)
        processor.apply(success(purchase()), true)
        assertEquals(0, acknowledgments)
        assertFalse(store.durableGrant.active)

        store.writeEnabled = true
        assertTrue(processor.apply(success(purchase()), true).active)
        assertEquals(1, acknowledgments)
        assertTrue(store.durableGrant.pendingAcknowledgments.isEmpty())
        assertEquals(1, store.durableGrant.completedAcknowledgments.size)

        val reopened = processor(MemoryStore(store.durableGrant)) { error("Already acknowledged") }
        assertTrue(reopened.apply(StoreQuery(StoreCode.SERVICE_UNAVAILABLE), true).active)
        assertTrue(reopened.apply(success(purchase()), true).active)
    }

    @Test fun observationsAndOffersRedactPurchaseAndOfferTokens() {
        assertFalse(purchase().toString().contains("example-private-token"))
        val offer = ProductOffer(product, "", "", "Localized", "", 0, "example-offer")
        assertFalse(offer.toString().contains("example-offer"))
    }

    private fun processor(store: MemoryStore, ack: suspend (String) -> StoreCode) =
        LifetimePurchaseProcessor("test.app", product, store, ack)

    private fun success(vararg purchases: PurchaseObservation) = StoreQuery(StoreCode.OK, purchases.toList())

    private fun purchase(packageName: String = "test.app", state: PurchaseState = PurchaseState.PURCHASED) =
        PurchaseObservation(packageName, listOf(product.id), state, "example-private-token", false)

    private class MemoryStore(var grant: LifetimeGrant = LifetimeGrant(false)) : LifetimeGrantStore {
        var writeEnabled = true
        var failedWritesVisible = false
        var durableGrant = grant
            private set

        override suspend fun read() = grant
        override suspend fun write(grant: LifetimeGrant): Boolean {
            if (writeEnabled || failedWritesVisible) this.grant = grant
            if (!writeEnabled) return false
            durableGrant = grant
            return true
        }
    }
}
