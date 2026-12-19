package com.example.ui.screens

import com.example.ui.theme.NeoOnAccent
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CouponBatch
import com.example.data.model.CouponDenominationLine
import com.example.ui.components.CredConfirmDialog
import com.example.ui.components.CredElevatedCard
import com.example.ui.components.CredObsidianCard
import com.example.ui.components.SubScreenScaffold
import com.example.ui.theme.AuroraAmber
import com.example.ui.theme.AuroraBlue
import com.example.ui.theme.AuroraEmerald
import com.example.ui.theme.AuroraPurple
import com.example.ui.theme.CredMonoLargeStyle
import com.example.ui.theme.CredMonoMediumStyle
import com.example.ui.theme.CredOverlineStyle
import com.example.ui.theme.GoldBrightOnDark
import com.example.ui.theme.InkMutedOnDark
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.LossCrimson
import com.example.ui.theme.SkyBrightOnDark
import com.example.ui.util.InvoicePdfGenerator
import com.example.ui.util.formatDateShort
import com.example.ui.util.formatInr
import com.example.ui.viewmodel.UiState
import kotlin.math.abs
import kotlin.math.round

@Composable
fun CouponCounterScreen(
    batchesState: UiState<List<CouponBatch>>,
    shopName: String = "",
    isBoss: Boolean = true,
    onSaveBatch: (CouponBatch) -> Unit,
    onDeleteBatch: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalIbmsPalette.current
    val savedBatches = (batchesState as? UiState.Success)?.data.orEmpty()

    var editingBatchId by remember { mutableStateOf("") }
    var titleText by remember { mutableStateOf("") }
    var valueInputText by remember { mutableStateOf("25") }
    var countInputText by remember { mutableStateOf("100") }
    var noteText by remember { mutableStateOf("") }
    val draftLines = remember { mutableStateListOf<CouponDenominationLine>() }

    var historySearch by remember { mutableStateOf("") }
    var batchToDelete by remember { mutableStateOf<CouponBatch?>(null) }

    // Automatically group matching ₹ values and sort LOWEST -> HIGHEST coupon value (Sr No. 1 lowest)
    val sortedLines = remember(draftLines.toList()) {
        draftLines
            .filter { it.faceValueInr > 0.0 && it.count > 0 }
            .groupBy { round(it.faceValueInr * 100.0) / 100.0 }
            .map { (rate, grp) -> CouponDenominationLine(faceValueInr = rate, count = grp.sumOf { it.count }) }
            .sortedBy { it.faceValueInr }
    }
    val totalPieces = sortedLines.sumOf { it.count }
    val grandTotal = sortedLines.sumOf { it.lineTotal() }

    val parsedRate = valueInputText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val parsedQty = countInputText.toIntOrNull()?.coerceAtLeast(0) ?: 0

    val filteredHistory = remember(savedBatches, historySearch) {
        val q = historySearch.trim()
        if (q.isBlank()) savedBatches
        else savedBatches.filter {
            it.title.contains(q, ignoreCase = true) ||
                it.notes.contains(q, ignoreCase = true)
        }
    }

    fun buildCurrentBatch(): CouponBatch {
        val avg = if (totalPieces > 0) (grandTotal / totalPieces).coerceAtLeast(0.01) else 1.0
        return CouponBatch(
            id = editingBatchId,
            title = titleText.trim().ifBlank { "Coupon Receipt" },
            faceValueInr = avg,
            couponCount = totalPieces.coerceAtLeast(1),
            serialPrefix = "",
            startSerial = 1,
            checkedIndicesJson = "[]",
            linesJson = CouponBatch.encodeLines(sortedLines),
            notes = noteText.trim(),
            countedAtMs = System.currentTimeMillis()
        )
    }

    fun addOrMergeDenomination() {
        if (parsedRate > 0.0 && parsedQty > 0) {
            val existingIdx = draftLines.indexOfFirst { abs(it.faceValueInr - parsedRate) < 0.01 }
            if (existingIdx >= 0) {
                val cur = draftLines[existingIdx]
                draftLines[existingIdx] = cur.copy(count = cur.count + parsedQty)
            } else {
                draftLines.add(CouponDenominationLine(faceValueInr = parsedRate, count = parsedQty))
            }
            valueInputText = ""
            countInputText = ""
        }
    }

    fun shareReceiptText(batch: CouponBatch) {
        val text = batch.formattedReceiptText(shopName)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(
            Intent.createChooser(intent, "Share Coupon Receipt").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        )
    }

    fun resetDraft() {
        editingBatchId = ""
        titleText = ""
        valueInputText = "25"
        countInputText = "100"
        noteText = ""
        draftLines.clear()
    }

    if (batchToDelete != null) {
        CredConfirmDialog(
            title = "Delete Coupon Receipt?",
            message = "Delete saved receipt \"${batchToDelete!!.title}\" (${formatInr(batchToDelete!!.effectiveTotalValue())})?",
            confirmLabel = "Delete",
            dismissLabel = "Cancel",
            confirmColor = LossCrimson,
            icon = Icons.Default.DeleteOutline,
            onConfirm = {
                onDeleteBatch(batchToDelete!!.id)
                batchToDelete = null
            },
            onDismiss = { batchToDelete = null }
        )
    }

    SubScreenScaffold(
        title = "Plain Coupon Counter",
        subtitle = "MULTI-VALUE RECEIPT • LOW TO HIGH",
        onBack = onBack,
        actions = {
            if (draftLines.isNotEmpty() || editingBatchId.isNotBlank() || titleText.isNotBlank()) {
                IconButton(
                    onClick = ::resetDraft,
                    modifier = Modifier.testTag("coupon_clear_draft_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.ClearAll,
                        contentDescription = "New coupon receipt",
                        tint = palette.accentPurple
                    )
                }
            }
        }
    ) { innerModifier ->
        LazyColumn(
            modifier = innerModifier
                .fillMaxSize()
                .testTag("coupon_counter_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Live Receipt Total Hero Card
            item {
                CredObsidianCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "RECEIPT GRAND TOTAL",
                                style = CredOverlineStyle,
                                color = SkyBrightOnDark
                            )
                            Surface(
                                color = AuroraAmber.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = "${sortedLines.size} Rates • $totalPieces Pcs",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = GoldBrightOnDark,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text(
                            text = formatInr(grandTotal),
                            style = CredMonoLargeStyle.copy(fontSize = 30.sp),
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            modifier = Modifier.testTag("coupon_grand_total_value")
                        )
                        Text(
                            text = if (sortedLines.isEmpty()) {
                                "No serial/QR needed — enter company title & add coupon values below."
                            } else {
                                "Auto-sorted Sr No. 1 (₹${formatCouponNumber(sortedLines.first().faceValueInr)}) to Highest (₹${formatCouponNumber(sortedLines.last().faceValueInr)})."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMutedOnDark
                        )
                    }
                }
            }

            // 2. Company / Scheme Name + Multi-Denomination Builder Card
            item {
                CredElevatedCard(elevation = 4.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (editingBatchId.isNotBlank()) "EDIT COUPON RECEIPT" else "BUILD COUPON RECEIPT",
                                style = CredOverlineStyle,
                                color = palette.accentPurple
                            )
                            if (editingBatchId.isNotBlank()) {
                                Surface(
                                    color = AuroraPurple.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "Editing Saved",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.accentPurple,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = titleText,
                            onValueChange = { titleText = it.take(120) },
                            label = { Text("Company / Coupon Title (e.g. XYZ Coupon) *") },
                            leadingIcon = { Icon(Icons.Default.ConfirmationNumber, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("coupon_title_input")
                        )

                        // Quick Denomination Presets
                        Text(
                            text = "QUICK COUPON VALUE (₹)",
                            style = CredOverlineStyle,
                            color = palette.textSecondary
                        )
                        val presetValues = listOf(10, 20, 25, 30, 50, 100, 200, 500)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(presetValues) { v ->
                                val selected = abs(parsedRate - v.toDouble()) < 0.01
                                FilterChip(
                                    selected = selected,
                                    onClick = { valueInputText = v.toString() },
                                    label = { Text("₹$v", fontWeight = FontWeight.Bold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = palette.accentPurple,
                                        selectedLabelColor = NeoOnAccent
                                    ),
                                    modifier = Modifier.testTag("coupon_preset_$v")
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = valueInputText,
                                onValueChange = { valueInputText = it.filter { c -> c.isDigit() || c == '.' }.take(8) },
                                label = { Text("Coupon ₹ Value") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("coupon_face_value_input")
                            )
                            OutlinedTextField(
                                value = countInputText,
                                onValueChange = { countInputText = it.filter(Char::isDigit).take(6) },
                                label = { Text("Piece Count") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("coupon_count_input")
                            )
                            Button(
                                onClick = ::addOrMergeDenomination,
                                enabled = parsedRate > 0.0 && parsedQty > 0,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.accentPurple,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp),
                                modifier = Modifier
                                    .heightIn(min = 52.dp)
                                    .testTag("coupon_add_line_btn")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Add denomination line", modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Add", fontWeight = FontWeight.ExtraBold)
                            }
                        }

                        if (parsedRate > 0.0 && parsedQty > 0) {
                            Text(
                                text = "Line Preview: ₹${formatCouponNumber(parsedRate)} × $parsedQty = ${formatInr(parsedRate * parsedQty)}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = palette.accentEmerald
                            )
                        }

                        OutlinedTextField(
                            value = noteText,
                            onValueChange = { noteText = it.take(300) },
                            label = { Text("Note / Receiver / Settlement Remark (Optional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("coupon_note_input")
                        )
                    }
                }
            }

            // 3. Sorted Paper Receipt Preview Table (Sr No. 1 Lowest Value -> Highest Value)
            item {
                CredElevatedCard(elevation = 4.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = palette.accentPurple, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "COUPON RECEIPT PREVIEW",
                                    style = CredOverlineStyle,
                                    color = palette.accentPurple
                                )
                            }
                            Text(
                                text = titleText.trim().ifBlank { "XYZ Coupon" },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        HorizontalDivider(color = palette.border)

                        if (sortedLines.isEmpty()) {
                            Text(
                                text = "Tap 'Add' above to add coupon denominations (e.g., ₹10 × 100, ₹20 × 50, ₹500 × 3). They automatically sort lowest ₹ to highest ₹.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        } else {
                            // Header Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Sr.", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = palette.textSecondary, modifier = Modifier.width(34.dp))
                                Text("Rate × Qty", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = palette.textSecondary, modifier = Modifier.weight(1f))
                                Text("Amount", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = palette.textSecondary, textAlign = TextAlign.End, modifier = Modifier.width(90.dp))
                                Spacer(Modifier.width(48.dp))
                            }
                            HorizontalDivider(color = palette.border.copy(alpha = 0.6f))

                            sortedLines.forEachIndexed { idx, line ->
                                Surface(
                                    color = if (idx % 2 == 0) palette.cardMuted.copy(alpha = 0.55f) else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 8.dp, top = 4.dp, bottom = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${idx + 1}.",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = palette.accentPurple,
                                            modifier = Modifier.width(28.dp)
                                        )
                                        Text(
                                            text = "₹${formatCouponNumber(line.faceValueInr)} × ${line.count}",
                                            style = CredMonoMediumStyle,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.textPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = formatInr(line.lineTotal()),
                                            style = CredMonoMediumStyle,
                                            fontWeight = FontWeight.Black,
                                            color = palette.accentEmerald,
                                            textAlign = TextAlign.End,
                                            modifier = Modifier.width(90.dp)
                                        )
                                        IconButton(
                                            onClick = {
                                                draftLines.removeAll { abs(it.faceValueInr - line.faceValueInr) < 0.01 }
                                            },
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("coupon_remove_line_$idx")
                                        ) {
                                            Icon(
                                                Icons.Default.Close,
                                                contentDescription = "Remove ₹${formatCouponNumber(line.faceValueInr)} line",
                                                tint = LossCrimson,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(color = palette.border)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Total: $totalPieces pcs",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textSecondary
                                )
                                Text(
                                    text = "Grand Total: ${formatInr(grandTotal)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Black,
                                    color = palette.textPrimary
                                )
                            }
                        }

                        // Action Buttons Row: Save | Text | PDF | Print
                        Button(
                            onClick = {
                                if (sortedLines.isNotEmpty()) {
                                    onSaveBatch(buildCurrentBatch())
                                    if (editingBatchId.isNotBlank()) resetDraft()
                                }
                            },
                            enabled = titleText.isNotBlank() && sortedLines.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AuroraEmerald,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("coupon_save_btn")
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (editingBatchId.isNotBlank()) "Update Receipt" else "Save Coupon Receipt",
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { shareReceiptText(buildCurrentBatch()) },
                                enabled = sortedLines.isNotEmpty(),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("coupon_share_text_btn")
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(15.dp), tint = palette.accentEmerald)
                                Spacer(Modifier.width(4.dp))
                                Text("Text", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = palette.accentEmerald, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    InvoicePdfGenerator.createAndShareCouponReceiptPdf(
                                        context = context,
                                        batch = buildCurrentBatch(),
                                        shopName = shopName
                                    )
                                },
                                enabled = sortedLines.isNotEmpty(),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("coupon_share_pdf_btn")
                            ) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(15.dp), tint = palette.accentBlue)
                                Spacer(Modifier.width(4.dp))
                                Text("PDF", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = palette.accentBlue, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    InvoicePdfGenerator.printCouponReceiptPdf(
                                        context = context,
                                        batch = buildCurrentBatch(),
                                        shopName = shopName
                                    )
                                },
                                enabled = sortedLines.isNotEmpty(),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("coupon_print_btn")
                            ) {
                                Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(15.dp), tint = palette.accentPurple)
                                Spacer(Modifier.width(4.dp))
                                Text("Print", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = palette.accentPurple, maxLines = 1)
                            }
                        }
                    }
                }
            }

            // 4. Saved Coupon Receipts History
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SAVED COUPON RECEIPTS (${savedBatches.size})",
                        style = CredOverlineStyle,
                        color = palette.textSecondary
                    )
                }
            }

            if (savedBatches.size > 2) {
                item {
                    OutlinedTextField(
                        value = historySearch,
                        onValueChange = { historySearch = it },
                        placeholder = { Text("Search saved coupon receipts...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (filteredHistory.isEmpty()) {
                item {
                    Surface(
                        color = palette.cardMuted,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier.padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No saved coupon receipts yet. Build a receipt above and tap Save.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                    }
                }
            } else {
                items(filteredHistory, key = { it.id.ifBlank { it.title + it.countedAtMs } }) { batch ->
                    val lines = remember(batch.linesJson, batch.faceValueInr, batch.couponCount) { batch.parseLines() }
                    CredElevatedCard(elevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = batch.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = palette.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${lines.size} rates • ${batch.effectiveTotalPieces()} pcs • ${formatDateShort(batch.countedAtMs)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.textSecondary
                                    )
                                }
                                Text(
                                    text = formatInr(batch.effectiveTotalValue()),
                                    style = CredMonoMediumStyle,
                                    fontWeight = FontWeight.Black,
                                    color = palette.accentEmerald
                                )
                            }

                            Surface(
                                color = palette.cardMuted,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    lines.forEachIndexed { idx, line ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "${idx + 1}. ₹${formatCouponNumber(line.faceValueInr)} × ${line.count}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = palette.textPrimary
                                            )
                                            Text(
                                                text = formatInr(line.lineTotal()),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = palette.accentEmerald
                                            )
                                        }
                                    }
                                }
                            }

                            if (batch.notes.isNotBlank()) {
                                Text(
                                    text = "Note: ${batch.notes}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        editingBatchId = batch.id
                                        titleText = batch.title
                                        noteText = batch.notes
                                        draftLines.clear()
                                        draftLines.addAll(batch.parseLines())
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(15.dp), tint = AuroraBlue)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Edit", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = AuroraBlue, maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = { shareReceiptText(batch) },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(15.dp), tint = palette.accentEmerald)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Text", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = palette.accentEmerald, maxLines = 1)
                                }
                                IconButton(
                                    onClick = {
                                        InvoicePdfGenerator.createAndShareCouponReceiptPdf(context, batch, shopName)
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Default.PictureAsPdf, contentDescription = "Share Coupon PDF", tint = palette.accentBlue)
                                }
                                IconButton(
                                    onClick = {
                                        InvoicePdfGenerator.printCouponReceiptPdf(context, batch, shopName)
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Default.Print, contentDescription = "Print Coupon Receipt", tint = palette.accentPurple)
                                }
                                if (isBoss) {
                                    IconButton(
                                        onClick = { batchToDelete = batch },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete receipt", tint = LossCrimson)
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

private fun formatCouponNumber(value: Double): String {
    val rounded = round(value)
    return if (abs(value - rounded) < 0.005) {
        rounded.toLong().toString()
    } else {
        String.format(java.util.Locale.US, "%.2f", value)
    }
}
