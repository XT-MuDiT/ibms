package com.example.ui.nova

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.BusinessTransaction
import com.example.data.model.KhataParty
import com.example.data.model.Product
import com.example.ui.theme.IbmsTheme
import com.example.ui.theme.auroraMeshBackground
import com.example.ui.viewmodel.ChartBucketPoint
import com.example.ui.viewmodel.DashboardSummary
import com.example.ui.viewmodel.DueSupplierBillAlert
import java.io.File
import java.io.FileOutputStream
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders the Nova screens with sample data and writes PNGs to app/build/nova-shots.
 * It only exists so the look can be checked on a CI machine without a phone.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36])
class NovaScreenshotTest {

    @get:Rule
    val rule = createComposeRule()

    private val now = System.currentTimeMillis()

    private fun bill(id: String, no: String, party: String, amount: Double, due: Double, type: String = "SALE", ago: Long = 0) =
        BusinessTransaction(
            id = id, type = type, billNumber = no, billDateMs = now - ago * 3_600_000L,
            partyId = "p-$party", partyName = party, totalAmount = amount, udharAmount = due,
            paymentStatus = if (due > 0.5) "PENDING" else "PAID"
        )

    private val transactions = listOf(
        bill("1", "S-0142", "Gupta Kirana Store", 18450.0, 0.0, ago = 1),
        bill("2", "S-0141", "Rahul Provision", 9200.0, 4200.0, ago = 3),
        bill("3", "P-0031", "Sharma Traders", 56300.0, 0.0, type = "PURCHASE", ago = 20)
    )

    private val parties = listOf(
        KhataParty(id = "p1", name = "Rahul Provision", phone = "9876500001", balance = 42000.0),
        KhataParty(id = "p2", name = "Meena General Store", phone = "9876500002", balance = 27500.0),
        KhataParty(id = "p3", name = "Gupta Kirana Store", phone = "9876500003", balance = 11300.0)
    )

    private val summary = DashboardSummary(
        todaySalesTotal = 48250.0, todayProfitTotal = 6120.0, todayBillsCount = 14,
        cashInHand = 21800.0, totalReceivable = 184500.0, totalPayable = 92300.0, totalStockValue = 642000.0,
        lowStockCount = 7, pendingStaffCount = 2,
        todayDueAlerts = listOf(
            DueSupplierBillAlert(
                transaction = bill("d1", "P-0029", "Sharma Traders", 18400.0, 18400.0, type = "PURCHASE"),
                supplier = null, isRouteToday = true, isDueOrOverdue = true
            ),
            DueSupplierBillAlert(
                transaction = bill("d2", "P-0027", "Verma Wholesale", 9600.0, 9600.0, type = "PURCHASE"),
                supplier = null, isRouteToday = false, isDueOrOverdue = true, isCheque = true
            )
        ),
        chartPoints = listOf("Mon" to 32000.0, "Tue" to 41000.0, "Wed" to 28500.0, "Thu" to 52000.0,
            "Fri" to 47000.0, "Sat" to 61000.0, "Sun" to 48250.0).map { ChartBucketPoint(it.first, it.second, 0.0, 0.0) },
        highSellProducts = listOf("Tata Salt 1kg", "Aashirvaad Atta 5kg", "Parle-G", "Fortune Oil 1L", "Maggi 12pk")
            .map { Product(name = it) }
    )

    private fun home(language: AppLanguage = AppLanguage.HINGLISH, dark: Boolean) = @Composable {
        NovaHomeScreen(
            shopName = "Shree Ganesh Traders", shopInitials = "SG", operatorName = "Mudit",
            isBoss = true, isDark = dark, trainingMode = true, language = language,
            summary = summary, transactions = transactions, parties = parties,
            onRemind = {}, onOpenParty = {}, onMarkDueBillPaid = {}, onOpenProduct = {},
            onToggleTheme = {}, onOpenSearch = {}, onOpenProfile = {}, onOpenHistory = {}, onOpenBill = {},
            onOpenSales = {}, onOpenPurchase = {}, onOpenCustomers = {}, onOpenSuppliers = {}, onOpenStock = {},
            onOpenCashbook = {}, onOpenReports = {}, onOpenInsights = {}, onOpenStaff = {}, onOpenReturnNotes = {},
            onOpenStockExchange = {}, onOpenCouponCounter = {}, onOpenFinanceVault = {}, onOpenShopDocuments = {},
            onOpenAiAssistant = {}, onOpenPaymentCollections = {}, onOpenUnitTemplates = {}, onExportDesktopConsole = {},
            modifier = Modifier.padding(top = 36.dp)
        )
    }

