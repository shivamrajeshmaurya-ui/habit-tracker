package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import com.example.data.model.Habit
import com.example.data.model.HabitCategory
import com.example.data.model.HabitCompletion
import com.example.data.model.HabitStatus
import com.example.data.model.ScheduleType
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val description: String,
    val iconKey: String,
    val isEmoji: Boolean,
    val colorHex: Long,
    val category: String,
    val scheduleType: String,
    val customDaysMask: Int,
    val weeklyTargetDays: Int,
    val dailyTargetCount: Int,
    val unitLabel: String,
    val reminderEnabled: Boolean,
    val reminderHour: Int,
    val reminderMinute: Int,
    val status: String,
    val createdAtEpochDay: Long,
    val sortOrder: Int
)

@Entity(
    tableName = "habit_completions",
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["habitId", "epochDay"], unique = true),
        Index(value = ["epochDay"])
    ]
)
data class HabitCompletionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val habitId: Long,
    val epochDay: Long,
    val completedCount: Int,
    val updatedAtMillis: Long
)

fun HabitEntity.toDomain(): Habit = Habit(
    id = id,
    name = name,
    description = description,
    iconKey = iconKey,
    isEmoji = isEmoji,
    colorHex = colorHex,
    category = runCatching { HabitCategory.valueOf(category) }.getOrDefault(HabitCategory.WELLNESS),
    scheduleType = runCatching { ScheduleType.valueOf(scheduleType) }.getOrDefault(ScheduleType.DAILY),
    customDaysMask = customDaysMask,
    weeklyTargetDays = weeklyTargetDays,
    dailyTargetCount = dailyTargetCount.coerceAtLeast(1),
    unitLabel = unitLabel,
    reminderEnabled = reminderEnabled,
    reminderHour = reminderHour,
    reminderMinute = reminderMinute,
    status = runCatching { HabitStatus.valueOf(status) }.getOrDefault(HabitStatus.ACTIVE),
    createdAtEpochDay = createdAtEpochDay,
    sortOrder = sortOrder
)

fun Habit.toEntity(): HabitEntity = HabitEntity(
    id = id,
    name = name.trim(),
    description = description.trim(),
    iconKey = iconKey,
    isEmoji = isEmoji,
    colorHex = colorHex,
    category = category.name,
    scheduleType = scheduleType.name,
    customDaysMask = customDaysMask,
    weeklyTargetDays = weeklyTargetDays.coerceIn(1, 7),
    dailyTargetCount = dailyTargetCount.coerceAtLeast(1),
    unitLabel = unitLabel.ifBlank { "times" },
    reminderEnabled = reminderEnabled,
    reminderHour = reminderHour.coerceIn(0, 23),
    reminderMinute = reminderMinute.coerceIn(0, 59),
    status = status.name,
    createdAtEpochDay = createdAtEpochDay,
    sortOrder = sortOrder
)

fun HabitCompletionEntity.toDomain(): HabitCompletion = HabitCompletion(
    id = id,
    habitId = habitId,
    epochDay = epochDay,
    completedCount = completedCount,
    updatedAtMillis = updatedAtMillis
)

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits ORDER BY sortOrder ASC, id ASC")
    fun observeAllHabits(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits ORDER BY sortOrder ASC, id ASC")
    suspend fun getAllHabitsOnce(): List<HabitEntity>

    @Query("SELECT * FROM habit_completions ORDER BY epochDay DESC")
    fun observeAllCompletions(): Flow<List<HabitCompletionEntity>>

    @Query("SELECT * FROM habit_completions ORDER BY epochDay DESC")
    suspend fun getAllCompletionsOnce(): List<HabitCompletionEntity>

    @Query("SELECT * FROM habit_completions WHERE habitId = :habitId AND epochDay = :epochDay LIMIT 1")
    suspend fun getCompletion(habitId: Long, epochDay: Long): HabitCompletionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: HabitEntity): Long

    @Update
    suspend fun updateHabit(habit: HabitEntity)

    @Query("DELETE FROM habits WHERE id = :habitId")
    suspend fun deleteHabitById(habitId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCompletion(completion: HabitCompletionEntity)

    @Query("DELETE FROM habit_completions WHERE habitId = :habitId AND epochDay = :epochDay")
    suspend fun deleteCompletion(habitId: Long, epochDay: Long)

    @Query("DELETE FROM habit_completions")
    suspend fun deleteAllCompletions()

    @Query("DELETE FROM habits")
    suspend fun deleteAllHabits()
}

@Database(
    entities = [HabitEntity::class, HabitCompletionEntity::class],
    version = 1,
    exportSchema = false
)
abstract class HabitDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao

    companion object {
        @Volatile
        private var INSTANCE: HabitDatabase? = null

        fun getInstance(context: Context): HabitDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HabitDatabase::class.java,
                    "habitflow_database"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
