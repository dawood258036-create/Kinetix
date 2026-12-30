package com.example.ui.components

import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.data.model.AnimationArchetype

internal data class ExerciseDemoMeta(
    val badgeLabel: String,
    val inhalePhase: String,
    val exhalePhase: String,
    val exhaleOnOutbound: Boolean,
    val outboundLabel: String,
    val returnLabel: String,
    val peakLabel: String,
    val isIsometric: Boolean = false
)

internal fun resolveExerciseDemoMeta(
    archetype: AnimationArchetype,
    exerciseId: String
): ExerciseDemoMeta = when (exerciseId.lowercase()) {
    // Gym Chest
    "gym_flat_db_press" -> ExerciseDemoMeta("Flat DB Press", "Inhale lowering dumbbells", "Exhale pressing up", false, "Lowering Slowly", "Pressing Up", "Bench-Level Pause")
    "gym_incline_bb_press" -> ExerciseDemoMeta("Incline BB Press", "Inhale lowering bar", "Exhale pressing up", false, "Lowering to Upper Chest", "Pressing Up", "Controlled Touch")
    "gym_pec_deck_fly" -> ExerciseDemoMeta("Pec Deck Fly", "Inhale opening wide", "Exhale squeezing together", true, "Sweeping Inward", "Opening Slowly", "Chest Squeeze")
    "gym_low_high_cable_fly" -> ExerciseDemoMeta("Low-to-High Fly", "Inhale lowering cables", "Exhale scooping upward", true, "Scooping Up & In", "Lowering Slowly", "Upper-Chest Squeeze")
    // Gym Back
    "gym_chest_supported_row" -> ExerciseDemoMeta("Chest-Supported Row", "Inhale lowering dumbbells", "Exhale rowing elbows back", true, "Rowing Up & Back", "Lowering Slowly", "Mid-Back Squeeze")
    "gym_neutral_lat_pulldown" -> ExerciseDemoMeta("Lat Pulldown", "Inhale extending overhead", "Exhale pulling down", true, "Pulling to Upper Chest", "Returning Overhead", "Lat Squeeze")
    "gym_straight_arm_pulldown" -> ExerciseDemoMeta("Straight-Arm Pulldown", "Inhale returning overhead", "Exhale sweeping to thighs", true, "Sweeping to Thighs", "Returning Overhead", "Lat Brace")
    "gym_single_arm_cable_row" -> ExerciseDemoMeta("1-Arm Cable Row", "Inhale extending forward", "Exhale pulling past ribs", true, "Pulling Past Ribs", "Extending Slowly", "Back Squeeze")
    // Gym Shoulders
    "gym_arnold_press" -> ExerciseDemoMeta("Arnold Press", "Inhale rotating down", "Exhale pressing & rotating", true, "Rotating & Pressing Up", "Lowering & Rotating", "Top Control")
    "gym_cable_lateral_raise" -> ExerciseDemoMeta("Cable Lateral Raise", "Inhale lowering across", "Exhale lifting wide", true, "Sweeping to Shoulder", "Lowering Slowly", "Shoulder Height")
    "gym_reverse_pec_deck" -> ExerciseDemoMeta("Reverse Pec Deck", "Inhale returning forward", "Exhale sweeping wide", true, "Sweeping Arms Wide", "Returning Slowly", "Rear-Delt Squeeze")
    "gym_standing_bb_ohp" -> ExerciseDemoMeta("Standing BB OHP", "Inhale at collarbone", "Exhale pressing overhead", true, "Pressing Overhead", "Lowering to Chest", "Stacked Lockout")
    // Gym Biceps
    "gym_incline_db_curl" -> ExerciseDemoMeta("Incline DB Curl", "Inhale lowering slowly", "Exhale curling up", true, "Curling Up", "Lowering Slowly", "Top Squeeze")
    "gym_ez_preacher_curl" -> ExerciseDemoMeta("Preacher Curl", "Inhale lowering slowly", "Exhale curling up", true, "Curling Up", "Controlled Lower", "Peak Squeeze")
    "gym_cable_hammer_curl" -> ExerciseDemoMeta("Cable Hammer Curl", "Inhale lowering rope", "Exhale curling up", true, "Curling Up", "Lowering Slowly", "Top Squeeze")
    "gym_concentration_curl" -> ExerciseDemoMeta("Concentration Curl", "Inhale lowering slowly", "Exhale curling to shoulder", true, "Curling Up", "Lowering Slowly", "Peak Squeeze")
    // Gym Triceps
    "gym_ez_skull_crusher" -> ExerciseDemoMeta("Lying Skull Crusher", "Inhale lowering to forehead", "Exhale extending up", false, "Lowering to Forehead", "Extending Up", "Controlled Stretch")
    "gym_cable_overhead_ext" -> ExerciseDemoMeta("Overhead Cable Ext", "Inhale bending behind head", "Exhale extending forward", true, "Extending Forward", "Returning Behind Head", "Peak Extension")
    "gym_vbar_pushdown" -> ExerciseDemoMeta("V-Bar Pushdown", "Inhale returning up", "Exhale pressing down", true, "Pressing Down", "Controlled Return", "Bottom Squeeze")
    "gym_db_kickback" -> ExerciseDemoMeta("DB Kickback", "Inhale bending elbow", "Exhale extending back", true, "Extending Back", "Lowering to 90°", "Tricep Squeeze")
    // Gym Forearms
    "gym_reverse_wrist_curl" -> ExerciseDemoMeta("Reverse Wrist Curl", "Calm inhale", "Calm exhale", true, "Lifting Knuckles", "Lowering Slowly", "Top Hold")
    "gym_plate_pinch_hold" -> ExerciseDemoMeta("Plate Pinch Hold", "Slow nasal inhale", "Steady nasal exhale", true, "Isometric Pinch Hold", "Isometric Pinch Hold", "Level Shoulders", isIsometric = true)
    "gym_behind_back_wrist_curl" -> ExerciseDemoMeta("Behind-Back Curl", "Steady inhale", "Steady exhale", true, "Curling Knuckles Up", "Lowering Slowly", "Top Squeeze")
    "gym_kb_suitcase_carry" -> ExerciseDemoMeta("Suitcase Carry", "Steady nasal inhale", "Braced steady exhale", true, "Level Loaded Walk", "Level Loaded Walk", "Anti-Tilt Brace", isIsometric = true)
    // Gym Legs
    "gym_barbell_back_squat" -> ExerciseDemoMeta("Barbell Back Squat", "Inhale sitting back", "Exhale driving tall", false, "Sitting Down & Back", "Driving Up", "Parallel Depth")
    "gym_bulgarian_split_squat" -> ExerciseDemoMeta("Bulgarian Split Squat", "Inhale lowering down", "Exhale driving up", false, "Lowering Rear Knee", "Driving Through Front Foot", "90° / 90° Split")
    "gym_seated_leg_curl" -> ExerciseDemoMeta("Seated Leg Curl", "Inhale returning up", "Exhale curling down", true, "Curling Heels Under", "Controlled Return", "Hamstring Squeeze")
    "gym_standing_db_calf_raise" -> ExerciseDemoMeta("Elevated Calf Raise", "Inhale lowering heels", "Exhale lifting high", true, "Rising on Toes", "Lowering Slowly", "Top Pause")
    // Gym Core
    "gym_cable_kneeling_crunch" -> ExerciseDemoMeta("Kneeling Cable Crunch", "Inhale rising up", "Exhale curling ribs down", true, "Curling Ribs Down", "Rising Slowly", "Ab Squeeze")
    "gym_hanging_tuck" -> ExerciseDemoMeta("Hanging Knee Tuck", "Inhale lowering legs", "Exhale tucking knees", true, "Tucking Knees Up", "Lowering Slowly", "Pelvic Curl")
    "gym_knee_ab_rollout" -> ExerciseDemoMeta("Ab Wheel Rollout", "Inhale rolling forward", "Exhale pulling back", false, "Rolling Out Flat", "Pulling Back In", "Braced Extension")
    "gym_cable_woodchopper" -> ExerciseDemoMeta("Cable Woodchopper", "Inhale returning high", "Exhale chopping down", true, "Chopping Diagonally", "Returning High", "Oblique Pivot")
    // Gym Full Body
    "gym_trap_bar_deadlift" -> ExerciseDemoMeta("Trap-Bar Deadlift", "Inhale setting brace", "Exhale standing tall", false, "Hinging Back", "Pushing Floor Away", "Neutral Spine Hold")
    "gym_db_thruster" -> ExerciseDemoMeta("DB Thruster", "Inhale squatting down", "Exhale driving into press", true, "Squat to Press", "Lowering to Shoulders", "Overhead Stack")
    "gym_kb_clean_press" -> ExerciseDemoMeta("KB Clean & Press", "Inhale on reset", "Exhale on drive & press", true, "Clean & Press", "Controlled Return", "Top Lock Control")
    "gym_loaded_march" -> ExerciseDemoMeta("Loaded Power March", "Steady rhythmic inhale", "Steady rhythmic exhale", true, "Alternating Knee Drive", "Alternating Knee Drive", "Tall Posture", isIsometric = true)
    // Home Chest/Upper/Shoulders
    "home_tempo_pushup" -> ExerciseDemoMeta("Tempo Push-Up", "Inhale lowering chest", "Exhale pressing up", false, "Slow 3s Lower", "Pressing Up", "Bottom Hover")
    "home_diamond_pushup" -> ExerciseDemoMeta("Diamond Push-Up", "Inhale lowering chest", "Exhale pressing up", false, "Lowering to Hands", "Pressing Up", "Close Hover")
    "home_pike_pushup" -> ExerciseDemoMeta("Pike Push-Up", "Inhale lowering head", "Exhale pressing to V", false, "Lowering Toward Floor", "Pressing to Inverted V", "Bottom Control")
    // Home Back & Posture
    "home_towel_door_row" -> ExerciseDemoMeta("Towel Door Row", "Inhale leaning back", "Exhale pulling in", true, "Pulling Chest In", "Leaning Back Slowly", "Back Squeeze")
    "home_prone_swimmer" -> ExerciseDemoMeta("Prone Swimmer", "Calm continuous inhale", "Calm continuous exhale", true, "Sweeping Back", "Reaching Forward", "Upper-Back Hold")
    "home_wall_angel" -> ExerciseDemoMeta("Wall Angel", "Inhale gliding up", "Exhale gliding down", false, "Gliding Arms Up", "Gliding Down", "Overhead Pause")
    // Home Arms & Forearms
    "home_backpack_curl" -> ExerciseDemoMeta("Backpack Curl", "Inhale lowering slowly", "Exhale curling up", true, "Curling Up", "Lowering Slowly", "Top Squeeze")
    "home_towel_grip_squeeze" -> ExerciseDemoMeta("Towel Twist Squeeze", "Slow nasal inhale", "Slow nasal exhale", true, "Wringing Towel", "Reversing Twist", "Grip Squeeze")
    // Home Lower & Legs
    "home_split_squat" -> ExerciseDemoMeta("Static Split Squat", "Inhale lowering down", "Exhale driving tall", false, "Lowering Rear Knee", "Driving Up", "90° / 90° Split")
    "home_single_leg_bridge" -> ExerciseDemoMeta("1-Leg Glute Bridge", "Inhale lowering hips", "Exhale lifting hips", true, "Driving Through Heel", "Lowering Softly", "Level Hip Ramp")
    "home_cossack_lunge" -> ExerciseDemoMeta("Side Lateral Lunge", "Inhale shifting sideways", "Exhale pressing center", false, "Shifting Sideways", "Returning Center", "Side Lunge Hold")
    "home_single_calf_step" -> ExerciseDemoMeta("1-Leg Step Calf Raise", "Inhale lowering heel", "Exhale lifting high", true, "Rising High", "Lowering Slowly", "Top Pause")
    // Home Core
    "home_side_plank" -> ExerciseDemoMeta("Side Forearm Plank", "Slow nasal inhale", "Steady nasal exhale", true, "Side Plank Brace", "Side Plank Brace", "Zero Hip Sag", isIsometric = true)
    "home_hollow_tuck" -> ExerciseDemoMeta("Hollow Body Tuck", "Controlled inhale", "Controlled exhale", true, "Hollow Tuck Brace", "Hollow Tuck Brace", "Flat Lower Back", isIsometric = true)
    "home_slow_bicycle" -> ExerciseDemoMeta("Slow Bicycle March", "Inhale switching", "Exhale rotating chest", true, "Alternating Rotation", "Alternating Rotation", "Core Control", isIsometric = true)
    "home_bear_shoulder_tap" -> ExerciseDemoMeta("Bear Shoulder Tap", "Inhale resetting palm", "Exhale tapping shoulder", true, "Tapping Opposite Shoulder", "Returning Quietly", "Hips Level")
    // Home Full Body
    "home_step_burpee" -> ExerciseDemoMeta("Step-Back Burpee", "Inhale stepping in", "Exhale stepping back & up", true, "Step-Back Flow", "Stand & Reach", "Crisp Plank")
    "home_high_knee_march" -> ExerciseDemoMeta("High-Knee Jack", "Steady rhythmic inhale", "Steady rhythmic exhale", true, "Rhythmic Knee Drive", "Rhythmic Knee Drive", "Tall Posture", isIsometric = true)
    // Home Mobility
    "home_thread_needle" -> ExerciseDemoMeta("Thread-the-Needle", "Inhale opening up", "Exhale threading under", true, "Threading Under Chest", "Opening Skyward", "Calm Stretch")
    "home_90_90_hip_flow" -> ExerciseDemoMeta("90/90 Hip Switch", "Inhale lifting knees", "Exhale settling side", true, "Switching Knees Over", "Flowing Back", "90/90 Pause")
    else -> ExerciseDemoMeta(
        badgeLabel = archetype.label,
        inhalePhase = archetype.inhalePhase,
        exhalePhase = archetype.exhalePhase,
        exhaleOnOutbound = archetype.exhaleOnOutbound,
        outboundLabel = archetype.outboundLabel,
        returnLabel = archetype.returnLabel,
        peakLabel = archetype.peakLabel,
        isIsometric = archetype == AnimationArchetype.PLANK ||
            archetype == AnimationArchetype.WALL_SIT ||
            archetype == AnimationArchetype.CARRY
    )
}

