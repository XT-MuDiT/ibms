package com.example.ui.screens

import com.example.ui.util.tx
import com.example.ui.theme.NeoOnAccent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Drafts
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.BusinessProfile
import com.example.data.model.BusinessTransaction
import com.example.data.model.CartLineItem
import com.example.data.model.CounterBillDraft
import com.example.data.model.KhataEntry
import com.example.data.model.KhataParty
import com.example.data.model.Product
import com.example.data.model.UnitLevel
import androidx.compose.material.icons.filled.Remove
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import com.example.ui.components.BarcodeScannerScreen
import com.example.ui.components.CredCircleTextBadge
import com.example.ui.components.CredElevatedCard
import com.example.ui.components.KeyboardSafeProductPickerOverlay
import com.example.ui.components.PremiumBillConfirmDialog
import com.example.ui.components.TrainingTipBanner
import com.example.ui.localization.Strings
import com.example.ui.theme.AuroraPink
import com.example.ui.theme.AuroraPurple
import com.example.ui.theme.CredMonoMediumStyle
import com.example.ui.theme.CredOverlineStyle
import com.example.ui.theme.FintechIndigo
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.LossCrimson
import com.example.ui.util.HardwareBarcodeBus
import com.example.ui.util.SuccessSoundPlayer
import com.example.ui.util.formatDateOnly
import com.example.ui.util.formatInr
import com.example.ui.viewmodel.UiState
import java.util.Calendar
import java.util.Locale

