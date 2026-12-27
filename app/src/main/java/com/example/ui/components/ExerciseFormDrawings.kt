package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import com.example.data.model.AnimationArchetype
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

internal fun DrawScope.drawExerciseForm(
    archetype: AnimationArchetype,
    exerciseId: String,
    phase: Float,
    t: Float,
    palette: RigPalette
) {
    val r = RigCanvas(this, palette, size.width, size.height, t)
    val id = exerciseId.lowercase()
    when (archetype) {
        AnimationArchetype.SQUAT -> r.drawSquat(isGoblet = id.contains("goblet"))
        AnimationArchetype.HINGE -> r.drawHinge(isSumo = id.contains("sumo"))
        AnimationArchetype.LEG_PRESS -> r.drawLegPress()
        AnimationArchetype.LUNGE -> r.drawLunge()
        AnimationArchetype.CALF_RAISE -> r.drawCalfRaise()
        AnimationArchetype.WALL_SIT -> r.drawWallSit()
        AnimationArchetype.PUSH -> r.drawPushUp()
        AnimationArchetype.BENCH_PRESS -> r.drawBenchPress(isIncline = id.contains("incline"))
        AnimationArchetype.CHEST_FLY -> r.drawChestFly()
        AnimationArchetype.LAT_PULLDOWN -> r.drawLatPulldown()
        AnimationArchetype.PULL -> r.drawSeatedRow()
        AnimationArchetype.BENT_ROW -> r.drawOneArmRow()
        AnimationArchetype.FACE_PULL -> r.drawFacePull()
        AnimationArchetype.OVERHEAD_PRESS -> r.drawOverheadPress()
        AnimationArchetype.LATERAL -> r.drawLateralRaise()
        AnimationArchetype.CURL -> r.drawCurl(isHammer = id.contains("hammer"))
        AnimationArchetype.PUSHDOWN -> r.drawTricepPushdown()
        AnimationArchetype.EXTENSION -> r.drawOverheadTricepExt()
        AnimationArchetype.WRIST_CURL -> r.drawWristCurl()
        AnimationArchetype.CARRY -> r.drawFarmersCarry(phase)
        AnimationArchetype.PLANK -> r.drawPlank()
        AnimationArchetype.PALLOF_PRESS -> r.drawPallofPress()
        AnimationArchetype.KNEE_RAISE -> r.drawKneeRaise()
        AnimationArchetype.CRUNCH -> r.drawCrunch()
        AnimationArchetype.GLUTE_BRIDGE -> r.drawGluteBridge()
        AnimationArchetype.DEAD_BUG -> r.drawDeadBug()
        AnimationArchetype.BIRD_DOG -> r.drawBirdDog()
        AnimationArchetype.PRONE_PULL -> r.drawPronePull()
        AnimationArchetype.LUNGE_ROTATION -> r.drawLungeRotation()
        AnimationArchetype.MOBILITY -> r.drawCatCow()
        AnimationArchetype.SUN_FLOW -> r.drawSunFlow(phase)
        AnimationArchetype.MOUNTAIN_CLIMBER -> r.drawMountainClimber(phase)
        AnimationArchetype.CARDIO -> r.drawJumpingJack()
    }
}

// ---------- Lower Body & Squat/Hinge ----------

private fun RigCanvas.drawSquat(isGoblet: Boolean) {
    val cx = w * 0.50f
    val ankle = Offset(cx + 0.02f * u, floorY - limbW * 0.4f)
    // Hip moves down & back along natural squat track while tibia/femur stay rigid
    val hip = Offset(ankle.x - (0.04f + 0.21f * t) * u, ankle.y - (shin + thigh - 0.02f * u) + 0.24f * u * t)
    val knee = solveIk(ankle, hip, shin, thigh, bendSign = +1f)
    val torsoLean = (-PI / 2f + 0.08f + 0.42f * t).toFloat()
    val shoulder = pointAlong(hip, torsoLean, torso)

    // Midfoot vertical balance guide
    guideLine(Offset(ankle.x + 0.04f * u, floorY), Offset(ankle.x + 0.04f * u, h * 0.14f))
    guideLine(hip, shoulder)
    halo(Offset((hip.x + knee.x) / 2f, (hip.y + knee.y) / 2f), 0.09f * u)
    halo(hip, 0.075f * u)

    foot(ankle, 1f)
    limb(ankle, knee)
    limb(knee, hip)
    torso(hip, shoulder)
    if (isGoblet) {
        val hand = Offset(shoulder.x + 0.11f * u, shoulder.y + 0.07f * u)
        val elbow = solveIk(shoulder, hand, upperArm, forearm, bendSign = -1f)
        limb(shoulder, elbow); limb(elbow, hand)
        dumbbell(hand, 0.042f * u)
    } else {
        val hand = Offset(shoulder.x + (0.06f + 0.22f * t) * u, shoulder.y + (0.20f - 0.19f * t) * u)
        val elbow = solveIk(shoulder, hand, upperArm, forearm, bendSign = -1f)
        limb(shoulder, elbow); limb(elbow, hand)
    }
    headFromTorso(hip, shoulder, 1f)
    joint(hip); joint(knee); joint(shoulder)
}

