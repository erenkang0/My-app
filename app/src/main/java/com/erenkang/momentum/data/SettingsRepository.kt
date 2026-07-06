package com.erenkang.momentum.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class ThemeMode { SYSTEM, LIGHT, DARK, BLACK }

enum class SortMode { CREATED, NAME, STREAK }

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val sortMode: SortMode = SortMode.CREATED,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0,
    val notificationPermissionRequested: Boolean = false,
)

private val Context.settingsStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val SORT_MODE = stringPreferencesKey("sort_mode")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val NOTIF_PERMISSION_REQUESTED = booleanPreferencesKey("notif_permission_requested")
    }

    val settings: Flow<AppSettings> = context.settingsStore.data.map { prefs ->
        AppSettings(
            themeMode = prefs[Keys.THEME_MODE].toEnum(ThemeMode.SYSTEM),
            dynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            sortMode = prefs[Keys.SORT_MODE].toEnum(SortMode.CREATED),
            reminderEnabled = prefs[Keys.REMINDER_ENABLED] ?: false,
            reminderHour = prefs[Keys.REMINDER_HOUR] ?: 20,
            reminderMinute = prefs[Keys.REMINDER_MINUTE] ?: 0,
            notificationPermissionRequested = prefs[Keys.NOTIF_PERMISSION_REQUESTED] ?: false,
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) =
        context.settingsStore.edit { it[Keys.THEME_MODE] = mode.name }

    suspend fun setDynamicColor(enabled: Boolean) =
        context.settingsStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }

    suspend fun setHapticsEnabled(enabled: Boolean) =
        context.settingsStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }

    suspend fun setSortMode(mode: SortMode) =
        context.settingsStore.edit { it[Keys.SORT_MODE] = mode.name }

    suspend fun setReminder(enabled: Boolean, hour: Int, minute: Int) =
        context.settingsStore.edit {
            it[Keys.REMINDER_ENABLED] = enabled
            it[Keys.REMINDER_HOUR] = hour
            it[Keys.REMINDER_MINUTE] = minute
        }

    suspend fun markNotificationPermissionRequested() =
        context.settingsStore.edit { it[Keys.NOTIF_PERMISSION_REQUESTED] = true }
}

private inline fun <reified T : Enum<T>> String?.toEnum(default: T): T =
    this?.let { name -> runCatching { enumValueOf<T>(name) }.getOrNull() } ?: default
