package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import org.json.JSONArray
import org.json.JSONObject

enum class AppLanguage(val code: String, val label: String) {
    EN("EN", "English"),
    HI("HI", "हिन्दी"),
    HINGLISH("HINGLISH", "Hinglish");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: HINGLISH
    }
}

enum class ScreenPermission(val titleEn: String, val titleHi: String, val titleHinglish: String) {
    DASHBOARD("Dashboard & AI", "डैशबोर्ड और AI", "Dashboard & AI"),
    STOCK("Stock / Inventory", "स्टॉक इन्वेंटरी", "Stock Inventory"),
    PURCHASE("Purchase Bills", "खरीद बिल", "Purchase Bills"),
    SALES("Sales Bills", "बिक्री बिल", "Sales Bills"),
    REPORTS("Reports", "रिपोर्ट्स", "Reports"),
    CASHBOOK("Cashbook (Galla)", "कैशबुक (गल्ला)", "Cashbook (Galla)"),
    SUPPLIERS("Supplier Book", "सप्लायर खाता", "Supplier Book"),
    CUSTOMERS("Customer Book", "ग्राहक खाता", "Customer Book"),
    PROFILE("Profile & Settings", "प्रोफ़ाइल और सेटिंग", "Profile & Settings");

    fun label(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> titleEn
        AppLanguage.HI -> titleHi
        AppLanguage.HINGLISH -> titleHinglish
    }

    companion object {
        val ALL_NAMES: List<String> = entries.map { it.name }
    }
}

enum class RouteDay(val code: String, val labelEn: String, val labelHi: String) {
    NONE("", "No Fixed Day", "कोई तय दिन नहीं"),
    MON("MON", "Monday", "सोमवार"),
    TUE("TUE", "Tuesday", "मंगलवार"),
    WED("WED", "Wednesday", "बुधवार"),
    THU("THU", "Thursday", "गुरुवार"),
    FRI("FRI", "Friday", "शुक्रवार"),
    SAT("SAT", "Saturday", "शनिवार"),
    SUN("SUN", "Sunday", "रविवार");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.HI) labelHi else labelEn

    companion object {
        fun fromCode(code: String?): RouteDay =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: NONE

        fun todayCode(): String {
            val cal = java.util.Calendar.getInstance()
            return when (cal.get(java.util.Calendar.DAY_OF_WEEK)) {
                java.util.Calendar.MONDAY -> "MON"
                java.util.Calendar.TUESDAY -> "TUE"
                java.util.Calendar.WEDNESDAY -> "WED"
                java.util.Calendar.THURSDAY -> "THU"
                java.util.Calendar.FRIDAY -> "FRI"
                java.util.Calendar.SATURDAY -> "SAT"
                java.util.Calendar.SUNDAY -> "SUN"
                else -> ""
            }
        }
    }
}

enum class UnitLevel(val levelNumber: Int) {
    LEVEL_1(1),
    LEVEL_2(2),
    LEVEL_3(3),
    LEVEL_4(4);

    companion object {
        fun fromNumber(num: Int): UnitLevel =
            entries.firstOrNull { it.levelNumber == num } ?: LEVEL_1
    }
}

data class CategoryCodeRange(
    val category: String,
    val startCode: Long,
    val endCode: Long
) {
    fun toRangeString(): String = "$startCode-$endCode:$category"
}

@Keep
@IgnoreExtraProperties
data class BusinessProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val shopCode: String = "",
    val bossPin: String = "",
    val bossEmail: String = "",
    val bossPasswordHash: String = "",
    val businessName: String = "",
    val ownerName: String = "",
    val businessAddress: String = "",
    val businessCategory: String = "",
    val gstNumber: String = "",
    val mobileNumber: String = "",
    val upiId: String = "",
    val signatureStrokes: String = "",
    val language: String = AppLanguage.HINGLISH.code,
    val itemCodeRanges: List<String> = DEFAULT_ITEM_CODE_RANGES,
    val trainingModeEnabled: Boolean = false,
    val billCounterSale: Long = 1L,
    val billCounterPurchase: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    companion object {
        val DEFAULT_ITEM_CODE_RANGES = listOf(
            "1-99:High Selling",
            "101-199:Tobacco",
            "201-299:Biscuits",
            "301-399:Grocery & Oil",
            "401-499:Beverages & Snacks"
        )

        fun defaultShopCodeForUid(uid: String): String =
            uid.filter { it.isLetterOrDigit() }.uppercase().take(6).padEnd(6, 'X')

        fun parseItemCodeRanges(rawRanges: List<String>): List<CategoryCodeRange> {
            val source = rawRanges.ifEmpty { DEFAULT_ITEM_CODE_RANGES }
            return source.mapNotNull { entry ->
                val parts = entry.split(":", limit = 2)
                if (parts.size != 2) return@mapNotNull null
                val bounds = parts[0].trim().split("-")
                val start = bounds.getOrNull(0)?.trim()?.toLongOrNull() ?: return@mapNotNull null
                val end = bounds.getOrNull(1)?.trim()?.toLongOrNull() ?: (start + 98L)
                val cat = parts[1].trim().ifBlank { return@mapNotNull null }
                CategoryCodeRange(
                    category = cat,
                    startCode = start.coerceAtLeast(1L),
                    endCode = end.coerceAtLeast(start)
                )
            }
        }

        fun nextFreeCodeForCategory(
            categoryName: String,
            rawRanges: List<String>,
            existingProducts: List<Product>,
            excludeProductId: String? = null
        ): Long {
            val used = existingProducts
                .filter { it.id != excludeProductId && it.itemCode > 0L }
                .map { it.itemCode }
                .toSet()
            val ranges = parseItemCodeRanges(rawRanges)
            val matched = ranges.firstOrNull { it.category.equals(categoryName.trim(), ignoreCase = true) }
            if (matched != null) {
                var c = matched.startCode
                while (c <= matched.endCode && used.contains(c)) c++
                if (!used.contains(c)) return c
            }
            val highestInCat = existingProducts
                .filter { it.id != excludeProductId && it.category.equals(categoryName.trim(), ignoreCase = true) && it.itemCode > 0L }
                .maxOfOrNull { it.itemCode }
            if (highestInCat != null) {
                var c = highestInCat + 1L
                while (used.contains(c)) c++
                return c
            }
            var fallback = 1L
            while (used.contains(fallback)) fallback++
            return fallback
        }
    }
}

