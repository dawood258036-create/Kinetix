package com.example.data.seed

import com.example.data.model.AnimationArchetype
import com.example.data.model.Exercise
import com.example.data.model.ExperienceLevel
import com.example.data.model.WorkoutPreference

internal object SeedHomeExercises {
    val all: List<Exercise> = listOf(
        // ---------- CHEST & UPPER BODY (HOME) ----------
        Exercise(
            id = "home_tempo_pushup",
            name = "Tempo Floor Push-Up",
            environment = WorkoutPreference.HOME,
            muscleGroup = "Chest",
            difficulty = ExperienceLevel.BEGINNER,
            equipment = "None (Bodyweight)",
            formSummary = "Slow 3-second lowering push-up building chest, shoulders, and rigid core tension.",
            startingPosition = "Hands slightly wider than shoulders under chest, glutes and core braced into one straight line.",
            steps = listOf(
                "Lower body smoothly over a calm 3-second count keeping elbows angled ~45°.",
                "Hover chest gently 1–2 cm above mat for 1 second.",
                "Press smoothly up returning to strong high-plank posture."
            ),
            postureCues = listOf("Zero hip sag or high piking", "Neutral neck looking just ahead of fingers", "Fingers spread wide"),
            breathing = "Inhale steadily down; exhale pressing upward.",
            commonMistakes = listOf("Rushing rapidly through half-range reps", "Flaring elbows straight out sideways", "Dropping chin toward floor"),
            safetyNotes = listOf("Use hands-elevated incline push-ups on a sturdy counter if form slips."),
            targetedMuscles = listOf("Pectoralis Major", "Anterior Deltoids", "Triceps", "Core"),
            beginnerModification = "Wall Push-Up or Couch-Incline Push-Up.",
            animationType = AnimationArchetype.PUSH,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 8–10 slow reps"
        ),
        Exercise(
            id = "home_diamond_pushup",
            name = "Narrow Diamond Push-Up",
            environment = WorkoutPreference.HOME,
            muscleGroup = "Upper Body",
            difficulty = ExperienceLevel.INTERMEDIATE,
            equipment = "None (Bodyweight)",
            formSummary = "Close-hand push-up emphasizing triceps and inner chest stability.",
            startingPosition = "Begin in high plank with thumbs and index fingers forming a comfortable triangle beneath sternum.",
            steps = listOf(
                "Keep elbows tucked neatly beside ribs while lowering chest toward hands.",
                "Pause softly near hands with core tight.",
                "Press away firmly until arms extend without locking hard."
            ),
            postureCues = listOf("Straight ear-to-ankle line", "Soft neutral wrists—widen slightly if strained", "Even shoulder balance"),
            breathing = "Inhale lowering chest; exhale pushing up.",
            commonMistakes = listOf("Flaring elbows aggressively wide", "Letting lower back arch", "Cramping wrists too close"),
            safetyNotes = listOf("Widen hand spacing slightly anytime wrists feel pinched."),
            targetedMuscles = listOf("Triceps", "Inner Pectorals", "Anterior Deltoids", "Core"),
            beginnerModification = "Perform close-grip push-ups on knees or hands elevated on a bench.",
            animationType = AnimationArchetype.PUSH,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 8–10 reps"
        ),
        Exercise(
            id = "home_pike_pushup",
            name = "Pike Shoulder Push-Up",
            environment = WorkoutPreference.HOME,
            muscleGroup = "Shoulders",
            difficulty = ExperienceLevel.INTERMEDIATE,
            equipment = "None (Bodyweight)",
            formSummary = "Equipment-free overhead pressing alternative sculpting shoulder strength and stability.",
            startingPosition = "From high plank, walk feet slightly forward lifting hips into an inverted V shape.",
            steps = listOf(
                "Gaze softly between feet while bending elbows diagonally back.",
                "Lower crown of head smoothly toward a point just ahead of fingertips.",
                "Press floor away strongly returning to the crisp inverted V."
            ),
            postureCues = listOf("Flat upper back—no neck rounding", "Bend knees slightly if hamstrings feel tight", "Controlled depth"),
            breathing = "Inhale lowering down; exhale pressing upward.",
            commonMistakes = listOf("Lowering straight between hands instead of ahead", "Collapsing head toward floor", "Flaring elbows too far"),
            safetyNotes = listOf("Place a folded towel beneath hands/head zone for comfort."),
            targetedMuscles = listOf("Anterior & Medial Deltoids", "Triceps", "Upper Traps", "Core"),
            beginnerModification = "Hold a static Downward-Dog Shoulder Tap or perform wall presses.",
            animationType = AnimationArchetype.PUSH,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 6–8 reps"
        ),

        // ---------- BACK & POSTURE (HOME) ----------
        Exercise(
            id = "home_towel_door_row",
            name = "Towel Doorframe Row",
            environment = WorkoutPreference.HOME,
            muscleGroup = "Back",
            difficulty = ExperienceLevel.BEGINNER,
            equipment = "Sturdy Towel & Doorframe",
            formSummary = "Safe home pulling exercise strengthening mid-back, lats, and grip without a pull-up bar.",
            startingPosition = "Loop a thick towel securely around a sturdy closed pillar/handle, lean back holding ends with straight arms and flat spine.",
            steps = listOf(
                "Keep body rigid like a straight board from heels to ears.",
                "Draw elbows closely past ribs pulling chest smoothly toward hands.",
                "Pause 1 second squeezing shoulder blades, then lower slowly."
            ),
            postureCues = listOf("Feet planted securely—never on slippery socks", "Shoulders packed down", "Neutral neck"),
            breathing = "Exhale pulling in; inhale leaning back.",
            commonMistakes = listOf("Letting hips sag behind shoulders", "Shrugging neck upward", "Using loose unverified anchor"),
            safetyNotes = listOf("Always test the anchor firmly with full caution before leaning weight."),
            targetedMuscles = listOf("Latissimus Dorsi", "Rhomboids", "Biceps", "Forearms"),
            beginnerModification = "Stand closer upright to decrease resistance angle.",
            animationType = AnimationArchetype.PULL,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 10–12 reps"
        ),
        Exercise(
            id = "home_prone_swimmer",
            name = "Prone Swimmer Back Reach",
            environment = WorkoutPreference.HOME,
            muscleGroup = "Back",
            difficulty = ExperienceLevel.BEGINNER,
            equipment = "Mat (Optional)",
            formSummary = "Active upper-back and shoulder-mobility strengthener countering rounded desk posture.",
            startingPosition = "Lie face down on mat with forehead hovered slightly, legs relaxed on floor, arms extended overhead.",
            steps = listOf(
                "Lift arms slightly off floor using upper back muscles.",
                "Sweep arms smoothly wide around toward lower back bending elbows gently.",
                "Hold 1 second, sweep cleanly back forward to overhead."
            ),
            postureCues = listOf("Gaze straight down at floor", "Glutes lightly active to protect lower back", "Move smoothly like swimming"),
            breathing = "Calm continuous breathing throughout the sweep.",
            commonMistakes = listOf("Cranking chin upward", "Dragging hands on mat", "Arching lower back hard"),
            safetyNotes = listOf("Keep lift low and pain-free focusing on shoulder blades."),
            targetedMuscles = listOf("Rhomboids", "Middle Traps", "Posterior Deltoids", "Rotator Cuff"),
            beginnerModification = "Perform bent-elbow Prone W Holds lifting just 2 inches.",
            animationType = AnimationArchetype.PRONE_PULL,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 8 slow sweeps"
        ),
        Exercise(
            id = "home_wall_angel",
            name = "Wall Angel Posture Glide",
            environment = WorkoutPreference.HOME,
            muscleGroup = "Upper Body",
            difficulty = ExperienceLevel.BEGINNER,
            equipment = "Flat Wall",
            formSummary = "Classic posture reset teaching shoulder blades to glide cleanly without rib flare.",
            startingPosition = "Stand with back, head, and glutes against a wall, feet 6 inches ahead, arms raised in goalpost position.",
            steps = listOf(
                "Press lower ribs gently toward wall without holding breath.",
                "Slide wrists and elbows slowly upward overhead as far as lower back stays flat.",
                "Glide smoothly back down drawing shoulder blades toward ribs."
            ),
            postureCues = listOf("Lower back stays soft and close to wall", "Avoid shrugging neck", "Stop sliding before wrists pop forward"),
            breathing = "Inhale gliding up; exhale gliding down.",
            commonMistakes = listOf("Arching ribs violently off wall", "Forcing painful overhead stretch", "Moving quickly"),
            safetyNotes = listOf("It is okay if forearms do not touch wall initially—improve gently."),
            targetedMuscles = listOf("Lower Trapezius", "Serratus Anterior", "Rotator Cuff", "Thoracic Spine"),
            beginnerModification = "Step feet slightly farther from wall or shorten range overhead.",
            animationType = AnimationArchetype.OVERHEAD_PRESS,
            minorSafe = true,
            recommendedSetsReps = "2 sets x 10 slow glides"
        ),

        // ---------- ARMS & FOREARMS (HOME) ----------
        Exercise(
            id = "home_backpack_curl",
            name = "Loaded Backpack Bicep Curl",
            environment = WorkoutPreference.HOME,
            muscleGroup = "Biceps",
            difficulty = ExperienceLevel.BEGINNER,
            equipment = "Backpack with Books or Water Bottles",
            formSummary = "Practical home arm curl providing adjustable resistance with zero gym equipment.",
            startingPosition = "Stand tall holding backpack handle/straps at hip height, elbows pinned softly at ribs.",
            steps = listOf(
                "Brace midsection and curl weight smoothly up toward front shoulders.",
                "Hold peak squeeze 1 second.",
                "Lower slowly over 3 seconds back to start."
            ),
            postureCues = listOf("Elbows stay fixed near torso", "Tall upright chest", "Zero torso sway"),
            breathing = "Exhale curling upward; inhale lowering down.",
            commonMistakes = listOf("Swinging hips forward", "Dropping weight quickly", "Letting straps twist wrists"),
            safetyNotes = listOf("Pad straps around palms and load evenly with soft items."),
            targetedMuscles = listOf("Biceps Brachii", "Brachialis", "Forearm Flexors"),
            beginnerModification = "Use two filled 1-liter water bottles held neutrally.",
            animationType = AnimationArchetype.CURL,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 12 reps"
        ),
        Exercise(
            id = "home_towel_grip_squeeze",
            name = "Towel Twist & Grip Squeeze",
            environment = WorkoutPreference.HOME,
            muscleGroup = "Forearms",
            difficulty = ExperienceLevel.BEGINNER,
            equipment = "Hand Towel",
            formSummary = "Joint-safe home forearm and wrist-endurance builder requiring only a towel.",
            startingPosition = "Sit or stand tall holding a rolled hand towel at chest height with both palms gripping firmly.",
            steps = listOf(
                "Wring the towel steadily as though squeezing water out for 5 full seconds.",
                "Relax briefly, reverse twist direction, and repeat.",
                "Keep shoulders down and wrists neutral."
            ),
            postureCues = listOf("Elbows gently bent at sides", "No shoulder hunching", "Steady calm tension"),
            breathing = "Steady relaxed nasal breaths during each squeeze.",
            commonMistakes = listOf("Holding breath tightly", "Twisting wrists sharply into pain", "Using overly stiff grip early on"),
            safetyNotes = listOf("Ease pressure gently if wrists or fingers feel fatigued."),
            targetedMuscles = listOf("Forearm Flexors & Extensors", "Grip Muscles"),
            beginnerModification = "Use softer continuous towel squeezes for 3 seconds each.",
            animationType = AnimationArchetype.WRIST_CURL,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 8 squeezes/direction"
        ),

        // ---------- LEGS & LOWER BODY (HOME) ----------
        Exercise(
            id = "home_split_squat",
            name = "Static Split Squat",
            environment = WorkoutPreference.HOME,
            muscleGroup = "Lower Body",
            difficulty = ExperienceLevel.BEGINNER,
            equipment = "None (Bodyweight)",
            formSummary = "High-stability single-leg strength builder improving balance and quad/glute power.",
            startingPosition = "Stand in a wide staggered stance (railroad tracks width), front foot flat, rear heel lifted.",
            steps = listOf(
                "Lower back knee softly straight down toward floor.",
                "Pause 1 second when both knees approach ~90° angles.",
                "Press evenly through front foot back up without locking knees hard."
            ),
            postureCues = listOf("Front knee tracks over middle toes", "Tall neutral spine", "Feet remain fixed between reps"),
            breathing = "Inhale lowering down; exhale driving tall.",
            commonMistakes = listOf("Placing feet on one tightrope line", "Slamming rear knee into mat", "Leaning heavily forward"),
            safetyNotes = listOf("Hold lightly onto a chair back if working on balance."),
            targetedMuscles = listOf("Quadriceps", "Glutes", "Hamstrings", "Calves"),
            beginnerModification = "Shorten range halfway down using a wall for support.",
            animationType = AnimationArchetype.LUNGE,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 10 reps/leg"
        ),
        Exercise(
            id = "home_single_leg_bridge",
            name = "Single-Leg Glute Bridge",
            environment = WorkoutPreference.HOME,
            muscleGroup = "Lower Body",
            difficulty = ExperienceLevel.INTERMEDIATE,
            equipment = "Mat (Optional)",
            formSummary = "Targeted glute-and-hamstring stabilizer leveling left/right hip strength.",
            startingPosition = "Lie on back knees bent, plant one foot flat near glutes and lift opposite knee toward chest gently.",
            steps = listOf(
                "Drive smoothly through planted heel lifting hips until torso forms a straight line.",
                "Keep both hip bones perfectly level—no tilting.",
                "Lower softly back to mat and finish reps before switching sides."
            ),
            postureCues = listOf("Avoid arching lower back", "Neck relaxed flat on floor", "Level pelvis throughout"),
            breathing = "Exhale lifting hips; inhale lowering down.",
            commonMistakes = listOf("Tilting pelvis sideways", "Overextending ribcage upward", "Pushing through toes only"),
            safetyNotes = listOf("Return to two-leg glute bridges if hamstrings cramp."),
            targetedMuscles = listOf("Gluteus Maximus", "Hamstrings", "Core Stabilizers"),
            beginnerModification = "Perform two-leg elevated bridges pausing 3 seconds at top.",
            animationType = AnimationArchetype.GLUTE_BRIDGE,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 10 reps/leg"
        ),
        Exercise(
            id = "home_cossack_lunge",
            name = "Side Lateral Lunge",
            environment = WorkoutPreference.HOME,
            muscleGroup = "Lower Body",
            difficulty = ExperienceLevel.BEGINNER,
            equipment = "None (Bodyweight)",
            formSummary = "Multi-planar lower-body lunge building hip mobility, groin strength, and knee resilience.",
            startingPosition = "Stand tall with feet wide apart, toes pointing mostly forward, hands clasped in front of chest.",
            steps = listOf(
                "Shift hips smoothly back and sideways bending one knee while keeping opposite leg straight.",
                "Keep planted heel flat and chest open facing forward.",
                "Drive evenly through bent foot back to center tall stance."
            ),
            postureCues = listOf("Hips push backward—never strictly knees forward", "Flat neutral spine", "Controlled depth"),
            breathing = "Inhale shifting sideways; exhale returning center.",
            commonMistakes = listOf("Heel lifting off floor", "Rounding back downward", "Dropping bent knee inward"),
            safetyNotes = listOf("Move slowly into hip stretch—never bounce at bottom."),
            targetedMuscles = listOf("Glutes", "Adductors", "Quadriceps", "Hip Mobility"),
            beginnerModification = "Shorten step width and perform gentle shallow shifts.",
            animationType = AnimationArchetype.SQUAT,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 8 reps/side"
        ),
        Exercise(
            id = "home_single_calf_step",
            name = "Step Single-Leg Calf Raise",
            environment = WorkoutPreference.HOME,
            muscleGroup = "Legs",
            difficulty = ExperienceLevel.BEGINNER,
            equipment = "Sturdy Step & Wall",
            formSummary = "Unilateral ankle-and-calf strength drill boosting balance and running economy.",
            startingPosition = "Stand on a sturdy step holding a wall lightly, ball of one foot planted with heel hanging free.",
            steps = listOf(
                "Lower heel calmly into comfortable stretch.",
                "Press smoothly up high onto the ball of your foot.",
                "Pause 1 full second before lowering slowly."
            ),
            postureCues = listOf("Keep ankle straight without rolling outward", "Tall posture", "Light fingertip balance support"),
            breathing = "Exhale lifting up; inhale lowering down.",
            commonMistakes = listOf("Bouncing fast using Achilles momentum", "Forcing painful stretch", "Hunching over railing"),
            safetyNotes = listOf("Switch to two-leg raises if calves feel overly tight."),
            targetedMuscles = listOf("Gastrocnemius", "Soleus", "Ankle Stabilizers"),
            beginnerModification = "Perform two-leg calf raises on flat ground.",
            animationType = AnimationArchetype.CALF_RAISE,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 12 reps/leg"
        ),

        // ---------- ABS & CORE (HOME) ----------
        Exercise(
            id = "home_side_plank",
            name = "Side Forearm Plank",
            environment = WorkoutPreference.HOME,
            muscleGroup = "Abs & Core",
            difficulty = ExperienceLevel.BEGINNER,
            equipment = "Mat (Optional)",
            formSummary = "Lateral core builder stabilizing obliques, hips, and lower back evenly.",
            startingPosition = "Lie on your side, elbow positioned directly beneath shoulder, feet stacked or staggered cleanly.",
            steps = listOf(
                "Lift hips smoothly off mat forming a straight diagonal line from head to ankles.",
                "Keep top shoulder open and head aligned with spine.",
                "Hold calmly breathing smoothly for 20–30 seconds per side."
            ),
            postureCues = listOf("Do not let hips sag downward", "Elbow stacked firmly under shoulder", "Forward gaze"),
            breathing = "Slow steady nasal inhales and exhales.",
            commonMistakes = listOf("Hips rolling forward or sagging", "Elbow placed far ahead of shoulder", "Holding breath"),
            safetyNotes = listOf("Drop bottom knee onto mat immediately for a joint-friendly variation."),
            targetedMuscles = listOf("Obliques", "Quadratus Lumborum", "Glute Medius", "Shoulders"),
            beginnerModification = "Knee Side Plank keeping bent bottom knee softly supported on mat.",
            animationType = AnimationArchetype.PLANK,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 20–30 sec/side"
        ),
        Exercise(
            id = "home_hollow_tuck",
            name = "Hollow Body Tuck Hold",
            environment = WorkoutPreference.HOME,
            muscleGroup = "Abs & Core",
            difficulty = ExperienceLevel.BEGINNER,
            equipment = "Mat (Optional)",
            formSummary = "Deep anterior core drill sealing the lower back firmly to the mat.",
            startingPosition = "Lie on back with knees pulled smoothly above hips at 90°, arms reaching lightly alongside thighs.",
            steps = listOf(
                "Press lower back flat into floor closing any arch gap.",
                "Gently lift shoulder blades just off mat gazing comfortably at knees.",
                "Hold calmly for 20–30 seconds while breathing steadily."
            ),
            postureCues = listOf("Zero gap under lower back", "Neck calm—no chin jamming into chest", "Gentle rib tuck"),
            breathing = "Short steady controlled breaths throughout hold.",
            commonMistakes = listOf("Arching lower back off mat", "Straining neck heavily forward", "Holding breath"),
            safetyNotes = listOf("Rest head gently on floor if neck tires before abs."),
            targetedMuscles = listOf("Rectus Abdominis", "Transverse Abdominis", "Hip Flexors"),
            beginnerModification = "Keep head rested on mat while holding tucked 90/90 legs.",
            animationType = AnimationArchetype.DEAD_BUG,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 20 sec hold"
        ),
        Exercise(
            id = "home_slow_bicycle",
            name = "Slow Bicycle Core March",
            environment = WorkoutPreference.HOME,
            muscleGroup = "Abs & Core",
            difficulty = ExperienceLevel.BEGINNER,
            equipment = "Mat (Optional)",
            formSummary = "Controlled oblique-and-core rotation performed strictly without neck pulling.",
            startingPosition = "Lie flat with fingertips lightly resting behind ears (elbows wide) and knees bent above hips.",
            steps = listOf(
                "Extend one leg smoothly forward at a comfortable angle.",
                "Rotate opposite shoulder gently toward bent knee keeping lower back flat.",
                "Pause half a second before alternating cleanly."
            ),
            postureCues = listOf("Rotate chest—never yank neck with hands", "Lower back stays glued down", "Slow rhythmic pace"),
            breathing = "Exhale gently on each cross-body rotation.",
            commonMistakes = listOf("Racing wildly side to side", "Pulling chin aggressively", "Arching back as leg lowers"),
            safetyNotes = listOf("Keep extended leg higher toward ceiling if lower back lifts."),
            targetedMuscles = listOf("Obliques", "Rectus Abdominis", "Deep Core"),
            beginnerModification = "Perform standing elbow-to-knee cross marches.",
            animationType = AnimationArchetype.CRUNCH,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 10 slow reps/side"
        ),
        Exercise(
            id = "home_bear_shoulder_tap",
            name = "Bear Plank Shoulder Tap",
            environment = WorkoutPreference.HOME,
            muscleGroup = "Abs & Core",
            difficulty = ExperienceLevel.INTERMEDIATE,
            equipment = "Mat (Optional)",
            formSummary = "Full-body anti-rotation drill training wrists, shoulders, quads, and deep core together.",
            startingPosition = "Begin on hands and knees with wrists under shoulders, knees under hips, hover knees just 1 inch above mat.",
            steps = listOf(
                "Brace midsection firmly so hips stay motionless.",
                "Lift one palm slowly to tap opposite shoulder for 1 second.",
                "Set hand quietly down and alternate sides smoothly."
            ),
            postureCues = listOf("Hips stay square like balancing a tray", "Flat neutral spine", "Knees stay close to floor"),
            breathing = "Exhale calmly on every shoulder tap.",
            commonMistakes = listOf("Swaying hips widely left and right", "Lifting knees high up", "Rushing taps"),
            safetyNotes = listOf("Keep knees softly resting on mat if learning stability first."),
            targetedMuscles = listOf("Core", "Shoulders", "Quadriceps", "Serratus Anterior"),
            beginnerModification = "Perform Shoulder Taps from a kneeling tabletop or wall plank.",
            animationType = AnimationArchetype.BIRD_DOG,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 8 taps/side"
        ),

        // ---------- FULL BODY & CARDIO (HOME) ----------
        Exercise(
            id = "home_step_burpee",
            name = "Low-Impact Step-Back Burpee",
            environment = WorkoutPreference.HOME,
            muscleGroup = "Full Body",
            difficulty = ExperienceLevel.BEGINNER,
            equipment = "None (Bodyweight)",
            formSummary = "Joint-friendly full-body conditioning move lifting heart rate cleanly without harsh jumping.",
            startingPosition = "Stand tall feet hip-width apart with core lightly braced.",
            steps = listOf(
                "Hinge hips and place hands securely on floor outside feet.",
                "Step one foot back at a time into a strong straight high plank.",
                "Step feet smoothly forward, stand tall, and reach arms overhead."
            ),
            postureCues = listOf("Hold crisp plank without sagging hips", "Whole feet flat before standing up", "Steady unhurried flow"),
            breathing = "Exhale stepping back; inhale stepping in; exhale standing tall.",
            commonMistakes = listOf("Rounding back when reaching floor", "Sagging hips in plank", "Holding breath"),
            safetyNotes = listOf("Elevate hands on a sturdy bench/chair for easier knee and wrist comfort."),
            targetedMuscles = listOf("Full Body", "Core", "Legs", "Shoulders", "Cardio"),
            beginnerModification = "Hands-elevated Step-Back Burpee onto a couch or chair edge.",
            animationType = AnimationArchetype.MOUNTAIN_CLIMBER,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 30 sec"
        ),
        Exercise(
            id = "home_high_knee_march",
            name = "Rhythmic High-Knee Jack",
            environment = WorkoutPreference.HOME,
            muscleGroup = "Full Body",
            difficulty = ExperienceLevel.BEGINNER,
            equipment = "None (Bodyweight)",
            formSummary = "Upbeat zero-equipment cardio warm-up raising circulation and joint warmth safely.",
            startingPosition = "Stand tall feet together, shoulders relaxed, arms bent softly at sides.",
            steps = listOf(
                "Drive one knee comfortably toward waist height while sweeping opposite arm upward.",
                "Land softly on midfoot and switch briskly in smooth rhythm.",
                "Keep chest upright throughout."
            ),
            postureCues = listOf("Stay tall—don't round forward to knee", "Quiet cushioned footsteps", "Lightly braced core"),
            breathing = "Steady continuous breathing every 2–3 steps.",
            commonMistakes = listOf("Slouching chest down", "Stomping loudly on heels", "Holding shoulders tense"),
            safetyNotes = listOf("March slowly anytime heart rate spikes too high."),
            targetedMuscles = listOf("Cardiorespiratory System", "Hip Flexors", "Calves", "Core"),
            beginnerModification = "Perform steady low-impact alternating step-jacks.",
            animationType = AnimationArchetype.CARDIO,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 40 sec"
        ),

        // ---------- MOBILITY & RECOVERY (HOME) ----------
        Exercise(
            id = "home_thread_needle",
            name = "Thread-the-Needle Twist",
            environment = WorkoutPreference.HOME,
            muscleGroup = "Mobility",
            difficulty = ExperienceLevel.BEGINNER,
            equipment = "Mat (Optional)",
            formSummary = "Restorative upper-back and shoulder stretch relieving stiffness from sitting or lifting.",
            startingPosition = "Start on all fours with palms under shoulders and knees under hips.",
            steps = listOf(
                "Inhale opening right arm softly upward toward ceiling.",
                "Exhale sliding right arm smoothly beneath your chest resting shoulder gently toward mat.",
                "Hold 2 calm breaths, unwind smoothly, and repeat before switching sides."
            ),
            postureCues = listOf("Keep hips stacked evenly over knees", "Move through mid-back gently", "Soft relaxed jaw"),
            breathing = "Inhale opening up; exhale threading under calmly.",
            commonMistakes = listOf("Forcing painful neck twist", "Collapsing hips sideways", "Moving hurriedly"),
            safetyNotes = listOf("Place a folded towel beneath shoulder or knees for extra cushion."),
            targetedMuscles = listOf("Thoracic Spine", "Rear Shoulders", "Rhomboids"),
            beginnerModification = "Shorten the slide so shoulder hovers comfortably above a pillow.",
            animationType = AnimationArchetype.LUNGE_ROTATION,
            minorSafe = true,
            recommendedSetsReps = "2 sets x 5 slow breaths/side"
        ),
        Exercise(
            id = "home_90_90_hip_flow",
            name = "90/90 Hip Mobility Switch",
            environment = WorkoutPreference.HOME,
            muscleGroup = "Mobility",
            difficulty = ExperienceLevel.BEGINNER,
            equipment = "Mat (Optional)",
            formSummary = "Smooth seated hip-rotation drill improving squat comfort and lower-back ease.",
            startingPosition = "Sit tall on mat with both knees bent 90° facing sideways, fingertips resting behind hips for light support.",
            steps = listOf(
                "Keep chest proud and slowly lift both knees upward toward ceiling.",
                "Smoothly rotate knees over to the opposite side until legs settle near 90/90.",
                "Pause 2 seconds feeling calm hip stretch before flowing back."
            ),
            postureCues = listOf("Tall proud spine", "Move gently without bouncing", "Use hands behind hips as needed"),
            breathing = "Exhale gently settling into each side; inhale lifting knees.",
            commonMistakes = listOf("Rounding back heavily", "Forcing painful knee torque", "Swinging legs quickly"),
            safetyNotes = listOf("Keep range comfortable—never push into sharp hip or knee pinching."),
            targetedMuscles = listOf("Hip Internal & External Rotators", "Glutes", "Lower Back"),
            beginnerModification = "Sit on a folded cushion to lift hips and ease rotation.",
            animationType = AnimationArchetype.MOBILITY,
            minorSafe = true,
            recommendedSetsReps = "2 sets x 8 slow switches"
        )
    )
}
