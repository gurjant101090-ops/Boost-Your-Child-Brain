package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BubbleMotionHandle
import com.example.model.BubbleState
import com.example.model.ParticleKind
import com.example.model.PopParticle
import com.example.model.ScorePopup
import com.example.ui.theme.BubbleCyanTint
import com.example.ui.theme.BubbleGoldTint
import com.example.ui.theme.BubbleLavenderTint
import com.example.ui.theme.BubbleMintTint
import com.example.ui.theme.BubbleRoseTint
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.InkDark
import com.example.ui.theme.MintSuccess
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val BubbleTints = listOf(
    BubbleCyanTint,
    BubbleLavenderTint,
    BubbleRoseTint,
    BubbleMintTint,
    BubbleGoldTint
)

private val WrongRed = Color(0xFFFF3355)
private val SparkleGreen = Color(0xFF22C55E)
private val SparkleGreenHighlight = Color(0xFFBBF7D0)

@Composable
fun FloatingBubbleNode(
    handle: BubbleMotionHandle,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val isDark = isSystemInDarkTheme()
    val tintColor = BubbleTints[handle.tintIndex % BubbleTints.size]
    val secondaryTint = BubbleTints[(handle.tintIndex + 2) % BubbleTints.size]

    val diameterDp = handle.radiusDp * 2f
    val bubbleDesc = stringResource(R.string.cd_answer_bubble, handle.label)
    val interactionSource = remember { MutableInteractionSource() }
    val diameterPx = with(density) { diameterDp.dp.toPx() }.coerceAtLeast(2f)
    val radiusPx = (diameterPx / 2f).coerceAtLeast(1f)

    // Pre-cache 3D sphere radial & iridescent rim Brushes outside draw pass for 60fps performance
    val floatingBodyBrush = remember(handle.tintIndex, isDark, radiusPx) {
        Brush.radialGradient(
            0.0f to Color.White.copy(alpha = if (isDark) 0.50f else 0.72f),
            0.34f to tintColor.copy(alpha = if (isDark) 0.42f else 0.36f),
            0.76f to tintColor.copy(alpha = if (isDark) 0.68f else 0.62f),
            0.94f to secondaryTint.copy(alpha = if (isDark) 0.78f else 0.70f),
            1.0f to Color.White.copy(alpha = 0.88f),
            center = Offset(radiusPx * 0.72f, radiusPx * 0.68f),
            radius = (radiusPx * 1.12f).coerceAtLeast(1f)
        )
    }
    val innerGlowBrush = remember(handle.tintIndex, radiusPx) {
        Brush.radialGradient(
            0.0f to Color.White.copy(alpha = 0.42f),
            0.55f to tintColor.copy(alpha = 0.16f),
            1.0f to Color.Transparent,
            center = Offset(radiusPx * 0.98f, radiusPx * 1.15f),
            radius = (radiusPx * 0.75f).coerceAtLeast(1f)
        )
    }
    val floatingStrokeBrush = remember(handle.tintIndex, diameterPx) {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.96f),
                tintColor.copy(alpha = 0.90f),
                secondaryTint.copy(alpha = 0.85f),
                Color.White.copy(alpha = 0.94f)
            ),
            start = Offset.Zero,
            end = Offset(diameterPx, diameterPx)
        )
    }

    val bubbleState = handle.bubbleState

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .graphicsLayer {
                // Read per-frame SnapshotState fields ONLY inside graphicsLayer (zero recompositions)
                val wobbleSin = sin(handle.wobblePhaseRad)
                val sx: Float
                val sy: Float
                val a: Float
                val shakeDp: Float
                when (handle.bubbleState) {
                    BubbleState.FLOATING -> {
                        sx = 1f + 0.036f * wobbleSin
                        sy = 1f - 0.036f * wobbleSin
                        a = 1f
                        shakeDp = 0f
                    }
                    BubbleState.POPPING_CORRECT -> {
                        val p = handle.effectProgress
                        val s = 1f + p * 0.48f
                        sx = s
                        sy = s
                        a = (1f - p).coerceIn(0f, 1f)
                        shakeDp = 0f
                    }
                    BubbleState.FIZZLING_WRONG -> {
                        val p = handle.effectProgress
                        val s = 1f - p * 0.24f
                        sx = s
                        sy = s
                        a = (1f - p).coerceIn(0f, 1f)
                        shakeDp = sin(p * 8f * PI.toFloat()) * 9f * (1f - p * 0.4f)
                    }
                }
                with(density) {
                    translationX = (handle.xDp - handle.radiusDp + shakeDp).dp.toPx()
                    translationY = (handle.yDp - handle.radiusDp).dp.toPx()
                }
                scaleX = sx
                scaleY = sy
                alpha = a
            }
            .size(diameterDp.dp)
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = Color.White),
                enabled = bubbleState == BubbleState.FLOATING,
                onClick = onTap
            )
            .testTag("bubble_${handle.label}")
            .semantics { contentDescription = bubbleDesc }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

            when (bubbleState) {
                BubbleState.FLOATING -> {
                    // Subtle ambient drop shadow / outer aura
                    drawCircle(
                        color = Color(0x28042F49),
                        radius = radius,
                        center = Offset(center.x, center.y + 2.dp.toPx())
                    )
                    // Translucent 3D candy-soap sphere body
                    drawCircle(
                        brush = floatingBodyBrush,
                        radius = radius - 1.5.dp.toPx(),
                        center = center
                    )
                    // Soft bottom-center inner refraction glow
                    drawCircle(
                        brush = innerGlowBrush,
                        radius = radius - 3.dp.toPx(),
                        center = center
                    )
                    // Glossy iridescent soap rim
                    drawCircle(
                        brush = floatingStrokeBrush,
                        radius = radius - 1.8.dp.toPx(),
                        center = center,
                        style = Stroke(width = 3.0.dp.toPx())
                    )
                    // Subtle bottom crescent bounce highlight
                    val bouncePad = radius * 0.16f
                    drawArc(
                        color = Color.White.copy(alpha = 0.46f),
                        startAngle = 32f,
                        sweepAngle = 116f,
                        useCenter = false,
                        topLeft = Offset(bouncePad, bouncePad),
                        size = Size(
                            width = size.width - bouncePad * 2f,
                            height = size.height - bouncePad * 2f
                        ),
                        style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                BubbleState.POPPING_CORRECT -> {
                    drawCircle(
                        color = SparkleGreen.copy(alpha = 0.30f),
                        radius = radius,
                        center = center
                    )
                    drawCircle(
                        color = SparkleGreenHighlight.copy(alpha = 0.55f),
                        radius = radius - 1.5.dp.toPx(),
                        center = center
                    )
                    drawCircle(
                        color = SparkleGreen,
                        radius = radius - 1.8.dp.toPx(),
                        center = center,
                        style = Stroke(width = 3.4.dp.toPx())
                    )
                }

                BubbleState.FIZZLING_WRONG -> {
                    drawCircle(
                        color = WrongRed.copy(alpha = 0.36f),
                        radius = radius,
                        center = center
                    )
                    drawCircle(
                        color = WrongRed,
                        radius = radius - 1.8.dp.toPx(),
                        center = center,
                        style = Stroke(width = 3.6.dp.toPx())
                    )
                }
            }

            // Crisp curved white candy specular highlight arc (top-left)
            val highlightPadding = radius * 0.22f
            drawArc(
                color = Color.White.copy(alpha = 0.94f),
                startAngle = 200f,
                sweepAngle = 60f,
                useCenter = false,
                topLeft = Offset(highlightPadding, highlightPadding),
                size = Size(
                    width = size.width - highlightPadding * 2f,
                    height = size.height - highlightPadding * 2f
                ),
                style = Stroke(width = 4.2.dp.toPx(), cap = StrokeCap.Round)
            )

            // Secondary glossy shine oval at upper left
            drawCircle(
                color = Color.White.copy(alpha = 0.88f),
                radius = radius * 0.085f,
                center = Offset(center.x - radius * 0.34f, center.y - radius * 0.58f)
            )

            // Tiny lower-right specular dot
            drawCircle(
                color = Color.White.copy(alpha = 0.78f),
                radius = radius * 0.07f,
                center = Offset(center.x + radius * 0.45f, center.y + radius * 0.45f)
            )
        }

        val displayText = handle.label
        val fontSizeSp = when {
            displayText.length >= 10 -> 11.5.sp
            displayText.length >= 8 -> 13.sp
            displayText.length >= 6 -> 15.sp
            displayText.length >= 4 -> 18.sp
            displayText.length == 3 -> 24.sp
            displayText.length == 2 -> 28.sp
            else -> 32.sp
        }
        val letterSpacingSp = if (displayText.length >= 7) (-0.3).sp else 0.sp
        Text(
            text = displayText,
            style = TextStyle(
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = fontSizeSp,
                letterSpacing = letterSpacingSp,
                color = when (bubbleState) {
                    BubbleState.FIZZLING_WRONG -> Color.White
                    else -> if (isDark) Color.White else InkDark
                },
                shadow = Shadow(
                    color = if (bubbleState == BubbleState.FIZZLING_WRONG || isDark) {
                        Color(0x88000000)
                    } else {
                        Color(0xAAFFFFFF)
                    },
                    offset = Offset(0f, 1.5f),
                    blurRadius = 3f
                )
            ),
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 6.dp)
        )
    }
}

