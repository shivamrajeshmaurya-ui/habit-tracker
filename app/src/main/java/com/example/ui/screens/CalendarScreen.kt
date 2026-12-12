package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.Habit
import com.example.data.model.HabitStatus
import com.example.domain.HabitAnalyticsEngine
import com.example.ui.components.AnimatedProgressRing
import com.example.ui.components.AnimatedStreakFlame
import com.example.ui.components.HabitBadgeIcon
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassPill
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.viewmodel.HabitFlowUiState
import com.example.util.DateUtil
import kotlin.math.roundToInt

@Composable
fun CalendarScreen(
    uiState: HabitFlowUiState,
    onShiftMonth: (Int) -> Unit,
    onJumpToday: () -> Unit,
    onSelectDay: (Long) -> Unit,
    onToggleHabitOnDay: (Habit, Long) -> Unit,
    bottomSpacerHeight: Dp = 112.dp,
    modifier: Modifier = Modifier
) {
    val glass = LocalLiquidGlass.current
    val activeHabits = remember(uiState.allHabits) {
        uiState.allHabits.filter { it.status == HabitStatus.ACTIVE }
    }
    val gridDays = remember(uiState.calendarYear, uiState.calendarMonth, uiState.settings.weekStartsOnMonday) {
        DateUtil.buildMonthGrid(
            year = uiState.calendarYear,
            month = uiState.calendarMonth,
            weekStartsOnMonday = uiState.settings.weekStartsOnMonday
        )
    }
    val dayLabels = remember(uiState.settings.weekStartsOnMonday) {
        DateUtil.weekDayLabels(uiState.settings.weekStartsOnMonday)
    }

    val selectedDay = uiState.selectedCalendarDay
    val selectedSummary = remember(activeHabits, uiState.completionsMap, selectedDay) {
        HabitAnalyticsEngine.computeDaySummary(activeHabits, uiState.completionsMap, selectedDay)
    }
    val scheduledForSelectedDay = remember(activeHabits, selectedDay) {
        activeHabits.filter { HabitAnalyticsEngine.isScheduledOn(it, selectedDay) }
    }
    val isFutureDay = selectedDay > uiState.todayEpochDay

    val perfectDaysThisMonth = remember(gridDays, activeHabits, uiState.completionsMap, uiState.todayEpochDay) {
        gridDays.filterNotNull().count { d ->
            if (d > uiState.todayEpochDay) false
            else {
                val s = HabitAnalyticsEngine.computeDaySummary(activeHabits, uiState.completionsMap, d)
                s.scheduledCount > 0 && s.completedCount == s.scheduledCount
            }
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
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "calendar_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Calendar",
                        style = MaterialTheme.typography.headlineLarge,
                        color = glass.textPrimary
                    )
                    Text(
                        text = "Inspect daily check-ins & streak history",
                        style = MaterialTheme.typography.bodyMedium,
                        color = glass.textSecondary
                    )
                }
                LiquidGlassPill(
                    text = "Today",
                    selected = selectedDay == uiState.todayEpochDay,
                    modifier = Modifier.testTag("calendar_today_button"),
                    onClick = onJumpToday
                )
            }
        }

        // Interactive Month Card
        item(key = "month_card") {
            LiquidGlassCard(
                cornerRadius = 28.dp,
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Month navigation header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { onShiftMonth(-1) },
                            modifier = Modifier
                                .testTag("calendar_prev_month")
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(glass.trackBackground)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = "Previous month",
                                tint = glass.textPrimary
                            )
                        }

                        Text(
                            text = DateUtil.formatMonthYear(uiState.calendarYear, uiState.calendarMonth),
                            style = MaterialTheme.typography.titleLarge,
                            color = glass.textPrimary
                        )

                        IconButton(
                            onClick = { onShiftMonth(1) },
                            modifier = Modifier
                                .testTag("calendar_next_month")
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(glass.trackBackground)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Next month",
                                tint = glass.textPrimary
                            )
                        }
                    }

                    // Weekday headers
                    Row(modifier = Modifier.fillMaxWidth()) {
                        dayLabels.forEach { label ->
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = glass.textTertiary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Animated month grid
                    AnimatedContent(
                        targetState = uiState.calendarYear to uiState.calendarMonth,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "monthGridTransition"
                    ) { _ ->
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            gridDays.chunked(7).forEach { weekRow ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    weekRow.forEach { epochDay ->
                                        if (epochDay == null) {
                                            Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                                        } else {
                                            val summary = HabitAnalyticsEngine.computeDaySummary(
                                                activeHabits,
                                                uiState.completionsMap,
                                                epochDay
                                            )
                                            CalendarDayCell(
                                                epochDay = epochDay,
                                                isToday = epochDay == uiState.todayEpochDay,
                                                isSelected = epochDay == selectedDay,
                                                isPast = epochDay < uiState.todayEpochDay,
                                                fraction = summary.completionFraction,
                                                hasScheduled = summary.scheduledCount > 0,
                                                onClick = { onSelectDay(epochDay) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Legend
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LegendDot(color = glass.success, label = "All done")
                        LegendDot(color = glass.accentPrimary, label = "In progress")
                        LegendDot(color = glass.danger.copy(alpha = 0.65f), label = "Missed")
                    }
                }
            }
        }

        // Streak History Summary Strip
        item(key = "streak_history_strip") {
            LiquidGlassCard(
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        AnimatedStreakFlame(
                            streakCount = uiState.analytics.overallCurrentStreak,
                            iconSize = 18.dp
                        )
                        Text("Current Streak", style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${uiState.analytics.overallLongestStreak} days",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = glass.accentPrimary
                        )
                        Text("Longest Streak", style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "$perfectDaysThisMonth",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = glass.success
                        )
                        Text("Perfect Days", style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
                    }
                }
            }
        }

        // Selected Day Breakdown
        item(key = "selected_day_breakdown") {
            LiquidGlassCard(
                cornerRadius = 26.dp,
                glowColor = if (selectedSummary.completionFraction >= 1f && selectedSummary.scheduledCount > 0) {
                    glass.success
                } else null,
                contentPadding = PaddingValues(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = DateUtil.formatFullDate(selectedDay),
                                style = MaterialTheme.typography.titleLarge,
                                color = glass.textPrimary
                            )
                            Text(
                                text = when {
                                    isFutureDay -> "Upcoming schedule preview"
                                    selectedSummary.scheduledCount == 0 -> "No habits scheduled"
                                    else -> "${selectedSummary.completedCount} of ${selectedSummary.scheduledCount} completed · Tap any habit to toggle"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = glass.textSecondary
                            )
                        }

                        AnimatedProgressRing(
                            progress = selectedSummary.completionFraction,
                            size = 64.dp,
                            strokeWidth = 6.dp
                        ) {
                            Text(
                                text = "${(selectedSummary.completionFraction * 100).roundToInt()}%",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = glass.textPrimary
                            )
                        }
                    }

                    if (scheduledForSelectedDay.isEmpty()) {
                        Text(
                            text = "Add active habits to track your daily calendar completion history.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = glass.textTertiary
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            scheduledForSelectedDay.forEach { habit ->
                                val completed = HabitAnalyticsEngine.isHabitCompletedOn(
                                    habit,
                                    uiState.completionsMap,
                                    selectedDay
                                )
                                val habitColor = Color(habit.colorHex)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            if (completed) habitColor.copy(alpha = 0.14f) else glass.trackBackground
                                        )
                                        .border(
                                            1.dp,
                                            if (completed) habitColor.copy(alpha = 0.45f) else glass.glassBorderMid,
                                            RoundedCornerShape(16.dp)
                                        )
                                        .clickable(enabled = !isFutureDay) {
                                            onToggleHabitOnDay(habit, selectedDay)
                                        }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    HabitBadgeIcon(
                                        iconKey = habit.iconKey,
                                        isEmoji = habit.isEmoji,
                                        tintColor = habitColor,
                                        isCompleted = completed,
                                        size = 38.dp
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = habit.name,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = glass.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = when {
                                                completed -> "Completed"
                                                isFutureDay -> "Scheduled"
                                                selectedDay < uiState.todayEpochDay -> "Missed — tap to log"
                                                else -> "Pending — tap to complete"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = when {
                                                completed -> glass.success
                                                selectedDay < uiState.todayEpochDay -> glass.danger
                                                else -> glass.textSecondary
                                            }
                                        )
                                    }
                                    Icon(
                                        imageVector = if (completed) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = if (completed) "Completed" else "Incomplete",
                                        tint = if (completed) glass.success else glass.textTertiary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    epochDay: Long,
    isToday: Boolean,
    isSelected: Boolean,
    isPast: Boolean,
    fraction: Float,
    hasScheduled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalLiquidGlass.current
    val dayNum = DateUtil.epochDayToYmd(epochDay).day
    val isPerfect = hasScheduled && fraction >= 0.99f
    val isMissed = hasScheduled && isPast && fraction == 0f

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(14.dp))
            .background(
                when {
                    isSelected -> glass.accentPrimary.copy(alpha = if (glass.isDark) 0.28f else 0.20f)
                    isPerfect -> glass.success.copy(alpha = 0.14f)
                    else -> Color.Transparent
                }
            )
            .border(
                width = if (isSelected) 1.5.dp else if (isToday) 1.dp else 0.dp,
                color = when {
                    isSelected -> glass.accentPrimary
                    isToday -> glass.glassBorderHighlight
                    else -> Color.Transparent
                },
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (hasScheduled && fraction > 0f) {
            Canvas(modifier = Modifier.fillMaxSize().padding(5.dp)) {
                val stroke = 2.4.dp.toPx()
                val inset = stroke / 2f
                drawArc(
                    color = if (isPerfect) glass.success else glass.accentPrimary,
                    startAngle = -90f,
                    sweepAngle = 360f * fraction.coerceIn(0f, 1f),
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = Size(size.width - stroke, size.height - stroke),
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$dayNum",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Medium
                ),
                color = when {
                    isSelected -> if (glass.isDark) Color.White else glass.accentPrimary
                    isPerfect -> glass.success
                    else -> glass.textPrimary
                }
            )
            if (isMissed) {
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(glass.danger.copy(alpha = 0.65f))
                )
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    val glass = LocalLiquidGlass.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = glass.textSecondary
        )
    }
}
