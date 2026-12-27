package com.example.data.seed

import com.example.data.model.AnimationArchetype
import com.example.data.model.Exercise
import com.example.data.model.ExperienceLevel
import com.example.data.model.WorkoutPreference

internal object SeedGymArmsCoreLegsExercises {
    val all: List<Exercise> = listOf(
        // ---------- BICEPS (4) ----------
        Exercise(
            id = "gym_incline_db_curl",
            name = "Incline Dumbbell Curl",
            environment = WorkoutPreference.GYM,
            muscleGroup = "Biceps",
            difficulty = ExperienceLevel.INTERMEDIATE,
            equipment = "Dumbbells, 45° Bench",
            formSummary = "Strict stretched-position bicep curl with back support that prevents swinging.",
            startingPosition = "Sit back against a 45° incline bench, letting arms hang straight down beside torso holding light dumbbells palms forward.",
            steps = listOf(
                "Keep upper arms pointing vertically down as you curl both dumbbells smoothly upward.",
                "Hold peak squeeze for 1 second without drifting elbows forward.",
                "Lower slowly over 3 seconds back to full gentle stretch."
            ),
            postureCues = listOf("Shoulders rest gently against bench pad", "Keep wrists straight", "Zero hip momentum"),
            breathing = "Exhale curling up; inhale lowering slowly.",
            commonMistakes = listOf("Pulling elbows forward during curl", "Using heavy weights that strain front shoulders", "Cutting bottom range short"),
            safetyNotes = listOf("Choose lighter weights than standing curls to protect bicep tendons."),
            targetedMuscles = listOf("Biceps Brachii (Long Head)", "Brachialis"),
            beginnerModification = "Sit upright at ~75° instead of 45° to reduce shoulder stretch.",
            animationType = AnimationArchetype.CURL,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 10–12 reps"
        ),
        Exercise(
            id = "gym_ez_preacher_curl",
            name = "EZ-Bar Preacher Curl",
            environment = WorkoutPreference.GYM,
            muscleGroup = "Biceps",
            difficulty = ExperienceLevel.BEGINNER,
            equipment = "EZ-Curl Bar, Preacher Bench",
            formSummary = "Locked-arm curl isolating the biceps cleanly with comfortable angled wrists.",
            startingPosition = "Adjust seat so armpits rest snugly over top of angled pad, upper arms flush against pad holding EZ-bar.",
            steps = listOf(
                "Curl bar smoothly upward until forearms approach vertical.",
                "Pause 1 second without lifting elbows off pad.",
                "Lower steadily stopping just short of snapping elbows fully straight."
            ),
            postureCues = listOf("Back of upper arms stay glued to pad", "Neutral comfortable wrists on angled grip", "Keep shoulders relaxed"),
            breathing = "Exhale curling up; inhale lowering slowly.",
            commonMistakes = listOf("Dropping weight suddenly into full lockout", "Hunching neck forward", "Using body weight to heave bar"),
            safetyNotes = listOf("Never drop into hyperextension at the bottom under load."),
            targetedMuscles = listOf("Biceps Brachii", "Brachialis"),
            beginnerModification = "Use a single light dumbbell on the preacher pad one arm at a time.",
            animationType = AnimationArchetype.CURL,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 10–12 reps"
        ),
        Exercise(
            id = "gym_cable_hammer_curl",
            name = "Cable Rope Hammer Curl",
            environment = WorkoutPreference.GYM,
            muscleGroup = "Biceps",
            difficulty = ExperienceLevel.BEGINNER,
            equipment = "Low Cable, Rope Attachment",
            formSummary = "Continuous-tension neutral-grip curl strengthening upper arms and forearm stabilizers.",
            startingPosition = "Stand tall facing low pulley holding rope ends thumbs pointing upward, elbows pinned lightly at ribs.",
            steps = listOf(
                "Curl rope smoothly upward keeping palms facing each other.",
                "Pause briefly at top squeeze with shoulders calm.",
                "Lower steadily controlling the pull of the cable back to start."
            ),
            postureCues = listOf("Elbows stay tucked near sides", "Neutral wrists throughout", "Tall posture, core lightly braced"),
            breathing = "Exhale curling upward; inhale lowering down.",
            commonMistakes = listOf("Leaning backward with hips", "Flaring elbows outward", "Rushing eccentric lowering"),
            safetyNotes = listOf("Very wrist-friendly option for beginners."),
            targetedMuscles = listOf("Brachioradialis", "Brachialis", "Biceps Brachii"),
            beginnerModification = "Use light dumbbells or a loop band underfoot.",
            animationType = AnimationArchetype.CURL,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 12 reps"
        ),
        Exercise(
            id = "gym_concentration_curl",
            name = "Concentration Dumbbell Curl",
            environment = WorkoutPreference.GYM,
            muscleGroup = "Biceps",
            difficulty = ExperienceLevel.BEGINNER,
            equipment = "Dumbbell, Flat Bench",
            formSummary = "Slow mind-muscle isolation curl eliminating all body swing.",
            startingPosition = "Sit on a bench edge with knees wide, brace back of upper arm firmly against inner thigh holding a light dumbbell.",
            steps = listOf(
                "Curl dumbbell smoothly toward front shoulder with palm turned up.",
                "Hold 1 second at top squeezing calmly.",
                "Lower slowly over 2–3 seconds to smooth extension."
            ),
            postureCues = listOf("Upper arm stays anchored on thigh", "Free hand rests lightly on opposite knee", "Keep shoulders level"),
            breathing = "Exhale lifting; inhale lowering slowly.",
            commonMistakes = listOf("Swinging shoulder forward", "Bending wrist tightly inward", "Rushing repetitions"),
            safetyNotes = listOf("Start on your weaker arm and match reps evenly."),
            targetedMuscles = listOf("Biceps Brachii (Short Head)", "Brachialis"),
            beginnerModification = "Use a very light weight focusing purely on smooth tempo.",
            animationType = AnimationArchetype.CURL,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 12 reps/arm"
        ),

        // ---------- TRICEPS (4) ----------
        Exercise(
            id = "gym_ez_skull_crusher",
            name = "Lying EZ-Bar Tricep Extension",
            environment = WorkoutPreference.GYM,
            muscleGroup = "Triceps",
            difficulty = ExperienceLevel.INTERMEDIATE,
            equipment = "EZ-Curl Bar, Flat Bench",
            formSummary = "Effective tricep mass-and-strength exercise performed with controlled elbow alignment.",
            startingPosition = "Lie flat on bench holding EZ-bar directly over chest with arms slightly angled back (~15° past vertical).",
            steps = listOf(
                "Keep upper arms still and slowly bend elbows to lower bar toward forehead/crown.",
                "Stop smoothly before elbows flare widely.",
                "Extend forearms cleanly back up to starting line."
            ),
            postureCues = listOf("Elbows point forward/ceiling—never flared wide", "Back flat with feet grounded", "Wrists neutral"),
            breathing = "Inhale lowering bar; exhale extending up.",
            commonMistakes = listOf("Dropping bar fast toward face", "Flaring elbows far outward", "Using shoulders to heave weight"),
            safetyNotes = listOf("Always maintain full control above the head—light dumbbells are safer solo."),
            targetedMuscles = listOf("Triceps Brachii (Long & Lateral Heads)"),
            beginnerModification = "Use two light dumbbells lowering beside temples with neutral palms.",
            animationType = AnimationArchetype.EXTENSION,
            minorSafe = false,
            recommendedSetsReps = "3 sets x 10–12 reps"
        ),
        Exercise(
            id = "gym_cable_overhead_ext",
            name = "Overhead Cable Rope Extension",
            environment = WorkoutPreference.GYM,
            muscleGroup = "Triceps",
            difficulty = ExperienceLevel.BEGINNER,
            equipment = "Cable Machine, Rope",
            formSummary = "Smooth long-head tricep extension offering constant tension without joint shock.",
            startingPosition = "Stand facing away from pulley in a staggered stance, lean forward ~20°, holding rope ends behind head.",
            steps = listOf(
                "Brace midsection and extend forearms smoothly forward and slightly out.",
                "Hold peak contraction for 1 second.",
                "Bend elbows slowly returning rope behind head with control."
            ),
            postureCues = listOf("Ribs stay tucked—no lower-back arch", "Elbows steady near temples", "Balanced staggered stance"),
            breathing = "Exhale extending forward; inhale returning back.",
            commonMistakes = listOf("Over-arching lower back", "Flaring elbows wildly", "Using excessive load"),
            safetyNotes = listOf("Step forward carefully when starting and finishing the set."),
            targetedMuscles = listOf("Triceps Brachii (Long Head)"),
            beginnerModification = "Use a light resistance band anchored behind you at shoulder height.",
            animationType = AnimationArchetype.EXTENSION,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 12–15 reps"
        ),
        Exercise(
            id = "gym_vbar_pushdown",
            name = "V-Bar Tricep Pressdown",
            environment = WorkoutPreference.GYM,
            muscleGroup = "Triceps",
            difficulty = ExperienceLevel.BEGINNER,
            equipment = "High Cable, V-Bar",
            formSummary = "Stable heavy-friendly tricep isolation movement building crisp elbow lockout.",
            startingPosition = "Stand tall facing high pulley, lean forward slightly, tuck elbows close to sides holding angled V-bar.",
            steps = listOf(
                "Press bar smoothly downward until arms are straight beside thighs.",
                "Pause briefly without shrugging shoulders.",
                "Control return until forearms rise slightly past parallel."
            ),
            postureCues = listOf("Upper arms remain stationary", "Neutral straight wrists", "Core softly engaged"),
            breathing = "Exhale pushing down; inhale returning upward.",
            commonMistakes = listOf("Letting elbows drift forward and back", "Leaning entire bodyweight downward", "Bouncing at bottom"),
            safetyNotes = listOf("Stop immediately if you notice sharp elbow tendon soreness."),
            targetedMuscles = listOf("Triceps Brachii (Lateral & Medial Heads)"),
            beginnerModification = "Perform with a softer rope attachment for freer wrist rotation.",
            animationType = AnimationArchetype.PUSHDOWN,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 12 reps"
        ),
        Exercise(
            id = "gym_db_kickback",
            name = "Supported Dumbbell Kickback",
            environment = WorkoutPreference.GYM,
            muscleGroup = "Triceps",
            difficulty = ExperienceLevel.BEGINNER,
            equipment = "Light Dumbbell, Bench",
            formSummary = "Precision peak-contraction tricep exercise supported cleanly by a bench.",
            startingPosition = "Place one knee and hand on bench like a tabletop, pin opposite upper arm parallel alongside ribs holding a light dumbbell.",
            steps = listOf(
                "Extend elbow smoothly backward until arm is completely straight behind you.",
                "Squeeze tricep for 1 full second.",
                "Lower forearm slowly to 90° without letting elbow drop."
            ),
            postureCues = listOf("Flat neutral spine", "Upper arm stays parallel to floor", "Zero swinging"),
            breathing = "Exhale extending back; inhale lowering forearm.",
            commonMistakes = listOf("Swinging upper arm like a pendulum", "Using heavy weights", "Twisting torso open"),
            safetyNotes = listOf("Use very light weight—form drives results here."),
            targetedMuscles = listOf("Triceps Brachii"),
            beginnerModification = "Use a light water bottle or cable kickback handle.",
            animationType = AnimationArchetype.PUSHDOWN,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 12–15 reps/arm"
        ),

        // ---------- FOREARMS (4) ----------
        Exercise(
            id = "gym_reverse_wrist_curl",
            name = "Reverse Dumbbell Wrist Curl",
            environment = WorkoutPreference.GYM,
            muscleGroup = "Forearms",
            difficulty = ExperienceLevel.BEGINNER,
            equipment = "Light Dumbbells, Bench",
            formSummary = "Essential wrist-extensor exercise balancing heavy gripping and preventing elbow strain.",
            startingPosition = "Sit on bench with forearms resting flat on thighs, palms facing down, wrists just past knees.",
            steps = listOf(
                "Lift knuckles smoothly upward extending strictly at the wrists.",
                "Hold 1 second at top.",
                "Lower slowly back to gentle stretch."
            ),
            postureCues = listOf("Forearms stay flat against thighs", "Smooth slow motion", "Relaxed shoulders"),
            breathing = "Calm natural breaths throughout the set.",
            commonMistakes = listOf("Using too much weight", "Lifting forearms off thighs", "Jerking rapidly"),
            safetyNotes = listOf("Tendons adapt slowly—keep loads light and reps clean."),
            targetedMuscles = listOf("Forearm Extensors", "Wrist Stabilizers"),
            beginnerModification = "Perform unloaded wrist extensions or gentle band lifts.",
            animationType = AnimationArchetype.WRIST_CURL,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 15 reps"
        ),
        Exercise(
            id = "gym_plate_pinch_hold",
            name = "Plate Pinch Grip Hold",
            environment = WorkoutPreference.GYM,
            muscleGroup = "Forearms",
            difficulty = ExperienceLevel.BEGINNER,
            equipment = "Smooth Weight Plates",
            formSummary = "Isometric thumb-and-finger grip trainer building real-world hand strength.",
            startingPosition = "Stand tall pinching two light flat plates smooth-sides-out beside your hips with shoulders packed down.",
            steps = listOf(
                "Hold plates firmly for 20–35 seconds with calm posture.",
                "Keep shoulders level and ribs stacked above hips.",
                "Set plates down cleanly over a soft rubber mat."
            ),
            postureCues = listOf("Zero leaning sideways", "Tall crown of head", "Steady grip without breath-holding"),
            breathing = "Slow steady nasal breathing during the entire hold.",
            commonMistakes = listOf("Dropping plates carelessly near toes", "Hunching shoulders forward", "Starting too heavy"),
            safetyNotes = listOf("Keep feet clear beneath plates in case grip slips."),
            targetedMuscles = listOf("Thumb & Finger Flexors", "Forearms"),
            beginnerModification = "Hold a thick hardcover book or folded towel squeeze.",
            animationType = AnimationArchetype.CARRY,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 25 sec hold"
        ),
        Exercise(
            id = "gym_behind_back_wrist_curl",
            name = "Behind-Back Wrist Curl",
            environment = WorkoutPreference.GYM,
            muscleGroup = "Forearms",
            difficulty = ExperienceLevel.INTERMEDIATE,
            equipment = "Light Barbell or Dumbbells",
            formSummary = "Standing forearm flexor curl protecting wrists with natural hanging alignment.",
            startingPosition = "Stand tall holding a light bar behind glutes with palms facing backward.",
            steps = listOf(
                "Let bar roll slightly toward fingers safely.",
                "Curl knuckles smoothly upward using only wrist flexion.",
                "Lower slowly with full control."
            ),
            postureCues = listOf("Tall posture—avoid rounding forward", "Soft knees", "Controlled wrist-only motion"),
            breathing = "Steady even breaths with no breath-holding.",
            commonMistakes = listOf("Shrugging traps upward", "Dropping bar rapidly", "Bending elbows"),
            safetyNotes = listOf("Use light resistance to avoid wrist irritation."),
            targetedMuscles = listOf("Forearm Flexors", "Grip Muscles"),
            beginnerModification = "Perform seated forearm wrist curls resting on thighs.",
            animationType = AnimationArchetype.WRIST_CURL,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 15 reps"
        ),
        Exercise(
            id = "gym_kb_suitcase_carry",
            name = "Kettlebell Suitcase Carry",
            environment = WorkoutPreference.GYM,
            muscleGroup = "Forearms",
            difficulty = ExperienceLevel.BEGINNER,
            equipment = "Single Kettlebell or Dumbbell",
            formSummary = "Unilateral loaded walk challenging grip endurance, shoulder stability, and deep obliques.",
            startingPosition = "Hinge at hips to lift a single kettlebell on one side, stand tall with shoulders strictly level.",
            steps = listOf(
                "Walk slowly with crisp short steps for 25–30 seconds.",
                "Actively resist leaning sideways toward or away from the weight.",
                "Set bell down with a hinge, switch hands, and repeat."
            ),
            postureCues = listOf("Both shoulders stay perfectly level", "Ribs stacked over pelvis", "Straight-ahead gaze"),
            breathing = "Controlled rhythmic nasal breaths keeping core braced.",
            commonMistakes = listOf("Leaning sideways like a teapot", "Rounding lower back picking up bell", "Rushing stride"),
            safetyNotes = listOf("Start light so grip and obliques work cleanly together."),
            targetedMuscles = listOf("Forearms", "Grip", "Obliques", "Quadratus Lumborum"),
            beginnerModification = "Use a light dumbbell or walk shorter 15-second intervals.",
            animationType = AnimationArchetype.CARRY,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 25 sec/side"
        ),

        // ---------- LEGS (4) ----------
        Exercise(
            id = "gym_barbell_back_squat",
            name = "Barbell Back Squat",
            environment = WorkoutPreference.GYM,
            muscleGroup = "Legs",
            difficulty = ExperienceLevel.INTERMEDIATE,
            equipment = "Barbell, Squat Rack",
            formSummary = "Foundational lower-body strength lift training quads, glutes, core, and posture together.",
            startingPosition = "Rest bar comfortably on upper back muscles (never neck), unrack into shoulder-width stance, toes turned out 15–25°.",
            steps = listOf(
                "Take a deep breath, brace core, and sit hips smoothly down and back.",
                "Keep heels flat and chest proud reaching comfortable parallel depth.",
                "Drive evenly through whole foot back to tall standing posture."
            ),
            postureCues = listOf("Knees track cleanly over middle toes", "Flat neutral spine", "Bar path stays over midfoot"),
            breathing = "Inhale before descent; exhale smoothly driving past halfway up.",
            commonMistakes = listOf("Knees buckling inward", "Heels lifting off floor", "Rounding lower back at bottom"),
            safetyNotes = listOf("Always squat inside rack safety pins set just below bottom depth."),
            targetedMuscles = listOf("Quadriceps", "Glutes", "Hamstrings", "Core"),
            beginnerModification = "Master Goblet Squats or Chair Box Squats before loading a barbell.",
            animationType = AnimationArchetype.SQUAT,
            minorSafe = false,
            recommendedSetsReps = "3 sets x 8–10 reps"
        ),
        Exercise(
            id = "gym_bulgarian_split_squat",
            name = "Bulgarian Split Squat",
            environment = WorkoutPreference.GYM,
            muscleGroup = "Legs",
            difficulty = ExperienceLevel.INTERMEDIATE,
            equipment = "Dumbbells, Low Bench",
            formSummary = "Gold-standard single-leg builder fixing left/right imbalances while sparing the spine.",
            startingPosition = "Stand ~2 feet ahead of a bench, rest top of rear foot lightly behind you, front foot flat, torso tall.",
            steps = listOf(
                "Lower hips smoothly down and slightly back until rear knee nears floor.",
                "Keep front knee tracking cleanly over front toes.",
                "Drive strongly through front heel/midfoot back to start."
            ),
            postureCues = listOf("Hips stay level and square", "Slight natural forward lean (~15°) boosts glutes", "Balanced foot arch"),
            breathing = "Inhale lowering down; exhale driving up.",
            commonMistakes = listOf("Standing too close cramping front knee", "Pushing heavily off rear toes", "Wobbling on a tightrope stance"),
            safetyNotes = listOf("Practice bodyweight balance before adding dumbbells."),
            targetedMuscles = listOf("Quadriceps", "Glutes", "Hamstrings", "Hip Stabilizers"),
            beginnerModification = "Keep both feet on the floor in a static split squat near a rail.",
            animationType = AnimationArchetype.LUNGE,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 8–10 reps/leg"
        ),
        Exercise(
            id = "gym_seated_leg_curl",
            name = "Seated Leg Curl Machine",
            environment = WorkoutPreference.GYM,
            muscleGroup = "Legs",
            difficulty = ExperienceLevel.BEGINNER,
            equipment = "Seated Leg Curl Machine",
            formSummary = "Knee-friendly hamstring isolation movement building knee stability and sprint resilience.",
            startingPosition = "Align knee joint directly with machine pivot, lock lap pad snugly over thighs, ankles resting on lower roller.",
            steps = listOf(
                "Curl heels smoothly downward and underneath the seat pad.",
                "Pause 1 second at full hamstring contraction.",
                "Return roller steadily upward controlling the stretch."
            ),
            postureCues = listOf("Lower back stays flat against seat", "Toes pulled gently up toward shins", "Smooth zero-bounce rhythm"),
            breathing = "Exhale curling down; inhale returning up.",
            commonMistakes = listOf("Slamming roller back up", "Lifting hips off seat pad", "Misaligned knee pivot"),
            safetyNotes = listOf("Always set roller and thigh pad snug before lifting."),
            targetedMuscles = listOf("Hamstrings", "Gastrocnemius"),
            beginnerModification = "Start with light resistance focusing on 3-second smooth returns.",
            animationType = AnimationArchetype.LEG_PRESS,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 12 reps"
        ),
        Exercise(
            id = "gym_standing_db_calf_raise",
            name = "Elevated Dumbbell Calf Raise",
            environment = WorkoutPreference.GYM,
            muscleGroup = "Legs",
            difficulty = ExperienceLevel.BEGINNER,
            equipment = "Step Platform, Dumbbell",
            formSummary = "Full-range calf strengthener improving ankle mobility and lower-leg resilience.",
            startingPosition = "Stand on a step edge with balls of feet supported, heels hanging free, one hand holding a rail for balance.",
            steps = listOf(
                "Lower heels slowly into a comfortable gentle stretch.",
                "Rise steadily high onto the balls of your feet.",
                "Pause 1 full second at top before lowering slowly."
            ),
            postureCues = listOf("Straight aligned knees (soft, never locked hard)", "Weight evenly across big toe and pinky ball", "Vertical lift"),
            breathing = "Exhale lifting heels; inhale lowering slowly.",
            commonMistakes = listOf("Bouncing fast with zero pause", "Rolling ankles outward", "Shortening the stretch"),
            safetyNotes = listOf("Keep one hand lightly on a sturdy rail for safety."),
            targetedMuscles = listOf("Gastrocnemius", "Soleus", "Ankle Stabilizers"),
            beginnerModification = "Perform flat-ground bodyweight calf raises.",
            animationType = AnimationArchetype.CALF_RAISE,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 15 reps"
        ),

        // ---------- ABS & CORE (4) ----------
        Exercise(
            id = "gym_cable_kneeling_crunch",
            name = "Kneeling Cable Ab Crunch",
            environment = WorkoutPreference.GYM,
            muscleGroup = "Abs & Core",
            difficulty = ExperienceLevel.INTERMEDIATE,
            equipment = "High Cable, Rope",
            formSummary = "Progressive abdominal flexion drill letting you keep neck calm and load adjustable.",
            startingPosition = "Kneel facing high pulley on a mat, hold rope ends lightly beside temples, hips steady directly above knees.",
            steps = listOf(
                "Flex upper torso smoothly rounding ribs down toward pelvis.",
                "Squeeze abs firmly for 1 second without dropping hips backward.",
                "Return steadily until torso is lightly upright with tension intact."
            ),
            postureCues = listOf("Hips remain stationary—only spine curls", "Hands stay fixed near forehead", "Neck neutral, no tugging"),
            breathing = "Exhale curling downward; inhale rising smoothly.",
            commonMistakes = listOf("Sitting hips back onto heels (uses hips not abs)", "Yanking rope with arms", "Jerking quickly"),
            safetyNotes = listOf("Stop immediately if you feel lower-back discomfort."),
            targetedMuscles = listOf("Rectus Abdominis", "Obliques"),
            beginnerModification = "Perform floor dead bugs or gentle bodyweight crunches.",
            animationType = AnimationArchetype.CRUNCH,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 12–15 reps"
        ),
        Exercise(
            id = "gym_hanging_tuck",
            name = "Hanging Knee Tuck",
            environment = WorkoutPreference.GYM,
            muscleGroup = "Abs & Core",
            difficulty = ExperienceLevel.INTERMEDIATE,
            equipment = "Pull-Up Bar or Straps",
            formSummary = "Dynamic core-and-grip builder training controlled pelvic curl without swinging.",
            startingPosition = "Hang smoothly from bar with active shoulders pulled gently away from ears, legs extended softly down.",
            steps = listOf(
                "Stop any body sway, brace core, and curl both knees smoothly toward chest.",
                "Tilt pelvis slightly upward at top for true lower-ab engagement.",
                "Lower slowly back to hang without swinging."
            ),
            postureCues = listOf("Active scapular depression", "Zero leg-kick momentum", "Controlled descent"),
            breathing = "Exhale tucking knees up; inhale lowering down.",
            commonMistakes = listOf("Swinging violently like a pendulum", "Shrugging shoulders into ears", "Only lifting thighs without curling pelvis"),
            safetyNotes = listOf("Use captain's chair forearm pads if grip tires first."),
            targetedMuscles = listOf("Rectus Abdominis", "Hip Flexors", "Forearms"),
            beginnerModification = "Lie flat on a mat and perform bent-knee reverse crunches.",
            animationType = AnimationArchetype.KNEE_RAISE,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 10–12 reps"
        ),
        Exercise(
            id = "gym_knee_ab_rollout",
            name = "Kneeling Wheel Rollout",
            environment = WorkoutPreference.GYM,
            muscleGroup = "Abs & Core",
            difficulty = ExperienceLevel.INTERMEDIATE,
            equipment = "Ab Wheel, Knee Mat",
            formSummary = "Powerful anti-extension core exercise building deep spinal bracing.",
            startingPosition = "Kneel on thick mat holding ab wheel beneath shoulders with gently tucked tailbone.",
            steps = listOf(
                "Brace midsection firmly and roll wheel forward smoothly keeping back flat.",
                "Stop right before your lower back threatens to dip or arch.",
                "Pull wheel smoothly back beneath shoulders using core tension."
            ),
            postureCues = listOf("Slightly tucked pelvis protects lumbar spine", "Arms remain straight", "Neutral neck looking at mat"),
            breathing = "Inhale rolling forward; exhale pulling back.",
            commonMistakes = listOf("Rolling too far so lower back collapses", "Hips leading back instead of abs", "Holding breath tightly"),
            safetyNotes = listOf("Use a wall ahead of you as a safe depth stopper when learning."),
            targetedMuscles = listOf("Transverse Abdominis", "Rectus Abdominis", "Lats", "Shoulders"),
            beginnerModification = "Perform short half-rollouts toward a wall stopper.",
            animationType = AnimationArchetype.PLANK,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 8–10 reps"
        ),
        Exercise(
            id = "gym_cable_woodchopper",
            name = "High-to-Low Cable Woodchopper",
            environment = WorkoutPreference.GYM,
            muscleGroup = "Abs & Core",
            difficulty = ExperienceLevel.BEGINNER,
            equipment = "Cable Machine, D-Handle",
            formSummary = "Rotational diagonal core pattern transferring force smoothly between hips and torso.",
            startingPosition = "Stand sideways to high pulley feet wider than hips, hold handle overhead near cable side with soft arms.",
            steps = listOf(
                "Pivot smoothly through hips and mid-back bringing handle diagonally across to outside opposite knee.",
                "Pause 1 second with core braced.",
                "Guide handle cleanly back upward under full control."
            ),
            postureCues = listOf("Rotate chest and hips together—don't wrench lower back", "Arms act as straight levers", "Strong athletic stance"),
            breathing = "Exhale chopping diagonally down; inhale returning up.",
            commonMistakes = listOf("Twisting strictly with lumbar spine", "Using arms instead of torso", "Moving too fast"),
            safetyNotes = listOf("Use light weight prioritizing smooth pivot rhythm."),
            targetedMuscles = listOf("Obliques", "Transverse Abdominis", "Shoulders", "Hips"),
            beginnerModification = "Perform standing Pallof Presses to build anti-rotation control first.",
            animationType = AnimationArchetype.PALLOF_PRESS,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 10 reps/side"
        ),

        // ---------- FULL BODY (4) ----------
        Exercise(
            id = "gym_trap_bar_deadlift",
            name = "Dumbbell / Trap-Bar Deadlift",
            environment = WorkoutPreference.GYM,
            muscleGroup = "Full Body",
            difficulty = ExperienceLevel.INTERMEDIATE,
            equipment = "Trap Bar or Heavy Dumbbells",
            formSummary = "Neutral-grip full-body hinge combining leg drive, back bracing, and grip strength safely.",
            startingPosition = "Stand centered inside handles feet hip-width, hinge hips back, grab handles with flat neutral spine and lifted chest.",
            steps = listOf(
                "Pack shoulder blades down as if tucking them into back pockets.",
                "Push the floor away evenly with whole feet standing tall.",
                "Pause calmly at top without leaning backward.",
                "Hinge hips back cleanly returning weights to floor under control."
            ),
            postureCues = listOf("Spine stays completely flat from start to finish", "Arms hang straight like steel cables", "Knees align over toes"),
            breathing = "Inhale setting brace at bottom; exhale standing tall.",
            commonMistakes = listOf("Rounding lower back at liftoff", "Jerking weight off the floor", "Over-leaning backward at top"),
            safetyNotes = listOf("Start light with elevated handles until hip hinge is rock-solid."),
            targetedMuscles = listOf("Glutes", "Hamstrings", "Quads", "Back", "Core", "Forearms"),
            beginnerModification = "Elevate weights on low blocks or perform kettlebell sumo deadlifts.",
            animationType = AnimationArchetype.HINGE,
            minorSafe = false,
            recommendedSetsReps = "3 sets x 8 reps"
        ),
        Exercise(
            id = "gym_db_thruster",
            name = "Dumbbell Squat-to-Press Thruster",
            environment = WorkoutPreference.GYM,
            muscleGroup = "Full Body",
            difficulty = ExperienceLevel.INTERMEDIATE,
            equipment = "Pair of Light Dumbbells",
            formSummary = "Total-body conditioning combo smoothly uniting squat power with overhead pressing.",
            startingPosition = "Stand shoulder-width holding dumbbells at front shoulders with elbows slightly forward.",
            steps = listOf(
                "Squat steadily down keeping heels grounded and chest tall.",
                "Drive upward smoothly from hips transferring momentum into an overhead press.",
                "Pause softly overhead with ribs tucked down, then lower weights to shoulders."
            ),
            postureCues = listOf("Neutral spine through both squat and press", "Heels stay flat", "No lower-back arch overhead"),
            breathing = "Inhale descending; exhale driving up into press.",
            commonMistakes = listOf("Letting knees collapse inward", "Arching back sharply at overhead lockout", "Using overly heavy weights"),
            safetyNotes = listOf("Choose light dumbbells to prioritize crisp technique when heart rate climbs."),
            targetedMuscles = listOf("Quads", "Glutes", "Shoulders", "Triceps", "Core"),
            beginnerModification = "Separate the movement into bodyweight squat followed by light seated press.",
            animationType = AnimationArchetype.SQUAT,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 10 reps"
        ),
        Exercise(
            id = "gym_kb_clean_press",
            name = "Kettlebell Clean & Press",
            environment = WorkoutPreference.GYM,
            muscleGroup = "Full Body",
            difficulty = ExperienceLevel.ADVANCED,
            equipment = "Single Kettlebell",
            formSummary = "Athletic hip-driven rack clean seamlessly paired with balanced single-arm overhead pressing.",
            startingPosition = "Stand tall over kettlebell centered between feet, hinge back firmly grabbing handle with relaxed wrist.",
            steps = listOf(
                "Drive hips smoothly tall guiding kettlebell straight up close to body into rack position.",
                "Brace midsection and press bell overhead in a crisp controlled path.",
                "Lower back gently to rack, then hinge safely to floor."
            ),
            postureCues = listOf("Keep wrist straight in rack position", "Tight glutes and braced ribs during press", "Smooth close bell path"),
            breathing = "Exhale on hip drive and press; inhale during rack reset.",
            commonMistakes = listOf("Banging bell against forearm", "Rounding back during pickup", "Leaning sideways during press"),
            safetyNotes = listOf("Learn single-arm goblet deadlift and strict press before combining."),
            targetedMuscles = listOf("Glutes", "Hamstrings", "Shoulders", "Upper Back", "Core"),
            beginnerModification = "Use a single dumbbell rack squat + strict shoulder press.",
            animationType = AnimationArchetype.OVERHEAD_PRESS,
            minorSafe = false,
            recommendedSetsReps = "3 sets x 6–8 reps/side"
        ),
        Exercise(
            id = "gym_loaded_march",
            name = "Double Dumbbell Power March",
            environment = WorkoutPreference.GYM,
            muscleGroup = "Full Body",
            difficulty = ExperienceLevel.BEGINNER,
            equipment = "Pair of Dumbbells",
            formSummary = "Low-impact total-body stamina builder strengthening core, hips, posture, and grip.",
            startingPosition = "Stand tall holding dumbbells at your sides with packed shoulders and neutral spine.",
            steps = listOf(
                "Lift one knee smoothly up toward hip height with controlled balance.",
                "Pause half a second without letting lower back round or shoulders tilt.",
                "Step softly down and alternate legs in steady rhythm."
            ),
            postureCues = listOf("Tall proud chest", "Level hips and shoulders", "Calm rhythmic foot strike"),
            breathing = "Steady continuous breathing every 2 steps.",
            commonMistakes = listOf("Leaning backward lifting knee", "Hunching shoulders toward ears", "Dropping foot loudly"),
            safetyNotes = listOf("Great low-impact cardio option for joint-sensitive athletes."),
            targetedMuscles = listOf("Hip Flexors", "Core", "Grip", "Calves", "Upper Traps"),
            beginnerModification = "March smoothly in place without weights focusing on balance.",
            animationType = AnimationArchetype.CARRY,
            minorSafe = true,
            recommendedSetsReps = "3 sets x 40 sec"
        )
    )
}
