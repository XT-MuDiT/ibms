package com.example.ui.neo

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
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

/** A dashed horizontal line with a small "Avg" tag at the right edge. */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.averageLine(
    y: Float,
    left: Float,
    right: Float,
    color: Color,
    label: androidx.compose.ui.text.TextLayoutResult?,
    labelBg: Color,
    alpha: Float
) {
    drawLine(
        color.copy(alpha = 0.55f * alpha),
        Offset(left, y),
        Offset(right, y),
        strokeWidth = 1.4.dp.toPx(),
        pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx()))
    )
    if (label != null) {
        val padX = 6.dp.toPx()
        val padY = 2.dp.toPx()
        val w = label.size.width + padX * 2
        val h = label.size.height + padY * 2
        val x = right - w
        val yTop = (y - h - 3.dp.toPx()).coerceAtLeast(0f)
        drawRoundRect(labelBg.copy(alpha = 0.9f * alpha), topLeft = Offset(x, yTop), size = Size(w, h), cornerRadius = CornerRadius(h / 2f))
        drawText(label, topLeft = Offset(x + padX, yTop + padY), alpha = alpha)
    }
}

/**
 * Area chart: glowing gradient line that draws itself, soft fill, dashed average line, a "Best"
 * marker on the highest point, and a crosshair that glides to the touched day with a haptic tick.
 * The last point is selected until you touch the chart.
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
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    val progress = remember { Animatable(0f) }
    LaunchedEffect(points) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(1200, easing = FastOutSlowInEasing))
    }
    var selected by remember(points) { mutableIntStateOf(-1) }
    val target = if (selected in points.indices) selected else points.lastIndex.coerceAtLeast(0)
    val glide by animateFloatAsState(
        target.toFloat(),
        androidx.compose.animation.core.spring(dampingRatio = 0.8f, stiffness = 420f),
        label = "area_glide"
    )
    val pulse = androidx.compose.animation.core.rememberInfiniteTransition(label = "area_pulse")
    val ring by pulse.animateFloat(
        0f, 1f,
        androidx.compose.animation.core.infiniteRepeatable(tween(1400), androidx.compose.animation.core.RepeatMode.Restart),
        label = "area_ring"
    )
    val labelStyle = TextStyle(color = palette.textSecondary, fontSize = 10.sp, fontFamily = NovaBodyFamily, fontWeight = FontWeight.Bold)
    val smallStyle = TextStyle(color = palette.textSecondary, fontSize = 9.sp, fontFamily = NovaBodyFamily, fontWeight = FontWeight.ExtraBold)
    Canvas(
        modifier.pointerInput(points) {
            val left = 6.dp.toPx()
            val right = 6.dp.toPx()
            awaitPointerEventScope {
                while (true) {
                    val change = awaitPointerEvent().changes.firstOrNull() ?: continue
                    if (change.pressed && points.size > 1) {
                        val step = (size.width - left - right) / (points.size - 1)
                        val idx = ((change.position.x - left) / step).let { Math.round(it) }.coerceIn(0, points.size - 1)
                        if (idx != selected) {
                            selected = idx
                            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                        }
                    }
                }
            }
        }
    ) {
        if (points.size < 2) return@Canvas
        val left = 6.dp.toPx()
        val right = 6.dp.toPx()
        val top = 40.dp.toPx()
        val bottom = 24.dp.toPx()
        val w = size.width - left - right
        val h = size.height - top - bottom
        val maxV = (points.maxOf { it.value }).let { if (it <= 0f) 1f else it * 1.1f }
        fun xAt(i: Int) = left + w * i / (points.size - 1)
        fun yAt(v: Float) = top + h * (1f - v / maxV)
        val a = progress.value.coerceIn(0f, 1f)

        // grid
        for (g in 0..3) {
            val y = top + h * g / 3f
            drawLine(palette.border.copy(alpha = 0.7f), Offset(left, y), Offset(size.width - right, y), strokeWidth = 1.dp.toPx())
        }
        // day labels
        val every = if (points.size <= 8) 1 else if (points.size <= 16) 2 else 5
        points.forEachIndexed { i, p ->
            if (i % every == 0 || i == points.size - 1) {
                val active = i == target
                val r = measurer.measure(p.label, if (active) labelStyle.copy(color = palette.textPrimary) else labelStyle)
                val x = (xAt(i) - r.size.width / 2f).coerceIn(0f, size.width - r.size.width)
                drawText(r, topLeft = Offset(x, size.height - bottom + 7.dp.toPx()))
            }
        }
        val pts = points.mapIndexed { i, p -> Offset(xAt(i), yAt(p.value)) }
        val line = smoothPath(pts)
        clipRect(right = left + (w + right) * progress.value) {
            val area = Path().apply {
                addPath(line)
                lineTo(pts.last().x, top + h)
                lineTo(pts.first().x, top + h)
                close()
            }
            drawPath(area, Brush.verticalGradient(listOf(color.copy(alpha = 0.38f), color.copy(alpha = 0.06f), Color.Transparent), startY = top, endY = top + h))
            // glow under the line
            drawPath(line, color.copy(alpha = 0.10f), style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(line, color.copy(alpha = 0.18f), style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(
                line,
                Brush.horizontalGradient(listOf(color.copy(alpha = 0.55f), color, color), startX = left, endX = left + w),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
        // average
        val avg = points.map { it.value }.average().toFloat()
        if (avg > 0f) {
            val avgLabel = measurer.measure("Avg ${valueFormat(avg)}", smallStyle.copy(color = palette.canvas))
            averageLine(yAt(avg), left, size.width - right, palette.textSecondary, avgLabel, palette.textSecondary, a)
        }
        // best day marker (hidden while it is the selected point)
        val best = points.indices.maxByOrNull { points[it].value } ?: 0
        if (best != target && points[best].value > 0f && a > 0.9f) {
            val bp = pts[best]
            val tag = measurer.measure("★ Best", smallStyle.copy(color = Color(0xFF17130A)))
            val tw = tag.size.width + 10.dp.toPx()
            val th = tag.size.height + 4.dp.toPx()
            val tx = (bp.x - tw / 2f).coerceIn(0f, size.width - tw)
            val ty = (bp.y - th - 8.dp.toPx()).coerceAtLeast(0f)
            drawRoundRect(Color(0xFF9CB894), topLeft = Offset(tx, ty), size = Size(tw, th), cornerRadius = CornerRadius(th / 2f))
            drawText(tag, topLeft = Offset(tx + 5.dp.toPx(), ty + 2.dp.toPx()))
            drawCircle(Color(0xFF9CB894), radius = 3.5.dp.toPx(), center = bp)
        }
        // crosshair that glides between points
        val g = glide.coerceIn(0f, (points.size - 1).toFloat())
        val i0 = g.toInt().coerceIn(0, points.size - 1)
        val i1 = (i0 + 1).coerceAtMost(points.size - 1)
        val f = g - i0
        val sp = Offset(pts[i0].x + (pts[i1].x - pts[i0].x) * f, pts[i0].y + (pts[i1].y - pts[i0].y) * f)
        drawLine(
            color.copy(alpha = 0.45f * a),
            Offset(sp.x, top - 6.dp.toPx()),
            Offset(sp.x, top + h),
            strokeWidth = 1.5.dp.toPx(),
            pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx()))
        )
        drawCircle(color.copy(alpha = 0.30f * (1f - ring) * a), radius = (8 + 12 * ring).dp.toPx(), center = sp)
        drawCircle(color.copy(alpha = 0.22f * a), radius = 11.dp.toPx(), center = sp)
        drawCircle(palette.canvas, radius = 6.5.dp.toPx(), center = sp)
        drawCircle(color, radius = 4.5.dp.toPx(), center = sp)
        // tooltip card
        val idx = target
        val tipStyle = TextStyle(color = palette.canvas, fontSize = 12.sp, fontFamily = NovaBodyFamily, fontWeight = FontWeight.ExtraBold)
        val tip = measurer.measure(valueFormat(points[idx].value), tipStyle)
        val sub = measurer.measure(points[idx].label, tipStyle.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold, color = palette.canvas.copy(alpha = 0.75f)))
        val padX = 10.dp.toPx()
        val padY = 5.dp.toPx()
        val tipW = maxOf(tip.size.width, sub.size.width) + padX * 2
        val tipH = tip.size.height + sub.size.height + padY * 2
        val tipX = (sp.x - tipW / 2f).coerceIn(0f, size.width - tipW)
        val tipY = (sp.y - tipH - 14.dp.toPx()).coerceAtLeast(0f)
        drawRoundRect(palette.textPrimary.copy(alpha = a), topLeft = Offset(tipX, tipY), size = Size(tipW, tipH), cornerRadius = CornerRadius(12.dp.toPx()))
        drawText(tip, topLeft = Offset(tipX + padX, tipY + padY), alpha = a)
        drawText(sub, topLeft = Offset(tipX + padX, tipY + padY + tip.size.height), alpha = a)
    }
}

/**
 * Capsule bars on faint tracks that spring up one after another, a dashed average line, and a
 * value bubble over the chosen bar (the tallest at first; tap any bar).
 */
