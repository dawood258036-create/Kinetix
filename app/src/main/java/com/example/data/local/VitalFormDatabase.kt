package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        UserProfileEntity::class,
        WorkoutLogEntity::class,
        DailyMetricEntity::class,
        JournalEntryEntity::class,
        SavedMealEntity::class,
        CustomExerciseEntity::class,
        CustomFoodEntity::class,
        CustomGuideEntity::class,
        AppErrorLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(StringListConverter::class)
abstract class VitalFormDatabase : RoomDatabase() {
    abstract fun vitalFormDao(): VitalFormDao

    companion object {
        @Volatile
        private var instance: VitalFormDatabase? = null

        fun getInstance(context: Context): VitalFormDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    VitalFormDatabase::class.java,
                    "vitalform_local.db"
                ).build().also { instance = it }
            }
    }
}
