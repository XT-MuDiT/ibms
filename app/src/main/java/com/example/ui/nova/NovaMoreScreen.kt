package com.example.ui.nova

import com.example.ui.util.tx
import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppLanguage
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.ui.neo.NeoAvatar
import com.example.ui.neo.NeoHeroCard
import com.example.ui.neo.NeoIconTile
import com.example.ui.neo.NeoOverline
import com.example.ui.neo.NeoSegmented
import com.example.ui.neo.neoPressable
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.NeoCoral
import com.example.ui.theme.NeoMint
import com.example.ui.theme.NeoOnSun
import com.example.ui.theme.NeoSky
import com.example.ui.theme.NeoSun
import com.example.ui.theme.NeoSunInk
import com.example.ui.theme.NeoViolet
import com.example.ui.theme.isIbmsDarkTheme
import com.example.ui.theme.NovaBodyFamily
import com.example.ui.theme.NovaDisplayFamily

/**
 * The new "More" tab (replaces the settings hub as the landing page of the last tab).
 * Quick things (profile, dark mode, language) are on top, every module has a row below,
 * and "Advanced settings" opens the old hub for the rest (notifications, training mode, reset, delete account).
 */
@Composable
fun NovaMoreScreen(
    shopName: String,
    shopInitials: String,
    operatorLabel: String,
    isOwner: Boolean,
    isDark: Boolean,
    language: AppLanguage,
    onToggleDark: (Boolean) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onOpenProfile: () -> Unit,
    onOpenStock: () -> Unit,
    onOpenCustomers: () -> Unit,
    onOpenSuppliers: () -> Unit,
    onOpenCashbook: () -> Unit,
    onOpenReports: () -> Unit,
    onOpenUnitTemplates: () -> Unit,
    onOpenShopDocuments: () -> Unit,
    onOpenPaymentCollections: () -> Unit,
    onOpenCouponCounter: () -> Unit,
    onOpenStockExchange: () -> Unit,
    onOpenReturnNotes: () -> Unit,
    onOpenFinanceVault: () -> Unit,
    onOpenAiAssistant: () -> Unit,
    onExportDesktopConsole: () -> Unit,
    onOpenChangePin: () -> Unit,
    onSwitchOperator: () -> Unit,
    onSignOut: () -> Unit,
    onOpenAdvanced: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = novaStringsFor(language)
    val palette = LocalIbmsPalette.current
    var confirmSignOut by remember { mutableStateOf(false) }

    val business = buildList<MoreRow> {
        add(MoreRow(R.drawable.ic_nova_box, s.fStock, onOpenStock))
        add(MoreRow(R.drawable.ic_nova_users, s.fCustomers, onOpenCustomers))
        add(MoreRow(R.drawable.ic_nova_truck, s.fSuppliers, onOpenSuppliers))
        add(MoreRow(R.drawable.ic_nova_book, s.fCashbook, onOpenCashbook))
        add(MoreRow(R.drawable.ic_nova_chart, s.fReports, onOpenReports))
        add(MoreRow(R.drawable.ic_nova_list, s.fTemplates, onOpenUnitTemplates))
        if (isOwner) add(MoreRow(R.drawable.ic_nova_file, s.fDocuments, onOpenShopDocuments))
    }
    val tools = buildList<MoreRow> {
        add(MoreRow(R.drawable.ic_nova_qr, s.fUpi, onOpenPaymentCollections))
        add(MoreRow(R.drawable.ic_nova_gift, s.fCoupons, onOpenCouponCounter))
        add(MoreRow(R.drawable.ic_nova_exchange, s.fExchange, onOpenStockExchange))
        add(MoreRow(R.drawable.ic_nova_undo, s.fReturns, onOpenReturnNotes))
        add(MoreRow(R.drawable.ic_nova_spark, s.fAi, onOpenAiAssistant))
        if (isOwner) add(MoreRow(R.drawable.ic_nova_lock, s.fVault, onOpenFinanceVault))
        if (isOwner) add(MoreRow(R.drawable.ic_nova_desk, s.fConsole, onExportDesktopConsole))
    }
    val account = buildList<MoreRow> {
        if (isOwner) add(MoreRow(R.drawable.ic_nova_shield, s.changePin, onOpenChangePin))
        add(MoreRow(R.drawable.ic_nova_person, s.switchOperator, onSwitchOperator))
        add(MoreRow(R.drawable.ic_nova_close, s.signOut, { confirmSignOut = true }, danger = true))
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(14.dp))
        Text(
            text = s.moreTitle,
            color = palette.textPrimary,
            fontFamily = NovaDisplayFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 32.sp,
            modifier = Modifier.novaRise(0)
        )
        Spacer(Modifier.height(16.dp))

        // ---- Profile ----
        NeoHeroCard(modifier = Modifier.fillMaxWidth().novaRise(1), onClick = onOpenProfile) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                NeoAvatar(shopName.ifBlank { shopInitials }, size = 64.dp, ring = NeoSun)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    NeoOverline(operatorLabel, color = NeoSun)
                    Text(
                        shopName,
                        color = Color(0xFFF6F4EF),
                        fontFamily = NovaDisplayFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 21.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        if (isOwner) tx("Owner  \u2022  profile dekho / badlo", "Owner  \u2022  view / edit profile") else tx("Staff  \u2022  profile dekho", "Staff  \u2022  view profile"),
                        color = Color(0xFFB9B6AD),
                        fontFamily = NovaBodyFamily,
                        fontSize = 12.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(painterResource(R.drawable.ic_nova_chev), null, tint = NeoSun, modifier = Modifier.size(18.dp))
            }
        }

        Spacer(Modifier.height(14.dp))

        // ---- Look and language ----
        NovaCard(modifier = Modifier.fillMaxWidth().novaRise(2)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    IconChip(if (isDark) R.drawable.ic_nova_moon else R.drawable.ic_nova_sun)
                    Text(s.darkMode, color = palette.textPrimary, fontFamily = NovaBodyFamily, fontWeight = FontWeight.Medium, fontSize = 16.sp)
                }
                NovaSwitch(checked = isDark, onChange = onToggleDark)
            }
            Spacer(Modifier.height(16.dp))
            Text(s.languageLabel, color = palette.textSecondary, fontFamily = NovaBodyFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            val langs = AppLanguage.entries.toList()
            NeoSegmented(
                options = langs.map { it.label },
                selectedIndex = langs.indexOf(language).coerceAtLeast(0),
                onSelect = { onSelectLanguage(langs[it]) }
            )
        }

        Spacer(Modifier.height(22.dp))
        MoreGroup(s.groupBusiness, business, NeoSun, Modifier.novaRise(3))
        Spacer(Modifier.height(18.dp))
        MoreGroup(s.groupTools, tools, NeoViolet, Modifier.novaRise(4))
        Spacer(Modifier.height(18.dp))
        MoreGroup(s.groupAccount, account, NeoSky, Modifier.novaRise(5))
        Spacer(Modifier.height(18.dp))

        // ---- Advanced (the old settings hub) ----
        NovaCard(modifier = Modifier.fillMaxWidth().novaRise(6), onClick = onOpenAdvanced) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                IconChip(R.drawable.ic_nova_shield)
                Column(modifier = Modifier.weight(1f)) {
                    Text(s.advanced, color = palette.textPrimary, fontFamily = NovaBodyFamily, fontWeight = FontWeight.SemiBold, fontSize = 15.5.sp)
                    Text(s.advancedSub, color = palette.textSecondary, fontFamily = NovaBodyFamily, fontSize = 12.5.sp)
                }
                Icon(painterResource(R.drawable.ic_nova_chev), null, tint = palette.textSecondary, modifier = Modifier.size(18.dp))
            }
        }

        // Room for the floating bottom bar.
        Spacer(Modifier.height(130.dp))
    }

    if (confirmSignOut) {
        AlertDialog(
            onDismissRequest = { confirmSignOut = false },
            containerColor = palette.card,
            title = { Text(s.signOutTitle, color = palette.textPrimary, fontFamily = NovaDisplayFamily, fontWeight = FontWeight.Bold) },
            text = { Text(s.signOutBody, color = palette.textSecondary, fontFamily = NovaBodyFamily) },
            confirmButton = {
                TextButton(onClick = {
                    confirmSignOut = false
                    onSignOut()
                }) { Text(s.signOut, color = palette.accentRose, fontFamily = NovaBodyFamily, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { confirmSignOut = false }) {
                    Text(s.cancel, color = palette.textPrimary, fontFamily = NovaBodyFamily)
                }
            }
        )
    }
}

