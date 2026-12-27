package com.example.data.model

enum class ExperienceLevel(val label: String) {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced");

    companion object {
        fun fromRaw(raw: String?): ExperienceLevel =
            entries.firstOrNull { it.name == raw } ?: BEGINNER
    }
}

enum class WorkoutPreference(val label: String) {
    GYM("Gym"),
    HOME("Home"),
    BOTH("Gym & Home");

    companion object {
        fun fromRaw(raw: String?): WorkoutPreference =
            entries.firstOrNull { it.name == raw } ?: HOME
    }
}

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark");

    companion object {
        fun fromRaw(raw: String?): ThemeMode =
            entries.firstOrNull { it.name == raw } ?: SYSTEM
    }
}

enum class WorkoutCategory(val label: String) {
    GYM("Gym"),
    HOME("Home"),
    MOBILITY("Mobility"),
    CARDIO("Cardio");

    companion object {
        fun fromRaw(raw: String?): WorkoutCategory =
            entries.firstOrNull { it.name == raw } ?: HOME
    }
}

enum class MealSlot(val label: String) {
    BREAKFAST("Breakfast"),
    LUNCH("Lunch"),
    SNACK("Evening Snack"),
    DINNER("Dinner");

    companion object {
        fun fromRaw(raw: String?): MealSlot =
            entries.firstOrNull { it.name == raw } ?: LUNCH
    }
}

enum class DietType(val label: String) {
    VEG("Vegetarian"),
    NON_VEG("Non-Veg"),
    EGGETARIAN("Eggetarian"),
    VEGAN("Vegan");

    companion object {
        fun fromRaw(raw: String?): DietType =
            entries.firstOrNull { it.name == raw } ?: VEG
    }
}

