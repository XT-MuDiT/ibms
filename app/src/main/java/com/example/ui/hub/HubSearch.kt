package com.example.ui.hub

import com.example.ui.util.tx
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BusinessTransaction
import com.example.data.model.KhataParty
import com.example.data.model.Product
import com.example.ui.neo.NeoAvatar
import com.example.ui.neo.NeoSearchField
import com.example.ui.neo.neoPressable
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.NeoCoral
import com.example.ui.theme.NeoMint
import com.example.ui.theme.NeoSky
import com.example.ui.theme.NeoSun
import com.example.ui.theme.NeoViolet
import com.example.ui.theme.NovaDisplayFamily
import com.example.ui.theme.neoInk
import com.example.ui.util.formatCompactInr
import com.example.ui.util.formatDateShort
import com.example.ui.util.formatInr

/**
 * One search box for the whole app: features and settings, parties (name or mobile), products
 * (name, item code, barcode) and bills (number or party). Empty query shows popular shortcuts.
 */
@Composable
fun HubSearchOverlay(
    visible: Boolean,
    tiles: List<HubTile>,
    parties: List<KhataParty>,
    products: List<Product>,
    transactions: List<BusinessTransaction>,
    onOpenParty: (KhataParty) -> Unit,
    onOpenProduct: (Product) -> Unit,
    onOpenBill: (BusinessTransaction) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(enabled = visible, onBack = onDismiss)
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(200)) + slideInVertically(tween(260)) { -it / 12 },
        exit = fadeOut(tween(160)) + slideOutVertically(tween(200)) { -it / 16 }
    ) {
        HubSearchContent(tiles, parties, products, transactions, onOpenParty, onOpenProduct, onOpenBill, onDismiss)
    }
}

