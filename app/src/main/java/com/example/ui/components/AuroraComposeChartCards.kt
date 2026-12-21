package com.example.ui.components

import com.example.ui.util.tx
import androidx.compose.animation.AnimatedVisibility
import com.example.ui.theme.NeoOnAccent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AuroraAmber
import com.example.ui.theme.AuroraBlue
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.AuroraEmerald
import com.example.ui.theme.AuroraPink
import com.example.ui.theme.AuroraPurple
import com.example.ui.theme.AuroraRose
import com.example.ui.theme.CredMonoMediumStyle
import com.example.ui.theme.CredOverlineStyle
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.util.formatCompactInr
import com.example.ui.util.formatInr
import kotlin.math.atan2
import kotlin.math.roundToInt

// =========================================================================
// Ready-Made Interactive Animated Dashboard Chart Cards (All 13 Types)
// Every chart supports:
//  - Direct tap-to-inspect on any bar, line point, slice, or cell
//  - Live Selected-Data Inspector Callout Banner
//  - Built-in Information Data Table synced with chart selection!
// =========================================================================

data class ChartBarDatum(
    val label: String,
    val value: Double,
    val color: Color
)

data class ChartStackedDatum(
    val label: String,
    val primary: Double,
    val secondary: Double,
    val tertiary: Double = 0.0
)

data class ChartRangeDatum(
    val label: String,
    val low: Double,
    val avg: Double,
    val high: Double
)

data class ChartFloatingDatum(
    val label: String,
    val minVal: Double,
    val maxVal: Double,
    val color: Color
)

data class ChartHeatmapCell(
    val dayLabel: String,
    val value: Double,
    val count: Int
)

private data class TableRowData(
    val label: String,
    val col2: String,
    val col3: String,
    val dotColor: Color
)

@Composable
private fun rememberChartAnimProgress(key: Any?): Float {
    val anim = remember(key) { Animatable(0f) }
    LaunchedEffect(key) {
        anim.snapTo(0f)
        anim.animateTo(1f, tween(durationMillis = 680, easing = FastOutSlowInEasing))
    }
    return anim.value
}

@Composable
private fun ChartDashboardCardShell(
    tagLabel: String,
    title: String,
    headlineValue: String,
    subtitle: String,
    badgeColor: Color,
    selectedBannerText: String? = null,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val palette = LocalIbmsPalette.current
    CredElevatedCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Surface(
                        color = badgeColor.copy(alpha = if (palette.isDark) 0.22f else 0.12f),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = tagLabel.uppercase(),
                            style = CredOverlineStyle.copy(fontSize = 9.sp),
                            color = badgeColor,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = headlineValue,
                    style = CredMonoMediumStyle,
                    fontWeight = FontWeight.Black,
                    color = badgeColor
                )
            }

            AnimatedVisibility(visible = !selectedBannerText.isNullOrBlank()) {
                Surface(
                    color = badgeColor.copy(alpha = if (palette.isDark) 0.22f else 0.12f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(badgeColor)
                        )
                        Text(
                            text = selectedBannerText.orEmpty(),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.textPrimary
                        )
                    }
                }
            }

            content()
        }
    }
}

/**
 * Clean Information Data Table placed inside EVERY chart card so users immediately understand
 * exact figures & percentages. Tapping any table row highlights the matching point on the chart!
 */
@Composable
private fun ChartInfoDataTable(
    col1Header: String,
    col2Header: String,
    col3Header: String,
    rows: List<TableRowData>,
    selectedIndex: Int,
    onSelectRow: (Int) -> Unit
) {
    if (rows.isEmpty()) return
    val palette = LocalIbmsPalette.current
    Surface(
        color = palette.cardMuted.copy(alpha = if (palette.isDark) 0.72f else 0.65f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Table Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.border.copy(alpha = if (palette.isDark) 0.35f else 0.45f))
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = col1Header.uppercase(),
                    style = CredOverlineStyle.copy(fontSize = 9.sp),
                    color = palette.textSecondary,
                    modifier = Modifier.weight(1.35f)
                )
                Text(
                    text = col2Header.uppercase(),
                    style = CredOverlineStyle.copy(fontSize = 9.sp),
                    color = palette.textSecondary,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = col3Header.uppercase(),
                    style = CredOverlineStyle.copy(fontSize = 9.sp),
                    color = palette.textSecondary,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(0.95f)
                )
            }

            rows.forEachIndexed { idx, row ->
                val isSelected = idx == selectedIndex
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (isSelected) row.dotColor.copy(alpha = if (palette.isDark) 0.22f else 0.12f)
                            else Color.Transparent
                        )
                        .clickable { onSelectRow(if (isSelected) -1 else idx) }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1.35f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(row.dotColor)
                        )
                        Text(
                            text = row.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = row.col2,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.textPrimary,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = row.col3,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isSelected) row.dotColor else palette.textSecondary,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        modifier = Modifier.weight(0.95f)
                    )
                }
                if (idx < rows.lastIndex) {
                    HorizontalDivider(color = palette.border.copy(alpha = 0.55f), thickness = 0.6.dp)
                }
            }
        }
    }
}

