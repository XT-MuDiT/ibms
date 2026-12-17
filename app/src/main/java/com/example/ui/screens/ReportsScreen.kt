package com.example.ui.screens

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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
        val grouped = rangeTxns.groupBy {
            java.text.SimpleDateFormat("dd MMM", java.util.Locale.getDefault())
                .format(java.util.Date(it.effectiveBillDateMs()))
        }
        grouped.entries.take(7).map { (label, list) ->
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

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("reports_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (!exportError.isNullOrBlank()) {
            item {
                Surface(color = LossCrimsonBg, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(exportError!!, color = LossCrimson, modifier = Modifier.padding(10.dp))
                }
            }
        }

        // 1. Obsidian P&L Executive Header + Range Selector
        item {
            CredObsidianCard(elevation = 10.dp, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ReportRange.entries.forEach { r ->
                            val active = range == r
                            Surface(
                                onClick = { range = r },
                                color = if (active) GoldBrightOnDark else ObsidianElevated,
                                border = BorderStroke(1.dp, if (active) GoldBrightOnDark else BorderObsidian),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f).testTag("report_range_${r.name.lowercase()}")
                            ) {
                                Text(
                                    text = r.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (active) ObsidianPrimary else ObsidianOnPrimary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                                )
                            }
                        }
                    }

                    Text("EXECUTIVE P&L SUMMARY", style = CredOverlineStyle, color = GoldBrightOnDark)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = formatInr(netProfit),
                                style = CredMonoLargeStyle,
                                color = if (netProfit >= 0.0) SkyBrightOnDark else CrimsonBrightOnDark
                            )
                            Text(
                                text = "Margin: ${String.format(java.util.Locale.getDefault(), "%.1f", marginPct)}% • ${saleTxns.size} Sale Bills",
                                style = MaterialTheme.typography.labelMedium,
                                color = ObsidianOnPrimary
                            )
                        }
                        Surface(
                            onClick = onOpenBillHistory,
                            color = ObsidianElevated,
                            border = BorderStroke(1.dp, GoldBrightOnDark.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(Icons.Default.History, contentDescription = null, tint = GoldBrightOnDark, modifier = Modifier.size(16.dp))
                                Text("Bills (${rangeTxns.size})", style = MaterialTheme.typography.labelMedium, color = GoldBrightOnDark, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ReportDarkStatTile("SALES", formatCompactInr(totalSales), SkyBrightOnDark, Modifier.weight(1f).fillMaxHeight())
                        ReportDarkStatTile("PURCHASE", formatCompactInr(totalPurchase), AmberBrightOnDark, Modifier.weight(1f).fillMaxHeight())
                        ReportDarkStatTile("AVG BILL", formatCompactInr(avgBill), GoldBrightOnDark, Modifier.weight(1f).fillMaxHeight())
                    }
                }
            }
        }

        // 2. Multi-Mode Visual Charts Deck
        item {
            CredElevatedCard(elevation = 6.dp, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("MULTI-CHART PERFORMANCE", style = CredOverlineStyle, color = ChampagneGold)
                    MultiModeAnalyticsDeck(
                        actualPoints = chartBuckets,
                        forecastPoints = emptyList(),
                        categoryShare = categoryShare,
                        paymentShare = paymentShare,
                        salesLabel = strings.sales,
                        purchaseLabel = strings.purchase,
                        profitLabel = strings.netProfit,
                        forecastLabel = "Forecast"
                    )
                }
            }
        }

        // 3. Detailed Financial & Stock Valuation Statement
        item {
            CredBracketCard(bracketColor = CobaltPrimary, elevation = 6.dp, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("BALANCE SHEET SNAPSHOT", style = CredOverlineStyle, color = ChampagneGold)
                    ReportLineRow("Gross Sales Revenue", formatInr(totalSales), InkPrimary)
                    ReportLineRow("Estimated Cost of Goods Sold (COGS)", formatInr(estimatedCogs), InkSecondary)
                    ReportLineRow("Gross Profit", formatInr(netProfit), SkyPositive)
                    HorizontalDivider(color = BorderHairline)
                    ReportLineRow("Stock Valuation (At Cost)", formatInr(stockValuation), CobaltPrimary)
                    ReportLineRow("Cashbook (Galla) Balance", formatInr(cashInHand), InkPrimary)
                    ReportLineRow("Customer Receivable (Udhar)", formatInr(totalReceivable), CoralSecondary)
                    ReportLineRow("Supplier Payable (Dena Baaki)", formatInr(totalPayable), LossCrimson)
                }
            }
        }

        // 4. Low-Stock Restock Priority List
        item {
            CredElevatedCard(elevation = 6.dp, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("LOW STOCK RESTOCK PRIORITY", style = CredOverlineStyle, color = LossCrimson)
                        Text("${lowStockItems.size} items", style = MaterialTheme.typography.labelMedium, color = LossCrimson, fontWeight = FontWeight.Bold)
                    }
                    if (lowStockItems.isEmpty()) {
                        Text("All inventory items are well stocked.", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                    } else {
                        lowStockItems.take(8).forEachIndexed { idx, prod ->
                            if (idx > 0) HorizontalDivider(color = BorderHairline)
                            Surface(
                                onClick = { onOpenProductDetail(prod) },
                                color = SurfaceMuted,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Default.Warning, contentDescription = null, tint = LossCrimson, modifier = Modifier.size(16.dp))
                                        Text(
                                            text = prod.name,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = InkPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = prod.formattedStockBreakdown(),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = LossCrimson
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Top Receivables & Payables
        if (topDebtors.isNotEmpty() || topCreditors.isNotEmpty()) {
            item {
                CredElevatedCard(elevation = 6.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("PARTY DUES SUMMARY", style = CredOverlineStyle, color = ChampagneGold)
                        topDebtors.forEach { p ->
                            ReportLineRow("Udhar • ${p.name}", formatInr(p.balance), CoralSecondary)
                        }
                        if (topDebtors.isNotEmpty() && topCreditors.isNotEmpty()) {
                            HorizontalDivider(color = BorderHairline)
                        }
                        topCreditors.forEach { p ->
                            ReportLineRow("Payable • ${p.name}", formatInr(abs(p.balance)), LossCrimson)
                        }
                    }
                }
            }
        }

        // 6. Export Report PDF & Share Summary
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                    colors = ButtonDefaults.buttonColors(containerColor = ObsidianPrimary, contentColor = GoldBrightOnDark),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(54.dp).testTag("export_report_pdf_button")
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Export Business Report PDF", fontWeight = FontWeight.ExtraBold)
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
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("share_report_text_button")
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = InkPrimary)
                    Spacer(Modifier.width(8.dp))
                    Text("Share WhatsApp / Text Summary", fontWeight = FontWeight.Bold, color = InkPrimary)
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ReportDarkStatTile(
    label: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = ObsidianElevated,
        border = BorderStroke(1.dp, BorderObsidian),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, style = CredOverlineStyle, color = accent, maxLines = 1)
            Text(
                text = value,
                style = CredMonoMediumStyle,
                color = ObsidianOnPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ReportLineRow(label: String, value: String, valueColor: androidx.compose.ui.graphics.Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = InkSecondary,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            style = CredMonoMediumStyle,
            color = valueColor
        )
    }
}
