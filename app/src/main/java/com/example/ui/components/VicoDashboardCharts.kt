package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ChartBlue
import com.example.ui.theme.ChartEmerald
import com.example.ui.theme.CredMonoMediumStyle
import com.example.ui.theme.CredOverlineStyle
import com.example.ui.theme.FintechNavy
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.LossCrimson
import com.example.ui.util.formatCompactInr
import com.example.ui.viewmodel.CategoryPerformanceMetric
import com.example.ui.viewmodel.ChartBucketPoint
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberAxisGuidelineComponent
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberAxisLabelComponent
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberBottom
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberStart
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberColumnCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLine
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.marker.rememberDefaultCartesianMarker
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.common.component.rememberLineComponent
import com.patrykandpatrick.vico.compose.common.component.rememberShapeComponent
import com.patrykandpatrick.vico.compose.common.component.rememberTextComponent
import com.patrykandpatrick.vico.compose.common.fill
import com.patrykandpatrick.vico.compose.common.insets
import com.patrykandpatrick.vico.compose.common.shader.verticalGradient
import com.patrykandpatrick.vico.core.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.core.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.CartesianValueFormatter
import com.patrykandpatrick.vico.core.cartesian.data.columnSeries
import com.patrykandpatrick.vico.core.cartesian.data.lineSeries
import com.patrykandpatrick.vico.core.cartesian.layer.ColumnCartesianLayer
import com.patrykandpatrick.vico.core.cartesian.layer.LineCartesianLayer
import com.patrykandpatrick.vico.core.common.shape.CorneredShape
import kotlin.math.roundToInt

/**
 * Vico 2.1.4 Multi-Series Area/Line Chart displaying Sales (Mint Emerald), Profit (Gold),
 * and Purchase (Cobalt/Slate) with theme-aware Warm Obsidian / Porcelain styling.
 */
