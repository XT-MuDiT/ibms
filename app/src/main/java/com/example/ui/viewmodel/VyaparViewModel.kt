package com.example.ui.viewmodel

import com.example.ui.util.tx
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.content.Context
import com.example.data.auth.StaffAccounts
import com.example.data.model.AiAssistantRole
import com.example.data.model.AiChatMessage
import com.example.data.model.AiForecastResult
import com.example.data.model.AppLanguage
import com.example.data.model.BusinessProfile
import com.example.data.model.BusinessTransaction
import com.example.data.model.CartLineItem
import com.example.data.model.CashbookEntry
import com.example.data.model.CounterBillDraft
import com.example.data.model.CouponBatch
import com.example.data.model.DraftCartLine
import com.example.data.model.FinanceVaultItem
import com.example.data.model.KhataEntry
import com.example.data.model.KhataParty
import com.example.data.model.PaymentCollection
import com.example.data.model.Product
import com.example.data.model.ProductEditorDraft
import com.example.data.model.ReturnNote
import com.example.data.model.RouteDay
import com.example.data.model.ScreenPermission
import com.example.data.model.ShopDocument
import com.example.data.model.StaffAttendanceRecord
import com.example.data.model.StaffExpenseEntry
import com.example.data.model.StaffMember
import com.example.data.model.StockExchangeEntry
import com.example.data.model.UnitLevel
import com.example.data.model.UnitTemplate
import com.example.data.preferences.UserPreferences
import com.example.data.repository.AiForecastRepository
import com.example.data.repository.VyaparRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import kotlin.math.abs

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface AiForecastUiState {
    data object Idle : AiForecastUiState
    data object Loading : AiForecastUiState
    data class Success(val result: AiForecastResult) : AiForecastUiState
    data class Error(val message: String) : AiForecastUiState
}

data class PermissionAlertState(
    val title: String,
    val message: String,
    val actionLabel: String
)

enum class DashboardPeriod {
    DAILY, WEEKLY, MONTHLY
}

data class ChartBucketPoint(
    val label: String,
    val sales: Double,
    val purchase: Double,
    val profit: Double
)

data class DueSupplierBillAlert(
    val transaction: BusinessTransaction,
    val supplier: KhataParty?,
    val isRouteToday: Boolean,
    val isDueOrOverdue: Boolean,
    val isCheque: Boolean = false
)

enum class CelebrationKind {
    STOCK_WAREHOUSE,
    PURCHASE_RESTOCK,
    SALE_DISPATCH,
    CASH_VAULT,
    GENERAL
}

data class SuccessCelebrationState(
    val title: String,
    val subtitle: String = "",
    val amount: Double? = null,
    val badgeLabel: String = "COMPLETED",
    val transactionId: String? = null,
    val kind: CelebrationKind = CelebrationKind.GENERAL
)

data class CategoryPerformanceMetric(
    val category: String,
    val sales: Double,
    val profit: Double
)

