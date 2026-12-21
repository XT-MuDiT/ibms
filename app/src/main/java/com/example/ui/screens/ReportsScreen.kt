package com.example.ui.screens

import com.example.ui.util.tx
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import com.example.ui.neo.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import com.example.ui.neo.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.BusinessProfile
import com.example.data.model.BusinessTransaction
import com.example.data.model.CashbookEntry
import com.example.data.model.KhataParty
import com.example.data.model.Product
import com.example.ui.components.CredBracketCard
import com.example.ui.components.CredElevatedCard
import com.example.ui.components.CredObsidianCard
import com.example.ui.components.MultiModeAnalyticsDeck
import com.example.ui.localization.Strings
import com.example.ui.theme.AmberBrightOnDark
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BorderObsidian
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CoralSecondary
import com.example.ui.theme.CredMonoLargeStyle
import com.example.ui.theme.CredMonoMediumStyle
import com.example.ui.theme.CredOverlineStyle
import com.example.ui.theme.CrimsonBrightOnDark
import com.example.ui.theme.GoldBrightOnDark
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LossCrimson
import com.example.ui.theme.LossCrimsonBg
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianOnPrimary
import com.example.ui.theme.ObsidianPrimary
import com.example.ui.theme.SkyBrightOnDark
import com.example.ui.theme.SkyPositive
import com.example.ui.theme.SurfaceMuted
import com.example.ui.util.InvoicePdfGenerator
import com.example.ui.util.formatCompactInr
import com.example.ui.util.formatInr
import com.example.ui.viewmodel.ChartBucketPoint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import com.example.ui.neo.NeoCard
import com.example.ui.neo.NeoDonut
import com.example.ui.neo.NeoHeroCard
import com.example.ui.neo.NeoLegend
import com.example.ui.neo.NeoMultiBars
import com.example.ui.neo.NeoOverline
import com.example.ui.neo.NeoPill
import com.example.ui.neo.NeoRankRow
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
import com.example.ui.theme.NeoAmountLarge
import com.example.ui.theme.NeoCoral
import com.example.ui.theme.NeoMint
import com.example.ui.theme.NeoSky
import com.example.ui.theme.NeoSun
import com.example.ui.theme.NeoViolet
import com.example.ui.theme.neoInk
import java.util.Calendar
import kotlin.math.abs

private enum class ReportRange(val label: String) {
    DAILY("Today"),
    WEEKLY("7 Days"),
    MONTHLY("30 Days"),
    ALL("All Time")
}