private fun RigCanvas.drawHinge(isSumo: Boolean) {
    val ankle = Offset(w * 0.48f, floorY - limbW * 0.4f)
    val hipBack = if (isSumo) 0.19f else 0.23f
    val kneeDrop = if (isSumo) 0.14f else 0.05f
    val hip = Offset(ankle.x - (0.02f + hipBack * t) * u, ankle.y - (shin + thigh - 0.02f * u) + kneeDrop * u * t)
    val knee = solveIk(ankle, hip, shin, thigh, bendSign = +1f)
    val leanMax = if (isSumo) 0.72f else 1.12f
    val shoulder = pointAlong(hip, (-PI / 2f + 0.05f + leanMax * t).toFloat(), torso)
    // Weight hangs vertically close to shins/thighs
    val hand = Offset(ankle.x + 0.05f * u, shoulder.y + (upperArm + forearm - 0.02f * u))

    guideLine(hip, shoulder)
    guideLine(Offset(hand.x, floorY), Offset(hand.x, shoulder.y), color = p.joint.copy(alpha = 0.55f), widthDp = 1.5f)
    halo(hip, 0.095f * u)
    halo(Offset((hip.x + knee.x) / 2f, (hip.y + knee.y) / 2f), 0.08f * u)

    foot(ankle, 1f)
    limb(ankle, knee); limb(knee, hip)
    torso(hip, shoulder)
    limb(shoulder, hand)
    if (isSumo) kettlebell(hand) else dumbbell(hand, 0.044f * u)
    headFromTorso(hip, shoulder, 1f)
    joint(hip); joint(knee); joint(shoulder)
}

private fun RigCanvas.drawLegPress() {
    val seatHip = Offset(w * 0.34f, floorY - 0.18f * u)
    val backAngle = (-PI * 0.72f).toFloat()
    val shoulder = pointAlong(seatHip, backAngle, torso)
    // Backrest & seat
    equipmentBox(Offset(seatHip.x - 0.28f * u, shoulder.y - 0.04f * u), Size(0.03f * u, 0.28f * u))
    limb(Offset(seatHip.x - 0.22f * u, shoulder.y), Offset(seatHip.x - 0.02f * u, seatHip.y + 0.04f * u), p.equipment, 0.042f * u)
    // Sled platform moving diagonally at 38°
    val sledDist = (0.31f + 0.18f * t) * u
    val ankle = Offset(seatHip.x + cos(-0.62f) * sledDist, seatHip.y + sin(-0.62f) * sledDist)
    val knee = solveIk(seatHip, ankle, thigh, shin, bendSign = -1f)
    // Diagonal track
    guideLine(
        Offset(seatHip.x + 0.18f * u, seatHip.y - 0.12f * u),
        Offset(seatHip.x + 0.48f * u, seatHip.y - 0.34f * u),
        color = p.equipment
    )
    val plateA = Offset(ankle.x - 0.06f * u, ankle.y - 0.09f * u)
    val plateB = Offset(ankle.x + 0.08f * u, ankle.y + 0.10f * u)
    limb(plateA, plateB, p.equipment, 0.048f * u)
    guideLine(seatHip, shoulder)
    halo(Offset((seatHip.x + knee.x) / 2f, (seatHip.y + knee.y) / 2f), 0.09f * u)

    torso(seatHip, shoulder)
    limb(seatHip, knee); limb(knee, ankle)
    headFromTorso(seatHip, shoulder, 1f)
    joint(seatHip); joint(knee); joint(ankle)
}

