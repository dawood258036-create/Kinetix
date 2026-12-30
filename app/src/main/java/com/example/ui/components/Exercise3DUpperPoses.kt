package com.example.ui.components

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

// ---------- Shared 3D Supine / Seated Builders ----------

internal fun buildSupineBenchPose(
    inclineRad: Float = 0f,
    lHandTarget: Vec3,
    rHandTarget: Vec3,
    lElbowPole: Vec3 = Vec3(-0.78f, -0.12f, 0.62f),
    rElbowPole: Vec3 = Vec3(0.78f, -0.12f, 0.62f)
): BodyPose3D {
    val pelvis = Vec3(0f, 0.50f, 0.22f)
    val spineDir = Vec3(0f, sin(inclineRad), -cos(inclineRad)).normalized()
    val chest = pelvis + spineDir * Human3D.TORSO
    val lHip = pelvis + Vec3(-Human3D.HIP_HALF_W, 0f, 0f)
    val rHip = pelvis + Vec3(Human3D.HIP_HALF_W, 0f, 0f)
    val lFoot = Vec3(-0.18f, Human3D.FOOT_H, 0.62f)
    val rFoot = Vec3(0.18f, Human3D.FOOT_H, 0.62f)
    val (lKnee, lAnkle) = solveIk3D(lHip, lFoot, Human3D.THIGH, Human3D.SHIN, Vec3(-0.15f, 1f, 0.4f))
    val (rKnee, rAnkle) = solveIk3D(rHip, rFoot, Human3D.THIGH, Human3D.SHIN, Vec3(0.15f, 1f, 0.4f))
    val lShoulder = chest + Vec3(-Human3D.SHOULDER_HALF_W, 0f, 0f)
    val rShoulder = chest + Vec3(Human3D.SHOULDER_HALF_W, 0f, 0f)
    val (lElbow, lHand) = solveIk3D(lShoulder, lHandTarget, Human3D.UPPER_ARM, Human3D.FOREARM, lElbowPole)
    val (rElbow, rHand) = solveIk3D(rShoulder, rHandTarget, Human3D.UPPER_ARM, Human3D.FOREARM, rElbowPole)
    val headCenter = chest + spineDir * (Human3D.NECK + Human3D.HEAD_R * 0.90f)
    val headForward = Vec3(0f, cos(inclineRad), sin(inclineRad)).normalized()
    return BodyPose3D(
        pelvis, lHip, rHip, lKnee, rKnee, lAnkle, rAnkle,
        lAnkle + Vec3(-0.04f, 0f, Human3D.FOOT_LEN), rAnkle + Vec3(0.04f, 0f, Human3D.FOOT_LEN),
        chest, lShoulder, rShoulder, lElbow, rElbow, lHand, rHand,
        headCenter, headForward, spineDir
    )
}

internal fun buildSeatedPose(
    torsoPitch: Float = 0f,
    lHandTarget: Vec3,
    rHandTarget: Vec3,
    lElbowPole: Vec3 = Vec3(-0.85f, -0.25f, -0.45f),
    rElbowPole: Vec3 = Vec3(0.85f, -0.25f, -0.45f),
    seatY: Float = 0.50f,
    feetForwardZ: Float = 0.44f,
    feetSpreadX: Float = 0.16f
): BodyPose3D {
    val pelvis = Vec3(0f, seatY, 0f)
    val lHip = pelvis + Vec3(-Human3D.HIP_HALF_W, 0f, 0f)
    val rHip = pelvis + Vec3(Human3D.HIP_HALF_W, 0f, 0f)
    val lFoot = Vec3(-feetSpreadX, Human3D.FOOT_H, feetForwardZ)
    val rFoot = Vec3(feetSpreadX, Human3D.FOOT_H, feetForwardZ)
    val (lKnee, lAnkle) = solveIk3D(lHip, lFoot, Human3D.THIGH, Human3D.SHIN, Vec3(-0.10f, 0.85f, 0.55f))
    val (rKnee, rAnkle) = solveIk3D(rHip, rFoot, Human3D.THIGH, Human3D.SHIN, Vec3(0.10f, 0.85f, 0.55f))
    val spineDir = Vec3(0f, cos(torsoPitch), sin(torsoPitch)).normalized()
    val chest = pelvis + spineDir * Human3D.TORSO
    val lShoulder = chest + Vec3(-Human3D.SHOULDER_HALF_W, 0f, 0f)
    val rShoulder = chest + Vec3(Human3D.SHOULDER_HALF_W, 0f, 0f)
    val (lElbow, lHand) = solveIk3D(lShoulder, lHandTarget, Human3D.UPPER_ARM, Human3D.FOREARM, lElbowPole)
    val (rElbow, rHand) = solveIk3D(rShoulder, rHandTarget, Human3D.UPPER_ARM, Human3D.FOREARM, rElbowPole)
    val forward = Vec3(0f, -sin(torsoPitch), cos(torsoPitch)).normalized()
    val headCenter = chest + spineDir * (Human3D.NECK + Human3D.HEAD_R * 0.90f)
    return BodyPose3D(
        pelvis, lHip, rHip, lKnee, rKnee, lAnkle, rAnkle,
        lAnkle + Vec3(-0.03f, 0f, Human3D.FOOT_LEN), rAnkle + Vec3(0.03f, 0f, Human3D.FOOT_LEN),
        chest, lShoulder, rShoulder, lElbow, rElbow, lHand, rHand,
        headCenter, forward, spineDir
    )
}