@Composable
fun NeoBarChart(
    bars: List<NeoPoint>,
    color: Color,
    modifier: Modifier = Modifier.fillMaxWidth().height(170.dp),
    valueFormat: (Float) -> String = { it.toInt().toString() }
) {
    val palette = LocalIbmsPalette.current
    val measurer = rememberTextMeasurer()
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    val grow = remember { Animatable(0f) }
    LaunchedEffect(bars) {
        grow.snapTo(0f)
        grow.animateTo(1f, tween(1300, easing = androidx.compose.animation.core.LinearEasing))
    }
    val tallest = remember(bars) { bars.indices.maxByOrNull { bars[it].value } ?: -1 }
    var selected by remember(bars) { mutableIntStateOf(-1) }
    val chosen = if (selected in bars.indices) selected else tallest
    val labelStyle = TextStyle(color = palette.textSecondary, fontSize = 10.sp, fontFamily = NovaBodyFamily, fontWeight = FontWeight.Bold)
    val activeLabelStyle = labelStyle.copy(color = palette.textPrimary, fontWeight = FontWeight.ExtraBold)
    val smallStyle = TextStyle(color = palette.canvas, fontSize = 9.sp, fontFamily = NovaBodyFamily, fontWeight = FontWeight.ExtraBold)
    Canvas(
        modifier.pointerInput(bars) {
            detectTapGestures { pos ->
                if (bars.isNotEmpty()) {
                    val idx = (pos.x / (size.width / bars.size)).toInt().coerceIn(0, bars.size - 1)
                    if (idx != selected) haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                    selected = idx
                }
            }
        }
    ) {
        if (bars.isEmpty()) return@Canvas
        val maxV = bars.maxOf { it.value }.let { if (it <= 0f) 1f else it * 1.05f }
        val top = 30.dp.toPx()
        val bottom = 22.dp.toPx()
        val h = size.height - top - bottom
        val slot = size.width / bars.size
        val barW = (slot * 0.58f).coerceAtMost(34.dp.toPx())
        // springy ease with a small overshoot
        fun pop(t: Float): Float {
            if (t <= 0f) return 0f
            if (t >= 1f) return 1f
            val c1 = 1.4f
            val c3 = c1 + 1f
            val u = t - 1f
            return 1f + c3 * u * u * u + c1 * u * u
        }
        bars.forEachIndexed { i, b ->
            val local = ((grow.value * (bars.size + 4) - i) / 4f).coerceIn(0f, 1f)
            val eased = pop(local)
            val x = slot * i + (slot - barW) / 2f
            // track
            drawRoundRect(palette.textSecondary.copy(alpha = 0.07f), topLeft = Offset(x, top), size = Size(barW, h), cornerRadius = CornerRadius(barW / 2f))
            val bh = (h * (b.value / maxV) * eased).coerceAtLeast(if (b.value > 0f) 6.dp.toPx() * local else 0f).coerceAtMost(h + 6.dp.toPx())
            val y = top + h - bh
            val active = i == chosen
            if (active && bh > 0f) {
                drawRoundRect(color.copy(alpha = 0.16f), topLeft = Offset(x - 4.dp.toPx(), y - 4.dp.toPx()), size = Size(barW + 8.dp.toPx(), bh + 4.dp.toPx()), cornerRadius = CornerRadius(barW / 2f + 4.dp.toPx()))
            }
            drawRoundRect(
                brush = if (active) Brush.verticalGradient(listOf(color, color.copy(alpha = 0.7f)), startY = y, endY = y + bh)
                else Brush.verticalGradient(listOf(color.copy(alpha = 0.42f), color.copy(alpha = 0.16f)), startY = y, endY = y + bh),
                topLeft = Offset(x, y),
                size = Size(barW, bh),
                cornerRadius = CornerRadius(barW / 2f)
            )
            val lr = measurer.measure(b.label, if (active) activeLabelStyle else labelStyle)
            drawText(lr, topLeft = Offset(slot * i + (slot - lr.size.width) / 2f, size.height - bottom + 6.dp.toPx()))
            if (active && local > 0.85f) {
                val vr = measurer.measure(valueFormat(b.value), smallStyle.copy(fontSize = 11.sp))
                val bw = vr.size.width + 12.dp.toPx()
                val bhh = vr.size.height + 6.dp.toPx()
                val bx = (slot * i + (slot - bw) / 2f).coerceIn(0f, size.width - bw)
                val by = (y - bhh - 6.dp.toPx()).coerceAtLeast(0f)
                drawRoundRect(palette.textPrimary, topLeft = Offset(bx, by), size = Size(bw, bhh), cornerRadius = CornerRadius(bhh / 2f))
                drawText(vr, topLeft = Offset(bx + 6.dp.toPx(), by + 3.dp.toPx()))
            }
        }
        val avg = bars.map { it.value }.average().toFloat()
        if (avg > 0f && bars.size > 2) {
            val ay = top + h - h * (avg / maxV)
            val lab = measurer.measure("Avg ${valueFormat(avg)}", smallStyle)
            averageLine(ay, 0f, size.width, palette.textSecondary, lab, palette.textSecondary, grow.value.coerceIn(0f, 1f))
        }
    }
}