private fun RigCanvas.drawLunge() {
    val frontAnkle = Offset(w * 0.61f, floorY - limbW * 0.4f)
    val backAnkle = Offset(w * 0.32f, floorY - limbW * 0.4f - 0.03f * u * t)
    val hip = Offset(w * 0.46f, floorY - (shin + thigh - 0.04f * u) + 0.18f * u * t)
    val frontKnee = solveIk(frontAnkle, hip, shin, thigh, bendSign = +1f)
    val backKnee = solveIk(backAnkle, hip, shin, thigh, bendSign = +1f)
    val shoulder = Offset(hip.x + 0.02f * u, hip.y - torso)

    guideLine(frontAnkle, Offset(frontAnkle.x, h * 0.14f))
    halo(Offset((hip.x + frontKnee.x) / 2f, (hip.y + frontKnee.y) / 2f), 0.09f * u)

    farLimb(backAnkle, backKnee); farLimb(backKnee, hip)
    foot(backAnkle, 0.85f, color = p.bodyBack)
    foot(frontAnkle, 1f)
    limb(frontAnkle, frontKnee); limb(frontKnee, hip)
    torso(hip, shoulder)
    // Hands on hips
    limb(shoulder, Offset(hip.x + 0.06f * u, shoulder.y + 0.15f * u))
    limb(Offset(hip.x + 0.06f * u, shoulder.y + 0.15f * u), hip)
    headFromTorso(hip, shoulder, 1f)
    joint(hip); joint(frontKnee); joint(backKnee); joint(shoulder)
}

private fun RigCanvas.drawCalfRaise() {
    val cx = w * 0.50f
    // Raised step edge
    equipmentBox(Offset(cx - 0.16f * u, floorY - 0.07f * u), Size(0.24f * u, 0.07f * u))
    val ballFoot = Offset(cx + 0.04f * u, floorY - 0.07f * u)
    val lift = 0.075f * u * t
    val ankle = Offset(cx - 0.02f * u, floorY - 0.08f * u - lift)
    val knee = Offset(ankle.x, ankle.y - shin)
    val hip = Offset(ankle.x, knee.y - thigh)
    val shoulder = Offset(ankle.x, hip.y - torso)

    guideLine(Offset(ankle.x, floorY - 0.07f * u), Offset(ankle.x, h * 0.10f))
    halo(Offset(ankle.x - 0.02f * u, ankle.y - shin * 0.55f), 0.085f * u)

    // Foot pivoting smoothly at ball of foot
    limb(ballFoot, ankle, p.body, limbW * 0.9f)
    limb(ankle, knee); limb(knee, hip)
    torso(hip, shoulder)
    val hand = Offset(shoulder.x + 0.01f * u, hip.y + 0.04f * u)
    limb(shoulder, hand); dumbbell(hand, 0.032f * u)
    headFromTorso(hip, shoulder, 1f)
    joint(ankle); joint(hip); joint(shoulder)
}

private fun RigCanvas.drawWallSit() {
    val wallX = w * 0.36f
    // Vertical wall
    equipmentBox(Offset(wallX - 0.05f * u, h * 0.08f), Size(0.05f * u, floorY - h * 0.08f))
    val breath = 0.008f * u * t
    val hip = Offset(wallX + 0.03f * u, floorY - shin - 0.01f * u)
    val shoulder = Offset(hip.x, hip.y - torso + breath)
    val ankle = Offset(hip.x + thigh + 0.02f * u, floorY - limbW * 0.4f)
    val knee = Offset(ankle.x - 0.01f * u, hip.y)

    guideLine(ankle, Offset(ankle.x, hip.y - 0.04f * u))
    guideLine(hip, shoulder)
    halo(Offset((hip.x + knee.x) / 2f, hip.y), 0.095f * u)

    foot(ankle, 1f)
    limb(ankle, knee); limb(knee, hip)
    torso(hip, shoulder)
    // Arms crossed or resting clear of knees
    val hand = Offset(shoulder.x + 0.16f * u, shoulder.y + 0.12f * u)
    val elbow = solveIk(shoulder, hand, upperArm, forearm, bendSign = -1f)
    limb(shoulder, elbow); limb(elbow, hand)
    headFromTorso(hip, shoulder, 1f)
    joint(hip); joint(knee); joint(ankle); joint(shoulder)
}

// ---------- Push & Upper Pressing ----------