data class DashboardSummary(
    val period: DashboardPeriod = DashboardPeriod.WEEKLY,
    val totalSales: Double = 0.0,
    val totalPurchase: Double = 0.0,
    val netProfit: Double = 0.0,
    val cashInHand: Double = 0.0,
    val todayCashIn: Double = 0.0,
    val todayCashOut: Double = 0.0,
    val totalReceivable: Double = 0.0,
    val totalPayable: Double = 0.0,
    val totalStockValue: Double = 0.0,
    val lowStockCount: Int = 0,
    val pendingStaffCount: Int = 0,
    val todayDueAlerts: List<DueSupplierBillAlert> = emptyList(),
    val todayRouteSuppliers: List<KhataParty> = emptyList(),
    val chartPoints: List<ChartBucketPoint> = emptyList(),
    val highSellProducts: List<Product> = emptyList(),
    val lowSellProducts: List<Product> = emptyList(),
    val highProfitProducts: List<Product> = emptyList(),
    val todayBillsCount: Int = 0,
    val todaySalesTotal: Double = 0.0,
    val todayProfitTotal: Double = 0.0,
    val cashSalesTotal: Double = 0.0,
    val udharSalesTotal: Double = 0.0,
    val categorySalesShare: List<Pair<String, Double>> = emptyList(),
    val categoryPerformance: List<CategoryPerformanceMetric> = emptyList(),
    val paymentModeShare: List<Pair<String, Double>> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class VyaparViewModel(
    private val repository: VyaparRepository,
    private val aiRepository: AiForecastRepository,
    private val preferences: UserPreferences,
    private val currentUserId: String,
    private val userDisplayName: String,
    private val userEmail: String
) : ViewModel() {

    private companion object {
        const val TAG = "IbmsVM"
        const val STOP_TIMEOUT_MS = 5000L
    }

    val language: StateFlow<AppLanguage> = preferences.languageFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), AppLanguage.HINGLISH)

    val hasCompletedLanguageSetup: StateFlow<Boolean> = preferences.hasCompletedLanguageSetupFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), false)

    val trainingModeEnabled: StateFlow<Boolean> = preferences.trainingModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), false)

    val darkModeEnabled: StateFlow<Boolean> = preferences.darkModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), false)

    val improvizedStockApproved: StateFlow<Boolean> = preferences.improvizedStockApprovedFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), false)

    val activeStaffId: StateFlow<String> = preferences.activeStaffIdFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), "")

    val workspaceOwnerUid: StateFlow<String> = preferences.workspaceOwnerUidFlow
        .map { it.ifBlank { currentUserId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), currentUserId)

    private val _selectedPeriod = MutableStateFlow(DashboardPeriod.WEEKLY)
    val selectedPeriod: StateFlow<DashboardPeriod> = _selectedPeriod.asStateFlow()

    private val _actionFeedback = MutableStateFlow<String?>(null)
    val actionFeedback: StateFlow<String?> = _actionFeedback.asStateFlow()

    private val _permissionAlert = MutableStateFlow<PermissionAlertState?>(null)
    val permissionAlert: StateFlow<PermissionAlertState?> = _permissionAlert.asStateFlow()

    private var pendingRetryAction: (() -> Unit)? = null

    private val _aiState = MutableStateFlow<AiForecastUiState>(AiForecastUiState.Idle)
    val aiState: StateFlow<AiForecastUiState> = _aiState.asStateFlow()

    private val _aiChatMessages = MutableStateFlow<List<AiChatMessage>>(emptyList())
    val aiChatMessages: StateFlow<List<AiChatMessage>> = _aiChatMessages.asStateFlow()

    private val _isAiChatStreaming = MutableStateFlow(false)
    val isAiChatStreaming: StateFlow<Boolean> = _isAiChatStreaming.asStateFlow()

    private val _aiChatError = MutableStateFlow<String?>(null)
    val aiChatError: StateFlow<String?> = _aiChatError.asStateFlow()

    private val _saleCart = MutableStateFlow<List<CartLineItem>>(emptyList())
    val saleCart: StateFlow<List<CartLineItem>> = _saleCart.asStateFlow()

    private val _purchaseCart = MutableStateFlow<List<CartLineItem>>(emptyList())
    val purchaseCart: StateFlow<List<CartLineItem>> = _purchaseCart.asStateFlow()

    private val _isSavingBill = MutableStateFlow(false)
    val isSavingBill: StateFlow<Boolean> = _isSavingBill.asStateFlow()

    private val _isOperatorBusy = MutableStateFlow(false)
    val isOperatorBusy: StateFlow<Boolean> = _isOperatorBusy.asStateFlow()

    val homeShortcuts: StateFlow<List<String>> = preferences.homeShortcutsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UserPreferences.DEFAULT_HOME_SHORTCUTS)

    val partyTagsJson: StateFlow<String> = preferences.partyTagsJsonFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), "{}")

    val printerAddress: StateFlow<String> = preferences.printerAddressFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), "")

    val printerPaperMm: StateFlow<Int> = preferences.printerPaperFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), 80)

    fun setPrinter(address: String, paperMm: Int) {
        viewModelScope.launch { preferences.setPrinter(address, paperMm) }
    }

    val partyCategories: StateFlow<List<String>> = preferences.partyCategoriesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UserPreferences.DEFAULT_PARTY_CATEGORIES)

    /** Set after the boss makes a staff login, so the screen can show the Login ID and PIN once. */
    private val _staffLoginTicket = MutableStateFlow<StaffLoginTicketData?>(null)
    val staffLoginTicket: StateFlow<StaffLoginTicketData?> = _staffLoginTicket.asStateFlow()

    private val _isCreatingStaffLogin = MutableStateFlow(false)
    val isCreatingStaffLogin: StateFlow<Boolean> = _isCreatingStaffLogin.asStateFlow()

    private val _operatorAuthError = MutableStateFlow<String?>(null)
    val operatorAuthError: StateFlow<String?> = _operatorAuthError.asStateFlow()

    private val _productEditorDraft = MutableStateFlow<ProductEditorDraft?>(null)
    val productEditorDraft: StateFlow<ProductEditorDraft?> = _productEditorDraft.asStateFlow()

    private val _successCelebration = MutableStateFlow<SuccessCelebrationState?>(null)
    val successCelebration: StateFlow<SuccessCelebrationState?> = _successCelebration.asStateFlow()

    val salesDrafts: StateFlow<List<CounterBillDraft>> = preferences.salesDraftsJsonFlow
        .map { CounterBillDraft.decodeList(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val purchaseDrafts: StateFlow<List<CounterBillDraft>> = preferences.purchaseDraftsJsonFlow
        .map { CounterBillDraft.decodeList(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val bottomNavSlots: StateFlow<List<String>> = preferences.bottomNavSlotsFlow
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            listOf("INSIGHTS", "STAFF", "SETTINGS")
        )

    private fun <T> Flow<T>.toUiState(label: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                if (firestoreError?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                    _permissionAlert.value = PermissionAlertState(
                        title = "Permission Required",
                        message = "Access to $label was denied by workspace security rules. Accept permission sync or switch to an approved operator.",
                        actionLabel = "Accept & Retry"
                    )
                }
                emit(UiState.Error(rootError.message ?: "Failed to load $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    private val myRemoteMemberFlow: Flow<StaffMember?> = workspaceOwnerUid.flatMapLatest { ownerUid ->
        if (ownerUid == currentUserId) flowOf(null)
        else repository.observeMyMemberLink(ownerUid, currentUserId).catch { emit(null) }
    }

    private val canReadWorkspaceData: Flow<Boolean> = combine(
        workspaceOwnerUid,
        activeStaffId,
        myRemoteMemberFlow
    ) { ownerUid, staffId, remoteMember ->
        if (staffId.isBlank()) {
            // Operator portal hasn't selected an operator yet; still allow owner to inspect own profile/PIN & staff
            ownerUid == currentUserId
        } else if (ownerUid == currentUserId) {
            true
        } else {
            remoteMember?.verificationStatus == "APPROVED" && remoteMember.isActive
        }
    }

    val profileState: StateFlow<UiState<BusinessProfile?>> = combine(
        workspaceOwnerUid,
        canReadWorkspaceData
    ) { ownerUid, canRead -> ownerUid to canRead }
        .flatMapLatest { (ownerUid, canRead) ->
            if (!canRead) flowOf(null)
            else repository.observeProfile(ownerUid)
        }
        .toUiState("profile")

    val productsState: StateFlow<UiState<List<Product>>> = combine(
        workspaceOwnerUid,
        canReadWorkspaceData
    ) { ownerUid, canRead -> ownerUid to canRead }
        .flatMapLatest { (ownerUid, canRead) ->
            if (!canRead) flowOf(emptyList())
            else repository.observeProducts(ownerUid)
        }
        .toUiState("products")

    val transactionsState: StateFlow<UiState<List<BusinessTransaction>>> = combine(
        workspaceOwnerUid,
        canReadWorkspaceData
    ) { ownerUid, canRead -> ownerUid to canRead }
        .flatMapLatest { (ownerUid, canRead) ->
            if (!canRead) flowOf(emptyList())
            else repository.observeTransactions(ownerUid)
        }
        .toUiState("transactions")

    val cashbookState: StateFlow<UiState<List<CashbookEntry>>> = combine(
        workspaceOwnerUid,
        canReadWorkspaceData
    ) { ownerUid, canRead -> ownerUid to canRead }
        .flatMapLatest { (ownerUid, canRead) ->
            if (!canRead) flowOf(emptyList())
            else repository.observeCashbook(ownerUid)
        }
        .toUiState("cashbook")

    val partiesState: StateFlow<UiState<List<KhataParty>>> = combine(
        workspaceOwnerUid,
        canReadWorkspaceData
    ) { ownerUid, canRead -> ownerUid to canRead }
        .flatMapLatest { (ownerUid, canRead) ->
            if (!canRead) flowOf(emptyList())
            else repository.observeParties(ownerUid)
        }
        .toUiState("parties")

    val khataEntriesState: StateFlow<UiState<List<KhataEntry>>> = combine(
        workspaceOwnerUid,
        canReadWorkspaceData
    ) { ownerUid, canRead -> ownerUid to canRead }
        .flatMapLatest { (ownerUid, canRead) ->
            if (!canRead) flowOf(emptyList())
            else repository.observeKhataEntries(ownerUid)
        }
        .toUiState("khataEntries")

    val unitTemplatesState: StateFlow<UiState<List<UnitTemplate>>> = combine(
        workspaceOwnerUid,
        canReadWorkspaceData
    ) { ownerUid, canRead -> ownerUid to canRead }
        .flatMapLatest { (ownerUid, canRead) ->
            if (!canRead) flowOf(emptyList())
            else repository.observeUnitTemplates(ownerUid)
        }
        .toUiState("unitTemplates")

    val paymentCollectionsState: StateFlow<UiState<List<PaymentCollection>>> = combine(
        workspaceOwnerUid,
        canReadWorkspaceData
    ) { ownerUid, canRead -> ownerUid to canRead }
        .flatMapLatest { (ownerUid, canRead) ->
            if (!canRead) flowOf(emptyList())
            else repository.observePaymentCollections(ownerUid)
        }
        .toUiState("paymentCollections")

    val staffState: StateFlow<UiState<List<StaffMember>>> = workspaceOwnerUid.flatMapLatest { ownerUid ->
        if (ownerUid == currentUserId) {
            combine(
                repository.observeStaff(ownerUid).catch { emit(emptyList()) },
                repository.observeMemberLinks(ownerUid).catch { emit(emptyList()) }
            ) { localStaff, remoteMembers ->
                (localStaff + remoteMembers).distinctBy { it.id.ifBlank { it.authUid } }
            }
        } else {
            myRemoteMemberFlow.map { member -> listOfNotNull(member) }
        }
    }.toUiState("staff")

    val staffExpensesState: StateFlow<UiState<List<StaffExpenseEntry>>> = workspaceOwnerUid.flatMapLatest { ownerUid ->
        if (ownerUid == currentUserId) {
            repository.observeStaffExpenses(ownerUid)
        } else {
            flowOf(emptyList())
        }
    }.toUiState("staffExpenses")

    val staffAttendanceState: StateFlow<UiState<List<StaffAttendanceRecord>>> = workspaceOwnerUid.flatMapLatest { ownerUid ->
        if (ownerUid == currentUserId) {
            repository.observeStaffAttendance(ownerUid)
        } else {
            flowOf(emptyList())
        }
    }.toUiState("staffAttendance")

    val shopDocumentsState: StateFlow<UiState<List<ShopDocument>>> = workspaceOwnerUid.flatMapLatest { ownerUid ->
        if (ownerUid == currentUserId) {
            repository.observeShopDocuments(ownerUid)
        } else {
            flowOf(emptyList())
        }
    }.toUiState("shopDocuments")

    val stockExchangesState: StateFlow<UiState<List<StockExchangeEntry>>> = combine(
        workspaceOwnerUid,
        canReadWorkspaceData
    ) { ownerUid, canRead -> ownerUid to canRead }
        .flatMapLatest { (ownerUid, canRead) ->
            if (!canRead) flowOf(emptyList())
            else repository.observeStockExchanges(ownerUid)
        }
        .toUiState("stockExchanges")

    val returnNotesState: StateFlow<UiState<List<ReturnNote>>> = combine(
        workspaceOwnerUid,
        canReadWorkspaceData
    ) { ownerUid, canRead -> ownerUid to canRead }
        .flatMapLatest { (ownerUid, canRead) ->
            if (!canRead) flowOf(emptyList())
            else repository.observeReturnNotes(ownerUid)
        }
        .toUiState("returnNotes")

    // Strictly Boss-Only: NEVER observe financeVault unless ownerUid == currentUserId AND active staff is Boss!
    val financeVaultState: StateFlow<UiState<List<FinanceVaultItem>>> = combine(
        workspaceOwnerUid,
        activeStaffId
    ) { ownerUid, staffId ->
        val isBossOwner = ownerUid == currentUserId && (staffId.isBlank() || staffId == "boss_default")
        ownerUid to isBossOwner
    }.flatMapLatest { (ownerUid, isBossOwner) ->
        if (!isBossOwner) flowOf(emptyList())
        else repository.observeFinanceVault(ownerUid)
    }.toUiState("financeVault")

    val couponBatchesState: StateFlow<UiState<List<CouponBatch>>> = combine(
        workspaceOwnerUid,
        canReadWorkspaceData
    ) { ownerUid, canRead -> ownerUid to canRead }
        .flatMapLatest { (ownerUid, canRead) ->
            if (!canRead) flowOf(emptyList())
            else repository.observeCouponBatches(ownerUid)
        }
        .toUiState("couponBatches")

    val activeStaff: StateFlow<StaffMember?> = combine(
        staffState,
        activeStaffId,
        workspaceOwnerUid
    ) { staffUi, staffId, ownerUid ->
        if (staffId.isBlank()) return@combine null
        val list = (staffUi as? UiState.Success)?.data ?: emptyList()
        if (ownerUid != currentUserId) {
            list.firstOrNull { it.authUid == currentUserId || it.id == staffId }
        } else {
            list.firstOrNull { it.id == staffId || (it.authUid.isNotBlank() && it.authUid == staffId) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), null)

    val dashboardSummary: StateFlow<DashboardSummary> = combine(
        _selectedPeriod,
        productsState,
        transactionsState,
        cashbookState,
        partiesState,
        staffState
    ) { values ->
        val period = values[0] as DashboardPeriod
        @Suppress("UNCHECKED_CAST")
        val products = (values[1] as? UiState.Success<List<Product>>)?.data ?: emptyList()
        @Suppress("UNCHECKED_CAST")
        val txns = (values[2] as? UiState.Success<List<BusinessTransaction>>)?.data ?: emptyList()
        @Suppress("UNCHECKED_CAST")
        val cashbook = (values[3] as? UiState.Success<List<CashbookEntry>>)?.data ?: emptyList()
        @Suppress("UNCHECKED_CAST")
        val parties = (values[4] as? UiState.Success<List<KhataParty>>)?.data ?: emptyList()
        @Suppress("UNCHECKED_CAST")
        val staff = (values[5] as? UiState.Success<List<StaffMember>>)?.data ?: emptyList()

        buildDashboardSummary(period, products, txns, cashbook, parties, staff)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), DashboardSummary())

    init {
        // Real-time stock sync: initialized AFTER productsState so Dispatchers.Main.immediate never reads null!
        viewModelScope.launch {
            productsState.collect { uiState ->
                val freshList = (uiState as? UiState.Success)?.data ?: return@collect
                val freshById = freshList.associateBy { it.id }
                if (_saleCart.value.isNotEmpty()) {
                    _saleCart.value = _saleCart.value.mapNotNull { line ->
                        val updated = freshById[line.product.id] ?: line.product
                        line.copy(product = updated)
                    }
                }
                if (_purchaseCart.value.isNotEmpty()) {
                    _purchaseCart.value = _purchaseCart.value.map { line ->
                        val updated = freshById[line.product.id] ?: line.product
                        line.copy(product = updated)
                    }
                }
            }
        }
        // Auto-prune expired (> 24 hours) drafts on startup
        viewModelScope.launch {
            pruneExpiredDrafts(isSale = true)
            pruneExpiredDrafts(isSale = false)
        }
    }

    fun setBottomNavSlots(slots: List<String>) {
        viewModelScope.launch {
            preferences.setBottomNavSlots(slots)
        }
    }

    fun setLanguage(lang: AppLanguage, markSetupDone: Boolean = true) {
        viewModelScope.launch {
            preferences.setLanguage(lang, markSetupComplete = markSetupDone)
            val ownerUid = workspaceOwnerUid.value
            val currentProfile = (profileState.value as? UiState.Success)?.data
            if (currentProfile != null && ownerUid == currentUserId) {
                repository.saveProfile(currentProfile.copy(language = lang.code), targetOwnerUid = ownerUid)
            }
        }
    }

    fun setTrainingMode(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setTrainingMode(enabled)
            val ownerUid = workspaceOwnerUid.value
            val currentProfile = (profileState.value as? UiState.Success)?.data
            if (currentProfile != null && ownerUid == currentUserId) {
                repository.saveProfile(currentProfile.copy(trainingModeEnabled = enabled), targetOwnerUid = ownerUid)
            }
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setDarkMode(enabled)
        }
    }

    fun setImprovizedStockApproved(approved: Boolean) {
        viewModelScope.launch {
            preferences.setImprovizedStockApproved(approved)
            _actionFeedback.value = if (approved) {
                "Improvize Stock Add approved & applied live across Stock, Purchase & Sales!"
            } else {
                "Switched back to Classic Stock Add mode."
            }
        }
    }

    fun setPeriod(period: DashboardPeriod) {
        _selectedPeriod.value = period
    }

    fun clearFeedback() {
        _actionFeedback.value = null
    }

    fun clearOperatorAuthError() {
        _operatorAuthError.value = null
    }

    fun dismissSuccessCelebration() {
        _successCelebration.value = null
    }

    fun showSuccessCelebration(state: SuccessCelebrationState) {
        _successCelebration.value = state
    }

    fun initProductEditorDraft(
        editingProduct: Product?,
        autoAddToPurchase: Boolean,
        profile: BusinessProfile?,
        existingProducts: List<Product>,
        defaultSupplierName: String = ""
    ) {
        val existingDraft = _productEditorDraft.value
        val targetId = editingProduct?.id
        // Preserve active in-progress draft if returning from UnitTemplatesScreen for the same target!
        if (existingDraft != null &&
            existingDraft.editingProductId == targetId &&
            existingDraft.autoAddToPurchase == autoAddToPurchase
        ) {
            return
        }
        val parsedRanges = BusinessProfile.parseItemCodeRanges(profile?.itemCodeRanges.orEmpty())
        val initialCategory = editingProduct?.category?.ifBlank {
            parsedRanges.firstOrNull()?.category ?: "General"
        } ?: (parsedRanges.firstOrNull()?.category ?: "General")

        val initialItemCode = editingProduct?.itemCode?.takeIf { it > 0L }?.toString()
            ?: BusinessProfile.nextFreeCodeForCategory(
                categoryName = initialCategory,
                rawRanges = profile?.itemCodeRanges.orEmpty(),
                existingProducts = existingProducts,
                excludeProductId = editingProduct?.id
            ).toString()

        val initialBreakdown = editingProduct?.breakdownCounts()?.toMap().orEmpty()
        val initialAlertLvl = editingProduct?.lowStockAlertLevel?.coerceIn(1, editingProduct.normalizedLevels) ?: 1
        val initialAlertQty = if (editingProduct != null) {
            val factor = editingProduct.piecesInLevel(UnitLevel.fromNumber(initialAlertLvl)).coerceAtLeast(1L)
            (editingProduct.lowStockThresholdPieces / factor).coerceAtLeast(0L).toString()
        } else "10"

        _productEditorDraft.value = ProductEditorDraft(
            editingProductId = targetId,
            autoAddToPurchase = autoAddToPurchase,
            name = editingProduct?.name ?: "",
            category = initialCategory,
            itemCodeText = initialItemCode,
            supplierName = editingProduct?.supplierName?.ifBlank { defaultSupplierName } ?: defaultSupplierName,
            barcode = editingProduct?.barcode ?: "",
            unitLevels = editingProduct?.normalizedLevels ?: 3,
            unit1Name = editingProduct?.unit1Name ?: "Pc",
            unit2Name = editingProduct?.unit2Name ?: "Pkt",
            unit3Name = editingProduct?.unit3Name ?: "Ctn",
            unit4Name = editingProduct?.unit4Name ?: "Case",
            u1Per2Text = (editingProduct?.unit1PerUnit2 ?: 24L).toString(),
            u2Per3Text = (editingProduct?.unit2PerUnit3 ?: 12L).toString(),
            u3Per4Text = (editingProduct?.unit3PerUnit4 ?: 5L).toString(),
            extraPcs2Text = (editingProduct?.extraPiecesPerUnit2 ?: 0L).toString(),
            extraPcs3Text = (editingProduct?.extraPiecesPerUnit3 ?: 0L).toString(),
            extraPcs4Text = (editingProduct?.extraPiecesPerUnit4 ?: 0L).toString(),
            isWeightBased = editingProduct?.isWeightProduct() ?: false,
            weightMinGrams = editingProduct?.weightMinGrams?.coerceIn(1, 1000) ?: 100,
            stock1Text = if (autoAddToPurchase && editingProduct == null) "0" else (initialBreakdown[UnitLevel.LEVEL_1] ?: 0L).toString(),
            stock2Text = if (autoAddToPurchase && editingProduct == null) "0" else (initialBreakdown[UnitLevel.LEVEL_2] ?: 0L).toString(),
            stock3Text = if (autoAddToPurchase && editingProduct == null) "0" else (initialBreakdown[UnitLevel.LEVEL_3] ?: 0L).toString(),
            stock4Text = if (autoAddToPurchase && editingProduct == null) "0" else (initialBreakdown[UnitLevel.LEVEL_4] ?: 0L).toString(),
            lowStockAlertLevel = initialAlertLvl,
            lowStockQtyText = initialAlertQty,
            mrp1 = editingProduct?.mrp1?.takeIf { it > 0.0 }?.toString() ?: "",
            cp1 = editingProduct?.cp1?.takeIf { it > 0.0 }?.toString() ?: "",
            sp1 = editingProduct?.sp1?.takeIf { it > 0.0 }?.toString() ?: "",
            mrp2 = editingProduct?.mrp2?.takeIf { it > 0.0 }?.toString() ?: "",
            cp2 = editingProduct?.cp2?.takeIf { it > 0.0 }?.toString() ?: "",
            sp2 = editingProduct?.sp2?.takeIf { it > 0.0 }?.toString() ?: "",
            mrp3 = editingProduct?.mrp3?.takeIf { it > 0.0 }?.toString() ?: "",
            cp3 = editingProduct?.cp3?.takeIf { it > 0.0 }?.toString() ?: "",
            sp3 = editingProduct?.sp3?.takeIf { it > 0.0 }?.toString() ?: "",
            mrp4 = editingProduct?.mrp4?.takeIf { it > 0.0 }?.toString() ?: "",
            cp4 = editingProduct?.cp4?.takeIf { it > 0.0 }?.toString() ?: "",
            sp4 = editingProduct?.sp4?.takeIf { it > 0.0 }?.toString() ?: ""
        )
    }

    fun updateProductEditorDraft(transform: (ProductEditorDraft) -> ProductEditorDraft) {
        val current = _productEditorDraft.value ?: return
        _productEditorDraft.value = transform(current)
    }

    fun applyUnitTemplateToDraft(template: UnitTemplate) {
        val current = _productEditorDraft.value ?: return
        val levels = template.normalizedLevels
        _productEditorDraft.value = current.copy(
            unitLevels = levels,
            unit1Name = template.unit1Name,
            unit2Name = template.unit2Name,
            unit3Name = template.unit3Name,
            unit4Name = template.unit4Name,
            u1Per2Text = template.unit1PerUnit2.toString(),
            u2Per3Text = template.unit2PerUnit3.toString(),
            u3Per4Text = template.unit3PerUnit4.toString(),
            lowStockAlertLevel = template.defaultAlertLevel.coerceIn(1, levels)
        )
    }

    fun clearProductEditorDraft() {
        _productEditorDraft.value = null
    }

    fun dismissPermissionAlert() {
        _permissionAlert.value = null
        pendingRetryAction = null
    }

    fun acceptPermissionRecovery() {
        _permissionAlert.value = null
        val retry = pendingRetryAction
        pendingRetryAction = null
        viewModelScope.launch {
            if (workspaceOwnerUid.value == currentUserId && activeStaffId.value == "boss_default") {
                repository.ensureInitialSetup(userDisplayName, userEmail, language.value)
            }
            retry?.invoke()
        }
    }

    private fun handleMutationFailure(actionName: String, error: Throwable, retryBlock: (() -> Unit)? = null) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
            pendingRetryAction = retryBlock
            _permissionAlert.value = PermissionAlertState(
                title = "Permission Denied While $actionName",
                message = "Tap 'Accept & Retry' to refresh your workspace permissions and retry $actionName immediately.",
                actionLabel = "Accept & Retry"
            )
        } else {
            _actionFeedback.value = error.localizedMessage ?: "$actionName failed"
        }
    }

    // --- Operator Portal: Boss PIN, Staff Email/Password Login & 3rd-Person Sign Up ---

    fun autoEnterOwnerWorkspace(onDone: () -> Unit = {}) {
        if (_isOperatorBusy.value) return
        viewModelScope.launch {
            _isOperatorBusy.value = true
            _operatorAuthError.value = null
            val fallbackName = userDisplayName.trim().ifBlank { userEmail.substringBefore("@").ifBlank { "My Shop" } }
            val res = repository.ensureInitialSetup(
                displayName = fallbackName,
                email = userEmail,
                preferredLanguage = language.value,
                bossPin = "",
                businessName = "",
                ownerName = fallbackName,
                bossEmail = userEmail
            )
            _isOperatorBusy.value = false
            res.onSuccess {
                preferences.setWorkspaceOwnerUid(currentUserId)
                preferences.setActiveStaffId("boss_default")
                onDone()
            }.onFailure { err ->
                // Even if initial profile write had a transient error, still unlock boss workspace cleanly
                Log.w(TAG, "autoEnterOwnerWorkspace warning: ${err.message}")
                preferences.setWorkspaceOwnerUid(currentUserId)
                preferences.setActiveStaffId("boss_default")
                onDone()
            }
        }
    }

    fun enterAsBoss(pinInput: String, onSuccess: () -> Unit) {
        val currentProfile = (profileState.value as? UiState.Success)?.data
        val savedPin = currentProfile?.bossPin.orEmpty().trim()
        val cleanPin = pinInput.trim()

        if (savedPin.isNotBlank() && cleanPin != savedPin) {
            _operatorAuthError.value = "Incorrect Boss PIN. Please enter the 4-digit Boss PIN."
            return
        }

        viewModelScope.launch {
            _isOperatorBusy.value = true
            _operatorAuthError.value = null
            val res = repository.ensureInitialSetup(
                displayName = userDisplayName,
                email = userEmail,
                preferredLanguage = language.value,
                bossPin = cleanPin
            )
            _isOperatorBusy.value = false
            res.onSuccess {
                preferences.setWorkspaceOwnerUid(currentUserId)
                preferences.setActiveStaffId("boss_default")
                onSuccess()
            }.onFailure { err ->
                _operatorAuthError.value = err.localizedMessage ?: "Failed to unlock Boss workspace"
            }
        }
    }

    fun signUpAsBoss(
        businessName: String,
        ownerName: String,
        email: String,
        passwordPlain: String,
        pin: String,
        onSuccess: () -> Unit
    ) {
        val cleanBiz = businessName.trim()
        val cleanOwner = ownerName.trim()
        val cleanEmail = email.trim().lowercase()
        val cleanPass = passwordPlain.trim()
        val cleanPin = pin.trim()
        if (cleanBiz.isBlank() || cleanOwner.isBlank() || cleanEmail.isBlank() || cleanPass.length < 4 || cleanPin.length != 4) {
            _operatorAuthError.value = "Enter Shop Name, Owner Name, Email, Password (4+ chars) and 4-digit Quick PIN."
            return
        }

        viewModelScope.launch {
            _isOperatorBusy.value = true
            _operatorAuthError.value = null
            val existing = (profileState.value as? UiState.Success)?.data
            val res = if (existing != null) {
                repository.saveProfile(
                    existing.copy(
                        businessName = cleanBiz,
                        ownerName = cleanOwner,
                        bossEmail = cleanEmail,
                        bossPasswordHash = VyaparRepository.hashPassword(cleanPass),
                        bossPin = cleanPin
                    ),
                    targetOwnerUid = currentUserId
                )
            } else {
                repository.ensureInitialSetup(
                    displayName = cleanOwner,
                    email = cleanEmail,
                    preferredLanguage = language.value,
                    bossPin = cleanPin,
                    businessName = cleanBiz,
                    ownerName = cleanOwner,
                    bossEmail = cleanEmail,
                    bossPasswordPlain = cleanPass
                )
            }
            _isOperatorBusy.value = false
            res.onSuccess {
                preferences.setWorkspaceOwnerUid(currentUserId)
                preferences.setActiveStaffId("boss_default")
                _actionFeedback.value = "$cleanBiz registered & unlocked!"
                onSuccess()
            }.onFailure { err ->
                _operatorAuthError.value = err.localizedMessage ?: "Failed to create Boss profile"
            }
        }
    }

    fun loginAsBoss(
        identifier: String,
        secret: String,
        usePinMode: Boolean,
        onSuccess: () -> Unit
    ) {
        val currentProfile = (profileState.value as? UiState.Success)?.data
        val savedPin = currentProfile?.bossPin.orEmpty().trim()
        val savedEmail = currentProfile?.bossEmail.orEmpty().trim().lowercase()
        val savedHash = currentProfile?.bossPasswordHash.orEmpty().trim()
        val cleanSecret = secret.trim()

        if (usePinMode) {
            enterAsBoss(cleanSecret, onSuccess)
            return
        }

        val cleanId = identifier.trim().lowercase()
        val effectiveEmails = listOfNotNull(
            savedEmail.takeIf(String::isNotBlank),
            userEmail.trim().lowercase().takeIf(String::isNotBlank)
        )
        if (effectiveEmails.isNotEmpty() && cleanId.isNotBlank() && !effectiveEmails.contains(cleanId)) {
            _operatorAuthError.value = "Boss email does not match this shop account."
            return
        }
        val expectedHash = VyaparRepository.hashPassword(cleanSecret)
        val matchesPassword = (savedHash.isNotBlank() && savedHash == expectedHash) ||
            (savedHash.isBlank() && savedPin.isNotBlank() && cleanSecret == savedPin)

        if (savedHash.isBlank() && savedPin.isBlank()) {
            _operatorAuthError.value = "No Boss credentials set yet. Use 'Boss Sign Up' to create your shop login & 4-digit PIN."
            return
        }
        if (!matchesPassword) {
            _operatorAuthError.value = "Incorrect Boss password or PIN."
            return
        }
        enterAsBoss(savedPin.ifBlank { cleanSecret.take(4) }, onSuccess)
    }

    fun changeBossPin(
        oldPin: String,
        newPin: String,
        onSuccess: () -> Unit
    ) {
        val currentProfile = (profileState.value as? UiState.Success)?.data
        if (currentProfile == null) {
            _actionFeedback.value = "Profile not loaded yet."
            return
        }
        val savedPin = currentProfile.bossPin.trim()
        val cleanOld = oldPin.trim()
        val cleanNew = newPin.trim()
        if (savedPin.isNotBlank() && cleanOld != savedPin) {
            _actionFeedback.value = "Current Boss PIN does not match."
            return
        }
        if (cleanNew.length != 4 || !cleanNew.all(Char::isDigit)) {
            _actionFeedback.value = "New PIN must be exactly 4 digits."
            return
        }
        viewModelScope.launch {
            repository.saveProfile(currentProfile.copy(bossPin = cleanNew), targetOwnerUid = workspaceOwnerUid.value)
                .onSuccess {
                    _actionFeedback.value = "Boss PIN updated successfully!"
                    onSuccess()
                }
                .onFailure { err ->
                    handleMutationFailure("Changing Boss PIN", err) {
                        changeBossPin(oldPin, newPin, onSuccess)
                    }
                }
        }
    }

    fun forgotResetBossPin(
        verifyEmail: String,
        newPin: String,
        onSuccess: () -> Unit
    ) {
        val currentProfile = (profileState.value as? UiState.Success)?.data
        val cleanEmail = verifyEmail.trim().lowercase()
        val cleanNew = newPin.trim()
        if (cleanNew.length != 4 || !cleanNew.all(Char::isDigit)) {
            _operatorAuthError.value = "New PIN must be exactly 4 digits."
            _actionFeedback.value = "New PIN must be exactly 4 digits."
            return
        }
        val allowedEmails = listOfNotNull(
            currentProfile?.bossEmail?.trim()?.lowercase()?.takeIf(String::isNotBlank),
            userEmail.trim().lowercase().takeIf(String::isNotBlank)
        )
        if (allowedEmails.isNotEmpty() && !allowedEmails.contains(cleanEmail)) {
            val msg = "Verification failed: enter the Google/Boss email registered for this shop (${userEmail.ifBlank { "owner email" }})."
            _operatorAuthError.value = msg
            _actionFeedback.value = msg
            return
        }
        viewModelScope.launch {
            if (currentProfile != null) {
                repository.saveProfile(currentProfile.copy(bossPin = cleanNew), targetOwnerUid = currentUserId)
                    .onSuccess {
                        _operatorAuthError.value = null
                        _actionFeedback.value = "Boss PIN reset! You can login with your new 4-digit PIN."
                        onSuccess()
                    }
                    .onFailure { err ->
                        _operatorAuthError.value = err.localizedMessage ?: "Failed to reset PIN"
                    }
            } else {
                repository.ensureInitialSetup(
                    displayName = userDisplayName,
                    email = userEmail,
                    preferredLanguage = language.value,
                    bossPin = cleanNew,
                    bossEmail = cleanEmail
                ).onSuccess {
                    _operatorAuthError.value = null
                    _actionFeedback.value = "Boss PIN configured!"
                    onSuccess()
                }.onFailure { err ->
                    _operatorAuthError.value = err.localizedMessage ?: "Failed to configure PIN"
                }
            }
        }
    }

    fun resetBusinessData(
        confirmPin: String,
        onResetDone: () -> Unit = {}
    ) {
        val currentProfile = (profileState.value as? UiState.Success)?.data
        val savedPin = currentProfile?.bossPin.orEmpty().trim()
        if (savedPin.isNotBlank() && confirmPin.trim() != savedPin) {
            _actionFeedback.value = "Incorrect Boss PIN. Data reset cancelled."
            return
        }
        if (workspaceOwnerUid.value != currentUserId) {
            _actionFeedback.value = "Only the shop owner can reset test data."
            return
        }
        viewModelScope.launch {
            _isOperatorBusy.value = true
            repository.resetBusinessData(currentUserId)
                .onSuccess {
                    _saleCart.value = emptyList()
                    _purchaseCart.value = emptyList()
                    _isOperatorBusy.value = false
                    _actionFeedback.value = "All test entries cleared! Your shop profile, staff & unit presets are safe."
                    onResetDone()
                }
                .onFailure { err ->
                    _isOperatorBusy.value = false
                    handleMutationFailure("Resetting Data", err) {
                        resetBusinessData(confirmPin, onResetDone)
                    }
                }
        }
    }

    fun deleteBusinessAccount(
        confirmPin: String,
        onDeleted: () -> Unit
    ) {
        val currentProfile = (profileState.value as? UiState.Success)?.data
        val savedPin = currentProfile?.bossPin.orEmpty().trim()
        if (savedPin.isNotBlank() && confirmPin.trim() != savedPin) {
            _actionFeedback.value = "Incorrect Boss PIN. Account deletion cancelled."
            return
        }
        if (workspaceOwnerUid.value != currentUserId) {
            _actionFeedback.value = "Only the shop owner can delete the business account."
            return
        }
        viewModelScope.launch {
            _isOperatorBusy.value = true
            repository.deleteWorkspaceAndAccount(currentUserId)
                .onSuccess {
                    preferences.setActiveStaffId("")
                    preferences.setWorkspaceOwnerUid("")
                    _isOperatorBusy.value = false
                    _actionFeedback.value = "Business data & account erased."
                    onDeleted()
                }
                .onFailure { err ->
                    _isOperatorBusy.value = false
                    handleMutationFailure("Deleting Account", err) {
                        deleteBusinessAccount(confirmPin, onDeleted)
                    }
                }
        }
    }

    fun switchToOperatorPortal() {
        viewModelScope.launch {
            _operatorAuthError.value = null
            preferences.setActiveStaffId("")
        }
    }

    fun switchActiveStaff(staffId: String) {
        viewModelScope.launch {
            _operatorAuthError.value = null
            preferences.setWorkspaceOwnerUid(currentUserId)
            preferences.setActiveStaffId(staffId)
        }
    }

    fun verifyBossPin(pinInput: String): Boolean {
        val currentProfile = (profileState.value as? UiState.Success)?.data
        val savedPin = currentProfile?.bossPin.orEmpty().trim()
        return savedPin.isNotBlank() && pinInput.trim() == savedPin
    }

    fun loginStaffWithEmailPassword(
        shopCode: String,
        identifier: String,
        passwordPlain: String,
        onSuccess: () -> Unit
    ) {
        val cleanId = identifier.trim().lowercase()
        val digitsOnlyId = identifier.filter(Char::isDigit)
        val cleanCode = shopCode.trim().uppercase()
        if (cleanId.isBlank() || passwordPlain.isBlank()) {
            _operatorAuthError.value = "Enter Staff Mobile/Email and Password."
            return
        }

        fun matchesStaff(member: StaffMember): Boolean {
            val emailMatch = member.email.isNotBlank() && member.email.trim().lowercase() == cleanId
            val phoneDigits = member.phone.filter(Char::isDigit)
            val phoneMatch = digitsOnlyId.length >= 4 && phoneDigits.isNotBlank() &&
                (phoneDigits == digitsOnlyId || phoneDigits.endsWith(digitsOnlyId) || digitsOnlyId.endsWith(phoneDigits))
            return emailMatch || phoneMatch
        }

        viewModelScope.launch {
            _isOperatorBusy.value = true
            _operatorAuthError.value = null

            if (cleanCode.isNotBlank()) {
                val lookup = repository.lookupShopOwnerByCode(cleanCode)
                val pair = lookup.getOrNull()
                if (pair == null) {
                    _isOperatorBusy.value = false
                    _operatorAuthError.value = lookup.exceptionOrNull()?.localizedMessage
                        ?: "Shop Code '$cleanCode' not found."
                    return@launch
                }
                val (targetOwnerUid, _) = pair
                if (targetOwnerUid != currentUserId) {
                    val member = try {
                        repository.observeMyMemberLink(targetOwnerUid, currentUserId).first()
                    } catch (_: Exception) {
                        null
                    }
                    if (member == null || !matchesStaff(member)) {
                        _isOperatorBusy.value = false
                        _operatorAuthError.value = "No registered staff account found for '$identifier' in Shop $cleanCode. Use Staff Sign Up first."
                        return@launch
                    }
                    val expectedHash = VyaparRepository.hashPassword(passwordPlain.trim())
                    val matchesHash = member.passwordHash.isNotBlank() && member.passwordHash == expectedHash
                    val matchesPin = member.pin.isNotBlank() && member.pin.trim() == passwordPlain.trim()
                    if (!matchesHash && !matchesPin) {
                        _isOperatorBusy.value = false
                        _operatorAuthError.value = "Incorrect Password / 4-digit PIN."
                        return@launch
                    }
                    preferences.setWorkspaceOwnerUid(targetOwnerUid)
                    preferences.setActiveStaffId(currentUserId)
                    _isOperatorBusy.value = false
                    onSuccess()
                    return@launch
                }
            }

            // Local/Same-device Staff Lookup (matches Email OR Mobile Phone)
            val localStaff = try {
                repository.observeStaff(currentUserId).first()
            } catch (_: Exception) {
                (staffState.value as? UiState.Success)?.data ?: emptyList()
            }
            val match = localStaff.firstOrNull {
                it.id != "boss_default" && matchesStaff(it)
            }
            if (match == null) {
                _isOperatorBusy.value = false
                _operatorAuthError.value = "No staff account found for '$identifier'. Ask Boss to add you or sign up first."
                return@launch
            }
            val expectedHash = VyaparRepository.hashPassword(passwordPlain)
            if (match.passwordHash.isNotBlank() && match.passwordHash != expectedHash && match.pin != passwordPlain.trim()) {
                _isOperatorBusy.value = false
                _operatorAuthError.value = "Incorrect password/PIN. Please try again."
                return@launch
            }
            preferences.setWorkspaceOwnerUid(currentUserId)
            preferences.setActiveStaffId(match.id)
            _isOperatorBusy.value = false
            onSuccess()
        }
    }

    fun signUpStaffAccount(
        shopCode: String,
        name: String,
        email: String,
        phone: String,
        passwordPlain: String,
        role: String,
        onSuccess: () -> Unit
    ) {
        val cleanEmail = email.trim().lowercase()
        val cleanPhone = phone.trim()
        val cleanCode = shopCode.trim().uppercase()
        if ((cleanEmail.isBlank() && cleanPhone.isBlank()) || passwordPlain.length < 4 || name.isBlank()) {
            _operatorAuthError.value = "Enter Name, Mobile/Email, and Password (min 4 chars)."
            return
        }

        viewModelScope.launch {
            _isOperatorBusy.value = true
            _operatorAuthError.value = null

            if (cleanCode.isNotBlank()) {
                val lookup = repository.lookupShopOwnerByCode(cleanCode)
                val pair = lookup.getOrNull()
                if (pair == null) {
                    _isOperatorBusy.value = false
                    _operatorAuthError.value = lookup.exceptionOrNull()?.localizedMessage
                        ?: "Shop Code '$cleanCode' not found. Leave blank if signing up on the owner's device."
                    return@launch
                }
                val (targetOwnerUid, _) = pair
                if (targetOwnerUid != currentUserId) {
                    repository.requestJoinShopAsStaff(
                        ownerUid = targetOwnerUid,
                        name = name,
                        email = cleanEmail,
                        phone = cleanPhone,
                        passwordPlain = passwordPlain,
                        role = role
                    ).onSuccess { memberUid ->
                        preferences.setWorkspaceOwnerUid(targetOwnerUid)
                        preferences.setActiveStaffId(memberUid)
                        _isOperatorBusy.value = false
                        _actionFeedback.value = "Joined Shop $cleanCode! Waiting for Boss approval."
                        onSuccess()
                    }.onFailure { err ->
                        _isOperatorBusy.value = false
                        _operatorAuthError.value = err.localizedMessage ?: "Sign up failed"
                    }
                    return@launch
                }
            }

            // Same-device staff creation (Boss verifies later in Staff Management)
            val list = (staffState.value as? UiState.Success)?.data ?: emptyList()
            if ((cleanEmail.isNotBlank() && list.any { it.email.trim().lowercase() == cleanEmail }) ||
                (cleanPhone.filter(Char::isDigit).length >= 6 && list.any { it.phone.filter(Char::isDigit) == cleanPhone.filter(Char::isDigit) })) {
                _isOperatorBusy.value = false
                _operatorAuthError.value = "This phone/email is already registered. Please sign in."
                return@launch
            }
            val staff = StaffMember(
                name = name.trim(),
                email = cleanEmail,
                phone = cleanPhone,
                role = role,
                pin = passwordPlain.take(8),
                passwordHash = VyaparRepository.hashPassword(passwordPlain),
                verificationStatus = "PENDING",
                allowedScreens = emptyList(),
                isActive = true
            )
            repository.saveStaffMember(staff, targetOwnerUid = currentUserId).onSuccess { newId ->
                preferences.setWorkspaceOwnerUid(currentUserId)
                preferences.setActiveStaffId(newId)
                _isOperatorBusy.value = false
                _actionFeedback.value = "Registered! Waiting for Boss verification."
                onSuccess()
            }.onFailure { err ->
                _isOperatorBusy.value = false
                _operatorAuthError.value = err.localizedMessage ?: "Sign up failed"
            }
        }
    }

    fun createApprovedStaffByBoss(
        name: String,
        phone: String,
        email: String,
        passwordPlain: String,
        role: String,
        allowedScreens: List<ScreenPermission>,
        monthlySalary: Double = 0.0,
        salaryStartDateMs: Long = System.currentTimeMillis(),
        onDone: () -> Unit = {}
    ) {
        val cleanName = name.trim()
        val cleanPhone = phone.trim()
        val cleanEmail = email.trim().lowercase()
        if (cleanName.isBlank() || (cleanPhone.isBlank() && cleanEmail.isBlank()) || passwordPlain.length < 4) {
            _actionFeedback.value = "Enter Staff Name, Phone/Email, and PIN/Password (min 4 chars)."
            return
        }
        val staff = StaffMember(
            name = cleanName,
            phone = cleanPhone,
            email = cleanEmail,
            role = role.ifBlank { "STAFF" },
            pin = passwordPlain.trim().take(8),
            passwordHash = VyaparRepository.hashPassword(passwordPlain.trim()),
            verificationStatus = "APPROVED",
            allowedScreens = allowedScreens.map { it.name },
            isActive = true,
            monthlySalary = monthlySalary.coerceAtLeast(0.0),
            salaryStartDateMs = salaryStartDateMs.coerceAtLeast(0L),
            absentDays = 0
        )
        viewModelScope.launch {
            repository.saveStaffMember(staff, targetOwnerUid = workspaceOwnerUid.value).onSuccess { newStaffId ->
                val savedStaff = staff.copy(id = newStaffId)
                repository.ensureLinkedCustomerForStaff(savedStaff, targetOwnerUid = workspaceOwnerUid.value)
                _actionFeedback.value = "${staff.name} created & linked customer account ready!"
                onDone()
            }.onFailure { err ->
                handleMutationFailure("Creating Staff", err) {
                    createApprovedStaffByBoss(
                        name, phone, email, passwordPlain, role, allowedScreens,
                        monthlySalary, salaryStartDateMs, onDone
                    )
                }
            }
        }
    }

    // --- Home shortcuts & party categories (kept on this phone) ---

    fun setHomeShortcuts(keys: List<String>) {
        viewModelScope.launch { preferences.setHomeShortcuts(keys) }
    }

    fun togglePinnedShortcut(key: String) {
        val now = homeShortcuts.value
        val next = if (key in now) now - key else (now + key).takeLast(8)
        viewModelScope.launch { preferences.setHomeShortcuts(next) }
        _actionFeedback.value = if (key in now) tx("Shortcut hata diya", "Shortcut removed") else tx("Shortcut me jod diya", "Added to shortcuts")
    }

    fun setPartyTagsJson(json: String) {
        viewModelScope.launch { preferences.setPartyTagsJson(json) }
    }

    fun setPartyCategories(names: List<String>) {
        viewModelScope.launch { preferences.setPartyCategories(names) }
    }

    // --- Staff logins made by the boss (Firebase email/password, see StaffAccounts) ---

    /** A staff phone signed in with a boss-made login: open that boss's shop as this staff member. */
    fun enterStaffWorkspace(ownerUid: String) {
        viewModelScope.launch {
            _operatorAuthError.value = null
            preferences.setWorkspaceOwnerUid(ownerUid)
            preferences.setActiveStaffId(currentUserId)
        }
    }

    fun clearStaffLoginTicket() {
        _staffLoginTicket.value = null
    }

    fun createStaffWithLogin(
        appContext: Context,
        databaseId: String,
        name: String,
        phone: String,
        loginId: String,
        pin: String,
        role: String,
        allowedScreens: List<ScreenPermission>,
        monthlySalary: Double
    ) {
        val ownerUid = workspaceOwnerUid.value
        if (ownerUid != currentUserId) {
            _actionFeedback.value = tx("Sirf dukaan ka malik staff login bana sakta hai.", "Only the shop owner can create staff logins.")
            return
        }
        if (_isCreatingStaffLogin.value) return
        val shopName = (profileState.value as? UiState.Success)?.data?.businessName.orEmpty()
        viewModelScope.launch {
            _isCreatingStaffLogin.value = true
            _actionFeedback.value = tx("$name ka login ban raha hai…", "Creating login for $name…")
            val created = StaffAccounts.createLogin(
                context = appContext,
                databaseId = databaseId,
                ownerUid = ownerUid,
                loginId = loginId,
                secret = pin,
                staffName = name,
                phone = phone,
                role = role
            )
            created.onSuccess { staffUid ->
                val staff = StaffMember(
                    authUid = staffUid,
                    name = name.trim(),
                    email = loginId,
                    phone = phone.trim(),
                    role = role.ifBlank { "STAFF" },
                    pin = "",
                    passwordHash = "",
                    verificationStatus = "APPROVED",
                    allowedScreens = allowedScreens.map { it.name },
                    isActive = true,
                    monthlySalary = monthlySalary.coerceAtLeast(0.0),
                    salaryStartDateMs = System.currentTimeMillis(),
                    absentDays = 0
                )
                repository.saveStaffMember(staff, targetOwnerUid = ownerUid).onSuccess { savedId ->
                    repository.ensureLinkedCustomerForStaff(staff.copy(id = savedId), targetOwnerUid = ownerUid)
                    _staffLoginTicket.value = StaffLoginTicketData(name.trim(), loginId, pin, shopName.ifBlank { "Shop" })
                    _actionFeedback.value = tx("${name.trim()} ka login taiyaar!", "Login ready for ${name.trim()}!")
                }.onFailure { err ->
                    handleMutationFailure("Approving Staff Login", err)
                }
            }.onFailure { err ->
                _actionFeedback.value = err.message ?: tx("Staff login nahi bana", "Staff login not created")
            }
            _isCreatingStaffLogin.value = false
        }
    }

    fun approveStaffMember(
        staff: StaffMember,
        allowedScreens: List<ScreenPermission>,
        isActive: Boolean = true,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val updated = staff.copy(
                verificationStatus = "APPROVED",
                allowedScreens = allowedScreens.map { it.name },
                isActive = isActive
            )
            repository.saveStaffMember(updated, targetOwnerUid = workspaceOwnerUid.value).onSuccess {
                if (updated.linkedPartyId.isBlank()) {
                    repository.ensureLinkedCustomerForStaff(updated, targetOwnerUid = workspaceOwnerUid.value)
                }
                _actionFeedback.value = "${staff.name} approved & customer ledger linked"
                onDone()
            }.onFailure { err ->
                handleMutationFailure("Approving Staff", err) {
                    approveStaffMember(staff, allowedScreens, isActive, onDone)
                }
            }
        }
    }

    fun ensureLinkedCustomerForStaff(staff: StaffMember, onDone: (String) -> Unit = {}) {
        viewModelScope.launch {
            repository.ensureLinkedCustomerForStaff(staff, targetOwnerUid = workspaceOwnerUid.value)
                .onSuccess { partyId ->
                    if (partyId.isNotBlank()) {
                        _actionFeedback.value = "Linked customer 'Staff: ${staff.name}' ready!"
                        onDone(partyId)
                    }
                }
                .onFailure { err ->
                    handleMutationFailure("Linking Staff Customer", err) {
                        ensureLinkedCustomerForStaff(staff, onDone)
                    }
                }
        }
    }

    fun setStaffAttendance(
        staffId: String,
        dateKey: String,
        dateMs: Long,
        status: String,
        note: String = ""
    ) {
        viewModelScope.launch {
            repository.upsertStaffAttendance(
                staffId = staffId,
                dateKey = dateKey,
                dateMs = dateMs,
                status = status,
                note = note,
                targetOwnerUid = workspaceOwnerUid.value
            ).onFailure { err ->
                handleMutationFailure("Saving Staff Attendance", err) {
                    setStaffAttendance(staffId, dateKey, dateMs, status, note)
                }
            }
        }
    }

    fun saveShopDocument(doc: ShopDocument, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveShopDocument(doc, targetOwnerUid = workspaceOwnerUid.value)
                .onSuccess {
                    _actionFeedback.value = "'${doc.title}' saved to Shop Vault!"
                    onSuccess()
                }
                .onFailure { err ->
                    handleMutationFailure("Saving Shop Paper", err) { saveShopDocument(doc, onSuccess) }
                }
        }
    }

    fun deleteShopDocument(docId: String) {
        viewModelScope.launch {
            repository.deleteShopDocument(docId, targetOwnerUid = workspaceOwnerUid.value)
                .onSuccess { _actionFeedback.value = "Document removed from vault" }
                .onFailure { err ->
                    handleMutationFailure("Deleting Shop Paper", err) { deleteShopDocument(docId) }
                }
        }
    }

    fun rejectStaffMember(staff: StaffMember) {
        viewModelScope.launch {
            val updated = staff.copy(
                verificationStatus = "REJECTED",
                allowedScreens = emptyList(),
                isActive = false
            )
            repository.saveStaffMember(updated, targetOwnerUid = workspaceOwnerUid.value).onSuccess {
                _actionFeedback.value = "${staff.name} blocked"
            }.onFailure { err ->
                handleMutationFailure("Blocking Staff", err) { rejectStaffMember(staff) }
            }
        }
    }

    fun deleteStaffMember(staff: StaffMember) {
        viewModelScope.launch {
            repository.deleteStaffMember(staff, targetOwnerUid = workspaceOwnerUid.value)
                .onFailure { err ->
                    handleMutationFailure("Deleting Staff", err) { deleteStaffMember(staff) }
                }
        }
    }

    fun updateStaffSalarySetup(
        staff: StaffMember,
        monthlySalary: Double,
        salaryStartDateMs: Long,
        absentDays: Int,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val updated = staff.copy(
                monthlySalary = monthlySalary.coerceAtLeast(0.0),
                salaryStartDateMs = salaryStartDateMs.coerceAtLeast(0L),
                absentDays = absentDays.coerceIn(0, 3650)
            )
            repository.saveStaffMember(updated, targetOwnerUid = workspaceOwnerUid.value)
                .onSuccess {
                    _actionFeedback.value = "${staff.name} salary setup updated!"
                    onDone()
                }
                .onFailure { err ->
                    handleMutationFailure("Updating Staff Salary", err) {
                        updateStaffSalarySetup(staff, monthlySalary, salaryStartDateMs, absentDays, onDone)
                    }
                }
        }
    }

    fun addStaffExpense(
        staff: StaffMember,
        entryType: String,
        amount: Double,
        note: String,
        alsoLogCashbook: Boolean = false,
        onDone: () -> Unit = {}
    ) {
        val actor = activeStaff.value?.name ?: "Boss"
        viewModelScope.launch {
            repository.addStaffExpense(
                staff = staff,
                entryType = entryType,
                amount = amount,
                note = note,
                alsoLogCashbook = alsoLogCashbook,
                actorName = actor,
                targetOwnerUid = workspaceOwnerUid.value
            ).onSuccess {
                _actionFeedback.value = "Entry added for ${staff.name}"
                onDone()
            }.onFailure { err ->
                handleMutationFailure("Adding Staff Expense", err) {
                    addStaffExpense(staff, entryType, amount, note, alsoLogCashbook, onDone)
                }
            }
        }
    }

    fun deleteStaffExpense(expenseId: String) {
        viewModelScope.launch {
            repository.deleteStaffExpense(expenseId, targetOwnerUid = workspaceOwnerUid.value)
                .onSuccess { _actionFeedback.value = "Entry removed" }
                .onFailure { err ->
                    handleMutationFailure("Removing Staff Entry", err) { deleteStaffExpense(expenseId) }
                }
        }
    }

    fun settleStaffSalaryCycle(
        staff: StaffMember,
        activeEntries: List<StaffExpenseEntry>,
        payableDays: Int,
        netPayout: Double,
        note: String,
        alsoLogCashbook: Boolean,
        onDone: () -> Unit = {}
    ) {
        val actor = activeStaff.value?.name ?: "Boss"
        viewModelScope.launch {
            repository.settleStaffSalaryCycle(
                staff = staff,
                activeEntries = activeEntries,
                payableDays = payableDays,
                netPayout = netPayout,
                note = note,
                alsoLogCashbook = alsoLogCashbook,
                actorName = actor,
                targetOwnerUid = workspaceOwnerUid.value
            ).onSuccess {
                _actionFeedback.value = "${staff.name} settled ($payableDays days) & new cycle started!"
                _successCelebration.value = SuccessCelebrationState(
                    title = "Salary Cycle Settled",
                    subtitle = "${staff.name} • $payableDays payable days cleared & new cycle started",
                    amount = netPayout.coerceAtLeast(0.0),
                    badgeLabel = "PAYROLL SETTLED",
                    kind = CelebrationKind.CASH_VAULT
                )
                onDone()
            }.onFailure { err ->
                handleMutationFailure("Settling Staff Salary", err) {
                    settleStaffSalaryCycle(staff, activeEntries, payableDays, netPayout, note, alsoLogCashbook, onDone)
                }
            }
        }
    }

    fun addCustomCategoryRange(
        categoryName: String,
        startCode: Long,
        onSuccess: (Long) -> Unit = {}
    ) {
        val ownerUid = workspaceOwnerUid.value
        val currentProfile = (profileState.value as? UiState.Success)?.data
        val currentRanges = currentProfile?.itemCodeRanges.orEmpty()
        viewModelScope.launch {
            repository.addCustomItemCodeRange(
                categoryName = categoryName,
                startCode = startCode,
                currentRanges = currentRanges,
                targetOwnerUid = ownerUid
            ).onSuccess {
                _actionFeedback.value = "Category '$categoryName' (#$startCode+) added!"
                onSuccess(startCode)
            }.onFailure { err ->
                handleMutationFailure("Adding Custom Category", err) {
                    addCustomCategoryRange(categoryName, startCode, onSuccess)
                }
            }
        }
    }

    // --- AI Forecast & Multi-Turn Business AI Chat ---
    fun generateAiForecast() {
        val products = (productsState.value as? UiState.Success)?.data ?: emptyList()
        val txns = (transactionsState.value as? UiState.Success)?.data ?: emptyList()
        val parties = (partiesState.value as? UiState.Success)?.data ?: emptyList()
        val cashBalance = dashboardSummary.value.cashInHand

        viewModelScope.launch {
            _aiState.value = AiForecastUiState.Loading
            val res = aiRepository.generateForecast(
                language = language.value,
                products = products,
                transactions = txns,
                parties = parties,
                cashBalance = cashBalance
            )
            _aiState.value = res.fold(
                onSuccess = { AiForecastUiState.Success(it) },
                onFailure = { AiForecastUiState.Error(it.localizedMessage ?: "AI forecast failed") }
            )
        }
    }

    fun clearAiChatError() {
        _aiChatError.value = null
    }

    fun clearAiChat() {
        _aiChatMessages.value = emptyList()
        _aiChatError.value = null
    }

    private fun buildLiveShopContextSummary(): String {
        val profile = (profileState.value as? UiState.Success)?.data
        val products = (productsState.value as? UiState.Success)?.data.orEmpty()
        val summary = dashboardSummary.value
        val exchanges = (stockExchangesState.value as? UiState.Success)?.data.orEmpty()
        val openExchanges = exchanges.count { !it.isFullySettled() }
        val lowStockList = products.filter { it.isLowStock }.take(6).joinToString {
            "${it.name} (${it.formattedStockBreakdown()})"
        }
        val topSellers = summary.highSellProducts.take(5).joinToString {
            "${it.name} (sold ${it.totalSoldPieces} ${it.unit1Name}, rev ₹${it.totalRevenue.toInt()}, profit ₹${it.totalProfit.toInt()})"
        }
        return buildString {
            appendLine("Shop Name: ${profile?.businessName?.ifBlank { "My Shop" } ?: "My Shop"} | Category: ${profile?.businessCategory?.ifBlank { "Semi-Wholesale" } ?: "Semi-Wholesale"}")
            appendLine("Today: ${summary.todayBillsCount} bills, Sales ₹${summary.todaySalesTotal.toInt()}, Profit ₹${summary.todayProfitTotal.toInt()}")
            appendLine("Period (${summary.period.name}): Sales ₹${summary.totalSales.toInt()}, Purchase ₹${summary.totalPurchase.toInt()}, Net Profit ₹${summary.netProfit.toInt()}")
            appendLine("Live Cashbook: ₹${summary.cashInHand.toInt()} | Market Receivable (Udhar): ₹${summary.totalReceivable.toInt()} | Supplier Payable: ₹${summary.totalPayable.toInt()}")
            appendLine("Catalog: ${products.size} items, Stock Value ₹${summary.totalStockValue.toInt()}, Low Stock Items: ${summary.lowStockCount}, Open B2B Exchanges: $openExchanges")
            if (lowStockList.isNotBlank()) appendLine("Low Stock Alerts: $lowStockList")
            if (topSellers.isNotBlank()) appendLine("Top Sellers: $topSellers")
        }.trim()
    }

    fun sendAiChatMessage(
        userText: String,
        role: AiAssistantRole,
        deepMode: Boolean,
        fastMode: Boolean,
        includeLiveShopData: Boolean
    ) {
        val clean = userText.trim()
        if (clean.isBlank() || _isAiChatStreaming.value) return
        val priorHistory = _aiChatMessages.value.filter { !it.isStreaming }
        val userMsg = AiChatMessage(
            id = "u_${System.currentTimeMillis()}",
            role = "USER",
            text = clean
        )
        val modelPlaceholderId = "m_${System.currentTimeMillis() + 1L}"
        val placeholder = AiChatMessage(
            id = modelPlaceholderId,
            role = "MODEL",
            text = "",
            isStreaming = true
        )
        _aiChatError.value = null
        _isAiChatStreaming.value = true
        _aiChatMessages.value = priorHistory + userMsg + placeholder

        val shopContext = if (includeLiveShopData) buildLiveShopContextSummary() else ""

        viewModelScope.launch {
            val res = aiRepository.sendBusinessChatStream(
                userMessage = clean,
                history = priorHistory,
                role = role,
                deepMode = deepMode,
                fastMode = fastMode,
                language = language.value,
                shopContextSummary = shopContext
            ) { accumulated, modelName ->
                _aiChatMessages.value = _aiChatMessages.value.map { msg ->
                    if (msg.id == modelPlaceholderId) {
                        msg.copy(text = accumulated, modelUsed = modelName, isStreaming = true)
                    } else msg
                }
            }
            _isAiChatStreaming.value = false
            res.onSuccess { (finalText, modelName) ->
                _aiChatMessages.value = _aiChatMessages.value.map { msg ->
                    if (msg.id == modelPlaceholderId) {
                        msg.copy(text = finalText, modelUsed = modelName, isStreaming = false)
                    } else msg
                }
            }.onFailure { err ->
                _aiChatMessages.value = _aiChatMessages.value.filterNot {
                    it.id == modelPlaceholderId && it.text.isBlank()
                }.map { msg ->
                    if (msg.id == modelPlaceholderId) msg.copy(isStreaming = false) else msg
                }
                _aiChatError.value = err.localizedMessage ?: "AI assistant could not respond. Check internet and retry."
            }
        }
    }

    // --- Product CRUD ---
    fun saveProduct(product: Product, showCelebration: Boolean = true, onSuccess: (Product) -> Unit) {
        if (_isSavingBill.value) return
        val ownerUid = workspaceOwnerUid.value
        viewModelScope.launch {
            _isSavingBill.value = true
            try {
                val res = repository.saveProduct(product, targetOwnerUid = ownerUid)
                res.onSuccess { newId ->
                    clearProductEditorDraft()
                    _actionFeedback.value = "Product saved"
                    if (showCelebration) {
                        _successCelebration.value = SuccessCelebrationState(
                            title = if (product.id.isBlank()) "Product Added" else "Product Updated",
                            subtitle = "#${product.itemCode} • ${product.name} (${product.formattedStockBreakdown()})",
                            amount = null,
                            badgeLabel = "INVENTORY SYNCED",
                            kind = CelebrationKind.STOCK_WAREHOUSE
                        )
                    }
                    onSuccess(product.copy(id = newId))
                }.onFailure { err ->
                    handleMutationFailure("Saving Product", err) { saveProduct(product, showCelebration, onSuccess) }
                }
            } finally {
                _isSavingBill.value = false
            }
        }
    }

    fun saveProductsBulk(productsToCreate: List<Product>, onSuccess: (Int) -> Unit) {
        if (productsToCreate.isEmpty() || _isSavingBill.value) return
        val ownerUid = workspaceOwnerUid.value
        viewModelScope.launch {
            _isSavingBill.value = true
            try {
                val res = repository.saveProductsBulk(productsToCreate, targetOwnerUid = ownerUid)
                res.onSuccess { count ->
                    _actionFeedback.value = "$count products added to inventory"
                    _successCelebration.value = SuccessCelebrationState(
                        title = "Bulk Stock Saved",
                        subtitle = "$count new products synced to cloud inventory",
                        amount = null,
                        badgeLabel = "BULK SYNC COMPLETE",
                        kind = CelebrationKind.STOCK_WAREHOUSE
                    )
                    onSuccess(count)
                }.onFailure { err ->
                    handleMutationFailure("Bulk Saving Products", err) { saveProductsBulk(productsToCreate, onSuccess) }
                }
            } finally {
                _isSavingBill.value = false
            }
        }
    }

    fun adjustStock(product: Product, deltaPieces: Long) {
        val ownerUid = workspaceOwnerUid.value
        viewModelScope.launch {
            repository.adjustProductStock(product, deltaPieces, targetOwnerUid = ownerUid)
                .onFailure { err ->
                    handleMutationFailure("Updating Stock", err) { adjustStock(product, deltaPieces) }
                }
        }
    }

    fun deleteProduct(productId: String, onDone: () -> Unit = {}) {
        val ownerUid = workspaceOwnerUid.value
        viewModelScope.launch {
            repository.deleteProduct(productId, targetOwnerUid = ownerUid)
                .onSuccess {
                    _actionFeedback.value = "Product deleted"
                    onDone()
                }
                .onFailure { err ->
                    handleMutationFailure("Deleting Product", err) { deleteProduct(productId, onDone) }
                }
        }
    }

    fun replaceProductPermanently(
        oldProductId: String,
        newProduct: Product,
        showCelebration: Boolean = true,
        onSuccess: (Product) -> Unit
    ) {
        if (_isSavingBill.value) return
        val ownerUid = workspaceOwnerUid.value
        viewModelScope.launch {
            _isSavingBill.value = true
            try {
                repository.replaceProductPermanently(oldProductId, newProduct, targetOwnerUid = ownerUid)
                    .onSuccess { savedId ->
                        clearProductEditorDraft()
                        _actionFeedback.value = "Old item removed & '${newProduct.name}' saved!"
                        if (showCelebration) {
                            _successCelebration.value = SuccessCelebrationState(
                                title = "Product Replaced",
                                subtitle = "#${newProduct.itemCode} • ${newProduct.name} (${newProduct.formattedStockBreakdown()})",
                                amount = null,
                                badgeLabel = "OLD REMOVED & SAVED",
                                kind = CelebrationKind.STOCK_WAREHOUSE
                            )
                        }
                        onSuccess(newProduct.copy(id = savedId))
                    }
                    .onFailure { err ->
                        handleMutationFailure("Replacing Product", err) {
                            replaceProductPermanently(oldProductId, newProduct, showCelebration, onSuccess)
                        }
                    }
            } finally {
                _isSavingBill.value = false
            }
        }
    }

    // --- Unit Management System (Presets) ---
    fun saveUnitTemplate(template: UnitTemplate, onSuccess: () -> Unit = {}) {
        val ownerUid = workspaceOwnerUid.value
        viewModelScope.launch {
            repository.saveUnitTemplate(template, targetOwnerUid = ownerUid)
                .onSuccess {
                    _actionFeedback.value = "Unit preset '${template.name}' saved!"
                    onSuccess()
                }
                .onFailure { err ->
                    handleMutationFailure("Saving Unit Preset", err) { saveUnitTemplate(template, onSuccess) }
                }
        }
    }

    fun deleteUnitTemplate(templateId: String) {
        val ownerUid = workspaceOwnerUid.value
        viewModelScope.launch {
            repository.deleteUnitTemplate(templateId, targetOwnerUid = ownerUid)
                .onSuccess {
                    _actionFeedback.value = "Unit preset deleted"
                }
                .onFailure { err ->
                    handleMutationFailure("Deleting Unit Preset", err) { deleteUnitTemplate(templateId) }
                }
        }
    }

    // --- Separate Sale & Purchase Carts ---
    fun addToCart(isSale: Boolean, product: Product, level: UnitLevel = product.highestLevel(), quantity: Long = 1L) {
        val targetFlow = if (isSale) _saleCart else _purchaseCart
        val current = targetFlow.value.toMutableList()
        if (isSale) {
            val existingForProd = current.filter { it.product.id == product.id }.sumOf { it.totalPieces }
            val addPieces = quantity * product.piecesInLevel(level)
            if (existingForProd + addPieces > product.stockTotalPieces) {
                val remaining = (product.stockTotalPieces - existingForProd).coerceAtLeast(0L)
                _actionFeedback.value = "Stock limit reached for ${product.name}! Remaining: $remaining ${product.unit1Name}."
                return
            }
        }
        val existingIdx = current.indexOfFirst { it.product.id == product.id && it.unitLevel == level }
        if (existingIdx >= 0) {
            val existing = current[existingIdx]
            current[existingIdx] = existing.copy(quantity = existing.quantity + quantity)
        } else {
            current.add(CartLineItem(product = product, unitLevel = level, quantity = quantity))
        }
        targetFlow.value = current
    }

    /**
     * Stages a newly created product directly into the active Purchase Bill in memory ONLY.
     * It will NOT be saved to Firestore Stock until the user confirms and saves the Purchase Bill,
     * preventing premature visibility in Stock and zero double-counting of quantity.
     */
    fun stageNewProductForPurchase(
        product: Product,
        level: UnitLevel = product.highestLevel(),
        quantity: Long = 1L
    ) {
        val stagedId = "staged_${java.util.UUID.randomUUID().toString().replace("-", "").take(16)}"
        val stagedProduct = product.copy(
            id = stagedId,
            stockTotalPieces = 0L,
            openingStockPieces = 0L
        )
        addToCart(isSale = false, product = stagedProduct, level = level, quantity = quantity.coerceAtLeast(1L))
        _actionFeedback.value = "${stagedProduct.name} added to Purchase bill — saves to Stock when bill is confirmed."
        _successCelebration.value = SuccessCelebrationState(
            title = "Added to Purchase Bill",
            subtitle = "#${stagedProduct.itemCode} • ${stagedProduct.name} (saves to Stock with bill)",
            amount = null,
            badgeLabel = "PURCHASE ITEM READY",
            kind = CelebrationKind.PURCHASE_RESTOCK
        )
    }

    fun updateCartItem(
        isSale: Boolean,
        index: Int,
        level: UnitLevel,
        quantity: Long,
        customPrice: Double? = null,
        customRateText: String? = null
    ) {
        val targetFlow = if (isSale) _saleCart else _purchaseCart
        val current = targetFlow.value.toMutableList()
        if (index !in current.indices) return
        if (quantity <= 0L) {
            current.removeAt(index)
        } else {
            val targetItem = current[index]
            if (isSale) {
                val otherLinesPieces = current.filterIndexed { i, item ->
                    i != index && item.product.id == targetItem.product.id
                }.sumOf { it.totalPieces }
                val newPieces = quantity * targetItem.product.piecesInLevel(level)
                if (otherLinesPieces + newPieces > targetItem.product.stockTotalPieces) {
                    val availForLine = (targetItem.product.stockTotalPieces - otherLinesPieces).coerceAtLeast(0L)
                    _actionFeedback.value = "Max available for ${targetItem.product.name} is $availForLine ${targetItem.product.unit1Name}."
                    return
                }
            }
            current[index] = targetItem.copy(
                unitLevel = level,
                quantity = quantity,
                customUnitPrice = customPrice,
                customRateText = customRateText
            )
        }
        targetFlow.value = current
    }

    fun removeFromCart(isSale: Boolean, index: Int) {
        val targetFlow = if (isSale) _saleCart else _purchaseCart
        val current = targetFlow.value.toMutableList()
        if (index in current.indices) {
            current.removeAt(index)
            targetFlow.value = current
        }
    }

    fun clearCart(isSale: Boolean) {
        if (isSale) _saleCart.value = emptyList() else _purchaseCart.value = emptyList()
    }

    private suspend fun pruneExpiredDrafts(isSale: Boolean) {
        val flow = if (isSale) preferences.salesDraftsJsonFlow else preferences.purchaseDraftsJsonFlow
        val currentRaw = flow.first()
        val valid = CounterBillDraft.decodeList(currentRaw)
        val reEncoded = CounterBillDraft.encodeList(valid)
        if (reEncoded != currentRaw) {
            preferences.setDraftsJson(isSale, reEncoded)
        }
    }

    fun saveCartAsDraft(
        isSale: Boolean,
        party: KhataParty?,
        note: String = "",
        existingDraftId: String? = null,
        clearActiveCartAfter: Boolean = true
    ) {
        val targetFlow = if (isSale) _saleCart else _purchaseCart
        val items = targetFlow.value
        if (items.isEmpty()) return
        val draftId = existingDraftId?.takeIf { it.isNotBlank() }
            ?: "draft_${java.util.UUID.randomUUID().toString().replace("-", "").take(12)}"
        val total = items.sumOf { if (isSale) it.lineTotalSale else it.lineTotalPurchase }
        val newDraft = CounterBillDraft(
            id = draftId,
            isSale = isSale,
            partyId = party?.id.orEmpty(),
            partyName = party?.name?.ifBlank { if (isSale) "Walk-in Cash" else "Cash Purchase" }
                ?: if (isSale) "Walk-in Cash" else "Cash Purchase",
            note = note,
            totalAmount = total,
            lines = items.map { line ->
                DraftCartLine(
                    productId = line.product.id,
                    productName = line.product.name,
                    unitLevelNumber = line.unitLevel.levelNumber,
                    quantity = line.quantity,
                    customRateText = line.customRateText ?: line.customUnitPrice?.toString(),
                    stagedProductJson = if (line.product.id.startsWith("staged_")) {
                        CounterBillDraft.encodeStagedProduct(line.product)
                    } else null
                )
            },
            updatedAtMs = System.currentTimeMillis()
        )
        if (clearActiveCartAfter) {
            targetFlow.value = emptyList()
        }
        viewModelScope.launch {
            val flow = if (isSale) preferences.salesDraftsJsonFlow else preferences.purchaseDraftsJsonFlow
            val existing = CounterBillDraft.decodeList(flow.first()).filterNot { it.id == draftId }
            val updated = listOf(newDraft) + existing
            preferences.setDraftsJson(isSale, CounterBillDraft.encodeList(updated))
        }
    }

    fun deleteBillDraft(isSale: Boolean, draftId: String) {
        viewModelScope.launch {
            val flow = if (isSale) preferences.salesDraftsJsonFlow else preferences.purchaseDraftsJsonFlow
            val remaining = CounterBillDraft.decodeList(flow.first()).filterNot { it.id == draftId }
            preferences.setDraftsJson(isSale, CounterBillDraft.encodeList(remaining))
        }
    }

    fun restoreDraftToCart(draft: CounterBillDraft, products: List<Product>): Boolean {
        val prodById = products.associateBy { it.id }
        val restored = draft.lines.mapNotNull { line ->
            val prod = prodById[line.productId]
                ?: line.stagedProductJson?.let { CounterBillDraft.decodeStagedProduct(it) }
                ?: return@mapNotNull null
            val lvl = UnitLevel.fromNumber(line.unitLevelNumber)
            val safeQty = if (draft.isSale) {
                val maxUnits = prod.stockTotalPieces / prod.piecesInLevel(lvl).coerceAtLeast(1L)
                line.quantity.coerceAtMost(maxUnits).coerceAtLeast(0L)
            } else line.quantity.coerceAtLeast(1L)
            if (safeQty <= 0L) return@mapNotNull null
            val rateText = line.customRateText
            val customDouble = rateText?.toDoubleOrNull()
            CartLineItem(
                product = prod,
                unitLevel = lvl,
                quantity = safeQty,
                customUnitPrice = customDouble,
                customRateText = rateText
            )
        }
        if (restored.isEmpty()) {
            _actionFeedback.value = "Items in this draft are out of stock or deleted."
            return false
        }
        if (draft.isSale) _saleCart.value = restored else _purchaseCart.value = restored
        deleteBillDraft(draft.isSale, draft.id)
        return true
    }

    fun completeBill(
        isSale: Boolean,
        billNumber: String,
        billDateMs: Long,
        creditDays: Int,
        paymentMode: String,
        paidAmount: Double,
        party: KhataParty?,
        note: String,
        splitCashAmount: Double = 0.0,
        splitUpiAmount: Double = 0.0,
        dueDateOverrideMs: Long = 0L,
        couponAmount: Double = 0.0,
        couponNote: String = "",
        activeDraftId: String? = null,
        onSuccess: (txnId: String) -> Unit
    ) {
        val targetFlow = if (isSale) _saleCart else _purchaseCart
        val items = targetFlow.value
        if (items.isEmpty()) return
        if (isSale) {
            val overStock = items.groupBy { it.product.id }.values.firstOrNull { list ->
                val prod = list.first().product
                list.sumOf { it.totalPieces } > prod.stockTotalPieces
            }
            if (overStock != null) {
                val prod = overStock.first().product
                _actionFeedback.value = "Cannot sell more than available stock for ${prod.name} (${prod.stockTotalPieces} ${prod.unit1Name})."
                return
            }
        }
        val staffName = activeStaff.value?.name ?: "Boss"
        val ownerUid = workspaceOwnerUid.value
        val allStaff = (staffState.value as? UiState.Success)?.data.orEmpty()
        val linkedStaffForSale = if (isSale && party != null && party.id.isNotBlank()) {
            allStaff.firstOrNull { it.linkedPartyId == party.id }
        } else null
        val grossTotal = items.sumOf { if (isSale) it.lineTotalSale else it.lineTotalPurchase }
        val cleanCoupon = couponAmount.coerceIn(0.0, grossTotal)
        val billTotal = (grossTotal - cleanCoupon).coerceAtLeast(0.0)

        viewModelScope.launch {
            _isSavingBill.value = true
            val res = repository.recordSaleOrPurchase(
                isSale = isSale,
                billNumber = billNumber,
                billDateMs = billDateMs,
                creditDays = creditDays,
                cartItems = items,
                paymentMode = paymentMode,
                paidAmount = paidAmount,
                party = party,
                staffName = staffName,
                note = note,
                linkedStaffForSale = linkedStaffForSale,
                splitCashAmount = splitCashAmount,
                splitUpiAmount = splitUpiAmount,
                dueDateOverrideMs = dueDateOverrideMs,
                couponAmount = cleanCoupon,
                couponNote = couponNote,
                targetOwnerUid = ownerUid
            )
            _isSavingBill.value = false
            res.onSuccess { txnId ->
                targetFlow.value = emptyList()
                if (!activeDraftId.isNullOrBlank()) {
                    deleteBillDraft(isSale, activeDraftId)
                }
                val staffSuffix = if (linkedStaffForSale != null && (billTotal - paidAmount) > 0.5) {
                    " • Goods logged to ${linkedStaffForSale.name}'s salary"
                } else ""
                _actionFeedback.value = (if (isSale) "Sale invoice saved!" else "Purchase bill & stock saved!") + staffSuffix
                if (!isSale) {
                    _successCelebration.value = SuccessCelebrationState(
                        title = "Purchase Bill Recorded",
                        subtitle = "${billNumber.ifBlank { "BILL" }} • ${party?.name?.ifBlank { "Walk-in" } ?: "Walk-in"}$staffSuffix",
                        amount = billTotal,
                        badgeLabel = "STOCK UPDATED",
                        transactionId = txnId,
                        kind = CelebrationKind.PURCHASE_RESTOCK
                    )
                }
                onSuccess(txnId)
            }.onFailure { err ->
                handleMutationFailure("Saving Bill", err) {
                    completeBill(
                        isSale = isSale,
                        billNumber = billNumber,
                        billDateMs = billDateMs,
                        creditDays = creditDays,
                        paymentMode = paymentMode,
                        paidAmount = paidAmount,
                        party = party,
                        note = note,
                        splitCashAmount = splitCashAmount,
                        splitUpiAmount = splitUpiAmount,
                        dueDateOverrideMs = dueDateOverrideMs,
                        couponAmount = cleanCoupon,
                        couponNote = couponNote,
                        activeDraftId = activeDraftId,
                        onSuccess = onSuccess
                    )
                }
            }
        }
    }

    fun editExistingBill(
        oldTxn: BusinessTransaction,
        billNumber: String,
        billDateMs: Long,
        creditDays: Int,
        newCartItems: List<CartLineItem>,
        paymentMode: String,
        paidAmount: Double,
        newParty: KhataParty?,
        note: String,
        couponAmount: Double = oldTxn.couponAmount,
        couponNote: String = oldTxn.couponNote,
        onSuccess: () -> Unit
    ) {
        if (newCartItems.isEmpty()) {
            _actionFeedback.value = "Bill must keep at least 1 line item."
            return
        }
        val staffName = activeStaff.value?.name ?: "Boss"
        val ownerUid = workspaceOwnerUid.value
        viewModelScope.launch {
            _isSavingBill.value = true
            val res = repository.updateTransactionBill(
                oldTxn = oldTxn,
                billNumber = billNumber,
                billDateMs = billDateMs,
                creditDays = creditDays,
                newCartItems = newCartItems,
                paymentMode = paymentMode,
                paidAmount = paidAmount,
                newParty = newParty,
                staffName = staffName,
                note = note,
                couponAmount = couponAmount,
                couponNote = couponNote,
                targetOwnerUid = ownerUid
            )
            _isSavingBill.value = false
            res.onSuccess {
                _actionFeedback.value = "Bill ${billNumber.ifBlank { oldTxn.billNumber }} updated!"
                onSuccess()
            }.onFailure { err ->
                handleMutationFailure("Updating Bill", err) {
                    editExistingBill(
                        oldTxn, billNumber, billDateMs, creditDays, newCartItems,
                        paymentMode, paidAmount, newParty, note, couponAmount, couponNote, onSuccess
                    )
                }
            }
        }
    }

    fun settleTransactionBill(
        txn: BusinessTransaction,
        party: KhataParty?,
        payAmount: Double,
        mode: String,
        note: String = "Bill Paid",
        onSuccess: () -> Unit = {}
    ) {
        val staffName = activeStaff.value?.name ?: "Boss"
        val ownerUid = workspaceOwnerUid.value
        viewModelScope.launch {
            repository.settleTransactionBill(
                txn = txn,
                party = party,
                payAmount = payAmount,
                mode = mode,
                staffName = staffName,
                note = note,
                targetOwnerUid = ownerUid
            ).onSuccess {
                _actionFeedback.value = "${txn.billNumber.ifBlank { "Bill" }} settled & Cashbook updated!"
                _successCelebration.value = SuccessCelebrationState(
                    title = "Bill Payment Recorded",
                    subtitle = "${txn.billNumber.ifBlank { "Bill" }} • ${txn.partyName} via $mode",
                    amount = payAmount,
                    badgeLabel = "LEDGER SETTLED",
                    transactionId = txn.id,
                    kind = CelebrationKind.CASH_VAULT
                )
                onSuccess()
            }.onFailure { err ->
                handleMutationFailure("Settling Bill", err) {
                    settleTransactionBill(txn, party, payAmount, mode, note, onSuccess)
                }
            }
        }
    }

    fun recordPaymentCollection(
        transactionId: String,
        billNumber: String,
        partyName: String,
        amount: Double,
        sourceApp: String,
        verificationMode: String,
        referenceNote: String,
        collectedAtMs: Long = System.currentTimeMillis()
    ) {
        if (amount <= 0.0) return
        val ownerUid = workspaceOwnerUid.value
        viewModelScope.launch {
            repository.savePaymentCollection(
                entry = PaymentCollection(
                    transactionId = transactionId,
                    billNumber = billNumber,
                    partyName = partyName,
                    amount = amount,
                    sourceApp = sourceApp,
                    verificationMode = verificationMode,
                    referenceNote = referenceNote,
                    collectedAtMs = collectedAtMs
                ),
                targetOwnerUid = ownerUid
            ).onFailure { err ->
                handleMutationFailure("Logging Payment Collection", err) {
                    recordPaymentCollection(
                        transactionId, billNumber, partyName, amount,
                        sourceApp, verificationMode, referenceNote, collectedAtMs
                    )
                }
            }
        }
    }

    fun deletePaymentCollection(collectionId: String) {
        val ownerUid = workspaceOwnerUid.value
        viewModelScope.launch {
            repository.deletePaymentCollection(collectionId, targetOwnerUid = ownerUid)
                .onSuccess { _actionFeedback.value = "Collection entry removed" }
                .onFailure { err ->
                    handleMutationFailure("Deleting Payment Collection", err) {
                        deletePaymentCollection(collectionId)
                    }
                }
        }
    }

    // --- Cashbook & Khata ---
    fun addCashbookEntry(
        type: String,
        amount: Double,
        mode: String,
        category: String,
        description: String,
        onSuccess: () -> Unit
    ) {
        val staffName = activeStaff.value?.name ?: "Boss"
        val ownerUid = workspaceOwnerUid.value
        viewModelScope.launch {
            repository.addCashbookEntry(type, amount, mode, category, description, staffName, targetOwnerUid = ownerUid)
                .onSuccess {
                    _actionFeedback.value = "Cashbook updated"
                    _successCelebration.value = SuccessCelebrationState(
                        title = if (type == "IN") "Cash Received" else "Cash Paid Out",
                        subtitle = "${description.ifBlank { category }} ($mode)",
                        amount = amount,
                        badgeLabel = "GULLAK UPDATED",
                        kind = CelebrationKind.CASH_VAULT
                    )
                    onSuccess()
                }
                .onFailure { err ->
                    handleMutationFailure("Adding Cash Entry", err) {
                        addCashbookEntry(type, amount, mode, category, description, onSuccess)
                    }
                }
        }
    }

    fun deleteCashbookEntry(entryId: String) {
        val ownerUid = workspaceOwnerUid.value
        viewModelScope.launch {
            repository.deleteCashbookEntry(entryId, targetOwnerUid = ownerUid)
                .onFailure { err ->
                    handleMutationFailure("Deleting Cash Entry", err) { deleteCashbookEntry(entryId) }
                }
        }
    }

    fun saveParty(party: KhataParty, onSuccess: (KhataParty) -> Unit) {
        val ownerUid = workspaceOwnerUid.value
        viewModelScope.launch {
            repository.saveParty(party, targetOwnerUid = ownerUid)
                .onSuccess { newId ->
                    _actionFeedback.value = "Party saved"
                    onSuccess(party.copy(id = newId))
                }
                .onFailure { err ->
                    handleMutationFailure("Saving Party", err) { saveParty(party, onSuccess) }
                }
        }
    }

    fun recordKhataEntry(
        party: KhataParty,
        entryType: String,
        amount: Double,
        note: String,
        alsoLogCashbook: Boolean,
        paymentMode: String = "CASH",
        entryDateMs: Long = System.currentTimeMillis(),
        onSuccess: () -> Unit
    ) {
        val staffName = activeStaff.value?.name ?: "Boss"
        val ownerUid = workspaceOwnerUid.value
        viewModelScope.launch {
            repository.recordKhataEntry(
                party = party,
                entryType = entryType,
                amount = amount,
                note = note,
                staffName = staffName,
                alsoLogCashbook = alsoLogCashbook,
                paymentMode = paymentMode,
                entryDateMs = entryDateMs,
                targetOwnerUid = ownerUid
            ).onSuccess {
                _actionFeedback.value = "Ledger & Cashbook updated"
                _successCelebration.value = SuccessCelebrationState(
                    title = when (entryType) {
                        "PAYMENT_RECEIVED" -> tx("Jama Recorded (FIFO)", "Payment recorded (FIFO)")
                        "PAYMENT_PAID" -> "Supplier Payment (FIFO)"
                        "UDHAR_GIVEN" -> tx("Udhar Entry Logged", "Credit entry saved")
                        else -> "Credit Entry Logged"
                    },
                    subtitle = "${party.name}${if (note.isNotBlank()) " • $note" else ""}",
                    amount = amount,
                    badgeLabel = "KHATA SYNCED",
                    kind = CelebrationKind.CASH_VAULT
                )
                onSuccess()
            }.onFailure { err ->
                handleMutationFailure("Recording Khata Entry", err) {
                    recordKhataEntry(party, entryType, amount, note, alsoLogCashbook, paymentMode, entryDateMs, onSuccess)
                }
            }
        }
    }

    fun saveProfile(profile: BusinessProfile, onSuccess: () -> Unit = {}) {
        val ownerUid = workspaceOwnerUid.value
        viewModelScope.launch {
            repository.saveProfile(profile, targetOwnerUid = ownerUid)
                .onSuccess {
                    _actionFeedback.value = "Business profile saved"
                    onSuccess()
                }
                .onFailure { err ->
                    handleMutationFailure("Saving Profile", err) { saveProfile(profile, onSuccess) }
                }
        }
    }

    // --- B2B Semi-Wholesaler Stock Exchange ---
    fun createStockExchange(entry: StockExchangeEntry, onSuccess: () -> Unit = {}) {
        val ownerUid = workspaceOwnerUid.value
        viewModelScope.launch {
            repository.createStockExchange(entry, targetOwnerUid = ownerUid)
                .onSuccess {
                    _actionFeedback.value = "B2B Stock Exchange logged & inventory updated!"
                    _successCelebration.value = SuccessCelebrationState(
                        title = "Exchange Logged",
                        subtitle = "${entry.counterpartyShopName} • ${entry.effectiveItemsSummary()}",
                        amount = entry.totalValueInr,
                        badgeLabel = "STOCK SYNCED",
                        kind = CelebrationKind.PURCHASE_RESTOCK
                    )
                    onSuccess()
                }
                .onFailure { err ->
                    handleMutationFailure("Logging Stock Exchange", err) { createStockExchange(entry, onSuccess) }
                }
        }
    }

    fun settleExchangeWithGoods(
        entry: StockExchangeEntry,
        returnPieces: Long,
        note: String = "",
        onSuccess: () -> Unit = {}
    ) {
        val ownerUid = workspaceOwnerUid.value
        viewModelScope.launch {
            repository.settleStockExchangeWithGoods(entry, returnPieces, note, targetOwnerUid = ownerUid)
                .onSuccess {
                    _actionFeedback.value = "Goods settlement recorded & stock updated!"
                    onSuccess()
                }
                .onFailure { err ->
                    handleMutationFailure("Settling Goods Exchange", err) {
                        settleExchangeWithGoods(entry, returnPieces, note, onSuccess)
                    }
                }
        }
    }

    fun settleExchangeWithCash(
        entry: StockExchangeEntry,
        cashAmount: Double,
        mode: String,
        note: String = "",
        onSuccess: () -> Unit = {}
    ) {
        val ownerUid = workspaceOwnerUid.value
        val staffName = activeStaff.value?.name ?: "Boss"
        viewModelScope.launch {
            repository.settleStockExchangeWithCash(entry, cashAmount, mode, staffName, note, targetOwnerUid = ownerUid)
                .onSuccess {
                    _actionFeedback.value = "Cash settlement logged to Cashbook!"
                    onSuccess()
                }
                .onFailure { err ->
                    handleMutationFailure("Settling Exchange Cash", err) {
                        settleExchangeWithCash(entry, cashAmount, mode, note, onSuccess)
                    }
                }
        }
    }

    fun deleteStockExchange(exchangeId: String) {
        val ownerUid = workspaceOwnerUid.value
        viewModelScope.launch {
            repository.deleteStockExchange(exchangeId, targetOwnerUid = ownerUid)
                .onSuccess { _actionFeedback.value = "Exchange entry deleted" }
                .onFailure { err ->
                    handleMutationFailure("Deleting Stock Exchange", err) { deleteStockExchange(exchangeId) }
                }
        }
    }

    // --- Credit Notes (Sales Return) & Debit Notes (Purchase Return) ---
    fun createReturnNote(
        note: ReturnNote,
        returnedLines: List<CartLineItem>,
        party: KhataParty?,
        onSuccess: (String) -> Unit = {}
    ) {
        val ownerUid = workspaceOwnerUid.value
        val staffName = activeStaff.value?.name ?: "Boss"
        val enrichedNote = note.copy(staffName = staffName)
        viewModelScope.launch {
            repository.createReturnNote(enrichedNote, returnedLines, party, targetOwnerUid = ownerUid)
                .onSuccess { noteId ->
                    _actionFeedback.value = "${note.noteNumber} saved! Stock & ledger adjusted."
                    _successCelebration.value = SuccessCelebrationState(
                        title = if (note.noteType == "SALES_RETURN") "Credit Note Issued" else "Debit Note Issued",
                        subtitle = "${note.noteNumber} • ${note.partyName}",
                        amount = note.totalAmount,
                        badgeLabel = "RETURN SYNCED",
                        kind = CelebrationKind.SALE_DISPATCH
                    )
                    onSuccess(noteId)
                }
                .onFailure { err ->
                    handleMutationFailure("Saving Return Note", err) {
                        createReturnNote(note, returnedLines, party, onSuccess)
                    }
                }
        }
    }

    fun deleteReturnNote(noteId: String) {
        val ownerUid = workspaceOwnerUid.value
        viewModelScope.launch {
            repository.deleteReturnNote(noteId, targetOwnerUid = ownerUid)
                .onSuccess { _actionFeedback.value = "Return note deleted" }
                .onFailure { err ->
                    handleMutationFailure("Deleting Return Note", err) { deleteReturnNote(noteId) }
                }
        }
    }

    // --- Boss-Only Bank Accounts, Cards & PIN Finance Vault ---
    fun saveFinanceVaultItem(item: FinanceVaultItem, onSuccess: () -> Unit = {}) {
        val ownerUid = workspaceOwnerUid.value
        if (ownerUid != currentUserId || (activeStaffId.value.isNotBlank() && activeStaffId.value != "boss_default")) {
            _actionFeedback.value = "Only the shop owner (Boss) can modify Bank & Card Vault."
            return
        }
        viewModelScope.launch {
            repository.saveFinanceVaultItem(item, targetOwnerUid = ownerUid)
                .onSuccess {
                    _actionFeedback.value = "'${item.institutionName}' saved to Boss Vault"
                    onSuccess()
                }
                .onFailure { err ->
                    handleMutationFailure("Saving Vault Item", err) { saveFinanceVaultItem(item, onSuccess) }
                }
        }
    }

    fun deleteFinanceVaultItem(itemId: String) {
        val ownerUid = workspaceOwnerUid.value
        if (ownerUid != currentUserId || (activeStaffId.value.isNotBlank() && activeStaffId.value != "boss_default")) {
            _actionFeedback.value = "Only the shop owner (Boss) can delete Vault entries."
            return
        }
        viewModelScope.launch {
            repository.deleteFinanceVaultItem(itemId, targetOwnerUid = ownerUid)
                .onSuccess { _actionFeedback.value = "Vault entry deleted" }
                .onFailure { err ->
                    handleMutationFailure("Deleting Vault Item", err) { deleteFinanceVaultItem(itemId) }
                }
        }
    }

    // --- Coupon Counter & Serial Checklist ---
    fun saveCouponBatch(batch: CouponBatch, onSuccess: (String) -> Unit = {}) {
        val ownerUid = workspaceOwnerUid.value
        val staffName = activeStaff.value?.name ?: "Boss"
        val enriched = batch.copy(staffName = batch.staffName.ifBlank { staffName })
        viewModelScope.launch {
            repository.saveCouponBatch(enriched, targetOwnerUid = ownerUid)
                .onSuccess { batchId ->
                    _actionFeedback.value = "Coupon batch '${batch.title}' saved!"
                    onSuccess(batchId)
                }
                .onFailure { err ->
                    handleMutationFailure("Saving Coupon Batch", err) { saveCouponBatch(batch, onSuccess) }
                }
        }
    }

    fun deleteCouponBatch(batchId: String) {
        val ownerUid = workspaceOwnerUid.value
        viewModelScope.launch {
            repository.deleteCouponBatch(batchId, targetOwnerUid = ownerUid)
                .onSuccess { _actionFeedback.value = "Coupon batch deleted" }
                .onFailure { err ->
                    handleMutationFailure("Deleting Coupon Batch", err) { deleteCouponBatch(batchId) }
                }
        }
    }

    private fun buildDashboardSummary(
        period: DashboardPeriod,
        products: List<Product>,
        transactions: List<BusinessTransaction>,
        cashbook: List<CashbookEntry>,
        parties: List<KhataParty>,
        staff: List<StaffMember>
    ): DashboardSummary {
        val nowMs = System.currentTimeMillis()
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val startOfTodayMs = cal.timeInMillis
        val endOfTodayMs = startOfTodayMs + 24L * 60 * 60 * 1000L

        val periodStartMs = when (period) {
            DashboardPeriod.DAILY -> startOfTodayMs
            DashboardPeriod.WEEKLY -> startOfTodayMs - 6L * 24 * 60 * 60 * 1000
            DashboardPeriod.MONTHLY -> startOfTodayMs - 29L * 24 * 60 * 60 * 1000
        }

        val periodTxns = transactions.filter { txn ->
            txn.effectiveBillDateMs() >= periodStartMs
        }

        val totalSales = periodTxns.filter { it.type == "SALE" }.sumOf { it.totalAmount }
        val totalPurchase = periodTxns.filter { it.type == "PURCHASE" }.sumOf { it.totalAmount }
        val netProfit = periodTxns.filter { it.type == "SALE" }.sumOf { it.totalProfit }

        val cashInTotal = cashbook.filter { it.type == "IN" }.sumOf { it.amount }
        val cashOutTotal = cashbook.filter { it.type == "OUT" }.sumOf { it.amount }
        val cashInHand = cashInTotal - cashOutTotal

        val todayCashIn = cashbook.filter {
            it.type == "IN" && ((it.createdAt?.seconds ?: (nowMs / 1000L)) * 1000L) >= startOfTodayMs
        }.sumOf { it.amount }
        val todayCashOut = cashbook.filter {
            it.type == "OUT" && ((it.createdAt?.seconds ?: (nowMs / 1000L)) * 1000L) >= startOfTodayMs
        }.sumOf { it.amount }

        val totalReceivable = parties.filter { it.partyType == "CUSTOMER" && it.balance > 0.0 }.sumOf { it.balance }
        val totalPayable = parties.filter { it.partyType == "SUPPLIER" && it.balance < 0.0 }.sumOf { abs(it.balance) } +
            parties.filter { it.partyType == "CUSTOMER" && it.balance < 0.0 }.sumOf { abs(it.balance) }

        val todayCode = RouteDay.todayCode()
        val partyById = parties.associateBy { it.id }
        val todayRouteSuppliers = parties.filter {
            it.partyType == "SUPPLIER" && it.routeDay == todayCode && it.routeDay.isNotBlank()
        }

        val threeDaysAheadMs = endOfTodayMs + 2L * 24L * 60L * 60L * 1000L
        val todayDueAlerts = transactions
            .filter { it.type == "PURCHASE" && it.isPending() }
            .mapNotNull { txn ->
                val sup = partyById[txn.partyId]
                val isRouteToday = sup?.routeDay == todayCode && todayCode.isNotBlank()
                val dueMs = txn.effectiveDueDateMs()
                val isDueOrOverdue = dueMs <= endOfTodayMs
                val isCheque = txn.paymentMode.equals("CHEQUE", ignoreCase = true)
                val isUpcomingCheque = isCheque && dueMs <= threeDaysAheadMs
                if (isRouteToday || isDueOrOverdue || isUpcomingCheque) {
                    DueSupplierBillAlert(
                        transaction = txn,
                        supplier = sup,
                        isRouteToday = isRouteToday,
                        isDueOrOverdue = isDueOrOverdue,
                        isCheque = isCheque
                    )
                } else null
            }
            .sortedBy { it.transaction.effectiveDueDateMs() }

        val totalStockValue = products.sumOf { it.stockValuation() }
        val lowStockCount = products.count { it.isLowStock }
        val pendingStaffCount = staff.count { it.verificationStatus == "PENDING" }

        val chartPoints = buildChartBuckets(period, periodTxns, startOfTodayMs)

        val highSell = products.filter { it.totalSoldPieces > 0 }
            .sortedByDescending { it.totalSoldPieces }
            .take(5)
        val lowSell = products.sortedBy { it.totalSoldPieces }.take(5)
        val highProfit = products.filter { it.totalProfit > 0.0 }
            .sortedByDescending { it.totalProfit }
            .take(5)

        val todayTxns = transactions.filter { it.effectiveBillDateMs() >= startOfTodayMs }
        val todayBillsCount = todayTxns.size
        val todaySalesTotal = todayTxns.filter { it.type == "SALE" }.sumOf { it.totalAmount }
        val todayProfitTotal = todayTxns.filter { it.type == "SALE" }.sumOf { it.totalProfit }

        val periodSalesTxns = periodTxns.filter { it.type == "SALE" }
        val cashSalesTotal = periodSalesTxns.sumOf { it.paidAmount }
        val udharSalesTotal = periodSalesTxns.sumOf { it.udharAmount }

        val prodById = products.associateBy { it.id }
        val catSalesMap = linkedMapOf<String, Double>()
        val catProfitMap = linkedMapOf<String, Double>()
        periodSalesTxns.forEach { txn ->
            val lines = txn.parseLineItems()
            if (lines.isNotEmpty()) {
                lines.forEach { l ->
                    val cat = prodById[l.productId]?.category?.ifBlank { "General" } ?: "General"
                    catSalesMap[cat] = (catSalesMap[cat] ?: 0.0) + l.lineTotal
                    val lineProf = ((l.rate - l.costRate) * l.quantity).coerceAtLeast(0.0)
                    catProfitMap[cat] = (catProfitMap[cat] ?: 0.0) + lineProf
                }
            } else {
                catSalesMap["General"] = (catSalesMap["General"] ?: 0.0) + txn.totalAmount
                catProfitMap["General"] = (catProfitMap["General"] ?: 0.0) + txn.totalProfit.coerceAtLeast(0.0)
            }
        }
        val categoryShare = catSalesMap.entries.sortedByDescending { it.value }.take(5).map { it.key to it.value }
        val categoryPerformance = catSalesMap.entries
            .sortedByDescending { it.value }
            .take(5)
            .map { (cat, sales) ->
                CategoryPerformanceMetric(
                    category = cat,
                    sales = sales,
                    profit = catProfitMap[cat] ?: 0.0
                )
            }

        val modeMap = linkedMapOf<String, Double>()
        periodSalesTxns.forEach { txn ->
            val key = txn.paymentMode.ifBlank { "CASH" }
            modeMap[key] = (modeMap[key] ?: 0.0) + txn.totalAmount
        }
        val paymentShare = modeMap.entries.sortedByDescending { it.value }.map { it.key to it.value }

        return DashboardSummary(
            period = period,
            totalSales = totalSales,
            totalPurchase = totalPurchase,
            netProfit = netProfit,
            cashInHand = cashInHand,
            todayCashIn = todayCashIn,
            todayCashOut = todayCashOut,
            totalReceivable = totalReceivable,
            totalPayable = totalPayable,
            totalStockValue = totalStockValue,
            lowStockCount = lowStockCount,
            pendingStaffCount = pendingStaffCount,
            todayDueAlerts = todayDueAlerts,
            todayRouteSuppliers = todayRouteSuppliers,
            chartPoints = chartPoints,
            highSellProducts = highSell,
            lowSellProducts = lowSell,
            highProfitProducts = highProfit,
            todayBillsCount = todayBillsCount,
            todaySalesTotal = todaySalesTotal,
            todayProfitTotal = todayProfitTotal,
            cashSalesTotal = cashSalesTotal,
            udharSalesTotal = udharSalesTotal,
            categorySalesShare = categoryShare,
            categoryPerformance = categoryPerformance,
            paymentModeShare = paymentShare
        )
    }

    private fun buildChartBuckets(
        period: DashboardPeriod,
        txns: List<BusinessTransaction>,
        startOfTodayMs: Long
    ): List<ChartBucketPoint> {
        val dayMs = 24L * 60 * 60 * 1000
        return when (period) {
            DashboardPeriod.DAILY -> {
                val labels = listOf("9AM", "12PM", "3PM", "6PM", "9PM")
                val hourBuckets = listOf(0..10, 11..13, 14..16, 17..19, 20..23)
                hourBuckets.mapIndexed { idx, range ->
                    val matching = txns.filter { txn ->
                        val ms = txn.effectiveBillDateMs()
                        val c = Calendar.getInstance().apply { timeInMillis = ms }
                        c.get(Calendar.HOUR_OF_DAY) in range
                    }
                    ChartBucketPoint(
                        label = labels[idx],
                        sales = matching.filter { it.type == "SALE" }.sumOf { it.totalAmount },
                        purchase = matching.filter { it.type == "PURCHASE" }.sumOf { it.totalAmount },
                        profit = matching.filter { it.type == "SALE" }.sumOf { it.totalProfit }
                    )
                }
            }
            DashboardPeriod.WEEKLY -> {
                val dayFormat = java.text.SimpleDateFormat("EEE", java.util.Locale.getDefault())
                (6 downTo 0).map { offset ->
                    val bucketStart = startOfTodayMs - offset * dayMs
                    val bucketEnd = bucketStart + dayMs
                    val label = dayFormat.format(java.util.Date(bucketStart))
                    val matching = txns.filter { txn ->
                        val ms = txn.effectiveBillDateMs()
                        ms in bucketStart until bucketEnd
                    }
                    ChartBucketPoint(
                        label = label,
                        sales = matching.filter { it.type == "SALE" }.sumOf { it.totalAmount },
                        purchase = matching.filter { it.type == "PURCHASE" }.sumOf { it.totalAmount },
                        profit = matching.filter { it.type == "SALE" }.sumOf { it.totalProfit }
                    )
                }
            }
            DashboardPeriod.MONTHLY -> {
                (3 downTo 0).map { weekOffset ->
                    val bucketStart = startOfTodayMs - ((weekOffset + 1) * 7 - 1) * dayMs
                    val bucketEnd = bucketStart + 7 * dayMs
                    val label = "W${4 - weekOffset}"
                    val matching = txns.filter { txn ->
                        val ms = txn.effectiveBillDateMs()
                        ms in bucketStart until bucketEnd
                    }
                    ChartBucketPoint(
                        label = label,
                        sales = matching.filter { it.type == "SALE" }.sumOf { it.totalAmount },
                        purchase = matching.filter { it.type == "PURCHASE" }.sumOf { it.totalAmount },
                        profit = matching.filter { it.type == "SALE" }.sumOf { it.totalProfit }
                    )
                }
            }
        }
    }
}

/** Login details of a staff account the boss just made; shown once and then cleared. */
data class StaffLoginTicketData(
    val staffName: String,
    val loginId: String,
    val pin: String,
    val shopName: String
)
