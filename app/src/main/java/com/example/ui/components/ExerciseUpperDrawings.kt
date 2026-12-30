package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

// ---------- GYM CHEST (4) ----------

internal fun RigCanvas.drawFlatDbPress() {
    val benchY = floorY - 0.25f * u
    val hip = Offset(cx + 0.08f * u, benchY - 0.02f * u)
    val shoulder = Offset(hip.x - torso, hip.y)
    flatBench(shoulder.x - 0.14f * u, hip.x + 0.12f * u, benchY)

    val knee = pointAlong(hip, 0.14f, thigh)
    val ankle = Offset(knee.x + 0.02f * u, floorY - limbW * 0.4f)
    val topY = shoulder.y - (upperArm + forearm - 0.02f * u)
    val bottomY = shoulder.y - 0.045f * u
    val rawHand = Offset(shoulder.x + 0.02f * u * t, topY + (bottomY - topY) * t)
    val (elbow, hand) = solveIkPair(shoulder, rawHand, upperArm, forearm, bendSign = +1f)

    guideLine(Offset(shoulder.x, topY - 0.03f * u), Offset(shoulder.x, bottomY + 0.02f * u))
    halo(shoulder, 0.085f * u)

    foot(ankle, 1f)
    limb(hip, knee); limb(knee, ankle)
    torso(hip, shoulder)
    limb(shoulder, elbow); limb(elbow, hand)
    angledDumbbell(hand, 0f, 0.082f * u)
    head(Offset(shoulder.x - headR * 1.48f, shoulder.y - 0.01f * u), 0f)
    joint(shoulder); joint(elbow); joint(hip)
}

internal fun RigCanvas.drawInclineBbPress() {
    val hip = Offset(cx + 0.09f * u, floorY - 0.24f * u)
    // 30° incline bench angle
    val shoulder = pointAlong(hip, (-PI + 0.52f).toFloat(), torso)
    inclineBench(hip, shoulder)

    val knee = Offset(hip.x + 0.18f * u, hip.y + 0.07f * u)
    val ankle = Offset(knee.x + 0.02f * u, floorY - limbW * 0.4f)
    val topY = shoulder.y - (upperArm + forearm - 0.02f * u)
    val bottomY = shoulder.y - 0.04f * u
    val rawHand = Offset(shoulder.x + 0.03f * u * t, topY + (bottomY - topY) * t)
    val (elbow, hand) = solveIkPair(shoulder, rawHand, upperArm, forearm, bendSign = +1f)

    guideLine(Offset(shoulder.x, topY - 0.03f * u), Offset(shoulder.x, bottomY + 0.02f * u))
    halo(shoulder, 0.088f * u)

    foot(ankle, 1f)
    limb(hip, knee); limb(knee, ankle)
    torso(hip, shoulder)
    limb(shoulder, elbow); limb(elbow, hand)
    barbellPlate(hand, 0.068f * u)
    headFromTorso(hip, shoulder, 1f)
    joint(shoulder); joint(elbow); joint(hip)
}

internal fun RigCanvas.drawPecDeckFly() {
    val seatY = floorY - 0.24f * u
    val hip = Offset(cx, seatY - 0.02f * u)
    val shoulder = Offset(cx, hip.y - torso)
    // Pec deck upright frame + backrest + seat
    equipmentBox(Offset(cx - 0.16f * u, shoulder.y - 0.12f * u), Size(0.32f * u, 0.04f * u))
    equipmentBox(Offset(cx - 0.08f * u, shoulder.y - 0.08f * u), Size(0.16f * u, torso + 0.10f * u))
    equipmentBox(Offset(cx - 0.14f * u, seatY), Size(0.28f * u, 0.04f * u))
    limb(Offset(cx, seatY + 0.03f * u), Offset(cx, floorY), p.equipment, 0.032f * u)

    val ankleL = Offset(cx - 0.09f * u, floorY - limbW * 0.4f)
    val ankleR = Offset(cx + 0.09f * u, floorY - limbW * 0.4f)
    val spread = (0.29f - 0.22f * t) * u
    val lShoulder = Offset(cx - 0.07f * u, shoulder.y)
    val rShoulder = Offset(cx + 0.07f * u, shoulder.y)
    val lHand = Offset(cx - spread, shoulder.y + 0.04f * u)
    val rHand = Offset(cx + spread, shoulder.y + 0.04f * u)
    val (lElbow, lClamped) = solveIkPair(lShoulder, lHand, upperArm, forearm, bendSign = -1f)
    val (rElbow, rClamped) = solveIkPair(rShoulder, rHand, upperArm, forearm, bendSign = +1f)

    // Machine fly arms from overhead pivot
    limb(Offset(cx - 0.14f * u, shoulder.y - 0.09f * u), lClamped, p.equipment, 0.020f * u)
    limb(Offset(cx + 0.14f * u, shoulder.y - 0.09f * u), rClamped, p.equipment, 0.020f * u)
    guideLine(Offset(cx - 0.30f * u, shoulder.y + 0.04f * u), Offset(cx + 0.30f * u, shoulder.y + 0.04f * u))
    halo(Offset(cx, shoulder.y + 0.05f * u), 0.095f * u)

    foot(ankleL, -1f, 0.06f * u); foot(ankleR, 1f, 0.06f * u)
    limb(Offset(cx - 0.06f * u, hip.y), ankleL); limb(Offset(cx + 0.06f * u, hip.y), ankleR)
    torso(hip, shoulder)
    limb(lShoulder, lElbow); limb(lElbow, lClamped)
    limb(rShoulder, rElbow); limb(rElbow, rClamped)
    head(Offset(cx, shoulder.y - headR * 1.55f), 0f)
    joint(lShoulder); joint(rShoulder); joint(hip)
}

