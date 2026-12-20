package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import com.example.data.model.BusinessTransaction
import com.example.data.model.KhataEntry
import com.example.data.model.KhataParty
import com.example.data.model.Product
import com.example.data.model.UnitLevel
import com.example.ui.neo.NeoAvatar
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
import com.example.ui.util.KhataLedger
import com.example.ui.util.formatCompactInr
import com.example.ui.util.formatInr
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil

private const val DAY_MS = 24L * 60 * 60 * 1000

/** Parties this shop bills most, recent first: one tap instead of opening the picker. */
@Composable
fun QuickPartyChips(
    parties: List<KhataParty>,
    transactions: List<BusinessTransaction>,
    isSale: Boolean,
    onPick: (KhataParty) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    val type = if (isSale) "SALE" else "PURCHASE"
    val top = remember(parties, transactions, isSale) {
        val since = System.currentTimeMillis() - 90 * DAY_MS
        val byId = parties.associateBy { it.id }
        transactions.asSequence()
            .filter { it.type == type && it.partyId.isNotBlank() && it.effectiveBillDateMs() >= since }
            .groupBy { it.partyId }
            .mapNotNull { (id, list) -> byId[id]?.let { p -> Triple(p, list.size, list.maxOf { it.effectiveBillDateMs() }) } }
            .sortedWith(compareByDescending<Triple<KhataParty, Int, Long>> { it.second }.thenByDescending { it.third })
            .take(8)
            .map { it.first }
    }
    if (top.isEmpty()) return
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(if (isSale) "Roz ke grahak" else "Roz ke supplier", color = palette.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            top.forEach { p ->
                Row(
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .background(palette.cardMuted)
                        .border(1.dp, palette.border, RoundedCornerShape(50))
                        .neoPressable(scaleTo = 0.94f) { onPick(p) }
                        .padding(start = 4.dp, end = 12.dp, top = 4.dp, bottom = 4.dp)
                        .testTag("quick_party_${p.id}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    NeoAvatar(p.name, size = 28.dp)
                    Text(p.name, color = palette.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
            }
        }
    }
}

/**
 * What this party's khata looks like right now (same maths as the WhatsApp text) and their last
 * bill with a "same again" button.
 */
@Composable
fun PartyKhataSnapshot(
    party: KhataParty,
    transactions: List<BusinessTransaction>,
    entries: List<KhataEntry>,
    products: List<Product>,
    isSale: Boolean,
    onRepeatLastBill: ((List<Triple<Product, UnitLevel, Long>>) -> Unit)?,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    val type = if (isSale) "SALE" else "PURCHASE"
    val partyTxns = remember(transactions, party.id) { transactions.filter { it.partyId == party.id && it.type == type } }
    val partyEntries = remember(entries, party.id) { entries.filter { it.partyId == party.id } }
    val pos = remember(party, partyTxns, partyEntries) { KhataLedger.position(party, partyTxns, partyEntries) }
    val last = partyTxns.maxByOrNull { it.effectiveBillDateMs() }
    val repeatLines = remember(last, products) {
        val byId = products.associateBy { it.id }
        last?.parseLineItems().orEmpty().mapNotNull { l ->
            val p = byId[l.productId] ?: products.firstOrNull { it.name.equals(l.productName, ignoreCase = true) }
            p?.let { Triple(it, UnitLevel.fromNumber(l.unitLevel), l.quantity.coerceAtLeast(1L)) }
        }
    }
    val fmt = remember { SimpleDateFormat("dd MMM", Locale("en", "IN")) }
    val owed = pos.owedNow
    val tint = when {
        owed > 0.5 -> if (isSale) NeoCoral else NeoViolet
        owed < -0.5 -> NeoSky
        else -> NeoMint
    }
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(palette.card)
            .background(Brush.linearGradient(listOf(tint.copy(alpha = if (palette.isDark) 0.18f else 0.12f), Color.Transparent)))
            .border(1.dp, tint.copy(alpha = 0.4f), RoundedCornerShape(22.dp))
            .padding(14.dp)
            .animateContentSize()
            .testTag("party_khata_snapshot"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    when {
                        owed > 0.5 -> if (isSale) "Pichhla baaki (lena)" else "Pichhla baaki (dena)"
                        owed < -0.5 -> "Advance pada hai"
                        else -> "Khata saaf hai"
                    },
                    color = palette.textSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    if (abs(owed) > 0.5) formatInr(abs(owed)) else "₹0 ✓",
                    color = neoInk(tint),
                    fontFamily = NovaDisplayFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp
                )
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                if (pos.openItems.isNotEmpty() && owed > 0.5) {
                    val oldest = pos.openItems.first()
                    val days = ((System.currentTimeMillis() - oldest.dateMs) / DAY_MS).toInt()
                    SmallTag("${pos.openItems.size} bill baaki", tint)
                    SmallTag("Sabse purana ${days}d", if (days > 30) NeoCoral else NeoSun)
                }
                pos.lastPaymentMs?.let { SmallTag("Jama ${formatCompactInr(pos.lastPaymentAmount)} · ${fmt.format(Date(it))}", NeoMint) }
            }
        }
        if (last != null && onRepeatLastBill != null && repeatLines.isNotEmpty()) {
            val summary = last.parseLineItems().take(3).joinToString(", ") { "${it.productName.take(14)} ${it.quantity} ${it.unitName}" } +
                if (last.parseLineItems().size > 3) " +${last.parseLineItems().size - 3}" else ""
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.cardMuted)
                    .neoPressable(scaleTo = 0.97f) { onRepeatLastBill(repeatLines) }
                    .padding(10.dp)
                    .testTag("repeat_last_bill"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(Modifier.size(36.dp).clip(CircleShape).background(NeoSun), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Replay, contentDescription = null, tint = NeoOnSun, modifier = Modifier.size(20.dp))
                }
                Column(Modifier.weight(1f)) {
                    Text("Pichhla bill dohrao (${fmt.format(Date(last.effectiveBillDateMs()))})", color = palette.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text(summary, color = palette.textSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Text(formatCompactInr(last.totalAmount), color = palette.textPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
            }
        }
    }
}

@Composable
private fun SmallTag(text: String, tint: Color) {
    Text(
        text,
        color = neoInk(tint),
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(tint.copy(alpha = 0.15f))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    )
}

/** Note sizes a customer is likely to hand over for this total. */
internal fun cashSuggestions(total: Double): List<Double> {
    if (total <= 0.0) return emptyList()
    val out = linkedSetOf(total)
    val ups = if (total >= 1000.0) {
        val k = ceil(total / 1000.0 - 1e-9) * 1000.0
        listOf(ceil(total / 100.0 - 1e-9) * 100.0, ceil(total / 500.0 - 1e-9) * 500.0, k, k + 1000.0)
    } else {
        listOf(ceil(total / 10.0 - 1e-9) * 10.0, ceil(total / 50.0 - 1e-9) * 50.0, ceil(total / 100.0 - 1e-9) * 100.0, ceil(total / 500.0 - 1e-9) * 500.0)
    }
    ups.forEach { up -> if (up > total + 0.01) out += up }
    return out.toList().sorted().take(4)
}

/**
 * Under the "received" box: tap a note amount; then see the change to give back, or what goes on
 * the khata, and the party's total after this bill.
 */
@Composable
fun CashHelperRow(
    isSale: Boolean,
    netTotal: Double,
    paidText: String,
    hasParty: Boolean,
    previousOwed: Double?,
    onPick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    val paid = paidText.toDoubleOrNull() ?: 0.0
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            cashSuggestions(netTotal).forEachIndexed { i, amt ->
                val selected = abs(paid - amt) < 0.01
                Text(
                    if (i == 0) "Pura ${formatInr(amt)}" else formatInr(amt),
                    color = if (selected) NeoOnSun else palette.textPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) NeoSun else palette.cardMuted)
                        .border(1.dp, if (selected) NeoSun else palette.border, RoundedCornerShape(50))
                        .neoPressable(scaleTo = 0.93f) {
                            onPick(if (amt % 1.0 == 0.0) amt.toLong().toString() else String.format(Locale.US, "%.2f", amt))
                        }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                        .testTag("cash_pick_$i")
                )
            }
        }
        val diff = paid - netTotal
        val line: Pair<String, Color>? = when {
            paidText.isBlank() -> null
            diff > 0.5 && !hasParty -> (if (isSale) "Grahak ko ${formatInr(diff)} wapas do" else "${formatInr(diff)} wapas lena hai") to NeoSky
            diff > 0.5 -> "${formatInr(diff)} zyada: pichhle baaki me katega / advance banega" to NeoSky
            diff < -0.5 && hasParty -> "${formatInr(-diff)} khate me baaki rahega" to NeoCoral
            diff < -0.5 -> "${formatInr(-diff)} kam mile! Walk-in me pura paisa lo" to NeoCoral
            else -> "Pura paisa mil gaya ✓" to NeoMint
        }
        AnimatedVisibility(visible = line != null) {
            line?.let { (text, tint) ->
                Text(
                    text,
                    color = neoInk(tint),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(tint.copy(alpha = 0.13f))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("cash_change_line")
                )
            }
        }
        if (hasParty && previousOwed != null && abs(previousOwed) > 0.5) {
            val after = previousOwed + netTotal - paid
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.History, contentDescription = null, tint = palette.textSecondary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    "Pichhla ${formatCompactInr(previousOwed)} + bill ${formatCompactInr(netTotal)} − jama ${formatCompactInr(paid)} = ",
                    color = palette.textSecondary,
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Text(
                    if (after >= -0.5) "baaki ${formatInr(after.coerceAtLeast(0.0))}" else "advance ${formatInr(-after)}",
                    color = neoInk(if (after > 0.5) NeoCoral else NeoMint),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

/**
 * Which bills are still unpaid and by how much, oldest first — the same list the WhatsApp
 * statement sends. Payments always clear the oldest bill first.
 */
@Composable
fun KhataOpenBillsCard(
    party: KhataParty,
    transactions: List<BusinessTransaction>,
    entries: List<KhataEntry>,
    onOpenBill: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    val pos = remember(party, transactions, entries) { KhataLedger.position(party, transactions, entries) }
    if (pos.owedNow <= 0.5 || pos.openItems.isEmpty()) return
    val fmt = remember { SimpleDateFormat("dd MMM yy", Locale("en", "IN")) }
    val now = System.currentTimeMillis()
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(palette.card)
            .border(1.dp, palette.border, RoundedCornerShape(22.dp))
            .padding(14.dp)
            .testTag("khata_open_bills"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Kaunsa bill kitna baaki", color = palette.textPrimary, fontFamily = NovaDisplayFamily, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                Text("Jama hamesha sabse purane bill me katta hai", color = palette.textSecondary, fontSize = 12.sp)
            }
            Text(formatInr(pos.owedNow), color = neoInk(NeoCoral), fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
        }
        pos.openItems.take(8).forEach { item ->
            val days = ((now - item.dateMs) / DAY_MS).toInt().coerceAtLeast(0)
            val paidPart = (item.original - item.remaining).coerceAtLeast(0.0)
            val clickable = item.txnId != null
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.cardMuted)
                    .then(if (clickable) Modifier.neoPressable(scaleTo = 0.98f) { item.txnId?.let(onOpenBill) } else Modifier)
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("${item.label} · ${fmt.format(Date(item.dateMs))}", color = palette.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        if (paidPart > 0.5) "${formatInr(item.original)} me se ${formatInr(paidPart)} aa gaye" else "Bill ${formatInr(item.original)}",
                        color = palette.textSecondary,
                        fontSize = 12.sp
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(formatInr(item.remaining), color = neoInk(NeoCoral), fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                    SmallTag("${days}d", if (days > 30) NeoCoral else NeoSun)
                }
            }
        }
        if (pos.openItems.size > 8) {
            Text("+ ${pos.openItems.size - 8} aur bill", color = palette.textSecondary, fontSize = 12.sp)
        }
        if (pos.clearedSinceLastZero.isNotEmpty()) {
            Text("✓ ${pos.clearedSinceLastZero.size} bill poore chuk gaye", color = neoInk(NeoMint), fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}
