package com.example.ui.screens

import com.example.ui.theme.NeoOnAccent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import com.example.ui.neo.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.example.ui.neo.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BusinessProfile
import com.example.data.model.BusinessTransaction
import com.example.data.model.CartLineItem
import com.example.data.model.KhataParty
import com.example.data.model.Product
import com.example.data.model.UnitLevel
import com.example.ui.components.BarcodeScannerScreen
import com.example.ui.components.CredBracketCard
import com.example.ui.components.CredCircleBadge
import com.example.ui.components.CredConfirmDialog
import com.example.ui.components.CredElevatedCard
import com.example.ui.components.CredObsidianCard
import com.example.ui.components.EmptyStateVectorCard
import com.example.ui.components.SubScreenScaffold
import com.example.ui.localization.Strings
import com.example.ui.theme.AmberBrightOnDark
import com.example.ui.theme.BorderObsidian
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralOnContainer
import com.example.ui.theme.CoralSecondary
import com.example.ui.theme.CredMonoMediumStyle
import com.example.ui.theme.CredOverlineStyle
import com.example.ui.theme.GoldBrightOnDark
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.LossCrimson
import com.example.ui.theme.LossCrimsonBg
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianOnPrimary
import com.example.ui.theme.ObsidianPrimary
import com.example.ui.theme.SkyBrightOnDark
import com.example.ui.theme.SkyPositive
import com.example.ui.theme.SkyPositiveBg
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.SurfacePure
import com.example.ui.util.formatCompactInr
import com.example.ui.util.formatDateOnly
import com.example.ui.util.formatInr
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillHistoryScreen(
    strings: Strings,
    transactions: List<BusinessTransaction>,
    initialFilter: String = "ALL",
    onOpenBillDetail: (String) -> Unit,
    onOpenEditBill: (BusinessTransaction) -> Unit,
    onBack: () -> Unit
) {
    var filter by remember(initialFilter) { mutableStateOf(initialFilter) }
    var dateRangeFilter by remember { mutableStateOf("ALL_DATES") }
    var statusFilter by remember { mutableStateOf("ALL") } // ALL, PAID, DUE
    var modeFilter by remember { mutableStateOf("ALL") } // ALL, CASH, UPI, UDHAR, PARTIAL, CHEQUE
    var customStartMs by remember { mutableStateOf<Long?>(null) }
    var customEndMs by remember { mutableStateOf<Long?>(null) }
    var showDatePickerStage by remember { mutableStateOf(0) } // 0 = none, 1 = pick start, 2 = pick end
    var search by remember { mutableStateOf("") }

    val startOfTodayMs = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    val sevenDaysAgoMs = remember(startOfTodayMs) { startOfTodayMs - 6L * 24L * 60L * 60L * 1000L }
    val thirtyDaysAgoMs = remember(startOfTodayMs) { startOfTodayMs - 29L * 24L * 60L * 60L * 1000L }

    if (showDatePickerStage > 0) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = if (showDatePickerStage == 1) (customStartMs ?: startOfTodayMs) else (customEndMs ?: System.currentTimeMillis())
        )
        DatePickerDialog(
            onDismissRequest = { showDatePickerStage = 0 },
            confirmButton = {
                TextButton(
                    onClick = {
                        val picked = pickerState.selectedDateMillis ?: startOfTodayMs
                        if (showDatePickerStage == 1) {
                            customStartMs = picked
                            showDatePickerStage = 2
                        } else {
                            val endOfDay = picked + (24L * 60L * 60L * 1000L - 1L)
                            customEndMs = if (customStartMs != null && endOfDay < customStartMs!!) {
                                customStartMs!! + (24L * 60L * 60L * 1000L - 1L)
                            } else endOfDay
                            dateRangeFilter = "CUSTOM"
                            showDatePickerStage = 0
                        }
                    }
                ) {
                    Text(if (showDatePickerStage == 1) "Next: End Date" else "Apply Range", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePickerStage = 0 }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(
                state = pickerState,
                title = {
                    Text(
                        text = if (showDatePickerStage == 1) "Select Start Date" else "Select End Date",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            )
        }
    }

    val todayTxns = remember(transactions, startOfTodayMs) {
        transactions.filter { it.effectiveBillDateMs() >= startOfTodayMs }
    }
    val todaySales = remember(todayTxns) { todayTxns.filter { it.type == "SALE" }.sumOf { it.totalAmount } }
    val todayPurchases = remember(todayTxns) { todayTxns.filter { it.type == "PURCHASE" }.sumOf { it.totalAmount } }

    val filtered = remember(
        transactions, filter, dateRangeFilter, statusFilter, modeFilter,
        customStartMs, customEndMs, search, startOfTodayMs, sevenDaysAgoMs, thirtyDaysAgoMs
    ) {
        val q = search.trim()
        transactions.filter { txn ->
            val dt = txn.effectiveBillDateMs()
            val matchFilter = when (filter) {
                "TODAY" -> dt >= startOfTodayMs
                "SALE" -> txn.type == "SALE"
                "PURCHASE" -> txn.type == "PURCHASE"
                "PENDING" -> txn.isPending()
                else -> true
            }
            val matchDateRange = when (dateRangeFilter) {
                "TODAY" -> dt >= startOfTodayMs
                "7D" -> dt >= sevenDaysAgoMs
                "30D" -> dt >= thirtyDaysAgoMs
                "CUSTOM" -> {
                    val s = customStartMs ?: 0L
                    val e = customEndMs ?: Long.MAX_VALUE
                    dt in s..e
                }
                else -> true
            }
            val matchStatus = when (statusFilter) {
                "PAID" -> !txn.isPending()
                "DUE" -> txn.isPending()
                else -> true
            }
            val matchMode = when (modeFilter) {
                "ALL" -> true
                "UPI" -> txn.paymentMode == "UPI" || txn.paymentMode == "MONEY_TRANSFER"
                else -> txn.paymentMode.equals(modeFilter, ignoreCase = true)
            }
            val matchSearch = q.isBlank() ||
                txn.billNumber.contains(q, ignoreCase = true) ||
                txn.partyName.contains(q, ignoreCase = true) ||
                txn.itemsSummary.contains(q, ignoreCase = true)
            matchFilter && matchDateRange && matchStatus && matchMode && matchSearch
        }.sortedByDescending { it.effectiveBillDateMs() }
    }

    val palette = LocalIbmsPalette.current
    SubScreenScaffold(
        title = strings.billHistory,
        subtitle = "${todayTxns.size} ${strings.todayBills} • ${transactions.size} Total",
        onBack = onBack
    ) { innerModifier ->
        Column(
            modifier = innerModifier
                .fillMaxSize()
                .testTag("bill_history_screen")
        ) {
            // PINNED SEARCH & FILTER HEADER
            Surface(
                color = palette.canvas.copy(alpha = 0.96f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = palette.accentPurple) },
                        trailingIcon = {
                            if (search.isNotEmpty()) {
                                IconButton(onClick = { search = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear search", tint = palette.textSecondary)
                                }
                            }
                        },
                        placeholder = { Text("Search bill no, party, or items...") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.accentPurple,
                            unfocusedBorderColor = palette.border,
                            focusedTextColor = palette.textPrimary,
                            unfocusedTextColor = palette.textPrimary,
                            focusedContainerColor = palette.card,
                            unfocusedContainerColor = palette.card
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("bill_history_search")
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val tabs = listOf("ALL", "TODAY", "SALE", "PURCHASE", "PENDING")
                        items(tabs) { f ->
                            FilterChip(
                                selected = filter == f,
                                onClick = { filter = f },
                                label = { Text(f, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.accentPurple,
                                    selectedLabelColor = NeoOnAccent,
                                    containerColor = palette.card,
                                    labelColor = palette.textPrimary
                                ),
                                modifier = Modifier.testTag("bill_filter_${f.lowercase()}")
                            )
                        }
                    }

                    // Date Range + Payment Status + Mode Filter Chips
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val dateTabs = listOf(
                            "ALL_DATES" to "All Dates",
                            "TODAY" to "Today",
                            "7D" to "7 Days",
                            "30D" to "30 Days",
                            "CUSTOM" to if (dateRangeFilter == "CUSTOM" && customStartMs != null && customEndMs != null) {
                                "${formatDateOnly(customStartMs!!)}–${formatDateOnly(customEndMs!!)}"
                            } else "Custom"
                        )
                        items(dateTabs) { (key, label) ->
                            FilterChip(
                                selected = dateRangeFilter == key,
                                onClick = {
                                    if (key == "CUSTOM") showDatePickerStage = 1
                                    else dateRangeFilter = key
                                },
                                leadingIcon = if (key == "CUSTOM") {
                                    { Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(14.dp)) }
                                } else null,
                                label = { Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.accentBlue,
                                    selectedLabelColor = NeoOnAccent,
                                    containerColor = palette.card,
                                    labelColor = palette.textPrimary
                                ),
                                modifier = Modifier.testTag("bill_date_filter_${key.lowercase()}")
                            )
                        }
                        val statusTabs = listOf("PAID" to "Paid", "DUE" to "Due")
                        items(statusTabs) { (key, label) ->
                            FilterChip(
                                selected = statusFilter == key,
                                onClick = { statusFilter = if (statusFilter == key) "ALL" else key },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = if (key == "DUE") LossCrimson else palette.accentEmerald,
                                    selectedLabelColor = NeoOnAccent,
                                    containerColor = palette.card,
                                    labelColor = palette.textPrimary
                                ),
                                modifier = Modifier.testTag("bill_status_filter_${key.lowercase()}")
                            )
                        }
                        val modeTabs = listOf("CASH", "UPI", "UDHAR", "PARTIAL", "CHEQUE")
                        items(modeTabs) { m ->
                            FilterChip(
                                selected = modeFilter == m,
                                onClick = { modeFilter = if (modeFilter == m) "ALL" else m },
                                label = { Text(if (m == "PARTIAL") "Split" else m, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.accentPurple,
                                    selectedLabelColor = NeoOnAccent,
                                    containerColor = palette.card,
                                    labelColor = palette.textPrimary
                                ),
                                modifier = Modifier.testTag("bill_mode_filter_${m.lowercase()}")
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = palette.border.copy(alpha = 0.6f))

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (search.isBlank()) {
                    item {
                        CredObsidianCard(elevation = 10.dp, modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "TODAY'S BILLING LEDGER (${todayTxns.size} BILLS)",
                                    style = CredOverlineStyle,
                                    color = GoldBrightOnDark
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(IntrinsicSize.Max),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        color = ObsidianElevated,
                                        border = BorderStroke(1.dp, BorderObsidian),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f).fillMaxHeight()
                                    ) {
                                        Column(modifier = Modifier.padding(11.dp)) {
                                            Text("TODAY SALES", style = CredOverlineStyle, color = SkyBrightOnDark)
                                            Text(
                                                text = formatCompactInr(todaySales),
                                                style = CredMonoMediumStyle,
                                                color = ObsidianOnPrimary
                                            )
                                        }
                                    }
                                    Surface(
                                        color = ObsidianElevated,
                                        border = BorderStroke(1.dp, BorderObsidian),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f).fillMaxHeight()
                                    ) {
                                        Column(modifier = Modifier.padding(11.dp)) {
                                            Text("TODAY PURCHASE", style = CredOverlineStyle, color = AmberBrightOnDark)
                                            Text(
                                                text = formatCompactInr(todayPurchases),
                                                style = CredMonoMediumStyle,
                                                color = ObsidianOnPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    item {
                        EmptyStateVectorCard(
                            rawJsonRes = R.raw.anim_empty_vault,
                            vectorRes = R.drawable.ic_empty_stock,
                            title = "No matching bills found",
                            subtitle = if (search.isBlank()) {
                                "Create a Sales or Purchase bill to see history here."
                            } else {
                                "No bill matches \"$search\"."
                            }
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { txn ->
                        val isSale = txn.type == "SALE"
                        CredBracketCard(
                            bracketColor = if (txn.isPending()) LossCrimson else palette.accentPurple,
                            elevation = 5.dp,
                            onClick = { onOpenBillDetail(txn.id) },
                            modifier = Modifier.fillMaxWidth().testTag("bill_history_row_${txn.id}")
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
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CredCircleBadge(
                                            icon = Icons.AutoMirrored.Filled.ReceiptLong,
                                            tint = if (isSale) palette.accentBlue else CoralSecondary,
                                            containerColor = if (isSale) palette.accentBlue.copy(alpha = 0.14f) else CoralContainer,
                                            size = 38.dp
                                        )
                                        Column {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Surface(
                                                    color = if (isSale) palette.accentPurple.copy(alpha = 0.16f) else CoralContainer,
                                                    shape = RoundedCornerShape(5.dp)
                                                ) {
                                                    Text(
                                                        text = txn.type,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = if (isSale) palette.accentPurple else CoralOnContainer,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                                Text(
                                                    text = txn.billNumber.ifBlank { txn.id.take(6) },
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = palette.textPrimary
                                                )
                                            }
                                            Text(
                                                text = "${txn.partyName} • ${formatDateOnly(txn.effectiveBillDateMs())}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = palette.textSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = formatInr(txn.totalAmount),
                                            style = CredMonoMediumStyle,
                                            color = palette.textPrimary
                                        )
                                        Surface(
                                            color = if (txn.isPending()) LossCrimsonBg else SkyPositiveBg,
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = if (txn.isPending()) "Due ${formatCompactInr(txn.udharAmount)}" else txn.paymentStatus,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (txn.isPending()) LossCrimson else SkyPositive,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }

                                if (txn.itemsSummary.isNotBlank()) {
                                    Text(
                                        text = txn.itemsSummary,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.textSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { onOpenBillDetail(txn.id) },
                                        shape = RoundedCornerShape(9.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.weight(1f).height(40.dp)
                                    ) {
                                        Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(15.dp), tint = palette.accentPurple)
                                        Spacer(Modifier.width(4.dp))
                                        Text("View", style = MaterialTheme.typography.labelMedium, color = palette.accentPurple, fontWeight = FontWeight.Bold)
                                    }
                                    Button(
                                        onClick = { onOpenEditBill(txn) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = palette.accentPurple,
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(9.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.weight(1f).height(40.dp).testTag("edit_bill_${txn.id}")
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(strings.editBill, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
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
fun EditBillScreen(
    strings: Strings,
    txn: BusinessTransaction,
    profile: BusinessProfile?,
    products: List<Product>,
    parties: List<KhataParty>,
    isSaving: Boolean,
    isBoss: Boolean,
    onVerifyBossPin: (String) -> Boolean,
    onOpenCreateParty: (String) -> Unit,
    onSaveEditedBill: (
        billNumber: String,
        billDateMs: Long,
        creditDays: Int,
        newCartItems: List<CartLineItem>,
        paymentMode: String,
        paidAmount: Double,
        newParty: KhataParty?,
        note: String,
        couponAmount: Double,
        couponNote: String
    ) -> Unit,
    onBack: () -> Unit,
    usedBillNumbers: Set<String> = emptySet()
) {
    val isSale = txn.type == "SALE"
    val relevantParties = remember(parties, isSale) {
        parties.filter { it.partyType == if (isSale) "CUSTOMER" else "SUPPLIER" }
    }

    val initialCart = remember(txn.id, products) {
        txn.parseLineItems().mapNotNull { snap ->
            val prod = products.firstOrNull { it.id == snap.productId }
                ?: Product(
                    id = snap.productId,
                    name = snap.productName,
                    itemCode = snap.itemCode,
                    unit1Name = snap.unitName,
                    unitLevels = snap.unitLevel.coerceIn(1, 4),
                    sp1 = if (isSale) snap.rate else 0.0,
                    cp1 = if (isSale) snap.costRate else snap.rate,
                    mrp1 = snap.mrp
                )
            val lvl = UnitLevel.fromNumber(snap.unitLevel.coerceIn(1, prod.normalizedLevels))
            val defaultRate = if (isSale) prod.effectiveSpForLevel(lvl) else prod.effectiveCpForLevel(lvl)
            val customRate = if (kotlin.math.abs(snap.rate - defaultRate) > 0.01) snap.rate else null
            CartLineItem(
                product = prod,
                unitLevel = lvl,
                quantity = snap.quantity.coerceAtLeast(1L),
                customUnitPrice = customRate,
                customRateText = customRate?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() }
            )
        }
    }

    // Effective stock limit when editing a SALE = live product stock + pieces already reserved by this original txn
    val originalPiecesByProduct = remember(txn.id) {
        txn.parseLineItems().groupBy { it.productId }.mapValues { (_, list) ->
            list.sumOf { it.quantity * it.piecesPerUnit.coerceAtLeast(1L) }
        }
    }
    val adjustedProducts = remember(products, originalPiecesByProduct, isSale) {
        if (!isSale) products
        else products.map { prod ->
            val reserved = originalPiecesByProduct[prod.id] ?: 0L
            prod.copy(stockTotalPieces = prod.stockTotalPieces + reserved)
        }
    }

    val editCart = remember(txn.id) {
        mutableStateListOf<CartLineItem>().apply { addAll(initialCart) }
    }

    var billNumber by remember(txn.id) { mutableStateOf(txn.billNumber) }
    var billDateMs by remember(txn.id) { mutableLongStateOf(txn.effectiveBillDateMs()) }
    val editNumberTaken = isSale && billNumber.trim().isNotEmpty() &&
        !billNumber.trim().equals(txn.billNumber.trim(), ignoreCase = true) &&
        billNumber.trim().lowercase() in usedBillNumbers
    var selectedPartyId by remember(txn.id) { mutableStateOf(txn.partyId.takeIf { it.isNotBlank() }) }
    var paymentMode by remember(txn.id) { mutableStateOf(txn.paymentMode.ifBlank { "CASH" }) }
    var creditDaysText by remember(txn.id) { mutableStateOf(txn.creditDays.takeIf { it > 0 }?.toString() ?: "7") }
    var paidNowText by remember(txn.id) {
        mutableStateOf(
            if (txn.paidAmount % 1.0 == 0.0) txn.paidAmount.toLong().toString() else txn.paidAmount.toString()
        )
    }
    var couponAmountText by remember(txn.id) {
        mutableStateOf(
            if (txn.couponAmount <= 0.0) ""
            else if (txn.couponAmount % 1.0 == 0.0) txn.couponAmount.toLong().toString()
            else txn.couponAmount.toString()
        )
    }
    var couponNoteText by remember(txn.id) { mutableStateOf(txn.couponNote) }
    var noteText by remember(txn.id) { mutableStateOf(txn.note) }
    var itemQuery by remember { mutableStateOf("") }
    var showScanner by remember { mutableStateOf(false) }
    var showConfirm by remember { mutableStateOf(false) }

    val selectedParty = relevantParties.firstOrNull { it.id == selectedPartyId }
    val grandTotal = editCart.sumOf { if (isSale) it.lineTotalSale else it.lineTotalPurchase }
    val couponVal = couponAmountText.toDoubleOrNull()?.coerceIn(0.0, grandTotal) ?: 0.0
    val netTotal = (grandTotal - couponVal).coerceAtLeast(0.0)

    var lastSyncKey by remember(txn.id) { mutableStateOf("${paymentMode}_${netTotal}") }
    LaunchedEffect(paymentMode, netTotal) {
        val nextKey = "${paymentMode}_${netTotal}"
        if (nextKey != lastSyncKey) {
            lastSyncKey = nextKey
            if (paymentMode == "CASH" || paymentMode == "CHEQUE" || paymentMode == "MONEY_TRANSFER" || paymentMode == "UPI") {
                paidNowText = if (netTotal > 0) netTotal.toLong().toString() else "0"
            } else if (paymentMode == "UDHAR") {
                paidNowText = "0"
            }
        }
    }

    val cartPiecesByProduct = editCart.groupBy { it.product.id }.mapValues { (_, list) -> list.sumOf { it.totalPieces } }
    val hasOverStockError = isSale && cartPiecesByProduct.any { (pid, qty) ->
        val prod = adjustedProducts.firstOrNull { it.id == pid } ?: return@any false
        qty > prod.stockTotalPieces
    }

    val matchingProducts = remember(adjustedProducts, itemQuery) {
        val q = itemQuery.trim()
        if (q.isBlank()) adjustedProducts.take(6)
        else adjustedProducts.filter {
            it.name.contains(q, ignoreCase = true) ||
                it.category.contains(q, ignoreCase = true) ||
                it.itemCode.toString() == q ||
                it.barcode.equals(q, ignoreCase = true)
        }
    }

    var editQuickAdd by remember { mutableStateOf<Product?>(null) }
    editQuickAdd?.let { prod ->
        val inCartNow = editCart.filter { it.product.id == prod.id }.sumOf { it.totalPieces }
        QuickAddProductDialog(
            product = prod,
            isSale = isSale,
            alreadyInCartPieces = inCartNow,
            onConfirmAdd = { lvl, qty, customRate ->
                val idx = editCart.indexOfFirst { it.product.id == prod.id && it.unitLevel == lvl && it.customUnitPrice == customRate }
                val rateStr = customRate?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() }
                if (idx >= 0) {
                    editCart[idx] = editCart[idx].copy(quantity = editCart[idx].quantity + qty.coerceAtLeast(1L))
                } else {
                    editCart.add(CartLineItem(product = prod, unitLevel = lvl, quantity = qty.coerceAtLeast(1L), customUnitPrice = customRate, customRateText = rateStr))
                }
                itemQuery = ""
                editQuickAdd = null
            },
            onDismiss = { editQuickAdd = null }
        )
    }

    fun addProductToEditCart(prod: Product) {
        val inCart = editCart.filter { it.product.id == prod.id }.sumOf { it.totalPieces }
        val lvl = if (isSale) prod.saleDefaultLevelFitting(prod.stockTotalPieces - inCart) else prod.highestLevel()
        if (isSale && inCart + prod.piecesInLevel(lvl) > prod.stockTotalPieces) return
        val existingIdx = editCart.indexOfFirst { it.product.id == prod.id && it.unitLevel == lvl }
        if (existingIdx >= 0) {
            val ex = editCart[existingIdx]
            editCart[existingIdx] = ex.copy(quantity = ex.quantity + 1L)
        } else {
            editCart.add(CartLineItem(product = prod, unitLevel = lvl, quantity = 1L))
        }
    }

    if (showScanner) {
        BarcodeScannerScreen(
            title = strings.scanBarcode,
            onBarcodeDetected = { code ->
                showScanner = false
                val exact = adjustedProducts.firstOrNull { it.barcode.equals(code, ignoreCase = true) }
                if (exact != null) addProductToEditCart(exact) else itemQuery = code
            },
            onBack = { showScanner = false }
        )
        return
    }

    if (showConfirm) {
        val paidAmt = paidNowText.toDoubleOrNull() ?: 0.0
        val creditDays = if (paymentMode == "UDHAR" || paymentMode == "PARTIAL") creditDaysText.toIntOrNull() ?: 7 else 0
        CredConfirmDialog(
            title = "Save Updated Bill?",
            message = "Updating ${billNumber.ifBlank { txn.billNumber }} will automatically adjust inventory stock, party ledger, and cashbook difference.",
            confirmLabel = strings.save,
            dismissLabel = strings.cancel,
            confirmColor = ObsidianPrimary,
            icon = Icons.AutoMirrored.Filled.ReceiptLong,
            onConfirm = {
                showConfirm = false
                onSaveEditedBill(
                    billNumber.ifBlank { txn.billNumber },
                    billDateMs,
                    creditDays,
                    editCart.toList(),
                    paymentMode,
                    paidAmt,
                    selectedParty,
                    noteText,
                    couponVal,
                    couponNoteText.trim()
                )
            },
            onDismiss = { showConfirm = false }
        )
    }

    SubScreenScaffold(
        title = "${strings.editBill} • ${txn.billNumber}",
        subtitle = if (isSale) "Update Sale Tax Invoice" else "Update Purchase Voucher",
        onBack = onBack
    ) { innerModifier ->
        LazyColumn(
            modifier = innerModifier.fillMaxSize().testTag("edit_bill_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                BillMetaCard(
                    strings = strings,
                    isSale = isSale,
                    totalBillsCount = 1,
                    todayBillsCount = 1,
                    billNumber = billNumber,
                    onBillNumberChange = { billNumber = it },
                    billDateMs = billDateMs,
                    onAdjustDateDays = { delta -> billDateMs = (billDateMs + delta * 24L * 60 * 60 * 1000L).coerceAtMost(System.currentTimeMillis()) },
                    billNumberError = if (editNumberTaken) com.example.ui.util.tx("Ye bill number pehle se hai", "This bill number is already used") else null,
                    onUseSuggestedNumber = if (editNumberTaken) ({ billNumber = txn.billNumber }) else null,
                    onPickDate = { picked -> billDateMs = picked.coerceAtMost(System.currentTimeMillis()) }
                )
            }

            item {
                PartyPickerCard(
                    title = if (isSale) strings.selectCustomer else strings.selectSupplier,
                    createButtonLabel = if (isSale) strings.createCustomer else strings.createSupplier,
                    allowWalkIn = isSale,
                    parties = relevantParties,
                    selectedParty = selectedParty,
                    isSupplierMode = !isSale,
                    onSelectParty = { selectedPartyId = it?.id },
                    onCreateNewParty = { onOpenCreateParty(if (isSale) "CUSTOMER" else "SUPPLIER") }
                )
            }

            item {
                ItemLookupBar(
                    strings = strings,
                    isSale = isSale,
                    query = itemQuery,
                    onQueryChange = { itemQuery = it },
                    matchingProducts = matchingProducts,
                    cartPiecesByProduct = cartPiecesByProduct,
                    showCreateItemButton = false,
                    onCreateNewItem = {},
                    onScanBarcode = { showScanner = true },
                    onPickProduct = { editQuickAdd = it }
                )
            }

            if (editCart.isNotEmpty()) {
                item {
                    CredBillPaperCard(
                        strings = strings,
                        profile = profile,
                        isSale = isSale,
                        isBoss = isBoss,
                        billNumber = billNumber.ifBlank { txn.billNumber },
                        billDateMs = billDateMs,
                        party = selectedParty,
                        cart = editCart.toList(),
                        paymentMode = paymentMode,
                        couponAmount = couponVal,
                        couponNote = couponNoteText.trim(),
                        paidAmount = paidNowText.toDoubleOrNull(),
                        onChangeLevel = { idx, newLvl ->
                            val ex = editCart[idx]
                            val otherPieces = editCart.filterIndexed { i, it -> i != idx && it.product.id == ex.product.id }.sumOf { it.totalPieces }
                            val avail = adjustedProducts.firstOrNull { it.id == ex.product.id }?.stockTotalPieces ?: ex.product.stockTotalPieces
                            if (!isSale || otherPieces + ex.quantity * ex.product.piecesInLevel(newLvl) <= avail) {
                                editCart[idx] = ex.copy(unitLevel = newLvl, customUnitPrice = null, customRateText = null)
                            }
                        },
                        onChangeQty = { idx, newQty ->
                            if (newQty <= 0L) {
                                editCart.removeAt(idx)
                            } else {
                                val ex = editCart[idx]
                                val otherPieces = editCart.filterIndexed { i, it -> i != idx && it.product.id == ex.product.id }.sumOf { it.totalPieces }
                                val avail = adjustedProducts.firstOrNull { it.id == ex.product.id }?.stockTotalPieces ?: ex.product.stockTotalPieces
                                if (!isSale || otherPieces + newQty * ex.product.piecesInLevel(ex.unitLevel) <= avail) {
                                    editCart[idx] = ex.copy(quantity = newQty)
                                }
                            }
                        },
                        onChangeCustomRate = { idx, rate, rateText ->
                            val ex = editCart[idx]
                            editCart[idx] = ex.copy(customUnitPrice = rate, customRateText = rateText)
                        },
                        onRemove = { idx -> editCart.removeAt(idx) },
                        onVerifyBossPin = onVerifyBossPin
                    )
                }

                if (hasOverStockError) {
                    item {
                        Surface(color = LossCrimsonBg, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Stock limit exceeded on edited quantities.",
                                color = LossCrimson,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                item {
                    val needsParty = (!isSale && selectedParty == null) ||
                        (isSale && (paymentMode == "UDHAR" || paymentMode == "PARTIAL") && selectedParty == null)
                    PaymentSettlementCard(
                        strings = strings,
                        isSale = isSale,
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
                        canSubmit = editCart.isNotEmpty() && !needsParty && !hasOverStockError && !editNumberTaken,
                        submitLabel = when {
                            hasOverStockError -> com.example.ui.util.tx("Stock kam hai", "Stock limit exceeded")
                            editNumberTaken -> com.example.ui.util.tx("Bill number badlo", "Change bill number")
                            else -> com.example.ui.util.tx("Badlav save karo", "Save changes to bill")
                        },
                        onSubmit = { showConfirm = true },
                        couponAmountText = couponAmountText,
                        onCouponAmountChange = { couponAmountText = it },
                        couponNoteText = couponNoteText,
                        onCouponNoteChange = { couponNoteText = it }
                    )
                }
            }
        }
    }
}
