package com.example.ui.screens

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.ExperienceLevel
import com.example.data.model.ThemeMode
import com.example.data.model.UserProfile
import com.example.data.model.WorkoutPreference
import com.example.ui.components.MetricBadgePill
import com.example.ui.components.MinorSafetyBanner
import com.example.ui.components.SafetyDisclaimerCard

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    profile: UserProfile,
    isAdmin: Boolean,
    onSaveProfile: (
        displayName: String,
        age: Long,
        experienceLevel: ExperienceLevel,
        workoutPreference: WorkoutPreference,
        availableEquipment: List<String>,
        fitnessGoals: List<String>,
        heightCm: Double?,
        weightKg: Double?,
        themeMode: ThemeMode,
        restDaysPerWeek: Long,
        dailyWaterTargetMl: Long
    ) -> Unit,
    onThemeModeChanged: (ThemeMode) -> Unit,
    onOpenEducation: () -> Unit,
    onOpenAdmin: () -> Unit
) {
    var name by remember { mutableStateOf(profile.displayName) }
    var ageText by remember { mutableStateOf(profile.age.toString()) }
    var heightText by remember { mutableStateOf(profile.heightCm?.toString() ?: "") }
    var weightText by remember { mutableStateOf(profile.weightKg?.toString() ?: "") }
    var restDaysText by remember { mutableStateOf(profile.restDaysPerWeek.toString()) }
    var waterText by remember { mutableStateOf(profile.dailyWaterTargetMl.toString()) }
    var level by remember { mutableStateOf(profile.levelEnum) }
    var pref by remember { mutableStateOf(profile.preferenceEnum) }
    var theme by remember { mutableStateOf(profile.themeEnum) }

    val equipChoices = listOf("Bodyweight", "Mat", "Dumbbells", "Resistance Bands", "Barbell", "Cable Machine", "Kettlebell", "Pull-Up Bar")
    val goalChoices = listOf("General Fitness", "Strength", "Posture & Mobility", "Endurance", "Healthy Habits", "Stress Relief")
    val selectedEquip = remember { mutableStateListOf<String>().apply { addAll(profile.availableEquipment) } }
    val selectedGoals = remember { mutableStateListOf<String>().apply { addAll(profile.fitnessGoals) } }

    LaunchedEffect(profile.userId, profile.updatedAt) {
        name = profile.displayName
        ageText = profile.age.toString()
        heightText = profile.heightCm?.toString() ?: ""
        weightText = profile.weightKg?.toString() ?: ""
        restDaysText = profile.restDaysPerWeek.toString()
        waterText = profile.dailyWaterTargetMl.toString()
        level = profile.levelEnum
        pref = profile.preferenceEnum
        theme = profile.themeEnum
        selectedEquip.clear(); selectedEquip.addAll(profile.availableEquipment)
        selectedGoals.clear(); selectedGoals.addAll(profile.fitnessGoals)
    }

    val enteredAge = ageText.toLongOrNull() ?: profile.age

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                val logoPreview = if (LocalInspectionMode.current) painterResource(R.drawable.ic_kinetix_logo) else null
                AsyncImage(
                    model = R.drawable.ic_kinetix_logo,
                    contentDescription = "Kinetix logo",
                    placeholder = logoPreview,
                    error = logoPreview,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(profile.displayName.ifBlank { "Kinetix Athlete" }, style = MaterialTheme.typography.headlineSmall)
                    Text("Kinetix  •  Saved locally on this device", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (isAdmin) {
                    MetricBadgePill("ADMIN", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                }
            }
        }

        if (enteredAge < 18L) {
            item { MinorSafetyBanner() }
        }

        // Quick shortcuts: Education & Admin
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilledTonalButton(
                    onClick = onOpenEducation,
                    modifier = Modifier.weight(1f).testTag("profile_education_button")
                ) {
                    Icon(Icons.Filled.MenuBook, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Education")
                }
                if (isAdmin) {
                    FilledTonalButton(
                        onClick = onOpenAdmin,
                        modifier = Modifier.weight(1f).testTag("profile_admin_button")
                    ) {
                        Icon(Icons.Filled.AdminPanelSettings, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Admin Panel")
                    }
                }
            }
        }

        // Personalization Card
        item {
            Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Profile & Personalization", style = MaterialTheme.typography.titleMedium)

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it.take(80) },
                        label = { Text("Display Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = ageText,
                            onValueChange = { ageText = it.filter { c -> c.isDigit() }.take(3) },
                            label = { Text("Age (years)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = waterText,
                            onValueChange = { waterText = it.filter { c -> c.isDigit() }.take(4) },
                            label = { Text("Water goal (ml)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = heightText,
                            onValueChange = { heightText = it.take(6) },
                            label = { Text("Height cm (opt.)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = weightText,
                            onValueChange = { weightText = it.take(6) },
                            label = { Text("Weight kg (opt.)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = restDaysText,
                        onValueChange = { restDaysText = it.filter { c -> c.isDigit() }.take(1) },
                        label = { Text("Planned Rest Days per Week (1–5)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Experience Level", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ExperienceLevel.entries.forEach { lvl ->
                            FilterChip(selected = level == lvl, onClick = { level = lvl }, label = { Text(lvl.label) })
                        }
                    }

                    Text("Workout Preference", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        WorkoutPreference.entries.forEach { p ->
                            FilterChip(selected = pref == p, onClick = { pref = p }, label = { Text(p.label) })
                        }
                    }

                    Text("Available Equipment", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        equipChoices.forEach { item ->
                            val selected = item in selectedEquip
                            FilterChip(
                                selected = selected,
                                onClick = { if (selected) selectedEquip.remove(item) else selectedEquip.add(item) },
                                label = { Text(item) }
                            )
                        }
                    }

                    Text("Personal Fitness Goals", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        goalChoices.forEach { g ->
                            val selected = g in selectedGoals
                            FilterChip(
                                selected = selected,
                                onClick = { if (selected) selectedGoals.remove(g) else selectedGoals.add(g) },
                                label = { Text(g) }
                            )
                        }
                    }

                    Text("App Theme", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = theme == mode,
                                onClick = {
                                    theme = mode
                                    onThemeModeChanged(mode)
                                },
                                label = { Text(mode.label) },
                                modifier = Modifier.testTag("theme_chip_${mode.name.lowercase()}")
                            )
                        }
                    }

                    Button(
                        onClick = {
                            onSaveProfile(
                                name.trim().ifBlank { "Kinetix Athlete" },
                                (ageText.toLongOrNull() ?: 22L).coerceIn(8L, 110L),
                                level,
                                pref,
                                selectedEquip.toList().ifEmpty { listOf("Bodyweight") },
                                selectedGoals.toList().ifEmpty { listOf("General Fitness") },
                                heightText.toDoubleOrNull(),
                                weightText.toDoubleOrNull(),
                                theme,
                                (restDaysText.toLongOrNull() ?: 2L).coerceIn(1L, 5L),
                                (waterText.toLongOrNull() ?: 2500L).coerceIn(500L, 6000L)
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("save_profile_button")
                    ) {
                        Icon(Icons.Filled.Save, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Save Profile Changes")
                    }
                }
            }
        }

        item { SafetyDisclaimerCard() }

        item { Spacer(Modifier.height(12.dp)) }
    }
}
