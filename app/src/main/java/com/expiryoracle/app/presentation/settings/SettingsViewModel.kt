package com.expiryoracle.app.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expiryoracle.app.core.haptics.HapticsAvailability
import com.expiryoracle.app.domain.localization.LocaleController
import com.expiryoracle.app.domain.settings.AppLanguage
import com.expiryoracle.app.domain.settings.LabIdentity
import com.expiryoracle.app.domain.settings.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val selectedLanguage: AppLanguage = AppLanguage.ENGLISH,
    val pendingLanguage: AppLanguage? = null,
    val hapticsEnabled: Boolean = true,
    val hapticsSupported: Boolean = true,
    val soundsEnabled: Boolean = false,
    val ritualEnabled: Boolean = true
)

/** What the user is typing for the laboratory, and what is already saved. */
data class LabDraft(
    val name: String = "",
    val operatorTitle: String = "",
    val saved: LabIdentity = LabIdentity()
) {
    val hasChanges: Boolean
        get() = name != saved.name || operatorTitle != saved.operatorTitle
}

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val localeController: LocaleController,
    hapticsAvailability: HapticsAvailability
) : ViewModel() {

    private val pendingLanguageFlow = MutableStateFlow<AppLanguage?>(null)

    // Fields edit a local draft; nothing is stored until the user taps Save.
    private val labDraftFlow = MutableStateFlow(LabDraft())
    val labDraft: StateFlow<LabDraft> = labDraftFlow.asStateFlow()
    private var labEdited = false

    init {
        viewModelScope.launch {
            val lab = settingsRepository.settingsFlow.first().lab
            labDraftFlow.update { draft ->
                if (labEdited) draft.copy(saved = lab)
                else LabDraft(name = lab.name, operatorTitle = lab.operatorTitle, saved = lab)
            }
        }
    }

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsRepository.settingsFlow,
        pendingLanguageFlow
    ) { settings, pendingLanguage ->
        val effectiveLanguage = localeController.currentAppliedLanguage() ?: settings.language
        SettingsUiState(
            selectedLanguage = effectiveLanguage,
            pendingLanguage = pendingLanguage,
            hapticsEnabled = settings.hapticsEnabled,
            hapticsSupported = hapticsAvailability.hasVibrator,
            soundsEnabled = settings.soundsEnabled,
            ritualEnabled = settings.ritualEnabled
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

    fun onLabNameChanged(value: String) {
        labEdited = true
        labDraftFlow.update { it.copy(name = LabIdentity.clean(value)) }
    }

    fun onOperatorTitleChanged(value: String) {
        labEdited = true
        labDraftFlow.update { it.copy(operatorTitle = LabIdentity.clean(value)) }
    }

    fun onSaveLab() {
        val draft = labDraftFlow.value
        if (!draft.hasChanges) return
        val lab = LabIdentity(name = draft.name, operatorTitle = draft.operatorTitle)
        labDraftFlow.update { it.copy(saved = lab) }
        viewModelScope.launch {
            settingsRepository.setLabName(lab.name)
            settingsRepository.setOperatorTitle(lab.operatorTitle)
        }
    }

    fun onSoundsToggled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setSoundsEnabled(enabled)
        }
    }

    fun onRitualToggled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setRitualEnabled(enabled)
        }
    }

    fun onHapticsToggled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setHapticsEnabled(enabled)
        }
    }
}
