package com.codelabs.platform.billing.play

import com.android.billingclient.api.BillingClient.BillingResponseCode
import com.codelabs.platform.billing.StoreCode
import org.junit.Assert.assertEquals
import org.junit.Test

class StoreResponseMappingTest {
    @Test fun existingResponsesRemainDistinct() {
        assertEquals(StoreCode.OK, GooglePlayGateway.mapResponseCode(BillingResponseCode.OK))
        assertEquals(StoreCode.ITEM_ALREADY_OWNED, GooglePlayGateway.mapResponseCode(BillingResponseCode.ITEM_ALREADY_OWNED))
        assertEquals(StoreCode.ITEM_UNAVAILABLE, GooglePlayGateway.mapResponseCode(BillingResponseCode.ITEM_UNAVAILABLE))
        assertEquals(StoreCode.SERVICE_UNAVAILABLE, GooglePlayGateway.mapResponseCode(BillingResponseCode.SERVICE_DISCONNECTED))
        assertEquals(StoreCode.USER_CANCELED, GooglePlayGateway.mapResponseCode(BillingResponseCode.USER_CANCELED))
    }
}
