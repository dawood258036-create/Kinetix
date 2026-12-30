package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Complete 3D articulated humanoid skeleton (both left & right sides!). */
internal data class BodyPose3D(
    val pelvis: Vec3,
    val lHip: Vec3,
    val rHip: Vec3,
    val lKnee: Vec3,
    val rKnee: Vec3,
    val lAnkle: Vec3,
    val rAnkle: Vec3,
    val lToe: Vec3,
    val rToe: Vec3,
    val chest: Vec3,
    val lShoulder: Vec3,
    val rShoulder: Vec3,
    val lElbow: Vec3,
    val rElbow: Vec3,
    val lHand: Vec3,
    val rHand: Vec3,
    val headCenter: Vec3,
    val headForward: Vec3,
    val headUp: Vec3
)

/**
 * Renders a natural, lean-athletic 3D real man visible from every 360° angle:
 * smooth seamless skin blending with subtle pectoral, shoulder, arm, ab, back,
 * glute, quad, and calf definition (realistic proportions — not bulky/cartoonish),
 * wearing fitted matte athletic shorts, low crew socks, and running sneakers.
 */
internal fun Renderer3D.drawHuman3D(pose: BodyPose3D) {
    val skin = p.bodyFront
    val skinLight = blendColor(skin, p.highlight, 0.05f)
    val skinSubtle = blendColor(skin, p.skinShade, 0.08f)
    val shade = p.skinShade
    val shorts = p.torsoCore
    val shortsTrim = blendColor(shorts, p.joint, 0.45f)
    val sockColor = blendColor(p.highlight, Color(0xFFD5DCE4), 0.35f)
    val shoeBase = blendColor(shorts, p.shadow, 0.24f)
    val soleColor = blendColor(p.highlight, Color(0xFFCED5DD), 0.28f)
    val pump = 1f + 0.025f * t // Subtle realistic muscle engagement at peak

    // Stable orthonormal anatomical torso frame
    val spineDir = (pose.chest - pose.pelvis).normalized()
    val rightRaw = pose.rShoulder - pose.lShoulder
    val rightDir = if (rightRaw.length() > 0.01f) rightRaw.normalized() else Vec3(1f, 0f, 0f)
    val frontDir = rightDir.cross(spineDir).normalized()

    // Smooth continuous athletic torso (chest tapering gently to slim natural waist)
    val ribCenter = pose.pelvis.lerp(pose.chest, 0.70f)
    val midTorso = pose.pelvis.lerp(pose.chest, 0.46f)
    val waistCenter = pose.pelvis.lerp(pose.chest, 0.26f)
    muscleLobe(
        center = ribCenter,
        axisU = rightDir, axisV = spineDir, axisN = frontDir,
        rU = 0.162f, rV = 0.175f, rN = 0.106f,
        baseColor = skin, contourAlpha = 0.08f, highlightStrength = 0.20f, shadowStrength = 0.22f, shadowColor = shade
    )
    muscleLobe(
        center = midTorso,
        axisU = rightDir, axisV = spineDir, axisN = frontDir,
        rU = 0.140f, rV = 0.145f, rN = 0.098f,
        baseColor = skin, contourAlpha = 0f, highlightStrength = 0.18f, shadowStrength = 0.20f, shadowColor = shade
    )
    muscleLobe(
        center = waistCenter,
        axisU = rightDir, axisV = spineDir, axisN = frontDir,
        rU = 0.128f, rV = 0.125f, rN = 0.094f,
        baseColor = skin, contourAlpha = 0.06f, highlightStrength = 0.16f, shadowStrength = 0.20f, shadowColor = shade
    )

    // Subtle natural pectorals (firm, flat-athletic — NO cartoon bubble outlines)
    val pecBase = pose.chest - spineDir * 0.056f + frontDir * 0.062f
    for (side in listOf(-1f, 1f)) {
        muscleLobe(
            center = pecBase + rightDir * (side * 0.076f),
            axisU = rightDir, axisV = spineDir, axisN = frontDir,
            rU = 0.078f * pump, rV = 0.056f, rN = 0.052f * pump,
            baseColor = skinLight, contourAlpha = 0f, highlightStrength = 0.24f, shadowStrength = 0.22f, shadowColor = shade
        )
    }

    // Soft natural sternum & linea alba hint (gives lean toned ab readability without Lego eggs)
    val sternTop = pose.chest - spineDir * 0.015f + frontDir * 0.104f
    val navelPt = pose.pelvis.lerp(pose.chest, 0.25f) + frontDir * 0.096f
    guideLineSoft(sternTop, navelPt, shade.copy(alpha = 0.22f))
    val pecLineL = pecBase - rightDir * 0.125f - spineDir * 0.044f + frontDir * 0.030f
    val pecLineM = pecBase - spineDir * 0.048f + frontDir * 0.046f
    val pecLineR = pecBase + rightDir * 0.125f - spineDir * 0.044f + frontDir * 0.030f
    guideLineSoft(pecLineL, pecLineM, shade.copy(alpha = 0.20f))
    guideLineSoft(pecLineM, pecLineR, shade.copy(alpha = 0.20f))

    // Faint natural toned midsection contours
    for (row in 0..1) {
        val rowPt = pose.pelvis.lerp(pose.chest, 0.48f - row * 0.14f) + frontDir * 0.076f
        for (side in listOf(-1f, 1f)) {
            muscleLobe(
                center = rowPt + rightDir * (side * 0.030f),
                axisU = rightDir, axisV = spineDir, axisN = frontDir,
                rU = 0.030f, rV = 0.028f, rN = 0.024f,
                baseColor = skinLight, contourAlpha = 0f, highlightStrength = 0.18f, shadowStrength = 0.18f, shadowColor = shade
            )
        }
    }

    // Natural slim-athletic lats & smooth upper back (natural V-line from Back view)
    for (side in listOf(-1f, 1f)) {
        muscleLobe(
            center = pose.pelvis.lerp(pose.chest, 0.64f) + rightDir * (side * 0.118f) - frontDir * 0.040f,
            axisU = (rightDir * side + spineDir * 0.3f).normalized(),
            axisV = spineDir, axisN = frontDir,
            rU = 0.056f, rV = 0.142f, rN = 0.068f,
            baseColor = skin, contourAlpha = 0f, highlightStrength = 0.18f, shadowStrength = 0.22f, shadowColor = shade
        )
        muscleLobe(
            center = pose.chest - spineDir * 0.05f + rightDir * (side * 0.078f) - frontDir * 0.062f,
            axisU = rightDir, axisV = spineDir, axisN = frontDir,
            rU = 0.072f, rV = 0.070f, rN = 0.048f,
            baseColor = skinLight, contourAlpha = 0f, highlightStrength = 0.20f, shadowStrength = 0.20f, shadowColor = shade
        )
    }
    // Subtle spine furrow on the back
    guideLineSoft(
        pose.chest - frontDir * 0.104f,
        pose.pelvis + spineDir * 0.11f - frontDir * 0.098f,
        shade.copy(alpha = 0.24f)
    )

    // Natural sloping traps bridging shoulders smoothly into the neck
    val trapBase = pose.chest + spineDir * 0.038f - frontDir * 0.018f
    for (side in listOf(-1f, 1f)) {
        muscleLobe(
            center = trapBase + rightDir * (side * 0.088f),
            axisU = (rightDir * side - spineDir * 0.45f).normalized(),
            axisV = (spineDir + rightDir * (side * 0.45f)).normalized(),
            axisN = frontDir,
            rU = 0.098f, rV = 0.038f, rN = 0.062f,
            baseColor = skin, contourAlpha = 0f, highlightStrength = 0.20f, shadowStrength = 0.20f, shadowColor = shade
        )
    }

    // Proportional natural neck + realistic human male head
    val neckTop = pose.chest + spineDir * Human3D.NECK
    taperedMuscle(
        a = pose.chest + spineDir * 0.015f, b = neckTop + spineDir * 0.02f,
        rStart = 0.050f, rPeak = 0.047f, rEnd = 0.044f, peakFrac = 0.3f,
        baseColor = skinSubtle, shadowColor = shade, contourAlpha = 0.08f, specAlpha = 0.14f
    )
    head3D(pose.headCenter, pose.headForward, pose.headUp)

    // Fitted matte athletic shorts wrapping pelvis & natural glutes
    val hipRightRaw = pose.rHip - pose.lHip
    val hipRight = if (hipRightRaw.length() > 0.01f) hipRightRaw.normalized() else rightDir
    muscleLobe(
        center = pose.pelvis + spineDir * 0.012f,
        axisU = hipRight, axisV = spineDir, axisN = frontDir,
        rU = 0.156f, rV = 0.098f, rN = 0.112f,
        baseColor = shorts, contourAlpha = 0.18f, highlightStrength = 0.18f, shadowStrength = 0.26f
    )
    // Subtle athletic waistband seam
    muscleLobe(
        center = pose.pelvis + spineDir * 0.088f,
        axisU = hipRight, axisV = spineDir, axisN = frontDir,
        rU = 0.144f, rV = 0.020f, rN = 0.104f,
        baseColor = shortsTrim, contourAlpha = 0.14f, highlightStrength = 0.22f, shadowStrength = 0.24f
    )
    for (side in listOf(-1f, 1f)) {
        val hipPt = if (side < 0f) pose.lHip else pose.rHip
        muscleLobe(
            center = hipPt - frontDir * 0.044f - spineDir * 0.022f,
            axisU = hipRight, axisV = spineDir, axisN = frontDir,
            rU = 0.078f, rV = 0.084f, rN = 0.076f,
            baseColor = shorts, contourAlpha = 0.12f, highlightStrength = 0.20f, shadowStrength = 0.24f
        )
    }

    // Natural lean-toned arms (subtle bicep & forearm tone, smooth shoulders, realistic hands)
    fun drawArm(shoulder: Vec3, elbow: Vec3, hand: Vec3, side: Float) {
        val armDir = (elbow - shoulder).normalized()
        val frontPerp = (frontDir - armDir * frontDir.dot(armDir)).let {
            if (it.length() > 0.15f) it.normalized() else rightDir * side
        }
        val sidePerp = armDir.cross(frontPerp).normalized()

        // Smooth natural athletic shoulder cap
        muscleLobe(
            center = shoulder + rightDir * (side * 0.012f) - spineDir * 0.008f,
            axisU = armDir, axisV = sidePerp, axisN = frontPerp,
            rU = 0.068f * pump, rV = 0.056f, rN = 0.058f,
            baseColor = skinLight, contourAlpha = 0f, highlightStrength = 0.24f, shadowStrength = 0.20f, shadowColor = shade
        )

        // Lean toned upper arm (subtle natural bicep sweep)
        taperedMuscle(
            a = shoulder, b = elbow,
            rStart = 0.048f, rPeak = 0.051f * pump, rEnd = 0.036f, peakFrac = 0.44f,
            baseColor = skin, bulgeDir = frontPerp, bulgeAmt = 0.008f * pump,
            shadowColor = shade, contourAlpha = 0.10f, specAlpha = 0.20f
        )
        // Subtle elbow blend
        sphere(elbow, 0.034f, skinSubtle)

        // Natural tapered forearm
        taperedMuscle(
            a = elbow, b = hand,
            rStart = 0.038f, rPeak = 0.041f * pump, rEnd = 0.025f, peakFrac = 0.28f,
            baseColor = skin, bulgeDir = frontPerp, bulgeAmt = 0.004f,
            shadowColor = shade, contourAlpha = 0.10f, specAlpha = 0.18f
        )

        // Natural realistic hand/grip
        val handDir = (hand - elbow).normalized()
        muscleLobe(
            center = hand + handDir * 0.022f,
            axisU = handDir, axisV = frontPerp, axisN = sidePerp,
            rU = 0.042f, rV = 0.028f, rN = 0.024f,
            baseColor = skin, contourAlpha = 0.14f, highlightStrength = 0.20f, shadowStrength = 0.20f, shadowColor = shade
        )
    }

    drawArm(pose.lShoulder, pose.lElbow, pose.lHand, -1f)
    drawArm(pose.rShoulder, pose.rElbow, pose.rHand, 1f)

    // Natural lean-athletic legs (tailored shorts sleeve, subtle quad & calf taper, crew socks, sneakers)
    fun drawLeg(hip: Vec3, knee: Vec3, ankle: Vec3, toe: Vec3, side: Float) {
        val thighDir = (knee - hip).normalized()
        val quadDir = (frontDir - thighDir * frontDir.dot(thighDir)).let {
            if (it.length() > 0.15f) it.normalized() else spineDir
        }
        val sideDir = thighDir.cross(quadDir).normalized()

        // Fitted athletic shorts leg sleeve
        taperedMuscle(
            a = hip, b = hip.lerp(knee, 0.50f),
            rStart = 0.082f, rPeak = 0.080f, rEnd = 0.070f, peakFrac = 0.35f,
            baseColor = shorts, contourAlpha = 0.16f, specAlpha = 0.10f
        )
        // Lean toned thigh tapering cleanly into knee
        taperedMuscle(
            a = hip.lerp(knee, 0.38f), b = knee,
            rStart = 0.068f, rPeak = 0.070f * pump, rEnd = 0.045f, peakFrac = 0.36f,
            baseColor = skin, bulgeDir = quadDir, bulgeAmt = 0.010f * pump,
            shadowColor = shade, contourAlpha = 0.10f, specAlpha = 0.20f
        )
        // Natural knee cap
        muscleLobe(
            center = knee + quadDir * 0.008f,
            axisU = thighDir, axisV = sideDir, axisN = quadDir,
            rU = 0.044f, rV = 0.042f, rN = 0.042f,
            baseColor = skinSubtle, contourAlpha = 0f, highlightStrength = 0.18f, shadowStrength = 0.20f, shadowColor = shade
        )

        // Lean lower leg with natural calf shape
        val shinDir = (ankle - knee).normalized()
        val calfBackDir = (-frontDir - shinDir * (-frontDir).dot(shinDir)).let {
            if (it.length() > 0.15f) it.normalized() else -spineDir
        }
        taperedMuscle(
            a = knee, b = ankle,
            rStart = 0.043f, rPeak = 0.052f * pump, rEnd = 0.027f, peakFrac = 0.34f,
            baseColor = skin, bulgeDir = calfBackDir, bulgeAmt = 0.015f * pump,
            shadowColor = shade, contourAlpha = 0.10f, specAlpha = 0.18f
        )
        // Low athletic white crew sock
        taperedMuscle(
            a = ankle - shinDir * 0.085f, b = ankle,
            rStart = 0.032f, rPeak = 0.031f, rEnd = 0.029f, peakFrac = 0.4f,
            baseColor = sockColor, contourAlpha = 0.14f, specAlpha = 0.08f, depthBias = 0.003f
        )

        // Realistic running sneaker (dark upper + crisp light cushioned sole)
        val footDir = (toe - ankle).let { if (it.length() > 0.01f) it.normalized() else frontDir }
        val footUp = footDir.cross(hipRight).normalized().let { if (it.y >= 0f) it else it * -1f }
        val footCenter = ankle.lerp(toe, 0.48f) - footUp * 0.004f
        muscleLobe(
            center = footCenter,
            axisU = footDir, axisV = footUp, axisN = hipRight,
            rU = 0.114f, rV = 0.042f, rN = 0.048f,
            baseColor = shoeBase, contourAlpha = 0.18f, highlightStrength = 0.22f, shadowStrength = 0.26f
        )
        capsule(
            ankle + footDir * -0.04f - footUp * 0.026f,
            toe - footDir * 0.01f - footUp * 0.026f,
            0.015f, soleColor, depthBias = 0.006f
        )
        @Suppress("UNUSED_VARIABLE") val _s = side
    }

    drawLeg(pose.lHip, pose.lKnee, pose.lAnkle, pose.lToe, -1f)
    drawLeg(pose.rHip, pose.rKnee, pose.rAnkle, pose.rToe, 1f)
}

