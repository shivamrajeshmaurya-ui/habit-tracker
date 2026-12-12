package com.example

import com.example.data.model.Habit
import com.example.data.model.HabitCompletion
import com.example.data.model.ScheduleType
import com.example.domain.HabitAnalyticsEngine
import com.example.util.DateUtil
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HabitAnalyticsEngineTest {

    @Test
    fun dailyHabitStreak_countsConsecutiveDaysIncludingTodayAndLongest() {
        val today = DateUtil.ymdToEpochDay(2026, 12, 12)
        val habit = Habit(
            id = 1L,
            name = "Reading",
            dailyTargetCount = 1,
            createdAtEpochDay = today - 20
        )
        // Past 5-day streak: today-15..today-11, gap, current 3-day streak: today-2..today
        val completions = listOf(
            HabitCompletion(habitId = 1L, epochDay = today - 15, completedCount = 1),
            HabitCompletion(habitId = 1L, epochDay = today - 14, completedCount = 1),
            HabitCompletion(habitId = 1L, epochDay = today - 13, completedCount = 1),
            HabitCompletion(habitId = 1L, epochDay = today - 12, completedCount = 1),
            HabitCompletion(habitId = 1L, epochDay = today - 11, completedCount = 1),
            HabitCompletion(habitId = 1L, epochDay = today - 2, completedCount = 1),
            HabitCompletion(habitId = 1L, epochDay = today - 1, completedCount = 1),
            HabitCompletion(habitId = 1L, epochDay = today, completedCount = 1)
        )

        val info = HabitAnalyticsEngine.computeHabitStreak(habit, completions, today)
        assertEquals(3, info.currentStreak)
        assertEquals(5, info.longestStreak)
        assertEquals(8, info.totalCompletedDays)
    }

    @Test
    fun multiTargetHabit_onlyCountsWhenTargetReached() {
        val today = DateUtil.ymdToEpochDay(2026, 12, 12)
        val water = Habit(
            id = 2L,
            name = "Drinking Water",
            dailyTargetCount = 8,
            createdAtEpochDay = today - 5
        )
        val completions = listOf(
            HabitCompletion(habitId = 2L, epochDay = today - 2, completedCount = 8),
            HabitCompletion(habitId = 2L, epochDay = today - 1, completedCount = 8),
            HabitCompletion(habitId = 2L, epochDay = today, completedCount = 5) // in progress today
        )

        // Streak stays alive at 2 because yesterday was completed and today is still in progress
        val info = HabitAnalyticsEngine.computeHabitStreak(water, completions, today)
        assertEquals(2, info.currentStreak)
        assertEquals(2, info.totalCompletedDays)
    }

    @Test
    fun customDaysHabit_skipsUnscheduledRestDaysInStreak() {
        // 2026-12-14 is Monday (ISO 1), 2026-12-16 is Wednesday (ISO 3), 2026-12-18 is Friday (ISO 5)
        val mon = DateUtil.ymdToEpochDay(2026, 12, 14)
        val wed = DateUtil.ymdToEpochDay(2026, 12, 16)
        val fri = DateUtil.ymdToEpochDay(2026, 12, 18)
        val mwfMask = (1 shl 0) or (1 shl 2) or (1 shl 4)
        val gym = Habit(
            id = 3L,
            name = "Exercise",
            scheduleType = ScheduleType.CUSTOM_DAYS,
            customDaysMask = mwfMask,
            createdAtEpochDay = mon
        )

        assertTrue(HabitAnalyticsEngine.isScheduledOn(gym, mon))
        assertFalse(HabitAnalyticsEngine.isScheduledOn(gym, mon + 1)) // Tuesday rest day
        assertTrue(HabitAnalyticsEngine.isScheduledOn(gym, wed))

        val completions = listOf(
            HabitCompletion(habitId = 3L, epochDay = mon, completedCount = 1),
            HabitCompletion(habitId = 3L, epochDay = wed, completedCount = 1),
            HabitCompletion(habitId = 3L, epochDay = fri, completedCount = 1)
        )
        val info = HabitAnalyticsEngine.computeHabitStreak(gym, completions, fri)
        assertEquals(3, info.currentStreak)
        assertEquals(3, info.longestStreak)
        assertEquals(100, info.consistencyPercent30d)
    }

    @Test
    fun overallAnalyticsSnapshot_computesWeeklyMonthlyHeatmapAndStreaks() {
        val today = DateUtil.ymdToEpochDay(2026, 12, 12)
        val h1 = Habit(id = 1L, name = "Read", createdAtEpochDay = today - 10)
        val h2 = Habit(id = 2L, name = "Walk", createdAtEpochDay = today - 10)
        val completions = listOf(
            HabitCompletion(habitId = 1L, epochDay = today - 1, completedCount = 1),
            HabitCompletion(habitId = 2L, epochDay = today - 1, completedCount = 1),
            HabitCompletion(habitId = 1L, epochDay = today, completedCount = 1),
            HabitCompletion(habitId = 2L, epochDay = today, completedCount = 1)
        )

        val snapshot = HabitAnalyticsEngine.computeAnalyticsSnapshot(
            habits = listOf(h1, h2),
            completions = completions,
            todayEpochDay = today,
            weekStartsOnMonday = true
        )

        assertEquals(2, snapshot.overallCurrentStreak)
        assertEquals(2, snapshot.overallLongestStreak)
        assertEquals(4, snapshot.totalCompletionsAllTime)
        assertEquals(7, snapshot.weeklyPoints.size)
        assertEquals(30, snapshot.monthlyPoints.size)
        assertEquals(84, snapshot.heatmapDays.size)
    }
}
