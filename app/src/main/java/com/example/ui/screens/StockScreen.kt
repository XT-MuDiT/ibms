package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import com.example.ui.theme.NeoOnAccent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.example.ui.neo.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.Product
import com.example.data.model.UnitLevel
import com.example.ui.components.BarcodeScannerScreen
import com.example.ui.components.CredConfirmDialog
import com.example.ui.components.CredElevatedCard
import com.example.ui.components.EmptyStateVectorCard
import com.example.ui.components.ListSkeletonView
import com.example.ui.components.TrainingTipBanner
import com.example.ui.localization.Strings
import com.example.ui.theme.AuroraAmber
import com.example.ui.theme.AuroraBlue
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.AuroraEmerald
import com.example.ui.theme.AuroraPink
import com.example.ui.theme.AuroraPurple
import com.example.ui.theme.AuroraRose
import com.example.ui.theme.CredMonoLargeStyle
import com.example.ui.theme.CredMonoMediumStyle
import com.example.ui.theme.CredOverlineStyle
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.LossCrimson
import com.example.ui.util.formatCompactInr
import com.example.ui.util.formatInr
import com.example.ui.viewmodel.UiState

private enum class StockFilterMode(val label: String) {
    HIGH_TO_LOW("High Value"),
    LOW_TO_HIGH("Low Value"),
    LOW_STOCK("Low Stock")
}

