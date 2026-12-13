package com.expiryoracle.app.presentation.appeal

import androidx.activity.compose.BackHandler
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.expiryoracle.app.R
import com.expiryoracle.app.domain.game.AppealAnswer
import com.expiryoracle.app.domain.game.AppealArgument
import com.expiryoracle.app.domain.game.AppealProgress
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

/**
 * Appeal to the oracle: argument, the oracle's question, then a ruling.
 * Purely a story on top of the result; the result itself never changes.
 */
@Composable
fun AppealScreen(
    unlocked: Boolean,
    onOpenPremium: () -> Unit,
    onBackToResult: () -> Unit
) {
    // Branch IDs are saved so rotation and a trip to the Support screen keep the step.
    var argumentId by rememberSaveable { mutableStateOf<String?>(null) }
    var answerId by rememberSaveable { mutableStateOf<String?>(null) }
    val progress = AppealProgress(
        argument = AppealArgument.fromId(argumentId),
        answer = AppealAnswer.fromId(answerId)?.takeIf { it.argument.id == argumentId }
    )
    fun update(next: AppealProgress) {
        argumentId = next.argument?.id
        answerId = next.answer?.id
    }
    val goBack = {
        val previous = if (unlocked) progress.back() else null
        if (previous == null) onBackToResult() else update(previous)
    }
    BackHandler(onBack = goBack)

    DiagnosticGridBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            DiagnosticTopBar(title = stringResource(R.string.appeal_title), onBack = goBack)

            if (!unlocked) {
                DiagnosticPanel {
                    Text(
                        text = stringResource(R.string.appeal_intro),
                        style = MaterialTheme.typography.bodyMedium,
                        color = OracleTextPrimary
                    )
                    Text(
                        text = stringResource(R.string.appeal_locked),
                        style = MaterialTheme.typography.bodyMedium,
                        color = OracleTextSecondary
                    )
                }
                DiagnosticPrimaryButton(
                    text = stringResource(R.string.certificate_unlock),
                    onClick = onOpenPremium
                )
                DiagnosticOutlinedButton(
                    text = stringResource(R.string.appeal_back_to_result),
                    onClick = onBackToResult
                )
                return@Column
            }

            Text(
                text = stringResource(R.string.appeal_step, progress.step, 3),
                style = MaterialTheme.typography.labelLarge,
                color = OracleTeal
            )

            val argument = progress.argument
            val answer = progress.answer
            when {
                argument == null -> ArgumentStep(onChoose = { update(progress.choose(it)) })
                answer == null -> QuestionStep(
                    argument = argument,
                    onChoose = { update(progress.choose(it)) },
                    onChangeArgument = { update(AppealProgress()) }
                )
                else -> RulingStep(
                    argument = argument,
                    answer = answer,
                    onBackToResult = onBackToResult,
                    onChangeAnswer = { update(progress.back()!!) },
                    onChangeArgument = { update(AppealProgress()) }
                )
            }
        }
    }
}

@Composable
private fun ArgumentStep(onChoose: (AppealArgument) -> Unit) {
    DiagnosticPanel {
        Text(
            text = stringResource(R.string.appeal_intro),
            style = MaterialTheme.typography.bodyMedium,
            color = OracleTextPrimary
        )
        Text(
            text = stringResource(R.string.appeal_choose_argument),
            style = MaterialTheme.typography.bodyMedium,
            color = OracleTextSecondary
        )
    }
    AppealArgument.entries.forEach { argument ->
        DiagnosticOutlinedButton(
            text = stringResource(argument.textRes),
            onClick = { onChoose(argument) }
        )
    }
}

@Composable
private fun QuestionStep(
    argument: AppealArgument,
    onChoose: (AppealAnswer) -> Unit,
    onChangeArgument: () -> Unit
) {
    DiagnosticPanel {
        Text(
            text = stringResource(R.string.appeal_your_argument, stringResource(argument.textRes)),
            style = MaterialTheme.typography.bodyMedium,
            color = OracleTextSecondary
        )
        Text(
            text = stringResource(R.string.appeal_oracle_asks, stringResource(argument.questionRes)),
            style = MaterialTheme.typography.titleMedium,
            color = OracleAmber
        )
    }
    argument.answers.forEach { answer ->
        DiagnosticOutlinedButton(
            text = stringResource(answer.textRes),
            onClick = { onChoose(answer) }
        )
    }
    DiagnosticOutlinedButton(
        text = stringResource(R.string.appeal_change_argument),
        onClick = onChangeArgument
    )
}

@Composable
private fun RulingStep(
    argument: AppealArgument,
    answer: AppealAnswer,
    onBackToResult: () -> Unit,
    onChangeAnswer: () -> Unit,
    onChangeArgument: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = OracleSurfaceElevated,
        border = BorderStroke(1.dp, OracleAmber.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.appeal_ruling_header),
                style = MaterialTheme.typography.labelLarge,
                color = OracleAmber,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = stringResource(R.string.appeal_your_argument, stringResource(argument.textRes)),
                style = MaterialTheme.typography.bodyMedium,
                color = OracleTextSecondary
            )
            Text(
                text = stringResource(R.string.appeal_your_answer, stringResource(answer.textRes)),
                style = MaterialTheme.typography.bodyMedium,
                color = OracleTextSecondary
            )
            Text(
                text = stringResource(answer.rulingRes),
                style = MaterialTheme.typography.bodyLarge,
                color = OracleTextPrimary
            )
            Text(
                text = stringResource(R.string.appeal_disclaimer),
                style = MaterialTheme.typography.labelMedium,
                color = OracleTextSecondary,
                textAlign = TextAlign.Start
            )
        }
    }
    DiagnosticPrimaryButton(
        text = stringResource(R.string.appeal_back_to_result),
        onClick = onBackToResult
    )
    DiagnosticOutlinedButton(
        text = stringResource(R.string.appeal_change_answer),
        onClick = onChangeAnswer
    )
    DiagnosticOutlinedButton(
        text = stringResource(R.string.appeal_change_argument),
        onClick = onChangeArgument
    )
}
