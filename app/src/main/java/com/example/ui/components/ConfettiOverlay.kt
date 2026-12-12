package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiSpec(
    val xFrac: Float,
    val yOffsetFrac: Float,
    val speedFracPerSec: Float,
    val swayPhase: Float,
    val swayAmpDp: Float,
    val spinSpeedDegPerSec: Float,
    val widthDp: Float,
    val heightDp: Float,
    val color: Color
)

private val ConfettiColors = listOf(
    Color(0xFF38BDF8),
    Color(0xFFF43F5E),
    Color(0xFFF59E0B),
    Color(0xFF10B981),
    Color(0xFFA855F7),
    Color(0xFFEC4899)
)

@Composable
fun ConfettiOverlay(
    active: Boolean,
    modifier: Modifier = Modifier
) {
    if (!active) return

    val pieces = remember {
        val rng = Random(2026)
        List(28) { idx ->
            ConfettiSpec(
                xFrac = rng.nextFloat(),
                yOffsetFrac = -rng.nextFloat(),
                speedFracPerSec = 0.22f + rng.nextFloat() * 0.26f,
                swayPhase = rng.nextFloat() * 6.28f,
                swayAmpDp = 10f + rng.nextFloat() * 18f,
                spinSpeedDegPerSec = (rng.nextFloat() - 0.5f) * 320f,
                widthDp = 7f + rng.nextFloat() * 6f,
                heightDp = 11f + rng.nextFloat() * 8f,
                color = ConfettiColors[idx % ConfettiColors.size]
            )
        }
    }

    var elapsedNanos by remember { mutableLongStateOf(0L) }

    LaunchedEffect(active) {
        val start = withFrameNanos { it }
        while (true) {
            withFrameNanos { now ->
                elapsedNanos = now - start
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val t = elapsedNanos / 1_000_000_000f
        for (piece in pieces) {
            val yFrac = ((piece.yOffsetFrac + t * piece.speedFracPerSec) % 1.15f + 1.15f) % 1.15f - 0.08f
            val swayPx = sin(t * 2.4f + piece.swayPhase) * piece.swayAmpDp.dp.toPx()
            val cx = piece.xFrac * size.width + swayPx
            val cy = yFrac * size.height
            val w = piece.widthDp.dp.toPx()
            val h = piece.heightDp.dp.toPx()
            rotate(degrees = t * piece.spinSpeedDegPerSec, pivot = Offset(cx, cy)) {
                drawRect(
                    color = piece.color.copy(alpha = 0.88f),
                    topLeft = Offset(cx - w / 2f, cy - h / 2f),
                    size = Size(w, h)
                )
            }
        }
    }
}
