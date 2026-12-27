package com.example.ui.screens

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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.DailyMetric
import com.example.data.model.JournalEntry
import com.example.data.model.WorkoutLog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MetricBadgePill
import com.example.ui.components.SectionHeader
import com.example.ui.state.DateUtils
import com.example.ui.viewmodel.MilestoneStats

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProgressScreen(
    todayMetric: DailyMetric,
    allMetrics: List<DailyMetric>,
    workoutLogs: List<WorkoutLog>,
    journalEntries: List<JournalEntry>,
    stats: MilestoneStats,
    onSaveDailyMetric: (dateKey: String, steps: Long, waterMl: Long, sleepHours: Double, activeMinutes: Long, restDay: Boolean, moodScore: Long) -> Unit,
    onDeleteWorkoutLog: (String) -> Unit,
    onAddJournalEntry: (title: String, body: String, tag: String?, weightKg: Double?) -> Unit,
    onDeleteJournalEntry: (String) -> Unit,
    onOpenEducation: () -> Unit
) {
    var stepsText by remember { mutableStateOf(todayMetric.steps.toString()) }
    var waterText by remember { mutableStateOf(todayMetric.waterMl.toString()) }
    var sleepText by remember { mutableStateOf(todayMetric.sleepHours.toString()) }
    var activeText by remember { mutableStateOf(todayMetric.activeMinutes.toString()) }
    var isRestDay by remember { mutableStateOf(todayMetric.restDay) }
    var moodScore by remember { mutableIntStateOf(todayMetric.moodScore.toInt().coerceIn(1, 5)) }
    var showJournalDialog by remember { mutableStateOf(false) }

    LaunchedEffect(todayMetric) {
        stepsText = todayMetric.steps.toString()
        waterText = todayMetric.waterMl.toString()
        sleepText = todayMetric.sleepHours.toString()
        activeText = todayMetric.activeMinutes.toString()
        isRestDay = todayMetric.restDay
        moodScore = todayMetric.moodScore.toInt().coerceIn(1, 5)
    }

    val workoutDates = remember(workoutLogs) { workoutLogs.map { it.dateKey }.toSet() }
    val restDates = remember(allMetrics) { allMetrics.filter { it.restDay }.map { it.dateKey }.toSet() }
    val monthDays = remember { DateUtils.daysInCurrentMonth() }
    val startOffset = remember { DateUtils.firstDayOfMonthOffset() }
    val todayKey = remember { DateUtils.todayKey() }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Progress & Tracker", style = MaterialTheme.typography.headlineMedium)
                        Text(DateUtils.currentMonthTitle(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = onOpenEducation) {
                        Icon(Icons.Filled.MenuBook, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Guides")
                    }
                }
            }

            // Daily Activity Tracker Card
            item {
                Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Daily Activity Logger", style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = stepsText,
                                onValueChange = { stepsText = it.filter { ch -> ch.isDigit() }.take(6) },
                                label = { Text("Steps") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = waterText,
                                onValueChange = { waterText = it.filter { ch -> ch.isDigit() }.take(5) },
                                label = { Text("Water (ml)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = sleepText,
                                onValueChange = { sleepText = it.take(4) },
                                label = { Text("Sleep (hrs)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = activeText,
                                onValueChange = { activeText = it.filter { ch -> ch.isDigit() }.take(4) },
                                label = { Text("Active (min)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.SelfImprovement, null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(20.dp))
                                Text("Mark Today as Rest Day", style = MaterialTheme.typography.bodyMedium)
                            }
                            Switch(checked = isRestDay, onCheckedChange = { isRestDay = it })
                        }
                        Text("Mood / Energy: $moodScore / 5", style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            (1..5).forEach { score ->
                                FilterChip(selected = moodScore == score, onClick = { moodScore = score }, label = { Text("$score") })
                            }
                        }
                        Button(
                            onClick = {
                                onSaveDailyMetric(
                                    todayKey,
                                    stepsText.toLongOrNull() ?: 0L,
                                    waterText.toLongOrNull() ?: 0L,
                                    sleepText.toDoubleOrNull() ?: 0.0,
                                    activeText.toLongOrNull() ?: 0L,
                                    isRestDay,
                                    moodScore.toLong()
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("save_daily_metrics_button")
                        ) {
                            Icon(Icons.Filled.Save, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Save Today's Metrics")
                        }
                    }
                }
            }

            // Monthly Workout Calendar
            item {
                Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Workout Calendar", style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MetricBadgePill("Trained", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                            MetricBadgePill("Rest Day", MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer)
                        }
                        val dayHeaders = listOf("S", "M", "T", "W", "T", "F", "S")
                        Row(modifier = Modifier.fillMaxWidth()) {
                            dayHeaders.forEach { d ->
                                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                    Text(d, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        val totalCells = startOffset + monthDays.size
                        val rows = (totalCells + 6) / 7
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            repeat(rows) { r ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    repeat(7) { c ->
                                        val idx = r * 7 + c
                                        val dayIdx = idx - startOffset
                                        if (dayIdx in monthDays.indices) {
                                            val (dayNum, dateKey) = monthDays[dayIdx]
                                            val trained = dateKey in workoutDates
                                            val rest = dateKey in restDates
                                            val isToday = dateKey == todayKey
                                            val bg = when {
                                                trained -> MaterialTheme.colorScheme.primary
                                                rest -> MaterialTheme.colorScheme.tertiaryContainer
                                                isToday -> MaterialTheme.colorScheme.secondaryContainer
                                                else -> MaterialTheme.colorScheme.surfaceContainerLow
                                            }
                                            val fg = when {
                                                trained -> MaterialTheme.colorScheme.onPrimary
                                                rest -> MaterialTheme.colorScheme.onTertiaryContainer
                                                isToday -> MaterialTheme.colorScheme.onSecondaryContainer
                                                else -> MaterialTheme.colorScheme.onSurface
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .aspectRatio(1f)
                                                    .clip(CircleShape)
                                                    .background(bg),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text("$dayNum", style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (isToday || trained) FontWeight.Bold else FontWeight.Normal), color = fg)
                                            }
                                        } else {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Milestones
            item {
                Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.EmojiEvents, null, tint = MaterialTheme.colorScheme.secondary)
                            Text("Personal Milestones", style = MaterialTheme.typography.titleMedium)
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            MilestoneChip("First Workout", stats.totalWorkouts >= 1)
                            MilestoneChip("5 Workouts", stats.totalWorkouts >= 5)
                            MilestoneChip("100 Active Min", stats.totalMinutes >= 100)
                            MilestoneChip("3 Hydrated Days", stats.hydrationDays >= 3)
                            MilestoneChip("Mindful Rest", stats.restDaysLogged >= 1)
                            MilestoneChip("First Journal", stats.journalEntries >= 1)
                        }
                    }
                }
            }

            // Workout History
            item { SectionHeader(title = "Workout History (${workoutLogs.size})") }
            if (workoutLogs.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "No workouts logged yet",
                        message = "Complete any Gym or Home routine from the Workouts tab to build your history."
                    )
                }
            } else {
                items(workoutLogs, key = { it.id }) { log ->
                    Card(shape = MaterialTheme.shapes.medium, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(log.workoutTitle, style = MaterialTheme.typography.titleSmall)
                                Text("${DateUtils.formatDisplayDate(log.dateKey)}  •  ${log.durationMinutes} min  •  Effort ${log.perceivedEffort}/10", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (!log.notes.isNullOrBlank()) {
                                    Text(log.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                            IconButton(onClick = { onDeleteWorkoutLog(log.id) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete log", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            // Progress Journal
            item {
                SectionHeader(
                    title = "Progress Journal (${journalEntries.size})",
                    actionLabel = "Add Entry",
                    onActionClick = { showJournalDialog = true }
                )
            }
            if (journalEntries.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "Start your reflection journal",
                        message = "Note how your sleep, posture, energy, and exercise form feel week to week.",
                        actionLabel = "Write First Entry",
                        onAction = { showJournalDialog = true }
                    )
                }
            } else {
                items(journalEntries, key = { it.id }) { entry ->
                    Card(shape = MaterialTheme.shapes.medium, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.Top) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(entry.title, style = MaterialTheme.typography.titleSmall)
                                    if (!entry.milestoneTag.isNullOrBlank()) {
                                        MetricBadgePill(entry.milestoneTag)
                                    }
                                }
                                Text("${DateUtils.formatDisplayDate(entry.dateKey)}${if (entry.bodyWeightKg != null) " • ${entry.bodyWeightKg} kg" else ""}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(entry.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { onDeleteJournalEntry(entry.id) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete entry", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(72.dp)) }
        }

        FloatingActionButton(
            onClick = { showJournalDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_journal_fab")
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Add journal entry")
        }
    }

    if (showJournalDialog) {
        AddJournalDialog(
            onDismiss = { showJournalDialog = false },
            onSave = { title, body, tag, weight ->
                onAddJournalEntry(title, body, tag.ifBlank { null }, weight)
                showJournalDialog = false
            }
        )
    }
}

@Composable
private fun MilestoneChip(title: String, achieved: Boolean) {
    MetricBadgePill(
        text = if (achieved) "✓ $title" else title,
        containerColor = if (achieved) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = if (achieved) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun AddJournalDialog(
    onDismiss: () -> Unit,
    onSave: (title: String, body: String, tag: String, weightKg: Double?) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var tag by remember { mutableStateOf("Consistency") }
    var weightText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Journal Entry") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it.take(120) }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = body, onValueChange = { body = it.take(2000) }, label = { Text("How did today feel?") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = tag, onValueChange = { tag = it.take(50) }, label = { Text("Milestone tag (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it.take(6) },
                    label = { Text("Weight kg (optional)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        confirmButton = {
            Button(
                onClick = { onSave(title.trim(), body.trim(), tag.trim(), weightText.toDoubleOrNull()) },
                enabled = title.isNotBlank() && body.isNotBlank()
            ) { Text("Save") }
        }
    )
}
