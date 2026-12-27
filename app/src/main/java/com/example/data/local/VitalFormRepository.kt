package com.example.data.local

import android.content.Context
import android.util.Log
import com.example.data.model.AppErrorLog
import com.example.data.model.CustomExercise
import com.example.data.model.CustomFood
import com.example.data.model.CustomGuide
import com.example.data.model.DailyMetric
import com.example.data.model.ErrorSeverity
import com.example.data.model.ExperienceLevel
import com.example.data.model.JournalEntry
import com.example.data.model.SavedMeal
import com.example.data.model.ThemeMode
import com.example.data.model.UserProfile
import com.example.data.model.WorkoutLog
import com.example.data.model.WorkoutPreference
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class VitalFormRepository(private val dao: VitalFormDao) {

    constructor(context: Context) : this(VitalFormDatabase.getInstance(context).vitalFormDao())

    // ---------- User Profile ----------

    fun observeProfile(): Flow<UserProfile?> =
        dao.observeProfile(LOCAL_USER_ID).map { it?.toDomain() }

    suspend fun saveOrUpdateProfile(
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
    ): Result<Unit> = runMutation("Profile") {
        val now = System.currentTimeMillis()
        val existing = dao.getProfileOnce(LOCAL_USER_ID)
        val safeName = displayName.trim().take(80).ifBlank { "Kinetix Athlete" }
        val safeAge = age.coerceIn(8L, 110L)
        val safeRest = restDaysPerWeek.coerceIn(1L, 5L)
        val safeWater = dailyWaterTargetMl.coerceIn(500L, 6000L)
        val safeEquip = availableEquipment.map { it.trim() }.filter { it.isNotBlank() }.take(20)
            .ifEmpty { listOf("Bodyweight") }
        val safeGoals = fitnessGoals.map { it.trim() }.filter { it.isNotBlank() }.take(10)
            .ifEmpty { listOf("General Fitness") }

        dao.upsertProfile(
            UserProfileEntity(
                id = LOCAL_USER_ID,
                displayName = safeName,
                age = safeAge,
                experienceLevel = experienceLevel.name,
                workoutPreference = workoutPreference.name,
                availableEquipment = safeEquip,
                fitnessGoals = safeGoals,
                heightCm = heightCm?.coerceIn(80.0, 250.0),
                weightKg = weightKg?.coerceIn(20.0, 300.0),
                darkThemeOverride = darkThemeOverride.name,
                restDaysPerWeek = safeRest,
                dailyWaterTargetMl = safeWater,
                createdAt = existing?.createdAt ?: now,
                updatedAt = now
            )
        )
    }

    suspend fun updateThemeMode(themeMode: ThemeMode): Result<Unit> = runMutation("Theme") {
        val now = System.currentTimeMillis()
        val existing = dao.getProfileOnce(LOCAL_USER_ID)
        if (existing != null) {
            dao.updateThemeMode(themeMode.name, now, LOCAL_USER_ID)
        } else {
            dao.upsertProfile(
                UserProfileEntity(
                    id = LOCAL_USER_ID,
                    displayName = "Kinetix Athlete",
                    age = 22L,
                    experienceLevel = ExperienceLevel.BEGINNER.name,
                    workoutPreference = WorkoutPreference.HOME.name,
                    availableEquipment = listOf("Bodyweight"),
                    fitnessGoals = listOf("General Fitness"),
                    heightCm = null,
                    weightKg = null,
                    darkThemeOverride = themeMode.name,
                    restDaysPerWeek = 2L,
                    dailyWaterTargetMl = 2500L,
                    createdAt = now,
                    updatedAt = now
                )
            )
        }
    }

    // ---------- Workout Logs ----------

    fun observeWorkoutLogs(): Flow<List<WorkoutLog>> =
        dao.observeWorkoutLogs().map { list -> list.map { it.toDomain() } }

    suspend fun logWorkout(
        workoutTitle: String,
        category: String,
        dateKey: String,
        durationMinutes: Long,
        completedExercises: List<String>,
        caloriesEstimate: Long,
        perceivedEffort: Long,
        notes: String?
    ): Result<Unit> = runMutation("Workouts") {
        val now = System.currentTimeMillis()
        val safeCategory = category.takeIf { it in listOf("GYM", "HOME", "MOBILITY", "CARDIO") } ?: "HOME"
        dao.upsertWorkoutLog(
            WorkoutLogEntity(
                id = UUID.randomUUID().toString(),
                workoutTitle = workoutTitle.trim().take(120).ifBlank { "Workout Session" },
                category = safeCategory,
                dateKey = dateKey,
                durationMinutes = durationMinutes.coerceIn(1L, 360L),
                completedExercises = completedExercises.take(40),
                caloriesEstimate = caloriesEstimate.coerceIn(0L, 3000L),
                perceivedEffort = perceivedEffort.coerceIn(1L, 10L),
                notes = notes?.trim()?.take(500)?.ifBlank { null },
                createdAt = now,
                updatedAt = now
            )
        )
    }

    suspend fun deleteWorkoutLog(logId: String): Result<Unit> = runMutation("Workouts") {
        dao.deleteWorkoutLog(logId)
    }

    // ---------- Daily Metrics ----------

    fun observeDailyMetrics(): Flow<List<DailyMetric>> =
        dao.observeDailyMetrics().map { list -> list.map { it.toDomain() } }

    suspend fun upsertDailyMetric(metric: DailyMetric): Result<Unit> = runMutation("Progress") {
        val now = System.currentTimeMillis()
        val existing = dao.getDailyMetricOnce(metric.dateKey)
        dao.upsertDailyMetric(
            DailyMetricEntity(
                dateKey = metric.dateKey,
                steps = metric.steps.coerceIn(0L, 150000L),
                waterMl = metric.waterMl.coerceIn(0L, 10000L),
                sleepHours = metric.sleepHours.coerceIn(0.0, 24.0),
                activeMinutes = metric.activeMinutes.coerceIn(0L, 1440L),
                restDay = metric.restDay,
                moodScore = metric.moodScore.coerceIn(1L, 5L),
                createdAt = existing?.createdAt ?: now,
                updatedAt = now
            )
        )
    }

    // ---------- Progress Journal ----------

    fun observeJournalEntries(): Flow<List<JournalEntry>> =
        dao.observeJournalEntries().map { list -> list.map { it.toDomain() } }

    suspend fun addJournalEntry(
        title: String,
        body: String,
        dateKey: String,
        milestoneTag: String?,
        bodyWeightKg: Double?
    ): Result<Unit> = runMutation("Journal") {
        val now = System.currentTimeMillis()
        dao.upsertJournalEntry(
            JournalEntryEntity(
                id = UUID.randomUUID().toString(),
                title = title.trim().take(120),
                body = body.trim().take(2000),
                dateKey = dateKey,
                milestoneTag = milestoneTag?.trim()?.take(50)?.ifBlank { null },
                bodyWeightKg = bodyWeightKg?.coerceIn(20.0, 300.0),
                createdAt = now,
                updatedAt = now
            )
        )
    }

    suspend fun deleteJournalEntry(entryId: String): Result<Unit> = runMutation("Journal") {
        dao.deleteJournalEntry(entryId)
    }

    // ---------- Saved Meals (Meal Planner) ----------

    fun observeSavedMeals(): Flow<List<SavedMeal>> =
        dao.observeSavedMeals().map { list -> list.map { it.toDomain() } }

    suspend fun addSavedMeal(meal: SavedMeal): Result<Unit> = runMutation("Nutrition") {
        val now = System.currentTimeMillis()
        dao.upsertSavedMeal(
            SavedMealEntity(
                id = UUID.randomUUID().toString(),
                dateKey = meal.dateKey,
                mealSlot = meal.mealSlot,
                mealName = meal.mealName.trim().take(120),
                calories = meal.calories.coerceIn(0L, 4000L),
                proteinG = meal.proteinG.coerceIn(0.0, 300.0),
                carbsG = meal.carbsG.coerceIn(0.0, 500.0),
                fatG = meal.fatG.coerceIn(0.0, 250.0),
                fiberG = meal.fiberG.coerceIn(0.0, 150.0),
                dietType = meal.dietType,
                createdAt = now,
                updatedAt = now
            )
        )
    }

    suspend fun deleteSavedMeal(mealId: String): Result<Unit> = runMutation("Nutrition") {
        dao.deleteSavedMeal(mealId)
    }

    // ---------- Custom Admin Catalogs ----------

    fun observeCustomExercises(): Flow<List<CustomExercise>> =
        dao.observeCustomExercises().map { list -> list.map { it.toDomain() } }

    suspend fun saveCustomExercise(exercise: CustomExercise, existingId: String? = null): Result<Unit> =
        runMutation("Admin") {
            val now = System.currentTimeMillis()
            val id = existingId?.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString()
            val existing = existingId?.let { dao.getCustomExerciseOnce(it) }
            dao.upsertCustomExercise(
                CustomExerciseEntity(
                    id = id,
                    name = exercise.name.trim().take(100),
                    environment = exercise.environment,
                    muscleGroup = exercise.muscleGroup.trim().take(60),
                    difficulty = exercise.difficulty,
                    equipment = exercise.equipment.trim().take(100),
                    formSummary = exercise.formSummary.trim().take(600),
                    steps = exercise.steps.take(20),
                    postureCues = exercise.postureCues.take(15),
                    breathing = exercise.breathing.trim().take(300),
                    commonMistakes = exercise.commonMistakes.take(15),
                    safetyNotes = exercise.safetyNotes.take(15),
                    targetedMuscles = exercise.targetedMuscles.take(12),
                    beginnerModification = exercise.beginnerModification.trim().take(400),
                    animationType = exercise.animationType,
                    videoUri = exercise.videoUri?.trim()?.take(500)?.ifBlank { null },
                    minorSafe = exercise.minorSafe,
                    published = exercise.published,
                    createdAt = existing?.createdAt ?: now,
                    updatedAt = now
                )
            )
        }

    suspend fun deleteCustomExercise(id: String): Result<Unit> = runMutation("Admin") {
        dao.deleteCustomExercise(id)
    }

    fun observeCustomFoods(): Flow<List<CustomFood>> =
        dao.observeCustomFoods().map { list -> list.map { it.toDomain() } }

    suspend fun saveCustomFood(food: CustomFood, existingId: String? = null): Result<Unit> =
        runMutation("Admin") {
            val now = System.currentTimeMillis()
            val id = existingId?.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString()
            val existing = existingId?.let { dao.getCustomFoodOnce(it) }
            dao.upsertCustomFood(
                CustomFoodEntity(
                    id = id,
                    name = food.name.trim().take(100),
                    category = food.category.trim().take(60),
                    dietType = food.dietType,
                    servingSize = food.servingSize.trim().take(60),
                    calories = food.calories.coerceIn(0L, 3000L),
                    proteinG = food.proteinG.coerceIn(0.0, 200.0),
                    carbsG = food.carbsG.coerceIn(0.0, 300.0),
                    fatG = food.fatG.coerceIn(0.0, 200.0),
                    fiberG = food.fiberG.coerceIn(0.0, 100.0),
                    keyNutrients = food.keyNutrients.take(16),
                    budgetFriendly = food.budgetFriendly,
                    indianTraditional = food.indianTraditional,
                    published = food.published,
                    createdAt = existing?.createdAt ?: now,
                    updatedAt = now
                )
            )
        }

    suspend fun deleteCustomFood(id: String): Result<Unit> = runMutation("Admin") {
        dao.deleteCustomFood(id)
    }

    fun observeCustomGuides(): Flow<List<CustomGuide>> =
        dao.observeCustomGuides().map { list -> list.map { it.toDomain() } }

    suspend fun saveCustomGuide(guide: CustomGuide, existingId: String? = null): Result<Unit> =
        runMutation("Admin") {
            val now = System.currentTimeMillis()
            val id = existingId?.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString()
            val existing = existingId?.let { dao.getCustomGuideOnce(it) }
            dao.upsertCustomGuide(
                CustomGuideEntity(
                    id = id,
                    title = guide.title.trim().take(120),
                    category = guide.category.trim().take(60),
                    summary = guide.summary.trim().take(600),
                    readMinutes = guide.readMinutes.coerceIn(1L, 60L),
                    keyPoints = guide.keyPoints.take(20),
                    safetyNote = guide.safetyNote.trim().take(400),
                    published = guide.published,
                    createdAt = existing?.createdAt ?: now,
                    updatedAt = now
                )
            )
        }

    suspend fun deleteCustomGuide(id: String): Result<Unit> = runMutation("Admin") {
        dao.deleteCustomGuide(id)
    }

    // ---------- Local Error Logs ----------

    fun observeErrorLogs(): Flow<List<AppErrorLog>> =
        dao.observeErrorLogs().map { list -> list.map { it.toDomain() } }

    suspend fun reportAppError(
        screen: String,
        message: String,
        severity: ErrorSeverity = ErrorSeverity.ERROR
    ): Result<Unit> = try {
        dao.insertErrorLog(
            AppErrorLogEntity(
                id = UUID.randomUUID().toString(),
                screen = screen.trim().take(80).ifBlank { "App" },
                message = message.trim().take(800).ifBlank { "Unknown error" },
                severity = severity.name,
                resolved = false,
                createdAt = System.currentTimeMillis()
            )
        )
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e("VitalFormRepo", "Failed to write error log", e)
        Result.failure(e)
    }

    suspend fun setErrorResolved(logId: String, resolved: Boolean): Result<Unit> = runMutation("Admin") {
        dao.setErrorResolved(logId, resolved)
    }

    suspend fun deleteErrorLog(logId: String): Result<Unit> = runMutation("Admin") {
        dao.deleteErrorLog(logId)
    }

    private suspend fun runMutation(screen: String, block: suspend () -> Unit): Result<Unit> =
        try {
            block()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("VitalFormRepo", "Local DB operation failed on $screen", e)
            runCatching {
                dao.insertErrorLog(
                    AppErrorLogEntity(
                        id = UUID.randomUUID().toString(),
                        screen = screen,
                        message = e.localizedMessage ?: "Database error",
                        severity = ErrorSeverity.ERROR.name,
                        resolved = false,
                        createdAt = System.currentTimeMillis()
                    )
                )
            }
            Result.failure(e)
        }
}
