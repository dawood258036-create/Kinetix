package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// ---------- HOME CHEST, UPPER & SHOULDERS ----------

internal fun RigCanvas.drawPushUp(isDiamond: Boolean = false) {
    val z = withZoom(1.10f)
    z.mat(0.52f * z.u)
    val ankle = Offset(z.cx - 0.36f * z.u, z.floorY - 0.03f * z.u)
    val bodyLen = z.shin + z.thigh + z.torso
    val startAngle = -0.35f
    val endAngle = -0.10f
    val angle = startAngle + (endAngle - startAngle) * t
    val hip = z.pointAlong(ankle, angle, z.shin + z.thigh)
    val shoulder = z.pointAlong(ankle, angle, bodyLen)
    // Hand locked directly underneath top-position shoulder so arms NEVER stretch!
    val hand = Offset(ankle.x + cos(startAngle) * bodyLen, z.floorY - 0.02f * z.u)
    val (elbow, clampedHand) = z.solveIkPair(shoulder, hand, z.upperArm, z.forearm, bendSign = +1f)

    z.guideLine(ankle, Offset(shoulder.x + 0.12f * z.u, shoulder.y + sin(angle) * 0.12f * z.u))
    if (isDiamond) {
        z.halo(Offset(shoulder.x - 0.02f * z.u, shoulder.y + z.upperArm * 0.55f), 0.080f * z.u)
        z.joint(clampedHand, 0.020f * z.u, z.p.accent)
    } else {
        z.halo(shoulder, 0.082f * z.u)
        z.halo(elbow, 0.052f * z.u)
    }

    z.limb(ankle, Offset(ankle.x - 0.01f * z.u, z.floorY))
    z.limb(ankle, hip); z.torso(hip, shoulder)
    z.limb(shoulder, elbow); z.limb(elbow, clampedHand)
    z.headFromTorso(hip, shoulder, 1f)
    z.joint(hip); z.joint(shoulder); z.joint(elbow)
}

internal fun RigCanvas.drawPikePushUp() {
    val z = withZoom(1.06f)
    z.mat(0.48f * z.u)
    val ankle = Offset(z.cx - 0.28f * z.u, z.floorY - 0.03f * z.u)
    val hand = Offset(z.cx + 0.24f * z.u, z.floorY - 0.02f * z.u)
    // Inverted V hips stay HIGH in the air while head dips slightly ahead of hands
    val hip = Offset(z.cx - 0.08f * z.u, z.floorY - 0.50f * z.u)
    val shoulderBase = z.pointAlong(hip, 0.78f, z.torso)
    val shoulder = Offset(shoulderBase.x + 0.04f * z.u * t, shoulderBase.y + 0.09f * z.u * t)
    val (elbow, clampedHand) = z.solveIkPair(shoulder, hand, z.upperArm, z.forearm, bendSign = +1f)

    z.guideLine(hip, shoulder)
    z.halo(shoulder, 0.086f * z.u)

    z.foot(ankle, 1f, 0.06f * z.u)
    z.limb(ankle, hip); z.torso(hip, shoulder)
    z.limb(shoulder, elbow); z.limb(elbow, clampedHand)
    z.headFromTorso(hip, shoulder, 1f)
    z.joint(hip); z.joint(shoulder); z.joint(elbow)
}

// ---------- HOME BACK & POSTURE ----------

internal fun RigCanvas.drawTowelDoorRow() {
    // Sturdy vertical doorframe on the right + anchor handle
    val doorX = cx + 0.30f * u
    val anchorY = floorY - 0.44f * u
    equipmentBox(Offset(doorX, floorY - 0.90f * u), Size(0.042f * u, 0.90f * u))
    joint(Offset(doorX, anchorY), 0.020f * u, p.equipment)

    // Feet anchored close to door, straight rigid board leaning back (-0.65 rad -> -0.32 rad)
    val ankle = Offset(doorX - 0.08f * u, floorY - limbW * 0.4f)
    val bodyLen = shin + thigh + torso
    val angle = (-PI / 2f - 0.56f + 0.30f * t).toFloat()
    val hip = pointAlong(ankle, angle, shin + thigh)
    val shoulder = pointAlong(ankle, angle, bodyLen)
    val towelEnd = Offset(doorX - 0.14f * u, anchorY)
    val (elbow, hand) = solveIkPair(shoulder, towelEnd, upperArm, forearm, bendSign = +1f)

    // Towel strap
    towelRoll(Offset(doorX, anchorY), hand)
    guideLine(ankle, shoulder)
    halo(Offset(shoulder.x - 0.02f * u, shoulder.y + 0.04f * u), 0.085f * u)

    foot(ankle, 1f)
    limb(ankle, hip); torso(hip, shoulder)
    limb(shoulder, elbow); limb(elbow, hand)
    headFromTorso(hip, shoulder, 1f)
    joint(hip); joint(shoulder); joint(elbow)
}

internal fun RigCanvas.drawProneSwimmer() {
    val z = withZoom(1.08f)
    z.mat(0.50f * z.u)
    val hip = Offset(z.cx - 0.06f * z.u, z.floorY - 0.035f * z.u)
    val ankle = Offset(hip.x - (z.thigh + z.shin) * 0.88f, z.floorY - 0.03f * z.u)
    val liftAngle = -0.08f - 0.06f * t
    val shoulder = z.pointAlong(hip, liftAngle, z.torso)
    // Arms sweep cleanly from overhead forward reach (t=0) around toward lower back (t=1)
    val armAngle = (-0.18f - 2.65f * t)
    val hand = z.pointAlong(shoulder, armAngle, (z.upperArm + z.forearm) * 0.82f)
    val (elbow, clampedHand) = z.solveIkPair(shoulder, hand, z.upperArm, z.forearm, bendSign = +1f)

    z.guideLine(ankle, Offset(shoulder.x + 0.14f * z.u, shoulder.y))
    z.halo(Offset(shoulder.x - 0.04f * z.u, shoulder.y - 0.02f * z.u), 0.082f * z.u)

    z.limb(ankle, hip); z.torso(hip, shoulder)
    z.limb(shoulder, elbow); z.limb(elbow, clampedHand)
    z.headFromTorso(hip, shoulder, 1f)
    z.joint(shoulder); z.joint(elbow)
}

