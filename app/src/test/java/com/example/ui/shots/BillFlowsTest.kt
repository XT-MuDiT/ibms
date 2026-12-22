package com.example.ui.shots

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.example.data.model.BusinessProfile
import com.example.data.model.BusinessTransaction
import com.example.data.model.KhataParty
import com.example.ui.celebrate.ReceiptPreviewContent
import com.example.ui.screens.PartyPickerContent
import com.example.ui.screens.PartyTags
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val D = 86_400_000L
private val now = System.currentTimeMillis()

private val people = listOf(
    KhataParty(id = "c1", name = "Rahul Provision Store", phone = "9876501234", partyType = "CUSTOMER", balance = 48_250.0),
    KhataParty(id = "c2", name = "Sita Devi Kirana", phone = "9811100022", partyType = "CUSTOMER", balance = 18_400.0),
    KhataParty(id = "c3", name = "Hotel Shree Balaji", phone = "9829012345", partyType = "CUSTOMER", balance = 0.0),
    KhataParty(id = "c4", name = "Mohan Lal", phone = "", partyType = "CUSTOMER", balance = -1_200.0),
    KhataParty(id = "c5", name = "Anil General Store", phone = "9414055555", partyType = "CUSTOMER", balance = 6_300.0),
    KhataParty(id = "c6", name = "Gupta Tea Stall", phone = "9001122334", partyType = "CUSTOMER", balance = 900.0)
)

private val bills: List<BusinessTransaction> = buildList {
    // Rahul and Sita buy almost every day
    repeat(6) { i -> add(BusinessTransaction(id = "r$i", type = "SALE", billNumber = "INV-${100 + i}", billDateMs = now - i * D, partyId = "c1", totalAmount = 5_000.0)) }
    repeat(5) { i -> add(BusinessTransaction(id = "s$i", type = "SALE", billNumber = "INV-${200 + i}", billDateMs = now - i * D - 3_600_000, partyId = "c2", totalAmount = 2_000.0)) }
    add(BusinessTransaction(id = "h1", type = "SALE", billNumber = "INV-301", billDateMs = now - 9 * D, partyId = "c3", totalAmount = 3_000.0))
}

private val tags = mapOf("c1" to listOf(PartyTags.FAVOURITE, "Wholesale"), "c3" to listOf("Hotel"), "c5" to listOf(PartyTags.FAVOURITE))

