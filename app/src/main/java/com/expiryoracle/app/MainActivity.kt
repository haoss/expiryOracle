package com.expiryoracle.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.expiryoracle.app.core.navigation.NavigationCoordinator
import com.expiryoracle.app.presentation.theme.ExpiryOracleTheme

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = (application as ExpiryOracleApplication).appContainer

        setContent {
            ExpiryOracleTheme {
                NavigationCoordinator(appContainer = appContainer)
            }
        }
    }
}
