package com.example.ui.screens

import com.example.ui.util.tx
import com.example.ui.theme.NeoOnAccent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import com.example.ui.neo.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import com.example.R
import com.example.ui.theme.AuroraAmber
import com.example.ui.theme.AuroraBlue
import com.example.ui.theme.AuroraEmerald
import com.example.ui.theme.AuroraPurple
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.util.GstinValidator
import com.example.data.model.AppLanguage
import com.example.data.model.CashbookEntry
import com.example.data.model.KhataParty
import com.example.data.model.RouteDay
import com.example.ui.components.CredBracketCard
import com.example.ui.components.CredCircleBadge
import com.example.ui.components.CredCircleTextBadge
import com.example.ui.components.CredConfirmDialog
import com.example.ui.components.CredElevatedCard
import com.example.ui.components.CredObsidianCard
import com.example.ui.components.EmptyStateVectorCard
import com.example.ui.components.ListSkeletonView
import com.example.ui.components.SubScreenScaffold
import com.example.ui.components.TrainingTipBanner
import com.example.ui.localization.Strings
import com.example.ui.theme.BorderObsidian
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltOnContainer
import com.example.ui.theme.CoralSecondary
import com.example.ui.theme.CredMonoLargeStyle
import com.example.ui.theme.CredMonoMediumStyle
import com.example.ui.theme.CredOverlineStyle
import com.example.ui.theme.CrimsonBrightOnDark
import com.example.ui.theme.GoldBrightOnDark
import com.example.ui.theme.InkMutedOnDark
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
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
import com.example.ui.util.formatInr
import com.example.ui.util.formatTimestamp
import com.example.ui.viewmodel.UiState
import kotlin.math.abs

