package com.example.ui.util

import com.example.data.model.AppLanguage
import com.example.data.model.BusinessProfile
import com.example.data.model.BusinessTransaction
import com.example.data.model.KhataEntry
import com.example.data.model.KhataParty
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Indian mobile numbers, the way people actually type or copy them:
 * "+91 98765 43210", "098765-43210", "0091 9876543210", "(+91) 98765 43210" all become "9876543210".
 */
object PhoneUtil {
    fun normalizeIndian(raw: String?): String {
        val trimmed = raw.orEmpty().trim()
        val digits = trimmed.filter(Char::isDigit)
        if (digits.isBlank()) return ""
        // A number written with another country's code (+1, +44, +971 …) is kept whole.
        if (trimmed.startsWith("+") && !trimmed.startsWith("+91") && digits.length > 10) return digits
        if (trimmed.startsWith("00") && !digits.startsWith("0091") && digits.length > 12) return digits.drop(2)
        var d = digits
        if (d.startsWith("0091") && d.length >= 14) d = d.drop(4)
        if (d.length == 12 && d.startsWith("91")) d = d.drop(2)
        if (d.length == 11 && d.startsWith("0")) d = d.drop(1)
        return if (d.length > 10 && d.length < 13) d.takeLast(10) else d
    }

    /** Number for WhatsApp links: country code + 10 digits, or "" if there is no usable number. */
    fun forWhatsApp(raw: String?): String {
        val n = normalizeIndian(raw)
        return when {
            n.length == 10 -> "91$n"
            n.length >= 11 -> n
            else -> ""
        }
    }

    /** What to keep in the party's record: 10 digits for an Indian number, else the number as given. */
    fun forStorage(raw: String?): String {
        val n = normalizeIndian(raw)
        return if (n.length == 10) n else raw.orEmpty().trim().filter { it.isDigit() || it == '+' }.take(16)
    }

    /**
     * For a phone text field: a pasted or picked "+91 98765-43210" turns into "9876543210" at once,
     * while plain typing is left alone.
     */
    fun cleanInput(raw: String): String {
        val digits = raw.filter(Char::isDigit)
        val n = normalizeIndian(raw)
        val looksFormatted = raw.any { !it.isDigit() } ||
            (digits.length == 12 && digits.startsWith("91")) ||
            (digits.length == 11 && digits.startsWith("0"))
        if (n.length == 10 && looksFormatted) return n
        return raw.filter { it.isDigit() || it == '+' }.take(16)
    }

    /** "98765 43210" for display. */
    fun pretty(raw: String?): String {
        val n = normalizeIndian(raw)
        return if (n.length == 10) "${n.take(5)} ${n.drop(5)}" else raw.orEmpty().trim()
    }
}

/**
 * Bill-wise khata worked out from the passbook: every bill and every payment in date order,
 * payments made with a bill go to that bill first, every other payment goes to the OLDEST unpaid
 * bill first (FIFO), and anything paid beyond all dues becomes an advance for the next bills.
 *
 * Amounts here are "owed": positive means the customer owes the shop (or the shop owes the supplier).
 */
object KhataLedger {

    data class OpenItem(
        val key: String,
        val label: String,
        val dateMs: Long,
        val original: Double,
        val remaining: Double,
        val txnId: String?
    ) {
        val isPartlyPaid: Boolean get() = remaining < original - 0.5
    }

    data class Position(
        val owedNow: Double,
        val openItems: List<OpenItem>,
        val clearedSinceLastZero: List<OpenItem>,
        val advance: Double,
        val lastClearMs: Long?,
        val lastPaymentMs: Long?,
        val lastPaymentAmount: Double,
        val rows: List<InvoicePdfGenerator.PartyStatementRow>
    ) {
        val oldestOpenAgeDays: Int
            get() = openItems.minOfOrNull { it.dateMs }?.let { ((System.currentTimeMillis() - it) / DAY_MS).toInt().coerceAtLeast(0) } ?: -1
    }

