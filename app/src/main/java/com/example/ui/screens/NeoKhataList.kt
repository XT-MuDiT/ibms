package com.example.ui.screens

import com.example.ui.util.tx
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.BusinessProfile
import com.example.data.model.BusinessTransaction
import com.example.data.model.KhataEntry
import com.example.data.model.KhataParty
import com.example.data.model.RouteDay
import com.example.ui.neo.Button
import com.example.ui.neo.NeoAvatar
import com.example.ui.neo.NeoCard
import com.example.ui.neo.NeoChip
import com.example.ui.neo.NeoEmptyState
import com.example.ui.neo.NeoSearchField
import com.example.ui.neo.NeoSegmentBar
import com.example.ui.neo.NeoTopBar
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
import com.example.ui.util.InvoicePdfGenerator
import com.example.ui.util.KhataLedger
import com.example.ui.util.PhoneUtil
import com.example.ui.util.formatCompactInr
import com.example.ui.util.formatInr
import com.example.ui.viewmodel.UiState
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

/** Categories the user puts on customers/suppliers, kept on the phone as JSON {partyId: [tags]}. */
object PartyTags {
    const val FAVOURITE = "FAV"

    fun parse(json: String): Map<String, List<String>> = try {
        val obj = JSONObject(json)
        obj.keys().asSequence().associateWith { key ->
            val arr = obj.optJSONArray(key) ?: JSONArray()
            (0 until arr.length()).mapNotNull { i -> arr.optString(i).takeIf { it.isNotBlank() } }
        }.filterValues { it.isNotEmpty() }
    } catch (_: Exception) {
        emptyMap()
    }

    fun toJson(map: Map<String, List<String>>): String {
        val obj = JSONObject()
        map.filterValues { it.isNotEmpty() }.forEach { (k, v) -> obj.put(k, JSONArray(v.distinct())) }
        return obj.toString()
    }
}

private val CategoryTints = listOf(NeoViolet, NeoSky, NeoSun, NeoMint, NeoCoral)

private data class KhataRow(
    val party: KhataParty,
    val owed: Double,
    val lastText: String,
    val lastMs: Long,
    val oldestOpenDays: Int,
    val openCount: Int,
    val tags: List<String>
)

private fun relativeTime(ms: Long): String {
    if (ms <= 0L) return ""
    val now = Calendar.getInstance()
    val then = Calendar.getInstance().apply { timeInMillis = ms }
    val sameYear = now.get(Calendar.YEAR) == then.get(Calendar.YEAR)
    val dayDiff = if (sameYear) now.get(Calendar.DAY_OF_YEAR) - then.get(Calendar.DAY_OF_YEAR) else 999
    return when {
        dayDiff == 0 -> SimpleDateFormat("h:mm a", Locale("en", "IN")).format(Date(ms))
        dayDiff == 1 -> tx("Kal", "Yesterday")
        dayDiff in 2..6 -> SimpleDateFormat("EEE", Locale("en", "IN")).format(Date(ms))
        sameYear -> SimpleDateFormat("dd MMM", Locale("en", "IN")).format(Date(ms))
        else -> SimpleDateFormat("dd/MM/yy", Locale("en", "IN")).format(Date(ms))
    }
}

/**
 * Customer / supplier khata, laid out like a chat list: one line per party with the latest bill or
 * payment under the name, and on the right how much is to take or to give. Chips on top filter by
 * favourites, smart groups (baaki, advance, 30+ din) and the user's own categories.
 * Long-press a party to star it, put it in categories, call it or send the WhatsApp reminder.
 */
