package com.example.ui.screens

import com.example.ui.util.tx
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.BusinessProfile
import com.example.data.model.BusinessTransaction
import com.example.data.model.KhataParty
import com.example.data.model.RouteDay
import com.example.ui.components.TrainingTipBanner
import com.example.ui.localization.Strings
import com.example.ui.neo.Button
import com.example.ui.neo.NeoAvatar
import com.example.ui.neo.NeoCard
import com.example.ui.neo.NeoChip
import com.example.ui.neo.NeoEmptyState
import com.example.ui.neo.NeoHeroCard
import com.example.ui.neo.NeoOverline
import com.example.ui.neo.NeoPill
import com.example.ui.neo.NeoSearchField
import com.example.ui.neo.NeoSegmentBar
import com.example.ui.neo.NeoSegmented
import com.example.ui.neo.neoPressable
import com.example.ui.neo.neoRise
import com.example.ui.nova.rememberCountUp
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.NeoAmountHuge
import com.example.ui.theme.NeoAmountMedium
import com.example.ui.theme.NeoCoral
import com.example.ui.theme.NeoMint
import com.example.ui.theme.NeoSky
import com.example.ui.theme.NeoSun
import com.example.ui.util.InvoicePdfGenerator
import com.example.ui.util.formatCompactInr
import com.example.ui.util.formatInr
import com.example.ui.viewmodel.UiState
import kotlin.math.abs

private const val DAY = 24L * 60L * 60L * 1000L

/**
 * Customer / supplier book in the new look. It keeps everything the old PartyBookScreen did
 * (search, Due / Advance / Clear / Today-route filters, totals, add party, open detail) and adds:
 * an ageing bar for money owed, a risk tag per customer, A-Z / newest sorting and a one-tap
 * WhatsApp reminder for any party that owes you.
 */
