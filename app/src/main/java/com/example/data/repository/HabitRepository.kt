package com.example.data.repository

import com.example.data.local.HabitCompletionEntity
import com.example.data.local.HabitDao
import com.example.data.local.toDomain
import com.example.data.local.toEntity
import com.example.data.model.Habit
import com.example.data.model.HabitCompletion
import com.example.data.model.HabitStatus
import com.example.util.DateUtil
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Abstracted repository contract so cloud sync / remote database & auth
 * can be swapped in seamlessly in future versions.
 */
interface HabitRepository {
    val habitsFlow: Flow<List<Habit>>
    val completionsFlow: Flow<List<HabitCompletion>>

    suspend fun saveHabit(habit: Habit): Long
    suspend fun deleteHabit(habitId: Long)
    suspend fun updateHabitStatus(habit: Habit, newStatus: HabitStatus)

    /**
     * Advances a habit's completion count for [epochDay].
     * For single-target habits (dailyTargetCount == 1), toggles 0 <-> 1.
     * For multi-target habits, increments up to target, and wraps back to 0 when tapped at max.
     * Returns true if the habit just reached full completion.
     */
    suspend fun stepHabitCompletion(habit: Habit, epochDay: Long): Boolean

    /**
     * Explicitly sets completed/uncompleted state for a habit on [epochDay].
     */
    suspend fun setHabitCompleted(habit: Habit, epochDay: Long, completed: Boolean)

    suspend fun resetAllStatistics()
    suspend fun clearAllData()
    suspend fun exportAllDataAsJson(displayName: String, brandName: String): String
}

class LocalHabitRepository(
    private val dao: HabitDao
) : HabitRepository {

    override val habitsFlow: Flow<List<Habit>> =
        dao.observeAllHabits().map { list -> list.map { it.toDomain() } }

    override val completionsFlow: Flow<List<HabitCompletion>> =
        dao.observeAllCompletions().map { list -> list.map { it.toDomain() } }

    override suspend fun saveHabit(habit: Habit): Long {
        return if (habit.id == 0L) {
            val withDate = if (habit.createdAtEpochDay == 0L) {
                habit.copy(createdAtEpochDay = DateUtil.todayEpochDay())
            } else habit
            dao.insertHabit(withDate.toEntity())
        } else {
            dao.updateHabit(habit.toEntity())
            habit.id
        }
    }

    override suspend fun deleteHabit(habitId: Long) {
        dao.deleteHabitById(habitId)
    }

    override suspend fun updateHabitStatus(habit: Habit, newStatus: HabitStatus) {
        dao.updateHabit(habit.copy(status = newStatus).toEntity())
    }

    override suspend fun stepHabitCompletion(habit: Habit, epochDay: Long): Boolean {
        val existing = dao.getCompletion(habit.id, epochDay)
        val currentCount = existing?.completedCount ?: 0
        val target = habit.dailyTargetCount.coerceAtLeast(1)
        val nextCount = if (currentCount >= target) 0 else currentCount + 1

        if (nextCount == 0) {
            dao.deleteCompletion(habit.id, epochDay)
            return false
        } else {
            dao.upsertCompletion(
                HabitCompletionEntity(
                    id = existing?.id ?: 0L,
                    habitId = habit.id,
                    epochDay = epochDay,
                    completedCount = nextCount,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
            return nextCount >= target
        }
    }

    override suspend fun setHabitCompleted(habit: Habit, epochDay: Long, completed: Boolean) {
        val existing = dao.getCompletion(habit.id, epochDay)
        if (!completed) {
            dao.deleteCompletion(habit.id, epochDay)
        } else {
            dao.upsertCompletion(
                HabitCompletionEntity(
                    id = existing?.id ?: 0L,
                    habitId = habit.id,
                    epochDay = epochDay,
                    completedCount = habit.dailyTargetCount.coerceAtLeast(1),
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    override suspend fun resetAllStatistics() {
        dao.deleteAllCompletions()
    }

    override suspend fun clearAllData() {
        dao.deleteAllCompletions()
        dao.deleteAllHabits()
    }

    override suspend fun exportAllDataAsJson(displayName: String, brandName: String): String {
        val habits = dao.getAllHabitsOnce().map { it.toDomain() }
        val completions = dao.getAllCompletionsOnce().map { it.toDomain() }

        fun esc(s: String): String = s
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")

        return buildString {
            appendLine("{")
            appendLine("  \"app\": \"${esc(brandName)}\",")
            appendLine("  \"exportedAt\": \"${DateUtil.formatIsoDate(DateUtil.todayEpochDay())}\",")
            appendLine("  \"user\": \"${esc(displayName)}\",")
            appendLine("  \"habits\": [")
            habits.forEachIndexed { i, h ->
                val comma = if (i < habits.lastIndex) "," else ""
                appendLine(
                    "    {\"id\": ${h.id}, \"name\": \"${esc(h.name)}\", \"description\": \"${esc(h.description)}\", " +
                        "\"category\": \"${h.category.name}\", \"schedule\": \"${h.scheduleType.name}\", " +
                        "\"dailyTarget\": ${h.dailyTargetCount}, \"unit\": \"${esc(h.unitLabel)}\", " +
                        "\"status\": \"${h.status.name}\", \"createdDate\": \"${DateUtil.formatIsoDate(h.createdAtEpochDay)}\"}$comma"
                )
            }
            appendLine("  ],")
            appendLine("  \"completions\": [")
            completions.forEachIndexed { i, c ->
                val comma = if (i < completions.lastIndex) "," else ""
                appendLine(
                    "    {\"habitId\": ${c.habitId}, \"date\": \"${DateUtil.formatIsoDate(c.epochDay)}\", " +
                        "\"count\": ${c.completedCount}}$comma"
                )
            }
            appendLine("  ]")
            append("}")
        }
    }
}