internal fun RigCanvas.drawWallAngel() {
    // Wall surface behind torso (front view)
    equipmentBox(
        Offset(cx - 0.34f * u, floorY - 0.90f * u),
        Size(0.68f * u, 0.90f * u),
        p.joint.copy(alpha = 0.09f)
    )
    val ankleL = Offset(cx - 0.08f * u, floorY - limbW * 0.4f)
    val ankleR = Offset(cx + 0.08f * u, floorY - limbW * 0.4f)
    val hip = Offset(cx, floorY - (shin + thigh - 0.04f * u))
    val shoulder = Offset(cx, hip.y - torso)
    // Goalpost arms glide smoothly from W low (t=0) to Y high (t=1)
    val lShoulder = Offset(cx - 0.07f * u, shoulder.y)
    val rShoulder = Offset(cx + 0.07f * u, shoulder.y)
    val lElbow = pointAlong(lShoulder, (PI - 0.18f + 0.72f * t).toFloat(), upperArm)
    val rElbow = pointAlong(rShoulder, (0.18f - 0.72f * t), upperArm)
    val lHand = Offset(lElbow.x - 0.02f * u * (1f - t), lElbow.y - forearm)
    val rHand = Offset(rElbow.x + 0.02f * u * (1f - t), rElbow.y - forearm)

    guideLine(Offset(cx, floorY), Offset(cx, shoulder.y - 0.24f * u))
    halo(lShoulder, 0.068f * u); halo(rShoulder, 0.068f * u)

    foot(ankleL, -1f, 0.06f * u); foot(ankleR, 1f, 0.06f * u)
    limb(ankleL, hip); limb(ankleR, hip)
    torso(hip, shoulder)
    limb(lShoulder, lElbow); limb(lElbow, lHand)
    limb(rShoulder, rElbow); limb(rElbow, rHand)
    head(Offset(cx, shoulder.y - headR * 1.55f), 0f)
    joint(lShoulder); joint(rShoulder); joint(lElbow); joint(rElbow)
}

// ---------- HOME ARMS & FOREARMS ----------

internal fun RigCanvas.drawBackpackCurl() {
    val ankle = Offset(cx - 0.04f * u, floorY - limbW * 0.4f)
    val hip = Offset(ankle.x, ankle.y - (shin + thigh - 0.02f * u))
    val shoulder = Offset(ankle.x, hip.y - torso)
    val elbow = Offset(shoulder.x + 0.015f * u, shoulder.y + upperArm)
    val angle = (PI * 0.48f - PI * 0.88f * t).toFloat()
    val hand = pointAlong(elbow, angle, forearm)

    guideLine(ankle, Offset(ankle.x, shoulder.y - 0.12f * u))
    halo(Offset(shoulder.x + 0.02f * u, shoulder.y + upperArm * 0.58f), 0.075f * u)

    foot(ankle, 1f)
    limb(ankle, hip); torso(hip, shoulder)
    limb(shoulder, elbow); limb(elbow, hand)
    // Backpack hanging beneath hand grip
    with(scope) {
        drawRoundRect(
            color = p.equipment,
            topLeft = Offset(hand.x - 0.045f * u, hand.y + 0.015f * u),
            size = Size(0.090f * u, 0.115f * u),
            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
        )
        drawLine(p.joint, Offset(hand.x - 0.02f * u, hand.y + 0.015f * u), hand, 2.dp.toPx())
        drawLine(p.joint, Offset(hand.x + 0.02f * u, hand.y + 0.015f * u), hand, 2.dp.toPx())
    }
    headFromTorso(hip, shoulder, 1f)
    joint(shoulder); joint(elbow); joint(hip)
}

internal fun RigCanvas.drawTowelGripSqueeze() {
    val ankleL = Offset(cx - 0.08f * u, floorY - limbW * 0.4f)
    val ankleR = Offset(cx + 0.08f * u, floorY - limbW * 0.4f)
    val hip = Offset(cx, ankleL.y - (shin + thigh - 0.02f * u))
    val shoulder = Offset(cx, hip.y - torso)
    // Hands holding horizontal rolled towel at chest height, counter-twisting softly
    val twist = 0.022f * u * sin(t * PI.toFloat())
    val lHand = Offset(cx - 0.12f * u, shoulder.y + 0.16f * u - twist)
    val rHand = Offset(cx + 0.12f * u, shoulder.y + 0.16f * u + twist)
    val (lElbow, _) = solveIkPair(Offset(cx - 0.07f * u, shoulder.y), lHand, upperArm, forearm, bendSign = -1f)
    val (rElbow, _) = solveIkPair(Offset(cx + 0.07f * u, shoulder.y), rHand, upperArm, forearm, bendSign = +1f)

    guideLine(Offset(cx, floorY), Offset(cx, shoulder.y - 0.12f * u))
    halo(lHand, 0.062f * u); halo(rHand, 0.062f * u)

    foot(ankleL, -1f, 0.06f * u); foot(ankleR, 1f, 0.06f * u)
    limb(ankleL, hip); limb(ankleR, hip)
    torso(hip, shoulder)
    limb(Offset(cx - 0.07f * u, shoulder.y), lElbow); limb(lElbow, lHand)
    limb(Offset(cx + 0.07f * u, shoulder.y), rElbow); limb(rElbow, rHand)
    towelRoll(lHand, rHand)
    head(Offset(cx, shoulder.y - headR * 1.55f), 0f)
    joint(lHand); joint(rHand); joint(shoulder)
}

// ---------- HOME LOWER BODY & LEGS ----------

