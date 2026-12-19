package com.example.ui.shots

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import com.example.data.model.AppLanguage
import com.example.data.model.BusinessTransaction
import com.example.data.model.KhataParty
import com.example.data.model.Product
import com.example.ui.localization.stringsFor
import com.example.data.model.StaffMember
import com.example.data.model.StaffAttendanceRecord
import com.example.data.model.CashbookEntry
import com.example.data.model.CartLineItem
import com.example.data.model.KhataEntry
import com.example.data.model.UnitLevel
import com.example.ui.screens.StaffManagementScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.BillHistoryScreen
import com.example.ui.screens.SettingsHubScreen
import com.example.ui.screens.CashbookScreen
import com.example.ui.screens.PartyDetailScreen
import com.example.ui.screens.SalesScreen
import com.example.ui.screens.PurchaseScreen
import com.example.ui.screens.NeoAuthScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.ProductEditorScreen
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

    private fun sampleStaff(): List<StaffMember> = listOf(
        StaffMember(id = "st1", name = "Ravi Kumar", phone = "9876500001", role = "CASHIER", monthlySalary = 15000.0, salaryStartDateMs = System.currentTimeMillis() - 20 * DAY, linkedPartyId = "c9"),
        StaffMember(id = "st2", name = "Sunita Devi", phone = "9876500002", role = "MANAGER", monthlySalary = 22000.0, salaryStartDateMs = System.currentTimeMillis() - 40 * DAY),
        StaffMember(id = "st3", name = "Imran Khan", phone = "9876500003", role = "WAREHOUSE", monthlySalary = 12000.0, salaryStartDateMs = System.currentTimeMillis() - 10 * DAY),
        StaffMember(id = "st4", name = "Pooja Sharma", phone = "9876500004", role = "CASHIER", verificationStatus = "PENDING")
    )

    private fun sampleAttendance(): List<StaffAttendanceRecord> {
        val fmt = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
        val now = System.currentTimeMillis()
        val out = ArrayList<StaffAttendanceRecord>()
        listOf("st1", "st2", "st3").forEachIndexed { si, id ->
            for (d in 0..12) {
                val st = when { (d + si) % 7 == 3 -> "ABSENT"; (d + si) % 9 == 5 -> "HALF_DAY"; else -> "PRESENT" }
                out.add(StaffAttendanceRecord(staffId = id, dateKey = fmt.format(java.util.Date(now - d * DAY)), dateMs = now - d * DAY, status = st))
            }
        }
        return out
    }

    @Composable
    private fun Staff() = StaffManagementScreen(
        strings = stringsFor(AppLanguage.HINGLISH), language = AppLanguage.HINGLISH, shopCode = "GANESH-4821", profile = null,
        staffList = sampleStaff(), staffExpenses = emptyList(), staffAttendance = sampleAttendance(), parties = parties,
        activeStaffId = null,
        onCreateDirectStaff = { _, _, _, _, _, _, _ -> }, onApproveStaff = { _, _ -> }, onRejectStaff = {}, onDeleteStaff = {},
        onEnsureLinkedCustomer = {}, onOpenLinkedCustomerKhata = {}, onStartSaleForStaff = {}, onSetAttendance = { _, _, _, _, _ -> },
        onUpdateSalarySetup = { _, _, _, _ -> }, onAddStaffExpense = { _, _, _, _, _ -> }, onDeleteStaffExpense = {},
        onSettleSalaryCycle = { _, _, _, _, _, _ -> }, onSwitchToStaff = {}, onBack = {}, embedded = true, transactions = txns
    )

    @Composable
    private fun Cashbook() = CashbookScreen(
        strings = stringsFor(AppLanguage.HINGLISH),
        cashbookState = UiState.Success(
            listOf(
                CashbookEntry(id = "k1", type = "IN", amount = 12500.0, mode = "CASH", category = "SALE", description = "Counter sale"),
                CashbookEntry(id = "k2", type = "OUT", amount = 3200.0, mode = "UPI", category = "EXPENSE", description = "Dukaan ka bijli bill"),
                CashbookEntry(id = "k3", type = "IN", amount = 48000.0, mode = "MONEY_TRANSFER", category = "PARTY", description = "Rahul Provision - payment"),
                CashbookEntry(id = "k4", type = "OUT", amount = 1500.0, mode = "CASH", category = "SALARY", description = "Ravi advance")
            )
        ),
        isBoss = true, trainingMode = false, parties = parties, onOpenAddCashEntry = {}, onDeleteCashEntry = {}
    )

    @Composable
    private fun PartyDetail() = PartyDetailScreen(
        strings = stringsFor(AppLanguage.HINGLISH), language = AppLanguage.HINGLISH, party = parties[0], profile = null,
        partyTransactions = txns.filter { it.partyId == "c1" },
        partyEntries = listOf(KhataEntry(id = "e1", partyId = "c1", partyName = "Rahul Provision Store", entryType = "PAYMENT_RECEIVED", amount = 5000.0, entryDateMs = System.currentTimeMillis() - 3 * DAY, note = "UPI")),
        allSameTypeParties = parties.filter { it.partyType == "CUSTOMER" }, onOpenBillDetail = {}, onOpenSettleBill = {},
        onRecordManualEntry = { _, _, _, _ -> }, onBack = {}
    )

    @Composable
    private fun Sales() = SalesScreen(
        strings = stringsFor(AppLanguage.HINGLISH), profile = null, productsState = UiState.Success(products),
        partiesState = UiState.Success(parties), transactionsState = UiState.Success(txns),
        cart = listOf(CartLineItem(products[0], UnitLevel.LEVEL_1, 4), CartLineItem(products[1], UnitLevel.LEVEL_1, 12)),
        isSaving = false, isBoss = true, trainingMode = false, selectedCustomerId = "c1",
        onSelectCustomerId = {}, onOpenCreateCustomer = {}, onOpenBillHistory = {}, onVerifyBossPin = { true },
        onAddToCart = { _, _, _ -> }, onUpdateCartItem = { _, _, _, _, _ -> }, onRemoveCartItem = {},
        onCompleteSale = { _, _, _, _, _, _, _, _, _, _, _, _, _ -> }
    )

    @Test fun staffDark() = rule.shoot("staff_dark", dark = true) { Staff() }
    @Test fun staffLight() = rule.shoot("staff_light", dark = false) { Staff() }
    @Test fun staffDetailDark() = rule.shoot("staffdetail_dark", dark = true, actions = { rule.onAllNodesWithText("Attendance & Salary")[0].performClick() }) { Staff() }
    @Test fun staffDetailLight() = rule.shoot("staffdetail_light", dark = false, actions = { rule.onAllNodesWithText("Attendance & Salary")[0].performClick() }) { Staff() }
    @Test fun cashbookDark() = rule.shoot("cashbook_dark", dark = true) { Cashbook() }
    @Test fun cashbookLight() = rule.shoot("cashbook_light", dark = false) { Cashbook() }
    @Test fun partyDetailDark() = rule.shoot("partydetail_dark", dark = true) { PartyDetail() }
    @Test fun partyDetailLight() = rule.shoot("partydetail_light", dark = false) { PartyDetail() }
    @Test fun salesDark() = rule.shoot("sales_dark", dark = true) { Sales() }
    @Test fun salesLight() = rule.shoot("sales_light", dark = false) { Sales() }
    @Test fun salesItemsDark() = rule.shoot("sales_items_dark", dark = true, actions = { rule.onNodeWithText("2. Items (2)").performClick() }) { Sales() }
    @Test fun salesPayLight() = rule.shoot("sales_pay_light", dark = false, actions = { rule.onNodeWithText("3. Payment").performClick() }) { Sales() }

    @Composable
    private fun Reports() = ReportsScreen(
        strings = stringsFor(AppLanguage.HINGLISH), profile = null, products = products, transactions = txns,
        cashbook = listOf(CashbookEntry(id = "k1", type = "IN", amount = 12500.0, mode = "CASH", category = "SALE", description = "Counter sale")),
        parties = parties, onOpenBillHistory = {}, onOpenProductDetail = {}
    )

    @Composable
    private fun BillHistory() = BillHistoryScreen(
        strings = stringsFor(AppLanguage.HINGLISH), transactions = txns, onOpenBillDetail = {}, onOpenEditBill = {}, onBack = {}
    )

    @Composable
    private fun SettingsHub(dark: Boolean) = SettingsHubScreen(
        shopName = "Shree Ganesh Traders", operatorLabel = "Mudit - Boss", isBoss = true, darkModeEnabled = dark,
        language = AppLanguage.HINGLISH, trainingMode = false, onToggleDarkMode = {}, onSelectLanguage = {}, onToggleTrainingMode = {},
        onOpenProfile = {}, onOpenStock = {}, onOpenUnitTemplates = {}, onOpenCustomers = {}, onOpenSuppliers = {}, onOpenCashbook = {},
        onOpenReports = {}, onOpenShopDocuments = {}, onOpenChangePin = {}, onOpenForgotPin = {}, onSwitchOperator = {},
        onSignOutGoogle = {}, onResetTestData = {}, onDeleteBusinessAccount = {}
    )

    @Test fun reportsDark() = rule.shoot("reports_dark", dark = true) { Reports() }
    @Test fun reportsLight() = rule.shoot("reports_light", dark = false) { Reports() }
    @Test fun billHistoryDark() = rule.shoot("billhistory_dark", dark = true) { BillHistory() }
    @Test fun billHistoryLight() = rule.shoot("billhistory_light", dark = false) { BillHistory() }
    @Test fun settingsDark() = rule.shoot("settings_dark", dark = true) { SettingsHub(true) }
    @Test fun settingsLight() = rule.shoot("settings_light", dark = false) { SettingsHub(false) }
}


