package com.erenkang.momentum.ui

import android.app.Application
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.erenkang.momentum.data.AppSettings
import com.erenkang.momentum.data.Habit
import com.erenkang.momentum.data.HabitList
import com.erenkang.momentum.data.HabitRepository
import com.erenkang.momentum.data.SettingsRepository
import com.erenkang.momentum.data.SortMode
import com.erenkang.momentum.data.ThemeMode
import com.erenkang.momentum.notify.ReminderScheduler
import com.erenkang.momentum.widget.MomentumWidget
import kotlinx.coroutines.flow.MutableStateFlow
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
    private val settingsRepository = SettingsRepository(app)
    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
    }

    /** null while the first read from disk is still in flight. */
    val habits: StateFlow<List<Habit>?> = repository.habits
        .map<List<Habit>, List<Habit>?> { it }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    /** null while the first read from disk is still in flight. */
    val settings: StateFlow<AppSettings?> = settingsRepository.settings
        .map<AppSettings, AppSettings?> { it }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    /** The habit deleted last, offered for undo via a snackbar. */
    private val _recentlyDeleted = MutableStateFlow<Habit?>(null)
    val recentlyDeleted: StateFlow<Habit?> = _recentlyDeleted

    private fun update(transform: (List<Habit>) -> List<Habit>) {
        viewModelScope.launch {
            val current = habits.value ?: repository.habits.first()
            repository.save(transform(current))
            // Keep the home screen widget in sync with every data change.
            runCatching { MomentumWidget().updateAll(getApplication()) }
        }
    }

    fun addHabit(name: String, emoji: String, colorIndex: Int, weeklyTarget: Int, note: String) =
        update { list ->
            list + Habit(
                id = UUID.randomUUID().toString(),
                name = name.trim(),
                emoji = emoji,
                colorIndex = colorIndex,
                createdAtEpochDay = LocalDate.now().toEpochDay(),
                weeklyTarget = weeklyTarget.coerceIn(1, 7),
                note = note.trim(),
            )
        }

    fun updateHabit(
        id: String,
        name: String,
        emoji: String,
        colorIndex: Int,
        weeklyTarget: Int,
        note: String,
    ) = update { list ->
        list.map { habit ->
            if (habit.id == id) {
                habit.copy(
                    name = name.trim(),
                    emoji = emoji,
                    colorIndex = colorIndex,
                    weeklyTarget = weeklyTarget.coerceIn(1, 7),
                    note = note.trim(),
                )
            } else {
                habit
            }
        }
    }

    fun deleteHabit(id: String) {
        _recentlyDeleted.value = habits.value?.firstOrNull { it.id == id }
        update { list -> list.filterNot { it.id == id } }
    }

    fun undoDelete() {
        val habit = _recentlyDeleted.value ?: return
        _recentlyDeleted.value = null
        update { list -> if (list.any { it.id == habit.id }) list else list + habit }
    }

    fun clearRecentlyDeleted() {
        _recentlyDeleted.value = null
    }

    fun setArchived(id: String, archived: Boolean) = update { list ->
        list.map { if (it.id == id) it.copy(archived = archived) else it }
    }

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

    /** Flat CSV of every completion: one row per habit-day. */
    fun exportCsv(): String? = habits.value?.let { list ->
        buildString {
            appendLine("habit,emoji,date")
            list.forEach { habit ->
                val safeName = habit.name.replace("\"", "\"\"")
                habit.completions.sorted().forEach { day ->
                    appendLine("\"$safeName\",${habit.emoji},${LocalDate.ofEpochDay(day)}")
                }
            }
        }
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

    // ---- Settings -------------------------------------------------------

    fun setThemeMode(mode: ThemeMode) =
        viewModelScope.launch { settingsRepository.setThemeMode(mode) }

    fun setDynamicColor(enabled: Boolean) =
        viewModelScope.launch { settingsRepository.setDynamicColor(enabled) }

    fun setHapticsEnabled(enabled: Boolean) =
        viewModelScope.launch { settingsRepository.setHapticsEnabled(enabled) }

    fun setSortMode(mode: SortMode) =
        viewModelScope.launch { settingsRepository.setSortMode(mode) }

    fun setReminder(enabled: Boolean, hour: Int, minute: Int) = viewModelScope.launch {
        settingsRepository.setReminder(enabled, hour, minute)
        val context = getApplication<Application>()
        if (enabled) {
            ReminderScheduler.schedule(context, hour, minute)
        } else {
            ReminderScheduler.cancel(context)
        }
    }

    fun markNotificationPermissionRequested() =
        viewModelScope.launch { settingsRepository.markNotificationPermissionRequested() }
}