internal fun RigCanvas.drawSplitSquat() {
    val frontAnkle = Offset(cx + 0.18f * u, floorY - limbW * 0.4f)
    val backAnkle = Offset(cx - 0.20f * u, floorY - limbW * 0.4f - 0.03f * u * t)
    val hip = Offset(cx - 0.01f * u, floorY - (shin + thigh - 0.05f * u) + 0.17f * u * t)
    val frontKnee = solveIk(frontAnkle, hip, shin, thigh, bendSign = +1f)
    val backKnee = solveIk(backAnkle, hip, shin, thigh, bendSign = +1f)
    val shoulder = Offset(hip.x + 0.02f * u, hip.y - torso)

    guideLine(frontAnkle, Offset(frontAnkle.x, shoulder.y - 0.10f * u))
    halo(Offset((hip.x + frontKnee.x) * 0.5f, (hip.y + frontKnee.y) * 0.5f), 0.088f * u)

    farLimb(backAnkle, backKnee); farLimb(backKnee, hip)
    foot(backAnkle, 0.85f, color = p.bodyBack)
    foot(frontAnkle, 1f)
    limb(frontAnkle, frontKnee); limb(frontKnee, hip)
    torso(hip, shoulder)
    limb(shoulder, Offset(hip.x + 0.06f * u, shoulder.y + 0.14f * u))
    limb(Offset(hip.x + 0.06f * u, shoulder.y + 0.14f * u), hip)
    headFromTorso(hip, shoulder, 1f)
    joint(hip); joint(frontKnee); joint(backKnee); joint(shoulder)
}

internal fun RigCanvas.drawSingleLegBridge() {
    val z = withZoom(1.10f)
    z.mat(0.50f * z.u)
    val shoulder = Offset(z.cx - 0.28f * z.u, z.floorY - 0.035f * z.u)
    val ankle = Offset(z.cx + 0.24f * z.u, z.floorY - z.limbW * 0.4f)
    val hip = Offset(
        shoulder.x + z.torso * (0.98f - 0.05f * t),
        shoulder.y - 0.165f * z.u * t
    )
    val (knee, clampedAnkle) = z.solveIkPair(hip, ankle, z.thigh, z.shin, bendSign = -1f)
    // Opposite leg elevated cleanly toward ceiling!
    val liftKnee = z.pointAlong(hip, (-PI / 2f + 0.22f).toFloat(), z.thigh * 0.92f)
    val liftAnkle = z.pointAlong(liftKnee, (-PI / 2f + 0.10f).toFloat(), z.shin * 0.92f)

    z.guideLine(shoulder, knee)
    z.halo(hip, 0.090f * z.u)

    z.foot(clampedAnkle, 1f)
    z.limb(hip, knee); z.limb(knee, clampedAnkle)
    // Elevated working-balance leg
    z.farLimb(hip, liftKnee); z.farLimb(liftKnee, liftAnkle); z.foot(liftAnkle, 0.8f, color = z.p.bodyBack)
    z.torso(hip, shoulder)
    z.limb(shoulder, Offset(shoulder.x + 0.16f * z.u, z.floorY - 0.02f * z.u))
    z.head(Offset(shoulder.x - z.headR * 1.45f, z.floorY - z.headR * 1.02f), 0f)
    z.joint(hip); z.joint(knee); z.joint(shoulder)
}

internal fun RigCanvas.drawLateralLunge() {
    // FRONT VIEW wide stance — shifts smoothly sideways to the right!
    val lAnkle = Offset(cx - 0.22f * u, floorY - limbW * 0.4f)
    val rAnkle = Offset(cx + 0.22f * u, floorY - limbW * 0.4f)
    val hip = Offset(cx + 0.14f * u * t, floorY - (shin + thigh - 0.06f * u) + 0.17f * u * t)
    val shoulder = Offset(hip.x + 0.02f * u * t, hip.y - torso + 0.04f * u * t)
    val lKnee = Offset((lAnkle.x + hip.x) * 0.5f, (lAnkle.y + hip.y) * 0.5f)
    val (rKnee, _) = solveIkPair(rAnkle, hip, shin, thigh, bendSign = +1f)

    guideLine(rAnkle, Offset(rAnkle.x, shoulder.y - 0.08f * u))
    halo(Offset((hip.x + rKnee.x) * 0.5f, (hip.y + rKnee.y) * 0.5f), 0.088f * u)

    foot(lAnkle, -1f, 0.06f * u); foot(rAnkle, 1f, 0.06f * u)
    limb(lAnkle, lKnee); limb(lKnee, hip)
    limb(rAnkle, rKnee); limb(rKnee, hip)
    torso(hip, shoulder)
    // Hands clasped calmly in front of chest
    limb(Offset(shoulder.x - 0.05f * u, shoulder.y), Offset(shoulder.x, shoulder.y + 0.12f * u))
    limb(Offset(shoulder.x + 0.05f * u, shoulder.y), Offset(shoulder.x, shoulder.y + 0.12f * u))
    head(Offset(shoulder.x, shoulder.y - headR * 1.55f), 0f)
    joint(hip); joint(rKnee); joint(shoulder)
}

internal fun RigCanvas.drawSingleCalfStep() {
    val stepY = floorY - 0.08f * u
    equipmentBox(Offset(cx - 0.16f * u, stepY), Size(0.24f * u, 0.08f * u))
    val wallX = cx + 0.28f * u
    equipmentBox(Offset(wallX, floorY - 0.86f * u), Size(0.035f * u, 0.86f * u))

    val ballFoot = Offset(cx + 0.04f * u, stepY)
    val lift = 0.075f * u * t
    val ankle = Offset(cx - 0.02f * u, stepY + 0.01f * u - lift)
    val knee = Offset(ankle.x, ankle.y - shin)
    val hip = Offset(ankle.x, knee.y - thigh)
    val shoulder = Offset(ankle.x, hip.y - torso)
    // Free leg tucked slightly behind working leg
    val freeKnee = Offset(hip.x - 0.05f * u, hip.y + thigh * 0.85f)
    val freeAnkle = Offset(freeKnee.x - 0.13f * u, freeKnee.y + 0.06f * u)

    guideLine(Offset(ankle.x, stepY), Offset(ankle.x, shoulder.y - 0.10f * u))
    halo(Offset(ankle.x - 0.02f * u, ankle.y - shin * 0.55f), 0.082f * u)

    farLimb(hip, freeKnee); farLimb(freeKnee, freeAnkle)
    limb(ballFoot, ankle, p.body, limbW * 0.88f)
    limb(ankle, knee); limb(knee, hip)
    torso(hip, shoulder)
    limb(shoulder, Offset(wallX, shoulder.y + 0.08f * u))
    headFromTorso(hip, shoulder, 1f)
    joint(ankle); joint(hip); joint(shoulder)
}

