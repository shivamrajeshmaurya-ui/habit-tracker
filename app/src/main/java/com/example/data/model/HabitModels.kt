package com.example.data.model

enum class HabitCategory(val displayName: String) {
    WELLNESS("Wellness"),
    FITNESS("Fitness"),
    MINDFULNESS("Mindfulness"),
    LEARNING("Learning"),
    PRODUCTIVITY("Productivity"),
    SLEEP("Sleep"),
    CUSTOM("Custom")
}

enum class ScheduleType(val displayName: String) {
    DAILY("Every Day"),
    WEEKLY("Weekly Goal"),
    CUSTOM_DAYS("Custom Days")
}

enum class HabitStatus(val displayName: String) {
    ACTIVE("Active"),
    PAUSED("Paused"),
    ARCHIVED("Archived")
}

enum class AccentPalette(
    val displayName: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val glowHex: Long
) {
    SAPPHIRE("Sapphire", 0xFF38BDF8, 0xFF6366F1, 0xFF0EA5E9),
    EMERALD("Emerald", 0xFF34D399, 0xFF10B981, 0xFF059669),
    AMBER("Amber", 0xFFFBBF24, 0xFFF97316, 0xFFF59E0B),
    ROSE("Rose", 0xFFFB7185, 0xFFEC4899, 0xFFF43F5E),
    VIOLET("Violet", 0xFFA78BFA, 0xFF8B5CF6, 0xFF7C3AED)
}

data class Habit(
    val id: Long = 0L,
    val name: String,
    val description: String = "",
    val iconKey: String = "sparkles",
    val isEmoji: Boolean = false,
    val colorHex: Long = 0xFF38BDF8,
    val category: HabitCategory = HabitCategory.WELLNESS,
    val scheduleType: ScheduleType = ScheduleType.DAILY,
    /** Bitmask for ISO days of week: bit 0 = Mon .. bit 6 = Sun. Default all 7 days (0b1111111 = 127). */
    val customDaysMask: Int = 127,
    val weeklyTargetDays: Int = 5,
    val dailyTargetCount: Int = 1,
    val unitLabel: String = "times",
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 8,
    val reminderMinute: Int = 30,
    val status: HabitStatus = HabitStatus.ACTIVE,
    val createdAtEpochDay: Long = 0L,
    val sortOrder: Int = 0
)

