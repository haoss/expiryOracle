package com.expiryoracle.app.presentation.analysis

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
import com.expiryoracle.app.presentation.components.DiagnosticPrimaryButton
import com.expiryoracle.app.presentation.components.DiagnosticTopBar
import com.expiryoracle.app.presentation.components.StageStubCard

@Composable
fun AnalysisScreen(
    onBackToScanner: () -> Unit,
    onProceedToResult: () -> Unit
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
                title = stringResource(R.string.analysis_title),
                onBack = onBackToScanner
            )

            StageStubCard(
                title = stringResource(R.string.analysis_title),
                description = stringResource(R.string.analysis_stub_description)
            )

            DiagnosticPrimaryButton(
                text = stringResource(R.string.analysis_open_result_stub),
                onClick = onProceedToResult
            )
        }
    }
}