// ---------- GYM CHEST (4) ----------

internal fun Renderer3D.sceneFlatDbPress() {
    val handY = 1.04f - 0.44f * t
    val handX = 0.16f + 0.14f * t
    val handZ = -0.28f + 0.04f * t
    val pose = buildSupineBenchPose(0f, Vec3(-handX, handY, handZ), Vec3(handX, handY, handZ))
    drawBench3D(pose.pelvis, pose.chest, 0.44f, false)
    drawHuman3D(pose)
    drawDumbbell3D(pose.lHand, Vec3(1f, 0f, 0f))
    drawDumbbell3D(pose.rHand, Vec3(1f, 0f, 0f))
    guide3D(pose.lShoulder + Vec3(0f, 0.06f, 0f), Vec3(-0.16f, 1.08f, -0.28f))
    guide3D(pose.rShoulder + Vec3(0f, 0.06f, 0f), Vec3(0.16f, 1.08f, -0.28f))
    halo3D(pose.chest + Vec3(0f, 0.06f, 0.02f), 0.22f)
}

internal fun Renderer3D.sceneInclineBbPress() {
    val incline = 0.52f // 30° incline
    val spineDir = Vec3(0f, sin(incline), -cos(incline)).normalized()
    val chest = Vec3(0f, 0.50f, 0.22f) + spineDir * Human3D.TORSO
    val handY = chest.y + 0.54f - 0.44f * t
    val handZ = chest.z + 0.04f + 0.06f * t
    val pose = buildSupineBenchPose(incline, Vec3(-0.32f, handY, handZ), Vec3(0.32f, handY, handZ))
    drawBench3D(pose.pelvis, pose.chest, 0.44f, true)
    drawHuman3D(pose)
    drawBarbell3D(pose.lHand, pose.rHand, 0.19f)
    guide3D(pose.chest, Vec3(0f, chest.y + 0.58f, chest.z + 0.04f))
    halo3D(pose.chest + Vec3(0f, 0.06f, 0.04f), 0.22f)
}

internal fun Renderer3D.scenePecDeckFly() {
    val sweep = 0.18f + 1.18f * (1f - t) // 1.36 rad wide -> 0.18 rad hugging together
    val reach = 0.52f
    val lTarget = Vec3(-0.20f - sin(sweep) * reach * 0.72f, 0.96f, cos(sweep) * reach)
    val rTarget = Vec3(0.20f + sin(sweep) * reach * 0.72f, 0.96f, cos(sweep) * reach)
    val pose = buildSeatedPose(0f, lTarget, rTarget, Vec3(-0.8f, 0f, -0.6f), Vec3(0.8f, 0f, -0.6f))
    drawSeatedMachine3D(0.46f, 0f, -0.18f)
    // Overhead pivot arms connecting to handles
    box3D(Vec3(0f, 1.35f, -0.22f), 0.34f, 0.04f, 0.04f, p.equipmentDark)
    capsule(Vec3(-0.30f, 1.32f, -0.20f), pose.lHand, 0.022f, p.equipment)
    capsule(Vec3(0.30f, 1.32f, -0.20f), pose.rHand, 0.022f, p.equipment)
    drawHuman3D(pose)
    halo3D(pose.chest + Vec3(0f, 0.02f, 0.14f), 0.21f)
}

