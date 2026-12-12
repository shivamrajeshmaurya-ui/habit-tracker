package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.Habit
import com.example.data.model.HabitStreakInfo
import com.example.ui.components.AnimatedAuroraBackground
import com.example.ui.components.FloatingGlassNavBar
import com.example.ui.components.GlassNavigationRail
import com.example.ui.components.HabitFlowTab
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.HabitDetailSheet
import com.example.ui.screens.HabitEditorSheet
import com.example.ui.screens.HabitsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.theme.HabitFlowTheme
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.viewmodel.HabitFlowViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: HabitFlowViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            // Dynamically adapt system bar icon contrast to Dark/Light theme
            LaunchedEffect(uiState.settings.isDarkTheme) {
                val style = if (uiState.settings.isDarkTheme) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            HabitFlowTheme(
                darkTheme = uiState.settings.isDarkTheme,
                accentPalette = uiState.settings.accentPalette
            ) {
                HabitFlowAppShell(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun HabitFlowAppShell(
    viewModel: HabitFlowViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val glass = LocalLiquidGlass.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var currentTab by remember { mutableStateOf(HabitFlowTab.HOME) }
    var showEditorSheet by remember { mutableStateOf(false) }
    var habitBeingEdited by remember { mutableStateOf<Habit?>(null) }
    var detailHabitId by remember { mutableStateOf<Long?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    // Refresh today's date whenever user resumes the app across midnight/timezone changes
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshTodayDate()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Collect subtle feedback toasts
    LaunchedEffect(Unit) {
        viewModel.toastEvents.collect { msg ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = msg,
                duration = SnackbarDuration.Short
            )
        }
    }

    // Runtime notification permission launcher for Android 13+
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { /* Gracefully continue whether granted or denied */ }

    val requestNotificationsIfNeeded: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    // Back press from secondary tabs returns smoothly to Home
    BackHandler(enabled = currentTab != HabitFlowTab.HOME) {
        currentTab = HabitFlowTab.HOME
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Full-bleed animated ambient aurora & subtle floating particles
        AnimatedAuroraBackground()

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWideScreen = maxWidth >= 640.dp
            val contentBottomSpacer = if (isWideScreen) 32.dp else 116.dp

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
            ) {
                if (isWideScreen) {
                    GlassNavigationRail(
                        brandName = uiState.settings.brandName,
                        currentTab = currentTab,
                        onSelectTab = { currentTab = it }
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    AnimatedContent(
                        targetState = currentTab,
                        transitionSpec = {
                            (fadeIn(tween(240)) + slideInVertically(tween(260)) { it / 24 })
                                .togetherWith(fadeOut(tween(180)))
                        },
                        label = "tabContent",
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 780.dp)
                    ) { tab ->
                        when (tab) {
                            HabitFlowTab.HOME -> HomeScreen(
                                uiState = uiState,
                                onStepHabit = { viewModel.stepHabitToday(it) },
                                onOpenHabitDetail = { detailHabitId = it.id },
                                onOpenCreateHabit = {
                                    habitBeingEdited = null
                                    showEditorSheet = true
                                },
                                onAddPreset = { viewModel.addPresetHabit(it) },
                                onToggleTheme = { viewModel.setDarkTheme(!uiState.settings.isDarkTheme) },
                                onUpdateDisplayName = { viewModel.updateDisplayName(it) },
                                bottomSpacerHeight = contentBottomSpacer
                            )

                            HabitFlowTab.HABITS -> HabitsScreen(
                                uiState = uiState,
                                onCreateHabit = {
                                    habitBeingEdited = null
                                    showEditorSheet = true
                                },
                                onEditHabit = {
                                    habitBeingEdited = it
                                    showEditorSheet = true
                                },
                                onOpenDetail = { detailHabitId = it.id },
                                onUpdateStatus = { habit, status -> viewModel.updateHabitStatus(habit, status) },
                                onDeleteHabit = { viewModel.deleteHabit(it) },
                                onAddPreset = { viewModel.addPresetHabit(it) },
                                bottomSpacerHeight = contentBottomSpacer
                            )

                            HabitFlowTab.STATS -> StatsScreen(
                                uiState = uiState,
                                onOpenHabitDetail = { detailHabitId = it.id },
                                bottomSpacerHeight = contentBottomSpacer
                            )

                            HabitFlowTab.CALENDAR -> CalendarScreen(
                                uiState = uiState,
                                onShiftMonth = { viewModel.shiftCalendarMonth(it) },
                                onJumpToday = { viewModel.jumpCalendarToToday() },
                                onSelectDay = { viewModel.selectCalendarDay(it) },
                                onToggleHabitOnDay = { habit, day -> viewModel.toggleHabitOnDay(habit, day) },
                                bottomSpacerHeight = contentBottomSpacer
                            )

                            HabitFlowTab.SETTINGS -> SettingsScreen(
                                uiState = uiState,
                                onUpdateDisplayName = { viewModel.updateDisplayName(it) },
                                onUpdateBrandName = { viewModel.updateBrandName(it) },
                                onSetDarkTheme = { viewModel.setDarkTheme(it) },
                                onSetAccentPalette = { viewModel.setAccentPalette(it) },
                                onSetWeekStartsMonday = { viewModel.setWeekStartsOnMonday(it) },
                                onSetNotificationsEnabled = { viewModel.setNotificationsEnabled(it) },
                                onSetDailyReminderTime = { h, m -> viewModel.setDailyReminderTime(h, m) },
                                onExportJson = { callback -> viewModel.exportDataJson(callback) },
                                onResetStatistics = { viewModel.resetStatistics() },
                                onClearAllData = { viewModel.clearAllData() },
                                onRequestNotificationPermission = requestNotificationsIfNeeded,
                                bottomSpacerHeight = contentBottomSpacer
                            )
                        }
                    }
                }
            }

            // Floating Glass Bottom Navigation Bar on compact screens
            if (!isWideScreen) {
                FloatingGlassNavBar(
                    currentTab = currentTab,
                    onSelectTab = { currentTab = it },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }

            // Floating frosted toast host
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = if (isWideScreen) 24.dp else 102.dp, start = 20.dp, end = 20.dp)
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    shape = RoundedCornerShape(18.dp),
                    containerColor = if (glass.isDark) Color(0xFF172238) else Color(0xFF0F172A),
                    contentColor = Color.White
                )
            }
        }
    }

    // Add / Edit Habit Modal Sheet
    if (showEditorSheet) {
        HabitEditorSheet(
            initialHabit = habitBeingEdited,
            onDismiss = {
                showEditorSheet = false
                habitBeingEdited = null
            },
            onSave = { habit ->
                viewModel.saveHabit(habit)
                showEditorSheet = false
                habitBeingEdited = null
            },
            onRequestNotificationPermission = requestNotificationsIfNeeded
        )
    }

    // Habit Detail & Individual Streak History Sheet
    val activeDetailHabit = detailHabitId?.let { id -> uiState.allHabits.find { it.id == id } }
    if (activeDetailHabit != null) {
        HabitDetailSheet(
            habit = activeDetailHabit,
            streakInfo = uiState.streaksByHabitId[activeDetailHabit.id]
                ?: HabitStreakInfo(activeDetailHabit.id, 0, 0, 0, 0),
            completionsMap = uiState.completionsMap,
            todayEpochDay = uiState.todayEpochDay,
            onDismiss = { detailHabitId = null },
            onEdit = {
                detailHabitId = null
                habitBeingEdited = activeDetailHabit
                showEditorSheet = true
            },
            onUpdateStatus = { status -> viewModel.updateHabitStatus(activeDetailHabit, status) },
            onDelete = { viewModel.deleteHabit(activeDetailHabit) },
            onToggleDay = { day -> viewModel.toggleHabitOnDay(activeDetailHabit, day) }
        )
    }
}
