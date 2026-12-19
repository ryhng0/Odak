package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AnalyticsCalculator
import com.example.model.ComparisonBarPoint
import com.example.model.StatsPeriod
import com.example.model.StudyDateUtils
import com.example.model.StudySession
import com.example.model.SubjectBreakdown
import com.example.model.TimeSlotStat
import com.example.model.UiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.ChartColors
import kotlin.math.max

@Composable
fun StatsScreen(
    sessionsState: UiState<List<StudySession>>,
    onOpenFocus: () -> Unit,
    onAddManualSession: () -> Unit
) {
    var selectedPeriod by remember { mutableStateOf(StatsPeriod.DAILY) }
    var selectedBarIndex by remember(selectedPeriod) { mutableIntStateOf(-1) }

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
                    icon = Icons.Rounded.AutoGraph,
                    title = "İstatistikler yüklenemedi",
                    subtitle = sessionsState.message
                )
            }
        }

        is UiState.Success -> {
            val sessions = sessionsState.data
            val summary = remember(sessions, selectedPeriod) {
                AnalyticsCalculator.buildPeriodSummary(sessions, selectedPeriod)
            }
            val effectiveBarIndex = if (selectedBarIndex in summary.points.indices) selectedBarIndex else summary.points.lastIndex

            Box(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 600.dp)
                        .align(Alignment.TopCenter),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 100.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Timeframe Switcher (Günlük / Haftalık / Aylık)
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = RoundedCornerShape(50.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                StatsPeriod.entries.forEach { period ->
                                    val selected = selectedPeriod == period
                                    Surface(
                                        color = if (selected) MaterialTheme.colorScheme.surfaceContainerLowest
                                        else MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0f),
                                        shape = RoundedCornerShape(50.dp),
                                        tonalElevation = if (selected) 2.dp else 0.dp,
                                        onClick = { selectedPeriod = period },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("stats_period_${period.name.lowercase()}")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = period.labelTr,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (selected) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Hero Summary & Delta Comparison Card
                    item {
                        val deltaPositive = summary.deltaPercent >= 0
                        val deltaColor = if (summary.deltaPercent == 0) MaterialTheme.colorScheme.onSurfaceVariant
                        else if (deltaPositive) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.secondary
                        val deltaBg = if (summary.deltaPercent == 0) MaterialTheme.colorScheme.surfaceContainerHigh
                        else if (deltaPositive) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.secondaryContainer

                        val periodRangeLabel = when (selectedPeriod) {
                            StatsPeriod.DAILY -> "Son 7 Gün"
                            StatsPeriod.WEEKLY -> "Son 6 Hafta"
                            StatsPeriod.MONTHLY -> "Son 6 Ay"
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = RoundedCornerShape(24.dp),
                            tonalElevation = 2.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column {
                                        Text(
                                            text = "$periodRangeLabel Toplam Çalışma",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = StudyDateUtils.formatDuration(summary.currentTotalMinutes),
                                            style = MaterialTheme.typography.displayMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.testTag("stats_total_duration")
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = "Önceki dönem: ${StudyDateUtils.formatDuration(summary.previousTotalMinutes)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Surface(
                                        color = deltaBg,
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            if (summary.deltaPercent != 0) {
                                                Icon(
                                                    imageVector = if (deltaPositive) Icons.Rounded.TrendingUp else Icons.Rounded.TrendingDown,
                                                    contentDescription = null,
                                                    tint = deltaColor,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                            Text(
                                                text = if (summary.deltaPercent == 0) "Sabit"
                                                else "${if (deltaPositive) "+" else ""}%${summary.deltaPercent}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = deltaColor
                                            )
                                        }
                                    }
                                }

                                // 3 KPI Mini Pills
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    StatKpiBox(
                                        icon = Icons.Rounded.Schedule,
                                        label = "Ortalama",
                                        value = StudyDateUtils.formatDuration(summary.currentAverageMinutes),
                                        modifier = Modifier.weight(1f)
                                    )
                                    StatKpiBox(
                                        icon = Icons.Rounded.LocalFireDepartment,
                                        label = "Seri",
                                        value = "${summary.activeStreakDays} gün",
                                        modifier = Modifier.weight(1f)
                                    )
                                    StatKpiBox(
                                        icon = Icons.Rounded.EmojiEvents,
                                        label = "En İyi",
                                        value = summary.bestLabel,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    if (sessions.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.AutoGraph,
                                title = "Gelişim grafiklerin hazır",
                                subtitle = "İlk odak seansını tamamladığında günlük, haftalık ve aylık çalışma sürelerini geçmiş dönemlerle karşılaştırmalı olarak burada görebileceksin.",
                                actionLabel = "Odaklanmaya Başla",
                                onAction = onOpenFocus
                            )
                        }
                    } else {
                        // Grouped Comparison Bar Chart Card
                        item {
                            ComparisonBarChartCard(
                                period = selectedPeriod,
                                points = summary.points,
                                selectedIndex = effectiveBarIndex,
                                onSelectIndex = { selectedBarIndex = it }
                            )
                        }

                        // Subject Breakdown Donut Chart Card
                        if (summary.subjectBreakdown.isNotEmpty()) {
                            item {
                                SubjectBreakdownCard(
                                    subjects = summary.subjectBreakdown,
                                    totalMinutes = summary.currentTotalMinutes
                                )
                            }
                        }

                        // Time of day productivity card
                        item {
                            TimeOfDayProductivityCard(slots = summary.timeOfDayStats)
                        }
                    }

                    // Helpful quick manual add prompt
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(18.dp),
                            onClick = onAddManualSession,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("stats_add_manual_session")
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Geçmiş çalışma eklemek ister misin?",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = "Kitap veya defterle yaptığın çalışmaları grafiklere dahil et.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                    )
                                }
                                Text(
                                    text = "Ekle",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(start = 12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatKpiBox(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ComparisonBarChartCard(
    period: StatsPeriod,
    points: List<ComparisonBarPoint>,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit
) {
    val maxMinutes = remember(points) {
        max(30, points.maxOfOrNull { max(it.currentMinutes, it.previousMinutes) } ?: 30)
    }
    val currentBarColor = MaterialTheme.colorScheme.primary
    val prevBarColor = MaterialTheme.colorScheme.outlineVariant
    val selectedHighlight = MaterialTheme.colorScheme.secondary
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)

    val selectedPoint = points.getOrNull(selectedIndex)

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(24.dp),
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${period.labelTr} Karşılaştırma",
                    style = MaterialTheme.typography.titleLarge
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegendDot(color = currentBarColor, label = "Bu dönem")
                    LegendDot(color = prevBarColor, label = "Önceki")
                }
            }

            // Selected bar detail pill
            if (selectedPoint != null) {
                val diff = selectedPoint.currentMinutes - selectedPoint.previousMinutes
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = selectedPoint.detailLabel,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Şimdi: ${StudyDateUtils.formatDuration(selectedPoint.currentMinutes)}  •  Önce: ${StudyDateUtils.formatDuration(selectedPoint.previousMinutes)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = when {
                                diff > 0 -> "+${StudyDateUtils.formatDuration(diff)}"
                                diff < 0 -> "-${StudyDateUtils.formatDuration(-diff)}"
                                else -> "Eşit"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = if (diff >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }

            // Animated Canvas Bars
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 4.dp)
                ) {
                    val h = size.height
                    val w = size.width
                    val count = points.size.coerceAtLeast(1)
                    val slotW = w / count
                    val barW = (slotW * 0.28f).coerceAtMost(24.dp.toPx())
                    val gap = 4.dp.toPx()

                    // Horizontal subtle gridlines
                    for (step in 1..3) {
                        val y = h - (h * (step / 3f))
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, y),
                            end = Offset(w, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    points.forEachIndexed { idx, p ->
                        val cx = slotW * idx + slotW / 2f
                        val prevH = (p.previousMinutes.toFloat() / maxMinutes.toFloat()) * (h - 10.dp.toPx())
                        val curH = (p.currentMinutes.toFloat() / maxMinutes.toFloat()) * (h - 10.dp.toPx())

                        // Previous period bar (left)
                        val pHeight = prevH.coerceAtLeast(if (p.previousMinutes > 0) 6.dp.toPx() else 2.dp.toPx())
                        drawRoundRect(
                            color = prevBarColor,
                            topLeft = Offset(cx - barW - gap / 2f, h - pHeight),
                            size = Size(barW, pHeight),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )

                        // Current period bar (right)
                        val cHeight = curH.coerceAtLeast(if (p.currentMinutes > 0) 6.dp.toPx() else 2.dp.toPx())
                        drawRoundRect(
                            color = if (idx == selectedIndex) selectedHighlight else currentBarColor,
                            topLeft = Offset(cx + gap / 2f, h - cHeight),
                            size = Size(barW, cHeight),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )
                    }
                }

                // Transparent tap columns for accessible bar inspection
                Row(modifier = Modifier.fillMaxSize()) {
                    points.forEachIndexed { idx, _ ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clickable { onSelectIndex(idx) }
                        )
                    }
                }
            }

            // X-Axis Labels
            Row(modifier = Modifier.fillMaxWidth()) {
                points.forEachIndexed { idx, p ->
                    Text(
                        text = p.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (idx == selectedIndex) FontWeight.Bold else FontWeight.Normal,
                        color = if (idx == selectedIndex) MaterialTheme.colorScheme.secondary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSelectIndex(idx) }
                            .padding(vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SubjectBreakdownCard(
    subjects: List<SubjectBreakdown>,
    totalMinutes: Int
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(24.dp),
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Ders Dağılımı",
                style = MaterialTheme.typography.titleLarge
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(126.dp)
                ) {
                    val emptyTrack = MaterialTheme.colorScheme.surfaceContainerHigh
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokePx = 18.dp.toPx()
                        val inset = strokePx / 2f
                        val arcSize = Size(size.width - strokePx, size.height - strokePx)
                        if (subjects.isEmpty() || totalMinutes <= 0) {
                            drawArc(
                                color = emptyTrack,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(width = strokePx)
                            )
                        } else {
                            var start = -90f
                            subjects.forEachIndexed { idx, s ->
                                val sweep = (s.percentage * 360f).coerceAtLeast(3f)
                                drawArc(
                                    color = ChartColors[idx % ChartColors.size],
                                    startAngle = start,
                                    sweepAngle = (sweep - 2f).coerceAtLeast(1f),
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = arcSize,
                                    style = Stroke(width = strokePx, cap = StrokeCap.Butt)
                                )
                                start += sweep
                            }
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${subjects.size}",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "ders",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    subjects.take(5).forEachIndexed { idx, s ->
                        val color = ChartColors[idx % ChartColors.size]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                )
                                Text(
                                    text = s.subject,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "${StudyDateUtils.formatDuration(s.minutes)} (%${(s.percentage * 100).toInt()})",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimeOfDayProductivityCard(slots: List<TimeSlotStat>) {
    val maxSlot = remember(slots) { (slots.maxOfOrNull { it.minutes } ?: 0).coerceAtLeast(1) }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(24.dp),
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "En Verimli Saatlerin",
                style = MaterialTheme.typography.titleLarge
            )
            slots.forEach { slot ->
                val targetProgress = (slot.minutes.toFloat() / maxSlot.toFloat()).coerceIn(0f, 1f)
                val animated by animateFloatAsState(
                    targetValue = targetProgress,
                    animationSpec = spring(dampingRatio = 0.8f),
                    label = "slot_progress"
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${slot.label} (${slot.range})",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = StudyDateUtils.formatDuration(slot.minutes),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    LinearProgressIndicator(
                        progress = { animated },
                        color = MaterialTheme.colorScheme.tertiary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50.dp))
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: androidx.compose.ui.graphics.Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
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
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
