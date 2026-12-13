package com.expiryoracle.app.domain.settings

import kotlinx.coroutines.flow.Flow

enum class AppLanguage(val tag: String) {
    ENGLISH("en"),
    RUSSIAN("ru"),
    UKRAINIAN("uk");

    companion object {
        fun fromTag(tag: String?): AppLanguage {
            return entries.firstOrNull { it.tag == tag } ?: ENGLISH
        }
    }
}

data class UserSettings(
    val disclaimerAccepted: Boolean = false,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val hapticsEnabled: Boolean = true,
    /** Premium instrument sounds; off until the user turns them on. */
    val soundsEnabled: Boolean = false,
    /** Premium calibration ritual before a scan from Home; skippable, on by default. */
    val ritualEnabled: Boolean = true,
    val lab: LabIdentity = LabIdentity()
)

interface SettingsRepository {
    val settingsFlow: Flow<UserSettings>
    suspend fun setDisclaimerAccepted(accepted: Boolean)
    suspend fun setLanguage(language: AppLanguage)
    suspend fun setHapticsEnabled(enabled: Boolean)
    suspend fun setSoundsEnabled(enabled: Boolean)
    suspend fun setRitualEnabled(enabled: Boolean)
    suspend fun setLabName(name: String)
    suspend fun setOperatorTitle(title: String)
}
