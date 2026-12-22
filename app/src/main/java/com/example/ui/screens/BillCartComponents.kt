package com.example.ui.screens

import com.example.ui.theme.NeoOnAccent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Drafts
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import com.example.ui.neo.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.ui.util.tx
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.BusinessProfile
import com.example.data.model.BusinessTransaction
import com.example.data.model.CartLineItem
import com.example.data.model.CounterBillDraft
import com.example.data.model.KhataParty
import com.example.data.model.Product
import com.example.data.model.RouteDay
import com.example.data.model.UnitLevel
import com.example.ui.components.CredBracketCard
import com.example.ui.components.CredCircleBadge
import com.example.ui.components.CredCircleTextBadge
import com.example.ui.components.CredElevatedCard
import com.example.ui.components.SwipeToConfirmSlider
import com.example.ui.components.SwipeToRevealProfitRow
import com.example.ui.localization.Strings
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BorderObsidian
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralOnContainer
import com.example.ui.theme.CoralSecondary
import com.example.ui.theme.CredMonoLargeStyle
import com.example.ui.theme.CredMonoMediumStyle
import com.example.ui.theme.CredOverlineStyle
import com.example.ui.theme.FintechEmerald
import com.example.ui.theme.FintechEmeraldInk
import com.example.ui.theme.FintechEmeraldTint
import com.example.ui.theme.FintechIndigo
import com.example.ui.theme.FintechSlateBorder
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
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.border
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AuroraAmber
import com.example.ui.theme.AuroraBlue
import com.example.ui.theme.AuroraEmerald
import com.example.ui.theme.AuroraPink
import com.example.ui.theme.AuroraPurple
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.SurfacePure
import com.example.ui.util.formatDateOnly
import com.example.ui.util.formatInr
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

data class UpiCollectionDraft(
    val amount: Double,
    val sourceApp: String,
    val verificationMode: String,
    val referenceNote: String,
    val collectedAtMs: Long = System.currentTimeMillis()
)

private fun formatThermalAmt(value: Double): String {
    return String.format(Locale.US, "%.2f", value)
}

private fun formatExactBillRateInput(rate: Double): String {
    if (rate <= 0.0) return ""
    if (rate % 1.0 == 0.0) return rate.toLong().toString()
    val decimals = if (rate < 10.0) 4 else 2
    return String.format(Locale.US, "%.${decimals}f", rate)
        .trimEnd('0')
        .trimEnd('.')
}

private fun formatRateChipLabel(rate: Double): String {
    if (rate <= 0.0) return "0"
    if (rate % 1.0 == 0.0) return rate.toLong().toString()
    val decimals = if (rate < 10.0) 3 else 2
    return String.format(Locale.US, "%.${decimals}f", rate)
        .trimEnd('0')
        .trimEnd('.')
}

private fun formatThermalTime(ms: Long): String {
    return SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(ms))
}

