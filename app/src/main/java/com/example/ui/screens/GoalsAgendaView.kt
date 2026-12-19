package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.StudyDateUtils
import com.example.model.StudyGoal
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import java.util.Calendar
import java.util.Locale

@Composable
fun GoalsAgendaView(
    goals: List<StudyGoal>,
    onAddPlanForDate: (String?) -> Unit,
    onEditGoal: (StudyGoal) -> Unit,
    onToggleComplete: (StudyGoal) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val isTr = s.language == AppLanguage.TR
    val todayCal = remember { StudyDateUtils.todayCalendar() }
    val todayKey = remember { StudyDateUtils.todayKey() }
    val tomorrowKey = remember(todayKey) { StudyDateUtils.shiftDays(todayKey, 1) }
    val weekEndKey = remember(todayKey) { StudyDateUtils.shiftDays(todayKey, 7) }

    var displayYear by remember { mutableIntStateOf(todayCal.get(Calendar.YEAR)) }
    var displayMonth by remember { mutableIntStateOf(todayCal.get(Calendar.MONTH)) }
    var selectedDateKey by remember { mutableStateOf(todayKey) }

    val goalsByDate = remember(goals) {
        goals.filter { !it.dueDateKey.isNullOrBlank() }
            .groupBy { it.dueDateKey!! }
    }
    val selectedDayGoals = remember(goalsByDate, selectedDateKey) {
        (goalsByDate[selectedDateKey] ?: emptyList()).sortedBy { it.completed }
    }

    val overdueGoals = remember(goals, todayKey) {
        goals.filter { !it.completed && !it.dueDateKey.isNullOrBlank() && it.dueDateKey < todayKey }
            .sortedBy { it.dueDateKey }
    }
    val todayGoals = remember(goalsByDate, todayKey) {
        (goalsByDate[todayKey] ?: emptyList()).sortedBy { it.completed }
    }
    val tomorrowGoals = remember(goalsByDate, tomorrowKey) {
        (goalsByDate[tomorrowKey] ?: emptyList()).sortedBy { it.completed }
    }
    val nextWeekGoals = remember(goals, tomorrowKey, weekEndKey) {
        goals.filter {
            val d = it.dueDateKey
            !d.isNullOrBlank() && d > tomorrowKey && d <= weekEndKey
        }.sortedWith(compareBy<StudyGoal> { it.dueDateKey }.thenBy { it.completed })
    }
    val futureGoals = remember(goals, weekEndKey) {
        goals.filter {
            val d = it.dueDateKey
            !d.isNullOrBlank() && d > weekEndKey
        }.sortedWith(compareBy<StudyGoal> { it.dueDateKey }.thenBy { it.completed })
    }
    val unscheduledGoals = remember(goals) {
        goals.filter { it.dueDateKey.isNullOrBlank() }.sortedBy { it.completed }
    }

    val daysInMonth = remember(displayYear, displayMonth) {
        StudyDateUtils.daysInMonth(displayYear, displayMonth)
    }
    val leadingBlanks = remember(displayYear, displayMonth) {
        StudyDateUtils.firstDayOfMonthOffsetMonday(displayYear, displayMonth)
    }
    val weekdays = remember(isTr) {
        if (isTr) listOf("Pt", "Sa", "Ça", "Pe", "Cu", "Ct", "Pz")
        else listOf("Mo", "Tu", "We", "Th", "Fr", "Sa", "Su")
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 620.dp),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Monthly Planning Calendar Card
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(24.dp),
                tonalElevation = 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("agenda_calendar_card")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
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
                            modifier = Modifier.testTag("agenda_prev_month")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = if (isTr) "Önceki ay" else "Previous month"
                            )
                        }
                        Text(
                            text = StudyDateUtils.fullMonthTitle(displayYear, displayMonth),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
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
                            modifier = Modifier.testTag("agenda_next_month")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = if (isTr) "Sonraki ay" else "Next month"
                            )
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth()) {
                        weekdays.forEach { d ->
                            Text(
                                text = d,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    val totalCells = leadingBlanks + daysInMonth
                    val rows = (totalCells + 6) / 7
                    for (r in 0 until rows) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            for (c in 0 until 7) {
                                val cellIndex = r * 7 + c
                                val dayNum = cellIndex - leadingBlanks + 1
                                if (dayNum !in 1..daysInMonth) {
                                    Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                                } else {
                                    val key = String.format(Locale.US, "%04d-%02d-%02d", displayYear, displayMonth + 1, dayNum)
                                    val isSelected = key == selectedDateKey
                                    val isToday = key == todayKey
                                    val dayList = goalsByDate[key]
                                    val hasOpen = dayList?.any { !it.completed } == true
                                    val hasAny = !dayList.isNullOrEmpty()

                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .padding(2.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    isSelected -> MaterialTheme.colorScheme.primary
                                                    isToday -> MaterialTheme.colorScheme.primaryContainer
                                                    else -> MaterialTheme.colorScheme.surfaceContainerLow
                                                }
                                            )
                                            .clickable { selectedDateKey = key }
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = "$dayNum",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Normal,
                                                color = when {
                                                    isSelected -> MaterialTheme.colorScheme.onPrimary
                                                    isToday -> MaterialTheme.colorScheme.onPrimaryContainer
                                                    else -> MaterialTheme.colorScheme.onSurface
                                                }
                                            )
                                            if (hasAny) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(5.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            when {
                                                                isSelected -> MaterialTheme.colorScheme.onPrimary
                                                                hasOpen -> MaterialTheme.colorScheme.primary
                                                                else -> MaterialTheme.colorScheme.secondary
                                                            }
                                                        )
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
        }

        // Selected Day Agenda Detail Card
        item {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.agendaPlanForDay,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = StudyDateUtils.readableDate(selectedDateKey),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        FilledTonalButton(
                            onClick = { onAddPlanForDate(selectedDateKey) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("agenda_add_selected_day_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isTr) "Plan Ekle" else "Add")
                        }
                    }

                    if (selectedDayGoals.isEmpty()) {
                        Text(
                            text = s.agendaEmptyDay,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        selectedDayGoals.forEach { goal ->
                            AgendaItemRow(
                                goal = goal,
                                showDateBadge = false,
                                onToggleComplete = { onToggleComplete(goal) },
                                onEdit = { onEditGoal(goal) }
                            )
                        }
                    }
                }
            }
        }

        // Grouped Future Planning Timeline
        if (overdueGoals.isNotEmpty()) {
            item {
                AgendaSectionHeader(title = s.agendaOverdue, count = overdueGoals.size, isAlert = true)
            }
            items(overdueGoals, key = { "ov_${it.id}" }) { goal ->
                AgendaItemRow(
                    goal = goal,
                    showDateBadge = true,
                    onToggleComplete = { onToggleComplete(goal) },
                    onEdit = { onEditGoal(goal) }
                )
            }
        }

        if (todayGoals.isNotEmpty()) {
            item {
                AgendaSectionHeader(title = s.agendaToday, count = todayGoals.size)
            }
            items(todayGoals, key = { "td_${it.id}" }) { goal ->
                AgendaItemRow(
                    goal = goal,
                    showDateBadge = false,
                    onToggleComplete = { onToggleComplete(goal) },
                    onEdit = { onEditGoal(goal) }
                )
            }
        }

        if (tomorrowGoals.isNotEmpty()) {
            item {
                AgendaSectionHeader(title = s.agendaTomorrow, count = tomorrowGoals.size)
            }
            items(tomorrowGoals, key = { "tm_${it.id}" }) { goal ->
                AgendaItemRow(
                    goal = goal,
                    showDateBadge = false,
                    onToggleComplete = { onToggleComplete(goal) },
                    onEdit = { onEditGoal(goal) }
                )
            }
        }

        if (nextWeekGoals.isNotEmpty()) {
            item {
                AgendaSectionHeader(title = s.agendaNextWeek, count = nextWeekGoals.size)
            }
            items(nextWeekGoals, key = { "nw_${it.id}" }) { goal ->
                AgendaItemRow(
                    goal = goal,
                    showDateBadge = true,
                    onToggleComplete = { onToggleComplete(goal) },
                    onEdit = { onEditGoal(goal) }
                )
            }
        }

        if (futureGoals.isNotEmpty()) {
            item {
                AgendaSectionHeader(title = s.agendaFuturePlans, count = futureGoals.size)
            }
            items(futureGoals, key = { "ft_${it.id}" }) { goal ->
                AgendaItemRow(
                    goal = goal,
                    showDateBadge = true,
                    onToggleComplete = { onToggleComplete(goal) },
                    onEdit = { onEditGoal(goal) }
                )
            }
        }

        if (unscheduledGoals.isNotEmpty()) {
            item {
                AgendaSectionHeader(title = s.agendaUnscheduled, count = unscheduledGoals.size)
            }
            items(unscheduledGoals, key = { "un_${it.id}" }) { goal ->
                AgendaItemRow(
                    goal = goal,
                    showDateBadge = false,
                    onToggleComplete = { onToggleComplete(goal) },
                    onEdit = { onEditGoal(goal) }
                )
            }
        }

        if (goals.isEmpty()) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EventAvailable,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = s.agendaEmptyDay,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = { onAddPlanForDate(selectedDateKey) },
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(s.agendaAddPlan)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AgendaSectionHeader(
    title: String,
    count: Int,
    isAlert: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = if (isAlert) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "$count",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun AgendaItemRow(
    goal: StudyGoal,
    showDateBadge: Boolean,
    onToggleComplete: () -> Unit,
    onEdit: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        onClick = onEdit,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onToggleComplete) {
                Icon(
                    imageVector = if (goal.completed) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = goal.title,
                    tint = if (goal.completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = goal.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        textDecoration = if (goal.completed) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${goal.categoryEnum.emoji} ${goal.currentValue}/${goal.targetValue} ${goal.unit}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (showDateBadge && !goal.dueDateKey.isNullOrBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.padding(end = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = StudyDateUtils.readableDate(goal.dueDateKey),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }
    }
}