private fun RigCanvas.drawPushUp() {
    mat(w * 0.14f, w * 0.86f)
    val ankle = Offset(w * 0.22f, floorY - 0.04f * u)
    val hand = Offset(w * 0.72f, floorY - 0.02f * u)
    // Rigid plank body pivots around ankle as chest lowers toward floor
    val bodyLen = shin + thigh + torso
    val angle = (-0.37f + 0.24f * t)
    val hip = pointAlong(ankle, angle, shin + thigh)
    val shoulder = pointAlong(ankle, angle, bodyLen)
    val elbow = solveIk(shoulder, hand, upperArm, forearm, bendSign = +1f)

    guideLine(ankle, Offset(shoulder.x + 0.12f * u, shoulder.y + sin(angle) * 0.12f * u))
    halo(shoulder, 0.085f * u)
    halo(elbow, 0.055f * u)

    limb(ankle, hip); torso(hip, shoulder)
    limb(shoulder, elbow); limb(elbow, hand)
    // Toes tucked cleanly
    limb(ankle, Offset(ankle.x - 0.01f * u, floorY))
    headFromTorso(hip, shoulder, 1f)
    joint(hip); joint(shoulder); joint(elbow)
}

private fun RigCanvas.drawBenchPress(isIncline: Boolean) {
    val hip = Offset(w * 0.42f, floorY - 0.24f * u)
    val angle = if (isIncline) (-PI * 0.82f).toFloat() else (-PI).toFloat()
    val shoulder = pointAlong(hip, angle, torso)
    // Bench pad & legs
    val padStart = Offset(hip.x + 0.06f * u, hip.y + 0.03f * u)
    val padEnd = Offset(shoulder.x - 0.06f * u, shoulder.y + 0.03f * u)
    limb(padStart, padEnd, p.equipment, 0.046f * u)
    limb(Offset(padStart.x - 0.02f * u, padStart.y), Offset(padStart.x - 0.02f * u, floorY), p.equipment, 0.03f * u)
    limb(Offset(padEnd.x + 0.04f * u, padEnd.y), Offset(padEnd.x + 0.04f * u, floorY), p.equipment, 0.03f * u)

    val knee = Offset(hip.x + 0.18f * u, hip.y + 0.02f * u)
    val ankle = Offset(knee.x + 0.02f * u, floorY - limbW * 0.4f)
    // Vertical bar/dumbbell path directly above shoulders
    val topY = shoulder.y - (upperArm + forearm - 0.02f * u)
    val bottomY = shoulder.y - 0.05f * u
    val hand = Offset(shoulder.x + if (isIncline) 0.02f * u else 0.07f * u * t, topY + (bottomY - topY) * t)
    val elbow = solveIk(shoulder, hand, upperArm, forearm, bendSign = +1f)

    guideLine(Offset(hand.x, topY - 0.04f * u), Offset(hand.x, bottomY + 0.02f * u))
    halo(shoulder, 0.09f * u)

    foot(ankle, 1f)
    limb(hip, knee); limb(knee, ankle)
    torso(hip, shoulder)
    limb(shoulder, elbow); limb(elbow, hand)
    if (isIncline) dumbbell(hand, 0.042f * u) else barbellPlate(hand, 0.065f * u)
    headFromTorso(hip, shoulder, 0f)
    joint(shoulder); joint(elbow); joint(hip)
}