@Composable
private fun ChartLegendRow(items: List<Pair<String, Color>>) {
    val palette = LocalIbmsPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEach { (label, color) ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(color)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun EmptyChartState(message: String) {
    val palette = LocalIbmsPalette.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(92.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(palette.cardMuted),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}

// 1. VERTICAL BAR CHART CARD
@Composable
fun VerticalBarChartCard(
    title: String,
    subtitle: String,
    data: List<ChartBarDatum>,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    val shown = remember(data) { data.take(6) }
    val progress = rememberChartAnimProgress(shown.size)
    val total = shown.sumOf { it.value }.coerceAtLeast(1.0)
    val maxVal = (shown.maxOfOrNull { it.value } ?: 1.0).coerceAtLeast(1.0)
    var selectedIdx by remember { mutableIntStateOf(-1) }

    val selectedText = if (selectedIdx in shown.indices) {
        val d = shown[selectedIdx]
        val pct = ((d.value / total) * 100.0).roundToInt()
        "${d.label} • ${formatInr(d.value)} ($pct% share)"
    } else null

    ChartDashboardCardShell(
        tagLabel = "Vertical Bar • Tap to inspect",
        title = title,
        headlineValue = formatCompactInr(shown.sumOf { it.value }),
        subtitle = subtitle,
        badgeColor = palette.accentPurple,
        selectedBannerText = selectedText,
        modifier = modifier
    ) {
        if (shown.isEmpty()) {
            EmptyChartState("Add inventory or sales to view category bars")
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                shown.forEachIndexed { idx, item ->
                    val frac = ((item.value / maxVal).toFloat() * progress).coerceIn(0.06f, 1f)
                    val isSelected = selectedIdx == idx
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable { selectedIdx = if (isSelected) -1 else idx },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Text(
                            text = formatCompactInr(item.value),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                            color = if (isSelected) item.color else palette.textSecondary,
                            maxLines = 1
                        )
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.72f)
                                .fillMaxHeight(frac * 0.78f)
                                .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            item.color,
                                            item.color.copy(alpha = if (isSelected) 0.98f else 0.52f)
                                        )
                                    )
                                )
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = item.label.take(7),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            fontWeight = if (isSelected) FontWeight.Black else FontWeight.SemiBold,
                            color = if (isSelected) palette.textPrimary else palette.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            ChartInfoDataTable(
                col1Header = "Item / Category",
                col2Header = "Amount",
                col3Header = "Share",
                rows = shown.map { d ->
                    TableRowData(
                        label = d.label,
                        col2 = formatInr(d.value),
                        col3 = "${((d.value / total) * 100.0).roundToInt()}%",
                        dotColor = d.color
                    )
                },
                selectedIndex = selectedIdx,
                onSelectRow = { selectedIdx = it }
            )
        }
    }
}

