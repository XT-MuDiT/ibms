package com.example.ui.screens

import com.example.ui.util.tx
import com.example.ui.theme.NeoOnAccent
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Verified
import com.example.ui.neo.Button
import com.example.ui.neo.neoPressable
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.material.icons.filled.Print
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.BusinessProfile
import com.example.data.model.BusinessTransaction
import com.example.data.model.KhataEntry
import com.example.data.model.KhataParty
import com.example.data.model.RouteDay
import com.example.ui.components.CredBracketCard
import com.example.ui.components.CredElevatedCard
import com.example.ui.components.CredObsidianCard
import com.example.ui.components.SignaturePreviewBox
import com.example.ui.components.SubScreenScaffold
import com.example.ui.components.SwipeToRevealProfitRow
import com.example.ui.localization.Strings
import com.example.ui.theme.AuroraBlue
import com.example.ui.theme.AuroraEmerald
import com.example.ui.theme.AuroraPurple
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CoralSecondary
import com.example.ui.theme.CredMonoLargeStyle
import com.example.ui.theme.CredMonoMediumStyle
import com.example.ui.theme.CredOverlineStyle
import com.example.ui.theme.CrimsonBrightOnDark
import com.example.ui.theme.FintechEmeraldInk
import com.example.ui.theme.GoldBrightOnDark
import com.example.ui.theme.InkMutedOnDark
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.LossCrimson
import com.example.ui.theme.LossCrimsonBg
import com.example.ui.theme.ObsidianOnPrimary
import com.example.ui.theme.ObsidianPrimary
import com.example.ui.theme.SkyPositive
import com.example.ui.theme.SkyPositiveBg
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.SurfacePure
import androidx.compose.material.icons.Icons
import com.example.ui.util.GstinValidator
import com.example.ui.util.InvoicePdfGenerator
import com.example.ui.util.KhataPassbookEngine
import com.example.ui.util.VisitingCardGenerator
import com.example.ui.util.formatDateOnly
import com.example.ui.util.formatInr
import java.util.Calendar
import kotlin.math.abs

