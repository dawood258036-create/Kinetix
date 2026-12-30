package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Right-handed 3D world vector in meters:
 *   +X = athlete's right
 *   +Y = up (floor is y = 0)
 *   +Z = athlete's front (facing viewer at yaw = 0°)
 */
internal data class Vec3(val x: Float, val y: Float, val z: Float) {
    operator fun plus(o: Vec3) = Vec3(x + o.x, y + o.y, z + o.z)
    operator fun minus(o: Vec3) = Vec3(x - o.x, y - o.y, z - o.z)
    operator fun unaryMinus() = Vec3(-x, -y, -z)
    operator fun times(s: Float) = Vec3(x * s, y * s, z * s)
    fun dot(o: Vec3) = x * o.x + y * o.y + z * o.z
    fun cross(o: Vec3) = Vec3(
        y * o.z - z * o.y,
        z * o.x - x * o.z,
        x * o.y - y * o.x
    )
    fun length(): Float = sqrt(x * x + y * y + z * z)
    fun normalized(): Vec3 {
        val len = length()
        return if (len > 1e-5f) Vec3(x / len, y / len, z / len) else Vec3(0f, 1f, 0f)
    }
    fun lerp(o: Vec3, f: Float) = Vec3(x + (o.x - x) * f, y + (o.y - y) * f, z + (o.z - z) * f)
}

internal object Human3D {
    const val FOOT_H = 0.04f
    const val SHIN = 0.43f
    const val THIGH = 0.43f
    const val HIP_HALF_W = 0.115f
    const val TORSO = 0.50f
    const val SHOULDER_HALF_W = 0.20f
    const val UPPER_ARM = 0.30f
    const val FOREARM = 0.27f
    const val NECK = 0.085f
    const val HEAD_R = 0.105f
    const val FOOT_LEN = 0.18f
}

internal data class Camera3D(
    val yawDeg: Float = 38f,
    val pitchDeg: Float = 15f,
    val target: Vec3 = Vec3(0f, 0.85f, 0f),
    val distance: Float = 3.25f,
    val fovScale: Float = 1.62f
) {
    private val yawRad = yawDeg * (PI.toFloat() / 180f)
    private val pitchRad = pitchDeg * (PI.toFloat() / 180f)
    private val cosY = cos(yawRad)
    private val sinY = sin(yawRad)
    private val cosP = cos(pitchRad)
    private val sinP = sin(pitchRad)

    /** Orthonormal world-space camera basis vectors (camForward points toward viewer). */
    val camRight: Vec3 = Vec3(cosY, 0f, -sinY)
    val camUp: Vec3 = Vec3(-sinY * sinP, cosP, -cosY * sinP)
    val camForward: Vec3 = Vec3(sinY * cosP, sinP, cosY * cosP)

    /** Transforms world point into camera space where +Z points toward the camera. */
    fun toCam(p: Vec3): Vec3 {
        val rx = p.x - target.x
        val ry = p.y - target.y
        val rz = p.z - target.z
        // Orbit camera around target by yaw (around Y) then pitch (around X)
        val x1 = rx * cosY - rz * sinY
        val z1 = rx * sinY + rz * cosY
        val y2 = ry * cosP - z1 * sinP
        val z2 = ry * sinP + z1 * cosP
        return Vec3(x1, y2, z2)
    }

    /** Projects world point to 2D canvas offset + depth (larger zCam = closer to camera) + pixel scale. */
    fun project(p: Vec3, width: Float, height: Float): Projected3D {
        val c = toCam(p)
        val denom = (distance - c.z).coerceAtLeast(0.45f)
        val scale = (min(width, height) * fovScale) / denom
        return Projected3D(
            sx = width * 0.5f + c.x * scale,
            sy = height * 0.5f - c.y * scale,
            depth = c.z,
            scale = scale
        )
    }
}

internal data class Projected3D(
    val sx: Float,
    val sy: Float,
    val depth: Float,
    val scale: Float
) {
    val offset: Offset get() = Offset(sx, sy)
}

/**
 * Analytical 3D 2-bone IK solver with pole vector control.
 * Keeps both bone lengths (l1, l2) strictly rigid in 3D space regardless of camera angle.
 */
