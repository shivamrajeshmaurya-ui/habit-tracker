package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Habit
import com.example.data.model.HabitCatalog
import com.example.data.model.PresetHabit
import com.example.ui.components.AnimatedProgressRing
import com.example.ui.components.AnimatedStreakFlame
import com.example.ui.components.HabitBadgeIcon
import com.example.ui.components.HabitCompletionButton
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassPill
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.viewmodel.HabitFlowUiState
import com.example.ui.viewmodel.TodayHabitItem
import com.example.util.DateUtil

@Composable
fun HomeScreen(
    uiState: HabitFlowUiState,
    onStepHabit: (Habit) -> Unit,
    onOpenHabitDetail: (Habit) -> Unit,
    onOpenCreateHabit: () -> Unit,
    onAddPreset: (PresetHabit) -> Unit,
    onToggleTheme: () -> Unit,
    onUpdateDisplayName: (String) -> Unit,
    bottomSpacerHeight: androidx.compose.ui.unit.Dp = 112.dp,
    modifier: Modifier = Modifier
) {
    val glass = LocalLiquidGlass.current
    var showNameDialog by remember { mutableStateOf(false) }

    if (showNameDialog) {
        EditNameQuickDialog(
            currentName = uiState.settings.displayName,
            onDismiss = { showNameDialog = false },
            onSave = {
                onUpdateDisplayName(it)
                showNameDialog = false
            }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 18.dp,
            end = 18.dp,
            top = 12.dp,
            bottom = bottomSpacerHeight
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Brand bar + Greeting header
        item(key = "header") {
            HomeHeaderSection(
                brandName = uiState.settings.brandName,
                displayName = uiState.settings.displayName,
                todayEpochDay = uiState.todayEpochDay,
                isDark = uiState.settings.isDarkTheme,
                onEditNameClick = { showNameDialog = true },
                onToggleTheme = onToggleTheme
            )
        }

        // Motivational frosted quote pill
        item(key = "quote") {
            LiquidGlassCard(
                cornerRadius = 20.dp,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(glass.accentPrimary.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = glass.accentPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = DateUtil.motivationalMessageForDay(uiState.todayEpochDay),
                        style = MaterialTheme.typography.bodyMedium,
                        color = glass.textSecondary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Hero Progress Ring & Daily KPI Dashboard
        item(key = "hero_progress") {
            HeroProgressCard(uiState = uiState)
        }

        // Today's Habits Section Header
        item(key = "section_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.todays_habits),
                        style = MaterialTheme.typography.headlineSmall,
                        color = glass.textPrimary
                    )
                    if (uiState.todayTotal > 0) {
                        Text(
                            text = if (uiState.todayRemaining == 0) {
                                "All rituals complete for today"
                            } else {
                                "${uiState.todayRemaining} remaining to close your ring"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (uiState.todayRemaining == 0) glass.success else glass.textSecondary
                        )
                    }
                }
                LiquidGlassPill(
                    text = "New",
                    selected = true,
                    leadingIcon = Icons.Rounded.Add,
                    modifier = Modifier.testTag("home_add_habit_button"),
                    onClick = onOpenCreateHabit
                )
            }
        }

        // Empty State vs Habit Cards
        if (uiState.todayHabits.isEmpty()) {
            item(key = "empty_state") {
                EmptyHabitsGlassState(
                    hasArchivedOrPaused = uiState.allHabits.isNotEmpty(),
                    onCreateCustom = onOpenCreateHabit,
                    onAddPreset = onAddPreset
                )
            }
        } else {
            items(
                items = uiState.todayHabits,
                key = { it.habit.id }
            ) { item ->
                TodayHabitGlassCard(
                    item = item,
                    onStep = { onStepHabit(item.habit) },
                    onCardClick = { onOpenHabitDetail(item.habit) }
                )
            }
        }
    }
}

@Composable
private fun HomeHeaderSection(
    brandName: String,
    displayName: String,
    todayEpochDay: Long,
    isDark: Boolean,
    onEditNameClick: () -> Unit,
    onToggleTheme: () -> Unit
) {
    val glass = LocalLiquidGlass.current

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(glass.accentPrimary, glass.accentSecondary))
                        )
                )
                Text(
                    text = brandName,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = glass.accentPrimary
                )
            }

            IconButton(
                onClick = onToggleTheme,
                modifier = Modifier
                    .testTag("home_theme_toggle")
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(glass.glassFillTop)
                    .border(1.dp, glass.glassBorderMid, CircleShape)
            ) {
                Icon(
                    imageVector = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                    contentDescription = if (isDark) "Switch to light mode" else "Switch to dark mode",
                    tint = glass.textPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .testTag("greeting_edit_name")
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onEditNameClick)
                    .padding(vertical = 2.dp)
            ) {
                Text(
                    text = "${DateUtil.timeOfDayGreeting()}, $displayName",
                    style = MaterialTheme.typography.headlineLarge,
                    color = glass.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "Edit display name",
                    tint = glass.textTertiary,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = DateUtil.formatFullDate(todayEpochDay),
                style = MaterialTheme.typography.bodyMedium,
                color = glass.textSecondary
            )
        }
    }
}

