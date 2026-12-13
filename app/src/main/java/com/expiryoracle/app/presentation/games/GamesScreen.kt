package com.expiryoracle.app.presentation.games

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
import com.expiryoracle.app.presentation.components.DiagnosticOutlinedButton
import com.expiryoracle.app.presentation.components.DiagnosticPanel
import com.expiryoracle.app.presentation.components.DiagnosticTopBar
import com.expiryoracle.app.presentation.theme.OracleAmber
import com.expiryoracle.app.presentation.theme.OracleTextPrimary
import com.expiryoracle.app.presentation.theme.OracleTextSecondary

/** "Oracle games" catalog: one tile per released mode. */
@Composable
fun GamesScreen(
    unlocked: Boolean,
    onOpenDuel: () -> Unit,
    onTryRitual: () -> Unit,
    onStartNormalScan: () -> Unit,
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
            DiagnosticTopBar(title = stringResource(R.string.games_title), onBack = onBack)

            Text(
                text = stringResource(R.string.games_intro),
                style = MaterialTheme.typography.bodyMedium,
                color = OracleTextSecondary
            )

            GameTile(
                title = stringResource(R.string.duel_title),
                rules = stringResource(R.string.games_duel_rules),
                note = if (unlocked) null else stringResource(R.string.games_needs_support),
                action = stringResource(R.string.games_open),
                onAction = onOpenDuel
            )

            GameTile(
                title = stringResource(R.string.appeal_title),
                rules = stringResource(R.string.games_appeal_rules),
                note = if (unlocked) null else stringResource(R.string.games_needs_support),
                action = stringResource(R.string.games_appeal_start),
                onAction = onStartNormalScan
            )

            GameTile(
                title = stringResource(R.string.ritual_title),
                rules = stringResource(R.string.games_ritual_rules),
                note = if (unlocked) null else stringResource(R.string.games_needs_support),
                action = stringResource(R.string.games_ritual_try),
                onAction = onTryRitual
            )
        }
    }
}

@Composable
private fun GameTile(
    title: String,
    rules: String,
    note: String?,
    action: String,
    onAction: () -> Unit
) {
    DiagnosticPanel {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = OracleAmber
        )
        Text(
            text = rules,
            style = MaterialTheme.typography.bodyMedium,
            color = OracleTextPrimary
        )
        if (note != null) {
            Text(
                text = note,
                style = MaterialTheme.typography.labelMedium,
                color = OracleTextSecondary
            )
        }
        DiagnosticOutlinedButton(text = action, onClick = onAction)
    }
}
