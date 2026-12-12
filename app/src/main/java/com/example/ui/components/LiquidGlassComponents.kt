package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalLiquidGlass
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

enum class HabitFlowTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME("home", "Home", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    HABITS("habits", "Habits", Icons.Rounded.CheckCircle, Icons.Outlined.CheckCircle, "nav_habits"),
    STATS("stats", "Stats", Icons.Rounded.BarChart, Icons.Outlined.BarChart, "nav_stats"),
    CALENDAR("calendar", "Calendar", Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth, "nav_calendar"),
    SETTINGS("settings", "Settings", Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings")
}

fun resolveHabitIcon(key: String): ImageVector = when (key) {
    "water" -> Icons.Rounded.WaterDrop
    "book" -> Icons.Rounded.MenuBook
    "fitness" -> Icons.Rounded.FitnessCenter
    "meditation" -> Icons.Rounded.SelfImprovement
    "study" -> Icons.Rounded.School
    "journal" -> Icons.Rounded.EditNote
    "walk" -> Icons.Rounded.DirectionsWalk
    "sleep" -> Icons.Rounded.Bedtime
    "lightbulb" -> Icons.Rounded.Lightbulb
    "heart" -> Icons.Rounded.Favorite
    "bolt" -> Icons.Rounded.Bolt
    "leaf" -> Icons.Rounded.Eco
    "music" -> Icons.Rounded.MusicNote
    "code" -> Icons.Rounded.Code
    "target" -> Icons.Rounded.TrackChanges
    "sun" -> Icons.Rounded.WbSunny
    "coffee" -> Icons.Rounded.LocalCafe
    else -> Icons.Rounded.AutoAwesome
}

/**
 * Full-bleed animated Apple-inspired aurora mesh background with gently drifting light orbs
 * and subtle ambient floating stardust particles.
 */
@Composable
fun AnimatedAuroraBackground(
    modifier: Modifier = Modifier
) {
    val glass = LocalLiquidGlass.current
    val infinite = rememberInfiniteTransition(label = "auroraBg")

    val driftA by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "driftA"
    )
    val driftB by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 24000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "driftB"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        // Base atmospheric gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(glass.canvasTop, glass.canvasMid, glass.canvasBottom)
            )
        )

        val w = size.width
        val h = size.height

        // Orb 1: Top-right luminous accent orb
        val orb1Center = Offset(
            x = w * (0.82f + 0.10f * cos(driftA)),
            y = h * (0.14f + 0.06f * sin(driftA))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glass.orbPrimary, Color.Transparent),
                center = orb1Center,
                radius = w * 0.72f * pulse
            ),
            radius = w * 0.72f * pulse,
            center = orb1Center
        )

        // Orb 2: Mid-left secondary aurora orb
        val orb2Center = Offset(
            x = w * (0.14f + 0.12f * sin(driftB)),
            y = h * (0.46f + 0.08f * cos(driftB))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glass.orbSecondary, Color.Transparent),
                center = orb2Center,
                radius = w * 0.68f
            ),
            radius = w * 0.68f,
            center = orb2Center
        )

        // Orb 3: Lower ambient emerald glow
        val orb3Center = Offset(
            x = w * (0.68f + 0.14f * cos(driftB + 1.4f)),
            y = h * (0.86f + 0.05f * sin(driftA))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glass.orbTertiary, Color.Transparent),
                center = orb3Center,
                radius = w * 0.62f * pulse
            ),
            radius = w * 0.62f * pulse,
            center = orb3Center
        )

        // Subtle ambient floating micro-particles
        val particleAlpha = if (glass.isDark) 0.18f else 0.10f
        val particleColor = if (glass.isDark) Color.White else glass.accentPrimary
        for (i in 0 until 14) {
            val seed = i * 1.37f
            val px = ((sin(seed * 2.1f + driftA * 0.25f) * 0.5f + 0.5f) * w)
            val py = ((cos(seed * 1.7f + driftB * 0.2f) * 0.5f + 0.5f) * h)
            val r = (1.5f + (i % 3) * 1.1f).dp.toPx()
            val alpha = particleAlpha * (0.45f + 0.55f * sin(driftA + seed))
            drawCircle(
                color = particleColor.copy(alpha = alpha.coerceIn(0.02f, 0.25f)),
                radius = r,
                center = Offset(px, py)
            )
        }
    }
}

