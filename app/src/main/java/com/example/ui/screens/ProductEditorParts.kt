package com.example.ui.screens

import com.example.ui.util.tx
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Product
import com.example.data.model.UnitLevel
import com.example.ui.neo.neoPressable
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.NeoCoral
import com.example.ui.theme.NeoMint
import com.example.ui.theme.NeoOnSun
import com.example.ui.theme.NeoSky
import com.example.ui.theme.NeoSun
import com.example.ui.theme.NeoViolet
import com.example.ui.theme.NovaDisplayFamily
import com.example.ui.theme.neoInk
import com.example.ui.util.formatInr
import kotlin.math.abs
import kotlin.math.roundToInt

private val TagTints = listOf(NeoSun, NeoMint, NeoViolet, NeoSky, NeoCoral)

internal fun categoryTint(category: String): Color =
    TagTints[(category.trim().lowercase().hashCode() and 0x7fffffff) % TagTints.size]

private fun initialsOf(name: String): String =
    name.trim().split(" ", "-", "_").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }.ifBlank { "?" }

/** Margin on cost, the way shopkeepers say it: "10% upar". */
internal fun marginOnCost(cp: Double, sp: Double): Double? =
    if (cp > 0.0 && sp > 0.0) (sp - cp) / cp * 100.0 else null

/**
 * The product as a shelf tag that fills in while the form is typed: name, code, category,
 * packing ladder, selling rate with margin, and opening stock.
 */