@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun NeoKhataListScreen(
    language: AppLanguage,
    isSupplierBook: Boolean,
    partiesState: UiState<List<KhataParty>>,
    transactions: List<BusinessTransaction>,
    khataEntries: List<KhataEntry>,
    profile: BusinessProfile?,
    partyTags: Map<String, List<String>>,
    categories: List<String>,
    onSetPartyTags: (partyId: String, tags: List<String>) -> Unit,
    onSetCategories: (List<String>) -> Unit,
    onOpenAddParty: () -> Unit,
    onOpenPartyDetail: (KhataParty) -> Unit,
    onBack: () -> Unit,
    onRecordEntry: ((party: KhataParty, entryType: String, amount: Double, note: String, dateMs: Long) -> Unit)? = null
) {
    val palette = LocalIbmsPalette.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var jamaFor by remember { mutableStateOf<Pair<KhataParty, String>?>(null) }
    val payType = if (isSupplierBook) "PAYMENT_PAID" else "PAYMENT_RECEIVED"
    val wantedType = if (isSupplierBook) "SUPPLIER" else "CUSTOMER"
    val parties = ((partiesState as? UiState.Success)?.data ?: emptyList()).filter { it.partyType == wantedType }
    var search by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("ALL") }
    var sort by remember { mutableIntStateOf(0) }
    var sheetParty by remember { mutableStateOf<KhataParty?>(null) }
    var showNewCategory by remember { mutableStateOf(false) }
    var categoryToDelete by remember { mutableStateOf<String?>(null) }
    val todayRoute = remember { RouteDay.todayCode() }
    val txnType = if (isSupplierBook) "PURCHASE" else "SALE"

    val rows = remember(parties, transactions, khataEntries, partyTags) {
        val txByParty = transactions.filter { it.type.equals(txnType, ignoreCase = true) }.groupBy { it.partyId }
        val enByParty = khataEntries.groupBy { it.partyId }
        parties.map { p ->
            val pt = txByParty[p.id].orEmpty()
            val pe = enByParty[p.id].orEmpty()
            val pos = KhataLedger.position(p, pt, pe)
            val lastTxn = pt.maxByOrNull { it.effectiveBillDateMs() }
            val lastEntry = pe.maxByOrNull { it.effectiveDateMs() }
            val txnMs = lastTxn?.effectiveBillDateMs() ?: 0L
            val entMs = lastEntry?.effectiveDateMs() ?: 0L
            val lastText: String
            val lastMs: Long
            if (lastTxn == null && lastEntry == null) {
                lastText = if (p.phone.isNotBlank()) "📞 ${PhoneUtil.pretty(p.phone)}" else tx("Abhi koi lena-dena nahi", "No transactions yet")
                lastMs = 0L
            } else if (txnMs >= entMs && lastTxn != null) {
                val tag = if (lastTxn.isPending()) tx(" · ${formatInr(lastTxn.udharAmount)} baaki", " · ${formatInr(lastTxn.udharAmount)} due") else " · paid"
                lastText = "🧾 ${lastTxn.billNumber.ifBlank { "Bill" }} · ${formatInr(lastTxn.totalAmount)}$tag"
                lastMs = txnMs
            } else {
                val e = lastEntry!!
                val icon = if (e.entryType == "PAYMENT_RECEIVED" || e.entryType == "PAYMENT_PAID") "💰" else "✍️"
                val what = when (e.entryType) {
                    "PAYMENT_RECEIVED" -> tx("Jama", "Paid")
                    "PAYMENT_PAID" -> tx("Diya", "Paid out")
                    "UDHAR_GIVEN" -> tx("Udhar", "Credit")
                    else -> "Entry"
                }
                lastText = "$icon $what ${formatInr(e.amount)}"
                lastMs = entMs
            }
            KhataRow(
                party = p,
                owed = pos.owedNow,
                lastText = lastText,
                lastMs = lastMs,
                oldestOpenDays = if (pos.owedNow > 0.5) pos.oldestOpenAgeDays else -1,
                openCount = pos.openItems.size,
                tags = partyTags[p.id].orEmpty()
            )
        }
    }

    val totalOwed = rows.filter { it.owed > 0.5 }.sumOf { it.owed }
    val totalAdvance = rows.filter { it.owed < -0.5 }.sumOf { -it.owed }
    val owedCount = rows.count { it.owed > 0.5 }
    val ageBuckets = remember(rows) {
        var fresh = 0.0; var mid = 0.0; var old = 0.0
        rows.filter { it.owed > 0.5 }.forEach { r ->
            when {
                r.oldestOpenDays <= 30 -> fresh += r.owed
                r.oldestOpenDays <= 60 -> mid += r.owed
                else -> old += r.owed
            }
        }
        Triple(fresh, mid, old)
    }

    val shown = remember(rows, search, filter, sort, todayRoute) {
        val q = search.trim().lowercase()
        val qd = q.filter(Char::isDigit)
        val list = rows.filter { r ->
            val p = r.party
            val matchQ = q.isBlank() || p.name.lowercase().contains(q) || (qd.length >= 3 && p.phone.filter(Char::isDigit).contains(qd))
            val matchF = when (filter) {
                "ALL" -> true
                "FAV" -> PartyTags.FAVOURITE in r.tags
                "DUE" -> r.owed > 0.5
                "ADV" -> r.owed < -0.5
                "OLD" -> r.oldestOpenDays > 30
                "ROUTE" -> isSupplierBook && p.routeDay == todayRoute && todayRoute.isNotBlank()
                else -> filter.removePrefix("CAT:") in r.tags
            }
            matchQ && matchF
        }
        val favFirst = compareByDescending<KhataRow> { PartyTags.FAVOURITE in it.tags }
        when (sort) {
            1 -> list.sortedWith(favFirst.thenByDescending { it.lastMs })
            2 -> list.sortedWith(favFirst.thenBy { it.party.name.lowercase() })
            else -> list.sortedWith(favFirst.thenByDescending { it.owed })
        }
    }

    Box(Modifier.fillMaxSize().testTag(if (isSupplierBook) "supplier_book_screen" else "customer_book_screen")) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            NeoTopBar(
                title = if (isSupplierBook) "Suppliers" else "Customers",
                overline = tx("${parties.size} party · $owedCount me baaki", "${parties.size} parties · $owedCount with dues"),
                onBack = onBack
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 200.dp)
            ) {
                // ---- Money strip ----
                item {
                    NeoCard(Modifier.fillMaxWidth().padding(horizontal = 16.dp), glow = if (isSupplierBook) NeoCoral else NeoMint) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(if (isSupplierBook) tx("Kul dena hai", "Total to pay") else tx("Kul lena hai", "Total to collect"), color = palette.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        formatInr(totalOwed),
                                        color = neoInk(if (isSupplierBook) NeoCoral else NeoMint),
                                        fontFamily = NovaDisplayFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 26.sp,
                                        maxLines = 1
                                    )
                                }
                                if (totalAdvance > 0.5) {
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("Advance", color = palette.textSecondary, fontSize = 12.sp)
                                        Text(formatCompactInr(totalAdvance), color = neoInk(NeoSky), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    }
                                }
                            }
                            val total = (ageBuckets.first + ageBuckets.second + ageBuckets.third).toFloat()
                            if (total > 0f) {
                                NeoSegmentBar(
                                    listOf(ageBuckets.first.toFloat() to NeoMint, ageBuckets.second.toFloat() to NeoSun, ageBuckets.third.toFloat() to NeoCoral),
                                    Modifier.fillMaxWidth().height(8.dp)
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    AgeDot(tx("0-30 din", "0-30 days"), ageBuckets.first, NeoMint)
                                    AgeDot("31-60", ageBuckets.second, NeoSun)
                                    AgeDot("60+", ageBuckets.third, NeoCoral)
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(12.dp)) }
                // ---- Search ----
                item {
                    NeoSearchField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = tx("Naam ya mobile number", "Name or mobile number"),
                        modifier = Modifier.padding(horizontal = 16.dp).testTag("partybook_search_input")
                    )
                }
                // ---- Filter chips ----
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item { NeoChip(tx("Sab ${rows.size}", "All ${rows.size}"), filter == "ALL", { filter = "ALL" }) }
                        item { NeoChip("⭐ Favourite", filter == "FAV", { filter = "FAV" }) }
                        item { NeoChip(if (isSupplierBook) tx("Dena baaki", "To pay") else tx("Baaki wale", "With dues"), filter == "DUE", { filter = "DUE" }, accent = NeoCoral) }
                        item { NeoChip(tx("30+ din", "30+ days"), filter == "OLD", { filter = "OLD" }, accent = NeoCoral) }
                        item { NeoChip("Advance", filter == "ADV", { filter = "ADV" }, accent = NeoSky) }
                        if (isSupplierBook) item { NeoChip(tx("Aaj route", "Today's route"), filter == "ROUTE", { filter = "ROUTE" }, accent = NeoViolet) }
                        categories.forEachIndexed { i, cat ->
                            item(key = "cat_$cat") {
                                val count = rows.count { cat in it.tags }
                                CategoryChip(
                                    label = "$cat $count",
                                    selected = filter == "CAT:$cat",
                                    accent = CategoryTints[i % CategoryTints.size],
                                    onClick = { filter = "CAT:$cat" },
                                    onLongClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        categoryToDelete = cat
                                    }
                                )
                            }
                        }
                        item {
                            Row(
                                Modifier
                                    .clip(RoundedCornerShape(50))
                                    .border(1.dp, palette.border, RoundedCornerShape(50))
                                    .neoPressable(scaleTo = 0.94f) { showNewCategory = true }
                                    .padding(horizontal = 14.dp, vertical = 9.dp)
                                    .testTag("khata_add_category"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = palette.textPrimary, modifier = Modifier.size(16.dp))
                                Text("Category", color = palette.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
                // ---- Sort ----
                item {
                    Row(Modifier.padding(horizontal = 16.dp).padding(bottom = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(tx("Kram:", "Sort:"), color = palette.textSecondary, fontSize = 12.sp)
                        listOf(tx("Zyada baaki", "Most due"), tx("Haal hi me", "Recent"), "A-Z").forEachIndexed { i, label ->
                            Text(
                                label,
                                color = if (sort == i) neoInk(NeoSun) else palette.textSecondary,
                                fontSize = 12.sp,
                                fontWeight = if (sort == i) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(if (sort == i) NeoSun.copy(alpha = 0.14f) else Color.Transparent)
                                    .neoPressable(scaleTo = 0.95f) { sort = i }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                if (partiesState is UiState.Loading) {
                    item { com.example.ui.components.ListSkeletonView(rows = 6) }
                } else if (shown.isEmpty()) {
                    item {
                        NeoCard(Modifier.fillMaxWidth().padding(16.dp)) {
                            NeoEmptyState(
                                title = if (search.isBlank() && filter == "ALL") tx("Abhi koi party nahi", "No parties yet") else tx("Is list me koi nahi", "Nobody in this list"),
                                subtitle = if (search.isBlank() && filter == "ALL") tx("Neeche + dabake ${if (isSupplierBook) "supplier" else "customer"} jodo.", "Tap + below to add a ${if (isSupplierBook) "supplier" else "customer"}.") else tx("Filter ya search badal ke dekho.", "Try another filter or search."),
                                icon = R.drawable.ic_nova_users
                            )
                        }
                    }
                } else {
                    items(shown, key = { it.party.id }) { row ->
                        KhataChatRow(
                            row = row,
                            isSupplierBook = isSupplierBook,
                            categories = categories,
                            onClick = { onOpenPartyDetail(row.party) },
                            onLongClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                sheetParty = row.party
                            },
                            onQuickJama = if (onRecordEntry != null && row.owed > 0.5) ({ jamaFor = row.party to payType }) else null
                        )
                    }
                }
            }
        }

        Button(
            onClick = onOpenAddParty,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 104.dp)
                .testTag("add_party_fab")
        ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Text("  " + if (isSupplierBook) tx("Naya supplier", "New supplier") else tx("Naya customer", "New customer"))
        }
    }

    // ---- Long-press sheet: star, categories, call, remind ----
    sheetParty?.let { party ->
        val tags = partyTags[party.id].orEmpty()
        val fav = PartyTags.FAVOURITE in tags
        AlertDialog(
            onDismissRequest = { sheetParty = null },
            containerColor = palette.card,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    NeoAvatar(party.name, size = 44.dp)
                    Column {
                        Text(party.name, color = palette.textPrimary, fontFamily = NovaDisplayFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (party.phone.isNotBlank()) Text(PhoneUtil.pretty(party.phone), color = palette.textSecondary, fontSize = 13.sp)
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (fav) NeoSun.copy(alpha = 0.16f) else palette.cardMuted)
                            .neoPressable(scaleTo = 0.97f) {
                                val next = if (fav) tags - PartyTags.FAVOURITE else tags + PartyTags.FAVOURITE
                                onSetPartyTags(party.id, next)
                            }
                            .padding(12.dp)
                            .testTag("khata_toggle_fav"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(if (fav) Icons.Default.Star else Icons.Default.StarBorder, contentDescription = null, tint = neoInk(NeoSun))
                        Text(if (fav) tx("Favourite hai (hatao)", "Favourite (remove)") else tx("Favourite banao", "Make favourite"), color = palette.textPrimary, fontWeight = FontWeight.SemiBold)
                    }
                    Text("Category", color = palette.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        categories.forEachIndexed { i, cat ->
                            val on = cat in tags
                            NeoChip(
                                label = (if (on) "✓ " else "") + cat,
                                selected = on,
                                accent = CategoryTints[i % CategoryTints.size],
                                onClick = { onSetPartyTags(party.id, if (on) tags - cat else tags + cat) }
                            )
                        }
                        NeoChip(label = tx("+ Naya", "+ New"), selected = false, onClick = { showNewCategory = true })
                    }
                    if (onRecordEntry != null) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SheetAction(
                                if (isSupplierBook) com.example.ui.util.tx("Paisa diya", "Paid") else com.example.ui.util.tx("Paisa mila", "Got paid"),
                                Icons.Default.ArrowDownward, NeoMint, Modifier.weight(1f)
                            ) { sheetParty = null; jamaFor = party to payType }
                            SheetAction(
                                if (isSupplierBook) com.example.ui.util.tx("Udhar liya", "Took credit") else com.example.ui.util.tx("Udhar diya", "Gave credit"),
                                Icons.Default.ArrowUpward, NeoCoral, Modifier.weight(1f)
                            ) { sheetParty = null; jamaFor = party to (if (isSupplierBook) "CREDIT_TAKEN" else "UDHAR_GIVEN") }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (party.phone.isNotBlank()) {
                            SheetAction("Call", Icons.Default.Call, NeoSky, Modifier.weight(1f)) {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${PhoneUtil.normalizeIndian(party.phone)}")))
                                }
                            }
                        }
                        SheetAction("Reminder", Icons.AutoMirrored.Filled.Send, NeoMint, Modifier.weight(1f)) {
                            InvoicePdfGenerator.shareUdharReminder(
                                context = context,
                                party = party,
                                pendingBills = transactions.filter { it.partyId == party.id && it.isPending() },
                                profile = profile,
                                language = language,
                                partyTransactions = transactions.filter { it.partyId == party.id },
                                partyEntries = khataEntries.filter { it.partyId == party.id }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    sheetParty = null
                    onOpenPartyDetail(party)
                }) { Text(tx("Khata kholo", "Open ledger"), color = neoInk(NeoSun), fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { sheetParty = null }) { Text(tx("Band", "Close"), color = palette.textSecondary) }
            }
        )
    }

    jamaFor?.let { (jp, jType) ->
        val jPos = remember(jp, transactions, khataEntries) {
            com.example.ui.util.KhataLedger.position(jp, transactions.filter { it.partyId == jp.id }, khataEntries.filter { it.partyId == jp.id })
        }
        QuickJamaDialog(
            party = jp,
            entryType = jType,
            owedNow = jPos.owedNow,
            oldestOpen = jPos.openItems.firstOrNull()?.remaining,
            onSave = { amt, note, date ->
                onRecordEntry?.invoke(jp, jType, amt, note, date)
                jamaFor = null
            },
            onDismiss = { jamaFor = null }
        )
    }

    if (showNewCategory) {
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewCategory = false },
            containerColor = palette.card,
            title = { Text(tx("Nayi category", "New category"), color = palette.textPrimary, fontFamily = NovaDisplayFamily, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(tx("Jaise: Hamesha udhar, Hotel wale, Gaon ke, VIP", "e.g. Always credit, Hotels, Village, VIP"), color = palette.textSecondary, fontSize = 13.sp)
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it.take(24) },
                        singleLine = true,
                        label = { Text(tx("Category ka naam", "Category name")) },
                        modifier = Modifier.fillMaxWidth().testTag("khata_new_category_input")
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = name.isNotBlank(),
                    onClick = {
                        val clean = name.trim()
                        if (clean.isNotBlank() && clean !in categories) onSetCategories(categories + clean)
                        sheetParty?.let { p ->
                            val t = partyTags[p.id].orEmpty()
                            if (clean.isNotBlank() && clean !in t) onSetPartyTags(p.id, t + clean)
                        }
                        showNewCategory = false
                    }
                ) { Text(tx("Banao", "Create"), color = neoInk(NeoSun), fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showNewCategory = false }) { Text(tx("Band", "Close"), color = palette.textSecondary) } }
        )
    }

    categoryToDelete?.let { cat ->
        AlertDialog(
            onDismissRequest = { categoryToDelete = null },
            containerColor = palette.card,
            title = { Text(tx("\"$cat\" hatayein?", "Remove \"$cat\"?"), color = palette.textPrimary, fontWeight = FontWeight.Bold) },
            text = { Text(tx("Category hat jayegi. Party aur unka khata waise hi rahega.", "The category goes away. Parties and their ledgers stay as they are."), color = palette.textSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    onSetCategories(categories - cat)
                    if (filter == "CAT:$cat") filter = "ALL"
                    categoryToDelete = null
                }) { Text(tx("Hatao", "Remove"), color = neoInk(NeoCoral), fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { categoryToDelete = null }) { Text(tx("Rehne do", "Cancel"), color = palette.textSecondary) } }
        )
    }
}

