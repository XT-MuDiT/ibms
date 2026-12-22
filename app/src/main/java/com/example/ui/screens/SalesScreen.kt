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
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Drafts
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BusinessProfile
import com.example.data.model.BusinessTransaction
import com.example.data.model.CartLineItem
import com.example.data.model.CounterBillDraft
import com.example.data.model.KhataEntry
import com.example.data.model.KhataParty
import com.example.data.model.Product
import com.example.data.model.StaffMember
import com.example.data.model.UnitLevel
import com.example.ui.components.BarcodeScannerScreen
import com.example.ui.components.CredElevatedCard
import com.example.ui.components.KeyboardSafeProductPickerOverlay
import com.example.ui.components.PremiumBillConfirmDialog
import com.example.ui.components.SwipeToRevealProfitRow
import com.example.ui.components.TrainingTipBanner
import com.example.ui.localization.Strings
import com.example.ui.theme.AuroraEmerald
import com.example.ui.theme.AuroraPurple
import com.example.ui.theme.CredMonoMediumStyle
import com.example.ui.theme.CredOverlineStyle
import com.example.ui.theme.FintechEmerald
import com.example.ui.theme.FintechEmeraldInk
import com.example.ui.theme.FintechEmeraldTint
import com.example.ui.theme.FintechIndigo
import com.example.ui.theme.FintechIndigoInk
import com.example.ui.theme.FintechIndigoTint
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.LossCrimson
import com.example.ui.theme.LossCrimsonBg
import com.example.ui.util.HardwareBarcodeBus
import com.example.ui.util.SuccessSoundPlayer
import com.example.ui.util.UpiPaymentQrDialog
import com.example.ui.util.formatInr
import com.example.ui.viewmodel.UiState
import java.util.Calendar
import java.util.Locale