internal fun RigCanvas.drawLowHighCableFly() {
    val ankleL = Offset(cx - 0.09f * u, floorY - limbW * 0.4f)
    val ankleR = Offset(cx + 0.09f * u, floorY - limbW * 0.4f)
    val hip = Offset(cx, ankleL.y - (shin + thigh - 0.02f * u))
    val shoulder = Offset(cx, hip.y - torso)

    // Left & right towers with LOW pulleys (knee height)
    val towerOffset = 0.44f * u
    val pulleyY = floorY - 0.18f * u
    equipmentBox(Offset(cx - towerOffset - 0.03f * u, h * 0.12f), Size(0.035f * u, floorY - h * 0.12f))
    equipmentBox(Offset(cx + towerOffset - 0.005f * u, h * 0.12f), Size(0.035f * u, floorY - h * 0.12f))
    joint(Offset(cx - towerOffset, pulleyY), 0.018f * u, p.equipment)
    joint(Offset(cx + towerOffset, pulleyY), 0.018f * u, p.equipment)

    // Hands sweep LOW-WIDE up to UPPER-CHEST CENTER
    val lShoulder = Offset(cx - 0.07f * u, shoulder.y)
    val rShoulder = Offset(cx + 0.07f * u, shoulder.y)
    val reachX = (0.28f - 0.21f * t) * u
    val handY = (shoulder.y + 0.22f * u) - 0.26f * u * t
    val (lElbow, lHand) = solveIkPair(lShoulder, Offset(cx - reachX, handY), upperArm, forearm, bendSign = -1f)
    val (rElbow, rHand) = solveIkPair(rShoulder, Offset(cx + reachX, handY), upperArm, forearm, bendSign = +1f)

    cableLine(Offset(cx - towerOffset, pulleyY), lHand)
    cableLine(Offset(cx + towerOffset, pulleyY), rHand)
    guideLine(Offset(cx - 0.28f * u, shoulder.y + 0.22f * u), Offset(cx, shoulder.y - 0.04f * u))
    guideLine(Offset(cx + 0.28f * u, shoulder.y + 0.22f * u), Offset(cx, shoulder.y - 0.04f * u))
    halo(Offset(cx, shoulder.y - 0.01f * u), 0.085f * u)

    foot(ankleL, -1f, 0.06f * u); foot(ankleR, 1f, 0.06f * u)
    limb(ankleL, hip); limb(ankleR, hip)
    torso(hip, shoulder)
    limb(lShoulder, lElbow); limb(lElbow, lHand)
    limb(rShoulder, rElbow); limb(rElbow, rHand)
    head(Offset(cx, shoulder.y - headR * 1.55f), 0f)
    joint(lShoulder); joint(rShoulder); joint(hip)
}

// ---------- GYM BACK (4) ----------

internal fun RigCanvas.drawChestSupportedRow() {
    val hip = Offset(cx - 0.12f * u, floorY - 0.34f * u)
    // Chest lying face-down along 35° incline bench
    val shoulder = pointAlong(hip, -0.58f, torso)
    val benchA = Offset(hip.x - 0.05f * u, hip.y + 0.04f * u)
    val benchB = Offset(shoulder.x + 0.06f * u, shoulder.y + 0.04f * u)
    limb(benchA, benchB, p.equipment, 0.042f * u)
    limb(Offset(benchA.x + 0.04f * u, benchA.y), Offset(benchA.x + 0.04f * u, floorY), p.equipment, 0.030f * u)
    limb(Offset(benchB.x - 0.05f * u, benchB.y), Offset(benchB.x - 0.05f * u, floorY), p.equipment, 0.030f * u)

    val knee = pointAlong(hip, 2.35f, thigh * 0.85f)
    val ankle = Offset(knee.x - 0.04f * u, floorY - limbW * 0.4f)
    // Arms hang down (t=0) and row elbows UP & BACK past ribs (t=1)
    val rawHand = Offset(
        shoulder.x - 0.06f * u * t,
        shoulder.y + (0.30f - 0.19f * t) * u
    )
    val (elbow, hand) = solveIkPair(shoulder, rawHand, upperArm, forearm, bendSign = +1f)

    guideLine(hip, shoulder)
    halo(Offset((hip.x + shoulder.x) * 0.58f, shoulder.y - 0.02f * u), 0.088f * u)

    foot(ankle, 1f)
    limb(hip, knee); limb(knee, ankle)
    torso(hip, shoulder)
    limb(shoulder, elbow); limb(elbow, hand)
    dumbbell(hand, 0.038f * u)
    headFromTorso(hip, shoulder, 1f)
    joint(hip); joint(shoulder); joint(elbow)
}

