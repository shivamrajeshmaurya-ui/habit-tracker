package com.example.domain

import com.example.data.model.DayCompletionSummary
import com.example.data.model.Habit
import com.example.data.model.HabitAnalyticsSnapshot
import com.example.data.model.HabitCompletion
import com.example.data.model.HabitPerformanceItem
import com.example.data.model.HabitStatus
import com.example.data.model.HabitStreakInfo
import com.example.data.model.ScheduleType
import com.example.util.DateUtil
import kotlin.math.roundToInt

/**
 * Pure domain calculation engine for habit scheduling, streaks, progress rings,
 * weekly/monthly charts, and 12-week heatmaps.
 */
object HabitAnalyticsEngine {

    fun isScheduledOn(habit: Habit, epochDay: Long): Boolean {
        return when (habit.scheduleType) {
            ScheduleType.DAILY -> true
            ScheduleType.WEEKLY -> true
            ScheduleType.CUSTOM_DAYS -> {
                val dowIndex = DateUtil.dayOfWeekIso(epochDay) - 1 // 0=Mon..6=Sun
                (habit.customDaysMask and (1 shl dowIndex)) != 0
            }
        }
    }

    fun isHabitCompletedOn(
        habit: Habit,
        completionsByHabitAndDay: Map<Pair<Long, Long>, Int>,
        epochDay: Long
    ): Boolean {
        val count = completionsByHabitAndDay[habit.id to epochDay] ?: 0
        return count >= habit.dailyTargetCount.coerceAtLeast(1)
    }

    fun computeHabitStreak(
        habit: Habit,
        completions: List<HabitCompletion>,
        todayEpochDay: Long
    ): HabitStreakInfo {
        val target = habit.dailyTargetCount.coerceAtLeast(1)
        val completedDays = completions
            .asSequence()
            .filter { it.habitId == habit.id && it.completedCount >= target }
            .map { it.epochDay }
            .toSet()

        val totalCompleted = completedDays.size

        // Current streak: start from today if completed, otherwise allow yesterday so an
        // in-progress day doesn't prematurely break the user's streak.
        var currentStreak = 0
        var cursor = todayEpochDay
        val completedToday = completedDays.contains(todayEpochDay)
        if (!completedToday) {
            cursor = todayEpochDay - 1
        }

        // Walk backward up to 3650 days
        var lookback = 0
        while (lookback < 3650) {
            val scheduled = isScheduledOn(habit, cursor)
            val done = completedDays.contains(cursor)
            if (done) {
                currentStreak++
            } else if (scheduled) {
                break
            }
            cursor--
            lookback++
        }

        // Longest streak across all historical completed days
        var longestStreak = currentStreak
        if (completedDays.isNotEmpty()) {
            val minDay = completedDays.min()
            val maxDay = maxOf(completedDays.max(), todayEpochDay)
            var running = 0
            var d = minDay
            while (d <= maxDay) {
                if (completedDays.contains(d)) {
                    running++
                    if (running > longestStreak) longestStreak = running
                } else if (isScheduledOn(habit, d)) {
                    running = 0
                }
                d++
            }
        }

        // 30-day consistency percentage
        val startWindow = maxOf(
            todayEpochDay - 29L,
            if (habit.createdAtEpochDay > 0L) habit.createdAtEpochDay else todayEpochDay - 29L
        )
        var scheduledInWindow = 0
        var completedInWindow = 0
        var day = startWindow
        while (day <= todayEpochDay) {
            if (isScheduledOn(habit, day)) {
                scheduledInWindow++
                if (completedDays.contains(day)) completedInWindow++
            }
            day++
        }
        val consistency = if (scheduledInWindow == 0) {
            0
        } else {
            ((completedInWindow.toFloat() / scheduledInWindow) * 100f).roundToInt().coerceIn(0, 100)
        }

        return HabitStreakInfo(
            habitId = habit.id,
            currentStreak = currentStreak,
            longestStreak = longestStreak,
            totalCompletedDays = totalCompleted,
            consistencyPercent30d = consistency
        )
    }

    fun computeDaySummary(
        activeHabits: List<Habit>,
        completionsMap: Map<Pair<Long, Long>, Int>,
        epochDay: Long
    ): DayCompletionSummary {
        val scheduled = activeHabits.filter { isScheduledOn(it, epochDay) }
        if (scheduled.isEmpty()) {
            return DayCompletionSummary(epochDay, 0, 0, 0f)
        }
        val done = scheduled.count { isHabitCompletedOn(it, completionsMap, epochDay) }
        return DayCompletionSummary(
            epochDay = epochDay,
            scheduledCount = scheduled.size,
            completedCount = done,
            completionFraction = done.toFloat() / scheduled.size.toFloat()
        )
    }

