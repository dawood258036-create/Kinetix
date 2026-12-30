package com.example.ui.components

import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.data.model.AnimationArchetype

internal enum class CameraPreset3D(val label: String, val yawDeg: Float, val pitchDeg: Float) {
    FRONT("Front", 0f, 12f),
    THREE_QUARTER("3/4", 38f, 16f),
    SIDE("Side", 90f, 11f),
    BACK("Back", 180f, 14f),
    TOP("Top", 22f, 66f)
}

internal data class SceneConfig3D(
    val targetY: Float,
    val distance: Float,
    val defaultYawDeg: Float = 38f,
    val defaultPitchDeg: Float = 16f
)

internal fun sceneConfigFor(exerciseId: String, archetype: AnimationArchetype): SceneConfig3D {
    val id = exerciseId.lowercase()
    return when {
        // Low floor / mat exercises get lower camera target & closer framing
        id in setOf(
            "home_tempo_pushup", "home_diamond_pushup", "home_prone_swimmer",
            "home_single_leg_bridge", "home_side_plank", "home_hollow_tuck",
            "home_slow_bicycle", "home_bear_shoulder_tap", "home_thread_needle",
            "home_90_90_hip_flow", "gym_knee_ab_rollout"
        ) || (id.isEmpty() && archetype in setOf(
            AnimationArchetype.PUSH, AnimationArchetype.PLANK, AnimationArchetype.CRUNCH,
            AnimationArchetype.GLUTE_BRIDGE, AnimationArchetype.DEAD_BUG, AnimationArchetype.BIRD_DOG,
            AnimationArchetype.MOBILITY, AnimationArchetype.PRONE_PULL
        )) -> SceneConfig3D(targetY = 0.34f, distance = 2.75f, defaultYawDeg = 46f, defaultPitchDeg = 20f)

        // Bench & seated machine exercises
        id in setOf(
            "gym_flat_db_press", "gym_incline_bb_press", "gym_ez_skull_crusher",
            "gym_chest_supported_row", "gym_db_kickback", "gym_incline_db_curl",
            "gym_ez_preacher_curl", "gym_concentration_curl", "gym_reverse_wrist_curl",
            "gym_seated_leg_curl", "gym_pec_deck_fly", "gym_reverse_pec_deck",
            "gym_single_arm_cable_row", "gym_arnold_press"
        ) -> SceneConfig3D(targetY = 0.72f, distance = 2.95f, defaultYawDeg = 42f, defaultPitchDeg = 18f)

        // Tall overhead / hanging / rack exercises
        id in setOf(
            "gym_hanging_tuck", "gym_neutral_lat_pulldown", "gym_standing_bb_ohp",
            "gym_kb_clean_press", "gym_db_thruster", "gym_straight_arm_pulldown",
            "gym_cable_kneeling_crunch", "gym_cable_woodchopper", "gym_low_high_cable_fly"
        ) -> SceneConfig3D(targetY = 0.98f, distance = 3.55f, defaultYawDeg = 36f, defaultPitchDeg = 14f)

        // Standard standing / lunge / squat / pike
        else -> SceneConfig3D(targetY = 0.86f, distance = 3.15f, defaultYawDeg = 38f, defaultPitchDeg = 15f)
    }
}