internal fun RigCanvas.drawLatPulldown() {
    val seatY = floorY - 0.24f * u
    val hip = Offset(cx - 0.04f * u, seatY - 0.02f * u)
    val shoulder = pointAlong(hip, (-PI / 2f - 0.16f).toFloat(), torso)
    // Seat, thigh roller pad, and overhead pulley
    equipmentBox(Offset(hip.x - 0.11f * u, seatY), Size(0.24f * u, 0.04f * u))
    limb(Offset(hip.x, seatY + 0.03f * u), Offset(hip.x, floorY), p.equipment, 0.030f * u)
    val knee = Offset(hip.x + 0.20f * u, hip.y - 0.01f * u)
    val ankle = Offset(knee.x, floorY - limbW * 0.4f)
    equipmentBox(Offset(knee.x - 0.06f * u, knee.y - 0.055f * u), Size(0.08f * u, 0.035f * u))

    val pulleyTop = Offset(shoulder.x + 0.06f * u, floorY - 0.90f * u)
    equipmentBox(Offset(pulleyTop.x - 0.09f * u, pulleyTop.y - 0.035f * u), Size(0.18f * u, 0.035f * u))

    val topY = shoulder.y - (upperArm + forearm - 0.02f * u)
    val bottomY = shoulder.y + 0.06f * u
    val rawHand = Offset(shoulder.x + 0.06f * u, topY + (bottomY - topY) * t)
    val (elbow, hand) = solveIkPair(shoulder, rawHand, upperArm, forearm, bendSign = +1f)

    cableLine(pulleyTop, hand)
    limb(Offset(hand.x - 0.065f * u, hand.y), Offset(hand.x + 0.065f * u, hand.y), p.equipment, 0.028f * u)
    guideLine(hip, shoulder)
    halo(Offset(shoulder.x - 0.01f * u, shoulder.y + 0.04f * u), 0.088f * u)

    foot(ankle, 1f)
    limb(hip, knee); limb(knee, ankle)
    torso(hip, shoulder)
    limb(shoulder, elbow); limb(elbow, hand)
    headFromTorso(hip, shoulder, 1f)
    joint(shoulder); joint(elbow); joint(hip)
}

internal fun RigCanvas.drawStraightArmPulldown() {
    val ankle = Offset(cx - 0.14f * u, floorY - limbW * 0.4f)
    val hip = Offset(ankle.x - 0.04f * u, ankle.y - (shin + thigh - 0.03f * u))
    val knee = solveIk(ankle, hip, shin, thigh, bendSign = +1f)
    // Slight hip hinge with flat neutral spine
    val shoulder = pointAlong(hip, (-PI / 2f + 0.38f).toFloat(), torso)
    val pulleyTop = Offset(cx + 0.34f * u, floorY - 0.90f * u)
    equipmentBox(Offset(pulleyTop.x, pulleyTop.y - 0.03f * u), Size(0.035f * u, 0.90f * u + 0.03f * u))

    // Nearly straight arm (fixed ~12° bend) sweeping down in an arc to thighs
    val sweepAngle = (-0.28f + 1.56f * t)
    val rawHand = pointAlong(shoulder, sweepAngle, upperArm + forearm * 0.94f)
    val (elbow, hand) = solveIkPair(shoulder, rawHand, upperArm, forearm, bendSign = -1f)

    cableLine(pulleyTop, hand)
    limb(Offset(hand.x - 0.02f * u, hand.y - 0.035f * u), Offset(hand.x + 0.02f * u, hand.y + 0.035f * u), p.equipment, 0.026f * u)
    guideLine(hip, shoulder)
    halo(Offset(shoulder.x - 0.02f * u, shoulder.y + 0.08f * u), 0.088f * u)

    foot(ankle, 1f)
    limb(ankle, knee); limb(knee, hip)
    torso(hip, shoulder)
    limb(shoulder, elbow); limb(elbow, hand)
    headFromTorso(hip, shoulder, 1f)
    joint(shoulder); joint(elbow); joint(hip)
}

internal fun RigCanvas.drawSingleArmCableRow() {
    val benchY = floorY - 0.16f * u
    val hip = Offset(cx - 0.14f * u, benchY - 0.02f * u)
    val shoulder = Offset(hip.x, hip.y - torso)
    val knee = Offset(hip.x + 0.21f * u, hip.y - 0.04f * u)
    val ankle = Offset(knee.x + 0.18f * u, hip.y + 0.02f * u)
    equipmentBox(Offset(hip.x - 0.09f * u, benchY), Size(0.46f * u, 0.04f * u))
    val towerX = ankle.x + 0.06f * u
    equipmentBox(Offset(towerX, floorY - 0.80f * u), Size(0.036f * u, 0.80f * u))

    // Back arm braced gently near hip/thigh
    farLimb(shoulder, Offset(hip.x + 0.06f * u, hip.y - 0.04f * u))
    val rawHand = Offset(shoulder.x + (0.31f - 0.22f * t) * u, shoulder.y + 0.15f * u)
    val (elbow, hand) = solveIkPair(shoulder, rawHand, upperArm, forearm, bendSign = +1f)

    cableLine(Offset(towerX, hand.y), hand)
    guideLine(hip, Offset(shoulder.x, shoulder.y - 0.12f * u))
    halo(Offset(shoulder.x - 0.02f * u, shoulder.y + 0.05f * u), 0.088f * u)

    limb(hip, knee); limb(knee, ankle)
    torso(hip, shoulder)
    limb(shoulder, elbow); limb(elbow, hand)
    headFromTorso(hip, shoulder, 1f)
    joint(shoulder); joint(elbow); joint(hip)
}

// ---------- GYM SHOULDERS (4) ----------

