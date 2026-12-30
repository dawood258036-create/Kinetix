package com.example.ui.components

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

// ---------- GYM LEGS (4) ----------

internal fun Renderer3D.sceneBackSquat() {
    val pelvis = Vec3(0f, 0.88f - 0.36f * t, -0.02f - 0.24f * t)
    val pitch = 0.08f + 0.44f * t
    val spineDir = Vec3(0f, cos(pitch), sin(pitch)).normalized()
    val chest = pelvis + spineDir * Human3D.TORSO
    val barC = chest + Vec3(0f, 0.04f, -0.07f)
    val pose = makeStandingPose3D(
        pelvis = pelvis, torsoPitch = pitch,
        lFoot = Vec3(-0.20f, Human3D.FOOT_H, 0.02f), rFoot = Vec3(0.20f, Human3D.FOOT_H, 0.02f),
        lHandTarget = barC + Vec3(-0.34f, 0f, 0f), rHandTarget = barC + Vec3(0.34f, 0f, 0f),
        lElbowPole = Vec3(-0.55f, -0.6f, -0.6f), rElbowPole = Vec3(0.55f, -0.6f, -0.6f),
        lKneePole = Vec3(-0.35f, 0.1f, 1f), rKneePole = Vec3(0.35f, 0.1f, 1f)
    )
    // Squat rack uprights
    box3D(Vec3(-0.56f, 0.90f, -0.52f), 0.035f, 0.90f, 0.035f, p.equipment)
    box3D(Vec3(0.56f, 0.90f, -0.52f), 0.035f, 0.90f, 0.035f, p.equipment)
    drawHuman3D(pose)
    drawBarbell3D(barC + Vec3(-0.36f, 0f, 0f), barC + Vec3(0.36f, 0f, 0f), 0.22f)
    guide3D(Vec3(0f, 0f, 0.02f), Vec3(0f, 1.80f, 0.02f))
    guide3D(pose.pelvis, pose.chest)
    halo3D((pose.lHip + pose.lKnee) * 0.5f, 0.14f)
    halo3D((pose.rHip + pose.rKnee) * 0.5f, 0.14f)
}

internal fun Renderer3D.sceneBulgarianSplitSquat() {
    val pelvis = Vec3(0f, 0.84f - 0.30f * t, 0.02f - 0.06f * t)
    val pitch = 0.12f + 0.18f * t
    val spineDir = Vec3(0f, cos(pitch), sin(pitch)).normalized()
    val chest = pelvis + spineDir * Human3D.TORSO
    val pose = makeStandingPose3D(
        pelvis = pelvis, torsoPitch = pitch,
        lFoot = Vec3(-0.14f, 0.44f, -0.56f), // rear foot elevated on bench!
        rFoot = Vec3(0.14f, Human3D.FOOT_H, 0.34f),
        lHandTarget = chest + Vec3(-0.26f, -0.44f, 0.04f),
        rHandTarget = chest + Vec3(0.26f, -0.44f, 0.04f),
        lKneePole = Vec3(-0.10f, -0.4f, 0.8f), rKneePole = Vec3(0.15f, 0.2f, 1f)
    )
    drawBench3D(Vec3(0f, 0.46f, -0.68f), Vec3(0f, 0.46f, -0.68f), 0.40f, false)
    drawHuman3D(pose)
    drawDumbbell3D(pose.lHand, Vec3(0f, 0f, 1f), 0.048f)
    drawDumbbell3D(pose.rHand, Vec3(0f, 0f, 1f), 0.048f)
    guide3D(pose.rAnkle, Vec3(pose.rAnkle.x, 1.4f, pose.rAnkle.z))
    halo3D((pose.rHip + pose.rKnee) * 0.5f, 0.15f)
}

internal fun Renderer3D.sceneSeatedLegCurl() {
    val pelvis = Vec3(0f, 0.56f, 0f)
    val lHip = pelvis + Vec3(-Human3D.HIP_HALF_W, 0f, 0f)
    val rHip = pelvis + Vec3(Human3D.HIP_HALF_W, 0f, 0f)
    val lKnee = lHip + Vec3(0f, 0f, Human3D.THIGH * 0.96f)
    val rKnee = rHip + Vec3(0f, 0f, Human3D.THIGH * 0.96f)
    val shinAng = 0.12f + 1.62f * t // extended forward -> curled down under seat!
    val lAnkle = lKnee + Vec3(0f, -sin(shinAng) * Human3D.SHIN, cos(shinAng) * Human3D.SHIN)
    val rAnkle = rKnee + Vec3(0f, -sin(shinAng) * Human3D.SHIN, cos(shinAng) * Human3D.SHIN)
    val chest = pelvis + Vec3(0f, Human3D.TORSO, 0f)
    val lS = chest + Vec3(-Human3D.SHOULDER_HALF_W, 0f, 0f)
    val rS = chest + Vec3(Human3D.SHOULDER_HALF_W, 0f, 0f)
    val (lEl, lH) = solveIk3D(lS, lKnee + Vec3(-0.08f, 0.12f, -0.06f), Human3D.UPPER_ARM, Human3D.FOREARM, Vec3(-0.6f, -0.3f, -0.6f))
    val (rEl, rH) = solveIk3D(rS, rKnee + Vec3(0.08f, 0.12f, -0.06f), Human3D.UPPER_ARM, Human3D.FOREARM, Vec3(0.6f, -0.3f, -0.6f))
    val pose = BodyPose3D(
        pelvis, lHip, rHip, lKnee, rKnee, lAnkle, rAnkle,
        lAnkle + Vec3(0f, 0.06f, 0.12f), rAnkle + Vec3(0f, 0.06f, 0.12f),
        chest, lS, rS, lEl, rEl, lH, rH,
        chest + Vec3(0f, Human3D.NECK + Human3D.HEAD_R * 0.9f, 0f), Vec3(0f, 0f, 1f), Vec3(0f, 1f, 0f)
    )
    drawSeatedMachine3D(0.52f, 0f, -0.18f)
    capsule(lKnee + Vec3(-0.14f, 0.07f, -0.08f), rKnee + Vec3(0.14f, 0.07f, -0.08f), 0.048f, p.equipmentDark) // lap pad
    capsule(lAnkle + Vec3(-0.10f, 0f, 0f), rAnkle + Vec3(0.10f, 0f, 0f), 0.048f, p.equipmentDark) // ankle roller
    capsule(lKnee, lAnkle, 0.018f, p.equipment); capsule(rKnee, rAnkle, 0.018f, p.equipment)
    drawHuman3D(pose)
    halo3D((lKnee + lAnkle) * 0.5f, 0.14f); halo3D((rKnee + rAnkle) * 0.5f, 0.14f)
}