@Composable
fun VicoMultiSeriesTrendChart(
    points: List<ChartBucketPoint>,
    title: String = "REVENUE & PROFIT VELOCITY",
    subtitle: String = "Tap & drag chart to inspect exact ₹",
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    val salesColor = palette.mintInk
    val profitColor = palette.goldAccent
    val buyColor = palette.accentBlue

    val hasData = points.any { it.sales > 0.0 || it.purchase > 0.0 || it.profit > 0.0 }
    val safePoints = remember(points) {
        if (points.size >= 2) points
        else if (points.size == 1) listOf(points[0], points[0].copy(label = ""))
        else listOf(
            ChartBucketPoint("D1", 0.0, 0.0, 0.0),
            ChartBucketPoint("D2", 0.0, 0.0, 0.0)
        )
    }

    val totalSales = remember(points) { points.sumOf { it.sales } }
    val totalProfit = remember(points) { points.sumOf { it.profit } }
    val totalPurchase = remember(points) { points.sumOf { it.purchase } }

    Surface(
        color = palette.card,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, palette.border),
        shadowElevation = if (palette.isDark) 2.dp else 4.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("vico_multi_series_trend_chart")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = CredOverlineStyle,
                        color = palette.mintInk
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ChartLegendDot(label = "Sales", color = salesColor, textColor = palette.textSecondary)
                    ChartLegendDot(label = "Profit", color = profitColor, textColor = palette.textSecondary)
                    ChartLegendDot(label = "Buy", color = buyColor, textColor = palette.textSecondary)
                }
            }

            // Crisp Numeric Strip above Vico Chart
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ChartMiniStatPill(
                    label = "SALES",
                    value = formatCompactInr(totalSales),
                    tint = salesColor,
                    bg = salesColor.copy(alpha = if (palette.isDark) 0.14f else 0.10f),
                    modifier = Modifier.weight(1f)
                )
                ChartMiniStatPill(
                    label = "PROFIT",
                    value = formatCompactInr(totalProfit),
                    tint = profitColor,
                    bg = profitColor.copy(alpha = if (palette.isDark) 0.14f else 0.10f),
                    modifier = Modifier.weight(1f)
                )
                ChartMiniStatPill(
                    label = "PURCHASE",
                    value = formatCompactInr(totalPurchase),
                    tint = buyColor,
                    bg = buyColor.copy(alpha = if (palette.isDark) 0.14f else 0.10f),
                    modifier = Modifier.weight(1f)
                )
            }

            if (!hasData) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.cardMuted),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Record a Sale or Purchase bill to visualize revenue & profit trends",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            } else {
                val modelProducer = remember { CartesianChartModelProducer() }
                LaunchedEffect(safePoints) {
                    modelProducer.runTransaction {
                        lineSeries {
                            series(safePoints.map { it.sales.coerceAtLeast(0.0) })
                            series(safePoints.map { it.profit.coerceAtLeast(0.0) })
                            series(safePoints.map { it.purchase.coerceAtLeast(0.0) })
                        }
                    }
                }

                val bottomFormatter = remember(safePoints) {
                    CartesianValueFormatter { _, x, _ ->
                        safePoints.getOrNull(x.roundToInt())?.label.orEmpty().ifBlank { " " }
                    }
                }
                val startFormatter = remember {
                    CartesianValueFormatter { _, y, _ ->
                        formatCompactInr(y)
                    }
                }

                val markerLabel = rememberTextComponent(
                    color = Color.White,
                    textSize = 11.sp,
                    padding = insets(horizontal = 8.dp, vertical = 4.dp),
                    background = rememberShapeComponent(
                        fill = fill(FintechNavy),
                        shape = CorneredShape.rounded(8f)
                    )
                )
                val marker = rememberDefaultCartesianMarker(label = markerLabel)

                val salesLine = LineCartesianLayer.rememberLine(
                    fill = LineCartesianLayer.LineFill.single(fill(salesColor)),
                    areaFill = LineCartesianLayer.AreaFill.single(
                        fill(
                            com.patrykandpatrick.vico.core.common.shader.ShaderProvider.verticalGradient(
                                arrayOf(salesColor.copy(alpha = 0.28f), salesColor.copy(alpha = 0.01f))
                            )
                        )
                    )
                )
                val profitLine = LineCartesianLayer.rememberLine(
                    fill = LineCartesianLayer.LineFill.single(fill(profitColor)),
                    areaFill = LineCartesianLayer.AreaFill.single(
                        fill(
                            com.patrykandpatrick.vico.core.common.shader.ShaderProvider.verticalGradient(
                                arrayOf(profitColor.copy(alpha = 0.22f), profitColor.copy(alpha = 0.01f))
                            )
                        )
                    )
                )
                val purchaseLine = LineCartesianLayer.rememberLine(
                    fill = LineCartesianLayer.LineFill.single(fill(buyColor))
                )

                CartesianChartHost(
                    chart = rememberCartesianChart(
                        rememberLineCartesianLayer(
                            lineProvider = LineCartesianLayer.LineProvider.series(
                                salesLine,
                                profitLine,
                                purchaseLine
                            )
                        ),
                        startAxis = VerticalAxis.rememberStart(
                            label = rememberAxisLabelComponent(
                                color = palette.textSecondary,
                                textSize = 10.sp
                            ),
                            guideline = rememberAxisGuidelineComponent(
                                fill = fill(palette.border.copy(alpha = 0.7f))
                            ),
                            valueFormatter = startFormatter
                        ),
                        bottomAxis = HorizontalAxis.rememberBottom(
                            label = rememberAxisLabelComponent(
                                color = palette.textSecondary,
                                textSize = 10.sp
                            ),
                            guideline = null,
                            valueFormatter = bottomFormatter
                        ),
                        marker = marker
                    ),
                    modelProducer = modelProducer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(195.dp)
                )
            }
        }
    }
}