@Composable
private fun HubSearchContent(
    tiles: List<HubTile>,
    parties: List<KhataParty>,
    products: List<Product>,
    transactions: List<BusinessTransaction>,
    onOpenParty: (KhataParty) -> Unit,
    onOpenProduct: (Product) -> Unit,
    onOpenBill: (BusinessTransaction) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalIbmsPalette.current
    var query by remember { mutableStateOf("") }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }

    val q = query.trim().lowercase()
    val qDigits = q.filter(Char::isDigit)
    val tileHits = remember(q, tiles) { if (q.isEmpty()) emptyList() else tiles.filter { it.matches(q) }.take(12) }
    val partyHits = remember(q, parties) {
        if (q.isEmpty()) emptyList() else parties.filter { p ->
            p.name.lowercase().contains(q) ||
                (qDigits.length >= 3 && p.phone.filter(Char::isDigit).contains(qDigits))
        }.take(12)
    }
    val productHits = remember(q, products) {
        if (q.isEmpty()) emptyList() else products.filter { p ->
            p.name.lowercase().contains(q) ||
                p.category.lowercase().contains(q) ||
                (qDigits.isNotEmpty() && p.itemCode.toString() == qDigits) ||
                (p.barcode.isNotBlank() && p.barcode.lowercase().contains(q))
        }.take(12)
    }
    val billHits = remember(q, transactions) {
        if (q.isEmpty()) emptyList() else transactions.filter { t ->
            t.billNumber.lowercase().contains(q) || t.partyName.lowercase().contains(q)
        }.sortedByDescending { it.effectiveBillDateMs() }.take(12)
    }
    val nothing = q.isNotEmpty() && tileHits.isEmpty() && partyHits.isEmpty() && productHits.isEmpty() && billHits.isEmpty()

    Column(
        Modifier
            .fillMaxSize()
            .background(palette.canvas)
            .statusBarsPadding()
            .imePadding()
            .testTag("hub_search")
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(palette.card)
                    .border(1.dp, palette.border, CircleShape)
                    .neoPressable(scaleTo = 0.9f, onClick = onDismiss)
                    .testTag("hub_search_back"),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tx("Wapas", "Back"), tint = palette.textPrimary, modifier = Modifier.size(20.dp))
            }
            NeoSearchField(
                value = query,
                onValueChange = { query = it },
                placeholder = tx("Product, party, bill, setting…", "Product, party, bill, setting…"),
                modifier = Modifier.weight(1f).focusRequester(focus).testTag("hub_search_input")
            )
        }

        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (q.isEmpty()) {
                item { SearchHeader(tx("Jaldi kholo", "Quick open")) }
                item { HubTileGrid(tiles.take(12)) }
                item {
                    Text(
                        tx("Tip: naam, mobile number, item code ya bill number — kuch bhi likho.", "Tip: type a name, mobile number, item code or bill number."),
                        color = palette.textSecondary,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 10.dp)
                    )
                }
            }
            if (nothing) {
                item {
                    Column(Modifier.fillMaxWidth().padding(top = 40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(tx("Kuch nahi mila", "Nothing found"), color = palette.textPrimary, fontFamily = NovaDisplayFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Text(tx("‘$query’ se milta-julta koi naam, bill ya setting nahi hai.", "No name, bill or setting matches ‘$query’."), color = palette.textSecondary, fontSize = 14.sp)
                    }
                }
            }
            if (tileHits.isNotEmpty()) {
                item { SearchHeader("Features & settings") }
                tileHits.forEach { tile ->
                    item(key = "t_${tile.key}") {
                        SearchRow(
                            icon = tile.icon,
                            tint = tile.tint,
                            title = tile.label,
                            sub = tile.hint.ifBlank { tx("Kholne ke liye tap karo", "Tap to open") },
                            trailing = tile.badge.orEmpty(),
                            trailingColor = palette.textSecondary
                        ) {
                            onDismiss()
                            tile.onClick()
                        }
                    }
                }
            }
            if (partyHits.isNotEmpty()) {
                item { SearchHeader("Customer / Supplier") }
                partyHits.forEach { party ->
                    item(key = "p_${party.id}") {
                        val isCustomer = party.partyType == "CUSTOMER"
                        val owes = party.balance
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(palette.card)
                                .border(1.dp, palette.border, RoundedCornerShape(18.dp))
                                .neoPressable(scaleTo = 0.98f) {
                                    onDismiss()
                                    onOpenParty(party)
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            NeoAvatar(party.name, size = 40.dp)
                            Column(Modifier.weight(1f)) {
                                Text(party.name, color = palette.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    (if (isCustomer) "Customer" else "Supplier") + if (party.phone.isNotBlank()) " · ${party.phone}" else "",
                                    color = palette.textSecondary,
                                    fontSize = 12.sp,
                                    maxLines = 1
                                )
                            }
                            if (kotlin.math.abs(owes) > 0.5) {
                                Text(
                                    formatCompactInr(kotlin.math.abs(owes)),
                                    color = if (owes > 0) neoInk(if (isCustomer) NeoMint else NeoCoral) else palette.textSecondary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
            if (productHits.isNotEmpty()) {
                item { SearchHeader("Products") }
                productHits.forEach { product ->
                    item(key = "pr_${product.id}") {
                        SearchRow(
                            icon = Icons.Default.Inventory2,
                            tint = if (product.isLowStock) NeoCoral else NeoSky,
                            title = product.name,
                            sub = (if (product.itemCode > 0) "#${product.itemCode} · " else "") + product.formattedStockBreakdown(),
                            trailing = if (product.isLowStock) tx("Kam", "Low") else "",
                            trailingColor = neoInk(NeoCoral)
                        ) {
                            onDismiss()
                            onOpenProduct(product)
                        }
                    }
                }
            }
            if (billHits.isNotEmpty()) {
                item { SearchHeader("Bills") }
                billHits.forEach { txn ->
                    item(key = "b_${txn.id}") {
                        SearchRow(
                            icon = Icons.AutoMirrored.Filled.ReceiptLong,
                            tint = if (txn.type == "SALE") NeoMint else NeoViolet,
                            title = "${txn.billNumber.ifBlank { txn.id.take(6) }} · ${txn.partyName.ifBlank { "Walk-in" }}",
                            sub = formatDateShort(txn.effectiveBillDateMs()) + if (txn.isPending()) tx(" · Baaki ${formatInr(txn.udharAmount)}", " · Due ${formatInr(txn.udharAmount)}") else " · Paid",
                            trailing = formatCompactInr(txn.totalAmount),
                            trailingColor = palette.textPrimary
                        ) {
                            onDismiss()
                            onOpenBill(txn)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchHeader(text: String) {
    val palette = LocalIbmsPalette.current
    Text(
        text.uppercase(),
        color = palette.textSecondary,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.4.sp,
        modifier = Modifier.padding(top = 14.dp, bottom = 2.dp)
    )
}

@Composable
private fun SearchRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    sub: String,
    trailing: String,
    trailingColor: Color,
    onClick: () -> Unit
) {
    val palette = LocalIbmsPalette.current
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(palette.card)
            .border(1.dp, palette.border, RoundedCornerShape(18.dp))
            .neoPressable(scaleTo = 0.98f, onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(tint.copy(alpha = if (palette.isDark) 0.22f else 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = neoInk(tint), modifier = Modifier.size(20.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, color = palette.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(sub, color = palette.textSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (trailing.isNotBlank()) {
            Text(trailing, color = trailingColor, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}
