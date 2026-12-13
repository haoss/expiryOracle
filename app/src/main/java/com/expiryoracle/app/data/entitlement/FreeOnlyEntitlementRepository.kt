package com.expiryoracle.app.data.entitlement

import com.expiryoracle.app.domain.entitlement.EntitlementRepository
import com.expiryoracle.app.domain.entitlement.PremiumState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Store-less implementation: core features are free, Premium stays locked.
 */
class FreeOnlyEntitlementRepository : EntitlementRepository {
    override val premium: StateFlow<PremiumState> = MutableStateFlow(PremiumState())
}
