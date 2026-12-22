package com.example

import android.os.Bundle
import android.util.Log
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Alignment
import com.example.data.auth.StaffAccounts
import com.example.ui.brand.BrandIntro
import com.example.ui.brand.BrandLoadingScreen
import com.example.ui.hub.HubActionSheet
import com.example.ui.hub.HubDrawerContent
import com.example.ui.hub.HubFab
import com.example.ui.hub.HubHomeScreen
import com.example.ui.hub.HubLanguageDialog
import com.example.ui.hub.HubSearchOverlay
import com.example.ui.hub.HubSection
import com.example.ui.hub.HubSettingsScreen
import com.example.ui.hub.HubShortcutEditor
import com.example.ui.hub.HubTile
import com.example.ui.hub.hubMoneyBadge
import com.example.ui.screens.BossLockScreen
import com.example.ui.screens.StaffLoginTicket
import com.example.ui.screens.StaffLoginTicketDialog
import com.example.ui.theme.NeoCoral
import com.example.ui.theme.NeoMint
import com.example.ui.theme.NeoSky
import com.example.ui.theme.NeoSun
import com.example.ui.theme.NeoViolet
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import com.example.ui.neo.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.firebase.configureAppCheck
import com.example.data.model.AppLanguage
import com.example.data.model.BillLineSnapshot
import com.example.data.model.BusinessProfile
import com.example.data.model.BusinessTransaction
import com.example.data.model.FinanceVaultType
import com.example.data.model.ScreenPermission
import com.example.data.model.UnitTemplate
import com.example.data.preferences.UserPreferences
import com.example.data.repository.AiForecastRepository
import com.example.data.repository.VyaparRepository
import com.example.ui.components.AuroraFloatingBottomNav
import com.example.ui.components.AuroraSideNavRail
import com.example.ui.components.AuroraTopSearchBar
import com.example.ui.components.BottomNavCustomizerDialog
import com.example.ui.components.CredAnimatedLoadingScreen
import com.example.ui.components.FintechSuccessOverlay
import com.example.ui.celebrate.NeoCelebrationHost
import com.example.ui.celebrate.NeoSaleDoneScreen
import com.example.ui.hub.PrinterSetupDialog
import com.example.ui.util.NetPrinter
import com.example.ui.util.ReceiptPainter
import com.example.ui.util.tx
import android.widget.Toast
import com.example.ui.components.GlobalQuickSearchOverlay
import com.example.ui.components.MainTab
import com.example.ui.components.PermissionRecoveryDialog
import com.example.ui.components.PlusActionLauncherOverlay
import com.example.ui.components.QuickCalculatorModal
import com.example.ui.components.QuickNavDestination
import com.example.ui.components.SignaturePadScreen
import com.example.ui.components.SubScreenScaffold
import com.example.ui.localization.stringsFor
import com.example.ui.screens.AddCashEntryScreen
import com.example.ui.screens.AddPartyScreen
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BillHistoryScreen
import com.example.ui.screens.BillSettlementScreen
import com.example.ui.screens.BulkStockEntryScreen
import com.example.ui.screens.CashbookScreen
import com.example.ui.screens.CouponCounterScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.EditBillScreen
import com.example.ui.screens.FinanceVaultScreen
import com.example.ui.screens.ImprovizeStockLabScreen
import com.example.ui.screens.InsightsScreen
import com.example.ui.screens.NeoAuthScreen
import com.example.ui.screens.NeoInsightsScreen
import com.example.ui.screens.NeoPartyBookScreen
import com.example.ui.screens.NeoKhataListScreen
import com.example.ui.screens.PartyTags
import com.example.ui.screens.NeoStockScreen
import com.example.ui.screens.InvoiceDetailScreen
import com.example.ui.screens.OperatorPortalScreen
import com.example.ui.screens.PartyBookScreen
import com.example.ui.screens.PartyDetailScreen
import com.example.ui.screens.PaymentCollectionsScreen
import com.example.ui.screens.PendingVerificationScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.ProductEditorScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.PurchaseScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.ReturnNotesScreen
import com.example.ui.screens.SaleCompletedDoneSheet
import com.example.ui.screens.SalesScreen
import com.example.ui.screens.SettingsHubScreen
import com.example.ui.screens.SettingsTrainingScreen
import com.example.ui.screens.ShopDocumentsScreen
import com.example.ui.screens.StaffManagementScreen
import com.example.ui.screens.StockExchangeScreen
import com.example.ui.screens.StockScreen
import com.example.ui.screens.UnitTemplatesScreen
import com.example.ui.nova.NovaBottomBar
import com.example.ui.nova.NovaHomeScreen
import com.example.ui.nova.NovaMoreScreen
import com.example.ui.nova.NovaQuickSheet
import com.example.ui.nova.NovaTab
import com.example.ui.nova.novaStringsFor
import com.example.ui.theme.IbmsTheme
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.LossCrimson
import com.example.ui.theme.auroraMeshBackground
import com.example.ui.util.DesktopConsoleHtmlBuilder
import com.example.ui.util.HardwareBarcodeBus
import com.example.ui.util.IbmsNotificationHelper
import com.example.ui.util.InvoicePdfGenerator
import com.example.ui.viewmodel.DashboardPeriod
import com.example.ui.viewmodel.UiState
import com.example.ui.viewmodel.VyaparViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Nova UI switch. true = new bottom bar, new plus sheet and new Home. false = the old Aurora shell exactly as before.
 * Data, ViewModel and every other screen are shared, so flipping this is safe at any time.
 */
private const val USE_NOVA_UI = true

class MainActivity : ComponentActivity() {
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (HardwareBarcodeBus.dispatchKeyEvent(event)) {
            return true
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Mandatory: Configure Firebase App Check with launch intent before any UI or ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            val preferences = remember(applicationContext) { UserPreferences(applicationContext) }
            val darkModeEnabled by preferences.darkModeFlow.collectAsStateWithLifecycle(initialValue = false)
            val appLanguage by preferences.languageFlow.collectAsStateWithLifecycle(initialValue = AppLanguage.HINGLISH)
            // read during composition so a language change redraws the app and updates tx()
            val currentLang = appLanguage
            SideEffect { com.example.ui.util.AppLang.current = currentLang }
            IbmsTheme(darkTheme = darkModeEnabled) {
                AppNavigation(preferences = preferences)
            }
        }
    }
}

internal fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

@Composable
fun AppNavigation(
    auth: FirebaseAuth = Firebase.auth,
    preferences: UserPreferences? = null
) {
    val context = LocalContext.current
    val resolvedPreferences = preferences ?: remember(context) { UserPreferences(context.applicationContext) }
    val selectedLang by resolvedPreferences.languageFlow.collectAsStateWithLifecycle(initialValue = AppLanguage.HINGLISH)
    val darkModeEnabled by resolvedPreferences.darkModeFlow.collectAsStateWithLifecycle(initialValue = false)
    val scope = rememberCoroutineScope()
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    var introDone by rememberSaveable { mutableStateOf(false) }
    if (!introDone) {
        BrandIntro(onFinished = { introDone = true })
        return
    }

    val user = currentUser
    if (user == null) {
        NeoAuthScreen(
            selectedLanguage = selectedLang,
            onSelectLanguage = { lang ->
                scope.launch { resolvedPreferences.setLanguage(lang, markSetupComplete = true) }
            },
            isDark = darkModeEnabled,
            onToggleDark = { dark ->
                scope.launch { resolvedPreferences.setDarkMode(dark) }
            },
            onAuthSuccess = {}
        )
    } else {
        key(user.uid) {
            MainWorkspaceScreen(
                currentUserId = user.uid,
                userDisplayName = user.displayName.orEmpty(),
                userEmail = user.email.orEmpty(),
                preferences = resolvedPreferences
            )
        }
    }
}

private sealed interface SubRoute {
    data object PurchaseBill : SubRoute
    data object SalesBill : SubRoute
    data object StockManager : SubRoute
    data object Cashbook : SubRoute
    data object Suppliers : SubRoute
    data object Customers : SubRoute
    data object Reports : SubRoute
    data object Profile : SubRoute
    data class ProductEditor(val productId: String?, val autoAddToPurchase: Boolean = false) : SubRoute
    data class ProductDetail(val productId: String) : SubRoute
    data class AddParty(val partyType: String, val assignTarget: String = "", val partyId: String? = null) : SubRoute
    data object AddCashEntry : SubRoute
    data class PartyDetail(val partyId: String) : SubRoute
    data class BillSettlement(val txnId: String) : SubRoute
    data class InvoiceDetail(val txnId: String) : SubRoute
    data class BillHistory(val initialFilter: String = "ALL") : SubRoute
    data class EditBill(val txnId: String) : SubRoute
    data class SignaturePad(val initialStrokes: String) : SubRoute
    data object StaffApprovals : SubRoute
    data object ShopDocuments : SubRoute
    data object SettingsTraining : SubRoute
    data object ImprovizeStockLab : SubRoute
    data object BulkStockEntry : SubRoute
    data object PaymentCollections : SubRoute
    data class UnitTemplates(val fromProductEditor: Boolean = false) : SubRoute
    data object StockExchange : SubRoute
    data object ReturnNotes : SubRoute
    data object FinanceVault : SubRoute
    data object CouponCounter : SubRoute
    data object AiAssistant : SubRoute
    data object Insights : SubRoute
    data object Staff : SubRoute
    data object Settings : SubRoute
}

