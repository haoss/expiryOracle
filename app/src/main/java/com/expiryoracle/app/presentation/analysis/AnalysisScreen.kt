package com.expiryoracle.app.presentation.analysis

import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.expiryoracle.app.BuildConfig
import com.expiryoracle.app.R
import com.expiryoracle.app.core.haptics.HapticsController
import com.expiryoracle.app.core.sound.OracleSound
import com.expiryoracle.app.core.sound.SoundController
import com.expiryoracle.app.presentation.components.DiagnosticBadge
import com.expiryoracle.app.presentation.components.DiagnosticGridBackground
import com.expiryoracle.app.presentation.components.DiagnosticPanel
import com.expiryoracle.app.presentation.theme.OracleAmber
import com.expiryoracle.app.presentation.theme.OracleBorder
import com.expiryoracle.app.presentation.theme.OracleSurface
import com.expiryoracle.app.presentation.theme.OracleSurfaceElevated
import com.expiryoracle.app.presentation.theme.OracleTeal
import com.expiryoracle.app.presentation.theme.OracleTextPrimary
import com.expiryoracle.app.presentation.theme.OracleTextSecondary

@Composable
fun AnalysisScreen(
    viewModel: AnalysisViewModel,
    hapticsController: HapticsController,
    soundController: SoundController,
    onBackToScanner: () -> Unit,
    onProceedToResult: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val view = LocalView.current
    val lifecycleOwner = LocalLifecycleOwner.current

    fun readReduceMotion(): Boolean {
        val scale = runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
        }.getOrDefault(1f)
        return scale == 0f
    }

    var reduceMotion by remember(context) { mutableStateOf(readReduceMotion()) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                reduceMotion = readReduceMotion()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        viewModel.startIfNeeded()
        soundController.play(OracleSound.WARM_UP)
    }

    // A short beep as each new stage starts (the first one overlaps the warm-up).
    LaunchedEffect(uiState.currentStageIndex) {
        if (uiState.currentStageIndex > 0) soundController.play(OracleSound.STAGE_BEEP)
    }

    LaunchedEffect(uiState.destination) {
        when (uiState.destination) {
            AnalysisDestination.NONE -> Unit
            AnalysisDestination.BACK_TO_SCANNER_UNSTABLE -> {
                onBackToScanner()
            }
            AnalysisDestination.RESULT -> {
                hapticsController.performCompletionPulse(view, uiState.hapticsEnabled)
                soundController.play(OracleSound.PRINT)
                onProceedToResult()
            }
        }
    }

    BackHandler {
        viewModel.onRequestCancel()
    }

    val stageLabels = listOf(
        stringResource(R.string.analysis_stage_1),
        stringResource(R.string.analysis_stage_2),
        stringResource(R.string.analysis_stage_3),
        stringResource(R.string.analysis_stage_4),
        stringResource(R.string.analysis_stage_5),
        stringResource(R.string.analysis_stage_6)
    )

    val animatedProgress by animateFloatAsState(
        targetValue = uiState.progress,
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 450),
        label = "analysis_progress"
    )

    DiagnosticGridBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            DiagnosticBadge(text = stringResource(R.string.module_badge, BuildConfig.VERSION_NAME))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.analysis_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = OracleTextPrimary
                )
                Text(
                    text = stringResource(R.string.analysis_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = OracleTeal
                )
            }

            ScannerSweepVisual(reduceMotion = reduceMotion)

            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = OracleTeal,
                trackColor = OracleSurfaceElevated
            )

            DiagnosticPanel {
                stageLabels.forEachIndexed { index, label ->
                    val isCompleted = index < uiState.currentStageIndex ||
                        uiState.destination == AnalysisDestination.RESULT
                    val isCurrent = index == uiState.currentStageIndex &&
                        uiState.destination == AnalysisDestination.NONE
                    AnimatedVisibility(
                        visible = index <= uiState.currentStageIndex,
                        enter = fadeIn(tween(if (reduceMotion) 0 else 250))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (isCompleted) {
                                    Icons.Default.CheckCircle
                                } else {
                                    Icons.Default.RadioButtonUnchecked
                                },
                                contentDescription = null,
                                tint = when {
                                    isCompleted -> OracleTeal
                                    isCurrent -> OracleAmber
                                    else -> OracleTextSecondary
                                },
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isCurrent) OracleTextPrimary else OracleTextSecondary
                            )
                        }
                    }
                }
            }
        }

        if (uiState.showCancelDialog) {
            AlertDialog(
                onDismissRequest = viewModel::onDismissCancelDialog,
                containerColor = OracleSurfaceElevated,
                title = {
                    Text(
                        text = stringResource(R.string.analysis_cancel_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = OracleAmber
                    )
                },
                text = {
                    Text(
                        text = stringResource(R.string.analysis_cancel_message),
                        style = MaterialTheme.typography.bodyMedium,
                        color = OracleTextPrimary
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = { viewModel.onConfirmCancel(onBackToScanner) }
                    ) {
                        Text(
                            text = stringResource(R.string.analysis_cancel_confirm),
                            color = OracleAmber
                        )
                    }
                },
                dismissButton = {
                    TextButton(onClick = viewModel::onDismissCancelDialog) {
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

@Composable
private fun ScannerSweepVisual(reduceMotion: Boolean) {
    val sweepFraction = if (reduceMotion) {
        0.5f
    } else {
        val transition = rememberInfiniteTransition(label = "scanner_beam")
        val value by transition.animateFloat(
            initialValue = 0.08f,
            targetValue = 0.92f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1600, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "beam_y"
        )
        value
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp),
        shape = RoundedCornerShape(12.dp),
        color = OracleSurface,
        border = BorderStroke(1.dp, OracleBorder)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val beamY = size.height * sweepFraction
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            OracleTeal.copy(alpha = 0.35f),
                            Color.Transparent
                        ),
                        startY = (beamY - 24.dp.toPx()).coerceAtLeast(0f),
                        endY = (beamY + 24.dp.toPx()).coerceAtMost(size.height)
                    )
                )
                drawLine(
                    color = OracleTeal,
                    start = Offset(0f, beamY),
                    end = Offset(size.width, beamY),
                    strokeWidth = 2.dp.toPx()
                )
            }
        }
    }
}
