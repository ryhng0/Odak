package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.OdakAmbientTracks
import com.example.model.StudyDateUtils
import com.example.model.StudySession
import com.example.model.StudyTask
import com.example.model.TaskPriority
import com.example.model.UserSettings
import com.example.notifications.NotificationPrefs
import com.example.ui.AudioUiState
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.OdakThemePreset
import java.util.Calendar

@Composable
fun AdFreeBadge(modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
        shape = RoundedCornerShape(50.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.VerifiedUser,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = "Reklamsız",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(24.dp),
        tonalElevation = 1.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = onAction,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("empty_state_action_button")
                ) {
                    Text(actionLabel)
                }
            }
        }
    }
}

@Composable
fun MiniAudioPlayerBar(
    audioState: AudioUiState,
    onTogglePause: () -> Unit,
    onStop: () -> Unit,
    onOpenMusic: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = audioState.activeTrackCount > 0,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        val activeNames = remember(audioState.trackLevels) {
            audioState.trackLevels.keys
                .mapNotNull { id -> OdakAmbientTracks.firstOrNull { it.id == id }?.title }
                .joinToString(" • ")
        }
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(18.dp),
            tonalElevation = 4.dp,
            onClick = onOpenMusic,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .testTag("mini_audio_player_bar")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = activeNames.ifEmpty { "Çalışma Sesi" },
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (audioState.isPaused) "Duraklatıldı" else "${audioState.activeTrackCount} katman çalıyor",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f)
                    )
                }
                IconButton(
                    onClick = onTogglePause,
                    modifier = Modifier.testTag("mini_audio_toggle_button")
                ) {
                    Icon(
                        imageVector = if (audioState.isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                        contentDescription = "Sesi başlat veya duraklat",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                IconButton(
                    onClick = onStop,
                    modifier = Modifier.testTag("mini_audio_stop_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Sesi kapat",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskEditorSheet(
    editingTask: StudyTask? = null,
    defaultDateKey: String = StudyDateUtils.todayKey(),
    onDismiss: () -> Unit,
    onSave: (title: String, subject: String, targetPomodoros: Int, priority: TaskPriority, dueDateKey: String?) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember(editingTask) { mutableStateOf(editingTask?.title ?: "") }
    var subject by remember(editingTask) { mutableStateOf(editingTask?.subject ?: "") }
    var targetPomodoros by remember(editingTask) { mutableIntStateOf((editingTask?.targetPomodoros ?: 2L).toInt()) }
    var priority by remember(editingTask) { mutableStateOf(editingTask?.priorityEnum ?: TaskPriority.MEDIUM) }
    var includeToday by remember(editingTask) { mutableStateOf(editingTask?.dueDateKey != null || editingTask == null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = if (editingTask == null) "Yeni Görev Ekle" else "Görevi Düzenle",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            OutlinedTextField(
                value = title,
                onValueChange = { if (it.length <= 120) title = it },
                label = { Text("Görev başlığı") },
                placeholder = { Text("Örn: Türev soru çözümü") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("task_title_input")
            )

            OutlinedTextField(
                value = subject,
                onValueChange = { subject = it.take(40) },
                label = { Text("Ders / Kategori") },
                placeholder = { Text("Ders adını yaz...") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("task_subject_input")
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Öncelik", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TaskPriority.entries.forEach { p ->
                        FilterChip(
                            selected = priority == p,
                            onClick = { priority = p },
                            label = { Text(p.labelTr) }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Hedef Pomodoro", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "Tahmini odak turu sayısı",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = { targetPomodoros = (targetPomodoros - 1).coerceAtLeast(1) },
                        modifier = Modifier.testTag("task_pomo_dec")
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Azalt")
                    }
                    Text(
                        text = "$targetPomodoros",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                    IconButton(
                        onClick = { targetPomodoros = (targetPomodoros + 1).coerceAtMost(20) },
                        modifier = Modifier.testTag("task_pomo_inc")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Artır")
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Tarih ata", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = StudyDateUtils.readableDate(editingTask?.dueDateKey ?: defaultDateKey),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = includeToday,
                    onCheckedChange = { includeToday = it }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Text("İptal")
                }
                Button(
                    onClick = {
                        val due = if (includeToday) (editingTask?.dueDateKey ?: defaultDateKey) else null
                        onSave(title.trim(), subject, targetPomodoros, priority, due)
                    },
                    enabled = title.isNotBlank(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("save_task_button")
                ) {
                    Text(if (editingTask == null) "Ekle" else "Kaydet")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManualSessionSheet(
    dateKey: String,
    editingSession: StudySession? = null,
    onDismiss: () -> Unit,
    onSave: (subject: String, durationMinutes: Int, hourOfDay: Int, note: String?) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var subject by remember(editingSession) { mutableStateOf(editingSession?.subject ?: "") }
    var duration by remember(editingSession) { mutableIntStateOf((editingSession?.durationMinutes ?: 30L).toInt()) }
    var note by remember(editingSession) { mutableStateOf(editingSession?.note ?: "") }
    val currentHour = remember { StudyDateUtils.todayCalendar().get(Calendar.HOUR_OF_DAY) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column {
                Text(
                    text = if (editingSession == null) "Çalışma Kaydı Ekle" else "Kaydı Düzenle",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = StudyDateUtils.readableDate(editingSession?.dateKey ?: dateKey),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            OutlinedTextField(
                value = subject,
                onValueChange = { subject = it.take(40) },
                label = { Text("Çalışılan ders") },
                placeholder = { Text("Ders adını yaz...") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("session_subject_input")
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Süre", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = StudyDateUtils.formatDuration(duration),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = duration.toFloat(),
                    onValueChange = { duration = ((it / 5f).toInt() * 5).coerceIn(5, 180) },
                    valueRange = 5f..180f,
                    modifier = Modifier.testTag("session_duration_slider")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(25, 45, 60, 90).forEach { preset ->
                        FilterChip(
                            selected = duration == preset,
                            onClick = { duration = preset },
                            label = { Text("${preset} dk") }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { if (it.length <= 240) note = it },
                label = { Text("Kısa not (isteğe bağlı)") },
                placeholder = { Text("Hangi konuyu çalıştın?") },
                maxLines = 3,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("session_note_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Text("İptal")
                }
                Button(
                    onClick = {
                        onSave(
                            subject.trim().ifEmpty { "Genel" },
                            duration,
                            editingSession?.hourOfDay?.toInt() ?: currentHour,
                            note.trim().ifEmpty { null }
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("save_session_button")
                ) {
                    Text("Kaydet")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    userEmail: String?,
    userName: String?,
    settings: UserSettings,
    notificationPrefs: NotificationPrefs,
    selectedTheme: OdakThemePreset,
    selectedLanguage: AppLanguage,
    onSelectTheme: (OdakThemePreset) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onNotificationPrefsChange: (NotificationPrefs) -> Unit,
    onTestNotification: () -> Unit,
    onDismiss: () -> Unit,
    onSave: (focus: Int, shortBreak: Int, longBreak: Int, dailyGoal: Int, darkMode: Boolean) -> Unit,
    onSignOut: () -> Unit
) {
    val s = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var focusMins by remember(settings) { mutableIntStateOf(settings.focusMinutes.toInt()) }
    var shortMins by remember(settings) { mutableIntStateOf(settings.shortBreakMinutes.toInt()) }
    var longMins by remember(settings) { mutableIntStateOf(settings.longBreakMinutes.toInt()) }
    var goalMins by remember(settings) { mutableIntStateOf(settings.dailyGoalMinutes.toInt()) }
    var darkMode by remember(settings) { mutableStateOf(settings.darkMode) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(s.settingsTitle, style = MaterialTheme.typography.headlineMedium)

            // Account card
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (userName ?: userEmail ?: "O").first().uppercase(),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = userName ?: "Odak Kullanıcısı",
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!userEmail.isNullOrBlank()) {
                            Text(
                                text = userEmail,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            Text(
                text = if (s.language == AppLanguage.TR) "Odak & Mola Süreleri" else "Focus & Break Times",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            val minUnit = if (s.language == AppLanguage.TR) "dk" else "min"
            SettingStepperRow(
                title = s.settingsFocusDur,
                value = focusMins,
                minVal = 5,
                maxVal = 120,
                unit = minUnit,
                onValueChange = { focusMins = it },
                onDecrement = { focusMins = (focusMins - 5).coerceAtLeast(5) },
                onIncrement = { focusMins = (focusMins + 5).coerceAtMost(120) }
            )
            SettingStepperRow(
                title = s.settingsShortBreak,
                value = shortMins,
                minVal = 1,
                maxVal = 30,
                unit = minUnit,
                onValueChange = { shortMins = it },
                onDecrement = { shortMins = (shortMins - 1).coerceAtLeast(1) },
                onIncrement = { shortMins = (shortMins + 1).coerceAtMost(30) }
            )
            SettingStepperRow(
                title = s.settingsLongBreak,
                value = longMins,
                minVal = 5,
                maxVal = 60,
                unit = minUnit,
                onValueChange = { longMins = it },
                onDecrement = { longMins = (longMins - 5).coerceAtLeast(5) },
                onIncrement = { longMins = (longMins + 5).coerceAtMost(60) }
            )
            SettingStepperRow(
                title = s.settingsDailyGoal,
                value = goalMins,
                minVal = 15,
                maxVal = 720,
                unit = minUnit,
                onValueChange = { goalMins = it },
                onDecrement = { goalMins = (goalMins - 15).coerceAtLeast(15) },
                onIncrement = { goalMins = (goalMins + 15).coerceAtMost(720) }
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            NotificationSettingsSection(
                prefs = notificationPrefs,
                onPrefsChange = onNotificationPrefsChange,
                onTestNotification = onTestNotification
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            Text(
                text = if (s.language == AppLanguage.TR) "Görünüm & Dil" else "Appearance & Language",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column {
                        Text(s.settingsDarkMode, style = MaterialTheme.typography.titleSmall)
                        Text(
                            s.settingsDarkModeSub,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(
                    checked = darkMode,
                    onCheckedChange = { darkMode = it },
                    modifier = Modifier.testTag("dark_mode_switch")
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(s.settingsLanguageLabel, style = MaterialTheme.typography.titleSmall)
                }
                LanguageSelectorRow(
                    selectedLanguage = selectedLanguage,
                    onSelectLanguage = onSelectLanguage
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(s.settingsThemeLabel, style = MaterialTheme.typography.titleSmall)
                }
                ThemePresetGrid(
                    selectedTheme = selectedTheme,
                    onSelectTheme = onSelectTheme
                )
            }

            Button(
                onClick = { onSave(focusMins, shortMins, longMins, goalMins, darkMode) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_settings_button")
            ) {
                Text(s.settingsSave)
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            OutlinedButton(
                onClick = onSignOut,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(s.settingsSignOut)
            }
        }
    }
}

@Composable
private fun SettingStepperRow(
    title: String,
    value: Int,
    minVal: Int,
    maxVal: Int,
    unit: String,
    onValueChange: (Int) -> Unit,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    var text by remember(value) { mutableStateOf(value.toString()) }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = "$minVal–$maxVal $unit",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onDecrement) {
                Icon(Icons.Rounded.Remove, contentDescription = "$title azalt")
            }
            OutlinedTextField(
                value = text,
                onValueChange = { raw ->
                    val digits = raw.filter { it.isDigit() }.take(3)
                    text = digits
                    val parsed = digits.toIntOrNull()
                    if (parsed != null && parsed in minVal..maxVal) {
                        onValueChange(parsed)
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = MaterialTheme.typography.titleSmall.copy(
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.primary
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.width(68.dp)
            )
            IconButton(onClick = onIncrement) {
                Icon(Icons.Rounded.Add, contentDescription = "$title artır")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimerDurationSheet(
    settings: UserSettings,
    onDismiss: () -> Unit,
    onSave: (focus: Int, shortBreak: Int, longBreak: Int, dailyGoal: Int) -> Unit
) {
    val s = LocalAppStrings.current
    val isTr = s.language == AppLanguage.TR
    val minUnit = if (isTr) "dk" else "min"
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var focusText by remember(settings) { mutableStateOf(settings.focusMinutes.toString()) }
    var shortText by remember(settings) { mutableStateOf(settings.shortBreakMinutes.toString()) }
    var longText by remember(settings) { mutableStateOf(settings.longBreakMinutes.toString()) }
    var goalText by remember(settings) { mutableStateOf(settings.dailyGoalMinutes.toString()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column {
                Text(s.editDurationsTitle, style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = s.editDurationsSub,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            ManualDurationField(
                label = "${s.settingsFocusDur} (5–120 $minUnit)",
                valueText = focusText,
                presets = listOf(15, 25, 45, 50, 60),
                unit = minUnit,
                testTag = "manual_focus_input",
                onValueChange = { focusText = it }
            )

            ManualDurationField(
                label = "${s.settingsShortBreak} (1–30 $minUnit)",
                valueText = shortText,
                presets = listOf(3, 5, 10, 15),
                unit = minUnit,
                testTag = "manual_short_break_input",
                onValueChange = { shortText = it }
            )

            ManualDurationField(
                label = "${s.settingsLongBreak} (5–60 $minUnit)",
                valueText = longText,
                presets = listOf(10, 15, 20, 30),
                unit = minUnit,
                testTag = "manual_long_break_input",
                onValueChange = { longText = it }
            )

            ManualDurationField(
                label = "${s.settingsDailyGoal} (15–720 $minUnit)",
                valueText = goalText,
                presets = listOf(60, 120, 180, 240),
                unit = minUnit,
                testTag = "manual_daily_goal_input",
                onValueChange = { goalText = it }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Text(if (isTr) "Vazgeç" else "Cancel")
                }
                Button(
                    onClick = {
                        val f = (focusText.toIntOrNull() ?: settings.focusMinutes.toInt()).coerceIn(5, 120)
                        val sb = (shortText.toIntOrNull() ?: settings.shortBreakMinutes.toInt()).coerceIn(1, 30)
                        val lb = (longText.toIntOrNull() ?: settings.longBreakMinutes.toInt()).coerceIn(5, 60)
                        val g = (goalText.toIntOrNull() ?: settings.dailyGoalMinutes.toInt()).coerceIn(15, 720)
                        onSave(f, sb, lb, g)
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(2f)
                        .height(50.dp)
                        .testTag("save_manual_durations_button")
                ) {
                    Text(s.settingsSave)
                }
            }
        }
    }
}

@Composable
private fun ManualDurationField(
    label: String,
    valueText: String,
    presets: List<Int>,
    unit: String,
    testTag: String,
    onValueChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        OutlinedTextField(
            value = valueText,
            onValueChange = { raw -> onValueChange(raw.filter { it.isDigit() }.take(3)) },
            label = { Text(label) },
            suffix = { Text(unit) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag)
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            presets.forEach { preset ->
                FilterChip(
                    selected = valueText.toIntOrNull() == preset,
                    onClick = { onValueChange(preset.toString()) },
                    label = { Text("$preset $unit") }
                )
            }
        }
    }
}

@Composable
fun ThemePresetGrid(
    selectedTheme: OdakThemePreset,
    onSelectTheme: (OdakThemePreset) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OdakThemePreset.entries.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { preset ->
                    val active = selectedTheme == preset
                    Surface(
                        color = if (active) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(
                            width = if (active) 2.dp else 1.dp,
                            color = if (active) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                        ),
                        onClick = { onSelectTheme(preset) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("theme_option_${preset.name.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(preset.previewPrimary)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(preset.previewSecondary)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(preset.previewBackground)
                                    )
                                }
                                if (active) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Seçili tema",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Text(
                                text = "${preset.emoji} ${preset.labelTr}",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (active) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = preset.descriptionTr,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f)
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LanguageSelectorRow(
    selectedLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AppLanguage.entries.forEach { lang ->
            val active = selectedLanguage == lang
            FilterChip(
                selected = active,
                onClick = { onSelectLanguage(lang) },
                label = {
                    Text(
                        text = "${lang.flag} ${lang.label}",
                        style = MaterialTheme.typography.titleSmall
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("lang_${lang.code}")
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemePickerSheet(
    selectedTheme: OdakThemePreset,
    selectedLanguage: AppLanguage,
    darkMode: Boolean,
    onSelectTheme: (OdakThemePreset) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column {
                Text(s.themePickerTitle, style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = s.themePickerSub,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(s.settingsLanguageLabel, style = MaterialTheme.typography.titleSmall)
                }
                LanguageSelectorRow(
                    selectedLanguage = selectedLanguage,
                    onSelectLanguage = onSelectLanguage
                )
            }
            ThemePresetGrid(
                selectedTheme = selectedTheme,
                onSelectTheme = onSelectTheme
            )
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(s.darkModeShort, style = MaterialTheme.typography.titleSmall)
                    }
                    Switch(
                        checked = darkMode,
                        onCheckedChange = onToggleDarkMode,
                        modifier = Modifier.testTag("quick_dark_mode_switch")
                    )
                }
            }
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(s.btnDone)
            }
        }
    }
}
