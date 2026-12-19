package com.example.ui.screens

import com.example.ui.theme.NeoOnAccent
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.BusinessProfile
import com.example.data.model.BusinessTransaction
import com.example.data.model.CartLineItem
import com.example.data.model.KhataParty
import com.example.data.model.Product
import com.example.data.model.ReturnNote
import com.example.data.model.ReturnNoteType
import com.example.data.model.ReturnRefundMode
import com.example.data.model.UnitLevel
import com.example.ui.components.BarcodeScannerScreen
import com.example.ui.components.CredConfirmDialog
import com.example.ui.components.CredElevatedCard
import com.example.ui.components.EmptyStateVectorCard
import com.example.ui.components.JsonVectorAnimation
import com.example.ui.components.KeyboardSafeProductPickerOverlay
import com.example.ui.theme.AuroraAmber
import com.example.ui.theme.AuroraBlue
import com.example.ui.theme.AuroraEmerald
import com.example.ui.theme.AuroraPink
import com.example.ui.theme.AuroraPurple
import com.example.ui.theme.CredMonoMediumStyle
import com.example.ui.theme.CredOverlineStyle
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.LossCrimson
import com.example.ui.util.InvoicePdfGenerator
import com.example.ui.util.formatCompactInr
import com.example.ui.util.formatDateShort
import com.example.ui.util.formatInr
import com.example.ui.viewmodel.UiState