internal fun Renderer3D.sceneLowHighCableFly() {
    val pelvis = Vec3(0f, 0.89f, 0f)
    val reachX = 0.62f - 0.50f * t
    val handY = 0.98f + 0.44f * t
    val handZ = 0.12f + 0.34f * t
    val pose = makeStandingPose3D(
        pelvis = pelvis, torsoPitch = 0.12f,
        lFoot = Vec3(-0.18f, Human3D.FOOT_H, -0.18f), rFoot = Vec3(0.18f, Human3D.FOOT_H, 0.20f),
        lHandTarget = Vec3(-reachX, handY, handZ), rHandTarget = Vec3(reachX, handY, handZ),
        lElbowPole = Vec3(-0.75f, -0.4f, -0.5f), rElbowPole = Vec3(0.75f, -0.4f, -0.5f)
    )
    val lPulley = Vec3(-0.98f, 0.38f, -0.05f)
    val rPulley = Vec3(0.98f, 0.38f, -0.05f)
    drawCableTower3D(Vec3(-0.98f, 0f, -0.05f), 1.9f)
    drawCableTower3D(Vec3(0.98f, 0f, -0.05f), 1.9f)
    cable3D(lPulley, pose.lHand); cable3D(rPulley, pose.rHand)
    drawHuman3D(pose)
    guide3D(Vec3(-0.62f, 0.98f, 0.12f), Vec3(0f, 1.42f, 0.46f))
    guide3D(Vec3(0.62f, 0.98f, 0.12f), Vec3(0f, 1.42f, 0.46f))
    halo3D(pose.chest + Vec3(0f, 0.05f, 0.14f), 0.20f)
}

// ---------- GYM BACK (4) ----------

internal fun Renderer3D.sceneChestSupportedRow() {
    val incline = 0.58f
    val pelvis = Vec3(0f, 0.52f, -0.24f)
    val spineDir = Vec3(0f, sin(incline), cos(incline)).normalized()
    val chest = pelvis + spineDir * Human3D.TORSO
    val lHip = pelvis + Vec3(-Human3D.HIP_HALF_W, 0f, 0f)
    val rHip = pelvis + Vec3(Human3D.HIP_HALF_W, 0f, 0f)
    val (lKnee, lAnkle) = solveIk3D(lHip, Vec3(-0.18f, Human3D.FOOT_H, -0.78f), Human3D.THIGH, Human3D.SHIN, Vec3(0f, 0.6f, -0.8f))
    val (rKnee, rAnkle) = solveIk3D(rHip, Vec3(0.18f, Human3D.FOOT_H, -0.78f), Human3D.THIGH, Human3D.SHIN, Vec3(0f, 0.6f, -0.8f))
    val handY = (chest.y - 0.50f) + 0.34f * t
    val handZ = chest.z + 0.04f - 0.24f * t
    val lShoulder = chest + Vec3(-Human3D.SHOULDER_HALF_W, 0f, 0f)
    val rShoulder = chest + Vec3(Human3D.SHOULDER_HALF_W, 0f, 0f)
    val (lElbow, lHand) = solveIk3D(lShoulder, Vec3(-0.28f, handY, handZ), Human3D.UPPER_ARM, Human3D.FOREARM, Vec3(-0.55f, 0.55f, -0.65f))
    val (rElbow, rHand) = solveIk3D(rShoulder, Vec3(0.28f, handY, handZ), Human3D.UPPER_ARM, Human3D.FOREARM, Vec3(0.55f, 0.55f, -0.65f))
    val pose = BodyPose3D(
        pelvis, lHip, rHip, lKnee, rKnee, lAnkle, rAnkle,
        lAnkle + Vec3(0f, 0f, 0.14f), rAnkle + Vec3(0f, 0f, 0.14f),
        chest, lShoulder, rShoulder, lElbow, rElbow, lHand, rHand,
        chest + spineDir * (Human3D.NECK + Human3D.HEAD_R * 0.9f), Vec3(0f, -cos(incline), sin(incline)), spineDir
    )
    // Incline bench under chest
    val bA = pelvis + Vec3(0f, -0.09f, 0f)
    val bB = chest + Vec3(0f, -0.09f, 0f)
    capsule(bA, bB, 0.10f, p.equipment)
    capsule(Vec3(0f, 0f, bA.z), bA, 0.028f, p.equipmentDark)
    capsule(Vec3(0f, 0f, bB.z), bB, 0.028f, p.equipmentDark)
    drawHuman3D(pose)
    drawDumbbell3D(pose.lHand, Vec3(0f, 0f, 1f)); drawDumbbell3D(pose.rHand, Vec3(0f, 0f, 1f))
    guide3D(pelvis, chest)
    halo3D(chest + Vec3(0f, 0.06f, -0.10f), 0.22f)
}

