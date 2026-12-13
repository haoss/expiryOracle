package com.expiryoracle.app.core.di

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.expiryoracle.app.core.camera.BitmapFrameAnalyzer
import com.expiryoracle.app.core.camera.CameraController
import com.expiryoracle.app.core.haptics.HapticsController
import com.expiryoracle.app.core.privacy.PrivacyManager
import com.expiryoracle.app.core.sound.SoundController
import com.expiryoracle.app.data.entitlement.PlayEntitlementRepository
import com.expiryoracle.app.data.localization.AppCompatLocaleController
import com.expiryoracle.app.data.preferences.DataStoreExhibitJournalRepository
import com.expiryoracle.app.data.preferences.DataStoreSettingsRepository
import com.expiryoracle.app.domain.analysis.FrameAnalyzer
import com.expiryoracle.app.domain.entitlement.EntitlementRepository
import com.expiryoracle.app.domain.game.DuelSessionHolder
import com.expiryoracle.app.domain.journal.ExhibitJournalRepository
import com.expiryoracle.app.domain.localization.LocaleController
import com.expiryoracle.app.domain.result.ScanSessionHolder
import com.expiryoracle.app.domain.settings.SettingsRepository

/**
 * Manual dependency container created once in [com.expiryoracle.app.ExpiryOracleApplication].
 * Keeps dependencies explicit without Hilt/Koin overhead or a global Service Locator.
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val settingsRepository: SettingsRepository by lazy {
        DataStoreSettingsRepository(appContext)
    }

    val exhibitJournalRepository: ExhibitJournalRepository by lazy {
        DataStoreExhibitJournalRepository(appContext)
    }

    val playEntitlementRepository: PlayEntitlementRepository by lazy {
        PlayEntitlementRepository(appContext)
    }

    val entitlementRepository: EntitlementRepository
        get() = playEntitlementRepository

    val hapticsController: HapticsController by lazy {
        HapticsController(appContext)
    }

    val soundController: SoundController by lazy {
        SoundController(appContext)
    }

    val localeController: LocaleController by lazy {
        AppCompatLocaleController()
    }

    val privacyManager: PrivacyManager by lazy {
        PrivacyManager()
    }

    val cameraController: CameraController by lazy {
        CameraController(appContext, privacyManager)
    }

    val frameAnalyzer: FrameAnalyzer by lazy {
        BitmapFrameAnalyzer(privacyManager)
    }

    val scanSessionHolder: ScanSessionHolder by lazy {
        ScanSessionHolder()
    }

    val duelSessionHolder: DuelSessionHolder by lazy {
        DuelSessionHolder()
    }

    // Stage 2 & 3 will add ScannerRepository and AnalysisEngine here.
}

/**
 * Simple factory helper for creating ViewModels with explicit constructor dependencies.
 */
class ViewModelFactory<T : ViewModel>(
    private val creator: () -> T
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <VM : ViewModel> create(modelClass: Class<VM>): VM {
        return creator() as VM
    }
}