@Composable
fun ReturnNotesScreen(
    returnNotesState: UiState<List<ReturnNote>>,
    products: List<Product>,
    parties: List<KhataParty>,
    transactions: List<BusinessTransaction>,
    profile: BusinessProfile?,
    language: AppLanguage,
    isBoss: Boolean,
    improvizedMode: Boolean = false,
    onCreateReturnNote: (note: ReturnNote, lines: List<CartLineItem>, party: KhataParty?) -> Unit,
    onDeleteReturnNote: (String) -> Unit,
    onShowMessage: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = LocalIbmsPalette.current
    val allNotes = (returnNotesState as? UiState.Success)?.data.orEmpty()

    var activeType by remember { mutableStateOf(ReturnNoteType.SALES_RETURN) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<ReturnNote?>(null) }

    val filteredNotes = remember(allNotes, activeType) {
        allNotes.filter { it.noteType == activeType }
    }
    val creditTotal = remember(allNotes) {
        allNotes.filter { it.noteType == ReturnNoteType.SALES_RETURN }.sumOf { it.totalAmount }
    }
    val debitTotal = remember(allNotes) {
        allNotes.filter { it.noteType == ReturnNoteType.PURCHASE_RETURN }.sumOf { it.totalAmount }
    }

    val nextNoteNumber = remember(allNotes, activeType) {
        val prefix = if (activeType == ReturnNoteType.SALES_RETURN) "CN" else "DN"
        val maxSeq = allNotes.filter { it.noteType == activeType }.mapNotNull { n ->
            Regex("(\\d+)$").find(n.noteNumber.trim())?.groupValues?.getOrNull(1)?.toLongOrNull()
        }.maxOrNull() ?: 0L
        "$prefix-${(maxSeq + 1L).toString().padStart(3, '0')}"
    }

    if (showCreateDialog) {
        CreateReturnNoteDialog(
            noteType = activeType,
            suggestedNumber = nextNoteNumber,
            products = products,
            parties = parties,
            transactions = transactions,
            improvizedMode = improvizedMode,
            onConfirm = { note, lines, party ->
                showCreateDialog = false
                onCreateReturnNote(note, lines, party)
            },
            onDismiss = { showCreateDialog = false }
        )
    }

    deleteTarget?.let { target ->
        CredConfirmDialog(
            title = "Delete ${target.noteNumber}?",
            message = "Removes this return note from records. Existing stock and Khata totals are kept unchanged.",
            confirmLabel = "Delete",
            dismissLabel = "Cancel",
            confirmColor = LossCrimson,
            icon = Icons.Default.DeleteOutline,
            onConfirm = {
                deleteTarget = null
                onDeleteReturnNote(target.id)
            },
            onDismiss = { deleteTarget = null }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("return_notes_screen")
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                CredElevatedCard(
                    borderColor = AuroraAmber.copy(alpha = 0.35f)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            JsonVectorAnimation(
                                rawJsonRes = R.raw.anim_vault_orbit,
                                centerVectorRes = R.drawable.ic_credit_note,
                                size = 54.dp,
                                accentColor = AuroraAmber,
                                secondaryColor = AuroraPink,
                                contentDescription = "Credit and Debit Notes"
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "CREDIT & DEBIT NOTES",
                                    style = CredOverlineStyle,
                                    color = palette.accentAmber
                                )
                                Text(
                                    text = "Sales & Purchase Returns",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Black,
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = "Return items without cancelling old bills — auto-adjusts stock, Khata, or Cashbook.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary
                                )
                            }
                        }

                        // Credit vs Debit segmented tabs
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                ReturnNoteType.SALES_RETURN to "Credit Note\n${formatCompactInr(creditTotal)}",
                                ReturnNoteType.PURCHASE_RETURN to "Debit Note\n${formatCompactInr(debitTotal)}"
                            ).forEach { (typeKey, lbl) ->
                                val selected = activeType == typeKey
                                val accent = if (typeKey == ReturnNoteType.SALES_RETURN) AuroraPink else AuroraAmber
                                Surface(
                                    onClick = { activeType = typeKey },
                                    color = if (selected) accent else palette.cardMuted,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, if (selected) accent else palette.border),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(54.dp)
                                        .testTag("return_tab_${typeKey.lowercase()}")
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                                        Text(
                                            text = lbl,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (selected) Color.White else palette.textPrimary
                                        )
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = { showCreateDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (activeType == ReturnNoteType.SALES_RETURN) AuroraPink else AuroraAmber,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("return_note_new_btn")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (activeType == ReturnNoteType.SALES_RETURN) "Issue Credit Note (Customer Return)" else "Issue Debit Note (Supplier Return)",
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }

            if (filteredNotes.isEmpty()) {
                item {
                    EmptyStateVectorCard(
                        title = if (activeType == ReturnNoteType.SALES_RETURN) "No Credit Notes Issued" else "No Debit Notes Issued",
                        subtitle = if (activeType == ReturnNoteType.SALES_RETURN) {
                            "When a customer returns items, issue a Credit Note to add stock back and reduce Khata or refund cash."
                        } else {
                            "When returning damaged/excess goods to a supplier, issue a Debit Note to deduct stock and adjust supplier balance."
                        },
                        rawJsonRes = R.raw.anim_empty_vault,
                        vectorRes = R.drawable.ic_credit_note
                    )
                }
            } else {
                items(filteredNotes, key = { it.id }) { note ->
                    val isSalesRet = note.noteType == ReturnNoteType.SALES_RETURN
                    val accent = if (isSalesRet) AuroraPink else AuroraAmber
                    val party = parties.firstOrNull { it.id == note.partyId }
                    CredElevatedCard(
                        borderColor = accent.copy(alpha = 0.35f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("return_note_card_${note.id}")
                    ) {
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
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            color = accent.copy(alpha = 0.16f),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = note.noteNumber,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Black,
                                                color = accent,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                        Text(
                                            text = note.partyName,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = palette.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = "${formatDateShort(note.noteDateMs)} • ${note.refundMode.replace('_', ' ')}${if (note.linkedBillNumber.isNotBlank()) " • Ref ${note.linkedBillNumber}" else ""}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.textSecondary
                                    )
                                }
                                Text(
                                    text = formatInr(note.totalAmount),
                                    style = CredMonoMediumStyle,
                                    fontWeight = FontWeight.Black,
                                    color = accent
                                )
                            }

                            if (note.itemsSummary.isNotBlank()) {
                                Surface(
                                    color = palette.cardMuted,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = note.itemsSummary,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textPrimary,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }

                            if (note.reason.isNotBlank()) {
                                Text(
                                    text = "Reason: ${note.reason}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textSecondary
                                )
                            }

                            HorizontalDivider(color = palette.border.copy(alpha = 0.6f))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        InvoicePdfGenerator.createAndShareReturnNotePdf(
                                            context = context,
                                            note = note,
                                            profile = profile,
                                            party = party,
                                            language = language
                                        ).onFailure { onShowMessage(it.localizedMessage ?: "PDF Share failed") }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp), tint = palette.accentPurple)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Share PDF", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = {
                                        InvoicePdfGenerator.printReturnNotePdf(
                                            context = context,
                                            note = note,
                                            profile = profile,
                                            party = party,
                                            language = language
                                        ).onFailure { onShowMessage(it.localizedMessage ?: "Print failed") }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp), tint = palette.accentBlue)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Print", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                }
                                if (isBoss) {
                                    IconButton(
                                        onClick = { deleteTarget = note },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete return note", tint = LossCrimson)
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

@Composable
private fun CreateReturnNoteDialog(
    noteType: String,
    suggestedNumber: String,
    products: List<Product>,
    parties: List<KhataParty>,
    transactions: List<BusinessTransaction>,
    improvizedMode: Boolean,
    onConfirm: (ReturnNote, List<CartLineItem>, KhataParty?) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalIbmsPalette.current
    val isSalesReturn = noteType == ReturnNoteType.SALES_RETURN
    val partyTypeFilter = if (isSalesReturn) "CUSTOMER" else "SUPPLIER"
    val relevantParties = remember(parties, partyTypeFilter) {
        parties.filter { it.partyType == partyTypeFilter }
    }
    val relevantBills = remember(transactions, isSalesReturn) {
        val targetTxnType = if (isSalesReturn) "SALE" else "PURCHASE"
        transactions.filter { it.type == targetTxnType }.take(20)
    }

    var noteNumber by remember { mutableStateOf(suggestedNumber) }
    var selectedParty by remember { mutableStateOf<KhataParty?>(null) }
    var selectedBill by remember { mutableStateOf<BusinessTransaction?>(null) }
    var refundMode by remember {
        mutableStateOf(if (isSalesReturn) ReturnRefundMode.CASH else ReturnRefundMode.KHATA_ADJUST)
    }
    var reasonText by remember { mutableStateOf("") }
    var showProductPicker by remember { mutableStateOf(false) }
    var showScanner by remember { mutableStateOf(false) }
    var showPartyPicker by remember { mutableStateOf(false) }
    var showBillPicker by remember { mutableStateOf(false) }

    val returnLines = remember { mutableStateListOf<CartLineItem>() }

    if (showScanner) {
        Dialog(
            onDismissRequest = { showScanner = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            BarcodeScannerScreen(
                title = "Scan Product Barcode",
                onBarcodeDetected = { code ->
                    showScanner = false
                    val matched = products.firstOrNull {
                        it.barcode.equals(code, ignoreCase = true) ||
                            it.itemCode.toString().equals(code.trim(), ignoreCase = true)
                    }
                    if (matched != null) {
                        val lvl = matched.preferredDisplayUnit(improvizedMode)
                        returnLines.add(CartLineItem(product = matched, unitLevel = lvl, quantity = 1L))
                    } else {
                        showProductPicker = true
                    }
                },
                onBack = { showScanner = false }
            )
        }
    }

    KeyboardSafeProductPickerOverlay(
        visible = showProductPicker,
        isSale = !isSalesReturn,
        products = products,
        onSelectProduct = { prod ->
            val lvl = prod.preferredDisplayUnit(improvizedMode)
            returnLines.add(CartLineItem(product = prod, unitLevel = lvl, quantity = 1L))
            showProductPicker = false
        },
        onOpenScanner = {
            showProductPicker = false
            showScanner = true
        },
        onDismiss = { showProductPicker = false }
    )

    if (showPartyPicker) {
        PartyPickerModalDialog(
            title = if (isSalesReturn) "Select Customer" else "Select Supplier",
            createButtonLabel = "",
            allowWalkIn = isSalesReturn,
            parties = relevantParties,
            selectedParty = selectedParty,
            isSupplierMode = !isSalesReturn,
            onSelectParty = { picked ->
                selectedParty = picked
                if (picked == null && refundMode == ReturnRefundMode.KHATA_ADJUST) {
                    refundMode = ReturnRefundMode.CASH
                } else if (picked != null) {
                    refundMode = ReturnRefundMode.KHATA_ADJUST
                }
            },
            onCreateNewParty = {},
            onDismiss = { showPartyPicker = false }
        )
    }

    if (showBillPicker) {
        Dialog(onDismissRequest = { showBillPicker = false }) {
            Surface(
                color = palette.card,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isSalesReturn) "Link Original Sale Bill" else "Link Original Purchase Bill",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.textPrimary
                    )
                    LazyColumn(modifier = Modifier.height(280.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(relevantBills, key = { it.id }) { txn ->
                            Surface(
                                onClick = {
                                    selectedBill = txn
                                    val matchingParty = relevantParties.firstOrNull { it.id == txn.partyId }
                                    if (matchingParty != null) {
                                        selectedParty = matchingParty
                                        refundMode = ReturnRefundMode.KHATA_ADJUST
                                    }
                                    val prodMap = products.associateBy { it.id }
                                    val parsed = txn.parseLineItems().mapNotNull { line ->
                                        val p = prodMap[line.productId] ?: return@mapNotNull null
                                        CartLineItem(
                                            product = p,
                                            unitLevel = UnitLevel.fromNumber(line.unitLevel),
                                            quantity = line.quantity.coerceAtLeast(1L),
                                            customUnitPrice = line.rate,
                                            customRateText = line.rate.toString()
                                        )
                                    }
                                    if (parsed.isNotEmpty()) {
                                        returnLines.clear()
                                        returnLines.addAll(parsed)
                                    }
                                    showBillPicker = false
                                },
                                color = palette.cardMuted,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${txn.billNumber} • ${txn.partyName}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                                        Text(formatDateShort(txn.effectiveBillDateMs()), style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                                    }
                                    Text(formatInr(txn.totalAmount), fontWeight = FontWeight.ExtraBold, color = palette.accentEmerald)
                                }
                            }
                        }
                    }
                    TextButton(onClick = { showBillPicker = false }, modifier = Modifier.align(Alignment.End)) {
                        Text("Close")
                    }
                }
            }
        }
    }

    val totalAmount = returnLines.sumOf { if (isSalesReturn) it.lineTotalSale else it.lineTotalPurchase }
    val validRefundModes = if (selectedParty != null) {
        listOf(
            ReturnRefundMode.KHATA_ADJUST to "Khata Adjust",
            ReturnRefundMode.CASH to "Cash",
            ReturnRefundMode.UPI to "UPI",
            ReturnRefundMode.BANK to "Bank"
        )
    } else {
        listOf(
            ReturnRefundMode.CASH to "Cash",
            ReturnRefundMode.UPI to "UPI",
            ReturnRefundMode.BANK to "Bank"
        )
    }
    val canSave = returnLines.isNotEmpty() && totalAmount > 0.0 && (isSalesReturn || selectedParty != null)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = palette.card,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (isSalesReturn) "New Credit Note (Sales Return)" else "New Debit Note (Purchase Return)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = palette.textPrimary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = noteNumber,
                        onValueChange = { noteNumber = it.take(20) },
                        label = { Text("Note #") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = { showBillPicker = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1.2f).height(56.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(selectedBill?.billNumber ?: "Link Bill", maxLines = 1, fontWeight = FontWeight.Bold)
                    }
                }

                OutlinedButton(
                    onClick = { showPartyPicker = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("return_pick_party_btn")
                ) {
                    Text(
                        text = selectedParty?.name ?: if (isSalesReturn) "Walk-in Cash Customer (Tap to change)" else "Select Supplier *",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("RETURNED ITEMS (${returnLines.size})", style = CredOverlineStyle, color = palette.accentPurple)
                    TextButton(
                        onClick = { showProductPicker = true },
                        modifier = Modifier.testTag("return_add_item_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add Item", fontWeight = FontWeight.ExtraBold)
                    }
                }

                returnLines.forEachIndexed { idx, line ->
                    Surface(
                        color = palette.cardMuted,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${line.product.name} (${line.unitName})",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { returnLines.removeAt(idx) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Remove", tint = LossCrimson, modifier = Modifier.size(16.dp))
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = line.quantity.toString(),
                                    onValueChange = { raw ->
                                        val q = raw.filter(Char::isDigit).toLongOrNull() ?: 1L
                                        returnLines[idx] = line.copy(quantity = q.coerceAtLeast(1L))
                                    },
                                    label = { Text("Qty") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                val activeRate = if (isSalesReturn) line.unitPrice else line.unitCost
                                OutlinedTextField(
                                    value = line.customRateText ?: activeRate.toLong().toString(),
                                    onValueChange = { raw ->
                                        val clean = raw.filter { c -> c.isDigit() || c == '.' }.take(10)
                                        returnLines[idx] = line.copy(
                                            customUnitPrice = clean.toDoubleOrNull(),
                                            customRateText = clean
                                        )
                                    },
                                    label = { Text("Rate ₹") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                Text("SETTLEMENT / REFUND MODE", style = CredOverlineStyle, color = palette.accentEmerald)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(validRefundModes) { (modeKey, modeLabel) ->
                        FilterChip(
                            selected = refundMode == modeKey,
                            onClick = { refundMode = modeKey },
                            label = { Text(modeLabel, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AuroraPurple,
                                selectedLabelColor = NeoOnAccent
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = reasonText,
                    onValueChange = { reasonText = it.take(200) },
                    label = { Text("Return Reason (Damaged / Unsold / Wrong Item)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Total Return Value: ${formatInr(totalAmount)}",
                    style = CredMonoMediumStyle,
                    fontWeight = FontWeight.Black,
                    color = palette.accentEmerald
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("Cancel", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            onConfirm(
                                ReturnNote(
                                    noteType = noteType,
                                    noteNumber = noteNumber.ifBlank { suggestedNumber },
                                    linkedTxnId = selectedBill?.id.orEmpty(),
                                    linkedBillNumber = selectedBill?.billNumber.orEmpty(),
                                    partyId = selectedParty?.id.orEmpty(),
                                    partyName = selectedParty?.name ?: if (isSalesReturn) "Walk-in Customer" else "",
                                    refundMode = refundMode,
                                    totalAmount = totalAmount,
                                    noteDateMs = System.currentTimeMillis(),
                                    reason = reasonText.trim()
                                ),
                                returnLines.toList(),
                                selectedParty
                            )
                        },
                        enabled = canSave,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSalesReturn) AuroraPink else AuroraAmber,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1.4f).height(48.dp).testTag("return_note_save_btn")
                    ) {
                        Text("Confirm Return", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}
