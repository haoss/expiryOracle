package com.expiryoracle.app.domain.result

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Ephemeral in-memory holder for the active scan result and any transient
 * scanner notice (e.g. unstable signal). Never persisted to disk.
 */
class ScanSessionHolder {
    private val _activeResult = MutableStateFlow<ScanResult?>(null)
    val activeResult: StateFlow<ScanResult?> = _activeResult.asStateFlow()

    private val _unstableSignalNotice = MutableStateFlow(false)
    val unstableSignalNotice: StateFlow<Boolean> = _unstableSignalNotice.asStateFlow()

    fun setResult(result: ScanResult) {
        _unstableSignalNotice.value = false
        _activeResult.value = result
    }

    fun flagUnstableSignal() {
        _activeResult.value = null
        _unstableSignalNotice.value = true
    }

    fun consumeUnstableSignalNotice(): Boolean {
        val hadNotice = _unstableSignalNotice.value
        _unstableSignalNotice.value = false
        return hadNotice
    }

    fun clearResult() {
        _activeResult.value = null
    }
}
