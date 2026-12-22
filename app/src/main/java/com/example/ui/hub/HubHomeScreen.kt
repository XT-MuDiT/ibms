package com.example.ui.hub

import com.example.ui.util.tx
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.width
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.BusinessTransaction
import com.example.data.model.KhataParty
import com.example.data.model.Product
import com.example.ui.brand.BrandSignature
import com.example.ui.neo.NeoAvatar
import com.example.ui.neo.NeoBarChart
import com.example.ui.neo.NeoCard
import com.example.ui.neo.NeoHeroCard
import com.example.ui.neo.NeoOverline
import com.example.ui.neo.NeoPill
import com.example.ui.neo.NeoPoint
import com.example.ui.neo.NeoSparkline
import com.example.ui.neo.neoPressable
import com.example.ui.neo.neoRise
import com.example.ui.nova.GoalAndAgingCard
import com.example.ui.nova.HeroStat
import com.example.ui.nova.RecentBillRow
import com.example.ui.nova.novaStringsFor
import com.example.ui.nova.rememberCountUp
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.NeoAmountHuge
import com.example.ui.theme.NeoAmountLarge
import com.example.ui.theme.NeoCoral
import com.example.ui.theme.NeoMint
import com.example.ui.theme.NeoOnSun
import com.example.ui.theme.NeoSky
import com.example.ui.theme.NeoSun
import com.example.ui.theme.NeoViolet
import com.example.ui.theme.NovaBodyFamily
import com.example.ui.theme.NovaDisplayFamily
import com.example.ui.theme.neoInk
import com.example.ui.util.formatCompactInr
import com.example.ui.util.formatInr
import com.example.ui.viewmodel.DashboardPeriod
import com.example.ui.viewmodel.DashboardSummary
import kotlinx.coroutines.delay

private data class HubAlert(val dot: Color, val title: String, val sub: String, val onClick: () -> Unit)

private fun searchHints() = listOf(
    tx("Search karo: product, party, bill…", "Search: product, party, bill…"),
    tx("‘Ramesh’ ya mobile number dhundo", "Find ‘Ramesh’ or a mobile number"),
    tx("‘Atta’ ya item code dhundo", "Find ‘Atta’ or an item code"),
    tx("‘PIN’, ‘printer’, ‘theme’ dhundo", "Find ‘PIN’, ‘printer’, ‘theme’"),
    tx("Bill number se bill kholo", "Open a bill by its number")
)

/**
 * The super-app home. No bottom bar: a pinned top row (drawer key + search), then the day at a glance,
 * the user's shortcuts and every feature grouped into sections. The big + key floats above it (MainActivity).
 */