@Composable
fun PurchaseScreen(
    strings: Strings,
    profile: BusinessProfile?,
    productsState: UiState<List<Product>>,
    partiesState: UiState<List<KhataParty>>,
    transactionsState: UiState<List<BusinessTransaction>>,
    cart: List<CartLineItem>,
    isSaving: Boolean,
    isBoss: Boolean,
    trainingMode: Boolean,
    improvizedMode: Boolean = false,
    selectedSupplierId: String?,
    khataEntries: List<KhataEntry> = emptyList(),
    drafts: List<CounterBillDraft> = emptyList(),
    onResumeDraft: ((CounterBillDraft) -> Boolean)? = null,
    onDeleteDraft: ((String) -> Unit)? = null,
    onSaveDraftAndExit: ((party: KhataParty?, note: String, existingDraftId: String?) -> Unit)? = null,
    onSelectSupplierId: (String?) -> Unit,
    onOpenCreateSupplier: () -> Unit,
    onOpenCreateProduct: () -> Unit,
    onOpenBillHistory: () -> Unit,
    onOpenCalculator: () -> Unit = {},
    onAddToCart: (Product, UnitLevel, Long) -> Unit,
    onUpdateCartItem: (Int, UnitLevel, Long, Double?, String?) -> Unit,
    onRemoveCartItem: (Int) -> Unit,
    onCompletePurchase: (
        billNumber: String,
        billDateMs: Long,
        creditDays: Int,
        paymentMode: String,
        paidAmount: Double,
        party: KhataParty?,
        note: String,
        splitCashAmount: Double,
        splitUpiAmount: Double,
        dueDateOverrideMs: Long,
        couponAmount: Double,
        couponNote: String,
        activeDraftId: String?
    ) -> Unit,
    partyTags: Map<String, List<String>> = emptyMap(),
    partyCategories: List<String> = emptyList(),
    onSetPartyTags: (String, List<String>) -> Unit = { _, _ -> },
    onSetPartyCategories: (List<String>) -> Unit = {}
) {
    val palette = LocalIbmsPalette.current
    val products = (productsState as? UiState.Success)?.data ?: emptyList()
    val suppliers = ((partiesState as? UiState.Success)?.data ?: emptyList()).filter { it.partyType == "SUPPLIER" }
    val allTxns = (transactionsState as? UiState.Success)?.data ?: emptyList()
    val purchaseTxns = remember(allTxns) { allTxns.filter { it.type == "PURCHASE" } }
    val purchaseBillsCount = purchaseTxns.size

    val todayBillsCount = remember(purchaseTxns) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startMs = cal.timeInMillis
        purchaseTxns.count { it.effectiveBillDateMs() >= startMs }
    }

    val maxParsedSeq = remember(purchaseTxns) {
        purchaseTxns.mapNotNull { txn ->
            Regex("(\\d+)$").find(txn.billNumber.trim())?.groupValues?.getOrNull(1)?.toLongOrNull()
        }.maxOrNull() ?: 0L
    }
    val nextSeq = maxOf(profile?.billCounterPurchase ?: 1L, maxParsedSeq + 1L)
    val nextSuggestedNo = "PUR-${nextSeq.toString().padStart(3, '0')}"

    var currentStep by remember { mutableIntStateOf(0) }
    var billNumber by remember { mutableStateOf(nextSuggestedNo) }
    LaunchedEffect(nextSuggestedNo, cart.isEmpty()) {
        if (cart.isEmpty()) {
            billNumber = nextSuggestedNo
        }
    }

    var billDateMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var itemQuery by remember { mutableStateOf("") }
    var showProductPicker by remember { mutableStateOf(false) }
    var showScanner by remember { mutableStateOf(false) }
    var showSaveConfirm by remember { mutableStateOf(false) }
    var showPartyPicker by remember { mutableStateOf(false) }
    var quickAddProduct by remember { mutableStateOf<Product?>(null) }
    var editingCartQtyIndex by remember { mutableStateOf<Int?>(null) }

    var paymentMode by remember { mutableStateOf("CASH") }
    var creditDaysText by remember { mutableStateOf("7") }
    var paidNowText by remember { mutableStateOf("") }
    var splitCashText by remember { mutableStateOf("") }
    var splitUpiText by remember { mutableStateOf("") }
    var couponAmountText by remember { mutableStateOf("") }
    var couponNoteText by remember { mutableStateOf("") }
    var chequeNoText by remember { mutableStateOf("") }
    var chequeClearDaysText by remember { mutableStateOf("7") }
    var chequeClearedToday by remember { mutableStateOf(false) }
    var noteText by remember { mutableStateOf("") }
    var activeDraftId by remember { mutableStateOf<String?>(null) }
    var showDraftsDialog by remember { mutableStateOf(false) }

    val grandTotal = remember(cart) { cart.sumOf { it.lineTotalPurchase } }
    val couponVal = remember(couponAmountText, grandTotal) {
        couponAmountText.toDoubleOrNull()?.coerceIn(0.0, grandTotal) ?: 0.0
    }
    val netTotal = (grandTotal - couponVal).coerceAtLeast(0.0)
    LaunchedEffect(paymentMode, netTotal, chequeClearedToday) {
        paidNowText = when (paymentMode) {
            "CASH", "MONEY_TRANSFER", "UPI" -> if (netTotal > 0) netTotal.toLong().toString() else ""
            "CHEQUE" -> if (chequeClearedToday && netTotal > 0) netTotal.toLong().toString() else "0"
            "UDHAR" -> "0"
            else -> paidNowText
        }
        if (paymentMode != "PARTIAL") {
            splitCashText = ""
            splitUpiText = ""
        }
    }
    LaunchedEffect(paymentMode, splitCashText, splitUpiText, netTotal) {
        if (paymentMode == "PARTIAL") {
            val totalSplitPaid = (splitCashText.toDoubleOrNull() ?: 0.0) + (splitUpiText.toDoubleOrNull() ?: 0.0)
            paidNowText = if (totalSplitPaid > 0.0) {
                if (totalSplitPaid % 1.0 == 0.0) totalSplitPaid.toLong().toString()
                else String.format(Locale.US, "%.2f", totalSplitPaid)
            } else "0"
        }
    }

    val latestProducts by rememberUpdatedState(products)
    LaunchedEffect(Unit) {
        HardwareBarcodeBus.scans.collect { scannedCode ->
            val exact = latestProducts.firstOrNull {
                it.barcode.equals(scannedCode, ignoreCase = true) ||
                    it.itemCode.toString() == scannedCode
            }
            if (exact != null) {
                SuccessSoundPlayer.playScanBeep()
                quickAddProduct = exact
            } else {
                itemQuery = scannedCode
            }
            if (currentStep == 0) currentStep = 1
        }
    }

    // Reset back to Step 0 cleanly after saving a bill
    var prevCartSize by remember { mutableIntStateOf(cart.size) }
    LaunchedEffect(cart.size) {
        if (cart.isEmpty()) {
            activeDraftId = null
            couponAmountText = ""
            couponNoteText = ""
        }
        if (prevCartSize > 0 && cart.isEmpty() && currentStep == 2) {
            currentStep = 0
        }
        prevCartSize = cart.size
    }

    val selectedSupplier = suppliers.firstOrNull { it.id == selectedSupplierId }

    BackHandler(enabled = currentStep > 0 || (cart.isNotEmpty() && onSaveDraftAndExit != null)) {
        if (currentStep > 0) {
            currentStep--
        } else if (cart.isNotEmpty() && onSaveDraftAndExit != null) {
            onSaveDraftAndExit(selectedSupplier, noteText, activeDraftId)
        }
    }

    val matchingProducts = remember(products, itemQuery) {
        val q = itemQuery.trim()
        if (q.isBlank()) products.take(8)
        else products.filter {
            it.name.contains(q, ignoreCase = true) ||
                it.category.contains(q, ignoreCase = true) ||
                it.itemCode.toString() == q ||
                it.barcode.equals(q, ignoreCase = true) ||
                it.sku.contains(q, ignoreCase = true)
        }
    }

    if (showDraftsDialog) {
        DraftsBottomSheetDialog(
            drafts = drafts,
            isSale = false,
            onResumeDraft = { draft ->
                val ok = onResumeDraft?.invoke(draft) == true
                if (ok) {
                    activeDraftId = draft.id
                    noteText = draft.note
                    onSelectSupplierId(draft.partyId.takeIf { it.isNotBlank() })
                    currentStep = 1
                }
                showDraftsDialog = false
            },
            onDeleteDraft = { draftId -> onDeleteDraft?.invoke(draftId) },
            onDismiss = { showDraftsDialog = false }
        )
    }

    KeyboardSafeProductPickerOverlay(
        visible = showProductPicker,
        isSale = false,
        products = products,
        initialQuery = itemQuery,
        onSelectProduct = { prod -> quickAddProduct = prod },
        onOpenScanner = { showScanner = true },
        onCreateNewProduct = onOpenCreateProduct,
        onDismiss = { showProductPicker = false }
    )

    if (showScanner) {
        BarcodeScannerScreen(
            title = strings.scanBarcode,
            onBarcodeDetected = { code ->
                showScanner = false
                val exact = products.firstOrNull { it.barcode.equals(code, ignoreCase = true) }
                if (exact != null) {
                    quickAddProduct = exact
                } else {
                    itemQuery = code
                }
            },
            onBack = { showScanner = false }
        )
        return
    }

    if (showPartyPicker) {
        NeoPartyPickerDialog(
            isSupplierMode = true,
            allowWalkIn = false,
            parties = suppliers,
            transactions = allTxns,
            selectedParty = selectedSupplier,
            partyTags = partyTags,
            categories = partyCategories,
            onSetPartyTags = onSetPartyTags,
            onSetCategories = onSetPartyCategories,
            onSelectParty = { onSelectSupplierId(it?.id) },
            onCreateNewParty = onOpenCreateSupplier,
            onDismiss = { showPartyPicker = false }
        )
    }

    editingCartQtyIndex?.let { idx ->
        val targetLine = cart.getOrNull(idx)
        if (targetLine != null) {
            DirectQuantityEditDialog(
                title = targetLine.product.name,
                unitName = targetLine.unitName,
                currentQty = targetLine.quantity,
                maxQtyOrNull = null,
                onConfirm = { newQty ->
                    onUpdateCartItem(idx, targetLine.unitLevel, newQty, targetLine.customUnitPrice, targetLine.customRateText)
                    editingCartQtyIndex = null
                },
                onDismiss = { editingCartQtyIndex = null }
            )
        }
    }

    if (quickAddProduct != null) {
        val target = quickAddProduct!!
        QuickAddProductDialog(
            product = target,
            isSale = false,
            alreadyInCartPieces = 0L,
            improvizedMode = improvizedMode,
            onConfirmAdd = { lvl, qty, customRate ->
                val existingIdx = cart.indexOfFirst { it.product.id == target.id && it.unitLevel == lvl }
                onAddToCart(target, lvl, qty)
                if (customRate != null) {
                    val idxToUpdate = if (existingIdx >= 0) existingIdx else cart.size
                    val rateStr = if (customRate % 1.0 == 0.0) customRate.toLong().toString() else customRate.toString()
                    onUpdateCartItem(idxToUpdate, lvl, if (existingIdx >= 0) cart[existingIdx].quantity + qty else qty, customRate, rateStr)
                }
                itemQuery = ""
                quickAddProduct = null
            },
            onDismiss = { quickAddProduct = null }
        )
    }

    if (showSaveConfirm) {
        val paidAmt = paidNowText.toDoubleOrNull() ?: 0.0
        val chqDays = chequeClearDaysText.toIntOrNull() ?: 7
        val creditDays = when (paymentMode) {
            "UDHAR", "PARTIAL" -> creditDaysText.toIntOrNull() ?: 7
            "CHEQUE" -> chqDays
            else -> 0
        }
        val dueOverrideMs = if (paymentMode == "CHEQUE") {
            billDateMs + chqDays * 24L * 60L * 60L * 1000L
        } else 0L
        val finalNote = if (paymentMode == "CHEQUE") {
            buildString {
                if (chequeNoText.isNotBlank()) append("CHQ #${chequeNoText.trim()}")
                else append("CHEQUE")
                append(" • Clear: ${formatDateOnly(dueOverrideMs)}")
                if (chequeClearedToday) append(" • Cleared")
                if (noteText.isNotBlank()) append(" • $noteText")
            }
        } else noteText
        val splitCash = if (paymentMode == "PARTIAL") (splitCashText.toDoubleOrNull() ?: 0.0) else 0.0
        val splitUpi = if (paymentMode == "PARTIAL") (splitUpiText.toDoubleOrNull() ?: 0.0) else 0.0
        val balanceDue = (netTotal - paidAmt).coerceAtLeast(0.0)
        PremiumBillConfirmDialog(
            isSale = false,
            billNumber = billNumber.ifBlank { nextSuggestedNo },
            partyName = selectedSupplier?.name ?: "Supplier",
            itemCount = cart.size,
            paymentMode = paymentMode,
            totalAmount = netTotal,
            paidAmount = paidAmt,
            balanceDue = balanceDue,
            couponAmount = couponVal,
            onConfirm = {
                showSaveConfirm = false
                onCompletePurchase(
                    billNumber.ifBlank { nextSuggestedNo },
                    billDateMs,
                    creditDays,
                    paymentMode,
                    paidAmt,
                    selectedSupplier,
                    finalNote,
                    splitCash,
                    splitUpi,
                    dueOverrideMs,
                    couponVal,
                    couponNoteText.trim(),
                    activeDraftId
                )
            },
            onDismiss = { showSaveConfirm = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("purchase_screen")
    ) {
        // Clean Stepper Bar + Quick Calculator Trigger
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BillStepIndicator(
                currentStep = currentStep,
                itemCount = cart.size,
                onSelectStep = { targetStep ->
                    if (targetStep == 2 && cart.isEmpty()) return@BillStepIndicator
                    currentStep = targetStep
                },
                modifier = Modifier.weight(1f)
            )
            Surface(
                onClick = onOpenCalculator,
                color = palette.card,
                border = BorderStroke(1.dp, palette.border),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("purchase_calc_btn")
            ) {
                androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.Calculate,
                        contentDescription = tx("Calculator kholo", "Open Calculator"),
                        tint = palette.accentPurple,
                        modifier = Modifier.size(21.dp)
                    )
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
            label = "purchase_step_transition",
            modifier = Modifier.weight(1f)
        ) { step ->
            when (step) {
                // STEP 0: Bill Meta & Compact Supplier Picker
                0 -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (trainingMode) {
                            item {
                                TrainingTipBanner(
                                    visible = true,
                                    text = tx("Step 1: Supplier chunein (tap karke search karein) aur Bill No./Date check karke Next dabayein.", "Step 1: Choose a supplier (tap to search), check bill no./date and tap Next.")
                                )
                            }
                        }

                        item {
                            BillMetaCard(
                                strings = strings,
                                isSale = false,
                                totalBillsCount = purchaseBillsCount,
                                todayBillsCount = todayBillsCount,
                                billNumber = billNumber,
                                onBillNumberChange = { billNumber = it },
                                billDateMs = billDateMs,
                                onAdjustDateDays = { delta ->
                                    billDateMs = (billDateMs + delta * 24L * 60 * 60 * 1000L).coerceAtMost(System.currentTimeMillis())
                                },
                                onPickDate = { picked -> billDateMs = picked.coerceAtMost(System.currentTimeMillis()) },
                                onOpenBillHistory = onOpenBillHistory
                            )
                        }

                        item {
                            CompactPartySelectorCard(
                                title = strings.selectSupplier,
                                createButtonLabel = strings.createSupplier,
                                allowWalkIn = false,
                                selectedParty = selectedSupplier,
                                isSupplierMode = true,
                                partyCount = suppliers.size,
                                onOpenPicker = { showPartyPicker = true },
                                onCreateNewParty = onOpenCreateSupplier,
                                showBalance = false
                            )
                        }

                        item {
                            val ss = selectedSupplier
                            if (ss == null) {
                                QuickPartyChips(parties = suppliers, transactions = allTxns, isSale = false, onPick = { onSelectSupplierId(it.id) })
                            } else {
                                PartyKhataSnapshot(
                                    party = ss,
                                    transactions = allTxns,
                                    entries = khataEntries,
                                    products = products,
                                    isSale = false,
                                    onRepeatLastBill = { lines ->
                                        lines.forEach { (prod, lvl, qty) -> onAddToCart(prod, lvl, qty) }
                                        currentStep = 1
                                    }
                                )
                            }
                        }

                        if (drafts.isNotEmpty()) {
                            item {
                                OutlinedButton(
                                    onClick = { showDraftsDialog = true },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, palette.accentPurple.copy(alpha = 0.55f)),
                                    modifier = Modifier.fillMaxWidth().testTag("purchase_open_drafts_btn")
                                ) {
                                    Icon(Icons.Default.Drafts, contentDescription = "Open Drafts", tint = palette.accentPurple, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Saved Drafts (${drafts.size}) • Resume Bill", fontWeight = FontWeight.ExtraBold, color = palette.accentPurple)
                                }
                            }
                        }

                        item {
                            Button(
                                onClick = {
                                    if (selectedSupplier == null) {
                                        showPartyPicker = true
                                    } else {
                                        currentStep = 1
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.accentPurple,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("purchase_next_to_items")
                            ) {
                                Text(
                                    text = if (selectedSupplier == null) "Choose Supplier First" else tx("Aage: Maal jodo", "Next: Add Items"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Spacer(Modifier.width(8.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                // STEP 1: Keyboard-Safe Pinned Search + Instant Matches + Cart Summary
                1 -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Keyboard-Safe Full-Screen Product Picker Trigger
                        Surface(
                            color = palette.card,
                            border = BorderStroke(1.dp, palette.border),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    onClick = { showProductPicker = true },
                                    color = palette.cardMuted,
                                    border = BorderStroke(1.dp, palette.accentPurple.copy(alpha = 0.25f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp)
                                        .testTag("bill_item_search")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(Icons.Default.Search, contentDescription = null, tint = palette.accentPurple)
                                        Text(
                                            text = if (itemQuery.isBlank()) "Search ${products.size} items by name, #code..." else itemQuery,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (itemQuery.isBlank()) palette.textSecondary else palette.textPrimary,
                                            fontWeight = if (itemQuery.isBlank()) FontWeight.Medium else FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                                OutlinedButton(
                                    onClick = { showScanner = true },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier.size(52.dp)
                                ) {
                                    Icon(Icons.Default.QrCodeScanner, contentDescription = strings.scanBarcode, tint = palette.accentPurple)
                                }
                                Button(
                                    onClick = onOpenCreateProduct,
                                    colors = ButtonDefaults.buttonColors(containerColor = FintechIndigo, contentColor = Color.White),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier
                                        .size(52.dp)
                                        .testTag("purchase_create_item_button")
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "New Item")
                                }
                            }
                        }

                        // Scrollable area directly above keyboard
                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item(key = "matches_header") {
                                Text(
                                    text = if (itemQuery.isBlank()) "QUICK PICK ITEMS (TAP TO ADD)" else "MATCHING PRODUCTS (${matchingProducts.size})",
                                    style = CredOverlineStyle,
                                    color = palette.textSecondary
                                )
                            }

                            if (matchingProducts.isEmpty()) {
                                item(key = "no_matches") {
                                    Surface(
                                        color = palette.cardMuted,
                                        border = BorderStroke(1.dp, palette.border),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "No product for \"$itemQuery\".",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = palette.textSecondary,
                                                modifier = Modifier.weight(1f)
                                            )
                                            OutlinedButton(onClick = onOpenCreateProduct) {
                                                Text("+ Create New", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            } else {
                                items(matchingProducts.take(10), key = { "match_${it.id}" }) { prod ->
                                    val lvl = prod.highestLevel()
                                    val rate = prod.effectiveCpForLevel(lvl)
                                    Surface(
                                        onClick = { quickAddProduct = prod },
                                        color = palette.card,
                                        border = BorderStroke(1.dp, palette.border),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            CredCircleTextBadge(
                                                text = if (prod.itemCode > 0) "#${prod.itemCode}" else prod.name.take(2).uppercase(),
                                                size = 36.dp
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = prod.name,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = palette.textPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "Stock: ${prod.formattedStockSummary(improvizedMode)} • CP ₹${rate.toInt()}/${prod.unitName(lvl)}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = palette.textSecondary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Surface(
                                                color = palette.accentPurple,
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text(
                                                    text = "+ ADD",
                                                    style = CredOverlineStyle,
                                                    color = Color.White,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (cart.isNotEmpty() && itemQuery.isBlank()) {
                                item(key = "added_header") {
                                    val palette = LocalIbmsPalette.current
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "ADDED TO PURCHASE BILL (${cart.size})",
                                        style = CredOverlineStyle,
                                        color = palette.accentPurple
                                    )
                                }
                                itemsIndexed(cart, key = { idx, line -> "cart_${idx}_${line.product.id}_${line.unitLevel}" }) { idx, line ->
                                    val palette = LocalIbmsPalette.current
                                    val isStagedNew = line.product.id.startsWith("staged_")
                                    CredElevatedCard(
                                        borderColor = if (isStagedNew) AuroraPink.copy(alpha = 0.45f) else palette.border,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                                    Surface(
                                                        color = AuroraPurple.copy(alpha = 0.14f),
                                                        shape = RoundedCornerShape(7.dp)
                                                    ) {
                                                        Text(
                                                            text = "#${(idx + 1).toString().padStart(2, '0')}",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.Black,
                                                            color = palette.accentPurple,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                                        )
                                                    }
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                        ) {
                                                            Text(
                                                                text = line.product.name,
                                                                style = MaterialTheme.typography.labelLarge,
                                                                fontWeight = FontWeight.ExtraBold,
                                                                color = palette.textPrimary,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis,
                                                                modifier = Modifier.weight(1f, fill = false)
                                                            )
                                                            if (isStagedNew) {
                                                                Surface(
                                                                    color = AuroraPink.copy(alpha = 0.16f),
                                                                    shape = RoundedCornerShape(6.dp)
                                                                ) {
                                                                    Text(
                                                                        "NEW • SAVES WITH BILL",
                                                                        style = CredOverlineStyle.copy(fontSize = 8.sp),
                                                                        color = palette.accentPink,
                                                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                                                    )
                                                                }
                                                            }
                                                        }
                                                        Text(
                                                            text = line.rateCaption(false) { formatInr(it) },
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = palette.textSecondary
                                                        )
                                                    }
                                                }
                                                IconButton(onClick = { onRemoveCartItem(idx) }, modifier = Modifier.size(30.dp)) {
                                                    Icon(Icons.Default.Close, contentDescription = tx("Hatao", "Remove"), tint = LossCrimson, modifier = Modifier.size(16.dp))
                                                }
                                            }
                                            // Inline tappable unit chips
                                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                items(line.product.displayLevels(improvizedMode)) { lvl ->
                                                    val rateAtLvl = line.product.effectiveCpForLevel(lvl)
                                                    FilterChip(
                                                        selected = line.unitLevel == lvl,
                                                        onClick = {
                                                            onUpdateCartItem(idx, lvl, line.quantity, null, null)
                                                        },
                                                        label = {
                                                            Text(
                                                                text = "${line.product.unitName(lvl)} (₹${rateAtLvl.toInt()})",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                fontWeight = FontWeight.Bold
                                                            )
                                                        },
                                                        colors = FilterChipDefaults.filterChipColors(
                                                            selectedContainerColor = AuroraPurple,
                                                            selectedLabelColor = NeoOnAccent,
                                                            containerColor = palette.cardMuted,
                                                            labelColor = palette.textPrimary
                                                        ),
                                                        modifier = Modifier.testTag("purchase_cart_unit_${idx}_${lvl.levelNumber}")
                                                    )
                                                }
                                            }
                                            // Inline - / Tappable Qty / + Stepper & Line Total
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    OutlinedButton(
                                                        onClick = {
                                                            onUpdateCartItem(idx, line.unitLevel, line.quantity - 1L, line.customUnitPrice, line.customRateText)
                                                        },
                                                        contentPadding = PaddingValues(0.dp),
                                                        shape = RoundedCornerShape(9.dp),
                                                        modifier = Modifier.size(34.dp).testTag("purchase_step1_dec_$idx")
                                                    ) {
                                                        Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                                                    }
                                                    Surface(
                                                        onClick = { editingCartQtyIndex = idx },
                                                        color = palette.cardMuted,
                                                        border = BorderStroke(1.dp, palette.border),
                                                        shape = RoundedCornerShape(9.dp),
                                                        modifier = Modifier.testTag("purchase_cart_qty_tap_$idx")
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                        ) {
                                                            Text(
                                                                text = line.formattedQtyDisplay(),
                                                                style = MaterialTheme.typography.titleSmall,
                                                                fontWeight = FontWeight.Black,
                                                                color = palette.textPrimary
                                                            )
                                                            Icon(
                                                                Icons.Default.Edit,
                                                                contentDescription = "Edit quantity",
                                                                tint = palette.accentPurple,
                                                                modifier = Modifier.size(13.dp)
                                                            )
                                                        }
                                                    }
                                                    OutlinedButton(
                                                        onClick = {
                                                            onUpdateCartItem(idx, line.unitLevel, line.quantity + 1L, line.customUnitPrice, line.customRateText)
                                                        },
                                                        contentPadding = PaddingValues(0.dp),
                                                        shape = RoundedCornerShape(9.dp),
                                                        modifier = Modifier.size(34.dp).testTag("purchase_step1_inc_$idx")
                                                    ) {
                                                        Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                                                    }
                                                }
                                                Text(
                                                    text = formatInr(line.lineTotalPurchase),
                                                    style = CredMonoMediumStyle,
                                                    fontWeight = FontWeight.Black,
                                                    color = palette.accentPurple
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Pinned Bottom Summary Footer
                        HorizontalDivider(
                            thickness = if (cart.isNotEmpty()) 1.5.dp else 1.dp,
                            color = if (cart.isNotEmpty()) palette.mintInk.copy(alpha = 0.45f) else palette.border
                        )
                        Surface(
                            color = if (cart.isNotEmpty()) palette.card else palette.cardMuted,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "${cart.size} ITEM${if (cart.size == 1) "" else "S"} IN CART",
                                        style = CredOverlineStyle,
                                        color = if (cart.isNotEmpty()) palette.mintInk else palette.textSecondary
                                    )
                                    Text(
                                        text = formatInr(grandTotal),
                                        style = CredMonoMediumStyle,
                                        color = palette.textPrimary
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = { currentStep = 0 },
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text(tx("Peeche", "Back"), fontWeight = FontWeight.Bold)
                                    }
                                    Button(
                                        onClick = { currentStep = 2 },
                                        enabled = cart.isNotEmpty(),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = palette.accentPurple,
                                            contentColor = if (palette.isDark) Color(0xFF07231A) else Color.White
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.testTag("purchase_next_to_payment")
                                    ) {
                                        Text("Payment", fontWeight = FontWeight.ExtraBold)
                                        Spacer(Modifier.width(4.dp))
                                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                // STEP 2: Review Voucher Sheet & Payment Settlement
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (cart.isEmpty()) {
                            item {
                                CredElevatedCard(elevation = 4.dp, modifier = Modifier.fillMaxWidth()) {
                                    Column(
                                        modifier = Modifier.padding(18.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = strings.emptyCartMessage,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = palette.textSecondary
                                        )
                                        OutlinedButton(onClick = { currentStep = 1 }) {
                                            Text(tx("Wapas maal jodo", "Back to Add Items"), fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        } else {
                            item {
                                val previewPaid = if (paymentMode == "PARTIAL") {
                                    (splitCashText.toDoubleOrNull() ?: 0.0) + (splitUpiText.toDoubleOrNull() ?: 0.0)
                                } else {
                                    paidNowText.toDoubleOrNull()
                                }
                                CredBillPaperCard(
                                    strings = strings,
                                    profile = profile,
                                    isSale = false,
                                    isBoss = isBoss,
                                    billNumber = billNumber.ifBlank { nextSuggestedNo },
                                    billDateMs = billDateMs,
                                    party = selectedSupplier,
                                    cart = cart,
                                    improvizedMode = improvizedMode,
                                    paymentMode = paymentMode,
                                    couponAmount = couponVal,
                                    couponNote = couponNoteText.trim(),
                                    paidAmount = previewPaid,
                                    onChangeLevel = { idx, newLvl -> onUpdateCartItem(idx, newLvl, cart[idx].quantity, null, null) },
                                    onChangeQty = { idx, newQty ->
                                        onUpdateCartItem(idx, cart[idx].unitLevel, newQty, cart[idx].customUnitPrice, cart[idx].customRateText)
                                    },
                                    onChangeCustomRate = { idx, rate, rateText ->
                                        onUpdateCartItem(idx, cart[idx].unitLevel, cart[idx].quantity, rate, rateText)
                                    },
                                    onRemove = { idx -> onRemoveCartItem(idx) }
                                )
                            }

                            item {
                                PaymentSettlementCard(
                                    strings = strings,
                                    isSale = false,
                                    grandTotal = grandTotal,
                                    paymentMode = paymentMode,
                                    onSelectPaymentMode = { paymentMode = it },
                                    creditDaysText = creditDaysText,
                                    onCreditDaysChange = { creditDaysText = it },
                                    paidNowText = paidNowText,
                                    onPaidNowChange = { paidNowText = it },
                                    noteText = noteText,
                                    onNoteChange = { noteText = it },
                                    billDateMs = billDateMs,
                                    isSaving = isSaving,
                                    canSubmit = cart.isNotEmpty() && selectedSupplier != null,
                                    submitLabel = if (selectedSupplier == null) strings.selectSupplier else strings.savePurchaseBill,
                                    onSubmit = { showSaveConfirm = true },
                                    splitCashText = splitCashText,
                                    onSplitCashChange = { splitCashText = it },
                                    splitUpiText = splitUpiText,
                                    onSplitUpiChange = { splitUpiText = it },
                                    chequeNoText = chequeNoText,
                                    onChequeNoChange = { chequeNoText = it },
                                    chequeClearDaysText = chequeClearDaysText,
                                    onChequeClearDaysChange = { chequeClearDaysText = it },
                                    chequeClearedToday = chequeClearedToday,
                                    onChequeClearedTodayChange = { chequeClearedToday = it },
                                    couponAmountText = couponAmountText,
                                    onCouponAmountChange = { couponAmountText = it },
                                    couponNoteText = couponNoteText,
                                    onCouponNoteChange = { couponNoteText = it },
                                    hasParty = selectedSupplier != null,
                                    previousOwed = selectedSupplier?.let { sp ->
                                        com.example.ui.util.KhataLedger.position(sp, allTxns.filter { it.partyId == sp.id && it.type == "PURCHASE" }, khataEntries.filter { it.partyId == sp.id }).owedNow
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
