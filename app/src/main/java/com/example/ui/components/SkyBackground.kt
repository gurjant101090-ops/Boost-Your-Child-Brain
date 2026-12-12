package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.AmbientBubble
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.GlassBorderLight
import com.example.ui.theme.SkyDayBottom
import com.example.ui.theme.SkyDayMid
import com.example.ui.theme.SkyDayTop
import com.example.ui.theme.SkyDayUpperMid
import com.example.ui.theme.SkyNightBottom
import com.example.ui.theme.SkyNightMid
import com.example.ui.theme.SkyNightTop
import com.example.ui.theme.SkyNightUpperMid
import com.example.ui.theme.SurfaceGlassDark
import com.example.ui.theme.SurfaceGlassLight
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun SkyBackground(
    modifier: Modifier = Modifier,
    animateAmbientBubbles: Boolean = true,
    content: @Composable () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val backgroundBrush = remember(isDark) {
        val gradientColors = if (isDark) {
            listOf(SkyNightTop, SkyNightUpperMid, SkyNightMid, SkyNightBottom)
        } else {
            listOf(SkyDayTop, SkyDayUpperMid, SkyDayMid, SkyDayBottom)
        }
        Brush.verticalGradient(colors = gradientColors)
    }

    val ambientBubbles = remember {
        val rng = Random(42)
        List(12) {
            AmbientBubble(
                xFraction = rng.nextFloat(),
                yFraction = rng.nextFloat(),
                radiusDp = 5f + rng.nextFloat() * 13f,
                speedFractionPerSec = 0.022f + rng.nextFloat() * 0.032f,
                swayPhase = rng.nextFloat() * 6.28f,
                alpha = 0.16f + rng.nextFloat() * 0.22f
            )
        }
    }

    val sparkleSpecks = remember {
        val rng = Random(99)
        List(14) {
            Triple(rng.nextFloat(), rng.nextFloat(), 1.8f + rng.nextFloat() * 2.4f)
        }
    }

    val wavePath = remember { Path() }
    val waveBackPath = remember { Path() }

    var elapsedNanos by remember { mutableLongStateOf(0L) }

    LaunchedEffect(animateAmbientBubbles) {
        if (!animateAmbientBubbles) return@LaunchedEffect
        val startNanos = withFrameNanos { it }
        while (true) {
            withFrameNanos { now ->
                elapsedNanos = now - startNanos
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(brush = backgroundBrush)
            if (size.width <= 1f || size.height <= 1f) return@Canvas

            // Sunlit underwater caustic light shafts from upper sky
            val rayColor = if (isDark) Color(0x1438BDF8) else Color(0x28FFFFFF)
            for (i in 0..2) {
                val startX = size.width * (0.14f + i * 0.30f)
                val rayPath = Path().apply {
                    moveTo(startX, 0f)
                    lineTo(startX + size.width * 0.14f, 0f)
                    lineTo(startX + size.width * 0.34f, size.height * 0.78f)
                    lineTo(startX - size.width * 0.04f, size.height * 0.78f)
                    close()
                }
                drawPath(path = rayPath, color = rayColor)
            }

            // Radiant sun/moon halo
            val glowColor = if (isDark) Color(0x2E38BDF8) else Color(0x5CFFFFFF)
            val haloRadius = (size.minDimension * 0.65f).coerceAtLeast(1f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glowColor, Color.Transparent),
                    center = Offset(size.width * 0.20f, size.height * 0.10f),
                    radius = haloRadius
                ),
                radius = haloRadius,
                center = Offset(size.width * 0.20f, size.height * 0.10f)
            )

            // Soft layered ocean-floor wave silhouettes at bottom
            val w = size.width
            val h = size.height
            waveBackPath.reset()
            waveBackPath.moveTo(0f, h * 0.87f)
            waveBackPath.cubicTo(
                w * 0.28f, h * 0.82f,
                w * 0.68f, h * 0.92f,
                w, h * 0.85f
            )
            waveBackPath.lineTo(w, h)
            waveBackPath.lineTo(0f, h)
            waveBackPath.close()
            drawPath(
                path = waveBackPath,
                color = if (isDark) Color(0x330284C7) else Color(0x380284C7)
            )

            wavePath.reset()
            wavePath.moveTo(0f, h * 0.92f)
            wavePath.cubicTo(
                w * 0.35f, h * 0.96f,
                w * 0.65f, h * 0.88f,
                w, h * 0.93f
            )
            wavePath.lineTo(w, h)
            wavePath.lineTo(0f, h)
            wavePath.close()
            drawPath(
                path = wavePath,
                color = if (isDark) Color(0x4D075985) else Color(0x440369A1)
            )

            val t = elapsedNanos / 1_000_000_000f

            // Subtle twinkling ambient stardust particles
            for ((idx, speck) in sparkleSpecks.withIndex()) {
                val pulse = 0.35f + 0.65f * ((sin(t * 1.8f + idx * 1.1f) + 1f) * 0.5f)
                drawCircle(
                    color = Color.White.copy(alpha = 0.38f * pulse),
                    radius = speck.third.dp.toPx(),
                    center = Offset(speck.first * w, speck.second * h * 0.85f)
                )
            }

            // Ambient rising soap bubbles
            val strokeBase = if (isDark) Color(0xFF7DD3FC) else Color.White
            for (b in ambientBubbles) {
                val yFrac = ((b.yFraction - t * b.speedFractionPerSec) % 1.15f + 1.15f) % 1.15f - 0.08f
                val swayX = sin(t * 0.9f + b.swayPhase) * 14.dp.toPx()
                val center = Offset(
                    x = b.xFraction * size.width + swayX,
                    y = yFrac * size.height
                )
                val r = b.radiusDp.dp.toPx()
                drawCircle(
                    color = strokeBase.copy(alpha = b.alpha * 0.40f),
                    radius = r,
                    center = center
                )
                drawCircle(
                    color = strokeBase.copy(alpha = b.alpha),
                    radius = r,
                    center = center,
                    style = Stroke(width = 1.25.dp.toPx())
                )
                drawCircle(
                    color = Color.White.copy(alpha = b.alpha * 0.95f),
                    radius = r * 0.22f,
                    center = Offset(center.x - r * 0.34f, center.y - r * 0.34f)
                )
            }
        }
        content()
    }
}