private fun formatRunningBalLabel(balance: Double, isSupplier: Boolean): String {
    val absText = formatInr(abs(balance))
    return when {
        abs(balance) < 0.5 -> "₹0 Clear"
        isSupplier && balance < 0 -> "$absText Due"
        isSupplier -> "$absText Adv"
        balance > 0 -> "$absText Due"
        else -> "$absText Adv"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PartyDetailScreen(
    strings: Strings,
    language: AppLanguage,
    party: KhataParty,
    profile: BusinessProfile?,
    partyTransactions: List<BusinessTransaction>,
    partyEntries: List<KhataEntry>,
    allSameTypeParties: List<KhataParty> = emptyList(),
    onSelectParty: (KhataParty) -> Unit = {},
    onOpenBillDetail: (String) -> Unit,
    onOpenSettleBill: (BusinessTransaction) -> Unit,
    onRecordManualEntry: (entryType: String, amount: Double, note: String, entryDateMs: Long) -> Unit,
    onEditParty: (KhataParty) -> Unit = {},
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalIbmsPalette.current
    val isSupplier = party.partyType == "SUPPLIER"
    val partyGst = remember(party.gstNumber) { GstinValidator.analyze(party.gstNumber) }
    var billFilter by remember { mutableStateOf("ALL") }

    var showPartySwitcher by remember { mutableStateOf(false) }
    var periodMode by remember(party.id) { mutableStateOf(KhataPassbookEngine.LedgerPeriodMode.WEEK_SELECT) }
    var includeClearUpperWeek by remember(party.id) { mutableStateOf(false) }
    var showWeekDropdown by remember { mutableStateOf(false) }

    var customStartMs by remember {
        mutableStateOf(
            Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, -30)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        )
    }
    var customEndMs by remember {
        mutableStateOf(
            Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
                set(Calendar.MILLISECOND, 999)
            }.timeInMillis
        )
    }
    var showRangeStartPicker by remember { mutableStateOf(false) }
    var showRangeEndPicker by remember { mutableStateOf(false) }

    var showManualForm by remember { mutableStateOf(false) }
    var manualAmtText by remember { mutableStateOf("") }
    var manualNote by remember { mutableStateOf("") }
    var manualDateMs by remember(party.id) { mutableStateOf(System.currentTimeMillis()) }
    var showManualDatePicker by remember { mutableStateOf(false) }
    var manualType by remember(party.id, isSupplier) {
        mutableStateOf(if (isSupplier) "PAYMENT_PAID" else "PAYMENT_RECEIVED")
    }

    val pendingBills = remember(partyTransactions) { partyTransactions.filter { it.isPending() } }
    val shownBills = remember(partyTransactions, billFilter) {
        when (billFilter) {
            "PENDING" -> partyTransactions.filter { it.isPending() }
            "PAID" -> partyTransactions.filter { !it.isPending() }
            else -> partyTransactions
        }
    }

    val allPassbookRows = remember(party.id, party.balance, partyTransactions, partyEntries) {
        KhataPassbookEngine.buildAllRows(
            partyBalance = party.balance,
            partyTransactions = partyTransactions,
            partyEntries = partyEntries
        )
    }
    val weekBuckets = remember(allPassbookRows) {
        KhataPassbookEngine.buildWeekBuckets(allPassbookRows)
    }
    var selectedWeekId by remember(party.id, weekBuckets) {
        mutableStateOf(weekBuckets.lastOrNull()?.id.orEmpty())
    }
    val activeWeekBucket = remember(weekBuckets, selectedWeekId) {
        weekBuckets.firstOrNull { it.id == selectedWeekId } ?: weekBuckets.lastOrNull()
    }

    val passbookSlice = remember(
        allPassbookRows,
        weekBuckets,
        periodMode,
        selectedWeekId,
        includeClearUpperWeek,
        customStartMs,
        customEndMs,
        party.balance
    ) {
        KhataPassbookEngine.computeFilteredSlice(
            allRows = allPassbookRows,
            weekBuckets = weekBuckets,
            mode = periodMode,
            selectedWeekId = selectedWeekId,
            includeClearUpperWeek = includeClearUpperWeek,
            customStartMs = customStartMs,
            customEndMs = customEndMs,
            partyBalance = party.balance
        )
    }
    val shownPassbookRows = passbookSlice.rows
    val periodOpeningBal = passbookSlice.openingBalance
    val periodClosingBal = passbookSlice.closingBalance
    val periodLabel = passbookSlice.label

    if (showManualDatePicker) {
        val manualPickerState = rememberDatePickerState(initialSelectedDateMillis = manualDateMs)
        DatePickerDialog(
            onDismissRequest = { showManualDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        manualPickerState.selectedDateMillis?.let { manualDateMs = it }
                        showManualDatePicker = false
                    }
                ) {
                    Text(strings.save, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showManualDatePicker = false }) { Text(strings.cancel) }
            }
        ) {
            DatePicker(
                state = manualPickerState,
                title = { Text("Select Entry Date", modifier = Modifier.padding(16.dp), fontWeight = FontWeight.Bold) }
            )
        }
    }

    if (showRangeStartPicker) {
        val startPickerState = rememberDatePickerState(initialSelectedDateMillis = customStartMs)
        DatePickerDialog(
            onDismissRequest = { showRangeStartPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val picked = startPickerState.selectedDateMillis ?: customStartMs
                        val cal = Calendar.getInstance().apply {
                            timeInMillis = picked
                            set(Calendar.HOUR_OF_DAY, 0)
                            set(Calendar.MINUTE, 0)
                            set(Calendar.SECOND, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        customStartMs = cal.timeInMillis
                        showRangeStartPicker = false
                        showRangeEndPicker = true
                    }
                ) {
                    Text("Next: End Date", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRangeStartPicker = false }) { Text(strings.cancel) }
            }
        ) {
            DatePicker(state = startPickerState, title = { Text("Select Statement Start Date", modifier = Modifier.padding(16.dp), fontWeight = FontWeight.Bold) })
        }
    }

    if (showRangeEndPicker) {
        val endPickerState = rememberDatePickerState(initialSelectedDateMillis = maxOf(customEndMs, customStartMs))
        DatePickerDialog(
            onDismissRequest = { showRangeEndPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val picked = endPickerState.selectedDateMillis ?: customEndMs
                        val cal = Calendar.getInstance().apply {
                            timeInMillis = picked
                            set(Calendar.HOUR_OF_DAY, 23)
                            set(Calendar.MINUTE, 59)
                            set(Calendar.SECOND, 59)
                            set(Calendar.MILLISECOND, 999)
                        }
                        customEndMs = maxOf(cal.timeInMillis, customStartMs)
                        periodMode = KhataPassbookEngine.LedgerPeriodMode.CUSTOM
                        showRangeEndPicker = false
                    }
                ) {
                    Text("Apply Range", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRangeEndPicker = false }) { Text(strings.cancel) }
            }
        ) {
            DatePicker(state = endPickerState, title = { Text("Select Statement End Date", modifier = Modifier.padding(16.dp), fontWeight = FontWeight.Bold) })
        }
    }

    SubScreenScaffold(
        title = party.name,
        subtitle = if (isSupplier) {
            val r = if (party.routeDay.isNotBlank()) " • Route: ${RouteDay.fromCode(party.routeDay).label(language)}" else ""
            "Supplier Account$r"
        } else {
            "Customer Account"
        },
        actions = {
            IconButton(
                onClick = { onEditParty(party) },
                modifier = Modifier.testTag("party_edit_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit Party Details",
                    tint = palette.accentPurple
                )
            }
        },
        onBack = onBack
    ) { innerModifier ->
        LazyColumn(
            modifier = innerModifier
                .fillMaxSize()
                .testTag("party_detail_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (allSameTypeParties.size > 1) {
                item {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            onClick = { showPartySwitcher = true },
                            color = palette.card,
                            border = BorderStroke(1.dp, palette.accentPurple.copy(alpha = 0.42f)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("party_switcher_dropdown")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        Icons.Default.SwapHoriz,
                                        contentDescription = "Switch Party",
                                        tint = palette.accentPurple,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column {
                                        Text(
                                            text = if (isSupplier) "SWITCH SUPPLIER" else "SWITCH CUSTOMER",
                                            style = CredOverlineStyle.copy(fontSize = 8.5.sp),
                                            color = palette.textSecondary
                                        )
                                        Text(
                                            text = "${party.name} • ${formatRunningBalLabel(party.balance, isSupplier)}",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = palette.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Icon(
                                    Icons.Default.ArrowDropDown,
                                    contentDescription = null,
                                    tint = palette.textPrimary
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = showPartySwitcher,
                            onDismissRequest = { showPartySwitcher = false }
                        ) {
                            allSameTypeParties.forEach { candidate ->
                                val isCurrent = candidate.id == party.id
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = candidate.name,
                                                fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.SemiBold,
                                                color = if (isCurrent) palette.accentPurple else palette.textPrimary
                                            )
                                            Spacer(Modifier.width(12.dp))
                                            Text(
                                                text = formatRunningBalLabel(candidate.balance, isSupplier),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = palette.textSecondary
                                            )
                                        }
                                    },
                                    onClick = {
                                        showPartySwitcher = false
                                        if (!isCurrent) onSelectParty(candidate)
                                    }
                                )
                            }
                        }
                    }
                }
            }
            item {
                val isDue = if (isSupplier) party.balance < -0.5 else party.balance > 0.5
                val isAdv = if (isSupplier) party.balance > 0.5 else party.balance < -0.5
                CredObsidianCard(elevation = 10.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = when {
                                        isDue && isSupplier -> strings.toPay.uppercase()
                                        isDue -> strings.toReceive.uppercase()
                                        isAdv -> strings.advancePaid.uppercase()
                                        else -> "ACCOUNT CLEAR"
                                    },
                                    style = CredOverlineStyle,
                                    color = GoldBrightOnDark
                                )
                                Text(
                                    text = formatInr(abs(party.balance)),
                                    style = CredMonoLargeStyle,
                                    color = if (isDue) CrimsonBrightOnDark else ObsidianOnPrimary
                                )
                            }
                            if (party.phone.isNotBlank()) {
                                Text(
                                    text = party.phone,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkMutedOnDark,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (party.address.isNotBlank() || !partyGst.isEmpty) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (party.address.isNotBlank()) {
                                    Text(
                                        text = party.address,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkMutedOnDark
                                    )
                                }
                                if (!partyGst.isEmpty) {
                                    Surface(
                                        color = if (partyGst.isFullyValid) AuroraEmerald.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(
                                            1.dp,
                                            if (partyGst.isFullyValid) AuroraEmerald.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.22f)
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            if (partyGst.isFullyValid) {
                                                Icon(
                                                    Icons.Default.Verified,
                                                    contentDescription = "Verified GSTIN",
                                                    tint = Color(0xFF34D399),
                                                    modifier = Modifier.size(13.dp)
                                                )
                                            }
                                            Text(
                                                text = "GSTIN: ${partyGst.normalized}" +
                                                    if (partyGst.stateName.isNotBlank()) " • ${partyGst.stateName}" else "",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    InvoicePdfGenerator.shareUdharReminder(
                                        context = context,
                                        party = party,
                                        pendingBills = pendingBills,
                                        profile = profile,
                                        language = language,
                                        partyTransactions = partyTransactions,
                                        partyEntries = partyEntries
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GoldBrightOnDark,
                                    contentColor = ObsidianPrimary
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("share_udhar_reminder_button")
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (party.phone.isNotBlank()) "WhatsApp" else strings.shareUdharStatement,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            OutlinedButton(
                                onClick = { showManualForm = !showManualForm },
                                border = BorderStroke(1.dp, InkMutedOnDark.copy(alpha = 0.45f)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text(
                                    text = if (showManualForm) strings.cancel else tx("Jama / Udhar", "Payment / Credit"),
                                    color = ObsidianOnPrimary,
                                    maxLines = 1
                                )
                            }
                        }

                        // Wholesale QoL Row: 1-Tap Call + Send Shop Visiting Card + Edit Party
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (party.phone.isNotBlank()) {
                                OutlinedButton(
                                    onClick = {
                                        runCatching {
                                            val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${party.phone.trim()}")).apply {
                                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                            }
                                            context.startActivity(dialIntent)
                                        }.onFailure {
                                            Toast.makeText(context, "Unable to open phone dialer", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    border = BorderStroke(1.dp, Color(0xFF34D399).copy(alpha = 0.55f)),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                    modifier = Modifier.weight(0.85f).height(48.dp).testTag("party_call_button")
                                ) {
                                    Icon(Icons.Default.Call, contentDescription = "Call Party", tint = Color(0xFF34D399), modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Call", color = Color(0xFF34D399), fontWeight = FontWeight.Bold, maxLines = 1)
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    val activeProfile = profile ?: BusinessProfile()
                                    VisitingCardGenerator.saveCardPng(context, activeProfile)
                                        .onSuccess { file ->
                                            VisitingCardGenerator.shareCardFile(
                                                context = context,
                                                file = file,
                                                mimeType = "image/png",
                                                caption = VisitingCardGenerator.buildTextIntro(activeProfile),
                                                rawPhone = party.phone.ifBlank { null },
                                                preferWhatsApp = true
                                            )
                                        }
                                        .onFailure {
                                            Toast.makeText(context, "Could not generate shop card", Toast.LENGTH_SHORT).show()
                                        }
                                },
                                border = BorderStroke(1.dp, GoldBrightOnDark.copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                modifier = Modifier.weight(1.25f).height(48.dp).testTag("party_send_card_button")
                            ) {
                                Icon(Icons.Default.Badge, contentDescription = "Send Shop Visiting Card", tint = GoldBrightOnDark, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Send Shop Card", color = GoldBrightOnDark, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                    }
                }
            }

            item {
                NeoPartyHealthCard(
                    party = party,
                    isSupplier = isSupplier,
                    partyTransactions = partyTransactions
                )
            }

            item {
                KhataOpenBillsCard(
                    party = party,
                    transactions = partyTransactions,
                    entries = partyEntries,
                    onOpenBill = onOpenBillDetail
                )
            }

            if (showManualForm) {
                item {
                    CredElevatedCard(elevation = 6.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (isSupplier) {
                                    FilterChip(
                                        selected = manualType == "PAYMENT_PAID",
                                        onClick = { manualType = "PAYMENT_PAID" },
                                        label = { Text(strings.paymentPaid) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = palette.accentPurple,
                                            selectedLabelColor = if (palette.isDark) Color(0xFF07231A) else Color.White
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                    FilterChip(
                                        selected = manualType == "CREDIT_TAKEN",
                                        onClick = { manualType = "CREDIT_TAKEN" },
                                        label = { Text("Credit Taken") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = CoralSecondary,
                                            selectedLabelColor = NeoOnAccent
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                } else {
                                    FilterChip(
                                        selected = manualType == "PAYMENT_RECEIVED",
                                        onClick = { manualType = "PAYMENT_RECEIVED" },
                                        label = { Text(strings.jamaReceived) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = palette.accentPurple,
                                            selectedLabelColor = if (palette.isDark) Color(0xFF07231A) else Color.White
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                    FilterChip(
                                        selected = manualType == "UDHAR_GIVEN",
                                        onClick = { manualType = "UDHAR_GIVEN" },
                                        label = { Text(strings.udharGiven) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = CoralSecondary,
                                            selectedLabelColor = NeoOnAccent
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = manualAmtText,
                                    onValueChange = { manualAmtText = it },
                                    label = { Text(strings.amount) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = manualNote,
                                    onValueChange = { manualNote = it },
                                    label = { Text(strings.note) },
                                    singleLine = true,
                                    modifier = Modifier.weight(1.2f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = { showManualDatePicker = true },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("quick_entry_date_button")
                                ) {
                                    Icon(Icons.Default.CalendarMonth, contentDescription = "Entry Date", modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "Date: ${formatDateOnly(manualDateMs)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = if (manualType == "PAYMENT_RECEIVED" || manualType == "PAYMENT_PAID") {
                                        "Auto-clears oldest due bills (FIFO)"
                                    } else {
                                        "Adds debit entry"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textSecondary
                                )
                            }
                            Button(
                                onClick = {
                                    val amt = manualAmtText.toDoubleOrNull() ?: 0.0
                                    if (amt > 0.0) {
                                        onRecordManualEntry(manualType, amt, manualNote, manualDateMs)
                                        manualAmtText = ""
                                        manualNote = ""
                                        showManualForm = false
                                    }
                                },
                                enabled = (manualAmtText.toDoubleOrNull() ?: 0.0) > 0.0,
                                colors = ButtonDefaults.buttonColors(containerColor = ObsidianPrimary, contentColor = ObsidianOnPrimary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                            ) {
                                Text(strings.save, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = billFilter == "ALL",
                        onClick = { billFilter = "ALL" },
                        label = { Text("${strings.allBills} (${partyTransactions.size})", fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.accentPurple,
                            selectedLabelColor = if (palette.isDark) Color(0xFF07231A) else Color.White,
                            containerColor = palette.card
                        )
                    )
                    FilterChip(
                        selected = billFilter == "PENDING",
                        onClick = { billFilter = "PENDING" },
                        label = { Text("${strings.pendingBills} (${pendingBills.size})", fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CoralSecondary,
                            selectedLabelColor = NeoOnAccent,
                            containerColor = palette.card
                        )
                    )
                    FilterChip(
                        selected = billFilter == "PAID",
                        onClick = { billFilter = "PAID" },
                        label = { Text(strings.paidBills, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.accentPurple,
                            selectedLabelColor = if (palette.isDark) Color(0xFF07231A) else Color.White,
                            containerColor = palette.card
                        )
                    )
                }
            }

            if (shownBills.isEmpty()) {
                item {
                    Text(
                        text = "No bills in this filter yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary
                    )
                }
            } else {
                items(shownBills, key = { it.id }) { txn ->
                    val isPend = txn.isPending()
                    CredBracketCard(
                        onClick = { onOpenBillDetail(txn.id) },
                        bracketColor = if (isPend) CoralSecondary else ObsidianPrimary,
                        elevation = 6.dp,
                        modifier = Modifier.fillMaxWidth()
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
                                    Text(
                                        text = "${txn.billNumber.ifBlank { "BILL" }} • ${formatDateOnly(txn.effectiveBillDateMs())}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = txn.itemsSummary.ifBlank { "Tap to inspect items" },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Surface(
                                    color = if (isPend) LossCrimsonBg else SkyPositiveBg,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = txn.paymentStatus,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isPend) LossCrimson else SkyPositive,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Total: ${formatInr(txn.totalAmount)} • Paid: ${formatInr(txn.paidAmount)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = InkPrimary
                                    )
                                    if (isPend) {
                                        Text(
                                            text = "Due: ${formatInr(txn.udharAmount)}${if (txn.creditDays > 0) " (Due ${formatDateOnly(txn.effectiveDueDateMs())})" else ""}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = LossCrimson,
                                            fontWeight = FontWeight.Bold
                                        )
                                    } else if (txn.excessAdvanceAmount > 0.5) {
                                        Text(
                                            text = "+${formatInr(txn.excessAdvanceAmount)} Extra Advance Credited",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = FintechEmeraldInk,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                                if (isPend) {
                                    Button(
                                        onClick = { onOpenSettleBill(txn) },
                                        colors = ButtonDefaults.buttonColors(containerColor = ObsidianPrimary, contentColor = ObsidianOnPrimary),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = GoldBrightOnDark, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(strings.markPaid, style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Chronological Running-Balance Passbook & Bounded Share/Export
            item {
                Column(
                    modifier = Modifier.padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "CHRONOLOGICAL PASSBOOK",
                                style = CredOverlineStyle,
                                color = palette.accentBlue
                            )
                            Text(
                                text = "Running balance • $periodLabel",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary
                            )
                        }
                        if (periodMode == KhataPassbookEngine.LedgerPeriodMode.CUSTOM) {
                            OutlinedButton(
                                onClick = { showRangeStartPicker = true },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Default.CalendarMonth, contentDescription = "Pick Date Range", modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Change Dates", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Week Dropdown + Clear / Unclear Toggle Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            Surface(
                                onClick = { showWeekDropdown = true },
                                color = palette.card,
                                border = BorderStroke(1.dp, palette.accentBlue.copy(alpha = 0.4f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("passbook_week_dropdown")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            Icons.Default.CalendarMonth,
                                            contentDescription = "Select Week",
                                            tint = palette.accentBlue,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = when (periodMode) {
                                                KhataPassbookEngine.LedgerPeriodMode.WEEK_SELECT -> activeWeekBucket?.label ?: "Select Week"
                                                KhataPassbookEngine.LedgerPeriodMode.SINCE_ZERO -> "Since Last ₹0"
                                                KhataPassbookEngine.LedgerPeriodMode.CUSTOM -> "Custom Dates"
                                                KhataPassbookEngine.LedgerPeriodMode.ALL -> "All Entries"
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = palette.textPrimary)
                                }
                            }
                            DropdownMenu(
                                expanded = showWeekDropdown,
                                onDismissRequest = { showWeekDropdown = false }
                            ) {
                                weekBuckets.forEach { bucket ->
                                    val isChosen = periodMode == KhataPassbookEngine.LedgerPeriodMode.WEEK_SELECT &&
                                        activeWeekBucket?.id == bucket.id
                                    DropdownMenuItem(
                                        text = {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = bucket.label,
                                                    fontWeight = if (isChosen) FontWeight.ExtraBold else FontWeight.Medium,
                                                    color = if (isChosen) palette.accentBlue else palette.textPrimary
                                                )
                                                Spacer(Modifier.width(8.dp))
                                                Text(
                                                    text = "${bucket.rowCount} entries",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = palette.textSecondary
                                                )
                                            }
                                        },
                                        onClick = {
                                            selectedWeekId = bucket.id
                                            periodMode = KhataPassbookEngine.LedgerPeriodMode.WEEK_SELECT
                                            showWeekDropdown = false
                                        }
                                    )
                                }
                                HorizontalDivider(color = palette.border)
                                DropdownMenuItem(
                                    text = { Text("Since Last ₹0 Clear", fontWeight = FontWeight.SemiBold) },
                                    onClick = {
                                        periodMode = KhataPassbookEngine.LedgerPeriodMode.SINCE_ZERO
                                        showWeekDropdown = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Custom Date Range...", fontWeight = FontWeight.SemiBold) },
                                    onClick = {
                                        showWeekDropdown = false
                                        showRangeStartPicker = true
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("All Entries (Full History)", fontWeight = FontWeight.SemiBold) },
                                    onClick = {
                                        periodMode = KhataPassbookEngine.LedgerPeriodMode.ALL
                                        showWeekDropdown = false
                                    }
                                )
                            }
                        }

                        // Unclear vs Clear (+Upper Week) Segmented Toggle
                        Surface(
                            color = palette.cardMuted,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, palette.border),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Surface(
                                    onClick = { includeClearUpperWeek = false },
                                    color = if (!includeClearUpperWeek) palette.accentBlue else Color.Transparent,
                                    shape = RoundedCornerShape(9.dp),
                                    modifier = Modifier
                                        .heightIn(min = 42.dp)
                                        .minimumInteractiveComponentSize()
                                        .testTag("passbook_toggle_unclear")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = "Unclear",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (!includeClearUpperWeek) NeoOnAccent else palette.textSecondary
                                        )
                                    }
                                }
                                Surface(
                                    onClick = { includeClearUpperWeek = true },
                                    color = if (includeClearUpperWeek) palette.accentEmerald else Color.Transparent,
                                    shape = RoundedCornerShape(9.dp),
                                    modifier = Modifier
                                        .heightIn(min = 42.dp)
                                        .minimumInteractiveComponentSize()
                                        .testTag("passbook_toggle_clear")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = "Clear",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (includeClearUpperWeek) NeoOnAccent else palette.textSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Text(
                        text = if (includeClearUpperWeek) {
                            "Clear Mode ON: Showing selected period + the week immediately above it"
                        } else {
                            "Unclear Mode: Showing selected week / current cycle only"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (includeClearUpperWeek) palette.accentEmerald else palette.textSecondary
                    )

                    // Period Summary + Share Bounded Slice
                    Surface(
                        color = palette.card,
                        border = BorderStroke(1.dp, palette.border),
                        shape = RoundedCornerShape(14.dp),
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
                                Column {
                                    Text("OPENING BAL", style = CredOverlineStyle.copy(fontSize = 8.5.sp), color = palette.textSecondary)
                                    Text(
                                        text = formatRunningBalLabel(periodOpeningBal, isSupplier),
                                        style = CredMonoMediumStyle,
                                        color = palette.textPrimary
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("ENTRIES", style = CredOverlineStyle.copy(fontSize = 8.5.sp), color = palette.textSecondary)
                                    Text(
                                        text = "${shownPassbookRows.size}",
                                        style = CredMonoMediumStyle,
                                        color = palette.accentBlue
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("CLOSING BAL", style = CredOverlineStyle.copy(fontSize = 8.5.sp), color = palette.textSecondary)
                                    Text(
                                        text = formatRunningBalLabel(periodClosingBal, isSupplier),
                                        style = CredMonoMediumStyle,
                                        fontWeight = FontWeight.Black,
                                        color = palette.textPrimary
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        InvoicePdfGenerator.sharePartyStatementText(
                                            context = context,
                                            party = party,
                                            rows = shownPassbookRows,
                                            periodLabel = periodLabel,
                                            openingBalance = periodOpeningBal,
                                            closingBalance = periodClosingBal,
                                            profile = profile
                                        )
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("party_statement_share_text_btn")
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("WhatsApp / Text", maxLines = 1, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                                }
                                Button(
                                    onClick = {
                                        InvoicePdfGenerator.createAndSharePartyStatementPdf(
                                            context = context,
                                            party = party,
                                            rows = shownPassbookRows,
                                            periodLabel = periodLabel,
                                            openingBalance = periodOpeningBal,
                                            closingBalance = periodClosingBal,
                                            profile = profile
                                        ).onFailure {
                                            Toast.makeText(context, it.localizedMessage ?: "Statement PDF failed", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = ObsidianPrimary, contentColor = ObsidianOnPrimary),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("party_statement_share_pdf_btn")
                                ) {
                                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = GoldBrightOnDark, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("Statement PDF", maxLines = 1, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }

            if (shownPassbookRows.isEmpty()) {
                item {
                    Surface(
                        color = SurfaceMuted,
                        border = BorderStroke(1.dp, BorderHairline),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No passbook movements recorded for $periodLabel.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            } else {
                items(shownPassbookRows, key = { it.id }) { row ->
                    val increasesDue = if (isSupplier) row.delta < 0 else row.delta > 0
                    val deltaColor = if (increasesDue) LossCrimson else AuroraEmerald
                    val balClear = abs(row.runningBalance) < 0.5
                    val balColor = when {
                        balClear -> palette.accentEmerald
                        isSupplier && row.runningBalance < 0 -> LossCrimson
                        !isSupplier && row.runningBalance > 0 -> LossCrimson
                        else -> AuroraBlue
                    }
                    Surface(
                        onClick = { row.txnId?.let(onOpenBillDetail) },
                        enabled = row.txnId != null,
                        color = palette.card,
                        border = BorderStroke(1.dp, palette.border),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("passbook_row_${row.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "${formatDateOnly(row.timestampMs)} • ${row.title}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = row.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                val sign = if (row.delta >= 0) "+" else "-"
                                Text(
                                    text = "$sign${formatInr(abs(row.delta))}",
                                    style = CredMonoMediumStyle,
                                    fontWeight = FontWeight.Black,
                                    color = deltaColor
                                )
                                Surface(
                                    color = balColor.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "Bal: ${formatRunningBalLabel(row.runningBalance, isSupplier)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = balColor,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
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

@Composable
fun BillSettlementScreen(
    strings: Strings,
    txn: BusinessTransaction,
    onSettle: (amount: Double, mode: String, note: String) -> Unit,
    onBack: () -> Unit
) {
    var payAmountText by remember(txn) { mutableStateOf(txn.udharAmount.toLong().toString()) }
    var mode by remember { mutableStateOf("CASH") }
    var note by remember { mutableStateOf("Bill Paid") }
    var confirmed by remember { mutableStateOf(false) }
    val settlePalette = LocalIbmsPalette.current
    val parsedAmount = payAmountText.toDoubleOrNull() ?: 0.0

    // The swipe fires confetti first, then the real settle call a moment later so the burst is seen.
    androidx.compose.runtime.LaunchedEffect(confirmed) {
        if (confirmed) {
            kotlinx.coroutines.delay(900)
            if (parsedAmount > 0.0) onSettle(parsedAmount, mode, note)
        }
    }

    SubScreenScaffold(
        title = "${strings.markPaid}: ${txn.billNumber.ifBlank { "Bill" }}",
        subtitle = txn.partyName,
        onBack = onBack
    ) { innerModifier ->
        Box(modifier = innerModifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                com.example.ui.neo.NeoHeroCard(Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        com.example.ui.neo.NeoOverline(tx("Baaki raqam", "Amount due"), color = com.example.ui.theme.NeoSun)
                        Text(
                            text = formatInr(txn.udharAmount),
                            style = com.example.ui.theme.NeoAmountHuge,
                            color = com.example.ui.theme.NeoCoral,
                            maxLines = 1
                        )
                        Text(
                            text = "Bill total ${formatInr(txn.totalAmount)}  \u2022  Mil chuka ${formatInr(txn.paidAmount)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFB9B6AD)
                        )
                        if (txn.totalAmount > 0.0) {
                            com.example.ui.neo.NeoSegmentBar(
                                parts = listOf(
                                    txn.paidAmount.toFloat().coerceAtLeast(0f) to com.example.ui.theme.NeoMint,
                                    txn.udharAmount.toFloat().coerceAtLeast(0f) to com.example.ui.theme.NeoCoral
                                )
                            )
                        }
                    }
                }

                com.example.ui.neo.NeoCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = payAmountText,
                            onValueChange = { payAmountText = it.filter { ch -> ch.isDigit() || ch == '.' }.take(10) },
                            label = { Text(strings.amount) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("settle_amount_input")
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            com.example.ui.neo.NeoChip(
                                label = tx("Poora", "Full"),
                                selected = parsedAmount.toLong() == txn.udharAmount.toLong(),
                                onClick = { payAmountText = txn.udharAmount.toLong().toString() },
                                accent = com.example.ui.theme.NeoMint
                            )
                            com.example.ui.neo.NeoChip(
                                label = "Aadha",
                                selected = parsedAmount.toLong() == (txn.udharAmount / 2).toLong() && txn.udharAmount >= 2.0,
                                onClick = { payAmountText = (txn.udharAmount / 2).toLong().toString() },
                                accent = com.example.ui.theme.NeoSky
                            )
                        }
                        Text(
                            tx("PAYMENT KAISE MILA", "HOW WAS IT PAID"),
                            style = CredOverlineStyle,
                            color = settlePalette.textSecondary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("CASH" to "Cash", "CHEQUE" to "Cheque", "MONEY_TRANSFER" to "Bank / UPI").forEach { (m, label) ->
                                com.example.ui.neo.NeoChip(label = label, selected = mode == m, onClick = { mode = m })
                            }
                        }
                        OutlinedTextField(
                            value = note,
                            onValueChange = { note = it },
                            label = { Text(strings.note) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))
                com.example.ui.neo.NeoSwipeToConfirm(
                    label = "Swipe karke ${strings.markPaid}",
                    onConfirm = { if (parsedAmount > 0.0) confirmed = true },
                    enabled = parsedAmount > 0.0 && !confirmed,
                    color = com.example.ui.theme.NeoMint
                )
                Text(
                    text = tx("Swipe nahi ho raha? Yahan tap karo", "Swipe not working? Tap here"),
                    style = MaterialTheme.typography.labelLarge,
                    color = settlePalette.textSecondary,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .neoPressable(enabled = parsedAmount > 0.0 && !confirmed, scaleTo = 0.98f) { confirmed = true }
                        .padding(vertical = 10.dp)
                        .testTag("confirm_settle_bill_button")
                )
            }
            com.example.ui.neo.NeoConfetti(burstKey = if (confirmed) 7 else 0)
        }
    }
}

@Composable
fun InvoiceDetailScreen(
    strings: Strings,
    language: AppLanguage,
    txn: BusinessTransaction,
    profile: BusinessProfile?,
    party: KhataParty?,
    isBoss: Boolean = true,
    onOpenSettleBill: (BusinessTransaction) -> Unit,
    onOpenEditBill: ((BusinessTransaction) -> Unit)? = null,
    onBack: () -> Unit,
    partyTransactions: List<BusinessTransaction> = emptyList(),
    partyEntries: List<KhataEntry> = emptyList(),
    onPrint: ((BusinessTransaction) -> Unit)? = null
) {
    val context = LocalContext.current
    val lines = remember(txn) { txn.parseLineItems() }
    var shareError by remember { mutableStateOf<String?>(null) }

    SubScreenScaffold(
        title = txn.billNumber.ifBlank { "Invoice" },
        subtitle = if (txn.type == "SALE") com.example.ui.util.tx("Bikri bill", "Sale invoice") else com.example.ui.util.tx("Kharid bill", "Purchase voucher"),
        onBack = onBack,
        actions = {
            if (onPrint != null && txn.type == "SALE") {
                IconButton(onClick = { onPrint(txn) }, modifier = Modifier.testTag("invoice_print_btn")) {
                    Icon(Icons.Default.Print, contentDescription = com.example.ui.util.tx("Print", "Print"), tint = LocalIbmsPalette.current.textPrimary)
                }
            }
        }
    ) { innerModifier ->
        LazyColumn(
            modifier = innerModifier
                .fillMaxSize()
                .testTag("invoice_detail_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!shareError.isNullOrBlank()) {
                item {
                    Surface(color = LossCrimsonBg, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(shareError!!, color = LossCrimson, modifier = Modifier.padding(10.dp))
                    }
                }
            }

            item {
                CredBracketCard(
                    bracketColor = ObsidianPrimary,
                    elevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Surface(color = ObsidianPrimary, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = if (txn.type == "SALE") "TAX INVOICE" else "PURCHASE VOUCHER",
                                    style = CredOverlineStyle,
                                    color = GoldBrightOnDark
                                )
                                Text(
                                    text = profile?.businessName?.ifBlank { "IBMS Wholesale Store" } ?: "IBMS Wholesale Store",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ObsidianOnPrimary
                                )
                                val sub = listOfNotNull(
                                    profile?.businessAddress?.takeIf(String::isNotBlank),
                                    profile?.mobileNumber?.takeIf(String::isNotBlank)?.let { "Ph: $it" },
                                    profile?.gstNumber?.takeIf(String::isNotBlank)?.let { "GST: $it" }
                                ).joinToString(" • ")
                                if (sub.isNotBlank()) {
                                    Text(
                                        text = sub,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkMutedOnDark
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (txn.type == "SALE") "BILL TO" else "SUPPLIER",
                                        style = CredOverlineStyle,
                                        color = InkSecondary
                                    )
                                    Text(
                                        text = txn.partyName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = InkPrimary
                                    )
                                    if (!party?.phone.isNullOrBlank()) {
                                        Text(party!!.phone, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "Bill: ${txn.billNumber.ifBlank { txn.id.take(6) }}",
                                        style = CredMonoMediumStyle,
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = formatDateOnly(txn.effectiveBillDateMs()),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSecondary
                                    )
                                    Text(
                                        text = "${txn.paymentMode} • ${txn.paymentStatus}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (txn.isPending()) LossCrimson else SkyPositive,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            HorizontalDivider(color = BorderHairline)

                            if (lines.isEmpty()) {
                                Text(
                                    text = txn.itemsSummary.ifBlank { "Wholesale Items" },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkPrimary
                                )
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (txn.type == "SALE" && isBoss) "ITEM (← SWIPE FOR PROFIT)" else "ITEM",
                                        style = CredOverlineStyle,
                                        color = if (txn.type == "SALE" && isBoss) FintechEmeraldInk else InkSecondary,
                                        modifier = Modifier.weight(1.4f)
                                    )
                                    Text("QTY", style = CredOverlineStyle, color = InkSecondary, modifier = Modifier.weight(0.8f))
                                    Text("RATE", style = CredOverlineStyle, color = InkSecondary, modifier = Modifier.weight(0.7f))
                                    Text("TOTAL", style = CredOverlineStyle, color = InkSecondary)
                                }
                                lines.forEachIndexed { idx, line ->
                                    if (idx > 0) HorizontalDivider(color = BorderHairline)
                                    val rowContent: @Composable () -> Unit = {
                                        Surface(color = SurfacePure, modifier = Modifier.fillMaxWidth()) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = if (line.itemCode > 0) "#${line.itemCode} ${line.productName}" else line.productName,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = InkPrimary,
                                                    modifier = Modifier.weight(1.4f),
                                                    maxLines = 2
                                                )
                                                Text(
                                                    text = line.formattedQtyDisplay(),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    modifier = Modifier.weight(0.8f)
                                                )
                                                Text(
                                                    text = formatInr(line.displayRate()) + if (line.isWeightLine()) "/kg" else "",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    modifier = Modifier.weight(0.7f)
                                                )
                                                Text(
                                                    text = formatInr(line.lineTotal),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = InkPrimary
                                                )
                                            }
                                        }
                                    }
                                    if (txn.type == "SALE" && isBoss) {
                                        SwipeToRevealProfitRow(
                                            costPricePerUnit = line.costRate,
                                            sellPricePerUnit = line.rate,
                                            quantity = line.quantity,
                                            unitName = line.unitName
                                        ) { _, _ ->
                                            rowContent()
                                        }
                                    } else {
                                        rowContent()
                                    }
                                }
                            }

                            HorizontalDivider(thickness = 1.5.dp, color = BorderHairline)

                            if (txn.couponAmount > 0.01) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Sub-Total", style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                                    Text(formatInr(txn.grossTotal()), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    val cLabel = if (txn.couponNote.isNotBlank()) "Cash Coupon (${txn.couponNote})" else "Cash Coupons"
                                    Text(cLabel, style = MaterialTheme.typography.bodyMedium, color = FintechEmeraldInk, fontWeight = FontWeight.Bold)
                                    Text("-${formatInr(txn.couponAmount)}", style = CredMonoMediumStyle, color = FintechEmeraldInk)
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(strings.totalBill, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(formatInr(txn.totalAmount), style = CredMonoLargeStyle, color = InkPrimary)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(strings.paidNow, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                                Text(formatInr(txn.paidAmount), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            }
                            if (txn.udharAmount > 0.5) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Balance Due", style = MaterialTheme.typography.bodyMedium, color = LossCrimson, fontWeight = FontWeight.Bold)
                                    Text(formatInr(txn.udharAmount), style = CredMonoMediumStyle, color = LossCrimson)
                                }
                            } else if (txn.excessAdvanceAmount > 0.5) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Extra Advance Credited", style = MaterialTheme.typography.bodyMedium, color = FintechEmeraldInk, fontWeight = FontWeight.Bold)
                                    Text("+${formatInr(txn.excessAdvanceAmount)}", style = CredMonoMediumStyle, color = FintechEmeraldInk)
                                }
                            }
                            if (party != null) {
                                val netLabel = formatRunningBalLabel(party.balance, party.partyType == "SUPPLIER")
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Net A/C Balance", style = MaterialTheme.typography.bodyMedium, color = InkSecondary, fontWeight = FontWeight.SemiBold)
                                    Text(netLabel, style = CredMonoMediumStyle, color = if (netLabel.contains("Due")) LossCrimson else FintechEmeraldInk)
                                }
                            }

                            if (!profile?.signatureStrokes.isNullOrBlank()) {
                                Text(
                                    text = "${strings.ownerSignature}:",
                                    style = CredOverlineStyle,
                                    color = InkSecondary
                                )
                                SignaturePreviewBox(
                                    strokesData = profile!!.signatureStrokes,
                                    placeholderText = "",
                                    onClick = {}
                                )
                            }
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            InvoicePdfGenerator.createAndShareThermalBillPdf(
                                context = context,
                                txn = txn,
                                profile = profile,
                                party = party,
                                language = language,
                                directWhatsAppPhone = party?.phone
                            ).onFailure { shareError = it.localizedMessage ?: "Thermal PDF failed" }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ObsidianPrimary, contentColor = ObsidianOnPrimary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(54.dp).testTag("share_pdf_invoice_button")
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = GoldBrightOnDark)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (!party?.phone.isNullOrBlank()) "Thermal Slip PDF • WhatsApp Direct" else "Share DMart Thermal Slip PDF",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                InvoicePdfGenerator.createAndShareInvoicePdf(context, txn, profile, party)
                                    .onFailure { shareError = it.localizedMessage ?: "A4 PDF failed" }
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(50.dp).testTag("share_a4_pdf_button")
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = InkPrimary, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("A4 Tax PDF", fontWeight = FontWeight.Bold, color = InkPrimary, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                InvoicePdfGenerator.shareFormattedTextBill(
                                    context = context,
                                    txn = txn,
                                    profile = profile,
                                    language = language,
                                    directWhatsAppPhone = party?.phone,
                                    party = party,
                                    partyTransactions = partyTransactions,
                                    partyEntries = partyEntries
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(50.dp).testTag("share_text_bill_button")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, tint = InkPrimary, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = if (!party?.phone.isNullOrBlank()) "WhatsApp Text" else strings.shareFormattedText,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (onOpenEditBill != null) {
                        OutlinedButton(
                            onClick = { onOpenEditBill(txn) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("invoice_edit_bill_button")
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, tint = InkPrimary)
                            Spacer(Modifier.width(8.dp))
                            Text(strings.editBill, fontWeight = FontWeight.Bold, color = InkPrimary)
                        }
                    }

                    if (txn.isPending()) {
                        Button(
                            onClick = { onOpenSettleBill(txn) },
                            colors = ButtonDefaults.buttonColors(containerColor = CoralSecondary, contentColor = ObsidianOnPrimary),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("invoice_mark_paid_button")
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(strings.markPaid, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