// ---------- HOME ABS & CORE ----------

internal fun RigCanvas.drawSidePlank() {
    val z = withZoom(1.10f)
    z.mat(0.50f * z.u)
    val ankle = Offset(z.cx - 0.34f * z.u, z.floorY - 0.03f * z.u)
    val elbow = Offset(z.cx + 0.28f * z.u, z.floorY - 0.02f * z.u)
    val shoulder = Offset(elbow.x, elbow.y - z.upperArm * 0.96f)
    val hip = Offset(
        ankle.x + (shoulder.x - ankle.x) * 0.56f,
        ankle.y + (shoulder.y - ankle.y) * 0.56f
    )
    // Forearm forward on mat
    z.guideLine(ankle, Offset(shoulder.x + 0.10f * z.u, shoulder.y - 0.02f * z.u))
    z.halo(hip, (0.085f + 0.015f * t) * z.u)

    z.limb(ankle, hip); z.torso(hip, shoulder)
    z.limb(shoulder, elbow); z.limb(elbow, Offset(elbow.x + z.forearm * 0.72f, elbow.y))
    // Top arm reaching straight skyward cleanly distinguishing Side Plank!
    z.limb(shoulder, Offset(shoulder.x, shoulder.y - (z.upperArm + z.forearm * 0.65f)))
    z.head(Offset(shoulder.x + z.headR * 1.40f, shoulder.y - 0.02f * z.u), 0f)
    z.joint(hip); z.joint(shoulder); z.joint(elbow)
}

internal fun RigCanvas.drawHollowTuckHold() {
    val z = withZoom(1.10f)
    z.mat(0.50f * z.u)
    val breath = 0.008f * z.u * t
    val hip = Offset(z.cx - 0.02f * z.u, z.floorY - 0.035f * z.u)
    // Gently lifted upper back / shoulders, lower back glued flat
    val shoulder = z.pointAlong(hip, (-PI + 0.34f).toFloat(), z.torso)
    val knee = Offset(hip.x + 0.03f * z.u, hip.y - z.thigh * 0.92f)
    val ankle = Offset(knee.x + z.shin * 0.90f, knee.y + 0.02f * z.u + breath)
    val hand = Offset(shoulder.x + 0.28f * z.u, shoulder.y + 0.04f * z.u + breath)

    z.guideLine(Offset(hip.x - 0.16f * z.u, z.floorY - 0.02f * z.u), Offset(hip.x + 0.18f * z.u, z.floorY - 0.02f * z.u))
    z.halo(Offset((hip.x + shoulder.x) * 0.5f, hip.y - 0.05f * z.u), 0.088f * z.u)

    z.limb(hip, knee); z.limb(knee, ankle); z.foot(ankle, 1f, 0.065f * z.u)
    z.torso(hip, shoulder)
    z.limb(shoulder, hand)
    z.headFromTorso(hip, shoulder, 1f)
    z.joint(hip); z.joint(shoulder)
}

internal fun RigCanvas.drawSlowBicycle(phase: Float) {
    val z = withZoom(1.10f)
    z.mat(0.52f * z.u)
    val cycle = sin(phase * 2f * PI.toFloat())
    val lDrive = (cycle + 1f) * 0.5f // 1 = knee tucked, 0 = leg straight
    val rDrive = 1f - lDrive

    val hip = Offset(z.cx - 0.02f * z.u, z.floorY - 0.035f * z.u)
    val shoulder = z.pointAlong(hip, (-PI + 0.42f + 0.10f * kotlin.math.abs(cycle)).toFloat(), z.torso)
    // Hands lightly behind head, elbows wide
    val elbow = Offset(shoulder.x + 0.08f * z.u, shoulder.y - 0.05f * z.u)

    fun drawCycleLeg(drive: Float, isFar: Boolean) {
        val color = if (isFar) z.p.bodyBack else z.p.body
        val thighAng = (-0.28f - 1.25f * drive)
        val knee = z.pointAlong(hip, thighAng, z.thigh)
        val shinAng = (-0.20f + 0.35f * drive)
        val ankle = z.pointAlong(knee, shinAng, z.shin)
        z.limb(hip, knee, color); z.limb(knee, ankle, color); z.foot(ankle, 1f, 0.06f * z.u, color)
    }

    z.guideLine(Offset(hip.x - 0.22f * z.u, z.floorY - 0.02f * z.u), Offset(hip.x + 0.22f * z.u, z.floorY - 0.02f * z.u))
    z.halo(Offset((hip.x + shoulder.x) * 0.5f, hip.y - 0.07f * z.u), 0.088f * z.u)

    drawCycleLeg(rDrive, isFar = true)
    drawCycleLeg(lDrive, isFar = false)
    z.torso(hip, shoulder)
    z.limb(shoulder, elbow)
    z.headFromTorso(hip, shoulder, 1f)
    z.joint(hip); z.joint(shoulder)
}

internal fun RigCanvas.drawBearShoulderTap() {
    val z = withZoom(1.08f)
    z.mat(0.48f * z.u)
    val hover = 0.065f * z.u // knees hovering visibly ABOVE mat!
    val knee = Offset(z.cx - 0.16f * z.u, z.floorY - hover)
    val ankle = Offset(knee.x - z.shin * 0.85f, z.floorY - 0.02f * z.u)
    val hip = Offset(knee.x, knee.y - z.thigh * 0.82f)
    val shoulder = Offset(hip.x + z.torso, hip.y)
    val plantHand = Offset(shoulder.x, z.floorY - 0.02f * z.u)
    // Working hand lifts up cleanly to tap opposite shoulder
    val tapTarget = Offset(shoulder.x - 0.04f * z.u * t, z.floorY - 0.02f * z.u - (z.floorY - 0.02f * z.u - shoulder.y) * t)
    val (elbow, tapHand) = z.solveIkPair(shoulder, tapTarget, z.upperArm, z.forearm, bendSign = +1f)

    z.guideLine(Offset(hip.x - 0.12f * z.u, hip.y), Offset(shoulder.x + 0.12f * z.u, shoulder.y))
    z.halo(hip, 0.082f * z.u)

    z.limb(ankle, knee); z.limb(knee, hip)
    z.farLimb(shoulder, plantHand)
    z.torso(hip, shoulder)
    z.limb(shoulder, elbow); z.limb(elbow, tapHand)
    z.headFromTorso(hip, shoulder, 1f)
    z.joint(hip); z.joint(shoulder); z.joint(knee)
}

