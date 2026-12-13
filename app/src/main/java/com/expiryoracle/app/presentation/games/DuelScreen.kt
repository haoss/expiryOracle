package com.expiryoracle.app.presentation.games

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.expiryoracle.app.R
import com.expiryoracle.app.domain.game.DuelChallenge
import com.expiryoracle.app.domain.game.DuelOutcome
import com.expiryoracle.app.domain.game.DuelRound
import com.expiryoracle.app.presentation.components.DiagnosticGridBackground
import com.expiryoracle.app.presentation.components.DiagnosticOutlinedButton
import com.expiryoracle.app.presentation.components.DiagnosticPanel
import com.expiryoracle.app.presentation.components.DiagnosticPrimaryButton
import com.expiryoracle.app.presentation.components.DiagnosticTopBar
import com.expiryoracle.app.presentation.theme.OracleAmber
import com.expiryoracle.app.presentation.theme.OracleSurfaceElevated
import com.expiryoracle.app.presentation.theme.OracleTeal
import com.expiryoracle.app.presentation.theme.OracleTealMuted
import com.expiryoracle.app.presentation.theme.OracleTextPrimary
import com.expiryoracle.app.presentation.theme.OracleTextSecondary

/** Display name for a duel participant: a built-in name or "Item A/B". */
@Composable
fun duelName(index: Int, side: Int): String {
    val names = stringArrayResource(R.array.duel_names)
    return names.getOrNull(index)
        ?: stringResource(if (side == 0) R.string.duel_item_a else R.string.duel_item_b)
}

/**
 * Item duel: pick a challenge and names, scan two items, read the verdict.
 * The round itself lives in [com.expiryoracle.app.domain.game.DuelSessionHolder].
 */
@Composable
fun DuelScreen(
    unlocked: Boolean,
    round: DuelRound?,
    onStart: (DuelRound) -> Unit,
    onScanNext: () -> Unit,
    onRematch: () -> Unit,
    onOtherChallenge: () -> Unit,
    onExit: () -> Unit,
    onOpenPremium: () -> Unit
) {
    var confirmExit by rememberSaveable { mutableStateOf(false) }
    val inProgress = unlocked && round != null && !round.isFinished
    val leave = { if (inProgress) confirmExit = true else onExit() }
    BackHandler(onBack = leave)

    DiagnosticGridBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            DiagnosticTopBar(title = stringResource(R.string.duel_title), onBack = leave)

            when {
                !unlocked -> LockedDuel(onOpenPremium = onOpenPremium)
                round == null -> DuelSetup(onStart = onStart)
                !round.isFinished -> DuelTurn(
                    round = round,
                    onScanNext = onScanNext,
                    onExit = { confirmExit = true }
                )
                else -> DuelVerdict(
                    round = round,
                    onRematch = onRematch,
                    onOtherChallenge = onOtherChallenge,
                    onExit = onExit
                )
            }
        }

        if (confirmExit) {
            AlertDialog(
                onDismissRequest = { confirmExit = false },
                containerColor = OracleSurfaceElevated,
                title = {
                    Text(
                        text = stringResource(R.string.duel_exit_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = OracleAmber
                    )
                },
                text = {
                    Text(
                        text = stringResource(R.string.duel_exit_message),
                        style = MaterialTheme.typography.bodyMedium,
                        color = OracleTextPrimary
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        confirmExit = false
                        onExit()
                    }) {
                        Text(text = stringResource(R.string.action_confirm), color = OracleTeal)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { confirmExit = false }) {
                        Text(text = stringResource(R.string.action_cancel), color = OracleTextSecondary)
                    }
                }
            )
        }
    }
}

@Composable
private fun ChallengeRules() {
    DuelChallenge.entries.forEach { challenge ->
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = stringResource(challenge.titleRes),
                style = MaterialTheme.typography.bodyLarge,
                color = OracleTextPrimary
            )
            Text(
                text = stringResource(challenge.ruleRes),
                style = MaterialTheme.typography.bodyMedium,
                color = OracleTextSecondary
            )
        }
    }
}

