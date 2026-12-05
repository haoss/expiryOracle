package com.expiryoracle.app.domain.entitlement

/**
 * Stable identifiers for future optional entertainment-only Premium features.
 * IDs are decoupled from display names and localization.
 */
enum class FeatureId(val stableKey: String) {
    BASE_DIAGNOSTIC_SCAN("base_diagnostic_scan"),
    PREMIUM_THEME_COSMIC("premium_theme_cosmic"),
    PREMIUM_THEME_QUANTUM("premium_theme_quantum"),
    PREMIUM_SCAN_ANIMATION_EXTREME("premium_scan_animation_extreme"),
    PREMIUM_RESULT_COLLECTION_RARE("premium_result_collection_rare")
}

/**
 * Architectural boundary for checking feature availability.
 * In MVP, free features are always unlocked and no billing/network calls are made.
 */
interface EntitlementRepository {
    fun isFeatureAvailable(featureId: FeatureId): Boolean
}
