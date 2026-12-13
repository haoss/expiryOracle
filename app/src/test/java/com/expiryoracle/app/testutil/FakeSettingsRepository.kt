package com.expiryoracle.app.testutil

import com.expiryoracle.app.domain.settings.AppLanguage
import com.expiryoracle.app.domain.settings.LabIdentity
import com.expiryoracle.app.domain.settings.SettingsRepository
import com.expiryoracle.app.domain.settings.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class FakeSettingsRepository(
    initial: UserSettings = UserSettings()
) : SettingsRepository {

    private val state = MutableStateFlow(initial)
    override val settingsFlow: Flow<UserSettings> = state

    override suspend fun setDisclaimerAccepted(accepted: Boolean) {
        state.update { it.copy(disclaimerAccepted = accepted) }
    }

    override suspend fun setLanguage(language: AppLanguage) {
        state.update { it.copy(language = language) }
    }

    override suspend fun setHapticsEnabled(enabled: Boolean) {
        state.update { it.copy(hapticsEnabled = enabled) }
    }

    override suspend fun setSoundsEnabled(enabled: Boolean) {
        state.update { it.copy(soundsEnabled = enabled) }
    }

    override suspend fun setRitualEnabled(enabled: Boolean) {
        state.update { it.copy(ritualEnabled = enabled) }
    }

    override suspend fun setLabName(name: String) {
        state.update { it.copy(lab = it.lab.copy(name = LabIdentity.clean(name))) }
    }

    override suspend fun setOperatorTitle(title: String) {
        state.update { it.copy(lab = it.lab.copy(operatorTitle = LabIdentity.clean(title))) }
    }
}