/** Subtle anatomical surface contour line (sternum, pec underside, spine furrow). */
private fun Renderer3D.guideLineSoft(a: Vec3, b: Vec3, color: androidx.compose.ui.graphics.Color) {
    val pa = proj(a)
    val pb = proj(b)
    add((pa.depth + pb.depth) * 0.5f + 0.008f) {
        drawLine(color, pa.offset, pb.offset, strokeWidth = 1.1f * density, cap = androidx.compose.ui.graphics.StrokeCap.Round)
    }
}

/**
 * Helper to construct a standing/hinged/squatting 3D body strictly from anatomical lengths.
 * [pelvis] is in world meters; [torsoPitch] tilts forward (+rad toward +Z);
 * [torsoYaw] twists chest around Y; [lFoot]/[rFoot] anchor feet directly on floor.
 */
internal fun makeStandingPose3D(
    pelvis: Vec3,
    torsoPitch: Float = 0f,
    torsoYaw: Float = 0f,
    lFoot: Vec3 = Vec3(-Human3D.HIP_HALF_W, Human3D.FOOT_H, 0f),
    rFoot: Vec3 = Vec3(Human3D.HIP_HALF_W, Human3D.FOOT_H, 0f),
    lFootDir: Vec3 = Vec3(-0.22f, 0f, 1f).normalized(),
    rFootDir: Vec3 = Vec3(0.22f, 0f, 1f).normalized(),
    lHandTarget: Vec3,
    rHandTarget: Vec3,
    lElbowPole: Vec3 = Vec3(-0.8f, -0.2f, -0.6f),
    rElbowPole: Vec3 = Vec3(0.8f, -0.2f, -0.6f),
    lKneePole: Vec3 = Vec3(-0.28f, 0.1f, 1f),
    rKneePole: Vec3 = Vec3(0.28f, 0.1f, 1f),
    headPitchOffset: Float = 0f
): BodyPose3D {
    val lHip = pelvis + Vec3(-Human3D.HIP_HALF_W, 0f, 0f)
    val rHip = pelvis + Vec3(Human3D.HIP_HALF_W, 0f, 0f)
    val (lKnee, lAnkle) = solveIk3D(lHip, lFoot, Human3D.THIGH, Human3D.SHIN, lKneePole)
    val (rKnee, rAnkle) = solveIk3D(rHip, rFoot, Human3D.THIGH, Human3D.SHIN, rKneePole)

    val spineDir = Vec3(0f, cos(torsoPitch), sin(torsoPitch)).normalized()
    val chest = pelvis + spineDir * Human3D.TORSO
    val rAxis = Vec3(cos(torsoYaw), 0f, -sin(torsoYaw)).normalized()
    val lShoulder = chest - rAxis * Human3D.SHOULDER_HALF_W
    val rShoulder = chest + rAxis * Human3D.SHOULDER_HALF_W

    val (lElbow, lHand) = solveIk3D(lShoulder, lHandTarget, Human3D.UPPER_ARM, Human3D.FOREARM, lElbowPole)
    val (rElbow, rHand) = solveIk3D(rShoulder, rHandTarget, Human3D.UPPER_ARM, Human3D.FOREARM, rElbowPole)

    val forwardVec = rAxis.cross(spineDir).normalized()
    val hPitch = headPitchOffset
    val hForward = (forwardVec * cos(hPitch) + spineDir * sin(hPitch)).normalized()
    val headCenter = chest + spineDir * (Human3D.NECK + Human3D.HEAD_R * 0.92f)

    return BodyPose3D(
        pelvis = pelvis,
        lHip = lHip, rHip = rHip,
        lKnee = lKnee, rKnee = rKnee,
        lAnkle = lAnkle, rAnkle = rAnkle,
        lToe = lAnkle + lFootDir * Human3D.FOOT_LEN,
        rToe = rAnkle + rFootDir * Human3D.FOOT_LEN,
        chest = chest,
        lShoulder = lShoulder, rShoulder = rShoulder,
        lElbow = lElbow, rElbow = rElbow,
        lHand = lHand, rHand = rHand,
        headCenter = headCenter,
        headForward = hForward,
        headUp = spineDir
    )
}

