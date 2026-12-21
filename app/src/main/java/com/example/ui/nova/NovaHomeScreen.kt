package com.example.ui.nova

import com.example.ui.util.tx
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.BusinessTransaction
import com.example.data.model.KhataParty
import com.example.data.model.Product
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.neo.NeoAvatar
import com.example.ui.neo.NeoBarChart
import com.example.ui.neo.NeoCard
import com.example.ui.neo.NeoHeroCard
import com.example.ui.neo.NeoIconTile
import com.example.ui.neo.NeoOverline
import com.example.ui.neo.NeoPill
import com.example.ui.neo.NeoPoint
import com.example.ui.neo.NeoRing
import com.example.ui.neo.NeoSegmentBar
import com.example.ui.neo.NeoSparkline
import com.example.ui.neo.neoPressable
import com.example.ui.theme.CredOverlineStyle
import com.example.ui.theme.NeoAmountHuge
import com.example.ui.theme.NeoAmountLarge
import com.example.ui.theme.NeoCoral
import com.example.ui.theme.NeoMint
import com.example.ui.theme.NeoSky
import com.example.ui.theme.NeoSun
import com.example.ui.theme.NeoViolet
import com.example.ui.theme.NovaBodyFamily
import com.example.ui.theme.NovaDisplayFamily
import com.example.ui.util.formatCompactInr
import com.example.ui.util.formatDateShort
import com.example.ui.util.formatInr
import com.example.ui.viewmodel.ChartBucketPoint
import com.example.ui.viewmodel.DashboardPeriod
import com.example.ui.viewmodel.DashboardSummary
import kotlinx.coroutines.delay

/**
 * The new Home. Everything the old dashboard linked to is still reachable:
 * the big tiles, the quick row and the "all features" grid call the same navigation callbacks.
 * It only reads data that MainActivity already has (DashboardSummary + the transaction list).
 */
