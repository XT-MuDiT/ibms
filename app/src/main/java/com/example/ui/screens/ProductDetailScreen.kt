package com.example.ui.screens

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
import androidx.compose.material3.Button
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

    SubScreenScaffold(
        title = product.name,
        subtitle = buildString {
            if (product.itemCode > 0) append("#${product.itemCode} • ")
            append(product.category)
            append(" • ${product.normalizedLevels} Levels")
        },
        onBack = onBack,
        actions = {
            Button(
                onClick = onOpenEditProduct,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ObsidianElevated,
                    contentColor = GoldBrightOnDark
                ),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.padding(end = 8.dp).testTag("product_detail_edit_button")
            ) {
                Icon(Icons.Default.Edit, contentDescription = strings.editStock, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(strings.editStock, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
        }
    ) { innerModifier ->
        LazyColumn(
            modifier = innerModifier
                .fillMaxSize()
                .testTag("product_detail_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Obsidian Stock Ledger Header Card
            item {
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
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = "LIVE INVENTORY BREAKDOWN",
                                    style = CredOverlineStyle,
                                    color = GoldBrightOnDark
                                )
                                Text(
                                    text = product.formattedStockSummary(improvizedMode),
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ObsidianOnPrimary
                                )
                                val stockQtyReadable = if (product.isWeightProduct()) {
                                    Product.formatGramsReadable(product.stockTotalPieces)
                                } else {
                                    "${product.stockTotalPieces} ${product.unit1Name}"
                                }
                                Text(
                                    text = "Valuation: ${formatInr(product.stockValuation())} ($stockQtyReadable)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMutedOnDark
                                )
                            }
                            CredCircleBadge(
                                icon = if (product.isLowStock) Icons.Default.Warning else Icons.Default.Inventory2,
                                tint = if (product.isLowStock) CrimsonBrightOnDark else GoldBrightOnDark,
                                containerColor = ObsidianElevated,
                                size = 44.dp
                            )
                        }

                        val openingTxt = if (product.isWeightProduct()) Product.formatGramsReadable(product.openingStockPieces) else "${product.openingStockPieces} ${product.unit1Name}"
                        val purchasedTxt = if (product.isWeightProduct()) "+${Product.formatGramsReadable(totalPurchasedPieces)}" else "+$totalPurchasedPieces ${product.unit1Name}"
                        val soldTxt = if (product.isWeightProduct()) "-${Product.formatGramsReadable(totalSoldPieces)}" else "-$totalSoldPieces ${product.unit1Name}"

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StockMovementTile(
                                label = "OPENING",
                                value = openingTxt,
                                accent = GoldBrightOnDark,
                                modifier = Modifier.weight(1f).fillMaxHeight()
                            )
                            StockMovementTile(
                                label = "PURCHASED",
                                value = purchasedTxt,
                                accent = AmberBrightOnDark,
                                modifier = Modifier.weight(1f).fillMaxHeight()
                            )
                            StockMovementTile(
                                label = "SOLD",
                                value = soldTxt,
                                accent = SkyBrightOnDark,
                                modifier = Modifier.weight(1f).fillMaxHeight()
                            )
                        }
                    }
                }
            }

            // 2. Alert Level & Revenue Summary
            item {
                val alertLvl = UnitLevel.fromNumber(product.lowStockAlertLevel.coerceIn(1, product.normalizedLevels))
                val alertFactor = product.piecesInLevel(alertLvl).coerceAtLeast(1L)
                val alertUnits = product.lowStockThresholdPieces / alertFactor
                CredElevatedCard(
                    containerColor = if (product.isLowStock) LossCrimsonBg else SkyPositiveBg,
                    elevation = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (product.isLowStock) "LOW STOCK ALERT TRIGGERED" else "STOCK LEVEL HEALTHY",
                                style = CredOverlineStyle,
                                color = if (product.isLowStock) LossCrimson else SkyPositive
                            )
                            Text(
                                text = "Threshold: $alertUnits ${product.unitName(alertLvl)} (${product.lowStockThresholdPieces} ${product.unit1Name})",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary
                            )
                        }
                        if (isBoss) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text("PROFIT EARNED", style = CredOverlineStyle, color = InkSecondary)
                                Text(
                                    text = formatCompactInr(product.totalProfit),
                                    style = CredMonoMediumStyle,
                                    color = SkyPositive
                                )
                            }
                        }
                    }
                }
            }

            // 3. Multi-Level Rate Matrix Card
            item {
                CredBracketCard(bracketColor = CobaltPrimary, elevation = 6.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "UNIT PRICING MATRIX (${product.normalizedLevels} LEVELS)",
                            style = CredOverlineStyle,
                            color = ChampagneGold
                        )
                        product.displayLevels(improvizedMode).reversed().forEachIndexed { idx, lvl ->
                            if (idx > 0) HorizontalDivider(color = BorderHairline)
                            val pcs = product.piecesInLevel(lvl)
                            val sp = product.effectiveSpForLevel(lvl)
                            val cp = product.effectiveCpForLevel(lvl)
                            val mrp = product.effectiveMrpForLevel(lvl)
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "1 ${product.unitName(lvl)}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = "= $pcs ${product.unit1Name}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkSecondary
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    if (mrp > 0) {
                                        Text("MRP ${formatInr(mrp)}", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                                    }
                                    if (isBoss) {
                                        Text("CP ${formatInr(cp)}", style = MaterialTheme.typography.labelSmall, color = CoralSecondary, fontWeight = FontWeight.Bold)
                                    }
                                    Surface(color = ObsidianPrimary, shape = RoundedCornerShape(6.dp)) {
                                        Text(
                                            text = "SP ${formatInr(sp)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = GoldBrightOnDark,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Chronological Buy & Sell History
            item {
                Text(
                    text = "BUY & SELL TRANSACTION HISTORY (${historyRows.size})",
                    style = CredOverlineStyle,
                    color = InkSecondary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (historyRows.isEmpty()) {
                item {
                    CredElevatedCard(elevation = 4.dp, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "No Purchase or Sale bills recorded for ${product.name} yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            } else {
                items(historyRows, key = { it.transaction.id }) { row ->
                    val txn = row.transaction
                    val isSale = txn.type == "SALE"
                    CredElevatedCard(
                        onClick = { onOpenBillDetail(txn.id) },
                        elevation = 4.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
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
                                    tint = if (isSale) CobaltPrimary else CoralSecondary,
                                    containerColor = if (isSale) SurfaceMuted else CoralContainer,
                                    size = 38.dp
                                )
                                Column {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            color = if (isSale) ObsidianPrimary else CoralContainer,
                                            shape = RoundedCornerShape(5.dp)
                                        ) {
                                            Text(
                                                text = if (isSale) "SOLD" else "BOUGHT",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (isSale) GoldBrightOnDark else CoralOnContainer,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        Text(
                                            text = txn.billNumber.ifBlank { txn.id.take(6) },
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = InkPrimary
                                        )
                                    }
                                    Text(
                                        text = "${txn.partyName} • ${formatDateOnly(txn.effectiveBillDateMs())}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${if (isSale) "-" else "+"}${row.quantity} ${row.unitName}",
                                    style = CredMonoMediumStyle,
                                    color = if (isSale) LossCrimson else SkyPositive
                                )
                                Text(
                                    text = "${formatInr(row.lineTotal)} (@ ₹${row.rate.toInt()})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkSecondary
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
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = ObsidianElevated,
        border = BorderStroke(1.dp, BorderObsidian),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(text = label, style = CredOverlineStyle, color = accent, maxLines = 1)
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                color = ObsidianOnPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