@Composable
fun BubbleEffectsCanvas(
    particlesProvider: () -> List<PopParticle>,
    modifier: Modifier = Modifier
) {
    val reusableStarPath = remember { Path() }
    Canvas(modifier = modifier.fillMaxSize()) {
        val particles = particlesProvider()
        for (p in particles) {
            val alpha = (1f - p.lifeProgress).coerceIn(0f, 1f)
            val center = Offset(p.xDp.dp.toPx(), p.yDp.dp.toPx())

            when (p.kind) {
                ParticleKind.DROPLET -> {
                    val tint = BubbleTints[p.tintIndex % BubbleTints.size]
                    val radiusPx = p.radiusDp.dp.toPx() * (1f - p.lifeProgress * 0.40f)
                    drawCircle(
                        color = tint.copy(alpha = alpha * 0.75f),
                        radius = radiusPx,
                        center = center
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = alpha * 0.94f),
                        radius = radiusPx,
                        center = center,
                        style = Stroke(width = 1.3.dp.toPx())
                    )
                }

                ParticleKind.GREEN_STAR -> {
                    val outerRadiusPx = p.radiusDp.dp.toPx() * (1f - p.lifeProgress * 0.25f)
                    val innerRadiusPx = outerRadiusPx * 0.46f
                    fillStarPath(reusableStarPath, center, outerRadiusPx, innerRadiusPx, points = 5)
                    rotate(degrees = p.rotationDeg, pivot = center) {
                        drawPath(
                            path = reusableStarPath,
                            color = SparkleGreen.copy(alpha = alpha)
                        )
                        drawPath(
                            path = reusableStarPath,
                            color = SparkleGreenHighlight.copy(alpha = alpha * 0.95f),
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                    }
                }
            }
        }
    }
}