    private fun more(language: AppLanguage, dark: Boolean) = @Composable {
        NovaMoreScreen(
            shopName = "Shree Ganesh Traders", shopInitials = "SG", operatorLabel = "Mudit • BOSS",
            isOwner = true, isDark = dark, language = language, onToggleDark = {}, onSelectLanguage = {},
            onOpenProfile = {}, onOpenStock = {}, onOpenCustomers = {}, onOpenSuppliers = {}, onOpenCashbook = {},
            onOpenReports = {}, onOpenUnitTemplates = {}, onOpenShopDocuments = {}, onOpenPaymentCollections = {},
            onOpenCouponCounter = {}, onOpenStockExchange = {}, onOpenReturnNotes = {}, onOpenFinanceVault = {},
            onOpenAiAssistant = {}, onExportDesktopConsole = {}, onOpenChangePin = {}, onSwitchOperator = {},
            onSignOut = {}, onOpenAdvanced = {}, modifier = Modifier.padding(top = 36.dp)
        )
    }

    private fun capture(name: String, dark: Boolean, content: @Composable () -> Unit) {
        rule.mainClock.autoAdvance = false
        rule.setContent {
            IbmsTheme(darkTheme = dark) {
                Box(Modifier.fillMaxSize().auroraMeshBackground(dark)) { content() }
            }
        }
        // Let entrance animations, the count-up and the spring indicators finish.
        repeat(16) {
            rule.mainClock.advanceTimeBy(250)
            Thread.sleep(40)
        }
        val bitmap = rule.onRoot().captureToImage().asAndroidBitmap()
        val dir = File("build/nova-shots").apply { mkdirs() }
        FileOutputStream(File(dir, "$name.png")).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    @Config(qualifiers = "w411dp-h2500dp-xhdpi")
    fun homeDark() = capture("home_dark", true, home(dark = true))

    @Test
    @Config(qualifiers = "w411dp-h2500dp-xhdpi")
    fun homeLight() = capture("home_light", false, home(dark = false))

    @Test
    @Config(qualifiers = "w411dp-h1500dp-xhdpi")
    fun moreDark() = capture("more_dark", true, more(AppLanguage.HINGLISH, true))

    @Test
    @Config(qualifiers = "w411dp-h1500dp-xhdpi")
    fun moreLightHindi() = capture("more_light_hindi", false, more(AppLanguage.HI, false))

    @Test
    @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun shellDark() = capture("shell_dark", true) {
        Box(Modifier.fillMaxSize()) {
            home(dark = true)()
            Box(Modifier.align(Alignment.BottomCenter)) {
                NovaBottomBar(
                    selected = NovaTab.HOME, isMenuOpen = false,
                    strings = novaStringsFor(AppLanguage.HINGLISH), onSelect = {}, onToggleMenu = {}
                )
            }
        }
    }

    @Test
    @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun sheetLight() = capture("sheet_light", false) {
        Box(Modifier.fillMaxSize()) {
            home(dark = false)()
            Box(Modifier.align(Alignment.BottomCenter)) {
                NovaBottomBar(
                    selected = NovaTab.HOME, isMenuOpen = true,
                    strings = novaStringsFor(AppLanguage.HINGLISH), onSelect = {}, onToggleMenu = {}
                )
            }
            NovaQuickSheet(
                visible = true, strings = novaStringsFor(AppLanguage.HINGLISH),
                canSale = true, canPurchase = true, canStock = true, canCashbook = true,
                onDismiss = {}, onOpenSale = {}, onOpenPurchase = {}, onOpenAddStock = {}, onOpenCashbook = {}
            )
        }
    }
}
