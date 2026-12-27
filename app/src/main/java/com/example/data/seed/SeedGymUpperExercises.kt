package com.example.data.seed

import com.example.data.model.AnimationArchetype
import com.example.data.model.Exercise
import com.example.data.model.ExperienceLevel
import com.example.data.model.WorkoutPreference

internal object SeedGymUpperExercises {
    val all: List<Exercise> = listOf(
        // ---------- CHEST (4) ----------
        Exercise(
            id = "gym_flat_db_press",
            name = "Flat Dumbbell Chest Press",
            environment = WorkoutPreference.GYM,
            muscleGroup = "Chest",
            difficulty = ExperienceLevel.BEGINNER,
            equipment = "Dumbbells, Flat Bench",
            formSummary = "Shoulder-friendly horizontal press allowing a natural converging arc and balanced arm strength.",
            startingPosition = "Lie flat with feet planted solidly, shoulder blades gently pinched down against the bench, dumbbells held directly above mid-chest with wrists neutral.",
            steps = listOf(
                "Lower both dumbbells smoothly over 2–3 seconds with elbows angled ~45° from your ribcage.",
                "Pause briefly when upper arms reach level with the bench pad.",
                "Press upward in a slight inward arc without banging the weights together.",
                "Keep shoulders tucked down firmly against the pad throughout."
            ),
            postureCues = listOf("Neutral wrists stacked directly over elbows", "Feet grounded throughout the set", "Ribs softly tucked—no excessive arch"),
            breathing = "Inhale lowering the dumbbells; exhale pressing back up.",
            commonMistakes = listOf("Flaring elbows out to 90°", "Dropping weights unevenly or too fast", "Lifting feet off the floor"),
            safetyNotes = listOf("Set dumbbells back onto your thighs before sitting up.", "Choose weights you can control cleanly for 10+ reps."),
            targetedMuscles = listOf("Pectoralis Major", "Anterior Deltoids", "Triceps"),
            beginnerModification = "Start with floor dumbbell presses to naturally limit shoulder stretch depth.",
            animationType = AnimationArchetype.BENCH_PRESS,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 10–12 reps"
        ),
        Exercise(
            id = "gym_incline_bb_press",
            name = "Incline Barbell Press",
            environment = WorkoutPreference.GYM,
            muscleGroup = "Chest",
            difficulty = ExperienceLevel.INTERMEDIATE,
            equipment = "Barbell, 30° Incline Bench",
            formSummary = "Focused upper-chest press using a controlled 30° angle to protect the front shoulders.",
            startingPosition = "Set bench to 30°, lie back with eyes under the bar, grip slightly wider than shoulders, thumbs wrapped securely.",
            steps = listOf(
                "Unrack bar steadily over your upper chest with arms extended.",
                "Lower slowly toward your upper sternum keeping elbows angled ~45°.",
                "Tap lightly without bouncing and press smoothly back up over the shoulders."
            ),
            postureCues = listOf("Keep shoulder blades pinned down on the pad", "Head rests comfortably on bench", "Glutes remain planted"),
            breathing = "Inhale during the slow descent; exhale firmly through the press.",
            commonMistakes = listOf("Setting bench too steep (45°+ shifts load to shoulders)", "Bouncing bar off upper chest", "Losing wrist alignment"),
            safetyNotes = listOf("Always use safety arms or a qualified spotter for barbell pressing."),
            targetedMuscles = listOf("Clavicular Pectorals", "Anterior Deltoids", "Triceps"),
            beginnerModification = "Substitute incline dumbbell presses with light weights until stability feels effortless.",
            animationType = AnimationArchetype.BENCH_PRESS,
            minorSafe = false,
            recommendedSetsReps = "3 sets x 8–10 reps"
        ),
        Exercise(
            id = "gym_pec_deck_fly",
            name = "Pec Deck Machine Fly",
            environment = WorkoutPreference.GYM,
            muscleGroup = "Chest",
            difficulty = ExperienceLevel.BEGINNER,
            equipment = "Pec Deck / Chest Fly Machine",
            formSummary = "Guided chest isolation arc with steady resistance and zero balancing demand.",
            startingPosition = "Adjust seat so handles align evenly with your mid-chest. Sit tall with back flat against pad and soft elbows.",
            steps = listOf(
                "Sweep handles smoothly forward in a hugging arc toward center.",
                "Hold the chest squeeze for 1 full second without shrugging shoulders.",
                "Open arms slowly back until hands align with shoulders."
            ),
            postureCues = listOf("Head and upper back stay flat on pad", "Fixed 15° elbow bend", "Smooth tempo—never let stack slam"),
            breathing = "Exhale closing arms together; inhale opening back wide.",
            commonMistakes = listOf("Letting handles yank shoulders far behind torso", "Using momentum from leaning forward", "Setting seat too high or low"),
            safetyNotes = listOf("Keep range strictly within comfortable shoulder mobility."),
            targetedMuscles = listOf("Pectoralis Major", "Anterior Deltoids"),
            beginnerModification = "Reduce range slightly on the open stretch and use light resistance.",
            animationType = AnimationArchetype.CHEST_FLY,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 12–15 reps"
        ),
        Exercise(
            id = "gym_low_high_cable_fly",
            name = "Low-to-High Cable Fly",
            environment = WorkoutPreference.GYM,
            muscleGroup = "Chest",
            difficulty = ExperienceLevel.INTERMEDIATE,
            equipment = "Dual Cable Machine",
            formSummary = "Upward scooping chest fly emphasizing the upper pectorals with constant cable tension.",
            startingPosition = "Set both pulleys to knee height, step forward in a staggered stance with palms facing forward and chest lifted.",
            steps = listOf(
                "Maintain a soft fixed bend in both elbows.",
                "Sweep hands smoothly upward and inward to chin/upper-chest height.",
                "Pause for 1 second, then lower back down slowly under control."
            ),
            postureCues = listOf("Staggered stance stabilizes lower back", "Shoulders stay down away from ears", "Even arc left and right"),
            breathing = "Exhale sweeping upward; inhale returning down.",
            commonMistakes = listOf("Turning the fly into a biceps curl", "Leaning backward to hoist heavier load", "Shrugging upper traps"),
            safetyNotes = listOf("Use lighter weights than pressing movements to protect shoulder tendons."),
            targetedMuscles = listOf("Upper Pectorals", "Anterior Deltoids", "Core"),
            beginnerModification = "Perform single-arm low-to-high band flies standing beside a doorway anchor.",
            animationType = AnimationArchetype.CHEST_FLY,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 12 reps"
        ),

        // ---------- BACK (4) ----------
        Exercise(
            id = "gym_chest_supported_row",
            name = "Chest-Supported DB Row",
            environment = WorkoutPreference.GYM,
            muscleGroup = "Back",
            difficulty = ExperienceLevel.BEGINNER,
            equipment = "Dumbbells, Incline Bench",
            formSummary = "Spine-friendly mid-back row that eliminates lower-back fatigue and torso swinging.",
            startingPosition = "Set bench to ~35°, lie chest-down with toes planted and arms hanging naturally beneath shoulders holding dumbbells.",
            steps = listOf(
                "Keep chin tucked slightly so neck stays aligned with your back.",
                "Drive elbows upward and back toward your ribs while squeezing shoulder blades together.",
                "Pause 1 second at top, then lower smoothly to full relaxed hang."
            ),
            postureCues = listOf("Chest stays firmly against pad—no lifting up", "Lead with elbows rather than wrists", "Keep shoulders down away from ears"),
            breathing = "Exhale rowing upward; inhale lowering slowly.",
            commonMistakes = listOf("Heaving chest off the bench", "Cranking head upward", "Shortening the stretch at bottom"),
            safetyNotes = listOf("Ideal row choice for beginners and anyone protecting their lower back."),
            targetedMuscles = listOf("Rhomboids", "Middle Trapezius", "Latissimus Dorsi", "Rear Deltoids"),
            beginnerModification = "Use light dumbbells focusing on a clear 2-second hold at peak squeeze.",
            animationType = AnimationArchetype.BENT_ROW,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 10–12 reps"
        ),
        Exercise(
            id = "gym_neutral_lat_pulldown",
            name = "Neutral-Grip Lat Pulldown",
            environment = WorkoutPreference.GYM,
            muscleGroup = "Back",
            difficulty = ExperienceLevel.BEGINNER,
            equipment = "Lat Pulldown, V-Handle",
            formSummary = "Joint-friendly vertical pull using palms-facing grip to maximize lat engagement.",
            startingPosition = "Lock thighs gently under pad, grip V-handle or close parallel bar, sit tall with a slight 10° backward lean.",
            steps = listOf(
                "Pull shoulder blades gently downward to initiate the motion.",
                "Drive elbows straight down close to your sides until handle touches upper chest.",
                "Return smoothly overhead until arms reach straight without shrugging hard."
            ),
            postureCues = listOf("Proud chest stays open", "Minimal torso sway", "Wrists straight throughout"),
            breathing = "Exhale pulling handle down; inhale extending back up.",
            commonMistakes = listOf("Swinging hips backward violently", "Rounding forward at bottom of pull", "Using bicep jerk instead of lat drive"),
            safetyNotes = listOf("Never let the weight stack crash down between repetitions."),
            targetedMuscles = listOf("Latissimus Dorsi", "Teres Major", "Biceps", "Rhomboids"),
            beginnerModification = "Start with light cable resistance practicing slow 3-second lowering.",
            animationType = AnimationArchetype.LAT_PULLDOWN,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 10–12 reps"
        ),
        Exercise(
            id = "gym_straight_arm_pulldown",
            name = "Straight-Arm Cable Pulldown",
            environment = WorkoutPreference.GYM,
            muscleGroup = "Back",
            difficulty = ExperienceLevel.INTERMEDIATE,
            equipment = "High Cable, Straight Bar or Rope",
            formSummary = "Targeted lat isolation drill teaching pure shoulder extension without arm fatigue.",
            startingPosition = "Stand facing a high pulley with slight hip hinge, flat spine, arms extended forward overhead with soft elbows.",
            steps = listOf(
                "Keep elbows nearly straight and press bar down in a smooth arc toward your thighs.",
                "Squeeze lats firmly for 1 second with ribs braced down.",
                "Guide bar slowly back overhead without letting torso rise upright."
            ),
            postureCues = listOf("Flat neutral back throughout", "Fixed gentle elbow bend", "Shoulders packed down"),
            breathing = "Exhale sweeping bar to thighs; inhale returning overhead.",
            commonMistakes = listOf("Bending elbows deeply into a tricep pushdown", "Arching lower back when arms go up", "Using overly heavy load"),
            safetyNotes = listOf("Keep weight moderate so your lower back stays calm and locked."),
            targetedMuscles = listOf("Latissimus Dorsi", "Teres Major", "Posterior Deltoids", "Core"),
            beginnerModification = "Use a light resistance band anchored to the top of a door.",
            animationType = AnimationArchetype.LAT_PULLDOWN,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 12–15 reps"
        ),
        Exercise(
            id = "gym_single_arm_cable_row",
            name = "Single-Arm Seated Cable Row",
            environment = WorkoutPreference.GYM,
            muscleGroup = "Back",
            difficulty = ExperienceLevel.BEGINNER,
            equipment = "Low Cable, D-Handle",
            formSummary = "Balanced unilateral row building symmetry and anti-rotation core stability.",
            startingPosition = "Sit upright facing low pulley with soft knees, feet planted, free hand braced lightly on thigh or hip.",
            steps = listOf(
                "Keep shoulders square while pulling handle smoothly past your ribs.",
                "Pause 1 second squeezing shoulder blade gently toward spine.",
                "Extend arm slowly forward without twisting your torso."
            ),
            postureCues = listOf("Zero lower-back rounding", "Square hips and shoulders", "Slow controlled tempo"),
            breathing = "Exhale pulling handle back; inhale extending forward.",
            commonMistakes = listOf("Twisting spine violently for momentum", "Shrugging shoulder upward", "Letting torso slump forward"),
            safetyNotes = listOf("Perform equal reps on both arms starting with your weaker side."),
            targetedMuscles = listOf("Latissimus Dorsi", "Rhomboids", "Obliques", "Biceps"),
            beginnerModification = "Use a light resistance band looped around a sturdy post.",
            animationType = AnimationArchetype.PULL,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 10–12 reps/side"
        ),

        // ---------- SHOULDERS (4) ----------
        Exercise(
            id = "gym_arnold_press",
            name = "Seated Arnold Dumbbell Press",
            environment = WorkoutPreference.GYM,
            muscleGroup = "Shoulders",
            difficulty = ExperienceLevel.INTERMEDIATE,
            equipment = "Dumbbells, Upright Bench",
            formSummary = "Smooth rotating overhead press recruiting front and side deltoids through a safe arc.",
            startingPosition = "Sit upright against bench back (~85°), hold light dumbbells at chin height with palms facing your chest.",
            steps = listOf(
                "Smoothly rotate palms outward while pressing dumbbells upward overhead.",
                "Finish with arms extended straight above shoulders without locking hard.",
                "Lower slowly while rotating palms smoothly back toward your face."
            ),
            postureCues = listOf("Lower back stays neutral against pad", "Smooth unhurried rotation", "Wrists stacked cleanly"),
            breathing = "Exhale pressing up; inhale rotating down.",
            commonMistakes = listOf("Arching lower back aggressively", "Rotating too quickly with heavy weights", "Stopping short of ear height"),
            safetyNotes = listOf("Use lighter weights than standard presses to protect rotator cuff tendons."),
            targetedMuscles = listOf("Anterior & Medial Deltoids", "Triceps", "Rotator Cuff"),
            beginnerModification = "Perform standard neutral-grip seated overhead presses first.",
            animationType = AnimationArchetype.OVERHEAD_PRESS,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 10 reps"
        ),
        Exercise(
            id = "gym_cable_lateral_raise",
            name = "Cable Lateral Raise",
            environment = WorkoutPreference.GYM,
            muscleGroup = "Shoulders",
            difficulty = ExperienceLevel.BEGINNER,
            equipment = "Low Cable, D-Handle",
            formSummary = "Constant-tension side shoulder raise strengthening medial deltoids from the very start.",
            startingPosition = "Stand sideways beside a low cable pulley holding the handle in your outer hand with soft elbow bend.",
            steps = listOf(
                "Brace core lightly and sweep your working arm slightly forward (~15°) out to shoulder height.",
                "Pause briefly at shoulder height without shrugging neck.",
                "Lower smoothly back in front of thigh controlling the cable tension."
            ),
            postureCues = listOf("Keep shoulder blade depressed", "Tall steady torso—no side lean", "Pinky slightly below thumb"),
            breathing = "Exhale lifting outward; inhale lowering down.",
            commonMistakes = listOf("Swinging hips to yank weight up", "Raising arm far above shoulder height", "Using heavy resistance"),
            safetyNotes = listOf("Prioritize silky control over load for healthy shoulder joints."),
            targetedMuscles = listOf("Medial Deltoids", "Supraspinatus", "Upper Traps"),
            beginnerModification = "Use a very light dumbbell or loop band seated on a bench.",
            animationType = AnimationArchetype.LATERAL,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 12–15 reps/side"
        ),
        Exercise(
            id = "gym_reverse_pec_deck",
            name = "Reverse Pec Deck Rear Delt Fly",
            environment = WorkoutPreference.GYM,
            muscleGroup = "Shoulders",
            difficulty = ExperienceLevel.BEGINNER,
            equipment = "Pec Deck / Rear Delt Machine",
            formSummary = "Posture-restoring rear shoulder machine isolating upper back muscles cleanly.",
            startingPosition = "Face the machine pad with chest resting lightly against it, grips set at shoulder height, palms facing down or inward.",
            steps = listOf(
                "Keep elbows softly bent and sweep arms smoothly outward and slightly back.",
                "Stop when hands align with shoulders—avoid over-pinching back aggressively.",
                "Return slowly under control without letting the stack drop."
            ),
            postureCues = listOf("Chest stays glued to front pad", "Neck neutral gazing forward", "Shoulders stay low"),
            breathing = "Exhale sweeping wide; inhale returning forward.",
            commonMistakes = listOf("Shrugging shoulders up toward ears", "Using too much weight and bending elbows sharply", "Jerking torso off pad"),
            safetyNotes = listOf("Light load gives dramatically better rear-deltoid control."),
            targetedMuscles = listOf("Posterior Deltoids", "Rhomboids", "Middle Trapezius"),
            beginnerModification = "Perform seated bent-over band pull-aparts with light tension.",
            animationType = AnimationArchetype.FACE_PULL,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 12–15 reps"
        ),
        Exercise(
            id = "gym_standing_bb_ohp",
            name = "Standing Barbell Overhead Press",
            environment = WorkoutPreference.GYM,
            muscleGroup = "Shoulders",
            difficulty = ExperienceLevel.ADVANCED,
            equipment = "Barbell, Squat Rack",
            formSummary = "Classic full-body vertical press developing shoulder strength, core bracing, and overhead stability.",
            startingPosition = "Set bar at collarbone height, grip slightly wider than shoulders, elbows tucked slightly forward, feet hip-width apart.",
            steps = listOf(
                "Squeeze glutes and brace midsection firmly.",
                "Tuck chin back slightly as you press bar straight overhead in line with your midfoot.",
                "Once bar clears forehead, gently shift head forward under bar.",
                "Lower with control back to upper chest."
            ),
            postureCues = listOf("No lower-back hyperextension", "Stacked wrists above elbows", "Glutes stay gently tight"),
            breathing = "Inhale at collarbone; exhale pressing overhead past forehead.",
            commonMistakes = listOf("Leaning backward into a standing incline press", "Flaring elbows straight out sideways", "Locking knees awkwardly"),
            safetyNotes = listOf("Start with empty bar or light dumbbells until overhead mobility is solid."),
            targetedMuscles = listOf("Deltoids", "Triceps", "Upper Traps", "Core"),
            beginnerModification = "Use light seated dumbbells against a supportive upright bench.",
            animationType = AnimationArchetype.OVERHEAD_PRESS,
            minorSafe = false,
            recommendedSetsReps = "3 sets x 6–8 reps"
        )
    )
}
