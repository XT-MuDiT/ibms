package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AppLanguage
import com.example.data.model.BusinessProfile
import com.example.data.model.BusinessTransaction
import com.example.data.model.KhataEntry
import com.example.data.model.KhataParty
import com.example.ui.neo.NeoAvatar
import com.example.ui.neo.neoPressable
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.NeoCoral
import com.example.ui.theme.NeoMint
import com.example.ui.theme.NeoOnSun
import com.example.ui.theme.NeoSky
import com.example.ui.theme.NeoSun
import com.example.ui.theme.NovaDisplayFamily
import com.example.ui.theme.neoInk
import com.example.ui.util.InvoicePdfGenerator
import com.example.ui.util.KhataLedger
import com.example.ui.util.PhoneUtil
import com.example.ui.util.formatCompactInr
import com.example.ui.util.formatInr
import com.example.ui.util.tx
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

private const val LEDGER_DAY = 24L * 60 * 60 * 1000

/** Words that change between a customer and a supplier book. */
private class LedgerWords(val supplier: Boolean) {
    val heroOwed get() = if (supplier) tx("AAPKO DENA HAI", "YOU HAVE TO PAY") else tx("AAPKO LENA HAI", "YOU WILL GET")
    val heroAdvance get() = if (supplier) tx("ADVANCE DIYA HUA", "PAID IN ADVANCE") else tx("ADVANCE JAMA HAI", "ADVANCE WITH YOU")
    val heroClear get() = tx("HISAAB SAAF", "ALL SETTLED")
    val payIn get() = if (supplier) tx("Paisa diya", "Paid") else tx("Paisa mila", "Got payment")
    val payInLong get() = if (supplier) tx("Paisa diya (jama)", "Payment made") else tx("Paisa mila (jama)", "Payment received")
    val credit get() = if (supplier) tx("Udhar liya", "Took credit") else tx("Udhar diya", "Gave credit")
    val payType get() = if (supplier) "PAYMENT_PAID" else "PAYMENT_RECEIVED"
    val creditType get() = if (supplier) "CREDIT_TAKEN" else "UDHAR_GIVEN"
}

