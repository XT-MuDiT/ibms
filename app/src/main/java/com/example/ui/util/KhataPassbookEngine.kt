package com.example.ui.util

import com.example.data.model.BusinessTransaction
import com.example.data.model.KhataEntry
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object KhataPassbookEngine {

    private val FIFO_TAG_REGEX = Regex("\\s*\\[FIFO:([^\\]]+)\\]")
    private val INITIAL_BILL_NOTE_REGEX = Regex("^.+ \\(\\d+ d\\): .*")

    data class RawPassbookEvent(
        val id: String,
        val timestampMs: Long,
        val title: String,
        val subtitle: String,
        val delta: Double,
        val txnId: String? = null
    )

    data class WeekBucket(
        val id: String,
        val startMs: Long,
        val endMs: Long,
        val label: String,
        val rowCount: Int,
        val isCurrentWeek: Boolean
    )

    data class PassbookSlice(
        val rows: List<InvoicePdfGenerator.PartyStatementRow>,
        val openingBalance: Double,
        val closingBalance: Double,
        val label: String
    )

    enum class LedgerPeriodMode {
        WEEK_SELECT,
        SINCE_ZERO,
        CUSTOM,
        ALL
    }

    /**
     * Parses `[FIFO:S-001=12000,S-002=15000]` tokens attached to lump-sum payment KhataEntries
     * and matches them back to each bill so bill-settlement tracking & running-balance passbook
     * NEVER double-count payments.
     */
    fun parseFifoAllocations(note: String): List<Pair<String, Double>> {
        val m = FIFO_TAG_REGEX.find(note) ?: return emptyList()
        val payload = m.groupValues.getOrNull(1).orEmpty()
        return payload.split(",").mapNotNull { token ->
            val parts = token.split("=")
            if (parts.size != 2) return@mapNotNull null
            val key = parts[0].trim()
            val amt = parts[1].trim().toDoubleOrNull() ?: return@mapNotNull null
            if (key.isNotBlank() && amt > 0.0) key to amt else null
        }
    }

    fun stripFifoTag(note: String): String {
        val allocs = parseFifoAllocations(note)
        val clean = FIFO_TAG_REGEX.replace(note, "").trim()
        return if (allocs.isEmpty()) {
            clean
        } else {
            val settledBills = allocs.joinToString(", ") { it.first }
            if (clean.isNotBlank()) "$clean • Settled $settledBills" else "Settled $settledBills"
        }
    }

    fun buildAllRows(
        partyBalance: Double,
        partyTransactions: List<BusinessTransaction>,
        partyEntries: List<KhataEntry>,
        fallbackNowMs: Long = System.currentTimeMillis()
    ): List<InvoicePdfGenerator.PartyStatementRow> {
        val keptEntries = partyEntries.filter { entry ->
            !INITIAL_BILL_NOTE_REGEX.matches(entry.note)
        }

        // Precompute FIFO allocations summed per bill key (billNumber or id prefix)
        val fifoByBillKey = mutableMapOf<String, Double>()
        keptEntries.forEach { entry ->
            parseFifoAllocations(entry.note).forEach { (billKey, allocAmt) ->
                fifoByBillKey[billKey] = (fifoByBillKey[billKey] ?: 0.0) + allocAmt
            }
        }

        val rawEvents = mutableListOf<RawPassbookEvent>()
        partyTransactions.forEach { txn ->
            val ts = txn.effectiveBillDateMs().let { if (it > 0L) it else fallbackNowMs }
            val billLabel = txn.billNumber.ifBlank { if (txn.type == "SALE") "Sale Bill" else "Purchase Bill" }
            val billShortId = txn.id.take(6)

            val directSettleSum = if (txn.billNumber.isNotBlank()) {
                keptEntries.filter { it.note.startsWith("${txn.billNumber} (") }.sumOf { it.amount }
            } else 0.0
            val fifoSettleSum = (fifoByBillKey[txn.billNumber] ?: 0.0) +
                (if (billShortId.isNotBlank() && billShortId != txn.billNumber) fifoByBillKey[billShortId] ?: 0.0 else 0.0)

            val settledViaEntries = directSettleSum + fifoSettleSum
            val initialPaid = (txn.paidAmount - settledViaEntries).coerceAtLeast(0.0)

            val couponNote = if (txn.couponAmount > 0.01) "Coupon -${formatPlainInr(txn.couponAmount)}" else null
            val itemsSnippet = txn.itemsSummary.take(45).takeIf { it.isNotBlank() }
            val subText = listOfNotNull(itemsSnippet, couponNote)
                .joinToString(" • ")
                .ifBlank { if (txn.type == "SALE") "Sales Invoice" else "Purchase Bill" }

            val billDelta = if (txn.type == "SALE") txn.totalAmount else -txn.totalAmount
            rawEvents += RawPassbookEvent(
                id = "txn_bill_${txn.id}",
                timestampMs = ts,
                title = "${if (txn.type == "SALE") "Sale" else "Purchase"} $billLabel",
                subtitle = subText,
                delta = billDelta,
                txnId = txn.id
            )
            if (initialPaid > 0.01) {
                val paidDelta = if (txn.type == "SALE") -initialPaid else initialPaid
                rawEvents += RawPassbookEvent(
                    id = "txn_paid_${txn.id}",
                    timestampMs = ts + 1L,
                    title = "Paid on $billLabel (${txn.paymentMode})",
                    subtitle = if (txn.excessAdvanceAmount > 0.5) {
                        "Includes +${formatPlainInr(txn.excessAdvanceAmount)} Extra Advance"
                    } else {
                        "Upfront payment"
                    },
                    delta = paidDelta,
                    txnId = txn.id
                )
            }
        }

        keptEntries.forEach { entry ->
            val ts = entry.effectiveDateMs().let { if (it > 0L) it else fallbackNowMs }
            val delta = when (entry.entryType) {
                "UDHAR_GIVEN", "PAYMENT_PAID" -> entry.amount
                "PAYMENT_RECEIVED", "CREDIT_TAKEN" -> -entry.amount
                else -> 0.0
            }
            val friendlyTitle = when (entry.entryType) {
                "PAYMENT_RECEIVED" -> tx("Jama Received", "Payment received")
                "PAYMENT_PAID" -> "Payment Paid"
                "UDHAR_GIVEN" -> tx("Udhar / Debit Entry", "Credit / debit entry")
                "CREDIT_TAKEN" -> "Credit Entry"
                else -> entry.entryType
            }
            val cleanNote = stripFifoTag(entry.note)
            rawEvents += RawPassbookEvent(
                id = "entry_${entry.id}",
                timestampMs = ts,
                title = friendlyTitle,
                subtitle = cleanNote.ifBlank { entry.staffName },
                delta = delta,
                txnId = null
            )
        }

        val sortedEvents = rawEvents.sortedBy { it.timestampMs }
        val eventsSum = sortedEvents.sumOf { it.delta }
        val openingResidual = partyBalance - eventsSum
        val finalList = mutableListOf<RawPassbookEvent>()
        if (abs(openingResidual) > 0.5) {
            val firstTs = sortedEvents.firstOrNull()?.timestampMs?.minus(1L) ?: fallbackNowMs
            finalList += RawPassbookEvent(
                id = "opening_residual",
                timestampMs = firstTs,
                title = "Opening Balance",
                subtitle = "Prior ledger adjustment",
                delta = openingResidual,
                txnId = null
            )
        }
        finalList += sortedEvents

        var running = 0.0
        return finalList.map { ev ->
            running += ev.delta
            InvoicePdfGenerator.PartyStatementRow(
                id = ev.id,
                timestampMs = ev.timestampMs,
                title = ev.title,
                subtitle = ev.subtitle,
                delta = ev.delta,
                runningBalance = running,
                txnId = ev.txnId
            )
        }
    }

    /**
     * Builds calendar Monday-to-Sunday week buckets ordered chronologically oldest -> newest
     * so any preceding week appears cleanly "above" a selected week in dropdowns.
     */
    fun buildWeekBuckets(
        rows: List<InvoicePdfGenerator.PartyStatementRow>,
        nowMs: Long = System.currentTimeMillis()
    ): List<WeekBucket> {
        val currentBounds = weekBoundsFor(nowMs)
        val grouped = linkedMapOf<Long, MutableList<InvoicePdfGenerator.PartyStatementRow>>()
        rows.forEach { row ->
            val bounds = weekBoundsFor(row.timestampMs)
            grouped.getOrPut(bounds.first) { mutableListOf() }.add(row)
        }
        grouped.putIfAbsent(currentBounds.first, mutableListOf())

        val fmt = SimpleDateFormat("dd MMM", Locale.getDefault())
        return grouped.entries
            .sortedBy { it.key }
            .map { (startMs, weekRows) ->
                val endMs = weekBoundsFor(startMs).second
                val isCurrent = startMs == currentBounds.first
                val rangeLbl = "${fmt.format(Date(startMs))} – ${fmt.format(Date(endMs))}"
                val displayLbl = if (isCurrent) "$rangeLbl (This Week)" else rangeLbl
                WeekBucket(
                    id = startMs.toString(),
                    startMs = startMs,
                    endMs = endMs,
                    label = displayLbl,
                    rowCount = weekRows.size,
                    isCurrentWeek = isCurrent
                )
            }
    }

    /**
     * Computes filtered ledger slice.
     * When [includeClearUpperWeek] is true ("Clear" toggle ON), expands the selected week (or active window)
     * upward to also include the immediately preceding calendar week ("uske upar wala week").
     */
    fun computeFilteredSlice(
        allRows: List<InvoicePdfGenerator.PartyStatementRow>,
        weekBuckets: List<WeekBucket>,
        mode: LedgerPeriodMode,
        selectedWeekId: String,
        includeClearUpperWeek: Boolean,
        customStartMs: Long,
        customEndMs: Long,
        partyBalance: Double
    ): PassbookSlice {
        if (allRows.isEmpty()) {
            return PassbookSlice(emptyList(), partyBalance, partyBalance, "No Entries")
        }
        return when (mode) {
            LedgerPeriodMode.WEEK_SELECT -> {
                val targetIdx = weekBuckets.indexOfFirst { it.id == selectedWeekId }
                    .let { if (it >= 0) it else weekBuckets.lastIndex }
                if (targetIdx < 0) {
                    PassbookSlice(allRows, 0.0, allRows.last().runningBalance, "All Entries")
                } else {
                    val targetWeek = weekBuckets[targetIdx]
                    val startBucketIdx = if (includeClearUpperWeek && targetIdx > 0) targetIdx - 1 else targetIdx
                    val startMs = weekBuckets[startBucketIdx].startMs
                    val endMs = targetWeek.endMs
                    val beforeIdx = allRows.indexOfLast { it.timestampMs < startMs }
                    val open = if (beforeIdx >= 0) allRows[beforeIdx].runningBalance else 0.0
                    val slice = allRows.filter { it.timestampMs in startMs..endMs }
                    val close = slice.lastOrNull()?.runningBalance ?: open
                    val label = if (includeClearUpperWeek && targetIdx > 0) {
                        val upperWeek = weekBuckets[startBucketIdx]
                        "Clear + Upper Week (${upperWeek.label.substringBefore(" (")} → ${targetWeek.label.substringBefore(" (")})"
                    } else {
                        targetWeek.label
                    }
                    PassbookSlice(slice, open, close, label)
                }
            }
            LedgerPeriodMode.SINCE_ZERO -> {
                val lastZeroIdx = if (abs(partyBalance) < 0.5) {
                    val lastIdx = allRows.lastIndex
                    allRows.dropLast(1).indexOfLast { abs(it.runningBalance) < 0.5 }
                        .takeIf { it < lastIdx } ?: -1
                } else {
                    allRows.indexOfLast { abs(it.runningBalance) < 0.5 }
                }
                val baseSlice = if (lastZeroIdx >= 0 && lastZeroIdx < allRows.lastIndex) {
                    allRows.subList(lastZeroIdx + 1, allRows.size)
                } else {
                    allRows
                }
                if (includeClearUpperWeek && baseSlice.isNotEmpty()) {
                    val anchorTs = baseSlice.first().timestampMs
                    val anchorBounds = weekBoundsFor(anchorTs)
                    val prevWeekStart = anchorBounds.first - 7L * 24L * 60L * 60L * 1000L
                    val beforeIdx = allRows.indexOfLast { it.timestampMs < prevWeekStart }
                    val open = if (beforeIdx >= 0) allRows[beforeIdx].runningBalance else 0.0
                    val expanded = allRows.filter { it.timestampMs >= prevWeekStart }
                    val close = expanded.lastOrNull()?.runningBalance ?: open
                    PassbookSlice(expanded, open, close, "Clear + Week Above Since ₹0")
                } else {
                    val open = if (lastZeroIdx >= 0) allRows[lastZeroIdx].runningBalance else 0.0
                    val close = baseSlice.lastOrNull()?.runningBalance ?: open
                    PassbookSlice(baseSlice, open, close, "Since Last ₹0 (Unclear)")
                }
            }
            LedgerPeriodMode.CUSTOM -> {
                val s = minOf(customStartMs, customEndMs)
                val e = maxOf(customStartMs, customEndMs)
                val effectiveStart = if (includeClearUpperWeek) s - 7L * 24L * 60L * 60L * 1000L else s
                val beforeIdx = allRows.indexOfLast { it.timestampMs < effectiveStart }
                val open = if (beforeIdx >= 0) allRows[beforeIdx].runningBalance else 0.0
                val slice = allRows.filter { it.timestampMs in effectiveStart..e }
                val close = slice.lastOrNull()?.runningBalance ?: open
                val fmt = SimpleDateFormat("dd MMM", Locale.getDefault())
                val lbl = "${fmt.format(Date(effectiveStart))} - ${fmt.format(Date(e))}"
                PassbookSlice(slice, open, close, lbl)
            }
            LedgerPeriodMode.ALL -> {
                val close = allRows.last().runningBalance
                PassbookSlice(allRows, 0.0, close, "All Entries")
            }
        }
    }

    fun weekBoundsFor(timestampMs: Long): Pair<Long, Long> {
        val cal = Calendar.getInstance().apply {
            firstDayOfWeek = Calendar.MONDAY
            timeInMillis = timestampMs.coerceAtLeast(0L)
            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val start = cal.timeInMillis
        cal.add(Calendar.DAY_OF_YEAR, 6)
        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59)
        cal.set(Calendar.MILLISECOND, 999)
        val end = cal.timeInMillis
        return start to end
    }

    private fun formatPlainInr(amount: Double): String {
        val rounded = kotlin.math.round(amount).toLong()
        val fmt = NumberFormat.getNumberInstance(Locale("en", "IN"))
        return "₹${fmt.format(rounded)}"
    }
}