internal fun RigCanvas.drawArnoldPress() {
    val seatY = floorY - 0.23f * u
    val hip = Offset(cx, seatY - 0.02f * u)
    val shoulder = Offset(cx, hip.y - torso)
    // Upright bench pad behind torso
    equipmentBox(Offset(cx - 0.10f * u, shoulder.y - 0.06f * u), Size(0.20f * u, torso + 0.08f * u))
    equipmentBox(Offset(cx - 0.14f * u, seatY), Size(0.28f * u, 0.036f * u))
    limb(Offset(cx, seatY + 0.03f * u), Offset(cx, floorY), p.equipment, 0.030f * u)

    val ankleL = Offset(cx - 0.09f * u, floorY - limbW * 0.4f)
    val ankleR = Offset(cx + 0.09f * u, floorY - limbW * 0.4f)
    // Rotating Arnold arc: tucked close in front at chin (t=0) -> wide out & pressed overhead (t=1)
    val lShoulder = Offset(cx - 0.07f * u, shoulder.y)
    val rShoulder = Offset(cx + 0.07f * u, shoulder.y)
    val spreadX = (0.08f + 0.14f * sin(t * PI.toFloat()) + 0.04f * t) * u
    val handY = (shoulder.y - 0.02f * u) - (upperArm + forearm - 0.05f * u) * t
    val (lElbow, lHand) = solveIkPair(lShoulder, Offset(cx - spreadX, handY), upperArm, forearm, bendSign = -1f)
    val (rElbow, rHand) = solveIkPair(rShoulder, Offset(cx + spreadX, handY), upperArm, forearm, bendSign = +1f)

    guideLine(Offset(cx, floorY), Offset(cx, shoulder.y - 0.34f * u))
    halo(lShoulder, 0.065f * u); halo(rShoulder, 0.065f * u)

    foot(ankleL, -1f, 0.06f * u); foot(ankleR, 1f, 0.06f * u)
    limb(Offset(cx - 0.06f * u, hip.y), ankleL); limb(Offset(cx + 0.06f * u, hip.y), ankleR)
    torso(hip, shoulder)
    limb(lShoulder, lElbow); limb(lElbow, lHand); dumbbell(lHand, 0.030f * u)
    limb(rShoulder, rElbow); limb(rElbow, rHand); dumbbell(rHand, 0.030f * u)
    head(Offset(cx, shoulder.y - headR * 1.55f), 0f)
    joint(lShoulder); joint(rShoulder); joint(lElbow); joint(rElbow)
}

internal fun RigCanvas.drawCableLateralRaise() {
    val ankleL = Offset(cx - 0.07f * u, floorY - limbW * 0.4f)
    val ankleR = Offset(cx + 0.07f * u, floorY - limbW * 0.4f)
    val hip = Offset(cx, ankleL.y - (shin + thigh - 0.02f * u))
    val shoulder = Offset(cx, hip.y - torso)

    // Single low pulley on the left side
    val pulley = Offset(cx - 0.34f * u, floorY - 0.14f * u)
    equipmentBox(Offset(pulley.x - 0.032f * u, floorY - 0.85f * u), Size(0.034f * u, 0.85f * u))
    joint(pulley, 0.018f * u, p.equipment)

    val rShoulder = Offset(cx + 0.065f * u, shoulder.y)
    val armAngle = (PI * 0.45f * (1f - t)).toFloat()
    val rawHand = pointAlong(rShoulder, armAngle, upperArm + forearm * 0.94f)
    val (rElbow, rHand) = solveIkPair(rShoulder, rawHand, upperArm, forearm, bendSign = +1f)

    cableLine(pulley, rHand)
    guideLine(Offset(cx - 0.10f * u, shoulder.y), Offset(cx + 0.42f * u, shoulder.y))
    halo(rShoulder, 0.075f * u)

    foot(ankleL, -1f, 0.06f * u); foot(ankleR, 1f, 0.06f * u)
    limb(ankleL, hip); limb(ankleR, hip)
    torso(hip, shoulder)
    // Left hand braced calmly near hip
    limb(Offset(cx - 0.065f * u, shoulder.y), Offset(cx - 0.09f * u, hip.y - 0.04f * u))
    limb(rShoulder, rElbow); limb(rElbow, rHand)
    head(Offset(cx, shoulder.y - headR * 1.55f), 0f)
    joint(rShoulder); joint(rElbow); joint(hip)
}