@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w411dp-h2600dp-xhdpi")
class NeoScreens2Test {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val products = sampleProducts()
    private val parties = sampleParties()
    private val txns = sampleTransactions()

    @Composable
    private fun Purchase() = PurchaseScreen(
        strings = stringsFor(AppLanguage.HINGLISH), profile = null, productsState = UiState.Success(products),
        partiesState = UiState.Success(parties), transactionsState = UiState.Success(txns),
        cart = listOf(CartLineItem(products[0], UnitLevel.LEVEL_1, 20), CartLineItem(products[3], UnitLevel.LEVEL_1, 60)),
        isSaving = false, isBoss = true, trainingMode = false, selectedSupplierId = "s1",
        onSelectSupplierId = {}, onOpenCreateSupplier = {}, onOpenCreateProduct = {}, onOpenBillHistory = {},
        onAddToCart = { _, _, _ -> }, onUpdateCartItem = { _, _, _, _, _ -> }, onRemoveCartItem = {},
        onCompletePurchase = { _, _, _, _, _, _, _, _, _, _, _, _, _ -> }
    )

    @Composable
    private fun ProductDetail() = ProductDetailScreen(
        strings = stringsFor(AppLanguage.HINGLISH), product = products[0], transactions = txns, isBoss = true,
        onOpenEditProduct = {}, onOpenBillDetail = {}, onBack = {}
    )

