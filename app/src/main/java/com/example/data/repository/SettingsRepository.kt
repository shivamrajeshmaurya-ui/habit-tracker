package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AccentPalette
import com.example.data.model.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.habitFlowDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "habitflow_settings"
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val BRAND_NAME = stringPreferencesKey("brand_name")
        val IS_DARK_THEME = booleanPreferencesKey("is_dark_theme")
        val ACCENT_PALETTE = stringPreferencesKey("accent_palette")
        val WEEK_STARTS_MONDAY = booleanPreferencesKey("week_starts_monday")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val REMINDER_HOUR = intPreferencesKey("daily_reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("daily_reminder_minute")
    }

    val settingsFlow: Flow<UserSettings> = context.habitFlowDataStore.data.map { prefs ->
        UserSettings(
            displayName = prefs[Keys.DISPLAY_NAME] ?: "Shivam",
            brandName = prefs[Keys.BRAND_NAME] ?: "HabitFlow",
            isDarkTheme = prefs[Keys.IS_DARK_THEME] ?: true,
            accentPalette = prefs[Keys.ACCENT_PALETTE]
                ?.let { runCatching { AccentPalette.valueOf(it) }.getOrNull() }
                ?: AccentPalette.SAPPHIRE,
            weekStartsOnMonday = prefs[Keys.WEEK_STARTS_MONDAY] ?: true,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: false,
            dailyReminderHour = prefs[Keys.REMINDER_HOUR] ?: 9,
            dailyReminderMinute = prefs[Keys.REMINDER_MINUTE] ?: 0
        )
    }

    suspend fun setDisplayName(name: String) {
        context.habitFlowDataStore.edit { it[Keys.DISPLAY_NAME] = name.trim().ifEmpty { "Shivam" } }
    }

    suspend fun setBrandName(name: String) {
        context.habitFlowDataStore.edit { it[Keys.BRAND_NAME] = name.trim().ifEmpty { "HabitFlow" } }
    }

    suspend fun setDarkTheme(isDark: Boolean) {
        context.habitFlowDataStore.edit { it[Keys.IS_DARK_THEME] = isDark }
    }

    suspend fun setAccentPalette(palette: AccentPalette) {
        context.habitFlowDataStore.edit { it[Keys.ACCENT_PALETTE] = palette.name }
    }

    suspend fun setWeekStartsOnMonday(startsMonday: Boolean) {
        context.habitFlowDataStore.edit { it[Keys.WEEK_STARTS_MONDAY] = startsMonday }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.habitFlowDataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setDailyReminderTime(hour: Int, minute: Int) {
        context.habitFlowDataStore.edit {
            it[Keys.REMINDER_HOUR] = hour.coerceIn(0, 23)
            it[Keys.REMINDER_MINUTE] = minute.coerceIn(0, 59)
        }
    }
}