// ---------- Reusable 3D Equipment Helpers ----------

internal fun Renderer3D.drawBarbell3D(lHand: Vec3, rHand: Vec3, plateR: Float = 0.21f) {
    val axis = (rHand - lHand).let { if (it.length() > 0.01f) it.normalized() else Vec3(1f, 0f, 0f) }
    val endL = lHand - axis * 0.34f
    val endR = rHand + axis * 0.34f
    capsule(endL, endR, 0.018f, p.equipment)
    disc3D(lHand - axis * 0.22f, axis, plateR, 0.048f, p.equipmentDark)
    disc3D(rHand + axis * 0.22f, axis, plateR, 0.048f, p.equipmentDark)
}

internal fun Renderer3D.drawDumbbell3D(hand: Vec3, axis: Vec3 = Vec3(1f, 0f, 0f), headR: Float = 0.056f) {
    val a = axis.normalized()
    capsule(hand - a * 0.11f, hand + a * 0.11f, 0.016f, p.equipment)
    disc3D(hand - a * 0.09f, a, headR, 0.040f, p.equipmentDark)
    disc3D(hand + a * 0.09f, a, headR, 0.040f, p.equipmentDark)
}

internal fun Renderer3D.drawKettlebell3D(hand: Vec3) {
    sphere(hand + Vec3(0f, -0.10f, 0f), 0.092f, p.equipmentDark)
    capsule(hand + Vec3(-0.045f, 0f, 0f), hand + Vec3(0.045f, 0f, 0f), 0.016f, p.equipment)
}

