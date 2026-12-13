package com.expiryoracle.app.domain.journal

import com.expiryoracle.app.domain.result.RareVerdict
import kotlinx.coroutines.flow.Flow

/**
 * Remembers which rare verdicts the user has found. Stores verdict IDs only:
 * no photos, indexes, dates or anything about the scanned object.
 */
interface ExhibitJournalRepository {
    val found: Flow<Set<RareVerdict>>
    suspend fun add(verdict: RareVerdict)
    suspend fun clear()
}
