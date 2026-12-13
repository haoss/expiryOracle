package com.expiryoracle.app.domain.entitlement

import kotlinx.coroutines.flow.StateFlow

/**
 * Stable identifiers for future optional entertainment-only Premium features.
 * IDs are decoupled from display names and localization.
 */
enum class FeatureId(val stableKey: String) {
    BASE_DIAGNOSTIC_SCAN("base_diagnostic_scan"),
    PREMIUM_THEME_COSMIC("premium_theme_cosmic"),
    PREMIUM_THEME_QUANTUM("premium_theme_quantum"),
    PREMIUM_SCAN_ANIMATION_EXTREME("premium_scan_animation_extreme"),
    PREMIUM_RESULT_COLLECTION_RARE("premium_result_collection_rare"),
    PREMIUM_CARD_CERTIFICATE("premium_card_certificate"),
    PREMIUM_CARD_LABEL("premium_card_label"),
    PREMIUM_RESULT_COLLECTION_OBJECTS("premium_result_collection_objects"),
    PREMIUM_CUSTOM_LAB("premium_custom_lab"),
    PREMIUM_SOUNDS("premium_sounds"),
    PREMIUM_GAME_APPEAL("premium_game_appeal"),
    PREMIUM_GAME_DUEL("premium_game_duel"),
    PREMIUM_CALIBRATION_RITUAL("premium_calibration_ritual")
}

/**
 * Architectural boundary for checking feature availability.
 * Free features are always unlocked; Premium ones follow [premium].
 */
interface EntitlementRepository {
    val premium: StateFlow<PremiumState>

    fun isFeatureAvailable(featureId: FeatureId): Boolean =
        featureId == FeatureId.BASE_DIAGNOSTIC_SCAN ||
            premium.value.status == PremiumStatus.OWNED
}