    data class BillStory(
        val billTotal: Double,
        val coupon: Double,
        val before: Double,
        val paidNow: Double,
        val after: Double,
        val owedToday: Double,
        val hasLaterEntries: Boolean
    )

    private const val DAY_MS = 24L * 60L * 60L * 1000L

    fun owedSign(party: KhataParty): Double = if (party.partyType == "SUPPLIER") -1.0 else 1.0

    private class Item(val key: String, val label: String, val dateMs: Long, val original: Double, var remaining: Double, val txnId: String?)

    fun position(
        party: KhataParty,
        partyTransactions: List<BusinessTransaction>,
        partyEntries: List<KhataEntry>
    ): Position {
        val sign = owedSign(party)
        val rows = KhataPassbookEngine.buildAllRows(party.balance, partyTransactions, partyEntries)
        val txnById = partyTransactions.associateBy { it.id }
        val queue = ArrayDeque<Item>()
        val allItems = mutableListOf<Item>()
        var advance = 0.0
        var running = 0.0
        var lastClearIndex = -1
        var lastPaymentMs: Long? = null
        var lastPaymentAmount = 0.0
        val itemIndexAtRow = mutableListOf<Int>()

        rows.forEachIndexed { idx, row ->
            val d = row.delta * sign
            if (d > 0.009) {
                val txn = row.txnId?.let { txnById[it] }
                val label = when {
                    txn != null -> txn.billNumber.ifBlank { "Bill ${txn.id.take(5)}" }
                    row.id == "opening_residual" -> "Purana baaki"
                    else -> "Udhar entry"
                }
                val applied = min(advance, d)
                advance -= applied
                val item = Item(row.id, label, row.timestampMs, d, d - applied, row.txnId)
                allItems += item
                if (item.remaining > 0.009) queue.addLast(item)
            } else if (d < -0.009) {
                var pay = -d
                lastPaymentMs = row.timestampMs
                lastPaymentAmount = pay
                // A payment taken with a bill pays that bill first.
                if (row.id.startsWith("txn_paid_") && row.txnId != null) {
                    val own = queue.firstOrNull { it.txnId == row.txnId && it.key.startsWith("txn_bill_") }
                    if (own != null) {
                        val take = min(pay, own.remaining)
                        own.remaining -= take
                        pay -= take
                        if (own.remaining <= 0.009) queue.remove(own)
                    }
                }
                // The rest goes to the oldest unpaid bill first.
                while (pay > 0.009 && queue.isNotEmpty()) {
                    val head = queue.first()
                    val take = min(pay, head.remaining)
                    head.remaining -= take
                    pay -= take
                    if (head.remaining <= 0.009) queue.removeFirst()
                }
                if (pay > 0.009) advance += pay
            }
            running += d
            if (abs(running) < 0.5 && idx < rows.lastIndex) lastClearIndex = idx
            itemIndexAtRow += allItems.size
        }

        val owedNow = rows.lastOrNull()?.runningBalance?.times(sign) ?: party.balance * sign
        val lastClearMs = if (lastClearIndex >= 0) rows[lastClearIndex].timestampMs else null
        val itemsAfterClear = if (lastClearIndex >= 0) allItems.drop(itemIndexAtRow[lastClearIndex]) else allItems
        val cleared = itemsAfterClear.filter { it.remaining <= 0.009 && it.key.startsWith("txn_bill_") }

        fun Item.snapshot() = OpenItem(key, label, dateMs, original, max(0.0, remaining), txnId)
        return Position(
            owedNow = owedNow,
            openItems = queue.map { it.snapshot() },
            clearedSinceLastZero = cleared.map { it.snapshot() },
            advance = advance,
            lastClearMs = lastClearMs,
            lastPaymentMs = lastPaymentMs,
            lastPaymentAmount = lastPaymentAmount,
            rows = rows
        )
    }

