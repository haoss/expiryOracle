package com.expiryoracle.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.expiryoracle.app.domain.journal.ExhibitJournalRepository
import com.expiryoracle.app.domain.result.RareVerdict
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.journalDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "expiry_oracle_journal"
)

/** Keeps found rare verdict IDs on the device. Nothing else is written. */
class DataStoreExhibitJournalRepository(
    private val context: Context
) : ExhibitJournalRepository {

    private val foundIds = stringSetPreferencesKey("found_rare_verdicts")

    override val found: Flow<Set<RareVerdict>> = context.journalDataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { prefs ->
            prefs[foundIds].orEmpty().mapNotNullTo(mutableSetOf(), RareVerdict::fromId)
        }

    override suspend fun add(verdict: RareVerdict) {
        context.journalDataStore.edit { prefs ->
            prefs[foundIds] = prefs[foundIds].orEmpty() + verdict.id
        }
    }

    override suspend fun clear() {
        context.journalDataStore.edit { prefs -> prefs.remove(foundIds) }
    }
}
