package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.BusinessTransaction
import com.example.data.model.KhataParty
import com.example.data.model.Product
import com.example.R
import com.example.ui.theme.AuroraAmber
import com.example.ui.theme.AuroraBlue
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.AuroraEmerald
import com.example.ui.theme.AuroraPink
import com.example.ui.theme.AuroraPurple
import com.example.ui.theme.CredMonoMediumStyle
import com.example.ui.theme.CredOverlineStyle
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.util.formatCompactInr
import com.example.ui.util.formatDateShort
import kotlinx.coroutines.delay

enum class MainTab(
    val label: String,
    val icon: ImageVector,
    val tag: String
) {
    HOME("Home", Icons.Default.Home, "nav_tab_home"),
    INSIGHTS("Insights", Icons.Default.Insights, "nav_tab_insights"),
    STAFF("Staff", Icons.Default.Groups, "nav_tab_staff"),
    SETTINGS("Settings", Icons.Default.Settings, "nav_tab_settings")
}

enum class QuickNavDestination(
    val key: String,
    val label: String,
    val icon: ImageVector,
    val accent: Color,
    val requiresBoss: Boolean = false
) {
    INSIGHTS("INSIGHTS", "Insights", Icons.Default.Insights, AuroraBlue),
    STAFF("STAFF", "Staff", Icons.Default.Groups, AuroraPink, requiresBoss = true),
    SETTINGS("SETTINGS", "Settings", Icons.Default.Settings, AuroraEmerald),
    STOCK("STOCK", "Stock", Icons.Default.Inventory2, AuroraPurple),
    SALES("SALES", "Sales", Icons.Default.PointOfSale, AuroraEmerald),
    PURCHASE("PURCHASE", "Purchase", Icons.Default.AddShoppingCart, AuroraBlue),
    CUSTOMERS("CUSTOMERS", "Customers", Icons.Default.Person, AuroraCyan),
    SUPPLIERS("SUPPLIERS", "Suppliers", Icons.Default.LocalShipping, AuroraPink),
    CASHBOOK("CASHBOOK", "Cashbook", Icons.Default.AccountBalanceWallet, AuroraAmber),
    REPORTS("REPORTS", "Reports", Icons.Default.Assessment, AuroraBlue),
    BILLS("BILLS", "Bills", Icons.Default.History, AuroraPurple),
    UPI_PAYMENTS("UPI_PAYMENTS", "UPI QR", Icons.Default.QrCode2, AuroraEmerald),
    COUPON_COUNTER("COUPON_COUNTER", "Coupons", Icons.Default.ConfirmationNumber, AuroraAmber),
    EXCHANGE("EXCHANGE", "Exchange", Icons.Default.SwapHoriz, AuroraAmber),
    RETURNS("RETURNS", "Returns", Icons.AutoMirrored.Filled.ReceiptLong, AuroraPink),
    VAULT("VAULT", "Bank Vault", Icons.Default.AccountBalance, AuroraCyan, requiresBoss = true),
    AI_CHAT("AI_CHAT", "AI Advisor", Icons.Default.AutoAwesome, AuroraPurple);

    companion object {
        val DEFAULT_SLOTS = listOf(INSIGHTS, STAFF, SETTINGS)

        fun resolveSlots(keys: List<String>, showStaff: Boolean): List<QuickNavDestination> {
            val picked = keys.mapNotNull { k -> entries.firstOrNull { it.key == k } }
                .filter { showStaff || !it.requiresBoss }
                .distinct()
                .take(3)
                .toMutableList()
            val fallbacks = listOf(INSIGHTS, SETTINGS, STOCK, SALES, CUSTOMERS, STAFF)
                .filter { showStaff || !it.requiresBoss }
            for (fb in fallbacks) {
                if (picked.size >= 3) break
                if (fb !in picked) picked.add(fb)
            }
            return picked.take(3)
        }
    }
}

/**
 * Sleek Executive Top Bar:
 * Left = Profile Avatar Button (Purple -> Pink -> Blue gradient ring)
 * Center = Frosted Global Search Pill ("Search stock, bills, parties...")
 * Right = Bill History + Light/Dark Toggle + optional Settings shortcut when unpinned from Bottom Nav
 */