// 2. HORIZONTAL BAR CHART CARD
@Composable
fun HorizontalBarChartCard(
    title: String,
    subtitle: String,
    data: List<ChartBarDatum>,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    val shown = remember(data) { data.take(6) }
    val progress = rememberChartAnimProgress(shown.size)
    val maxVal = (shown.maxOfOrNull { it.value } ?: 1.0).coerceAtLeast(1.0)
    val total = shown.sumOf { it.value }.coerceAtLeast(1.0)
    var selectedIdx by remember { mutableIntStateOf(-1) }

    val selectedText = if (selectedIdx in shown.indices) {
        val d = shown[selectedIdx]
        "${d.label} • ${formatInr(d.value)} (${((d.value / total) * 100).roundToInt()}%)"
    } else null

    ChartDashboardCardShell(
        tagLabel = "Horizontal Bar • Tap row",
        title = title,
        headlineValue = formatCompactInr(shown.firstOrNull()?.value ?: 0.0),
        subtitle = subtitle,
        badgeColor = palette.accentBlue,
        selectedBannerText = selectedText,
        modifier = modifier
    ) {
        if (shown.isEmpty()) {
            EmptyChartState("No ranked records yet")
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                shown.forEachIndexed { idx, item ->
                    val frac = ((item.value / maxVal).toFloat() * progress).coerceIn(0.05f, 1f)
                    val isSelected = selectedIdx == idx
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { selectedIdx = if (isSelected) -1 else idx }
                            .padding(vertical = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "${formatInr(item.value)} (${((item.value / total) * 100).roundToInt()}%)",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = item.color
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(11.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(palette.cardMuted)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(frac)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(item.color, item.color.copy(alpha = 0.65f))
                                        )
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}

// 3. AREA RANGE & LINE CHART CARD (Tap-to-inspect any point + Low/Avg/High Table!)
@Composable
fun AreaRangeLineChartCard(
    title: String,
    subtitle: String,
    data: List<ChartRangeDatum>,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    val progress = rememberChartAnimProgress(data.size)
    val avgOverall = if (data.isEmpty()) 0.0 else data.map { it.avg }.average()
    var selectedIdx by remember { mutableIntStateOf(-1) }

    val selectedText = if (selectedIdx in data.indices) {
        val d = data[selectedIdx]
        "${d.label} • Low: ${formatCompactInr(d.low)} | Avg: ${formatCompactInr(d.avg)} | High: ${formatCompactInr(d.high)}"
    } else null

    ChartDashboardCardShell(
        tagLabel = "Area Range & Line • Tap graph",
        title = title,
        headlineValue = "Avg ${formatCompactInr(avgOverall)}",
        subtitle = subtitle,
        badgeColor = palette.accentCyan,
        selectedBannerText = selectedText,
        modifier = modifier
    ) {
        if (data.size < 2) {
            EmptyChartState("Need at least 2 billing days for range trend")
        } else {
            val maxV = (data.maxOfOrNull { it.high } ?: 1.0).coerceAtLeast(1.0)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .pointerInput(data) {
                        detectTapGestures { offset ->
                            val step = size.width.toFloat() / (data.size - 1).coerceAtLeast(1)
                            val idx = (offset.x / step).roundToInt().coerceIn(0, data.lastIndex)
                            selectedIdx = if (selectedIdx == idx) -1 else idx
                        }
                    }
            ) {
                val w = size.width
                val h = size.height - 16f
                val step = w / (data.size - 1).coerceAtLeast(1)

                val areaPath = Path()
                data.forEachIndexed { idx, d ->
                    val x = idx * step
                    val yHigh = h - ((d.high / maxV).toFloat() * h * progress)
                    if (idx == 0) areaPath.moveTo(x, yHigh) else areaPath.lineTo(x, yHigh)
                }
                for (idx in data.indices.reversed()) {
                    val x = idx * step
                    val yLow = h - ((data[idx].low / maxV).toFloat() * h * progress)
                    areaPath.lineTo(x, yLow)
                }
                areaPath.close()
                drawPath(
                    path = areaPath,
                    brush = Brush.verticalGradient(
                        listOf(AuroraCyan.copy(alpha = 0.34f), AuroraBlue.copy(alpha = 0.08f))
                    )
                )

                val avgPath = Path()
                data.forEachIndexed { idx, d ->
                    val x = idx * step
                    val yAvg = h - ((d.avg / maxV).toFloat() * h * progress)
                    if (idx == 0) avgPath.moveTo(x, yAvg) else avgPath.lineTo(x, yAvg)
                }
                drawPath(avgPath, color = AuroraCyan, style = Stroke(width = 4.5f, cap = StrokeCap.Round))

                data.forEachIndexed { idx, d ->
                    val x = idx * step
                    val yAvg = h - ((d.avg / maxV).toFloat() * h * progress)
                    val isSel = idx == selectedIdx
                    if (isSel) {
                        drawLine(
                            color = AuroraCyan.copy(alpha = 0.55f),
                            start = Offset(x, 0f),
                            end = Offset(x, h),
                            strokeWidth = 2.5f
                        )
                    }
                    drawCircle(color = if (isSel) AuroraPink else AuroraCyan, radius = if (isSel) 9f else 5.5f, center = Offset(x, yAvg))
                    drawCircle(color = Color.White, radius = if (isSel) 4f else 2.5f, center = Offset(x, yAvg))
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                data.forEachIndexed { idx, d ->
                    Text(
                        text = d.label.take(5),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        fontWeight = if (idx == selectedIdx) FontWeight.Black else FontWeight.Medium,
                        color = if (idx == selectedIdx) palette.accentCyan else palette.textSecondary,
                        modifier = Modifier.clickable { selectedIdx = if (selectedIdx == idx) -1 else idx }
                    )
                }
            }

            ChartInfoDataTable(
                col1Header = "Day",
                col2Header = "Avg",
                col3Header = "Low – High",
                rows = data.take(6).map { d ->
                    TableRowData(
                        label = d.label,
                        col2 = formatCompactInr(d.avg),
                        col3 = "${formatCompactInr(d.low)}–${formatCompactInr(d.high)}",
                        dotColor = AuroraCyan
                    )
                },
                selectedIndex = selectedIdx,
                onSelectRow = { selectedIdx = it }
            )
        }
    }
}

// 4. DONUT CHART CARD (Tap slice on Donut OR table row!)
@Composable
fun DonutChartCard(
    title: String,
    subtitle: String,
    slices: List<ChartBarDatum>,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    val shown = remember(slices) { slices.take(6) }
    val progress = rememberChartAnimProgress(shown.size)
    val total = shown.sumOf { it.value }.coerceAtLeast(0.0)
    var selectedIdx by remember { mutableIntStateOf(-1) }

    val selectedText = if (selectedIdx in shown.indices && total > 0.0) {
        val s = shown[selectedIdx]
        "${s.label} • ${formatInr(s.value)} (${((s.value / total) * 100).roundToInt()}%)"
    } else null

    ChartDashboardCardShell(
        tagLabel = "Donut Mix • Tap slice",
        title = title,
        headlineValue = formatCompactInr(total),
        subtitle = subtitle,
        badgeColor = palette.accentPink,
        selectedBannerText = selectedText,
        modifier = modifier
    ) {
        if (shown.isEmpty() || total <= 0.0) {
            EmptyChartState("Record bills to view payment & mix donut")
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(134.dp)
                        .pointerInput(shown) {
                            detectTapGestures { offset ->
                                val cx = size.width / 2f
                                val cy = size.height / 2f
                                var angle = Math.toDegrees(atan2((offset.y - cy).toDouble(), (offset.x - cx).toDouble())).toFloat()
                                angle = (angle + 90f + 360f) % 360f
                                var acc = 0f
                                shown.forEachIndexed { idx, s ->
                                    val sweep = ((s.value / total).toFloat()) * 360f
                                    if (angle >= acc && angle <= acc + sweep) {
                                        selectedIdx = if (selectedIdx == idx) -1 else idx
                                        return@detectTapGestures
                                    }
                                    acc += sweep
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        var startAngle = -90f
                        val pad = 16f
                        val arcSize = Size(size.width - pad * 2, size.height - pad * 2)
                        shown.forEachIndexed { idx, slice ->
                            val sweep = ((slice.value / total).toFloat() * 360f * progress).coerceAtLeast(3f)
                            val strokeW = if (idx == selectedIdx) 28f else 22f
                            drawArc(
                                color = slice.color,
                                startAngle = startAngle,
                                sweepAngle = (sweep - 2.5f).coerceAtLeast(1f),
                                useCenter = false,
                                topLeft = Offset(pad, pad),
                                size = arcSize,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round)
                            )
                            startAngle += sweep
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (selectedIdx in shown.indices) {
                                "${((shown[selectedIdx].value / total) * 100).roundToInt()}%"
                            } else "100%",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = palette.textPrimary
                        )
                        Text(
                            text = if (selectedIdx in shown.indices) shown[selectedIdx].label.take(9) else "Total Mix",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary,
                            maxLines = 1
                        )
                    }
                }

                // Side-by-side compact legend + values
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    shown.forEachIndexed { idx, slice ->
                        val pct = ((slice.value / total) * 100).roundToInt()
                        val isSel = selectedIdx == idx
                        Surface(
                            onClick = { selectedIdx = if (isSel) -1 else idx },
                            color = if (isSel) slice.color.copy(alpha = 0.16f) else palette.cardMuted,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (isSel) slice.color else palette.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(slice.color))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = slice.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "${formatCompactInr(slice.value)} ($pct%)",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = slice.color
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// 5. DOUGHNUT MULTI-RING CHART CARD
@Composable
fun DoughnutMultiRingChartCard(
    title: String,
    subtitle: String,
    rings: List<Triple<String, Float, Color>>,
    headlineValue: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    val shown = remember(rings) { rings.take(4) }
    val progress = rememberChartAnimProgress(shown.size)
    var selectedIdx by remember { mutableIntStateOf(-1) }

    val selectedText = if (selectedIdx in shown.indices) {
        val (lbl, ratio, _) = shown[selectedIdx]
        "$lbl • ${(ratio.coerceIn(0f, 1f) * 100).roundToInt()}% score"
    } else null

    ChartDashboardCardShell(
        tagLabel = "Multi-Ring Health",
        title = title,
        headlineValue = headlineValue,
        subtitle = subtitle,
        badgeColor = palette.accentEmerald,
        selectedBannerText = selectedText,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(modifier = Modifier.size(134.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    shown.forEachIndexed { idx, (_, ratio, color) ->
                        val inset = 10f + idx * 17f
                        val arcSz = Size(
                            (size.width - inset * 2).coerceAtLeast(10f),
                            (size.height - inset * 2).coerceAtLeast(10f)
                        )
                        val strokeW = if (idx == selectedIdx) 13f else 10f
                        drawArc(
                            color = color.copy(alpha = 0.18f),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSz,
                            style = Stroke(width = strokeW)
                        )
                        drawArc(
                            color = color,
                            startAngle = -90f,
                            sweepAngle = (ratio.coerceIn(0.05f, 1f) * 360f * progress),
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSz,
                            style = Stroke(width = strokeW, cap = StrokeCap.Round)
                        )
                    }
                }
                Text(
                    text = headlineValue,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = palette.textPrimary
                )
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                shown.forEachIndexed { idx, (label, ratio, color) ->
                    val isSel = selectedIdx == idx
                    Surface(
                        onClick = { selectedIdx = if (isSel) -1 else idx },
                        color = if (isSel) color.copy(alpha = 0.16f) else palette.cardMuted,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (isSel) color else palette.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(color))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "${(ratio.coerceIn(0f, 1f) * 100).roundToInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Black,
                                color = color
                            )
                        }
                    }
                }
            }
        }
    }
}

// 6. SPLINE AREA CHART CARD (Tap-to-inspect curve + Full Data Table!)
@Composable
fun SplineAreaChartCard(
    title: String,
    subtitle: String,
    points: List<Pair<String, Double>>,
    lineColor: Color = AuroraPurple,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    val progress = rememberChartAnimProgress(points.size)
    val total = points.sumOf { it.second }
    var selectedIdx by remember { mutableIntStateOf(-1) }

    val selectedText = if (selectedIdx in points.indices) {
        val (lbl, v) = points[selectedIdx]
        val pct = if (total > 0.0) ((v / total) * 100).roundToInt() else 0
        "$lbl • ${formatInr(v)} ($pct% of period)"
    } else null

    ChartDashboardCardShell(
        tagLabel = "Spline Trend • Tap point",
        title = title,
        headlineValue = formatCompactInr(total),
        subtitle = subtitle,
        badgeColor = lineColor,
        selectedBannerText = selectedText,
        modifier = modifier
    ) {
        if (points.size < 2) {
            EmptyChartState("Create sales bills to see smooth trend curve")
        } else {
            val maxV = (points.maxOfOrNull { it.second } ?: 1.0).coerceAtLeast(1.0)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
                    .pointerInput(points) {
                        detectTapGestures { offset ->
                            val step = size.width.toFloat() / (points.size - 1).coerceAtLeast(1)
                            val idx = (offset.x / step).roundToInt().coerceIn(0, points.lastIndex)
                            selectedIdx = if (selectedIdx == idx) -1 else idx
                        }
                    }
            ) {
                val w = size.width
                val h = size.height - 12f
                val step = w / (points.size - 1).coerceAtLeast(1)
                val coords = points.mapIndexed { idx, (_, v) ->
                    Offset(idx * step, h - ((v / maxV).toFloat() * h * 0.88f * progress))
                }
                val curve = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    for (i in 0 until coords.lastIndex) {
                        val p0 = coords[i]
                        val p1 = coords[i + 1]
                        val midX = (p0.x + p1.x) / 2f
                        cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                    }
                }
                val fillPath = Path().apply {
                    addPath(curve)
                    lineTo(coords.last().x, h)
                    lineTo(coords.first().x, h)
                    close()
                }
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        listOf(lineColor.copy(alpha = 0.36f), Color.Transparent)
                    )
                )
                drawPath(curve, color = lineColor, style = Stroke(width = 5f, cap = StrokeCap.Round))

                coords.forEachIndexed { idx, pt ->
                    val isSel = idx == selectedIdx
                    if (isSel) {
                        drawLine(
                            color = lineColor.copy(alpha = 0.45f),
                            start = Offset(pt.x, 0f),
                            end = Offset(pt.x, h),
                            strokeWidth = 2.5f
                        )
                    }
                    drawCircle(color = if (isSel) AuroraPink else lineColor, radius = if (isSel) 9f else 5.5f, center = pt)
                    drawCircle(color = Color.White, radius = if (isSel) 4f else 2.5f, center = pt)
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                points.forEachIndexed { idx, (lbl, _) ->
                    Text(
                        text = lbl.take(5),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        fontWeight = if (idx == selectedIdx) FontWeight.Black else FontWeight.Medium,
                        color = if (idx == selectedIdx) lineColor else palette.textSecondary,
                        modifier = Modifier.clickable { selectedIdx = if (selectedIdx == idx) -1 else idx }
                    )
                }
            }

            ChartInfoDataTable(
                col1Header = "Day / Period",
                col2Header = "Amount",
                col3Header = "Share",
                rows = points.map { (lbl, v) ->
                    val pct = if (total > 0.0) ((v / total) * 100).roundToInt() else 0
                    TableRowData(
                        label = lbl,
                        col2 = formatInr(v),
                        col3 = "$pct%",
                        dotColor = lineColor
                    )
                },
                selectedIndex = selectedIdx,
                onSelectRow = { selectedIdx = it }
            )
        }
    }
}

// 7. STACKED BAR CHART CARD
@Composable
fun StackedBarChartCard(
    title: String,
    subtitle: String,
    data: List<ChartStackedDatum>,
    primaryLabel: String,
    secondaryLabel: String,
    primaryColor: Color = AuroraEmerald,
    secondaryColor: Color = AuroraPink,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    val shown = remember(data) { data.take(6) }
    val progress = rememberChartAnimProgress(shown.size)
    val totalAll = shown.sumOf { it.primary + it.secondary }
    var selectedIdx by remember { mutableIntStateOf(-1) }

    val selectedText = if (selectedIdx in shown.indices) {
        val d = shown[selectedIdx]
        "${d.label} • $primaryLabel: ${formatCompactInr(d.primary)} | $secondaryLabel: ${formatCompactInr(d.secondary)}"
    } else null

    ChartDashboardCardShell(
        tagLabel = "Stacked Bar • Tap row",
        title = title,
        headlineValue = formatCompactInr(totalAll),
        subtitle = subtitle,
        badgeColor = primaryColor,
        selectedBannerText = selectedText,
        modifier = modifier
    ) {
        ChartLegendRow(listOf(primaryLabel to primaryColor, secondaryLabel to secondaryColor))
        if (shown.isEmpty()) {
            EmptyChartState("No stacked comparison records yet")
        } else {
            val maxRow = (shown.maxOfOrNull { it.primary + it.secondary } ?: 1.0).coerceAtLeast(1.0)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                shown.forEachIndexed { idx, row ->
                    val rowSum = (row.primary + row.secondary).coerceAtLeast(0.01)
                    val totalFrac = ((rowSum / maxRow).toFloat() * progress).coerceIn(0.08f, 1f)
                    val pRatio = (row.primary / rowSum).toFloat().coerceIn(0f, 1f)
                    val isSel = selectedIdx == idx
                    Column(
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedIdx = if (isSel) -1 else idx }
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                row.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSel) FontWeight.Black else FontWeight.Bold,
                                color = palette.textPrimary
                            )
                            Text(
                                "${formatCompactInr(row.primary)} / ${formatCompactInr(row.secondary)}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textSecondary
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(palette.cardMuted)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth(totalFrac)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(999.dp))
                            ) {
                                if (pRatio > 0.01f) {
                                    Box(modifier = Modifier.weight(pRatio).fillMaxHeight().background(primaryColor))
                                }
                                if (1f - pRatio > 0.01f) {
                                    Box(modifier = Modifier.weight(1f - pRatio).fillMaxHeight().background(secondaryColor))
                                }
                            }
                        }
                    }
                }
            }

            ChartInfoDataTable(
                col1Header = "Bucket",
                col2Header = primaryLabel,
                col3Header = secondaryLabel,
                rows = shown.map { d ->
                    TableRowData(
                        label = d.label,
                        col2 = formatCompactInr(d.primary),
                        col3 = formatCompactInr(d.secondary),
                        dotColor = primaryColor
                    )
                },
                selectedIndex = selectedIdx,
                onSelectRow = { selectedIdx = it }
            )
        }
    }
}