@Composable
fun ReportsScreen(
    strings: Strings,
    profile: BusinessProfile?,
    products: List<Product>,
    transactions: List<BusinessTransaction>,
    cashbook: List<CashbookEntry>,
    parties: List<KhataParty>,
    onOpenBillHistory: () -> Unit,
    onOpenProductDetail: (Product) -> Unit
) {
    val context = LocalContext.current
    var range by remember { mutableStateOf(ReportRange.WEEKLY) }
    var exportError by remember { mutableStateOf<String?>(null) }

    val startMs = remember(range) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val dayMs = 24L * 60 * 60 * 1000L
        when (range) {
            ReportRange.DAILY -> cal.timeInMillis
            ReportRange.WEEKLY -> cal.timeInMillis - 6L * dayMs
            ReportRange.MONTHLY -> cal.timeInMillis - 29L * dayMs
            ReportRange.ALL -> 0L
        }
    }

    val rangeTxns = remember(transactions, startMs) {
        if (startMs == 0L) transactions else transactions.filter { it.effectiveBillDateMs() >= startMs }
    }
    val saleTxns = remember(rangeTxns) { rangeTxns.filter { it.type == "SALE" } }
    val purchaseTxns = remember(rangeTxns) { rangeTxns.filter { it.type == "PURCHASE" } }

    val totalSales = remember(saleTxns) { saleTxns.sumOf { it.totalAmount } }
    val totalPurchase = remember(purchaseTxns) { purchaseTxns.sumOf { it.totalAmount } }
    val netProfit = remember(saleTxns) { saleTxns.sumOf { it.totalProfit } }
    val estimatedCogs = (totalSales - netProfit).coerceAtLeast(0.0)
    val marginPct = if (totalSales > 0.0) (netProfit / totalSales) * 100.0 else 0.0
    val avgBill = if (saleTxns.isNotEmpty()) totalSales / saleTxns.size else 0.0

    val cashInHand = remember(cashbook) {
        cashbook.filter { it.type == "IN" }.sumOf { it.amount } - cashbook.filter { it.type == "OUT" }.sumOf { it.amount }
    }
    val totalReceivable = remember(parties) {
        parties.filter { it.partyType == "CUSTOMER" && it.balance > 0.0 }.sumOf { it.balance }
    }
    val totalPayable = remember(parties) {
        parties.filter { it.partyType == "SUPPLIER" && it.balance < 0.0 }.sumOf { abs(it.balance) }
    }
    val stockValuation = remember(products) { products.sumOf { it.stockValuation() } }
    val lowStockItems = remember(products) { products.filter { it.isLowStock }.sortedBy { it.stockTotalPieces } }

    val chartBuckets = remember(rangeTxns, range) {
        val fmt = java.text.SimpleDateFormat("dd MMM", java.util.Locale.getDefault())
        val grouped = rangeTxns.sortedBy { it.effectiveBillDateMs() }.groupBy { fmt.format(java.util.Date(it.effectiveBillDateMs())) }
        grouped.entries.toList().takeLast(7).map { (label, list) ->
            ChartBucketPoint(
                label = label,
                sales = list.filter { it.type == "SALE" }.sumOf { it.totalAmount },
                purchase = list.filter { it.type == "PURCHASE" }.sumOf { it.totalAmount },
                profit = list.filter { it.type == "SALE" }.sumOf { it.totalProfit }
            )
        }
    }

    val categoryShare = remember(saleTxns, products) {
        val byId = products.associateBy { it.id }
        val map = linkedMapOf<String, Double>()
        saleTxns.forEach { txn ->
            val lines = txn.parseLineItems()
            if (lines.isNotEmpty()) {
                lines.forEach { l ->
                    val cat = byId[l.productId]?.category?.ifBlank { "General" } ?: "General"
                    map[cat] = (map[cat] ?: 0.0) + l.lineTotal
                }
            } else {
                map["General"] = (map["General"] ?: 0.0) + txn.totalAmount
            }
        }
        map.entries.sortedByDescending { it.value }.take(5).map { it.key to it.value }
    }

    val paymentShare = remember(saleTxns) {
        val map = linkedMapOf<String, Double>()
        saleTxns.forEach { txn ->
            val k = txn.paymentMode.ifBlank { "CASH" }
            map[k] = (map[k] ?: 0.0) + txn.totalAmount
        }
        map.entries.sortedByDescending { it.value }.map { it.key to it.value }
    }

    val topDebtors = remember(parties) {
        parties.filter { it.partyType == "CUSTOMER" && it.balance > 0.5 }
            .sortedByDescending { it.balance }
            .take(5)
    }
    val topCreditors = remember(parties) {
        parties.filter { it.partyType == "SUPPLIER" && it.balance < -0.5 }
            .sortedBy { it.balance }
            .take(5)
    }

    val palette = LocalIbmsPalette.current
    var chartMode by remember { mutableIntStateOf(0) }
    val shownProfit = rememberCountUp(netProfit)
    val chartColors = listOf(NeoSun, NeoMint, NeoViolet, NeoSky, NeoCoral)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("reports_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (!exportError.isNullOrBlank()) {
            item {
                NeoCard(Modifier.fillMaxWidth(), glow = NeoCoral) {
                    Text(exportError!!, style = MaterialTheme.typography.bodyMedium, color = neoInk(NeoCoral), modifier = Modifier.padding(14.dp))
                }
            }
        }

        item {
            NeoSegmented(
                options = ReportRange.entries.map { it.label },
                selectedIndex = range.ordinal,
                onSelect = { range = ReportRange.entries[it] },
                modifier = Modifier.neoRise(0).testTag("report_range_selector")
            )
        }

        // Hero: profit
        item {
            NeoHeroCard(Modifier.fillMaxWidth().neoRise(1)) {
                Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        NeoOverline(tx("Net munafa", "Net profit"), color = NeoSun, modifier = Modifier.weight(1f))
                        NeoPill(
                            text = if (netProfit >= 0.0) "${String.format(java.util.Locale.getDefault(), "%.1f", marginPct)}% margin" else tx("Ghata", "Loss"),
                            color = if (netProfit >= 0.0) NeoMint else NeoCoral
                        )
                    }
                    Text(
                        text = formatInr(shownProfit),
                        style = NeoAmountHuge,
                        color = if (netProfit >= 0.0) Color.White else NeoCoral,
                        maxLines = 1
                    )
                    Text(
                        "${saleTxns.size} sale bill  \u2022  ${purchaseTxns.size} purchase bill",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                    if (chartBuckets.size > 1) {
                        NeoSparkline(chartBuckets.map { it.sales.toFloat() }, NeoSun, Modifier.fillMaxWidth().height(54.dp))
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        ReportHeroFigure(tx("Bikri", "Sales"), formatCompactInr(totalSales), NeoMint, Modifier.weight(1f))
                        ReportHeroFigure(tx("Kharid", "Purchase"), formatCompactInr(totalPurchase), NeoViolet, Modifier.weight(1f))
                        ReportHeroFigure("Avg bill", formatCompactInr(avgBill), NeoSky, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(
                        Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.10f))
                            .neoPressable(scaleTo = 0.96f, onClick = onOpenBillHistory)
                            .padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.History, contentDescription = null, tint = NeoSun, modifier = Modifier.size(16.dp))
                        Text(tx("Saare bills dekho (${rangeTxns.size})", "See all bills (${rangeTxns.size})"), style = MaterialTheme.typography.labelLarge, color = Color.White)
                    }
                }
            }
        }

        // Charts
        item {
            NeoCard(Modifier.fillMaxWidth().neoRise(2)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    NeoSectionHeader("Graph", subtitle = tx("Ek tap me alag nazariya", "A different view in one tap"))
                    NeoSegmented(
                        options = listOf(tx("Bikri/Kharid", "Sales/Purchase"), "Category", "Payment"),
                        selectedIndex = chartMode,
                        onSelect = { chartMode = it }
                    )
                    when (chartMode) {
                        0 -> if (chartBuckets.isNotEmpty()) {
                            NeoMultiBars(
                                labels = chartBuckets.map { it.label },
                                series = listOf(chartBuckets.map { it.sales.toFloat() }, chartBuckets.map { it.purchase.toFloat() }),
                                colors = listOf(NeoMint, NeoViolet)
                            )
                            NeoLegend(listOf(tx("Bikri", "Sales") to NeoMint, tx("Kharid", "Purchase") to NeoViolet))
                        } else ReportNoData()
                        1 -> if (categoryShare.isNotEmpty()) {
                            ReportDonut(
                                categoryShare.mapIndexed { i, (k, v) -> NeoSlice(k, v.toFloat(), chartColors[i % chartColors.size]) },
                                "Category", formatCompactInr(categoryShare.sumOf { it.second })
                            )
                        } else ReportNoData()
                        else -> if (paymentShare.isNotEmpty()) {
                            ReportDonut(
                                paymentShare.mapIndexed { i, (k, v) -> NeoSlice(k, v.toFloat(), chartColors[(i + 1) % chartColors.size]) },
                                "Payment", formatCompactInr(paymentShare.sumOf { it.second })
                            )
                        } else ReportNoData()
                    }
                }
            }
        }

        // Lena / Dena
        item {
            Row(Modifier.fillMaxWidth().neoRise(3), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                NeoCard(Modifier.weight(1f), glow = NeoMint) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        NeoOverline(tx("Lena hai", "To collect"))
                        Text(formatCompactInr(totalReceivable), style = NeoAmountLarge, color = neoInk(NeoMint), maxLines = 1)
                        Text(tx("Customer udhar", "Customer credit"), style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                    }
                }
                NeoCard(Modifier.weight(1f), glow = NeoCoral) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        NeoOverline(tx("Dena hai", "To pay"))
                        Text(formatCompactInr(totalPayable), style = NeoAmountLarge, color = neoInk(NeoCoral), maxLines = 1)
                        Text(tx("Supplier baaki", "Supplier dues"), style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                    }
                }
            }
        }

        // Balance sheet
        item {
            NeoCard(Modifier.fillMaxWidth().neoRise(4)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    NeoSectionHeader(tx("Hisaab ka snapshot", "Accounts snapshot"), subtitle = tx("Bikri me se laagat aur munafa kitna", "Cost and profit out of sales"))
                    if (totalSales > 0.0) {
                        NeoSegmentBar(listOf(estimatedCogs.toFloat() to NeoViolet, netProfit.coerceAtLeast(0.0).toFloat() to NeoMint))
                        NeoLegend(listOf(tx("Laagat", "Cost") to NeoViolet, tx("Munafa", "Profit") to NeoMint))
                    }
                    ReportLineRow(tx("Gross bikri", "Gross sales"), formatInr(totalSales), palette.textPrimary)
                    ReportLineRow(tx("Maal ki laagat (COGS)", "Cost of goods (COGS)"), formatInr(estimatedCogs), palette.textSecondary)
                    ReportLineRow(tx("Gross munafa", "Gross profit"), formatInr(netProfit), neoInk(NeoMint))
                    HorizontalDivider(color = palette.border)
                    ReportLineRow(tx("Stock ki keemat (cost)", "Stock value (cost)"), formatInr(stockValuation), neoInk(NeoSky))
                    ReportLineRow(tx("Galla / cashbook", "Cash / cashbook"), formatInr(cashInHand), palette.textPrimary)
                }
            }
        }

        // Low stock
        item {
            NeoCard(Modifier.fillMaxWidth().neoRise(5), glow = if (lowStockItems.isEmpty()) Color.Unspecified else NeoCoral) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(1f)) { NeoSectionHeader(tx("Stock khatam hone wala", "Running out of stock"), subtitle = tx("Pehle ye mangwao", "Order these first")) }
                        NeoPill(text = "${lowStockItems.size} item", color = if (lowStockItems.isEmpty()) NeoMint else NeoCoral)
                    }
                    if (lowStockItems.isEmpty()) {
                        Text(tx("Sab maal theek-thaak stock me hai.", "All items are well stocked."), style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                    } else {
                        lowStockItems.take(8).forEach { prod ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(palette.cardMuted)
                                    .neoPressable(scaleTo = 0.985f, onClick = { onOpenProductDetail(prod) })
                                    .padding(horizontal = 12.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = neoInk(NeoCoral), modifier = Modifier.size(18.dp))
                                Text(
                                    prod.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(prod.formattedStockBreakdown(), style = MaterialTheme.typography.labelLarge, color = neoInk(NeoCoral))
                            }
                        }
                    }
                }
            }
        }

        // Party dues
        if (topDebtors.isNotEmpty() || topCreditors.isNotEmpty()) {
            item {
                NeoCard(Modifier.fillMaxWidth().neoRise(6)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        NeoSectionHeader(tx("Sabse bada baaki", "Biggest dues"), subtitle = tx("Kis se lena, kisko dena", "Who owes you, whom you owe"))
                        if (topDebtors.isNotEmpty()) {
                            NeoOverline(tx("Customer se lena", "To collect from customers"), modifier = Modifier.padding(top = 6.dp))
                            val maxD = topDebtors.maxOf { it.balance }.coerceAtLeast(1.0)
                            topDebtors.forEachIndexed { i, p ->
                                NeoRankRow(i + 1, p.name, formatCompactInr(p.balance), (p.balance / maxD).toFloat(), NeoMint)
                            }
                        }
                        if (topCreditors.isNotEmpty()) {
                            NeoOverline(tx("Supplier ko dena", "To pay suppliers"), modifier = Modifier.padding(top = 10.dp))
                            val maxC = topCreditors.maxOf { abs(it.balance) }.coerceAtLeast(1.0)
                            topCreditors.forEachIndexed { i, p ->
                                NeoRankRow(i + 1, p.name, formatCompactInr(abs(p.balance)), (abs(p.balance) / maxC).toFloat(), NeoCoral)
                            }
                        }
                    }
                }
            }
        }

        // Export
        item {
            Column(Modifier.neoRise(7), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        InvoicePdfGenerator.createAndShareBusinessReportPdf(
                            context = context,
                            periodTitle = range.label,
                            profile = profile,
                            totalSales = totalSales,
                            totalPurchase = totalPurchase,
                            netProfit = netProfit,
                            cashInHand = cashInHand,
                            totalReceivable = totalReceivable,
                            totalPayable = totalPayable,
                            stockValuation = stockValuation,
                            lowStockNames = lowStockItems.map { "${it.name} (${it.formattedStockBreakdown()})" },
                            billCount = rangeTxns.size
                        ).onFailure { exportError = it.localizedMessage ?: "PDF export failed" }
                    },
                    modifier = Modifier.fillMaxWidth().height(54.dp).testTag("export_report_pdf_button")
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(tx("Business report PDF banao", "Make business report PDF"), fontWeight = FontWeight.ExtraBold)
                }

                OutlinedButton(
                    onClick = {
                        InvoicePdfGenerator.shareFormattedBusinessReport(
                            context = context,
                            periodTitle = range.label,
                            profile = profile,
                            totalSales = totalSales,
                            totalPurchase = totalPurchase,
                            netProfit = netProfit,
                            cashInHand = cashInHand,
                            totalReceivable = totalReceivable,
                            totalPayable = totalPayable,
                            stockValuation = stockValuation
                        )
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("share_report_text_button")
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = palette.textPrimary)
                    Spacer(Modifier.width(8.dp))
                    Text(tx("WhatsApp / text summary share", "Share WhatsApp / text summary"), fontWeight = FontWeight.Bold, color = palette.textPrimary)
                }
            }
        }
    }
}

