package com.expiryoracle.app.presentation.analysis

import com.expiryoracle.app.core.privacy.PrivacyManager
import com.expiryoracle.app.domain.analysis.FrameAnalyzer
import com.expiryoracle.app.domain.analysis.FrameMetrics
import com.expiryoracle.app.domain.analysis.FrameValidationResult
import com.expiryoracle.app.domain.result.JokeResultGenerator
import com.expiryoracle.app.domain.result.ScanSessionHolder
import com.expiryoracle.app.testutil.FakeExhibitJournalRepository
import com.expiryoracle.app.testutil.FakeSettingsRepository
import com.expiryoracle.app.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AnalysisViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun unstableSignalRoutesBackToScannerAndFlagsNotice() = runTest {
        val sessionHolder = ScanSessionHolder()
        val viewModel = AnalysisViewModel(
            frameAnalyzer = object : FrameAnalyzer {
                override fun analyzeAndReleaseActivePayload() = FrameValidationResult.UnstableSignal
            },
            privacyManager = PrivacyManager(),
            scanSessionHolder = sessionHolder,
            settingsRepository = FakeSettingsRepository(),
            exhibitJournal = FakeExhibitJournalRepository(),
            variantCount = 16,
            stageDurationMs = 10L,
            computeDispatcher = UnconfinedTestDispatcher(testScheduler)
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

        viewModel.startIfNeeded()
        advanceTimeBy(50L)

        assertEquals(AnalysisDestination.BACK_TO_SCANNER_UNSTABLE, viewModel.uiState.value.destination)
        assertTrue(sessionHolder.consumeUnstableSignalNotice())
    }

    @Test
    fun validFrameRunsAllSixStagesAndPublishesResult() = runTest {
        val sessionHolder = ScanSessionHolder()
        val metrics = FrameMetrics(1080, 1920, 40, 0.2f, 0.5f, 0.2f, 0.02f, 85)
        val viewModel = AnalysisViewModel(
            frameAnalyzer = object : FrameAnalyzer {
                override fun analyzeAndReleaseActivePayload() = FrameValidationResult.Valid(metrics)
            },
            privacyManager = PrivacyManager(),
            scanSessionHolder = sessionHolder,
            settingsRepository = FakeSettingsRepository(),
            exhibitJournal = FakeExhibitJournalRepository(),
            variantCount = 16,
            stageDurationMs = 100L,
            sessionSalt = 3,
            computeDispatcher = UnconfinedTestDispatcher(testScheduler)
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

        viewModel.startIfNeeded()
        advanceTimeBy(700L)

        assertEquals(AnalysisDestination.RESULT, viewModel.uiState.value.destination)
        assertEquals(5, viewModel.uiState.value.currentStageIndex)
        assertEquals(1f, viewModel.uiState.value.progress, 0.01f)
        assertNotNull(sessionHolder.activeResult.value)
    }

    @Test
    fun confirmCancelStopsAnalysisAndReturnsToScanner() = runTest {
        val sessionHolder = ScanSessionHolder()
        val metrics = FrameMetrics(1080, 1920, 40, 0.2f, 0.5f, 0.2f, 0.02f, 85)
        val viewModel = AnalysisViewModel(
            frameAnalyzer = object : FrameAnalyzer {
                override fun analyzeAndReleaseActivePayload() = FrameValidationResult.Valid(metrics)
            },
            privacyManager = PrivacyManager(),
            scanSessionHolder = sessionHolder,
            settingsRepository = FakeSettingsRepository(),
            exhibitJournal = FakeExhibitJournalRepository(),
            variantCount = 16,
            stageDurationMs = 1_000L,
            computeDispatcher = UnconfinedTestDispatcher(testScheduler)
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

        viewModel.startIfNeeded()
        viewModel.onRequestCancel()
        assertTrue(viewModel.uiState.value.showCancelDialog)

        var returned = false
        viewModel.onConfirmCancel { returned = true }
        assertTrue(returned)
        assertEquals(AnalysisDestination.NONE, viewModel.uiState.value.destination)
    }

    @Test
    fun rareVerdictIsRecordedInTheJournal() = runTest {
        val metrics = FrameMetrics(1080, 1920, 40, 0.2f, 0.5f, 0.2f, 0.02f, 85)
        val salt = (0 until 1000).first {
            JokeResultGenerator.generate(metrics, variantCount = 16, sessionSalt = it).rareVerdict != null
        }
        val expected = JokeResultGenerator.generate(metrics, 16, salt).rareVerdict
        val journal = FakeExhibitJournalRepository()
        val viewModel = AnalysisViewModel(
            frameAnalyzer = object : FrameAnalyzer {
                override fun analyzeAndReleaseActivePayload() = FrameValidationResult.Valid(metrics)
            },
            privacyManager = PrivacyManager(),
            scanSessionHolder = ScanSessionHolder(),
            settingsRepository = FakeSettingsRepository(),
            exhibitJournal = journal,
            variantCount = 16,
            stageDurationMs = 10L,
            sessionSalt = salt,
            computeDispatcher = UnconfinedTestDispatcher(testScheduler)
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

        viewModel.startIfNeeded()
        advanceTimeBy(100L)

        assertEquals(setOf(expected), journal.state.value)
    }
}
