package com.example.ui.shots

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.data.model.AppLanguage
import com.example.data.model.BusinessTransaction
import com.example.data.model.KhataParty
import com.example.data.model.Product
import com.example.ui.localization.stringsFor
import com.example.data.model.StaffMember
import com.example.ui.nova.NovaBottomBar
import com.example.ui.nova.NovaMoreScreen
import com.example.ui.screens.NeoStockScreen
import com.example.ui.screens.OperatorPortalScreen
import com.example.ui.screens.PendingVerificationScreen
import com.example.ui.neo.NeoPinPad
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import com.example.ui.neo.NeoHeroCard
import com.example.ui.nova.NovaHomeScreen
import com.example.ui.nova.NovaTab
import com.example.ui.nova.novaStringsFor
import com.example.ui.screens.NeoInsightsScreen
import com.example.ui.screens.NeoPartyBookScreen
import com.example.ui.viewmodel.AiForecastUiState
import com.example.ui.viewmodel.CategoryPerformanceMetric
import com.example.ui.viewmodel.ChartBucketPoint
import com.example.ui.viewmodel.DashboardPeriod
import com.example.ui.viewmodel.DashboardSummary
import com.example.ui.viewmodel.UiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val DAY = 24L * 60L * 60L * 1000L

private fun sampleProducts(): List<Product> = listOf(
    Product(id = "p1", name = "Aashirvaad Atta 10kg", category = "Atta & Rice", cp1 = 410.0, sp1 = 455.0, totalRevenue = 84000.0, totalProfit = 9200.0, stockTotalPieces = 400),
    Product(id = "p2", name = "Fortune Soya Oil 1L", category = "Oil", cp1 = 128.0, sp1 = 142.0, totalRevenue = 61000.0, totalProfit = 6100.0, stockTotalPieces = 12),
    Product(id = "p3", name = "Tata Salt 1kg", category = "Masala", cp1 = 22.0, sp1 = 26.0, totalRevenue = 29000.0, totalProfit = 4300.0, stockTotalPieces = 900),
    Product(id = "p4", name = "Parle-G Biscuit", category = "Snacks", cp1 = 8.0, sp1 = 10.0, totalRevenue = 18000.0, totalProfit = 3600.0, stockTotalPieces = 1200),
    Product(id = "p5", name = "Surf Excel 1kg", category = "Home care", cp1 = 190.0, sp1 = 214.0, totalRevenue = 15000.0, totalProfit = 1900.0, stockTotalPieces = 5)
)

private fun sampleParties(): List<KhataParty> = listOf(
    KhataParty(id = "c1", name = "Rahul Provision Store", phone = "9876501234", partyType = "CUSTOMER", balance = 48250.0, lastNote = "Diwali ka maal"),
    KhataParty(id = "c2", name = "Sita Devi Kirana", phone = "9811100022", partyType = "CUSTOMER", balance = 18400.0),
    KhataParty(id = "c3", name = "Gupta General Store", phone = "9822200033", partyType = "CUSTOMER", balance = 0.0),
    KhataParty(id = "c4", name = "Mohan Tea Stall", phone = "9833300044", partyType = "CUSTOMER", balance = -1500.0),
    KhataParty(id = "c5", name = "Anil Bhai Hotel", phone = "", partyType = "CUSTOMER", balance = 92000.0),
    KhataParty(id = "s1", name = "Metro Wholesale", phone = "9899900011", partyType = "SUPPLIER", balance = -126000.0, routeDay = "MON")
)

private fun sampleTransactions(): List<BusinessTransaction> {
    val now = System.currentTimeMillis()
    val names = listOf("c1" to "Rahul Provision Store", "c2" to "Sita Devi Kirana", "c5" to "Anil Bhai Hotel", "c3" to "Gupta General Store")
    val list = ArrayList<BusinessTransaction>()
    for (d in 0..29) {
        val (id, name) = names[d % names.size]
        val total = 4000.0 + (d * 937 % 9000)
        val pending = d % 3 == 0
        list.add(
            BusinessTransaction(
                id = "t$d", type = "SALE", billNumber = "INV-${1000 + d}", billDateMs = now - d * DAY,
                partyId = id, partyName = name, totalAmount = total,
                paidAmount = if (pending) total * 0.3 else total, udharAmount = if (pending) total * 0.7 else 0.0,
                paymentStatus = if (pending) "PENDING" else "PAID", staffName = if (d % 4 == 0) "Ravi" else "Boss"
            )
        )
    }
    list.add(BusinessTransaction(id = "old1", type = "SALE", billNumber = "INV-900", billDateMs = now - 75 * DAY, partyId = "c5", partyName = "Anil Bhai Hotel", totalAmount = 30000.0, paidAmount = 0.0, udharAmount = 30000.0, paymentStatus = "PENDING"))
    list.add(BusinessTransaction(id = "pur1", type = "PURCHASE", billNumber = "PUR-12", billDateMs = now - 3 * DAY, partyId = "s1", partyName = "Metro Wholesale", totalAmount = 126000.0, paidAmount = 0.0, udharAmount = 126000.0, paymentStatus = "PENDING"))
    return list
}

