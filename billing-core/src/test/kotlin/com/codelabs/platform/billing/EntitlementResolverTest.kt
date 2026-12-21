package com.codelabs.platform.billing

import org.junit.Assert.assertEquals
import org.junit.Test

class EntitlementResolverTest {
    @Test fun unionKeepsPermanentRightsAcrossRevocationExpiryAndOtherScopes() {
        val scope = EntitlementScope("pos.example", "business")
        val grants = listOf(
            FeatureGrant(scope, setOf("export", "catalog"), GrantState.VERIFIED),
            FeatureGrant(scope, setOf("catalog", "backup"), GrantState.REVOKED),
            FeatureGrant(scope, setOf("cloud"), GrantState.VERIFIED, expiresAtMillis = 10),
            FeatureGrant(scope.copy(subject = "other"), setOf("other"), GrantState.VERIFIED),
            FeatureGrant(scope.copy(applicationId = "another.app"), setOf("foreign"), GrantState.VERIFIED)
        )
        assertEquals(setOf("checkout", "export", "catalog"), EntitlementResolver.features(scope, setOf("checkout"), grants, 10))
        assertEquals(setOf("checkout", "export", "catalog", "cloud"), EntitlementResolver.features(scope, setOf("checkout"), grants, 9))
        assertEquals(setOf("checkout", "export", "catalog"), EntitlementResolver.features(scope, setOf("checkout"), grants, null))
    }
}
