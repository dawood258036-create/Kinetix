package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

// ---------- Core, Mat, Mobility & Cardio ----------

internal fun RigCanvas.drawPlank() {
    mat(w * 0.10f, w * 0.90f)
    val ankle = Offset(w * 0.19f, floorY - 0.04f * u)
    val elbow = Offset(w * 0.69f, floorY - 0.02f * u)
    val shoulder = Offset(elbow.x, elbow.y - upperArm * 0.96f)
    // Rigid straight spine from ankle through hip to shoulder — no bouncing!
    val hip = Offset(
        ankle.x + (shoulder.x - ankle.x) * 0.56f,
        ankle.y + (shoulder.y - ankle.y) * 0.56f
    )
    val hand = Offset(elbow.x + forearm * 0.95f, elbow.y)

    guideLine(ankle, Offset(shoulder.x + 0.14f * u, shoulder.y - 0.03f * u))
    halo(hip, (0.088f + 0.015f * t) * u)

    limb(ankle, Offset(ankle.x - 0.01f * u, floorY))
    limb(ankle, hip); torso(hip, shoulder)
    limb(shoulder, elbow); limb(elbow, hand)
    headFromTorso(hip, shoulder, 1f)
    joint(hip); joint(shoulder); joint(elbow)
}

internal fun RigCanvas.drawPallofPress() {
    val ankle = Offset(w * 0.42f, floorY - limbW * 0.4f)
    val hip = Offset(ankle.x, ankle.y - (shin + thigh - 0.02f * u))
    val shoulder = Offset(ankle.x, hip.y - torso)
    // Side-anchored pulley behind torso pulling sideways conceptually
    equipmentBox(Offset(w * 0.16f, h * 0.14f), Size(0.035f * u, floorY - h * 0.14f))
    val hand = Offset(shoulder.x + (0.09f + 0.22f * t) * u, shoulder.y + 0.13f * u)
    val elbow = solveIk(shoulder, hand, upperArm, forearm, bendSign = +1f)

    limb(Offset(w * 0.18f, hand.y), hand, p.equipment, 0.013f * u)
    guideLine(ankle, Offset(ankle.x, h * 0.10f))
    halo(Offset(shoulder.x + 0.02f * u, shoulder.y + torso * 0.52f), 0.085f * u)

    foot(ankle, 1f)
    limb(ankle, hip); torso(hip, shoulder)
    limb(shoulder, elbow); limb(elbow, hand)
    headFromTorso(hip, shoulder, 1f)
    joint(hip); joint(shoulder); joint(elbow)
}

internal fun RigCanvas.drawKneeRaise() {
    val padX = w * 0.36f
    // Captain's chair vertical pad & arm support
    equipmentBox(Offset(padX - 0.04f * u, h * 0.14f), Size(0.04f * u, floorY - h * 0.14f))
    val shoulder = Offset(padX + 0.04f * u, h * 0.28f)
    val hip = Offset(shoulder.x, shoulder.y + torso)
    val elbow = Offset(shoulder.x + 0.14f * u, shoulder.y + 0.14f * u)
    equipmentBox(Offset(padX, elbow.y + 0.01f * u), Size(0.18f * u, 0.03f * u))
    val thighAngle = (PI * 0.48f - PI * 0.48f * t).toFloat()
    val knee = pointAlong(hip, thighAngle, thigh)
    val shinAngle = (PI * 0.52f + 0.18f * t).toFloat()
    val ankle = pointAlong(knee, shinAngle, shin)

    guideLine(shoulder, Offset(hip.x, hip.y + 0.24f * u))
    halo(Offset(hip.x + 0.03f * u, hip.y - 0.04f * u), 0.085f * u)

    torso(hip, shoulder)
    limb(shoulder, elbow); limb(elbow, Offset(elbow.x + 0.06f * u, elbow.y - 0.04f * u))
    limb(hip, knee); limb(knee, ankle); foot(ankle, 1f)
    headFromTorso(hip, shoulder, 1f)
    joint(hip); joint(knee); joint(shoulder)
}

internal fun RigCanvas.drawCrunch() {
    mat(w * 0.12f, w * 0.88f)
    val hip = Offset(w * 0.44f, floorY - 0.04f * u)
    val foot = Offset(w * 0.78f, floorY - limbW * 0.4f)
    val knee = solveIk(hip, foot, thigh, shin, bendSign = -1f)
    val torsoAngle = (-PI + 0.08f + 0.44f * t).toFloat()
    val shoulder = pointAlong(hip, torsoAngle, torso)
    // Hands crossed lightly at chest (never pulling neck!)
    val hand = Offset(shoulder.x + 0.11f * u, shoulder.y + 0.04f * u)

    guideLine(Offset(w * 0.16f, floorY - 0.03f * u), hip)
    halo(Offset((hip.x + shoulder.x) / 2f, hip.y - 0.06f * u), 0.09f * u)

    // Strictly 2 legs tucked cleanly together — no floating extra limb!
    foot(foot, 1f)
    farLimb(hip, knee); farLimb(knee, foot)
    limb(hip, knee); limb(knee, foot)
    torso(hip, shoulder)
    limb(shoulder, hand)
    headFromTorso(hip, shoulder, 1f)
    joint(hip); joint(shoulder)
}