enum class AnimationArchetype(
    val label: String,
    val inhalePhase: String,
    val exhalePhase: String,
    val exhaleOnOutbound: Boolean = false,
    val outboundLabel: String = "Lowering / Loading",
    val returnLabel: String = "Controlled Drive",
    val peakLabel: String = "Peak Control"
) {
    // Lower-first patterns (0->0.5 lowering / inhale, 0.5->1.0 drive / exhale)
    PUSH("Push-Up", "Inhale lowering chest", "Exhale pressing up", false, "Lowering Chest", "Pressing Up", "Bottom Hover"),
    BENCH_PRESS("Bench Press", "Inhale lowering weight", "Exhale pressing up", false, "Lowering Slowly", "Pressing Up", "Mid-Chest Pause"),
    SQUAT("Squat", "Inhale sitting back", "Exhale standing tall", false, "Sitting Back", "Standing Tall", "Parallel Depth"),
    HINGE("Hip Hinge / Deadlift", "Inhale hinging hips back", "Exhale driving hips forward", false, "Hinging Back", "Standing Tall", "Hamstring Stretch"),
    LEG_PRESS("Leg Press", "Inhale bending knees", "Exhale pressing sled", false, "Lowering Sled", "Pressing Away", "Controlled Bottom"),
    LUNGE("Reverse Lunge", "Inhale stepping down", "Exhale driving up", false, "Lowering Knee", "Driving Up", "90° / 90° Split"),
    EXTENSION("Overhead Tricep Ext", "Inhale bending elbows", "Exhale extending overhead", false, "Lowering Behind Head", "Extending Up", "Controlled Stretch"),

    // Pull/Lift-first patterns (0->0.5 exertion / exhale, 0.5->1.0 return / inhale)
    CHEST_FLY("Cable Chest Fly", "Inhale opening wide", "Exhale hugging together", true, "Squeezing Forward", "Opening Slowly", "Chest Squeeze"),
    LAT_PULLDOWN("Lat Pulldown", "Inhale extending overhead", "Exhale pulling elbows down", true, "Pulling Down", "Controlled Return", "Upper-Chest Hold"),
    PULL("Seated Row", "Inhale reaching forward", "Exhale pulling to ribs", true, "Pulling to Ribs", "Extending Slowly", "Back Squeeze"),
    BENT_ROW("One-Arm DB Row", "Inhale lowering arm", "Exhale pulling to hip", true, "Rowing to Hip", "Lowering Slowly", "Top Squeeze"),
    FACE_PULL("Cable Face Pull", "Inhale returning forward", "Exhale pulling to forehead", true, "Pulling & Rotating", "Controlled Return", "Rear-Delt Squeeze"),
    OVERHEAD_PRESS("Overhead Press", "Inhale lowering to ears", "Exhale pressing overhead", true, "Pressing Overhead", "Lowering Slowly", "Top Lock Control"),
    LATERAL("Lateral Raise", "Inhale lowering slowly", "Exhale lifting to shoulders", true, "Raising Wide", "Lowering Slowly", "Shoulder Height"),
    CURL("Bicep Curl", "Inhale lowering slowly", "Exhale curling upward", true, "Curling Up", "Lowering Slowly", "Top Squeeze"),
    PUSHDOWN("Tricep Pushdown", "Inhale bending elbows", "Exhale pushing down", true, "Extending Down", "Controlled Return", "Bottom Squeeze"),
    WRIST_CURL("Forearm Wrist Curl", "Inhale lowering wrist", "Exhale curling wrist up", true, "Curling Wrist Up", "Lowering Slowly", "Top Squeeze"),
    CALF_RAISE("Calf Raise", "Inhale lowering heels", "Exhale rising onto toes", true, "Lifting Heels", "Lowering Slowly", "Top Pause"),
    PALLOF_PRESS("Pallof Press", "Inhale bringing to chest", "Exhale pressing forward", true, "Pressing & Resisting", "Returning to Chest", "Anti-Rotation Hold"),
    KNEE_RAISE("Knee Raise", "Inhale lowering legs", "Exhale raising knees", true, "Raising Knees", "Lowering Slowly", "Pelvic Curl Hold"),
    CRUNCH("Floor Crunch", "Inhale lowering shoulders", "Exhale curling ribs", true, "Curling Ribs", "Lowering Slowly", "Ab Squeeze"),
    GLUTE_BRIDGE("Glute Bridge", "Inhale lowering hips", "Exhale lifting hips", true, "Lifting Hips", "Lowering Slowly", "Ramp Hold"),
    DEAD_BUG("Dead Bug", "Inhale returning center", "Exhale extending out", true, "Extending Opposite Limbs", "Returning Center", "Core Brace Hold"),
    BIRD_DOG("Bird-Dog", "Inhale returning mat", "Exhale reaching long", true, "Reaching Opposite Limbs", "Returning Softly", "Level-Hip Hold"),
    PRONE_PULL("Prone Y-W Pull", "Inhale reaching forward", "Exhale pulling elbows back", true, "Pulling into W", "Reaching into Y", "Upper-Back Hold"),
    LUNGE_ROTATION("Lunge Rotation", "Inhale lowering hand", "Exhale opening chest", true, "Opening Chest Up", "Lowering Hand", "Thoracic Twist Hold"),

    // Isometric & Rhythmic patterns
    PLANK("Forearm Plank", "Slow nasal inhale", "Controlled braced exhale", true, "Steady Brace", "Steady Brace", "Neutral Spine Hold"),
    WALL_SIT("Wall Sit Hold", "Calm steady inhale", "Calm steady exhale", true, "90° Isometric Hold", "90° Isometric Hold", "Heels Planted"),
    CARRY("Farmer's Carry", "Steady nasal inhale", "Braced steady exhale", true, "Tall Loaded Walk", "Tall Loaded Walk", "Level Shoulders"),
    MOUNTAIN_CLIMBER("Mountain Climber", "Steady rhythmic inhale", "Exhale on knee drive", true, "Driving Knee In", "Returning to Plank", "Flat-Hip Pause"),
    MOBILITY("Cat-Cow Mobility", "Inhale arch (Cow)", "Exhale round (Cat)", true, "Rounding (Cat)", "Arching (Cow)", "Transition"),
    SUN_FLOW("Sun-Inspired Flow", "Inhale lengthening spine", "Exhale folding & pressing", true, "Flowing to Plank/Dog", "Rising Tall", "Downward Dog"),
    CARDIO("Jumping Jacks", "Steady rhythmic inhale", "Steady rhythmic exhale", true, "Jumping Out", "Soft Landing Return", "Overhead Reach");

    companion object {
        fun fromRaw(raw: String?): AnimationArchetype =
            entries.firstOrNull { it.name == raw } ?: SQUAT
    }
}

