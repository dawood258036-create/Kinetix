package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

// ---------- GYM LEGS (4) ----------

internal fun RigCanvas.drawBackSquat() {
    val ankle = Offset(cx + 0.02f * u, floorY - limbW * 0.4f)
    // Squat rack upright subtly behind lifter
    val rackX = cx - 0.28f * u
    equipmentBox(Offset(rackX, floorY - 0.88f * u), Size(0.032f * u, 0.88f * u))
    val hip = Offset(ankle.x - (0.04f + 0.20f * t) * u, ankle.y - (shin + thigh - 0.02f * u) + 0.23f * u * t)
    val knee = solveIk(ankle, hip, shin, thigh, bendSign = +1f)
    val shoulder = pointAlong(hip, (-PI / 2f + 0.08f + 0.44f * t).toFloat(), torso)
    // Bar rests solidly across upper back (slightly behind shoulder center)
    val barCenter = Offset(shoulder.x - 0.025f * u, shoulder.y + 0.015f * u)
    val (elbow, _) = solveIkPair(shoulder, barCenter, upperArm * 0.72f, forearm * 0.72f, bendSign = +1f)

    guideLine(Offset(ankle.x + 0.01f * u, floorY), Offset(ankle.x + 0.01f * u, floorY - 0.94f * u))
    guideLine(hip, shoulder)
    halo(Offset((hip.x + knee.x) * 0.5f, (hip.y + knee.y) * 0.5f), 0.088f * u)

    foot(ankle, 1f)
    limb(ankle, knee); limb(knee, hip)
    torso(hip, shoulder)
    limb(shoulder, elbow); limb(elbow, barCenter)
    barbellPlate(barCenter, 0.068f * u)
    headFromTorso(hip, shoulder, 1f)
    joint(hip); joint(knee); joint(shoulder)
}

internal fun RigCanvas.drawBulgarianSplitSquat() {
    val benchX = cx - 0.34f * u
    val benchY = floorY - 0.22f * u
    equipmentBox(Offset(benchX - 0.06f * u, benchY), Size(0.20f * u, 0.038f * u))
    limb(Offset(benchX + 0.04f * u, benchY + 0.03f * u), Offset(benchX + 0.04f * u, floorY), p.equipment, 0.030f * u)

    val frontAnkle = Offset(cx + 0.16f * u, floorY - limbW * 0.4f)
    val rearFoot = Offset(benchX + 0.08f * u, benchY - 0.01f * u)
    val hip = Offset(cx - 0.01f * u - 0.03f * u * t, floorY - (shin + thigh - 0.05f * u) + 0.17f * u * t)
    val (frontKnee, _) = solveIkPair(frontAnkle, hip, shin, thigh, bendSign = +1f)
    val (rearKnee, _) = solveIkPair(rearFoot, hip, shin, thigh, bendSign = +1f)
    val shoulder = pointAlong(hip, (-PI / 2f + 0.10f + 0.16f * t).toFloat(), torso)
    val hand = Offset(shoulder.x + 0.02f * u, shoulder.y + upperArm + forearm * 0.90f)

    guideLine(frontAnkle, Offset(frontAnkle.x, shoulder.y - 0.10f * u))
    halo(Offset((hip.x + frontKnee.x) * 0.5f, (hip.y + frontKnee.y) * 0.5f), 0.085f * u)

    farLimb(hip, rearKnee); farLimb(rearKnee, rearFoot)
    foot(frontAnkle, 1f)
    limb(frontAnkle, frontKnee); limb(frontKnee, hip)
    torso(hip, shoulder)
    limb(shoulder, hand); dumbbell(hand, 0.034f * u)
    headFromTorso(hip, shoulder, 1f)
    joint(hip); joint(frontKnee); joint(rearKnee); joint(shoulder)
}

