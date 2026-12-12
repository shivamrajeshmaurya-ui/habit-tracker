package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.DayCompletionSummary
import com.example.data.model.Habit
import com.example.data.model.HabitPerformanceItem
import com.example.ui.components.AnimatedStreakFlame
import com.example.ui.components.HabitBadgeIcon
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.viewmodel.HabitFlowUiState
import com.example.util.DateUtil
import kotlin.math.roundToInt

@Composable
fun StatsScreen(
    uiState: HabitFlowUiState,
    onOpenHabitDetail: (Habit) -> Unit,
    bottomSpacerHeight: Dp = 112.dp,
    modifier: Modifier = Modifier
) {
    val glass = LocalLiquidGlass.current
    val analytics = uiState.analytics
    var animTriggered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { animTriggered = true }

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
        item(key = "stats_header") {
            Column {
                Text(
                    text = "Analytics",
                    style = MaterialTheme.typography.headlineLarge,
                    color = glass.textPrimary
                )
                Text(
                    text = "Your consistency, streaks, and momentum over time",
                    style = MaterialTheme.typography.bodyMedium,
                    color = glass.textSecondary
                )
            }
        }

        // Streak & Overview Hero KPIs
        item(key = "streak_hero") {
            LiquidGlassCard(
                cornerRadius = 28.dp,
                glowColor = if (analytics.overallCurrentStreak > 0) glass.flameEnd else glass.accentPrimary,
                contentPadding = PaddingValues(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Current Daily Streak",
                                style = MaterialTheme.typography.labelLarge,
                                color = glass.textSecondary
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AnimatedStreakFlame(
                                    streakCount = analytics.overallCurrentStreak,
                                    iconSize = 30.dp,
                                    showLabel = false
                                )
                                Text(
                                    text = "${analytics.overallCurrentStreak} ${if (analytics.overallCurrentStreak == 1) "day" else "days"}",
                                    style = MaterialTheme.typography.displayMedium,
                                    color = glass.textPrimary
                                )
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.End,
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(glass.accentPrimary.copy(alpha = 0.14f))
                                .border(1.dp, glass.accentPrimary.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "${analytics.overallConsistencyPercent}%",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = glass.accentPrimary
                            )
                            Text(
                                text = "Consistency",
                                style = MaterialTheme.typography.labelSmall,
                                color = glass.textSecondary
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatKpiChip(
                            label = "Longest Streak",
                            value = "${analytics.overallLongestStreak}d",
                            color = glass.flameStart,
                            modifier = Modifier.weight(1f)
                        )
                        StatKpiChip(
                            label = "Total Check-ins",
                            value = "${analytics.totalCompletionsAllTime}",
                            color = glass.success,
                            modifier = Modifier.weight(1f)
                        )
                        StatKpiChip(
                            label = "Active Habits",
                            value = "${uiState.todayTotal}",
                            color = glass.accentPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Weekly Completion Chart
        item(key = "weekly_chart") {
            WeeklyBarChartCard(
                weeklyPoints = analytics.weeklyPoints,
                todayEpochDay = uiState.todayEpochDay,
                animateIn = animTriggered
            )
        }

        // Monthly 30-Day Progress Curve
        item(key = "monthly_chart") {
            MonthlyTrendChartCard(
                monthlyPoints = analytics.monthlyPoints,
                animateIn = animTriggered
            )
        }

        // 12-Week Consistency Heatmap
        item(key = "heatmap") {
            ConsistencyHeatmapCard(
                heatmapDays = analytics.heatmapDays,
                todayEpochDay = uiState.todayEpochDay
            )
        }

        // Best-Performing & Most Challenging Habits
        if (analytics.bestPerforming.isNotEmpty()) {
            item(key = "best_habits") {
                HabitLeaderboardCard(
                    title = "Best Performing",
                    subtitle = "Your strongest 30-day rituals",
                    icon = Icons.Rounded.EmojiEvents,
                    accent = glass.success,
                    items = analytics.bestPerforming,
                    onClickHabit = onOpenHabitDetail
                )
            }
        }

        if (analytics.mostChallenging.size > 1) {
            item(key = "challenging_habits") {
                HabitLeaderboardCard(
                    title = "Needs Attention",
                    subtitle = "Most challenging habits to steady next",
                    icon = Icons.Rounded.TrendingDown,
                    accent = glass.flameStart,
                    items = analytics.mostChallenging,
                    onClickHabit = onOpenHabitDetail
                )
            }
        }
    }
}

@Composable
private fun StatKpiChip(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val glass = LocalLiquidGlass.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(glass.trackBackground)
            .border(1.dp, glass.glassBorderMid, RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = glass.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun WeeklyBarChartCard(
    weeklyPoints: List<DayCompletionSummary>,
    todayEpochDay: Long,
    animateIn: Boolean
) {
    val glass = LocalLiquidGlass.current
    var selectedIdx by remember(weeklyPoints) {
        mutableIntStateOf(
            weeklyPoints.indexOfFirst { it.epochDay == todayEpochDay }.takeIf { it >= 0 } ?: 0
        )
    }
    val selected = weeklyPoints.getOrNull(selectedIdx)
    val avgPercent = if (weeklyPoints.isEmpty()) 0
    else (weeklyPoints.map { it.completionFraction }.average() * 100).roundToInt()

    LiquidGlassCard(
        cornerRadius = 26.dp,
        contentPadding = PaddingValues(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Weekly Completion",
                        style = MaterialTheme.typography.titleLarge,
                        color = glass.textPrimary
                    )
                    Text(
                        text = selected?.let {
                            "${DateUtil.shortDayName(it.epochDay)} · ${it.completedCount}/${it.scheduledCount} completed (${(it.completionFraction * 100).roundToInt()}%)"
                        } ?: "Tap any day to inspect",
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.textSecondary
                    )
                }
                Text(
                    text = "$avgPercent% avg",
                    style = MaterialTheme.typography.labelLarge,
                    color = glass.accentPrimary,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(glass.accentPrimary.copy(alpha = 0.14f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                weeklyPoints.forEachIndexed { idx, summary ->
                    val isSelected = idx == selectedIdx
                    val isToday = summary.epochDay == todayEpochDay
                    val barHeightFraction by animateFloatAsState(
                        targetValue = if (animateIn) summary.completionFraction.coerceIn(0f, 1f) else 0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        ),
                        label = "bar_$idx"
                    )
                    val pct = (summary.completionFraction * 100).roundToInt()

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedIdx = idx }
                            .padding(horizontal = 3.dp, vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Text(
                            text = if (pct > 0) "$pct%" else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) glass.accentPrimary else glass.textTertiary
                        )
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .width(22.dp)
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(glass.trackBackground),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            if (barHeightFraction > 0.01f) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .fillMaxHeight(barHeightFraction.coerceAtLeast(0.08f))
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            Brush.verticalGradient(
                                                colors = if (summary.completionFraction >= 1f) {
                                                    listOf(glass.success, glass.accentPrimary)
                                                } else if (isSelected) {
                                                    listOf(glass.accentPrimary, glass.accentSecondary)
                                                } else {
                                                    listOf(
                                                        glass.accentPrimary.copy(alpha = 0.72f),
                                                        glass.accentSecondary.copy(alpha = 0.55f)
                                                    )
                                                }
                                            )
                                        )
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = DateUtil.shortDayName(summary.epochDay),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = when {
                                isSelected -> glass.accentPrimary
                                isToday -> glass.textPrimary
                                else -> glass.textSecondary
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthlyTrendChartCard(
    monthlyPoints: List<DayCompletionSummary>,
    animateIn: Boolean
) {
    val glass = LocalLiquidGlass.current
    val progressReveal by animateFloatAsState(
        targetValue = if (animateIn) 1f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessVeryLow),
        label = "monthlyReveal"
    )
    val monthlyAvg = if (monthlyPoints.isEmpty()) 0
    else (monthlyPoints.map { it.completionFraction }.average() * 100).roundToInt()

    LiquidGlassCard(
        cornerRadius = 26.dp,
        contentPadding = PaddingValues(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoGraph,
                        contentDescription = null,
                        tint = glass.accentPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "30-Day Progress Trend",
                            style = MaterialTheme.typography.titleLarge,
                            color = glass.textPrimary
                        )
                        Text(
                            text = "Daily completion momentum",
                            style = MaterialTheme.typography.bodySmall,
                            color = glass.textSecondary
                        )
                    }
                }
                Text(
                    text = "$monthlyAvg%",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = glass.success
                )
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(136.dp)
            ) {
                val w = size.width
                val h = size.height
                val topPad = 12.dp.toPx()
                val bottomPad = 12.dp.toPx()
                val chartH = (h - topPad - bottomPad).coerceAtLeast(1f)

                // Subtle horizontal reference gridlines (0%, 50%, 100%)
                listOf(0f, 0.5f, 1f).forEach { level ->
                    val y = topPad + chartH * (1f - level)
                    drawLine(
                        color = glass.glassBorderMid.copy(alpha = 0.45f),
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                if (monthlyPoints.size >= 2) {
                    val stepX = w / (monthlyPoints.size - 1).toFloat()
                    val pts = monthlyPoints.mapIndexed { idx, p ->
                        val frac = p.completionFraction.coerceIn(0f, 1f) * progressReveal
                        Offset(
                            x = idx * stepX,
                            y = topPad + chartH * (1f - frac)
                        )
                    }

                    val linePath = Path().apply {
                        moveTo(pts.first().x, pts.first().y)
                        for (i in 0 until pts.lastIndex) {
                            val p0 = pts[i]
                            val p1 = pts[i + 1]
                            val midX = (p0.x + p1.x) / 2f
                            cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                        }
                    }

                    val fillPath = Path().apply {
                        addPath(linePath)
                        lineTo(pts.last().x, topPad + chartH)
                        lineTo(pts.first().x, topPad + chartH)
                        close()
                    }

                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                glass.accentPrimary.copy(alpha = 0.32f),
                                glass.accentSecondary.copy(alpha = 0.08f),
                                Color.Transparent
                            ),
                            startY = topPad,
                            endY = topPad + chartH
                        )
                    )

                    drawPath(
                        path = linePath,
                        brush = Brush.horizontalGradient(
                            colors = listOf(glass.accentSecondary, glass.accentPrimary, glass.success)
                        ),
                        style = Stroke(
                            width = 3.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )

                    // Highlight latest day dot with glow
                    val last = pts.last()
                    drawCircle(
                        color = glass.success.copy(alpha = 0.30f),
                        radius = 10.dp.toPx(),
                        center = last
                    )
                    drawCircle(
                        color = glass.success,
                        radius = 4.5.dp.toPx(),
                        center = last
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 2.dp.toPx(),
                        center = last
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val startDay = monthlyPoints.firstOrNull()?.epochDay
                val midDay = monthlyPoints.getOrNull(monthlyPoints.size / 2)?.epochDay
                val endDay = monthlyPoints.lastOrNull()?.epochDay
                Text(
                    text = startDay?.let { DateUtil.formatShortMonthDay(it) } ?: "",
                    style = MaterialTheme.typography.labelSmall,
                    color = glass.textTertiary
                )
                Text(
                    text = midDay?.let { DateUtil.formatShortMonthDay(it) } ?: "",
                    style = MaterialTheme.typography.labelSmall,
                    color = glass.textTertiary
                )
                Text(
                    text = endDay?.let { DateUtil.formatShortMonthDay(it) } ?: "Today",
                    style = MaterialTheme.typography.labelSmall,
                    color = glass.textSecondary
                )
            }
        }
    }
}

@Composable
private fun ConsistencyHeatmapCard(
    heatmapDays: List<DayCompletionSummary>,
    todayEpochDay: Long
) {
    val glass = LocalLiquidGlass.current
    val weeks = remember(heatmapDays) { heatmapDays.chunked(7) }

    LiquidGlassCard(
        cornerRadius = 26.dp,
        contentPadding = PaddingValues(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Consistency Heatmap",
                        style = MaterialTheme.typography.titleLarge,
                        color = glass.textPrimary
                    )
                    Text(
                        text = "Last 12 weeks activity intensity",
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.textSecondary
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("Less", style = MaterialTheme.typography.labelSmall, color = glass.textTertiary)
                    listOf(0f, 0.35f, 0.7f, 1f).forEach { lvl ->
                        Box(
                            modifier = Modifier
                                .size(11.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(
                                    if (lvl == 0f) glass.trackBackground
                                    else glass.accentPrimary.copy(alpha = 0.25f + lvl * 0.75f)
                                )
                        )
                    }
                    Text("More", style = MaterialTheme.typography.labelSmall, color = glass.textTertiary)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                weeks.forEach { weekCol ->
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        weekCol.forEach { day ->
                            val frac = day.completionFraction.coerceIn(0f, 1f)
                            val cellColor = when {
                                frac >= 0.99f -> glass.success
                                frac >= 0.65f -> glass.accentPrimary.copy(alpha = 0.85f)
                                frac >= 0.30f -> glass.accentPrimary.copy(alpha = 0.48f)
                                frac > 0f -> glass.accentPrimary.copy(alpha = 0.26f)
                                else -> glass.trackBackground
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(cellColor)
                                    .then(
                                        if (day.epochDay == todayEpochDay) {
                                            Modifier.border(1.dp, Color.White, RoundedCornerShape(4.dp))
                                        } else Modifier
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HabitLeaderboardCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    items: List<HabitPerformanceItem>,
    onClickHabit: (Habit) -> Unit
) {
    val glass = LocalLiquidGlass.current

    LiquidGlassCard(
        cornerRadius = 26.dp,
        contentPadding = PaddingValues(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accent.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                }
                Column {
                    Text(title, style = MaterialTheme.typography.titleLarge, color = glass.textPrimary)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = glass.textSecondary)
                }
            }

            items.forEach { perf ->
                val color = Color(perf.habit.colorHex)
                val pct = perf.streakInfo.consistencyPercent30d
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(glass.trackBackground)
                        .clickable { onClickHabit(perf.habit) }
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HabitBadgeIcon(
                            iconKey = perf.habit.iconKey,
                            isEmoji = perf.habit.isEmoji,
                            tintColor = color,
                            isCompleted = pct >= 70,
                            size = 36.dp
                        )
                        Text(
                            text = perf.habit.name,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = glass.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        AnimatedStreakFlame(streakCount = perf.streakInfo.currentStreak, iconSize = 15.dp)
                        Text(
                            text = "$pct%",
                            style = MaterialTheme.typography.labelLarge,
                            color = color
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(glass.canvasMid.copy(alpha = 0.35f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth((pct / 100f).coerceIn(0f, 1f))
                                .height(5.dp)
                                .clip(CircleShape)
                                .background(Brush.horizontalGradient(listOf(color, accent)))
                        )
                    }
                }
            }
        }
    }
}