/**
 * Ring of coloured slices with rounded ends that sweep in. Tap a slice to lift it and read its
 * share in the middle; tap again to go back to [centerTop] / [centerBottom].
 */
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
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    val sweep = remember { Animatable(0f) }
    LaunchedEffect(slices) {
        sweep.snapTo(0f)
        sweep.animateTo(1f, tween(1200, easing = FastOutSlowInEasing))
    }
    var picked by remember(slices) { mutableIntStateOf(-1) }
    val lift by animateFloatAsState(if (picked >= 0) 1f else 0f, tween(260), label = "donut_lift")
    val total = slices.sumOf { it.value.toDouble() }.toFloat()
    Box(
        modifier
            .size(diameter)
            .pointerInput(slices) {
                detectTapGestures { pos ->
                    if (total <= 0f) return@detectTapGestures
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val dx = pos.x - cx
                    val dy = pos.y - cy
                    var ang = Math.toDegrees(kotlin.math.atan2(dy.toDouble(), dx.toDouble())).toFloat() + 90f
                    if (ang < 0f) ang += 360f
                    var acc = 0f
                    var hit = -1
                    slices.forEachIndexed { i, s ->
                        val full = s.value / total * 360f
                        if (hit < 0 && ang >= acc && ang < acc + full) hit = i
                        acc += full
                    }
                    picked = if (hit == picked) -1 else hit
                    haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = thickness.toPx()
            val extra = 6.dp.toPx()
            val inset = stroke / 2f + extra / 2f
            val arcSize = Size(size.width - stroke - extra, size.height - stroke - extra)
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
            val capGap = if (slices.size > 1) (stroke / (arcSize.width * Math.PI.toFloat()) * 360f) + 4f else 0f
            var start = -90f
            slices.forEachIndexed { i, s ->
                val full = s.value / total * 360f
                val part = (full - capGap).coerceAtLeast(0.6f)
                val visible = ((sweep.value * 360f) - (start + 90f)).coerceIn(0f, part)
                if (visible > 0f) {
                    val isPicked = i == picked
                    val dim = picked >= 0 && !isPicked
                    val w = if (isPicked) stroke + extra * lift else stroke
                    if (isPicked) {
                        drawArc(
                            color = s.color.copy(alpha = 0.22f * lift),
                            startAngle = start + capGap / 2f,
                            sweepAngle = visible,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(w + 8.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    drawArc(
                        color = if (dim) s.color.copy(alpha = 0.35f) else s.color,
                        startAngle = start + capGap / 2f,
                        sweepAngle = visible,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(w, cap = if (slices.size > 1) StrokeCap.Round else StrokeCap.Butt)
                    )
                }
                start += full
            }
        }
        val pickedSlice = slices.getOrNull(picked)
        if (pickedSlice != null && total > 0f) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("${(pickedSlice.value / total * 100f).toInt()}%", style = MaterialTheme.typography.headlineSmall, color = pickedSlice.color)
                Text(pickedSlice.label, style = com.example.ui.theme.CredOverlineStyle, color = palette.textSecondary)
            }
        } else if (centerTop != null || centerBottom != null) {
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
