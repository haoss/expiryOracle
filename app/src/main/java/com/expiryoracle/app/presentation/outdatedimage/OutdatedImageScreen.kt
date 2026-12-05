package com.expiryoracle.app.presentation.outdatedimage

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.expiryoracle.app.R
import com.expiryoracle.app.presentation.components.DiagnosticBadge
import com.expiryoracle.app.presentation.components.DiagnosticGridBackground
import com.expiryoracle.app.presentation.components.DiagnosticOutlinedButton
import com.expiryoracle.app.presentation.components.DiagnosticPanel
import com.expiryoracle.app.presentation.components.DiagnosticPrimaryButton
import com.expiryoracle.app.presentation.theme.OracleAmber
import com.expiryoracle.app.presentation.theme.OracleTextPrimary
import com.expiryoracle.app.presentation.theme.OracleTextSecondary

@Composable
fun OutdatedImageScreen(
    onOpenCamera: () -> Unit,
    onBackToScanner: () -> Unit
) {
    DiagnosticGridBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            DiagnosticBadge(text = stringResource(R.string.outdated_title))

            DiagnosticPanel {
                Text(
                    text = stringResource(R.string.outdated_subtitle),
                    style = MaterialTheme.typography.titleMedium,
                    color = OracleAmber
                )
                Text(
                    text = stringResource(R.string.outdated_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = OracleTextPrimary
                )
            }

            DiagnosticPrimaryButton(
                text = stringResource(R.string.outdated_open_camera),
                onClick = onOpenCamera
            )
            DiagnosticOutlinedButton(
                text = stringResource(R.string.outdated_back_to_scanner),
                onClick = onBackToScanner
            )
        }
    }
}
