package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BusinessTransaction
import com.example.data.model.CashbookEntry
import com.example.data.model.KhataParty
import com.example.data.model.Product
import com.example.ui.neo.Button
import com.example.ui.neo.NeoAreaChart
import com.example.ui.neo.NeoBarChart
import com.example.ui.neo.NeoCard
import com.example.ui.neo.NeoDonut
import com.example.ui.neo.NeoEmptyState
import com.example.ui.neo.NeoHeroCard
import com.example.ui.neo.NeoHeatGrid
import com.example.ui.neo.NeoIconTile
import com.example.ui.neo.NeoLegend
import com.example.ui.neo.NeoMultiBars
import com.example.ui.neo.NeoOverline
import com.example.ui.neo.NeoPill
import com.example.ui.neo.NeoPoint
import com.example.ui.neo.NeoRankRow
import com.example.ui.neo.NeoRing
import com.example.ui.neo.NeoSectionHeader
import com.example.ui.neo.NeoSegmentBar
import com.example.ui.neo.NeoSegmented
import com.example.ui.neo.NeoSlice
import com.example.ui.neo.NeoSparkline
import com.example.ui.neo.neoPressable
import com.example.ui.neo.neoRise
import com.example.ui.nova.rememberCountUp
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.NeoAmountHuge
import com.example.ui.theme.NeoCoral
import com.example.ui.theme.NeoMint
import com.example.ui.theme.NeoSky
import com.example.ui.theme.NeoSun
import com.example.ui.theme.NeoViolet
import com.example.ui.util.formatCompactInr
import com.example.ui.util.formatInr
import com.example.ui.viewmodel.AiForecastUiState
import com.example.ui.viewmodel.DashboardPeriod
import com.example.ui.viewmodel.DashboardSummary
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.graphics.Color

private const val DAY_MS = 24L * 60L * 60L * 1000L

private data class AgingResult(
    val fresh: Double,
    val mid: Double,
    val old: Double,
    val billCount: Int,
    val oldestParties: List<Pair<String, Double>>
)

private fun buildAging(transactions: List<BusinessTransaction>, nowMs: Long): AgingResult {
    var fresh = 0.0
    var mid = 0.0
    var old = 0.0
    var count = 0
    val oldByParty = HashMap<String, Double>()
    transactions.filter { it.isSale && it.isPending() }.forEach { t ->
        val age = ((nowMs - t.effectiveDateMs) / DAY_MS).coerceAtLeast(0L)
        val amount = t.udharAmount
        count++
        when {
            age <= 30L -> fresh += amount
            age <= 60L -> mid += amount
            else -> {
                old += amount
                val key = t.partyName.ifBlank { "Walk-in" }
                oldByParty[key] = (oldByParty[key] ?: 0.0) + amount
            }
        }
    }
    return AgingResult(fresh, mid, old, count, oldByParty.entries.sortedByDescending { it.value }.take(3).map { it.key to it.value })
}

