package com.expiryoracle.app.data.entitlement

import com.expiryoracle.app.domain.entitlement.EntitlementRepository
import com.expiryoracle.app.domain.entitlement.FeatureId

/**
 * MVP implementation: all core entertainment features are free and available offline;
 * future Premium placeholders remain locked until Google Play Billing is integrated.
 */
class FreeOnlyEntitlementRepository : EntitlementRepository {
    override fun isFeatureAvailable(featureId: FeatureId): Boolean {
        return featureId == FeatureId.BASE_DIAGNOSTIC_SCAN
    }
}
