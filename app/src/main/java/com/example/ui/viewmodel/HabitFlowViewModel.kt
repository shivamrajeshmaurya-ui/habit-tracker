package com.example.ui.viewmodel

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.local.HabitDatabase
import com.example.data.model.AccentPalette
import com.example.data.model.Habit
import com.example.data.model.HabitAnalyticsSnapshot
import com.example.data.model.HabitCompletion
import com.example.data.model.HabitStatus
import com.example.data.model.HabitStreakInfo
import com.example.data.model.PresetHabit
import com.example.data.model.UserSettings
import com.example.data.repository.HabitRepository
import com.example.data.repository.LocalHabitRepository
import com.example.data.repository.SettingsRepository
import com.example.domain.HabitAnalyticsEngine
import com.example.util.DateUtil
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class TodayHabitItem(
    val habit: Habit,
    val completedCount: Int,
    val isCompleted: Boolean,
    val streakInfo: HabitStreakInfo
)

data class HabitFlowUiState(
    val todayEpochDay: Long = DateUtil.todayEpochDay(),
    val settings: UserSettings = UserSettings(),
    val allHabits: List<Habit> = emptyList(),
    val allCompletions: List<HabitCompletion> = emptyList(),
    val completionsMap: Map<Pair<Long, Long>, Int> = emptyMap(),
    val todayHabits: List<TodayHabitItem> = emptyList(),
    val todayTotal: Int = 0,
    val todayCompleted: Int = 0,
    val todayRemaining: Int = 0,
    val todayCompletionPercent: Int = 0,
    val todayProgressFraction: Float = 0f,
    val streaksByHabitId: Map<Long, HabitStreakInfo> = emptyMap(),
    val analytics: HabitAnalyticsSnapshot = HabitAnalyticsSnapshot(),
    val calendarYear: Int = DateUtil.epochDayToYmd(DateUtil.todayEpochDay()).year,
    val calendarMonth: Int = DateUtil.epochDayToYmd(DateUtil.todayEpochDay()).month,
    val selectedCalendarDay: Long = DateUtil.todayEpochDay()
)

class HabitFlowViewModel(application: Application) : AndroidViewModel(application) {

    private val database = HabitDatabase.getInstance(application)
    private val habitRepository: HabitRepository = LocalHabitRepository(database.habitDao())
    private val settingsRepository = SettingsRepository(application)

