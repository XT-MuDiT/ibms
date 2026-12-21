package com.example.ui.screens

import com.example.ui.util.tx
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Warning
import com.example.ui.neo.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.neo.NeoCard
import com.example.ui.neo.NeoHeroCard
import com.example.ui.neo.NeoIconTile
import com.example.ui.neo.NeoOverline
import com.example.ui.neo.NeoPill
import com.example.ui.neo.NeoRing
import com.example.ui.neo.NeoSectionHeader
import com.example.ui.neo.neoPressable
import com.example.ui.neo.neoRise
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.NeoAmountLarge
import com.example.ui.theme.NeoCoral
import com.example.ui.theme.NeoMint
import com.example.ui.theme.NeoOnSun
import com.example.ui.theme.NeoSky
import com.example.ui.theme.NeoSun
import com.example.ui.theme.NeoViolet
import com.example.ui.theme.neoInk
import com.example.data.model.BusinessTransaction
import com.example.data.model.Product
import com.example.data.model.UnitLevel
import com.example.ui.components.CredBracketCard
import com.example.ui.components.CredCircleBadge
import com.example.ui.components.CredElevatedCard
import com.example.ui.components.CredObsidianCard
import com.example.ui.components.SubScreenScaffold
import com.example.ui.localization.Strings
import com.example.ui.theme.AmberBrightOnDark
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BorderObsidian
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralOnContainer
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
import com.example.ui.util.formatCompactInr
import com.example.ui.util.formatDateOnly
import com.example.ui.util.formatInr

private data class ProductBillHistoryRow(
    val transaction: BusinessTransaction,
    val quantity: Long,
    val unitName: String,
    val totalPieces: Long,
    val rate: Double,
    val lineTotal: Double
)

