package com.expiryoracle.app.presentation.premium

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
import com.expiryoracle.app.domain.entitlement.PremiumState
import com.expiryoracle.app.domain.entitlement.PremiumStatus
import com.expiryoracle.app.presentation.components.DiagnosticGridBackground
import com.expiryoracle.app.presentation.components.DiagnosticOutlinedButton
import com.expiryoracle.app.presentation.components.DiagnosticPanel
import com.expiryoracle.app.presentation.components.DiagnosticPrimaryButton
import com.expiryoracle.app.presentation.components.DiagnosticTopBar
import com.expiryoracle.app.presentation.theme.OracleTeal
import com.expiryoracle.app.presentation.theme.OracleTextPrimary
import com.expiryoracle.app.presentation.theme.OracleTextSecondary

@Composable
fun PremiumScreen(
    state: PremiumState,
    onBuy: () -> Unit,
    onRestore: () -> Unit,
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
                title = stringResource(R.string.premium_title),
                onBack = onBack
            )

            DiagnosticPanel {
                Text(
                    text = stringResource(R.string.premium_intro),
                    style = MaterialTheme.typography.bodyMedium,
                    color = OracleTextPrimary
                )
                Text(
                    text = stringResource(R.string.premium_features),
                    style = MaterialTheme.typography.bodyMedium,
                    color = OracleTextPrimary
                )
                Text(
                    text = stringResource(R.string.premium_one_time),
                    style = MaterialTheme.typography.bodyMedium,
                    color = OracleTextSecondary
                )
            }

            DiagnosticPanel {
                Text(
                    text = stringResource(R.string.premium_support),
                    style = MaterialTheme.typography.bodyMedium,
                    color = OracleTeal
                )
            }

            val message = when {
                state.status == PremiumStatus.OWNED -> R.string.premium_owned
                state.status == PremiumStatus.PENDING -> R.string.premium_pending
                state.storeUnavailable -> R.string.premium_unavailable
                state.nothingToRestore -> R.string.premium_nothing_to_restore
                else -> null
            }
            if (message != null) {
                Text(
                    text = stringResource(message),
                    style = MaterialTheme.typography.bodyMedium,
                    color = OracleTeal
                )
            }

            if (state.status == PremiumStatus.NOT_OWNED) {
                state.price?.let { price ->
                    DiagnosticPrimaryButton(
                        text = stringResource(R.string.premium_buy, price),
                        onClick = onBuy
                    )
                }
                DiagnosticOutlinedButton(
                    text = stringResource(R.string.premium_restore),
                    onClick = onRestore
                )
            }
        }
    }
}