/** Same look as NeoChip, plus long-press (to delete the category). */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CategoryChip(label: String, selected: Boolean, accent: Color, onClick: () -> Unit, onLongClick: () -> Unit) {
    val palette = LocalIbmsPalette.current
    val shape = RoundedCornerShape(50)
    val onAccent = if (accent == NeoSun || accent == NeoMint || accent == NeoSky) NeoOnSun else Color.White
    Text(
        text = label,
        color = if (selected) onAccent else palette.textPrimary,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        maxLines = 1,
        modifier = Modifier
            .clip(shape)
            .background(if (selected) accent else palette.cardMuted)
            .border(1.dp, if (selected) accent else palette.border, shape)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = 16.dp, vertical = 9.dp)
    )
}

@Composable
private fun AgeDot(label: String, amount: Double, color: Color) {
    val palette = LocalIbmsPalette.current
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Text("$label ${formatCompactInr(amount)}", color = palette.textSecondary, fontSize = 11.sp, maxLines = 1)
    }
}

@Composable
private fun SheetAction(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, tint: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val palette = LocalIbmsPalette.current
    Row(
        modifier
            .clip(RoundedCornerShape(50))
            .background(tint.copy(alpha = 0.16f))
            .neoPressable(scaleTo = 0.95f, onClick = onClick)
            .padding(vertical = 11.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = neoInk(tint), modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, color = palette.textPrimary, fontWeight = FontWeight.Bold)
    }
}

