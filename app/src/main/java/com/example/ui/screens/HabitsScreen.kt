package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PauseCircleOutline
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.Habit
import com.example.data.model.HabitCatalog
import com.example.data.model.HabitCategory
import com.example.data.model.HabitStatus
import com.example.data.model.HabitStreakInfo
import com.example.data.model.PresetHabit
import com.example.data.model.ScheduleType
import com.example.ui.components.AnimatedStreakFlame
import com.example.ui.components.HabitBadgeIcon
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassPill
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.viewmodel.HabitFlowUiState
import com.example.util.DateUtil

@Composable
fun HabitsScreen(
    uiState: HabitFlowUiState,
    onCreateHabit: () -> Unit,
    onEditHabit: (Habit) -> Unit,
    onOpenDetail: (Habit) -> Unit,
    onUpdateStatus: (Habit, HabitStatus) -> Unit,
    onDeleteHabit: (Habit) -> Unit,
    onAddPreset: (PresetHabit) -> Unit,
    bottomSpacerHeight: Dp = 112.dp,
    modifier: Modifier = Modifier
) {
    val glass = LocalLiquidGlass.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf<HabitStatus?>(null) } // null = All
    var selectedCategory by remember { mutableStateOf<HabitCategory?>(null) }
    var habitPendingDelete by remember { mutableStateOf<Habit?>(null) }

    if (habitPendingDelete != null) {
        val target = habitPendingDelete!!
        AlertDialog(
            onDismissRequest = { habitPendingDelete = null },
            title = { Text("Delete \"${target.name}\"?") },
            text = { Text("This removes the habit and all of its completion history. You can also pause or archive it instead.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteHabit(target)
                        habitPendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = glass.danger)
                ) {
                    Text("Delete", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { habitPendingDelete = null }) { Text("Cancel") }
            }
        )
    }

    val filteredHabits = remember(uiState.allHabits, searchQuery, selectedStatus, selectedCategory) {
        uiState.allHabits.filter { habit ->
            val matchesSearch = searchQuery.isBlank() ||
                habit.name.contains(searchQuery, ignoreCase = true) ||
                habit.description.contains(searchQuery, ignoreCase = true)
            val matchesStatus = selectedStatus == null || habit.status == selectedStatus
            val matchesCat = selectedCategory == null || habit.category == selectedCategory
            matchesSearch && matchesStatus && matchesCat
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 18.dp,
            end = 18.dp,
            top = 14.dp,
            bottom = bottomSpacerHeight
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "habits_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "My Habits",
                        style = MaterialTheme.typography.headlineLarge,
                        color = glass.textPrimary
                    )
                    Text(
                        text = "${uiState.allHabits.count { it.status == HabitStatus.ACTIVE }} active · ${uiState.allHabits.size} total",
                        style = MaterialTheme.typography.bodyMedium,
                        color = glass.textSecondary
                    )
                }
                LiquidGlassPill(
                    text = "Add Habit",
                    selected = true,
                    leadingIcon = Icons.Rounded.Add,
                    modifier = Modifier.testTag("habits_create_button"),
                    onClick = onCreateHabit
                )
            }
        }

        // Frosted Search Bar
        item(key = "search_bar") {
            LiquidGlassCard(
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = glass.textTertiary,
                        modifier = Modifier.size(20.dp)
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Search habits...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = glass.textTertiary
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = glass.textPrimary),
                            cursorBrush = SolidColor(glass.accentPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("habits_search_input")
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { searchQuery = "" },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                tint = glass.textSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        // Status filter chips
        item(key = "status_filters") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    LiquidGlassPill(
                        text = "All (${uiState.allHabits.size})",
                        selected = selectedStatus == null,
                        onClick = { selectedStatus = null }
                    )
                }
                items(HabitStatus.entries) { status ->
                    val count = uiState.allHabits.count { it.status == status }
                    LiquidGlassPill(
                        text = "${status.displayName} ($count)",
                        selected = selectedStatus == status,
                        onClick = { selectedStatus = if (selectedStatus == status) null else status }
                    )
                }
            }
        }

        // Category filter chips
        item(key = "category_filters") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    LiquidGlassPill(
                        text = "All Categories",
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null }
                    )
                }
                items(HabitCategory.entries) { cat ->
                    LiquidGlassPill(
                        text = cat.displayName,
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = if (selectedCategory == cat) null else cat }
                    )
                }
            }
        }

        // Preset suggestions horizontal strip
        item(key = "presets_strip") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Preset Suggestions",
                    style = MaterialTheme.typography.titleMedium,
                    color = glass.textPrimary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(HabitCatalog.presets, key = { it.name }) { preset ->
                        val c = Color(preset.colorHex)
                        LiquidGlassCard(
                            cornerRadius = 18.dp,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            onClick = { onAddPreset(preset) }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                HabitBadgeIcon(
                                    iconKey = preset.iconKey,
                                    isEmoji = preset.isEmoji,
                                    tintColor = c,
                                    isCompleted = false,
                                    size = 36.dp
                                )
                                Column {
                                    Text(
                                        text = preset.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = glass.textPrimary
                                    )
                                    Text(
                                        text = preset.category.displayName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = glass.textSecondary
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Add ${preset.name}",
                                    tint = c,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (filteredHabits.isEmpty()) {
            item(key = "empty_filtered") {
                LiquidGlassCard(
                    cornerRadius = 24.dp,
                    contentPadding = PaddingValues(24.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (uiState.allHabits.isEmpty()) "No habits yet" else "No matching habits",
                            style = MaterialTheme.typography.titleLarge,
                            color = glass.textPrimary
                        )
                        Text(
                            text = if (uiState.allHabits.isEmpty()) {
                                "Tap any preset above or create your own custom routine."
                            } else {
                                "Try clearing your search or status filters."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = glass.textSecondary
                        )
                    }
                }
            }
        } else {
            items(filteredHabits, key = { it.id }) { habit ->
                val streak = uiState.streaksByHabitId[habit.id]
                    ?: HabitStreakInfo(habit.id, 0, 0, 0, 0)
                HabitManagerCard(
                    habit = habit,
                    streak = streak,
                    onOpenDetail = { onOpenDetail(habit) },
                    onEdit = { onEditHabit(habit) },
                    onUpdateStatus = { onUpdateStatus(habit, it) },
                    onDelete = { habitPendingDelete = habit }
                )
            }
        }
    }
}

@Composable
private fun HabitManagerCard(
    habit: Habit,
    streak: HabitStreakInfo,
    onOpenDetail: () -> Unit,
    onEdit: () -> Unit,
    onUpdateStatus: (HabitStatus) -> Unit,
    onDelete: () -> Unit
) {
    val glass = LocalLiquidGlass.current
    val habitColor = Color(habit.colorHex)

    LiquidGlassCard(
        cornerRadius = 24.dp,
        contentPadding = PaddingValues(16.dp),
        onClick = onOpenDetail
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                HabitBadgeIcon(
                    iconKey = habit.iconKey,
                    isEmoji = habit.isEmoji,
                    tintColor = habitColor,
                    isCompleted = habit.status == HabitStatus.ACTIVE,
                    size = 48.dp
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = habit.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = glass.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (habit.status != HabitStatus.ACTIVE) {
                            Text(
                                text = habit.status.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = glass.flameStart,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(glass.flameStart.copy(alpha = 0.16f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    if (habit.description.isNotBlank()) {
                        Text(
                            text = habit.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = glass.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = formatScheduleSummary(habit),
                            style = MaterialTheme.typography.labelSmall,
                            color = glass.textTertiary
                        )
                        if (habit.reminderEnabled) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = null,
                                    tint = glass.accentPrimary,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = DateUtil.formatTime(habit.reminderHour, habit.reminderMinute),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = glass.accentPrimary
                                )
                            }
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    AnimatedStreakFlame(streakCount = streak.currentStreak, iconSize = 16.dp)
                    Text(
                        text = "${streak.consistencyPercent30d}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.textSecondary
                    )
                }
            }

            // Action strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(glass.trackBackground)
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onEdit) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Edit", style = MaterialTheme.typography.labelMedium)
                }

                when (habit.status) {
                    HabitStatus.ACTIVE -> {
                        TextButton(onClick = { onUpdateStatus(HabitStatus.PAUSED) }) {
                            Icon(Icons.Rounded.PauseCircleOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Pause", style = MaterialTheme.typography.labelMedium)
                        }
                        TextButton(onClick = { onUpdateStatus(HabitStatus.ARCHIVED) }) {
                            Icon(Icons.Rounded.Archive, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Archive", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    HabitStatus.PAUSED -> {
                        TextButton(onClick = { onUpdateStatus(HabitStatus.ACTIVE) }) {
                            Icon(Icons.Rounded.PlayCircleOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Resume", style = MaterialTheme.typography.labelMedium)
                        }
                        TextButton(onClick = { onUpdateStatus(HabitStatus.ARCHIVED) }) {
                            Icon(Icons.Rounded.Archive, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Archive", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    HabitStatus.ARCHIVED -> {
                        TextButton(onClick = { onUpdateStatus(HabitStatus.ACTIVE) }) {
                            Icon(Icons.Rounded.Unarchive, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Restore", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete ${habit.name}",
                        tint = glass.danger,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

fun formatScheduleSummary(habit: Habit): String {
    val freq = if (habit.dailyTargetCount > 1) " · ${habit.dailyTargetCount} ${habit.unitLabel}" else ""
    return when (habit.scheduleType) {
        ScheduleType.DAILY -> "Every day$freq"
        ScheduleType.WEEKLY -> "${habit.weeklyTargetDays}× per week$freq"
        ScheduleType.CUSTOM_DAYS -> {
            val labels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
            val active = labels.filterIndexed { idx, _ -> (habit.customDaysMask and (1 shl idx)) != 0 }
            val joined = if (active.size == 7) "Every day" else active.joinToString(" · ")
            "$joined$freq"
        }
    }
}
