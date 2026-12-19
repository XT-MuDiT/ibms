package com.example.ui.neo

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.NovaBodyFamily

data class NeoPoint(val label: String, val value: Float)
data class NeoSlice(val label: String, val value: Float, val color: Color)

/** Smooth line through the points: each segment is a cubic with horizontal tangents, so it never overshoots. */
private fun smoothPath(points: List<Offset>): Path {
    val path = Path()
    if (points.isEmpty()) return path
    path.moveTo(points[0].x, points[0].y)
    for (i in 1 until points.size) {
        val a = points[i - 1]
        val b = points[i]
        val mid = (a.x + b.x) / 2f
        path.cubicTo(mid, a.y, mid, b.y, b.x, b.y)
    }
    return path
}

/** A tiny trend line with a soft fill and a glowing end dot. It draws itself from left to right. */
@Composable
fun NeoSparkline(
    values: List<Float>,
    color: Color,
    modifier: Modifier = Modifier,
    fill: Boolean = true,
    strokeWidth: Dp = 2.5.dp
) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(values) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(1000, easing = FastOutSlowInEasing))
    }
    Canvas(modifier) {
        if (values.size < 2) return@Canvas
        val maxV = values.max()
        val minV = values.min()
        val range = if (maxV - minV > 0f) maxV - minV else 1f
        val padV = size.height * 0.14f
        val pts = values.mapIndexed { i, v ->
            Offset(
                x = size.width * i / (values.size - 1),
                y = padV + (size.height - 2 * padV) * (1f - (v - minV) / range)
            )
        }
        val line = smoothPath(pts)
        clipRect(right = size.width * progress.value) {
            if (fill) {
                val area = Path().apply {
                    addPath(line)
                    lineTo(size.width, size.height)
                    lineTo(0f, size.height)
                    close()
                }
                drawPath(area, Brush.verticalGradient(listOf(color.copy(alpha = 0.34f), Color.Transparent)))
            }
            drawPath(
                line,
                color,
                style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
        val end = pts.last()
        val a = ((progress.value - 0.85f) / 0.15f).coerceIn(0f, 1f)
        drawCircle(color.copy(alpha = 0.25f * a), radius = 9.dp.toPx(), center = end)
        drawCircle(color.copy(alpha = a), radius = 4.dp.toPx(), center = end)
    }
}

/**
 * Area chart with faint grid, day labels and a tooltip. Press or drag on the chart to read a value.
 * The last point is selected until you touch it.
 */
@Composable
fun NeoAreaChart(
    points: List<NeoPoint>,
    color: Color,
    modifier: Modifier = Modifier.fillMaxWidth().height(190.dp),
    valueFormat: (Float) -> String = { it.toInt().toString() }
) {
    val palette = LocalIbmsPalette.current
    val measurer = rememberTextMeasurer()
    val progress = remember { Animatable(0f) }
    LaunchedEffect(points) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(1100, easing = FastOutSlowInEasing))
    }
    var selected by remember(points) { mutableIntStateOf(-1) }
    val labelStyle = TextStyle(
        color = palette.textSecondary,
        fontSize = 10.sp,
        fontFamily = NovaBodyFamily,
        fontWeight = FontWeight.Bold
    )
    Canvas(
        modifier.pointerInput(points) {
            val left = 6.dp.toPx()
            val right = 6.dp.toPx()
            awaitPointerEventScope {
                while (true) {
                    val change = awaitPointerEvent().changes.firstOrNull() ?: continue
                    if (change.pressed && points.size > 1) {
                        val step = (size.width - left - right) / (points.size - 1)
                        selected = ((change.position.x - left) / step).let { Math.round(it) }.coerceIn(0, points.size - 1)
                    }
                }
            }
        }
    ) {
        if (points.size < 2) return@Canvas
        val left = 6.dp.toPx()
        val right = 6.dp.toPx()
        val top = 34.dp.toPx()
        val bottom = 24.dp.toPx()
        val w = size.width - left - right
        val h = size.height - top - bottom
        val maxV = (points.maxOf { it.value }).let { if (it <= 0f) 1f else it * 1.08f }
        fun xAt(i: Int) = left + w * i / (points.size - 1)
        fun yAt(v: Float) = top + h * (1f - v / maxV)

        // grid
        for (g in 0..2) {
            val y = top + h * g / 2f
            drawLine(palette.border, Offset(left, y), Offset(size.width - right, y), strokeWidth = 1.dp.toPx())
        }
        // labels
        val every = if (points.size <= 8) 1 else 2
        points.forEachIndexed { i, p ->
            if (i % every == 0 || i == points.size - 1) {
                val r = measurer.measure(p.label, labelStyle)
                val x = (xAt(i) - r.size.width / 2f).coerceIn(0f, size.width - r.size.width)
                drawText(r, topLeft = Offset(x, size.height - bottom + 7.dp.toPx()))
            }
        }
        val pts = points.mapIndexed { i, p -> Offset(xAt(i), yAt(p.value)) }
        val line = smoothPath(pts)
        clipRect(right = size.width * progress.value) {
            val area = Path().apply {
                addPath(line)
                lineTo(pts.last().x, top + h)
                lineTo(pts.first().x, top + h)
                close()
            }
            drawPath(area, Brush.verticalGradient(listOf(color.copy(alpha = 0.32f), Color.Transparent), startY = top, endY = top + h))
            drawPath(line, color, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        // selection
        val idx = if (selected in points.indices) selected else points.lastIndex
        val a = progress.value.coerceIn(0f, 1f)
        val sp = pts[idx]
        drawLine(color.copy(alpha = 0.35f * a), Offset(sp.x, top), Offset(sp.x, top + h), strokeWidth = 1.5.dp.toPx())
        drawCircle(color.copy(alpha = 0.22f * a), radius = 11.dp.toPx(), center = sp)
        drawCircle(palette.canvas, radius = 6.dp.toPx(), center = sp)
        drawCircle(color, radius = 4.dp.toPx(), center = sp)
        // tooltip
        val tipStyle = TextStyle(
            color = palette.canvas,
            fontSize = 11.sp,
            fontFamily = NovaBodyFamily,
            fontWeight = FontWeight.ExtraBold
        )
        val tip = measurer.measure("${valueFormat(points[idx].value)}  ${points[idx].label}", tipStyle)
        val padX = 9.dp.toPx()
        val padY = 5.dp.toPx()
        val tipW = tip.size.width + padX * 2
        val tipH = tip.size.height + padY * 2
        val tipX = (sp.x - tipW / 2f).coerceIn(0f, size.width - tipW)
        val tipY = (sp.y - tipH - 12.dp.toPx()).coerceAtLeast(0f)
        drawRoundRect(
            palette.textPrimary.copy(alpha = a),
            topLeft = Offset(tipX, tipY),
            size = Size(tipW, tipH),
            cornerRadius = CornerRadius(10.dp.toPx())
        )
        drawText(tip, topLeft = Offset(tipX + padX, tipY + padY), alpha = a)
    }
}

/** Bars that grow one after another. Tap a bar to select it; the tallest bar starts selected. */
@Composable
fun NeoBarChart(
    bars: List<NeoPoint>,
    color: Color,
    modifier: Modifier = Modifier.fillMaxWidth().height(170.dp),
    valueFormat: (Float) -> String = { it.toInt().toString() }
) {
    val palette = LocalIbmsPalette.current
    val measurer = rememberTextMeasurer()
    val grow = remember { Animatable(0f) }
    LaunchedEffect(bars) {
        grow.snapTo(0f)
        grow.animateTo(1f, tween(1100, easing = FastOutSlowInEasing))
    }
    val tallest = remember(bars) { bars.indices.maxByOrNull { bars[it].value } ?: -1 }
    var selected by remember(bars) { mutableIntStateOf(-1) }
    val chosen = if (selected in bars.indices) selected else tallest
    val labelStyle = TextStyle(color = palette.textSecondary, fontSize = 10.sp, fontFamily = NovaBodyFamily, fontWeight = FontWeight.Bold)
    val activeLabelStyle = labelStyle.copy(color = palette.textPrimary)
    Canvas(
        modifier.pointerInput(bars) {
            detectTapGestures { pos ->
                if (bars.isNotEmpty()) selected = (pos.x / (size.width / bars.size)).toInt().coerceIn(0, bars.size - 1)
            }
        }
    ) {
        if (bars.isEmpty()) return@Canvas
        val maxV = bars.maxOf { it.value }.let { if (it <= 0f) 1f else it }
        val top = 26.dp.toPx()
        val bottom = 22.dp.toPx()
        val h = size.height - top - bottom
        val slot = size.width / bars.size
        val barW = slot * 0.56f
        bars.forEachIndexed { i, b ->
            // each bar starts a little after the previous one
            val local = ((grow.value * (bars.size + 3) - i) / 3f).coerceIn(0f, 1f)
            val eased = FastOutSlowInEasing.transform(local)
            val bh = (h * (b.value / maxV) * eased).coerceAtLeast(if (b.value > 0f) 4.dp.toPx() * eased else 0f)
            val x = slot * i + (slot - barW) / 2f
            val y = top + h - bh
            val active = i == chosen
            drawRoundRect(
                brush = if (active) Brush.verticalGradient(listOf(color, color.copy(alpha = 0.6f)), startY = y, endY = y + bh)
                else Brush.verticalGradient(listOf(palette.textSecondary.copy(alpha = 0.34f), palette.textSecondary.copy(alpha = 0.16f)), startY = y, endY = y + bh),
                topLeft = Offset(x, y),
                size = Size(barW, bh),
                cornerRadius = CornerRadius(barW * 0.34f)
            )
            val lr = measurer.measure(b.label, if (active) activeLabelStyle else labelStyle)
            drawText(lr, topLeft = Offset(slot * i + (slot - lr.size.width) / 2f, size.height - bottom + 6.dp.toPx()))
            if (active && eased > 0.9f) {
                val vr = measurer.measure(valueFormat(b.value), activeLabelStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.ExtraBold))
                drawText(vr, topLeft = Offset((slot * i + (slot - vr.size.width) / 2f).coerceIn(0f, size.width - vr.size.width), (y - vr.size.height - 4.dp.toPx()).coerceAtLeast(0f)))
            }
        }
    }
}