internal fun RigCanvas.drawSeatedLegCurl() {
    val seatY = floorY - 0.28f * u
    val hip = Offset(cx - 0.12f * u, seatY - 0.02f * u)
    val shoulder = Offset(hip.x, hip.y - torso)
    // Seat, backrest, and lap hold-down pad
    equipmentBox(Offset(hip.x - 0.08f * u, shoulder.y - 0.05f * u), Size(0.036f * u, torso + 0.08f * u))
    equipmentBox(Offset(hip.x - 0.08f * u, seatY), Size(0.30f * u, 0.04f * u))
    limb(Offset(hip.x + 0.06f * u, seatY + 0.03f * u), Offset(hip.x + 0.06f * u, floorY), p.equipment, 0.030f * u)

    val knee = Offset(hip.x + thigh * 0.96f, hip.y)
    // Thigh hold-down pad
    equipmentBox(Offset(knee.x - 0.07f * u, knee.y - 0.055f * u), Size(0.075f * u, 0.034f * u))
    // Lower leg curls from nearly straight forward (t=0) down UNDER the seat (t=1)!
    val shinAngle = (0.14f + 1.62f * t)
    val ankle = pointAlong(knee, shinAngle, shin)
    // Pivot arm + ankle roller pad
    limb(knee, ankle, p.equipment, 0.018f * u)
    joint(ankle, 0.026f * u, p.equipment)

    guideLine(hip, knee)
    halo(Offset((knee.x + hip.x) * 0.55f, knee.y + 0.04f * u), 0.085f * u)

    torso(hip, shoulder)
    limb(hip, knee); limb(knee, ankle); foot(ankle, 1f, 0.065f * u)
    limb(shoulder, Offset(knee.x - 0.02f * u, hip.y - 0.05f * u))
    headFromTorso(hip, shoulder, 1f)
    joint(knee); joint(hip); joint(shoulder)
}

internal fun RigCanvas.drawCalfRaise(withRail: Boolean = true) {
    val stepY = floorY - 0.08f * u
    equipmentBox(Offset(cx - 0.16f * u, stepY), Size(0.24f * u, 0.08f * u))
    if (withRail) {
        val railX = cx + 0.24f * u
        equipmentBox(Offset(railX, floorY - 0.58f * u), Size(0.028f * u, 0.58f * u))
    }
    val ballFoot = Offset(cx + 0.04f * u, stepY)
    val lift = 0.075f * u * t
    val ankle = Offset(cx - 0.02f * u, stepY + 0.01f * u - lift)
    val knee = Offset(ankle.x, ankle.y - shin)
    val hip = Offset(ankle.x, knee.y - thigh)
    val shoulder = Offset(ankle.x, hip.y - torso)

    guideLine(Offset(ankle.x, stepY), Offset(ankle.x, shoulder.y - 0.12f * u))
    halo(Offset(ankle.x - 0.02f * u, ankle.y - shin * 0.55f), 0.082f * u)

    limb(ballFoot, ankle, p.body, limbW * 0.88f)
    limb(ankle, knee); limb(knee, hip)
    torso(hip, shoulder)
    if (withRail) {
        limb(shoulder, Offset(cx + 0.24f * u, hip.y - 0.06f * u))
        val hand = Offset(shoulder.x - 0.02f * u, hip.y + 0.04f * u)
        limb(shoulder, hand); dumbbell(hand, 0.032f * u)
    } else {
        limb(shoulder, Offset(cx + 0.24f * u, hip.y - 0.08f * u))
    }
    headFromTorso(hip, shoulder, 1f)
    joint(ankle); joint(hip); joint(shoulder)
}

// ---------- GYM ABS & CORE (4) ----------