@Keep
@IgnoreExtraProperties
data class Product(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val sku: String = "",
    val itemCode: Long = 0L,
    val category: String = "General",
    val supplierName: String = "",
    val barcode: String = "",
    val unitLevels: Int = 3,
    val unit1Name: String = "Pc",
    val unit2Name: String = "Pkt",
    val unit3Name: String = "Ctn",
    val unit4Name: String = "Case",
    val unit1PerUnit2: Long = 24L,
    val unit2PerUnit3: Long = 12L,
    val unit3PerUnit4: Long = 5L,
    val extraPiecesPerUnit2: Long = 0L,
    val extraPiecesPerUnit3: Long = 0L,
    val extraPiecesPerUnit4: Long = 0L,
    val isWeightBased: Boolean = false,
    val weightMinGrams: Int = 100,
    val stockTotalPieces: Long = 0L,
    val openingStockPieces: Long = 0L,
    val lowStockThresholdPieces: Long = 24L,
    val lowStockAlertLevel: Int = 1,
    val mrp1: Double = 0.0,
    val cp1: Double = 0.0,
    val sp1: Double = 0.0,
    val mrp2: Double = 0.0,
    val cp2: Double = 0.0,
    val sp2: Double = 0.0,
    val mrp3: Double = 0.0,
    val cp3: Double = 0.0,
    val sp3: Double = 0.0,
    val mrp4: Double = 0.0,
    val cp4: Double = 0.0,
    val sp4: Double = 0.0,
    val totalSoldPieces: Long = 0L,
    val totalRevenue: Double = 0.0,
    val totalProfit: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val normalizedLevels: Int
        get() = unitLevels.coerceIn(1, 4)

    fun activeLevels(): List<UnitLevel> =
        UnitLevel.entries.take(normalizedLevels)

    fun highestLevel(): UnitLevel =
        UnitLevel.fromNumber(normalizedLevels)

    fun unitName(level: UnitLevel): String = when (level) {
        UnitLevel.LEVEL_1 -> unit1Name.ifBlank { "Pc" }
        UnitLevel.LEVEL_2 -> unit2Name.ifBlank { "Pkt" }
        UnitLevel.LEVEL_3 -> unit3Name.ifBlank { "Ctn" }
        UnitLevel.LEVEL_4 -> unit4Name.ifBlank { "Case" }
    }

    fun conversionFactorToPrevious(level: UnitLevel): Long = when (level) {
        UnitLevel.LEVEL_1 -> 1L
        UnitLevel.LEVEL_2 -> unit1PerUnit2.coerceAtLeast(1L)
        UnitLevel.LEVEL_3 -> unit2PerUnit3.coerceAtLeast(1L)
        UnitLevel.LEVEL_4 -> unit3PerUnit4.coerceAtLeast(1L)
    }

    fun piecesInLevel(level: UnitLevel): Long {
        val u12 = if (normalizedLevels >= 2) unit1PerUnit2.coerceAtLeast(1L) else 1L
        val u23 = if (normalizedLevels >= 3) unit2PerUnit3.coerceAtLeast(1L) else 1L
        val u34 = if (normalizedLevels >= 4) unit3PerUnit4.coerceAtLeast(1L) else 1L
        val e2 = if (normalizedLevels >= 2) extraPiecesPerUnit2.coerceAtLeast(0L) else 0L
        val e3 = if (normalizedLevels >= 3) extraPiecesPerUnit3.coerceAtLeast(0L) else 0L
        val e4 = if (normalizedLevels >= 4) extraPiecesPerUnit4.coerceAtLeast(0L) else 0L
        val lvl2Pcs = u12 + e2
        val lvl3Pcs = (lvl2Pcs * u23) + e3
        val lvl4Pcs = (lvl3Pcs * u34) + e4
        return when (level) {
            UnitLevel.LEVEL_1 -> 1L
            UnitLevel.LEVEL_2 -> lvl2Pcs
            UnitLevel.LEVEL_3 -> lvl3Pcs
            UnitLevel.LEVEL_4 -> lvl4Pcs
        }
    }

    fun hasExtraPackPieces(): Boolean =
        extraPiecesPerUnit2 > 0L || extraPiecesPerUnit3 > 0L || extraPiecesPerUnit4 > 0L

    fun isWeightProduct(): Boolean =
        isWeightBased || unit1Name.equals("g", ignoreCase = true) || unit1Name.equals("gm", ignoreCase = true)

    val effectiveWeightMinGrams: Int
        get() = if (weightMinGrams <= 1) 1 else 100

    fun isKiranaWeightMode(): Boolean =
        isWeightProduct() && effectiveWeightMinGrams >= 100

    fun displayLevels(improvizedMode: Boolean): List<UnitLevel> {
        val all = activeLevels()
        if (!improvizedMode || !isWeightProduct()) return all
        return if (isKiranaWeightMode()) {
            all.filter { it != UnitLevel.LEVEL_1 }.ifEmpty { all }
        } else {
            all
        }
    }

    /**
     * The unit a sale starts with: loose items in kg; packed items in the middle unit
     * (Pkt of Pc-Pkt-Ctn, Box of Pc-Box), because most buyers are wholesale.
     */
    fun saleDefaultLevel(): UnitLevel {
        if (isWeightProduct()) return preferredDisplayUnit(true)
        return when (normalizedLevels) {
            1 -> UnitLevel.LEVEL_1
            2, 3 -> UnitLevel.LEVEL_2
            else -> UnitLevel.LEVEL_3
        }
    }

    /** [saleDefaultLevel], stepping down to a smaller unit when the remaining stock is less than one. */
    fun saleDefaultLevelFitting(remainingPieces: Long): UnitLevel {
        var lvl = saleDefaultLevel()
        while (lvl.levelNumber > 1 && piecesInLevel(lvl) > remainingPieces) {
            lvl = UnitLevel.fromNumber(lvl.levelNumber - 1)
        }
        return lvl
    }

    fun preferredDisplayUnit(improvizedMode: Boolean): UnitLevel {
        if (improvizedMode && isWeightProduct()) {
            return if (normalizedLevels >= 3) UnitLevel.LEVEL_3 else highestLevel()
        }
        return UnitLevel.LEVEL_1
    }

    fun formattedNaturalWeight(grams: Long = stockTotalPieces): String {
        val safeGrams = grams.coerceAtLeast(0L)
        if (safeGrams == 0L) {
            val kgLabel = if (normalizedLevels >= 3) unitName(UnitLevel.LEVEL_3) else "Kg"
            return "0 $kgLabel"
        }
        if (normalizedLevels >= 4) {
            val bagGrams = piecesInLevel(UnitLevel.LEVEL_4).coerceAtLeast(1000L)
            val bags = safeGrams / bagGrams
            val remGrams = safeGrams % bagGrams
            if (bags > 0L) {
                val bagName = if (bags == 1L) unitName(UnitLevel.LEVEL_4) else "${unitName(UnitLevel.LEVEL_4)}s"
                return if (remGrams == 0L && safeGrams % 1000L == 0L) {
                    "$bags $bagName (${safeGrams / 1000L} ${unitName(UnitLevel.LEVEL_3)})"
                } else if (remGrams == 0L) {
                    "$bags $bagName"
                } else {
                    "$bags $bagName + ${formatGramsReadable(remGrams)}"
                }
            }
        }
        return formatGramsReadable(safeGrams)
    }

    fun formattedStockSummary(improvizedMode: Boolean): String =
        if (improvizedMode && isWeightProduct()) formattedNaturalWeight(stockTotalPieces)
        else formattedStockBreakdown()

    fun packHierarchyBadge(): String {
        val parts = mutableListOf<String>()
        if (normalizedLevels >= 2) {
            val extra = if (extraPiecesPerUnit2 > 0L) "+${extraPiecesPerUnit2}${unitName(UnitLevel.LEVEL_1)}" else ""
            parts.add("1 ${unitName(UnitLevel.LEVEL_2)}=${unit1PerUnit2}${unitName(UnitLevel.LEVEL_1)}$extra")
        }
        if (normalizedLevels >= 3) {
            val extra = if (extraPiecesPerUnit3 > 0L) "+${extraPiecesPerUnit3}${unitName(UnitLevel.LEVEL_1)}" else ""
            val total = piecesInLevel(UnitLevel.LEVEL_3)
            parts.add("1 ${unitName(UnitLevel.LEVEL_3)}=${unit2PerUnit3}${unitName(UnitLevel.LEVEL_2)}$extra ($total ${unitName(UnitLevel.LEVEL_1)})")
        }
        if (normalizedLevels >= 4) {
            val extra = if (extraPiecesPerUnit4 > 0L) "+${extraPiecesPerUnit4}${unitName(UnitLevel.LEVEL_1)}" else ""
            val total = piecesInLevel(UnitLevel.LEVEL_4)
            parts.add("1 ${unitName(UnitLevel.LEVEL_4)}=${unit3PerUnit4}${unitName(UnitLevel.LEVEL_3)}$extra ($total ${unitName(UnitLevel.LEVEL_1)})")
        }
        return parts.joinToString(" • ")
    }

    fun toBasePieces(quantity: Long, level: UnitLevel): Long =
        quantity.coerceAtLeast(0L) * piecesInLevel(level)

    fun fromBasePieces(basePieces: Long, level: UnitLevel): Double =
        basePieces.coerceAtLeast(0L).toDouble() / piecesInLevel(level).coerceAtLeast(1L).toDouble()

    fun breakdownCounts(): List<Pair<UnitLevel, Long>> {
        var remaining = stockTotalPieces.coerceAtLeast(0L)
        val levelsDesc = activeLevels().reversed()
        val result = mutableListOf<Pair<UnitLevel, Long>>()
        for (lvl in levelsDesc) {
            val factor = piecesInLevel(lvl).coerceAtLeast(1L)
            val count = remaining / factor
            remaining %= factor
            result.add(lvl to count)
        }
        return result
    }

    fun formattedStockBreakdown(): String {
        val breakdown = breakdownCounts()
        val nonZero = breakdown.filter { it.second > 0L }
        val toShow = if (nonZero.isNotEmpty()) nonZero else listOf(highestLevel() to 0L)
        return toShow.joinToString(" • ") { (lvl, qty) -> "$qty ${unitName(lvl)}" }
    }

    companion object {
        fun formatGramsReadable(grams: Long): String {
            val safe = grams.coerceAtLeast(0L)
            if (safe == 0L) return "0g"
            if (safe >= 1000L) {
                val rem = safe % 1000L
                if (rem == 0L) return "${safe / 1000L}kg"
                val kgVal = safe.toDouble() / 1000.0
                val formatted = if (rem % 100L == 0L) {
                    String.format(java.util.Locale.US, "%.1f", kgVal)
                } else {
                    String.format(java.util.Locale.US, "%.3f", kgVal).trimEnd('0').let { s ->
                        if (s.endsWith('.')) s.dropLast(1) else s
                    }
                }
                return "${formatted}kg"
            }
            return "${safe}g"
        }

        fun formatWeightQtyLabel(
            isWeight: Boolean,
            unitLevel: Int,
            quantity: Long,
            unitName: String,
            piecesPerUnit: Long = 1L
        ): String {
            if (!isWeight) return "$quantity $unitName"
            val gramsPerUnit = when (unitLevel) {
                1 -> 1L
                2 -> piecesPerUnit.coerceAtLeast(1L)
                3 -> piecesPerUnit.coerceAtLeast(1000L)
                else -> return "$quantity $unitName"
            }
            val totalGrams = quantity.coerceAtLeast(0L) * gramsPerUnit
            return formatGramsReadable(totalGrams)
        }
    }

    fun rawCpForLevel(level: UnitLevel): Double = when (level) {
        UnitLevel.LEVEL_1 -> cp1
        UnitLevel.LEVEL_2 -> cp2
        UnitLevel.LEVEL_3 -> cp3
        UnitLevel.LEVEL_4 -> cp4
    }

    fun rawSpForLevel(level: UnitLevel): Double = when (level) {
        UnitLevel.LEVEL_1 -> sp1
        UnitLevel.LEVEL_2 -> sp2
        UnitLevel.LEVEL_3 -> sp3
        UnitLevel.LEVEL_4 -> sp4
    }

    fun rawMrpForLevel(level: UnitLevel): Double = when (level) {
        UnitLevel.LEVEL_1 -> mrp1
        UnitLevel.LEVEL_2 -> mrp2
        UnitLevel.LEVEL_3 -> mrp3
        UnitLevel.LEVEL_4 -> mrp4
    }

    fun effectiveCpForLevel(level: UnitLevel): Double {
        val direct = rawCpForLevel(level)
        if (direct > 0.0) return direct
        val targetPieces = piecesInLevel(level).toDouble()
        for (other in activeLevels().reversed()) {
            val otherCp = rawCpForLevel(other)
            if (otherCp > 0.0) {
                return (otherCp / piecesInLevel(other).toDouble()) * targetPieces
            }
        }
        return 0.0
    }

    fun effectiveSpForLevel(level: UnitLevel): Double {
        val direct = rawSpForLevel(level)
        if (direct > 0.0) return direct
        val targetPieces = piecesInLevel(level).toDouble()
        for (other in activeLevels().reversed()) {
            val otherSp = rawSpForLevel(other)
            if (otherSp > 0.0) {
                return (otherSp / piecesInLevel(other).toDouble()) * targetPieces
            }
        }
        return 0.0
    }

    fun effectiveMrpForLevel(level: UnitLevel): Double {
        val direct = rawMrpForLevel(level)
        if (direct > 0.0) return direct
        val targetPieces = piecesInLevel(level).toDouble()
        for (other in activeLevels()) {
            val otherMrp = rawMrpForLevel(other)
            if (otherMrp > 0.0) {
                return (otherMrp / piecesInLevel(other).toDouble()) * targetPieces
            }
        }
        return 0.0
    }

    fun formatStockBreakdown(): String = formattedStockBreakdown()

    fun stockValuation(): Double {
        return breakdownCounts().sumOf { (lvl, qty) ->
            qty * effectiveCpForLevel(lvl)
        }
    }

    fun totalStockCostValue(): Double = stockValuation()

    fun totalStockSellValue(): Double {
        return breakdownCounts().sumOf { (lvl, qty) ->
            qty * effectiveSpForLevel(lvl)
        }
    }

    val isLowStock: Boolean
        get() = stockTotalPieces <= lowStockThresholdPieces
}