internal fun DrawScope.drawExerciseForm(
    archetype: AnimationArchetype,
    exerciseId: String,
    phase: Float,
    t: Float,
    palette: RigPalette
) {
    val r = RigCanvas(this, palette, size.width, size.height, t)
    when (exerciseId.lowercase()) {
        // Gym Chest (4)
        "gym_flat_db_press" -> r.drawFlatDbPress()
        "gym_incline_bb_press" -> r.drawInclineBbPress()
        "gym_pec_deck_fly" -> r.drawPecDeckFly()
        "gym_low_high_cable_fly" -> r.drawLowHighCableFly()
        // Gym Back (4)
        "gym_chest_supported_row" -> r.drawChestSupportedRow()
        "gym_neutral_lat_pulldown" -> r.drawLatPulldown()
        "gym_straight_arm_pulldown" -> r.drawStraightArmPulldown()
        "gym_single_arm_cable_row" -> r.drawSingleArmCableRow()
        // Gym Shoulders (4)
        "gym_arnold_press" -> r.drawArnoldPress()
        "gym_cable_lateral_raise" -> r.drawCableLateralRaise()
        "gym_reverse_pec_deck" -> r.drawReversePecDeck()
        "gym_standing_bb_ohp" -> r.drawStandingBbOhp()
        // Gym Biceps (4)
        "gym_incline_db_curl" -> r.drawInclineDbCurl()
        "gym_ez_preacher_curl" -> r.drawPreacherCurl()
        "gym_cable_hammer_curl" -> r.drawCableHammerCurl()
        "gym_concentration_curl" -> r.drawConcentrationCurl()
        // Gym Triceps (4)
        "gym_ez_skull_crusher" -> r.drawLyingSkullCrusher()
        "gym_cable_overhead_ext" -> r.drawCableOverheadExt()
        "gym_vbar_pushdown" -> r.drawTricepPushdown()
        "gym_db_kickback" -> r.drawDbKickback()
        // Gym Forearms (4)
        "gym_reverse_wrist_curl" -> r.drawWristCurl(isReverse = true)
        "gym_plate_pinch_hold" -> r.drawPlatePinchHold()
        "gym_behind_back_wrist_curl" -> r.drawBehindBackWristCurl()
        "gym_kb_suitcase_carry" -> r.drawSuitcaseCarry(phase)
        // Gym Legs (4)
        "gym_barbell_back_squat" -> r.drawBackSquat()
        "gym_bulgarian_split_squat" -> r.drawBulgarianSplitSquat()
        "gym_seated_leg_curl" -> r.drawSeatedLegCurl()
        "gym_standing_db_calf_raise" -> r.drawCalfRaise(withRail = true)
        // Gym Abs & Core (4)
        "gym_cable_kneeling_crunch" -> r.drawCableKneelingCrunch()
        "gym_hanging_tuck" -> r.drawHangingKneeTuck()
        "gym_knee_ab_rollout" -> r.drawAbWheelRollout()
        "gym_cable_woodchopper" -> r.drawCableWoodchopper()
        // Gym Full Body (4)
        "gym_trap_bar_deadlift" -> r.drawTrapBarDeadlift()
        "gym_db_thruster" -> r.drawDbThruster(phase)
        "gym_kb_clean_press" -> r.drawKbCleanPress(phase)
        "gym_loaded_march" -> r.drawLoadedMarch(phase)
        // Home Chest / Upper / Shoulders (3)
        "home_tempo_pushup" -> r.drawPushUp(isDiamond = false)
        "home_diamond_pushup" -> r.drawPushUp(isDiamond = true)
        "home_pike_pushup" -> r.drawPikePushUp()
        // Home Back & Posture (3)
        "home_towel_door_row" -> r.drawTowelDoorRow()
        "home_prone_swimmer" -> r.drawProneSwimmer()
        "home_wall_angel" -> r.drawWallAngel()
        // Home Arms & Forearms (2)
        "home_backpack_curl" -> r.drawBackpackCurl()
        "home_towel_grip_squeeze" -> r.drawTowelGripSqueeze()
        // Home Lower Body & Legs (4)
        "home_split_squat" -> r.drawSplitSquat()
        "home_single_leg_bridge" -> r.drawSingleLegBridge()
        "home_cossack_lunge" -> r.drawLateralLunge()
        "home_single_calf_step" -> r.drawSingleCalfStep()
        // Home Abs & Core (4)
        "home_side_plank" -> r.drawSidePlank()
        "home_hollow_tuck" -> r.drawHollowTuckHold()
        "home_slow_bicycle" -> r.drawSlowBicycle(phase)
        "home_bear_shoulder_tap" -> r.drawBearShoulderTap()
        // Home Full Body (2)
        "home_step_burpee" -> r.drawStepBackBurpee(phase)
        "home_high_knee_march" -> r.drawHighKneeJack(phase)
        // Home Mobility (2)
        "home_thread_needle" -> r.drawThreadNeedle()
        "home_90_90_hip_flow" -> r.draw9090HipFlow()
        // Archetype fallbacks for custom Admin-created exercises
        else -> when (archetype) {
            AnimationArchetype.SQUAT -> r.drawSquatFallback()
            AnimationArchetype.HINGE -> r.drawTrapBarDeadlift()
            AnimationArchetype.LEG_PRESS -> r.drawLegPressFallback()
            AnimationArchetype.LUNGE -> r.drawSplitSquat()
            AnimationArchetype.CALF_RAISE -> r.drawCalfRaise(withRail = true)
            AnimationArchetype.WALL_SIT -> r.drawWallSitFallback()
            AnimationArchetype.PUSH -> r.drawPushUp(isDiamond = false)
            AnimationArchetype.BENCH_PRESS -> r.drawFlatDbPress()
            AnimationArchetype.CHEST_FLY -> r.drawPecDeckFly()
            AnimationArchetype.LAT_PULLDOWN -> r.drawLatPulldown()
            AnimationArchetype.PULL -> r.drawSingleArmCableRow()
            AnimationArchetype.BENT_ROW -> r.drawChestSupportedRow()
            AnimationArchetype.FACE_PULL -> r.drawFacePullFallback()
            AnimationArchetype.OVERHEAD_PRESS -> r.drawStandingBbOhp()
            AnimationArchetype.LATERAL -> r.drawCableLateralRaise()
            AnimationArchetype.CURL -> r.drawInclineDbCurl()
            AnimationArchetype.PUSHDOWN -> r.drawTricepPushdown()
            AnimationArchetype.EXTENSION -> r.drawCableOverheadExt()
            AnimationArchetype.WRIST_CURL -> r.drawWristCurl(isReverse = false)
            AnimationArchetype.CARRY -> r.drawSuitcaseCarry(phase)
            AnimationArchetype.PLANK -> r.drawPlank()
            AnimationArchetype.PALLOF_PRESS -> r.drawPallofPress()
            AnimationArchetype.KNEE_RAISE -> r.drawHangingKneeTuck()
            AnimationArchetype.CRUNCH -> r.drawCrunch()
            AnimationArchetype.GLUTE_BRIDGE -> r.drawGluteBridge()
            AnimationArchetype.DEAD_BUG -> r.drawDeadBug()
            AnimationArchetype.BIRD_DOG -> r.drawBirdDog()
            AnimationArchetype.PRONE_PULL -> r.drawProneSwimmer()
            AnimationArchetype.LUNGE_ROTATION -> r.drawThreadNeedle()
            AnimationArchetype.MOBILITY -> r.drawCatCow()
            AnimationArchetype.SUN_FLOW -> r.drawSunFlow(phase)
            AnimationArchetype.MOUNTAIN_CLIMBER -> r.drawMountainClimber(phase)
            AnimationArchetype.CARDIO -> r.drawJumpingJack()
        }
    }
}