internal fun solveIk3D(
    root: Vec3,
    target: Vec3,
    l1: Float,
    l2: Float,
    poleDir: Vec3
): Pair<Vec3, Vec3> {
    val diff = target - root
    val rawD = diff.length()
    val minD = abs(l1 - l2) + 0.005f
    val maxD = (l1 + l2) - 0.005f
    val dir = if (rawD > 1e-4f) diff * (1f / rawD) else Vec3(0f, -1f, 0f)
    val d = rawD.coerceIn(minD, maxD)
    val clamped = root + dir * d

    val a = (l1 * l1 - l2 * l2 + d * d) / (2f * d)
    val hVal = sqrt((l1 * l1 - a * a).coerceAtLeast(0f))
    val mid = root + dir * a

    // Project pole vector onto plane perpendicular to bone axis
    val polePerpRaw = poleDir - dir * poleDir.dot(dir)
    val polePerp = if (polePerpRaw.length() > 1e-4f) {
        polePerpRaw.normalized()
    } else {
        // Fallback perpendicular
        val fallback = if (abs(dir.y) < 0.9f) Vec3(0f, 1f, 0f) else Vec3(1f, 0f, 0f)
        dir.cross(fallback).normalized()
    }
    val joint = mid + polePerp * hVal
    return joint to clamped
}

internal fun blendColor(a: Color, b: Color, f: Float): Color {
    val t = f.coerceIn(0f, 1f)
    return Color(
        red = a.red + (b.red - a.red) * t,
        green = a.green + (b.green - a.green) * t,
        blue = a.blue + (b.blue - a.blue) * t,
        alpha = a.alpha + (b.alpha - a.alpha) * t
    )
}

internal data class Palette3D(
    val bodyFront: Color,
    val bodyBack: Color,
    val torsoCore: Color,
    val joint: Color,
    val accent: Color,
    val equipment: Color,
    val equipmentDark: Color,
    val guideGood: Color,
    val floorLine: Color,
    val highlight: Color,
    val shadow: Color,
    val skinShade: Color
)

private class RenderItem(val depth: Float, val draw: DrawScope.() -> Unit)

/**
 * Depth-sorted 3D studio renderer built directly on Jetpack Compose Canvas.
 * Renders cylindrical shaded limbs, volumetric torso, oriented head, 3D equipment,
 * perspective floor grid, soft contact shadow, posture guides, and muscle halos.
 */