@Keep
@IgnoreExtraProperties
data class UnitTemplate(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val unitLevels: Int = 3,
    val unit1Name: String = "Pc",
    val unit2Name: String = "Pkt",
    val unit3Name: String = "Ctn",
    val unit4Name: String = "Master",
    val unit1PerUnit2: Long = 24L,
    val unit2PerUnit3: Long = 12L,
    val unit3PerUnit4: Long = 5L,
    val defaultAlertLevel: Int = 1,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val normalizedLevels: Int
        get() = unitLevels.coerceIn(1, 4)

    fun summaryHierarchy(): String = buildString {
        append(unit1Name.ifBlank { "Pc" })
        if (normalizedLevels >= 2) {
            append(" → ${unit1PerUnit2}×${unit2Name.ifBlank { "Pkt" }}")
        }
        if (normalizedLevels >= 3) {
            append(" → ${unit2PerUnit3}×${unit3Name.ifBlank { "Ctn" }}")
        }
        if (normalizedLevels >= 4) {
            append(" → ${unit3PerUnit4}×${unit4Name.ifBlank { "Master" }}")
        }
    }

    companion object {
        val DEFAULT_TEMPLATES = listOf(
            UnitTemplate(
                name = "Biscuit / Snack (Pc → Pkt → Ctn)",
                unitLevels = 3,
                unit1Name = "Pc",
                unit2Name = "Pkt",
                unit3Name = "Ctn",
                unit4Name = "Master",
                unit1PerUnit2 = 24L,
                unit2PerUnit3 = 12L,
                unit3PerUnit4 = 5L,
                defaultAlertLevel = 2
            ),
            UnitTemplate(
                name = "Tobacco 4-Tier (Stick → Pkt → Danda → Box)",
                unitLevels = 4,
                unit1Name = "Stick",
                unit2Name = "Pkt",
                unit3Name = "Danda",
                unit4Name = "Box",
                unit1PerUnit2 = 10L,
                unit2PerUnit3 = 10L,
                unit3PerUnit4 = 5L,
                defaultAlertLevel = 2
            ),
            UnitTemplate(
                name = "Oil / Cold Drink (Bottle → Peti)",
                unitLevels = 2,
                unit1Name = "Btl",
                unit2Name = "Peti",
                unit3Name = "Pallet",
                unit4Name = "Load",
                unit1PerUnit2 = 24L,
                unit2PerUnit3 = 10L,
                unit3PerUnit4 = 2L,
                defaultAlertLevel = 1
            ),
            UnitTemplate(
                name = "Loose Grocery (Kg / Bag)",
                unitLevels = 2,
                unit1Name = "Kg",
                unit2Name = "Bag",
                unit3Name = "Lot",
                unit4Name = "Load",
                unit1PerUnit2 = 50L,
                unit2PerUnit3 = 10L,
                unit3PerUnit4 = 2L,
                defaultAlertLevel = 1
            )
        )
    }
}