internal fun RigCanvas.drawReversePecDeck() {
    val seatY = floorY - 0.24f * u
    val hip = Offset(cx, seatY - 0.02f * u)
    val shoulder = Offset(cx, hip.y - torso)
    // Front machine pad visible in front of chest (rear-facing view!)
    equipmentBox(Offset(cx - 0.09f * u, shoulder.y - 0.08f * u), Size(0.18f * u, 0.28f * u))
    equipmentBox(Offset(cx - 0.14f * u, seatY), Size(0.28f * u, 0.036f * u))
    limb(Offset(cx, seatY + 0.03f * u), Offset(cx, floorY), p.equipment, 0.030f * u)

    val ankleL = Offset(cx - 0.09f * u, floorY - limbW * 0.4f)
    val ankleR = Offset(cx + 0.09f * u, floorY - limbW * 0.4f)
    // Arms start close forward (t=0) and sweep WIDE OUT to shoulder line (t=1)
    val spread = (0.09f + 0.22f * t) * u
    val lShoulder = Offset(cx - 0.07f * u, shoulder.y)
    val rShoulder = Offset(cx + 0.07f * u, shoulder.y)
    val (lElbow, lHand) = solveIkPair(lShoulder, Offset(cx - spread, shoulder.y + 0.02f * u), upperArm, forearm, bendSign = -1f)
    val (rElbow, rHand) = solveIkPair(rShoulder, Offset(cx + spread, shoulder.y + 0.02f * u), upperArm, forearm, bendSign = +1f)

    limb(Offset(cx - 0.09f * u, shoulder.y - 0.08f * u), lHand, p.equipment, 0.018f * u)
    limb(Offset(cx + 0.09f * u, shoulder.y - 0.08f * u), rHand, p.equipment, 0.018f * u)
    guideLine(Offset(cx - 0.34f * u, shoulder.y), Offset(cx + 0.34f * u, shoulder.y))
    halo(lShoulder, 0.070f * u); halo(rShoulder, 0.070f * u)

    foot(ankleL, -1f, 0.06f * u); foot(ankleR, 1f, 0.06f * u)
    limb(Offset(cx - 0.06f * u, hip.y), ankleL); limb(Offset(cx + 0.06f * u, hip.y), ankleR)
    torso(hip, shoulder)
    limb(lShoulder, lElbow); limb(lElbow, lHand)
    limb(rShoulder, rElbow); limb(rElbow, rHand)
    // Rear view head (no eye marker)
    head(Offset(cx, shoulder.y - headR * 1.55f), 0f)
    joint(lShoulder); joint(rShoulder); joint(hip)
}

internal fun RigCanvas.drawStandingBbOhp() {
    val ankle = Offset(cx, floorY - limbW * 0.4f)
    val hip = Offset(ankle.x, ankle.y - (shin + thigh - 0.02f * u))
    val shoulder = Offset(hip.x, hip.y - torso)
    val startY = shoulder.y - 0.03f * u
    val endY = shoulder.y - (upperArm + forearm - 0.02f * u)
    val rawHand = Offset(shoulder.x + 0.045f * u * (1f - t), startY + (endY - startY) * t)
    val (elbow, hand) = solveIkPair(shoulder, rawHand, upperArm, forearm, bendSign = +1f)

    guideLine(Offset(ankle.x, floorY), Offset(ankle.x, endY - 0.05f * u))
    halo(shoulder, 0.085f * u)

    foot(ankle, 1f)
    limb(ankle, hip); torso(hip, shoulder)
    limb(shoulder, elbow); limb(elbow, hand)
    barbellPlate(hand, 0.064f * u)
    headFromTorso(hip, shoulder, 1f)
    joint(shoulder); joint(elbow); joint(hip)
}

// ---------- GYM BICEPS (4) ----------

internal fun RigCanvas.drawInclineDbCurl() {
    val hip = Offset(cx - 0.02f * u, floorY - 0.24f * u)
    // 45° incline bench
    val shoulder = pointAlong(hip, (-PI * 0.72f).toFloat(), torso)
    inclineBench(hip, shoulder)
    val knee = Offset(hip.x + 0.19f * u, hip.y + 0.04f * u)
    val ankle = Offset(knee.x + 0.02f * u, floorY - limbW * 0.4f)
    // Upper arm hangs strictly vertically DOWN behind torso!
    val elbow = Offset(shoulder.x, shoulder.y + upperArm)
    val angle = (PI * 0.50f - PI * 0.90f * t).toFloat()
    val hand = pointAlong(elbow, angle, forearm)

    guideLine(shoulder, Offset(shoulder.x, elbow.y + 0.10f * u))
    halo(Offset(shoulder.x + 0.02f * u, shoulder.y + upperArm * 0.58f), 0.075f * u)

    foot(ankle, 1f)
    limb(hip, knee); limb(knee, ankle)
    torso(hip, shoulder)
    limb(shoulder, elbow); limb(elbow, hand)
    dumbbell(hand, 0.036f * u)
    headFromTorso(hip, shoulder, 1f)
    joint(shoulder); joint(elbow); joint(hip)
}

internal fun RigCanvas.drawPreacherCurl() {
    val seatY = floorY - 0.22f * u
    val hip = Offset(cx - 0.12f * u, seatY - 0.02f * u)
    val shoulder = pointAlong(hip, (-PI / 2f + 0.36f).toFloat(), torso)
    val knee = Offset(hip.x + 0.20f * u, hip.y + 0.03f * u)
    val ankle = Offset(knee.x + 0.01f * u, floorY - limbW * 0.4f)
    // Angled preacher pad directly beneath upper arm
    val padTop = Offset(shoulder.x + 0.02f * u, shoulder.y + 0.04f * u)
    val padBottom = pointAlong(padTop, 0.85f, upperArm * 1.15f)
    equipmentBox(Offset(hip.x - 0.09f * u, seatY), Size(0.20f * u, 0.038f * u))
    limb(Offset(hip.x, seatY + 0.03f * u), Offset(hip.x, floorY), p.equipment, 0.030f * u)
    limb(padTop, padBottom, p.equipment, 0.044f * u)
    limb(padBottom, Offset(padBottom.x, floorY), p.equipment, 0.030f * u)

    // Upper arm stays glued flush to pad!
    val elbow = pointAlong(shoulder, 0.85f, upperArm)
    val curlAngle = (0.72f - 1.95f * t)
    val hand = pointAlong(elbow, curlAngle, forearm)

    guideLine(shoulder, elbow)
    halo(Offset((shoulder.x + elbow.x) * 0.5f + 0.02f * u, (shoulder.y + elbow.y) * 0.5f), 0.075f * u)

    foot(ankle, 1f)
    limb(hip, knee); limb(knee, ankle)
    torso(hip, shoulder)
    limb(shoulder, elbow); limb(elbow, hand)
    barbellPlate(hand, 0.052f * u)
    headFromTorso(hip, shoulder, 1f)
    joint(shoulder); joint(elbow)
}