// ---------- HOME FULL BODY & CARDIO ----------

internal fun RigCanvas.drawStepBackBurpee(phase: Float) {
    // 4-phase flow: 0..0.28 stand->hands down, 0.28..0.55 plank, 0.55..0.78 step in, 0.78..1.0 reach up
    fun lerp(a: Float, b: Float, f: Float) = a + (b - a) * f
    fun lerpP(a: Offset, b: Offset, f: Float) = Offset(lerp(a.x, b.x, f), lerp(a.y, b.y, f))

    val sAnkle = Offset(cx, floorY - limbW * 0.4f)
    val sHip = Offset(sAnkle.x, sAnkle.y - (shin + thigh - 0.02f * u))
    val sShoulder = Offset(sHip.x, sHip.y - torso)
    val sHand = Offset(sShoulder.x, sShoulder.y - (upperArm + forearm - 0.02f * u))

    val cAnkle = Offset(cx + 0.02f * u, floorY - limbW * 0.4f)
    val cHip = Offset(cx - 0.14f * u, floorY - 0.22f * u)
    val cShoulder = Offset(cx + 0.08f * u, floorY - 0.30f * u)
    val cHand = Offset(cx + 0.18f * u, floorY - 0.02f * u)

    val pAnkle = Offset(cx - 0.34f * u, floorY - 0.03f * u)
    val pShoulder = pointAlong(pAnkle, -0.35f, shin + thigh + torso)
    val pHip = pointAlong(pAnkle, -0.35f, shin + thigh)
    val pHand = Offset(pShoulder.x, floorY - 0.02f * u)

    val (ankle, hip, shoulder, hand) = when {
        phase < 0.28f -> {
            val f = phase / 0.28f
            listOf(lerpP(sAnkle, cAnkle, f), lerpP(sHip, cHip, f), lerpP(sShoulder, cShoulder, f), lerpP(sHand, cHand, f))
        }
        phase < 0.55f -> {
            val f = (phase - 0.28f) / 0.27f
            listOf(lerpP(cAnkle, pAnkle, f), lerpP(cHip, pHip, f), lerpP(cShoulder, pShoulder, f), lerpP(cHand, pHand, f))
        }
        phase < 0.78f -> {
            val f = (phase - 0.55f) / 0.23f
            listOf(lerpP(pAnkle, cAnkle, f), lerpP(pHip, cHip, f), lerpP(pShoulder, cShoulder, f), lerpP(pHand, cHand, f))
        }
        else -> {
            val f = (phase - 0.78f) / 0.22f
            listOf(lerpP(cAnkle, sAnkle, f), lerpP(cHip, sHip, f), lerpP(cShoulder, sShoulder, f), lerpP(cHand, sHand, f))
        }
    }

    mat(0.46f * u)
    halo(hip, 0.082f * u)
    val (knee, clampedAnkle) = solveIkPair(hip, ankle, thigh, shin, bendSign = -1f)
    val (elbow, clampedHand) = solveIkPair(shoulder, hand, upperArm, forearm, bendSign = +1f)
    foot(clampedAnkle, 1f)
    limb(hip, knee); limb(knee, clampedAnkle)
    torso(hip, shoulder)
    limb(shoulder, elbow); limb(elbow, clampedHand)
    headFromTorso(hip, shoulder, 1f)
    joint(hip); joint(shoulder)
}

internal fun RigCanvas.drawHighKneeJack(phase: Float) {
    val drive = sin(phase * 2f * PI.toFloat())
    val lLift = drive.coerceAtLeast(0f)
    val rLift = (-drive).coerceAtLeast(0f)
    val hop = 0.025f * u * kotlin.math.abs(drive)
    val hip = Offset(cx, floorY - (shin + thigh - 0.02f * u) - hop)
    val shoulder = Offset(hip.x, hip.y - torso)

    fun drawLeg(lift: Float, isFar: Boolean) {
        val color = if (isFar) p.bodyBack else p.body
        val thighAng = (PI / 2f - 1.55f * lift).toFloat()
        val knee = pointAlong(hip, thighAng, thigh)
        val ankle = if (lift > 0.05f) pointAlong(knee, (PI / 2f + 0.16f * lift).toFloat(), shin) else Offset(hip.x, floorY - limbW * 0.4f - hop)
        limb(hip, knee, color); limb(knee, ankle, color); foot(ankle, 1f, color = color)
    }

    fun drawArm(lift: Float, isFar: Boolean) {
        val color = if (isFar) p.bodyBack else p.body
        val elbow = pointAlong(shoulder, (PI / 2f - 1.2f * lift).toFloat(), upperArm)
        val hand = pointAlong(elbow, (-0.1f - 1.2f * lift), forearm)
        limb(shoulder, elbow, color); limb(elbow, hand, color)
    }

    guideLine(Offset(cx, floorY), Offset(cx, shoulder.y - 0.16f * u))
    halo(hip, 0.082f * u)

    drawLeg(rLift, isFar = true)
    drawArm(lLift, isFar = true)
    drawLeg(lLift, isFar = false)
    torso(hip, shoulder)
    drawArm(rLift, isFar = false)
    headFromTorso(hip, shoulder, 1f)
    joint(hip); joint(shoulder)
}

// ---------- HOME MOBILITY ----------

