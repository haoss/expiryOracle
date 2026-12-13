package com.expiryoracle.app.domain.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AppealProgressTest {

    @Test
    fun everyArgumentHasTwoAnswersAndIdsAreUnique() {
        AppealArgument.entries.forEach { assertEquals(2, it.answers.size) }
        assertEquals(6, AppealAnswer.entries.map { it.id }.toSet().size)
        AppealAnswer.entries.forEach { assertEquals(it, AppealAnswer.fromId(it.id)) }
        AppealArgument.entries.forEach { assertEquals(it, AppealArgument.fromId(it.id)) }
    }

    @Test
    fun allSixBranchesReachARulingAndStepBackOneByOne() {
        AppealAnswer.entries.forEach { answer ->
            val start = AppealProgress()
            val asked = start.choose(answer.argument)
            val ruled = asked.choose(answer)
            assertEquals(listOf(1, 2, 3), listOf(start.step, asked.step, ruled.step))
            assertEquals(asked, ruled.back())
            assertEquals(start, asked.back())
            assertNull(start.back())
        }
    }

    @Test
    fun choosingAnotherArgumentDropsTheOldAnswer() {
        val ruled = AppealProgress()
            .choose(AppealArgument.MONDAY)
            .choose(AppealAnswer.MONDAY_CALENDAR)
        val switched = ruled.choose(AppealArgument.NO_TEA)
        assertEquals(AppealProgress(argument = AppealArgument.NO_TEA), switched)
    }

    @Test(expected = IllegalArgumentException::class)
    fun answerFromAnotherArgumentIsRejected() {
        AppealProgress(argument = AppealArgument.MONDAY, answer = AppealAnswer.TEA_BLACK)
    }
}
