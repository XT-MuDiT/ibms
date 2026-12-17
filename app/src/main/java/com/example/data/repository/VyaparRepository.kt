package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.AppLanguage
import com.example.data.model.BillLineSnapshot
import com.example.data.model.BusinessProfile
import com.example.data.model.BusinessTransaction
import com.example.data.model.CartLineItem
import com.example.data.model.CashbookEntry
import com.example.data.model.CouponBatch
import com.example.data.model.ExchangeLineItem
import com.example.data.model.FinanceVaultItem
import com.example.data.model.FinanceVaultType
import com.example.data.model.KhataEntry
import com.example.data.model.KhataParty
import com.example.data.model.PaymentCollection
import com.example.data.model.Product
import com.example.data.model.ReturnNote
import com.example.data.model.ReturnNoteType
import com.example.data.model.ReturnRefundMode
import com.example.data.model.ScreenPermission
import com.example.data.model.ShopDocument
import com.example.data.model.StaffAttendanceRecord
import com.example.data.model.StaffAttendanceStatus
import com.example.data.model.StaffExpenseEntry
import com.example.data.model.StaffMember
import com.example.data.model.StockExchangeDirection
import com.example.data.model.StockExchangeEntry
import com.example.data.model.StockExchangeStatus
import com.example.data.model.UnitTemplate
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import java.security.MessageDigest

class VyaparRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireAuthUid(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    private fun <T> Flow<T>.handleSnapshotErrors(
        uid: String,
        operationType: OperationType,
        path: String
    ): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser != null) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }

    fun observeProfile(ownerUid: String): Flow<BusinessProfile?> =
        userDoc(ownerUid)
            .snapshots()
            .map { snapshot ->
                snapshot.toObject(
                    BusinessProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .handleSnapshotErrors(ownerUid, OperationType.GET, "users/$ownerUid")

    fun observeProducts(ownerUid: String): Flow<List<Product>> =
        userDoc(ownerUid).collection("products")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    Product::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .handleSnapshotErrors(ownerUid, OperationType.LIST, "users/$ownerUid/products")

    fun observeTransactions(ownerUid: String): Flow<List<BusinessTransaction>> =
        userDoc(ownerUid).collection("transactions")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    BusinessTransaction::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending {
                    if (it.billDateMs > 0L) it.billDateMs else (it.createdAt?.seconds ?: 0L) * 1000L
                }
            }
            .handleSnapshotErrors(ownerUid, OperationType.LIST, "users/$ownerUid/transactions")

    fun observeCashbook(ownerUid: String): Flow<List<CashbookEntry>> =
        userDoc(ownerUid).collection("cashbook")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    CashbookEntry::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .handleSnapshotErrors(ownerUid, OperationType.LIST, "users/$ownerUid/cashbook")

    fun observeParties(ownerUid: String): Flow<List<KhataParty>> =
        userDoc(ownerUid).collection("parties")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    KhataParty::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { kotlin.math.abs(it.balance) }
            }
            .handleSnapshotErrors(ownerUid, OperationType.LIST, "users/$ownerUid/parties")

    fun observeKhataEntries(ownerUid: String): Flow<List<KhataEntry>> =
        userDoc(ownerUid).collection("khataEntries")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    KhataEntry::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .handleSnapshotErrors(ownerUid, OperationType.LIST, "users/$ownerUid/khataEntries")

    fun observeStaff(ownerUid: String): Flow<List<StaffMember>> =
        userDoc(ownerUid).collection("staff")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    StaffMember::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .handleSnapshotErrors(ownerUid, OperationType.LIST, "users/$ownerUid/staff")

    fun observeMemberLinks(ownerUid: String): Flow<List<StaffMember>> =
        userDoc(ownerUid).collection("memberLinks")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    StaffMember::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .handleSnapshotErrors(ownerUid, OperationType.LIST, "users/$ownerUid/memberLinks")

    fun observeMyMemberLink(ownerUid: String, memberUid: String): Flow<StaffMember?> =
        userDoc(ownerUid).collection("memberLinks").document(memberUid)
            .snapshots()
            .map { snapshot ->
                snapshot.toObject(
                    StaffMember::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .handleSnapshotErrors(ownerUid, OperationType.GET, "users/$ownerUid/memberLinks/$memberUid")

    fun observeUnitTemplates(ownerUid: String): Flow<List<UnitTemplate>> =
        userDoc(ownerUid).collection("unitTemplates")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    UnitTemplate::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedBy { it.name.lowercase() }
            }
            .handleSnapshotErrors(ownerUid, OperationType.LIST, "users/$ownerUid/unitTemplates")

    fun observeStaffExpenses(ownerUid: String): Flow<List<StaffExpenseEntry>> =
        userDoc(ownerUid).collection("staffExpenses")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    StaffExpenseEntry::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending {
                    if (it.entryDateMs > 0L) it.entryDateMs else (it.createdAt?.seconds ?: 0L) * 1000L
                }
            }
            .handleSnapshotErrors(ownerUid, OperationType.LIST, "users/$ownerUid/staffExpenses")

    fun observeStaffAttendance(ownerUid: String): Flow<List<StaffAttendanceRecord>> =
        userDoc(ownerUid).collection("staffAttendance")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    StaffAttendanceRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.dateMs }
            }
            .handleSnapshotErrors(ownerUid, OperationType.LIST, "users/$ownerUid/staffAttendance")

    fun observeShopDocuments(ownerUid: String): Flow<List<ShopDocument>> =
        userDoc(ownerUid).collection("shopDocuments")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    ShopDocument::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .handleSnapshotErrors(ownerUid, OperationType.LIST, "users/$ownerUid/shopDocuments")

    fun observePaymentCollections(ownerUid: String): Flow<List<PaymentCollection>> =
        userDoc(ownerUid).collection("paymentCollections")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    PaymentCollection::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.collectedAtMs }
            }
            .handleSnapshotErrors(ownerUid, OperationType.LIST, "users/$ownerUid/paymentCollections")

    fun observeStockExchanges(ownerUid: String): Flow<List<StockExchangeEntry>> =
        userDoc(ownerUid).collection("stockExchanges")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    StockExchangeEntry::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending {
                    if (it.exchangeDateMs > 0L) it.exchangeDateMs else (it.createdAt?.seconds ?: 0L) * 1000L
                }
            }
            .handleSnapshotErrors(ownerUid, OperationType.LIST, "users/$ownerUid/stockExchanges")

    fun observeReturnNotes(ownerUid: String): Flow<List<ReturnNote>> =
        userDoc(ownerUid).collection("returnNotes")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    ReturnNote::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending {
                    if (it.noteDateMs > 0L) it.noteDateMs else (it.createdAt?.seconds ?: 0L) * 1000L
                }
            }
            .handleSnapshotErrors(ownerUid, OperationType.LIST, "users/$ownerUid/returnNotes")

    fun observeFinanceVault(ownerUid: String): Flow<List<FinanceVaultItem>> =
        userDoc(ownerUid).collection("financeVault")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    FinanceVaultItem::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .handleSnapshotErrors(ownerUid, OperationType.LIST, "users/$ownerUid/financeVault")

    fun observeCouponBatches(ownerUid: String): Flow<List<CouponBatch>> =
        userDoc(ownerUid).collection("couponBatches")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    CouponBatch::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending {
                    if (it.countedAtMs > 0L) it.countedAtMs else (it.createdAt?.seconds ?: 0L) * 1000L
                }
            }
            .handleSnapshotErrors(ownerUid, OperationType.LIST, "users/$ownerUid/couponBatches")

    suspend fun ensureInitialSetup(
        displayName: String,
        email: String,
        preferredLanguage: AppLanguage,
        bossPin: String = "",
        businessName: String = "",
        ownerName: String = "",
        bossEmail: String = "",
        bossPasswordPlain: String = ""
    ): Result<Unit> {
        val uid = requireAuthUid()
        val profileRef = userDoc(uid)
        val bossRef = profileRef.collection("staff").document("boss_default")
        val shopCode = BusinessProfile.defaultShopCodeForUid(uid)
        return try {
            val profileSnap = profileRef.get().await()
            if (!profileSnap.exists()) {
                val cleanBiz = businessName.trim().take(120)
                val cleanOwner = ownerName.trim().take(100)
                val cleanBossEmail = bossEmail.trim().lowercase().take(120)
                val bossPwHash = if (bossPasswordPlain.isNotBlank()) hashPassword(bossPasswordPlain.trim()) else ""
                val defaultProfile = mapOf(
                    "userId" to uid,
                    "shopCode" to shopCode,
                    "bossPin" to bossPin.trim().take(8),
                    "bossEmail" to cleanBossEmail,
                    "bossPasswordHash" to bossPwHash,
                    "businessName" to cleanBiz,
                    "ownerName" to cleanOwner,
                    "businessAddress" to "",
                    "businessCategory" to "",
                    "gstNumber" to "",
                    "mobileNumber" to "",
                    "upiId" to "",
                    "signatureStrokes" to "",
                    "language" to preferredLanguage.code,
                    "itemCodeRanges" to BusinessProfile.DEFAULT_ITEM_CODE_RANGES,
                    "trainingModeEnabled" to false,
                    "billCounterSale" to 1L,
                    "billCounterPurchase" to 1L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                profileRef.set(defaultProfile).await()
                publishShopCode(uid, shopCode, cleanBiz)
            } else {
                val existingCode = profileSnap.getString("shopCode").orEmpty()
                if (existingCode.isBlank()) {
                    profileRef.update(
                        mapOf(
                            "shopCode" to shopCode,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                    publishShopCode(uid, shopCode, profileSnap.getString("businessName").orEmpty())
                }
                val patchUpdates = mutableMapOf<String, Any>()
                if (bossPin.isNotBlank() && profileSnap.getString("bossPin").isNullOrBlank()) {
                    patchUpdates["bossPin"] = bossPin.trim().take(8)
                }
                if (businessName.isNotBlank() && profileSnap.getString("businessName").isNullOrBlank()) {
                    patchUpdates["businessName"] = businessName.trim().take(120)
                }
                if (ownerName.isNotBlank() && profileSnap.getString("ownerName").isNullOrBlank()) {
                    patchUpdates["ownerName"] = ownerName.trim().take(100)
                }
                if (bossEmail.isNotBlank() && profileSnap.getString("bossEmail").isNullOrBlank()) {
                    patchUpdates["bossEmail"] = bossEmail.trim().lowercase().take(120)
                }
                if (bossPasswordPlain.isNotBlank() && profileSnap.getString("bossPasswordHash").isNullOrBlank()) {
                    patchUpdates["bossPasswordHash"] = hashPassword(bossPasswordPlain.trim())
                }
                if (patchUpdates.isNotEmpty()) {
                    patchUpdates["updatedAt"] = FieldValue.serverTimestamp()
                    profileRef.update(patchUpdates).await()
                    if (patchUpdates.containsKey("businessName")) {
                        publishShopCode(uid, existingCode.ifBlank { shopCode }, businessName)
                    }
                }
            }

            val bossSnap = bossRef.get().await()
            if (!bossSnap.exists()) {
                val bossPayload = mapOf(
                    "userId" to uid,
                    "authUid" to uid,
                    "name" to (ownerName.ifBlank { displayName }.ifBlank { "Boss (Owner)" }.take(100)),
                    "email" to bossEmail.ifBlank { email }.trim().lowercase().take(120),
                    "phone" to "",
                    "role" to "BOSS",
                    "pin" to bossPin.ifBlank { "0000" }.take(8),
                    "passwordHash" to if (bossPasswordPlain.isNotBlank()) hashPassword(bossPasswordPlain.trim()) else "",
                    "verificationStatus" to "APPROVED",
                    "allowedScreens" to ScreenPermission.ALL_NAMES,
                    "isActive" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                bossRef.set(bossPayload).await()
            }

            // Seed default unit hierarchy presets once if empty
            val tmplColl = profileRef.collection("unitTemplates")
            val existingTemplates = tmplColl.limit(1).get().await()
            if (existingTemplates.isEmpty) {
                val batch = db.batch()
                UnitTemplate.DEFAULT_TEMPLATES.forEach { preset ->
                    val ref = tmplColl.document()
                    batch.set(
                        ref,
                        mapOf(
                            "userId" to uid,
                            "name" to preset.name.take(80),
                            "unitLevels" to preset.unitLevels.coerceIn(1, 4),
                            "unit1Name" to preset.unit1Name.take(30),
                            "unit2Name" to preset.unit2Name.take(30),
                            "unit3Name" to preset.unit3Name.take(30),
                            "unit4Name" to preset.unit4Name.take(30),
                            "unit1PerUnit2" to preset.unit1PerUnit2.coerceAtLeast(1L),
                            "unit2PerUnit3" to preset.unit2PerUnit3.coerceAtLeast(1L),
                            "unit3PerUnit4" to preset.unit3PerUnit4.coerceAtLeast(1L),
                            "defaultAlertLevel" to preset.defaultAlertLevel.coerceIn(1, 4),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, profileRef.path)
            Result.failure(e)
        }
    }

    private suspend fun publishShopCode(ownerUid: String, rawCode: String, businessName: String) {
        val code = rawCode.trim().uppercase()
        if (code.isBlank()) return
        val codeRef = db.collection("shopCodes").document(code)
        try {
            val snap = codeRef.get().await()
            if (!snap.exists()) {
                codeRef.set(
                    mapOf(
                        "ownerUid" to ownerUid,
                        "businessName" to businessName.trim().take(120),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else if (snap.getString("ownerUid") == ownerUid) {
                codeRef.update(
                    mapOf(
                        "businessName" to businessName.trim().take(120),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        } catch (e: Exception) {
            // Non-blocking secondary directory sync
            if (e is CancellationException) throw e
        }
    }

    suspend fun lookupShopOwnerByCode(rawCode: String): Result<Pair<String, String>?> {
        requireAuthUid()
        val code = rawCode.trim().uppercase()
        if (code.isBlank()) return Result.success(null)
        val docRef = db.collection("shopCodes").document(code)
        return try {
            val snap = docRef.get().await()
            if (!snap.exists()) {
                Result.success(null)
            } else {
                val ownerUid = snap.getString("ownerUid").orEmpty()
                val shopName = snap.getString("businessName").orEmpty()
                if (ownerUid.isBlank()) Result.success(null) else Result.success(ownerUid to shopName)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun requestJoinShopAsStaff(
        ownerUid: String,
        name: String,
        email: String,
        phone: String,
        passwordPlain: String,
        role: String
    ): Result<String> {
        val memberUid = requireAuthUid()
        val docRef = userDoc(ownerUid).collection("memberLinks").document(memberUid)
        return try {
            val existing = docRef.get().await()
            val passwordHash = hashPassword(passwordPlain)
            if (existing.exists()) {
                // Re-joining cleanly if blocked/deleted earlier: delete & re-create as PENDING
                docRef.delete().await()
            }
            docRef.set(
                mapOf(
                    "userId" to ownerUid,
                    "authUid" to memberUid,
                    "name" to name.trim().take(100),
                    "email" to email.trim().lowercase().take(120),
                    "phone" to phone.trim().take(20),
                    "role" to role.ifBlank { "STAFF" }.take(30),
                    "pin" to "1234",
                    "passwordHash" to passwordHash,
                    "verificationStatus" to "PENDING",
                    "allowedScreens" to emptyList<String>(),
                    "isActive" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(memberUid)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveProfile(
        profile: BusinessProfile,
        targetOwnerUid: String = requireAuthUid()
    ): Result<Unit> {
        requireAuthUid()
        val docRef = userDoc(targetOwnerUid)
        val safeCode = profile.shopCode.ifBlank { BusinessProfile.defaultShopCodeForUid(targetOwnerUid) }.trim().uppercase().take(16)
        return try {
            val existingSnap = docRef.get().await()
            if (existingSnap.exists()) {
                val updates = mapOf(
                    "shopCode" to safeCode,
                    "bossPin" to profile.bossPin.trim().take(8),
                    "bossEmail" to profile.bossEmail.trim().lowercase().take(120),
                    "bossPasswordHash" to profile.bossPasswordHash.take(128),
                    "businessName" to profile.businessName.trim().take(120),
                    "ownerName" to profile.ownerName.trim().take(100),
                    "businessAddress" to profile.businessAddress.trim().take(300),
                    "businessCategory" to profile.businessCategory.trim().take(80),
                    "gstNumber" to profile.gstNumber.trim().take(25),
                    "mobileNumber" to profile.mobileNumber.trim().take(20),
                    "upiId" to profile.upiId.trim().take(80),
                    "signatureStrokes" to profile.signatureStrokes.take(20000),
                    "language" to profile.language,
                    "itemCodeRanges" to profile.itemCodeRanges.take(12),
                    "trainingModeEnabled" to profile.trainingModeEnabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
            } else {
                val payload = mapOf(
                    "userId" to targetOwnerUid,
                    "shopCode" to safeCode,
                    "bossPin" to profile.bossPin.trim().take(8),
                    "bossEmail" to profile.bossEmail.trim().lowercase().take(120),
                    "bossPasswordHash" to profile.bossPasswordHash.take(128),
                    "businessName" to profile.businessName.trim().take(120),
                    "ownerName" to profile.ownerName.trim().take(100),
                    "businessAddress" to profile.businessAddress.trim().take(300),
                    "businessCategory" to profile.businessCategory.trim().take(80),
                    "gstNumber" to profile.gstNumber.trim().take(25),
                    "mobileNumber" to profile.mobileNumber.trim().take(20),
                    "upiId" to profile.upiId.trim().take(80),
                    "signatureStrokes" to profile.signatureStrokes.take(20000),
                    "language" to profile.language,
                    "itemCodeRanges" to profile.itemCodeRanges.take(12),
                    "trainingModeEnabled" to profile.trainingModeEnabled,
                    "billCounterSale" to profile.billCounterSale.coerceAtLeast(1L),
                    "billCounterPurchase" to profile.billCounterPurchase.coerceAtLeast(1L),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            publishShopCode(targetOwnerUid, safeCode, profile.businessName)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveProduct(
        product: Product,
        targetOwnerUid: String = requireAuthUid()
    ): Result<String> {
        requireAuthUid()
        val collection = userDoc(targetOwnerUid).collection("products")
        val isUpdate = product.id.isNotBlank()
        val docRef = if (isUpdate) collection.document(product.id) else collection.document()
        val levels = product.unitLevels.coerceIn(1, 4)
        val fieldsMap = mapOf(
            "name" to product.name.trim().take(120),
            "sku" to product.sku.trim().take(60),
            "itemCode" to product.itemCode.coerceIn(0L, 999999L),
            "category" to product.category.trim().ifBlank { "General" }.take(60),
            "supplierName" to product.supplierName.trim().take(100),
            "barcode" to product.barcode.trim().take(80),
            "unitLevels" to levels,
            "unit1Name" to product.unit1Name.trim().ifBlank { "Pc" }.take(30),
            "unit2Name" to product.unit2Name.trim().ifBlank { "Pkt" }.take(30),
            "unit3Name" to product.unit3Name.trim().ifBlank { "Ctn" }.take(30),
            "unit4Name" to product.unit4Name.trim().ifBlank { "Case" }.take(30),
            "unit1PerUnit2" to product.unit1PerUnit2.coerceAtLeast(1L),
            "unit2PerUnit3" to product.unit2PerUnit3.coerceAtLeast(1L),
            "unit3PerUnit4" to product.unit3PerUnit4.coerceAtLeast(1L),
            "extraPiecesPerUnit2" to product.extraPiecesPerUnit2.coerceAtLeast(0L),
            "extraPiecesPerUnit3" to product.extraPiecesPerUnit3.coerceAtLeast(0L),
            "extraPiecesPerUnit4" to product.extraPiecesPerUnit4.coerceAtLeast(0L),
            "isWeightBased" to product.isWeightBased,
            "weightMinGrams" to product.weightMinGrams.coerceIn(1, 1000),
            "stockTotalPieces" to product.stockTotalPieces.coerceAtLeast(0L),
            "openingStockPieces" to if (isUpdate) {
                product.openingStockPieces.coerceAtLeast(0L)
            } else {
                product.stockTotalPieces.coerceAtLeast(0L)
            },
            "lowStockThresholdPieces" to product.lowStockThresholdPieces.coerceAtLeast(0L),
            "lowStockAlertLevel" to product.lowStockAlertLevel.coerceIn(1, levels),
            "mrp1" to product.mrp1.coerceAtLeast(0.0),
            "cp1" to product.cp1.coerceAtLeast(0.0),
            "sp1" to product.sp1.coerceAtLeast(0.0),
            "mrp2" to product.mrp2.coerceAtLeast(0.0),
            "cp2" to product.cp2.coerceAtLeast(0.0),
            "sp2" to product.sp2.coerceAtLeast(0.0),
            "mrp3" to product.mrp3.coerceAtLeast(0.0),
            "cp3" to product.cp3.coerceAtLeast(0.0),
            "sp3" to product.sp3.coerceAtLeast(0.0),
            "mrp4" to product.mrp4.coerceAtLeast(0.0),
            "cp4" to product.cp4.coerceAtLeast(0.0),
            "sp4" to product.sp4.coerceAtLeast(0.0),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        return try {
            if (isUpdate) {
                withTimeoutOrNull(1200L) {
                    docRef.set(fieldsMap, SetOptions.merge()).await()
                }
            } else {
                val createPayload = fieldsMap + mapOf(
                    "userId" to targetOwnerUid,
                    "totalSoldPieces" to 0L,
                    "totalRevenue" to 0.0,
                    "totalProfit" to 0.0,
                    "createdAt" to FieldValue.serverTimestamp()
                )
                withTimeoutOrNull(1200L) {
                    docRef.set(createPayload).await()
                }
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (isUpdate) OperationType.UPDATE else OperationType.CREATE,
                docRef.path
            )
            Result.failure(e)
        }
    }

    suspend fun saveProductsBulk(
        productsToCreate: List<Product>,
        targetOwnerUid: String = requireAuthUid()
    ): Result<Int> {
        requireAuthUid()
        if (productsToCreate.isEmpty()) return Result.success(0)
        return try {
            val collection = userDoc(targetOwnerUid).collection("products")
            var created = 0
            productsToCreate.chunked(200).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { product ->
                    val docRef = collection.document()
                    val levels = product.unitLevels.coerceIn(1, 4)
                    val payload = mapOf(
                        "userId" to targetOwnerUid,
                        "name" to product.name.trim().take(120),
                        "sku" to product.sku.trim().take(60),
                        "itemCode" to product.itemCode.coerceIn(0L, 999999L),
                        "category" to product.category.trim().ifBlank { "General" }.take(60),
                        "supplierName" to product.supplierName.trim().take(100),
                        "barcode" to product.barcode.trim().take(80),
                        "unitLevels" to levels,
                        "unit1Name" to product.unit1Name.trim().ifBlank { "Pc" }.take(30),
                        "unit2Name" to product.unit2Name.trim().ifBlank { "Pkt" }.take(30),
                        "unit3Name" to product.unit3Name.trim().ifBlank { "Ctn" }.take(30),
                        "unit4Name" to product.unit4Name.trim().ifBlank { "Case" }.take(30),
                        "unit1PerUnit2" to product.unit1PerUnit2.coerceAtLeast(1L),
                        "unit2PerUnit3" to product.unit2PerUnit3.coerceAtLeast(1L),
                        "unit3PerUnit4" to product.unit3PerUnit4.coerceAtLeast(1L),
                        "extraPiecesPerUnit2" to product.extraPiecesPerUnit2.coerceAtLeast(0L),
                        "extraPiecesPerUnit3" to product.extraPiecesPerUnit3.coerceAtLeast(0L),
                        "extraPiecesPerUnit4" to product.extraPiecesPerUnit4.coerceAtLeast(0L),
                        "isWeightBased" to product.isWeightBased,
                        "weightMinGrams" to product.weightMinGrams.coerceIn(1, 1000),
                        "stockTotalPieces" to product.stockTotalPieces.coerceAtLeast(0L),
                        "openingStockPieces" to product.stockTotalPieces.coerceAtLeast(0L),
                        "lowStockThresholdPieces" to product.lowStockThresholdPieces.coerceAtLeast(0L),
                        "lowStockAlertLevel" to product.lowStockAlertLevel.coerceIn(1, levels),
                        "mrp1" to product.mrp1.coerceAtLeast(0.0),
                        "cp1" to product.cp1.coerceAtLeast(0.0),
                        "sp1" to product.sp1.coerceAtLeast(0.0),
                        "mrp2" to product.mrp2.coerceAtLeast(0.0),
                        "cp2" to product.cp2.coerceAtLeast(0.0),
                        "sp2" to product.sp2.coerceAtLeast(0.0),
                        "mrp3" to product.mrp3.coerceAtLeast(0.0),
                        "cp3" to product.cp3.coerceAtLeast(0.0),
                        "sp3" to product.sp3.coerceAtLeast(0.0),
                        "mrp4" to product.mrp4.coerceAtLeast(0.0),
                        "cp4" to product.cp4.coerceAtLeast(0.0),
                        "sp4" to product.sp4.coerceAtLeast(0.0),
                        "totalSoldPieces" to 0L,
                        "totalRevenue" to 0.0,
                        "totalProfit" to 0.0,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    batch.set(docRef, payload)
                    created++
                }
                withTimeoutOrNull(1400L) {
                    batch.commit().await()
                }
            }
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$targetOwnerUid/products")
            Result.failure(e)
        }
    }

    suspend fun adjustProductStock(
        product: Product,
        deltaPieces: Long,
        targetOwnerUid: String = requireAuthUid()
    ): Result<Unit> {
        requireAuthUid()
        require(product.id.isNotBlank()) { "Product ID must not be blank" }
        val docRef = userDoc(targetOwnerUid).collection("products").document(product.id)
        val newStock = (product.stockTotalPieces + deltaPieces).coerceAtLeast(0L)
        return try {
            withTimeoutOrNull(1200L) {
                docRef.update(
                    mapOf(
                        "stockTotalPieces" to newStock,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteProduct(
        productId: String,
        targetOwnerUid: String = requireAuthUid()
    ): Result<Unit> {
        requireAuthUid()
        val docRef = userDoc(targetOwnerUid).collection("products").document(productId)
        return try {
            withTimeoutOrNull(1200L) {
                docRef.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun replaceProductPermanently(
        oldProductId: String,
        newProduct: Product,
        targetOwnerUid: String = requireAuthUid()
    ): Result<String> {
        requireAuthUid()
        val collection = userDoc(targetOwnerUid).collection("products")
        val newDocRef = collection.document()
        val levels = newProduct.unitLevels.coerceIn(1, 4)
        val createPayload = mapOf(
            "userId" to targetOwnerUid,
            "name" to newProduct.name.trim().take(120),
            "sku" to newProduct.sku.trim().take(60),
            "itemCode" to newProduct.itemCode.coerceIn(0L, 999999L),
            "category" to newProduct.category.trim().ifBlank { "General" }.take(60),
            "supplierName" to newProduct.supplierName.trim().take(100),
            "barcode" to newProduct.barcode.trim().take(80),
            "unitLevels" to levels,
            "unit1Name" to newProduct.unit1Name.trim().ifBlank { "Pc" }.take(30),
            "unit2Name" to newProduct.unit2Name.trim().ifBlank { "Pkt" }.take(30),
            "unit3Name" to newProduct.unit3Name.trim().ifBlank { "Ctn" }.take(30),
            "unit4Name" to newProduct.unit4Name.trim().ifBlank { "Case" }.take(30),
            "unit1PerUnit2" to newProduct.unit1PerUnit2.coerceAtLeast(1L),
            "unit2PerUnit3" to newProduct.unit2PerUnit3.coerceAtLeast(1L),
            "unit3PerUnit4" to newProduct.unit3PerUnit4.coerceAtLeast(1L),
            "extraPiecesPerUnit2" to newProduct.extraPiecesPerUnit2.coerceAtLeast(0L),
            "extraPiecesPerUnit3" to newProduct.extraPiecesPerUnit3.coerceAtLeast(0L),
            "extraPiecesPerUnit4" to newProduct.extraPiecesPerUnit4.coerceAtLeast(0L),
            "isWeightBased" to newProduct.isWeightBased,
            "weightMinGrams" to newProduct.weightMinGrams.coerceIn(1, 1000),
            "stockTotalPieces" to newProduct.stockTotalPieces.coerceAtLeast(0L),
            "openingStockPieces" to newProduct.stockTotalPieces.coerceAtLeast(0L),
            "lowStockThresholdPieces" to newProduct.lowStockThresholdPieces.coerceAtLeast(0L),
            "lowStockAlertLevel" to newProduct.lowStockAlertLevel.coerceIn(1, levels),
            "mrp1" to newProduct.mrp1.coerceAtLeast(0.0),
            "cp1" to newProduct.cp1.coerceAtLeast(0.0),
            "sp1" to newProduct.sp1.coerceAtLeast(0.0),
            "mrp2" to newProduct.mrp2.coerceAtLeast(0.0),
            "cp2" to newProduct.cp2.coerceAtLeast(0.0),
            "sp2" to newProduct.sp2.coerceAtLeast(0.0),
            "mrp3" to newProduct.mrp3.coerceAtLeast(0.0),
            "cp3" to newProduct.cp3.coerceAtLeast(0.0),
            "sp3" to newProduct.sp3.coerceAtLeast(0.0),
            "mrp4" to newProduct.mrp4.coerceAtLeast(0.0),
            "cp4" to newProduct.cp4.coerceAtLeast(0.0),
            "sp4" to newProduct.sp4.coerceAtLeast(0.0),
            "totalSoldPieces" to 0L,
            "totalRevenue" to 0.0,
            "totalProfit" to 0.0,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        return try {
            val batch = db.batch()
            batch.set(newDocRef, createPayload)
            if (oldProductId.isNotBlank() && oldProductId != newDocRef.id) {
                batch.delete(collection.document(oldProductId))
            }
            withTimeoutOrNull(1200L) {
                batch.commit().await()
            }
            Result.success(newDocRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$targetOwnerUid/products")
            Result.failure(e)
        }
    }

    suspend fun recordSaleOrPurchase(
        isSale: Boolean,
        billNumber: String,
        billDateMs: Long,
        creditDays: Int,
        cartItems: List<CartLineItem>,
        paymentMode: String,
        paidAmount: Double,
        party: KhataParty?,
        staffName: String,
        note: String,
        linkedStaffForSale: StaffMember? = null,
        splitCashAmount: Double = 0.0,
        splitUpiAmount: Double = 0.0,
        dueDateOverrideMs: Long = 0L,
        couponAmount: Double = 0.0,
        couponNote: String = "",
        targetOwnerUid: String = requireAuthUid()
    ): Result<String> {
        val actorUid = requireAuthUid()
        val userRef = userDoc(targetOwnerUid)
        val txnRef = userRef.collection("transactions").document()
        return try {
            val grossTotal = cartItems.sumOf {
                if (isSale) it.lineTotalSale else it.lineTotalPurchase
            }.coerceAtLeast(0.0)
            val cleanCoupon = couponAmount.coerceIn(0.0, grossTotal)
            val totalAmount = (grossTotal - cleanCoupon).coerceAtLeast(0.0)
            val safePaid = paidAmount.coerceAtLeast(0.0)
            val unpaidAmount = (totalAmount - safePaid).coerceAtLeast(0.0)
            val excessAdvanceAmount = (safePaid - totalAmount).coerceAtLeast(0.0)
            val paymentStatus = when {
                unpaidAmount <= 0.5 -> "PAID"
                safePaid > 0.5 -> "PARTIAL"
                else -> "PENDING"
            }
            val totalProfit = if (isSale) (cartItems.sumOf { it.lineProfit } - cleanCoupon) else 0.0
            val dueDateMs = when {
                dueDateOverrideMs > 0L -> dueDateOverrideMs
                creditDays > 0 -> billDateMs + creditDays * 24L * 60 * 60 * 1000L
                else -> billDateMs
            }

            val groupedLines = cartItems.groupBy { it.product.id }
            val freshProducts = mutableMapOf<String, Product>()
            val stagedRealIdMap = mutableMapOf<String, String>()
            for ((prodId, linesForProd) in groupedLines) {
                val isStagedNew = !isSale && prodId.startsWith("staged_")
                if (isStagedNew) {
                    val newRef = userRef.collection("products").document()
                    stagedRealIdMap[prodId] = newRef.id
                    freshProducts[prodId] = linesForProd.first().product.copy(
                        id = newRef.id,
                        stockTotalPieces = 0L,
                        openingStockPieces = 0L
                    )
                } else {
                    val prodSnap = userRef.collection("products").document(prodId).get().await()
                    val liveProd = prodSnap.toObject(Product::class.java) ?: linesForProd.first().product
                    val requestedPieces = linesForProd.sumOf { it.totalPieces }
                    if (isSale && requestedPieces > liveProd.stockTotalPieces) {
                        return Result.failure(
                            IllegalStateException(
                                "Insufficient stock for ${liveProd.name}: requested $requestedPieces ${liveProd.unit1Name}, available ${liveProd.stockTotalPieces}."
                            )
                        )
                    }
                    freshProducts[prodId] = liveProd
                }
            }

            val lineSnapshots = cartItems.map { line ->
                val unitRate = if (isSale) line.unitPrice else line.unitCost
                val resolvedProductId = stagedRealIdMap[line.product.id] ?: line.product.id
                BillLineSnapshot(
                    productId = resolvedProductId,
                    itemCode = line.product.itemCode,
                    productName = line.product.name,
                    unitLevel = line.unitLevel.levelNumber,
                    unitName = line.unitName,
                    quantity = line.quantity,
                    piecesPerUnit = line.product.piecesInLevel(line.unitLevel),
                    rate = unitRate,
                    costRate = line.product.effectiveCpForLevel(line.unitLevel),
                    mrp = line.product.effectiveMrpForLevel(line.unitLevel),
                    lineTotal = unitRate * line.quantity
                )
            }
            val lineItemsJson = BusinessTransaction.encodeLineItems(lineSnapshots)

            val summary = cartItems.joinToString(", ") { item ->
                "${item.quantity} ${item.unitName} ${item.product.name}"
            }.take(600)

            val batch = db.batch()

            for ((prodId, linesForProd) in groupedLines) {
                val liveProd = freshProducts[prodId] ?: linesForProd.first().product
                val deltaPieces = linesForProd.sumOf { it.totalPieces }
                val stagedRealId = stagedRealIdMap[prodId]

                if (stagedRealId != null) {
                    val prodRef = userRef.collection("products").document(stagedRealId)
                    val levels = liveProd.unitLevels.coerceIn(1, 4)
                    val createPayload = mapOf(
                        "userId" to targetOwnerUid,
                        "name" to liveProd.name.trim().take(120),
                        "sku" to liveProd.sku.trim().take(60),
                        "itemCode" to liveProd.itemCode.coerceIn(0L, 999999L),
                        "category" to liveProd.category.trim().ifBlank { "General" }.take(60),
                        "supplierName" to liveProd.supplierName.trim().ifBlank { party?.name.orEmpty() }.take(100),
                        "barcode" to liveProd.barcode.trim().take(80),
                        "unitLevels" to levels,
                        "unit1Name" to liveProd.unit1Name.trim().ifBlank { "Pc" }.take(30),
                        "unit2Name" to liveProd.unit2Name.trim().ifBlank { "Pkt" }.take(30),
                        "unit3Name" to liveProd.unit3Name.trim().ifBlank { "Ctn" }.take(30),
                        "unit4Name" to liveProd.unit4Name.trim().ifBlank { "Case" }.take(30),
                        "unit1PerUnit2" to liveProd.unit1PerUnit2.coerceAtLeast(1L),
                        "unit2PerUnit3" to liveProd.unit2PerUnit3.coerceAtLeast(1L),
                        "unit3PerUnit4" to liveProd.unit3PerUnit4.coerceAtLeast(1L),
                        "extraPiecesPerUnit2" to liveProd.extraPiecesPerUnit2.coerceAtLeast(0L),
                        "extraPiecesPerUnit3" to liveProd.extraPiecesPerUnit3.coerceAtLeast(0L),
                        "extraPiecesPerUnit4" to liveProd.extraPiecesPerUnit4.coerceAtLeast(0L),
                        "isWeightBased" to liveProd.isWeightBased,
                        "weightMinGrams" to liveProd.weightMinGrams.coerceIn(1, 1000),
                        "stockTotalPieces" to deltaPieces.coerceAtLeast(0L),
                        "openingStockPieces" to 0L,
                        "lowStockThresholdPieces" to liveProd.lowStockThresholdPieces.coerceAtLeast(0L),
                        "lowStockAlertLevel" to liveProd.lowStockAlertLevel.coerceIn(1, levels),
                        "mrp1" to liveProd.mrp1.coerceAtLeast(0.0),
                        "cp1" to liveProd.cp1.coerceAtLeast(0.0),
                        "sp1" to liveProd.sp1.coerceAtLeast(0.0),
                        "mrp2" to liveProd.mrp2.coerceAtLeast(0.0),
                        "cp2" to liveProd.cp2.coerceAtLeast(0.0),
                        "sp2" to liveProd.sp2.coerceAtLeast(0.0),
                        "mrp3" to liveProd.mrp3.coerceAtLeast(0.0),
                        "cp3" to liveProd.cp3.coerceAtLeast(0.0),
                        "sp3" to liveProd.sp3.coerceAtLeast(0.0),
                        "mrp4" to liveProd.mrp4.coerceAtLeast(0.0),
                        "cp4" to liveProd.cp4.coerceAtLeast(0.0),
                        "sp4" to liveProd.sp4.coerceAtLeast(0.0),
                        "totalSoldPieces" to 0L,
                        "totalRevenue" to 0.0,
                        "totalProfit" to 0.0,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    batch.set(prodRef, createPayload)
                } else {
                    val prodRef = userRef.collection("products").document(prodId)
                    val updatedStock = if (isSale) {
                        (liveProd.stockTotalPieces - deltaPieces).coerceAtLeast(0L)
                    } else {
                        liveProd.stockTotalPieces + deltaPieces
                    }
                    val addRev = if (isSale) linesForProd.sumOf { it.lineTotalSale } else 0.0
                    val addProf = if (isSale) linesForProd.sumOf { it.lineProfit } else 0.0
                    val newSold = if (isSale) liveProd.totalSoldPieces + deltaPieces else liveProd.totalSoldPieces
                    val newRevenue = (liveProd.totalRevenue + addRev).coerceAtLeast(0.0)
                    val newProfit = liveProd.totalProfit + addProf

                    batch.update(
                        prodRef,
                        mapOf(
                            "stockTotalPieces" to updatedStock,
                            "totalSoldPieces" to newSold,
                            "totalRevenue" to newRevenue,
                            "totalProfit" to newProfit,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }

            batch.set(
                txnRef,
                mapOf(
                    "userId" to targetOwnerUid,
                    "type" to if (isSale) "SALE" else "PURCHASE",
                    "billNumber" to billNumber.trim().take(40),
                    "billDateMs" to billDateMs.coerceAtLeast(0L),
                    "creditDays" to creditDays.coerceIn(0, 365),
                    "dueDateMs" to dueDateMs.coerceAtLeast(0L),
                    "partyId" to (party?.id ?: ""),
                    "partyName" to (party?.name?.ifBlank { "Walk-in" } ?: "Walk-in").take(120),
                    "paymentMode" to paymentMode,
                    "paymentStatus" to paymentStatus,
                    "totalAmount" to totalAmount,
                    "paidAmount" to safePaid,
                    "udharAmount" to unpaidAmount,
                    "couponAmount" to cleanCoupon,
                    "couponNote" to couponNote.trim().take(120),
                    "excessAdvanceAmount" to excessAdvanceAmount,
                    "totalProfit" to totalProfit,
                    "staffName" to staffName.ifBlank { "Boss" }.take(80),
                    "note" to note.take(300),
                    "itemsSummary" to summary,
                    "lineItemsJson" to lineItemsJson.take(20000),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            if (safePaid > 0.0) {
                val cleanCash = splitCashAmount.coerceAtLeast(0.0)
                val cleanUpi = splitUpiAmount.coerceAtLeast(0.0)
                if (cleanCash > 0.5 && cleanUpi > 0.5) {
                    val cbCashRef = userRef.collection("cashbook").document()
                    batch.set(
                        cbCashRef,
                        mapOf(
                            "userId" to targetOwnerUid,
                            "type" to if (isSale) "IN" else "OUT",
                            "amount" to cleanCash,
                            "mode" to "CASH",
                            "category" to if (isSale) "SALE" else "PURCHASE",
                            "description" to "${billNumber.ifBlank { "BILL" }} Cash (${party?.name ?: "Walk-in"}): $summary".take(300),
                            "staffName" to staffName.ifBlank { "Boss" }.take(80),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    val cbUpiRef = userRef.collection("cashbook").document()
                    batch.set(
                        cbUpiRef,
                        mapOf(
                            "userId" to targetOwnerUid,
                            "type" to if (isSale) "IN" else "OUT",
                            "amount" to cleanUpi,
                            "mode" to "MONEY_TRANSFER",
                            "category" to if (isSale) "SALE" else "PURCHASE",
                            "description" to "${billNumber.ifBlank { "BILL" }} UPI (${party?.name ?: "Walk-in"}): $summary".take(300),
                            "staffName" to staffName.ifBlank { "Boss" }.take(80),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    val cbRef = userRef.collection("cashbook").document()
                    val cbMode = when {
                        cleanUpi > 0.5 && cleanCash <= 0.5 -> "MONEY_TRANSFER"
                        paymentMode == "CHEQUE" -> "CHEQUE"
                        paymentMode == "MONEY_TRANSFER" || paymentMode == "UPI" -> "MONEY_TRANSFER"
                        else -> "CASH"
                    }
                    batch.set(
                        cbRef,
                        mapOf(
                            "userId" to targetOwnerUid,
                            "type" to if (isSale) "IN" else "OUT",
                            "amount" to safePaid,
                            "mode" to cbMode,
                            "category" to if (isSale) "SALE" else "PURCHASE",
                            "description" to "${billNumber.ifBlank { "BILL" }} (${party?.name ?: "Walk-in"}): $summary".take(300),
                            "staffName" to staffName.ifBlank { "Boss" }.take(80),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }

            val netDelta = if (isSale) (totalAmount - safePaid) else (safePaid - totalAmount)
            if (kotlin.math.abs(netDelta) > 0.01 && party != null && party.id.isNotBlank()) {
                val partyRef = userRef.collection("parties").document(party.id)
                val khataRef = userRef.collection("khataEntries").document()
                val newBalance = party.balance + netDelta
                val entryType = when {
                    isSale && netDelta > 0 -> "UDHAR_GIVEN"
                    isSale && netDelta < 0 -> "PAYMENT_RECEIVED"
                    !isSale && netDelta < 0 -> "CREDIT_TAKEN"
                    else -> "PAYMENT_PAID"
                }
                batch.update(
                    partyRef,
                    mapOf(
                        "balance" to newBalance,
                        "lastNote" to "${billNumber.ifBlank { "BILL" }}: $summary".take(200),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.set(
                    khataRef,
                    mapOf(
                        "userId" to targetOwnerUid,
                        "partyId" to party.id,
                        "partyName" to party.name.take(120),
                        "entryType" to entryType,
                        "amount" to kotlin.math.abs(netDelta),
                        "note" to "${billNumber.ifBlank { "BILL" }} ($creditDays d): $summary".take(250),
                        "entryDateMs" to billDateMs.coerceAtLeast(0L),
                        "staffName" to staffName.ifBlank { "Boss" }.take(80),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            // Auto-record Staff GOODS salary deduction when a Sale is billed to a staff-linked Customer account
            if (isSale && linkedStaffForSale != null && unpaidAmount > 0.5) {
                val staffKey = linkedStaffForSale.id.ifBlank { linkedStaffForSale.authUid }
                if (staffKey.isNotBlank()) {
                    val staffExpRef = userRef.collection("staffExpenses").document()
                    batch.set(
                        staffExpRef,
                        mapOf(
                            "userId" to targetOwnerUid,
                            "staffId" to staffKey.take(128),
                            "staffName" to linkedStaffForSale.name.trim().ifBlank { "Staff" }.take(100),
                            "entryType" to "GOODS",
                            "amount" to unpaidAmount,
                            "note" to "${billNumber.ifBlank { "SALE" }}: $summary".take(250),
                            "entryDateMs" to billDateMs.coerceAtLeast(0L),
                            "settled" to false,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }

            val profileSnap = userRef.get().await()
            if (profileSnap.exists()) {
                val counterField = if (isSale) "billCounterSale" else "billCounterPurchase"
                val curCounter = profileSnap.getLong(counterField) ?: 1L
                val parsedSeq = billNumber.filter(Char::isDigit).toLongOrNull() ?: curCounter
                val nextCounter = maxOf(curCounter + 1L, parsedSeq + 1L)
                batch.update(
                    userRef,
                    mapOf(
                        counterField to nextCounter,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            batch.commit().await()
            Result.success(txnRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, txnRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateTransactionBill(
        oldTxn: BusinessTransaction,
        billNumber: String,
        billDateMs: Long,
        creditDays: Int,
        newCartItems: List<CartLineItem>,
        paymentMode: String,
        paidAmount: Double,
        newParty: KhataParty?,
        staffName: String,
        note: String,
        couponAmount: Double = oldTxn.couponAmount,
        couponNote: String = oldTxn.couponNote,
        targetOwnerUid: String = requireAuthUid()
    ): Result<Unit> {
        requireAuthUid()
        require(oldTxn.id.isNotBlank()) { "Transaction ID required" }
        val userRef = userDoc(targetOwnerUid)
        val txnRef = userRef.collection("transactions").document(oldTxn.id)
        val isSale = oldTxn.type == "SALE"

        return try {
            val oldLines = oldTxn.parseLineItems()
            val oldByProduct = oldLines.groupBy { it.productId }
            val newByProduct = newCartItems.groupBy { it.product.id }
            val allProdIds = (oldByProduct.keys + newByProduct.keys).filter { it.isNotBlank() }.distinct()

            val grossTotal = newCartItems.sumOf {
                if (isSale) it.lineTotalSale else it.lineTotalPurchase
            }.coerceAtLeast(0.0)
            val cleanCoupon = couponAmount.coerceIn(0.0, grossTotal)
            val newTotalAmount = (grossTotal - cleanCoupon).coerceAtLeast(0.0)
            val newSafePaid = paidAmount.coerceAtLeast(0.0)
            val newUnpaidAmount = (newTotalAmount - newSafePaid).coerceAtLeast(0.0)
            val newExcessAdvance = (newSafePaid - newTotalAmount).coerceAtLeast(0.0)
            val newPaymentStatus = when {
                newUnpaidAmount <= 0.5 -> "PAID"
                newSafePaid > 0.5 -> "PARTIAL"
                else -> "PENDING"
            }
            val newTotalProfit = if (isSale) (newCartItems.sumOf { it.lineProfit } - cleanCoupon) else 0.0
            val dueDateMs = if (creditDays > 0) billDateMs + creditDays * 24L * 60 * 60 * 1000L else billDateMs

            val newSnapshots = newCartItems.map { line ->
                val unitRate = if (isSale) line.unitPrice else line.unitCost
                BillLineSnapshot(
                    productId = line.product.id,
                    itemCode = line.product.itemCode,
                    productName = line.product.name,
                    unitLevel = line.unitLevel.levelNumber,
                    unitName = line.unitName,
                    quantity = line.quantity,
                    piecesPerUnit = line.product.piecesInLevel(line.unitLevel),
                    rate = unitRate,
                    costRate = line.product.effectiveCpForLevel(line.unitLevel),
                    mrp = line.product.effectiveMrpForLevel(line.unitLevel),
                    lineTotal = unitRate * line.quantity
                )
            }
            val newLineJson = BusinessTransaction.encodeLineItems(newSnapshots)
            val newSummary = newCartItems.joinToString(", ") { "${it.quantity} ${it.unitName} ${it.product.name}" }.take(600)

            val batch = db.batch()

            for (prodId in allProdIds) {
                val prodRef = userRef.collection("products").document(prodId)
                val snap = prodRef.get().await()
                if (!snap.exists()) continue
                val liveProd = snap.toObject(Product::class.java) ?: continue

                val oldList = oldByProduct[prodId].orEmpty()
                val newList = newByProduct[prodId].orEmpty()
                val oldPieces = oldList.sumOf { it.quantity * it.piecesPerUnit.coerceAtLeast(1L) }
                val newPieces = newList.sumOf { it.totalPieces }

                val oldRev = if (isSale) oldList.sumOf { it.lineTotal } else 0.0
                val oldProf = if (isSale) oldList.sumOf { (it.rate - it.costRate) * it.quantity } else 0.0
                val newRev = if (isSale) newList.sumOf { it.lineTotalSale } else 0.0
                val newProf = if (isSale) newList.sumOf { it.lineProfit } else 0.0

                val updatedStock = if (isSale) {
                    liveProd.stockTotalPieces + oldPieces - newPieces
                } else {
                    (liveProd.stockTotalPieces - oldPieces + newPieces).coerceAtLeast(0L)
                }
                if (isSale && updatedStock < 0L) {
                    return Result.failure(
                        IllegalStateException("Insufficient stock for ${liveProd.name}: short by ${kotlin.math.abs(updatedStock)} ${liveProd.unit1Name}.")
                    )
                }

                batch.update(
                    prodRef,
                    mapOf(
                        "stockTotalPieces" to updatedStock.coerceAtLeast(0L),
                        "totalSoldPieces" to if (isSale) (liveProd.totalSoldPieces - oldPieces + newPieces).coerceAtLeast(0L) else liveProd.totalSoldPieces,
                        "totalRevenue" to (liveProd.totalRevenue - oldRev + newRev).coerceAtLeast(0.0),
                        "totalProfit" to (liveProd.totalProfit - oldProf + newProf),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            // Reconcile Party Khata Balances
            val oldNetDelta = if (isSale) (oldTxn.totalAmount - oldTxn.paidAmount) else (oldTxn.paidAmount - oldTxn.totalAmount)
            val newNetDelta = if (isSale) (newTotalAmount - newSafePaid) else (newSafePaid - newTotalAmount)
            val oldPartyId = oldTxn.partyId
            val newPartyId = newParty?.id ?: ""

            if (oldPartyId == newPartyId) {
                val balanceDiff = newNetDelta - oldNetDelta
                if (oldPartyId.isNotBlank() && kotlin.math.abs(balanceDiff) > 0.01) {
                    val partySnap = userRef.collection("parties").document(oldPartyId).get().await()
                    val currentBal = partySnap.getDouble("balance") ?: 0.0
                    batch.update(
                        userRef.collection("parties").document(oldPartyId),
                        mapOf(
                            "balance" to (currentBal + balanceDiff),
                            "lastNote" to "Edited ${billNumber.ifBlank { oldTxn.billNumber }}".take(200),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            } else {
                if (oldPartyId.isNotBlank() && kotlin.math.abs(oldNetDelta) > 0.01) {
                    val oldPartySnap = userRef.collection("parties").document(oldPartyId).get().await()
                    val oldBal = oldPartySnap.getDouble("balance") ?: 0.0
                    batch.update(
                        userRef.collection("parties").document(oldPartyId),
                        mapOf(
                            "balance" to (oldBal - oldNetDelta),
                            "lastNote" to "Reassigned ${billNumber.ifBlank { oldTxn.billNumber }}".take(200),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                if (newPartyId.isNotBlank() && kotlin.math.abs(newNetDelta) > 0.01) {
                    val newPartySnap = userRef.collection("parties").document(newPartyId).get().await()
                    val newBal = newPartySnap.getDouble("balance") ?: 0.0
                    batch.update(
                        userRef.collection("parties").document(newPartyId),
                        mapOf(
                            "balance" to (newBal + newNetDelta),
                            "lastNote" to "Updated ${billNumber.ifBlank { oldTxn.billNumber }}".take(200),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }

            // Cashbook delta adjustment if paid amount changed
            val paidDiff = newSafePaid - oldTxn.paidAmount
            if (kotlin.math.abs(paidDiff) > 0.01) {
                val cbRef = userRef.collection("cashbook").document()
                val isCashIn = (isSale && paidDiff > 0) || (!isSale && paidDiff < 0)
                val cbMode = when (paymentMode) {
                    "CHEQUE" -> "CHEQUE"
                    "MONEY_TRANSFER", "UPI" -> "MONEY_TRANSFER"
                    else -> "CASH"
                }
                batch.set(
                    cbRef,
                    mapOf(
                        "userId" to targetOwnerUid,
                        "type" to if (isCashIn) "IN" else "OUT",
                        "amount" to kotlin.math.abs(paidDiff),
                        "mode" to cbMode,
                        "category" to "BILL_EDIT",
                        "description" to "Bill Edit Adj • ${billNumber.ifBlank { oldTxn.billNumber }}".take(300),
                        "staffName" to staffName.ifBlank { "Boss" }.take(80),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            batch.update(
                txnRef,
                mapOf(
                    "billNumber" to billNumber.trim().take(40),
                    "billDateMs" to billDateMs.coerceAtLeast(0L),
                    "creditDays" to creditDays.coerceIn(0, 365),
                    "dueDateMs" to dueDateMs.coerceAtLeast(0L),
                    "partyId" to newPartyId,
                    "partyName" to (newParty?.name?.ifBlank { "Walk-in" } ?: "Walk-in").take(120),
                    "paymentMode" to paymentMode,
                    "paymentStatus" to newPaymentStatus,
                    "totalAmount" to newTotalAmount,
                    "paidAmount" to newSafePaid,
                    "udharAmount" to newUnpaidAmount,
                    "couponAmount" to cleanCoupon,
                    "couponNote" to couponNote.trim().take(120),
                    "excessAdvanceAmount" to newExcessAdvance,
                    "totalProfit" to newTotalProfit,
                    "note" to note.take(300),
                    "itemsSummary" to newSummary,
                    "lineItemsJson" to newLineJson.take(20000),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, txnRef.path)
            Result.failure(e)
        }
    }

    suspend fun settleTransactionBill(
        txn: BusinessTransaction,
        party: KhataParty?,
        payAmount: Double,
        mode: String,
        staffName: String,
        note: String,
        targetOwnerUid: String = requireAuthUid()
    ): Result<Unit> {
        requireAuthUid()
        require(txn.id.isNotBlank()) { "Transaction ID required" }
        require(payAmount > 0.0) { "Payment amount must be greater than zero" }
        val userRef = userDoc(targetOwnerUid)
        val txnRef = userRef.collection("transactions").document(txn.id)

        return try {
            val isSale = txn.type == "SALE"
            val newPaid = txn.paidAmount + payAmount
            val newUdhar = (txn.totalAmount - newPaid).coerceAtLeast(0.0)
            val newStatus = if (newUdhar <= 0.5) "PAID" else "PARTIAL"

            val batch = db.batch()
            batch.update(
                txnRef,
                mapOf(
                    "paidAmount" to newPaid,
                    "udharAmount" to newUdhar,
                    "paymentStatus" to newStatus,
                    "paymentMode" to mode,
                    "note" to note.ifBlank { txn.note }.take(300),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            val cbRef = userRef.collection("cashbook").document()
            val cbMode = when (mode) {
                "CHEQUE" -> "CHEQUE"
                "MONEY_TRANSFER", "UPI" -> "MONEY_TRANSFER"
                else -> "CASH"
            }
            batch.set(
                cbRef,
                mapOf(
                    "userId" to targetOwnerUid,
                    "type" to if (isSale) "IN" else "OUT",
                    "amount" to payAmount,
                    "mode" to cbMode,
                    "category" to if (isSale) "BILL_RECOVERY" else "SUPPLIER_PAY",
                    "description" to "${txn.billNumber.ifBlank { "Bill" }} • ${txn.partyName}: ${note.ifBlank { "Settled" }}".take(300),
                    "staffName" to staffName.ifBlank { "Boss" }.take(80),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            if (party != null && party.id.isNotBlank()) {
                val partyRef = userRef.collection("parties").document(party.id)
                val khataRef = userRef.collection("khataEntries").document()
                val newBalance = if (isSale) party.balance - payAmount else party.balance + payAmount
                val entryType = if (isSale) "PAYMENT_RECEIVED" else "PAYMENT_PAID"
                batch.update(
                    partyRef,
                    mapOf(
                        "balance" to newBalance,
                        "lastNote" to "Paid ${txn.billNumber}: ₹${payAmount.toInt()}".take(200),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.set(
                    khataRef,
                    mapOf(
                        "userId" to targetOwnerUid,
                        "partyId" to party.id,
                        "partyName" to party.name.take(120),
                        "entryType" to entryType,
                        "amount" to payAmount,
                        "note" to "${txn.billNumber.ifBlank { "Bill" }} ($mode): ${note.ifBlank { "Bill Paid" }}".take(250),
                        "entryDateMs" to System.currentTimeMillis(),
                        "staffName" to staffName.ifBlank { "Boss" }.take(80),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, txnRef.path)
            Result.failure(e)
        }
    }

    suspend fun addCashbookEntry(
        type: String,
        amount: Double,
        mode: String,
        category: String,
        description: String,
        staffName: String,
        targetOwnerUid: String = requireAuthUid()
    ): Result<String> {
        requireAuthUid()
        val docRef = userDoc(targetOwnerUid).collection("cashbook").document()
        return try {
            require(amount > 0.0) { "Amount must be greater than zero" }
            docRef.set(
                mapOf(
                    "userId" to targetOwnerUid,
                    "type" to type,
                    "amount" to amount,
                    "mode" to mode,
                    "category" to category.ifBlank { "OTHER" }.take(50),
                    "description" to description.take(300),
                    "staffName" to staffName.ifBlank { "Boss" }.take(80),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteCashbookEntry(
        entryId: String,
        targetOwnerUid: String = requireAuthUid()
    ): Result<Unit> {
        requireAuthUid()
        val docRef = userDoc(targetOwnerUid).collection("cashbook").document(entryId)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveParty(
        party: KhataParty,
        targetOwnerUid: String = requireAuthUid()
    ): Result<String> {
        requireAuthUid()
        val collection = userDoc(targetOwnerUid).collection("parties")
        val isUpdate = party.id.isNotBlank()
        val docRef = if (isUpdate) collection.document(party.id) else collection.document()
        val commonFields = mapOf(
            "name" to party.name.trim().take(120),
            "phone" to party.phone.trim().take(20),
            "partyType" to party.partyType,
            "routeDay" to party.routeDay,
            "balance" to party.balance,
            "address" to party.address.trim().take(250),
            "gstNumber" to party.gstNumber.trim().uppercase().take(25),
            "lastNote" to party.lastNote.trim().take(200),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        return try {
            if (isUpdate) {
                docRef.update(commonFields).await()
            } else {
                docRef.set(
                    commonFields + mapOf(
                        "userId" to targetOwnerUid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (isUpdate) OperationType.UPDATE else OperationType.CREATE,
                docRef.path
            )
            Result.failure(e)
        }
    }

    suspend fun recordKhataEntry(
        party: KhataParty,
        entryType: String,
        amount: Double,
        note: String,
        staffName: String,
        alsoLogCashbook: Boolean,
        paymentMode: String = "CASH",
        entryDateMs: Long = System.currentTimeMillis(),
        targetOwnerUid: String = requireAuthUid()
    ): Result<Unit> {
        requireAuthUid()
        require(party.id.isNotBlank()) { "Party ID must not be blank" }
        require(amount > 0.0) { "Amount must be greater than zero" }
        val userRef = userDoc(targetOwnerUid)
        val partyRef = userRef.collection("parties").document(party.id)
        val entryRef = userRef.collection("khataEntries").document()
        return try {
            val delta = when (entryType) {
                "UDHAR_GIVEN", "PAYMENT_PAID" -> amount
                "PAYMENT_RECEIVED", "CREDIT_TAKEN" -> -amount
                else -> 0.0
            }
            val newBalance = party.balance + delta
            val batch = db.batch()

            // FIFO settlement for lump-sum payments: settle oldest pending bills first,
            // leave excess as advance on party balance, and tag [FIFO:bill=amt] so passbook never double-counts.
            val allocTags = mutableListOf<String>()
            if (entryType == "PAYMENT_RECEIVED" || entryType == "PAYMENT_PAID") {
                val expectedTxnType = if (entryType == "PAYMENT_RECEIVED") "SALE" else "PURCHASE"
                val txnSnaps = userRef.collection("transactions")
                    .whereEqualTo("partyId", party.id)
                    .get()
                    .await()
                val pendingTxns = txnSnaps.documents.mapNotNull { doc ->
                    doc.toObject(BusinessTransaction::class.java)?.copy(id = doc.id)
                }.filter { it.type == expectedTxnType && it.udharAmount > 0.5 }
                    .sortedBy { it.effectiveBillDateMs() }

                var remaining = amount
                for (txn in pendingTxns) {
                    if (remaining <= 0.01) break
                    val alloc = minOf(remaining, txn.udharAmount)
                    val newPaid = txn.paidAmount + alloc
                    val newUdhar = (txn.totalAmount - newPaid).coerceAtLeast(0.0)
                    val newStatus = if (newUdhar <= 0.5) "PAID" else "PARTIAL"
                    val txnDocRef = userRef.collection("transactions").document(txn.id)
                    batch.update(
                        txnDocRef,
                        mapOf(
                            "paidAmount" to newPaid,
                            "udharAmount" to newUdhar,
                            "paymentStatus" to newStatus,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    val billKey = txn.billNumber.ifBlank { txn.id.take(6) }
                    val amtStr = if (kotlin.math.abs(alloc % 1.0) < 0.01) {
                        alloc.toLong().toString()
                    } else {
                        String.format(java.util.Locale.US, "%.2f", alloc)
                    }
                    allocTags += "$billKey=$amtStr"
                    remaining -= alloc
                }
            }

            val cleanBaseNote = note.trim()
            val storedNote = if (allocTags.isNotEmpty()) {
                val fifoSuffix = " [FIFO:${allocTags.joinToString(",")}]"
                if (fifoSuffix.length <= 245) {
                    val allowedPrefix = (245 - fifoSuffix.length).coerceAtLeast(0)
                    (cleanBaseNote.take(allowedPrefix) + fifoSuffix).take(250)
                } else {
                    cleanBaseNote.take(250)
                }
            } else {
                cleanBaseNote.take(250)
            }

            val lastNoteSummary = when {
                allocTags.isNotEmpty() -> {
                    val clean = cleanBaseNote.ifBlank { entryType }
                    "$clean • Settled ${allocTags.size} bill(s)".take(200)
                }
                else -> cleanBaseNote.ifBlank { entryType }.take(200)
            }

            batch.update(
                partyRef,
                mapOf(
                    "balance" to newBalance,
                    "lastNote" to lastNoteSummary,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                entryRef,
                mapOf(
                    "userId" to targetOwnerUid,
                    "partyId" to party.id,
                    "partyName" to party.name.take(120),
                    "entryType" to entryType,
                    "amount" to amount,
                    "note" to storedNote,
                    "entryDateMs" to entryDateMs.coerceAtLeast(0L),
                    "staffName" to staffName.ifBlank { "Boss" }.take(80),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (alsoLogCashbook && (entryType == "PAYMENT_RECEIVED" || entryType == "PAYMENT_PAID")) {
                val cbRef = userRef.collection("cashbook").document()
                val cbMode = when (paymentMode) {
                    "CHEQUE" -> "CHEQUE"
                    "MONEY_TRANSFER", "UPI" -> "MONEY_TRANSFER"
                    else -> "CASH"
                }
                batch.set(
                    cbRef,
                    mapOf(
                        "userId" to targetOwnerUid,
                        "type" to if (entryType == "PAYMENT_RECEIVED") "IN" else "OUT",
                        "amount" to amount,
                        "mode" to cbMode,
                        "category" to "UDHAR_RECOVERY",
                        "description" to "${party.name}: ${cleanBaseNote.ifBlank { entryType }}".take(300),
                        "staffName" to staffName.ifBlank { "Boss" }.take(80),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, entryRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveStaffMember(
        staff: StaffMember,
        targetOwnerUid: String = requireAuthUid()
    ): Result<String> {
        requireAuthUid()
        val isMemberLink = staff.authUid.isNotBlank() && staff.id != "boss_default" && staff.authUid != targetOwnerUid
        val collection = if (isMemberLink) {
            userDoc(targetOwnerUid).collection("memberLinks")
        } else {
            userDoc(targetOwnerUid).collection("staff")
        }
        val docId = if (isMemberLink) staff.authUid else staff.id
        val isUpdate = docId.isNotBlank()
        val docRef = if (isUpdate) collection.document(docId) else collection.document()
        val updateFields = mapOf(
            "authUid" to staff.authUid.take(128),
            "name" to staff.name.trim().take(100),
            "email" to staff.email.trim().lowercase().take(120),
            "phone" to staff.phone.trim().take(20),
            "role" to staff.role.ifBlank { "STAFF" }.take(30),
            "pin" to staff.pin.trim().ifBlank { "1234" }.take(8),
            "passwordHash" to staff.passwordHash.take(128),
            "verificationStatus" to staff.verificationStatus.ifBlank { "PENDING" },
            "allowedScreens" to staff.allowedScreens.take(10),
            "isActive" to staff.isActive,
            "monthlySalary" to staff.monthlySalary.coerceAtLeast(0.0),
            "salaryStartDateMs" to staff.salaryStartDateMs.coerceAtLeast(0L),
            "absentDays" to staff.absentDays.coerceIn(0, 3650),
            "linkedPartyId" to staff.linkedPartyId.trim().take(128),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        return try {
            if (isUpdate) {
                docRef.update(updateFields).await()
            } else {
                docRef.set(
                    updateFields + mapOf(
                        "userId" to targetOwnerUid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (isUpdate) OperationType.UPDATE else OperationType.CREATE,
                docRef.path
            )
            Result.failure(e)
        }
    }

    suspend fun addStaffExpense(
        staff: StaffMember,
        entryType: String,
        amount: Double,
        note: String,
        entryDateMs: Long = System.currentTimeMillis(),
        alsoLogCashbook: Boolean = false,
        actorName: String = "Boss",
        targetOwnerUid: String = requireAuthUid()
    ): Result<String> {
        requireAuthUid()
        val staffKey = staff.id.ifBlank { staff.authUid }
        require(staffKey.isNotBlank()) { "Staff ID must not be blank" }
        require(amount >= 0.0) { "Amount cannot be negative" }
        val userRef = userDoc(targetOwnerUid)
        val expRef = userRef.collection("staffExpenses").document()
        return try {
            val batch = db.batch()
            batch.set(
                expRef,
                mapOf(
                    "userId" to targetOwnerUid,
                    "staffId" to staffKey.take(128),
                    "staffName" to staff.name.trim().ifBlank { "Staff" }.take(100),
                    "entryType" to entryType,
                    "amount" to amount,
                    "note" to note.trim().take(250),
                    "entryDateMs" to entryDateMs.coerceAtLeast(0L),
                    "settled" to (entryType == "SETTLEMENT"),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (alsoLogCashbook && amount > 0.0 && entryType != "GOODS") {
                val cbRef = userRef.collection("cashbook").document()
                val label = when (entryType) {
                    "RECHARGE" -> "Staff Mobile Recharge"
                    "ADVANCE" -> "Staff Cash Advance"
                    else -> "Staff Expense"
                }
                batch.set(
                    cbRef,
                    mapOf(
                        "userId" to targetOwnerUid,
                        "type" to "OUT",
                        "amount" to amount,
                        "mode" to "CASH",
                        "category" to "STAFF_SALARY",
                        "description" to "${staff.name}: $label${if (note.isNotBlank()) " ($note)" else ""}".take(300),
                        "staffName" to actorName.ifBlank { "Boss" }.take(80),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(expRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, expRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteStaffExpense(
        expenseId: String,
        targetOwnerUid: String = requireAuthUid()
    ): Result<Unit> {
        requireAuthUid()
        val docRef = userDoc(targetOwnerUid).collection("staffExpenses").document(expenseId)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun settleStaffSalaryCycle(
        staff: StaffMember,
        activeEntries: List<StaffExpenseEntry>,
        payableDays: Int,
        netPayout: Double,
        note: String,
        alsoLogCashbook: Boolean,
        settledAtMs: Long = System.currentTimeMillis(),
        actorName: String = "Boss",
        targetOwnerUid: String = requireAuthUid()
    ): Result<Unit> {
        requireAuthUid()
        val staffKey = staff.id.ifBlank { staff.authUid }
        val isMemberLink = staff.authUid.isNotBlank() && staff.id != "boss_default" && staff.authUid != targetOwnerUid
        val userRef = userDoc(targetOwnerUid)
        val staffRef = if (isMemberLink) {
            userRef.collection("memberLinks").document(staff.authUid)
        } else {
            userRef.collection("staff").document(staff.id)
        }
        return try {
            val batch = db.batch()
            activeEntries.forEach { entry ->
                if (entry.id.isNotBlank()) {
                    batch.update(
                        userRef.collection("staffExpenses").document(entry.id),
                        mapOf(
                            "settled" to true,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
            val settleRef = userRef.collection("staffExpenses").document()
            val summaryNote = buildString {
                append("Settled $payableDays days")
                if (note.isNotBlank()) append(" • ${note.trim()}")
            }.take(250)
            batch.set(
                settleRef,
                mapOf(
                    "userId" to targetOwnerUid,
                    "staffId" to staffKey.take(128),
                    "staffName" to staff.name.trim().ifBlank { "Staff" }.take(100),
                    "entryType" to "SETTLEMENT",
                    "amount" to netPayout.coerceAtLeast(0.0),
                    "note" to summaryNote,
                    "entryDateMs" to settledAtMs,
                    "settled" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                staffRef,
                mapOf(
                    "salaryStartDateMs" to settledAtMs,
                    "absentDays" to 0,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (alsoLogCashbook && netPayout > 0.0) {
                val cbRef = userRef.collection("cashbook").document()
                batch.set(
                    cbRef,
                    mapOf(
                        "userId" to targetOwnerUid,
                        "type" to "OUT",
                        "amount" to netPayout,
                        "mode" to "CASH",
                        "category" to "STAFF_SALARY",
                        "description" to "${staff.name}: Salary Settlement ($payableDays days)".take(300),
                        "staffName" to actorName.ifBlank { "Boss" }.take(80),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, staffRef.path)
            Result.failure(e)
        }
    }

    suspend fun addCustomItemCodeRange(
        categoryName: String,
        startCode: Long,
        currentRanges: List<String>,
        targetOwnerUid: String = requireAuthUid()
    ): Result<List<String>> {
        requireAuthUid()
        val cleanCat = categoryName.trim().take(50)
        require(cleanCat.isNotBlank()) { "Category name cannot be blank" }
        val cleanStart = startCode.coerceIn(1L, 999000L)
        val cleanEnd = (cleanStart + 98L).coerceAtMost(999999L)
        val existingBase = currentRanges.ifEmpty { BusinessProfile.DEFAULT_ITEM_CODE_RANGES }
        val filtered = existingBase.filterNot { entry ->
            entry.substringAfter(":", "").trim().equals(cleanCat, ignoreCase = true)
        }
        val updated = (filtered + "$cleanStart-$cleanEnd:$cleanCat").take(25)
        val docRef = userDoc(targetOwnerUid)
        return try {
            docRef.update(
                mapOf(
                    "itemCodeRanges" to updated,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(updated)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteStaffMember(
        staff: StaffMember,
        targetOwnerUid: String = requireAuthUid()
    ): Result<Unit> {
        requireAuthUid()
        val isMemberLink = staff.authUid.isNotBlank() && staff.id != "boss_default" && staff.authUid != targetOwnerUid
        val docRef = if (isMemberLink) {
            userDoc(targetOwnerUid).collection("memberLinks").document(staff.authUid)
        } else {
            userDoc(targetOwnerUid).collection("staff").document(staff.id)
        }
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun ensureLinkedCustomerForStaff(
        staff: StaffMember,
        targetOwnerUid: String = requireAuthUid()
    ): Result<String> {
        requireAuthUid()
        if (staff.linkedPartyId.isNotBlank()) return Result.success(staff.linkedPartyId)
        val staffKey = staff.id.ifBlank { staff.authUid }
        if (staffKey.isBlank() || staff.role == "BOSS" || staff.id == "boss_default") {
            return Result.success("")
        }
        val userRef = userDoc(targetOwnerUid)
        val isMemberLink = staff.authUid.isNotBlank() && staff.id != "boss_default" && staff.authUid != targetOwnerUid
        val staffRef = if (isMemberLink) {
            userRef.collection("memberLinks").document(staff.authUid)
        } else {
            userRef.collection("staff").document(staff.id)
        }
        val partyRef = userRef.collection("parties").document()
        return try {
            val batch = db.batch()
            batch.set(
                partyRef,
                mapOf(
                    "userId" to targetOwnerUid,
                    "name" to "Staff: ${staff.name.trim().ifBlank { "Member" }}".take(120),
                    "phone" to staff.phone.trim().take(20),
                    "partyType" to "CUSTOMER",
                    "routeDay" to "",
                    "balance" to 0.0,
                    "address" to "Staff Account (${staff.role})",
                    "lastNote" to "Auto-linked Staff Salary Account",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                staffRef,
                mapOf(
                    "linkedPartyId" to partyRef.id,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(partyRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, partyRef.path)
            Result.failure(e)
        }
    }

    suspend fun upsertStaffAttendance(
        staffId: String,
        dateKey: String,
        dateMs: Long,
        status: String,
        note: String = "",
        targetOwnerUid: String = requireAuthUid()
    ): Result<Unit> {
        requireAuthUid()
        val cleanStaff = staffId.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "")
        val cleanDateDigits = dateKey.replace("-", "").take(8)
        require(cleanStaff.isNotBlank() && dateKey.length == 10 && cleanDateDigits.length == 8) {
            "Invalid staff attendance parameters"
        }
        val docId = "${cleanStaff}_${cleanDateDigits}".take(128)
        val docRef = userDoc(targetOwnerUid).collection("staffAttendance").document(docId)
        return try {
            if (status == StaffAttendanceStatus.PRESENT && note.isBlank()) {
                val snap = docRef.get().await()
                if (snap.exists()) {
                    docRef.delete().await()
                }
                return Result.success(Unit)
            }
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "dateMs" to dateMs.coerceAtLeast(0L),
                        "status" to status,
                        "note" to note.trim().take(200),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to targetOwnerUid,
                        "staffId" to staffId.trim().take(128),
                        "dateKey" to dateKey,
                        "dateMs" to dateMs.coerceAtLeast(0L),
                        "status" to status,
                        "note" to note.trim().take(200),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveShopDocument(
        doc: ShopDocument,
        targetOwnerUid: String = requireAuthUid()
    ): Result<String> {
        requireAuthUid()
        val coll = userDoc(targetOwnerUid).collection("shopDocuments")
        val isUpdate = doc.id.isNotBlank()
        val docRef = if (isUpdate) coll.document(doc.id) else coll.document()
        return try {
            if (isUpdate) {
                docRef.update(
                    mapOf(
                        "title" to doc.title.trim().ifBlank { "Shop Document" }.take(140),
                        "category" to doc.category,
                        "expiryDateMs" to doc.expiryDateMs.coerceAtLeast(0L),
                        "notes" to doc.notes.trim().take(400),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                require(doc.fileBase64.isNotBlank() && doc.fileBase64.length <= 950_000) {
                    "Document exceeds cloud vault size limit (~650KB). Please choose a smaller file."
                }
                docRef.set(
                    mapOf(
                        "userId" to targetOwnerUid,
                        "title" to doc.title.trim().ifBlank { "Shop Document" }.take(140),
                        "category" to doc.category,
                        "fileName" to doc.fileName.trim().ifBlank { "document" }.take(160),
                        "mimeType" to doc.mimeType,
                        "fileSizeBytes" to doc.fileSizeBytes.coerceIn(1L, 750_000L),
                        "fileBase64" to doc.fileBase64,
                        "expiryDateMs" to doc.expiryDateMs.coerceAtLeast(0L),
                        "notes" to doc.notes.trim().take(400),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (isUpdate) OperationType.UPDATE else OperationType.CREATE,
                docRef.path
            )
            Result.failure(e)
        }
    }

    suspend fun deleteShopDocument(
        docId: String,
        targetOwnerUid: String = requireAuthUid()
    ): Result<Unit> {
        requireAuthUid()
        val docRef = userDoc(targetOwnerUid).collection("shopDocuments").document(docId)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveUnitTemplate(
        template: UnitTemplate,
        targetOwnerUid: String = requireAuthUid()
    ): Result<String> {
        requireAuthUid()
        val coll = userDoc(targetOwnerUid).collection("unitTemplates")
        val isUpdate = template.id.isNotBlank()
        val docRef = if (isUpdate) coll.document(template.id) else coll.document()
        val levels = template.unitLevels.coerceIn(1, 4)
        val fieldsMap = mapOf(
            "name" to template.name.trim().ifBlank { "Custom Unit Preset" }.take(80),
            "unitLevels" to levels,
            "unit1Name" to template.unit1Name.trim().ifBlank { "Pc" }.take(30),
            "unit2Name" to template.unit2Name.trim().ifBlank { "Pkt" }.take(30),
            "unit3Name" to template.unit3Name.trim().ifBlank { "Ctn" }.take(30),
            "unit4Name" to template.unit4Name.trim().ifBlank { "Master" }.take(30),
            "unit1PerUnit2" to template.unit1PerUnit2.coerceAtLeast(1L),
            "unit2PerUnit3" to template.unit2PerUnit3.coerceAtLeast(1L),
            "unit3PerUnit4" to template.unit3PerUnit4.coerceAtLeast(1L),
            "defaultAlertLevel" to template.defaultAlertLevel.coerceIn(1, levels),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        return try {
            if (isUpdate) {
                docRef.update(fieldsMap).await()
            } else {
                docRef.set(
                    fieldsMap + mapOf(
                        "userId" to targetOwnerUid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (isUpdate) OperationType.UPDATE else OperationType.CREATE,
                docRef.path
            )
            Result.failure(e)
        }
    }

    suspend fun deleteUnitTemplate(
        templateId: String,
        targetOwnerUid: String = requireAuthUid()
    ): Result<Unit> {
        requireAuthUid()
        val docRef = userDoc(targetOwnerUid).collection("unitTemplates").document(templateId)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun savePaymentCollection(
        entry: PaymentCollection,
        targetOwnerUid: String = requireAuthUid()
    ): Result<String> {
        requireAuthUid()
        val coll = userDoc(targetOwnerUid).collection("paymentCollections")
        val isUpdate = entry.id.isNotBlank()
        val docRef = if (isUpdate) coll.document(entry.id) else coll.document()
        val cleanMode = "MANUAL"
        val cleanAmount = entry.amount.coerceAtLeast(0.01)
        val cleanCollectedMs = if (entry.collectedAtMs > 0L) entry.collectedAtMs else System.currentTimeMillis()
        val fieldsMap = mapOf(
            "transactionId" to entry.transactionId.trim().take(128),
            "billNumber" to entry.billNumber.trim().take(40),
            "partyName" to entry.partyName.trim().ifBlank { "Walk-in Cash" }.take(120),
            "amount" to cleanAmount,
            "sourceApp" to entry.sourceApp.trim().ifBlank { "UPI QR" }.take(40),
            "verificationMode" to cleanMode,
            "referenceNote" to entry.referenceNote.trim().take(200),
            "collectedAtMs" to cleanCollectedMs,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        return try {
            if (isUpdate) {
                docRef.update(fieldsMap).await()
            } else {
                docRef.set(
                    fieldsMap + mapOf(
                        "userId" to targetOwnerUid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (isUpdate) OperationType.UPDATE else OperationType.CREATE,
                docRef.path
            )
            Result.failure(e)
        }
    }

    suspend fun deletePaymentCollection(
        collectionId: String,
        targetOwnerUid: String = requireAuthUid()
    ): Result<Unit> {
        requireAuthUid()
        val docRef = userDoc(targetOwnerUid).collection("paymentCollections").document(collectionId)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun createStockExchange(
        entry: StockExchangeEntry,
        targetOwnerUid: String = requireAuthUid()
    ): Result<String> {
        requireAuthUid()
        require(entry.counterpartyShopName.trim().isNotBlank()) { "Other shop name is required" }
        val items = entry.parseItems().filter { it.productId.isNotBlank() && it.totalPieces > 0L }
        require(items.isNotEmpty()) { "Add at least one product for exchange" }
        val userRef = userDoc(targetOwnerUid)
        val exRef = userRef.collection("stockExchanges").document()
        return try {
            val isTakenIn = entry.direction == StockExchangeDirection.TAKEN_FROM_OTHER
            val groupedByProd = items.groupBy { it.productId }
            val liveProducts = mutableMapOf<String, Product>()
            for ((prodId, prodLines) in groupedByProd) {
                val snap = userRef.collection("products").document(prodId).get().await()
                val liveProd = snap.toObject(Product::class.java)
                    ?: throw IllegalStateException("Product not found in inventory")
                val sumPieces = prodLines.sumOf { it.totalPieces }
                if (!isTakenIn && liveProd.stockTotalPieces < sumPieces) {
                    throw IllegalStateException(
                        "Insufficient stock for ${liveProd.name}: only ${liveProd.stockTotalPieces} ${liveProd.unit1Name} available."
                    )
                }
                liveProducts[prodId] = liveProd
            }

            val nowMs = if (entry.exchangeDateMs > 0L) entry.exchangeDateMs else System.currentTimeMillis()
            val primaryItem = items.first()
            val primaryProd = liveProducts.getValue(primaryItem.productId)
            val totalQty = items.sumOf { it.quantity }.coerceAtLeast(1L)
            val aggregateTotalPieces = items.sumOf { it.totalPieces }.coerceAtLeast(1L)
            val aggregateTotalVal = if (entry.totalValueInr > 0.0) entry.totalValueInr else items.sumOf { it.lineValueInr }
            val primaryUnitVal = if (primaryItem.unitValueInr > 0.0) primaryItem.unitValueInr else entry.unitValueInr.coerceAtLeast(0.0)
            val builtSummary = entry.itemsSummary.trim().ifBlank {
                items.joinToString(", ") { "${it.quantity} ${it.unitName} ${it.productName}" }
            }.take(600)
            val encodedJson = if (items.size > 1 || entry.itemsJson.isNotBlank()) {
                StockExchangeEntry.encodeItems(items).take(20000)
            } else {
                ""
            }

            val batch = db.batch()
            for ((prodId, prodLines) in groupedByProd) {
                val liveProd = liveProducts.getValue(prodId)
                val deltaPieces = prodLines.sumOf { it.totalPieces }
                val updatedStock = if (isTakenIn) {
                    liveProd.stockTotalPieces + deltaPieces
                } else {
                    (liveProd.stockTotalPieces - deltaPieces).coerceAtLeast(0L)
                }
                batch.update(
                    userRef.collection("products").document(prodId),
                    mapOf(
                        "stockTotalPieces" to updatedStock,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            val payload = mutableMapOf<String, Any>(
                "userId" to targetOwnerUid,
                "direction" to if (isTakenIn) StockExchangeDirection.TAKEN_FROM_OTHER else StockExchangeDirection.GIVEN_TO_OTHER,
                "counterpartyShopName" to entry.counterpartyShopName.trim().take(120),
                "counterpartyPhone" to entry.counterpartyPhone.trim().take(20),
                "productId" to primaryProd.id,
                "productName" to if (items.size > 1) "${primaryProd.name.take(80)} +${items.size - 1}" else primaryProd.name.take(120),
                "itemCode" to primaryProd.itemCode.coerceAtLeast(0L),
                "unitLevel" to primaryItem.unitLevel.coerceIn(1, 4),
                "unitName" to primaryItem.unitName.trim().ifBlank { primaryProd.unit1Name }.take(30),
                "quantity" to totalQty,
                "piecesPerUnit" to primaryItem.piecesPerUnit.coerceAtLeast(1L),
                "totalPieces" to aggregateTotalPieces,
                "settledPieces" to 0L,
                "unitValueInr" to primaryUnitVal.coerceAtLeast(0.0),
                "totalValueInr" to aggregateTotalVal.coerceAtLeast(0.0),
                "settledCashInr" to 0.0,
                "status" to StockExchangeStatus.OPEN,
                "exchangeDateMs" to nowMs,
                "dueDateMs" to entry.dueDateMs.coerceAtLeast(0L),
                "notes" to entry.notes.trim().take(300),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (builtSummary.isNotBlank()) payload["itemsSummary"] = builtSummary
            if (encodedJson.isNotBlank()) payload["itemsJson"] = encodedJson

            batch.set(exRef, payload)
            batch.commit().await()
            Result.success(exRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, exRef.path)
            Result.failure(e)
        }
    }

    suspend fun settleStockExchangeWithGoods(
        entry: StockExchangeEntry,
        returnPieces: Long,
        note: String = "",
        targetOwnerUid: String = requireAuthUid()
    ): Result<Unit> {
        requireAuthUid()
        require(entry.id.isNotBlank() && entry.productId.isNotBlank()) { "Invalid stock exchange record" }
        val remaining = entry.remainingPieces()
        require(returnPieces > 0L && returnPieces <= remaining) {
            "Return quantity must be between 1 and $remaining base units"
        }
        val userRef = userDoc(targetOwnerUid)
        val exRef = userRef.collection("stockExchanges").document(entry.id)
        val items = entry.parseItems().ifEmpty {
            listOf(
                ExchangeLineItem(
                    productId = entry.productId,
                    productName = entry.productName,
                    totalPieces = entry.totalPieces
                )
            )
        }
        return try {
            val isTakenIn = entry.direction == StockExchangeDirection.TAKEN_FROM_OTHER
            val newSettledPieces = (entry.settledPieces + returnPieces).coerceAtMost(entry.totalPieces)
            val newStatus = if (newSettledPieces >= entry.totalPieces) {
                StockExchangeStatus.SETTLED_GOODS
            } else {
                StockExchangeStatus.PARTIAL
            }

            // Allocate returnPieces across items proportionally (or full remaining when settling all)
            val groupedTargetPieces = mutableMapOf<String, Long>()
            if (items.size == 1) {
                groupedTargetPieces[items.first().productId] = returnPieces
            } else {
                val totalEntryPieces = items.sumOf { it.totalPieces }.coerceAtLeast(1L)
                var distributed = 0L
                items.forEachIndexed { idx, line ->
                    val share = if (idx == items.lastIndex) {
                        (returnPieces - distributed).coerceAtLeast(0L)
                    } else {
                        ((returnPieces.toDouble() * line.totalPieces.toDouble()) / totalEntryPieces.toDouble()).toLong()
                            .coerceAtMost(returnPieces - distributed)
                    }
                    distributed += share
                    if (share > 0L) {
                        groupedTargetPieces[line.productId] = (groupedTargetPieces[line.productId] ?: 0L) + share
                    }
                }
            }

            val liveProducts = mutableMapOf<String, Product>()
            for ((prodId, delta) in groupedTargetPieces) {
                val prodSnap = userRef.collection("products").document(prodId).get().await()
                val liveProd = prodSnap.toObject(Product::class.java)
                    ?: throw IllegalStateException("Product no longer exists in inventory")
                if (isTakenIn && liveProd.stockTotalPieces < delta) {
                    throw IllegalStateException(
                        "Not enough stock of ${liveProd.name} to return ($delta ${liveProd.unit1Name} needed, ${liveProd.stockTotalPieces} available)."
                    )
                }
                liveProducts[prodId] = liveProd
            }

            val mergedNote = if (note.isBlank()) entry.notes else {
                listOf(entry.notes.take(150), note.trim().take(140)).filter(String::isNotBlank).joinToString(" • ").take(300)
            }

            val batch = db.batch()
            for ((prodId, delta) in groupedTargetPieces) {
                val liveProd = liveProducts.getValue(prodId)
                val updatedStock = if (isTakenIn) {
                    (liveProd.stockTotalPieces - delta).coerceAtLeast(0L)
                } else {
                    liveProd.stockTotalPieces + delta
                }
                batch.update(
                    userRef.collection("products").document(prodId),
                    mapOf(
                        "stockTotalPieces" to updatedStock,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.update(
                exRef,
                mapOf(
                    "settledPieces" to newSettledPieces,
                    "status" to newStatus,
                    "notes" to mergedNote,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, exRef.path)
            Result.failure(e)
        }
    }

    suspend fun settleStockExchangeWithCash(
        entry: StockExchangeEntry,
        cashAmount: Double,
        mode: String,
        staffName: String,
        note: String = "",
        targetOwnerUid: String = requireAuthUid()
    ): Result<Unit> {
        requireAuthUid()
        require(entry.id.isNotBlank()) { "Invalid stock exchange record" }
        require(cashAmount > 0.0) { "Settlement amount must be greater than zero" }
        val userRef = userDoc(targetOwnerUid)
        val exRef = userRef.collection("stockExchanges").document(entry.id)
        val cbRef = userRef.collection("cashbook").document()
        val isTakenIn = entry.direction == StockExchangeDirection.TAKEN_FROM_OTHER
        val cbMode = if (mode == "CASH") "CASH" else "MONEY_TRANSFER"
        val newSettledCash = entry.settledCashInr + cashAmount
        val mergedNote = if (note.isBlank()) entry.notes else {
            listOf(entry.notes.take(150), note.trim().take(140)).filter(String::isNotBlank).joinToString(" • ").take(300)
        }
        return try {
            val batch = db.batch()
            batch.update(
                exRef,
                mapOf(
                    "settledCashInr" to newSettledCash,
                    "status" to StockExchangeStatus.SETTLED_CASH,
                    "notes" to mergedNote,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                cbRef,
                mapOf(
                    "userId" to targetOwnerUid,
                    "type" to if (isTakenIn) "OUT" else "IN",
                    "amount" to cashAmount,
                    "mode" to cbMode,
                    "category" to "STOCK_EXCHANGE",
                    "description" to "${if (isTakenIn) "Paid to" else "Received from"} ${entry.counterpartyShopName} (${entry.productName})".take(300),
                    "staffName" to staffName.ifBlank { "Boss" }.take(80),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, exRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteStockExchange(
        exchangeId: String,
        targetOwnerUid: String = requireAuthUid()
    ): Result<Unit> {
        requireAuthUid()
        val docRef = userDoc(targetOwnerUid).collection("stockExchanges").document(exchangeId)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun createReturnNote(
        note: ReturnNote,
        returnedLines: List<CartLineItem>,
        party: KhataParty?,
        targetOwnerUid: String = requireAuthUid()
    ): Result<String> {
        requireAuthUid()
        require(returnedLines.isNotEmpty()) { "Add at least one item to the return note" }
        val isSalesReturn = note.noteType == ReturnNoteType.SALES_RETURN
        val computedTotal = returnedLines.sumOf {
            if (isSalesReturn) it.lineTotalSale else it.lineTotalPurchase
        }.let { if (note.totalAmount > 0.0) note.totalAmount else it }
        require(computedTotal > 0.0) { "Return note amount must be greater than zero" }

        val userRef = userDoc(targetOwnerUid)
        val noteRef = userRef.collection("returnNotes").document()
        return try {
            val groupedPieces = returnedLines.groupBy { it.product.id }
            val liveProducts = mutableMapOf<String, Product>()
            for ((prodId, lines) in groupedPieces) {
                val snap = userRef.collection("products").document(prodId).get().await()
                val liveProd = snap.toObject(Product::class.java)
                    ?: throw IllegalStateException("Product '${lines.first().product.name}' not found in stock")
                val deltaPieces = lines.sumOf { it.totalPieces }
                if (!isSalesReturn && liveProd.stockTotalPieces < deltaPieces) {
                    throw IllegalStateException(
                        "Cannot return ${deltaPieces} ${liveProd.unit1Name} of ${liveProd.name} to supplier — only ${liveProd.stockTotalPieces} in stock."
                    )
                }
                liveProducts[prodId] = liveProd
            }

            val partyRef = if (party != null && party.id.isNotBlank()) {
                userRef.collection("parties").document(party.id)
            } else null
            val liveParty = partyRef?.get()?.await()?.toObject(KhataParty::class.java)

            val arr = org.json.JSONArray()
            returnedLines.forEach { line ->
                val unitRate = if (isSalesReturn) line.unitPrice else line.unitCost
                val lineTot = unitRate * line.quantity
                arr.put(
                    org.json.JSONObject().apply {
                        put("productId", line.product.id)
                        put("itemCode", line.product.itemCode)
                        put("productName", line.product.name)
                        put("unitLevel", line.unitLevel.levelNumber)
                        put("unitName", line.unitName)
                        put("quantity", line.quantity)
                        put("piecesPerUnit", line.product.piecesInLevel(line.unitLevel))
                        put("rate", unitRate)
                        put("costRate", line.product.effectiveCpForLevel(line.unitLevel))
                        put("mrp", line.product.effectiveMrpForLevel(line.unitLevel))
                        put("lineTotal", lineTot)
                    }
                )
            }
            val summary = returnedLines.joinToString(", ") {
                "${it.product.name} (${it.formattedQtyDisplay()})"
            }.take(600)

            val batch = db.batch()
            for ((prodId, lines) in groupedPieces) {
                val liveProd = liveProducts.getValue(prodId)
                val piecesDelta = lines.sumOf { it.totalPieces }
                val newStock = if (isSalesReturn) {
                    liveProd.stockTotalPieces + piecesDelta
                } else {
                    (liveProd.stockTotalPieces - piecesDelta).coerceAtLeast(0L)
                }
                batch.update(
                    userRef.collection("products").document(prodId),
                    mapOf(
                        "stockTotalPieces" to newStock,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            val cleanNoteNum = note.noteNumber.trim().ifBlank {
                if (isSalesReturn) "CN-${System.currentTimeMillis() % 10000}" else "DN-${System.currentTimeMillis() % 10000}"
            }.take(40)
            val cleanPartyName = note.partyName.trim().ifBlank {
                liveParty?.name ?: if (isSalesReturn) "Walk-in Customer" else "Supplier"
            }.take(120)
            val cleanDateMs = if (note.noteDateMs > 0L) note.noteDateMs else System.currentTimeMillis()

            batch.set(
                noteRef,
                mapOf(
                    "userId" to targetOwnerUid,
                    "noteType" to if (isSalesReturn) ReturnNoteType.SALES_RETURN else ReturnNoteType.PURCHASE_RETURN,
                    "noteNumber" to cleanNoteNum,
                    "linkedTxnId" to note.linkedTxnId.trim().take(128),
                    "linkedBillNumber" to note.linkedBillNumber.trim().take(40),
                    "partyId" to (liveParty?.id ?: note.partyId.trim()).take(128),
                    "partyName" to cleanPartyName,
                    "refundMode" to note.refundMode,
                    "totalAmount" to computedTotal,
                    "noteDateMs" to cleanDateMs,
                    "reason" to note.reason.trim().take(300),
                    "staffName" to note.staffName.trim().ifBlank { "Boss" }.take(80),
                    "itemsSummary" to summary,
                    "lineItemsJson" to arr.toString(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            if (note.refundMode == ReturnRefundMode.KHATA_ADJUST && partyRef != null && liveParty != null) {
                val newBalance = if (isSalesReturn) {
                    liveParty.balance - computedTotal
                } else {
                    liveParty.balance + computedTotal
                }
                val entryType = if (isSalesReturn) "PAYMENT_RECEIVED" else "PAYMENT_PAID"
                batch.update(
                    partyRef,
                    mapOf(
                        "balance" to newBalance,
                        "lastNote" to "$cleanNoteNum Return: ₹${computedTotal.toInt()}".take(200),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                val khataRef = userRef.collection("khataEntries").document()
                batch.set(
                    khataRef,
                    mapOf(
                        "userId" to targetOwnerUid,
                        "partyId" to liveParty.id,
                        "partyName" to liveParty.name.take(120),
                        "entryType" to entryType,
                        "amount" to computedTotal,
                        "note" to "$cleanNoteNum ($summary)".take(250),
                        "entryDateMs" to cleanDateMs,
                        "staffName" to note.staffName.trim().ifBlank { "Boss" }.take(80),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                val cbMode = if (note.refundMode == ReturnRefundMode.CASH) "CASH" else "MONEY_TRANSFER"
                val cbRef = userRef.collection("cashbook").document()
                batch.set(
                    cbRef,
                    mapOf(
                        "userId" to targetOwnerUid,
                        "type" to if (isSalesReturn) "OUT" else "IN",
                        "amount" to computedTotal,
                        "mode" to cbMode,
                        "category" to if (isSalesReturn) ReturnNoteType.SALES_RETURN else ReturnNoteType.PURCHASE_RETURN,
                        "description" to "$cleanNoteNum • $cleanPartyName: $summary".take(300),
                        "staffName" to note.staffName.trim().ifBlank { "Boss" }.take(80),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            batch.commit().await()
            Result.success(noteRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, noteRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteReturnNote(
        noteId: String,
        targetOwnerUid: String = requireAuthUid()
    ): Result<Unit> {
        requireAuthUid()
        val docRef = userDoc(targetOwnerUid).collection("returnNotes").document(noteId)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveFinanceVaultItem(
        item: FinanceVaultItem,
        targetOwnerUid: String = requireAuthUid()
    ): Result<String> {
        val currentUid = requireAuthUid()
        require(currentUid == targetOwnerUid) { "Only the workspace owner can access the Finance Vault." }
        require(item.institutionName.trim().isNotBlank()) { "Bank or Card Name is required" }
        val coll = userDoc(targetOwnerUid).collection("financeVault")
        val isUpdate = item.id.isNotBlank()
        val docRef = if (isUpdate) coll.document(item.id) else coll.document()
        val cleanType = when (item.itemType) {
            FinanceVaultType.CREDIT_CARD -> FinanceVaultType.CREDIT_CARD
            FinanceVaultType.DEBIT_CARD -> FinanceVaultType.DEBIT_CARD
            else -> FinanceVaultType.BANK_ACCOUNT
        }
        val fieldsMap = mapOf(
            "itemType" to cleanType,
            "institutionName" to item.institutionName.trim().take(120),
            "holderName" to item.holderName.trim().take(120),
            "numberOrAccount" to item.numberOrAccount.trim().take(60),
            "ifscOrExpiry" to item.ifscOrExpiry.trim().take(30),
            "branchOrCvv" to item.branchOrCvv.trim().take(80),
            "pinCode" to item.pinCode.trim().take(20),
            "upiId" to item.upiId.trim().take(80),
            "creditLimit" to item.creditLimit.coerceAtLeast(0.0),
            "billingDay" to item.billingDay.coerceIn(0, 31),
            "dueDay" to item.dueDay.coerceIn(0, 31),
            "notes" to item.notes.trim().take(300),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        return try {
            if (isUpdate) {
                docRef.update(fieldsMap).await()
            } else {
                docRef.set(
                    fieldsMap + mapOf(
                        "userId" to targetOwnerUid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (isUpdate) OperationType.UPDATE else OperationType.CREATE,
                docRef.path
            )
            Result.failure(e)
        }
    }

    suspend fun deleteFinanceVaultItem(
        itemId: String,
        targetOwnerUid: String = requireAuthUid()
    ): Result<Unit> {
        val currentUid = requireAuthUid()
        require(currentUid == targetOwnerUid) { "Only the workspace owner can access the Finance Vault." }
        val docRef = userDoc(targetOwnerUid).collection("financeVault").document(itemId)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveCouponBatch(
        batch: CouponBatch,
        targetOwnerUid: String = requireAuthUid()
    ): Result<String> {
        requireAuthUid()
        require(batch.title.trim().isNotBlank()) { "Coupon scheme / company title is required" }
        val sortedLines = batch.parseLines()
        val totalPieces = if (sortedLines.isNotEmpty()) {
            sortedLines.sumOf { it.count }
        } else {
            batch.couponCount
        }
        val totalVal = if (sortedLines.isNotEmpty()) {
            sortedLines.sumOf { it.lineTotal() }
        } else {
            batch.faceValueInr * batch.couponCount
        }
        require(totalPieces > 0 && totalVal > 0.0) {
            "Add at least one coupon denomination with quantity > 0"
        }
        val coll = userDoc(targetOwnerUid).collection("couponBatches")
        val isUpdate = batch.id.isNotBlank()
        val docRef = if (isUpdate) coll.document(batch.id) else coll.document()
        val cleanCount = totalPieces.coerceIn(1, 200000)
        val avgValue = (totalVal / totalPieces.toDouble()).coerceAtLeast(0.01)
        val encodedLines = CouponBatch.encodeLines(sortedLines).take(20000)
        val fieldsMap = mapOf(
            "title" to batch.title.trim().take(120),
            "faceValueInr" to avgValue,
            "couponCount" to cleanCount,
            "serialPrefix" to "",
            "startSerial" to 1,
            "checkedIndicesJson" to "[]",
            "linesJson" to encodedLines,
            "notes" to batch.notes.trim().take(300),
            "staffName" to batch.staffName.trim().ifBlank { "Boss" }.take(80),
            "countedAtMs" to if (batch.countedAtMs > 0L) batch.countedAtMs else System.currentTimeMillis(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        return try {
            if (isUpdate) {
                docRef.update(fieldsMap).await()
            } else {
                docRef.set(
                    fieldsMap + mapOf(
                        "userId" to targetOwnerUid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (isUpdate) OperationType.UPDATE else OperationType.CREATE,
                docRef.path
            )
            Result.failure(e)
        }
    }

    suspend fun deleteCouponBatch(
        batchId: String,
        targetOwnerUid: String = requireAuthUid()
    ): Result<Unit> {
        requireAuthUid()
        val docRef = userDoc(targetOwnerUid).collection("couponBatches").document(batchId)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun resetBusinessData(ownerUid: String = requireAuthUid()): Result<Unit> {
        val currentUid = requireAuthUid()
        require(currentUid == ownerUid) { "Only the workspace owner can reset test data." }
        val rootRef = userDoc(ownerUid)
        return try {
            val dataCollections = listOf(
                "products",
                "transactions",
                "cashbook",
                "parties",
                "khataEntries",
                "staffExpenses",
                "staffAttendance",
                "paymentCollections",
                "stockExchanges",
                "returnNotes",
                "couponBatches"
            )
            for (sub in dataCollections) {
                while (true) {
                    val docs = rootRef.collection(sub).limit(200).get().await()
                    if (docs.isEmpty) break
                    val batch = db.batch()
                    docs.documents.forEach { batch.delete(it.reference) }
                    batch.commit().await()
                }
            }
            val profileSnap = rootRef.get().await()
            if (profileSnap.exists()) {
                rootRef.update(
                    mapOf(
                        "billCounterSale" to 1L,
                        "billCounterPurchase" to 1L,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, rootRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteWorkspaceAndAccount(ownerUid: String = requireAuthUid()): Result<Unit> {
        val currentUid = requireAuthUid()
        require(currentUid == ownerUid) { "Only the workspace owner can delete the shop account." }
        val rootRef = userDoc(ownerUid)
        return try {
            val profileSnap = rootRef.get().await()
            val shopCode = profileSnap.getString("shopCode").orEmpty().trim().uppercase()
            val subCollections = listOf(
                "products",
                "transactions",
                "cashbook",
                "parties",
                "khataEntries",
                "staff",
                "memberLinks",
                "staffAttendance",
                "staffExpenses",
                "shopDocuments",
                "unitTemplates",
                "paymentCollections",
                "stockExchanges",
                "returnNotes",
                "financeVault",
                "couponBatches"
            )
            for (sub in subCollections) {
                while (true) {
                    val docs = rootRef.collection(sub).limit(200).get().await()
                    if (docs.isEmpty) break
                    val batch = db.batch()
                    docs.documents.forEach { batch.delete(it.reference) }
                    batch.commit().await()
                }
            }
            if (shopCode.isNotBlank()) {
                val codeRef = db.collection("shopCodes").document(shopCode)
                val codeSnap = codeRef.get().await()
                if (codeSnap.exists() && codeSnap.getString("ownerUid") == ownerUid) {
                    codeRef.delete().await()
                }
            }
            if (profileSnap.exists()) {
                rootRef.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, rootRef.path)
            Result.failure(e)
        }
    }

    companion object {
        fun hashPassword(plain: String): String {
            val digest = MessageDigest.getInstance("SHA-256").digest(plain.toByteArray(Charsets.UTF_8))
            return digest.joinToString("") { "%02x".format(it) }
        }
    }
}
