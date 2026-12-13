package com.expiryoracle.app.domain.game

import com.expiryoracle.app.domain.result.ScanResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * The duel round in progress. Memory only: after the process dies the duel
 * starts again from the catalog. Null means no duel is being played.
 */
class DuelSessionHolder {
    private val _round = MutableStateFlow<DuelRound?>(null)
    val round: StateFlow<DuelRound?> = _round.asStateFlow()

    /** True while a scan should count as a duel turn instead of a normal result. */
    val isWaitingForScan: Boolean
        get() = _round.value?.let { !it.isFinished } ?: false

    fun start(round: DuelRound) {
        _round.value = round.rematch()
    }

    fun recordScan(result: ScanResult) {
        _round.update { it?.withScan(result) }
    }

    fun rematch() {
        _round.update { it?.rematch() }
    }

    fun end() {
        _round.value = null
    }
}
