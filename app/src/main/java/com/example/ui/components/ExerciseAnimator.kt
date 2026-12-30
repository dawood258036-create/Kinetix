package com.example.ui.components

import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.AnimationArchetype
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos

/**
 * Interactive 360° 3D biomechanical exercise studio viewport:
 * - True right-handed 3D articulated skeleton (left + right arms, legs, torso volume, head visor)
 * - Analytical 3D 2-bone IK keeping bone lengths strictly rigid from every angle
 * - Z-depth sorted cylindrical shaded capsules, 3D equipment, perspective floor grid & contact shadow
 * - Smooth drag-to-orbit camera (full 360° yaw + tilt pitch), quick presets (Front/3⁄4/Side/Back/Top)
 *   and Auto 360° turntable toggle
 * - Play/Pause, 0.5x Slow-Motion, manual phase scrubber, synchronized breathing cues & Video tab
 */
@Composable
fun ExerciseDemonstrationPlayer(
    archetype: AnimationArchetype,
    exerciseName: String,
    exerciseId: String = "",
    videoUri: String? = null,
    modifier: Modifier = Modifier
) {
    val resolvedId = exerciseId.ifBlank { exerciseName }.lowercase()
    val meta = remember(archetype, resolvedId) { resolveExerciseDemoMeta(archetype, resolvedId) }
    val sceneCfg = remember(archetype, resolvedId) { sceneConfigFor(resolvedId, archetype) }

    var isPlaying by remember { mutableStateOf(true) }
    var slowMo by remember { mutableStateOf(false) }
    var manualPhase by remember { mutableFloatStateOf(0f) }
    var showVideo by remember { mutableStateOf(false) }
    var videoFailed by remember { mutableStateOf(false) }

    // 3D Orbit camera state
    var targetYaw by remember(resolvedId) { mutableFloatStateOf(sceneCfg.defaultYawDeg) }
    var targetPitch by remember(resolvedId) { mutableFloatStateOf(sceneCfg.defaultPitchDeg) }
    var autoOrbit by remember { mutableStateOf(false) }
    var hasDragged by remember { mutableStateOf(false) }

    val smoothYaw by animateFloatAsState(
        targetValue = targetYaw,
        animationSpec = spring(stiffness = 220f, dampingRatio = 0.85f),
        label = "cam_yaw"
    )
    val smoothPitch by animateFloatAsState(
        targetValue = targetPitch,
        animationSpec = spring(stiffness = 220f, dampingRatio = 0.85f),
        label = "cam_pitch"
    )

    val durationMs = when {
        archetype == AnimationArchetype.SUN_FLOW || resolvedId == "home_step_burpee" -> if (slowMo) 9000 else 5400
        resolvedId == "gym_kb_clean_press" || resolvedId == "gym_db_thruster" -> if (slowMo) 7400 else 4400
        meta.isIsometric -> if (slowMo) 6400 else 4200
        else -> if (slowMo) 5400 else 3000
    }
    val infiniteTransition = rememberInfiniteTransition(label = "exercise_motion_3d")
    val autoPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )
    val spinYaw by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "auto_spin_yaw"
    )

    val phase = if (isPlaying) autoPhase else manualPhase
    val t = ((1f - cos(phase * 2f * PI.toFloat())) / 2f).coerceIn(0f, 1f)
    val activeYaw = if (autoOrbit) (smoothYaw + spinYaw) else smoothYaw

    val isOutbound = phase < 0.5f
    val isExhale = if (meta.exhaleOnOutbound) isOutbound else !isOutbound
    val phaseLabel = when {
        meta.isIsometric -> meta.outboundLabel
        resolvedId == "gym_db_thruster" -> when {
            phase < 0.38f -> "Squatting Down"
            phase < 0.62f -> "Driving Up"
            phase < 0.78f -> "Pressing Overhead"
            else -> "Lowering to Shoulders"
        }
        resolvedId == "gym_kb_clean_press" -> when {
            phase < 0.25f -> "Hinging to Bell"
            phase < 0.52f -> "Cleaning to Rack"
            phase < 0.78f -> "Pressing Overhead"
            else -> "Lowering to Rack"
        }
        resolvedId == "home_step_burpee" -> when {
            phase < 0.28f -> "Hands to Floor"
            phase < 0.55f -> "Stepping to Plank"
            phase < 0.78f -> "Stepping Forward"
            else -> "Stand & Reach"
        }
        archetype == AnimationArchetype.SUN_FLOW -> when {
            phase < 0.33f -> "Forward Fold"
            phase < 0.66f -> "Downward Dog"
            else -> "Overhead Reach"
        }
        phase < 0.12f || phase > 0.88f -> "Start Position"
        phase < 0.43f -> meta.outboundLabel
        phase <= 0.57f -> meta.peakLabel
        else -> meta.returnLabel
    }
    val breathLabel = if (isExhale) meta.exhalePhase else meta.inhalePhase

    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.45f
    val primaryColor = MaterialTheme.colorScheme.primary
    val accentColor = MaterialTheme.colorScheme.secondary
    val surfaceBg = MaterialTheme.colorScheme.surfaceContainerHigh
    val surfaceBgLow = MaterialTheme.colorScheme.surfaceContainerLow

    val palette3D = remember(isDark, primaryColor, accentColor) {
        Palette3D(
            bodyFront = if (isDark) Color(0xFFD9B093) else Color(0xFFD0A384),
            bodyBack = if (isDark) Color(0xFFBC9174) else Color(0xFFB38566),
            torsoCore = if (isDark) Color(0xFF28323E) else Color(0xFF2B3541),
            joint = primaryColor,
            accent = accentColor,
            equipment = if (isDark) Color(0xFF6B7F94) else Color(0xFF7B8FA3),
            equipmentDark = if (isDark) Color(0xFF3E4F61) else Color(0xFF47596C),
            guideGood = primaryColor,
            floorLine = primaryColor,
            highlight = Color(0xFFFBECE0),
            shadow = Color(0xFF1F2329),
            skinShade = if (isDark) Color(0xFF83553F) else Color(0xFF7A4E39)
        )
    }

    val normalizedYaw = (((activeYaw % 360f) + 540f) % 360f) - 180f

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = surfaceBgLow,
        tonalElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MetricBadgePill(
                    text = phaseLabel,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    icon = Icons.Filled.CheckCircle
                )
                if (!videoUri.isNullOrBlank() && !videoFailed) {
                    FilterChip(
                        selected = showVideo,
                        onClick = { showVideo = !showVideo },
                        label = { Text(if (showVideo) "3D Form" else "Video Demo") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Videocam,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                } else {
                    MetricBadgePill(
                        text = "3D • ${meta.badgeLabel}",
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(275.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = if (isDark) {
                                listOf(Color(0xFF16212E), Color(0xFF0E1620))
                            } else {
                                listOf(surfaceBg, surfaceBgLow)
                            }
                        )
                    )
                    .pointerInput(showVideo) {
                        if (!showVideo) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                hasDragged = true
                                autoOrbit = false
                                targetYaw = (targetYaw - dragAmount.x * 0.55f)
                                targetPitch = (targetPitch + dragAmount.y * 0.35f).coerceIn(-2f, 74f)
                            }
                        }
                    }
                    .testTag("exercise_3d_viewport")
            ) {
                if (showVideo && !videoUri.isNullOrBlank() && !videoFailed) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { ctx ->
                            VideoView(ctx).apply {
                                val controller = MediaController(ctx)
                                controller.setAnchorView(this)
                                setMediaController(controller)
                                setOnPreparedListener { mp ->
                                    mp.isLooping = true
                                    start()
                                }
                                setOnErrorListener { _, _, _ ->
                                    videoFailed = true
                                    showVideo = false
                                    true
                                }
                                setVideoURI(Uri.parse(videoUri))
                            }
                        }
                    )
                } else {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val camera = Camera3D(
                            yawDeg = activeYaw,
                            pitchDeg = smoothPitch,
                            target = Vec3(0f, sceneCfg.targetY, 0f),
                            distance = sceneCfg.distance
                        )
                        drawExerciseScene3D(
                            archetype = archetype,
                            exerciseId = resolvedId,
                            phase = phase,
                            t = t,
                            camera = camera,
                            palette = palette3D
                        )
                    }

                    // Live camera angle chip (top-left)
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp),
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                    ) {
                        Text(
                            text = "${normalizedYaw.toInt()}° yaw  •  ${smoothPitch.toInt()}° tilt",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }

                    // Subtle drag hint that fades out once user orbits
                    androidx.compose.animation.AnimatedVisibility(
                        visible = !hasDragged && !autoOrbit,
                        exit = fadeOut(),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.90f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.TouchApp,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Drag to rotate",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }

                    // Breath cue pill
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 10.dp),
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                        tonalElevation = 3.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Air,
                                contentDescription = null,
                                tint = if (isExhale) accentColor else primaryColor,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = breathLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            if (!showVideo) {
                Spacer(modifier = Modifier.height(8.dp))

                // Quick 3D Camera Angle Presets + Auto 360° Turntable
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CameraPreset3D.entries.forEach { preset ->
                        val isSelected = !autoOrbit &&
                            abs((((targetYaw - preset.yawDeg) % 360f) + 540f) % 360f - 180f) < 6f &&
                            abs(targetPitch - preset.pitchDeg) < 6f
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                autoOrbit = false
                                hasDragged = true
                                targetYaw = preset.yawDeg
                                targetPitch = preset.pitchDeg
                            },
                            label = { Text(preset.label) },
                            modifier = Modifier.testTag("camera_preset_${preset.name.lowercase()}")
                        )
                    }
                    FilterChip(
                        selected = autoOrbit,
                        onClick = {
                            hasDragged = true
                            autoOrbit = !autoOrbit
                        },
                        label = { Text("360°") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.RotateRight,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        modifier = Modifier.testTag("camera_auto_orbit_chip")
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = {
                            if (isPlaying) manualPhase = autoPhase
                            isPlaying = !isPlaying
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .testTag("demo_play_pause_button")
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (isPlaying) "Pause demonstration" else "Play demonstration",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Slider(
                        value = phase,
                        onValueChange = {
                            isPlaying = false
                            manualPhase = it
                        },
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { slowMo = !slowMo },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if (slowMo) MaterialTheme.colorScheme.secondaryContainer
                                else MaterialTheme.colorScheme.surfaceContainerHigh
                            )
                            .testTag("demo_slowmo_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SlowMotionVideo,
                            contentDescription = if (slowMo) "Normal speed" else "Slow motion",
                            tint = if (slowMo) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text(
                    text = "${if (slowMo) "0.5x Slow-Mo" else "1.0x Tempo"}  •  Drag viewport to inspect every 3D angle  •  $exerciseName",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