    @Composable
    private fun ProductEditor() = ProductEditorScreen(
        strings = stringsFor(AppLanguage.HINGLISH), initialProduct = products[0], existingProducts = products, profile = null,
        trainingMode = false, onSave = {}, onBack = {}
    )

    @Composable
    private fun AuthShot(dark: Boolean) {
        val ctx = androidx.compose.ui.platform.LocalContext.current
        remember {
            if (com.google.firebase.FirebaseApp.getApps(ctx).isEmpty()) {
                com.google.firebase.FirebaseApp.initializeApp(
                    ctx,
                    com.google.firebase.FirebaseOptions.Builder()
                        .setApplicationId("1:123456789:android:abcdef123456")
                        .setApiKey("fake-key-for-screenshots")
                        .setProjectId("screenshots")
                        .build()
                )
            }
            true
        }
        NeoAuthScreen(selectedLanguage = AppLanguage.HINGLISH, isDark = dark, onAuthSuccess = {})
    }

    @Test fun authDark() = rule.shoot("auth_dark", dark = true) { AuthShot(true) }
    @Test fun authLight() = rule.shoot("auth_light", dark = false) { AuthShot(false) }
    @Test fun purchaseDark() = rule.shoot("purchase_dark", dark = true) { Purchase() }
    @Test fun purchaseLight() = rule.shoot("purchase_light", dark = false) { Purchase() }
    @Test fun productDetailDark() = rule.shoot("productdetail_dark", dark = true) { ProductDetail() }
    @Test fun productDetailLight() = rule.shoot("productdetail_light", dark = false) { ProductDetail() }
    @Test fun productEditorDark() = rule.shoot("producteditor_dark", dark = true) { ProductEditor() }
    @Test fun productEditorLight() = rule.shoot("producteditor_light", dark = false) { ProductEditor() }
}