    /** Before / paid / after for one bill, read off the same passbook the party screen shows. */
    fun billStory(
        txn: BusinessTransaction,
        party: KhataParty?,
        partyTransactions: List<BusinessTransaction>,
        partyEntries: List<KhataEntry>
    ): BillStory {
        val billTotal = txn.totalAmount
        if (party == null) {
            return BillStory(billTotal, txn.couponAmount, 0.0, txn.paidAmount, (billTotal - txn.paidAmount).coerceAtLeast(0.0), (billTotal - txn.paidAmount).coerceAtLeast(0.0), false)
        }
        val sign = owedSign(party)
        val txns = if (partyTransactions.any { it.id == txn.id }) partyTransactions else partyTransactions + txn
        val rows = KhataPassbookEngine.buildAllRows(party.balance, txns, partyEntries)
        val billIdx = rows.indexOfFirst { it.id == "txn_bill_${txn.id}" }
        if (billIdx < 0) {
            val owed = party.balance * sign
            val net = billTotal - txn.paidAmount
            return BillStory(billTotal, txn.couponAmount, owed - net, txn.paidAmount, owed, owed, false)
        }
        val before = if (billIdx > 0) rows[billIdx - 1].runningBalance * sign else 0.0
        val paidIdx = rows.indexOfFirst { it.id == "txn_paid_${txn.id}" }
        val lastOwnIdx = max(billIdx, paidIdx)
        val paidNow = if (paidIdx >= 0) abs(rows[paidIdx].delta) else 0.0
        val after = rows[lastOwnIdx].runningBalance * sign
        val owedToday = rows.last().runningBalance * sign
        return BillStory(billTotal, txn.couponAmount, before, paidNow, after, owedToday, lastOwnIdx < rows.lastIndex)
    }
}

/** Ready-to-send WhatsApp texts with the shop's name on top and at the bottom. */
object KhataMessages {
    private const val LINE = "━━━━━━━━━━━━━━━"
    private val dateFmt = SimpleDateFormat("dd MMM yyyy", Locale("en", "IN"))
    private val shortDateFmt = SimpleDateFormat("dd MMM", Locale("en", "IN"))
    private const val MAX_OPEN_LINES = 10

    private fun shopName(profile: BusinessProfile?) = profile?.businessName?.trim()?.ifBlank { null } ?: "IBMS Store"

    private fun header(profile: BusinessProfile?): String = buildString {
        append("🧾 *").append(shopName(profile).uppercase()).append("*")
        val bits = listOfNotNull(
            profile?.businessAddress?.trim()?.takeIf { it.isNotBlank() }?.let { it.take(60) },
            profile?.mobileNumber?.trim()?.takeIf { it.isNotBlank() }?.let { "📞 ${PhoneUtil.pretty(it)}" }
        )
        if (bits.isNotEmpty()) append("\n").append(bits.joinToString(" · "))
        profile?.gstNumber?.trim()?.takeIf { it.isNotBlank() }?.let { append("\nGSTIN: ").append(it) }
    }

    private fun footer(profile: BusinessProfile?, language: AppLanguage): String = buildString {
        profile?.upiId?.trim()?.takeIf { it.isNotBlank() }?.let { append("💳 UPI: ").append(it).append("\n") }
        append(
            when (language) {
                AppLanguage.EN -> "🙏 Thank you! — *${shopName(profile)}*"
                AppLanguage.HI -> "🙏 धन्यवाद! — *${shopName(profile)}*"
                AppLanguage.HINGLISH -> "🙏 Dhanyawad! — *${shopName(profile)}*"
            }
        )
        append("\n_IBMS app se bheja gaya_")
    }

    private fun inr(v: Double) = formatInr(v)

    private fun clean(v: Double): String =
        if (abs(v - Math.rint(v)) < 0.001) Math.rint(v).toLong().toString()
        else String.format(Locale.US, "%.2f", v).trimEnd('0').trimEnd('.')