internal fun RigCanvas.drawThreadNeedle() {
    val z = withZoom(1.06f)
    z.mat(0.48f * z.u)
    val knee = Offset(z.cx - 0.16f * z.u, z.floorY - 0.025f * z.u)
    val hip = Offset(knee.x, knee.y - z.thigh * 0.90f)
    val shoulder = Offset(hip.x + z.torso, hip.y)
    val supportHand = Offset(shoulder.x, z.floorY - 0.02f * z.u)
    // Working arm opens skyward (t=0) and threads smoothly UNDER chest across mat (t=1)
    val reachAngle = (-PI / 2f + PI * 1.22f * t).toFloat()
    val reachHand = z.pointAlong(shoulder, reachAngle, (z.upperArm + z.forearm) * 0.92f)

    z.guideLine(shoulder, Offset(shoulder.x, z.floorY - 0.88f * z.u))
    z.halo(shoulder, 0.086f * z.u, z.p.guideGood)

    z.limb(Offset(knee.x - 0.15f * z.u, z.floorY - 0.025f * z.u), knee)
    z.limb(knee, hip)
    z.farLimb(shoulder, supportHand)
    z.torso(hip, shoulder)
    z.limb(shoulder, reachHand)
    z.headFromTorso(hip, shoulder, 1f)
    z.joint(hip); z.joint(shoulder)
}

internal fun RigCanvas.draw9090HipFlow() {
    val z = withZoom(1.06f)
    z.mat(0.48f * z.u)
    // Seated tall front/3-4 view, knees rocking smoothly left (-1) -> center (0) -> right (+1)
    val hip = Offset(z.cx, z.floorY - 0.04f * z.u)
    val shoulder = Offset(z.cx, hip.y - z.torso)
    val sway = (t * 2f - 1f) // -1 left, +1 right
    val lKnee = Offset(hip.x - 0.18f * z.u + sway * 0.10f * z.u, hip.y - 0.12f * z.u - kotlin.math.abs(sway) * 0.02f * z.u)
    val rKnee = Offset(hip.x + 0.18f * z.u + sway * 0.10f * z.u, hip.y - 0.12f * z.u - kotlin.math.abs(sway) * 0.02f * z.u)
    val lAnkle = Offset(lKnee.x - 0.10f * z.u * (1f - sway * 0.4f), z.floorY - 0.025f * z.u)
    val rAnkle = Offset(rKnee.x + 0.10f * z.u * (1f + sway * 0.4f), z.floorY - 0.025f * z.u)

    z.guideLine(hip, Offset(hip.x, shoulder.y - 0.12f * z.u))
    z.halo(hip, 0.090f * z.u, z.p.guideGood)

    // Arms propped behind hips for proud upright spine
    z.farLimb(Offset(shoulder.x - 0.06f * z.u, shoulder.y), Offset(hip.x - 0.22f * z.u, z.floorY - 0.02f * z.u))
    z.farLimb(Offset(shoulder.x + 0.06f * z.u, shoulder.y), Offset(hip.x + 0.22f * z.u, z.floorY - 0.02f * z.u))
    z.limb(hip, lKnee); z.limb(lKnee, lAnkle)
    z.limb(hip, rKnee); z.limb(rKnee, rAnkle)
    z.torso(hip, shoulder)
    z.head(Offset(shoulder.x, shoulder.y - z.headR * 1.55f), 0f)
    z.joint(hip); z.joint(lKnee); z.joint(rKnee); z.joint(shoulder)
}

// ---------- SHARED ARCHETYPE FALLBACKS (Custom Admin Exercises) ----------

internal fun RigCanvas.drawPlank() {
    val z = withZoom(1.10f)
    z.mat(0.52f * z.u)
    val ankle = Offset(z.cx - 0.36f * z.u, z.floorY - 0.03f * z.u)
    val elbow = Offset(z.cx + 0.26f * z.u, z.floorY - 0.02f * z.u)
    val shoulder = Offset(elbow.x, elbow.y - z.upperArm * 0.96f)
    val hip = Offset(ankle.x + (shoulder.x - ankle.x) * 0.56f, ankle.y + (shoulder.y - ankle.y) * 0.56f)
    z.guideLine(ankle, Offset(shoulder.x + 0.12f * z.u, shoulder.y - 0.02f * z.u))
    z.halo(hip, (0.085f + 0.015f * t) * z.u)
    z.limb(ankle, Offset(ankle.x - 0.01f * z.u, z.floorY))
    z.limb(ankle, hip); z.torso(hip, shoulder)
    z.limb(shoulder, elbow); z.limb(elbow, Offset(elbow.x + z.forearm * 0.90f, elbow.y))
    z.headFromTorso(hip, shoulder, 1f); z.joint(hip); z.joint(shoulder); z.joint(elbow)
}

internal fun RigCanvas.drawPallofPress() {
    val ankle = Offset(cx - 0.06f * u, floorY - limbW * 0.4f)
    val hip = Offset(ankle.x, ankle.y - (shin + thigh - 0.02f * u))
    val shoulder = Offset(ankle.x, hip.y - torso)
    equipmentBox(Offset(cx - 0.32f * u, floorY - 0.86f * u), Size(0.034f * u, 0.86f * u))
    val rawHand = Offset(shoulder.x + (0.09f + 0.20f * t) * u, shoulder.y + 0.12f * u)
    val (elbow, hand) = solveIkPair(shoulder, rawHand, upperArm, forearm, bendSign = +1f)
    cableLine(Offset(cx - 0.29f * u, hand.y), hand)
    guideLine(ankle, Offset(ankle.x, shoulder.y - 0.12f * u)); halo(Offset(shoulder.x + 0.02f * u, shoulder.y + torso * 0.52f), 0.082f * u)
    foot(ankle, 1f); limb(ankle, hip); torso(hip, shoulder); limb(shoulder, elbow); limb(elbow, hand)
    headFromTorso(hip, shoulder, 1f); joint(hip); joint(shoulder); joint(elbow)
}

