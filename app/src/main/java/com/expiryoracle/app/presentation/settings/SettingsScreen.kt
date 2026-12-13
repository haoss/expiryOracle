package com.expiryoracle.app.presentation.settings

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusState
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.expiryoracle.app.R
import com.expiryoracle.app.domain.settings.AppLanguage
import com.expiryoracle.app.domain.settings.LabIdentity
import com.expiryoracle.app.presentation.components.DiagnosticGridBackground
import com.expiryoracle.app.presentation.components.DiagnosticOutlinedButton
import com.expiryoracle.app.presentation.components.DiagnosticPanel
import com.expiryoracle.app.presentation.components.DiagnosticPrimaryButton
import com.expiryoracle.app.presentation.components.DiagnosticTopBar
import com.expiryoracle.app.presentation.components.oracleSwitchColors
import com.expiryoracle.app.presentation.theme.OracleAmber
import com.expiryoracle.app.presentation.theme.OracleSurfaceElevated
import com.expiryoracle.app.presentation.theme.OracleTeal
import com.expiryoracle.app.presentation.theme.OracleTextPrimary
import com.expiryoracle.app.presentation.theme.OracleTextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    labUnlocked: Boolean,
    soundsUnlocked: Boolean,
    ritualUnlocked: Boolean,
    onPreviewSound: () -> Unit,
    onOpenPremium: () -> Unit,
    onBack: () -> Unit,
    onSessionReset: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val labDraft by viewModel.labDraft.collectAsStateWithLifecycle()

    DiagnosticGridBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            DiagnosticTopBar(
                title = stringResource(R.string.settings_title),
                onBack = onBack
            )

            DiagnosticPanel {
                Text(
                    text = stringResource(R.string.settings_language_section),
                    style = MaterialTheme.typography.labelLarge,
                    color = OracleTeal
                )

                Column(modifier = Modifier.selectableGroup()) {
                    LanguageRow(
                        label = stringResource(R.string.settings_language_en),
                        selected = uiState.selectedLanguage == AppLanguage.ENGLISH,
                        onClick = { viewModel.onLanguageSelected(AppLanguage.ENGLISH) }
                    )
                    LanguageRow(
                        label = stringResource(R.string.settings_language_ru),
                        selected = uiState.selectedLanguage == AppLanguage.RUSSIAN,
                        onClick = { viewModel.onLanguageSelected(AppLanguage.RUSSIAN) }
                    )
                    LanguageRow(
                        label = stringResource(R.string.settings_language_uk),
                        selected = uiState.selectedLanguage == AppLanguage.UKRAINIAN,
                        onClick = { viewModel.onLanguageSelected(AppLanguage.UKRAINIAN) }
                    )
                }
            }

            DiagnosticPanel {
                Text(
                    text = stringResource(R.string.settings_haptics_section),
                    style = MaterialTheme.typography.labelLarge,
                    color = OracleTeal
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.settings_haptics_title),
                            style = MaterialTheme.typography.bodyLarge,
                            color = OracleTextPrimary
                        )
                        Text(
                            text = stringResource(R.string.settings_haptics_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = OracleTextSecondary
                        )
                    }
                    Switch(
                        checked = uiState.hapticsEnabled && uiState.hapticsSupported,
                        onCheckedChange = viewModel::onHapticsToggled,
                        enabled = uiState.hapticsSupported,
                        colors = oracleSwitchColors()
                    )
                }
            }

            PremiumTogglePanel(
                section = stringResource(R.string.settings_sounds_section),
                title = stringResource(R.string.settings_sounds_title),
                subtitle = stringResource(R.string.settings_sounds_subtitle),
                lockedText = stringResource(R.string.settings_sounds_locked),
                unlocked = soundsUnlocked,
                enabled = uiState.soundsEnabled,
                onToggle = { enabled ->
                    viewModel.onSoundsToggled(enabled)
                    if (enabled) onPreviewSound()
                },
                onOpenPremium = onOpenPremium
            )

            PremiumTogglePanel(
                section = stringResource(R.string.settings_ritual_section),
                title = stringResource(R.string.settings_ritual_title),
                subtitle = stringResource(R.string.settings_ritual_subtitle),
                lockedText = stringResource(R.string.settings_ritual_locked),
                unlocked = ritualUnlocked,
                enabled = uiState.ritualEnabled,
                onToggle = viewModel::onRitualToggled,
                onOpenPremium = onOpenPremium
            )

            LabPanel(
                unlocked = labUnlocked,
                draft = labDraft,
                onLabNameChange = viewModel::onLabNameChanged,
                onOperatorTitleChange = viewModel::onOperatorTitleChanged,
                onSave = viewModel::onSaveLab,
                onOpenPremium = onOpenPremium
            )
        }

        if (uiState.pendingLanguage != null) {
            AlertDialog(
                onDismissRequest = viewModel::onDismissLanguageDialog,
                containerColor = OracleSurfaceElevated,
                title = {
                    Text(
                        text = stringResource(R.string.settings_language_change_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = OracleAmber
                    )
                },
                text = {
                    Text(
                        text = stringResource(R.string.settings_language_change_message),
                        style = MaterialTheme.typography.bodyMedium,
                        color = OracleTextPrimary
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = { viewModel.onConfirmLanguageChange(onSessionReset) }
                    ) {
                        Text(
                            text = stringResource(R.string.action_confirm),
                            color = OracleTeal
                        )
                    }
                },
                dismissButton = {
                    TextButton(onClick = viewModel::onDismissLanguageDialog) {
                        Text(
                            text = stringResource(R.string.action_cancel),
                            color = OracleTextSecondary
                        )
                    }
                }
            )
        }
    }
}

