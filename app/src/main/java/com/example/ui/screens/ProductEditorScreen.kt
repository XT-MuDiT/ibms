package com.example.ui.screens

import com.example.ui.theme.NeoOnAccent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import com.example.ui.neo.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.example.ui.neo.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.BusinessProfile
import com.example.data.model.Product
import com.example.data.model.ProductEditorDraft
import com.example.data.model.UnitLevel
import com.example.data.model.UnitTemplate
import com.example.ui.components.BarcodeScannerScreen
import com.example.ui.components.CredBracketCard
import com.example.ui.components.CredCircleBadge
import com.example.ui.components.CredConfirmDialog
import com.example.ui.components.CredElevatedCard
import com.example.ui.components.CredObsidianCard
import com.example.ui.components.SubScreenScaffold
import com.example.ui.components.TrainingTipBanner
import com.example.ui.components.credDarkTextFieldColors
import com.example.ui.localization.Strings
import com.example.ui.theme.AuroraBlue
import com.example.ui.theme.AuroraEmerald
import com.example.ui.theme.AuroraPurple
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltOnContainer
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CoralSecondary
import com.example.ui.theme.CredMonoMediumStyle
import com.example.ui.theme.CredOverlineStyle
import com.example.ui.theme.FintechIndigo
import com.example.ui.theme.FintechIndigoInk
import com.example.ui.theme.FintechIndigoTint
import com.example.ui.theme.GoldBrightOnDark
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.LossCrimson
import com.example.ui.theme.LossCrimsonBg
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianOnPrimary
import com.example.ui.theme.ObsidianPrimary
import com.example.ui.theme.SkyPositive
import com.example.ui.theme.SkyPositiveBg
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.SurfacePure
import com.example.ui.util.HardwareBarcodeBus
import com.example.ui.util.SuccessSoundPlayer
import com.example.ui.util.formatInr
import kotlin.math.roundToLong

private enum class ProductSetupMode(val title: String, val subtitle: String) {
    SINGLE("Single Item", "1 Unit • Rate & Stock"),
    MULTI_PACK("Multi-Pack", "2–4 Tiers + Extra"),
    WEIGHT("Weight Item", "Kg / 100g / Bag")
}