internal fun RigCanvas.drawCrunch() {
    val z = withZoom(1.10f)
    z.mat(0.50f * z.u)
    val hip = Offset(z.cx - 0.02f * z.u, z.floorY - 0.035f * z.u)
    val footPos = Offset(z.cx + 0.32f * z.u, z.floorY - z.limbW * 0.4f)
    val (knee, clampedFoot) = z.solveIkPair(hip, footPos, z.thigh, z.shin, bendSign = -1f)
    val torsoAngle = (-PI + 0.08f + 0.44f * t).toFloat()
    val shoulder = z.pointAlong(hip, torsoAngle, z.torso)
    z.guideLine(Offset(hip.x - 0.26f * z.u, z.floorY - 0.025f * z.u), hip)
    z.halo(Offset((hip.x + shoulder.x) * 0.5f, hip.y - 0.06f * z.u), 0.088f * z.u)
    z.foot(clampedFoot, 1f); z.farLimb(hip, knee); z.farLimb(knee, clampedFoot)
    z.limb(hip, knee); z.limb(knee, clampedFoot); z.torso(hip, shoulder)
    z.limb(shoulder, Offset(shoulder.x + 0.11f * z.u, shoulder.y + 0.04f * z.u))
    z.headFromTorso(hip, shoulder, 1f); z.joint(hip); z.joint(shoulder)
}

internal fun RigCanvas.drawGluteBridge() {
    val z = withZoom(1.10f)
    z.mat(0.50f * z.u)
    val shoulder = Offset(z.cx - 0.28f * z.u, z.floorY - 0.035f * z.u)
    val ankle = Offset(z.cx + 0.24f * z.u, z.floorY - z.limbW * 0.4f)
    val hip = Offset(shoulder.x + z.torso * (0.98f - 0.05f * t), shoulder.y - 0.165f * z.u * t)
    val (knee, clampedAnkle) = z.solveIkPair(hip, ankle, z.thigh, z.shin, bendSign = -1f)
    z.guideLine(shoulder, knee); z.halo(hip, 0.090f * z.u)
    z.foot(clampedAnkle, 1f); z.limb(hip, knee); z.limb(knee, clampedAnkle); z.torso(hip, shoulder)
    z.limb(shoulder, Offset(shoulder.x + 0.16f * z.u, z.floorY - 0.02f * z.u))
    z.head(Offset(shoulder.x - z.headR * 1.45f, z.floorY - z.headR * 1.02f), 0f)
    z.joint(hip); z.joint(knee); z.joint(shoulder)
}

internal fun RigCanvas.drawDeadBug() {
    val z = withZoom(1.08f)
    z.mat(0.52f * z.u)
    val shoulder = Offset(z.cx - 0.14f * z.u, z.floorY - 0.035f * z.u)
    val hip = Offset(shoulder.x + z.torso, z.floorY - 0.035f * z.u)
    val fixedKnee = Offset(hip.x, hip.y - z.thigh)
    val fixedAnkle = Offset(fixedKnee.x + z.shin * 0.90f, fixedKnee.y)
    val fixedHand = Offset(shoulder.x, shoulder.y - (z.upperArm + z.forearm))
    val armAngle = (-PI / 2f - 1.38f * t).toFloat()
    val moveHand = z.pointAlong(shoulder, armAngle, (z.upperArm + z.forearm) * 0.94f)
    val moveKnee = z.pointAlong(hip, (-PI / 2f + 1.05f * t).toFloat(), z.thigh)
    val moveAnkle = z.pointAlong(moveKnee, (-0.10f * t).toFloat(), z.shin)
    z.guideLine(shoulder, hip); z.halo(Offset((shoulder.x + hip.x) * 0.5f, hip.y - 0.03f * z.u), 0.085f * z.u)
    z.farLimb(shoulder, fixedHand); z.farLimb(hip, fixedKnee); z.farLimb(fixedKnee, fixedAnkle)
    z.torso(hip, shoulder); z.limb(shoulder, moveHand); z.limb(hip, moveKnee); z.limb(moveKnee, moveAnkle)
    z.head(Offset(shoulder.x - z.headR * 1.45f, z.floorY - z.headR * 1.02f), 0f)
    z.joint(hip); z.joint(shoulder)
}

internal fun RigCanvas.drawBirdDog() {
    val z = withZoom(1.06f)
    z.mat(0.50f * z.u)
    val kneeSupport = Offset(z.cx - 0.16f * z.u, z.floorY - 0.025f * z.u)
    val handSupport = Offset(kneeSupport.x + z.torso, z.floorY - 0.02f * z.u)
    val hip = Offset(kneeSupport.x, kneeSupport.y - z.thigh * 0.88f)
    val shoulder = Offset(handSupport.x, hip.y)
    // Rigid-bone forward arm raise & rear leg extension staying strictly above floorY
    val elbowAngle = (PI / 2f - PI / 2f * t).toFloat()
    val elbow = z.pointAlong(shoulder, elbowAngle, z.upperArm)
    val hand = z.pointAlong(elbow, (-0.28f * (1f - t)).toFloat(), z.forearm)
    val kneeAngle = (PI / 2f + PI / 2f * t).toFloat()
    val knee = z.pointAlong(hip, kneeAngle, z.thigh)
    val footEnd = z.pointAlong(knee, (PI + 0.25f * (1f - t)).toFloat(), z.shin * 0.90f)
    z.guideLine(Offset(hip.x - 0.24f * z.u, hip.y), Offset(shoulder.x + 0.24f * z.u, shoulder.y))
    z.halo(hip, 0.082f * z.u)
    z.farLimb(hip, kneeSupport); z.farLimb(kneeSupport, Offset(kneeSupport.x - 0.14f * z.u, z.floorY - 0.02f * z.u))
    z.farLimb(shoulder, handSupport); z.torso(hip, shoulder)
    z.limb(hip, knee); z.limb(knee, footEnd); z.limb(shoulder, elbow); z.limb(elbow, hand)
    z.headFromTorso(hip, shoulder, 1f); z.joint(hip); z.joint(shoulder)
}