internal fun RigCanvas.drawCableKneelingCrunch() {
    val z = withZoom(1.06f)
    z.mat(0.42f * z.u)
    // High pulley frame to the right
    val pulley = Offset(z.cx + 0.28f * z.u, z.floorY - 0.86f * z.u)
    z.equipmentBox(Offset(pulley.x + 0.02f * z.u, pulley.y - 0.03f * z.u), Size(0.034f * z.u, 0.89f * z.u))

    // Kneeling strictly with hips locked above knees!
    val knee = Offset(z.cx - 0.06f * z.u, z.floorY - 0.03f * z.u)
    val hip = Offset(knee.x, knee.y - z.thigh * 0.94f)
    // Spine flexes forward curling ribs toward pelvis
    val curlAngle = (-PI / 2f + 0.30f + 0.88f * t).toFloat()
    val shoulder = z.pointAlong(hip, curlAngle, z.torso)
    val midCtrl = Offset(
        (hip.x + shoulder.x) * 0.5f - 0.09f * z.u * t,
        (hip.y + shoulder.y) * 0.5f - 0.06f * z.u * t
    )
    // Hands locked right at temples gripping rope
    val hand = Offset(shoulder.x + 0.09f * z.u, shoulder.y + 0.02f * z.u)

    z.cableLine(pulley, hand)
    z.guideLine(knee, Offset(knee.x, hip.y - 0.14f * z.u))
    z.halo(Offset((hip.x + shoulder.x) * 0.5f, (hip.y + shoulder.y) * 0.5f + 0.03f * z.u), 0.085f * z.u)

    z.limb(Offset(knee.x - 0.22f * z.u, z.floorY - 0.025f * z.u), knee)
    z.limb(knee, hip)
    z.spineCurve(hip, midCtrl, shoulder)
    z.limb(shoulder, hand)
    z.headFromTorso(hip, shoulder, 1f)
    z.joint(hip); z.joint(knee); z.joint(shoulder)
}

internal fun RigCanvas.drawHangingKneeTuck() {
    // Overhead pull-up bar anchored cleanly above head
    val barY = floorY - 0.94f * u
    val barX = cx
    equipmentBox(Offset(barX - 0.16f * u, barY - 0.025f * u), Size(0.32f * u, 0.025f * u))
    val hand = Offset(barX, barY)
    val shoulder = Offset(barX, hand.y + (upperArm + forearm - 0.03f * u))
    val hip = Offset(shoulder.x - 0.02f * u * t, shoulder.y + torso)
    // Legs hang straight down (t=0) and curl smoothly UP with slight pelvic tuck (t=1)
    val thighAngle = (PI * 0.48f - PI * 0.56f * t).toFloat()
    val knee = pointAlong(hip, thighAngle, thigh)
    val shinAngle = (PI * 0.50f + 0.34f * t).toFloat()
    val ankle = pointAlong(knee, shinAngle, shin)

    guideLine(hand, Offset(hand.x, hip.y + 0.12f * u))
    halo(Offset(hip.x + 0.03f * u, hip.y - 0.03f * u), 0.085f * u)

    torso(hip, shoulder)
    limb(shoulder, hand)
    limb(hip, knee); limb(knee, ankle); foot(ankle, 1f, 0.068f * u)
    head(Offset(shoulder.x + 0.01f * u, shoulder.y - headR * 0.8f), 1f)
    joint(hip); joint(knee); joint(shoulder)
}

internal fun RigCanvas.drawAbWheelRollout() {
    val z = withZoom(1.06f)
    z.mat(0.50f * z.u)
    val wheelR = 0.044f * z.u
    val knee = Offset(z.cx - 0.26f * z.u, z.floorY - 0.03f * z.u)
    // Rigid hip extension pivoting over knees from vertical (t=0) out to braced diagonal (t=1)
    val thighAngle = (-PI / 2f + 0.72f * t).toFloat()
    val hip = z.pointAlong(knee, thighAngle, z.thigh * 0.94f)
    val torsoAngle = (-0.08f + 0.22f * t)
    val shoulder = z.pointAlong(hip, torsoAngle, z.torso)
    // Straight rigid arm reaches cleanly onto wheel rolling flat along floorY
    val armLen = (z.upperArm + z.forearm) * 0.95f
    val dy = (z.floorY - wheelR - shoulder.y).coerceIn(0f, armLen - 0.01f)
    val dx = kotlin.math.sqrt((armLen * armLen - dy * dy).coerceAtLeast(0f))
    val wheel = Offset(shoulder.x + dx, z.floorY - wheelR)

    z.guideLine(hip, shoulder)
    z.halo(Offset((hip.x + shoulder.x) * 0.5f, (hip.y + shoulder.y) * 0.5f + 0.04f * z.u), 0.085f * z.u)

    z.limb(Offset(knee.x - 0.20f * z.u, z.floorY - 0.025f * z.u), knee)
    z.limb(knee, hip)
    z.torso(hip, shoulder)
    z.limb(shoulder, wheel)
    z.abWheel(wheel, wheelR)
    z.headFromTorso(hip, shoulder, 1f)
    z.joint(hip); z.joint(shoulder)
}