private fun sampleSummary(products: List<Product>): DashboardSummary {
    val labels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val sales = listOf(12400.0, 18200.0, 9800.0, 22100.0, 26400.0, 31800.0, 15200.0)
    val pts = labels.indices.map { ChartBucketPoint(labels[it], sales[it], sales[it] * 0.62, sales[it] * 0.14) }
    val total = sales.sum()
    return DashboardSummary(
        period = DashboardPeriod.WEEKLY, totalSales = total, totalPurchase = total * 0.62, netProfit = total * 0.14,
        cashInHand = 84500.0, totalReceivable = 185000.0, totalPayable = 126000.0, totalStockValue = 640000.0,
        lowStockCount = 2, pendingStaffCount = 1, chartPoints = pts, highSellProducts = products.take(4),
        lowSellProducts = products.takeLast(1), highProfitProducts = products.take(4), todayBillsCount = 14,
        todaySalesTotal = 15200.0, todayProfitTotal = 2100.0, cashSalesTotal = total * 0.6, udharSalesTotal = total * 0.4,
        categorySalesShare = listOf("Atta & Rice" to 84000.0, "Oil" to 61000.0, "Masala" to 29000.0, "Snacks" to 18000.0),
        categoryPerformance = listOf(
            CategoryPerformanceMetric("Atta & Rice", 84000.0, 9200.0),
            CategoryPerformanceMetric("Oil", 61000.0, 6100.0),
            CategoryPerformanceMetric("Masala", 29000.0, 4300.0)
        ),
        paymentModeShare = listOf("CASH" to 62000.0, "UPI" to 38000.0, "UDHAR" to 36000.0)
    )
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w411dp-h2600dp-xhdpi")
class NeoScreensTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val products = sampleProducts()
    private val parties = sampleParties()
    private val txns = sampleTransactions()
    private val summary = sampleSummary(products)

    @Composable
    private fun Insights() = NeoInsightsScreen(
        summary = summary, products = products, transactions = txns, parties = parties, cashbook = emptyList(),
        aiState = AiForecastUiState.Idle, isBoss = true, onSelectPeriod = {}, onExportPdf = {}, onRunAiForecast = {}, onOpenProduct = {}
    )

    @Composable
    private fun Khata(supplier: Boolean) = NeoPartyBookScreen(
        strings = stringsFor(AppLanguage.HINGLISH), language = AppLanguage.HINGLISH, isSupplierBook = supplier,
        partiesState = UiState.Success(parties), trainingMode = false, onOpenAddParty = {}, onOpenPartyDetail = {}, transactions = txns
    )

    @Composable
    private fun Home(dark: Boolean) {
        Box(Modifier.fillMaxSize()) {
            NovaHomeScreen(
                shopName = "Shree Ganesh Traders", shopInitials = "SG", operatorName = "Mudit", isBoss = true, isDark = dark,
                trainingMode = false, language = AppLanguage.HINGLISH, summary = summary, transactions = txns, parties = parties,
                onRemind = {}, onOpenParty = {}, onMarkDueBillPaid = {}, onOpenProduct = {}, onToggleTheme = {}, onOpenSearch = {},
                onOpenProfile = {}, onOpenHistory = {}, onOpenBill = {}, onOpenSales = {}, onOpenPurchase = {}, onOpenCustomers = {},
                onOpenSuppliers = {}, onOpenStock = {}, onOpenCashbook = {}, onOpenReports = {}, onOpenInsights = {}, onOpenStaff = {},
                onOpenReturnNotes = {}, onOpenStockExchange = {}, onOpenCouponCounter = {}, onOpenFinanceVault = {},
                onOpenShopDocuments = {}, onOpenAiAssistant = {}, onOpenPaymentCollections = {}, onOpenUnitTemplates = {},
                onExportDesktopConsole = {}
            )
            NovaBottomBar(
                selected = NovaTab.HOME, isMenuOpen = false, strings = novaStringsFor(AppLanguage.HINGLISH),
                onSelect = {}, onToggleMenu = {}, modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }

    @Test fun insightsDark() = rule.shoot("insights_dark", dark = true) { Insights() }
    @Test fun insightsLight() = rule.shoot("insights_light", dark = false) { Insights() }
    @Test fun insightsMixDark() = rule.shoot("insights_mix_dark", dark = true, actions = { rule.onNodeWithText("Mix").performClick() }) { Insights() }
    @Test fun insightsRankLight() = rule.shoot("insights_rank_light", dark = false, actions = { rule.onNodeWithText("Ranking").performClick() }) { Insights() }
    @Test fun khataDark() = rule.shoot("khata_dark", dark = true) { Khata(false) }
    @Test fun khataLight() = rule.shoot("khata_light", dark = false) { Khata(false) }
    @Test fun suppliersDark() = rule.shoot("suppliers_dark", dark = true) { Khata(true) }
    @Test fun homeDark() = rule.shoot("home_dark", dark = true) { Home(true) }
    @Test fun homeLight() = rule.shoot("home_light", dark = false) { Home(false) }

    @Composable
    private fun Stock() = NeoStockScreen(
        strings = stringsFor(AppLanguage.HINGLISH), productsState = UiState.Success(products), isBoss = true, trainingMode = false,
        onOpenAddProduct = {}, onOpenEditProduct = {}, onOpenProductDetail = {}, onAdjustStock = { _, _ -> }, onDeleteProduct = {}
    )

    @Composable
    private fun More(dark: Boolean) {
        Box(Modifier.fillMaxSize()) {
            NovaMoreScreen(
                shopName = "Shree Ganesh Traders", shopInitials = "SG", operatorLabel = "Mudit - Boss", isOwner = true, isDark = dark,
                language = AppLanguage.HINGLISH, onToggleDark = {}, onSelectLanguage = {}, onOpenProfile = {}, onOpenStock = {},
                onOpenCustomers = {}, onOpenSuppliers = {}, onOpenCashbook = {}, onOpenReports = {}, onOpenUnitTemplates = {},
                onOpenShopDocuments = {}, onOpenPaymentCollections = {}, onOpenCouponCounter = {}, onOpenStockExchange = {},
                onOpenReturnNotes = {}, onOpenFinanceVault = {}, onOpenAiAssistant = {}, onExportDesktopConsole = {},
                onOpenChangePin = {}, onSwitchOperator = {}, onSignOut = {}, onOpenAdvanced = {}
            )
        }
    }

    @Composable
    private fun Pending() = PendingVerificationScreen(
        strings = stringsFor(AppLanguage.HINGLISH),
        staff = StaffMember(id = "s9", name = "Ravi Kumar", email = "ravi@example.com", role = "BILLING", verificationStatus = "PENDING"),
        fallbackEmail = "ravi@example.com", onSwitchOperator = {}
    )

    @Composable
    private fun Portal() = OperatorPortalScreen(
        strings = stringsFor(AppLanguage.HINGLISH), profile = null, bossStaff = null, errorMessage = null, isBusy = false,
        onBossEnter = {}, onStaffLogin = { _, _, _ -> }, onStaffSignUp = { _, _, _, _, _, _ -> }, onDisconnectGoogle = {}
    )

    @Composable
    private fun PinDemo() {
        var pin by remember { mutableStateOf("42") }
        Box(Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
            NeoHeroCard(Modifier.fillMaxWidth()) {
                Box(Modifier.padding(24.dp)) { NeoPinPad(value = pin, onValueChange = { pin = it }, onDark = true) }
            }
        }
    }

    @Test fun stockDark() = rule.shoot("stock_dark", dark = true) { Stock() }
    @Test fun stockLight() = rule.shoot("stock_light", dark = false) { Stock() }
    @Test fun moreDark() = rule.shoot("more_dark", dark = true) { More(true) }
    @Test fun moreLight() = rule.shoot("more_light", dark = false) { More(false) }
    @Test fun pendingDark() = rule.shoot("pending_dark", dark = true) { Pending() }
    @Test fun pendingLight() = rule.shoot("pending_light", dark = false) { Pending() }
    @Test fun portalDark() = rule.shoot("portal_dark", dark = true) { Portal() }
    @Test fun portalLight() = rule.shoot("portal_light", dark = false) { Portal() }
    @Test fun pinDark() = rule.shoot("pin_dark", dark = true) { PinDemo() }
}