// 8. RANKED BAR CHART CARD
@Composable
fun RankedBarChartCard(
    title: String,
    subtitle: String,
    data: List<ChartBarDatum>,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    val shown = remember(data) { data.take(5) }
    val progress = rememberChartAnimProgress(shown.size)
    val maxV = (shown.maxOfOrNull { it.value } ?: 1.0).coerceAtLeast(1.0)
    val total = shown.sumOf { it.value }.coerceAtLeast(1.0)
    val medals = listOf(AuroraAmber, AuroraBlue, AuroraPurple, AuroraPink, AuroraEmerald)
    var selectedIdx by remember { mutableIntStateOf(-1) }

    val selectedText = if (selectedIdx in shown.indices) {
        val item = shown[selectedIdx]
        "Rank #${selectedIdx + 1}: ${item.label} • ${formatInr(item.value)} (${((item.value / total) * 100).roundToInt()}%)"
    } else null

    ChartDashboardCardShell(
        tagLabel = "Top Leaderboard",
        title = title,
        headlineValue = "#1 ${shown.firstOrNull()?.label?.take(10) ?: "-"}",
        subtitle = subtitle,
        badgeColor = palette.accentAmber,
        selectedBannerText = selectedText,
        modifier = modifier
    ) {
        if (shown.isEmpty()) {
            EmptyChartState("Sell items to populate your top ranking")
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                shown.forEachIndexed { idx, item ->
                    val medal = medals[idx % medals.size]
                    val frac = ((item.value / maxV).toFloat() * progress).coerceIn(0.06f, 1f)
                    val isSel = selectedIdx == idx
                    Surface(
                        onClick = { selectedIdx = if (isSel) -1 else idx },
                        color = if (isSel) medal.copy(alpha = 0.14f) else Color.Transparent,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = medal.copy(alpha = if (palette.isDark) 0.25f else 0.14f),
                                shape = CircleShape,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "#${idx + 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Black,
                                        color = medal
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "${formatInr(item.value)} (${((item.value / total) * 100).roundToInt()}%)",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = medal
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(palette.cardMuted)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(frac)
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(medal)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// 9. OVERLAPPING AREA CHART CARD (Tap to compare Sales vs Purchase + Table!)
@Composable
fun OverlappingAreaChartCard(
    title: String,
    subtitle: String,
    labels: List<String>,
    seriesA: List<Double>,
    seriesB: List<Double>,
    labelA: String = "Sales",
    labelB: String = "Purchase",
    colorA: Color = AuroraBlue,
    colorB: Color = AuroraPink,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    val progress = rememberChartAnimProgress(labels.size)
    val sumA = seriesA.sum()
    val sumB = seriesB.sum()
    var selectedIdx by remember { mutableIntStateOf(-1) }

    val selectedText = if (selectedIdx in labels.indices) {
        val a = seriesA.getOrElse(selectedIdx) { 0.0 }
        val b = seriesB.getOrElse(selectedIdx) { 0.0 }
        "${labels[selectedIdx]} • $labelA: ${formatInr(a)} | $labelB: ${formatInr(b)}"
    } else null

    ChartDashboardCardShell(
        tagLabel = "Overlapping Area • Tap day",
        title = title,
        headlineValue = formatCompactInr(sumA - sumB),
        subtitle = subtitle,
        badgeColor = colorA,
        selectedBannerText = selectedText,
        modifier = modifier
    ) {
        ChartLegendRow(listOf(labelA to colorA, labelB to colorB))
        if (labels.size < 2) {
            EmptyChartState("Record Sales & Purchase bills to compare trends")
        } else {
            val maxV = maxOf(seriesA.maxOrNull() ?: 0.0, seriesB.maxOrNull() ?: 0.0, 1.0)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
                    .pointerInput(labels) {
                        detectTapGestures { offset ->
                            val step = size.width.toFloat() / (labels.size - 1).coerceAtLeast(1)
                            val idx = (offset.x / step).roundToInt().coerceIn(0, labels.lastIndex)
                            selectedIdx = if (selectedIdx == idx) -1 else idx
                        }
                    }
            ) {
                val w = size.width
                val h = size.height - 10f
                val step = w / (labels.size - 1).coerceAtLeast(1)

                fun drawSeries(values: List<Double>, color: Color) {
                    val line = Path()
                    val pts = values.mapIndexed { idx, v ->
                        val x = idx * step
                        val y = h - ((v / maxV).toFloat() * h * 0.88f * progress)
                        if (idx == 0) line.moveTo(x, y) else line.lineTo(x, y)
                        Offset(x, y)
                    }
                    val fill = Path().apply {
                        addPath(line)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(fill, brush = Brush.verticalGradient(listOf(color.copy(alpha = 0.28f), Color.Transparent)))
                    drawPath(line, color = color, style = Stroke(width = 4f, cap = StrokeCap.Round))
                    pts.forEachIndexed { idx, pt ->
                        val isSel = idx == selectedIdx
                        drawCircle(color = color, radius = if (isSel) 8f else 4.5f, center = pt)
                    }
                }
                drawSeries(seriesB, colorB)
                drawSeries(seriesA, colorA)
                if (selectedIdx in labels.indices) {
                    val x = selectedIdx * step
                    drawLine(
                        color = palette.textPrimary.copy(alpha = 0.45f),
                        start = Offset(x, 0f),
                        end = Offset(x, h),
                        strokeWidth = 2f
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                labels.forEachIndexed { idx, lbl ->
                    Text(
                        text = lbl.take(5),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        fontWeight = if (idx == selectedIdx) FontWeight.Black else FontWeight.Medium,
                        color = if (idx == selectedIdx) colorA else palette.textSecondary,
                        modifier = Modifier.clickable { selectedIdx = if (selectedIdx == idx) -1 else idx }
                    )
                }
            }

            ChartInfoDataTable(
                col1Header = "Day",
                col2Header = labelA,
                col3Header = labelB,
                rows = labels.mapIndexed { idx, lbl ->
                    TableRowData(
                        label = lbl,
                        col2 = formatCompactInr(seriesA.getOrElse(idx) { 0.0 }),
                        col3 = formatCompactInr(seriesB.getOrElse(idx) { 0.0 }),
                        dotColor = colorA
                    )
                },
                selectedIndex = selectedIdx,
                onSelectRow = { selectedIdx = it }
            )
        }
    }
}

// 10. MIRRORED AREA CHART CARD (Cash IN vs Cash OUT Butterfly + Table!)
@Composable
fun MirroredAreaChartCard(
    title: String,
    subtitle: String,
    labels: List<String>,
    inflows: List<Double>,
    outflows: List<Double>,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    val progress = rememberChartAnimProgress(labels.size)
    val net = inflows.sum() - outflows.sum()
    var selectedIdx by remember { mutableIntStateOf(-1) }

    val selectedText = if (selectedIdx in labels.indices) {
        val inc = inflows.getOrElse(selectedIdx) { 0.0 }
        val out = outflows.getOrElse(selectedIdx) { 0.0 }
        "${labels[selectedIdx]} • IN: +${formatCompactInr(inc)} | OUT: -${formatCompactInr(out)} | Net: ${formatCompactInr(inc - out)}"
    } else null

    ChartDashboardCardShell(
        tagLabel = "Mirrored Flow • Tap day",
        title = title,
        headlineValue = "${if (net >= 0) "+" else ""}${formatCompactInr(net)}",
        subtitle = subtitle,
        badgeColor = if (net >= 0) palette.accentEmerald else palette.accentRose,
        selectedBannerText = selectedText,
        modifier = modifier
    ) {
        ChartLegendRow(listOf("Cash IN (Top)" to AuroraEmerald, "Cash OUT (Bottom)" to AuroraRose))
        if (labels.size < 2) {
            EmptyChartState("Log Cashbook IN & OUT entries for butterfly flow")
        } else {
            val maxV = maxOf(inflows.maxOrNull() ?: 0.0, outflows.maxOrNull() ?: 0.0, 1.0)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .pointerInput(labels) {
                        detectTapGestures { offset ->
                            val step = size.width.toFloat() / (labels.size - 1).coerceAtLeast(1)
                            val idx = (offset.x / step).roundToInt().coerceIn(0, labels.lastIndex)
                            selectedIdx = if (selectedIdx == idx) -1 else idx
                        }
                    }
            ) {
                val w = size.width
                val midY = size.height / 2f
                val step = w / (labels.size - 1).coerceAtLeast(1)

                drawLine(color = palette.border, start = Offset(0f, midY), end = Offset(w, midY), strokeWidth = 2f)

                val topLine = Path()
                inflows.forEachIndexed { idx, v ->
                    val x = idx * step
                    val y = midY - ((v / maxV).toFloat() * (midY - 8f) * progress)
                    if (idx == 0) topLine.moveTo(x, y) else topLine.lineTo(x, y)
                }
                val topFill = Path().apply {
                    addPath(topLine)
                    lineTo(w, midY)
                    lineTo(0f, midY)
                    close()
                }
                drawPath(topFill, color = AuroraEmerald.copy(alpha = 0.28f))
                drawPath(topLine, color = AuroraEmerald, style = Stroke(width = 3.5f))

                val botLine = Path()
                outflows.forEachIndexed { idx, v ->
                    val x = idx * step
                    val y = midY + ((v / maxV).toFloat() * (midY - 8f) * progress)
                    if (idx == 0) botLine.moveTo(x, y) else botLine.lineTo(x, y)
                }
                val botFill = Path().apply {
                    addPath(botLine)
                    lineTo(w, midY)
                    lineTo(0f, midY)
                    close()
                }
                drawPath(botFill, color = AuroraRose.copy(alpha = 0.28f))
                drawPath(botLine, color = AuroraRose, style = Stroke(width = 3.5f))

                if (selectedIdx in labels.indices) {
                    val x = selectedIdx * step
                    drawLine(
                        color = palette.textPrimary.copy(alpha = 0.55f),
                        start = Offset(x, 4f),
                        end = Offset(x, size.height - 4f),
                        strokeWidth = 2.5f
                    )
                }
            }

            ChartInfoDataTable(
                col1Header = "Day",
                col2Header = "Cash IN",
                col3Header = "Cash OUT",
                rows = labels.mapIndexed { idx, lbl ->
                    TableRowData(
                        label = lbl,
                        col2 = "+${formatCompactInr(inflows.getOrElse(idx) { 0.0 })}",
                        col3 = "-${formatCompactInr(outflows.getOrElse(idx) { 0.0 })}",
                        dotColor = AuroraEmerald
                    )
                },
                selectedIndex = selectedIdx,
                onSelectRow = { selectedIdx = it }
            )
        }
    }
}

// 11. STACKED COLUMN CHART CARD (Tap any column + Data Table!)
@Composable
fun StackedColumnChartCard(
    title: String,
    subtitle: String,
    data: List<ChartStackedDatum>,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    val shown = remember(data) { data.take(6) }
    val progress = rememberChartAnimProgress(shown.size)
    val total = shown.sumOf { it.primary + it.secondary + it.tertiary }
    var selectedIdx by remember { mutableIntStateOf(-1) }

    val selectedText = if (selectedIdx in shown.indices) {
        val d = shown[selectedIdx]
        "${d.label} • Cash: ${formatCompactInr(d.primary)} | UPI: ${formatCompactInr(d.secondary)} | Udhar: ${formatCompactInr(d.tertiary)}"
    } else null

    ChartDashboardCardShell(
        tagLabel = "Stacked Column • Tap column",
        title = title,
        headlineValue = formatCompactInr(total),
        subtitle = subtitle,
        badgeColor = palette.accentPurple,
        selectedBannerText = selectedText,
        modifier = modifier
    ) {
        ChartLegendRow(listOf("Cash" to AuroraEmerald, "UPI/Bank" to AuroraBlue, tx("Udhar", "Credit") to AuroraRose))
        if (shown.isEmpty()) {
            EmptyChartState("Create bills across payment modes to see stacked columns")
        } else {
            val maxCol = (shown.maxOfOrNull { it.primary + it.secondary + it.tertiary } ?: 1.0).coerceAtLeast(1.0)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(146.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                shown.forEachIndexed { idx, col ->
                    val colSum = (col.primary + col.secondary + col.tertiary).coerceAtLeast(0.01)
                    val colFrac = ((colSum / maxCol).toFloat() * progress).coerceIn(0.08f, 1f)
                    val isSel = selectedIdx == idx
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable { selectedIdx = if (isSel) -1 else idx },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth(if (isSel) 0.78f else 0.64f)
                                .fillMaxHeight(colFrac * 0.80f)
                                .clip(RoundedCornerShape(8.dp))
                        ) {
                            if (col.tertiary > 0.0) {
                                Box(modifier = Modifier.weight((col.tertiary / colSum).toFloat().coerceAtLeast(0.05f)).fillMaxWidth().background(AuroraRose))
                            }
                            if (col.secondary > 0.0) {
                                Box(modifier = Modifier.weight((col.secondary / colSum).toFloat().coerceAtLeast(0.05f)).fillMaxWidth().background(AuroraBlue))
                            }
                            if (col.primary > 0.0) {
                                Box(modifier = Modifier.weight((col.primary / colSum).toFloat().coerceAtLeast(0.05f)).fillMaxWidth().background(AuroraEmerald))
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = col.label.take(5),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            fontWeight = if (isSel) FontWeight.Black else FontWeight.SemiBold,
                            color = if (isSel) palette.accentPurple else palette.textSecondary,
                            maxLines = 1
                        )
                    }
                }
            }

            ChartInfoDataTable(
                col1Header = "Day",
                col2Header = "Cash + UPI",
                col3Header = tx("Udhar", "Credit"),
                rows = shown.map { d ->
                    TableRowData(
                        label = d.label,
                        col2 = formatCompactInr(d.primary + d.secondary),
                        col3 = formatCompactInr(d.tertiary),
                        dotColor = AuroraPurple
                    )
                },
                selectedIndex = selectedIdx,
                onSelectRow = { selectedIdx = it }
            )
        }
    }
}

// 12. FLOATING BAR CHART CARD (Min-Max Cost-to-Selling Spread + Data Table!)
@Composable
fun FloatingBarChartCard(
    title: String,
    subtitle: String,
    data: List<ChartFloatingDatum>,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    val shown = remember(data) { data.take(6) }
    val progress = rememberChartAnimProgress(shown.size)
    val avgSpread = if (shown.isEmpty()) 0.0 else shown.map { (it.maxVal - it.minVal).coerceAtLeast(0.0) }.average()
    var selectedIdx by remember { mutableIntStateOf(-1) }

    val selectedText = if (selectedIdx in shown.indices) {
        val d = shown[selectedIdx]
        val margin = (d.maxVal - d.minVal).coerceAtLeast(0.0)
        val pct = if (d.minVal > 0.0) ((margin / d.minVal) * 100.0).roundToInt() else 0
        "${d.label} • Cost: ${formatInr(d.minVal)} → Sell: ${formatInr(d.maxVal)} (+${formatInr(margin)} / $pct%)"
    } else null

    ChartDashboardCardShell(
        tagLabel = "Floating Margin • Tap row",
        title = title,
        headlineValue = "+${formatCompactInr(avgSpread)}",
        subtitle = subtitle,
        badgeColor = palette.accentBlue,
        selectedBannerText = selectedText,
        modifier = modifier
    ) {
        if (shown.isEmpty()) {
            EmptyChartState("Add products with Cost & Selling price to view margins")
        } else {
            val globalMax = (shown.maxOfOrNull { it.maxVal } ?: 1.0).coerceAtLeast(1.0)
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                shown.forEachIndexed { idx, item ->
                    val startFrac = (item.minVal / globalMax).toFloat().coerceIn(0f, 0.9f)
                    val endFrac = (item.maxVal / globalMax).toFloat().coerceIn(startFrac + 0.06f, 1f)
                    val isSel = selectedIdx == idx
                    Column(
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedIdx = if (isSel) -1 else idx }
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSel) FontWeight.Black else FontWeight.Bold,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "CP ${formatCompactInr(item.minVal)} → SP ${formatCompactInr(item.maxVal)}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = item.color
                            )
                        }
                        Canvas(modifier = Modifier.fillMaxWidth().height(12.dp)) {
                            drawRoundRect(
                                color = palette.cardMuted,
                                cornerRadius = CornerRadius(999f, 999f),
                                size = size
                            )
                            val left = size.width * startFrac
                            val width = ((size.width * (endFrac - startFrac)) * progress).coerceAtLeast(14f)
                            drawRoundRect(
                                brush = Brush.horizontalGradient(listOf(item.color.copy(alpha = 0.7f), item.color)),
                                topLeft = Offset(left, 0f),
                                size = Size(width, size.height),
                                cornerRadius = CornerRadius(999f, 999f)
                            )
                        }
                    }
                }
            }

            ChartInfoDataTable(
                col1Header = "Product",
                col2Header = "Cost → Sell",
                col3Header = "Profit",
                rows = shown.map { d ->
                    TableRowData(
                        label = d.label,
                        col2 = "${formatCompactInr(d.minVal)}→${formatCompactInr(d.maxVal)}",
                        col3 = "+${formatCompactInr((d.maxVal - d.minVal).coerceAtLeast(0.0))}",
                        dotColor = d.color
                    )
                },
                selectedIndex = selectedIdx,
                onSelectRow = { selectedIdx = it }
            )
        }
    }
}