internal fun Renderer3D.sceneCalfRaise(singleLeg: Boolean = false) {
    val lift = 0.12f * t
    val pelvis = Vec3(0f, 0.99f + lift, 0f)
    val lFoot = if (singleLeg) Vec3(-0.16f, 0.28f + lift, -0.24f) else Vec3(-0.12f, 0.12f + lift, -0.02f)
    val pose = makeStandingPose3D(
        pelvis = pelvis,
        lFoot = lFoot,
        rFoot = Vec3(0.12f, 0.12f + lift, -0.02f),
        lHandTarget = Vec3(-0.30f, 0.96f + lift, 0.04f),
        rHandTarget = Vec3(0.32f, 1.02f, 0.44f), // hand resting on rail
        lKneePole = if (singleLeg) Vec3(-0.1f, -0.2f, 0.9f) else Vec3(-0.2f, 0.1f, 1f)
    )
    box3D(Vec3(0f, 0.05f, 0.04f), 0.34f, 0.05f, 0.18f, p.equipment) // step platform
    capsule(Vec3(0.36f, 0f, 0.48f), Vec3(0.36f, 1.12f, 0.48f), 0.024f, p.equipmentDark) // rail
    drawHuman3D(pose)
    if (!singleLeg) drawDumbbell3D(pose.lHand, Vec3(0f, 0f, 1f), 0.048f)
    guide3D(Vec3(0f, 0.08f, -0.02f), Vec3(0f, 1.85f, -0.02f))
    halo3D((pose.rKnee + pose.rAnkle) * 0.5f, 0.13f)
}

// ---------- GYM ABS & CORE (4) ----------

internal fun Renderer3D.sceneCableKneelingCrunch() {
    val lKnee = Vec3(-0.14f, 0.04f, -0.06f)
    val rKnee = Vec3(0.14f, 0.04f, -0.06f)
    val pelvis = Vec3(0f, 0.46f, -0.06f)
    val curlPitch = 0.28f + 0.94f * t
    val spineDir = Vec3(0f, cos(curlPitch), sin(curlPitch)).normalized()
    val chest = pelvis + spineDir * Human3D.TORSO
    val lS = chest + Vec3(-Human3D.SHOULDER_HALF_W, 0f, 0f)
    val rS = chest + Vec3(Human3D.SHOULDER_HALF_W, 0f, 0f)
    val headC = chest + spineDir * (Human3D.NECK + Human3D.HEAD_R * 0.9f)
    val lH = headC + Vec3(-0.14f, 0.02f, 0.08f)
    val rH = headC + Vec3(0.14f, 0.02f, 0.08f)
    val (lEl, lHand) = solveIk3D(lS, lH, Human3D.UPPER_ARM, Human3D.FOREARM, Vec3(-0.6f, -0.2f, 0.7f))
    val (rEl, rHand) = solveIk3D(rS, rH, Human3D.UPPER_ARM, Human3D.FOREARM, Vec3(0.6f, -0.2f, 0.7f))
    val pose = BodyPose3D(
        pelvis, pelvis + Vec3(-0.115f, 0f, 0f), pelvis + Vec3(0.115f, 0f, 0f),
        lKnee, rKnee, lKnee + Vec3(0f, 0f, -Human3D.SHIN), rKnee + Vec3(0f, 0f, -Human3D.SHIN),
        lKnee + Vec3(0f, 0f, -Human3D.SHIN - 0.12f), rKnee + Vec3(0f, 0f, -Human3D.SHIN - 0.12f),
        chest, lS, rS, lEl, rEl, lHand, rHand,
        headC, Vec3(0f, -sin(curlPitch), cos(curlPitch)).normalized(), spineDir
    )
    drawMat3D(0.42f, 0.85f)
    drawCableTower3D(Vec3(0f, 0f, 0.78f), 1.98f)
    cable3D(Vec3(0f, 1.92f, 0.74f), (lHand + rHand) * 0.5f)
    drawHuman3D(pose)
    guide3D(pelvis, Vec3(0f, 0.96f, -0.06f))
    halo3D((pelvis + chest) * 0.5f + Vec3(0f, 0f, 0.10f), 0.17f)
}

internal fun Renderer3D.sceneHangingKneeTuck() {
    val barY = 1.94f
    val lH = Vec3(-0.28f, barY, 0f)
    val rH = Vec3(0.28f, barY, 0f)
    val chest = Vec3(0f, barY - 0.54f, 0f)
    val pelvis = Vec3(0f, chest.y - Human3D.TORSO, -0.04f * t)
    val lHip = pelvis + Vec3(-Human3D.HIP_HALF_W, 0f, 0f)
    val rHip = pelvis + Vec3(Human3D.HIP_HALF_W, 0f, 0f)
    val thighAng = 0.08f + 1.65f * t // straight down -> tucked high to chest!
    val lKnee = lHip + Vec3(0f, -cos(thighAng) * Human3D.THIGH, sin(thighAng) * Human3D.THIGH)
    val rKnee = rHip + Vec3(0f, -cos(thighAng) * Human3D.THIGH, sin(thighAng) * Human3D.THIGH)
    val lAnkle = lKnee + Vec3(0f, -Human3D.SHIN * (0.98f - 0.16f * t), -0.18f * t)
    val rAnkle = rKnee + Vec3(0f, -Human3D.SHIN * (0.98f - 0.16f * t), -0.18f * t)
    val lS = chest + Vec3(-Human3D.SHOULDER_HALF_W, 0f, 0f)
    val rS = chest + Vec3(Human3D.SHOULDER_HALF_W, 0f, 0f)
    val (lEl, lHand) = solveIk3D(lS, lH, Human3D.UPPER_ARM, Human3D.FOREARM, Vec3(-0.6f, 0f, 0.6f))
    val (rEl, rHand) = solveIk3D(rS, rH, Human3D.UPPER_ARM, Human3D.FOREARM, Vec3(0.6f, 0f, 0.6f))
    val pose = BodyPose3D(
        pelvis, lHip, rHip, lKnee, rKnee, lAnkle, rAnkle,
        lAnkle + Vec3(0f, 0f, 0.14f), rAnkle + Vec3(0f, 0f, 0.14f),
        chest, lS, rS, lEl, rEl, lHand, rHand,
        chest + Vec3(0f, Human3D.NECK + Human3D.HEAD_R * 0.85f, 0f), Vec3(0f, 0f, 1f), Vec3(0f, 1f, 0f)
    )
    box3D(Vec3(-0.56f, barY * 0.5f, 0f), 0.03f, barY * 0.5f, 0.03f, p.equipment)
    box3D(Vec3(0.56f, barY * 0.5f, 0f), 0.03f, barY * 0.5f, 0.03f, p.equipment)
    capsule(Vec3(-0.58f, barY, 0f), Vec3(0.58f, barY, 0f), 0.025f, p.equipmentDark)
    drawHuman3D(pose)
    halo3D(pelvis + Vec3(0f, 0.08f, 0.10f), 0.16f)
}