@Composable
private fun PremiumTogglePanel(
    section: String,
    title: String,
    subtitle: String,
    lockedText: String,
    unlocked: Boolean,
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
    onOpenPremium: () -> Unit
) {
    DiagnosticPanel {
        Text(
            text = section,
            style = MaterialTheme.typography.labelLarge,
            color = OracleTeal
        )
        if (!unlocked) {
            Text(
                text = lockedText,
                style = MaterialTheme.typography.bodyMedium,
                color = OracleTextSecondary
            )
            DiagnosticOutlinedButton(
                text = stringResource(R.string.certificate_unlock),
                onClick = onOpenPremium,
                modifier = Modifier.fillMaxWidth()
            )
            return@DiagnosticPanel
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = OracleTextPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = OracleTextSecondary
                )
            }
            Switch(
                checked = enabled,
                onCheckedChange = onToggle,
                colors = oracleSwitchColors()
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LabPanel(
    unlocked: Boolean,
    draft: LabDraft,
    onLabNameChange: (String) -> Unit,
    onOperatorTitleChange: (String) -> Unit,
    onSave: () -> Unit,
    onOpenPremium: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    // Keeps the Save button above the keyboard while a field is being edited.
    val saveButtonRequester = remember { BringIntoViewRequester() }
    val showSaveButton: (FocusState) -> Unit = { state ->
        if (state.isFocused) {
            scope.launch {
                delay(350) // let the keyboard finish opening
                saveButtonRequester.bringIntoView()
            }
        }
    }
    val save = {
        focusManager.clearFocus()
        onSave()
    }
    DiagnosticPanel {
        Text(
            text = stringResource(R.string.settings_lab_section),
            style = MaterialTheme.typography.labelLarge,
            color = OracleTeal
        )
        if (!unlocked) {
            Text(
                text = stringResource(R.string.settings_lab_locked),
                style = MaterialTheme.typography.bodyMedium,
                color = OracleTextSecondary
            )
            DiagnosticOutlinedButton(
                text = stringResource(R.string.certificate_unlock),
                onClick = onOpenPremium,
                modifier = Modifier.fillMaxWidth()
            )
            return@DiagnosticPanel
        }
        Text(
            text = stringResource(R.string.settings_lab_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = OracleTextSecondary
        )
        LabField(
            value = draft.name,
            onValueChange = onLabNameChange,
            label = stringResource(R.string.settings_lab_name),
            placeholder = stringResource(R.string.settings_lab_name_hint),
            imeAction = ImeAction.Next,
            onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
            onFocusEvent = showSaveButton
        )
        LabField(
            value = draft.operatorTitle,
            onValueChange = onOperatorTitleChange,
            label = stringResource(R.string.settings_lab_title),
            placeholder = stringResource(R.string.settings_lab_title_hint),
            imeAction = ImeAction.Done,
            onImeAction = save,
            onFocusEvent = showSaveButton
        )
        DiagnosticPrimaryButton(
            text = stringResource(
                if (draft.hasChanges) R.string.settings_lab_save else R.string.settings_lab_saved
            ),
            onClick = save,
            enabled = draft.hasChanges,
            modifier = Modifier.bringIntoViewRequester(saveButtonRequester)
        )
    }
}

@Composable
private fun LabField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    imeAction: ImeAction,
    onImeAction: () -> Unit,
    onFocusEvent: (FocusState) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        supportingText = {
            Text(
                text = "${value.length} / ${LabIdentity.MAX_LENGTH}",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End
            )
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            imeAction = imeAction
        ),
        keyboardActions = KeyboardActions(onAny = { onImeAction() }),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = OracleTextPrimary,
            unfocusedTextColor = OracleTextPrimary,
            focusedBorderColor = OracleTeal,
            focusedLabelColor = OracleTeal,
            cursorColor = OracleTeal,
            unfocusedLabelColor = OracleTextSecondary,
            focusedPlaceholderColor = OracleTextSecondary.copy(alpha = 0.6f),
            unfocusedPlaceholderColor = OracleTextSecondary.copy(alpha = 0.6f),
            focusedSupportingTextColor = OracleTextSecondary,
            unfocusedSupportingTextColor = OracleTextSecondary
        ),
        modifier = Modifier
            .fillMaxWidth()
            .onFocusEvent(onFocusEvent)
    )
}

@Composable
private fun LanguageRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton
            )
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = OracleTextPrimary
        )
        RadioButton(
            selected = selected,
            onClick = null,
            colors = RadioButtonDefaults.colors(selectedColor = OracleTeal)
        )
    }
}