internal fun DrawScope.drawExerciseScene3D(
    archetype: AnimationArchetype,
    exerciseId: String,
    phase: Float,
    t: Float,
    camera: Camera3D,
    palette: Palette3D
) {
    val r = Renderer3D(this, camera, palette, size.width, size.height, t)
    val id = exerciseId.lowercase()
    r.drawFloorGrid(halfExtent = 1.6f, step = 0.4f)

    // Soft grounded shadow under athlete
    val isFloorWide = id in setOf(
        "home_tempo_pushup", "home_diamond_pushup", "home_side_plank",
        "home_hollow_tuck", "home_slow_bicycle", "home_prone_swimmer",
        "home_single_leg_bridge", "gym_flat_db_press", "gym_ez_skull_crusher"
    )
    if (isFloorWide) {
        r.drawFloorShadow(Vec3(0f, 0f, -0.05f), radiusX = 0.36f, radiusZ = 0.72f)
    } else {
        r.drawFloorShadow(Vec3(0f, 0f, 0f), radiusX = 0.34f, radiusZ = 0.28f)
    }

    when (id) {
        // Gym Chest (4)
        "gym_flat_db_press" -> r.sceneFlatDbPress()
        "gym_incline_bb_press" -> r.sceneInclineBbPress()
        "gym_pec_deck_fly" -> r.scenePecDeckFly()
        "gym_low_high_cable_fly" -> r.sceneLowHighCableFly()
        // Gym Back (4)
        "gym_chest_supported_row" -> r.sceneChestSupportedRow()
        "gym_neutral_lat_pulldown" -> r.sceneLatPulldown()
        "gym_straight_arm_pulldown" -> r.sceneStraightArmPulldown()
        "gym_single_arm_cable_row" -> r.sceneSingleArmCableRow()
        // Gym Shoulders (4)
        "gym_arnold_press" -> r.sceneArnoldPress()
        "gym_cable_lateral_raise" -> r.sceneCableLateralRaise()
        "gym_reverse_pec_deck" -> r.sceneReversePecDeck()
        "gym_standing_bb_ohp" -> r.sceneStandingBbOhp()
        // Gym Biceps (4)
        "gym_incline_db_curl" -> r.sceneInclineDbCurl()
        "gym_ez_preacher_curl" -> r.scenePreacherCurl()
        "gym_cable_hammer_curl" -> r.sceneCableHammerCurl()
        "gym_concentration_curl" -> r.sceneConcentrationCurl()
        // Gym Triceps (4)
        "gym_ez_skull_crusher" -> r.sceneLyingSkullCrusher()
        "gym_cable_overhead_ext" -> r.sceneCableOverheadExt()
        "gym_vbar_pushdown" -> r.sceneTricepPushdown()
        "gym_db_kickback" -> r.sceneDbKickback()
        // Gym Forearms (4)
        "gym_reverse_wrist_curl" -> r.sceneWristCurl(isReverse = true)
        "gym_plate_pinch_hold" -> r.scenePlatePinchHold()
        "gym_behind_back_wrist_curl" -> r.sceneBehindBackWristCurl()
        "gym_kb_suitcase_carry" -> r.sceneSuitcaseCarry(phase)
        // Gym Legs (4)
        "gym_barbell_back_squat" -> r.sceneBackSquat()
        "gym_bulgarian_split_squat" -> r.sceneBulgarianSplitSquat()
        "gym_seated_leg_curl" -> r.sceneSeatedLegCurl()
        "gym_standing_db_calf_raise" -> r.sceneCalfRaise(singleLeg = false)
        // Gym Abs & Core (4)
        "gym_cable_kneeling_crunch" -> r.sceneCableKneelingCrunch()
        "gym_hanging_tuck" -> r.sceneHangingKneeTuck()
        "gym_knee_ab_rollout" -> r.sceneAbWheelRollout()
        "gym_cable_woodchopper" -> r.sceneCableWoodchopper()
        // Gym Full Body (4)
        "gym_trap_bar_deadlift" -> r.sceneTrapBarDeadlift()
        "gym_db_thruster" -> r.sceneDbThruster(phase)
        "gym_kb_clean_press" -> r.sceneKbCleanPress(phase)
        "gym_loaded_march" -> r.sceneLoadedMarch(phase)
        // Home Chest / Upper / Shoulders (3)
        "home_tempo_pushup" -> r.scenePushUp(isDiamond = false)
        "home_diamond_pushup" -> r.scenePushUp(isDiamond = true)
        "home_pike_pushup" -> r.scenePikePushUp()
        // Home Back & Posture (3)
        "home_towel_door_row" -> r.sceneTowelDoorRow()
        "home_prone_swimmer" -> r.sceneProneSwimmer()
        "home_wall_angel" -> r.sceneWallAngel()
        // Home Arms & Forearms (2)
        "home_backpack_curl" -> r.sceneBackpackCurl()
        "home_towel_grip_squeeze" -> r.sceneTowelGripSqueeze()
        // Home Lower Body & Legs (4)
        "home_split_squat" -> r.sceneSplitSquat()
        "home_single_leg_bridge" -> r.sceneSingleLegBridge(singleLeg = true)
        "home_cossack_lunge" -> r.sceneLateralLunge()
        "home_single_calf_step" -> r.sceneCalfRaise(singleLeg = true)
        // Home Abs & Core (4)
        "home_side_plank" -> r.sceneSidePlank()
        "home_hollow_tuck" -> r.sceneHollowTuckHold()
        "home_slow_bicycle" -> r.sceneSlowBicycle(phase)
        "home_bear_shoulder_tap" -> r.sceneBearShoulderTap()
        // Home Full Body (2)
        "home_step_burpee" -> r.sceneStepBackBurpee(phase)
        "home_high_knee_march" -> r.sceneHighKneeJack(phase)
        // Home Mobility (2)
        "home_thread_needle" -> r.sceneThreadNeedle()
        "home_90_90_hip_flow" -> r.scene9090HipFlow()
        // Custom Admin archetype fallbacks in full 3D
        else -> when (archetype) {
            AnimationArchetype.SQUAT -> r.sceneBackSquat()
            AnimationArchetype.HINGE -> r.sceneTrapBarDeadlift()
            AnimationArchetype.LEG_PRESS -> r.sceneSeatedLegCurl()
            AnimationArchetype.LUNGE -> r.sceneSplitSquat()
            AnimationArchetype.CALF_RAISE -> r.sceneCalfRaise(singleLeg = false)
            AnimationArchetype.WALL_SIT -> r.sceneSplitSquat()
            AnimationArchetype.PUSH -> r.scenePushUp(false)
            AnimationArchetype.BENCH_PRESS -> r.sceneFlatDbPress()
            AnimationArchetype.CHEST_FLY -> r.scenePecDeckFly()
            AnimationArchetype.LAT_PULLDOWN -> r.sceneLatPulldown()
            AnimationArchetype.PULL -> r.sceneSingleArmCableRow()
            AnimationArchetype.BENT_ROW -> r.sceneChestSupportedRow()
            AnimationArchetype.FACE_PULL -> r.sceneReversePecDeck()
            AnimationArchetype.OVERHEAD_PRESS -> r.sceneStandingBbOhp()
            AnimationArchetype.LATERAL -> r.sceneCableLateralRaise()
            AnimationArchetype.CURL -> r.sceneCableHammerCurl()
            AnimationArchetype.PUSHDOWN -> r.sceneTricepPushdown()
            AnimationArchetype.EXTENSION -> r.sceneCableOverheadExt()
            AnimationArchetype.WRIST_CURL -> r.sceneWristCurl(false)
            AnimationArchetype.CARRY -> r.sceneSuitcaseCarry(phase)
            AnimationArchetype.PLANK -> r.scenePlank3D()
            AnimationArchetype.PALLOF_PRESS -> r.sceneCableWoodchopper()
            AnimationArchetype.KNEE_RAISE -> r.sceneHangingKneeTuck()
            AnimationArchetype.CRUNCH -> r.sceneCableKneelingCrunch()
            AnimationArchetype.GLUTE_BRIDGE -> r.sceneSingleLegBridge(singleLeg = false)
            AnimationArchetype.DEAD_BUG -> r.sceneHollowTuckHold()
            AnimationArchetype.BIRD_DOG -> r.sceneBearShoulderTap()
            AnimationArchetype.PRONE_PULL -> r.sceneProneSwimmer()
            AnimationArchetype.LUNGE_ROTATION -> r.sceneThreadNeedle()
            AnimationArchetype.MOBILITY -> r.sceneCatCow3D()
            AnimationArchetype.SUN_FLOW -> r.scenePikePushUp()
            AnimationArchetype.MOUNTAIN_CLIMBER -> r.sceneStepBackBurpee(phase)
            AnimationArchetype.CARDIO -> r.sceneJumpingJack3D()
        }
    }

    r.render()
}