@Composable
fun HubHomeScreen(
    shopName: String,
    shopInitials: String,
    operatorName: String,
    roleLabel: String,
    isBoss: Boolean,
    trainingMode: Boolean,
    language: AppLanguage,
    summary: DashboardSummary,
    transactions: List<BusinessTransaction>,
    parties: List<KhataParty>,
    favourites: List<HubTile>,
    sections: List<HubSection>,
    scrollState: ScrollState,
    onOpenDrawer: () -> Unit,
    onOpenSearch: () -> Unit,
    onEditShortcuts: () -> Unit,
    onPinTile: (HubTile) -> Unit,
    onRemind: (KhataParty) -> Unit,
    onOpenParty: (KhataParty) -> Unit,
    onMarkDueBillPaid: (BusinessTransaction) -> Unit,
    onOpenProduct: (Product) -> Unit,
    onOpenHistory: () -> Unit,
    onOpenBill: (BusinessTransaction) -> Unit,
    onOpenCustomers: () -> Unit,
    onOpenSuppliers: () -> Unit,
    onOpenStock: () -> Unit,
    onOpenStaff: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = novaStringsFor(language)
    val palette = LocalIbmsPalette.current
    val recent = remember(transactions) { transactions.sortedByDescending { it.effectiveBillDateMs() }.take(4) }
    val weekPoints = remember(summary.chartPoints) { summary.chartPoints.takeLast(7) }
    val debtors = remember(parties) {
        parties.filter { it.partyType == "CUSTOMER" && it.balance > 0.5 }.sortedByDescending { it.balance }.take(3)
    }
    val dueRows = remember(summary.todayDueAlerts) { summary.todayDueAlerts.filter { it.isDueOrOverdue }.take(3) }
    var confirmPay by remember { mutableStateOf<BusinessTransaction?>(null) }

    val barShade by animateFloatAsState(
        targetValue = if (scrollState.value > 8) 1f else 0f,
        animationSpec = tween(220),
        label = "hub_topbar_shade"
    )

    Box(modifier.fillMaxSize().testTag("hub_home")) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp)
        ) {
            // Space for the pinned top row.
            Spacer(Modifier.statusBarsPadding().height(74.dp))

            // ---- Greeting ----
            Row(Modifier.fillMaxWidth().neoRise(0), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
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
                        fontSize = 22.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                NeoPill(if (isBoss) tx("MALIK", "OWNER") else roleLabel, if (isBoss) NeoSun else NeoSky)
            }
            if (trainingMode) {
                Spacer(Modifier.height(10.dp))
                NeoPill(s.trainingOn, NeoViolet)
            }
            Spacer(Modifier.height(14.dp))

            // ---- The shop card: today's sales on a premium black card ----
            val todaySales = rememberCountUp(summary.todaySalesTotal)
            ShopCard(
                shopName = shopName,
                overline = s.salesToday,
                amount = formatInr(todaySales),
                billsText = "${s.bills} ${summary.todayBillsCount}",
                points = weekPoints.map { it.sales.toFloat() },
                onClick = onOpenHistory,
                modifier = Modifier.fillMaxWidth().neoRise(1)
            )
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth().neoRise(1), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCell(s.profit, formatCompactInr(summary.todayProfitTotal), Modifier.weight(1f))
                StatCell(s.cashInHand, formatCompactInr(summary.cashInHand), Modifier.weight(1f))
                StatCell(s.fStock, formatCompactInr(summary.totalStockValue), Modifier.weight(1f))
            }
            Spacer(Modifier.height(22.dp))

            // ---- Shortcuts ----
            HubFavouritesCard(tiles = favourites, onEdit = onEditShortcuts, modifier = Modifier.neoRise(2))
            Spacer(Modifier.height(14.dp))

            // ---- Lena / Dena ----
            Row(Modifier.fillMaxWidth().neoRise(3), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MoneyCard(
                    overline = s.toReceive,
                    amount = formatCompactInr(summary.totalReceivable),
                    note = s.partiesNote,
                    amountColor = palette.accentEmerald,
                    art = { com.example.ui.brand.ArtLedger(64.dp) },
                    onClick = onOpenCustomers,
                    modifier = Modifier.weight(1f)
                )
                MoneyCard(
                    overline = s.toPay,
                    amount = formatCompactInr(summary.totalPayable),
                    note = s.suppliersNote,
                    amountColor = palette.accentRose,
                    art = { com.example.ui.brand.ArtTruck(64.dp) },
                    onClick = onOpenSuppliers,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(22.dp))

            // ---- Needs attention (only when something does) ----
            val alerts = buildList<HubAlert> {
                if (summary.lowStockCount > 0) add(HubAlert(palette.accentRose, s.lowStock(summary.lowStockCount), s.lowStockSub, onOpenStock))
                if (summary.todayDueAlerts.isNotEmpty()) add(HubAlert(NeoSun, s.dueBills(summary.todayDueAlerts.size), s.dueBillsSub, onOpenSuppliers))
                if (isBoss && summary.pendingStaffCount > 0) add(HubAlert(palette.accentBlue, s.staffPending(summary.pendingStaffCount), s.staffPendingSub, onOpenStaff))
            }
            if (alerts.isNotEmpty()) {
                NeoCard(modifier = Modifier.fillMaxWidth().neoRise(4), glow = NeoCoral) {
                    Text(
                        s.attention,
                        color = palette.textPrimary,
                        fontFamily = NovaDisplayFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        modifier = Modifier.padding(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 4.dp)
                    )
                    alerts.forEach { alert ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(role = Role.Button, onClick = alert.onClick)
                                .padding(horizontal = 16.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(Modifier.size(10.dp).clip(CircleShape).background(alert.dot))
                            Column(Modifier.weight(1f)) {
                                Text(alert.title, color = palette.textPrimary, fontFamily = NovaBodyFamily, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                                Text(alert.sub, color = palette.textSecondary, fontFamily = NovaBodyFamily, fontSize = 13.sp)
                            }
                            Text("›", color = palette.textSecondary, fontSize = 22.sp)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                }
                Spacer(Modifier.height(14.dp))
            }

            // ---- Every feature, grouped ----
            sections.forEachIndexed { i, section ->
                if (section.tiles.isNotEmpty()) {
                    HubSectionCard(section = section, index = 5 + i, onLongPress = onPinTile)
                    Spacer(Modifier.height(14.dp))
                }
            }

            // ---- Today's goal and the age of money owed ----
            GoalAndAgingCard(summary = summary, weekPoints = weekPoints, transactions = transactions)
            Spacer(Modifier.height(14.dp))

            // ---- Vasooli ----
            if (debtors.isNotEmpty()) {
                NeoCard(modifier = Modifier.fillMaxWidth()) {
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
                            Column(Modifier.weight(1f)) {
                                Text(party.name, color = palette.textPrimary, fontFamily = NovaBodyFamily, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(formatInr(party.balance), color = palette.accentEmerald, fontFamily = NovaDisplayFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1)
                            }
                            Text(
                                text = s.remind,
                                color = palette.canvas,
                                fontFamily = NovaBodyFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(palette.textPrimary)
                                    .neoPressable(scaleTo = 0.94f) { onRemind(party) }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                }
                Spacer(Modifier.height(14.dp))
            }

            // ---- Supplier bills due today ----
            if (dueRows.isNotEmpty()) {
                NeoCard(modifier = Modifier.fillMaxWidth()) {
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
                            Column(Modifier.weight(1f)) {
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
                                    .neoPressable(scaleTo = 0.94f) { confirmPay = txn }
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
                Text(s.topSellers, color = palette.textPrimary, fontFamily = NovaDisplayFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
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
                                .neoPressable(scaleTo = 0.95f) { onOpenProduct(product) }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
            }

            // ---- This week ----
            NeoCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            if (summary.period == DashboardPeriod.WEEKLY) s.recentSales else s.recentTrend,
                            color = palette.textPrimary,
                            fontFamily = NovaDisplayFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                        Text(formatCompactInr(weekPoints.sumOf { it.sales }), color = palette.textSecondary, fontFamily = NovaBodyFamily, fontSize = 13.sp)
                    }
                    Spacer(Modifier.height(14.dp))
                    NeoBarChart(
                        bars = weekPoints.map { NeoPoint(it.label.take(3), it.sales.toFloat()) },
                        color = palette.textPrimary,
                        modifier = Modifier.fillMaxWidth().height(160.dp),
                        valueFormat = { formatCompactInr(it.toDouble()) }
                    )
                }
            }
            Spacer(Modifier.height(20.dp))

            // ---- Recent bills ----
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(s.recentBills, color = palette.textPrimary, fontFamily = NovaDisplayFamily, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                Text(
                    s.seeAll,
                    color = neoInk(NeoSun),
                    fontFamily = NovaBodyFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    modifier = Modifier.clickable(role = Role.Button, onClick = onOpenHistory).padding(vertical = 8.dp)
                )
            }
            if (recent.isEmpty()) {
                NeoCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth().padding(18.dp)) {
                        Text(s.noBills, color = palette.textPrimary, fontFamily = NovaBodyFamily, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        Text(s.noBillsSub, color = palette.textSecondary, fontFamily = NovaBodyFamily, fontSize = 13.sp)
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    recent.forEach { txn ->
                        RecentBillRow(txn, s.paid, s.due, s.purchaseTag) { onOpenBill(txn) }
                    }
                }
            }

            Spacer(Modifier.height(28.dp))
            HorizontalDivider(color = palette.border)
            Spacer(Modifier.height(18.dp))
            BrandSignature()
            // Room for the floating + key.
            Spacer(Modifier.height(140.dp))
        }

        // ---- Pinned top row: drawer key + search ----
        HubTopBar(
            shopInitials = shopInitials,
            shade = barShade,
            onOpenDrawer = onOpenDrawer,
            onOpenSearch = onOpenSearch
        )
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

/** Avatar key that opens the drawer, and a search pill whose hint cycles through examples. */
@Composable
private fun HubTopBar(
    shopInitials: String,
    shade: Float,
    onOpenDrawer: () -> Unit,
    onOpenSearch: () -> Unit
) {
    val palette = LocalIbmsPalette.current
    var hintIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(2600)
            hintIndex = (hintIndex + 1) % searchHints().size
        }
    }
    Box(
        Modifier
            .fillMaxWidth()
            .graphicsLayer { shadowElevation = 10f * shade }
            .background(palette.canvas.copy(alpha = 0.97f * shade))
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("hub_top_bar")
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                Modifier
                    .size(50.dp)
                    .neoPressable(scaleTo = 0.9f, onClick = onOpenDrawer)
                    .testTag("hub_open_drawer")
            ) {
                Box(
                    Modifier
                        .size(46.dp)
                        .shadow(6.dp, RoundedCornerShape(16.dp), clip = false, ambientColor = NeoSun.copy(alpha = 0.4f), spotColor = NeoSun.copy(alpha = 0.5f))
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFFC4D6B9), Color(0xFFD9A54A)))),
                    contentAlignment = Alignment.Center
                ) {
                    Text(shopInitials, color = NeoOnSun, fontFamily = NovaDisplayFamily, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                }
                Box(
                    Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 2.dp, y = 2.dp)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(palette.textPrimary)
                        .border(2.dp, palette.canvas, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Menu, contentDescription = "Menu", tint = palette.canvas, modifier = Modifier.size(12.dp))
                }
            }
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(palette.card)
                    .border(1.dp, palette.border, RoundedCornerShape(24.dp))
                    .neoPressable(scaleTo = 0.985f, onClick = onOpenSearch)
                    .padding(horizontal = 14.dp)
                    .testTag("hub_search_pill"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Default.Search, contentDescription = null, tint = neoInk(NeoSun), modifier = Modifier.size(20.dp))
                AnimatedContent(
                    targetState = hintIndex,
                    transitionSpec = {
                        (slideInVertically(tween(320)) { it } + fadeIn(tween(320)))
                            .togetherWith(slideOutVertically(tween(260)) { -it } + fadeOut(tween(200)))
                    },
                    label = "hub_search_hint"
                ) { idx ->
                    Text(
                        text = searchHints()[idx],
                        color = palette.textSecondary,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/** Formats a money badge for a tile: "₹1.8L" style, or null when there is nothing to show. */
fun hubMoneyBadge(amount: Double): String? = if (amount >= 1.0) formatCompactInr(amount) else null


/** Premium black card: shop name, a chip, today's sales and the week's line, with fine engraved lines. */
@Composable
private fun ShopCard(
    shopName: String,
    overline: String,
    amount: String,
    billsText: String,
    points: List<Float>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(26.dp)
    Box(
        modifier
            .height(214.dp)
            .clip(shape)
            .background(Brush.linearGradient(listOf(Color(0xFF20231D), Color(0xFF111210), Color(0xFF0A0A0A)), start = Offset.Zero, end = Offset(1100f, 700f)))
            .drawBehind {
                // engraved guilloche-style lines, very faint
                val step = 14.dp.toPx()
                var x = -size.height
                while (x < size.width) {
                    drawLine(Color.White.copy(alpha = 0.035f), Offset(x, size.height), Offset(x + size.height, 0f), strokeWidth = 1f)
                    x += step
                }
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0x33789575), Color.Transparent), center = Offset(size.width, 0f), radius = size.width * 0.8f),
                    radius = size.width * 0.8f,
                    center = Offset(size.width, 0f)
                )
            }
            .border(1.dp, Color.White.copy(alpha = 0.09f), shape)
            .neoPressable(scaleTo = 0.985f, onClick = onClick)
            .testTag("hub_shop_card")
    ) {
        Column(Modifier.fillMaxSize().padding(22.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    shopName.uppercase(),
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                com.example.ui.brand.ArtCardChip(34.dp)
            }
            Spacer(Modifier.weight(1f))
            Text(overline.uppercase(), color = Color(0xFFA9BE9F), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
            Text(amount, style = NeoAmountHuge, color = Color.White, maxLines = 1)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(billsText.lowercase(), color = Color.White.copy(alpha = 0.55f), fontSize = 12.sp, modifier = Modifier.weight(1f))
                if (points.size >= 2) {
                    NeoSparkline(values = points, color = Color(0xFFA9BE9F), modifier = Modifier.width(140.dp).height(34.dp))
                }
            }
        }
    }
}

@Composable
private fun StatCell(label: String, value: String, modifier: Modifier = Modifier) {
    val palette = LocalIbmsPalette.current
    Column(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .border(1.dp, palette.border, RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Text(label.uppercase(), color = palette.textSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp, maxLines = 1)
        Spacer(Modifier.height(4.dp))
        Text(value, color = palette.textPrimary, fontFamily = NovaDisplayFamily, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, maxLines = 1)
    }
}

@Composable
private fun MoneyCard(
    overline: String,
    amount: String,
    note: String,
    amountColor: Color,
    art: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    NeoCard(modifier = modifier, onClick = onClick) {
        Column(Modifier.padding(16.dp)) {
            Box(Modifier.fillMaxWidth()) {
                Box(Modifier.align(Alignment.TopEnd)) { art() }
                Column(Modifier.padding(top = 60.dp)) {
                    Text(overline.uppercase(), color = palette.textSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp, maxLines = 1)
                    Spacer(Modifier.height(4.dp))
                    Text(amount, style = NeoAmountLarge, color = amountColor, maxLines = 1)
                    Text(note, color = palette.textSecondary, fontFamily = NovaBodyFamily, fontSize = 12.sp, maxLines = 1)
                }
            }
        }
    }
}
