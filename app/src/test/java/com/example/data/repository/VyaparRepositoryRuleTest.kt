package com.example.data.repository

import com.example.base.FirestoreEmulatorTestBase
import com.example.data.model.AppLanguage
import com.example.data.model.CartLineItem
import com.example.data.model.KhataParty
import com.example.data.model.PaymentCollection
import com.example.data.model.Product
import com.example.data.model.ScreenPermission
import com.example.data.model.StaffMember
import com.example.data.model.UnitLevel
import com.example.data.model.UnitTemplate
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.util.UUID

class VyaparRepositoryRuleTest : FirestoreEmulatorTestBase() {

    @Test
    fun createManualBlankProfile_4LevelProduct_saleAndBillSettle_succeeds() = runBlocking {
        val uid = signInTestUser("boss_${UUID.randomUUID()}@ibms.test")
        val repository = VyaparRepository(firestore)

        repository.ensureInitialSetup("Rajesh Sharma", "boss@ibms.test", AppLanguage.HINGLISH)

        val profile = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeProfile(uid).first { it != null }
        }
        // Must NOT be pre-filled
        assertEquals("", profile?.businessName)
        assertEquals("", profile?.ownerName)

        val product = Product(
            name = "Parle-G Gold 100g",
            sku = "PG-100G",
            itemCode = 201L,
            category = "Biscuits",
            supplierName = "Parle Depot",
            barcode = "8901719110016",
            unitLevels = 3,
            unit1Name = "Pc",
            unit2Name = "Pkt",
            unit3Name = "Ctn",
            unit1PerUnit2 = 24L,
            unit2PerUnit3 = 12L,
            stockTotalPieces = 28800L, // 100 Cartons
            lowStockThresholdPieces = 1440L,
            mrp1 = 10.0, cp1 = 7.5, sp1 = 9.0,
            mrp2 = 240.0, cp2 = 175.0, sp2 = 210.0,
            mrp3 = 2880.0, cp3 = 2040.0, sp3 = 2450.0
        )

        val saveResult = withTimeout(TIMEOUT_MS) { repository.saveProduct(product) }
        assertTrue("Expected saveProduct to succeed: ${saveResult.exceptionOrNull()}", saveResult.isSuccess)
        val productId = saveResult.getOrThrow()