@Composable
private fun MainWorkspaceScreen(
    currentUserId: String,
    userDisplayName: String,
    userEmail: String,
    preferences: UserPreferences
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val palette = LocalIbmsPalette.current
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: VyaparViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                VyaparViewModel(
                    repository = VyaparRepository(db),
                    aiRepository = AiForecastRepository(),
                    preferences = preferences,
                    currentUserId = currentUserId,
                    userDisplayName = StaffAccounts.cleanName(userDisplayName),
                    userEmail = userEmail
                )
            }
        }
    )
    val staffOwnerUid = remember(userDisplayName) { StaffAccounts.ownerUidFrom(userDisplayName) }

    val language by viewModel.language.collectAsStateWithLifecycle()
    val darkModeEnabled by viewModel.darkModeEnabled.collectAsStateWithLifecycle()
    val bottomNavSlots by viewModel.bottomNavSlots.collectAsStateWithLifecycle()
    val trainingMode by viewModel.trainingModeEnabled.collectAsStateWithLifecycle()
    val improvizedStockApproved by viewModel.improvizedStockApproved.collectAsStateWithLifecycle()
    val strings = stringsFor(language)
    val summary by viewModel.dashboardSummary.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val productsState by viewModel.productsState.collectAsStateWithLifecycle()
    val transactionsState by viewModel.transactionsState.collectAsStateWithLifecycle()
    val cashbookState by viewModel.cashbookState.collectAsStateWithLifecycle()
    val partiesState by viewModel.partiesState.collectAsStateWithLifecycle()
    val khataEntriesState by viewModel.khataEntriesState.collectAsStateWithLifecycle()
    val unitTemplatesState by viewModel.unitTemplatesState.collectAsStateWithLifecycle()
    val paymentCollectionsState by viewModel.paymentCollectionsState.collectAsStateWithLifecycle()
    val couponBatchesState by viewModel.couponBatchesState.collectAsStateWithLifecycle()
    val staffState by viewModel.staffState.collectAsStateWithLifecycle()
    val staffExpensesState by viewModel.staffExpensesState.collectAsStateWithLifecycle()
    val staffAttendanceState by viewModel.staffAttendanceState.collectAsStateWithLifecycle()
    val shopDocumentsState by viewModel.shopDocumentsState.collectAsStateWithLifecycle()
    val stockExchangesState by viewModel.stockExchangesState.collectAsStateWithLifecycle()
    val returnNotesState by viewModel.returnNotesState.collectAsStateWithLifecycle()
    val financeVaultState by viewModel.financeVaultState.collectAsStateWithLifecycle()
    val aiChatMessages by viewModel.aiChatMessages.collectAsStateWithLifecycle()
    val isAiChatStreaming by viewModel.isAiChatStreaming.collectAsStateWithLifecycle()
    val aiChatError by viewModel.aiChatError.collectAsStateWithLifecycle()
    val productEditorDraft by viewModel.productEditorDraft.collectAsStateWithLifecycle()
    val successCelebration by viewModel.successCelebration.collectAsStateWithLifecycle()
    val activeStaff by viewModel.activeStaff.collectAsStateWithLifecycle()
    val activeStaffId by viewModel.activeStaffId.collectAsStateWithLifecycle()
    val workspaceOwnerUid by viewModel.workspaceOwnerUid.collectAsStateWithLifecycle()
    val saleCart by viewModel.saleCart.collectAsStateWithLifecycle()
    val purchaseCart by viewModel.purchaseCart.collectAsStateWithLifecycle()
    val salesDrafts by viewModel.salesDrafts.collectAsStateWithLifecycle()
    val purchaseDrafts by viewModel.purchaseDrafts.collectAsStateWithLifecycle()
    val isSavingBill by viewModel.isSavingBill.collectAsStateWithLifecycle()
    val isOperatorBusy by viewModel.isOperatorBusy.collectAsStateWithLifecycle()
    val feedback by viewModel.actionFeedback.collectAsStateWithLifecycle()
    val operatorAuthError by viewModel.operatorAuthError.collectAsStateWithLifecycle()
    val permissionAlert by viewModel.permissionAlert.collectAsStateWithLifecycle()
    val homeShortcuts by viewModel.homeShortcuts.collectAsStateWithLifecycle()
    val partyTagsJson by viewModel.partyTagsJson.collectAsStateWithLifecycle()
    val partyCategories by viewModel.partyCategories.collectAsStateWithLifecycle()
    val partyTagMap = remember(partyTagsJson) { PartyTags.parse(partyTagsJson) }
    val staffLoginTicket by viewModel.staffLoginTicket.collectAsStateWithLifecycle()
    val isCreatingStaffLogin by viewModel.isCreatingStaffLogin.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val products = (productsState as? UiState.Success)?.data ?: emptyList()
    val transactions = (transactionsState as? UiState.Success)?.data ?: emptyList()
    val cashbookEntries = (cashbookState as? UiState.Success)?.data ?: emptyList()
    val parties = (partiesState as? UiState.Success)?.data ?: emptyList()
    val khataEntries = (khataEntriesState as? UiState.Success)?.data ?: emptyList()
    val unitTemplates = (unitTemplatesState as? UiState.Success)?.data ?: UnitTemplate.DEFAULT_TEMPLATES
    val paymentCollections = (paymentCollectionsState as? UiState.Success)?.data ?: emptyList()
    val staffList = (staffState as? UiState.Success)?.data ?: emptyList()
    val staffExpenses = (staffExpensesState as? UiState.Success)?.data ?: emptyList()
    val staffAttendance = (staffAttendanceState as? UiState.Success)?.data ?: emptyList()
    val shopDocs = (shopDocumentsState as? UiState.Success)?.data ?: emptyList()
    val stockExchanges = (stockExchangesState as? UiState.Success)?.data ?: emptyList()
    val returnNotes = (returnNotesState as? UiState.Success)?.data ?: emptyList()
    val financeItems = (financeVaultState as? UiState.Success)?.data ?: emptyList()

    val shopCode = profile?.shopCode?.ifBlank { BusinessProfile.defaultShopCodeForUid(workspaceOwnerUid) }
        ?: BusinessProfile.defaultShopCodeForUid(workspaceOwnerUid)

    val bossStaff = staffList.firstOrNull { it.id == "boss_default" || it.role == "BOSS" }
    val isBoss = activeStaffId == "boss_default" ||
        (activeStaff?.role == "BOSS" && workspaceOwnerUid == currentUserId)
    val isWorkspaceOwnerBoss = isBoss && workspaceOwnerUid == currentUserId

    val signOutGoogle: () -> Unit = {
        scope.launch {
            withContext(NonCancellable) {
                try {
                    preferences.setActiveStaffId("")
                    preferences.setWorkspaceOwnerUid("")
                    credentialManager.clearCredentialState(ClearCredentialStateRequest())
                } catch (e: Exception) {
                    Log.w("Auth", "Failed to clear credential state: ${e.message}")
                } finally {
                    Firebase.auth.signOut()
                }
            }
        }
    }

    // Global Interactive Permission Denied Recovery Dialog
    permissionAlert?.let { alert ->
        PermissionRecoveryDialog(
            title = alert.title,
            message = alert.message,
            acceptLabel = alert.actionLabel,
            dismissLabel = strings.cancel,
            onAccept = viewModel::acceptPermissionRecovery,
            onDismiss = viewModel::dismissPermissionAlert
        )
    }

    var showOperatorPortalExplicitly by rememberSaveable { mutableStateOf(false) }

    // Gate 0: a staff phone signed in with a boss-made login opens that boss's shop.
    if (staffOwnerUid != null && (workspaceOwnerUid != staffOwnerUid || activeStaffId != currentUserId)) {
        LaunchedEffect(staffOwnerUid) { viewModel.enterStaffWorkspace(staffOwnerUid) }
        BrandLoadingScreen(subtitle = tx("Malik ki dukaan khul rahi hai…", "Opening the owner's shop…"))
        return
    }

    // Gate 1: the boss goes straight in; only a 4-digit Boss PIN (if set) locks the app.
    if (activeStaffId.isBlank()) {
        if (profileState is UiState.Loading) {
            BrandLoadingScreen(subtitle = tx("Aapki dukaan khul rahi hai…", "Opening your shop…"))
            return
        }
        val hasPinLock = profile != null && profile.bossPin.isNotBlank()
        if (!hasPinLock) {
            LaunchedEffect(currentUserId, profileState, activeStaffId) {
                if (profileState !is UiState.Loading && activeStaffId.isBlank()) {
                    viewModel.autoEnterOwnerWorkspace()
                }
            }
            BrandLoadingScreen(subtitle = tx("Sab kuch taiyaar ho raha hai…", "Getting everything ready…"))
            return
        }
        var lockForgotOpen by remember { mutableStateOf(false) }
        var lockForgotEmail by remember { mutableStateOf(userEmail) }
        var lockForgotPin by remember { mutableStateOf("") }
        BossLockScreen(
            shopName = profile?.businessName?.ifBlank { null } ?: tx("Meri dukaan", "My shop"),
            errorMessage = operatorAuthError,
            isBusy = isOperatorBusy,
            onUnlock = { pin -> viewModel.enterAsBoss(pin) {} },
            onForgotPin = { lockForgotOpen = true },
            onLogout = signOutGoogle
        )
        if (lockForgotOpen) {
            AlertDialog(
                onDismissRequest = { lockForgotOpen = false },
                containerColor = palette.card,
                title = { Text(strings.forgotPin, fontWeight = FontWeight.ExtraBold, color = palette.textPrimary) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(tx("Apna Google email likho aur naya 4-digit PIN rakho.", "Enter your Google email and set a new 4-digit PIN."), color = palette.textSecondary)
                        OutlinedTextField(
                            value = lockForgotEmail,
                            onValueChange = { lockForgotEmail = it },
                            label = { Text("Email") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = lockForgotPin,
                            onValueChange = { lockForgotPin = it.filter(Char::isDigit).take(4) },
                            label = { Text(tx("Naya 4-digit PIN", "New 4-digit PIN")) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.forgotResetBossPin(lockForgotEmail, lockForgotPin) {
                                lockForgotOpen = false
                                lockForgotPin = ""
                            }
                        },
                        enabled = lockForgotPin.length == 4
                    ) { Text(strings.save, fontWeight = FontWeight.Bold) }
                },
                dismissButton = {
                    TextButton(onClick = { lockForgotOpen = false }) { Text(strings.cancel) }
                }
            )
        }
        return
    }

    // Animated Vault Loader while initial workspace data or staff role resolves
    if ((profileState is UiState.Loading && productsState is UiState.Loading) || (!isBoss && staffState is UiState.Loading)) {
        com.example.ui.brand.SkeletonHomeLoading(caption = tx("Stock, bills aur khata aa rahe hain…", "Loading stock, bills and ledger…"))
        return
    }

    // Gate 2: Strict Staff Verification Lockout
    val currentOp = activeStaff
    if (!isBoss && (currentOp == null || currentOp.verificationStatus != "APPROVED" || !currentOp.isActive)) {
        PendingVerificationScreen(
            strings = strings,
            staff = currentOp,
            fallbackEmail = userEmail,
            onSwitchOperator = signOutGoogle
        )
        return
    }

    // Permitted Modules filtered by Boss-assigned ScreenPermissions
    val permittedModules = remember(activeStaff, isBoss) {
        if (isBoss) {
            ScreenPermission.entries.toList()
        } else {
            val allowed = ScreenPermission.entries.filter { activeStaff?.hasScreenAccess(it) == true }
            allowed.ifEmpty { listOf(ScreenPermission.STOCK) }
        }
    }

    var activeTab by remember { mutableStateOf(MainTab.HOME) }
    var isPlusMenuOpen by remember { mutableStateOf(false) }
    var isGlobalSearchOpen by remember { mutableStateOf(false) }
    // Nova: the "Advanced settings" row on the More tab opens the old settings hub in the same tab.
    var novaClassicSettings by remember { mutableStateOf(false) }
    var showBottomNavCustomizer by remember { mutableStateOf(false) }
    var showQuickCalculator by remember { mutableStateOf(false) }

    var selectedPurchaseSupplierId by remember { mutableStateOf<String?>(null) }
    var selectedSaleCustomerId by remember { mutableStateOf<String?>(null) }
    var completedSaleTxnId by remember { mutableStateOf<String?>(null) }
    var fallbackCompletedSaleTxn by remember { mutableStateOf<BusinessTransaction?>(null) }
    val subRouteStack = remember { mutableStateListOf<SubRoute>() }

    var showChangePinDialog by remember { mutableStateOf(false) }
    var showForgotPinDialog by remember { mutableStateOf(false) }
    var showResetDataDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }

    var changeOldPin by remember { mutableStateOf("") }
    var changeNewPin by remember { mutableStateOf("") }
    var forgotVerifyEmail by remember { mutableStateOf(userEmail) }
    var forgotNewPin by remember { mutableStateOf("") }
    var resetDataConfirmPin by remember { mutableStateOf("") }
    var deleteConfirmPin by remember { mutableStateOf("") }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(feedback) {
        feedback?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearFeedback()
        }
    }

    val exportDesktopConsole: () -> Unit = {
        DesktopConsoleHtmlBuilder.exportAndShareConsoleHtml(
            context = context,
            profile = profile ?: BusinessProfile(),
            products = products,
            transactions = transactions,
            parties = parties,
            cashbook = cashbookEntries,
            staff = staffList,
            attendance = staffAttendance,
            paymentCollections = paymentCollections,
            stockExchanges = stockExchanges,
            returnNotes = returnNotes,
            financeVault = financeItems,
            shopDocuments = shopDocs,
            staffExpenses = staffExpenses
        )
    }

    val exportBusinessReportPdf: () -> Unit = {
        val periodTitle = when (summary.period) {
            DashboardPeriod.DAILY -> strings.daily.uppercase()
            DashboardPeriod.WEEKLY -> strings.weekly.uppercase()
            DashboardPeriod.MONTHLY -> strings.monthly.uppercase()
        }
        InvoicePdfGenerator.createAndShareBusinessReportPdf(
            context = context,
            periodTitle = periodTitle,
            profile = profile,
            totalSales = summary.totalSales,
            totalPurchase = summary.totalPurchase,
            netProfit = summary.netProfit,
            cashInHand = summary.cashInHand,
            totalReceivable = summary.totalReceivable,
            totalPayable = summary.totalPayable,
            stockValuation = summary.totalStockValue,
            lowStockNames = products.filter { it.isLowStock }.map { it.name },
            billCount = transactions.size
        ).onFailure { err ->
            scope.launch {
                snackbarHostState.showSnackbar(err.localizedMessage ?: "PDF export failed")
            }
        }
    }

    val shopNameDisplay = profile?.businessName?.ifBlank { strings.appTitle } ?: strings.appTitle
    val shopInitials = shopNameDisplay
        .trim()
        .split(" ")
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .take(2)
        .joinToString("")
        .ifBlank { "IB" }
    val operatorDisplay = activeStaff?.name ?: strings.bossMode
    val operatorBadgeLabel = "$operatorDisplay • ${if (isBoss) "BOSS" else activeStaff?.role ?: "STAFF"}"

    // Security & Account Dialogs (available from Settings Hub or any sub-route)
    if (showChangePinDialog) {
        AlertDialog(
            onDismissRequest = { showChangePinDialog = false },
            containerColor = palette.card,
            title = { Text(strings.changePin, fontWeight = FontWeight.ExtraBold, color = palette.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (!profile?.bossPin.isNullOrBlank()) {
                        OutlinedTextField(
                            value = changeOldPin,
                            onValueChange = { changeOldPin = it.filter(Char::isDigit).take(4) },
                            label = { Text("Current 4-Digit PIN *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("change_pin_old_input")
                        )
                    }
                    OutlinedTextField(
                        value = changeNewPin,
                        onValueChange = { changeNewPin = it.filter(Char::isDigit).take(4) },
                        label = { Text("New 4-Digit Boss PIN *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("change_pin_new_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.changeBossPin(changeOldPin, changeNewPin) {
                            showChangePinDialog = false
                            changeOldPin = ""
                            changeNewPin = ""
                        }
                    },
                    enabled = changeNewPin.length == 4,
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accentPurple, contentColor = Color.White),
                    modifier = Modifier.testTag("change_pin_confirm_button")
                ) {
                    Text(strings.save, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showChangePinDialog = false }) { Text(strings.cancel) }
            }
        )
    }

    if (showForgotPinDialog) {
        AlertDialog(
            onDismissRequest = { showForgotPinDialog = false },
            containerColor = palette.card,
            title = { Text(strings.forgotPin, fontWeight = FontWeight.ExtraBold, color = palette.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Enter your registered shop email to reset the 4-digit Boss PIN.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                    OutlinedTextField(
                        value = forgotVerifyEmail,
                        onValueChange = { forgotVerifyEmail = it },
                        label = { Text("Registered Email *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("drawer_forgot_pin_email")
                    )
                    OutlinedTextField(
                        value = forgotNewPin,
                        onValueChange = { forgotNewPin = it.filter(Char::isDigit).take(4) },
                        label = { Text("New 4-Digit Boss PIN *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("drawer_forgot_pin_new")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.forgotResetBossPin(forgotVerifyEmail, forgotNewPin) {
                            showForgotPinDialog = false
                            forgotNewPin = ""
                        }
                    },
                    enabled = forgotVerifyEmail.isNotBlank() && forgotNewPin.length == 4,
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accentPurple, contentColor = Color.White),
                    modifier = Modifier.testTag("drawer_forgot_pin_confirm")
                ) {
                    Text("Reset PIN", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showForgotPinDialog = false }) { Text(strings.cancel) }
            }
        )
    }

    if (showResetDataDialog) {
        AlertDialog(
            onDismissRequest = { showResetDataDialog = false },
            containerColor = palette.card,
            title = {
                Text(
                    text = "Reset Test / Business Data?",
                    color = LossCrimson,
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Clears Products, Bills, Cashbook, Parties, Khata & Staff Kharcha entries and resets bill numbers to #001. Your Google login, Shop Profile, Staff & Unit Presets stay safe.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                    if (!profile?.bossPin.isNullOrBlank()) {
                        OutlinedTextField(
                            value = resetDataConfirmPin,
                            onValueChange = { resetDataConfirmPin = it.filter(Char::isDigit).take(4) },
                            label = { Text("Confirm 4-Digit Boss PIN *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("drawer_reset_data_pin_input")
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.resetBusinessData(resetDataConfirmPin) {
                            showResetDataDialog = false
                            resetDataConfirmPin = ""
                        }
                    },
                    enabled = resetDataConfirmPin.length == 4 || profile?.bossPin.isNullOrBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = LossCrimson, contentColor = Color.White),
                    modifier = Modifier.testTag("drawer_reset_data_confirm")
                ) {
                    Text("Reset Data", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDataDialog = false }) { Text(strings.cancel) }
            }
        )
    }

    if (showDeleteAccountDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAccountDialog = false },
            containerColor = palette.card,
            title = {
                Text(
                    text = strings.deleteAccount,
                    color = LossCrimson,
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "This permanently erases your shop profile, inventory, bills, parties, staff links, and unit presets from cloud storage.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                    OutlinedTextField(
                        value = deleteConfirmPin,
                        onValueChange = { deleteConfirmPin = it.filter(Char::isDigit).take(4) },
                        label = { Text("Confirm 4-Digit Boss PIN *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("delete_account_pin_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteBusinessAccount(deleteConfirmPin) {
                            showDeleteAccountDialog = false
                            deleteConfirmPin = ""
                            signOutGoogle()
                        }
                    },
                    enabled = deleteConfirmPin.length == 4 || profile?.bossPin.isNullOrBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = LossCrimson, contentColor = Color.White),
                    modifier = Modifier.testTag("delete_account_confirm_button")
                ) {
                    Text(strings.deleteAccount, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAccountDialog = false }) { Text(strings.cancel) }
            }
        )
    }


    // ---------------- Home hub: every feature and setting as a tile ----------------
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val homeScroll = rememberScrollState()
    var showShortcutEditor by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showPrinterSetup by remember { mutableStateOf(false) }
    var printPreviewTxn by remember { mutableStateOf<BusinessTransaction?>(null) }
    var fullReportPartyId by remember { mutableStateOf<String?>(null) }
    var showHubMore by remember { mutableStateOf(false) }
    var printBusy by remember { mutableStateOf(false) }
    val printerAddress by viewModel.printerAddress.collectAsStateWithLifecycle()
    val printerPaperMm by viewModel.printerPaperMm.collectAsStateWithLifecycle()
    val roleLabel = if (isBoss) "MALIK" else (activeStaff?.role?.ifBlank { null } ?: "STAFF")
    val ns = novaStringsFor(language)
    fun allowed(perm: ScreenPermission): Boolean = isBoss || permittedModules.contains(perm)
    val push: (SubRoute) -> Unit = { route -> subRouteStack.add(route) }
    val openSale: () -> Unit = {
        if (allowed(ScreenPermission.SALES)) {
            viewModel.clearCart(true)
            selectedSaleCustomerId = null
            subRouteStack.add(SubRoute.SalesBill)
        }
    }
    val openPurchase: () -> Unit = {
        if (allowed(ScreenPermission.PURCHASE)) {
            viewModel.clearCart(false)
            selectedPurchaseSupplierId = null
            subRouteStack.add(SubRoute.PurchaseBill)
        }
    }
    val sendDailyAlertNow: () -> Unit = {
        val sent = IbmsNotificationHelper.notifyDailyShopAlerts(
            context = context,
            shopName = shopNameDisplay,
            lowStockProducts = products.filter { it.isLowStock },
            todaySupplierCount = summary.todayRouteSuppliers.size,
            totalPayable = summary.totalPayable,
            todaySales = summary.totalSales,
            cashInHand = summary.cashInHand,
            chequeDueCount = summary.todayDueAlerts.count { it.isCheque }
        )
        scope.launch { snackbarHostState.showSnackbar(if (sent) tx("Aaj ka alert phone par bhej diya", "Today's alert sent to phone") else tx("Alert nahi gaya", "Alert not sent")) }
    }
    val notifPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) sendDailyAlertNow()
    }
    val sendDailyAlert: () -> Unit = {
        if (IbmsNotificationHelper.hasNotificationPermission(context)) {
            sendDailyAlertNow()
        } else if (android.os.Build.VERSION.SDK_INT >= 33) {
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            sendDailyAlertNow()
        }
    }

    val billingTiles = buildList<HubTile> {
        if (allowed(ScreenPermission.SALES)) add(HubTile("SALE", ns.fSales, Icons.AutoMirrored.Filled.ReceiptLong, NeoMint, openSale, hint = tx("Customer ka naya bill", "New bill for a customer"), keywords = "bikri sale bill invoice becho"))
        if (allowed(ScreenPermission.PURCHASE)) add(HubTile("PURCHASE", ns.fPurchase, Icons.Default.LocalShipping, NeoViolet, openPurchase, hint = tx("Supplier se aaya maal", "Stock bought from supplier"), keywords = "kharid purchase maal aaya"))
        add(HubTile("BILLS", ns.fHistory, Icons.Default.History, NeoSky, { push(SubRoute.BillHistory("ALL")) }, hint = tx("Purane bill dekho, edit, share", "View, edit, share old bills"), keywords = "bill history purane invoice"))
        add(HubTile("RETURNS", ns.fReturns, Icons.AutoMirrored.Filled.Undo, NeoCoral, { push(SubRoute.ReturnNotes) }, hint = tx("Maal wapas, credit / debit note", "Returns, credit / debit note"), keywords = "return wapas credit debit note"))
        add(HubTile("UPI", ns.fUpi, Icons.Default.QrCode2, NeoSun, { push(SubRoute.PaymentCollections) }, hint = tx("Kisi bhi amount ka QR", "QR for any amount"), keywords = "upi qr payment gpay phonepe paytm"))
        add(HubTile("COUPONS", ns.fCoupons, Icons.Default.ConfirmationNumber, NeoViolet, { push(SubRoute.CouponCounter) }, hint = tx("Company coupon ginti", "Count company coupons"), keywords = "coupon scheme ginti"))
        add(HubTile("CALC", "Calculator", Icons.Default.Calculate, NeoSky, { showQuickCalculator = true }, hint = tx("Jaldi ka hisaab", "Quick maths"), keywords = "calculator hisaab jod"))
    }
    val khataTiles = buildList<HubTile> {
        if (allowed(ScreenPermission.CUSTOMERS)) add(HubTile("CUSTOMERS", ns.fCustomers, Icons.Default.Groups, NeoMint, { push(SubRoute.Customers) }, hint = tx("Lena hai / udhar khata", "To collect / credit ledger"), keywords = "customer grahak udhar khata lena", badge = hubMoneyBadge(summary.totalReceivable), badgeColor = NeoMint))
        if (allowed(ScreenPermission.SUPPLIERS)) add(HubTile("SUPPLIERS", ns.fSuppliers, Icons.Default.Storefront, NeoCoral, { push(SubRoute.Suppliers) }, hint = tx("Dena hai / supplier khata", "To pay / supplier ledger"), keywords = "supplier vyapari dena company", badge = hubMoneyBadge(summary.totalPayable), badgeColor = NeoCoral))
        if (allowed(ScreenPermission.CASHBOOK)) add(HubTile("CASHBOOK", ns.fCashbook, Icons.Default.AccountBalanceWallet, NeoSun, { push(SubRoute.Cashbook) }, hint = tx("Galla: paisa aaya, paisa gaya", "Cash: money in, money out"), keywords = "galla cash cashbook rokad"))
        if (allowed(ScreenPermission.CASHBOOK)) add(HubTile("CASH_ENTRY", tx("Paisa aaya / gaya", "Money in / out"), Icons.Default.SwapVert, NeoSky, { push(SubRoute.AddCashEntry) }, hint = tx("Galla me nayi entry", "New cash entry"), keywords = "entry kharcha expense jama"))
        if (allowed(ScreenPermission.SUPPLIERS)) add(HubTile("ROUTE", "Supplier route", Icons.Default.CalendarMonth, NeoViolet, { push(SubRoute.Suppliers) }, hint = tx("Kis din kaun aata hai", "Which supplier comes which day"), keywords = "route din schedule", badge = if (summary.todayRouteSuppliers.isNotEmpty()) "${summary.todayRouteSuppliers.size}" else null, badgeColor = NeoViolet))
        if (allowed(ScreenPermission.SUPPLIERS)) add(HubTile("DUE_TODAY", tx("Aaj ka payment", "Today's payments"), Icons.Default.EventAvailable, NeoCoral, { push(SubRoute.Suppliers) }, hint = tx("Aaj dene wale bill", "Bills due today"), keywords = "due payment aaj cheque", badge = if (summary.todayDueAlerts.isNotEmpty()) "${summary.todayDueAlerts.size}" else null))
    }
    val stockTiles = buildList<HubTile> {
        if (allowed(ScreenPermission.STOCK)) add(HubTile("STOCK", ns.fStock, Icons.Default.Inventory2, NeoSky, { push(SubRoute.StockManager) }, hint = tx("Saara maal aur uski keemat", "All stock and its value"), keywords = "stock maal inventory product item", badge = if (summary.lowStockCount > 0) tx("${summary.lowStockCount} kam", "${summary.lowStockCount} low") else null))
        if (allowed(ScreenPermission.STOCK)) add(HubTile("ADD_PRODUCT", tx("Naya product", "New product"), Icons.Default.AddBox, NeoSun, { push(SubRoute.ProductEditor(null)) }, hint = tx("Item, rate aur stock jodo", "Add item, rate and stock"), keywords = "add product naya item"))
        if (allowed(ScreenPermission.STOCK)) add(HubTile("BULK_ADD", "Bulk stock", Icons.Default.Layers, NeoViolet, { push(SubRoute.BulkStockEntry) }, hint = tx("Ek saath bahut saara stock", "Lots of stock in one go"), keywords = "bulk ek saath stock entry"))
        if (allowed(ScreenPermission.STOCK)) add(HubTile("UNITS", ns.fTemplates, Icons.Default.Straighten, NeoMint, { push(SubRoute.UnitTemplates()) }, hint = "Piece, dozen, carton presets", keywords = "unit dozen carton peti"))
        add(HubTile("EXCHANGE", ns.fExchange, Icons.Default.SwapHoriz, NeoViolet, { push(SubRoute.StockExchange) }, hint = tx("Dukaan se dukaan maal udhar", "Shop-to-shop stock credit"), keywords = "exchange b2b udhar maal"))
        if (isBoss) add(HubTile("LAB", "Improvize lab", Icons.Default.Science, NeoSky, { push(SubRoute.ImprovizeStockLab) }, hint = tx("Weight aur 3-level tester", "Weight and 3-level tester"), keywords = "improvize weight lab"))
    }
    val businessTiles = buildList<HubTile> {
        add(HubTile("INSIGHTS", ns.fInsights, Icons.Default.Insights, NeoSun, { push(SubRoute.Insights) }, hint = "Charts, trend, AI forecast", keywords = "insights chart graph trend"))
        if (allowed(ScreenPermission.REPORTS)) add(HubTile("REPORTS", ns.fReports, Icons.Default.BarChart, NeoMint, { push(SubRoute.Reports) }, hint = tx("Munafa aur PDF report", "Profit and PDF reports"), keywords = "report pdf munafa profit"))
        if (isBoss) add(HubTile("STAFF", ns.fStaff, Icons.Default.Badge, NeoViolet, { push(SubRoute.Staff) }, hint = tx("Staff login, salary, hazri", "Staff login, salary, attendance"), keywords = "staff naukar salary hazri attendance login", badge = if (summary.pendingStaffCount > 0) "${summary.pendingStaffCount}" else null))
        add(HubTile("AI", ns.fAi, Icons.Default.AutoAwesome, NeoSky, { push(SubRoute.AiAssistant) }, hint = tx("Business salahkar se poochho", "Ask the business advisor"), keywords = "ai gemini salah advisor"))
        if (isWorkspaceOwnerBoss) add(HubTile("VAULT", ns.fVault, Icons.Default.Lock, NeoCoral, { push(SubRoute.FinanceVault) }, hint = tx("Bank A/C aur cards, PIN se band", "Bank A/C and cards, PIN locked"), keywords = "bank card vault account"))
        if (isWorkspaceOwnerBoss) add(HubTile("DOCS", ns.fDocuments, Icons.Default.Description, NeoSun, { push(SubRoute.ShopDocuments) }, hint = tx("GST, licence, rent ke papers", "GST, licence, rent papers"), keywords = "documents papers gst licence"))
        if (isWorkspaceOwnerBoss) add(HubTile("DESKTOP", ns.fConsole, Icons.Default.Computer, NeoSky, exportDesktopConsole, hint = tx("Computer par chalne wali file", "A file that runs on a computer"), keywords = "desktop computer pc html"))
        add(HubTile("DAILY_ALERT", "Daily alert", Icons.Default.NotificationsActive, NeoMint, sendDailyAlert, hint = tx("Aaj ka summary notification", "Today's summary notification"), keywords = "notification alert summary"))
    }
    val settingsTiles = buildList<HubTile> {
        if (allowed(ScreenPermission.PROFILE)) add(HubTile("PROFILE", tx("Dukaan profile", "Shop profile"), Icons.Default.Store, NeoSun, { push(SubRoute.Profile) }, hint = tx("Naam, UPI, GST, signature", "Name, UPI, GST, signature"), keywords = "profile shop naam upi gst signature address"))
        add(HubTile("THEME", if (darkModeEnabled) "Light mode" else "Dark mode", if (darkModeEnabled) Icons.Default.LightMode else Icons.Default.DarkMode, NeoViolet, { viewModel.setDarkMode(!darkModeEnabled) }, hint = tx("App ka rang badlo", "Change app colours"), keywords = "theme dark light raat din rang"))
        add(HubTile("LANGUAGE", tx("Bhasha", "Language"), Icons.Default.Translate, NeoSky, { showLanguageDialog = true }, hint = "English, हिन्दी, Hinglish", keywords = "language bhasha hindi english"))
        add(HubTile("PRINTER", "Printer", Icons.Default.Print, NeoMint, { showPrinterSetup = true }, hint = if (printerAddress.isBlank()) tx("Wi-Fi printer jodo", "Connect Wi-Fi printer") else tx("Juda: $printerAddress", "Connected: $printerAddress"), keywords = "printer print thermal wifi lan bill receipt", badge = if (printerAddress.isBlank()) null else "ON", badgeColor = NeoMint))
        add(HubTile("SHORTCUTS", "Shortcuts", Icons.Default.Dashboard, NeoMint, { showShortcutEditor = true }, hint = tx("Home ke shortcuts chuno", "Choose home shortcuts"), keywords = "shortcut home pin favourite"))
        add(HubTile("TRAINING", "Training tips", Icons.Default.School, NeoMint, { viewModel.setTrainingMode(!trainingMode) }, hint = if (trainingMode) tx("Abhi ON hai", "Currently ON") else tx("Abhi OFF hai", "Currently OFF"), keywords = "training help seekho tips", badge = if (trainingMode) "ON" else null, badgeColor = NeoMint))
        if (isWorkspaceOwnerBoss) add(HubTile("BOSS_PIN", "Boss PIN", Icons.Default.Key, NeoCoral, {
            changeOldPin = ""
            changeNewPin = ""
            showChangePinDialog = true
        }, hint = if (profile?.bossPin.isNullOrBlank()) tx("App par PIN lock lagao", "Lock the app with a PIN") else tx("PIN badlo", "Change PIN"), keywords = "pin lock password suraksha"))
        if (isWorkspaceOwnerBoss && !profile?.bossPin.isNullOrBlank()) add(HubTile("FORGOT_PIN", tx("PIN bhool gaye", "Forgot PIN"), Icons.Default.LockReset, NeoCoral, {
            forgotVerifyEmail = profile?.bossEmail?.ifBlank { userEmail } ?: userEmail
            forgotNewPin = ""
            showForgotPinDialog = true
        }, hint = tx("Email se naya PIN", "New PIN by email"), keywords = "forgot pin reset"))
        if (isWorkspaceOwnerBoss) add(HubTile("RESET_DATA", tx("Test data saaf", "Clear test data"), Icons.Default.RestartAlt, NeoCoral, {
            resetDataConfirmPin = ""
            showResetDataDialog = true
        }, hint = tx("Profile bachega, bills/products hatenge", "Profile stays, bills/products are removed"), keywords = "reset clear test data"))
        if (isWorkspaceOwnerBoss) add(HubTile("DELETE_ACCOUNT", "Account delete", Icons.Default.DeleteForever, NeoCoral, {
            deleteConfirmPin = ""
            showDeleteAccountDialog = true
        }, hint = tx("Saara data hamesha ke liye", "All data, permanently"), keywords = "delete account hatao"))
        add(HubTile("LOGOUT", "Logout", Icons.AutoMirrored.Filled.Logout, NeoCoral, signOutGoogle, hint = tx("Is phone se bahar niklo", "Sign out of this phone"), keywords = "logout sign out bahar"))
    }
    val hubSections = listOf(
        HubSection("billing", tx("Bikri-Kharid", "Sales & Purchase"), tx("bill banao, wapas lo", "make bills, returns"), NeoMint, billingTiles),
        HubSection("khata", tx("Lena-Dena", "Ledger"), tx("udhar, galla, supplier", "credit, cash, suppliers"), NeoSun, khataTiles),
        HubSection("stock", tx("Maal", "Stock"), "stock, product, units", NeoSky, stockTiles),
        HubSection("business", tx("Hisaab-Kitaab", "Business"), "insights, staff, papers", NeoViolet, businessTiles),
        HubSection("settings", tx("Setting & app", "Settings & app"), "look, PIN, logout", NeoCoral, settingsTiles)
    ).filter { it.tiles.isNotEmpty() }
    val settingsPageSections = hubSections.filter { it.key == "settings" } + listOf(
        HubSection("tools", "Tools", "units, desktop, alerts", NeoSky, (stockTiles + businessTiles).filter { it.key in setOf("UNITS", "LAB", "DESKTOP", "DAILY_ALERT", "VAULT", "DOCS") })
    ).filter { it.tiles.isNotEmpty() }
    val allHubTiles = hubSections.flatMap { it.tiles }
    val favouriteTiles = homeShortcuts.mapNotNull { key -> allHubTiles.firstOrNull { it.key == key } }
    val closeDrawerThen: (() -> Unit) -> Unit = { action ->
        scope.launch {
            drawerState.close()
            action()
        }
    }
    val drawerRows = buildList<HubTile> {
        addAll(allHubTiles.filter { it.key == "PROFILE" })
        add(HubTile("SETTINGS_PAGE", "Settings", Icons.Default.Settings, NeoViolet, { push(SubRoute.Settings) }, hint = "Saari settings ek jagah"))
        addAll(allHubTiles.filter { it.key in setOf("STAFF", "SHORTCUTS", "BOSS_PIN", "TRAINING", "DAILY_ALERT") })
    }.map { tile -> tile.copy(onClick = { closeDrawerThen(tile.onClick) }) }

    PrinterSetupDialog(
        visible = showPrinterSetup,
        address = printerAddress,
        paperMm = printerPaperMm,
        shopName = profile?.businessName.orEmpty().ifBlank { tx("Meri Dukaan", "My Shop") },
        onSave = { addr, mm -> viewModel.setPrinter(addr, mm) },
        onDismiss = { showPrinterSetup = false }
    )
    HubLanguageDialog(
        visible = showLanguageDialog,
        current = language,
        onSelect = { lang -> viewModel.setLanguage(lang, markSetupDone = true) },
        onDismiss = { showLanguageDialog = false }
    )

    // System back: go to the previous screen (screens with their own back step handle it first);
    // on the home screen, press back twice to leave the app.
    BackHandler(enabled = subRouteStack.isNotEmpty()) {
        if (subRouteStack.isNotEmpty()) subRouteStack.removeAt(subRouteStack.lastIndex)
    }
    var exitArmedAt by remember { mutableStateOf(0L) }
    BackHandler(enabled = subRouteStack.isEmpty()) {
        val now = System.currentTimeMillis()
        if (now - exitArmedAt < 2200L) {
            (context as? android.app.Activity)?.finish()
        } else {
            exitArmedAt = now
            android.widget.Toast.makeText(
                context,
                com.example.ui.util.tx("Bahar jaane ke liye back dobara dabao", "Press back again to exit"),
                android.widget.Toast.LENGTH_SHORT
            ).show()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .auroraMeshBackground(darkModeEnabled)
    ) {
        val topSubRoute = subRouteStack.lastOrNull()
        val popSubRoute: () -> Unit = {
            if (subRouteStack.isNotEmpty()) subRouteStack.removeAt(subRouteStack.lastIndex)
        }
        val navDepth = subRouteStack.size
        var lastNavDepth by remember { mutableIntStateOf(0) }
        val navForward = navDepth >= lastNavDepth
        SideEffect { lastNavDepth = navDepth }
        AnimatedContent(
            targetState = topSubRoute,
            transitionSpec = {
                val enterFrom: (Int) -> Int = { w -> if (navForward) (w * 0.30f).toInt() else -(w * 0.14f).toInt() }
                val exitTo: (Int) -> Int = { w -> if (navForward) -(w * 0.14f).toInt() else (w * 0.30f).toInt() }
                (slideInHorizontally(tween(360, easing = FastOutSlowInEasing), enterFrom) +
                    fadeIn(tween(280)) +
                    scaleIn(tween(360, easing = FastOutSlowInEasing), initialScale = if (navForward) 0.97f else 1.03f))
                    .togetherWith(
                        slideOutHorizontally(tween(320, easing = FastOutSlowInEasing), exitTo) +
                            fadeOut(tween(220)) +
                            scaleOut(tween(320), targetScale = if (navForward) 0.95f else 1.02f)
                    )
                    .apply { targetContentZIndex = if (navForward) 1f else -1f }
            },
            label = "root_navigation_transition"
        ) { route ->
            if (route != null) {
                when (route) {
                    is SubRoute.PurchaseBill -> {
                    val activeSupplier = parties.firstOrNull { it.id == selectedPurchaseSupplierId }
                    SubScreenScaffold(
                        title = strings.navPurchase,
                        subtitle = "SUPPLIER STOCK IN • MULTI-UNIT BILL",
                        onBack = {
                            if (purchaseCart.isNotEmpty()) {
                                viewModel.saveCartAsDraft(isSale = false, party = activeSupplier)
                            }
                            popSubRoute()
                        }
                    ) { innerModifier ->
                        Box(modifier = innerModifier.fillMaxSize()) {
                            PurchaseScreen(
                                strings = strings,
                                profile = profile,
                                productsState = productsState,
                                partiesState = partiesState,
                                transactionsState = transactionsState,
                                cart = purchaseCart,
                                isSaving = isSavingBill,
                                isBoss = isBoss,
                                trainingMode = trainingMode,
                                improvizedMode = improvizedStockApproved,
                                selectedSupplierId = selectedPurchaseSupplierId,
                                khataEntries = khataEntries,
                                drafts = purchaseDrafts,
                                onResumeDraft = { draft -> viewModel.restoreDraftToCart(draft, products) },
                                onDeleteDraft = { draftId -> viewModel.deleteBillDraft(isSale = false, draftId = draftId) },
                                onSaveDraftAndExit = { party, note, draftId ->
                                    viewModel.saveCartAsDraft(
                                        isSale = false,
                                        party = party,
                                        note = note,
                                        existingDraftId = draftId
                                    )
                                    popSubRoute()
                                },
                                onSelectSupplierId = { selectedPurchaseSupplierId = it },
                                onOpenCreateSupplier = {
                                    subRouteStack.add(SubRoute.AddParty("SUPPLIER", assignTarget = "PURCHASE"))
                                },
                                onOpenCreateProduct = {
                                    subRouteStack.add(SubRoute.ProductEditor(null, autoAddToPurchase = true))
                                },
                                onOpenBillHistory = {
                                    subRouteStack.add(SubRoute.BillHistory("PURCHASE"))
                                },
                                onOpenCalculator = { showQuickCalculator = true },
                                onAddToCart = { prod, lvl, qty ->
                                    viewModel.addToCart(isSale = false, product = prod, level = lvl, quantity = qty)
                                },
                                onUpdateCartItem = { idx, lvl, qty, custom, customText ->
                                    viewModel.updateCartItem(
                                        isSale = false,
                                        index = idx,
                                        level = lvl,
                                        quantity = qty,
                                        customPrice = custom,
                                        customRateText = customText
                                    )
                                },
                                onRemoveCartItem = { idx -> viewModel.removeFromCart(isSale = false, index = idx) },
                                onCompletePurchase = { billNo, dateMs, creditDays, mode, paid, party, note, splitCash, splitUpi, dueOverrideMs, couponAmt, couponNote, activeDraftId ->
                                    val grossTotal = purchaseCart.sumOf { it.lineTotalPurchase }
                                    val expectedTotal = (grossTotal - couponAmt.coerceIn(0.0, grossTotal)).coerceAtLeast(0.0)
                                    viewModel.completeBill(
                                        isSale = false,
                                        billNumber = billNo,
                                        billDateMs = dateMs,
                                        creditDays = creditDays,
                                        paymentMode = mode,
                                        paidAmount = paid,
                                        party = party,
                                        note = note,
                                        splitCashAmount = splitCash,
                                        splitUpiAmount = splitUpi,
                                        dueDateOverrideMs = dueOverrideMs,
                                        couponAmount = couponAmt,
                                        couponNote = couponNote,
                                        activeDraftId = activeDraftId
                                    ) {
                                        IbmsNotificationHelper.notifyBillSaved(
                                            context = context,
                                            isSale = false,
                                            billNumber = billNo,
                                            partyName = party?.name ?: "Supplier",
                                            totalAmount = expectedTotal,
                                            udharAmount = (expectedTotal - paid).coerceAtLeast(0.0)
                                        )
                                        popSubRoute()
                                    }
                                },
                                partyTags = partyTagMap,
                                partyCategories = partyCategories,
                                onSetPartyTags = { id, tags ->
                                    val next = partyTagMap.toMutableMap().apply { if (tags.isEmpty()) remove(id) else put(id, tags.distinct()) }
                                    viewModel.setPartyTagsJson(PartyTags.toJson(next))
                                },
                                onSetPartyCategories = { viewModel.setPartyCategories(it) }
                            )
                        }
                    }
                }

                is SubRoute.SalesBill -> {
                    val activeCustomer = parties.firstOrNull { it.id == selectedSaleCustomerId }
                    SubScreenScaffold(
                        title = strings.navSales,
                        subtitle = "CUSTOMER INVOICE • THERMAL RECEIPT",
                        onBack = {
                            if (saleCart.isNotEmpty()) {
                                viewModel.saveCartAsDraft(isSale = true, party = activeCustomer)
                            }
                            popSubRoute()
                        }
                    ) { innerModifier ->
                        Box(modifier = innerModifier.fillMaxSize()) {
                            SalesScreen(
                                strings = strings,
                                profile = profile,
                                productsState = productsState,
                                partiesState = partiesState,
                                transactionsState = transactionsState,
                                staffList = staffList,
                                cart = saleCart,
                                isSaving = isSavingBill,
                                isBoss = isBoss,
                                trainingMode = trainingMode,
                                improvizedMode = improvizedStockApproved,
                                selectedCustomerId = selectedSaleCustomerId,
                                khataEntries = khataEntries,
                                drafts = salesDrafts,
                                onResumeDraft = { draft -> viewModel.restoreDraftToCart(draft, products) },
                                onDeleteDraft = { draftId -> viewModel.deleteBillDraft(isSale = true, draftId = draftId) },
                                onSaveDraftAndExit = { party, note, draftId ->
                                    viewModel.saveCartAsDraft(
                                        isSale = true,
                                        party = party,
                                        note = note,
                                        existingDraftId = draftId
                                    )
                                    popSubRoute()
                                },
                                onSelectCustomerId = { selectedSaleCustomerId = it },
                                onOpenCreateCustomer = {
                                    subRouteStack.add(SubRoute.AddParty("CUSTOMER", assignTarget = "SALES"))
                                },
                                onOpenBillHistory = {
                                    subRouteStack.add(SubRoute.BillHistory("SALE"))
                                },
                                onOpenUpiCollections = {
                                    subRouteStack.add(SubRoute.PaymentCollections)
                                },
                                onOpenCalculator = { showQuickCalculator = true },
                                onVerifyBossPin = viewModel::verifyBossPin,
                                onAddToCart = { prod, lvl, qty ->
                                    viewModel.addToCart(isSale = true, product = prod, level = lvl, quantity = qty)
                                },
                                onUpdateCartItem = { idx, lvl, qty, custom, customText ->
                                    viewModel.updateCartItem(
                                        isSale = true,
                                        index = idx,
                                        level = lvl,
                                        quantity = qty,
                                        customPrice = custom,
                                        customRateText = customText
                                    )
                                },
                                onRemoveCartItem = { idx -> viewModel.removeFromCart(isSale = true, index = idx) },
                                onCompleteSale = { billNo, dateMs, creditDays, mode, paid, party, note, upiMeta, splitCash, splitUpi, couponAmt, couponNote, activeDraftId ->
                                    val cartSnapshot = saleCart.toList()
                                    val grossTotal = cartSnapshot.sumOf { it.lineTotalSale }
                                    val cleanCoupon = couponAmt.coerceIn(0.0, grossTotal)
                                    val expectedTotal = (grossTotal - cleanCoupon).coerceAtLeast(0.0)
                                    val netUdhar = (expectedTotal - paid).coerceAtLeast(0.0)
                                    val excessAdv = (paid - expectedTotal).coerceAtLeast(0.0)
                                    viewModel.completeBill(
                                        isSale = true,
                                        billNumber = billNo,
                                        billDateMs = dateMs,
                                        creditDays = creditDays,
                                        paymentMode = mode,
                                        paidAmount = paid,
                                        party = party,
                                        note = note,
                                        splitCashAmount = splitCash,
                                        splitUpiAmount = splitUpi,
                                        couponAmount = cleanCoupon,
                                        couponNote = couponNote,
                                        activeDraftId = activeDraftId
                                    ) { txnId ->
                                        val partyLabel = party?.name?.ifBlank { "Walk-in Cash" } ?: "Walk-in Cash"
                                        val lineSnapshots = cartSnapshot.map { line ->
                                            BillLineSnapshot(
                                                productId = line.product.id,
                                                itemCode = line.product.itemCode,
                                                productName = line.product.name,
                                                unitLevel = line.unitLevel.levelNumber,
                                                unitName = line.unitName,
                                                quantity = line.quantity,
                                                piecesPerUnit = line.product.piecesInLevel(line.unitLevel),
                                                rate = line.unitPrice,
                                                costRate = line.product.effectiveCpForLevel(line.unitLevel),
                                                mrp = line.product.effectiveMrpForLevel(line.unitLevel),
                                                lineTotal = line.lineTotalSale
                                            )
                                        }
                                        val dueMs = if (creditDays > 0) dateMs + creditDays * 24L * 60L * 60L * 1000L else dateMs
                                        fallbackCompletedSaleTxn = BusinessTransaction(
                                            id = txnId,
                                            type = "SALE",
                                            billNumber = billNo,
                                            billDateMs = dateMs,
                                            creditDays = creditDays,
                                            dueDateMs = dueMs,
                                            partyId = party?.id.orEmpty(),
                                            partyName = partyLabel,
                                            paymentMode = mode,
                                            paymentStatus = when {
                                                netUdhar <= 0.5 -> "PAID"
                                                paid > 0.5 -> "PARTIAL"
                                                else -> "PENDING"
                                            },
                                            totalAmount = expectedTotal,
                                            paidAmount = paid,
                                            udharAmount = netUdhar,
                                            couponAmount = cleanCoupon,
                                            couponNote = couponNote,
                                            excessAdvanceAmount = excessAdv,
                                            staffName = activeStaff?.name ?: "Boss",
                                            note = note,
                                            itemsSummary = cartSnapshot.joinToString(", ") { "${it.quantity} ${it.unitName} ${it.product.name}" }.take(600),
                                            lineItemsJson = BusinessTransaction.encodeLineItems(lineSnapshots)
                                        )
                                        completedSaleTxnId = txnId

                                        if (upiMeta != null && upiMeta.amount > 0.0) {
                                            viewModel.recordPaymentCollection(
                                                transactionId = txnId,
                                                billNumber = billNo,
                                                partyName = partyLabel,
                                                amount = upiMeta.amount,
                                                sourceApp = upiMeta.sourceApp,
                                                verificationMode = upiMeta.verificationMode,
                                                referenceNote = upiMeta.referenceNote,
                                                collectedAtMs = upiMeta.collectedAtMs
                                            )
                                        } else if (mode == "UPI" && paid > 0.0) {
                                            viewModel.recordPaymentCollection(
                                                transactionId = txnId,
                                                billNumber = billNo,
                                                partyName = partyLabel,
                                                amount = paid,
                                                sourceApp = "UPI_QR",
                                                verificationMode = "MANUAL",
                                                referenceNote = note
                                            )
                                        }
                                        IbmsNotificationHelper.notifyBillSaved(
                                            context = context,
                                            isSale = true,
                                            billNumber = billNo,
                                            partyName = partyLabel,
                                            totalAmount = expectedTotal,
                                            udharAmount = netUdhar
                                        )
                                    }
                                },
                                partyTags = partyTagMap,
                                partyCategories = partyCategories,
                                onSetPartyTags = { id, tags ->
                                    val next = partyTagMap.toMutableMap().apply { if (tags.isEmpty()) remove(id) else put(id, tags.distinct()) }
                                    viewModel.setPartyTagsJson(PartyTags.toJson(next))
                                },
                                onSetPartyCategories = { viewModel.setPartyCategories(it) }
                            )
                        }
                    }
                }

                is SubRoute.StockManager -> {
                    SubScreenScaffold(
                        title = strings.navStock,
                        subtitle = "MULTI-UNIT INVENTORY • HEALTH & MARGIN",
                        onBack = popSubRoute
                    ) { innerModifier ->
                        Box(modifier = innerModifier.fillMaxSize()) {
                            NeoStockScreen(
                                strings = strings,
                                productsState = productsState,
                                isBoss = isBoss,
                                trainingMode = trainingMode,
                                improvizedMode = improvizedStockApproved,
                                onOpenAddProduct = { subRouteStack.add(SubRoute.ProductEditor(null)) },
                                onOpenBulkAdd = { subRouteStack.add(SubRoute.BulkStockEntry) },
                                onOpenEditProduct = { prod -> subRouteStack.add(SubRoute.ProductEditor(prod.id)) },
                                onOpenProductDetail = { prod -> subRouteStack.add(SubRoute.ProductDetail(prod.id)) },
                                onAdjustStock = viewModel::adjustStock,
                                onDeleteProduct = { id -> viewModel.deleteProduct(id) }
                            )
                        }
                    }
                }

                is SubRoute.BulkStockEntry -> {
                    BulkStockEntryScreen(
                        strings = strings,
                        profile = profile,
                        existingProducts = products,
                        unitTemplates = unitTemplates,
                        isSaving = isSavingBill,
                        improvizedMode = improvizedStockApproved,
                        onSaveBulk = { newProducts ->
                            viewModel.saveProductsBulk(newProducts) {
                                popSubRoute()
                            }
                        },
                        onBack = popSubRoute
                    )
                }

                is SubRoute.Cashbook -> {
                    SubScreenScaffold(
                        title = strings.navCashbook,
                        subtitle = "LIVE GALLA • CASH IN & EXPENSES",
                        onBack = popSubRoute
                    ) { innerModifier ->
                        Box(modifier = innerModifier.fillMaxSize()) {
                            CashbookScreen(
                                strings = strings,
                                cashbookState = cashbookState,
                                parties = parties,
                                isBoss = isBoss,
                                trainingMode = trainingMode,
                                onOpenAddCashEntry = { subRouteStack.add(SubRoute.AddCashEntry) },
                                onQuickPartySettle = { party, amt, mode, note ->
                                    val eType = if (party.partyType == "SUPPLIER") "PAYMENT_PAID" else "PAYMENT_RECEIVED"
                                    viewModel.recordKhataEntry(
                                        party = party,
                                        entryType = eType,
                                        amount = amt,
                                        note = note,
                                        alsoLogCashbook = true,
                                        paymentMode = mode
                                    ) {}
                                },
                                onDeleteCashEntry = viewModel::deleteCashbookEntry
                            )
                        }
                    }
                }

                is SubRoute.Suppliers -> {
                    Box(Modifier.fillMaxSize()) {
                        NeoKhataListScreen(
                            language = language,
                            isSupplierBook = true,
                            partiesState = partiesState,
                            transactions = transactions,
                            khataEntries = khataEntries,
                            profile = profile,
                            partyTags = partyTagMap,
                            categories = partyCategories,
                            onSetPartyTags = { id, tags ->
                                val next = partyTagMap.toMutableMap().apply { if (tags.isEmpty()) remove(id) else put(id, tags.distinct()) }
                                viewModel.setPartyTagsJson(PartyTags.toJson(next))
                            },
                            onSetCategories = { viewModel.setPartyCategories(it) },
                            onOpenAddParty = { subRouteStack.add(SubRoute.AddParty("SUPPLIER")) },
                            onOpenPartyDetail = { party -> subRouteStack.add(SubRoute.PartyDetail(party.id)) },
                            onBack = popSubRoute,
                            onRecordEntry = { p, eType, amt, note, dateMs ->
                                viewModel.recordKhataEntry(party = p, entryType = eType, amount = amt, note = note, alsoLogCashbook = true, entryDateMs = dateMs) {}
                                Toast.makeText(context, (if (eType.startsWith("PAYMENT")) tx("Jama likh liya ✓ ", "Payment saved ✓ ") else tx("Udhar likh liya ✓ ", "Credit saved ✓ ")) + com.example.ui.util.formatInr(amt), Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }

                is SubRoute.Customers -> {
                    Box(Modifier.fillMaxSize()) {
                        NeoKhataListScreen(
                            language = language,
                            isSupplierBook = false,
                            partiesState = partiesState,
                            transactions = transactions,
                            khataEntries = khataEntries,
                            profile = profile,
                            partyTags = partyTagMap,
                            categories = partyCategories,
                            onSetPartyTags = { id, tags ->
                                val next = partyTagMap.toMutableMap().apply { if (tags.isEmpty()) remove(id) else put(id, tags.distinct()) }
                                viewModel.setPartyTagsJson(PartyTags.toJson(next))
                            },
                            onSetCategories = { viewModel.setPartyCategories(it) },
                            onOpenAddParty = { subRouteStack.add(SubRoute.AddParty("CUSTOMER")) },
                            onOpenPartyDetail = { party -> subRouteStack.add(SubRoute.PartyDetail(party.id)) },
                            onBack = popSubRoute,
                            onRecordEntry = { p, eType, amt, note, dateMs ->
                                viewModel.recordKhataEntry(party = p, entryType = eType, amount = amt, note = note, alsoLogCashbook = true, entryDateMs = dateMs) {}
                                Toast.makeText(context, (if (eType.startsWith("PAYMENT")) tx("Jama likh liya ✓ ", "Payment saved ✓ ") else tx("Udhar likh liya ✓ ", "Credit saved ✓ ")) + com.example.ui.util.formatInr(amt), Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }

                is SubRoute.Reports -> {
                    SubScreenScaffold(
                        title = strings.navReports,
                        subtitle = "PROFIT • GST • LEDGER STATEMENTS",
                        onBack = popSubRoute
                    ) { innerModifier ->
                        Box(modifier = innerModifier.fillMaxSize()) {
                            ReportsScreen(
                                strings = strings,
                                profile = profile,
                                products = products,
                                transactions = transactions,
                                cashbook = cashbookEntries,
                                parties = parties,
                                onOpenBillHistory = { subRouteStack.add(SubRoute.BillHistory("ALL")) },
                                onOpenProductDetail = { prod -> subRouteStack.add(SubRoute.ProductDetail(prod.id)) }
                            )
                        }
                    }
                }

                is SubRoute.Profile -> {
                    SubScreenScaffold(
                        title = strings.navProfile,
                        subtitle = "BUSINESS PROFILE • GST • SIGNATURE",
                        onBack = popSubRoute
                    ) { innerModifier ->
                        Box(modifier = innerModifier.fillMaxSize()) {
                            ProfileScreen(
                                strings = strings,
                                workspaceOwnerUid = workspaceOwnerUid,
                                profileState = profileState,
                                staffState = staffState,
                                activeStaff = activeStaff,
                                trainingMode = trainingMode,
                                onSaveProfile = { updated -> viewModel.saveProfile(updated) },
                                onOpenSignaturePad = { initial -> subRouteStack.add(SubRoute.SignaturePad(initial)) },
                                onOpenStaffApprovals = { subRouteStack.add(SubRoute.StaffApprovals) },
                                onOpenSettingsTraining = { subRouteStack.add(SubRoute.SettingsTraining) },
                                onSwitchOperator = { viewModel.switchToOperatorPortal() },
                                onSignOut = signOutGoogle
                            )
                        }
                    }
                }

                is SubRoute.ProductEditor -> {
                    val existing = products.firstOrNull { it.id == route.productId }
                    val defaultPurchaseSupplierName = if (route.autoAddToPurchase) {
                        parties.firstOrNull { it.id == selectedPurchaseSupplierId }?.name.orEmpty()
                    } else ""
                    LaunchedEffect(route.productId, route.autoAddToPurchase) {
                        viewModel.initProductEditorDraft(
                            editingProduct = existing,
                            autoAddToPurchase = route.autoAddToPurchase,
                            profile = profile,
                            existingProducts = products,
                            defaultSupplierName = defaultPurchaseSupplierName
                        )
                    }
                    ProductEditorScreen(
                        strings = strings,
                        initialProduct = existing,
                        existingProducts = products,
                        profile = profile,
                        trainingMode = trainingMode,
                        improvizedMode = improvizedStockApproved,
                        isBoss = isBoss,
                        isSaving = isSavingBill,
                        unitTemplates = unitTemplates,
                        draft = productEditorDraft,
                        onUpdateDraft = viewModel::updateProductEditorDraft,
                        lockZeroOpeningStock = route.autoAddToPurchase && existing == null,
                        onOpenUnitManagement = {
                            subRouteStack.add(SubRoute.UnitTemplates(fromProductEditor = true))
                        },
                        onSaveAsUnitTemplate = { tmpl -> viewModel.saveUnitTemplate(tmpl) },
                        onAddCustomCategoryRange = { catName, startCode ->
                            viewModel.addCustomCategoryRange(catName, startCode)
                        },
                        onOpenCalculator = { showQuickCalculator = true },
                        onSwitchToEditProduct = { existingMatch ->
                            viewModel.clearProductEditorDraft()
                            val keepPurchase = route.autoAddToPurchase
                            popSubRoute()
                            subRouteStack.add(SubRoute.ProductEditor(existingMatch.id, keepPurchase))
                        },
                        onReplaceProduct = { oldId, newProd ->
                            viewModel.replaceProductPermanently(oldId, newProd) { saved ->
                                if (route.autoAddToPurchase) {
                                    viewModel.addToCart(
                                        isSale = false,
                                        product = saved,
                                        level = saved.highestLevel(),
                                        quantity = 1L
                                    )
                                }
                                popSubRoute()
                            }
                        },
                        onSave = { prod ->
                            if (route.autoAddToPurchase && existing == null) {
                                // CRITICAL FIX: Stage in purchase cart memory only — zero phantom Stock & zero double-count!
                                viewModel.clearProductEditorDraft()
                                viewModel.stageNewProductForPurchase(prod)
                                popSubRoute()
                            } else {
                                viewModel.saveProduct(prod) { saved ->
                                    viewModel.clearProductEditorDraft()
                                    if (route.autoAddToPurchase) {
                                        viewModel.addToCart(
                                            isSale = false,
                                            product = saved,
                                            level = saved.highestLevel(),
                                            quantity = 1L
                                        )
                                    }
                                    popSubRoute()
                                }
                            }
                        },
                        onDelete = if (isBoss && existing != null) {
                            { id ->
                                viewModel.deleteProduct(id) {
                                    viewModel.clearProductEditorDraft()
                                    popSubRoute()
                                }
                            }
                        } else null,
                        onBack = {
                            viewModel.clearProductEditorDraft()
                            popSubRoute()
                        }
                    )
                }

                is SubRoute.ProductDetail -> {
                    val prod = products.firstOrNull { it.id == route.productId }
                    if (prod == null) {
                        LaunchedEffect(Unit) { popSubRoute() }
                    } else {
                        ProductDetailScreen(
                            strings = strings,
                            product = prod,
                            transactions = transactions,
                            isBoss = isBoss,
                            improvizedMode = improvizedStockApproved,
                            onOpenEditProduct = { subRouteStack.add(SubRoute.ProductEditor(prod.id)) },
                            onOpenBillDetail = { txnId -> subRouteStack.add(SubRoute.InvoiceDetail(txnId)) },
                            onBack = popSubRoute
                        )
                    }
                }

                is SubRoute.AddParty -> {
                    val existingParty = route.partyId?.let { id -> parties.firstOrNull { it.id == id } }
                    AddPartyScreen(
                        strings = strings,
                        language = language,
                        partyType = route.partyType,
                        existingParty = existingParty,
                        onSave = { newParty ->
                            viewModel.saveParty(newParty) { saved ->
                                when (route.assignTarget) {
                                    "PURCHASE" -> selectedPurchaseSupplierId = saved.id
                                    "SALES" -> selectedSaleCustomerId = saved.id
                                }
                                popSubRoute()
                            }
                        },
                        onBack = popSubRoute
                    )
                }

                is SubRoute.AddCashEntry -> {
                    AddCashEntryScreen(
                        strings = strings,
                        onSave = { type, amt, mode, cat, desc ->
                            viewModel.addCashbookEntry(type, amt, mode, cat, desc) {
                                popSubRoute()
                            }
                        },
                        onBack = popSubRoute
                    )
                }

                is SubRoute.PartyDetail -> {
                    val party = parties.firstOrNull { it.id == route.partyId }
                    if (party == null) {
                        LaunchedEffect(Unit) { popSubRoute() }
                    } else {
                        val sameTypeParties = remember(parties, party.partyType) {
                            parties.filter { it.partyType == party.partyType }.sortedBy { it.name.lowercase() }
                        }
                        val recordEntry: (String, Double, String, Long) -> Unit = { eType, amt, note, dateMs ->
                            viewModel.recordKhataEntry(
                                party = party,
                                entryType = eType,
                                amount = amt,
                                note = note,
                                alsoLogCashbook = true,
                                entryDateMs = dateMs
                            ) {}
                            Toast.makeText(
                                context,
                                when (eType) {
                                    "PAYMENT_RECEIVED" -> tx("Jama ho gaya ✓ ", "Payment saved ✓ ")
                                    "PAYMENT_PAID" -> tx("Paisa diya likh liya ✓ ", "Payment saved ✓ ")
                                    else -> tx("Udhar likh liya ✓ ", "Credit saved ✓ ")
                                } + com.example.ui.util.formatInr(amt),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        if (fullReportPartyId != party.id) {
                            com.example.ui.screens.NeoPartyLedgerScreen(
                                language = language,
                                party = party,
                                profile = profile,
                                partyTransactions = transactions.filter { it.partyId == party.id },
                                partyEntries = khataEntries.filter { it.partyId == party.id },
                                onOpenBillDetail = { txnId -> subRouteStack.add(SubRoute.InvoiceDetail(txnId)) },
                                onRecordEntry = recordEntry,
                                onNewBill = {
                                    if (party.partyType == "SUPPLIER") {
                                        selectedPurchaseSupplierId = party.id
                                        subRouteStack.add(SubRoute.PurchaseBill)
                                    } else {
                                        selectedSaleCustomerId = party.id
                                        subRouteStack.add(SubRoute.SalesBill)
                                    }
                                },
                                onEditParty = { subRouteStack.add(SubRoute.AddParty(party.partyType, partyId = party.id)) },
                                onOpenFullReport = { fullReportPartyId = party.id },
                                onBack = popSubRoute
                            )
                        } else
                        PartyDetailScreen(
                            strings = strings,
                            language = language,
                            party = party,
                            profile = profile,
                            partyTransactions = transactions.filter { it.partyId == party.id },
                            partyEntries = khataEntries.filter { it.partyId == party.id },
                            allSameTypeParties = sameTypeParties,
                            onSelectParty = { picked ->
                                if (subRouteStack.isNotEmpty()) {
                                    subRouteStack[subRouteStack.lastIndex] = SubRoute.PartyDetail(picked.id)
                                }
                            },
                            onOpenBillDetail = { txnId -> subRouteStack.add(SubRoute.InvoiceDetail(txnId)) },
                            onOpenSettleBill = { txn -> subRouteStack.add(SubRoute.BillSettlement(txn.id)) },
                            onRecordManualEntry = { eType, amt, note, dateMs ->
                                viewModel.recordKhataEntry(
                                    party = party,
                                    entryType = eType,
                                    amount = amt,
                                    note = note,
                                    alsoLogCashbook = true,
                                    entryDateMs = dateMs
                                ) {}
                            },
                            onEditParty = { editing ->
                                subRouteStack.add(SubRoute.AddParty(editing.partyType, partyId = editing.id))
                            },
                            onBack = { fullReportPartyId = null }
                        )
                    }
                }

                is SubRoute.BillSettlement -> {
                    val txn = transactions.firstOrNull { it.id == route.txnId }
                    if (txn == null) {
                        LaunchedEffect(Unit) { popSubRoute() }
                    } else {
                        val linkedParty = parties.firstOrNull { it.id == txn.partyId }
                        BillSettlementScreen(
                            strings = strings,
                            txn = txn,
                            onSettle = { amt, mode, note ->
                                viewModel.settleTransactionBill(txn, linkedParty, amt, mode, note) {
                                    popSubRoute()
                                }
                            },
                            onBack = popSubRoute
                        )
                    }
                }

                is SubRoute.InvoiceDetail -> {
                    val txn = transactions.firstOrNull { it.id == route.txnId }
                    if (txn == null) {
                        LaunchedEffect(Unit) { popSubRoute() }
                    } else {
                        val linkedParty = parties.firstOrNull { it.id == txn.partyId }
                        InvoiceDetailScreen(
                            strings = strings,
                            language = language,
                            txn = txn,
                            profile = profile,
                            party = linkedParty,
                            isBoss = isBoss,
                            onOpenSettleBill = { t -> subRouteStack.add(SubRoute.BillSettlement(t.id)) },
                            onOpenEditBill = { t -> subRouteStack.add(SubRoute.EditBill(t.id)) },
                            onBack = popSubRoute,
                            partyTransactions = if (txn.partyId.isBlank()) listOf(txn) else transactions.filter { it.partyId == txn.partyId },
                            partyEntries = if (txn.partyId.isBlank()) emptyList() else khataEntries.filter { it.partyId == txn.partyId },
                            onPrint = { t -> printPreviewTxn = t }
                        )
                    }
                }

                is SubRoute.BillHistory -> {
                    BillHistoryScreen(
                        strings = strings,
                        transactions = transactions,
                        initialFilter = route.initialFilter,
                        onOpenBillDetail = { txnId -> subRouteStack.add(SubRoute.InvoiceDetail(txnId)) },
                        onOpenEditBill = { t -> subRouteStack.add(SubRoute.EditBill(t.id)) },
                        onBack = popSubRoute
                    )
                }

                is SubRoute.EditBill -> {
                    val txn = transactions.firstOrNull { it.id == route.txnId }
                    if (txn == null) {
                        LaunchedEffect(Unit) { popSubRoute() }
                    } else {
                        EditBillScreen(
                            strings = strings,
                            txn = txn,
                            profile = profile,
                            products = products,
                            parties = parties,
                            isSaving = isSavingBill,
                            isBoss = isBoss,
                            onVerifyBossPin = viewModel::verifyBossPin,
                            onOpenCreateParty = { pType -> subRouteStack.add(SubRoute.AddParty(pType)) },
                            onSaveEditedBill = { bNo, bDate, cDays, cartItems, mode, paid, party, note, cAmt, cNote ->
                                viewModel.editExistingBill(
                                    oldTxn = txn,
                                    billNumber = bNo,
                                    billDateMs = bDate,
                                    creditDays = cDays,
                                    newCartItems = cartItems,
                                    paymentMode = mode,
                                    paidAmount = paid,
                                    newParty = party,
                                    note = note,
                                    couponAmount = cAmt,
                                    couponNote = cNote
                                ) {
                                    popSubRoute()
                                }
                            },
                            onBack = popSubRoute,
                            usedBillNumbers = remember(transactions, txn.id) {
                                transactions.asSequence().filter { it.type == txn.type && it.id != txn.id }.map { it.billNumber.trim().lowercase() }.toSet()
                            }
                        )
                    }
                }

                is SubRoute.SignaturePad -> {
                    SignaturePadScreen(
                        title = strings.ownerSignature,
                        initialStrokes = route.initialStrokes,
                        clearLabel = strings.clearSignature,
                        saveLabel = strings.save,
                        onSave = { strokes ->
                            val base = profile ?: BusinessProfile()
                            viewModel.saveProfile(base.copy(signatureStrokes = strokes)) {
                                popSubRoute()
                            }
                        },
                        onBack = popSubRoute
                    )
                }

                is SubRoute.StaffApprovals -> {
                    StaffManagementScreen(
                        strings = strings,
                        language = language,
                        shopCode = shopCode,
                        transactions = transactions,
                        profile = profile,
                        staffList = staffList,
                        staffExpenses = staffExpenses,
                        staffAttendance = staffAttendance,
                        parties = parties,
                        activeStaffId = activeStaff?.id,
                        onCreateDirectStaff = { name, phone, email, pwd, role, perms, monthlySalary ->
                            val parsedPerms = perms.mapNotNull { runCatching { ScreenPermission.valueOf(it) }.getOrNull() }
                            viewModel.createApprovedStaffByBoss(name, phone, email, pwd, role, parsedPerms, monthlySalary)
                        },
                        onApproveStaff = { staff, perms ->
                            val parsedPerms = perms.mapNotNull { runCatching { ScreenPermission.valueOf(it) }.getOrNull() }
                            viewModel.approveStaffMember(staff, parsedPerms)
                        },
                        onRejectStaff = viewModel::rejectStaffMember,
                        onDeleteStaff = { staffId ->
                            staffList.firstOrNull { it.id == staffId }?.let(viewModel::deleteStaffMember)
                        },
                        onEnsureLinkedCustomer = { staff -> viewModel.ensureLinkedCustomerForStaff(staff) },
                        onOpenLinkedCustomerKhata = { partyId -> subRouteStack.add(SubRoute.PartyDetail(partyId)) },
                        onStartSaleForStaff = { partyId ->
                            viewModel.clearCart(true)
                            selectedSaleCustomerId = partyId
                            subRouteStack.clear()
                            subRouteStack.add(SubRoute.SalesBill)
                        },
                        onSetAttendance = viewModel::setStaffAttendance,
                        onUpdateSalarySetup = { staff, monthlySalary, startMs, absentDays ->
                            viewModel.updateStaffSalarySetup(staff, monthlySalary, startMs, absentDays)
                        },
                        onAddStaffExpense = { staff, type, amount, note, logCashbook ->
                            viewModel.addStaffExpense(staff, type, amount, note, logCashbook)
                        },
                        onDeleteStaffExpense = viewModel::deleteStaffExpense,
                        onSettleSalaryCycle = { staff, unsettled, payableDays, netPayable, note, logCashbook ->
                            viewModel.settleStaffSalaryCycle(staff, unsettled, payableDays, netPayable, note, logCashbook)
                        },
                        onSwitchToStaff = { id ->
                            viewModel.switchActiveStaff(id)
                            subRouteStack.clear()
                        },
                        onBack = popSubRoute
                    )
                }

                is SubRoute.ShopDocuments -> {
                    ShopDocumentsScreen(
                        strings = strings,
                        isBoss = isWorkspaceOwnerBoss,
                        documentsState = shopDocumentsState,
                        onSaveDocument = { doc -> viewModel.saveShopDocument(doc) },
                        onDeleteDocument = viewModel::deleteShopDocument,
                        onBack = popSubRoute
                    )
                }

                is SubRoute.SettingsTraining -> {
                    SettingsTrainingScreen(
                        strings = strings,
                        language = language,
                        trainingModeEnabled = trainingMode,
                        isBoss = isWorkspaceOwnerBoss,
                        onSelectLanguage = { lang -> viewModel.setLanguage(lang, markSetupDone = true) },
                        onToggleTrainingMode = viewModel::setTrainingMode,
                        onRequestResetData = {
                            resetDataConfirmPin = ""
                            showResetDataDialog = true
                        },
                        onBack = popSubRoute
                    )
                }

                is SubRoute.ImprovizeStockLab -> {
                    ImprovizeStockLabScreen(
                        isApprovedLive = improvizedStockApproved,
                        profile = profile,
                        onSetApproved = viewModel::setImprovizedStockApproved,
                        onBack = popSubRoute
                    )
                }

                is SubRoute.PaymentCollections -> {
                    PaymentCollectionsScreen(
                        collectionsState = paymentCollectionsState,
                        upiId = profile?.upiId.orEmpty(),
                        shopName = profile?.businessName.orEmpty(),
                        onAddManualCollection = { pName, amt, app, ref ->
                            viewModel.recordPaymentCollection(
                                transactionId = "",
                                billNumber = "Counter",
                                partyName = pName.ifBlank { "Walk-in Cash" },
                                amount = amt,
                                sourceApp = app,
                                verificationMode = "MANUAL",
                                referenceNote = ref
                            )
                        },
                        onAddQrCollection = { pName, amt, app, vMode, ref ->
                            viewModel.recordPaymentCollection(
                                transactionId = "",
                                billNumber = "Custom QR",
                                partyName = pName.ifBlank { "Counter QR Customer" },
                                amount = amt,
                                sourceApp = app,
                                verificationMode = vMode,
                                referenceNote = ref
                            )
                        },
                        onOpenTransaction = { txnId -> subRouteStack.add(SubRoute.InvoiceDetail(txnId)) },
                        onBack = popSubRoute
                    )
                }

                is SubRoute.UnitTemplates -> {
                    UnitTemplatesScreen(
                        strings = strings,
                        templatesState = unitTemplatesState,
                        isBoss = isBoss,
                        trainingMode = trainingMode,
                        onSelectTemplate = if (route.fromProductEditor) {
                            { tmpl ->
                                viewModel.applyUnitTemplateToDraft(tmpl)
                                popSubRoute()
                            }
                        } else null,
                        onSaveTemplate = { tmpl -> viewModel.saveUnitTemplate(tmpl) },
                        onDeleteTemplate = viewModel::deleteUnitTemplate,
                        onBack = popSubRoute
                    )
                }

                is SubRoute.StockExchange -> {
                    SubScreenScaffold(
                        title = "B2B Stock Exchange",
                        subtitle = tx("SAMAN KE BADLE SAMAN / CASH", "GOODS FOR GOODS / CASH"),
                        onBack = popSubRoute
                    ) { innerModifier ->
                        StockExchangeScreen(
                            exchangesState = stockExchangesState,
                            products = products,
                            profile = profile,
                            isBoss = isBoss,
                            improvizedMode = improvizedStockApproved,
                            onCreateExchange = { entry -> viewModel.createStockExchange(entry) },
                            onSettleWithGoods = { entry, pieces, note ->
                                viewModel.settleExchangeWithGoods(entry, pieces, note)
                            },
                            onSettleWithCash = { entry, cash, mode, note ->
                                viewModel.settleExchangeWithCash(entry, cash, mode, note)
                            },
                            onDeleteExchange = viewModel::deleteStockExchange,
                            onShowMessage = { msg ->
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            },
                            modifier = innerModifier.fillMaxSize()
                        )
                    }
                }

                is SubRoute.ReturnNotes -> {
                    SubScreenScaffold(
                        title = "Credit & Debit Notes",
                        subtitle = "SALES & PURCHASE RETURNS",
                        onBack = popSubRoute
                    ) { innerModifier ->
                        ReturnNotesScreen(
                            returnNotesState = returnNotesState,
                            products = products,
                            parties = parties,
                            transactions = transactions,
                            profile = profile,
                            language = language,
                            isBoss = isBoss,
                            improvizedMode = improvizedStockApproved,
                            onCreateReturnNote = { note, lines, party ->
                                viewModel.createReturnNote(note, lines, party)
                            },
                            onDeleteReturnNote = viewModel::deleteReturnNote,
                            onShowMessage = { msg ->
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            },
                            modifier = innerModifier.fillMaxSize()
                        )
                    }
                }

                is SubRoute.FinanceVault -> {
                    if (!isWorkspaceOwnerBoss) {
                        LaunchedEffect(Unit) { popSubRoute() }
                    } else {
                        SubScreenScaffold(
                            title = "Bank & Cards Vault",
                            subtitle = "BOSS-ONLY PIN VAULT",
                            onBack = popSubRoute
                        ) { innerModifier ->
                            FinanceVaultScreen(
                                vaultState = financeVaultState,
                                shopName = shopNameDisplay,
                                hasBossPin = !profile?.bossPin.isNullOrBlank(),
                                onVerifyBossPin = viewModel::verifyBossPin,
                                onSaveVaultItem = { item -> viewModel.saveFinanceVaultItem(item) },
                                onDeleteVaultItem = viewModel::deleteFinanceVaultItem,
                                onOpenShopDocuments = { subRouteStack.add(SubRoute.ShopDocuments) },
                                onShowMessage = { msg ->
                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                },
                                modifier = innerModifier.fillMaxSize()
                            )
                        }
                    }
                }

                is SubRoute.CouponCounter -> {
                    CouponCounterScreen(
                        batchesState = couponBatchesState,
                        shopName = shopNameDisplay,
                        isBoss = isBoss,
                        onSaveBatch = { batch -> viewModel.saveCouponBatch(batch) },
                        onDeleteBatch = viewModel::deleteCouponBatch,
                        onBack = popSubRoute
                    )
                }

                is SubRoute.Insights -> {
                    Box(Modifier.fillMaxSize().statusBarsPadding()) {
                        NeoInsightsScreen(
                            summary = summary,
                            products = products,
                            transactions = transactions,
                            parties = parties,
                            cashbook = cashbookEntries,
                            aiState = aiState,
                            isBoss = isBoss,
                            onSelectPeriod = viewModel::setPeriod,
                            onExportPdf = exportBusinessReportPdf,
                            onRunAiForecast = viewModel::generateAiForecast,
                            onOpenProduct = { prod -> subRouteStack.add(SubRoute.ProductDetail(prod.id)) },
                            onBack = popSubRoute
                        )
                    }
                }

                is SubRoute.Staff -> {
                    StaffManagementScreen(
                        strings = strings,
                        language = language,
                        shopCode = shopCode,
                        transactions = transactions,
                        profile = profile,
                        staffList = staffList,
                        staffExpenses = staffExpenses,
                        staffAttendance = staffAttendance,
                        parties = parties,
                        activeStaffId = activeStaff?.id,
                        onCreateDirectStaff = { name, phone, email, pwd, role, perms, monthlySalary ->
                            val parsedPerms = perms.mapNotNull { runCatching { ScreenPermission.valueOf(it) }.getOrNull() }
                            viewModel.createApprovedStaffByBoss(name, phone, email, pwd, role, parsedPerms, monthlySalary)
                        },
                        onCreateStaffLogin = { name, phone, loginId, pin, role, perms, monthlySalary ->
                            val parsedPerms = perms.mapNotNull { runCatching { ScreenPermission.valueOf(it) }.getOrNull() }
                            viewModel.createStaffWithLogin(
                                appContext = context.applicationContext,
                                databaseId = context.getString(R.string.firestore_database_id),
                                name = name,
                                phone = phone,
                                loginId = loginId,
                                pin = pin,
                                role = role,
                                allowedScreens = parsedPerms,
                                monthlySalary = monthlySalary
                            )
                        },
                        onApproveStaff = { staff, perms ->
                            val parsedPerms = perms.mapNotNull { runCatching { ScreenPermission.valueOf(it) }.getOrNull() }
                            viewModel.approveStaffMember(staff, parsedPerms)
                        },
                        onRejectStaff = viewModel::rejectStaffMember,
                        onDeleteStaff = { staffId ->
                            staffList.firstOrNull { it.id == staffId }?.let(viewModel::deleteStaffMember)
                        },
                        onEnsureLinkedCustomer = { staff -> viewModel.ensureLinkedCustomerForStaff(staff) },
                        onOpenLinkedCustomerKhata = { partyId -> subRouteStack.add(SubRoute.PartyDetail(partyId)) },
                        onStartSaleForStaff = { partyId ->
                            viewModel.clearCart(true)
                            selectedSaleCustomerId = partyId
                            subRouteStack.add(SubRoute.SalesBill)
                        },
                        onSetAttendance = viewModel::setStaffAttendance,
                        onUpdateSalarySetup = { staff, monthlySalary, startMs, absentDays ->
                            viewModel.updateStaffSalarySetup(staff, monthlySalary, startMs, absentDays)
                        },
                        onAddStaffExpense = { staff, type, amount, note, logCashbook ->
                            viewModel.addStaffExpense(staff, type, amount, note, logCashbook)
                        },
                        onDeleteStaffExpense = viewModel::deleteStaffExpense,
                        onSettleSalaryCycle = { staff, unsettled, payableDays, netPayable, note, logCashbook ->
                            viewModel.settleStaffSalaryCycle(staff, unsettled, payableDays, netPayable, note, logCashbook)
                        },
                        onSwitchToStaff = { id ->
                            viewModel.switchActiveStaff(id)
                            popSubRoute()
                        },
                        onBack = popSubRoute,
                        embedded = false
                    )
                }

                is SubRoute.Settings -> {
                    HubSettingsScreen(
                        sections = settingsPageSections,
                        isDark = darkModeEnabled,
                        language = language,
                        onToggleDark = viewModel::setDarkMode,
                        onSelectLanguage = { lang -> viewModel.setLanguage(lang, markSetupDone = true) },
                        onBack = popSubRoute
                    )
                }

                is SubRoute.AiAssistant -> {
                    SubScreenScaffold(
                        title = "AI Business Advisor",
                        subtitle = "GEMINI LIVE SHOP INTELLIGENCE",
                        onBack = popSubRoute
                    ) { innerModifier ->
                        AiAssistantScreen(
                            messages = aiChatMessages,
                            isStreaming = isAiChatStreaming,
                            errorMessage = aiChatError,
                            onSendMessage = { text, role, deepMode, fastMode, includeLiveShopData ->
                                viewModel.sendAiChatMessage(
                                    userText = text,
                                    role = role,
                                    deepMode = deepMode,
                                    fastMode = fastMode,
                                    includeLiveShopData = includeLiveShopData
                                )
                            },
                            onClearChat = viewModel::clearAiChat,
                            onDismissError = viewModel::clearAiChatError,
                            modifier = innerModifier.fillMaxSize()
                        )
                    }
                }
            }
        } else {
            // Home: no bottom bar. Drawer on the left, search on top, every feature as a tile, one floating + key.
            BackHandler(
                enabled = showChangePinDialog ||
                    showForgotPinDialog ||
                    showResetDataDialog ||
                    showDeleteAccountDialog ||
                    isPlusMenuOpen ||
                    drawerState.isOpen
            ) {
                when {
                    showChangePinDialog -> showChangePinDialog = false
                    showForgotPinDialog -> showForgotPinDialog = false
                    showResetDataDialog -> showResetDataDialog = false
                    showDeleteAccountDialog -> showDeleteAccountDialog = false
                    isPlusMenuOpen -> isPlusMenuOpen = false
                    drawerState.isOpen -> scope.launch { drawerState.close() }
                }
            }
            ModalNavigationDrawer(
                drawerState = drawerState,
                gesturesEnabled = !isPlusMenuOpen && !isGlobalSearchOpen && !showShortcutEditor,
                scrimColor = Color.Black.copy(alpha = 0.55f),
                drawerContent = {
                    HubDrawerContent(
                        shopName = shopNameDisplay,
                        shopInitials = shopInitials,
                        operatorName = operatorDisplay,
                        roleLabel = roleLabel,
                        isBoss = isBoss,
                        shopCode = shopCode,
                        upiId = profile?.upiId.orEmpty(),
                        isDark = darkModeEnabled,
                        language = language,
                        rows = drawerRows,
                        onToggleDark = viewModel::setDarkMode,
                        onSelectLanguage = { lang -> viewModel.setLanguage(lang, markSetupDone = true) },
                        onAddUpi = { closeDrawerThen { subRouteStack.add(SubRoute.Profile) } },
                        onLogout = { closeDrawerThen(signOutGoogle) },
                        onClose = { scope.launch { drawerState.close() } }
                    )
                }
            ) {
                Box(Modifier.fillMaxSize()) {
                    HubHomeScreen(
                        shopName = shopNameDisplay,
                        shopInitials = shopInitials,
                        operatorName = operatorDisplay,
                        roleLabel = roleLabel,
                        isBoss = isBoss,
                        trainingMode = trainingMode,
                        language = language,
                        summary = summary,
                        transactions = transactions,
                        parties = parties,
                        favourites = favouriteTiles,
                        sections = hubSections,
                        scrollState = homeScroll,
                        onOpenDrawer = { scope.launch { drawerState.open() } },
                        onOpenSearch = { isGlobalSearchOpen = true },
                        onEditShortcuts = { showShortcutEditor = true },
                        onPinTile = { tile -> viewModel.togglePinnedShortcut(tile.key) },
                        onRemind = { party ->
                            InvoicePdfGenerator.shareUdharReminder(
                                context = context,
                                party = party,
                                pendingBills = transactions.filter { it.partyId == party.id && it.isPending() },
                                profile = profile,
                                language = language,
                                partyTransactions = transactions.filter { it.partyId == party.id },
                                partyEntries = khataEntries.filter { it.partyId == party.id }
                            )
                        },
                        onOpenParty = { party -> subRouteStack.add(SubRoute.PartyDetail(party.id)) },
                        onMarkDueBillPaid = { dueTxn ->
                            val sup = parties.firstOrNull { it.id == dueTxn.partyId }
                            viewModel.settleTransactionBill(
                                txn = dueTxn,
                                party = sup,
                                payAmount = dueTxn.udharAmount,
                                mode = "CASH",
                                note = "Paid from Home"
                            )
                        },
                        onOpenProduct = { prod -> subRouteStack.add(SubRoute.ProductDetail(prod.id)) },
                        onOpenHistory = { subRouteStack.add(SubRoute.BillHistory("ALL")) },
                        onOpenBill = { txn -> subRouteStack.add(SubRoute.InvoiceDetail(txn.id)) },
                        onOpenCustomers = { if (allowed(ScreenPermission.CUSTOMERS)) subRouteStack.add(SubRoute.Customers) },
                        onOpenSuppliers = { if (allowed(ScreenPermission.SUPPLIERS)) subRouteStack.add(SubRoute.Suppliers) },
                        onOpenStock = { if (allowed(ScreenPermission.STOCK)) subRouteStack.add(SubRoute.StockManager) },
                        onOpenStaff = { if (isBoss) subRouteStack.add(SubRoute.Staff) }
                    )
                }
            }
            HubSearchOverlay(
                visible = isGlobalSearchOpen,
                tiles = allHubTiles,
                parties = parties,
                products = products,
                transactions = transactions,
                onOpenParty = { party -> subRouteStack.add(SubRoute.PartyDetail(party.id)) },
                onOpenProduct = { prod -> subRouteStack.add(SubRoute.ProductDetail(prod.id)) },
                onOpenBill = { txn -> subRouteStack.add(SubRoute.InvoiceDetail(txn.id)) },
                onDismiss = { isGlobalSearchOpen = false }
            )
            HubShortcutEditor(
                visible = showShortcutEditor,
                sections = hubSections,
                selectedKeys = homeShortcuts,
                onSave = viewModel::setHomeShortcuts,
                onDismiss = { showShortcutEditor = false }
            )
            }
        }

        // ── Bottom dock: stays on every tab (home, khata, maal, sab kuch); deeper screens hide it ──
        val homeOverlayOpen = topSubRoute == null &&
            (isGlobalSearchOpen || showShortcutEditor || drawerState.targetValue == androidx.compose.material3.DrawerValue.Open)
        val dockTab: com.example.ui.hub.DockTab? = when {
            homeOverlayOpen -> null
            topSubRoute == null && showHubMore -> com.example.ui.hub.DockTab.MORE
            topSubRoute == null -> com.example.ui.hub.DockTab.HOME
            topSubRoute is SubRoute.Customers || topSubRoute is SubRoute.Suppliers -> com.example.ui.hub.DockTab.KHATA
            topSubRoute is SubRoute.StockManager -> com.example.ui.hub.DockTab.STOCK
            else -> null
        }
        val goTab: (SubRoute?) -> Unit = { target ->
            isPlusMenuOpen = false
            showHubMore = false
            subRouteStack.clear()
            if (target != null) subRouteStack.add(target)
        }
        if (topSubRoute == null) {
            com.example.ui.hub.HubMoreScreen(
                visible = showHubMore,
                sections = hubSections,
                onDismiss = { showHubMore = false }
            )
        }
        if (dockTab != null) {
            BackHandler(enabled = isPlusMenuOpen) { isPlusMenuOpen = false }
            HubActionSheet(
                visible = isPlusMenuOpen,
                canSale = allowed(ScreenPermission.SALES),
                canPurchase = allowed(ScreenPermission.PURCHASE),
                canStock = allowed(ScreenPermission.STOCK),
                canCashbook = allowed(ScreenPermission.CASHBOOK),
                canParty = allowed(ScreenPermission.CUSTOMERS),
                onDismiss = { isPlusMenuOpen = false },
                onSale = { isPlusMenuOpen = false; showHubMore = false; openSale() },
                onPurchase = { isPlusMenuOpen = false; showHubMore = false; openPurchase() },
                onCashEntry = { isPlusMenuOpen = false; showHubMore = false; subRouteStack.add(SubRoute.AddCashEntry) },
                onAddProduct = { isPlusMenuOpen = false; showHubMore = false; subRouteStack.add(SubRoute.ProductEditor(null)) },
                onAddCustomer = { isPlusMenuOpen = false; showHubMore = false; subRouteStack.add(SubRoute.AddParty("CUSTOMER")) }
            )
            com.example.ui.hub.HubDock(
                selected = dockTab,
                plusOpen = isPlusMenuOpen,
                onHome = {
                    if (dockTab == com.example.ui.hub.DockTab.HOME) { isPlusMenuOpen = false; scope.launch { homeScroll.animateScrollTo(0) } }
                    else goTab(null)
                },
                onKhata = {
                    when {
                        allowed(ScreenPermission.CUSTOMERS) -> goTab(SubRoute.Customers)
                        allowed(ScreenPermission.SUPPLIERS) -> goTab(SubRoute.Suppliers)
                    }
                },
                onPlus = { isPlusMenuOpen = !isPlusMenuOpen },
                onStock = { if (allowed(ScreenPermission.STOCK)) goTab(SubRoute.StockManager) },
                onMore = { goTab(null); showHubMore = true },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = if (topSubRoute == null) 92.dp else 12.dp)
        )

        val activeDoneSaleTxn = completedSaleTxnId?.let { id ->
            transactions.firstOrNull { it.id == id }
                ?: fallbackCompletedSaleTxn?.takeIf { it.id == id }
        }
        if (activeDoneSaleTxn != null) {
            val doneParty = parties.firstOrNull { it.id == activeDoneSaleTxn.partyId }
            val donePartyTxns = if (doneParty == null) listOf(activeDoneSaleTxn) else transactions.filter { it.partyId == doneParty.id }.let { list ->
                if (list.any { it.id == activeDoneSaleTxn.id }) list else list + activeDoneSaleTxn
            }
            val donePartyEntries = if (doneParty == null) emptyList() else khataEntries.filter { it.partyId == doneParty.id }
            NeoSaleDoneScreen(
                txn = activeDoneSaleTxn,
                party = doneParty,
                partyTransactions = donePartyTxns,
                partyEntries = donePartyEntries,
                profile = profile,
                language = language,
                isBoss = isBoss,
                onWhatsApp = { txn ->
                    InvoicePdfGenerator.shareFormattedTextBill(
                        context = context,
                        txn = txn,
                        profile = profile,
                        language = language,
                        directWhatsAppPhone = doneParty?.phone,
                        party = doneParty,
                        partyTransactions = donePartyTxns,
                        partyEntries = donePartyEntries
                    )
                },
                onSharePdf = { txn ->
                    InvoicePdfGenerator.createAndShareThermalBillPdf(
                        context = context,
                        txn = txn,
                        profile = profile,
                        party = doneParty,
                        language = language,
                        directWhatsAppPhone = doneParty?.phone
                    ).onFailure { err ->
                        scope.launch { snackbarHostState.showSnackbar(err.localizedMessage ?: "PDF share failed") }
                    }
                },
                onPrint = { txn -> printPreviewTxn = txn },
                onOpenInvoice = { txn ->
                    completedSaleTxnId = null
                    fallbackCompletedSaleTxn = null
                    if (subRouteStack.lastOrNull() is SubRoute.SalesBill) {
                        if (subRouteStack.isNotEmpty()) subRouteStack.removeAt(subRouteStack.lastIndex)
                    }
                    subRouteStack.add(SubRoute.InvoiceDetail(txn.id))
                },
                onNextBill = {
                    completedSaleTxnId = null
                    fallbackCompletedSaleTxn = null
                    selectedSaleCustomerId = null
                }
            )
        }

        // Print → first show the slip as the thermal printer will draw it
        printPreviewTxn?.let { pTxn ->
            val pParty = parties.firstOrNull { it.id == pTxn.partyId }
            val pTxns = if (pParty == null) listOf(pTxn) else transactions.filter { it.partyId == pParty.id }.let { list ->
                if (list.any { it.id == pTxn.id }) list else list + pTxn
            }
            val pEntries = if (pParty == null) emptyList() else khataEntries.filter { it.partyId == pParty.id }
            com.example.ui.celebrate.ReceiptPreviewDialog(
                txn = pTxn,
                profile = profile,
                party = pParty,
                partyTransactions = pTxns,
                partyEntries = pEntries,
                savedPaperMm = printerPaperMm,
                printerAddress = printerAddress,
                isPrinting = printBusy,
                onPrintWifi = { bmp, _ ->
                    printBusy = true
                    scope.launch {
                        NetPrinter.printBitmap(printerAddress, bmp)
                            .onSuccess {
                                printPreviewTxn = null
                                snackbarHostState.showSnackbar(tx("Printer pe bhej diya ✓", "Sent to printer ✓"))
                            }
                            .onFailure { err -> Toast.makeText(context, err.localizedMessage ?: tx("Print nahi hua", "Print failed"), Toast.LENGTH_LONG).show() }
                        printBusy = false
                    }
                },
                onPrintPhone = {
                    InvoicePdfGenerator.printThermalBillPdf(
                        context = context,
                        txn = pTxn,
                        profile = profile,
                        party = pParty,
                        language = language
                    ).onFailure { err ->
                        Toast.makeText(context, err.localizedMessage ?: tx("Print nahi hua", "Print failed"), Toast.LENGTH_LONG).show()
                    }
                },
                onShare = {
                    InvoicePdfGenerator.createAndShareThermalBillPdf(
                        context = context,
                        txn = pTxn,
                        profile = profile,
                        party = pParty,
                        language = language,
                        directWhatsAppPhone = pParty?.phone
                    ).onFailure { err ->
                        Toast.makeText(context, err.localizedMessage ?: tx("Share nahi hua", "Share failed"), Toast.LENGTH_LONG).show()
                    }
                },
                onSetupPrinter = { printPreviewTxn = null; showPrinterSetup = true },
                onDismiss = { printPreviewTxn = null }
            )
        }

        // Reusable Quick Calculator Overlay (available from Sales, Purchase & Product Editor)
        QuickCalculatorModal(
            visible = showQuickCalculator,
            onDismiss = { showQuickCalculator = false }
        )

        staffLoginTicket?.let { t ->
            StaffLoginTicketDialog(
                ticket = StaffLoginTicket(t.staffName, t.loginId, t.pin, t.shopName),
                onDismiss = viewModel::clearStaffLoginTicket
            )
        }

        // GPay-Style Success Celebration Overlay (plays synthesized harmonic chime sound!)
        NeoCelebrationHost(
            state = successCelebration,
            onDismiss = viewModel::dismissSuccessCelebration,
            onOpenInvoice = { txnId ->
                viewModel.dismissSuccessCelebration()
                subRouteStack.add(SubRoute.InvoiceDetail(txnId))
            },
            onAddAnotherProduct = if (allowed(ScreenPermission.STOCK)) {
                { subRouteStack.add(SubRoute.ProductEditor(null)) }
            } else null,
            fallback = { other ->
                FintechSuccessOverlay(
                    state = other,
                    onDismiss = viewModel::dismissSuccessCelebration,
                    onOpenInvoice = { txnId ->
                        viewModel.dismissSuccessCelebration()
                        subRouteStack.add(SubRoute.InvoiceDetail(txnId))
                    }
                )
            }
        )
    }
}