    /**
     * Overall daily streak: consecutive days where the user completed all scheduled active habits
     * (with at least 1 scheduled habit). Allows today to be in progress if yesterday was completed.
     */
    fun computeOverallDailyStreaks(
        activeHabits: List<Habit>,
        completionsMap: Map<Pair<Long, Long>, Int>,
        todayEpochDay: Long
    ): Pair<Int, Int> {
        if (activeHabits.isEmpty()) return 0 to 0

        fun isPerfectDay(day: Long): Boolean {
            val summary = computeDaySummary(activeHabits, completionsMap, day)
            return summary.scheduledCount > 0 && summary.completedCount == summary.scheduledCount
        }

        var current = 0
        var cursor = if (isPerfectDay(todayEpochDay)) todayEpochDay else todayEpochDay - 1
        var steps = 0
        while (steps < 3650) {
            val summary = computeDaySummary(activeHabits, completionsMap, cursor)
            if (summary.scheduledCount == 0) {
                cursor--
                steps++
                continue
            }
            if (summary.completedCount == summary.scheduledCount) {
                current++
                cursor--
                steps++
            } else {
                break
            }
        }

        val earliestDay = completionsMap.keys.minOfOrNull { it.second } ?: todayEpochDay
        var longest = current
        var running = 0
        var d = minOf(earliestDay, todayEpochDay)
        while (d <= todayEpochDay) {
            val summary = computeDaySummary(activeHabits, completionsMap, d)
            if (summary.scheduledCount > 0) {
                if (summary.completedCount == summary.scheduledCount) {
                    running++
                    if (running > longest) longest = running
                } else {
                    running = 0
                }
            }
            d++
        }

        return current to longest
    }

    fun computeAnalyticsSnapshot(
        habits: List<Habit>,
        completions: List<HabitCompletion>,
        todayEpochDay: Long,
        weekStartsOnMonday: Boolean
    ): HabitAnalyticsSnapshot {
        val activeHabits = habits.filter { it.status == HabitStatus.ACTIVE }
        val completionsMap = completions.associate { (it.habitId to it.epochDay) to it.completedCount }
        val habitLookup = habits.associateBy { it.id }

        val totalCompletionsAllTime = completions.count { c ->
            val target = habitLookup[c.habitId]?.dailyTargetCount?.coerceAtLeast(1) ?: 1
            c.completedCount >= target
        }

        val (overallCurrent, overallLongest) = computeOverallDailyStreaks(
            activeHabits = activeHabits,
            completionsMap = completionsMap,
            todayEpochDay = todayEpochDay
        )

        // Current week 7 days (respecting Monday or Sunday start)
        val todayDowIso = DateUtil.dayOfWeekIso(todayEpochDay) // 1=Mon..7=Sun
        val offsetFromWeekStart = if (weekStartsOnMonday) todayDowIso - 1 else todayDowIso % 7
        val weekStartDay = todayEpochDay - offsetFromWeekStart
        val weeklyPoints = (0L..6L).map { offset ->
            computeDaySummary(activeHabits, completionsMap, weekStartDay + offset)
        }

        // Last 30 days monthly progress series
        val monthlyPoints = (29L downTo 0L).map { delta ->
            computeDaySummary(activeHabits, completionsMap, todayEpochDay - delta)
        }

        // 12-week (84-day) heatmap
        val heatmapDays = (83L downTo 0L).map { delta ->
            computeDaySummary(activeHabits, completionsMap, todayEpochDay - delta)
        }

        // Individual performance
        val performances = activeHabits.map { habit ->
            HabitPerformanceItem(
                habit = habit,
                streakInfo = computeHabitStreak(habit, completions, todayEpochDay)
            )
        }

        val bestPerforming = performances
            .sortedWith(
                compareByDescending<HabitPerformanceItem> { it.streakInfo.consistencyPercent30d }
                    .thenByDescending { it.streakInfo.currentStreak }
            )
            .take(4)

        val mostChallenging = performances
            .sortedWith(
                compareBy<HabitPerformanceItem> { it.streakInfo.consistencyPercent30d }
                    .thenBy { it.streakInfo.currentStreak }
            )
            .take(4)

        val overallConsistency = if (performances.isEmpty()) {
            0
        } else {
            performances.map { it.streakInfo.consistencyPercent30d }.average().roundToInt()
        }

        return HabitAnalyticsSnapshot(
            overallCurrentStreak = overallCurrent,
            overallLongestStreak = overallLongest,
            totalCompletionsAllTime = totalCompletionsAllTime,
            overallConsistencyPercent = overallConsistency,
            weeklyPoints = weeklyPoints,
            monthlyPoints = monthlyPoints,
            heatmapDays = heatmapDays,
            bestPerforming = bestPerforming,
            mostChallenging = mostChallenging
        )
    }
}