data class HabitCompletion(
    val id: Long = 0L,
    val habitId: Long,
    val epochDay: Long,
    val completedCount: Int,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

data class UserSettings(
    val displayName: String = "Shivam",
    val brandName: String = "HabitFlow",
    val isDarkTheme: Boolean = true,
    val accentPalette: AccentPalette = AccentPalette.SAPPHIRE,
    val weekStartsOnMonday: Boolean = true,
    val notificationsEnabled: Boolean = false,
    val dailyReminderHour: Int = 9,
    val dailyReminderMinute: Int = 0
)

data class HabitStreakInfo(
    val habitId: Long,
    val currentStreak: Int,
    val longestStreak: Int,
    val totalCompletedDays: Int,
    val consistencyPercent30d: Int
)

data class DayCompletionSummary(
    val epochDay: Long,
    val scheduledCount: Int,
    val completedCount: Int,
    val completionFraction: Float
)

data class HabitPerformanceItem(
    val habit: Habit,
    val streakInfo: HabitStreakInfo
)

data class HabitAnalyticsSnapshot(
    val overallCurrentStreak: Int = 0,
    val overallLongestStreak: Int = 0,
    val totalCompletionsAllTime: Int = 0,
    val overallConsistencyPercent: Int = 0,
    val weeklyPoints: List<DayCompletionSummary> = emptyList(),
    val monthlyPoints: List<DayCompletionSummary> = emptyList(),
    val heatmapDays: List<DayCompletionSummary> = emptyList(),
    val bestPerforming: List<HabitPerformanceItem> = emptyList(),
    val mostChallenging: List<HabitPerformanceItem> = emptyList()
)

data class PresetHabit(
    val name: String,
    val description: String,
    val iconKey: String,
    val isEmoji: Boolean,
    val colorHex: Long,
    val category: HabitCategory,
    val dailyTargetCount: Int = 1,
    val unitLabel: String = "times",
    val reminderHour: Int = 8,
    val reminderMinute: Int = 0
)

object HabitCatalog {
    val presets: List<PresetHabit> = listOf(
        PresetHabit(
            name = "Reading",
            description = "Read 20 pages of a great book",
            iconKey = "book",
            isEmoji = false,
            colorHex = 0xFF6366F1,
            category = HabitCategory.LEARNING,
            dailyTargetCount = 1,
            unitLabel = "session",
            reminderHour = 21,
            reminderMinute = 0
        ),
        PresetHabit(
            name = "Drinking Water",
            description = "Stay hydrated throughout the day",
            iconKey = "water",
            isEmoji = false,
            colorHex = 0xFF38BDF8,
            category = HabitCategory.WELLNESS,
            dailyTargetCount = 8,
            unitLabel = "glasses",
            reminderHour = 10,
            reminderMinute = 0
        ),
        PresetHabit(
            name = "Exercise",
            description = "30 minutes of strength or cardio",
            iconKey = "fitness",
            isEmoji = false,
            colorHex = 0xFF34D399,
            category = HabitCategory.FITNESS,
            dailyTargetCount = 1,
            unitLabel = "workout",
            reminderHour = 7,
            reminderMinute = 30
        ),
        PresetHabit(
            name = "Meditation",
            description = "10 minutes of calm breathwork",
            iconKey = "meditation",
            isEmoji = false,
            colorHex = 0xFFA78BFA,
            category = HabitCategory.MINDFULNESS,
            dailyTargetCount = 1,
            unitLabel = "session",
            reminderHour = 7,
            reminderMinute = 0
        ),
        PresetHabit(
            name = "Studying",
            description = "Deep focused learning block",
            iconKey = "study",
            isEmoji = false,
            colorHex = 0xFFF59E0B,
            category = HabitCategory.LEARNING,
            dailyTargetCount = 2,
            unitLabel = "blocks",
            reminderHour = 18,
            reminderMinute = 0
        ),
        PresetHabit(
            name = "Journaling",
            description = "Capture gratitude & daily reflections",
            iconKey = "journal",
            isEmoji = false,
            colorHex = 0xFFFB7185,
            category = HabitCategory.MINDFULNESS,
            dailyTargetCount = 1,
            unitLabel = "entry",
            reminderHour = 21,
            reminderMinute = 30
        ),
        PresetHabit(
            name = "Walking",
            description = "Take a refreshing 8,000-step walk",
            iconKey = "walk",
            isEmoji = false,
            colorHex = 0xFF2DD4BF,
            category = HabitCategory.FITNESS,
            dailyTargetCount = 1,
            unitLabel = "walk",
            reminderHour = 17,
            reminderMinute = 30
        ),
        PresetHabit(
            name = "Sleeping on Time",
            description = "Wind down screens and sleep by 11 PM",
            iconKey = "sleep",
            isEmoji = false,
            colorHex = 0xFF818CF8,
            category = HabitCategory.SLEEP,
            dailyTargetCount = 1,
            unitLabel = "night",
            reminderHour = 22,
            reminderMinute = 30
        ),
        PresetHabit(
            name = "Learning Something New",
            description = "Explore a new skill or topic daily",
            iconKey = "lightbulb",
            isEmoji = false,
            colorHex = 0xFFFBBF24,
            category = HabitCategory.PRODUCTIVITY,
            dailyTargetCount = 1,
            unitLabel = "session",
            reminderHour = 19,
            reminderMinute = 0
        )
    )

    val colorSwatches: List<Long> = listOf(
        0xFF38BDF8, // Sky Sapphire
        0xFF6366F1, // Indigo
        0xFF34D399, // Emerald
        0xFF2DD4BF, // Teal
        0xFFFBBF24, // Amber
        0xFFFB7185, // Rose
        0xFFA78BFA, // Violet
        0xFFF97316  // Coral Sunset
    )

    val emojiChoices: List<String> = listOf(
        "💧", "📚", "🏋️", "🧘", "✍️", "🚶",
        "🌙", "💡", "🎯", "🥗", "🏃", "🎵",
        "🧠", "🌿", "☀️", "⚡", "🎨", "💻"
    )

    val iconKeys: List<String> = listOf(
        "sparkles", "water", "book", "fitness", "meditation", "study",
        "journal", "walk", "sleep", "lightbulb", "heart", "bolt",
        "leaf", "music", "code", "target", "sun", "coffee"
    )
}
