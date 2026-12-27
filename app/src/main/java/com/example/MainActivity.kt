package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.local.VitalFormRepository
import com.example.data.model.Exercise
import com.example.data.model.WorkoutPlan
import com.example.data.preferences.ThemePreferences
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.EducationScreen
import com.example.ui.screens.ExerciseDetailScreen
import com.example.ui.screens.ExercisesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NutritionScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.WorkoutsScreen
import com.example.ui.state.MainTab
import com.example.ui.state.UiState
import com.example.ui.theme.VitalFormTheme
import com.example.ui.viewmodel.VitalFormViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val prefs = remember { ThemePreferences(context.applicationContext) }
            val localTheme by prefs.themeModeFlow.collectAsStateWithLifecycle(initialValue = "SYSTEM")
            VitalFormTheme(darkThemeOverride = localTheme) {
                AppContent(
                    onPersistLocalTheme = { mode, scope ->
                        scope.launch { prefs.setThemeMode(mode) }
                    }
                )
            }
        }
    }
}

@Composable
private fun AppContent(
    onPersistLocalTheme: (String, kotlinx.coroutines.CoroutineScope) -> Unit
) {
    val scope = rememberCoroutineScope()
    val viewModel: VitalFormViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                VitalFormViewModel(
                    repository = VitalFormRepository(app)
                )
            }
        }
    )
    VitalFormMainShell(
        viewModel = viewModel,
        onThemeModeChanged = { mode ->
            onPersistLocalTheme(mode.name, scope)
            viewModel.updateThemeOverride(mode)
        }
    )
}

