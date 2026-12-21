package com.example.ui.screens

import com.example.ui.util.tx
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapHoriz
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
import com.example.data.model.BusinessProfile
import com.example.data.model.ExchangeLineItem
import com.example.data.model.Product
import com.example.data.model.StockExchangeDirection
import com.example.data.model.StockExchangeEntry
import com.example.data.model.StockExchangeStatus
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
import com.example.ui.theme.CredMonoMediumStyle
import com.example.ui.theme.CredOverlineStyle
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.LossCrimson
import com.example.ui.util.InvoicePdfGenerator
import com.example.ui.util.formatCompactInr
import com.example.ui.util.formatDateShort
import com.example.ui.util.formatInr
import com.example.ui.viewmodel.UiState

private enum class ExchangeFilterTab(val label: String) {
    ALL("All"),
    TAKEN_IN("Taken In"),
    GIVEN_OUT("Given Out"),
    OPEN("Open"),
    SETTLED("Settled")
}

@Composable
fun StockExchangeScreen(
    exchangesState: UiState<List<StockExchangeEntry>>,
    products: List<Product>,
    profile: BusinessProfile? = null,
    isBoss: Boolean,
    improvizedMode: Boolean = false,
    onCreateExchange: (StockExchangeEntry) -> Unit,
    onSettleWithGoods: (entry: StockExchangeEntry, returnPieces: Long, note: String) -> Unit,
    onSettleWithCash: (entry: StockExchangeEntry, cashAmount: Double, mode: String, note: String) -> Unit,
    onDeleteExchange: (String) -> Unit,
    onShowMessage: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    val allEntries = (exchangesState as? UiState.Success)?.data.orEmpty()

    var selectedTab by remember { mutableStateOf(ExchangeFilterTab.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var showCreateDialog by remember { mutableStateOf(false) }
    var goodsSettleTarget by remember { mutableStateOf<StockExchangeEntry?>(null) }
    var cashSettleTarget by remember { mutableStateOf<StockExchangeEntry?>(null) }
    var nilBillTarget by remember { mutableStateOf<StockExchangeEntry?>(null) }
    var deleteTarget by remember { mutableStateOf<StockExchangeEntry?>(null) }

    val openOweValue = remember(allEntries) {
        allEntries.filter { it.direction == StockExchangeDirection.TAKEN_FROM_OTHER && !it.isFullySettled() }
            .sumOf { it.remainingValueApprox() }
    }
    val openLentValue = remember(allEntries) {
        allEntries.filter { it.direction == StockExchangeDirection.GIVEN_TO_OTHER && !it.isFullySettled() }
            .sumOf { it.remainingValueApprox() }
    }

    val filteredEntries = remember(allEntries, selectedTab, searchQuery) {
        val q = searchQuery.trim()
        allEntries.filter { entry ->
            val tabOk = when (selectedTab) {
                ExchangeFilterTab.ALL -> true
                ExchangeFilterTab.TAKEN_IN -> entry.direction == StockExchangeDirection.TAKEN_FROM_OTHER
                ExchangeFilterTab.GIVEN_OUT -> entry.direction == StockExchangeDirection.GIVEN_TO_OTHER
                ExchangeFilterTab.OPEN -> !entry.isFullySettled()
                ExchangeFilterTab.SETTLED -> entry.isFullySettled()
            }
            val queryOk = q.isBlank() ||
                entry.counterpartyShopName.contains(q, ignoreCase = true) ||
                entry.productName.contains(q, ignoreCase = true) ||
                entry.itemsSummary.contains(q, ignoreCase = true) ||
                entry.notes.contains(q, ignoreCase = true)
            tabOk && queryOk
        }
    }

    if (showCreateDialog) {
        CreateStockExchangeDialog(
            products = products,
            improvizedMode = improvizedMode,
            onConfirm = { newEntry ->
                showCreateDialog = false
                onCreateExchange(newEntry)
            },
            onDismiss = { showCreateDialog = false }
        )
    }

    goodsSettleTarget?.let { target ->
        SettleGoodsExchangeDialog(
            entry = target,
            onConfirm = { returnPieces, note ->
                goodsSettleTarget = null
                onSettleWithGoods(target, returnPieces, note)
            },
            onDismiss = { goodsSettleTarget = null }
        )
    }

    cashSettleTarget?.let { target ->
        SettleCashExchangeDialog(
            entry = target,
            onConfirm = { amount, mode, note ->
                cashSettleTarget = null
                onSettleWithCash(target, amount, mode, note)
            },
            onDismiss = { cashSettleTarget = null }
        )
    }

    nilBillTarget?.let { target ->
        NilBillPreviewDialog(
            entry = target,
            profile = profile,
            onShowMessage = onShowMessage,
            onDismiss = { nilBillTarget = null }
        )
    }

    deleteTarget?.let { target ->
        CredConfirmDialog(
            title = "Delete Exchange Entry?",
            message = "Removes ${target.counterpartyShopName} (${target.effectiveItemsSummary()}) from B2B ledger without altering current stock.",
            confirmLabel = "Delete",
            dismissLabel = "Cancel",
            confirmColor = LossCrimson,
            icon = Icons.Default.DeleteOutline,
            onConfirm = {
                deleteTarget = null
                onDeleteExchange(target.id)
            },
            onDismiss = { deleteTarget = null }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("stock_exchange_screen")
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero Header Card
            item {
                CredElevatedCard(
                    borderColor = palette.accentBlue.copy(alpha = 0.35f)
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
                                rawJsonRes = R.raw.anim_exchange_flow,
                                centerVectorRes = R.drawable.ic_b2b_exchange,
                                size = 56.dp,
                                contentDescription = "B2B Stock Exchange"
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "SEMI-WHOLESALER B2B EXCHANGE",
                                    style = CredOverlineStyle,
                                    color = palette.accentBlue
                                )
                                Text(
                                    text = tx("Saman ke badle Saman ya Paisa", "Goods for goods or cash"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Black,
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = "Borrow from nearby shops or lend short stock — settle with Goods or Cash/UPI.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = AuroraAmber.copy(alpha = if (palette.isDark) 0.18f else 0.10f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, AuroraAmber.copy(alpha = 0.3f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "I OWE SHOPS",
                                        style = CredOverlineStyle.copy(fontSize = 9.sp),
                                        color = palette.accentAmber
                                    )
                                    Text(
                                        text = formatCompactInr(openOweValue),
                                        style = CredMonoMediumStyle.copy(fontSize = 17.sp),
                                        fontWeight = FontWeight.Black,
                                        color = palette.textPrimary
                                    )
                                }
                            }
                            Surface(
                                color = AuroraEmerald.copy(alpha = if (palette.isDark) 0.18f else 0.10f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, AuroraEmerald.copy(alpha = 0.3f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "SHOPS OWE ME",
                                        style = CredOverlineStyle.copy(fontSize = 9.sp),
                                        color = palette.accentEmerald
                                    )
                                    Text(
                                        text = formatCompactInr(openLentValue),
                                        style = CredMonoMediumStyle.copy(fontSize = 17.sp),
                                        fontWeight = FontWeight.Black,
                                        color = palette.textPrimary
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = { showCreateDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AuroraBlue,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("stock_exchange_new_btn")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("New Shop Stock Exchange", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }

            // Search + Filter Chips
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search partner shop or item...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("stock_exchange_search_input")
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ExchangeFilterTab.entries) { tab ->
                        val selected = selectedTab == tab
                        FilterChip(
                            selected = selected,
                            onClick = { selectedTab = tab },
                            label = {
                                Text(
                                    text = tab.label,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AuroraBlue,
                                selectedLabelColor = NeoOnAccent,
                                containerColor = palette.cardMuted,
                                labelColor = palette.textPrimary
                            ),
                            modifier = Modifier.testTag("exchange_tab_${tab.name.lowercase()}")
                        )
                    }
                }
            }

            if (filteredEntries.isEmpty()) {
                item {
                    EmptyStateVectorCard(
                        title = "No B2B Stock Exchanges Yet",
                        subtitle = "Log short-term stock borrowed from or lent to nearby semi-wholesaler shops, and settle later by goods or cash.",
                        rawJsonRes = R.raw.anim_exchange_flow,
                        vectorRes = R.drawable.ic_b2b_exchange
                    )
                }
            } else {
                items(filteredEntries, key = { it.id }) { entry ->
                    val isTakenIn = entry.direction == StockExchangeDirection.TAKEN_FROM_OTHER
                    val settled = entry.isFullySettled()
                    val accent = when {
                        settled -> AuroraEmerald
                        isTakenIn -> AuroraAmber
                        else -> AuroraBlue
                    }

                    CredElevatedCard(
                        borderColor = accent.copy(alpha = 0.38f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("exchange_card_${entry.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Surface(
                                        color = accent.copy(alpha = if (palette.isDark) 0.22f else 0.12f),
                                        shape = CircleShape,
                                        modifier = Modifier.size(38.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = if (isTakenIn) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,
                                                contentDescription = null,
                                                tint = accent,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    Column {
                                        Text(
                                            text = entry.counterpartyShopName,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = palette.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = (if (isTakenIn) "Borrowed Stock (+In)" else "Lent Stock (−Out)") +
                                                " • ${formatDateShort(entry.exchangeDateMs)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = accent,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Surface(
                                    color = accent.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Text(
                                        text = when (entry.status) {
                                            StockExchangeStatus.SETTLED_GOODS -> "SETTLED GOODS"
                                            StockExchangeStatus.SETTLED_CASH -> "SETTLED CASH"
                                            StockExchangeStatus.PARTIAL -> "PARTIAL"
                                            else -> "OPEN"
                                        },
                                        style = CredOverlineStyle.copy(fontSize = 8.5.sp),
                                        color = accent,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            val parsedLines = remember(entry.itemsJson, entry.productId, entry.quantity) { entry.parseItems() }
                            Surface(
                                color = palette.cardMuted,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (parsedLines.size > 1) "${parsedLines.size} ITEMS • ${entry.totalPieces} base" else entry.productName,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = palette.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = formatInr(entry.totalValueInr),
                                                style = CredMonoMediumStyle,
                                                fontWeight = FontWeight.Black,
                                                color = palette.textPrimary
                                            )
                                            if (entry.settledCashInr > 0.0) {
                                                Text(
                                                    text = "Cash: ${formatInr(entry.settledCashInr)}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = palette.accentEmerald
                                                )
                                            }
                                        }
                                    }
                                    if (parsedLines.size > 1) {
                                        parsedLines.forEach { line ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = "• ${line.productName} (${line.quantity} ${line.unitName} = ${line.totalPieces} base)",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = palette.textSecondary,
                                                    modifier = Modifier.weight(1f),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = formatInr(line.lineValueInr),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = palette.textPrimary
                                                )
                                            }
                                        }
                                    } else {
                                        Text(
                                            text = "Qty: ${entry.quantity} ${entry.unitName} (${entry.totalPieces} base)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.textSecondary
                                        )
                                    }
                                    Text(
                                        text = "Remaining: ${entry.remainingPieces()} base",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = accent
                                    )
                                }
                            }

                            if (entry.notes.isNotBlank()) {
                                Text(
                                    text = "Note: ${entry.notes}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary
                                )
                            }

                            HorizontalDivider(color = palette.border.copy(alpha = 0.6f))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (!settled) {
                                    OutlinedButton(
                                        onClick = { goodsSettleTarget = entry },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, AuroraBlue.copy(alpha = 0.5f)),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("exchange_settle_goods_${entry.id}")
                                    ) {
                                        Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(15.dp), tint = palette.accentBlue)
                                        Spacer(Modifier.width(3.dp))
                                        Text(
                                            text = if (isTakenIn) "Return" else "Receive",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = palette.accentBlue,
                                            maxLines = 1
                                        )
                                    }
                                    Button(
                                        onClick = { cashSettleTarget = entry },
                                        colors = ButtonDefaults.buttonColors(containerColor = AuroraEmerald, contentColor = Color.White),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("exchange_settle_cash_${entry.id}")
                                    ) {
                                        Icon(Icons.Default.CurrencyRupee, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(3.dp))
                                        Text(
                                            text = if (isTakenIn) "Pay ₹" else "Take ₹",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1
                                        )
                                    }
                                } else {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = palette.accentEmerald, modifier = Modifier.size(18.dp))
                                        Text(
                                            text = "Fully Settled",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = palette.accentEmerald
                                        )
                                    }
                                }
                                OutlinedButton(
                                    onClick = { nilBillTarget = entry },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("exchange_nil_bill_${entry.id}")
                                ) {
                                    Icon(Icons.Default.ReceiptLong, contentDescription = "View Nil Bill", modifier = Modifier.size(16.dp), tint = palette.accentPurple)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Nil Bill", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = palette.accentPurple)
                                }
                                if (isBoss) {
                                    IconButton(
                                        onClick = { deleteTarget = entry },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("exchange_delete_${entry.id}")
                                    ) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete exchange", tint = LossCrimson)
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
private fun CreateStockExchangeDialog(
    products: List<Product>,
    improvizedMode: Boolean,
    onConfirm: (StockExchangeEntry) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalIbmsPalette.current
    var direction by remember { mutableStateOf(StockExchangeDirection.TAKEN_FROM_OTHER) }
    var shopName by remember { mutableStateOf("") }
    var shopPhone by remember { mutableStateOf("") }
    val addedLines = remember { mutableStateListOf<ExchangeLineItem>() }
    var selectedProduct by remember { mutableStateOf<Product?>(null) }
    var selectedLevel by remember { mutableStateOf(UnitLevel.LEVEL_1) }
    var qtyText by remember { mutableStateOf("1") }
    var unitRateText by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var showProductPicker by remember { mutableStateOf(false) }
    var showScanner by remember { mutableStateOf(false) }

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
                        selectedProduct = matched
                        val lvl = matched.preferredDisplayUnit(improvizedMode)
                        selectedLevel = lvl
                        val defaultRate = matched.effectiveCpForLevel(lvl).takeIf { it > 0.0 }
                            ?: matched.effectiveSpForLevel(lvl)
                        unitRateText = if (defaultRate > 0.0) defaultRate.toLong().toString() else ""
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
        isSale = direction == StockExchangeDirection.GIVEN_TO_OTHER,
        products = products,
        onSelectProduct = { prod ->
            selectedProduct = prod
            val lvl = prod.preferredDisplayUnit(improvizedMode)
            selectedLevel = lvl
            val defaultRate = prod.effectiveCpForLevel(lvl).takeIf { it > 0.0 } ?: prod.effectiveSpForLevel(lvl)
            unitRateText = if (defaultRate > 0.0) defaultRate.toLong().toString() else ""
            showProductPicker = false
        },
        onOpenScanner = {
            showProductPicker = false
            showScanner = true
        },
        onDismiss = { showProductPicker = false }
    )

    val qty = qtyText.toLongOrNull()?.coerceAtLeast(0L) ?: 0L
    val prod = selectedProduct
    val perUnit = prod?.piecesInLevel(selectedLevel)?.coerceAtLeast(1L) ?: 1L
    val currentPieces = qty * perUnit
    val unitRate = unitRateText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val currentVal = unitRate * qty

    val pendingDraftLine = if (prod != null && qty > 0L) {
        ExchangeLineItem(
            productId = prod.id,
            productName = prod.name,
            itemCode = prod.itemCode,
            unitLevel = selectedLevel.levelNumber,
            unitName = prod.unitName(selectedLevel),
            quantity = qty,
            piecesPerUnit = perUnit,
            totalPieces = currentPieces,
            unitValueInr = unitRate,
            lineValueInr = currentVal
        )
    } else null

    val previewLines = remember(addedLines.toList(), pendingDraftLine) {
        if (pendingDraftLine != null) addedLines + pendingDraftLine else addedLines.toList()
    }
    val stockExceedMsg = remember(previewLines, products, direction) {
        if (direction != StockExchangeDirection.GIVEN_TO_OTHER) null
        else {
            val grouped = previewLines.groupBy { it.productId }
            grouped.entries.firstNotNullOfOrNull { (pid, lines) ->
                val p = products.firstOrNull { it.id == pid } ?: return@firstNotNullOfOrNull null
                val req = lines.sumOf { it.totalPieces }
                if (req > p.stockTotalPieces) {
                    "Not enough ${p.name} stock to lend: available ${p.stockTotalPieces} ${p.unit1Name}, requested $req."
                } else null
            }
        }
    }
    val canAddLine = pendingDraftLine != null && (direction == StockExchangeDirection.TAKEN_FROM_OTHER || stockExceedMsg == null)
    val canSave = shopName.trim().isNotBlank() && previewLines.isNotEmpty() && stockExceedMsg == null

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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "New Multi-Item B2B Stock Exchange",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = palette.textPrimary
                )

                // Direction toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        StockExchangeDirection.TAKEN_FROM_OTHER to "Borrowed (+Stock)",
                        StockExchangeDirection.GIVEN_TO_OTHER to "Lent (−Stock)"
                    ).forEach { (dir, label) ->
                        val active = direction == dir
                        Surface(
                            onClick = { direction = dir },
                            color = if (active) AuroraBlue else palette.cardMuted,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (active) AuroraBlue else palette.border),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (active) NeoOnAccent else palette.textPrimary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = shopName,
                    onValueChange = { shopName = it },
                    label = { Text("Partner Shop Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("exchange_shop_name_input")
                )
                OutlinedTextField(
                    value = shopPhone,
                    onValueChange = { shopPhone = it.filter { ch -> ch.isDigit() || ch == '+' }.take(15) },
                    label = { Text("Shop Phone (Optional)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )

                if (addedLines.isNotEmpty()) {
                    Surface(
                        color = palette.cardMuted,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, palette.accentBlue.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "EXCHANGE CART (${addedLines.size} ITEMS)",
                                style = CredOverlineStyle.copy(fontSize = 9.sp),
                                color = palette.accentBlue
                            )
                            addedLines.forEachIndexed { idx, line ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${idx + 1}. ${line.productName}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${line.quantity} ${line.unitName} (${line.totalPieces} base) • ${formatInr(line.lineValueInr)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.textSecondary
                                        )
                                    }
                                    IconButton(
                                        onClick = { addedLines.removeAt(idx) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = "Remove item", tint = LossCrimson, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = { showProductPicker = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("exchange_pick_product_btn")
                ) {
                    Icon(Icons.Default.Inventory2, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = prod?.let { "${it.name} (${it.formattedStockSummary(improvizedMode)})" }
                            ?: if (addedLines.isEmpty()) "Select Product from Stock *" else "+ Pick Another Product",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (prod != null) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(prod.displayLevels(improvizedMode)) { lvl ->
                            val selected = selectedLevel == lvl
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    selectedLevel = lvl
                                    val defaultRate = prod.effectiveCpForLevel(lvl).takeIf { it > 0.0 } ?: prod.effectiveSpForLevel(lvl)
                                    unitRateText = if (defaultRate > 0.0) defaultRate.toLong().toString() else ""
                                },
                                label = { Text(prod.unitName(lvl), fontWeight = FontWeight.Bold) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = qtyText,
                            onValueChange = { qtyText = it.filter(Char::isDigit).take(6) },
                            label = { Text("Qty (${prod.unitName(selectedLevel)})") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("exchange_qty_input")
                        )
                        OutlinedTextField(
                            value = unitRateText,
                            onValueChange = { unitRateText = it.filter { c -> c.isDigit() || c == '.' }.take(10) },
                            label = { Text("Agreed Rate ₹") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("exchange_rate_input")
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            if (pendingDraftLine != null) {
                                addedLines.add(pendingDraftLine)
                                selectedProduct = null
                                qtyText = "1"
                                unitRateText = ""
                            }
                        },
                        enabled = canAddLine,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("exchange_add_line_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Add Item to Exchange Cart", fontWeight = FontWeight.Bold)
                    }
                }

                if (stockExceedMsg != null) {
                    Text(
                        text = stockExceedMsg,
                        style = MaterialTheme.typography.labelSmall,
                        color = LossCrimson,
                        fontWeight = FontWeight.Bold
                    )
                } else if (previewLines.isNotEmpty()) {
                    val sumPieces = previewLines.sumOf { it.totalPieces }
                    val sumValue = previewLines.sumOf { it.lineValueInr }
                    Text(
                        text = "Total (${previewLines.size} items): ${if (direction == StockExchangeDirection.TAKEN_FROM_OTHER) "+" else "−"}$sumPieces base units • Value ${formatInr(sumValue)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.accentEmerald,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it.take(200) },
                    label = { Text("Remark / Due Promise (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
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
                            if (previewLines.isNotEmpty()) {
                                val first = previewLines.first()
                                val summaryText = previewLines.joinToString(", ") {
                                    "${it.quantity} ${it.unitName} ${it.productName}"
                                }.take(300)
                                onConfirm(
                                    StockExchangeEntry(
                                        direction = direction,
                                        counterpartyShopName = shopName.trim(),
                                        counterpartyPhone = shopPhone.trim(),
                                        productId = first.productId,
                                        productName = if (previewLines.size == 1) first.productName else "${first.productName} +${previewLines.size - 1} more",
                                        itemCode = first.itemCode,
                                        unitLevel = first.unitLevel,
                                        unitName = first.unitName,
                                        quantity = first.quantity,
                                        piecesPerUnit = first.piecesPerUnit,
                                        totalPieces = previewLines.sumOf { it.totalPieces },
                                        unitValueInr = first.unitValueInr,
                                        totalValueInr = previewLines.sumOf { it.lineValueInr },
                                        exchangeDateMs = System.currentTimeMillis(),
                                        notes = notes.trim(),
                                        itemsSummary = summaryText,
                                        itemsJson = StockExchangeEntry.encodeItems(previewLines)
                                    )
                                )
                            }
                        },
                        enabled = canSave,
                        colors = ButtonDefaults.buttonColors(containerColor = AuroraBlue, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1.4f).height(48.dp).testTag("exchange_save_btn")
                    ) {
                        Text("Save Exchange", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettleGoodsExchangeDialog(
    entry: StockExchangeEntry,
    onConfirm: (returnPieces: Long, note: String) -> Unit,
    onDismiss: () -> Unit
) {
    val remaining = entry.remainingPieces()
    var piecesText by remember { mutableStateOf(remaining.toString()) }
    var noteText by remember { mutableStateOf("") }
    val parsedPieces = piecesText.toLongOrNull() ?: 0L
    val isTakenIn = entry.direction == StockExchangeDirection.TAKEN_FROM_OTHER

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isTakenIn) "Return Goods to ${entry.counterpartyShopName}" else "Receive Goods Back",
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "${entry.productName} • Pending: $remaining base units (${entry.unitName} × ${entry.piecesPerUnit})",
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = piecesText,
                    onValueChange = { piecesText = it.filter(Char::isDigit).take(8) },
                    label = { Text("Base Units Settled (Max $remaining)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("exchange_settle_goods_qty")
                )
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it.take(120) },
                    label = { Text("Note (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(parsedPieces, noteText.trim()) },
                enabled = parsedPieces in 1L..remaining,
                colors = ButtonDefaults.buttonColors(containerColor = AuroraBlue, contentColor = Color.White),
                modifier = Modifier.testTag("exchange_settle_goods_confirm")
            ) {
                Text("Confirm & Sync Stock", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun SettleCashExchangeDialog(
    entry: StockExchangeEntry,
    onConfirm: (cashAmount: Double, mode: String, note: String) -> Unit,
    onDismiss: () -> Unit
) {
    val approxVal = entry.remainingValueApprox().let { if (it > 0.0) it else entry.totalValueInr }
    var amountText by remember { mutableStateOf(if (approxVal > 0.0) approxVal.toLong().toString() else "") }
    var mode by remember { mutableStateOf("CASH") }
    var noteText by remember { mutableStateOf("") }
    val parsedAmt = amountText.toDoubleOrNull() ?: 0.0
    val isTakenIn = entry.direction == StockExchangeDirection.TAKEN_FROM_OTHER

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isTakenIn) "Pay ${entry.counterpartyShopName}" else "Receive Cash/UPI",
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "${entry.productName} • Remaining Value ~ ${formatInr(approxVal)}",
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' }.take(10) },
                    label = { Text("Settlement Amount (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("exchange_settle_cash_amt")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("CASH" to "Cash", "MONEY_TRANSFER" to "UPI / Bank").forEach { (m, lbl) ->
                        FilterChip(
                            selected = mode == m,
                            onClick = { mode = m },
                            label = { Text(lbl, fontWeight = FontWeight.Bold) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it.take(120) },
                    label = { Text("UTR / Remark (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(parsedAmt, mode, noteText.trim()) },
                enabled = parsedAmt > 0.0,
                colors = ButtonDefaults.buttonColors(containerColor = AuroraEmerald, contentColor = Color.White),
                modifier = Modifier.testTag("exchange_settle_cash_confirm")
            ) {
                Text("Settle & Log Cashbook", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun NilBillPreviewDialog(
    entry: StockExchangeEntry,
    profile: BusinessProfile?,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalIbmsPalette.current
    val isTakenIn = entry.direction == StockExchangeDirection.TAKEN_FROM_OTHER
    val lines = remember(entry) { entry.parseItems() }
    val directionLabel = if (isTakenIn) "BORROWED STOCK (INWARD)" else "LENT STOCK (OUTWARD)"

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = palette.card,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .testTag("exchange_nil_bill_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "NIL BILL • DELIVERY CHALLAN",
                        style = CredOverlineStyle,
                        color = palette.accentPurple
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = palette.textSecondary)
                    }
                }
                Text(
                    text = entry.counterpartyShopName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = palette.textPrimary
                )
                Text(
                    text = "$directionLabel • ${formatDateShort(entry.exchangeDateMs)}" +
                        if (entry.counterpartyPhone.isNotBlank()) " • ${entry.counterpartyPhone}" else "",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = palette.textSecondary
                )

                HorizontalDivider(color = palette.border)

                lines.forEachIndexed { idx, line ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${idx + 1}. ${line.productName}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "${line.quantity} ${line.unitName} (${line.totalPieces} base units)",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary
                            )
                        }
                        Text(
                            text = "₹0.00",
                            style = CredMonoMediumStyle,
                            color = palette.accentEmerald
                        )
                    }
                }

                HorizontalDivider(color = palette.border)

                Surface(
                    color = palette.accentPurple.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "Net Payable / Invoice Value: ₹0.00 (NIL BILL - STOCK EXCHANGE)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Black,
                            color = palette.textPrimary
                        )
                        Text(
                            text = "Reference Value Only: ${formatInr(entry.totalValueInr)} • Status: ${entry.status}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            InvoicePdfGenerator.shareStockExchangeText(
                                context = context,
                                entry = entry,
                                profile = profile
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accentEmerald, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("exchange_nil_bill_share_btn")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("WhatsApp", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                    }
                    Button(
                        onClick = {
                            InvoicePdfGenerator.createAndShareStockExchangePdf(
                                context = context,
                                entry = entry,
                                profile = profile
                            ).onFailure { onShowMessage(it.localizedMessage ?: "PDF failed") }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accentBlue, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("exchange_nil_bill_pdf_btn")
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Nil PDF", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            InvoicePdfGenerator.printStockExchangePdf(
                                context = context,
                                entry = entry,
                                profile = profile
                            ).onFailure { onShowMessage(it.localizedMessage ?: "Print failed") }
                        },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .weight(0.9f)
                            .heightIn(min = 48.dp)
                            .testTag("exchange_nil_bill_print_btn")
                    ) {
                        Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp), tint = palette.accentPurple)
                        Spacer(Modifier.width(4.dp))
                        Text("Print", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = palette.accentPurple, maxLines = 1)
                    }
                }
            }
        }
    }
}

