package com.expiryoracle.app

import android.app.Application
import com.expiryoracle.app.core.di.AppContainer

class ExpiryOracleApplication : Application() {
    lateinit var appContainer: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        appContainer = AppContainer(this)
    }
}
