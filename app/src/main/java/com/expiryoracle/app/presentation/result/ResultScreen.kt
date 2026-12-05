package com.expiryoracle.app.presentation.result

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.expiryoracle.app.R
import com.expiryoracle.app.domain.result.ScanResult
import com.expiryoracle.app.presentation.components.DiagnosticBadge
import com.expiryoracle.app.presentation.components.DiagnosticGridBackground
import com.expiryoracle.app.presentation.components.DiagnosticOutlinedButton
import com.expiryoracle.app.presentation.components.DiagnosticPanel
import com.expiryoracle.app.presentation.components.DiagnosticPrimaryButton
import com.expiryoracle.app.presentation.components.DiagnosticTopBar
import com.expiryoracle.app.presentation.theme.OracleAmber
import com.expiryoracle.app.presentation.theme.OracleSurfaceElevated
import com.expiryoracle.app.presentation.theme.OracleTeal
import com.expiryoracle.app.presentation.theme.OracleTextPrimary
import com.expiryoracle.app.presentation.theme.OracleTextSecondary

@Composable
fun ResultScreen(
    scanResult: ScanResult?,
    onScanAgain: () -> Unit,
    onBackHome: () -> Unit
) {
    var retainedResult by remember { mutableStateOf(scanResult) }
    if (scanResult != null) {
        retainedResult = scanResult
    }
    val activeResult = retainedResult

    if (activeResult == null) {
        LaunchedEffect(Unit) {
            onBackHome()
        }
        return
    }

    BackHandler(onBack = onBackHome)

    val context = LocalContext.current
    val explanations = stringArrayResource(R.array.result_explanations)
    val conclusions = stringArrayResource(R.array.result_conclusions)
    val safeIndex = activeResult.jokeVariantIndex.coerceIn(
        0,
        minOf(explanations.lastIndex, conclusions.lastIndex).coerceAtLeast(0)
    )
    val explanationText = explanations.getOrElse(safeIndex) { "" }
    val conclusionText = conclusions.getOrElse(safeIndex) { "" }

    val yearsText = pluralStringResource(
        R.plurals.result_years_value,
        activeResult.predictedYears,
        activeResult.predictedYears
    )
    val indexText = stringResource(
        R.string.result_life_potential_index,
        activeResult.lifePotentialIndex
    )
    val appName = stringResource(R.string.app_name)
    val shareDisclaimer = stringResource(R.string.result_share_disclaimer)
    val shareChooserTitle = stringResource(R.string.result_share_chooser_title)

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        visible = true
    }

    DiagnosticGridBackground {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                DiagnosticTopBar(
                    title = stringResource(R.string.result_title),
                    onBack = onBackHome
                )

                DiagnosticBadge(text = stringResource(R.string.result_module_header))

                // Hero forecast card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = OracleSurfaceElevated,
                    border = BorderStroke(1.dp, OracleTeal.copy(alpha = 0.65f))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = yearsText,
                            style = MaterialTheme.typography.displaySmall,
                            color = OracleTeal,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = indexText,
                            style = MaterialTheme.typography.labelLarge,
                            color = OracleTextPrimary,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                DiagnosticPanel {
                    Text(
                        text = stringResource(R.string.result_explanation_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = OracleTeal
                    )
                    Text(
                        text = explanationText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = OracleTextPrimary
                    )
                }

                DiagnosticPanel {
                    Text(
                        text = stringResource(R.string.result_conclusion_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = OracleAmber
                    )
                    Text(
                        text = conclusionText,
                        style = MaterialTheme.typography.bodyLarge,
                        color = OracleTextPrimary
                    )
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = OracleSurfaceElevated.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, OracleAmber.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = stringResource(R.string.result_disclaimer_banner),
                        style = MaterialTheme.typography.bodyMedium,
                        color = OracleTextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                DiagnosticPrimaryButton(
                    text = stringResource(R.string.result_scan_again),
                    onClick = onScanAgain
                )

                DiagnosticOutlinedButton(
                    text = stringResource(R.string.result_share),
                    onClick = {
                        val shareText = ResultShareFormatter.formatShareText(
                            appName = appName,
                            yearsText = yearsText,
                            indexText = indexText,
                            conclusion = conclusionText,
                            entertainmentDisclaimer = shareDisclaimer
                        )
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        val chooser = Intent.createChooser(sendIntent, shareChooserTitle)
                        runCatching { context.startActivity(chooser) }
                    }
                )

                DiagnosticOutlinedButton(
                    text = stringResource(R.string.result_back_home),
                    onClick = onBackHome
                )
            }
        }
    }
}