/**
 * Translucent Apple Liquid Glass card with specular top-left border refraction,
 * subtle inner reflection sheen, optional ambient glow, and spring press interaction.
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    glowColor: Color? = null,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val glass = LocalLiquidGlass.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.975f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "glassCardScale"
    )
    val shape = RoundedCornerShape(cornerRadius)

    val borderBrush = Brush.linearGradient(
        colors = listOf(
            glowColor?.copy(alpha = if (glass.isDark) 0.55f else 0.65f) ?: glass.glassBorderHighlight,
            glass.glassBorderMid,
            glowColor?.copy(alpha = 0.28f) ?: glass.glassBorderSubtle
        )
    )

    val fillBrush = Brush.linearGradient(
        colors = listOf(
            if (glowColor != null && glass.isDark) {
                glowColor.copy(alpha = 0.14f)
            } else {
                glass.glassFillTop
            },
            glass.glassFillBottom
        )
    )

    Box(
        modifier = modifier
            .scale(scale)
            .then(
                if (glowColor != null) {
                    Modifier.drawBehind {
                        drawRoundRect(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    glowColor.copy(alpha = if (glass.isDark) 0.20f else 0.14f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.5f, size.height * 0.5f),
                                radius = size.maxDimension * 0.72f
                            ),
                            cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
                        )
                    }
                } else Modifier
            )
            .shadow(
                elevation = if (glass.isDark) 10.dp else 8.dp,
                shape = shape,
                ambientColor = glowColor?.copy(alpha = 0.25f) ?: Color.Black.copy(alpha = 0.18f),
                spotColor = glowColor?.copy(alpha = 0.25f) ?: Color.Black.copy(alpha = 0.14f)
            )
            .clip(shape)
            .background(fillBrush)
            .drawBehind {
                // Subtle top specular liquid-glass highlight arc
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(glass.specularSheen, Color.Transparent),
                        startY = 0f,
                        endY = size.height * 0.28f
                    )
                )
            }
            .border(width = 1.dp, brush = borderBrush, shape = shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = ripple(color = glass.accentPrimary.copy(alpha = 0.25f)),
                        onClick = onClick
                    )
                } else Modifier
            )
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun LiquidGlassPill(
    text: String,
    selected: Boolean = false,
    accentColor: Color? = null,
    leadingIcon: ImageVector? = null,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val glass = LocalLiquidGlass.current
    val activeColor = accentColor ?: glass.accentPrimary
    val bg by animateColorAsState(
        targetValue = if (selected) activeColor.copy(alpha = if (glass.isDark) 0.24f else 0.18f)
        else glass.glassFillTop,
        animationSpec = tween(220),
        label = "pillBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) activeColor.copy(alpha = 0.70f) else glass.glassBorderMid,
        animationSpec = tween(220),
        label = "pillBorder"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            if (glass.isDark) Color.White else activeColor
        } else {
            glass.textSecondary
        },
        animationSpec = tween(220),
        label = "pillContent"
    )

    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(bg)
            .border(1.dp, borderColor, CircleShape)
            .then(
                if (onClick != null) {
                    Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onClick)
                } else Modifier
            )
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(15.dp)
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Animated Liquid Glass circular progress ring with radiant sweep gradient and specular cap.
 */
