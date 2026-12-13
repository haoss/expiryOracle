package com.expiryoracle.app.presentation.journal

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.expiryoracle.app.R
import com.expiryoracle.app.domain.result.RareVerdict
import com.expiryoracle.app.presentation.components.DiagnosticGridBackground
import com.expiryoracle.app.presentation.components.DiagnosticOutlinedButton
import com.expiryoracle.app.presentation.components.DiagnosticPanel
import com.expiryoracle.app.presentation.components.DiagnosticPrimaryButton
import com.expiryoracle.app.presentation.components.DiagnosticTopBar
import com.expiryoracle.app.presentation.theme.OracleAmber
import com.expiryoracle.app.presentation.theme.OracleBorder
import com.expiryoracle.app.presentation.theme.OracleSurfaceElevated
import com.expiryoracle.app.presentation.theme.OracleTeal
import com.expiryoracle.app.presentation.theme.OracleTextPrimary
import com.expiryoracle.app.presentation.theme.OracleTextSecondary

/**
 * Grid of rare verdicts the user has found. Finds are collected for everyone;
 * reading them needs the Support purchase. Clearing works either way.
 */
@Composable
fun JournalScreen(
    found: Set<RareVerdict>,
    unlocked: Boolean,
    onOpenPremium: () -> Unit,
    onClear: () -> Unit,
    onBack: () -> Unit
) {
    var confirmClear by rememberSaveable { mutableStateOf(false) }
    val texts = stringArrayResource(R.array.rare_verdicts)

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
                title = stringResource(R.string.home_journal),
                onBack = onBack
            )

            DiagnosticPanel {
                Text(
                    text = stringResource(
                        R.string.journal_count,
                        found.size,
                        RareVerdict.entries.size
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = OracleAmber
                )
                Text(
                    text = stringResource(
                        if (unlocked) R.string.journal_subtitle else R.string.journal_locked
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = OracleTextSecondary
                )
            }

            if (unlocked) {
                RareVerdict.entries.chunked(2).forEach { row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        row.forEach { verdict ->
                            ExhibitCell(
                                verdict = verdict,
                                text = texts.getOrNull(verdict.ordinal).takeIf { verdict in found },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            } else {
                DiagnosticPrimaryButton(
                    text = stringResource(R.string.certificate_unlock),
                    onClick = onOpenPremium
                )
            }

            if (found.isNotEmpty()) {
                DiagnosticOutlinedButton(
                    text = stringResource(R.string.journal_clear),
                    onClick = { confirmClear = true }
                )
            }
        }

        if (confirmClear) {
            AlertDialog(
                onDismissRequest = { confirmClear = false },
                containerColor = OracleSurfaceElevated,
                title = {
                    Text(
                        text = stringResource(R.string.journal_clear_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = OracleAmber
                    )
                },
                text = {
                    Text(
                        text = stringResource(R.string.journal_clear_message),
                        style = MaterialTheme.typography.bodyMedium,
                        color = OracleTextPrimary
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        confirmClear = false
                        onClear()
                    }) {
                        Text(text = stringResource(R.string.action_confirm), color = OracleTeal)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { confirmClear = false }) {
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

/** One journal slot: the verdict text once found, "???" until then. */
@Composable
private fun ExhibitCell(
    verdict: RareVerdict,
    text: String?,
    modifier: Modifier = Modifier
) {
    val isFound = text != null
    Surface(
        modifier = modifier.semantics(mergeDescendants = true) {},
        shape = RoundedCornerShape(12.dp),
        color = OracleSurfaceElevated,
        border = BorderStroke(1.dp, if (isFound) OracleAmber.copy(alpha = 0.7f) else OracleBorder)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = stringResource(R.string.journal_number, verdict.number),
                style = MaterialTheme.typography.labelMedium,
                color = if (isFound) OracleAmber else OracleTextSecondary
            )
            Text(
                text = text ?: stringResource(R.string.journal_unknown),
                style = MaterialTheme.typography.bodySmall,
                color = if (isFound) OracleTextPrimary else OracleTextSecondary
            )
        }
    }
}