@Composable
fun SalesScreen(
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
    selectedCustomerId: String?,
    khataEntries: List<KhataEntry> = emptyList(),
    staffList: List<StaffMember> = emptyList(),
    drafts: List<CounterBillDraft> = emptyList(),
    onResumeDraft: ((CounterBillDraft) -> Boolean)? = null,
    onDeleteDraft: ((String) -> Unit)? = null,
    onSaveDraftAndExit: ((party: KhataParty?, note: String, existingDraftId: String?) -> Unit)? = null,
    onSelectCustomerId: (String?) -> Unit,
    onOpenCreateCustomer: () -> Unit,
    onOpenBillHistory: () -> Unit,
    onOpenUpiCollections: (() -> Unit)? = null,
    onOpenCalculator: () -> Unit = {},
    onVerifyBossPin: (String) -> Boolean,
    onAddToCart: (Product, UnitLevel, Long) -> Unit,
    onUpdateCartItem: (Int, UnitLevel, Long, Double?, String?) -> Unit,
    onRemoveCartItem: (Int) -> Unit,
    onCompleteSale: (
        billNumber: String,
        billDateMs: Long,
        creditDays: Int,
        paymentMode: String,
        paidAmount: Double,
        party: KhataParty?,
        note: String,
        upiCollectionMeta: UpiCollectionDraft?,
        splitCashAmount: Double,
        splitUpiAmount: Double,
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
    val customers = ((partiesState as? UiState.Success)?.data ?: emptyList()).filter { it.partyType == "CUSTOMER" }
    val allTxns = (transactionsState as? UiState.Success)?.data ?: emptyList()
    val saleTxns = remember(allTxns) { allTxns.filter { it.type == "SALE" } }
    val saleBillsCount = saleTxns.size

    val todayBillsCount = remember(saleTxns) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startMs = cal.timeInMillis
        saleTxns.count { it.effectiveBillDateMs() >= startMs }
    }

    val maxParsedSeq = remember(saleTxns) {
        saleTxns.mapNotNull { txn ->
            Regex("(\\d+)$").find(txn.billNumber.trim())?.groupValues?.getOrNull(1)?.toLongOrNull()
        }.maxOrNull() ?: 0L
    }
    val nextSeq = maxOf(profile?.billCounterSale ?: 1L, maxParsedSeq + 1L)
    val nextSuggestedNo = "INV-${nextSeq.toString().padStart(3, '0')}"

    var currentStep by remember { mutableIntStateOf(0) }
    var billNumber by remember { mutableStateOf(nextSuggestedNo) }
    var billNumberTyped by remember { mutableStateOf(false) }
    val usedBillNumbers = remember(saleTxns) { saleTxns.map { it.billNumber.trim().lowercase() }.toHashSet() }
    val billNumberTaken = billNumber.trim().lowercase() in usedBillNumbers
    LaunchedEffect(nextSuggestedNo, cart.isEmpty()) {
        if (cart.isEmpty()) {
            billNumber = nextSuggestedNo
            billNumberTyped = false
        }
    }
    // A number that got used meanwhile (e.g. by a staff phone) is replaced, unless the user typed it.
    LaunchedEffect(billNumberTaken, nextSuggestedNo) {
        if (billNumberTaken && !billNumberTyped) billNumber = nextSuggestedNo
    }

    var billDateMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var itemQuery by remember { mutableStateOf("") }
    var showProductPicker by remember { mutableStateOf(false) }
    var showScanner by remember { mutableStateOf(false) }
    var showSaveConfirm by remember { mutableStateOf(false) }
    var showUpiQrDialog by remember { mutableStateOf(false) }
    var showPartyPicker by remember { mutableStateOf(false) }
    var quickAddProduct by remember { mutableStateOf<Product?>(null) }
    var editingCartQtyIndex by remember { mutableStateOf<Int?>(null) }
    val hasBossPin = !profile?.bossPin.isNullOrBlank()
    var step1IntelUnlocked by remember(hasBossPin) { mutableStateOf(!hasBossPin) }
    var showStep1PinDialog by remember { mutableStateOf(false) }
    var step1PinInput by remember { mutableStateOf("") }
    var step1PinError by remember { mutableStateOf<String?>(null) }

    var paymentMode by remember { mutableStateOf("CASH") }
    var creditDaysText by remember { mutableStateOf("7") }
    var paidNowText by remember { mutableStateOf("") }
    var splitCashText by remember { mutableStateOf("") }
    var splitUpiText by remember { mutableStateOf("") }
    var couponAmountText by remember { mutableStateOf("") }
    var couponNoteText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    var verifiedUpiDraft by remember { mutableStateOf<UpiCollectionDraft?>(null) }
    var quickCodeInput by remember { mutableStateOf("") }
    var scanBannerMessage by remember { mutableStateOf<String?>(null) }
    var selectedCategoryChip by remember { mutableStateOf("High Selling") }
    var activeDraftId by remember { mutableStateOf<String?>(null) }
    var showDraftsDialog by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current

    val cartPiecesByProduct = remember(cart) {
        cart.groupBy { it.product.id }.mapValues { (_, list) -> list.sumOf { it.totalPieces } }
    }
    val hasOverStockError = remember(cartPiecesByProduct, products) {
        cartPiecesByProduct.any { (pid, qty) ->
            val p = products.firstOrNull { it.id == pid } ?: return@any false
            qty > p.stockTotalPieces
        }
    }

    val selectedCustomer = customers.firstOrNull { it.id == selectedCustomerId }
    val linkedStaff = remember(selectedCustomer, staffList) {
        val c = selectedCustomer ?: return@remember null
        staffList.firstOrNull { it.linkedPartyId.isNotBlank() && it.linkedPartyId == c.id }
            ?: if (c.name.startsWith("Staff:", ignoreCase = true)) {
                val staffNamePart = c.name.removePrefix("Staff:").trim()
                staffList.firstOrNull { it.name.equals(staffNamePart, ignoreCase = true) }
            } else null
    }
    val isStaffLinkedCustomer = linkedStaff != null ||
        selectedCustomer?.name?.startsWith("Staff:", ignoreCase = true) == true

    LaunchedEffect(selectedCustomerId, isStaffLinkedCustomer) {
        if (isStaffLinkedCustomer) {
            paymentMode = "UDHAR"
            paidNowText = "0"
            splitCashText = ""
            splitUpiText = ""
        }
    }

    val grandTotal = remember(cart) { cart.sumOf { it.lineTotalSale } }
    val couponVal = remember(couponAmountText, grandTotal) {
        couponAmountText.toDoubleOrNull()?.coerceIn(0.0, grandTotal) ?: 0.0
    }
    val netTotal = (grandTotal - couponVal).coerceAtLeast(0.0)
    LaunchedEffect(paymentMode, netTotal) {
        paidNowText = when (paymentMode) {
            "CASH", "CHEQUE", "MONEY_TRANSFER", "UPI" -> if (netTotal > 0) netTotal.toLong().toString() else ""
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

    // Reset back to Step 0 cleanly after saving a bill
    var prevCartSize by remember { mutableIntStateOf(cart.size) }
    LaunchedEffect(cart.size) {
        if (cart.isEmpty()) {
            verifiedUpiDraft = null
            activeDraftId = null
            couponAmountText = ""
            couponNoteText = ""
        }
        if (prevCartSize > 0 && cart.isEmpty() && currentStep == 2) {
            currentStep = 0
        }
        prevCartSize = cart.size
    }

    fun addSingleUnitFromFastPos(prod: Product, sourceLabel: String) {
        val inCart = cartPiecesByProduct[prod.id] ?: 0L
        val targetLvl = prod.saleDefaultLevelFitting(prod.stockTotalPieces - inCart)
        val perUnit = prod.piecesInLevel(targetLvl).coerceAtLeast(1L)
        if (inCart + perUnit <= prod.stockTotalPieces) {
            onAddToCart(prod, targetLvl, 1L)
            SuccessSoundPlayer.playScanBeep()
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            scanBannerMessage = "Added +1 ${prod.unitName(targetLvl)} ${prod.name} ($sourceLabel)"
        } else {
            scanBannerMessage = tx("${prod.name} ka stock khatam", "Stock limit reached for ${prod.name}")
        }
    }

    fun submitQuickCode() {
        val code = quickCodeInput.trim()
        if (code.isBlank()) return
        val exact = products.firstOrNull {
            it.itemCode.toString() == code || it.barcode.equals(code, ignoreCase = true)
        }
        if (exact != null) {
            addSingleUnitFromFastPos(exact, "#$code")
            quickCodeInput = ""
            itemQuery = ""
        } else {
            itemQuery = code
            scanBannerMessage = "Showing search matches for \"$code\""
        }
    }

    val latestProducts by rememberUpdatedState(products)
    val latestCartPieces by rememberUpdatedState(cartPiecesByProduct)
    val latestImprovized by rememberUpdatedState(improvizedMode)
    LaunchedEffect(Unit) {
        HardwareBarcodeBus.scans.collect { scannedCode ->
            val match = latestProducts.firstOrNull {
                it.barcode.equals(scannedCode, ignoreCase = true) ||
                    it.itemCode.toString() == scannedCode
            }
            if (match != null) {
                val inCart = latestCartPieces[match.id] ?: 0L
                val targetLvl = match.saleDefaultLevelFitting(match.stockTotalPieces - inCart)
                val perUnit = match.piecesInLevel(targetLvl).coerceAtLeast(1L)
                if (inCart + perUnit <= match.stockTotalPieces) {
                    onAddToCart(match, targetLvl, 1L)
                    SuccessSoundPlayer.playScanBeep()
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    scanBannerMessage = "Scanner +1 ${match.unitName(targetLvl)} ${match.name}"
                } else {
                    scanBannerMessage = tx("${match.name} ka stock khatam", "Stock limit reached for ${match.name}")
                }
                if (currentStep == 0) currentStep = 1
            } else {
                itemQuery = scannedCode
                scanBannerMessage = "Scanned \"$scannedCode\" — tap item or create new"
                if (currentStep == 0) currentStep = 1
            }
        }
    }

    BackHandler(enabled = currentStep > 0 || (cart.isNotEmpty() && onSaveDraftAndExit != null)) {
        if (currentStep > 0) {
            currentStep--
        } else if (cart.isNotEmpty() && onSaveDraftAndExit != null) {
            onSaveDraftAndExit(selectedCustomer, noteText, activeDraftId)
        }
    }

    val categoryOptions = remember(products) {
        val cats = products.mapNotNull { it.category.trim().takeIf(String::isNotBlank) }
            .distinct()
            .sorted()
        listOf("High Selling", "All") + cats
    }

    val matchingProducts = remember(products, itemQuery, selectedCategoryChip) {
        val q = itemQuery.trim()
        if (q.isNotBlank()) {
            products.filter {
                it.name.contains(q, ignoreCase = true) ||
                    it.category.contains(q, ignoreCase = true) ||
                    it.itemCode.toString() == q ||
                    it.barcode.equals(q, ignoreCase = true) ||
                    it.sku.contains(q, ignoreCase = true)
            }
        } else {
            when (selectedCategoryChip) {
                "High Selling" -> products.sortedWith(
                    compareByDescending<Product> { it.totalSoldPieces }
                        .thenByDescending { if (it.stockTotalPieces > 0L) 1 else 0 }
                        .thenBy { if (it.itemCode > 0L) it.itemCode else Long.MAX_VALUE }
                )
                "All" -> products.sortedBy { if (it.itemCode > 0L) it.itemCode else Long.MAX_VALUE }
                else -> products.filter { it.category.equals(selectedCategoryChip, ignoreCase = true) }
                    .sortedBy { if (it.itemCode > 0L) it.itemCode else Long.MAX_VALUE }
            }
        }
    }

    if (showDraftsDialog) {
        DraftsBottomSheetDialog(
            drafts = drafts,
            isSale = true,
            onResumeDraft = { draft ->
                val ok = onResumeDraft?.invoke(draft) == true
                if (ok) {
                    activeDraftId = draft.id
                    noteText = draft.note
                    onSelectCustomerId(draft.partyId.takeIf { it.isNotBlank() })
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
        isSale = true,
        products = products,
        initialQuery = itemQuery,
        onSelectProduct = { prod ->
            quickAddProduct = prod
        },
        onOpenScanner = { showScanner = true },
        onCreateNewProduct = null,
        onDismiss = { showProductPicker = false }
    )

    if (showScanner) {
        BarcodeScannerScreen(
            title = strings.scanBarcode,
            onBarcodeDetected = { code ->
                showScanner = false
                val exact = products.firstOrNull { it.barcode.equals(code, ignoreCase = true) }
                if (exact != null) {
                    addSingleUnitFromFastPos(exact, "Camera")
                } else {
                    itemQuery = code
                    scanBannerMessage = "Scanned \"$code\" — showing matches"
                }
            },
            onBack = { showScanner = false }
        )
        return
    }

    if (showPartyPicker) {
        NeoPartyPickerDialog(
            isSupplierMode = false,
            allowWalkIn = true,
            parties = customers,
            transactions = allTxns,
            selectedParty = selectedCustomer,
            partyTags = partyTags,
            categories = partyCategories,
            onSetPartyTags = onSetPartyTags,
            onSetCategories = onSetPartyCategories,
            onSelectParty = { onSelectCustomerId(it?.id) },
            onCreateNewParty = onOpenCreateCustomer,
            onDismiss = { showPartyPicker = false }
        )
    }

    editingCartQtyIndex?.let { idx ->
        val targetLine = cart.getOrNull(idx)
        if (targetLine != null) {
            val otherPieces = (cartPiecesByProduct[targetLine.product.id] ?: 0L) - targetLine.totalPieces
            val perUnit = targetLine.product.piecesInLevel(targetLine.unitLevel).coerceAtLeast(1L)
            val maxQtyAllowed = ((targetLine.product.stockTotalPieces - otherPieces).coerceAtLeast(0L) / perUnit).coerceAtLeast(1L)
            DirectQuantityEditDialog(
                title = targetLine.product.name,
                unitName = targetLine.unitName,
                currentQty = targetLine.quantity,
                maxQtyOrNull = maxQtyAllowed,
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
            isSale = true,
            alreadyInCartPieces = cartPiecesByProduct[target.id] ?: 0L,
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

    if (showStep1PinDialog) {
        val palette = LocalIbmsPalette.current
        AlertDialog(
            onDismissRequest = {
                showStep1PinDialog = false
                step1PinInput = ""
                step1PinError = null
            },
            containerColor = palette.card,
            icon = { Icon(Icons.Default.Lock, contentDescription = null, tint = AuroraPurple) },
            title = {
                Text("Enter Boss Security PIN", fontWeight = FontWeight.ExtraBold, color = palette.textPrimary)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Enter 4-digit Boss PIN to unlock Cost Price & Profit swipe reveal on Sales items.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                    OutlinedTextField(
                        value = step1PinInput,
                        onValueChange = { step1PinInput = it.filter(Char::isDigit).take(8); step1PinError = null },
                        label = { Text("Boss PIN") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("sales_step1_pin_input")
                    )
                    if (!step1PinError.isNullOrBlank()) {
                        Text(step1PinError!!, style = MaterialTheme.typography.labelSmall, color = LossCrimson)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (onVerifyBossPin(step1PinInput)) {
                            step1IntelUnlocked = true
                            showStep1PinDialog = false
                            step1PinInput = ""
                            step1PinError = null
                        } else {
                            step1PinError = "Incorrect Boss PIN. Check PIN in Settings → Security."
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AuroraPurple, contentColor = Color.White),
                    modifier = Modifier.testTag("sales_step1_pin_unlock_btn")
                ) {
                    Text("Unlock", fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showStep1PinDialog = false
                        step1PinInput = ""
                        step1PinError = null
                    }
                ) {
                    Text(strings.cancel)
                }
            }
        )
    }

    if (showSaveConfirm) {
        val splitCashAmt = if (paymentMode == "PARTIAL") (splitCashText.toDoubleOrNull() ?: 0.0) else 0.0
        val splitUpiAmt = if (paymentMode == "PARTIAL") (splitUpiText.toDoubleOrNull() ?: 0.0) else 0.0
        val paidAmt = if (paymentMode == "PARTIAL") (splitCashAmt + splitUpiAmt) else (paidNowText.toDoubleOrNull() ?: 0.0)
        val creditDays = if (paymentMode == "UDHAR" || paymentMode == "PARTIAL") {
            creditDaysText.toIntOrNull() ?: 7
        } else 0
        val balanceDue = (netTotal - paidAmt).coerceAtLeast(0.0)
        PremiumBillConfirmDialog(
            isSale = true,
            billNumber = billNumber.ifBlank { nextSuggestedNo },
            partyName = selectedCustomer?.name ?: tx("Walk-in (nakad)", "Walk-in Cash"),
            itemCount = cart.size,
            paymentMode = paymentMode,
            totalAmount = netTotal,
            paidAmount = paidAmt,
            balanceDue = balanceDue,
            couponAmount = couponVal,
            onConfirm = {
                showSaveConfirm = false
                onCompleteSale(
                    billNumber.ifBlank { nextSuggestedNo },
                    billDateMs,
                    creditDays,
                    paymentMode,
                    paidAmt,
                    selectedCustomer,
                    noteText,
                    verifiedUpiDraft,
                    splitCashAmt,
                    splitUpiAmt,
                    couponVal,
                    couponNoteText.trim(),
                    activeDraftId
                )
            },
            onDismiss = { showSaveConfirm = false }
        )
    }

    if (showUpiQrDialog && netTotal > 0.5) {
        val cashPortion = if (paymentMode == "PARTIAL") (splitCashText.toDoubleOrNull() ?: 0.0) else 0.0
        val explicitSplitUpi = if (paymentMode == "PARTIAL") (splitUpiText.toDoubleOrNull() ?: 0.0) else 0.0
        val isSplitFlow = paymentMode == "PARTIAL" && (cashPortion > 0.5 || explicitSplitUpi > 0.5)
        val qrAmountToCollect = when {
            explicitSplitUpi > 0.5 -> explicitSplitUpi
            cashPortion > 0.5 && cashPortion < (netTotal - 0.5) -> (netTotal - cashPortion)
            else -> netTotal
        }

        UpiPaymentQrDialog(
            upiId = profile?.upiId.orEmpty(),
            shopName = profile?.businessName.orEmpty(),
            qrAmount = qrAmountToCollect,
            totalBillAmount = netTotal,
            cashPaidAmount = cashPortion,
            billNumber = billNumber.ifBlank { nextSuggestedNo },
            onMarkPaidAndClose = { _, _, _ -> showUpiQrDialog = false },
            onCustomAmountPaidAndClose = { confirmedAmt, sourceApp, verificationMode, referenceNote ->
                verifiedUpiDraft = UpiCollectionDraft(
                    amount = confirmedAmt,
                    sourceApp = sourceApp,
                    verificationMode = verificationMode,
                    referenceNote = referenceNote
                )
                val formattedQr = if (confirmedAmt % 1.0 == 0.0) confirmedAmt.toLong().toString()
                else String.format(Locale.US, "%.2f", confirmedAmt)
                if (isSplitFlow || confirmedAmt < netTotal - 0.5) {
                    paymentMode = "PARTIAL"
                    splitUpiText = formattedQr
                    val totalPaidNow = cashPortion + confirmedAmt
                    paidNowText = if (totalPaidNow % 1.0 == 0.0) totalPaidNow.toLong().toString()
                    else String.format(Locale.US, "%.2f", totalPaidNow)
                    val splitTag = if (cashPortion > 0.5) {
                        "Split: Cash ${formatInr(cashPortion)} + UPI ${formatInr(confirmedAmt)}"
                    } else {
                        "Custom UPI QR ${formatInr(confirmedAmt)}"
                    }
                    if (!noteText.contains("Split:") && !noteText.contains("Custom UPI QR")) {
                        noteText = if (noteText.isBlank()) splitTag else "$noteText • $splitTag"
                    }
                } else {
                    paidNowText = formattedQr
                    paymentMode = "UPI"
                }
                showUpiQrDialog = false
            },
            onDismiss = { showUpiQrDialog = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("sales_screen")
    ) {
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
                    .testTag("sales_calc_btn")
            ) {
                Box(contentAlignment = Alignment.Center) {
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
            label = "sales_step_transition",
            modifier = Modifier.weight(1f)
        ) { step ->
            when (step) {
                // STEP 0: Invoice Meta & Compact Customer Picker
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
                                    text = "Step 1: Walk-in Cash rakhein ya Customer par tap karke search karein, phir Next: Add Items dabayein."
                                )
                            }
                        }

                        item {
                            BillMetaCard(
                                strings = strings,
                                isSale = true,
                                totalBillsCount = saleBillsCount,
                                todayBillsCount = todayBillsCount,
                                billNumber = billNumber,
                                onBillNumberChange = { billNumber = it; billNumberTyped = true },
                                billDateMs = billDateMs,
                                onAdjustDateDays = { delta ->
                                    billDateMs = (billDateMs + delta * 24L * 60 * 60 * 1000L).coerceAtMost(System.currentTimeMillis())
                                },
                                billNumberError = if (billNumberTaken) com.example.ui.util.tx("Ye bill number pehle use ho chuka hai", "This bill number is already used") else null,
                                onUseSuggestedNumber = { billNumber = nextSuggestedNo; billNumberTyped = false },
                                onPickDate = { picked -> billDateMs = picked.coerceAtMost(System.currentTimeMillis()) },
                                onOpenBillHistory = onOpenBillHistory
                            )
                        }

                        item {
                            CompactPartySelectorCard(
                                title = strings.selectCustomer,
                                createButtonLabel = strings.createCustomer,
                                allowWalkIn = true,
                                selectedParty = selectedCustomer,
                                isSupplierMode = false,
                                partyCount = customers.size,
                                onOpenPicker = { showPartyPicker = true },
                                onCreateNewParty = onOpenCreateCustomer,
                                showBalance = false
                            )
                        }

                        item {
                            val sc = selectedCustomer
                            if (sc == null) {
                                QuickPartyChips(parties = customers, transactions = allTxns, isSale = true, onPick = { onSelectCustomerId(it.id) })
                            } else {
                                PartyKhataSnapshot(
                                    party = sc,
                                    transactions = allTxns,
                                    entries = khataEntries,
                                    products = products,
                                    isSale = true,
                                    onRepeatLastBill = { lines ->
                                        lines.forEach { (prod, lvl, qty) -> onAddToCart(prod, lvl, qty) }
                                        currentStep = 1
                                    }
                                )
                            }
                        }

                        if (isStaffLinkedCustomer) {
                            item {
                                Surface(
                                    color = FintechIndigoTint,
                                    border = BorderStroke(1.dp, FintechIndigo.copy(alpha = 0.35f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("staff_salary_autodeduct_banner")
                                ) {
                                    Text(
                                        text = "Linked Staff Account (${linkedStaff?.name ?: selectedCustomer?.name}) • Payment defaulted to UDHAR so unpaid amount auto-deducts as Goods from Staff Salary.",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = FintechIndigoInk,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }

                        if (drafts.isNotEmpty()) {
                            item {
                                OutlinedButton(
                                    onClick = { showDraftsDialog = true },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, palette.accentPurple.copy(alpha = 0.55f)),
                                    modifier = Modifier.fillMaxWidth().testTag("sales_open_drafts_btn")
                                ) {
                                    Icon(Icons.Default.Drafts, contentDescription = "Open Drafts", tint = palette.accentPurple, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(tx("Rakhe hue bill (${drafts.size}) • Wapas kholo", "Saved Drafts (${drafts.size}) • Resume Bill"), fontWeight = FontWeight.ExtraBold, color = palette.accentPurple)
                                }
                            }
                        }

                        if (onOpenUpiCollections != null) {
                            item {
                                OutlinedButton(
                                    onClick = onOpenUpiCollections,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, palette.accentPurple.copy(alpha = 0.4f)),
                                    modifier = Modifier.fillMaxWidth().testTag("sales_open_upi_collections")
                                ) {
                                    Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = palette.accentPurple, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(tx("Aaj ke UPI payment dekho", "View Today's UPI Collections"), fontWeight = FontWeight.Bold, color = palette.accentPurple)
                                }
                            }
                        }

                        item {
                            Button(
                                onClick = { currentStep = 1 },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.accentEmerald,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("sales_next_to_items")
                            ) {
                                Text(
                                    text = tx("Aage: Maal jodo", "Next: Add Items"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Spacer(Modifier.width(8.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                // STEP 1: Keyboard-Safe Compact Top Search + [Catalog | Bill Cart] Switcher + Unified Scrollable Grid & Cart
                1 -> {
                    var step1SubView by remember { mutableIntStateOf(0) } // 0 = Catalog, 1 = Bill Cart
                    Column(modifier = Modifier.fillMaxSize()) {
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
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    onClick = { showProductPicker = true },
                                    color = palette.cardMuted,
                                    border = BorderStroke(1.dp, palette.accentPurple.copy(alpha = 0.35f)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("bill_item_search")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Default.Search, contentDescription = null, tint = palette.accentPurple, modifier = Modifier.size(18.dp))
                                        Text(
                                            text = if (itemQuery.isBlank()) tx("${products.size} products me dhundo...", "Search ${products.size} products...") else itemQuery,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (itemQuery.isBlank()) palette.textSecondary else palette.textPrimary,
                                            fontWeight = if (itemQuery.isBlank()) FontWeight.Medium else FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                                if (drafts.isNotEmpty()) {
                                    OutlinedButton(
                                        onClick = { showDraftsDialog = true },
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                        modifier = Modifier.height(48.dp).testTag("sales_step1_drafts_btn")
                                    ) {
                                        Icon(Icons.Default.Drafts, contentDescription = "Drafts", tint = palette.accentPurple, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("${drafts.size}", fontWeight = FontWeight.ExtraBold, color = palette.accentPurple)
                                    }
                                }
                                OutlinedButton(
                                    onClick = { showScanner = true },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Default.QrCodeScanner, contentDescription = strings.scanBarcode, tint = palette.accentPurple)
                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        // Clean Tabbed Switcher: Catalog vs Bill Cart (N)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                onClick = { step1SubView = 0 },
                                color = if (step1SubView == 0) palette.accentPurple else palette.cardMuted,
                                border = BorderStroke(1.dp, if (step1SubView == 0) palette.accentPurple else palette.border),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("sales_step1_view_catalog")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = tx("Maal (${matchingProducts.size})", "Catalog (${matchingProducts.size})"),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (step1SubView == 0) NeoOnAccent else palette.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Surface(
                                onClick = { step1SubView = 1 },
                                color = if (step1SubView == 1) palette.accentPurple else if (cart.isNotEmpty()) palette.mintInk.copy(alpha = if (palette.isDark) 0.16f else 0.10f) else palette.cardMuted,
                                border = BorderStroke(
                                    1.dp,
                                    if (step1SubView == 1) palette.accentPurple else if (cart.isNotEmpty()) palette.mintInk else palette.border
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("sales_step1_view_cart")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = tx("Bill (${cart.size})", "Bill Cart (${cart.size})"),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (step1SubView == 1) NeoOnAccent else if (cart.isNotEmpty()) palette.mintInk else palette.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            val gridColumns = if (maxWidth >= 600.dp) 3 else 2
                            val productRows = remember(matchingProducts, gridColumns) {
                                matchingProducts.take(36).chunked(gridColumns)
                            }
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (step1SubView == 0) {
                                    // Fast POS #Code / Hardware Scanner Entry INSIDE LazyColumn so IME never collapses list to 0dp
                                    item(key = "quick_code_bar") {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            OutlinedTextField(
                                                value = quickCodeInput,
                                                onValueChange = { quickCodeInput = it },
                                                placeholder = { Text(tx("#Code likho ya scan karo", "Enter #Code or scan machine"), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                                singleLine = true,
                                                keyboardOptions = KeyboardOptions(
                                                    keyboardType = KeyboardType.Number,
                                                    imeAction = ImeAction.Done
                                                ),
                                                keyboardActions = KeyboardActions(onDone = { submitQuickCode() }),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("sales_quick_code_input")
                                            )
                                            Button(
                                                onClick = { submitQuickCode() },
                                                enabled = quickCodeInput.isNotBlank(),
                                                colors = ButtonDefaults.buttonColors(containerColor = palette.accentEmerald, contentColor = Color.White),
                                                shape = RoundedCornerShape(12.dp),
                                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                                                modifier = Modifier.height(52.dp).testTag("sales_quick_code_add_btn")
                                            ) {
                                                Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("+1", fontWeight = FontWeight.ExtraBold)
                                            }
                                        }
                                    }

                                    if (!scanBannerMessage.isNullOrBlank()) {
                                        item(key = "scan_feedback_banner") {
                                            Surface(
                                                onClick = { scanBannerMessage = null },
                                                color = FintechEmeraldTint,
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.fillMaxWidth().testTag("sales_scan_feedback_banner")
                                            ) {
                                                Text(
                                                    text = scanBannerMessage!!,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = FintechEmeraldInk,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                    }

                                    if (itemQuery.isBlank()) {
                                        item(key = "category_filter_strip") {
                                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                items(categoryOptions) { catName ->
                                                    val isCatSelected = selectedCategoryChip == catName
                                                    FilterChip(
                                                        selected = isCatSelected,
                                                        onClick = { selectedCategoryChip = catName },
                                                        label = {
                                                            Text(
                                                                text = catName,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                fontWeight = FontWeight.ExtraBold
                                                            )
                                                        },
                                                        colors = FilterChipDefaults.filterChipColors(
                                                            selectedContainerColor = if (catName == "High Selling") palette.accentEmerald else palette.accentPurple,
                                                            selectedLabelColor = NeoOnAccent,
                                                            containerColor = palette.cardMuted,
                                                            labelColor = palette.textPrimary
                                                        ),
                                                        modifier = Modifier.testTag("sales_cat_chip_${catName.lowercase().replace(" ", "_")}")
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        item(key = "search_filter_header") {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "MATCHES (${matchingProducts.size})",
                                                    style = CredOverlineStyle,
                                                    color = palette.accentPurple
                                                )
                                                TextButton(onClick = { itemQuery = "" }) {
                                                    Text(tx("Filter hatao", "Clear Filter"), fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }

                                    if (matchingProducts.isEmpty()) {
                                        item(key = "no_matches") {
                                            Text(
                                                text = tx("\"$itemQuery\" jaisa koi maal nahi.", "No matching items for \"$itemQuery\"."),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = LossCrimson,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    } else {
                                        itemsIndexed(productRows, key = { rIdx, _ -> "grid_row_$rIdx" }) { _, rowItems ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                rowItems.forEach { prod ->
                                                    val lvl = prod.saleDefaultLevel()
                                                    val rate = prod.effectiveSpForLevel(lvl)
                                                    val inCart = cartPiecesByProduct[prod.id] ?: 0L
                                                    val remaining = (prod.stockTotalPieces - inCart).coerceAtLeast(0L)
                                                    val canPick = remaining > 0L

                                                    Surface(
                                                        onClick = {
                                                            if (canPick) {
                                                                if (prod.isWeightProduct()) quickAddProduct = prod
                                                                else addSingleUnitFromFastPos(prod, "Grid +1")
                                                            }
                                                        },
                                                        enabled = canPick,
                                                        color = if (inCart > 0L) palette.mintInk.copy(alpha = if (palette.isDark) 0.14f else 0.08f) else palette.card,
                                                        border = BorderStroke(
                                                            if (inCart > 0L) 1.5.dp else 1.dp,
                                                            if (inCart > 0L) palette.mintInk
                                                            else if (!canPick) LossCrimson.copy(alpha = 0.35f)
                                                            else palette.border
                                                        ),
                                                        shape = RoundedCornerShape(16.dp),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .testTag("sales_grid_item_${prod.id}")
                                                    ) {
                                                        Column(
                                                            modifier = Modifier.padding(11.dp),
                                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                                        ) {
                                                            Row(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                                verticalAlignment = Alignment.CenterVertically
                                                            ) {
                                                                Surface(
                                                                    color = if (inCart > 0L) palette.mintInk.copy(alpha = 0.2f) else palette.cardMuted,
                                                                    shape = RoundedCornerShape(6.dp)
                                                                ) {
                                                                    Text(
                                                                        text = if (inCart > 0L) "IN CART" else if (prod.itemCode > 0) "#${prod.itemCode}" else prod.name.take(2).uppercase(),
                                                                        style = MaterialTheme.typography.labelSmall,
                                                                        fontWeight = FontWeight.Black,
                                                                        color = if (inCart > 0L) palette.mintInk else palette.goldAccent,
                                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                                    )
                                                                }
                                                                Text(
                                                                    text = "₹${if (rate % 1.0 == 0.0) rate.toInt() else String.format(Locale.US, "%.2f", rate)}",
                                                                    style = CredMonoMediumStyle.copy(fontSize = 14.sp),
                                                                    fontWeight = FontWeight.ExtraBold,
                                                                    color = palette.mintInk
                                                                )
                                                            }
                                                            Text(
                                                                text = prod.name,
                                                                style = MaterialTheme.typography.labelLarge,
                                                                fontWeight = FontWeight.ExtraBold,
                                                                color = if (canPick) palette.textPrimary else palette.textSecondary,
                                                                maxLines = 2,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                            Text(
                                                                text = if (canPick) prod.formattedStockSummary(improvizedMode) else "OUT OF STOCK",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = if (!canPick) LossCrimson else palette.textSecondary,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                            Row(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                                verticalAlignment = Alignment.CenterVertically
                                                            ) {
                                                                Surface(
                                                                    color = if (canPick) palette.accentPurple else LossCrimsonBg,
                                                                    shape = RoundedCornerShape(8.dp)
                                                                ) {
                                                                    Text(
                                                                        text = if (!canPick) "OUT" else if (prod.isWeightProduct()) "+ WEIGHT" else "+1 ${prod.unitName(lvl)}",
                                                                        style = CredOverlineStyle,
                                                                        color = if (canPick) NeoOnAccent else LossCrimson,
                                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                                                    )
                                                                }
                                                                if (canPick) {
                                                                    Surface(
                                                                        onClick = { quickAddProduct = prod },
                                                                        color = palette.cardMuted,
                                                                        border = BorderStroke(1.dp, palette.border),
                                                                        shape = RoundedCornerShape(8.dp),
                                                                        modifier = Modifier.testTag("sales_grid_qty_btn_${prod.id}")
                                                                    ) {
                                                                        Icon(
                                                                            Icons.Default.Tune,
                                                                            contentDescription = tx("Unit ya qty chuno", "Choose Unit or Qty"),
                                                                            tint = palette.textPrimary,
                                                                            modifier = Modifier.padding(6.dp).size(14.dp)
                                                                        )
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                                if (rowItems.size < gridColumns) {
                                                    repeat(gridColumns - rowItems.size) {
                                                        Spacer(modifier = Modifier.weight(1f))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } else if (cart.isEmpty()) {
                                    item(key = "empty_cart_tab") {
                                        CredElevatedCard(modifier = Modifier.fillMaxWidth()) {
                                            Column(
                                                modifier = Modifier.padding(20.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Text(
                                                    text = tx("Bill khaali hai", "Bill Cart is Empty"),
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = palette.textPrimary
                                                )
                                                Text(
                                                    text = tx("Maal tab se ya scan karke bill me item jodo.", "Switch to Catalog or scan an item to add lines to this invoice."),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = palette.textSecondary
                                                )
                                                Button(
                                                    onClick = { step1SubView = 0 },
                                                    colors = ButtonDefaults.buttonColors(containerColor = palette.accentPurple, contentColor = Color.White),
                                                    modifier = Modifier.height(48.dp)
                                                ) {
                                                    Text(tx("Maal dekho", "Browse Catalog"), fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }

                                // Dedicated Bill Cart View ONLY when Bill Cart tab is selected (never buried below Catalog!)
                                if (step1SubView == 1 && cart.isNotEmpty()) {
                                    item(key = "added_header") {
                                        Text(
                                            text = if (step1IntelUnlocked) {
                                                "ADDED TO INVOICE (${cart.size}) • ← SWIPE FOR PROFIT"
                                            } else {
                                                "ADDED TO INVOICE (${cart.size}) • ← SWIPE + PIN FOR PROFIT"
                                            },
                                            style = CredOverlineStyle,
                                            color = palette.accentEmerald
                                        )
                                    }
                                    itemsIndexed(cart, key = { idx, line -> "cart_${idx}_${line.product.id}_${line.unitLevel}" }) { idx, line ->
                                        val usedPieces = cartPiecesByProduct[line.product.id] ?: line.totalPieces
                                        val canInc = usedPieces + line.product.piecesInLevel(line.unitLevel) <= line.product.stockTotalPieces
                                        SwipeToRevealProfitRow(
                                            costPricePerUnit = line.product.effectiveCpForLevel(line.unitLevel),
                                            sellPricePerUnit = line.unitPrice,
                                            quantity = line.quantity,
                                            unitName = line.unitName,
                                            requirePinUnlock = hasBossPin && !step1IntelUnlocked,
                                            onRequestPinUnlock = { showStep1PinDialog = true }
                                        ) { _, _ ->
                                            CredElevatedCard(modifier = Modifier.fillMaxWidth()) {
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
                                                                color = AuroraEmerald.copy(alpha = 0.14f),
                                                                shape = RoundedCornerShape(7.dp)
                                                            ) {
                                                                Text(
                                                                    text = "#${(idx + 1).toString().padStart(2, '0')}",
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    fontWeight = FontWeight.Black,
                                                                    color = palette.accentEmerald,
                                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                                                )
                                                            }
                                                            Column(modifier = Modifier.weight(1f)) {
                                                                Text(
                                                                    text = line.product.name,
                                                                    style = MaterialTheme.typography.labelLarge,
                                                                    fontWeight = FontWeight.ExtraBold,
                                                                    color = palette.textPrimary,
                                                                    maxLines = 1,
                                                                    overflow = TextOverflow.Ellipsis
                                                                )
                                                                Text(
                                                                    text = line.rateCaption(true) { formatInr(it) },
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    color = palette.textSecondary
                                                                )
                                                            }
                                                        }
                                                        IconButton(onClick = { onRemoveCartItem(idx) }, modifier = Modifier.size(36.dp)) {
                                                            Icon(Icons.Default.Close, contentDescription = tx("Hatao", "Remove"), tint = LossCrimson, modifier = Modifier.size(16.dp))
                                                        }
                                                    }
                                                    val otherCartPieces = (cartPiecesByProduct[line.product.id] ?: line.totalPieces) - line.totalPieces
                                                    val remainingPiecesForRow = (line.product.stockTotalPieces - otherCartPieces).coerceAtLeast(0L)
                                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                        items(line.product.displayLevels(improvizedMode)) { lvl ->
                                                            val rateAtLvl = line.product.effectiveSpForLevel(lvl)
                                                            val perLvl = line.product.piecesInLevel(lvl).coerceAtLeast(1L)
                                                            val maxAtLvl = remainingPiecesForRow / perLvl
                                                            val fitsStock = maxAtLvl >= 1L
                                                            FilterChip(
                                                                selected = line.unitLevel == lvl,
                                                                enabled = fitsStock || line.unitLevel == lvl,
                                                                onClick = {
                                                                    val safeQty = if (maxAtLvl >= 1L) line.quantity.coerceAtMost(maxAtLvl) else line.quantity
                                                                    onUpdateCartItem(idx, lvl, safeQty, null, null)
                                                                },
                                                                label = {
                                                                    Text(
                                                                        text = "${line.product.unitName(lvl)} (₹${rateAtLvl.toInt()})",
                                                                        style = MaterialTheme.typography.labelSmall,
                                                                        fontWeight = FontWeight.Bold
                                                                    )
                                                                },
                                                                colors = FilterChipDefaults.filterChipColors(
                                                                    selectedContainerColor = AuroraEmerald,
                                                                    selectedLabelColor = NeoOnAccent,
                                                                    containerColor = palette.cardMuted,
                                                                    labelColor = palette.textPrimary
                                                                ),
                                                                modifier = Modifier.testTag("sales_cart_unit_${idx}_${lvl.levelNumber}")
                                                            )
                                                        }
                                                    }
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
                                                                modifier = Modifier.size(36.dp).testTag("sales_step1_dec_$idx")
                                                            ) {
                                                                Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                                                            }
                                                            Surface(
                                                                onClick = { editingCartQtyIndex = idx },
                                                                color = palette.cardMuted,
                                                                border = BorderStroke(1.dp, palette.border),
                                                                shape = RoundedCornerShape(9.dp),
                                                                modifier = Modifier.testTag("sales_cart_qty_tap_$idx")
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
                                                                        tint = palette.accentEmerald,
                                                                        modifier = Modifier.size(13.dp)
                                                                    )
                                                                }
                                                            }
                                                            OutlinedButton(
                                                                onClick = {
                                                                    onUpdateCartItem(idx, line.unitLevel, line.quantity + 1L, line.customUnitPrice, line.customRateText)
                                                                },
                                                                enabled = canInc,
                                                                contentPadding = PaddingValues(0.dp),
                                                                shape = RoundedCornerShape(9.dp),
                                                                modifier = Modifier.size(36.dp).testTag("sales_step1_inc_$idx")
                                                            ) {
                                                                Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                                                            }
                                                        }
                                                        Text(
                                                            text = formatInr(line.lineTotalSale),
                                                            style = CredMonoMediumStyle,
                                                            fontWeight = FontWeight.Black,
                                                            color = palette.accentEmerald
                                                        )
                                                    }
                                                    PriceGuardrailBanner(
                                                        isSale = true,
                                                        enteredRate = line.unitPrice,
                                                        costRate = line.product.effectiveCpForLevel(line.unitLevel),
                                                        mrpRate = line.product.effectiveMrpForLevel(line.unitLevel),
                                                        unitName = line.unitName
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = if (cart.isNotEmpty()) palette.mintInk.copy(alpha = 0.45f) else palette.border)
                        Surface(
                            color = palette.card,
                            shadowElevation = 8.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${cart.size} ITEM${if (cart.size == 1) "" else "S"} IN CART",
                                        style = CredOverlineStyle,
                                        color = if (cart.isNotEmpty()) palette.goldAccent else palette.textSecondary
                                    )
                                    Text(
                                        text = formatInr(grandTotal),
                                        style = CredMonoMediumStyle.copy(fontSize = 18.sp),
                                        fontWeight = FontWeight.Black,
                                        color = palette.mintInk
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    if (cart.isNotEmpty()) {
                                        OutlinedButton(
                                            onClick = { step1SubView = if (step1SubView == 0) 1 else 0 },
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, palette.mintInk),
                                            contentPadding = PaddingValues(horizontal = 12.dp),
                                            modifier = Modifier.height(48.dp).testTag("sales_step1_toggle_cart_bar")
                                        ) {
                                            Text(
                                                if (step1SubView == 0) tx("Bill dekho (${cart.size})", "View Cart (${cart.size})") else tx("Maal", "Catalog"),
                                                fontWeight = FontWeight.ExtraBold,
                                                color = palette.mintInk
                                            )
                                        }
                                    } else {
                                        OutlinedButton(
                                            onClick = { currentStep = 0 },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Text(tx("Peeche", "Back"), fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Button(
                                        onClick = { currentStep = 2 },
                                        enabled = cart.isNotEmpty(),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = palette.accentPurple,
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.height(48.dp).testTag("sales_next_to_payment")
                                    ) {
                                        Text(tx("Payment", "Pay"), fontWeight = FontWeight.ExtraBold)
                                        Spacer(Modifier.width(4.dp))
                                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                // STEP 2: Review Tax Invoice & Payment Settlement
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
                                    isSale = true,
                                    isBoss = isBoss,
                                    billNumber = billNumber.ifBlank { nextSuggestedNo },
                                    billDateMs = billDateMs,
                                    party = selectedCustomer,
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
                                    onRemove = { idx -> onRemoveCartItem(idx) },
                                    onVerifyBossPin = onVerifyBossPin
                                )
                            }

                            val hasBelowCostItems = cart.any { line ->
                                val cp = line.product.effectiveCpForLevel(line.unitLevel)
                                cp > 0.0 && line.unitPrice > 0.0 && line.unitPrice < (cp - 0.005)
                            }
                            val hasOverMrpItems = cart.any { line ->
                                val mrp = line.product.effectiveMrpForLevel(line.unitLevel)
                                mrp > 0.0 && line.unitPrice > (mrp + 0.005)
                            }
                            if (hasBelowCostItems || hasOverMrpItems) {
                                item {
                                    Surface(
                                        color = LossCrimsonBg,
                                        border = BorderStroke(1.2.dp, LossCrimson.copy(alpha = 0.5f)),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth().testTag("sales_checkout_price_warning")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(Icons.Default.Warning, contentDescription = null, tint = LossCrimson)
                                            Text(
                                                text = when {
                                                    hasBelowCostItems && hasOverMrpItems -> tx("Dhyan do: kuch item kharid se sasta ya MRP se mehenga hai. Phir bhi save kar sakte ho.", "Price Warning: Some items are below Cost Price or above MRP. You can still proceed to save.")
                                                    hasBelowCostItems -> tx("Ghata: kuch item kharid rate se kam me hai. Jaan-boojh ke hai to save karo.", "Loss Warning: One or more items are priced below Cost Price. You can still save if intentional.")
                                                    else -> tx("MRP se zyada: kuch item MRP se upar hai. Jaan-boojh ke hai to save karo.", "Over-MRP Warning: One or more items exceed MRP. You can still save if intentional.")
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Bold,
                                                color = LossCrimson,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }

                            if (hasOverStockError) {
                                item {
                                    Surface(
                                        color = LossCrimsonBg,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = tx("Kuch item ka stock kam hai. Save se pehle qty kam karo.", "Insufficient stock for one or more items. Reduce quantity before saving."),
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = LossCrimson,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }
                            }

                            item {
                                val needsCustomer = (paymentMode == "UDHAR" || paymentMode == "PARTIAL") && selectedCustomer == null
                                val splitCashVal = if (paymentMode == "PARTIAL") (splitCashText.toDoubleOrNull() ?: 0.0) else 0.0
                                val splitUpiVal = if (paymentMode == "PARTIAL") (splitUpiText.toDoubleOrNull() ?: 0.0) else 0.0
                                val qrBal = when {
                                    paymentMode == "PARTIAL" && splitUpiVal > 0.5 -> splitUpiVal
                                    paymentMode == "PARTIAL" && splitCashVal > 0.5 && splitCashVal < (netTotal - 0.5) -> (netTotal - splitCashVal)
                                    else -> netTotal
                                }
                                val upiBtnLabel = if (paymentMode == "PARTIAL" && qrBal < netTotal - 0.5) {
                                    "Collect Split UPI QR (${formatInr(qrBal)})"
                                } else {
                                    "Show Custom UPI QR (${formatInr(netTotal)})"
                                }
                                val verifiedBadge = verifiedUpiDraft?.let { draft ->
                                    "Paid via ${draft.sourceApp} (Confirmed) • ${formatInr(draft.amount)}"
                                }
                                PaymentSettlementCard(
                                    strings = strings,
                                    isSale = true,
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
                                    canSubmit = cart.isNotEmpty() && !needsCustomer && !hasOverStockError && !billNumberTaken,
                                    submitLabel = when {
                                        hasOverStockError -> com.example.ui.util.tx("Stock se zyada maal", "Stock limit exceeded")
                                        billNumberTaken -> com.example.ui.util.tx("Bill number badlo (pehle se hai)", "Change bill number (already used)")
                                        needsCustomer -> tx("${strings.selectCustomer} (Udhar)", "${strings.selectCustomer} (Credit)")
                                        else -> strings.saveSaleBill
                                    },
                                    onSubmit = { showSaveConfirm = true },
                                    onShowUpiQr = { showUpiQrDialog = true },
                                    upiQrButtonLabel = upiBtnLabel,
                                    upiVerifiedBadgeText = verifiedBadge,
                                    splitCashText = splitCashText,
                                    onSplitCashChange = { splitCashText = it },
                                    splitUpiText = splitUpiText,
                                    onSplitUpiChange = { splitUpiText = it },
                                    couponAmountText = couponAmountText,
                                    onCouponAmountChange = { couponAmountText = it },
                                    couponNoteText = couponNoteText,
                                    onCouponNoteChange = { couponNoteText = it },
                                    hasParty = selectedCustomer != null,
                                    previousOwed = selectedCustomer?.let { c ->
                                        com.example.ui.util.KhataLedger.position(c, allTxns.filter { it.partyId == c.id && it.type == "SALE" }, khataEntries.filter { it.partyId == c.id }).owedNow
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