@Composable
fun AnimatedProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 132.dp,
    strokeWidth: Dp = 12.dp,
    primaryColor: Color = LocalLiquidGlass.current.accentPrimary,
    secondaryColor: Color = LocalLiquidGlass.current.accentSecondary,
    centerContent: @Composable BoxScope.() -> Unit
) {
    val glass = LocalLiquidGlass.current
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "ringProgress"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f + 4.dp.toPx()
            val arcSize = Size(this.size.width - inset * 2, this.size.height - inset * 2)
            val topLeft = Offset(inset, inset)

            // Frosted background track
            drawArc(
                color = glass.trackBackground,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            val sweep = animatedProgress * 360f
            if (sweep > 0.5f) {
                // Soft ambient glow halo behind active arc
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(primaryColor.copy(alpha = 0.28f), secondaryColor.copy(alpha = 0.28f), primaryColor.copy(alpha = 0.28f))
                    ),
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx * 1.85f, cap = StrokeCap.Round)
                )

                // Main luminous gradient arc
                drawArc(
                    brush = Brush.linearGradient(
                        colors = listOf(primaryColor, secondaryColor, glass.success)
                    ),
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )

                // Specular bright tip dot at end of arc
                val angleRad = ((-90f + sweep) * PI / 180.0)
                val radius = arcSize.width / 2f
                val tipX = center.x + (radius * cos(angleRad)).toFloat()
                val tipY = center.y + (radius * sin(angleRad)).toFloat()
                drawCircle(
                    color = Color.White.copy(alpha = 0.85f),
                    radius = strokePx * 0.26f,
                    center = Offset(tipX, tipY)
                )
            }
        }
        centerContent()
    }
}

/**
 * Animated glowing streak flame indicator.
 */
@Composable
fun AnimatedStreakFlame(
    streakCount: Int,
    modifier: Modifier = Modifier,
    iconSize: Dp = 20.dp,
    showLabel: Boolean = true
) {
    val glass = LocalLiquidGlass.current
    val active = streakCount > 0
    val infinite = rememberInfiniteTransition(label = "flamePulse")
    val flicker by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.10f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flameScale"
    )

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (active) {
                Canvas(modifier = Modifier.size(iconSize * 1.45f)) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(glass.flameStart.copy(alpha = 0.35f), Color.Transparent)
                        )
                    )
                }
            }
            Icon(
                imageVector = Icons.Rounded.LocalFireDepartment,
                contentDescription = "Streak flame",
                tint = if (active) glass.flameEnd else glass.textTertiary,
                modifier = Modifier
                    .size(iconSize)
                    .scale(if (active) flicker else 1f)
            )
        }
        if (showLabel) {
            Text(
                text = "$streakCount",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = if (active) glass.flameStart else glass.textTertiary
            )
        }
    }
}

/**
 * Circular habit badge displaying either a Material vector icon or custom emoji inside a tinted glass orb.
 */
@Composable
fun HabitBadgeIcon(
    iconKey: String,
    isEmoji: Boolean,
    tintColor: Color,
    isCompleted: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 46.dp
) {
    val scale by animateFloatAsState(
        targetValue = if (isCompleted) 1.06f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "badgeScale"
    )
    val glass = LocalLiquidGlass.current

    Box(
        modifier = modifier
            .size(size)
            .scale(scale)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        tintColor.copy(alpha = if (isCompleted) 0.34f else 0.22f),
                        tintColor.copy(alpha = if (isCompleted) 0.16f else 0.08f)
                    )
                )
            )
            .border(
                width = 1.dp,
                color = tintColor.copy(alpha = if (isCompleted) 0.65f else 0.30f),
                shape = RoundedCornerShape(16.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isEmoji) {
            Text(
                text = iconKey,
                fontSize = (size.value * 0.48f).sp
            )
        } else {
            Icon(
                imageVector = resolveHabitIcon(iconKey),
                contentDescription = null,
                tint = if (glass.isDark) Color.White else tintColor,
                modifier = Modifier.size(size * 0.50f)
            )
        }
    }
}

/**
 * Interactive circular completion button with glowing checkmark animation,
 * multi-step progress arc, spring scale effect, and subtle celebratory particle burst!
 */
