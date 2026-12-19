package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.AlertDialog
import com.example.ui.neo.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PaymentCollection
import com.example.ui.components.CredElevatedCard
import com.example.ui.components.SubScreenScaffold
import com.example.ui.theme.AuroraBlue
import com.example.ui.theme.AuroraEmerald
import com.example.ui.theme.AuroraPink
import com.example.ui.theme.AuroraPurple
import com.example.ui.theme.CredMonoLargeStyle
import com.example.ui.theme.CredMonoMediumStyle
import com.example.ui.theme.CredOverlineStyle
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.util.UpiPaymentQrDialog
import com.example.ui.util.formatInr
import com.example.ui.viewmodel.UiState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun PaymentCollectionsScreen(
    collectionsState: UiState<List<PaymentCollection>>,
    upiId: String = "",
    shopName: String = "",
    onAddManualCollection: (partyName: String, amount: Double, sourceApp: String, refNote: String) -> Unit,
    onAddQrCollection: ((partyName: String, amount: Double, sourceApp: String, verificationMode: String, refNote: String) -> Unit)? = null,
    onOpenTransaction: (String) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalIbmsPalette.current
    val allCollections = (collectionsState as? UiState.Success)?.data ?: emptyList()

    val todayStartMs = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    var filterIndex by remember { mutableIntStateOf(0) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showCustomQrDialog by remember { mutableStateOf(false) }
    var manualParty by remember { mutableStateOf("Walk-in Cash") }
    var manualAmount by remember { mutableStateOf("") }
    var manualApp by remember { mutableStateOf("GPAY_BUSINESS") }
    var manualRef by remember { mutableStateOf("") }

    val todayItems = remember(allCollections, todayStartMs) {
        allCollections.filter { it.collectedAtMs >= todayStartMs }
            .sortedByDescending { it.collectedAtMs }
    }
    val displayedItems = remember(allCollections, todayItems, filterIndex) {
        if (filterIndex == 0) todayItems else allCollections.sortedByDescending { it.collectedAtMs }
    }

    val todayTotal = remember(todayItems) { todayItems.sumOf { it.amount } }
    val allTimeTotal = remember(allCollections) { allCollections.sumOf { it.amount } }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = palette.card,
            title = { Text("Log Counter UPI Receipt", fontWeight = FontWeight.ExtraBold, color = palette.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = manualParty,
                        onValueChange = { manualParty = it },
                        label = { Text("Customer Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = manualAmount,
                        onValueChange = { raw -> manualAmount = raw.filter { it.isDigit() || it == '.' } },
                        label = { Text("Amount (₹) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("upi_manual_amount_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("GPAY_BUSINESS" to "GPay", "PHONEPE_BUSINESS" to "PhonePe", "PAYTM_BUSINESS" to "Paytm").forEach { (code, label) ->
                            FilterChip(
                                selected = manualApp == code,
                                onClick = { manualApp = code },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AuroraPurple,
                                    selectedLabelColor = NeoOnAccent,
                                    containerColor = palette.cardMuted,
                                    labelColor = palette.textPrimary
                                )
                            )
                        }
                    }
                    OutlinedTextField(
                        value = manualRef,
                        onValueChange = { manualRef = it.take(40) },
                        label = { Text("UTR / Ref Note (Optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                val parsed = manualAmount.toDoubleOrNull() ?: 0.0
                Button(
                    onClick = {
                        if (parsed > 0.0) {
                            onAddManualCollection(manualParty.trim().ifBlank { "Walk-in Cash" }, parsed, manualApp, manualRef.trim())
                            manualAmount = ""
                            manualRef = ""
                            showAddDialog = false
                        }
                    },
                    enabled = parsed > 0.0,
                    colors = ButtonDefaults.buttonColors(containerColor = AuroraEmerald, contentColor = Color.White)
                ) {
                    Text("Save Entry", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showCustomQrDialog) {
        UpiPaymentQrDialog(
            upiId = upiId,
            shopName = shopName,
            qrAmount = 0.0,
            totalBillAmount = 0.0,
            cashPaidAmount = 0.0,
            billNumber = "CUSTOM",
            onMarkPaidAndClose = { _, _, _ -> showCustomQrDialog = false },
            onCustomAmountPaidAndClose = { amount, sourceApp, verificationMode, refNote ->
                if (onAddQrCollection != null) {
                    onAddQrCollection("Counter QR Customer", amount, sourceApp, verificationMode, refNote)
                } else {
                    onAddManualCollection("Counter QR Customer", amount, sourceApp, refNote)
                }
                showCustomQrDialog = false
            },
            onDismiss = { showCustomQrDialog = false }
        )
    }

    SubScreenScaffold(
        title = "UPI QR & Collections",
        subtitle = "CUSTOM AMOUNT NPCI QR & COUNTER LOGS",
        onBack = onBack,
        actions = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(end = 8.dp)
            ) {
                Button(
                    onClick = { showCustomQrDialog = true },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accentPurple, contentColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("upi_custom_qr_btn")
                ) {
                    Icon(Icons.Default.QrCode2, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Custom QR", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { showAddDialog = true },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("upi_log_manual_btn")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Log", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { innerModifier ->
        LazyColumn(
            modifier = innerModifier
                .fillMaxSize()
                .testTag("payment_collections_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, palette.accentPurple.copy(alpha = 0.45f)),
                    shadowElevation = if (palette.isDark) 4.dp else 10.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(palette.heroStart, palette.heroMid, palette.accentPurple)))
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "TODAY'S UPI COLLECTED",
                                        style = CredOverlineStyle,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                    Text(
                                        text = formatInr(todayTotal),
                                        style = CredMonoLargeStyle.copy(fontSize = 30.sp),
                                        fontWeight = FontWeight.Black,
                                        color = Color.White
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.22f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.QrCode2, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    color = Color.White.copy(alpha = 0.18f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text("PAYMENTS TODAY", style = CredOverlineStyle.copy(fontSize = 9.sp), color = Color.White.copy(alpha = 0.85f))
                                        Text("${todayItems.size} receipts", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                    }
                                }
                                Surface(
                                    color = Color.White.copy(alpha = 0.18f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text("ALL-TIME UPI LOGGED", style = CredOverlineStyle.copy(fontSize = 9.sp), color = Color.White.copy(alpha = 0.85f))
                                        Text(formatInr(allTimeTotal), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Today (${todayItems.size})", "All (${allCollections.size})").forEachIndexed { idx, label ->
                        FilterChip(
                            selected = filterIndex == idx,
                            onClick = { filterIndex = idx },
                            label = { Text(label, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AuroraEmerald,
                                selectedLabelColor = NeoOnAccent,
                                containerColor = palette.cardMuted,
                                labelColor = palette.textPrimary
                            ),
                            modifier = Modifier.testTag("upi_feed_filter_$idx")
                        )
                    }
                }
            }

            if (displayedItems.isEmpty()) {
                item {
                    CredElevatedCard {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.QrCode2, contentDescription = null, tint = palette.textSecondary, modifier = Modifier.size(32.dp))
                            Text(
                                text = "No UPI QR payments logged yet",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "Tap Custom QR above or use Dynamic UPI QR during counter checkout.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                    }
                }
            } else {
                items(displayedItems, key = { it.id.ifBlank { "${it.collectedAtMs}_${it.amount}" } }) { item ->
                    val appLabel = when {
                        item.sourceApp.contains("GPAY") -> "GPay"
                        item.sourceApp.contains("PHONEPE") -> "PhonePe"
                        item.sourceApp.contains("PAYTM") -> "Paytm"
                        item.sourceApp.contains("BHIM") -> "BHIM"
                        else -> "UPI QR"
                    }
                    val appTint = when (appLabel) {
                        "GPay" -> AuroraBlue
                        "PhonePe" -> AuroraPurple
                        "Paytm" -> Color(0xFF00BAF2)
                        else -> AuroraEmerald
                    }
                    val timeStr = remember(item.collectedAtMs) {
                        if (item.collectedAtMs <= 0L) "Just now"
                        else SimpleDateFormat("dd MMM • hh:mm a", Locale.getDefault()).format(Date(item.collectedAtMs))
                    }

                    CredElevatedCard(
                        onClick = {
                            if (item.transactionId.isNotBlank()) onOpenTransaction(item.transactionId)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(appTint.copy(alpha = if (palette.isDark) 0.22f else 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = appLabel,
                                    tint = appTint,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = item.partyName.ifBlank { "Walk-in Cash" },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = palette.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Surface(
                                        color = AuroraPink.copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "QR",
                                            style = CredOverlineStyle.copy(fontSize = 8.sp),
                                            color = palette.accentPink,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = buildString {
                                        append(appLabel)
                                        if (item.billNumber.isNotBlank()) append(" • Bill ${item.billNumber}")
                                        append(" • $timeStr")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (item.referenceNote.isNotBlank()) {
                                    Text(
                                        text = "Ref: ${item.referenceNote}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.accentBlue,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Text(
                                text = "+${formatInr(item.amount)}",
                                style = CredMonoMediumStyle,
                                fontWeight = FontWeight.Black,
                                color = palette.accentEmerald
                            )
                        }
                    }
                }
            }
        }
    }
}