@Composable
private fun ReportHeroFigure(label: String, value: String, tint: Color, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        NeoOverline(label, color = Color.White.copy(alpha = 0.6f))
        Text(value, style = MaterialTheme.typography.titleLarge, color = tint, maxLines = 1)
    }
}

@Composable
private fun ReportNoData() {
    val palette = LocalIbmsPalette.current
    Text(tx("Abhi data nahi hai. Bill banate hi yahan graph dikhega.", "No data yet. Charts appear once you make bills."), style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
}

@Composable
private fun ReportDonut(slices: List<NeoSlice>, centerTop: String, centerBottom: String) {
    val palette = LocalIbmsPalette.current
    val total = slices.sumOf { it.value.toDouble() }.takeIf { it > 0.0 } ?: 1.0
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        NeoDonut(slices, diameter = 132.dp, thickness = 16.dp, centerTop = centerTop, centerBottom = centerBottom)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            slices.forEach { sl ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.size(10.dp).clip(RoundedCornerShape(50)).background(sl.color))
                    Text(sl.label, style = MaterialTheme.typography.bodySmall, color = palette.textPrimary, modifier = Modifier.weight(1f), maxLines = 1)
                    Text("${(sl.value / total * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
                }
            }
        }
    }
}

@Composable
private fun ReportLineRow(label: String, value: String, valueColor: Color) {
    val palette = LocalIbmsPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(text = value, style = MaterialTheme.typography.titleMedium, color = valueColor)
    }
}
