package com.expiryoracle.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.expiryoracle.app.domain.settings.AppLanguage
import com.expiryoracle.app.domain.settings.LabIdentity
import com.expiryoracle.app.domain.settings.SettingsRepository
import com.expiryoracle.app.domain.settings.UserSettings
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "expiry_oracle_settings"
)

/**
 * Persists only UI preferences (disclaimer acknowledgment, language, haptics, sounds) and the
 * laboratory name and title the user types for Premium cards. Stays on the device.
 * Never stores camera frames, scan parameters, or diagnostic results.
 */
class DataStoreSettingsRepository(
    private val context: Context
) : SettingsRepository {

    private object Keys {
        val DISCLAIMER_ACCEPTED = booleanPreferencesKey("disclaimer_accepted")
        val LANGUAGE_TAG = stringPreferencesKey("language_tag")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val SOUNDS_ENABLED = booleanPreferencesKey("sounds_enabled")
        val RITUAL_ENABLED = booleanPreferencesKey("ritual_enabled")
        val LAB_NAME = stringPreferencesKey("lab_name")
        val OPERATOR_TITLE = stringPreferencesKey("operator_title")
    }

    override val settingsFlow: Flow<UserSettings> = context.settingsDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            UserSettings(
                disclaimerAccepted = prefs[Keys.DISCLAIMER_ACCEPTED] ?: false,
                language = AppLanguage.fromTag(prefs[Keys.LANGUAGE_TAG]),
                hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
                soundsEnabled = prefs[Keys.SOUNDS_ENABLED] ?: false,
                ritualEnabled = prefs[Keys.RITUAL_ENABLED] ?: true,
                lab = LabIdentity(
                    name = prefs[Keys.LAB_NAME].orEmpty(),
                    operatorTitle = prefs[Keys.OPERATOR_TITLE].orEmpty()
                )
            )
        }

    override suspend fun setDisclaimerAccepted(accepted: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.DISCLAIMER_ACCEPTED] = accepted
        }
    }

    override suspend fun setLanguage(language: AppLanguage) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE_TAG] = language.tag
        }
    }

    override suspend fun setHapticsEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.HAPTICS_ENABLED] = enabled
        }
    }

    override suspend fun setSoundsEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.SOUNDS_ENABLED] = enabled
        }
    }

    override suspend fun setRitualEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.RITUAL_ENABLED] = enabled
        }
    }

    override suspend fun setLabName(name: String) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.LAB_NAME] = LabIdentity.clean(name)
        }
    }

    override suspend fun setOperatorTitle(title: String) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.OPERATOR_TITLE] = LabIdentity.clean(title)
        }
    }
}