internal fun RigCanvas.drawCableWoodchopper() {
    val ankleL = Offset(cx - 0.12f * u, floorY - limbW * 0.4f)
    val ankleR = Offset(cx + 0.12f * u, floorY - limbW * 0.4f)
    val hip = Offset(cx, floorY - (shin + thigh - 0.04f * u))
    val shoulder = Offset(cx, hip.y - torso)

    // HIGH cable tower on right
    val pulley = Offset(cx + 0.36f * u, floorY - 0.88f * u)
    equipmentBox(Offset(pulley.x, pulley.y - 0.03f * u), Size(0.035f * u, 0.91f * u))
    joint(pulley, 0.016f * u, p.equipment)

    // Hands sweep diagonally HIGH-RIGHT (t=0) across torso down to OUTSIDE LEFT KNEE (t=1)
    val hand = Offset(
        cx + (0.24f - 0.44f * t) * u,
        (shoulder.y - 0.06f * u) + 0.38f * u * t
    )
    val lShoulder = Offset(cx - 0.065f * u, shoulder.y)
    val rShoulder = Offset(cx + 0.065f * u, shoulder.y)
    val (lElbow, lHand) = solveIkPair(lShoulder, hand, upperArm, forearm, bendSign = -1f)
    val (rElbow, rHand) = solveIkPair(rShoulder, hand, upperArm, forearm, bendSign = +1f)

    cableLine(pulley, rHand)
    guideLine(Offset(cx + 0.24f * u, shoulder.y - 0.06f * u), Offset(cx - 0.20f * u, hip.y + 0.04f * u))
    halo(Offset(cx, shoulder.y + torso * 0.52f), 0.085f * u)

    foot(ankleL, -1f, 0.06f * u); foot(ankleR, 1f, 0.06f * u)
    limb(ankleL, hip); limb(ankleR, hip)
    torso(hip, shoulder)
    limb(lShoulder, lElbow); limb(lElbow, lHand)
    limb(rShoulder, rElbow); limb(rElbow, rHand)
    head(Offset(cx, shoulder.y - headR * 1.55f), -1f + 2f * (1f - t))
    joint(hip); joint(lShoulder); joint(rShoulder)
}

// ---------- GYM FULL BODY (4) ----------

internal fun RigCanvas.drawTrapBarDeadlift() {
    val ankle = Offset(cx, floorY - limbW * 0.4f)
    val hip = Offset(ankle.x - (0.03f + 0.22f * t) * u, ankle.y - (shin + thigh - 0.02f * u) + 0.14f * u * t)
    val knee = solveIk(ankle, hip, shin, thigh, bendSign = +1f)
    val shoulder = pointAlong(hip, (-PI / 2f + 0.05f + 0.85f * t).toFloat(), torso)
    // Neutral trap-bar / dumbbells stay strictly centered over midfoot & above floorY
    val plateR = 0.064f * u
    val rawHandY = (shoulder.y + upperArm + forearm - 0.02f * u).coerceAtMost(floorY - plateR)
    val hand = Offset(ankle.x + 0.01f * u, rawHandY)

    guideLine(Offset(ankle.x, floorY), Offset(ankle.x, shoulder.y - 0.10f * u))
    guideLine(hip, shoulder)
    halo(hip, 0.088f * u)

    foot(ankle, 1f)
    limb(ankle, knee); limb(knee, hip)
    torso(hip, shoulder)
    limb(shoulder, hand)
    barbellPlate(hand, plateR)
    headFromTorso(hip, shoulder, 1f)
    joint(hip); joint(knee); joint(shoulder)
}