private fun bestWeekday(transactions: List<BusinessTransaction>): Pair<String, Double>? {
    val sales = transactions.filter { it.isSale }
    if (sales.isEmpty()) return null
    val totals = DoubleArray(8)
    val cal = Calendar.getInstance()
    sales.forEach {
        cal.timeInMillis = it.effectiveDateMs
        totals[cal.get(Calendar.DAY_OF_WEEK)] += it.totalAmount
    }
    var best = 1
    for (d in 1..7) if (totals[d] > totals[best]) best = d
    if (totals[best] <= 0.0) return null
    val names = arrayOf("", "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
    return names[best] to totals[best]
}

@Composable
fun NeoInsightsScreen(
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
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null
) {
    val palette = LocalIbmsPalette.current
    var tab by remember { mutableIntStateOf(0) }
    val nowMs = remember { System.currentTimeMillis() }
    val series = remember { listOf(NeoSun, NeoMint, NeoViolet, NeoSky, NeoCoral, Color(0xFFFF7AB6)) }

    val points = summary.chartPoints
    val salesPoints = remember(points) { points.map { NeoPoint(it.label, it.sales.toFloat()) } }
    val profitValues = remember(points) { points.map { it.profit.toFloat() } }
    val margin = if (summary.totalSales > 0.0) (summary.netProfit / summary.totalSales).toFloat() else 0f
    val cashRatio = if (summary.totalSales > 0.0) (summary.cashSalesTotal / summary.totalSales).toFloat().coerceIn(0f, 1f) else 0f
    val stockHealth = if (products.isNotEmpty()) products.count { !it.isLowStock }.toFloat() / products.size else 1f
    val aging = remember(transactions) { buildAging(transactions, nowMs) }
    val bestDay = remember(transactions) { bestWeekday(transactions) }
    val periodIndex = DashboardPeriod.entries.indexOf(summary.period).coerceAtLeast(0)

    val heatValues = remember(transactions) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        val todayStart = cal.timeInMillis
        (29 downTo 0).map { back ->
            val start = todayStart - back * DAY_MS
            transactions.filter { it.isSale && it.effectiveDateMs in start until (start + DAY_MS) }
                .sumOf { it.totalAmount }.toFloat()
        }
    }
    var heatPick by remember { mutableIntStateOf(-1) }

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("insights_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // ---- Header
        item {
            Row(Modifier.fillMaxWidth().neoRise(0), verticalAlignment = Alignment.CenterVertically) {
                if (onBack != null) {
                    androidx.compose.foundation.layout.Box(
                        Modifier
                            .padding(end = 12.dp)
                            .size(42.dp)
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .background(palette.cardMuted)
                            .neoPressable(scaleTo = 0.92f, onClick = onBack)
                            .testTag("insights_back"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            androidx.compose.material.icons.Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = palette.textPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column(Modifier.weight(1f)) {
                    NeoOverline("Hisaab ek nazar mein", color = palette.accentPurple)
                    Text("Insights", style = MaterialTheme.typography.headlineLarge, color = palette.textPrimary)
                }
                Row(
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .background(palette.cardMuted)
                        .neoPressable(scaleTo = 0.94f, onClick = onExportPdf)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("insights_export_pdf_btn"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        painterResource(R.drawable.ic_nova_file), contentDescription = "Export PDF",
                        tint = palette.textPrimary, modifier = Modifier.size(16.dp)
                    )
                    Text("PDF", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                }
            }
        }
        item {
            NeoSegmented(
                options = listOf("Daily", "Weekly", "Monthly"),
                selectedIndex = periodIndex,
                onSelect = { onSelectPeriod(DashboardPeriod.entries[it]) },
                modifier = Modifier.neoRise(1)
            )
        }

        // ---- Hero: profit
        item {
            val shown = rememberCountUp(summary.netProfit)
            NeoHeroCard(Modifier.fillMaxWidth().neoRise(2)) {
                Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        NeoOverline("Net munafa", color = NeoSun, modifier = Modifier.weight(1f))
                        NeoPill(
                            text = if (margin >= 0) "${(margin * 100).toInt()}% margin" else "Ghata",
                            color = if (margin >= 0) NeoMint else NeoCoral
                        )
                    }
                    Text(
                        text = formatInr(shown),
                        style = NeoAmountHuge,
                        color = if (summary.netProfit >= 0) Color.White else NeoCoral,
                        maxLines = 1
                    )
                    if (profitValues.size > 1) {
                        NeoSparkline(profitValues, NeoSun, Modifier.fillMaxWidth().height(54.dp))
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        HeroFigure("Bikri", formatCompactInr(summary.totalSales), NeoMint, Modifier.weight(1f))
                        HeroFigure("Kharid", formatCompactInr(summary.totalPurchase), NeoViolet, Modifier.weight(1f))
                        HeroFigure("Aaj ke bill", summary.todayBillsCount.toString(), NeoSky, Modifier.weight(1f))
                    }
                }
            }
        }

        // ---- Health rings
        item {
            NeoCard(Modifier.fillMaxWidth().neoRise(3)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    NeoSectionHeader("Dukaan ki sehat", subtitle = "Teen cheezein jo sabse zyada matter karti hain")
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        RingStat("Cash mila", cashRatio, NeoMint)
                        RingStat("Stock theek", stockHealth, NeoSky)
                        RingStat("Margin", margin.coerceIn(0f, 1f), NeoViolet)
                    }
                }
            }
        }

        // ---- Receivable aging (new)
        item {
            NeoCard(Modifier.fillMaxWidth().neoRise(4)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    NeoSectionHeader("Lena hai ki umar", subtitle = "${aging.billCount} bill ka paisa abhi baaki hai")
                    val total = (aging.fresh + aging.mid + aging.old).toFloat()
                    if (total <= 0f) {
                        Text("Koi udhar baaki nahi. Bahut badhiya!", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                    } else {
                        NeoSegmentBar(listOf(aging.fresh.toFloat() to NeoMint, aging.mid.toFloat() to NeoSun, aging.old.toFloat() to NeoCoral))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AgingCell("0-30 din", aging.fresh, NeoMint, Modifier.weight(1f))
                            AgingCell("31-60 din", aging.mid, NeoSun, Modifier.weight(1f))
                            AgingCell("60+ din", aging.old, NeoCoral, Modifier.weight(1f))
                        }
                        if (aging.oldestParties.isNotEmpty()) {
                            NeoOverline("Sabse purana baaki")
                            aging.oldestParties.forEach { (name, amount) ->
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Text(name, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary, modifier = Modifier.weight(1f), maxLines = 1)
                                    Text(formatCompactInr(amount), style = MaterialTheme.typography.titleSmall, color = NeoCoral)
                                }
                            }
                        }
                    }
                }
            }
        }

        // ---- Smart tips (new)
        item {
            val tips = buildTips(summary, aging, bestDay, products)
            if (tips.isNotEmpty()) {
                NeoCard(Modifier.fillMaxWidth().neoRise(5)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        NeoSectionHeader("Aaj ke sujhav")
                        tips.forEach { (icon, tint, text) ->
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                NeoIconTile(icon, tint, size = 38.dp)
                                Text(text, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // ---- Tabs
        item {
            NeoSegmented(
                options = listOf("Trend", "Mix", "Ranking", "AI"),
                selectedIndex = tab,
                onSelect = { tab = it }
            )
        }

        when (tab) {
            0 -> {
                item {
                    ChartCard("Bikri ka graph", "Sabse unchi bikri ek nazar mein") {
                        if (salesPoints.size >= 2) {
                            NeoAreaChart(salesPoints, NeoSun, valueFormat = { formatCompactInr(it.toDouble()) })
                        } else NoData()
                    }
                }
                item {
                    ChartCard("Bikri aur kharid", "Dono ek saath, gap dikh jaata hai") {
                        if (points.isNotEmpty()) {
                            NeoMultiBars(
                                labels = points.map { it.label },
                                series = listOf(points.map { it.sales.toFloat() }, points.map { it.purchase.toFloat() }),
                                colors = listOf(NeoMint, NeoViolet)
                            )
                            NeoLegend(listOf("Bikri" to NeoMint, "Kharid" to NeoViolet))
                        } else NoData()
                    }
                }
                item {
                    ChartCard("Cash, udhar aur kharid", "Har din ka paisa teen hisson mein") {
                        if (points.isNotEmpty()) {
                            val udharShare = if (summary.totalSales > 0.0) (summary.udharSalesTotal / summary.totalSales).coerceIn(0.0, 1.0) else 0.0
                            NeoMultiBars(
                                labels = points.map { it.label },
                                series = listOf(
                                    points.map { (it.sales * (1.0 - udharShare)).toFloat() },
                                    points.map { (it.sales * udharShare).toFloat() },
                                    points.map { it.purchase.toFloat() }
                                ),
                                colors = listOf(NeoMint, NeoCoral, NeoViolet),
                                stacked = true
                            )
                            NeoLegend(listOf("Cash" to NeoMint, "Udhar" to NeoCoral, "Kharid" to NeoViolet))
                        } else NoData()
                    }
                }
                item {
                    ChartCard("Pichhle 30 din", heatPick.let { if (it in heatValues.indices) heatLabel(it, heatValues[it], transactions) else "Kisi din par tap karo" }) {
                        NeoHeatGrid(heatValues, NeoSun, columns = 10, selectedIndex = heatPick, onSelect = { heatPick = it })
                    }
                }
            }
            1 -> {
                item {
                    ChartCard("Payment kaise aaya", "Cash, UPI, udhar aur cheque ka hissa") {
                        val slices = summary.paymentModeShare.filter { it.second > 0.0 }.mapIndexed { i, (mode, v) ->
                            NeoSlice(mode.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() }, v.toFloat(), series[i % series.size])
                        }
                        if (slices.isNotEmpty()) {
                            DonutWithLegend(slices, formatCompactInr(slices.sumOf { it.value.toDouble() }), "TOTAL")
                        } else NoData()
                    }
                }
                item {
                    ChartCard("Category ke hisaab se bikri", "Kaunsa maal sabse zyada bika") {
                        val slices = summary.categorySalesShare.filter { it.second > 0.0 }.take(6).mapIndexed { i, (cat, v) ->
                            NeoSlice(cat, v.toFloat(), series[i % series.size])
                        }
                        if (slices.isNotEmpty()) {
                            DonutWithLegend(slices, slices.size.toString(), "CATEGORY")
                        } else NoData()
                    }
                }
                item {
                    ChartCard("Category: laagat aur munafa", "Bikri ka kitna hissa munafa hai") {
                        if (summary.categoryPerformance.isEmpty()) NoData() else {
                            summary.categoryPerformance.take(6).forEach { c ->
                                val profit = c.profit.coerceAtLeast(0.0)
                                val cost = (c.sales - profit).coerceAtLeast(0.0)
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(Modifier.fillMaxWidth()) {
                                        Text(c.category, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary, modifier = Modifier.weight(1f), maxLines = 1)
                                        Text(formatCompactInr(c.sales), style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                                    }
                                    NeoSegmentBar(listOf(cost.toFloat() to NeoViolet, profit.toFloat() to NeoMint), Modifier.fillMaxWidth().height(10.dp))
                                }
                            }
                            NeoLegend(listOf("Laagat" to NeoViolet, "Munafa" to NeoMint))
                        }
                    }
                }
                item {
                    ChartCard("Stock ki keemat", "Category ke hisaab se paisa kahan phansa hai") {
                        val bars = products.groupBy { it.category.ifBlank { "General" } }
                            .map { (cat, list) -> NeoPoint(cat.take(8), list.sumOf { it.totalStockCostValue() }.toFloat()) }
                            .sortedByDescending { it.value }.take(6)
                        if (bars.isNotEmpty()) {
                            NeoBarChart(bars, NeoSky, valueFormat = { formatCompactInr(it.toDouble()) })
                        } else NoData()
                    }
                }
            }
            2 -> {
                item {
                    ChartCard("Sabse zyada bikne wale", "Top 5 maal, tap karke detail kholo") {
                        val source = summary.highSellProducts.ifEmpty { products.sortedByDescending { it.totalRevenue } }.take(5)
                        val maxV = source.maxOfOrNull { it.totalRevenue }?.takeIf { it > 0.0 } ?: 1.0
                        if (source.isEmpty()) NoData() else source.forEachIndexed { i, p ->
                            NeoRankRow(i + 1, p.name, formatCompactInr(p.totalRevenue), (p.totalRevenue / maxV).toFloat(), series[i % series.size], onClick = { onOpenProduct(p) })
                        }
                    }
                }
                item {
                    ChartCard("Sabse bade parties", "Kitne ka lena-dena hua") {
                        val grouped = transactions.filter { it.partyName.isNotBlank() && it.partyName != "Walk-in" }
                            .groupBy { it.partyName }
                            .map { (n, l) -> n to l.sumOf { it.totalAmount } }
                            .sortedByDescending { it.second }.take(5)
                        val rows = if (grouped.isNotEmpty()) grouped else parties.sortedByDescending { kotlin.math.abs(it.balance) }.take(5).map { it.name to kotlin.math.abs(it.balance) }
                        val maxV = rows.maxOfOrNull { it.second }?.takeIf { it > 0.0 } ?: 1.0
                        if (rows.isEmpty()) NoData() else rows.forEachIndexed { i, (n, v) ->
                            NeoRankRow(i + 1, n, formatCompactInr(v), (v / maxV).toFloat(), series[(i + 2) % series.size])
                        }
                    }
                }
                if (isBoss && summary.highProfitProducts.isNotEmpty()) {
                    item {
                        ChartCard("Munafa banane wale maal", "Sabse zyada kamaayi yahan se") {
                            val top = summary.highProfitProducts.take(5)
                            val maxV = top.maxOfOrNull { it.totalProfit }?.takeIf { it > 0.0 } ?: 1.0
                            top.forEachIndexed { i, p ->
                                NeoRankRow(i + 1, p.name, formatCompactInr(p.totalProfit), (p.totalProfit / maxV).toFloat(), NeoMint, onClick = { onOpenProduct(p) })
                            }
                        }
                    }
                }
                if (summary.lowSellProducts.isNotEmpty()) {
                    item {
                        ChartCard("Dheere bikne wale", "Inka stock jam raha hai, offer socho") {
                            summary.lowSellProducts.take(5).forEachIndexed { i, p ->
                                Row(
                                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).neoPressable(scaleTo = 0.985f) { onOpenProduct(p) }.padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(p.name, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary, maxLines = 1)
                                        Text(p.formatStockBreakdown(), style = MaterialTheme.typography.bodySmall, color = palette.textSecondary, maxLines = 1)
                                    }
                                    NeoPill(formatCompactInr(p.totalStockCostValue()), NeoCoral)
                                }
                            }
                        }
                    }
                }
                item {
                    ChartCard("Margin ke champion", "Kharid aur bech ke bheech sabse bada fark") {
                        val rows = products.filter { it.sp1 > 0.0 && it.cp1 > 0.0 }
                            .map { it to ((it.sp1 - it.cp1) / it.cp1) }
                            .sortedByDescending { it.second }.take(5)
                        val maxV = rows.maxOfOrNull { it.second }?.takeIf { it > 0.0 } ?: 1.0
                        if (rows.isEmpty()) NoData() else rows.forEachIndexed { i, (p, m) ->
                            NeoRankRow(i + 1, p.name, "${(m * 100).toInt()}%", (m / maxV).toFloat(), NeoSun, onClick = { onOpenProduct(p) })
                        }
                    }
                }
            }
            else -> {
                item { NeoAiCard(aiState, onRunAiForecast) }
            }
        }
    }
}

