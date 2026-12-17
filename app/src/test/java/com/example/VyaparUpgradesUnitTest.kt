package com.example

import com.example.data.model.BusinessTransaction
import com.example.data.model.KhataEntry
import com.example.data.model.Product
import com.example.data.model.UnitLevel
import com.example.ui.util.GstinValidator
import com.example.ui.util.KhataPassbookEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VyaparUpgradesUnitTest {

    @Test
    fun gstinValidator_validatesChecksumAndDecodesStatePanEntity() {
        val prefix = "24AAACC1206D1Z"
        val checkChar = GstinValidator.computeCheckChar(prefix)
        assertNotNull(checkChar)
        val validGstin = prefix + checkChar

        val analysis = GstinValidator.analyze(validGstin)
        assertTrue(analysis.isFullyValid)
        assertTrue(analysis.isChecksumValid)
        assertTrue(analysis.matchesPattern)
        assertEquals("24", analysis.stateCode)
        assertEquals("Gujarat", analysis.stateName)
        assertEquals("AAACC1206D", analysis.pan)
        assertEquals("Private / Public Company", analysis.entityTypeLabel)
    }

    @Test
    fun gstinValidator_rejectsBadCheckDigitAndUnknownState() {
        val prefix = "27AABCU9603R1Z"
        val checkChar = GstinValidator.computeCheckChar(prefix)!!
        val wrongChar = if (checkChar == '0') '1' else '0'
        val badChecksum = GstinValidator.analyze(prefix + wrongChar)
        assertTrue(badChecksum.hasValidLength)
        assertFalse(badChecksum.isChecksumValid)
        assertFalse(badChecksum.isFullyValid)
        assertEquals("Maharashtra", badChecksum.stateName)

        val unknownPrefix = "98AABCU9603R1Z"
        val unknownCheck = GstinValidator.computeCheckChar(unknownPrefix)!!
        val unknownState = GstinValidator.analyze(unknownPrefix + unknownCheck)
        assertFalse(unknownState.isFullyValid)
        assertEquals("", unknownState.stateName)
    }

    @Test
    fun productWeightNaturalFormatting_hidesRawGramsForKiranaBags() {
        val sugar = Product(
            name = "Sugar 50Kg Bag",
            isWeightBased = true,
            weightMinGrams = 100,
            unitLevels = 4,
            unit1Name = "g",
            unit2Name = "100g",
            unit3Name = "Kg",
            unit4Name = "Bag",
            unit1PerUnit2 = 100L,
            unit2PerUnit3 = 10L,
            unit3PerUnit4 = 50L,
            stockTotalPieces = 500_000L // 10 bags * 50 Kg
        )

        assertTrue(sugar.isKiranaWeightMode())
        assertEquals("10 Bags (500 Kg)", sugar.formattedNaturalWeight())
        assertEquals("10 Bags (500 Kg)", sugar.formattedStockSummary(improvizedMode = true))

        val kiranaLevels = sugar.displayLevels(improvizedMode = true)
        assertFalse(kiranaLevels.contains(UnitLevel.LEVEL_1))
        assertEquals(listOf(UnitLevel.LEVEL_2, UnitLevel.LEVEL_3, UnitLevel.LEVEL_4), kiranaLevels)

        val spice = sugar.copy(name = "Green Elaichi", weightMinGrams = 1)
        assertFalse(spice.isKiranaWeightMode())
        assertEquals(
            listOf(UnitLevel.LEVEL_1, UnitLevel.LEVEL_2, UnitLevel.LEVEL_3, UnitLevel.LEVEL_4),
            spice.displayLevels(improvizedMode = true)
        )
    }

    @Test
    fun oddPackCarton_computesExactIntegerPiecesWithoutFractions() {
        val rajshree = Product(
            name = "Rajshree Rs20",
            unitLevels = 3,
            unit1Name = "Pkt",
            unit2Name = "Sack",
            unit3Name = "Ctn",
            unit1PerUnit2 = 50L,
            unit2PerUnit3 = 2L,
            extraPiecesPerUnit3 = 1L,
            stockTotalPieces = 202L
        )

        assertEquals(50L, rajshree.piecesInLevel(UnitLevel.LEVEL_2))
        assertEquals(101L, rajshree.piecesInLevel(UnitLevel.LEVEL_3))
        assertTrue(rajshree.hasExtraPackPieces())
    }

    @Test
    fun khataPassbookEngine_tracksExactFifoAndAdvanceWithoutDoubleCounting() {
        // Day 1: 12k udhar -> +12,000
        // Day 2: 15k udhar -> +27,000
        // Day 5: 30k cash FIFO [FIFO:SL-1=12000,SL-2=15000] -> -3,000 (3k Advance)
        // Day 6: 14k bill & 15k paid (excessAdvanceAmount = 1,000) -> -4,000 (4k Advance)
        val dayMs = 86_400_000L
        val base = 1_760_000_000_000L // fixed timestamp

        val txns = listOf(
            BusinessTransaction(
                id = "t1",
                type = "SALE",
                billNumber = "SL-1",
                billDateMs = base,
                totalAmount = 12000.0,
                paidAmount = 12000.0, // settled via FIFO
                udharAmount = 0.0,
                paymentStatus = "PAID",
                itemsSummary = "Item A"
            ),
            BusinessTransaction(
                id = "t2",
                type = "SALE",
                billNumber = "SL-2",
                billDateMs = base + 1 * dayMs,
                totalAmount = 15000.0,
                paidAmount = 15000.0, // settled via FIFO
                udharAmount = 0.0,
                paymentStatus = "PAID",
                itemsSummary = "Item B"
            ),
            BusinessTransaction(
                id = "t3",
                type = "SALE",
                billNumber = "SL-3",
                billDateMs = base + 5 * dayMs,
                totalAmount = 14000.0,
                paidAmount = 15000.0,
                udharAmount = 0.0,
                excessAdvanceAmount = 1000.0,
                paymentMode = "CASH",
                paymentStatus = "PAID",
                itemsSummary = "Item C"
            )
        )
        val entries = listOf(
            KhataEntry(
                id = "e1",
                entryType = "PAYMENT_RECEIVED",
                amount = 30000.0,
                note = "Cash Jama [FIFO:SL-1=12000,SL-2=15000]",
                entryDateMs = base + 4 * dayMs
            )
        )

        val rows = KhataPassbookEngine.buildAllRows(
            partyBalance = -4000.0,
            partyTransactions = txns,
            partyEntries = entries,
            fallbackNowMs = base
        )

        // No Opening residual should be invented because zero double-counting happened!
        assertFalse(rows.any { it.id == "opening_residual" })
        assertEquals(5, rows.size) // SL-1, SL-2, Day5 30k Jama, SL-3, Paid 15k on SL-3
        assertEquals(12000.0, rows[0].runningBalance, 0.01)
        assertEquals(27000.0, rows[1].runningBalance, 0.01)
        assertEquals(-3000.0, rows[2].runningBalance, 0.01)
        assertEquals(11000.0, rows[3].runningBalance, 0.01)
        assertEquals(-4000.0, rows[4].runningBalance, 0.01)
        assertTrue(rows[2].subtitle.contains("Settled SL-1, SL-2"))
        assertTrue(rows[4].subtitle.contains("Extra Advance"))
    }

    @Test
    fun khataPassbookEngine_weekDropdownAndClearToggleExpandToUpperWeek() {
        val weekMs = 7L * 86_400_000L
        val mondayWeek1 = 1_760_313_600_000L // Mon Oct 13 2025 00:00 GMT approx (bucketed locally)
        val bounds1 = KhataPassbookEngine.weekBoundsFor(mondayWeek1)
        val week1Mid = bounds1.first + 86_400_000L
        val week2Mid = bounds1.first + weekMs + 86_400_000L

        val txns = listOf(
            BusinessTransaction(id = "tw1", type = "SALE", billNumber = "W1", billDateMs = week1Mid, totalAmount = 5000.0),
            BusinessTransaction(id = "tw2", type = "SALE", billNumber = "W2", billDateMs = week2Mid, totalAmount = 7000.0)
        )
        val rows = KhataPassbookEngine.buildAllRows(
            partyBalance = 12000.0,
            partyTransactions = txns,
            partyEntries = emptyList(),
            fallbackNowMs = week2Mid
        )
        val buckets = KhataPassbookEngine.buildWeekBuckets(rows, nowMs = week2Mid)
        assertEquals(2, buckets.size)
        val week2BucketId = buckets[1].id

        val unclearSlice = KhataPassbookEngine.computeFilteredSlice(
            allRows = rows,
            weekBuckets = buckets,
            mode = KhataPassbookEngine.LedgerPeriodMode.WEEK_SELECT,
            selectedWeekId = week2BucketId,
            includeClearUpperWeek = false,
            customStartMs = week1Mid,
            customEndMs = week2Mid,
            partyBalance = 12000.0
        )
        assertEquals(1, unclearSlice.rows.size)
        assertEquals(5000.0, unclearSlice.openingBalance, 0.01)
        assertEquals(12000.0, unclearSlice.closingBalance, 0.01)

        // Turning Clear toggle ON pulls in the week immediately above (Week 1)
        val clearSlice = KhataPassbookEngine.computeFilteredSlice(
            allRows = rows,
            weekBuckets = buckets,
            mode = KhataPassbookEngine.LedgerPeriodMode.WEEK_SELECT,
            selectedWeekId = week2BucketId,
            includeClearUpperWeek = true,
            customStartMs = week1Mid,
            customEndMs = week2Mid,
            partyBalance = 12000.0
        )
        assertEquals(2, clearSlice.rows.size)
        assertEquals(0.0, clearSlice.openingBalance, 0.01)
        assertEquals(12000.0, clearSlice.closingBalance, 0.01)
        assertTrue(clearSlice.label.startsWith("Clear + Upper Week"))
    }
}

