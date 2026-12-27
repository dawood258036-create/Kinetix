package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Exercise
import com.example.data.model.ExperienceLevel
import com.example.data.model.UserProfile
import com.example.data.model.WorkoutPlan
import com.example.data.model.WorkoutPreference
import com.example.data.seed.SeedWorkouts
import com.example.ui.components.BannerImage
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MetricBadgePill
import com.example.ui.components.MinorSafetyBanner
import com.example.ui.components.SectionHeader

@Composable
fun WorkoutsScreen(
    profile: UserProfile,
    allExercises: List<Exercise>,
    activePlan: WorkoutPlan?,
    onSelectPlan: (WorkoutPlan?) -> Unit,
    onInspectExercise: (Exercise) -> Unit,
    onLogWorkout: (title: String, category: String, duration: Long, exercises: List<String>, calories: Long, effort: Long, notes: String?) -> Unit
) {
    if (activePlan != null) {
        WorkoutSessionScreen(
            plan = activePlan,
            allExercises = allExercises,
            isMinor = profile.isMinor,
            onBack = { onSelectPlan(null) },
            onInspectExercise = onInspectExercise,
            onCompleteWorkout = { completed, effort, notes ->
                onLogWorkout(
                    activePlan.title,
                    if (activePlan.categoryTag.contains("Mobility", true)) "MOBILITY" else activePlan.environment.name,
                    activePlan.durationMinutes.toLong(),
                    completed,
                    activePlan.estimatedCalories.toLong(),
                    effort.toLong(),
                    notes.ifBlank { null }
                )
                onSelectPlan(null)
            }
        )
        return
    }

    var selectedEnv by remember(profile.workoutPreference) {
        mutableStateOf(
            if (profile.preferenceEnum == WorkoutPreference.GYM) WorkoutPreference.GYM
            else WorkoutPreference.HOME
        )
    }
    var selectedTag by remember { mutableStateOf("All") }

    val tags = if (selectedEnv == WorkoutPreference.GYM) {
        listOf("All", "Full Body", "Upper Body", "Lower Body", "Beginner")
    } else {
        listOf("All", "Full Body", "Upper Body", "Lower Body", "Core", "Flexibility & Mobility", "Beginner")
    }

    val filteredPlans = remember(selectedEnv, selectedTag, profile.age) {
        SeedWorkouts.plans.filter { plan ->
            plan.environment == selectedEnv &&
                (!profile.isMinor || plan.minorSafe) &&
                when (selectedTag) {
                    "All" -> true
                    "Beginner" -> plan.difficulty == ExperienceLevel.BEGINNER
                    else -> plan.categoryTag.equals(selectedTag, ignoreCase = true)
                }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Workout Library", style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = "Structured Gym & Home routines with warm-up, cool-down, and safe progressions.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = selectedEnv == WorkoutPreference.HOME,
                    onClick = { selectedEnv = WorkoutPreference.HOME; selectedTag = "All" },
                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                    icon = { Icon(Icons.Filled.Home, null, Modifier.size(16.dp)) },
                    modifier = Modifier.testTag("workout_tab_home")
                ) { Text("Home") }
                SegmentedButton(
                    selected = selectedEnv == WorkoutPreference.GYM,
                    onClick = { selectedEnv = WorkoutPreference.GYM; selectedTag = "All" },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                    icon = { Icon(Icons.Filled.FitnessCenter, null, Modifier.size(16.dp)) },
                    modifier = Modifier.testTag("workout_tab_gym")
                ) { Text("Gym") }
            }
        }

        item {
            BannerImage(
                drawableRes = if (selectedEnv == WorkoutPreference.GYM) R.drawable.img_hero_fitness else R.drawable.img_home_workout,
                contentDescription = "${selectedEnv.label} workouts",
                height = 140.dp
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    MetricBadgePill(
                        text = if (selectedEnv == WorkoutPreference.GYM) "STRENGTH & MACHINES" else "EQUIPMENT-FREE & BODYWEIGHT",
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (selectedEnv == WorkoutPreference.GYM) "Gym Training Plans" else "Home Movement Plans",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                }
            }
        }

        if (profile.isMinor) {
            item { MinorSafetyBanner() }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(tags) { tag ->
                    FilterChip(
                        selected = selectedTag == tag,
                        onClick = { selectedTag = tag },
                        label = { Text(tag) }
                    )
                }
            }
        }

        if (filteredPlans.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No matching workouts",
                    message = "Try switching the filter chip to view available safe routines."
                )
            }
        } else {
            items(filteredPlans, key = { it.id }) { plan ->
                WorkoutPlanCard(plan = plan, onStart = { onSelectPlan(plan) })
            }
        }

        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun WorkoutPlanCard(plan: WorkoutPlan, onStart: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onStart)
            .testTag("workout_card_${plan.id}"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MetricBadgePill(plan.categoryTag)
                    MetricBadgePill(
                        text = plan.difficulty.label,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (plan.minorSafe) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = "Youth safe",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(plan.title, style = MaterialTheme.typography.titleLarge)
            Text(plan.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Filled.Schedule, null, Modifier.size(15.dp), tint = MaterialTheme.colorScheme.primary)
                        Text("${plan.durationMinutes} min", style = MaterialTheme.typography.labelMedium)
                    }
                    Text("${plan.exerciseIds.size} exercises • ${plan.equipmentNeeded}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Button(onClick = onStart, shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Filled.PlayArrow, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Open")
                }
            }
        }
    }
}

