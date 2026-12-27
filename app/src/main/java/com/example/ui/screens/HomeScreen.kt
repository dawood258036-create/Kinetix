package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.DailyMetric
import com.example.data.model.SavedMeal
import com.example.data.model.ThemeMode
import com.example.data.model.UserProfile
import com.example.data.model.WorkoutPlan
import com.example.ui.components.BannerImage
import com.example.ui.components.MetricBadgePill
import com.example.ui.components.MinorSafetyBanner
import com.example.ui.components.SafetyDisclaimerCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.VitalStatRing
import com.example.ui.state.DateUtils
import com.example.ui.viewmodel.MilestoneStats

@Composable
fun HomeScreen(
    profile: UserProfile,
    todayMetric: DailyMetric,
    recommendedWorkouts: List<WorkoutPlan>,
    todayMeals: List<SavedMeal>,
    stats: MilestoneStats,
    isAdmin: Boolean,
    onQuickAddWater: () -> Unit,
    onStartWorkout: (WorkoutPlan) -> Unit,
    onOpenNutrition: () -> Unit,
    onOpenEducation: () -> Unit,
    onOpenExercises: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenAdmin: () -> Unit
) {
    val isDark = when (profile.themeEnum) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val featuredPlan = recommendedWorkouts.firstOrNull()
    val waterTarget = profile.dailyWaterTargetMl.coerceAtLeast(500L)
    val totalCalories = todayMeals.sumOf { it.calories.toInt() }
    val totalProtein = todayMeals.sumOf { it.proteinG }
    val needsRestReminder = stats.activeDaysCount >= (7 - profile.restDaysPerWeek.toInt()).coerceAtLeast(4) && !todayMetric.restDay

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Greeting Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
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
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "KINETIX  •  ${DateUtils.formatDisplayDate(DateUtils.todayKey()).uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Welcome, ${profile.displayName.substringBefore(' ')}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${profile.levelEnum.label}  •  ${profile.preferenceEnum.label} focus",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (isAdmin) {
                    FilledTonalButton(
                        onClick = onOpenAdmin,
                        modifier = Modifier.testTag("home_admin_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AdminPanelSettings,
                            contentDescription = "Open Admin Panel",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Admin")
                    }
                }
            }
        }

        // Minor Safety Banner
        if (profile.isMinor) {
            item { MinorSafetyBanner(isDark = isDark) }
        }

        // Rest-Day Reminder Card
        if (needsRestReminder) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.tertiaryContainer
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SelfImprovement,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(24.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Recovery Reminder",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                text = "You've stayed very consistent this week. Consider logging a light mobility or rest day today.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }
        }

        // Featured Personalized Workout Hero Card
        if (featuredPlan != null) {
            item {
                BannerImage(
                    drawableRes = if (featuredPlan.environment.name == "GYM") R.drawable.img_hero_fitness else R.drawable.img_home_workout,
                    contentDescription = featuredPlan.title,
                    height = 198.dp,
                    modifier = Modifier.clickable { onStartWorkout(featuredPlan) }
                ) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            MetricBadgePill(
                                text = "RECOMMENDED",
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = Color.White
                            )
                            MetricBadgePill(
                                text = "${featuredPlan.durationMinutes} min",
                                containerColor = Color.White.copy(alpha = 0.22f),
                                contentColor = Color.White
                            )
                        }
                        Text(
                            text = featuredPlan.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            maxLines = 2
                        )
                        Text(
                            text = featuredPlan.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Button(
                            onClick = { onStartWorkout(featuredPlan) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("start_featured_workout_button")
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Start Session")
                        }
                    }
                }
            }
        }

        // Daily Vital Rings Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionHeader(
                        title = "Today's Snapshot",
                        actionLabel = "Log",
                        onActionClick = onOpenProgress
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        VitalStatRing(
                            progress = todayMetric.steps / 8000f,
                            valueText = "${todayMetric.steps}",
                            label = "Steps",
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                        VitalStatRing(
                            progress = todayMetric.waterMl.toFloat() / waterTarget.toFloat(),
                            valueText = "${todayMetric.waterMl / 1000.0}".take(3) + "L",
                            label = "Hydration",
                            color = MaterialTheme.colorScheme.tertiary,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                        VitalStatRing(
                            progress = (todayMetric.sleepHours / 8.0).toFloat(),
                            valueText = "${todayMetric.sleepHours}h",
                            label = "Sleep",
                            color = MaterialTheme.colorScheme.secondary,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilledTonalButton(
                            onClick = onQuickAddWater,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_add_water_button")
                        ) {
                            Icon(Icons.Filled.WaterDrop, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("+250ml Water")
                        }
                        FilledTonalButton(
                            onClick = onOpenNutrition,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Restaurant, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Meal Plan")
                        }
                    }
                }
            }
        }

        // Personalized Recommendations Row
        item {
            SectionHeader(
                title = "Picked For You",
                subtitle = if (profile.isMinor) "Youth-safe bodyweight & guided routines" else "Matched to ${profile.levelEnum.label} • ${profile.preferenceEnum.label}"
            )
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(recommendedWorkouts, key = { it.id }) { plan ->
                    Card(
                        modifier = Modifier
                            .width(230.dp)
                            .clickable { onStartWorkout(plan) },
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                MetricBadgePill(
                                    text = plan.environment.label,
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "${plan.durationMinutes} min",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = plan.title,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${plan.exerciseIds.size} exercises  •  ${plan.difficulty.label}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Nutrition Summary Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenNutrition() },
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Today's Logged Nutrition", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = if (todayMeals.isEmpty()) "No meals logged yet — explore dal, roti, paneer & balanced templates."
                            else "$totalCalories kcal  •  ${"%.1f".format(totalProtein)}g protein (${todayMeals.size} meals)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Add meal",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }

        // Quick Explore Grid (Exercises & Wellness Education)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionCard(
                    title = "Form Library",
                    subtitle = "30+ animated guides",
                    icon = Icons.Filled.DirectionsWalk,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    onClick = onOpenExercises,
                    modifier = Modifier.weight(1f)
                )
                QuickActionCard(
                    title = "Wellness Guides",
                    subtitle = "Sleep, safety & habits",
                    icon = Icons.Filled.MenuBook,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    onClick = onOpenEducation,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Compact Milestones Strip
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    MiniStat(Icons.Filled.LocalFireDepartment, "${stats.totalWorkouts}", "Workouts")
                    MiniStat(Icons.Filled.Bedtime, "${stats.restDaysLogged}", "Rest Days")
                    MiniStat(Icons.Filled.WaterDrop, "${stats.hydrationDays}", "Hydrated Days")
                }
            }
        }

        item { SafetyDisclaimerCard() }
        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    containerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(22.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun MiniStat(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