internal fun Renderer3D.drawBench3D(hipPos: Vec3, chestPos: Vec3, benchTopY: Float = 0.44f, isIncline: Boolean = false) {
    if (!isIncline) {
        box3D(Vec3(0f, benchTopY - 0.04f, (hipPos.z + chestPos.z) * 0.5f), 0.16f, 0.04f, 0.56f, p.equipment)
        capsule(Vec3(0f, 0f, -0.44f), Vec3(0f, benchTopY - 0.05f, -0.44f), 0.028f, p.equipmentDark)
        capsule(Vec3(0f, 0f, 0.42f), Vec3(0f, benchTopY - 0.05f, 0.42f), 0.028f, p.equipmentDark)
        capsule(Vec3(-0.22f, 0.02f, -0.44f), Vec3(0.22f, 0.02f, -0.44f), 0.024f, p.equipmentDark)
        capsule(Vec3(-0.22f, 0.02f, 0.42f), Vec3(0.22f, 0.02f, 0.42f), 0.024f, p.equipmentDark)
    } else {
        // Slanted 3D backrest pad from hip down toward chest elevated
        val seat = hipPos + Vec3(0f, -0.06f, 0f)
        val backTop = chestPos + Vec3(0f, -0.06f, 0f)
        val dir = (backTop - seat).normalized()
        val halfW = 0.16f
        val a = seat + Vec3(-halfW, 0f, 0f)
        val b = seat + Vec3(halfW, 0f, 0f)
        val c = backTop + Vec3(halfW, 0f, 0f) + dir * 0.16f
        val d = backTop + Vec3(-halfW, 0f, 0f) + dir * 0.16f
        quad3D(a, b, c, d, p.equipment, outline = true)
        capsule(Vec3(0f, 0f, seat.z), seat, 0.028f, p.equipmentDark)
        capsule(Vec3(0f, 0f, backTop.z), backTop, 0.028f, p.equipmentDark)
        capsule(Vec3(-0.22f, 0.02f, backTop.z), Vec3(0.22f, 0.02f, backTop.z), 0.022f, p.equipmentDark)
    }
}