private val slipTxn = BusinessTransaction(
    id = "s9", type = "SALE", billNumber = "INV-1042", billDateMs = now - 60_000,
    partyId = "c1", partyName = "Rahul Provision Store", paymentMode = "UDHAR", paymentStatus = "PENDING",
    totalAmount = 9_430.0, paidAmount = 5_000.0, udharAmount = 4_430.0,
    lineItemsJson = """[{"productName":"Aashirvaad Atta 10kg","unitName":"Ctn","unitLevel":3,"piecesPerUnit":16,"quantity":2,"rate":4550.0,"lineTotal":9100.0},
        {"productName":"Sugar","unitName":"g","unitLevel":1,"piecesPerUnit":1,"quantity":500,"rate":0.06,"lineTotal":30.0},
        {"productName":"Tata Salt 1kg","unitName":"Pkt","unitLevel":2,"piecesPerUnit":1,"quantity":1,"rate":300.0,"lineTotal":300.0}]"""
)

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xhdpi")
class BillFlowsTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private fun picker(dark: Boolean, name: String) = rule.shoot(name, dark = dark, settleMillis = 1500) {
        PartyPickerContent(
            isSupplierMode = false, allowWalkIn = true, parties = people, transactions = bills, selectedParty = people[1],
            partyTags = tags, categories = listOf("Hotel", "Wholesale"), onSetPartyTags = { _, _ -> }, onSetCategories = {},
            onSelectParty = {}, onCreateNewParty = {}, onDismiss = {}
        )
    }

    @Test fun pickerLight() = picker(false, "party_picker_light")
    @Test fun pickerDark() = picker(true, "party_picker_dark")

    private fun slip(dark: Boolean, name: String, printer: String) = rule.shoot(name, dark = dark, settleMillis = 500, actions = {
        Thread.sleep(2500)
        repeat(6) { rule.mainClock.advanceTimeBy(250); org.robolectric.shadows.ShadowLooper.idleMainLooper() }
        Thread.sleep(500)
    }) {
        ReceiptPreviewContent(
            txn = slipTxn,
            profile = BusinessProfile(businessName = "Shree Ganesh Traders", businessAddress = "Main Bazaar, Sikar", mobileNumber = "9876543210"),
            party = people[0], partyTransactions = listOf(slipTxn), partyEntries = emptyList(), savedPaperMm = 80,
            printerAddress = printer, isPrinting = false, onPrintWifi = { _, _ -> }, onPrintPhone = {}, onShare = {}, onSetupPrinter = {}, onDismiss = {}
        )
    }

    @Test fun slipLight() = slip(false, "receipt_preview_light", "192.168.0.31")
    @Test fun slipDarkNoPrinter() = slip(true, "receipt_preview_dark", "")

    private val ledgerEntries = listOf(
        com.example.data.model.KhataEntry(id = "e1", partyId = "c1", entryType = "PAYMENT_RECEIVED", amount = 8_000.0, entryDateMs = now - 2 * D, note = "UPI"),
        com.example.data.model.KhataEntry(id = "e2", partyId = "c1", entryType = "UDHAR_GIVEN", amount = 1_250.0, entryDateMs = now - D)
    )
    private val ledgerBills = bills.filter { it.partyId == "c1" }.mapIndexed { i, b ->
        b.copy(paymentMode = "UDHAR", paymentStatus = "PENDING", udharAmount = 5_000.0, paidAmount = 0.0, partyName = "Rahul Provision Store")
    }
    private val rahulOwes = people[0].copy(balance = 30_000.0 - 8_000.0 + 1_250.0)

    private fun ledger(dark: Boolean, name: String) = rule.shoot(name, dark = dark, settleMillis = 1500) {
        com.example.ui.screens.NeoPartyLedgerScreen(
            language = com.example.data.model.AppLanguage.HINGLISH, party = rahulOwes, profile = null,
            partyTransactions = ledgerBills, partyEntries = ledgerEntries, onOpenBillDetail = {}, onRecordEntry = { _, _, _, _ -> },
            onNewBill = {}, onEditParty = {}, onOpenFullReport = {}, onBack = {}
        )
    }
    @Test fun ledgerLight() = ledger(false, "party_ledger_light")
    @Test fun ledgerDark() = ledger(true, "party_ledger_dark")
    @Test fun ledgerEnglish() {
        com.example.ui.util.AppLang.current = com.example.data.model.AppLanguage.EN
        try { ledger(false, "party_ledger_english") } finally { com.example.ui.util.AppLang.current = com.example.data.model.AppLanguage.HINGLISH }
    }
    @Test fun pickerEnglish() {
        com.example.ui.util.AppLang.current = com.example.data.model.AppLanguage.EN
        try { picker(false, "party_picker_english") } finally { com.example.ui.util.AppLang.current = com.example.data.model.AppLanguage.HINGLISH }
    }

    @Test fun jamaSheet() = rule.shoot("quick_jama_light", dark = false, settleMillis = 800) {
        androidx.compose.foundation.layout.Box(androidx.compose.ui.Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.BottomCenter) {
            com.example.ui.screens.QuickJamaContent(
                party = rahulOwes, entryType = "PAYMENT_RECEIVED", owedNow = 23_250.0, oldestOpen = 5_000.0, onSave = { _, _, _ -> }, onDismiss = {}
            )
        }
    }

    private fun tiles(): List<com.example.ui.hub.HubSection> {
        val I = androidx.compose.material.icons.Icons.Default
        fun t(k: String, l: String, i: androidx.compose.ui.graphics.vector.ImageVector, badge: String? = null) =
            com.example.ui.hub.HubTile(k, l, i, com.example.ui.theme.NeoMint, {}, badge = badge)
        return listOf(
            com.example.ui.hub.HubSection("billing", "Bikri-Kharid", "", com.example.ui.theme.NeoMint, listOf(
                t("SALE", "Bikri bill", I.ShoppingCart), t("PURCHASE", "Kharid bill", I.LocalShipping), t("BILLS", "Purane bill", I.History), t("RETURNS", "Maal wapas", I.Replay), t("UPI", "UPI QR", I.QrCode2))),
            com.example.ui.hub.HubSection("khata", "Lena-Dena", "", com.example.ui.theme.NeoSun, listOf(
                t("CUSTOMERS", "Customers", I.Groups, "₹48k"), t("SUPPLIERS", "Suppliers", I.Storefront), t("CASHBOOK", "Galla", I.AccountBalanceWallet), t("ROUTE", "Supplier route", I.CalendarMonth))),
            com.example.ui.hub.HubSection("stock", "Maal", "", com.example.ui.theme.NeoSky, listOf(
                t("STOCK", "Stock", I.Inventory2, "3 kam"), t("ADD", "Naya product", I.AddBox), t("BULK", "Bulk stock", I.Star)))
        )
    }

    @Test fun moreLight() = rule.shoot("hub_more_light", dark = false, settleMillis = 800) { com.example.ui.hub.HubMoreContent(sections = tiles(), onDismiss = {}) }
    @Test fun moreDark() = rule.shoot("hub_more_dark", dark = true, settleMillis = 800) { com.example.ui.hub.HubMoreContent(sections = tiles(), onDismiss = {}) }

    private fun dock(dark: Boolean, name: String) = rule.shoot(name, dark = dark, settleMillis = 800) {
        androidx.compose.foundation.layout.Box(androidx.compose.ui.Modifier.fillMaxSize()) {
            com.example.ui.hub.HubDock(
                selected = com.example.ui.hub.DockTab.HOME, plusOpen = false, onHome = {}, onKhata = {}, onPlus = {}, onStock = {}, onMore = {},
                modifier = androidx.compose.ui.Modifier.align(androidx.compose.ui.Alignment.BottomCenter)
            )
        }
    }
    @Test fun dockLight() = dock(false, "hub_dock_light")
    @Test fun dockDark() = dock(true, "hub_dock_dark")

    @Test fun skeleton() = rule.shoot("skeleton_light", dark = false, settleMillis = 600) {
        com.example.ui.brand.SkeletonHomeLoading(caption = "Stock, bills aur khata aa rahe hain…")
    }
    @Test fun skeletonDark() = rule.shoot("skeleton_dark", dark = true, settleMillis = 600) {
        com.example.ui.brand.SkeletonHomeLoading(caption = "Loading stock, bills and ledger…")
    }

    private fun plusSheet(dark: Boolean, name: String) = rule.shoot(name, dark = dark, settleMillis = 1500) {
        androidx.compose.foundation.layout.Box(androidx.compose.ui.Modifier.fillMaxSize()) {
            com.example.ui.hub.HubActionSheet(
                visible = true, canSale = true, canPurchase = true, canStock = true, canCashbook = true, canParty = true,
                onDismiss = {}, onSale = {}, onPurchase = {}, onCashEntry = {}, onAddProduct = {}, onAddCustomer = {}
            )
            com.example.ui.hub.HubDock(
                selected = com.example.ui.hub.DockTab.HOME, plusOpen = true, onHome = {}, onKhata = {}, onPlus = {}, onStock = {}, onMore = {},
                modifier = androidx.compose.ui.Modifier.align(androidx.compose.ui.Alignment.BottomCenter)
            )
        }
    }
    @Test fun plusLight() = plusSheet(false, "plus_sheet_light")
    @Test fun plusDark() = plusSheet(true, "plus_sheet_dark")
    @Test fun plusEnglish() {
        com.example.ui.util.AppLang.current = com.example.data.model.AppLanguage.EN
        try { plusSheet(false, "plus_sheet_english") } finally { com.example.ui.util.AppLang.current = com.example.data.model.AppLanguage.HINGLISH }
    }

    @Test fun artGallery() = rule.shoot("vector_art_light", dark = false, settleMillis = 300) {
        androidx.compose.foundation.layout.Column(androidx.compose.ui.Modifier.fillMaxSize().padding(24.dp)) {
            androidx.compose.foundation.layout.Row {
                com.example.ui.brand.ArtBoxes(150.dp); com.example.ui.brand.ArtLedger(150.dp)
            }
            androidx.compose.foundation.layout.Row {
                com.example.ui.brand.ArtReceipt(150.dp); com.example.ui.brand.ArtCoins(150.dp)
            }
            androidx.compose.foundation.layout.Row {
                com.example.ui.brand.ArtTruck(150.dp); com.example.ui.brand.ArtShop(150.dp)
            }
            com.example.ui.brand.ArtCardChip(60.dp)
        }
    }
}
