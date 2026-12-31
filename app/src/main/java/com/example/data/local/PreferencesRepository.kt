package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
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

    companion object {
        const val DEFAULT_SERMEF_URL = "https://ejercicios.sermef.es/#/"
    }
}