/**
 * One party's khata, made to be read at a glance:
 * how much is to take/give → big buttons to record money → which bill is still open → passbook.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NeoPartyLedgerScreen(
    language: AppLanguage,
    party: KhataParty,
    profile: BusinessProfile?,
    partyTransactions: List<BusinessTransaction>,
    partyEntries: List<KhataEntry>,
    onOpenBillDetail: (String) -> Unit,
    onRecordEntry: (entryType: String, amount: Double, note: String, entryDateMs: Long) -> Unit,
    onNewBill: (() -> Unit)?,
    onEditParty: () -> Unit,
    onOpenFullReport: () -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalIbmsPalette.current
    val context = LocalContext.current
    val supplier = party.partyType == "SUPPLIER"
    val w = remember(supplier) { LedgerWords(supplier) }
    val pos = remember(party, partyTransactions, partyEntries) { KhataLedger.position(party, partyTransactions, partyEntries) }
    val sign = KhataLedger.owedSign(party)
    val owed = pos.owedNow
    var jamaMode by remember { mutableStateOf<String?>(null) }
    var showMenu by remember { mutableStateOf(false) }
    var passbookLimit by remember(party.id) { mutableIntStateOf(40) }
    val dateFmt = remember { SimpleDateFormat("dd MMM yy", Locale("en", "IN")) }
    val dayFmt = remember { SimpleDateFormat("dd MMM", Locale("en", "IN")) }
    val rowsNewestFirst = remember(pos) { pos.rows.asReversed() }
    val billNoById = remember(partyTransactions) { partyTransactions.associate { it.id to it.billNumber } }

    androidx.activity.compose.BackHandler(onBack = onBack)

    Box(Modifier.fillMaxSize().background(palette.canvas)) {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 120.dp)) {
            // top bar
            item {
                Row(
                    Modifier.fillMaxWidth().statusBarsPadding().padding(start = 4.dp, end = 4.dp, top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("ledger_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tx("Peeche", "Back"), tint = palette.textPrimary)
                    }
                    NeoAvatar(party.name, size = 38.dp)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(party.name, color = palette.textPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            listOfNotNull(
                                if (supplier) tx("Supplier", "Supplier") else tx("Customer", "Customer"),
                                party.phone.takeIf { it.isNotBlank() }?.let { PhoneUtil.pretty(it) }
                            ).joinToString(" · "),
                            color = palette.textSecondary,
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }
                    IconButton(onClick = onEditParty, modifier = Modifier.testTag("ledger_edit")) {
                        Icon(Icons.Default.Edit, contentDescription = tx("Badlo", "Edit"), tint = palette.textPrimary)
                    }
                    Box {
                        IconButton(onClick = { showMenu = true }, modifier = Modifier.testTag("ledger_more")) {
                            Icon(Icons.Default.MoreVert, contentDescription = tx("Aur", "More"), tint = palette.textPrimary)
                        }
                        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                            DropdownMenuItem(
                                text = { Text(tx("Poori report / statement", "Full report / statement")) },
                                onClick = { showMenu = false; onOpenFullReport() }
                            )
                        }
                    }
                }
            }

            // hero
            item {
                val heroInk = Color(0xFF0E0F12)
                Column(
                    Modifier
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(heroInk)
                        .padding(22.dp)
                        .testTag("ledger_hero")
                ) {
                    val accent = when {
                        owed > 0.5 -> if (supplier) NeoCoral else NeoSun
                        owed < -0.5 -> NeoSky
                        else -> NeoMint
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(accent))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            when {
                                owed > 0.5 -> w.heroOwed
                                owed < -0.5 -> w.heroAdvance
                                else -> w.heroClear
                            },
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.8.sp
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        formatInr(abs(owed)),
                        color = Color.White,
                        fontFamily = NovaDisplayFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 40.sp,
                        modifier = Modifier.testTag("ledger_owed_amount")
                    )
                    Spacer(Modifier.height(6.dp))
                    val facts = buildList {
                        if (owed > 0.5 && pos.openItems.isNotEmpty()) {
                            add(tx("${pos.openItems.size} bill baaki", "${pos.openItems.size} open bills"))
                            val age = pos.oldestOpenAgeDays
                            if (age >= 0) add(tx("sabse purana $age din", "oldest $age days"))
                        }
                        if (pos.lastPaymentMs != null) {
                            add(tx("aakhri jama ", "last payment ") + formatCompactInr(pos.lastPaymentAmount) + " · " + dayFmt.format(Date(pos.lastPaymentMs!!)))
                        }
                        if (isEmpty() && pos.lastClearMs != null) add(tx("saaf hua ", "cleared ") + dayFmt.format(Date(pos.lastClearMs!!)))
                    }
                    if (facts.isNotEmpty()) {
                        Text(facts.joinToString("  ·  "), color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
                    }
                    Spacer(Modifier.height(18.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        HeroAction(Icons.Default.ArrowDownward, w.payIn, NeoMint, "ledger_action_jama") { jamaMode = w.payType }
                        HeroAction(Icons.Default.ArrowUpward, w.credit, NeoCoral, "ledger_action_udhar") { jamaMode = w.creditType }
                        if (onNewBill != null) HeroAction(Icons.AutoMirrored.Filled.ReceiptLong, tx("Naya bill", "New bill"), NeoSun, "ledger_action_bill", onNewBill)
                        if (!supplier && owed > 0.5) {
                            HeroAction(Icons.AutoMirrored.Filled.Send, tx("Yaad dilao", "Remind"), NeoSky, "ledger_action_remind") {
                                InvoicePdfGenerator.shareUdharReminder(
                                    context = context,
                                    party = party,
                                    pendingBills = partyTransactions.filter { it.isPending() },
                                    profile = profile,
                                    language = language,
                                    partyTransactions = partyTransactions,
                                    partyEntries = partyEntries
                                )
                            }
                        }
                        if (party.phone.isNotBlank()) {
                            HeroAction(Icons.Default.Call, tx("Call", "Call"), Color.White, "ledger_action_call") {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${PhoneUtil.normalizeIndian(party.phone)}")))
                                }
                            }
                        }
                    }
                }
            }

            // how to read
            item {
                Row(
                    Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegendDot(NeoCoral, if (supplier) tx("Laal = aapka dena badha", "Red = you owe more") else tx("Laal = unka baaki badha", "Red = they owe more"))
                    LegendDot(NeoMint, tx("Hara = paisa aaya/gaya", "Green = money settled"))
                }
            }

            // open bills
            if (pos.openItems.isNotEmpty() && owed > 0.5) {
                item { SectionLabel(tx("KAUNSA BILL KITNA BAAKI", "WHICH BILL IS STILL OPEN")) }
                items(pos.openItems, key = { "open_" + it.key }) { item ->
                    val days = ((System.currentTimeMillis() - item.dateMs) / LEDGER_DAY).toInt().coerceAtLeast(0)
                    val paidFrac = if (item.original > 0) (1.0 - item.remaining / item.original).toFloat().coerceIn(0f, 1f) else 0f
                    Column(
                        Modifier
                            .padding(horizontal = 16.dp, vertical = 5.dp)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(palette.card)
                            .border(1.dp, palette.border, RoundedCornerShape(18.dp))
                            .neoPressable(enabled = item.txnId != null, scaleTo = 0.98f) { item.txnId?.let(onOpenBillDetail) }
                            .padding(14.dp)
                            .testTag("ledger_open_${item.key}")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    if (item.label == "Purana baaki") tx("Purana baaki", "Old balance") else if (item.label == "Udhar entry") tx("Udhar entry", "Credit entry") else item.label,
                                    color = palette.textPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp
                                )
                                Text(
                                    dateFmt.format(Date(item.dateMs)) + " · " + tx("$days din pehle", "$days days ago") +
                                        if (item.isPartlyPaid) tx(" · kuch jama hua", " · part paid") else "",
                                    color = if (days > 30) neoInk(NeoCoral) else palette.textSecondary,
                                    fontSize = 12.sp
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(formatInr(item.remaining), color = palette.textPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                                if (item.isPartlyPaid) Text(tx("kul ", "of ") + formatInr(item.original), color = palette.textSecondary, fontSize = 11.sp)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)).background(palette.cardMuted)) {
                            Box(Modifier.fillMaxWidth(paidFrac.coerceAtLeast(0.02f)).height(6.dp).clip(RoundedCornerShape(50)).background(NeoMint))
                        }
                    }
                }
            }

            // passbook
            item { SectionLabel(tx("PASSBOOK (naya upar)", "PASSBOOK (newest first)")) }
            if (rowsNewestFirst.isEmpty()) {
                item {
                    Text(
                        tx("Abhi koi len-den nahi. Upar se Jama ya Udhar likho.", "No entries yet. Record a payment or credit above."),
                        color = palette.textSecondary,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                    )
                }
            }
            items(rowsNewestFirst.take(passbookLimit), key = { "row_" + it.id }) { row ->
                val d = row.delta * sign
                val up = d > 0
                val after = row.runningBalance * sign
                val title = when {
                    row.id.startsWith("txn_bill_") -> tx("Bill ", "Bill ") + (row.txnId?.let { billNoById[it] }?.ifBlank { null } ?: "")
                    row.id.startsWith("txn_paid_") -> tx("Bill ke saath jama", "Paid with bill") + (row.txnId?.let { billNoById[it] }?.let { " · $it" } ?: "")
                    row.id.startsWith("entry_") && !up -> w.payInLong
                    row.id.startsWith("entry_") && up -> w.credit
                    row.id == "opening_residual" -> tx("Purana baaki", "Opening balance")
                    else -> row.title
                }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .neoPressable(enabled = row.txnId != null, scaleTo = 0.99f, haptic = false) { row.txnId?.let(onOpenBillDetail) }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .testTag("ledger_row_${row.id}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val tint = if (up) NeoCoral else NeoMint
                    Box(
                        Modifier.size(38.dp).clip(CircleShape).background(tint.copy(alpha = if (palette.isDark) 0.18f else 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(if (up) Icons.Default.Add else Icons.Default.Remove, contentDescription = null, tint = neoInk(tint), modifier = Modifier.size(18.dp))
                    }
                    Column(Modifier.weight(1f)) {
                        Text(title, color = palette.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            dateFmt.format(Date(row.timestampMs)) + (row.subtitle.takeIf { it.isNotBlank() && !row.id.startsWith("txn_") }?.let { " · $it" } ?: ""),
                            color = palette.textSecondary,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text((if (up) "+ " else "− ") + formatInr(abs(d)), color = neoInk(tint), fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                        Text(
                            when {
                                after > 0.5 -> tx("baaki ", "due ") + formatCompactInr(after)
                                after < -0.5 -> tx("adv ", "adv ") + formatCompactInr(-after)
                                else -> tx("saaf", "clear")
                            },
                            color = palette.textSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
                HorizontalDivider(color = palette.border.copy(alpha = 0.45f), modifier = Modifier.padding(start = 66.dp))
            }
            if (rowsNewestFirst.size > passbookLimit) {
                item {
                    TextButton(onClick = { passbookLimit += 60 }, modifier = Modifier.padding(horizontal = 8.dp)) {
                        Text(tx("Aur purane dikhao (${rowsNewestFirst.size - passbookLimit})", "Show older (${rowsNewestFirst.size - passbookLimit})"), color = palette.textPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // sticky bottom: the two things people do most
        Row(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(palette.canvas)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BottomBig(w.payIn, NeoMint, Modifier.weight(1f), "ledger_bottom_jama") { jamaMode = w.payType }
            BottomBig(w.credit, NeoCoral, Modifier.weight(1f), "ledger_bottom_udhar") { jamaMode = w.creditType }
        }
    }

    jamaMode?.let { mode ->
        QuickJamaDialog(
            party = party,
            entryType = mode,
            owedNow = owed,
            oldestOpen = pos.openItems.firstOrNull()?.remaining,
            onSave = { amt, note, date ->
                onRecordEntry(mode, amt, note, date)
                jamaMode = null
            },
            onDismiss = { jamaMode = null }
        )
    }
}

@Composable
private fun HeroAction(icon: ImageVector, label: String, tint: Color, tag: String, onClick: () -> Unit) {
    Column(
        Modifier.width(62.dp).neoPressable(scaleTo = 0.9f, onClick = onClick).testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.size(48.dp).clip(CircleShape).border(1.2.dp, Color.White.copy(alpha = 0.22f), CircleShape).background(Color.White.copy(alpha = 0.06f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(21.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(label, color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun LegendDot(color: Color, text: String) {
    val palette = LocalIbmsPalette.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(5.dp))
        Text(text, color = palette.textSecondary, fontSize = 11.sp)
    }
}

@Composable
private fun SectionLabel(text: String) {
    val palette = LocalIbmsPalette.current
    Text(
        text,
        color = palette.textSecondary,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.8.sp,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 6.dp)
    )
}

@Composable
private fun BottomBig(label: String, tint: Color, modifier: Modifier, tag: String, onClick: () -> Unit) {
    val palette = LocalIbmsPalette.current
    Row(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(if (palette.isDark) tint.copy(alpha = 0.2f) else tint.copy(alpha = 0.16f))
            .border(1.dp, tint.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
            .neoPressable(scaleTo = 0.96f, onClick = onClick)
            .padding(vertical = 15.dp)
            .testTag(tag),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = neoInk(tint), fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
    }
}

/**
 * Record money in one step: amount (with ready chips), optional note, date. Shows what will be left.
 * entryType: PAYMENT_RECEIVED / UDHAR_GIVEN (customer) or PAYMENT_PAID / CREDIT_TAKEN (supplier).
 */
