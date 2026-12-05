package com.expiryoracle.app.presentation.home

import com.expiryoracle.app.data.entitlement.FreeOnlyEntitlementRepository
import com.expiryoracle.app.domain.settings.UserSettings
import com.expiryoracle.app.testutil.FakeSettingsRepository
import com.expiryoracle.app.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun initialStateBeforeLoadIsNotLoadedAndDoesNotBypassDisclaimer() {
        val repository = FakeSettingsRepository(UserSettings(disclaimerAccepted = false))
        val viewModel = HomeViewModel(repository, FreeOnlyEntitlementRepository())

        var navigated = false
        viewModel.onStartDiagnosticsClicked { navigated = true }

        assertFalse(viewModel.uiState.value.isLoaded)
        assertFalse(viewModel.uiState.value.disclaimerAccepted)
        assertFalse(navigated)
    }

    @Test
    fun firstLaunchShowsDisclaimerAndBlocksScannerUntilConfirmed() = runTest {
        val repository = FakeSettingsRepository(UserSettings(disclaimerAccepted = false))
        val viewModel = HomeViewModel(repository, FreeOnlyEntitlementRepository())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

        assertTrue(viewModel.uiState.value.isLoaded)
        assertTrue(viewModel.uiState.value.showDisclaimerDialog)

        var navigated = false
        viewModel.onStartDiagnosticsClicked { navigated = true }
        assertFalse(navigated)

        viewModel.onDisclaimerConfirmed { navigated = true }
        assertTrue(viewModel.uiState.value.disclaimerAccepted)
        assertFalse(viewModel.uiState.value.showDisclaimerDialog)
        assertTrue(navigated)
    }

    @Test
    fun acceptedDisclaimerAllowsImmediateNavigationToScanner() = runTest {
        val repository = FakeSettingsRepository(UserSettings(disclaimerAccepted = true))
        val viewModel = HomeViewModel(repository, FreeOnlyEntitlementRepository())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

        assertFalse(viewModel.uiState.value.showDisclaimerDialog)

        var navigated = false
        viewModel.onStartDiagnosticsClicked { navigated = true }
        assertTrue(navigated)
    }
}
