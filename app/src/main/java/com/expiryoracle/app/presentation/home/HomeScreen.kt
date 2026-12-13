package com.expiryoracle.app.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.expiryoracle.app.BuildConfig
import com.expiryoracle.app.R
import com.expiryoracle.app.presentation.components.DiagnosticBadge
import com.expiryoracle.app.presentation.components.DiagnosticGridBackground
import com.expiryoracle.app.presentation.components.DiagnosticOutlinedButton
import com.expiryoracle.app.presentation.components.DiagnosticPanel
import com.expiryoracle.app.presentation.components.DiagnosticPrimaryButton
import com.expiryoracle.app.presentation.theme.OracleSurfaceElevated
import com.expiryoracle.app.presentation.theme.OracleTeal
import com.expiryoracle.app.presentation.theme.OracleTextPrimary
import com.expiryoracle.app.presentation.theme.OracleTextSecondary

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onStartDiagnostics: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenPremium: () -> Unit,
    onOpenJournal: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DiagnosticGridBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            DiagnosticBadge(text = stringResource(R.string.module_badge, BuildConfig.VERSION_NAME))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.displaySmall,
                    color = OracleTextPrimary
                )
                Text(
                    text = stringResource(R.string.app_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = OracleTeal
                )
            }

            DiagnosticPanel {
                Text(
                    text = stringResource(R.string.home_entertainment_note),
                    style = MaterialTheme.typography.bodyMedium,
                    color = OracleTextSecondary
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            DiagnosticPrimaryButton(
                text = stringResource(R.string.home_start_diagnostics),
                onClick = { viewModel.onStartDiagnosticsClicked(onStartDiagnostics) },
                enabled = uiState.isLoaded && uiState.isScanUnlocked
            )

            DiagnosticOutlinedButton(
                text = stringResource(R.string.home_how_it_works),
                onClick = onOpenAbout
            )

            DiagnosticOutlinedButton(
                text = stringResource(R.string.home_journal),
                onClick = onOpenJournal
            )

            DiagnosticOutlinedButton(
                text = stringResource(R.string.home_premium),
                onClick = onOpenPremium
            )

            DiagnosticOutlinedButton(
                text = stringResource(R.string.home_settings),
                onClick = onOpenSettings
            )

            DiagnosticOutlinedButton(
                text = stringResource(R.string.home_about_privacy),
                onClick = onOpenAbout
            )
        }

        if (uiState.showDisclaimerDialog) {
            AlertDialog(
                onDismissRequest = {},
                properties = DialogProperties(
                    dismissOnBackPress = false,
                    dismissOnClickOutside = false
                ),
                containerColor = OracleSurfaceElevated,
                title = {
                    Text(
                        text = stringResource(R.string.disclaimer_title),
                        style = MaterialTheme.typography.labelLarge,
                        color = OracleTeal
                    )
                },
                text = {
                    Text(
                        text = stringResource(R.string.disclaimer_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = OracleTextPrimary
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = { viewModel.onDisclaimerConfirmed(onStartDiagnostics) }
                    ) {
                        Text(
                            text = stringResource(R.string.disclaimer_confirm),
                            color = OracleTeal
                        )
                    }
                }
            )
        }
    }
}