internal fun Renderer3D.sceneAbWheelRollout() {
    val lKnee = Vec3(-0.14f, 0.04f, -0.44f)
    val rKnee = Vec3(0.14f, 0.04f, -0.44f)
    val thighAng = 0.08f + 0.72f * t
    val pelvis = Vec3(0f, 0.04f + cos(thighAng) * Human3D.THIGH, -0.44f + sin(thighAng) * Human3D.THIGH)
    val torsoPitch = 1.48f - 0.18f * t
    val spineDir = Vec3(0f, cos(torsoPitch), sin(torsoPitch)).normalized()
    val chest = pelvis + spineDir * Human3D.TORSO
    val wheelR = 0.10f
    val armLen = (Human3D.UPPER_ARM + Human3D.FOREARM) * 0.94f
    val dy = (chest.y - wheelR).coerceIn(0f, armLen - 0.02f)
    val dz = sqrt((armLen * armLen - dy * dy).coerceAtLeast(0f))
    val wheelC = Vec3(0f, wheelR, chest.z + dz)
    val lS = chest + Vec3(-Human3D.SHOULDER_HALF_W, 0f, 0f)
    val rS = chest + Vec3(Human3D.SHOULDER_HALF_W, 0f, 0f)
    val lH = wheelC + Vec3(-0.16f, 0f, 0f)
    val rH = wheelC + Vec3(0.16f, 0f, 0f)
    val (lEl, lHand) = solveIk3D(lS, lH, Human3D.UPPER_ARM, Human3D.FOREARM, Vec3(-0.5f, 0.5f, -0.5f))
    val (rEl, rHand) = solveIk3D(rS, rH, Human3D.UPPER_ARM, Human3D.FOREARM, Vec3(0.5f, 0.5f, -0.5f))
    val pose = BodyPose3D(
        pelvis, pelvis + Vec3(-0.115f, 0f, 0f), pelvis + Vec3(0.115f, 0f, 0f),
        lKnee, rKnee, lKnee + Vec3(0f, 0f, -Human3D.SHIN), rKnee + Vec3(0f, 0f, -Human3D.SHIN),
        lKnee + Vec3(0f, 0f, -Human3D.SHIN - 0.1f), rKnee + Vec3(0f, 0f, -Human3D.SHIN - 0.1f),
        chest, lS, rS, lEl, rEl, lHand, rHand,
        chest + spineDir * (Human3D.NECK + Human3D.HEAD_R * 0.85f), Vec3(0f, -0.8f, 0.6f).normalized(), spineDir
    )
    drawMat3D(0.42f, 0.96f)
    disc3D(wheelC, Vec3(1f, 0f, 0f), wheelR, 0.05f, p.equipmentDark)
    capsule(wheelC + Vec3(-0.20f, 0f, 0f), wheelC + Vec3(0.20f, 0f, 0f), 0.018f, p.equipment)
    drawHuman3D(pose)
    guide3D(pelvis, chest)
    halo3D((pelvis + chest) * 0.5f + Vec3(0f, -0.06f, 0f), 0.18f)
}

internal fun Renderer3D.sceneCableWoodchopper() {
    val yaw = -0.52f + 1.04f * t
    val handX = -0.44f + 0.84f * t
    val handY = 1.54f - 0.84f * t
    val handZ = 0.24f + 0.16f * sin(t * PI.toFloat())
    val pose = makeStandingPose3D(
        pelvis = Vec3(0f, 0.86f, 0f), torsoYaw = yaw, torsoPitch = 0.08f + 0.20f * t,
        lFoot = Vec3(-0.26f, Human3D.FOOT_H, 0.04f), rFoot = Vec3(0.26f, Human3D.FOOT_H, 0.04f),
        lHandTarget = Vec3(handX, handY, handZ), rHandTarget = Vec3(handX, handY, handZ)
    )
    drawCableTower3D(Vec3(-0.92f, 0f, 0.14f), 1.98f)
    cable3D(Vec3(-0.88f, 1.86f, 0.14f), pose.lHand)
    drawHuman3D(pose)
    guide3D(Vec3(-0.44f, 1.54f, 0.24f), Vec3(0.40f, 0.70f, 0.24f))
    halo3D((pose.pelvis + pose.chest) * 0.5f + Vec3(0f, 0f, 0.10f), 0.18f)
}

// ---------- GYM FULL BODY (4) ----------

internal fun Renderer3D.sceneTrapBarDeadlift() {
    val pelvis = Vec3(0f, 0.88f - 0.26f * t, -0.04f - 0.24f * t)
    val pitch = 0.06f + 0.86f * t
    val spineDir = Vec3(0f, cos(pitch), sin(pitch)).normalized()
    val chest = pelvis + spineDir * Human3D.TORSO
    val handY = (chest.y - 0.54f).coerceAtLeast(0.21f)
    val pose = makeStandingPose3D(
        pelvis = pelvis, torsoPitch = pitch,
        lFoot = Vec3(-0.18f, Human3D.FOOT_H, 0f), rFoot = Vec3(0.18f, Human3D.FOOT_H, 0f),
        lHandTarget = Vec3(-0.30f, handY, 0.02f), rHandTarget = Vec3(0.30f, handY, 0.02f)
    )
    drawHuman3D(pose)
    drawBarbell3D(pose.lHand, pose.rHand, 0.21f)
    guide3D(pose.pelvis, pose.chest)
    guide3D(Vec3(0f, 0f, 0f), Vec3(0f, 1.82f, 0f))
    halo3D(pose.pelvis + Vec3(0f, 0f, -0.10f), 0.18f)
}

internal fun Renderer3D.sceneDbThruster(phase: Float) {
    val squat = when {
        phase < 0.38f -> (1f - cos(phase / 0.38f * PI.toFloat())) / 2f
        phase < 0.62f -> 1f - (1f - cos((phase - 0.38f) / 0.24f * PI.toFloat())) / 2f
        else -> 0f
    }
    val press = when {
        phase < 0.48f -> 0f
        phase < 0.74f -> (1f - cos((phase - 0.48f) / 0.26f * PI.toFloat())) / 2f
        else -> 1f - (1f - cos((phase - 0.74f) / 0.26f * PI.toFloat())) / 2f
    }
    val pelvis = Vec3(0f, 0.88f - 0.35f * squat, -0.22f * squat)
    val pitch = 0.06f + 0.34f * squat
    val spineDir = Vec3(0f, cos(pitch), sin(pitch)).normalized()
    val chest = pelvis + spineDir * Human3D.TORSO
    val handY = chest.y + 0.04f + 0.50f * press
    val pose = makeStandingPose3D(
        pelvis = pelvis, torsoPitch = pitch,
        lFoot = Vec3(-0.20f, Human3D.FOOT_H, 0.02f), rFoot = Vec3(0.20f, Human3D.FOOT_H, 0.02f),
        lHandTarget = Vec3(-0.24f, handY, chest.z + 0.08f * (1f - press)),
        rHandTarget = Vec3(0.24f, handY, chest.z + 0.08f * (1f - press)),
        lElbowPole = Vec3(-0.5f, -0.5f, 0.7f), rElbowPole = Vec3(0.5f, -0.5f, 0.7f)
    )
    drawHuman3D(pose)
    drawDumbbell3D(pose.lHand, Vec3(0f, 0f, 1f), 0.050f)
    drawDumbbell3D(pose.rHand, Vec3(0f, 0f, 1f), 0.050f)
    halo3D(if (press > 0.3f) chest else pelvis, 0.20f)
}