@Composable
fun HabitCompletionButton(
    completedCount: Int,
    targetCount: Int,
    accentColor: Color,
    habitName: String,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCompleted = completedCount >= targetCount.coerceAtLeast(1)
    val fraction = (completedCount.toFloat() / targetCount.coerceAtLeast(1)).coerceIn(0f, 1f)
    val glass = LocalLiquidGlass.current

    var wasCompleted by remember { mutableStateOf(isCompleted) }
    val burstProgress = remember { Animatable(0f) }
    val popScale = remember { Animatable(1f) }

    LaunchedEffect(isCompleted) {
        if (isCompleted && !wasCompleted) {
            popScale.snapTo(0.75f)
            burstProgress.snapTo(0f)
            popScale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
            )
            burstProgress.animateTo(
                1f,
                tween(durationMillis = 520, easing = FastOutSlowInEasing)
            )
        }
        wasCompleted = isCompleted
    }

    val checkProgress by animateFloatAsState(
        targetValue = if (isCompleted) 1f else 0f,
        animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
        label = "checkStroke"
    )
    val ringFraction by animateFloatAsState(
        targetValue = fraction,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "stepArc"
    )

    Box(
        modifier = modifier
            .size(50.dp)
            .minimumInteractiveComponentSize()
            .semantics {
                contentDescription = if (isCompleted) {
                    "Mark $habitName incomplete"
                } else {
                    "Complete $habitName ($completedCount of $targetCount)"
                }
            }
            .clip(CircleShape)
            .clickable(
                role = Role.Button,
                onClick = onToggle
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .size(48.dp)
                .scale(popScale.value)
        ) {
            val radius = size.minDimension * 0.36f
            val c = center

            // Celebratory radial particle burst
            val bp = burstProgress.value
            if (bp > 0.01f && bp < 0.99f) {
                val particleAlpha = (1f - bp).coerceIn(0f, 1f)
                val count = 10
                for (i in 0 until count) {
                    val angle = (i * (360f / count) + 18f) * (PI / 180.0)
                    val dist = radius * (1.05f + bp * 0.95f)
                    val px = c.x + (cos(angle) * dist).toFloat()
                    val py = c.y + (sin(angle) * dist).toFloat()
                    val pColor = if (i % 2 == 0) accentColor else glass.success
                    drawCircle(
                        color = pColor.copy(alpha = particleAlpha * 0.9f),
                        radius = (3.2f * (1f - bp * 0.6f)).dp.toPx(),
                        center = Offset(px, py)
                    )
                }
            }

            // Outer glow when completed
            if (isCompleted) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accentColor.copy(alpha = 0.42f), Color.Transparent),
                        center = c,
                        radius = radius * 1.65f
                    ),
                    radius = radius * 1.65f,
                    center = c
                )
            }

            // Base circle fill & border
            if (isCompleted) {
                drawCircle(
                    brush = Brush.linearGradient(
                        colors = listOf(accentColor, glass.success)
                    ),
                    radius = radius,
                    center = c
                )
            } else {
                drawCircle(
                    color = glass.trackBackground,
                    radius = radius,
                    center = c
                )
                drawCircle(
                    color = glass.glassBorderHighlight,
                    radius = radius,
                    center = c,
                    style = Stroke(width = 1.4.dp.toPx())
                )
            }

            // Multi-step partial progress ring
            if (!isCompleted && ringFraction > 0.01f) {
                val arcRadius = radius
                drawArc(
                    color = accentColor,
                    startAngle = -90f,
                    sweepAngle = 360f * ringFraction,
                    useCenter = false,
                    topLeft = Offset(c.x - arcRadius, c.y - arcRadius),
                    size = Size(arcRadius * 2f, arcRadius * 2f),
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Animated checkmark stroke
            if (checkProgress > 0.02f) {
                val p1 = Offset(c.x - radius * 0.36f, c.y + radius * 0.02f)
                val p2 = Offset(c.x - radius * 0.08f, c.y + radius * 0.32f)
                val p3 = Offset(c.x + radius * 0.40f, c.y - radius * 0.26f)

                val path = Path().apply {
                    moveTo(p1.x, p1.y)
                    val firstSeg = (checkProgress * 2f).coerceIn(0f, 1f)
                    lineTo(
                        p1.x + (p2.x - p1.x) * firstSeg,
                        p1.y + (p2.y - p1.y) * firstSeg
                    )
                    if (checkProgress > 0.5f) {
                        val secondSeg = ((checkProgress - 0.5f) * 2f).coerceIn(0f, 1f)
                        lineTo(
                            p2.x + (p3.x - p2.x) * secondSeg,
                            p2.y + (p3.y - p2.y) * secondSeg
                        )
                    }
                }
                drawPath(
                    path = path,
                    color = Color.White,
                    style = Stroke(
                        width = 2.6.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
        }

        // Show step counter for partial multi-target habits
        if (!isCompleted && targetCount > 1 && completedCount > 0) {
            Text(
                text = "$completedCount",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = accentColor
            )
        }
    }
}

/**
 * Floating translucent Liquid Glass bottom navigation capsule for mobile screens.
 * Respects WindowInsets.navigationBars cleanly so gesture pills never overlap items.
 */
@Composable
fun FloatingGlassNavBar(
    currentTab: HabitFlowTab,
    onSelectTab: (HabitFlowTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalLiquidGlass.current
    val capsuleShape = RoundedCornerShape(30.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 18.dp,
                    shape = capsuleShape,
                    ambientColor = Color.Black.copy(alpha = 0.35f),
                    spotColor = glass.accentPrimary.copy(alpha = 0.22f)
                )
                .clip(capsuleShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(glass.glassNavTop, glass.glassNavBottom)
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            glass.glassBorderHighlight,
                            glass.glassBorderMid,
                            glass.accentPrimary.copy(alpha = 0.22f)
                        )
                    ),
                    shape = capsuleShape
                )
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            HabitFlowTab.entries.forEach { tab ->
                val selected = tab == currentTab
                val scale by animateFloatAsState(
                    targetValue = if (selected) 1.05f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "navItemScale"
                )
                val tint by animateColorAsState(
                    targetValue = if (selected) glass.accentPrimary else glass.textTertiary,
                    animationSpec = tween(200),
                    label = "navItemTint"
                )
                val pillBg by animateColorAsState(
                    targetValue = if (selected) glass.accentPrimary.copy(alpha = if (glass.isDark) 0.18f else 0.14f)
                    else Color.Transparent,
                    animationSpec = tween(220),
                    label = "navPillBg"
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .testTag(tab.testTag)
                        .clip(RoundedCornerShape(22.dp))
                        .background(pillBg)
                        .clickable { onSelectTab(tab) }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.label,
                        tint = tint,
                        modifier = Modifier
                            .size(22.dp)
                            .scale(scale)
                    )
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                        ),
                        color = tint,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Translucent Liquid Glass side NavigationRail for tablet / foldable wide layouts.
 */
@Composable
fun GlassNavigationRail(
    brandName: String,
    currentTab: HabitFlowTab,
    onSelectTab: (HabitFlowTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalLiquidGlass.current
    Column(
        modifier = modifier
            .fillMaxHeight()
            .width(96.dp)
            .padding(vertical = 16.dp, horizontal = 10.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(glass.glassNavTop, glass.glassNavBottom)
                )
            )
            .border(1.dp, glass.glassBorderMid, RoundedCornerShape(28.dp))
            .padding(vertical = 18.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.linearGradient(listOf(glass.accentPrimary, glass.accentSecondary))
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = brandName,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        HabitFlowTab.entries.forEach { tab ->
            val selected = tab == currentTab
            val tint by animateColorAsState(
                targetValue = if (selected) glass.accentPrimary else glass.textTertiary,
                animationSpec = tween(200),
                label = "railTint"
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(tab.testTag)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        if (selected) glass.accentPrimary.copy(alpha = 0.16f) else Color.Transparent
                    )
                    .clickable { onSelectTab(tab) }
                    .padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = tab.label,
                    tint = tint,
                    modifier = Modifier.size(23.dp)
                )
                Text(
                    text = tab.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = tint,
                    maxLines = 1
                )
            }
        }
    }
}