    private data class Words(
        val billNo: String, val billTotal: String, val coupon: String, val before: String, val total: String,
        val paidNow: String, val after: String, val nowLabel: String, val cleared: String, val advance: String,
        val openTitle: String, val outOf: String, val moreBills: String, val allPaid: String, val greeting: String,
        val summaryTitle: String, val totalDue: String, val clearedBills: String, val lastPay: String, val ask: String,
        val noDue: String
    )

    private fun words(language: AppLanguage, supplier: Boolean): Words = when (language) {
        AppLanguage.EN -> Words(
            billNo = "Bill", billTotal = "This bill", coupon = "Coupon", before = if (supplier) "Previous payable" else "Previous balance",
            total = "Total", paidNow = if (supplier) "Paid now" else "Received now", after = if (supplier) "Total payable now" else "Total balance now",
            nowLabel = "Balance as of today", cleared = "All clear ✅", advance = "Advance with us",
            openTitle = "Pending bills (oldest first)", outOf = "of", moreBills = "more older bills",
            allPaid = "Fully paid. Nothing pending ✅", greeting = "Hello", summaryTitle = "Account summary from",
            totalDue = if (supplier) "Total payable" else "Total due", clearedBills = "bills fully paid",
            lastPay = "Last payment", ask = "Kindly clear the dues at the earliest.", noDue = "No dues ✅"
        )
        AppLanguage.HI -> Words(
            billNo = "बिल", billTotal = "इस बिल का कुल", coupon = "कूपन", before = if (supplier) "पिछला देना" else "पिछला बाकी",
            total = "कुल", paidNow = if (supplier) "अभी दिया" else "अभी जमा", after = if (supplier) "अब कुल देना" else "अब कुल बाकी",
            nowLabel = "आज तक का बाकी", cleared = "पूरा साफ़ ✅", advance = "आपका एडवांस",
            openTitle = "बाकी बिल (पुराने से नए)", outOf = "में से", moreBills = "और पुराने बिल",
            allPaid = "पूरा भुगतान हो गया ✅", greeting = "नमस्ते", summaryTitle = "खाता हिसाब —",
            totalDue = if (supplier) "कुल देना" else "कुल बाकी", clearedBills = "बिल पूरे चुक गए",
            lastPay = "आखिरी जमा", ask = "कृपया जल्दी भुगतान करें।", noDue = "कोई बाकी नहीं ✅"
        )
        AppLanguage.HINGLISH -> Words(
            billNo = "Bill", billTotal = "Is bill ka total", coupon = "Coupon", before = if (supplier) "Pichhla dena" else "Pichhla baaki",
            total = "Kul", paidNow = if (supplier) "Abhi diya" else "Abhi jama", after = if (supplier) "Ab total dena" else "Ab total baaki",
            nowLabel = "Aaj tak ka baaki", cleared = "Sab clear ✅", advance = "Aapka advance",
            openTitle = "Baaki bills (purane se naye)", outOf = "me se", moreBills = "aur purane bills",
            allPaid = "Poora paid. Koi baaki nahi ✅", greeting = "Namaste", summaryTitle = "khata hisaab —",
            totalDue = if (supplier) "Kul dena" else "Kul baaki", clearedBills = "bill poore chuk gaye",
            lastPay = "Aakhri jama", ask = "Kripya jaldi payment karein.", noDue = "Koi baaki nahi ✅"
        )
    }

    private fun openLines(position: KhataLedger.Position, w: Words): String = buildString {
        val open = position.openItems
        if (open.isEmpty()) return@buildString
        append("📌 *").append(w.openTitle).append("*\n")
        val hidden = if (open.size > MAX_OPEN_LINES) open.dropLast(MAX_OPEN_LINES) else emptyList()
        val shown = if (open.size > MAX_OPEN_LINES) open.takeLast(MAX_OPEN_LINES) else open
        if (hidden.isNotEmpty()) {
            append("• ").append(hidden.size).append(" ").append(w.moreBills).append(" — ").append(inr(hidden.sumOf { it.remaining })).append("\n")
        }
        shown.forEach { item ->
            append("• ").append(item.label).append(" · ").append(shortDateFmt.format(Date(item.dateMs))).append(" — *").append(inr(item.remaining)).append("*")
            if (item.isPartlyPaid) append(" (").append(inr(item.original)).append(" ").append(w.outOf).append(")")
            append("\n")
        }
    }

