package com.erenkang.momentum.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.erenkang.momentum.data.Habit
import com.erenkang.momentum.data.HabitList
import com.erenkang.momentum.data.HabitRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import java.time.LocalDate
import java.util.UUID

class HabitViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = HabitRepository(app)
    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
    }

    /** null while the first read from disk is still in flight. */
    val habits: StateFlow<List<Habit>?> = repository.habits
        .map<List<Habit>, List<Habit>?> { it }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private fun update(transform: (List<Habit>) -> List<Habit>) {
        viewModelScope.launch {
            val current = habits.value ?: repository.habits.first()
            repository.save(transform(current))
        }
    }

    fun addHabit(name: String, emoji: String, colorIndex: Int) = update { list ->
        list + Habit(
            id = UUID.randomUUID().toString(),
            name = name.trim(),
            emoji = emoji,
            colorIndex = colorIndex,
            createdAtEpochDay = LocalDate.now().toEpochDay(),
        )
    }

    fun updateHabit(id: String, name: String, emoji: String, colorIndex: Int) = update { list ->
        list.map { habit ->
            if (habit.id == id) {
                habit.copy(name = name.trim(), emoji = emoji, colorIndex = colorIndex)
            } else {
                habit
            }
        }
    }

    fun deleteHabit(id: String) = update { list -> list.filterNot { it.id == id } }

    fun toggleCompletion(id: String, epochDay: Long) = update { list ->
        list.map { habit ->
            if (habit.id != id) {
                habit
            } else {
                val completions = if (epochDay in habit.completions) {
                    habit.completions - epochDay
                } else {
                    habit.completions + epochDay
                }
                habit.copy(completions = completions)
            }
        }
    }

    /** Serializes the current habits as a pretty-printed JSON backup. */
    fun exportJson(): String? = habits.value?.let {
        json.encodeToString(HabitList.serializer(), HabitList(it))
    }

    /**
     * Restores habits from a JSON backup, replacing the current data.
     * Returns false when the payload is not a valid backup.
     */
    fun importJson(raw: String): Boolean {
        val imported = runCatching { json.decodeFromString(HabitList.serializer(), raw) }
            .getOrNull() ?: return false
        val habits = imported.habits
            .filter { it.id.isNotBlank() && it.name.isNotBlank() }
            .distinctBy { it.id }
        update { habits }
        return true
    }
}