internal fun Renderer3D.sceneLatPulldown() {
    val handY = 1.54f - 0.54f * t
    val handZ = 0.06f + 0.12f * t
    val pose = buildSeatedPose(
        torsoPitch = -0.16f,
        lHandTarget = Vec3(-0.34f, handY, handZ), rHandTarget = Vec3(0.34f, handY, handZ),
        lElbowPole = Vec3(-0.55f, -0.65f, 0.50f), rElbowPole = Vec3(0.55f, -0.65f, 0.50f)
    )
    drawSeatedMachine3D(0.46f, 0f, -0.58f)
    box3D(Vec3(0f, 0.62f, 0.30f), 0.26f, 0.045f, 0.055f, p.equipmentDark) // thigh pad
    val pulley = Vec3(0f, 1.98f, 0.12f)
    box3D(Vec3(0f, 2.02f, 0.12f), 0.18f, 0.04f, 0.08f, p.equipmentDark)
    val barMid = (pose.lHand + pose.rHand) * 0.5f
    cable3D(pulley, barMid)
    capsule(pose.lHand + Vec3(-0.08f, 0f, 0f), pose.rHand + Vec3(0.08f, 0f, 0f), 0.020f, p.equipment)
    drawHuman3D(pose)
    guide3D(pose.pelvis, pose.chest)
    halo3D(pose.chest + Vec3(0f, -0.02f, -0.12f), 0.22f)
}

internal fun Renderer3D.sceneStraightArmPulldown() {
    val pelvis = Vec3(0f, 0.84f, -0.06f)
    val armAng = 0.18f + 1.18f * t // overhead forward -> down to thighs
    val shoulderY = pelvis.y + cos(0.38f) * Human3D.TORSO
    val shoulderZ = pelvis.z + sin(0.38f) * Human3D.TORSO
    val reach = 0.52f
    val handY = shoulderY + cos(armAng + 0.35f) * reach * 0.90f - 0.10f
    val handZ = shoulderZ + sin(armAng + 0.35f) * reach * 0.90f
    val pose = makeStandingPose3D(
        pelvis = pelvis, torsoPitch = 0.38f,
        lHandTarget = Vec3(-0.22f, shoulderY + (0.28f - 0.72f * t), shoulderZ + 0.42f - 0.24f * t),
        rHandTarget = Vec3(0.22f, shoulderY + (0.28f - 0.72f * t), shoulderZ + 0.42f - 0.24f * t),
        lElbowPole = Vec3(-0.4f, 0.2f, 0.8f), rElbowPole = Vec3(0.4f, 0.2f, 0.8f)
    )
    val towerPos = Vec3(0f, 0f, 0.92f)
    drawCableTower3D(towerPos, 1.98f)
    val barMid = (pose.lHand + pose.rHand) * 0.5f
    cable3D(Vec3(0f, 1.88f, 0.88f), barMid)
    capsule(pose.lHand + Vec3(-0.06f, 0f, 0f), pose.rHand + Vec3(0.06f, 0f, 0f), 0.018f, p.equipment)
    drawHuman3D(pose)
    guide3D(pose.pelvis, pose.chest)
    halo3D(pose.chest + Vec3(0f, -0.05f, -0.10f), 0.20f)
    @Suppress("UNUSED_VARIABLE") val _u = handY + handZ
}

internal fun Renderer3D.sceneSingleArmCableRow() {
    val handZ = 0.62f - 0.48f * t
    val pose = buildSeatedPose(
        torsoPitch = 0.05f,
        lHandTarget = Vec3(-0.18f, 0.62f, 0.14f), // left hand braced on thigh
        rHandTarget = Vec3(0.22f, 0.82f, handZ),
        rElbowPole = Vec3(0.60f, -0.25f, -0.75f),
        feetForwardZ = 0.68f, seatY = 0.46f
    )
    drawSeatedMachine3D(0.42f, 0.16f, -0.60f)
    drawCableTower3D(Vec3(0.22f, 0f, 1.05f), 1.8f)
    cable3D(Vec3(0.22f, 0.82f, 1.02f), pose.rHand)
    drawHuman3D(pose)
    guide3D(pose.pelvis, pose.chest)
    halo3D(pose.rShoulder + Vec3(0f, -0.04f, -0.08f), 0.19f)
}

// ---------- GYM SHOULDERS (4) ----------

