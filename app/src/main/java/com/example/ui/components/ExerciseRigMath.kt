package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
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

internal class RigCanvas(
    private val scope: DrawScope,
    val p: RigPalette,
    val w: Float,
    val h: Float,
    val t: Float
) {
    val floorY: Float = h * 0.84f
    val u: Float = minOf(w * 0.42f, h * 0.80f)
    val shin: Float = 0.255f * u
    val thigh: Float = 0.255f * u
    val torso: Float = 0.285f * u
    val upperArm: Float = 0.165f * u
    val forearm: Float = 0.155f * u
    val headR: Float = 0.072f * u
    val bodyW: Float = 0.048f * u
    val limbW: Float = 0.036f * u
    val guideDash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)

    fun solveIk(root: Offset, target: Offset, l1: Float, l2: Float, bendSign: Float): Offset {
        val dx = target.x - root.x
        val dy = target.y - root.y
        val minD = kotlin.math.abs(l1 - l2) + 0.5f
        val maxD = (l1 + l2) - 0.5f
        val rawD = hypot(dx, dy)
        val d = rawD.coerceIn(minD, maxD)
        val nx = if (rawD > 0.001f) dx / rawD else 0f
        val ny = if (rawD > 0.001f) dy / rawD else 1f
        val a = (l1 * l1 - l2 * l2 + d * d) / (2f * d)
        val hVal = sqrt((l1 * l1 - a * a).coerceAtLeast(0f))
        val mx = root.x + a * nx
        val my = root.y + a * ny
        val px = -ny
        val py = nx
        return Offset(mx + bendSign * hVal * px, my + bendSign * hVal * py)
    }

    fun pointAlong(origin: Offset, angleRad: Float, len: Float): Offset =
        Offset(origin.x + cos(angleRad) * len, origin.y + sin(angleRad) * len)

    fun limb(a: Offset, b: Offset, color: Color = p.body, width: Float = limbW) = with(scope) {
        drawLine(color = color, start = a, end = b, strokeWidth = width, cap = StrokeCap.Round)
    }

    fun farLimb(a: Offset, b: Offset, width: Float = limbW * 0.90f) =
        limb(a, b, p.bodyBack, width)

    fun torso(hip: Offset, shoulder: Offset) =
        limb(hip, shoulder, p.body, bodyW)

    fun joint(center: Offset, radius: Float = 0.024f * u, color: Color = p.joint) = with(scope) {
        drawCircle(color = p.propFill, radius = radius * 1.25f, center = center)
        drawCircle(color = color, radius = radius, center = center)
    }

    fun halo(center: Offset, radius: Float = 0.095f * u, color: Color = p.accent) = with(scope) {
        drawCircle(
            color = color.copy(alpha = 0.20f + 0.18f * t),
            radius = radius * (0.95f + 0.22f * t),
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
            color = p.joint.copy(alpha = 0.6f),
            radius = headR,
            center = center,
            style = Stroke(width = 1.6.dp.toPx())
        )
        // Subtle directional eye indicator showing safe neutral gaze
        if (faceDir != 0f) {
            drawCircle(
                color = p.eye,
                radius = headR * 0.16f,
                center = Offset(center.x + faceDir * headR * 0.42f, center.y - headR * 0.10f)
            )
        }
    }

    fun foot(ankle: Offset, dir: Float = 1f, len: Float = 0.088f * u, color: Color = p.body) = with(scope) {
        drawLine(
            color = color,
            start = Offset(ankle.x - dir * len * 0.22f, ankle.y),
            end = Offset(ankle.x + dir * len * 0.78f, ankle.y),
            strokeWidth = limbW * 0.85f,
            cap = StrokeCap.Round
        )
    }

    fun guideLine(a: Offset, b: Offset, color: Color = p.guideGood, widthDp: Float = 2f) = with(scope) {
        drawLine(
            color = color.copy(alpha = 0.72f),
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
        drawCircle(color = p.joint, radius = radius * 0.42f, center = center)
    }

    fun barbellPlate(center: Offset, radius: Float = 0.068f * u) = with(scope) {
        drawCircle(color = p.equipment, radius = radius, center = center)
        drawCircle(color = p.body.copy(alpha = 0.65f), radius = radius * 0.72f, center = center, style = Stroke(width = 1.6.dp.toPx()))
        drawCircle(color = p.joint, radius = radius * 0.24f, center = center)
    }

    fun kettlebell(handleCenter: Offset) = with(scope) {
        val r = 0.048f * u
        drawCircle(
            color = p.equipment,
            radius = r * 0.55f,
            center = Offset(handleCenter.x, handleCenter.y + r * 0.1f),
            style = Stroke(width = 2.5.dp.toPx())
        )
        drawCircle(color = p.equipment, radius = r, center = Offset(handleCenter.x, handleCenter.y + r * 1.15f))
    }

    fun mat(startX: Float, endX: Float) = with(scope) {
        drawRoundRect(
            color = p.joint.copy(alpha = 0.18f),
            topLeft = Offset(startX, floorY - 3.dp.toPx()),
            size = Size(endX - startX, 5.dp.toPx()),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
        )
    }
}
