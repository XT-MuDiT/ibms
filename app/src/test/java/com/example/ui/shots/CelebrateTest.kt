package com.example.ui.shots

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.example.data.model.AppLanguage
import com.example.data.model.BusinessProfile
import com.example.data.model.BusinessTransaction
import com.example.data.model.KhataParty
import com.example.data.model.Product
import com.example.ui.celebrate.NeoSaleDoneScreen
import com.example.ui.celebrate.StockOrPurchaseCard
import com.example.ui.localization.stringsFor
import com.example.ui.screens.ProductEditorScreen
import com.example.ui.screens.ProductReviewContent
import com.example.ui.viewmodel.CelebrationKind
import com.example.ui.viewmodel.SuccessCelebrationState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private val atta = Product(
    id = "p1", name = "Aashirvaad Atta 10kg", itemCode = 101, category = "Atta & Rice", unitLevels = 3,
    unit1Name = "Pc", unit2Name = "Pkt", unit3Name = "Ctn", unit1PerUnit2 = 4, unit2PerUnit3 = 4,
    cp1 = 410.0, sp1 = 455.0, mrp1 = 480.0, stockTotalPieces = 400
)

private val doneTxn = BusinessTransaction(
    id = "s9", type = "SALE", billNumber = "INV-1042", billDateMs = System.currentTimeMillis() - 60_000,
    partyId = "c1", partyName = "Rahul Provision Store", paymentMode = "CASH", paymentStatus = "PAID",
    totalAmount = 13_000.0, paidAmount = 15_000.0, udharAmount = 0.0, excessAdvanceAmount = 2_000.0, totalProfit = 1_240.0,
    lineItemsJson = """[{"productName":"Aashirvaad Atta 10kg","unitName":"Ctn","quantity":2,"rate":4550.0,"lineTotal":9100.0},
        {"productName":"Tata Salt 1kg","unitName":"Pkt","quantity":10,"rate":260.0,"lineTotal":2600.0},
        {"productName":"Parle-G Biscuit","unitName":"Ctn","quantity":1,"rate":1300.0,"lineTotal":1300.0}]"""
)
private val oldTxn = BusinessTransaction(
    id = "s1", type = "SALE", billNumber = "INV-1001", billDateMs = System.currentTimeMillis() - 5 * 86_400_000L,
    partyId = "c1", partyName = "Rahul Provision Store", paymentMode = "UDHAR", paymentStatus = "PENDING",
    totalAmount = 10_000.0, paidAmount = 0.0, udharAmount = 10_000.0
)
private val rahul = KhataParty(id = "c1", name = "Rahul Provision Store", phone = "9876501234", partyType = "CUSTOMER", balance = 8_000.0)

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xhdpi")
class CelebratePhoneTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    @Composable
    private fun SaleDone() = NeoSaleDoneScreen(
        txn = doneTxn, party = rahul, partyTransactions = listOf(oldTxn, doneTxn), partyEntries = emptyList(),
        profile = BusinessProfile(businessName = "Shree Ganesh Traders"), language = AppLanguage.HINGLISH, isBoss = true,
        onWhatsApp = {}, onSharePdf = {}, onPrint = {}, onOpenInvoice = {}, onNextBill = {}
    )

    @Test fun saleDoneDark() = rule.shoot("sale_done_dark", dark = true, settleMillis = 5000) { SaleDone() }
    @Test fun saleDoneLight() = rule.shoot("sale_done_light", dark = false, settleMillis = 5000) { SaleDone() }

    private val stockState = SuccessCelebrationState(
        title = "Product Added", subtitle = "#101 • Aashirvaad Atta 10kg (1 Ctn 9 Pkt)", badgeLabel = "INVENTORY SYNCED", kind = CelebrationKind.STOCK_WAREHOUSE
    )
    private val purchaseState = SuccessCelebrationState(
        title = "Purchase Bill Recorded", subtitle = "PUR-220 • Agarwal Wholesale", amount = 48_600.0, badgeLabel = "STOCK UPDATED",
        transactionId = "t1", kind = CelebrationKind.PURCHASE_RESTOCK
    )

    @Composable
    private fun Bottom(content: @Composable () -> Unit) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) { content() }
    }

    @Test fun stockInMid() = rule.shoot("stockin_mid_dark", dark = true, settleMillis = 1500) {
        Bottom { StockOrPurchaseCard(stockState, stock = true, onDismiss = {}, onOpenInvoice = null, onAddAnother = {}) }
    }
    @Test fun stockInEnd() = rule.shoot("stockin_end_light", dark = false, settleMillis = 5000) {
        Bottom { StockOrPurchaseCard(stockState, stock = true, onDismiss = {}, onOpenInvoice = null, onAddAnother = {}) }
    }
    @Test fun purchaseEnd() = rule.shoot("purchase_done_dark", dark = true, settleMillis = 5000) {
        Bottom { StockOrPurchaseCard(purchaseState, stock = false, onDismiss = {}, onOpenInvoice = {}, onAddAnother = null) }
    }
    @Test fun reviewLight() = rule.shoot("product_review_light", dark = false) {
        Bottom {
            ProductReviewContent(
                product = atta, isEditing = false, lockZeroStock = false, confirmLabel = "Haan, save karo", dismissLabel = "Badlo",
                onConfirm = {}, onDismiss = {}, modifier = Modifier.padding(16.dp)
            )
        }
    }

    @Composable
    private fun Editor() = ProductEditorScreen(
        strings = stringsFor(AppLanguage.HINGLISH), initialProduct = atta, existingProducts = listOf(atta), profile = null,
        trainingMode = false, onSave = {}, onBack = {}
    )

    @Test fun bulkAddLight() = rule.shoot("bulk_add_light", dark = false, actions = {
        fun settle() { repeat(3) { rule.mainClock.advanceTimeBy(200); org.robolectric.shadows.ShadowLooper.idleMainLooper() } }
        rule.onNodeWithTag("bulk_row_name_0").performTextInput("Aashirvaad Atta 10kg"); settle()
        rule.onNodeWithTag("bulk_row_cp_0").performTextInput("6560"); settle()
        rule.onNodeWithTag("bulk_row_name_1").performTextInput("Aashirvaad Atta 10kg"); settle()
        rule.onNodeWithTag("bulk_row_cp_1").performTextInput("440"); settle()
        rule.onNodeWithTag("bulk_margin_10").performClick(); settle()
    }) {
        com.example.ui.screens.BulkStockEntryScreen(
            strings = stringsFor(AppLanguage.HINGLISH), profile = null, existingProducts = listOf(atta), isSaving = false,
            onSaveBulk = {}, onBack = {}
        )
    }

    @Test fun editorStep1Dark() = rule.shoot("editor_step1_dark", dark = true) { Editor() }
    @Test fun editorStep3Light() = rule.shoot("editor_step3_light", dark = false, actions = {
        rule.onNodeWithTag("product_wizard_step_2").performClick()
    }) { Editor() }
}

