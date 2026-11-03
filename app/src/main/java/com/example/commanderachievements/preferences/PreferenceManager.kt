package com.example.commanderachievements.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.commanderachievements.models.Player
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "user_prefs")

@Singleton
class PreferenceManager @Inject constructor(@ApplicationContext private val context: Context) {

    private val playerKey = stringPreferencesKey("player_data")

    suspend fun savePlayer(player: Player) {
        context.dataStore.edit { preferences ->
            preferences[playerKey] = Json.encodeToString(player)
        }
    }

    val playerFlow: Flow<Player?> = context.dataStore.data.map { preferences ->
        preferences[playerKey]?.let {
            Json.decodeFromString<Player>(it)
        }
    }

    suspend fun clearPlayer() {
        context.dataStore.edit { preferences ->
            preferences.remove(playerKey)
        }
    }
}
