package com.expiryoracle.app.data.entitlement

import com.expiryoracle.app.domain.entitlement.FeatureId
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FreeOnlyEntitlementRepositoryTest {

    private val repository = FreeOnlyEntitlementRepository()

    @Test
    fun baseDiagnosticScanIsAlwaysAvailable() {
        assertTrue(repository.isFeatureAvailable(FeatureId.BASE_DIAGNOSTIC_SCAN))
    }

    @Test
    fun premiumPlaceholdersAreLockedInMvp() {
        FeatureId.entries
            .filter { it != FeatureId.BASE_DIAGNOSTIC_SCAN }
            .forEach { featureId ->
                assertFalse("Expected $featureId to be locked in MVP", repository.isFeatureAvailable(featureId))
            }
    }
}
