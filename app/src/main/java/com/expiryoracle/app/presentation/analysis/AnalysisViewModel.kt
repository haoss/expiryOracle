package com.expiryoracle.app.presentation.analysis

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expiryoracle.app.core.privacy.PrivacyManager
import com.expiryoracle.app.domain.analysis.FrameAnalyzer
import com.expiryoracle.app.domain.analysis.FrameValidationResult
import com.expiryoracle.app.domain.journal.ExhibitJournalRepository
import com.expiryoracle.app.domain.result.JokeResultGenerator
import com.expiryoracle.app.domain.result.ScanSessionHolder
import com.expiryoracle.app.domain.settings.SettingsRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class AnalysisDestination {
    NONE,
    BACK_TO_SCANNER_UNSTABLE,
    RESULT
}

data class AnalysisUiState(
    val currentStageIndex: Int = 0,
    val progress: Float = 0f,
    val showCancelDialog: Boolean = false,
    val destination: AnalysisDestination = AnalysisDestination.NONE,
    val hapticsEnabled: Boolean = true
)

class AnalysisViewModel(
    private val frameAnalyzer: FrameAnalyzer,
    private val privacyManager: PrivacyManager,
    private val scanSessionHolder: ScanSessionHolder,
    settingsRepository: SettingsRepository,
    private val exhibitJournal: ExhibitJournalRepository,
    private val variantCount: Int,
    private val stageDurationMs: Long = DEFAULT_STAGE_DURATION_MS,
    private val sessionSalt: Int = (System.currentTimeMillis() % 97).toInt(),
    private val computeDispatcher: CoroutineDispatcher = Dispatchers.Default
) : ViewModel() {

    private val internalState = MutableStateFlow(AnalysisUiState())
    private var analysisJob: Job? = null

    val uiState: StateFlow<AnalysisUiState> = combine(
        internalState,
        settingsRepository.settingsFlow
    ) { state, settings ->
        state.copy(hapticsEnabled = settings.hapticsEnabled)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AnalysisUiState()
    )

    fun startIfNeeded() {
        if (analysisJob != null || internalState.value.destination != AnalysisDestination.NONE) {
            return
        }
        analysisJob = viewModelScope.launch {
            val validation = withContext(computeDispatcher) {
                frameAnalyzer.analyzeAndReleaseActivePayload()
            }

            when (validation) {
                FrameValidationResult.UnstableSignal -> {
                    scanSessionHolder.flagUnstableSignal()
                    internalState.update {
                        it.copy(destination = AnalysisDestination.BACK_TO_SCANNER_UNSTABLE)
                    }
                }
                is FrameValidationResult.Valid -> {
                    val result = JokeResultGenerator.generate(
                        metrics = validation.metrics,
                        variantCount = variantCount,
                        sessionSalt = sessionSalt
                    )
                    for (stage in 0 until TOTAL_STAGES) {
                        internalState.update {
                            it.copy(
                                currentStageIndex = stage,
                                progress = (stage + 1).toFloat() / TOTAL_STAGES.toFloat()
                            )
                        }
                        delay(stageDurationMs)
                    }
                    scanSessionHolder.setResult(result)
                    // Collected even before the purchase, so finds are waiting in the journal.
                    result.rareVerdict?.let { exhibitJournal.add(it) }
                    internalState.update {
                        it.copy(
                            showCancelDialog = false,
                            destination = AnalysisDestination.RESULT
                        )
                    }
                }
            }
        }
    }

    fun onRequestCancel() {
        if (internalState.value.destination == AnalysisDestination.NONE) {
            internalState.update { it.copy(showCancelDialog = true) }
        }
    }

    fun onDismissCancelDialog() {
        internalState.update { it.copy(showCancelDialog = false) }
    }

    fun onConfirmCancel(onReturnToScanner: () -> Unit) {
        analysisJob?.cancel()
        analysisJob = null
        privacyManager.clearActivePayload()
        internalState.update { it.copy(showCancelDialog = false) }
        onReturnToScanner()
    }

    companion object {
        const val TOTAL_STAGES = 6
        const val DEFAULT_STAGE_DURATION_MS = 1_000L
    }
}
