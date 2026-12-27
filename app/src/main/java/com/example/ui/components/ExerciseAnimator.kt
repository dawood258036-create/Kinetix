package com.example.ui.components

import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SlowMotionVideo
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.AnimationArchetype
import kotlin.math.PI
import kotlin.math.cos

/**
 * Studio-grade 60fps biomechanical exercise demonstration canvas with:
 * - Analytical 2-bone inverse kinematics keeping all limb lengths rigid
 * - Theme-aware colors with crisp visibility in both Light and Dark themes
 * - Dedicated equipment & posture geometry for every single exercise archetype
 * - Green posture-alignment guideline overlay & coral muscle-activation halo
 * - Accurately synchronized concentric/eccentric phase & breathing cues
 * - Play/Pause, 0.5x Slow-Mo, manual phase scrubber, and optional video tab
 */
@Composable
fun ExerciseDemonstrationPlayer(
    archetype: AnimationArchetype,
    exerciseName: String,
    exerciseId: String = "",
    videoUri: String? = null,
    modifier: Modifier = Modifier
) {
    var isPlaying by remember { mutableStateOf(true) }
    var slowMo by remember { mutableStateOf(false) }
    var manualPhase by remember { mutableFloatStateOf(0f) }
    var showVideo by remember { mutableStateOf(false) }
    var videoFailed by remember { mutableStateOf(false) }

    val durationMs = when {
        archetype == AnimationArchetype.SUN_FLOW -> if (slowMo) 9600 else 5800
        archetype == AnimationArchetype.PLANK || archetype == AnimationArchetype.WALL_SIT -> if (slowMo) 6400 else 4200
        else -> if (slowMo) 5400 else 3000
    }
    val infiniteTransition = rememberInfiniteTransition(label = "exercise_motion")
    val autoPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    val phase = if (isPlaying) autoPhase else manualPhase
    val t = ((1f - cos(phase * 2f * PI.toFloat())) / 2f).coerceIn(0f, 1f)

    // Accurate phase direction synced to whether 0->0.5 is exertion (exhale) or lowering (inhale)
    val isOutbound = phase < 0.5f
    val isExhale = if (archetype.exhaleOnOutbound) isOutbound else !isOutbound
    val phaseLabel = when {
        archetype == AnimationArchetype.PLANK || archetype == AnimationArchetype.WALL_SIT || archetype == AnimationArchetype.CARRY ->
            archetype.outboundLabel
        archetype == AnimationArchetype.SUN_FLOW -> when {
            phase < 0.33f -> "Forward Fold"
            phase < 0.66f -> "Downward Dog"
            else -> "Overhead Reach"
        }
        phase < 0.12f || phase > 0.88f -> "Start Position"
        phase < 0.43f -> archetype.outboundLabel
        phase <= 0.57f -> archetype.peakLabel
        else -> archetype.returnLabel
    }
    val breathLabel = if (isExhale) archetype.exhalePhase else archetype.inhalePhase

    val primaryColor = MaterialTheme.colorScheme.primary
    val accentColor = MaterialTheme.colorScheme.secondary
    val surfaceBg = MaterialTheme.colorScheme.surfaceContainerHigh
    val surfaceBgLow = MaterialTheme.colorScheme.surfaceContainerLow
    val palette = RigPalette(
        body = MaterialTheme.colorScheme.onSurface,
        bodyBack = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.40f),
        joint = primaryColor,
        accent = accentColor,
        equipment = MaterialTheme.colorScheme.outline,
        guideGood = primaryColor,
        floor = primaryColor.copy(alpha = 0.55f),
        eye = surfaceBgLow,
        propFill = surfaceBgLow
    )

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
                        label = { Text(if (showVideo) "Form Guide" else "Video Demo") },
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
                        text = archetype.label,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(235.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.verticalGradient(colors = listOf(surfaceBg, surfaceBgLow)))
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
                        val w = size.width
                        val h = size.height
                        val floorY = h * 0.84f

                        val gridColor = primaryColor.copy(alpha = 0.08f)
                        for (i in 1..4) {
                            drawLine(
                                color = gridColor,
                                start = Offset(0f, h * i / 5f),
                                end = Offset(w, h * i / 5f),
                                strokeWidth = 1.dp.toPx()
                            )
                        }
                        drawLine(
                            color = palette.floor,
                            start = Offset(w * 0.08f, floorY),
                            end = Offset(w * 0.92f, floorY),
                            strokeWidth = 3.dp.toPx(),
                            cap = StrokeCap.Round
                        )

                        drawExerciseForm(
                            archetype = archetype,
                            exerciseId = exerciseId.ifBlank { exerciseName },
                            phase = phase,
                            t = t,
                            palette = palette
                        )
                    }
                }

                if (!showVideo) {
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
                    text = "${if (slowMo) "0.5x Slow-Motion" else "1.0x Normal Tempo"}  •  Dashed line shows posture alignment  •  $exerciseName",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
