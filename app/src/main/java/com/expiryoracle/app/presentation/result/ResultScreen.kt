package com.expiryoracle.app.presentation.result

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.expiryoracle.app.R
import com.expiryoracle.app.domain.result.ScanResult
import com.expiryoracle.app.domain.settings.LabIdentity
import com.expiryoracle.app.presentation.components.DiagnosticBadge
import com.expiryoracle.app.presentation.components.DiagnosticGridBackground
import com.expiryoracle.app.presentation.components.DiagnosticOutlinedButton
import com.expiryoracle.app.presentation.components.DiagnosticPanel
import com.expiryoracle.app.presentation.components.DiagnosticPrimaryButton
import com.expiryoracle.app.presentation.components.DiagnosticTopBar
import com.expiryoracle.app.presentation.components.conclusionsRes
import com.expiryoracle.app.presentation.components.explanationsRes
import com.expiryoracle.app.presentation.theme.OracleAmber
import com.expiryoracle.app.presentation.theme.OracleBackground
import com.expiryoracle.app.presentation.theme.OracleSurfaceElevated
import com.expiryoracle.app.presentation.theme.OracleTeal
import com.expiryoracle.app.presentation.theme.OracleTealMuted
import com.expiryoracle.app.presentation.theme.OracleTextPrimary
import com.expiryoracle.app.presentation.theme.OracleTextSecondary
import kotlin.random.Random
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ResultScreen(
    scanResult: ScanResult?,
    /** Card types the user may share; the rest are shown as samples. */
    unlockedCards: Set<ResultCardType>,
    /** Custom laboratory; blank when the user has not set one or lacks access. */
    lab: LabIdentity,
    onOpenPremium: () -> Unit,
    onOpenAppeal: () -> Unit,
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
    val coroutineScope = rememberCoroutineScope()
    val cardGraphicsLayer = rememberGraphicsLayer()
    var isSharing by remember { mutableStateOf(false) }
    // Saveable so both survive a visit to the Premium screen and back.
    var cardType by rememberSaveable { mutableStateOf(ResultCardType.REPORT) }
    val certificateNumber = rememberSaveable { newCertificateNumber() }
    val labelSeed = rememberSaveable { Random.nextInt() }
    val isSampleOnly = cardType !in unlockedCards

    val explanations = stringArrayResource(activeResult.objectPack.explanationsRes)
    val conclusions = stringArrayResource(activeResult.objectPack.conclusionsRes)
    // Object packs are shorter than the general list, so wrap the index.
    val safeIndex = activeResult.jokeVariantIndex.mod(
        minOf(explanations.size, conclusions.size).coerceAtLeast(1)
    )
    val explanationText = explanations.getOrElse(safeIndex) { "" }
    val rareVerdict = activeResult.rareVerdict
    val rareVerdicts = stringArrayResource(R.array.rare_verdicts)
    val conclusionText = rareVerdict?.let { rareVerdicts.getOrNull(it.ordinal) }
        ?: conclusions.getOrElse(safeIndex) { "" }

    val confidenceValueText = stringResource(
        R.string.result_oracle_confidence_value,
        activeResult.oracleConfidenceIndex
    )
    val potentialIndexText = stringResource(
        R.string.result_life_potential_index,
        activeResult.lifePotentialIndex
    )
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

                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ResultCardType.entries.forEach { type ->
                        FilterChip(
                            selected = cardType == type,
                            onClick = { cardType = type },
                            label = { Text(stringResource(type.labelRes)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = OracleTealMuted,
                                selectedLabelColor = OracleTeal,
                                labelColor = OracleTextSecondary
                            )
                        )
                    }
                }

                // Shareable screenshot card (captured without action buttons or camera photo)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .drawWithContent {
                            cardGraphicsLayer.record {
                                this@drawWithContent.drawContent()
                            }
                            drawLayer(cardGraphicsLayer)
                        }
                        .background(OracleBackground, RoundedCornerShape(14.dp))
                        .padding(4.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (cardType == ResultCardType.CERTIFICATE) {
                        CertificateCard(
                            number = certificateNumber,
                            confidenceText = confidenceValueText,
                            potentialText = potentialIndexText,
                            conclusionText = conclusionText,
                            lab = lab,
                            isSample = isSampleOnly
                        )
                    } else if (cardType == ResultCardType.LABEL) {
                        LabelCard(
                            seed = labelSeed,
                            objectPack = activeResult.objectPack,
                            lab = lab,
                            isSample = isSampleOnly
                        )
                    } else {
                        DiagnosticBadge(text = stringResource(R.string.result_module_header))

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = OracleSurfaceElevated,
                            border = BorderStroke(1.dp, OracleTeal.copy(alpha = 0.65f))
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.result_oracle_confidence_label),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OracleTextSecondary,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = activeResult.oracleConfidenceIndex.toString(),
                                    style = MaterialTheme.typography.displaySmall,
                                    color = OracleTeal,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = confidenceValueText,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = OracleTextPrimary,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = potentialIndexText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = OracleTextSecondary,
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
                                text = if (rareVerdict != null) {
                                    stringResource(R.string.result_rare_label, rareVerdict.number)
                                } else {
                                    stringResource(R.string.result_conclusion_label)
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = OracleAmber
                            )
                            Text(
                                text = conclusionText,
                                style = MaterialTheme.typography.bodyLarge,
                                color = OracleTextPrimary
                            )
                            if (rareVerdict != null) {
                                Text(
                                    text = stringResource(R.string.result_rare_note),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = OracleTeal
                                )
                            }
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
                    }
                }

                DiagnosticPrimaryButton(
                    text = stringResource(R.string.result_scan_again),
                    onClick = onScanAgain
                )

                if (isSampleOnly) {
                    DiagnosticOutlinedButton(
                        text = stringResource(R.string.certificate_unlock),
                        onClick = onOpenPremium
                    )
                } else {
                    DiagnosticOutlinedButton(
                        text = stringResource(R.string.result_share),
                        onClick = {
                            if (isSharing) return@DiagnosticOutlinedButton
                            isSharing = true
                            coroutineScope.launch {
                                runCatching {
                                    val cardBitmap = cardGraphicsLayer.toImageBitmap().asAndroidBitmap()
                                    val uri = ResultShareFormatter.writeCardPngToCache(context, cardBitmap)
                                    val chooser = ResultShareFormatter.buildImageShareIntent(
                                        context = context,
                                        imageUri = uri,
                                        chooserTitle = shareChooserTitle
                                    )
                                    context.startActivity(chooser)
                                }
                                isSharing = false
                            }
                        }
                    )
                }

                DiagnosticOutlinedButton(
                    text = stringResource(R.string.result_appeal),
                    onClick = onOpenAppeal
                )

                DiagnosticOutlinedButton(
                    text = stringResource(R.string.result_back_home),
                    onClick = onBackHome
                )
            }
        }
    }
}
