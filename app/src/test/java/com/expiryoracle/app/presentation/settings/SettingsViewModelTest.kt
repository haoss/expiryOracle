package com.expiryoracle.app.presentation.settings

import com.expiryoracle.app.core.haptics.HapticsAvailability
import com.expiryoracle.app.domain.localization.LocaleController
import com.expiryoracle.app.domain.settings.AppLanguage
import com.expiryoracle.app.domain.settings.LabIdentity
import com.expiryoracle.app.domain.settings.UserSettings
import com.expiryoracle.app.testutil.FakeSettingsRepository
import com.expiryoracle.app.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private class RecordingLocaleController(
        private val events: MutableList<String>,
        private val appliedLanguage: AppLanguage? = null
    ) : LocaleController {
        var lastApplied: AppLanguage? = null
        override fun applyLanguage(language: AppLanguage) {
            lastApplied = language
            events += "applyLanguage:${language.tag}"
        }

        override fun currentAppliedLanguage(): AppLanguage? = appliedLanguage
    }

    private class FakeHapticsAvailability(override val hasVibrator: Boolean) : HapticsAvailability

    @Test
    fun selectingSameLanguageDoesNotOpenConfirmationDialog() = runTest {
        val repository = FakeSettingsRepository(UserSettings(language = AppLanguage.ENGLISH))
        val events = mutableListOf<String>()
        val viewModel = SettingsViewModel(
            settingsRepository = repository,
            localeController = RecordingLocaleController(events),
            hapticsAvailability = FakeHapticsAvailability(true)
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

        viewModel.onLanguageSelected(AppLanguage.ENGLISH)
        assertNull(viewModel.uiState.value.pendingLanguage)
    }

    @Test
    fun confirmingLanguageChangeResetsSessionBeforeApplyingLocale() = runTest {
        val repository = FakeSettingsRepository(UserSettings(language = AppLanguage.ENGLISH))
        val events = mutableListOf<String>()
        val localeController = RecordingLocaleController(events)
        val viewModel = SettingsViewModel(
            settingsRepository = repository,
            localeController = localeController,
            hapticsAvailability = FakeHapticsAvailability(true)
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

        viewModel.onLanguageSelected(AppLanguage.UKRAINIAN)
        assertEquals(AppLanguage.UKRAINIAN, viewModel.uiState.value.pendingLanguage)

        viewModel.onConfirmLanguageChange {
            events += "sessionReset"
        }

        assertNull(viewModel.uiState.value.pendingLanguage)
        assertEquals(AppLanguage.UKRAINIAN, viewModel.uiState.value.selectedLanguage)
        assertEquals(AppLanguage.UKRAINIAN, localeController.lastApplied)
        assertEquals(listOf("sessionReset", "applyLanguage:uk"), events)
    }

    @Test
    fun dismissingLanguageDialogKeepsCurrentLanguage() = runTest {
        val repository = FakeSettingsRepository(UserSettings(language = AppLanguage.ENGLISH))
        val events = mutableListOf<String>()
        val viewModel = SettingsViewModel(
            settingsRepository = repository,
            localeController = RecordingLocaleController(events),
            hapticsAvailability = FakeHapticsAvailability(false)
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

        viewModel.onLanguageSelected(AppLanguage.RUSSIAN)
        assertEquals(AppLanguage.RUSSIAN, viewModel.uiState.value.pendingLanguage)

        viewModel.onDismissLanguageDialog()
        assertNull(viewModel.uiState.value.pendingLanguage)
        assertEquals(AppLanguage.ENGLISH, viewModel.uiState.value.selectedLanguage)
        assertTrue(events.isEmpty())
        assertFalse(viewModel.uiState.value.hapticsSupported)
    }

    @Test
    fun togglingHapticsUpdatesSettingsState() = runTest {
        val repository = FakeSettingsRepository(UserSettings(hapticsEnabled = true))
        val viewModel = SettingsViewModel(
            settingsRepository = repository,
            localeController = RecordingLocaleController(mutableListOf()),
            hapticsAvailability = FakeHapticsAvailability(true)
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

        viewModel.onHapticsToggled(false)
        assertFalse(viewModel.uiState.value.hapticsEnabled)
    }

    @Test
    fun systemAppliedLocaleOverridesStoredLanguageInUiState() = runTest {
        val repository = FakeSettingsRepository(UserSettings(language = AppLanguage.ENGLISH))
        val viewModel = SettingsViewModel(
            settingsRepository = repository,
            localeController = RecordingLocaleController(
                events = mutableListOf(),
                appliedLanguage = AppLanguage.RUSSIAN
            ),
            hapticsAvailability = FakeHapticsAvailability(true)
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

        assertEquals(AppLanguage.RUSSIAN, viewModel.uiState.value.selectedLanguage)
    }

    @Test
    fun labFieldsAreStoredOnlyAfterSave() = runTest {
        val repository = FakeSettingsRepository(
            UserSettings(lab = LabIdentity(name = "Old Lab", operatorTitle = ""))
        )
        val viewModel = SettingsViewModel(
            settingsRepository = repository,
            localeController = RecordingLocaleController(mutableListOf()),
            hapticsAvailability = FakeHapticsAvailability(true)
        )
        assertEquals("Old Lab", viewModel.labDraft.value.name)
        assertFalse(viewModel.labDraft.value.hasChanges)

        viewModel.onLabNameChanged("New Lab")
        viewModel.onOperatorTitleChanged("Kettle Warden")
        assertTrue(viewModel.labDraft.value.hasChanges)
        assertEquals("Old Lab", repository.settingsFlow.first().lab.name)

        viewModel.onSaveLab()
        assertFalse(viewModel.labDraft.value.hasChanges)
        assertEquals(
            LabIdentity(name = "New Lab", operatorTitle = "Kettle Warden"),
            repository.settingsFlow.first().lab
        )
    }
}