/** The picture that goes to a Wi-Fi printer, saved as PNG so it can be checked by eye. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36])
class ReceiptPictureTest {
    @Test
    fun receipts() {
        val dir = java.io.File("build/nova-shots").apply { mkdirs() }
        val profile = BusinessProfile(
            businessName = "Shree Ganesh Traders", businessAddress = "Main Bazaar, Sikar", mobileNumber = "9876543210",
            gstNumber = "08ABCDE1234F1Z5", upiId = "shreeganesh@okaxis"
        )
        val bmp = com.example.ui.util.ReceiptPainter.saleReceipt(doneTxn, profile, rahul, listOf(oldTxn, doneTxn), emptyList(), 80)
        java.io.FileOutputStream(java.io.File(dir, "receipt_80mm.png")).use { bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
        val test = com.example.ui.util.ReceiptPainter.testPage("Shree Ganesh Traders", 58)
        java.io.FileOutputStream(java.io.File(dir, "receipt_test_58mm.png")).use { test.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
        val bytes = com.example.ui.util.NetPrinter.escPosRaster(bmp)
        java.io.File(dir, "receipt_80mm_bytes.txt").writeText("w=${bmp.width} h=${bmp.height} bytes=${bytes.size}")
        org.junit.Assert.assertTrue(bytes.size > bmp.height * 72)
        org.junit.Assert.assertEquals("192.168.1.50" to 9100, com.example.ui.util.NetPrinter.parseAddress(" 192.168.1.50 "))
        org.junit.Assert.assertEquals("192.168.0.7" to 9101, com.example.ui.util.NetPrinter.parseAddress("192.168.0.7:9101"))
    }
}