// 13. 30-DAY ACTIVITY HEATMAP CARD (Tap any day tile + Top Active Days Table!)
@Composable
fun ActivityHeatmapChartCard(
    title: String,
    subtitle: String,
    cells: List<ChartHeatmapCell>,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    val maxV = (cells.maxOfOrNull { it.value } ?: 1.0).coerceAtLeast(1.0)
    val activeDays = cells.count { it.count > 0 }
    var selectedCellIdx by remember { mutableIntStateOf(-1) }

    val selectedText = if (selectedCellIdx in cells.indices) {
        val c = cells[selectedCellIdx]
        "${c.dayLabel} • ${c.count} bills • Sales ${formatInr(c.value)}"
    } else null

    val topActiveDays = remember(cells) {
        cells.filter { it.value > 0.0 || it.count > 0 }.sortedByDescending { it.value }.take(5)
    }

    ChartDashboardCardShell(
        tagLabel = "30-Day Heatmap • Tap tile",
        title = title,
        headlineValue = "$activeDays active d",
        subtitle = subtitle,
        badgeColor = palette.accentPurple,
        selectedBannerText = selectedText,
        modifier = modifier
    ) {
        val rows = cells.take(28).chunked(7)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            rows.forEachIndexed { rIdx, rowCells ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    rowCells.forEachIndexed { cIdx, cell ->
                        val flatIdx = rIdx * 7 + cIdx
                        val intensity = if (cell.value <= 0.0) 0f else ((cell.value / maxV).toFloat()).coerceIn(0.2f, 1f)
                        val cellColor = when {
                            intensity <= 0f -> palette.cardMuted
                            intensity < 0.35f -> AuroraPurple.copy(alpha = 0.30f)
                            intensity < 0.70f -> AuroraPurple.copy(alpha = 0.65f)
                            else -> AuroraPink
                        }
                        val isSel = flatIdx == selectedCellIdx
                        Surface(
                            onClick = { selectedCellIdx = if (isSel) -1 else flatIdx },
                            color = cellColor,
                            shape = RoundedCornerShape(8.dp),
                            border = if (isSel) BorderStroke(1.8.dp, palette.textPrimary) else null,
                            modifier = Modifier
                                .weight(1f)
                                .height(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = cell.dayLabel.takeLast(2).trim(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    fontWeight = FontWeight.Bold,
                                    color = if (intensity >= 0.65f) Color.White else palette.textPrimary
                                )
                            }
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Low", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                Spacer(Modifier.width(6.dp))
                listOf(palette.cardMuted, AuroraPurple.copy(0.32f), AuroraPurple.copy(0.68f), AuroraPink).forEach { c ->
                    Box(modifier = Modifier.size(12.dp).clip(RoundedCornerShape(3.dp)).background(c))
                    Spacer(Modifier.width(4.dp))
                }
                Text("Peak", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
            }

            if (topActiveDays.isNotEmpty()) {
                ChartInfoDataTable(
                    col1Header = "Top Peak Days",
                    col2Header = "Sales",
                    col3Header = "Bills",
                    rows = topActiveDays.map { d ->
                        TableRowData(
                            label = d.dayLabel,
                            col2 = formatInr(d.value),
                            col3 = "${d.count} bills",
                            dotColor = AuroraPink
                        )
                    },
                    selectedIndex = -1,
                    onSelectRow = { idx ->
                        val match = topActiveDays.getOrNull(idx)
                        if (match != null) {
                            selectedCellIdx = cells.indexOfFirst { it.dayLabel == match.dayLabel }
                        }
                    }
                )
            }
        }
    }
}