internal fun RigCanvas.drawCableHammerCurl() {
    val ankle = Offset(cx - 0.08f * u, floorY - limbW * 0.4f)
    val hip = Offset(ankle.x, ankle.y - (shin + thigh - 0.02f * u))
    val shoulder = Offset(ankle.x, hip.y - torso)
    // Low cable pulley ahead of feet
    val pulley = Offset(cx + 0.28f * u, floorY - 0.14f * u)
    equipmentBox(Offset(pulley.x, floorY - 0.82f * u), Size(0.035f * u, 0.82f * u))
    joint(pulley, 0.016f * u, p.equipment)

    val elbow = Offset(shoulder.x + 0.015f * u, shoulder.y + upperArm)
    val angle = (PI * 0.46f - PI * 0.86f * t).toFloat()
    val hand = pointAlong(elbow, angle, forearm)

    cableLine(pulley, hand)
    guideLine(ankle, Offset(ankle.x, shoulder.y - 0.10f * u))
    halo(Offset(shoulder.x + 0.02f * u, shoulder.y + upperArm * 0.58f), 0.075f * u)

    foot(ankle, 1f)
    limb(ankle, hip); torso(hip, shoulder)
    limb(shoulder, elbow); limb(elbow, hand)
    // Neutral-grip rope end oriented along forearm
    angledDumbbell(hand, angle, 0.068f * u)
    headFromTorso(hip, shoulder, 1f)
    joint(shoulder); joint(elbow); joint(hip)
}

internal fun RigCanvas.drawConcentrationCurl() {
    val seatY = floorY - 0.24f * u
    val hip = Offset(cx - 0.10f * u, seatY - 0.02f * u)
    equipmentBox(Offset(hip.x - 0.11f * u, seatY), Size(0.24f * u, 0.04f * u))
    limb(Offset(hip.x, seatY + 0.03f * u), Offset(hip.x, floorY), p.equipment, 0.030f * u)

    val knee = Offset(hip.x + 0.22f * u, hip.y + 0.02f * u)
    val ankle = Offset(knee.x, floorY - limbW * 0.4f)
    // Torso leaned forward bracing elbow tightly against inner thigh
    val shoulder = pointAlong(hip, (-PI / 2f + 0.58f).toFloat(), torso)
    val elbow = Offset(knee.x - 0.03f * u, knee.y + 0.04f * u)
    val curlAngle = (PI * 0.52f - PI * 0.90f * t).toFloat()
    val hand = pointAlong(elbow, curlAngle, forearm)

    guideLine(shoulder, elbow)
    halo(Offset((shoulder.x + elbow.x) * 0.5f, (shoulder.y + elbow.y) * 0.5f), 0.075f * u)

    foot(ankle, 1f)
    limb(hip, knee); limb(knee, ankle)
    torso(hip, shoulder)
    limb(shoulder, elbow); limb(elbow, hand)
    dumbbell(hand, 0.034f * u)
    headFromTorso(hip, shoulder, 1f)
    joint(shoulder); joint(elbow); joint(knee)
}

// ---------- GYM TRICEPS (4) ----------

internal fun RigCanvas.drawLyingSkullCrusher() {
    val benchY = floorY - 0.25f * u
    val hip = Offset(cx + 0.09f * u, benchY - 0.02f * u)
    val shoulder = Offset(hip.x - torso, hip.y)
    flatBench(shoulder.x - 0.14f * u, hip.x + 0.12f * u, benchY)

    val knee = pointAlong(hip, 0.14f, thigh)
    val ankle = Offset(knee.x + 0.02f * u, floorY - limbW * 0.4f)
    // Upper arm angled slightly back ~15° past vertical and LOCKED stationary
    val elbow = pointAlong(shoulder, (-PI / 2f - 0.26f).toFloat(), upperArm)
    val forearmAngle = (PI - 0.28f - 1.92f * t).toFloat()
    val hand = pointAlong(elbow, forearmAngle, forearm)

    guideLine(shoulder, elbow)
    halo(Offset((shoulder.x + elbow.x) * 0.5f - 0.02f * u, (shoulder.y + elbow.y) * 0.5f), 0.075f * u)

    foot(ankle, 1f)
    limb(hip, knee); limb(knee, ankle)
    torso(hip, shoulder)
    limb(shoulder, elbow); limb(elbow, hand)
    barbellPlate(hand, 0.052f * u)
    head(Offset(shoulder.x - headR * 1.48f, shoulder.y - 0.01f * u), 0f)
    joint(shoulder); joint(elbow); joint(hip)
}

