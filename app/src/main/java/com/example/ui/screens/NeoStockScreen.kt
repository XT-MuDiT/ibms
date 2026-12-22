package com.example.ui.screens

import com.example.ui.util.tx
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import kotlin.math.roundToInt
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.Product
import com.example.data.model.UnitLevel
import com.example.ui.components.BarcodeScannerScreen
import com.example.ui.components.CredConfirmDialog
import com.example.ui.components.ListSkeletonView
import com.example.ui.components.TrainingTipBanner
import com.example.ui.localization.Strings
import com.example.ui.neo.NeoAvatar
import com.example.ui.neo.NeoCard
import com.example.ui.neo.NeoChip
import com.example.ui.neo.NeoEmptyState
import com.example.ui.neo.NeoHeroCard
import com.example.ui.neo.NeoOverline
import com.example.ui.neo.NeoPill
import com.example.ui.neo.NeoRing
import com.example.ui.neo.NeoSearchField
import com.example.ui.neo.NeoSegmentBar
import com.example.ui.neo.neoPressable
import com.example.ui.neo.neoRise
import com.example.ui.nova.rememberCountUp
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.LossCrimson
import com.example.ui.theme.NeoAmountHuge
import com.example.ui.theme.NeoCoral
import com.example.ui.theme.NeoMint
import com.example.ui.theme.NeoOnSun
import com.example.ui.theme.NeoSky
import com.example.ui.theme.NeoSun
import com.example.ui.theme.NeoSunInk
import com.example.ui.theme.NeoViolet
import com.example.ui.theme.isIbmsDarkTheme
import com.example.ui.theme.neoInk
import com.example.ui.util.formatCompactInr
import com.example.ui.util.formatInr
import com.example.ui.viewmodel.UiState

private enum class NeoStockSort(val label: String) {
    HIGH_TO_LOW(tx("Zyada keemat", "Highest value")),
    LOW_TO_HIGH(tx("Kam keemat", "Lowest value")),
    LOW_STOCK(tx("Kam stock", "Low stock")),
    NAME("A-Z")
}

/**
 * Stock in the Neo look. Same inputs and outputs as [StockScreen]; adds a category-value split,
 * a low-stock alert you can tap, and a "share restock list" button that sends the low items to WhatsApp or anywhere.
 */