@Composable
fun BillStepIndicator(
    currentStep: Int,
    itemCount: Int,
    onSelectStep: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    val steps = listOf(
        tx("1. Bill & Party", "1. Bill & Party"),
        if (itemCount > 0) tx("2. Maal ($itemCount)", "2. Items ($itemCount)") else tx("2. Maal", "2. Items"),
        tx("3. Payment", "3. Payment")
    )
    // Three numbered stops joined by a thin line: the current one is a solid ink disc,
    // finished ones turn sage with a tick, the rest stay as quiet rings.
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.Top
    ) {
        steps.forEachIndexed { idx, label ->
            val isSelected = currentStep == idx
            val isCompleted = idx < currentStep
            Column(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelectStep(idx) }
                    .padding(vertical = 4.dp)
                    .testTag("bill_step_tab_$idx"),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f).height(1.5.dp).background(if (idx == 0) Color.Transparent else if (idx <= currentStep) palette.textPrimary else palette.border))
                    Box(
                        Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isSelected -> palette.textPrimary
                                    isCompleted -> com.example.ui.theme.NeoSun
                                    else -> Color.Transparent
                                }
                            )
                            .border(1.5.dp, if (isSelected || isCompleted) Color.Transparent else palette.border, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isCompleted) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = com.example.ui.theme.NeoOnSun, modifier = Modifier.size(15.dp))
                        } else {
                            Text(
                                "${idx + 1}",
                                color = if (isSelected) palette.canvas else palette.textSecondary,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            )
                        }
                    }
                    Box(Modifier.weight(1f).height(1.5.dp).background(if (idx == steps.lastIndex) Color.Transparent else if (idx < currentStep) palette.textPrimary else palette.border))
                }
                Spacer(Modifier.height(5.dp))
                Text(
                    text = label.substringAfter(". "),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                    color = if (isSelected) palette.textPrimary else palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun CompactPartySelectorCard(
    title: String,
    createButtonLabel: String,
    allowWalkIn: Boolean,
    selectedParty: KhataParty?,
    isSupplierMode: Boolean,
    partyCount: Int,
    onOpenPicker: () -> Unit,
    onCreateNewParty: () -> Unit,
    showBalance: Boolean = true
) {
    val palette = LocalIbmsPalette.current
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
                    text = title.uppercase(),
                    style = CredOverlineStyle,
                    color = palette.textSecondary
                )
                OutlinedButton(
                    onClick = onCreateNewParty,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, palette.border),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier
                        .height(34.dp)
                        .testTag("bill_create_party_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(15.dp), tint = palette.accentPurple)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = createButtonLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.accentPurple,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Surface(
                onClick = onOpenPicker,
                color = palette.cardMuted,
                border = BorderStroke(1.dp, if (selectedParty != null) palette.accentPurple else palette.border),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("open_party_picker_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CredCircleBadge(
                        icon = if (isSupplierMode) Icons.Default.Store else Icons.Default.Person,
                        tint = if (selectedParty != null) NeoOnAccent else palette.accentPurple,
                        containerColor = if (selectedParty != null) palette.accentPurple else palette.card,
                        size = 40.dp
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = selectedParty?.name ?: if (allowWalkIn) tx("Walk-in grahak (nakad)", "Walk-in Cash Customer") else tx("Supplier chunne ke liye dabao", "Tap to Choose Supplier"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val sub = when {
                            selectedParty != null -> buildString {
                                if (selectedParty.phone.isNotBlank()) append(selectedParty.phone)
                                if (isSupplierMode && selectedParty.routeDay.isNotBlank()) {
                                    if (isNotEmpty()) append(" • ")
                                    append("Route ${RouteDay.fromCode(selectedParty.routeDay).code}")
                                }
                                if (isEmpty()) append(tx("Party badalne ke liye dabao", "Tap to switch party"))
                            }
                            allowWalkIn -> tx("$partyCount customers me se chuno", "Tap to pick from $partyCount saved customers")
                            else -> tx("Zaroori • $partyCount suppliers me dhundo", "Required • Search from $partyCount suppliers")
                        }
                        Text(
                            text = sub,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        color = palette.card,
                        border = BorderStroke(1.dp, palette.border),
                        shape = CircleShape,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Select Party",
                                tint = palette.textPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            if (showBalance && selectedParty != null) {
                val bal = selectedParty.balance
                val isOverdueTone = (isSupplierMode && bal < 0) || (!isSupplierMode && bal > 0)
                val badgeBg = if (isOverdueTone) LossCrimsonBg else palette.cardMuted
                val badgeTextColor = if (isOverdueTone) LossCrimson else palette.textPrimary
                val balLabel = if (isSupplierMode) {
                    when {
                        bal < 0 -> tx("Dena Baaki (Payable): ${formatInr(abs(bal))}", "Payable: ${formatInr(abs(bal))}")
                        bal > 0 -> tx("Advance Diya Hai: ${formatInr(bal)}", "Advance paid: ${formatInr(bal)}")
                        else -> tx("Hisaab saaf (₹0)", "Account Clear (₹0)")
                    }
                } else {
                    when {
                        bal > 0 -> tx("Udhar Baaki (To Receive): ${formatInr(bal)}", "To receive: ${formatInr(bal)}")
                        bal < 0 -> tx("Customer ka advance: ${formatInr(abs(bal))}", "Customer Advance: ${formatInr(abs(bal))}")
                        else -> tx("Hisaab saaf (₹0)", "Account Clear (₹0)")
                    }
                }
                Surface(
                    color = badgeBg,
                    border = BorderStroke(1.dp, if (isOverdueTone) LossCrimson.copy(alpha = 0.25f) else palette.border),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = balLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = badgeTextColor,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun PartyPickerModalDialog(
    title: String,
    createButtonLabel: String,
    allowWalkIn: Boolean,
    parties: List<KhataParty>,
    selectedParty: KhataParty?,
    isSupplierMode: Boolean,
    onSelectParty: (KhataParty?) -> Unit,
    onCreateNewParty: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalIbmsPalette.current
    var query by remember { mutableStateOf("") }
    val filtered = remember(parties, query) {
        val q = query.trim()
        if (q.isBlank()) parties
        else parties.filter {
            it.name.contains(q, ignoreCase = true) ||
                it.phone.contains(q, ignoreCase = true) ||
                it.routeDay.contains(q, ignoreCase = true)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.card,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.textPrimary
                )
                TextButton(
                    onClick = {
                        onDismiss()
                        onCreateNewParty()
                    }
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = palette.accentPurple)
                    Spacer(Modifier.width(2.dp))
                    Text(createButtonLabel, fontWeight = FontWeight.Bold, color = palette.accentPurple)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    placeholder = {
                        Text(
                            text = if (isSupplierMode) "Search supplier name or phone..." else "Search customer name or phone...",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("party_picker_search_input")
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (allowWalkIn && query.isBlank()) {
                        item(key = "walk_in_option") {
                            val selected = selectedParty == null
                            Surface(
                                onClick = {
                                    onSelectParty(null)
                                    onDismiss()
                                },
                                color = if (selected) palette.accentPurple else palette.cardMuted,
                                border = BorderStroke(1.dp, if (selected) palette.accentPurple else palette.border),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = tx("Walk-in grahak (nakad)", "Walk-in Cash Customer"),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) NeoOnAccent else palette.textPrimary
                                        )
                                        Text(
                                            text = "Instant counter bill without Khata ledger",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) Color.White.copy(alpha = 0.8f) else palette.textSecondary
                                        )
                                    }
                                    if (selected) {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }

                    if (filtered.isEmpty()) {
                        item(key = "empty_parties") {
                            Text(
                                text = "No matching party found. Tap \"$createButtonLabel\" above.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        }
                    } else {
                        items(filtered, key = { it.id }) { party ->
                            val selected = selectedParty?.id == party.id
                            Surface(
                                onClick = {
                                    onSelectParty(party)
                                    onDismiss()
                                },
                                color = if (selected) palette.accentPurple else palette.cardMuted,
                                border = BorderStroke(1.dp, if (selected) palette.accentPurple else palette.border),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = party.name,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) NeoOnAccent else palette.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        val meta = buildString {
                                            if (party.phone.isNotBlank()) append(party.phone)
                                            if (isSupplierMode && party.routeDay.isNotBlank()) {
                                                if (isNotEmpty()) append(" • ")
                                                append(RouteDay.fromCode(party.routeDay).code)
                                            }
                                            if (abs(party.balance) > 0.5) {
                                                if (isNotEmpty()) append(" • ")
                                                append("Bal ${formatInr(abs(party.balance))}")
                                            }
                                        }
                                        if (meta.isNotBlank()) {
                                            Text(
                                                text = meta,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (selected) Color.White.copy(alpha = 0.8f) else palette.textSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    if (selected) {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", fontWeight = FontWeight.Bold, color = palette.accentPurple)
            }
        }
    )
}

@Composable
fun QuickAddProductDialog(
    product: Product,
    isSale: Boolean,
    alreadyInCartPieces: Long,
    improvizedMode: Boolean = false,
    onConfirmAdd: (UnitLevel, Long, Double?) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalIbmsPalette.current
    val defaultLevel = remember(product, isSale, improvizedMode) {
        if (!isSale) product.highestLevel()
        else product.saleDefaultLevelFitting(product.stockTotalPieces - alreadyInCartPieces)
    }
    var selectedLevel by remember(product) { mutableStateOf(defaultLevel) }
    var qtyText by remember(product) { mutableStateOf("1") }
    var customKgText by remember(product) { mutableStateOf("") }
    var customRateText by remember(product, selectedLevel) {
        val defaultRate = if (isSale) product.effectiveSpForLevel(selectedLevel) else product.effectiveCpForLevel(selectedLevel)
        mutableStateOf(formatExactBillRateInput(defaultRate))
    }

    var rupeeSellInput by remember(product) { mutableStateOf("") }
    val isWeightProd = remember(product) { product.isWeightProduct() }
    val hasExtraPcs = remember(product) { product.hasExtraPackPieces() }

    val qty = (qtyText.toLongOrNull() ?: 0L).coerceAtLeast(0L)
    val piecesPerUnit = product.piecesInLevel(selectedLevel).coerceAtLeast(1L)
    val requestedPieces = qty * piecesPerUnit
    val remainingStockPieces = (product.stockTotalPieces - alreadyInCartPieces).coerceAtLeast(0L)
    val exceedsStock = isSale && requestedPieces > remainingStockPieces
    val effectiveRate = customRateText.toDoubleOrNull()
        ?: if (isSale) product.effectiveSpForLevel(selectedLevel) else product.effectiveCpForLevel(selectedLevel)
    val lineTotal = effectiveRate * qty

    fun selectLevelAndQty(lvl: UnitLevel, newQty: Long) {
        selectedLevel = lvl
        qtyText = newQty.coerceAtLeast(1L).toString()
        val rateAtLvl = if (isSale) product.effectiveSpForLevel(lvl) else product.effectiveCpForLevel(lvl)
        customRateText = formatExactBillRateInput(rateAtLvl)
    }

    var showRateCalc by remember(product) { mutableStateOf(false) }
    com.example.ui.components.QuickCalculatorModal(
        visible = showRateCalc,
        initialValue = customRateText,
        onApplyResult = { res -> customRateText = formatExactBillRateInput(res) },
        onDismiss = { showRateCalc = false }
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.card,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (product.itemCode > 0) "#${product.itemCode} • ${product.name}" else product.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                    IconButton(onClick = { showRateCalc = true }, modifier = Modifier.size(40.dp).testTag("quick_add_calculator")) {
                        Icon(androidx.compose.material.icons.Icons.Default.Calculate, contentDescription = tx("Calculator", "Calculator"), tint = palette.textPrimary)
                    }
                }
                Text(
                    text = tx("Stock: ", "Stock: ") + product.formattedStockSummary(improvizedMode) + (if (isSale && alreadyInCartPieces > 0) tx(" (bill me: $alreadyInCartPieces ${product.unit1Name})", " (in bill: $alreadyInCartPieces ${product.unit1Name})") else ""),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary
                )
                if (hasExtraPcs || isWeightProd) {
                    Surface(
                        color = if (isWeightProd) AuroraEmerald.copy(alpha = 0.14f) else AuroraPurple.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = product.packHierarchyBadge(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isWeightProd) palette.accentEmerald else palette.accentPurple,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (isWeightProd) {
                    Text(
                        text = "QUICK WEIGHT PICK",
                        style = CredOverlineStyle,
                        color = palette.accentEmerald
                    )
                    val bagKg = product.unit3PerUnit4.coerceAtLeast(1L)
                    val quickWeights = listOf(
                        "100g" to (UnitLevel.LEVEL_1 to 100L),
                        "200g" to (UnitLevel.LEVEL_1 to 200L),
                        "500g" to (UnitLevel.LEVEL_1 to 500L),
                        "1 Kg" to (UnitLevel.LEVEL_3 to 1L),
                        "2 Kg" to (UnitLevel.LEVEL_3 to 2L),
                        "5 Kg" to (UnitLevel.LEVEL_3 to 5L),
                        "1 Bag (${bagKg}Kg)" to (UnitLevel.LEVEL_4 to 1L)
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(quickWeights) { (wLabel, pair) ->
                            val (targetLvl, targetQty) = pair
                            val active = requestedPieces == (targetQty * product.piecesInLevel(targetLvl)) && selectedLevel == targetLvl
                            FilterChip(
                                selected = active,
                                onClick = {
                                    customKgText = ""
                                    selectLevelAndQty(targetLvl, targetQty)
                                },
                                label = { Text(wLabel, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AuroraEmerald,
                                    selectedLabelColor = NeoOnAccent,
                                    containerColor = palette.cardMuted,
                                    labelColor = palette.textPrimary
                                )
                            )
                        }
                    }

                    // 3-Decimal Kg entry (e.g. 0.650 for 650g or 5.565 for 5kg 565g)
                    OutlinedTextField(
                        value = customKgText,
                        onValueChange = { raw ->
                            val filtered = filterBillDecimal(raw).take(8)
                            customKgText = filtered
                            val kgVal = filtered.toDoubleOrNull()
                            if (kgVal != null && kgVal > 0.0) {
                                val grams = (kgVal * 1000.0).roundToLong().coerceAtLeast(1L)
                                selectLevelAndQty(UnitLevel.LEVEL_1, grams)
                            }
                        },
                        label = { Text(tx("Sahi wazan Kg me (jaise 0.650 / 5.565)", "Exact Weight in Kg (e.g. 0.650 / 5.565)")) },
                        placeholder = { Text("0.500 = 500g") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("quick_add_decimal_kg_input")
                    )

                    if (isSale) {
                        val spPerGram = product.effectiveSpForLevel(UnitLevel.LEVEL_1)
                        val enteredRs = rupeeSellInput.toDoubleOrNull() ?: 0.0
                        val computedGrams = if (spPerGram > 0.0 && enteredRs > 0.0) {
                            kotlin.math.round(enteredRs / spPerGram).toLong().coerceAtLeast(1L)
                        } else 0L
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = rupeeSellInput,
                                onValueChange = { rupeeSellInput = filterBillDecimal(it) },
                                label = { Text(tx("₹ se becho (jaise 30)", "Sell by ₹ (e.g. 30)")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("sell_by_rupee_input")
                            )
                            Button(
                                onClick = {
                                    if (computedGrams > 0L) {
                                        customKgText = String.format(Locale.US, "%.3f", computedGrams / 1000.0)
                                        selectLevelAndQty(UnitLevel.LEVEL_1, computedGrams)
                                    }
                                },
                                enabled = computedGrams > 0L,
                                colors = ButtonDefaults.buttonColors(containerColor = AuroraEmerald, contentColor = Color.White),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp)
                            ) {
                                Text(
                                    text = if (computedGrams > 0L) "= ${Product.formatGramsReadable(computedGrams)}" else "Calc",
                                    fontWeight = FontWeight.ExtraBold,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "SELECT UNIT LEVEL",
                    style = CredOverlineStyle,
                    color = palette.textSecondary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(product.displayLevels(improvizedMode)) { lvl ->
                        val rateAtLvl = if (isSale) product.effectiveSpForLevel(lvl) else product.effectiveCpForLevel(lvl)
                        val pcsInLvl = product.piecesInLevel(lvl)
                        val lvlText = if (hasExtraPcs && lvl != UnitLevel.LEVEL_1) {
                            "${product.unitName(lvl)} ($pcsInLvl ${product.unit1Name}) • ₹${formatRateChipLabel(rateAtLvl)}"
                        } else {
                            "${product.unitName(lvl)} (₹${formatRateChipLabel(rateAtLvl)})"
                        }
                        FilterChip(
                            selected = selectedLevel == lvl,
                            onClick = {
                                customKgText = ""
                                selectedLevel = lvl
                                customRateText = formatExactBillRateInput(rateAtLvl)
                            },
                            label = {
                                Text(
                                    text = lvlText,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.accentPurple,
                                selectedLabelColor = NeoOnAccent,
                                containerColor = palette.cardMuted,
                                labelColor = palette.textPrimary
                            )
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            customKgText = ""
                            val next = (qty - 1L).coerceAtLeast(1L)
                            qtyText = next.toString()
                        },
                        contentPadding = PaddingValues(0.dp),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease quantity")
                    }
                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = {
                            customKgText = ""
                            qtyText = it.filter(Char::isDigit).take(6)
                        },
                        label = { Text("Qty (${product.unitName(selectedLevel)})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_add_qty_input")
                    )
                    OutlinedButton(
                        onClick = {
                            customKgText = ""
                            qtyText = (qty + 1L).toString()
                        },
                        contentPadding = PaddingValues(0.dp),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Increase quantity")
                    }
                }

                OutlinedTextField(
                    value = customRateText,
                    onValueChange = { customRateText = filterBillDecimal(it) },
                    label = { Text("Rate per 1 ${product.unitName(selectedLevel)} (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quick_add_rate_input")
                )

                PriceGuardrailBanner(
                    isSale = isSale,
                    enteredRate = customRateText.toDoubleOrNull(),
                    costRate = product.effectiveCpForLevel(selectedLevel),
                    mrpRate = product.effectiveMrpForLevel(selectedLevel),
                    unitName = product.unitName(selectedLevel)
                )

                Surface(
                    color = if (exceedsStock) LossCrimsonBg else palette.cardMuted,
                    border = BorderStroke(1.dp, if (exceedsStock) LossCrimson.copy(alpha = 0.35f) else palette.border),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val qtyPreview = if (isWeightProd) {
                            "${Product.formatGramsReadable(requestedPieces)} total"
                        } else {
                            "$requestedPieces ${product.unit1Name} total"
                        }
                        Text(
                            text = if (exceedsStock) tx("Stock se zyada (sirf $remainingStockPieces ${product.unit1Name} bacha)", "Exceeds Stock ($remainingStockPieces ${product.unit1Name} left)") else qtyPreview,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (exceedsStock) LossCrimson else palette.textSecondary,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = formatInr(lineTotal),
                            style = CredMonoMediumStyle,
                            color = palette.accentEmerald
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val defaultRate = if (isSale) product.effectiveSpForLevel(selectedLevel) else product.effectiveCpForLevel(selectedLevel)
                    val parsedRate = customRateText.toDoubleOrNull()
                    val isUnchanged = parsedRate == null ||
                        customRateText.trim() == formatExactBillRateInput(defaultRate) ||
                        abs(parsedRate - defaultRate) < 0.0001
                    val customRate = if (!isUnchanged) parsedRate else null
                    onConfirmAdd(selectedLevel, qty.coerceAtLeast(1L), customRate)
                },
                enabled = qty > 0L && !exceedsStock,
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accentEmerald,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("quick_add_confirm_button")
            ) {
                Text(tx("Bill me jodo", "Add to Bill"), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun BillMetaCard(
    strings: Strings,
    isSale: Boolean,
    totalBillsCount: Int,
    todayBillsCount: Int = 0,
    billNumber: String,
    onBillNumberChange: (String) -> Unit,
    billDateMs: Long,
    onAdjustDateDays: (Int) -> Unit,
    onOpenBillHistory: (() -> Unit)? = null,
    billNumberError: String? = null,
    onUseSuggestedNumber: (() -> Unit)? = null,
    onPickDate: ((Long) -> Unit)? = null
) {
    val palette = LocalIbmsPalette.current
    var showDatePicker by remember { mutableStateOf(false) }
    val dayMs = 24L * 60 * 60 * 1000
    val todayStart = remember {
        java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.HOUR_OF_DAY, 0); set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0); set(java.util.Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    val isToday = billDateMs >= todayStart && billDateMs < todayStart + dayMs
    com.example.ui.neo.NeoCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isSale) com.example.ui.util.tx("BIKRI BILL", "SALE BILL") else com.example.ui.util.tx("KHARID BILL", "PURCHASE BILL"),
                    style = CredOverlineStyle,
                    color = palette.textSecondary,
                    modifier = Modifier.weight(1f)
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .border(1.dp, palette.border, RoundedCornerShape(50))
                        .clickable(enabled = onOpenBillHistory != null) { onOpenBillHistory?.invoke() }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("bill_history_badge"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.History, contentDescription = strings.billHistory, tint = palette.textPrimary, modifier = Modifier.size(15.dp))
                    Text(
                        text = com.example.ui.util.tx("Aaj $todayBillsCount · Kul $totalBillsCount", "Today $todayBillsCount · All $totalBillsCount"),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                }
            }

            OutlinedTextField(
                value = billNumber,
                onValueChange = onBillNumberChange,
                label = { Text(strings.billNumber) },
                singleLine = true,
                isError = billNumberError != null,
                supportingText = billNumberError?.let { err ->
                    {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(err, modifier = Modifier.weight(1f))
                            if (onUseSuggestedNumber != null) {
                                Text(
                                    com.example.ui.util.tx("Agla number lo", "Use next number"),
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable { onUseSuggestedNumber() }
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                        .testTag("bill_number_use_next")
                                )
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().testTag("bill_number_input")
            )

            // Date: − [tap to open calendar] +
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, palette.border, RoundedCornerShape(16.dp)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { onAdjustDateDays(-1) }, modifier = Modifier.testTag("bill_date_prev")) {
                    Icon(Icons.Default.Remove, contentDescription = com.example.ui.util.tx("Ek din pehle", "Previous day"), tint = palette.textPrimary)
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showDatePicker = true }
                        .padding(vertical = 10.dp)
                        .testTag("bill_date_open_calendar"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CalendarToday, contentDescription = null, tint = palette.textPrimary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = formatDateOnly(billDateMs),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.textPrimary
                        )
                        Text(
                            text = if (isToday) com.example.ui.util.tx("Aaj · badalne ke liye dabao", "Today · tap to change")
                            else com.example.ui.util.tx("Purani tareekh · dabake badlo", "Back-dated · tap to change"),
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary
                        )
                    }
                }
                IconButton(
                    onClick = { onAdjustDateDays(1) },
                    enabled = !isToday,
                    modifier = Modifier.testTag("bill_date_next")
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = com.example.ui.util.tx("Ek din baad", "Next day"),
                        tint = if (isToday) palette.textSecondary.copy(alpha = 0.4f) else palette.textPrimary
                    )
                }
            }
        }
    }

    if (showDatePicker) {
        val zone = java.util.TimeZone.getDefault()
        val initialUtc = billDateMs + zone.getOffset(billDateMs)
        val todayEndUtc = todayStart + dayMs + zone.getOffset(todayStart)
        val pickerState = androidx.compose.material3.rememberDatePickerState(
            initialSelectedDateMillis = initialUtc - (initialUtc % dayMs),
            selectableDates = object : androidx.compose.material3.SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis < todayEndUtc
            }
        )
        androidx.compose.material3.DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { utcMidnight ->
                            // keep the bill's time of day, move only the date
                            val cal = java.util.Calendar.getInstance().apply { timeInMillis = billDateMs }
                            val picked = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply { timeInMillis = utcMidnight }
                            cal.set(picked.get(java.util.Calendar.YEAR), picked.get(java.util.Calendar.MONTH), picked.get(java.util.Calendar.DAY_OF_MONTH))
                            val chosen = cal.timeInMillis
                            if (onPickDate != null) onPickDate(chosen)
                            else onAdjustDateDays(((chosen - billDateMs) / dayMs).toInt())
                        }
                        showDatePicker = false
                    },
                    modifier = Modifier.testTag("bill_date_confirm")
                ) { Text(com.example.ui.util.tx("Theek hai", "OK"), fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text(com.example.ui.util.tx("Rehne do", "Cancel")) }
            }
        ) {
            androidx.compose.material3.DatePicker(state = pickerState)
        }
    }
}

@Composable
fun PartyPickerCard(
    title: String,
    createButtonLabel: String,
    allowWalkIn: Boolean,
    parties: List<KhataParty>,
    selectedParty: KhataParty?,
    isSupplierMode: Boolean,
    onSelectParty: (KhataParty?) -> Unit,
    onCreateNewParty: () -> Unit
) {
    var partyQuery by remember { mutableStateOf("") }
    val filteredParties = remember(parties, partyQuery) {
        val q = partyQuery.trim()
        if (q.isBlank()) parties
        else parties.filter {
            it.name.contains(q, ignoreCase = true) ||
                it.phone.contains(q, ignoreCase = true) ||
                it.routeDay.contains(q, ignoreCase = true)
        }
    }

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
                Text(
                    text = title.uppercase(),
                    style = CredOverlineStyle,
                    color = ChampagneGold
                )
                OutlinedButton(
                    onClick = onCreateNewParty,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.height(34.dp).testTag("bill_create_party_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = InkPrimary)
                    Spacer(Modifier.width(4.dp))
                    Text(createButtonLabel, style = MaterialTheme.typography.labelMedium, color = InkPrimary, fontWeight = FontWeight.Bold)
                }
            }

            // Mandatory Search for Supplier / Customer
            OutlinedTextField(
                value = partyQuery,
                onValueChange = { partyQuery = it },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                placeholder = {
                    Text(
                        text = if (isSupplierMode) "Search supplier name or phone..." else "Search customer name or phone...",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("party_search_input")
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (allowWalkIn) {
                    item {
                        FilterChip(
                            selected = selectedParty == null,
                            onClick = { onSelectParty(null) },
                            label = { Text("Walk-in Cash", fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FintechEmerald,
                                selectedLabelColor = ObsidianOnPrimary,
                                containerColor = SurfaceMuted
                            )
                        )
                    }
                }
                items(filteredParties, key = { it.id }) { p ->
                    FilterChip(
                        selected = selectedParty?.id == p.id,
                        onClick = { onSelectParty(p) },
                        label = {
                            Text(
                                text = if (isSupplierMode && p.routeDay.isNotBlank()) "${p.name} (${p.routeDay})" else p.name,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = FontWeight.SemiBold
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = if (isSupplierMode) CoralSecondary else FintechEmerald,
                            selectedLabelColor = ObsidianOnPrimary,
                            containerColor = SurfaceMuted
                        )
                    )
                }
            }

            if (filteredParties.isEmpty() && partyQuery.isNotBlank()) {
                Text(
                    text = "No matching party found for \"$partyQuery\". Tap \"$createButtonLabel\" above.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
            }

            if (selectedParty != null) {
                val bal = selectedParty.balance
                val badgeBg = when {
                    isSupplierMode && bal < 0 -> LossCrimsonBg
                    isSupplierMode && bal > 0 -> SkyPositiveBg
                    !isSupplierMode && bal > 0 -> CoralContainer
                    else -> SkyPositiveBg
                }
                val badgeTextColor = when {
                    isSupplierMode && bal < 0 -> LossCrimson
                    isSupplierMode && bal > 0 -> SkyPositive
                    !isSupplierMode && bal > 0 -> CoralOnContainer
                    else -> SkyPositive
                }
                val balLabel = if (isSupplierMode) {
                    when {
                        bal < 0 -> tx("Dena Baaki (Payable): ${formatInr(abs(bal))}", "Payable: ${formatInr(abs(bal))}")
                        bal > 0 -> tx("Advance Diya Hai: ${formatInr(bal)}", "Advance paid: ${formatInr(bal)}")
                        else -> tx("Hisaab saaf (₹0)", "Account Clear (₹0)")
                    }
                } else {
                    when {
                        bal > 0 -> tx("Udhar Baaki (To Receive): ${formatInr(bal)}", "To receive: ${formatInr(bal)}")
                        bal < 0 -> tx("Customer ka advance: ${formatInr(abs(bal))}", "Customer Advance: ${formatInr(abs(bal))}")
                        else -> tx("Hisaab saaf (₹0)", "Account Clear (₹0)")
                    }
                }
                Surface(color = badgeBg, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = balLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = badgeTextColor
                        )
                        if (isSupplierMode && selectedParty.routeDay.isNotBlank()) {
                            Text(
                                text = "Route: ${RouteDay.fromCode(selectedParty.routeDay).code}",
                                style = CredOverlineStyle,
                                color = InkPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ItemLookupBar(
    strings: Strings,
    isSale: Boolean,
    query: String,
    onQueryChange: (String) -> Unit,
    matchingProducts: List<Product>,
    cartPiecesByProduct: Map<String, Long> = emptyMap(),
    showCreateItemButton: Boolean,
    onCreateNewItem: () -> Unit,
    onScanBarcode: () -> Unit,
    onPickProduct: (Product) -> Unit
) {
    CredElevatedCard(elevation = 6.dp, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "SEARCH & ADD ITEMS (#CODE / NAME / BARCODE)",
                style = CredOverlineStyle,
                color = ChampagneGold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    placeholder = { Text(strings.enterCodeOrName, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("bill_item_search")
                )
                OutlinedButton(
                    onClick = onScanBarcode,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(54.dp)
                ) {
                    Icon(Icons.Default.QrCodeScanner, contentDescription = strings.scanBarcode)
                }
                if (showCreateItemButton) {
                    Button(
                        onClick = onCreateNewItem,
                        colors = ButtonDefaults.buttonColors(containerColor = ObsidianPrimary, contentColor = GoldBrightOnDark),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier.height(54.dp).testTag("purchase_create_item_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "New Item")
                    }
                }
            }

            if (query.isBlank()) {
                Text(
                    text = tx("#Code, naam likho ya barcode scan karo.", "Type #Code, product name, or scan barcode to pick items."),
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
            } else {
                AnimatedVisibility(visible = true) {
                    if (matchingProducts.isEmpty()) {
                        Text(
                            text = "No matching items for \"$query\".",
                            style = MaterialTheme.typography.bodySmall,
                            color = LossCrimson,
                            fontWeight = FontWeight.Medium
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            matchingProducts.take(8).forEach { prod ->
                                val lvl = if (isSale) prod.saleDefaultLevel() else prod.highestLevel()
                                val rate = if (isSale) prod.effectiveSpForLevel(lvl) else prod.effectiveCpForLevel(lvl)
                                val inCart = cartPiecesByProduct[prod.id] ?: 0L
                                val remaining = (prod.stockTotalPieces - inCart).coerceAtLeast(0L)
                                val canPick = !isSale || remaining > 0L

                                Surface(
                                    onClick = { if (canPick) onPickProduct(prod) },
                                    enabled = canPick,
                                    color = SurfaceMuted,
                                    border = BorderStroke(1.dp, if (!canPick) LossCrimson.copy(alpha = 0.3f) else BorderHairline),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CredCircleTextBadge(
                                            text = if (prod.itemCode > 0) "#${prod.itemCode}" else prod.name.take(2).uppercase(),
                                            size = 34.dp
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = prod.name,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (canPick) InkPrimary else InkSecondary,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "Stock: ${prod.formattedStockBreakdown()}${if (isSale && inCart > 0L) " (Rem $remaining)" else ""} • ₹${rate.toInt()}/${prod.unitName(lvl)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (!canPick) LossCrimson else InkSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Surface(
                                            color = if (canPick) ObsidianPrimary else LossCrimsonBg,
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = if (canPick) tx("+ JODO", "+ ADD") else "OUT",
                                                style = CredOverlineStyle,
                                                color = if (canPick) GoldBrightOnDark else LossCrimson,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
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
}

@Composable
fun CredBillPaperCard(
    strings: Strings,
    profile: BusinessProfile?,
    isSale: Boolean,
    isBoss: Boolean,
    billNumber: String,
    billDateMs: Long,
    party: KhataParty?,
    cart: List<CartLineItem>,
    improvizedMode: Boolean = false,
    paymentMode: String = "CASH",
    couponAmount: Double = 0.0,
    couponNote: String = "",
    paidAmount: Double? = null,
    onChangeLevel: (Int, UnitLevel) -> Unit,
    onChangeQty: (Int, Long) -> Unit,
    onChangeCustomRate: (Int, Double?, String?) -> Unit,
    onRemove: (Int) -> Unit,
    onVerifyBossPin: ((String) -> Boolean)? = null
) {
    val palette = LocalIbmsPalette.current
    val grossTotal = cart.sumOf { if (isSale) it.lineTotalSale else it.lineTotalPurchase }
    val cleanCoupon = couponAmount.coerceIn(0.0, grossTotal)
    val netTotal = (grossTotal - cleanCoupon).coerceAtLeast(0.0)
    val totalProfit = cart.sumOf { it.lineProfit }
    val hasBossPin = !profile?.bossPin.isNullOrBlank()

    var intelUnlocked by remember { mutableStateOf(!hasBossPin) }
    var showPinPromptForIndex by remember { mutableStateOf<Int?>(null) }
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }
    var editingLineIndex by remember { mutableStateOf<Int?>(null) }

    val cartPiecesByProduct = remember(cart) {
        cart.groupBy { it.product.id }.mapValues { (_, list) -> list.sumOf { it.totalPieces } }
    }

    editingLineIndex?.let { idx ->
        val line = cart.getOrNull(idx)
        if (line != null) {
            val otherPieces = (cartPiecesByProduct[line.product.id] ?: 0L) - line.totalPieces
            val remainingPieces = (line.product.stockTotalPieces - otherPieces).coerceAtLeast(0L)
            ThermalLineEditDialog(
                line = line,
                isSale = isSale,
                improvizedMode = improvizedMode,
                remainingStockPieces = remainingPieces,
                onSaveLine = { newLvl, newQty, customRate, customText ->
                    if (newLvl != line.unitLevel) {
                        onChangeLevel(idx, newLvl)
                    }
                    if (newQty != line.quantity) {
                        onChangeQty(idx, newQty)
                    }
                    onChangeCustomRate(idx, customRate, customText)
                    editingLineIndex = null
                },
                onRemoveLine = {
                    editingLineIndex = null
                    onRemove(idx)
                },
                onDismiss = { editingLineIndex = null }
            )
        }
    }

    if (showPinPromptForIndex != null) {
        AlertDialog(
            onDismissRequest = {
                showPinPromptForIndex = null
                pinInput = ""
                pinError = null
            },
            containerColor = palette.card,
            icon = { Icon(Icons.Default.Lock, contentDescription = null, tint = AuroraPurple) },
            title = {
                Text(
                    text = "Enter Boss Security PIN",
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.textPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Verify your 4-digit Boss PIN to unlock Cost Price, Profit & Margin % on this invoice.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { pinInput = it.filter(Char::isDigit).take(8); pinError = null },
                        label = { Text("Boss PIN") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("boss_intel_pin_input")
                    )
                    if (!pinError.isNullOrBlank()) {
                        Text(pinError!!, style = MaterialTheme.typography.labelSmall, color = LossCrimson)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val valid = onVerifyBossPin?.invoke(pinInput) == true
                        if (valid) {
                            intelUnlocked = true
                            showPinPromptForIndex = null
                            pinInput = ""
                            pinError = null
                        } else {
                            pinError = "Incorrect Boss PIN. Check PIN in Settings → Security."
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AuroraPurple, contentColor = Color.White),
                    modifier = Modifier.testTag("boss_intel_unlock_button")
                ) {
                    Text("Unlock Profit", fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showPinPromptForIndex = null
                        pinInput = ""
                        pinError = null
                    }
                ) {
                    Text(strings.cancel)
                }
            }
        )
    }

    val headerGradient = if (isSale) {
        listOf(AuroraEmerald, AuroraBlue)
    } else {
        listOf(AuroraPurple, AuroraPink)
    }
    val billModeTag = when {
        !isSale -> "PURCHASE VOUCHER"
        paymentMode == "UDHAR" -> tx("UDHAR SALE", "CREDIT SALE")
        paymentMode == "PARTIAL" -> "SPLIT SALE"
        paymentMode == "UPI" || paymentMode == "MONEY_TRANSFER" -> "UPI SALE"
        else -> "CASH SALE"
    }
    val shopNameDisplay = profile?.businessName?.ifBlank { "VyaparFlow Wholesale" } ?: "VyaparFlow Wholesale"
    val partyLabel = party?.name?.ifBlank { null } ?: if (isSale) "Walk-in Cash" else "Select Supplier"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cred_bill_paper_card")
    ) {
        Surface(
            color = palette.paperBg,
            shadowElevation = if (palette.isDark) 4.dp else 10.dp,
            border = BorderStroke(1.dp, palette.paperBorder),
            shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 0.dp, bottomEnd = 0.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Slim Aurora Accent Strip
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .background(Brush.horizontalGradient(headerGradient))
                )

                // Authentic Indian Thermal Receipt Header
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "|| श्री गणेशाय नमः ||",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = palette.textSecondary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = shopNameDisplay.uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        color = palette.textPrimary,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val metaSub = listOfNotNull(
                        profile?.mobileNumber?.takeIf { it.isNotBlank() }?.let { "Ph: $it" },
                        profile?.gstNumber?.takeIf { it.isNotBlank() }?.let { "GST: $it" }
                    ).joinToString(" • ")
                    if (metaSub.isNotBlank()) {
                        Text(
                            text = metaSub,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$billModeTag • $billNumber",
                            style = MaterialTheme.typography.labelLarge,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.textPrimary
                        )
                        Text(
                            text = "Dt.: ${formatDateOnly(billDateMs)}",
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${if (isSale) "Party" else "Supplier"}: $partyLabel",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = palette.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${cart.size} item${if (cart.size == 1) "" else "s"}",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                            color = palette.textSecondary
                        )
                    }
                }

                // Double Horizontal Rule + Crisp Thermal Column Headers
                HorizontalDivider(color = palette.textPrimary.copy(alpha = 0.55f), thickness = 1.dp, modifier = Modifier.padding(horizontal = 12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "#",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.textSecondary,
                        modifier = Modifier.width(24.dp)
                    )
                    Text(
                        text = "ITEM",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.textSecondary,
                        modifier = Modifier.weight(1.6f)
                    )
                    Text(
                        text = "QTY",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.textSecondary,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(0.75f)
                    )
                    Text(
                        text = "RATE",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.textSecondary,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(0.75f)
                    )
                    Text(
                        text = "AMT",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.textSecondary,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(0.95f)
                    )
                }
                HorizontalDivider(color = palette.textPrimary.copy(alpha = 0.55f), thickness = 1.dp, modifier = Modifier.padding(horizontal = 12.dp))

                // Thermal Line Items (Tap row to edit qty/unit/rate; swipe left on Sale to reveal profit)
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    cart.forEachIndexed { index, line ->
                        if (index > 0) {
                            ThermalDashedDivider(color = palette.paperBorder.copy(alpha = 0.7f))
                        }
                        val activeRate = if (isSale) line.unitPrice else line.unitCost
                        val lineTotal = if (isSale) line.lineTotalSale else line.lineTotalPurchase
                        val usedPiecesForProduct = cartPiecesByProduct[line.product.id] ?: line.totalPieces
                        val exceedsStock = isSale && usedPiecesForProduct > line.product.stockTotalPieces
                        val isStagedNew = !isSale && line.product.id.startsWith("staged_")
                        val cpAtLvl = line.product.effectiveCpForLevel(line.unitLevel)
                        val mrpAtLvl = line.product.effectiveMrpForLevel(line.unitLevel)
                        val priceFlag = isSale && (
                            (cpAtLvl > 0.0 && activeRate < cpAtLvl - 0.005) ||
                                (mrpAtLvl > 0.0 && activeRate > mrpAtLvl + 0.005)
                            )

                        val renderRowBody: @Composable (Boolean, (() -> Unit)?) -> Unit = { swipeRevealed, onSwipeToggle ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(palette.paperBg)
                                    .clickable { editingLineIndex = index }
                                    .padding(vertical = 8.dp)
                                    .testTag("bill_paper_row_$index"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${index + 1}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textSecondary,
                                    modifier = Modifier.width(24.dp)
                                )
                                Column(modifier = Modifier.weight(1.6f).padding(end = 4.dp)) {
                                    Text(
                                        text = line.product.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Text(
                                            text = buildString {
                                                append(line.unitName)
                                                if (isStagedNew) append(" • NEW")
                                                if (exceedsStock) append(" • LOW STOCK")
                                                else if (priceFlag) append(" • ⚠ RATE")
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (exceedsStock || priceFlag) LossCrimson else palette.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (isSale && onSwipeToggle != null) {
                                            Surface(
                                                onClick = onSwipeToggle,
                                                color = when {
                                                    !intelUnlocked -> AuroraPurple.copy(alpha = 0.14f)
                                                    swipeRevealed -> AuroraEmerald
                                                    else -> AuroraEmerald.copy(alpha = 0.14f)
                                                },
                                                shape = RoundedCornerShape(5.dp),
                                                modifier = Modifier.testTag("boss_profit_pill_$index")
                                            ) {
                                                Text(
                                                    text = when {
                                                        !intelUnlocked -> "PIN"
                                                        swipeRevealed -> "HIDE"
                                                        else -> "P&L"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = when {
                                                        !intelUnlocked -> palette.accentPurple
                                                        swipeRevealed -> Color.White
                                                        else -> palette.accentEmerald
                                                    },
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                Text(
                                    text = line.formattedQtyDisplay(),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary,
                                    textAlign = TextAlign.End,
                                    maxLines = 1,
                                    modifier = Modifier.weight(0.85f)
                                )
                                val shownRate = line.displayRate(isSale)
                                Text(
                                    text = (if (shownRate > 0.0 && shownRate < 1.0) formatRateChipLabel(shownRate) else formatThermalAmt(shownRate)) +
                                        if (line.product.isWeightProduct()) "/kg" else "",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (priceFlag) LossCrimson else palette.textSecondary,
                                    textAlign = TextAlign.End,
                                    maxLines = 1,
                                    modifier = Modifier.weight(0.75f)
                                )
                                Text(
                                    text = formatThermalAmt(lineTotal),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = palette.textPrimary,
                                    textAlign = TextAlign.End,
                                    maxLines = 1,
                                    modifier = Modifier.weight(0.95f)
                                )
                            }
                        }

                        if (isSale) {
                            SwipeToRevealProfitRow(
                                costPricePerUnit = line.product.effectiveCpForLevel(line.unitLevel),
                                sellPricePerUnit = line.unitPrice,
                                quantity = line.quantity,
                                unitName = line.unitName,
                                requirePinUnlock = hasBossPin && !intelUnlocked,
                                onRequestPinUnlock = { showPinPromptForIndex = index }
                            ) { swipeRevealed, onToggle ->
                                renderRowBody(swipeRevealed, onToggle)
                            }
                        } else {
                            renderRowBody(false, null)
                        }
                    }
                }

                // Double Thermal Rule + Bold Net Amount Footer
                HorizontalDivider(color = palette.textPrimary.copy(alpha = 0.65f), thickness = 1.2.dp, modifier = Modifier.padding(horizontal = 12.dp))
                Spacer(Modifier.height(2.dp))
                HorizontalDivider(color = palette.textPrimary.copy(alpha = 0.65f), thickness = 1.2.dp, modifier = Modifier.padding(horizontal = 12.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (cleanCoupon > 0.5) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Sub-Total",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.textSecondary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "₹ ${formatThermalAmt(grossTotal)}",
                                style = MaterialTheme.typography.labelLarge,
                                fontFamily = FontFamily.Monospace,
                                color = palette.textSecondary
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (couponNote.isNotBlank()) "Cash Coupons ($couponNote)" else "Cash Coupons",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.accentEmerald,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "-₹ ${formatThermalAmt(cleanCoupon)}",
                                style = MaterialTheme.typography.labelLarge,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.accentEmerald
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Net Amount :",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.textPrimary
                        )
                        Text(
                            text = "₹ ${formatThermalAmt(netTotal)}",
                            style = CredMonoLargeStyle.copy(fontSize = 21.sp),
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            color = palette.textPrimary
                        )
                    }
                    val excessAdvanceThermal = if (paidAmount != null) (paidAmount - netTotal).coerceAtLeast(0.0) else 0.0
                    if (excessAdvanceThermal > 0.5) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Extra Advance Credited",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.accentBlue,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "+₹ ${formatThermalAmt(excessAdvanceThermal)}",
                                style = MaterialTheme.typography.labelLarge,
                                fontFamily = FontFamily.Monospace,
                                color = palette.accentBlue,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    if (isSale && intelUnlocked) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Boss Net Profit",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.accentEmerald,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = formatInr(totalProfit),
                                style = MaterialTheme.typography.labelLarge,
                                fontFamily = FontFamily.Monospace,
                                color = palette.accentEmerald,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                HorizontalDivider(color = palette.textPrimary.copy(alpha = 0.55f), thickness = 1.dp, modifier = Modifier.padding(horizontal = 12.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "|| Thank you for shopping ||",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.textPrimary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${formatThermalTime(billDateMs)} • Tap any item above to edit qty, unit or rate",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        color = palette.textSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Authentic Serrated Zigzag Thermal Paper Bottom Cut Edge (vvvvvvvvv)
        ThermalZigzagEdge(
            paperColor = palette.paperBg,
            borderColor = palette.paperBorder
        )
    }
}

@Composable
private fun ThermalLineEditDialog(
    line: CartLineItem,
    isSale: Boolean,
    improvizedMode: Boolean,
    remainingStockPieces: Long,
    onSaveLine: (UnitLevel, Long, Double?, String?) -> Unit,
    onRemoveLine: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalIbmsPalette.current
    val isWeightProd = remember(line.product) { line.product.isWeightProduct() }
    var selectedLevel by remember(line) { mutableStateOf(line.unitLevel) }
    var qtyInput by remember(line) { mutableStateOf(line.quantity.coerceAtLeast(1L).toString()) }
    var customKgText by remember(line) {
        mutableStateOf(
            if (isWeightProd && line.unitLevel == UnitLevel.LEVEL_1) {
                String.format(Locale.US, "%.3f", line.quantity / 1000.0).trimEnd('0').trimEnd('.')
            } else ""
        )
    }
    var rateInput by remember(line) {
        val activeRate = if (isSale) line.unitPrice else line.unitCost
        mutableStateOf(
            line.customRateText ?: formatExactBillRateInput(activeRate)
        )
    }

    val parsedQty = (qtyInput.toLongOrNull() ?: 0L).coerceAtLeast(0L)
    val perUnit = line.product.piecesInLevel(selectedLevel).coerceAtLeast(1L)
    val maxQtyAtLevel = if (isSale) (remainingStockPieces / perUnit).coerceAtLeast(0L) else Long.MAX_VALUE
    val exceedsMax = isSale && parsedQty > maxQtyAtLevel
    val defaultRateForLevel = if (isSale) line.product.effectiveSpForLevel(selectedLevel) else line.product.effectiveCpForLevel(selectedLevel)
    val parsedRate = rateInput.toDoubleOrNull()
    val effectiveRate = parsedRate ?: defaultRateForLevel

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.card,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("EDIT RECEIPT LINE", style = CredOverlineStyle, color = palette.accentPurple)
                Text(
                    text = line.product.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(line.product.displayLevels(improvizedMode)) { lvl ->
                        val rateAtLvl = if (isSale) line.product.effectiveSpForLevel(lvl) else line.product.effectiveCpForLevel(lvl)
                        FilterChip(
                            selected = selectedLevel == lvl,
                            onClick = {
                                customKgText = ""
                                selectedLevel = lvl
                                rateInput = formatExactBillRateInput(rateAtLvl)
                            },
                            label = {
                                Text(
                                    text = "${line.product.unitName(lvl)} (₹${formatRateChipLabel(rateAtLvl)})",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (isSale) AuroraEmerald else AuroraPurple,
                                selectedLabelColor = NeoOnAccent,
                                containerColor = palette.cardMuted,
                                labelColor = palette.textPrimary
                            )
                        )
                    }
                }

                if (isWeightProd) {
                    OutlinedTextField(
                        value = customKgText,
                        onValueChange = { raw ->
                            val filtered = filterBillDecimal(raw).take(8)
                            customKgText = filtered
                            val kgVal = filtered.toDoubleOrNull()
                            if (kgVal != null && kgVal > 0.0) {
                                val grams = (kgVal * 1000.0).roundToLong().coerceAtLeast(1L)
                                selectedLevel = UnitLevel.LEVEL_1
                                qtyInput = grams.toString()
                                rateInput = formatExactBillRateInput(
                                    if (isSale) line.product.effectiveSpForLevel(UnitLevel.LEVEL_1)
                                    else line.product.effectiveCpForLevel(UnitLevel.LEVEL_1)
                                )
                            }
                        },
                        label = { Text("Exact Weight Kg (e.g. 0.650 / 5.565)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("line_edit_decimal_kg_input")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            customKgText = ""
                            qtyInput = (parsedQty - 1L).coerceAtLeast(1L).toString()
                        },
                        contentPadding = PaddingValues(0.dp),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.size(46.dp)
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease")
                    }
                    OutlinedTextField(
                        value = qtyInput,
                        onValueChange = {
                            customKgText = ""
                            qtyInput = it.filter(Char::isDigit).take(6)
                        },
                        label = { Text("Qty (${line.product.unitName(selectedLevel)})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        isError = exceedsMax,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("direct_qty_dialog_input")
                    )
                    OutlinedButton(
                        onClick = {
                            customKgText = ""
                            val next = parsedQty + 1L
                            if (!isSale || next <= maxQtyAtLevel) qtyInput = next.toString()
                        },
                        enabled = !isSale || parsedQty < maxQtyAtLevel,
                        contentPadding = PaddingValues(0.dp),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.size(46.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Increase")
                    }
                }

                OutlinedTextField(
                    value = rateInput,
                    onValueChange = { rateInput = filterBillDecimal(it) },
                    label = { Text("Rate per 1 ${line.product.unitName(selectedLevel)} (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("line_edit_rate_input")
                )

                PriceGuardrailBanner(
                    isSale = isSale,
                    enteredRate = parsedRate,
                    costRate = line.product.effectiveCpForLevel(selectedLevel),
                    mrpRate = line.product.effectiveMrpForLevel(selectedLevel),
                    unitName = line.product.unitName(selectedLevel)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val weightBadge = if (isWeightProd) {
                        Product.formatGramsReadable(parsedQty * perUnit)
                    } else {
                        "${parsedQty * perUnit} ${line.product.unit1Name}"
                    }
                    Text(
                        text = if (exceedsMax) "Max stock: $maxQtyAtLevel ${line.product.unitName(selectedLevel)}" else weightBadge,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (exceedsMax) LossCrimson else palette.textSecondary
                    )
                    Text(
                        text = formatInr(effectiveRate * parsedQty),
                        style = CredMonoMediumStyle,
                        fontWeight = FontWeight.Black,
                        color = palette.accentEmerald
                    )
                }

                OutlinedButton(
                    onClick = onRemoveLine,
                    border = BorderStroke(1.dp, LossCrimson.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("remove_bill_line_button")
                ) {
                    Icon(Icons.Default.Close, contentDescription = null, tint = LossCrimson, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tx("Bill se hatao", "Remove from Bill"), color = LossCrimson, fontWeight = FontWeight.Bold)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val isUnchanged = parsedRate == null ||
                        rateInput.trim() == formatExactBillRateInput(defaultRateForLevel) ||
                        abs(parsedRate - defaultRateForLevel) < 0.0001
                    val customRate = if (!isUnchanged) parsedRate else null
                    val customText = if (customRate != null) rateInput else null
                    onSaveLine(selectedLevel, parsedQty.coerceAtLeast(1L), customRate, customText)
                },
                enabled = parsedQty > 0L && !exceedsMax,
                colors = ButtonDefaults.buttonColors(containerColor = palette.accentPurple, contentColor = Color.White),
                modifier = Modifier.testTag("direct_qty_dialog_confirm")
            ) {
                Text("Update Line", fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun ThermalDashedDivider(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
    ) {
        drawLine(
            color = color,
            start = Offset(0f, 0f),
            end = Offset(size.width, 0f),
            strokeWidth = 1.2.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
        )
    }
}

@Composable
private fun ThermalZigzagEdge(
    paperColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(12.dp)
    ) {
        val toothW = 14.dp.toPx()
        val count = (size.width / toothW).toInt().coerceAtLeast(8)
        val step = size.width / count
        val h = size.height

        val fillPath = Path().apply {
            moveTo(0f, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width, 2f)
            for (i in count - 1 downTo 0) {
                val xRight = (i + 1) * step
                val xMid = i * step + step / 2f
                val xLeft = i * step
                lineTo(xMid, h)
                lineTo(xLeft, 2f)
            }
            close()
        }
        drawPath(fillPath, color = paperColor)

        // Crisp subtle zigzag stroke along the serrated bottom edge
        for (i in 0 until count) {
            val xLeft = i * step
            val xMid = xLeft + step / 2f
            val xRight = xLeft + step
            drawLine(borderColor, Offset(xLeft, 2f), Offset(xMid, h), strokeWidth = 1.dp.toPx())
            drawLine(borderColor, Offset(xMid, h), Offset(xRight, 2f), strokeWidth = 1.dp.toPx())
        }
    }
}

private fun filterBillDecimal(raw: String): String {
    val cleaned = raw.filter { it.isDigit() || it == '.' }
    val firstDot = cleaned.indexOf('.')
    return if (firstDot >= 0) {
        cleaned.substring(0, firstDot + 1) + cleaned.substring(firstDot + 1).replace(".", "")
    } else cleaned
}

@Composable
fun PaymentSettlementCard(
    strings: Strings,
    isSale: Boolean,
    grandTotal: Double,
    paymentMode: String,
    onSelectPaymentMode: (String) -> Unit,
    creditDaysText: String,
    onCreditDaysChange: (String) -> Unit,
    paidNowText: String,
    onPaidNowChange: (String) -> Unit,
    noteText: String,
    onNoteChange: (String) -> Unit,
    billDateMs: Long,
    isSaving: Boolean,
    canSubmit: Boolean,
    submitLabel: String,
    onSubmit: () -> Unit,
    onShowUpiQr: (() -> Unit)? = null,
    upiQrButtonLabel: String? = null,
    upiVerifiedBadgeText: String? = null,
    splitCashText: String = "",
    onSplitCashChange: ((String) -> Unit)? = null,
    splitUpiText: String = "",
    onSplitUpiChange: ((String) -> Unit)? = null,
    chequeNoText: String = "",
    onChequeNoChange: ((String) -> Unit)? = null,
    chequeClearDaysText: String = "7",
    onChequeClearDaysChange: ((String) -> Unit)? = null,
    chequeClearedToday: Boolean = false,
    onChequeClearedTodayChange: ((Boolean) -> Unit)? = null,
    couponAmountText: String = "",
    onCouponAmountChange: ((String) -> Unit)? = null,
    couponNoteText: String = "",
    onCouponNoteChange: ((String) -> Unit)? = null,
    hasParty: Boolean = false,
    previousOwed: Double? = null
) {
    val palette = LocalIbmsPalette.current
    val modes = if (isSale) {
        listOf(
            "CASH" to "Cash",
            "UPI" to "UPI / QR",
            "UDHAR" to tx("Udhar", "Credit"),
            "PARTIAL" to "Split"
        )
    } else {
        listOf(
            "CASH" to "Cash",
            "UPI" to "UPI / QR",
            "UDHAR" to tx("Udhar", "Credit"),
            "PARTIAL" to "Split",
            "CHEQUE" to "Cheque"
        )
    }
    val couponVal = couponAmountText.toDoubleOrNull()?.coerceIn(0.0, grandTotal) ?: 0.0
    val netTotal = (grandTotal - couponVal).coerceAtLeast(0.0)
    val paidVal = paidNowText.toDoubleOrNull() ?: 0.0
    val dueOrAdvance = netTotal - paidVal
    var showCouponFields by remember { mutableStateOf(couponVal > 0.0) }

    CredElevatedCard(elevation = 7.dp, modifier = Modifier.fillMaxWidth()) {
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
                        text = tx("PAYMENT", "PAYMENT & SETTLEMENT"),
                        style = CredOverlineStyle,
                        color = ChampagneGold
                    )
                    if (couponVal > 0.5) {
                        Text(
                            text = "Gross ${formatInr(grandTotal)} − Coupon ${formatInr(couponVal)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.accentEmerald,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Text(
                    text = formatInr(netTotal),
                    style = CredMonoMediumStyle,
                    fontWeight = FontWeight.Black,
                    color = palette.textPrimary
                )
            }

            // Cash Coupons Deduction Toggle & Fields
            if (onCouponAmountChange != null) {
                Surface(
                    onClick = { showCouponFields = !showCouponFields },
                    color = if (couponVal > 0.5) FintechEmeraldTint else palette.cardMuted,
                    border = BorderStroke(1.dp, if (couponVal > 0.5) FintechEmerald.copy(alpha = 0.45f) else palette.border),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("toggle_coupon_deduction_btn")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.Default.LocalOffer,
                                contentDescription = "Cash Coupons Deduction",
                                tint = if (couponVal > 0.5) FintechEmerald else palette.accentPurple,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (couponVal > 0.5) "Cash Coupon Applied: -${formatInr(couponVal)}" else "Add Cash Coupons Deduction (-₹)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (couponVal > 0.5) FintechEmeraldInk else palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = if (showCouponFields) "Hide" else "Apply",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.accentPurple
                        )
                    }
                }
                AnimatedVisibility(visible = showCouponFields) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = couponAmountText,
                            onValueChange = { onCouponAmountChange(filterBillDecimal(it)) },
                            label = { Text("Coupon ₹") },
                            placeholder = { Text("0") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(0.9f).testTag("bill_coupon_amount_input")
                        )
                        if (onCouponNoteChange != null) {
                            OutlinedTextField(
                                value = couponNoteText,
                                onValueChange = { onCouponNoteChange(it.take(60)) },
                                label = { Text("Coupon / Serial Note") },
                                placeholder = { Text("e.g. 5×₹20") },
                                singleLine = true,
                                modifier = Modifier.weight(1.3f).testTag("bill_coupon_note_input")
                            )
                        }
                    }
                }
            }

            // Segmented Mode Picker
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                modes.forEach { (modeKey, modeLabel) ->
                    val isSelected = paymentMode == modeKey ||
                        (modeKey == "UPI" && paymentMode == "MONEY_TRANSFER")
                    val selectedBg = when {
                        !isSelected -> palette.cardMuted
                        modeKey == "UDHAR" -> CoralSecondary
                        modeKey == "UPI" -> AuroraPurple
                        modeKey == "PARTIAL" -> FintechIndigo
                        modeKey == "CHEQUE" -> AuroraAmber
                        else -> palette.accentEmerald
                    }
                    Surface(
                        onClick = { onSelectPaymentMode(modeKey) },
                        color = selectedBg,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) selectedBg else palette.border
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("payment_mode_${modeKey.lowercase()}")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                            Text(
                                text = modeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isSelected) NeoOnAccent else palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            if (paymentMode == "PARTIAL" && onSplitCashChange != null && onSplitUpiChange != null) {
                val cashAmt = splitCashText.toDoubleOrNull() ?: 0.0
                val upiAmt = splitUpiText.toDoubleOrNull() ?: 0.0
                val udharRem = (netTotal - cashAmt - upiAmt).coerceAtLeast(0.0)
                var splitPreset by remember { mutableIntStateOf(0) }

                Text(
                    text = "SPLIT COMBINATION",
                    style = CredOverlineStyle,
                    color = FintechIndigo
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val splitLabels = listOf(
                        0 to "Cash + UPI",
                        1 to tx("Cash + Udhar", "Cash + Credit"),
                        2 to tx("UPI + Udhar", "UPI + Credit"),
                        3 to tx("Cash + UPI + Udhar", "Cash + UPI + Credit")
                    )
                    items(splitLabels) { (key, label) ->
                        FilterChip(
                            selected = splitPreset == key,
                            onClick = {
                                splitPreset = key
                                when (key) {
                                    0 -> {
                                        val half = (netTotal / 2.0).toLong().toDouble()
                                        onSplitCashChange(if (half > 0) half.toLong().toString() else "")
                                        val rem = (netTotal - half).coerceAtLeast(0.0)
                                        onSplitUpiChange(if (rem > 0) formatExactBillRateInput(rem) else "")
                                    }
                                    1 -> onSplitUpiChange("0")
                                    2 -> onSplitCashChange("0")
                                    else -> Unit
                                }
                            },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FintechIndigo,
                                selectedLabelColor = NeoOnAccent,
                                containerColor = palette.cardMuted,
                                labelColor = palette.textPrimary
                            ),
                            modifier = Modifier.testTag("split_preset_$key")
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = splitCashText,
                        onValueChange = { onSplitCashChange(filterBillDecimal(it)) },
                        label = { Text("Cash ₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("split_cash_input")
                    )
                    OutlinedTextField(
                        value = splitUpiText,
                        onValueChange = { onSplitUpiChange(filterBillDecimal(it)) },
                        label = { Text("UPI / QR ₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("split_upi_input")
                    )
                }

                Surface(
                    color = palette.cardMuted,
                    border = BorderStroke(1.dp, FintechIndigo.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Cash ${formatInr(cashAmt)} + UPI ${formatInr(upiAmt)} + ${if (isSale) tx("Udhar", "Credit") else "Payable"} ${formatInr(udharRem)}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.textPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                    )
                }
            }

            if (!isSale && paymentMode == "CHEQUE" && onChequeNoChange != null && onChequeClearDaysChange != null) {
                val chqDays = chequeClearDaysText.toIntOrNull() ?: 7
                val clearMs = billDateMs + chqDays * 24L * 60L * 60L * 1000L
                OutlinedTextField(
                    value = chequeNoText,
                    onValueChange = { onChequeNoChange(it.take(18)) },
                    label = { Text("Cheque Number (e.g. 482910)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("purchase_cheque_no_input")
                )
                Text(
                    text = "CHEQUE CLEARANCE IN (DAYS)",
                    style = CredOverlineStyle,
                    color = AuroraAmber
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf(0, 3, 7, 15, 30)) { d ->
                        FilterChip(
                            selected = chqDays == d,
                            onClick = { onChequeClearDaysChange(d.toString()) },
                            label = { Text(if (d == 0) "Today" else "$d Days", fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AuroraAmber,
                                selectedLabelColor = NeoOnAccent,
                                containerColor = palette.cardMuted,
                                labelColor = palette.textPrimary
                            )
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Clearance Date: ${formatDateOnly(clearMs)}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = AuroraAmber
                    )
                    if (onChequeClearedTodayChange != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { onChequeClearedTodayChange(!chequeClearedToday) }
                        ) {
                            Checkbox(
                                checked = chequeClearedToday,
                                onCheckedChange = onChequeClearedTodayChange
                            )
                            Text("Cleared Today", style = MaterialTheme.typography.labelMedium, color = palette.textPrimary)
                        }
                    }
                }
            }

            if (paymentMode == "UDHAR" || (paymentMode == "PARTIAL" && dueOrAdvance > 0.5)) {
                Text(
                    text = strings.creditDaysLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = CoralSecondary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf(1, 2, 3, 7, 15, 30)) { d ->
                        val active = creditDaysText.toIntOrNull() == d
                        FilterChip(
                            selected = active,
                            onClick = { onCreditDaysChange(d.toString()) },
                            label = { Text("$d Day${if (d > 1) "s" else ""}", fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CoralSecondary,
                                selectedLabelColor = NeoOnAccent,
                                containerColor = palette.cardMuted,
                                labelColor = palette.textPrimary
                            )
                        )
                    }
                }
                val daysInt = creditDaysText.toIntOrNull() ?: 0
                val dueMs = billDateMs + daysInt * 24L * 60L * 60L * 1000L
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = creditDaysText,
                        onValueChange = { onCreditDaysChange(it.filter(Char::isDigit)) },
                        label = { Text("Days") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.width(100.dp)
                    )
                    Text(
                        text = "Due Date: ${formatDateOnly(dueMs)}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = CoralSecondary
                    )
                }
            }

            if (paymentMode == "CASH" || paymentMode == "UPI" || paymentMode == "MONEY_TRANSFER" || (paymentMode == "PARTIAL" && onSplitCashChange == null)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = paidNowText,
                        onValueChange = { onPaidNowChange(filterBillDecimal(it)) },
                        label = { Text(if (isSale) tx("Mila ₹ (bill se zyada bhi chalega)", "Received ₹ (can exceed net)") else tx("Diya ₹ (bill se zyada bhi chalega)", "Paid ₹ (can exceed net)")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("bill_paid_now_input")
                    )
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = onNoteChange,
                        label = { Text(strings.note) },
                        singleLine = true,
                        modifier = Modifier.weight(1.1f)
                    )
                }
                CashHelperRow(
                    isSale = isSale,
                    netTotal = netTotal,
                    paidText = paidNowText,
                    hasParty = hasParty,
                    previousOwed = previousOwed,
                    onPick = onPaidNowChange
                )
            } else {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = onNoteChange,
                    label = { Text(strings.note) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (!upiVerifiedBadgeText.isNullOrBlank()) {
                Surface(
                    color = FintechEmeraldTint,
                    border = BorderStroke(1.dp, FintechEmerald.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("upi_verified_bill_badge")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = "Verified",
                            tint = FintechEmerald,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = upiVerifiedBadgeText,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = FintechEmeraldInk
                        )
                    }
                }
            }

            if (abs(dueOrAdvance) > 0.5) {
                Surface(
                    color = if (dueOrAdvance > 0) LossCrimsonBg else SkyPositiveBg,
                    border = BorderStroke(1.dp, if (dueOrAdvance > 0) LossCrimson.copy(alpha = 0.3f) else SkyPositive.copy(alpha = 0.35f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag(if (dueOrAdvance < 0) "excess_advance_credit_banner" else "balance_due_banner")
                ) {
                    val statusMsg = if (dueOrAdvance > 0) {
                        if (isSale) tx("Customer Udhar Due: ${formatInr(dueOrAdvance)}", "Customer credit due: ${formatInr(dueOrAdvance)}")
                        else if (paymentMode == "CHEQUE") "Cheque Pending Clearance: ${formatInr(dueOrAdvance)}"
                        else tx("Supplier Dena Baaki: ${formatInr(dueOrAdvance)}", "Supplier payable: ${formatInr(dueOrAdvance)}")
                    } else {
                        "Extra Advance Paid / Credited to Khata: +${formatInr(abs(dueOrAdvance))}"
                    }
                    Text(
                        text = statusMsg,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (dueOrAdvance > 0) LossCrimson else SkyPositive,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            if (isSale && onShowUpiQr != null && netTotal > 0.5) {
                OutlinedButton(
                    onClick = onShowUpiQr,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.3.dp, AuroraPurple.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("show_dynamic_upi_qr_button")
                ) {
                    Icon(
                        Icons.Default.QrCodeScanner,
                        contentDescription = null,
                        tint = palette.accentPurple,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = upiQrButtonLabel ?: "Show Custom UPI QR (${formatInr(netTotal)})",
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.accentPurple,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            SwipeToConfirmSlider(
                label = if (canSubmit) "Swipe to $submitLabel" else submitLabel,
                isLoading = isSaving,
                enabled = canSubmit && !isSaving,
                accentColor = if (isSale) FintechEmerald else FintechIndigo,
                onConfirmed = onSubmit,
                modifier = Modifier.testTag(if (isSale) "submit_sale_bill" else "submit_purchase_bill")
            )
        }
    }
}

@Composable
fun DraftsBottomSheetDialog(
    drafts: List<CounterBillDraft>,
    isSale: Boolean,
    onResumeDraft: (CounterBillDraft) -> Unit,
    onDeleteDraft: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalIbmsPalette.current
    val nowMs = System.currentTimeMillis()
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.card,
        icon = { Icon(Icons.Default.Drafts, contentDescription = null, tint = palette.accentPurple) },
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (isSale) "SAVED SALE DRAFTS" else "SAVED PURCHASE DRAFTS",
                    style = CredOverlineStyle,
                    color = palette.accentPurple
                )
                Text(
                    text = "${drafts.size} Draft${if (drafts.size == 1) "" else "s"} (24h auto-clean)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.textPrimary
                )
            }
        },
        text = {
            if (drafts.isEmpty()) {
                Text(
                    text = "No unfinished ${if (isSale) "sale" else "purchase"} bills saved. Leaving a non-empty bill saves a 24h draft automatically.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 340.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(drafts, key = { it.id }) { draft ->
                        val hoursLeft = (((draft.updatedAtMs + CounterBillDraft.DRAFT_TTL_MS) - nowMs) / (60L * 60L * 1000L))
                            .coerceIn(1L, 24L)
                        Surface(
                            color = palette.cardMuted,
                            border = BorderStroke(1.dp, palette.border),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("draft_row_${draft.id}")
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
                                            text = draft.partyName,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = palette.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${draft.lines.size} item${if (draft.lines.size == 1) "" else "s"} • ${hoursLeft}h left",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.textSecondary
                                        )
                                    }
                                    Text(
                                        text = formatInr(draft.totalAmount),
                                        style = CredMonoMediumStyle,
                                        fontWeight = FontWeight.Black,
                                        color = palette.accentEmerald
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Button(
                                        onClick = { onResumeDraft(draft) },
                                        colors = ButtonDefaults.buttonColors(containerColor = palette.accentPurple, contentColor = Color.White),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                        modifier = Modifier.weight(1f).testTag("resume_draft_btn_${draft.id}")
                                    ) {
                                        Text("Resume Draft", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.labelMedium)
                                    }
                                    IconButton(
                                        onClick = { onDeleteDraft(draft.id) },
                                        modifier = Modifier.size(40.dp).testTag("delete_draft_btn_${draft.id}")
                                    ) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete Draft", tint = LossCrimson)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", fontWeight = FontWeight.Bold, color = palette.accentPurple)
            }
        }
    )
}

@Composable
fun SaleCompletedDoneSheet(
    txn: BusinessTransaction,
    party: KhataParty?,
    onShareThermalPdf: (BusinessTransaction) -> Unit,
    onPrintThermalReceipt: (BusinessTransaction) -> Unit,
    onOpenInvoiceDetail: (BusinessTransaction) -> Unit,
    onDoneNextBill: () -> Unit
) {
    val palette = LocalIbmsPalette.current
    val partyDisplay = txn.partyName.ifBlank { party?.name.orEmpty() }.ifBlank { "Walk-in Cash" }
    AlertDialog(
        onDismissRequest = onDoneNextBill,
        containerColor = palette.card,
        icon = {
            Surface(
                color = AuroraEmerald.copy(alpha = 0.16f),
                shape = CircleShape,
                modifier = Modifier.size(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Sale Completed",
                        tint = AuroraEmerald,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
        },
        title = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("INVOICE SAVED", style = CredOverlineStyle, color = palette.accentEmerald)
                Text(
                    text = formatInr(txn.totalAmount),
                    style = CredMonoLargeStyle,
                    fontWeight = FontWeight.Black,
                    color = palette.textPrimary
                )
                Text(
                    text = "${txn.billNumber.ifBlank { "INV" }} • $partyDisplay",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                if (txn.couponAmount > 0.5) {
                    Surface(
                        color = FintechEmeraldTint,
                        border = BorderStroke(1.dp, FintechEmerald.copy(alpha = 0.35f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Cash Coupon Deducted${if (txn.couponNote.isNotBlank()) " (${txn.couponNote})" else ""}: -${formatInr(txn.couponAmount)}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = FintechEmeraldInk,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
                Surface(
                    color = palette.cardMuted,
                    border = BorderStroke(1.dp, palette.border),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("PAID (${txn.paymentMode})", style = CredOverlineStyle, color = palette.textSecondary)
                            Text(formatInr(txn.paidAmount), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = palette.accentEmerald)
                        }
                        if (txn.excessAdvanceAmount > 0.5) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text("ADVANCE CREDITED", style = CredOverlineStyle, color = SkyPositive)
                                Text("+${formatInr(txn.excessAdvanceAmount)}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = SkyPositive)
                            }
                        } else if (txn.udharAmount > 0.5) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(tx("UDHAR DUE", "CREDIT DUE"), style = CredOverlineStyle, color = LossCrimson)
                                Text(formatInr(txn.udharAmount), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = LossCrimson)
                            }
                        } else {
                            Surface(color = AuroraEmerald.copy(alpha = 0.14f), shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    "PAID IN FULL",
                                    style = CredOverlineStyle,
                                    color = palette.accentEmerald,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onShareThermalPdf(txn) },
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accentEmerald, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("done_sheet_share_pdf_btn")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Share Thermal PDF", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Share PDF", fontWeight = FontWeight.ExtraBold, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { onPrintThermalReceipt(txn) },
                        border = BorderStroke(1.2.dp, palette.accentPurple),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("done_sheet_print_btn")
                    ) {
                        Icon(Icons.Default.Print, contentDescription = "Print Thermal Receipt", tint = palette.accentPurple, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Print", fontWeight = FontWeight.ExtraBold, color = palette.accentPurple, maxLines = 1)
                    }
                }
                TextButton(
                    onClick = { onOpenInvoiceDetail(txn) },
                    modifier = Modifier.fillMaxWidth().testTag("done_sheet_view_slip_btn")
                ) {
                    Text("View Full Thermal Slip", fontWeight = FontWeight.Bold, color = palette.textSecondary)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDoneNextBill,
                colors = ButtonDefaults.buttonColors(containerColor = palette.accentPurple, contentColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("done_sheet_next_bill_btn")
            ) {
                Text("Done • Next Customer", fontWeight = FontWeight.ExtraBold)
            }
        }
    )
}

@Composable
fun DirectQuantityEditDialog(
    title: String,
    unitName: String,
    currentQty: Long,
    maxQtyOrNull: Long?,
    onConfirm: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalIbmsPalette.current
    var qtyInput by remember(currentQty, title) { mutableStateOf(currentQty.coerceAtLeast(1L).toString()) }
    val parsed = (qtyInput.toLongOrNull() ?: 0L).coerceAtLeast(0L)
    val exceedsMax = maxQtyOrNull != null && parsed > maxQtyOrNull

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.card,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("ENTER QUANTITY", style = CredOverlineStyle, color = palette.accentPurple)
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = qtyInput,
                    onValueChange = { qtyInput = it.filter(Char::isDigit).take(6) },
                    label = { Text("Quantity ($unitName)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    isError = exceedsMax,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("direct_qty_dialog_input")
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf(5L, 10L, 25L, 50L)) { addVal ->
                        Surface(
                            onClick = {
                                val next = (parsed + addVal).let { if (maxQtyOrNull != null) it.coerceAtMost(maxQtyOrNull) else it }
                                qtyInput = next.coerceAtLeast(1L).toString()
                            },
                            color = palette.cardMuted,
                            border = BorderStroke(1.dp, palette.border),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = "+$addVal",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.accentPurple,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
                if (maxQtyOrNull != null) {
                    Text(
                        text = if (exceedsMax) "Exceeds available stock (Max $maxQtyOrNull $unitName)"
                        else "Max available in stock: $maxQtyOrNull $unitName",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (exceedsMax) LossCrimson else palette.textSecondary
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (parsed > 0L && !exceedsMax) onConfirm(parsed) },
                enabled = parsed > 0L && !exceedsMax,
                colors = ButtonDefaults.buttonColors(containerColor = palette.accentPurple, contentColor = Color.White),
                modifier = Modifier.testTag("direct_qty_dialog_confirm")
            ) {
                Text("Update Qty", fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun PriceGuardrailBanner(
    isSale: Boolean,
    enteredRate: Double?,
    costRate: Double,
    mrpRate: Double,
    unitName: String,
    modifier: Modifier = Modifier
) {
    val rate = enteredRate ?: 0.0
    val isBelowCost = isSale && rate > 0.0 && costRate > 0.0 && rate < (costRate - 0.005)
    val isAboveMrp = isSale && rate > 0.0 && mrpRate > 0.0 && rate > (mrpRate + 0.005)
    val visible = isBelowCost || isAboveMrp

    AnimatedVisibility(visible = visible, modifier = modifier.fillMaxWidth()) {
        val message = when {
            isBelowCost -> "Loss Alert: Selling at ${formatInr(rate)} is below Cost Price (${formatInr(costRate)}/$unitName). You can still save if intentional."
            isAboveMrp -> "Over-MRP Alert: Rate ${formatInr(rate)} exceeds MRP (${formatInr(mrpRate)}/$unitName). You can still save if intentional."
            else -> ""
        }
        Surface(
            color = LossCrimsonBg,
            border = BorderStroke(1.2.dp, LossCrimson.copy(alpha = 0.6f)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(if (isBelowCost) "below_cost_warning_banner" else "above_mrp_warning_banner")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Price Alert",
                    tint = LossCrimson,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = LossCrimson,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