private data class MoreRow(
    @DrawableRes val icon: Int,
    val label: String,
    val onClick: () -> Unit,
    val danger: Boolean = false
)

@Composable
private fun IconChip(@DrawableRes icon: Int) {
    NeoIconTile(icon = icon, tint = if (isIbmsDarkTheme) NeoSun else NeoSunInk, size = 42.dp)
}

/** Rows in one group rotate through a few signal colours so the list has rhythm; the sun is darkened on paper. */
private fun rowTint(base: Color, index: Int): Color {
    val cycle = listOf(base, NeoMint, NeoViolet, NeoSky, NeoCoral, NeoSun)
    return cycle[index % cycle.size]
}

@Composable
private fun MoreGroup(title: String, rows: List<MoreRow>, groupTint: Color, modifier: Modifier = Modifier) {
    val palette = LocalIbmsPalette.current
    Column(modifier = modifier.fillMaxWidth()) {
        NeoOverline(title, modifier = Modifier.padding(start = 6.dp, bottom = 10.dp))
        NovaCard(modifier = Modifier.fillMaxWidth(), padding = 0.dp) {
            rows.forEachIndexed { i, row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .neoPressable(scaleTo = 0.985f, onClick = row.onClick)
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    NeoIconTile(
                        icon = row.icon,
                        tint = if (row.danger) NeoCoral else rowTint(groupTint, i),
                        size = 42.dp
                    )
                    Text(
                        text = row.label,
                        color = if (row.danger) palette.accentRose else palette.textPrimary,
                        fontFamily = NovaBodyFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(painterResource(R.drawable.ic_nova_chev), null, tint = palette.textSecondary, modifier = Modifier.size(18.dp))
                }
                if (i < rows.lastIndex) {
                    Box(Modifier.fillMaxWidth().padding(start = 70.dp).height(1.dp).background(palette.border.copy(alpha = 0.7f)))
                }
            }
        }
    }
}

