package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.UniverseCharacter
import com.example.data.model.UniverseTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sermef_habitos_prefs")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val UNIVERSE = stringPreferencesKey("selected_universe")
        val LAST_SERMEF_URL = stringPreferencesKey("last_sermef_url")
        val TIME_MODE_DAYS = intPreferencesKey("time_mode_days")

        fun characterKey(universe: UniverseTheme): Preferences.Key<String> =
            stringPreferencesKey("selected_character_${universe.name.lowercase()}")
    }

    val selectedUniverse: Flow<UniverseTheme> = context.dataStore.data.map { prefs ->
        UniverseTheme.fromKey(prefs[Keys.UNIVERSE])
    }

    val selectedCharactersByUniverse: Flow<Map<UniverseTheme, UniverseCharacter>> = context.dataStore.data.map { prefs ->
        UniverseTheme.entries.associateWith { theme ->
            theme.characterById(prefs[Keys.characterKey(theme)])
        }
    }

    val lastSermefUrl: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.LAST_SERMEF_URL]?.takeIf { it.startsWith("https://") } ?: DEFAULT_SERMEF_URL
    }

    /**
     * Time mode target days to reach MAX level (Nv. 7):
     * 30, 45, 60 days, or 0 for free/standard mode (fixed 25 XP/session).
     */
    val timeModeDays: Flow<Int> = context.dataStore.data.map { prefs ->
        val stored = prefs[Keys.TIME_MODE_DAYS] ?: DEFAULT_TIME_MODE_DAYS
        if (stored in ALLOWED_TIME_MODES) stored else DEFAULT_TIME_MODE_DAYS
    }

    suspend fun setUniverse(universe: UniverseTheme) {
        context.dataStore.edit { prefs ->
            prefs[Keys.UNIVERSE] = universe.name
        }
    }

    suspend fun setCharacter(character: UniverseCharacter) {
        context.dataStore.edit { prefs ->
            prefs[Keys.characterKey(character.universe)] = character.id
        }
    }

    suspend fun setLastSermefUrl(url: String) {
        if (url.startsWith("https://ejercicios.sermef.es")) {
            context.dataStore.edit { prefs ->
                prefs[Keys.LAST_SERMEF_URL] = url
            }
        }
    }

    suspend fun setTimeModeDays(days: Int) {
        val valid = if (days in ALLOWED_TIME_MODES) days else DEFAULT_TIME_MODE_DAYS
        context.dataStore.edit { prefs ->
            prefs[Keys.TIME_MODE_DAYS] = valid
        }
    }

    suspend fun resetAllPreferences() {
        context.dataStore.edit { prefs ->
            prefs.clear()
        }
    }

    companion object {
        const val DEFAULT_SERMEF_URL = "https://ejercicios.sermef.es/#/"
        const val TIME_MODE_FREE = 0
        const val DEFAULT_TIME_MODE_DAYS = 30
        val ALLOWED_TIME_MODES = setOf(TIME_MODE_FREE, 30, 45, 60)
    }
}
