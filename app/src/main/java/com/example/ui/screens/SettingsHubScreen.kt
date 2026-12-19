package com.example.ui.screens

import com.example.ui.theme.NeoOnAccent
import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.SwitchAccount
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.example.ui.neo.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AppLanguage
import com.example.ui.components.CredConfirmDialog
import com.example.ui.components.CredElevatedCard
import com.example.ui.components.QuickNavDestination
import com.example.ui.theme.CredOverlineStyle
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.LossCrimson
import com.example.ui.util.IbmsNotificationHelper

private enum class SettingsCategory(val label: String) {
    ALL("All"),
    LOOK_NAV("Look & Bar"),
    BILLING_QR("Billing & QR"),
    VAULT_REPORTS("Vault & Reports"),
    SECURITY("Security")
}

/**
 * Overhauled Executive Settings Hub:
 * - Instant Search Bar + Category Pills to jump straight to any setting or module
 * - Visual Side-by-Side Light ("White + Blue/Purple") vs Dark ("Bold Black + White") Theme Selector
 * - Embedded Live Interactive Bottom Nav Customizer Card (Pin & arrange your top 3 modules)
 * - 4 Clean Module Groups + "More Tools & Advanced" Sheet
 * - Zero notification listener / gateway bloat: purely Custom Amount UPI QR + Cash Coupons + Coupon Counter
 */
