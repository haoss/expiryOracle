package com.expiryoracle.app.presentation.result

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
fun ResultScreen(
    onScanAgain: () -> Unit,
    onBackHome: () -> Unit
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
                title = stringResource(R.string.result_title),
                onBack = onBackHome
            )

            StageStubCard(
                title = stringResource(R.string.result_title),
                description = stringResource(R.string.result_stub_description)
            )

            DiagnosticPrimaryButton(
                text = stringResource(R.string.result_scan_again),
                onClick = onScanAgain
            )

            DiagnosticOutlinedButton(
                text = stringResource(R.string.result_back_home),
                onClick = onBackHome
            )
        }
    }
}