private fun fillStarPath(
    path: Path,
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    points: Int
) {
    path.reset()
    val angleStep = PI / points
    var angle = -PI / 2.0
    for (i in 0 until points * 2) {
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val x = center.x + (cos(angle) * r).toFloat()
        val y = center.y + (sin(angle) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        angle += angleStep
    }
    path.close()
}

@Composable
fun ScorePopupOverlay(
    popupsProvider: () -> List<ScorePopup>,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val popups = popupsProvider()
    Box(modifier = modifier.fillMaxSize()) {
        for (pop in popups) {
            val alpha = (1f - pop.lifeProgress).coerceIn(0f, 1f)
            val color = if (pop.isPositive) Color(0xFFECFDF5) else Color(0xFFFFE4EC)
            val shadowColor = if (pop.isPositive) MintSuccess else WrongRed
            Text(
                text = pop.text,
                style = TextStyle(
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = color,
                    shadow = Shadow(
                        color = shadowColor,
                        offset = Offset(0f, 2f),
                        blurRadius = 6f
                    )
                ),
                modifier = Modifier.graphicsLayer {
                    with(density) {
                        translationX = (pop.xDp - 36f).dp.toPx()
                        translationY = (pop.yDp - 16f).dp.toPx()
                    }
                    this.alpha = alpha
                }
            )
        }
    }
}
