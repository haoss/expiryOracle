package com.expiryoracle.app.presentation.games

import androidx.annotation.ArrayRes
import androidx.annotation.StringRes
import com.expiryoracle.app.R
import com.expiryoracle.app.domain.game.DuelChallenge
import com.expiryoracle.app.domain.game.DuelIndex

@get:StringRes
val DuelChallenge.titleRes: Int
    get() = when (this) {
        DuelChallenge.SHIP_CAPTAIN -> R.string.duel_challenge_captain
        DuelChallenge.TEA_STATION -> R.string.duel_challenge_tea
        DuelChallenge.MONDAY_KEEPER -> R.string.duel_challenge_monday
    }

@get:StringRes
val DuelChallenge.ruleRes: Int
    get() = when (this) {
        DuelChallenge.SHIP_CAPTAIN -> R.string.duel_rule_captain
        DuelChallenge.TEA_STATION -> R.string.duel_rule_tea
        DuelChallenge.MONDAY_KEEPER -> R.string.duel_rule_monday
    }

/** Winner remarks; each takes the winner's name as %1$s. */
@get:ArrayRes
val DuelChallenge.winRemarksRes: Int
    get() = when (this) {
        DuelChallenge.SHIP_CAPTAIN -> R.array.duel_win_captain
        DuelChallenge.TEA_STATION -> R.array.duel_win_tea
        DuelChallenge.MONDAY_KEEPER -> R.array.duel_win_monday
    }

@get:StringRes
val DuelChallenge.drawRemarkRes: Int
    get() = when (this) {
        DuelChallenge.SHIP_CAPTAIN -> R.string.duel_draw_captain
        DuelChallenge.TEA_STATION -> R.string.duel_draw_tea
        DuelChallenge.MONDAY_KEEPER -> R.string.duel_draw_monday
    }

@get:StringRes
val DuelIndex.labelRes: Int
    get() = when (this) {
        DuelIndex.ORACLE_CONFIDENCE -> R.string.duel_index_confidence
        DuelIndex.LIFE_POTENTIAL -> R.string.duel_index_potential
    }
