package com.example.ui.shots

import androidx.activity.ComponentActivity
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
}