internal fun Renderer3D.sceneKbCleanPress(phase: Float) {
    val hinge = when {
        phase < 0.25f -> (1f - cos(phase / 0.25f * PI.toFloat())) / 2f
        phase < 0.50f -> 1f - (1f - cos((phase - 0.25f) / 0.25f * PI.toFloat())) / 2f
        else -> 0f
    }
    val press = when {
        phase < 0.52f -> 0f
        phase < 0.78f -> (1f - cos((phase - 0.52f) / 0.26f * PI.toFloat())) / 2f
        else -> 1f - (1f - cos((phase - 0.78f) / 0.22f * PI.toFloat())) / 2f
    }
    val pelvis = Vec3(0f, 0.88f - 0.16f * hinge, -0.22f * hinge)
    val pitch = 0.04f + 0.82f * hinge
    val spineDir = Vec3(0f, cos(pitch), sin(pitch)).normalized()
    val chest = pelvis + spineDir * Human3D.TORSO
    val hang = Vec3(0.10f, (chest.y - 0.54f).coerceAtLeast(0.19f), 0.10f)
    val rack = chest + Vec3(0.18f, 0.0f, 0.14f)
    val top = chest + Vec3(0.20f, 0.52f, 0f)
    val rTarget = when {
        phase < 0.25f -> hang
        phase < 0.50f -> hang.lerp(rack, (phase - 0.25f) / 0.25f)
        else -> rack.lerp(top, press)
    }
    val pose = makeStandingPose3D(
        pelvis = pelvis, torsoPitch = pitch,
        lHandTarget = Vec3(-0.32f, pelvis.y - 0.02f, 0f),
        rHandTarget = rTarget,
        rElbowPole = Vec3(0.6f, -0.4f, 0.7f)
    )
    drawHuman3D(pose)
    drawKettlebell3D(pose.rHand)
    halo3D(if (press > 0.3f) pose.rShoulder else pelvis, 0.18f)
}

internal fun Renderer3D.sceneLoadedMarch(phase: Float) {
    val drive = sin(phase * 2f * PI.toFloat())
    val lLift = drive.coerceAtLeast(0f)
    val rLift = (-drive).coerceAtLeast(0f)
    val pose = makeStandingPose3D(
        pelvis = Vec3(0f, 0.88f, 0f),
        lFoot = Vec3(-0.13f, Human3D.FOOT_H + lLift * 0.42f, lLift * 0.30f),
        rFoot = Vec3(0.13f, Human3D.FOOT_H + rLift * 0.42f, rLift * 0.30f),
        lHandTarget = Vec3(-0.30f, 0.82f, 0f), rHandTarget = Vec3(0.30f, 0.82f, 0f)
    )
    drawHuman3D(pose)
    drawDumbbell3D(pose.lHand, Vec3(0f, 0f, 1f), 0.050f)
    drawDumbbell3D(pose.rHand, Vec3(0f, 0f, 1f), 0.050f)
    guide3D(Vec3(0f, 0f, 0f), Vec3(0f, 1.85f, 0f))
    halo3D(pose.pelvis, 0.16f)
}

// ---------- HOME & MOBILITY (20) ----------

internal fun Renderer3D.scenePushUp(isDiamond: Boolean = false) {
    val pitch = 1.24f + 0.24f * t // rigid plank lowering cleanly toward mat
    val lFoot = Vec3(-0.13f, Human3D.FOOT_H, -0.68f)
    val rFoot = Vec3(0.13f, Human3D.FOOT_H, -0.68f)
    val ankleMid = (lFoot + rFoot) * 0.5f
    val bodyDir = Vec3(0f, cos(pitch), sin(pitch)).normalized()
    val pelvis = ankleMid + bodyDir * (Human3D.SHIN + Human3D.THIGH)
    val chest = pelvis + bodyDir * Human3D.TORSO
    val handX = if (isDiamond) 0.07f else 0.28f
    val handZ = ankleMid.z + sin(1.24f) * (Human3D.SHIN + Human3D.THIGH + Human3D.TORSO)
    val lS = chest + Vec3(-Human3D.SHOULDER_HALF_W, 0f, 0f)
    val rS = chest + Vec3(Human3D.SHOULDER_HALF_W, 0f, 0f)
    val (lEl, lH) = solveIk3D(lS, Vec3(-handX, 0.03f, handZ), Human3D.UPPER_ARM, Human3D.FOREARM, Vec3(-0.72f, 0.28f, -0.64f))
    val (rEl, rH) = solveIk3D(rS, Vec3(handX, 0.03f, handZ), Human3D.UPPER_ARM, Human3D.FOREARM, Vec3(0.72f, 0.28f, -0.64f))
    val pose = BodyPose3D(
        pelvis, pelvis + Vec3(-0.115f, 0f, 0f), pelvis + Vec3(0.115f, 0f, 0f),
        (lFoot + pelvis + Vec3(-0.115f, 0f, 0f)) * 0.5f, (rFoot + pelvis + Vec3(0.115f, 0f, 0f)) * 0.5f,
        lFoot, rFoot, lFoot + Vec3(0f, -0.02f, -0.10f), rFoot + Vec3(0f, -0.02f, -0.10f),
        chest, lS, rS, lEl, rEl, lH, rH,
        chest + bodyDir * (Human3D.NECK + Human3D.HEAD_R * 0.85f), Vec3(0f, -1f, 0.25f).normalized(), bodyDir
    )
    drawMat3D(0.46f, 0.96f)
    drawHuman3D(pose)
    guide3D(ankleMid, chest + bodyDir * 0.14f)
    halo3D(if (isDiamond) (lEl + rEl) * 0.5f else chest, 0.18f)
}

internal fun Renderer3D.scenePikePushUp() {
    val pelvis = Vec3(0f, 0.94f, -0.08f)
    val lFoot = Vec3(-0.16f, Human3D.FOOT_H, -0.62f)
    val rFoot = Vec3(0.16f, Human3D.FOOT_H, -0.62f)
    val chest = pelvis + Vec3(0f, -0.34f - 0.16f * t, 0.36f + 0.08f * t)
    val lS = chest + Vec3(-Human3D.SHOULDER_HALF_W, 0f, 0f)
    val rS = chest + Vec3(Human3D.SHOULDER_HALF_W, 0f, 0f)
    val (lEl, lH) = solveIk3D(lS, Vec3(-0.26f, 0.03f, 0.44f), Human3D.UPPER_ARM, Human3D.FOREARM, Vec3(-0.6f, 0.3f, -0.7f))
    val (rEl, rH) = solveIk3D(rS, Vec3(0.26f, 0.03f, 0.44f), Human3D.UPPER_ARM, Human3D.FOREARM, Vec3(0.6f, 0.3f, -0.7f))
    val dir = (chest - pelvis).normalized()
    val pose = BodyPose3D(
        pelvis, pelvis + Vec3(-0.115f, 0f, 0f), pelvis + Vec3(0.115f, 0f, 0f),
        (lFoot + pelvis + Vec3(-0.115f, 0f, 0f)) * 0.5f, (rFoot + pelvis + Vec3(0.115f, 0f, 0f)) * 0.5f,
        lFoot, rFoot, lFoot + Vec3(0f, 0f, 0.14f), rFoot + Vec3(0f, 0f, 0.14f),
        chest, lS, rS, lEl, rEl, lH, rH,
        chest + dir * 0.18f, Vec3(0f, -0.6f, -0.8f).normalized(), dir
    )
    drawMat3D(0.46f, 0.90f)
    drawHuman3D(pose)
    guide3D(pelvis, chest)
    halo3D(chest, 0.18f)
}