private fun heatLabel(index: Int, value: Float, transactions: List<BusinessTransaction>): String {
    val cal = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }
    val start = cal.timeInMillis - (29 - index) * DAY_MS
    val bills = transactions.count { it.isSale && it.effectiveDateMs in start until (start + DAY_MS) }
    val date = SimpleDateFormat("EEE, dd MMM", Locale.getDefault()).format(Date(start))
    return "$date  \u2022  ${formatCompactInr(value.toDouble())}  \u2022  $bills bill"
}

private fun buildTips(
    summary: DashboardSummary,
    aging: AgingResult,
    bestDay: Pair<String, Double>?,
    products: List<Product>
): List<Triple<Int, Color, String>> {
    val tips = ArrayList<Triple<Int, Color, String>>()
    if (aging.old > 0.5) {
        tips.add(Triple(R.drawable.ic_nova_bell, NeoCoral, "${formatCompactInr(aging.old)} ka udhar 60 din se purana hai. Aaj reminder bhejo."))
    }
    val low = products.count { it.isLowStock }
    if (low > 0) {
        tips.add(Triple(R.drawable.ic_nova_box, NeoSun, "$low item ka stock kam hai. Order list banane ka time."))
    }
    if (bestDay != null) {
        tips.add(Triple(R.drawable.ic_nova_trend, NeoMint, "${bestDay.first} aapka sabse accha din hai (${formatCompactInr(bestDay.second)}). Us din stock bharke rakho."))
    }
    if (summary.totalSales > 0.0) {
        val udharShare = (summary.udharSalesTotal / summary.totalSales * 100).toInt()
        if (udharShare >= 35) {
            tips.add(Triple(R.drawable.ic_nova_wallet, NeoViolet, "Bikri ka $udharShare% udhar mein gaya. Cash discount dekar cash badhao."))
        }
    }
    return tips.take(4)
}

