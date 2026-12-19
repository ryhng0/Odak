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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AnalyticsCalculator
import com.example.model.StudyDateUtils
import com.example.model.StudySession
import com.example.model.UiState
import com.example.model.UserSettings
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.HeatLevel0Dark
import com.example.ui.theme.HeatLevel0Light
import com.example.ui.theme.HeatLevel1Dark
import com.example.ui.theme.HeatLevel1Light
import com.example.ui.theme.HeatLevel2Dark
import com.example.ui.theme.HeatLevel2Light
import com.example.ui.theme.HeatLevel3Dark
import com.example.ui.theme.HeatLevel3Light
import com.example.ui.theme.HeatLevel4Dark
import com.example.ui.theme.HeatLevel4Light
import java.util.Calendar
import kotlin.math.roundToInt

@Composable
fun CalendarScreen(
    sessionsState: UiState<List<StudySession>>,
    settings: UserSettings,
    onAddManualSession: (dateKey: String) -> Unit,
    onEditSession: (StudySession) -> Unit,
    onDeleteSession: (StudySession) -> Unit,
    onOpenStats: () -> Unit
) {
    val today = remember { StudyDateUtils.todayCalendar() }
    val todayKey = remember { StudyDateUtils.dateKey(today) }

    var displayYear by remember { mutableIntStateOf(today.get(Calendar.YEAR)) }
    var displayMonth by remember { mutableIntStateOf(today.get(Calendar.MONTH)) }
    var selectedDateKey by remember { mutableStateOf(todayKey) }

    when (sessionsState) {
        is UiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        is UiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                EmptyStateCard(
                    icon = Icons.Rounded.CalendarMonth,
                    title = "Takvim yüklenemedi",
                    subtitle = sessionsState.message
                )
            }
        }

        is UiState.Success -> {
            val allSessions = sessionsState.data
            val focusSessions = remember(allSessions) { AnalyticsCalculator.focusSessions(allSessions) }
            val minutesByDate = remember(focusSessions) {
                focusSessions.groupBy { it.dateKey }
                    .mapValues { e -> e.value.sumOf { it.durationMinutes.toInt() } }
            }
            val dayComparison = remember(allSessions, selectedDateKey) {
                AnalyticsCalculator.compareDay(allSessions, selectedDateKey)
            }
            val weekComparison = remember(allSessions, selectedDateKey) {
                AnalyticsCalculator.compareWeek(allSessions, StudyDateUtils.parseDateKey(selectedDateKey))
            }
            val monthComparison = remember(allSessions, displayYear, displayMonth) {
                AnalyticsCalculator.compareMonth(allSessions, displayYear, displayMonth)
            }
            val selectedDaySessions = remember(focusSessions, selectedDateKey) {
                focusSessions.filter { it.dateKey == selectedDateKey }
            }

            val goalMinutes = settings.dailyGoalMinutes.toInt().coerceAtLeast(15)
            val isDark = settings.darkMode

            Box(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 600.dp)
                        .align(Alignment.TopCenter),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 100.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Comparison Strip: Gün / Hafta / Ay
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ComparisonMiniCard(
                                title = "Gün",
                                currentMinutes = dayComparison.first,
                                previousMinutes = dayComparison.second,
                                comparisonHint = "önceki güne göre",
                                modifier = Modifier.weight(1f)
                            )
                            ComparisonMiniCard(
                                title = "Hafta",
                                currentMinutes = weekComparison.first,
                                previousMinutes = weekComparison.second,
                                comparisonHint = "geçen haftaya göre",
                                modifier = Modifier.weight(1f)
                            )
                            ComparisonMiniCard(
                                title = "Ay",
                                currentMinutes = monthComparison.first,
                                previousMinutes = monthComparison.second,
                                comparisonHint = "geçen aya göre",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Monthly Heatmap Calendar Card
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = RoundedCornerShape(24.dp),
                            tonalElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    IconButton(
                                        onClick = {
                                            if (displayMonth == 0) {
                                                displayMonth = 11
                                                displayYear -= 1
                                            } else {
                                                displayMonth -= 1
                                            }
                                        },
                                        modifier = Modifier.testTag("calendar_prev_month")
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Önceki ay")
                                    }
                                    Text(
                                        text = StudyDateUtils.fullMonthTitle(displayYear, displayMonth),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    IconButton(
                                        onClick = {
                                            if (displayMonth == 11) {
                                                displayMonth = 0
                                                displayYear += 1
                                            } else {
                                                displayMonth += 1
                                            }
                                        },
                                        modifier = Modifier.testTag("calendar_next_month")
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Sonraki ay")
                                    }
                                }

                                Spacer(Modifier.height(8.dp))

                                // Weekday headers (Mon..Sun)
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    listOf("Pt", "Sa", "Ça", "Pe", "Cu", "Ct", "Pz").forEach { d ->
                                        Text(
                                            text = d,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }

                                Spacer(Modifier.height(8.dp))

                                val totalDays = StudyDateUtils.daysInMonth(displayYear, displayMonth)
                                val leadingEmpty = StudyDateUtils.firstDayOfMonthOffsetMonday(displayYear, displayMonth)
                                val totalCells = ((leadingEmpty + totalDays + 6) / 7) * 7

                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    for (weekRow in 0 until (totalCells / 7)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            for (col in 0 until 7) {
                                                val cellIndex = weekRow * 7 + col
                                                val dayNum = cellIndex - leadingEmpty + 1
                                                if (dayNum < 1 || dayNum > totalDays) {
                                                    Spacer(modifier = Modifier.weight(1f))
                                                } else {
                                                    val cellCal = StudyDateUtils.calendarOf(displayYear, displayMonth, dayNum)
                                                    val cellKey = StudyDateUtils.dateKey(cellCal)
                                                    val mins = minutesByDate[cellKey] ?: 0
                                                    val level = heatmapLevel(mins, goalMinutes)
                                                    val bgColor = heatmapColor(level, isDark)
                                                    val isSelected = cellKey == selectedDateKey
                                                    val isToday = cellKey == todayKey

                                                    Box(
                                                        contentAlignment = Alignment.Center,
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .aspectRatio(1f)
                                                            .minimumInteractiveComponentSize()
                                                            .clip(RoundedCornerShape(12.dp))
                                                            .background(bgColor)
                                                            .then(
                                                                if (isSelected) Modifier.border(
                                                                    width = 2.dp,
                                                                    color = MaterialTheme.colorScheme.secondary,
                                                                    shape = RoundedCornerShape(12.dp)
                                                                ) else if (isToday) Modifier.border(
                                                                    width = 1.5.dp,
                                                                    color = MaterialTheme.colorScheme.primary,
                                                                    shape = RoundedCornerShape(12.dp)
                                                                ) else Modifier
                                                            )
                                                            .clickable { selectedDateKey = cellKey }
                                                    ) {
                                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                            Text(
                                                                text = "$dayNum",
                                                                style = MaterialTheme.typography.labelMedium,
                                                                fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                                                                color = if (level >= 3) Color.White
                                                                else MaterialTheme.colorScheme.onSurface
                                                            )
                                                            if (mins > 0) {
                                                                Text(
                                                                    text = StudyDateUtils.formatDurationShort(mins),
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    color = if (level >= 3) Color.White.copy(alpha = 0.88f)
                                                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                                                    maxLines = 1
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(Modifier.height(12.dp))

                                // Heatmap legend + Stats shortcut
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text("Az", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        for (lvl in 0..4) {
                                            Box(
                                                modifier = Modifier
                                                    .size(12.dp)
                                                    .clip(RoundedCornerShape(3.dp))
                                                    .background(heatmapColor(lvl, isDark))
                                            )
                                        }
                                        Text("Çok", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    TextButton(
                                        onClick = onOpenStats,
                                        modifier = Modifier.testTag("calendar_open_stats_button")
                                    ) {
                                        Text("Detaylı Grafikler")
                                    }
                                }
                            }
                        }
                    }

                    // Selected day header + manual add button
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = StudyDateUtils.readableDate(selectedDateKey),
                                    style = MaterialTheme.typography.titleLarge
                                )
                                val total = minutesByDate[selectedDateKey] ?: 0
                                Text(
                                    text = "Toplam: ${StudyDateUtils.formatDuration(total)} • ${selectedDaySessions.size} seans",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(
                                onClick = { onAddManualSession(selectedDateKey) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("calendar_add_session_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Ekle")
                            }
                        }
                    }

                    if (selectedDaySessions.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.Schedule,
                                title = "Bu günde kayıt yok",
                                subtitle = "Pomodoro sayacıyla çalışabilir ya da yukarıdaki Ekle butonuyla geçmiş çalışmanı işleyebilirsin."
                            )
                        }
                    } else {
                        items(selectedDaySessions, key = { it.id }) { session ->
                            SessionLogCard(
                                session = session,
                                onEdit = { onEditSession(session) },
                                onDelete = { onDeleteSession(session) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ComparisonMiniCard(
    title: String,
    currentMinutes: Int,
    previousMinutes: Int,
    comparisonHint: String,
    modifier: Modifier = Modifier
) {
    val diff = currentMinutes - previousMinutes
    val pct = when {
        previousMinutes == 0 && currentMinutes > 0 -> 100
        previousMinutes == 0 -> 0
        else -> ((diff.toFloat() / previousMinutes.toFloat()) * 100f).roundToInt()
    }
    val positive = diff >= 0
    val badgeColor = if (diff == 0) MaterialTheme.colorScheme.onSurfaceVariant
    else if (positive) MaterialTheme.colorScheme.primary
    else MaterialTheme.colorScheme.secondary

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(18.dp),
        tonalElevation = 1.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = StudyDateUtils.formatDuration(currentMinutes),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (diff != 0) {
                    Icon(
                        imageVector = if (positive) Icons.Rounded.TrendingUp else Icons.Rounded.TrendingDown,
                        contentDescription = comparisonHint,
                        tint = badgeColor,
                        modifier = Modifier.size(13.dp)
                    )
                }
                Text(
                    text = if (diff == 0) "Aynı" else "${if (pct > 0) "+" else ""}%$pct",
                    style = MaterialTheme.typography.labelSmall,
                    color = badgeColor,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
            Text(
                text = "Önce: ${StudyDateUtils.formatDuration(previousMinutes)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SessionLogCard(
    session: StudySession,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(18.dp),
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${session.durationMinutes}d",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = session.subject,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                val desc = listOfNotNull(
                    session.taskTitle,
                    session.note,
                    "%02d:00".format(session.hourOfDay.toInt().coerceIn(0, 23))
                ).joinToString(" • ")
                Text(
                    text = desc,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onEdit) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "Kaydı düzenle",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Kaydı sil",
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.85f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

private fun heatmapLevel(minutes: Int, goal: Int): Int {
    if (minutes <= 0) return 0
    val ratio = minutes.toFloat() / goal.toFloat()
    return when {
        ratio < 0.30f -> 1
        ratio < 0.65f -> 2
        ratio < 1.00f -> 3
        else -> 4
    }
}

private fun heatmapColor(level: Int, dark: Boolean): Color = if (dark) {
    when (level) {
        0 -> HeatLevel0Dark
        1 -> HeatLevel1Dark
        2 -> HeatLevel2Dark
        3 -> HeatLevel3Dark
        else -> HeatLevel4Dark
    }
} else {
    when (level) {
        0 -> HeatLevel0Light
        1 -> HeatLevel1Light
        2 -> HeatLevel2Light
        3 -> HeatLevel3Light
        else -> HeatLevel4Light
    }
}