/**
 * Glossy frosted glassmorphism card matching the Candy-Crush / Duolingo game aesthetic.
 */
@Composable
fun GlassGameCard(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.large,
    accentBorderColor: Color? = null,
    containerTint: Color? = null,
    elevation: Dp = 6.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val baseSurface = if (isDark) SurfaceGlassDark else SurfaceGlassLight
    val container = if (containerTint != null) {
        androidx.compose.ui.graphics.lerp(
            baseSurface,
            containerTint,
            if (isDark) 0.24f else 0.16f
        )
    } else {
        baseSurface
    }
    val borderBrush = Brush.verticalGradient(
        colors = listOf(
            if (isDark) GlassBorderDark else GlassBorderLight,
            (accentBorderColor ?: Color.White).copy(alpha = if (isDark) 0.45f else 0.72f)
        )
    )
    Card(
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = container),
        border = BorderStroke(1.8.dp, borderBrush),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation),
        modifier = modifier,
        content = content
    )
}

/**
 * Juicy tactile 3D Candy-Crush / Duolingo pill button with a darker bottom depth lip
 * and glossy top specular sheen.
 */
@Composable
fun Candy3DButton(
    onClick: () -> Unit,
    color: Color,
    modifier: Modifier = Modifier,
    lipColor: Color = lerp(color, Color(0xFF042F49), 0.36f),
    contentColor: Color = Color.White,
    cornerRadius: Dp = 20.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val interactionSource = remember { MutableInteractionSource() }
    val topGloss = lerp(color, Color.White, 0.22f)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .drawBehind {
                val corner = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
                val lipOffset = 4.dp.toPx()
                drawRoundRect(
                    color = lipColor,
                    topLeft = Offset(0f, lipOffset),
                    size = Size(size.width, (size.height - lipOffset * 0.3f).coerceAtLeast(0f)),
                    cornerRadius = corner
                )
            }
            .padding(bottom = 4.dp)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(topGloss, color)
                )
            )
            .drawBehind {
                val corner = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.26f),
                    topLeft = Offset(size.width * 0.06f, 2.dp.toPx()),
                    size = Size(size.width * 0.88f, size.height * 0.36f),
                    cornerRadius = corner
                )
            }
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = Color.White),
                role = Role.Button,
                onClick = onClick
            )
            .padding(contentPadding)
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                content = content
            )
        }
    }
}