data class BillLineSnapshot(
    val productId: String = "",
    val itemCode: Long = 0L,
    val productName: String = "",
    val unitLevel: Int = 1,
    val unitName: String = "Pc",
    val quantity: Long = 0L,
    val piecesPerUnit: Long = 1L,
    val rate: Double = 0.0,
    val costRate: Double = 0.0,
    val mrp: Double = 0.0,
    val lineTotal: Double = 0.0
) {
    fun isWeightLine(): Boolean =
        unitName.equals("g", ignoreCase = true) ||
            unitName.equals("gm", ignoreCase = true) ||
            unitName.equals("100g", ignoreCase = true) ||
            unitName.equals("Kg", ignoreCase = true)

    fun formattedQtyDisplay(): String =
        Product.formatWeightQtyLabel(
            isWeight = isWeightLine(),
            unitLevel = unitLevel,
            quantity = quantity,
            unitName = unitName,
            piecesPerUnit = piecesPerUnit
        )

    private fun gramsPerUnit(): Long = when {
        unitName.equals("g", ignoreCase = true) || unitName.equals("gm", ignoreCase = true) -> 1L
        unitName.equals("100g", ignoreCase = true) -> 100L
        unitName.equals("Kg", ignoreCase = true) -> piecesPerUnit.coerceAtLeast(1000L)
        unitLevel == 2 -> piecesPerUnit.coerceAtLeast(1L)
        unitLevel >= 3 -> piecesPerUnit.coerceAtLeast(1000L)
        else -> 1L
    }

    /** The rate printed on bills: loose (weight) items always per kg, never per gram; others per their unit. */
    fun displayRate(): Double = if (isWeightLine()) rate / gramsPerUnit() * 1000.0 else rate

    fun displayRateUnit(): String = if (isWeightLine()) "kg" else unitName

    /** "500 g × ₹60/kg" or "2 Ctn × ₹4,550". */
    fun qtyRateText(money: (Double) -> String): String =
        if (isWeightLine()) "${formattedQtyDisplay()} × ${money(displayRate())}/kg"
        else "$quantity $unitName × ${money(rate)}"
}

