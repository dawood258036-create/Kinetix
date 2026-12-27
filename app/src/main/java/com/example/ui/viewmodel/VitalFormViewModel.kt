package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.LOCAL_USER_ID
import com.example.data.local.VitalFormRepository
import com.example.data.model.AnimationArchetype
import com.example.data.model.AppErrorLog
import com.example.data.model.CustomExercise
import com.example.data.model.CustomFood
import com.example.data.model.CustomGuide
import com.example.data.model.DailyMetric
import com.example.data.model.DietType
import com.example.data.model.EducationGuide
import com.example.data.model.ErrorSeverity
import com.example.data.model.Exercise
import com.example.data.model.ExperienceLevel
import com.example.data.model.FoodItem
import com.example.data.model.JournalEntry
import com.example.data.model.SavedMeal
import com.example.data.model.ThemeMode
import com.example.data.model.UserProfile
import com.example.data.model.WorkoutLog
import com.example.data.model.WorkoutPlan
import com.example.data.model.WorkoutPreference
import com.example.data.seed.SeedEducation
import com.example.data.seed.SeedExercises
import com.example.data.seed.SeedNutrition
import com.example.data.seed.SeedWorkouts
import com.example.ui.state.DateUtils
import com.example.ui.state.UiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class VitalFormViewModel(
    private val repository: VitalFormRepository
) : ViewModel() {

    val currentUserId: String = LOCAL_USER_ID
    val isAdmin: StateFlow<Boolean> = MutableStateFlow(true).asStateFlow()

    private val _snackbarMessage = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val snackbarMessage = _snackbarMessage.asSharedFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private fun <T> Flow<T>.toUiState(tag: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w("VitalFormVM", "Error observing $tag", error)
                emit(UiState.Error(error.message ?: "Failed to load $tag"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val profileState: StateFlow<UiState<UserProfile?>> =
        repository.observeProfile().toUiState("profile")

    val workoutLogsState: StateFlow<UiState<List<WorkoutLog>>> =
        repository.observeWorkoutLogs().toUiState("workout logs")

    val dailyMetricsState: StateFlow<UiState<List<DailyMetric>>> =
        repository.observeDailyMetrics().toUiState("daily metrics")

    val journalState: StateFlow<UiState<List<JournalEntry>>> =
        repository.observeJournalEntries().toUiState("journal entries")

    val savedMealsState: StateFlow<UiState<List<SavedMeal>>> =
        repository.observeSavedMeals().toUiState("saved meals")

    val customExercisesState: StateFlow<UiState<List<CustomExercise>>> =
        repository.observeCustomExercises().toUiState("custom exercises")

    val customFoodsState: StateFlow<UiState<List<CustomFood>>> =
        repository.observeCustomFoods().toUiState("custom foods")

    val customGuidesState: StateFlow<UiState<List<CustomGuide>>> =
        repository.observeCustomGuides().toUiState("custom guides")

    val errorLogsState: StateFlow<UiState<List<AppErrorLog>>> =
        repository.observeErrorLogs().toUiState("error logs")

    // Merged catalogs (always offline-friendly with rich seed data + local custom additions)
    val allExercises: StateFlow<List<Exercise>> = customExercisesState.map { state ->
        val custom = (state as? UiState.Success)?.data.orEmpty().filter { it.published }.map { it.toDomain() }
        SeedExercises.all + custom
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), SeedExercises.all)

    val allFoods: StateFlow<List<FoodItem>> = customFoodsState.map { state ->
        val custom = (state as? UiState.Success)?.data.orEmpty().filter { it.published }.map { it.toDomain() }
        SeedNutrition.foods + custom
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), SeedNutrition.foods)

    val allGuides: StateFlow<List<EducationGuide>> = customGuidesState.map { state ->
        val custom = (state as? UiState.Success)?.data.orEmpty().filter { it.published }.map { it.toDomain() }
        SeedEducation.guides + custom
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), SeedEducation.guides)

    // Personalized Workout Recommendations based on age, experience, and Gym/Home preference
    val recommendedWorkouts: StateFlow<List<WorkoutPlan>> = profileState.map { state ->
        val profile = (state as? UiState.Success)?.data
        val isMinor = profile?.isMinor ?: false
        val pref = profile?.preferenceEnum ?: WorkoutPreference.HOME
        val level = profile?.levelEnum ?: ExperienceLevel.BEGINNER

        SeedWorkouts.plans.filter { plan ->
            (!isMinor || plan.minorSafe)
        }.sortedWith(
            compareByDescending<WorkoutPlan> { plan ->
                when (pref) {
                    WorkoutPreference.BOTH -> true
                    else -> plan.environment == pref
                }
            }.thenByDescending { plan ->
                plan.difficulty == level || (isMinor && plan.difficulty == ExperienceLevel.BEGINNER)
            }
        ).take(4)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), SeedWorkouts.plans.take(3))

    val todayMetric: StateFlow<DailyMetric> = dailyMetricsState.map { state ->
        val today = DateUtils.todayKey()
        (state as? UiState.Success)?.data?.firstOrNull { it.dateKey == today }
            ?: DailyMetric(dateKey = today)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DailyMetric(dateKey = DateUtils.todayKey()))

    val todayMeals: StateFlow<List<SavedMeal>> = savedMealsState.map { state ->
        val today = DateUtils.todayKey()
        (state as? UiState.Success)?.data?.filter { it.dateKey == today }.orEmpty()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val currentUserProfile: StateFlow<UserProfile> = profileState.map { state ->
        (state as? UiState.Success)?.data ?: UserProfile(
            userId = currentUserId,
            displayName = "Kinetix Athlete"
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000L),
        UserProfile(
            userId = currentUserId,
            displayName = "Kinetix Athlete"
        )
    )

    val milestoneStats: StateFlow<MilestoneStats> = combine(workoutLogsState, dailyMetricsState, journalState) { w, m, j ->
        val workouts = (w as? UiState.Success)?.data.orEmpty()
        val metrics = (m as? UiState.Success)?.data.orEmpty()
        val journals = (j as? UiState.Success)?.data.orEmpty()
        val totalMinutes = workouts.sumOf { it.durationMinutes.toInt() }
        val uniqueDays = workouts.map { it.dateKey }.toSet()
        val waterGoalDays = metrics.count { it.waterMl >= 2000L }
        val restDaysLogged = metrics.count { it.restDay }
        MilestoneStats(
            totalWorkouts = workouts.size,
            totalMinutes = totalMinutes,
            activeDaysCount = uniqueDays.size,
            hydrationDays = waterGoalDays,
            restDaysLogged = restDaysLogged,
            journalEntries = journals.size
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), MilestoneStats())

    // ---------- Actions ----------

    fun saveProfile(
        displayName: String,
        age: Long,
        experienceLevel: ExperienceLevel,
        workoutPreference: WorkoutPreference,
        availableEquipment: List<String>,
        fitnessGoals: List<String>,
        heightCm: Double?,
        weightKg: Double?,
        darkThemeOverride: ThemeMode,
        restDaysPerWeek: Long,
        dailyWaterTargetMl: Long
    ) = launchMutation("Profile saved") {
        repository.saveOrUpdateProfile(
            displayName = displayName,
            age = age,
            experienceLevel = experienceLevel,
            workoutPreference = workoutPreference,
            availableEquipment = availableEquipment,
            fitnessGoals = fitnessGoals,
            heightCm = heightCm,
            weightKg = weightKg,
            darkThemeOverride = darkThemeOverride,
            restDaysPerWeek = restDaysPerWeek,
            dailyWaterTargetMl = dailyWaterTargetMl
        )
    }

    fun updateThemeOverride(mode: ThemeMode) = launchMutation(null) {
        repository.updateThemeMode(mode)
    }

    fun logWorkout(
        workoutTitle: String,
        category: String,
        durationMinutes: Long,
        completedExercises: List<String>,
        caloriesEstimate: Long,
        perceivedEffort: Long,
        notes: String?
    ) = launchMutation("Workout logged to your history!") {
        repository.logWorkout(
            workoutTitle = workoutTitle,
            category = category,
            dateKey = DateUtils.todayKey(),
            durationMinutes = durationMinutes,
            completedExercises = completedExercises,
            caloriesEstimate = caloriesEstimate,
            perceivedEffort = perceivedEffort,
            notes = notes
        )
    }

    fun deleteWorkoutLog(logId: String) = launchMutation("Workout log removed") {
        repository.deleteWorkoutLog(logId)
    }

    fun quickAddWater(deltaMl: Long = 250L) {
        val current = todayMetric.value
        val updated = current.copy(waterMl = (current.waterMl + deltaMl).coerceIn(0L, 10000L))
        launchMutation("Water updated: ${updated.waterMl} ml") {
            repository.upsertDailyMetric(updated)
        }
    }

    fun saveDailyMetric(
        dateKey: String,
        steps: Long,
        waterMl: Long,
        sleepHours: Double,
        activeMinutes: Long,
        restDay: Boolean,
        moodScore: Long
    ) = launchMutation("Daily activity saved") {
        repository.upsertDailyMetric(
            DailyMetric(
                dateKey = dateKey,
                steps = steps,
                waterMl = waterMl,
                sleepHours = sleepHours,
                activeMinutes = activeMinutes,
                restDay = restDay,
                moodScore = moodScore
            )
        )
    }

    fun addJournalEntry(
        title: String,
        body: String,
        milestoneTag: String?,
        bodyWeightKg: Double?
    ) = launchMutation("Journal entry saved") {
        repository.addJournalEntry(
            title = title,
            body = body,
            dateKey = DateUtils.todayKey(),
            milestoneTag = milestoneTag,
            bodyWeightKg = bodyWeightKg
        )
    }

    fun deleteJournalEntry(entryId: String) = launchMutation("Journal entry deleted") {
        repository.deleteJournalEntry(entryId)
    }

    fun addMealToPlanner(meal: SavedMeal) = launchMutation("${meal.mealName} added to today's plan") {
        repository.addSavedMeal(meal.copy(dateKey = DateUtils.todayKey()))
    }

    fun deleteSavedMeal(mealId: String) = launchMutation("Meal removed") {
        repository.deleteSavedMeal(mealId)
    }

    // ---------- Admin Actions ----------

    fun saveCustomExercise(exercise: CustomExercise, existingId: String? = null) =
        launchMutation(if (existingId == null) "Exercise added" else "Exercise updated") {
            repository.saveCustomExercise(exercise, existingId)
        }

    fun deleteCustomExercise(id: String) = launchMutation("Exercise deleted") {
        repository.deleteCustomExercise(id)
    }

    fun saveCustomFood(food: CustomFood, existingId: String? = null) =
        launchMutation(if (existingId == null) "Food item added" else "Food item updated") {
            repository.saveCustomFood(food, existingId)
        }

    fun deleteCustomFood(id: String) = launchMutation("Food item deleted") {
        repository.deleteCustomFood(id)
    }

    fun saveCustomGuide(guide: CustomGuide, existingId: String? = null) =
        launchMutation(if (existingId == null) "Guide added" else "Guide updated") {
            repository.saveCustomGuide(guide, existingId)
        }

    fun deleteCustomGuide(id: String) = launchMutation("Guide deleted") {
        repository.deleteCustomGuide(id)
    }

    fun resolveErrorLog(logId: String, resolved: Boolean) = launchMutation("Error status updated") {
        repository.setErrorResolved(logId, resolved)
    }

    fun deleteErrorLog(logId: String) = launchMutation("Error log removed") {
        repository.deleteErrorLog(logId)
    }

    fun reportError(screen: String, message: String, severity: ErrorSeverity = ErrorSeverity.ERROR) {
        viewModelScope.launch {
            repository.reportAppError(screen, message, severity)
        }
    }

    private fun launchMutation(successToast: String?, action: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = action()
            _isBusy.value = false
            result.fold(
                onSuccess = {
                    if (!successToast.isNullOrBlank()) _snackbarMessage.tryEmit(successToast)
                },
                onFailure = { error ->
                    _snackbarMessage.tryEmit(error.localizedMessage ?: "Action failed. Please try again.")
                }
            )
        }
    }

    private fun CustomExercise.toDomain(): Exercise = Exercise(
        id = "custom_$id",
        name = name,
        environment = WorkoutPreference.fromRaw(environment),
        muscleGroup = muscleGroup,
        difficulty = ExperienceLevel.fromRaw(difficulty),
        equipment = equipment,
        formSummary = formSummary,
        startingPosition = steps.firstOrNull() ?: formSummary,
        steps = steps,
        postureCues = postureCues,
        breathing = breathing,
        commonMistakes = commonMistakes,
        safetyNotes = safetyNotes,
        targetedMuscles = targetedMuscles,
        beginnerModification = beginnerModification,
        animationType = AnimationArchetype.fromRaw(animationType),
        videoUri = videoUri,
        minorSafe = minorSafe,
        isCustomAdminItem = true
    )

    private fun CustomFood.toDomain(): FoodItem = FoodItem(
        id = "custom_$id",
        name = name,
        category = category,
        dietType = DietType.fromRaw(dietType),
        servingSize = servingSize,
        calories = calories.toInt(),
        proteinG = proteinG,
        carbsG = carbsG,
        fatG = fatG,
        fiberG = fiberG,
        keyNutrients = keyNutrients,
        budgetFriendly = budgetFriendly,
        indianTraditional = indianTraditional,
        proteinRich = proteinG >= 10.0,
        isCustomAdminItem = true
    )

    private fun CustomGuide.toDomain(): EducationGuide = EducationGuide(
        id = "custom_$id",
        title = title,
        category = category,
        summary = summary,
        readMinutes = readMinutes.toInt(),
        keyPoints = keyPoints,
        safetyNote = safetyNote,
        isCustomAdminItem = true
    )
}

data class MilestoneStats(
    val totalWorkouts: Int = 0,
    val totalMinutes: Int = 0,
    val activeDaysCount: Int = 0,
    val hydrationDays: Int = 0,
    val restDaysLogged: Int = 0,
    val journalEntries: Int = 0
)