internal fun RigCanvas.drawGluteBridge() {
    mat(w * 0.12f, w * 0.88f)
    val shoulder = Offset(w * 0.25f, floorY - 0.04f * u)
    val ankle = Offset(w * 0.74f, floorY - limbW * 0.4f)
    val hip = Offset(
        shoulder.x + torso * (0.98f - 0.06f * t),
        shoulder.y - 0.17f * u * t
    )
    val knee = solveIk(hip, ankle, thigh, shin, bendSign = -1f)

    guideLine(shoulder, knee)
    halo(hip, 0.095f * u)

    foot(ankle, 1f)
    limb(hip, knee); limb(knee, ankle)
    torso(hip, shoulder)
    limb(shoulder, Offset(shoulder.x + 0.16f * u, floorY - 0.02f * u))
    head(Offset(shoulder.x - headR * 1.45f, floorY - headR * 1.05f), 0f)
    joint(hip); joint(knee); joint(shoulder)
}

internal fun RigCanvas.drawDeadBug() {
    mat(w * 0.12f, w * 0.88f)
    val shoulder = Offset(w * 0.30f, floorY - 0.04f * u)
    val hip = Offset(shoulder.x + torso, floorY - 0.04f * u)
    // Stationary 90/90 side (background)
    val fixedKnee = Offset(hip.x, hip.y - thigh)
    val fixedAnkle = Offset(fixedKnee.x + shin * 0.92f, fixedKnee.y)
    val fixedHand = Offset(shoulder.x, shoulder.y - (upperArm + forearm))
    // Moving opposite arm & leg extending close to floor while lower back stays glued flat
    val armAngle = (-PI / 2f - 1.38f * t).toFloat()
    val moveHand = pointAlong(shoulder, armAngle, upperArm + forearm * 0.96f)
    val moveKnee = pointAlong(hip, (-PI / 2f + 1.15f * t).toFloat(), thigh)
    val moveAnkle = pointAlong(moveKnee, (0.28f * t).toFloat(), shin)

    guideLine(shoulder, hip)
    halo(Offset((shoulder.x + hip.x) / 2f, hip.y - 0.03f * u), 0.09f * u)

    farLimb(shoulder, fixedHand)
    farLimb(hip, fixedKnee); farLimb(fixedKnee, fixedAnkle); foot(fixedAnkle, 0.8f, color = p.bodyBack)
    torso(hip, shoulder)
    limb(shoulder, moveHand)
    limb(hip, moveKnee); limb(moveKnee, moveAnkle); foot(moveAnkle, 0.9f)
    head(Offset(shoulder.x - headR * 1.45f, floorY - headR * 1.05f), 0f)
    joint(hip); joint(shoulder)
}

internal fun RigCanvas.drawBirdDog() {
    mat(w * 0.12f, w * 0.88f)
    val kneeSupport = Offset(w * 0.39f, floorY - 0.03f * u)
    val handSupport = Offset(kneeSupport.x + torso, floorY - 0.02f * u)
    val hip = Offset(kneeSupport.x, kneeSupport.y - thigh * 0.88f)
    val shoulder = Offset(handSupport.x, hip.y)
    // Opposite arm forward & opposite leg back, strictly parallel to floor
    val armAngle = (PI / 2f - PI / 2f * t).toFloat()
    val handReach = pointAlong(shoulder, armAngle, upperArm + forearm * 0.96f)
    val legAngle = (PI / 2f + PI / 2f * t).toFloat()
    val legReach = pointAlong(hip, legAngle, thigh + shin * 0.88f)

    guideLine(Offset(hip.x - 0.25f * u, hip.y), Offset(shoulder.x + 0.25f * u, shoulder.y))
    halo(hip, 0.085f * u)

    farLimb(hip, kneeSupport); farLimb(kneeSupport, Offset(kneeSupport.x - 0.14f * u, floorY - 0.02f * u))
    farLimb(shoulder, handSupport)
    torso(hip, shoulder)
    limb(hip, legReach)
    limb(shoulder, handReach)
    headFromTorso(hip, shoulder, 1f)
    joint(hip); joint(shoulder)
}