enum class ErrorSeverity(val label: String) {
    INFO("Info"),
    WARNING("Warning"),
    ERROR("Error");

    companion object {
        fun fromRaw(raw: String?): ErrorSeverity =
            entries.firstOrNull { it.name == raw } ?: ERROR
    }
}

// ---------- Persistent Models (Local Device Storage) ----------

data class UserProfile(
    val id: String = "local_user",
    val userId: String = "local_user",
    val displayName: String = "Kinetix Athlete",
    val email: String = "",
    val age: Long = 22L,
    val experienceLevel: String = ExperienceLevel.BEGINNER.name,
    val workoutPreference: String = WorkoutPreference.HOME.name,
    val availableEquipment: List<String> = listOf("Bodyweight"),
    val fitnessGoals: List<String> = listOf("General Fitness"),
    val heightCm: Double? = null,
    val weightKg: Double? = null,
    val darkThemeOverride: String = ThemeMode.SYSTEM.name,
    val restDaysPerWeek: Long = 2L,
    val dailyWaterTargetMl: Long = 2500L,
    val createdAt: Long? = null,
    val updatedAt: Long? = null
) {
    val isMinor: Boolean get() = age < 18L
    val levelEnum: ExperienceLevel get() = ExperienceLevel.fromRaw(experienceLevel)
    val preferenceEnum: WorkoutPreference get() = WorkoutPreference.fromRaw(workoutPreference)
    val themeEnum: ThemeMode get() = ThemeMode.fromRaw(darkThemeOverride)
}

data class WorkoutLog(
    val id: String = "",
    val userId: String = "local_user",
    val workoutTitle: String = "",
    val category: String = WorkoutCategory.HOME.name,
    val dateKey: String = "",
    val durationMinutes: Long = 30L,
    val completedExercises: List<String> = emptyList(),
    val caloriesEstimate: Long = 180L,
    val perceivedEffort: Long = 6L,
    val notes: String? = null,
    val createdAt: Long? = null,
    val updatedAt: Long? = null
)

data class DailyMetric(
    val id: String = "",
    val dateKey: String = "",
    val steps: Long = 0L,
    val waterMl: Long = 0L,
    val sleepHours: Double = 0.0,
    val activeMinutes: Long = 0L,
    val restDay: Boolean = false,
    val moodScore: Long = 3L,
    val createdAt: Long? = null,
    val updatedAt: Long? = null
)

data class JournalEntry(
    val id: String = "",
    val userId: String = "local_user",
    val title: String = "",
    val body: String = "",
    val dateKey: String = "",
    val milestoneTag: String? = null,
    val bodyWeightKg: Double? = null,
    val createdAt: Long? = null,
    val updatedAt: Long? = null
)

data class SavedMeal(
    val id: String = "",
    val userId: String = "local_user",
    val dateKey: String = "",
    val mealSlot: String = MealSlot.LUNCH.name,
    val mealName: String = "",
    val calories: Long = 0L,
    val proteinG: Double = 0.0,
    val carbsG: Double = 0.0,
    val fatG: Double = 0.0,
    val fiberG: Double = 0.0,
    val dietType: String = DietType.VEG.name,
    val createdAt: Long? = null,
    val updatedAt: Long? = null
)

data class CustomExercise(
    val id: String = "",
    val name: String = "",
    val environment: String = WorkoutPreference.BOTH.name,
    val muscleGroup: String = "Full Body",
    val difficulty: String = ExperienceLevel.BEGINNER.name,
    val equipment: String = "Bodyweight",
    val formSummary: String = "",
    val steps: List<String> = emptyList(),
    val postureCues: List<String> = emptyList(),
    val breathing: String = "",
    val commonMistakes: List<String> = emptyList(),
    val safetyNotes: List<String> = emptyList(),
    val targetedMuscles: List<String> = emptyList(),
    val beginnerModification: String = "",
    val animationType: String = AnimationArchetype.SQUAT.name,
    val videoUri: String? = null,
    val minorSafe: Boolean = true,
    val published: Boolean = true,
    val createdBy: String = "local_user",
    val createdAt: Long? = null,
    val updatedAt: Long? = null
)

