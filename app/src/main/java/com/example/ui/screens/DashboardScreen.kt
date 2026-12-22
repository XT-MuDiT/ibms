package com.example.ui.screens

import com.example.ui.util.tx
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.WarningAmber
import com.example.ui.neo.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CashbookEntry
import com.example.data.model.KhataParty
import com.example.data.model.Product
import com.example.data.model.RouteDay
import com.example.data.model.BusinessTransaction
import com.example.ui.components.CredElevatedCard
import com.example.ui.components.DashboardSkeletonView
import com.example.ui.components.JsonVectorAnimation
import com.example.ui.components.TrainingTipBanner
import com.example.ui.components.VicoMultiSeriesTrendChart
import com.example.ui.localization.Strings
import com.example.ui.theme.CredMonoLargeStyle
import com.example.ui.theme.CredMonoMediumStyle
import com.example.ui.theme.CredOverlineStyle
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.util.formatCompactInr
import com.example.ui.util.formatDateShort
import com.example.ui.util.formatInr
import com.example.ui.viewmodel.AiForecastUiState
import com.example.ui.viewmodel.DashboardPeriod
import com.example.ui.viewmodel.DashboardSummary

@Composable
fun DashboardScreen(
    shopName: String,
    activeOperatorName: String,
    isBoss: Boolean,
    isLoading: Boolean = false,
    trainingMode: Boolean,
    summary: DashboardSummary,
    products: List<Product>,
    cashbookEntries: List<CashbookEntry> = emptyList(),
    aiState: AiForecastUiState,
    strings: Strings,
    financeBankCount: Int = 0,
    financeCardCount: Int = 0,
    financeTotalLimit: Double = 0.0,
    shopDocCount: Int = 0,
    onSelectPeriod: (DashboardPeriod) -> Unit,
    onMarkDueBillPaid: (BusinessTransaction) -> Unit,
    onRunAiForecast: () -> Unit,
    onExportReportPdf: () -> Unit,
    onOpenStock: () -> Unit,
    onOpenCashbook: () -> Unit,
    onOpenSuppliers: () -> Unit,
    onOpenCustomers: () -> Unit,
    onOpenReports: () -> Unit,
    onOpenStaff: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenUnitTemplates: () -> Unit = {},
    onOpenShopDocuments: () -> Unit = {},
    onOpenInsights: () -> Unit = {},
    onOpenPaymentCollections: () -> Unit = {},
    onExportDesktopConsole: () -> Unit = {},
    onOpenSales: () -> Unit = {},
    onOpenPurchase: () -> Unit = {},
    onOpenCouponCounter: () -> Unit = {},
    onOpenStockExchange: () -> Unit = {},
    onOpenReturnNotes: () -> Unit = {},
    onOpenFinanceVault: () -> Unit = {},
    onOpenAiAssistant: () -> Unit = {},
    onOpenProduct: (Product) -> Unit,
    onOpenParty: (KhataParty) -> Unit,
    modifier: Modifier = Modifier
) {
    if (isLoading) {
        DashboardSkeletonView(modifier = modifier)
        return
    }

    val palette = LocalIbmsPalette.current
    val lowStockItems = products.filter { it.isLowStock }.sortedBy { it.stockTotalPieces }
    val profitMarginPct = if (summary.totalSales > 0.0) {
        ((summary.netProfit / summary.totalSales) * 100.0).coerceIn(-99.0, 99.0)
    } else 0.0
    val cashSharePct = if (summary.totalSales > 0.0) {
        ((summary.cashSalesTotal / summary.totalSales) * 100.0).coerceIn(0.0, 100.0).toInt()
    } else 0

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isTabletWide = maxWidth >= 600.dp
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("dashboard_screen"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (trainingMode) {
                item {
                    TrainingTipBanner(
                        visible = true,
                        text = "Command Deck shows live Sales & Profit velocity, 1-tap billing/returns, Bank & Credit Cards Vault, Cashbook, and today's suppliers."
                    )
                }
            }

            // 1. COMMAND DECK HERO CARD (Warm Obsidian + Mint Emerald + Gold Accent)
            item {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = Color.Transparent,
                    border = BorderStroke(
                        1.dp,
                        Brush.horizontalGradient(
                            listOf(
                                palette.mintInk.copy(alpha = 0.45f),
                                palette.goldAccent.copy(alpha = 0.35f)
                            )
                        )
                    ),
                    shadowElevation = if (palette.isDark) 6.dp else 12.dp,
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
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            // Top Shop Identity + Desktop Console & PDF Export Pills
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    JsonVectorAnimation(
                                        rawJsonRes = R.raw.anim_exchange_flow,
                                        size = 46.dp,
                                        contentDescription = "VyaparFlow Live Pulse"
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${if (isBoss) "COMMAND DECK" else "COUNTER MODE"} • ${activeOperatorName.uppercase()}",
                                            style = CredOverlineStyle.copy(fontSize = 9.sp),
                                            color = palette.goldAccent
                                        )
                                        Text(
                                            text = shopName.ifBlank { "My Wholesale Store" },
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Black,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (isBoss) {
                                        Surface(
                                            onClick = onExportDesktopConsole,
                                            color = Color.White.copy(alpha = 0.10f),
                                            shape = RoundedCornerShape(14.dp),
                                            border = BorderStroke(1.dp, palette.mintInk.copy(alpha = 0.35f)),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("dashboard_export_desktop_btn")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    Icons.Default.Computer,
                                                    contentDescription = "Export Desktop Console",
                                                    tint = Color(0xFF2AD39B),
                                                    modifier = Modifier.size(15.dp)
                                                )
                                                Text(
                                                    "PC App",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = Color.White
                                                )
                                            }
                                        }
                                    }
                                    Surface(
                                        onClick = onExportReportPdf,
                                        color = Color.White.copy(alpha = 0.10f),
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("dashboard_export_pdf_button")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.PictureAsPdf,
                                                contentDescription = "Export PDF",
                                                tint = Color(0xFF8FAE88),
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
                            }

                            // Period Segmented Pills (Daily | Weekly | Monthly)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                DashboardPeriod.entries.forEach { period ->
                                    val selected = summary.period == period
                                    Surface(
                                        onClick = { onSelectPeriod(period) },
                                        color = if (selected) Color(0xFF2AD39B) else Color.White.copy(alpha = 0.08f),
                                        shape = RoundedCornerShape(999.dp),
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) Color(0xFF2AD39B) else Color.White.copy(alpha = 0.14f)
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("period_chip_${period.name.lowercase()}")
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = when (period) {
                                                    DashboardPeriod.DAILY -> "Daily"
                                                    DashboardPeriod.WEEKLY -> "Weekly"
                                                    DashboardPeriod.MONTHLY -> "Monthly"
                                                },
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (selected) Color(0xFF07231A) else Color.White.copy(alpha = 0.88f)
                                            )
                                        }
                                    }
                                }
                            }

                            // Big Tabular Sales + Purchase + Net Profit Tri-Metric Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                HeroMetricTile(
                                    label = "SALES",
                                    value = formatCompactInr(summary.totalSales),
                                    accent = Color(0xFF2AD39B),
                                    modifier = Modifier.weight(1f)
                                )
                                HeroMetricTile(
                                    label = "PURCHASE",
                                    value = formatCompactInr(summary.totalPurchase),
                                    accent = Color(0xFF7DD3FC),
                                    modifier = Modifier.weight(1f)
                                )
                                if (isBoss) {
                                    HeroMetricTile(
                                        label = "PROFIT (${String.format("%.0f", profitMarginPct)}%)",
                                        value = formatCompactInr(summary.netProfit),
                                        accent = Color(0xFF8FAE88),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            // Cash vs Udhar Ratio Bar + Deep Analytics CTA
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        tx("Cash $cashSharePct% • Udhar ${100 - cashSharePct}% • ${summary.todayBillsCount} bills today", "Cash $cashSharePct% • Credit ${100 - cashSharePct}% • ${summary.todayBillsCount} bills today"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.82f)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(Color.White.copy(alpha = 0.16f))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth((cashSharePct / 100f).coerceIn(0.05f, 1f))
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(999.dp))
                                                .background(
                                                    Brush.horizontalGradient(
                                                        listOf(Color(0xFF2AD39B), Color(0xFF8FAE88))
                                                    )
                                                )
                                        )
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Surface(
                                    onClick = onOpenInsights,
                                    color = Color.White.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(999.dp),
                                    border = BorderStroke(1.dp, Color(0xFF2AD39B).copy(alpha = 0.4f)),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("home_open_insights_cta")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            "13 Charts",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                        Icon(
                                            Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = null,
                                            tint = Color(0xFF2AD39B),
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. 6-TILE PRIMARY ACTION MATRIX (New Sale, New Purchase, Coupon Counter, B2B Exchange, Cashbook, Return Notes)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "QUICK BILLING, COUPONS & RETURNS",
                        style = CredOverlineStyle,
                        color = palette.mintInk,
                        modifier = Modifier.padding(start = 2.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PrimaryActionTile(
                            title = "New Sale",
                            subtitle = "POS, Coupons & UPI QR",
                            accent = palette.mintInk,
                            icon = Icons.AutoMirrored.Filled.TrendingUp,
                            onClick = onOpenSales,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_action_sale")
                        )
                        PrimaryActionTile(
                            title = "New Purchase",
                            subtitle = "Stock in & Supplier bill",
                            accent = palette.accentBlue,
                            icon = Icons.Default.LocalShipping,
                            onClick = onOpenPurchase,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_action_purchase")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PrimaryActionTile(
                            title = "Coupon Counter",
                            subtitle = "Count & verify serials",
                            accent = palette.accentPurple,
                            icon = Icons.Default.ConfirmationNumber,
                            onClick = onOpenCouponCounter,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_action_coupons")
                        )
                        PrimaryActionTile(
                            title = "B2B Exchange",
                            subtitle = "Multi-item & Nil bill",
                            accent = palette.goldAccent,
                            painter = painterResource(id = R.drawable.ic_b2b_exchange),
                            onClick = onOpenStockExchange,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_action_exchange")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PrimaryActionTile(
                            title = "Smart Cashbook",
                            subtitle = "Gullak & route dues",
                            accent = palette.accentCyan,
                            icon = Icons.Default.AccountBalanceWallet,
                            onClick = onOpenCashbook,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_action_cashbook")
                        )
                        PrimaryActionTile(
                            title = "Return Notes",
                            subtitle = "Credit & Debit Notes",
                            accent = palette.accentRose,
                            painter = painterResource(id = R.drawable.ic_credit_note),
                            onClick = onOpenReturnNotes,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_action_returns")
                        )
                    }
                }
            }

            // 3. LIVE 7-DAY REVENUE & PROFIT VICO CHART RIGHT ON HOME
            item {
                VicoMultiSeriesTrendChart(
                    points = summary.chartPoints,
                    title = "REVENUE & PROFIT VELOCITY",
                    subtitle = "Drag across chart to inspect exact ₹"
                )
            }

            // 4. DIRECT BANK & CREDIT CARDS VAULT SPOTLIGHT + AI ADVISOR SPOTLIGHT
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (isBoss) {
                        val vaultBg = if (palette.isDark) {
                            Brush.linearGradient(
                                listOf(Color(0xFF0A0D14), Color(0xFF141824), Color(0xFF1E1912))
                            )
                        } else {
                            Brush.linearGradient(
                                listOf(Color(0xFFEEF4FF), Color(0xFFF3EEFF), Color(0xFFFFF8EC))
                            )
                        }
                        val vaultTitleColor = if (palette.isDark) Color.White else palette.textPrimary
                        val vaultSubColor = if (palette.isDark) Color(0xFFB8C4D8) else palette.textSecondary
                        Surface(
                            onClick = onOpenFinanceVault,
                            shape = RoundedCornerShape(22.dp),
                            color = Color.Transparent,
                            border = BorderStroke(
                                1.dp,
                                if (palette.isDark) palette.goldAccent.copy(alpha = 0.45f)
                                else palette.accentPurple.copy(alpha = 0.28f)
                            ),
                            shadowElevation = if (palette.isDark) 4.dp else 8.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_bank_cards_spotlight")
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(vaultBg)
                                    .padding(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Surface(
                                        color = palette.goldAccent.copy(alpha = if (palette.isDark) 0.16f else 0.14f),
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, palette.goldAccent.copy(alpha = 0.35f)),
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                painter = painterResource(id = R.drawable.ic_vault_card_chip),
                                                contentDescription = "Bank and Credit Cards Vault",
                                                tint = Color.Unspecified,
                                                modifier = Modifier.size(32.dp)
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "BOSS BANK & CREDIT CARDS VAULT",
                                            style = CredOverlineStyle.copy(fontSize = 9.sp),
                                            color = palette.goldAccent
                                        )
                                        Text(
                                            text = if (financeBankCount + financeCardCount == 0) {
                                                "Save Bank A/C, Cards, CVV & Limit"
                                            } else {
                                                "$financeBankCount Banks • $financeCardCount Cards • $shopDocCount Papers"
                                            },
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Black,
                                            color = vaultTitleColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (financeTotalLimit > 0.0) {
                                                "Total Credit Limit: ${formatInr(financeTotalLimit)} • PIN Protected"
                                            } else {
                                                "Instant 1-tap Share Bank A/C & Boss PIN lock"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = vaultSubColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Surface(
                                        color = if (palette.isDark) palette.goldAccent else palette.accentPurple,
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            text = "Open",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (palette.isDark) Color(0xFF1F1606) else Color.White,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Gemini AI Business Advisor Spotlight
                    CredElevatedCard(
                        onClick = onOpenAiAssistant,
                        borderColor = palette.mintInk.copy(alpha = 0.4f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_ai_advisor_spotlight")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            JsonVectorAnimation(
                                rawJsonRes = R.raw.anim_vault_orbit,
                                size = 46.dp,
                                contentDescription = "AI Shop Advisor"
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "LIVE AI BUSINESS ADVISOR",
                                    style = CredOverlineStyle.copy(fontSize = 9.sp),
                                    color = palette.mintInk
                                )
                                Text(
                                    text = "Ask about profit, fast sellers, udhar or stock",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                color = palette.accentPurple,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        "Ask AI",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. LIVE CASHBOOK (GULLAK) PULSE
            item {
                CredElevatedCard(
                    onClick = onOpenCashbook,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_cashbook_card")
                ) {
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
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            Brush.linearGradient(
                                                listOf(palette.accentPurple, Color(0xFF0E7490))
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.AccountBalanceWallet,
                                        contentDescription = "Cashbook",
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        "LIVE CASHBOOK • GULLAK",
                                        style = CredOverlineStyle,
                                        color = palette.mintInk
                                    )
                                    Text(
                                        formatInr(summary.cashInHand),
                                        style = CredMonoLargeStyle.copy(fontSize = 23.sp),
                                        fontWeight = FontWeight.Black,
                                        color = palette.textPrimary
                                    )
                                }
                            }

                            Surface(
                                onClick = onOpenCashbook,
                                color = palette.mintInk.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, palette.mintInk.copy(alpha = 0.35f)),
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Add,
                                        contentDescription = null,
                                        tint = palette.mintInk,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        "Entry",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = palette.mintInk
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = palette.mintInk.copy(alpha = if (palette.isDark) 0.14f else 0.09f),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                    Text("TODAY IN (+)", style = CredOverlineStyle.copy(fontSize = 9.sp), color = palette.mintInk)
                                    Text(
                                        formatInr(summary.todayCashIn),
                                        style = CredMonoMediumStyle,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = palette.mintInk
                                    )
                                }
                            }
                            Surface(
                                color = palette.accentRose.copy(alpha = if (palette.isDark) 0.14f else 0.09f),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                    Text("TODAY OUT (−)", style = CredOverlineStyle.copy(fontSize = 9.sp), color = palette.accentRose)
                                    Text(
                                        formatInr(summary.todayCashOut),
                                        style = CredMonoMediumStyle,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = palette.accentRose
                                    )
                                }
                            }
                        }

                        if (cashbookEntries.isNotEmpty()) {
                            HorizontalDivider(color = palette.border.copy(alpha = 0.7f))
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                cashbookEntries.take(2).forEach { entry ->
                                    val isIn = entry.type.equals("IN", ignoreCase = true)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(7.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isIn) palette.mintInk else palette.accentRose)
                                            )
                                            Text(
                                                text = entry.note.ifBlank { entry.category },
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = palette.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = "${if (isIn) "+" else "-"}${formatCompactInr(entry.amount)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isIn) palette.mintInk else palette.accentRose
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 6. ADAPTIVE BENTO KPI GRID (Stock, Receivable, Payable, Low Stock)
            item {
                if (isTabletWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BentoKpiTile(
                            overline = "TOTAL STOCK",
                            value = formatCompactInr(summary.totalStockValue),
                            subtitle = "${products.size} SKUs in catalog",
                            icon = Icons.Default.Inventory2,
                            accent = palette.mintInk,
                            onClick = onOpenStock,
                            modifier = Modifier.weight(1f).testTag("kpi_total_stock")
                        )
                        BentoKpiTile(
                            overline = "RECEIVABLE",
                            value = formatCompactInr(summary.totalReceivable),
                            subtitle = tx("Lene Baaki (Customers)", "Receivable (Customers)"),
                            icon = Icons.AutoMirrored.Filled.TrendingUp,
                            accent = palette.accentBlue,
                            onClick = onOpenCustomers,
                            modifier = Modifier.weight(1f).testTag("kpi_receivable")
                        )
                        BentoKpiTile(
                            overline = "PAYABLE",
                            value = formatCompactInr(summary.totalPayable),
                            subtitle = tx("Dene Baaki (Suppliers)", "Payable (Suppliers)"),
                            icon = Icons.Default.LocalShipping,
                            accent = palette.goldAccent,
                            onClick = onOpenSuppliers,
                            modifier = Modifier.weight(1f).testTag("kpi_payable")
                        )
                        BentoKpiTile(
                            overline = "LOW STOCK",
                            value = "${summary.lowStockCount} SKUs",
                            subtitle = if (summary.lowStockCount > 0) "Needs restock soon" else "All stock healthy",
                            icon = Icons.Default.WarningAmber,
                            accent = if (summary.lowStockCount > 0) palette.goldAccent else palette.mintInk,
                            onClick = onOpenStock,
                            modifier = Modifier.weight(1f).testTag("kpi_low_stock")
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            BentoKpiTile(
                                overline = "TOTAL STOCK",
                                value = formatCompactInr(summary.totalStockValue),
                                subtitle = "${products.size} SKUs in catalog",
                                icon = Icons.Default.Inventory2,
                                accent = palette.mintInk,
                                onClick = onOpenStock,
                                modifier = Modifier.weight(1f).testTag("kpi_total_stock")
                            )
                            BentoKpiTile(
                                overline = "RECEIVABLE",
                                value = formatCompactInr(summary.totalReceivable),
                                subtitle = tx("Lene Baaki (Customers)", "Receivable (Customers)"),
                                icon = Icons.AutoMirrored.Filled.TrendingUp,
                                accent = palette.accentBlue,
                                onClick = onOpenCustomers,
                                modifier = Modifier.weight(1f).testTag("kpi_receivable")
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            BentoKpiTile(
                                overline = "PAYABLE",
                                value = formatCompactInr(summary.totalPayable),
                                subtitle = tx("Dene Baaki (Suppliers)", "Payable (Suppliers)"),
                                icon = Icons.Default.LocalShipping,
                                accent = palette.goldAccent,
                                onClick = onOpenSuppliers,
                                modifier = Modifier.weight(1f).testTag("kpi_payable")
                            )
                            BentoKpiTile(
                                overline = "LOW STOCK",
                                value = "${summary.lowStockCount} SKUs",
                                subtitle = if (summary.lowStockCount > 0) "Needs restock soon" else "All stock healthy",
                                icon = Icons.Default.WarningAmber,
                                accent = if (summary.lowStockCount > 0) palette.goldAccent else palette.mintInk,
                                onClick = onOpenStock,
                                modifier = Modifier.weight(1f).testTag("kpi_low_stock")
                            )
                        }
                    }
                }
            }

            // 7. TODAY'S SUPPLIERS & PENDING BILL / CHEQUE SCHEDULE
            item {
                val todayName = RouteDay.fromCode(RouteDay.todayCode()).labelEn
                CredElevatedCard(modifier = Modifier.testTag("home_arriving_suppliers_card")) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    "TODAY'S SUPPLIERS • ${todayName.uppercase()}",
                                    style = CredOverlineStyle,
                                    color = palette.goldAccent
                                )
                                Text(
                                    "Arriving Route & Pending Dues",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = palette.textPrimary
                                )
                            }
                            Surface(
                                color = palette.goldAccent.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    "${summary.todayRouteSuppliers.size + summary.todayDueAlerts.size}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = palette.goldAccent,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        if (summary.todayRouteSuppliers.isEmpty() && summary.todayDueAlerts.isEmpty()) {
                            Surface(
                                color = palette.cardMuted,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = palette.mintInk,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        "No suppliers scheduled for $todayName and zero overdue supplier bills.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textSecondary
                                    )
                                }
                            }
                        } else {
                            summary.todayRouteSuppliers.forEach { supplier ->
                                Surface(
                                    onClick = { onOpenParty(supplier) },
                                    color = palette.cardMuted,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, palette.border),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Surface(
                                                color = palette.goldAccent.copy(alpha = 0.16f),
                                                shape = CircleShape,
                                                modifier = Modifier.size(36.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        Icons.Default.LocalShipping,
                                                        contentDescription = null,
                                                        tint = palette.goldAccent,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                            Column {
                                                Text(
                                                    supplier.name,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = palette.textPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    "Arriving Today • ${supplier.phone.ifBlank { "Tap ledger" }}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = palette.textSecondary
                                                )
                                            }
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                if (supplier.balance > 0.5) formatInr(supplier.balance) else "Settled",
                                                style = CredMonoMediumStyle,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (supplier.balance > 0.5) palette.accentRose else palette.mintInk
                                            )
                                            Text(
                                                if (supplier.balance > 0.5) tx("Dena Baaki", "Payable") else "₹0 Due",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = palette.textSecondary
                                            )
                                        }
                                    }
                                }
                            }

                            summary.todayDueAlerts.take(6).forEach { alert ->
                                val isChq = alert.isCheque
                                val cardAccent = if (isChq) palette.goldAccent else palette.accentRose
                                Surface(
                                    color = cardAccent.copy(alpha = if (palette.isDark) 0.14f else 0.08f),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, cardAccent.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                if (isChq) {
                                                    Surface(
                                                        color = palette.goldAccent.copy(alpha = 0.22f),
                                                        shape = RoundedCornerShape(6.dp)
                                                    ) {
                                                        Text(
                                                            "CHEQUE",
                                                            style = CredOverlineStyle,
                                                            color = palette.goldAccent,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                                Text(
                                                    alert.transaction.partyName,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = palette.textPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Text(
                                                text = if (isChq) {
                                                    "${alert.transaction.note.ifBlank { "Bill ${alert.transaction.billNumber}" }} • Clear ${formatDateShort(alert.transaction.effectiveDueDateMs())} • ${formatInr(alert.transaction.udharAmount)}"
                                                } else {
                                                    tx("Bill ${alert.transaction.billNumber} • Due ${formatDateShort(alert.transaction.dueDateMs)} • Baaki ${formatInr(alert.transaction.udharAmount)}", "Bill ${alert.transaction.billNumber} • Due ${formatDateShort(alert.transaction.dueDateMs)} • Pending ${formatInr(alert.transaction.udharAmount)}")
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = cardAccent
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Button(
                                            onClick = { onMarkDueBillPaid(alert.transaction) },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = palette.accentPurple,
                                                contentColor = Color.White
                                            ),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.testTag(if (isChq) "clear_cheque_alert_btn" else "pay_due_alert_btn")
                                        ) {
                                            Text(
                                                if (isChq) "Clear" else "Pay",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 8. LOW STOCK PRIORITY ALERT STRIP
            if (lowStockItems.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "LOW STOCK ALERTS (${lowStockItems.size})",
                                style = CredOverlineStyle,
                                color = palette.goldAccent
                            )
                            Surface(
                                onClick = onOpenStock,
                                color = palette.goldAccent.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    "View All",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = palette.goldAccent,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(lowStockItems.take(8), key = { it.id }) { prod ->
                                CredElevatedCard(
                                    onClick = { onOpenProduct(prod) },
                                    borderColor = palette.goldAccent.copy(alpha = 0.45f),
                                    modifier = Modifier.width(196.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                color = palette.goldAccent.copy(alpha = 0.16f),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text(
                                                    "#${prod.itemCode}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = palette.goldAccent,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                )
                                            }
                                            Text(
                                                "LOW",
                                                style = CredOverlineStyle.copy(fontSize = 8.sp),
                                                color = palette.accentRose
                                            )
                                        }
                                        Text(
                                            prod.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = palette.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            prod.formatStockBreakdown(),
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.accentRose,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 9. COMPACT WORKSPACE DOCK (Secondary shortcuts)
            item {
                CredElevatedCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("WORKSPACE MODULES", style = CredOverlineStyle, color = palette.mintInk)
                        val shortcuts = buildList {
                            add(Triple("Stock", Icons.Default.Inventory2, palette.mintInk to onOpenStock))
                            add(Triple("Customers", Icons.Default.Groups, palette.accentBlue to onOpenCustomers))
                            add(Triple("Suppliers", Icons.Default.LocalShipping, palette.goldAccent to onOpenSuppliers))
                            add(Triple("UPI QR", Icons.Default.QrCode2, palette.mintInk to onOpenPaymentCollections))
                            add(Triple("Reports", Icons.Default.Assessment, palette.accentCyan to onOpenReports))
                            add(Triple("Units", Icons.Default.Straighten, palette.goldAccent to onOpenUnitTemplates))
                            add(Triple("Bills", Icons.Default.History, palette.accentBlue to onOpenHistory))
                            if (isBoss) {
                                add(Triple("Papers", Icons.Default.FolderSpecial, palette.accentRose to onOpenShopDocuments))
                            }
                        }
                        shortcuts.chunked(4).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowItems.forEach { (label, icon, pair) ->
                                    val (tint, action) = pair
                                    Surface(
                                        onClick = action,
                                        color = tint.copy(alpha = if (palette.isDark) 0.12f else 0.08f),
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(1.dp, tint.copy(alpha = 0.22f)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 64.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
                                            Text(
                                                label,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                fontWeight = FontWeight.Bold,
                                                color = palette.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                                repeat(4 - rowItems.size) {
                                    Spacer(Modifier.weight(1f))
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
private fun HeroMetricTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.White.copy(alpha = 0.07f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.34f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = label,
                style = CredOverlineStyle.copy(fontSize = 8.sp),
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = CredMonoMediumStyle.copy(fontSize = 15.sp),
                fontWeight = FontWeight.Black,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BentoKpiTile(
    overline: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    CredElevatedCard(
        onClick = onClick,
        borderColor = accent.copy(alpha = if (palette.isDark) 0.32f else 0.22f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    overline,
                    style = CredOverlineStyle.copy(fontSize = 9.sp),
                    color = accent,
                    fontWeight = FontWeight.ExtraBold
                )
                Surface(
                    color = accent.copy(alpha = if (palette.isDark) 0.20f else 0.12f),
                    shape = CircleShape,
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                    }
                }
            }
            Text(
                value,
                style = CredMonoMediumStyle.copy(fontSize = 18.sp),
                fontWeight = FontWeight.Black,
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PrimaryActionTile(
    title: String,
    subtitle: String,
    accent: Color,
    icon: ImageVector? = null,
    painter: Painter? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    CredElevatedCard(
        onClick = onClick,
        borderColor = accent.copy(alpha = if (palette.isDark) 0.34f else 0.26f),
        modifier = modifier.heightIn(min = 76.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                color = accent.copy(alpha = if (palette.isDark) 0.20f else 0.12f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (painter != null) {
                        Icon(
                            painter = painter,
                            contentDescription = title,
                            tint = accent,
                            modifier = Modifier.size(22.dp)
                        )
                    } else if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = accent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
