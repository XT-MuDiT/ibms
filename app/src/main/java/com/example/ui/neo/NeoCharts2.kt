package com.example.ui.neo

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.NovaBodyFamily

/**
 * Bars for several series per bucket. With [stacked] the series sit on top of each other
 * (cash + udhar + purchase), otherwise they stand side by side (sales next to purchase).
 */
@Composable
fun NeoMultiBars(
    labels: List<String>,
    series: List<List<Float>>,
    colors: List<Color>,
    modifier: Modifier = Modifier.fillMaxWidth().height(180.dp),
    stacked: Boolean = false
) {
    val palette = LocalIbmsPalette.current
    val measurer = rememberTextMeasurer()
    val grow = remember { Animatable(0f) }
    LaunchedEffect(labels, series) {
        grow.snapTo(0f)
        grow.animateTo(1f, tween(1100, easing = FastOutSlowInEasing))
    }
    val labelStyle = TextStyle(color = palette.textSecondary, fontSize = 10.sp, fontFamily = NovaBodyFamily, fontWeight = FontWeight.Bold)
    Canvas(modifier) {
        if (labels.isEmpty() || series.isEmpty()) return@Canvas
        val bottom = 22.dp.toPx()
        val top = 6.dp.toPx()
        val h = size.height - top - bottom
        val slot = size.width / labels.size
        val maxV = (0 until labels.size).maxOf { i ->
            if (stacked) series.sumOf { (it.getOrNull(i) ?: 0f).toDouble() }.toFloat()
            else series.maxOf { it.getOrNull(i) ?: 0f }
        }.let { if (it <= 0f) 1f else it }
        // faint guide lines
        for (g in 0..3) {
            val y = top + h * g / 3f
            drawLine(palette.border.copy(alpha = 0.55f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
        }
        labels.forEachIndexed { i, label ->
            val local = ((grow.value * (labels.size + 3) - i) / 3f).coerceIn(0f, 1f)
            val eased = FastOutSlowInEasing.transform(local)
            if (stacked) {
                val barW = slot * 0.5f
                val x = slot * i + (slot - barW) / 2f
                var yCursor = top + h
                series.forEachIndexed { s, values ->
                    val v = values.getOrNull(i) ?: 0f
                    val bh = h * (v / maxV) * eased
                    if (bh > 0.5f) {
                        drawRoundRect(
                            color = colors[s % colors.size],
                            topLeft = Offset(x, yCursor - bh),
                            size = Size(barW, bh),
                            cornerRadius = CornerRadius(barW * 0.22f)
                        )
                        yCursor -= bh + 1.5.dp.toPx()
                    }
                }
            } else {
                val groupW = slot * 0.72f
                val barW = groupW / series.size
                series.forEachIndexed { s, values ->
                    val v = values.getOrNull(i) ?: 0f
                    val bh = (h * (v / maxV) * eased)
                    val x = slot * i + (slot - groupW) / 2f + barW * s
                    drawRoundRect(
                        color = colors[s % colors.size],
                        topLeft = Offset(x + barW * 0.08f, top + h - bh),
                        size = Size(barW * 0.84f, bh),
                        cornerRadius = CornerRadius(barW * 0.3f)
                    )
                }
            }
            val lr = measurer.measure(label, labelStyle)
            drawText(lr, topLeft = Offset(slot * i + (slot - lr.size.width) / 2f, size.height - bottom + 6.dp.toPx()))
        }
    }
}

/** Grid of small squares, one per day. A deeper colour means a busier day. Tap a square to pick it. */
@Composable
fun NeoHeatGrid(
    values: List<Float>,
    color: Color,
    modifier: Modifier = Modifier,
    columns: Int = 10,
    selectedIndex: Int = -1,
    onSelect: (Int) -> Unit = {}
) {
    val palette = LocalIbmsPalette.current
    val maxV = (values.maxOrNull() ?: 0f).let { if (it <= 0f) 1f else it }
    val rows = if (columns <= 0) 0 else (values.size + columns - 1) / columns
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        for (r in 0 until rows) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                for (c in 0 until columns) {
                    val idx = r * columns + c
                    if (idx < values.size) {
                        val v = values[idx]
                        val level = (v / maxV).coerceIn(0f, 1f)
                        val shape = RoundedCornerShape(7.dp)
                        Box(
                            Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(shape)
                                .background(if (v <= 0f) palette.cardMuted else color.copy(alpha = 0.22f + 0.78f * level))
                                .then(if (idx == selectedIndex) Modifier.border(2.dp, palette.textPrimary, shape) else Modifier)
                                .neoPressable(scaleTo = 0.86f, haptic = false) { onSelect(idx) }
                        )
                    } else {
                        Box(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

/** Row of small coloured dots with a caption, used as a legend under charts. */
@Composable
fun NeoLegend(items: List<Pair<String, Color>>, modifier: Modifier = Modifier) {
    val palette = LocalIbmsPalette.current
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
        items.forEach { (label, color) ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.size(8.dp).clip(RoundedCornerShape(50)).background(color))
                Text(label, style = MaterialTheme.typography.labelMedium, color = palette.textSecondary, maxLines = 1)
            }
        }
    }
}

/** A label with a thin bar underneath and the value on the right: a tidy "ranking" row. */
@Composable
fun NeoRankRow(
    rank: Int,
    label: String,
    value: String,
    fraction: Float,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val palette = LocalIbmsPalette.current
    val grow = remember { Animatable(0f) }
    LaunchedEffect(fraction) {
        grow.snapTo(0f)
        grow.animateTo(fraction.coerceIn(0f, 1f), tween(900, easing = FastOutSlowInEasing))
    }
    Column(
        modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clip(RoundedCornerShape(12.dp)).neoPressable(scaleTo = 0.985f, onClick = onClick) else Modifier)
            .padding(vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = rank.toString().padStart(2, '0'),
                style = MaterialTheme.typography.labelMedium,
                color = com.example.ui.theme.neoInk(color)
            )
            Text(label, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary, maxLines = 1, modifier = Modifier.weight(1f))
            Text(value, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary, maxLines = 1)
        }
        Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)).background(palette.cardMuted)) {
            Box(Modifier.fillMaxWidth(grow.value).height(6.dp).clip(RoundedCornerShape(50)).background(color))
        }
    }
}
