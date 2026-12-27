package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DietType
import com.example.data.model.FoodItem
import com.example.data.model.MealSlot
import com.example.data.model.MealTemplate
import com.example.data.model.NutrientInfo
import com.example.data.model.SavedMeal
import com.example.data.model.SupplementInfo
import com.example.data.model.ThemeMode
import com.example.data.model.UserProfile
import com.example.data.seed.SeedEducation
import com.example.data.seed.SeedNutrition
import com.example.ui.components.BannerImage
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MetricBadgePill
import com.example.ui.components.MinorSafetyBanner
import com.example.ui.components.SafetyDisclaimerCard
import com.example.ui.components.SectionHeader
import com.example.ui.state.DateUtils

@Composable
fun NutritionScreen(
    profile: UserProfile,
    allFoods: List<FoodItem>,
    todayMeals: List<SavedMeal>,
    onAddMeal: (SavedMeal) -> Unit,
    onDeleteMeal: (String) -> Unit
) {
    var tabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Foods", "Nutrients", "Meal Planner", "Supplements")
    val isDark = when (profile.themeEnum) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    var selectedFood by remember { mutableStateOf<FoodItem?>(null) }
    var selectedNutrient by remember { mutableStateOf<NutrientInfo?>(null) }
    var selectedSupplement by remember { mutableStateOf<SupplementInfo?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        ScrollableTabRow(
            selectedTabIndex = tabIndex,
            edgePadding = 12.dp,
            containerColor = MaterialTheme.colorScheme.background
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = tabIndex == idx,
                    onClick = { tabIndex = idx },
                    text = { Text(label) },
                    modifier = Modifier.testTag("nutrition_tab_$idx")
                )
            }
        }

        when (tabIndex) {
            0 -> FoodsTab(
                foods = allFoods,
                onSelectFood = { selectedFood = it },
                onQuickAddFood = { food, slot ->
                    onAddMeal(
                        SavedMeal(
                            dateKey = DateUtils.todayKey(),
                            mealSlot = slot.name,
                            mealName = food.name,
                            calories = food.calories.toLong(),
                            proteinG = food.proteinG,
                            carbsG = food.carbsG,
                            fatG = food.fatG,
                            fiberG = food.fiberG,
                            dietType = food.dietType.name
                        )
                    )
                }
            )
            1 -> NutrientsTab(
                nutrients = SeedNutrition.nutrients,
                onSelectNutrient = { selectedNutrient = it }
            )
            2 -> MealPlannerTab(
                todayMeals = todayMeals,
                onAddTemplate = { tmpl ->
                    onAddMeal(
                        SavedMeal(
                            dateKey = DateUtils.todayKey(),
                            mealSlot = tmpl.slot.name,
                            mealName = tmpl.name,
                            calories = tmpl.calories.toLong(),
                            proteinG = tmpl.proteinG,
                            carbsG = tmpl.carbsG,
                            fatG = tmpl.fatG,
                            fiberG = tmpl.fiberG,
                            dietType = tmpl.dietType.name
                        )
                    )
                },
                onDeleteMeal = onDeleteMeal
            )
            3 -> SupplementsTab(
                isMinor = profile.isMinor,
                isDark = isDark,
                supplements = SeedEducation.supplements,
                onSelectSupplement = { selectedSupplement = it }
            )
        }
    }

    // Food Detail Dialog
    selectedFood?.let { food ->
        FoodDetailDialog(
            food = food,
            onDismiss = { selectedFood = null },
            onAddToSlot = { slot ->
                onAddMeal(
                    SavedMeal(
                        dateKey = DateUtils.todayKey(),
                        mealSlot = slot.name,
                        mealName = food.name,
                        calories = food.calories.toLong(),
                        proteinG = food.proteinG,
                        carbsG = food.carbsG,
                        fatG = food.fatG,
                        fiberG = food.fiberG,
                        dietType = food.dietType.name
                    )
                )
                selectedFood = null
            }
        )
    }

    // Nutrient Detail Dialog
    selectedNutrient?.let { n ->
        AlertDialog(
            onDismissRequest = { selectedNutrient = null },
            title = { Text("${n.name} (${n.group})") },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { Text("Body Function", style = MaterialTheme.typography.labelLarge); Text(n.bodyFunction, style = MaterialTheme.typography.bodySmall) }
                    item { Text("Why It Matters", style = MaterialTheme.typography.labelLarge); Text(n.whyImportant, style = MaterialTheme.typography.bodySmall) }
                    item { Text("Natural Food Sources", style = MaterialTheme.typography.labelLarge); Text(n.naturalSources.joinToString(", "), style = MaterialTheme.typography.bodySmall) }
                    item { Text("Possible Deficiency Signs", style = MaterialTheme.typography.labelLarge); Text(n.deficiencySigns.joinToString(" • "), style = MaterialTheme.typography.bodySmall) }
                    item {
                        Text("General Recommended Intake by Age", style = MaterialTheme.typography.labelLarge)
                        n.intakeByAge.forEach { (ageGrp, valText) ->
                            Text("• $ageGrp: $valText", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { selectedNutrient = null }) { Text("Close") } }
        )
    }

    // Supplement Detail Dialog (Strict minor protection)
    selectedSupplement?.let { sup ->
        AlertDialog(
            onDismissRequest = { selectedSupplement = null },
            title = { Text(sup.name) },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { Text("Purpose", style = MaterialTheme.typography.labelLarge); Text(sup.purpose, style = MaterialTheme.typography.bodySmall) }
                    item { Text("Whole-Food Sources First", style = MaterialTheme.typography.labelLarge); Text(sup.naturalSources.joinToString(", "), style = MaterialTheme.typography.bodySmall) }
                    item {
                        if (profile.isMinor) {
                            Surface(color = MaterialTheme.colorScheme.errorContainer, shape = MaterialTheme.shapes.small) {
                                Text(sup.minorGuidance, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(10.dp))
                            }
                        } else {
                            Text("Evidence Note (Adults)", style = MaterialTheme.typography.labelLarge)
                            Text(sup.adultEvidenceSummary, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    item { Text("Potential Risks", style = MaterialTheme.typography.labelLarge); sup.potentialRisks.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) } }
                    item { Text("When to Consult a Professional", style = MaterialTheme.typography.labelLarge); Text(sup.whenToSeekAdvice, style = MaterialTheme.typography.bodySmall) }
                }
            },
            confirmButton = { TextButton(onClick = { selectedSupplement = null }) { Text("Understood") } }
        )
    }
}

