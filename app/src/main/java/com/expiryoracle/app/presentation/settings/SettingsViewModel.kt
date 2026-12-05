package com.expiryoracle.app.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expiryoracle.app.core.haptics.HapticsAvailability
import com.expiryoracle.app.domain.localization.LocaleController
import com.expiryoracle.app.domain.settings.AppLanguage
import com.expiryoracle.app.domain.settings.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val selectedLanguage: AppLanguage = AppLanguage.ENGLISH,
    val pendingLanguage: AppLanguage? = null,
    val hapticsEnabled: Boolean = true,
    val hapticsSupported: Boolean = true
)

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val localeController: LocaleController,
    hapticsAvailability: HapticsAvailability
) : ViewModel() {

    private val pendingLanguageFlow = MutableStateFlow<AppLanguage?>(null)

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsRepository.settingsFlow,
        pendingLanguageFlow
    ) { settings, pendingLanguage ->
        val effectiveLanguage = localeController.currentAppliedLanguage() ?: settings.language
        SettingsUiState(
            selectedLanguage = effectiveLanguage,
            pendingLanguage = pendingLanguage,
            hapticsEnabled = settings.hapticsEnabled,
            hapticsSupported = hapticsAvailability.hasVibrator
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState(hapticsSupported = hapticsAvailability.hasVibrator)
    )

    fun onLanguageSelected(language: AppLanguage) {
        if (language != uiState.value.selectedLanguage) {
            pendingLanguageFlow.value = language
        }
    }

    fun onDismissLanguageDialog() {
        pendingLanguageFlow.value = null
    }

    fun onConfirmLanguageChange(onSessionReset: () -> Unit) {
        val targetLanguage = pendingLanguageFlow.value ?: return
        pendingLanguageFlow.value = null
        viewModelScope.launch {
            settingsRepository.setLanguage(targetLanguage)
            onSessionReset()
            localeController.applyLanguage(targetLanguage)
        }
    }

    fun onHapticsToggled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setHapticsEnabled(enabled)
        }
    }
}
