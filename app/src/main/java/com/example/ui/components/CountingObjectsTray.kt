package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.model.CountingObjectType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CountingObjectsTray(
    objectType: CountingObjectType,
    count: Int,
    modifier: Modifier = Modifier
) {
    val itemSize = when {
        count <= 6 -> 36.dp
        count <= 12 -> 30.dp
        else -> 26.dp
    }

    FlowRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, androidx.compose.ui.Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        maxItemsInEachRow = 6
    ) {
        repeat(count) {
            Canvas(modifier = Modifier.size(itemSize)) {
                when (objectType) {
                    CountingObjectType.APPLE -> drawCuteApple()
                    CountingObjectType.STAR -> drawCuteStar()
                    CountingObjectType.FISH -> drawCuteFish()
                    CountingObjectType.ORANGE -> drawCuteOrange()
                    CountingObjectType.BUTTERFLY -> drawCuteButterfly()
                }
            }
        }
    }
}

private fun DrawScope.drawCuteApple() {
    val w = size.width
    val h = size.height
    // Apple body
    drawCircle(
        color = Color(0xFFEF4444),
        radius = w * 0.36f,
        center = Offset(w * 0.50f, h * 0.58f)
    )
    // Highlight
    drawCircle(
        color = Color(0x66FFFFFF),
        radius = w * 0.10f,
        center = Offset(w * 0.36f, h * 0.45f)
    )
    // Stem
    drawLine(
        color = Color(0xFF78350F),
        start = Offset(w * 0.50f, h * 0.28f),
        end = Offset(w * 0.53f, h * 0.12f),
        strokeWidth = w * 0.08f,
        cap = StrokeCap.Round
    )
    // Leaf
    drawOval(
        color = Color(0xFF22C55E),
        topLeft = Offset(w * 0.52f, h * 0.12f),
        size = Size(w * 0.24f, h * 0.14f)
    )
}

private fun DrawScope.drawCuteStar() {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val outer = size.minDimension * 0.46f
    val inner = outer * 0.46f
    val path = Path()
    var angle = -PI / 2.0
    val step = PI / 5.0
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outer else inner
        val x = cx + (cos(angle) * r).toFloat()
        val y = cy + (sin(angle) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        angle += step
    }
    path.close()
    drawPath(path = path, color = Color(0xFFF59E0B))
    drawPath(path = path, color = Color(0xFFFDE68A), style = Stroke(width = size.minDimension * 0.06f))
}

private fun DrawScope.drawCuteFish() {
    val w = size.width
    val h = size.height
    // Tail fin
    val tail = Path().apply {
        moveTo(w * 0.28f, h * 0.50f)
        lineTo(w * 0.08f, h * 0.26f)
        lineTo(w * 0.08f, h * 0.74f)
        close()
    }
    drawPath(tail, color = Color(0xFFFB923C))
    // Body
    drawOval(
        color = Color(0xFF0EA5E9),
        topLeft = Offset(w * 0.22f, h * 0.24f),
        size = Size(w * 0.68f, h * 0.52f)
    )
    // Eye
    drawCircle(
        color = Color.White,
        radius = w * 0.08f,
        center = Offset(w * 0.72f, h * 0.44f)
    )
    drawCircle(
        color = Color(0xFF0F172A),
        radius = w * 0.04f,
        center = Offset(w * 0.74f, h * 0.44f)
    )
}

private fun DrawScope.drawCuteOrange() {
    val w = size.width
    val h = size.height
    drawCircle(
        color = Color(0xFFF97316),
        radius = w * 0.37f,
        center = Offset(w * 0.50f, h * 0.56f)
    )
    drawCircle(
        color = Color(0x55FFFFFF),
        radius = w * 0.09f,
        center = Offset(w * 0.37f, h * 0.43f)
    )
    drawOval(
        color = Color(0xFF16A34A),
        topLeft = Offset(w * 0.48f, h * 0.12f),
        size = Size(w * 0.24f, h * 0.15f)
    )
}

private fun DrawScope.drawCuteButterfly() {
    val w = size.width
    val h = size.height
    // Upper wings
    drawCircle(color = Color(0xFFA855F7), radius = w * 0.23f, center = Offset(w * 0.30f, h * 0.38f))
    drawCircle(color = Color(0xFFA855F7), radius = w * 0.23f, center = Offset(w * 0.70f, h * 0.38f))
    // Lower wings
    drawCircle(color = Color(0xFFEC4899), radius = w * 0.18f, center = Offset(w * 0.33f, h * 0.64f))
    drawCircle(color = Color(0xFFEC4899), radius = w * 0.18f, center = Offset(w * 0.67f, h * 0.64f))
    // Body
    drawRoundRect(
        color = Color(0xFF1E293B),
        topLeft = Offset(w * 0.45f, h * 0.24f),
        size = Size(w * 0.10f, h * 0.54f),
        cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
    )
}