@Composable
fun NeoPartyBookScreen(
    strings: Strings,
    language: AppLanguage,
    isSupplierBook: Boolean,
    partiesState: UiState<List<KhataParty>>,
    trainingMode: Boolean,
    onOpenAddParty: () -> Unit,
    onOpenPartyDetail: (KhataParty) -> Unit,
    transactions: List<BusinessTransaction> = emptyList(),
    profile: BusinessProfile? = null
) {
    val palette = LocalIbmsPalette.current
    val context = LocalContext.current
    val wantedType = if (isSupplierBook) "SUPPLIER" else "CUSTOMER"
    val allParties = ((partiesState as? UiState.Success)?.data ?: emptyList()).filter { it.partyType == wantedType }
    var search by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("ALL") }
    var sort by remember { mutableIntStateOf(0) }
    val todayRoute = remember { RouteDay.todayCode() }
    val nowMs = remember { System.currentTimeMillis() }

    fun isDue(p: KhataParty) = if (isSupplierBook) p.balance < -0.5 else p.balance > 0.5
    fun isAdvance(p: KhataParty) = if (isSupplierBook) p.balance > 0.5 else p.balance < -0.5

    val totalDue = remember(allParties) { allParties.filter { isDue(it) }.sumOf { abs(it.balance) } }
    val totalAdvance = remember(allParties) { allParties.filter { isAdvance(it) }.sumOf { abs(it.balance) } }
    val dueCount = remember(allParties) { allParties.count { isDue(it) } }

    // oldest pending bill age per party, and the ageing buckets for the hero bar
    val pendingByParty = remember(transactions, isSupplierBook) {
        transactions.filter { it.isPending() && it.type.equals(if (isSupplierBook) "PURCHASE" else "SALE", ignoreCase = true) }
            .groupBy { it.partyId }
    }
    val oldestAgeDays: (KhataParty) -> Int = { p ->
        val bills = pendingByParty[p.id].orEmpty()
        if (bills.isEmpty()) -1 else bills.maxOf { ((nowMs - it.effectiveDateMs) / DAY).toInt().coerceAtLeast(0) }
    }
    val aging = remember(pendingByParty) {
        var a = 0.0; var b = 0.0; var c = 0.0
        pendingByParty.values.flatten().forEach { t ->
            val age = ((nowMs - t.effectiveDateMs) / DAY)
            when { age <= 30 -> a += t.udharAmount; age <= 60 -> b += t.udharAmount; else -> c += t.udharAmount }
        }
        Triple(a, b, c)
    }

    val filtered = remember(allParties, search, filter, sort, todayRoute) {
        val q = search.trim()
        val list = allParties.filter { p ->
            val matchQ = q.isBlank() || p.name.contains(q, ignoreCase = true) || p.phone.contains(q)
            val matchF = when (filter) {
                "DUE" -> isDue(p)
                "CLEAR" -> abs(p.balance) < 0.5
                "ADVANCE" -> isAdvance(p)
                "TODAY_ROUTE" -> isSupplierBook && p.routeDay == todayRoute && todayRoute.isNotBlank()
                else -> true
            }
            matchQ && matchF
        }
        when (sort) {
            1 -> list.sortedBy { it.name.lowercase() }
            2 -> list.sortedByDescending { it.createdAtMsSafe() }
            else -> list.sortedByDescending { abs(it.balance) }
        }
    }
    val maxBalance = remember(allParties) { allParties.maxOfOrNull { abs(it.balance) }?.takeIf { it > 0.0 } ?: 1.0 }

    Box(Modifier.fillMaxSize().testTag(if (isSupplierBook) "supplier_book_screen" else "customer_book_screen")) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (trainingMode && search.isBlank()) {
                item {
                    TrainingTipBanner(
                        visible = true,
                        text = if (isSupplierBook) {
                            tx("Tip: Har Supplier par tap karke uske Pending/Paid Purchase Bills dekhein aur 1-tap me Paid mark karein.", "Tip: Tap a supplier to see pending/paid purchase bills and mark paid in 1 tap.")
                        } else {
                            tx("Tip: Customer par tap karke uske saare Bills, item detail aur WhatsApp/Text Udhar Reminder bhejein.", "Tip: Tap a customer to see all bills, item details and send WhatsApp/text reminders.")
                        }
                    )
                }
            }

            if (search.isBlank()) {
                item {
                    val shown = rememberCountUp(totalDue)
                    NeoHeroCard(Modifier.fillMaxWidth().neoRise(0)) {
                        Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                NeoOverline(
                                    text = if (isSupplierBook) "${strings.navSuppliers} \u2022 ${strings.toPay}" else "${strings.navCustomers} \u2022 ${strings.toReceive}",
                                    color = NeoSun,
                                    modifier = Modifier.weight(1f)
                                )
                                if (totalAdvance > 0.5) NeoPill("${strings.advancePaid} ${formatCompactInr(totalAdvance)}", NeoSky)
                            }
                            Text(
                                text = formatInr(shown),
                                style = NeoAmountHuge,
                                color = if (isSupplierBook) NeoCoral else NeoMint,
                                maxLines = 1
                            )
                            Text(
                                text = tx("${allParties.size} party \u2022 $dueCount ka hisaab baaki", "${allParties.size} parties \u2022 $dueCount with dues"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                            val total = (aging.first + aging.second + aging.third).toFloat()
                            if (total > 0f) {
                                NeoSegmentBar(
                                    listOf(aging.first.toFloat() to NeoMint, aging.second.toFloat() to NeoSun, aging.third.toFloat() to NeoCoral),
                                    Modifier.fillMaxWidth().height(10.dp)
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                    AgeKey(tx("0-30 din", "0-30 days"), aging.first, NeoMint)
                                    AgeKey("31-60", aging.second, NeoSun)
                                    AgeKey("60+", aging.third, NeoCoral)
                                }
                            }
                        }
                    }
                }
            }

            item {
                NeoSearchField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = tx("Naam ya phone dhundho", "Search name or phone"),
                    modifier = Modifier.testTag("partybook_search_input")
                )
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { NeoChip("All (${allParties.size})", filter == "ALL", { filter = "ALL" }) }
                    item { NeoChip("Due only", filter == "DUE", { filter = "DUE" }, accent = NeoCoral) }
                    item { NeoChip("Advance", filter == "ADVANCE", { filter = "ADVANCE" }, accent = NeoMint) }
                    item { NeoChip("Clear (\u20B90)", filter == "CLEAR", { filter = "CLEAR" }, accent = NeoSky) }
                    if (isSupplierBook) {
                        item { NeoChip("Today route ($todayRoute)", filter == "TODAY_ROUTE", { filter = "TODAY_ROUTE" }, accent = NeoSky) }
                    }
                }
            }
            item {
                NeoSegmented(listOf(tx("Zyada baaki", "Most due"), "A-Z", tx("Naye", "Newest")), sort, { sort = it })
            }

            if (partiesState is UiState.Loading) {
                item { com.example.ui.components.ListSkeletonView(rows = 5) }
            } else if (filtered.isEmpty()) {
                item {
                    NeoCard(Modifier.fillMaxWidth()) {
                        NeoEmptyState(
                            title = if (search.isBlank()) tx("Abhi koi party nahi", "No parties yet") else tx("Koi match nahi mila", "No match found"),
                            subtitle = if (search.isBlank()) tx("Neeche + dabake ${if (isSupplierBook) "supplier" else "customer"} jodo.", "Tap + below to add a ${if (isSupplierBook) "supplier" else "customer"}.") else tx("\"$search\" naam ka koi nahi.", "Nobody named \"$search\"."),
                            icon = R.drawable.ic_nova_users
                        )
                    }
                }
            } else {
                items(filtered, key = { it.id }) { party ->
                    val due = isDue(party)
                    val advance = isAdvance(party)
                    val tint = when {
                        due && isSupplierBook -> NeoCoral
                        due -> NeoCoral
                        advance -> NeoSky
                        else -> palette.textSecondary
                    }
                    val age = if (due) oldestAgeDays(party) else -1
                    NeoCard(
                        modifier = Modifier.fillMaxWidth().testTag("party_card_${party.id}"),
                        glow = if (due && age > 60) NeoCoral else Color.Unspecified,
                        onClick = { onOpenPartyDetail(party) }
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                NeoAvatar(party.name, size = 46.dp)
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(party.name, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    val sub = buildList {
                                        if (party.phone.isNotBlank()) add(party.phone)
                                        if (isSupplierBook && party.routeDay.isNotBlank()) add(RouteDay.fromCode(party.routeDay).label(language))
                                    }.joinToString("  \u2022  ")
                                    if (sub.isNotBlank()) Text(sub, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary, maxLines = 1)
                                    if (party.lastNote.isNotBlank()) {
                                        Text(party.lastNote, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(formatInr(abs(party.balance)), style = NeoAmountMedium, color = tint, maxLines = 1)
                                    Text(
                                        text = when {
                                            due && isSupplierBook -> strings.toPay
                                            due -> strings.toReceive
                                            advance -> strings.advancePaid
                                            else -> "Settled"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.textSecondary
                                    )
                                }
                            }
                            if (due) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    val share = (abs(party.balance) / maxBalance).toFloat().coerceIn(0.05f, 1f)
                                    Box(Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(50)).background(palette.cardMuted)) {
                                        Box(Modifier.fillMaxWidth(share).height(6.dp).clip(RoundedCornerShape(50)).background(tint))
                                    }
                                    if (age >= 0) {
                                        NeoPill(
                                            text = when {
                                                age > 60 -> tx("Risky \u2022 $age din", "Risky \u2022 $age days")
                                                age > 30 -> tx("Dhyan do \u2022 $age din", "Watch \u2022 $age days")
                                                else -> tx("Taaza \u2022 $age din", "Fresh \u2022 $age days")
                                            },
                                            color = when { age > 60 -> NeoCoral; age > 30 -> NeoSun; else -> NeoMint }
                                        )
                                    }
                                    if (party.phone.isNotBlank()) {
                                        Box(
                                            Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(NeoMint.copy(alpha = 0.16f))
                                                .neoPressable(scaleTo = 0.92f) {
                                                    InvoicePdfGenerator.shareUdharReminder(
                                                        context = context,
                                                        party = party,
                                                        pendingBills = pendingByParty[party.id].orEmpty(),
                                                        profile = profile,
                                                        language = language
                                                    )
                                                }
                                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                                .testTag("remind_${party.id}")
                                        ) {
                                            Text("Remind", style = MaterialTheme.typography.labelMedium, color = NeoMint)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = onOpenAddParty,
            modifier = Modifier.align(Alignment.BottomEnd).padding(18.dp).testTag("add_party_fab")
        ) {
            Icon(painterResource(R.drawable.ic_nova_plus), contentDescription = null, modifier = Modifier.size(18.dp))
            Text("  " + if (isSupplierBook) strings.createSupplier else strings.createCustomer)
        }
    }
}

@Composable
private fun AgeKey(label: String, amount: Double, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.size(8.dp).clip(RoundedCornerShape(50)).background(color))
        Text("$label ${formatCompactInr(amount)}", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.75f), maxLines = 1)
    }
}

