package com.example.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductUnitMathTest {

    @Test
    fun rajshreePack_twoSacksPlusOneExtra_calculatesExact101Packets() {
        val rajshree = Product(
            name = "Rajshree Rs20",
            unitLevels = 3,
            unit1Name = "Pkt",
            unit2Name = "Sack",
            unit3Name = "Ctn",
            unit1PerUnit2 = 50L,
            unit2PerUnit3 = 2L,
            extraPiecesPerUnit3 = 1L,
            stockTotalPieces = 101L,
            cp3 = 1818.0,
            sp3 = 1919.0
        )

        assertTrue(rajshree.hasExtraPackPieces())
        assertEquals(1L, rajshree.piecesInLevel(UnitLevel.LEVEL_1))
        assertEquals(50L, rajshree.piecesInLevel(UnitLevel.LEVEL_2))
        assertEquals(101L, rajshree.piecesInLevel(UnitLevel.LEVEL_3))

        // Exact cost & selling rate per base packet without decimal drift
        assertEquals(18.0, rajshree.effectiveCpForLevel(UnitLevel.LEVEL_1), 0.001)
        assertEquals(19.0, rajshree.effectiveSpForLevel(UnitLevel.LEVEL_1), 0.001)
        assertEquals(900.0, rajshree.effectiveCpForLevel(UnitLevel.LEVEL_2), 0.001)
        assertEquals(950.0, rajshree.effectiveSpForLevel(UnitLevel.LEVEL_2), 0.001)

        // Exact stock breakdown: 101 -> 1 Ctn; after selling 1 Pkt -> 2 Sack; after selling 1 Sack -> 1 Sack + 1 Pkt
        assertEquals("1 Ctn", rajshree.formattedStockBreakdown())
        assertEquals("2 Sack", rajshree.copy(stockTotalPieces = 100L).formattedStockBreakdown())
        assertEquals("1 Sack • 1 Pkt", rajshree.copy(stockTotalPieces = 51L).formattedStockBreakdown())
    }

    @Test
    fun oddAndEvenExtraPieces_threeSacksPlusFiveAndEightExtra_exactIntegerCounts() {
        val oddExtra = Product(
            name = "Masala Odd Extra",
            unitLevels = 3,
            unit1Name = "Pkt",
            unit2Name = "Sack",
            unit3Name = "Ctn",
            unit1PerUnit2 = 50L,
            unit2PerUnit3 = 3L,
            extraPiecesPerUnit3 = 5L,
            stockTotalPieces = 155L
        )
        assertEquals(155L, oddExtra.piecesInLevel(UnitLevel.LEVEL_3))
        assertEquals("1 Ctn", oddExtra.formattedStockBreakdown())

        val evenExtra = oddExtra.copy(extraPiecesPerUnit3 = 8L, stockTotalPieces = 158L)
        assertEquals(158L, evenExtra.piecesInLevel(UnitLevel.LEVEL_3))
        assertEquals("1 Ctn", evenExtra.formattedStockBreakdown())
        assertEquals("3 Sack • 5 Pkt", evenExtra.copy(stockTotalPieces = 155L).formattedStockBreakdown())
    }

    @Test
    fun weightProduct_25kgAnd3kgBag_derivesExact1KgAnd100gRates() {
        val sugar25Kg = Product(
            name = "Sugar 25Kg",
            unitLevels = 4,
            unit1Name = "g",
            unit2Name = "100g",
            unit3Name = "Kg",
            unit4Name = "Bag",
            unit1PerUnit2 = 100L,
            unit2PerUnit3 = 10L,
            unit3PerUnit4 = 25L,
            isWeightBased = true,
            stockTotalPieces = 25_000L,
            cp4 = 1250.0,
            sp4 = 1500.0
        )

        assertTrue(sugar25Kg.isWeightProduct())
        assertEquals(100L, sugar25Kg.piecesInLevel(UnitLevel.LEVEL_2))
        assertEquals(1_000L, sugar25Kg.piecesInLevel(UnitLevel.LEVEL_3))
        assertEquals(25_000L, sugar25Kg.piecesInLevel(UnitLevel.LEVEL_4))
        assertEquals(50.0, sugar25Kg.effectiveCpForLevel(UnitLevel.LEVEL_3), 0.001)
        assertEquals(60.0, sugar25Kg.effectiveSpForLevel(UnitLevel.LEVEL_3), 0.001)
        assertEquals(5.0, sugar25Kg.effectiveCpForLevel(UnitLevel.LEVEL_2), 0.001)
        assertEquals(6.0, sugar25Kg.effectiveSpForLevel(UnitLevel.LEVEL_2), 0.001)

        val spice3Kg = sugar25Kg.copy(
            name = "Haldi 3Kg",
            unit3PerUnit4 = 3L,
            stockTotalPieces = 3_000L,
            cp4 = 300.0,
            sp4 = 360.0
        )
        assertEquals(3_000L, spice3Kg.piecesInLevel(UnitLevel.LEVEL_4))
        assertEquals(100.0, spice3Kg.effectiveCpForLevel(UnitLevel.LEVEL_3), 0.001)
        assertEquals(120.0, spice3Kg.effectiveSpForLevel(UnitLevel.LEVEL_3), 0.001)
        assertEquals(10.0, spice3Kg.effectiveCpForLevel(UnitLevel.LEVEL_2), 0.001)
        assertEquals(12.0, spice3Kg.effectiveSpForLevel(UnitLevel.LEVEL_2), 0.001)
    }
}