@Composable
fun StockScreen(
    strings: Strings,
    productsState: UiState<List<Product>>,
    isBoss: Boolean,
    trainingMode: Boolean,
    improvizedMode: Boolean = false,
    onOpenAddProduct: () -> Unit,
    onOpenBulkAdd: () -> Unit = {},
    onOpenEditProduct: (Product) -> Unit,
    onOpenProductDetail: (Product) -> Unit,
    onAdjustStock: (Product, Long) -> Unit,
    onDeleteProduct: (String) -> Unit
) {
    val palette = LocalIbmsPalette.current
    var searchQuery by remember { mutableStateOf("") }
    var filterMode by remember { mutableStateOf(StockFilterMode.HIGH_TO_LOW) }
    var selectedCategory by remember { mutableStateOf("ALL") }
    var isGridLayout by remember { mutableStateOf(false) }
    var productToDelete by remember { mutableStateOf<Product?>(null) }
    var showScanner by remember { mutableStateOf(false) }

    if (showScanner) {
        BarcodeScannerScreen(
            title = strings.scanBarcode,
            onBarcodeDetected = { code ->
                searchQuery = code
                showScanner = false
            },
            onBack = { showScanner = false }
        )
        return
    }

    productToDelete?.let { prod ->
        CredConfirmDialog(
            title = strings.deleteProduct,
            message = "Remove \"${prod.name}\" (#${prod.itemCode}) from wholesale stock?",
            confirmLabel = strings.deleteProduct,
            dismissLabel = strings.cancel,
            confirmColor = LossCrimson,
            icon = Icons.Default.DeleteOutline,
            onConfirm = {
                onDeleteProduct(prod.id)
                productToDelete = null
            },
            onDismiss = { productToDelete = null }
        )
    }

    if (productsState is UiState.Loading) {
        ListSkeletonView()
        return
    }

    val allProducts = (productsState as? UiState.Success)?.data ?: emptyList()
    val categories = remember(allProducts) {
        listOf("ALL") + allProducts.map { it.category.ifBlank { "General" } }.distinct().sorted()
    }
    val filteredProducts = remember(allProducts, searchQuery, filterMode, selectedCategory) {
        allProducts
            .filter { prod ->
                val q = searchQuery.trim()
                val matchesQuery = q.isBlank() ||
                    prod.name.contains(q, ignoreCase = true) ||
                    prod.category.contains(q, ignoreCase = true) ||
                    prod.barcode.equals(q, ignoreCase = true) ||
                    prod.itemCode.toString().contains(q)
                val matchesCat = selectedCategory == "ALL" || prod.category.ifBlank { "General" } == selectedCategory
                val matchesLow = filterMode != StockFilterMode.LOW_STOCK || prod.isLowStock
                matchesQuery && matchesCat && matchesLow
            }
            .let { list ->
                when (filterMode) {
                    StockFilterMode.HIGH_TO_LOW -> list.sortedByDescending { it.stockValuation() }
                    StockFilterMode.LOW_TO_HIGH -> list.sortedBy { it.stockValuation() }
                    StockFilterMode.LOW_STOCK -> list.sortedBy { it.stockTotalPieces }
                }
            }
    }

    val totalValuation = allProducts.sumOf { it.totalStockCostValue() }
    val totalPieces = allProducts.sumOf { it.stockTotalPieces }
    val lowCount = allProducts.count { it.isLowStock }
    val healthyPct = if (allProducts.isNotEmpty()) {
        (((allProducts.size - lowCount).toFloat() / allProducts.size.toFloat()) * 100f).toInt()
    } else 100

    Box(modifier = Modifier.fillMaxSize().testTag("stock_screen")) {
        Column(modifier = Modifier.fillMaxSize()) {
            // PINNED SEARCH, SCANNER & FILTER HEADER (Never scrolls off screen when keyboard opens!)
            Surface(
                color = palette.canvas.copy(alpha = 0.96f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = palette.accentPurple) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Default.Close, contentDescription = "Clear search", tint = palette.textSecondary)
                                    }
                                }
                            },
                            placeholder = { Text("Search name, #code, category...", maxLines = 1, overflow = TextOverflow.Ellipsis) },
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
                            modifier = Modifier.weight(1f).testTag("stock_search_input")
                        )
                        Surface(
                            onClick = { showScanner = true },
                            color = palette.card,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, palette.border),
                            modifier = Modifier.size(52.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.QrCodeScanner, contentDescription = "Scan", tint = palette.accentBlue)
                            }
                        }
                        Surface(
                            onClick = { isGridLayout = !isGridLayout },
                            color = palette.card,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, palette.border),
                            modifier = Modifier.size(52.dp).testTag("stock_layout_toggle")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isGridLayout) Icons.Default.ViewAgenda else Icons.Default.GridView,
                                    contentDescription = "Toggle Layout",
                                    tint = palette.accentPurple
                                )
                            }
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(StockFilterMode.entries) { mode ->
                            val selected = filterMode == mode
                            val tint = if (mode == StockFilterMode.LOW_STOCK) AuroraRose else AuroraPurple
                            Surface(
                                onClick = { filterMode = mode },
                                color = if (selected) tint else palette.card,
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.dp, if (selected) tint else palette.border)
                            ) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (selected) NeoOnAccent else palette.textPrimary,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                        items(categories) { cat ->
                            val selected = selectedCategory == cat
                            Surface(
                                onClick = { selectedCategory = cat },
                                color = if (selected) AuroraBlue else palette.cardMuted,
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.dp, if (selected) AuroraBlue else palette.border)
                            ) {
                                Text(
                                    text = cat,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) NeoOnAccent else palette.textSecondary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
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
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (trainingMode && searchQuery.isBlank()) {
                    item {
                        TrainingTipBanner(
                            visible = true,
                            text = "Stock Manager tracks multi-level packs (Pc/Pkt/Ctn/Case), auto health bars, and instant +1/-1 stock updates."
                        )
                    }
                }

                // 1. COLLAPSIBLE AURORA STOCK VALUATION HERO (collapses while searching so items stay visible)
                if (searchQuery.isBlank()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = Color.Transparent,
                            shadowElevation = if (palette.isDark) 4.dp else 12.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.linearGradient(listOf(palette.heroStart, palette.heroMid, palette.heroEnd))
                                    )
                                    .padding(18.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Column {
                                            Text("INVENTORY CAPITAL", style = CredOverlineStyle, color = AuroraCyan)
                                            Text(
                                                text = formatInr(totalValuation),
                                                style = CredMonoLargeStyle.copy(fontSize = 26.sp),
                                                fontWeight = FontWeight.Black,
                                                color = Color.White
                                            )
                                        }
                                        Surface(
                                            color = (if (lowCount > 0) AuroraAmber else AuroraEmerald).copy(alpha = 0.22f),
                                            shape = RoundedCornerShape(999.dp)
                                        ) {
                                            Text(
                                                text = "$healthyPct% HEALTHY",
                                                style = CredOverlineStyle.copy(fontSize = 9.sp),
                                                color = if (lowCount > 0) AuroraAmber else AuroraEmerald,
                                                fontWeight = FontWeight.ExtraBold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                            )
                                        }
                                    }

                                    // Health Progress Bar
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(Color.White.copy(alpha = 0.18f))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth((healthyPct / 100f).coerceIn(0.06f, 1f))
                                                .fillMaxHeight()
                                                .clip(RoundedCornerShape(999.dp))
                                                .background(Brush.horizontalGradient(listOf(AuroraEmerald, AuroraCyan)))
                                        )
                                    }

                                    // Micro KPI Pills
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        StockHeroPill("${allProducts.size} SKUs", AuroraPurple, Modifier.weight(1f))
                                        StockHeroPill("$totalPieces Units", AuroraBlue, Modifier.weight(1f))
                                        StockHeroPill("$lowCount Low", if (lowCount > 0) AuroraRose else AuroraEmerald, Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. PRODUCT LIST / 2-COLUMN GRID
                if (filteredProducts.isEmpty()) {
                    item {
                        EmptyStateVectorCard(
                            rawJsonRes = R.raw.anim_empty_vault,
                            vectorRes = R.drawable.ic_empty_stock,
                            title = if (searchQuery.isBlank()) "No products in stock yet" else "No matching products",
                            subtitle = if (searchQuery.isBlank()) {
                                "Tap + to add your first multi-unit product."
                            } else {
                                "No item matches \"$searchQuery\" in $selectedCategory."
                            }
                        )
                    }
                } else if (isGridLayout) {
                    items(filteredProducts.chunked(2)) { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { prod ->
                                StockGridTile(
                                    product = prod,
                                    isBoss = isBoss,
                                    improvizedMode = improvizedMode,
                                    onClick = { onOpenProductDetail(prod) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                } else {
                    items(filteredProducts, key = { it.id }) { prod ->
                        StockListCard(
                            product = prod,
                            isBoss = isBoss,
                            improvizedMode = improvizedMode,
                            onOpenDetail = { onOpenProductDetail(prod) },
                            onEdit = { onOpenEditProduct(prod) },
                            onDelete = { productToDelete = prod },
                            onAdjust = { delta -> onAdjustStock(prod, delta) }
                        )
                    }
                }
            }
        }

        // Bottom Action Row: Bulk Add Pill + Glowing Aurora Single Add FAB
        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 22.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onOpenBulkAdd,
                color = AuroraBlue,
                shape = RoundedCornerShape(999.dp),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("stock_bulk_add_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.Inventory2, contentDescription = "Bulk Add Stock", tint = Color.White, modifier = Modifier.size(18.dp))
                    Text(
                        text = "+ Bulk Add",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }
            FloatingActionButton(
                onClick = onOpenAddProduct,
                containerColor = AuroraPurple,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.testTag("stock_add_product_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Product")
            }
        }
    }
}

@Composable
private fun StockHeroPill(text: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        color = Color.White.copy(alpha = 0.12f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
        modifier = modifier
    ) {
        Box(modifier = Modifier.padding(vertical = 7.dp), contentAlignment = Alignment.Center) {
            Text(text, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, color = Color.White)
        }
    }
}

@Composable
private fun StockListCard(
    product: Product,
    isBoss: Boolean,
    improvizedMode: Boolean = false,
    onOpenDetail: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onAdjust: (Long) -> Unit
) {
    val palette = LocalIbmsPalette.current
    val kgPriceMode = improvizedMode && product.isWeightProduct() && product.normalizedLevels >= 3
    val stepDelta = if (kgPriceMode) 1000L else 1L
    val marginPct = if (product.sp1 > 0.0 && product.cp1 > 0.0) {
        (((product.sp1 - product.cp1) / product.sp1) * 100.0).toInt()
    } else 0
    val threshold = product.lowStockThresholdPieces.coerceAtLeast(10L)
    val healthRatio = (product.stockTotalPieces.toFloat() / (threshold * 3f)).coerceIn(0.05f, 1f)
    val statusColor = when {
        product.stockTotalPieces <= 0L -> AuroraRose
        product.isLowStock -> AuroraAmber
        else -> AuroraEmerald
    }

    CredElevatedCard(
        onClick = onOpenDetail,
        borderColor = if (product.isLowStock) AuroraAmber.copy(alpha = 0.45f) else palette.border,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Neon #Code Pill
                Surface(
                    color = AuroraPurple.copy(alpha = if (palette.isDark) 0.24f else 0.12f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AuroraPurple.copy(alpha = 0.3f))
                ) {
                    Text(
                        text = if (product.itemCode > 0) "#${product.itemCode}" else product.name.take(2).uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Black,
                        color = palette.accentPurple,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = product.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isBoss && marginPct > 0) {
                            Surface(
                                color = AuroraEmerald.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    "+$marginPct%",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = palette.accentEmerald,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = "${product.category.ifBlank { "General" }} • ${product.formattedStockSummary(improvizedMode)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (product.isLowStock) palette.accentAmber else palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (product.isWeightProduct() || product.hasExtraPackPieces()) {
                        Text(
                            text = product.packHierarchyBadge(),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            fontWeight = FontWeight.Bold,
                            color = if (product.isWeightProduct()) palette.accentEmerald else palette.accentPurple,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    val displayPrice = if (kgPriceMode) product.effectiveSpForLevel(UnitLevel.LEVEL_3) else product.sp1
                    val displayUnitSuffix = if (kgPriceMode) "/Kg" else "/${product.unit1Name}"
                    Text(
                        text = formatCompactInr(displayPrice),
                        style = CredMonoMediumStyle,
                        fontWeight = FontWeight.Black,
                        color = palette.accentEmerald
                    )
                    Text(
                        text = displayUnitSuffix,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary
                    )
                }
            }

            // Color-coded Stock Health Progress Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(palette.cardMuted)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(healthRatio)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(999.dp))
                        .background(statusColor)
                )
            }

            // Quick -1 / +1 Stepper & Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(
                        onClick = { onAdjust(-stepDelta) },
                        enabled = product.stockTotalPieces > 0L,
                        contentPadding = PaddingValues(0.dp),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease stock", modifier = Modifier.size(15.dp))
                    }
                    Text(
                        text = if (kgPriceMode) product.formattedNaturalWeight() else "${product.stockTotalPieces} ${product.unit1Name}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = statusColor
                    )
                    OutlinedButton(
                        onClick = { onAdjust(stepDelta) },
                        contentPadding = PaddingValues(0.dp),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Increase stock", modifier = Modifier.size(15.dp))
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onEdit, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = palette.accentBlue, modifier = Modifier.size(18.dp))
                    }
                    if (isBoss) {
                        IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = LossCrimson, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StockGridTile(
    product: Product,
    isBoss: Boolean,
    improvizedMode: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    val statusColor = if (product.isLowStock) AuroraAmber else AuroraEmerald
    val kgPriceMode = improvizedMode && product.isWeightProduct() && product.normalizedLevels >= 3
    CredElevatedCard(
        onClick = onClick,
        borderColor = if (product.isLowStock) AuroraAmber.copy(alpha = 0.45f) else palette.border,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = AuroraPurple.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(7.dp)
                ) {
                    Text(
                        "#${product.itemCode}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Black,
                        color = palette.accentPurple,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(statusColor)
                )
            }
            Text(
                product.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                product.formattedStockSummary(improvizedMode),
                style = MaterialTheme.typography.labelSmall,
                color = statusColor,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val sellLabel = if (kgPriceMode) "${formatCompactInr(product.effectiveSpForLevel(UnitLevel.LEVEL_3))}/Kg" else formatCompactInr(product.sp1)
            val cpLabel = if (kgPriceMode) "${formatCompactInr(product.effectiveCpForLevel(UnitLevel.LEVEL_3))}/Kg" else formatCompactInr(product.cp1)
            Text(
                "Sell $sellLabel${if (isBoss) " • CP $cpLabel" else ""}",
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