internal fun RigCanvas.drawPronePull() {
    mat(w * 0.10f, w * 0.90f)
    val hip = Offset(w * 0.44f, floorY - 0.04f * u)
    val ankle = Offset(hip.x - (thigh + shin) * 0.92f, floorY - 0.03f * u)
    val liftAngle = (-0.06f - 0.14f * t)
    val shoulder = pointAlong(hip, liftAngle, torso)
    // Arms reach forward (Y) and pull back into W squeezing shoulder blades
    val elbow = Offset(shoulder.x + (0.14f - 0.21f * t) * u, shoulder.y - (0.04f + 0.08f * t) * u)
    val hand = Offset(elbow.x + (0.15f - 0.05f * t) * u, elbow.y - (0.04f + 0.04f * t) * u)

    guideLine(ankle, Offset(shoulder.x + 0.1f * u, shoulder.y))
    halo(Offset(shoulder.x - 0.06f * u, shoulder.y), 0.085f * u)

    limb(ankle, hip); torso(hip, shoulder)
    limb(shoulder, elbow); limb(elbow, hand)
    headFromTorso(hip, shoulder, 1f)
    joint(shoulder); joint(elbow)
}

internal fun RigCanvas.drawLungeRotation() {
    mat(w * 0.12f, w * 0.88f)
    val frontAnkle = Offset(w * 0.62f, floorY - limbW * 0.4f)
    val backKnee = Offset(w * 0.30f, floorY - 0.02f * u)
    val hip = Offset(w * 0.43f, floorY - 0.21f * u)
    val frontKnee = solveIk(frontAnkle, hip, shin, thigh, bendSign = +1f)
    val shoulder = Offset(hip.x + torso * 0.72f, hip.y - torso * 0.56f)
    val plantedHand = Offset(frontAnkle.x - 0.05f * u, floorY - 0.02f * u)
    // Rotating arm opens smoothly upward toward ceiling
    val openAngle = (PI / 2f - PI * 0.98f * t).toFloat()
    val reachHand = pointAlong(shoulder, openAngle, upperArm + forearm * 0.94f)

    guideLine(shoulder, Offset(shoulder.x, h * 0.10f))
    halo(shoulder, 0.09f * u)

    farLimb(hip, backKnee); farLimb(backKnee, Offset(backKnee.x - 0.16f * u, floorY - 0.02f * u))
    foot(frontAnkle, 1f)
    limb(frontAnkle, frontKnee); limb(frontKnee, hip)
    torso(hip, shoulder)
    farLimb(shoulder, plantedHand)
    limb(shoulder, reachHand)
    headFromTorso(hip, shoulder, 1f)
    joint(hip); joint(shoulder); joint(frontKnee)
}

internal fun RigCanvas.drawCatCow() {
    mat(w * 0.12f, w * 0.88f)
    val knee = Offset(w * 0.35f, floorY - 0.02f * u)
    val hand = Offset(knee.x + torso, floorY - 0.02f * u)
    val hip = Offset(knee.x, knee.y - thigh * 0.92f)
    val shoulder = Offset(hand.x, hip.y)
    // Smooth Cow (+drop) -> Cat (-arch)
    val curve = (2f * t - 1f) * 0.085f * u
    val midSpine = Offset((hip.x + shoulder.x) / 2f, hip.y - curve)
    val headY = shoulder.y - 0.04f * u + (if (t > 0.5f) 0.04f * u * (t - 0.5f) * 2f else -0.02f * u * (1f - t * 2f))

    halo(midSpine, 0.095f * u, p.guideGood)
    limb(Offset(knee.x - 0.13f * u, floorY - 0.02f * u), knee)
    limb(knee, hip); limb(hand, shoulder)
    limb(hip, midSpine, p.body, bodyW)
    limb(midSpine, shoulder, p.body, bodyW)
    head(Offset(shoulder.x + headR * 1.45f, headY), 1f)
    joint(hip); joint(midSpine); joint(shoulder)
}

