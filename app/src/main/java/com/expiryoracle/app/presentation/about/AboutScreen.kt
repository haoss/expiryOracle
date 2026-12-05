package com.expiryoracle.app.presentation.about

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
import com.expiryoracle.app.presentation.components.DiagnosticGridBackground
import com.expiryoracle.app.presentation.components.DiagnosticPanel
import com.expiryoracle.app.presentation.components.DiagnosticTopBar
import com.expiryoracle.app.presentation.theme.OracleTeal
import com.expiryoracle.app.presentation.theme.OracleTextPrimary

@Composable
fun AboutScreen(
    onBack: () -> Unit
) {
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
                title = stringResource(R.string.about_title),
                onBack = onBack
            )

            AboutSection(
                title = stringResource(R.string.about_how_it_works_title),
                body = stringResource(R.string.about_how_it_works_body)
            )
            AboutSection(
                title = stringResource(R.string.about_disclaimer_title),
                body = stringResource(R.string.about_disclaimer_body)
            )
            AboutSection(
                title = stringResource(R.string.about_privacy_title),
                body = stringResource(R.string.about_privacy_body)
            )
        }
    }
}

@Composable
private fun AboutSection(
    title: String,
    body: String
) {
    DiagnosticPanel {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = OracleTeal
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = OracleTextPrimary
        )
    }
}