private fun RigCanvas.drawChestFly() {
    val cx = w * 0.50f
    val ankleL = Offset(cx - 0.09f * u, floorY - limbW * 0.4f)
    val ankleR = Offset(cx + 0.09f * u, floorY - limbW * 0.4f)
    val hip = Offset(cx, ankleL.y - (shin + thigh - 0.02f * u))
    val shoulder = Offset(cx, hip.y - torso)
    // Cable towers left & right
    equipmentBox(Offset(w * 0.12f, h * 0.14f), Size(0.035f * u, floorY - h * 0.14f))
    equipmentBox(Offset(w * 0.88f - 0.035f * u, h * 0.14f), Size(0.035f * u, floorY - h * 0.14f))
    val armReach = (0.28f - 0.21f * t) * u
    val lHand = Offset(cx - armReach, shoulder.y + 0.08f * u - 0.02f * u * t)
    val rHand = Offset(cx + armReach, shoulder.y + 0.08f * u - 0.02f * u * t)

    // Cables
    limb(Offset(w * 0.14f, shoulder.y + 0.02f * u), lHand, p.equipment, 0.012f * u)
    limb(Offset(w * 0.86f, shoulder.y + 0.02f * u), rHand, p.equipment, 0.012f * u)
    guideLine(Offset(cx - 0.3f * u, shoulder.y + 0.06f * u), Offset(cx + 0.3f * u, shoulder.y + 0.06f * u))
    halo(Offset(cx, shoulder.y + 0.06f * u), 0.095f * u)

    foot(ankleL, -1f, 0.06f * u); foot(ankleR, 1f, 0.06f * u)
    limb(ankleL, hip); limb(ankleR, hip)
    torso(hip, shoulder)
    // Softly bent elbows hugging forward
    limb(shoulder, Offset(lHand.x - 0.03f * u, lHand.y + 0.05f * u)); limb(Offset(lHand.x - 0.03f * u, lHand.y + 0.05f * u), lHand)
    limb(shoulder, Offset(rHand.x + 0.03f * u, rHand.y + 0.05f * u)); limb(Offset(rHand.x + 0.03f * u, rHand.y + 0.05f * u), rHand)
    head(Offset(cx, shoulder.y - headR * 1.55f), 0f)
    joint(shoulder); joint(hip)
}

// ---------- Back & Pulling ----------

private fun RigCanvas.drawLatPulldown() {
    val seatHip = Offset(w * 0.48f, floorY - 0.21f * u)
    val shoulder = pointAlong(seatHip, (-PI / 2f - 0.16f).toFloat(), torso)
    // Seat & overhead pulley frame
    equipmentBox(Offset(seatHip.x - 0.11f * u, seatHip.y + 0.03f * u), Size(0.22f * u, 0.04f * u))
    limb(Offset(seatHip.x, seatHip.y + 0.05f * u), Offset(seatHip.x, floorY), p.equipment, 0.032f * u)
    val pulleyTop = Offset(w * 0.50f, h * 0.08f)
    equipmentBox(Offset(pulleyTop.x - 0.08f * u, h * 0.04f), Size(0.16f * u, 0.04f * u))
    val knee = Offset(seatHip.x + 0.20f * u, seatHip.y)
    val ankle = Offset(knee.x, floorY - limbW * 0.4f)
    // Bar travels down straight toward upper chest
    val hand = Offset(shoulder.x + 0.06f * u, h * 0.16f + (shoulder.y - h * 0.16f + 0.04f * u) * t)
    val elbow = solveIk(shoulder, hand, upperArm, forearm, bendSign = +1f)

    limb(pulleyTop, hand, p.equipment, 0.013f * u)
    limb(Offset(hand.x - 0.06f * u, hand.y), Offset(hand.x + 0.06f * u, hand.y), p.equipment, 0.03f * u)
    guideLine(seatHip, shoulder)
    halo(shoulder, 0.095f * u)

    foot(ankle, 1f)
    limb(seatHip, knee); limb(knee, ankle)
    torso(seatHip, shoulder)
    limb(shoulder, elbow); limb(elbow, hand)
    headFromTorso(seatHip, shoulder, 1f)
    joint(shoulder); joint(elbow); joint(seatHip)
}

private fun RigCanvas.drawSeatedRow() {
    val seatHip = Offset(w * 0.36f, floorY - 0.16f * u)
    val shoulder = Offset(seatHip.x, seatHip.y - torso)
    val knee = Offset(seatHip.x + 0.21f * u, seatHip.y - 0.04f * u)
    val ankle = Offset(knee.x + 0.20f * u, seatHip.y + 0.02f * u)
    equipmentBox(Offset(seatHip.x - 0.09f * u, seatHip.y + 0.03f * u), Size(0.45f * u, 0.04f * u))
    equipmentBox(Offset(ankle.x + 0.05f * u, h * 0.18f), Size(0.04f * u, floorY - h * 0.18f))

    val hand = Offset(w * 0.68f - 0.28f * u * t, shoulder.y + 0.16f * u)
    val elbow = solveIk(shoulder, hand, upperArm, forearm, bendSign = +1f)
    limb(Offset(ankle.x + 0.05f * u, hand.y), hand, p.equipment, 0.013f * u)
    guideLine(seatHip, Offset(shoulder.x, h * 0.14f))
    halo(shoulder, 0.09f * u)

    limb(seatHip, knee); limb(knee, ankle)
    torso(seatHip, shoulder)
    limb(shoulder, elbow); limb(elbow, hand)
    headFromTorso(seatHip, shoulder, 1f)
    joint(shoulder); joint(elbow); joint(seatHip)
}

