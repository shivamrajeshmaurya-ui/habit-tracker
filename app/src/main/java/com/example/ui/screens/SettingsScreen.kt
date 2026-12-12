package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AccentPalette
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassPill
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.viewmodel.HabitFlowUiState
import com.example.util.DateUtil

@Composable
fun SettingsScreen(
    uiState: HabitFlowUiState,
    onUpdateDisplayName: (String) -> Unit,
    onUpdateBrandName: (String) -> Unit,
    onSetDarkTheme: (Boolean) -> Unit,
    onSetAccentPalette: (AccentPalette) -> Unit,
    onSetWeekStartsMonday: (Boolean) -> Unit,
    onSetNotificationsEnabled: (Boolean) -> Unit,
    onSetDailyReminderTime: (Int, Int) -> Unit,
    onExportJson: ((String) -> Unit) -> Unit,
    onResetStatistics: () -> Unit,
    onClearAllData: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    bottomSpacerHeight: Dp = 112.dp,
    modifier: Modifier = Modifier
) {
    val glass = LocalLiquidGlass.current
    val settings = uiState.settings
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var displayNameDraft by remember(settings.displayName) { mutableStateOf(settings.displayName) }
    var brandNameDraft by remember(settings.brandName) { mutableStateOf(settings.brandName) }
    var exportedJsonPreview by remember { mutableStateOf<String?>(null) }
    var showResetStatsConfirm by remember { mutableStateOf(false) }
    var showClearAllConfirm by remember { mutableStateOf(false) }

    if (exportedJsonPreview != null) {
        val json = exportedJsonPreview!!
        AlertDialog(
            onDismissRequest = { exportedJsonPreview = null },
            title = { Text("Export HabitFlow Data") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Your complete habits and completion history in portable JSON format:",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(glass.trackBackground)
                            .verticalScroll(rememberScrollState())
                            .padding(10.dp)
                    ) {
                        Text(
                            text = json,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "application/json"
                            putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.export_data_subject))
                            putExtra(Intent.EXTRA_TEXT, json)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Export HabitFlow Data"))
                    }
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Share")
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(json))
                            exportedJsonPreview = null
                        }
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Copy")
                    }
                    TextButton(onClick = { exportedJsonPreview = null }) {
                        Text("Close")
                    }
                }
            }
        )
    }

    if (showResetStatsConfirm) {
        AlertDialog(
            onDismissRequest = { showResetStatsConfirm = false },
            title = { Text("Reset all statistics?") },
            text = { Text("This clears your completion history and streaks while keeping all of your habits intact.") },
            confirmButton = {
                Button(
                    onClick = {
                        onResetStatistics()
                        showResetStatsConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = glass.danger)
                ) {
                    Text("Reset Stats", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetStatsConfirm = false }) { Text("Cancel") }
            }
        )
    }

    if (showClearAllConfirm) {
        AlertDialog(
            onDismissRequest = { showClearAllConfirm = false },
            title = { Text("Clear all habits & data?") },
            text = { Text("This permanently deletes all habits and completion records on this device.") },
            confirmButton = {
                Button(
                    onClick = {
                        onClearAllData()
                        showClearAllConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = glass.danger)
                ) {
                    Text("Clear Everything", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearAllConfirm = false }) { Text("Cancel") }
            }
        )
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
        item(key = "settings_header") {
            Column {
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.headlineLarge,
                    color = glass.textPrimary
                )
                Text(
                    text = "Personalize your Liquid Glass space",
                    style = MaterialTheme.typography.bodyMedium,
                    color = glass.textSecondary
                )
            }
        }

        // Profile & Branding
        item(key = "profile_section") {
            LiquidGlassCard(
                cornerRadius = 26.dp,
                contentPadding = PaddingValues(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Person, contentDescription = null, tint = glass.accentPrimary)
                        Text("Profile & Branding", style = MaterialTheme.typography.titleLarge, color = glass.textPrimary)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = displayNameDraft,
                            onValueChange = { displayNameDraft = it },
                            label = { Text("Display Name") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_name_input")
                        )
                        Button(
                            onClick = { onUpdateDisplayName(displayNameDraft) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("settings_name_save")
                        ) {
                            Text("Save")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = brandNameDraft,
                            onValueChange = { brandNameDraft = it },
                            label = { Text("App Brand Title") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_brand_input")
                        )
                        OutlinedButton(
                            onClick = { onUpdateBrandName(brandNameDraft) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.height(52.dp)
                        ) {
                            Text("Apply")
                        }
                    }
                }
            }
        }

        // Appearance: Dark/Light + Accent Color
        item(key = "appearance_section") {
            LiquidGlassCard(
                cornerRadius = 26.dp,
                contentPadding = PaddingValues(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Palette, contentDescription = null, tint = glass.accentPrimary)
                        Text("Appearance", style = MaterialTheme.typography.titleLarge, color = glass.textPrimary)
                    }

                    // Theme mode toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LiquidGlassPill(
                            text = "Obsidian Dark",
                            selected = settings.isDarkTheme,
                            leadingIcon = Icons.Rounded.DarkMode,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_dark_mode"),
                            onClick = { onSetDarkTheme(true) }
                        )
                        LiquidGlassPill(
                            text = "Porcelain Light",
                            selected = !settings.isDarkTheme,
                            leadingIcon = Icons.Rounded.LightMode,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_light_mode"),
                            onClick = { onSetDarkTheme(false) }
                        )
                    }

                    // Accent palettes
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Liquid Glass Accent",
                            style = MaterialTheme.typography.titleSmall,
                            color = glass.textSecondary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            AccentPalette.entries.forEach { palette ->
                                val selected = settings.accentPalette == palette
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onSetAccentPalette(palette) }
                                        .padding(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.linearGradient(
                                                    listOf(Color(palette.primaryHex), Color(palette.secondaryHex))
                                                )
                                            )
                                            .border(
                                                width = if (selected) 3.dp else 1.dp,
                                                color = if (selected) Color.White else Color.White.copy(alpha = 0.25f),
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = "${palette.displayName} selected",
                                                tint = Color.White,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = palette.displayName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) glass.accentPrimary else glass.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Calendar & Notifications Preferences
        item(key = "preferences_section") {
            LiquidGlassCard(
                cornerRadius = 26.dp,
                contentPadding = PaddingValues(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = glass.accentPrimary)
                        Text("Schedule & Reminders", style = MaterialTheme.typography.titleLarge, color = glass.textPrimary)
                    }

                    // Week start preference
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Week Starts On",
                            style = MaterialTheme.typography.titleSmall,
                            color = glass.textSecondary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            LiquidGlassPill(
                                text = "Monday",
                                selected = settings.weekStartsOnMonday,
                                modifier = Modifier.weight(1f),
                                onClick = { onSetWeekStartsMonday(true) }
                            )
                            LiquidGlassPill(
                                text = "Sunday",
                                selected = !settings.weekStartsOnMonday,
                                modifier = Modifier.weight(1f),
                                onClick = { onSetWeekStartsMonday(false) }
                            )
                        }
                    }

                    // Notifications toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Daily Check-in Reminders",
                                style = MaterialTheme.typography.titleSmall,
                                color = glass.textPrimary
                            )
                            Text(
                                text = if (settings.notificationsEnabled) {
                                    "Scheduled daily at ${DateUtil.formatTime(settings.dailyReminderHour, settings.dailyReminderMinute)}"
                                } else {
                                    "Gentle reminder to keep your streaks alive"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = glass.textSecondary
                            )
                        }
                        Switch(
                            checked = settings.notificationsEnabled,
                            onCheckedChange = { enabled ->
                                if (enabled) onRequestNotificationPermission()
                                onSetNotificationsEnabled(enabled)
                            },
                            modifier = Modifier.testTag("settings_notifications_switch")
                        )
                    }

                    if (settings.notificationsEnabled) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(glass.trackBackground)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LiquidGlassPill(
                                text = "-30m",
                                onClick = {
                                    val total = (settings.dailyReminderHour * 60 + settings.dailyReminderMinute - 30 + 1440) % 1440
                                    onSetDailyReminderTime(total / 60, total % 60)
                                }
                            )
                            Text(
                                text = DateUtil.formatTime(settings.dailyReminderHour, settings.dailyReminderMinute),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = glass.accentPrimary
                            )
                            LiquidGlassPill(
                                text = "+30m",
                                onClick = {
                                    val total = (settings.dailyReminderHour * 60 + settings.dailyReminderMinute + 30) % 1440
                                    onSetDailyReminderTime(total / 60, total % 60)
                                }
                            )
                        }
                    }
                }
            }
        }

        // Data Management
        item(key = "data_section") {
            LiquidGlassCard(
                cornerRadius = 26.dp,
                contentPadding = PaddingValues(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Data & Storage",
                        style = MaterialTheme.typography.titleLarge,
                        color = glass.textPrimary
                    )
                    Text(
                        text = "All habits and check-ins are stored locally on your device via Room & DataStore, ready for future cloud sync.",
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.textSecondary
                    )

                    Button(
                        onClick = { onExportJson { exportedJsonPreview = it } },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("settings_export_button")
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Export Habit Data (JSON)")
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showResetStatsConfirm = true },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = glass.flameStart),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("settings_reset_stats_button")
                        ) {
                            Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Reset Stats")
                        }

                        OutlinedButton(
                            onClick = { showClearAllConfirm = true },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = glass.danger),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("settings_clear_all_button")
                        ) {
                            Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Clear All")
                        }
                    }
                }
            }
        }
    }
}