internal fun Renderer3D.sceneArnoldPress() {
    val arcX = 0.14f + 0.22f * sin(t * PI.toFloat()) + 0.06f * t
    val handY = 1.02f + 0.46f * t
    val handZ = 0.24f * (1f - t) + 0.02f * t
    val pose = buildSeatedPose(
        torsoPitch = -0.04f,
        lHandTarget = Vec3(-arcX, handY, handZ), rHandTarget = Vec3(arcX, handY, handZ),
        lElbowPole = Vec3(-0.4f - 0.6f * t, -0.4f, 0.8f * (1f - t)),
        rElbowPole = Vec3(0.4f + 0.6f * t, -0.4f, 0.8f * (1f - t))
    )
    drawSeatedMachine3D(0.46f, 0f, -0.18f)
    drawHuman3D(pose)
    drawDumbbell3D(pose.lHand, Vec3(1f, 0f, 0f), 0.050f)
    drawDumbbell3D(pose.rHand, Vec3(1f, 0f, 0f), 0.050f)
    guide3D(Vec3(0f, 0.50f, 0f), Vec3(0f, 1.65f, 0f))
    halo3D(pose.lShoulder, 0.13f); halo3D(pose.rShoulder, 0.13f)
}

internal fun Renderer3D.sceneCableLateralRaise() {
    val pelvis = Vec3(0f, 0.89f, 0f)
    val ang = 0.15f + 1.38f * t // side down -> horizontal shoulder height
    val reach = 0.52f
    val rTarget = Vec3(0.20f + sin(ang) * reach, 1.36f - cos(ang) * reach, 0.12f * sin(ang))
    val pose = makeStandingPose3D(
        pelvis = pelvis,
        lHandTarget = Vec3(-0.18f, 0.90f, 0.04f),
        rHandTarget = rTarget,
        rElbowPole = Vec3(0.4f, -0.2f, -0.8f)
    )
    val tower = Vec3(-0.62f, 0f, 0.10f)
    drawCableTower3D(tower, 1.9f)
    cable3D(Vec3(-0.58f, 0.34f, 0.10f), pose.rHand)
    drawHuman3D(pose)
    guide3D(pose.rShoulder, pose.rShoulder + Vec3(0.58f, 0f, 0f))
    halo3D(pose.rShoulder, 0.14f)
}

internal fun Renderer3D.sceneReversePecDeck() {
    val sweep = 0.18f + 1.32f * t // close forward -> wide out straight sideways
    val reach = 0.52f
    val lTarget = Vec3(-0.20f - sin(sweep) * reach * 0.78f, 0.98f, cos(sweep) * reach)
    val rTarget = Vec3(0.20f + sin(sweep) * reach * 0.78f, 0.98f, cos(sweep) * reach)
    val pose = buildSeatedPose(0f, lTarget, rTarget, Vec3(-0.8f, 0f, -0.6f), Vec3(0.8f, 0f, -0.6f))
    drawSeatedMachine3D(0.46f, 0f, 0.24f) // chest pad IN FRONT!
    capsule(Vec3(-0.14f, 1.25f, 0.28f), pose.lHand, 0.020f, p.equipment)
    capsule(Vec3(0.14f, 1.25f, 0.28f), pose.rHand, 0.020f, p.equipment)
    drawHuman3D(pose)
    guide3D(pose.lShoulder + Vec3(-0.45f, 0f, 0f), pose.rShoulder + Vec3(0.45f, 0f, 0f))
    halo3D(pose.chest + Vec3(0f, 0.04f, -0.14f), 0.20f)
}

internal fun Renderer3D.sceneStandingBbOhp() {
    val handY = 1.40f + 0.50f * t
    val pose = makeStandingPose3D(
        pelvis = Vec3(0f, 0.89f, 0f),
        lHandTarget = Vec3(-0.30f, handY, 0.06f * (1f - t)),
        rHandTarget = Vec3(0.30f, handY, 0.06f * (1f - t)),
        lElbowPole = Vec3(-0.45f, -0.5f, 0.75f), rElbowPole = Vec3(0.45f, -0.5f, 0.75f)
    )
    drawHuman3D(pose)
    drawBarbell3D(pose.lHand, pose.rHand, 0.19f)
    guide3D(Vec3(0f, 0f, 0f), Vec3(0f, 2.02f, 0f))
    halo3D(pose.lShoulder, 0.13f); halo3D(pose.rShoulder, 0.13f)
}

// ---------- GYM BICEPS (4) ----------