/** A pill switch whose thumb springs across; reads as a switch to TalkBack. */
@Composable
private fun NovaSwitch(checked: Boolean, onChange: (Boolean) -> Unit) {
    val palette = LocalIbmsPalette.current
    val thumbX by animateDpAsState(
        targetValue = if (checked) 24.dp else 2.dp,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 500f),
        label = "nova_switch_thumb"
    )
    val track by animateColorAsState(
        targetValue = if (checked) NeoSun else palette.cardMuted,
        label = "nova_switch_track"
    )
    Box(
        modifier = Modifier
            .size(width = 52.dp, height = 30.dp)
            .clip(CircleShape)
            .background(track)
            .border(1.dp, palette.border, CircleShape)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onChange)
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbX, y = 2.dp)
                .size(26.dp)
                .clip(CircleShape)
                .background(if (checked) NeoOnSun else palette.textSecondary)
        )
    }
}

/** Equal-width choices with a saffron thumb that slides under the selected one. */
@Composable
private fun <T> NovaSegmented(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit
) {
    val palette = LocalIbmsPalette.current
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(palette.cardMuted)
            .padding(4.dp)
    ) {
        val slot = maxWidth / options.size
        val index = options.indexOf(selected).coerceAtLeast(0)
        val thumbX by animateDpAsState(
            targetValue = slot * index,
            animationSpec = spring(dampingRatio = 0.75f, stiffness = 450f),
            label = "nova_segment_thumb"
        )
        Box(
            modifier = Modifier
                .offset(x = thumbX)
                .width(slot)
                .fillMaxHeight()
                .clip(RoundedCornerShape(12.dp))
                .background(NovaSaffron)
        )
        Row(modifier = Modifier.fillMaxSize()) {
            options.forEach { option ->
                val on = option == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.RadioButton,
                            onClick = { onSelect(option) }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label(option),
                        color = if (on) NovaInk else palette.textSecondary,
                        fontFamily = NovaBodyFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
