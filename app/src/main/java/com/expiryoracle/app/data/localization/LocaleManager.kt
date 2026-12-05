package com.expiryoracle.app.data.localization

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.expiryoracle.app.domain.localization.LocaleController
import com.expiryoracle.app.domain.settings.AppLanguage

/**
 * Applies the selected application locale via AppCompatDelegate.
 * On Android 13+, this delegates to the platform per-app locale manager;
 * on older APIs (26-32), AppCompat handles persistence via AppLocalesMetadataHolderService.
 */
class AppCompatLocaleController : LocaleController {
    override fun applyLanguage(language: AppLanguage) {
        val locales = LocaleListCompat.forLanguageTags(language.tag)
        AppCompatDelegate.setApplicationLocales(locales)
    }
}
