package com.codelabs.platform.billing

data class EntitlementScope(val applicationId: String, val subject: String)

enum class GrantState { VERIFIED, REVOKED, UNKNOWN }

data class FeatureGrant(
    val scope: EntitlementScope,
    val features: Set<String>,
    val state: GrantState,
    val expiresAtMillis: Long? = null
)

object EntitlementResolver {
    fun features(
        scope: EntitlementScope,
        alwaysFree: Set<String>,
        grants: Iterable<FeatureGrant>,
        trustedTimeMillis: Long?
    ): Set<String> = buildSet {
        addAll(alwaysFree)
        grants.forEach { grant ->
            if (grant.scope == scope && grant.state == GrantState.VERIFIED &&
                (grant.expiresAtMillis == null || trustedTimeMillis?.let { it < grant.expiresAtMillis } == true)
            ) addAll(grant.features)
        }
    }
}
