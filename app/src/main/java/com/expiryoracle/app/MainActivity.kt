package com.expiryoracle.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.expiryoracle.app.core.navigation.NavigationCoordinator
import com.expiryoracle.app.domain.settings.AppLanguage
import com.expiryoracle.app.presentation.theme.ExpiryOracleTheme

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // The app is always dark, so keep system bar icons light even when
        // the phone itself uses the light theme.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        val appContainer = (application as ExpiryOracleApplication).appContainer

        // English is the default app language regardless of the system locale.
        // Checked after super.onCreate so AppCompat has already restored any
        // stored per-app locale on API 26-32; a user's explicit choice is kept.
        val localeController = appContainer.localeController
        if (localeController.currentAppliedLanguage() == null) {
            localeController.applyLanguage(AppLanguage.ENGLISH)
        }

        setContent {
            ExpiryOracleTheme {
                NavigationCoordinator(appContainer = appContainer)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Purchases can change outside the app (pending payment, refund).
        (application as ExpiryOracleApplication).appContainer.playEntitlementRepository.refresh()
    }
}