internal fun Renderer3D.sceneInclineDbCurl() {
    val incline = 0.82f // 47° bench
    val spineDir = Vec3(0f, sin(incline), -cos(incline)).normalized()
    val pelvis = Vec3(0f, 0.48f, 0.18f)
    val chest = pelvis + spineDir * Human3D.TORSO
    val curlAng = 0.18f + 2.15f * t // straight down behind bench -> curled up
    val lS = chest + Vec3(-Human3D.SHOULDER_HALF_W, 0f, 0f)
    val rS = chest + Vec3(Human3D.SHOULDER_HALF_W, 0f, 0f)
    val lEl = lS + Vec3(0f, -Human3D.UPPER_ARM, 0f)
    val rEl = rS + Vec3(0f, -Human3D.UPPER_ARM, 0f)
    val lHand = lEl + Vec3(0f, -cos(curlAng) * Human3D.FOREARM, sin(curlAng) * Human3D.FOREARM)
    val rHand = rEl + Vec3(0f, -cos(curlAng) * Human3D.FOREARM, sin(curlAng) * Human3D.FOREARM)
    val pose = buildSupineBenchPose(incline, lHand, rHand, Vec3(-0.2f, -0.8f, -0.5f), Vec3(0.2f, -0.8f, -0.5f))
    drawBench3D(pose.pelvis, pose.chest, 0.44f, true)
    drawHuman3D(pose)
    drawDumbbell3D(pose.lHand, Vec3(1f, 0f, 0f), 0.048f)
    drawDumbbell3D(pose.rHand, Vec3(1f, 0f, 0f), 0.048f)
    halo3D((pose.lShoulder + pose.lElbow) * 0.5f, 0.11f)
    halo3D((pose.rShoulder + pose.rElbow) * 0.5f, 0.11f)
}

internal fun Renderer3D.scenePreacherCurl() {
    val curlAng = 0.65f + 1.85f * t
    val lTarget = Vec3(-0.18f, 0.72f + 0.36f * t, 0.48f - 0.18f * t)
    val rTarget = Vec3(0.18f, 0.72f + 0.36f * t, 0.48f - 0.18f * t)
    val pose = buildSeatedPose(
        torsoPitch = 0.34f, lHandTarget = lTarget, rHandTarget = rTarget,
        lElbowPole = Vec3(-0.1f, -0.6f, 0.7f), rElbowPole = Vec3(0.1f, -0.6f, 0.7f)
    )
    drawSeatedMachine3D(0.46f, 0f, -0.45f)
    // Angled preacher pad directly beneath elbows
    val padTop = Vec3(0f, 0.90f, 0.24f)
    val padBot = Vec3(0f, 0.64f, 0.46f)
    capsule(padTop, padBot, 0.16f, p.equipment)
    capsule(Vec3(0f, 0f, padBot.z), padBot, 0.030f, p.equipmentDark)
    drawHuman3D(pose)
    drawBarbell3D(pose.lHand, pose.rHand, 0.12f)
    halo3D((pose.lShoulder + pose.lElbow) * 0.5f, 0.11f)
    @Suppress("UNUSED_VARIABLE") val _u = curlAng
}

internal fun Renderer3D.sceneCableHammerCurl() {
    val curlAng = 0.20f + 2.08f * t
    val handY = 0.85f + 0.44f * t
    val handZ = 0.08f + 0.24f * sin(curlAng)
    val pose = makeStandingPose3D(
        pelvis = Vec3(0f, 0.89f, 0f),
        lHandTarget = Vec3(-0.18f, handY, handZ), rHandTarget = Vec3(0.18f, handY, handZ),
        lElbowPole = Vec3(-0.2f, -0.9f, -0.2f), rElbowPole = Vec3(0.2f, -0.9f, -0.2f)
    )
    drawCableTower3D(Vec3(0f, 0f, 0.86f), 1.9f)
    val ropeAnchor = Vec3(0f, 0.28f, 0.82f)
    cable3D(ropeAnchor, pose.lHand); cable3D(ropeAnchor, pose.rHand)
    drawHuman3D(pose)
    halo3D((pose.lShoulder + pose.lElbow) * 0.5f, 0.11f)
    halo3D((pose.rShoulder + pose.rElbow) * 0.5f, 0.11f)
}

internal fun Renderer3D.sceneConcentrationCurl() {
    val handY = 0.56f + 0.40f * t
    val handZ = 0.34f - 0.12f * t
    val pose = buildSeatedPose(
        torsoPitch = 0.58f,
        lHandTarget = Vec3(-0.22f, 0.52f, 0.38f), // resting on left knee
        rHandTarget = Vec3(0.14f, handY, handZ),
        rElbowPole = Vec3(0.1f, -0.8f, 0.6f),
        feetSpreadX = 0.26f
    )
    drawSeatedMachine3D(0.46f, 0f, -0.50f)
    drawHuman3D(pose)
    drawDumbbell3D(pose.rHand, Vec3(1f, 0f, 0f), 0.048f)
    halo3D((pose.rShoulder + pose.rElbow) * 0.5f, 0.11f)
}

// ---------- GYM TRICEPS (4) ----------

