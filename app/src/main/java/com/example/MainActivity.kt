package com.example

import android.os.Bundle
import android.util.Log
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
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
                    userDisplayName = userDisplayName,
                    userEmail = userEmail
                )
            }
        }
    )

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

    // Gate 1: Zero-friction Boss access when no PIN/Password lock is configured; Operator Portal when PIN locked or explicitly switched
    if (activeStaffId.isBlank()) {
        if (!showOperatorPortalExplicitly && profileState is UiState.Loading) {
            CredAnimatedLoadingScreen(
                title = "VYAPARFLOW VAULT",
                subtitle = "Opening your shop workspace..."
            )
            return
        }
        val hasSecurityLock = profile != null &&
            (profile.bossPin.isNotBlank() || profile.bossPasswordHash.isNotBlank())
        if (!showOperatorPortalExplicitly && !hasSecurityLock) {
            LaunchedEffect(currentUserId, profileState, activeStaffId) {
                if (profileState !is UiState.Loading && activeStaffId.isBlank()) {
                    viewModel.autoEnterOwnerWorkspace()
                }
            }
            CredAnimatedLoadingScreen(
                title = "VYAPARFLOW VAULT",
                subtitle = "Preparing instant shop workspace..."
            )
            return
        }
        OperatorPortalScreen(
            strings = strings,
            profile = profile,
            bossStaff = bossStaff,
            errorMessage = operatorAuthError,
            isBusy = isOperatorBusy,
            onBossEnter = { pin ->
                viewModel.enterAsBoss(pin) { showOperatorPortalExplicitly = false }
            },
            onBossLogin = { id, secret, usePin ->
                viewModel.loginAsBoss(id, secret, usePin) { showOperatorPortalExplicitly = false }
            },
            onBossSignUp = { biz, owner, email, pwd, pin ->
                viewModel.signUpAsBoss(biz, owner, email, pwd, pin) { showOperatorPortalExplicitly = false }
            },
            onForgotBossPin = { verifyEmail, newPin, onDone ->
                viewModel.forgotResetBossPin(verifyEmail, newPin, onDone)
            },
            onStaffLogin = { code, email, pwd ->
                viewModel.loginStaffWithEmailPassword(code, email, pwd) { showOperatorPortalExplicitly = false }
            },
            onStaffSignUp = { code, name, email, phone, pwd, role ->
                viewModel.signUpStaffAccount(code, name, email, phone, pwd, role) { showOperatorPortalExplicitly = false }
            },
            onDisconnectGoogle = signOutGoogle
        )
        return
    }

    // Animated Vault Loader while initial workspace data or staff role resolves
    if ((profileState is UiState.Loading && productsState is UiState.Loading) || (!isBoss && staffState is UiState.Loading)) {
        CredAnimatedLoadingScreen(
            title = "VYAPARFLOW VAULT",
            subtitle = "Syncing live stock, bills & ledger..."
        )
        return
    }

    // Gate 2: Strict Staff Verification Lockout
    val currentOp = activeStaff
    if (!isBoss && (currentOp == null || currentOp.verificationStatus != "APPROVED" || !currentOp.isActive)) {
        PendingVerificationScreen(
            strings = strings,
            staff = currentOp,
            fallbackEmail = userEmail,
            onSwitchOperator = {
                showOperatorPortalExplicitly = true
                viewModel.switchToOperatorPortal()
            }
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .auroraMeshBackground(darkModeEnabled)
    ) {
        val topSubRoute = subRouteStack.lastOrNull()
        val popSubRoute: () -> Unit = {
            if (subRouteStack.isNotEmpty()) subRouteStack.removeAt(subRouteStack.lastIndex)
        }
        AnimatedContent(
            targetState = topSubRoute,
            transitionSpec = {
                when {
                    initialState == null && targetState != null -> {
                        (slideInHorizontally(animationSpec = tween(260)) { it / 3 } + fadeIn(tween(220)))
                            .togetherWith(slideOutHorizontally(animationSpec = tween(220)) { -it / 5 } + fadeOut(tween(180)))
                    }
                    initialState != null && targetState == null -> {
                        (slideInHorizontally(animationSpec = tween(240)) { -it / 5 } + fadeIn(tween(200)))
                            .togetherWith(slideOutHorizontally(animationSpec = tween(260)) { it / 3 } + fadeOut(tween(180)))
                    }
                    else -> {
                        (slideInHorizontally(animationSpec = tween(250)) { it / 4 } + fadeIn(tween(210)))
                            .togetherWith(slideOutHorizontally(animationSpec = tween(200)) { -it / 5 } + fadeOut(tween(170)))
                    }
                }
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
                                }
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
                                }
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
                    SubScreenScaffold(
                        title = strings.navSuppliers,
                        subtitle = "WHOLESALE SUPPLIERS & ROUTE SCHEDULE",
                        onBack = popSubRoute
                    ) { innerModifier ->
                        Box(modifier = innerModifier.fillMaxSize()) {
                            NeoPartyBookScreen(
                                strings = strings,
                                language = language,
                                isSupplierBook = true,
                                partiesState = partiesState,
                                trainingMode = trainingMode,
                                onOpenAddParty = { subRouteStack.add(SubRoute.AddParty("SUPPLIER")) },
                                onOpenPartyDetail = { party -> subRouteStack.add(SubRoute.PartyDetail(party.id)) },
                                transactions = transactions,
                                profile = profile
                            )
                        }
                    }
                }

                is SubRoute.Customers -> {
                    SubScreenScaffold(
                        title = strings.navCustomers,
                        subtitle = "CUSTOMER KHATA & RECEIVABLES",
                        onBack = popSubRoute
                    ) { innerModifier ->
                        Box(modifier = innerModifier.fillMaxSize()) {
                            NeoPartyBookScreen(
                                strings = strings,
                                language = language,
                                isSupplierBook = false,
                                partiesState = partiesState,
                                trainingMode = trainingMode,
                                onOpenAddParty = { subRouteStack.add(SubRoute.AddParty("CUSTOMER")) },
                                onOpenPartyDetail = { party -> subRouteStack.add(SubRoute.PartyDetail(party.id)) },
                                transactions = transactions,
                                profile = profile
                            )
                        }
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
                            onBack = popSubRoute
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
                            onBack = popSubRoute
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
                            onBack = popSubRoute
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
                        subtitle = "SAMAN KE BADLE SAMAN / CASH",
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
            // Main 4-Tab + Adaptive Tablet Rail / Phone Floating Bottom Nav Shell
            BackHandler(
                enabled = showChangePinDialog ||
                    showForgotPinDialog ||
                    showResetDataDialog ||
                    showDeleteAccountDialog ||
                    isPlusMenuOpen ||
                    isGlobalSearchOpen ||
                    activeTab != MainTab.HOME
            ) {
                when {
                    showChangePinDialog -> showChangePinDialog = false
                    showForgotPinDialog -> showForgotPinDialog = false
                    showResetDataDialog -> showResetDataDialog = false
                    showDeleteAccountDialog -> showDeleteAccountDialog = false
                    isPlusMenuOpen -> isPlusMenuOpen = false
                    isGlobalSearchOpen -> isGlobalSearchOpen = false
                    USE_NOVA_UI && novaClassicSettings && activeTab == MainTab.SETTINGS -> novaClassicSettings = false
                    else -> activeTab = MainTab.HOME
                }
            }
            // Leaving the More tab always returns it to the Nova landing page next time.
            LaunchedEffect(activeTab) {
                if (activeTab != MainTab.SETTINGS) novaClassicSettings = false
            }

            if (showBottomNavCustomizer) {
                BottomNavCustomizerDialog(
                    currentSlotKeys = bottomNavSlots,
                    showStaffOption = isBoss,
                    onSaveSlots = viewModel::setBottomNavSlots,
                    onDismiss = { showBottomNavCustomizer = false }
                )
            }

            val resolvedNavSlots = remember(bottomNavSlots, isBoss) {
                QuickNavDestination.resolveSlots(bottomNavSlots, isBoss)
            }
            val hasSettingsInBottomNav = QuickNavDestination.SETTINGS in resolvedNavSlots

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isTabletWide = maxWidth >= 720.dp
                Row(modifier = Modifier.fillMaxSize()) {
                    if (isTabletWide) {
                        AuroraSideNavRail(
                            shopInitials = shopInitials,
                            activeTab = activeTab,
                            isPlusMenuOpen = isPlusMenuOpen,
                            showStaffTab = isBoss,
                            onSelectTab = { tab ->
                                isPlusMenuOpen = false
                                activeTab = tab
                            },
                            onTogglePlusMenu = { isPlusMenuOpen = !isPlusMenuOpen }
                        )
                    }
                    Scaffold(
                        modifier = Modifier.weight(1f).fillMaxSize(),
                        containerColor = Color.Transparent,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        topBar = {
                            // Nova Home and Nova More draw their own headers, so the shared bar is skipped there.
                            if (!(USE_NOVA_UI && (activeTab == MainTab.HOME || (activeTab == MainTab.SETTINGS && !novaClassicSettings)))) {
                                AuroraTopSearchBar(
                                    shopInitials = shopInitials,
                                    isDark = darkModeEnabled,
                                    showSettingsShortcut = !hasSettingsInBottomNav,
                                    onOpenProfile = {
                                        if (isBoss || permittedModules.contains(ScreenPermission.PROFILE)) {
                                            subRouteStack.add(SubRoute.Profile)
                                        }
                                    },
                                    onOpenGlobalSearch = { isGlobalSearchOpen = true },
                                    onOpenHistory = { subRouteStack.add(SubRoute.BillHistory("ALL")) },
                                    onOpenSettings = {
                                        isPlusMenuOpen = false
                                        activeTab = MainTab.SETTINGS
                                    },
                                    onToggleTheme = { viewModel.setDarkMode(!darkModeEnabled) }
                                )
                            }
                        },
                        bottomBar = {
                            if (!isTabletWide && USE_NOVA_UI) {
                                NovaBottomBar(
                                    selected = when (activeTab) {
                                        MainTab.HOME, MainTab.INSIGHTS -> NovaTab.HOME
                                        MainTab.STAFF, MainTab.SETTINGS -> NovaTab.MORE
                                    },
                                    isMenuOpen = isPlusMenuOpen,
                                    strings = novaStringsFor(language),
                                    onSelect = { tab ->
                                        isPlusMenuOpen = false
                                        when (tab) {
                                            NovaTab.HOME -> activeTab = MainTab.HOME
                                            NovaTab.KHATA -> if (isBoss || permittedModules.contains(ScreenPermission.CUSTOMERS)) {
                                                subRouteStack.add(SubRoute.Customers)
                                            }
                                            NovaTab.STOCK -> if (isBoss || permittedModules.contains(ScreenPermission.STOCK)) {
                                                subRouteStack.add(SubRoute.StockManager)
                                            }
                                            NovaTab.MORE -> activeTab = MainTab.SETTINGS
                                        }
                                    },
                                    onToggleMenu = { isPlusMenuOpen = !isPlusMenuOpen }
                                )
                            } else if (!isTabletWide) {
                                AuroraFloatingBottomNav(
                                    activeTab = activeTab,
                                    isPlusMenuOpen = isPlusMenuOpen,
                                    showStaffTab = isBoss,
                                    customSlotKeys = bottomNavSlots,
                                    onSelectTab = { tab ->
                                        isPlusMenuOpen = false
                                        activeTab = tab
                                    },
                                    onSelectQuickNav = { dest ->
                                        isPlusMenuOpen = false
                                        when (dest) {
                                            QuickNavDestination.INSIGHTS -> activeTab = MainTab.INSIGHTS
                                            QuickNavDestination.STAFF -> if (isBoss) activeTab = MainTab.STAFF
                                            QuickNavDestination.SETTINGS -> activeTab = MainTab.SETTINGS
                                            QuickNavDestination.STOCK -> if (isBoss || permittedModules.contains(ScreenPermission.STOCK)) {
                                                subRouteStack.add(SubRoute.StockManager)
                                            }
                                            QuickNavDestination.SALES -> if (isBoss || permittedModules.contains(ScreenPermission.SALES)) {
                                                viewModel.clearCart(true)
                                                selectedSaleCustomerId = null
                                                subRouteStack.add(SubRoute.SalesBill)
                                            }
                                            QuickNavDestination.PURCHASE -> if (isBoss || permittedModules.contains(ScreenPermission.PURCHASE)) {
                                                viewModel.clearCart(false)
                                                selectedPurchaseSupplierId = null
                                                subRouteStack.add(SubRoute.PurchaseBill)
                                            }
                                            QuickNavDestination.CUSTOMERS -> if (isBoss || permittedModules.contains(ScreenPermission.CUSTOMERS)) {
                                                subRouteStack.add(SubRoute.Customers)
                                            }
                                            QuickNavDestination.SUPPLIERS -> if (isBoss || permittedModules.contains(ScreenPermission.SUPPLIERS)) {
                                                subRouteStack.add(SubRoute.Suppliers)
                                            }
                                            QuickNavDestination.CASHBOOK -> if (isBoss || permittedModules.contains(ScreenPermission.CASHBOOK)) {
                                                subRouteStack.add(SubRoute.Cashbook)
                                            }
                                            QuickNavDestination.REPORTS -> if (isBoss || permittedModules.contains(ScreenPermission.REPORTS)) {
                                                subRouteStack.add(SubRoute.Reports)
                                            }
                                            QuickNavDestination.BILLS -> subRouteStack.add(SubRoute.BillHistory("ALL"))
                                            QuickNavDestination.UPI_PAYMENTS -> subRouteStack.add(SubRoute.PaymentCollections)
                                            QuickNavDestination.EXCHANGE -> subRouteStack.add(SubRoute.StockExchange)
                                            QuickNavDestination.RETURNS -> subRouteStack.add(SubRoute.ReturnNotes)
                                            QuickNavDestination.VAULT -> if (isWorkspaceOwnerBoss) subRouteStack.add(SubRoute.FinanceVault)
                                            QuickNavDestination.COUPON_COUNTER -> subRouteStack.add(SubRoute.CouponCounter)
                                            QuickNavDestination.AI_CHAT -> subRouteStack.add(SubRoute.AiAssistant)
                                        }
                                    },
                                    onTogglePlusMenu = { isPlusMenuOpen = !isPlusMenuOpen }
                                )
                            }
                        }
                    ) { innerPadding ->
                        // Home has no top bar in Nova mode; animating the gap stops the other tabs from jumping while they slide in.
                        val contentTopPadding by animateDpAsState(
                            targetValue = innerPadding.calculateTopPadding(),
                            animationSpec = tween(240),
                            label = "nova_content_top_padding"
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = contentTopPadding)
                        ) {
                    AnimatedContent(
                        targetState = activeTab,
                        transitionSpec = {
                            val forward = targetState.ordinal >= initialState.ordinal
                            (slideInHorizontally(animationSpec = tween(250)) { if (forward) it / 4 else -it / 4 } + fadeIn(tween(210)))
                                .togetherWith(
                                    slideOutHorizontally(animationSpec = tween(200)) { if (forward) -it / 5 else it / 5 } + fadeOut(tween(170))
                                )
                        },
                        label = "aurora_tab_transition"
                    ) { tab ->
                        when (tab) {
                            MainTab.HOME -> if (USE_NOVA_UI) NovaHomeScreen(
                                shopName = shopNameDisplay,
                                shopInitials = shopInitials,
                                operatorName = operatorDisplay,
                                isBoss = isBoss,
                                isDark = darkModeEnabled,
                                trainingMode = trainingMode,
                                language = language,
                                summary = summary,
                                transactions = transactions,
                                parties = parties,
                                onRemind = { party ->
                                    InvoicePdfGenerator.shareUdharReminder(
                                        context = context,
                                        party = party,
                                        pendingBills = transactions.filter { it.partyId == party.id && it.isPending() },
                                        profile = profile,
                                        language = language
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
                                onToggleTheme = { viewModel.setDarkMode(!darkModeEnabled) },
                                onOpenSearch = { isGlobalSearchOpen = true },
                                onOpenProfile = {
                                    if (isBoss || permittedModules.contains(ScreenPermission.PROFILE)) {
                                        subRouteStack.add(SubRoute.Profile)
                                    }
                                },
                                onOpenHistory = { subRouteStack.add(SubRoute.BillHistory("ALL")) },
                                onOpenBill = { txn -> subRouteStack.add(SubRoute.InvoiceDetail(txn.id)) },
                                onOpenSales = {
                                    if (isBoss || permittedModules.contains(ScreenPermission.SALES)) {
                                        viewModel.clearCart(true)
                                        selectedSaleCustomerId = null
                                        subRouteStack.add(SubRoute.SalesBill)
                                    }
                                },
                                onOpenPurchase = {
                                    if (isBoss || permittedModules.contains(ScreenPermission.PURCHASE)) {
                                        viewModel.clearCart(false)
                                        selectedPurchaseSupplierId = null
                                        subRouteStack.add(SubRoute.PurchaseBill)
                                    }
                                },
                                onOpenCustomers = {
                                    if (isBoss || permittedModules.contains(ScreenPermission.CUSTOMERS)) {
                                        subRouteStack.add(SubRoute.Customers)
                                    }
                                },
                                onOpenSuppliers = {
                                    if (isBoss || permittedModules.contains(ScreenPermission.SUPPLIERS)) {
                                        subRouteStack.add(SubRoute.Suppliers)
                                    }
                                },
                                onOpenStock = {
                                    if (isBoss || permittedModules.contains(ScreenPermission.STOCK)) {
                                        subRouteStack.add(SubRoute.StockManager)
                                    }
                                },
                                onOpenCashbook = {
                                    if (isBoss || permittedModules.contains(ScreenPermission.CASHBOOK)) {
                                        subRouteStack.add(SubRoute.Cashbook)
                                    }
                                },
                                onOpenReports = {
                                    if (isBoss || permittedModules.contains(ScreenPermission.REPORTS)) {
                                        subRouteStack.add(SubRoute.Reports)
                                    }
                                },
                                onOpenInsights = { activeTab = MainTab.INSIGHTS },
                                onOpenStaff = {
                                    if (isBoss) activeTab = MainTab.STAFF
                                },
                                onOpenReturnNotes = { subRouteStack.add(SubRoute.ReturnNotes) },
                                onOpenStockExchange = { subRouteStack.add(SubRoute.StockExchange) },
                                onOpenCouponCounter = { subRouteStack.add(SubRoute.CouponCounter) },
                                onOpenFinanceVault = {
                                    if (isWorkspaceOwnerBoss) subRouteStack.add(SubRoute.FinanceVault)
                                },
                                onOpenShopDocuments = {
                                    if (isWorkspaceOwnerBoss) subRouteStack.add(SubRoute.ShopDocuments)
                                },
                                onOpenAiAssistant = { subRouteStack.add(SubRoute.AiAssistant) },
                                onOpenPaymentCollections = { subRouteStack.add(SubRoute.PaymentCollections) },
                                onOpenUnitTemplates = { subRouteStack.add(SubRoute.UnitTemplates()) },
                                onExportDesktopConsole = exportDesktopConsole
                            ) else DashboardScreen(
                                shopName = shopNameDisplay,
                                activeOperatorName = operatorDisplay,
                                isBoss = isBoss,
                                isLoading = productsState is UiState.Loading && transactionsState is UiState.Loading,
                                trainingMode = trainingMode,
                                summary = summary,
                                products = products,
                                cashbookEntries = cashbookEntries,
                                aiState = aiState,
                                strings = strings,
                                financeBankCount = financeItems.count { it.itemType == FinanceVaultType.BANK_ACCOUNT },
                                financeCardCount = financeItems.count { it.itemType != FinanceVaultType.BANK_ACCOUNT },
                                financeTotalLimit = financeItems.filter { it.itemType != FinanceVaultType.BANK_ACCOUNT }.sumOf { it.creditLimit },
                                shopDocCount = shopDocs.size,
                                onSelectPeriod = viewModel::setPeriod,
                                onMarkDueBillPaid = { dueTxn ->
                                    val sup = parties.firstOrNull { it.id == dueTxn.partyId }
                                    viewModel.settleTransactionBill(
                                        txn = dueTxn,
                                        party = sup,
                                        payAmount = dueTxn.udharAmount,
                                        mode = "CASH",
                                        note = "Paid from Home Schedule"
                                    )
                                },
                                onRunAiForecast = viewModel::generateAiForecast,
                                onExportReportPdf = exportBusinessReportPdf,
                                onOpenStock = {
                                    if (isBoss || permittedModules.contains(ScreenPermission.STOCK)) {
                                        subRouteStack.add(SubRoute.StockManager)
                                    }
                                },
                                onOpenCashbook = {
                                    if (isBoss || permittedModules.contains(ScreenPermission.CASHBOOK)) {
                                        subRouteStack.add(SubRoute.Cashbook)
                                    }
                                },
                                onOpenSuppliers = {
                                    if (isBoss || permittedModules.contains(ScreenPermission.SUPPLIERS)) {
                                        subRouteStack.add(SubRoute.Suppliers)
                                    }
                                },
                                onOpenCustomers = {
                                    if (isBoss || permittedModules.contains(ScreenPermission.CUSTOMERS)) {
                                        subRouteStack.add(SubRoute.Customers)
                                    }
                                },
                                onOpenReports = {
                                    if (isBoss || permittedModules.contains(ScreenPermission.REPORTS)) {
                                        subRouteStack.add(SubRoute.Reports)
                                    }
                                },
                                onOpenStaff = {
                                    if (isBoss) activeTab = MainTab.STAFF
                                },
                                onOpenHistory = { subRouteStack.add(SubRoute.BillHistory("ALL")) },
                                onOpenUnitTemplates = { subRouteStack.add(SubRoute.UnitTemplates()) },
                                onOpenShopDocuments = {
                                    if (isWorkspaceOwnerBoss) subRouteStack.add(SubRoute.ShopDocuments)
                                },
                                onOpenInsights = { activeTab = MainTab.INSIGHTS },
                                onOpenPaymentCollections = { subRouteStack.add(SubRoute.PaymentCollections) },
                                onExportDesktopConsole = exportDesktopConsole,
                                onOpenSales = {
                                    if (isBoss || permittedModules.contains(ScreenPermission.SALES)) {
                                        viewModel.clearCart(true)
                                        selectedSaleCustomerId = null
                                        subRouteStack.add(SubRoute.SalesBill)
                                    }
                                },
                                onOpenPurchase = {
                                    if (isBoss || permittedModules.contains(ScreenPermission.PURCHASE)) {
                                        viewModel.clearCart(false)
                                        selectedPurchaseSupplierId = null
                                        subRouteStack.add(SubRoute.PurchaseBill)
                                    }
                                },
                                onOpenCouponCounter = { subRouteStack.add(SubRoute.CouponCounter) },
                                onOpenStockExchange = { subRouteStack.add(SubRoute.StockExchange) },
                                onOpenReturnNotes = { subRouteStack.add(SubRoute.ReturnNotes) },
                                onOpenFinanceVault = {
                                    if (isWorkspaceOwnerBoss) subRouteStack.add(SubRoute.FinanceVault)
                                },
                                onOpenAiAssistant = { subRouteStack.add(SubRoute.AiAssistant) },
                                onOpenProduct = { prod -> subRouteStack.add(SubRoute.ProductDetail(prod.id)) },
                                onOpenParty = { party -> subRouteStack.add(SubRoute.PartyDetail(party.id)) }
                            )

                            MainTab.INSIGHTS -> NeoInsightsScreen(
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
                                onOpenProduct = { prod -> subRouteStack.add(SubRoute.ProductDetail(prod.id)) }
                            )

                            MainTab.STAFF -> StaffManagementScreen(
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
                                    activeTab = MainTab.HOME
                                },
                                onBack = { activeTab = MainTab.HOME },
                                embedded = true
                            )

                            MainTab.SETTINGS -> if (USE_NOVA_UI && !novaClassicSettings) NovaMoreScreen(
                                shopName = shopNameDisplay,
                                shopInitials = shopInitials,
                                operatorLabel = operatorBadgeLabel,
                                isOwner = isWorkspaceOwnerBoss,
                                isDark = darkModeEnabled,
                                language = language,
                                onToggleDark = viewModel::setDarkMode,
                                onSelectLanguage = { lang -> viewModel.setLanguage(lang, markSetupDone = true) },
                                onOpenProfile = { subRouteStack.add(SubRoute.Profile) },
                                onOpenStock = {
                                    if (isBoss || permittedModules.contains(ScreenPermission.STOCK)) {
                                        subRouteStack.add(SubRoute.StockManager)
                                    }
                                },
                                onOpenCustomers = {
                                    if (isBoss || permittedModules.contains(ScreenPermission.CUSTOMERS)) {
                                        subRouteStack.add(SubRoute.Customers)
                                    }
                                },
                                onOpenSuppliers = {
                                    if (isBoss || permittedModules.contains(ScreenPermission.SUPPLIERS)) {
                                        subRouteStack.add(SubRoute.Suppliers)
                                    }
                                },
                                onOpenCashbook = {
                                    if (isBoss || permittedModules.contains(ScreenPermission.CASHBOOK)) {
                                        subRouteStack.add(SubRoute.Cashbook)
                                    }
                                },
                                onOpenReports = {
                                    if (isBoss || permittedModules.contains(ScreenPermission.REPORTS)) {
                                        subRouteStack.add(SubRoute.Reports)
                                    }
                                },
                                onOpenUnitTemplates = { subRouteStack.add(SubRoute.UnitTemplates()) },
                                onOpenShopDocuments = {
                                    if (isWorkspaceOwnerBoss) subRouteStack.add(SubRoute.ShopDocuments)
                                },
                                onOpenPaymentCollections = { subRouteStack.add(SubRoute.PaymentCollections) },
                                onOpenCouponCounter = { subRouteStack.add(SubRoute.CouponCounter) },
                                onOpenStockExchange = { subRouteStack.add(SubRoute.StockExchange) },
                                onOpenReturnNotes = { subRouteStack.add(SubRoute.ReturnNotes) },
                                onOpenFinanceVault = {
                                    if (isWorkspaceOwnerBoss) subRouteStack.add(SubRoute.FinanceVault)
                                },
                                onOpenAiAssistant = { subRouteStack.add(SubRoute.AiAssistant) },
                                onExportDesktopConsole = exportDesktopConsole,
                                onOpenChangePin = {
                                    changeOldPin = ""
                                    changeNewPin = ""
                                    showChangePinDialog = true
                                },
                                onSwitchOperator = {
                                    showOperatorPortalExplicitly = true
                                    viewModel.switchToOperatorPortal()
                                },
                                onSignOut = signOutGoogle,
                                onOpenAdvanced = { novaClassicSettings = true }
                            ) else SettingsHubScreen(
                                shopName = shopNameDisplay,
                                operatorLabel = operatorBadgeLabel,
                                isBoss = isWorkspaceOwnerBoss,
                                darkModeEnabled = darkModeEnabled,
                                language = language,
                                trainingMode = trainingMode,
                                onToggleDarkMode = viewModel::setDarkMode,
                                onSelectLanguage = { lang -> viewModel.setLanguage(lang, markSetupDone = true) },
                                onToggleTrainingMode = viewModel::setTrainingMode,
                                onOpenProfile = { subRouteStack.add(SubRoute.Profile) },
                                onOpenStock = {
                                    if (isBoss || permittedModules.contains(ScreenPermission.STOCK)) {
                                        subRouteStack.add(SubRoute.StockManager)
                                    }
                                },
                                onOpenUnitTemplates = { subRouteStack.add(SubRoute.UnitTemplates()) },
                                onOpenImprovizeStockLab = { subRouteStack.add(SubRoute.ImprovizeStockLab) },
                                improvizedStockApproved = improvizedStockApproved,
                                onOpenCustomers = {
                                    if (isBoss || permittedModules.contains(ScreenPermission.CUSTOMERS)) {
                                        subRouteStack.add(SubRoute.Customers)
                                    }
                                },
                                onOpenSuppliers = {
                                    if (isBoss || permittedModules.contains(ScreenPermission.SUPPLIERS)) {
                                        subRouteStack.add(SubRoute.Suppliers)
                                    }
                                },
                                onOpenCashbook = {
                                    if (isBoss || permittedModules.contains(ScreenPermission.CASHBOOK)) {
                                        subRouteStack.add(SubRoute.Cashbook)
                                    }
                                },
                                onOpenReports = {
                                    if (isBoss || permittedModules.contains(ScreenPermission.REPORTS)) {
                                        subRouteStack.add(SubRoute.Reports)
                                    }
                                },
                                onOpenShopDocuments = {
                                    if (isWorkspaceOwnerBoss) subRouteStack.add(SubRoute.ShopDocuments)
                                },
                                onOpenChangePin = {
                                    changeOldPin = ""
                                    changeNewPin = ""
                                    showChangePinDialog = true
                                },
                                onOpenForgotPin = {
                                    forgotVerifyEmail = profile?.bossEmail?.ifBlank { userEmail } ?: userEmail
                                    forgotNewPin = ""
                                    showForgotPinDialog = true
                                },
                                onSwitchOperator = {
                                    showOperatorPortalExplicitly = true
                                    viewModel.switchToOperatorPortal()
                                },
                                onSignOutGoogle = signOutGoogle,
                                onResetTestData = {
                                    resetDataConfirmPin = ""
                                    showResetDataDialog = true
                                },
                                onDeleteBusinessAccount = {
                                    deleteConfirmPin = ""
                                    showDeleteAccountDialog = true
                                },
                                onSendDailyNotification = {
                                    IbmsNotificationHelper.notifyDailyShopAlerts(
                                        context = context,
                                        shopName = shopNameDisplay,
                                        lowStockProducts = products.filter { it.isLowStock },
                                        todaySupplierCount = summary.todayRouteSuppliers.size,
                                        totalPayable = summary.totalPayable,
                                        todaySales = summary.totalSales,
                                        cashInHand = summary.cashInHand,
                                        chequeDueCount = summary.todayDueAlerts.count { it.isCheque }
                                    )
                                },
                                onOpenPaymentCollections = { subRouteStack.add(SubRoute.PaymentCollections) },
                                onOpenCouponCounter = { subRouteStack.add(SubRoute.CouponCounter) },
                                onExportDesktopConsole = exportDesktopConsole,
                                bottomNavSlotKeys = bottomNavSlots,
                                onSaveBottomNavSlots = viewModel::setBottomNavSlots,
                                onOpenBottomNavCustomizer = { showBottomNavCustomizer = true },
                                onOpenStockExchange = { subRouteStack.add(SubRoute.StockExchange) },
                                onOpenReturnNotes = { subRouteStack.add(SubRoute.ReturnNotes) },
                                onOpenFinanceVault = {
                                    if (isWorkspaceOwnerBoss) subRouteStack.add(SubRoute.FinanceVault)
                                },
                                onOpenAiAssistant = { subRouteStack.add(SubRoute.AiAssistant) }
                            )
                        }
                    }
                }
            }
                }
            }

            // Plus menu: Nova quick sheet, or the old orb launcher when USE_NOVA_UI is false.
            if (USE_NOVA_UI) {
                NovaQuickSheet(
                    visible = isPlusMenuOpen,
                    strings = novaStringsFor(language),
                    canPurchase = isBoss || permittedModules.contains(ScreenPermission.PURCHASE),
                    canSale = isBoss || permittedModules.contains(ScreenPermission.SALES),
                    canStock = isBoss || permittedModules.contains(ScreenPermission.STOCK),
                    canCashbook = isBoss || permittedModules.contains(ScreenPermission.CASHBOOK),
                    onDismiss = { isPlusMenuOpen = false },
                    onOpenPurchase = {
                        viewModel.clearCart(false)
                        selectedPurchaseSupplierId = null
                        subRouteStack.add(SubRoute.PurchaseBill)
                    },
                    onOpenSale = {
                        viewModel.clearCart(true)
                        selectedSaleCustomerId = null
                        subRouteStack.add(SubRoute.SalesBill)
                    },
                    onOpenAddStock = { subRouteStack.add(SubRoute.ProductEditor(null)) },
                    onOpenCashbook = { subRouteStack.add(SubRoute.AddCashEntry) }
                )
            } else {
                // Animated '+' Center Orb Action Launcher Overlay
                PlusActionLauncherOverlay(
                    visible = isPlusMenuOpen,
                    canPurchase = isBoss || permittedModules.contains(ScreenPermission.PURCHASE),
                    canSale = isBoss || permittedModules.contains(ScreenPermission.SALES),
                    canStock = isBoss || permittedModules.contains(ScreenPermission.STOCK),
                    canCashbook = isBoss || permittedModules.contains(ScreenPermission.CASHBOOK),
                    onDismiss = { isPlusMenuOpen = false },
                    onOpenPurchase = {
                        viewModel.clearCart(false)
                        selectedPurchaseSupplierId = null
                        subRouteStack.add(SubRoute.PurchaseBill)
                    },
                    onOpenSale = {
                        viewModel.clearCart(true)
                        selectedSaleCustomerId = null
                        subRouteStack.add(SubRoute.SalesBill)
                    },
                    onOpenAddStock = { subRouteStack.add(SubRoute.ProductEditor(null)) },
                    onOpenCashbook = { subRouteStack.add(SubRoute.AddCashEntry) }
                )
            }

            // Full-Height IME-Safe Global Search Overlay
            GlobalQuickSearchOverlay(
                visible = isGlobalSearchOpen,
                products = products,
                transactions = transactions,
                parties = parties,
                onOpenProduct = { prod ->
                    isGlobalSearchOpen = false
                    subRouteStack.add(SubRoute.ProductDetail(prod.id))
                },
                onOpenInvoice = { txn ->
                    isGlobalSearchOpen = false
                    subRouteStack.add(SubRoute.InvoiceDetail(txn.id))
                },
                onOpenParty = { party ->
                    isGlobalSearchOpen = false
                    subRouteStack.add(SubRoute.PartyDetail(party.id))
                },
                onDismiss = { isGlobalSearchOpen = false }
            )
            }
        }

        val activeDoneSaleTxn = completedSaleTxnId?.let { id ->
            transactions.firstOrNull { it.id == id }
                ?: fallbackCompletedSaleTxn?.takeIf { it.id == id }
        }
        if (activeDoneSaleTxn != null) {
            val doneParty = parties.firstOrNull { it.id == activeDoneSaleTxn.partyId }
            SaleCompletedDoneSheet(
                txn = activeDoneSaleTxn,
                party = doneParty,
                onShareThermalPdf = { txn ->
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
                onPrintThermalReceipt = { txn ->
                    InvoicePdfGenerator.printThermalBillPdf(
                        context = context,
                        txn = txn,
                        profile = profile,
                        party = doneParty,
                        language = language
                    ).onFailure { err ->
                        scope.launch { snackbarHostState.showSnackbar(err.localizedMessage ?: "Print failed") }
                    }
                },
                onOpenInvoiceDetail = { txn ->
                    completedSaleTxnId = null
                    fallbackCompletedSaleTxn = null
                    if (subRouteStack.lastOrNull() is SubRoute.SalesBill) {
                        if (subRouteStack.isNotEmpty()) subRouteStack.removeAt(subRouteStack.lastIndex)
                    }
                    subRouteStack.add(SubRoute.InvoiceDetail(txn.id))
                },
                onDoneNextBill = {
                    completedSaleTxnId = null
                    fallbackCompletedSaleTxn = null
                    selectedSaleCustomerId = null
                }
            )
        }

        // Reusable Quick Calculator Overlay (available from Sales, Purchase & Product Editor)
        QuickCalculatorModal(
            visible = showQuickCalculator,
            onDismiss = { showQuickCalculator = false }
        )

        // GPay-Style Success Celebration Overlay (plays synthesized harmonic chime sound!)
        FintechSuccessOverlay(
            state = successCelebration,
            onDismiss = viewModel::dismissSuccessCelebration,
            onOpenInvoice = { txnId ->
                viewModel.dismissSuccessCelebration()
                subRouteStack.add(SubRoute.InvoiceDetail(txnId))
            }
        )
    }
}
