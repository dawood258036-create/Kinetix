package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VitalFormDao {
    // Profile
    @Query("SELECT * FROM user_profile WHERE id = :id LIMIT 1")
    fun observeProfile(id: String = LOCAL_USER_ID): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = :id LIMIT 1")
    suspend fun getProfileOnce(id: String = LOCAL_USER_ID): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    @Query("UPDATE user_profile SET darkThemeOverride = :themeMode, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateThemeMode(themeMode: String, updatedAt: Long, id: String = LOCAL_USER_ID)

    // Workout logs
    @Query("SELECT * FROM workout_logs ORDER BY dateKey DESC, createdAt DESC")
    fun observeWorkoutLogs(): Flow<List<WorkoutLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWorkoutLog(log: WorkoutLogEntity)

    @Query("DELETE FROM workout_logs WHERE id = :id")
    suspend fun deleteWorkoutLog(id: String)

    // Daily metrics
    @Query("SELECT * FROM daily_metrics ORDER BY dateKey DESC")
    fun observeDailyMetrics(): Flow<List<DailyMetricEntity>>

    @Query("SELECT * FROM daily_metrics WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getDailyMetricOnce(dateKey: String): DailyMetricEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyMetric(metric: DailyMetricEntity)

    // Journal entries
    @Query("SELECT * FROM journal_entries ORDER BY dateKey DESC, createdAt DESC")
    fun observeJournalEntries(): Flow<List<JournalEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertJournalEntry(entry: JournalEntryEntity)

    @Query("DELETE FROM journal_entries WHERE id = :id")
    suspend fun deleteJournalEntry(id: String)

    // Saved meals
    @Query("SELECT * FROM saved_meals ORDER BY dateKey DESC, createdAt DESC")
    fun observeSavedMeals(): Flow<List<SavedMealEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSavedMeal(meal: SavedMealEntity)

    @Query("DELETE FROM saved_meals WHERE id = :id")
    suspend fun deleteSavedMeal(id: String)

    // Custom exercises
    @Query("SELECT * FROM custom_exercises ORDER BY updatedAt DESC")
    fun observeCustomExercises(): Flow<List<CustomExerciseEntity>>

    @Query("SELECT * FROM custom_exercises WHERE id = :id LIMIT 1")
    suspend fun getCustomExerciseOnce(id: String): CustomExerciseEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomExercise(exercise: CustomExerciseEntity)

    @Query("DELETE FROM custom_exercises WHERE id = :id")
    suspend fun deleteCustomExercise(id: String)

    // Custom foods
    @Query("SELECT * FROM custom_foods ORDER BY updatedAt DESC")
    fun observeCustomFoods(): Flow<List<CustomFoodEntity>>

    @Query("SELECT * FROM custom_foods WHERE id = :id LIMIT 1")
    suspend fun getCustomFoodOnce(id: String): CustomFoodEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomFood(food: CustomFoodEntity)

    @Query("DELETE FROM custom_foods WHERE id = :id")
    suspend fun deleteCustomFood(id: String)

    // Custom guides
    @Query("SELECT * FROM custom_guides ORDER BY updatedAt DESC")
    fun observeCustomGuides(): Flow<List<CustomGuideEntity>>

    @Query("SELECT * FROM custom_guides WHERE id = :id LIMIT 1")
    suspend fun getCustomGuideOnce(id: String): CustomGuideEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomGuide(guide: CustomGuideEntity)

    @Query("DELETE FROM custom_guides WHERE id = :id")
    suspend fun deleteCustomGuide(id: String)

    // Error logs
    @Query("SELECT * FROM error_logs ORDER BY createdAt DESC")
    fun observeErrorLogs(): Flow<List<AppErrorLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertErrorLog(log: AppErrorLogEntity)

    @Query("UPDATE error_logs SET resolved = :resolved WHERE id = :id")
    suspend fun setErrorResolved(id: String, resolved: Boolean)

    @Query("DELETE FROM error_logs WHERE id = :id")
    suspend fun deleteErrorLog(id: String)
}
