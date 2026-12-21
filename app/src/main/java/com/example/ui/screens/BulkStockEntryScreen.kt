package com.example.ui.screens

import com.example.ui.util.tx
import com.example.ui.theme.NeoOnAccent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material3.AlertDialog
import com.example.ui.neo.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.example.ui.neo.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import com.example.data.model.BusinessProfile
import com.example.data.model.Product
import com.example.data.model.UnitTemplate
import com.example.ui.components.CredElevatedCard
import com.example.ui.components.SubScreenScaffold
import com.example.ui.localization.Strings
import com.example.ui.theme.AuroraBlue
import com.example.ui.theme.AuroraEmerald
import com.example.ui.theme.AuroraPurple
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CredMonoMediumStyle
import com.example.ui.theme.CredOverlineStyle
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.LossCrimson
import com.example.ui.theme.ObsidianOnPrimary
import com.example.ui.theme.ObsidianPrimary
import com.example.ui.util.formatInr

private data class BulkRowDraft(
    val uid: Int,
    val name: String = "",
    val bulkCp: String = "",
    val bulkSp: String = "",
    val baseMrp: String = "",
    val openingBulkQty: String = "1"
)

@Composable
fun BulkStockEntryScreen(
    strings: Strings,
    profile: BusinessProfile?,
    existingProducts: List<Product>,
    unitTemplates: List<UnitTemplate> = UnitTemplate.DEFAULT_TEMPLATES,
    isSaving: Boolean,
    improvizedMode: Boolean = false,
    onSaveBulk: (List<Product>) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalIbmsPalette.current
    val categoryRanges = remember(profile?.itemCodeRanges) {
        BusinessProfile.parseItemCodeRanges(profile?.itemCodeRanges.orEmpty())
    }
    var selectedCategory by remember {
        mutableStateOf(categoryRanges.firstOrNull()?.category ?: "General")
    }

    // Batch Unit Mode: Weight Mode (Bag->Kg->100g->g) OR selected UnitTemplate
    var useWeightMode by remember { mutableStateOf(false) }
    var weightBagKg by remember { mutableStateOf(25L) }
    var weightMinGrams by remember { mutableIntStateOf(100) }
    var selectedTemplate by remember(unitTemplates) {
        mutableStateOf(unitTemplates.firstOrNull() ?: UnitTemplate.DEFAULT_TEMPLATES.first())
    }

    var nextRowUid by remember { mutableIntStateOf(4) }
    val rows = remember {
        mutableStateListOf(
            BulkRowDraft(uid = 1),
            BulkRowDraft(uid = 2),
            BulkRowDraft(uid = 3)
        )
    }

    var showPasteDialog by remember { mutableStateOf(false) }
    var pasteInput by remember { mutableStateOf("") }

    // Next available sequential itemCode for the chosen category
    val startingItemCode = remember(selectedCategory, existingProducts, categoryRanges) {
        val used = existingProducts.map { it.itemCode }.filter { it > 0L }.toSet()
        val matchedRange = categoryRanges.firstOrNull { it.category.equals(selectedCategory, ignoreCase = true) }
        var candidate = matchedRange?.startCode ?: 1L
        while (used.contains(candidate)) candidate++
        candidate
    }

    val bulkUnitLabel = if (useWeightMode) "Bag (${weightBagKg}Kg)" else when (selectedTemplate.normalizedLevels) {
        1 -> selectedTemplate.unit1Name
        2 -> selectedTemplate.unit2Name
        3 -> selectedTemplate.unit3Name
        else -> selectedTemplate.unit4Name
    }

    val baseUnitLabel = if (useWeightMode) "g" else selectedTemplate.unit1Name

    fun buildProductsFromRows(): List<Product> {
        val usedCodes = existingProducts.map { it.itemCode }.filter { it > 0L }.toMutableSet()
        var nextCode = startingItemCode
        val result = mutableListOf<Product>()
        rows.forEach { row ->
            val trimmedName = row.name.trim()
            if (trimmedName.isBlank()) return@forEach
            while (usedCodes.contains(nextCode)) nextCode++
            val assignedCode = nextCode
            usedCodes.add(assignedCode)
            nextCode++

            val cpBulk = row.bulkCp.toDoubleOrNull() ?: 0.0
            val spBulk = row.bulkSp.toDoubleOrNull() ?: cpBulk
            val mrpBase = row.baseMrp.toDoubleOrNull() ?: 0.0
            val openQty = (row.openingBulkQty.toLongOrNull() ?: 0L).coerceAtLeast(0L)

            if (useWeightMode) {
                val gramsPerBag = weightBagKg * 1000L
                val cpPerGram = if (gramsPerBag > 0L) cpBulk / gramsPerBag.toDouble() else 0.0
                val spPerGram = if (gramsPerBag > 0L) spBulk / gramsPerBag.toDouble() else 0.0
                result.add(
                    Product(
                        name = trimmedName,
                        itemCode = assignedCode,
                        category = selectedCategory,
                        unitLevels = 4,
                        unit1Name = "g",
                        unit2Name = "100g",
                        unit3Name = "Kg",
                        unit4Name = "Bag",
                        unit1PerUnit2 = 100L,
                        unit2PerUnit3 = 10L,
                        unit3PerUnit4 = weightBagKg,
                        isWeightBased = true,
                        weightMinGrams = weightMinGrams,
                        stockTotalPieces = openQty * gramsPerBag,
                        openingStockPieces = openQty * gramsPerBag,
                        lowStockAlertLevel = 3,
                        lowStockThresholdPieces = 5_000L,
                        mrp1 = mrpBase / 1000.0,
                        cp1 = cpPerGram,
                        sp1 = spPerGram,
                        mrp2 = mrpBase / 10.0,
                        cp2 = cpPerGram * 100.0,
                        sp2 = spPerGram * 100.0,
                        mrp3 = mrpBase,
                        cp3 = cpPerGram * 1000.0,
                        sp3 = spPerGram * 1000.0,
                        mrp4 = mrpBase * weightBagKg,
                        cp4 = cpBulk,
                        sp4 = spBulk
                    )
                )
            } else {
                val t = selectedTemplate
                val lvls = t.normalizedLevels
                val p2 = if (lvls >= 2) t.unit1PerUnit2.coerceAtLeast(1L) else 1L
                val p3 = if (lvls >= 3) p2 * t.unit2PerUnit3.coerceAtLeast(1L) else p2
                val p4 = if (lvls >= 4) p3 * t.unit3PerUnit4.coerceAtLeast(1L) else p3
                val bulkFactor = when (lvls) {
                    1 -> 1L
                    2 -> p2
                    3 -> p3
                    else -> p4
                }.coerceAtLeast(1L)
                val cpPerBase = cpBulk / bulkFactor.toDouble()
                val spPerBase = spBulk / bulkFactor.toDouble()
                result.add(
                    Product(
                        name = trimmedName,
                        itemCode = assignedCode,
                        category = selectedCategory,
                        unitLevels = lvls,
                        unit1Name = t.unit1Name,
                        unit2Name = t.unit2Name,
                        unit3Name = t.unit3Name,
                        unit4Name = t.unit4Name,
                        unit1PerUnit2 = t.unit1PerUnit2,
                        unit2PerUnit3 = t.unit2PerUnit3,
                        unit3PerUnit4 = t.unit3PerUnit4,
                        stockTotalPieces = openQty * bulkFactor,
                        openingStockPieces = openQty * bulkFactor,
                        lowStockAlertLevel = t.defaultAlertLevel.coerceIn(1, lvls),
                        lowStockThresholdPieces = 5L * when (t.defaultAlertLevel.coerceIn(1, lvls)) {
                            1 -> 1L
                            2 -> p2
                            3 -> p3
                            else -> p4
                        },
                        mrp1 = mrpBase,
                        cp1 = cpPerBase,
                        sp1 = spPerBase,
                        mrp2 = if (lvls >= 2) mrpBase * p2 else 0.0,
                        cp2 = if (lvls >= 2) (if (lvls == 2) cpBulk else cpPerBase * p2) else 0.0,
                        sp2 = if (lvls >= 2) (if (lvls == 2) spBulk else spPerBase * p2) else 0.0,
                        mrp3 = if (lvls >= 3) mrpBase * p3 else 0.0,
                        cp3 = if (lvls >= 3) (if (lvls == 3) cpBulk else cpPerBase * p3) else 0.0,
                        sp3 = if (lvls >= 3) (if (lvls == 3) spBulk else spPerBase * p3) else 0.0,
                        mrp4 = if (lvls >= 4) mrpBase * p4 else 0.0,
                        cp4 = if (lvls >= 4) cpBulk else 0.0,
                        sp4 = if (lvls >= 4) spBulk else 0.0
                    )
                )
            }
        }
        return result
    }

    val builtProducts = buildProductsFromRows()
    val totalValuation = builtProducts.sumOf { it.stockValuation() }

    if (showPasteDialog) {
        AlertDialog(
            onDismissRequest = { showPasteDialog = false },
            containerColor = palette.card,
            title = { Text("Quick Paste Multiple Items", fontWeight = FontWeight.Black, color = palette.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Enter 1 item per line:\nName, Bulk CP, Bulk SP, Opening Qty\nExample:\nSugar 25Kg, 1050, 1200, 4\nToor Dal 25Kg, 3100, 3450, 2",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                    OutlinedTextField(
                        value = pasteInput,
                        onValueChange = { pasteInput = it },
                        label = { Text("Paste Lines Here") },
                        minLines = 5,
                        maxLines = 10,
                        modifier = Modifier.fillMaxWidth().testTag("bulk_paste_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val lines = pasteInput.lines().map { it.trim() }.filter { it.isNotBlank() }
                        val parsed = lines.mapNotNull { line ->
                            val parts = line.split(",").map { it.trim() }
                            val itemName = parts.getOrNull(0).orEmpty()
                            if (itemName.isBlank()) null
                            else BulkRowDraft(
                                uid = nextRowUid++,
                                name = itemName,
                                bulkCp = parts.getOrNull(1)?.filter { it.isDigit() || it == '.' }.orEmpty(),
                                bulkSp = parts.getOrNull(2)?.filter { it.isDigit() || it == '.' }.orEmpty(),
                                openingBulkQty = parts.getOrNull(3)?.filter(Char::isDigit).orEmpty().ifBlank { "1" }
                            )
                        }
                        if (parsed.isNotEmpty()) {
                            // Clear untouched empty starter rows before appending parsed items
                            rows.removeAll { it.name.isBlank() && it.bulkCp.isBlank() }
                            rows.addAll(parsed)
                        }
                        pasteInput = ""
                        showPasteDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AuroraPurple, contentColor = Color.White)
                ) {
                    Text("Import Rows", fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPasteDialog = false }) { Text(strings.cancel) }
            }
        )
    }

    SubScreenScaffold(
        title = "Ek saath bahut product",
        onBack = onBack,
        actions = {
            TextButton(
                onClick = { showPasteDialog = true },
                modifier = Modifier.testTag("bulk_paste_button")
            ) {
                Icon(Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp), tint = palette.accentPurple)
                Spacer(Modifier.width(4.dp))
                Text("Quick Paste", fontWeight = FontWeight.ExtraBold, color = palette.accentPurple)
            }
        }
    ) { innerModifier ->
        Column(
            modifier = innerModifier
                .fillMaxSize()
                .testTag("bulk_stock_entry_screen")
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Batch Settings Card
                item(key = "batch_defaults") {
                    CredElevatedCard(elevation = 6.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "BATCH DEFAULTS",
                                        style = CredOverlineStyle,
                                        color = palette.accentPurple
                                    )
                                    Text(
                                        text = "Auto-codes start at #$startingItemCode",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.textSecondary
                                    )
                                }
                                FilterChip(
                                    selected = useWeightMode,
                                    onClick = { useWeightMode = !useWeightMode },
                                    leadingIcon = { Icon(Icons.Default.Scale, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                    label = { Text("Weight Mode", fontWeight = FontWeight.Bold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AuroraEmerald,
                                        selectedLabelColor = NeoOnAccent,
                                        selectedLeadingIconColor = Color.White
                                    ),
                                    modifier = Modifier.testTag("bulk_weight_mode_chip")
                                )
                            }

                            // Category Chips
                            Text("CATEGORY", style = CredOverlineStyle, color = palette.textSecondary)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(categoryRanges) { rng ->
                                    FilterChip(
                                        selected = selectedCategory.equals(rng.category, ignoreCase = true),
                                        onClick = { selectedCategory = rng.category },
                                        label = { Text("${rng.category} (${rng.startCode}-${rng.endCode})", fontWeight = FontWeight.Bold) }
                                    )
                                }
                            }

                            if (useWeightMode) {
                                Text("BAG WEIGHT (KG)", style = CredOverlineStyle, color = palette.accentEmerald)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(listOf(3L, 5L, 10L, 25L, 50L)) { kg ->
                                        FilterChip(
                                            selected = weightBagKg == kg,
                                            onClick = { weightBagKg = kg },
                                            label = { Text("$kg Kg Bag", fontWeight = FontWeight.Bold) }
                                        )
                                    }
                                }
                                Text("MINIMUM RETAIL UNIT", style = CredOverlineStyle, color = palette.accentEmerald)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(
                                        selected = weightMinGrams == 100,
                                        onClick = { weightMinGrams = 100 },
                                        label = { Text("Kirana (100g min)", fontWeight = FontWeight.Bold) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    FilterChip(
                                        selected = weightMinGrams == 1,
                                        onClick = { weightMinGrams = 1 },
                                        label = { Text("Spice (1g min)", fontWeight = FontWeight.Bold) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            } else {
                                Text("UNIT PRESET", style = CredOverlineStyle, color = palette.textSecondary)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(unitTemplates, key = { it.id.ifBlank { it.name } }) { tmpl ->
                                        FilterChip(
                                            selected = selectedTemplate.name == tmpl.name,
                                            onClick = { selectedTemplate = tmpl },
                                            label = { Text("${tmpl.name} (${tmpl.summaryHierarchy()})", fontWeight = FontWeight.Bold) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // One tap: every row's selling rate = its cost + chosen margin
                item(key = "batch_margin") {
                    val anyCp = rows.any { (it.bulkCp.toDoubleOrNull() ?: 0.0) > 0.0 }
                    if (anyCp) {
                        com.example.ui.neo.NeoCard(modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(tx("Sabka bikri rate = kharid + munafa", "Every sale rate = purchase + margin"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = palette.textPrimary)
                                Text(tx("Chip dabao: jin rows me kharid rate hai, unka bikri rate apne aap bhar jayega.", "Tap a chip: rows with a purchase rate get their sale rate filled in."), style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                                androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(listOf(5.0, 8.0, 10.0, 12.0, 15.0, 20.0)) { m ->
                                        com.example.ui.neo.NeoChip(
                                            label = "+${m.toInt()}%",
                                            selected = false,
                                            accent = com.example.ui.theme.NeoMint,
                                            onClick = {
                                                rows.indices.forEach { i ->
                                                    val r = rows[i]
                                                    val cp = r.bulkCp.toDoubleOrNull() ?: 0.0
                                                    if (cp > 0.0) {
                                                        val sp = roundRate(cp * (1 + m / 100.0))
                                                        rows[i] = r.copy(bulkSp = if (sp % 1.0 == 0.0) sp.toLong().toString() else sp.toString())
                                                    }
                                                }
                                            },
                                            modifier = Modifier.testTag("bulk_margin_${m.toInt()}")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Product Rows
                itemsIndexed(rows, key = { _, row -> row.uid }) { index, row ->
                    val codePreview = startingItemCode + index
                    CredElevatedCard(elevation = 4.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(Brush.linearGradient(listOf(AuroraPurple, AuroraBlue))),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${index + 1}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Black,
                                            color = Color.White
                                        )
                                    }
                                    Text(
                                        text = "AUTO CODE #$codePreview • $bulkUnitLabel",
                                        style = CredOverlineStyle,
                                        color = palette.textSecondary
                                    )
                                }
                                if (rows.size > 1) {
                                    IconButton(
                                        onClick = { rows.removeAt(index) },
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Remove Row", tint = LossCrimson, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = row.name,
                                onValueChange = { rows.getOrNull(index)?.let { cur -> rows[index] = cur.copy(name = it) } },
                                label = { Text("Product Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("bulk_row_name_$index")
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = row.bulkCp,
                                    onValueChange = { rows.getOrNull(index)?.let { cur -> rows[index] = cur.copy(bulkCp = it.filter { c -> c.isDigit() || c == '.' }) } },
                                    label = { Text("CP/$bulkUnitLabel") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f).testTag("bulk_row_cp_$index")
                                )
                                OutlinedTextField(
                                    value = row.bulkSp,
                                    onValueChange = { rows.getOrNull(index)?.let { cur -> rows[index] = cur.copy(bulkSp = it.filter { c -> c.isDigit() || c == '.' }) } },
                                    label = { Text("SP/$bulkUnitLabel") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f).testTag("bulk_row_sp_$index")
                                )
                            }
                            run {
                                val cpV = row.bulkCp.toDoubleOrNull() ?: 0.0
                                val spV = row.bulkSp.toDoubleOrNull() ?: 0.0
                                val dup = row.name.isNotBlank() && existingProducts.any { it.name.trim().equals(row.name.trim(), ignoreCase = true) }
                                val dupInBatch = row.name.isNotBlank() && rows.count { it.name.trim().equals(row.name.trim(), ignoreCase = true) } > 1
                                val m = marginOnCost(cpV, spV)
                                if (dup || dupInBatch || m != null) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        if (m != null) com.example.ui.neo.NeoPill(
                                            if (m >= 0) tx("Munafa +${m.toInt()}%", "Profit +${m.toInt()}%") else tx("Ghata ${m.toInt()}%", "Loss ${m.toInt()}%"),
                                            if (m >= 0) com.example.ui.theme.NeoMint else com.example.ui.theme.NeoCoral
                                        )
                                        if (dup) com.example.ui.neo.NeoPill(tx("Ye naam stock me pehle se hai", "This name is already in stock"), com.example.ui.theme.NeoCoral)
                                        else if (dupInBatch) com.example.ui.neo.NeoPill(tx("Is list me do baar", "Twice in this list"), com.example.ui.theme.NeoSun)
                                    }
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = row.baseMrp,
                                    onValueChange = { rows.getOrNull(index)?.let { cur -> rows[index] = cur.copy(baseMrp = it.filter { c -> c.isDigit() || c == '.' }) } },
                                    label = { Text(if (useWeightMode) "MRP / 1 Kg" else "MRP / $baseUnitLabel") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = row.openingBulkQty,
                                    onValueChange = { rows.getOrNull(index)?.let { cur -> rows[index] = cur.copy(openingBulkQty = it.filter(Char::isDigit)) } },
                                    label = { Text("Stock ($bulkUnitLabel)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f).testTag("bulk_row_qty_$index")
                                )
                            }
                            if (useWeightMode) {
                                val openBags = row.openingBulkQty.toLongOrNull() ?: 0L
                                if (openBags > 0L) {
                                    Text(
                                        text = "Opening: $openBags Bags (${openBags * weightBagKg} Kg) • 1 Kg MRP only",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.accentEmerald,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                item(key = "add_row_btn") {
                    OutlinedButton(
                        onClick = { rows.add(BulkRowDraft(uid = nextRowUid++)) },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, palette.accentPurple.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("bulk_add_row_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = palette.accentPurple)
                        Spacer(Modifier.width(6.dp))
                        Text(tx("Ek aur product jodo", "Add one more product"), fontWeight = FontWeight.ExtraBold, color = palette.accentPurple)
                    }
                }
            }

            // Sticky Save Footer
            HorizontalDivider(color = BorderHairline)
            Surface(color = palette.card, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = tx("${builtProducts.size} TAIYAAR · MAAL KI KEEMAT", "${builtProducts.size} READY · STOCK VALUE"),
                            style = CredOverlineStyle,
                            color = palette.textSecondary
                        )
                        Text(
                            text = formatInr(totalValuation),
                            style = CredMonoMediumStyle,
                            fontWeight = FontWeight.Black,
                            color = palette.accentEmerald
                        )
                    }
                    Button(
                        onClick = { if (builtProducts.isNotEmpty()) onSaveBulk(builtProducts) },
                        enabled = builtProducts.isNotEmpty() && !isSaving,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = com.example.ui.theme.NeoSun,
                            contentColor = com.example.ui.theme.NeoOnSun
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("bulk_save_all_button")
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isSaving) tx("Save ho raha hai...", "Saving...") else tx("${builtProducts.size} product save karo", "Save ${builtProducts.size} products"),
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