internal fun RigCanvas.drawSunFlow(phase: Float) {
    mat(w * 0.10f, w * 0.90f)
    // Smooth 4-stage transition: Overhead Reach -> Forward Fold -> Downward Dog -> Overhead Reach
    val sub = when {
        phase < 0.33f -> phase / 0.33f
        phase < 0.66f -> (phase - 0.33f) / 0.33f
        else -> (phase - 0.66f) / 0.34f
    }
    fun lerp(a: Float, b: Float, f: Float) = a + (b - a) * f
    fun lerpP(a: Offset, b: Offset, f: Float) = Offset(lerp(a.x, b.x, f), lerp(a.y, b.y, f))

    val sAnkle = Offset(w * 0.44f, floorY - limbW * 0.4f)
    val sHip = Offset(sAnkle.x, sAnkle.y - (shin + thigh - 0.02f * u))
    val sShoulder = Offset(sHip.x, sHip.y - torso)
    val sHand = Offset(sShoulder.x, sShoulder.y - (upperArm + forearm))

    val fHip = Offset(sAnkle.x - 0.05f * u, sAnkle.y - (shin + thigh - 0.08f * u))
    val fShoulder = Offset(fHip.x + 0.14f * u, fHip.y + 0.24f * u)
    val fHand = Offset(sAnkle.x + 0.08f * u, floorY - 0.04f * u)

    val dAnkle = Offset(w * 0.28f, floorY - limbW * 0.4f)
    val dHip = Offset(w * 0.48f, floorY - 0.44f * u)
    val dShoulder = Offset(w * 0.65f, floorY - 0.20f * u)
    val dHand = Offset(w * 0.72f, floorY - 0.02f * u)

    val (ankle, hip, shoulder, hand) = when {
        phase < 0.33f -> listOf(sAnkle, lerpP(sHip, fHip, sub), lerpP(sShoulder, fShoulder, sub), lerpP(sHand, fHand, sub))
        phase < 0.66f -> listOf(lerpP(sAnkle, dAnkle, sub), lerpP(fHip, dHip, sub), lerpP(fShoulder, dShoulder, sub), lerpP(fHand, dHand, sub))
        else -> listOf(lerpP(dAnkle, sAnkle, sub), lerpP(dHip, sHip, sub), lerpP(dShoulder, sShoulder, sub), lerpP(dHand, sHand, sub))
    }

    halo(hip, 0.085f * u, p.guideGood)
    foot(ankle, 1f)
    limb(ankle, hip); torso(hip, shoulder); limb(shoulder, hand)
    headFromTorso(hip, shoulder, 1f)
    joint(hip); joint(shoulder)
}

internal fun RigCanvas.drawMountainClimber(phase: Float) {
    mat(w * 0.10f, w * 0.90f)
    val hand = Offset(w * 0.69f, floorY - 0.02f * u)
    val shoulder = Offset(hand.x - 0.02f * u, hand.y - (upperArm + forearm) * 0.94f)
    val hip = Offset(w * 0.42f, shoulder.y + 0.03f * u)
    val backAnkle = Offset(w * 0.19f, floorY - 0.04f * u)
    val drive = (1f - cos(phase * 2f * PI.toFloat())) / 2f
    val frontKnee = Offset(hip.x + (0.03f + 0.17f * drive) * u, hip.y + (0.14f - 0.09f * drive) * u)
    val frontAnkle = Offset(frontKnee.x - 0.09f * u, floorY - 0.04f * u - 0.04f * u * drive)

    guideLine(backAnkle, Offset(shoulder.x + 0.10f * u, shoulder.y))
    halo(hip, 0.085f * u)

    farLimb(hip, backAnkle)
    limb(hip, frontKnee); limb(frontKnee, frontAnkle)
    torso(hip, shoulder)
    limb(shoulder, hand)
    headFromTorso(hip, shoulder, 1f)
    joint(hip); joint(shoulder); joint(frontKnee)
}

internal fun RigCanvas.drawJumpingJack() {
    val cx = w * 0.50f
    val hop = 0.045f * u * sin(t * PI.toFloat())
    val hip = Offset(cx, floorY - (shin + thigh - 0.02f * u) - hop)
    val shoulder = Offset(cx, hip.y - torso)
    val spread = (0.05f + 0.18f * t) * u
    val armAngle = (PI * 0.44f - PI * 0.85f * t).toFloat()
    val reach = upperArm + forearm * 0.92f

    halo(shoulder, 0.09f * u)
    val lAnkle = Offset(cx - spread, floorY - limbW * 0.4f - hop)
    val rAnkle = Offset(cx + spread, floorY - limbW * 0.4f - hop)
    foot(lAnkle, -1f, 0.06f * u); foot(rAnkle, 1f, 0.06f * u)
    limb(hip, lAnkle); limb(hip, rAnkle)
    torso(hip, shoulder)
    limb(Offset(cx - 0.04f * u, shoulder.y), Offset(cx - 0.04f * u - cos(armAngle) * reach, shoulder.y + sin(armAngle) * reach))
    limb(Offset(cx + 0.04f * u, shoulder.y), Offset(cx + 0.04f * u + cos(armAngle) * reach, shoulder.y + sin(armAngle) * reach))
    head(Offset(cx, shoulder.y - headR * 1.55f), 0f)
    joint(hip); joint(shoulder)
}
