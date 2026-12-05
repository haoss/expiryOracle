package com.expiryoracle.app.presentation.scanner

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.expiryoracle.app.R
import com.expiryoracle.app.presentation.components.DiagnosticGridBackground
import com.expiryoracle.app.presentation.components.DiagnosticOutlinedButton
import com.expiryoracle.app.presentation.components.DiagnosticPrimaryButton
import com.expiryoracle.app.presentation.components.DiagnosticTopBar
import com.expiryoracle.app.presentation.components.StageStubCard

@Composable
fun ScannerScreen(
    onBack: () -> Unit,
    onOpenOutdatedImage: () -> Unit,
    onSimulateAnalysis: () -> Unit
) {
    DiagnosticGridBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            DiagnosticTopBar(
                title = stringResource(R.string.scanner_title),
                onBack = onBack
            )

            StageStubCard(
                title = stringResource(R.string.scanner_title),
                description = stringResource(R.string.scanner_stub_description)
            )

            DiagnosticPrimaryButton(
                text = stringResource(R.string.scanner_open_analysis_stub),
                onClick = onSimulateAnalysis
            )

            DiagnosticOutlinedButton(
                text = stringResource(R.string.scanner_open_outdated_stub),
                onClick = onOpenOutdatedImage
            )
        }
    }
}