@Composable
private fun HeroFigure(label: String, value: String, tint: Color, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        NeoOverline(label, color = Color.White.copy(alpha = 0.6f))
        Text(value, style = MaterialTheme.typography.titleLarge, color = tint, maxLines = 1)
    }
}

@Composable
private fun RingStat(label: String, value: Float, color: Color) {
    val palette = LocalIbmsPalette.current
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        NeoRing(progress = value, color = color, size = 84.dp, thickness = 9.dp) {
            Text("${(value * 100).toInt()}%", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
        }
        Text(label, style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
    }
}

@Composable
private fun AgingCell(label: String, amount: Double, color: Color, modifier: Modifier = Modifier) {
    val palette = LocalIbmsPalette.current
    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(Modifier.size(8.dp).clip(RoundedCornerShape(50)).background(color))
            Text(label, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary, maxLines = 1)
        }
        Text(formatCompactInr(amount), style = MaterialTheme.typography.titleMedium, color = palette.textPrimary, maxLines = 1)
    }
}

@Composable
private fun ChartCard(title: String, subtitle: String, content: @Composable () -> Unit) {
    NeoCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            NeoSectionHeader(title, subtitle = subtitle)
            content()
        }
    }
}

@Composable
private fun NoData() {
    val palette = LocalIbmsPalette.current
    Text("Abhi data nahi hai. Bill banate hi yahan graph dikhega.", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
}

@Composable
private fun DonutWithLegend(slices: List<NeoSlice>, centerTop: String, centerBottom: String) {
    val palette = LocalIbmsPalette.current
    val total = slices.sumOf { it.value.toDouble() }.takeIf { it > 0.0 } ?: 1.0
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        NeoDonut(slices, diameter = 132.dp, thickness = 16.dp, centerTop = centerTop, centerBottom = centerBottom)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            slices.forEach { s ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.size(10.dp).clip(RoundedCornerShape(50)).background(s.color))
                    Text(s.label, style = MaterialTheme.typography.bodySmall, color = palette.textPrimary, modifier = Modifier.weight(1f), maxLines = 1)
                    Text("${(s.value / total * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
                }
            }
        }
    }
}

