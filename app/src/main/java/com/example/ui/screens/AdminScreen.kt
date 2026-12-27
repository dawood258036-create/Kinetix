package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.AnimationArchetype
import com.example.data.model.AppErrorLog
import com.example.data.model.CustomExercise
import com.example.data.model.CustomFood
import com.example.data.model.CustomGuide
import com.example.data.model.DietType
import com.example.data.model.ExperienceLevel
import com.example.data.model.WorkoutPreference
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MetricBadgePill

@Composable
fun AdminScreen(
    isAdmin: Boolean,
    customExercises: List<CustomExercise>,
    customFoods: List<CustomFood>,
    customGuides: List<CustomGuide>,
    errorLogs: List<AppErrorLog>,
    onBack: () -> Unit,
    onSaveExercise: (CustomExercise, String?) -> Unit,
    onDeleteExercise: (String) -> Unit,
    onSaveFood: (CustomFood, String?) -> Unit,
    onDeleteFood: (String) -> Unit,
    onSaveGuide: (CustomGuide, String?) -> Unit,
    onDeleteGuide: (String) -> Unit,
    onResolveError: (String, Boolean) -> Unit,
    onDeleteError: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    if (!isAdmin) {
        Column(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.Center) {
            EmptyStateCard(
                title = "Admin Access Required",
                message = "Only authorized administrators can manage shared exercises, foods, educational content, and error logs.",
                actionLabel = "Go Back",
                onAction = onBack
            )
        }
        return
    }

    var tabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Exercises", "Foods", "Guides", "Errors")

    var editingExercise by remember { mutableStateOf<CustomExercise?>(null) }
    var showExerciseDialog by remember { mutableStateOf(false) }

    var editingFood by remember { mutableStateOf<CustomFood?>(null) }
    var showFoodDialog by remember { mutableStateOf(false) }

    var editingGuide by remember { mutableStateOf<CustomGuide?>(null) }
    var showGuideDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text("Admin Dashboard", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            when (tabIndex) {
                0 -> Button(onClick = { editingExercise = null; showExerciseDialog = true }, modifier = Modifier.testTag("admin_add_exercise")) {
                    Icon(Icons.Filled.Add, null, Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("Add")
                }
                1 -> Button(onClick = { editingFood = null; showFoodDialog = true }, modifier = Modifier.testTag("admin_add_food")) {
                    Icon(Icons.Filled.Add, null, Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("Add")
                }
                2 -> Button(onClick = { editingGuide = null; showGuideDialog = true }, modifier = Modifier.testTag("admin_add_guide")) {
                    Icon(Icons.Filled.Add, null, Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("Add")
                }
            }
        }

        ScrollableTabRow(selectedTabIndex = tabIndex, edgePadding = 12.dp) {
            tabs.forEachIndexed { i, title ->
                Tab(selected = tabIndex == i, onClick = { tabIndex = i }, text = { Text(title) })
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (tabIndex) {
                0 -> {
                    if (customExercises.isEmpty()) {
                        item { EmptyStateCard("No custom exercises yet", "Add a new Gym or Home exercise with form steps and an optional demo video.") }
                    } else {
                        items(customExercises, key = { it.id }) { ex ->
                            Card(shape = MaterialTheme.shapes.medium) {
                                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(ex.name, style = MaterialTheme.typography.titleSmall)
                                        Text("${ex.muscleGroup} • ${ex.environment} • ${if (ex.published) "Published" else "Draft"}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(onClick = { editingExercise = ex; showExerciseDialog = true }) { Icon(Icons.Filled.Edit, "Edit") }
                                    IconButton(onClick = { onDeleteExercise(ex.id) }) { Icon(Icons.Filled.Delete, "Delete") }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    if (customFoods.isEmpty()) {
                        item { EmptyStateCard("No custom foods yet", "Add regional dishes or updated nutrition items for all users.") }
                    } else {
                        items(customFoods, key = { it.id }) { f ->
                            Card(shape = MaterialTheme.shapes.medium) {
                                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(f.name, style = MaterialTheme.typography.titleSmall)
                                        Text("${f.calories} kcal • P ${f.proteinG}g • ${f.dietType}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(onClick = { editingFood = f; showFoodDialog = true }) { Icon(Icons.Filled.Edit, "Edit") }
                                    IconButton(onClick = { onDeleteFood(f.id) }) { Icon(Icons.Filled.Delete, "Delete") }
                                }
                            }
                        }
                    }
                }
                2 -> {
                    if (customGuides.isEmpty()) {
                        item { EmptyStateCard("No custom guides yet", "Publish new educational wellness articles directly to the app.") }
                    } else {
                        items(customGuides, key = { it.id }) { g ->
                            Card(shape = MaterialTheme.shapes.medium) {
                                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(g.title, style = MaterialTheme.typography.titleSmall)
                                        Text("${g.category} • ${g.readMinutes} min • ${if (g.published) "Published" else "Draft"}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(onClick = { editingGuide = g; showGuideDialog = true }) { Icon(Icons.Filled.Edit, "Edit") }
                                    IconButton(onClick = { onDeleteGuide(g.id) }) { Icon(Icons.Filled.Delete, "Delete") }
                                }
                            }
                        }
                    }
                }
                3 -> {
                    if (errorLogs.isEmpty()) {
                        item { EmptyStateCard("All clear!", "No client runtime errors have been logged.") }
                    } else {
                        items(errorLogs, key = { it.id }) { log ->
                            Card(shape = MaterialTheme.shapes.medium) {
                                Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        MetricBadgePill(
                                            text = if (log.resolved) "RESOLVED" else log.severity,
                                            containerColor = if (log.resolved) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer,
                                            contentColor = if (log.resolved) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer
                                        )
                                        Row {
                                            IconButton(onClick = { onResolveError(log.id, !log.resolved) }) {
                                                Icon(Icons.Filled.CheckCircle, "Toggle resolved", tint = MaterialTheme.colorScheme.primary)
                                            }
                                            IconButton(onClick = { onDeleteError(log.id) }) {
                                                Icon(Icons.Filled.Delete, "Delete log")
                                            }
                                        }
                                    }
                                    Text(log.screen, style = MaterialTheme.typography.titleSmall)
                                    Text(log.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showExerciseDialog) {
        ExerciseEditorDialog(
            initial = editingExercise,
            onDismiss = { showExerciseDialog = false },
            onSave = { ex ->
                onSaveExercise(ex, editingExercise?.id)
                showExerciseDialog = false
            }
        )
    }
    if (showFoodDialog) {
        FoodEditorDialog(
            initial = editingFood,
            onDismiss = { showFoodDialog = false },
            onSave = { f ->
                onSaveFood(f, editingFood?.id)
                showFoodDialog = false
            }
        )
    }
    if (showGuideDialog) {
        GuideEditorDialog(
            initial = editingGuide,
            onDismiss = { showGuideDialog = false },
            onSave = { g ->
                onSaveGuide(g, editingGuide?.id)
                showGuideDialog = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExerciseEditorDialog(
    initial: CustomExercise?,
    onDismiss: () -> Unit,
    onSave: (CustomExercise) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var muscleGroup by remember { mutableStateOf(initial?.muscleGroup ?: "Chest") }
    var equipment by remember { mutableStateOf(initial?.equipment ?: "Dumbbells") }
    var formSummary by remember { mutableStateOf(initial?.formSummary ?: "") }
    var stepsText by remember { mutableStateOf(initial?.steps?.joinToString("\n") ?: "") }
    var postureText by remember { mutableStateOf(initial?.postureCues?.joinToString("\n") ?: "") }
    var breathing by remember { mutableStateOf(initial?.breathing ?: "Inhale lowering, exhale pressing.") }
    var mistakesText by remember { mutableStateOf(initial?.commonMistakes?.joinToString("\n") ?: "") }
    var safetyText by remember { mutableStateOf(initial?.safetyNotes?.joinToString("\n") ?: "") }
    var beginnerMod by remember { mutableStateOf(initial?.beginnerModification ?: "") }
    var env by remember { mutableStateOf(WorkoutPreference.fromRaw(initial?.environment)) }
    var diff by remember { mutableStateOf(ExperienceLevel.fromRaw(initial?.difficulty)) }
    var anim by remember { mutableStateOf(AnimationArchetype.fromRaw(initial?.animationType)) }
    var videoUri by remember { mutableStateOf(initial?.videoUri ?: "") }
    var minorSafe by remember { mutableStateOf(initial?.minorSafe ?: true) }
    var published by remember { mutableStateOf(initial?.published ?: true) }

    // Zero-permission Android Photo Picker for demonstration videos (Google Play policy compliant!)
    val pickVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) videoUri = uri.toString()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Exercise" else "Edit Exercise") },
        text = {
            LazyColumn(modifier = Modifier.height(420.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item { OutlinedTextField(name, { name = it.take(100) }, label = { Text("Exercise Name*") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(muscleGroup, { muscleGroup = it.take(60) }, label = { Text("Muscle Group*") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(equipment, { equipment = it.take(100) }, label = { Text("Equipment*") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(formSummary, { formSummary = it.take(600) }, label = { Text("Form Summary*") }, minLines = 2, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(stepsText, { stepsText = it }, label = { Text("Steps (one per line)") }, minLines = 2, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(postureText, { postureText = it }, label = { Text("Posture cues (one per line)") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(breathing, { breathing = it.take(300) }, label = { Text("Breathing Technique*") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(mistakesText, { mistakesText = it }, label = { Text("Common mistakes (one per line)") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(safetyText, { safetyText = it }, label = { Text("Safety notes (one per line)") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(beginnerMod, { beginnerMod = it.take(400) }, label = { Text("Beginner Modification*") }, modifier = Modifier.fillMaxWidth()) }
                item {
                    OutlinedTextField(videoUri, { videoUri = it.take(500) }, label = { Text("Demo Video URL/URI (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(4.dp))
                    OutlinedButton(
                        onClick = { pickVideoLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.VideoLibrary, null, Modifier.size(16.dp)); Spacer(Modifier.width(6.dp)); Text("Pick Video (No Permission)")
                    }
                }
                item {
                    Text("Environment", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        WorkoutPreference.entries.forEach { p -> FilterChip(env == p, { env = p }, { Text(p.label) }) }
                    }
                }
                item {
                    Text("Difficulty", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ExperienceLevel.entries.forEach { d -> FilterChip(diff == d, { diff = d }, { Text(d.label) }) }
                    }
                }
                item {
                    Text("Animation Style", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AnimationArchetype.entries.forEach { a -> FilterChip(anim == a, { anim = a }, { Text(a.label) }) }
                    }
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Youth Safe (<18)")
                        Switch(checked = minorSafe, onCheckedChange = { minorSafe = it })
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Published")
                        Switch(checked = published, onCheckedChange = { published = it })
                    }
                }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        confirmButton = {
            Button(
                onClick = {
                    val splitLines: (String) -> List<String> = { txt -> txt.lines().map { it.trim() }.filter { it.isNotBlank() } }
                    onSave(
                        CustomExercise(
                            name = name.trim(),
                            environment = env.name,
                            muscleGroup = muscleGroup.trim().ifBlank { "Full Body" },
                            difficulty = diff.name,
                            equipment = equipment.trim().ifBlank { "Bodyweight" },
                            formSummary = formSummary.trim().ifBlank { "Move slowly with controlled posture." },
                            steps = splitLines(stepsText).ifEmpty { listOf("Set up neutrally", "Move under control", "Return smoothly") },
                            postureCues = splitLines(postureText).ifEmpty { listOf("Keep spine neutral") },
                            breathing = breathing.trim().ifBlank { "Exhale on effort, inhale returning" },
                            commonMistakes = splitLines(mistakesText).ifEmpty { listOf("Rushing with momentum") },
                            safetyNotes = splitLines(safetyText).ifEmpty { listOf("Stop immediately if pain occurs") },
                            targetedMuscles = listOf(muscleGroup.trim().ifBlank { "Full Body" }),
                            beginnerModification = beginnerMod.trim().ifBlank { "Reduce resistance and slow the tempo" },
                            animationType = anim.name,
                            videoUri = videoUri.trim().ifBlank { null },
                            minorSafe = minorSafe,
                            published = published
                        )
                    )
                },
                enabled = name.trim().length >= 2 && formSummary.trim().length >= 5
            ) { Text("Save") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FoodEditorDialog(
    initial: CustomFood?,
    onDismiss: () -> Unit,
    onSave: (CustomFood) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: "Indian Meal") }
    var serving by remember { mutableStateOf(initial?.servingSize ?: "1 bowl (150g)") }
    var cal by remember { mutableStateOf(initial?.calories?.toString() ?: "200") }
    var prot by remember { mutableStateOf(initial?.proteinG?.toString() ?: "8.0") }
    var carb by remember { mutableStateOf(initial?.carbsG?.toString() ?: "25.0") }
    var fat by remember { mutableStateOf(initial?.fatG?.toString() ?: "5.0") }
    var fiber by remember { mutableStateOf(initial?.fiberG?.toString() ?: "4.0") }
    var nutrients by remember { mutableStateOf(initial?.keyNutrients?.joinToString(", ") ?: "Protein, Fibre") }
    var diet by remember { mutableStateOf(DietType.fromRaw(initial?.dietType)) }
    var budget by remember { mutableStateOf(initial?.budgetFriendly ?: true) }
    var indian by remember { mutableStateOf(initial?.indianTraditional ?: true) }
    var published by remember { mutableStateOf(initial?.published ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Food Item" else "Edit Food Item") },
        text = {
            LazyColumn(modifier = Modifier.height(380.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item { OutlinedTextField(name, { name = it.take(100) }, label = { Text("Food Name*") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(category, { category = it.take(60) }, label = { Text("Category*") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(serving, { serving = it.take(60) }, label = { Text("Serving Size*") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(cal, { cal = it.filter { c -> c.isDigit() } }, label = { Text("kcal") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        OutlinedTextField(prot, { prot = it }, label = { Text("Prot g") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(carb, { carb = it }, label = { Text("Carbs g") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                        OutlinedTextField(fat, { fat = it }, label = { Text("Fat g") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                        OutlinedTextField(fiber, { fiber = it }, label = { Text("Fibre g") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    }
                }
                item { OutlinedTextField(nutrients, { nutrients = it }, label = { Text("Key nutrients (comma separated)") }, modifier = Modifier.fillMaxWidth()) }
                item {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        DietType.entries.forEach { d -> FilterChip(diet == d, { diet = d }, { Text(d.label) }) }
                    }
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("Budget Friendly"); Switch(budget, { budget = it }) }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("Indian Traditional"); Switch(indian, { indian = it }) }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("Published"); Switch(published, { published = it }) }
                }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        CustomFood(
                            name = name.trim(),
                            category = category.trim().ifBlank { "General" },
                            dietType = diet.name,
                            servingSize = serving.trim().ifBlank { "1 serving" },
                            calories = cal.toLongOrNull() ?: 0L,
                            proteinG = prot.toDoubleOrNull() ?: 0.0,
                            carbsG = carb.toDoubleOrNull() ?: 0.0,
                            fatG = fat.toDoubleOrNull() ?: 0.0,
                            fiberG = fiber.toDoubleOrNull() ?: 0.0,
                            keyNutrients = nutrients.split(",").map { it.trim() }.filter { it.isNotBlank() }.take(16),
                            budgetFriendly = budget,
                            indianTraditional = indian,
                            published = published
                        )
                    )
                },
                enabled = name.trim().length >= 2
            ) { Text("Save") }
        }
    )
}

@Composable
private fun GuideEditorDialog(
    initial: CustomGuide?,
    onDismiss: () -> Unit,
    onSave: (CustomGuide) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: "Recovery") }
    var summary by remember { mutableStateOf(initial?.summary ?: "") }
    var minutes by remember { mutableStateOf(initial?.readMinutes?.toString() ?: "3") }
    var points by remember { mutableStateOf(initial?.keyPoints?.joinToString("\n") ?: "") }
    var safety by remember { mutableStateOf(initial?.safetyNote ?: "Consult a qualified professional when unsure.") }
    var published by remember { mutableStateOf(initial?.published ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Education Guide" else "Edit Education Guide") },
        text = {
            LazyColumn(modifier = Modifier.height(340.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item { OutlinedTextField(title, { title = it.take(120) }, label = { Text("Guide Title*") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(category, { category = it.take(60) }, label = { Text("Category*") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(summary, { summary = it.take(600) }, label = { Text("Summary*") }, minLines = 2, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(minutes, { minutes = it.filter { c -> c.isDigit() } }, label = { Text("Read minutes") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(points, { points = it }, label = { Text("Key Points (one per line)") }, minLines = 3, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(safety, { safety = it.take(400) }, label = { Text("Safety Note*") }, modifier = Modifier.fillMaxWidth()) }
                item { Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("Published"); Switch(published, { published = it }) } }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        CustomGuide(
                            title = title.trim(),
                            category = category.trim().ifBlank { "Wellness" },
                            summary = summary.trim(),
                            readMinutes = (minutes.toLongOrNull() ?: 3L).coerceIn(1L, 60L),
                            keyPoints = points.lines().map { it.trim() }.filter { it.isNotBlank() }.ifEmpty { listOf(summary.trim()) },
                            safetyNote = safety.trim().ifBlank { "Consult a health professional if needed." },
                            published = published
                        )
                    )
                },
                enabled = title.trim().length >= 3 && summary.trim().length >= 5
            ) { Text("Save") }
        }
    )
}