@Composable
fun CashbookScreen(
    strings: Strings,
    cashbookState: UiState<List<CashbookEntry>>,
    isBoss: Boolean,
    trainingMode: Boolean,
    parties: List<KhataParty> = emptyList(),
    onQuickPartySettle: (KhataParty, Double, String, String) -> Unit = { _, _, _, _ -> },
    onOpenAddCashEntry: () -> Unit,
    onDeleteCashEntry: (String) -> Unit
) {
    val palette = LocalIbmsPalette.current
    val entries = (cashbookState as? UiState.Success)?.data ?: emptyList()
    var filter by remember { mutableStateOf("ALL") }
    var entryToDelete by remember { mutableStateOf<CashbookEntry?>(null) }

    // Smart Dues Command Panel state
    var duesExpanded by remember { mutableStateOf(true) }
    var duesTab by remember { mutableStateOf("SUPPLIERS") } // SUPPLIERS | CUSTOMERS
    var onlyTodayRoute by remember { mutableStateOf(false) }
    var settleTargetParty by remember { mutableStateOf<KhataParty?>(null) }

    val todayCode = remember { RouteDay.todayCode() }
    val suppliersDue = remember(parties, onlyTodayRoute, todayCode) {
        parties
            .filter { it.partyType == "SUPPLIER" && it.balance < -0.5 }
            .filter { p ->
                if (!onlyTodayRoute) true
                else RouteDay.fromCode(p.routeDay).code.equals(todayCode, ignoreCase = true)
            }
            .sortedBy { it.balance } // most negative (largest payable) first
    }
    val allSuppliersDueCount = remember(parties) {
        parties.count { it.partyType == "SUPPLIER" && it.balance < -0.5 }
    }
    val allSuppliersDueTotal = remember(parties) {
        parties.filter { it.partyType == "SUPPLIER" && it.balance < -0.5 }.sumOf { abs(it.balance) }
    }
    val customersUdhar = remember(parties) {
        parties
            .filter { it.partyType != "SUPPLIER" && it.balance > 0.5 }
            .sortedByDescending { it.balance }
    }
    val customersUdharTotal = remember(customersUdhar) {
        customersUdhar.sumOf { it.balance }
    }

    settleTargetParty?.let { target ->
        val isSupplier = target.partyType == "SUPPLIER"
        val dueAmt = abs(target.balance)
        var amtText by remember(target.id) { mutableStateOf(dueAmt.toLong().toString()) }
        var mode by remember(target.id) { mutableStateOf("CASH") }
        var noteText by remember(target.id) {
            mutableStateOf(if (isSupplier) "Supplier Payment from Cashbook" else tx("Udhar Recovery in Cashbook", "Credit recovery in cashbook"))
        }
        val parsedAmt = amtText.toDoubleOrNull() ?: 0.0

        AlertDialog(
            onDismissRequest = { settleTargetParty = null },
            containerColor = palette.card,
            title = {
                Text(
                    text = if (isSupplier) "Pay Supplier: ${target.name}" else tx("Collect Udhar: ${target.name}", "Collect credit: ${target.name}"),
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.textPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = (if (isSupplier) "Current Payable Due: " else tx("Customer Udhar Due: ", "Customer credit due: ")) + formatInr(dueAmt),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isSupplier) LossCrimson else AuroraEmerald
                    )
                    OutlinedTextField(
                        value = amtText,
                        onValueChange = { amtText = it.filter { ch -> ch.isDigit() || ch == '.' }.take(10) },
                        label = { Text("Amount (₹) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("cashbook_settle_amount_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("CASH" to "Cash", "UPI" to "UPI", "MONEY_TRANSFER" to "Bank").forEach { (mCode, mLabel) ->
                            FilterChip(
                                selected = mode == mCode,
                                onClick = { mode = mCode },
                                label = { Text(mLabel, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.accentPurple,
                                    selectedLabelColor = NeoOnAccent,
                                    containerColor = palette.cardMuted
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it.take(160) },
                        label = { Text("Remark / UTR (Optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (parsedAmt > 0.0) {
                            onQuickPartySettle(target, parsedAmt, mode, noteText.trim())
                            settleTargetParty = null
                        }
                    },
                    enabled = parsedAmt > 0.0,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSupplier) LossCrimson else AuroraEmerald,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("cashbook_settle_confirm_btn")
                ) {
                    Text(if (isSupplier) "Pay & Log Out" else "Collect & Log In", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { settleTargetParty = null }) { Text(strings.cancel) }
            }
        )
    }

    entryToDelete?.let { target ->
        CredConfirmDialog(
            title = "Delete Cashbook Entry?",
            message = "Remove ${target.type} entry of ${formatInr(target.amount)} (${target.description.ifBlank { target.category }})?",
            confirmLabel = strings.deleteProduct,
            dismissLabel = strings.cancel,
            confirmColor = LossCrimson,
            icon = Icons.Default.DeleteOutline,
            onConfirm = {
                onDeleteCashEntry(target.id)
                entryToDelete = null
            },
            onDismiss = { entryToDelete = null }
        )
    }

    val totalIn = remember(entries) { entries.filter { it.type == "IN" }.sumOf { it.amount } }
    val totalOut = remember(entries) { entries.filter { it.type == "OUT" }.sumOf { it.amount } }
    val netBalance = totalIn - totalOut

    val filtered = remember(entries, filter) {
        when (filter) {
            "IN" -> entries.filter { it.type == "IN" }
            "OUT" -> entries.filter { it.type == "OUT" }
            "CASH" -> entries.filter { it.mode == "CASH" }
            "BANK" -> entries.filter { it.mode != "CASH" }
            else -> entries
        }
    }

    Box(modifier = Modifier.fillMaxSize().testTag("cashbook_screen")) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (trainingMode) {
                item {
                    TrainingTipBanner(
                        visible = true,
                        text = tx("Tip: Har Sale, Purchase, Settlement aur Cashbook se 1-tap Pay/Collect directly aapke Galla aur Party Khata dono update karta hai.", "Tip: Every sale, purchase, settlement and 1-tap Pay/Collect updates both your cashbook and party ledger.")
                    )
                }
            }

            item {
                CredObsidianCard(elevation = 10.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = strings.cashInHand.uppercase(),
                            style = CredOverlineStyle,
                            color = GoldBrightOnDark
                        )
                        Text(
                            text = formatInr(netBalance),
                            style = CredMonoLargeStyle,
                            color = ObsidianOnPrimary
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
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).fillMaxHeight()
                            ) {
                                Column(modifier = Modifier.padding(11.dp)) {
                                    Text("CASH IN", style = CredOverlineStyle, color = SkyBrightOnDark)
                                    Text(
                                        text = "+${formatCompactInr(totalIn)}",
                                        style = CredMonoMediumStyle,
                                        color = ObsidianOnPrimary
                                    )
                                }
                            }
                            Surface(
                                color = ObsidianElevated,
                                border = BorderStroke(1.dp, BorderObsidian),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).fillMaxHeight()
                            ) {
                                Column(modifier = Modifier.padding(11.dp)) {
                                    Text("CASH OUT", style = CredOverlineStyle, color = CrimsonBrightOnDark)
                                    Text(
                                        text = "-${formatCompactInr(totalOut)}",
                                        style = CredMonoMediumStyle,
                                        color = ObsidianOnPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Smart Payables & Udhar Command Panel
            if (allSuppliersDueCount > 0 || customersUdhar.isNotEmpty()) {
                item {
                    CredElevatedCard(
                        elevation = 6.dp,
                        borderColor = palette.accentPurple.copy(alpha = 0.28f),
                        modifier = Modifier.fillMaxWidth().testTag("cashbook_dues_panel")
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
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Payments, contentDescription = null, tint = palette.accentPurple, modifier = Modifier.size(20.dp))
                                    Column {
                                        Text(
                                            text = tx("PAYABLES & UDHAR ADJUSTMENT", "PAYABLES & CREDIT ADJUSTMENT"),
                                            style = CredOverlineStyle,
                                            color = palette.accentPurple
                                        )
                                        Text(
                                            text = "Pay: ${formatCompactInr(allSuppliersDueTotal)} • Collect: ${formatCompactInr(customersUdharTotal)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.textSecondary
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { duesExpanded = !duesExpanded },
                                    modifier = Modifier.testTag("cashbook_dues_toggle_btn")
                                ) {
                                    Icon(
                                        imageVector = if (duesExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = if (duesExpanded) "Collapse Dues Panel" else "Expand Dues Panel",
                                        tint = palette.textSecondary
                                    )
                                }
                            }

                            AnimatedVisibility(visible = duesExpanded) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        FilterChip(
                                            selected = duesTab == "SUPPLIERS",
                                            onClick = { duesTab = "SUPPLIERS" },
                                            label = {
                                                Text(
                                                    text = "Suppliers Due ($allSuppliersDueCount)",
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = LossCrimson,
                                                selectedLabelColor = NeoOnAccent,
                                                containerColor = palette.cardMuted
                                            ),
                                            modifier = Modifier.weight(1f).testTag("cashbook_tab_suppliers")
                                        )
                                        FilterChip(
                                            selected = duesTab == "CUSTOMERS",
                                            onClick = { duesTab = "CUSTOMERS" },
                                            label = {
                                                Text(
                                                    text = tx("Customers Udhar (${customersUdhar.size})", "Customer credit (${customersUdhar.size})"),
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = AuroraEmerald,
                                                selectedLabelColor = NeoOnAccent,
                                                containerColor = palette.cardMuted
                                            ),
                                            modifier = Modifier.weight(1f).testTag("cashbook_tab_customers")
                                        )
                                    }

                                    if (duesTab == "SUPPLIERS") {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            FilterChip(
                                                selected = onlyTodayRoute,
                                                onClick = { onlyTodayRoute = !onlyTodayRoute },
                                                leadingIcon = {
                                                    Icon(Icons.Default.Route, contentDescription = null, modifier = Modifier.size(16.dp))
                                                },
                                                label = {
                                                    val todayLabel = RouteDay.fromCode(todayCode).labelEn
                                                    Text("Today's Route ($todayLabel)", fontWeight = FontWeight.Bold)
                                                },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = AuroraBlue,
                                                    selectedLabelColor = NeoOnAccent,
                                                    containerColor = palette.cardMuted
                                                ),
                                                modifier = Modifier.testTag("cashbook_today_route_chip")
                                            )
                                            Text(
                                                text = "${suppliersDue.size} shown",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = palette.textSecondary
                                            )
                                        }

                                        if (suppliersDue.isEmpty()) {
                                            Text(
                                                text = if (onlyTodayRoute) {
                                                    "No suppliers with pending due on today's route (${RouteDay.fromCode(todayCode).labelEn})."
                                                } else {
                                                    "All supplier accounts are clear!"
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = palette.textSecondary
                                            )
                                        } else {
                                            suppliersDue.take(8).forEach { sup ->
                                                Surface(
                                                    color = palette.cardMuted,
                                                    shape = RoundedCornerShape(12.dp),
                                                    border = BorderStroke(1.dp, palette.border),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Text(
                                                                text = sup.name,
                                                                style = MaterialTheme.typography.titleSmall,
                                                                fontWeight = FontWeight.ExtraBold,
                                                                color = palette.textPrimary,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                            val routeTxt = if (sup.routeDay.isNotBlank()) {
                                                                "Route: ${RouteDay.fromCode(sup.routeDay).labelEn} • "
                                                            } else ""
                                                            Text(
                                                                text = "${routeTxt}Due: ${formatInr(abs(sup.balance))}",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                fontWeight = FontWeight.Bold,
                                                                color = LossCrimson
                                                            )
                                                        }
                                                        Spacer(Modifier.width(8.dp))
                                                        Button(
                                                            onClick = { settleTargetParty = sup },
                                                            colors = ButtonDefaults.buttonColors(
                                                                containerColor = LossCrimson,
                                                                contentColor = Color.White
                                                            ),
                                                            shape = RoundedCornerShape(10.dp),
                                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                                            modifier = Modifier
                                                                .height(48.dp)
                                                                .testTag("cashbook_quick_settle_${sup.id}")
                                                        ) {
                                                            Text("Pay", fontWeight = FontWeight.ExtraBold)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    } else {
                                        if (customersUdhar.isEmpty()) {
                                            Text(
                                                text = tx("No customer Udhar pending recovery.", "No customer credit pending."),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = palette.textSecondary
                                            )
                                        } else {
                                            customersUdhar.take(8).forEach { cust ->
                                                Surface(
                                                    color = palette.cardMuted,
                                                    shape = RoundedCornerShape(12.dp),
                                                    border = BorderStroke(1.dp, palette.border),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Text(
                                                                text = cust.name,
                                                                style = MaterialTheme.typography.titleSmall,
                                                                fontWeight = FontWeight.ExtraBold,
                                                                color = palette.textPrimary,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                            Text(
                                                                text = tx("Udhar: ${formatInr(cust.balance)}", "Credit: ${formatInr(cust.balance)}") +
                                                                    if (cust.phone.isNotBlank()) " • ${cust.phone}" else "",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                fontWeight = FontWeight.Bold,
                                                                color = AuroraEmerald
                                                            )
                                                        }
                                                        Spacer(Modifier.width(8.dp))
                                                        Button(
                                                            onClick = { settleTargetParty = cust },
                                                            colors = ButtonDefaults.buttonColors(
                                                                containerColor = AuroraEmerald,
                                                                contentColor = Color.White
                                                            ),
                                                            shape = RoundedCornerShape(10.dp),
                                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                            modifier = Modifier
                                                                .height(48.dp)
                                                                .testTag("cashbook_quick_settle_${cust.id}")
                                                        ) {
                                                            Text("Collect", fontWeight = FontWeight.ExtraBold)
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
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("ALL", "IN", "OUT", "CASH", "BANK")) { f ->
                        val cashPalette = LocalIbmsPalette.current
                        FilterChip(
                            selected = filter == f,
                            onClick = { filter = f },
                            label = { Text(f, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = cashPalette.accentPurple,
                                selectedLabelColor = if (cashPalette.isDark) Color(0xFF07231A) else Color.White,
                                containerColor = cashPalette.card
                            )
                        )
                    }
                }
            }

            if (cashbookState is UiState.Loading) {
                item {
                    ListSkeletonView(rows = 5)
                }
            } else {
                items(filtered, key = { it.id }) { entry ->
                    val isIn = entry.type == "IN"
                    CredElevatedCard(elevation = 5.dp, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                CredCircleBadge(
                                    icon = if (isIn) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,
                                    tint = if (isIn) SkyPositive else LossCrimson,
                                    containerColor = if (isIn) SkyPositiveBg else LossCrimsonBg,
                                    size = 38.dp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.description.ifBlank { entry.category },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = InkPrimary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${entry.mode.replace("MONEY_TRANSFER", "BANK")} • ${entry.staffName} • ${formatTimestamp(entry.createdAt?.seconds)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${if (isIn) "+" else "-"}${formatInr(entry.amount)}",
                                    style = CredMonoMediumStyle,
                                    color = if (isIn) SkyPositive else LossCrimson
                                )
                                if (isBoss) {
                                    IconButton(onClick = { entryToDelete = entry }) {
                                        Icon(
                                            Icons.Default.DeleteOutline,
                                            contentDescription = "Delete",
                                            tint = InkSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onOpenAddCashEntry,
            containerColor = ObsidianPrimary,
            contentColor = ObsidianOnPrimary,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .testTag("add_cash_entry_fab")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = strings.addCashEntry, tint = GoldBrightOnDark)
                Text(strings.addCashEntry, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
fun AddCashEntryScreen(
    strings: Strings,
    onSave: (type: String, amount: Double, mode: String, category: String, description: String) -> Unit,
    onBack: () -> Unit
) {
    var type by remember { mutableStateOf("IN") }
    var amountText by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf("CASH") }
    var category by remember { mutableStateOf("OTHER") }
    var description by remember { mutableStateOf("") }
    var showDiscardDialog by remember { mutableStateOf(false) }

    val isDirty = amountText.isNotBlank() || description.isNotBlank()

    if (showDiscardDialog) {
        CredConfirmDialog(
            title = "Discard Cash Entry?",
            message = "Discard this unsaved cashbook entry?",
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

    SubScreenScaffold(
        title = strings.addCashEntry,
        subtitle = strings.cashbookGalla,
        onBack = { if (isDirty) showDiscardDialog = true else onBack() }
    ) { innerModifier ->
        Column(
            modifier = innerModifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            CredElevatedCard(elevation = 6.dp, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilterChip(
                            selected = type == "IN",
                            onClick = { type = "IN" },
                            label = { Text(strings.cashIn, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SkyPositive,
                                selectedLabelColor = ObsidianOnPrimary,
                                containerColor = SurfaceMuted
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = type == "OUT",
                            onClick = { type = "OUT" },
                            label = { Text(strings.cashOut, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LossCrimson,
                                selectedLabelColor = ObsidianOnPrimary,
                                containerColor = SurfaceMuted
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = { Text("${strings.amount} *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("cash_amount_input")
                    )

                    val addCashPalette = LocalIbmsPalette.current
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("CASH", "CHEQUE", "MONEY_TRANSFER")) { m ->
                            FilterChip(
                                selected = mode == m,
                                onClick = { mode = m },
                                label = { Text(if (m == "MONEY_TRANSFER") "BANK / UPI" else m, fontWeight = FontWeight.SemiBold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = addCashPalette.accentPurple,
                                    selectedLabelColor = if (addCashPalette.isDark) Color(0xFF07231A) else Color.White
                                )
                            )
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("EXPENSE", "TRANSPORT", "SALARY", "RENT", "TEA_SNACKS", "OTHER")) { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = addCashPalette.accentBlue,
                                    selectedLabelColor = NeoOnAccent
                                )
                            )
                        }
                    }

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text(strings.note) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(Modifier.weight(1f))
            Button(
                onClick = {
                    val amt = amountText.toDoubleOrNull() ?: 0.0
                    if (amt > 0.0) {
                        onSave(type, amt, mode, category, description)
                    }
                },
                enabled = (amountText.toDoubleOrNull() ?: 0.0) > 0.0,
                colors = ButtonDefaults.buttonColors(containerColor = ObsidianPrimary, contentColor = ObsidianOnPrimary),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("save_cash_entry_button")
            ) {
                Icon(Icons.Default.Check, contentDescription = null, tint = GoldBrightOnDark)
                Spacer(Modifier.width(8.dp))
                Text(strings.save, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun PartyBookScreen(
    strings: Strings,
    language: AppLanguage,
    isSupplierBook: Boolean,
    partiesState: UiState<List<KhataParty>>,
    trainingMode: Boolean,
    onOpenAddParty: () -> Unit,
    onOpenPartyDetail: (KhataParty) -> Unit
) {
    val allParties = ((partiesState as? UiState.Success)?.data ?: emptyList()).filter {
        it.partyType == if (isSupplierBook) "SUPPLIER" else "CUSTOMER"
    }
    var search by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("ALL") }
    val todayRouteCode = remember { RouteDay.todayCode() }

    val totalDue = remember(allParties, isSupplierBook) {
        if (isSupplierBook) allParties.filter { it.balance < 0 }.sumOf { abs(it.balance) }
        else allParties.filter { it.balance > 0 }.sumOf { it.balance }
    }
    val totalAdvance = remember(allParties, isSupplierBook) {
        if (isSupplierBook) allParties.filter { it.balance > 0 }.sumOf { it.balance }
        else allParties.filter { it.balance < 0 }.sumOf { abs(it.balance) }
    }

    val filtered = remember(allParties, search, filter, todayRouteCode, isSupplierBook) {
        allParties.filter { p ->
            val q = search.trim()
            val matchQ = q.isBlank() || p.name.contains(q, ignoreCase = true) || p.phone.contains(q)
            val matchF = when (filter) {
                "DUE" -> if (isSupplierBook) p.balance < -0.5 else p.balance > 0.5
                "CLEAR" -> abs(p.balance) < 0.5
                "ADVANCE" -> if (isSupplierBook) p.balance > 0.5 else p.balance < -0.5
                "TODAY_ROUTE" -> isSupplierBook && p.routeDay == todayRouteCode && todayRouteCode.isNotBlank()
                else -> true
            }
            matchQ && matchF
        }
    }

    val palette = LocalIbmsPalette.current
    Box(modifier = Modifier.fillMaxSize().testTag(if (isSupplierBook) "supplier_book_screen" else "customer_book_screen")) {
        Column(modifier = Modifier.fillMaxSize()) {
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
                        placeholder = { Text("Search name or phone") },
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
                        modifier = Modifier.fillMaxWidth().testTag("partybook_search_input")
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = filter == "ALL",
                                onClick = { filter = "ALL" },
                                label = { Text("All (${allParties.size})", fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.accentPurple,
                                    selectedLabelColor = NeoOnAccent,
                                    containerColor = palette.card,
                                    labelColor = palette.textPrimary
                                )
                            )
                        }
                        item {
                            FilterChip(
                                selected = filter == "DUE",
                                onClick = { filter = "DUE" },
                                label = { Text("Due Only", fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CoralSecondary,
                                    selectedLabelColor = NeoOnAccent,
                                    containerColor = palette.card,
                                    labelColor = palette.textPrimary
                                )
                            )
                        }
                        item {
                            FilterChip(
                                selected = filter == "ADVANCE",
                                onClick = { filter = "ADVANCE" },
                                label = { Text("Advance", fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AuroraEmerald,
                                    selectedLabelColor = NeoOnAccent,
                                    containerColor = palette.card,
                                    labelColor = palette.textPrimary
                                )
                            )
                        }
                        item {
                            FilterChip(
                                selected = filter == "CLEAR",
                                onClick = { filter = "CLEAR" },
                                label = { Text("Clear (₹0)", fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.accentBlue,
                                    selectedLabelColor = NeoOnAccent,
                                    containerColor = palette.card,
                                    labelColor = palette.textPrimary
                                )
                            )
                        }
                        if (isSupplierBook) {
                            item {
                                FilterChip(
                                    selected = filter == "TODAY_ROUTE",
                                    onClick = { filter = "TODAY_ROUTE" },
                                    label = { Text("Today Route ($todayRouteCode)", fontWeight = FontWeight.Bold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = palette.accentBlue,
                                        selectedLabelColor = NeoOnAccent,
                                        containerColor = palette.card,
                                        labelColor = palette.textPrimary
                                    )
                                )
                            }
                        }
                    }
                }
            }
            HorizontalDivider(color = palette.border.copy(alpha = 0.6f))

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (trainingMode && search.isBlank()) {
                    item {
                        TrainingTipBanner(
                            visible = true,
                            text = if (isSupplierBook) {
                                tx("Tip: Har Supplier par tap karke uske Pending/Paid Purchase Bills dekhein aur 1-tap me Paid mark karein.", "Tip: Tap a supplier to see pending/paid purchase bills and mark paid in 1 tap.")
                            } else {
                                tx("Tip: Customer par tap karke uske saare Bills, item detail aur WhatsApp/Text Udhar Reminder bhejein.", "Tip: Tap a customer to see all bills, item details and send WhatsApp/text reminders.")
                            }
                        )
                    }
                }

                if (search.isBlank()) {
                    item {
                        CredObsidianCard(elevation = 10.dp, modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        text = (if (isSupplierBook) "${strings.navSuppliers} (${strings.toPay})" else "${strings.navCustomers} (${strings.toReceive})").uppercase(),
                                        style = CredOverlineStyle,
                                        color = GoldBrightOnDark
                                    )
                                    Text(
                                        text = formatInr(totalDue),
                                        style = CredMonoLargeStyle,
                                        color = ObsidianOnPrimary
                                    )
                                }
                                if (totalAdvance > 0.5) {
                                    Surface(
                                        color = ObsidianElevated,
                                        border = BorderStroke(1.dp, BorderObsidian),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            text = "${strings.advancePaid}: ${formatCompactInr(totalAdvance)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = InkMutedOnDark,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (partiesState is UiState.Loading) {
                    item { ListSkeletonView(rows = 5) }
                } else if (filtered.isEmpty()) {
                    item {
                        EmptyStateVectorCard(
                            rawJsonRes = R.raw.anim_empty_vault,
                            vectorRes = R.drawable.ic_empty_stock,
                            title = if (search.isBlank()) "No parties added yet" else "No matching party",
                            subtitle = if (search.isBlank()) {
                                "Tap the + button below to add a ${if (isSupplierBook) "supplier" else "customer"}."
                            } else {
                                "No party found for \"$search\"."
                            }
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { party ->
                        val isDue = if (isSupplierBook) party.balance < -0.5 else party.balance > 0.5
                        val isAdv = if (isSupplierBook) party.balance > 0.5 else party.balance < -0.5
                        CredBracketCard(
                            onClick = { onOpenPartyDetail(party) },
                            bracketColor = when {
                                isDue && isSupplierBook -> LossCrimson
                                isDue -> CoralSecondary
                                else -> palette.accentPurple
                            },
                            elevation = 6.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CredCircleTextBadge(
                                    text = party.name.trim().take(2).uppercase().ifBlank { "PR" },
                                    size = 40.dp
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = party.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = palette.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (isSupplierBook && party.routeDay.isNotBlank()) {
                                            Surface(color = CobaltContainer, shape = RoundedCornerShape(6.dp)) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Default.CalendarToday,
                                                        contentDescription = null,
                                                        tint = CobaltOnContainer,
                                                        modifier = Modifier.size(11.dp)
                                                    )
                                                    Text(
                                                        text = RouteDay.fromCode(party.routeDay).label(language),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = CobaltOnContainer,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    if (party.phone.isNotBlank()) {
                                        Text(
                                            text = party.phone,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.textSecondary
                                        )
                                    }
                                    if (party.lastNote.isNotBlank()) {
                                        Text(
                                            text = party.lastNote,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = formatInr(abs(party.balance)),
                                        style = CredMonoMediumStyle,
                                        color = when {
                                            isDue && isSupplierBook -> LossCrimson
                                            isDue -> CoralSecondary
                                            isAdv -> SkyPositive
                                            else -> palette.textSecondary
                                        }
                                    )
                                    Text(
                                        text = when {
                                            isDue && isSupplierBook -> strings.toPay
                                            isDue -> strings.toReceive
                                            isAdv -> strings.advancePaid
                                            else -> "Settled"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onOpenAddParty,
            containerColor = ObsidianPrimary,
            contentColor = ObsidianOnPrimary,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .testTag("add_party_fab")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = strings.addParty, tint = GoldBrightOnDark)
                Text(if (isSupplierBook) strings.createSupplier else strings.createCustomer, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
fun AddPartyScreen(
    strings: Strings,
    language: AppLanguage,
    partyType: String,
    existingParty: KhataParty? = null,
    onSave: (KhataParty) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalIbmsPalette.current
    val isSupplier = partyType == "SUPPLIER"
    val isEditing = existingParty != null
    var name by remember(existingParty) { mutableStateOf(existingParty?.name ?: "") }
    var phone by remember(existingParty) { mutableStateOf(existingParty?.phone ?: "") }
    var address by remember(existingParty) { mutableStateOf(existingParty?.address ?: "") }
    var gstNumber by remember(existingParty) { mutableStateOf(existingParty?.gstNumber ?: "") }
    var routeDay by remember(existingParty) { mutableStateOf(existingParty?.routeDay ?: "") }
    var openingBalText by remember(existingParty) {
        mutableStateOf(
            if (existingParty != null && abs(existingParty.balance) > 0.0) {
                abs(existingParty.balance).toLong().toString()
            } else ""
        )
    }
    var showDiscardDialog by remember { mutableStateOf(false) }

    val gstAnalysis = remember(gstNumber) { GstinValidator.analyze(gstNumber) }

    val baseline = remember(existingParty) {
        listOf(
            existingParty?.name ?: "",
            existingParty?.phone ?: "",
            existingParty?.address ?: "",
            existingParty?.gstNumber ?: "",
            existingParty?.routeDay ?: ""
        ).joinToString("|")
    }
    val current = listOf(name, phone, address, gstNumber, routeDay).joinToString("|")
    val isDirty = current != baseline || (existingParty == null && openingBalText.isNotBlank())

    if (showDiscardDialog) {
        CredConfirmDialog(
            title = "Discard Unsaved Party?",
            message = "Discard changes for \"${name.ifBlank { "new party" }}\"?",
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

    val screenTitle = when {
        isEditing && isSupplier -> "Edit Supplier"
        isEditing -> "Edit Customer"
        isSupplier -> strings.createSupplier
        else -> strings.createCustomer
    }

    SubScreenScaffold(
        title = screenTitle,
        subtitle = if (isSupplier) strings.navSuppliers else strings.navCustomers,
        onBack = { if (isDirty) showDiscardDialog = true else onBack() }
    ) { innerModifier ->
        Column(
            modifier = innerModifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CredElevatedCard(elevation = 6.dp, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (isSupplier) "SUPPLIER PROFILE" else "CUSTOMER PROFILE",
                        style = CredOverlineStyle,
                        color = palette.accentPurple
                    )
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Party / Shop Name *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("party_name_input")
                    )
                    val pickContact = com.example.ui.components.rememberPhoneContactPicker { pickedName, pickedPhone ->
                        phone = pickedPhone
                        if (name.isBlank()) name = pickedName
                    }
                    val waReady = com.example.ui.util.PhoneUtil.normalizeIndian(phone).length == 10
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = com.example.ui.util.PhoneUtil.cleanInput(it) },
                        label = { Text(strings.mobileNumber) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        trailingIcon = { com.example.ui.components.ContactPickIcon(onClick = pickContact) },
                        supportingText = {
                            Text(
                                if (waReady) tx("✓ WhatsApp ke liye taiyaar: +91 ${com.example.ui.util.PhoneUtil.pretty(phone)}", "✓ Ready for WhatsApp: +91 ${com.example.ui.util.PhoneUtil.pretty(phone)}")
                                else tx("Contact button se seedha number lo. +91 aur space apne aap hat jayenge.", "Use the contact button to pick a number. +91 and spaces are removed automatically.")
                            )
                        },
                        modifier = Modifier.fillMaxWidth().testTag("party_phone_input")
                    )
                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text(strings.businessAddress) },
                        modifier = Modifier.fillMaxWidth().testTag("party_address_input")
                    )
                    OutlinedTextField(
                        value = gstNumber,
                        onValueChange = { gstNumber = it.filter { ch -> ch.isLetterOrDigit() }.uppercase().take(15) },
                        label = { Text("${strings.gstNumber} (Optional • 15 chars)") },
                        placeholder = { Text("e.g. 24AAACC1206D1ZM") },
                        singleLine = true,
                        isError = gstAnalysis.hasValidLength && !gstAnalysis.isFullyValid,
                        trailingIcon = {
                            if (gstAnalysis.isFullyValid) {
                                Icon(Icons.Default.Verified, contentDescription = "Valid GSTIN", tint = AuroraEmerald)
                            } else if (gstAnalysis.hasValidLength) {
                                Icon(Icons.Default.ErrorOutline, contentDescription = "Invalid GSTIN", tint = LossCrimson)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("party_gst_input")
                    )
                    if (!gstAnalysis.isEmpty) {
                        Text(
                            text = gstAnalysis.helperMessage,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = when {
                                gstAnalysis.isFullyValid -> palette.accentEmerald
                                gstAnalysis.hasValidLength -> LossCrimson
                                else -> palette.textSecondary
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (isSupplier) {
                        Text(
                            text = strings.routeDayLabel.uppercase(),
                            style = CredOverlineStyle,
                            color = palette.textSecondary
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(RouteDay.entries) { day ->
                                FilterChip(
                                    selected = routeDay == day.code,
                                    onClick = { routeDay = day.code },
                                    label = { Text(day.label(language), fontWeight = FontWeight.SemiBold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = palette.accentPurple,
                                        selectedLabelColor = NeoOnAccent
                                    )
                                )
                            }
                        }
                    }

                    if (existingParty == null) {
                        OutlinedTextField(
                            value = openingBalText,
                            onValueChange = { openingBalText = it },
                            label = {
                                Text(
                                    if (isSupplier) "Opening Payable Balance ₹ (Optional)"
                                    else tx("Opening Udhar Receivable ₹ (Optional)", "Opening receivable ₹ (Optional)")
                                )
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Surface(
                            color = palette.cardMuted,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Existing ledger balance (${formatInr(abs(existingParty.balance))}) stays safely preserved while editing party details.",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.weight(1f))
            Button(
                onClick = {
                    val rawAmt = openingBalText.toDoubleOrNull() ?: 0.0
                    val signedBal = existingParty?.balance ?: if (isSupplier) -rawAmt else rawAmt
                    onSave(
                        (existingParty ?: KhataParty()).copy(
                            name = name.trim(),
                            phone = com.example.ui.util.PhoneUtil.forStorage(phone),
                            address = address.trim(),
                            gstNumber = gstNumber.trim().uppercase(),
                            partyType = partyType,
                            routeDay = if (isSupplier) routeDay else "",
                            balance = signedBal
                        )
                    )
                },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = AuroraEmerald, contentColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("save_party_button")
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (isEditing) "Update Party Details" else strings.save, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}
