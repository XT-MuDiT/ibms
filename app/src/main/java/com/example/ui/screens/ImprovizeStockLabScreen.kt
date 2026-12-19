package com.example.ui.screens

import com.example.ui.theme.NeoOnAccent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Verified
import com.example.ui.neo.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.example.ui.neo.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import com.example.data.model.BusinessProfile
import com.example.data.model.Product
import com.example.ui.components.CredElevatedCard
import com.example.ui.components.CredObsidianCard
import com.example.ui.theme.AuroraAmber
import com.example.ui.theme.AuroraBlue
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.AuroraEmerald
import com.example.ui.theme.AuroraPink
import com.example.ui.theme.AuroraPurple
import com.example.ui.theme.CredMonoMediumStyle
import com.example.ui.theme.CredOverlineStyle
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.util.formatInr

/**
 * Interactive Settings Sandbox ("Improvize Stock Add Lab") letting Boss test zero-math Weight,
 * Odd-Pack Carton, and Simple Bulk flows safely before tapping "Approve & Apply Live".
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImprovizeStockLabScreen(
    isApprovedLive: Boolean,
    profile: BusinessProfile?,
    onSetApproved: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalIbmsPalette.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var justApprovedBanner by remember { mutableStateOf(false) }

    val tabs = listOf(
        "Weight (1 Kg)" to Icons.Default.Scale,
        "Odd Carton" to Icons.Default.Layers,
        "Simple Bulk" to Icons.Default.Inventory2
    )

    BackHandler(onBack = onBack)
    Scaffold(
        containerColor = palette.canvas,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Improvize Stock Add Lab",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.textPrimary
                        )
                        Text(
                            text = if (isApprovedLive) "Live across Stock, Purchase & Sales" else "Safe Sandbox — Test before going Live",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isApprovedLive) palette.accentEmerald else palette.textSecondary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("lab_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = palette.textPrimary)
                    }
                },
                actions = {
                    Surface(
                        color = if (isApprovedLive) AuroraEmerald.copy(alpha = 0.16f) else AuroraAmber.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isApprovedLive) AuroraEmerald.copy(alpha = 0.45f) else AuroraAmber.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Text(
                            text = if (isApprovedLive) "LIVE" else "SANDBOX",
                            style = CredOverlineStyle,
                            color = if (isApprovedLive) palette.accentEmerald else AuroraAmber,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = palette.card)
            )
        },
        bottomBar = {
            Surface(
                color = palette.card,
                shadowElevation = 12.dp,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AnimatedVisibility(visible = justApprovedBanner) {
                        Surface(
                            color = AuroraEmerald.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, AuroraEmerald.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Verified, contentDescription = null, tint = palette.accentEmerald, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "Approved! New Weight, Odd-Pack & Natural Kg/Bag displays are now active in Stock, Purchase & Sales.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    if (!isApprovedLive) {
                        Button(
                            onClick = {
                                onSetApproved(true)
                                justApprovedBanner = true
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AuroraEmerald,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("approve_improvize_stock_btn")
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Approve & Apply Live",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onSetApproved(false)
                                    justApprovedBanner = false
                                },
                                border = BorderStroke(1.dp, palette.border),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("revert_classic_stock_btn")
                            ) {
                                Text("Use Classic Mode", color = palette.textSecondary, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = onBack,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AuroraPurple,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1.2f)
                                    .height(50.dp)
                            ) {
                                Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Live • Done", fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .testTag("improvize_stock_lab_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                CredObsidianCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(AuroraPurple, AuroraCyan))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Science, contentDescription = null, tint = Color.White)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ZERO-MATH WHOLESALE LAB",
                                style = CredOverlineStyle,
                                color = AuroraCyan
                            )
                            Text(
                                text = "Test simplified Weight (1 Kg MRP only), Odd-Pack Cartons & Bulk Stock here without changing live inventory until you tap Approve.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tabs.forEachIndexed { idx, (label, icon) ->
                        val selected = selectedTab == idx
                        Surface(
                            onClick = { selectedTab = idx },
                            color = if (selected) AuroraPurple else palette.card,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, if (selected) AuroraPurple else palette.border),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("lab_tab_$idx")
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    tint = if (selected) Color.White else palette.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (selected) Color.White else palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            item {
                AnimatedContent(targetState = selectedTab, label = "lab_tab_content") { tabIdx ->
                    when (tabIdx) {
                        0 -> WeightSandboxPanel()
                        1 -> OddPackSandboxPanel()
                        else -> SimpleBulkSandboxPanel(profile = profile)
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun WeightSandboxPanel() {
    val palette = LocalIbmsPalette.current
    var kiranaMode by remember { mutableStateOf(true) } // true = 100g min, false = 1g min (Spice)
    var enterByBagRate by remember { mutableStateOf(true) }
    var itemName by remember { mutableStateOf("Desi Sugar 50Kg Bag") }
    var bagKgText by remember { mutableStateOf("50") }
    var kgMrpText by remember { mutableStateOf("48") }
    var rateBuyText by remember { mutableStateOf("1950") }
    var rateSellText by remember { mutableStateOf("2150") }
    var openBagsText by remember { mutableStateOf("10") }
    var openExtraKgText by remember { mutableStateOf("0") }
    var simulatedSaleGrams by remember { mutableStateOf(500L) }

    val bagKg = (bagKgText.toLongOrNull() ?: 50L).coerceAtLeast(1L)
    val mrpKg = kgMrpText.toDoubleOrNull() ?: 0.0
    val buyInput = rateBuyText.toDoubleOrNull() ?: 0.0
    val sellInput = rateSellText.toDoubleOrNull() ?: 0.0

    val cpKg = if (enterByBagRate) buyInput / bagKg else buyInput
    val spKg = if (enterByBagRate) sellInput / bagKg else sellInput
    val cpBag = cpKg * bagKg
    val spBag = spKg * bagKg

    val openBags = openBagsText.toLongOrNull() ?: 0L
    val openExtraKg = openExtraKgText.toLongOrNull() ?: 0L
    val totalGrams = (openBags * bagKg + openExtraKg) * 1000L

    val previewProd = Product(
        name = itemName.ifBlank { "Sugar" },
        unitLevels = 4,
        unit1Name = "g",
        unit2Name = "100g",
        unit3Name = "Kg",
        unit4Name = "Bag",
        unit1PerUnit2 = 100L,
        unit2PerUnit3 = 10L,
        unit3PerUnit4 = bagKg,
        isWeightBased = true,
        weightMinGrams = if (kiranaMode) 100 else 1,
        stockTotalPieces = totalGrams,
        mrp1 = mrpKg / 1000.0,
        mrp2 = mrpKg / 10.0,
        mrp3 = mrpKg,
        mrp4 = mrpKg * bagKg,
        cp1 = cpKg / 1000.0,
        cp2 = cpKg / 10.0,
        cp3 = cpKg,
        cp4 = cpBag,
        sp1 = spKg / 1000.0,
        sp2 = spKg / 10.0,
        sp3 = spKg,
        sp4 = spBag
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        CredElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("1. WEIGHT PRECISION TYPE", style = CredOverlineStyle, color = palette.accentPurple)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = kiranaMode,
                        onClick = {
                            kiranaMode = true
                            itemName = "Desi Sugar 50Kg Bag"
                            bagKgText = "50"
                            kgMrpText = "48"
                            enterByBagRate = true
                            rateBuyText = "1950"
                            rateSellText = "2150"
                            openBagsText = "10"
                            simulatedSaleGrams = 500L
                        },
                        label = { Text("Kirana Bulk (100g min)", fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AuroraEmerald,
                            selectedLabelColor = NeoOnAccent,
                            containerColor = palette.cardMuted,
                            labelColor = palette.textPrimary
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = !kiranaMode,
                        onClick = {
                            kiranaMode = false
                            itemName = "Green Elaichi (Cardamom)"
                            bagKgText = "5"
                            kgMrpText = "3200"
                            enterByBagRate = false
                            rateBuyText = "2400"
                            rateSellText = "2800"
                            openBagsText = "2"
                            simulatedSaleGrams = 100L
                        },
                        label = { Text("Fine / Spices (1g min)", fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AuroraPurple,
                            selectedLabelColor = NeoOnAccent,
                            containerColor = palette.cardMuted,
                            labelColor = palette.textPrimary
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = itemName,
                    onValueChange = { itemName = it },
                    label = { Text("Practice Item Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = bagKgText,
                        onValueChange = { bagKgText = it.filter(Char::isDigit) },
                        label = { Text("1 Bag = ? Kg") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = kgMrpText,
                        onValueChange = { kgMrpText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("1 Kg MRP ONLY (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1.2f)
                    )
                }

                Text(
                    text = "Never asks for 1g MRP — 100g, 250g, 500g & Bag MRPs auto-calculate cleanly.",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.accentEmerald,
                    fontWeight = FontWeight.SemiBold
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = enterByBagRate,
                        onClick = { enterByBagRate = true },
                        label = { Text("Enter 1 Bag Rate", fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AuroraBlue,
                            selectedLabelColor = NeoOnAccent,
                            containerColor = palette.cardMuted,
                            labelColor = palette.textPrimary
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = !enterByBagRate,
                        onClick = { enterByBagRate = false },
                        label = { Text("Enter 1 Kg Rate", fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AuroraBlue,
                            selectedLabelColor = NeoOnAccent,
                            containerColor = palette.cardMuted,
                            labelColor = palette.textPrimary
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }

                val unitSuffix = if (enterByBagRate) "1 Bag ($bagKg Kg)" else "1 Kg"
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = rateBuyText,
                        onValueChange = { rateBuyText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Buy / $unitSuffix") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = rateSellText,
                        onValueChange = { rateSellText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Sell / $unitSuffix") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = openBagsText,
                        onValueChange = { openBagsText = it.filter(Char::isDigit) },
                        label = { Text("Opening Bags") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = openExtraKgText,
                        onValueChange = { openExtraKgText = it.filter(Char::isDigit) },
                        label = { Text("+ Loose Kg") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Live Natural Display Preview
        CredElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("HOW IT SHOWS IN STOCK & BILLING", style = CredOverlineStyle, color = palette.accentEmerald)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = previewProd.formattedNaturalWeight(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = palette.textPrimary
                        )
                        Text(
                            text = "Instead of confusing '${totalGrams} g'",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary
                        )
                    }
                    Surface(
                        color = AuroraEmerald.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "${formatInr(spKg)}/Kg",
                            style = CredMonoMediumStyle,
                            color = palette.accentEmerald,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                HorizontalDivider(color = palette.border.copy(alpha = 0.6f))

                Text("SIMULATE CUSTOMER SALE QUICK-PICK", style = CredOverlineStyle, color = palette.textSecondary)
                val quickGrams = if (kiranaMode) {
                    listOf(100L to "100g", 250L to "250g", 500L to "500g", 1000L to "1 Kg", (bagKg * 1000L) to "1 Bag")
                } else {
                    listOf(1L to "1g", 10L to "10g", 50L to "50g", 100L to "100g", 1000L to "1 Kg")
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(quickGrams) { (grams, label) ->
                        val active = simulatedSaleGrams == grams
                        Surface(
                            onClick = { simulatedSaleGrams = grams },
                            color = if (active) AuroraPurple else palette.cardMuted,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (active) AuroraPurple else palette.border)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (active) Color.White else palette.textPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                val salePrice = (spKg / 1000.0) * simulatedSaleGrams
                val saleCost = (cpKg / 1000.0) * simulatedSaleGrams
                val saleMrp = (mrpKg / 1000.0) * simulatedSaleGrams
                Surface(
                    color = palette.cardMuted,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Selling ${Product.formatGramsReadable(simulatedSaleGrams)}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "Cost ${formatInr(saleCost)} • MRP ${formatInr(saleMrp)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary
                            )
                        }
                        Text(
                            text = formatInr(salePrice),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = palette.accentEmerald
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OddPackSandboxPanel() {
    val palette = LocalIbmsPalette.current
    var itemName by remember { mutableStateOf("Rajshree ₹20") }
    var pcsPerSackText by remember { mutableStateOf("50") }
    var sacksPerCtnText by remember { mutableStateOf("2") }
    var extraPktText by remember { mutableStateOf("1") }
    var ctnCostText by remember { mutableStateOf("1818") }
    var ctnSellText by remember { mutableStateOf("1919") }

    val pcsPerSack = (pcsPerSackText.toLongOrNull() ?: 50L).coerceAtLeast(1L)
    val sacksPerCtn = (sacksPerCtnText.toLongOrNull() ?: 2L).coerceAtLeast(1L)
    val extraPkts = (extraPktText.toLongOrNull() ?: 0L).coerceAtLeast(0L)
    val totalPktsInCtn = sacksPerCtn * pcsPerSack + extraPkts
    val ctnCp = ctnCostText.toDoubleOrNull() ?: 0.0
    val ctnSp = ctnSellText.toDoubleOrNull() ?: 0.0
    val perPktCp = if (totalPktsInCtn > 0L) ctnCp / totalPktsInCtn else 0.0
    val perPktSp = if (totalPktsInCtn > 0L) ctnSp / totalPktsInCtn else 0.0
    val stdSackCp = perPktCp * pcsPerSack
    val marginPct = if (ctnCp > 0.0) ((ctnSp - ctnCp) / ctnCp) * 100.0 else 0.0

    CredElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("ODD / EXTRA-PACK CARTON BUILDER", style = CredOverlineStyle, color = AuroraPink)
                Surface(
                    onClick = {
                        itemName = "Rajshree ₹20"
                        pcsPerSackText = "50"
                        sacksPerCtnText = "2"
                        extraPktText = "1"
                        ctnCostText = "1818"
                        ctnSellText = "1919"
                    },
                    color = AuroraPink.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Load Rajshree 50×2+1",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = AuroraPink,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            OutlinedTextField(
                value = itemName,
                onValueChange = { itemName = it },
                label = { Text("Item Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Surface(
                color = palette.cardMuted,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "VISUAL PACK SENTENCE",
                        style = CredOverlineStyle,
                        color = palette.textSecondary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = pcsPerSackText,
                            onValueChange = { pcsPerSackText = it.filter(Char::isDigit) },
                            label = { Text("1 Sack = ? Pkt") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = sacksPerCtnText,
                            onValueChange = { sacksPerCtnText = it.filter(Char::isDigit) },
                            label = { Text("Full Sacks / Ctn") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = extraPktText,
                            onValueChange = { extraPktText = it.filter(Char::isDigit) },
                            label = { Text("+ Extra Pkt") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Surface(
                        color = AuroraPurple.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "1 Carton = $sacksPerCtn Sack ($pcsPerSack Pkt each) + $extraPkts Loose Pkt = $totalPktsInCtn Pkt Total",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.textPrimary,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = ctnCostText,
                    onValueChange = { ctnCostText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("1 Carton Buy Rate (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = ctnSellText,
                    onValueChange = { ctnSellText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("1 Carton Sell Rate (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(color = palette.border.copy(alpha = 0.6f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = palette.cardMuted,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("PER PKT (EXACT)", style = CredOverlineStyle, color = palette.textSecondary)
                        Text("CP ${formatInr(perPktCp)}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black, color = palette.textPrimary)
                        Text("SP ${formatInr(perPktSp)}", style = MaterialTheme.typography.labelSmall, color = palette.accentEmerald, fontWeight = FontWeight.Bold)
                    }
                }
                Surface(
                    color = palette.cardMuted,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("1 SACK ($pcsPerSack PKT)", style = CredOverlineStyle, color = palette.textSecondary)
                        Text("CP ${formatInr(stdSackCp)}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black, color = palette.textPrimary)
                        Text("Margin ${String.format(java.util.Locale.US, "%.1f%%", marginPct)}", style = MaterialTheme.typography.labelSmall, color = AuroraAmber, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

private data class SandboxBulkRow(
    val id: Int,
    val name: String,
    val category: String,
    val isWeight: Boolean,
    val mrpKgOrPc: String,
    val bulkQty: String
)

@Composable
private fun SimpleBulkSandboxPanel(profile: BusinessProfile?) {
    val palette = LocalIbmsPalette.current
    val ranges = remember(profile?.itemCodeRanges) {
        BusinessProfile.parseItemCodeRanges(profile?.itemCodeRanges.orEmpty())
    }
    val rows = remember {
        mutableStateListOf(
            SandboxBulkRow(1, "Fortune Chakki Atta", "Grocery & Oil", true, "46", "12"),
            SandboxBulkRow(2, "Vimal ₹10 Pack", "Tobacco", false, "10", "5")
        )
    }

    CredElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("SIMPLE BULK STOCK ADD PREVIEW", style = CredOverlineStyle, color = AuroraBlue)
                    Text(
                        text = "Auto-codes by Category + natural Bags/Cartons + 1 Kg MRP only",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary
                    )
                }
                Surface(
                    onClick = {
                        val nextId = (rows.maxOfOrNull { it.id } ?: 0) + 1
                        rows.add(SandboxBulkRow(nextId, "New Item $nextId", "Biscuits", false, "20", "4"))
                    },
                    color = AuroraBlue.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = AuroraBlue, modifier = Modifier.size(16.dp))
                        Text("Add Row", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = AuroraBlue)
                    }
                }
            }

            rows.forEachIndexed { idx, row ->
                val matchedCode = (ranges.firstOrNull { it.category.equals(row.category, true) }?.startCode ?: 500L) + idx
                Surface(
                    color = palette.cardMuted,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth()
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
                            Surface(
                                color = AuroraPurple.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "#$matchedCode • ${row.category}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = palette.accentPurple,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Surface(
                                color = if (row.isWeight) AuroraEmerald.copy(alpha = 0.14f) else AuroraBlue.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.clickable {
                                    rows[idx] = row.copy(isWeight = !row.isWeight)
                                }
                            ) {
                                Text(
                                    text = if (row.isWeight) "Weight (100g min) • Tap to switch" else "Pack (Pc/Ctn) • Tap to switch",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (row.isWeight) palette.accentEmerald else AuroraBlue,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        OutlinedTextField(
                            value = row.name,
                            onValueChange = { rows[idx] = row.copy(name = it) },
                            label = { Text("Product Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = row.mrpKgOrPc,
                                onValueChange = { rows[idx] = row.copy(mrpKgOrPc = it.filter { c -> c.isDigit() || c == '.' }) },
                                label = { Text(if (row.isWeight) "1 Kg MRP (₹)" else "1 Pc MRP (₹)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = row.bulkQty,
                                onValueChange = { rows[idx] = row.copy(bulkQty = it.filter(Char::isDigit)) },
                                label = { Text(if (row.isWeight) "Open Bags (50 Kg)" else "Open Cartons") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        val q = row.bulkQty.toLongOrNull() ?: 0L
                        Text(
                            text = if (row.isWeight) "Live Stock Preview: $q Bags (${q * 50} Kg) • Min step 100g"
                            else "Live Stock Preview: $q Ctn • Ready for quick billing",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.accentEmerald,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