internal fun Renderer3D.drawMat3D(halfW: Float = 0.42f, halfLen: Float = 0.96f) {
    quad3D(
        Vec3(-halfW, 0.006f, -halfLen),
        Vec3(halfW, 0.006f, -halfLen),
        Vec3(halfW, 0.006f, halfLen),
        Vec3(-halfW, 0.006f, halfLen),
        p.joint.copy(alpha = 0.24f),
        outline = true
    )
}

internal fun Renderer3D.drawCableTower3D(pos: Vec3, height: Float = 1.95f) {
    box3D(Vec3(pos.x, height * 0.5f, pos.z), 0.06f, height * 0.5f, 0.06f, p.equipment)
    box3D(Vec3(pos.x, 0.04f, pos.z), 0.16f, 0.04f, 0.16f, p.equipmentDark)
}

internal fun Renderer3D.drawSeatedMachine3D(seatY: Float = 0.46f, seatZ: Float = 0f, backZ: Float = -0.18f) {
    box3D(Vec3(0f, seatY - 0.03f, seatZ), 0.20f, 0.03f, 0.22f, p.equipment)
    capsule(Vec3(0f, 0f, seatZ), Vec3(0f, seatY - 0.03f, seatZ), 0.030f, p.equipmentDark)
    capsule(Vec3(-0.22f, 0.02f, seatZ), Vec3(0.22f, 0.02f, seatZ), 0.024f, p.equipmentDark)
    box3D(Vec3(0f, seatY + 0.30f, backZ), 0.16f, 0.30f, 0.04f, p.equipment)
}