/** Ring split into coloured slices that sweep in. Put your own text in the middle with [centerTop] and [centerBottom]. */
@Composable
fun NeoDonut(
    slices: List<NeoSlice>,
    modifier: Modifier = Modifier,
    diameter: Dp = 164.dp,
    thickness: Dp = 18.dp,
    centerTop: String? = null,
    centerBottom: String? = null
) {
    val palette = LocalIbmsPalette.current
    val sweep = remember { Animatable(0f) }
    LaunchedEffect(slices) {
        sweep.snapTo(0f)
        sweep.animateTo(1f, tween(1200, easing = FastOutSlowInEasing))
    }
    Box(modifier.size(diameter), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val total = slices.sumOf { it.value.toDouble() }.toFloat()
            val stroke = thickness.toPx()
            val inset = stroke / 2f
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(
                color = palette.border,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(stroke)
            )
            if (total <= 0f) return@Canvas
            val gap = if (slices.size > 1) 3f else 0f
            var start = -90f
            slices.forEach { s ->
                val full = s.value / total * 360f
                val part = (full - gap).coerceAtLeast(0.5f)
                // the whole ring is revealed clockwise by `sweep`
                val visible = ((sweep.value * 360f) - (start + 90f)).coerceIn(0f, part)
                if (visible > 0f) {
                    drawArc(
                        color = s.color,
                        startAngle = start + gap / 2f,
                        sweepAngle = visible,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(stroke)
                    )
                }
                start += full
            }
        }
        if (centerTop != null || centerBottom != null) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (centerTop != null) {
                    Text(centerTop, style = MaterialTheme.typography.headlineSmall, color = palette.textPrimary)
                }
                if (centerBottom != null) {
                    Text(centerBottom, style = com.example.ui.theme.CredOverlineStyle, color = palette.textSecondary)
                }
            }
        }
    }
}

