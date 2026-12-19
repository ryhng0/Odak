package com.example.ui.components

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.notifications.NotificationPrefs
import com.example.notifications.OdakNotificationManager
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings

private enum class TimePickerTarget { AGENDA, JOURNAL, STREAK }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationSettingsSection(
    prefs: NotificationPrefs,
    onPrefsChange: (NotificationPrefs) -> Unit,
    onTestNotification: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val s = LocalAppStrings.current
    val isTr = s.language == AppLanguage.TR

    var permissionGranted by remember {
        mutableStateOf(OdakNotificationManager.hasPermission(context))
    }
    var pickerTarget by remember { mutableStateOf<TimePickerTarget?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        permissionGranted = granted
        if (granted) {
            onPrefsChange(prefs.copy(masterEnabled = true))
        }
    }

    val requestPermissionIfNeeded = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !permissionGranted) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.NotificationsActive,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = if (isTr) "Bildirimler & Hatırlatıcılar" else "Notifications & Reminders",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }

        // Permission banner on Android 13+ if denied
        if (!permissionGranted) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (isTr) "Hatırlatıcı alabilmek için bildirim izni gerekli."
                        else "Notification permission is needed for reminders.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = { requestPermissionIfNeeded() },
                        modifier = Modifier.testTag("grant_notif_permission_btn")
                    ) {
                        Text(if (isTr) "İzin Ver" else "Allow")
                    }
                }
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Master toggle
                ReminderToggleRow(
                    icon = Icons.Rounded.NotificationsActive,
                    title = if (isTr) "Tüm hatırlatıcılar" else "All reminders",
                    subtitle = if (isTr) "Ajanda, günlük, seri ve zamanlayıcı uyarıları"
                    else "Agenda, journal, streak, and timer alerts",
                    checked = prefs.masterEnabled,
                    onCheckedChange = { enabled ->
                        if (enabled && !permissionGranted) {
                            requestPermissionIfNeeded()
                        }
                        onPrefsChange(prefs.copy(masterEnabled = enabled))
                    },
                    testTag = "notif_master_switch"
                )

                AnimatedVisibility(visible = prefs.masterEnabled) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                            modifier = Modifier.padding(vertical = 4.dp)
                        )

                        // Agenda daily reminder + time
                        ReminderToggleRow(
                            icon = Icons.Rounded.CalendarMonth,
                            title = if (isTr) "Ajanda & hedef hatırlatıcısı" else "Agenda & goal reminder",
                            subtitle = if (isTr) "Günlük planlanan hedeflerini özetler"
                            else "Summarizes your scheduled goals for today",
                            checked = prefs.agendaEnabled,
                            onCheckedChange = { onPrefsChange(prefs.copy(agendaEnabled = it)) },
                            timeText = if (prefs.agendaEnabled) prefs.formattedAgendaTime() else null,
                            onTimeClick = { pickerTarget = TimePickerTarget.AGENDA },
                            testTag = "notif_agenda_switch"
                        )

                        // Day-before evening preview sub-toggle
                        AnimatedVisibility(visible = prefs.agendaEnabled) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 34.dp, top = 2.dp, bottom = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isTr) "1 gün önce akşam ön hatırlatma"
                                        else "Evening preview day before",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = if (isTr) "Yarınki ajanda planlarını 20:00'de bildirir"
                                        else "Notifies tomorrow's agenda at 20:00",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = prefs.agendaDayBeforeEnabled,
                                    onCheckedChange = {
                                        onPrefsChange(prefs.copy(agendaDayBeforeEnabled = it))
                                    },
                                    modifier = Modifier.testTag("notif_agenda_eve_switch")
                                )
                            }
                        }

                        // Journal reminder + time
                        ReminderToggleRow(
                            icon = Icons.Rounded.EditNote,
                            title = if (isTr) "Günlük hatırlatıcısı" else "Journal reminder",
                            subtitle = if (isTr) "Günü emojilerle değerlendirmeni hatırlatır"
                            else "Reminds you to log your mood & journal",
                            checked = prefs.journalEnabled,
                            onCheckedChange = { onPrefsChange(prefs.copy(journalEnabled = it)) },
                            timeText = if (prefs.journalEnabled) prefs.formattedJournalTime() else null,
                            onTimeClick = { pickerTarget = TimePickerTarget.JOURNAL },
                            testTag = "notif_journal_switch"
                        )

                        // Streak & daily study goal reminder + time
                        ReminderToggleRow(
                            icon = Icons.Rounded.LocalFireDepartment,
                            title = if (isTr) "Çalışma serisi & hedef uyarısı" else "Study streak & goal nudge",
                            subtitle = if (isTr) "Günlük odak hedefine ulaşmanı hatırlatır"
                            else "Gentle nudge toward your daily study goal",
                            checked = prefs.streakEnabled,
                            onCheckedChange = { onPrefsChange(prefs.copy(streakEnabled = it)) },
                            timeText = if (prefs.streakEnabled) prefs.formattedStreakTime() else null,
                            onTimeClick = { pickerTarget = TimePickerTarget.STREAK },
                            testTag = "notif_streak_switch"
                        )

                        // Timer end notifications
                        ReminderToggleRow(
                            icon = Icons.Rounded.Timer,
                            title = if (isTr) "Odak & mola bitiş bildirimi" else "Focus & break alerts",
                            subtitle = if (isTr) "Süre dolduğunda bildirim gönderir"
                            else "Alerts you when a timer round finishes",
                            checked = prefs.timerAlertsEnabled,
                            onCheckedChange = { onPrefsChange(prefs.copy(timerAlertsEnabled = it)) },
                            testTag = "notif_timer_switch"
                        )

                        // Vibration toggle
                        ReminderToggleRow(
                            icon = Icons.Rounded.Vibration,
                            title = if (isTr) "Titreşim geri bildirimi" else "Vibration feedback",
                            subtitle = if (isTr) "Zamanlayıcı bitişinde hafif titreşim"
                            else "Gentle vibration when timers complete",
                            checked = prefs.vibrationEnabled,
                            onCheckedChange = { onPrefsChange(prefs.copy(vibrationEnabled = it)) },
                            testTag = "notif_vibration_switch"
                        )

                        Spacer(Modifier.height(4.dp))

                        OutlinedButton(
                            onClick = {
                                if (!permissionGranted) {
                                    requestPermissionIfNeeded()
                                } else {
                                    onTestNotification()
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("send_test_notification_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isTr) "Test Bildirimi Gönder" else "Send Test Notification",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }

    // Time Picker Dialog
    val currentTarget = pickerTarget
    if (currentTarget != null) {
        val initHour = when (currentTarget) {
            TimePickerTarget.AGENDA -> prefs.agendaHour
            TimePickerTarget.JOURNAL -> prefs.journalHour
            TimePickerTarget.STREAK -> prefs.streakHour
        }
        val initMin = when (currentTarget) {
            TimePickerTarget.AGENDA -> prefs.agendaMinute
            TimePickerTarget.JOURNAL -> prefs.journalMinute
            TimePickerTarget.STREAK -> prefs.streakMinute
        }
        val dialogTitle = when (currentTarget) {
            TimePickerTarget.AGENDA -> if (isTr) "Ajanda hatırlatma saati" else "Agenda reminder time"
            TimePickerTarget.JOURNAL -> if (isTr) "Günlük hatırlatma saati" else "Journal reminder time"
            TimePickerTarget.STREAK -> if (isTr) "Seri uyarı saati" else "Streak reminder time"
        }
        val tpState = rememberTimePickerState(
            initialHour = initHour,
            initialMinute = initMin,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { pickerTarget = null },
            title = { Text(dialogTitle, style = MaterialTheme.typography.titleMedium) },
            text = { TimePicker(state = tpState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        val updated = when (currentTarget) {
                            TimePickerTarget.AGENDA -> prefs.copy(
                                agendaHour = tpState.hour,
                                agendaMinute = tpState.minute
                            )
                            TimePickerTarget.JOURNAL -> prefs.copy(
                                journalHour = tpState.hour,
                                journalMinute = tpState.minute
                            )
                            TimePickerTarget.STREAK -> prefs.copy(
                                streakHour = tpState.hour,
                                streakMinute = tpState.minute
                            )
                        }
                        onPrefsChange(updated)
                        pickerTarget = null
                    }
                ) {
                    Text(if (isTr) "Tamam" else "OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { pickerTarget = null }) {
                    Text(if (isTr) "İptal" else "Cancel")
                }
            }
        )
    }
}

@Composable
private fun ReminderToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    timeText: String? = null,
    onTimeClick: (() -> Unit)? = null,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (checked) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (timeText != null && onTimeClick != null) {
                    Spacer(Modifier.height(4.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(50.dp),
                        onClick = onTimeClick,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("${testTag}_time_chip")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = timeText,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