/** One party, chat-list style. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun KhataChatRow(
    row: KhataRow,
    isSupplierBook: Boolean,
    categories: List<String>,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onQuickJama: (() -> Unit)? = null
) {
    val palette = LocalIbmsPalette.current
    val p = row.party
    val fav = PartyTags.FAVOURITE in row.tags
    val owedTint = when {
        row.owed > 0.5 -> if (isSupplierBook) NeoCoral else NeoMint
        row.owed < -0.5 -> NeoSky
        else -> palette.textSecondary
    }
    val owedLabel = when {
        row.owed > 0.5 -> if (isSupplierBook) tx("dena", "to pay") else tx("lena", "to get")
        row.owed < -0.5 -> "advance"
        else -> "clear"
    }
    Column(
        Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .animateContentSize()
            .testTag("party_card_${p.id}")
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box {
                NeoAvatar(p.name, size = 50.dp)
                if (fav) {
                    Box(
                        Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = 2.dp, y = 2.dp)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(NeoSun)
                            .border(2.dp, palette.canvas, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Star, contentDescription = "Favourite", tint = NeoOnSun, modifier = Modifier.size(12.dp))
                    }
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        p.name,
                        color = palette.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    row.tags.filter { it != PartyTags.FAVOURITE }.take(2).forEach { tag ->
                        val idx = categories.indexOf(tag).coerceAtLeast(0)
                        val tint = CategoryTints[idx % CategoryTints.size]
                        Text(
                            tag,
                            color = neoInk(tint),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(tint.copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                    }
                }
                Text(row.lastText, color = palette.textSecondary, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    if (abs(row.owed) > 0.5) formatInr(abs(row.owed)) else "₹0",
                    color = if (abs(row.owed) > 0.5) neoInk(owedTint) else palette.textSecondary,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    maxLines = 1
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    if (row.oldestOpenDays > 30) {
                        Text(
                            "${row.oldestOpenDays}d",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Brush.horizontalGradient(listOf(NeoCoral, NeoCoral.copy(alpha = 0.8f))))
                                .padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                    }
                    Text(
                        if (row.lastMs > 0) "$owedLabel · ${relativeTime(row.lastMs)}" else owedLabel,
                        color = palette.textSecondary,
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                }
            }
            if (onQuickJama != null) {
                Text(
                    if (isSupplierBook) com.example.ui.util.tx("Diya", "Pay") else com.example.ui.util.tx("Jama", "Got"),
                    color = neoInk(NeoMint),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .border(1.dp, NeoMint.copy(alpha = 0.6f), RoundedCornerShape(50))
                        .background(NeoMint.copy(alpha = 0.10f))
                        .neoPressable(scaleTo = 0.9f, onClick = onQuickJama)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("khata_quick_jama_${p.id}")
                )
            }
        }
        HorizontalDivider(color = palette.border.copy(alpha = 0.6f), modifier = Modifier.padding(start = 78.dp, end = 16.dp))
    }
}