@Composable
fun ProductEditorScreen(
    strings: Strings,
    initialProduct: Product?,
    existingProducts: List<Product>,
    profile: BusinessProfile?,
    trainingMode: Boolean,
    unitTemplates: List<UnitTemplate> = UnitTemplate.DEFAULT_TEMPLATES,
    draft: ProductEditorDraft? = null,
    onUpdateDraft: (((ProductEditorDraft) -> ProductEditorDraft) -> Unit)? = null,
    lockZeroOpeningStock: Boolean = false,
    onOpenUnitManagement: (() -> Unit)? = null,
    onSaveAsUnitTemplate: ((UnitTemplate) -> Unit)? = null,
    onAddCustomCategoryRange: ((categoryName: String, startCode: Long) -> Unit)? = null,
    improvizedMode: Boolean = false,
    isBoss: Boolean = true,
    isSaving: Boolean = false,
    onOpenCalculator: () -> Unit = {},
    onSwitchToEditProduct: ((Product) -> Unit)? = null,
    onReplaceProduct: ((oldProductId: String, newProduct: Product) -> Unit)? = null,
    onSave: (Product) -> Unit,
    onDelete: ((String) -> Unit)? = null,
    onBack: () -> Unit
) {
    val palette = LocalIbmsPalette.current
    val isEditing = initialProduct != null && initialProduct.id.isNotBlank()
    val effectiveLockZeroStock = lockZeroOpeningStock && !isEditing
    var showScanner by remember { mutableStateOf(false) }
    var showDiscardDialog by remember { mutableStateOf(false) }
    var showSaveConfirmDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var showSavePresetDialog by remember { mutableStateOf(false) }
    var presetNameInput by remember { mutableStateOf("") }
    var categoryMenuExpanded by remember { mutableStateOf(false) }
    var showCustomCategoryDialog by remember { mutableStateOf(false) }
    var customCategoryName by remember { mutableStateOf("") }
    var customCategoryStartCode by remember { mutableStateOf("") }
    var replaceTargetOldId by remember { mutableStateOf<String?>(null) }

    val parsedCategoryRanges = remember(profile?.itemCodeRanges) {
        BusinessProfile.parseItemCodeRanges(profile?.itemCodeRanges.orEmpty())
    }
    val extraProductCategories = remember(existingProducts, parsedCategoryRanges) {
        val known = parsedCategoryRanges.map { it.category.lowercase() }.toSet()
        existingProducts.map { it.category.trim() }
            .filter { it.isNotBlank() && it.lowercase() !in known }
            .distinct()
            .sorted()
    }
    val suggestedNextCustomStart = remember(parsedCategoryRanges, existingProducts) {
        val maxRangeEnd = parsedCategoryRanges.maxOfOrNull { it.endCode } ?: 499L
        val maxExisting = existingProducts.maxOfOrNull { it.itemCode } ?: 0L
        val baseBlock = ((maxOf(maxRangeEnd, maxExisting) / 100L) + 1L) * 100L + 1L
        baseBlock.coerceAtLeast(501L)
    }

    fun Double.fmt(): String {
        if (this <= 0.0) return ""
        val rounded = (this * 10000.0).roundToLong() / 10000.0
        return if (rounded % 1.0 == 0.0) {
            rounded.toLong().toString()
        } else {
            String.format(java.util.Locale.US, "%.4f", rounded)
                .trimEnd('0')
                .let { if (it.endsWith('.')) it.dropLast(1) else it }
        }
    }

    // Card 1: Identity (initialized from ViewModel draft when present so state survives UnitTemplates navigation)
    val stateKey = initialProduct?.id ?: "new_product"
    var name by remember(stateKey) { mutableStateOf(draft?.name ?: initialProduct?.name ?: "") }
    var itemCode by remember(stateKey) {
        mutableStateOf(
            draft?.itemCodeText
                ?: if ((initialProduct?.itemCode ?: 0L) > 0L) initialProduct!!.itemCode.toString() else ""
        )
    }
    var category by remember(stateKey) {
        mutableStateOf(draft?.category?.ifBlank { null } ?: initialProduct?.category ?: "General")
    }
    var barcode by remember(stateKey) { mutableStateOf(draft?.barcode ?: initialProduct?.barcode ?: "") }

    // Card 2: Dynamic 1..4 Pack Levels
    var unitLevels by remember(stateKey) {
        mutableIntStateOf((draft?.unitLevels ?: initialProduct?.unitLevels ?: 3).coerceIn(1, 4))
    }
    var u1Name by remember(stateKey) { mutableStateOf(draft?.unit1Name ?: initialProduct?.unit1Name ?: "Pc") }
    var u2Name by remember(stateKey) { mutableStateOf(draft?.unit2Name ?: initialProduct?.unit2Name ?: "Pkt") }
    var u3Name by remember(stateKey) { mutableStateOf(draft?.unit3Name ?: initialProduct?.unit3Name ?: "Ctn") }
    var u4Name by remember(stateKey) { mutableStateOf(draft?.unit4Name ?: initialProduct?.unit4Name ?: "Case") }

    var u1Per2 by remember(stateKey) {
        mutableStateOf(draft?.u1Per2Text ?: (initialProduct?.unit1PerUnit2 ?: 24L).toString())
    }
    var u2Per3 by remember(stateKey) {
        mutableStateOf(draft?.u2Per3Text ?: (initialProduct?.unit2PerUnit3 ?: 12L).toString())
    }
    var u3Per4 by remember(stateKey) {
        mutableStateOf(draft?.u3Per4Text ?: (initialProduct?.unit3PerUnit4 ?: 5L).toString())
    }
    var extraPcs2 by remember(stateKey) {
        mutableStateOf(
            draft?.extraPcs2Text
                ?: initialProduct?.extraPiecesPerUnit2?.takeIf { it > 0L }?.toString()
                ?: ""
        )
    }
    var extraPcs3 by remember(stateKey) {
        mutableStateOf(
            draft?.extraPcs3Text
                ?: initialProduct?.extraPiecesPerUnit3?.takeIf { it > 0L }?.toString()
                ?: ""
        )
    }
    var extraPcs4 by remember(stateKey) {
        mutableStateOf(
            draft?.extraPcs4Text
                ?: initialProduct?.extraPiecesPerUnit4?.takeIf { it > 0L }?.toString()
                ?: ""
        )
    }
    var isWeightBased by remember(stateKey) {
        mutableStateOf(draft?.isWeightBased ?: initialProduct?.isWeightProduct() ?: false)
    }
    var weightMinGrams by remember(stateKey) {
        mutableIntStateOf((draft?.weightMinGrams ?: initialProduct?.weightMinGrams ?: 100).let { if (it <= 1) 1 else 100 })
    }
    var rateEntryPerKg by remember(stateKey) { mutableStateOf(false) }

    var setupMode by remember(stateKey) {
        val initWeight = draft?.isWeightBased ?: initialProduct?.isWeightProduct() ?: false
        val initLevels = (draft?.unitLevels ?: initialProduct?.unitLevels ?: 3).coerceIn(1, 4)
        mutableStateOf(
            when {
                initWeight -> ProductSetupMode.WEIGHT
                initLevels <= 1 -> ProductSetupMode.SINGLE
                else -> ProductSetupMode.MULTI_PACK
            }
        )
    }
    var showExtraLoosePieces by remember(stateKey) {
        mutableStateOf(
            extraPcs2.isNotBlank() || extraPcs3.isNotBlank() || extraPcs4.isNotBlank()
        )
    }
    var showAlertSettings by remember(stateKey) { mutableStateOf(false) }
    var hardwareScanFeedback by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        HardwareBarcodeBus.scans.collect { scannedCode ->
            barcode = scannedCode
            hardwareScanFeedback = "Scanner captured: $scannedCode"
            SuccessSoundPlayer.playScanBeep()
        }
    }

    val safeU1 = u1Name.ifBlank { "Pc" }
    val safeU2 = u2Name.ifBlank { "Pkt" }
    val safeU3 = u3Name.ifBlank { "Ctn" }
    val safeU4 = u4Name.ifBlank { "Case" }

    val n12 = (u1Per2.toLongOrNull() ?: 1L).coerceAtLeast(1L)
    val n23 = (u2Per3.toLongOrNull() ?: 1L).coerceAtLeast(1L)
    val n34 = (u3Per4.toLongOrNull() ?: 1L).coerceAtLeast(1L)
    val e2 = (extraPcs2.toLongOrNull() ?: 0L).coerceAtLeast(0L)
    val e3 = (extraPcs3.toLongOrNull() ?: 0L).coerceAtLeast(0L)
    val e4 = (extraPcs4.toLongOrNull() ?: 0L).coerceAtLeast(0L)

    // Exact integer pack hierarchy supporting bonus/extra base pieces (e.g. 2 Sack × 50 Pkt + 1 Extra = 101 Pkt)
    val pcsInL2 = if (unitLevels >= 2) n12 + e2 else 1L
    val pcsInL3 = if (unitLevels >= 3) (pcsInL2 * n23) + e3 else pcsInL2
    val pcsInL4 = if (unitLevels >= 4) (pcsInL3 * n34) + e4 else pcsInL3

    val bulkPiecesFactor = when (unitLevels) {
        1 -> 1L
        2 -> pcsInL2
        3 -> pcsInL3
        else -> pcsInL4
    }.coerceAtLeast(1L)

    val bulkUnitName = when (unitLevels) {
        1 -> safeU1
        2 -> safeU2
        3 -> safeU3
        else -> safeU4
    }

    fun piecesForLevel(lvl: Int): Long = when (lvl) {
        1 -> 1L
        2 -> pcsInL2
        3 -> pcsInL3
        else -> pcsInL4
    }.coerceAtLeast(1L)

    // Pricing per level
    var mrp1 by remember(stateKey) { mutableStateOf(draft?.mrp1 ?: initialProduct?.mrp1?.fmt() ?: "") }
    var cp1 by remember(stateKey) { mutableStateOf(draft?.cp1 ?: initialProduct?.cp1?.fmt() ?: "") }
    var sp1 by remember(stateKey) { mutableStateOf(draft?.sp1 ?: initialProduct?.sp1?.fmt() ?: "") }

    var mrp2 by remember(stateKey) { mutableStateOf(draft?.mrp2 ?: initialProduct?.mrp2?.fmt() ?: "") }
    var cp2 by remember(stateKey) { mutableStateOf(draft?.cp2 ?: initialProduct?.cp2?.fmt() ?: "") }
    var sp2 by remember(stateKey) { mutableStateOf(draft?.sp2 ?: initialProduct?.sp2?.fmt() ?: "") }

    var mrp3 by remember(stateKey) { mutableStateOf(draft?.mrp3 ?: initialProduct?.mrp3?.fmt() ?: "") }
    var cp3 by remember(stateKey) { mutableStateOf(draft?.cp3 ?: initialProduct?.cp3?.fmt() ?: "") }
    var sp3 by remember(stateKey) { mutableStateOf(draft?.sp3 ?: initialProduct?.sp3?.fmt() ?: "") }

    var mrp4 by remember(stateKey) { mutableStateOf(draft?.mrp4 ?: initialProduct?.mrp4?.fmt() ?: "") }
    var cp4 by remember(stateKey) { mutableStateOf(draft?.cp4 ?: initialProduct?.cp4?.fmt() ?: "") }
    var sp4 by remember(stateKey) { mutableStateOf(draft?.sp4 ?: initialProduct?.sp4?.fmt() ?: "") }

    // Flexible source tier selector for Multi-Pack & Single CP/SP entry (1 = Base, 2 = Middle, unitLevels = Bulk)
    var rateSourceLevel by remember(stateKey) { mutableIntStateOf(unitLevels.coerceIn(1, 4)) }
    LaunchedEffect(unitLevels) {
        if (rateSourceLevel > unitLevels) rateSourceLevel = unitLevels
    }

    fun levelCpValue(lvl: Int): String = when (lvl) {
        1 -> cp1; 2 -> cp2; 3 -> cp3; else -> cp4
    }
    fun levelSpValue(lvl: Int): String = when (lvl) {
        1 -> sp1; 2 -> sp2; 3 -> sp3; else -> sp4
    }

    var bulkCpInput by remember(stateKey) {
        mutableStateOf(
            when (unitLevels) {
                1 -> cp1; 2 -> cp2; 3 -> cp3; else -> cp4
            }.ifBlank { initialProduct?.effectiveCpForLevel(initialProduct.highestLevel())?.fmt() ?: "" }
        )
    }
    var bulkSpInput by remember(stateKey) {
        mutableStateOf(
            when (unitLevels) {
                1 -> sp1; 2 -> sp2; 3 -> sp3; else -> sp4
            }.ifBlank { initialProduct?.effectiveSpForLevel(initialProduct.highestLevel())?.fmt() ?: "" }
        )
    }
    var tierCpInput by remember(stateKey) { mutableStateOf(bulkCpInput) }
    var tierSpInput by remember(stateKey) { mutableStateOf(bulkSpInput) }
    var kgMrpInput by remember(stateKey) {
        mutableStateOf(
            mrp3.ifBlank {
                val baseVal = mrp1.toDoubleOrNull()
                if (baseVal != null && baseVal > 0.0) (baseVal * 1000.0).fmt() else ""
            }
        )
    }

    fun syncMrpsFromBase(baseMrpStr: String) {
        val base = baseMrpStr.toDoubleOrNull()
        if (base != null && base > 0.0) {
            mrp2 = if (unitLevels >= 2) (base * pcsInL2).fmt() else ""
            mrp3 = if (unitLevels >= 3) (base * pcsInL3).fmt() else ""
            mrp4 = if (unitLevels >= 4) (base * pcsInL4).fmt() else ""
            if (isWeightBased) {
                kgMrpInput = (base * 1000.0).fmt()
            }
        }
    }

    fun syncMrpsFromKg(kgMrpStr: String) {
        val perKg = kgMrpStr.toDoubleOrNull()
        if (perKg != null && perKg > 0.0) {
            mrp1 = (perKg / 1000.0).fmt()
            mrp2 = (perKg / 10.0).fmt()
            mrp3 = kgMrpStr
            mrp4 = (perKg * n34).fmt()
        } else if (kgMrpStr.isBlank()) {
            mrp1 = ""
            mrp2 = ""
            mrp3 = ""
            mrp4 = ""
        }
    }

    fun syncCpFromTier(rateStr: String, sourceLvl: Int) {
        val rateVal = rateStr.toDoubleOrNull()
        if (rateVal != null && rateVal > 0.0) {
            val factor = piecesForLevel(sourceLvl.coerceIn(1, unitLevels)).coerceAtLeast(1L).toDouble()
            val perPc = rateVal / factor
            cp1 = if (sourceLvl == 1) rateStr else perPc.fmt()
            if (unitLevels >= 2) cp2 = if (sourceLvl == 2) rateStr else (perPc * pcsInL2).fmt()
            if (unitLevels >= 3) cp3 = if (sourceLvl == 3) rateStr else (perPc * pcsInL3).fmt()
            if (unitLevels >= 4) cp4 = if (sourceLvl == 4) rateStr else (perPc * pcsInL4).fmt()
            bulkCpInput = if (sourceLvl == unitLevels) rateStr else (perPc * bulkPiecesFactor).fmt()
        } else if (rateStr.isBlank()) {
            cp1 = ""; cp2 = ""; cp3 = ""; cp4 = ""; bulkCpInput = ""
        }
    }

    fun syncSpFromTier(rateStr: String, sourceLvl: Int) {
        val rateVal = rateStr.toDoubleOrNull()
        if (rateVal != null && rateVal > 0.0) {
            val factor = piecesForLevel(sourceLvl.coerceIn(1, unitLevels)).coerceAtLeast(1L).toDouble()
            val perPc = rateVal / factor
            sp1 = if (sourceLvl == 1) rateStr else perPc.fmt()
            if (unitLevels >= 2) sp2 = if (sourceLvl == 2) rateStr else (perPc * pcsInL2).fmt()
            if (unitLevels >= 3) sp3 = if (sourceLvl == 3) rateStr else (perPc * pcsInL3).fmt()
            if (unitLevels >= 4) sp4 = if (sourceLvl == 4) rateStr else (perPc * pcsInL4).fmt()
            bulkSpInput = if (sourceLvl == unitLevels) rateStr else (perPc * bulkPiecesFactor).fmt()
        } else if (rateStr.isBlank()) {
            sp1 = ""; sp2 = ""; sp3 = ""; sp4 = ""; bulkSpInput = ""
        }
    }

    fun syncCpFromBulk(bulkStr: String) {
        syncCpFromTier(bulkStr, unitLevels)
        tierCpInput = levelCpValue(rateSourceLevel.coerceIn(1, unitLevels))
    }

    fun syncSpFromBulk(bulkStr: String) {
        syncSpFromTier(bulkStr, unitLevels)
        tierSpInput = levelSpValue(rateSourceLevel.coerceIn(1, unitLevels))
    }

    // Opening Stock breakdown
    val initialBreakdown = remember(stateKey) {
        initialProduct?.breakdownCounts()?.toMap() ?: emptyMap()
    }
    var stockQty1 by remember(stateKey) {
        mutableStateOf(
            if (effectiveLockZeroStock) ""
            else draft?.stock1Text?.takeIf { it != "0" }
                ?: (initialBreakdown[UnitLevel.LEVEL_1] ?: 0L).let { if (it == 0L) "" else it.toString() }
        )
    }
    var stockQty2 by remember(stateKey) {
        mutableStateOf(
            if (effectiveLockZeroStock) ""
            else draft?.stock2Text?.takeIf { it != "0" }
                ?: (initialBreakdown[UnitLevel.LEVEL_2] ?: 0L).let { if (it == 0L) "" else it.toString() }
        )
    }
    var stockQty3 by remember(stateKey) {
        mutableStateOf(
            if (effectiveLockZeroStock) ""
            else draft?.stock3Text?.takeIf { it != "0" }
                ?: (initialBreakdown[UnitLevel.LEVEL_3] ?: 0L).let { if (it == 0L) "" else it.toString() }
        )
    }
    var stockQty4 by remember(stateKey) {
        mutableStateOf(
            if (effectiveLockZeroStock) ""
            else draft?.stock4Text?.takeIf { it != "0" }
                ?: (initialBreakdown[UnitLevel.LEVEL_4] ?: 0L).let { if (it == 0L) "" else it.toString() }
        )
    }

    // Low stock alert unit level (defaults to Level 3 when >= 3 levels, else highest active level)
    var lowStockAlertLevel by remember(stateKey) {
        val defaultLvl = if (unitLevels >= 3) 3 else unitLevels
        mutableIntStateOf(
            (draft?.lowStockAlertLevel?.takeIf { initialProduct != null } ?: initialProduct?.lowStockAlertLevel ?: defaultLvl)
                .coerceIn(1, (draft?.unitLevels ?: initialProduct?.unitLevels ?: 3).coerceIn(1, 4))
        )
    }
    var lowStockManuallyEdited by remember(stateKey) { mutableStateOf(isEditing) }
    val effectiveLowLevel = lowStockAlertLevel.coerceIn(1, unitLevels)
    val lowStockFactor = piecesForLevel(effectiveLowLevel)
    val lowStockUnitName = when (effectiveLowLevel) {
        1 -> safeU1
        2 -> safeU2
        3 -> safeU3
        else -> safeU4
    }

    val initLowQty = remember(stateKey) {
        draft?.lowStockQtyText ?: run {
            val p = initialProduct
            if (p == null) "1"
            else {
                val lvl = p.lowStockAlertLevel.coerceIn(1, p.normalizedLevels)
                val factor = p.piecesInLevel(UnitLevel.fromNumber(lvl)).coerceAtLeast(1L)
                (p.lowStockThresholdPieces / factor).coerceAtLeast(0L).toString()
            }
        }
    }
    var lowStockBulk by remember(stateKey) { mutableStateOf(initLowQty) }

    // Sync unit presets applied externally from UnitTemplatesScreen back into local state
    LaunchedEffect(
        draft?.unitLevels,
        draft?.unit1Name,
        draft?.unit2Name,
        draft?.unit3Name,
        draft?.unit4Name,
        draft?.u1Per2Text,
        draft?.u2Per3Text,
        draft?.u3Per4Text,
        draft?.lowStockAlertLevel
    ) {
        val d = draft ?: return@LaunchedEffect
        if (d.unitLevels != unitLevels) unitLevels = d.unitLevels.coerceIn(1, 4)
        if (d.unit1Name != u1Name) u1Name = d.unit1Name
        if (d.unit2Name != u2Name) u2Name = d.unit2Name
        if (d.unit3Name != u3Name) u3Name = d.unit3Name
        if (d.unit4Name != u4Name) u4Name = d.unit4Name
        if (d.u1Per2Text != u1Per2) u1Per2 = d.u1Per2Text
        if (d.u2Per3Text != u2Per3) u2Per3 = d.u2Per3Text
        if (d.u3Per4Text != u3Per4) u3Per4 = d.u3Per4Text
        if (d.lowStockAlertLevel != lowStockAlertLevel) {
            lowStockAlertLevel = d.lowStockAlertLevel.coerceIn(1, d.unitLevels.coerceIn(1, 4))
        }
        setupMode = when {
            d.isWeightBased -> ProductSetupMode.WEIGHT
            d.unitLevels <= 1 -> ProductSetupMode.SINGLE
            else -> ProductSetupMode.MULTI_PACK
        }
    }

    fun persistDraftNow() {
        onUpdateDraft?.invoke { cur ->
            cur.copy(
                editingProductId = initialProduct?.id,
                autoAddToPurchase = effectiveLockZeroStock,
                name = name,
                category = category,
                itemCodeText = itemCode,
                barcode = barcode,
                unitLevels = unitLevels,
                unit1Name = u1Name,
                unit2Name = u2Name,
                unit3Name = u3Name,
                unit4Name = u4Name,
                u1Per2Text = u1Per2,
                u2Per3Text = u2Per3,
                u3Per4Text = u3Per4,
                extraPcs2Text = extraPcs2,
                extraPcs3Text = extraPcs3,
                extraPcs4Text = extraPcs4,
                isWeightBased = isWeightBased,
                weightMinGrams = weightMinGrams,
                stock1Text = if (effectiveLockZeroStock) "0" else stockQty1,
                stock2Text = if (effectiveLockZeroStock) "0" else stockQty2,
                stock3Text = if (effectiveLockZeroStock) "0" else stockQty3,
                stock4Text = if (effectiveLockZeroStock) "0" else stockQty4,
                lowStockAlertLevel = effectiveLowLevel,
                lowStockQtyText = lowStockBulk,
                mrp1 = mrp1, cp1 = cp1, sp1 = sp1,
                mrp2 = mrp2, cp2 = cp2, sp2 = sp2,
                mrp3 = mrp3, cp3 = cp3, sp3 = sp3,
                mrp4 = mrp4, cp4 = cp4, sp4 = sp4
            )
        }
    }

    val totalOpeningPieces = if (effectiveLockZeroStock) 0L else {
        (stockQty1.toLongOrNull() ?: 0L).coerceAtLeast(0L) +
            (if (unitLevels >= 2) (stockQty2.toLongOrNull() ?: 0L).coerceAtLeast(0L) * pcsInL2 else 0L) +
            (if (unitLevels >= 3) (stockQty3.toLongOrNull() ?: 0L).coerceAtLeast(0L) * pcsInL3 else 0L) +
            (if (unitLevels >= 4) (stockQty4.toLongOrNull() ?: 0L).coerceAtLeast(0L) * pcsInL4 else 0L)
    }

    // Auto-default low stock to 10% of opening stock counted in Level 3 (or highest active level)
    LaunchedEffect(totalOpeningPieces, unitLevels, effectiveLowLevel, isEditing) {
        if (!isEditing && !lowStockManuallyEdited && totalOpeningPieces > 0L) {
            val prefLvl = if (unitLevels >= 3) 3 else unitLevels
            if (lowStockAlertLevel != prefLvl) {
                lowStockAlertLevel = prefLvl
            }
            val factor = piecesForLevel(prefLvl).coerceAtLeast(1L)
            val tenPctPieces = (totalOpeningPieces * 0.10)
            val inLevelUnits = (tenPctPieces / factor.toDouble()).roundToLong().coerceAtLeast(1L)
            lowStockBulk = inLevelUnits.toString()
        }
    }

    val lowStockThresholdPieces = ((lowStockBulk.toLongOrNull() ?: 0L).coerceAtLeast(0L)) * lowStockFactor

    // Uniqueness checks for itemCode AND product name
    val enteredCode = itemCode.toLongOrNull() ?: 0L
    val conflictingProduct = remember(enteredCode, existingProducts, initialProduct) {
        if (enteredCode <= 0L) null
        else existingProducts.firstOrNull { it.itemCode == enteredCode && it.id != initialProduct?.id }
    }
    val nameSearchMatches = remember(name, existingProducts, initialProduct) {
        val q = name.trim()
        if (q.length < 2) emptyList()
        else existingProducts.filter {
            it.id != initialProduct?.id && it.name.contains(q, ignoreCase = true)
        }.take(6)
    }
    val exactNameDuplicate = remember(name, existingProducts, initialProduct) {
        val q = name.trim()
        if (q.isBlank()) null
        else existingProducts.firstOrNull {
            it.id != initialProduct?.id && it.name.trim().equals(q, ignoreCase = true)
        }
    }
    val nextFreeCode = remember(existingProducts, initialProduct) {
        val used = existingProducts
            .filter { it.id != initialProduct?.id && it.itemCode > 0L }
            .map { it.itemCode }
            .toSet()
        var candidate = 1L
        while (used.contains(candidate)) candidate++
        candidate
    }

    fun snapshotString(): String = listOf(
        name, itemCode, category, barcode,
        unitLevels.toString(), u1Name, u2Name, u3Name, u4Name,
        u1Per2, u2Per3, u3Per4,
        extraPcs2, extraPcs3, extraPcs4, isWeightBased.toString(), weightMinGrams.toString(),
        mrp1, mrp2, mrp3, mrp4,
        cp1, cp2, cp3, cp4,
        sp1, sp2, sp3, sp4,
        stockQty1, stockQty2, stockQty3, stockQty4,
        effectiveLowLevel.toString(), lowStockBulk
    ).joinToString("|")

    val currentSnapshot = snapshotString()
    LaunchedEffect(currentSnapshot) {
        persistDraftNow()
    }

    val baselineSnapshot = remember(stateKey) { currentSnapshot }
    val isDirty = currentSnapshot != baselineSnapshot

    val handleBackAttempt: () -> Unit = {
        if (isDirty) {
            showDiscardDialog = true
        } else {
            onBack()
        }
    }

    fun buildCandidate(): Product = (initialProduct ?: Product()).copy(
        name = name.trim(),
        sku = "",
        itemCode = enteredCode,
        category = category.trim().ifBlank { "General" },
        supplierName = "",
        barcode = barcode.trim(),
        unitLevels = unitLevels,
        unit1Name = safeU1,
        unit2Name = safeU2,
        unit3Name = safeU3,
        unit4Name = safeU4,
        unit1PerUnit2 = n12,
        unit2PerUnit3 = n23,
        unit3PerUnit4 = n34,
        extraPiecesPerUnit2 = e2,
        extraPiecesPerUnit3 = e3,
        extraPiecesPerUnit4 = e4,
        isWeightBased = isWeightBased,
        weightMinGrams = weightMinGrams,
        stockTotalPieces = if (effectiveLockZeroStock) 0L else totalOpeningPieces,
        openingStockPieces = when {
            effectiveLockZeroStock -> 0L
            isEditing -> initialProduct!!.openingStockPieces
            else -> totalOpeningPieces
        },
        lowStockThresholdPieces = lowStockThresholdPieces,
        lowStockAlertLevel = effectiveLowLevel,
        mrp1 = mrp1.toDoubleOrNull() ?: 0.0,
        cp1 = cp1.toDoubleOrNull() ?: 0.0,
        sp1 = sp1.toDoubleOrNull() ?: 0.0,
        mrp2 = mrp2.toDoubleOrNull() ?: 0.0,
        cp2 = cp2.toDoubleOrNull() ?: 0.0,
        sp2 = sp2.toDoubleOrNull() ?: 0.0,
        mrp3 = mrp3.toDoubleOrNull() ?: 0.0,
        cp3 = cp3.toDoubleOrNull() ?: 0.0,
        sp3 = sp3.toDoubleOrNull() ?: 0.0,
        mrp4 = mrp4.toDoubleOrNull() ?: 0.0,
        cp4 = cp4.toDoubleOrNull() ?: 0.0,
        sp4 = sp4.toDoubleOrNull() ?: 0.0
    )

    if (showScanner) {
        BarcodeScannerScreen(
            title = strings.scanBarcode,
            onBarcodeDetected = { scanned ->
                barcode = scanned
                showScanner = false
            },
            onBack = { showScanner = false }
        )
        return
    }

    if (showDiscardDialog) {
        CredConfirmDialog(
            title = "Discard Unsaved Changes?",
            message = "You have unsaved edits for \"${name.ifBlank { "this product" }}\". Leaving now will discard what you typed.",
            confirmLabel = "Discard",
            dismissLabel = "Keep Editing",
            confirmColor = LossCrimson,
            icon = Icons.Default.Warning,
            onConfirm = {
                showDiscardDialog = false
                onBack()
            },
            onDismiss = { showDiscardDialog = false }
        )
    }

    if (showSaveConfirmDialog) {
        val cand = buildCandidate()
        PremiumStockSaveDialog(
            product = cand,
            isEditing = isEditing,
            bulkUnitName = bulkUnitName,
            effectiveLockZeroStock = effectiveLockZeroStock,
            confirmLabel = if (replaceTargetOldId != null) "Replace & Save" else strings.saveProduct,
            dismissLabel = strings.cancel,
            onConfirm = {
                val oldId = replaceTargetOldId
                showSaveConfirmDialog = false
                replaceTargetOldId = null
                if (!oldId.isNullOrBlank() && onReplaceProduct != null) {
                    onReplaceProduct(oldId, cand)
                } else {
                    onSave(cand)
                }
            },
            onDismiss = {
                showSaveConfirmDialog = false
                replaceTargetOldId = null
            }
        )
    }

    if (showDeleteConfirmDialog && isEditing && onDelete != null) {
        CredConfirmDialog(
            title = strings.deleteProduct,
            message = "Permanently remove \"${initialProduct!!.name}\" from inventory?",
            confirmLabel = strings.deleteProduct,
            dismissLabel = strings.cancel,
            confirmColor = LossCrimson,
            icon = Icons.Default.DeleteOutline,
            onConfirm = {
                showDeleteConfirmDialog = false
                onDelete(initialProduct.id)
            },
            onDismiss = { showDeleteConfirmDialog = false }
        )
    }

    if (showSavePresetDialog && onSaveAsUnitTemplate != null) {
        AlertDialog(
            onDismissRequest = { showSavePresetDialog = false },
            containerColor = SurfacePure,
            title = { Text("Save Current Units as Preset", fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Save $safeU1 / $safeU2 ($n12) ${if (unitLevels >= 3) "/ $safeU3 ($n23)" else ""} so other items can apply it in 1 tap.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                    OutlinedTextField(
                        value = presetNameInput,
                        onValueChange = { presetNameInput = it },
                        label = { Text("Preset Name *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveAsUnitTemplate(
                            UnitTemplate(
                                name = presetNameInput.trim(),
                                unitLevels = unitLevels,
                                unit1Name = safeU1,
                                unit2Name = safeU2,
                                unit3Name = safeU3,
                                unit4Name = safeU4,
                                unit1PerUnit2 = n12,
                                unit2PerUnit3 = n23,
                                unit3PerUnit4 = n34,
                                defaultAlertLevel = effectiveLowLevel
                            )
                        )
                        showSavePresetDialog = false
                        presetNameInput = ""
                    },
                    enabled = presetNameInput.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = ObsidianPrimary)
                ) {
                    Text("Save Preset", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSavePresetDialog = false }) { Text(strings.cancel) }
            }
        )
    }

    if (showCustomCategoryDialog) {
        AlertDialog(
            onDismissRequest = { showCustomCategoryDialog = false },
            containerColor = SurfacePure,
            title = {
                Text(
                    text = "Add Custom Category",
                    fontWeight = FontWeight.ExtraBold,
                    color = InkPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Create a custom category with its own starting Item Code range. Available for both Boss and Staff.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                    OutlinedTextField(
                        value = customCategoryName,
                        onValueChange = { customCategoryName = it },
                        label = { Text("Category Name (e.g. Soap & Detergent) *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("custom_category_name_input")
                    )
                    OutlinedTextField(
                        value = customCategoryStartCode,
                        onValueChange = { customCategoryStartCode = it.filter(Char::isDigit).take(6) },
                        label = { Text("Starting Item Code (e.g. $suggestedNextCustomStart)") },
                        supportingText = {
                            val startVal = customCategoryStartCode.toLongOrNull() ?: suggestedNextCustomStart
                            Text("Auto-assigns codes $startVal–${startVal + 98} for this category")
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("custom_category_code_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = customCategoryName.trim()
                        val startVal = (customCategoryStartCode.toLongOrNull() ?: suggestedNextCustomStart).coerceAtLeast(1L)
                        if (trimmed.isNotBlank()) {
                            onAddCustomCategoryRange?.invoke(trimmed, startVal)
                            category = trimmed
                            val used = existingProducts
                                .filter { it.id != initialProduct?.id && it.itemCode > 0L }
                                .map { it.itemCode }
                                .toSet()
                            var nextCode = startVal
                            while (used.contains(nextCode)) nextCode++
                            itemCode = nextCode.toString()
                            showCustomCategoryDialog = false
                            customCategoryName = ""
                            customCategoryStartCode = ""
                        }
                    },
                    enabled = customCategoryName.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ObsidianPrimary,
                        contentColor = ObsidianOnPrimary
                    ),
                    modifier = Modifier.testTag("confirm_custom_category_button")
                ) {
                    Text("Save & Assign Code", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomCategoryDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }

    val duplicateConflictBlocked = !isEditing && exactNameDuplicate != null
    val canSave = name.isNotBlank() && conflictingProduct == null && !duplicateConflictBlocked && !isSaving
    var currentStep by remember(stateKey) { mutableIntStateOf(0) }
    BackHandler(enabled = currentStep > 0) {
        currentStep = (currentStep - 1).coerceAtLeast(0)
    }

    SubScreenScaffold(
        title = if (isEditing) strings.editStock else strings.addStock,
        subtitle = "Step ${currentStep + 1} of 3 • ${when (currentStep) { 0 -> "Identity"; 1 -> "Packaging"; else -> "Rates & Stock" }}",
        onBack = handleBackAttempt,
        actions = {
            IconButton(
                onClick = onOpenCalculator,
                modifier = Modifier.testTag("product_editor_calc_btn")
            ) {
                Icon(
                    Icons.Default.Calculate,
                    contentDescription = "Open Calculator",
                    tint = palette.accentPurple
                )
            }
            if (isEditing && onDelete != null) {
                IconButton(onClick = { showDeleteConfirmDialog = true }) {
                    Icon(
                        Icons.Default.DeleteOutline,
                        contentDescription = strings.deleteProduct,
                        tint = LossCrimson
                    )
                }
            }
        }
    ) { innerModifier ->
        Column(
            modifier = innerModifier
                .fillMaxSize()
                .testTag("product_editor_screen")
        ) {
            // 3-Step Animated Wizard Bar
            val wizardSteps = listOf("01 Identity", "02 Packaging", "03 Rates & Stock")
            Surface(
                color = palette.card,
                border = BorderStroke(1.dp, palette.border),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    wizardSteps.forEachIndexed { idx, label ->
                        val isSelected = currentStep == idx
                        val isCompleted = idx < currentStep
                        Surface(
                            onClick = { currentStep = idx },
                            color = when {
                                isSelected -> palette.accentPurple
                                isCompleted -> AuroraEmerald.copy(alpha = 0.16f)
                                else -> palette.cardMuted
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("product_wizard_step_$idx")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isCompleted) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = null,
                                        tint = palette.accentEmerald,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                }
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                                    color = when {
                                        isSelected -> Color.White
                                        isCompleted -> palette.accentEmerald
                                        else -> palette.textSecondary
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            AnimatedContent(
                targetState = currentStep,
                transitionSpec = {
                    val forward = targetState > initialState
                    (slideInHorizontally(animationSpec = tween(260)) { if (forward) it / 2 else -it / 2 } + fadeIn(tween(220)))
                        .togetherWith(slideOutHorizontally(animationSpec = tween(220)) { if (forward) -it / 3 else it / 3 } + fadeOut(tween(180)))
                },
                label = "product_wizard_transition",
                modifier = Modifier.weight(1f)
            ) { step ->
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (step == 0 && trainingMode) {
                        item {
                            TrainingTipBanner(
                                visible = true,
                                text = "Step 1: Item Name, Category aur Code set karein. Next tap karke Packaging aur Rates chunein."
                            )
                        }
                    }

                    // STEP 0 -> CARD 1: Item Identity (Name Search + Duplicate Validation + Category + Code)
                    if (step == 0) {
                        item {
                CredElevatedCard(elevation = 6.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "01 • ITEM IDENTITY",
                            style = CredOverlineStyle,
                            color = ChampagneGold
                        )
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("${strings.productName} *") },
                            isError = duplicateConflictBlocked,
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("product_name_input")
                        )

                        if (exactNameDuplicate != null) {
                            Surface(
                                color = LossCrimsonBg,
                                border = BorderStroke(1.dp, LossCrimson.copy(alpha = 0.55f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("duplicate_name_warning")
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "\"${exactNameDuplicate.name}\" already exists (#${exactNameDuplicate.itemCode} • Stock: ${exactNameDuplicate.formattedStockBreakdown()}).",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = LossCrimson,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (onSwitchToEditProduct != null) {
                                            OutlinedButton(
                                                onClick = { onSwitchToEditProduct(exactNameDuplicate) },
                                                shape = RoundedCornerShape(10.dp),
                                                border = BorderStroke(1.dp, palette.accentPurple),
                                                modifier = Modifier.weight(1f).testTag("duplicate_edit_existing_btn")
                                            ) {
                                                Text(
                                                    "Edit Existing",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = palette.accentPurple,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                        if (isBoss && onReplaceProduct != null) {
                                            Button(
                                                onClick = {
                                                    replaceTargetOldId = exactNameDuplicate.id
                                                    showSaveConfirmDialog = true
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = LossCrimson,
                                                    contentColor = Color.White
                                                ),
                                                modifier = Modifier.weight(1f).testTag("duplicate_replace_delete_btn")
                                            ) {
                                                Text(
                                                    "Replace & Delete Old",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        } else if (nameSearchMatches.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Similar items already in stock:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkSecondary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(nameSearchMatches, key = { it.id }) { match ->
                                        Surface(
                                            onClick = { onSwitchToEditProduct?.invoke(match) },
                                            color = CobaltContainer.copy(alpha = 0.6f),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = "#${match.itemCode} ${match.name}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = CobaltOnContainer,
                                                maxLines = 1,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.weight(1.2f)) {
                                OutlinedTextField(
                                    value = category.ifBlank { "Select Category" },
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text(strings.categoryLabel, maxLines = 1, softWrap = false) },
                                    trailingIcon = {
                                        Icon(
                                            Icons.Default.ArrowDropDown,
                                            contentDescription = "Choose Category",
                                            tint = InkPrimary
                                        )
                                    },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .clickable { categoryMenuExpanded = true }
                                        .testTag("product_category_spinner")
                                )

                                DropdownMenu(
                                    expanded = categoryMenuExpanded,
                                    onDismissRequest = { categoryMenuExpanded = false }
                                ) {
                                    parsedCategoryRanges.forEach { range ->
                                        val nextInCat = BusinessProfile.nextFreeCodeForCategory(
                                            categoryName = range.category,
                                            rawRanges = profile?.itemCodeRanges.orEmpty(),
                                            existingProducts = existingProducts,
                                            excludeProductId = initialProduct?.id
                                        )
                                        DropdownMenuItem(
                                            text = {
                                                Column {
                                                    Text(
                                                        text = range.category,
                                                        fontWeight = FontWeight.Bold,
                                                        color = InkPrimary
                                                    )
                                                    Text(
                                                        text = "Range ${range.startCode}–${range.endCode}  •  Next #$nextInCat",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = InkSecondary
                                                    )
                                                }
                                            },
                                            onClick = {
                                                category = range.category
                                                itemCode = nextInCat.toString()
                                                categoryMenuExpanded = false
                                            }
                                        )
                                    }
                                    if (extraProductCategories.isNotEmpty()) {
                                        HorizontalDivider(color = BorderHairline)
                                        extraProductCategories.forEach { extraCat ->
                                            val nextInCat = BusinessProfile.nextFreeCodeForCategory(
                                                categoryName = extraCat,
                                                rawRanges = profile?.itemCodeRanges.orEmpty(),
                                                existingProducts = existingProducts,
                                                excludeProductId = initialProduct?.id
                                            )
                                            DropdownMenuItem(
                                                text = {
                                                    Column {
                                                        Text(
                                                            text = extraCat,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = InkPrimary
                                                        )
                                                        Text(
                                                            text = "Next free #$nextInCat",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = InkSecondary
                                                        )
                                                    }
                                                },
                                                onClick = {
                                                    category = extraCat
                                                    itemCode = nextInCat.toString()
                                                    categoryMenuExpanded = false
                                                }
                                            )
                                        }
                                    }
                                    HorizontalDivider(color = BorderHairline)
                                    DropdownMenuItem(
                                        leadingIcon = {
                                            Icon(
                                                Icons.Default.Add,
                                                contentDescription = null,
                                                tint = ObsidianPrimary
                                            )
                                        },
                                        text = {
                                            Text(
                                                text = "+ Custom Category",
                                                fontWeight = FontWeight.ExtraBold,
                                                color = ObsidianPrimary
                                            )
                                        },
                                        onClick = {
                                            categoryMenuExpanded = false
                                            customCategoryName = ""
                                            customCategoryStartCode = suggestedNextCustomStart.toString()
                                            showCustomCategoryDialog = true
                                        },
                                        modifier = Modifier.testTag("spinner_custom_category_option")
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = itemCode,
                                onValueChange = { raw ->
                                    val digits = raw.filter(Char::isDigit).take(6)
                                    itemCode = digits
                                    val num = digits.toLongOrNull()
                                    if (num != null) {
                                        val matched = matchCategoryFromRanges(num, profile?.itemCodeRanges.orEmpty())
                                        if (matched != null) category = matched
                                    }
                                },
                                label = { Text("${strings.itemCodeLabel} #", maxLines = 1, softWrap = false) },
                                isError = conflictingProduct != null,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("product_item_code_input")
                            )
                        }

                        if (conflictingProduct != null) {
                            Surface(
                                color = LossCrimsonBg,
                                border = BorderStroke(1.dp, LossCrimson.copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Code #$enteredCode already used by \"${conflictingProduct.name}\".",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = LossCrimson,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Surface(
                                        onClick = {
                                            itemCode = nextFreeCode.toString()
                                            val matched = matchCategoryFromRanges(nextFreeCode, profile?.itemCodeRanges.orEmpty())
                                            if (matched != null) category = matched
                                        },
                                        color = ObsidianPrimary,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = "Use #$nextFreeCode",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GoldBrightOnDark,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = barcode,
                                onValueChange = {
                                    barcode = it
                                    hardwareScanFeedback = null
                                },
                                label = { Text("${strings.barcodeLabel} (${strings.optional})", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("product_barcode_input")
                            )
                            OutlinedButton(
                                onClick = { showScanner = true },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.height(54.dp)
                            ) {
                                Icon(Icons.Default.QrCodeScanner, contentDescription = strings.scanBarcode)
                            }
                        }
                        if (!hardwareScanFeedback.isNullOrBlank()) {
                            Surface(
                                color = AuroraEmerald.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, AuroraEmerald.copy(alpha = 0.35f)),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = hardwareScanFeedback!!,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = AuroraEmerald,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

                    // STEP 1 -> CARD 2: Smart Mode Picker + Clean Adaptive Pack Hierarchy
                    if (step == 1) {
                        item {
                CredBracketCard(
                    bracketColor = ObsidianPrimary,
                    elevation = 7.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "02 • SMART PACKAGING MODE",
                            style = CredOverlineStyle,
                            color = ChampagneGold
                        )

                        // 3-Option Smart Mode Picker (hides unused fields automatically!)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ProductSetupMode.entries.forEach { mode ->
                                val selected = setupMode == mode
                                val tag = when (mode) {
                                    ProductSetupMode.SINGLE -> "mode_picker_single"
                                    ProductSetupMode.MULTI_PACK -> "mode_picker_multi"
                                    ProductSetupMode.WEIGHT -> "mode_picker_weight"
                                }
                                val accent = when (mode) {
                                    ProductSetupMode.SINGLE -> CobaltPrimary
                                    ProductSetupMode.MULTI_PACK -> ObsidianPrimary
                                    ProductSetupMode.WEIGHT -> AuroraEmerald
                                }
                                Surface(
                                    onClick = {
                                        setupMode = mode
                                        when (mode) {
                                            ProductSetupMode.SINGLE -> {
                                                isWeightBased = false
                                                unitLevels = 1
                                                if (u1Name == "g") u1Name = "Pc"
                                                extraPcs2 = ""
                                                extraPcs3 = ""
                                                extraPcs4 = ""
                                                showExtraLoosePieces = false
                                                lowStockAlertLevel = 1
                                                syncMrpsFromBase(mrp1)
                                            }
                                            ProductSetupMode.MULTI_PACK -> {
                                                isWeightBased = false
                                                if (unitLevels <= 1) unitLevels = 2
                                                if (u1Name == "g") {
                                                    u1Name = "Pc"
                                                    u2Name = "Pkt"
                                                    u3Name = "Ctn"
                                                    u1Per2 = "24"
                                                    u2Per3 = "12"
                                                }
                                                syncMrpsFromBase(mrp1)
                                            }
                                            ProductSetupMode.WEIGHT -> {
                                                isWeightBased = true
                                                unitLevels = 4
                                                u1Name = "g"
                                                u2Name = "100g"
                                                u3Name = "Kg"
                                                u4Name = "Bag"
                                                u1Per2 = "100"
                                                u2Per3 = "10"
                                                if ((u3Per4.toLongOrNull() ?: 0L) <= 1L) u3Per4 = "25"
                                                extraPcs2 = ""
                                                extraPcs3 = ""
                                                extraPcs4 = ""
                                                showExtraLoosePieces = false
                                                lowStockAlertLevel = 3
                                                syncCpFromBulk(bulkCpInput)
                                                syncSpFromBulk(bulkSpInput)
                                            }
                                        }
                                    },
                                    color = if (selected) accent else SurfaceMuted,
                                    border = BorderStroke(1.dp, if (selected) accent else BorderHairline),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).testTag(tag)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = mode.title,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (selected) Color.White else InkPrimary,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = mode.subtitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) Color.White.copy(alpha = 0.85f) else InkSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        // MODE 1: SINGLE ITEM (Clean minimal 1-unit setup)
                        if (setupMode == ProductSetupMode.SINGLE) {
                            OutlinedTextField(
                                value = u1Name,
                                onValueChange = { u1Name = it },
                                label = { Text("Unit Name (e.g. Pc, Bottle, Box)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("unit1_name_input")
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(listOf("Pc", "Pkt", "Bottle", "Box", "Tin", "Jar")) { quickUnit ->
                                    FilterChip(
                                        selected = u1Name.equals(quickUnit, ignoreCase = true),
                                        onClick = { u1Name = quickUnit },
                                        label = { Text(quickUnit, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ObsidianPrimary,
                                            selectedLabelColor = GoldBrightOnDark,
                                            containerColor = SurfaceMuted,
                                            labelColor = InkPrimary
                                        )
                                    )
                                }
                            }
                        }

                        // MODE 2: MULTI-PACK (Streamlined single-bar Presets + 2–4 levels + Level-1 +Extra)
                        if (setupMode == ProductSetupMode.MULTI_PACK) {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                items(unitTemplates, key = { it.id.ifBlank { it.name } }) { tmpl ->
                                    Surface(
                                        onClick = {
                                            val lvls = tmpl.normalizedLevels.coerceIn(2, 4)
                                            unitLevels = lvls
                                            u1Name = tmpl.unit1Name
                                            u2Name = tmpl.unit2Name
                                            u3Name = tmpl.unit3Name
                                            u4Name = tmpl.unit4Name
                                            u1Per2 = tmpl.unit1PerUnit2.toString()
                                            u2Per3 = tmpl.unit2PerUnit3.toString()
                                            u3Per4 = tmpl.unit3PerUnit4.toString()
                                            lowStockAlertLevel = tmpl.defaultAlertLevel.coerceIn(1, lvls)
                                            syncMrpsFromBase(mrp1)
                                        },
                                        color = SurfaceMuted,
                                        border = BorderStroke(1.dp, CobaltPrimary.copy(alpha = 0.35f)),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                            Text(
                                                text = tmpl.name,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = InkPrimary,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = tmpl.summaryHierarchy(),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = CobaltPrimary,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                                if (onSaveAsUnitTemplate != null) {
                                    item {
                                        Surface(
                                            onClick = {
                                                presetNameInput = name.ifBlank { "${safeU1}-${safeU2} Preset" }
                                                showSavePresetDialog = true
                                            },
                                            color = CobaltContainer,
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(Icons.Default.BookmarkAdd, contentDescription = null, tint = CobaltOnContainer, modifier = Modifier.size(14.dp))
                                                Text("+ Save Preset", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = CobaltOnContainer, maxLines = 1)
                                            }
                                        }
                                    }
                                }
                                if (onOpenUnitManagement != null) {
                                    item {
                                        Surface(
                                            onClick = {
                                                persistDraftNow()
                                                onOpenUnitManagement()
                                            },
                                            color = FintechIndigo,
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.testTag("manage_units_shortcut")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(Icons.Default.Layers, contentDescription = null, tint = GoldBrightOnDark, modifier = Modifier.size(14.dp))
                                                Text("Manage", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = GoldBrightOnDark, maxLines = 1)
                                            }
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                (2..4).forEach { lvl ->
                                    FilterChip(
                                        selected = unitLevels == lvl,
                                        onClick = {
                                            unitLevels = lvl
                                            syncMrpsFromBase(mrp1)
                                        },
                                        label = {
                                            Text(
                                                text = "$lvl Levels",
                                                fontWeight = FontWeight.ExtraBold,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ObsidianPrimary,
                                            selectedLabelColor = GoldBrightOnDark,
                                            containerColor = SurfaceMuted,
                                            labelColor = InkPrimary
                                        ),
                                        modifier = Modifier.weight(1f).testTag("unit_levels_$lvl")
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = u1Name,
                                onValueChange = { u1Name = it },
                                label = { Text("Level 1 (Base Unit) e.g. Pkt, Pc") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("unit1_name_input")
                            )

                            if (unitLevels >= 2) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = u2Name,
                                        onValueChange = { u2Name = it },
                                        label = { Text("Level 2 Name", maxLines = 1, softWrap = false) },
                                        placeholder = { Text("Dozen / Pkt / Sack") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1.15f).testTag("unit2_name_input")
                                    )
                                    OutlinedTextField(
                                        value = u1Per2,
                                        onValueChange = { u1Per2 = it.filter(Char::isDigit) },
                                        label = { Text("× $safeU1", maxLines = 1, softWrap = false) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f).testTag("unit1_per_2_input")
                                    )
                                }
                            }

                            if (unitLevels >= 3) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = u3Name,
                                        onValueChange = { u3Name = it },
                                        label = { Text("Level 3 Name", maxLines = 1, softWrap = false) },
                                        placeholder = { Text("Ctn / Box / Lot") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1.15f)
                                    )
                                    OutlinedTextField(
                                        value = u2Per3,
                                        onValueChange = { u2Per3 = it.filter(Char::isDigit) },
                                        label = { Text("× $safeU2", maxLines = 1, softWrap = false) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Text(
                                    text = "= $pcsInL3 $safeU1 / 1 $safeU3",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (e3 > 0L) AuroraPurple else InkSecondary,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (unitLevels >= 4) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = u4Name,
                                        onValueChange = { u4Name = it },
                                        label = { Text("Level 4 Name", maxLines = 1, softWrap = false) },
                                        placeholder = { Text("Case / Master") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1.15f)
                                    )
                                    OutlinedTextField(
                                        value = u3Per4,
                                        onValueChange = { u3Per4 = it.filter(Char::isDigit) },
                                        label = { Text("× $safeU3", maxLines = 1, softWrap = false) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Text(
                                    text = "= $pcsInL4 $safeU1 / 1 $safeU4",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (e4 > 0L) AuroraPurple else InkSecondary,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            // Spacious Dedicated Bonus / Extra Loose Pieces Section (always labelled in Level 1 unit!)
                            Surface(
                                color = if (showExtraLoosePieces) FintechIndigoTint else SurfaceMuted,
                                border = BorderStroke(
                                    1.dp,
                                    if (showExtraLoosePieces) FintechIndigo.copy(alpha = 0.35f) else BorderHairline
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Extra $safeU1 (+Bonus Pieces)",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = InkPrimary
                                            )
                                            Text(
                                                text = "Adds extra $safeU1 inside each pack (e.g. +9 $safeU1 in 1 $bulkUnitName)",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = InkSecondary
                                            )
                                        }
                                        Switch(
                                            checked = showExtraLoosePieces,
                                            onCheckedChange = { enabled ->
                                                showExtraLoosePieces = enabled
                                                if (!enabled) {
                                                    extraPcs2 = ""
                                                    extraPcs3 = ""
                                                    extraPcs4 = ""
                                                }
                                            },
                                            colors = SwitchDefaults.colors(checkedTrackColor = FintechIndigo)
                                        )
                                    }

                                    AnimatedVisibility(visible = showExtraLoosePieces) {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                if (unitLevels >= 2) {
                                                    OutlinedTextField(
                                                        value = extraPcs2,
                                                        onValueChange = { extraPcs2 = it.filter(Char::isDigit).take(4) },
                                                        label = { Text("+Extra $safeU1 ($safeU2)", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                                                        placeholder = { Text("0") },
                                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                        singleLine = true,
                                                        modifier = Modifier.weight(1f).testTag("extra_pcs2_input")
                                                    )
                                                }
                                                if (unitLevels >= 3) {
                                                    OutlinedTextField(
                                                        value = extraPcs3,
                                                        onValueChange = { extraPcs3 = it.filter(Char::isDigit).take(4) },
                                                        label = { Text("+Extra $safeU1 ($safeU3)", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                                                        placeholder = { Text("0") },
                                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                        singleLine = true,
                                                        modifier = Modifier.weight(1f).testTag("extra_pcs3_input")
                                                    )
                                                }
                                                if (unitLevels >= 4) {
                                                    OutlinedTextField(
                                                        value = extraPcs4,
                                                        onValueChange = { extraPcs4 = it.filter(Char::isDigit).take(4) },
                                                        label = { Text("+Extra $safeU1 ($safeU4)", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                                                        placeholder = { Text("0") },
                                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                        singleLine = true,
                                                        modifier = Modifier.weight(1f).testTag("extra_pcs4_input")
                                                    )
                                                }
                                            }
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "1 $bulkUnitName = $bulkPiecesFactor $safeU1 (exact integer)",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = FintechIndigoInk,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                TextButton(
                                                    onClick = {
                                                        unitLevels = 3
                                                        u1Name = "Pkt"
                                                        u2Name = "Sack"
                                                        u3Name = "Ctn"
                                                        u1Per2 = "50"
                                                        u2Per3 = "2"
                                                        extraPcs2 = ""
                                                        extraPcs3 = "1"
                                                    },
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                                ) {
                                                    Text("2+1 Sample", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // MODE 3: WEIGHT ITEM (Clean Bag Weight + Kirana 100g / Spice 1g only)
                        if (setupMode == ProductSetupMode.WEIGHT) {
                            Surface(
                                color = AuroraEmerald.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, AuroraEmerald.copy(alpha = 0.45f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("weight_mode_toggle")
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Scale,
                                            contentDescription = null,
                                            tint = AuroraEmerald,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Column {
                                            Text(
                                                text = "Weight Scale: 1 Bag (${n34} Kg) → Kg → 100g → g",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = InkPrimary
                                            )
                                            Text(
                                                text = "Enter 1 Kg MRP and Bag/Kg rate — rest auto-calculates",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = InkSecondary
                                            )
                                        }
                                    }

                                    Text(
                                        text = "SELECT OR ENTER BAG WEIGHT (KG PER 1 BAG)",
                                        style = CredOverlineStyle,
                                        color = AuroraEmerald
                                    )
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        items(listOf(1L, 3L, 5L, 10L, 20L, 25L, 30L, 50L)) { kg ->
                                            val active = (u3Per4.toLongOrNull() ?: 0L) == kg
                                            FilterChip(
                                                selected = active,
                                                onClick = {
                                                    u3Per4 = kg.toString()
                                                    syncCpFromBulk(bulkCpInput)
                                                    syncSpFromBulk(bulkSpInput)
                                                    if (kgMrpInput.isNotBlank()) {
                                                        syncMrpsFromKg(kgMrpInput)
                                                    }
                                                },
                                                label = { Text("$kg Kg", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = ObsidianPrimary,
                                                    selectedLabelColor = GoldBrightOnDark,
                                                    containerColor = SurfacePure,
                                                    labelColor = InkPrimary
                                                ),
                                                modifier = Modifier.testTag("weight_bag_${kg}kg")
                                            )
                                        }
                                    }
                                    OutlinedTextField(
                                        value = u3Per4,
                                        onValueChange = { raw ->
                                            val digits = raw.filter(Char::isDigit).take(4)
                                            u3Per4 = digits
                                            if ((digits.toLongOrNull() ?: 0L) > 0L) {
                                                syncCpFromBulk(bulkCpInput)
                                                syncSpFromBulk(bulkSpInput)
                                                if (kgMrpInput.isNotBlank()) {
                                                    syncMrpsFromKg(kgMrpInput)
                                                }
                                            }
                                        },
                                        label = { Text("Custom Bag Weight (Kg per Bag)", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().testTag("weight_custom_bag_input")
                                    )

                                    Text(
                                        text = "MINIMUM RETAIL WEIGHT (KIRANA VS SPICE)",
                                        style = CredOverlineStyle,
                                        color = AuroraEmerald
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        FilterChip(
                                            selected = weightMinGrams >= 100,
                                            onClick = { weightMinGrams = 100 },
                                            label = {
                                                Text(
                                                    "Kirana (100g min)",
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = AuroraEmerald,
                                                selectedLabelColor = NeoOnAccent,
                                                containerColor = SurfacePure,
                                                labelColor = InkPrimary
                                            ),
                                            modifier = Modifier.weight(1f).testTag("weight_mode_kirana_100g")
                                        )
                                        FilterChip(
                                            selected = weightMinGrams <= 1,
                                            onClick = { weightMinGrams = 1 },
                                            label = {
                                                Text(
                                                    "Spice (1g min)",
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = AuroraPurple,
                                                selectedLabelColor = NeoOnAccent,
                                                containerColor = SurfacePure,
                                                labelColor = InkPrimary
                                            ),
                                            modifier = Modifier.weight(1f).testTag("weight_mode_spice_1g")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

                    // STEP 2 -> CARD 3: Base/Kg MRP -> Bulk/Unit CP & SP -> Per-Level Breakdown -> Opening Stock & Collapsible Alerts
                    if (step == 2) {
                        item {
                CredElevatedCard(elevation = 6.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "03 • PRICING & OPENING STOCK",
                            style = CredOverlineStyle,
                            color = ChampagneGold
                        )

                        // A. Step 1: 1 Kg MRP (Weight Mode) OR Base Unit MRP
                        Surface(
                            color = CobaltContainer.copy(alpha = 0.4f),
                            border = BorderStroke(1.dp, CobaltPrimary.copy(alpha = 0.25f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (isWeightBased) {
                                    Text(
                                        text = "STEP 1 • 1 KG MRP (NO 1G MATH NEEDED)",
                                        style = CredOverlineStyle,
                                        color = AuroraEmerald
                                    )
                                    OutlinedTextField(
                                        value = kgMrpInput,
                                        onValueChange = { raw ->
                                            val cleaned = filterDecimal(raw)
                                            kgMrpInput = cleaned
                                            syncMrpsFromKg(cleaned)
                                        },
                                        label = { Text("MRP per 1 Kg (₹)", maxLines = 1, softWrap = false) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().testTag("weight_kg_mrp_input")
                                    )
                                    val kgM = kgMrpInput.toDoubleOrNull() ?: 0.0
                                    if (kgM > 0.0) {
                                        Text(
                                            text = "Auto: 1 Bag (${n34} Kg) MRP = ₹${(kgM * n34).fmt()} • 100g = ₹${(kgM / 10.0).fmt()}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = CobaltPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                } else {
                                    Text(
                                        text = "STEP 1 • BASE UNIT MRP (1 $safeU1)",
                                        style = CredOverlineStyle,
                                        color = CobaltOnContainer
                                    )
                                    OutlinedTextField(
                                        value = mrp1,
                                        onValueChange = { raw ->
                                            val cleaned = filterDecimal(raw)
                                            mrp1 = cleaned
                                            syncMrpsFromBase(cleaned)
                                        },
                                        label = { Text("MRP per 1 $safeU1 (₹)", maxLines = 1, softWrap = false) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().testTag("base_mrp_input")
                                    )
                                    val baseM = mrp1.toDoubleOrNull() ?: 0.0
                                    if (baseM > 0.0 && unitLevels > 1) {
                                        val mrpSummary = (2..unitLevels).joinToString("  •  ") { lvl ->
                                            val uName = when (lvl) {
                                                2 -> safeU2
                                                3 -> safeU3
                                                else -> safeU4
                                            }
                                            "1 $uName MRP = ₹${(baseM * piecesForLevel(lvl)).fmt()}"
                                        }
                                        Text(
                                            text = mrpSummary,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = CobaltPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        // B. Step 2: Cost & Selling Rate (Full-width Per Bag / Per Kg toggle strip in Weight Mode!)
                        CredObsidianCard(elevation = 4.dp, modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (isWeightBased) {
                                    Text(
                                        text = if (rateEntryPerKg) "STEP 2 • RATE PER 1 KG" else "STEP 2 • RATE PER 1 BAG (${n34} KG)",
                                        style = CredOverlineStyle,
                                        color = GoldBrightOnDark
                                    )
                                    // Own dedicated full-width segmented strip -> zero vertical P e r K g wrapping!
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        FilterChip(
                                            selected = !rateEntryPerKg,
                                            onClick = { rateEntryPerKg = false },
                                            label = {
                                                Text(
                                                    "Enter Per Bag (${n34}Kg)",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = GoldBrightOnDark,
                                                selectedLabelColor = ObsidianPrimary,
                                                containerColor = ObsidianElevated,
                                                labelColor = ObsidianOnPrimary
                                            ),
                                            modifier = Modifier.weight(1f)
                                        )
                                        FilterChip(
                                            selected = rateEntryPerKg,
                                            onClick = { rateEntryPerKg = true },
                                            label = {
                                                Text(
                                                    "Enter Per 1 Kg",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = AuroraEmerald,
                                                selectedLabelColor = NeoOnAccent,
                                                containerColor = ObsidianElevated,
                                                labelColor = ObsidianOnPrimary
                                            ),
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    val displayedCp = if (rateEntryPerKg) cp3 else bulkCpInput
                                    val displayedSp = if (rateEntryPerKg) sp3 else bulkSpInput
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = displayedCp,
                                            onValueChange = { raw ->
                                                val cleaned = filterDecimal(raw)
                                                if (rateEntryPerKg) {
                                                    val perKg = cleaned.toDoubleOrNull()
                                                    val bagStr = if (perKg != null && perKg > 0.0) (perKg * n34).fmt() else ""
                                                    bulkCpInput = bagStr
                                                    syncCpFromBulk(bagStr)
                                                    cp3 = cleaned
                                                } else {
                                                    bulkCpInput = cleaned
                                                    syncCpFromBulk(cleaned)
                                                }
                                            },
                                            label = { Text(if (rateEntryPerKg) "Cost / Kg (₹)" else "Cost / Bag (₹)", maxLines = 1, softWrap = false) },
                                            colors = credDarkTextFieldColors(),
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            singleLine = true,
                                            modifier = Modifier.weight(1f).testTag("bulk_cp_input")
                                        )
                                        OutlinedTextField(
                                            value = displayedSp,
                                            onValueChange = { raw ->
                                                val cleaned = filterDecimal(raw)
                                                if (rateEntryPerKg) {
                                                    val perKg = cleaned.toDoubleOrNull()
                                                    val bagStr = if (perKg != null && perKg > 0.0) (perKg * n34).fmt() else ""
                                                    bulkSpInput = bagStr
                                                    syncSpFromBulk(bagStr)
                                                    sp3 = cleaned
                                                } else {
                                                    bulkSpInput = cleaned
                                                    syncSpFromBulk(cleaned)
                                                }
                                            },
                                            label = { Text(if (rateEntryPerKg) "Sell / Kg (₹)" else "Sell / Bag (₹)", maxLines = 1, softWrap = false) },
                                            colors = credDarkTextFieldColors(),
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            singleLine = true,
                                            modifier = Modifier.weight(1f).testTag("bulk_sp_input")
                                        )
                                    }
                                    val bagCp = bulkCpInput.toDoubleOrNull() ?: 0.0
                                    val bagSp = bulkSpInput.toDoubleOrNull() ?: 0.0
                                    if (bagCp > 0.0 || bagSp > 0.0) {
                                        Text(
                                            text = "1 Kg: CP ₹${(bagCp / n34).fmt()} • SP ₹${(bagSp / n34).fmt()}  |  100g SP ₹${(bagSp / (n34 * 10.0)).fmt()}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ObsidianOnPrimary.copy(alpha = 0.85f)
                                        )
                                    }
                                } else {
                                    val activeSourceLvl = rateSourceLevel.coerceIn(1, unitLevels)
                                    val activeSourceUnit = when (activeSourceLvl) {
                                        1 -> safeU1
                                        2 -> safeU2
                                        3 -> safeU3
                                        else -> safeU4
                                    }
                                    Text(
                                        text = if (unitLevels <= 1) {
                                            "STEP 2 • COST & SELLING PRICE (1 $safeU1)"
                                        } else {
                                            "STEP 2 • RATE SOURCE TIER ($activeSourceUnit = ${piecesForLevel(activeSourceLvl)} $safeU1)"
                                        },
                                        style = CredOverlineStyle,
                                        color = GoldBrightOnDark
                                    )
                                    if (unitLevels > 1) {
                                        val tierChoices = buildList {
                                            add(1 to "Base ($safeU1)")
                                            if (unitLevels >= 3) add(2 to "Mid ($safeU2)")
                                            add(unitLevels to "Bulk ($bulkUnitName)")
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            tierChoices.forEach { (lvl, label) ->
                                                FilterChip(
                                                    selected = activeSourceLvl == lvl,
                                                    onClick = {
                                                        rateSourceLevel = lvl
                                                        tierCpInput = levelCpValue(lvl)
                                                        tierSpInput = levelSpValue(lvl)
                                                    },
                                                    label = {
                                                        Text(
                                                            text = label,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    },
                                                    colors = FilterChipDefaults.filterChipColors(
                                                        selectedContainerColor = GoldBrightOnDark,
                                                        selectedLabelColor = ObsidianPrimary,
                                                        containerColor = ObsidianElevated,
                                                        labelColor = ObsidianOnPrimary
                                                    ),
                                                    modifier = Modifier.weight(1f).testTag("rate_tier_chip_$lvl")
                                                )
                                            }
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = tierCpInput,
                                            onValueChange = { raw ->
                                                val cleaned = filterDecimal(raw)
                                                tierCpInput = cleaned
                                                syncCpFromTier(cleaned, activeSourceLvl)
                                            },
                                            label = { Text("Cost ($activeSourceUnit)", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                                            colors = credDarkTextFieldColors(),
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            singleLine = true,
                                            modifier = Modifier.weight(1f).testTag("bulk_cp_input")
                                        )
                                        OutlinedTextField(
                                            value = tierSpInput,
                                            onValueChange = { raw ->
                                                val cleaned = filterDecimal(raw)
                                                tierSpInput = cleaned
                                                syncSpFromTier(cleaned, activeSourceLvl)
                                            },
                                            label = { Text("Sell ($activeSourceUnit)", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                                            colors = credDarkTextFieldColors(),
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            singleLine = true,
                                            modifier = Modifier.weight(1f).testTag("bulk_sp_input")
                                        )
                                    }
                                    val bCp = bulkCpInput.toDoubleOrNull() ?: 0.0
                                    val bSp = bulkSpInput.toDoubleOrNull() ?: 0.0
                                    if (unitLevels > 1 && (bCp > 0.0 || bSp > 0.0)) {
                                        val pcCp = if (bCp > 0) "CP ₹${(bCp / bulkPiecesFactor).fmt()}/$safeU1" else ""
                                        val pcSp = if (bSp > 0) "SP ₹${(bSp / bulkPiecesFactor).fmt()}/$safeU1" else ""
                                        Text(
                                            text = "Auto Breakdown: ${listOf(pcCp, pcSp).filter { it.isNotBlank() }.joinToString("  •  ")}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ObsidianOnPrimary.copy(alpha = 0.85f)
                                        )
                                    }
                                }
                            }
                        }

                        // Live Weight Rate Card (1 Kg, 500g, 250g, 100g) derived from Bulk Bag CP/SP
                        if (isWeightBased) {
                            val bCpVal = bulkCpInput.toDoubleOrNull() ?: 0.0
                            val bSpVal = bulkSpInput.toDoubleOrNull() ?: 0.0
                            val bagKg = (u3Per4.toDoubleOrNull() ?: 1.0).coerceAtLeast(1.0)
                            if (bCpVal > 0.0 || bSpVal > 0.0) {
                                val cpPerKg = bCpVal / bagKg
                                val spPerKg = bSpVal / bagKg
                                Surface(
                                    color = AuroraEmerald.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, AuroraEmerald.copy(alpha = 0.35f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("weight_rate_breakdown_card")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "AUTO WEIGHT RATES (FROM ${bagKg.toInt()} KG BAG)",
                                            style = CredOverlineStyle,
                                            color = AuroraEmerald
                                        )
                                        val weightRows = listOf(
                                            "1 Kg" to 1.0,
                                            "500 g" to 0.5,
                                            "250 g" to 0.25,
                                            "100 g" to 0.1
                                        )
                                        weightRows.forEach { (wLabel, factorKg) ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = wLabel,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = InkPrimary
                                                )
                                                Text(
                                                    text = "CP ${formatInr(cpPerKg * factorKg)}  •  SP ${formatInr(spPerKg * factorKg)}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = AuroraEmerald
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // C. Fine-tune per-level overrides (hidden for Single Item since Step 1 & Step 2 already cover L1!)
                        if (setupMode != ProductSetupMode.SINGLE) {
                            Text(
                                text = "PER-LEVEL RATES (AUTO-CALCULATED, EDITABLE)",
                                style = CredOverlineStyle,
                                color = InkSecondary
                            )
                            val hideRawGramLevel = isWeightBased && weightMinGrams >= 100
                            for (lvl in unitLevels downTo 1) {
                                if (hideRawGramLevel && lvl == 1) continue
                                when (lvl) {
                                    4 -> LevelPriceBlock(
                                        levelLabel = "Level 4: $safeU4 ($n34 $safeU3)",
                                        mrp = mrp4, onMrpChange = { mrp4 = it },
                                        cp = cp4, onCpChange = { cp4 = it; bulkCpInput = it; if (rateSourceLevel == 4) tierCpInput = it },
                                        sp = sp4, onSpChange = { sp4 = it; bulkSpInput = it; if (rateSourceLevel == 4) tierSpInput = it },
                                        strings = strings
                                    )
                                    3 -> LevelPriceBlock(
                                        levelLabel = "Level 3: $safeU3 ($n23 $safeU2)",
                                        mrp = mrp3, onMrpChange = { mrp3 = it; if (isWeightBased) kgMrpInput = it },
                                        cp = cp3, onCpChange = { cp3 = it; if (unitLevels == 3) bulkCpInput = it; if (rateSourceLevel == 3) tierCpInput = it },
                                        sp = sp3, onSpChange = { sp3 = it; if (unitLevels == 3) bulkSpInput = it; if (rateSourceLevel == 3) tierSpInput = it },
                                        strings = strings
                                    )
                                    2 -> LevelPriceBlock(
                                        levelLabel = "Level 2: $safeU2 ($pcsInL2 $safeU1)",
                                        mrp = mrp2, onMrpChange = { mrp2 = it },
                                        cp = cp2, onCpChange = { cp2 = it; if (unitLevels == 2) bulkCpInput = it; if (rateSourceLevel == 2) tierCpInput = it },
                                        sp = sp2, onSpChange = { sp2 = it; if (unitLevels == 2) bulkSpInput = it; if (rateSourceLevel == 2) tierSpInput = it },
                                        strings = strings
                                    )
                                    1 -> LevelPriceBlock(
                                        levelLabel = "Level 1: $safeU1 (Base)",
                                        mrp = mrp1, onMrpChange = { mrp1 = it },
                                        cp = cp1, onCpChange = { cp1 = it; if (unitLevels == 1) bulkCpInput = it; if (rateSourceLevel == 1) tierCpInput = it },
                                        sp = sp1, onSpChange = { sp1 = it; if (unitLevels == 1) bulkSpInput = it; if (rateSourceLevel == 1) tierSpInput = it },
                                        strings = strings
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = BorderHairline)

                        // D. Opening Stock (Bulk first) — Locked to 0 during Purchase Flow to prevent double-stock!
                        if (effectiveLockZeroStock) {
                            Surface(
                                color = FintechIndigoTint,
                                border = BorderStroke(1.dp, FintechIndigo.copy(alpha = 0.35f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("purchase_zero_stock_banner")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CredCircleBadge(
                                        icon = Icons.Default.Inventory2,
                                        tint = FintechIndigo,
                                        containerColor = SurfacePure,
                                        size = 34.dp
                                    )
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "OPENING STOCK LOCKED TO 0 (PURCHASE FLOW)",
                                            style = CredOverlineStyle,
                                            color = FintechIndigoInk
                                        )
                                        Text(
                                            text = "Stock quantity will be added automatically when you save your Purchase Bill — no duplicate stock entry.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = InkPrimary
                                        )
                                    }
                                }
                            }
                        } else {
                            val showSimpleWeightOpening = isWeightBased
                            Text(
                                text = when {
                                    showSimpleWeightOpening -> "${strings.openingStockTitle.uppercase()} (BAGS & LOOSE KG)"
                                    unitLevels <= 1 -> "${strings.openingStockTitle.uppercase()} ($safeU1)"
                                    else -> "${strings.openingStockTitle.uppercase()} ($bulkUnitName -> $safeU1)"
                                },
                                style = CredOverlineStyle,
                                color = CoralSecondary
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (unitLevels >= 4) {
                                    OutlinedTextField(
                                        value = stockQty4,
                                        onValueChange = { stockQty4 = it.filter(Char::isDigit) },
                                        label = { Text(safeU4, maxLines = 1, softWrap = false) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (unitLevels >= 3) {
                                    OutlinedTextField(
                                        value = stockQty3,
                                        onValueChange = { stockQty3 = it.filter(Char::isDigit) },
                                        label = { Text(safeU3, maxLines = 1, softWrap = false) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (!showSimpleWeightOpening && unitLevels >= 2) {
                                    OutlinedTextField(
                                        value = stockQty2,
                                        onValueChange = { stockQty2 = it.filter(Char::isDigit) },
                                        label = { Text(safeU2, maxLines = 1, softWrap = false) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (!showSimpleWeightOpening) {
                                    OutlinedTextField(
                                        value = stockQty1,
                                        onValueChange = { stockQty1 = it.filter(Char::isDigit) },
                                        label = { Text(safeU1, maxLines = 1, softWrap = false) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            val previewProduct = buildCandidate()
                            Surface(
                                color = SkyPositiveBg,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        CredCircleBadge(
                                            icon = Icons.Default.Inventory2,
                                            tint = SkyPositive,
                                            containerColor = SurfacePure,
                                            size = 32.dp
                                        )
                                        Text(
                                            text = if (isWeightBased) {
                                                "Total: ${previewProduct.formattedNaturalWeight()}"
                                            } else {
                                                "Total: $totalOpeningPieces $safeU1"
                                            },
                                            style = MaterialTheme.typography.labelLarge,
                                            color = InkPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = formatInr(previewProduct.stockValuation()),
                                        style = CredMonoMediumStyle,
                                        color = SkyPositive
                                    )
                                }
                            }
                        }

                        // Collapsible Alert & Threshold Section
                        Surface(
                            onClick = { showAlertSettings = !showAlertSettings },
                            color = SurfaceMuted,
                            border = BorderStroke(1.dp, BorderHairline),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            Icons.Default.NotificationsNone,
                                            contentDescription = null,
                                            tint = CobaltPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Column {
                                            Text(
                                                text = "Low Stock Alert Settings",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = InkPrimary
                                            )
                                            Text(
                                                text = "Alert when <= ${lowStockBulk.ifBlank { "0" }} $lowStockUnitName",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = InkSecondary
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = if (showAlertSettings) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = if (showAlertSettings) "Collapse" else "Expand",
                                        tint = InkSecondary
                                    )
                                }

                                AnimatedVisibility(visible = showAlertSettings) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (unitLevels > 1) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                (1..unitLevels).forEach { lvl ->
                                                    val lvlUnitName = when (lvl) {
                                                        1 -> safeU1
                                                        2 -> safeU2
                                                        3 -> safeU3
                                                        else -> safeU4
                                                    }
                                                    FilterChip(
                                                        selected = effectiveLowLevel == lvl,
                                                        onClick = {
                                                            lowStockManuallyEdited = true
                                                            lowStockAlertLevel = lvl
                                                        },
                                                        label = {
                                                            Text(
                                                                text = "L$lvl ($lvlUnitName)",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                fontWeight = FontWeight.Bold,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                        },
                                                        colors = FilterChipDefaults.filterChipColors(
                                                            selectedContainerColor = ObsidianPrimary,
                                                            selectedLabelColor = GoldBrightOnDark,
                                                            containerColor = SurfacePure,
                                                            labelColor = InkPrimary
                                                        ),
                                                        modifier = Modifier.weight(1f).testTag("low_stock_level_$lvl")
                                                    )
                                                }
                                            }
                                        }

                                        OutlinedTextField(
                                            value = lowStockBulk,
                                            onValueChange = {
                                                lowStockManuallyEdited = true
                                                lowStockBulk = it.filter(Char::isDigit)
                                            },
                                            label = { Text("${strings.lowStockAlertLabel} (in $lowStockUnitName)") },
                                            supportingText = {
                                                Text("Triggers Low Stock badge when <= ${lowStockBulk.ifBlank { "0" }} $lowStockUnitName ($lowStockThresholdPieces $safeU1)")
                                            },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth().testTag("low_stock_bulk_input")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

            // Persistent Bottom Wizard Bar
            HorizontalDivider(color = palette.border)
            Surface(
                color = palette.card,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (currentStep > 0) {
                        OutlinedButton(
                            onClick = { currentStep = (currentStep - 1).coerceAtLeast(0) },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, palette.border),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("product_wizard_back_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Back", fontWeight = FontWeight.Bold)
                        }
                    }
                    if (currentStep < 2) {
                        val canAdvanceStep0 = currentStep != 0 || (name.isNotBlank() && !duplicateConflictBlocked && conflictingProduct == null)
                        Button(
                            onClick = { currentStep = (currentStep + 1).coerceAtMost(2) },
                            enabled = canAdvanceStep0,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.accentPurple,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1.4f)
                                .height(52.dp)
                                .testTag("product_wizard_next_btn")
                        ) {
                            Text(
                                text = if (currentStep == 0) "Next: Packaging" else "Next: Rates & Stock",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    } else {
                        Button(
                            onClick = { showSaveConfirmDialog = true },
                            enabled = canSave,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.accentPurple,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1.5f)
                                .height(52.dp)
                                .testTag("save_product_button")
                        ) {
                            if (isSaving) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.4.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text("Saving...", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            } else {
                                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White)
                                Spacer(Modifier.width(8.dp))
                                Text(strings.saveProduct, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LevelPriceBlock(
    levelLabel: String,
    mrp: String,
    onMrpChange: (String) -> Unit,
    cp: String,
    onCpChange: (String) -> Unit,
    sp: String,
    onSpChange: (String) -> Unit,
    strings: Strings
) {
    Surface(
        color = SurfaceMuted,
        border = BorderStroke(1.dp, BorderHairline),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = levelLabel,
                style = MaterialTheme.typography.labelLarge,
                color = InkPrimary,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = mrp,
                    onValueChange = { onMrpChange(filterDecimal(it)) },
                    label = { Text("MRP ₹", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = cp,
                    onValueChange = { onCpChange(filterDecimal(it)) },
                    label = { Text("Cost ₹", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = sp,
                    onValueChange = { onSpChange(filterDecimal(it)) },
                    label = { Text("Sell ₹", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

private fun filterDecimal(raw: String): String {
    val cleaned = raw.filter { it.isDigit() || it == '.' }
    val firstDot = cleaned.indexOf('.')
    return if (firstDot >= 0) {
        cleaned.substring(0, firstDot + 1) + cleaned.substring(firstDot + 1).replace(".", "")
    } else cleaned
}

private fun matchCategoryFromRanges(code: Long, ranges: List<String>): String? {
    for (entry in ranges) {
        val parts = entry.split(":", limit = 2)
        if (parts.size != 2) continue
        val bounds = parts[0].trim().split("-")
        if (bounds.size == 2) {
            val min = bounds[0].trim().toLongOrNull() ?: continue
            val max = bounds[1].trim().toLongOrNull() ?: continue
            if (code in min..max) return parts[1].trim()
        }
    }
    return null
}

@Composable
private fun PremiumStockSaveDialog(
    product: Product,
    isEditing: Boolean,
    bulkUnitName: String,
    effectiveLockZeroStock: Boolean,
    confirmLabel: String,
    dismissLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalIbmsPalette.current
    val highestLvl = product.highestLevel()
    val bulkCp = product.effectiveCpForLevel(highestLvl)
    val bulkSp = product.effectiveSpForLevel(highestLvl)
    val baseCp = product.effectiveCpForLevel(UnitLevel.LEVEL_1)
    val baseSp = product.effectiveSpForLevel(UnitLevel.LEVEL_1)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = palette.card,
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(1.2.dp, palette.border),
            shadowElevation = 24.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .testTag("premium_stock_save_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(AuroraPurple, AuroraBlue))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isEditing) "CONFIRM INVENTORY UPDATE" else "CONFIRM NEW STOCK ITEM",
                            style = CredOverlineStyle,
                            color = palette.accentPurple
                        )
                        Text(
                            text = buildString {
                                append(product.name)
                                if (product.itemCode > 0L) append(" • #${product.itemCode}")
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = palette.textPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Pack Hierarchy & Mode Badges
                Surface(
                    color = palette.cardMuted,
                    border = BorderStroke(1.dp, palette.border),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "CATEGORY • ${product.category.uppercase()}",
                                style = CredOverlineStyle,
                                color = palette.textSecondary
                            )
                            val modeTag = when {
                                product.isWeightProduct() -> "WEIGHT MODE"
                                product.hasExtraPackPieces() -> "+EXTRA PACK"
                                else -> "${product.normalizedLevels} LEVELS"
                            }
                            Surface(
                                color = if (product.isWeightProduct()) AuroraEmerald.copy(alpha = 0.16f)
                                else AuroraPurple.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = modeTag,
                                    style = CredOverlineStyle,
                                    color = if (product.isWeightProduct()) palette.accentEmerald else palette.accentPurple,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Text(
                            text = product.packHierarchyBadge(),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                    }
                }

                // 2-Column Rate Comparison
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = palette.accentPurple.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, palette.accentPurple.copy(alpha = 0.25f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("BULK (1 $bulkUnitName)", style = CredOverlineStyle, color = palette.accentPurple)
                            Text("CP ${formatInr(bulkCp)}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold, color = palette.textPrimary)
                            Text("SP ${formatInr(bulkSp)}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = palette.accentEmerald)
                        }
                    }
                    Surface(
                        color = palette.accentEmerald.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, palette.accentEmerald.copy(alpha = 0.25f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            val baseDisplayLabel = if (product.isWeightProduct()) "1 KG RATE" else "BASE (1 ${product.unit1Name})"
                            val dispCp = if (product.isWeightProduct()) product.effectiveCpForLevel(UnitLevel.LEVEL_3) else baseCp
                            val dispSp = if (product.isWeightProduct()) product.effectiveSpForLevel(UnitLevel.LEVEL_3) else baseSp
                            Text(baseDisplayLabel, style = CredOverlineStyle, color = palette.accentEmerald)
                            Text("CP ${formatInr(dispCp)}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold, color = palette.textPrimary)
                            Text("SP ${formatInr(dispSp)}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = palette.accentEmerald)
                        }
                    }
                }

                // Opening Stock Summary
                Surface(
                    color = if (effectiveLockZeroStock) FintechIndigoTint else SkyPositiveBg,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (effectiveLockZeroStock) "PURCHASE FLOW OPENING" else "OPENING STOCK",
                                style = CredOverlineStyle,
                                color = if (effectiveLockZeroStock) FintechIndigoInk else SkyPositive
                            )
                            Text(
                                text = if (effectiveLockZeroStock) "0 (Added cleanly via Purchase Bill)"
                                else product.formattedStockSummary(true),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.textPrimary
                            )
                        }
                        if (!effectiveLockZeroStock) {
                            Text(
                                text = formatInr(product.stockValuation()),
                                style = CredMonoMediumStyle,
                                fontWeight = FontWeight.Black,
                                color = SkyPositive
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Text(dismissLabel, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                    }
                    Button(
                        onClick = onConfirm,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AuroraPurple,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(50.dp)
                            .testTag("confirm_premium_save_product")
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(confirmLabel, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}