@Composable
fun QuickJamaDialog(
    party: KhataParty,
    entryType: String,
    owedNow: Double,
    oldestOpen: Double?,
    onSave: (amount: Double, note: String, dateMs: Long) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().imePadding(), contentAlignment = Alignment.BottomCenter) {
            QuickJamaContent(party, entryType, owedNow, oldestOpen, onSave, onDismiss)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickJamaContent(
    party: KhataParty,
    entryType: String,
    owedNow: Double,
    oldestOpen: Double?,
    onSave: (amount: Double, note: String, dateMs: Long) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    val supplier = party.partyType == "SUPPLIER"
    val isPayment = entryType == "PAYMENT_RECEIVED" || entryType == "PAYMENT_PAID"
    var amountText by remember(entryType) { mutableStateOf("") }
    var note by remember(entryType) { mutableStateOf("") }
    var dateMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var showCal by remember { mutableStateOf(false) }
    val amount = amountText.toDoubleOrNull() ?: 0.0
    val after = if (isPayment) owedNow - amount else owedNow + amount
    val tint = if (isPayment) NeoMint else NeoCoral

    val chips = remember(owedNow, oldestOpen, isPayment) {
        buildList {
            if (isPayment && owedNow > 0.5) add(tx("Poora ", "Full ") + formatCompactInr(owedNow) to owedNow)
            if (isPayment && oldestOpen != null && oldestOpen > 0.5 && abs(oldestOpen - owedNow) > 0.5) add(tx("Purana bill ", "Oldest bill ") + formatCompactInr(oldestOpen) to oldestOpen)
            listOf(500.0, 1000.0, 2000.0, 5000.0).forEach { add(formatCompactInr(it) to it) }
        }
    }

    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            .background(palette.card)
            .navigationBarsPadding()
            .padding(20.dp)
            .testTag("quick_jama_sheet"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(Modifier.align(Alignment.CenterHorizontally).width(40.dp).height(4.dp).clip(RoundedCornerShape(50)).background(palette.border))
        Row(verticalAlignment = Alignment.CenterVertically) {
            NeoAvatar(party.name, size = 40.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    when (entryType) {
                        "PAYMENT_RECEIVED" -> tx("Paisa mila", "Payment received")
                        "PAYMENT_PAID" -> tx("Paisa diya", "Payment made")
                        "CREDIT_TAKEN" -> tx("Udhar liya (maal/paisa)", "Credit taken")
                        else -> tx("Udhar diya", "Credit given")
                    },
                    color = neoInk(tint),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                )
                Text(party.name, color = palette.textSecondary, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        OutlinedTextField(
            value = amountText,
            onValueChange = { raw -> amountText = raw.filter { it.isDigit() || it == '.' }.take(10) },
            singleLine = true,
            label = { Text(tx("Kitne rupaye", "Amount (₹)")) },
            prefix = { Text("₹ ") },
            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = palette.textPrimary),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth().testTag("quick_jama_amount")
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(chips) { (label, value) ->
                val on = abs(amount - value) < 0.01
                Text(
                    label,
                    color = if (on) NeoOnSun else palette.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (on) NeoSun else palette.cardMuted)
                        .border(1.dp, if (on) NeoSun else palette.border, RoundedCornerShape(50))
                        .neoPressable(scaleTo = 0.94f) {
                            amountText = if (value % 1.0 == 0.0) value.roundToLong().toString() else String.format(Locale.US, "%.2f", value)
                        }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
        OutlinedTextField(
            value = note,
            onValueChange = { note = it.take(80) },
            singleLine = true,
            label = { Text(tx("Note (zaroori nahi) — jaise UPI, cash, cheque", "Note (optional) — e.g. UPI, cash, cheque")) },
            modifier = Modifier.fillMaxWidth().testTag("quick_jama_note")
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val today = isSameDay(dateMs, System.currentTimeMillis())
            val yesterday = isSameDay(dateMs, System.currentTimeMillis() - LEDGER_DAY)
            DateChip(tx("Aaj", "Today"), today) { dateMs = System.currentTimeMillis() }
            DateChip(tx("Kal", "Yesterday"), yesterday) { dateMs = System.currentTimeMillis() - LEDGER_DAY }
            DateChip(
                if (!today && !yesterday) SimpleDateFormat("dd MMM", Locale("en", "IN")).format(Date(dateMs)) else tx("Tarikh", "Date"),
                !today && !yesterday,
                icon = Icons.Default.CalendarMonth
            ) { showCal = true }
        }
        // what will be left
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(palette.cardMuted).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(tx("Abhi", "Now"), color = palette.textSecondary, fontSize = 11.sp)
                Text(balanceText(owedNow, supplier), color = palette.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Text("→", color = palette.textSecondary, fontSize = 18.sp, modifier = Modifier.padding(horizontal = 8.dp))
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                Text(tx("Iske baad", "After this"), color = palette.textSecondary, fontSize = 11.sp)
                Text(balanceText(after, supplier), color = neoInk(if (abs(after) < 0.5) NeoMint else tint), fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, modifier = Modifier.testTag("quick_jama_after"))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                tx("Rehne do", "Cancel"),
                color = palette.textSecondary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .neoPressable(onClick = onDismiss)
                    .padding(horizontal = 18.dp, vertical = 16.dp)
            )
            Row(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (amount > 0.0) palette.textPrimary else palette.border)
                    .neoPressable(enabled = amount > 0.0, scaleTo = 0.97f) { onSave(amount, note.trim(), dateMs) }
                    .padding(vertical = 16.dp)
                    .testTag("quick_jama_save"),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    if (amount > 0.0) tx("Save karo ", "Save ") + formatInr(amount) else tx("Rakam likho", "Enter amount"),
                    color = palette.canvas,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp
                )
            }
        }
    }

    if (showCal) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = dateMs,
            selectableDates = object : androidx.compose.material3.SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis <= System.currentTimeMillis()
            }
        )
        DatePickerDialog(
            onDismissRequest = { showCal = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { picked ->
                        val keep = Calendar.getInstance()
                        val c = Calendar.getInstance().apply {
                            timeInMillis = picked
                            set(Calendar.HOUR_OF_DAY, keep.get(Calendar.HOUR_OF_DAY))
                            set(Calendar.MINUTE, keep.get(Calendar.MINUTE))
                        }
                        dateMs = c.timeInMillis.coerceAtMost(System.currentTimeMillis())
                    }
                    showCal = false
                }) { Text(tx("Theek", "OK"), fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showCal = false }) { Text(tx("Rehne do", "Cancel")) } }
        ) { DatePicker(state = state) }
    }
}

private fun balanceText(owed: Double, supplier: Boolean): String = when {
    owed > 0.5 -> (if (supplier) tx("dena ", "to pay ") else tx("lena ", "to get ")) + formatInr(owed)
    owed < -0.5 -> tx("advance ", "advance ") + formatInr(-owed)
    else -> tx("saaf ₹0", "settled ₹0")
}

private fun isSameDay(a: Long, b: Long): Boolean {
    val ca = Calendar.getInstance().apply { timeInMillis = a }
    val cb = Calendar.getInstance().apply { timeInMillis = b }
    return ca.get(Calendar.YEAR) == cb.get(Calendar.YEAR) && ca.get(Calendar.DAY_OF_YEAR) == cb.get(Calendar.DAY_OF_YEAR)
}

@Composable
private fun DateChip(label: String, selected: Boolean, icon: ImageVector? = null, onClick: () -> Unit) {
    val palette = LocalIbmsPalette.current
    Row(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) palette.textPrimary else palette.cardMuted)
            .neoPressable(scaleTo = 0.94f, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = if (selected) palette.canvas else palette.textPrimary, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(5.dp))
        }
        Text(label, color = if (selected) palette.canvas else palette.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}
