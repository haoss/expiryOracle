package com.expiryoracle.app.presentation.settings

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.expiryoracle.app.R
import com.expiryoracle.app.domain.settings.AppLanguage
import com.expiryoracle.app.presentation.components.DiagnosticGridBackground
import com.expiryoracle.app.presentation.components.DiagnosticPanel
import com.expiryoracle.app.presentation.components.DiagnosticTopBar
import com.expiryoracle.app.presentation.theme.OracleAmber
import com.expiryoracle.app.presentation.theme.OracleSurfaceElevated
import com.expiryoracle.app.presentation.theme.OracleTeal
import com.expiryoracle.app.presentation.theme.OracleTextPrimary
import com.expiryoracle.app.presentation.theme.OracleTextSecondary

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
    onSessionReset: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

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
                        colors = SwitchDefaults.colors(checkedThumbColor = OracleTeal)
                    )
                }
            }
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
