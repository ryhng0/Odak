package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AnalyticsCalculator
import com.example.model.StudyDateUtils
import com.example.model.StudySession
import com.example.model.StudyGoal
import com.example.model.TimerMode
import com.example.model.UserSettings
import com.example.ui.AudioUiState
import com.example.ui.TimerUiState
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun FocusScreen(
    timerState: TimerUiState,
    settings: UserSettings,
    sessions: List<StudySession>,
    goals: List<StudyGoal>,
    audioState: AudioUiState,
    onSelectMode: (TimerMode) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onSkipMode: () -> Unit,
    onSelectSubject: (String) -> Unit,
    onOpenGoals: () -> Unit,
    onOpenMusic: () -> Unit,
    onOpenManualLog: () -> Unit,
    onOpenColoring: () -> Unit,
    onEditDurations: () -> Unit,
    onShowSkiers: () -> Unit
) {
    val s = LocalAppStrings.current
    val todayKey = remember { StudyDateUtils.todayKey() }
    val todayMinutes = remember(sessions, todayKey) {
        AnalyticsCalculator.focusSessions(sessions)
            .filter { it.dateKey == todayKey }
            .sumOf { it.durationMinutes.toInt() }
    }
    val streakDays = remember(sessions) { AnalyticsCalculator.calculateStreakDays(sessions) }
    val goalMinutes = settings.dailyGoalMinutes.toInt().coerceAtLeast(15)
    val goalProgress = (todayMinutes.toFloat() / goalMinutes.toFloat()).coerceIn(0f, 1f)
    val activeAccent = when (timerState.mode) {
        TimerMode.FOCUS -> MaterialTheme.colorScheme.primary
        TimerMode.SHORT_BREAK -> MaterialTheme.colorScheme.secondary
        TimerMode.LONG_BREAK -> MaterialTheme.colorScheme.tertiary
    }
    val activeAccentWash = when (timerState.mode) {
        TimerMode.FOCUS -> MaterialTheme.colorScheme.primaryContainer
        TimerMode.SHORT_BREAK -> MaterialTheme.colorScheme.secondaryContainer
        TimerMode.LONG_BREAK -> MaterialTheme.colorScheme.tertiaryContainer
    }

    val animatedProgress by animateFloatAsState(
        targetValue = timerState.progress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 200f),
        label = "timer_progress"
    )

    val breathingTransition = rememberInfiniteTransition(label = "breath")
    val breathScale by breathingTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath_scale"
    )
    val mascotTilt by breathingTransition.animateFloat(
        initialValue = -2.4f,
        targetValue = 2.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mascot_tilt"
    )
    val mascotBob by breathingTransition.animateFloat(
        initialValue = 0f,
        targetValue = -4f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mascot_bob"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        activeAccentWash.copy(alpha = 0.28f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Mode Switcher Pill
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(50.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TimerMode.entries.forEach { mode ->
                        val selected = timerState.mode == mode
                        Surface(
                            color = if (selected) MaterialTheme.colorScheme.surfaceContainerLowest else activeAccent.copy(alpha = 0f),
                            shape = RoundedCornerShape(50.dp),
                            tonalElevation = if (selected) 2.dp else 0.dp,
                            onClick = { onSelectMode(mode) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("timer_mode_${mode.name.lowercase()}")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = when (mode) {
                                        TimerMode.FOCUS -> s.modeFocus
                                        TimerMode.SHORT_BREAK -> s.modeShortBreak
                                        TimerMode.LONG_BREAK -> s.modeLongBreak
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) activeAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Cute Hand-Drawn Penguin Mascot saying "Welcome!"
            val mascotCaption = when {
                timerState.isRunning && timerState.mode == TimerMode.FOCUS -> s.mascotRunningFocus
                timerState.isRunning -> s.mascotRunningBreak
                timerState.mode != TimerMode.FOCUS -> s.mascotBreak
                else -> s.mascotIdle
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp)
                    .testTag("penguin_welcome_hero")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(116.dp)
                        .graphicsLayer {
                            translationY = mascotBob.dp.toPx()
                            rotationZ = mascotTilt
                        }
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        shape = RoundedCornerShape(32.dp),
                        border = BorderStroke(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                        ),
                        tonalElevation = 1.dp,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_penguin_mascot_sketch_1797683805694),
                            contentDescription = "El çizimi sevimli penguen maskotu Welcome diyor",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(32.dp))
                        )
                    }
                }

                Spacer(Modifier.width(12.dp))

                // Crisp Compose Speech Bubble
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    shape = RoundedCornerShape(
                        topStart = 20.dp,
                        topEnd = 20.dp,
                        bottomEnd = 20.dp,
                        bottomStart = 6.dp
                    ),
                    border = BorderStroke(
                        width = 1.dp,
                        color = activeAccent.copy(alpha = 0.28f)
                    ),
                    tonalElevation = 2.dp,
                    modifier = Modifier.testTag("penguin_welcome_bubble")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text(
                            text = "Welcome!",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontStyle = FontStyle.Italic
                            ),
                            color = activeAccent
                        )
                        Text(
                            text = mascotCaption,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Organic Radial Pomodoro Dial directly below the penguin
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth(0.68f)
                    .widthIn(max = 252.dp)
                    .aspectRatio(1f)
                    .clip(CircleShape)
                    .clickable(onClick = onEditDurations)
                    .testTag("timer_dial_edit")
            ) {
                val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                val haloColor = activeAccentWash.copy(alpha = if (timerState.isRunning) 0.45f + breathScale * 0.25f else 0.28f)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokePx = 16.dp.toPx()
                    val inset = strokePx / 2f + 14.dp.toPx()
                    val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
                    val center = Offset(size.width / 2f, size.height / 2f)

                    // Soft breathing outer halo
                    drawCircle(
                        color = haloColor,
                        radius = (size.minDimension / 2f) - if (timerState.isRunning) (6.dp.toPx() * (1f - breathScale)) else 8.dp.toPx(),
                        center = center
                    )

                    // Background track ring
                    drawArc(
                        color = trackColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )

                    // Active progress arc
                    val sweep = (animatedProgress * 360f).coerceAtLeast(if (timerState.isRunning) 2f else 0f)
                    if (sweep > 0f) {
                        drawArc(
                            color = activeAccent,
                            startAngle = -90f,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                    }

                    // Indicator dot on arc tip
                    val rad = ((-90f + sweep) * PI / 180.0)
                    val rx = center.x + (arcSize.width / 2f) * cos(rad).toFloat()
                    val ry = center.y + (arcSize.height / 2f) * sin(rad).toFloat()
                    drawCircle(
                        color = activeAccent,
                        radius = 10.dp.toPx(),
                        center = Offset(rx, ry)
                    )
                    drawCircle(
                        color = trackColor,
                        radius = 4.dp.toPx(),
                        center = Offset(rx, ry)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = when (timerState.mode) {
                            TimerMode.FOCUS -> s.modeFocus
                            TimerMode.SHORT_BREAK -> s.modeShortBreak
                            TimerMode.LONG_BREAK -> s.modeLongBreak
                        }.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = activeAccent,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = timerState.formattedTime,
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("timer_display_text")
                    )
                    Spacer(Modifier.height(6.dp))
                    // 4-round cycle dots
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val filled = timerState.completedRoundsToday % 4
                        for (i in 0 until 4) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (i < filled || (timerState.completedRoundsToday > 0 && filled == 0))
                                            activeAccent
                                        else
                                            MaterialTheme.colorScheme.outlineVariant
                                    )
                            )
                        }
                    }
                }
            }

            // Primary Controls Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                FilledTonalIconButton(
                    onClick = onResetTimer,
                    modifier = Modifier
                        .size(54.dp)
                        .testTag("timer_reset_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Sayacı sıfırla"
                    )
                }

                Button(
                    onClick = onToggleTimer,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = activeAccent),
                    modifier = Modifier
                        .height(64.dp)
                        .widthIn(min = 160.dp)
                        .testTag("timer_play_pause_button")
                ) {
                    Icon(
                        imageVector = if (timerState.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (timerState.isRunning) s.btnPause else s.btnStart,
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                FilledTonalIconButton(
                    onClick = onSkipMode,
                    modifier = Modifier
                        .size(54.dp)
                        .testTag("timer_skip_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Sonraki aşamaya geç"
                    )
                }
            }

            // Manual Focus & Break Duration Quick Pill + Skiers Replay Pill when running
            val minUnit = if (s.language == AppLanguage.TR) "dk" else "min"
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(50.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                    onClick = onEditDurations,
                    modifier = Modifier.testTag("edit_durations_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = null,
                            tint = activeAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${settings.focusMinutes} / ${settings.shortBreakMinutes} / ${settings.longBreakMinutes} $minUnit • ${s.editDurationsBtn}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (timerState.isRunning && timerState.mode == TimerMode.FOCUS) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(50.dp),
                        onClick = onShowSkiers,
                        modifier = Modifier.testTag("show_skiers_pill")
                    ) {
                        Text(
                            text = if (s.language == AppLanguage.TR) "⛷️ Kayak" else "⛷️ Skiers",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            // Active Goal Shortcut Card
            val activeGoals = remember(goals) { goals.filter { !it.completed } }
            val nextGoal = activeGoals.firstOrNull()
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(16.dp),
                tonalElevation = 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onOpenGoals)
                    .testTag("linked_goal_card")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (nextGoal != null) Icons.Rounded.TrackChanges else Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = activeAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = nextGoal?.title ?: s.goalShortcutEmpty,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (nextGoal != null)
                                "${nextGoal.currentValue}/${nextGoal.targetValue} ${nextGoal.unit} • ${s.activeGoalsCount(activeGoals.size)}"
                            else s.goalShortcutEmptySub,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Manual subject input (no preset options)
            if (timerState.mode == TimerMode.FOCUS) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = s.subjectLabel,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(
                            onClick = onOpenManualLog,
                            modifier = Modifier.testTag("focus_manual_log_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(s.addManualDuration)
                        }
                    }
                    OutlinedTextField(
                        value = timerState.selectedSubject,
                        onValueChange = { onSelectSubject(it.take(40)) },
                        placeholder = { Text(s.subjectPlaceholder) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("focus_subject_input")
                    )
                }
            }

            // Today's Daily Goal Card + Streak
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(22.dp),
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
                        Column {
                            Text(
                                text = s.dailyGoalLabel,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "${StudyDateUtils.formatDuration(todayMinutes)} / ${StudyDateUtils.formatDuration(goalMinutes)}",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = s.daysStreak(streakDays),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }

                    LinearProgressIndicator(
                        progress = { goalProgress },
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50.dp))
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (goalProgress >= 1f) s.goalDone
                            else s.goalPercent((goalProgress * 100).toInt()),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(
                            onClick = onOpenMusic,
                            modifier = Modifier.testTag("focus_open_music_button")
                        ) {
                            Icon(Icons.Rounded.MusicNote, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (audioState.isPlaying) s.soundsOpen(audioState.activeTrackCount) else s.openAmbientSound
                            )
                        }
                    }
                }
            }

            // Cozy Coloring Break Studio Card
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)),
                onClick = onOpenColoring,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("focus_open_coloring_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerLowest),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Brush,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = s.breakColoringBtn,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = s.coloringSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}
