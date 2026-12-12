package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.MascotMood
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Pure Jetpack Compose Canvas cartoon mascot ("Pip the Bubble Owl") with big expressive eyes,
 * visible cartoon hands, blinking idle bounce, rapid clapping + popping stars/hearts on correct
 * answers (1.5s), and a gentle encouraging head-tilt on wrong answers.
 */
@Composable
fun MascotCompanion(
    mood: MascotMood,
    modifier: Modifier = Modifier,
    size: Dp = 76.dp,
    animateIdle: Boolean = true,
    description: String = "Friendly Bubble Owl mascot"
) {
    val infiniteTransition = rememberInfiniteTransition(label = "mascot_animations")

    // Gentle idle bounce
    val idleBob by infiniteTransition.animateFloat(
        initialValue = -2.6f,
        targetValue = 2.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1050, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "idle_bob"
    )

    // Natural eye blink cycle every ~3.2s
    val blinkCycle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "eye_blink"
    )

    // Rapid clapping rhythm for CHEERING state (~175ms per clap)
    val clapPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 175, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rapid_clap"
    )

    // Popping stars & hearts phase
    val burstPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 750, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "star_heart_burst"
    )

    val jumpOffsetDp by animateFloatAsState(
        targetValue = when (mood) {
            MascotMood.CHEERING -> -8f
            MascotMood.SURPRISED -> 0f
            MascotMood.IDLE -> 0f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "mascot_jump"
    )

    val mascotScale by animateFloatAsState(
        targetValue = when (mood) {
            MascotMood.CHEERING -> 1.09f
            MascotMood.SURPRISED -> 0.98f
            MascotMood.IDLE -> 1.0f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "mascot_scale"
    )

    // Gentle encouraging head/body tilt on wrong answers
    val tiltDeg by animateFloatAsState(
        targetValue = when (mood) {
            MascotMood.CHEERING -> 0f
            MascotMood.SURPRISED -> 11f
            MascotMood.IDLE -> 0f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "mascot_tilt"
    )

    val reusablePath = remember { Path() }

    Box(
        modifier = modifier
            .size(size)
            .testTag("mascot_companion")
            .semantics { contentDescription = description }
            .graphicsLayer {
                val bobPx = if (animateIdle && mood == MascotMood.IDLE) {
                    idleBob.dp.toPx()
                } else if (mood == MascotMood.CHEERING) {
                    (-4f * clapPhase).dp.toPx()
                } else {
                    0f
                }
                translationY = jumpOffsetDp.dp.toPx() + bobPx
                scaleX = mascotScale
                scaleY = mascotScale
                rotationZ = tiltDeg
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w * 0.5f

            // Ground shadow
            drawOval(
                color = Color(0x2E0369A1),
                topLeft = Offset(w * 0.22f, h * 0.89f),
                size = Size(w * 0.56f, h * 0.085f)
            )

            // Popping stars & hearts around the mascot during clapping celebration
            if (mood == MascotMood.CHEERING) {
                drawPoppingStarsAndHearts(
                    path = reusablePath,
                    w = w,
                    h = h,
                    phase = burstPhase
                )
            }

            // Cute ear tufts
            val tuftColor = Color(0xFF0D9488)
            reusablePath.reset()
            reusablePath.moveTo(w * 0.24f, h * 0.27f)
            reusablePath.lineTo(w * 0.16f, h * 0.11f)
            reusablePath.lineTo(w * 0.35f, h * 0.19f)
            reusablePath.close()
            drawPath(reusablePath, color = tuftColor)

            reusablePath.reset()
            reusablePath.moveTo(w * 0.76f, h * 0.27f)
            reusablePath.lineTo(w * 0.84f, h * 0.11f)
            reusablePath.lineTo(w * 0.65f, h * 0.19f)
            reusablePath.close()
            drawPath(reusablePath, color = tuftColor)

            // Side wing shoulders
            drawOval(
                color = tuftColor,
                topLeft = Offset(w * 0.10f, h * 0.48f),
                size = Size(w * 0.17f, h * 0.24f)
            )
            drawOval(
                color = tuftColor,
                topLeft = Offset(w * 0.73f, h * 0.48f),
                size = Size(w * 0.17f, h * 0.24f)
            )

            // Plump glossy cartoon body
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF34D399), Color(0xFF0EA5E9))
                ),
                topLeft = Offset(w * 0.18f, h * 0.16f),
                size = Size(w * 0.64f, h * 0.71f),
                cornerRadius = CornerRadius(w * 0.32f, w * 0.32f)
            )

            // Forehead gloss highlight
            drawOval(
                color = Color.White.copy(alpha = 0.28f),
                topLeft = Offset(w * 0.28f, h * 0.19f),
                size = Size(w * 0.44f, h * 0.12f)
            )

            // Warm cream belly patch
            drawOval(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFEF9C3), Color(0xFFFDE68A))
                ),
                topLeft = Offset(w * 0.29f, h * 0.57f),
                size = Size(w * 0.42f, h * 0.27f)
            )

            // Orange cartoon feet
            val footColor = Color(0xFFF59E0B)
            drawRoundRect(
                color = footColor,
                topLeft = Offset(w * 0.33f, h * 0.84f),
                size = Size(w * 0.12f, h * 0.065f),
                cornerRadius = CornerRadius(w * 0.035f, w * 0.035f)
            )
            drawRoundRect(
                color = footColor,
                topLeft = Offset(w * 0.55f, h * 0.84f),
                size = Size(w * 0.12f, h * 0.065f),
                cornerRadius = CornerRadius(w * 0.035f, w * 0.035f)
            )

            // Big white expressive eye circles
            val leftEye = Offset(w * 0.37f, h * 0.38f)
            val rightEye = Offset(w * 0.63f, h * 0.38f)
            val eyeMaskR = w * 0.145f
            drawCircle(color = Color.White, radius = eyeMaskR, center = leftEye)
            drawCircle(color = Color.White, radius = eyeMaskR, center = rightEye)
            drawCircle(
                color = Color(0xFF2DD4BF).copy(alpha = 0.65f),
                radius = eyeMaskR,
                center = leftEye,
                style = Stroke(width = w * 0.022f)
            )
            drawCircle(
                color = Color(0xFF2DD4BF).copy(alpha = 0.65f),
                radius = eyeMaskR,
                center = rightEye,
                style = Stroke(width = w * 0.022f)
            )

            // Rosy cheeks
            drawOval(
                color = Color(0xAAFB7185),
                topLeft = Offset(w * 0.21f, h * 0.46f),
                size = Size(w * 0.105f, h * 0.06f)
            )
            drawOval(
                color = Color(0xAAFB7185),
                topLeft = Offset(w * 0.685f, h * 0.46f),
                size = Size(w * 0.105f, h * 0.06f)
            )

            // Eyes & Smile Expression
            val isBlinking = animateIdle && mood == MascotMood.IDLE && blinkCycle > 0.90f
            when (mood) {
                MascotMood.CHEERING -> {
                    // Big joyful sparkling eyes + wide happy smile!
                    drawHappySparkleEye(leftEye, w)
                    drawHappySparkleEye(rightEye, w)

                    // Tiny orange nose dot
                    drawOval(
                        color = Color(0xFFF59E0B),
                        topLeft = Offset(cx - w * 0.045f, h * 0.43f),
                        size = Size(w * 0.09f, h * 0.055f)
                    )

                    // Big open joyful smile with rosy tongue
                    reusablePath.reset()
                    reusablePath.moveTo(cx - w * 0.12f, h * 0.495f)
                    reusablePath.quadraticTo(cx, h * 0.625f, cx + w * 0.12f, h * 0.495f)
                    reusablePath.close()
                    drawPath(reusablePath, color = Color(0xFF7F1D1D))
                    drawOval(
                        color = Color(0xFFFB7185),
                        topLeft = Offset(cx - w * 0.06f, h * 0.535f),
                        size = Size(w * 0.12f, h * 0.045f)
                    )
                    drawPath(
                        reusablePath,
                        color = Color(0xFF0F2942),
                        style = Stroke(width = w * 0.022f, cap = StrokeCap.Round)
                    )
                }

                MascotMood.SURPRISED -> {
                    // Big empathetic eyes + encouraging brows + gentle reassuring smile
                    val pupilR = w * 0.068f
                    drawCircle(color = Color(0xFF0F2942), radius = pupilR, center = leftEye)
                    drawCircle(color = Color(0xFF0F2942), radius = pupilR, center = rightEye)
                    drawCircle(
                        color = Color.White,
                        radius = w * 0.024f,
                        center = Offset(leftEye.x - w * 0.022f, leftEye.y - w * 0.024f)
                    )
                    drawCircle(
                        color = Color.White,
                        radius = w * 0.024f,
                        center = Offset(rightEye.x - w * 0.022f, rightEye.y - w * 0.024f)
                    )

                    // Warm slanted encouraging eyebrows
                    val browStroke = Stroke(width = w * 0.028f, cap = StrokeCap.Round)
                    drawLine(
                        color = Color(0xFF0F2942),
                        start = Offset(leftEye.x - w * 0.09f, h * 0.24f),
                        end = Offset(leftEye.x + w * 0.07f, h * 0.21f),
                        strokeWidth = browStroke.width,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color(0xFF0F2942),
                        start = Offset(rightEye.x - w * 0.07f, h * 0.21f),
                        end = Offset(rightEye.x + w * 0.09f, h * 0.24f),
                        strokeWidth = browStroke.width,
                        cap = StrokeCap.Round
                    )

                    // Small orange beak + soft encouraging smile
                    drawOval(
                        color = Color(0xFFF59E0B),
                        topLeft = Offset(cx - w * 0.042f, h * 0.435f),
                        size = Size(w * 0.084f, h * 0.052f)
                    )
                    drawArc(
                        color = Color(0xFF0F2942),
                        startAngle = 20f,
                        sweepAngle = 140f,
                        useCenter = false,
                        topLeft = Offset(cx - w * 0.085f, h * 0.485f),
                        size = Size(w * 0.17f, h * 0.08f),
                        style = Stroke(width = w * 0.026f, cap = StrokeCap.Round)
                    )
                }

                MascotMood.IDLE -> {
                    if (isBlinking) {
                        val blinkStroke = Stroke(width = w * 0.036f, cap = StrokeCap.Round)
                        drawArc(
                            color = Color(0xFF0F2942),
                            startAngle = 10f,
                            sweepAngle = 160f,
                            useCenter = false,
                            topLeft = Offset(leftEye.x - w * 0.08f, leftEye.y - w * 0.02f),
                            size = Size(w * 0.16f, w * 0.07f),
                            style = blinkStroke
                        )
                        drawArc(
                            color = Color(0xFF0F2942),
                            startAngle = 10f,
                            sweepAngle = 160f,
                            useCenter = false,
                            topLeft = Offset(rightEye.x - w * 0.08f, rightEye.y - w * 0.02f),
                            size = Size(w * 0.16f, w * 0.07f),
                            style = blinkStroke
                        )
                    } else {
                        val pupilR = w * 0.076f
                        drawCircle(color = Color(0xFF0F2942), radius = pupilR, center = leftEye)
                        drawCircle(color = Color(0xFF0F2942), radius = pupilR, center = rightEye)
                        drawCircle(
                            color = Color.White,
                            radius = w * 0.028f,
                            center = Offset(leftEye.x - w * 0.026f, leftEye.y - w * 0.028f)
                        )
                        drawCircle(
                            color = Color.White,
                            radius = w * 0.028f,
                            center = Offset(rightEye.x - w * 0.026f, rightEye.y - w * 0.028f)
                        )
                    }

                    // Cute little nose + friendly smile
                    drawOval(
                        color = Color(0xFFF59E0B),
                        topLeft = Offset(cx - w * 0.045f, h * 0.435f),
                        size = Size(w * 0.09f, h * 0.052f)
                    )
                    drawArc(
                        color = Color(0xFF0F2942),
                        startAngle = 15f,
                        sweepAngle = 150f,
                        useCenter = false,
                        topLeft = Offset(cx - w * 0.095f, h * 0.485f),
                        size = Size(w * 0.19f, h * 0.09f),
                        style = Stroke(width = w * 0.028f, cap = StrokeCap.Round)
                    )
                }
            }

            // Visible cartoon arms & clapping hands!
            drawCartoonHands(
                w = w,
                h = h,
                mood = mood,
                clapPhase = clapPhase
            )
        }
    }
}