    /**
     * Message for one bill: items, then the khata story in plain lines —
     * previous balance + this bill − paid now = balance now — and the bills still unpaid.
     */
    fun billMessage(
        txn: BusinessTransaction,
        party: KhataParty?,
        partyTransactions: List<BusinessTransaction>,
        partyEntries: List<KhataEntry>,
        profile: BusinessProfile?,
        language: AppLanguage
    ): String {
        val supplier = (party?.partyType ?: if (txn.type == "PURCHASE") "SUPPLIER" else "CUSTOMER") == "SUPPLIER"
        val w = words(language, supplier)
        val story = KhataLedger.billStory(txn, party, partyTransactions, partyEntries)
        val position = party?.let { KhataLedger.position(it, partyTransactions, partyEntries) }
        val lines = txn.parseLineItems()
        return buildString {
            append(header(profile)).append("\n").append(LINE).append("\n")
            append("*").append(w.billNo).append(" ").append(txn.billNumber.ifBlank { txn.id.take(6) }).append("* · ").append(dateFmt.format(Date(txn.effectiveBillDateMs()))).append("\n")
            append("👤 ").append(txn.partyName.ifBlank { party?.name ?: "Walk-in" }).append("\n")
            append(LINE).append("\n")
            if (lines.isNotEmpty()) {
                lines.forEachIndexed { i, l ->
                    append(i + 1).append(". ").append(l.productName).append(" — ").append(l.quantity).append(" ").append(l.unitName)
                        .append(" × ₹").append(clean(l.rate)).append(" = ").append(inr(l.lineTotal)).append("\n")
                }
            } else if (txn.itemsSummary.isNotBlank()) {
                append("• ").append(txn.itemsSummary).append("\n")
            }
            append(LINE).append("\n")
            append("🧮 *Hisaab*\n")
            if (story.coupon > 0.009) append(w.coupon).append(": − ").append(inr(story.coupon)).append("\n")
            append(w.billTotal).append(": ").append(inr(story.billTotal)).append("\n")
            if (abs(story.before) > 0.5) {
                if (story.before > 0) {
                    append(w.before).append(": + ").append(inr(story.before)).append("\n")
                } else {
                    append(w.advance).append(": − ").append(inr(-story.before)).append("\n")
                }
                append(w.total).append(": ").append(inr(story.before + story.billTotal)).append("\n")
            }
            if (story.paidNow > 0.009) {
                append(w.paidNow).append(" (").append(txn.paymentMode.lowercase().replaceFirstChar { it.uppercase() }).append("): − ").append(inr(story.paidNow)).append("\n")
            }
            append(LINE).append("\n")
            when {
                story.after > 0.5 -> append("💰 *").append(w.after).append(": ").append(inr(story.after)).append("*\n")
                story.after < -0.5 -> append("💚 *").append(w.advance).append(": ").append(inr(-story.after)).append("*\n")
                else -> append("✅ *").append(w.allPaid).append("*\n")
            }
            if (story.hasLaterEntries && abs(story.owedToday - story.after) > 0.5) {
                append(w.nowLabel).append(": *").append(if (story.owedToday >= 0) inr(story.owedToday) else "${w.advance} ${inr(-story.owedToday)}").append("*\n")
            }
            if (position != null && position.openItems.isNotEmpty() && position.owedNow > 0.5) {
                append(LINE).append("\n")
                append(openLines(position, w))
            }
            append(LINE).append("\n")
            append(footer(profile, language))
        }
    }