@Keep
@IgnoreExtraProperties
data class BusinessTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val type: String = "SALE", // SALE | PURCHASE
    val billNumber: String = "",
    val billDateMs: Long = 0L,
    val creditDays: Int = 0,
    val dueDateMs: Long = 0L,
    val partyId: String = "",
    val partyName: String = "",
    val paymentMode: String = "CASH", // CASH | CHEQUE | MONEY_TRANSFER | UPI | UDHAR | PARTIAL
    val paymentStatus: String = "PAID", // PAID | PENDING | PARTIAL
    val totalAmount: Double = 0.0,
    val paidAmount: Double = 0.0,
    val udharAmount: Double = 0.0,
    val couponAmount: Double = 0.0,
    val couponNote: String = "",
    val excessAdvanceAmount: Double = 0.0,
    val totalProfit: Double = 0.0,
    val staffName: String = "Boss",
    val note: String = "",
    val itemsSummary: String = "",
    val lineItemsJson: String = "[]",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun effectiveBillDateMs(): Long =
        if (billDateMs > 0L) billDateMs else (createdAt?.seconds ?: (System.currentTimeMillis() / 1000L)) * 1000L

    val effectiveDateMs: Long
        get() = effectiveBillDateMs()

    val isSale: Boolean
        get() = type.equals("SALE", ignoreCase = true)

    fun grossTotal(): Double = totalAmount + couponAmount.coerceAtLeast(0.0)

    fun effectiveDueDateMs(): Long = when {
        dueDateMs > 0L -> dueDateMs
        creditDays > 0 -> effectiveBillDateMs() + creditDays * 24L * 60 * 60 * 1000L
        else -> effectiveBillDateMs()
    }

    fun isPending(): Boolean = udharAmount > 0.5 && paymentStatus != "PAID"

    fun parseLineItems(): List<BillLineSnapshot> {
        if (lineItemsJson.isBlank() || lineItemsJson == "[]") return emptyList()
        return try {
            val arr = JSONArray(lineItemsJson)
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                BillLineSnapshot(
                    productId = obj.optString("productId"),
                    itemCode = obj.optLong("itemCode", 0L),
                    productName = obj.optString("productName"),
                    unitLevel = obj.optInt("unitLevel", 1),
                    unitName = obj.optString("unitName", "Pc"),
                    quantity = obj.optLong("quantity", 0L),
                    piecesPerUnit = obj.optLong("piecesPerUnit", 1L),
                    rate = obj.optDouble("rate", 0.0),
                    costRate = obj.optDouble("costRate", 0.0),
                    mrp = obj.optDouble("mrp", 0.0),
                    lineTotal = obj.optDouble("lineTotal", 0.0)
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    companion object {
        fun encodeLineItems(items: List<BillLineSnapshot>): String {
            val arr = JSONArray()
            items.forEach { line ->
                arr.put(
                    JSONObject().apply {
                        put("productId", line.productId)
                        put("itemCode", line.itemCode)
                        put("productName", line.productName)
                        put("unitLevel", line.unitLevel)
                        put("unitName", line.unitName)
                        put("quantity", line.quantity)
                        put("piecesPerUnit", line.piecesPerUnit)
                        put("rate", line.rate)
                        put("costRate", line.costRate)
                        put("mrp", line.mrp)
                        put("lineTotal", line.lineTotal)
                    }
                )
            }
            return arr.toString()
        }
    }
}

@Keep
@IgnoreExtraProperties
data class CashbookEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val type: String = "IN", // IN | OUT
    val amount: Double = 0.0,
    val mode: String = "CASH", // CASH | CHEQUE | MONEY_TRANSFER | UPI | BANK
    val category: String = "OTHER",
    val description: String = "",
    val staffName: String = "Boss",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val note: String
        get() = description
}

@Keep
@IgnoreExtraProperties
data class KhataParty(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val phone: String = "",
    val partyType: String = "CUSTOMER", // CUSTOMER | SUPPLIER
    val routeDay: String = "", // "", MON..SUN
    val balance: Double = 0.0,
    val address: String = "",
    val gstNumber: String = "",
    val lastNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class KhataEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val partyId: String = "",
    val partyName: String = "",
    val entryType: String = "UDHAR_GIVEN",
    val amount: Double = 0.0,
    val entryDateMs: Long = 0L,
    val note: String = "",
    val staffName: String = "Boss",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun effectiveDateMs(): Long =
        if (entryDateMs > 0L) entryDateMs else (createdAt?.seconds ?: 0L) * 1000L
}

@Keep
@IgnoreExtraProperties
data class StaffMember(
    @DocumentId val id: String = "",
    val userId: String = "",
    val authUid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val role: String = "BILLING", // BOSS | INVENTORY | BILLING | SALES | DELIVERY
    val pin: String = "1234",
    val passwordHash: String = "",
    val verificationStatus: String = "APPROVED", // APPROVED | PENDING | REJECTED
    val allowedScreens: List<String> = ScreenPermission.ALL_NAMES,
    val isActive: Boolean = true,
    val monthlySalary: Double = 0.0,
    val salaryStartDateMs: Long = 0L,
    val absentDays: Int = 0,
    val linkedPartyId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun hasScreenAccess(permission: ScreenPermission): Boolean {
        if (role == "BOSS" || id == "boss_default") return true
        if (verificationStatus != "APPROVED" || !isActive) return false
        return allowedScreens.contains(permission.name)
    }

    fun calculateSalarySummary(
        asOfMs: Long,
        allExpenses: List<StaffExpenseEntry>,
        attendanceRecords: List<StaffAttendanceRecord> = emptyList()
    ): StaffSalarySummary {
        val dayMs = 24L * 60 * 60 * 1000L
        val effectiveStart = if (salaryStartDateMs > 0L) {
            salaryStartDateMs
        } else {
            (createdAt?.seconds ?: (asOfMs / 1000L)) * 1000L
        }
        val elapsedDays = if (effectiveStart > 0L && asOfMs >= effectiveStart) {
            ((asOfMs - effectiveStart) / dayMs).toInt().coerceAtLeast(1)
        } else 0

        val staffKey = id.ifBlank { authUid }
        val cycleAttendance = attendanceRecords.filter { rec ->
            rec.staffId == staffKey &&
                (rec.dateMs <= 0L || (rec.dateMs >= effectiveStart - dayMs && rec.dateMs <= asOfMs + dayMs))
        }

        val calAbsent = cycleAttendance.count { it.status == StaffAttendanceStatus.ABSENT }
        val calHalf = cycleAttendance.count { it.status == StaffAttendanceStatus.HALF_DAY }
        val calPaidLeave = cycleAttendance.count { it.status == StaffAttendanceStatus.PAID_LEAVE }

        val effectiveAbsent = if (cycleAttendance.isNotEmpty()) {
            calAbsent.coerceIn(0, elapsedDays)
        } else {
            absentDays.coerceIn(0, elapsedDays)
        }
        val effectiveHalf = calHalf.coerceIn(0, (elapsedDays - effectiveAbsent).coerceAtLeast(0))
        val effectivePaidLeave = calPaidLeave.coerceIn(0, (elapsedDays - effectiveAbsent - effectiveHalf).coerceAtLeast(0))
        val presentDays = (elapsedDays - effectiveAbsent - effectiveHalf - effectivePaidLeave).coerceAtLeast(0)
        val payableDaysExact = (elapsedDays.toDouble() - effectiveAbsent.toDouble() - (effectiveHalf * 0.5)).coerceAtLeast(0.0)
        val payableDaysInt = payableDaysExact.toInt()
        val dailyRate = monthlySalary.coerceAtLeast(0.0) / 30.0
        val grossEarned = dailyRate * payableDaysExact

        val activeDeductions = allExpenses.filter {
            it.staffId == staffKey && !it.settled && it.entryType != "SETTLEMENT"
        }
        val totalAdvance = activeDeductions.filter { it.entryType == "ADVANCE" }.sumOf { it.amount }
        val totalRecharge = activeDeductions.filter { it.entryType == "RECHARGE" }.sumOf { it.amount }
        val totalGoods = activeDeductions.filter { it.entryType == "GOODS" }.sumOf { it.amount }
        val totalOther = activeDeductions.filter { it.entryType == "EXPENSE" }.sumOf { it.amount }
        val totalDeductions = totalAdvance + totalRecharge + totalGoods + totalOther
        val netPayable = grossEarned - totalDeductions

        return StaffSalarySummary(
            cycleStartDateMs = effectiveStart,
            elapsedDays = elapsedDays,
            presentDays = presentDays,
            absentDays = effectiveAbsent,
            halfDays = effectiveHalf,
            paidLeaveDays = effectivePaidLeave,
            payableDays = payableDaysInt,
            payableDaysExact = payableDaysExact,
            dailyRate = dailyRate,
            grossEarned = grossEarned,
            totalAdvance = totalAdvance,
            totalRecharge = totalRecharge,
            totalGoods = totalGoods,
            totalOtherExpense = totalOther,
            totalDeductions = totalDeductions,
            netPayable = netPayable,
            activeEntries = activeDeductions
        )
    }
}

object StaffAttendanceStatus {
    const val PRESENT = "PRESENT"
    const val ABSENT = "ABSENT"
    const val HALF_DAY = "HALF_DAY"
    const val PAID_LEAVE = "PAID_LEAVE"
}

@Keep
@IgnoreExtraProperties
data class StaffAttendanceRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val staffId: String = "",
    val dateKey: String = "", // yyyy-MM-dd
    val dateMs: Long = 0L,
    val status: String = StaffAttendanceStatus.PRESENT, // PRESENT | ABSENT | HALF_DAY | PAID_LEAVE
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class StaffSalarySummary(
    val cycleStartDateMs: Long = 0L,
    val elapsedDays: Int = 0,
    val presentDays: Int = 0,
    val absentDays: Int = 0,
    val halfDays: Int = 0,
    val paidLeaveDays: Int = 0,
    val payableDays: Int = 0,
    val payableDaysExact: Double = 0.0,
    val dailyRate: Double = 0.0,
    val grossEarned: Double = 0.0,
    val totalAdvance: Double = 0.0,
    val totalRecharge: Double = 0.0,
    val totalGoods: Double = 0.0,
    val totalOtherExpense: Double = 0.0,
    val totalDeductions: Double = 0.0,
    val netPayable: Double = 0.0,
    val activeEntries: List<StaffExpenseEntry> = emptyList()
)

@Keep
@IgnoreExtraProperties
data class StaffExpenseEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val staffId: String = "",
    val staffName: String = "",
    val entryType: String = "ADVANCE", // ADVANCE | RECHARGE | GOODS | EXPENSE | SETTLEMENT
    val amount: Double = 0.0,
    val note: String = "",
    val entryDateMs: Long = 0L,
    val settled: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

object ShopDocCategory {
    const val GST = "GST"
    const val LICENSE = "LICENSE"
    const val RENT_AGREEMENT = "RENT_AGREEMENT"
    const val SUPPLIER_DEAL = "SUPPLIER_DEAL"
    const val INVOICE_COPY = "INVOICE_COPY"
    const val ID_PROOF = "ID_PROOF"
    const val OTHER = "OTHER"

    val ALL = listOf(
        GST to "GST Cert",
        LICENSE to "License",
        RENT_AGREEMENT to "Rent Agreement",
        SUPPLIER_DEAL to "Supplier Deal",
        INVOICE_COPY to "Invoice Copy",
        ID_PROOF to "ID Proof",
        OTHER to "Other"
    )

    fun label(code: String): String =
        ALL.firstOrNull { it.first == code }?.second ?: code
}

@Keep
@IgnoreExtraProperties
data class ShopDocument(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val category: String = ShopDocCategory.OTHER,
    val fileName: String = "",
    val mimeType: String = "image/jpeg", // image/jpeg | application/pdf
    val fileSizeBytes: Long = 0L,
    val fileBase64: String = "",
    val expiryDateMs: Long = 0L,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class ProductEditorDraft(
    val editingProductId: String? = null,
    val autoAddToPurchase: Boolean = false,
    val name: String = "",
    val category: String = "",
    val itemCodeText: String = "",
    val supplierName: String = "",
    val barcode: String = "",
    val unitLevels: Int = 3,
    val unit1Name: String = "Pc",
    val unit2Name: String = "Pkt",
    val unit3Name: String = "Ctn",
    val unit4Name: String = "Case",
    val u1Per2Text: String = "24",
    val u2Per3Text: String = "12",
    val u3Per4Text: String = "5",
    val extraPcs2Text: String = "0",
    val extraPcs3Text: String = "0",
    val extraPcs4Text: String = "0",
    val isWeightBased: Boolean = false,
    val weightMinGrams: Int = 100,
    val stock1Text: String = "0",
    val stock2Text: String = "0",
    val stock3Text: String = "0",
    val stock4Text: String = "0",
    val lowStockAlertLevel: Int = 1,
    val lowStockQtyText: String = "10",
    val mrp1: String = "",
    val cp1: String = "",
    val sp1: String = "",
    val mrp2: String = "",
    val cp2: String = "",
    val sp2: String = "",
    val mrp3: String = "",
    val cp3: String = "",
    val sp3: String = "",
    val mrp4: String = "",
    val cp4: String = "",
    val sp4: String = ""
)

data class CartLineItem(
    val product: Product,
    val unitLevel: UnitLevel,
    val quantity: Long,
    val customUnitPrice: Double? = null,
    val customRateText: String? = null
) {
    val unitName: String
        get() = product.unitName(unitLevel)
    val unitPrice: Double
        get() = when {
            customRateText != null -> customRateText.toDoubleOrNull() ?: 0.0
            customUnitPrice != null -> customUnitPrice
            else -> product.effectiveSpForLevel(unitLevel)
        }
    val unitCost: Double
        get() = when {
            customRateText != null -> customRateText.toDoubleOrNull() ?: 0.0
            customUnitPrice != null -> customUnitPrice
            else -> product.effectiveCpForLevel(unitLevel)
        }
    val totalPieces: Long
        get() = quantity * product.piecesInLevel(unitLevel)
    val lineTotalSale: Double
        get() = unitPrice * quantity
    val lineTotalPurchase: Double
        get() = unitCost * quantity
    val lineProfit: Double
        get() = (unitPrice - product.effectiveCpForLevel(unitLevel)) * quantity

    fun formattedQtyDisplay(): String =
        Product.formatWeightQtyLabel(
            isWeight = product.isWeightProduct(),
            unitLevel = unitLevel.levelNumber,
            quantity = quantity,
            unitName = unitName,
            piecesPerUnit = product.piecesInLevel(unitLevel)
        )

    /** Price per kg for loose items (never per gram), else the unit price. */
    fun displayRate(isSale: Boolean): Double {
        val r = if (isSale) unitPrice else unitCost
        return if (product.isWeightProduct()) r / product.piecesInLevel(unitLevel).coerceAtLeast(1L) * 1000.0 else r
    }

    /** "₹60/kg" for loose items, "Ctn × ₹4,550" for packed ones. */
    fun rateCaption(isSale: Boolean, money: (Double) -> String): String =
        if (product.isWeightProduct()) "${formattedQtyDisplay()} · ${money(displayRate(isSale))}/kg"
        else "$unitName × ${money(if (isSale) unitPrice else unitCost)}"
}

data class DraftCartLine(
    val productId: String,
    val productName: String,
    val unitLevelNumber: Int,
    val quantity: Long,
    val customRateText: String? = null,
    val stagedProductJson: String? = null
)

data class CounterBillDraft(
    val id: String,
    val isSale: Boolean,
    val partyId: String = "",
    val partyName: String = "Walk-in Cash",
    val note: String = "",
    val totalAmount: Double = 0.0,
    val lines: List<DraftCartLine> = emptyList(),
    val updatedAtMs: Long = System.currentTimeMillis()
) {
    fun isExpired(nowMs: Long = System.currentTimeMillis()): Boolean =
        nowMs - updatedAtMs > DRAFT_TTL_MS

    companion object {
        const val DRAFT_TTL_MS: Long = 24L * 60L * 60L * 1000L

        fun decodeList(json: String, nowMs: Long = System.currentTimeMillis()): List<CounterBillDraft> {
            if (json.isBlank() || json == "[]") return emptyList()
            return try {
                val arr = JSONArray(json)
                (0 until arr.length()).mapNotNull { idx ->
                    val o = arr.optJSONObject(idx) ?: return@mapNotNull null
                    val updatedAt = o.optLong("updatedAtMs", 0L)
                    if (updatedAt <= 0L || (nowMs - updatedAt) > DRAFT_TTL_MS) return@mapNotNull null
                    val lineArr = o.optJSONArray("lines") ?: JSONArray()
                    val parsedLines = (0 until lineArr.length()).mapNotNull { j ->
                        val lo = lineArr.optJSONObject(j) ?: return@mapNotNull null
                        DraftCartLine(
                            productId = lo.optString("productId"),
                            productName = lo.optString("productName"),
                            unitLevelNumber = lo.optInt("unitLevelNumber", 1),
                            quantity = lo.optLong("quantity", 1L),
                            customRateText = lo.optString("customRateText").takeIf { it.isNotBlank() && it != "null" },
                            stagedProductJson = lo.optString("stagedProductJson").takeIf { it.isNotBlank() && it != "null" }
                        )
                    }
                    if (parsedLines.isEmpty()) return@mapNotNull null
                    CounterBillDraft(
                        id = o.optString("id"),
                        isSale = o.optBoolean("isSale", true),
                        partyId = o.optString("partyId"),
                        partyName = o.optString("partyName", "Walk-in Cash").ifBlank { "Walk-in Cash" },
                        note = o.optString("note"),
                        totalAmount = o.optDouble("totalAmount", 0.0),
                        lines = parsedLines,
                        updatedAtMs = updatedAt
                    )
                }.sortedByDescending { it.updatedAtMs }
            } catch (_: Exception) {
                emptyList()
            }
        }

        fun encodeList(list: List<CounterBillDraft>, nowMs: Long = System.currentTimeMillis()): String {
            val arr = JSONArray()
            list.filter { !it.isExpired(nowMs) && it.lines.isNotEmpty() }
                .take(20)
                .forEach { d ->
                    val lineArr = JSONArray()
                    d.lines.forEach { l ->
                        lineArr.put(JSONObject().apply {
                            put("productId", l.productId)
                            put("productName", l.productName)
                            put("unitLevelNumber", l.unitLevelNumber)
                            put("quantity", l.quantity)
                            if (l.customRateText != null) put("customRateText", l.customRateText)
                            if (l.stagedProductJson != null) put("stagedProductJson", l.stagedProductJson)
                        })
                    }
                    arr.put(JSONObject().apply {
                        put("id", d.id)
                        put("isSale", d.isSale)
                        put("partyId", d.partyId)
                        put("partyName", d.partyName)
                        put("note", d.note)
                        put("totalAmount", d.totalAmount)
                        put("lines", lineArr)
                        put("updatedAtMs", d.updatedAtMs)
                    })
                }
            return arr.toString()
        }

        fun encodeStagedProduct(p: Product): String = JSONObject().apply {
            put("id", p.id)
            put("name", p.name)
            put("itemCode", p.itemCode)
            put("category", p.category)
            put("supplierName", p.supplierName)
            put("barcode", p.barcode)
            put("unitLevels", p.unitLevels)
            put("unit1Name", p.unit1Name)
            put("unit2Name", p.unit2Name)
            put("unit3Name", p.unit3Name)
            put("unit4Name", p.unit4Name)
            put("unit1PerUnit2", p.unit1PerUnit2)
            put("unit2PerUnit3", p.unit2PerUnit3)
            put("unit3PerUnit4", p.unit3PerUnit4)
            put("extraPiecesPerUnit2", p.extraPiecesPerUnit2)
            put("extraPiecesPerUnit3", p.extraPiecesPerUnit3)
            put("extraPiecesPerUnit4", p.extraPiecesPerUnit4)
            put("isWeightBased", p.isWeightBased)
            put("weightMinGrams", p.weightMinGrams)
            put("lowStockThresholdPieces", p.lowStockThresholdPieces)
            put("lowStockAlertLevel", p.lowStockAlertLevel)
            put("mrp1", p.mrp1); put("cp1", p.cp1); put("sp1", p.sp1)
            put("mrp2", p.mrp2); put("cp2", p.cp2); put("sp2", p.sp2)
            put("mrp3", p.mrp3); put("cp3", p.cp3); put("sp3", p.sp3)
            put("mrp4", p.mrp4); put("cp4", p.cp4); put("sp4", p.sp4)
        }.toString()

        fun decodeStagedProduct(json: String): Product? = try {
            val o = JSONObject(json)
            Product(
                id = o.optString("id"),
                name = o.optString("name"),
                itemCode = o.optLong("itemCode", 0L),
                category = o.optString("category", "General"),
                supplierName = o.optString("supplierName"),
                barcode = o.optString("barcode"),
                unitLevels = o.optInt("unitLevels", 3),
                unit1Name = o.optString("unit1Name", "Pc"),
                unit2Name = o.optString("unit2Name", "Pkt"),
                unit3Name = o.optString("unit3Name", "Ctn"),
                unit4Name = o.optString("unit4Name", "Case"),
                unit1PerUnit2 = o.optLong("unit1PerUnit2", 1L),
                unit2PerUnit3 = o.optLong("unit2PerUnit3", 1L),
                unit3PerUnit4 = o.optLong("unit3PerUnit4", 1L),
                extraPiecesPerUnit2 = o.optLong("extraPiecesPerUnit2", 0L),
                extraPiecesPerUnit3 = o.optLong("extraPiecesPerUnit3", 0L),
                extraPiecesPerUnit4 = o.optLong("extraPiecesPerUnit4", 0L),
                isWeightBased = o.optBoolean("isWeightBased", false),
                weightMinGrams = o.optInt("weightMinGrams", 100),
                lowStockThresholdPieces = o.optLong("lowStockThresholdPieces", 10L),
                lowStockAlertLevel = o.optInt("lowStockAlertLevel", 1),
                mrp1 = o.optDouble("mrp1", 0.0), cp1 = o.optDouble("cp1", 0.0), sp1 = o.optDouble("sp1", 0.0),
                mrp2 = o.optDouble("mrp2", 0.0), cp2 = o.optDouble("cp2", 0.0), sp2 = o.optDouble("sp2", 0.0),
                mrp3 = o.optDouble("mrp3", 0.0), cp3 = o.optDouble("cp3", 0.0), sp3 = o.optDouble("sp3", 0.0),
                mrp4 = o.optDouble("mrp4", 0.0), cp4 = o.optDouble("cp4", 0.0), sp4 = o.optDouble("sp4", 0.0)
            )
        } catch (_: Exception) {
            null
        }
    }
}

data class AiForecastResult(
    val projected7DaySales: Double = 0.0,
    val projected7DayProfit: Double = 0.0,
    val projected30DaySales: Double = 0.0,
    val trendSummary: String = "",
    val restockRecommendations: List<String> = emptyList(),
    val profitTips: List<String> = emptyList(),
    val forecastPoints: List<ForecastBarPoint> = emptyList()
)

data class ForecastBarPoint(
    val label: String = "",
    val sales: Double = 0.0,
    val profit: Double = 0.0
)

@Keep
@IgnoreExtraProperties
data class PaymentCollection(
    @DocumentId val id: String = "",
    val userId: String = "",
    val transactionId: String = "",
    val billNumber: String = "",
    val partyName: String = "Walk-in Cash",
    val amount: Double = 0.0,
    val sourceApp: String = "UPI QR", // GPAY_BUSINESS | PHONEPE_BUSINESS | PAYTM | BHIM | BANK_UPI | MANUAL_QR
    val verificationMode: String = "MANUAL", // Custom Amount QR + Manual UTR
    val referenceNote: String = "",
    val collectedAtMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

object StockExchangeDirection {
    const val TAKEN_FROM_OTHER = "TAKEN_FROM_OTHER" // Borrowed stock from another shop (we owe goods/cash)
    const val GIVEN_TO_OTHER = "GIVEN_TO_OTHER"     // Lent stock to another shop (they owe us goods/cash)
}

object StockExchangeStatus {
    const val OPEN = "OPEN"
    const val PARTIAL = "PARTIAL"
    const val SETTLED_GOODS = "SETTLED_GOODS"
    const val SETTLED_CASH = "SETTLED_CASH"
}

data class ExchangeLineItem(
    val productId: String = "",
    val productName: String = "",
    val itemCode: Long = 0L,
    val unitLevel: Int = 1,
    val unitName: String = "Pc",
    val quantity: Long = 1L,
    val piecesPerUnit: Long = 1L,
    val totalPieces: Long = 1L,
    val unitValueInr: Double = 0.0,
    val lineValueInr: Double = 0.0
)

@Keep
@IgnoreExtraProperties
data class StockExchangeEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val direction: String = StockExchangeDirection.TAKEN_FROM_OTHER,
    val counterpartyShopName: String = "",
    val counterpartyPhone: String = "",
    val productId: String = "",
    val productName: String = "",
    val itemCode: Long = 0L,
    val unitLevel: Int = 1,
    val unitName: String = "Pc",
    val quantity: Long = 1L,
    val piecesPerUnit: Long = 1L,
    val totalPieces: Long = 1L,
    val settledPieces: Long = 0L,
    val unitValueInr: Double = 0.0,
    val totalValueInr: Double = 0.0,
    val settledCashInr: Double = 0.0,
    val status: String = StockExchangeStatus.OPEN,
    val exchangeDateMs: Long = 0L,
    val dueDateMs: Long = 0L,
    val notes: String = "",
    val itemsSummary: String = "",
    val itemsJson: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun remainingPieces(): Long = (totalPieces - settledPieces).coerceAtLeast(0L)

    fun remainingUnitsApprox(): Double =
        if (piecesPerUnit > 0L) remainingPieces().toDouble() / piecesPerUnit.toDouble() else 0.0

    fun remainingValueApprox(): Double {
        if (status == StockExchangeStatus.SETTLED_CASH || status == StockExchangeStatus.SETTLED_GOODS) return 0.0
        val piecesRatio = if (totalPieces > 0L) remainingPieces().toDouble() / totalPieces.toDouble() else 0.0
        return (totalValueInr * piecesRatio - settledCashInr).coerceAtLeast(0.0)
    }

    fun isFullySettled(): Boolean =
        status == StockExchangeStatus.SETTLED_CASH ||
            status == StockExchangeStatus.SETTLED_GOODS ||
            remainingPieces() <= 0L

    fun parseItems(): List<ExchangeLineItem> {
        if (itemsJson.isNotBlank() && itemsJson != "[]") {
            try {
                val arr = JSONArray(itemsJson)
                val parsed = (0 until arr.length()).mapNotNull { idx ->
                    val o = arr.optJSONObject(idx) ?: return@mapNotNull null
                    val pid = o.optString("productId")
                    if (pid.isBlank()) return@mapNotNull null
                    ExchangeLineItem(
                        productId = pid,
                        productName = o.optString("productName"),
                        itemCode = o.optLong("itemCode", 0L),
                        unitLevel = o.optInt("unitLevel", 1),
                        unitName = o.optString("unitName", "Pc"),
                        quantity = o.optLong("quantity", 1L),
                        piecesPerUnit = o.optLong("piecesPerUnit", 1L),
                        totalPieces = o.optLong("totalPieces", 1L),
                        unitValueInr = o.optDouble("unitValueInr", 0.0),
                        lineValueInr = o.optDouble("lineValueInr", 0.0)
                    )
                }
                if (parsed.isNotEmpty()) return parsed
            } catch (_: Exception) {
                // fallback below
            }
        }
        return if (productId.isNotBlank()) {
            listOf(
                ExchangeLineItem(
                    productId = productId,
                    productName = productName,
                    itemCode = itemCode,
                    unitLevel = unitLevel,
                    unitName = unitName,
                    quantity = quantity,
                    piecesPerUnit = piecesPerUnit,
                    totalPieces = totalPieces,
                    unitValueInr = unitValueInr,
                    lineValueInr = totalValueInr
                )
            )
        } else {
            emptyList()
        }
    }

    fun effectiveItemsSummary(): String =
        itemsSummary.ifBlank { "$quantity $unitName $productName" }

    companion object {
        fun encodeItems(items: List<ExchangeLineItem>): String {
            val arr = JSONArray()
            items.forEach { item ->
                arr.put(
                    JSONObject().apply {
                        put("productId", item.productId)
                        put("productName", item.productName)
                        put("itemCode", item.itemCode)
                        put("unitLevel", item.unitLevel)
                        put("unitName", item.unitName)
                        put("quantity", item.quantity)
                        put("piecesPerUnit", item.piecesPerUnit)
                        put("totalPieces", item.totalPieces)
                        put("unitValueInr", item.unitValueInr)
                        put("lineValueInr", item.lineValueInr)
                    }
                )
            }
            return arr.toString()
        }
    }
}

object ReturnNoteType {
    const val SALES_RETURN = "SALES_RETURN"       // Credit Note (Customer returns goods to us)
    const val PURCHASE_RETURN = "PURCHASE_RETURN" // Debit Note (We return goods to Supplier)
}

object ReturnRefundMode {
    const val KHATA_ADJUST = "KHATA_ADJUST"
    const val CASH = "CASH"
    const val UPI = "UPI"
    const val BANK = "BANK"
}

@Keep
@IgnoreExtraProperties
data class ReturnNote(
    @DocumentId val id: String = "",
    val userId: String = "",
    val noteType: String = ReturnNoteType.SALES_RETURN,
    val noteNumber: String = "",
    val linkedTxnId: String = "",
    val linkedBillNumber: String = "",
    val partyId: String = "",
    val partyName: String = "Walk-in Cash",
    val refundMode: String = ReturnRefundMode.KHATA_ADJUST,
    val totalAmount: Double = 0.0,
    val noteDateMs: Long = 0L,
    val reason: String = "",
    val staffName: String = "Boss",
    val itemsSummary: String = "",
    val lineItemsJson: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun parseLineItems(): List<BillLineSnapshot> {
        if (lineItemsJson.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(lineItemsJson)
            (0 until arr.length()).mapNotNull { idx ->
                val o = arr.optJSONObject(idx) ?: return@mapNotNull null
                BillLineSnapshot(
                    productId = o.optString("productId"),
                    itemCode = o.optLong("itemCode", 0L),
                    productName = o.optString("productName"),
                    unitLevel = o.optInt("unitLevel", 1),
                    unitName = o.optString("unitName", "Pc"),
                    quantity = o.optLong("quantity", 1L),
                    piecesPerUnit = o.optLong("piecesPerUnit", 1L),
                    rate = o.optDouble("rate", 0.0),
                    costRate = o.optDouble("costRate", 0.0),
                    mrp = o.optDouble("mrp", 0.0),
                    lineTotal = o.optDouble("lineTotal", 0.0)
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}

object FinanceVaultType {
    const val BANK_ACCOUNT = "BANK_ACCOUNT"
    const val CREDIT_CARD = "CREDIT_CARD"
    const val DEBIT_CARD = "DEBIT_CARD"
}

@Keep
@IgnoreExtraProperties
data class FinanceVaultItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val itemType: String = FinanceVaultType.BANK_ACCOUNT,
    val institutionName: String = "",
    val holderName: String = "",
    val numberOrAccount: String = "",
    val ifscOrExpiry: String = "",
    val branchOrCvv: String = "",
    val pinCode: String = "",
    val upiId: String = "",
    val creditLimit: Double = 0.0,
    val billingDay: Int = 0,
    val dueDay: Int = 0,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun maskedNumber(): String {
        val clean = numberOrAccount.replace(" ", "").trim()
        if (clean.length <= 4) return clean.ifBlank { "—" }
        return "•••• •••• ${clean.takeLast(4)}"
    }

    fun formattedShareableBankText(shopName: String = ""): String = buildString {
        if (shopName.isNotBlank()) appendLine(shopName)
        appendLine("Bank: ${institutionName.ifBlank { "Bank Account" }}")
        if (holderName.isNotBlank()) appendLine("A/C Holder: $holderName")
        if (numberOrAccount.isNotBlank()) appendLine("A/C No: $numberOrAccount")
        if (ifscOrExpiry.isNotBlank()) appendLine("IFSC: ${ifscOrExpiry.uppercase()}")
        if (branchOrCvv.isNotBlank()) appendLine("Branch: $branchOrCvv")
        if (upiId.isNotBlank()) appendLine("UPI ID: $upiId")
    }.trim()
}

enum class AiAssistantRole(
    val label: String,
    val badge: String,
    val systemHint: String
) {
    BUSINESS_ADVISOR(
        label = "Business Advisor",
        badge = "All-Round",
        systemHint = "Help the Indian semi-wholesaler with daily revenue, cashflow, customer recovery, supplier planning, and store strategy."
    ),
    PRICING_MARGIN(
        label = "Pricing & Margin",
        badge = "Profit",
        systemHint = "Focus on wholesale vs retail tier pricing (Pc/Pkt/Ctn/Case), GST-aware margins, bulk discount slabs, and avoiding below-cost sales."
    ),
    STOCK_RESTOCK(
        label = "Stock & Restock",
        badge = "Inventory",
        systemHint = "Focus on fast-moving SKUs, low-stock reorder quantities, dead-stock clearance, B2B shop stock exchanges, and expiry/return control."
    )
}

data class AiChatMessage(
    val id: String,
    val role: String, // "USER" | "MODEL"
    val text: String,
    val modelUsed: String = "",
    val isStreaming: Boolean = false,
    val timestampMs: Long = System.currentTimeMillis()
)

@Keep
data class CouponDenominationLine(
    val faceValueInr: Double = 0.0,
    val count: Int = 0
) {
    fun lineTotal(): Double = faceValueInr.coerceAtLeast(0.0) * count.coerceAtLeast(0)
}

@Keep
@IgnoreExtraProperties
data class CouponBatch(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val faceValueInr: Double = 0.0,
    val couponCount: Int = 0,
    val serialPrefix: String = "CPN-",
    val startSerial: Int = 1,
    val checkedIndicesJson: String = "[]",
    val linesJson: String = "[]",
    val notes: String = "",
    val staffName: String = "Boss",
    val countedAtMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun parseLines(): List<CouponDenominationLine> {
        val decoded = if (linesJson.isNotBlank() && linesJson != "[]") {
            try {
                val arr = JSONArray(linesJson)
                (0 until arr.length()).mapNotNull { idx ->
                    val o = arr.optJSONObject(idx) ?: return@mapNotNull null
                    val v = o.optDouble("faceValueInr", 0.0)
                    val c = o.optInt("count", 0)
                    if (v > 0.0 && c > 0) CouponDenominationLine(v, c) else null
                }
            } catch (_: Exception) {
                emptyList()
            }
        } else {
            emptyList()
        }
        val base = if (decoded.isNotEmpty()) {
            decoded
        } else if (faceValueInr > 0.0 && couponCount > 0) {
            listOf(CouponDenominationLine(faceValueInr, couponCount))
        } else {
            emptyList()
        }
        // Group identical denominations and sort strictly lowest value -> highest value (Sr No. 1 lowest)
        return base
            .groupBy { kotlin.math.round(it.faceValueInr * 100.0) / 100.0 }
            .map { (rate, group) -> CouponDenominationLine(faceValueInr = rate, count = group.sumOf { it.count }) }
            .sortedBy { it.faceValueInr }
    }

    fun effectiveTotalPieces(): Int =
        parseLines().sumOf { it.count }.takeIf { it > 0 } ?: couponCount.coerceAtLeast(0)

    fun effectiveTotalValue(): Double =
        parseLines().sumOf { it.lineTotal() }.takeIf { it > 0.0 } ?: totalValue()

    fun totalValue(): Double = (faceValueInr.coerceAtLeast(0.0) * couponCount.coerceAtLeast(0))

    fun parseCheckedIndices(): Set<Int> {
        if (checkedIndicesJson.isBlank() || checkedIndicesJson == "[]") return emptySet()
        return try {
            val arr = JSONArray(checkedIndicesJson)
            (0 until arr.length()).mapNotNull { idx ->
                val v = arr.optInt(idx, -1)
                if (v >= 0) v else null
            }.toSet()
        } catch (_: Exception) {
            emptySet()
        }
    }

    fun checkedCount(): Int = parseCheckedIndices().count { it in 0 until couponCount }

    fun verifiedValue(): Double = checkedCount() * faceValueInr.coerceAtLeast(0.0)

    fun serialLabel(index: Int): String {
        val number = startSerial + index
        val cleanPrefix = serialPrefix.trim()
        return "$cleanPrefix${number.toString().padStart(3, '0')}"
    }

    fun formattedReceiptText(shopName: String = ""): String = buildString {
        val lines = parseLines()
        if (shopName.isNotBlank()) appendLine("*${shopName.trim()}*")
        appendLine("*COUPON RECEIPT — ${title.ifBlank { "Coupon Batch" }}*")
        val ts = countedAtMs.takeIf { it > 0L } ?: (createdAt?.seconds ?: 0L) * 1000L
        if (ts > 0L) {
            val fmt = java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", java.util.Locale.getDefault())
            appendLine("Date: ${fmt.format(java.util.Date(ts))}")
        }
        appendLine("────────────────────")
        lines.forEachIndexed { idx, line ->
            val vText = formatPlainNum(line.faceValueInr)
            val totText = formatPlainNum(line.lineTotal())
            appendLine("${idx + 1}. ₹$vText × ${line.count} = ₹$totText")
        }
        appendLine("────────────────────")
        appendLine("Total Coupons: ${effectiveTotalPieces()} pcs")
        appendLine("*Grand Total: ₹${formatPlainNum(effectiveTotalValue())}*")
        if (notes.isNotBlank()) appendLine("Note: ${notes.trim()}")
        if (staffName.isNotBlank()) appendLine("Counted by: $staffName")
    }.trim()

    companion object {
        fun encodeCheckedIndices(indices: Set<Int>): String {
            val arr = JSONArray()
            indices.sorted().forEach { arr.put(it) }
            return arr.toString()
        }

        fun encodeLines(lines: List<CouponDenominationLine>): String {
            val merged = lines
                .filter { it.faceValueInr > 0.0 && it.count > 0 }
                .groupBy { kotlin.math.round(it.faceValueInr * 100.0) / 100.0 }
                .map { (rate, group) -> CouponDenominationLine(rate, group.sumOf { it.count }) }
                .sortedBy { it.faceValueInr }
            val arr = JSONArray()
            merged.forEach { line ->
                arr.put(
                    JSONObject().apply {
                        put("faceValueInr", line.faceValueInr)
                        put("count", line.count)
                    }
                )
            }
            return arr.toString()
        }

        private fun formatPlainNum(value: Double): String {
            val rounded = kotlin.math.round(value)
            return if (kotlin.math.abs(value - rounded) < 0.005) {
                java.text.NumberFormat.getNumberInstance(java.util.Locale("en", "IN")).format(rounded.toLong())
            } else {
                String.format(java.util.Locale("en", "IN"), "%,.2f", value)
            }
        }
    }
}