private fun DrawScope.drawHappySparkleEye(center: Offset, w: Float) {
    drawArc(
        color = Color(0xFF0F2942),
        startAngle = 195f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(center.x - w * 0.08f, center.y - w * 0.04f),
        size = Size(w * 0.16f, w * 0.13f),
        style = Stroke(width = w * 0.042f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawCartoonHands(
    w: Float,
    h: Float,
    mood: MascotMood,
    clapPhase: Float
) {
    val handFill = Color(0xFFFEF08A)
    val handBorder = Color(0xFFF59E0B)
    val armColor = Color(0xFF0D9488)
    val handRadius = w * 0.082f

    when (mood) {
        MascotMood.CHEERING -> {
            // Two hands rapidly clapping together in front of the tummy!
            // clapPhase = 0f (open slightly) -> 1f (touching at center!)
            val openOffset = (1f - clapPhase) * w * 0.13f
            val leftHandCenter = Offset(w * 0.435f - openOffset, h * 0.65f)
            val rightHandCenter = Offset(w * 0.565f + openOffset, h * 0.65f)

            drawLine(
                color = armColor,
                start = Offset(w * 0.21f, h * 0.58f),
                end = leftHandCenter,
                strokeWidth = w * 0.075f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = armColor,
                start = Offset(w * 0.79f, h * 0.58f),
                end = rightHandCenter,
                strokeWidth = w * 0.075f,
                cap = StrokeCap.Round
            )

            drawCircle(color = handFill, radius = handRadius, center = leftHandCenter)
            drawCircle(
                color = handBorder,
                radius = handRadius,
                center = leftHandCenter,
                style = Stroke(width = w * 0.022f)
            )
            drawCircle(color = handFill, radius = handRadius, center = rightHandCenter)
            drawCircle(
                color = handBorder,
                radius = handRadius,
                center = rightHandCenter,
                style = Stroke(width = w * 0.022f)
            )

            // Clap impact burst lines when hands meet!
            if (clapPhase > 0.72f) {
                val burstAlpha = ((clapPhase - 0.72f) / 0.28f).coerceIn(0f, 1f)
                val cx = w * 0.5f
                val cy = h * 0.62f
                for (angleDeg in listOf(-125f, -90f, -55f)) {
                    val rad = angleDeg * (PI / 180.0)
                    val p1 = Offset(cx + (cos(rad) * w * 0.09f).toFloat(), cy + (sin(rad) * w * 0.09f).toFloat())
                    val p2 = Offset(cx + (cos(rad) * w * 0.16f).toFloat(), cy + (sin(rad) * w * 0.16f).toFloat())
                    drawLine(
                        color = Color(0xFFFDE047).copy(alpha = burstAlpha),
                        start = p1,
                        end = p2,
                        strokeWidth = w * 0.025f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }

        MascotMood.SURPRISED -> {
            // Supportive cheering-on hands
            val leftHand = Offset(w * 0.18f, h * 0.64f)
            val rightHand = Offset(w * 0.80f, h * 0.56f)
            drawLine(
                color = armColor,
                start = Offset(w * 0.22f, h * 0.56f),
                end = leftHand,
                strokeWidth = w * 0.07f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = armColor,
                start = Offset(w * 0.78f, h * 0.56f),
                end = rightHand,
                strokeWidth = w * 0.07f,
                cap = StrokeCap.Round
            )
            drawCircle(color = handFill, radius = handRadius, center = leftHand)
            drawCircle(color = handBorder, radius = handRadius, center = leftHand, style = Stroke(width = w * 0.02f))
            drawCircle(color = handFill, radius = handRadius, center = rightHand)
            drawCircle(color = handBorder, radius = handRadius, center = rightHand, style = Stroke(width = w * 0.02f))
        }

        MascotMood.IDLE -> {
            // Relaxed friendly cartoon hands resting by sides
            val leftHand = Offset(w * 0.19f, h * 0.66f)
            val rightHand = Offset(w * 0.81f, h * 0.66f)
            drawCircle(color = handFill, radius = handRadius * 0.92f, center = leftHand)
            drawCircle(color = handBorder, radius = handRadius * 0.92f, center = leftHand, style = Stroke(width = w * 0.02f))
            drawCircle(color = handFill, radius = handRadius * 0.92f, center = rightHand)
            drawCircle(color = handBorder, radius = handRadius * 0.92f, center = rightHand, style = Stroke(width = w * 0.02f))
        }
    }
}

private fun DrawScope.drawPoppingStarsAndHearts(
    path: Path,
    w: Float,
    h: Float,
    phase: Float
) {
    val alpha = if (phase < 0.75f) 1f else (1f - (phase - 0.75f) / 0.25f).coerceIn(0f, 1f)
    val lift = phase * h * 0.14f

    // 3 Tiny Gold Stars popping around the mascot
    val starCenters = listOf(
        Offset(w * 0.10f, h * 0.26f - lift),
        Offset(w * 0.89f, h * 0.22f - lift),
        Offset(w * 0.50f, h * 0.06f - lift * 0.6f)
    )
    starCenters.forEachIndexed { idx, center ->
        val r = w * (0.065f + 0.015f * sin(phase * PI.toFloat()))
        fillTinyStarPath(path, center, outerRadius = r, innerRadius = r * 0.45f)
        rotate(degrees = phase * 90f + idx * 25f, pivot = center) {
            drawPath(path, color = Color(0xFFFACC15).copy(alpha = alpha))
            drawPath(path, color = Color.White.copy(alpha = alpha * 0.9f), style = Stroke(width = w * 0.012f))
        }
    }

    // 2 Tiny Pink Hearts popping on left/right
    val heartCenters = listOf(
        Offset(w * 0.08f, h * 0.50f - lift * 0.8f),
        Offset(w * 0.92f, h * 0.46f - lift * 0.8f)
    )
    heartCenters.forEach { center ->
        fillTinyHeartPath(path, center, size = w * 0.105f)
        drawPath(path, color = Color(0xFFFF4D6D).copy(alpha = alpha))
    }
}

private fun fillTinyStarPath(
    path: Path,
    center: Offset,
    outerRadius: Float,
    innerRadius: Float
) {
    path.reset()
    val step = PI / 5.0
    var angle = -PI / 2.0
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val x = center.x + (cos(angle) * r).toFloat()
        val y = center.y + (sin(angle) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        angle += step
    }
    path.close()
}

private fun fillTinyHeartPath(
    path: Path,
    center: Offset,
    size: Float
) {
    val half = size / 2f
    path.reset()
    path.moveTo(center.x, center.y + half * 0.85f)
    path.cubicTo(
        center.x - size * 0.85f, center.y + half * 0.15f,
        center.x - size * 0.65f, center.y - size * 0.65f,
        center.x, center.y - half * 0.25f
    )
    path.cubicTo(
        center.x + size * 0.65f, center.y - size * 0.65f,
        center.x + size * 0.85f, center.y + half * 0.15f,
        center.x, center.y + half * 0.85f
    )
    path.close()
}