private fun KhataParty.createdAtMsSafe(): Long = createdAt?.seconds?.times(1000L) ?: 0L

/**
 * Small "account health" panel for the party detail screen: how much of the billed money has been
 * paid, how old the oldest unpaid bill is, and a six-month bar chart of billing with this party.
 */
@Composable
fun NeoPartyHealthCard(
    party: KhataParty,
    isSupplier: Boolean,
    partyTransactions: List<BusinessTransaction>,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    val nowMs = remember { System.currentTimeMillis() }
    val billed = remember(partyTransactions) { partyTransactions.sumOf { it.totalAmount } }
    val paid = remember(partyTransactions) { partyTransactions.sumOf { (it.totalAmount - it.udharAmount).coerceAtLeast(0.0) } }
    val paidShare = if (billed > 0.0) (paid / billed).toFloat().coerceIn(0f, 1f) else 1f
    val pending = remember(partyTransactions) { partyTransactions.filter { it.isPending() } }
    val oldestAge = if (pending.isEmpty()) -1 else pending.maxOf { ((nowMs - it.effectiveDateMs) / DAY).toInt().coerceAtLeast(0) }
    val months = remember(partyTransactions) {
        val fmt = java.text.SimpleDateFormat("MMM", java.util.Locale.getDefault())
        (5 downTo 0).map { back ->
            val c = java.util.Calendar.getInstance().apply {
                set(java.util.Calendar.DAY_OF_MONTH, 1)
                set(java.util.Calendar.HOUR_OF_DAY, 0); set(java.util.Calendar.MINUTE, 0); set(java.util.Calendar.SECOND, 0); set(java.util.Calendar.MILLISECOND, 0)
                add(java.util.Calendar.MONTH, -back)
            }
            val start = c.timeInMillis
            c.add(java.util.Calendar.MONTH, 1)
            val end = c.timeInMillis
            com.example.ui.neo.NeoPoint(
                fmt.format(java.util.Date(start)),
                partyTransactions.filter { it.effectiveDateMs in start until end }.sumOf { it.totalAmount }.toFloat()
            )
        }
    }
    NeoCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                com.example.ui.neo.NeoRing(
                    progress = paidShare,
                    color = if (paidShare >= 0.8f) NeoMint else if (paidShare >= 0.5f) NeoSun else NeoCoral,
                    size = 78.dp,
                    thickness = 9.dp
                ) {
                    Text("${(paidShare * 100).toInt()}%", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    NeoOverline(if (isSupplier) tx("Kitna chuka diya", "How much paid") else tx("Kitna paisa aa chuka", "How much received"))
                    Text("${formatCompactInr(paid)} / ${formatCompactInr(billed)}", style = NeoAmountMedium, color = palette.textPrimary, maxLines = 1)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        NeoPill(tx("${pending.size} bill baaki", "${pending.size} bills open"), if (pending.isEmpty()) NeoMint else NeoSun)
                        if (oldestAge >= 0) {
                            NeoPill(
                                tx("$oldestAge din purana", "$oldestAge days old"),
                                when { oldestAge > 60 -> NeoCoral; oldestAge > 30 -> NeoSun; else -> NeoMint }
                            )
                        }
                    }
                }
            }
            if (months.any { it.value > 0f }) {
                NeoOverline(tx("Pichhle 6 mahine ka lena-dena", "Last 6 months of business"))
                com.example.ui.neo.NeoBarChart(
                    bars = months,
                    color = if (isSupplier) NeoCoral else NeoSun,
                    modifier = Modifier.fillMaxWidth().height(140.dp),
                    valueFormat = { formatCompactInr(it.toDouble()) }
                )
            }
        }
    }
}