@Composable
private fun FoodsTab(
    foods: List<FoodItem>,
    onSelectFood: (FoodItem) -> Unit,
    onQuickAddFood: (FoodItem, MealSlot) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("All") }
    val filters = listOf("All", "Indian", "Veg", "Non-Veg", "Budget", "High Protein")

    val filtered = remember(foods, query, filter) {
        foods.filter { f ->
            val matchesFilter = when (filter) {
                "Indian" -> f.indianTraditional
                "Veg" -> f.dietType == DietType.VEG || f.dietType == DietType.VEGAN
                "Non-Veg" -> f.dietType == DietType.NON_VEG || f.dietType == DietType.EGGETARIAN
                "Budget" -> f.budgetFriendly
                "High Protein" -> f.proteinRich
                else -> true
            }
            val q = query.trim()
            matchesFilter && (q.isEmpty() || f.name.contains(q, true) || f.category.contains(q, true))
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            BannerImage(drawableRes = R.drawable.img_nutrition_indian, contentDescription = "Balanced Indian thali", height = 148.dp) {
                Column(modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                    MetricBadgePill("INDIAN & EVERYDAY FOODS", MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.onPrimary)
                    Spacer(Modifier.height(4.dp))
                    Text("Food & Nutrition Database", style = MaterialTheme.typography.titleLarge, color = Color.White)
                }
            }
        }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search dal, paneer, roti, eggs, rajma...") },
                leadingIcon = { Icon(Icons.Filled.Search, null) },
                trailingIcon = {
                    if (query.isNotEmpty()) IconButton(onClick = { query = "" }) { Icon(Icons.Filled.Close, "Clear") }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filters) { f ->
                    FilterChip(selected = filter == f, onClick = { filter = f }, label = { Text(f) })
                }
            }
        }
        items(filtered, key = { it.id }) { food ->
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onSelectFood(food) },
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(food.name, style = MaterialTheme.typography.titleSmall)
                        Text("${food.servingSize}  •  ${food.dietType.label}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            "${food.calories} kcal  |  P ${food.proteinG}g • C ${food.carbsG}g • F ${food.fatG}g • Fibre ${food.fiberG}g",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = { onQuickAddFood(food, MealSlot.LUNCH) }) {
                        Icon(Icons.Filled.Add, contentDescription = "Add to meal plan", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
private fun NutrientsTab(nutrients: List<NutrientInfo>, onSelectNutrient: (NutrientInfo) -> Unit) {
    var group by remember { mutableStateOf("All") }
    val filtered = remember(nutrients, group) {
        if (group == "All") nutrients else nutrients.filter { it.group.equals(group, true) }
    }
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SectionHeader(
                title = "15 Essential Nutrients",
                subtitle = "Tap any nutrient for body role, natural sources, deficiency signs, and age-based reference ranges."
            )
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("All", "Macronutrient", "Mineral", "Vitamin")) { g ->
                    FilterChip(selected = group == g, onClick = { group = g }, label = { Text(g) })
                }
            }
        }
        items(filtered, key = { it.id }) { n ->
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onSelectNutrient(n) },
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(n.name, style = MaterialTheme.typography.titleMedium)
                        MetricBadgePill(n.group)
                    }
                    Text(n.bodyFunction, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                    Text("Sources: ${n.naturalSources.take(4).joinToString(", ")}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
private fun MealPlannerTab(
    todayMeals: List<SavedMeal>,
    onAddTemplate: (MealTemplate) -> Unit,
    onDeleteMeal: (String) -> Unit
) {
    var slotFilter by remember { mutableStateOf("All") }
    val totalCal = todayMeals.sumOf { it.calories.toInt() }
    val totalP = todayMeals.sumOf { it.proteinG }
    val totalC = todayMeals.sumOf { it.carbsG }
    val totalF = todayMeals.sumOf { it.fatG }
    val totalFib = todayMeals.sumOf { it.fiberG }

    val templates = remember(slotFilter) {
        if (slotFilter == "All") SeedNutrition.mealTemplates
        else SeedNutrition.mealTemplates.filter { it.slot.label == slotFilter }
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Today's Balanced Meal Summary", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        MacroMini("Calories", "$totalCal kcal")
                        MacroMini("Protein", "${"%.1f".format(totalP)}g")
                        MacroMini("Carbs", "${"%.0f".format(totalC)}g")
                        MacroMini("Fat", "${"%.0f".format(totalF)}g")
                        MacroMini("Fibre", "${"%.0f".format(totalFib)}g")
                    }
                }
            }
        }

        if (todayMeals.isNotEmpty()) {
            item { SectionHeader(title = "Logged Today (${todayMeals.size})") }
            items(todayMeals, key = { it.id }) { meal ->
                Card(shape = MaterialTheme.shapes.medium, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(meal.mealName, style = MaterialTheme.typography.titleSmall)
                            Text("${MealSlot.fromRaw(meal.mealSlot).label}  •  ${meal.calories} kcal  •  P ${"%.1f".format(meal.proteinG)}g", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { onDeleteMeal(meal.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Remove meal", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        } else {
            item {
                EmptyStateCard(
                    title = "No meals planned for today",
                    message = "Tap Add on any balanced Indian, budget-friendly, or high-protein meal below."
                )
            }
        }

        item { SectionHeader(title = "Balanced Meal Ideas") }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("All", "Breakfast", "Lunch", "Evening Snack", "Dinner")) { s ->
                    FilterChip(selected = slotFilter == s, onClick = { slotFilter = s }, label = { Text(s) })
                }
            }
        }
        items(templates, key = { it.id }) { tmpl ->
            Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MetricBadgePill(tmpl.slot.label)
                        MetricBadgePill(tmpl.dietType.label, MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.colorScheme.onSurface)
                        if (tmpl.budgetFriendly) MetricBadgePill("Budget", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                    }
                    Text(tmpl.name, style = MaterialTheme.typography.titleMedium)
                    Text(tmpl.ingredients.joinToString(" • "), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("${tmpl.calories} kcal  •  P ${tmpl.proteinG}g  •  Fibre ${tmpl.fiberG}g", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Button(onClick = { onAddTemplate(tmpl) }) {
                            Icon(Icons.Filled.Add, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Add")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SupplementsTab(
    isMinor: Boolean,
    isDark: Boolean,
    supplements: List<SupplementInfo>,
    onSelectSupplement: (SupplementInfo) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            BannerImage(drawableRes = R.drawable.img_recovery_wellness, contentDescription = "Whole-food wellness", height = 136.dp) {
                Column(modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                    MetricBadgePill("FOOD-FIRST EDUCATION", MaterialTheme.colorScheme.tertiary, Color.White)
                    Spacer(Modifier.height(4.dp))
                    Text("Vitamins & Supplements Guide", style = MaterialTheme.typography.titleLarge, color = Color.White)
                }
            }
        }
        if (isMinor) {
            item { MinorSafetyBanner(isDark = isDark) }
        }
        item {
            SafetyDisclaimerCard(
                text = "Kinetix never automatically recommends supplements or encourages unnecessary pills. Whole foods come first. No supplement dosages are shown for users under 18."
            )
        }
        items(supplements, key = { it.id }) { sup ->
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onSelectSupplement(sup) },
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = if (isMinor) Icons.Filled.Shield else Icons.Filled.HealthAndSafety,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(sup.name, style = MaterialTheme.typography.titleSmall)
                        Text(sup.purpose, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                        Text("Natural sources: ${sup.naturalSources.take(3).joinToString(", ")}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
private fun MacroMini(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onPrimaryContainer)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FoodDetailDialog(
    food: FoodItem,
    onDismiss: () -> Unit,
    onAddToSlot: (MealSlot) -> Unit
) {
    var chosenSlot by remember { mutableStateOf(MealSlot.LUNCH) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(food.name) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("${food.servingSize}  •  ${food.dietType.label}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Calories: ${food.calories} kcal\nProtein: ${food.proteinG}g  |  Carbs: ${food.carbsG}g\nHealthy Fat: ${food.fatG}g  |  Dietary Fibre: ${food.fiberG}g", style = MaterialTheme.typography.bodyMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    food.keyNutrients.forEach { MetricBadgePill(it) }
                }
                Text("Add to today's slot:", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MealSlot.entries.forEach { slot ->
                        FilterChip(selected = chosenSlot == slot, onClick = { chosenSlot = slot }, label = { Text(slot.label) })
                    }
                }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Close") } },
        confirmButton = { Button(onClick = { onAddToSlot(chosenSlot) }) { Text("Add to Plan") } }
    )
}
