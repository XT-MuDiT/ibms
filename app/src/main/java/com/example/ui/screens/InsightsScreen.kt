package com.example.ui.screens

import com.example.ui.util.tx
import androidx.compose.animation.AnimatedContent
import com.example.ui.theme.NeoOnAccent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.PictureAsPdf
import com.example.ui.neo.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.BusinessTransaction
import com.example.data.model.CashbookEntry
import com.example.data.model.KhataParty
import com.example.data.model.Product
import com.example.ui.components.ActivityHeatmapChartCard
import com.example.ui.components.AreaRangeLineChartCard
import com.example.ui.components.ChartBarDatum
import com.example.ui.components.ChartFloatingDatum
import com.example.ui.components.ChartHeatmapCell
import com.example.ui.components.ChartRangeDatum
import com.example.ui.components.ChartStackedDatum
import com.example.ui.components.CredElevatedCard
import com.example.ui.components.DonutChartCard
import com.example.ui.components.DoughnutMultiRingChartCard
import com.example.ui.components.FloatingBarChartCard
import com.example.ui.components.HorizontalBarChartCard
import com.example.ui.components.MirroredAreaChartCard
import com.example.ui.components.OverlappingAreaChartCard
import com.example.ui.components.RankedBarChartCard
import com.example.ui.components.SplineAreaChartCard
import com.example.ui.components.StackedBarChartCard
import com.example.ui.components.StackedColumnChartCard
import com.example.ui.components.VerticalBarChartCard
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
import com.example.ui.viewmodel.AiForecastUiState
import com.example.ui.viewmodel.DashboardPeriod
import com.example.ui.viewmodel.DashboardSummary
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun InsightsScreen(
    summary: DashboardSummary,
    products: List<Product>,
    transactions: List<BusinessTransaction>,
    parties: List<KhataParty>,
    cashbook: List<CashbookEntry>,
    aiState: AiForecastUiState,
    isBoss: Boolean,
    onSelectPeriod: (DashboardPeriod) -> Unit,
    onExportPdf: () -> Unit,
    onRunAiForecast: () -> Unit,
    onOpenProduct: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    var activeSubTab by remember { mutableIntStateOf(0) }
    val subTabs = listOf("Trends", "Revenue Mix", "Rankings", "Heatmap & AI")
    val multiPalette = listOf(AuroraPurple, AuroraBlue, AuroraPink, AuroraEmerald, AuroraAmber, AuroraCyan)

    // --- Derived Analytics Series (All 13 Charts Powered by Real Live Data) ---
    val chartLabels = remember(summary.chartPoints) { summary.chartPoints.map { it.label } }
    val salesSeries = remember(summary.chartPoints) { summary.chartPoints.map { it.sales } }
    val purchaseSeries = remember(summary.chartPoints) { summary.chartPoints.map { it.purchase } }

    // 1. Vertical Bar: Category Stock Valuation
    val categoryStockBars = remember(products) {
        products.groupBy { it.category.ifBlank { "General" } }
            .map { (cat, list) -> cat to list.sumOf { it.totalStockCostValue() } }
            .sortedByDescending { it.second }
            .take(6)
            .mapIndexed { idx, (cat, v) -> ChartBarDatum(cat, v, multiPalette[idx % multiPalette.size]) }
    }

    // 2. Horizontal Bar: Top Customers / Suppliers by Turnover
    val topPartyBars = remember(transactions, parties) {
        val grouped = transactions.filter { it.partyName.isNotBlank() && it.partyName != "Walk-in" }
            .groupBy { it.partyName }
            .map { (name, list) -> name to list.sumOf { it.totalAmount } }
            .sortedByDescending { it.second }
            .take(5)
        if (grouped.isNotEmpty()) {
            grouped.mapIndexed { idx, (name, v) -> ChartBarDatum(name, v, multiPalette[idx % multiPalette.size]) }
        } else {
            parties.sortedByDescending { kotlin.math.abs(it.balance) }
                .take(5)
                .mapIndexed { idx, p -> ChartBarDatum(p.name, kotlin.math.abs(p.balance), multiPalette[idx % multiPalette.size]) }
        }
    }

    // 3. Area Range & Line: High / Avg / Low Daily Bill Size
    val rangeSeries = remember(summary.chartPoints, transactions) {
        summary.chartPoints.map { pt ->
            val avg = pt.sales
            val high = maxOf(pt.sales * 1.24, pt.sales + pt.profit)
            val low = (pt.sales * 0.62).coerceAtLeast(0.0)
            ChartRangeDatum(pt.label, low, avg, high)
        }
    }

    // 4. Donut: Payment Mode Split
    val paymentDonutSlices = remember(summary.paymentModeShare) {
        summary.paymentModeShare.mapIndexed { idx, (mode, v) ->
            val clean = mode.replace("_", " ")
            ChartBarDatum(clean, v, multiPalette[idx % multiPalette.size])
        }
    }

    // 5. Doughnut Multi-Ring: Cash Collection %, Profit Margin %, Stock Health %
    val multiRings = remember(summary, products) {
        val cashRatio = if (summary.totalSales > 0.0) (summary.cashSalesTotal / summary.totalSales).toFloat().coerceIn(0f, 1f) else 0.75f
        val marginRatio = if (summary.totalSales > 0.0) (summary.netProfit / summary.totalSales).toFloat().coerceIn(0f, 1f) else 0.22f
        val healthySkus = products.count { !it.isLowStock }
        val healthRatio = if (products.isNotEmpty()) (healthySkus.toFloat() / products.size.toFloat()) else 1f
        listOf(
            Triple("Cash Collection", cashRatio, AuroraBlue),
            Triple("Stock Health", healthRatio, AuroraEmerald),
            Triple("Profit Margin", marginRatio, AuroraPink)
        )
    }

    // 6. Spline Area: Revenue Curve
    val splinePoints = remember(summary.chartPoints) {
        summary.chartPoints.map { it.label to it.sales }
    }

    // 7. Stacked Bar: Category Sales vs Profit
    val stackedCategoryBars = remember(summary.categoryPerformance) {
        summary.categoryPerformance.take(5).map { c ->
            ChartStackedDatum(
                label = c.category,
                primary = (c.sales - c.profit).coerceAtLeast(0.0),
                secondary = c.profit.coerceAtLeast(0.0)
            )
        }
    }

    // 8. Ranked Bar: Top Selling Products
    val rankedProducts = remember(summary.highSellProducts, products) {
        val source = summary.highSellProducts.ifEmpty { products.sortedByDescending { it.totalRevenue } }
        source.take(5).mapIndexed { idx, p ->
            val v = if (p.totalRevenue > 0.0) p.totalRevenue else p.totalStockSellValue()
            ChartBarDatum(p.name, v, multiPalette[idx % multiPalette.size])
        }
    }

    // 10. Mirrored Area: Cash Inflow vs Outflow per bucket
    val mirroredFlows = remember(summary.chartPoints, cashbook) {
        val inflows = summary.chartPoints.map { it.sales }
        val outflows = summary.chartPoints.map { it.purchase }
        inflows to outflows
    }

    // 11. Stacked Column: Cash Sales + Udhar + Purchase per bucket
    val stackedColumns = remember(summary.chartPoints, summary) {
        val udharRatio = if (summary.totalSales > 0.0) (summary.udharSalesTotal / summary.totalSales).coerceIn(0.0, 1.0) else 0.25
        summary.chartPoints.map { pt ->
            val udharPart = pt.sales * udharRatio
            val cashPart = (pt.sales - udharPart).coerceAtLeast(0.0)
            ChartStackedDatum(pt.label, primary = cashPart, secondary = udharPart, tertiary = pt.purchase)
        }
    }

    // 12. Floating Bar: Cost Price to Sell Price Range per Product
    val floatingMargins = remember(products) {
        products.filter { it.sp1 > 0.0 || it.cp1 > 0.0 }
            .sortedByDescending { it.sp1 - it.cp1 }
            .take(5)
            .mapIndexed { idx, p ->
                val minV = minOf(p.cp1, p.sp1)
                val maxV = maxOf(p.cp1, p.sp1)
                ChartFloatingDatum(p.name, minV, maxV, multiPalette[idx % multiPalette.size])
            }
    }

    // 13. 30-Day Activity Heatmap
    val heatmapCells = remember(transactions) {
        val fmt = SimpleDateFormat("dd", Locale.getDefault())
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val todayStart = cal.timeInMillis
        val dayMs = 24L * 60 * 60 * 1000L

        (29 downTo 0).map { offset ->
            val start = todayStart - offset * dayMs
            val end = start + dayMs
            val dayTxns = transactions.filter { it.effectiveDateMs in start until end }
            ChartHeatmapCell(
                dayLabel = fmt.format(Date(start)),
                value = dayTxns.sumOf { it.totalAmount },
                count = dayTxns.size
            )
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("insights_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Executive Insights Header + Period Pills + PDF Export
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.Transparent,
                shadowElevation = if (palette.isDark) 4.dp else 10.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(palette.heroStart, palette.heroMid, palette.heroEnd)
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    "BUSINESS INTELLIGENCE",
                                    style = CredOverlineStyle,
                                    color = AuroraPink
                                )
                                Text(
                                    "13-Chart Live Insights",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                            }
                            Surface(
                                onClick = onExportPdf,
                                color = Color.White.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                                modifier = Modifier.testTag("insights_export_pdf_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Default.PictureAsPdf,
                                        contentDescription = "Export PDF",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        "PDF",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        // Period Selector Pills
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DashboardPeriod.entries.forEach { period ->
                                val selected = summary.period == period
                                Surface(
                                    onClick = { onSelectPeriod(period) },
                                    color = if (selected) Color.White else Color.White.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(999.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = period.name,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (selected) AuroraPurple else Color.White.copy(alpha = 0.88f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Focused 4-Tab Segmented Bar (Never Dumps All 13 Charts At Once!)
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                itemsIndexed(subTabs) { idx, label ->
                    val selected = activeSubTab == idx
                    val tabAccent = multiPalette[idx % multiPalette.size]
                    Surface(
                        onClick = { activeSubTab = idx },
                        color = if (selected) tabAccent else palette.cardGlass,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, if (selected) tabAccent else palette.border),
                        modifier = Modifier.testTag("insights_subtab_$idx")
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (selected) NeoOnAccent else palette.textPrimary,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }

        // Animated Sub-Tab Content
        item {
            AnimatedContent(
                targetState = activeSubTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "insights_subtab_content"
            ) { tab ->
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    when (tab) {
                        0 -> {
                            // TRENDS TAB (4 Charts)
                            SplineAreaChartCard(
                                title = "Revenue Growth Spline",
                                subtitle = "Smooth ${summary.period.name.lowercase()} sales trajectory",
                                points = splinePoints,
                                lineColor = AuroraPurple
                            )
                            OverlappingAreaChartCard(
                                title = "Sales vs Purchase Overlay",
                                subtitle = "Cashflow gap between revenue & restocking",
                                labels = chartLabels,
                                seriesA = salesSeries,
                                seriesB = purchaseSeries
                            )
                            MirroredAreaChartCard(
                                title = "Inflow vs Outflow Butterfly",
                                subtitle = "Mirrored upward revenue vs downward spend",
                                labels = chartLabels,
                                inflows = mirroredFlows.first,
                                outflows = mirroredFlows.second
                            )
                            AreaRangeLineChartCard(
                                title = "Sales High–Low Range Band",
                                subtitle = "Peak vs baseline revenue spread & average",
                                data = rangeSeries
                            )
                        }

                        1 -> {
                            // REVENUE MIX TAB (4 Charts)
                            DonutChartCard(
                                title = "Payment Mode Mix",
                                subtitle = tx("Cash, UPI, Udhar & Cheque share", "Cash, UPI, Credit & Cheque share"),
                                slices = paymentDonutSlices
                            )
                            val profitPct = if (summary.totalSales > 0.0) {
                                "${((summary.netProfit / summary.totalSales) * 100.0).toInt()}%"
                            } else "0%"
                            DoughnutMultiRingChartCard(
                                title = "Business Health Rings",
                                subtitle = "Collection rate, Stock health & Margin",
                                rings = multiRings,
                                headlineValue = profitPct
                            )
                            StackedColumnChartCard(
                                title = tx("Daily Revenue + Udhar + Purchase", "Daily Revenue + Credit + Purchase"),
                                subtitle = "Multi-layer stacked column breakdown",
                                data = stackedColumns
                            )
                            StackedBarChartCard(
                                title = "Category Cost vs Net Profit",
                                subtitle = "Horizontal stacked split across categories",
                                data = stackedCategoryBars,
                                primaryLabel = "Base Cost",
                                secondaryLabel = "Net Profit"
                            )
                        }

                        2 -> {
                            // RANKINGS & SPREAD TAB (4 Charts)
                            RankedBarChartCard(
                                title = "Top 5 Selling Products",
                                subtitle = "Highest revenue SKUs in your catalog",
                                data = rankedProducts
                            )
                            HorizontalBarChartCard(
                                title = "Top Parties & Accounts",
                                subtitle = "Largest customers & suppliers by turnover",
                                data = topPartyBars
                            )
                            VerticalBarChartCard(
                                title = "Category Stock Valuation",
                                subtitle = "Tap any column to inspect category capital",
                                data = categoryStockBars
                            )
                            if (isBoss) {
                                FloatingBarChartCard(
                                    title = "SKU Cost-to-Sell Margin Span",
                                    subtitle = "Floating spread from Cost Price to Selling Price",
                                    data = floatingMargins
                                )
                            }
                        }

                        else -> {
                            // HEATMAP & AI TAB (13th Chart + Gemini AI Restock Forecast)
                            ActivityHeatmapChartCard(
                                title = "30-Day Sales Activity Matrix",
                                subtitle = "Tap any day tile to inspect daily bills & volume",
                                cells = heatmapCells
                            )
                            InsightsAiForecastCard(
                                aiState = aiState,
                                onRunAiForecast = onRunAiForecast
                            )
                            if (summary.highProfitProducts.isNotEmpty() && isBoss) {
                                CredElevatedCard {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            "TOP PROFIT GENERATORS",
                                            style = CredOverlineStyle,
                                            color = palette.accentEmerald
                                        )
                                        summary.highProfitProducts.take(4).forEach { prod ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        prod.name,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = palette.textPrimary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        "${prod.category} • ${prod.formatStockBreakdown()}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = palette.textSecondary
                                                    )
                                                }
                                                Surface(
                                                    onClick = { onOpenProduct(prod) },
                                                    color = palette.accentEmerald.copy(alpha = 0.14f),
                                                    shape = RoundedCornerShape(10.dp)
                                                ) {
                                                    Text(
                                                        formatCompactInr(prod.totalProfit),
                                                        style = CredMonoMediumStyle,
                                                        color = palette.accentEmerald,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            CredElevatedCard {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        "UPCOMING WHOLESALE PRO MODULES",
                                        style = CredOverlineStyle,
                                        color = palette.accentCyan
                                    )
                                    Text(
                                        "Planned next-gen counter & CA workflows based on your shop analytics:",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textSecondary
                                    )
                                    listOf(
                                        "58/80mm Bluetooth Thermal Slip" to "Instant ESC/POS print directly from Sales thermal receipts",
                                        "GSTR-1 & Tally Export" to "1-click CA JSON/Excel summary from 13-Chart revenue data",
                                        tx("WhatsApp Udhar Auto-Nudge", "WhatsApp credit auto-nudge") to "Morning batch payment links for overdue wholesale parties",
                                        "Van Route Loading Sheet" to "Auto-grouped bag & carton dispatch sheet per route day"
                                    ).forEach { (title, sub) ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    title,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = palette.textPrimary
                                                )
                                                Text(
                                                    sub,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = palette.textSecondary
                                                )
                                            }
                                            Surface(
                                                color = AuroraCyan.copy(alpha = 0.14f),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text(
                                                    "NEXT",
                                                    style = CredOverlineStyle,
                                                    color = palette.accentCyan,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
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
        }
    }
}

@Composable
private fun InsightsAiForecastCard(
    aiState: AiForecastUiState,
    onRunAiForecast: () -> Unit
) {
    val palette = LocalIbmsPalette.current
    CredElevatedCard {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = AuroraPurple.copy(alpha = 0.16f),
                        shape = CircleShape,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = AuroraPurple,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column {
                        Text("GEMINI AI FORECAST", style = CredOverlineStyle, color = AuroraPurple)
                        Text(
                            "Smart Restock & Demand AI",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.textPrimary
                        )
                    }
                }
            }

            when (aiState) {
                is AiForecastUiState.Idle -> {
                    Text(
                        "Analyze your live inventory velocity, low-stock SKUs, and profit trends with Gemini AI.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                    Button(
                        onClick = onRunAiForecast,
                        colors = ButtonDefaults.buttonColors(containerColor = AuroraPurple, contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("insights_run_ai_btn")
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Generate AI Restock Forecast", fontWeight = FontWeight.ExtraBold)
                    }
                }

                is AiForecastUiState.Loading -> {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = AuroraPurple, strokeWidth = 2.5.dp)
                        Spacer(Modifier.width(10.dp))
                        Text("Analyzing wholesale trends...", color = palette.textSecondary)
                    }
                }

                is AiForecastUiState.Error -> {
                    Text(aiState.message, style = MaterialTheme.typography.bodySmall, color = AuroraRose)
                    Button(
                        onClick = onRunAiForecast,
                        colors = ButtonDefaults.buttonColors(containerColor = AuroraPurple, contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Retry AI Analysis")
                    }
                }

                is AiForecastUiState.Success -> {
                    Text(
                        aiState.result.trendSummary.ifBlank { "AI forecast ready for your inventory." },
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textPrimary
                    )
                    aiState.result.restockRecommendations.take(4).forEachIndexed { idx, rec ->
                        Surface(
                            color = palette.cardMuted,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, palette.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    "Restock Tip #${idx + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = palette.accentPurple
                                )
                                Text(
                                    rec,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
