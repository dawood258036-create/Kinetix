package com.example.data.seed

import com.example.data.model.ExperienceLevel
import com.example.data.model.WorkoutPlan
import com.example.data.model.WorkoutPreference

object SeedWorkouts {

    val plans: List<WorkoutPlan> = listOf(
        // ---------- GYM WORKOUTS ----------
        WorkoutPlan(
            id = "plan_gym_fullbody_beg",
            title = "Kinetix Gym Starter Full Body",
            subtitle = "Balanced beginner routine hitting chest, back, legs, arms, and core safely.",
            environment = WorkoutPreference.GYM,
            categoryTag = "Full Body",
            difficulty = ExperienceLevel.BEGINNER,
            durationMinutes = 40,
            estimatedCalories = 235,
            equipmentNeeded = "Dumbbells, Cable Machine",
            warmUp = "5 min brisk walk + shoulder circles + Thread-the-Needle thoracic twists.",
            coolDown = "5 min chest, hip, and hamstring holds with slow nasal breathing.",
            exerciseIds = listOf(
                "gym_flat_db_press",
                "gym_neutral_lat_pulldown",
                "gym_bulgarian_split_squat",
                "gym_cable_lateral_raise",
                "gym_cable_hammer_curl",
                "gym_vbar_pushdown"
            ),
            minorSafe = true
        ),
        WorkoutPlan(
            id = "plan_gym_chest_triceps",
            title = "Chest & Triceps Sculpt",
            subtitle = "Pressing strength paired with shoulder-friendly flies and joint-safe tricep extensions.",
            environment = WorkoutPreference.GYM,
            categoryTag = "Upper Body",
            difficulty = ExperienceLevel.INTERMEDIATE,
            durationMinutes = 45,
            estimatedCalories = 265,
            equipmentNeeded = "Barbell, Dumbbells, Cable Machine",
            warmUp = "5 min incline walk + 2 sets Wall Angels + light band pull-aparts.",
            coolDown = "4 min doorway chest stretch + overhead tricep stretch.",
            exerciseIds = listOf(
                "gym_incline_bb_press",
                "gym_flat_db_press",
                "gym_pec_deck_fly",
                "gym_low_high_cable_fly",
                "gym_cable_overhead_ext",
                "gym_vbar_pushdown"
            ),
            minorSafe = false
        ),
        WorkoutPlan(
            id = "plan_gym_back_biceps",
            title = "Back, Posture & Biceps",
            subtitle = "Mid-back thickness, vertical lat width, and strict arm curls with zero lower-back strain.",
            environment = WorkoutPreference.GYM,
            categoryTag = "Upper Body",
            difficulty = ExperienceLevel.BEGINNER,
            durationMinutes = 45,
            estimatedCalories = 255,
            equipmentNeeded = "Cable Machine, Dumbbells, EZ-Bar",
            warmUp = "4 min easy rowing + 10 Prone Swimmer reaches.",
            coolDown = "4 min child's pose lat stretch + calm deep breathing.",
            exerciseIds = listOf(
                "gym_neutral_lat_pulldown",
                "gym_chest_supported_row",
                "gym_straight_arm_pulldown",
                "gym_single_arm_cable_row",
                "gym_ez_preacher_curl",
                "gym_concentration_curl"
            ),
            minorSafe = true
        ),
        WorkoutPlan(
            id = "plan_gym_shoulders_forearms",
            title = "Shoulders, Forearms & Grip",
            subtitle = "360° deltoid stability balanced with wrist-extensor and carry endurance.",
            environment = WorkoutPreference.GYM,
            categoryTag = "Upper Body",
            difficulty = ExperienceLevel.INTERMEDIATE,
            durationMinutes = 40,
            estimatedCalories = 220,
            equipmentNeeded = "Dumbbells, Cables, Plates",
            warmUp = "3 min arm circles + reverse pec deck warm-up + wrist rolls.",
            coolDown = "4 min forearm flexor/extensor holds + cross-body shoulder stretch.",
            exerciseIds = listOf(
                "gym_arnold_press",
                "gym_cable_lateral_raise",
                "gym_reverse_pec_deck",
                "gym_reverse_wrist_curl",
                "gym_plate_pinch_hold",
                "gym_kb_suitcase_carry"
            ),
            minorSafe = true
        ),
        WorkoutPlan(
            id = "plan_gym_legs_core",
            title = "Legs, Glutes & Core Power",
            subtitle = "Balanced squat, single-leg, hamstring, calf, and spine-safe core conditioning.",
            environment = WorkoutPreference.GYM,
            categoryTag = "Lower Body",
            difficulty = ExperienceLevel.INTERMEDIATE,
            durationMinutes = 50,
            estimatedCalories = 325,
            equipmentNeeded = "Barbell/Dumbbells, Cable, Bench",
            warmUp = "5 min cycling + 90/90 hip switches + 10 bodyweight split squats.",
            coolDown = "5 min quad, hamstring, calf, and hip-flexor stretches.",
            exerciseIds = listOf(
                "gym_barbell_back_squat",
                "gym_bulgarian_split_squat",
                "gym_seated_leg_curl",
                "gym_standing_db_calf_raise",
                "gym_cable_kneeling_crunch",
                "gym_cable_woodchopper"
            ),
            minorSafe = false
        ),
        WorkoutPlan(
            id = "plan_gym_fullbody_athletic",
            title = "Athletic Total-Body Conditioning",
            subtitle = "Dynamic deadlift, thruster, and loaded carry combo for stamina and resilience.",
            environment = WorkoutPreference.GYM,
            categoryTag = "Full Body",
            difficulty = ExperienceLevel.ADVANCED,
            durationMinutes = 45,
            estimatedCalories = 340,
            equipmentNeeded = "Trap Bar / Dumbbells, Kettlebell",
            warmUp = "5 min dynamic walk + side lunges + Thread-the-Needle.",
            coolDown = "5 min calm stretching and diaphragmatic breathing.",
            exerciseIds = listOf(
                "gym_trap_bar_deadlift",
                "gym_db_thruster",
                "gym_kb_clean_press",
                "gym_hanging_tuck",
                "gym_loaded_march"
            ),
            minorSafe = false
        ),

        // ---------- HOME WORKOUTS ----------
        WorkoutPlan(
            id = "plan_home_fullbody_fresh",
            title = "Home Total Body (No Equipment)",
            subtitle = "Fresh everyday home session training every major muscle group in 25 minutes.",
            environment = WorkoutPreference.HOME,
            categoryTag = "Full Body",
            difficulty = ExperienceLevel.BEGINNER,
            durationMinutes = 25,
            estimatedCalories = 175,
            equipmentNeeded = "None (Mat Optional)",
            warmUp = "3 min High-Knee March + arm circles + Wall Angels.",
            coolDown = "4 min Thread-the-Needle + calm deep nasal breaths.",
            exerciseIds = listOf(
                "home_high_knee_march",
                "home_tempo_pushup",
                "home_split_squat",
                "home_prone_swimmer",
                "home_single_leg_bridge",
                "home_side_plank"
            ),
            minorSafe = true
        ),
        WorkoutPlan(
            id = "plan_home_upper_arms",
            title = "Home Upper Body, Arms & Grip",
            subtitle = "Balanced chest, back, shoulder, bicep, and forearm strength right at home.",
            environment = WorkoutPreference.HOME,
            categoryTag = "Upper Body",
            difficulty = ExperienceLevel.BEGINNER,
            durationMinutes = 26,
            estimatedCalories = 155,
            equipmentNeeded = "Towel, Backpack",
            warmUp = "3 min Wall Angels + shoulder rolls + wrist circles.",
            coolDown = "3 min forearm & doorway chest stretches.",
            exerciseIds = listOf(
                "home_tempo_pushup",
                "home_towel_door_row",
                "home_pike_pushup",
                "home_backpack_curl",
                "home_diamond_pushup",
                "home_towel_grip_squeeze"
            ),
            minorSafe = true
        ),
        WorkoutPlan(
            id = "plan_home_lower_sculpt",
            title = "Home Legs & Glutes",
            subtitle = "Single-leg balance, lateral hip strength, and calf endurance on your mat.",
            environment = WorkoutPreference.HOME,
            categoryTag = "Lower Body",
            difficulty = ExperienceLevel.BEGINNER,
            durationMinutes = 24,
            estimatedCalories = 180,
            equipmentNeeded = "Step & Wall",
            warmUp = "3 min 90/90 Hip Switch Flow + easy marching.",
            coolDown = "4 min calf, quad, and gentle hamstring stretches.",
            exerciseIds = listOf(
                "home_split_squat",
                "home_cossack_lunge",
                "home_single_leg_bridge",
                "home_single_calf_step",
                "home_step_burpee"
            ),
            minorSafe = true
        ),
        WorkoutPlan(
            id = "plan_home_core_shield",
            title = "Core Stability & Posture",
            subtitle = "Spine-safe abs, obliques, and deep back stabilizers with zero neck strain.",
            environment = WorkoutPreference.HOME,
            categoryTag = "Core",
            difficulty = ExperienceLevel.BEGINNER,
            durationMinutes = 20,
            estimatedCalories = 120,
            equipmentNeeded = "Mat (Optional)",
            warmUp = "2 min Thread-the-Needle + belly breathing.",
            coolDown = "3 min child's pose + slow exhalation reset.",
            exerciseIds = listOf(
                "home_hollow_tuck",
                "home_side_plank",
                "home_slow_bicycle",
                "home_bear_shoulder_tap",
                "home_prone_swimmer"
            ),
            minorSafe = true
        ),
        WorkoutPlan(
            id = "plan_home_mobility_reset",
            title = "Daily Mobility & Recovery Reset",
            subtitle = "Gentle low-impact flow opening hips, thoracic spine, and shoulders.",
            environment = WorkoutPreference.HOME,
            categoryTag = "Flexibility & Mobility",
            difficulty = ExperienceLevel.BEGINNER,
            durationMinutes = 15,
            estimatedCalories = 65,
            equipmentNeeded = "Mat & Wall",
            warmUp = "1 min calm diaphragmatic nasal breathing.",
            coolDown = "2 min quiet lying rest focusing on long exhales.",
            exerciseIds = listOf(
                "home_wall_angel",
                "home_thread_needle",
                "home_90_90_hip_flow",
                "home_cossack_lunge"
            ),
            minorSafe = true
        )
    )
}