internal fun RigCanvas.drawDbThruster(phase: Float) {
    // 0->0.38 squat down, 0.38->0.70 drive up + overhead press, 0.70->1.0 lower DBs to rack
    val squatAmt = when {
        phase < 0.38f -> (1f - cos(phase / 0.38f * PI.toFloat())) / 2f
        phase < 0.62f -> 1f - (1f - cos((phase - 0.38f) / 0.24f * PI.toFloat())) / 2f
        else -> 0f
    }
    val pressAmt = when {
        phase < 0.48f -> 0f
        phase < 0.74f -> (1f - cos((phase - 0.48f) / 0.26f * PI.toFloat())) / 2f
        else -> 1f - (1f - cos((phase - 0.74f) / 0.26f * PI.toFloat())) / 2f
    }

    val ankle = Offset(cx, floorY - limbW * 0.4f)
    val hip = Offset(ankle.x - (0.04f + 0.18f * squatAmt) * u, ankle.y - (shin + thigh - 0.02f * u) + 0.22f * u * squatAmt)
    val knee = solveIk(ankle, hip, shin, thigh, bendSign = +1f)
    val shoulder = pointAlong(hip, (-PI / 2f + 0.08f + 0.34f * squatAmt).toFloat(), torso)
    val rackHand = Offset(shoulder.x + 0.06f * u, shoulder.y - 0.03f * u)
    val topHand = Offset(shoulder.x, shoulder.y - (upperArm + forearm - 0.02f * u))
    val rawHand = Offset(
        rackHand.x + (topHand.x - rackHand.x) * pressAmt,
        rackHand.y + (topHand.y - rackHand.y) * pressAmt
    )
    val (elbow, hand) = solveIkPair(shoulder, rawHand, upperArm, forearm, bendSign = +1f)

    guideLine(Offset(ankle.x, floorY), Offset(ankle.x, floorY - 0.96f * u))
    halo(if (pressAmt > 0.3f) shoulder else hip, 0.085f * u)

    foot(ankle, 1f)
    limb(ankle, knee); limb(knee, hip)
    torso(hip, shoulder)
    limb(shoulder, elbow); limb(elbow, hand)
    dumbbell(hand, 0.036f * u)
    headFromTorso(hip, shoulder, 1f)
    joint(hip); joint(knee); joint(shoulder)
}

internal fun RigCanvas.drawKbCleanPress(phase: Float) {
    // 0->0.35 hinge down & grab, 0.35->0.60 clean to rack, 0.60->0.82 press overhead, 0.82->1.0 lower
    val hingeAmt = when {
        phase < 0.25f -> (1f - cos(phase / 0.25f * PI.toFloat())) / 2f
        phase < 0.50f -> 1f - (1f - cos((phase - 0.25f) / 0.25f * PI.toFloat())) / 2f
        else -> 0f
    }
    val pressAmt = when {
        phase < 0.52f -> 0f
        phase < 0.78f -> (1f - cos((phase - 0.52f) / 0.26f * PI.toFloat())) / 2f
        else -> 1f - (1f - cos((phase - 0.78f) / 0.22f * PI.toFloat())) / 2f
    }

    val ankle = Offset(cx, floorY - limbW * 0.4f)
    val hip = Offset(ankle.x - (0.02f + 0.18f * hingeAmt) * u, ankle.y - (shin + thigh - 0.02f * u) + 0.10f * u * hingeAmt)
    val knee = solveIk(ankle, hip, shin, thigh, bendSign = +1f)
    val shoulder = pointAlong(hip, (-PI / 2f + 0.04f + 0.82f * hingeAmt).toFloat(), torso)
    val hangHand = Offset(ankle.x + 0.02f * u, (shoulder.y + upperArm + forearm - 0.03f * u).coerceAtMost(floorY - 0.06f * u))
    val rackHand = Offset(shoulder.x + 0.06f * u, shoulder.y + 0.02f * u)
    val topHand = Offset(shoulder.x, shoulder.y - (upperArm + forearm - 0.02f * u))

    val rawHand = when {
        phase < 0.25f -> hangHand
        phase < 0.50f -> {
            val f = (phase - 0.25f) / 0.25f
            Offset(hangHand.x + (rackHand.x - hangHand.x) * f, hangHand.y + (rackHand.y - hangHand.y) * f)
        }
        else -> Offset(rackHand.x + (topHand.x - rackHand.x) * pressAmt, rackHand.y + (topHand.y - rackHand.y) * pressAmt)
    }
    val (elbow, hand) = solveIkPair(shoulder, rawHand, upperArm, forearm, bendSign = +1f)

    guideLine(Offset(ankle.x, floorY), Offset(ankle.x, floorY - 0.96f * u))
    halo(if (pressAmt > 0.3f) shoulder else hip, 0.085f * u)

    foot(ankle, 1f)
    limb(ankle, knee); limb(knee, hip)
    torso(hip, shoulder)
    limb(shoulder, elbow); limb(elbow, hand)
    kettlebell(hand)
    headFromTorso(hip, shoulder, 1f)
    joint(hip); joint(knee); joint(shoulder)
}