internal fun Renderer3D.sceneTowelDoorRow() {
    val anchor = Vec3(0f, 0.96f, 0.72f)
    box3D(Vec3(0f, 0.95f, 0.80f), 0.36f, 0.95f, 0.05f, p.equipment) // doorframe/wall
    val pitch = -0.58f + 0.30f * t
    val ankle = Vec3(0f, Human3D.FOOT_H, 0.58f)
    val bodyDir = Vec3(0f, cos(pitch), sin(pitch)).normalized()
    val pelvis = ankle + bodyDir * (Human3D.SHIN + Human3D.THIGH)
    val chest = pelvis + bodyDir * Human3D.TORSO
    val pose = makeStandingPose3D(
        pelvis = pelvis, torsoPitch = pitch,
        lFoot = Vec3(-0.14f, Human3D.FOOT_H, 0.58f), rFoot = Vec3(0.14f, Human3D.FOOT_H, 0.58f),
        lHandTarget = Vec3(-0.14f, 0.96f, 0.42f), rHandTarget = Vec3(0.14f, 0.96f, 0.42f),
        lElbowPole = Vec3(-0.6f, -0.3f, -0.7f), rElbowPole = Vec3(0.6f, -0.3f, -0.7f)
    )
    capsule(anchor, pose.lHand, 0.022f, p.joint); capsule(anchor, pose.rHand, 0.022f, p.joint)
    drawHuman3D(pose)
    guide3D(ankle, chest)
    halo3D(chest + Vec3(0f, 0f, -0.10f), 0.19f)
}

internal fun Renderer3D.sceneProneSwimmer() {
    val pelvis = Vec3(0f, 0.09f, -0.12f)
    val chest = Vec3(0f, 0.13f + 0.05f * t, 0.36f)
    val ang = 0.25f + 2.55f * t // overhead forward -> swept wide back past hips
    val lS = chest + Vec3(-Human3D.SHOULDER_HALF_W, 0f, 0f)
    val rS = chest + Vec3(Human3D.SHOULDER_HALF_W, 0f, 0f)
    val lH = lS + Vec3(-sin(ang) * 0.44f, 0.06f, cos(ang) * 0.44f)
    val rH = rS + Vec3(sin(ang) * 0.44f, 0.06f, cos(ang) * 0.44f)
    val (lEl, lHand) = solveIk3D(lS, lH, Human3D.UPPER_ARM, Human3D.FOREARM, Vec3(-0.9f, 0.3f, 0f))
    val (rEl, rHand) = solveIk3D(rS, rH, Human3D.UPPER_ARM, Human3D.FOREARM, Vec3(0.9f, 0.3f, 0f))
    val pose = BodyPose3D(
        pelvis, pelvis + Vec3(-0.115f, 0f, 0f), pelvis + Vec3(0.115f, 0f, 0f),
        Vec3(-0.12f, 0.06f, -0.52f), Vec3(0.12f, 0.06f, -0.52f),
        Vec3(-0.12f, 0.05f, -0.92f), Vec3(0.12f, 0.05f, -0.92f),
        Vec3(-0.12f, 0.03f, -1.04f), Vec3(0.12f, 0.03f, -1.04f),
        chest, lS, rS, lEl, rEl, lHand, rHand,
        chest + Vec3(0f, 0.06f, 0.19f), Vec3(0f, -1f, 0.2f).normalized(), Vec3(0f, 0f, 1f)
    )
    drawMat3D(0.52f, 1.08f)
    drawHuman3D(pose)
    halo3D(chest + Vec3(0f, 0.06f, -0.06f), 0.19f)
}

internal fun Renderer3D.sceneWallAngel() {
    box3D(Vec3(0f, 0.95f, -0.24f), 0.64f, 0.95f, 0.04f, p.equipment.copy(alpha = 0.45f)) // wall behind
    val handY = 1.44f + 0.34f * t
    val spread = 0.38f - 0.12f * t
    val pose = makeStandingPose3D(
        pelvis = Vec3(0f, 0.87f, -0.06f),
        lFoot = Vec3(-0.16f, Human3D.FOOT_H, 0.14f), rFoot = Vec3(0.16f, Human3D.FOOT_H, 0.14f),
        lHandTarget = Vec3(-spread, handY, -0.14f), rHandTarget = Vec3(spread, handY, -0.14f),
        lElbowPole = Vec3(-0.9f, -0.35f, -0.3f), rElbowPole = Vec3(0.9f, -0.35f, -0.3f)
    )
    drawHuman3D(pose)
    guide3D(Vec3(0f, 0f, -0.06f), Vec3(0f, 1.85f, -0.06f))
    halo3D(pose.chest + Vec3(0f, 0f, -0.10f), 0.19f)
}

internal fun Renderer3D.sceneBackpackCurl() {
    val curlAng = 0.18f + 2.08f * t
    val handY = 0.86f + 0.44f * t
    val handZ = 0.08f + 0.24f * sin(curlAng)
    val pose = makeStandingPose3D(
        pelvis = Vec3(0f, 0.89f, 0f),
        lHandTarget = Vec3(-0.18f, handY, handZ), rHandTarget = Vec3(0.18f, handY, handZ),
        lElbowPole = Vec3(-0.2f, -0.9f, -0.2f), rElbowPole = Vec3(0.2f, -0.9f, -0.2f)
    )
    drawHuman3D(pose)
    val bagMid = (pose.lHand + pose.rHand) * 0.5f + Vec3(0f, -0.14f, 0.04f)
    box3D(bagMid, 0.13f, 0.14f, 0.08f, p.equipmentDark)
    capsule(pose.lHand, bagMid + Vec3(-0.08f, 0.12f, 0f), 0.015f, p.joint)
    capsule(pose.rHand, bagMid + Vec3(0.08f, 0.12f, 0f), 0.015f, p.joint)
    halo3D((pose.lShoulder + pose.lElbow) * 0.5f, 0.11f)
    halo3D((pose.rShoulder + pose.rElbow) * 0.5f, 0.11f)
}

internal fun Renderer3D.sceneTowelGripSqueeze() {
    val twist = 0.06f * sin(t * PI.toFloat())
    val pose = makeStandingPose3D(
        pelvis = Vec3(0f, 0.89f, 0f),
        lHandTarget = Vec3(-0.18f, 1.12f - twist, 0.34f),
        rHandTarget = Vec3(0.18f, 1.12f + twist, 0.34f),
        lElbowPole = Vec3(-0.7f, -0.6f, -0.3f), rElbowPole = Vec3(0.7f, -0.6f, -0.3f)
    )
    drawHuman3D(pose)
    capsule(pose.lHand, pose.rHand, 0.045f, p.joint)
    halo3D(pose.lHand, 0.10f); halo3D(pose.rHand, 0.10f)
}

internal fun Renderer3D.sceneSplitSquat() {
    val pelvis = Vec3(0f, 0.86f - 0.30f * t, 0f)
    val pose = makeStandingPose3D(
        pelvis = pelvis,
        lFoot = Vec3(-0.14f, Human3D.FOOT_H + 0.04f * t, -0.44f),
        rFoot = Vec3(0.14f, Human3D.FOOT_H, 0.36f),
        lHandTarget = pelvis + Vec3(-0.22f, 0.06f, 0.04f),
        rHandTarget = pelvis + Vec3(0.22f, 0.06f, 0.04f),
        lKneePole = Vec3(-0.1f, -0.3f, 0.9f), rKneePole = Vec3(0.1f, 0.2f, 1f)
    )
    drawHuman3D(pose)
    guide3D(pose.rAnkle, Vec3(pose.rAnkle.x, 1.4f, pose.rAnkle.z))
    halo3D((pose.rHip + pose.rKnee) * 0.5f, 0.15f)
}

