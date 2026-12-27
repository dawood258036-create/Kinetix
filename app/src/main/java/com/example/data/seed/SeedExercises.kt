package com.example.data.seed

import com.example.data.model.Exercise

object SeedExercises {

    val gymMuscleGroups = listOf(
        "Chest", "Back", "Shoulders", "Biceps", "Triceps",
        "Forearms", "Legs", "Abs & Core", "Full Body"
    )

    val homeCategories = listOf(
        "Full Body", "Upper Body", "Lower Body", "Abs & Core",
        "Mobility", "Chest", "Back", "Shoulders", "Biceps", "Forearms", "Legs"
    )

    val all: List<Exercise> =
        SeedGymUpperExercises.all +
            SeedGymArmsCoreLegsExercises.all +
            SeedHomeExercises.all
}