internal fun RigCanvas.drawCableOverheadExt() {
    val frontAnkle = Offset(cx + 0.08f * u, floorY - limbW * 0.4f)
    val backAnkle = Offset(cx - 0.12f * u, floorY - limbW * 0.4f)
    val hip = Offset(cx - 0.02f * u, floorY - (shin + thigh - 0.05f * u))
    val frontKnee = solveIk(frontAnkle, hip, shin, thigh, bendSign = +1f)
    val backKnee = solveIk(backAnkle, hip, shin, thigh, bendSign = +1f)
    // Leaning forward ~22° facing away from cable tower on left
    val shoulder = pointAlong(hip, (-PI / 2f + 0.36f).toFloat(), torso)
    val pulley = Offset(cx - 0.36f * u, shoulder.y - 0.06f * u)
    equipmentBox(Offset(pulley.x - 0.035f * u, floorY - 0.85f * u), Size(0.035f * u, 0.85f * u))
    joint(pulley, 0.016f * u, p.equipment)

    // Upper arm steady beside temples reaching forward-up
    val elbow = pointAlong(shoulder, -0.42f, upperArm)
    val forearmAngle = (-2.65f + 2.22f * t)
    val hand = pointAlong(elbow, forearmAngle, forearm)

    cableLine(pulley, hand)
    guideLine(backAnkle, shoulder)
    halo(Offset((shoulder.x + elbow.x) * 0.5f, (shoulder.y + elbow.y) * 0.5f - 0.02f * u), 0.075f * u)

    farLimb(backAnkle, backKnee); farLimb(backKnee, hip); foot(backAnkle, 0.85f, color = p.bodyBack)
    foot(frontAnkle, 1f)
    limb(frontAnkle, frontKnee); limb(frontKnee, hip)
    torso(hip, shoulder)
    limb(shoulder, elbow); limb(elbow, hand)
    headFromTorso(hip, shoulder, 1f)
    joint(shoulder); joint(elbow); joint(hip)
}

internal fun RigCanvas.drawTricepPushdown() {
    val ankle = Offset(cx - 0.10f * u, floorY - limbW * 0.4f)
    val hip = Offset(ankle.x, ankle.y - (shin + thigh - 0.02f * u))
    val shoulder = pointAlong(hip, (-PI / 2f + 0.14f).toFloat(), torso)
    val elbow = Offset(shoulder.x + 0.02f * u, shoulder.y + upperArm)
    val angle = (-0.50f + 1.96f * t)
    val hand = pointAlong(elbow, angle, forearm)
    val pulley = Offset(cx + 0.24f * u, floorY - 0.90f * u)
    equipmentBox(Offset(pulley.x + 0.03f * u, pulley.y - 0.03f * u), Size(0.035f * u, 0.93f * u))

    cableLine(pulley, hand)
    guideLine(ankle, Offset(ankle.x, shoulder.y - 0.10f * u))
    halo(Offset(shoulder.x - 0.02f * u, shoulder.y + upperArm * 0.55f), 0.075f * u)

    foot(ankle, 1f)
    limb(ankle, hip); torso(hip, shoulder)
    limb(shoulder, elbow); limb(elbow, hand)
    headFromTorso(hip, shoulder, 1f)
    joint(shoulder); joint(elbow); joint(hip)
}

internal fun RigCanvas.drawDbKickback() {
    val benchY = floorY - 0.24f * u
    flatBench(cx - 0.26f * u, cx + 0.26f * u, benchY)
    val hip = Offset(cx - 0.14f * u, benchY - 0.20f * u)
    val shoulder = Offset(hip.x + torso * 0.98f, hip.y - 0.01f * u)
    val supportKnee = Offset(hip.x - 0.01f * u, benchY - 0.01f * u)
    val supportHand = Offset(shoulder.x + 0.01f * u, benchY - 0.01f * u)
    val farAnkle = Offset(hip.x - 0.10f * u, floorY - limbW * 0.4f)
    // Upper arm pinned horizontally alongside ribs (toward back!)
    val elbow = Offset(shoulder.x - upperArm * 0.96f, shoulder.y + 0.025f * u)
    val forearmAngle = (PI / 2f + PI / 2f * t).toFloat()
    val hand = pointAlong(elbow, forearmAngle, forearm)

    guideLine(hip, shoulder)
    halo(Offset((shoulder.x + elbow.x) * 0.5f, elbow.y - 0.02f * u), 0.075f * u)

    foot(farAnkle, 1f, color = p.bodyBack)
    farLimb(hip, farAnkle)
    limb(hip, supportKnee); limb(supportKnee, Offset(supportKnee.x - 0.13f * u, benchY - 0.01f * u))
    farLimb(shoulder, supportHand)
    torso(hip, shoulder)
    limb(shoulder, elbow); limb(elbow, hand)
    dumbbell(hand, 0.032f * u)
    headFromTorso(hip, shoulder, 1f)
    joint(shoulder); joint(elbow); joint(hip)
}

// ---------- GYM FOREARMS (4) ----------

internal fun RigCanvas.drawWristCurl(isReverse: Boolean = false) {
    val seatY = floorY - 0.24f * u
    val hip = Offset(cx - 0.14f * u, seatY - 0.02f * u)
    equipmentBox(Offset(hip.x - 0.10f * u, seatY), Size(0.22f * u, 0.04f * u))
    limb(Offset(hip.x, seatY + 0.03f * u), Offset(hip.x, floorY), p.equipment, 0.030f * u)
    val knee = Offset(hip.x + 0.24f * u, hip.y + 0.02f * u)
    val ankle = Offset(knee.x, floorY - limbW * 0.4f)
    val shoulder = pointAlong(hip, (-PI / 2f + 0.26f).toFloat(), torso)
    val elbow = Offset(hip.x + 0.09f * u, hip.y - 0.02f * u)
    val wrist = Offset(knee.x + 0.03f * u, knee.y - 0.02f * u)
    val handAngle = if (isReverse) (0.34f - 0.96f * t) else (0.42f - 1.12f * t)
    val hand = pointAlong(wrist, handAngle, 0.095f * u)

    guideLine(elbow, Offset(wrist.x + 0.14f * u, wrist.y))
    val haloY = if (isReverse) wrist.y - 0.035f * u else wrist.y + 0.01f * u
    halo(Offset((elbow.x + wrist.x) * 0.5f, haloY), 0.070f * u)

    foot(ankle, 1f)
    limb(hip, knee); limb(knee, ankle)
    torso(hip, shoulder)
    limb(shoulder, elbow); limb(elbow, wrist)
    limb(wrist, hand)
    dumbbell(hand, 0.030f * u)
    headFromTorso(hip, shoulder, 1f)
    joint(wrist); joint(elbow); joint(shoulder)
}

