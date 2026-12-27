package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Exercise
import com.example.data.model.UserProfile
import com.example.data.model.WorkoutPreference
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ExerciseDemonstrationPlayer
import com.example.ui.components.MetricBadgePill
import com.example.ui.components.MinorSafetyBanner

@Composable
fun ExercisesScreen(
    profile: UserProfile,
    allExercises: List<Exercise>,
    selectedExercise: Exercise?,
    onSelectExercise: (Exercise?) -> Unit
) {
    if (selectedExercise != null) {
        ExerciseDetailScreen(
            exercise = selectedExercise,
            isMinor = profile.isMinor,
            onBack = { onSelectExercise(null) }
        )
        return
    }

    var searchQuery by remember { mutableStateOf("") }
    var envFilter by remember { mutableStateOf("All") }
    var muscleFilter by remember { mutableStateOf("All") }

    val muscleGroups = listOf(
        "All", "Chest", "Back", "Shoulders", "Biceps", "Triceps",
        "Forearms", "Legs", "Abs & Core", "Full Body", "Upper Body", "Lower Body", "Mobility"
    )

    val filtered = remember(allExercises, searchQuery, envFilter, muscleFilter) {
        allExercises.filter { ex ->
            val matchesEnv = when (envFilter) {
                "Gym" -> ex.environment == WorkoutPreference.GYM || ex.environment == WorkoutPreference.BOTH
                "Home" -> ex.environment == WorkoutPreference.HOME || ex.environment == WorkoutPreference.BOTH
                else -> true
            }
            val matchesMuscle = muscleFilter == "All" || ex.muscleGroup.equals(muscleFilter, ignoreCase = true)
            val q = searchQuery.trim()
            val matchesSearch = q.isEmpty() ||
                ex.name.contains(q, ignoreCase = true) ||
                ex.muscleGroup.contains(q, ignoreCase = true) ||
                ex.equipment.contains(q, ignoreCase = true)
            matchesEnv && matchesMuscle && matchesSearch
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Exercise Form Library", style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = "Tap any exercise for animated demonstrations, posture lines, breathing cues & safety rules.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search exercises, muscles, or equipment") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("exercise_search_input")
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("All", "Gym", "Home")) { env ->
                    FilterChip(
                        selected = envFilter == env,
                        onClick = { envFilter = env },
                        label = { Text(env) }
                    )
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(muscleGroups) { group ->
                    FilterChip(
                        selected = muscleFilter == group,
                        onClick = { muscleFilter = group },
                        label = { Text(group) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No exercises found",
                    message = "Clear your search or choose another muscle group filter."
                )
            }
        } else {
            items(filtered, key = { it.id }) { ex ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectExercise(ex) }
                        .testTag("exercise_card_${ex.id}"),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayCircle,
                                contentDescription = "Animated demo",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = ex.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (ex.isCustomAdminItem) {
                                    MetricBadgePill("NEW", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                                }
                            }
                            Text(
                                text = "${ex.muscleGroup}  •  ${ex.environment.label}  •  ${ex.equipment}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = ex.formSummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(8.dp)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExerciseDetailScreen(
    exercise: Exercise,
    isMinor: Boolean,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("exercise_detail_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(exercise.name, style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "${exercise.muscleGroup}  •  ${exercise.difficulty.label}  •  ${exercise.equipment}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (isMinor && !exercise.minorSafe) {
            item {
                MinorSafetyBanner()
                Spacer(Modifier.height(6.dp))
                Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.errorContainer) {
                    Text(
                        text = "Adult/Supervised Only: For users under 18, please use the beginner bodyweight modification shown below instead of heavy loaded variations.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        // Animated biomechanical demonstration player
        item {
            ExerciseDemonstrationPlayer(
                archetype = exercise.animationType,
                exerciseName = exercise.name,
                exerciseId = exercise.id,
                videoUri = exercise.videoUri
            )
        }

        // Targeted Muscles & Suggested Tempo
        item {
            Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Targeted Muscles & Prescription", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        exercise.targetedMuscles.forEach { muscle ->
                            MetricBadgePill(muscle)
                        }
                    }
                    Text("Suggested starting volume: ${exercise.recommendedSetsReps}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // Starting Position
        item {
            InfoSectionCard(
                title = "Correct Starting Position",
                body = exercise.startingPosition,
                icon = Icons.Filled.CheckCircle
            )
        }

        // Step-by-Step Instructions
        item {
            BulletListCard(
                title = "Step-by-Step Form Instructions",
                items = exercise.steps,
                numbered = true,
                tint = MaterialTheme.colorScheme.primary
            )
        }

        // Posture Cues & Breathing
        item {
            BulletListCard(
                title = "Proper Posture Indicators",
                items = exercise.postureCues,
                numbered = false,
                tint = MaterialTheme.colorScheme.primary
            )
        }

        item {
            InfoSectionCard(
                title = "Breathing Technique",
                body = exercise.breathing,
                icon = Icons.Filled.Air
            )
        }

        // Common Mistakes (Clearly labeled Avoid)
        item {
            Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.Warning, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                        Text("Common Mistakes to Avoid", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.error)
                    }
                    exercise.commonMistakes.forEach { mistake ->
                        Text("✕  $mistake", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }

        // Safety Precautions & Beginner Modification
        item {
            BulletListCard(
                title = "Safety Precautions",
                items = exercise.safetyNotes,
                numbered = false,
                tint = MaterialTheme.colorScheme.tertiary
            )
        }

        item {
            InfoSectionCard(
                title = "Beginner-Friendly Modification",
                body = exercise.beginnerModification,
                icon = Icons.Filled.Shield
            )
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun InfoSectionCard(title: String, body: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Text(title, style = MaterialTheme.typography.titleSmall)
            }
            Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun BulletListCard(title: String, items: List<String>, numbered: Boolean, tint: androidx.compose.ui.graphics.Color) {
    Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            items.forEachIndexed { idx, line ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                    Text(
                        text = if (numbered) "${idx + 1}." else "•",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = tint
                    )
                    Text(line, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
