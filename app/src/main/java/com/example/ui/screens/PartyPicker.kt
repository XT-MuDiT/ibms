package com.example.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.BusinessTransaction
import com.example.data.model.KhataParty
import com.example.ui.neo.NeoAvatar
import com.example.ui.neo.NeoSearchField
import com.example.ui.neo.neoPressable
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.NeoCoral
import com.example.ui.theme.NeoMint
import com.example.ui.theme.NeoOnSun
import com.example.ui.theme.NeoSky
import com.example.ui.theme.NeoSun
import com.example.ui.theme.NovaDisplayFamily
import com.example.ui.theme.neoInk
import com.example.ui.util.PhoneUtil
import com.example.ui.util.formatInr
import com.example.ui.util.tx

private const val PICKER_DAY = 24L * 60 * 60 * 1000

/**
 * Choose a customer / supplier the way you choose a chat: search on top, filter pills
 * (All, Favourites, Daily, Udhar, your own groups, + new group), and a list with
 * what is due beside each name. Long-press a name to star it or put it in groups.
 */
@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun PartyPickerContent(
    isSupplierMode: Boolean,
    allowWalkIn: Boolean,
    parties: List<KhataParty>,
    transactions: List<BusinessTransaction>,
    selectedParty: KhataParty?,
    partyTags: Map<String, List<String>>,
    categories: List<String>,
    onSetPartyTags: (String, List<String>) -> Unit,
    onSetCategories: (List<String>) -> Unit,
    onSelectParty: (KhataParty?) -> Unit,
    onCreateNewParty: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    val haptic = LocalHapticFeedback.current
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("ALL") }
    var groupFor by remember { mutableStateOf<KhataParty?>(null) }
    var showNewGroup by remember { mutableStateOf(false) }
    val sign = if (isSupplierMode) -1.0 else 1.0
    val txnType = if (isSupplierMode) "PURCHASE" else "SALE"

    // how often each party was billed in the last 30 days, and when last
    val activity = remember(transactions, txnType) {
        val since = System.currentTimeMillis() - 30 * PICKER_DAY
        transactions.asSequence()
            .filter { it.type == txnType && it.partyId.isNotBlank() }
            .groupBy { it.partyId }
            .mapValues { (_, list) -> list.count { it.effectiveBillDateMs() >= since } to list.maxOf { it.effectiveBillDateMs() } }
    }
    val daily = remember(activity) { activity.filterValues { it.first >= 4 }.keys }

    val shown = remember(parties, query, filter, partyTags, activity) {
        val q = query.trim().lowercase()
        val qd = q.filter(Char::isDigit)
        parties.filter { p ->
            val tags = partyTags[p.id].orEmpty()
            val okQ = q.isBlank() || p.name.lowercase().contains(q) || (qd.length >= 3 && p.phone.filter(Char::isDigit).contains(qd))
            val okF = when (filter) {
                "ALL" -> true
                "FAV" -> PartyTags.FAVOURITE in tags
                "DAILY" -> p.id in daily
                "DUE" -> p.balance * sign > 0.5
                else -> filter.removePrefix("GRP:") in tags
            }
            okQ && okF
        }.sortedWith(
            compareByDescending<KhataParty> { PartyTags.FAVOURITE in partyTags[it.id].orEmpty() }
                .thenByDescending { activity[it.id]?.second ?: 0L }
                .thenBy { it.name.lowercase() }
        )
    }

    Column(modifier.fillMaxSize().background(palette.canvas)) {
        // header
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(start = 4.dp, end = 16.dp, top = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onDismiss, modifier = Modifier.testTag("party_picker_back")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tx("Peeche", "Back"), tint = palette.textPrimary)
            }
            Column(Modifier.weight(1f)) {
                Text(
                    if (isSupplierMode) tx("Supplier chuno", "Choose supplier") else tx("Customer chuno", "Choose customer"),
                    color = palette.textPrimary,
                    fontFamily = NovaDisplayFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp
                )
                Text("${parties.size} " + tx("log", "contacts"), color = palette.textSecondary, fontSize = 12.sp)
            }
        }
        NeoSearchField(
            value = query,
            onValueChange = { query = it },
            placeholder = tx("Naam ya mobile number", "Name or mobile number"),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp).testTag("party_picker_search")
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item { PickerPill(tx("Sab", "All"), filter == "ALL", "picker_filter_all") { filter = "ALL" } }
            item { PickerPill("★ " + tx("Favourite", "Favourites"), filter == "FAV", "picker_filter_fav") { filter = "FAV" } }
            if (daily.isNotEmpty()) item { PickerPill(tx("Roz wale", "Regulars"), filter == "DAILY", "picker_filter_daily") { filter = "DAILY" } }
            item { PickerPill(if (isSupplierMode) tx("Dena baaki", "To pay") else tx("Udhar wale", "With dues"), filter == "DUE", "picker_filter_due") { filter = "DUE" } }
            items(categories) { g -> PickerPill(g, filter == "GRP:$g", "picker_filter_grp_$g") { filter = "GRP:$g" } }
            item {
                Row(
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .border(1.dp, palette.border, RoundedCornerShape(50))
                        .neoPressable(scaleTo = 0.94f) { showNewGroup = true }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("picker_new_group"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = palette.textPrimary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(tx("Group", "Group"), color = palette.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Box(Modifier.weight(1f)) {
            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 110.dp)) {
                val regulars = parties.filter { it.id in daily }.sortedByDescending { activity[it.id]?.first ?: 0 }.take(12)
                if (regulars.isNotEmpty() && query.isBlank() && filter == "ALL") {
                    item(key = "regulars") {
                        Column(Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 8.dp)) {
                            Text(
                                tx("ROZ WALE", "REGULARS"),
                                color = palette.textSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.6.sp,
                                modifier = Modifier.padding(start = 16.dp, bottom = 8.dp)
                            )
                            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                items(regulars, key = { "r_" + it.id }) { p ->
                                    Column(
                                        Modifier
                                            .width(60.dp)
                                            .neoPressable(scaleTo = 0.92f) { onSelectParty(p); onDismiss() }
                                            .testTag("picker_regular_${p.id}"),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        NeoAvatar(p.name, size = 52.dp, ring = if (selectedParty?.id == p.id) NeoMint else null)
                                        Spacer(Modifier.height(4.dp))
                                        Text(p.name.trim().substringBefore(" "), color = palette.textPrimary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                        HorizontalDivider(color = palette.border.copy(alpha = 0.5f))
                    }
                }
                if (allowWalkIn && query.isBlank() && filter == "ALL") {
                    item(key = "walkin") {
                        PickerRow(
                            title = tx("Walk-in grahak (bina naam)", "Walk-in customer (no name)"),
                            subtitle = tx("Nakad bill, khata nahi banega", "Cash bill, no khata"),
                            amountText = null,
                            amountColor = palette.textSecondary,
                            selected = selectedParty == null,
                            starred = false,
                            avatar = { WalkInAvatar() },
                            tag = "picker_walkin",
                            onClick = { onSelectParty(null); onDismiss() },
                            onLongClick = null,
                            onToggleStar = null
                        )
                    }
                }
                if (shown.isEmpty()) {
                    item {
                        Column(Modifier.fillMaxWidth().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                if (filter == "FAV") tx("Abhi koi favourite nahi. Naam pe ★ dabao.", "No favourites yet. Tap ★ on a name.")
                                else tx("Koi nahi mila", "Nobody found"),
                                color = palette.textSecondary,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
                items(shown, key = { it.id }) { p ->
                    val owed = p.balance * sign
                    val tags = partyTags[p.id].orEmpty()
                    val starred = PartyTags.FAVOURITE in tags
                    val last = activity[p.id]?.second
                    PickerRow(
                        title = p.name,
                        subtitle = buildString {
                            if (p.phone.isNotBlank()) append(PhoneUtil.pretty(p.phone))
                            tags.filter { it != PartyTags.FAVOURITE }.take(2).forEach { append(if (isEmpty()) it else " · $it") }
                            if (isEmpty() && last != null) append(tx("Aakhri bill ", "Last bill ") + java.text.SimpleDateFormat("dd MMM", java.util.Locale("en", "IN")).format(java.util.Date(last)))
                        },
                        amountText = when {
                            owed > 0.5 -> formatInr(owed)
                            owed < -0.5 -> formatInr(-owed)
                            else -> null
                        },
                        amountLabel = when {
                            owed > 0.5 -> if (isSupplierMode) tx("dena", "to pay") else tx("lena", "to get")
                            owed < -0.5 -> tx("advance", "advance")
                            else -> tx("saaf", "settled")
                        },
                        amountColor = when {
                            owed > 0.5 -> neoInk(if (isSupplierMode) NeoCoral else NeoMint)
                            owed < -0.5 -> neoInk(NeoSky)
                            else -> palette.textSecondary
                        },
                        selected = selectedParty?.id == p.id,
                        starred = starred,
                        avatar = { NeoAvatar(p.name, size = 46.dp) },
                        tag = "picker_party_${p.id}",
                        onClick = { onSelectParty(p); onDismiss() },
                        onLongClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            groupFor = p
                        },
                        onToggleStar = {
                            onSetPartyTags(p.id, if (starred) tags - PartyTags.FAVOURITE else tags + PartyTags.FAVOURITE)
                        }
                    )
                }
            }
            // new party
            Row(
                Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(16.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(palette.textPrimary)
                    .neoPressable(scaleTo = 0.97f) { onDismiss(); onCreateNewParty() }
                    .padding(vertical = 15.dp)
                    .testTag("picker_create_party"),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = palette.canvas, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    if (isSupplierMode) tx("Naya supplier jodo", "Add new supplier") else tx("Naya customer jodo", "Add new customer"),
                    color = palette.canvas,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }

    groupFor?.let { p ->
        val tags = partyTags[p.id].orEmpty()
        AlertDialog(
            onDismissRequest = { groupFor = null },
            containerColor = palette.card,
            title = { Text(p.name, color = palette.textPrimary, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(tx("Kis group me rakhna hai?", "Put in which groups?"), color = palette.textSecondary, fontSize = 13.sp)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        val fav = PartyTags.FAVOURITE in tags
                        PickerPill("★ " + tx("Favourite", "Favourite"), fav, "picker_assign_fav") {
                            onSetPartyTags(p.id, if (fav) tags - PartyTags.FAVOURITE else tags + PartyTags.FAVOURITE)
                        }
                        categories.forEach { g ->
                            val on = g in tags
                            PickerPill(g, on, "picker_assign_$g") { onSetPartyTags(p.id, if (on) tags - g else tags + g) }
                        }
                        PickerPill("+ " + tx("Naya group", "New group"), false, "picker_assign_new") { showNewGroup = true }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { groupFor = null }) { Text(tx("Ho gaya", "Done"), fontWeight = FontWeight.Bold, color = palette.textPrimary) } }
        )
    }

    if (showNewGroup) {
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewGroup = false },
            containerColor = palette.card,
            title = { Text(tx("Naya group", "New group"), color = palette.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(tx("Jaise: Hamesha udhar, Hotel wale, Gaon ke", "e.g. Always on credit, Hotels, Village"), color = palette.textSecondary, fontSize = 13.sp)
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it.take(24) },
                        singleLine = true,
                        label = { Text(tx("Group ka naam", "Group name")) },
                        modifier = Modifier.fillMaxWidth().testTag("picker_new_group_input")
                    )
                }
            },
            confirmButton = {
                TextButton(enabled = name.isNotBlank(), onClick = {
                    val clean = name.trim()
                    if (clean !in categories) onSetCategories(categories + clean)
                    groupFor?.let { p ->
                        val t = partyTags[p.id].orEmpty()
                        if (clean !in t) onSetPartyTags(p.id, t + clean)
                    }
                    filter = "GRP:$clean"
                    showNewGroup = false
                }) { Text(tx("Banao", "Create"), fontWeight = FontWeight.Bold, color = palette.textPrimary) }
            },
            dismissButton = { TextButton(onClick = { showNewGroup = false }) { Text(tx("Rehne do", "Cancel"), color = palette.textSecondary) } }
        )
    }
}

/** Full-screen picker shown from the bill screens. */
@Composable
fun NeoPartyPickerDialog(
    isSupplierMode: Boolean,
    allowWalkIn: Boolean,
    parties: List<KhataParty>,
    transactions: List<BusinessTransaction>,
    selectedParty: KhataParty?,
    partyTags: Map<String, List<String>>,
    categories: List<String>,
    onSetPartyTags: (String, List<String>) -> Unit,
    onSetCategories: (List<String>) -> Unit,
    onSelectParty: (KhataParty?) -> Unit,
    onCreateNewParty: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        PartyPickerContent(
            isSupplierMode = isSupplierMode,
            allowWalkIn = allowWalkIn,
            parties = parties,
            transactions = transactions,
            selectedParty = selectedParty,
            partyTags = partyTags,
            categories = categories,
            onSetPartyTags = onSetPartyTags,
            onSetCategories = onSetCategories,
            onSelectParty = onSelectParty,
            onCreateNewParty = onCreateNewParty,
            onDismiss = onDismiss
        )
    }
}

@Composable
private fun PickerPill(text: String, selected: Boolean, tag: String, onClick: () -> Unit) {
    val palette = LocalIbmsPalette.current
    Text(
        text,
        color = if (selected) palette.canvas else palette.textPrimary,
        fontSize = 13.sp,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        maxLines = 1,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) palette.textPrimary else palette.cardMuted)
            .border(1.dp, if (selected) palette.textPrimary else palette.border, RoundedCornerShape(50))
            .neoPressable(scaleTo = 0.94f, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .testTag(tag)
    )
}

@Composable
private fun WalkInAvatar() {
    val palette = LocalIbmsPalette.current
    Box(
        Modifier.size(46.dp).clip(CircleShape).background(palette.cardMuted).border(1.dp, palette.border, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Default.PersonOutline, contentDescription = null, tint = palette.textPrimary)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PickerRow(
    title: String,
    subtitle: String,
    amountText: String?,
    amountColor: Color,
    selected: Boolean,
    starred: Boolean,
    avatar: @Composable () -> Unit,
    tag: String,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)?,
    onToggleStar: (() -> Unit)?,
    amountLabel: String? = null
) {
    val palette = LocalIbmsPalette.current
    Column(
        Modifier
            .fillMaxWidth()
            .background(if (selected) NeoSun.copy(alpha = 0.10f) else Color.Transparent)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .testTag(tag)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box {
                avatar()
                if (selected) {
                    Box(
                        Modifier.align(Alignment.BottomEnd).size(18.dp).clip(CircleShape).background(NeoMint).border(2.dp, palette.canvas, CircleShape),
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Default.Check, contentDescription = null, tint = NeoOnSun, modifier = Modifier.size(11.dp)) }
                }
            }
            Column(Modifier.weight(1f)) {
                Text(title, color = palette.textPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (subtitle.isNotBlank()) Text(subtitle, color = palette.textSecondary, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (amountText != null || amountLabel != null) {
                Column(horizontalAlignment = Alignment.End) {
                    if (amountText != null) Text(amountText, color = amountColor, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    if (amountLabel != null) Text(amountLabel, color = palette.textSecondary, fontSize = 11.sp)
                }
            }
            if (onToggleStar != null) {
                Icon(
                    if (starred) Icons.Default.Star else Icons.Default.StarBorder,
                    contentDescription = tx("Favourite", "Favourite"),
                    tint = if (starred) neoInk(NeoSun) else palette.textSecondary,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .neoPressable(scaleTo = 0.85f, onClick = onToggleStar)
                        .padding(7.dp)
                        .testTag("${tag}_star")
                )
            }
        }
        HorizontalDivider(color = palette.border.copy(alpha = 0.5f), modifier = Modifier.padding(start = 74.dp))
    }
}