@Composable
fun ProductLiveTag(product: Product, isEditing: Boolean, lockZeroStock: Boolean, modifier: Modifier = Modifier) {
    val palette = LocalIbmsPalette.current
    val tint = categoryTint(product.category.ifBlank { "General" })
    val top = product.highestLevel()
    val sp = product.effectiveSpForLevel(top)
    val cp = product.effectiveCpForLevel(top)
    val margin = marginOnCost(cp, sp)
    val named = product.name.isNotBlank()
    Box(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(palette.card)
            .background(Brush.linearGradient(listOf(tint.copy(alpha = if (palette.isDark) 0.22f else 0.16f), Color.Transparent)))
            .border(1.dp, tint.copy(alpha = 0.45f), RoundedCornerShape(24.dp))
            .animateContentSize()
            .testTag("product_live_tag")
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.linearGradient(listOf(tint, tint.copy(alpha = 0.65f)))),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (named) initialsOf(product.name) else "+",
                        color = NeoOnSun,
                        fontFamily = NovaDisplayFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp
                    )
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        if (named) product.name else if (isEditing) "Product" else tx("Naya product", "New product"),
                        color = if (named) palette.textPrimary else palette.textSecondary,
                        fontFamily = NovaDisplayFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (product.itemCode > 0) TagChip("#${product.itemCode}", NeoSun)
                        TagChip(product.category.ifBlank { "General" }, tint)
                        if (product.barcode.isNotBlank()) TagChip("Barcode ✓", NeoSky)
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        if (sp > 0.0) formatInr(sp) else "₹ —",
                        color = if (sp > 0.0) neoInk(NeoMint) else palette.textSecondary,
                        fontFamily = NovaDisplayFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        maxLines = 1
                    )
                    Text("/${product.unitName(top)}", color = palette.textSecondary, fontSize = 11.sp)
                    if (margin != null) {
                        val good = margin >= 0.0
                        Text(
                            (if (good) "+" else "") + "${margin.roundToInt()}%",
                            color = neoInk(if (good) NeoMint else NeoCoral),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .clip(RoundedCornerShape(50))
                                .background((if (good) NeoMint else NeoCoral).copy(alpha = 0.15f))
                                .padding(horizontal = 7.dp, vertical = 1.dp)
                        )
                    }
                }
            }
            // Packing ladder: Case → Ctn → Pkt → Pc with the count inside each
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val levels = product.activeLevels().sortedByDescending { it.levelNumber }
                levels.forEachIndexed { i, lvl ->
                    val pcs = product.piecesInLevel(lvl)
                    LadderStep(
                        label = product.unitName(lvl),
                        count = if (lvl == UnitLevel.LEVEL_1) "1" else "$pcs ${product.unitName(UnitLevel.LEVEL_1)}",
                        tint = TagTints[(lvl.levelNumber + 1) % TagTints.size]
                    )
                    if (i < levels.lastIndex) Text("›", color = palette.textSecondary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(4.dp))
                Text(
                    when {
                        lockZeroStock -> tx("Stock: kharid bill se", "Stock: from purchase bill")
                        product.stockTotalPieces > 0 -> "Stock: ${product.formattedStockSummary(false)}"
                        else -> "Stock: 0"
                    },
                    color = palette.textSecondary,
                    fontSize = 12.sp,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun TagChip(text: String, tint: Color) {
    Text(
        text,
        color = neoInk(tint),
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(tint.copy(alpha = 0.15f))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    )
}

@Composable
private fun LadderStep(label: String, count: String, tint: Color) {
    val palette = LocalIbmsPalette.current
    Row(
        Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(palette.cardMuted)
            .border(1.dp, tint.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(tint))
        Text(label, color = palette.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Text(count, color = palette.textSecondary, fontSize = 11.sp)
    }
}

/** Three steps as a progress track with icons; finished steps get a tick. */
@Composable
fun ProductStepTrack(current: Int, onSelect: (Int) -> Unit, canOpen: (Int) -> Boolean, modifier: Modifier = Modifier) {
    val palette = LocalIbmsPalette.current
    val steps: List<Pair<String, ImageVector>> = listOf(
        tx("Pehchaan", "Identity") to Icons.Default.Label,
        "Packing" to Icons.Default.Inventory2,
        "Rate-Stock" to Icons.Default.Sell
    )
    val fill by animateFloatAsState(current / (steps.size - 1f), tween(380), label = "step_fill")
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(palette.cardMuted)) {
            Box(
                Modifier
                    .fillMaxWidth(fill.coerceIn(0.02f, 1f))
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(Brush.horizontalGradient(listOf(NeoSun, NeoMint)))
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            steps.forEachIndexed { i, (label, icon) ->
                val done = i < current
                val now = i == current
                val bg by animateColorAsState(
                    when {
                        now -> NeoSun
                        done -> NeoMint.copy(alpha = 0.16f)
                        else -> palette.cardMuted
                    },
                    label = "step_bg"
                )
                Row(
                    Modifier
                        .weight(1f)
                        .height(42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(bg)
                        .border(1.dp, if (now) Color.Transparent else palette.border, RoundedCornerShape(14.dp))
                        .neoPressable(enabled = canOpen(i), scaleTo = 0.95f) { onSelect(i) }
                        .padding(horizontal = 8.dp)
                        .testTag("product_wizard_step_$i"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        if (done) Icons.Default.Check else icon,
                        contentDescription = null,
                        tint = when {
                            now -> NeoOnSun
                            done -> neoInk(NeoMint)
                            else -> palette.textSecondary
                        },
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        label,
                        color = when {
                            now -> NeoOnSun
                            done -> neoInk(NeoMint)
                            else -> palette.textSecondary
                        },
                        fontSize = 12.sp,
                        fontWeight = if (now) FontWeight.ExtraBold else FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/** Picks a selling rate from the cost: tap 10% and SP becomes cost + 10%, rounded sensibly. */
@Composable
fun MarginQuickPick(cp: Double, sp: Double, unitLabel: String, onPick: (Double) -> Unit, modifier: Modifier = Modifier, onDark: Boolean = false) {
    val palette = LocalIbmsPalette.current
    val current = marginOnCost(cp, sp)
    val textMain = if (onDark) Color.White else palette.textPrimary
    val textSub = if (onDark) Color(0xFFB9B6AD) else palette.textSecondary
    val chipBg = if (onDark) Color(0x1FFFFFFF) else palette.cardMuted
    val chipBorder = if (onDark) Color(0x33FFFFFF) else palette.border
    val good = if (onDark) NeoMint else neoInk(NeoMint)
    val bad = if (onDark) NeoCoral else neoInk(NeoCoral)
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(tx("Munafa jodo (SP apne aap)", "Add margin (SP auto)"), color = textSub, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            if (current != null) {
                val profit = sp - cp
                Text(
                    if (profit >= 0) tx("Har $unitLabel pe ${formatInr(profit)} (${current.roundToInt()}%)", "${formatInr(profit)} per $unitLabel (${current.roundToInt()}%)") else tx("Cost se ${formatInr(-profit)} kam! Ghata", "${formatInr(-profit)} below cost! Loss"),
                    color = if (profit >= 0) good else bad,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(3.0, 5.0, 8.0, 10.0, 12.0, 15.0, 20.0, 25.0).forEach { m ->
                val selected = current != null && abs(current - m) < 0.6
                Text(
                    "+${m.toInt()}%",
                    color = if (selected) NeoOnSun else textMain,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) NeoMint else chipBg)
                        .border(1.dp, if (selected) NeoMint else chipBorder, RoundedCornerShape(50))
                        .neoPressable(scaleTo = 0.92f) { onPick(roundRate(cp * (1 + m / 100.0))) }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                        .testTag("margin_pick_${m.toInt()}")
                )
            }
        }
    }
}

/** ₹4.37 → 4.5, ₹96.3 → 96.5, ₹1,234.4 → 1,235: shop prices, not paise. */
internal fun roundRate(v: Double): Double = when {
    v <= 0.0 -> 0.0
    // the tiny nudge stops 6560 × 1.1 = 7216.000000001 from rounding up to 7217
    v < 200.0 -> Math.ceil(v * 2.0 - 1e-6) / 2.0
    else -> Math.ceil(v - 1e-6)
}

/** The "check once before saving" card: tag, every pack level's cost/sell/margin, and stock. */
@Composable
fun ProductReviewContent(
    product: Product,
    isEditing: Boolean,
    lockZeroStock: Boolean,
    confirmLabel: String,
    dismissLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(palette.card)
            .border(1.dp, palette.border, RoundedCornerShape(28.dp))
            .padding(18.dp)
            .testTag("premium_stock_save_dialog"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            if (isEditing) tx("Badlav ek baar dekh lo", "Check the changes once") else tx("Save karne se pehle dekh lo", "Check before saving"),
            color = palette.textPrimary,
            fontFamily = NovaDisplayFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 20.sp
        )
        ProductLiveTag(product = product, isEditing = isEditing, lockZeroStock = lockZeroStock)
        // rate table
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(palette.cardMuted)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row {
                Text("Unit", color = palette.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.2f))
                Text(tx("Kharid", "Purchase"), color = palette.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text(tx("Bikri", "Sale"), color = palette.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text(tx("Munafa", "Profit"), color = palette.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.8f))
            }
            product.activeLevels().sortedByDescending { it.levelNumber }.forEach { lvl ->
                val cp = product.effectiveCpForLevel(lvl)
                val sp = product.effectiveSpForLevel(lvl)
                val m = marginOnCost(cp, sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("1 ${product.unitName(lvl)}", color = palette.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.2f), maxLines = 1)
                    Text(if (cp > 0) formatInr(cp) else "—", color = palette.textPrimary, fontSize = 14.sp, modifier = Modifier.weight(1f), maxLines = 1)
                    Text(if (sp > 0) formatInr(sp) else "—", color = neoInk(NeoMint), fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), maxLines = 1)
                    Text(
                        m?.let { (if (it >= 0) "+" else "") + "${it.roundToInt()}%" } ?: "—",
                        color = when {
                            m == null -> palette.textSecondary
                            m < 0 -> neoInk(NeoCoral)
                            else -> neoInk(NeoMint)
                        },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(0.8f)
                    )
                }
            }
        }
        // stock + warnings
        val warnings = buildList {
            val top = product.highestLevel()
            val cpTop = product.effectiveCpForLevel(top)
            val spTop = product.effectiveSpForLevel(top)
            if (spTop <= 0.0) add(tx("Bikri rate nahi dala — bill me ₹0 aayega", "No sale rate — bill will show ₹0"))
            if (cpTop > 0 && spTop > 0 && spTop < cpTop) add(tx("Bikri rate kharid se kam hai (ghata)", "Sale rate is below purchase (loss)"))
            if (product.mrp1 > 0 && product.sp1 > product.mrp1 + 0.01) add(tx("Bikri rate MRP se zyada hai", "Sale rate is above MRP"))
        }
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(NeoSky.copy(alpha = 0.12f))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(if (lockZeroStock) "Stock" else tx("Shuru ka stock", "Opening stock"), color = palette.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(
                    if (lockZeroStock) tx("0 — kharid bill save hote hi judega", "0 — added when a purchase bill is saved") else product.formattedStockSummary(true).ifBlank { "0" },
                    color = palette.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            if (!lockZeroStock && product.stockValuation() > 0.0) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(tx("Maal ki keemat", "Stock value"), color = palette.textSecondary, fontSize = 12.sp)
                    Text(formatInr(product.stockValuation()), color = neoInk(NeoSky), fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                }
            }
        }
        warnings.forEach { w ->
            Text(
                "⚠ $w",
                color = neoInk(NeoCoral),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(NeoCoral.copy(alpha = 0.12f))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                dismissLabel,
                color = palette.textPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.cardMuted)
                    .border(1.dp, palette.border, RoundedCornerShape(16.dp))
                    .neoPressable(scaleTo = 0.95f, onClick = onDismiss)
                    .padding(vertical = 15.dp)
                    .testTag("review_edit_more"),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Row(
                Modifier
                    .weight(1.4f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFFFFD66B), NeoSun)))
                    .neoPressable(scaleTo = 0.95f, onClick = onConfirm)
                    .padding(vertical = 15.dp)
                    .testTag("confirm_premium_save_product"),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Check, contentDescription = null, tint = NeoOnSun, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(confirmLabel, color = NeoOnSun, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
            }
        }
    }
}