@Composable
fun NeoStockScreen(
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
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var sort by remember { mutableStateOf(NeoStockSort.HIGH_TO_LOW) }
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
    val filtered = remember(allProducts, searchQuery, sort, selectedCategory) {
        allProducts
            .filter { prod ->
                val q = searchQuery.trim()
                val matchesQuery = q.isBlank() ||
                    prod.name.contains(q, ignoreCase = true) ||
                    prod.category.contains(q, ignoreCase = true) ||
                    prod.barcode.equals(q, ignoreCase = true) ||
                    prod.itemCode.toString().contains(q)
                val matchesCat = selectedCategory == "ALL" || prod.category.ifBlank { "General" } == selectedCategory
                val matchesLow = sort != NeoStockSort.LOW_STOCK || prod.isLowStock
                matchesQuery && matchesCat && matchesLow
            }
            .let { list ->
                when (sort) {
                    NeoStockSort.HIGH_TO_LOW -> list.sortedByDescending { it.stockValuation() }
                    NeoStockSort.LOW_TO_HIGH -> list.sortedBy { it.stockValuation() }
                    NeoStockSort.LOW_STOCK -> list.sortedBy { it.stockTotalPieces }
                    NeoStockSort.NAME -> list.sortedBy { it.name.lowercase() }
                }
            }
    }

    val totalValuation = allProducts.sumOf { it.totalStockCostValue() }
    val totalPieces = allProducts.sumOf { it.stockTotalPieces }
    val lowItems = allProducts.filter { it.isLowStock }
    val lowCount = lowItems.size
    val healthyFraction = if (allProducts.isNotEmpty()) (allProducts.size - lowCount).toFloat() / allProducts.size else 1f
    val healthyPct = (healthyFraction * 100f).toInt()
    val shownTotal = rememberCountUp(totalValuation)
    val sunText = if (isIbmsDarkTheme) NeoSun else NeoSunInk

    Box(modifier = Modifier.fillMaxSize().testTag("stock_screen")) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Pinned search + filters: never scrolls away when the keyboard opens.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.canvas.copy(alpha = 0.94f))
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NeoSearchField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = tx("Naam, #code, category...", "Name, #code, category..."),
                        modifier = Modifier.weight(1f).testTag("stock_search_input")
                    )
                    KeyTile(
                        icon = Icons.Default.QrCodeScanner,
                        description = "Scan barcode",
                        tint = NeoSky,
                        onClick = { showScanner = true }
                    )
                    KeyTile(
                        icon = if (isGridLayout) Icons.Default.ViewAgenda else Icons.Default.GridView,
                        description = "Toggle layout",
                        tint = NeoViolet,
                        onClick = { isGridLayout = !isGridLayout },
                        modifier = Modifier.testTag("stock_layout_toggle")
                    )
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(NeoStockSort.entries) { mode ->
                        NeoChip(
                            label = mode.label,
                            selected = sort == mode,
                            onClick = { sort = mode },
                            accent = if (mode == NeoStockSort.LOW_STOCK) NeoCoral else NeoSun
                        )
                    }
                    items(categories) { cat ->
                        NeoChip(
                            label = if (cat == "ALL") tx("Sab category", "All categories") else cat,
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            accent = NeoSky
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 200.dp),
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

                if (searchQuery.isBlank()) {
                    item {
                        NeoHeroCard(modifier = Modifier.fillMaxWidth().neoRise(0)) {
                            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        NeoOverline(tx("Stock ki keemat", "Stock value"), color = NeoSun)
                                        Text(
                                            text = formatInr(shownTotal),
                                            style = NeoAmountHuge,
                                            color = Color(0xFFF1F2E8),
                                            maxLines = 1
                                        )
                                        Text(
                                            "${allProducts.size} items  \u2022  $totalPieces units",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFFB9B6AD)
                                        )
                                    }
                                    NeoRing(
                                        progress = healthyFraction,
                                        color = if (lowCount > 0) NeoSun else NeoMint,
                                        size = 76.dp,
                                        thickness = 8.dp
                                    ) {
                                        Text(
                                            "$healthyPct%",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFFF1F2E8)
                                        )
                                    }
                                }
                                val share = allProducts
                                    .groupBy { it.category.ifBlank { "General" } }
                                    .mapValues { e -> e.value.sumOf { it.totalStockCostValue() } }
                                    .entries.sortedByDescending { it.value }
                                if (share.isNotEmpty() && totalValuation > 0.0) {
                                    val tints = listOf(NeoSun, NeoMint, NeoViolet, NeoSky)
                                    val top = share.take(4)
                                    val rest = share.drop(4).sumOf { it.value }
                                    val parts = top.mapIndexed { i, e -> e.value.toFloat() to tints[i] } +
                                        (if (rest > 0.0) listOf(rest.toFloat() to Color(0xFF6B6B75)) else emptyList())
                                    NeoSegmentBar(parts = parts)
                                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                        top.take(3).forEachIndexed { i, e ->
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Box(Modifier.size(8.dp).clip(CircleShape).background(tints[i]))
                                                Text(
                                                    e.key,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color(0xFFB9B6AD),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (lowCount > 0) {
                        item {
                            NeoCard(
                                modifier = Modifier.fillMaxWidth().neoRise(1),
                                glow = NeoCoral,
                                onClick = { sort = NeoStockSort.LOW_STOCK }
                            ) {
                                Row(
                                    Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    com.example.ui.neo.NeoIconTile(R.drawable.ic_nova_bell, NeoCoral, size = 44.dp)
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            tx("$lowCount item ka stock kam hai", "$lowCount items low on stock"),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = palette.textPrimary
                                        )
                                        Text(
                                            lowItems.take(2).joinToString(", ") { it.name }.let { if (lowCount > 2) "$it +${lowCount - 2}" else it },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        "Restock list",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isIbmsDarkTheme) NeoOnSun else Color.White,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(if (isIbmsDarkTheme) Brush.verticalGradient(listOf(Color(0xFFFFD66B), NeoSun)) else Brush.verticalGradient(listOf(NeoSunInk, NeoSunInk)))
                                            .neoPressable(scaleTo = 0.94f) { shareRestockList(context, lowItems) }
                                            .padding(horizontal = 14.dp, vertical = 9.dp)
                                            .testTag("stock_share_restock")
                                    )
                                }
                            }
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    item {
                        NeoEmptyState(
                            title = if (searchQuery.isBlank()) tx("Abhi koi product nahi", "No products yet") else tx("Kuch nahi mila", "Nothing found"),
                            subtitle = if (searchQuery.isBlank()) tx("+ dabake apna pehla product jodo.", "Tap + to add your first product.") else tx("\"$searchQuery\" $selectedCategory me nahi hai.", "\"$searchQuery\" is not in $selectedCategory."),
                            icon = R.drawable.ic_nova_box,
                            actionLabel = if (searchQuery.isBlank()) tx("Product jodo", "Add product") else null,
                            onAction = if (searchQuery.isBlank()) onOpenAddProduct else null
                        )
                    }
                } else if (isGridLayout) {
                    items(filtered.chunked(2)) { pair ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            pair.forEach { prod ->
                                NeoStockTile(prod, isBoss, improvizedMode, { onOpenProductDetail(prod) }, Modifier.weight(1f))
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                } else {
                    items(filtered, key = { it.id }) { prod ->
                        NeoStockRow(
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

        // Bulk add pill + raised sun "add" key.
        Row(
            modifier = Modifier.align(Alignment.BottomEnd).navigationBarsPadding().padding(end = 18.dp, bottom = 108.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .height(52.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Brush.verticalGradient(listOf(palette.cardMuted, palette.card)))
                    .border(1.dp, palette.border, RoundedCornerShape(50))
                    .neoPressable(scaleTo = 0.95f, onClick = onOpenBulkAdd)
                    .padding(horizontal = 18.dp)
                    .testTag("stock_bulk_add_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(painterResource(R.drawable.ic_nova_list), null, tint = sunText, modifier = Modifier.size(18.dp))
                Text("Bulk add", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary, fontWeight = FontWeight.ExtraBold)
            }
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(Color(0xFFFFD66B), NeoSun)))
                    .border(1.dp, Color.White.copy(alpha = 0.4f), CircleShape)
                    .neoPressable(scaleTo = 0.9f, onClick = onOpenAddProduct)
                    .testTag("stock_add_product_fab")
                    .semantics { contentDescription = "Add Product" },
                contentAlignment = Alignment.Center
            ) {
                Icon(painterResource(R.drawable.ic_nova_plus), null, tint = NeoOnSun, modifier = Modifier.size(26.dp))
            }
        }
    }
}

@Composable
private fun KeyTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .size(52.dp)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(palette.card, palette.cardMuted)))
            .border(1.dp, palette.border, shape)
            .neoPressable(scaleTo = 0.92f, onClick = onClick)
            .semantics { this.contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun StepKey(label: String, enabled: Boolean, description: String, onClick: () -> Unit) {
    val palette = LocalIbmsPalette.current
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(palette.cardMuted)
            .border(1.dp, palette.border, CircleShape)
            .neoPressable(enabled = enabled, scaleTo = 0.88f, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = if (enabled) palette.textPrimary else palette.textSecondary.copy(alpha = 0.4f)
        )
    }
}

private fun statusColor(product: Product): Color = when {
    product.stockTotalPieces <= 0L -> NeoCoral
    product.isLowStock -> NeoSun
    else -> NeoMint
}

private fun healthOf(product: Product): Float {
    val threshold = product.lowStockThresholdPieces.coerceAtLeast(10L)
    return (product.stockTotalPieces.toFloat() / (threshold * 3f)).coerceIn(0.05f, 1f)
}

@Composable
private fun NeoStockRow(
    product: Product,
    isBoss: Boolean,
    improvizedMode: Boolean,
    onOpenDetail: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onAdjust: (Long) -> Unit
) {
    val palette = LocalIbmsPalette.current
    val kgPriceMode = improvizedMode && product.isWeightProduct() && product.normalizedLevels >= 3
    val stepDelta = if (kgPriceMode) 1000L else 1L
    val top = product.highestLevel()
    val topSp = product.effectiveSpForLevel(top)
    val marginPct = marginOnCost(product.cp1, product.sp1)?.roundToInt() ?: 0
    val status = statusColor(product)
    val tint = categoryTint(product.category.ifBlank { "General" })
    var menuOpen by remember { mutableStateOf(false) }
    val health by androidx.compose.animation.core.animateFloatAsState(healthOf(product), label = "stock_health")

    NeoCard(
        modifier = Modifier.fillMaxWidth().testTag("stock_row_${product.id}"),
        glow = if (product.isLowStock) status else Color.Unspecified,
        onClick = onOpenDetail
    ) {
        Column(Modifier.padding(start = 14.dp, end = 8.dp, top = 12.dp, bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box {
                    Box(
                        Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.linearGradient(listOf(tint, tint.copy(alpha = 0.6f)))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            product.name.trim().split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }.ifBlank { "?" },
                            color = NeoOnSun,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp
                        )
                    }
                    Box(
                        Modifier
                            .align(Alignment.BottomEnd)
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(palette.card)
                            .padding(2.5.dp)
                            .clip(CircleShape)
                            .background(status)
                    )
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        product.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        buildString {
                            if (product.itemCode > 0) append("#${product.itemCode} \u2022 ")
                            append(product.category.ifBlank { "General" })
                            if (product.normalizedLevels > 1) append(" \u2022 ${product.packHierarchyBadge()}")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    val price = if (kgPriceMode) product.effectiveSpForLevel(UnitLevel.LEVEL_3) else product.sp1
                    Text(
                        formatCompactInr(price),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isIbmsDarkTheme) NeoMint else Color(0xFF2E6B42)
                    )
                    Text(
                        if (kgPriceMode) "/Kg" else "/${product.unit1Name}" + if (product.normalizedLevels > 1 && topSp > 0) " \u2022 ${formatCompactInr(topSp)}/${product.unitName(top)}" else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary,
                        maxLines = 1
                    )
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            if (kgPriceMode) product.formattedNaturalWeight() else product.formattedStockSummary(improvizedMode).ifBlank { "0 ${product.unit1Name}" },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = neoInk(status),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        when {
                            product.stockTotalPieces <= 0L -> NeoPill(tx("Khatam", "Out"), NeoCoral)
                            product.isLowStock -> NeoPill(tx("Kam", "Low"), NeoSun)
                        }
                        if (isBoss && marginPct > 0) NeoPill("+$marginPct%", NeoMint)
                    }
                    Box(Modifier.fillMaxWidth().height(5.dp).clip(CircleShape).background(palette.cardMuted)) {
                        Box(Modifier.fillMaxWidth(health).height(5.dp).clip(CircleShape).background(Brush.horizontalGradient(listOf(status.copy(alpha = 0.7f), status))))
                    }
                }
                StepKey("\u2212", product.stockTotalPieces > 0L, "Decrease stock") { onAdjust(-stepDelta) }
                StepKey("+", true, "Increase stock") { onAdjust(stepDelta) }
                Box {
                    Box(
                        Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .neoPressable(scaleTo = 0.9f) { menuOpen = true }
                            .testTag("stock_row_menu_${product.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.MoreVert, contentDescription = tx("Aur", "More"), tint = palette.textSecondary)
                    }
                    androidx.compose.material3.DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        androidx.compose.material3.DropdownMenuItem(
                            text = { Text(tx("Badlo (edit)", "Edit")) },
                            leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                            onClick = { menuOpen = false; onEdit() }
                        )
                        if (isBoss) {
                            androidx.compose.material3.DropdownMenuItem(
                                text = { Text(tx("Hatao", "Remove"), color = neoInk(NeoCoral)) },
                                leadingIcon = { Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = neoInk(NeoCoral)) },
                                onClick = { menuOpen = false; onDelete() }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NeoStockTile(
    product: Product,
    isBoss: Boolean,
    improvizedMode: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    val status = statusColor(product)
    val kgPriceMode = improvizedMode && product.isWeightProduct() && product.normalizedLevels >= 3
    NeoCard(modifier = modifier, glow = if (product.isLowStock) status else Color.Unspecified, onClick = onClick) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                NeoAvatar(product.name, size = 34.dp)
                NeoRing(progress = healthOf(product), color = status, size = 28.dp, thickness = 3.dp)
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
                style = MaterialTheme.typography.labelMedium,
                color = neoInk(status),
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val sell = if (kgPriceMode) "${formatCompactInr(product.effectiveSpForLevel(UnitLevel.LEVEL_3))}/Kg" else formatCompactInr(product.sp1)
            val cp = if (kgPriceMode) "${formatCompactInr(product.effectiveCpForLevel(UnitLevel.LEVEL_3))}/Kg" else formatCompactInr(product.cp1)
            Text(
                "Sell $sell${if (isBoss) " \u2022 CP $cp" else ""}",
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** Sends the low-stock items as plain text to any app the owner picks (WhatsApp, SMS, notes). */
private fun shareRestockList(context: android.content.Context, items: List<Product>) {
    if (items.isEmpty()) return
    val body = buildString {
        append("*Restock list*\n")
        items.sortedBy { it.stockTotalPieces }.forEachIndexed { i, p ->
            append("${i + 1}. ${p.name} \u2014 bacha: ${p.formattedStockSummary(false)}\n")
        }
    }
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, body)
    }
    runCatching {
        context.startActivity(Intent.createChooser(send, tx("Restock list bhejo", "Send restock list")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
