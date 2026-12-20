package com.example.ui.shots

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.example.data.model.AppLanguage
import com.example.data.model.BusinessProfile
import com.example.data.model.BusinessTransaction
import com.example.data.model.KhataEntry
import com.example.data.model.KhataParty
import com.example.ui.screens.NeoKhataListScreen
import com.example.ui.util.KhataLedger
import com.example.ui.util.KhataMessages
import com.example.ui.util.PhoneUtil
import com.example.ui.viewmodel.UiState
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val DAY = 24L * 60 * 60 * 1000

private val shopProfile = BusinessProfile(
    businessName = "Shree Ganesh Traders",
    businessAddress = "Main Bazaar, Sikar",
    mobileNumber = "9876543210",
    gstNumber = "08ABCDE1234F1Z5",
    upiId = "shreeganesh@okaxis"
)

private fun sale(id: String, bill: String, day: Long, total: Double, paid: Double, party: String = "p1", type: String = "SALE") =
    BusinessTransaction(
        id = id,
        type = type,
        billNumber = bill,
        billDateMs = day,
        partyId = party,
        partyName = "XYZ Kirana",
        paymentMode = if (paid <= 0.0) "UDHAR" else "CASH",
        paymentStatus = if (paid + 0.5 >= total) "PAID" else if (paid > 0) "PARTIAL" else "PENDING",
        totalAmount = total,
        paidAmount = paid,
        udharAmount = (total - paid).coerceAtLeast(0.0),
        excessAdvanceAmount = (paid - total).coerceAtLeast(0.0),
        itemsSummary = "Atta, chini, tel"
    )