internal fun Renderer3D.sceneLyingSkullCrusher() {
    val handY = 1.04f - 0.40f * t
    val handZ = -0.36f - 0.22f * t
    val pose = buildSupineBenchPose(
        0f, Vec3(-0.14f, handY, handZ), Vec3(0.14f, handY, handZ),
        Vec3(-0.15f, 0.90f, 0.25f), Vec3(0.15f, 0.90f, 0.25f)
    )
    drawBench3D(pose.pelvis, pose.chest, 0.44f, false)
    drawHuman3D(pose)
    drawBarbell3D(pose.lHand, pose.rHand, 0.12f)
    halo3D((pose.lShoulder + pose.lElbow) * 0.5f, 0.11f)
    halo3D((pose.rShoulder + pose.rElbow) * 0.5f, 0.11f)
}

internal fun Renderer3D.sceneCableOverheadExt() {
    val handY = 1.48f + 0.18f * t
    val handZ = -0.14f + 0.54f * t
    val pose = makeStandingPose3D(
        pelvis = Vec3(0f, 0.89f, 0f), torsoPitch = 0.32f,
        lFoot = Vec3(-0.16f, Human3D.FOOT_H, -0.22f), rFoot = Vec3(0.16f, Human3D.FOOT_H, 0.22f),
        lHandTarget = Vec3(-0.12f, handY, handZ), rHandTarget = Vec3(0.12f, handY, handZ),
        lElbowPole = Vec3(-0.3f, 0.85f, 0.4f), rElbowPole = Vec3(0.3f, 0.85f, 0.4f)
    )
    drawCableTower3D(Vec3(0f, 0f, -0.92f), 1.92f)
    cable3D(Vec3(0f, 1.38f, -0.88f), (pose.lHand + pose.rHand) * 0.5f)
    drawHuman3D(pose)
    halo3D((pose.lShoulder + pose.lElbow) * 0.5f, 0.12f)
}

internal fun Renderer3D.sceneTricepPushdown() {
    val handY = 1.18f - 0.44f * t
    val handZ = 0.34f - 0.10f * t
    val pose = makeStandingPose3D(
        pelvis = Vec3(0f, 0.89f, 0f), torsoPitch = 0.14f,
        lHandTarget = Vec3(-0.14f, handY, handZ), rHandTarget = Vec3(0.14f, handY, handZ),
        lElbowPole = Vec3(-0.35f, -0.6f, -0.6f), rElbowPole = Vec3(0.35f, -0.6f, -0.6f)
    )
    drawCableTower3D(Vec3(0f, 0f, 0.82f), 1.98f)
    cable3D(Vec3(0f, 1.90f, 0.78f), (pose.lHand + pose.rHand) * 0.5f)
    capsule(pose.lHand + Vec3(-0.04f, 0f, 0f), pose.rHand + Vec3(0.04f, 0f, 0f), 0.018f, p.equipment)
    drawHuman3D(pose)
    halo3D((pose.lShoulder + pose.lElbow) * 0.5f, 0.11f)
}

internal fun Renderer3D.sceneDbKickback() {
    val pelvis = Vec3(0f, 0.80f, -0.22f)
    val chest = Vec3(0f, 0.86f, 0.28f)
    val lHip = pelvis + Vec3(-Human3D.HIP_HALF_W, 0f, 0f)
    val rHip = pelvis + Vec3(Human3D.HIP_HALF_W, 0f, 0f)
    val lKnee = Vec3(-0.10f, 0.48f, -0.22f)
    val lAnkle = Vec3(-0.10f, 0.48f, -0.62f)
    val (rKnee, rAnkle) = solveIk3D(rHip, Vec3(0.20f, Human3D.FOOT_H, -0.24f), Human3D.THIGH, Human3D.SHIN, Vec3(0.1f, 0.2f, 0.9f))
    val lShoulder = chest + Vec3(-Human3D.SHOULDER_HALF_W, 0f, 0f)
    val rShoulder = chest + Vec3(Human3D.SHOULDER_HALF_W, 0f, 0f)
    val lElbow = Vec3(-0.14f, 0.62f, 0.28f)
    val lHand = Vec3(-0.14f, 0.48f, 0.28f)
    // Right upper arm pinned horizontally back, forearm extends straight backward!
    val rElbow = rShoulder + Vec3(0.04f, -0.02f, -Human3D.UPPER_ARM)
    val extAng = 0.0f + (PI.toFloat() * 0.5f) * t
    val rHand = rElbow + Vec3(0f, -cos(extAng) * Human3D.FOREARM, -sin(extAng) * Human3D.FOREARM)
    val pose = BodyPose3D(
        pelvis, lHip, rHip, lKnee, rKnee, lAnkle, rAnkle,
        lAnkle + Vec3(0f, -0.10f, 0f), rAnkle + Vec3(0.02f, 0f, Human3D.FOOT_LEN),
        chest, lShoulder, rShoulder, lElbow, rElbow, lHand, rHand,
        chest + Vec3(0f, 0.06f, 0.19f), Vec3(0f, -0.2f, 1f).normalized(), Vec3(0f, 1f, 0f)
    )
    drawBench3D(Vec3(0f, 0.46f, 0f), Vec3(0f, 0.46f, 0f), 0.44f, false)
    drawHuman3D(pose)
    drawDumbbell3D(pose.rHand, Vec3(1f, 0f, 0f), 0.046f)
    guide3D(pelvis, chest)
    halo3D((rShoulder + rElbow) * 0.5f, 0.12f)
}

