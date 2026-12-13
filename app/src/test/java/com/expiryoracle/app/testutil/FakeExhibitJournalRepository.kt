package com.expiryoracle.app.testutil

import com.expiryoracle.app.domain.journal.ExhibitJournalRepository
import com.expiryoracle.app.domain.result.RareVerdict
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class FakeExhibitJournalRepository : ExhibitJournalRepository {
    val state = MutableStateFlow<Set<RareVerdict>>(emptySet())
    override val found: Flow<Set<RareVerdict>> = state

    override suspend fun add(verdict: RareVerdict) {
        state.update { it + verdict }
    }

    override suspend fun clear() {
        state.value = emptySet()
    }
}