private fun RigCanvas.drawOneArmRow() {
    val benchY = floorY - 0.22f * u
    equipmentBox(Offset(w * 0.26f, benchY), Size(0.46f * u, 0.04f * u))
    val hip = Offset(w * 0.36f, benchY - 0.22f * u)
    val shoulder = Offset(hip.x + torso * 0.96f, hip.y - 0.03f * u)
    // Supporting knee on bench + far foot planted on floor
    val supportKnee = Offset(hip.x - 0.02f * u, benchY - 0.01f * u)
    val farAnkle = Offset(hip.x - 0.14f * u, floorY - limbW * 0.4f)
    val supportHand = Offset(shoulder.x + 0.02f * u, benchY - 0.01f * u)
    val rowHand = Offset(shoulder.x - 0.10f * u * t, shoulder.y + (0.29f - 0.19f * t) * u)
    val elbow = solveIk(shoulder, rowHand, upperArm, forearm, bendSign = +1f)

    guideLine(hip, shoulder)
    halo(Offset((hip.x + shoulder.x) * 0.65f, shoulder.y), 0.09f * u)

    foot(farAnkle, 1f, color = p.bodyBack)
    farLimb(hip, farAnkle)
    limb(hip, supportKnee); limb(supportKnee, Offset(supportKnee.x - 0.14f * u, benchY - 0.01f * u))
    farLimb(shoulder, supportHand)
    torso(hip, shoulder)
    limb(shoulder, elbow); limb(elbow, rowHand)
    dumbbell(rowHand, 0.04f * u)
    headFromTorso(hip, shoulder, 1f)
    joint(hip); joint(shoulder); joint(elbow)
}

private fun RigCanvas.drawFacePull() {
    val ankle = Offset(w * 0.38f, floorY - limbW * 0.4f)
    val hip = Offset(ankle.x, ankle.y - (shin + thigh - 0.02f * u))
    val shoulder = Offset(ankle.x, hip.y - torso)
    val pulleyX = w * 0.80f
    val ropeY = shoulder.y - 0.09f * u
    equipmentBox(Offset(pulleyX, h * 0.12f), Size(0.035f * u, floorY - h * 0.12f))
    val hand = Offset(pulleyX - 0.16f * u - 0.24f * u * t, ropeY)
    val elbow = Offset((shoulder.x + hand.x) / 2f - 0.04f * u * t, ropeY + 0.05f * u)

    limb(Offset(pulleyX, ropeY), hand, p.equipment, 0.013f * u)
    guideLine(ankle, Offset(ankle.x, h * 0.10f))
    halo(Offset(shoulder.x - 0.02f * u, shoulder.y), 0.09f * u)

    foot(ankle, 1f)
    limb(ankle, hip); torso(hip, shoulder)
    limb(shoulder, elbow); limb(elbow, hand)
    headFromTorso(hip, shoulder, 1f)
    joint(shoulder); joint(elbow); joint(hip)
}

// ---------- Shoulders & Arms ----------

private fun RigCanvas.drawOverheadPress() {
    val seatHip = Offset(w * 0.48f, floorY - 0.20f * u)
    val shoulder = pointAlong(seatHip, (-PI / 2f - 0.05f).toFloat(), torso)
    equipmentBox(Offset(seatHip.x - 0.12f * u, shoulder.y - 0.06f * u), Size(0.032f * u, 0.30f * u))
    equipmentBox(Offset(seatHip.x - 0.09f * u, seatHip.y + 0.03f * u), Size(0.20f * u, 0.035f * u))
    val knee = Offset(seatHip.x + 0.19f * u, seatHip.y)
    val ankle = Offset(knee.x, floorY - limbW * 0.4f)
    val startY = shoulder.y - 0.04f * u
    val endY = shoulder.y - (upperArm + forearm - 0.02f * u)
    val hand = Offset(shoulder.x + 0.04f * u * (1f - t), startY + (endY - startY) * t)
    val elbow = solveIk(shoulder, hand, upperArm, forearm, bendSign = +1f)

    guideLine(Offset(shoulder.x, floorY), Offset(shoulder.x, endY - 0.05f * u))
    halo(shoulder, 0.09f * u)

    foot(ankle, 1f)
    limb(seatHip, knee); limb(knee, ankle)
    torso(seatHip, shoulder)
    limb(shoulder, elbow); limb(elbow, hand)
    dumbbell(hand, 0.04f * u)
    headFromTorso(seatHip, shoulder, 1f)
    joint(shoulder); joint(elbow); joint(seatHip)
}

