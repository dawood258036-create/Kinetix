package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.example.data.model.AppErrorLog
import com.example.data.model.CustomExercise
import com.example.data.model.CustomFood
import com.example.data.model.CustomGuide
import com.example.data.model.DailyMetric
import com.example.data.model.JournalEntry
import com.example.data.model.SavedMeal
import com.example.data.model.UserProfile
import com.example.data.model.WorkoutLog
import org.json.JSONArray

class StringListConverter {
    @TypeConverter
    fun fromList(value: List<String>): String {
        val array = JSONArray()
        value.forEach { array.put(it) }
        return array.toString()
    }

    @TypeConverter
    fun toList(raw: String): List<String> {
        if (raw.isBlank()) return emptyList()
        return try {
            val array = JSONArray(raw)
            List(array.length()) { index -> array.optString(index) }
        } catch (_: Exception) {
            emptyList()
        }
    }
}

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: String,
    val displayName: String,
    val age: Long,
    val experienceLevel: String,
    val workoutPreference: String,
    val availableEquipment: List<String>,
    val fitnessGoals: List<String>,
    val heightCm: Double?,
    val weightKg: Double?,
    val darkThemeOverride: String,
    val restDaysPerWeek: Long,
    val dailyWaterTargetMl: Long,
    val createdAt: Long,
    val updatedAt: Long
) {
    fun toDomain() = UserProfile(
        id = id,
        userId = id,
        displayName = displayName,
        email = "",
        age = age,
        experienceLevel = experienceLevel,
        workoutPreference = workoutPreference,
        availableEquipment = availableEquipment,
        fitnessGoals = fitnessGoals,
        heightCm = heightCm,
        weightKg = weightKg,
        darkThemeOverride = darkThemeOverride,
        restDaysPerWeek = restDaysPerWeek,
        dailyWaterTargetMl = dailyWaterTargetMl,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

@Entity(tableName = "workout_logs")
data class WorkoutLogEntity(
    @PrimaryKey val id: String,
    val workoutTitle: String,
    val category: String,
    val dateKey: String,
    val durationMinutes: Long,
    val completedExercises: List<String>,
    val caloriesEstimate: Long,
    val perceivedEffort: Long,
    val notes: String?,
    val createdAt: Long,
    val updatedAt: Long
) {
    fun toDomain() = WorkoutLog(
        id = id,
        userId = LOCAL_USER_ID,
        workoutTitle = workoutTitle,
        category = category,
        dateKey = dateKey,
        durationMinutes = durationMinutes,
        completedExercises = completedExercises,
        caloriesEstimate = caloriesEstimate,
        perceivedEffort = perceivedEffort,
        notes = notes,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

@Entity(tableName = "daily_metrics")
data class DailyMetricEntity(
    @PrimaryKey val dateKey: String,
    val steps: Long,
    val waterMl: Long,
    val sleepHours: Double,
    val activeMinutes: Long,
    val restDay: Boolean,
    val moodScore: Long,
    val createdAt: Long,
    val updatedAt: Long
) {
    fun toDomain() = DailyMetric(
        id = dateKey,
        dateKey = dateKey,
        steps = steps,
        waterMl = waterMl,
        sleepHours = sleepHours,
        activeMinutes = activeMinutes,
        restDay = restDay,
        moodScore = moodScore,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

@Entity(tableName = "journal_entries")
data class JournalEntryEntity(
    @PrimaryKey val id: String,
    val title: String,
    val body: String,
    val dateKey: String,
    val milestoneTag: String?,
    val bodyWeightKg: Double?,
    val createdAt: Long,
    val updatedAt: Long
) {
    fun toDomain() = JournalEntry(
        id = id,
        userId = LOCAL_USER_ID,
        title = title,
        body = body,
        dateKey = dateKey,
        milestoneTag = milestoneTag,
        bodyWeightKg = bodyWeightKg,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

@Entity(tableName = "saved_meals")
data class SavedMealEntity(
    @PrimaryKey val id: String,
    val dateKey: String,
    val mealSlot: String,
    val mealName: String,
    val calories: Long,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val fiberG: Double,
    val dietType: String,
    val createdAt: Long,
    val updatedAt: Long
) {
    fun toDomain() = SavedMeal(
        id = id,
        userId = LOCAL_USER_ID,
        dateKey = dateKey,
        mealSlot = mealSlot,
        mealName = mealName,
        calories = calories,
        proteinG = proteinG,
        carbsG = carbsG,
        fatG = fatG,
        fiberG = fiberG,
        dietType = dietType,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

@Entity(tableName = "custom_exercises")
data class CustomExerciseEntity(
    @PrimaryKey val id: String,
    val name: String,
    val environment: String,
    val muscleGroup: String,
    val difficulty: String,
    val equipment: String,
    val formSummary: String,
    val steps: List<String>,
    val postureCues: List<String>,
    val breathing: String,
    val commonMistakes: List<String>,
    val safetyNotes: List<String>,
    val targetedMuscles: List<String>,
    val beginnerModification: String,
    val animationType: String,
    val videoUri: String?,
    val minorSafe: Boolean,
    val published: Boolean,
    val createdAt: Long,
    val updatedAt: Long
) {
    fun toDomain() = CustomExercise(
        id = id,
        name = name,
        environment = environment,
        muscleGroup = muscleGroup,
        difficulty = difficulty,
        equipment = equipment,
        formSummary = formSummary,
        steps = steps,
        postureCues = postureCues,
        breathing = breathing,
        commonMistakes = commonMistakes,
        safetyNotes = safetyNotes,
        targetedMuscles = targetedMuscles,
        beginnerModification = beginnerModification,
        animationType = animationType,
        videoUri = videoUri,
        minorSafe = minorSafe,
        published = published,
        createdBy = LOCAL_USER_ID,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

@Entity(tableName = "custom_foods")
data class CustomFoodEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val dietType: String,
    val servingSize: String,
    val calories: Long,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val fiberG: Double,
    val keyNutrients: List<String>,
    val budgetFriendly: Boolean,
    val indianTraditional: Boolean,
    val published: Boolean,
    val createdAt: Long,
    val updatedAt: Long
) {
    fun toDomain() = CustomFood(
        id = id,
        name = name,
        category = category,
        dietType = dietType,
        servingSize = servingSize,
        calories = calories,
        proteinG = proteinG,
        carbsG = carbsG,
        fatG = fatG,
        fiberG = fiberG,
        keyNutrients = keyNutrients,
        budgetFriendly = budgetFriendly,
        indianTraditional = indianTraditional,
        published = published,
        createdBy = LOCAL_USER_ID,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

@Entity(tableName = "custom_guides")
data class CustomGuideEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val summary: String,
    val readMinutes: Long,
    val keyPoints: List<String>,
    val safetyNote: String,
    val published: Boolean,
    val createdAt: Long,
    val updatedAt: Long
) {
    fun toDomain() = CustomGuide(
        id = id,
        title = title,
        category = category,
        summary = summary,
        readMinutes = readMinutes,
        keyPoints = keyPoints,
        safetyNote = safetyNote,
        published = published,
        createdBy = LOCAL_USER_ID,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

@Entity(tableName = "error_logs")
data class AppErrorLogEntity(
    @PrimaryKey val id: String,
    val screen: String,
    val message: String,
    val severity: String,
    val resolved: Boolean,
    val createdAt: Long
) {
    fun toDomain() = AppErrorLog(
        id = id,
        userId = LOCAL_USER_ID,
        screen = screen,
        message = message,
        severity = severity,
        resolved = resolved,
        createdAt = createdAt
    )
}

const val LOCAL_USER_ID = "local_user"
