package com.expiryoracle.app.presentation.appeal

import androidx.annotation.StringRes
import com.expiryoracle.app.R
import com.expiryoracle.app.domain.game.AppealAnswer
import com.expiryoracle.app.domain.game.AppealArgument

@get:StringRes
val AppealArgument.textRes: Int
    get() = when (this) {
        AppealArgument.MONDAY -> R.string.appeal_arg_monday
        AppealArgument.NO_TEA -> R.string.appeal_arg_no_tea
        AppealArgument.DRAWER_WITNESS -> R.string.appeal_arg_drawer
    }

@get:StringRes
val AppealArgument.questionRes: Int
    get() = when (this) {
        AppealArgument.MONDAY -> R.string.appeal_question_monday
        AppealArgument.NO_TEA -> R.string.appeal_question_no_tea
        AppealArgument.DRAWER_WITNESS -> R.string.appeal_question_drawer
    }

@get:StringRes
val AppealAnswer.textRes: Int
    get() = when (this) {
        AppealAnswer.MONDAY_CALENDAR -> R.string.appeal_answer_monday_calendar
        AppealAnswer.MONDAY_SILENCE -> R.string.appeal_answer_monday_silence
        AppealAnswer.TEA_BLACK -> R.string.appeal_answer_tea_black
        AppealAnswer.TEA_COFFEE -> R.string.appeal_answer_tea_coffee
        AppealAnswer.DRAWER_BATTERY -> R.string.appeal_answer_drawer_battery
        AppealAnswer.DRAWER_WIRES -> R.string.appeal_answer_drawer_wires
    }

@get:StringRes
val AppealAnswer.rulingRes: Int
    get() = when (this) {
        AppealAnswer.MONDAY_CALENDAR -> R.string.appeal_ruling_monday_calendar
        AppealAnswer.MONDAY_SILENCE -> R.string.appeal_ruling_monday_silence
        AppealAnswer.TEA_BLACK -> R.string.appeal_ruling_tea_black
        AppealAnswer.TEA_COFFEE -> R.string.appeal_ruling_tea_coffee
        AppealAnswer.DRAWER_BATTERY -> R.string.appeal_ruling_drawer_battery
        AppealAnswer.DRAWER_WIRES -> R.string.appeal_ruling_drawer_wires
    }
