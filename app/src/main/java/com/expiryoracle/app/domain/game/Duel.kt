package com.expiryoracle.app.domain.game

import com.expiryoracle.app.domain.result.ScanResult
import kotlin.math.abs

enum class DuelIndex { ORACLE_CONFIDENCE, LIFE_POTENTIAL }

enum class DuelOutcome { A_WINS, B_WINS, DRAW }

/**
 * Item duel challenges. [target] null means "higher wins"; otherwise the value
 * closer to [target] wins. Equal values (or equal distances) are a draw, so the
 * order of the scans gives no advantage.
 */
enum class DuelChallenge(val id: String, val index: DuelIndex, val target: Int?) {
    SHIP_CAPTAIN("ship_captain", DuelIndex.ORACLE_CONFIDENCE, target = null),
    TEA_STATION("tea_station", DuelIndex.LIFE_POTENTIAL, target = 70),
    MONDAY_KEEPER("monday_keeper", DuelIndex.ORACLE_CONFIDENCE, target = 55);

    fun valueOf(result: ScanResult): Int = when (index) {
        DuelIndex.ORACLE_CONFIDENCE -> result.oracleConfidenceIndex
        DuelIndex.LIFE_POTENTIAL -> result.lifePotentialIndex
    }

    fun judge(a: ScanResult, b: ScanResult): DuelOutcome {
        val valueA = valueOf(a)
        val valueB = valueOf(b)
        // Positive when A is better.
        val comparison = if (target == null) {
            valueA.compareTo(valueB)
        } else {
            abs(valueB - target).compareTo(abs(valueA - target))
        }
        return when {
            comparison > 0 -> DuelOutcome.A_WINS
            comparison < 0 -> DuelOutcome.B_WINS
            else -> DuelOutcome.DRAW
        }
    }
}

/**
 * One duel round. Names are indexes into the built-in name list, or
 * [DEFAULT_NAME] for "Item A" / "Item B".
 */
data class DuelRound(
    val challenge: DuelChallenge,
    val nameA: Int = DEFAULT_NAME,
    val nameB: Int = DEFAULT_NAME,
    val results: List<ScanResult> = emptyList()
) {
    init {
        require(results.size <= TURNS) { "A duel has only $TURNS turns" }
    }

    val isFinished: Boolean get() = results.size == TURNS

    /** 0-based turn waiting for a scan; [TURNS] once finished. */
    val nextTurn: Int get() = results.size

    val outcome: DuelOutcome?
        get() = if (isFinished) challenge.judge(results[0], results[1]) else null

    /** Records one accepted scan; ignored once both turns are in. */
    fun withScan(result: ScanResult): DuelRound =
        if (isFinished) this else copy(results = results + result)

    /** Same challenge and names, two empty turns. */
    fun rematch(): DuelRound = copy(results = emptyList())

    /** Picks one of [count] remarks; the same round always gets the same one. */
    fun remarkIndex(count: Int): Int {
        if (!isFinished || count <= 0) return 0
        return (challenge.valueOf(results[0]) + challenge.valueOf(results[1])) % count
    }

    companion object {
        const val TURNS = 2
        const val DEFAULT_NAME = -1
    }
}
