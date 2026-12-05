package com.expiryoracle.app.domain.localization

import com.expiryoracle.app.domain.settings.AppLanguage

/**
 * Abstraction for applying the selected application locale.
 */
interface LocaleController {
    fun applyLanguage(language: AppLanguage)
    fun currentAppliedLanguage(): AppLanguage? = null
}
