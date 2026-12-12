package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PauseCircleOutline
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Habit
import com.example.data.model.HabitCatalog
import com.example.data.model.HabitCategory
import com.example.data.model.HabitStatus
import com.example.data.model.HabitStreakInfo
import com.example.data.model.ScheduleType
import com.example.domain.HabitAnalyticsEngine
import com.example.ui.components.AnimatedStreakFlame
import com.example.ui.components.HabitBadgeIcon
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassPill
import com.example.ui.components.resolveHabitIcon
import com.example.ui.theme.LocalLiquidGlass
import com.example.util.DateUtil

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitEditorSheet(
    initialHabit: Habit?,
    onDismiss: () -> Unit,
    onSave: (Habit) -> Unit,
    onRequestNotificationPermission: () -> Unit
) {
    val glass = LocalLiquidGlass.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isEditing = initialHabit != null

    var name by remember(initialHabit) { mutableStateOf(initialHabit?.name ?: "") }
    var description by remember(initialHabit) { mutableStateOf(initialHabit?.description ?: "") }
    var isEmoji by remember(initialHabit) { mutableStateOf(initialHabit?.isEmoji ?: false) }
    var iconKey by remember(initialHabit) { mutableStateOf(initialHabit?.iconKey ?: "sparkles") }
    var colorHex by remember(initialHabit) { mutableLongStateOf(initialHabit?.colorHex ?: HabitCatalog.colorSwatches.first()) }
    var category by remember(initialHabit) { mutableStateOf(initialHabit?.category ?: HabitCategory.WELLNESS) }
    var scheduleType by remember(initialHabit) { mutableStateOf(initialHabit?.scheduleType ?: ScheduleType.DAILY) }
    var customDaysMask by remember(initialHabit) { mutableIntStateOf(initialHabit?.customDaysMask ?: 127) }
    var weeklyTarget by remember(initialHabit) { mutableIntStateOf(initialHabit?.weeklyTargetDays ?: 5) }
    var dailyTarget by remember(initialHabit) { mutableIntStateOf(initialHabit?.dailyTargetCount ?: 1) }
    var unitLabel by remember(initialHabit) { mutableStateOf(initialHabit?.unitLabel ?: "times") }
    var reminderEnabled by remember(initialHabit) { mutableStateOf(initialHabit?.reminderEnabled ?: false) }
    var reminderHour by remember(initialHabit) { mutableIntStateOf(initialHabit?.reminderHour ?: 8) }
    var reminderMinute by remember(initialHabit) { mutableIntStateOf(initialHabit?.reminderMinute ?: 30) }
    var nameError by remember { mutableStateOf(false) }

    val selectedColor = Color(colorHex)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (glass.isDark) Color(0xFF0E1525) else Color(0xFFF7FAFF),
        contentColor = glass.textPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Header with live badge preview
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                HabitBadgeIcon(
                    iconKey = iconKey,
                    isEmoji = isEmoji,
                    tintColor = selectedColor,
                    isCompleted = true,
                    size = 54.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isEditing) "Edit Habit" else "Create New Habit",
                        style = MaterialTheme.typography.headlineSmall,
                        color = glass.textPrimary
                    )
                    Text(
                        text = if (name.isBlank()) "Design your daily ritual" else name,
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.textSecondary
                    )
                }
            }

            // Preset quick-fill strip when creating
            if (!isEditing) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Quick Presets",
                        style = MaterialTheme.typography.labelLarge,
                        color = glass.textSecondary
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(HabitCatalog.presets, key = { it.name }) { preset ->
                            LiquidGlassPill(
                                text = preset.name,
                                selected = name.equals(preset.name, ignoreCase = true),
                                accentColor = Color(preset.colorHex),
                                onClick = {
                                    name = preset.name
                                    description = preset.description
                                    iconKey = preset.iconKey
                                    isEmoji = preset.isEmoji
                                    colorHex = preset.colorHex
                                    category = preset.category
                                    dailyTarget = preset.dailyTargetCount
                                    unitLabel = preset.unitLabel
                                    reminderHour = preset.reminderHour
                                    reminderMinute = preset.reminderMinute
                                    nameError = false
                                }
                            )
                        }
                    }
                }
            }

            // Name & Description
            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    if (it.isNotBlank()) nameError = false
                },
                label = { Text("Habit name *") },
                placeholder = { Text("e.g., Morning Reading, Hydration") },
                isError = nameError,
                supportingText = if (nameError) ({ Text("Please enter a habit name") }) else null,
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("editor_name_input")
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Short description") },
                placeholder = { Text("Why this matters or your mini goal") },
                maxLines = 2,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("editor_desc_input")
            )

            // Icon / Emoji Selector
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Icon or Emoji",
                        style = MaterialTheme.typography.titleSmall,
                        color = glass.textPrimary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LiquidGlassPill(
                            text = "Icons",
                            selected = !isEmoji,
                            accentColor = selectedColor,
                            onClick = {
                                if (isEmoji) {
                                    isEmoji = false
                                    iconKey = "sparkles"
                                }
                            }
                        )
                        LiquidGlassPill(
                            text = "Emoji",
                            selected = isEmoji,
                            accentColor = selectedColor,
                            onClick = {
                                if (!isEmoji) {
                                    isEmoji = true
                                    iconKey = HabitCatalog.emojiChoices.first()
                                }
                            }
                        )
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (isEmoji) {
                        items(HabitCatalog.emojiChoices) { emoji ->
                            val picked = iconKey == emoji
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (picked) selectedColor.copy(alpha = 0.25f) else glass.trackBackground
                                    )
                                    .border(
                                        width = if (picked) 1.5.dp else 1.dp,
                                        color = if (picked) selectedColor else glass.glassBorderMid,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable { iconKey = emoji },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = emoji, fontSize = 22.sp)
                            }
                        }
                    } else {
                        items(HabitCatalog.iconKeys) { key ->
                            val picked = iconKey == key
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (picked) selectedColor.copy(alpha = 0.25f) else glass.trackBackground
                                    )
                                    .border(
                                        width = if (picked) 1.5.dp else 1.dp,
                                        color = if (picked) selectedColor else glass.glassBorderMid,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable { iconKey = key },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = resolveHabitIcon(key),
                                    contentDescription = key,
                                    tint = if (picked) selectedColor else glass.textSecondary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Color Palette
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Glow Color",
                    style = MaterialTheme.typography.titleSmall,
                    color = glass.textPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    HabitCatalog.colorSwatches.forEach { hex ->
                        val swatch = Color(hex)
                        val picked = colorHex == hex
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(swatch)
                                .border(
                                    width = if (picked) 3.dp else 1.dp,
                                    color = if (picked) Color.White else Color.White.copy(alpha = 0.25f),
                                    shape = CircleShape
                                )
                                .clickable { colorHex = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            if (picked) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected color",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Category
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Category",
                    style = MaterialTheme.typography.titleSmall,
                    color = glass.textPrimary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(HabitCategory.entries) { cat ->
                        LiquidGlassPill(
                            text = cat.displayName,
                            selected = category == cat,
                            accentColor = selectedColor,
                            onClick = { category = cat }
                        )
                    }
                }
            }

            // Schedule
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Schedule",
                    style = MaterialTheme.typography.titleSmall,
                    color = glass.textPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ScheduleType.entries.forEach { st ->
                        LiquidGlassPill(
                            text = st.displayName,
                            selected = scheduleType == st,
                            accentColor = selectedColor,
                            onClick = { scheduleType = st }
                        )
                    }
                }

                when (scheduleType) {
                    ScheduleType.CUSTOM_DAYS -> {
                        val labels = listOf("M", "T", "W", "T", "F", "S", "S")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            labels.forEachIndexed { idx, lbl ->
                                val bit = 1 shl idx
                                val enabled = (customDaysMask and bit) != 0
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (enabled) selectedColor else glass.trackBackground
                                        )
                                        .border(
                                            1.dp,
                                            if (enabled) Color.White.copy(alpha = 0.4f) else glass.glassBorderMid,
                                            CircleShape
                                        )
                                        .clickable {
                                            val candidate = customDaysMask xor bit
                                            if (candidate != 0) customDaysMask = candidate
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = lbl,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (enabled) Color.White else glass.textSecondary
                                    )
                                }
                            }
                        }
                    }
                    ScheduleType.WEEKLY -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(glass.trackBackground)
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Target days per week",
                                style = MaterialTheme.typography.bodyMedium,
                                color = glass.textPrimary
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { if (weeklyTarget > 1) weeklyTarget-- }) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "Decrease weekly days")
                                }
                                Text(
                                    text = "$weeklyTarget days",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = selectedColor
                                )
                                IconButton(onClick = { if (weeklyTarget < 7) weeklyTarget++ }) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Increase weekly days")
                                }
                            }
                        }
                    }
                    ScheduleType.DAILY -> Unit
                }
            }

            // Target Frequency
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Daily Target Frequency",
                    style = MaterialTheme.typography.titleSmall,
                    color = glass.textPrimary
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(glass.trackBackground)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "$dailyTarget $unitLabel / day",
                        style = MaterialTheme.typography.titleMedium,
                        color = glass.textPrimary
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { if (dailyTarget > 1) dailyTarget-- }) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Decrease target")
                        }
                        Text(
                            text = "$dailyTarget",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = selectedColor,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        )
                        IconButton(onClick = { if (dailyTarget < 20) dailyTarget++ }) {
                            Icon(Icons.Rounded.Add, contentDescription = "Increase target")
                        }
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("times", "glasses", "mins", "pages", "blocks", "session")) { unit ->
                        LiquidGlassPill(
                            text = unit,
                            selected = unitLabel == unit,
                            accentColor = selectedColor,
                            onClick = { unitLabel = unit }
                        )
                    }
                }
            }

            // Reminder Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(glass.trackBackground)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Daily Reminder",
                            style = MaterialTheme.typography.titleSmall,
                            color = glass.textPrimary
                        )
                        Text(
                            text = if (reminderEnabled) {
                                "Scheduled for ${DateUtil.formatTime(reminderHour, reminderMinute)}"
                            } else {
                                "Gentle nudge at your chosen time"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = glass.textSecondary
                        )
                    }
                    Switch(
                        checked = reminderEnabled,
                        onCheckedChange = { enabled ->
                            reminderEnabled = enabled
                            if (enabled) onRequestNotificationPermission()
                        }
                    )
                }

                if (reminderEnabled) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LiquidGlassPill(
                            text = "-15m",
                            accentColor = selectedColor,
                            onClick = {
                                val total = (reminderHour * 60 + reminderMinute - 15 + 1440) % 1440
                                reminderHour = total / 60
                                reminderMinute = total % 60
                            }
                        )
                        Text(
                            text = DateUtil.formatTime(reminderHour, reminderMinute),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = selectedColor
                        )
                        LiquidGlassPill(
                            text = "+15m",
                            accentColor = selectedColor,
                            onClick = {
                                val total = (reminderHour * 60 + reminderMinute + 15) % 1440
                                reminderHour = total / 60
                                reminderMinute = total % 60
                            }
                        )
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(
                            listOf(
                                Triple("7:00 AM", 7, 0),
                                Triple("9:00 AM", 9, 0),
                                Triple("1:00 PM", 13, 0),
                                Triple("6:00 PM", 18, 0),
                                Triple("9:30 PM", 21, 30)
                            )
                        ) { (label, h, m) ->
                            LiquidGlassPill(
                                text = label,
                                selected = reminderHour == h && reminderMinute == m,
                                accentColor = selectedColor,
                                onClick = {
                                    reminderHour = h
                                    reminderMinute = m
                                }
                            )
                        }
                    }
                }
            }

            // Save / Cancel buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        if (name.isBlank()) {
                            nameError = true
                            return@Button
                        }
                        val result = (initialHabit ?: Habit(name = name)).copy(
                            name = name.trim(),
                            description = description.trim(),
                            iconKey = iconKey,
                            isEmoji = isEmoji,
                            colorHex = colorHex,
                            category = category,
                            scheduleType = scheduleType,
                            customDaysMask = customDaysMask,
                            weeklyTargetDays = weeklyTarget,
                            dailyTargetCount = dailyTarget,
                            unitLabel = unitLabel,
                            reminderEnabled = reminderEnabled,
                            reminderHour = reminderHour,
                            reminderMinute = reminderMinute
                        )
                        onSave(result)
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = selectedColor,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1.4f)
                        .height(52.dp)
                        .testTag("editor_save_button")
                ) {
                    Text(
                        text = if (isEditing) "Save Changes" else "Create Habit",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitDetailSheet(
    habit: Habit,
    streakInfo: HabitStreakInfo,
    completionsMap: Map<Pair<Long, Long>, Int>,
    todayEpochDay: Long,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onUpdateStatus: (HabitStatus) -> Unit,
    onDelete: () -> Unit,
    onToggleDay: (Long) -> Unit
) {
    val glass = LocalLiquidGlass.current
    val habitColor = Color(habit.colorHex)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (glass.isDark) Color(0xFF0E1525) else Color(0xFFF7FAFF),
        contentColor = glass.textPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                HabitBadgeIcon(
                    iconKey = habit.iconKey,
                    isEmoji = habit.isEmoji,
                    tintColor = habitColor,
                    isCompleted = true,
                    size = 56.dp
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = habit.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = glass.textPrimary
                    )
                    if (habit.description.isNotBlank()) {
                        Text(
                            text = habit.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = glass.textSecondary
                        )
                    }
                    Text(
                        text = "${habit.category.displayName} · ${formatScheduleSummary(habit)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = habitColor
                    )
                }
            }

            // Streak KPI Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LiquidGlassCard(
                    cornerRadius = 18.dp,
                    glowColor = if (streakInfo.currentStreak > 0) glass.flameEnd else null,
                    contentPadding = PaddingValues(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        AnimatedStreakFlame(streakCount = streakInfo.currentStreak, iconSize = 18.dp)
                        Text("Current", style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
                    }
                }
                LiquidGlassCard(
                    cornerRadius = 18.dp,
                    contentPadding = PaddingValues(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${streakInfo.longestStreak}d",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = habitColor
                        )
                        Text("Longest", style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
                    }
                }
                LiquidGlassCard(
                    cornerRadius = 18.dp,
                    contentPadding = PaddingValues(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${streakInfo.totalCompletedDays}",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = glass.success
                        )
                        Text("Total Days", style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
                    }
                }
                LiquidGlassCard(
                    cornerRadius = 18.dp,
                    contentPadding = PaddingValues(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${streakInfo.consistencyPercent30d}%",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = glass.textPrimary
                        )
                        Text("30d Rate", style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
                    }
                }
            }

            // Last 30 Days Interactive Mini History
            LiquidGlassCard(
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Last 30 Days (Tap to toggle)",
                            style = MaterialTheme.typography.titleSmall,
                            color = glass.textPrimary
                        )
                        Text(
                            text = "Completed vs Missed",
                            style = MaterialTheme.typography.labelSmall,
                            color = glass.textTertiary
                        )
                    }

                    val days = (29L downTo 0L).map { todayEpochDay - it }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        days.chunked(10).forEach { rowDays ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                rowDays.forEach { d ->
                                    val done = HabitAnalyticsEngine.isHabitCompletedOn(habit, completionsMap, d)
                                    val scheduled = HabitAnalyticsEngine.isScheduledOn(habit, d)
                                    val ymd = DateUtil.epochDayToYmd(d)
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                when {
                                                    done -> habitColor
                                                    scheduled -> glass.trackBackground
                                                    else -> Color.Transparent
                                                }
                                            )
                                            .border(
                                                width = if (d == todayEpochDay) 1.5.dp else 1.dp,
                                                color = when {
                                                    d == todayEpochDay -> Color.White
                                                    done -> habitColor.copy(alpha = 0.8f)
                                                    scheduled -> glass.glassBorderMid
                                                    else -> glass.glassBorderMid.copy(alpha = 0.35f)
                                                },
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .clickable { onToggleDay(d) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${ymd.day}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (done) Color.White else glass.textSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onEdit,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Edit")
                }

                OutlinedButton(
                    onClick = {
                        val next = if (habit.status == HabitStatus.ACTIVE) HabitStatus.PAUSED else HabitStatus.ACTIVE
                        onUpdateStatus(next)
                        onDismiss()
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (habit.status == HabitStatus.ACTIVE) Icons.Rounded.PauseCircleOutline else Icons.Rounded.PlayCircleOutline,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (habit.status == HabitStatus.ACTIVE) "Pause" else "Resume")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val next = if (habit.status == HabitStatus.ARCHIVED) HabitStatus.ACTIVE else HabitStatus.ARCHIVED
                        onUpdateStatus(next)
                        onDismiss()
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Archive, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (habit.status == HabitStatus.ARCHIVED) "Unarchive" else "Archive")
                }

                OutlinedButton(
                    onClick = {
                        onDelete()
                        onDismiss()
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = glass.danger),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Delete")
                }
            }
        }
    }
}