@Composable
fun AuroraTopSearchBar(
    shopInitials: String,
    isDark: Boolean,
    showSettingsShortcut: Boolean = false,
    onOpenProfile: () -> Unit,
    onOpenGlobalSearch: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit = {},
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    Surface(
        color = palette.navBarBg,
        shadowElevation = if (isDark) 0.dp else 4.dp,
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // LEFT: Profile Avatar Button
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(palette.mintInk, palette.goldAccent, palette.accentBlue))
                        )
                        .clickable(onClick = onOpenProfile)
                        .padding(2.dp)
                        .testTag("topbar_profile_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(palette.card),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = shopInitials.ifBlank { "IB" }.take(2).uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Black,
                            color = palette.mintInk
                        )
                    }
                }

                // CENTER: Global Search Pill
                Surface(
                    onClick = onOpenGlobalSearch,
                    color = palette.cardMuted,
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("topbar_global_search")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = palette.accentPurple,
                            modifier = Modifier.size(19.dp)
                        )
                        Text(
                            text = "Search stock, bills, parties...",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = palette.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // RIGHT 1: Light/Dark Mode Toggle
                Surface(
                    onClick = onToggleTheme,
                    color = palette.cardMuted,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(40.dp)
                        .testTag("topbar_theme_toggle")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = if (isDark) "Switch to Light Mode" else "Switch to Dark Mode",
                            tint = if (isDark) palette.accentAmber else palette.accentPurple,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                // RIGHT 2: Bill History Button
                Surface(
                    onClick = onOpenHistory,
                    color = palette.cardMuted,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(40.dp)
                        .testTag("topbar_bill_history_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = "Bill History",
                            tint = palette.accentBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                if (showSettingsShortcut) {
                    Surface(
                        onClick = onOpenSettings,
                        color = palette.cardMuted,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(40.dp)
                            .testTag("topbar_settings_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Open Settings",
                                tint = palette.accentEmerald,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = palette.border.copy(alpha = 0.7f), thickness = 0.8.dp)
        }
    }
}

/**
 * Floating Translucent Glass Bottom Navigation Bar with:
 * - Home always pinned on Left + 3 customizable favorite modules around the Center `+` Orb
 * - Center Elevated Animated `+` Orb (rotates 0° -> 45° with Purple->Pink->Blue aura)
 * - Strict `navigationBarsPadding()` compliance & 48dp minimum touch targets.
 */
@Composable
fun AuroraFloatingBottomNav(
    activeTab: MainTab,
    isPlusMenuOpen: Boolean,
    showStaffTab: Boolean,
    customSlotKeys: List<String> = QuickNavDestination.DEFAULT_SLOTS.map { it.key },
    onSelectTab: (MainTab) -> Unit,
    onSelectQuickNav: (QuickNavDestination) -> Unit = {},
    onTogglePlusMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    val haptic = LocalHapticFeedback.current
    val slots = remember(customSlotKeys, showStaffTab) {
        QuickNavDestination.resolveSlots(customSlotKeys, showStaffTab)
    }
    val plusRotation by animateFloatAsState(
        targetValue = if (isPlusMenuOpen) 45f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "plus_orb_rotation"
    )
    val plusScale by animateFloatAsState(
        targetValue = if (isPlusMenuOpen) 1.08f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "plus_orb_scale"
    )

    fun isDestSelected(dest: QuickNavDestination): Boolean {
        if (isPlusMenuOpen) return false
        return when (dest) {
            QuickNavDestination.INSIGHTS -> activeTab == MainTab.INSIGHTS
            QuickNavDestination.STAFF -> activeTab == MainTab.STAFF
            QuickNavDestination.SETTINGS -> activeTab == MainTab.SETTINGS
            else -> false
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Floating Frosted Pill Container
        Surface(
            color = palette.navBarBg,
            shape = RoundedCornerShape(28.dp),
            shadowElevation = if (palette.isDark) 10.dp else 14.dp,
            border = BorderStroke(
                1.dp,
                Brush.horizontalGradient(
                    listOf(
                        palette.mintInk.copy(alpha = if (palette.isDark) 0.40f else 0.24f),
                        palette.goldAccent.copy(alpha = if (palette.isDark) 0.32f else 0.20f),
                        palette.mintInk.copy(alpha = if (palette.isDark) 0.40f else 0.24f)
                    )
                )
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Slot 1: Home (Always pinned)
                AuroraExpandingNavPill(
                    label = MainTab.HOME.label,
                    icon = MainTab.HOME.icon,
                    tag = MainTab.HOME.tag,
                    selected = activeTab == MainTab.HOME && !isPlusMenuOpen,
                    accentColor = palette.accentPurple,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectTab(MainTab.HOME)
                    }
                )
                // Slot 2: Custom Favorite #1
                slots.getOrNull(0)?.let { dest ->
                    AuroraExpandingNavPill(
                        label = dest.label,
                        icon = dest.icon,
                        tag = "nav_custom_${dest.key.lowercase()}",
                        selected = isDestSelected(dest),
                        accentColor = dest.accent,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectQuickNav(dest)
                        }
                    )
                }

                // Center Spacer reserved for elevated '+' orb
                Spacer(Modifier.width(62.dp))

                // Slot 3: Custom Favorite #2
                slots.getOrNull(1)?.let { dest ->
                    AuroraExpandingNavPill(
                        label = dest.label,
                        icon = dest.icon,
                        tag = "nav_custom_${dest.key.lowercase()}",
                        selected = isDestSelected(dest),
                        accentColor = dest.accent,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectQuickNav(dest)
                        }
                    )
                }

                // Slot 4: Custom Favorite #3
                slots.getOrNull(2)?.let { dest ->
                    AuroraExpandingNavPill(
                        label = dest.label,
                        icon = dest.icon,
                        tag = "nav_custom_${dest.key.lowercase()}",
                        selected = isDestSelected(dest),
                        accentColor = dest.accent,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectQuickNav(dest)
                        }
                    )
                }
            }
        }

        // Elevated Center Animated `+` Orb
        Surface(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onTogglePlusMenu()
            },
            shape = CircleShape,
            shadowElevation = 14.dp,
            border = BorderStroke(2.5.dp, palette.card),
            color = Color.Transparent,
            modifier = Modifier
                .offset(y = (-14).dp)
                .size(62.dp)
                .scale(plusScale)
                .testTag("nav_center_plus_button")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            if (isPlusMenuOpen) {
                                listOf(palette.goldAccent, Color(0xFF0E7490))
                            } else {
                                listOf(palette.accentPurple, Color(0xFF0A6E56), palette.goldAccent.copy(alpha = 0.88f))
                            }
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Quick Purchase or Sale",
                    tint = Color.White,
                    modifier = Modifier
                        .size(30.dp)
                        .rotate(plusRotation)
                )
            }
        }
    }
}