@Composable
private fun VitalFormMainShell(
    viewModel: VitalFormViewModel,
    onThemeModeChanged: (com.example.data.model.ThemeMode) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.snackbarMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val profile by viewModel.currentUserProfile.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val todayMetric by viewModel.todayMetric.collectAsStateWithLifecycle()
    val dailyMetricsState by viewModel.dailyMetricsState.collectAsStateWithLifecycle()
    val workoutLogsState by viewModel.workoutLogsState.collectAsStateWithLifecycle()
    val journalState by viewModel.journalState.collectAsStateWithLifecycle()
    val todayMeals by viewModel.todayMeals.collectAsStateWithLifecycle()
    val recommendedWorkouts by viewModel.recommendedWorkouts.collectAsStateWithLifecycle()
    val allExercises by viewModel.allExercises.collectAsStateWithLifecycle()
    val allFoods by viewModel.allFoods.collectAsStateWithLifecycle()
    val allGuides by viewModel.allGuides.collectAsStateWithLifecycle()
    val stats by viewModel.milestoneStats.collectAsStateWithLifecycle()
    val customExercisesState by viewModel.customExercisesState.collectAsStateWithLifecycle()
    val customFoodsState by viewModel.customFoodsState.collectAsStateWithLifecycle()
    val customGuidesState by viewModel.customGuidesState.collectAsStateWithLifecycle()
    val errorLogsState by viewModel.errorLogsState.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(MainTab.HOME) }
    var activePlan by remember { mutableStateOf<WorkoutPlan?>(null) }
    var activeExercise by remember { mutableStateOf<Exercise?>(null) }
    var showEducation by remember { mutableStateOf(false) }
    var showAdmin by remember { mutableStateOf(false) }

    val allMetrics = (dailyMetricsState as? UiState.Success)?.data.orEmpty()
    val workoutLogs = (workoutLogsState as? UiState.Success)?.data.orEmpty()
    val journals = (journalState as? UiState.Success)?.data.orEmpty()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp
        val isSubScreenOpen = showEducation || showAdmin || (activeExercise != null && currentTab != MainTab.EXERCISES)

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail && !isSubScreenOpen) {
                    NavigationBar(windowInsets = WindowInsets.navigationBars) {
                        MainTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    activePlan = null
                                    activeExercise = null
                                    currentTab = tab
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                        modifier = Modifier.size(21.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && !isSubScreenOpen) {
                    NavigationRail(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
                        MainTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    activePlan = null
                                    activeExercise = null
                                    currentTab = tab
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when {
                        showAdmin -> AdminScreen(
                            isAdmin = isAdmin,
                            customExercises = (customExercisesState as? UiState.Success)?.data.orEmpty(),
                            customFoods = (customFoodsState as? UiState.Success)?.data.orEmpty(),
                            customGuides = (customGuidesState as? UiState.Success)?.data.orEmpty(),
                            errorLogs = (errorLogsState as? UiState.Success)?.data.orEmpty(),
                            onBack = { showAdmin = false },
                            onSaveExercise = viewModel::saveCustomExercise,
                            onDeleteExercise = viewModel::deleteCustomExercise,
                            onSaveFood = viewModel::saveCustomFood,
                            onDeleteFood = viewModel::deleteCustomFood,
                            onSaveGuide = viewModel::saveCustomGuide,
                            onDeleteGuide = viewModel::deleteCustomGuide,
                            onResolveError = viewModel::resolveErrorLog,
                            onDeleteError = viewModel::deleteErrorLog
                        )
                        showEducation -> EducationScreen(
                            guides = allGuides,
                            onBack = { showEducation = false }
                        )
                        activeExercise != null && currentTab != MainTab.EXERCISES -> ExerciseDetailScreen(
                            exercise = activeExercise!!,
                            isMinor = profile.isMinor,
                            onBack = { activeExercise = null }
                        )
                        currentTab == MainTab.HOME -> HomeScreen(
                            profile = profile,
                            todayMetric = todayMetric,
                            recommendedWorkouts = recommendedWorkouts,
                            todayMeals = todayMeals,
                            stats = stats,
                            isAdmin = isAdmin,
                            onQuickAddWater = { viewModel.quickAddWater(250L) },
                            onStartWorkout = { plan ->
                                activePlan = plan
                                currentTab = MainTab.WORKOUTS
                            },
                            onOpenNutrition = { currentTab = MainTab.NUTRITION },
                            onOpenEducation = { showEducation = true },
                            onOpenExercises = { currentTab = MainTab.EXERCISES },
                            onOpenProgress = { currentTab = MainTab.PROGRESS },
                            onOpenAdmin = { showAdmin = true }
                        )
                        currentTab == MainTab.WORKOUTS -> WorkoutsScreen(
                            profile = profile,
                            allExercises = allExercises,
                            activePlan = activePlan,
                            onSelectPlan = { activePlan = it },
                            onInspectExercise = { ex -> activeExercise = ex },
                            onLogWorkout = viewModel::logWorkout
                        )
                        currentTab == MainTab.EXERCISES -> ExercisesScreen(
                            profile = profile,
                            allExercises = allExercises,
                            selectedExercise = activeExercise,
                            onSelectExercise = { activeExercise = it }
                        )
                        currentTab == MainTab.NUTRITION -> NutritionScreen(
                            profile = profile,
                            allFoods = allFoods,
                            todayMeals = todayMeals,
                            onAddMeal = viewModel::addMealToPlanner,
                            onDeleteMeal = viewModel::deleteSavedMeal
                        )
                        currentTab == MainTab.PROGRESS -> ProgressScreen(
                            todayMetric = todayMetric,
                            allMetrics = allMetrics,
                            workoutLogs = workoutLogs,
                            journalEntries = journals,
                            stats = stats,
                            onSaveDailyMetric = viewModel::saveDailyMetric,
                            onDeleteWorkoutLog = viewModel::deleteWorkoutLog,
                            onAddJournalEntry = viewModel::addJournalEntry,
                            onDeleteJournalEntry = viewModel::deleteJournalEntry,
                            onOpenEducation = { showEducation = true }
                        )
                        currentTab == MainTab.PROFILE -> ProfileScreen(
                            profile = profile,
                            isAdmin = isAdmin,
                            onSaveProfile = { name, age, lvl, pref, eq, goals, h, w, th, rest, water ->
                                onThemeModeChanged(th)
                                viewModel.saveProfile(name, age, lvl, pref, eq, goals, h, w, th, rest, water)
                            },
                            onThemeModeChanged = onThemeModeChanged,
                            onOpenEducation = { showEducation = true },
                            onOpenAdmin = { showAdmin = true }
                        )
                    }
                }
            }
        }
    }
}