@Composable
fun SettingsHubScreen(
    shopName: String,
    operatorLabel: String,
    isBoss: Boolean,
    darkModeEnabled: Boolean,
    language: AppLanguage,
    trainingMode: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleTrainingMode: (Boolean) -> Unit,
    onOpenProfile: () -> Unit,
    onOpenStock: () -> Unit,
    onOpenUnitTemplates: () -> Unit,
    onOpenImprovizeStockLab: () -> Unit = {},
    improvizedStockApproved: Boolean = false,
    onOpenCustomers: () -> Unit,
    onOpenSuppliers: () -> Unit,
    onOpenCashbook: () -> Unit,
    onOpenReports: () -> Unit,
    onOpenShopDocuments: () -> Unit,
    onOpenChangePin: () -> Unit,
    onOpenForgotPin: () -> Unit,
    onSwitchOperator: () -> Unit,
    onSignOutGoogle: () -> Unit,
    onResetTestData: () -> Unit,
    onDeleteBusinessAccount: () -> Unit,
    onSendDailyNotification: () -> Boolean = { false },
    onOpenPaymentCollections: () -> Unit = {},
    onOpenCouponCounter: () -> Unit = {},
    onExportDesktopConsole: () -> Unit = {},
    bottomNavSlotKeys: List<String> = listOf("INSIGHTS", "STAFF", "SETTINGS"),
    onSaveBottomNavSlots: (List<String>) -> Unit = {},
    onOpenBottomNavCustomizer: () -> Unit = {},
    onOpenStockExchange: () -> Unit = {},
    onOpenReturnNotes: () -> Unit = {},
    onOpenFinanceVault: () -> Unit = {},
    onOpenAiAssistant: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = LocalIbmsPalette.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(SettingsCategory.ALL) }
    var showMoreToolsSheet by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var roadmapExpanded by remember { mutableStateOf(false) }

    var notifGranted by remember {
        mutableStateOf(IbmsNotificationHelper.hasNotificationPermission(context))
    }
    var notifStatusNote by remember { mutableStateOf<String?>(null) }
    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        notifGranted = granted
        if (granted) {
            val sent = onSendDailyNotification()
            notifStatusNote = if (sent) "Daily Shop Alert sent to your phone!" else "Notifications enabled!"
        } else {
            notifStatusNote = "Permission denied. Enable IBMS notifications in phone Settings."
        }
    }

    if (showResetConfirm) {
        CredConfirmDialog(
            title = "Reset Business Test Data?",
            message = "This clears products, bills, parties, and cashbook entries while preserving your shop profile & Boss PIN.",
            confirmLabel = "Reset Data",
            dismissLabel = "Cancel",
            confirmColor = palette.goldAccent,
            icon = Icons.Default.RestartAlt,
            onConfirm = {
                showResetConfirm = false
                onResetTestData()
            },
            onDismiss = { showResetConfirm = false }
        )
    }

    if (showDeleteConfirm) {
        CredConfirmDialog(
            title = "Delete Business Account?",
            message = "Permanently deletes your workspace data and signs you out. This action cannot be undone.",
            confirmLabel = "Delete Forever",
            dismissLabel = "Cancel",
            confirmColor = LossCrimson,
            icon = Icons.Default.DeleteForever,
            onConfirm = {
                showDeleteConfirm = false
                onDeleteBusinessAccount()
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }

    // "MORE TOOLS & ADVANCED" SHEET DIALOG
    if (showMoreToolsSheet) {
        Dialog(
            onDismissRequest = { showMoreToolsSheet = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                color = palette.card,
                shape = RoundedCornerShape(26.dp),
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("ADVANCED WORKSPACE", style = CredOverlineStyle, color = palette.mintInk)
                            Text(
                                "More Tools & Modules",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black,
                                color = palette.textPrimary
                            )
                        }
                        IconButton(onClick = { showMoreToolsSheet = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = palette.textSecondary)
                        }
                    }

                    HorizontalDivider(color = palette.border)

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            SettingsIconPill(icon = Icons.Default.School, tint = palette.mintInk)
                            Column {
                                Text("Guided Training Tips", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                                Text("Helpful step-by-step hints for staff", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                            }
                        }
                        Switch(
                            checked = trainingMode,
                            onCheckedChange = onToggleTrainingMode,
                            colors = SwitchDefaults.colors(checkedTrackColor = palette.accentPurple),
                            modifier = Modifier.testTag("settings_training_switch")
                        )
                    }

                    HorizontalDivider(color = palette.border.copy(alpha = 0.6f))

                    SettingsNavRow(
                        icon = Icons.Default.NotificationsActive,
                        tint = if (notifGranted) palette.mintInk else palette.goldAccent,
                        title = if (notifGranted) "Send Daily Shop Alert" else "Enable Mobile Notifications",
                        subtitle = notifStatusNote ?: "Low stock, Today's Suppliers & Cash Galla alerts",
                        onClick = {
                            if (notifGranted) {
                                val ok = onSendDailyNotification()
                                notifStatusNote = if (ok) "Daily Shop Alert pushed!" else "Could not post notification."
                            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                notifGranted = true
                                onSendDailyNotification()
                            }
                        },
                        tag = "settings_notifications_row"
                    )

                    HorizontalDivider(color = palette.border.copy(alpha = 0.6f))

                    SettingsNavRow(
                        icon = Icons.Default.Inventory2,
                        tint = palette.accentBlue,
                        title = "Stock Inventory & Catalog",
                        subtitle = "Manage SKUs, barcodes & stock adjust",
                        onClick = { showMoreToolsSheet = false; onOpenStock() },
                        tag = "settings_stock_row"
                    )
                    SettingsNavRow(
                        icon = Icons.Default.Groups,
                        tint = palette.mintInk,
                        title = "Customers & Suppliers Khata",
                        subtitle = "Manage receivable & payable ledgers",
                        onClick = { showMoreToolsSheet = false; onOpenCustomers() }
                    )
                    SettingsNavRow(
                        icon = Icons.Default.LocalShipping,
                        tint = palette.goldAccent,
                        title = "Supplier Route Schedules",
                        subtitle = "Credit days & arriving days",
                        onClick = { showMoreToolsSheet = false; onOpenSuppliers() }
                    )
                    SettingsNavRow(
                        icon = Icons.Default.AccountBalanceWallet,
                        tint = palette.mintInk,
                        title = "Live Cashbook (Gullak)",
                        subtitle = "Cash In / Out & Route due register",
                        onClick = { showMoreToolsSheet = false; onOpenCashbook() }
                    )
                    SettingsNavRow(
                        icon = Icons.Default.SwapHoriz,
                        tint = palette.goldAccent,
                        title = "B2B Stock Exchange",
                        subtitle = "Borrow/lend stock & Nil bills with shops",
                        onClick = { showMoreToolsSheet = false; onOpenStockExchange() },
                        tag = "settings_stock_exchange_row"
                    )
                    SettingsNavRow(
                        icon = Icons.AutoMirrored.Filled.ReceiptLong,
                        tint = palette.accentRose,
                        title = "Credit & Debit Notes",
                        subtitle = "Sales & supplier purchase returns",
                        onClick = { showMoreToolsSheet = false; onOpenReturnNotes() },
                        tag = "settings_return_notes_row"
                    )
                    SettingsNavRow(
                        icon = Icons.Default.Science,
                        tint = if (improvizedStockApproved) palette.mintInk else palette.accentCyan,
                        title = "Improvize Stock Lab (${if (improvizedStockApproved) "LIVE" else "SANDBOX"})",
                        subtitle = "Zero-math Weight & 3-level tester",
                        onClick = { showMoreToolsSheet = false; onOpenImprovizeStockLab() },
                        tag = "settings_improvize_stock_lab_row"
                    )
                    SettingsNavRow(
                        icon = Icons.Default.RocketLaunch,
                        tint = palette.accentCyan,
                        title = if (roadmapExpanded) "Hide Wholesale Pro Roadmap" else "Wholesale Pro Roadmap",
                        subtitle = "Bluetooth print, GSTR-1 Tally & Van loading",
                        onClick = { roadmapExpanded = !roadmapExpanded },
                        tag = "settings_roadmap_toggle"
                    )
                    if (roadmapExpanded) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(horizontal = 8.dp)) {
                            listOf(
                                "58/80mm Bluetooth Thermal Print",
                                "WhatsApp Daily Udhar Broadcast",
                                "GSTR-1 & Tally Excel Export",
                                "Van Route Loading Pick-List"
                            ).forEach { title ->
                                Text("• $title", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                            }
                        }
                    }

                    if (isBoss) {
                        HorizontalDivider(color = palette.border)
                        SettingsNavRow(
                            icon = Icons.Default.RestartAlt,
                            tint = palette.goldAccent,
                            title = "Reset Test / Sample Data",
                            subtitle = "Wipe test bills & products while keeping profile",
                            onClick = { showMoreToolsSheet = false; showResetConfirm = true },
                            tag = "settings_reset_data_row"
                        )
                        SettingsNavRow(
                            icon = Icons.Default.DeleteForever,
                            tint = LossCrimson,
                            title = "Delete Business Account",
                            subtitle = "Permanently remove all cloud workspace data",
                            onClick = { showMoreToolsSheet = false; showDeleteConfirm = true },
                            titleColor = LossCrimson,
                            tag = "settings_delete_account_row"
                        )
                    }
                }
            }
        }
    }

    val resolvedSlots = remember(bottomNavSlotKeys, isBoss) {
        QuickNavDestination.resolveSlots(bottomNavSlotKeys, isBoss)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_hub_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // COMPACT WORKSPACE IDENTITY CARD
        item {
            CredElevatedCard(borderColor = palette.accentPurple.copy(alpha = 0.35f)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("WORKSPACE SETTINGS", style = CredOverlineStyle, color = palette.accentPurple)
                        Text(
                            text = shopName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = palette.textPrimary
                        )
                        Text(
                            text = operatorLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary
                        )
                    }
                    Surface(
                        onClick = onOpenAiAssistant,
                        color = palette.accentPurple.copy(alpha = if (palette.isDark) 0.22f else 0.12f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, palette.accentPurple.copy(alpha = 0.40f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("settings_ai_assistant_row")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = palette.accentPurple, modifier = Modifier.size(16.dp))
                            Text("AI Advisor", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = palette.accentPurple)
                        }
                    }
                }
            }
        }

        // INSTANT SETTINGS SEARCH + CATEGORY FILTER CHIPS
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search settings, theme, UPI QR, bank vault, PIN...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search Settings", tint = palette.accentPurple) },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear Search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = palette.card,
                        unfocusedContainerColor = palette.card,
                        focusedBorderColor = palette.accentPurple,
                        unfocusedBorderColor = palette.border
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_search_input")
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SettingsCategory.entries) { cat ->
                        val active = selectedCategory == cat
                        FilterChip(
                            selected = active,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat.label, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.accentPurple,
                                selectedLabelColor = NeoOnAccent,
                                containerColor = palette.card
                            ),
                            modifier = Modifier.testTag("settings_cat_${cat.name.lowercase()}")
                        )
                    }
                }
            }
        }

        val q = searchQuery.trim().lowercase()
        val showLookAndNav = (selectedCategory == SettingsCategory.ALL || selectedCategory == SettingsCategory.LOOK_NAV)
        val showThemeSection = showLookAndNav && (q.isBlank() ||
            listOf("theme", "dark", "light", "black", "white", "language", "hindi", "hinglish", "english", "color")
                .any { it.contains(q) || q.contains(it) })
        val showBottomNavSection = showLookAndNav && (q.isBlank() ||
            listOf("bottom", "nav", "bar", "custom", "slot", "pin", "shortcut", "tab")
                .any { it.contains(q) || q.contains(it) })
        val showBillingQr = (selectedCategory == SettingsCategory.ALL || selectedCategory == SettingsCategory.BILLING_QR) &&
            (q.isBlank() || listOf("profile", "shop", "gst", "signature", "stamp", "coupon", "qr", "upi", "unit", "preset")
                .any { it.contains(q) || q.contains(it) })
        val showVaultReports = (selectedCategory == SettingsCategory.ALL || selectedCategory == SettingsCategory.VAULT_REPORTS) &&
            (q.isBlank() || listOf("report", "pdf", "profit", "bank", "card", "cvv", "vault", "document", "paper", "license", "desktop", "html", "pc")
                .any { it.contains(q) || q.contains(it) })
        val showSecurity = (selectedCategory == SettingsCategory.ALL || selectedCategory == SettingsCategory.SECURITY) &&
            (q.isBlank() || listOf("pin", "forgot", "reset", "security", "boss", "staff", "switch", "operator", "sign", "out", "google")
                .any { it.contains(q) || q.contains(it) })

        // GROUP 1: VISUAL THEME STUDIO (WHITE + BLUE/PURPLE vs BOLD BLACK + WHITE) & LANGUAGE
        if (showThemeSection) {
        item {
            SettingsSectionCard(title = "1. THEME STUDIO & LANGUAGE", accent = palette.accentPurple) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ThemeStudioPreviewCard(
                            title = "Porcelain Light",
                            subtitle = "White + Blue & Purple",
                            selected = !darkModeEnabled,
                            isDarkPreview = false,
                            onClick = { onToggleDarkMode(false) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_theme_light_card")
                        )
                        ThemeStudioPreviewCard(
                            title = "Obsidian Black",
                            subtitle = "Bold Black & White",
                            selected = darkModeEnabled,
                            isDarkPreview = true,
                            onClick = { onToggleDarkMode(true) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_theme_dark_card")
                        )
                    }

                    HorizontalDivider(color = palette.border.copy(alpha = 0.65f))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "App Language",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AppLanguage.entries.forEach { lang ->
                                val selected = language == lang
                                val pillBg by animateColorAsState(
                                    targetValue = if (selected) palette.accentPurple else palette.cardMuted,
                                    animationSpec = tween(260),
                                    label = "lang_pill_bg"
                                )
                                Surface(
                                    onClick = { onSelectLanguage(lang) },
                                    color = pillBg,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, if (selected) palette.accentPurple else palette.border),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                                        Text(
                                            text = when (lang) {
                                                AppLanguage.EN -> "English"
                                                AppLanguage.HI -> "हिन्दी"
                                                AppLanguage.HINGLISH -> "Hinglish"
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (selected) NeoOnAccent else palette.textPrimary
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

        // EMBEDDED INTERACTIVE BOTTOM NAVIGATION CUSTOMIZER
        if (showBottomNavSection) {
        item {
            SettingsSectionCard(title = "BOTTOM BAR CUSTOMIZER (4+1 SLOTS)", accent = palette.accentBlue) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Pin your 3 daily favorite screens",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.textPrimary
                            )
                            Text(
                                "Home & center '+' stay locked. Tap chips below or open picker.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                        Surface(
                            onClick = onOpenBottomNavCustomizer,
                            color = palette.accentBlue.copy(alpha = if (palette.isDark) 0.22f else 0.12f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, palette.accentBlue.copy(alpha = 0.40f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("settings_customize_bottom_nav_row")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.Tune, contentDescription = "All Options", tint = palette.accentBlue, modifier = Modifier.size(15.dp))
                                Text("All Slots", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = palette.accentBlue)
                            }
                        }
                    }

                    // Live Miniature Bottom Bar Preview Strip
                    Surface(
                        color = palette.cardMuted,
                        shape = RoundedCornerShape(16.dp),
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
                            BottomPreviewChip(label = "Home", accent = palette.accentPurple, locked = true)
                            resolvedSlots.getOrNull(0)?.let { dest ->
                                BottomPreviewChip(label = dest.label, accent = dest.accent)
                            }
                            Surface(
                                color = palette.accentPurple,
                                shape = CircleShape,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                            }
                            resolvedSlots.getOrNull(1)?.let { dest ->
                                BottomPreviewChip(label = dest.label, accent = dest.accent)
                            }
                            resolvedSlots.getOrNull(2)?.let { dest ->
                                BottomPreviewChip(label = dest.label, accent = dest.accent)
                            }
                        }
                    }

                    // Quick 1-Tap Popular Module Toggles (2 rows of 4 via chunked)
                    val quickCandidates = remember(isBoss) {
                        listOf(
                            QuickNavDestination.SALES,
                            QuickNavDestination.PURCHASE,
                            QuickNavDestination.STOCK,
                            QuickNavDestination.CASHBOOK,
                            QuickNavDestination.COUPON_COUNTER,
                            QuickNavDestination.INSIGHTS,
                            QuickNavDestination.EXCHANGE,
                            QuickNavDestination.SETTINGS
                        ).filter { isBoss || !it.requiresBoss }
                    }
                    val currentKeys = remember(resolvedSlots) { resolvedSlots.map { it.key } }
                    quickCandidates.chunked(4).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowItems.forEach { dest ->
                                val isPinned = dest.key in currentKeys
                                Surface(
                                    onClick = {
                                        val next = if (isPinned) {
                                            if (currentKeys.size > 1) currentKeys - dest.key else currentKeys
                                        } else {
                                            if (currentKeys.size >= 3) currentKeys.drop(1) + dest.key else currentKeys + dest.key
                                        }
                                        onSaveBottomNavSlots(
                                            QuickNavDestination.resolveSlots(next, isBoss).map { it.key }
                                        )
                                    },
                                    color = if (isPinned) dest.accent.copy(alpha = if (palette.isDark) 0.24f else 0.14f) else palette.cardMuted,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, if (isPinned) dest.accent else palette.border),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("settings_quick_pin_${dest.key.lowercase()}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            dest.icon,
                                            contentDescription = dest.label,
                                            tint = if (isPinned) dest.accent else palette.textSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = dest.label,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            fontWeight = if (isPinned) FontWeight.ExtraBold else FontWeight.SemiBold,
                                            color = if (isPinned) palette.textPrimary else palette.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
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

        // GROUP 2: SHOP PROFILE, COUPONS & CUSTOM UPI QR
        if (showBillingQr) {
        item {
            SettingsSectionCard(title = "2. SHOP PROFILE, COUPONS & UPI QR", accent = palette.goldAccent) {
                SettingsNavRow(
                    icon = Icons.Default.Storefront,
                    tint = palette.mintInk,
                    title = "Business Profile & Invoice Stamp",
                    subtitle = "Shop name, UPI ID, GSTIN & digital signature",
                    onClick = onOpenProfile,
                    tag = "settings_profile_row"
                )
                HorizontalDivider(color = palette.border.copy(alpha = 0.6f))
                SettingsNavRow(
                    icon = Icons.Default.ConfirmationNumber,
                    tint = palette.goldAccent,
                    title = "Coupon Counter & Serial Checklist",
                    subtitle = "Count company coupons, verify serials & share slip",
                    onClick = onOpenCouponCounter,
                    tag = "settings_coupon_counter_row"
                )
                HorizontalDivider(color = palette.border.copy(alpha = 0.6f))
                SettingsNavRow(
                    icon = Icons.Default.QrCode2,
                    tint = palette.mintInk,
                    title = "Custom Amount UPI QR & Receipts",
                    subtitle = "Generate custom ₹ QR codes & view counter UPI feed",
                    onClick = onOpenPaymentCollections,
                    tag = "settings_upi_collections_row"
                )
                HorizontalDivider(color = palette.border.copy(alpha = 0.6f))
                SettingsNavRow(
                    icon = Icons.Default.Straighten,
                    tint = palette.accentBlue,
                    title = "Unit Conversion Presets",
                    subtitle = "Reusable Piece / Dozen / Carton templates",
                    onClick = onOpenUnitTemplates,
                    tag = "settings_units_row"
                )
            }
        }
        }

        // GROUP 3: DATA, REPORTS, VAULTS & DESKTOP CONSOLE
        if (showVaultReports) {
        item {
            SettingsSectionCard(title = "3. REPORTS, VAULTS & DESKTOP APP", accent = palette.accentBlue) {
                SettingsNavRow(
                    icon = Icons.Default.Assessment,
                    tint = palette.accentBlue,
                    title = "Financial Reports & PDF Export",
                    subtitle = "Profit & Loss, Party balances & downloadable PDFs",
                    onClick = onOpenReports
                )
                if (isBoss) {
                    HorizontalDivider(color = palette.border.copy(alpha = 0.6f))
                    SettingsNavRow(
                        icon = Icons.Default.AccountBalance,
                        tint = palette.goldAccent,
                        title = "Bank & Credit Cards Vault",
                        subtitle = "PIN-locked Bank A/C, IFSC, Cards, CVV & Limit",
                        onClick = onOpenFinanceVault,
                        tag = "settings_finance_vault_row"
                    )
                    HorizontalDivider(color = palette.border.copy(alpha = 0.6f))
                    SettingsNavRow(
                        icon = Icons.Default.FolderSpecial,
                        tint = palette.accentRose,
                        title = "Shop Papers & Documents",
                        subtitle = "GST papers, rent agreement & shop licenses",
                        onClick = onOpenShopDocuments,
                        tag = "settings_vault_row"
                    )
                    HorizontalDivider(color = palette.border.copy(alpha = 0.6f))
                    SettingsNavRow(
                        icon = Icons.Default.Computer,
                        tint = palette.mintInk,
                        title = "Full Desktop Web App (.html)",
                        subtitle = "Complete A-to-Z billing, stock & vault console for PC",
                        onClick = onExportDesktopConsole,
                        tag = "settings_export_desktop_console_row"
                    )
                }
            }
        }
        }

        // GROUP 4: SECURITY & OPERATOR ACCESS
        if (showSecurity) {
        item {
            SettingsSectionCard(title = "4. SECURITY & OPERATOR ACCESS", accent = palette.accentRose) {
                if (isBoss) {
                    SettingsNavRow(
                        icon = Icons.Default.Key,
                        tint = palette.goldAccent,
                        title = "Change 4-Digit Boss PIN",
                        subtitle = "Protects Boss mode, Bank/Cards Vault & profit reveal",
                        onClick = onOpenChangePin,
                        tag = "settings_change_pin_row"
                    )
                    HorizontalDivider(color = palette.border.copy(alpha = 0.6f))
                    SettingsNavRow(
                        icon = Icons.Default.LockReset,
                        tint = palette.accentBlue,
                        title = "Forgot / Reset Boss PIN",
                        subtitle = "Verify via signed-in Google account",
                        onClick = onOpenForgotPin,
                        tag = "settings_forgot_pin_row"
                    )
                    HorizontalDivider(color = palette.border.copy(alpha = 0.6f))
                }
                SettingsNavRow(
                    icon = Icons.Default.SwitchAccount,
                    tint = palette.mintInk,
                    title = "Switch Operator (Boss / Staff)",
                    subtitle = "Active: $operatorLabel",
                    onClick = onSwitchOperator,
                    tag = "settings_switch_operator_row"
                )
                HorizontalDivider(color = palette.border.copy(alpha = 0.6f))
                SettingsNavRow(
                    icon = Icons.AutoMirrored.Filled.ExitToApp,
                    tint = LossCrimson,
                    title = "Sign Out Google Account",
                    subtitle = "Safely lock workspace and return to Sign-In",
                    onClick = onSignOutGoogle,
                    tag = "settings_sign_out_row"
                )
            }
        }
        }

        if (!showThemeSection && !showBottomNavSection && !showBillingQr && !showVaultReports && !showSecurity) {
            item {
                CredElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "No matching setting for \"$searchQuery\"",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                        OutlinedButton(onClick = { searchQuery = ""; selectedCategory = SettingsCategory.ALL }) {
                            Text("Reset Filter")
                        }
                    }
                }
            }
        }

        // SINGLE COMPACT SHEET TRIGGER FOR RARE / ADVANCED TOOLS
        item {
            OutlinedButton(
                onClick = { showMoreToolsSheet = true },
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("settings_more_tools_btn")
            ) {
                Icon(Icons.Default.Tune, contentDescription = null, tint = palette.mintInk, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(8.dp))
                Text(
                    text = "More Tools, Training & Advanced Settings",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.textPrimary
                )
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun ThemeStudioPreviewCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    isDarkPreview: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    val previewBg = if (isDarkPreview) {
        Brush.linearGradient(listOf(Color(0xFF000000), Color(0xFF141824)))
    } else {
        Brush.linearGradient(listOf(Color(0xFFFFFFFF), Color(0xFFEFF4FF), Color(0xFFF3ECFF)))
    }
    val previewTitleColor = if (isDarkPreview) Color.White else Color(0xFF0F172A)
    val previewSubColor = if (isDarkPreview) Color(0xFFB8C4D8) else Color(0xFF475569)
    val borderColor = if (selected) palette.accentPurple else palette.border

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        border = BorderStroke(if (selected) 2.dp else 1.dp, borderColor),
        shadowElevation = if (selected) 6.dp else 0.dp,
        modifier = modifier.heightIn(min = 104.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(previewBg)
                .padding(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isDarkPreview) Icons.Default.DarkMode else Icons.Default.LightMode,
                        contentDescription = title,
                        tint = if (isDarkPreview) Color(0xFFFFB02E) else Color(0xFFB85A0B),
                        modifier = Modifier.size(20.dp)
                    )
                    if (selected) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Active Theme",
                            tint = palette.accentPurple,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Black,
                        color = previewTitleColor
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = previewSubColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(5.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(if (isDarkPreview) Color(0xFF6FB3D2) else Color(0xFF2B6E8F))
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(5.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(if (isDarkPreview) Color(0xFFF29B1D) else Color(0xFFD9730D))
                    )
                    Box(
                        modifier = Modifier
                            .weight(0.6f)
                            .height(5.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(if (isDarkPreview) Color(0xFF34D399) else Color(0xFF059669))
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomPreviewChip(
    label: String,
    accent: Color,
    locked: Boolean = false
) {
    Surface(
        color = accent.copy(alpha = 0.14f),
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Text(
            text = if (locked) "$label ★" else label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            fontWeight = FontWeight.ExtraBold,
            color = accent,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    accent: Color,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = CredOverlineStyle,
            color = accent,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(start = 4.dp)
        )
        CredElevatedCard(modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}

@Composable
private fun SettingsIconPill(icon: ImageVector, tint: Color) {
    val palette = LocalIbmsPalette.current
    Surface(
        color = tint.copy(alpha = if (palette.isDark) 0.18f else 0.12f),
        shape = CircleShape,
        modifier = Modifier.size(38.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    titleColor: Color = Color.Unspecified,
    tag: String? = null
) {
    val palette = LocalIbmsPalette.current
    val resolvedTitleColor = if (titleColor == Color.Unspecified) palette.textPrimary else titleColor
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .then(if (tag != null) Modifier.testTag(tag) else Modifier)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SettingsIconPill(icon = icon, tint = tint)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = resolvedTitleColor
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = palette.textSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