    private val todayEpochFlow = MutableStateFlow(DateUtil.todayEpochDay())
    private val calendarStateFlow = MutableStateFlow(
        Triple(
            DateUtil.epochDayToYmd(DateUtil.todayEpochDay()).year,
            DateUtil.epochDayToYmd(DateUtil.todayEpochDay()).month,
            DateUtil.todayEpochDay()
        )
    )

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    val uiState: StateFlow<HabitFlowUiState> = combine(
        habitRepository.habitsFlow,
        habitRepository.completionsFlow,
        settingsRepository.settingsFlow,
        todayEpochFlow,
        calendarStateFlow
    ) { habits, completions, settings, today, calState ->
        val completionsMap = completions.associate { (it.habitId to it.epochDay) to it.completedCount }
        val streaksByHabit = habits.associate { habit ->
            habit.id to HabitAnalyticsEngine.computeHabitStreak(habit, completions, today)
        }

        val activeScheduledToday = habits
            .filter { it.status == HabitStatus.ACTIVE && HabitAnalyticsEngine.isScheduledOn(it, today) }

        val todayItems = activeScheduledToday.map { habit ->
            val count = completionsMap[habit.id to today] ?: 0
            val done = count >= habit.dailyTargetCount.coerceAtLeast(1)
            TodayHabitItem(
                habit = habit,
                completedCount = count,
                isCompleted = done,
                streakInfo = streaksByHabit[habit.id] ?: HabitStreakInfo(habit.id, 0, 0, 0, 0)
            )
        }

        val total = todayItems.size
        val completed = todayItems.count { it.isCompleted }
        val remaining = (total - completed).coerceAtLeast(0)
        val fraction = if (total == 0) 0f else completed.toFloat() / total.toFloat()
        val percent = (fraction * 100f).roundToInt().coerceIn(0, 100)

        val analytics = HabitAnalyticsEngine.computeAnalyticsSnapshot(
            habits = habits,
            completions = completions,
            todayEpochDay = today,
            weekStartsOnMonday = settings.weekStartsOnMonday
        )

        HabitFlowUiState(
            todayEpochDay = today,
            settings = settings,
            allHabits = habits,
            allCompletions = completions,
            completionsMap = completionsMap,
            todayHabits = todayItems,
            todayTotal = total,
            todayCompleted = completed,
            todayRemaining = remaining,
            todayCompletionPercent = percent,
            todayProgressFraction = fraction,
            streaksByHabitId = streaksByHabit,
            analytics = analytics,
            calendarYear = calState.first,
            calendarMonth = calState.second,
            selectedCalendarDay = calState.third
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HabitFlowUiState()
    )

    fun refreshTodayDate() {
        val current = DateUtil.todayEpochDay()
        if (current != todayEpochFlow.value) {
            todayEpochFlow.value = current
        }
    }

    fun saveHabit(habit: Habit) {
        viewModelScope.launch {
            val isNew = habit.id == 0L
            habitRepository.saveHabit(habit)
            _toastEvents.tryEmit(if (isNew) "Added \"${habit.name}\"" else "Updated \"${habit.name}\"")
        }
    }

    fun addPresetHabit(preset: PresetHabit) {
        viewModelScope.launch {
            val existing = uiState.value.allHabits.any {
                it.name.equals(preset.name, ignoreCase = true) && it.status != HabitStatus.ARCHIVED
            }
            if (existing) {
                _toastEvents.tryEmit("\"${preset.name}\" is already in your habits")
                return@launch
            }
            habitRepository.saveHabit(
                Habit(
                    name = preset.name,
                    description = preset.description,
                    iconKey = preset.iconKey,
                    isEmoji = preset.isEmoji,
                    colorHex = preset.colorHex,
                    category = preset.category,
                    dailyTargetCount = preset.dailyTargetCount,
                    unitLabel = preset.unitLabel,
                    reminderEnabled = false,
                    reminderHour = preset.reminderHour,
                    reminderMinute = preset.reminderMinute,
                    createdAtEpochDay = DateUtil.todayEpochDay()
                )
            )
            _toastEvents.tryEmit("Added \"${preset.name}\" to your flow")
        }
    }

    fun deleteHabit(habit: Habit) {
        viewModelScope.launch {
            habitRepository.deleteHabit(habit.id)
            _toastEvents.tryEmit("Deleted \"${habit.name}\"")
        }
    }

    fun updateHabitStatus(habit: Habit, status: HabitStatus) {
        viewModelScope.launch {
            habitRepository.updateHabitStatus(habit, status)
            val label = when (status) {
                HabitStatus.ACTIVE -> "Resumed"
                HabitStatus.PAUSED -> "Paused"
                HabitStatus.ARCHIVED -> "Archived"
            }
            _toastEvents.tryEmit("$label \"${habit.name}\"")
        }
    }

    fun stepHabitToday(habit: Habit) {
        viewModelScope.launch {
            habitRepository.stepHabitCompletion(habit, todayEpochFlow.value)
        }
    }

    fun toggleHabitOnDay(habit: Habit, epochDay: Long) {
        viewModelScope.launch {
            val isDone = HabitAnalyticsEngine.isHabitCompletedOn(
                habit,
                uiState.value.completionsMap,
                epochDay
            )
            habitRepository.setHabitCompleted(habit, epochDay, !isDone)
        }
    }

    fun shiftCalendarMonth(delta: Int) {
        val (y, m, sel) = calendarStateFlow.value
        val (ny, nm) = DateUtil.shiftMonth(y, m, delta)
        calendarStateFlow.value = Triple(ny, nm, sel)
    }

    fun jumpCalendarToToday() {
        val today = DateUtil.todayEpochDay()
        todayEpochFlow.value = today
        val ymd = DateUtil.epochDayToYmd(today)
        calendarStateFlow.value = Triple(ymd.year, ymd.month, today)
    }

    fun selectCalendarDay(epochDay: Long) {
        val ymd = DateUtil.epochDayToYmd(epochDay)
        calendarStateFlow.value = Triple(ymd.year, ymd.month, epochDay)
    }

    fun updateDisplayName(name: String) {
        viewModelScope.launch {
            settingsRepository.setDisplayName(name)
            _toastEvents.tryEmit("Profile name updated")
        }
    }

    fun updateBrandName(name: String) {
        viewModelScope.launch {
            settingsRepository.setBrandName(name)
            _toastEvents.tryEmit("Brand title updated")
        }
    }

    fun setDarkTheme(isDark: Boolean) {
        viewModelScope.launch { settingsRepository.setDarkTheme(isDark) }
    }

    fun setAccentPalette(palette: AccentPalette) {
        viewModelScope.launch { settingsRepository.setAccentPalette(palette) }
    }

    fun setWeekStartsOnMonday(startsMonday: Boolean) {
        viewModelScope.launch { settingsRepository.setWeekStartsOnMonday(startsMonday) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            if (enabled) ensureNotificationChannel()
            settingsRepository.setNotificationsEnabled(enabled)
            _toastEvents.tryEmit(if (enabled) "Daily reminders enabled" else "Reminders paused")
        }
    }

    fun setDailyReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            settingsRepository.setDailyReminderTime(hour, minute)
            _toastEvents.tryEmit("Reminder set for ${DateUtil.formatTime(hour, minute)}")
        }
    }

    fun resetStatistics() {
        viewModelScope.launch {
            habitRepository.resetAllStatistics()
            _toastEvents.tryEmit("All completion statistics reset")
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            habitRepository.clearAllData()
            _toastEvents.tryEmit("All habits and history cleared")
        }
    }

    fun exportDataJson(onReady: (String) -> Unit) {
        viewModelScope.launch {
            val s = uiState.value.settings
            val json = habitRepository.exportAllDataAsJson(s.displayName, s.brandName)
            onReady(json)
        }
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val app = getApplication<Application>()
            val manager = app.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            val channel = NotificationChannel(
                "habitflow_reminders",
                app.getString(R.string.reminder_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = app.getString(R.string.reminder_channel_description)
            }
            manager?.createNotificationChannel(channel)
        }
    }
}