internal fun Renderer3D.sceneSingleLegBridge(singleLeg: Boolean = true) {
    val pelvis = Vec3(0f, 0.12f + 0.34f * t, 0.12f)
    val chest = Vec3(0f, 0.10f, -0.38f)
    val lHip = pelvis + Vec3(-Human3D.HIP_HALF_W, 0f, 0f)
    val rHip = pelvis + Vec3(Human3D.HIP_HALF_W, 0f, 0f)
    val (rKnee, rAnkle) = solveIk3D(rHip, Vec3(0.16f, Human3D.FOOT_H, 0.54f), Human3D.THIGH, Human3D.SHIN, Vec3(0.1f, 1f, 0.2f))
    val lKnee: Vec3
    val lAnkle: Vec3
    if (singleLeg) {
        lKnee = lHip + Vec3(0f, Human3D.THIGH * 0.88f, 0.12f)
        lAnkle = lKnee + Vec3(0f, Human3D.SHIN * 0.72f, 0.24f)
    } else {
        val pair = solveIk3D(lHip, Vec3(-0.16f, Human3D.FOOT_H, 0.54f), Human3D.THIGH, Human3D.SHIN, Vec3(-0.1f, 1f, 0.2f))
        lKnee = pair.first; lAnkle = pair.second
    }
    val lS = chest + Vec3(-Human3D.SHOULDER_HALF_W, 0f, 0f)
    val rS = chest + Vec3(Human3D.SHOULDER_HALF_W, 0f, 0f)
    val pose = BodyPose3D(
        pelvis, lHip, rHip, lKnee, rKnee, lAnkle, rAnkle,
        lAnkle + Vec3(0f, 0f, 0.14f), rAnkle + Vec3(0f, 0f, 0.14f),
        chest, lS, rS,
        lS + Vec3(-0.10f, -0.02f, 0.26f), rS + Vec3(0.10f, -0.02f, 0.26f),
        lS + Vec3(-0.12f, -0.04f, 0.50f), rS + Vec3(0.12f, -0.04f, 0.50f),
        chest + Vec3(0f, 0.02f, -0.18f), Vec3(0f, 1f, 0f), Vec3(0f, 0f, -1f)
    )
    drawMat3D(0.46f, 0.96f)
    drawHuman3D(pose)
    guide3D(chest, rKnee)
    halo3D(pelvis, 0.18f)
}

internal fun Renderer3D.sceneLateralLunge() {
    val shiftX = 0.28f * t
    val pelvis = Vec3(shiftX, 0.84f - 0.30f * t, -0.18f * t)
    val pose = makeStandingPose3D(
        pelvis = pelvis, torsoPitch = 0.18f * t,
        lFoot = Vec3(-0.46f, Human3D.FOOT_H, 0f),
        rFoot = Vec3(0.46f, Human3D.FOOT_H, 0f),
        lHandTarget = pelvis + Vec3(-0.08f, 0.32f, 0.30f),
        rHandTarget = pelvis + Vec3(0.08f, 0.32f, 0.30f),
        lKneePole = Vec3(-0.2f, 0.1f, 1f), rKneePole = Vec3(0.45f, 0.1f, 1f)
    )
    drawHuman3D(pose)
    guide3D(pose.rAnkle, Vec3(pose.rAnkle.x, 1.35f, 0f))
    halo3D((pose.rHip + pose.rKnee) * 0.5f, 0.16f)
}

internal fun Renderer3D.sceneSidePlank() {
    // Stacked sideways facing +Z!
    val feet = Vec3(-0.66f, 0.08f, 0f)
    val pelvis = Vec3(-0.04f, 0.30f, 0f)
    val chest = Vec3(0.46f, 0.44f, 0f)
    val rShoulder = chest + Vec3(0f, -0.14f, 0f)
    val lShoulder = chest + Vec3(0f, 0.14f, 0f)
    val rElbow = Vec3(rShoulder.x, 0.04f, 0f)
    val rHand = Vec3(rShoulder.x, 0.04f, 0.28f)
    val lElbow = lShoulder + Vec3(0f, 0.28f, 0f)
    val lHand = lElbow + Vec3(0f, 0.26f, 0f)
    val pose = BodyPose3D(
        pelvis, pelvis + Vec3(0f, 0.09f, 0f), pelvis + Vec3(0f, -0.09f, 0f),
        Vec3(-0.34f, 0.18f, 0f), Vec3(-0.34f, 0.16f, 0f),
        feet + Vec3(0f, 0.04f, 0f), feet,
        feet + Vec3(0f, 0.04f, 0.14f), feet + Vec3(0f, 0f, 0.14f),
        chest, lShoulder, rShoulder, lElbow, rElbow, lHand, rHand,
        chest + Vec3(0.18f, 0.04f, 0f), Vec3(0f, 0f, 1f), Vec3(1f, 0.2f, 0f).normalized()
    )
    drawMat3D(0.96f, 0.42f)
    drawHuman3D(pose)
    guide3D(feet, chest)
    halo3D(pelvis, 0.18f)
}

internal fun Renderer3D.sceneHollowTuckHold() {
    val pelvis = Vec3(0f, 0.09f, 0.04f)
    val chest = Vec3(0f, 0.25f, -0.44f)
    val lHip = pelvis + Vec3(-0.115f, 0f, 0f); val rHip = pelvis + Vec3(0.115f, 0f, 0f)
    val lKnee = lHip + Vec3(0f, 0.40f, 0.06f); val rKnee = rHip + Vec3(0f, 0.40f, 0.06f)
    val lAnkle = lKnee + Vec3(0f, 0.02f, 0.36f); val rAnkle = rKnee + Vec3(0f, 0.02f, 0.36f)
    val lS = chest + Vec3(-0.20f, 0f, 0f); val rS = chest + Vec3(0.20f, 0f, 0f)
    val pose = BodyPose3D(
        pelvis, lHip, rHip, lKnee, rKnee, lAnkle, rAnkle,
        lAnkle + Vec3(0f, 0.08f, 0.10f), rAnkle + Vec3(0f, 0.08f, 0.10f),
        chest, lS, rS,
        lS + Vec3(0f, 0f, 0.28f), rS + Vec3(0f, 0f, 0.28f),
        lS + Vec3(0f, 0.02f, 0.54f), rS + Vec3(0f, 0.02f, 0.54f),
        chest + Vec3(0f, 0.10f, -0.14f), Vec3(0f, 0.8f, 0.6f).normalized(), Vec3(0f, 0.3f, -1f).normalized()
    )
    drawMat3D(0.46f, 0.96f)
    drawHuman3D(pose)
    guide3D(Vec3(0f, 0.04f, -0.32f), Vec3(0f, 0.04f, 0.28f))
    halo3D((pelvis + chest) * 0.5f, 0.18f)
}