internal fun RigCanvas.drawPlatePinchHold() {
    val breath = 0.008f * u * t
    val ankleL = Offset(cx - 0.07f * u, floorY - limbW * 0.4f)
    val ankleR = Offset(cx + 0.07f * u, floorY - limbW * 0.4f)
    val hip = Offset(cx, ankleL.y - (shin + thigh - 0.02f * u))
    val shoulder = Offset(cx, hip.y - torso - breath)
    val lHand = Offset(cx - 0.12f * u, hip.y + 0.03f * u)
    val rHand = Offset(cx + 0.12f * u, hip.y + 0.03f * u)

    guideLine(Offset(cx, floorY), Offset(cx, shoulder.y - 0.14f * u))
    guideLine(Offset(cx - 0.22f * u, shoulder.y), Offset(cx + 0.22f * u, shoulder.y))
    halo(lHand, 0.060f * u); halo(rHand, 0.060f * u)

    foot(ankleL, -1f, 0.06f * u); foot(ankleR, 1f, 0.06f * u)
    limb(ankleL, hip); limb(ankleR, hip)
    torso(hip, shoulder)
    limb(Offset(cx - 0.07f * u, shoulder.y), lHand)
    limb(Offset(cx + 0.07f * u, shoulder.y), rHand)
    // Vertical pinched plates viewed edge-on
    equipmentBox(Offset(lHand.x - 0.016f * u, lHand.y - 0.02f * u), Size(0.032f * u, 0.14f * u))
    equipmentBox(Offset(rHand.x - 0.016f * u, rHand.y - 0.02f * u), Size(0.032f * u, 0.14f * u))
    head(Offset(cx, shoulder.y - headR * 1.55f), 0f)
    joint(shoulder); joint(hip)
}

internal fun RigCanvas.drawBehindBackWristCurl() {
    val ankle = Offset(cx + 0.02f * u, floorY - limbW * 0.4f)
    val hip = Offset(ankle.x, ankle.y - (shin + thigh - 0.02f * u))
    val shoulder = Offset(ankle.x, hip.y - torso)
    // Arm hangs straight down behind glutes holding barbell
    val wrist = Offset(hip.x - 0.055f * u, hip.y + 0.045f * u)
    val handAngle = (PI - 0.20f + 0.95f * t).toFloat()
    val hand = pointAlong(wrist, handAngle, 0.085f * u)

    guideLine(ankle, Offset(ankle.x, shoulder.y - 0.10f * u))
    halo(wrist, 0.072f * u)

    foot(ankle, 1f)
    limb(ankle, hip); torso(hip, shoulder)
    limb(shoulder, wrist); limb(wrist, hand)
    barbellPlate(hand, 0.046f * u)
    headFromTorso(hip, shoulder, 1f)
    joint(wrist); joint(shoulder); joint(hip)
}

internal fun RigCanvas.drawSuitcaseCarry(phase: Float) {
    val stride = sin(phase * 2f * PI.toFloat())
    val hip = Offset(cx, floorY - (shin + thigh - 0.02f * u) - 0.012f * u * abs(stride))
    val shoulder = Offset(cx, hip.y - torso)
    val lAnkle = Offset(cx - 0.065f * u, floorY - limbW * 0.4f - if (stride > 0) stride * 0.04f * u else 0f)
    val rAnkle = Offset(cx + 0.065f * u, floorY - limbW * 0.4f - if (stride < 0) -stride * 0.04f * u else 0f)
    val rHand = Offset(cx + 0.13f * u, hip.y + 0.03f * u)
    val lHand = Offset(cx - 0.14f * u, hip.y - 0.02f * u)

    // Level shoulders anti-lateral-flexion guide!
    guideLine(Offset(cx - 0.24f * u, shoulder.y), Offset(cx + 0.24f * u, shoulder.y))
    guideLine(Offset(cx, floorY), Offset(cx, shoulder.y - 0.14f * u))
    halo(rHand, 0.065f * u)

    foot(lAnkle, -1f, 0.06f * u); foot(rAnkle, 1f, 0.06f * u)
    limb(Offset(cx - 0.04f * u, hip.y), lAnkle); limb(Offset(cx + 0.04f * u, hip.y), rAnkle)
    torso(hip, shoulder)
    limb(Offset(cx - 0.07f * u, shoulder.y), lHand)
    limb(Offset(cx + 0.07f * u, shoulder.y), rHand)
    kettlebell(rHand)
    head(Offset(cx, shoulder.y - headR * 1.55f), 0f)
    joint(hip); joint(shoulder)
}