    /**
     * Reminder / statement: only what is still unpaid, oldest first, worked out bill-wise (FIFO),
     * so a big payment never brings back bills that were cleared long ago.
     */
    fun statementMessage(
        party: KhataParty,
        partyTransactions: List<BusinessTransaction>,
        partyEntries: List<KhataEntry>,
        profile: BusinessProfile?,
        language: AppLanguage
    ): String {
        val supplier = party.partyType == "SUPPLIER"
        val w = words(language, supplier)
        val position = KhataLedger.position(party, partyTransactions, partyEntries)
        return buildString {
            append(w.greeting).append(" ").append(party.name).append(" ji 🙏\n")
            append("*").append(shopName(profile)).append("* ").append(w.summaryTitle).append(" ").append(dateFmt.format(Date())).append("\n")
            append(LINE).append("\n")
            when {
                position.owedNow > 0.5 -> append("💰 *").append(w.totalDue).append(": ").append(inr(position.owedNow)).append("*\n")
                position.owedNow < -0.5 -> append("💚 *").append(w.advance).append(": ").append(inr(-position.owedNow)).append("*\n")
                else -> append("✅ *").append(w.noDue).append("*\n")
            }
            if (position.openItems.isNotEmpty() && position.owedNow > 0.5) {
                append("\n").append(openLines(position, w))
            }
            val cleared = position.clearedSinceLastZero
            if (cleared.isNotEmpty() && position.owedNow > 0.5) {
                append("✅ ").append(cleared.size).append(" ").append(w.clearedBills).append(" (").append(inr(cleared.sumOf { it.original })).append(")\n")
            }
            position.lastPaymentMs?.let { ms ->
                append("🧾 ").append(w.lastPay).append(": ").append(inr(position.lastPaymentAmount)).append(" · ").append(shortDateFmt.format(Date(ms))).append("\n")
            }
            append(LINE).append("\n")
            if (position.owedNow > 0.5 && !supplier) append(w.ask).append("\n")
            append(footer(profile, language))
        }
    }

    /** Period passbook (what the user picked on the party screen), with the shop's name on it. */
    fun passbookMessage(
        party: KhataParty,
        rows: List<InvoicePdfGenerator.PartyStatementRow>,
        periodLabel: String,
        openingBalance: Double,
        closingBalance: Double,
        profile: BusinessProfile?
    ): String {
        val sign = KhataLedger.owedSign(party)
        val supplier = party.partyType == "SUPPLIER"
        fun bal(v: Double): String {
            val owed = v * sign
            return when {
                abs(owed) < 0.5 -> "₹0 (clear)"
                owed > 0 -> "${inr(owed)} ${if (supplier) "dena" else "baaki"}"
                else -> "${inr(-owed)} advance"
            }
        }
        return buildString {
            append(header(profile)).append("\n").append(LINE).append("\n")
            append("📒 *").append(party.name).append("* — ").append(if (supplier) "supplier khata" else "khata").append("\n")
            append("Samay: ").append(periodLabel).append("\n")
            append("Shuru me: ").append(bal(openingBalance)).append("\n")
            append(LINE).append("\n")
            if (rows.isEmpty()) {
                append("Is samay me koi entry nahi.\n")
            } else {
                val shown = rows.takeLast(25)
                if (rows.size > shown.size) append("… ").append(rows.size - shown.size).append(" purani entries\n")
                shown.forEach { r ->
                    val d = r.delta * sign
                    append("• ").append(shortDateFmt.format(Date(r.timestampMs))).append(" ").append(r.title).append(": ")
                        .append(if (d >= 0) "+" else "−").append(inr(abs(r.delta))).append(" → ").append(bal(r.runningBalance)).append("\n")
                }
            }
            append(LINE).append("\n")
            append("💰 *Ant me: ").append(bal(closingBalance)).append("*\n")
            append(LINE).append("\n")
            append(footer(profile, AppLanguage.HINGLISH))
        }
    }
}