internal fun Renderer3D.sceneSlowBicycle(phase: Float) {
    val cycle = sin(phase * 2f * PI.toFloat())
    val lDrive = (cycle + 1f) * 0.5f
    val rDrive = 1f - lDrive
    val pelvis = Vec3(0f, 0.09f, 0.04f)
    val chest = Vec3(0f, 0.26f, -0.44f)
    val lHip = pelvis + Vec3(-0.115f, 0f, 0f); val rHip = pelvis + Vec3(0.115f, 0f, 0f)
    val lKnee = lHip + Vec3(0f, 0.18f + 0.24f * lDrive, 0.34f - 0.32f * lDrive)
    val rKnee = rHip + Vec3(0f, 0.18f + 0.24f * rDrive, 0.34f - 0.32f * rDrive)
    val lAnkle = lKnee + Vec3(0f, 0.02f, 0.38f - 0.12f * lDrive)
    val rAnkle = rKnee + Vec3(0f, 0.02f, 0.38f - 0.12f * rDrive)
    val twist = cycle * 0.26f
    val rAxis = Vec3(cos(twist), 0f, sin(twist)).normalized()
    val lS = chest - rAxis * Human3D.SHOULDER_HALF_W; val rS = chest + rAxis * Human3D.SHOULDER_HALF_W
    val headC = chest + Vec3(0f, 0.11f, -0.14f)
    val pose = BodyPose3D(
        pelvis, lHip, rHip, lKnee, rKnee, lAnkle, rAnkle,
        lAnkle + Vec3(0f, 0.06f, 0.10f), rAnkle + Vec3(0f, 0.06f, 0.10f),
        chest, lS, rS,
        lS + Vec3(-0.14f, 0.14f, 0.10f), rS + Vec3(0.14f, 0.14f, 0.10f),
        headC + Vec3(-0.10f, 0.04f, 0f), headC + Vec3(0.10f, 0.04f, 0f),
        headC, Vec3(0f, 0.8f, 0.6f).normalized(), Vec3(0f, 0.3f, -1f).normalized()
    )
    drawMat3D(0.46f, 0.98f)
    drawHuman3D(pose)
    halo3D((pelvis + chest) * 0.5f, 0.18f)
}

internal fun Renderer3D.sceneBearShoulderTap() {
    val pelvis = Vec3(0f, 0.46f, -0.22f)
    val chest = Vec3(0f, 0.46f, 0.28f)
    val lS = chest + Vec3(-Human3D.SHOULDER_HALF_W, 0f, 0f)
    val rS = chest + Vec3(Human3D.SHOULDER_HALF_W, 0f, 0f)
    val rTarget = Vec3(0.20f - 0.32f * t, 0.04f + 0.42f * t, 0.28f)
    val (rEl, rH) = solveIk3D(rS, rTarget, Human3D.UPPER_ARM, Human3D.FOREARM, Vec3(0.7f, -0.2f, -0.6f))
    val pose = BodyPose3D(
        pelvis, pelvis + Vec3(-0.115f, 0f, 0f), pelvis + Vec3(0.115f, 0f, 0f),
        Vec3(-0.12f, 0.12f, -0.22f), Vec3(0.12f, 0.12f, -0.22f),
        Vec3(-0.12f, 0.04f, -0.62f), Vec3(0.12f, 0.04f, -0.62f),
        Vec3(-0.12f, 0.03f, -0.72f), Vec3(0.12f, 0.03f, -0.72f),
        chest, lS, rS,
        Vec3(-0.20f, 0.24f, 0.28f), rEl, Vec3(-0.20f, 0.03f, 0.28f), rH,
        chest + Vec3(0f, 0.02f, 0.18f), Vec3(0f, -1f, 0.25f).normalized(), Vec3(0f, 0f, 1f)
    )
    drawMat3D(0.46f, 0.94f)
    drawHuman3D(pose)
    guide3D(pelvis, chest)
    halo3D(pelvis, 0.17f)
}

internal fun Renderer3D.sceneStepBackBurpee(phase: Float) {
    when {
        phase < 0.28f -> {
            val f = phase / 0.28f
            val pelvis = Vec3(0f, 0.88f - 0.34f * f, -0.18f * f)
            drawHuman3D(makeStandingPose3D(pelvis, torsoPitch = 0.05f + 0.90f * f,
                lHandTarget = Vec3(-0.22f, 1.38f * (1f - f) + 0.04f * f, 0.36f * f),
                rHandTarget = Vec3(0.22f, 1.38f * (1f - f) + 0.04f * f, 0.36f * f)))
        }
        phase < 0.56f -> scenePushUp(false)
        phase < 0.80f -> {
            val f = (phase - 0.56f) / 0.24f
            val pelvis = Vec3(0f, 0.54f + 0.34f * f, -0.18f * (1f - f))
            drawHuman3D(makeStandingPose3D(pelvis, torsoPitch = 0.90f * (1f - f),
                lHandTarget = Vec3(-0.22f, 0.04f + 1.38f * f, 0.36f * (1f - f)),
                rHandTarget = Vec3(0.22f, 0.04f + 1.38f * f, 0.36f * (1f - f))))
        }
        else -> {
            val f = (phase - 0.80f) / 0.20f
            drawHuman3D(makeStandingPose3D(Vec3(0f, 0.88f, 0f),
                lHandTarget = Vec3(-0.20f, 1.44f + 0.44f * sin(f * PI.toFloat()), 0f),
                rHandTarget = Vec3(0.20f, 1.44f + 0.44f * sin(f * PI.toFloat()), 0f)))
        }
    }
    drawMat3D(0.46f, 0.96f)
}

internal fun Renderer3D.sceneHighKneeJack(phase: Float) {
    val drive = sin(phase * 2f * PI.toFloat())
    val lLift = drive.coerceAtLeast(0f); val rLift = (-drive).coerceAtLeast(0f)
    val pose = makeStandingPose3D(
        pelvis = Vec3(0f, 0.88f + 0.05f * abs(drive), 0f),
        lFoot = Vec3(-0.14f, Human3D.FOOT_H + lLift * 0.44f, lLift * 0.28f),
        rFoot = Vec3(0.14f, Human3D.FOOT_H + rLift * 0.44f, rLift * 0.28f),
        lHandTarget = Vec3(-0.26f, 1.12f + rLift * 0.62f, 0.22f),
        rHandTarget = Vec3(0.26f, 1.12f + lLift * 0.62f, 0.22f)
    )
    drawHuman3D(pose)
    halo3D(pose.pelvis, 0.16f)
}

