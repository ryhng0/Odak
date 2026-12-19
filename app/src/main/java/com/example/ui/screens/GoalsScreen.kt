package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GoalPeriod
import com.example.model.StudyDateUtils
import com.example.model.StudyGoal
import com.example.model.UiState
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings

@Composable
fun GoalsScreen(
    goalsState: UiState<List<StudyGoal>>,
    onAddGoalClick: () -> Unit,
    onAddGoalWithDate: (String?) -> Unit,
    onEditGoal: (StudyGoal) -> Unit,
    onStepGoalProgress: (StudyGoal, Long) -> Unit,
    onToggleGoalCompleted: (StudyGoal) -> Unit,
    onDeleteGoal: (StudyGoal) -> Unit
) {
    val s = LocalAppStrings.current
    var selectedSection by remember { mutableIntStateOf(0) } // 0 = Goals, 1 = Agenda
    var periodFilter by remember { mutableStateOf<GoalPeriod?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Goals / Agenda Segmented Pill Toggle
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(50.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        Triple(0, s.goalsTabList, Icons.Rounded.Flag),
                        Triple(1, s.goalsTabAgenda, Icons.Rounded.EventNote)
                    ).forEach { (idx, label, icon) ->
                        val active = selectedSection == idx
                        Surface(
                            color = if (active) MaterialTheme.colorScheme.surfaceContainerLowest
                            else MaterialTheme.colorScheme.surfaceContainer,
                            shape = RoundedCornerShape(50.dp),
                            tonalElevation = if (active) 2.dp else 0.dp,
                            onClick = { selectedSection = idx },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("goals_tab_${if (idx == 0) "list" else "agenda"}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (active) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            when (goalsState) {
                is UiState.Loading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is UiState.Error -> {
                    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(goalsState.message, color = MaterialTheme.colorScheme.error)
                    }
                }
                is UiState.Success -> {
                    val allGoals = goalsState.data
                    if (selectedSection == 1) {
                        GoalsAgendaView(
                            goals = allGoals,
                            onAddPlanForDate = onAddGoalWithDate,
                            onEditGoal = onEditGoal,
                            onToggleComplete = onToggleGoalCompleted,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    } else {
                        val filtered = remember(allGoals, periodFilter) {
                            if (periodFilter == null) allGoals
                            else allGoals.filter { it.periodEnum == periodFilter }
                        }
                        val completedCount = allGoals.count { it.completed }
                        val overallRatio = if (allGoals.isEmpty()) 0f else completedCount.toFloat() / allGoals.size

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 620.dp)
                                .align(Alignment.CenterHorizontally),
                            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 96.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                    // Summary Banner
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = s.goalsProgressTitle,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                        )
                                        Text(
                                            text = if (allGoals.isEmpty()) s.goalsEmptyTitle
                                            else s.goalsCompletedSummary(completedCount, allGoals.size),
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                    Image(
                                        painter = painterResource(id = R.drawable.penguin_goals_sketch_1797684882954),
                                        contentDescription = s.goalsProgressTitle,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(60.dp)
                                            .clip(RoundedCornerShape(18.dp))
                                    )
                                }
                                if (allGoals.isNotEmpty()) {
                                    LinearProgressIndicator(
                                        progress = { overallRatio },
                                        color = MaterialTheme.colorScheme.primary,
                                        trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.14f),
                                        strokeCap = StrokeCap.Round,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(9.dp)
                                            .clip(RoundedCornerShape(50.dp))
                                    )
                                }
                            }
                        }
                    }

                    // Period Filter Chips
                    item {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = periodFilter == null,
                                onClick = { periodFilter = null },
                                label = { Text(s.goalsAllFilter) }
                            )
                            GoalPeriod.entries.forEach { p ->
                                FilterChip(
                                    selected = periodFilter == p,
                                    onClick = { periodFilter = if (periodFilter == p) null else p },
                                    label = { Text(periodLabel(p, s.language)) }
                                )
                            }
                        }
                    }

                    if (filtered.isEmpty()) {
                        item {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                shape = RoundedCornerShape(22.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.penguin_goals_sketch_1797684882954),
                                        contentDescription = s.goalsProgressTitle,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(88.dp)
                                            .clip(RoundedCornerShape(24.dp))
                                    )
                                    Text(
                                        text = if (allGoals.isEmpty()) s.goalsEmptyCardTitle
                                        else s.goalsEmptyFilterTitle,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = s.goalsEmptyBody,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                    Button(
                                        onClick = onAddGoalClick,
                                        shape = RoundedCornerShape(16.dp)
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(s.addGoalBtn)
                                    }
                                }
                            }
                        }
                    } else {
                        items(filtered, key = { it.id }) { goal ->
                            GoalCard(
                                goal = goal,
                                onEdit = { onEditGoal(goal) },
                                onStep = { delta -> onStepGoalProgress(goal, delta) },
                                onToggleComplete = { onToggleGoalCompleted(goal) },
                                onDelete = { onDeleteGoal(goal) }
                            )
                        }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onAddGoalClick,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 20.dp)
                .testTag("add_goal_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = s.addGoalBtn)
        }
    }
}

private fun periodLabel(period: GoalPeriod, language: AppLanguage): String =
    if (language == AppLanguage.TR) period.labelTr
    else when (period) {
        GoalPeriod.DAILY -> "Daily"
        GoalPeriod.WEEKLY -> "Weekly"
        GoalPeriod.MONTHLY -> "Monthly"
        GoalPeriod.LONG_TERM -> "Long-term"
    }

@Composable
private fun GoalCard(
    goal: StudyGoal,
    onEdit: () -> Unit,
    onStep: (Long) -> Unit,
    onToggleComplete: () -> Unit,
    onDelete: () -> Unit
) {
    val stepAmount = remember(goal.targetValue) {
        when {
            goal.targetValue >= 100 -> 10L
            goal.targetValue >= 20 -> 5L
            else -> 1L
        }
    }

    Surface(
        color = if (goal.completed) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
        else MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(22.dp),
        tonalElevation = if (goal.completed) 0.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("goal_card_${goal.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = onToggleComplete) {
                    Icon(
                        imageVector = if (goal.completed) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = if (goal.completed) "Tamamlandı işaretini kaldır" else "Hedefi tamamla",
                        tint = if (goal.completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = goal.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            textDecoration = if (goal.completed) TextDecoration.LineThrough else TextDecoration.None
                        ),
                        color = if (goal.completed) MaterialTheme.colorScheme.onSurfaceVariant
                        else MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = buildString {
                            append("${goal.categoryEnum.emoji} ${goal.categoryEnum.labelTr} • ${goal.periodEnum.labelTr}")
                            if (!goal.dueDateKey.isNullOrBlank()) {
                                append(" • ${StudyDateUtils.readableDate(goal.dueDateKey)}")
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Hedefi düzenle",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Hedefi sil",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LinearProgressIndicator(
                    progress = { goal.progressRatio },
                    color = if (goal.completed) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50.dp))
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${goal.currentValue} / ${goal.targetValue} ${goal.unit} (%${(goal.progressRatio * 100).toInt()})",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FilledTonalIconButton(
                            onClick = { onStep(-stepAmount) },
                            enabled = goal.currentValue > 0L
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "İlerlemeyi azalt")
                        }
                        FilledTonalIconButton(
                            onClick = { onStep(stepAmount) }
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "İlerlemeyi artır")
                        }
                    }
                }
            }
        }
    }
}