internal fun RigCanvas.drawCatCow() {
    val z = withZoom(1.06f)
    z.mat(0.48f * z.u)
    val knee = Offset(z.cx - 0.16f * z.u, z.floorY - 0.02f * z.u)
    val hand = Offset(knee.x + z.torso, z.floorY - 0.02f * z.u)
    val hip = Offset(knee.x, knee.y - z.thigh * 0.90f)
    val shoulder = Offset(hand.x, hip.y)
    val curve = (2f * t - 1f) * 0.12f * z.u
    val midCtrl = Offset((hip.x + shoulder.x) * 0.5f, hip.y - curve)
    val headY = shoulder.y - 0.03f * z.u + (if (t > 0.5f) 0.04f * z.u * (t - 0.5f) * 2f else -0.02f * z.u * (1f - t * 2f))
    z.halo(Offset((hip.x + shoulder.x) * 0.5f, hip.y - curve * 0.5f), 0.090f * z.u, z.p.guideGood)
    z.limb(Offset(knee.x - 0.13f * z.u, z.floorY - 0.02f * z.u), knee)
    z.limb(knee, hip); z.limb(hand, shoulder); z.spineCurve(hip, midCtrl, shoulder)
    z.head(Offset(shoulder.x + z.headR * 1.45f, headY), 1f); z.joint(hip); z.joint(shoulder)
}

internal fun RigCanvas.drawSunFlow(phase: Float) {
    mat(0.48f * u)
    val sub = when {
        phase < 0.33f -> phase / 0.33f
        phase < 0.66f -> (phase - 0.33f) / 0.33f
        else -> (phase - 0.66f) / 0.34f
    }
    fun lerp(a: Float, b: Float, f: Float) = a + (b - a) * f
    fun lerpP(a: Offset, b: Offset, f: Float) = Offset(lerp(a.x, b.x, f), lerp(a.y, b.y, f))
    val sAnkle = Offset(cx, floorY - limbW * 0.4f)
    val sHip = Offset(sAnkle.x, sAnkle.y - (shin + thigh - 0.02f * u))
    val sShoulder = Offset(sHip.x, sHip.y - torso)
    val sHand = Offset(sShoulder.x, sShoulder.y - (upperArm + forearm - 0.02f * u))
    val fHip = Offset(sAnkle.x - 0.05f * u, sAnkle.y - (shin + thigh - 0.06f * u))
    val fShoulder = Offset(fHip.x + 0.14f * u, fHip.y + 0.24f * u)
    val fHand = Offset(sAnkle.x + 0.08f * u, floorY - 0.03f * u)
    val dAnkle = Offset(cx - 0.28f * u, floorY - limbW * 0.4f)
    val dHip = Offset(cx, floorY - 0.44f * u)
    val dShoulder = Offset(cx + 0.18f * u, floorY - 0.20f * u)
    val dHand = Offset(cx + 0.26f * u, floorY - 0.02f * u)
    val (ankle, hip, shoulder, hand) = when {
        phase < 0.33f -> listOf(sAnkle, lerpP(sHip, fHip, sub), lerpP(sShoulder, fShoulder, sub), lerpP(sHand, fHand, sub))
        phase < 0.66f -> listOf(lerpP(sAnkle, dAnkle, sub), lerpP(fHip, dHip, sub), lerpP(fShoulder, dShoulder, sub), lerpP(fHand, dHand, sub))
        else -> listOf(lerpP(dAnkle, sAnkle, sub), lerpP(dHip, sHip, sub), lerpP(dShoulder, sShoulder, sub), lerpP(dHand, sHand, sub))
    }
    halo(hip, 0.085f * u, p.guideGood); foot(ankle, 1f)
    limb(ankle, hip); torso(hip, shoulder); limb(shoulder, hand); headFromTorso(hip, shoulder, 1f)
    joint(hip); joint(shoulder)
}

internal fun RigCanvas.drawMountainClimber(phase: Float) {
    val z = withZoom(1.08f)
    z.mat(0.50f * z.u)
    val backAnkle = Offset(z.cx - 0.34f * z.u, z.floorY - 0.03f * z.u)
    val bodyLen = z.shin + z.thigh + z.torso
    val hip = z.pointAlong(backAnkle, -0.35f, z.shin + z.thigh)
    val shoulder = z.pointAlong(backAnkle, -0.35f, bodyLen)
    val hand = Offset(shoulder.x, z.floorY - 0.02f * z.u)
    val drive = (1f - cos(phase * 2f * PI.toFloat())) / 2f
    val frontKnee = Offset(hip.x + (0.04f + 0.16f * drive) * z.u, hip.y + (0.14f - 0.08f * drive) * z.u)
    val frontAnkle = Offset(frontKnee.x - 0.08f * z.u, z.floorY - 0.03f * z.u - 0.04f * z.u * drive)
    z.guideLine(backAnkle, Offset(shoulder.x + 0.10f * z.u, shoulder.y)); z.halo(hip, 0.082f * z.u)
    z.farLimb(hip, backAnkle); z.limb(hip, frontKnee); z.limb(frontKnee, frontAnkle)
    z.torso(hip, shoulder); z.limb(shoulder, hand); z.headFromTorso(hip, shoulder, 1f); z.joint(hip); z.joint(shoulder)
}

internal fun RigCanvas.drawJumpingJack() {
    val hop = 0.04f * u * sin(t * PI.toFloat())
    val hip = Offset(cx, floorY - (shin + thigh - 0.02f * u) - hop)
    val shoulder = Offset(cx, hip.y - torso)
    val spread = (0.05f + 0.18f * t) * u
    val armAngle = (PI * 0.44f - PI * 0.85f * t).toFloat()
    val reach = (upperArm + forearm) * 0.90f
    halo(shoulder, 0.085f * u)
    val lAnkle = Offset(cx - spread, floorY - limbW * 0.4f - hop)
    val rAnkle = Offset(cx + spread, floorY - limbW * 0.4f - hop)
    foot(lAnkle, -1f, 0.06f * u); foot(rAnkle, 1f, 0.06f * u)
    limb(hip, lAnkle); limb(hip, rAnkle); torso(hip, shoulder)
    limb(Offset(cx - 0.04f * u, shoulder.y), Offset(cx - 0.04f * u - cos(armAngle) * reach, shoulder.y + sin(armAngle) * reach))
    limb(Offset(cx + 0.04f * u, shoulder.y), Offset(cx + 0.04f * u + cos(armAngle) * reach, shoulder.y + sin(armAngle) * reach))
    head(Offset(cx, shoulder.y - headR * 1.55f), 0f); joint(hip); joint(shoulder)
}