internal fun RigCanvas.drawLoadedMarch(phase: Float) {
    val drive = sin(phase * 2f * PI.toFloat())
    val lLift = drive.coerceAtLeast(0f)
    val rLift = (-drive).coerceAtLeast(0f)
    val hip = Offset(cx, floorY - (shin + thigh - 0.02f * u))
    val shoulder = Offset(hip.x, hip.y - torso)

    fun drawLeg(lift: Float, isFar: Boolean) {
        val color = if (isFar) p.bodyBack else p.body
        val thighAngle = (PI / 2f - 1.52f * lift).toFloat()
        val knee = pointAlong(hip, thighAngle, thigh)
        val shinAngle = (PI / 2f + 0.14f * lift).toFloat()
        val ankle = if (lift > 0.05f) pointAlong(knee, shinAngle, shin) else Offset(hip.x, floorY - limbW * 0.4f)
        limb(hip, knee, color); limb(knee, ankle, color); foot(ankle, 1f, color = color)
    }

    guideLine(Offset(cx, floorY), Offset(cx, shoulder.y - 0.12f * u))
    halo(hip, 0.082f * u)

    drawLeg(rLift, isFar = true)
    drawLeg(lLift, isFar = false)
    torso(hip, shoulder)
    val hand = Offset(shoulder.x + 0.01f * u, hip.y + 0.03f * u)
    limb(shoulder, hand); dumbbell(hand, 0.038f * u)
    headFromTorso(hip, shoulder, 1f)
    joint(hip); joint(shoulder)
}

// ---------- SHARED ARCHETYPE FALLBACKS (Custom Admin Exercises) ----------

internal fun RigCanvas.drawSquatFallback() {
    val ankle = Offset(cx + 0.02f * u, floorY - limbW * 0.4f)
    val hip = Offset(ankle.x - (0.04f + 0.20f * t) * u, ankle.y - (shin + thigh - 0.02f * u) + 0.23f * u * t)
    val knee = solveIk(ankle, hip, shin, thigh, bendSign = +1f)
    val shoulder = pointAlong(hip, (-PI / 2f + 0.08f + 0.42f * t).toFloat(), torso)
    val rawHand = Offset(shoulder.x + (0.06f + 0.20f * t) * u, shoulder.y + (0.20f - 0.18f * t) * u)
    val (elbow, hand) = solveIkPair(shoulder, rawHand, upperArm, forearm, bendSign = -1f)

    guideLine(Offset(ankle.x + 0.02f * u, floorY), Offset(ankle.x + 0.02f * u, shoulder.y - 0.12f * u))
    guideLine(hip, shoulder)
    halo(Offset((hip.x + knee.x) * 0.5f, (hip.y + knee.y) * 0.5f), 0.088f * u)
    foot(ankle, 1f); limb(ankle, knee); limb(knee, hip); torso(hip, shoulder)
    limb(shoulder, elbow); limb(elbow, hand); headFromTorso(hip, shoulder, 1f)
    joint(hip); joint(knee); joint(shoulder)
}