/** A single progress ring with optional content in the middle. */
@Composable
fun NeoRing(
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    thickness: Dp = 7.dp,
    content: @Composable BoxScope.() -> Unit = {}
) {
    val palette = LocalIbmsPalette.current
    val p by animateFloatAsState(progress.coerceIn(0f, 1f), tween(900, easing = FastOutSlowInEasing), label = "neo_ring")
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = thickness.toPx()
            val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
            val tl = Offset(stroke / 2f, stroke / 2f)
            drawArc(palette.border, 0f, 360f, false, tl, arcSize, style = Stroke(stroke))
            if (p > 0f) {
                drawArc(color, -90f, 360f * p, false, tl, arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
            }
        }
        content()
    }
}

/** One horizontal bar split into coloured parts, for things like "how old is the money owed to me". */
@Composable
fun NeoSegmentBar(
    parts: List<Pair<Float, Color>>,
    modifier: Modifier = Modifier.fillMaxWidth().height(14.dp)
) {
    val palette = LocalIbmsPalette.current
    val grow = remember { Animatable(0f) }
    LaunchedEffect(parts) {
        grow.snapTo(0f)
        grow.animateTo(1f, tween(900, easing = FastOutSlowInEasing))
    }
    Canvas(modifier) {
        val total = parts.sumOf { it.first.toDouble() }.toFloat()
        val r = CornerRadius(size.height / 2f)
        drawRoundRect(palette.border, size = size, cornerRadius = r)
        if (total <= 0f) return@Canvas
        val gap = 3.dp.toPx()
        val usable = size.width - gap * (parts.size - 1).coerceAtLeast(0)
        var x = 0f
        parts.forEach { (value, c) ->
            val w = usable * (value / total) * grow.value
            if (w > 1f) {
                drawRoundRect(c, topLeft = Offset(x, 0f), size = Size(w, size.height), cornerRadius = r)
            }
            x += usable * (value / total) + gap
        }
    }
}