/** The khata maths and the WhatsApp texts, on the exact cases Mudit described. Writes the texts to khata_messages.txt. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class KhataLedgerTest {

    private val out = StringBuilder()

    private fun dump(title: String, text: String) {
        out.appendLine("==================== $title ====================").appendLine(text).appendLine()
        File("build/nova-shots").apply { mkdirs() }
        File("build/nova-shots/khata_messages_${title.substringBefore(' ').lowercase()}.txt").writeText(out.toString())
    }

    @Test
    fun udharThenBiggerBillWithExtraCash() {
        // Day 1: 10k bill on udhar. Day 2: 13k bill, 15k cash. Right answer: 10k + 13k - 15k = 8k baaki.
        val t0 = System.currentTimeMillis() - 3 * DAY
        val a = sale("a1", "INV-101", t0, 10_000.0, 0.0)
        val b = sale("b1", "INV-102", t0 + DAY, 13_000.0, 15_000.0)
        val party = KhataParty(id = "p1", name = "XYZ Kirana", phone = "+91 98290 12345", partyType = "CUSTOMER", balance = 8_000.0)
        val txns = listOf(a, b)
        val pos = KhataLedger.position(party, txns, emptyList())
        val story = KhataLedger.billStory(b, party, txns, emptyList())
        dump("A bill INV-102", KhataMessages.billMessage(b, party, txns, emptyList(), shopProfile, AppLanguage.HINGLISH))
        dump("A2 statement", KhataMessages.statementMessage(party, txns, emptyList(), shopProfile, AppLanguage.HINGLISH))
        assertEquals(8_000.0, pos.owedNow, 0.01)
        assertEquals(10_000.0, story.before, 0.01)
        assertEquals(8_000.0, story.after, 0.01)
        assertEquals(1, pos.openItems.size)
        assertEquals(8_000.0, pos.openItems.first().remaining, 0.01)
    }

    @Test
    fun fifteenBillsThenOneLumpPayment() {
        // 15 udhar bills, then 20k jama. The app already settled oldest-first and tagged the entry.
        val t0 = System.currentTimeMillis() - 20 * DAY
        val amounts = listOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 1, 2, 3, 4, 5, 6).map { it * 1000.0 }
        var left = 20_000.0
        val tags = mutableListOf<String>()
        val txns = amounts.mapIndexed { i, amt ->
            val alloc = minOf(left, amt)
            left -= alloc
            if (alloc > 0) tags += "INV-${i + 1}=${alloc.toLong()}"
            sale("t$i", "INV-${i + 1}", t0 + i * DAY, amt, alloc)
        }
        val entry = KhataEntry(
            id = "e1", partyId = "p1", partyName = "XYZ Kirana", entryType = "PAYMENT_RECEIVED", amount = 20_000.0,
            entryDateMs = t0 + 16 * DAY, note = "Cash [FIFO:${tags.joinToString(",")}]"
        )
        val party = KhataParty(id = "p1", name = "XYZ Kirana", phone = "9829012345", partyType = "CUSTOMER", balance = 46_000.0)
        val pos = KhataLedger.position(party, txns, listOf(entry))
        dump("B statement", KhataMessages.statementMessage(party, txns, listOf(entry), shopProfile, AppLanguage.HINGLISH))
        dump("B2 bill INV-15", KhataMessages.billMessage(txns.last(), party, txns, listOf(entry), shopProfile, AppLanguage.HINGLISH))
        assertEquals(46_000.0, pos.owedNow, 0.01)
        assertEquals(10, pos.openItems.size)
        assertEquals("INV-6", pos.openItems.first().label)
        assertEquals(1_000.0, pos.openItems.first().remaining, 0.01)
    }

    @Test
    fun supplierSameStory() {
        val t0 = System.currentTimeMillis() - 3 * DAY
        val a = sale("s1", "PUR-11", t0, 10_000.0, 0.0, type = "PURCHASE")
        val b = sale("s2", "PUR-12", t0 + DAY, 13_000.0, 15_000.0, type = "PURCHASE")
        val party = KhataParty(id = "p1", name = "Agarwal Wholesale", phone = "098290 12345", partyType = "SUPPLIER", balance = -8_000.0)
        val txns = listOf(a, b)
        val pos = KhataLedger.position(party, txns, emptyList())
        dump("C supplier bill", KhataMessages.billMessage(b, party, txns, emptyList(), shopProfile, AppLanguage.HINGLISH))
        assertEquals(8_000.0, pos.owedNow, 0.01)
    }

    @Test
    fun phoneCleaning() {
        val cases = listOf("+91 98290 12345", "+91-98290-12345", "098290 12345", "919829012345", "9829012345", "0091 98290 12345", "+1 415 555 0134")
        dump("D phones", cases.joinToString("\n") { "$it -> store ${PhoneUtil.forStorage(it)} | wa ${PhoneUtil.forWhatsApp(it)}" })
        assertEquals("9829012345", PhoneUtil.forStorage("+91 98290 12345"))
        assertEquals("919829012345", PhoneUtil.forWhatsApp("098290 12345"))
        assertEquals("9829012345", PhoneUtil.cleanInput("+91 98290-12345"))
        assertEquals("14155550134", PhoneUtil.forWhatsApp("+1 415 555 0134"))
    }
}

/** The new chat-style khata list. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xhdpi")
class KhataListShotTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val now = System.currentTimeMillis()
    private val parties = listOf(
        KhataParty(id = "c1", name = "Rahul Provision Store", phone = "9876501234", partyType = "CUSTOMER", balance = 48_250.0),
        KhataParty(id = "c2", name = "Sita Devi Kirana", phone = "9811100022", partyType = "CUSTOMER", balance = 18_400.0),
        KhataParty(id = "c3", name = "Gupta General Store", phone = "9822200033", partyType = "CUSTOMER", balance = 0.0),
        KhataParty(id = "c4", name = "Anil Bhai Hotel", phone = "9833300044", partyType = "CUSTOMER", balance = -2_000.0),
        KhataParty(id = "c5", name = "Meena Dairy", phone = "", partyType = "CUSTOMER", balance = 6_300.0),
        KhataParty(id = "c6", name = "Shyam Tea Stall", phone = "9844400055", partyType = "CUSTOMER", balance = 1_150.0)
    )
    private val txns = listOf(
        sale("x1", "INV-201", now - 45 * DAY, 30_000.0, 0.0, party = "c1"),
        sale("x2", "INV-240", now - 2 * DAY, 18_250.0, 0.0, party = "c1"),
        sale("x3", "INV-238", now - 6 * DAY, 18_400.0, 0.0, party = "c2"),
        sale("x4", "INV-241", now - 3 * 60 * 60 * 1000, 4_200.0, 4_200.0, party = "c3"),
        sale("x5", "INV-230", now - 70 * DAY, 6_300.0, 0.0, party = "c5"),
        sale("x6", "INV-242", now - DAY, 3_150.0, 2_000.0, party = "c6")
    )
    private val entries = listOf(
        KhataEntry(id = "e1", partyId = "c4", entryType = "PAYMENT_RECEIVED", amount = 2_000.0, entryDateMs = now - 4 * DAY, note = "Advance")
    )
    private val tags = mapOf("c1" to listOf("FAV", "Hamesha udhar"), "c4" to listOf("Hotel / Dhaba"), "c5" to listOf("Hamesha udhar"))
    private val cats = listOf("Hamesha udhar", "Regular", "Wholesale", "Hotel / Dhaba")

    @androidx.compose.runtime.Composable
    private fun Screen() {
        NeoKhataListScreen(
            language = AppLanguage.HINGLISH, isSupplierBook = false, partiesState = UiState.Success(parties),
            transactions = txns, khataEntries = entries, profile = shopProfile, partyTags = tags, categories = cats,
            onSetPartyTags = { _, _ -> }, onSetCategories = {}, onOpenAddParty = {}, onOpenPartyDetail = {}, onBack = {}
        )
    }

    @Test fun khataListDark() = rule.shoot("khata_list_dark", dark = true) { Screen() }
    @Test fun khataListLight() = rule.shoot("khata_list_light", dark = false) { Screen() }
}
