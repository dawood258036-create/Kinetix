package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt

internal data class RigPalette(
    val body: Color,
    val bodyBack: Color,
    val joint: Color,
    val accent: Color,
    val equipment: Color,
    val guideGood: Color,
    val floor: Color,
    val eye: Color,
    val propFill: Color
)

/**
 * Strictly self-consistent anatomical coordinate system.
 * Every bone length AND every anchor point in every drawing is derived from (cx, floorY)
 * in multiples of [u] — never mixed with raw screen width fractions — so skeletons stay
 * perfectly proportioned with zero stretching on phones, foldables, and tablets alike.
 */
internal class RigCanvas(
    val scope: DrawScope,
    val p: RigPalette,
    val w: Float,
    val h: Float,
    val t: Float,
    val zoom: Float = 1f
) {
    val cx: Float = w * 0.50f
    val floorY: Float = h * 0.85f
    // Standing reach (shin+thigh+torso+overhead arm) is ~1.12u; floor span is ~0.82u.
    // Sizing u from both bounds keeps every standing, overhead, and floor pose comfortably framed.
    val u: Float = minOf(w * 0.54f, h * 0.69f) * zoom

    val shin: Float = 0.255f * u
    val thigh: Float = 0.255f * u
    val torso: Float = 0.285f * u
    val upperArm: Float = 0.165f * u
    val forearm: Float = 0.155f * u
    val headR: Float = 0.068f * u
    val bodyW: Float = 0.048f * u
    val limbW: Float = 0.035f * u
    val guideDash = PathEffect.dashPathEffect(floatArrayOf(9f, 7f), 0f)

    fun withZoom(factor: Float): RigCanvas = RigCanvas(scope, p, w, h, t, factor)

    /**
     * Analytical 2-bone IK that returns BOTH the solved middle joint AND the clamped target,
     * guaranteeing bones keep exact rigid lengths l1 and l2 even near full extension.
     */
    fun solveIkPair(
        root: Offset,
        target: Offset,
        l1: Float,
        l2: Float,
        bendSign: Float
    ): Pair<Offset, Offset> {
        val dx = target.x - root.x
        val dy = target.y - root.y
        val minD = abs(l1 - l2) + 0.5f
        val maxD = (l1 + l2) - 0.5f
        val rawD = hypot(dx, dy)
        val d = rawD.coerceIn(minD, maxD)
        val nx = if (rawD > 0.001f) dx / rawD else 0f
        val ny = if (rawD > 0.001f) dy / rawD else 1f
        val clampedTarget = Offset(root.x + nx * d, root.y + ny * d)
        val a = (l1 * l1 - l2 * l2 + d * d) / (2f * d)
        val hVal = sqrt((l1 * l1 - a * a).coerceAtLeast(0f))
        val mx = root.x + a * nx
        val my = root.y + a * ny
        val px = -ny
        val py = nx
        val mid = Offset(mx + bendSign * hVal * px, my + bendSign * hVal * py)
        return mid to clampedTarget
    }

    fun solveIk(root: Offset, target: Offset, l1: Float, l2: Float, bendSign: Float): Offset =
        solveIkPair(root, target, l1, l2, bendSign).first

    fun pointAlong(origin: Offset, angleRad: Float, len: Float): Offset =
        Offset(origin.x + cos(angleRad) * len, origin.y + sin(angleRad) * len)

    fun limb(a: Offset, b: Offset, color: Color = p.body, width: Float = limbW) = with(scope) {
        drawLine(color = color, start = a, end = b, strokeWidth = width, cap = StrokeCap.Round)
    }

    fun farLimb(a: Offset, b: Offset, width: Float = limbW * 0.88f) =
        limb(a, b, p.bodyBack, width)

    fun torso(hip: Offset, shoulder: Offset) =
        limb(hip, shoulder, p.body, bodyW)

    fun spineCurve(hip: Offset, control: Offset, shoulder: Offset) = with(scope) {
        val path = Path().apply {
            moveTo(hip.x, hip.y)
            quadraticTo(control.x, control.y, shoulder.x, shoulder.y)
        }
        drawPath(
            path = path,
            color = p.body,
            style = Stroke(width = bodyW, cap = StrokeCap.Round)
        )
    }

    fun joint(center: Offset, radius: Float = 0.023f * u, color: Color = p.joint) = with(scope) {
        drawCircle(color = p.propFill, radius = radius * 1.28f, center = center)
        drawCircle(color = color, radius = radius, center = center)
    }

    fun halo(center: Offset, radius: Float = 0.085f * u, color: Color = p.accent) = with(scope) {
        drawCircle(
            color = color.copy(alpha = 0.20f + 0.16f * t),
            radius = radius * (0.95f + 0.18f * t),
            center = center
        )
    }

    fun headFromTorso(hip: Offset, shoulder: Offset, faceDir: Float = 1f) {
        val angle = atan2(shoulder.y - hip.y, shoulder.x - hip.x)
        val center = Offset(
            shoulder.x + cos(angle) * (headR * 1.48f),
            shoulder.y + sin(angle) * (headR * 1.48f)
        )
        head(center, faceDir)
    }

    fun head(center: Offset, faceDir: Float = 1f) = with(scope) {
        drawCircle(color = p.body, radius = headR, center = center)
        drawCircle(
            color = p.joint.copy(alpha = 0.62f),
            radius = headR,
            center = center,
            style = Stroke(width = 1.6.dp.toPx())
        )
        if (faceDir != 0f) {
            drawCircle(
                color = p.eye,
                radius = headR * 0.17f,
                center = Offset(center.x + faceDir * headR * 0.42f, center.y - headR * 0.10f)
            )
        }
    }

    fun foot(ankle: Offset, dir: Float = 1f, len: Float = 0.085f * u, color: Color = p.body) = with(scope) {
        drawLine(
            color = color,
            start = Offset(ankle.x - dir * len * 0.22f, ankle.y),
            end = Offset(ankle.x + dir * len * 0.78f, ankle.y),
            strokeWidth = limbW * 0.84f,
            cap = StrokeCap.Round
        )
    }

    fun guideLine(a: Offset, b: Offset, color: Color = p.guideGood, widthDp: Float = 1.8f) = with(scope) {
        drawLine(
            color = color.copy(alpha = 0.68f),
            start = a,
            end = b,
            strokeWidth = widthDp.dp.toPx(),
            pathEffect = guideDash,
            cap = StrokeCap.Round
        )
    }

    fun equipmentBox(topLeft: Offset, size: Size, color: Color = p.equipment) = with(scope) {
        drawRoundRect(
            color = color,
            topLeft = topLeft,
            size = size,
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
        )
    }

    fun dumbbell(center: Offset, radius: Float = 0.036f * u) = with(scope) {
        drawCircle(color = p.equipment, radius = radius, center = center)
        drawCircle(color = p.joint, radius = radius * 0.40f, center = center)
    }

    /** Draws a dumbbell oriented cleanly along [angleRad] (handle perpendicular to heads). */
    fun angledDumbbell(center: Offset, angleRad: Float, len: Float = 0.075f * u) = with(scope) {
        val half = len * 0.5f
        val endA = Offset(center.x - cos(angleRad) * half, center.y - sin(angleRad) * half)
        val endB = Offset(center.x + cos(angleRad) * half, center.y + sin(angleRad) * half)
        limb(endA, endB, p.equipment, 0.018f * u)
        drawCircle(color = p.equipment, radius = 0.025f * u, center = endA)
        drawCircle(color = p.equipment, radius = 0.025f * u, center = endB)
        drawCircle(color = p.joint, radius = 0.010f * u, center = center)
    }

    fun barbellPlate(center: Offset, radius: Float = 0.068f * u) = with(scope) {
        drawCircle(color = p.equipment, radius = radius, center = center)
        drawCircle(
            color = p.body.copy(alpha = 0.65f),
            radius = radius * 0.72f,
            center = center,
            style = Stroke(width = 1.6.dp.toPx())
        )
        drawCircle(color = p.joint, radius = radius * 0.24f, center = center)
    }

    fun barbellFront(leftHand: Offset, rightHand: Offset, plateRadius: Float = 0.064f * u) = with(scope) {
        val dx = rightHand.x - leftHand.x
        val dy = rightHand.y - leftHand.y
        val len = hypot(dx, dy).coerceAtLeast(1f)
        val nx = dx / len
        val ny = dy / len
        val ext = 0.14f * u
        val barA = Offset(leftHand.x - nx * ext, leftHand.y - ny * ext)
        val barB = Offset(rightHand.x + nx * ext, rightHand.y + ny * ext)
        limb(barA, barB, p.equipment, 0.018f * u)
        val plateL = Offset(barA.x + nx * 0.03f * u, barA.y + ny * 0.03f * u)
        val plateR = Offset(barB.x - nx * 0.03f * u, barB.y - ny * 0.03f * u)
        val px = -ny
        val py = nx
        limb(Offset(plateL.x - px * plateRadius, plateL.y - py * plateRadius), Offset(plateL.x + px * plateRadius, plateL.y + py * plateRadius), p.equipment, 0.030f * u)
        limb(Offset(plateR.x - px * plateRadius, plateR.y - py * plateRadius), Offset(plateR.x + px * plateRadius, plateR.y + py * plateRadius), p.equipment, 0.030f * u)
    }

    fun kettlebell(handleCenter: Offset) = with(scope) {
        val r = 0.044f * u
        drawCircle(
            color = p.equipment,
            radius = r * 0.56f,
            center = Offset(handleCenter.x, handleCenter.y + r * 0.08f),
            style = Stroke(width = 2.4.dp.toPx())
        )
        drawCircle(color = p.equipment, radius = r, center = Offset(handleCenter.x, handleCenter.y + r * 1.12f))
    }

    fun abWheel(center: Offset, radius: Float = 0.046f * u) = with(scope) {
        drawCircle(color = p.equipment, radius = radius, center = center)
        drawCircle(color = p.propFill, radius = radius * 0.45f, center = center)
        drawCircle(color = p.joint, radius = radius * 0.22f, center = center)
    }

    fun towelRoll(a: Offset, b: Offset) = with(scope) {
        limb(a, b, p.joint.copy(alpha = 0.85f), 0.042f * u)
        limb(a, b, p.equipment.copy(alpha = 0.35f), 0.016f * u)
    }

    fun cableLine(anchor: Offset, hand: Offset) =
        limb(anchor, hand, p.equipment, 0.013f * u)

    fun mat(halfWidth: Float = 0.48f * u) = with(scope) {
        drawRoundRect(
            color = p.joint.copy(alpha = 0.16f),
            topLeft = Offset(cx - halfWidth, floorY - 3.dp.toPx()),
            size = Size(halfWidth * 2f, 5.dp.toPx()),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
        )
    }

    fun flatBench(leftX: Float, rightX: Float, topY: Float) {
        val padH = 0.042f * u
        limb(Offset(leftX, topY + padH * 0.5f), Offset(rightX, topY + padH * 0.5f), p.equipment, padH)
        limb(Offset(leftX + 0.06f * u, topY + padH * 0.5f), Offset(leftX + 0.06f * u, floorY), p.equipment, 0.030f * u)
        limb(Offset(rightX - 0.06f * u, topY + padH * 0.5f), Offset(rightX - 0.06f * u, floorY), p.equipment, 0.030f * u)
    }

    fun inclineBench(hipSeat: Offset, shoulderBack: Offset) {
        val padOffset = 0.034f * u
        val a = Offset(hipSeat.x + 0.06f * u, hipSeat.y + padOffset)
        val b = Offset(shoulderBack.x - 0.05f * u, shoulderBack.y + padOffset)
        limb(a, b, p.equipment, 0.042f * u)
        limb(Offset(a.x - 0.02f * u, a.y), Offset(a.x - 0.02f * u, floorY), p.equipment, 0.030f * u)
        limb(Offset(b.x + 0.04f * u, b.y), Offset(b.x + 0.04f * u, floorY), p.equipment, 0.030f * u)
    }
}