@Composable
private fun HeroProgressCard(uiState: HabitFlowUiState) {
    val glass = LocalLiquidGlass.current
    val allDone = uiState.todayTotal > 0 && uiState.todayRemaining == 0

    LiquidGlassCard(
        cornerRadius = 28.dp,
        glowColor = if (allDone) glass.success else glass.accentPrimary,
        contentPadding = PaddingValues(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                AnimatedProgressRing(
                    progress = uiState.todayProgressFraction,
                    size = 128.dp,
                    strokeWidth = 12.dp,
                    primaryColor = if (allDone) glass.success else glass.accentPrimary,
                    secondaryColor = glass.accentSecondary
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${uiState.todayCompletionPercent}%",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = glass.textPrimary
                        )
                        Text(
                            text = if (allDone) "Complete" else "Today",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (allDone) glass.success else glass.textSecondary
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MiniStatTile(
                            label = "Total",
                            value = "${uiState.todayTotal}",
                            accent = glass.accentPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        MiniStatTile(
                            label = "Done",
                            value = "${uiState.todayCompleted}",
                            accent = glass.success,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MiniStatTile(
                            label = "Left",
                            value = "${uiState.todayRemaining}",
                            accent = glass.textSecondary,
                            modifier = Modifier.weight(1f)
                        )
                        // Streak tile with animated flame
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(glass.trackBackground)
                                .border(1.dp, glass.glassBorderMid, RoundedCornerShape(16.dp))
                                .padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            AnimatedStreakFlame(
                                streakCount = uiState.analytics.overallCurrentStreak,
                                iconSize = 18.dp
                            )
                            Text(
                                text = "Streak",
                                style = MaterialTheme.typography.labelSmall,
                                color = glass.textSecondary
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = allDone,
                enter = fadeIn() + scaleIn(initialScale = 0.94f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(glass.success.copy(alpha = 0.16f))
                        .border(1.dp, glass.success.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = glass.success,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Perfect day unlocked! Every habit is complete.",
                        style = MaterialTheme.typography.labelLarge,
                        color = glass.success
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniStatTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val glass = LocalLiquidGlass.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(glass.trackBackground)
            .border(1.dp, glass.glassBorderMid, RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = accent
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = glass.textSecondary
        )
    }
}

@Composable
private fun TodayHabitGlassCard(
    item: TodayHabitItem,
    onStep: () -> Unit,
    onCardClick: () -> Unit
) {
    val glass = LocalLiquidGlass.current
    val habitColor = Color(item.habit.colorHex)
    val target = item.habit.dailyTargetCount.coerceAtLeast(1)
    val progress by animateFloatAsState(
        targetValue = (item.completedCount.toFloat() / target).coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "habitMiniProgress"
    )

    LiquidGlassCard(
        cornerRadius = 24.dp,
        glowColor = if (item.isCompleted) habitColor else null,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        modifier = Modifier.testTag("habit_card_${item.habit.id}"),
        onClick = onCardClick
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                HabitBadgeIcon(
                    iconKey = item.habit.iconKey,
                    isEmoji = item.habit.isEmoji,
                    tintColor = habitColor,
                    isCompleted = item.isCompleted,
                    size = 48.dp
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = item.habit.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            textDecoration = if (item.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                        ),
                        color = if (item.isCompleted) glass.textSecondary else glass.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (item.habit.description.isNotBlank()) {
                        Text(
                            text = item.habit.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = glass.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Text(
                            text = item.habit.category.displayName,
                            style = MaterialTheme.typography.labelSmall,
                            color = habitColor,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(habitColor.copy(alpha = 0.14f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                        if (item.streakInfo.currentStreak > 0) {
                            AnimatedStreakFlame(
                                streakCount = item.streakInfo.currentStreak,
                                iconSize = 14.dp
                            )
                        }
                        if (item.habit.reminderEnabled) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = "Reminder set",
                                    tint = glass.textTertiary,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = DateUtil.formatTime(item.habit.reminderHour, item.habit.reminderMinute),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = glass.textTertiary
                                )
                            }
                        }
                    }
                }

                HabitCompletionButton(
                    completedCount = item.completedCount,
                    targetCount = target,
                    accentColor = habitColor,
                    habitName = item.habit.name,
                    onToggle = onStep,
                    modifier = Modifier.testTag("habit_check_${item.habit.id}")
                )
            }

            // Small animated progress bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(glass.trackBackground)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(habitColor, if (item.isCompleted) glass.success else habitColor.copy(alpha = 0.7f))
                                )
                            )
                    )
                }
                Text(
                    text = if (target > 1) {
                        "${item.completedCount}/$target ${item.habit.unitLabel}"
                    } else if (item.isCompleted) {
                        "Done"
                    } else {
                        "Tap to complete"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (item.isCompleted) glass.success else glass.textTertiary
                )
            }
        }
    }
}

@Composable
private fun EmptyHabitsGlassState(
    hasArchivedOrPaused: Boolean,
    onCreateCustom: () -> Unit,
    onAddPreset: (PresetHabit) -> Unit
) {
    val glass = LocalLiquidGlass.current

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        LiquidGlassCard(
            cornerRadius = 28.dp,
            contentPadding = PaddingValues(18.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(20.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_empty_habits_1797070411465),
                        contentDescription = "Liquid glass rings illustration",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.45f))
                                )
                            )
                    )
                }

                Text(
                    text = if (hasArchivedOrPaused) {
                        "No habits scheduled today"
                    } else {
                        stringResource(R.string.empty_habits_title)
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    color = glass.textPrimary
                )
                Text(
                    text = if (hasArchivedOrPaused) {
                        "Enjoy your rest day, or create a new ritual to build fresh momentum."
                    } else {
                        stringResource(R.string.empty_habits_subtitle)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = glass.textSecondary
                )

                Button(
                    onClick = onCreateCustom,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = glass.accentPrimary,
                        contentColor = if (glass.isDark) Color(0xFF060911) else Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("empty_create_habit_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Create Custom Habit", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        // Quick Starter Presets Strip
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Popular Rituals — Tap to Add",
                style = MaterialTheme.typography.titleMedium,
                color = glass.textPrimary
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(HabitCatalog.presets, key = { it.name }) { preset ->
                    val presetColor = Color(preset.colorHex)
                    LiquidGlassCard(
                        cornerRadius = 22.dp,
                        contentPadding = PaddingValues(14.dp),
                        modifier = Modifier
                            .width(172.dp)
                            .testTag("quick_preset_${preset.name}"),
                        onClick = { onAddPreset(preset) }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                HabitBadgeIcon(
                                    iconKey = preset.iconKey,
                                    isEmoji = preset.isEmoji,
                                    tintColor = presetColor,
                                    isCompleted = false,
                                    size = 40.dp
                                )
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(presetColor.copy(alpha = 0.20f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Add ${preset.name}",
                                        tint = presetColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = preset.name,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = glass.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = preset.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = glass.textSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditNameQuickDialog(
    currentName: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var draft by remember(currentName) { mutableStateOf(currentName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Personalize Greeting") },
        text = {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                label = { Text("Your name") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quick_name_input")
            )
        },
        confirmButton = {
            Button(
                onClick = { onSave(draft) },
                modifier = Modifier.testTag("quick_name_save")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