data class CustomFood(
    val id: String = "",
    val name: String = "",
    val category: String = "Grain",
    val dietType: String = DietType.VEG.name,
    val servingSize: String = "1 bowl (150g)",
    val calories: Long = 0L,
    val proteinG: Double = 0.0,
    val carbsG: Double = 0.0,
    val fatG: Double = 0.0,
    val fiberG: Double = 0.0,
    val keyNutrients: List<String> = emptyList(),
    val budgetFriendly: Boolean = true,
    val indianTraditional: Boolean = true,
    val published: Boolean = true,
    val createdBy: String = "local_user",
    val createdAt: Long? = null,
    val updatedAt: Long? = null
)

data class CustomGuide(
    val id: String = "",
    val title: String = "",
    val category: String = "Recovery",
    val summary: String = "",
    val readMinutes: Long = 3L,
    val keyPoints: List<String> = emptyList(),
    val safetyNote: String = "",
    val published: Boolean = true,
    val createdBy: String = "local_user",
    val createdAt: Long? = null,
    val updatedAt: Long? = null
)

data class AppErrorLog(
    val id: String = "",
    val userId: String = "local_user",
    val screen: String = "",
    val message: String = "",
    val severity: String = ErrorSeverity.ERROR.name,
    val resolved: Boolean = false,
    val createdAt: Long? = null
)

// ---------- Unified Domain Models (Seed + Admin Custom) ----------

data class Exercise(
    val id: String,
    val name: String,
    val environment: WorkoutPreference,
    val muscleGroup: String,
    val difficulty: ExperienceLevel,
    val equipment: String,
    val formSummary: String,
    val startingPosition: String,
    val steps: List<String>,
    val postureCues: List<String>,
    val breathing: String,
    val commonMistakes: List<String>,
    val safetyNotes: List<String>,
    val targetedMuscles: List<String>,
    val beginnerModification: String,
    val animationType: AnimationArchetype,
    val videoUri: String? = null,
    val minorSafe: Boolean = true,
    val isCustomAdminItem: Boolean = false,
    val recommendedSetsReps: String = "3 sets x 10–12 reps"
)

data class WorkoutPlan(
    val id: String,
    val title: String,
    val subtitle: String,
    val environment: WorkoutPreference,
    val categoryTag: String,
    val difficulty: ExperienceLevel,
    val durationMinutes: Int,
    val estimatedCalories: Int,
    val equipmentNeeded: String,
    val warmUp: String,
    val coolDown: String,
    val exerciseIds: List<String>,
    val minorSafe: Boolean = true
)

data class FoodItem(
    val id: String,
    val name: String,
    val category: String,
    val dietType: DietType,
    val servingSize: String,
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val fiberG: Double,
    val keyNutrients: List<String>,
    val budgetFriendly: Boolean,
    val indianTraditional: Boolean,
    val proteinRich: Boolean,
    val isCustomAdminItem: Boolean = false
)

data class NutrientInfo(
    val id: String,
    val name: String,
    val group: String, // "Macronutrient", "Mineral", "Vitamin"
    val bodyFunction: String,
    val whyImportant: String,
    val naturalSources: List<String>,
    val deficiencySigns: List<String>,
    val intakeByAge: List<Pair<String, String>>
)

data class MealTemplate(
    val id: String,
    val name: String,
    val slot: MealSlot,
    val dietType: DietType,
    val indianTraditional: Boolean,
    val budgetFriendly: Boolean,
    val proteinRich: Boolean,
    val ingredients: List<String>,
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val fiberG: Double
)

data class SupplementInfo(
    val id: String,
    val name: String,
    val purpose: String,
    val naturalSources: List<String>,
    val potentialRisks: List<String>,
    val whenToSeekAdvice: String,
    val adultEvidenceSummary: String,
    val minorGuidance: String
)

data class EducationGuide(
    val id: String,
    val title: String,
    val category: String,
    val summary: String,
    val readMinutes: Int,
    val keyPoints: List<String>,
    val safetyNote: String,
    val isCustomAdminItem: Boolean = false
)