internal fun Renderer3D.sceneThreadNeedle() {
    val pelvis = Vec3(0f, 0.44f, -0.22f)
    val chest = Vec3(0f, 0.44f, 0.28f)
    val rAng = -0.35f + 2.65f * t // opens skyward on right -> threads cleanly under chest left!
    val rS = chest + Vec3(Human3D.SHOULDER_HALF_W, 0f, 0f)
    val rHandTarget = Vec3(
        if (t < 0.5f) 0.54f * (1f - t * 2f) + 0.20f * (t * 2f) else -0.44f * ((t - 0.5f) * 2f),
        if (t < 0.5f) 1.00f * (1f - t * 2f) + 0.44f * (t * 2f) else 0.12f,
        0.28f
    )
    val (rEl, rH) = solveIk3D(rS, rHandTarget, Human3D.UPPER_ARM, Human3D.FOREARM, Vec3(0.6f, 0.3f, 0.2f))
    val pose = BodyPose3D(
        pelvis, pelvis + Vec3(-0.115f, 0f, 0f), pelvis + Vec3(0.115f, 0f, 0f),
        Vec3(-0.12f, 0.04f, -0.22f), Vec3(0.12f, 0.04f, -0.22f),
        Vec3(-0.12f, 0.04f, -0.62f), Vec3(0.12f, 0.04f, -0.62f),
        Vec3(-0.12f, 0.03f, -0.72f), Vec3(0.12f, 0.03f, -0.72f),
        chest, chest + Vec3(-0.20f, 0f, 0f), rS,
        Vec3(-0.20f, 0.24f, 0.28f), rEl, Vec3(-0.20f, 0.03f, 0.28f), rH,
        chest + Vec3(0f, 0.04f, 0.18f), Vec3(0.5f - t, -0.5f, 0.4f).normalized(), Vec3(0f, 0f, 1f)
    )
    drawMat3D(0.48f, 0.94f)
    drawHuman3D(pose)
    halo3D(chest, 0.18f, p.guideGood)
    @Suppress("UNUSED_VARIABLE") val _u = rAng
}

internal fun Renderer3D.scene9090HipFlow() {
    val sway = (t * 2f - 1f) // -1 left -> +1 right
    val pelvis = Vec3(0f, 0.10f, 0f)
    val chest = Vec3(0f, 0.56f, -0.06f)
    val lKnee = Vec3(-0.26f + sway * 0.26f, 0.28f - abs(sway) * 0.16f, 0.34f)
    val rKnee = Vec3(0.26f + sway * 0.26f, 0.28f - abs(sway) * 0.16f, 0.34f)
    val lAnkle = lKnee + Vec3(-0.24f + sway * 0.08f, -0.10f, -0.12f * (1f - sway))
    val rAnkle = rKnee + Vec3(0.24f + sway * 0.08f, -0.10f, -0.12f * (1f + sway))
    val lS = chest + Vec3(-Human3D.SHOULDER_HALF_W, 0f, 0f)
    val rS = chest + Vec3(Human3D.SHOULDER_HALF_W, 0f, 0f)
    val pose = BodyPose3D(
        pelvis, pelvis + Vec3(-0.115f, 0f, 0f), pelvis + Vec3(0.115f, 0f, 0f),
        lKnee, rKnee, lAnkle, rAnkle,
        lAnkle + Vec3(-0.08f, 0f, 0.06f), rAnkle + Vec3(0.08f, 0f, 0.06f),
        chest, lS, rS,
        lS + Vec3(-0.08f, -0.22f, -0.18f), rS + Vec3(0.08f, -0.22f, -0.18f),
        Vec3(-0.28f, 0.03f, -0.34f), Vec3(0.28f, 0.03f, -0.34f),
        chest + Vec3(0f, Human3D.NECK + Human3D.HEAD_R * 0.9f, 0f), Vec3(0f, 0f, 1f), Vec3(0f, 1f, 0f)
    )
    drawMat3D(0.62f, 0.68f)
    drawHuman3D(pose)
    guide3D(pelvis, chest)
    halo3D(pelvis, 0.19f, p.guideGood)
}

// ---------- Additional 3D Archetype Fallbacks ----------

internal fun Renderer3D.scenePlank3D() {
    val lFoot = Vec3(-0.13f, Human3D.FOOT_H, -0.68f)
    val rFoot = Vec3(0.13f, Human3D.FOOT_H, -0.68f)
    val pelvis = Vec3(0f, 0.28f, -0.02f)
    val chest = Vec3(0f, 0.34f, 0.46f)
    val lS = chest + Vec3(-0.20f, 0f, 0f); val rS = chest + Vec3(0.20f, 0f, 0f)
    val pose = BodyPose3D(
        pelvis, pelvis + Vec3(-0.115f, 0f, 0f), pelvis + Vec3(0.115f, 0f, 0f),
        (lFoot + pelvis + Vec3(-0.115f, 0f, 0f)) * 0.5f, (rFoot + pelvis + Vec3(0.115f, 0f, 0f)) * 0.5f,
        lFoot, rFoot, lFoot + Vec3(0f, -0.02f, -0.10f), rFoot + Vec3(0f, -0.02f, -0.10f),
        chest, lS, rS,
        Vec3(-0.20f, 0.04f, 0.46f), Vec3(0.20f, 0.04f, 0.46f),
        Vec3(-0.18f, 0.04f, 0.72f), Vec3(0.18f, 0.04f, 0.72f),
        chest + Vec3(0f, 0.04f, 0.18f), Vec3(0f, -1f, 0.2f).normalized(), Vec3(0f, 0f, 1f)
    )
    drawMat3D(0.46f, 0.98f); drawHuman3D(pose); guide3D(Vec3(0f, 0.06f, -0.68f), chest); halo3D(pelvis, 0.18f)
}

internal fun Renderer3D.sceneCatCow3D() {
    val curve = (2f * t - 1f) * 0.14f
    val pelvis = Vec3(0f, 0.44f, -0.22f)
    val chest = Vec3(0f, 0.44f + curve * 0.4f, 0.28f)
    val lS = chest + Vec3(-0.20f, 0f, 0f); val rS = chest + Vec3(0.20f, 0f, 0f)
    val pose = BodyPose3D(
        pelvis, pelvis + Vec3(-0.115f, 0f, 0f), pelvis + Vec3(0.115f, 0f, 0f),
        Vec3(-0.12f, 0.04f, -0.22f), Vec3(0.12f, 0.04f, -0.22f),
        Vec3(-0.12f, 0.04f, -0.62f), Vec3(0.12f, 0.04f, -0.62f),
        Vec3(-0.12f, 0.03f, -0.72f), Vec3(0.12f, 0.03f, -0.72f),
        chest, lS, rS,
        Vec3(-0.20f, 0.24f, 0.28f), Vec3(0.20f, 0.24f, 0.28f),
        Vec3(-0.20f, 0.03f, 0.28f), Vec3(0.20f, 0.03f, 0.28f),
        chest + Vec3(0f, 0.02f - curve * 0.5f, 0.18f), Vec3(0f, -curve * 2f, 1f).normalized(), Vec3(0f, 1f, 0f)
    )
    drawMat3D(0.46f, 0.94f); drawHuman3D(pose); halo3D(Vec3(0f, 0.44f + curve, 0.04f), 0.18f, p.guideGood)
}

internal fun Renderer3D.sceneJumpingJack3D() {
    val hop = 0.08f * sin(t * PI.toFloat())
    val spread = 0.14f + 0.34f * t
    val ang = 0.25f + 2.45f * t
    val pose = makeStandingPose3D(
        pelvis = Vec3(0f, 0.88f + hop, 0f),
        lFoot = Vec3(-spread, Human3D.FOOT_H + hop, 0f), rFoot = Vec3(spread, Human3D.FOOT_H + hop, 0f),
        lHandTarget = Vec3(-0.20f - sin(ang) * 0.46f, 1.36f - cos(ang) * 0.46f + hop, 0f),
        rHandTarget = Vec3(0.20f + sin(ang) * 0.46f, 1.36f - cos(ang) * 0.46f + hop, 0f)
    )
    drawHuman3D(pose); halo3D(pose.chest, 0.20f)
}
