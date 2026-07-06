package com.erenkang.momentum.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "habits")

/**
 * Persists the habit list as a JSON blob inside Preferences DataStore.
 * The app's data set is small (a handful of habits, one long per completed
 * day), so a single serialized document is simpler and just as fast as a
 * relational store.
 */
class HabitRepository(private val context: Context) {

    private val habitsKey = stringPreferencesKey("habits_json")
    private val json = Json { ignoreUnknownKeys = true }

    val habits: Flow<List<Habit>> = context.dataStore.data.map { prefs ->
        prefs[habitsKey]?.let { raw ->
            runCatching { json.decodeFromString(HabitList.serializer(), raw).habits }
                .getOrDefault(emptyList())
        } ?: emptyList()
    }

    suspend fun save(habits: List<Habit>) {
        context.dataStore.edit { prefs ->
            prefs[habitsKey] = json.encodeToString(HabitList.serializer(), HabitList(habits))
        }
    }
}