@Composable
fun ProductDetailScreen(
    strings: Strings,
    product: Product,
    transactions: List<BusinessTransaction>,
    isBoss: Boolean,
    improvizedMode: Boolean = false,
    onOpenEditProduct: () -> Unit,
    onOpenBillDetail: (String) -> Unit,
    onBack: () -> Unit
) {
    val historyRows = remember(product.id, transactions) {
        transactions.mapNotNull { txn ->
            val matching = txn.parseLineItems().filter { it.productId == product.id }
            if (matching.isEmpty()) null
            else {
                val qtySum = matching.sumOf { it.quantity }
                val pcsSum = matching.sumOf { it.quantity * it.piecesPerUnit.coerceAtLeast(1L) }
                val totalAmt = matching.sumOf { it.lineTotal }
                val first = matching.first()
                ProductBillHistoryRow(
                    transaction = txn,
                    quantity = qtySum,
                    unitName = if (matching.size == 1) first.unitName else product.unit1Name,
                    totalPieces = pcsSum,
                    rate = if (matching.size == 1) first.rate else (totalAmt / qtySum.coerceAtLeast(1L)),
                    lineTotal = totalAmt
                )
            }
        }.sortedByDescending { it.transaction.effectiveBillDateMs() }
    }

    val totalPurchasedPieces = remember(historyRows) {
        historyRows.filter { it.transaction.type == "PURCHASE" }.sumOf { it.totalPieces }
    }
    val totalSoldPieces = remember(historyRows, product.totalSoldPieces) {
        maxOf(
            product.totalSoldPieces,
            historyRows.filter { it.transaction.type == "SALE" }.sumOf { it.totalPieces }
        )
    }

    val palette = LocalIbmsPalette.current
    val thresholdPcs = product.lowStockThresholdPieces.coerceAtLeast(1L)
    val stockHealth = (product.stockTotalPieces.toFloat() / (thresholdPcs.toFloat() * 3f)).coerceIn(0f, 1f)

    SubScreenScaffold(
        title = product.name,
        subtitle = buildString {
            if (product.itemCode > 0) append("#${product.itemCode} • ")
            append(product.category)
            append(" • ${product.normalizedLevels} Levels")
        },
        onBack = onBack,
        actions = {
            Box(
                modifier = Modifier
                    .padding(end = 10.dp)
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(NeoSun)
                    .neoPressable(scaleTo = 0.92f, onClick = onOpenEditProduct)
                    .testTag("product_detail_edit_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Edit, contentDescription = strings.editStock, tint = NeoOnSun, modifier = Modifier.size(20.dp))
            }
        }
    ) { innerModifier ->
        LazyColumn(
            modifier = innerModifier
                .fillMaxSize()
                .testTag("product_detail_screen"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Hero: live stock
            item {
                NeoHeroCard(Modifier.fillMaxWidth().neoRise(0)) {
                    Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                NeoOverline(tx("Abhi stock me", "In stock now"), color = NeoSun)
                                Text(
                                    text = product.formattedStockSummary(improvizedMode),
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                                val stockQtyReadable = if (product.isWeightProduct()) {
                                    Product.formatGramsReadable(product.stockTotalPieces)
                                } else {
                                    "${product.stockTotalPieces} ${product.unit1Name}"
                                }
                                Text(
                                    text = "Keemat ${formatInr(product.stockValuation())}  \u2022  $stockQtyReadable",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.62f)
                                )
                            }
                            NeoRing(progress = stockHealth, color = if (product.isLowStock) NeoCoral else NeoMint, size = 76.dp, thickness = 9.dp) {
                                Icon(
                                    if (product.isLowStock) Icons.Default.Warning else Icons.Default.Inventory2,
                                    contentDescription = null,
                                    tint = if (product.isLowStock) NeoCoral else NeoMint,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        val openingTxt = if (product.isWeightProduct()) Product.formatGramsReadable(product.openingStockPieces) else "${product.openingStockPieces} ${product.unit1Name}"
                        val purchasedTxt = if (product.isWeightProduct()) "+${Product.formatGramsReadable(totalPurchasedPieces)}" else "+$totalPurchasedPieces ${product.unit1Name}"
                        val soldTxt = if (product.isWeightProduct()) "-${Product.formatGramsReadable(totalSoldPieces)}" else "-$totalSoldPieces ${product.unit1Name}"

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            StockMovementTile(tx("Shuru me", "Opening"), openingTxt, NeoSky, Modifier.weight(1f))
                            StockMovementTile("Kharida", purchasedTxt, NeoViolet, Modifier.weight(1f))
                            StockMovementTile(tx("Becha", "Sold"), soldTxt, NeoMint, Modifier.weight(1f))
                        }
                    }
                }
            }

            // 2. Alert level & profit
            item {
                val alertLvl = UnitLevel.fromNumber(product.lowStockAlertLevel.coerceIn(1, product.normalizedLevels))
                val alertFactor = product.piecesInLevel(alertLvl).coerceAtLeast(1L)
                val alertUnits = product.lowStockThresholdPieces / alertFactor
                NeoCard(Modifier.fillMaxWidth().neoRise(1), glow = if (product.isLowStock) NeoCoral else NeoMint) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            NeoPill(
                                text = if (product.isLowStock) tx("Stock kam hai", "Stock is low") else tx("Stock theek hai", "Stock is fine"),
                                color = if (product.isLowStock) NeoCoral else NeoMint
                            )
                            Text(
                                text = "Alert limit: $alertUnits ${product.unitName(alertLvl)} (${product.lowStockThresholdPieces} ${product.unit1Name})",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                        if (isBoss) {
                            Column(horizontalAlignment = Alignment.End) {
                                NeoOverline(tx("Ab tak munafa", "Profit so far"))
                                Text(formatCompactInr(product.totalProfit), style = NeoAmountLarge, color = neoInk(NeoMint), maxLines = 1)
                            }
                        }
                    }
                }
            }

            // 3. Rate card
            item {
                NeoCard(Modifier.fillMaxWidth().neoRise(2)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NeoSectionHeader("Rate card", subtitle = "${product.normalizedLevels} unit level")
                        product.displayLevels(improvizedMode).reversed().forEachIndexed { idx, lvl ->
                            if (idx > 0) HorizontalDivider(color = palette.border)
                            val pcs = product.piecesInLevel(lvl)
                            val sp = product.effectiveSpForLevel(lvl)
                            val cp = product.effectiveCpForLevel(lvl)
                            val mrp = product.effectiveMrpForLevel(lvl)
                            val marginPct = if (cp > 0.0) ((sp - cp) / cp * 100.0) else 0.0
                            Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text("1 ${product.unitName(lvl)}", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                                    Text("= $pcs ${product.unit1Name}", style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                        if (isBoss) {
                                            Text("CP ${formatInr(cp)}", style = MaterialTheme.typography.labelMedium, color = neoInk(NeoCoral))
                                        }
                                        if (mrp > 0) {
                                            Text("MRP ${formatInr(mrp)}", style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
                                        }
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    NeoPill(text = "SP ${formatInr(sp)}", color = NeoSun, filled = true)
                                    if (isBoss && cp > 0.0) {
                                        Text(
                                            text = "${if (marginPct >= 0) "+" else ""}${marginPct.toInt()}% margin",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (marginPct >= 0) neoInk(NeoMint) else neoInk(NeoCoral)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Buy & sell history
            item {
                NeoSectionHeader(
                    tx("Kharid-bikri ka record", "Purchase-sale record"),
                    subtitle = tx("${historyRows.size} bill me ye item aaya", "This item is in ${historyRows.size} bills"),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (historyRows.isEmpty()) {
                item {
                    NeoCard(Modifier.fillMaxWidth()) {
                        Text(
                            text = tx("${product.name} ka abhi koi kharid ya bikri bill nahi hai.", "${product.name} has no purchase or sale bills yet."),
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            } else {
                items(historyRows, key = { it.transaction.id }) { row ->
                    val txn = row.transaction
                    val isSale = txn.type == "SALE"
                    NeoCard(Modifier.fillMaxWidth(), onClick = { onOpenBillDetail(txn.id) }) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            NeoIconTile(R.drawable.ic_nova_file, if (isSale) NeoMint else NeoViolet, size = 42.dp)
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    NeoPill(text = if (isSale) tx("BECHA", "SOLD") else tx("KHARIDA", "BOUGHT"), color = if (isSale) NeoMint else NeoViolet)
                                    Text(
                                        text = txn.billNumber.ifBlank { txn.id.take(6) },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = palette.textPrimary,
                                        maxLines = 1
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
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${if (isSale) "-" else "+"}${row.quantity} ${row.unitName}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isSale) neoInk(NeoCoral) else neoInk(NeoMint),
                                    maxLines = 1
                                )
                                Text(
                                    text = "${formatInr(row.lineTotal)} (@ \u20B9${row.rate.toInt()})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textSecondary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StockMovementTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        NeoOverline(label, color = Color.White.copy(alpha = 0.6f))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