internal fun RigCanvas.drawLegPressFallback() {
    val seatHip = Offset(cx - 0.14f * u, floorY - 0.20f * u)
    val shoulder = pointAlong(seatHip, (-PI * 0.72f).toFloat(), torso)
    // Backrest + seat + floor support legs
    limb(Offset(seatHip.x - 0.04f * u, seatHip.y + 0.03f * u), Offset(shoulder.x - 0.04f * u, shoulder.y + 0.03f * u), p.equipment, 0.038f * u)
    limb(Offset(seatHip.x - 0.12f * u, seatHip.y + 0.04f * u), Offset(seatHip.x - 0.12f * u, floorY), p.equipment, 0.030f * u)
    limb(Offset(seatHip.x + 0.02f * u, seatHip.y + 0.04f * u), Offset(seatHip.x + 0.02f * u, floorY), p.equipment, 0.030f * u)

    val sledDist = (0.29f + 0.18f * t) * u
    val rawAnkle = Offset(seatHip.x + cos(-0.62f) * sledDist, seatHip.y + sin(-0.62f) * sledDist)
    val (knee, ankle) = solveIkPair(seatHip, rawAnkle, thigh, shin, bendSign = -1f)
    guideLine(Offset(seatHip.x + 0.18f * u, seatHip.y - 0.13f * u), Offset(seatHip.x + 0.44f * u, seatHip.y - 0.31f * u), color = p.equipment)
    limb(Offset(ankle.x - 0.05f * u, ankle.y - 0.08f * u), Offset(ankle.x + 0.06f * u, ankle.y + 0.08f * u), p.equipment, 0.042f * u)
    halo(Offset((seatHip.x + knee.x) * 0.5f, (seatHip.y + knee.y) * 0.5f), 0.088f * u)
    torso(seatHip, shoulder); limb(seatHip, knee); limb(knee, ankle)
    headFromTorso(seatHip, shoulder, 1f); joint(seatHip); joint(knee); joint(ankle)
}

internal fun RigCanvas.drawWallSitFallback() {
    val wallX = cx - 0.14f * u
    equipmentBox(Offset(wallX - 0.05f * u, floorY - 0.88f * u), Size(0.05f * u, 0.88f * u))
    val breath = 0.008f * u * t
    val hip = Offset(wallX + 0.03f * u, floorY - shin - 0.01f * u)
    val shoulder = Offset(hip.x, hip.y - torso + breath)
    val ankle = Offset(hip.x + thigh + 0.02f * u, floorY - limbW * 0.4f)
    val knee = Offset(ankle.x - 0.01f * u, hip.y)
    guideLine(ankle, Offset(ankle.x, hip.y - 0.04f * u)); guideLine(hip, shoulder)
    halo(Offset((hip.x + knee.x) * 0.5f, hip.y), 0.092f * u)
    foot(ankle, 1f); limb(ankle, knee); limb(knee, hip); torso(hip, shoulder)
    val (elbow, hand) = solveIkPair(shoulder, Offset(shoulder.x + 0.16f * u, shoulder.y + 0.12f * u), upperArm, forearm, bendSign = -1f)
    limb(shoulder, elbow); limb(elbow, hand); headFromTorso(hip, shoulder, 1f)
    joint(hip); joint(knee); joint(ankle); joint(shoulder)
}

internal fun RigCanvas.drawFacePullFallback() {
    val ankle = Offset(cx - 0.14f * u, floorY - limbW * 0.4f)
    val hip = Offset(ankle.x, ankle.y - (shin + thigh - 0.02f * u))
    val shoulder = Offset(ankle.x, hip.y - torso)
    val pulley = Offset(cx + 0.30f * u, shoulder.y - 0.06f * u)
    equipmentBox(Offset(pulley.x, floorY - 0.88f * u), Size(0.034f * u, 0.88f * u))
    val rawHand = Offset(shoulder.x + (0.30f - 0.20f * t) * u, shoulder.y - 0.06f * u)
    val (elbow, hand) = solveIkPair(shoulder, rawHand, upperArm, forearm, bendSign = +1f)
    cableLine(pulley, hand); halo(shoulder, 0.085f * u)
    foot(ankle, 1f); limb(ankle, hip); torso(hip, shoulder)
    limb(shoulder, elbow); limb(elbow, hand); headFromTorso(hip, shoulder, 1f)
    joint(shoulder); joint(elbow); joint(hip)
}
