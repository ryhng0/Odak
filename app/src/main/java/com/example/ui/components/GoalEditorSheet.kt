package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.GoalCategory
import com.example.model.GoalPeriod
import com.example.model.StudyDateUtils
import com.example.model.StudyGoal
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import java.util.Calendar
import java.util.TimeZone

private val CommonGoalUnitsTr = listOf("sayfa", "soru", "dk", "saat", "gün", "adet", "km")
private val CommonGoalUnitsEn = listOf("pages", "questions", "min", "hrs", "days", "items", "km")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalEditorSheet(
    editingGoal: StudyGoal?,
    initialDueDateKey: String? = null,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        category: GoalCategory,
        period: GoalPeriod,
        targetValue: Int,
        currentValue: Int,
        unit: String,
        dueDateKey: String?
    ) -> Unit
) {
    val s = LocalAppStrings.current
    val isTr = s.language == AppLanguage.TR
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val todayKey = remember { StudyDateUtils.todayKey() }
    val tomorrowKey = remember(todayKey) { StudyDateUtils.shiftDays(todayKey, 1) }
    val nextWeekKey = remember(todayKey) { StudyDateUtils.shiftDays(todayKey, 7) }
    val nextMonthKey = remember(todayKey) { StudyDateUtils.shiftDays(todayKey, 30) }

    var title by remember(editingGoal) { mutableStateOf(editingGoal?.title ?: "") }
    var category by remember(editingGoal) { mutableStateOf(editingGoal?.categoryEnum ?: GoalCategory.DERS) }
    var period by remember(editingGoal) { mutableStateOf(editingGoal?.periodEnum ?: GoalPeriod.DAILY) }
    var targetText by remember(editingGoal) { mutableStateOf((editingGoal?.targetValue ?: 30L).toString()) }
    var currentText by remember(editingGoal) { mutableStateOf((editingGoal?.currentValue ?: 0L).toString()) }
    var unit by remember(editingGoal) { mutableStateOf(editingGoal?.unit ?: if (isTr) "sayfa" else "pages") }
    var dueDate by remember(editingGoal, initialDueDateKey) {
        mutableStateOf(editingGoal?.dueDateKey ?: initialDueDateKey ?: "")
    }
    var titleError by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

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
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (editingGoal == null) {
                    if (isTr) "Yeni Hedef / Plan Ekle" else "New Goal / Plan"
                } else {
                    if (isTr) "Hedefi Düzenle" else "Edit Goal"
                },
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it.take(120)
                    titleError = false
                },
                label = { Text(if (isTr) "Hedef veya plan başlığı" else "Goal or plan title") },
                placeholder = { Text(if (isTr) "Örn: 30 sayfa kitap okumak" else "e.g. Read 30 pages") },
                isError = titleError,
                supportingText = if (titleError) {
                    { Text(if (isTr) "Lütfen bir başlık girin." else "Please enter a title.") }
                } else null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("goal_title_input")
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (isTr) "Kategori" else "Category",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GoalCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text("${cat.emoji} ${cat.labelTr}") }
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (isTr) "Zaman aralığı" else "Timeframe",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GoalPeriod.entries.forEach { p ->
                        FilterChip(
                            selected = period == p,
                            onClick = { period = p },
                            label = { Text(p.labelTr) }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { input -> targetText = input.filter { it.isDigit() }.take(5) },
                    label = { Text(if (isTr) "Hedef sayı" else "Target") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("goal_target_input")
                )
                if (editingGoal != null) {
                    OutlinedTextField(
                        value = currentText,
                        onValueChange = { input -> currentText = input.filter { it.isDigit() }.take(5) },
                        label = { Text(if (isTr) "Mevcut" else "Current") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = unit,
                    onValueChange = { unit = it.take(24) },
                    label = { Text(if (isTr) "Birim" else "Unit") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("goal_unit_input")
                )
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                (if (isTr) CommonGoalUnitsTr else CommonGoalUnitsEn).forEach { suggestion ->
                    FilterChip(
                        selected = unit.equals(suggestion, ignoreCase = true),
                        onClick = { unit = suggestion },
                        label = { Text(suggestion) }
                    )
                }
            }

            // Future Planning Date Selector (Quick chips + Material 3 DatePickerDialog)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isTr) "Plan / Bitiş tarihi" else "Scheduled / Due date",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (dueDate.isNotBlank()) {
                        Text(
                            text = StudyDateUtils.readableDate(dueDate),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = dueDate.isBlank(),
                        onClick = { dueDate = "" },
                        label = { Text(s.noDateLabel) }
                    )
                    FilterChip(
                        selected = dueDate == todayKey,
                        onClick = { dueDate = todayKey },
                        label = { Text(s.agendaToday) }
                    )
                    FilterChip(
                        selected = dueDate == tomorrowKey,
                        onClick = { dueDate = tomorrowKey },
                        label = { Text(s.dateTomorrow) }
                    )
                    FilterChip(
                        selected = dueDate == nextWeekKey,
                        onClick = { dueDate = nextWeekKey },
                        label = { Text(if (isTr) "+7 gün" else "+7d") }
                    )
                    FilterChip(
                        selected = dueDate == nextMonthKey,
                        onClick = { dueDate = nextMonthKey },
                        label = { Text(if (isTr) "+30 gün" else "+30d") }
                    )
                }
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("goal_pick_date_button")
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (dueDate.isBlank()) s.pickDateBtn
                        else "${StudyDateUtils.readableDate(dueDate)} ($dueDate)"
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (isTr) "Vazgeç" else "Cancel")
                }
                Button(
                    onClick = {
                        val trimmed = title.trim()
                        if (trimmed.isEmpty()) {
                            titleError = true
                            return@Button
                        }
                        val target = (targetText.toIntOrNull() ?: 1).coerceIn(1, 10000)
                        val current = (currentText.toIntOrNull() ?: 0).coerceIn(0, 10000)
                        val cleanDue = dueDate.trim().takeIf { Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$").matches(it) }
                        onSave(trimmed, category, period, target, current, unit.trim().ifEmpty { if (isTr) "adet" else "items" }, cleanDue)
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(2f)
                        .height(50.dp)
                        .testTag("goal_save_button")
                ) {
                    Text(if (editingGoal == null) s.addGoalBtn else if (isTr) "Güncelle" else "Update")
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }

    if (showDatePicker) {
        val initialMillis = remember(dueDate) {
            val baseCal = if (Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$").matches(dueDate)) {
                StudyDateUtils.parseDateKey(dueDate)
            } else {
                StudyDateUtils.todayCalendar()
            }
            Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                clear()
                set(
                    baseCal.get(Calendar.YEAR),
                    baseCal.get(Calendar.MONTH),
                    baseCal.get(Calendar.DAY_OF_MONTH)
                )
            }.timeInMillis
        }
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val selected = pickerState.selectedDateMillis
                        if (selected != null) {
                            val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                                timeInMillis = selected
                            }
                            dueDate = String.format(
                                java.util.Locale.US,
                                "%04d-%02d-%02d",
                                utcCal.get(Calendar.YEAR),
                                utcCal.get(Calendar.MONTH) + 1,
                                utcCal.get(Calendar.DAY_OF_MONTH)
                            )
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(s.btnDone)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(if (isTr) "İptal" else "Cancel")
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}