@Composable
private fun NeoAiCard(aiState: AiForecastUiState, onRun: () -> Unit) {
    val palette = LocalIbmsPalette.current
    NeoCard(Modifier.fillMaxWidth(), glow = NeoViolet) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                NeoIconTile(R.drawable.ic_nova_spark, NeoViolet, size = 46.dp)
                Column {
                    NeoOverline("Gemini AI", color = NeoViolet)
                    Text("Smart restock aur demand", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                }
            }
            when (aiState) {
                is AiForecastUiState.Idle -> {
                    Text(
                        "Aapke stock, bikri aur munafa ko dekhkar AI batayega kya mangwana chahiye aur agle hafte kitni bikri hogi.",
                        style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary
                    )
                    Button(onClick = onRun, modifier = Modifier.fillMaxWidth().testTag("insights_run_ai_btn")) { Text("AI forecast banao") }
                }
                is AiForecastUiState.Loading -> {
                    Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = NeoViolet, strokeWidth = 2.5.dp)
                        Spacer(Modifier.width(12.dp))
                        Text("Trends samajh raha hoon...", color = palette.textSecondary)
                    }
                }
                is AiForecastUiState.Error -> {
                    Text(aiState.message, style = MaterialTheme.typography.bodyMedium, color = NeoCoral)
                    Button(onClick = onRun, modifier = Modifier.fillMaxWidth()) { Text("Dobara try karo") }
                }
                is AiForecastUiState.Success -> {
                    val r = aiState.result
                    Text(r.trendSummary.ifBlank { "AI forecast taiyaar hai." }, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ForecastFigure("7 din bikri", r.projected7DaySales, NeoMint, Modifier.weight(1f))
                        ForecastFigure("7 din munafa", r.projected7DayProfit, NeoSun, Modifier.weight(1f))
                        ForecastFigure("30 din bikri", r.projected30DaySales, NeoSky, Modifier.weight(1f))
                    }
                    if (r.forecastPoints.size >= 2) {
                        NeoBarChart(r.forecastPoints.map { NeoPoint(it.label, it.sales.toFloat()) }, NeoViolet, valueFormat = { formatCompactInr(it.toDouble()) })
                    }
                    if (r.restockRecommendations.isNotEmpty()) {
                        NeoOverline("Kya mangwana hai")
                        r.restockRecommendations.take(4).forEachIndexed { i, rec ->
                            TipRow(i + 1, rec, NeoSun)
                        }
                    }
                    if (r.profitTips.isNotEmpty()) {
                        NeoOverline("Munafa badhane ke tareeke")
                        r.profitTips.take(3).forEachIndexed { i, tip ->
                            TipRow(i + 1, tip, NeoMint)
                        }
                    }
                    Button(onClick = onRun, modifier = Modifier.fillMaxWidth()) { Text("Dobara banao") }
                }
            }
        }
    }
}

@Composable
private fun ForecastFigure(label: String, value: Double, color: Color, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        NeoOverline(label)
        Text(formatCompactInr(value), style = MaterialTheme.typography.titleLarge, color = color, maxLines = 1)
    }
}

@Composable
private fun TipRow(n: Int, text: String, color: Color) {
    val palette = LocalIbmsPalette.current
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(palette.cardMuted).padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(n.toString().padStart(2, '0'), style = MaterialTheme.typography.labelLarge, color = color)
        Text(text, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary, modifier = Modifier.weight(1f))
    }
}