// ---------- GYM FOREARMS (4) ----------

internal fun Renderer3D.sceneWristCurl(isReverse: Boolean) {
    val handY = 0.54f + 0.08f * t
    val pose = buildSeatedPose(
        torsoPitch = 0.30f,
        lHandTarget = Vec3(-0.18f, handY, 0.56f), rHandTarget = Vec3(0.18f, handY, 0.56f),
        lElbowPole = Vec3(-0.1f, -0.5f, 0.5f), rElbowPole = Vec3(0.1f, -0.5f, 0.5f)
    )
    drawSeatedMachine3D(0.46f, 0f, -0.50f)
    drawHuman3D(pose)
    drawDumbbell3D(pose.lHand, Vec3(1f, 0f, 0f), 0.042f)
    drawDumbbell3D(pose.rHand, Vec3(1f, 0f, 0f), 0.042f)
    halo3D((pose.lElbow + pose.lHand) * 0.5f + Vec3(0f, if (isReverse) 0.03f else -0.02f, 0f), 0.10f)
    halo3D((pose.rElbow + pose.rHand) * 0.5f + Vec3(0f, if (isReverse) 0.03f else -0.02f, 0f), 0.10f)
}

internal fun Renderer3D.scenePlatePinchHold() {
    val pose = makeStandingPose3D(
        pelvis = Vec3(0f, 0.89f + 0.008f * t, 0f),
        lHandTarget = Vec3(-0.30f, 0.82f, 0f), rHandTarget = Vec3(0.30f, 0.82f, 0f)
    )
    drawHuman3D(pose)
    disc3D(pose.lHand + Vec3(-0.02f, -0.10f, 0f), Vec3(1f, 0f, 0f), 0.17f, 0.04f, p.equipmentDark)
    disc3D(pose.rHand + Vec3(0.02f, -0.10f, 0f), Vec3(1f, 0f, 0f), 0.17f, 0.04f, p.equipmentDark)
    guide3D(Vec3(-0.42f, pose.lShoulder.y, 0f), Vec3(0.42f, pose.rShoulder.y, 0f))
    halo3D(pose.lHand, 0.11f); halo3D(pose.rHand, 0.11f)
}

internal fun Renderer3D.sceneBehindBackWristCurl() {
    val pose = makeStandingPose3D(
        pelvis = Vec3(0f, 0.89f, 0f),
        lHandTarget = Vec3(-0.24f, 0.82f + 0.06f * t, -0.16f),
        rHandTarget = Vec3(0.24f, 0.82f + 0.06f * t, -0.16f)
    )
    drawHuman3D(pose)
    drawBarbell3D(pose.lHand, pose.rHand, 0.12f)
    halo3D(pose.lHand, 0.11f); halo3D(pose.rHand, 0.11f)
}

internal fun Renderer3D.sceneSuitcaseCarry(phase: Float) {
    val stride = sin(phase * 2f * PI.toFloat())
    val pose = makeStandingPose3D(
        pelvis = Vec3(0f, 0.88f + 0.02f * abs(stride), 0f),
        lFoot = Vec3(-Human3D.HIP_HALF_W, Human3D.FOOT_H + maxOf(0f, stride * 0.09f), stride * 0.22f),
        rFoot = Vec3(Human3D.HIP_HALF_W, Human3D.FOOT_H + maxOf(0f, -stride * 0.09f), -stride * 0.22f),
        lHandTarget = Vec3(-0.34f, 0.88f, -stride * 0.14f),
        rHandTarget = Vec3(0.32f, 0.82f, 0f)
    )
    drawHuman3D(pose)
    drawKettlebell3D(pose.rHand)
    guide3D(Vec3(-0.44f, pose.rShoulder.y, 0f), Vec3(0.44f, pose.rShoulder.y, 0f))
    guide3D(Vec3(0f, 0f, 0f), Vec3(0f, 1.85f, 0f))
    halo3D(pose.rHand, 0.12f)
}