private fun RigCanvas.drawLateralRaise() {
    val cx = w * 0.50f
    val ankleL = Offset(cx - 0.07f * u, floorY - limbW * 0.4f)
    val ankleR = Offset(cx + 0.07f * u, floorY - limbW * 0.4f)
    val hip = Offset(cx, ankleL.y - (shin + thigh - 0.02f * u))
    val shoulder = Offset(cx, hip.y - torso)
    val armAngle = (PI * 0.42f * (1f - t)).toFloat()
    val reach = upperArm + forearm * 0.94f
    val lHand = Offset(shoulder.x - 0.06f * u - cos(armAngle) * reach, shoulder.y + sin(armAngle) * reach)
    val rHand = Offset(shoulder.x + 0.06f * u + cos(armAngle) * reach, shoulder.y + sin(armAngle) * reach)

    guideLine(Offset(cx - 0.42f * u, shoulder.y), Offset(cx + 0.42f * u, shoulder.y))
    halo(Offset(shoulder.x - 0.06f * u, shoulder.y), 0.07f * u)
    halo(Offset(shoulder.x + 0.06f * u, shoulder.y), 0.07f * u)

    foot(ankleL, -1f, 0.06f * u); foot(ankleR, 1f, 0.06f * u)
    limb(ankleL, hip); limb(ankleR, hip)
    torso(hip, shoulder)
    limb(Offset(shoulder.x - 0.05f * u, shoulder.y), lHand)
    limb(Offset(shoulder.x + 0.05f * u, shoulder.y), rHand)
    dumbbell(lHand, 0.032f * u); dumbbell(rHand, 0.032f * u)
    head(Offset(cx, shoulder.y - headR * 1.55f), 0f)
    joint(shoulder); joint(hip)
}

private fun RigCanvas.drawCurl(isHammer: Boolean) {
    val ankle = Offset(w * 0.46f, floorY - limbW * 0.4f)
    val hip = Offset(ankle.x, ankle.y - (shin + thigh - 0.02f * u))
    val shoulder = Offset(ankle.x, hip.y - torso)
    val elbow = Offset(shoulder.x + 0.01f * u, shoulder.y + upperArm)
    val angle = (PI * 0.48f - PI * 0.88f * t).toFloat()
    val hand = pointAlong(elbow, angle, forearm)

    guideLine(ankle, Offset(ankle.x, h * 0.12f))
    halo(Offset(shoulder.x + 0.025f * u, shoulder.y + upperArm * 0.55f), 0.08f * u)

    foot(ankle, 1f)
    limb(ankle, hip); torso(hip, shoulder)
    limb(shoulder, elbow); limb(elbow, hand)
    if (isHammer) {
        equipmentBox(Offset(hand.x - 0.022f * u, hand.y - 0.048f * u), Size(0.044f * u, 0.096f * u))
    } else {
        dumbbell(hand, 0.038f * u)
    }
    headFromTorso(hip, shoulder, 1f)
    joint(shoulder); joint(elbow); joint(hip)
}

private fun RigCanvas.drawTricepPushdown() {
    val ankle = Offset(w * 0.42f, floorY - limbW * 0.4f)
    val hip = Offset(ankle.x, ankle.y - (shin + thigh - 0.02f * u))
    val shoulder = pointAlong(hip, (-PI / 2f + 0.12f).toFloat(), torso)
    val elbow = Offset(shoulder.x + 0.02f * u, shoulder.y + upperArm)
    val angle = (-0.52f + 1.98f * t)
    val hand = pointAlong(elbow, angle, forearm)
    val pulley = Offset(w * 0.62f, h * 0.08f)
    equipmentBox(Offset(pulley.x + 0.04f * u, h * 0.08f), Size(0.035f * u, floorY - h * 0.08f))

    limb(pulley, hand, p.equipment, 0.013f * u)
    guideLine(hip, Offset(shoulder.x, h * 0.12f))
    halo(Offset(shoulder.x - 0.02f * u, shoulder.y + upperArm * 0.55f), 0.075f * u)

    foot(ankle, 1f)
    limb(ankle, hip); torso(hip, shoulder)
    limb(shoulder, elbow); limb(elbow, hand)
    headFromTorso(hip, shoulder, 1f)
    joint(shoulder); joint(elbow); joint(hip)
}

