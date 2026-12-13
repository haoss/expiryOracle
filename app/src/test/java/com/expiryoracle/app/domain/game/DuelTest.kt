package com.expiryoracle.app.domain.game

import com.expiryoracle.app.domain.result.ScanResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DuelTest {

    private fun scan(confidence: Int, potential: Int) =
        ScanResult(oracleConfidenceIndex = confidence, lifePotentialIndex = potential, jokeVariantIndex = 0)

    @Test
    fun captainHigherConfidenceWinsEitherSide() {
        val c = DuelChallenge.SHIP_CAPTAIN
        assertEquals(DuelOutcome.A_WINS, c.judge(scan(80, 50), scan(60, 99)))
        assertEquals(DuelOutcome.B_WINS, c.judge(scan(60, 99), scan(80, 50)))
        assertEquals(DuelOutcome.DRAW, c.judge(scan(77, 42), scan(77, 99)))
    }

    @Test
    fun teaStationPotentialClosestToSeventyWins() {
        val c = DuelChallenge.TEA_STATION
        assertEquals(DuelOutcome.A_WINS, c.judge(scan(42, 69), scan(99, 80)))
        assertEquals(DuelOutcome.B_WINS, c.judge(scan(42, 90), scan(99, 72)))
        // 68 and 72 are both 2 away from 70.
        assertEquals(DuelOutcome.DRAW, c.judge(scan(42, 68), scan(99, 72)))
    }

    @Test
    fun mondayKeeperConfidenceClosestToFiftyFiveWins() {
        val c = DuelChallenge.MONDAY_KEEPER
        assertEquals(DuelOutcome.A_WINS, c.judge(scan(55, 0), scan(99, 0)))
        assertEquals(DuelOutcome.B_WINS, c.judge(scan(42, 0), scan(60, 0)))
        assertEquals(DuelOutcome.DRAW, c.judge(scan(50, 0), scan(60, 0)))
    }

    @Test
    fun roundTakesTwoScansAndRematchKeepsSetup() {
        val round = DuelRound(DuelChallenge.TEA_STATION, nameA = 2, nameB = 4)
        assertEquals(0, round.nextTurn)
        assertNull(round.outcome)

        val one = round.withScan(scan(50, 70))
        assertFalse(one.isFinished)
        val two = one.withScan(scan(50, 99))
        assertTrue(two.isFinished)
        assertEquals(DuelOutcome.A_WINS, two.outcome)
        // A third scan is ignored.
        assertEquals(two, two.withScan(scan(99, 70)))

        val rematch = two.rematch()
        assertEquals(DuelRound(DuelChallenge.TEA_STATION, nameA = 2, nameB = 4), rematch)
    }

    @Test
    fun holderCountsScansOnlyWhileARoundWaits() {
        val holder = DuelSessionHolder()
        assertFalse(holder.isWaitingForScan)
        holder.recordScan(scan(60, 60))
        assertNull(holder.round.value)

        holder.start(DuelRound(DuelChallenge.SHIP_CAPTAIN))
        assertTrue(holder.isWaitingForScan)
        holder.recordScan(scan(60, 60))
        holder.recordScan(scan(70, 60))
        assertFalse(holder.isWaitingForScan)
        assertEquals(DuelOutcome.B_WINS, holder.round.value?.outcome)

        holder.rematch()
        assertTrue(holder.isWaitingForScan)
        holder.end()
        assertNull(holder.round.value)
    }

    @Test
    fun sameRoundAlwaysPicksSameRemark() {
        val round = DuelRound(DuelChallenge.SHIP_CAPTAIN)
            .withScan(scan(61, 0))
            .withScan(scan(70, 0))
        assertEquals(round.remarkIndex(2), round.remarkIndex(2))
        assertEquals(1, round.remarkIndex(2))
    }
}
