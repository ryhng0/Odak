package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.DailyJournalEntry
import com.example.model.DefaultJournalTags
import com.example.model.JournalMood
import com.example.model.StudyDateUtils
import com.example.model.UiState
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import java.util.Calendar

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JournalScreen(
    journalState: UiState<List<DailyJournalEntry>>,
    onSaveJournal: (dateKey: String, mood: JournalMood, tags: List<String>, note: String) -> Unit,
    onDeleteJournal: (dateKey: String) -> Unit
) {
    val s = LocalAppStrings.current
    val todayKey = remember { StudyDateUtils.todayKey() }
    var selectedDateKey by remember { mutableStateOf(todayKey) }

    val entries = (journalState as? UiState.Success)?.data ?: emptyList()
    val entriesByDate = remember(entries) { entries.associateBy { it.dateKey } }
    val selectedEntry = entriesByDate[selectedDateKey]

    var selectedMood by remember(selectedDateKey) { mutableStateOf(selectedEntry?.moodEnum ?: JournalMood.GOOD) }
    var selectedTags by remember(selectedDateKey) { mutableStateOf(selectedEntry?.tags?.toSet() ?: emptySet()) }
    var noteText by remember(selectedDateKey) { mutableStateOf(selectedEntry?.note ?: "") }

    LaunchedEffect(selectedDateKey, selectedEntry?.updatedAt?.seconds) {
        selectedMood = selectedEntry?.moodEnum ?: JournalMood.GOOD
        selectedTags = selectedEntry?.tags?.toSet() ?: emptySet()
        noteText = selectedEntry?.note ?: ""
    }

    val last7Days = remember(todayKey) {
        val todayCal = StudyDateUtils.todayCalendar()
        (6 downTo 0).map { offset ->
            val c = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, -offset) }
            StudyDateUtils.dateKey(c)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 7-day emoji mood strip
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(22.dp),
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = s.journalWeekTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = s.journalRecords(entries.size),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            last7Days.forEach { dk ->
                                val e = entriesByDate[dk]
                                val isSelected = dk == selectedDateKey
                                Surface(
                                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceContainer,
                                    shape = RoundedCornerShape(14.dp),
                                    border = if (isSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                                    onClick = { selectedDateKey = dk },
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 2.dp)
                                        .height(62.dp)
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = e?.moodEnum?.emoji ?: "·",
                                            fontSize = 20.sp
                                        )
                                        Text(
                                            text = StudyDateUtils.shortDayLabel(dk).take(2),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                            else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Daily Emoji Check-in & Journal Writing Card
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                    tonalElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("daily_journal_editor_card")
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.penguin_journal_clean_1797684909954),
                                    contentDescription = s.journalPrompt,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(58.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = StudyDateUtils.readableDate(selectedDateKey),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = s.journalPrompt,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            if (selectedEntry != null) {
                                IconButton(
                                    onClick = { onDeleteJournal(selectedDateKey) },
                                    modifier = Modifier.testTag("journal_delete_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Günlük kaydını sil",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        // 5 Emoji Mood Selector
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            JournalMood.entries.forEach { mood ->
                                val picked = selectedMood == mood
                                Surface(
                                    color = if (picked) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceContainerLow,
                                    shape = RoundedCornerShape(16.dp),
                                    border = if (picked) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                                    onClick = { selectedMood = mood },
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 3.dp)
                                        .height(70.dp)
                                        .testTag("journal_mood_${mood.name.lowercase()}")
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(text = mood.emoji, fontSize = 26.sp)
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = moodLabel(mood, s.language),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (picked) MaterialTheme.colorScheme.onPrimaryContainer
                                            else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        // Quick Mood/Day Tags
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = s.journalTagsLabel,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                DefaultJournalTags.forEach { tag ->
                                    val active = selectedTags.contains(tag)
                                    FilterChip(
                                        selected = active,
                                        onClick = {
                                            selectedTags = if (active) selectedTags - tag
                                            else if (selectedTags.size < 8) selectedTags + tag
                                            else selectedTags
                                        },
                                        label = { Text(tag) }
                                    )
                                }
                            }
                        }

                        // Multiline Turkish-friendly reflection input
                        OutlinedTextField(
                            value = noteText,
                            onValueChange = { noteText = it.take(1500) },
                            label = { Text(s.journalNoteLabel) },
                            placeholder = { Text(s.journalNotePlaceholder) },
                            minLines = 4,
                            maxLines = 8,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("journal_note_input")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${noteText.length} / 1500",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = {
                                    onSaveJournal(selectedDateKey, selectedMood, selectedTags.toList(), noteText)
                                },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("journal_save_button")
                            ) {
                                Text(if (selectedEntry == null) s.journalSave else s.journalUpdate)
                            }
                        }
                    }
                }
            }

            // Past Journal Entries Timeline
            item {
                Text(
                    text = s.journalPastTitle,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (journalState is UiState.Loading) {
                item {
                    Box(Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            } else if (entries.isEmpty()) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.penguin_journal_clean_1797684909954),
                                contentDescription = s.journalPastTitle,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(RoundedCornerShape(20.dp))
                            )
                            Text(
                                text = s.journalEmptyBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(entries, key = { it.dateKey }) { entry ->
                    Surface(
                        color = if (entry.dateKey == selectedDateKey) MaterialTheme.colorScheme.surfaceContainerHigh
                        else MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { selectedDateKey = entry.dateKey }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                            ) {
                                Text(text = entry.moodEnum.emoji, fontSize = 24.sp)
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = StudyDateUtils.readableDate(entry.dateKey),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = moodLabel(entry.moodEnum, s.language),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                if (entry.tags.isNotEmpty()) {
                                    Text(
                                        text = entry.tags.joinToString(" • "),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                if (entry.note.isNotBlank()) {
                                    Text(
                                        text = entry.note,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 4,
                                        overflow = TextOverflow.Ellipsis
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

private fun moodLabel(mood: JournalMood, language: AppLanguage): String =
    if (language == AppLanguage.TR) mood.labelTr
    else when (mood) {
        JournalMood.TOUGH -> "Tough"
        JournalMood.TIRED -> "Tired"
        JournalMood.OKAY -> "Okay"
        JournalMood.GOOD -> "Good"
        JournalMood.GREAT -> "Great"
    }