/**
 * Vico 2.1.4 Grouped Column Chart comparing Category Sales vs Category Profit.
 */
@Composable
fun VicoCategoryColumnChart(
    categories: List<CategoryPerformanceMetric>,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    val hasData = categories.any { it.sales > 0.0 || it.profit > 0.0 }
    val salesColor = palette.accentBlue
    val profitColor = palette.mintInk

    Surface(
        color = palette.card,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, palette.border),
        shadowElevation = if (palette.isDark) 2.dp else 4.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("vico_category_column_chart")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "TOP CATEGORIES • SALES VS PROFIT",
                        style = CredOverlineStyle,
                        color = palette.mintInk
                    )
                    Text(
                        text = "Grouped comparison by product line",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ChartLegendDot(label = "Sales", color = salesColor, textColor = palette.textSecondary)
                    ChartLegendDot(label = "Profit", color = profitColor, textColor = palette.textSecondary)
                }
            }

            if (!hasData) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.cardMuted),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Category sales & profit bars will appear after your first Sale bill",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                }
            } else {
                val modelProducer = remember { CartesianChartModelProducer() }
                LaunchedEffect(categories) {
                    modelProducer.runTransaction {
                        columnSeries {
                            series(categories.map { it.sales.coerceAtLeast(0.0) })
                            series(categories.map { it.profit.coerceAtLeast(0.0) })
                        }
                    }
                }

                val bottomFormatter = remember(categories) {
                    CartesianValueFormatter { _, x, _ ->
                        val raw = categories.getOrNull(x.roundToInt())?.category.orEmpty()
                        if (raw.length > 8) raw.take(7) + "…" else raw.ifBlank { " " }
                    }
                }
                val startFormatter = remember {
                    CartesianValueFormatter { _, y, _ -> formatCompactInr(y) }
                }

                val salesCol = rememberLineComponent(
                    fill = fill(salesColor),
                    thickness = 14.dp,
                    shape = CorneredShape.rounded(topLeftPercent = 30, topRightPercent = 30)
                )
                val profitCol = rememberLineComponent(
                    fill = fill(profitColor),
                    thickness = 14.dp,
                    shape = CorneredShape.rounded(topLeftPercent = 30, topRightPercent = 30)
                )

                val markerLabel = rememberTextComponent(
                    color = Color.White,
                    textSize = 11.sp,
                    padding = insets(horizontal = 8.dp, vertical = 4.dp),
                    background = rememberShapeComponent(
                        fill = fill(FintechNavy),
                        shape = CorneredShape.rounded(8f)
                    )
                )

                CartesianChartHost(
                    chart = rememberCartesianChart(
                        rememberColumnCartesianLayer(
                            columnProvider = ColumnCartesianLayer.ColumnProvider.series(
                                salesCol,
                                profitCol
                            )
                        ),
                        startAxis = VerticalAxis.rememberStart(
                            label = rememberAxisLabelComponent(color = palette.textSecondary, textSize = 10.sp),
                            guideline = rememberAxisGuidelineComponent(
                                fill = fill(palette.border.copy(alpha = 0.7f))
                            ),
                            valueFormatter = startFormatter
                        ),
                        bottomAxis = HorizontalAxis.rememberBottom(
                            label = rememberAxisLabelComponent(color = palette.textSecondary, textSize = 10.sp),
                            guideline = null,
                            valueFormatter = bottomFormatter
                        ),
                        marker = rememberDefaultCartesianMarker(label = markerLabel)
                    ),
                    modelProducer = modelProducer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                )

                // Exact numeric breakdown pills below chart
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    categories.forEach { metric ->
                        val margin = if (metric.sales > 0.0) (metric.profit / metric.sales) * 100.0 else 0.0
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.cardMuted)
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = metric.category,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${formatCompactInr(metric.sales)}  •  +${formatCompactInr(metric.profit)} (${margin.roundToInt()}%)",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.mintInk
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Vico 2.1.4 Staff Payroll & Deductions Bar Chart (Gross Earned vs Deductions vs Net Payable).
 */
@Composable
fun VicoStaffPayrollChart(
    grossEarned: Double,
    totalDeductions: Double,
    netPayable: Double,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    val hasData = grossEarned > 0.0 || totalDeductions > 0.0
    val labels = remember { listOf("Earned", "Deducted", "Net Due") }

    Surface(
        color = palette.card,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier
            .fillMaxWidth()
            .testTag("vico_staff_payroll_chart")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "CYCLE EARNINGS VS DEDUCTIONS",
                style = CredOverlineStyle,
                color = palette.mintInk
            )

            if (!hasData) {
                Text(
                    text = "Set a monthly salary or log a deduction to see the visual payroll breakdown.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )
            } else {
                val modelProducer = remember { CartesianChartModelProducer() }
                LaunchedEffect(grossEarned, totalDeductions, netPayable) {
                    modelProducer.runTransaction {
                        columnSeries {
                            series(
                                grossEarned.coerceAtLeast(0.0),
                                totalDeductions.coerceAtLeast(0.0),
                                netPayable.coerceAtLeast(0.0)
                            )
                        }
                    }
                }
                val bottomFormatter = remember {
                    CartesianValueFormatter { _, x, _ ->
                        labels.getOrNull(x.roundToInt()) ?: " "
                    }
                }
                val startFormatter = remember {
                    CartesianValueFormatter { _, y, _ -> formatCompactInr(y) }
                }
                val barComponent = rememberLineComponent(
                    fill = fill(palette.mintInk),
                    thickness = 28.dp,
                    shape = CorneredShape.rounded(topLeftPercent = 30, topRightPercent = 30)
                )
                CartesianChartHost(
                    chart = rememberCartesianChart(
                        rememberColumnCartesianLayer(
                            columnProvider = ColumnCartesianLayer.ColumnProvider.series(barComponent)
                        ),
                        startAxis = VerticalAxis.rememberStart(
                            label = rememberAxisLabelComponent(color = palette.textSecondary, textSize = 10.sp),
                            valueFormatter = startFormatter
                        ),
                        bottomAxis = HorizontalAxis.rememberBottom(
                            label = rememberAxisLabelComponent(color = palette.textPrimary, textSize = 11.sp),
                            guideline = null,
                            valueFormatter = bottomFormatter
                        )
                    ),
                    modelProducer = modelProducer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(155.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ChartMiniStatPill(
                        label = "EARNED",
                        value = formatCompactInr(grossEarned),
                        tint = palette.accentBlue,
                        bg = palette.accentBlue.copy(alpha = if (palette.isDark) 0.14f else 0.10f),
                        modifier = Modifier.weight(1f)
                    )
                    ChartMiniStatPill(
                        label = "DEDUCTED",
                        value = formatCompactInr(totalDeductions),
                        tint = LossCrimson,
                        bg = LossCrimson.copy(alpha = if (palette.isDark) 0.14f else 0.10f),
                        modifier = Modifier.weight(1f)
                    )
                    val netColor = if (netPayable >= 0) palette.mintInk else LossCrimson
                    ChartMiniStatPill(
                        label = "NET DUE",
                        value = formatCompactInr(netPayable),
                        tint = netColor,
                        bg = netColor.copy(alpha = if (palette.isDark) 0.14f else 0.10f),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ChartLegendDot(label: String, color: Color, textColor: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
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
            fontWeight = FontWeight.SemiBold,
            color = textColor
        )
    }
}

@Composable
private fun ChartMiniStatPill(
    label: String,
    value: String,
    tint: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = bg,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = CredOverlineStyle,
                color = tint.copy(alpha = 0.85f),
                maxLines = 1
            )
            Text(
                text = value,
                style = CredMonoMediumStyle,
                fontWeight = FontWeight.ExtraBold,
                color = tint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