@Composable
fun NovaHomeScreen(
    shopName: String,
    shopInitials: String,
    operatorName: String,
    isBoss: Boolean,
    isDark: Boolean,
    trainingMode: Boolean,
    language: AppLanguage,
    summary: DashboardSummary,
    transactions: List<BusinessTransaction>,
    parties: List<KhataParty>,
    onRemind: (KhataParty) -> Unit,
    onOpenParty: (KhataParty) -> Unit,
    onMarkDueBillPaid: (BusinessTransaction) -> Unit,
    onOpenProduct: (Product) -> Unit,
    onToggleTheme: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenBill: (BusinessTransaction) -> Unit,
    onOpenSales: () -> Unit,
    onOpenPurchase: () -> Unit,
    onOpenCustomers: () -> Unit,
    onOpenSuppliers: () -> Unit,
    onOpenStock: () -> Unit,
    onOpenCashbook: () -> Unit,
    onOpenReports: () -> Unit,
    onOpenInsights: () -> Unit,
    onOpenStaff: () -> Unit,
    onOpenReturnNotes: () -> Unit,
    onOpenStockExchange: () -> Unit,
    onOpenCouponCounter: () -> Unit,
    onOpenFinanceVault: () -> Unit,
    onOpenShopDocuments: () -> Unit,
    onOpenAiAssistant: () -> Unit,
    onOpenPaymentCollections: () -> Unit,
    onOpenUnitTemplates: () -> Unit,
    onExportDesktopConsole: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = novaStringsFor(language)
    val palette = LocalIbmsPalette.current
    val recent = remember(transactions) {
        transactions.sortedByDescending { it.effectiveBillDateMs() }.take(3)
    }
    val weekPoints = remember(summary.chartPoints) { summary.chartPoints.takeLast(7) }
    val debtors = remember(parties) {
        parties.filter { it.partyType == "CUSTOMER" && it.balance > 0.5 }.sortedByDescending { it.balance }.take(3)
    }
    val dueRows = remember(summary.todayDueAlerts) { summary.todayDueAlerts.filter { it.isDueOrOverdue }.take(3) }
    var confirmPay by remember { mutableStateOf<BusinessTransaction?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(12.dp))

        // ---- Header ----
        Row(
            modifier = Modifier.fillMaxWidth().novaRise(0),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(NovaSaffron)
                    .clickable(role = Role.Button, onClick = onOpenProfile)
                    .semantics { contentDescription = s.profile },
                contentAlignment = Alignment.Center
            ) {
                Text(shopInitials, color = NovaInk, fontFamily = NovaDisplayFamily, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = s.greeting(operatorName),
                    color = palette.textSecondary,
                    fontFamily = NovaBodyFamily,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = shopName,
                    color = palette.textPrimary,
                    fontFamily = NovaDisplayFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 21.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            NovaIconButton(R.drawable.ic_nova_search, s.search, onOpenSearch)
            NovaIconButton(if (isDark) R.drawable.ic_nova_sun else R.drawable.ic_nova_moon, s.themeToggle, onToggleTheme)
        }

        if (trainingMode) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = s.trainingOn,
                color = palette.goldAccent,
                fontFamily = NovaBodyFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.5.sp,
                modifier = Modifier
                    .novaRise(1)
                    .clip(RoundedCornerShape(99.dp))
                    .background(palette.goldAccent.copy(alpha = 0.14f))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }

        Spacer(Modifier.height(20.dp))

        // ---- Hero: today's sales ----
        val todaySales = rememberCountUp(summary.todaySalesTotal)
        NeoHeroCard(modifier = Modifier.fillMaxWidth().novaRise(1)) {
            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NeoOverline(s.salesToday, color = NeoSun)
                    NeoPill("${s.bills} ${summary.todayBillsCount}", NeoSun)
                }
                Text(
                    text = formatInr(todaySales),
                    style = NeoAmountHuge,
                    color = Color.White,
                    maxLines = 1
                )
                if (weekPoints.size >= 2) {
                    NeoSparkline(
                        values = weekPoints.map { it.sales.toFloat() },
                        color = NeoSun,
                        modifier = Modifier.fillMaxWidth().height(56.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HeroStat(s.profit, formatCompactInr(summary.todayProfitTotal), NeoMint, Modifier.weight(1f))
                    HeroStat(s.cashInHand, formatCompactInr(summary.cashInHand), NeoSun, Modifier.weight(1f))
                    HeroStat(s.fStock, formatCompactInr(summary.totalStockValue), NeoSky, Modifier.weight(1f))
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // ---- Lena / Dena ----
        Row(
            modifier = Modifier.fillMaxWidth().novaRise(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NeoCard(modifier = Modifier.weight(1f), glow = NeoMint, onClick = onOpenCustomers) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    NeoOverline(s.toReceive, color = palette.accentEmerald)
                    Text(
                        formatCompactInr(summary.totalReceivable),
                        style = NeoAmountLarge,
                        color = palette.accentEmerald,
                        maxLines = 1
                    )
                    Text(s.partiesNote, color = palette.textSecondary, fontFamily = NovaBodyFamily, fontSize = 12.sp, maxLines = 1)
                }
            }
            NeoCard(modifier = Modifier.weight(1f), glow = NeoCoral, onClick = onOpenSuppliers) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    NeoOverline(s.toPay, color = palette.accentRose)
                    Text(
                        formatCompactInr(summary.totalPayable),
                        style = NeoAmountLarge,
                        color = palette.accentRose,
                        maxLines = 1
                    )
                    Text(s.suppliersNote, color = palette.textSecondary, fontFamily = NovaBodyFamily, fontSize = 12.sp, maxLines = 1)
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // ---- New: today's goal ring and ageing of the money owed to you ----
        GoalAndAgingCard(summary = summary, weekPoints = weekPoints, transactions = transactions, modifier = Modifier.novaRise(3))

        Spacer(Modifier.height(20.dp))

        // ---- Quick actions ----
        Row(
            modifier = Modifier.fillMaxWidth().novaRise(3),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            QuickAction(R.drawable.ic_nova_bill, s.sheetSale, onOpenSales)
            QuickAction(R.drawable.ic_nova_cart, s.sheetPurchase, onOpenPurchase)
            QuickAction(R.drawable.ic_nova_pay, s.quickPayment, onOpenPaymentCollections)
            QuickAction(R.drawable.ic_nova_book, s.cashInHand, onOpenCashbook)
            QuickAction(R.drawable.ic_nova_undo, s.quickReturn, onOpenReturnNotes)
        }

        Spacer(Modifier.height(20.dp))

        // ---- Needs attention ----
        val alerts = buildList<AlertRow> {
            if (summary.lowStockCount > 0) add(AlertRow(palette.accentRose, s.lowStock(summary.lowStockCount), s.lowStockSub, onOpenStock))
            if (summary.todayDueAlerts.isNotEmpty()) add(AlertRow(NovaSaffron, s.dueBills(summary.todayDueAlerts.size), s.dueBillsSub, onOpenSuppliers))
            if (isBoss && summary.pendingStaffCount > 0) add(AlertRow(palette.accentBlue, s.staffPending(summary.pendingStaffCount), s.staffPendingSub, onOpenStaff))
        }
        NovaCard(modifier = Modifier.fillMaxWidth().novaRise(4), padding = 0.dp) {
            Text(
                s.attention,
                color = palette.textPrimary,
                fontFamily = NovaDisplayFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                modifier = Modifier.padding(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 4.dp)
            )
            if (alerts.isEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NovaLottie(NovaAnimations.Success, size = 52.dp, iterations = 1)
                    Column {
                        Text(s.allGood, color = palette.textPrimary, fontFamily = NovaBodyFamily, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        Text(s.allGoodSub, color = palette.textSecondary, fontFamily = NovaBodyFamily, fontSize = 13.sp)
                    }
                }
            } else {
                alerts.forEach { alert ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(role = Role.Button, onClick = alert.onClick)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(Modifier.size(10.dp).clip(RoundedCornerShape(99.dp)).background(alert.dot))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(alert.title, color = palette.textPrimary, fontFamily = NovaBodyFamily, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                            Text(alert.sub, color = palette.textSecondary, fontFamily = NovaBodyFamily, fontSize = 13.sp)
                        }
                        Icon(painterResource(R.drawable.ic_nova_chev), null, tint = palette.textSecondary, modifier = Modifier.size(18.dp))
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
        }

        Spacer(Modifier.height(14.dp))

        // ---- Vasooli: who owes you the most, with a one-tap WhatsApp reminder ----
        if (debtors.isNotEmpty()) {
            NovaCard(modifier = Modifier.fillMaxWidth().novaRise(5), padding = 0.dp) {
                Text(
                    s.collectTitle,
                    color = palette.textPrimary,
                    fontFamily = NovaDisplayFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    modifier = Modifier.padding(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 4.dp)
                )
                debtors.forEach { party ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(role = Role.Button) { onOpenParty(party) }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        NeoAvatar(party.name, size = 42.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(party.name, color = palette.textPrimary, fontFamily = NovaBodyFamily, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(formatInr(party.balance), color = palette.accentEmerald, fontFamily = NovaDisplayFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1)
                        }
                        Text(
                            text = s.remind,
                            color = NovaInk,
                            fontFamily = NovaBodyFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .background(NovaSaffron)
                                .clickable(role = Role.Button) { onRemind(party) }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
            }
            Spacer(Modifier.height(14.dp))
        }

        // ---- Aaj ka payment: supplier bills that are due, paid with one tap (after a confirm) ----
        if (dueRows.isNotEmpty()) {
            NovaCard(modifier = Modifier.fillMaxWidth().novaRise(5), padding = 0.dp) {
                Text(
                    s.payTodayTitle,
                    color = palette.textPrimary,
                    fontFamily = NovaDisplayFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    modifier = Modifier.padding(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 4.dp)
                )
                dueRows.forEach { alert ->
                    val txn = alert.transaction
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                alert.supplier?.name?.ifBlank { null } ?: txn.partyName.ifBlank { txn.billNumber },
                                color = palette.textPrimary,
                                fontFamily = NovaBodyFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = formatInr(txn.udharAmount) + if (alert.isCheque) " · " + s.cheque else "",
                                color = palette.accentRose,
                                fontFamily = NovaDisplayFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                maxLines = 1
                            )
                        }
                        Text(
                            text = s.markPaid,
                            color = palette.accentEmerald,
                            fontFamily = NovaBodyFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .border(1.dp, palette.accentEmerald, RoundedCornerShape(99.dp))
                                .clickable(role = Role.Button) { confirmPay = txn }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
            }
            Spacer(Modifier.height(14.dp))
        }

        // ---- Top sellers ----
        if (summary.highSellProducts.isNotEmpty()) {
            Text(
                s.topSellers,
                color = palette.textPrimary,
                fontFamily = NovaDisplayFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                modifier = Modifier.novaRise(5)
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth().novaRise(5).horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                summary.highSellProducts.take(8).forEach { product ->
                    Text(
                        text = product.name,
                        color = palette.textPrimary,
                        fontFamily = NovaBodyFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        maxLines = 1,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(palette.card)
                            .border(1.dp, palette.border, RoundedCornerShape(16.dp))
                            .clickable(role = Role.Button) { onOpenProduct(product) }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
        }

        // ---- This week ----
        NovaCard(modifier = Modifier.fillMaxWidth().novaRise(5)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(if (summary.period == DashboardPeriod.WEEKLY) s.recentSales else s.recentTrend, color = palette.textPrimary, fontFamily = NovaDisplayFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text(formatCompactInr(weekPoints.sumOf { it.sales }), color = palette.textSecondary, fontFamily = NovaBodyFamily, fontSize = 13.sp)
            }
            Spacer(Modifier.height(14.dp))
            NeoBarChart(
                bars = weekPoints.map { NeoPoint(it.label.take(3), it.sales.toFloat()) },
                color = NeoSun,
                modifier = Modifier.fillMaxWidth().height(170.dp),
                valueFormat = { formatCompactInr(it.toDouble()) }
            )
        }

        Spacer(Modifier.height(22.dp))

        // ---- Recent bills ----
        Row(
            modifier = Modifier.fillMaxWidth().novaRise(6),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(s.recentBills, color = palette.textPrimary, fontFamily = NovaDisplayFamily, fontWeight = FontWeight.Bold, fontSize = 19.sp)
            Text(
                s.seeAll,
                color = palette.goldAccent,
                fontFamily = NovaBodyFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                modifier = Modifier.clickable(role = Role.Button, onClick = onOpenHistory).padding(vertical = 8.dp)
            )
        }
        if (recent.isEmpty()) {
            NovaCard(modifier = Modifier.fillMaxWidth().novaRise(7)) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    NovaLottie(NovaAnimations.Empty, size = 96.dp)
                    Text(s.noBills, color = palette.textPrimary, fontFamily = NovaBodyFamily, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    Text(s.noBillsSub, color = palette.textSecondary, fontFamily = NovaBodyFamily, fontSize = 13.sp)
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                recent.forEachIndexed { i, txn ->
                    RecentBillRow(txn, s.paid, s.due, s.purchaseTag, Modifier.novaRise(7 + i)) { onOpenBill(txn) }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        // ---- All features ----
        Text(
            s.allFeatures,
            color = palette.textPrimary,
            fontFamily = NovaDisplayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 19.sp,
            modifier = Modifier.novaRise(10)
        )
        Spacer(Modifier.height(10.dp))
        val features = buildList<Feature> {
            add(Feature(R.drawable.ic_nova_bill, s.fSales, onOpenSales))
            add(Feature(R.drawable.ic_nova_cart, s.fPurchase, onOpenPurchase))
            add(Feature(R.drawable.ic_nova_box, s.fStock, onOpenStock))
            add(Feature(R.drawable.ic_nova_users, s.fCustomers, onOpenCustomers))
            add(Feature(R.drawable.ic_nova_truck, s.fSuppliers, onOpenSuppliers))
            add(Feature(R.drawable.ic_nova_book, s.fCashbook, onOpenCashbook))
            add(Feature(R.drawable.ic_nova_chart, s.fReports, onOpenReports))
            add(Feature(R.drawable.ic_nova_trend, s.fInsights, onOpenInsights))
            if (isBoss) add(Feature(R.drawable.ic_nova_person, s.fStaff, onOpenStaff))
            add(Feature(R.drawable.ic_nova_undo, s.fReturns, onOpenReturnNotes))
            add(Feature(R.drawable.ic_nova_exchange, s.fExchange, onOpenStockExchange))
            add(Feature(R.drawable.ic_nova_gift, s.fCoupons, onOpenCouponCounter))
            add(Feature(R.drawable.ic_nova_qr, s.fUpi, onOpenPaymentCollections))
            if (isBoss) add(Feature(R.drawable.ic_nova_lock, s.fVault, onOpenFinanceVault))
            if (isBoss) add(Feature(R.drawable.ic_nova_file, s.fDocuments, onOpenShopDocuments))
            add(Feature(R.drawable.ic_nova_spark, s.fAi, onOpenAiAssistant))
            add(Feature(R.drawable.ic_nova_history, s.fHistory, onOpenHistory))
            add(Feature(R.drawable.ic_nova_list, s.fTemplates, onOpenUnitTemplates))
            if (isBoss) add(Feature(R.drawable.ic_nova_desk, s.fConsole, onExportDesktopConsole))
        }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.novaRise(11)) {
            val tints = listOf(NeoSun, NeoMint, NeoViolet, NeoSky, NeoCoral)
            features.chunked(3).forEachIndexed { r, rowItems ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    rowItems.forEachIndexed { c, f -> FeatureTile(f, tints[(r * 3 + c) % tints.size], Modifier.weight(1f)) }
                    repeat(3 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }

        // Room for the floating bottom bar.
        Spacer(Modifier.height(130.dp))
    }
    confirmPay?.let { txn ->
        AlertDialog(
            onDismissRequest = { confirmPay = null },
            containerColor = palette.card,
            title = { Text(s.payConfirmTitle, color = palette.textPrimary, fontFamily = NovaDisplayFamily, fontWeight = FontWeight.Bold) },
            text = { Text(s.payConfirmBody(formatInr(txn.udharAmount)), color = palette.textSecondary, fontFamily = NovaBodyFamily) },
            confirmButton = {
                TextButton(onClick = {
                    confirmPay = null
                    onMarkDueBillPaid(txn)
                }) { Text(s.markPaid, color = palette.accentEmerald, fontFamily = NovaBodyFamily, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { confirmPay = null }) {
                    Text(s.cancel, color = palette.textPrimary, fontFamily = NovaBodyFamily)
                }
            }
        )
    }
}

private data class AlertRow(val dot: Color, val title: String, val sub: String, val onClick: () -> Unit)
private data class Feature(@DrawableRes val icon: Int, val label: String, val onClick: () -> Unit)

@Composable
internal fun NovaCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    padding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    NeoCard(modifier = modifier, onClick = onClick) {
        Column(modifier = Modifier.padding(padding), content = content)
    }
}

@Composable
internal fun NovaIconButton(@DrawableRes icon: Int, description: String, onClick: () -> Unit) {
    val palette = LocalIbmsPalette.current
    val shape = RoundedCornerShape(15.dp)
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(shape)
            .background(palette.card)
            .border(1.dp, palette.border, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = palette.textPrimary, modifier = Modifier.size(20.dp))
    }
}

@Composable
internal fun HeroStat(label: String, value: String, tint: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.07f))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(label.uppercase(), color = Color.White.copy(alpha = 0.6f), style = CredOverlineStyle, maxLines = 1)
        Text(value, color = tint, fontFamily = NovaDisplayFamily, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, maxLines = 1)
    }
}

@Composable
private fun QuickAction(@DrawableRes icon: Int, label: String, onClick: () -> Unit) {
    val palette = LocalIbmsPalette.current
    Column(
        modifier = Modifier
            .width(62.dp)
            .neoPressable(scaleTo = 0.9f, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        NeoIconTile(icon, NeoSun, size = 56.dp)
        Text(label, color = palette.textPrimary, fontFamily = NovaBodyFamily, fontWeight = FontWeight.Medium, fontSize = 12.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
internal fun RecentBillRow(
    txn: BusinessTransaction,
    paidLabel: String,
    dueLabel: String,
    purchaseLabel: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = LocalIbmsPalette.current
    val pending = txn.isPending()
    val statusColor = if (pending) palette.accentRose else palette.accentEmerald
    NovaCard(modifier = modifier.fillMaxWidth(), onClick = onClick, padding = 13.dp) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(palette.cardMuted),
                contentAlignment = Alignment.Center
            ) {
                Icon(painterResource(R.drawable.ic_nova_bill), null, tint = palette.goldAccent, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = txn.partyName.ifBlank { txn.billNumber },
                    color = palette.textPrimary,
                    fontFamily = NovaBodyFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${txn.billNumber} · ${formatDateShort(txn.effectiveBillDateMs())}",
                    color = palette.textSecondary,
                    fontFamily = NovaBodyFamily,
                    fontSize = 12.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(formatInr(txn.totalAmount), color = palette.textPrimary, fontFamily = NovaDisplayFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 1)
                Text(
                    text = if (!txn.isSale) purchaseLabel else if (pending) dueLabel else paidLabel,
                    color = if (!txn.isSale) palette.textSecondary else statusColor,
                    fontFamily = NovaBodyFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun FeatureTile(feature: Feature, tint: Color, modifier: Modifier = Modifier) {
    val palette = LocalIbmsPalette.current
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .height(96.dp)
            .clip(shape)
            .background(palette.card)
            .border(1.dp, palette.border, shape)
            .neoPressable(scaleTo = 0.94f, onClick = feature.onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        NeoIconTile(feature.icon, tint, size = 40.dp)
        Spacer(Modifier.height(7.dp))
        Text(
            feature.label,
            color = palette.textPrimary,
            fontFamily = NovaBodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Ring that shows how today compares with an ordinary day this week, plus the age of unpaid customer bills. */
@Composable
internal fun GoalAndAgingCard(
    summary: DashboardSummary,
    weekPoints: List<ChartBucketPoint>,
    transactions: List<BusinessTransaction>,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    val nowMs = remember { System.currentTimeMillis() }
    val earlier = remember(weekPoints) { weekPoints.dropLast(1).map { it.sales }.filter { it > 0.0 } }
    val goal = if (earlier.isEmpty()) 0.0 else earlier.average()
    val progress = if (goal > 0.0) (summary.todaySalesTotal / goal).toFloat().coerceIn(0f, 1f) else 0f
    val aging = remember(transactions) {
        var a = 0.0; var b = 0.0; var c = 0.0
        transactions.filter { it.isSale && it.isPending() }.forEach { t ->
            val age = (nowMs - t.effectiveBillDateMs()) / (24L * 60L * 60L * 1000L)
            when { age <= 30 -> a += t.udharAmount; age <= 60 -> b += t.udharAmount; else -> c += t.udharAmount }
        }
        Triple(a, b, c)
    }
    val owed = aging.first + aging.second + aging.third
    NeoCard(modifier.fillMaxWidth()) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            NeoRing(progress = progress, color = if (progress >= 1f) NeoMint else NeoSun, size = 92.dp, thickness = 10.dp) {
                Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                NeoOverline(tx("Aaj ka target", "Today's target"))
                Text(
                    text = if (goal > 0.0) tx("Normal din ka ${formatCompactInr(goal)}", "Normal day ${formatCompactInr(goal)}") else tx("Bikri shuru hote hi dikhega", "Shows once sales start"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textPrimary
                )
                if (owed > 0.5) {
                    NeoSegmentBar(
                        listOf(aging.first.toFloat() to NeoMint, aging.second.toFloat() to NeoSun, aging.third.toFloat() to NeoCoral),
                        Modifier.fillMaxWidth().height(8.dp)
                    )
                    Text(
                        text = tx("Udhar ${formatCompactInr(owed)}", "Credit ${formatCompactInr(owed)}") + if (aging.third > 0.5) tx("  \u2022  60+ din: ${formatCompactInr(aging.third)}", "  \u2022  60+ days: ${formatCompactInr(aging.third)}") else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary
                    )
                }
            }
        }
    }
}

/** A smooth line through the week's sales that draws itself from left to right. */
@Composable
fun NovaSparkline(values: List<Double>, color: Color, modifier: Modifier = Modifier) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(values) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(1200, delayMillis = 250, easing = FastOutSlowInEasing))
    }
    Canvas(modifier = modifier) {
        val pts = if (values.size >= 2) values else listOf(0.0, 0.0)
        val peak = (pts.maxOrNull() ?: 0.0).coerceAtLeast(1.0)
        val pad = 4.dp.toPx()
        val stepX = size.width / (pts.size - 1)
        fun yOf(v: Double): Float = size.height - pad - (v / peak).toFloat() * (size.height - pad * 2)
        val path = Path()
        var prevX = 0f
        var prevY = yOf(pts[0])
        path.moveTo(prevX, prevY)
        for (i in 1 until pts.size) {
            val x = i * stepX
            val y = yOf(pts[i])
            val midX = (prevX + x) / 2f
            path.cubicTo(midX, prevY, midX, y, x, y)
            prevX = x
            prevY = y
        }
        val measure = PathMeasure()
        measure.setPath(path, false)
        val drawn = Path()
        measure.getSegment(0f, measure.length * progress.value, drawn, true)
        drawPath(drawn, color = color, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
    }
}
