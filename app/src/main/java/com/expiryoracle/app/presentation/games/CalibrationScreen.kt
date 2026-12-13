package com.expiryoracle.app.presentation.games

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.expiryoracle.app.R
import com.expiryoracle.app.domain.game.CalibrationGauge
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
import kotlinx.coroutines.delay

private const val COOLING_TICK_MS = 100L
private const val READY_PAUSE_MS = 900L

/**
 * Calibration ritual: tap the "quantum sensor" until it is warm, or skip.
 * Either way the scanner opens next; the result does not depend on it.
 */
@Composable
fun CalibrationScreen(
    unlocked: Boolean,
    onTapFeedback: () -> Unit,
    onFinished: () -> Unit,
    onOpenPremium: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    DiagnosticGridBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            DiagnosticTopBar(title = stringResource(R.string.ritual_title), onBack = onBack)
            if (unlocked) {
                Ritual(onTapFeedback = onTapFeedback, onFinished = onFinished)
            } else {
                DiagnosticPanel {
                    Text(
                        text = stringResource(R.string.ritual_intro),
                        style = MaterialTheme.typography.bodyMedium,
                        color = OracleTextPrimary
                    )
                    Text(
                        text = stringResource(R.string.ritual_locked),
                        style = MaterialTheme.typography.bodyMedium,
                        color = OracleTextSecondary
                    )
                }
                DiagnosticPrimaryButton(
                    text = stringResource(R.string.certificate_unlock),
                    onClick = onOpenPremium
                )
                DiagnosticOutlinedButton(
                    text = stringResource(R.string.ritual_to_scanner),
                    onClick = onFinished
                )
            }
        }
    }
}

@Composable
private fun Ritual(onTapFeedback: () -> Unit, onFinished: () -> Unit) {
    var heat by rememberSaveable { mutableFloatStateOf(0f) }
    val gauge = CalibrationGauge(heat)

    LaunchedEffect(Unit) {
        while (true) {
            delay(COOLING_TICK_MS)
            heat = CalibrationGauge(heat).cool(COOLING_TICK_MS / 1000f).heat
        }
    }
    LaunchedEffect(gauge.isComplete) {
        if (gauge.isComplete) {
            delay(READY_PAUSE_MS)
            onFinished()
        }
    }

    Text(
        text = stringResource(R.string.ritual_intro),
        style = MaterialTheme.typography.bodyMedium,
        color = OracleTextSecondary
    )

    val stageText = stringResource(
        when (gauge.stage) {
            0 -> R.string.ritual_stage_cold
            1 -> R.string.ritual_stage_waking
            2 -> R.string.ritual_stage_almost
            else -> R.string.ritual_stage_ready
        }
    )
    val sensorDescription = stringResource(R.string.ritual_sensor_description, gauge.percent)
    // Cold teal until "almost warm", then amber: no muddy blend in between.
    val color = if (gauge.stage >= 2) OracleAmber else OracleTeal

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(220.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button, enabled = !gauge.isComplete) {
                    heat = CalibrationGauge(heat).tap().heat
                    onTapFeedback()
                }
                .semantics { contentDescription = sensorDescription },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 14.dp.toPx()
                val inset = stroke / 2
                val arcSize = Size(size.width - stroke, size.height - stroke)
                drawCircle(color = OracleSurfaceElevated, radius = size.minDimension / 2 - stroke)
                drawArc(
                    color = OracleBorder,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = stroke)
                )
                drawArc(
                    color = color,
                    startAngle = -90f,
                    sweepAngle = 360f * heat,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${gauge.percent}%",
                    style = MaterialTheme.typography.headlineLarge,
                    color = color
                )
                Text(
                    text = stringResource(R.string.ritual_sensor_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = OracleTextSecondary
                )
            }
        }
    }

    Text(
        text = stageText,
        style = MaterialTheme.typography.titleMedium,
        color = if (gauge.isComplete) OracleTeal else OracleTextPrimary,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite }
    )

    DiagnosticOutlinedButton(
        text = stringResource(R.string.ritual_skip),
        onClick = onFinished
    )
    Text(
        text = stringResource(R.string.ritual_note),
        style = MaterialTheme.typography.labelMedium,
        color = OracleTextSecondary,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )
}