@Composable
fun AuroraSideNavRail(
    shopInitials: String,
    activeTab: MainTab,
    isPlusMenuOpen: Boolean,
    showStaffTab: Boolean,
    onSelectTab: (MainTab) -> Unit,
    onTogglePlusMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    val haptic = LocalHapticFeedback.current
    val tabs = remember(showStaffTab) {
        buildList {
            add(MainTab.HOME to AuroraPurple)
            add(MainTab.INSIGHTS to AuroraBlue)
            if (showStaffTab) add(MainTab.STAFF to AuroraPink)
            add(MainTab.SETTINGS to AuroraEmerald)
        }
    }

    Surface(
        color = palette.navBarBg,
        shadowElevation = if (palette.isDark) 4.dp else 8.dp,
        border = BorderStroke(1.dp, palette.navBarBorder),
        modifier = modifier
            .width(88.dp)
            .fillMaxHeight()
            .testTag("aurora_side_nav_rail")
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(palette.accentPurple, palette.goldAccent))),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = shopInitials,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            }

            Surface(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onTogglePlusMenu()
                },
                shape = RoundedCornerShape(18.dp),
                color = Color.Transparent,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .size(56.dp)
                    .testTag("nav_rail_plus_button")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.linearGradient(listOf(palette.accentPurple, Color(0xFF0A6E56)))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Quick Bill",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            tabs.forEach { (tab, accent) ->
                val selected = activeTab == tab && !isPlusMenuOpen
                Surface(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectTab(tab)
                    },
                    color = if (selected) accent.copy(alpha = if (palette.isDark) 0.24f else 0.14f) else Color.Transparent,
                    shape = RoundedCornerShape(16.dp),
                    border = if (selected) BorderStroke(1.dp, accent.copy(alpha = 0.45f)) else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("${tab.tag}_rail")
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = if (selected) accent else palette.textSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                            color = if (selected) accent else palette.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuroraExpandingNavPill(
    label: String,
    icon: ImageVector,
    tag: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit
) {
    val palette = LocalIbmsPalette.current
    val bgColor by animateColorAsState(
        targetValue = if (selected) accentColor.copy(alpha = if (palette.isDark) 0.28f else 0.16f) else Color.Transparent,
        animationSpec = tween(220),
        label = "nav_pill_bg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) accentColor else palette.textSecondary,
        animationSpec = tween(220),
        label = "nav_pill_content"
    )

    Surface(
        onClick = onClick,
        color = bgColor,
        shape = RoundedCornerShape(999.dp),
        border = if (selected) BorderStroke(1.25.dp, accentColor.copy(alpha = if (palette.isDark) 0.55f else 0.42f)) else null,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .height(48.dp)
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = if (selected) 13.dp else 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(21.dp)
            )
            if (selected) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = contentColor,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun BottomNavCustomizerDialog(
    currentSlotKeys: List<String>,
    showStaffOption: Boolean,
    onSaveSlots: (List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalIbmsPalette.current
    val candidates = remember(showStaffOption) {
        QuickNavDestination.entries.filter { showStaffOption || !it.requiresBoss }
    }
    var pickedKeys by remember(currentSlotKeys, showStaffOption) {
        mutableStateOf(
            QuickNavDestination.resolveSlots(currentSlotKeys, showStaffOption).map { it.key }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.card,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Tune, contentDescription = null, tint = palette.accentPurple)
                Text(
                    text = "Customize Bottom Bar",
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.textPrimary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Home + the center '+' Orb stay pinned. Pick up to 3 modules you use most:",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )

                // Live Preview Strip
                Surface(
                    color = palette.cardMuted,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val preview = QuickNavDestination.resolveSlots(pickedKeys, showStaffOption)
                        Text("Home", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = palette.accentPurple)
                        preview.getOrNull(0)?.let {
                            Text(it.label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = it.accent)
                        }
                        Surface(color = palette.accentPurple, shape = CircleShape, modifier = Modifier.size(22.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                        }
                        preview.getOrNull(1)?.let {
                            Text(it.label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = it.accent)
                        }
                        preview.getOrNull(2)?.let {
                            Text(it.label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = it.accent)
                        }
                    }
                }

                // Reorder Picked Slots Strip (< / > 48dp touch targets)
                val resolvedOrdered = QuickNavDestination.resolveSlots(pickedKeys, showStaffOption)
                if (resolvedOrdered.size > 1) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "ARRANGE ORDER (SLOT 1 -> 3):",
                            style = CredOverlineStyle.copy(fontSize = 8.5.sp),
                            color = palette.textSecondary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            resolvedOrdered.forEachIndexed { idx, dest ->
                                Surface(
                                    color = dest.accent.copy(alpha = if (palette.isDark) 0.16f else 0.09f),
                                    border = BorderStroke(1.dp, dest.accent.copy(alpha = 0.4f)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        IconButton(
                                            onClick = {
                                                if (idx > 0) {
                                                    val mut = resolvedOrdered.map { it.key }.toMutableList()
                                                    val tmp = mut[idx - 1]
                                                    mut[idx - 1] = mut[idx]
                                                    mut[idx] = tmp
                                                    pickedKeys = mut
                                                }
                                            },
                                            enabled = idx > 0,
                                            modifier = Modifier.testTag("custom_nav_move_left_$idx")
                                        ) {
                                            Icon(
                                                Icons.Default.ChevronLeft,
                                                contentDescription = "Move Left",
                                                tint = if (idx > 0) palette.textPrimary else palette.textSecondary.copy(alpha = 0.3f),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Text(
                                            text = dest.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = dest.accent,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f),
                                            textAlign = TextAlign.Center
                                        )
                                        IconButton(
                                            onClick = {
                                                if (idx < resolvedOrdered.lastIndex) {
                                                    val mut = resolvedOrdered.map { it.key }.toMutableList()
                                                    val tmp = mut[idx + 1]
                                                    mut[idx + 1] = mut[idx]
                                                    mut[idx] = tmp
                                                    pickedKeys = mut
                                                }
                                            },
                                            enabled = idx < resolvedOrdered.lastIndex,
                                            modifier = Modifier.testTag("custom_nav_move_right_$idx")
                                        ) {
                                            Icon(
                                                Icons.Default.ChevronRight,
                                                contentDescription = "Move Right",
                                                tint = if (idx < resolvedOrdered.lastIndex) palette.textPrimary else palette.textSecondary.copy(alpha = 0.3f),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 2-Column Grid using chunked Rows (never FlowRow!)
                candidates.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { dest ->
                            val selected = dest.key in pickedKeys
                            Surface(
                                onClick = {
                                    pickedKeys = if (selected) {
                                        if (pickedKeys.size > 1) pickedKeys - dest.key else pickedKeys
                                    } else {
                                        if (pickedKeys.size >= 3) {
                                            pickedKeys.drop(1) + dest.key
                                        } else {
                                            pickedKeys + dest.key
                                        }
                                    }
                                },
                                color = if (selected) dest.accent.copy(alpha = if (palette.isDark) 0.24f else 0.14f) else palette.cardMuted,
                                border = BorderStroke(1.dp, if (selected) dest.accent else palette.border),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("custom_nav_opt_${dest.key.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = dest.icon,
                                        contentDescription = dest.label,
                                        tint = if (selected) dest.accent else palette.textSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = dest.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                        color = if (selected) palette.textPrimary else palette.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (selected) {
                                        Icon(
                                            Icons.Default.Check,
                                            contentDescription = "Selected",
                                            tint = dest.accent,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val resolved = QuickNavDestination.resolveSlots(pickedKeys, showStaffOption).map { it.key }
                    onSaveSlots(resolved)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = palette.accentPurple, contentColor = Color.White),
                modifier = Modifier.testTag("custom_nav_save_btn")
            ) {
                Text("Save Bar (${pickedKeys.size}/3)", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(
                    onClick = {
                        pickedKeys = QuickNavDestination.DEFAULT_SLOTS
                            .filter { showStaffOption || !it.requiresBoss }
                            .map { it.key }
                    }
                ) {
                    Text("Reset", color = palette.textSecondary)
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        }
    )
}

/**
 * Animated Action Launcher Overlay triggered from the Center `+` Orb.
 * Shows twin vibrant cards for New Purchase & New Sale + quick micro-chips for Add Stock & Cash Entry.
 */
@Composable
fun PlusActionLauncherOverlay(
    visible: Boolean,
    canPurchase: Boolean,
    canSale: Boolean,
    canStock: Boolean,
    canCashbook: Boolean,
    onDismiss: () -> Unit,
    onOpenPurchase: () -> Unit,
    onOpenSale: () -> Unit,
    onOpenAddStock: () -> Unit,
    onOpenCashbook: () -> Unit
) {
    val palette = LocalIbmsPalette.current
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)),
        exit = fadeOut(tween(160))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = if (palette.isDark) 0.68f else 0.45f))
                .clickable(onClick = onDismiss)
                .testTag("plus_action_launcher_backdrop"),
            contentAlignment = Alignment.BottomCenter
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = slideInVertically(initialOffsetY = { it / 2 }) + scaleIn(initialScale = 0.92f) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it / 2 }) + scaleOut(targetScale = 0.92f) + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(start = 16.dp, end = 16.dp, bottom = 96.dp)
                        .clickable(enabled = false) {},
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = palette.card,
                        shape = RoundedCornerShape(26.dp),
                        shadowElevation = 20.dp,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "QUICK BILLING & ENTRY",
                                        style = CredOverlineStyle,
                                        color = palette.accentPurple
                                    )
                                    Text(
                                        text = "What would you like to create?",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = palette.textPrimary
                                    )
                                }
                                IconButton(onClick = onDismiss) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Close",
                                        tint = palette.textSecondary
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (canPurchase) {
                                    Surface(
                                        onClick = {
                                            onDismiss()
                                            onOpenPurchase()
                                        },
                                        shape = RoundedCornerShape(20.dp),
                                        color = Color.Transparent,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(132.dp)
                                            .testTag("plus_action_purchase")
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.linearGradient(
                                                        listOf(Color(0xFF1D4ED8), Color(0xFF0F766E))
                                                    )
                                                )
                                                .padding(14.dp)
                                        ) {
                                            Column(
                                                modifier = Modifier.fillMaxSize(),
                                                verticalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Surface(
                                                    color = Color.White.copy(alpha = 0.2f),
                                                    shape = CircleShape,
                                                    modifier = Modifier.size(40.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(
                                                            Icons.Default.AddShoppingCart,
                                                            contentDescription = null,
                                                            tint = Color.White,
                                                            modifier = Modifier.size(21.dp)
                                                        )
                                                    }
                                                }
                                                Column {
                                                    Text(
                                                        "New Purchase",
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = Color.White
                                                    )
                                                    Text(
                                                        "Supplier stock & voucher",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color.White.copy(alpha = 0.85f),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                if (canSale) {
                                    Surface(
                                        onClick = {
                                            onDismiss()
                                            onOpenSale()
                                        },
                                        shape = RoundedCornerShape(20.dp),
                                        color = Color.Transparent,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(132.dp)
                                            .testTag("plus_action_sale")
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.linearGradient(
                                                        listOf(Color(0xFF058C65), Color(0xFF0E7490))
                                                    )
                                                )
                                                .padding(14.dp)
                                        ) {
                                            Column(
                                                modifier = Modifier.fillMaxSize(),
                                                verticalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Surface(
                                                    color = Color.White.copy(alpha = 0.2f),
                                                    shape = CircleShape,
                                                    modifier = Modifier.size(40.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(
                                                            Icons.Default.PointOfSale,
                                                            contentDescription = null,
                                                            tint = Color.White,
                                                            modifier = Modifier.size(21.dp)
                                                        )
                                                    }
                                                }
                                                Column {
                                                    Text(
                                                        "New Sale",
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = Color.White
                                                    )
                                                    Text(
                                                        "Customer invoice & bill",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color.White.copy(alpha = 0.85f),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Secondary Micro-Chips
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (canStock) {
                                    Surface(
                                        onClick = {
                                            onDismiss()
                                            onOpenAddStock()
                                        },
                                        color = palette.cardMuted,
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, palette.border),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(46.dp)
                                            .testTag("plus_action_add_stock")
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                Icons.Default.Inventory2,
                                                contentDescription = null,
                                                tint = palette.accentPink,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                "+ Add Product",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = palette.textPrimary
                                            )
                                        }
                                    }
                                }
                                if (canCashbook) {
                                    Surface(
                                        onClick = {
                                            onDismiss()
                                            onOpenCashbook()
                                        },
                                        color = palette.cardMuted,
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, palette.border),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(46.dp)
                                            .testTag("plus_action_cashbook")
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                Icons.Default.AccountBalanceWallet,
                                                contentDescription = null,
                                                tint = palette.accentAmber,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                "+ Cash Entry",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = palette.textPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Full-height IME-safe Global Search Overlay across Products, Bills, Customers & Suppliers.
 */
@Composable
fun GlobalQuickSearchOverlay(
    visible: Boolean,
    products: List<Product>,
    transactions: List<BusinessTransaction>,
    parties: List<KhataParty>,
    onOpenProduct: (Product) -> Unit,
    onOpenInvoice: (BusinessTransaction) -> Unit,
    onOpenParty: (KhataParty) -> Unit,
    onDismiss: () -> Unit
) {
    if (!visible) return
    val palette = LocalIbmsPalette.current
    var query by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        delay(80)
        runCatching { focusRequester.requestFocus() }
    }

    val q = query.trim().lowercase()
    val matchedProducts = remember(products, q) {
        if (q.isBlank()) products.take(5)
        else products.filter {
            it.name.lowercase().contains(q) ||
                it.itemCode.toString().contains(q) ||
                it.category.lowercase().contains(q) ||
                it.barcode.lowercase().contains(q)
        }.take(10)
    }
    val matchedParties = remember(parties, q) {
        if (q.isBlank()) parties.take(4)
        else parties.filter {
            it.name.lowercase().contains(q) || it.phone.lowercase().contains(q)
        }.take(8)
    }
    val matchedTxns = remember(transactions, q) {
        if (q.isBlank()) transactions.take(4)
        else transactions.filter {
            it.billNumber.lowercase().contains(q) ||
                it.partyName.lowercase().contains(q) ||
                it.itemsSummary.lowercase().contains(q)
        }.take(8)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Surface(
            color = palette.canvas,
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .testTag("global_quick_search_overlay")
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette.navBarBg)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Search product, #code, bill #, party...") },
                        singleLine = true,
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, tint = palette.accentPurple)
                        },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear", tint = palette.textSecondary)
                                }
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.accentPurple,
                            unfocusedBorderColor = palette.border,
                            focusedTextColor = palette.textPrimary,
                            unfocusedTextColor = palette.textPrimary,
                            focusedContainerColor = palette.card,
                            unfocusedContainerColor = palette.card
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(focusRequester)
                    )
                    Surface(
                        onClick = onDismiss,
                        color = palette.cardMuted,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = palette.textPrimary)
                        }
                    }
                }
                HorizontalDivider(color = palette.border)

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (matchedProducts.isNotEmpty()) {
                        item {
                            Text(
                                "STOCK PRODUCTS (${matchedProducts.size})",
                                style = CredOverlineStyle,
                                color = palette.accentPurple
                            )
                        }
                        items(matchedProducts, key = { "p_${it.id}" }) { prod ->
                            CredElevatedCard(
                                onClick = {
                                    onDismiss()
                                    onOpenProduct(prod)
                                }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        color = palette.accentPurple.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            "#${prod.itemCode}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = palette.accentPurple,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            prod.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            "${prod.category} • ${prod.formatStockBreakdown()}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        formatCompactInr(prod.sp1),
                                        style = CredMonoMediumStyle,
                                        color = palette.accentEmerald,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }

                    if (matchedParties.isNotEmpty()) {
                        item {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "CUSTOMERS & SUPPLIERS (${matchedParties.size})",
                                style = CredOverlineStyle,
                                color = palette.accentBlue
                            )
                        }
                        items(matchedParties, key = { "k_${it.id}" }) { party ->
                            CredElevatedCard(
                                onClick = {
                                    onDismiss()
                                    onOpenParty(party)
                                }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Person,
                                        contentDescription = null,
                                        tint = palette.accentBlue,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            party.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.textPrimary,
                                            maxLines = 1
                                        )
                                        Text(
                                            "${party.partyType} • ${party.phone.ifBlank { "No phone" }}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.textSecondary
                                        )
                                    }
                                    Text(
                                        formatCompactInr(kotlin.math.abs(party.balance)),
                                        style = CredMonoMediumStyle,
                                        fontWeight = FontWeight.Bold,
                                        color = if (party.balance > 0.5) palette.accentRose else palette.accentEmerald
                                    )
                                }
                            }
                        }
                    }

                    if (matchedTxns.isNotEmpty()) {
                        item {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "RECENT BILLS (${matchedTxns.size})",
                                style = CredOverlineStyle,
                                color = palette.accentPink
                            )
                        }
                        items(matchedTxns, key = { "t_${it.id}" }) { txn ->
                            CredElevatedCard(
                                onClick = {
                                    onDismiss()
                                    onOpenInvoice(txn)
                                }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ReceiptLong,
                                        contentDescription = null,
                                        tint = if (txn.isSale) palette.accentEmerald else palette.accentPurple,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "${txn.billNumber.ifBlank { txn.type }} • ${txn.partyName}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            "${txn.type} • ${formatDateShort(txn.effectiveDateMs)} • ${txn.paymentMode}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.textSecondary
                                        )
                                    }
                                    Text(
                                        formatCompactInr(txn.totalAmount),
                                        style = CredMonoMediumStyle,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = palette.textPrimary
                                    )
                                }
                            }
                        }
                    }

                    if (matchedProducts.isEmpty() && matchedParties.isEmpty() && matchedTxns.isEmpty()) {
                        item {
                            EmptyStateVectorCard(
                                rawJsonRes = R.raw.anim_empty_vault,
                                vectorRes = R.drawable.ic_empty_stock,
                                title = "No matching results",
                                subtitle = "Try another product name, #item code, bill number, or party phone."
                            )
                        }
                    }
                }
            }
        }
    }
}