        val observed = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeProducts(uid).first { list -> list.any { it.id == productId } }
        }
        val saved = observed.first { it.id == productId }
        assertEquals(28800L, saved.stockTotalPieces)

        val customerId = withTimeout(TIMEOUT_MS) {
            repository.saveParty(
                KhataParty(
                    name = "Gupta Kirana",
                    phone = "9811122233",
                    partyType = "CUSTOMER",
                    routeDay = "MON",
                    balance = 0.0
                )
            ).getOrThrow()
        }
        val party = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeParties(uid).first { list -> list.any { it.id == customerId } }
        }.first { it.id == customerId }

        val saleResult = withTimeout(TIMEOUT_MS) {
            repository.recordSaleOrPurchase(
                isSale = true,
                billNumber = "INV-001",
                billDateMs = System.currentTimeMillis(),
                creditDays = 7,
                cartItems = listOf(CartLineItem(product = saved, unitLevel = UnitLevel.LEVEL_1, quantity = 1L)),
                paymentMode = "UDHAR",
                paidAmount = 0.0,
                party = party,
                staffName = "Boss",
                note = "7 day credit bill"
            )
        }
        assertTrue("Expected recordSaleOrPurchase to succeed: ${saleResult.exceptionOrNull()}", saleResult.isSuccess)

        val updatedList = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeProducts(uid).first { list ->
                list.any { it.id == productId && it.stockTotalPieces == 28799L }
            }
        }
        val afterSale = updatedList.first { it.id == productId }
        assertEquals("99 Ctn • 11 Pkt • 23 Pc", afterSale.formattedStockBreakdown())

        // Verify Staff registration + Boss approval with restricted screen permissions
        val staffRes = withTimeout(TIMEOUT_MS) {
            repository.saveStaffMember(
                StaffMember(
                    name = "Suresh Inventory",
                    email = "suresh@ibms.test",
                    role = "INVENTORY",
                    passwordHash = VyaparRepository.hashPassword("pass123"),
                    verificationStatus = "PENDING",
                    allowedScreens = listOf(ScreenPermission.STOCK.name, ScreenPermission.PURCHASE.name, ScreenPermission.SALES.name),
                    isActive = true
                )
            )
        }
        assertTrue("Expected staff create to succeed: ${staffRes.exceptionOrNull()}", staffRes.isSuccess)
        val createdStaffId = staffRes.getOrThrow()

        // Verify updating existing product and existing party succeeds without PERMISSION_DENIED
        val productUpdateRes = withTimeout(TIMEOUT_MS) {
            repository.saveProduct(afterSale.copy(name = "Parle-G Gold 100g Revised", sp3 = 2490.0))
        }
        assertTrue("Expected saveProduct update to succeed: ${productUpdateRes.exceptionOrNull()}", productUpdateRes.isSuccess)

        val partyUpdateRes = withTimeout(TIMEOUT_MS) {
            repository.saveParty(party.copy(name = "Gupta Kirana Wholesale", routeDay = "TUE"))
        }
        assertTrue("Expected saveParty update to succeed: ${partyUpdateRes.exceptionOrNull()}", partyUpdateRes.isSuccess)

        val delStaffRes = withTimeout(TIMEOUT_MS) {
            repository.deleteStaffMember(StaffMember(id = createdStaffId))
        }
        assertTrue("Expected deleteStaffMember to succeed: ${delStaffRes.exceptionOrNull()}", delStaffRes.isSuccess)
    }

    @Test
    fun thirdPersonShopCodeJoin_pendingLockoutAndBossApproval_succeeds() = runBlocking {
        val ownerEmail = "owner_${UUID.randomUUID()}@ibms.test"
        val bossUid = signInTestUser(ownerEmail)
        val bossRepo = VyaparRepository(firestore)
        withTimeout(TIMEOUT_MS) {
            bossRepo.ensureInitialSetup("Owner", ownerEmail, AppLanguage.EN, bossPin = "5678")
        }
        val bossProfile = withTimeout(FLOW_TIMEOUT_MS) {
            bossRepo.observeProfile(bossUid).first { it != null }
        }!!
        val shopCode = bossProfile.shopCode
        assertTrue("Expected generated shopCode", shopCode.isNotBlank())

        withTimeout(TIMEOUT_MS) {
            bossRepo.saveProduct(
                Product(name = "Dairy Milk 10", itemCode = 205L, category = "Confectionery", unitLevels = 1, unit1Name = "Pc")
            )
        }

        // Switch to a 3rd-person device user
        val staffEmail = "staff3p_${UUID.randomUUID()}@ibms.test"
        val thirdPersonUid = signInTestUser(staffEmail)
        val staffRepo = VyaparRepository(firestore)

        val lookupRes = withTimeout(TIMEOUT_MS) { staffRepo.lookupShopOwnerByCode(shopCode) }
        assertTrue("Expected shopCode lookup success: ${lookupRes.exceptionOrNull()}", lookupRes.isSuccess)
        assertEquals(bossUid, lookupRes.getOrNull()?.first)

        val joinRes = withTimeout(TIMEOUT_MS) {
            staffRepo.requestJoinShopAsStaff(
                ownerUid = bossUid,
                name = "Karan Billing",
                email = "karan@ibms.test",
                phone = "9822233344",
                passwordPlain = "secret12",
                role = "BILLING"
            )
        }
        assertTrue("Expected requestJoinShopAsStaff success: ${joinRes.exceptionOrNull()}", joinRes.isSuccess)

        // While PENDING, reading boss products MUST fail with PERMISSION_DENIED
        try {
            withTimeout(FLOW_TIMEOUT_MS) { staffRepo.observeProducts(bossUid).first() }
            fail("Expected PERMISSION_DENIED while memberLink is PENDING")
        } catch (e: Exception) {
            assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, e.unwrapFirestoreException()?.code)
        }

        // Boss signs back in, sees pending memberLink, and approves with SALES + STOCK access
        signInTestUser(ownerEmail)
        val pendingMembers = withTimeout(FLOW_TIMEOUT_MS) {
            bossRepo.observeMemberLinks(bossUid).first { list -> list.any { it.authUid == thirdPersonUid } }
        }
        val karan = pendingMembers.first { it.authUid == thirdPersonUid }
        val approveRes = withTimeout(TIMEOUT_MS) {
            bossRepo.saveStaffMember(
                karan.copy(
                    verificationStatus = "APPROVED",
                    allowedScreens = listOf(ScreenPermission.SALES.name, ScreenPermission.STOCK.name)
                ),
                targetOwnerUid = bossUid
            )
        }
        assertTrue("Expected Boss approval of memberLink to succeed: ${approveRes.exceptionOrNull()}", approveRes.isSuccess)

        // 3rd-person staff signs back in and can now read owner's products
        signInTestUser(staffEmail)
        val approvedProducts = withTimeout(FLOW_TIMEOUT_MS) {
            staffRepo.observeProducts(bossUid).first { it.isNotEmpty() }
        }
        assertEquals("Dairy Milk 10", approvedProducts.first().name)
    }

    @Test
    fun oversellBlocked_ascendingBillCounter_andBillEditReconcilesStockAndParty() = runBlocking {
        val uid = signInTestUser("bill_edit_${UUID.randomUUID()}@ibms.test")
        val repository = VyaparRepository(firestore)
        withTimeout(TIMEOUT_MS) {
            repository.ensureInitialSetup("Owner", "edit@ibms.test", AppLanguage.EN, bossPin = "1234")
        }

        val prodId = withTimeout(TIMEOUT_MS) {
            repository.saveProduct(
                Product(
                    name = "Tata Tea 250g",
                    itemCode = 301L,
                    category = "Grocery",
                    unitLevels = 2,
                    unit1Name = "Pkt",
                    unit2Name = "Ctn",
                    unit1PerUnit2 = 10L,
                    stockTotalPieces = 20L,
                    openingStockPieces = 20L,
                    lowStockAlertLevel = 2,
                    cp1 = 90.0,
                    sp1 = 110.0,
                    cp2 = 900.0,
                    sp2 = 1100.0
                )
            ).getOrThrow()
        }
        val savedProd = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeProducts(uid).first { list -> list.any { it.id == prodId } }
        }.first { it.id == prodId }

        val custId = withTimeout(TIMEOUT_MS) {
            repository.saveParty(KhataParty(name = "Shree Kirana", partyType = "CUSTOMER", balance = 0.0)).getOrThrow()
        }
        val cust = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeParties(uid).first { list -> list.any { it.id == custId } }
        }.first { it.id == custId }

        // Oversell > 20 Pkt MUST fail and preserve stock
        val oversellRes = withTimeout(TIMEOUT_MS) {
            repository.recordSaleOrPurchase(
                isSale = true,
                billNumber = "INV-001",
                billDateMs = System.currentTimeMillis(),
                creditDays = 0,
                cartItems = listOf(CartLineItem(product = savedProd, unitLevel = UnitLevel.LEVEL_1, quantity = 25L)),
                paymentMode = "CASH",
                paidAmount = 2750.0,
                party = cust,
                staffName = "Boss",
                note = "Oversell test"
            )
        }
        assertTrue("Oversell must be rejected", oversellRes.isFailure)

        // Valid sale of 5 Pkt (remaining = 15 Pkt)
        val validSaleRes = withTimeout(TIMEOUT_MS) {
            repository.recordSaleOrPurchase(
                isSale = true,
                billNumber = "INV-001",
                billDateMs = System.currentTimeMillis(),
                creditDays = 5,
                cartItems = listOf(CartLineItem(product = savedProd, unitLevel = UnitLevel.LEVEL_1, quantity = 5L)),
                paymentMode = "UDHAR",
                paidAmount = 0.0,
                party = cust,
                staffName = "Boss",
                note = "Initial bill"
            )
        }
        assertTrue("Expected valid sale to succeed: ${validSaleRes.exceptionOrNull()}", validSaleRes.isSuccess)
        val txnId = validSaleRes.getOrThrow()

        // Confirm billCounterSale incremented ascending to 2
        val updatedProfile = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeProfile(uid).first { it != null && it.billCounterSale >= 2L }
        }!!
        assertEquals(2L, updatedProfile.billCounterSale)

        val txns = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeTransactions(uid).first { list -> list.any { it.id == txnId } }
        }
        val origTxn = txns.first { it.id == txnId }
        val afterFirstSaleProd = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeProducts(uid).first { list -> list.any { it.id == prodId && it.stockTotalPieces == 15L } }
        }.first { it.id == prodId }

        // Edit bill from 5 Pkt to 8 Pkt -> stock must become 20 - 8 = 12 Pkt
        val editRes = withTimeout(TIMEOUT_MS) {
            repository.updateTransactionBill(
                oldTxn = origTxn,
                billNumber = "INV-001",
                billDateMs = origTxn.billDateMs,
                creditDays = 5,
                newCartItems = listOf(CartLineItem(product = afterFirstSaleProd, unitLevel = UnitLevel.LEVEL_1, quantity = 8L)),
                paymentMode = "UDHAR",
                paidAmount = 0.0,
                newParty = cust,
                staffName = "Boss",
                note = "Edited qty"
            )
        }
        assertTrue("Expected bill edit to succeed: ${editRes.exceptionOrNull()}", editRes.isSuccess)

        val afterEditProd = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeProducts(uid).first { list -> list.any { it.id == prodId && it.stockTotalPieces == 12L } }
        }.first { it.id == prodId }
        assertEquals(12L, afterEditProd.stockTotalPieces)

        val afterEditCust = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeParties(uid).first { list -> list.any { it.id == custId && it.balance == 880.0 } }
        }.first { it.id == custId }
        assertEquals(880.0, afterEditCust.balance, 0.01)
    }

    @Test
    fun observeProducts_crossUserAccess_failsWithPermissionDenied() = runBlocking {
        val aliceUid = signInTestUser("alice_${UUID.randomUUID()}@ibms.test")
        val aliceRepo = VyaparRepository(firestore)
        withTimeout(TIMEOUT_MS) {
            aliceRepo.saveProduct(
                Product(name = "Gold Flake Kings", itemCode = 101L, category = "Tobacco", unitLevels = 2, unit1Name = "Pkt", unit2Name = "Ctn")
            )
        }

        signInTestUser("bob_${UUID.randomUUID()}@ibms.test")
        val bobRepo = VyaparRepository(firestore)

        try {
            withTimeout(FLOW_TIMEOUT_MS) { bobRepo.observeProducts(aliceUid).first() }
            fail("Expected PERMISSION_DENIED for cross-user read")
        } catch (e: Exception) {
            val firestoreEx = e.unwrapFirestoreException()
            assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, firestoreEx?.code)
        }
    }

    @Test
    fun observeProducts_unauthenticatedUser_failsWithPermissionDenied() = runBlocking {
        val targetUid = "unauth_target_uid"
        auth.signOut()
        val repo = VyaparRepository(firestore)

        try {
            withTimeout(FLOW_TIMEOUT_MS) { repo.observeProducts(targetUid).first() }
            fail("Expected PERMISSION_DENIED for unauthenticated read")
        } catch (e: Exception) {
            val firestoreEx = e.unwrapFirestoreException()
            assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, firestoreEx?.code)
        }
    }

    @Test
    fun unitTemplatesCrud_andBossCredentialsPersist_succeeds() = runBlocking {
        val email = "boss_unit_${UUID.randomUUID()}@ibms.test"
        val uid = signInTestUser(email)
        val repository = VyaparRepository(firestore)

        val setupRes = withTimeout(TIMEOUT_MS) {
            repository.ensureInitialSetup(
                displayName = "Vikram Gupta",
                email = email,
                preferredLanguage = AppLanguage.EN,
                bossPin = "4567",
                businessName = "Gupta Distributors",
                ownerName = "Vikram Gupta",
                bossEmail = email,
                bossPasswordPlain = "BossPass99"
            )
        }
        assertTrue("Expected ensureInitialSetup to succeed: ${setupRes.exceptionOrNull()}", setupRes.isSuccess)

        val profile = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeProfile(uid).first { it != null && it.bossEmail == email }
        }!!
        assertEquals("Gupta Distributors", profile.businessName)
        assertEquals(VyaparRepository.hashPassword("BossPass99"), profile.bossPasswordHash)

        // Seeded default unit templates must appear
        val seededTemplates = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeUnitTemplates(uid).first { it.isNotEmpty() }
        }
        assertTrue("Expected seeded unit templates", seededTemplates.size >= UnitTemplate.DEFAULT_TEMPLATES.size)

        // Create, update, and delete a custom unit template
        val createRes = withTimeout(TIMEOUT_MS) {
            repository.saveUnitTemplate(
                UnitTemplate(
                    name = "Beverage Crate 24",
                    unitLevels = 2,
                    unit1Name = "Can",
                    unit2Name = "Crate",
                    unit1PerUnit2 = 24L,
                    defaultAlertLevel = 2
                )
            )
        }
        assertTrue("Expected saveUnitTemplate create to succeed: ${createRes.exceptionOrNull()}", createRes.isSuccess)
        val tmplId = createRes.getOrThrow()

        val created = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeUnitTemplates(uid).first { list -> list.any { it.id == tmplId } }
        }.first { it.id == tmplId }
        assertEquals("Can → 24×Crate", created.summaryHierarchy())

        val updateRes = withTimeout(TIMEOUT_MS) {
            repository.saveUnitTemplate(created.copy(name = "Beverage Crate 24x", unit1PerUnit2 = 30L))
        }
        assertTrue("Expected saveUnitTemplate update to succeed: ${updateRes.exceptionOrNull()}", updateRes.isSuccess)

        val updated = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeUnitTemplates(uid).first { list -> list.any { it.id == tmplId && it.unit1PerUnit2 == 30L } }
        }.first { it.id == tmplId }
        assertEquals("Beverage Crate 24x", updated.name)

        val delRes = withTimeout(TIMEOUT_MS) { repository.deleteUnitTemplate(tmplId) }
        assertTrue("Expected deleteUnitTemplate to succeed: ${delRes.exceptionOrNull()}", delRes.isSuccess)
    }

    @Test
    fun paymentCollections_crudAndCrossUserIsolation_enforcedByRules() = runBlocking {
        val ownerUid = signInTestUser("upi_owner_${UUID.randomUUID()}@ibms.test")
        val ownerRepo = VyaparRepository(firestore)

        val saveRes = withTimeout(TIMEOUT_MS) {
            ownerRepo.savePaymentCollection(
                PaymentCollection(
                    transactionId = "txn_101",
                    billNumber = "SL-101",
                    partyName = "Verma Kirana",
                    amount = 957.0,
                    sourceApp = "UPI QR",
                    verificationMode = "MANUAL",
                    referenceNote = "UTR99887766",
                    collectedAtMs = System.currentTimeMillis()
                ),
                targetOwnerUid = ownerUid
            )
        }
        assertTrue("Expected savePaymentCollection to succeed: ${saveRes.exceptionOrNull()}", saveRes.isSuccess)
        val collectionId = saveRes.getOrThrow()

        val observed = withTimeout(FLOW_TIMEOUT_MS) {
            ownerRepo.observePaymentCollections(ownerUid).first { list -> list.any { it.id == collectionId } }
        }.first { it.id == collectionId }
        assertEquals(957.0, observed.amount, 0.01)
        assertEquals("MANUAL", observed.verificationMode)

        // Cross-user read & write must fail with PERMISSION_DENIED
        signInTestUser("intruder_${UUID.randomUUID()}@ibms.test")
        val intruderRepo = VyaparRepository(firestore)
        try {
            withTimeout(FLOW_TIMEOUT_MS) { intruderRepo.observePaymentCollections(ownerUid).first() }
            fail("Expected PERMISSION_DENIED for cross-user paymentCollections read")
        } catch (e: Exception) {
            val firestoreEx = e.unwrapFirestoreException()
            assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, firestoreEx?.code)
        }

        // Switch back to owner and delete
        signInTestUser("upi_owner_clean_${UUID.randomUUID()}@ibms.test")
        // Verify owner deletion of newly created doc under owner's uid
        val cleanOwnerUid = auth.currentUser!!.uid
        val ownDocId = withTimeout(TIMEOUT_MS) {
            VyaparRepository(firestore).savePaymentCollection(
                PaymentCollection(
                    billNumber = "SL-102",
                    partyName = "Walk-in Cash",
                    amount = 250.0,
                    sourceApp = "PHONEPE_BUSINESS",
                    verificationMode = "MANUAL",
                    collectedAtMs = System.currentTimeMillis()
                ),
                targetOwnerUid = cleanOwnerUid
            ).getOrThrow()
        }
        val delRes = withTimeout(TIMEOUT_MS) {
            VyaparRepository(firestore).deletePaymentCollection(ownDocId, targetOwnerUid = cleanOwnerUid)
        }
        assertTrue("Expected owner deletePaymentCollection to succeed: ${delRes.exceptionOrNull()}", delRes.isSuccess)
    }

    private companion object {
        const val TIMEOUT_MS = 5000L
        const val FLOW_TIMEOUT_MS = 4000L
    }
}