@Composable
private fun LockedDuel(onOpenPremium: () -> Unit) {
    DiagnosticPanel {
        Text(
            text = stringResource(R.string.duel_intro),
            style = MaterialTheme.typography.bodyMedium,
            color = OracleTextPrimary
        )
        ChallengeRules()
        Text(
            text = stringResource(R.string.duel_locked),
            style = MaterialTheme.typography.bodyMedium,
            color = OracleTextSecondary
        )
    }
    DiagnosticPrimaryButton(
        text = stringResource(R.string.certificate_unlock),
        onClick = onOpenPremium
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DuelSetup(onStart: (DuelRound) -> Unit) {
    var challengeId by rememberSaveable { mutableStateOf<String?>(null) }
    var nameA by rememberSaveable { mutableIntStateOf(DuelRound.DEFAULT_NAME) }
    var nameB by rememberSaveable { mutableIntStateOf(DuelRound.DEFAULT_NAME) }
    val challenge = DuelChallenge.entries.firstOrNull { it.id == challengeId }
    val names = stringArrayResource(R.array.duel_names)

    DiagnosticPanel {
        Text(
            text = stringResource(R.string.duel_intro),
            style = MaterialTheme.typography.bodyMedium,
            color = OracleTextPrimary
        )
    }

    DiagnosticPanel {
        Text(
            text = stringResource(R.string.duel_choose_challenge),
            style = MaterialTheme.typography.labelLarge,
            color = OracleTeal
        )
        Column(modifier = Modifier.selectableGroup()) {
            DuelChallenge.entries.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = item == challenge,
                            onClick = { challengeId = item.id },
                            role = Role.RadioButton
                        )
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = item == challenge,
                        onClick = null,
                        colors = RadioButtonDefaults.colors(selectedColor = OracleTeal)
                    )
                    Column(
                        modifier = Modifier.padding(start = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = stringResource(item.titleRes),
                            style = MaterialTheme.typography.bodyLarge,
                            color = OracleTextPrimary
                        )
                        Text(
                            text = stringResource(item.ruleRes),
                            style = MaterialTheme.typography.bodyMedium,
                            color = OracleTextSecondary
                        )
                    }
                }
            }
        }
    }

    DiagnosticPanel {
        Text(
            text = stringResource(R.string.duel_names),
            style = MaterialTheme.typography.labelLarge,
            color = OracleTeal
        )
        listOf(0, 1).forEach { side ->
            val selected = if (side == 0) nameA else nameB
            Text(
                text = stringResource(if (side == 0) R.string.duel_item_a else R.string.duel_item_b),
                style = MaterialTheme.typography.bodyMedium,
                color = OracleTextSecondary
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (listOf(DuelRound.DEFAULT_NAME) + names.indices).forEach { index ->
                    FilterChip(
                        selected = selected == index,
                        onClick = { if (side == 0) nameA = index else nameB = index },
                        label = { Text(duelName(index, side)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = OracleTealMuted,
                            selectedLabelColor = OracleTeal,
                            labelColor = OracleTextSecondary
                        )
                    )
                }
            }
        }
    }

    DiagnosticPrimaryButton(
        text = stringResource(R.string.duel_start),
        onClick = { challenge?.let { onStart(DuelRound(it, nameA, nameB)) } },
        enabled = challenge != null
    )
}

@Composable
private fun DuelTurn(
    round: DuelRound,
    onScanNext: () -> Unit,
    onExit: () -> Unit
) {
    val side = round.nextTurn
    val name = duelName(if (side == 0) round.nameA else round.nameB, side)
    DiagnosticPanel {
        Text(
            text = stringResource(round.challenge.titleRes),
            style = MaterialTheme.typography.titleMedium,
            color = OracleAmber
        )
        Text(
            text = stringResource(round.challenge.ruleRes),
            style = MaterialTheme.typography.bodyMedium,
            color = OracleTextSecondary
        )
    }
    DiagnosticPanel {
        Text(
            text = stringResource(R.string.duel_turn, side + 1, DuelRound.TURNS),
            style = MaterialTheme.typography.labelLarge,
            color = OracleTeal
        )
        Text(
            text = stringResource(
                if (side == 0) R.string.duel_turn_first else R.string.duel_turn_second,
                name
            ),
            style = MaterialTheme.typography.bodyLarge,
            color = OracleTextPrimary
        )
    }
    DiagnosticPrimaryButton(
        text = stringResource(R.string.duel_scan_item, name),
        onClick = onScanNext
    )
    DiagnosticOutlinedButton(
        text = stringResource(R.string.duel_exit),
        onClick = onExit
    )
}

@Composable
private fun DuelVerdict(
    round: DuelRound,
    onRematch: () -> Unit,
    onOtherChallenge: () -> Unit,
    onExit: () -> Unit
) {
    val challenge = round.challenge
    val nameA = duelName(round.nameA, 0)
    val nameB = duelName(round.nameB, 1)
    val outcome = round.outcome ?: DuelOutcome.DRAW
    val winRemarks = stringArrayResource(challenge.winRemarksRes)
    val winner = when (outcome) {
        DuelOutcome.A_WINS -> nameA
        DuelOutcome.B_WINS -> nameB
        DuelOutcome.DRAW -> null
    }
    val remark = if (winner != null) {
        winRemarks.getOrElse(round.remarkIndex(winRemarks.size)) { "" }.format(winner)
    } else {
        stringResource(challenge.drawRemarkRes)
    }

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
                text = stringResource(R.string.duel_verdict_header),
                style = MaterialTheme.typography.labelLarge,
                color = OracleAmber,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = stringResource(challenge.titleRes),
                style = MaterialTheme.typography.titleMedium,
                color = OracleTextPrimary
            )
            Text(
                text = if (challenge.target != null) {
                    stringResource(
                        R.string.duel_compared_target,
                        stringResource(challenge.index.labelRes),
                        challenge.target
                    )
                } else {
                    stringResource(challenge.index.labelRes)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = OracleTextSecondary
            )
            listOf(nameA to round.results[0], nameB to round.results[1]).forEach { (name, result) ->
                Text(
                    text = stringResource(R.string.duel_score_line, name, challenge.valueOf(result)),
                    style = MaterialTheme.typography.bodyLarge,
                    color = OracleTextPrimary
                )
            }
            Text(
                text = if (winner != null) {
                    stringResource(R.string.duel_winner, winner)
                } else {
                    stringResource(R.string.duel_draw)
                },
                style = MaterialTheme.typography.titleMedium,
                color = OracleTeal
            )
            Text(
                text = remark,
                style = MaterialTheme.typography.bodyLarge,
                color = OracleTextPrimary
            )
            Text(
                text = stringResource(R.string.appeal_disclaimer),
                style = MaterialTheme.typography.labelMedium,
                color = OracleTextSecondary
            )
        }
    }
    DiagnosticPrimaryButton(
        text = stringResource(R.string.duel_rematch),
        onClick = onRematch
    )
    DiagnosticOutlinedButton(
        text = stringResource(R.string.duel_other_challenge),
        onClick = onOtherChallenge
    )
    DiagnosticOutlinedButton(
        text = stringResource(R.string.duel_to_catalog),
        onClick = onExit
    )
}