@Composable
private fun WorkoutSessionScreen(
    plan: WorkoutPlan,
    allExercises: List<Exercise>,
    isMinor: Boolean,
    onBack: () -> Unit,
    onInspectExercise: (Exercise) -> Unit,
    onCompleteWorkout: (completedNames: List<String>, effort: Int, notes: String) -> Unit
) {
    BackHandler(onBack = onBack)

    val exercises = remember(plan, allExercises) {
        plan.exerciseIds.mapNotNull { id -> allExercises.firstOrNull { it.id == id } }
    }
    val completed = remember { mutableStateListOf<String>() }
    var effortSlider by remember { mutableFloatStateOf(6f) }
    var notes by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("workout_session_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(plan.title, style = MaterialTheme.typography.titleLarge)
                    Text("${plan.durationMinutes} min  •  ${plan.equipmentNeeded}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        if (isMinor) {
            item { MinorSafetyBanner() }
        }

        item {
            Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.primaryContainer) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Warm-Up First", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text(plan.warmUp, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
        }

        item {
            SectionHeader(
                title = "Exercises (${completed.size}/${exercises.size})",
                subtitle = "Tap the eye icon to watch exact animated form before each movement."
            )
        }

        items(exercises, key = { it.id }) { ex ->
            val checked = ex.name in completed
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(
                    containerColor = if (checked) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                    else MaterialTheme.colorScheme.surface
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (checked) completed.remove(ex.name) else completed.add(ex.name)
                        }
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { isNow ->
                            if (isNow) {
                                if (ex.name !in completed) completed.add(ex.name)
                            } else completed.remove(ex.name)
                        }
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ex.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text("${ex.muscleGroup}  •  ${ex.recommendedSetsReps}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(
                        onClick = { onInspectExercise(ex) },
                        modifier = Modifier.testTag("inspect_ex_${ex.id}")
                    ) {
                        Icon(Icons.Filled.Visibility, contentDescription = "Watch form demonstration", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        item {
            Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.tertiaryContainer) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Cool-Down", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onTertiaryContainer)
                    Text(plan.coolDown, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onTertiaryContainer)
                }
            }
        }

        item {
            Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Log Completed Session", style = MaterialTheme.typography.titleMedium)
                    Text("Perceived Effort: ${effortSlider.toInt()} / 10 (Aim for 6–8 steady control)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Slider(value = effortSlider, onValueChange = { effortSlider = it }, valueRange = 1f..10f, steps = 8)
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it.take(400) },
                        label = { Text("Optional session notes (form, energy, mood)") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )
                    Button(
                        onClick = {
                            val list = if (completed.isEmpty()) exercises.map { it.name } else completed.toList()
                            onCompleteWorkout(list, effortSlider.toInt(), notes)
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("complete_workout_log_button")
                    ) {
                        Icon(Icons.Filled.CheckCircle, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Save Workout to History")
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}