internal class Renderer3D(
    private val scope: DrawScope,
    val camera: Camera3D,
    val p: Palette3D,
    val w: Float,
    val h: Float,
    val t: Float
) {
    private val items = mutableListOf<RenderItem>()
    private val lightDir = Vec3(0.45f, 0.78f, 0.52f).normalized()
    private val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)

    fun proj(v: Vec3): Projected3D = camera.project(v, w, h)

    fun add(depth: Float, draw: DrawScope.() -> Unit) {
        items.add(RenderItem(depth, draw))
    }

    /** Draws a perspective 3D studio floor grid centered at y = 0. */
    fun drawFloorGrid(halfExtent: Float = 1.6f, step: Float = 0.4f) = with(scope) {
        val steps = (halfExtent / step).toInt()
        for (i in -steps..steps) {
            val v = i * step
            val isAxis = i == 0
            val lineColor = if (isAxis) p.floorLine.copy(alpha = 0.45f) else p.floorLine.copy(alpha = 0.22f)
            val strokeW = if (isAxis) 1.6.dp.toPx() else 1.dp.toPx()
            val a1 = proj(Vec3(v, 0f, -halfExtent))
            val b1 = proj(Vec3(v, 0f, halfExtent))
            drawLine(lineColor, a1.offset, b1.offset, strokeWidth = strokeW)
            val a2 = proj(Vec3(-halfExtent, 0f, v))
            val b2 = proj(Vec3(halfExtent, 0f, v))
            drawLine(lineColor, a2.offset, b2.offset, strokeWidth = strokeW)
        }
        // Subtle front arrow on floor so user immediately knows which direction is "Front"
        val tip = proj(Vec3(0f, 0.002f, halfExtent - 0.12f))
        val bl = proj(Vec3(-0.08f, 0.002f, halfExtent - 0.28f))
        val br = proj(Vec3(0.08f, 0.002f, halfExtent - 0.28f))
        val arrowPath = Path().apply {
            moveTo(tip.sx, tip.sy)
            lineTo(bl.sx, bl.sy)
            lineTo(br.sx, br.sy)
            close()
        }
        drawPath(arrowPath, color = p.floorLine.copy(alpha = 0.42f))
    }

    /** Draws a soft elliptical contact shadow right on y = 0 beneath [center]. */
    fun drawFloorShadow(center: Vec3, radiusX: Float = 0.34f, radiusZ: Float = 0.24f) = with(scope) {
        val segs = 20
        val path = Path()
        for (i in 0 until segs) {
            val ang = (i.toFloat() / segs) * 2f * PI.toFloat()
            val pt = proj(Vec3(center.x + cos(ang) * radiusX, 0.002f, center.z + sin(ang) * radiusZ))
            if (i == 0) path.moveTo(pt.sx, pt.sy) else path.lineTo(pt.sx, pt.sy)
        }
        path.close()
        drawPath(path, color = p.shadow.copy(alpha = 0.18f))
        val inner = Path()
        for (i in 0 until segs) {
            val ang = (i.toFloat() / segs) * 2f * PI.toFloat()
            val pt = proj(Vec3(center.x + cos(ang) * radiusX * 0.6f, 0.003f, center.z + sin(ang) * radiusZ * 0.6f))
            if (i == 0) inner.moveTo(pt.sx, pt.sy) else inner.lineTo(pt.sx, pt.sy)
        }
        inner.close()
        drawPath(inner, color = p.shadow.copy(alpha = 0.14f))
    }

    /** Shaded 3D cylindrical capsule with dark rim, midtone body, and specular highlight line. */
    fun capsule(
        a: Vec3,
        b: Vec3,
        radius: Float,
        baseColor: Color,
        depthBias: Float = 0f
    ) {
        val pa = proj(a)
        val pb = proj(b)
        val midDepth = (pa.depth + pb.depth) * 0.5f + depthBias
        val widthPx = max(2f, ((pa.scale + pb.scale) * 0.5f) * radius * 2f)
        // Compute simple directional lighting from segment orientation
        val segDir = (b - a).normalized()
        val normalDot = (1f - abs(segDir.dot(lightDir))) * 0.65f + 0.35f
        val rimColor = blendColor(baseColor, p.shadow, 0.38f)
        val fillColor = blendColor(baseColor, p.highlight, 0.10f * normalDot)
        val specColor = blendColor(baseColor, p.highlight, 0.52f).copy(alpha = 0.45f)

        val dx = pb.sx - pa.sx
        val dy = pb.sy - pa.sy
        val len = hypot(dx, dy).coerceAtLeast(1f)
        val nx = -dy / len
        val ny = dx / len
        val specOff = widthPx * 0.22f

        add(midDepth) {
            drawLine(rimColor, pa.offset, pb.offset, strokeWidth = widthPx + 1.8.dp.toPx(), cap = StrokeCap.Round)
            drawLine(fillColor, pa.offset, pb.offset, strokeWidth = widthPx, cap = StrokeCap.Round)
            drawLine(
                specColor,
                Offset(pa.sx + nx * specOff, pa.sy + ny * specOff),
                Offset(pb.sx + nx * specOff, pb.sy + ny * specOff),
                strokeWidth = (widthPx * 0.24f).coerceAtLeast(1.2f),
                cap = StrokeCap.Round
            )
        }
    }

    /** Volumetric 3D shaded sphere (joints, head, kettlebell body, dumbbell end). */
    fun sphere(center: Vec3, radius: Float, baseColor: Color, depthBias: Float = 0f, alpha: Float = 1f) {
        val pc = proj(center)
        val rPx = max(1.5f, pc.scale * radius)
        val hi = blendColor(baseColor, p.highlight, 0.48f).copy(alpha = alpha)
        val mid = baseColor.copy(alpha = alpha)
        val lo = blendColor(baseColor, p.shadow, 0.42f).copy(alpha = alpha)
        add(pc.depth + depthBias) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(hi, mid, lo),
                    center = Offset(pc.sx - rPx * 0.28f, pc.sy - rPx * 0.30f),
                    radius = rPx * 1.45f
                ),
                radius = rPx,
                center = pc.offset
            )
        }
    }

    /**
     * Exact 3D ellipsoid muscle volume (pecs, delts, traps, lats, abs, glutes, jaw).
     * Uses the support-function silhouette projected in camera space for seamless 360° shading.
     */
    fun muscleLobe(
        center: Vec3,
        axisU: Vec3,
        axisV: Vec3,
        axisN: Vec3,
        rU: Float,
        rV: Float,
        rN: Float,
        baseColor: Color,
        depthBias: Float = 0f,
        contourAlpha: Float = 0f,
        highlightStrength: Float = 0.22f,
        shadowStrength: Float = 0.22f,
        shadowColor: Color = p.shadow
    ) {
        val u = axisU.normalized()
        val v = axisV.normalized()
        val n = axisN.normalized()
        val pc = proj(center)
        val segs = 18
        val path = Path()
        var minX = Float.MAX_VALUE
        var maxX = -Float.MAX_VALUE
        var minY = Float.MAX_VALUE
        var maxY = -Float.MAX_VALUE
        for (i in 0 until segs) {
            val ang = (i.toFloat() / segs) * 2f * PI.toFloat()
            val d = camera.camRight * cos(ang) + camera.camUp * sin(ang)
            val du = rU * u.dot(d)
            val dv = rV * v.dot(d)
            val dn = rN * n.dot(d)
            val denom = sqrt(du * du + dv * dv + dn * dn).coerceAtLeast(1e-5f)
            val pt3 = center + (u * (rU * du) + v * (rV * dv) + n * (rN * dn)) * (1f / denom)
            val pp = proj(pt3)
            if (pp.sx < minX) minX = pp.sx
            if (pp.sx > maxX) maxX = pp.sx
            if (pp.sy < minY) minY = pp.sy
            if (pp.sy > maxY) maxY = pp.sy
            if (i == 0) path.moveTo(pp.sx, pp.sy) else path.lineTo(pp.sx, pp.sy)
        }
        path.close()
        val rMax = max(maxX - minX, maxY - minY) * 0.5f
        if (rMax < 1f) return
        val hi = blendColor(baseColor, p.highlight, highlightStrength)
        val lo = blendColor(baseColor, shadowColor, shadowStrength)
        val rim = blendColor(baseColor, shadowColor, shadowStrength + 0.14f).copy(alpha = contourAlpha)
        // Shift matte studio key light softly across the form
        val lx = lightDir.dot(camera.camRight)
        val ly = lightDir.dot(camera.camUp)
        val gradCenter = Offset(pc.sx + lx * rMax * 0.34f, pc.sy - ly * rMax * 0.34f)

        add(pc.depth + depthBias) {
            drawPath(
                path = path,
                brush = Brush.radialGradient(
                    colors = listOf(hi, baseColor, lo),
                    center = gradCenter,
                    radius = rMax * 1.48f
                )
            )
            if (contourAlpha > 0.01f) {
                drawPath(path, color = rim, style = Stroke(width = 0.9.dp.toPx()))
            }
        }
    }

    /**
     * Smooth tapered 3D muscle segment (biceps/triceps, quads/hamstrings, forearms, calves).
     * Builds a seamless silhouette hull with a sculpted muscle belly and specular ridge.
     */
    fun taperedMuscle(
        a: Vec3,
        b: Vec3,
        rStart: Float,
        rPeak: Float,
        rEnd: Float,
        peakFrac: Float = 0.42f,
        baseColor: Color,
        bulgeDir: Vec3? = null,
        bulgeAmt: Float = 0f,
        depthBias: Float = 0f,
        shadowColor: Color = p.shadow,
        contourAlpha: Float = 0.14f,
        specAlpha: Float = 0.22f
    ) {
        val segs = 10
        val leftPts = ArrayList<Offset>(segs + 1)
        val rightPts = ArrayList<Offset>(segs + 1)
        val spinePts = ArrayList<Projected3D>(segs + 1)
        val midCenterPts = ArrayList<Offset>(segs + 1)
        var sumD = 0f

        for (i in 0..segs) {
            val u = i.toFloat() / segs
            // Smooth muscle swell peaking at peakFrac
            val swell = if (u <= peakFrac) {
                val f = (u / peakFrac.coerceAtLeast(0.05f)).coerceIn(0f, 1f)
                sin(f * PI.toFloat() * 0.5f)
            } else {
                val f = ((1f - u) / (1f - peakFrac).coerceAtLeast(0.05f)).coerceIn(0f, 1f)
                sin(f * PI.toFloat() * 0.5f)
            }
            val baseR = rStart + (rEnd - rStart) * u
            val r = baseR + (rPeak - baseR) * (swell * swell)
            val offsetVec = if (bulgeDir != null && bulgeAmt != 0f) {
                bulgeDir.normalized() * (bulgeAmt * swell * swell)
            } else Vec3(0f, 0f, 0f)
            val worldPt = a.lerp(b, u) + offsetVec
            val pPt = proj(worldPt)
            spinePts.add(pPt)
            sumD += pPt.depth
            midCenterPts.add(pPt.offset)
            // Store radius in pixels paired via tangent after loop
            leftPts.add(Offset(r * pPt.scale, 0f))
        }

        val path = Path()
        val hiPath = Path()
        val nrmList = ArrayList<Offset>(segs + 1)
        for (i in 0..segs) {
            val prev = spinePts[max(0, i - 1)]
            val next = spinePts[min(segs, i + 1)]
            val dx = next.sx - prev.sx
            val dy = next.sy - prev.sy
            val len = hypot(dx, dy).coerceAtLeast(1f)
            val nx = -dy / len
            val ny = dx / len
            val rPx = max(1.6f, leftPts[i].x)
            val cx = spinePts[i].sx
            val cy = spinePts[i].sy
            leftPts[i] = Offset(cx + nx * rPx, cy + ny * rPx)
            rightPts.add(Offset(cx - nx * rPx, cy - ny * rPx))
            nrmList.add(Offset(nx, ny))
        }
        // Build closed silhouette with smooth rounded caps
        val pStart = spinePts[0]
        val pEnd = spinePts[segs]
        val rStartPx = max(1.6f, hypot(leftPts[0].x - pStart.sx, leftPts[0].y - pStart.sy))
        val rEndPx = max(1.6f, hypot(leftPts[segs].x - pEnd.sx, leftPts[segs].y - pEnd.sy))
        path.moveTo(leftPts[0].x, leftPts[0].y)
        for (i in 1..segs) path.lineTo(leftPts[i].x, leftPts[i].y)
        // Rounded distal cap
        val endDirX = pEnd.sx - spinePts[segs - 1].sx
        val endDirY = pEnd.sy - spinePts[segs - 1].sy
        val endLen = hypot(endDirX, endDirY).coerceAtLeast(1f)
        path.quadraticTo(
            pEnd.sx + (endDirX / endLen) * rEndPx * 1.15f,
            pEnd.sy + (endDirY / endLen) * rEndPx * 1.15f,
            rightPts[segs].x,
            rightPts[segs].y
        )
        for (i in segs - 1 downTo 0) path.lineTo(rightPts[i].x, rightPts[i].y)
        // Rounded proximal cap
        val stDirX = pStart.sx - spinePts[1].sx
        val stDirY = pStart.sy - spinePts[1].sy
        val stLen = hypot(stDirX, stDirY).coerceAtLeast(1f)
        path.quadraticTo(
            pStart.sx + (stDirX / stLen) * rStartPx * 1.15f,
            pStart.sy + (stDirY / stLen) * rStartPx * 1.15f,
            leftPts[0].x,
            leftPts[0].y
        )
        path.close()

        // Specular ridge slightly offset toward lit side
        for (i in 1 until segs) {
            val rPx = hypot(leftPts[i].x - spinePts[i].sx, leftPts[i].y - spinePts[i].sy)
            val hx = spinePts[i].sx + nrmList[i].x * rPx * 0.28f
            val hy = spinePts[i].sy + nrmList[i].y * rPx * 0.28f
            if (i == 1) hiPath.moveTo(hx, hy) else hiPath.lineTo(hx, hy)
        }

        val segDir = (b - a).normalized()
        val normalDot = (1f - abs(segDir.dot(lightDir))) * 0.55f + 0.45f
        val fillColor = blendColor(baseColor, p.highlight, 0.14f * normalDot)
        val shadeColor = blendColor(baseColor, shadowColor, 0.22f)
        val rimColor = blendColor(baseColor, shadowColor, 0.34f)
        val specColor = blendColor(baseColor, p.highlight, 0.38f).copy(alpha = specAlpha)
        val avgDepth = sumD / (segs + 1) + depthBias
        val midNrm = nrmList[segs / 2]
        val midP = spinePts[segs / 2]
        val midR = hypot(leftPts[segs / 2].x - midP.sx, leftPts[segs / 2].y - midP.sy).coerceAtLeast(2f)

        add(avgDepth) {
            drawPath(
                path = path,
                brush = Brush.linearGradient(
                    colors = listOf(fillColor, baseColor, shadeColor),
                    start = Offset(midP.sx + midNrm.x * midR, midP.sy + midNrm.y * midR),
                    end = Offset(midP.sx - midNrm.x * midR, midP.sy - midNrm.y * midR)
                )
            )
            if (specAlpha > 0.02f) {
                drawPath(
                    path = hiPath,
                    color = specColor,
                    style = Stroke(width = (midR * 0.36f).coerceIn(1.2f, 6f), cap = StrokeCap.Round)
                )
            }
            if (contourAlpha > 0.01f) {
                drawPath(
                    path = path,
                    color = rimColor.copy(alpha = contourAlpha),
                    style = Stroke(width = 0.85.dp.toPx())
                )
            }
        }
    }

    /** Draws a realistic adult male head with natural short hair, jawline stubble, ears, brows, eyes, nose, and mouth. */
    fun head3D(center: Vec3, forward: Vec3, up: Vec3) {
        val f = forward.normalized()
        val u = up.normalized()
        val r = u.cross(f).normalized()
        val pc = proj(center)
        val rPx = max(4f, pc.scale * Human3D.HEAD_R)
        val skin = p.bodyFront
        val skinShade = p.skinShade
        val hair = Color(0xFF2B211C)
        val stubble = blendColor(skin, hair, 0.24f)

        // Natural oval human cranium
        muscleLobe(
            center = center + u * 0.012f,
            axisU = r, axisV = u, axisN = f,
            rU = Human3D.HEAD_R * 0.80f,
            rV = Human3D.HEAD_R * 1.00f,
            rN = Human3D.HEAD_R * 0.92f,
            baseColor = skin,
            depthBias = 0f,
            contourAlpha = 0.14f,
            highlightStrength = 0.24f,
            shadowStrength = 0.24f,
            shadowColor = skinShade
        )

        // Smooth tapered jaw & chin with light stubble shadow
        muscleLobe(
            center = center - u * (Human3D.HEAD_R * 0.44f) + f * (Human3D.HEAD_R * 0.24f),
            axisU = r, axisV = u, axisN = f,
            rU = Human3D.HEAD_R * 0.62f,
            rV = Human3D.HEAD_R * 0.46f,
            rN = Human3D.HEAD_R * 0.66f,
            baseColor = stubble,
            depthBias = 0.002f,
            contourAlpha = 0.08f,
            highlightStrength = 0.16f,
            shadowStrength = 0.20f,
            shadowColor = skinShade
        )

        // Short styled natural hair (top crown + back fade + subtle forehead sweep)
        muscleLobe(
            center = center + u * (Human3D.HEAD_R * 0.46f) - f * (Human3D.HEAD_R * 0.16f),
            axisU = r, axisV = u, axisN = f,
            rU = Human3D.HEAD_R * 0.82f,
            rV = Human3D.HEAD_R * 0.56f,
            rN = Human3D.HEAD_R * 0.88f,
            baseColor = hair,
            depthBias = 0.004f,
            contourAlpha = 0.10f,
            highlightStrength = 0.24f,
            shadowStrength = 0.28f
        )
        muscleLobe(
            center = center + u * (Human3D.HEAD_R * 0.12f) - f * (Human3D.HEAD_R * 0.34f),
            axisU = r, axisV = u, axisN = f,
            rU = Human3D.HEAD_R * 0.78f,
            rV = Human3D.HEAD_R * 0.58f,
            rN = Human3D.HEAD_R * 0.62f,
            baseColor = blendColor(hair, skinShade, 0.12f),
            depthBias = 0.003f,
            contourAlpha = 0.08f,
            highlightStrength = 0.18f,
            shadowStrength = 0.24f
        )

        // Natural human ears
        val earL = center - r * (Human3D.HEAD_R * 0.80f) - u * 0.006f - f * 0.004f
        val earR = center + r * (Human3D.HEAD_R * 0.80f) - u * 0.006f - f * 0.004f
        muscleLobe(earL, r, u, f, 0.015f, 0.028f, 0.020f, blendColor(skin, skinShade, 0.12f), contourAlpha = 0.12f, shadowColor = skinShade)
        muscleLobe(earR, r, u, f, 0.015f, 0.028f, 0.020f, blendColor(skin, skinShade, 0.12f), contourAlpha = 0.12f, shadowColor = skinShade)

        // Subtle sculpted 3D nose bridge & tip (shows real profile even from Side!)
        val noseTip = center + f * (Human3D.HEAD_R * 0.98f) - u * (Human3D.HEAD_R * 0.08f)
        val noseBridge = center + f * (Human3D.HEAD_R * 0.86f) + u * (Human3D.HEAD_R * 0.16f)
        taperedMuscle(
            a = noseBridge, b = noseTip,
            rStart = 0.012f, rPeak = 0.015f, rEnd = 0.012f, peakFrac = 0.72f,
            baseColor = blendColor(skin, p.highlight, 0.06f),
            shadowColor = skinShade, contourAlpha = 0.06f, specAlpha = 0.18f, depthBias = 0.012f
        )

        // Facial features (only rendered when facing viewer)
        val eyeL = center + f * (Human3D.HEAD_R * 0.84f) + u * (Human3D.HEAD_R * 0.12f) - r * (Human3D.HEAD_R * 0.30f)
        val eyeR = center + f * (Human3D.HEAD_R * 0.84f) + u * (Human3D.HEAD_R * 0.12f) + r * (Human3D.HEAD_R * 0.30f)
        val browL1 = center + f * (Human3D.HEAD_R * 0.82f) + u * (Human3D.HEAD_R * 0.27f) - r * (Human3D.HEAD_R * 0.48f)
        val browL2 = center + f * (Human3D.HEAD_R * 0.88f) + u * (Human3D.HEAD_R * 0.25f) - r * (Human3D.HEAD_R * 0.14f)
        val browR1 = center + f * (Human3D.HEAD_R * 0.88f) + u * (Human3D.HEAD_R * 0.25f) + r * (Human3D.HEAD_R * 0.14f)
        val browR2 = center + f * (Human3D.HEAD_R * 0.82f) + u * (Human3D.HEAD_R * 0.27f) + r * (Human3D.HEAD_R * 0.48f)
        val mouthL = center + f * (Human3D.HEAD_R * 0.78f) - u * (Human3D.HEAD_R * 0.34f) - r * (Human3D.HEAD_R * 0.20f)
        val mouthR = center + f * (Human3D.HEAD_R * 0.78f) - u * (Human3D.HEAD_R * 0.34f) + r * (Human3D.HEAD_R * 0.20f)
        val faceCheck = center + f * (Human3D.HEAD_R * 0.86f)
        val pFaceCheck = proj(faceCheck)
        val pEyeL = proj(eyeL); val pEyeR = proj(eyeR)
        val pBrowL1 = proj(browL1); val pBrowL2 = proj(browL2)
        val pBrowR1 = proj(browR1); val pBrowR2 = proj(browR2)
        val pMouthL = proj(mouthL); val pMouthR = proj(mouthR)
        val facingFront = pFaceCheck.depth > pc.depth - 0.006f

        add(pc.depth + 0.025f) {
            if (facingFront) {
                val browStroke = (rPx * 0.10f).coerceAtLeast(1.4f)
                drawLine(hair.copy(alpha = 0.88f), pBrowL1.offset, pBrowL2.offset, strokeWidth = browStroke, cap = StrokeCap.Round)
                drawLine(hair.copy(alpha = 0.88f), pBrowR1.offset, pBrowR2.offset, strokeWidth = browStroke, cap = StrokeCap.Round)
                val eyeRpx = (rPx * 0.07f).coerceAtLeast(1.2f)
                drawCircle(Color(0xFF1F1916), radius = eyeRpx, center = pEyeL.offset)
                drawCircle(Color(0xFF1F1916), radius = eyeRpx, center = pEyeR.offset)
                drawLine(
                    color = blendColor(skinShade, Color(0xFF7E4A3A), 0.35f).copy(alpha = 0.72f),
                    start = pMouthL.offset,
                    end = pMouthR.offset,
                    strokeWidth = (rPx * 0.065f).coerceAtLeast(1.1f),
                    cap = StrokeCap.Round
                )
            }
        }
    }


    /** Volumetric 3D shaded polygon face (used for flat/incline bench pads, mats, steps, torso volume). */
    fun quad3D(a: Vec3, b: Vec3, c: Vec3, d: Vec3, color: Color, outline: Boolean = false, depthBias: Float = 0f) {
        val pa = proj(a); val pb = proj(b); val pc = proj(c); val pd = proj(d)
        val avgDepth = (pa.depth + pb.depth + pc.depth + pd.depth) * 0.25f + depthBias
        val normal = ((b - a).cross(d - a)).normalized()
        val shade = abs(normal.dot(lightDir))
        val shaded = blendColor(blendColor(color, p.shadow, 0.25f), p.highlight, 0.22f * shade)
        add(avgDepth) {
            val path = Path().apply {
                moveTo(pa.sx, pa.sy); lineTo(pb.sx, pb.sy)
                lineTo(pc.sx, pc.sy); lineTo(pd.sx, pd.sy); close()
            }
            drawPath(path, color = shaded)
            if (outline) {
                drawPath(path, color = p.shadow.copy(alpha = 0.25f), style = Stroke(width = 1.dp.toPx()))
            }
        }
    }

    /** Draws a solid 3D box given center, half-extents (hx, hy, hz). */
    fun box3D(center: Vec3, hx: Float, hy: Float, hz: Float, color: Color) {
        val v000 = Vec3(center.x - hx, center.y - hy, center.z - hz)
        val v100 = Vec3(center.x + hx, center.y - hy, center.z - hz)
        val v110 = Vec3(center.x + hx, center.y + hy, center.z - hz)
        val v010 = Vec3(center.x - hx, center.y + hy, center.z - hz)
        val v001 = Vec3(center.x - hx, center.y - hy, center.z + hz)
        val v101 = Vec3(center.x + hx, center.y - hy, center.z + hz)
        val v111 = Vec3(center.x + hx, center.y + hy, center.z + hz)
        val v011 = Vec3(center.x - hx, center.y + hy, center.z + hz)
        quad3D(v010, v110, v111, v011, blendColor(color, p.highlight, 0.14f), true) // top
        quad3D(v000, v100, v101, v001, blendColor(color, p.shadow, 0.28f), true)    // bottom
        quad3D(v001, v101, v111, v011, color, true)                                  // front
        quad3D(v100, v000, v010, v110, blendColor(color, p.shadow, 0.16f), true)    // back
        quad3D(v000, v001, v011, v010, blendColor(color, p.shadow, 0.10f), true)    // left
        quad3D(v101, v100, v110, v111, blendColor(color, p.highlight, 0.06f), true) // right
    }

    /** Oriented 3D disc (weight plates, ab wheel, pulley wheels). */
    fun disc3D(center: Vec3, normal: Vec3, radius: Float, thickness: Float, color: Color) {
        val n = normal.normalized()
        val ref = if (abs(n.y) < 0.9f) Vec3(0f, 1f, 0f) else Vec3(1f, 0f, 0f)
        val uAxis = n.cross(ref).normalized()
        val vAxis = n.cross(uAxis).normalized()
        val segs = 16
        val halfT = thickness * 0.5f
        val pC = proj(center)
        val rimDark = blendColor(color, p.shadow, 0.30f)
        val faceLight = blendColor(color, p.highlight, 0.12f)
        val pathFront = Path()
        val pathBack = Path()
        var sumFrontD = 0f
        var sumBackD = 0f
        for (i in 0 until segs) {
            val ang = (i.toFloat() / segs) * 2f * PI.toFloat()
            val radial = uAxis * (cos(ang) * radius) + vAxis * (sin(ang) * radius)
            val pf = proj(center + n * halfT + radial)
            val pb = proj(center - n * halfT + radial)
            sumFrontD += pf.depth
            sumBackD += pb.depth
            if (i == 0) {
                pathFront.moveTo(pf.sx, pf.sy)
                pathBack.moveTo(pb.sx, pb.sy)
            } else {
                pathFront.lineTo(pf.sx, pf.sy)
                pathBack.lineTo(pb.sx, pb.sy)
            }
        }
        pathFront.close(); pathBack.close()
        val avgD = (sumFrontD + sumBackD) / (2f * segs)
        val frontIsCloser = sumFrontD >= sumBackD
        add(avgD) {
            if (frontIsCloser) {
                drawPath(pathBack, color = rimDark)
                drawPath(pathFront, color = faceLight)
                drawPath(pathFront, color = p.highlight.copy(alpha = 0.28f), style = Stroke(width = 1.2.dp.toPx()))
            } else {
                drawPath(pathFront, color = rimDark)
                drawPath(pathBack, color = faceLight)
                drawPath(pathBack, color = p.highlight.copy(alpha = 0.28f), style = Stroke(width = 1.2.dp.toPx()))
            }
            drawCircle(color = p.joint, radius = max(1.5f, pC.scale * radius * 0.22f), center = pC.offset)
        }
    }

    /** Crisp 3D dashed alignment guide line (spine neutrality, midfoot balance, cable track). */
    fun guide3D(a: Vec3, b: Vec3, color: Color = p.guideGood) {
        val pa = proj(a); val pb = proj(b)
        add((pa.depth + pb.depth) * 0.5f + 0.01f) {
            drawLine(
                color = color.copy(alpha = 0.72f),
                start = pa.offset,
                end = pb.offset,
                strokeWidth = 1.8.dp.toPx(),
                pathEffect = dashEffect,
                cap = StrokeCap.Round
            )
        }
    }

    /** Glowing 3D target-muscle activation halo pulsing with concentric exertion [t]. */
    fun halo3D(center: Vec3, radius: Float = 0.14f, color: Color = p.accent) {
        val pc = proj(center)
        val rPx = max(6f, pc.scale * radius * (0.94f + 0.20f * t))
        add(pc.depth - 0.04f) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(color.copy(alpha = 0.36f + 0.18f * t), Color.Transparent),
                    center = pc.offset,
                    radius = rPx
                ),
                radius = rPx,
                center = pc.offset
            )
        }
    }

    /** Thin taut cable / strap line in 3D space. */
    fun cable3D(a: Vec3, b: Vec3, color: Color = p.equipment) {
        val pa = proj(a); val pb = proj(b)
        add((pa.depth + pb.depth) * 0.5f) {
            drawLine(color, pa.offset, pb.offset, strokeWidth = 2.2.dp.toPx(), cap = StrokeCap.Round)
        }
    }

    /** Flushes all queued 3D primitives strictly far-to-near. */
    fun render() = with(scope) {
        items.sortBy { it.depth }
        for (item in items) {
            item.draw(this)
        }
    }
}
