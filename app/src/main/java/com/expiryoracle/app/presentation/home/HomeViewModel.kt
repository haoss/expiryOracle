package com.expiryoracle.app.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expiryoracle.app.domain.entitlement.EntitlementRepository
import com.expiryoracle.app.domain.entitlement.FeatureId
import com.expiryoracle.app.domain.settings.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoaded: Boolean = false,
    val disclaimerAccepted: Boolean = false,
    val showDisclaimerDialog: Boolean = false,
    val isScanUnlocked: Boolean = true
)

class HomeViewModel(
    private val settingsRepository: SettingsRepository,
    private val entitlementRepository: EntitlementRepository
) : ViewModel() {

    private val pendingNavigationToScanner = MutableStateFlow(false)
    private val manualDialogVisible = MutableStateFlow(false)

    val uiState: StateFlow<HomeUiState> = combine(
        settingsRepository.settingsFlow,
        manualDialogVisible
    ) { settings, showDialog ->
        HomeUiState(
            isLoaded = true,
            disclaimerAccepted = settings.disclaimerAccepted,
            showDisclaimerDialog = !settings.disclaimerAccepted || showDialog,
            isScanUnlocked = entitlementRepository.isFeatureAvailable(FeatureId.BASE_DIAGNOSTIC_SCAN)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )

    fun onStartDiagnosticsClicked(onProceedToScanner: () -> Unit) {
        val state = uiState.value
        if (!state.isLoaded) return
        if (state.disclaimerAccepted) {
            onProceedToScanner()
        } else {
            pendingNavigationToScanner.value = true
            manualDialogVisible.value = true
        }
    }

    fun onDisclaimerConfirmed(onProceedToScanner: () -> Unit) {
        viewModelScope.launch {
            settingsRepository.setDisclaimerAccepted(true)
            manualDialogVisible.value = false
            if (pendingNavigationToScanner.value) {
                pendingNavigationToScanner.value = false
                onProceedToScanner()
            }
        }
    }
}