private fun RigCanvas.drawOverheadTricepExt() {
    val ankle = Offset(w * 0.48f, floorY - limbW * 0.4f)
    val hip = Offset(ankle.x, ankle.y - (shin + thigh - 0.02f * u))
    val shoulder = Offset(ankle.x, hip.y - torso)
    val elbow = Offset(shoulder.x, shoulder.y - upperArm)
    val angle = (-PI / 2f - 2.05f * t).toFloat()
    val hand = pointAlong(elbow, angle, forearm)

    guideLine(ankle, Offset(ankle.x, h * 0.08f))
    halo(Offset(shoulder.x - 0.03f * u, shoulder.y - upperArm * 0.5f), 0.075f * u)

    foot(ankle, 1f)
    limb(ankle, hip); torso(hip, shoulder)
    limb(shoulder, elbow); limb(elbow, hand)
    dumbbell(hand, 0.038f * u)
    headFromTorso(hip, shoulder, 1f)
    joint(shoulder); joint(elbow); joint(hip)
}

private fun RigCanvas.drawWristCurl() {
    val seatHip = Offset(w * 0.34f, floorY - 0.24f * u)
    equipmentBox(Offset(seatHip.x - 0.09f * u, seatHip.y + 0.03f * u), Size(0.20f * u, 0.04f * u))
    limb(Offset(seatHip.x, seatHip.y + 0.05f * u), Offset(seatHip.x, floorY), p.equipment, 0.03f * u)
    val knee = Offset(seatHip.x + 0.24f * u, seatHip.y + 0.02f * u)
    val ankle = Offset(knee.x, floorY - limbW * 0.4f)
    val shoulder = pointAlong(seatHip, (-PI / 2f + 0.28f).toFloat(), torso)
    val elbow = Offset(seatHip.x + 0.09f * u, seatHip.y - 0.02f * u)
    val wrist = Offset(knee.x + 0.03f * u, knee.y - 0.02f * u)
    val handAngle = (0.38f - 1.10f * t)
    val hand = pointAlong(wrist, handAngle, 0.095f * u)

    guideLine(elbow, Offset(wrist.x + 0.14f * u, wrist.y))
    halo(Offset((elbow.x + wrist.x) / 2f, wrist.y - 0.02f * u), 0.075f * u)

    foot(ankle, 1f)
    limb(seatHip, knee); limb(knee, ankle)
    torso(seatHip, shoulder)
    limb(shoulder, elbow); limb(elbow, wrist)
    limb(wrist, hand)
    dumbbell(hand, 0.032f * u)
    headFromTorso(seatHip, shoulder, 1f)
    joint(wrist); joint(elbow); joint(shoulder)
}

private fun RigCanvas.drawFarmersCarry(phase: Float) {
    val stride = sin(phase * 2f * PI.toFloat())
    val hip = Offset(w * 0.50f, floorY - (shin + thigh - 0.02f * u) - 0.015f * u * abs(stride))
    val shoulder = Offset(hip.x, hip.y - torso)
    val lAnkle = Offset(hip.x + stride * 0.11f * u, floorY - limbW * 0.4f - (if (stride > 0) stride * 0.04f * u else 0f))
    val rAnkle = Offset(hip.x - stride * 0.11f * u, floorY - limbW * 0.4f - (if (stride < 0) -stride * 0.04f * u else 0f))
    val lKnee = solveIk(hip, lAnkle, thigh, shin, bendSign = -1f)
    val rKnee = solveIk(hip, rAnkle, thigh, shin, bendSign = -1f)
    val hand = Offset(shoulder.x + 0.01f * u, hip.y + 0.04f * u)

    guideLine(Offset(hip.x, floorY), Offset(hip.x, h * 0.10f))
    halo(hand, 0.065f * u)

    farLimb(hip, rKnee); farLimb(rKnee, rAnkle); foot(rAnkle, 1f, color = p.bodyBack)
    limb(hip, lKnee); limb(lKnee, lAnkle); foot(lAnkle, 1f)
    torso(hip, shoulder)
    limb(shoulder, hand); dumbbell(hand, 0.042f * u)
    headFromTorso(hip, shoulder, 1f)
    joint(hip); joint(shoulder)
}
